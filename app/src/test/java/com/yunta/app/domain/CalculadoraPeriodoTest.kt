package com.yunta.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class CalculadoraPeriodoTest {

    private fun fecha(texto: String) = LocalDate.parse(texto)
    private fun periodo(desde: String, hasta: String) = Periodo(fecha(desde), fecha(hasta))

    @Test
    fun dia30_el29DeNoviembreSigueEnElPeriodoAnterior() {
        assertEquals(periodo("2026-10-30", "2026-11-29"), periodoQueContiene(fecha("2026-11-29"), 30))
    }

    @Test
    fun dia30_el30DeNoviembreEmpiezaPeriodoNuevo() {
        assertEquals(periodo("2026-11-30", "2026-12-29"), periodoQueContiene(fecha("2026-11-30"), 30))
    }

    @Test
    fun dia1_esElMesCalendario() {
        assertEquals(periodo("2026-11-01", "2026-11-30"), periodoQueContiene(fecha("2026-11-15"), 1))
        assertEquals(periodo("2028-02-01", "2028-02-29"), periodoQueContiene(fecha("2028-02-29"), 1))
    }

    @Test
    fun dia31_enMesesCortosUsaElUltimoDia() {
        assertEquals(periodo("2027-02-28", "2027-03-30"), periodoQueContiene(fecha("2027-03-10"), 31))
    }

    @Test
    fun cambioDeAnio() {
        assertEquals(periodo("2026-12-15", "2027-01-14"), periodoQueContiene(fecha("2027-01-05"), 15))
    }

    @Test
    fun elDiaDeInicioPerteneceAlPeriodoNuevo() {
        val p = periodoQueContiene(fecha("2026-11-15"), 15)
        assertEquals(fecha("2026-11-15"), p.desde)
        assertEquals(fecha("2026-12-14"), p.hasta)
    }

    @Test
    fun contains_incluyeAmbosExtremos() {
        val p = periodo("2026-11-15", "2026-12-14")
        assertTrue(fecha("2026-11-15") in p)
        assertTrue(fecha("2026-12-14") in p)
        assertFalse(fecha("2026-11-14") in p)
        assertFalse(fecha("2026-12-15") in p)
    }

    @Test
    fun diasRestantes_cuentaHoy() {
        val p = periodo("2026-11-01", "2026-11-30")
        assertEquals(30, p.diasRestantes(fecha("2026-11-01")))
        assertEquals(5, p.diasRestantes(fecha("2026-11-26")))
        assertEquals(1, p.diasRestantes(fecha("2026-11-30")))
    }

    @Test
    fun diasRestantes_nuncaEsNegativo() {
        assertEquals(0, periodo("2026-11-01", "2026-11-30").diasRestantes(fecha("2026-12-05")))
    }
}