package com.yunta.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.yunta.app.YuntaApplication
import com.yunta.app.data.repository.AjustesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

enum class EstadoArranque { CARGANDO, SIN_CONFIGURAR, LISTO }

class ArranqueViewModel(ajustes: AjustesRepository) : ViewModel() {

    val estado: StateFlow<EstadoArranque> = ajustes.ajustes
        .map { if (it == null) EstadoArranque.SIN_CONFIGURAR else EstadoArranque.LISTO }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EstadoArranque.CARGANDO)

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as YuntaApplication
                ArranqueViewModel(app.container.ajustesRepository)
            }
        }
    }
}