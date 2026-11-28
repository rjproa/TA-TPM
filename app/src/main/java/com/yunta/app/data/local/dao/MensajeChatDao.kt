package com.yunta.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.yunta.app.data.local.entity.MensajeChatEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MensajeChatDao {

    @Query("SELECT * FROM mensajes_chat ORDER BY fecha_hora, id")
    fun observarTodos(): Flow<List<MensajeChatEntity>>

    @Query("SELECT * FROM mensajes_chat ORDER BY fecha_hora DESC, id DESC LIMIT :cantidad")
    suspend fun ultimos(cantidad: Int): List<MensajeChatEntity>

    @Insert
    suspend fun insertar(mensaje: MensajeChatEntity): Long

    @Query("DELETE FROM mensajes_chat")
    suspend fun borrarTodos()
}
