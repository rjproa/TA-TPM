package com.yunta.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yunta.app.R
import com.yunta.app.domain.model.Racha
import com.yunta.app.ui.theme.YuntaTheme

@Composable
fun TarjetaRacha(
    racha: Racha,
    hoyRegistrado: Boolean,
    onHoyNoGaste: () -> Unit,
    onVerRanking: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onVerRanking,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(16.dp)) {
            Icon(
                Icons.Filled.LocalFireDepartment,
                contentDescription = null,
                tint = YuntaTheme.colores.advertencia,
                modifier = Modifier.size(36.dp),
            )
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(
                    pluralStringResource(R.plurals.racha_actual, racha.actual, racha.actual),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    pluralStringResource(R.plurals.racha_mejor, racha.mejor, racha.mejor),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    stringResource(R.string.racha_ver_ranking),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            if (!hoyRegistrado) {
                FilledTonalButton(onClick = onHoyNoGaste) { Text(stringResource(R.string.racha_hoy_no_gaste)) }
            }
        }
    }
}