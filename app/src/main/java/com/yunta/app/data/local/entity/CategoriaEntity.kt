package com.yunta.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.yunta.app.domain.model.Categoria
import com.yunta.app.domain.model.GrupoPresupuesto
import com.yunta.app.domain.model.TipoMovimiento

@Entity(
    tableName = "categorias",
    indices = [Index(value = ["nombre", "tipo"], unique = true)],
)
data class CategoriaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(collate = ColumnInfo.NOCASE) val nombre: String,
    val tipo: TipoMovimiento,
    val grupo: GrupoPresupuesto?,
    val visible: Boolean = true,
)

fun CategoriaEntity.aDominio() = Categoria(id, nombre, tipo, grupo, visible)

fun Categoria.aEntidad() = CategoriaEntity(id, nombre.trim(), tipo, grupo, visible)
