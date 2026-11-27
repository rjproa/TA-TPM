package com.yunta.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yunta.app.R
import com.yunta.app.domain.EstadoGrupo
import com.yunta.app.domain.NivelAlerta
import com.yunta.app.domain.aSoles
import com.yunta.app.domain.model.GrupoPresupuesto
import com.yunta.app.ui.theme.YuntaTheme

/** Color que comunica el estado del grupo; lo comparten la barra y el aviso. */
@Composable
fun EstadoGrupo.colorEstado(): Color = when {
    grupo == GrupoPresupuesto.AHORRO -> YuntaTheme.colores.ingreso
    alerta == NivelAlerta.CERCA -> YuntaTheme.colores.advertencia
    alerta == NivelAlerta.AGOTADO -> YuntaTheme.colores.gasto
    else -> MaterialTheme.colorScheme.primary
}

@Composable
fun BarraGrupo(estado: EstadoGrupo, modifier: Modifier = Modifier) {
    val color = estado.colorEstado()
    val progreso = if (estado.asignadoCentimos > 0) {
        (estado.gastadoCentimos.toFloat() / estado.asignadoCentimos).coerceIn(0f, 1f)
    } else {
        0f
    }
    Column(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth()) {
            Text(
                stringResource(estado.grupo.etiquetaPresupuesto()),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f),
            )
            Text(
                stringResource(
                    R.string.barra_de,
                    estado.gastadoCentimos.aSoles(),
                    estado.asignadoCentimos.aSoles(),
                ),
                style = MaterialTheme.typography.bodySmall,
            )
        }
        LinearProgressIndicator(
            progress = { progreso },
            color = color,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
        )
        Text(
            textoDisponible(estado),
            style = MaterialTheme.typography.bodySmall,
            color = if (estado.disponibleCentimos < 0 && estado.grupo != GrupoPresupuesto.AHORRO) color else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun textoDisponible(estado: EstadoGrupo): String = when {
    estado.grupo == GrupoPresupuesto.AHORRO ->
        if (estado.porcentajeUsado >= 100) {
            stringResource(R.string.barra_meta_cumplida)
        } else {
            stringResource(R.string.barra_ahorrado, estado.gastadoCentimos.aSoles(), estado.asignadoCentimos.aSoles())
        }
    estado.disponibleCentimos < 0 -> stringResource(R.string.barra_pasaste, (-estado.disponibleCentimos).aSoles())
    else -> stringResource(R.string.barra_quedan, estado.disponibleCentimos.aSoles())
}