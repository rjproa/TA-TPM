package com.yunta.app.data.remote.firebase

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlanRespaldoTest {

    @Test
    fun listaVaciaNoGeneraLotes() {
        assertTrue(particionarEnLotes(emptyList<Int>()).isEmpty())
    }

    @Test
    fun hastaElMaximoCabeEnUnSoloLote() {
        val lotes = particionarEnLotes((1..450).toList())
        assertEquals(1, lotes.size)
        assertEquals(450, lotes.single().size)
    }

    @Test
    fun unElementoMasAbreOtroLote() {
        val lotes = particionarEnLotes((1..451).toList())
        assertEquals(listOf(450, 1), lotes.map { it.size })
    }

    @Test
    fun ningunLoteSuperaElMaximoYNoSePierdeNada() {
        val operaciones = (1..1234).toList()
        val lotes = particionarEnLotes(operaciones)
        assertTrue(lotes.all { it.size <= MAX_OPERACIONES_POR_LOTE })
        assertEquals(operaciones, lotes.flatten())
    }

    @Test
    fun seBorraSoloLoQueYaNoExisteEnLocal() {
        assertEquals(setOf("2", "9"), idsABorrar(setOf("1", "2", "3", "9"), setOf("1", "3", "4")))
    }

    @Test
    fun sinSobrantesNoSeBorraNada() {
        assertTrue(idsABorrar(setOf("1", "2"), setOf("1", "2", "3")).isEmpty())
    }

    @Test
    fun siLocalEstaVacioSeBorraTodoLoRemoto() {
        assertEquals(setOf("a", "b"), idsABorrar(setOf("a", "b"), emptySet()))
    }
}
