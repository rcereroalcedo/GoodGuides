package com.example.goodguides.util

import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * Deja hueco para la barra de estado y la de navegación del móvil
 * (desde Android 15 la app se dibuja por detrás de ellas).
 * Es el mismo código que traía la plantilla en MainActivity, sacado aquí
 * para poder usarlo en todas las pantallas.
 * También deja hueco para el teclado, para que no tape los formularios.
 */
fun View.ajustarABarrasDelSistema() {
    ViewCompat.setOnApplyWindowInsetsListener(this) { v, insets ->
        val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
        v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
        // Ya hemos dejado el hueco: los hijos (p. ej. el menú inferior) no lo repiten
        WindowInsetsCompat.CONSUMED
    }
}
