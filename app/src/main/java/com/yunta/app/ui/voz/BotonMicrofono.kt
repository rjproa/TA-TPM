package com.yunta.app.ui.voz

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.yunta.app.R

private tailrec fun Context.buscarActividad(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.buscarActividad()
    else -> null
}

/**
 * Micrófono del chat. Pide el permiso la primera vez; si lo niegan, avisa con [onPermisoDenegado]
 * (con `permanente` en verdadero cuando solo se puede activar desde los ajustes del teléfono).
 */
@Composable
fun BotonMicrofono(
    escuchando: Boolean,
    onIniciar: () -> Unit,
    onDetener: () -> Unit,
    onPermisoDenegado: (permanente: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val contexto = LocalContext.current
    val lanzador = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        if (concedido) {
            onIniciar()
        } else {
            val actividad = contexto.buscarActividad()
            val sePuedeVolverAPedir = actividad != null &&
                ActivityCompat.shouldShowRequestPermissionRationale(
                    actividad, Manifest.permission.RECORD_AUDIO,
                )
            onPermisoDenegado(!sePuedeVolverAPedir)
        }
    }

    IconButton(
        onClick = {
            val concedido = ContextCompat.checkSelfPermission(contexto, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
            when {
                escuchando -> onDetener()
                concedido -> onIniciar()
                else -> lanzador.launch(Manifest.permission.RECORD_AUDIO)
            }
        },
        enabled = enabled || escuchando,
        colors = if (escuchando) {
            IconButtonDefaults.iconButtonColors(
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
            )
        } else {
            IconButtonDefaults.iconButtonColors()
        },
        modifier = modifier,
    ) {
        if (escuchando) {
            Icon(Icons.Filled.Stop, contentDescription = stringResource(R.string.voz_detener))
        } else {
            Icon(Icons.Filled.Mic, contentDescription = stringResource(R.string.voz_hablar))
        }
    }
}
