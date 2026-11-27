package com.yunta.app.domain

import java.time.LocalDate
import java.time.YearMonth

/** El periodo empieza el día de cobro; en meses más cortos, el último día del mes. */
fun periodoQueContiene(fecha: LocalDate, diaInicio: Int): Periodo {
    val mes = YearMonth.from(fecha)
    val inicioDelMes = inicioEn(mes, diaInicio)
    val desde = if (fecha >= inicioDelMes) inicioDelMes else inicioEn(mes.minusMonths(1), diaInicio)
    val siguiente = inicioEn(YearMonth.from(desde).plusMonths(1), diaInicio)
    return Periodo(desde, siguiente.minusDays(1))
}

private fun inicioEn(mes: YearMonth, diaInicio: Int): LocalDate =
    mes.atDay(minOf(diaInicio, mes.lengthOfMonth()))