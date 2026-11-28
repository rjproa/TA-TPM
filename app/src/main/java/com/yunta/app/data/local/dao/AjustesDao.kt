package com.yunta.app.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.yunta.app.data.local.entity.AjustesEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AjustesDao {

    @Query("SELECT * FROM ajustes WHERE id = 1")
    fun observar(): Flow<AjustesEntity?>

    @Query("UPDATE ajustes SET hora_recordatorio = :minutosDelDia, recordatorio_activo = :activo WHERE id = 1")
    suspend fun actualizarRecordatorio(activo: Boolean, minutosDelDia: Int)

    @Query("SELECT voz_activada FROM ajustes WHERE id = 1")
    fun observarVozActivada(): Flow<Boolean?>

    @Query("UPDATE ajustes SET voz_activada = :activada WHERE id = 1")
    suspend fun actualizarVozActivada(activada: Boolean)

    @Upsert
    suspend fun guardar(ajustes: AjustesEntity)
}