package com.example.desafio3

import android.app.AlertDialog
import android.app.Dialog
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import com.example.desafio3.model.Job
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.example.desafio3.data.RealtimeDatabaseService

class DetallesOfertaDialog(
    private val job: Job,
    private val userRol: String,
    private val onApplyClick: (Job) -> Unit
) : DialogFragment() {

    private lateinit var auth: FirebaseAuth

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        auth = FirebaseAuth.getInstance()
        val view = requireActivity().layoutInflater.inflate(R.layout.dialog_detalles_oferta, null)

        setupViews(view)

        return AlertDialog.Builder(requireContext())
            .setView(view)
            .setTitle("Detalles de la Oferta")
            .setPositiveButton("Cerrar") { dialog, _ -> dialog.dismiss() }
            .create()
    }

    private fun setupViews(view: android.view.View) {
        val tvPuesto: TextView = view.findViewById(R.id.tvPuestoDetalle)
        val tvEmpresa: TextView = view.findViewById(R.id.tvEmpresaDetalle)
        val tvSalario: TextView = view.findViewById(R.id.tvSalarioDetalle)
        val tvDescripcion: TextView = view.findViewById(R.id.tvDescripcionDetalle)
        val btnAplicar: Button = view.findViewById(R.id.btnAplicarDetalle)

        tvPuesto.text = job.puesto
        tvEmpresa.text = "Empresa: ${job.empresa}"
        tvSalario.text = "Salario: $${job.salario}"
        tvDescripcion.text = job.descripcion

        if (userRol == "Candidato") {
            btnAplicar.visibility = android.view.View.VISIBLE
            btnAplicar.setOnClickListener {
                onApplyClick(job)
                dismiss()
            }

            verificarSiYaAplico(btnAplicar)
        } else {
            btnAplicar.visibility = android.view.View.GONE
        }
    }

    private fun verificarSiYaAplico(btnAplicar: Button) {
        val userId = auth.currentUser?.uid ?: return

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val aplicaciones = RealtimeDatabaseService.obtenerSolicitudesPorCandidato(userId)
                val yaAplico = aplicaciones.any { it.ofertaId == job.id.toString() }

                requireActivity().runOnUiThread {
                    if (yaAplico) {
                        btnAplicar.text = "Ya Aplicaste"
                        btnAplicar.isEnabled = false
                        btnAplicar.backgroundTintList = android.content.res.ColorStateList.valueOf(
                            android.graphics.Color.GRAY
                        )
                    }
                }
            } catch (e: Exception) {
            }
        }
    }
}