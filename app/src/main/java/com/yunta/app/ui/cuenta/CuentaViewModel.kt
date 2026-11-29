package com.yunta.app.ui.cuenta

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.yunta.app.R
import com.yunta.app.YuntaApplication
import com.yunta.app.data.remote.firebase.ErrorAuth
import com.yunta.app.data.remote.firebase.traducirErrorAuth
import com.yunta.app.data.repository.AuthRepository
import com.yunta.app.domain.ErrorFormulario
import com.yunta.app.domain.model.UsuarioSesion
import com.yunta.app.domain.validarCorreo
import com.yunta.app.domain.validarCredenciales
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface EstadoSesion {
    data object Cargando : EstadoSesion
    data object SinSesion : EstadoSesion
    data class ConSesion(val usuario: UsuarioSesion) : EstadoSesion
}

data class CuentaUiState(
    val cargando: Boolean = false,
    @param:StringRes val error: Int? = null,
    val correoEnviado: Boolean = false,
)

class CuentaViewModel(private val repositorio: AuthRepository) : ViewModel() {

    val firebaseConfigurado: Boolean = repositorio.configurado

    val sesion: StateFlow<EstadoSesion> = repositorio.sesion
        .map { if (it == null) EstadoSesion.SinSesion else EstadoSesion.ConSesion(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EstadoSesion.Cargando)

    private val _uiState = MutableStateFlow(CuentaUiState())
    val uiState: StateFlow<CuentaUiState> = _uiState.asStateFlow()

    /** Se llama al entrar a una pantalla de cuenta para no arrastrar el error de la anterior. */
    fun limpiarEstado() {
        if (!_uiState.value.cargando) _uiState.value = CuentaUiState()
    }

    fun iniciarSesion(correo: String, clave: String) {
        ejecutar(validarCredenciales(correo, clave)) { repositorio.iniciarSesion(correo, clave) }
    }

    fun registrar(correo: String, clave: String, confirmacion: String) {
        ejecutar(validarCredenciales(correo, clave, confirmacion)) { repositorio.registrar(correo, clave) }
    }

    fun recuperarClave(correo: String) {
        ejecutar(validarCorreo(correo)) {
            repositorio.recuperarClave(correo)
            _uiState.update { it.copy(correoEnviado = true) }
        }
    }

    fun cerrarSesion() = repositorio.cerrarSesion()

    /** Si el formulario es válido llama a Firebase; al iniciar sesión o registrarse la navegación la decide [sesion]. */
    private fun ejecutar(errorLocal: ErrorFormulario?, accion: suspend () -> Unit) {
        if (_uiState.value.cargando) return
        if (errorLocal != null) {
            _uiState.value = CuentaUiState(error = errorLocal.aTexto())
            return
        }
        _uiState.value = CuentaUiState(cargando = true)
        viewModelScope.launch {
            try {
                accion()
                _uiState.update { it.copy(cargando = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = CuentaUiState(error = traducirErrorAuth(e).aTexto())
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as YuntaApplication
                CuentaViewModel(app.container.authRepository)
            }
        }
    }
}

@StringRes
private fun ErrorFormulario.aTexto(): Int = when (this) {
    ErrorFormulario.CORREO_INVALIDO -> R.string.cuenta_error_correo_invalido
    ErrorFormulario.CLAVE_CORTA -> R.string.cuenta_error_clave_corta
    ErrorFormulario.CLAVES_DISTINTAS -> R.string.cuenta_error_claves_distintas
}

@StringRes
private fun ErrorAuth.aTexto(): Int = when (this) {
    ErrorAuth.CORREO_INVALIDO -> R.string.cuenta_error_correo_invalido
    ErrorAuth.CORREO_EN_USO -> R.string.cuenta_error_correo_en_uso
    ErrorAuth.CREDENCIALES_INCORRECTAS -> R.string.cuenta_error_credenciales
    ErrorAuth.CLAVE_DEBIL -> R.string.cuenta_error_clave_debil
    ErrorAuth.SIN_CONEXION -> R.string.cuenta_error_sin_conexion
    ErrorAuth.DEMASIADOS_INTENTOS -> R.string.cuenta_error_intentos
    ErrorAuth.NO_CONFIGURADO -> R.string.cuenta_firebase_falta
    ErrorAuth.OTRO -> R.string.cuenta_error_otro
}
