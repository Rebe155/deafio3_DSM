package com.example.desafio3.data

data class SolicitudTrabajo(
    val id: String = "",
    val candidatoId: String = "",
    val ofertaId: String = "",
    val resultado: String = "Pendiente",
    val fechaAplicacion: Long = 0,
    val observaciones: String = ""
)