package com.example.goodguides.ui

import android.os.Bundle
import android.widget.SeekBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.goodguides.R
import com.example.goodguides.data.PreferenciasManager
import com.example.goodguides.util.ajustarABarrasDelSistema
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.materialswitch.MaterialSwitch

/**
 * Ajustes del barco: modo noche (Switch) y tamaño de la letra (SeekBar).
 * Se guardan en SharedPreferences.
 */
class AjustesActivity : AppCompatActivity() {

    private lateinit var prefs: PreferenciasManager
    private lateinit var tvEjemplo: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_ajustes)
        findViewById<android.view.View>(R.id.main).ajustarABarrasDelSistema()

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.title = "Ajustes del barco"
        toolbar.setNavigationIcon(R.drawable.ic_atras)
        toolbar.setNavigationOnClickListener { finish() }

        prefs = PreferenciasManager(this)
        val usuario = prefs.getUsuario()

        val swModoOscuro = findViewById<MaterialSwitch>(R.id.swModoOscuro)
        val sbTamano = findViewById<SeekBar>(R.id.sbTamanoTexto)
        tvEjemplo = findViewById(R.id.tvEjemplo)

        // Valores guardados
        swModoOscuro.isChecked = usuario.modoOscuro
        sbTamano.max = PreferenciasManager.TAMANO_TEXTO_MAX - PreferenciasManager.TAMANO_TEXTO_MIN
        sbTamano.progress = usuario.tamanoTexto - PreferenciasManager.TAMANO_TEXTO_MIN
        actualizarEjemplo(usuario.tamanoTexto)

        // Al cambiar el Switch se guarda y se aplica el tema al momento
        swModoOscuro.setOnCheckedChangeListener { _, activado -> prefs.guardarModoOscuro(activado) }

        sbTamano.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progreso: Int, delUsuario: Boolean) {
                val tamano = PreferenciasManager.TAMANO_TEXTO_MIN + progreso
                actualizarEjemplo(tamano)
                prefs.guardarTamanoTexto(tamano)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar) {}
            override fun onStopTrackingTouch(seekBar: SeekBar) {}
        })
    }

    private fun actualizarEjemplo(tamano: Int) {
        tvEjemplo.textSize = tamano.toFloat()
        tvEjemplo.text = "Así se leerán los pasos de la ruta hasta el tesoro ($tamano sp)."
    }
}
