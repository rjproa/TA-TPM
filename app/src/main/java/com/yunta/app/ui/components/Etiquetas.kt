package com.yunta.app.ui.components

import com.yunta.app.R
import com.yunta.app.domain.model.GrupoPresupuesto

fun GrupoPresupuesto.etiqueta(): Int = when (this) {
    GrupoPresupuesto.NECESIDAD -> R.string.grupo_necesidad
    GrupoPresupuesto.GUSTO -> R.string.grupo_gusto
    GrupoPresupuesto.AHORRO -> R.string.grupo_ahorro
}

/** Nombre del grupo como porción del presupuesto: "Necesidades", "Gustos", "Ahorro". */
fun GrupoPresupuesto.etiquetaPresupuesto(): Int = when (this) {
    GrupoPresupuesto.NECESIDAD -> R.string.presupuesto_necesidades
    GrupoPresupuesto.GUSTO -> R.string.presupuesto_gustos
    GrupoPresupuesto.AHORRO -> R.string.grupo_ahorro
}