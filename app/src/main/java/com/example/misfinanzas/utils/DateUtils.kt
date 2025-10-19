package com.example.misfinanzas.utils

import java.text.SimpleDateFormat
import java.util.*

object DateUtils {

    fun getFechaActual(): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        return sdf.format(Date())
    }

    fun parseFecha(fecha: String): Date? {
        return try {
            SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse(fecha)
        } catch (e: Exception) {
            null
        }
    }

    fun formatearFecha(date: Date): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        return sdf.format(date)
    }

    fun esFechaValida(fecha: String): Boolean {
        return try {
            SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse(fecha)
            true
        } catch (e: Exception) {
            false
        }
    }

    fun getMesActual(): String {
        return SimpleDateFormat("MM", Locale.getDefault()).format(Date())
    }

    fun getAnoActual(): String {
        return SimpleDateFormat("yyyy", Locale.getDefault()).format(Date())
    }

    fun getPrimerDiaDelMes(): String {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return formatearFecha(calendar.time)
    }

    fun getUltimoDiaDelMes(): String {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
        }
        return formatearFecha(calendar.time)
    }

    fun esEstaSemana(fecha: String): Boolean {
        val fechaGasto = parseFecha(fecha) ?: return false
        val calendarGasto = Calendar.getInstance().apply { time = fechaGasto }
        val calendarHoy = Calendar.getInstance()

        val semanaGasto = calendarGasto.get(Calendar.WEEK_OF_YEAR)
        val semanaHoy = calendarHoy.get(Calendar.WEEK_OF_YEAR)
        val anoGasto = calendarGasto.get(Calendar.YEAR)
        val anoHoy = calendarHoy.get(Calendar.YEAR)

        return semanaGasto == semanaHoy && anoGasto == anoHoy
    }
}