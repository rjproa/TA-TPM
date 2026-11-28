package com.yunta.app.domain.model

import com.yunta.app.domain.HORA_RECORDATORIO_DEFECTO

data class Porcentajes(val necesidades: Int, val gustos: Int, val ahorro: Int) {
    companion object {
        val Defecto = Porcentajes(necesidades = 50, gustos = 30, ahorro = 20)
    }
}

data class Ajustes(
    val ingresoMensualCentimos: Long,
    /** Día del mes en que el usuario cobra y empieza su periodo (1 a 31). */
    val diaInicioPeriodo: Int,
    val porcentajes: Porcentajes = Porcentajes.Defecto,
    /** Minutos desde la medianoche. */
    val horaRecordatorio: Int = HORA_RECORDATORIO_DEFECTO,
    val recordatorioActivo: Boolean = true,
    /** Si Yunta lee sus respuestas en voz alta en el chat. */
    val vozActivada: Boolean = true,
)