package com.yunta.app.domain

const val LARGO_MAXIMO_NOMBRE_PERFIL = 30

enum class ErrorNombrePerfil { VACIO, MUY_LARGO }

fun validarNombrePerfil(nombre: String): ErrorNombrePerfil? = when {
    nombre.trim().isEmpty() -> ErrorNombrePerfil.VACIO
    nombre.trim().length > LARGO_MAXIMO_NOMBRE_PERFIL -> ErrorNombrePerfil.MUY_LARGO
    else -> null
}
