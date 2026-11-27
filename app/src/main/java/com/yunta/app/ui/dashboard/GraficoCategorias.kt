package com.yunta.app.ui.dashboard

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yunta.app.R
import com.yunta.app.domain.aSoles
import com.yunta.app.domain.model.GastoPorCategoria

/** Una barra horizontal por categoría, de mayor a menor gasto. */
@Composable
fun GraficoCategorias(
    categorias: List<GastoPorCategoria>,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        categorias.forEach { categoria ->
            Column(Modifier.padding(vertical = 6.dp)) {
                Row(Modifier.fillMaxWidth()) {
                    Text(
                        categoria.nombre,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        stringResource(
                            R.string.dashboard_monto_porcentaje,
                            categoria.totalCentimos.aSoles(),
                            categoria.porcentaje,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                LinearProgressIndicator(
                    progress = { categoria.porcentaje / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                )
            }
        }
    }
}
