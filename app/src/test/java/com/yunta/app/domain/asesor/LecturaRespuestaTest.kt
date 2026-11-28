package com.yunta.app.domain.asesor

import com.yunta.app.domain.asesor.model.AutorMensaje
import com.yunta.app.domain.asesor.model.MensajeChat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LecturaRespuestaTest {

    private fun mensaje(autor: AutorMensaje, texto: String) = MensajeChat(autor = autor, texto = texto, fechaHora = 0)

    @Test
    fun conversacionVacia_noHayNadaQueLeer() {
        assertNull(ultimaRespuestaDeYunta(emptyList()))
    }

    @Test
    fun siElUltimoEsDeYunta_selee() {
        val mensajes = listOf(
            mensaje(AutorMensaje.USUARIO, "¿Cuánto me queda?"),
            mensaje(AutorMensaje.YUNTA, "Te quedan 200 soles."),
        )
        assertEquals("Te quedan 200 soles.", ultimaRespuestaDeYunta(mensajes))
    }

    @Test
    fun siElUltimoEsDelUsuario_noSeLee() {
        val mensajes = listOf(
            mensaje(AutorMensaje.YUNTA, "Hola"),
            mensaje(AutorMensaje.USUARIO, "¿Cuánto me queda?"),
        )
        assertNull(ultimaRespuestaDeYunta(mensajes))
    }
}
