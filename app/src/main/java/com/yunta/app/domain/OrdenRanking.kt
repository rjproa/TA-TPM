package com.yunta.app.domain

import com.yunta.app.domain.model.PerfilPublico

data class PuestoRanking(val posicion: Int, val perfil: PerfilPublico, val soyYo: Boolean)

/**
 * Racha actual, luego mejor racha y luego nombre. Quien empata en ambas rachas comparte posición
 * y el siguiente puesto salta: 1, 1, 3.
 */
fun ordenarRanking(perfiles: List<PerfilPublico>, miUid: String): List<PuestoRanking> {
    val ordenados = perfiles.sortedWith(
        compareByDescending<PerfilPublico> { it.racha }
            .thenByDescending { it.mejorRacha }
            .thenBy(String.CASE_INSENSITIVE_ORDER) { it.nombre },
    )
    var posicion = 0
    return ordenados.mapIndexed { indice, perfil ->
        val anterior = ordenados.getOrNull(indice - 1)
        if (anterior == null || anterior.racha != perfil.racha || anterior.mejorRacha != perfil.mejorRacha) {
            posicion = indice + 1
        }
        PuestoRanking(posicion, perfil, perfil.uid == miUid)
    }
}
