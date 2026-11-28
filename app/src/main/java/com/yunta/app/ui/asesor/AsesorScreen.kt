package com.yunta.app.ui.asesor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yunta.app.R
import com.yunta.app.ui.components.DialogoConfirmacion

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AsesorScreen(
    modifier: Modifier = Modifier,
    viewModel: AsesorViewModel = viewModel(factory = AsesorViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var texto by rememberSaveable { mutableStateOf("") }
    var confirmarBorrado by rememberSaveable { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val hayConversacion = uiState.mensajes.isNotEmpty() || uiState.gastoPendiente != null
    val pendiente = uiState.gastoPendiente

    // Un elemento más por la tarjeta de confirmación y otro por el indicador de escritura.
    val cantidadItems = uiState.mensajes.size + (if (pendiente != null) 1 else 0) + (if (uiState.escribiendo) 1 else 0)
    LaunchedEffect(cantidadItems) {
        if (cantidadItems > 0) listState.animateScrollToItem(cantidadItems - 1)
    }

    val enviar: (String) -> Unit = { mensaje ->
        viewModel.enviar(mensaje)
        texto = ""
    }

    Column(modifier.fillMaxSize().imePadding()) {
        if (uiState.mensajes.isNotEmpty()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { confirmarBorrado = true }) {
                    Icon(Icons.Filled.DeleteSweep, contentDescription = null)
                    Text("  " + stringResource(R.string.asesor_borrar))
                }
            }
        }

        if (!hayConversacion && !uiState.escribiendo) {
            Column(
                Modifier.weight(1f).fillMaxWidth().padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    stringResource(R.string.asesor_saludo),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 16.dp),
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        R.string.asesor_sugerencia_saldo,
                        R.string.asesor_sugerencia_compra,
                        R.string.asesor_sugerencia_gasto,
                    ).forEach { sugerencia ->
                        val textoSugerencia = stringResource(sugerencia)
                        SuggestionChip(onClick = { enviar(textoSugerencia) }, label = { Text(textoSugerencia) })
                    }
                }
            }
        } else {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) {
                items(uiState.mensajes, key = { it.id }) { mensaje -> BurbujaMensaje(mensaje) }
                if (pendiente != null) {
                    item(key = "gasto-pendiente") {
                        TarjetaConfirmacionGasto(
                            gasto = pendiente,
                            categorias = uiState.categorias,
                            onCategoria = viewModel::elegirCategoria,
                            onFecha = viewModel::elegirFecha,
                            onMedioPago = viewModel::elegirMedioPago,
                            onGuardar = viewModel::guardarGasto,
                            onCancelar = viewModel::cancelarGasto,
                        )
                    }
                }
                if (uiState.escribiendo) {
                    item(key = "escribiendo") { BurbujaEscribiendo() }
                }
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = texto,
                onValueChange = { texto = it },
                placeholder = { Text(stringResource(R.string.asesor_campo_mensaje)) },
                maxLines = 4,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Send,
                ),
                keyboardActions = KeyboardActions(
                    onSend = { if (texto.isNotBlank() && !uiState.escribiendo) enviar(texto) },
                ),
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = { enviar(texto) },
                enabled = texto.isNotBlank() && !uiState.escribiendo,
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = stringResource(R.string.asesor_enviar))
            }
        }
    }

    if (confirmarBorrado) {
        DialogoConfirmacion(
            titulo = stringResource(R.string.asesor_borrar_titulo),
            mensaje = stringResource(R.string.asesor_borrar_mensaje),
            textoConfirmar = stringResource(R.string.asesor_borrar_confirmar),
            onConfirmar = {
                viewModel.borrarHistorial()
                confirmarBorrado = false
            },
            onCancelar = { confirmarBorrado = false },
        )
    }
}
