package com.example.goodguides.model

/**
 * Data class con el perfil local del usuario (el capitán) y sus ajustes.
 * Se guarda en SharedPreferences (ver PreferenciasManager).
 */
data class Usuario(
    val nombre: String,
    val modoOscuro: Boolean,
    val tamanoTexto: Int // en sp
) {
    companion object {
        /** Rango pirata según las guías publicadas. */
        fun calcularRango(guiasCreadas: Int): String = when {
            guiasCreadas == 0 -> "Grumete"
            guiasCreadas < 3 -> "Marinero"
            guiasCreadas < 6 -> "Contramaestre"
            guiasCreadas < 10 -> "Capitán"
            else -> "Leyenda de los siete mares"
        }
    }
}
