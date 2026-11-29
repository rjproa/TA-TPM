package com.yunta.app.data.remote.firebase

import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.TimeoutCancellationException

enum class TipoErrorAmigos {
    CODIGO_INVALIDO,
    NO_ENCONTRADO,
    CODIGO_PROPIO,
    YA_AGREGADO,
    SIN_CONEXION,
    TIEMPO_AGOTADO,
    SIN_PERMISO,
    NO_CONFIGURADO,
    OTRO,
}

class ErrorAmigos(val tipo: TipoErrorAmigos, causa: Throwable? = null) : Exception(tipo.name, causa)

fun traducirErrorAmigos(error: Throwable): ErrorAmigos = when (error) {
    is ErrorAmigos -> error
    is TimeoutCancellationException -> ErrorAmigos(TipoErrorAmigos.TIEMPO_AGOTADO, error)
    is FirebaseNoConfiguradoException -> ErrorAmigos(TipoErrorAmigos.NO_CONFIGURADO, error)
    is FirebaseFirestoreException -> ErrorAmigos(
        when (error.code) {
            FirebaseFirestoreException.Code.UNAVAILABLE -> TipoErrorAmigos.SIN_CONEXION
            FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> TipoErrorAmigos.TIEMPO_AGOTADO
            FirebaseFirestoreException.Code.PERMISSION_DENIED,
            FirebaseFirestoreException.Code.UNAUTHENTICATED -> TipoErrorAmigos.SIN_PERMISO
            else -> TipoErrorAmigos.OTRO
        },
        error,
    )
    else -> ErrorAmigos(TipoErrorAmigos.OTRO, error)
}
