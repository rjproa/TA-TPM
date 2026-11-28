package com.yunta.app.ui.asesor

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.annotation.StringRes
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
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yunta.app.R
import com.yunta.app.ui.components.DialogoConfirmacion
import com.yunta.app.ui.voz.BotonMicrofono
import com.yunta.app.voz.EstadoReconocimiento
import com.yunta.app.voz.LectorVoz
import com.yunta.app.voz.ReconocedorVoz
import com.yunta.app.voz.TipoErrorVoz
import com.yunta.app.voz.combinarDictado

private data class AvisoVoz(@param:StringRes val mensaje: Int, val abrirAjustes: Boolean = false)

@StringRes
private fun TipoErrorVoz.mensaje(): Int = when (this) {
    TipoErrorVoz.NoEntendido -> R.string.voz_error_no_entendido
    TipoErrorVoz.SinConexion -> R.string.voz_error_sin_conexion
    TipoErrorVoz.SinServicio -> R.string.voz_error_sin_servicio
    TipoErrorVoz.SinPermiso -> R.string.voz_permiso_denegado
    TipoErrorVoz.Otro -> R.string.voz_error_otro
}

private fun Context.abrirAjustesDeLaApp() {
    val intento = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))
    startActivity(intento)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AsesorScreen(
    modifier: Modifier = Modifier,
    viewModel: AsesorViewModel = viewModel(factory = AsesorViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val vozActivada by viewModel.vozActivada.collectAsStateWithLifecycle()
    var texto by rememberSaveable { mutableStateOf("") }

    val contexto = LocalContext.current
    val reconocedor = remember { ReconocedorVoz(contexto.applicationContext) }
    val lector = remember { LectorVoz(contexto) }
    DisposableEffect(Unit) {
        onDispose {
            reconocedor.destruir()
            lector.liberar()
        }
    }
    val estadoVoz by reconocedor.estado.collectAsStateWithLifecycle()
    var textoAntesDeDictar by remember { mutableStateOf("") }
    var avisoVoz by remember { mutableStateOf<AvisoVoz?>(null) }

    LaunchedEffect(estadoVoz) {
        when (val estado = estadoVoz) {
            is EstadoReconocimiento.Escuchando -> {
                avisoVoz = null
                if (estado.textoParcial.isNotEmpty()) texto = combinarDictado(textoAntesDeDictar, estado.textoParcial)
            }
            is EstadoReconocimiento.Resultado -> texto = combinarDictado(textoAntesDeDictar, estado.texto)
            is EstadoReconocimiento.Error -> avisoVoz = AvisoVoz(estado.tipo.mensaje())
            EstadoReconocimiento.Inactivo -> Unit
        }
    }
    LaunchedEffect(viewModel) { viewModel.lectura.collect { lector.hablar(it) } }
    LaunchedEffect(vozActivada) { if (!vozActivada) lector.detener() }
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
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = viewModel::alternarVoz) {
                if (vozActivada) {
                    Icon(
                        Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = stringResource(R.string.voz_silenciar_lectura),
                    )
                } else {
                    Icon(
                        Icons.AutoMirrored.Filled.VolumeOff,
                        contentDescription = stringResource(R.string.voz_activar_lectura),
                    )
                }
            }
            if (uiState.mensajes.isNotEmpty()) {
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

        avisoVoz?.let { aviso ->
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(aviso.mensaje),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f),
                )
                if (aviso.abrirAjustes) {
                    TextButton(onClick = { contexto.abrirAjustesDeLaApp() }) {
                        Text(stringResource(R.string.voz_abrir_ajustes))
                    }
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
            BotonMicrofono(
                escuchando = estadoVoz is EstadoReconocimiento.Escuchando,
                onIniciar = {
                    lector.detener()
                    avisoVoz = null
                    textoAntesDeDictar = texto
                    reconocedor.iniciar()
                },
                onDetener = reconocedor::detener,
                onPermisoDenegado = { permanente ->
                    avisoVoz = if (permanente) {
                        AvisoVoz(R.string.voz_permiso_denegado_permanente, abrirAjustes = true)
                    } else {
                        AvisoVoz(R.string.voz_permiso_denegado)
                    }
                },
                enabled = !uiState.escribiendo,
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
