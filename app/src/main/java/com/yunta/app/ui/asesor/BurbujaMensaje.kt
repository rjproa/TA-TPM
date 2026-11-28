package com.yunta.app.ui.asesor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yunta.app.R
import com.yunta.app.domain.asesor.model.AutorMensaje
import com.yunta.app.domain.asesor.model.MensajeChat

private val ESQUINA = 18.dp
private val ESQUINA_CHICA = 4.dp

@Composable
fun BurbujaMensaje(mensaje: MensajeChat, modifier: Modifier = Modifier) {
    val deUsuario = mensaje.autor == AutorMensaje.USUARIO
    Burbuja(deUsuario, modifier) {
        Text(mensaje.texto, style = MaterialTheme.typography.bodyLarge)
        if (mensaje.sinIA) {
            Text(
                stringResource(R.string.asesor_sin_ia),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

/** Burbuja de Yunta mientras llega la respuesta. */
@Composable
fun BurbujaEscribiendo(modifier: Modifier = Modifier) {
    Burbuja(deUsuario = false, modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
            Text(stringResource(R.string.asesor_escribiendo), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun Burbuja(deUsuario: Boolean, modifier: Modifier, contenido: @Composable () -> Unit) {
    Row(
        horizontalArrangement = if (deUsuario) Arrangement.End else Arrangement.Start,
        modifier = modifier.fillMaxWidth(),
    ) {
        Surface(
            color = if (deUsuario) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
            contentColor = if (deUsuario) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            shape = RoundedCornerShape(
                topStart = ESQUINA,
                topEnd = ESQUINA,
                bottomStart = if (deUsuario) ESQUINA else ESQUINA_CHICA,
                bottomEnd = if (deUsuario) ESQUINA_CHICA else ESQUINA,
            ),
            modifier = Modifier.widthIn(max = 320.dp),
        ) {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) { contenido() }
        }
    }
}
