package com.yunta.app.ui.presupuesto

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yunta.app.R
import com.yunta.app.ui.components.BotonPrimario

@Composable
fun PresupuestoScreen(
    onTerminado: (mensaje: Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PresupuestoViewModel = viewModel(factory = PresupuestoViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.resultado) {
        uiState.resultado?.let(onTerminado)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        FormularioPresupuesto(
            estado = uiState,
            onIngreso = viewModel::onIngresoCambiado,
            onDia = viewModel::onDiaCambiado,
            onNecesidades = viewModel::onNecesidadesCambiadas,
            onGustos = viewModel::onGustosCambiados,
            onAhorro = viewModel::onAhorroCambiado,
            onUsarPorDefecto = viewModel::usarPorcentajesPorDefecto,
        )
        BotonPrimario(
            texto = stringResource(R.string.formulario_guardar),
            onClick = viewModel::guardar,
            modifier = Modifier.padding(top = 16.dp),
        )
    }
}