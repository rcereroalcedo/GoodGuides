package com.example.goodguides.model

/**
 * Data class con los criterios de búsqueda del mapa (catálogo).
 * Si un criterio vale TODAS no se filtra por él.
 */
data class Filtro(
    var texto: String = "",
    var plataforma: String = TODAS,
    var categoria: String = TODAS,
    var dificultad: String = TODAS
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

    /** true si hay algún filtro aplicado además del texto. */
    fun hayFiltrosActivos() = plataforma != TODAS || categoria != TODAS || dificultad != TODAS

    fun limpiar() {
        plataforma = TODAS
        categoria = TODAS
        dificultad = TODAS
    }

    companion object {
        const val TODAS = "Todas"
    }
}
