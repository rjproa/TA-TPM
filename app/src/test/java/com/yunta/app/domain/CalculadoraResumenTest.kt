package com.yunta.app.domain

import com.yunta.app.domain.model.GastoPorCategoria
import com.yunta.app.domain.model.PuntoEvolucion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class CalculadoraResumenTest {

    private fun fecha(texto: String) = LocalDate.parse(texto)

    private fun gasto(nombre: String, centimos: Long) =
        GastoPorCategoria(categoriaId = nombre.hashCode().toLong(), nombre = nombre, grupo = null, totalCentimos = centimos)

    @Test
    fun porcentajes_seOrdenanDeMayorAMenor() {
        val resultado = calcularPorcentajes(listOf(gasto("Ocio", 2_000), gasto("Comida", 6_000), gasto("Transporte", 2_000)))
        assertEquals(listOf("Comida", "Ocio", "Transporte"), resultado.map { it.nombre })
        assertEquals(listOf(60, 20, 20), resultado.map { it.porcentaje })
    }

    @Test
    fun porcentajes_tresPartesIgualesSumanCien() {
        val resultado = calcularPorcentajes(listOf(gasto("A", 100), gasto("B", 100), gasto("C", 100)))
        assertEquals(100, resultado.sumOf { it.porcentaje })
        assertEquals(listOf(34, 33, 33), resultado.map { it.porcentaje })
    }

    @Test
    fun porcentajes_unaCategoriaMuyPequenaNoHaceQueSePaseDeCien() {
        val resultado = calcularPorcentajes(listOf(gasto("Grande", 99_999), gasto("Chica", 1), gasto("Media", 7_000)))
        assertEquals(100, resultado.sumOf { it.porcentaje })
        assertTrue(resultado.all { it.porcentaje in 0..100 })
    }

    @Test
    fun porcentajes_sinGastosDevuelveListaVacia() {
        assertTrue(calcularPorcentajes(emptyList()).isEmpty())
        assertTrue(calcularPorcentajes(listOf(gasto("A", 0))).isEmpty())
    }

    @Test
    fun serieDiaria_periodoVacioTieneUnCeroPorDia() {
        val serie = serieDiaria(Periodo(fecha("2026-11-01"), fecha("2026-11-30")), emptyMap())
        assertEquals(30, serie.size)
        assertTrue(serie.all { it.totalCentimos == 0L })
        assertEquals(fecha("2026-11-30"), serie.last().desde)
    }

    @Test
    fun serieDiaria_rellenaConCeroLosDiasSinGasto() {
        val periodo = Periodo(fecha("2026-10-30"), fecha("2026-11-05"))
        val serie = serieDiaria(periodo, mapOf(fecha("2026-11-01") to 1_500L, fecha("2026-11-05") to 300L))
        assertEquals(7, serie.size)
        assertEquals(listOf(0L, 0L, 1_500L, 0L, 0L, 0L, 300L), serie.map { it.totalCentimos })
    }

    @Test
    fun serieDiaria_mesCortoTieneSusVeintiochoDias() {
        val serie = serieDiaria(Periodo(fecha("2027-02-01"), fecha("2027-02-28")), emptyMap())
        assertEquals(28, serie.size)
    }

    @Test
    fun semanas_agrupanDeSieteEnSieteYLaUltimaEsMasCorta() {
        val serie = serieDiaria(Periodo(fecha("2026-11-01"), fecha("2026-11-30")), mapOf(fecha("2026-11-08") to 500L, fecha("2026-11-30") to 200L))
        val semanas = agruparPorSemana(serie)
        assertEquals(5, semanas.size)
        assertEquals(PuntoEvolucion(fecha("2026-11-08"), fecha("2026-11-14"), 500L), semanas[1])
        assertEquals(PuntoEvolucion(fecha("2026-11-29"), fecha("2026-11-30"), 200L), semanas[4])
    }

    @Test
    fun semanas_mesDeVeintiochoDiasSonCuatroCompletas() {
        val serie = serieDiaria(Periodo(fecha("2027-02-01"), fecha("2027-02-28")), emptyMap())
        assertEquals(4, agruparPorSemana(serie).size)
    }

    @Test
    fun comparacion_gastoMenorQueElAnterior() {
        val comparacion = compararPeriodos(actualCentimos = 75_000, anteriorCentimos = 100_000)
        assertEquals(-25_000L, comparacion.diferenciaCentimos)
        assertEquals(-25, comparacion.porcentaje)
    }

    @Test
    fun comparacion_gastoMayorQueElAnterior() {
        val comparacion = compararPeriodos(actualCentimos = 10_000, anteriorCentimos = 8_000)
        assertEquals(2_000L, comparacion.diferenciaCentimos)
        assertEquals(25, comparacion.porcentaje)
    }

    @Test
    fun comparacion_anteriorEnCeroNoTienePorcentaje() {
        val comparacion = compararPeriodos(actualCentimos = 5_000, anteriorCentimos = 0)
        assertEquals(5_000L, comparacion.diferenciaCentimos)
        assertNull(comparacion.porcentaje)
    }

    @Test
    fun comparacion_ambosEnCeroNoCambia() {
        val comparacion = compararPeriodos(0, 0)
        assertEquals(0L, comparacion.diferenciaCentimos)
        assertNull(comparacion.porcentaje)
    }

    @Test
    fun periodoAnterior_respetaElDiaDeCobroEnMesCorto() {
        val actual = Periodo(fecha("2027-02-28"), fecha("2027-03-29"))
        assertEquals(Periodo(fecha("2027-01-30"), fecha("2027-02-27")), periodoAnterior(actual, 30))
    }
}
