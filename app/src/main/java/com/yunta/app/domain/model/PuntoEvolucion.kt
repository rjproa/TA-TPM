package com.yunta.app.domain.model

import java.time.LocalDate

/** Gasto de un tramo del periodo: un día (desde == hasta) o una semana. */
data class PuntoEvolucion(
    val desde: LocalDate,
    val hasta: LocalDate,
    val totalCentimos: Long,
)
