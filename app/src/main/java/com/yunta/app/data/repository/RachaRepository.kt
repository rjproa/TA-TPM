package com.yunta.app.data.repository

import com.yunta.app.data.local.dao.DiaSinGastoDao
import com.yunta.app.data.local.dao.MovimientoDao
import com.yunta.app.data.local.entity.DiaSinGastoEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate

interface RachaRepository {
    /** Días con al menos un movimiento o marcados como «hoy no gasté». */
    val diasConRegistro: Flow<Set<LocalDate>>
    suspend fun marcarSinGasto(fecha: LocalDate)
    suspend fun hayRegistro(fecha: LocalDate): Boolean
}

class RachaRepositoryRoom(
    private val movimientos: MovimientoDao,
    private val diasSinGasto: DiaSinGastoDao,
) : RachaRepository {

    override val diasConRegistro: Flow<Set<LocalDate>> =
        combine(movimientos.observarFechas(), diasSinGasto.observarFechas()) { conMovimiento, sinGasto ->
            conMovimiento.toSet() + sinGasto
        }

    override suspend fun marcarSinGasto(fecha: LocalDate) = diasSinGasto.marcar(DiaSinGastoEntity(fecha))

    override suspend fun hayRegistro(fecha: LocalDate): Boolean =
        movimientos.contarEnFecha(fecha) > 0 || diasSinGasto.contar(fecha) > 0
}