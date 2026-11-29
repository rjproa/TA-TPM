package com.yunta.app.data.remote.firebase

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

enum class ErrorAuth {
    CORREO_INVALIDO,
    CORREO_EN_USO,
    CREDENCIALES_INCORRECTAS,
    CLAVE_DEBIL,
    SIN_CONEXION,
    DEMASIADOS_INTENTOS,
    NO_CONFIGURADO,
    OTRO,
}

/** Se lanza cuando la app se compiló sin `google-services.json`. */
class FirebaseNoConfiguradoException : IllegalStateException("Firebase no está configurado")

/** Convierte lo que lanza Firebase Auth en un caso que la interfaz sabe explicar. */
fun traducirErrorAuth(error: Throwable): ErrorAuth = when (error) {
    is FirebaseNoConfiguradoException -> ErrorAuth.NO_CONFIGURADO
    is FirebaseNetworkException -> ErrorAuth.SIN_CONEXION
    is FirebaseTooManyRequestsException -> ErrorAuth.DEMASIADOS_INTENTOS
    is FirebaseAuthWeakPasswordException -> ErrorAuth.CLAVE_DEBIL
    is FirebaseAuthUserCollisionException -> ErrorAuth.CORREO_EN_USO
    is FirebaseAuthInvalidUserException -> ErrorAuth.CREDENCIALES_INCORRECTAS
    is FirebaseAuthInvalidCredentialsException ->
        if (error.errorCode == "ERROR_INVALID_EMAIL") ErrorAuth.CORREO_INVALIDO else ErrorAuth.CREDENCIALES_INCORRECTAS
    is FirebaseAuthException -> porCodigo(error.errorCode, error.message)
    else -> ErrorAuth.OTRO
}

private val CODIGOS_CREDENCIALES = setOf(
    "ERROR_INVALID_CREDENTIAL",
    "ERROR_INVALID_LOGIN_CREDENTIALS",
    "ERROR_WRONG_PASSWORD",
    "ERROR_USER_NOT_FOUND",
)

private fun porCodigo(codigo: String, mensaje: String?): ErrorAuth = when {
    codigo == "ERROR_INVALID_EMAIL" -> ErrorAuth.CORREO_INVALIDO
    codigo == "ERROR_EMAIL_ALREADY_IN_USE" -> ErrorAuth.CORREO_EN_USO
    codigo == "ERROR_WEAK_PASSWORD" -> ErrorAuth.CLAVE_DEBIL
    codigo == "ERROR_TOO_MANY_REQUESTS" -> ErrorAuth.DEMASIADOS_INTENTOS
    codigo in CODIGOS_CREDENCIALES || mensaje?.contains("INVALID_LOGIN_CREDENTIALS") == true ->
        ErrorAuth.CREDENCIALES_INCORRECTAS
    else -> ErrorAuth.OTRO
}
