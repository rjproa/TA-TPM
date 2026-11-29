package com.yunta.app.ui.recurrentes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yunta.app.R
import com.yunta.app.domain.aSoles
import com.yunta.app.domain.model.Categoria
import com.yunta.app.domain.model.MedioPago
import com.yunta.app.ui.components.CampoMonto
import com.yunta.app.ui.components.DialogoConfirmacion
import com.yunta.app.ui.components.EstadoVacio
import com.yunta.app.ui.components.SelectorCategoria
import com.yunta.app.ui.components.descripcionAccesible
import com.yunta.app.ui.components.etiqueta

@Composable
fun RecurrentesScreen(
    onMensaje: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RecurrentesViewModel = viewModel(factory = RecurrentesViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.mensaje) {
        uiState.mensaje?.let {
            onMensaje(it)
            viewModel.mensajeMostrado()
        }
    }

    Box(modifier.fillMaxSize()) {
        LazyColumn(contentPadding = PaddingValues(bottom = 96.dp), modifier = Modifier.fillMaxSize()) {
            item {
                Text(
                    stringResource(R.string.recurrentes_descripcion),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                )
            }
            if (uiState.gastos.isEmpty()) {
                item {
                    EstadoVacio(
                        icono = Icons.Filled.EventRepeat,
                        titulo = stringResource(R.string.recurrentes_vacio_titulo),
                        mensaje = stringResource(R.string.recurrentes_vacio),
                    )
                }
            }
            items(uiState.gastos, key = { it.id }) { gasto ->
                val detalle = listOf(
                    gasto.montoCentimos.aSoles(),
                    stringResource(R.string.recurrentes_cada_dia, gasto.diaDelMes),
                    stringResource(gasto.medioPago.etiqueta()),
                ).joinToString(" · ")
                ListItem(
                    headlineContent = {
                        Text(gasto.categoria.nombre, modifier = if (gasto.activo) Modifier else Modifier.alpha(0.5f))
                    },
                    supportingContent = { Text(detalle) },
                    trailingContent = {
                        Switch(checked = gasto.activo, onCheckedChange = { viewModel.alternarActivo(gasto) })
                    },
                    modifier = Modifier.clickable { viewModel.editar(gasto) },
                )
            }
        }

        val descripcionNuevo = stringResource(R.string.recurrentes_nuevo)
        ExtendedFloatingActionButton(
            onClick = viewModel::nuevo,
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text(descripcionNuevo) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .descripcionAccesible(descripcionNuevo),
        )
    }

    uiState.edicion?.let { edicion ->
        FormularioRecurrenteDialog(edicion, uiState.categoriasDisponibles, viewModel)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FormularioRecurrenteDialog(
    edicion: EdicionRecurrente,
    categorias: List<Categoria>,
    viewModel: RecurrentesViewModel,
) {
    AlertDialog(
        onDismissRequest = viewModel::cancelar,
        title = {
            Text(stringResource(if (edicion.esNuevo) R.string.recurrentes_nuevo else R.string.recurrentes_editar))
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                CampoMonto(
                    valor = edicion.montoTexto,
                    onValorCambiado = viewModel::onMonto,
                    error = edicion.errorMonto?.let { stringResource(it) },
                )
                SelectorCategoria(
                    categorias = categorias,
                    seleccionada = edicion.categoria,
                    onSeleccionada = viewModel::onCategoria,
                    error = edicion.errorCategoria?.let { stringResource(it) },
                )
                Column {
                    Text(stringResource(R.string.formulario_medio_pago), style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MedioPago.entries.forEach { medio ->
                            FilterChip(
                                selected = medio == edicion.medioPago,
                                onClick = { viewModel.onMedioPago(medio) },
                                label = { Text(stringResource(medio.etiqueta())) },
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = edicion.diaTexto,
                    onValueChange = viewModel::onDia,
                    label = { Text(stringResource(R.string.recurrentes_dia)) },
                    singleLine = true,
                    isError = edicion.errorDia != null,
                    supportingText = { Text(stringResource(edicion.errorDia ?: R.string.recurrentes_dia_ayuda)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = edicion.nota,
                    onValueChange = viewModel::onNota,
                    label = { Text(stringResource(R.string.formulario_nota)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (!edicion.esNuevo) {
                    OutlinedButton(
                        onClick = viewModel::pedirEliminacion,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text(stringResource(R.string.recurrentes_eliminar)) }
                }
            }
        },
        confirmButton = { TextButton(onClick = viewModel::guardar) { Text(stringResource(R.string.accion_guardar)) } },
        dismissButton = { TextButton(onClick = viewModel::cancelar) { Text(stringResource(R.string.accion_cancelar)) } },
    )

    if (edicion.confirmandoEliminacion) {
        DialogoConfirmacion(
            titulo = stringResource(R.string.recurrentes_eliminar_titulo),
            mensaje = stringResource(R.string.recurrentes_eliminar_mensaje),
            textoConfirmar = stringResource(R.string.accion_eliminar),
            onConfirmar = viewModel::eliminar,
            onCancelar = viewModel::cancelarEliminacion,
        )
    }
}