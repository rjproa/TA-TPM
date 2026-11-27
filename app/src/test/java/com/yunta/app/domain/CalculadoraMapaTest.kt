package com.yunta.app.domain

import com.yunta.app.domain.model.Categoria
import com.yunta.app.domain.model.GrupoPresupuesto
import com.yunta.app.domain.model.MedioPago
import com.yunta.app.domain.model.Movimiento
import com.yunta.app.domain.model.TipoMovimiento
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class CalculadoraMapaTest {

    private val categoria = Categoria(1, "Comida", TipoMovimiento.GASTO, GrupoPresupuesto.NECESIDAD)

    private fun gasto(id: Long, latitud: Double?, longitud: Double?) = Movimiento(
        id = id,
        tipo = TipoMovimiento.GASTO,
        montoCentimos = 1_000,
        categoria = categoria,
        fecha = LocalDate.parse("2026-11-20"),
        medioPago = MedioPago.EFECTIVO,
        latitud = latitud,
        longitud = longitud,
    )

    @Test
    fun coordenadasIgualesSeAgrupanEnUnPunto() {
        val grupos = agruparPorUbicacion(
            listOf(gasto(1, -12.05, -77.04), gasto(2, -12.05, -77.04), gasto(3, -12.05, -77.04)),
        )
        assertEquals(1, grupos.size)
        assertEquals(listOf(1L, 2L, 3L), grupos[0].gastos.map { it.id })
    }

    @Test
    fun coordenadasDistintasQuedanSeparadasEnOrdenDeAparicion() {
        val grupos = agruparPorUbicacion(
            listOf(gasto(1, -12.05, -77.04), gasto(2, -12.10, -77.05), gasto(3, -12.05, -77.04)),
        )
        assertEquals(2, grupos.size)
        assertEquals(listOf(1L, 3L), grupos[0].gastos.map { it.id })
        assertEquals(listOf(2L), grupos[1].gastos.map { it.id })
    }

    @Test
    fun losGastosSinUbicacionSeDescartan() {
        assertTrue(agruparPorUbicacion(listOf(gasto(1, null, null), gasto(2, -12.0, null))).isEmpty())
    }
}
