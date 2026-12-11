package com.example.goodguides

import com.example.goodguides.model.Filtro
import com.example.goodguides.model.Guia
import com.example.goodguides.model.Usuario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas unitarias de las data classes (se ejecutan en el PC, sin emulador).
 */
class ModeloTest {

    private fun crearGuia() = Guia(
        titulo = "Derrotar al jefe final",
        juego = "Elden Ring",
        categoria = "Jefes",
        plataforma = "PC",
        dificultad = "Difícil",
        pasos = "Sube de nivel\n\nEquipa un escudo\n  Ataca por la espalda  ",
        valoracionMedia = 4.0f,
        numVotos = 3
    )

    @Test
    fun losPasosSeSeparanPorLineasIgnorandoLasVacias() {
        val pasos = crearGuia().listaPasos()
        assertEquals(3, pasos.size)
        assertEquals(3, pasos[2].numero)
        assertEquals("Ataca por la espalda", pasos[2].texto)
    }

    @Test
    fun laValoracionIncluyeElVotoDelUsuario() {
        val guia = crearGuia()
        assertEquals(4.0f, guia.valoracionMostrada(), 0.01f)
        guia.miValoracion = 5f
        // (4 * 3 + 5) / 4 = 4.25
        assertEquals(4.25f, guia.valoracionMostrada(), 0.01f)
    }

    @Test
    fun elFiltroBuscaPorTextoYCategoria() {
        val guia = crearGuia()
        val filtro = Filtro()
        assertTrue(filtro.cumple(guia))

        filtro.texto = "elden"
        assertTrue(filtro.cumple(guia))

        filtro.categoria = "Logros"
        assertFalse(filtro.cumple(guia))
        assertTrue(filtro.hayFiltrosActivos())

        filtro.limpiar()
        assertFalse(filtro.hayFiltrosActivos())
    }

    @Test
    fun elRangoPirataSubeConLasGuiasCreadas() {
        assertEquals("Grumete", Usuario.calcularRango(0))
        assertEquals("Contramaestre", Usuario.calcularRango(4))
        assertEquals("Leyenda de los siete mares", Usuario.calcularRango(12))
    }

    @Test
    fun ordenarDeLaAaLaZ() {
        val filtro = Filtro(orden = Filtro.ALFABETICO)
        val guias = listOf(Guia(titulo = "Zelda"), Guia(titulo = "aventura"), Guia(titulo = "Minecraft"))
        assertEquals(listOf("aventura", "Minecraft", "Zelda"), filtro.ordenar(guias).map { it.titulo })
    }

    @Test
    fun ordenarPorValoracion() {
        val filtro = Filtro(orden = Filtro.MEJOR_VALORADAS)
        val guias = listOf(Guia(titulo = "Mala", valoracionMedia = 2f), Guia(titulo = "Buena", valoracionMedia = 5f))
        assertEquals("Buena", filtro.ordenar(guias).first().titulo)
    }

    @Test
    fun quitarFiltrosVuelveAlOrdenNormal() {
        val filtro = Filtro(orden = Filtro.ALFABETICO)
        filtro.limpiar()
        assertEquals(Filtro.RECIENTES, filtro.orden)
    }
}
