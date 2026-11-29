package com.yunta.app.domain

import com.yunta.app.domain.model.PerfilPublico
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OrdenRankingTest {

    private fun perfil(uid: String, nombre: String, racha: Int, mejor: Int) =
        PerfilPublico(uid, nombre, "ABC234", racha, mejor)

    @Test
    fun ordenaPorRachaActualDescendente() {
        val puestos = ordenarRanking(
            listOf(perfil("a", "Ana", 2, 9), perfil("b", "Beto", 7, 7), perfil("c", "Carla", 4, 4)),
            "a",
        )
        assertEquals(listOf("b", "c", "a"), puestos.map { it.perfil.uid })
        assertEquals(listOf(1, 2, 3), puestos.map { it.posicion })
    }

    @Test
    fun conIgualRachaDecideLaMejorRacha() {
        val puestos = ordenarRanking(listOf(perfil("a", "Ana", 3, 5), perfil("b", "Beto", 3, 8)), "a")
        assertEquals(listOf("b", "a"), puestos.map { it.perfil.uid })
        assertEquals(listOf(1, 2), puestos.map { it.posicion })
    }

    @Test
    fun conIgualesRachasDecideElNombreSinDistinguirMayusculas() {
        val puestos = ordenarRanking(
            listOf(perfil("c", "carla", 3, 5), perfil("b", "Beto", 3, 5), perfil("a", "ana", 3, 5)),
            "x",
        )
        assertEquals(listOf("ana", "Beto", "carla"), puestos.map { it.perfil.nombre })
    }

    @Test
    fun losEmpatesCompartenPosicionYElSiguienteSalta() {
        val puestos = ordenarRanking(
            listOf(
                perfil("a", "Ana", 5, 5),
                perfil("b", "Beto", 5, 5),
                perfil("c", "Carla", 3, 3),
                perfil("d", "Dani", 3, 3),
                perfil("e", "Eli", 1, 1),
            ),
            "a",
        )
        assertEquals(listOf(1, 1, 3, 3, 5), puestos.map { it.posicion })
    }

    @Test
    fun mismaRachaConDistintaMejorRachaNoEmpata() {
        val puestos = ordenarRanking(listOf(perfil("a", "Ana", 3, 5), perfil("b", "Beto", 3, 6)), "a")
        assertEquals(listOf(1, 2), puestos.map { it.posicion })
    }

    @Test
    fun marcaSoloMiFila() {
        val puestos = ordenarRanking(listOf(perfil("a", "Ana", 1, 1), perfil("b", "Beto", 2, 2)), "a")
        assertEquals(listOf(false, true), puestos.map { it.soyYo })
        assertTrue(puestos.single { it.perfil.uid == "a" }.soyYo)
        assertFalse(puestos.single { it.perfil.uid == "b" }.soyYo)
    }

    @Test
    fun sinPerfilesDevuelveListaVacia() {
        assertEquals(emptyList<PuestoRanking>(), ordenarRanking(emptyList(), "a"))
    }
}
