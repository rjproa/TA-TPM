package com.yunta.app.ui.mapa

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.yunta.app.YuntaApplication
import com.yunta.app.data.repository.ResumenRepository
import com.yunta.app.domain.Periodo
import com.yunta.app.domain.model.Movimiento
import com.yunta.app.ui.navigation.Rutas
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

data class MapaUiState(
    val cargando: Boolean = true,
    /** Gastos del periodo que se guardaron con ubicación. */
    val gastos: List<Movimiento> = emptyList(),
)

class MapaGastosViewModel(
    resumen: ResumenRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val periodo = Periodo(
        desde = LocalDate.ofEpochDay(savedStateHandle.get<Long>(Rutas.ARG_DESDE) ?: 0L),
        hasta = LocalDate.ofEpochDay(savedStateHandle.get<Long>(Rutas.ARG_HASTA) ?: 0L),
    )

    val uiState: StateFlow<MapaUiState> = resumen.observarConUbicacion(periodo)
        .map { MapaUiState(cargando = false, gastos = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MapaUiState())

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as YuntaApplication
                MapaGastosViewModel(app.container.resumenRepository, createSavedStateHandle())
            }
        }
    }
}
