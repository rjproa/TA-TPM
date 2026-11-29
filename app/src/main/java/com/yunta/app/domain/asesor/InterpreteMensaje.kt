package com.yunta.app.domain.asesor

import com.yunta.app.domain.asesor.model.Intencion
import com.yunta.app.domain.model.Categoria
import com.yunta.app.domain.model.TipoMovimiento
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

private const val VERBOS_DE_GASTO = "gaste|gastamos|pague|pagamos|compre|compramos|solte|invite|desembolse"

private val VERBO_DE_GASTO = Regex("""\b($VERBOS_DE_GASTO)\b""")
private val VERBO_NEGADO = Regex("""\bno\s+(me\s+)?($VERBOS_DE_GASTO)\b""")
private val FECHA_AL_INICIO = Regex("""^(hoy|ayer|anteayer|antier)\b""")
private val MONTO_CON_DESTINO = Regex("""\d\s*(soles|sol|lucas|luca)?\s+(en|de|por)\b""")
private val ANTEAYER = Regex("""\b(anteayer|antier)\b""")
private val AYER = Regex("""\bayer\b""")

private const val MAXIMO_DIAS_ATRAS = 60L

private val NUMEROS_EN_PALABRAS = mapOf(
    "un" to 1, "uno" to 1, "una" to 1, "dos" to 2, "tres" to 3, "cuatro" to 4, "cinco" to 5,
    "seis" to 6, "siete" to 7, "ocho" to 8, "nueve" to 9, "diez" to 10,
)

private val DIAS_DE_LA_SEMANA = mapOf(
    "lunes" to DayOfWeek.MONDAY, "martes" to DayOfWeek.TUESDAY, "miercoles" to DayOfWeek.WEDNESDAY,
    "jueves" to DayOfWeek.THURSDAY, "viernes" to DayOfWeek.FRIDAY, "sabado" to DayOfWeek.SATURDAY,
    "domingo" to DayOfWeek.SUNDAY,
)

private val HACE_N_DIAS = Regex("""\bhace\s+(\d+|${NUMEROS_EN_PALABRAS.keys.joinToString("|")})\s+dias?\b""")
private val DIA_DE_LA_SEMANA =
    Regex("""\b(?:el\s+)?(${DIAS_DE_LA_SEMANA.keys.joinToString("|")})(?:\s+pasado)?\b""")
private val DIA_DEL_MES = Regex("""\bel\s+(?:dia\s+)?(\d{1,2})\b(?![.,]\d|\s*(?:soles|sol|lucas|luca)\b)""")

// Palabras con las que empieza una pregunta o un plan, no un gasto ya hecho.
private val INICIO_DE_PREGUNTA = Regex(
    """^(puedo|puedes|podria|podrias|cuanto|cuanta|cuantos|cuantas|deberia|debo|conviene|alcanza|""" +
        """como|que|cual|cuales|cuando|donde|quiero|voy|pienso|planeo)\b"""
)

/** Sinónimos simples, por nombre normalizado de la categoría a la que apuntan. */
private val SINONIMOS: Map<String, List<String>> = mapOf(
    "transporte" to listOf("taxi", "pasaje", "micro", "combi", "bus", "metro", "uber", "cabify", "gasolina", "combustible", "movilidad"),
    "comida" to listOf("menu", "almuerzo", "comida", "cena", "desayuno", "lonche", "restaurante", "chifa", "pollo", "pizza", "cafe", "mercado", "supermercado", "bodega"),
    "servicios" to listOf("luz", "agua", "internet", "cable", "telefono", "celular", "gas", "recibo"),
    "suscripciones" to listOf("netflix", "spotify", "disney", "hbo", "prime", "youtube", "suscripcion"),
    "ocio" to listOf("cine", "salida", "juerga", "fiesta", "chela", "cerveza", "trago", "concierto", "discoteca", "videojuego"),
    "ropa" to listOf("ropa", "polo", "zapatilla", "zapato", "pantalon", "camisa", "casaca", "vestido"),
    "salud" to listOf("doctor", "medicina", "pastilla", "farmacia", "botica", "dentista", "consulta"),
    "educacion" to listOf("curso", "libro", "pension", "matricula", "universidad", "taller", "copias"),
    "alquiler" to listOf("alquiler", "renta"),
)

/**
 * Reglas propias, sin IA, para reconocer cuando el usuario cuenta un gasto que ya hizo.
 * Hace falta un monto y un verbo en pasado ("gasté", "pagué", "compré"), o una fecha al inicio
 * seguida de "<monto> en/de ..." ("hoy 20 en pasajes"). Lo demás se trata como pregunta.
 */
object InterpreteMensaje {

