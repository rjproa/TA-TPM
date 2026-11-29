package com.yunta.app.data.remote.firebase

/** Firestore admite 500 operaciones por lote; se deja margen. */
const val MAX_OPERACIONES_POR_LOTE = 450

/** Escribe `usuarios/{uid}/{coleccion}/{id}`; con [datos] nulos, borra el documento. */
data class OperacionRespaldo(val coleccion: String, val id: String, val datos: Map<String, Any?>?)

fun <T> particionarEnLotes(operaciones: List<T>, maximo: Int = MAX_OPERACIONES_POR_LOTE): List<List<T>> =
    operaciones.chunked(maximo)

/** Ids que siguen en Firestore pero ya no existen en el teléfono. */
fun idsABorrar(remotos: Set<String>, locales: Set<String>): Set<String> = remotos - locales
