package com.yunta.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class CalculadoraRecurrentesTest {

    private fun fecha(texto: String) = LocalDate.parse(texto)

    @Test
    fun registraUnaVezPorMesAunqueSeCalculeVariasVeces() {
        val hoy = fecha("2026-11-10")
        val primera = fechasPendientes(5, YearMonth.of(2026, 10), hoy)
        assertEquals(listOf(fecha("2026-11-05")), primera)

        val ultimo = YearMonth.from(primera.last())
        assertTrue(fechasPendientes(5, ultimo, hoy).isEmpty())
        assertTrue(fechasPendientes(5, ultimo, fecha("2026-11-30")).isEmpty())
    }

    @Test
    fun noEsPendienteSiElDiaAunNoLlega() {
        assertTrue(fechasPendientes(20, YearMonth.of(2026, 10), fecha("2026-11-10")).isEmpty())
    }

    @Test
    fun recuperaVariosMesesAtrasados() {
        val pendientes = fechasPendientes(15, YearMonth.of(2026, 8), fecha("2026-11-20"))
        assertEquals(listOf(fecha("2026-09-15"), fecha("2026-10-15"), fecha("2026-11-15")), pendientes)
    }

    @Test
    fun cruzaElCambioDeAnio() {
        val pendientes = fechasPendientes(10, YearMonth.of(2026, 11), fecha("2027-01-12"))
        assertEquals(listOf(fecha("2026-12-10"), fecha("2027-01-10")), pendientes)
    }

    @Test
    fun dia31SeAjustaAlUltimoDiaDelMes() {
        assertEquals(fecha("2027-02-28"), fechaEnMes(YearMonth.of(2027, 2), 31))
        assertEquals(fecha("2028-02-29"), fechaEnMes(YearMonth.of(2028, 2), 31))
        assertEquals(fecha("2026-04-30"), fechaEnMes(YearMonth.of(2026, 4), 31))
        assertEquals(fecha("2026-05-31"), fechaEnMes(YearMonth.of(2026, 5), 31))
    }

    @Test
    fun dia31EnFebreroSeRegistraElUltimoDia() {
        assertEquals(listOf(fecha("2027-02-28")), fechasPendientes(31, YearMonth.of(2027, 1), fecha("2027-03-01")))
        assertTrue(fechasPendientes(31, YearMonth.of(2027, 1), fecha("2027-02-27")).isEmpty())
    }

    @Test
    fun alCrearConElDiaYaPasadoEmpiezaElMesSiguiente() {
        val hoy = fecha("2026-11-20")
        val ultimo = ultimoMesAlCrear(5, hoy)
        assertEquals(YearMonth.of(2026, 11), ultimo)
        assertTrue(fechasPendientes(5, ultimo, hoy).isEmpty())
    }

    @Test
    fun alCrearConElDiaPorLlegarSeRegistraCuandoLlegue() {
        val ultimo = ultimoMesAlCrear(25, fecha("2026-11-20"))
        assertEquals(YearMonth.of(2026, 10), ultimo)
        assertEquals(listOf(fecha("2026-11-25")), fechasPendientes(25, ultimo, fecha("2026-11-25")))
    }

    @Test
    fun alCrearConElDiaDeHoySeRegistraHoy() {
        val hoy = fecha("2026-11-20")
        assertEquals(listOf(hoy), fechasPendientes(20, ultimoMesAlCrear(20, hoy), hoy))
    }
}