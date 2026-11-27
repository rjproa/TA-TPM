package com.yunta.app.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Duration
import java.time.LocalDateTime

class CalculadoraRecordatorioTest {

    private fun hora(texto: String) = LocalDateTime.parse(texto)

    @Test
    fun siLaHoraAunNoPasoEsHoy() {
        assertEquals(Duration.ofHours(3), demoraHastaRecordatorio(hora("2026-11-26T18:00:00"), 21 * 60))
    }

    @Test
    fun siLaHoraYaPasoEsMananaMismaHora() {
        assertEquals(Duration.ofHours(23), demoraHastaRecordatorio(hora("2026-11-26T22:00:00"), 21 * 60))
    }

    @Test
    fun aLaHoraExactaEsMananaMismaHora() {
        assertEquals(Duration.ofHours(24), demoraHastaRecordatorio(hora("2026-11-26T21:00:00"), 21 * 60))
    }

    @Test
    fun respetaLosMinutos() {
        assertEquals(Duration.ofMinutes(45), demoraHastaRecordatorio(hora("2026-11-26T07:00:00"), 7 * 60 + 45))
    }
}