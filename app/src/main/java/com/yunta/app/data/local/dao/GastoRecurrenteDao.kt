package com.yunta.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.yunta.app.data.local.entity.GastoRecurrenteConCategoria
import com.yunta.app.data.local.entity.GastoRecurrenteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GastoRecurrenteDao {

    @Transaction
    @Query("SELECT * FROM gastos_recurrentes ORDER BY dia_del_mes, id")
    fun observarTodos(): Flow<List<GastoRecurrenteConCategoria>>

    @Transaction
    @Query("SELECT * FROM gastos_recurrentes WHERE id = :id")
    suspend fun obtener(id: Long): GastoRecurrenteConCategoria?

    @Transaction
    @Query("SELECT * FROM gastos_recurrentes WHERE activo = 1")
    suspend fun obtenerActivos(): List<GastoRecurrenteConCategoria>

    @Insert
    suspend fun insertar(gasto: GastoRecurrenteEntity): Long

    @Update
    suspend fun actualizar(gasto: GastoRecurrenteEntity)

    @Query("DELETE FROM gastos_recurrentes WHERE id = :id")
    suspend fun eliminar(id: Long)

    @Query("UPDATE gastos_recurrentes SET activo = :activo, ultimo_mes_aplicado = :ultimoMes WHERE id = :id")
    suspend fun cambiarActivo(id: Long, activo: Boolean, ultimoMes: String?)

    @Query("UPDATE gastos_recurrentes SET ultimo_mes_aplicado = :ultimoMes WHERE id = :id")
    suspend fun guardarUltimoMes(id: Long, ultimoMes: String)
}