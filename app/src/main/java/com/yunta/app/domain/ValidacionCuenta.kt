package com.yunta.app.domain

const val LARGO_MINIMO_CLAVE = 6

private val FORMATO_CORREO = Regex("""^[A-Za-z0-9._%+\-]+@[A-Za-z0-9\-]+(\.[A-Za-z0-9\-]+)+$""")

enum class ErrorFormulario { CORREO_INVALIDO, CLAVE_CORTA, CLAVES_DISTINTAS }

fun correoValido(correo: String): Boolean = FORMATO_CORREO.matches(correo.trim())

fun validarCorreo(correo: String): ErrorFormulario? =
    if (correoValido(correo)) null else ErrorFormulario.CORREO_INVALIDO

/** Revisa los datos antes de llamar a Firebase; [confirmacion] solo se pasa al registrarse. */
fun validarCredenciales(correo: String, clave: String, confirmacion: String? = null): ErrorFormulario? = when {
    !correoValido(correo) -> ErrorFormulario.CORREO_INVALIDO
    clave.length < LARGO_MINIMO_CLAVE -> ErrorFormulario.CLAVE_CORTA
    confirmacion != null && confirmacion != clave -> ErrorFormulario.CLAVES_DISTINTAS
    else -> null
}
