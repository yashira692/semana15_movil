package com.example.movil_semana15.model

data class Product(
    val id: String = "",
    val codigo: String = "",
    val nombre: String = "",      // 👈 AGREGADO
    val descripcion: String = "",
    val precio: Double = 0.0,
    val cantidad: Int = 0,
    val estado: String = "",
    val categoria: String = ""
)
