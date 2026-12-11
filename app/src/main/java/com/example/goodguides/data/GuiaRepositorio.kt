package com.example.goodguides.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import com.example.goodguides.model.Guia

/**
 * Lee y guarda guías en la base de datos SQLite.
 * Las pantallas nunca usan SQL directamente: siempre llaman a esta clase.
 */
class GuiaRepositorio(context: Context) {

    private val dbHelper = GuiasDbHelper(context)

    // ---------- Consultas ----------

    fun obtenerTodas(): List<Guia> = consultar(null, null)

    fun obtenerFavoritas(): List<Guia> = consultar("${GuiasDbHelper.FAVORITA} = 1", null)

    fun obtenerPropias(): List<Guia> = consultar("${GuiasDbHelper.PROPIA} = 1", null)

    fun obtenerPorId(id: Long): Guia? =
        consultar("${GuiasDbHelper.ID} = ?", arrayOf(id.toString())).firstOrNull()

    /** Nombres de juegos sin repetir, para las sugerencias del buscador. */
    fun obtenerNombresJuegos(): List<String> {
        val juegos = mutableListOf<String>()
        val cursor = dbHelper.readableDatabase.query(
            true, GuiasDbHelper.TABLA, arrayOf(GuiasDbHelper.JUEGO),
            null, null, null, null, GuiasDbHelper.JUEGO, null
        )
        while (cursor.moveToNext()) {
            juegos.add(cursor.getString(0))
        }
        cursor.close()
        return juegos
    }

    private fun consultar(where: String?, args: Array<String>?): List<Guia> {
        val lista = mutableListOf<Guia>()
        // Las más recientes primero
        val cursor = dbHelper.readableDatabase.query(
            GuiasDbHelper.TABLA, null, where, args, null, null, "${GuiasDbHelper.ID} DESC"
        )
        while (cursor.moveToNext()) {
            lista.add(cursorAGuia(cursor))
        }
        cursor.close()
        return lista
    }

    private fun cursorAGuia(c: Cursor): Guia {
        fun texto(columna: String) = c.getString(c.getColumnIndexOrThrow(columna)) ?: ""
        fun entero(columna: String) = c.getInt(c.getColumnIndexOrThrow(columna))
        fun decimal(columna: String) = c.getFloat(c.getColumnIndexOrThrow(columna))

        return Guia(
            id = c.getLong(c.getColumnIndexOrThrow(GuiasDbHelper.ID)),
            titulo = texto(GuiasDbHelper.TITULO),
            juego = texto(GuiasDbHelper.JUEGO),
            autor = texto(GuiasDbHelper.AUTOR),
            categoria = texto(GuiasDbHelper.CATEGORIA),
            plataforma = texto(GuiasDbHelper.PLATAFORMA),
            dificultad = texto(GuiasDbHelper.DIFICULTAD),
            descripcion = texto(GuiasDbHelper.DESCRIPCION),
            pasos = texto(GuiasDbHelper.PASOS),
            consejos = texto(GuiasDbHelper.CONSEJOS),
            imagen = c.getString(c.getColumnIndexOrThrow(GuiasDbHelper.IMAGEN)),
            fotos = texto(GuiasDbHelper.FOTOS),
            fecha = texto(GuiasDbHelper.FECHA),
            valoracionMedia = decimal(GuiasDbHelper.VALORACION),
            numVotos = entero(GuiasDbHelper.VOTOS),
            miValoracion = decimal(GuiasDbHelper.MI_VALORACION),
            favorita = entero(GuiasDbHelper.FAVORITA) == 1,
            propia = entero(GuiasDbHelper.PROPIA) == 1,
            spoilers = entero(GuiasDbHelper.SPOILERS) == 1
        )
    }

    // ---------- Inserciones, cambios y borrados ----------

    /** Guarda una guía nueva creada por el usuario y devuelve su id. */
    fun insertar(guia: Guia): Long {
        val valores = guiaAValores(guia)
        valores.put(GuiasDbHelper.PROPIA, 1)
        return dbHelper.writableDatabase.insert(GuiasDbHelper.TABLA, null, valores)
    }

    fun actualizar(guia: Guia) {
        dbHelper.writableDatabase.update(
            GuiasDbHelper.TABLA, guiaAValores(guia),
            "${GuiasDbHelper.ID} = ?", arrayOf(guia.id.toString())
        )
    }

    fun eliminar(id: Long) {
        dbHelper.writableDatabase.delete(
            GuiasDbHelper.TABLA, "${GuiasDbHelper.ID} = ?", arrayOf(id.toString())
        )
    }

    fun cambiarFavorita(id: Long, favorita: Boolean) {
        val valores = ContentValues()
        valores.put(GuiasDbHelper.FAVORITA, if (favorita) 1 else 0)
        dbHelper.writableDatabase.update(
            GuiasDbHelper.TABLA, valores, "${GuiasDbHelper.ID} = ?", arrayOf(id.toString())
        )
    }

    fun guardarMiValoracion(id: Long, valoracion: Float) {
        val valores = ContentValues()
        valores.put(GuiasDbHelper.MI_VALORACION, valoracion)
        dbHelper.writableDatabase.update(
            GuiasDbHelper.TABLA, valores, "${GuiasDbHelper.ID} = ?", arrayOf(id.toString())
        )
    }

    private fun guiaAValores(g: Guia) = ContentValues().apply {
        put(GuiasDbHelper.TITULO, g.titulo)
        put(GuiasDbHelper.JUEGO, g.juego)
        put(GuiasDbHelper.AUTOR, g.autor)
        put(GuiasDbHelper.CATEGORIA, g.categoria)
        put(GuiasDbHelper.PLATAFORMA, g.plataforma)
        put(GuiasDbHelper.DIFICULTAD, g.dificultad)
        put(GuiasDbHelper.DESCRIPCION, g.descripcion)
        put(GuiasDbHelper.PASOS, g.pasos)
        put(GuiasDbHelper.CONSEJOS, g.consejos)
        put(GuiasDbHelper.IMAGEN, g.imagen)
        put(GuiasDbHelper.FOTOS, g.fotos)
        put(GuiasDbHelper.FECHA, g.fecha)
        put(GuiasDbHelper.SPOILERS, if (g.spoilers) 1 else 0)
    }
}
