package com.yunta.app.ui.cuenta

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yunta.app.R
import com.yunta.app.ui.components.BotonPrimario

@Composable
fun LoginScreen(
    viewModel: CuentaViewModel,
    onRegistro: () -> Unit,
    onRecuperar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    var correo by rememberSaveable { mutableStateOf("") }
    var clave by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(Unit) { viewModel.limpiarEstado() }

    val habilitado = !estado.cargando
    PantallaCuenta(
        titulo = stringResource(R.string.cuenta_login_titulo),
        descripcion = stringResource(R.string.cuenta_login_descripcion),
        modifier = modifier,
    ) {
        if (!viewModel.firebaseConfigurado) {
            Text(
                stringResource(R.string.cuenta_firebase_falta),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 16.dp),
            )
        }
        CampoCorreo(correo, { correo = it }, habilitado, ultimo = false)
        Spacer(Modifier.height(12.dp))
        CampoClave(clave, { clave = it }, stringResource(R.string.cuenta_clave), habilitado)
        EstadoFormulario(estado)
        BotonPrimario(
            texto = stringResource(R.string.cuenta_entrar),
            onClick = { viewModel.iniciarSesion(correo, clave) },
            habilitado = habilitado && viewModel.firebaseConfigurado,
            modifier = Modifier.padding(top = 24.dp),
        )
        TextButton(onClick = onRecuperar, enabled = habilitado, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.cuenta_olvide))
        }
        TextButton(onClick = onRegistro, enabled = habilitado, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.cuenta_ir_registro))
        }
    }
}
