package com.yunta.app.domain.asesor.model

enum class AutorMensaje { USUARIO, YUNTA }

data class MensajeChat(
    val id: Long = 0,
    val autor: AutorMensaje,
    val texto: String,
    /** Milisegundos desde la época. */
    val fechaHora: Long,
    /** Verdadero si Yunta respondió con los cálculos de la app porque la IA no estuvo disponible. */
    val sinIA: Boolean = false,
)
