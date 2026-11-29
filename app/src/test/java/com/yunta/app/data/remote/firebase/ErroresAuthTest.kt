package com.yunta.app.data.remote.firebase

import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import org.junit.Assert.assertEquals
import org.junit.Test

class ErroresAuthTest {

    @Test
    fun correoMalEscrito() {
        val error = FirebaseAuthInvalidCredentialsException("ERROR_INVALID_EMAIL", "El correo no es válido")
        assertEquals(ErrorAuth.CORREO_INVALIDO, traducirErrorAuth(error))
    }

    @Test
    fun correoYaRegistrado() {
        val error = FirebaseAuthUserCollisionException("ERROR_EMAIL_ALREADY_IN_USE", "En uso")
        assertEquals(ErrorAuth.CORREO_EN_USO, traducirErrorAuth(error))
    }

    @Test
    fun credencialesIncorrectas() {
        val error = FirebaseAuthInvalidCredentialsException("ERROR_INVALID_CREDENTIAL", "INVALID_LOGIN_CREDENTIALS")
        assertEquals(ErrorAuth.CREDENCIALES_INCORRECTAS, traducirErrorAuth(error))
    }

    @Test
    fun usuarioInexistenteSeTrataComoCredencialesIncorrectas() {
        val error = FirebaseAuthInvalidUserException("ERROR_USER_NOT_FOUND", "No existe")
        assertEquals(ErrorAuth.CREDENCIALES_INCORRECTAS, traducirErrorAuth(error))
    }

    @Test
    fun contraseniaDebil() {
        val error = FirebaseAuthWeakPasswordException("ERROR_WEAK_PASSWORD", "Débil", "Mínimo 6 caracteres")
        assertEquals(ErrorAuth.CLAVE_DEBIL, traducirErrorAuth(error))
    }

    @Test
    fun sinConexion() {
        assertEquals(ErrorAuth.SIN_CONEXION, traducirErrorAuth(FirebaseNetworkException("sin red")))
    }

    @Test
    fun demasiadosIntentos() {
        assertEquals(ErrorAuth.DEMASIADOS_INTENTOS, traducirErrorAuth(FirebaseTooManyRequestsException("bloqueado")))
    }

    @Test
    fun firebaseSinConfigurar() {
        assertEquals(ErrorAuth.NO_CONFIGURADO, traducirErrorAuth(FirebaseNoConfiguradoException()))
    }

    @Test
    fun cualquierOtroErrorEsGenerico() {
        assertEquals(ErrorAuth.OTRO, traducirErrorAuth(FirebaseException("raro")))
        assertEquals(ErrorAuth.OTRO, traducirErrorAuth(IllegalStateException()))
    }
}
