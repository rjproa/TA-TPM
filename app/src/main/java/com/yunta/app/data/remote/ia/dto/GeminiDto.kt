package com.yunta.app.data.remote.ia.dto

data class GeminiRequest(
    val systemInstruction: GeminiContenido,
    val contents: List<GeminiContenido>,
    val generationConfig: GeminiConfiguracion,
)

/** `role` es "user" o "model"; la instrucción de sistema no lleva rol. */
data class GeminiContenido(
    val role: String? = null,
    val parts: List<GeminiParte>,
)

data class GeminiParte(val text: String? = null)

data class GeminiConfiguracion(
    val temperature: Double,
    val maxOutputTokens: Int,
    val thinkingConfig: GeminiPensamiento,
)

/** Con nivel "minimal" el modelo casi no razona, que es más rápido. */
data class GeminiPensamiento(val thinkingLevel: String)

data class GeminiRespuesta(
    val candidates: List<GeminiCandidato>? = null,
)

data class GeminiCandidato(val content: GeminiContenido? = null)
