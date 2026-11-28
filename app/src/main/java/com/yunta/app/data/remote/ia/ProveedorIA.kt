package com.yunta.app.data.remote.ia

import com.yunta.app.domain.asesor.model.TurnoConversacion

interface ProveedorIA {
    /** Falla (sin lanzar excepciones) si no hay clave, no hay red o la respuesta no trae texto. */
    suspend fun responder(
        sistema: String,
        historial: List<TurnoConversacion>,
        mensaje: String,
    ): Result<String>
}
