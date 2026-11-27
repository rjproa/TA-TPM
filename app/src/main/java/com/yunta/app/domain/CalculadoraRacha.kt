package com.yunta.app.domain

import com.yunta.app.domain.model.Racha
import java.time.LocalDate

/** La racha de hoy sigue viva si el último registro fue ayer: el día aún no termina. */
fun calcularRacha(diasConRegistro: Set<LocalDate>, hoy: LocalDate): Racha {
    val inicio = when {
        hoy in diasConRegistro -> hoy
        hoy.minusDays(1) in diasConRegistro -> hoy.minusDays(1)
        else -> null
    }
    var actual = 0
    var dia = inicio
    while (dia != null && dia in diasConRegistro) {
        actual++
        dia = dia.minusDays(1)
    }

    var mejor = 0
    var secuencia = 0
    var anterior: LocalDate? = null
    for (fecha in diasConRegistro.sorted()) {
        secuencia = if (anterior != null && fecha == anterior.plusDays(1)) secuencia + 1 else 1
        mejor = maxOf(mejor, secuencia)
        anterior = fecha
    }
    return Racha(actual, mejor)
}