package com.yunta.app.ui.dashboard

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.Zoom
import com.patrykandpatrick.vico.compose.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.compose.cartesian.data.columnModel
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberColumnCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoScrollState
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoZoomState
import com.patrykandpatrick.vico.compose.common.ProvideVicoTheme
import com.patrykandpatrick.vico.compose.common.data.ExtraStore
import com.patrykandpatrick.vico.compose.m3.common.rememberM3VicoTheme
import com.yunta.app.R
import com.yunta.app.domain.model.PuntoEvolucion
import com.yunta.app.ui.components.textoCorto

private val ClaveEtiquetas = ExtraStore.Key<List<String>>()

/** Gasto por día o por semana del periodo, con un selector para cambiar de vista. */
@Composable
fun GraficoEvolucion(
    puntos: List<PuntoEvolucion>,
    modo: ModoEvolucion,
    onModoCambiado: (ModoEvolucion) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        val modos = listOf(
            ModoEvolucion.DIA to R.string.dashboard_por_dia,
            ModoEvolucion.SEMANA to R.string.dashboard_por_semana,
        )
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            modos.forEachIndexed { indice, (opcion, etiqueta) ->
                SegmentedButton(
                    selected = modo == opcion,
                    onClick = { onModoCambiado(opcion) },
                    shape = SegmentedButtonDefaults.itemShape(indice, modos.size),
                ) {
                    Text(stringResource(etiqueta))
                }
            }
        }
        val porDia = modo == ModoEvolucion.DIA
        GraficoColumnas(
            totalesCentimos = puntos.map { it.totalCentimos },
            etiquetas = puntos.map { if (porDia) it.desde.dayOfMonth.toString() else it.desde.textoCorto() },
            separacionEtiquetas = if (porDia) 5 else 1,
            modifier = Modifier.padding(top = 12.dp),
        )
    }
}

/**
 * Columnas con un valor por punto; las comparte la evolución y la comparación de periodos.
 * Los montos llegan en céntimos y el eje los muestra en soles enteros.
 */
@Composable
fun GraficoColumnas(
    totalesCentimos: List<Long>,
    etiquetas: List<String>,
    modifier: Modifier = Modifier,
    separacionEtiquetas: Int = 1,
) {
    val productor = remember { CartesianChartModelProducer() }
    // Las etiquetas viajan en el modelo para que siempre coincidan con los valores que se dibujan.
    LaunchedEffect(totalesCentimos, etiquetas) {
        productor.runTransaction {
            columnModel { series(totalesCentimos.map { it / 100.0 }) }
            extras { it[ClaveEtiquetas] = etiquetas }
        }
    }

    val recursos = LocalResources.current
    val formatoEjeX = remember {
        CartesianValueFormatter { contexto, valor, _ ->
            val indice = valor.toInt()
            // Vico no admite etiquetas vacías, así que si falta una se muestra su posición.
            contexto.model.extraStore.getOrNull(ClaveEtiquetas)?.getOrNull(indice)
                ?.takeIf { it.isNotBlank() }
                ?: (indice + 1).toString()
        }
    }
    val formatoEjeY = remember {
        CartesianValueFormatter { _, valor, _ -> recursos.getString(R.string.dashboard_eje_monto, valor.toInt()) }
    }

    ProvideVicoTheme(rememberM3VicoTheme()) {
        CartesianChartHost(
            chart = rememberCartesianChart(
                rememberColumnCartesianLayer(),
                startAxis = VerticalAxis.rememberStart(valueFormatter = formatoEjeY),
                bottomAxis = HorizontalAxis.rememberBottom(
                    valueFormatter = formatoEjeX,
                    itemPlacer = remember(separacionEtiquetas) {
                        HorizontalAxis.ItemPlacer.aligned(spacing = { separacionEtiquetas })
                    },
                ),
            ),
            modelProducer = productor,
            scrollState = rememberVicoScrollState(scrollEnabled = false),
            zoomState = rememberVicoZoomState(zoomEnabled = false, initialZoom = Zoom.Content),
            modifier = modifier
                .fillMaxWidth()
                .height(220.dp),
        )
    }
}
