package com.example.desafio3.data

import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await

object RealtimeDatabaseService {
    private val database: FirebaseDatabase = Firebase.database
    private val usuariosRef = database.getReference("usuarios")
    private val solicitudesRef = database.getReference("solicitudes")

    suspend fun guardarUsuario(usuario: Usuario): Boolean {
        return try {
            usuariosRef.child(usuario.firebaseUid).setValue(usuario).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun obtenerUsuario(uid: String): Usuario? {
        return try {
            val snapshot = usuariosRef.child(uid).get().await()
            snapshot.getValue(Usuario::class.java)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun obtenerUsuarioPorEmail(email: String): Usuario? {
        return try {
            val snapshot = usuariosRef.get().await()
            snapshot.children.mapNotNull {
                it.getValue(Usuario::class.java)
            }.firstOrNull { it.correo == email }
        } catch (e: Exception) {
            null
        }
    }

    suspend fun guardarSolicitudTrabajo(solicitud: SolicitudTrabajo): Boolean {
        return try {
            solicitudesRef.child(solicitud.id).setValue(solicitud).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun obtenerSolicitudesPorCandidato(candidatoId: String): List<SolicitudTrabajo> {
        return try {
            val snapshot = solicitudesRef.get().await()
            snapshot.children.mapNotNull {
                it.getValue(SolicitudTrabajo::class.java)
            }.filter { it.candidatoId == candidatoId }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun obtenerSolicitudesPorOferta(ofertaId: String): List<SolicitudTrabajo> {
        return try {
            val snapshot = solicitudesRef.get().await()
            snapshot.children.mapNotNull {
                it.getValue(SolicitudTrabajo::class.java)
            }.filter { it.ofertaId == ofertaId }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun actualizarEstadoSolicitud(solicitudId: String, nuevoEstado: String, observaciones: String): Boolean {
        return try {
            solicitudesRef.child(solicitudId).updateChildren(
                mapOf(
                    "resultado" to nuevoEstado,
                    "observaciones" to observaciones
                )
            ).await()
            true
        } catch (e: Exception) {
            false
        }
    }
}