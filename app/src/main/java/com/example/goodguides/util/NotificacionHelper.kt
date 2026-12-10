package com.example.goodguides.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.goodguides.R

/**
 * Canal de notificaciones y aviso de "¡Tesoro enterrado!" al publicar una guía.
 * Solo se muestra si el usuario ha concedido el permiso POST_NOTIFICATIONS.
 */
object NotificacionHelper {

    private const val CANAL_ID = "guias"

    /** Se llama una vez al arrancar la app (desde GoodGuidesApp). */
    fun crearCanal(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                CANAL_ID, "Guías publicadas", NotificationManager.IMPORTANCE_DEFAULT
            )
            canal.description = "Avisos cuando publicas una guía nueva"
            context.getSystemService(NotificationManager::class.java)
                .createNotificationChannel(canal)
        }
    }

    fun tienePermiso(context: Context): Boolean {
        // Antes de Android 13 no hace falta pedir este permiso
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
    }

    fun mostrarGuiaPublicada(context: Context, titulo: String) {
        if (!tienePermiso(context)) return

        val notificacion = NotificationCompat.Builder(context, CANAL_ID)
            .setSmallIcon(R.drawable.ic_cofre)
            .setContentTitle("¡Tesoro enterrado!")
            .setContentText("\"$titulo\" ya aparece en el mapa")
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context)
                .notify(System.currentTimeMillis().toInt(), notificacion)
        } catch (e: SecurityException) {
            // El usuario ha quitado el permiso: no mostramos nada
        }
    }
}
