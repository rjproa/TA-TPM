package com.yunta.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.yunta.app.domain.model.GastoRecurrente
import com.yunta.app.domain.model.MedioPago
import java.time.YearMonth

@Entity(
    tableName = "gastos_recurrentes",
    foreignKeys = [
        ForeignKey(
            entity = CategoriaEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoria_id"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [Index("categoria_id")],
)
data class GastoRecurrenteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "monto_centimos") val montoCentimos: Long,
    @ColumnInfo(name = "categoria_id") val categoriaId: Long,
    @ColumnInfo(name = "medio_pago") val medioPago: MedioPago,
    @ColumnInfo(name = "dia_del_mes") val diaDelMes: Int,
    val nota: String,
    val activo: Boolean,
    /** Formato AAAA-MM; nulo si aún no se aplicó ningún mes. */
    @ColumnInfo(name = "ultimo_mes_aplicado") val ultimoMesAplicado: String?,
)

data class GastoRecurrenteConCategoria(
    @Embedded val gasto: GastoRecurrenteEntity,
    @Relation(parentColumn = "categoria_id", entityColumn = "id")
    val categoria: CategoriaEntity,
)

fun GastoRecurrenteConCategoria.aDominio() = GastoRecurrente(
    id = gasto.id,
    montoCentimos = gasto.montoCentimos,
    categoria = categoria.aDominio(),
    medioPago = gasto.medioPago,
    diaDelMes = gasto.diaDelMes,
    nota = gasto.nota,
    activo = gasto.activo,
    ultimoMesAplicado = gasto.ultimoMesAplicado?.let(YearMonth::parse),
)

fun GastoRecurrente.aEntidad() = GastoRecurrenteEntity(
    id = id,
    montoCentimos = montoCentimos,
    categoriaId = categoria.id,
    medioPago = medioPago,
    diaDelMes = diaDelMes,
    nota = nota.trim(),
    activo = activo,
    ultimoMesAplicado = ultimoMesAplicado?.toString(),
)