package com.example.goodguides.data

import com.example.goodguides.model.Comentario
import com.example.goodguides.model.Guia
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Mensajes en botella (comentarios) de las guías, en la colección "comentarios" de Firestore.
 * Cada comentario guarda a qué guía pertenece en el campo "guia".
 */
object ComentariosNube {

    private fun coleccion() = FirebaseFirestore.getInstance().collection("comentarios")

    /**
     * Las guías de los usuarios se identifican por su id de la nube.
     * Las de ejemplo están en todos los móviles con el mismo id, así que usamos ese.
     */
    private fun clave(guia: Guia) = guia.remotoId.ifEmpty { "ejemplo_${guia.id}" }

    /** Lee los comentarios de una guía, del más antiguo al más nuevo. */
    fun cargar(guia: Guia, alTerminar: (List<Comentario>) -> Unit) {
        coleccion().whereEqualTo("guia", clave(guia)).get()
            .addOnSuccessListener { resultado ->
                val lista = resultado.documents.map { d ->
                    Comentario(
                        autor = d.getString("autor") ?: "",
                        autorUid = d.getString("autorUid") ?: "",
                        texto = d.getString("texto") ?: "",
                        fecha = d.getLong("fecha") ?: 0
                    )
                }
                // Ordenamos aquí para no tener que crear un índice en Firestore
                alTerminar(lista.sortedBy { it.fecha })
            }
            .addOnFailureListener { alTerminar(emptyList()) }
    }

    /** Lanza un mensaje en botella. Devuelve el comentario para mostrarlo ya. */
    fun enviar(guia: Guia, texto: String): Comentario {
        val comentario = Comentario(Sesion.nombre(), Sesion.uid(), texto, System.currentTimeMillis())
        coleccion().add(
            hashMapOf(
                "guia" to clave(guia),
                "autor" to comentario.autor,
                "autorUid" to comentario.autorUid,
                "texto" to comentario.texto,
                "fecha" to comentario.fecha
            )
        )
        return comentario
    }
}
