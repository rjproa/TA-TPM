package com.yunta.app.domain

import kotlin.random.Random

const val LARGO_CODIGO_AMIGO = 6

/** Sin O/0 ni I/1 para que el código no se confunda al dictarlo o leerlo. */
const val ALFABETO_CODIGO_AMIGO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

fun generarCodigoAmigo(azar: Random = Random.Default): String =
    String(CharArray(LARGO_CODIGO_AMIGO) { ALFABETO_CODIGO_AMIGO[azar.nextInt(ALFABETO_CODIGO_AMIGO.length)] })

/** Pasa a mayúsculas y quita espacios y guiones, como cuando se pega «k7m-2qx». */
fun normalizarCodigo(texto: String): String =
    texto.filterNot { it.isWhitespace() || it == '-' }.uppercase()

fun esCodigoValido(codigo: String): Boolean =
    codigo.length == LARGO_CODIGO_AMIGO && codigo.all { it in ALFABETO_CODIGO_AMIGO }
