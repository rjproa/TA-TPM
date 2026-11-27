package com.yunta.app.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class PeriodoRapidoTest {

    private fun fecha(texto: String) = LocalDate.parse(texto)

    @Test
    fun ultimos7Dias_incluyeHoyYSeisDiasAtras() {
        val rango = PeriodoRapido.ULTIMOS_7_DIAS.rango(fecha("2026-11-25"))
        assertEquals(fecha("2026-11-19"), rango.start)
        assertEquals(fecha("2026-11-25"), rango.endInclusive)
    }

    @Test
    fun esteMes_vaDelPrimeroAlUltimoDia() {
        val rango = PeriodoRapido.ESTE_MES.rango(fecha("2028-02-10"))
        assertEquals(fecha("2028-02-01"), rango.start)
        assertEquals(fecha("2028-02-29"), rango.endInclusive)
    }

    @Test
    fun mesAnterior_cruzaElCambioDeAnio() {
        val rango = PeriodoRapido.MES_ANTERIOR.rango(fecha("2027-01-15"))
        assertEquals(fecha("2026-12-01"), rango.start)
        assertEquals(fecha("2026-12-31"), rango.endInclusive)
    }
}
