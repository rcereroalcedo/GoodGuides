package com.example.goodguides

import android.app.Application
import com.example.goodguides.data.PreferenciasManager
import com.example.goodguides.util.NotificacionHelper

/**
 * Clase Application: se ejecuta una sola vez al arrancar la app,
 * antes que cualquier pantalla.
 */
class GoodGuidesApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // Aplica el modo claro / noche guardado en los ajustes
        PreferenciasManager(this).aplicarTema()
        // Crea el canal para la notificación de "guía publicada"
        NotificacionHelper.crearCanal(this)
    }
}
