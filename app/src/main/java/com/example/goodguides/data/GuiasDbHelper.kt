package com.example.goodguides.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * Crea la base de datos SQLite "goodguides.db" con la tabla "guias".
 * La primera vez que se abre la app se rellena con guías de ejemplo.
 * Las guías de los usuarios vienen de Firestore y se guardan aquí como copia local.
 */
class GuiasDbHelper(context: Context) :
    SQLiteOpenHelper(context, NOMBRE_BD, null, VERSION_BD) {

    companion object {
        private const val NOMBRE_BD = "goodguides.db"
        private const val VERSION_BD = 3 // 2: añadidas las fotos · 3: datos de la nube (Firebase)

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
        const val FOTOS = "fotos"
        const val FECHA = "fecha"
        const val VALORACION = "valoracion"
        const val VOTOS = "votos"
        const val MI_VALORACION = "mi_valoracion"
        const val FAVORITA = "favorita"
        const val PROPIA = "propia"
        const val SPOILERS = "spoilers"

        // Columnas para sincronizar con Firestore
        const val REMOTO_ID = "remoto_id"
        const val AUTOR_UID = "autor_uid"
        const val ACTUALIZADO = "actualizado"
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
                    "$FOTOS TEXT, " +
                    "$FECHA TEXT, " +
                    "$VALORACION REAL DEFAULT 0, " +
                    "$VOTOS INTEGER DEFAULT 0, " +
                    "$MI_VALORACION REAL DEFAULT 0, " +
                    "$FAVORITA INTEGER DEFAULT 0, " +
                    "$PROPIA INTEGER DEFAULT 0, " +
                    "$SPOILERS INTEGER DEFAULT 0, " +
                    "$REMOTO_ID TEXT DEFAULT '', " +
                    "$AUTOR_UID TEXT DEFAULT '', " +
                    "$ACTUALIZADO INTEGER DEFAULT 0)"
        )
        insertarGuiasDeEjemplo(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Versión sencilla: se borra la tabla y se vuelve a crear
        db.execSQL("DROP TABLE IF EXISTS $TABLA")
        onCreate(db)
    }

    /** Guías que vienen con la app para que el mapa no esté vacío. */
    private fun insertarGuiasDeEjemplo(db: SQLiteDatabase) {
        insertar(
            db, "Cómo vencer a Margit, el Augurio Caído", "Elden Ring", "TarnishedPro",
            "Jefes", "Multiplataforma", "Difícil",
            "Margit es el primer gran muro de Elden Ring. Con paciencia y la preparación adecuada se puede vencer.",
            """
            Sube al menos a nivel 25 explorando Necrolimbo.
            Compra el Cuchillo de Perfume que vende el mercader del castillo.
            Invoca a los espíritus o al PNJ junto a la niebla.
            Esquiva hacia él cuando lance el martillo dorado.
            Ataca solo tras sus combos largos.
            """.trimIndent(),
            "No seas avaricioso con los golpes: uno o dos ataques y vuelve a la defensiva.",
            4.7f, 128, 1, false,
            "portada_margit", listOf("foto_margit_niebla")
        )
        insertar(
            db, "Todas las semillas Korok de la región central",
            "The Legend of Zelda: Tears of the Kingdom", "HyruleMap",
            "Coleccionables", "Nintendo Switch", "Media",
            "Ruta optimizada para conseguir las semillas Korok de la zona central de Hyrule.",
            """
            Empieza en la torre de la Llanura de Hyrule.
            Revisa todas las rocas sospechosas del camino.
            Lleva a los Koroks viajeros con su compañero.
            Usa la habilidad Ultramano para montar vehículos.
            Marca en el mapa las que te falten.
            """.trimIndent(),
            "Equipa la máscara Korok para que vibre cuando haya una semilla cerca.",
            4.5f, 87, 2, false,
            "portada_korok", listOf("foto_korok_roca")
        )
        insertar(
            db, "Build de mago para principiantes", "Elden Ring", "SorcererGG",
            "Builds", "PC", "Fácil",
            "Una build sencilla basada en Inteligencia para pasar el juego a distancia.",
            """
            Elige la clase Astrólogo al empezar.
            Sube Mente a 20 e Inteligencia todo lo posible.
            Consigue el Bastón de Meteorito en Caelid.
            Aprende la hechicería Cometa de Roca.
            Usa invocaciones para distraer a los jefes.
            """.trimIndent(),
            "Mantén siempre la distancia y lleva frascos de PM de sobra.",
            4.2f, 54, 3, false,
            "portada_mago"
        )
        insertar(
            db, "Tu primer año en la granja", "Stardew Valley", "GranjeraFeliz",
            "Logros", "Multiplataforma", "Fácil",
            "Consejos para aprovechar la primera primavera y conseguir dinero rápido.",
            """
            Limpia una pequeña zona de la granja el primer día.
            Planta chirivías con las semillas iniciales.
            Pesca en la playa los días de lluvia.
            Compra semillas de fresa en el Festival del Huevo.
            Mejora la regadera antes del verano.
            """.trimIndent(),
            "Mira la tele cada mañana: el canal del tiempo y el de la suerte ayudan mucho.",
            4.8f, 210, 4, false,
            "portada_granja", listOf("foto_granja_cultivos")
        )
        insertar(
            db, "Derrotar a Hornet en el Sendero Verde", "Hollow Knight", "Bichito",
            "Jefes", "Nintendo Switch", "Media",
            "Hornet es el primer duelo de verdad del juego. Aprende sus patrones y será mucho más fácil.",
            """
            Mejora el aguijón antes del combate si puedes.
            Salta sus ataques de embestida.
            Aléjate cuando lance la aguja.
            Cúrate solo cuando esté lejos.
            """.trimIndent(),
            "Su ataque de hilos en el aire avisa con un sonido: aprovecha para curarte después.",
            4.4f, 66, 5, false,
            "portada_hornet"
        )
        insertar(
            db, "Encontrar tu primer diamante", "Minecraft", "Steve_Minero",
            "Coleccionables", "Multiplataforma", "Fácil",
            "Método seguro para encontrar diamantes en las versiones actuales.",
            """
            Fabrica un pico de hierro.
            Baja hasta la capa Y = -58.
            Haz un túnel en línea recta dejando huecos de dos bloques.
            Lleva cubos de agua por si encuentras lava.
            Coloca antorchas para no perderte.
            """.trimIndent(),
            "Usa el encantamiento Fortuna para conseguir más diamantes por bloque.",
            4.1f, 312, 6, false,
            "portada_diamante", listOf("foto_diamante_capas")
        )
        insertar(
            db, "El final verdadero explicado", "Hades", "Zagreo",
            "Historia", "PlayStation", "Media",
            "Resumen de lo que hay que hacer para ver el epílogo completo de la historia.",
            """
            Escapa del Inframundo por primera vez.
            Sigue escapando para avanzar la historia.
            Completa las conversaciones con los personajes clave.
            Consigue diez escapes en total.
            """.trimIndent(),
            "Léelo solo si ya has escapado al menos una vez.",
            4.9f, 98, 7, true,
            "portada_hades"
        )
        insertar(
            db, "Todas las lunas del Reino de las Cataratas", "Super Mario Odyssey", "BigotesRojos",
            "Coleccionables", "Nintendo Switch", "Fácil",
            "Lista de las lunas del segundo reino con indicaciones para encontrarlas.",
            """
            Derrota al jefe del reino para desbloquear la zona.
            Captura al Tiranosaurio para romper bloques.
            Revisa detrás de las cascadas.
            Compra la luna de la tienda.
            """.trimIndent(),
            "Vuelve después del final: aparecen lunas nuevas.",
            4.3f, 45, 8, false,
            "portada_cataratas"
        )
    }

    private fun insertar(
        db: SQLiteDatabase, titulo: String, juego: String, autor: String,
        categoria: String, plataforma: String, dificultad: String,
        descripcion: String, pasos: String, consejos: String,
        valoracion: Float, votos: Int, diaDelMes: Int, spoilers: Boolean,
        portada: String, fotos: List<String> = emptyList()
    ) {
        val valores = ContentValues().apply {
            put(TITULO, titulo)
            put(JUEGO, juego)
            put(AUTOR, autor)
            put(CATEGORIA, categoria)
            put(PLATAFORMA, plataforma)
            put(DIFICULTAD, dificultad)
            put(DESCRIPCION, descripcion)
            put(PASOS, pasos)
            put(CONSEJOS, consejos)
            // Las imágenes de ejemplo vienen dentro de la app (res/drawable)
            put(IMAGEN, "res:$portada")
            put(FOTOS, fotos.joinToString("\n") { "res:$it" })
            put(FECHA, "%02d/11/2026".format(diaDelMes))
            put(VALORACION, valoracion)
            put(VOTOS, votos)
            put(SPOILERS, if (spoilers) 1 else 0)
        }
        db.insert(TABLA, null, valores)
    }
}
