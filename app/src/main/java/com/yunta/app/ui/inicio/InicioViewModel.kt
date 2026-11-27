package com.yunta.app.ui.inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.yunta.app.YuntaApplication
import com.yunta.app.data.repository.AjustesRepository
import com.yunta.app.data.repository.MovimientoRepository
import com.yunta.app.data.repository.RachaRepository
import com.yunta.app.domain.EstadoGrupo
import com.yunta.app.domain.EstadoPresupuesto
import com.yunta.app.domain.NivelAlerta
import com.yunta.app.domain.calcularPresupuesto
import com.yunta.app.domain.calcularRacha
import com.yunta.app.domain.model.FiltrosHistorial
import com.yunta.app.domain.model.Movimiento
import com.yunta.app.domain.model.Racha
import com.yunta.app.domain.periodoQueContiene
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class InicioUiState(
    /** Nulo solo mientras se leen los ajustes. */
    val presupuesto: EstadoPresupuesto? = null,
    val diasRestantes: Int = 0,
    val ultimosMovimientos: List<Movimiento> = emptyList(),
    val racha: Racha = Racha(0, 0),
    val hoyRegistrado: Boolean = false,
    val recordatorioActivo: Boolean = false,
) {
    val gruposConAlerta: List<EstadoGrupo>
        get() = presupuesto?.grupos.orEmpty().filter { it.alerta != NivelAlerta.NINGUNA }
}

private const val MAXIMO_ULTIMOS = 5

@OptIn(ExperimentalCoroutinesApi::class)
class InicioViewModel(
    ajustes: AjustesRepository,
    movimientos: MovimientoRepository,
    private val racha: RachaRepository,
) : ViewModel() {

    private val delPeriodo = ajustes.ajustes
        .filterNotNull()
        .flatMapLatest { actuales ->
            val hoy = LocalDate.now()
            val periodo = periodoQueContiene(hoy, actuales.diaInicioPeriodo)
            movimientos.observar(FiltrosHistorial(desde = periodo.desde, hasta = periodo.hasta))
                .map { enPeriodo ->
                    InicioUiState(
                        presupuesto = calcularPresupuesto(actuales, enPeriodo, hoy),
                        diasRestantes = periodo.diasRestantes(hoy),
                        ultimosMovimientos = enPeriodo
                            .sortedWith(compareByDescending<Movimiento> { it.fecha }.thenByDescending { it.id })
                            .take(MAXIMO_ULTIMOS),
                        recordatorioActivo = actuales.recordatorioActivo,
                    )
                }
        }

    val uiState: StateFlow<InicioUiState> = combine(delPeriodo, racha.diasConRegistro) { base, dias ->
        val hoy = LocalDate.now()
        base.copy(racha = calcularRacha(dias, hoy), hoyRegistrado = hoy in dias)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), InicioUiState())

    fun marcarHoySinGasto() {
        viewModelScope.launch { racha.marcarSinGasto(LocalDate.now()) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as YuntaApplication
                InicioViewModel(
                    app.container.ajustesRepository,
                    app.container.movimientoRepository,
                    app.container.rachaRepository,
                )
            }
        }
    }
}