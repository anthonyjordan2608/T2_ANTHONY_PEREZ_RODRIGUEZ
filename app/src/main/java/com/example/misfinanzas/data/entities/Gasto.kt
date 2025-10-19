package com.example.misfinanzas.data.entities

data class Gasto(
    val id: Int = 0,
    val monto: Double,
    val descripcion: String,
    val fecha: String,
    val categoriaId: Int
)