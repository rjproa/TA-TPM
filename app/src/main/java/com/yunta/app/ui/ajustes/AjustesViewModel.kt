package com.yunta.app.ui.ajustes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.yunta.app.YuntaApplication
import com.yunta.app.data.repository.AjustesRepository
import com.yunta.app.domain.HORA_RECORDATORIO_DEFECTO
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RecordatorioUiState(
    val activo: Boolean = true,
    /** Minutos desde la medianoche. */
    val hora: Int = HORA_RECORDATORIO_DEFECTO,
)

class AjustesViewModel(private val repositorio: AjustesRepository) : ViewModel() {

    val recordatorio: StateFlow<RecordatorioUiState> = repositorio.ajustes
        .filterNotNull()
        .map { RecordatorioUiState(it.recordatorioActivo, it.horaRecordatorio) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecordatorioUiState())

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

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as YuntaApplication
                AjustesViewModel(app.container.ajustesRepository)
            }
        }
    }
}