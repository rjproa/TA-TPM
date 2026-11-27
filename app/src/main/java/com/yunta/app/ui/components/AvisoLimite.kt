package com.yunta.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yunta.app.R
import com.yunta.app.domain.EstadoGrupo
import com.yunta.app.domain.NivelAlerta
import com.yunta.app.domain.aSoles

/** Aviso dentro de la app para un grupo que llegó al 80 % o al 100 %. */
@Composable
fun AvisoLimite(estado: EstadoGrupo, modifier: Modifier = Modifier) {
    val color = estado.colorEstado()
    val nombre = stringResource(estado.grupo.etiquetaPresupuesto())
    Card(
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.15f).compositeOver(MaterialTheme.colorScheme.surface),
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(16.dp)) {
            Icon(Icons.Filled.Warning, contentDescription = null, tint = color)
            Column(Modifier.padding(start = 12.dp)) {
                if (estado.alerta == NivelAlerta.CERCA) {
                    Text(
                        stringResource(
                            R.string.aviso_cerca,
                            estado.porcentajeUsado,
                            nombre,
                            estado.disponibleCentimos.aSoles(),
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                } else {
                    Text(
                        stringResource(R.string.aviso_agotado, nombre),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    if (estado.disponibleCentimos < 0) {
                        Text(
                            stringResource(R.string.barra_pasaste, (-estado.disponibleCentimos).aSoles()),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }
    }
}