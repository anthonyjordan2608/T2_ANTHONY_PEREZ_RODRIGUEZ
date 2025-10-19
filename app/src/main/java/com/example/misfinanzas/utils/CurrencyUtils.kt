package com.example.misfinanzas.utils

import java.text.DecimalFormat
import java.util.*

object CurrencyUtils {

    private val decimalFormat = DecimalFormat("#,##0.00")

    fun formatearMonto(monto: Double): String {
        return "$${decimalFormat.format(monto)}"
    }

    fun formatearMontoNegativo(monto: Double): String {
        return "-$${decimalFormat.format(monto)}"
    }

    fun parseMonto(montoStr: String): Double {
        return try {
            montoStr.replace("$", "").replace(",", "").toDouble()
        } catch (e: Exception) {
            0.0
        }
    }

    fun validarFormatoMonto(montoStr: String): Boolean {
        return try {
            montoStr.replace("$", "").replace(",", "").toDouble()
            true
        } catch (e: Exception) {
            false
        }
    }

    fun limpiarFormatoMoneda(montoFormateado: String): String {
        return montoFormateado.replace("$", "").replace(",", "")
    }
}