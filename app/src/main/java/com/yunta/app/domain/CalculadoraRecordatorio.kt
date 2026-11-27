package com.yunta.app.domain

import java.time.Duration
import java.time.LocalDateTime

const val HORA_RECORDATORIO_DEFECTO = 21 * 60

/** Tiempo hasta la próxima vez que el reloj marque la hora del recordatorio. */
fun demoraHastaRecordatorio(ahora: LocalDateTime, minutosDelDia: Int): Duration {
    var proximo = ahora.toLocalDate().atTime(minutosDelDia / 60, minutosDelDia % 60)
    if (!proximo.isAfter(ahora)) proximo = proximo.plusDays(1)
    return Duration.between(ahora, proximo)
}