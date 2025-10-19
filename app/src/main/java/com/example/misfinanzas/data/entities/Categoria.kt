package com.example.misfinanzas.data.entities

data class Categoria(
    val id: Int,
    val nombre: String,
    val icono: String,
    val color: String,
    val limiteMensual: Double
)