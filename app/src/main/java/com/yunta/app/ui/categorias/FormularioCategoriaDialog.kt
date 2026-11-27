package com.yunta.app.ui.categorias

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.yunta.app.R
import com.yunta.app.domain.ErrorNombreCategoria
import com.yunta.app.domain.LARGO_MAXIMO_NOMBRE_CATEGORIA
import com.yunta.app.domain.model.GrupoPresupuesto
import com.yunta.app.domain.model.TipoMovimiento

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FormularioCategoriaDialog(
    edicion: CategoriaEnEdicion,
    onNombre: (String) -> Unit,
    onTipo: (TipoMovimiento) -> Unit,
    onGrupo: (GrupoPresupuesto) -> Unit,
    onVisible: (Boolean) -> Unit,
    onGuardar: () -> Unit,
    onCancelar: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(stringResource(if (edicion.esNueva) R.string.categorias_nueva else R.string.categorias_editar)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = edicion.nombre,
                    onValueChange = onNombre,
                    label = { Text(stringResource(R.string.categorias_nombre)) },
                    singleLine = true,
                    isError = edicion.errores.nombre != null,
                    supportingText = edicion.errores.nombre?.let { error -> { Text(textoError(error)) } },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.fillMaxWidth(),
                )

                // El tipo solo se elige al crear: cambiarlo después dejaría movimientos en el tipo equivocado.
                if (edicion.esNueva) {
                    Text(stringResource(R.string.categorias_tipo), style = MaterialTheme.typography.titleSmall)
                    val tipos = listOf(
                        TipoMovimiento.GASTO to R.string.formulario_tipo_gasto,
                        TipoMovimiento.INGRESO to R.string.formulario_tipo_ingreso,
                    )
                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                        tipos.forEachIndexed { indice, (tipo, etiqueta) ->
                            SegmentedButton(
                                selected = edicion.tipo == tipo,
                                onClick = { onTipo(tipo) },
                                shape = SegmentedButtonDefaults.itemShape(indice, tipos.size),
                            ) { Text(stringResource(etiqueta)) }
                        }
                    }
                }

                if (edicion.tipo == TipoMovimiento.GASTO) {
                    Text(stringResource(R.string.categorias_grupo), style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GrupoPresupuesto.entries.forEach { grupo ->
                            FilterChip(
                                selected = edicion.grupo == grupo,
                                onClick = { onGrupo(grupo) },
                                label = { Text(stringResource(grupo.etiqueta())) },
                            )
                        }
                    }
                    if (edicion.errores.faltaGrupo) {
                        Text(
                            stringResource(R.string.error_grupo),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.categorias_visible), modifier = Modifier.weight(1f))
                    Switch(checked = edicion.visible, onCheckedChange = onVisible)
                }
            }
        },
        confirmButton = { TextButton(onClick = onGuardar) { Text(stringResource(R.string.accion_guardar)) } },
        dismissButton = { TextButton(onClick = onCancelar) { Text(stringResource(R.string.accion_cancelar)) } },
    )
}

@Composable
private fun textoError(error: ErrorNombreCategoria): String = when (error) {
    ErrorNombreCategoria.VACIO -> stringResource(R.string.error_nombre_vacio)
    ErrorNombreCategoria.MUY_LARGO -> pluralStringResource(
        R.plurals.error_nombre_largo,
        LARGO_MAXIMO_NOMBRE_CATEGORIA,
        LARGO_MAXIMO_NOMBRE_CATEGORIA,
    )
    ErrorNombreCategoria.REPETIDO -> stringResource(R.string.error_nombre_repetido)
}

fun GrupoPresupuesto.etiqueta(): Int = when (this) {
    GrupoPresupuesto.NECESIDAD -> R.string.grupo_necesidad
    GrupoPresupuesto.GUSTO -> R.string.grupo_gusto
    GrupoPresupuesto.AHORRO -> R.string.grupo_ahorro
}
