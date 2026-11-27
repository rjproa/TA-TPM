package com.yunta.app.data.repository

import com.yunta.app.data.local.dao.MovimientoDao
import com.yunta.app.data.local.entity.aDominio
import com.yunta.app.data.local.entity.aEntidad
import com.yunta.app.domain.model.FiltrosHistorial
import com.yunta.app.domain.model.Movimiento
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Los ViewModel dependen de esta interfaz, no de dónde se guardan los datos. */
interface MovimientoRepository {
    fun observar(filtros: FiltrosHistorial = FiltrosHistorial()): Flow<List<Movimiento>>
    suspend fun obtener(id: Long): Movimiento?
    suspend fun agregar(movimiento: Movimiento)
    suspend fun actualizar(movimiento: Movimiento)
    suspend fun eliminar(id: Long)
}

class MovimientoRepositoryRoom(private val dao: MovimientoDao) : MovimientoRepository {

    override fun observar(filtros: FiltrosHistorial): Flow<List<Movimiento>> =
        dao.observar(
            desde = filtros.desde?.toEpochDay(),
            hasta = filtros.hasta?.toEpochDay(),
            categoriaId = filtros.categoriaId,
            medioPago = filtros.medioPago?.name,
        ).map { filas -> filas.map { it.aDominio() } }

    override suspend fun obtener(id: Long): Movimiento? = dao.obtener(id)?.aDominio()

    override suspend fun agregar(movimiento: Movimiento) {
        dao.insertar(movimiento.copy(id = 0).aEntidad())
    }

    override suspend fun actualizar(movimiento: Movimiento) = dao.actualizar(movimiento.aEntidad())

    override suspend fun eliminar(id: Long) = dao.eliminar(id)
}
