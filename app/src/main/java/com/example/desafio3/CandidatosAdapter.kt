package com.example.desafio3

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.RadioGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.desafio3.data.SolicitudTrabajo
import com.example.desafio3.data.Usuario
import com.google.android.material.textfield.TextInputEditText

class CandidatosAdapter(
    private var candidatos: List<Pair<SolicitudTrabajo, Usuario?>>,
    private val onDecision: (SolicitudTrabajo, String, String) -> Unit
) : RecyclerView.Adapter<CandidatosAdapter.CandidatoViewHolder>() {

    class CandidatoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNombre: TextView = itemView.findViewById(R.id.tvNombreCandidato)
        val tvEmail: TextView = itemView.findViewById(R.id.tvEmailCandidato)
        val tvExperiencia: TextView = itemView.findViewById(R.id.tvExperiencia)
        val tvTitulo: TextView = itemView.findViewById(R.id.tvTituloAcademico)
        val tvEstado: TextView = itemView.findViewById(R.id.tvEstadoActual)
        val rgDecision: RadioGroup = itemView.findViewById(R.id.rgDecision)
        val etRetroalimentacion: TextInputEditText = itemView.findViewById(R.id.etRetroalimentacion)
        val btnGuardar: Button = itemView.findViewById(R.id.btnGuardarDecision)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CandidatoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_candidato, parent, false)
        return CandidatoViewHolder(view)
    }

    override fun onBindViewHolder(holder: CandidatoViewHolder, position: Int) {
        val (solicitud, usuario) = candidatos[position]

        if (usuario != null) {
            holder.tvNombre.text = "${usuario.nombre} ${usuario.apellido}"
            holder.tvEmail.text = usuario.correo
            holder.tvExperiencia.text = "Experiencia: ${usuario.anosExperiencia} años"
            holder.tvTitulo.text = "Título: ${usuario.tituloAcademico}"
        } else {
            holder.tvNombre.text = "Usuario no encontrado"
            holder.tvEmail.text = "N/A"
            holder.tvExperiencia.text = "Experiencia: N/A"
            holder.tvTitulo.text = "Título: N/A"
        }

        holder.tvEstado.text = "Estado actual: ${solicitud.resultado}"

        when (solicitud.resultado) {
            "Aprobado" -> holder.rgDecision.check(R.id.rbAceptar)
            "Rechazado" -> holder.rgDecision.check(R.id.rbRechazar)
        }

        holder.etRetroalimentacion.setText(solicitud.observaciones)

        holder.btnGuardar.setOnClickListener {
            val selectedId = holder.rgDecision.checkedRadioButtonId
            val decision = when (selectedId) {
                R.id.rbAceptar -> "Aprobado"
                R.id.rbRechazar -> "Rechazado"
                else -> "Pendiente"
            }
            val observaciones = holder.etRetroalimentacion.text.toString()

            onDecision(solicitud, decision, observaciones)
        }
    }

    override fun getItemCount(): Int = candidatos.size

    fun updateData(newCandidatos: List<Pair<SolicitudTrabajo, Usuario?>>) {
        candidatos = newCandidatos
        notifyDataSetChanged()
    }
}