package com.yunta.app.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.yunta.app.YuntaApplication
import com.yunta.app.data.repository.AjustesRepository
import com.yunta.app.data.repository.ResumenRepository
import com.yunta.app.domain.Periodo
import com.yunta.app.domain.agruparPorSemana
import com.yunta.app.domain.calcularPorcentajes
import com.yunta.app.domain.compararPeriodos
import com.yunta.app.domain.model.ComparacionPeriodos
import com.yunta.app.domain.model.GastoPorCategoria
import com.yunta.app.domain.model.PuntoEvolucion
import com.yunta.app.domain.periodoAnterior
import com.yunta.app.domain.periodoQueContiene
import com.yunta.app.domain.serieDiaria
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.LocalDate

enum class ModoEvolucion { DIA, SEMANA }

/** Cantidad de periodos de la comparación, contando el seleccionado como el último. */
private const val PERIODOS_COMPARADOS = 6

/** Si por alguna razón no hay ajustes, el periodo es el mes calendario. */
private const val DIA_COBRO_POR_DEFECTO = 1

data class DashboardUiState(
    val cargando: Boolean = true,
    val periodo: Periodo? = null,
    /** Falso cuando el periodo mostrado es el actual: no se puede avanzar más. */
    val hayPeriodoSiguiente: Boolean = false,
    val totalCentimos: Long = 0,
    val categorias: List<GastoPorCategoria> = emptyList(),
    val porDia: List<PuntoEvolucion> = emptyList(),
    val porSemana: List<PuntoEvolucion> = emptyList(),
    val modoEvolucion: ModoEvolucion = ModoEvolucion.DIA,
    /** Del más antiguo al seleccionado. */
    val totalesPeriodos: List<PuntoEvolucion> = emptyList(),
    val comparacion: ComparacionPeriodos? = null,
) {
    val sinGastos: Boolean get() = !cargando && totalCentimos == 0L

    val evolucion: List<PuntoEvolucion>
        get() = if (modoEvolucion == ModoEvolucion.DIA) porDia else porSemana
}

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModel(
    ajustes: AjustesRepository,
    private val resumen: ResumenRepository,
) : ViewModel() {

    /** 0 es el periodo actual; -1, el anterior, y así hacia atrás. */
    private val desplazamiento = MutableStateFlow(0)
    private val modoEvolucion = MutableStateFlow(ModoEvolucion.DIA)

    private val diaCobro = ajustes.ajustes
        .map { it?.diaInicioPeriodo ?: DIA_COBRO_POR_DEFECTO }
        .distinctUntilChanged()

    private val datos = combine(diaCobro, desplazamiento, ::Pair)
        .flatMapLatest { (dia, desplazamiento) ->
            val hoy = LocalDate.now()
            val periodos = ultimosPeriodos(hoy, dia, desplazamiento)
            val periodo = periodos.last()
            combine(
                resumen.observarPorCategoria(periodo),
                resumen.observarPorDia(periodo),
                resumen.observarTotales(periodos),
            ) { porCategoria, porDia, totales ->
                val serie = serieDiaria(periodo, porDia)
                DashboardUiState(
                    cargando = false,
                    periodo = periodo,
                    hayPeriodoSiguiente = desplazamiento < 0,
                    totalCentimos = totales.last(),
                    categorias = calcularPorcentajes(porCategoria),
                    porDia = serie,
                    porSemana = agruparPorSemana(serie),
                    totalesPeriodos = periodos.mapIndexed { i, p -> PuntoEvolucion(p.desde, p.hasta, totales[i]) },
                    comparacion = compararPeriodos(totales.last(), totales[totales.size - 2]),
                )
            }
        }

    val uiState: StateFlow<DashboardUiState> = combine(datos, modoEvolucion) { base, modo ->
        base.copy(modoEvolucion = modo)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())

    fun irAlPeriodoAnterior() = desplazamiento.update { it - 1 }

    fun irAlPeriodoSiguiente() = desplazamiento.update { minOf(it + 1, 0) }

    fun onModoEvolucionCambiado(modo: ModoEvolucion) {
        modoEvolucion.value = modo
    }

    /** Los últimos periodos en orden cronológico, terminando en el seleccionado. */
    private fun ultimosPeriodos(hoy: LocalDate, diaCobro: Int, desplazamiento: Int): List<Periodo> {
        var periodo = periodoQueContiene(hoy, diaCobro)
        repeat(-desplazamiento) { periodo = periodoAnterior(periodo, diaCobro) }
        val lista = mutableListOf(periodo)
        repeat(PERIODOS_COMPARADOS - 1) {
            periodo = periodoAnterior(periodo, diaCobro)
            lista.add(0, periodo)
        }
        return lista
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as YuntaApplication
                DashboardViewModel(app.container.ajustesRepository, app.container.resumenRepository)
            }
        }
    }
}
