package com.example.goodguides.data

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.example.goodguides.model.Guia
import com.example.goodguides.util.ImagenUtils
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Guías compartidas entre todos los usuarios, en Cloud Firestore (colección "guias").
 *
 * La app sigue leyendo siempre de SQLite (GuiaRepositorio). Esta clase solo copia:
 *  - subir: de SQLite a la nube, cuando el usuario publica, edita o hunde una guía.
 *  - descargar: de la nube a SQLite, cada vez que se abre el mapa.
 * Así la app funciona igual sin conexión, con la última copia descargada.
 */
object NubeGuias {

    private const val COLECCION = "guias"

    // Para volver al hilo principal (el de la interfaz) al terminar
    private val hiloPrincipal = Handler(Looper.getMainLooper())

    private fun coleccion() = FirebaseFirestore.getInstance().collection(COLECCION)

    /** Sube una guía creada o editada. Hay que llamarla después de guardarla en SQLite. */
    fun subir(context: Context, guia: Guia) {
        if (guia.remotoId.isEmpty()) guia.remotoId = coleccion().document().id
        guia.autorUid = Sesion.uid()
        guia.actualizado = System.currentTimeMillis()
        GuiaRepositorio(context).actualizar(guia) // guardamos en SQLite el id de la nube

        // Pasar las fotos a texto tarda un poco: lo hacemos en otro hilo
        Thread {
            val datos = hashMapOf(
                "titulo" to guia.titulo,
                "juego" to guia.juego,
                "autor" to guia.autor,
                "autorUid" to guia.autorUid,
                "categoria" to guia.categoria,
                "plataforma" to guia.plataforma,
                "dificultad" to guia.dificultad,
                "descripcion" to guia.descripcion,
                "pasos" to guia.pasos,
                "consejos" to guia.consejos,
                "fecha" to guia.fecha,
                "spoilers" to guia.spoilers,
                "actualizado" to guia.actualizado,
                "imagen" to ImagenUtils.aTexto(guia.imagen),
                "fotos" to guia.listaFotos().map { ImagenUtils.aTexto(it) }
            )
            // Sin conexión, Firestore la guarda y la sube él solo cuando vuelva internet
            coleccion().document(guia.remotoId).set(datos)
        }.start()
    }

    /** Hunde la guía también en la nube. */
    fun borrar(guia: Guia) {
        if (guia.remotoId.isNotEmpty()) coleccion().document(guia.remotoId).delete()
    }

    /**
     * Baja las guías de todos los usuarios y las guarda en SQLite.
     * Cuando termina (aunque no haya conexión) llama a alTerminar en el hilo principal.
     */
    fun descargar(context: Context, alTerminar: () -> Unit) {
        val appContext = context.applicationContext
        coleccion().get()
            .addOnSuccessListener { resultado ->
                Thread {
                    val repositorio = GuiaRepositorio(appContext)
                    val idsEnLaNube = mutableSetOf<String>()
                    for (documento in resultado.documents) {
                        idsEnLaNube.add(documento.id)
                        val local = repositorio.obtenerPorRemotoId(documento.id)
                        val actualizado = documento.getLong("actualizado") ?: 0
                        // Si ya tenemos esta versión no hace falta volver a guardarla
                        if (local != null && local.actualizado >= actualizado) continue
                        if (local != null) borrarImagenes(local)
                        repositorio.guardarDeLaNube(documentoAGuia(appContext, documento))
                    }
                    // Si la respuesta viene de la caché (sin conexión) puede estar incompleta
                    if (!resultado.metadata.isFromCache) {
                        repositorio.eliminarLasQueNoEstan(idsEnLaNube).forEach { borrarImagenes(it) }
                    }
                    repositorio.marcarPropias(Sesion.uid())
                    hiloPrincipal.post(alTerminar)
                }.start()
            }
            .addOnFailureListener { hiloPrincipal.post(alTerminar) }
    }

    private fun documentoAGuia(context: Context, d: DocumentSnapshot): Guia {
        val fotos = (d.get("fotos") as? List<*>).orEmpty()
            .mapNotNull { ImagenUtils.desdeTexto(context, it.toString()) }
        return Guia(
            remotoId = d.id,
            titulo = d.getString("titulo") ?: "",
            juego = d.getString("juego") ?: "",
            autor = d.getString("autor") ?: "",
            autorUid = d.getString("autorUid") ?: "",
            categoria = d.getString("categoria") ?: "",
            plataforma = d.getString("plataforma") ?: "",
            dificultad = d.getString("dificultad") ?: "",
            descripcion = d.getString("descripcion") ?: "",
            pasos = d.getString("pasos") ?: "",
            consejos = d.getString("consejos") ?: "",
            fecha = d.getString("fecha") ?: "",
            spoilers = d.getBoolean("spoilers") ?: false,
            actualizado = d.getLong("actualizado") ?: 0,
            imagen = ImagenUtils.desdeTexto(context, d.getString("imagen")),
            fotos = fotos.joinToString("\n")
        )
    }

    private fun borrarImagenes(guia: Guia) {
        ImagenUtils.borrar(guia.imagen)
        guia.listaFotos().forEach { ImagenUtils.borrar(it) }
    }
}
