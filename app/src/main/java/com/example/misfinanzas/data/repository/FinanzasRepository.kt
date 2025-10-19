package com.example.misfinanzas.data.repository

import android.content.Context
import com.example.misfinanzas.data.database.FinanzasDbHelper
import com.example.misfinanzas.data.entities.Categoria
import com.example.misfinanzas.data.entities.Gasto

class FinanzasRepository(context: Context) {
    private val dbHelper = FinanzasDbHelper(context)

    // Gastos
    fun insertarGasto(gasto: Gasto): Long {
        return dbHelper.insertarGasto(gasto)
    }

    fun obtenerGastos(): List<Gasto> {
        return dbHelper.obtenerGastos()
    }

    fun eliminarGasto(id: Int): Int {
        return dbHelper.eliminarGasto(id)
    }

    // Categorías
    fun obtenerCategorias(): List<Categoria> {
        return dbHelper.obtenerCategorias()
    }

    fun obtenerCategoriaPorId(id: Int): Categoria? {
        return dbHelper.obtenerCategorias().find { it.id == id }
    }

    // En FinanzasRepository.kt
    fun verificarLimiteMensual(categoriaId: Int, montoNuevo: Double): Triple<Boolean, Double, Double> {
        val calendar = java.util.Calendar.getInstance()
        val mesActual = String.format("%02d", calendar.get(java.util.Calendar.MONTH) + 1)
        val anoActual = calendar.get(java.util.Calendar.YEAR).toString()

        val totalActual = dbHelper.obtenerTotalMensualPorCategoria(categoriaId, mesActual, anoActual)
        val categoria = dbHelper.obtenerCategorias().find { it.id == categoriaId }

        val totalConNuevoGasto = totalActual + montoNuevo
        val excedeLimite = categoria?.let { totalConNuevoGasto > it.limiteMensual } ?: false

        return Triple(excedeLimite, totalConNuevoGasto, categoria?.limiteMensual ?: 0.0)
    }

    // Filtros
    fun obtenerGastosEstaSemana(): List<Gasto> {
        return dbHelper.obtenerGastosEstaSemana()
    }

    fun obtenerGastosPorCategoria(categoriaId: Int): List<Gasto> {
        return dbHelper.obtenerGastosPorCategoria(categoriaId)
    }

    // Obtener todos los gastos (sin filtro)
    fun obtenerTodosLosGastos(): List<Gasto> {
        return dbHelper.obtenerGastos()
    }
}