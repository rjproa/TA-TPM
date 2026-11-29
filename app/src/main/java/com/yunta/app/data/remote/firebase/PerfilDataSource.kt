package com.yunta.app.data.remote.firebase

import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import com.yunta.app.domain.model.PerfilPublico
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await

/** Máximo de ids que admite una consulta `whereIn`. */
const val MAX_IDS_POR_CONSULTA = 30

/** Acceso a `perfiles/{uid}`; [firestore] es nulo si la app se compiló sin `google-services.json`. */
class PerfilDataSource(private val firestore: FirebaseFirestore?) {

    private fun baseDeDatos(): FirebaseFirestore = firestore ?: throw FirebaseNoConfiguradoException()

    private fun perfiles() = baseDeDatos().collection(ColeccionesSociales.PERFILES)

    /** Lee del servidor para que sin conexión falle en lugar de contestar con datos viejos. */
    suspend fun obtenerPerfil(uid: String): PerfilPublico? {
        val documento = perfiles().document(uid).get(Source.SERVER).await()
        return if (documento.exists()) documento.data.orEmpty().aPerfil(uid) else null
    }

    suspend fun crearOActualizarPerfil(perfil: PerfilPublico) {
        perfiles().document(perfil.uid).set(perfil.aMapa(FieldValue.serverTimestamp())).await()
    }

    suspend fun buscarPorCodigo(codigo: String): PerfilPublico? {
        val resultado = perfiles().whereEqualTo("codigo", codigo).limit(1).get(Source.SERVER).await()
        val documento = resultado.documents.firstOrNull() ?: return null
        return documento.data.orEmpty().aPerfil(documento.id)
    }

    suspend fun actualizarRacha(uid: String, racha: Int, mejorRacha: Int) {
        perfiles().document(uid).update(mapaRacha(racha, mejorRacha, FieldValue.serverTimestamp())).await()
    }

    /** Emite la lista completa cada vez que cambia el perfil de alguno de [uids]. */
    fun observarPerfiles(uids: List<String>): Flow<List<PerfilPublico>> {
        if (uids.isEmpty()) return flowOf(emptyList())
        val lotes = uids.distinct().chunked(MAX_IDS_POR_CONSULTA).map { observarLote(it) }
        return combine(lotes) { porLote -> porLote.flatMap { it } }
    }

    private fun observarLote(uids: List<String>): Flow<List<PerfilPublico>> = callbackFlow {
        val consulta: Query = perfiles().whereIn(FieldPath.documentId(), uids)
        val registro = consulta.addSnapshotListener { instantanea, error ->
            when {
                error != null -> close(error)
                instantanea != null -> trySend(
                    instantanea.documents.mapNotNull { it.data.orEmpty().aPerfil(it.id) },
                )
            }
        }
        awaitClose { registro.remove() }
    }
}
