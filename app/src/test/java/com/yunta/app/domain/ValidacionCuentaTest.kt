package com.yunta.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidacionCuentaTest {

    @Test
    fun aceptaCorreosConFormatoValido() {
        assertTrue(correoValido("ana@correo.com"))
        assertTrue(correoValido("  ana.perez+yunta@mail.edu.pe "))
    }

    @Test
    fun rechazaCorreosMalFormados() {
        listOf("", "ana", "ana@", "@correo.com", "ana@correo", "ana correo@mail.com", "ana@@mail.com")
            .forEach { assertFalse(it, correoValido(it)) }
    }

    @Test
    fun formularioCorrectoNoTieneError() {
        assertNull(validarCredenciales("ana@correo.com", "secreta1"))
        assertNull(validarCredenciales("ana@correo.com", "secreta1", "secreta1"))
    }

    @Test
    fun correoInvalidoSeReportaPrimero() {
        assertEquals(ErrorFormulario.CORREO_INVALIDO, validarCredenciales("ana", "12", "34"))
    }

    @Test
    fun contraseniaDeMenosDeSeisCaracteres() {
        assertEquals(ErrorFormulario.CLAVE_CORTA, validarCredenciales("ana@correo.com", "12345"))
        assertNull(validarCredenciales("ana@correo.com", "123456"))
    }

    @Test
    fun confirmacionDistinta() {
        assertEquals(
            ErrorFormulario.CLAVES_DISTINTAS,
            validarCredenciales("ana@correo.com", "secreta1", "secreta2"),
        )
    }

    @Test
    fun alRecuperarSoloSeValidaElCorreo() {
        assertNull(validarCorreo("ana@correo.com"))
        assertEquals(ErrorFormulario.CORREO_INVALIDO, validarCorreo("ana"))
    }
}
