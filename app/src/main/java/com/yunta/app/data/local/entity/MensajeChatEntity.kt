package com.yunta.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.yunta.app.domain.asesor.model.AutorMensaje
import com.yunta.app.domain.asesor.model.MensajeChat

@Entity(tableName = "mensajes_chat")
data class MensajeChatEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val autor: AutorMensaje,
    val texto: String,
    @ColumnInfo(name = "fecha_hora") val fechaHora: Long,
    @ColumnInfo(name = "sin_ia", defaultValue = "0") val sinIA: Boolean = false,
)

fun MensajeChatEntity.aDominio() = MensajeChat(id, autor, texto, fechaHora, sinIA)

fun MensajeChat.aEntidad() = MensajeChatEntity(id, autor, texto, fechaHora, sinIA)
