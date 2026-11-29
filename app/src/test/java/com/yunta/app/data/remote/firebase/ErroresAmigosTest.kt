package com.yunta.app.data.remote.firebase

import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.FirebaseFirestoreException.Code
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class ErroresAmigosTest {

    private fun traducir(codigo: Code) = traducirErrorAmigos(FirebaseFirestoreException("x", codigo)).tipo

    @Test
    fun sinRedEsSinConexion() {
        assertEquals(TipoErrorAmigos.SIN_CONEXION, traducir(Code.UNAVAILABLE))
    }

    @Test
    fun tiempoVencido() {
        assertEquals(TipoErrorAmigos.TIEMPO_AGOTADO, traducir(Code.DEADLINE_EXCEEDED))
    }

    @Test
    fun permisoDenegado() {
        assertEquals(TipoErrorAmigos.SIN_PERMISO, traducir(Code.PERMISSION_DENIED))
        assertEquals(TipoErrorAmigos.SIN_PERMISO, traducir(Code.UNAUTHENTICATED))
    }

    @Test
    fun otrosCodigosDeFirestoreSonOtro() {
        assertEquals(TipoErrorAmigos.OTRO, traducir(Code.INTERNAL))
    }

    @Test
    fun unErrorNoConfiguradoSeReconoce() {
        assertEquals(TipoErrorAmigos.NO_CONFIGURADO, traducirErrorAmigos(FirebaseNoConfiguradoException()).tipo)
    }

    @Test
    fun cualquierOtraExcepcionEsOtro() {
        assertEquals(TipoErrorAmigos.OTRO, traducirErrorAmigos(IllegalStateException("x")).tipo)
    }

    @Test
    fun losErroresPropiosPasanSinCambios() {
        val error = ErrorAmigos(TipoErrorAmigos.YA_AGREGADO)
        assertSame(error, traducirErrorAmigos(error))
    }

    @Test
    fun unaEsperaAgotadaEsTiempoAgotado() {
        val vencida = runBlocking {
            try {
                withTimeout(1) { delay(1_000) }
                null
            } catch (e: TimeoutCancellationException) {
                e
            }
        }
        assertEquals(TipoErrorAmigos.TIEMPO_AGOTADO, traducirErrorAmigos(requireNotNull(vencida)).tipo)
    }
}
