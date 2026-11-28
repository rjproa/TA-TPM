package com.yunta.app.domain.asesor.model

import com.yunta.app.domain.model.Categoria
import java.time.LocalDate

/** Lo que el asesor entiende de un mensaje del usuario. */
sealed interface Intencion {

    /** El usuario cuenta un gasto que ya hizo; hay que confirmarlo antes de guardarlo. */
    data class RegistrarGasto(
        val montoCentimos: Long,
        /** Nulo cuando el mensaje no deja deducir la categoría. */
        val categoria: Categoria?,
        val fecha: LocalDate,
    ) : Intencion

    /** Cualquier otro mensaje se responde con la IA. */
    data object Pregunta : Intencion
}
