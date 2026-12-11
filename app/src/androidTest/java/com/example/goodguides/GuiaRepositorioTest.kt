package com.example.goodguides

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.goodguides.data.GuiaRepositorio
import com.example.goodguides.model.Guia
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Prueba instrumentada (se ejecuta en el emulador): comprueba que
 * SQLite guarda, modifica y borra guías correctamente.
 */
@RunWith(AndroidJUnit4::class)
class GuiaRepositorioTest {

    @Test
    fun guardarMarcarFavoritaYBorrar() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val repo = GuiaRepositorio(context)

        val id = repo.insertar(Guia(titulo = "Guía de prueba", juego = "Juego de prueba", pasos = "Uno\nDos"))

        val leida = repo.obtenerPorId(id)
        assertNotNull(leida)
        assertEquals("Guía de prueba", leida!!.titulo)
        assertTrue(leida.propia)

        repo.cambiarFavorita(id, true)
        assertTrue(repo.obtenerPorId(id)!!.favorita)

        repo.eliminar(id)
        assertNull(repo.obtenerPorId(id))
    }
}
