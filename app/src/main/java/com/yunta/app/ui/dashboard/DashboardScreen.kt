package com.yunta.app.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yunta.app.R
import com.yunta.app.domain.aSoles
import com.yunta.app.ui.components.EstadoVacio
import com.yunta.app.ui.components.SelectorPeriodo
import java.time.LocalDate

@Composable
fun DashboardScreen(
    onVerMapa: (desde: LocalDate, hasta: LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = viewModel(factory = DashboardViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val periodo = uiState.periodo

    if (periodo == null) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        SelectorPeriodo(
            periodo = periodo,
            hayPeriodoSiguiente = uiState.hayPeriodoSiguiente,
            onAnterior = viewModel::irAlPeriodoAnterior,
            onSiguiente = viewModel::irAlPeriodoSiguiente,
        )

        if (uiState.sinGastos) {
            EstadoVacio(
                icono = Icons.Filled.BarChart,
                titulo = stringResource(R.string.dashboard_vacio_titulo),
                mensaje = stringResource(R.string.dashboard_vacio_mensaje),
            )
        } else {
            BloqueGrafico(titulo = stringResource(R.string.dashboard_por_categoria)) {
                Text(
                    stringResource(R.string.dashboard_gasto_total),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(uiState.totalCentimos.aSoles(), style = MaterialTheme.typography.headlineMedium)
                GraficoCategorias(uiState.categorias)
            }

            BloqueGrafico(titulo = stringResource(R.string.dashboard_evolucion)) {
                GraficoEvolucion(
                    puntos = uiState.evolucion,
                    modo = uiState.modoEvolucion,
                    onModoCambiado = viewModel::onModoEvolucionCambiado,
                )
            }

            uiState.comparacion?.let { comparacion ->
                BloqueGrafico(titulo = stringResource(R.string.dashboard_comparacion)) {
                    ComparacionPeriodosGrafico(uiState.totalesPeriodos, comparacion)
                }
            }
        }

        OutlinedButton(
            onClick = { onVerMapa(periodo.desde, periodo.hasta) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(Icons.Filled.Place, contentDescription = null)
            Text("  " + stringResource(R.string.dashboard_ver_mapa))
        }
    }
}

@Composable
private fun BloqueGrafico(titulo: String, contenido: @Composable () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(16.dp),
        ) {
            Text(titulo, style = MaterialTheme.typography.titleMedium)
            contenido()
        }
    }
}
