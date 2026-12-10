package com.example.goodguides

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.goodguides.ui.AjustesActivity
import com.example.goodguides.ui.CatalogoFragment
import com.example.goodguides.ui.FavoritosFragment
import com.example.goodguides.ui.PerfilFragment
import com.example.goodguides.util.ajustarABarrasDelSistema
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomnavigation.BottomNavigationView

/**
 * Pantalla principal. Tiene la barra superior (con OptionsMenu) y el menú
 * inferior (BottomNavigationView) que cambia entre Mapa, Mi botín y Capitán.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var toolbar: MaterialToolbar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
                else -> mostrarFragment(CatalogoFragment(), "Good Guides")
            }
            true
        }

        // La primera vez que se abre se muestra el mapa (catálogo)
        if (savedInstanceState == null) {
            bottomNav.selectedItemId = R.id.nav_mapa
        }
    }

    private fun mostrarFragment(fragment: Fragment, titulo: String) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.contenedor, fragment)
            .commit()
        toolbar.title = titulo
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
            else -> super.onOptionsItemSelected(item)
        }
    }
}
