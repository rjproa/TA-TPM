package com.yunta.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.yunta.app.ui.cuenta.CuentaViewModel
import com.yunta.app.ui.cuenta.LoginScreen
import com.yunta.app.ui.cuenta.RecuperarScreen
import com.yunta.app.ui.cuenta.RegistroScreen

/** Lo único que se ve sin sesión. Al iniciarla, [YuntaRaiz] cambia a la app. */
@Composable
fun FlujoCuenta(viewModel: CuentaViewModel, modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = RutasCuenta.LOGIN, modifier = modifier) {
        composable(RutasCuenta.LOGIN) {
            LoginScreen(
                viewModel = viewModel,
                onRegistro = { navController.navigate(RutasCuenta.REGISTRO) },
                onRecuperar = { navController.navigate(RutasCuenta.RECUPERAR) },
            )
        }
        composable(RutasCuenta.REGISTRO) {
            RegistroScreen(viewModel = viewModel, onIniciarSesion = { navController.popBackStack() })
        }
        composable(RutasCuenta.RECUPERAR) {
            RecuperarScreen(viewModel = viewModel, onVolver = { navController.popBackStack() })
        }
    }
}
