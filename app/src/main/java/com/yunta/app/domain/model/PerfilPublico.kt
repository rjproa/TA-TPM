package com.yunta.app.domain.model

/** Lo único de una cuenta que ven los amigos: nombre, código y rachas. Nunca montos. */
data class PerfilPublico(
    val uid: String,
    val nombre: String,
    val codigo: String,
    val racha: Int,
    val mejorRacha: Int,
)
