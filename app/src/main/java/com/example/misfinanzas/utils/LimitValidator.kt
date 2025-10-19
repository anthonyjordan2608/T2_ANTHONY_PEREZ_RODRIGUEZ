package com.example.misfinanzas.utils

object LimitValidator {

    fun calcularPorcentajeUso(totalGastado: Double, limite: Double): Double {
        return if (limite > 0) {
            (totalGastado / limite) * 100
        } else {
            0.0
        }
    }

    fun obtenerNivelAlerta(porcentajeUso: Double): NivelAlerta {
        return when {
            porcentajeUso >= 100 -> NivelAlerta.EXCEDIDO
            porcentajeUso >= 80 -> NivelAlerta.ALTO
            porcentajeUso >= 50 -> NivelAlerta.MEDIO
            else -> NivelAlerta.BAJO
        }
    }

    fun generarMensajeAlerta(
        categoriaNombre: String,
        totalGastado: Double,
        limite: Double,
        porcentajeUso: Double
    ): String {
        return when (obtenerNivelAlerta(porcentajeUso)) {
            NivelAlerta.EXCEDIDO ->
                "∆ Has excedido el límite de $categoriaNombre: $${String.format("%.2f", totalGastado)} de $${String.format("%.2f", limite)}"

            NivelAlerta.ALTO ->
                "⚠ Estás cerca del límite de $categoriaNombre: $${String.format("%.2f", totalGastado)} de $${String.format("%.2f", limite)} (${porcentajeUso.toInt()}%)"

            NivelAlerta.MEDIO ->
                "ℹ Has usado el ${porcentajeUso.toInt()}% del límite de $categoriaNombre"

            NivelAlerta.BAJO ->
                "✓ Estás dentro del límite de $categoriaNombre (${porcentajeUso.toInt()}%)"
        }
    }

    enum class NivelAlerta {
        BAJO, MEDIO, ALTO, EXCEDIDO
    }
}

