package com.yunta.app.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import com.yunta.app.data.local.entity.MovimientoConCategoria
import com.yunta.app.domain.model.GrupoPresupuesto
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

data class FilaGastoCategoria(
    val categoriaId: Long,
    val nombre: String,
    val grupo: GrupoPresupuesto?,
    val totalCentimos: Long,
)

data class FilaGastoDia(
    val fecha: LocalDate,
    val totalCentimos: Long,
)

/** Consultas agregadas de gastos; los ingresos nunca se suman. Las fechas son días de la época. */
@Dao
interface ResumenDao {

    @Query(
        """
        SELECT c.id AS categoriaId, c.nombre AS nombre, c.grupo AS grupo,
               SUM(m.monto_centimos) AS totalCentimos
        FROM movimientos m
        JOIN categorias c ON c.id = m.categoria_id
        WHERE m.tipo = 'GASTO' AND m.fecha >= :desde AND m.fecha <= :hasta
        GROUP BY c.id
        ORDER BY totalCentimos DESC, c.nombre
        """
    )
    fun observarPorCategoria(desde: Long, hasta: Long): Flow<List<FilaGastoCategoria>>

    @Query(
        """
        SELECT fecha, SUM(monto_centimos) AS totalCentimos
        FROM movimientos
        WHERE tipo = 'GASTO' AND fecha >= :desde AND fecha <= :hasta
        GROUP BY fecha
        ORDER BY fecha
        """
    )
    fun observarPorDia(desde: Long, hasta: Long): Flow<List<FilaGastoDia>>

    @Query(
        """
        SELECT COALESCE(SUM(monto_centimos), 0)
        FROM movimientos
        WHERE tipo = 'GASTO' AND fecha >= :desde AND fecha <= :hasta
        """
    )
    fun observarTotal(desde: Long, hasta: Long): Flow<Long>

    @Transaction
    @Query(
        """
        SELECT * FROM movimientos
        WHERE tipo = 'GASTO' AND latitud IS NOT NULL AND longitud IS NOT NULL
          AND fecha >= :desde AND fecha <= :hasta
        ORDER BY fecha DESC, id DESC
        """
    )
    fun observarConUbicacion(desde: Long, hasta: Long): Flow<List<MovimientoConCategoria>>
}
