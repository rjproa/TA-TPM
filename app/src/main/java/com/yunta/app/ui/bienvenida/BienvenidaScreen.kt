package com.yunta.app.ui.bienvenida

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yunta.app.R
import com.yunta.app.ui.components.BotonPrimario
import com.yunta.app.ui.presupuesto.FormularioPresupuesto
import com.yunta.app.ui.presupuesto.PresupuestoViewModel

/** Primera pantalla: al guardar, el arranque detecta los ajustes y muestra la app. */
@Composable
fun BienvenidaScreen(
    modifier: Modifier = Modifier,
    viewModel: PresupuestoViewModel = viewModel(factory = PresupuestoViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Surface(modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
        ) {
            Text(stringResource(R.string.bienvenida_titulo), style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(12.dp))
            Text(
                stringResource(R.string.bienvenida_descripcion),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(24.dp))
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
                texto = stringResource(R.string.bienvenida_empezar),
                onClick = viewModel::guardar,
                modifier = Modifier.padding(top = 24.dp),
            )
        }
    }
}