package com.yunta.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yunta.app.ui.bienvenida.BienvenidaScreen

/** Elige entre la bienvenida y la app según haya o no un presupuesto configurado. */
@Composable
fun YuntaRaiz(viewModel: ArranqueViewModel = viewModel(factory = ArranqueViewModel.Factory)) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    when (estado) {
        EstadoArranque.CARGANDO -> Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
        EstadoArranque.SIN_CONFIGURAR -> BienvenidaScreen()
        EstadoArranque.LISTO -> YuntaApp()
    }
}