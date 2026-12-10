package com.example.goodguides.util

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.ImageView
import com.example.goodguides.R
import java.io.File

/**
 * Utilidades para las portadas de las guías.
 * La imagen de la galería se copia a la memoria interna de la app
 * para que siga existiendo aunque se borre la foto original.
 */
object ImagenUtils {

    /** Copia la imagen elegida a un fichero interno y devuelve su ruta (o null si falla). */
    fun copiarAMemoriaInterna(context: Context, uri: Uri): String? {
        val destino = File(context.filesDir, "portada_${System.currentTimeMillis()}.jpg")
        return try {
            context.contentResolver.openInputStream(uri)?.use { entrada ->
                destino.outputStream().use { salida -> entrada.copyTo(salida) }
            }
            destino.absolutePath
        } catch (e: Exception) {
            null
        }
    }

    /** Muestra la portada o, si no hay, el cofre del tesoro. */
    fun cargarPortada(imageView: ImageView, ruta: String?) {
        if (ruta != null && File(ruta).exists()) {
            // Reducimos la imagen a 1/4 para no gastar demasiada memoria
            val opciones = BitmapFactory.Options().apply { inSampleSize = 4 }
            val bitmap = BitmapFactory.decodeFile(ruta, opciones)
            if (bitmap != null) {
                imageView.scaleType = ImageView.ScaleType.CENTER_CROP
                imageView.setImageBitmap(bitmap)
                return
            }
        }
        imageView.scaleType = ImageView.ScaleType.FIT_CENTER
        imageView.setImageResource(R.drawable.ic_cofre_tesoro)
    }

    /** Borra el fichero de una portada (al eliminar una guía). */
    fun borrar(ruta: String?) {
        if (ruta != null) File(ruta).delete()
    }
}
