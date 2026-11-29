package com.yunta.app.ui.amigos

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.yunta.app.R
import com.yunta.app.YuntaApplication
import com.yunta.app.data.remote.firebase.ErrorAmigos
import com.yunta.app.data.repository.AmigosRepository
import com.yunta.app.data.repository.AuthRepository
import com.yunta.app.domain.PuestoRanking
import com.yunta.app.domain.model.PerfilPublico
import com.yunta.app.domain.validarNombrePerfil
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AmigosUiState(
    val cargando: Boolean = true,
    /** Nulo mientras la persona no ha puesto su nombre. */
    val perfil: PerfilPublico? = null,
    val ranking: List<PuestoRanking> = emptyList(),
)

/** Estado de un formulario que se envía a la red: el campo vuelve a habilitarse al terminar. */
data class FormularioUiState(
    val ocupado: Boolean = false,
    @param:StringRes val error: Int? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
class AmigosViewModel(
    private val amigos: AmigosRepository,
    private val auth: AuthRepository,
) : ViewModel() {

    private val uid = auth.sesion.map { it?.uid }.distinctUntilChanged()

    private val miPerfil = uid.flatMapLatest { actual ->
        if (actual == null) flowOf(null) else amigos.miPerfil(actual).catch { emit(null) }
    }

    private val ranking = uid.flatMapLatest { actual ->
        if (actual == null) flowOf(emptyList()) else amigos.ranking(actual).catch { emit(emptyList()) }
    }

    val uiState: StateFlow<AmigosUiState> = combine(miPerfil, ranking) { perfil, puestos ->
        AmigosUiState(cargando = false, perfil = perfil, ranking = puestos)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AmigosUiState())

    private val _nombre = MutableStateFlow(FormularioUiState())
    val nombre: StateFlow<FormularioUiState> = _nombre.asStateFlow()

    private val _agregar = MutableStateFlow(FormularioUiState())
    val agregar: StateFlow<FormularioUiState> = _agregar.asStateFlow()

    private val _mensajes = Channel<Int>(Channel.BUFFERED)
    val mensajes = _mensajes.receiveAsFlow()

    fun limpiarErrorNombre() = _nombre.update { it.copy(error = null) }

    fun limpiarErrorAgregar() = _agregar.update { it.copy(error = null) }

    fun guardarNombre(texto: String, alTerminar: () -> Unit) {
        val invalido = validarNombrePerfil(texto)
        if (invalido != null) {
            _nombre.value = FormularioUiState(error = textoErrorNombre(invalido))
            return
        }
        enviar(_nombre, alTerminar) { uid -> amigos.guardarNombre(uid, texto) }
    }

    fun agregarAmigo(codigo: String, alTerminar: () -> Unit) {
        val terminar = {
            _mensajes.trySend(R.string.ranking_amigo_agregado)
            alTerminar()
        }
        enviar(_agregar, terminar) { uid -> amigos.agregarPorCodigo(uid, codigo) }
    }

    fun quitarAmigo(amigoUid: String) {
        viewModelScope.launch {
            val mensaje = try {
                amigos.eliminarAmigo(uidActual() ?: return@launch, amigoUid)
                R.string.ranking_amigo_quitado
            } catch (e: ErrorAmigos) {
                textoErrorAmigos(e.tipo)
            }
            _mensajes.send(mensaje)
        }
    }

    private suspend fun uidActual(): String? = auth.sesion.first()?.uid

    private fun enviar(
        formulario: MutableStateFlow<FormularioUiState>,
        alTerminar: () -> Unit,
        accion: suspend (uid: String) -> Unit,
    ) {
        if (formulario.value.ocupado) return
        formulario.value = FormularioUiState(ocupado = true)
        viewModelScope.launch {
            val uid = uidActual()
            if (uid == null) {
                formulario.value = FormularioUiState()
                return@launch
            }
            try {
                accion(uid)
                formulario.value = FormularioUiState()
                alTerminar()
            } catch (e: CancellationException) {
                throw e
            } catch (e: ErrorAmigos) {
                formulario.value = FormularioUiState(error = textoErrorAmigos(e.tipo))
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as YuntaApplication
                AmigosViewModel(app.container.amigosRepository, app.container.authRepository)
            }
        }
    }
}
