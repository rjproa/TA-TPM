package com.yunta.app.domain

import com.yunta.app.domain.model.Movimiento

/** Gastos que comparten exactamente las mismas coordenadas. */
data class GastosEnPunto(
    val latitud: Double,
    val longitud: Double,
    val gastos: List<Movimiento>,
)

/**
 * Agrupa por coordenadas idénticas, en el orden en que aparece cada punto por primera vez.
 * Con el permiso aproximado Android redondea la posición, así que varios gastos caen en el mismo punto.
 * Los gastos sin ubicación se descartan.
 */
fun agruparPorUbicacion(gastos: List<Movimiento>): List<GastosEnPunto> =
    gastos
        .filter { it.latitud != null && it.longitud != null }
        .groupBy { it.latitud!! to it.longitud!! }
        .map { (punto, enPunto) -> GastosEnPunto(punto.first, punto.second, enPunto) }
