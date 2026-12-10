package com.example.goodguides.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.goodguides.R
import com.example.goodguides.data.PreferenciasManager

/**
 * Camarote del capitán: nombre de pirata guardado en SharedPreferences.
 */
class PerfilFragment : Fragment() {

    private lateinit var prefs: PreferenciasManager
    private lateinit var tvSaludo: TextView
    private lateinit var etNombre: EditText

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        val vista = inflater.inflate(R.layout.fragment_perfil, container, false)

        prefs = PreferenciasManager(requireContext())
        tvSaludo = vista.findViewById(R.id.tvSaludo)
        etNombre = vista.findViewById(R.id.etNombre)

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
        Toast.makeText(requireContext(), "¡Bienvenido a bordo, $nombre!", Toast.LENGTH_SHORT).show()
        cargarDatos()
    }

    private fun cargarDatos() {
        tvSaludo.text = "¡Ahoy, ${prefs.getUsuario().nombre}!"
    }
}
