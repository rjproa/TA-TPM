package com.yunta.app.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

class FechaRespaldoTest {

    private val zona = ZoneId.of("America/Lima")
    private val ahora = LocalDateTime.parse("2026-11-28T20:00:00").atZone(zona).toInstant()

    private fun instante(texto: String): Instant = LocalDateTime.parse(texto).atZone(zona).toInstant()

    @Test
    fun respaldoDeHoy() {
        assertEquals(
            FechaRespaldo(DiaRespaldo.HOY, "28 nov. 2026", "19:05"),
            describirRespaldo(instante("2026-11-28T19:05:00"), ahora, zona),
        )
    }

    @Test
    fun respaldoDeAyer() {
        val fecha = describirRespaldo(instante("2026-11-27T10:12:00"), ahora, zona)
        assertEquals(DiaRespaldo.AYER, fecha.dia)
        assertEquals("10:12", fecha.hora)
    }

    @Test
    fun respaldoAntiguoMuestraLaFecha() {
        assertEquals(
            FechaRespaldo(DiaRespaldo.OTRO, "12 nov. 2026", "10:12"),
            describirRespaldo(instante("2026-11-12T10:12:00"), ahora, zona),
        )
    }

    @Test
    fun laMedianocheCuentaParaElDiaNuevo() {
        val justoAntes = describirRespaldo(instante("2026-11-27T23:59:00"), ahora, zona)
        val justoDespues = describirRespaldo(instante("2026-11-28T00:00:00"), ahora, zona)
        assertEquals(DiaRespaldo.AYER, justoAntes.dia)
        assertEquals(DiaRespaldo.HOY, justoDespues.dia)
        assertEquals("00:00", justoDespues.hora)
    }

    @Test
    fun usaLaZonaHorariaIndicada() {
        // 02:30 UTC del 28 es 21:30 del 27 en Lima.
        val utc = Instant.parse("2026-11-28T02:30:00Z")
        assertEquals(DiaRespaldo.AYER, describirRespaldo(utc, ahora, zona).dia)
        assertEquals("21:30", describirRespaldo(utc, ahora, zona).hora)
    }

    @Test
    fun cadaMesTieneSuAbreviatura() {
        val abreviaturas = (1..12).map {
            describirRespaldo(instante("2020-%02d-15T12:00:00".format(it)), ahora, zona).fecha.split(" ")[1]
        }
        assertEquals(
            listOf("ene.", "feb.", "mar.", "abr.", "may.", "jun.", "jul.", "ago.", "set.", "oct.", "nov.", "dic."),
            abreviaturas,
        )
    }

    @Test
    fun fraseDeHoy() {
        val fecha = describirRespaldo(instante("2026-11-28T17:36:00"), ahora, zona)
        assertEquals("de hoy a las 17:36", describirRespaldoEnFrase(fecha))
    }

    @Test
    fun fraseDeAyer() {
        val fecha = describirRespaldo(instante("2026-11-27T10:12:00"), ahora, zona)
        assertEquals("de ayer a las 10:12", describirRespaldoEnFrase(fecha))
    }

    @Test
    fun fraseDeOtroDia() {
        val fecha = describirRespaldo(instante("2026-11-12T10:12:00"), ahora, zona)
        assertEquals("del 12 nov. 2026 a las 10:12", describirRespaldoEnFrase(fecha))
    }
}
