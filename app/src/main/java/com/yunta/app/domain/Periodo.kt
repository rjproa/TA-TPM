package com.yunta.app.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Rango de fechas con ambos extremos incluidos. */
data class Periodo(val desde: LocalDate, val hasta: LocalDate) {

    operator fun contains(fecha: LocalDate): Boolean = fecha >= desde && fecha <= hasta

    /** Días que quedan contando hoy; 0 si el periodo ya terminó. */
    fun diasRestantes(hoy: LocalDate): Int =
        (ChronoUnit.DAYS.between(hoy, hasta) + 1).toInt().coerceAtLeast(0)
}