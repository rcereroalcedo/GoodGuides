package com.example.goodguides.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.widget.doOnTextChanged
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.goodguides.R
import com.example.goodguides.adapter.GuiaAdapter
import com.example.goodguides.data.GuiaRepositorio
import com.example.goodguides.data.NubeGuias
import com.example.goodguides.model.Filtro
import com.example.goodguides.model.Guia
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar

/**
 * El mapa (catálogo): lista todas las guías y permite buscarlas
 * (AutoCompleteTextView) y filtrarlas (diálogo personalizado).
 */
class CatalogoFragment : Fragment() {

    private lateinit var repositorio: GuiaRepositorio
    private lateinit var adapter: GuiaAdapter
    private lateinit var actvBuscar: AutoCompleteTextView
    private lateinit var tvResultados: TextView
    private val filtro = Filtro()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        val vista = inflater.inflate(R.layout.fragment_catalogo, container, false)

        repositorio = GuiaRepositorio(requireContext())
        actvBuscar = vista.findViewById(R.id.actvBuscar)
        tvResultados = vista.findViewById(R.id.tvResultados)

        // Lista de guías
        val rvGuias = vista.findViewById<RecyclerView>(R.id.rvGuias)
        rvGuias.layoutManager = LinearLayoutManager(requireContext())
        adapter = GuiaAdapter(
            alPulsar = { guia -> abrirDetalle(guia) },
            alQuitarFavorita = { guia -> sacarDelBotin(guia) }
        )
        rvGuias.adapter = adapter

        // Cada vez que se escribe en el buscador se vuelve a filtrar la lista
        actvBuscar.doOnTextChanged { texto, _, _, _ ->
            filtro.texto = texto.toString()
            cargarGuias()
        }

        vista.findViewById<View>(R.id.btnFiltros).setOnClickListener { mostrarDialogoFiltros() }
        vista.findViewById<FloatingActionButton>(R.id.fabCrear).setOnClickListener {
            startActivity(Intent(requireContext(), CrearGuiaActivity::class.java))
        }
        return vista
    }

    override fun onResume() {
        super.onResume()
        // Se recarga al volver de otra pantalla (por si se ha creado o hundido una guía)
        actualizarSugerencias()
        cargarGuias()
        // Y se bajan de Firestore las guías nuevas del resto de la tripulación
        NubeGuias.descargar(requireContext()) {
            if (isAdded) {
                actualizarSugerencias()
                cargarGuias()
            }
        }
    }

    /** Sugerencias del buscador: los juegos que hay en la base de datos. */
    private fun actualizarSugerencias() {
        actvBuscar.setAdapter(
            ArrayAdapter(
                requireContext(), android.R.layout.simple_dropdown_item_1line,
                repositorio.obtenerNombresJuegos()
            )
        )
    }

    /** Lee las guías de SQLite y se queda con las que cumplen el filtro. */
    private fun cargarGuias() {
        val resultado = filtro.ordenar(repositorio.obtenerTodas().filter { filtro.cumple(it) })
        adapter.setGuias(resultado)

        var texto = "${resultado.size} mapas del tesoro encontrados"
        if (filtro.hayFiltrosActivos()) texto += " (con filtros)"
        tvResultados.text = texto
    }

    /** La X roja: saca la guía del botín, con opción de deshacer. */
    private fun sacarDelBotin(guia: Guia) {
        repositorio.cambiarFavorita(guia.id, false)
        cargarGuias()
        Snackbar.make(requireView(), "Sacada de tu botín", Snackbar.LENGTH_LONG)
            .setAnchorView(requireActivity().findViewById<View>(R.id.bottomNav)) // encima del menú de abajo
            .setActionTextColor(ContextCompat.getColor(requireContext(), R.color.oro))
            .setAction("Deshacer") {
                repositorio.cambiarFavorita(guia.id, true)
                cargarGuias()
            }
            .show()
    }

    private fun abrirDetalle(guia: Guia) {
        val intent = Intent(requireContext(), DetalleGuiaActivity::class.java)
        intent.putExtra(DetalleGuiaActivity.EXTRA_ID, guia.id)
        startActivity(intent)
    }

    /** Diálogo personalizado (Custom Dialog) con Spinners y RadioGroup. */
    private fun mostrarDialogoFiltros() {
        val vistaDialogo = layoutInflater.inflate(R.layout.dialog_filtros, null)
        val spPlataforma = vistaDialogo.findViewById<Spinner>(R.id.spPlataforma)
        val spCategoria = vistaDialogo.findViewById<Spinner>(R.id.spCategoria)
        val rgDificultad = vistaDialogo.findViewById<RadioGroup>(R.id.rgDificultad)
        val spOrden = vistaDialogo.findViewById<Spinner>(R.id.spOrden)

        // Opciones: "Todas" + las de strings.xml
        val plataformas = listOf(Filtro.TODAS) + resources.getStringArray(R.array.plataformas)
        val categorias = listOf(Filtro.TODAS) + resources.getStringArray(R.array.categorias)
        spPlataforma.adapter = crearAdapterSpinner(plataformas)
        spCategoria.adapter = crearAdapterSpinner(categorias)
        spOrden.adapter = crearAdapterSpinner(Filtro.ORDENES)

        // Marcamos lo que ya estaba elegido
        spPlataforma.setSelection(plataformas.indexOf(filtro.plataforma))
        spCategoria.setSelection(categorias.indexOf(filtro.categoria))
        rgDificultad.check(idRadioDificultad(filtro.dificultad))
        spOrden.setSelection(Filtro.ORDENES.indexOf(filtro.orden))

        AlertDialog.Builder(requireContext())
            .setTitle("Filtrar el mapa")
            .setView(vistaDialogo)
            .setPositiveButton("Aplicar") { _, _ ->
                filtro.plataforma = spPlataforma.selectedItem.toString()
                filtro.categoria = spCategoria.selectedItem.toString()
                filtro.dificultad = dificultadDeRadio(rgDificultad.checkedRadioButtonId)
                filtro.orden = spOrden.selectedItem.toString()
                cargarGuias()
            }
            .setNeutralButton("Quitar filtros") { _, _ ->
                filtro.limpiar()
                cargarGuias()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun crearAdapterSpinner(opciones: List<String>): ArrayAdapter<String> {
        val a = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, opciones)
        a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        return a
    }

    private fun idRadioDificultad(dificultad: String) = when (dificultad) {
        "Fácil" -> R.id.rbFacil
        "Media" -> R.id.rbMedia
        "Difícil" -> R.id.rbDificil
        else -> R.id.rbTodas
    }

    private fun dificultadDeRadio(idRadio: Int) = when (idRadio) {
        R.id.rbFacil -> "Fácil"
        R.id.rbMedia -> "Media"
        R.id.rbDificil -> "Difícil"
        else -> Filtro.TODAS
    }
}
