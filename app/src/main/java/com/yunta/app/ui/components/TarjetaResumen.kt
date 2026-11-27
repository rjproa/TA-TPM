package com.yunta.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yunta.app.R
import com.yunta.app.domain.EstadoPresupuesto
import com.yunta.app.domain.aSoles
import com.yunta.app.ui.theme.YuntaTheme

@Composable
fun TarjetaResumen(
    estado: EstadoPresupuesto,
    diasRestantes: Int,
    modifier: Modifier = Modifier,
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                stringResource(R.string.inicio_disponible_periodo),
                style = MaterialTheme.typography.labelLarge,
            )
            Text(
                estado.disponibleCentimos.aSoles(),
                style = MaterialTheme.typography.displaySmall,
                color = if (estado.disponibleCentimos < 0) YuntaTheme.colores.gasto else Color.Unspecified,
            )
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth()) {
                Text(
                    stringResource(R.string.inicio_presupuesto, estado.ingresoMensualCentimos.aSoles()),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    stringResource(R.string.inicio_gastado, estado.gastadoTotalCentimos.aSoles()),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(
                    R.string.inicio_periodo,
                    estado.periodo.desde.textoCorto(),
                    estado.periodo.hasta.textoCorto(),
                ) + " · " + pluralStringResource(R.plurals.inicio_quedan_dias, diasRestantes, diasRestantes),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}