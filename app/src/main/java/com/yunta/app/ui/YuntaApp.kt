package com.yunta.app.ui

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.yunta.app.R
import com.yunta.app.ui.components.descripcionAccesible
import com.yunta.app.ui.navigation.BarraInferior
import com.yunta.app.ui.navigation.DestinoPrincipal
import com.yunta.app.ui.navigation.Rutas
import com.yunta.app.ui.navigation.YuntaNavHost
import com.yunta.app.trabajo.textoGastosAplicados
import kotlinx.coroutines.launch

/** Estructura común a toda la app: barra superior, contenido y barra inferior. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YuntaApp() {
    val navController = rememberNavController()
    val entradaActual by navController.currentBackStackEntryAsState()
    val rutaActual = entradaActual?.destination?.route
    val destinoPrincipal = DestinoPrincipal.entries.find { it.ruta == rutaActual }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val recursos = LocalResources.current
    val mostrarMensaje: (Int) -> Unit = { mensaje ->
        scope.launch { snackbarHostState.showSnackbar(recursos.getString(mensaje)) }
    }

    val arranque: ArranqueViewModel = viewModel(factory = ArranqueViewModel.Factory)
    val aplicados by arranque.aplicados.collectAsStateWithLifecycle()
    LaunchedEffect(aplicados) {
        if (aplicados.isNotEmpty()) {
            snackbarHostState.showSnackbar(textoGastosAplicados(recursos, aplicados))
            arranque.avisoMostrado()
        }
    }

    val oferta: OfertaRestauracionViewModel = viewModel(factory = OfertaRestauracionViewModel.Factory)
    val resultadoRestauracion by oferta.resultado.collectAsStateWithLifecycle()
    LaunchedEffect(resultadoRestauracion) {
        resultadoRestauracion?.let {
            snackbarHostState.showSnackbar(recursos.getString(it))
            oferta.resultadoMostrado()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        stringResource(
                            when {
                                destinoPrincipal == DestinoPrincipal.INICIO -> R.string.app_name
                                destinoPrincipal != null -> destinoPrincipal.titulo
                                rutaActual == Rutas.EDITAR_MOVIMIENTO -> R.string.formulario_titulo_editar
                                rutaActual == Rutas.CATEGORIAS -> R.string.categorias_titulo
                                rutaActual == Rutas.PRESUPUESTO -> R.string.presupuesto_titulo
                                rutaActual == Rutas.RECURRENTES -> R.string.recurrentes_titulo
                                rutaActual == Rutas.MAPA_GASTOS -> R.string.mapa_titulo
                                rutaActual == Rutas.RANKING -> R.string.ranking_titulo
                                else -> R.string.formulario_titulo
                            }
                        )
                    )
                },
                navigationIcon = {
                    if (destinoPrincipal == null && rutaActual != null) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.accion_atras),
                            )
                        }
                    }
                },
            )
        },
        bottomBar = {
            if (destinoPrincipal != null) {
                BarraInferior(
                    destinoActual = destinoPrincipal,
                    onDestinoSeleccionado = { destino ->
                        navController.navigate(destino.ruta) {
                            // Evita apilar pantallas al cambiar de sección y conserva su estado.
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
        },
        floatingActionButton = {
            if (destinoPrincipal == DestinoPrincipal.INICIO) {
                val descripcionRegistrar = stringResource(R.string.inicio_registrar)
                ExtendedFloatingActionButton(
                    onClick = { navController.navigate(Rutas.NUEVO_MOVIMIENTO) },
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text(descripcionRegistrar) },
                    modifier = Modifier.descripcionAccesible(descripcionRegistrar),
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { paddingInterno ->
        YuntaNavHost(
            navController = navController,
            onTerminado = { mensaje ->
                navController.popBackStack()
                mostrarMensaje(mensaje)
            },
            onMensaje = mostrarMensaje,
            // Así las pantallas con teclado (el chat) no suman la altura de la barra inferior al imePadding.
            modifier = Modifier.padding(paddingInterno).consumeWindowInsets(paddingInterno),
        )
    }
}
