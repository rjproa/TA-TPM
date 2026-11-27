package com.yunta.app.domain.model

import java.time.LocalDate

/** Un valor nulo significa que ese filtro no se aplica. */
data class FiltrosHistorial(
    val desde: LocalDate? = null,
    val hasta: LocalDate? = null,
    val categoriaId: Long? = null,
    val medioPago: MedioPago? = null,
) {
    val activos: Boolean get() = desde != null || categoriaId != null || medioPago != null
}
