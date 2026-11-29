package com.yunta.app.data.repository

import com.yunta.app.data.remote.firebase.AmigosDataSource
import com.yunta.app.data.remote.firebase.ErrorAmigos
import com.yunta.app.data.remote.firebase.PerfilDataSource
import com.yunta.app.data.remote.firebase.TipoErrorAmigos
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class AmigosRepositoryAgregarTest {

    private val racha = object : RachaRepository {
        override val diasConRegistro: Flow<Set<LocalDate>> = flowOf(emptySet())
        override suspend fun marcarSinGasto(fecha: LocalDate) = Unit
        override suspend fun hayRegistro(fecha: LocalDate) = false
    }

    private fun repositorio(conexion: Boolean) =
        AmigosRepositoryFirestore(PerfilDataSource(null), AmigosDataSource(null), racha) { conexion }

    private fun errorAlAgregar(texto: String, conexion: Boolean = true): TipoErrorAmigos? = runBlocking {
        try {
            repositorio(conexion).agregarPorCodigo("yo", texto)
            null
        } catch (e: ErrorAmigos) {
            e.tipo
        }
    }

    @Test
    fun unCodigoMalFormadoSeRechazaAntesDeUsarLaRed() {
        assertEquals(TipoErrorAmigos.CODIGO_INVALIDO, errorAlAgregar("abc", conexion = false))
        assertEquals(TipoErrorAmigos.CODIGO_INVALIDO, errorAlAgregar("K7M2Q0"))
    }

    @Test
    fun conCodigoValidoSinInternetAvisaSinConexion() {
        assertEquals(TipoErrorAmigos.SIN_CONEXION, errorAlAgregar("k7m-2qx", conexion = false))
    }

    @Test
    fun conCodigoValidoYSinFirebaseAvisaQueFaltaConfigurar() {
        assertEquals(TipoErrorAmigos.NO_CONFIGURADO, errorAlAgregar("K7M2QX"))
    }
}
