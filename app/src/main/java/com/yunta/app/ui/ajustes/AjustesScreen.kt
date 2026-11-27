package com.yunta.app.ui.ajustes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yunta.app.BuildConfig
import com.yunta.app.R
import com.yunta.app.ui.components.PantallaEnConstruccion
import com.yunta.app.ui.navigation.DestinoPrincipal

@Composable
fun AjustesScreen(onPresupuesto: () -> Unit, onCategorias: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxSize(),
    ) {
        ListItem(
            headlineContent = { Text(stringResource(R.string.ajustes_presupuesto)) },
            supportingContent = { Text(stringResource(R.string.ajustes_presupuesto_detalle)) },
            leadingContent = { Icon(Icons.Filled.Savings, contentDescription = null) },
            trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null) },
            modifier = Modifier.clickable(onClick = onPresupuesto),
        )
        HorizontalDivider()
        ListItem(
            headlineContent = { Text(stringResource(R.string.ajustes_categorias)) },
            supportingContent = { Text(stringResource(R.string.ajustes_categorias_detalle)) },
            leadingContent = { Icon(Icons.Filled.Category, contentDescription = null) },
            trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null) },
            modifier = Modifier.clickable(onClick = onCategorias),
        )
        HorizontalDivider()
        PantallaEnConstruccion(
            icono = DestinoPrincipal.AJUSTES.icono,
            descripcion = stringResource(R.string.ajustes_descripcion),
            modifier = Modifier.weight(1f),
        )
        // Permite saber qué compilación está instalada en el teléfono.
        Text(
            stringResource(R.string.ajustes_version, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            stringResource(
                R.string.ajustes_compilacion,
                BuildConfig.BUILD_RAMA,
                BuildConfig.BUILD_COMMIT.take(7),
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 16.dp),
        )
    }
}
