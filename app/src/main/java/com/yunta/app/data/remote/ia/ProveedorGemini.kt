package com.yunta.app.data.remote.ia

import com.yunta.app.data.remote.ia.dto.GeminiConfiguracion
import com.yunta.app.data.remote.ia.dto.GeminiContenido
import com.yunta.app.data.remote.ia.dto.GeminiParte
import com.yunta.app.data.remote.ia.dto.GeminiPensamiento
import com.yunta.app.data.remote.ia.dto.GeminiRequest
import com.yunta.app.domain.asesor.model.AutorTurno
import com.yunta.app.domain.asesor.model.TurnoConversacion
import kotlinx.coroutines.CancellationException

private const val TEMPERATURA = 0.7
private const val MAXIMO_TOKENS = 300
private const val NIVEL_PENSAMIENTO = "minimal"

class ProveedorGemini(
    private val api: GeminiApi,
    private val clave: String,
    private val modelo: String = MODELO_GEMINI,
) : ProveedorIA {

    override suspend fun responder(
        sistema: String,
        historial: List<TurnoConversacion>,
        mensaje: String,
    ): Result<String> {
        if (clave.isBlank()) return Result.failure(IllegalStateException("Falta la clave de Gemini"))

        val turnos = historial.map { turno ->
            GeminiContenido(
                role = if (turno.autor == AutorTurno.USUARIO) "user" else "model",
                parts = listOf(GeminiParte(turno.texto)),
            )
        } + GeminiContenido(role = "user", parts = listOf(GeminiParte(mensaje)))

        val pedido = GeminiRequest(
            systemInstruction = GeminiContenido(parts = listOf(GeminiParte(sistema))),
            contents = turnos,
            generationConfig = GeminiConfiguracion(
                temperature = TEMPERATURA,
                maxOutputTokens = MAXIMO_TOKENS,
                thinkingConfig = GeminiPensamiento(thinkingLevel = NIVEL_PENSAMIENTO),
            ),
        )

        return try {
            val respuesta = api.generarContenido(modelo, clave, pedido)
            val texto = respuesta.candidates?.firstOrNull()?.content?.parts
                .orEmpty()
                .mapNotNull { it.text }
                .joinToString("")
                .trim()
            if (texto.isEmpty()) Result.failure(IllegalStateException("Respuesta vacía"))
            else Result.success(texto)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
