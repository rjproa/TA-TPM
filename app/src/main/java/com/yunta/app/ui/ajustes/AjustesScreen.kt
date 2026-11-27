package com.yunta.app.ui.ajustes

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yunta.app.BuildConfig
import com.yunta.app.R
import com.yunta.app.trabajo.Notificaciones
import com.yunta.app.ui.components.PantallaEnConstruccion
import com.yunta.app.ui.components.aHoraTexto
import com.yunta.app.ui.navigation.DestinoPrincipal

@Composable
fun AjustesScreen(
    onPresupuesto: () -> Unit,
    onCategorias: () -> Unit,
    onRecurrentes: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AjustesViewModel = viewModel(factory = AjustesViewModel.Factory),
) {
    val recordatorio by viewModel.recordatorio.collectAsStateWithLifecycle()
    val contexto = LocalContext.current
    var permisoConcedido by remember { mutableStateOf(Notificaciones.permisoConcedido(contexto)) }
    var eligiendoHora by remember { mutableStateOf(false) }
    val pedirPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        permisoConcedido = it
    }

    // El usuario puede cambiar el permiso desde los ajustes del teléfono y volver.
    LifecycleResumeEffect(Unit) {
        permisoConcedido = Notificaciones.permisoConcedido(contexto)
        onPauseOrDispose {}
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxSize(),
    ) {
        ListItem(
            headlineContent = { Text(stringResource(R.string.ajustes_presupuesto)) },
            supportingContent = { Text(stringResource(R.string.ajustes_presupuesto_detalle)) },
            leadingContent = { Icon(Icons.Filled.Savings, contentDescription = null) },
            trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null) },
            modifier = Modifier.clickable(onClick = onPresupuesto),
        )
        HorizontalDivider()
        ListItem(
            headlineContent = { Text(stringResource(R.string.ajustes_categorias)) },
            supportingContent = { Text(stringResource(R.string.ajustes_categorias_detalle)) },
            leadingContent = { Icon(Icons.Filled.Category, contentDescription = null) },
            trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null) },
            modifier = Modifier.clickable(onClick = onCategorias),
        )
        HorizontalDivider()
        ListItem(
            headlineContent = { Text(stringResource(R.string.ajustes_recurrentes)) },
            supportingContent = { Text(stringResource(R.string.ajustes_recurrentes_detalle)) },
            leadingContent = { Icon(Icons.Filled.EventRepeat, contentDescription = null) },
            trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null) },
            modifier = Modifier.clickable(onClick = onRecurrentes),
        )
        HorizontalDivider()
        ListItem(
            headlineContent = { Text(stringResource(R.string.ajustes_recordatorio)) },
            supportingContent = {
                Text(stringResource(R.string.ajustes_recordatorio_hora, recordatorio.hora.aHoraTexto()))
            },
            leadingContent = { Icon(Icons.Filled.Notifications, contentDescription = null) },
            trailingContent = {
                Switch(
                    checked = recordatorio.activo,
                    onCheckedChange = { activar ->
                        viewModel.cambiarActivo(activar)
                        if (activar && !permisoConcedido && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            pedirPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    },
                )
            },
            modifier = Modifier.clickable { eligiendoHora = true },
        )
        if (recordatorio.activo && !permisoConcedido) {
            Text(
                stringResource(R.string.ajustes_recordatorio_permiso),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
        HorizontalDivider(Modifier.padding(top = 8.dp))
        PantallaEnConstruccion(
            icono = DestinoPrincipal.AJUSTES.icono,
            descripcion = stringResource(R.string.ajustes_descripcion),
            modifier = Modifier.weight(1f),
        )
        // Permite saber qué compilación está instalada en el teléfono.
        Text(
            stringResource(R.string.ajustes_version, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            stringResource(
                R.string.ajustes_compilacion,
                BuildConfig.BUILD_RAMA,
                BuildConfig.BUILD_COMMIT.take(7),
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 16.dp),
        )
    }

    if (eligiendoHora) {
        SelectorHora(
            minutosIniciales = recordatorio.hora,
            onElegida = {
                viewModel.cambiarHora(it)
                eligiendoHora = false
            },
            onCancelar = { eligiendoHora = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorHora(minutosIniciales: Int, onElegida: (Int) -> Unit, onCancelar: () -> Unit) {
    val estado = rememberTimePickerState(
        initialHour = minutosIniciales / 60,
        initialMinute = minutosIniciales % 60,
        is24Hour = true,
    )
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(stringResource(R.string.ajustes_recordatorio_hora_titulo)) },
        text = { TimePicker(state = estado) },
        confirmButton = {
            TextButton(onClick = { onElegida(estado.hour * 60 + estado.minute) }) {
                Text(stringResource(R.string.accion_aceptar))
            }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text(stringResource(R.string.accion_cancelar)) } },
    )
}