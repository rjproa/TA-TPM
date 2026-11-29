package com.yunta.app.ui.categorias

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yunta.app.R
import com.yunta.app.domain.model.Categoria
import com.yunta.app.ui.components.EstadoVacio
import com.yunta.app.ui.components.descripcionAccesible
import com.yunta.app.ui.components.etiqueta

@Composable
fun CategoriasScreen(
    onMensaje: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CategoriasViewModel = viewModel(factory = CategoriasViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.mensaje) {
        uiState.mensaje?.let {
            onMensaje(it)
            viewModel.mensajeMostrado()
        }
    }

    Box(modifier.fillMaxSize()) {
        LazyColumn(contentPadding = PaddingValues(bottom = 96.dp), modifier = Modifier.fillMaxSize()) {
            item {
                Text(
                    stringResource(R.string.categorias_descripcion),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                )
            }
            if (uiState.gastos.isEmpty() && uiState.ingresos.isEmpty()) {
                item {
                    EstadoVacio(
                        icono = Icons.Filled.Category,
                        titulo = stringResource(R.string.categorias_vacio_titulo),
                        mensaje = stringResource(R.string.categorias_vacio),
                    )
                }
            }
            seccion(R.string.categorias_gastos, uiState.gastos, viewModel)
            seccion(R.string.categorias_ingresos, uiState.ingresos, viewModel)
        }

        val descripcionNueva = stringResource(R.string.categorias_nueva)
        ExtendedFloatingActionButton(
            onClick = viewModel::nueva,
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text(descripcionNueva) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .descripcionAccesible(descripcionNueva),
        )
    }

    uiState.edicion?.let { edicion ->
        FormularioCategoriaDialog(
            edicion = edicion,
            onNombre = viewModel::onNombre,
            onTipo = viewModel::onTipo,
            onGrupo = viewModel::onGrupo,
            onVisible = viewModel::onVisible,
            onGuardar = viewModel::guardar,
            onCancelar = viewModel::cancelar,
        )
    }
}

private fun LazyListScope.seccion(titulo: Int, categorias: List<Categoria>, viewModel: CategoriasViewModel) {
    item(key = "titulo-$titulo") {
        Text(
            stringResource(titulo),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp),
        )
    }
    items(categorias, key = { it.id }) { categoria ->
        val detalle = buildList {
            categoria.grupo?.let { add(stringResource(it.etiqueta())) }
            if (!categoria.visible) add(stringResource(R.string.categorias_oculta))
        }.joinToString(" · ")
        ListItem(
            headlineContent = {
                Text(categoria.nombre, modifier = if (categoria.visible) Modifier else Modifier.alpha(0.5f))
            },
            supportingContent = if (detalle.isNotEmpty()) ({ Text(detalle) }) else null,
            trailingContent = {
                Switch(checked = categoria.visible, onCheckedChange = { viewModel.alternarVisible(categoria) })
            },
            modifier = Modifier.clickable { viewModel.editar(categoria) },
        )
    }
}
