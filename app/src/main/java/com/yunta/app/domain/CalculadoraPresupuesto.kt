package com.yunta.app.domain

import com.yunta.app.domain.model.Ajustes
import com.yunta.app.domain.model.GrupoPresupuesto
import com.yunta.app.domain.model.Movimiento
import com.yunta.app.domain.model.Porcentajes
import com.yunta.app.domain.model.TipoMovimiento
import java.time.LocalDate

private const val UMBRAL_CERCA = 80
private const val UMBRAL_AGOTADO = 100

enum class NivelAlerta { NINGUNA, CERCA, AGOTADO }

enum class ErrorPorcentajes { FUERA_DE_RANGO, NO_SUMAN_100 }

data class EstadoGrupo(
    val grupo: GrupoPresupuesto,
    val asignadoCentimos: Long,
    val gastadoCentimos: Long,
) {
    /** Negativo cuando el grupo se pasó de lo asignado. */
    val disponibleCentimos: Long get() = asignadoCentimos - gastadoCentimos

    val porcentajeUsado: Int
        get() = when {
            asignadoCentimos > 0 -> (gastadoCentimos * 100 / asignadoCentimos).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            gastadoCentimos == 0L -> 0
            else -> 100
        }

    /** Ahorrar todo lo asignado es una meta cumplida, no un aviso. */
    val alerta: NivelAlerta
        get() = when {
            grupo == GrupoPresupuesto.AHORRO -> NivelAlerta.NINGUNA
            porcentajeUsado >= UMBRAL_AGOTADO -> NivelAlerta.AGOTADO
            porcentajeUsado >= UMBRAL_CERCA -> NivelAlerta.CERCA
            else -> NivelAlerta.NINGUNA
        }
}

data class EstadoPresupuesto(
    val periodo: Periodo,
    val ingresoMensualCentimos: Long,
    /** En el orden NECESIDAD, GUSTO, AHORRO. */
    val grupos: List<EstadoGrupo>,
    val gastadoTotalCentimos: Long,
) {
    // Se usa el ingreso configurado: los ingresos registrados no suben el presupuesto.
    val disponibleCentimos: Long get() = ingresoMensualCentimos - gastadoTotalCentimos
}

/** Reparte el ingreso entre los tres grupos; el ahorro absorbe el residuo para que siempre sume el total. */
fun asignar(ingresoCentimos: Long, porcentajes: Porcentajes): Map<GrupoPresupuesto, Long> {
    val necesidades = ingresoCentimos * porcentajes.necesidades / 100
    val gustos = ingresoCentimos * porcentajes.gustos / 100
    return linkedMapOf(
        GrupoPresupuesto.NECESIDAD to necesidades,
        GrupoPresupuesto.GUSTO to gustos,
        GrupoPresupuesto.AHORRO to ingresoCentimos - necesidades - gustos,
    )
}

fun calcularPresupuesto(
    ajustes: Ajustes,
    movimientos: List<Movimiento>,
    hoy: LocalDate,
): EstadoPresupuesto {
    val periodo = periodoQueContiene(hoy, ajustes.diaInicioPeriodo)
    val gastos = movimientos.filter { it.tipo == TipoMovimiento.GASTO && it.fecha in periodo }
    val asignado = asignar(ajustes.ingresoMensualCentimos, ajustes.porcentajes)
    val grupos = GrupoPresupuesto.entries.map { grupo ->
        EstadoGrupo(
            grupo = grupo,
            asignadoCentimos = asignado.getValue(grupo),
            gastadoCentimos = gastos.filter { it.categoria.grupo == grupo }.sumOf { it.montoCentimos },
        )
    }
    return EstadoPresupuesto(
        periodo = periodo,
        ingresoMensualCentimos = ajustes.ingresoMensualCentimos,
        grupos = grupos,
        gastadoTotalCentimos = gastos.sumOf { it.montoCentimos },
    )
}

fun validarPorcentajes(p: Porcentajes): ErrorPorcentajes? {
    val valores = listOf(p.necesidades, p.gustos, p.ahorro)
    return when {
        valores.any { it !in 0..100 } -> ErrorPorcentajes.FUERA_DE_RANGO
        valores.sum() != 100 -> ErrorPorcentajes.NO_SUMAN_100
        else -> null
    }
}