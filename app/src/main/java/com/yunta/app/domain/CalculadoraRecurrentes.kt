package com.yunta.app.domain

import java.time.LocalDate
import java.time.YearMonth

/** El día 31 en un mes de 30 días (o febrero) cae en el último día del mes. */
fun fechaEnMes(mes: YearMonth, diaDelMes: Int): LocalDate =
    mes.atDay(minOf(diaDelMes, mes.lengthOfMonth()))

/** Fechas que ya debieron registrarse, desde el mes siguiente al último aplicado hasta hoy. */
fun fechasPendientes(diaDelMes: Int, ultimoMesAplicado: YearMonth?, hoy: LocalDate): List<LocalDate> {
    val mesActual = YearMonth.from(hoy)
    var mes = ultimoMesAplicado?.plusMonths(1) ?: mesActual
    val fechas = mutableListOf<LocalDate>()
    while (mes <= mesActual) {
        val fecha = fechaEnMes(mes, diaDelMes)
        if (fecha <= hoy) fechas += fecha
        mes = mes.plusMonths(1)
    }
    return fechas
}

/** Si el día ya pasó este mes, el gasto empieza el mes siguiente; si no, se registra cuando llegue. */
fun ultimoMesAlCrear(diaDelMes: Int, hoy: LocalDate): YearMonth {
    val mesActual = YearMonth.from(hoy)
    return if (fechaEnMes(mesActual, diaDelMes) < hoy) mesActual else mesActual.minusMonths(1)
}