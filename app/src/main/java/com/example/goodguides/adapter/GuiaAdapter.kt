package com.example.goodguides.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.goodguides.R
import com.example.goodguides.model.Guia
import com.example.goodguides.util.ImagenUtils

/**
 * Adaptador del RecyclerView que pinta cada guía como un trozo de mapa.
 * Se usa en el Mapa (catálogo), en Mi botín (favoritos) y en el Perfil.
 */
class GuiaAdapter(
    // Si se pasa, al pulsar la X roja se saca la guía del botín
    private val alQuitarFavorita: ((Guia) -> Unit)? = null,
    private val alPulsar: (Guia) -> Unit
) : RecyclerView.Adapter<GuiaAdapter.GuiaViewHolder>() {

    private var guias: List<Guia> = emptyList()

    /** Cambia la lista que se muestra y refresca el RecyclerView. */
    fun setGuias(nuevasGuias: List<Guia>) {
        guias = nuevasGuias
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GuiaViewHolder {
        val vista = LayoutInflater.from(parent.context).inflate(R.layout.item_guia, parent, false)
        return GuiaViewHolder(vista)
    }

    override fun onBindViewHolder(holder: GuiaViewHolder, position: Int) {
        val guia = guias[position]

        holder.tvTitulo.text = guia.titulo
        holder.tvJuego.text = guia.juego
        holder.tvInfo.text = "${guia.categoria} · ${guia.plataforma} · ${guia.dificultad}"
        holder.tvAutor.text = "por ${guia.autor}"
        holder.rbValoracion.rating = guia.valoracionMostrada()
        // La X roja marca las guías guardadas en el botín
        holder.ivFavorita.visibility = if (guia.favorita) View.VISIBLE else View.GONE
        if (alQuitarFavorita != null) {
            holder.ivFavorita.setOnClickListener { alQuitarFavorita.invoke(guia) }
        } else {
            holder.ivFavorita.isClickable = false
        }
        ImagenUtils.cargarPortada(holder.ivPortada, guia.imagen)

        holder.itemView.setOnClickListener { alPulsar(guia) }
    }

    override fun getItemCount() = guias.size

    /** Guarda las vistas de cada tarjeta para no buscarlas cada vez. */
    class GuiaViewHolder(vista: View) : RecyclerView.ViewHolder(vista) {
        val ivPortada: ImageView = vista.findViewById(R.id.ivPortada)
        val ivFavorita: ImageView = vista.findViewById(R.id.ivFavorita)
        val tvTitulo: TextView = vista.findViewById(R.id.tvTitulo)
        val tvJuego: TextView = vista.findViewById(R.id.tvJuego)
        val tvInfo: TextView = vista.findViewById(R.id.tvInfo)
        val tvAutor: TextView = vista.findViewById(R.id.tvAutor)
        val rbValoracion: RatingBar = vista.findViewById(R.id.rbValoracion)
    }
}
