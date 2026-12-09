package com.example.goodguides.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.goodguides.R
import com.example.goodguides.adapter.GuiaAdapter
import com.example.goodguides.data.GuiaRepositorio
import com.example.goodguides.model.Guia
import com.google.android.material.floatingactionbutton.FloatingActionButton

/**
 * El mapa (catálogo): lista todas las guías en un RecyclerView.
 */
class CatalogoFragment : Fragment() {

    private lateinit var repositorio: GuiaRepositorio
    private lateinit var adapter: GuiaAdapter
    private lateinit var tvResultados: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        val vista = inflater.inflate(R.layout.fragment_catalogo, container, false)

        repositorio = GuiaRepositorio(requireContext())
        tvResultados = vista.findViewById(R.id.tvResultados)

        // Lista de guías
        val rvGuias = vista.findViewById<RecyclerView>(R.id.rvGuias)
        rvGuias.layoutManager = LinearLayoutManager(requireContext())
        adapter = GuiaAdapter { guia -> abrirDetalle(guia) }
        rvGuias.adapter = adapter

        vista.findViewById<FloatingActionButton>(R.id.fabCrear).setOnClickListener {
            startActivity(Intent(requireContext(), CrearGuiaActivity::class.java))
        }
        return vista
    }

    override fun onResume() {
        super.onResume()
        // Se recarga al volver de otra pantalla (por si se ha creado o hundido una guía)
        cargarGuias()
    }

    /** Lee las guías de SQLite y las pone en la lista. */
    private fun cargarGuias() {
        val resultado = repositorio.obtenerTodas()
        adapter.setGuias(resultado)
        tvResultados.text = "${resultado.size} mapas del tesoro encontrados"
    }

    private fun abrirDetalle(guia: Guia) {
        val intent = Intent(requireContext(), DetalleGuiaActivity::class.java)
        intent.putExtra(DetalleGuiaActivity.EXTRA_ID, guia.id)
        startActivity(intent)
    }
}
