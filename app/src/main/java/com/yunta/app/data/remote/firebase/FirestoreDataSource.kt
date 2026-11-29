package com.yunta.app.data.remote.firebase

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import com.yunta.app.domain.model.UltimoRespaldo
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await

/**
 * Acceso a `usuarios/{uid}` en Firestore. Las lecturas piden siempre al servidor (Source.SERVER)
 * para que sin conexión fallen en lugar de contestar con datos viejos; el tiempo límite
 * lo pone quien llama.
 */
class FirestoreDataSource(private val firestore: FirebaseFirestore?) {

    private fun baseDeDatos(): FirebaseFirestore =
        firestore ?: throw ErrorRespaldo(TipoErrorRespaldo.NO_CONFIGURADO)

    private fun usuario(uid: String) = baseDeDatos().collection(Colecciones.USUARIOS).document(uid)

    /** Se actualiza apenas termina un respaldo, incluso si lo hizo otro teléfono. */
    fun observarUltimoRespaldo(uid: String): Flow<UltimoRespaldo> {
        if (firestore == null) return flowOf(UltimoRespaldo.Consultando)
        return callbackFlow {
            val registro = usuario(uid).addSnapshotListener { instantanea, error ->
                when {
                    error != null -> trySend(UltimoRespaldo.Consultando)
                    instantanea == null -> Unit
                    instantanea.exists() -> trySend(instantanea.aUltimoRespaldo())
                    // Sin conexión y sin copia local no se sabe si hay respaldo: no se afirma que no existe.
                    !instantanea.metadata.isFromCache -> trySend(UltimoRespaldo.Ninguno)
                }
            }
            awaitClose { registro.remove() }
        }
    }

    private fun DocumentSnapshot.aUltimoRespaldo(): UltimoRespaldo {
        val marca = getTimestamp("ultimoRespaldo", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        return if (marca == null) UltimoRespaldo.Ninguno else UltimoRespaldo.Fecha(marca.toDate().toInstant())
    }

    /** Fecha del último respaldo leída del servidor; nula si la cuenta nunca respaldó. */
    suspend fun leerUltimoRespaldo(uid: String): UltimoRespaldo {
        val documento = usuario(uid).get(Source.SERVER).await()
        return if (documento.exists()) documento.aUltimoRespaldo() else UltimoRespaldo.Ninguno
    }

    suspend fun idsDe(uid: String, coleccion: String): Set<String> =
        usuario(uid).collection(coleccion).get(Source.SERVER).await().documents.map { it.id }.toSet()

    suspend fun leerColeccion(uid: String, coleccion: String): List<Map<String, Any?>> =
        usuario(uid).collection(coleccion).get(Source.SERVER).await().documents.map { it.data.orEmpty() }

    suspend fun leerAjustes(uid: String): Map<String, Any?>? {
        val documento = usuario(uid).collection(Colecciones.CONFIG).document(Colecciones.ID_DOC_AJUSTES)
            .get(Source.SERVER).await()
        return if (documento.exists()) documento.data else null
    }

    /** Confirma un lote; quien llama lo limita a [MAX_OPERACIONES_POR_LOTE] operaciones. */
    suspend fun confirmarLote(uid: String, operaciones: List<OperacionRespaldo>) {
        val lote = baseDeDatos().batch()
        val raiz = usuario(uid)
        operaciones.forEach { operacion ->
            val referencia = raiz.collection(operacion.coleccion).document(operacion.id)
            if (operacion.datos == null) lote.delete(referencia) else lote.set(referencia, operacion.datos)
        }
        lote.commit().await()
    }

    /** Último paso del respaldo: la fecha la pone el servidor. */
    suspend fun marcarRespaldo(uid: String, conteos: Map<String, Int>) {
        val datos = mapOf<String, Any>(
            "ultimoRespaldo" to FieldValue.serverTimestamp(),
            "version" to VERSION_RESPALDO,
        ) + conteos
        usuario(uid).set(datos).await()
    }
}
