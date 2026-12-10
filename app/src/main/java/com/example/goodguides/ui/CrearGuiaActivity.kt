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
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.goodguides.R
import com.example.goodguides.data.GuiaRepositorio
import com.example.goodguides.data.PreferenciasManager
import com.example.goodguides.model.Guia
import com.example.goodguides.util.ImagenUtils
import com.example.goodguides.util.NotificacionHelper
import com.example.goodguides.util.ajustarABarrasDelSistema
import com.google.android.material.appbar.MaterialToolbar
import java.util.Calendar

/**
 * Formulario para trazar (crear) una guía nueva.
 * Incluye DatePickerDialog, imagen de la galería con permiso y notificación al publicar.
 */
class CrearGuiaActivity : AppCompatActivity() {

    private lateinit var repositorio: GuiaRepositorio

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
    private var fecha = ""

    // 1) Abre la galería y devuelve la imagen elegida
    private val elegirImagen =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri -> imagenElegida(uri) }

    // 2) Pide el permiso para leer imágenes
    private val pedirPermisoImagenes =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
            if (concedido) elegirImagen.launch("image/*") else mostrarDialogoPermisoDenegado()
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

        toolbar.title = "Trazar un mapa nuevo"

        findViewById<View>(R.id.btnImagen).setOnClickListener { comprobarPermisoYElegirImagen() }
        btnFecha.setOnClickListener { mostrarDatePicker() }
        btnPublicar.setOnClickListener { publicar() }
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

    private fun comprobarPermisoYElegirImagen() {
        if (ContextCompat.checkSelfPermission(this, permisoImagenes()) == PackageManager.PERMISSION_GRANTED) {
            elegirImagen.launch("image/*")
        } else {
            pedirPermisoImagenes.launch(permisoImagenes())
        }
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

        val guia = Guia()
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

        guia.autor = PreferenciasManager(this).getUsuario().nombre
        repositorio.insertar(guia)
        NotificacionHelper.mostrarGuiaPublicada(this, titulo)
        Toast.makeText(this, "¡Guía enterrada en el mapa!", Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun dificultadElegida() = when (rgDificultad.checkedRadioButtonId) {
        R.id.rbMedia -> "Media"
        R.id.rbDificil -> "Difícil"
        else -> "Fácil"
    }
}
