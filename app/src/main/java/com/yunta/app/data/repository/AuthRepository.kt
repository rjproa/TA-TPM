package com.yunta.app.data.repository

import com.yunta.app.data.remote.firebase.AuthDataSource
import com.yunta.app.domain.model.UsuarioSesion
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    /** Falso si la app se compiló sin `google-services.json`. */
    val configurado: Boolean

    /** Nulo cuando no hay sesión. */
    val sesion: Flow<UsuarioSesion?>

    suspend fun iniciarSesion(correo: String, clave: String)
    suspend fun registrar(correo: String, clave: String)
    suspend fun recuperarClave(correo: String)
    fun cerrarSesion()
}

class AuthRepositoryFirebase(private val origen: AuthDataSource) : AuthRepository {

    override val configurado: Boolean get() = origen.configurado

    override val sesion: Flow<UsuarioSesion?> = origen.sesion

    override suspend fun iniciarSesion(correo: String, clave: String) =
        origen.iniciarSesion(correo.trim(), clave)

    override suspend fun registrar(correo: String, clave: String) =
        origen.registrar(correo.trim(), clave)

    override suspend fun recuperarClave(correo: String) =
        origen.enviarCorreoDeRecuperacion(correo.trim())

    override fun cerrarSesion() = origen.cerrarSesion()
}
