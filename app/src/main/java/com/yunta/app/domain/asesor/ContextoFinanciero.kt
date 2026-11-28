package com.yunta.app.domain.asesor

import com.yunta.app.domain.EstadoGrupo
import com.yunta.app.domain.EstadoPresupuesto
import com.yunta.app.domain.NivelAlerta
import com.yunta.app.domain.aSoles
import com.yunta.app.domain.model.GastoPorCategoria
import com.yunta.app.domain.model.GrupoPresupuesto
import com.yunta.app.domain.model.Racha
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy")

/**
 * Los números que Yunta puede usar para responder. No incluye nombre, correo ni notas de movimientos.
 */
data class ContextoFinanciero(
    val hoy: LocalDate,
    val presupuesto: EstadoPresupuesto,
    /** Días que quedan del periodo contando hoy; es lo que falta para el cobro. */
    val diasRestantes: Int,
    /** Las categorías con más gasto del periodo, de mayor a menor. */
    val topCategorias: List<GastoPorCategoria>,
    val racha: Racha,
) {
    fun grupo(grupo: GrupoPresupuesto): EstadoGrupo = presupuesto.grupos.first { it.grupo == grupo }

    /** Texto plano para incluir en el prompt. */
    fun aTexto(): String = buildString {
        val periodo = presupuesto.periodo
        appendLine("Fecha de hoy: ${hoy.format(FORMATO_FECHA)}")
        appendLine("Ingreso mensual: ${presupuesto.ingresoMensualCentimos.aSoles()}")
        appendLine(
            "Periodo actual: ${periodo.desde.format(FORMATO_FECHA)} al ${periodo.hasta.format(FORMATO_FECHA)}. " +
                "Días que quedan hasta el cobro: $diasRestantes"
        )
        appendLine("Gastado en el periodo: ${presupuesto.gastadoTotalCentimos.aSoles()}")
        appendLine("Disponible total del periodo: ${presupuesto.disponibleCentimos.aSoles()}")
        appendLine("Grupos del presupuesto:")
        presupuesto.grupos.forEach { estado ->
            appendLine(
                "- ${estado.grupo.nombreEnPrompt()}: límite ${estado.asignadoCentimos.aSoles()}, " +
                    "gastado ${estado.gastadoCentimos.aSoles()}, " +
                    "disponible ${estado.disponibleCentimos.aSoles()}, " +
                    "alerta: ${estado.alerta.aTexto()}"
            )
        }
        if (topCategorias.isEmpty()) {
            appendLine("Gasto por categoría: todavía no hay gastos en este periodo")
        } else {
            appendLine("Categorías con más gasto en el periodo:")
            topCategorias.forEach { appendLine("- ${it.nombre}: ${it.totalCentimos.aSoles()}") }
        }
        append("Racha: ${racha.actual} días seguidos registrando (la mejor fue de ${racha.mejor})")
    }
}

fun GrupoPresupuesto.nombreEnPrompt(): String = when (this) {
    GrupoPresupuesto.NECESIDAD -> "Necesidades"
    GrupoPresupuesto.GUSTO -> "Gustos"
    GrupoPresupuesto.AHORRO -> "Ahorro"
}

private fun NivelAlerta.aTexto(): String = when (this) {
    NivelAlerta.NINGUNA -> "ninguna"
    NivelAlerta.CERCA -> "cerca del límite"
    NivelAlerta.AGOTADO -> "límite agotado"
}
