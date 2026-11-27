package com.yunta.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.yunta.app.domain.model.Ajustes
import com.yunta.app.domain.model.Porcentajes

const val ID_AJUSTES = 1

/** Una sola fila (id = 1) con la configuración del usuario. */
@Entity(tableName = "ajustes")
data class AjustesEntity(
    @PrimaryKey val id: Int = ID_AJUSTES,
    @ColumnInfo(name = "ingreso_mensual_centimos") val ingresoMensualCentimos: Long,
    @ColumnInfo(name = "dia_inicio_periodo") val diaInicioPeriodo: Int,
    @ColumnInfo(name = "pct_necesidades") val pctNecesidades: Int,
    @ColumnInfo(name = "pct_gustos") val pctGustos: Int,
    @ColumnInfo(name = "pct_ahorro") val pctAhorro: Int,
)

fun AjustesEntity.aDominio() = Ajustes(
    ingresoMensualCentimos = ingresoMensualCentimos,
    diaInicioPeriodo = diaInicioPeriodo,
    porcentajes = Porcentajes(pctNecesidades, pctGustos, pctAhorro),
)

fun Ajustes.aEntidad() = AjustesEntity(
    ingresoMensualCentimos = ingresoMensualCentimos,
    diaInicioPeriodo = diaInicioPeriodo,
    pctNecesidades = porcentajes.necesidades,
    pctGustos = porcentajes.gustos,
    pctAhorro = porcentajes.ahorro,
)