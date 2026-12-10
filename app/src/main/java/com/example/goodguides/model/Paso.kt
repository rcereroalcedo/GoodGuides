package com.example.goodguides.model

/**
 * Data class con un paso de la ruta de una guía.
 * Ejemplo: Paso(1, "Habla con el anciano del pueblo").
 */
data class Paso(
    val numero: Int,
    val texto: String
) {
    override fun toString(): String = "$numero. $texto"
}
