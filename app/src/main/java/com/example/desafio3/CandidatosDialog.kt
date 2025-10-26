package com.example.desafio3

import android.app.AlertDialog
import android.app.Dialog
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.desafio3.data.SolicitudTrabajo
import com.example.desafio3.data.Usuario
import com.example.desafio3.data.RealtimeDatabaseService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CandidatosDialog(private val ofertaId: String, private val ofertaTitulo: String) : DialogFragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: CandidatosAdapter

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val view = requireActivity().layoutInflater.inflate(R.layout.dialog_candidatos, null)
        recyclerView = view.findViewById(R.id.rvCandidatos)

        setupRecyclerView()
        loadCandidatos()

        return AlertDialog.Builder(requireContext())
            .setView(view)
            .setTitle("Candidatos para: $ofertaTitulo")
            .setPositiveButton("Cerrar") { dialog, _ -> dialog.dismiss() }
            .create()
    }

    private fun setupRecyclerView() {
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        adapter = CandidatosAdapter(emptyList()) { solicitud, decision, observaciones ->
            actualizarEstadoSolicitud(solicitud, decision, observaciones)
        }
        recyclerView.adapter = adapter
    }

    private fun loadCandidatos() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d("CandidatosDialog", "Buscando candidatos para oferta: $ofertaId")
                val solicitudes = RealtimeDatabaseService.obtenerSolicitudesPorOferta(ofertaId)
                Log.d("CandidatosDialog", "Solicitudes encontradas: ${solicitudes.size}")

                val candidatosConInfo = mutableListOf<Pair<SolicitudTrabajo, Usuario?>>()

                for (solicitud in solicitudes) {
                    val usuario = RealtimeDatabaseService.obtenerUsuario(solicitud.candidatoId)
                    candidatosConInfo.add(Pair(solicitud, usuario))
                }

                requireActivity().runOnUiThread {
                    adapter.updateData(candidatosConInfo)
                    if (candidatosConInfo.isEmpty()) {
                        Toast.makeText(requireContext(), "No hay candidatos para esta oferta", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                Log.e("CandidatosDialog", "Error: ${e.message}")
                requireActivity().runOnUiThread {
                    Toast.makeText(requireContext(), "Error cargando candidatos: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun actualizarEstadoSolicitud(solicitud: SolicitudTrabajo, decision: String, observaciones: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val exito = RealtimeDatabaseService.actualizarEstadoSolicitud(
                    solicitud.id,
                    decision,
                    observaciones
                )

                requireActivity().runOnUiThread {
                    if (exito) {
                        Toast.makeText(requireContext(), "Estado actualizado correctamente", Toast.LENGTH_SHORT).show()
                        loadCandidatos()
                    } else {
                        Toast.makeText(requireContext(), "Error al actualizar estado", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                requireActivity().runOnUiThread {
                    Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}