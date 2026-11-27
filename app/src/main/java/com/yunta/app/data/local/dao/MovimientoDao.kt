package com.yunta.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.yunta.app.data.local.entity.MovimientoConCategoria
import com.yunta.app.data.local.entity.MovimientoEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface MovimientoDao {

    /** Las fechas se guardan como día de la época (LocalDate.toEpochDay); un parámetro nulo no filtra. */
    @Transaction
    @Query(
        """
        SELECT * FROM movimientos
        WHERE (:desde IS NULL OR fecha >= :desde)
          AND (:hasta IS NULL OR fecha <= :hasta)
          AND (:categoriaId IS NULL OR categoria_id = :categoriaId)
          AND (:medioPago IS NULL OR medio_pago = :medioPago)
        ORDER BY fecha DESC, id DESC
        """
    )
    fun observar(
        desde: Long? = null,
        hasta: Long? = null,
        categoriaId: Long? = null,
        medioPago: String? = null,
    ): Flow<List<MovimientoConCategoria>>

    @Transaction
    @Query("SELECT * FROM movimientos WHERE id = :id")
    suspend fun obtener(id: Long): MovimientoConCategoria?

    @Query("SELECT DISTINCT fecha FROM movimientos")
    fun observarFechas(): Flow<List<LocalDate>>

    @Query("SELECT COUNT(*) FROM movimientos WHERE fecha = :fecha")
    suspend fun contarEnFecha(fecha: LocalDate): Int

    @Insert
    suspend fun insertar(movimiento: MovimientoEntity): Long

    @Update
    suspend fun actualizar(movimiento: MovimientoEntity)

    @Query("DELETE FROM movimientos WHERE id = :id")
    suspend fun eliminar(id: Long)
}
