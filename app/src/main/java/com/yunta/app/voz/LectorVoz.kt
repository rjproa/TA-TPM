package com.yunta.app.voz

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

private val IDIOMAS_DE_LECTURA = listOf(
    Locale.forLanguageTag("es-PE"),
    Locale.forLanguageTag("es-US"),
    Locale.forLanguageTag("es-ES"),
    Locale.forLanguageTag("es"),
)

private val MARCAS_MARKDOWN = Regex("""(\*\*|__|\*|#+|`+)""")
private val VINETA_INICIAL = Regex("""(?m)^\s*[-•]\s+""")
private val ENLACE_MARKDOWN = Regex("""\[([^\]]+)]\([^)]*\)""")
private val MONTO_EN_SOLES = Regex("""(-?)S/\s?(-?)(\d{1,3}(?:,\d{3})+|\d+)(?:\.(\d{1,2}))?""")
private val ESPACIOS = Regex("""\s+""")

private fun esEmoji(codigo: Int) =
    codigo in 0x1F000..0x1FAFF || codigo in 0x2600..0x27BF || codigo == 0xFE0F || codigo == 0x200D

private fun montoHablado(coincidencia: MatchResult): String {
    val (signoAntes, signoDespues, enteros, decimales) = coincidencia.destructured
    val soles = enteros.replace(",", "").toLong()
    val centimos = decimales.padEnd(2, '0').toInt()
    val partes = buildList {
        if (soles > 0) add(if (soles == 1L) "un sol" else "$soles soles")
        if (centimos > 0) add(if (centimos == 1) "un céntimo" else "$centimos céntimos")
    }
    val texto = if (partes.isEmpty()) "0 soles" else partes.joinToString(" con ")
    val negativo = (signoAntes + signoDespues).isNotEmpty() && partes.isNotEmpty()
    return if (negativo) "menos $texto" else texto
}

/** Quita el formato y los emojis que el sintetizador leería como símbolos. */
fun limpiarTextoParaVoz(texto: String): String {
    val sinEmojis = buildString {
        texto.codePoints().forEach { if (!esEmoji(it)) appendCodePoint(it) }
    }
    return sinEmojis
        .replace(ENLACE_MARKDOWN, "$1")
        .replace(VINETA_INICIAL, "")
        .replace(MARCAS_MARKDOWN, "")
        .replace(MONTO_EN_SOLES, ::montoHablado)
        .replace(ESPACIOS, " ")
        .trim()
}

/** Envoltorio de [TextToSpeech]; si no hay motor o voz en español, no hace nada. */
class LectorVoz(contexto: Context) {

    private var listo = false
    private val motor: TextToSpeech = TextToSpeech(contexto.applicationContext) { estado ->
        if (estado == TextToSpeech.SUCCESS) listo = elegirIdioma()
    }

    private fun elegirIdioma(): Boolean = IDIOMAS_DE_LECTURA.any { idioma ->
        val resultado = motor.setLanguage(idioma)
        resultado != TextToSpeech.LANG_MISSING_DATA && resultado != TextToSpeech.LANG_NOT_SUPPORTED
    }

    fun hablar(texto: String) {
        if (!listo) return
        val limpio = limpiarTextoParaVoz(texto)
        if (limpio.isEmpty()) return
        motor.speak(limpio, TextToSpeech.QUEUE_FLUSH, null, ID_LECTURA)
    }

    fun detener() {
        if (listo) motor.stop()
    }

    fun liberar() {
        listo = false
        motor.stop()
        motor.shutdown()
    }

    private companion object {
        const val ID_LECTURA = "yunta-lectura"
    }
}
