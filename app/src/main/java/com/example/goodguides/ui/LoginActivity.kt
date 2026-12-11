package com.example.goodguides.ui

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.goodguides.MainActivity
import com.example.goodguides.R
import com.example.goodguides.data.PreferenciasManager
import com.example.goodguides.data.Sesion
import com.example.goodguides.util.ajustarABarrasDelSistema
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest

/**
 * Pantalla para iniciar sesión o crear una cuenta con correo y contraseña
 * (Firebase Authentication). Si ya hay sesión, MainActivity ni siquiera la abre.
 */
class LoginActivity : AppCompatActivity() {

    private lateinit var etNombre: EditText
    private lateinit var etCorreo: EditText
    private lateinit var etContrasena: EditText
    private lateinit var btnEntrar: Button
    private lateinit var btnCambiarModo: Button
    private lateinit var tvTitulo: TextView
    private lateinit var pbLogin: ProgressBar

    private val auth = FirebaseAuth.getInstance()
    private var creandoCuenta = false // false = iniciar sesión, true = cuenta nueva

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        findViewById<View>(R.id.main).ajustarABarrasDelSistema()

        etNombre = findViewById(R.id.etNombreLogin)
        etCorreo = findViewById(R.id.etCorreo)
        etContrasena = findViewById(R.id.etContrasena)
        btnEntrar = findViewById(R.id.btnEntrar)
        btnCambiarModo = findViewById(R.id.btnCambiarModo)
        tvTitulo = findViewById(R.id.tvTituloLogin)
        pbLogin = findViewById(R.id.pbLogin)

        btnEntrar.setOnClickListener { entrar() }
        btnCambiarModo.setOnClickListener { cambiarModo() }
        findViewById<View>(R.id.tvOlvido).setOnClickListener { recuperarContrasena() }
    }

    /** Pasa de "iniciar sesión" a "crear cuenta" y al revés. */
    private fun cambiarModo() {
        creandoCuenta = !creandoCuenta
        etNombre.visibility = if (creandoCuenta) View.VISIBLE else View.GONE
        tvTitulo.text = if (creandoCuenta) "Únete a la tripulación" else "¡Sube a bordo, marinero!"
        btnEntrar.text = if (creandoCuenta) "🏴‍☠️  Crear mi cuenta" else "⚓  Entrar"
        btnCambiarModo.text =
            if (creandoCuenta) "Ya tengo cuenta: entrar" else "¿Nuevo en el barco? Crea tu cuenta"
    }

    private fun entrar() {
        val nombre = etNombre.text.toString().trim()
        val correo = etCorreo.text.toString().trim()
        val contrasena = etContrasena.text.toString()

        // Validación de los campos
        var correcto = true
        if (creandoCuenta && nombre.isEmpty()) {
            etNombre.error = "Todo pirata necesita un nombre"
            correcto = false
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            etCorreo.error = "Ese correo no es válido"
            correcto = false
        }
        if (contrasena.length < 6) {
            etContrasena.error = "Mínimo 6 caracteres"
            correcto = false
        }
        if (!correcto) return

        cargando(true)
        if (creandoCuenta) {
            auth.createUserWithEmailAndPassword(correo, contrasena)
                .addOnSuccessListener { resultado ->
                    // Guardamos el nombre de pirata en el perfil de Firebase
                    resultado.user?.updateProfile(userProfileChangeRequest { displayName = nombre })
                    abrirApp(nombre)
                }
                .addOnFailureListener { error -> mostrarError(error) }
        } else {
            auth.signInWithEmailAndPassword(correo, contrasena)
                .addOnSuccessListener { abrirApp(Sesion.nombre()) }
                .addOnFailureListener { error -> mostrarError(error) }
        }
    }

    private fun recuperarContrasena() {
        val correo = etCorreo.text.toString().trim()
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            etCorreo.error = "Escribe aquí tu correo y vuelve a pulsar"
            return
        }
        auth.sendPasswordResetEmail(correo)
            .addOnSuccessListener {
                Toast.makeText(this, "Te hemos enviado un correo para cambiarla", Toast.LENGTH_LONG).show()
            }
            .addOnFailureListener { error -> mostrarError(error) }
    }

    /** Guarda el nombre para el resto de pantallas y abre el mapa. */
    private fun abrirApp(nombre: String) {
        PreferenciasManager(this).guardarNombre(nombre)
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    private fun mostrarError(error: Exception) {
        cargando(false)
        Toast.makeText(this, "¡Rayos! ${error.localizedMessage}", Toast.LENGTH_LONG).show()
    }

    private fun cargando(si: Boolean) {
        pbLogin.visibility = if (si) View.VISIBLE else View.GONE
        btnEntrar.isEnabled = !si
        btnCambiarModo.isEnabled = !si
    }
}
