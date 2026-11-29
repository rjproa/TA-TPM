package com.yunta.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.yunta.app.R
import com.yunta.app.YuntaApplication
import com.yunta.app.data.remote.firebase.ErrorRespaldo
import com.yunta.app.data.repository.AuthRepository
import com.yunta.app.data.repository.RespaldoRepository
import com.yunta.app.domain.model.UltimoRespaldo
import com.yunta.app.ui.ajustes.textoErrorRespaldo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant

data class OfertaRestauracion(val uid: String, val instante: Instant, val restaurando: Boolean = false)

/**
 * Cada vez que se inicia sesión con la base local sin movimientos, revisa si la cuenta tiene
 * un respaldo y lo ofrece una sola vez.
 */
class OfertaRestauracionViewModel(
    auth: AuthRepository,
    private val respaldo: RespaldoRepository,
) : ViewModel() {

    private val _oferta = MutableStateFlow<OfertaRestauracion?>(null)
    val oferta: StateFlow<OfertaRestauracion?> = _oferta.asStateFlow()

    private val _resultado = MutableStateFlow<Int?>(null)

    /** Texto del resultado de una restauración, pendiente de mostrar. */
    val resultado: StateFlow<Int?> = _resultado.asStateFlow()

    init {
        viewModelScope.launch {
            auth.sesion.map { it?.uid }.distinctUntilChanged().collectLatest { uid ->
                _oferta.value = null
                if (uid != null) comprobar(uid)
            }
        }
    }

    private suspend fun comprobar(uid: String) {
        if (respaldo.hayMovimientosLocales()) return
        val ultimo = try {
            respaldo.consultarUltimoRespaldo(uid)
        } catch (_: ErrorRespaldo) {
            // Sin conexión no se ofrece nada; Ajustes sigue permitiendo restaurar a mano.
            return
        }
        if (ultimo is UltimoRespaldo.Fecha) _oferta.value = OfertaRestauracion(uid, ultimo.instante)
    }

    fun restaurar() {
        val actual = _oferta.value ?: return
        if (actual.restaurando) return
        _oferta.update { it?.copy(restaurando = true) }
        viewModelScope.launch {
            _resultado.value = try {
                respaldo.restaurar(actual.uid)
                R.string.respaldo_restaurado
            } catch (e: ErrorRespaldo) {
                textoErrorRespaldo(e.tipo)
            }
            _oferta.value = null
        }
    }

    fun ahoraNo() {
        _oferta.value = null
    }

    fun resultadoMostrado() {
        _resultado.value = null
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as YuntaApplication
                OfertaRestauracionViewModel(app.container.authRepository, app.container.respaldoRepository)
            }
        }
    }
}
