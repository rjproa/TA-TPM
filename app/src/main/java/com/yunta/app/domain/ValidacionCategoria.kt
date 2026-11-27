package com.yunta.app.domain

import com.yunta.app.domain.model.Categoria
import com.yunta.app.domain.model.GrupoPresupuesto
import com.yunta.app.domain.model.TipoMovimiento

const val LARGO_MAXIMO_NOMBRE_CATEGORIA = 24

enum class ErrorNombreCategoria { VACIO, MUY_LARGO, REPETIDO }

data class ErroresCategoria(
    val nombre: ErrorNombreCategoria? = null,
    val faltaGrupo: Boolean = false,
) {
    val hayErrores: Boolean get() = nombre != null || faltaGrupo
}

/**
 * El nombre no puede repetirse dentro del mismo tipo, sin distinguir mayúsculas.
 * [idActual] excluye a la propia categoría cuando se está editando.
 */
fun validarCategoria(
    nombre: String,
    tipo: TipoMovimiento,
    grupo: GrupoPresupuesto?,
    existentes: List<Categoria>,
    idActual: Long? = null,
): ErroresCategoria {
    val limpio = nombre.trim()
    val errorNombre = when {
        limpio.isEmpty() -> ErrorNombreCategoria.VACIO
        limpio.length > LARGO_MAXIMO_NOMBRE_CATEGORIA -> ErrorNombreCategoria.MUY_LARGO
        existentes.any { it.tipo == tipo && it.id != idActual && it.nombre.equals(limpio, ignoreCase = true) } ->
            ErrorNombreCategoria.REPETIDO
        else -> null
    }
    return ErroresCategoria(
        nombre = errorNombre,
        faltaGrupo = tipo == TipoMovimiento.GASTO && grupo == null,
    )
}
