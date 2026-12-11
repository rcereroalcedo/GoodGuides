package com.example.goodguides.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.goodguides.R
import com.example.goodguides.adapter.GuiaAdapter
import com.example.goodguides.data.GuiaRepositorio
import com.example.goodguides.data.PreferenciasManager
import com.example.goodguides.data.Sesion
import com.example.goodguides.model.Usuario

/**
 * Camarote del capitán: nombre de pirata (SharedPreferences),
 * cuaderno de bitácora (estadísticas), rango (ProgressBar) y mapas creados.
 */
class PerfilFragment : Fragment() {

    private lateinit var repositorio: GuiaRepositorio
    private lateinit var prefs: PreferenciasManager
    private lateinit var adapter: GuiaAdapter
    private lateinit var tvSaludo: TextView
    private lateinit var tvEstadisticas: TextView
    private lateinit var tvRango: TextView
    private lateinit var tvSinGuias: TextView
    private lateinit var etNombre: EditText
    private lateinit var pbNivel: ProgressBar

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        val vista = inflater.inflate(R.layout.fragment_perfil, container, false)

        repositorio = GuiaRepositorio(requireContext())
        prefs = PreferenciasManager(requireContext())

        tvSaludo = vista.findViewById(R.id.tvSaludo)
        vista.findViewById<TextView>(R.id.tvCorreo).text = "📧 ${Sesion.correo()}"
        tvEstadisticas = vista.findViewById(R.id.tvEstadisticas)
        tvRango = vista.findViewById(R.id.tvRango)
        tvSinGuias = vista.findViewById(R.id.tvSinGuias)
        etNombre = vista.findViewById(R.id.etNombre)
        pbNivel = vista.findViewById(R.id.pbNivel)

        val rv = vista.findViewById<RecyclerView>(R.id.rvMisGuias)
        rv.layoutManager = LinearLayoutManager(requireContext())
        adapter = GuiaAdapter { guia ->
            val intent = Intent(requireContext(), DetalleGuiaActivity::class.java)
            intent.putExtra(DetalleGuiaActivity.EXTRA_ID, guia.id)
            startActivity(intent)
        }
        rv.adapter = adapter

        etNombre.setText(prefs.getUsuario().nombre)
        vista.findViewById<View>(R.id.btnGuardarNombre).setOnClickListener { guardarNombre() }
        return vista
    }

    override fun onResume() {
        super.onResume()
        cargarDatos()
    }

    private fun guardarNombre() {
        val nombre = etNombre.text.toString().trim()
        if (nombre.isEmpty()) {
            etNombre.error = "Todo pirata necesita un nombre"
            return
        }
        prefs.guardarNombre(nombre)
        Sesion.cambiarNombre(nombre) // también en Firebase, para las guías y mensajes nuevos
        Toast.makeText(requireContext(), "¡Bienvenido a bordo, $nombre!", Toast.LENGTH_SHORT).show()
        cargarDatos()
    }

    private fun cargarDatos() {
        val usuario = prefs.getUsuario()
        val propias = repositorio.obtenerPropias()
        val numFavoritas = repositorio.obtenerFavoritas().size

        tvSaludo.text = "¡Ahoy, ${usuario.nombre}!"
        tvEstadisticas.text = "🗺  Mapas trazados: ${propias.size}\n" +
                "💰  Tesoros en mi botín: $numFavoritas"

        // El rango sube con cada guía creada (máximo 10)
        val nivel = minOf(propias.size, 10)
        pbNivel.progress = nivel
        tvRango.text = "Rango: ${Usuario.calcularRango(propias.size)} ($nivel/10)"

        adapter.setGuias(propias)
        tvSinGuias.visibility = if (propias.isEmpty()) View.VISIBLE else View.GONE
    }
}
