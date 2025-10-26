package com.example.desafio3

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.desafio3.data.SolicitudTrabajo
import java.text.SimpleDateFormat
import java.util.*

class AplicacionesAdapter(private var aplicaciones: List<SolicitudTrabajo>) :
    RecyclerView.Adapter<AplicacionesAdapter.AplicacionViewHolder>() {

    class AplicacionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvPuesto: TextView = itemView.findViewById(R.id.tvOfertaId)
        val tvEstado: TextView = itemView.findViewById(R.id.tvEstado)
        val tvFecha: TextView = itemView.findViewById(R.id.tvFecha)
        val tvObservaciones: TextView = itemView.findViewById(R.id.tvObservaciones)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AplicacionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_aplicacion, parent, false)
        return AplicacionViewHolder(view)
    }

    override fun onBindViewHolder(holder: AplicacionViewHolder, position: Int) {
        val aplicacion = aplicaciones[position]

        holder.tvPuesto.text = "Aplicación #${aplicacion.ofertaId}"
        holder.tvEstado.text = "Estado: ${aplicacion.resultado}"

        val fecha = Date(aplicacion.fechaAplicacion)
        val formatoFecha = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        holder.tvFecha.text = "Fecha: ${formatoFecha.format(fecha)}"

        holder.tvObservaciones.text = "Observaciones: ${aplicacion.observaciones}"
    }

    override fun getItemCount(): Int = aplicaciones.size

    fun updateData(newAplicaciones: List<SolicitudTrabajo>) {
        aplicaciones = newAplicaciones
        notifyDataSetChanged()
    }
}