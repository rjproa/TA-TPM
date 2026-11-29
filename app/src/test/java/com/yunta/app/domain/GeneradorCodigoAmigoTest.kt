package com.yunta.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GeneradorCodigoAmigoTest {

    @Test
    fun elCodigoTieneSeisCaracteres() {
        repeat(100) { assertEquals(6, generarCodigoAmigo(Random(it)).length) }
    }

    @Test
    fun soloUsaElAlfabetoSinCaracteresConfusos() {
        repeat(200) { semilla ->
            generarCodigoAmigo(Random(semilla)).forEach { assertTrue("$it", it in ALFABETO_CODIGO_AMIGO) }
        }
        listOf('O', '0', 'I', '1').forEach { assertFalse(it in ALFABETO_CODIGO_AMIGO) }
    }

    @Test
    fun conLaMismaSemillaDaElMismoCodigo() {
        assertEquals(generarCodigoAmigo(Random(42)), generarCodigoAmigo(Random(42)))
    }

    @Test
    fun conSemillasDistintasDaCodigosDistintos() {
        assertFalse(generarCodigoAmigo(Random(1)) == generarCodigoAmigo(Random(2)))
    }

    @Test
    fun normalizaMayusculasEspaciosYGuiones() {
        assertEquals("K7M2QX", normalizarCodigo(" k7m-2qx "))
        assertEquals("K7M2QX", normalizarCodigo("k7 m2 qx"))
        assertEquals("", normalizarCodigo(" - "))
    }

    @Test
    fun aceptaSoloCodigosDeSeisCaracteresDelAlfabeto() {
        assertTrue(esCodigoValido("K7M2QX"))
        assertFalse(esCodigoValido("K7M2Q"))
        assertFalse(esCodigoValido("K7M2QXX"))
        assertFalse(esCodigoValido("K7M2Q0"))
        assertFalse(esCodigoValido("K7M2QI"))
        assertFalse(esCodigoValido("k7m2qx"))
        assertFalse(esCodigoValido(""))
    }

    @Test
    fun unCodigoGeneradoSiempreEsValido() {
        repeat(100) { assertTrue(esCodigoValido(generarCodigoAmigo(Random(it)))) }
    }
}
