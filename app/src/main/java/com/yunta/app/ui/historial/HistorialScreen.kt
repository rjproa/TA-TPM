package com.yunta.app.ui.historial

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yunta.app.R
import com.yunta.app.domain.PeriodoRapido
import com.yunta.app.domain.aSoles
import com.yunta.app.domain.model.FiltrosHistorial
import com.yunta.app.domain.model.MedioPago
import com.yunta.app.ui.components.ItemMovimiento
import com.yunta.app.ui.components.aFechaUtc
import com.yunta.app.ui.components.etiqueta
import com.yunta.app.ui.components.textoCorto
import com.yunta.app.ui.components.textoDia

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HistorialScreen(
    onMovimientoSeleccionado: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HistorialViewModel = viewModel(factory = HistorialViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier.fillMaxSize()) {
        BarraFiltros(uiState, viewModel)
        HorizontalDivider()

        when {
            uiState.cargando -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            uiState.dias.isEmpty() -> Text(
                stringResource(
                    if (uiState.filtros.activos) R.string.historial_vacio_filtros else R.string.historial_vacio
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
            )
            else -> LazyColumn(Modifier.fillMaxSize()) {
                item {
                    Text(
                        pluralStringResource(
                            R.plurals.historial_resumen,
                            uiState.cantidad,
                            uiState.cantidad,
                            uiState.ingresosCentimos.aSoles(),
                            uiState.gastosCentimos.aSoles(),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
                uiState.dias.forEach { dia ->
                    stickyHeader(key = "dia-${dia.fecha}") {
                        Text(
                            textoDia(dia.fecha),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }
                    items(dia.movimientos, key = { it.id }) { movimiento ->
                        ItemMovimiento(
                            movimiento,
                            mostrarFecha = false,
                            onClick = { onMovimientoSeleccionado(movimiento.id) },
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BarraFiltros(uiState: HistorialUiState, viewModel: HistorialViewModel) {
    val filtros = uiState.filtros
    var menuFecha by rememberSaveable { mutableStateOf(false) }
    var menuCategoria by rememberSaveable { mutableStateOf(false) }
    var menuMedio by rememberSaveable { mutableStateOf(false) }
    var eligiendoRango by rememberSaveable { mutableStateOf(false) }

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        // Va primero porque los filtros activos alargan los chips y empujarían este fuera de la pantalla.
        if (filtros.activos) {
            AssistChip(
                onClick = viewModel::quitarFiltros,
                label = { Text(stringResource(R.string.historial_filtro_limpiar)) },
                leadingIcon = { Icon(Icons.Filled.Close, contentDescription = null) },
            )
        }

        Box {
            FiltroDesplegable(
                activo = filtros.desde != null,
                texto = textoFiltroFecha(filtros),
                onClick = { menuFecha = true },
            )
            DropdownMenu(expanded = menuFecha, onDismissRequest = { menuFecha = false }) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.historial_todas)) },
                    onClick = { viewModel.quitarFiltroFecha(); menuFecha = false },
                )
                PeriodoRapido.entries.forEach { periodo ->
                    DropdownMenuItem(
                        text = { Text(stringResource(periodo.etiqueta())) },
                        onClick = { viewModel.filtrarPorPeriodo(periodo); menuFecha = false },
                    )
                }
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.historial_rango)) },
                    onClick = { menuFecha = false; eligiendoRango = true },
                )
            }
        }

        Box {
            val categoria = uiState.categorias.find { it.id == filtros.categoriaId }
            FiltroDesplegable(
                activo = categoria != null,
                texto = categoria?.nombre ?: stringResource(R.string.historial_filtro_categoria),
                onClick = { menuCategoria = true },
            )
            DropdownMenu(expanded = menuCategoria, onDismissRequest = { menuCategoria = false }) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.historial_todas)) },
                    onClick = { viewModel.filtrarPorCategoria(null); menuCategoria = false },
                )
                uiState.categorias.forEach { opcion ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                if (opcion.visible) opcion.nombre
                                else stringResource(R.string.historial_categoria_oculta, opcion.nombre)
                            )
                        },
                        onClick = { viewModel.filtrarPorCategoria(opcion.id); menuCategoria = false },
                    )
                }
            }
        }

        Box {
            FiltroDesplegable(
                activo = filtros.medioPago != null,
                texto = stringResource(filtros.medioPago?.etiqueta() ?: R.string.historial_filtro_medio),
                onClick = { menuMedio = true },
            )
            DropdownMenu(expanded = menuMedio, onDismissRequest = { menuMedio = false }) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.historial_todos)) },
                    onClick = { viewModel.filtrarPorMedio(null); menuMedio = false },
                )
                MedioPago.entries.forEach { medio ->
                    DropdownMenuItem(
                        text = { Text(stringResource(medio.etiqueta())) },
                        onClick = { viewModel.filtrarPorMedio(medio); menuMedio = false },
                    )
                }
            }
        }
    }

    if (eligiendoRango) {
        val estado = rememberDateRangePickerState()
        DatePickerDialog(
            onDismissRequest = { eligiendoRango = false },
            confirmButton = {
                TextButton(
                    enabled = estado.selectedStartDateMillis != null,
                    onClick = {
                        val desde = estado.selectedStartDateMillis!!.aFechaUtc()
                        val hasta = estado.selectedEndDateMillis?.aFechaUtc() ?: desde
                        viewModel.filtrarPorRango(desde, hasta)
                        eligiendoRango = false
                    },
                ) { Text(stringResource(R.string.accion_aceptar)) }
            },
            dismissButton = {
                TextButton(onClick = { eligiendoRango = false }) { Text(stringResource(R.string.accion_cancelar)) }
            },
        ) {
            DateRangePicker(
                state = estado,
                title = {
                    Text(
                        stringResource(R.string.historial_rango_titulo),
                        modifier = Modifier.padding(start = 24.dp, top = 16.dp),
                    )
                },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun FiltroDesplegable(activo: Boolean, texto: String, onClick: () -> Unit) {
    FilterChip(
        selected = activo,
        onClick = onClick,
        label = { Text(texto) },
        trailingIcon = { Icon(Icons.Filled.ArrowDropDown, contentDescription = null) },
    )
}

@Composable
private fun textoFiltroFecha(filtros: FiltrosHistorial): String {
    val desde = filtros.desde ?: return stringResource(R.string.historial_filtro_fecha)
    val hasta = filtros.hasta ?: desde
    return if (desde == hasta) desde.textoCorto() else "${desde.textoCorto()} – ${hasta.textoCorto()}"
}

private fun PeriodoRapido.etiqueta(): Int = when (this) {
    PeriodoRapido.ULTIMOS_7_DIAS -> R.string.historial_ultimos_7
    PeriodoRapido.ESTE_MES -> R.string.historial_este_mes
    PeriodoRapido.MES_ANTERIOR -> R.string.historial_mes_anterior
}
