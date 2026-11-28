package com.yunta.app.data.remote.ia

import com.yunta.app.data.remote.ia.dto.GeminiRequest
import com.yunta.app.data.remote.ia.dto.GeminiRespuesta
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface GeminiApi {

    @POST("v1beta/models/{modelo}:generateContent")
    suspend fun generarContenido(
        @Path("modelo") modelo: String,
        @Header("x-goog-api-key") clave: String,
        @Body pedido: GeminiRequest,
    ): GeminiRespuesta
}
