package com.yunta.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

/** Día marcado con «Hoy no gasté»: cuenta para la racha sin crear un movimiento. */
@Entity(tableName = "dias_sin_gasto")
data class DiaSinGastoEntity(@PrimaryKey val fecha: LocalDate)