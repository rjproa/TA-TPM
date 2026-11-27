package com.yunta.app.domain

import com.yunta.app.domain.model.Racha
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class CalculadoraRachaTest {

    private val hoy = LocalDate.parse("2026-11-26")

    private fun dias(vararg atras: Long) = atras.map { hoy.minusDays(it) }.toSet()

    @Test
    fun tresDiasSeguidosDanRachaDeTres() {
        assertEquals(Racha(3, 3), calcularRacha(dias(0, 1, 2), hoy))
    }

    @Test
    fun saltarseUnDiaReiniciaLaRacha() {
        assertEquals(Racha(2, 3), calcularRacha(dias(0, 1, 3, 4, 5), hoy))
    }

    @Test
    fun siHoyNoTieneRegistroPeroAyerSiLaRachaSigueViva() {
        assertEquals(Racha(2, 2), calcularRacha(dias(1, 2), hoy))
    }

    @Test
    fun sinRegistroDeHoyNiDeAyerLaRachaEsCero() {
        assertEquals(Racha(0, 2), calcularRacha(dias(2, 3), hoy))
    }

    @Test
    fun conjuntoVacio() {
        assertEquals(Racha(0, 0), calcularRacha(emptySet(), hoy))
    }

    @Test
    fun laMejorRachaPuedeEstarEnElPasado() {
        assertEquals(Racha(1, 4), calcularRacha(dias(0, 10, 11, 12, 13), hoy))
    }
}