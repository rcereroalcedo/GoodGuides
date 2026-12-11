package com.example.goodguides.ui

import android.content.Intent
import android.graphics.Paint
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.goodguides.R
import com.example.goodguides.data.ComentariosNube
import com.example.goodguides.data.GuiaRepositorio
import com.example.goodguides.data.NubeGuias
import com.example.goodguides.data.PreferenciasManager
import com.example.goodguides.model.Comentario
import com.example.goodguides.model.Guia
import com.example.goodguides.util.ImagenUtils
import com.example.goodguides.util.ajustarABarrasDelSistema
import com.google.android.material.appbar.MaterialToolbar

/**
 * El mapa del tesoro completo: portada, ruta (pasos), consejos, valoración
 * (RatingBar), guardar en el botín, compartir y, si es propia, editar o hundir.
 * También se pueden marcar los pasos hechos y dejar mensajes en botella (comentarios).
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
    private lateinit var llFotos: LinearLayout
    private lateinit var llSeccionFotos: LinearLayout
    private lateinit var rbMedia: RatingBar
    private lateinit var rbMiValoracion: RatingBar
    private lateinit var btnFavorita: Button
    private lateinit var tvProgreso: TextView
    private lateinit var llComentarios: LinearLayout
    private lateinit var etComentario: EditText
    private lateinit var prefs: PreferenciasManager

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
        llFotos = findViewById(R.id.llFotos)
        llSeccionFotos = findViewById(R.id.llSeccionFotos)
        rbMedia = findViewById(R.id.rbMedia)
        rbMiValoracion = findViewById(R.id.rbMiValoracion)
        btnFavorita = findViewById(R.id.btnFavorita)
        tvProgreso = findViewById(R.id.tvProgreso)
        llComentarios = findViewById(R.id.llComentarios)
        etComentario = findViewById(R.id.etComentario)
        prefs = PreferenciasManager(this)
        findViewById<View>(R.id.btnEnviarComentario).setOnClickListener { enviarComentario() }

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
        cargarComentarios(g)
        invalidateOptionsMenu()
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

        mostrarPasos(g, tamanoTexto)

        mostrarFotos(g)

        rbMiValoracion.rating = g.miValoracion
        mostrarMedia(g)
        actualizarBotonFavorita(g)
    }

    /**
     * Una fila (item_paso.xml) por cada paso de la ruta.
     * Al pulsar un paso se marca como hecho (se guarda en SharedPreferences).
     */
    private fun mostrarPasos(g: Guia, tamanoTexto: Float) {
        val clave = g.remotoId.ifEmpty { g.id.toString() }
        llPasos.removeAllViews()
        for (paso in g.listaPasos()) {
            val fila = layoutInflater.inflate(R.layout.item_paso, llPasos, false)
            val tvNumero = fila.findViewById<TextView>(R.id.tvNumero)
            val tvTexto = fila.findViewById<TextView>(R.id.tvTextoPaso)
            tvTexto.text = paso.texto
            tvTexto.textSize = tamanoTexto

            pintarPaso(tvNumero, tvTexto, paso.numero, prefs.pasoHecho(clave, paso.numero))
            fila.setOnClickListener {
                val hecho = !prefs.pasoHecho(clave, paso.numero)
                prefs.marcarPaso(clave, paso.numero, hecho)
                pintarPaso(tvNumero, tvTexto, paso.numero, hecho)
                actualizarProgreso(g, clave)
            }
            llPasos.addView(fila)
        }
        actualizarProgreso(g, clave)
    }

    /** Paso hecho: moneda con ✓ y texto tachado. */
    private fun pintarPaso(tvNumero: TextView, tvTexto: TextView, numero: Int, hecho: Boolean) {
        tvNumero.text = if (hecho) "✓" else numero.toString()
        tvTexto.alpha = if (hecho) 0.5f else 1f
        tvTexto.paintFlags = if (hecho) tvTexto.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        else tvTexto.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
    }

    private fun actualizarProgreso(g: Guia, clave: String) {
        val total = g.listaPasos().size
        val hechos = g.listaPasos().count { prefs.pasoHecho(clave, it.numero) }
        tvProgreso.text = when {
            hechos == 0 -> "Pulsa un paso cuando lo completes"
            hechos == total -> "🏆 ¡Tesoro encontrado! Has completado la ruta"
            else -> "Llevas $hechos de $total pasos"
        }
    }

    /** Lee los mensajes en botella de Firestore. */
    private fun cargarComentarios(g: Guia) {
        ComentariosNube.cargar(g) { comentarios ->
            if (isFinishing) return@cargar
            llComentarios.removeAllViews()
            if (comentarios.isEmpty()) {
                val vacio = TextView(this)
                vacio.text = "Aún no hay mensajes. ¡Lanza el primero!"
                vacio.setTypeface(android.graphics.Typeface.SERIF, android.graphics.Typeface.ITALIC)
                llComentarios.addView(vacio)
            }
            comentarios.forEach { anadirComentario(it) }
        }
    }

    private fun anadirComentario(c: Comentario) {
        val tv = TextView(this)
        tv.text = "🍾 ${c.autor} · ${c.fechaTexto()}\n${c.texto}"
        tv.typeface = android.graphics.Typeface.SERIF
        tv.setPadding(0, 8, 0, 8)
        llComentarios.addView(tv)
    }

    private fun enviarComentario() {
        val g = guia ?: return
        val texto = etComentario.text.toString().trim()
        if (texto.isEmpty()) {
            etComentario.error = "El mensaje está vacío"
            return
        }
        // Quitamos el "Aún no hay mensajes" si estaba
        if (llComentarios.childCount == 1 && (llComentarios.getChildAt(0) as TextView).text.startsWith("Aún")) {
            llComentarios.removeAllViews()
        }
        anadirComentario(ComentariosNube.enviar(g, texto))
        etComentario.text.clear()
        Toast.makeText(this, "¡Mensaje lanzado al mar!", Toast.LENGTH_SHORT).show()
    }

    /** Una miniatura por foto; al pulsarla se ve en grande en un diálogo. */
    private fun mostrarFotos(g: Guia) {
        val fotos = g.listaFotos()
        llSeccionFotos.visibility = if (fotos.isEmpty()) View.GONE else View.VISIBLE
        llFotos.removeAllViews()
        val densidad = resources.displayMetrics.density
        for (foto in fotos) {
            val iv = ImageView(this)
            val params = LinearLayout.LayoutParams((220 * densidad).toInt(), (130 * densidad).toInt())
            params.marginEnd = (10 * densidad).toInt()
            iv.layoutParams = params
            iv.setBackgroundResource(R.drawable.fondo_portada)
            ImagenUtils.cargarPortada(iv, foto)
            iv.setOnClickListener { verFotoEnGrande(foto) }
            llFotos.addView(iv)
        }
    }

    private fun verFotoEnGrande(foto: String) {
        val iv = ImageView(this)
        iv.adjustViewBounds = true
        ImagenUtils.cargarPortada(iv, foto)
        iv.scaleType = ImageView.ScaleType.FIT_CENTER
        val margen = (16 * resources.displayMetrics.density).toInt()
        iv.setPadding(margen, margen, margen, 0)
        AlertDialog.Builder(this)
            .setView(iv)
            .setPositiveButton("Cerrar", null)
            .show()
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
        invalidateOptionsMenu()
        val mensaje = if (g.favorita) "¡Guardada en tu botín!" else "Sacada de tu botín"
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }

    private fun actualizarBotonFavorita(g: Guia) {
        btnFavorita.text = if (g.favorita) "Sacar de mi botín" else "💰  Guardar en mi botín"
    }

    // ---------- Menú de la barra superior ----------

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_detalle, menu)
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        guia?.let { g ->
            // Cofre dorado si está en el botín
            menu.findItem(R.id.action_favorita)
                .setIcon(if (g.favorita) R.drawable.ic_cofre_oro else R.drawable.ic_cofre)
            // Solo se pueden editar o hundir las guías creadas por el usuario
            menu.findItem(R.id.action_editar).isVisible = g.propia
            menu.findItem(R.id.action_eliminar).isVisible = g.propia
        }
        return super.onPrepareOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        val g = guia ?: return super.onOptionsItemSelected(item)
        return when (item.itemId) {
            R.id.action_favorita -> {
                cambiarFavorita()
                true
            }
            R.id.action_compartir -> {
                compartir(g)
                true
            }
            R.id.action_editar -> {
                val intent = Intent(this, CrearGuiaActivity::class.java)
                intent.putExtra(CrearGuiaActivity.EXTRA_ID_EDITAR, g.id)
                startActivity(intent)
                true
            }
            R.id.action_eliminar -> {
                confirmarEliminar(g)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    /** Comparte la guía como texto con otras apps (WhatsApp, correo...). */
    private fun compartir(g: Guia) {
        val texto = buildString {
            append("🗺 ${g.titulo} (${g.juego})\n\n")
            g.listaPasos().forEach { append("$it\n") }
            append("\nCompartido desde Good Guides ⚓")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, texto)
        }
        startActivity(Intent.createChooser(intent, "Compartir mapa"))
    }

    /** AlertDialog de confirmación antes de borrar la guía. */
    private fun confirmarEliminar(g: Guia) {
        AlertDialog.Builder(this)
            .setTitle("¿Hundir esta guía?")
            .setMessage("\"${g.titulo}\" se irá al fondo del mar y no se podrá recuperar.")
            .setPositiveButton("Hundir") { _, _ ->
                repositorio.eliminar(g.id)
                NubeGuias.borrar(g) // también para el resto de la tripulación
                ImagenUtils.borrar(g.imagen)
                g.listaFotos().forEach { ImagenUtils.borrar(it) }
                Toast.makeText(this, "Guía hundida", Toast.LENGTH_SHORT).show()
                finish()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
