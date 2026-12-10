package com.example.goodguides.ui

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.goodguides.R
import com.example.goodguides.data.GuiaRepositorio
import com.example.goodguides.data.PreferenciasManager
import com.example.goodguides.model.Guia
import com.example.goodguides.util.ImagenUtils
import com.example.goodguides.util.ajustarABarrasDelSistema
import com.google.android.material.appbar.MaterialToolbar

/**
 * El mapa del tesoro completo: portada, ruta (pasos), consejos, valoración
 * (RatingBar) y guardar en el botín.
 */
class DetalleGuiaActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "id_guia"
    }

    private lateinit var repositorio: GuiaRepositorio
    private var guia: Guia? = null
    private var idGuia = -1L

    private lateinit var ivPortada: ImageView
    private lateinit var tvTitulo: TextView
    private lateinit var tvJuego: TextView
    private lateinit var tvMeta: TextView
    private lateinit var tvMedia: TextView
    private lateinit var tvSpoilers: TextView
    private lateinit var tvDescripcion: TextView
    private lateinit var tvConsejos: TextView
    private lateinit var llPasos: LinearLayout
    private lateinit var rbMedia: RatingBar
    private lateinit var rbMiValoracion: RatingBar
    private lateinit var btnFavorita: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detalle_guia)
        findViewById<View>(R.id.main).ajustarABarrasDelSistema()

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        title = "Mapa del tesoro"
        toolbar.setNavigationIcon(R.drawable.ic_atras)
        toolbar.setNavigationOnClickListener { finish() }

        repositorio = GuiaRepositorio(this)
        idGuia = intent.getLongExtra(EXTRA_ID, -1)

        ivPortada = findViewById(R.id.ivPortada)
        tvTitulo = findViewById(R.id.tvTitulo)
        tvJuego = findViewById(R.id.tvJuego)
        tvMeta = findViewById(R.id.tvMeta)
        tvMedia = findViewById(R.id.tvMedia)
        tvSpoilers = findViewById(R.id.tvSpoilers)
        tvDescripcion = findViewById(R.id.tvDescripcion)
        tvConsejos = findViewById(R.id.tvConsejos)
        llPasos = findViewById(R.id.llPasos)
        rbMedia = findViewById(R.id.rbMedia)
        rbMiValoracion = findViewById(R.id.rbMiValoracion)
        btnFavorita = findViewById(R.id.btnFavorita)

        // Cuando el usuario valora la guía se guarda en la base de datos
        rbMiValoracion.setOnRatingBarChangeListener { _, valor, delUsuario ->
            val g = guia
            if (delUsuario && g != null) {
                repositorio.guardarMiValoracion(g.id, valor)
                g.miValoracion = valor
                mostrarMedia(g)
                Toast.makeText(this, "¡Gracias por tu valoración, marinero!", Toast.LENGTH_SHORT).show()
            }
        }

        btnFavorita.setOnClickListener { cambiarFavorita() }
    }

    override fun onResume() {
        super.onResume()
        // Se carga en onResume para ver los cambios al volver de "Editar"
        val g = repositorio.obtenerPorId(idGuia)
        if (g == null) {
            finish()
            return
        }
        guia = g
        mostrarGuia(g)
    }

    private fun mostrarGuia(g: Guia) {
        val tamanoTexto = PreferenciasManager(this).getUsuario().tamanoTexto.toFloat()

        ImagenUtils.cargarPortada(ivPortada, g.imagen)
        tvTitulo.text = g.titulo
        tvJuego.text = g.juego
        tvMeta.text = "Por ${g.autor} · ${g.fecha}\n" +
                "${g.categoria} · ${g.plataforma} · Dificultad ${g.dificultad}"
        tvSpoilers.visibility = if (g.spoilers) View.VISIBLE else View.GONE

        tvDescripcion.text = g.descripcion
        tvDescripcion.textSize = tamanoTexto
        tvConsejos.text = g.consejos
        tvConsejos.textSize = tamanoTexto

        // Una fila (item_paso.xml) por cada paso de la ruta
        llPasos.removeAllViews()
        for (paso in g.listaPasos()) {
            val fila = layoutInflater.inflate(R.layout.item_paso, llPasos, false)
            fila.findViewById<TextView>(R.id.tvNumero).text = paso.numero.toString()
            val tvTexto = fila.findViewById<TextView>(R.id.tvTextoPaso)
            tvTexto.text = paso.texto
            tvTexto.textSize = tamanoTexto
            llPasos.addView(fila)
        }

        rbMiValoracion.rating = g.miValoracion
        mostrarMedia(g)
        actualizarBotonFavorita(g)
    }

    private fun mostrarMedia(g: Guia) {
        rbMedia.rating = g.valoracionMostrada()
        val votos = g.numVotos + if (g.miValoracion > 0) 1 else 0
        tvMedia.text = "%.1f (%d votos)".format(g.valoracionMostrada(), votos)
    }

    private fun cambiarFavorita() {
        val g = guia ?: return
        g.favorita = !g.favorita
        repositorio.cambiarFavorita(g.id, g.favorita)
        actualizarBotonFavorita(g)
        val mensaje = if (g.favorita) "¡Guardada en tu botín!" else "Sacada de tu botín"
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }

    private fun actualizarBotonFavorita(g: Guia) {
        btnFavorita.text = if (g.favorita) "Sacar de mi botín" else "💰  Guardar en mi botín"
    }
}
