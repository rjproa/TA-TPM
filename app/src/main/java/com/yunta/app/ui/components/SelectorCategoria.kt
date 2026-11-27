package com.yunta.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yunta.app.R
import com.yunta.app.domain.model.Categoria

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SelectorCategoria(
    categorias: List<Categoria>,
    seleccionada: Categoria?,
    onSeleccionada: (Categoria) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
) {
    Column(modifier) {
        Text(stringResource(R.string.formulario_categoria), style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            categorias.forEach { categoria ->
                FilterChip(
                    selected = categoria.id == seleccionada?.id,
                    onClick = { onSeleccionada(categoria) },
                    label = { Text(categoria.nombre) },
                )
            }
        }
        error?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
    }
}
