package com.yunta.app.domain.asesor.model

enum class AutorTurno { USUARIO, IA }

/** Un mensaje anterior de la conversación, que se manda a la IA como contexto. */
data class TurnoConversacion(val autor: AutorTurno, val texto: String)
