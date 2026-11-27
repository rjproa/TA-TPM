package com.yunta.app.domain.model

import java.time.LocalDate

enum class TipoMovimiento { INGRESO, GASTO }

enum class MedioPago { EFECTIVO, YAPE_PLIN, TARJETA }

/** Cómo se creó el movimiento. Las fases de voz, chat y recurrentes usan los demás valores. */
enum class OrigenMovimiento { MANUAL, VOZ, CHAT, RECURRENTE }

/** Los montos se guardan en céntimos para no perder precisión con decimales. */
data class Movimiento(
    val id: Long = 0,
    val tipo: TipoMovimiento,
    val montoCentimos: Long,
    val categoria: Categoria,
    val fecha: LocalDate,
    val medioPago: MedioPago,
    val nota: String = "",
    val origen: OrigenMovimiento = OrigenMovimiento.MANUAL,
    /** Solo los gastos guardados con ubicación las tienen; ambas van juntas o ninguna. */
    val latitud: Double? = null,
    val longitud: Double? = null,
)
