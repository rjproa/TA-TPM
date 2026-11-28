package com.yunta.app.data.remote.ia

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

private const val URL_BASE = "https://generativelanguage.googleapis.com/"

/** Modelo de Gemini que usa el asesor; se cambia solo aquí. */
const val MODELO_GEMINI = "gemini-3.5-flash-lite"

object ClienteRetrofit {

    // No se agrega ningún interceptor de registro: las peticiones llevan la clave en un encabezado.
    private val clienteHttp = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .callTimeout(25, TimeUnit.SECONDS)
        .build()

    val geminiApi: GeminiApi by lazy {
        Retrofit.Builder()
            .baseUrl(URL_BASE)
            .client(clienteHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GeminiApi::class.java)
    }
}
