package com.yunta.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yunta.app.R
import com.yunta.app.ui.bienvenida.BienvenidaScreen
import com.yunta.app.ui.components.describirRespaldo
import com.yunta.app.ui.components.describirRespaldoEnFrase
import com.yunta.app.ui.cuenta.CuentaViewModel
import com.yunta.app.ui.cuenta.EstadoSesion
import com.yunta.app.ui.navigation.FlujoCuenta

/** Sin sesión solo se ve el acceso; con sesión, la bienvenida o la app según haya presupuesto. */
@Composable
fun YuntaRaiz(cuenta: CuentaViewModel = viewModel(factory = CuentaViewModel.Factory)) {
    val sesion by cuenta.sesion.collectAsStateWithLifecycle()
    when (sesion) {
        EstadoSesion.Cargando -> PantallaVacia()
        EstadoSesion.SinSesion -> FlujoCuenta(cuenta)
        is EstadoSesion.ConSesion -> AppConSesion()
    }
}

@Composable
private fun PantallaVacia() {
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
}

/** Elige entre la bienvenida y la app según haya o no un presupuesto configurado. */
@Composable
private fun AppConSesion(
    viewModel: ArranqueViewModel = viewModel(factory = ArranqueViewModel.Factory),
    oferta: OfertaRestauracionViewModel = viewModel(factory = OfertaRestauracionViewModel.Factory),
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    when (estado) {
        EstadoArranque.CARGANDO -> PantallaVacia()
        EstadoArranque.SIN_CONFIGURAR -> BienvenidaScreen()
        EstadoArranque.LISTO -> YuntaApp()
    }

    val propuesta by oferta.oferta.collectAsStateWithLifecycle()
    propuesta?.let { datos ->
        AlertDialog(
            onDismissRequest = { if (!datos.restaurando) oferta.ahoraNo() },
            title = { Text(stringResource(R.string.oferta_titulo)) },
            text = {
                if (datos.restaurando) {
                    CircularProgressIndicator()
                } else {
                    Text(
                        stringResource(
                            R.string.oferta_mensaje,
                            describirRespaldoEnFrase(describirRespaldo(datos.instante)),
                        ),
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = oferta::restaurar, enabled = !datos.restaurando) {
                    Text(stringResource(R.string.respaldo_restaurar))
                }
            },
            dismissButton = {
                TextButton(onClick = oferta::ahoraNo, enabled = !datos.restaurando) {
                    Text(stringResource(R.string.oferta_ahora_no))
                }
            },
        )
    }
}
