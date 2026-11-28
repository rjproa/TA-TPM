package com.yunta.app.domain.asesor

import com.yunta.app.domain.calcularPresupuesto
import com.yunta.app.domain.calcularRacha
import com.yunta.app.domain.model.Ajustes
import com.yunta.app.domain.model.GastoPorCategoria
import com.yunta.app.domain.model.Movimiento
import com.yunta.app.domain.model.TipoMovimiento
import java.time.LocalDate

private const val CATEGORIAS_EN_CONTEXTO = 3

/** Arma el contexto con los cálculos que ya usa el resto de la app. */
fun construirContexto(
    ajustes: Ajustes,
    movimientos: List<Movimiento>,
    diasConRegistro: Set<LocalDate>,
    hoy: LocalDate,
): ContextoFinanciero {
    val presupuesto = calcularPresupuesto(ajustes, movimientos, hoy)
    val topCategorias = movimientos
        .filter { it.tipo == TipoMovimiento.GASTO && it.fecha in presupuesto.periodo }
        .groupBy { it.categoria.id }
        .map { (id, delGrupo) ->
            val categoria = delGrupo.first().categoria
            GastoPorCategoria(id, categoria.nombre, categoria.grupo, delGrupo.sumOf { it.montoCentimos })
        }
        .sortedWith(compareByDescending<GastoPorCategoria> { it.totalCentimos }.thenBy { it.nombre })
        .take(CATEGORIAS_EN_CONTEXTO)

    return ContextoFinanciero(
        hoy = hoy,
        presupuesto = presupuesto,
        diasRestantes = presupuesto.periodo.diasRestantes(hoy),
        topCategorias = topCategorias,
        racha = calcularRacha(diasConRegistro, hoy),
    )
}
