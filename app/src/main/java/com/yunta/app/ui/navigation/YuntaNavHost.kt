package com.yunta.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.yunta.app.ui.ajustes.AjustesScreen
import com.yunta.app.ui.amigos.RankingScreen
import com.yunta.app.ui.asesor.AsesorScreen
import com.yunta.app.ui.categorias.CategoriasScreen
import com.yunta.app.ui.dashboard.DashboardScreen
import com.yunta.app.ui.historial.HistorialScreen
import com.yunta.app.ui.inicio.InicioScreen
import com.yunta.app.ui.mapa.MapaGastosScreen
import com.yunta.app.ui.movimientos.FormularioMovimientoScreen
import com.yunta.app.ui.presupuesto.PresupuestoScreen
import com.yunta.app.ui.recurrentes.RecurrentesScreen

@Composable
fun YuntaNavHost(
    navController: NavHostController,
    /** Cierra la pantalla actual y muestra el mensaje indicado. */
    onTerminado: (mensaje: Int) -> Unit,
    onMensaje: (mensaje: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val editar: (Long) -> Unit = { id -> navController.navigate(Rutas.editarMovimiento(id)) }

    NavHost(
        navController = navController,
        startDestination = DestinoPrincipal.INICIO.ruta,
        modifier = modifier,
    ) {
        composable(DestinoPrincipal.INICIO.ruta) { InicioScreen(
                onMovimientoSeleccionado = editar,
                onVerRanking = { navController.navigate(Rutas.RANKING) },
            ) }
        composable(DestinoPrincipal.HISTORIAL.ruta) { HistorialScreen(onMovimientoSeleccionado = editar) }
        composable(DestinoPrincipal.DASHBOARD.ruta) {
            DashboardScreen(
                onVerMapa = { desde, hasta ->
                    navController.navigate(Rutas.mapaGastos(desde.toEpochDay(), hasta.toEpochDay()))
                },
            )
        }
        composable(DestinoPrincipal.ASESOR.ruta) { AsesorScreen() }
        composable(DestinoPrincipal.AJUSTES.ruta) {
            AjustesScreen(
                onPresupuesto = { navController.navigate(Rutas.PRESUPUESTO) },
                onCategorias = { navController.navigate(Rutas.CATEGORIAS) },
                onRecurrentes = { navController.navigate(Rutas.RECURRENTES) },
                onAmigos = { navController.navigate(Rutas.RANKING) },
                onMensaje = onMensaje,
            )
        }
        composable(Rutas.NUEVO_MOVIMIENTO) {
            FormularioMovimientoScreen(onTerminado = onTerminado)
        }
        composable(
            Rutas.EDITAR_MOVIMIENTO,
            arguments = listOf(navArgument(Rutas.ARG_ID) { type = NavType.LongType }),
        ) {
            FormularioMovimientoScreen(onTerminado = onTerminado)
        }
        composable(
            Rutas.MAPA_GASTOS,
            arguments = listOf(
                navArgument(Rutas.ARG_DESDE) { type = NavType.LongType },
                navArgument(Rutas.ARG_HASTA) { type = NavType.LongType },
            ),
        ) {
            MapaGastosScreen()
        }
        composable(Rutas.CATEGORIAS) { CategoriasScreen(onMensaje = onMensaje) }
        composable(Rutas.RECURRENTES) { RecurrentesScreen(onMensaje = onMensaje) }
        composable(Rutas.RANKING) { RankingScreen(onMensaje = onMensaje) }
        composable(Rutas.PRESUPUESTO) { PresupuestoScreen(onTerminado = onTerminado) }
    }
}
