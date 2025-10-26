package com.example.desafio3.data

data class Usuario(
    val firebaseUid: String = "",
    val nombre: String = "",
    val apellido: String = "",
    val correo: String = "",
    val rol: String = "",
    val anosExperiencia: Int = 0,
    val tituloAcademico: String = ""
)