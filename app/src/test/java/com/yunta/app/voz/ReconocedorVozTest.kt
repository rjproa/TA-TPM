package com.yunta.app.voz

import android.speech.SpeechRecognizer
import org.junit.Assert.assertEquals
import org.junit.Test

class ReconocedorVozTest {

    @Test
    fun sinCoincidenciaOSinHabla_esNoEntendido() {
        assertEquals(TipoErrorVoz.NoEntendido, tipoErrorDeReconocimiento(SpeechRecognizer.ERROR_NO_MATCH))
        assertEquals(TipoErrorVoz.NoEntendido, tipoErrorDeReconocimiento(SpeechRecognizer.ERROR_SPEECH_TIMEOUT))
    }

    @Test
    fun erroresDeRed_sonSinConexion() {
        assertEquals(TipoErrorVoz.SinConexion, tipoErrorDeReconocimiento(SpeechRecognizer.ERROR_NETWORK))
        assertEquals(TipoErrorVoz.SinConexion, tipoErrorDeReconocimiento(SpeechRecognizer.ERROR_NETWORK_TIMEOUT))
        assertEquals(TipoErrorVoz.SinConexion, tipoErrorDeReconocimiento(SpeechRecognizer.ERROR_SERVER))
    }

    @Test
    fun faltaDePermiso_esSinPermiso() {
        assertEquals(TipoErrorVoz.SinPermiso, tipoErrorDeReconocimiento(SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS))
    }

    @Test
    fun otrosCodigos_sonOtro() {
        assertEquals(TipoErrorVoz.Otro, tipoErrorDeReconocimiento(SpeechRecognizer.ERROR_AUDIO))
        assertEquals(TipoErrorVoz.Otro, tipoErrorDeReconocimiento(SpeechRecognizer.ERROR_CLIENT))
        assertEquals(TipoErrorVoz.Otro, tipoErrorDeReconocimiento(SpeechRecognizer.ERROR_RECOGNIZER_BUSY))
        assertEquals(TipoErrorVoz.Otro, tipoErrorDeReconocimiento(999))
    }

    @Test
    fun dictadoSinTextoPrevio_seUsaTalCual() {
        assertEquals("hoy gasté 30 soles", combinarDictado("", "hoy gasté 30 soles"))
    }

    @Test
    fun dictadoConTextoPrevio_seAgregaAlFinal() {
        assertEquals("quiero saber cuánto me queda", combinarDictado("quiero saber  ", "cuánto me queda"))
    }

    @Test
    fun resultadoConTexto_esResultado() {
        assertEquals(EstadoReconocimiento.Resultado("hola"), estadoTrasResultado("hola", detenidoPorUsuario = false))
    }

    @Test
    fun resultadoVacio_esNoEntendidoSalvoQueElUsuarioDetuviera() {
        assertEquals(
            EstadoReconocimiento.Error(TipoErrorVoz.NoEntendido),
            estadoTrasResultado(null, detenidoPorUsuario = false),
        )
        assertEquals(EstadoReconocimiento.Inactivo, estadoTrasResultado(null, detenidoPorUsuario = true))
    }

    @Test
    fun errorTrasDetenerAMano_noSeAvisaSoloSiEraNoEntendido() {
        assertEquals(EstadoReconocimiento.Inactivo, estadoTrasError(TipoErrorVoz.NoEntendido, detenidoPorUsuario = true))
        assertEquals(
            EstadoReconocimiento.Error(TipoErrorVoz.SinConexion),
            estadoTrasError(TipoErrorVoz.SinConexion, detenidoPorUsuario = true),
        )
        assertEquals(
            EstadoReconocimiento.Error(TipoErrorVoz.NoEntendido),
            estadoTrasError(TipoErrorVoz.NoEntendido, detenidoPorUsuario = false),
        )
    }
}
