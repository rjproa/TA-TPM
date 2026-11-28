package com.yunta.app.domain.asesor

import com.yunta.app.domain.asesor.model.Intencion
import com.yunta.app.domain.model.Categoria
import com.yunta.app.domain.model.TipoMovimiento
import java.time.LocalDate

private const val VERBOS_DE_GASTO = "gaste|gastamos|pague|pagamos|compre|compramos|solte|invite|desembolse"

private val VERBO_DE_GASTO = Regex("""\b($VERBOS_DE_GASTO)\b""")
private val VERBO_NEGADO = Regex("""\bno\s+(me\s+)?($VERBOS_DE_GASTO)\b""")
private val FECHA_AL_INICIO = Regex("""^(hoy|ayer|anteayer|antier)\b""")
private val MONTO_CON_DESTINO = Regex("""\d\s*(soles|sol|lucas|luca)?\s+(en|de|por)\b""")
private val ANTEAYER = Regex("""\b(anteayer|antier)\b""")
private val AYER = Regex("""\bayer\b""")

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

        val monto = extraerMonto(texto) ?: return Intencion.Pregunta
        val cuentaGasto = VERBO_DE_GASTO.containsMatchIn(texto) ||
            (FECHA_AL_INICIO.containsMatchIn(texto) && MONTO_CON_DESTINO.containsMatchIn(texto))
        if (!cuentaGasto) return Intencion.Pregunta

        return Intencion.RegistrarGasto(
            montoCentimos = monto,
            categoria = buscarCategoria(texto, categorias),
            fecha = buscarFecha(texto, hoy),
        )
    }

    private fun esPregunta(texto: String): Boolean =
        '?' in texto || '¿' in texto ||
            INICIO_DE_PREGUNTA.containsMatchIn(texto) ||
            VERBO_NEGADO.containsMatchIn(texto)

    private fun buscarFecha(texto: String, hoy: LocalDate): LocalDate = when {
        ANTEAYER.containsMatchIn(texto) -> hoy.minusDays(2)
        AYER.containsMatchIn(texto) -> hoy.minusDays(1)
        else -> hoy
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
