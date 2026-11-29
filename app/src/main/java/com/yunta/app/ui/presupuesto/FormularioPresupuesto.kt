package com.yunta.app.ui.presupuesto

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.yunta.app.R
import com.yunta.app.domain.ErrorPorcentajes
import com.yunta.app.domain.aSoles
import com.yunta.app.ui.components.CampoMonto
import com.yunta.app.ui.components.etiquetaPresupuesto

@Composable
fun FormularioPresupuesto(
    estado: PresupuestoUiState,
    onIngreso: (String) -> Unit,
    onDia: (String) -> Unit,
    onNecesidades: (String) -> Unit,
    onGustos: (String) -> Unit,
    onAhorro: (String) -> Unit,
    onUsarPorDefecto: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = modifier) {
        CampoMonto(
            valor = estado.ingresoTexto,
            onValorCambiado = onIngreso,
            etiqueta = stringResource(R.string.presupuesto_ingreso),
            error = estado.errorIngreso?.let { stringResource(it) },
        )

        OutlinedTextField(
            value = estado.diaTexto,
            onValueChange = onDia,
            label = { Text(stringResource(R.string.presupuesto_dia_cobro)) },
            singleLine = true,
            isError = estado.errorDia != null,
            supportingText = {
                Text(stringResource(estado.errorDia ?: R.string.presupuesto_dia_cobro_ayuda))
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth(),
        )

        Column {
            Text(stringResource(R.string.presupuesto_porcentajes), style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                CampoPorcentaje(R.string.presupuesto_necesidades, estado.necesidadesTexto, onNecesidades, Modifier.weight(1f))
                CampoPorcentaje(R.string.presupuesto_gustos, estado.gustosTexto, onGustos, Modifier.weight(1f))
                CampoPorcentaje(R.string.grupo_ahorro, estado.ahorroTexto, onAhorro, Modifier.weight(1f))
            }
            val error = estado.errorPorcentajes
            Text(
                text = when (error) {
                    ErrorPorcentajes.FUERA_DE_RANGO -> stringResource(R.string.error_porcentaje_rango)
                    ErrorPorcentajes.NO_SUMAN_100 ->
                        stringResource(R.string.presupuesto_suma, estado.sumaPorcentajes) + ". " +
                            stringResource(R.string.error_porcentaje_suma)
                    null -> stringResource(R.string.presupuesto_suma, estado.sumaPorcentajes)
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (error != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp),
            )
            TextButton(onClick = onUsarPorDefecto) { Text(stringResource(R.string.presupuesto_usar_defecto)) }
        }

        estado.vistaPrevia?.let { reparto ->
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.presupuesto_vista_previa), style = MaterialTheme.typography.titleSmall)
                reparto.forEach { (grupo, centimos) ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(grupo.etiquetaPresupuesto()), modifier = Modifier.weight(1f))
                        Text(centimos.aSoles(), style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun CampoPorcentaje(
    etiqueta: Int,
    valor: String,
    onValorCambiado: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValorCambiado,
        label = { Text(stringResource(etiqueta), maxLines = 1) },
        suffix = { Text(stringResource(R.string.porcentaje_sufijo)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
        modifier = modifier,
    )
}