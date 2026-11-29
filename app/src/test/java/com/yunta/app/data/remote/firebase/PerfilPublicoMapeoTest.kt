package com.yunta.app.data.remote.firebase

import com.yunta.app.domain.model.PerfilPublico
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PerfilPublicoMapeoTest {

    private val perfil = PerfilPublico("uid1", "Ana", "K7M2QX", 4, 9)

    @Test
    fun elMapaTieneSoloLosCincoCamposPermitidos() {
        val mapa = perfil.aMapa("marca")
        assertEquals(CAMPOS_PERFIL, mapa.keys)
        assertEquals(5, mapa.size)
    }

    @Test
    fun elMapaNoLlevaMontosNiElUid() {
        val claves = perfil.aMapa("marca").keys
        assertTrue(claves.none { "monto" in it.lowercase() || "centimos" in it.lowercase() || it == "uid" })
    }

    @Test
    fun lasRachasViajanComoEnterosNoDecimales() {
        val mapa = perfil.aMapa("marca")
        assertTrue(mapa["racha"] is Int)
        assertTrue(mapa["mejorRacha"] is Int)
        assertEquals(setOf("racha", "mejorRacha", "actualizadoEn"), mapaRacha(1, 2, "marca").keys)
    }

    @Test
    fun alLeerloDeVueltaConservaLosDatos() {
        val datos: Map<String, Any?> = perfil.aMapa("marca")
        assertEquals(perfil, datos.aPerfil("uid1"))
    }

    @Test
    fun aceptaNumerosLargosYDecimalesDeFirestore() {
        val datos = mapOf<String, Any?>("nombre" to "Ana", "codigo" to "K7M2QX", "racha" to 4L, "mejorRacha" to 9.0)
        assertEquals(PerfilPublico("u", "Ana", "K7M2QX", 4, 9), datos.aPerfil("u"))
    }

    @Test
    fun unDocumentoSinNombreOCodigoSeIgnora() {
        assertNull(mapOf<String, Any?>("codigo" to "K7M2QX").aPerfil("u"))
        assertNull(mapOf<String, Any?>("nombre" to "Ana").aPerfil("u"))
    }
}
