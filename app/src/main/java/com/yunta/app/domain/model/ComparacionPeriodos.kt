package com.yunta.app.domain.model

data class ComparacionPeriodos(
    val actualCentimos: Long,
    val anteriorCentimos: Long,
) {
    /** Positiva si se gastó más que en el periodo anterior. */
    val diferenciaCentimos: Long get() = actualCentimos - anteriorCentimos

    /** Redondeado al entero más cercano; nulo si el periodo anterior no tuvo gastos. */
    val porcentaje: Int?
        get() = if (anteriorCentimos == 0L) null
        else Math.round(diferenciaCentimos * 100.0 / anteriorCentimos).toInt()
}
