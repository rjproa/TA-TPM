package com.yunta.app.ui.ajustes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.yunta.app.R
import com.yunta.app.YuntaApplication
import com.yunta.app.data.remote.firebase.ErrorRespaldo
import com.yunta.app.data.remote.firebase.TipoErrorRespaldo
import com.yunta.app.data.repository.AjustesRepository
import com.yunta.app.data.repository.AuthRepository
import com.yunta.app.data.repository.RespaldoRepository
import com.yunta.app.domain.HORA_RECORDATORIO_DEFECTO
import com.yunta.app.domain.model.UltimoRespaldo
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RecordatorioUiState(
    val activo: Boolean = true,
    /** Minutos desde la medianoche. */
    val hora: Int = HORA_RECORDATORIO_DEFECTO,
)

class AjustesViewModel(
    private val repositorio: AjustesRepository,
    private val auth: AuthRepository,
    private val respaldo: RespaldoRepository,
) : ViewModel() {

    val recordatorio: StateFlow<RecordatorioUiState> = repositorio.ajustes
        .filterNotNull()
        .map { RecordatorioUiState(it.recordatorioActivo, it.horaRecordatorio) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecordatorioUiState())

    val correo: StateFlow<String> = auth.sesion
        .map { it?.correo.orEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

    /** Fecha del último respaldo, leída en vivo de Firestore. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val ultimoRespaldo: StateFlow<UltimoRespaldo> = auth.sesion
        .flatMapLatest { sesion ->
            if (sesion == null) flowOf(UltimoRespaldo.Consultando) else respaldo.observarUltimoRespaldo(sesion.uid)
        }
        .catch { emit(UltimoRespaldo.Consultando) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UltimoRespaldo.Consultando)

    private val _ocupado = MutableStateFlow(false)

    /** Verdadero mientras se respalda o se restaura. */
    val ocupado: StateFlow<Boolean> = _ocupado.asStateFlow()

    private val _mensajes = Channel<Int>(Channel.BUFFERED)

    /** Resultado de cada operación, como texto para el Snackbar. */
    val mensajes = _mensajes.receiveAsFlow()

    fun cambiarActivo(activo: Boolean) = guardar(activo, null)

    fun cambiarHora(minutosDelDia: Int) = guardar(null, minutosDelDia)

    private fun guardar(activo: Boolean?, hora: Int?) {
        viewModelScope.launch {
            val actuales = repositorio.ajustes.first() ?: return@launch
            repositorio.guardarRecordatorio(
                activo ?: actuales.recordatorioActivo,
                hora ?: actuales.horaRecordatorio,
            )
        }
    }

    fun respaldarAhora() = operar(R.string.respaldo_guardado) { respaldo.respaldar(it) }

    fun restaurar() = operar(R.string.respaldo_restaurado) { respaldo.restaurar(it) }

    /** Los datos locales se conservan: solo se cierra la sesión. */
    fun cerrarSesion() = auth.cerrarSesion()

    private fun operar(exito: Int, accion: suspend (uid: String) -> Unit) {
        if (_ocupado.value) return
        _ocupado.value = true
        viewModelScope.launch {
            val mensaje = try {
                accion(auth.sesion.first()?.uid ?: throw ErrorRespaldo(TipoErrorRespaldo.NO_CONFIGURADO))
                exito
            } catch (e: ErrorRespaldo) {
                textoErrorRespaldo(e.tipo)
            }
            _ocupado.value = false
            _mensajes.send(mensaje)
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as YuntaApplication
                AjustesViewModel(
                    app.container.ajustesRepository,
                    app.container.authRepository,
                    app.container.respaldoRepository,
                )
            }
        }
    }
}
