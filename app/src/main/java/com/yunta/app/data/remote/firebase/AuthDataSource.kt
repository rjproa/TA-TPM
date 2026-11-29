package com.yunta.app.data.remote.firebase

import com.google.firebase.auth.FirebaseAuth
import com.yunta.app.domain.model.UsuarioSesion
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await

/** Envuelve FirebaseAuth; [auth] es nulo si la app se compiló sin `google-services.json`. */
class AuthDataSource(private val auth: FirebaseAuth?) {

    val configurado: Boolean get() = auth != null

    init {
        auth?.setLanguageCode("es")
    }

    /** Emite el usuario al abrir y cada vez que inicia o cierra sesión; Firebase la guarda en el teléfono. */
    val sesion: Flow<UsuarioSesion?> = if (auth == null) {
        flowOf(null)
    } else {
        callbackFlow {
            val escucha = FirebaseAuth.AuthStateListener { actual ->
                trySend(actual.currentUser?.let { UsuarioSesion(it.uid, it.email.orEmpty()) })
            }
            auth.addAuthStateListener(escucha)
            awaitClose { auth.removeAuthStateListener(escucha) }
        }
    }

    suspend fun iniciarSesion(correo: String, clave: String) {
        requerido().signInWithEmailAndPassword(correo, clave).await()
    }

    suspend fun registrar(correo: String, clave: String) {
        requerido().createUserWithEmailAndPassword(correo, clave).await()
    }

    suspend fun enviarCorreoDeRecuperacion(correo: String) {
        requerido().sendPasswordResetEmail(correo).await()
    }

    fun cerrarSesion() {
        auth?.signOut()
    }

    private fun requerido(): FirebaseAuth = auth ?: throw FirebaseNoConfiguradoException()
}
