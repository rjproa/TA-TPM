package com.yunta.app.ui.amigos

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yunta.app.R
import com.yunta.app.domain.LARGO_MAXIMO_NOMBRE_PERFIL
import com.yunta.app.domain.PuestoRanking
import com.yunta.app.ui.components.DialogoConfirmacion
import com.yunta.app.ui.components.EstadoVacio
import com.yunta.app.ui.components.descripcionAccesible

@Composable
fun RankingScreen(
    onMensaje: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AmigosViewModel = viewModel(factory = AmigosViewModel.Factory),
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val formularioNombre by viewModel.nombre.collectAsStateWithLifecycle()
    val formularioAgregar by viewModel.agregar.collectAsStateWithLifecycle()
    var editandoNombre by rememberSaveable { mutableStateOf(false) }
    var agregando by rememberSaveable { mutableStateOf(false) }
    var aQuitar by remember { mutableStateOf<PuestoRanking?>(null) }
    val contexto = LocalContext.current
    LaunchedEffect(viewModel) { viewModel.mensajes.collect(onMensaje) }

    val perfil = estado.perfil
    val descripcionAgregar = stringResource(R.string.ranking_agregar)
    Box(modifier.fillMaxSize()) {
        when {
            estado.cargando -> CircularProgressIndicator(Modifier.align(Alignment.Center))
            perfil == null -> FormularioNombre(
                estado = formularioNombre,
                onGuardar = { viewModel.guardarNombre(it) {} },
                onCambioTexto = viewModel::limpiarErrorNombre,
            )
            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(top = 8.dp, bottom = 96.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    item {
                        MiCodigoCard(
                            nombre = perfil.nombre,
                            codigo = perfil.codigo,
                            onCopiar = {
                                copiarCodigo(contexto, perfil.codigo)
                                onMensaje(R.string.ranking_codigo_copiado)
                            },
                            onCompartir = { compartirCodigo(contexto, perfil.codigo) },
                            onEditarNombre = { editandoNombre = true },
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }
                    items(estado.ranking, key = { it.perfil.uid }) { puesto ->
                        FilaRanking(puesto, onQuitar = { aQuitar = puesto })
                    }
                    if (estado.ranking.size <= 1) {
                        item {
                            EstadoVacio(
                                icono = Icons.Filled.Groups,
                                titulo = stringResource(R.string.ranking_titulo),
                                mensaje = stringResource(R.string.ranking_vacio),
                            )
                        }
                    }
                }
                ExtendedFloatingActionButton(
                    onClick = { agregando = true },
                    icon = { Icon(Icons.Filled.PersonAdd, contentDescription = null) },
                    text = { Text(descripcionAgregar) },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp)
                        .descripcionAccesible(descripcionAgregar),
                )
            }
        }
    }

    if (editandoNombre && perfil != null) {
        EditarNombreDialog(
            estado = formularioNombre,
            nombreInicial = perfil.nombre,
            onGuardar = { viewModel.guardarNombre(it) { editandoNombre = false } },
            onCambioTexto = viewModel::limpiarErrorNombre,
            onCancelar = {
                editandoNombre = false
                viewModel.limpiarErrorNombre()
            },
        )
    }
    if (agregando) {
        AgregarAmigoDialog(
            estado = formularioAgregar,
            onAgregar = { codigo -> viewModel.agregarAmigo(codigo) { agregando = false } },
            onCambioTexto = viewModel::limpiarErrorAgregar,
            onCancelar = {
                agregando = false
                viewModel.limpiarErrorAgregar()
            },
        )
    }
    aQuitar?.let { puesto ->
        DialogoConfirmacion(
            titulo = stringResource(R.string.ranking_quitar_titulo),
            mensaje = stringResource(R.string.ranking_quitar_aviso, puesto.perfil.nombre),
            textoConfirmar = stringResource(R.string.ranking_quitar_confirmar),
            onConfirmar = {
                viewModel.quitarAmigo(puesto.perfil.uid)
                aQuitar = null
            },
            onCancelar = { aQuitar = null },
        )
    }
}

