package com.yunta.app.domain.asesor

import java.text.Normalizer

private val MARCAS_DE_ACENTO = Regex("""\p{M}+""")

// Primero los montos con coma de miles ("1,500.50"); si no, un número simple con hasta dos decimales.
private val MONTO = Regex("""(?<![\d.,])(\d{1,3}(?:,\d{3})+(?:\.\d{1,2})?|\d+(?:[.,]\d{1,2})?)(?![\d])""")

private val CON_MILES = Regex("""\d{1,3}(?:,\d{3})+(?:\.\d{1,2})?""")

/** Minúsculas y sin tildes, para comparar lo que escribe el usuario con los nombres de categoría. */
fun String.normalizar(): String =
    Normalizer.normalize(lowercase(), Normalizer.Form.NFD)
        .replace(MARCAS_DE_ACENTO, "")
        .trim()

/**
 * Primer monto del texto ya normalizado, en céntimos. Sirve para "30", "30.5", "30,50", "S/ 30",
 * "30 soles" y "30 lucas" (en el Perú una luca es un sol). Devuelve null si no hay un monto mayor que cero.
 */
fun extraerMonto(textoNormalizado: String): Long? {
    val encontrado = MONTO.find(textoNormalizado)?.value ?: return null
    val limpio = if (CON_MILES.matches(encontrado)) encontrado.replace(",", "") else encontrado.replace(',', '.')
    val partes = limpio.split('.')
    val soles = partes[0].toLongOrNull() ?: return null
    val centimos = partes.getOrNull(1)?.padEnd(2, '0')?.toLongOrNull() ?: 0
    val total = soles * 100 + centimos
    return total.takeIf { it > 0 }
}
