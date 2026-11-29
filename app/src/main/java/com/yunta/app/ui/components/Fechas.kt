package com.yunta.app.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.yunta.app.R
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val LOCALE_PE = Locale.forLanguageTag("es-PE")
private val FORMATO_DIA = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", LOCALE_PE)
private val FORMATO_DIA_ANIO = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM 'de' yyyy", LOCALE_PE)
private val FORMATO_MES = DateTimeFormatter.ofPattern("MMM", LOCALE_PE)
private val FORMATO_CORTO = DateTimeFormatter.ofPattern("d MMM", LOCALE_PE)

/** "Hoy", "Ayer" o "lunes, 24 de noviembre"; agrega el año si no es el actual. */
@Composable
fun textoDia(fecha: LocalDate, hoy: LocalDate = LocalDate.now()): String = when (fecha) {
    hoy -> stringResource(R.string.fecha_hoy)
    hoy.minusDays(1) -> stringResource(R.string.fecha_ayer)
    else -> fecha.format(if (fecha.year == hoy.year) FORMATO_DIA else FORMATO_DIA_ANIO)
        .replaceFirstChar { it.titlecase(LOCALE_PE) }
}

/** Minutos desde la medianoche a formato de 24 horas: 1260 -> "21:00". */
fun Int.aHoraTexto(): String = String.format(Locale.US, "%02d:%02d", this / 60, this % 60)

fun LocalDate.textoCorto(): String = format(FORMATO_CORTO)

/** Mes abreviado: "nov.". */
fun LocalDate.textoMes(): String = format(FORMATO_MES)

/** Los selectores de fecha de Material trabajan con milisegundos en UTC. */
fun LocalDate.aMilisUtc(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

fun Long.aFechaUtc(): LocalDate = LocalDate.ofEpochDay(Math.floorDiv(this, 86_400_000L))

enum class DiaRespaldo { HOY, AYER, OTRO }

/** Fecha de un respaldo lista para mostrar: [fecha] solo importa cuando [dia] es OTRO. */
data class FechaRespaldo(val dia: DiaRespaldo, val fecha: String, val hora: String)

private val MESES_ABREVIADOS = listOf(
    "ene.", "feb.", "mar.", "abr.", "may.", "jun.", "jul.", "ago.", "set.", "oct.", "nov.", "dic.",
)

/** "hoy 19:05", "ayer 10:12" u "12 nov. 2026, 10:12" según la distancia al momento actual. */
fun describirRespaldo(
    instante: Instant,
    ahora: Instant = Instant.now(),
    zona: ZoneId = ZoneId.systemDefault(),
): FechaRespaldo {
    val momento = instante.atZone(zona)
    val hoy = ahora.atZone(zona).toLocalDate()
    val dia = momento.toLocalDate()
    val tipo = when (dia) {
        hoy -> DiaRespaldo.HOY
        hoy.minusDays(1) -> DiaRespaldo.AYER
        else -> DiaRespaldo.OTRO
    }
    val fecha = "${dia.dayOfMonth} ${MESES_ABREVIADOS[dia.monthValue - 1]} ${dia.year}"
    return FechaRespaldo(tipo, fecha, (momento.hour * 60 + momento.minute).aHoraTexto())
}

/** Para usar tras "un respaldo": "de hoy a las 17:36", "de ayer a las 10:12" o "del 12 nov. 2026 a las 10:12". */
fun describirRespaldoEnFrase(fecha: FechaRespaldo): String = when (fecha.dia) {
    DiaRespaldo.HOY -> "de hoy a las ${fecha.hora}"
    DiaRespaldo.AYER -> "de ayer a las ${fecha.hora}"
    DiaRespaldo.OTRO -> "del ${fecha.fecha} a las ${fecha.hora}"
}
