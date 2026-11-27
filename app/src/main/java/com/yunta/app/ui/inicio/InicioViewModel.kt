package com.yunta.app.ui.inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.yunta.app.YuntaApplication
import com.yunta.app.data.repository.AjustesRepository
import com.yunta.app.data.repository.MovimientoRepository
import com.yunta.app.domain.EstadoGrupo
import com.yunta.app.domain.EstadoPresupuesto
import com.yunta.app.domain.NivelAlerta
import com.yunta.app.domain.calcularPresupuesto
import com.yunta.app.domain.model.FiltrosHistorial
import com.yunta.app.domain.model.Movimiento
import com.yunta.app.domain.periodoQueContiene
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

data class InicioUiState(
    /** Nulo solo mientras se leen los ajustes. */
    val presupuesto: EstadoPresupuesto? = null,
    val diasRestantes: Int = 0,
    val ultimosMovimientos: List<Movimiento> = emptyList(),
) {
    val gruposConAlerta: List<EstadoGrupo>
        get() = presupuesto?.grupos.orEmpty().filter { it.alerta != NivelAlerta.NINGUNA }
}

private const val MAXIMO_ULTIMOS = 5

@OptIn(ExperimentalCoroutinesApi::class)
class InicioViewModel(ajustes: AjustesRepository, movimientos: MovimientoRepository) : ViewModel() {

    val uiState: StateFlow<InicioUiState> = ajustes.ajustes
        .filterNotNull()
        .flatMapLatest { actuales ->
            val hoy = LocalDate.now()
            val periodo = periodoQueContiene(hoy, actuales.diaInicioPeriodo)
            movimientos.observar(FiltrosHistorial(desde = periodo.desde, hasta = periodo.hasta))
                .map { delPeriodo ->
                    InicioUiState(
                        presupuesto = calcularPresupuesto(actuales, delPeriodo, hoy),
                        diasRestantes = periodo.diasRestantes(hoy),
                        ultimosMovimientos = delPeriodo
                            .sortedWith(compareByDescending<Movimiento> { it.fecha }.thenByDescending { it.id })
                            .take(MAXIMO_ULTIMOS),
                    )
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), InicioUiState())

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as YuntaApplication
                InicioViewModel(app.container.ajustesRepository, app.container.movimientoRepository)
            }
        }
    }
}