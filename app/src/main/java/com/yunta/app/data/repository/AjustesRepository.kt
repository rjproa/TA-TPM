package com.yunta.app.data.repository

import com.yunta.app.data.local.dao.AjustesDao
import com.yunta.app.data.local.entity.aDominio
import com.yunta.app.data.local.entity.aEntidad
import com.yunta.app.domain.model.Ajustes
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface AjustesRepository {
    /** Nulo mientras el usuario no configura su presupuesto. */
    val ajustes: Flow<Ajustes?>
    suspend fun guardar(ajustes: Ajustes)
    suspend fun guardarRecordatorio(activo: Boolean, minutosDelDia: Int)

    /** Verdadero por defecto, también mientras no hay ajustes guardados. */
    val vozActivada: Flow<Boolean>
    suspend fun guardarVozActivada(activada: Boolean)
}

class AjustesRepositoryRoom(private val dao: AjustesDao) : AjustesRepository {

    override val ajustes: Flow<Ajustes?> = dao.observar().map { it?.aDominio() }

    override suspend fun guardar(ajustes: Ajustes) = dao.guardar(ajustes.aEntidad())

    override suspend fun guardarRecordatorio(activo: Boolean, minutosDelDia: Int) =
        dao.actualizarRecordatorio(activo, minutosDelDia)

    override val vozActivada: Flow<Boolean> = dao.observarVozActivada().map { it ?: true }

    override suspend fun guardarVozActivada(activada: Boolean) = dao.actualizarVozActivada(activada)
}