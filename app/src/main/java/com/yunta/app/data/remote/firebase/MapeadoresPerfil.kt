package com.yunta.app.data.remote.firebase

import com.yunta.app.domain.model.PerfilPublico

/** Nombres de las colecciones de la parte social. */
object ColeccionesSociales {
    const val PERFILES = "perfiles"
    const val AMIGOS = "amigos"
}

/** Únicos campos que el documento `perfiles/{uid}` puede tener; las reglas rechazan cualquier otro. */
val CAMPOS_PERFIL = setOf("nombre", "codigo", "racha", "mejorRacha", "actualizadoEn")

/** [marca] es el valor de `actualizadoEn`: en producción, la marca de tiempo del servidor. */
fun PerfilPublico.aMapa(marca: Any): Map<String, Any> = mapOf(
    "nombre" to nombre,
    "codigo" to codigo,
    "racha" to racha,
    "mejorRacha" to mejorRacha,
    "actualizadoEn" to marca,
)

fun mapaRacha(racha: Int, mejorRacha: Int, marca: Any): Map<String, Any> = mapOf(
    "racha" to racha,
    "mejorRacha" to mejorRacha,
    "actualizadoEn" to marca,
)

fun Map<String, Any?>.aPerfil(uid: String): PerfilPublico? {
    val nombre = this["nombre"] as? String ?: return null
    val codigo = this["codigo"] as? String ?: return null
    return PerfilPublico(
        uid = uid,
        nombre = nombre,
        codigo = codigo,
        racha = (this["racha"] as? Number)?.toInt() ?: 0,
        mejorRacha = (this["mejorRacha"] as? Number)?.toInt() ?: 0,
    )
}
