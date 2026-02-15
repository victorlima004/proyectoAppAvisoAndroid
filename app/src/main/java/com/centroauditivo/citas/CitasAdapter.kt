package com.centroauditivo.citas

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.centroauditivo.citas.models.Cita

class CitasAdapter : RecyclerView.Adapter<CitasAdapter.CitaViewHolder>() {

    private var citas = listOf<Cita>()

    fun actualizarCitas(nuevasCitas: List<Cita>) {
        citas = nuevasCitas
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CitaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cita, parent, false)
        return CitaViewHolder(view)
    }

    override fun onBindViewHolder(holder: CitaViewHolder, position: Int) {
        val cita = citas[position]
        holder.bind(cita)
    }

    override fun getItemCount() = citas.size

    class CitaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textTitulo: TextView = itemView.findViewById(R.id.textTitulo)
        private val textMensaje: TextView = itemView.findViewById(R.id.textMensaje)
        private val textFecha: TextView = itemView.findViewById(R.id.textFecha)
        private val textHora: TextView = itemView.findViewById(R.id.textHora)

        fun bind(cita: Cita) {
            textTitulo.text = cita.titulo
            textMensaje.text = cita.mensaje
            textFecha.text = cita.fecha
            textHora.text = cita.hora
        }
    }
}