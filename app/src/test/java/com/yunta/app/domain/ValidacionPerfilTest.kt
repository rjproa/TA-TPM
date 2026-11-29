package com.yunta.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ValidacionPerfilTest {

    @Test
    fun aceptaNombresDeUnoATreintaCaracteres() {
        assertNull(validarNombrePerfil("A"))
        assertNull(validarNombrePerfil("Ana Pérez"))
        assertNull(validarNombrePerfil("a".repeat(30)))
    }

    @Test
    fun rechazaNombreVacioOSoloEspacios() {
        assertEquals(ErrorNombrePerfil.VACIO, validarNombrePerfil(""))
        assertEquals(ErrorNombrePerfil.VACIO, validarNombrePerfil("   "))
    }

    @Test
    fun rechazaMasDeTreintaCaracteres() {
        assertEquals(ErrorNombrePerfil.MUY_LARGO, validarNombrePerfil("a".repeat(31)))
    }

    @Test
    fun losEspaciosDeLosExtremosNoCuentan() {
        assertNull(validarNombrePerfil("  " + "a".repeat(30) + "  "))
    }
}
