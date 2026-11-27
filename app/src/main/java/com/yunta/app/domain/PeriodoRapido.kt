package com.yunta.app.domain

import java.time.LocalDate

/** Rangos de fecha que el historial ofrece con un toque. Ambos extremos se incluyen. */
enum class PeriodoRapido {
    ULTIMOS_7_DIAS,
    ESTE_MES,
    MES_ANTERIOR;

    fun rango(hoy: LocalDate): ClosedRange<LocalDate> = when (this) {
        ULTIMOS_7_DIAS -> hoy.minusDays(6)..hoy
        ESTE_MES -> hoy.withDayOfMonth(1)..hoy.withDayOfMonth(hoy.lengthOfMonth())
        MES_ANTERIOR -> hoy.minusMonths(1).let { it.withDayOfMonth(1)..it.withDayOfMonth(it.lengthOfMonth()) }
    }
}