@Composable
private fun FilaRanking(puesto: PuestoRanking, onQuitar: () -> Unit) {
    val perfil = puesto.perfil
    val medalla = medallaDe(puesto.posicion)
    ListItem(
        colors = ListItemDefaults.colors(
            containerColor = if (puesto.soyYo) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            },
        ),
        leadingContent = {
            Text(
                if (medalla != null) stringResource(medalla) else puesto.posicion.toString(),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        },
        headlineContent = {
            Text(
                if (puesto.soyYo) stringResource(R.string.ranking_yo, perfil.nombre) else perfil.nombre,
                fontWeight = if (puesto.soyYo) FontWeight.Bold else null,
            )
        },
        supportingContent = {
            Text(
                pluralStringResource(R.plurals.ranking_racha, perfil.racha, perfil.racha) + " · " +
                    stringResource(R.string.ranking_mejor, perfil.mejorRacha),
            )
        },
        trailingContent = if (puesto.soyYo) {
            null
        } else {
            {
                IconButton(onClick = onQuitar) {
                    Icon(
                        Icons.Filled.Close,
                        contentDescription = stringResource(R.string.ranking_quitar_amigo, perfil.nombre),
                    )
                }
            }
        },
    )
}

@Composable
private fun FormularioNombre(
    estado: FormularioUiState,
    onGuardar: (String) -> Unit,
    onCambioTexto: () -> Unit,
) {
    var nombre by rememberSaveable { mutableStateOf("") }
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth().padding(24.dp),
    ) {
        Text(stringResource(R.string.ranking_nombre_titulo), style = MaterialTheme.typography.titleLarge)
        Text(
            stringResource(R.string.ranking_nombre_explicacion),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        CampoNombre(nombre, { nombre = it }, estado, onCambioTexto)
        Button(onClick = { onGuardar(nombre) }, enabled = !estado.ocupado, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.accion_guardar))
        }
    }
}

@Composable
private fun EditarNombreDialog(
    estado: FormularioUiState,
    nombreInicial: String,
    onGuardar: (String) -> Unit,
    onCambioTexto: () -> Unit,
    onCancelar: () -> Unit,
) {
    var nombre by rememberSaveable { mutableStateOf(nombreInicial) }
    AlertDialog(
        onDismissRequest = { if (!estado.ocupado) onCancelar() },
        title = { Text(stringResource(R.string.ranking_editar_nombre)) },
        text = { CampoNombre(nombre, { nombre = it }, estado, onCambioTexto) },
        confirmButton = {
            TextButton(onClick = { onGuardar(nombre) }, enabled = !estado.ocupado) {
                Text(stringResource(R.string.accion_guardar))
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar, enabled = !estado.ocupado) {
                Text(stringResource(R.string.accion_cancelar))
            }
        },
    )
}

@Composable
private fun CampoNombre(
    nombre: String,
    onCambio: (String) -> Unit,
    estado: FormularioUiState,
    onCambioTexto: () -> Unit,
) {
    OutlinedTextField(
        value = nombre,
        onValueChange = {
            // Un carácter de más permite que el aviso de «muy largo» llegue a mostrarse.
            onCambio(it.take(LARGO_MAXIMO_NOMBRE_PERFIL + 1))
            onCambioTexto()
        },
        label = { Text(stringResource(R.string.ranking_nombre_campo)) },
        singleLine = true,
        enabled = !estado.ocupado,
        isError = estado.error != null,
        supportingText = estado.error?.let { error -> { Text(stringResource(error)) } },
        modifier = Modifier.fillMaxWidth(),
    )
}

private fun copiarCodigo(contexto: Context, codigo: String) {
    val portapapeles = contexto.getSystemService(ClipboardManager::class.java)
    portapapeles.setPrimaryClip(ClipData.newPlainText("codigo", codigo))
}

private fun compartirCodigo(contexto: Context, codigo: String) {
    val envio = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, contexto.getString(R.string.ranking_compartir_texto, codigo))
    }
    contexto.startActivity(Intent.createChooser(envio, contexto.getString(R.string.ranking_compartir_titulo)))
}
