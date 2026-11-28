package com.yunta.app.data.repository

import com.yunta.app.data.local.dao.AjustesDao
import com.yunta.app.data.local.entity.AjustesEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AjustesRepositoryVozTest {

    private class DaoFalso(inicial: Boolean?) : AjustesDao {
        val voz = MutableStateFlow(inicial)
        override fun observar(): Flow<AjustesEntity?> = flowOf(null)
        override suspend fun actualizarRecordatorio(activo: Boolean, minutosDelDia: Int) = Unit
        override fun observarVozActivada(): Flow<Boolean?> = voz
        override suspend fun actualizarVozActivada(activada: Boolean) {
            voz.value = activada
        }
        override suspend fun guardar(ajustes: AjustesEntity) = Unit
    }

    @Test
    fun sinAjustesGuardados_laVozEstaActivada() = runBlocking {
        assertTrue(AjustesRepositoryRoom(DaoFalso(null)).vozActivada.first())
    }

    @Test
    fun guardarVozActivada_seRefleja() = runBlocking {
        val repositorio = AjustesRepositoryRoom(DaoFalso(true))
        repositorio.guardarVozActivada(false)
        assertFalse(repositorio.vozActivada.first())
        repositorio.guardarVozActivada(true)
        assertEquals(true, repositorio.vozActivada.first())
    }
}
