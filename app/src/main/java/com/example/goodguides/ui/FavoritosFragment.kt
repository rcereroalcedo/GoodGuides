package com.example.goodguides.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.goodguides.R
import com.example.goodguides.adapter.GuiaAdapter
import com.example.goodguides.data.GuiaRepositorio

/**
 * Mi botín: las guías que el usuario ha guardado como favoritas.
 * Se guardan en SQLite, así que no se pierden al cerrar la app.
 */
class FavoritosFragment : Fragment() {

    private lateinit var repositorio: GuiaRepositorio
    private lateinit var adapter: GuiaAdapter
    private lateinit var llVacio: View

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        val vista = inflater.inflate(R.layout.fragment_favoritos, container, false)

        repositorio = GuiaRepositorio(requireContext())
        llVacio = vista.findViewById(R.id.llVacio)

        val rv = vista.findViewById<RecyclerView>(R.id.rvFavoritas)
        rv.layoutManager = LinearLayoutManager(requireContext())
        adapter = GuiaAdapter { guia ->
            val intent = Intent(requireContext(), DetalleGuiaActivity::class.java)
            intent.putExtra(DetalleGuiaActivity.EXTRA_ID, guia.id)
            startActivity(intent)
        }
        rv.adapter = adapter
        return vista
    }

    override fun onResume() {
        super.onResume()
        // Recargamos por si se ha sacado alguna guía del botín desde el detalle
        val favoritas = repositorio.obtenerFavoritas()
        adapter.setGuias(favoritas)
        llVacio.visibility = if (favoritas.isEmpty()) View.VISIBLE else View.GONE
    }
}
