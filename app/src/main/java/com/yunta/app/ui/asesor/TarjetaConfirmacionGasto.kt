package com.yunta.app.ui.asesor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yunta.app.R
import com.yunta.app.domain.aSoles
import com.yunta.app.domain.model.Categoria
import com.yunta.app.domain.model.MedioPago
import com.yunta.app.ui.components.SelectorCategoria
import com.yunta.app.ui.components.SelectorFecha
import com.yunta.app.ui.components.etiqueta
import java.time.LocalDate

/** Muestra el gasto que Yunta entendió; solo se guarda cuando el usuario lo confirma. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TarjetaConfirmacionGasto(
    gasto: GastoPendiente,
    categorias: List<Categoria>,
    onCategoria: (Categoria) -> Unit,
    onFecha: (LocalDate) -> Unit,
    onMedioPago: (MedioPago) -> Unit,
    onGuardar: () -> Unit,
    onCancelar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.asesor_tarjeta_titulo), style = MaterialTheme.typography.titleSmall)
            Text(gasto.montoCentimos.aSoles(), style = MaterialTheme.typography.headlineMedium)
            SelectorCategoria(
                categorias = categorias,
                seleccionada = gasto.categoria,
                onSeleccionada = onCategoria,
                error = if (gasto.categoria == null) stringResource(R.string.asesor_tarjeta_elegir_categoria) else null,
            )
            SelectorFecha(fecha = gasto.fecha, onFechaElegida = onFecha)
            Column {
                Text(stringResource(R.string.formulario_medio_pago), style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MedioPago.entries.forEach { medio ->
                        FilterChip(
                            selected = medio == gasto.medioPago,
                            onClick = { onMedioPago(medio) },
                            label = { Text(stringResource(medio.etiqueta())) },
                        )
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onCancelar, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.accion_cancelar))
                }
                Button(onClick = onGuardar, enabled = gasto.categoria != null, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.accion_guardar))
                }
            }
        }
    }
}
