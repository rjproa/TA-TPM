package com.yunta.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.yunta.app.data.local.entity.DiaSinGastoEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface DiaSinGastoDao {

    @Query("SELECT fecha FROM dias_sin_gasto")
    fun observarFechas(): Flow<List<LocalDate>>

    @Query("SELECT COUNT(*) FROM dias_sin_gasto WHERE fecha = :fecha")
    suspend fun contar(fecha: LocalDate): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun marcar(dia: DiaSinGastoEntity)
}