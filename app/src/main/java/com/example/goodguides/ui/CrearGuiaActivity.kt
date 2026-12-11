package com.example.goodguides.ui

import android.Manifest
import android.app.DatePickerDialog
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.addCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.goodguides.R
import com.example.goodguides.data.GuiaRepositorio
import com.example.goodguides.data.NubeGuias
import com.example.goodguides.data.PreferenciasManager
import com.example.goodguides.model.Guia
import com.example.goodguides.util.ImagenUtils
import com.example.goodguides.util.NotificacionHelper
import com.example.goodguides.util.ajustarABarrasDelSistema
import com.google.android.material.appbar.MaterialToolbar
import java.util.Calendar

/**
 * Formulario para trazar (crear) una guía nueva o corregir (editar) una propia.
 * Incluye DatePickerDialog, imagen de la galería con permiso y notificación al publicar.
 */
class CrearGuiaActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID_EDITAR = "id_editar"
    }

    private lateinit var repositorio: GuiaRepositorio
    private var guiaEditando: Guia? = null // null si es una guía nueva

    private lateinit var ivPortada: ImageView
    private lateinit var etTitulo: EditText
    private lateinit var actvJuego: AutoCompleteTextView
    private lateinit var spCategoria: Spinner
    private lateinit var spPlataforma: Spinner
    private lateinit var rgDificultad: RadioGroup
    private lateinit var etDescripcion: EditText
    private lateinit var etPasos: EditText
    private lateinit var etConsejos: EditText
    private lateinit var cbSpoilers: CheckBox
    private lateinit var btnFecha: Button

    private var rutaImagen: String? = null
    private val fotos = mutableListOf<String>() // Fotos extra de la ruta
    private var quiereFotos = false             // true: el usuario pulsó "Añadir fotos"
    private lateinit var llFotos: LinearLayout
    private var fecha = ""

    // 1) Abre la galería y devuelve la imagen elegida
    private val elegirImagen =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri -> imagenElegida(uri) }

    // 2) Abre la galería para elegir varias fotos de la ruta
    private val elegirFotos =
        registerForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris -> fotosElegidas(uris) }

    // 3) Pide el permiso para leer imágenes
    private val pedirPermisoImagenes =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
            if (concedido) abrirGaleria() else mostrarDialogoPermisoDenegado()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_crear_guia)
        findViewById<View>(R.id.main).ajustarABarrasDelSistema()

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationIcon(R.drawable.ic_atras)
        toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        repositorio = GuiaRepositorio(this)

        ivPortada = findViewById(R.id.ivPortada)
        etTitulo = findViewById(R.id.etTitulo)
        actvJuego = findViewById(R.id.actvJuego)
        spCategoria = findViewById(R.id.spCategoria)
        spPlataforma = findViewById(R.id.spPlataforma)
        rgDificultad = findViewById(R.id.rgDificultad)
        etDescripcion = findViewById(R.id.etDescripcion)
        etPasos = findViewById(R.id.etPasos)
        etConsejos = findViewById(R.id.etConsejos)
        cbSpoilers = findViewById(R.id.cbSpoilers)
        btnFecha = findViewById(R.id.btnFecha)
        llFotos = findViewById(R.id.llFotos)
        val btnPublicar = findViewById<Button>(R.id.btnPublicar)

        // Sugerencias con los juegos que ya hay en la app
        actvJuego.setAdapter(
            ArrayAdapter(
                this, android.R.layout.simple_dropdown_item_1line,
                repositorio.obtenerNombresJuegos()
            )
        )

        ImagenUtils.cargarPortada(ivPortada, null)
        ponerFecha(Calendar.getInstance())

        // ¿Venimos a editar una guía que ya existe?
        val idEditar = intent.getLongExtra(EXTRA_ID_EDITAR, -1)
        if (idEditar != -1L) guiaEditando = repositorio.obtenerPorId(idEditar)

        val editando = guiaEditando
        if (editando != null) {
            toolbar.title = "Corregir el mapa"
            btnPublicar.text = "⚓  Guardar cambios"
            rellenarFormulario(editando)
        } else {
            toolbar.title = "Trazar un mapa nuevo"
        }

        findViewById<View>(R.id.btnImagen).setOnClickListener { comprobarPermisoYAbrir(paraFotos = false) }
        findViewById<View>(R.id.btnFotos).setOnClickListener { comprobarPermisoYAbrir(paraFotos = true) }
        btnFecha.setOnClickListener { mostrarDatePicker() }
        btnPublicar.setOnClickListener { publicar() }

        // Si sale con el formulario a medias, le preguntamos antes
        onBackPressedDispatcher.addCallback(this) {
            if (hayDatosEscritos()) confirmarSalir() else finish()
        }
    }

    private fun rellenarFormulario(g: Guia) {
        etTitulo.setText(g.titulo)
        actvJuego.setText(g.juego)
        seleccionarEnSpinner(spCategoria, R.array.categorias, g.categoria)
        seleccionarEnSpinner(spPlataforma, R.array.plataformas, g.plataforma)
        rgDificultad.check(
            when (g.dificultad) {
                "Media" -> R.id.rbMedia
                "Difícil" -> R.id.rbDificil
                else -> R.id.rbFacil
            }
        )
        etDescripcion.setText(g.descripcion)
        etPasos.setText(g.pasos)
        etConsejos.setText(g.consejos)
        cbSpoilers.isChecked = g.spoilers
        fecha = g.fecha
        btnFecha.text = "📅  Fecha: $fecha"
        rutaImagen = g.imagen
        ImagenUtils.cargarPortada(ivPortada, rutaImagen)
        fotos.addAll(g.listaFotos())
        mostrarFotos()
    }

    private fun seleccionarEnSpinner(spinner: Spinner, idArray: Int, valor: String) {
        val posicion = resources.getStringArray(idArray).indexOf(valor)
        if (posicion >= 0) spinner.setSelection(posicion)
    }

    // ---------- Fecha (DatePickerDialog) ----------

    private fun mostrarDatePicker() {
        val hoy = Calendar.getInstance()
        val dialogo = DatePickerDialog(
            this, { _, anio, mes, dia ->
                val elegida = Calendar.getInstance()
                elegida.set(anio, mes, dia)
                ponerFecha(elegida)
            },
            hoy.get(Calendar.YEAR), hoy.get(Calendar.MONTH), hoy.get(Calendar.DAY_OF_MONTH)
        )
        // No se puede publicar con fecha futura
        dialogo.datePicker.maxDate = System.currentTimeMillis()
        dialogo.show()
    }

    private fun ponerFecha(c: Calendar) {
        fecha = "%02d/%02d/%04d".format(
            c.get(Calendar.DAY_OF_MONTH), c.get(Calendar.MONTH) + 1, c.get(Calendar.YEAR)
        )
        btnFecha.text = "📅  Fecha: $fecha"
    }

    // ---------- Imagen y permisos ----------

    /** Permiso necesario según la versión de Android. */
    private fun permisoImagenes() =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) Manifest.permission.READ_MEDIA_IMAGES
        else Manifest.permission.READ_EXTERNAL_STORAGE

    private fun comprobarPermisoYAbrir(paraFotos: Boolean) {
        quiereFotos = paraFotos
        if (ContextCompat.checkSelfPermission(this, permisoImagenes()) == PackageManager.PERMISSION_GRANTED) {
            abrirGaleria()
        } else {
            pedirPermisoImagenes.launch(permisoImagenes())
        }
    }

    private fun abrirGaleria() {
        if (quiereFotos) elegirFotos.launch("image/*") else elegirImagen.launch("image/*")
    }

    private fun imagenElegida(uri: Uri?) {
        if (uri == null) return // El usuario ha cancelado
        val ruta = ImagenUtils.copiarAMemoriaInterna(this, uri)
        if (ruta == null) {
            Toast.makeText(this, "No se ha podido cargar la imagen", Toast.LENGTH_SHORT).show()
            return
        }
        rutaImagen = ruta
        ImagenUtils.cargarPortada(ivPortada, ruta)
    }

    private fun fotosElegidas(uris: List<Uri>) {
        for (uri in uris) {
            ImagenUtils.copiarAMemoriaInterna(this, uri)?.let { fotos.add(it) }
        }
        mostrarFotos()
    }

    /** Miniaturas de las fotos elegidas; al pulsar una se pregunta si quitarla. */
    private fun mostrarFotos() {
        llFotos.removeAllViews()
        val densidad = resources.displayMetrics.density
        for (foto in fotos) {
            val iv = ImageView(this)
            val params = LinearLayout.LayoutParams((120 * densidad).toInt(), (80 * densidad).toInt())
            params.setMargins(0, (8 * densidad).toInt(), (8 * densidad).toInt(), 0)
            iv.layoutParams = params
            iv.setBackgroundResource(R.drawable.fondo_portada)
            ImagenUtils.cargarPortada(iv, foto)
            iv.setOnClickListener {
                AlertDialog.Builder(this)
                    .setTitle("¿Tirar esta foto por la borda?")
                    .setPositiveButton("Quitar") { _, _ ->
                        fotos.remove(foto)
                        mostrarFotos()
                    }
                    .setNegativeButton("Cancelar", null)
                    .show()
            }
            llFotos.addView(iv)
        }
    }

    private fun mostrarDialogoPermisoDenegado() {
        AlertDialog.Builder(this)
            .setTitle("Sin catalejo no hay portada")
            .setMessage(
                "Para añadir una portada, Good Guides necesita acceder a tus imágenes. " +
                        "Puedes activarlo en Ajustes > Aplicaciones > Good Guides > Permisos."
            )
            .setPositiveButton("Entendido", null)
            .show()
    }

    // ---------- Guardar ----------

    private fun publicar() {
        val titulo = etTitulo.text.toString().trim()
        val juego = actvJuego.text.toString().trim()
        val pasos = etPasos.text.toString().trim()

        // Validación de los campos obligatorios
        var correcto = true
        if (titulo.isEmpty()) {
            etTitulo.error = "Todo mapa necesita un título"
            correcto = false
        }
        if (juego.isEmpty()) {
            actvJuego.error = "Indica el videojuego"
            correcto = false
        }
        if (pasos.isEmpty()) {
            etPasos.error = "Escribe al menos un paso de la ruta"
            correcto = false
        }
        if (!correcto) return

        val guia = guiaEditando ?: Guia()
        guia.titulo = titulo
        guia.juego = juego
        guia.categoria = spCategoria.selectedItem.toString()
        guia.plataforma = spPlataforma.selectedItem.toString()
        guia.dificultad = dificultadElegida()
        guia.descripcion = etDescripcion.text.toString().trim()
        guia.pasos = pasos
        guia.consejos = etConsejos.text.toString().trim()
        guia.spoilers = cbSpoilers.isChecked
        guia.fecha = fecha
        guia.imagen = rutaImagen
        guia.fotos = fotos.joinToString("\n")

        if (guiaEditando != null) {
            repositorio.actualizar(guia)
            Toast.makeText(this, "Mapa corregido", Toast.LENGTH_SHORT).show()
        } else {
            guia.autor = PreferenciasManager(this).getUsuario().nombre
            guia.id = repositorio.insertar(guia)
            NotificacionHelper.mostrarGuiaPublicada(this, titulo)
            Toast.makeText(this, "¡Guía enterrada en el mapa!", Toast.LENGTH_SHORT).show()
        }
        // Y se sube a Firestore para que la vea el resto de la tripulación
        NubeGuias.subir(this, guia)
        finish()
    }

    private fun dificultadElegida() = when (rgDificultad.checkedRadioButtonId) {
        R.id.rbMedia -> "Media"
        R.id.rbDificil -> "Difícil"
        else -> "Fácil"
    }

    private fun hayDatosEscritos() =
        etTitulo.text.isNotBlank() || etPasos.text.isNotBlank()

    /** AlertDialog para no perder lo escrito sin querer. */
    private fun confirmarSalir() {
        AlertDialog.Builder(this)
            .setTitle("¿Abandonar el barco?")
            .setMessage("Si sales ahora se perderá lo que has escrito.")
            .setPositiveButton("Abandonar") { _, _ -> finish() }
            .setNegativeButton("Seguir escribiendo", null)
            .show()
    }
}
