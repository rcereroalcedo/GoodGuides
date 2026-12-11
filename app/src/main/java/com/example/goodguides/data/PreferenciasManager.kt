package com.example.goodguides.data

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit
import com.example.goodguides.model.Usuario

/**
 * Guarda el perfil del capitán y los ajustes en SharedPreferences.
 * Los datos se mantienen aunque se cierre la app.
 */
class PreferenciasManager(context: Context) {

    companion object {
        private const val ARCHIVO = "goodguides_prefs"
        private const val CLAVE_NOMBRE = "nombre"
        private const val CLAVE_MODO_OSCURO = "modo_oscuro"
        private const val CLAVE_TAMANO_TEXTO = "tamano_texto"
        private const val CLAVE_PERMISO_PEDIDO = "permiso_notificaciones_pedido"

        const val TAMANO_TEXTO_MIN = 14
        const val TAMANO_TEXTO_MAX = 24
    }

    private val prefs = context.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)

    fun getUsuario() = Usuario(
        nombre = prefs.getString(CLAVE_NOMBRE, "Grumete") ?: "Grumete",
        modoOscuro = prefs.getBoolean(CLAVE_MODO_OSCURO, false),
        tamanoTexto = prefs.getInt(CLAVE_TAMANO_TEXTO, 16)
    )

    fun guardarNombre(nombre: String) = prefs.edit { putString(CLAVE_NOMBRE, nombre) }

    fun guardarModoOscuro(activado: Boolean) {
        prefs.edit { putBoolean(CLAVE_MODO_OSCURO, activado) }
        aplicarTema()
    }

    fun guardarTamanoTexto(tamano: Int) = prefs.edit { putInt(CLAVE_TAMANO_TEXTO, tamano) }

    fun permisoNotificacionesPedido() = prefs.getBoolean(CLAVE_PERMISO_PEDIDO, false)

    fun marcarPermisoNotificacionesPedido() = prefs.edit { putBoolean(CLAVE_PERMISO_PEDIDO, true) }

    // ---------- Pasos de la ruta marcados como hechos ----------

    /** La clave identifica la guía: su id de la nube o, si es de ejemplo, su id local. */
    fun pasoHecho(claveGuia: String, numero: Int): Boolean =
        prefs.getStringSet("pasos_$claveGuia", emptySet())!!.contains(numero.toString())

    fun marcarPaso(claveGuia: String, numero: Int, hecho: Boolean) {
        // Hay que copiar el conjunto: el que devuelve getStringSet no se debe modificar
        val pasos = prefs.getStringSet("pasos_$claveGuia", emptySet())!!.toMutableSet()
        if (hecho) pasos.add(numero.toString()) else pasos.remove(numero.toString())
        prefs.edit { putStringSet("pasos_$claveGuia", pasos) }
    }

    /** Aplica a toda la app el modo claro o el modo noche guardado. */
    fun aplicarTema() {
        AppCompatDelegate.setDefaultNightMode(
            if (getUsuario().modoOscuro) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO
        )
    }
}
