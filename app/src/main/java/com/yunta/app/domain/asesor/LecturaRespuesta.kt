package com.yunta.app.domain.asesor

import com.yunta.app.domain.asesor.model.AutorMensaje
import com.yunta.app.domain.asesor.model.MensajeChat

/** Texto de la respuesta de Yunta que cierra la conversación, o nulo si el último mensaje no es suyo. */
fun ultimaRespuestaDeYunta(mensajes: List<MensajeChat>): String? =
    mensajes.lastOrNull()?.takeIf { it.autor == AutorMensaje.YUNTA }?.texto
