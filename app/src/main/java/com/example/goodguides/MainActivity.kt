package com.example.goodguides

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.View
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.goodguides.data.GuiaRepositorio
import com.example.goodguides.data.PreferenciasManager
import com.example.goodguides.data.Sesion
import com.example.goodguides.ui.AjustesActivity
import com.example.goodguides.ui.CatalogoFragment
import com.example.goodguides.ui.DetalleGuiaActivity
import com.example.goodguides.ui.FavoritosFragment
import com.example.goodguides.ui.LoginActivity
import com.example.goodguides.ui.PerfilFragment
import com.example.goodguides.util.NotificacionHelper
import com.example.goodguides.util.ajustarABarrasDelSistema
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomnavigation.BottomNavigationView

/**
 * Pantalla principal. Tiene la barra superior (con OptionsMenu) y el menú
 * inferior (BottomNavigationView) que cambia entre Mapa, Mi botín y Capitán.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var toolbar: MaterialToolbar

    // Lanzador para pedir el permiso de notificaciones (Android 13+)
    private val pedirPermisoNotificaciones =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
            if (!concedido) {
                Toast.makeText(this, "No recibirás avisos al publicar guías", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Sin sesión iniciada no se entra al barco: primero el login
        if (!Sesion.haySesion()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        findViewById<android.view.View>(R.id.main).ajustarABarrasDelSistema()

        toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_botin -> mostrarFragment(FavoritosFragment(), "Mi botín")
                R.id.nav_capitan -> mostrarFragment(PerfilFragment(), "Camarote del capitán")
                else -> mostrarFragment(CatalogoFragment(), null)
            }
            true
        }

        // La primera vez que se abre se muestra el mapa (catálogo)
        if (savedInstanceState == null) {
            bottomNav.selectedItemId = R.id.nav_mapa
        } else {
            // Al cambiar el modo noche la pantalla se vuelve a crear: se pone otra vez el título o el logo
            when (supportFragmentManager.findFragmentById(R.id.contenedor)) {
                is FavoritosFragment -> ponerTitulo("Mi botín")
                is PerfilFragment -> ponerTitulo("Camarote del capitán")
                else -> ponerTitulo(null)
            }
        }

        pedirPermisoNotificacionesSiHaceFalta()
    }

    /** titulo = null → en la barra se ve el logo en vez de un texto. */
    private fun mostrarFragment(fragment: Fragment, titulo: String?) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.contenedor, fragment)
            .commit()
        ponerTitulo(titulo)
    }

    private fun ponerTitulo(titulo: String?) {
        title = titulo ?: ""
        supportActionBar?.setDisplayShowTitleEnabled(titulo != null)
        findViewById<View>(R.id.ivLogo).visibility = if (titulo == null) View.VISIBLE else View.GONE
    }

    /** Pide el permiso POST_NOTIFICATIONS una sola vez y solo en Android 13 o superior. */
    private fun pedirPermisoNotificacionesSiHaceFalta() {
        val prefs = PreferenciasManager(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
            && !NotificacionHelper.tienePermiso(this)
            && !prefs.permisoNotificacionesPedido()
        ) {
            prefs.marcarPermisoNotificacionesPedido()
            pedirPermisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // ---------- Menú de opciones (OptionsMenu) ----------

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_principal, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_ajustes -> {
                startActivity(Intent(this, AjustesActivity::class.java))
                true
            }
            R.id.action_acerca_de -> {
                mostrarDialogoTripulacion()
                true
            }
            R.id.action_azar -> {
                abrirGuiaAlAzar()
                true
            }
            R.id.action_cerrar_sesion -> {
                confirmarCerrarSesion()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    /** Rumbo al azar: abre una guía cualquiera del mapa. */
    private fun abrirGuiaAlAzar() {
        val guia = GuiaRepositorio(this).obtenerTodas().randomOrNull()
        if (guia == null) {
            Toast.makeText(this, "El mapa está vacío", Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(this, DetalleGuiaActivity::class.java)
        intent.putExtra(DetalleGuiaActivity.EXTRA_ID, guia.id)
        startActivity(intent)
    }

    private fun confirmarCerrarSesion() {
        AlertDialog.Builder(this)
            .setTitle("¿Abandonar el barco?")
            .setMessage("Tendrás que volver a entrar con tu correo y contraseña.")
            .setPositiveButton("Abandonar") { _, _ ->
                Sesion.cerrar()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            }
            .setNegativeButton("Quedarme", null)
            .show()
    }

    /** AlertDialog con la información de la app y de la tripulación. */
    private fun mostrarDialogoTripulacion() {
        AlertDialog.Builder(this)
            .setTitle("Good Guides (GG)")
            .setIcon(R.drawable.ic_cofre_tesoro)
            .setMessage(
                "El mapa del tesoro de las guías de videojuegos.\n\n" +
                        "Proyecto PMDM · 2º DAM · 2026-2027\n\n" +
                        "La tripulación:\n" +
                        "⚓ Antonio Gil Cabrera (capitán)\n" +
                        "⚓ Juan María Aparicio Falcon\n" +
                        "⚓ Raúl Cerero Alcedo\n" +
                        "⚓ Nicolás Durán Rodríguez\n" +
                        "⚓ Álvaro Márquez Serrano"
            )
            .setPositiveButton("¡A la mar!", null)
            .show()
    }
}
