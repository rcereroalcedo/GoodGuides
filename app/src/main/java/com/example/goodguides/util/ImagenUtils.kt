package com.example.goodguides.util

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.ImageView
import com.example.goodguides.R
import java.io.File

/**
 * Utilidades para las imágenes de las guías (portada y fotos de la ruta).
 *
 * Una imagen se guarda como texto de dos formas:
 *  - "res:nombre" → imagen que viene dentro de la app (res/drawable), la usan las guías de ejemplo.
 *  - una ruta de fichero → foto de la galería copiada a la memoria interna de la app,
 *    para que siga existiendo aunque se borre la original.
 */
object ImagenUtils {

    private const val PREFIJO_RECURSO = "res:"

    /** Copia la imagen elegida a un fichero interno y devuelve su ruta (o null si falla). */
    fun copiarAMemoriaInterna(context: Context, uri: Uri): String? {
        val destino = File(context.filesDir, "foto_${System.nanoTime()}.jpg")
        return try {
            context.contentResolver.openInputStream(uri)?.use { entrada ->
                destino.outputStream().use { salida -> entrada.copyTo(salida) }
            }
            destino.absolutePath
        } catch (e: Exception) {
            null
        }
    }

    /** Muestra la imagen o, si no hay ninguna, el logo del cofre "gg". */
    fun cargarPortada(imageView: ImageView, ruta: String?) {
        if (ruta != null && ruta.startsWith(PREFIJO_RECURSO)) {
            val context = imageView.context
            val id = context.resources.getIdentifier(
                ruta.removePrefix(PREFIJO_RECURSO), "drawable", context.packageName
            )
            if (id != 0) {
                ponerFoto(imageView)
                imageView.setImageResource(id)
                return
            }
        } else if (ruta != null && File(ruta).exists()) {
            // Reducimos la imagen a 1/4 para no gastar demasiada memoria
            val opciones = BitmapFactory.Options().apply { inSampleSize = 4 }
            val bitmap = BitmapFactory.decodeFile(ruta, opciones)
            if (bitmap != null) {
                ponerFoto(imageView)
                imageView.setImageBitmap(bitmap)
                return
            }
        }
        // Sin foto: el logo, con un poco de margen dentro del marco
        val margen = (8 * imageView.resources.displayMetrics.density).toInt()
        imageView.setPadding(margen, margen, margen, margen)
        imageView.scaleType = ImageView.ScaleType.FIT_CENTER
        imageView.setImageResource(R.drawable.logo_gg)
    }

    /** Las fotos ocupan todo el marco y se recortan con sus esquinas redondeadas. */
    private fun ponerFoto(imageView: ImageView) {
        imageView.setPadding(0, 0, 0, 0)
        imageView.clipToOutline = true
        imageView.scaleType = ImageView.ScaleType.CENTER_CROP
    }

    /** Borra el fichero de una imagen (las que vienen con la app no se borran). */
    fun borrar(ruta: String?) {
        if (ruta != null && !ruta.startsWith(PREFIJO_RECURSO)) File(ruta).delete()
    }
}
