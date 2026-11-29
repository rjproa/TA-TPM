package com.yunta.app.data.remote.firebase

import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.TimeoutCancellationException

enum class TipoErrorRespaldo { SIN_CONEXION, TIEMPO_AGOTADO, SIN_RESPALDO, SIN_PERMISO, NO_CONFIGURADO, OTRO }

class ErrorRespaldo(val tipo: TipoErrorRespaldo, causa: Throwable? = null) : Exception(tipo.name, causa)

fun traducirErrorRespaldo(error: Throwable): ErrorRespaldo = when (error) {
    is ErrorRespaldo -> error
    is TimeoutCancellationException -> ErrorRespaldo(TipoErrorRespaldo.TIEMPO_AGOTADO, error)
    is FirebaseFirestoreException -> ErrorRespaldo(
        when (error.code) {
            FirebaseFirestoreException.Code.UNAVAILABLE -> TipoErrorRespaldo.SIN_CONEXION
            FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> TipoErrorRespaldo.TIEMPO_AGOTADO
            FirebaseFirestoreException.Code.PERMISSION_DENIED,
            FirebaseFirestoreException.Code.UNAUTHENTICATED -> TipoErrorRespaldo.SIN_PERMISO
            else -> TipoErrorRespaldo.OTRO
        },
        error,
    )
    else -> ErrorRespaldo(TipoErrorRespaldo.OTRO, error)
}
