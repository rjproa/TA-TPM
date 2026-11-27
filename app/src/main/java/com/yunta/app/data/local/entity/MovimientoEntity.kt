package com.yunta.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.yunta.app.domain.model.MedioPago
import com.yunta.app.domain.model.Movimiento
import com.yunta.app.domain.model.OrigenMovimiento
import com.yunta.app.domain.model.TipoMovimiento
import java.time.LocalDate

@Entity(
    tableName = "movimientos",
    foreignKeys = [
        // Las categorías se ocultan, no se borran: así ningún movimiento queda sin categoría.
        ForeignKey(
            entity = CategoriaEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoria_id"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [Index("categoria_id"), Index("fecha")],
)
data class MovimientoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tipo: TipoMovimiento,
    @ColumnInfo(name = "monto_centimos") val montoCentimos: Long,
    @ColumnInfo(name = "categoria_id") val categoriaId: Long,
    val fecha: LocalDate,
    @ColumnInfo(name = "medio_pago") val medioPago: MedioPago,
    val nota: String,
    val origen: OrigenMovimiento,
    val latitud: Double? = null,
    val longitud: Double? = null,
)

data class MovimientoConCategoria(
    @Embedded val movimiento: MovimientoEntity,
    @Relation(parentColumn = "categoria_id", entityColumn = "id")
    val categoria: CategoriaEntity,
)

fun MovimientoConCategoria.aDominio() = Movimiento(
    id = movimiento.id,
    tipo = movimiento.tipo,
    montoCentimos = movimiento.montoCentimos,
    categoria = categoria.aDominio(),
    fecha = movimiento.fecha,
    medioPago = movimiento.medioPago,
    nota = movimiento.nota,
    origen = movimiento.origen,
    latitud = movimiento.latitud,
    longitud = movimiento.longitud,
)

fun Movimiento.aEntidad() = MovimientoEntity(
    id = id,
    tipo = tipo,
    montoCentimos = montoCentimos,
    categoriaId = categoria.id,
    fecha = fecha,
    medioPago = medioPago,
    nota = nota.trim(),
    origen = origen,
    latitud = latitud,
    longitud = longitud,
)
