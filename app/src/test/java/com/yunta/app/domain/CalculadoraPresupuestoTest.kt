package com.yunta.app.domain

import com.yunta.app.domain.model.Ajustes
import com.yunta.app.domain.model.Categoria
import com.yunta.app.domain.model.GrupoPresupuesto
import com.yunta.app.domain.model.MedioPago
import com.yunta.app.domain.model.Movimiento
import com.yunta.app.domain.model.Porcentajes
import com.yunta.app.domain.model.TipoMovimiento
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class CalculadoraPresupuestoTest {

    private val hoy = LocalDate.parse("2026-11-20")
    private val ajustes = Ajustes(ingresoMensualCentimos = 200_000, diaInicioPeriodo = 1)

    private fun gasto(
        centimos: Long,
        grupo: GrupoPresupuesto = GrupoPresupuesto.NECESIDAD,
        fecha: LocalDate = hoy,
    ) = Movimiento(
        tipo = TipoMovimiento.GASTO,
        montoCentimos = centimos,
        categoria = Categoria(1, "Prueba", TipoMovimiento.GASTO, grupo, true),
        fecha = fecha,
        medioPago = MedioPago.EFECTIVO,
    )

    private fun estado(grupo: GrupoPresupuesto, asignado: Long, gastado: Long) =
        EstadoGrupo(grupo, asignado, gastado)

    @Test
    fun asignar_dosMilSoles() {
        val reparto = asignar(200_000, Porcentajes.Defecto)
        assertEquals(100_000L, reparto[GrupoPresupuesto.NECESIDAD])
        assertEquals(60_000L, reparto[GrupoPresupuesto.GUSTO])
        assertEquals(40_000L, reparto[GrupoPresupuesto.AHORRO])
    }

    @Test
    fun asignar_conIngresoQueNoDivideExactoSumaElIngreso() {
        val reparto = asignar(199_999, Porcentajes.Defecto)
        assertEquals(199_999L, reparto.values.sum())
        assertEquals(99_999L, reparto[GrupoPresupuesto.NECESIDAD])
        assertEquals(59_999L, reparto[GrupoPresupuesto.GUSTO])
    }

    @Test
    fun calcular_sumaSoloGastosDelPeriodoPorGrupo() {
        val movimientos = listOf(
            gasto(32_000, GrupoPresupuesto.NECESIDAD),
            gasto(10_000, GrupoPresupuesto.GUSTO),
            gasto(5_000, GrupoPresupuesto.GUSTO, fecha = LocalDate.parse("2026-11-01")),
            gasto(99_999, GrupoPresupuesto.GUSTO, fecha = LocalDate.parse("2026-10-31")),
            gasto(99_999, GrupoPresupuesto.GUSTO, fecha = LocalDate.parse("2026-12-01")),
            gasto(1_000, GrupoPresupuesto.AHORRO),
            gasto(50_000).copy(tipo = TipoMovimiento.INGRESO),
        )
        val resultado = calcularPresupuesto(ajustes, movimientos, hoy)

        assertEquals(LocalDate.parse("2026-11-01"), resultado.periodo.desde)
        assertEquals(listOf(32_000L, 15_000L, 1_000L), resultado.grupos.map { it.gastadoCentimos })
        assertEquals(
            listOf(GrupoPresupuesto.NECESIDAD, GrupoPresupuesto.GUSTO, GrupoPresupuesto.AHORRO),
            resultado.grupos.map { it.grupo },
        )
        assertEquals(48_000L, resultado.gastadoTotalCentimos)
        assertEquals(152_000L, resultado.disponibleCentimos)
    }

    @Test
    fun calcular_losIngresosRegistradosNoSubenElDisponible() {
        val ingreso = gasto(500_000).copy(tipo = TipoMovimiento.INGRESO)
        assertEquals(200_000L, calcularPresupuesto(ajustes, listOf(ingreso), hoy).disponibleCentimos)
    }

    @Test
    fun alerta_porNivelDeUso() {
        assertEquals(NivelAlerta.NINGUNA, estado(GrupoPresupuesto.GUSTO, 100, 79).alerta)
        assertEquals(NivelAlerta.CERCA, estado(GrupoPresupuesto.GUSTO, 100, 80).alerta)
        assertEquals(NivelAlerta.CERCA, estado(GrupoPresupuesto.GUSTO, 100, 99).alerta)
        assertEquals(NivelAlerta.AGOTADO, estado(GrupoPresupuesto.GUSTO, 100, 100).alerta)
        assertEquals(NivelAlerta.AGOTADO, estado(GrupoPresupuesto.NECESIDAD, 100, 150).alerta)
    }

    @Test
    fun alerta_ahorroNuncaAvisa() {
        assertEquals(NivelAlerta.NINGUNA, estado(GrupoPresupuesto.AHORRO, 100, 85).alerta)
        assertEquals(NivelAlerta.NINGUNA, estado(GrupoPresupuesto.AHORRO, 100, 120).alerta)
    }

    @Test
    fun disponible_puedeSerNegativo() {
        val grupo = estado(GrupoPresupuesto.GUSTO, 10_000, 12_000)
        assertEquals(-2_000L, grupo.disponibleCentimos)
        assertEquals(120, grupo.porcentajeUsado)
    }

    @Test
    fun porcentajeUsado_conAsignadoCero() {
        assertEquals(0, estado(GrupoPresupuesto.GUSTO, 0, 0).porcentajeUsado)
        assertEquals(100, estado(GrupoPresupuesto.GUSTO, 0, 500).porcentajeUsado)
        assertEquals(NivelAlerta.AGOTADO, estado(GrupoPresupuesto.GUSTO, 0, 500).alerta)
        assertEquals(NivelAlerta.NINGUNA, estado(GrupoPresupuesto.GUSTO, 0, 0).alerta)
    }

    @Test
    fun validarPorcentajes_casos() {
        assertNull(validarPorcentajes(Porcentajes(50, 30, 20)))
        assertEquals(ErrorPorcentajes.NO_SUMAN_100, validarPorcentajes(Porcentajes(60, 30, 20)))
        assertEquals(ErrorPorcentajes.FUERA_DE_RANGO, validarPorcentajes(Porcentajes(-10, 80, 30)))
        assertEquals(ErrorPorcentajes.FUERA_DE_RANGO, validarPorcentajes(Porcentajes(101, 0, -1)))
    }
}