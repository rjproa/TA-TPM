package com.yunta.app.domain.model

import java.time.YearMonth

data class GastoRecurrente(
    val id: Long = 0,
    val montoCentimos: Long,
    val categoria: Categoria,
    val medioPago: MedioPago,
    /** Día del mes en que se registra (1 a 31); en meses cortos se usa el último día. */
    val diaDelMes: Int,
    val nota: String = "",
    val activo: Boolean = true,
    val ultimoMesAplicado: YearMonth? = null,
)

/** Gasto fijo que se registró solo, para avisar al usuario. */
data class GastoAplicado(val categoria: String, val montoCentimos: Long)