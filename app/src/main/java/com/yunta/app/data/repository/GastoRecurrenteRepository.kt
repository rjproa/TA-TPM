package com.yunta.app.data.repository

import androidx.room.withTransaction
import com.yunta.app.data.local.YuntaDatabase
import com.yunta.app.data.local.entity.MovimientoEntity
import com.yunta.app.data.local.entity.aDominio
import com.yunta.app.data.local.entity.aEntidad
import com.yunta.app.domain.fechasPendientes
import com.yunta.app.domain.model.GastoAplicado
import com.yunta.app.domain.model.GastoRecurrente
import com.yunta.app.domain.model.OrigenMovimiento
import com.yunta.app.domain.model.TipoMovimiento
import com.yunta.app.domain.ultimoMesAlCrear
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.YearMonth

interface GastoRecurrenteRepository {
    val gastos: Flow<List<GastoRecurrente>>
    suspend fun obtener(id: Long): GastoRecurrente?
    suspend fun crear(gasto: GastoRecurrente)
    suspend fun actualizar(gasto: GastoRecurrente)
    /** Los movimientos ya registrados se conservan. */
    suspend fun eliminar(id: Long)
    suspend fun activar(id: Long, activo: Boolean)
    /** Registra los gastos fijos que ya debieron anotarse y devuelve lo registrado. */
    suspend fun aplicarPendientes(hoy: LocalDate): List<GastoAplicado>
}

class GastoRecurrenteRepositoryRoom(private val database: YuntaDatabase) : GastoRecurrenteRepository {

    private val dao = database.gastoRecurrenteDao()
    private val movimientos = database.movimientoDao()

    override val gastos: Flow<List<GastoRecurrente>> =
        dao.observarTodos().map { filas -> filas.map { it.aDominio() } }

    override suspend fun obtener(id: Long): GastoRecurrente? = dao.obtener(id)?.aDominio()

    override suspend fun crear(gasto: GastoRecurrente) {
        val inicial = gasto.copy(id = 0, ultimoMesAplicado = ultimoMesAlCrear(gasto.diaDelMes, LocalDate.now()))
        dao.insertar(inicial.aEntidad())
    }

    override suspend fun actualizar(gasto: GastoRecurrente) = dao.actualizar(gasto.aEntidad())

    override suspend fun eliminar(id: Long) = dao.eliminar(id)

    override suspend fun activar(id: Long, activo: Boolean) {
        // Al reanudar no se recuperan los meses pausados: se aplica la misma regla que al crear.
        val actual = dao.obtener(id)?.gasto ?: return
        val ultimoMes = if (activo) ultimoMesAlCrear(actual.diaDelMes, LocalDate.now()).toString() else actual.ultimoMesAplicado
        dao.cambiarActivo(id, activo, ultimoMes)
    }

    // Se relee dentro de la transacción: dos ejecuciones simultáneas no pueden duplicar un mes.
    override suspend fun aplicarPendientes(hoy: LocalDate): List<GastoAplicado> = database.withTransaction {
        val aplicados = mutableListOf<GastoAplicado>()
        for (fila in dao.obtenerActivos()) {
            val gasto = fila.aDominio()
            val fechas = fechasPendientes(gasto.diaDelMes, gasto.ultimoMesAplicado, hoy)
            if (fechas.isEmpty()) continue
            for (fecha in fechas) {
                movimientos.insertar(
                    MovimientoEntity(
                        tipo = TipoMovimiento.GASTO,
                        montoCentimos = gasto.montoCentimos,
                        categoriaId = gasto.categoria.id,
                        fecha = fecha,
                        medioPago = gasto.medioPago,
                        nota = gasto.nota,
                        origen = OrigenMovimiento.RECURRENTE,
                    )
                )
                aplicados += GastoAplicado(gasto.categoria.nombre, gasto.montoCentimos)
            }
            dao.guardarUltimoMes(gasto.id, YearMonth.from(fechas.last()).toString())
        }
        aplicados
    }
}