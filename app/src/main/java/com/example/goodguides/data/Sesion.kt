package com.example.goodguides.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.userProfileChangeRequest

/**
 * El usuario que ha iniciado sesión (Firebase Authentication).
 * Firebase recuerda la sesión: no hay que volver a entrar cada vez que se abre la app.
 */
object Sesion {

    private val auth: FirebaseAuth
        get() = FirebaseAuth.getInstance()

    fun usuario(): FirebaseUser? = auth.currentUser

    fun haySesion() = auth.currentUser != null

    /** Identificador único del usuario ("" si no hay sesión). */
    fun uid(): String = auth.currentUser?.uid ?: ""

    fun correo(): String = auth.currentUser?.email ?: ""

    /** Nombre de pirata guardado en Firebase (o la parte del correo antes de la @). */
    fun nombre(): String {
        val usuario = auth.currentUser ?: return "Grumete"
        val nombre = usuario.displayName
        return if (nombre.isNullOrBlank()) correo().substringBefore("@") else nombre
    }

    /** Cambia el nombre de pirata también en Firebase. */
    fun cambiarNombre(nombre: String) {
        auth.currentUser?.updateProfile(userProfileChangeRequest { displayName = nombre })
    }

    fun cerrar() = auth.signOut()
}
