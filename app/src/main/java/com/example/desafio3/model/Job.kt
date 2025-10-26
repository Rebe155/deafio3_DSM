package com.example.desafio3.model

data class Job(
    val id: Int,
    val empresa: String,
    val puesto: String,
    val descripcion: String,
    val salario: Int
) {
    val title: String get() = puesto
    val company: String get() = empresa
    val description: String get() = descripcion
    val location: String get() = "No especificada"
    val requirements: List<String> get() = emptyList()
    val level: String get() = "No especificado"
}