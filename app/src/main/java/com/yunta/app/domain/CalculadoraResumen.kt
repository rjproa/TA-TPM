package com.yunta.app.domain

import com.yunta.app.domain.model.ComparacionPeriodos
import com.yunta.app.domain.model.GastoPorCategoria
import com.yunta.app.domain.model.PuntoEvolucion
import java.time.LocalDate

private const val DIAS_POR_SEMANA = 7

/**
 * Ordena de mayor a menor gasto y asigna a cada categoría un porcentaje entero.
 * Se reparte con el método del mayor resto: cada una recibe la parte entera de su
 * porcentaje y los puntos que faltan hasta 100 van a las de mayor parte decimal,
 * así la suma siempre es 100. Sin gasto total devuelve una lista vacía.
 */
fun calcularPorcentajes(gastos: List<GastoPorCategoria>): List<GastoPorCategoria> {
    val conGasto = gastos.filter { it.totalCentimos > 0 }
    val total = conGasto.sumOf { it.totalCentimos }
    if (total <= 0) return emptyList()

    val ordenados = conGasto.sortedWith(
        compareByDescending<GastoPorCategoria> { it.totalCentimos }.thenBy { it.nombre }
    )
    val enteros = ordenados.map { (it.totalCentimos * 100 / total).toInt() }
    val restos = ordenados.map { it.totalCentimos * 100 % total }

    val faltan = 100 - enteros.sum()
    val conExtra = ordenados.indices
        .sortedWith(compareByDescending<Int> { restos[it] }.thenBy { it })
        .take(faltan)
        .toSet()

    return ordenados.mapIndexed { i, gasto ->
        gasto.copy(porcentaje = enteros[i] + if (i in conExtra) 1 else 0)
    }
}

/** Un punto por cada día del periodo; los días sin gasto valen 0. */
fun serieDiaria(periodo: Periodo, totalesPorDia: Map<LocalDate, Long>): List<PuntoEvolucion> =
    generateSequence(periodo.desde) { it.plusDays(1) }
        .takeWhile { it <= periodo.hasta }
        .map { dia -> PuntoEvolucion(dia, dia, totalesPorDia[dia] ?: 0L) }
        .toList()

/** Junta la serie diaria en semanas desde el inicio del periodo (días 1-7, 8-14, ...); la última puede ser más corta. */
fun agruparPorSemana(serieDiaria: List<PuntoEvolucion>): List<PuntoEvolucion> =
    serieDiaria.chunked(DIAS_POR_SEMANA).map { semana ->
        PuntoEvolucion(semana.first().desde, semana.last().hasta, semana.sumOf { it.totalCentimos })
    }

fun compararPeriodos(actualCentimos: Long, anteriorCentimos: Long) =
    ComparacionPeriodos(actualCentimos, anteriorCentimos)
