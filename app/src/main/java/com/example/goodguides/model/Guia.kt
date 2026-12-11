package com.example.goodguides.model

/**
 * Data class principal: una guía de un videojuego (un "mapa del tesoro").
 * Se guarda en la tabla "guias" de SQLite.
 */
data class Guia(
    var id: Long = 0,
    var titulo: String = "",
    var juego: String = "",
    var autor: String = "",
    var categoria: String = "",   // Historia, Jefes, Coleccionables, Builds o Logros
    var plataforma: String = "",  // PC, PlayStation, Xbox...
    var dificultad: String = "",  // Fácil, Media o Difícil
    var descripcion: String = "",
    var pasos: String = "",       // Un paso por línea
    var consejos: String = "",
    var imagen: String? = null,   // Ruta del fichero interno con la portada
    var fotos: String = "",       // Más fotos de la ruta: una ruta por línea
    var fecha: String = "",       // dd/MM/yyyy
    var valoracionMedia: Float = 0f,
    var numVotos: Int = 0,
    var miValoracion: Float = 0f, // 0 = el usuario aún no la ha valorado
    var favorita: Boolean = false,
    var propia: Boolean = false,  // true si la ha creado el usuario que ha iniciado sesión
    var spoilers: Boolean = false,
    // Datos de la nube (Firebase)
    var remotoId: String = "",    // Id del documento en Firestore ("" = guía de ejemplo)
    var autorUid: String = "",    // Usuario de Firebase que la creó
    var actualizado: Long = 0     // Cuándo se subió por última vez (milisegundos)
) {

    /** Media de la comunidad teniendo en cuenta también el voto del usuario. */
    fun valoracionMostrada(): Float {
        if (miValoracion <= 0f) return valoracionMedia
        return (valoracionMedia * numVotos + miValoracion) / (numVotos + 1)
    }

    /** Fotos extra de la guía (pueden ser "res:nombre" o rutas de ficheros internos). */
    fun listaFotos(): List<String> {
        return fotos.lines().map { it.trim() }.filter { it.isNotEmpty() }
    }

    /** Convierte el texto de pasos (uno por línea) en una lista de Paso. */
    fun listaPasos(): List<Paso> {
        return pasos.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .mapIndexed { indice, texto -> Paso(indice + 1, texto) }
    }
}
