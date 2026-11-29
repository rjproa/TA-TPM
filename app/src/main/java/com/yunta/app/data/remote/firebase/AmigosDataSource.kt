package com.yunta.app.data.remote.firebase

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await

/** Acceso a `usuarios/{uid}/amigos/{amigoUid}`: a quién sigue cada cuenta. */
class AmigosDataSource(private val firestore: FirebaseFirestore?) {

    private fun amigos(uid: String) = (firestore ?: throw FirebaseNoConfiguradoException())
        .collection(Colecciones.USUARIOS).document(uid).collection(ColeccionesSociales.AMIGOS)

    fun observarAmigos(uid: String): Flow<List<String>> {
        if (firestore == null) return flowOf(emptyList())
        return callbackFlow {
            val registro = amigos(uid).addSnapshotListener { instantanea, error ->
                when {
                    error != null -> close(error)
                    instantanea != null -> trySend(instantanea.documents.map { it.id })
                }
            }
            awaitClose { registro.remove() }
        }
    }

    suspend fun existe(uid: String, amigoUid: String): Boolean =
        amigos(uid).document(amigoUid).get(Source.SERVER).await().exists()

    suspend fun agregar(uid: String, amigoUid: String) {
        amigos(uid).document(amigoUid).set(mapOf("agregadoEn" to FieldValue.serverTimestamp())).await()
    }

    suspend fun eliminar(uid: String, amigoUid: String) {
        amigos(uid).document(amigoUid).delete().await()
    }
}
