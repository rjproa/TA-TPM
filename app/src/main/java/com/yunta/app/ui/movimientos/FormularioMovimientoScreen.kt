package com.yunta.app.ui.movimientos

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yunta.app.R
import com.yunta.app.domain.aSoles
import com.yunta.app.domain.model.MedioPago
import com.yunta.app.domain.model.TipoMovimiento
import com.yunta.app.domain.parsearMonto
import com.yunta.app.ui.components.BotonPrimario
import com.yunta.app.ui.components.CampoMonto
import com.yunta.app.ui.components.DialogoConfirmacion
import com.yunta.app.ui.components.SelectorCategoria
import com.yunta.app.ui.components.SelectorFecha
import com.yunta.app.ui.components.etiqueta
import com.yunta.app.ui.components.textoDia

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FormularioMovimientoScreen(
    onTerminado: (mensaje: Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FormularioMovimientoViewModel = viewModel(factory = FormularioMovimientoViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val contexto = LocalContext.current
    val pedirPermisoUbicacion = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { concedido ->
        if (concedido) viewModel.onGuardarUbicacionCambiado(true) else viewModel.onPermisoUbicacionDenegado()
    }
    val alCambiarUbicacion: (Boolean) -> Unit = { activo ->
        val tienePermiso = ContextCompat.checkSelfPermission(
            contexto,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        when {
            !activo || tienePermiso || uiState.ubicacionGuardada != null ->
                viewModel.onGuardarUbicacionCambiado(activo)
            else -> pedirPermisoUbicacion.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

    LaunchedEffect(uiState.resultado) {
        uiState.resultado?.let(onTerminado)
    }

    if (uiState.cargando) {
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
        val tipos = listOf(
            TipoMovimiento.GASTO to R.string.formulario_tipo_gasto,
            TipoMovimiento.INGRESO to R.string.formulario_tipo_ingreso,
        )
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            tipos.forEachIndexed { indice, (tipo, etiqueta) ->
                SegmentedButton(
                    selected = uiState.tipo == tipo,
                    onClick = { viewModel.onTipoCambiado(tipo) },
                    shape = SegmentedButtonDefaults.itemShape(indice, tipos.size),
                ) {
                    Text(stringResource(etiqueta))
                }
            }
        }

        CampoMonto(
            valor = uiState.montoTexto,
            onValorCambiado = viewModel::onMontoCambiado,
            error = uiState.errorMonto?.let { stringResource(it) },
        )

        SelectorFecha(fecha = uiState.fecha, onFechaElegida = viewModel::onFechaCambiada)

        SelectorCategoria(
            categorias = uiState.categorias,
            seleccionada = uiState.categoriaSeleccionada,
            onSeleccionada = viewModel::onCategoriaSeleccionada,
            error = uiState.errorCategoria?.let { stringResource(it) },
        )

        Column {
            Text(
                stringResource(R.string.formulario_medio_pago),
                style = MaterialTheme.typography.titleSmall,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MedioPago.entries.forEach { medio ->
                    FilterChip(
                        selected = medio == uiState.medioPago,
                        onClick = { viewModel.onMedioPagoCambiado(medio) },
                        label = { Text(stringResource(medio.etiqueta())) },
                    )
                }
            }
        }

        OutlinedTextField(
            value = uiState.nota,
            onValueChange = viewModel::onNotaCambiada,
            label = { Text(stringResource(R.string.formulario_nota)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        if (uiState.tipo == TipoMovimiento.GASTO) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.toggleable(
                        value = uiState.guardarUbicacion,
                        role = Role.Switch,
                        onValueChange = alCambiarUbicacion,
                    ),
                ) {
                    Text(
                        stringResource(R.string.formulario_guardar_ubicacion),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(checked = uiState.guardarUbicacion, onCheckedChange = null)
                }
                if (uiState.permisoUbicacionDenegado) {
                    Text(
                        stringResource(R.string.formulario_ubicacion_denegada),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }

        BotonPrimario(
            texto = stringResource(R.string.formulario_guardar),
            onClick = viewModel::guardar,
            habilitado = !uiState.guardando,
        )

        if (uiState.editando) {
            OutlinedButton(
                onClick = viewModel::pedirEliminacion,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Filled.Delete, contentDescription = null)
                Text("  " + stringResource(R.string.formulario_eliminar))
            }
        }
    }

    if (uiState.confirmandoEliminacion) {
        val monto = parsearMonto(uiState.montoTexto)?.aSoles() ?: uiState.montoTexto
        DialogoConfirmacion(
            titulo = stringResource(R.string.eliminar_titulo),
            mensaje = stringResource(R.string.eliminar_mensaje, monto, textoDia(uiState.fecha).lowercase()),
            textoConfirmar = stringResource(R.string.accion_eliminar),
            onConfirmar = viewModel::eliminar,
            onCancelar = viewModel::cancelarEliminacion,
        )
    }
}
