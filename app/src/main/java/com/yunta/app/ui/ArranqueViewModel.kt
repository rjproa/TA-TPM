package com.yunta.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.yunta.app.YuntaApplication
import com.yunta.app.data.repository.AjustesRepository
import com.yunta.app.data.repository.GastoRecurrenteRepository
import com.yunta.app.domain.model.GastoAplicado
import com.yunta.app.trabajo.ProgramadorTareas
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class EstadoArranque { CARGANDO, SIN_CONFIGURAR, LISTO }

class ArranqueViewModel(
    ajustes: AjustesRepository,
    recurrentes: GastoRecurrenteRepository,
    programador: ProgramadorTareas,
) : ViewModel() {

    val estado: StateFlow<EstadoArranque> = ajustes.ajustes
        .map { if (it == null) EstadoArranque.SIN_CONFIGURAR else EstadoArranque.LISTO }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EstadoArranque.CARGANDO)

    private val _aplicados = MutableStateFlow<List<GastoAplicado>>(emptyList())

    /** Gastos fijos registrados al abrir la app, pendientes de avisar. */
    val aplicados: StateFlow<List<GastoAplicado>> = _aplicados.asStateFlow()

    init {
        programador.programarRecurrentes()
        viewModelScope.launch {
            _aplicados.value = recurrentes.aplicarPendientes(LocalDate.now())
        }
        // Cualquier cambio del recordatorio en Ajustes reprograma el aviso diario.
        viewModelScope.launch {
            ajustes.ajustes
                .filterNotNull()
                .map { it.recordatorioActivo to it.horaRecordatorio }
                .distinctUntilChanged()
                .collect { (activo, hora) -> programador.programarRecordatorio(activo, hora) }
        }
    }

    fun avisoMostrado() {
        _aplicados.value = emptyList()
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as YuntaApplication
                ArranqueViewModel(
                    app.container.ajustesRepository,
                    app.container.gastoRecurrenteRepository,
                    app.container.programador,
                )
            }
        }
    }
}