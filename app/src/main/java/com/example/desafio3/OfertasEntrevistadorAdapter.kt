package com.example.desafio3

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.desafio3.model.Job

class OfertasEntrevistadorAdapter(
    private var ofertas: List<Job>,
    private val onOfertaClick: (Job) -> Unit
) : RecyclerView.Adapter<OfertasEntrevistadorAdapter.OfertaViewHolder>() {

    class OfertaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvPuesto: TextView = itemView.findViewById(R.id.tvPuesto)
        val tvEmpresa: TextView = itemView.findViewById(R.id.tvEmpresa)
        val tvDescripcion: TextView = itemView.findViewById(R.id.tvDescripcion)
        val tvSalario: TextView = itemView.findViewById(R.id.tvSalario)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OfertaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_oferta_entrevistador, parent, false)
        return OfertaViewHolder(view)
    }

    override fun onBindViewHolder(holder: OfertaViewHolder, position: Int) {
        val oferta = ofertas[position]

        holder.tvPuesto.text = oferta.puesto
        holder.tvEmpresa.text = oferta.empresa
        holder.tvDescripcion.text = oferta.descripcion
        holder.tvSalario.text = "$${oferta.salario}"

        holder.itemView.setOnClickListener {
            onOfertaClick(oferta)
        }

        holder.itemView.isClickable = true
        holder.itemView.isFocusable = true
    }

    override fun getItemCount(): Int = ofertas.size

    fun updateData(newOfertas: List<Job>) {
        ofertas = newOfertas
        notifyDataSetChanged()
    }
}