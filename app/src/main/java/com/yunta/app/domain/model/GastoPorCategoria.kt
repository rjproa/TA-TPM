package com.yunta.app.domain.model

data class GastoPorCategoria(
    val categoriaId: Long,
    val nombre: String,
    val grupo: GrupoPresupuesto?,
    val totalCentimos: Long,
    /** Entero entre 0 y 100; lo asigna `calcularPorcentajes`. */
    val porcentaje: Int = 0,
)
