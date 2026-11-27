package com.yunta.app.ui.historial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.yunta.app.YuntaApplication
import com.yunta.app.data.repository.CategoriaRepository
import com.yunta.app.data.repository.MovimientoRepository
import com.yunta.app.domain.PeriodoRapido
import com.yunta.app.domain.model.Categoria
import com.yunta.app.domain.model.FiltrosHistorial
import com.yunta.app.domain.model.MedioPago
import com.yunta.app.domain.model.Movimiento
import com.yunta.app.domain.model.TipoMovimiento
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.LocalDate

data class DiaConMovimientos(val fecha: LocalDate, val movimientos: List<Movimiento>)

data class HistorialUiState(
    val cargando: Boolean = true,
    val filtros: FiltrosHistorial = FiltrosHistorial(),
    val dias: List<DiaConMovimientos> = emptyList(),
    val categorias: List<Categoria> = emptyList(),
    val cantidad: Int = 0,
    val ingresosCentimos: Long = 0,
    val gastosCentimos: Long = 0,
)

@OptIn(ExperimentalCoroutinesApi::class)
class HistorialViewModel(
    movimientos: MovimientoRepository,
    categorias: CategoriaRepository,
) : ViewModel() {

    private val filtros = MutableStateFlow(FiltrosHistorial())

    val uiState: StateFlow<HistorialUiState> = combine(
        filtros,
        filtros.flatMapLatest { movimientos.observar(it) },
        categorias.categorias,
    ) { filtrosActuales, lista, todasLasCategorias ->
        HistorialUiState(
            cargando = false,
            filtros = filtrosActuales,
            // La lista ya viene ordenada por fecha descendente, así que groupBy conserva ese orden.
            dias = lista.groupBy { it.fecha }.map { (fecha, delDia) -> DiaConMovimientos(fecha, delDia) },
            categorias = todasLasCategorias,
            cantidad = lista.size,
            ingresosCentimos = lista.filter { it.tipo == TipoMovimiento.INGRESO }.sumOf { it.montoCentimos },
            gastosCentimos = lista.filter { it.tipo == TipoMovimiento.GASTO }.sumOf { it.montoCentimos },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistorialUiState())

    fun filtrarPorPeriodo(periodo: PeriodoRapido) {
        val rango = periodo.rango(LocalDate.now())
        filtrarPorRango(rango.start, rango.endInclusive)
    }

    fun filtrarPorRango(desde: LocalDate, hasta: LocalDate) =
        filtros.update { it.copy(desde = desde, hasta = hasta) }

    fun quitarFiltroFecha() = filtros.update { it.copy(desde = null, hasta = null) }

    fun filtrarPorCategoria(id: Long?) = filtros.update { it.copy(categoriaId = id) }

    fun filtrarPorMedio(medio: MedioPago?) = filtros.update { it.copy(medioPago = medio) }

    fun quitarFiltros() = filtros.update { FiltrosHistorial() }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as YuntaApplication
                HistorialViewModel(app.container.movimientoRepository, app.container.categoriaRepository)
            }
        }
    }
}
