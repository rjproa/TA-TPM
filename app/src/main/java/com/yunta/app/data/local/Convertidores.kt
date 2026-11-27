package com.yunta.app.data.local

import androidx.room.TypeConverter
import java.time.LocalDate

/** Room guarda los enums por su nombre; solo las fechas necesitan conversión. */
class Convertidores {
    @TypeConverter
    fun fechaADia(fecha: LocalDate): Long = fecha.toEpochDay()

    @TypeConverter
    fun diaAFecha(dia: Long): LocalDate = LocalDate.ofEpochDay(dia)
}
