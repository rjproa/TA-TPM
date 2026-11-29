package com.yunta.app.domain.model

import java.time.Instant

sealed interface UltimoRespaldo {
    /** Todavía no hay respuesta del servidor (o no hay conexión para saberlo). */
    data object Consultando : UltimoRespaldo

    data object Ninguno : UltimoRespaldo

    data class Fecha(val instante: Instant) : UltimoRespaldo
}
