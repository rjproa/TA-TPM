package com.yunta.app.domain.asesor

import com.yunta.app.domain.asesor.model.AutorMensaje
import com.yunta.app.domain.asesor.model.AutorTurno
import com.yunta.app.domain.asesor.model.MensajeChat
import com.yunta.app.domain.asesor.model.TurnoConversacion

private const val MENSAJES_DE_CONTEXTO = 6

/**
 * Convierte los últimos mensajes del chat en el contexto que se manda a la IA.
 * Se omiten las respuestas armadas sin IA, se juntan los turnos seguidos del mismo autor
 * y el primer turno es siempre del usuario.
 */
fun armarHistorial(anteriores: List<MensajeChat>, maximo: Int = MENSAJES_DE_CONTEXTO): List<TurnoConversacion> {
    val turnos = mutableListOf<TurnoConversacion>()
    anteriores.filterNot { it.sinIA }.takeLast(maximo).forEach { mensaje ->
        val autor = if (mensaje.autor == AutorMensaje.USUARIO) AutorTurno.USUARIO else AutorTurno.IA
        val ultimo = turnos.lastOrNull()
        if (ultimo != null && ultimo.autor == autor) {
            turnos[turnos.lastIndex] = ultimo.copy(texto = ultimo.texto + "\n" + mensaje.texto)
        } else {
            turnos += TurnoConversacion(autor, mensaje.texto)
        }
    }
    return turnos.dropWhile { it.autor == AutorTurno.IA }
}
