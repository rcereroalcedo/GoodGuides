package com.example.goodguides.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Un "mensaje en botella": comentario de un usuario en una guía.
 * Se guarda en la colección "comentarios" de Firestore.
 */
data class Comentario(
    val autor: String = "",
    val autorUid: String = "",
    val texto: String = "",
    val fecha: Long = 0 // milisegundos
) {
    /** Fecha legible, por ejemplo "11/12/2026 18:30". */
    fun fechaTexto(): String =
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(fecha))
}