    fun interpretar(mensaje: String, categorias: List<Categoria>, hoy: LocalDate): Intencion {
        val texto = mensaje.normalizar()
        if (esPregunta(texto)) return Intencion.Pregunta

        val (fecha, textoSinFecha, fechaAlInicio) = buscarFecha(texto, hoy)
        val monto = extraerMonto(textoSinFecha) ?: return Intencion.Pregunta
        val cuentaGasto = VERBO_DE_GASTO.containsMatchIn(texto) ||
            ((fechaAlInicio || FECHA_AL_INICIO.containsMatchIn(texto)) && MONTO_CON_DESTINO.containsMatchIn(textoSinFecha))
        if (!cuentaGasto) return Intencion.Pregunta

        return Intencion.RegistrarGasto(
            montoCentimos = monto,
            categoria = buscarCategoria(texto, categorias),
            fecha = fecha,
        )
    }

    private fun esPregunta(texto: String): Boolean =
        '?' in texto || '¿' in texto ||
            INICIO_DE_PREGUNTA.containsMatchIn(texto) ||
            VERBO_NEGADO.containsMatchIn(texto)

    private data class FechaEncontrada(val fecha: LocalDate, val textoSinFecha: String, val alInicio: Boolean)

    /**
     * La fecha que menciona el texto y el texto sin esa expresión, para que "hace 3 días" o "el 25"
     * no se tomen como monto. Nunca devuelve una fecha futura ni de hace más de 60 días.
     */
    private fun buscarFecha(texto: String, hoy: LocalDate): FechaEncontrada {
        val sinCambios = { fecha: LocalDate -> FechaEncontrada(fecha, texto, false) }
        if (ANTEAYER.containsMatchIn(texto)) return sinCambios(hoy.minusDays(2))
        if (AYER.containsMatchIn(texto)) return sinCambios(hoy.minusDays(1))

        val candidatas = listOf(
            HACE_N_DIAS.find(texto)?.let { it to hoy.minusDays(NUMEROS_EN_PALABRAS[it.groupValues[1]]?.toLong() ?: it.groupValues[1].toLongOrNull() ?: 0) },
            DIA_DE_LA_SEMANA.find(texto)?.let { it to diaDeLaSemanaAnterior(hoy, DIAS_DE_LA_SEMANA.getValue(it.groupValues[1])) },
            DIA_DEL_MES.find(texto)?.let { it to diaDelMes(hoy, it.groupValues[1].toInt()) },
        )
        val (coincidencia, fecha) = candidatas.firstNotNullOfOrNull { it } ?: return sinCambios(hoy)

        val valida = fecha != null && !fecha.isAfter(hoy) && ChronoUnit.DAYS.between(fecha, hoy) <= MAXIMO_DIAS_ATRAS
        val sinFecha = texto.removeRange(coincidencia.range).replace(Regex("""\s+"""), " ").trim()
        return FechaEncontrada(if (valida) fecha!! else hoy, sinFecha, coincidencia.range.first == 0)
    }

    /** Última vez que cayó ese día antes de hoy; si hoy es ese día, hace siete días. */
    private fun diaDeLaSemanaAnterior(hoy: LocalDate, dia: DayOfWeek): LocalDate {
        val atras = (hoy.dayOfWeek.value - dia.value + 7) % 7
        return hoy.minusDays(if (atras == 0) 7 else atras.toLong())
    }

    /** Ese día del mes actual si ya llegó; si no, del mes anterior. Null si el día no existe. */
    private fun diaDelMes(hoy: LocalDate, dia: Int): LocalDate? {
        val mes = if (dia <= hoy.dayOfMonth) YearMonth.from(hoy) else YearMonth.from(hoy).minusMonths(1)
        return if (dia in 1..mes.lengthOfMonth()) mes.atDay(dia) else null
    }

    /** Primero el nombre que el usuario le puso a la categoría; si no aparece, un sinónimo. */
    private fun buscarCategoria(texto: String, categorias: List<Categoria>): Categoria? {
        val disponibles = categorias.filter { it.visible && it.tipo == TipoMovimiento.GASTO }

        disponibles
            .sortedByDescending { it.nombre.length }
            .firstOrNull { palabra(it.nombre.normalizar()).containsMatchIn(texto) }
            ?.let { return it }

        val (nombreCanonico, _) = SINONIMOS
            .flatMap { (categoria, palabras) -> palabras.map { categoria to it } }
            .mapNotNull { par -> palabra(par.second, plural = true).find(texto)?.let { par to it.range.first } }
            .minByOrNull { it.second }
            ?.first ?: return null
        return disponibles.firstOrNull { it.nombre.normalizar() == nombreCanonico }
    }

    private fun palabra(valor: String, plural: Boolean = false): Regex {
        val sufijo = if (plural) "(s|es)?" else ""
        return Regex("""\b${Regex.escape(valor)}$sufijo\b""")
    }
}
