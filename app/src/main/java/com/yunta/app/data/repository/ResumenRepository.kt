package com.yunta.app.data.repository

import com.yunta.app.data.local.dao.ResumenDao
import com.yunta.app.data.local.entity.aDominio
import com.yunta.app.domain.Periodo
import com.yunta.app.domain.model.GastoPorCategoria
import com.yunta.app.domain.model.Movimiento
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.LocalDate

/** Totales de gasto de un rango de fechas; todos los flujos se actualizan al cambiar los movimientos. */
interface ResumenRepository {
    /** De mayor a menor total; el porcentaje de cada fila queda en 0 hasta que lo calcule el dominio. */
    fun observarPorCategoria(periodo: Periodo): Flow<List<GastoPorCategoria>>

    /** Solo los días con gasto; los demás los completa el dominio. */
    fun observarPorDia(periodo: Periodo): Flow<Map<LocalDate, Long>>

    /** Un total por periodo, en el mismo orden de la lista recibida. */
    fun observarTotales(periodos: List<Periodo>): Flow<List<Long>>

    fun observarConUbicacion(periodo: Periodo): Flow<List<Movimiento>>
}

class ResumenRepositoryRoom(private val dao: ResumenDao) : ResumenRepository {

    override fun observarPorCategoria(periodo: Periodo): Flow<List<GastoPorCategoria>> =
        dao.observarPorCategoria(periodo.desde.toEpochDay(), periodo.hasta.toEpochDay())
            .map { filas ->
                filas.map { GastoPorCategoria(it.categoriaId, it.nombre, it.grupo, it.totalCentimos) }
            }

    override fun observarPorDia(periodo: Periodo): Flow<Map<LocalDate, Long>> =
        dao.observarPorDia(periodo.desde.toEpochDay(), periodo.hasta.toEpochDay())
            .map { filas -> filas.associate { it.fecha to it.totalCentimos } }

    override fun observarTotales(periodos: List<Periodo>): Flow<List<Long>> =
        combine(periodos.map { dao.observarTotal(it.desde.toEpochDay(), it.hasta.toEpochDay()) }) {
            it.toList()
        }

    override fun observarConUbicacion(periodo: Periodo): Flow<List<Movimiento>> =
        dao.observarConUbicacion(periodo.desde.toEpochDay(), periodo.hasta.toEpochDay())
            .map { filas -> filas.map { it.aDominio() } }
}
