package com.yunta.app.ui.dashboard

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yunta.app.R
import com.yunta.app.domain.model.ComparacionPeriodos
import com.yunta.app.domain.model.PuntoEvolucion
import com.yunta.app.ui.components.textoMes
import com.yunta.app.ui.theme.YuntaTheme

/** Totales de los últimos periodos y una frase que compara el seleccionado con el anterior. */
@Composable
fun ComparacionPeriodosGrafico(
    totales: List<PuntoEvolucion>,
    comparacion: ComparacionPeriodos,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        Text(
            textoComparacion(comparacion),
            style = MaterialTheme.typography.bodyMedium,
            color = colorComparacion(comparacion),
        )
        GraficoColumnas(
            totalesCentimos = totales.map { it.totalCentimos },
            etiquetas = totales.map { it.hasta.textoMes() },
            modifier = Modifier.padding(top = 12.dp),
        )
    }
}

@Composable
private fun textoComparacion(comparacion: ComparacionPeriodos): String {
    val porcentaje = comparacion.porcentaje
    return when {
        comparacion.diferenciaCentimos == 0L -> stringResource(R.string.dashboard_comparacion_igual)
        porcentaje == null -> stringResource(R.string.dashboard_comparacion_sin_base)
        porcentaje < 0 -> stringResource(R.string.dashboard_comparacion_menos, -porcentaje)
        else -> stringResource(R.string.dashboard_comparacion_mas, porcentaje)
    }
}

/** Gastar menos se muestra en verde y gastar más en rojo. */
@Composable
private fun colorComparacion(comparacion: ComparacionPeriodos) = when {
    comparacion.porcentaje == null -> MaterialTheme.colorScheme.onSurfaceVariant
    comparacion.diferenciaCentimos < 0 -> YuntaTheme.colores.ingreso
    comparacion.diferenciaCentimos > 0 -> YuntaTheme.colores.gasto
    else -> MaterialTheme.colorScheme.onSurfaceVariant
}
