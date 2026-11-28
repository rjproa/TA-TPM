package com.yunta.app.domain.asesor

import com.yunta.app.domain.aSoles
import com.yunta.app.domain.model.GrupoPresupuesto

private val PALABRAS_GUSTO = listOf(
    "gusto", "ropa", "polo", "zapatilla", "zapato", "pantalon", "camisa", "casaca", "ocio", "salida", "salir",
    "cine", "netflix", "spotify", "juerga", "fiesta", "antojo", "comprarme", "capricho", "trago", "cerveza",
)
private val PALABRAS_NECESIDAD = listOf(
    "necesidad", "comida", "menu", "almuerzo", "transporte", "pasaje", "alquiler", "luz", "agua", "servicio",
    "salud", "medicina", "educacion", "curso",
)
private val PALABRAS_AHORRO = listOf("ahorro", "ahorrar")

private const val SIN_PRESUPUESTO =
    "Ahora no pude consultar a Yunta y todavía no configuraste tu presupuesto, así que no tengo números " +
        "tuyos. Configúralo en Ajustes y vemos cómo vas."

/**
 * Respuesta con los números de la app para cuando la IA no está disponible.
 * Si la pregunta menciona un monto y un tipo de gasto, compara con lo que queda en ese grupo.
 */
fun respuestaSinIA(pregunta: String, contexto: ContextoFinanciero?): String {
    if (contexto == null) return SIN_PRESUPUESTO

    val texto = pregunta.normalizar()
    val grupo = deducirGrupo(texto)
    val monto = extraerMonto(texto)
    val intro = "Ahora no pude consultar a Yunta, pero con tus números:"

    val detalle = when {
        grupo == null -> "en este periodo te quedan ${contexto.presupuesto.disponibleCentimos.aSoles()} en total."
        monto == null -> {
            val estado = contexto.grupo(grupo)
            "en ${grupo.nombreEnPrompt()} te quedan ${estado.disponibleCentimos.aSoles()} " +
                "de ${estado.asignadoCentimos.aSoles()}."
        }
        else -> comparar(contexto, grupo, monto)
    }
    return "$intro $detalle ${frasePorDias(contexto.diasRestantes)}"
}

private fun comparar(contexto: ContextoFinanciero, grupo: GrupoPresupuesto, monto: Long): String {
    val disponible = contexto.grupo(grupo).disponibleCentimos
    val nombre = grupo.nombreEnPrompt()
    val situacion = if (disponible > 0) "te quedan ${disponible.aSoles()} en $nombre" else "en $nombre ya no te queda nada"
    val resultado = if (disponible >= monto) {
        "con ${monto.aSoles()} te quedarías en ${(disponible - monto).aSoles()}"
    } else {
        "con ${monto.aSoles()} te pasarías por ${(monto - disponible).aSoles()}"
    }
    return "$situacion; $resultado."
}

private fun frasePorDias(dias: Int): String =
    if (dias == 1) "Falta 1 día para tu cobro." else "Faltan $dias días para tu cobro."

private fun deducirGrupo(texto: String): GrupoPresupuesto? = when {
    PALABRAS_GUSTO.any { texto.contains(it) } -> GrupoPresupuesto.GUSTO
    PALABRAS_NECESIDAD.any { texto.contains(it) } -> GrupoPresupuesto.NECESIDAD
    PALABRAS_AHORRO.any { texto.contains(it) } -> GrupoPresupuesto.AHORRO
    else -> null
}
