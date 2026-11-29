package com.yunta.app.voz

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class TipoErrorVoz { NoEntendido, SinConexion, SinPermiso, SinServicio, Otro }

sealed interface EstadoReconocimiento {
    data object Inactivo : EstadoReconocimiento
    data class Escuchando(val textoParcial: String = "") : EstadoReconocimiento
    data class Resultado(val texto: String) : EstadoReconocimiento
    data class Error(val tipo: TipoErrorVoz) : EstadoReconocimiento
}

/**
 * Traduce un código de error de [SpeechRecognizer] al tipo que entiende la app. Sin red validada,
 * los errores genéricos o de servicio se tratan como falta de conexión: algunos motores no devuelven
 * un código de red cuando el teléfono está sin internet.
 */
fun tipoErrorDeReconocimiento(codigo: Int, hayRed: Boolean = true): TipoErrorVoz =
    ajustarPorRed(tipoPorCodigo(codigo), hayRed)

private fun tipoPorCodigo(codigo: Int): TipoErrorVoz = when (codigo) {
    SpeechRecognizer.ERROR_NO_MATCH,
    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> TipoErrorVoz.NoEntendido
    SpeechRecognizer.ERROR_NETWORK,
    SpeechRecognizer.ERROR_NETWORK_TIMEOUT,
    SpeechRecognizer.ERROR_SERVER,
    SpeechRecognizer.ERROR_SERVER_DISCONNECTED -> TipoErrorVoz.SinConexion
    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> TipoErrorVoz.SinPermiso
    else -> TipoErrorVoz.Otro
}

fun ajustarPorRed(tipo: TipoErrorVoz, hayRed: Boolean): TipoErrorVoz =
    if (!hayRed && (tipo == TipoErrorVoz.Otro || tipo == TipoErrorVoz.SinServicio)) {
        TipoErrorVoz.SinConexion
    } else {
        tipo
    }

private fun hayRedValidada(contexto: Context): Boolean {
    val administrador = contexto.getSystemService(ConnectivityManager::class.java) ?: return false
    val capacidades = administrador.getNetworkCapabilities(administrador.activeNetwork) ?: return false
    return capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
        capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
}

/** Agrega lo dictado al texto que el usuario ya había escrito. */
fun combinarDictado(textoPrevio: String, dictado: String): String {
    val previo = textoPrevio.trimEnd()
    return if (previo.isEmpty()) dictado else "$previo $dictado"
}

/** Estado final al llegar los resultados: sin texto, es error salvo que el usuario haya detenido la escucha. */
fun estadoTrasResultado(texto: String?, detenidoPorUsuario: Boolean): EstadoReconocimiento = when {
    texto != null -> EstadoReconocimiento.Resultado(texto)
    detenidoPorUsuario -> EstadoReconocimiento.Inactivo
    else -> EstadoReconocimiento.Error(TipoErrorVoz.NoEntendido)
}

/** Estado final al llegar un error; un "no entendí" tras detener a mano no se avisa. */
fun estadoTrasError(tipo: TipoErrorVoz, detenidoPorUsuario: Boolean): EstadoReconocimiento =
    if (detenidoPorUsuario && tipo == TipoErrorVoz.NoEntendido) {
        EstadoReconocimiento.Inactivo
    } else {
        EstadoReconocimiento.Error(tipo)
    }

/** Envoltorio de [SpeechRecognizer]. Debe crearse y usarse en el hilo principal. */
class ReconocedorVoz(
    private val contexto: Context,
    private val hayRed: () -> Boolean = { hayRedValidada(contexto) },
) {

    private val _estado = MutableStateFlow<EstadoReconocimiento>(EstadoReconocimiento.Inactivo)
    val estado: StateFlow<EstadoReconocimiento> = _estado.asStateFlow()

    private var reconocedor: SpeechRecognizer? = null
    private var detenidoPorUsuario = false

    /** Los avisos tardíos del motor (por ejemplo, tras cancelar) se ignoran cuando no hay sesión activa. */
    private var sesionActiva = false

    private val manejador = Handler(Looper.getMainLooper())
    private val alAgotarseEspera = Runnable {
        sesionActiva = false
        reconocedor?.cancel()
        _estado.value = EstadoReconocimiento.Error(TipoErrorVoz.NoEntendido)
    }
    private val alAgotarseCierre = Runnable {
        sesionActiva = false
        reconocedor?.cancel()
        _estado.value = EstadoReconocimiento.Inactivo
    }

    private fun reiniciarEspera() {
        manejador.removeCallbacks(alAgotarseEspera)
        manejador.postDelayed(alAgotarseEspera, ESPERA_MAXIMA_MS)
    }

    private fun cancelarTemporizadores() {
        manejador.removeCallbacks(alAgotarseEspera)
        manejador.removeCallbacks(alAgotarseCierre)
    }

    private val escucha = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) = Unit
        override fun onBeginningOfSpeech() = Unit
        override fun onRmsChanged(rmsdB: Float) = Unit
        override fun onBufferReceived(buffer: ByteArray?) = Unit
        override fun onEndOfSpeech() = Unit
        override fun onEvent(eventType: Int, params: Bundle?) = Unit

        override fun onPartialResults(partialResults: Bundle?) {
            if (!sesionActiva) return
            reiniciarEspera()
            val parcial = primerTexto(partialResults) ?: return
            _estado.value = EstadoReconocimiento.Escuchando(parcial)
        }

        override fun onResults(results: Bundle?) {
            if (!sesionActiva) return
            sesionActiva = false
            cancelarTemporizadores()
            _estado.value = estadoTrasResultado(primerTexto(results), detenidoPorUsuario)
        }

        override fun onError(error: Int) {
            if (!sesionActiva) return
            sesionActiva = false
            cancelarTemporizadores()
            _estado.value = estadoTrasError(tipoErrorDeReconocimiento(error, hayRed()), detenidoPorUsuario)
        }
    }

    fun iniciar() {
        if (!SpeechRecognizer.isRecognitionAvailable(contexto)) {
            _estado.value = EstadoReconocimiento.Error(ajustarPorRed(TipoErrorVoz.SinServicio, hayRed()))
            return
        }
        val motor = reconocedor ?: SpeechRecognizer.createSpeechRecognizer(contexto).also {
            it.setRecognitionListener(escucha)
            reconocedor = it
        }
        detenidoPorUsuario = false
        sesionActiva = true
        _estado.value = EstadoReconocimiento.Escuchando()
        val intento = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, IDIOMA)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        reiniciarEspera()
        motor.startListening(intento)
    }

    /** Termina de escuchar; si hubo voz, el resultado llega enseguida. */
    fun detener() {
        if (_estado.value !is EstadoReconocimiento.Escuchando) return
        detenidoPorUsuario = true
        cancelarTemporizadores()
        manejador.postDelayed(alAgotarseCierre, ESPERA_CIERRE_MS)
        reconocedor?.stopListening()
    }

    fun destruir() {
        sesionActiva = false
        cancelarTemporizadores()
        reconocedor?.destroy()
        reconocedor = null
        _estado.value = EstadoReconocimiento.Inactivo
    }

    private fun primerTexto(datos: Bundle?): String? =
        datos?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            ?.firstOrNull()
            ?.trim()
            ?.takeIf { it.isNotEmpty() }

    private companion object {
        const val IDIOMA = "es-PE"
        const val ESPERA_MAXIMA_MS = 12_000L
        const val ESPERA_CIERRE_MS = 3_000L
    }
}
