package com.example.goodguides.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * Crea la base de datos SQLite "goodguides.db" con la tabla "guias".
 */
class GuiasDbHelper(context: Context) :
    SQLiteOpenHelper(context, NOMBRE_BD, null, VERSION_BD) {

    companion object {
        private const val NOMBRE_BD = "goodguides.db"
        private const val VERSION_BD = 1

        // Tabla y columnas
        const val TABLA = "guias"
        const val ID = "id"
        const val TITULO = "titulo"
        const val JUEGO = "juego"
        const val AUTOR = "autor"
        const val CATEGORIA = "categoria"
        const val PLATAFORMA = "plataforma"
        const val DIFICULTAD = "dificultad"
        const val DESCRIPCION = "descripcion"
        const val PASOS = "pasos"
        const val CONSEJOS = "consejos"
        const val IMAGEN = "imagen"
        const val FECHA = "fecha"
        const val VALORACION = "valoracion"
        const val VOTOS = "votos"
        const val MI_VALORACION = "mi_valoracion"
        const val FAVORITA = "favorita"
        const val PROPIA = "propia"
        const val SPOILERS = "spoilers"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE $TABLA (" +
                    "$ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "$TITULO TEXT NOT NULL, " +
                    "$JUEGO TEXT NOT NULL, " +
                    "$AUTOR TEXT, " +
                    "$CATEGORIA TEXT, " +
                    "$PLATAFORMA TEXT, " +
                    "$DIFICULTAD TEXT, " +
                    "$DESCRIPCION TEXT, " +
                    "$PASOS TEXT, " +
                    "$CONSEJOS TEXT, " +
                    "$IMAGEN TEXT, " +
                    "$FECHA TEXT, " +
                    "$VALORACION REAL DEFAULT 0, " +
                    "$VOTOS INTEGER DEFAULT 0, " +
                    "$MI_VALORACION REAL DEFAULT 0, " +
                    "$FAVORITA INTEGER DEFAULT 0, " +
                    "$PROPIA INTEGER DEFAULT 0, " +
                    "$SPOILERS INTEGER DEFAULT 0)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Versión sencilla: se borra la tabla y se vuelve a crear
        db.execSQL("DROP TABLE IF EXISTS $TABLA")
        onCreate(db)
    }

}
