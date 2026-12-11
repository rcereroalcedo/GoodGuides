package com.example.goodguides.model

/**
 * Data class con los criterios de búsqueda del mapa (catálogo).
 * Si un criterio vale TODAS no se filtra por él.
 */
data class Filtro(
    var texto: String = "",
    var plataforma: String = TODAS,
    var categoria: String = TODAS,
    var dificultad: String = TODAS,
    var orden: String = RECIENTES
) {

    /** true si la guía cumple todos los criterios. */
    fun cumple(guia: Guia): Boolean {
        val busqueda = texto.trim().lowercase()
        val coincideTexto = busqueda.isEmpty()
                || guia.juego.lowercase().contains(busqueda)
                || guia.titulo.lowercase().contains(busqueda)

        return coincideTexto
                && coincide(plataforma, guia.plataforma)
                && coincide(categoria, guia.categoria)
                && coincide(dificultad, guia.dificultad)
    }

    private fun coincide(criterio: String, valor: String) = criterio == TODAS || criterio == valor

    /** Ordena la lista según el criterio elegido en el diálogo de filtros. */
    fun ordenar(guias: List<Guia>): List<Guia> = when (orden) {
        MEJOR_VALORADAS -> guias.sortedByDescending { it.valoracionMostrada() }
        ALFABETICO -> guias.sortedBy { it.titulo.lowercase() }
        else -> guias // ya vienen de SQLite con las más recientes primero
    }

    /** true si hay algún filtro aplicado además del texto. */
    fun hayFiltrosActivos() = plataforma != TODAS || categoria != TODAS || dificultad != TODAS

    fun limpiar() {
        plataforma = TODAS
        categoria = TODAS
        dificultad = TODAS
        orden = RECIENTES
    }

    companion object {
        const val TODAS = "Todas"

        // Criterios para ordenar
        const val RECIENTES = "Más recientes"
        const val MEJOR_VALORADAS = "Mejor valoradas"
        const val ALFABETICO = "De la A a la Z"
        val ORDENES = listOf(RECIENTES, MEJOR_VALORADAS, ALFABETICO)
    }
}
