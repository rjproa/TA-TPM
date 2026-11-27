package com.yunta.app.ui.mapa

import android.content.Context
import android.content.res.Resources
import android.text.TextUtils
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yunta.app.BuildConfig
import com.yunta.app.R
import com.yunta.app.domain.GastosEnPunto
import com.yunta.app.domain.agruparPorUbicacion
import com.yunta.app.domain.aSoles
import com.yunta.app.domain.model.Movimiento
import com.yunta.app.ui.components.textoCorto
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.io.File

private val LIMA = GeoPoint(-12.0464, -77.0428)
private const val ZOOM_CIUDAD = 12.0
private const val ZOOM_UN_GASTO = 16.0
private const val ZOOM_MINIMO = 3.0
private const val MARGEN_PX = 120
private const val MAXIMO_LINEAS = 5

/** Grados de latitud y longitud por debajo de los cuales dos puntos se tratan como uno solo (unos 200 m). */
private const val SEPARACION_MINIMA = 0.002

@Composable
fun MapaGastosScreen(
    modifier: Modifier = Modifier,
    viewModel: MapaGastosViewModel = viewModel(factory = MapaGastosViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val contexto = LocalContext.current
    val mapa = remember { crearMapa(contexto) }

    // El mapa tiene su propio ciclo de vida: sin esto sigue refrescando tiles en segundo plano.
    val ciclo = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(ciclo, mapa) {
        val observador = LifecycleEventObserver { _, evento ->
            when (evento) {
                Lifecycle.Event.ON_RESUME -> mapa.onResume()
                Lifecycle.Event.ON_PAUSE -> mapa.onPause()
                else -> Unit
            }
        }
        ciclo.addObserver(observador)
        onDispose {
            ciclo.removeObserver(observador)
            mapa.onDetach()
        }
    }

    val recursos = LocalResources.current
    val colorMarcador = MaterialTheme.colorScheme.primary.toArgb()

    Box(modifier.fillMaxSize()) {
        AndroidView(
            factory = { mapa },
            update = { vista -> mostrarGastos(vista, uiState.gastos, recursos, colorMarcador) },
            modifier = Modifier.fillMaxSize(),
        )
        if (!uiState.cargando && uiState.gastos.isEmpty()) {
            Card(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(16.dp),
            ) {
                Text(
                    stringResource(R.string.mapa_vacio),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
    }
}

private fun crearMapa(contexto: Context): MapView {
    // Los mapas de OpenStreetMap exigen identificar la app; todo se guarda en carpetas internas.
    Configuration.getInstance().apply {
        userAgentValue = BuildConfig.APPLICATION_ID
        osmdroidBasePath = File(contexto.filesDir, "osmdroid")
        osmdroidTileCache = File(contexto.cacheDir, "osmdroid")
    }
    return MapView(contexto).apply {
        setTileSource(TileSourceFactory.MAPNIK)
        setMultiTouchControls(true)
        // Más allá del zoom máximo de la fuente los tiles no existen y el mapa queda gris.
        minZoomLevel = ZOOM_MINIMO
        maxZoomLevel = TileSourceFactory.MAPNIK.maximumZoomLevel.toDouble()
        zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
        controller.setZoom(ZOOM_CIUDAD)
        controller.setCenter(LIMA)
    }
}

private fun mostrarGastos(mapa: MapView, gastos: List<Movimiento>, recursos: Resources, colorMarcador: Int) {
    if (mapa.tag == gastos to colorMarcador) return
    mapa.tag = gastos to colorMarcador

    mapa.overlays.clear()
    val grupos = agruparPorUbicacion(gastos)
    val icono = ContextCompat.getDrawable(mapa.context, R.drawable.ic_marcador_mapa)?.mutate()
    icono?.setTint(colorMarcador)
    grupos.forEach { grupo ->
        mapa.overlays.add(
            Marker(mapa).apply {
                position = GeoPoint(grupo.latitud, grupo.longitud)
                icono?.let { setIcon(it) }
                title = tituloDe(grupo, recursos)
                snippet = detalleDe(grupo, recursos)
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            }
        )
    }
    encuadrar(mapa, grupos)
    mapa.invalidate()
}

private fun tituloDe(grupo: GastosEnPunto, recursos: Resources): String =
    if (grupo.gastos.size == 1) {
        grupo.gastos.first().categoria.nombre
    } else {
        recursos.getQuantityString(R.plurals.mapa_varios_gastos, grupo.gastos.size, grupo.gastos.size)
    }

/** El detalle del InfoWindow se interpreta como HTML: los nombres se escapan y las líneas se separan con br. */
private fun detalleDe(grupo: GastosEnPunto, recursos: Resources): String {
    val gastos = grupo.gastos
    if (gastos.size == 1) return detalleCorto(gastos.first(), recursos)

    val lineas = gastos.take(MAXIMO_LINEAS).map { gasto ->
        recursos.getString(
            R.string.mapa_linea_gasto,
            TextUtils.htmlEncode(gasto.categoria.nombre),
            gasto.montoCentimos.aSoles(),
            gasto.fecha.textoCorto(),
        )
    }
    val restantes = gastos.size - MAXIMO_LINEAS
    val extra = if (restantes > 0) listOf(recursos.getQuantityString(R.plurals.mapa_y_mas, restantes, restantes)) else emptyList()
    return (lineas + extra).joinToString("<br>")
}

private fun detalleCorto(gasto: Movimiento, recursos: Resources): String =
    recursos.getString(R.string.mapa_detalle, gasto.montoCentimos.aSoles(), gasto.fecha.textoCorto())

private fun encuadrar(mapa: MapView, grupos: List<GastosEnPunto>) {
    if (grupos.isEmpty()) {
        mapa.controller.setZoom(ZOOM_CIUDAD)
        mapa.controller.setCenter(LIMA)
        return
    }
    val limites = BoundingBox.fromGeoPoints(grupos.map { GeoPoint(it.latitud, it.longitud) })
    // Una caja casi sin tamaño haría que zoomToBoundingBox se pase del zoom máximo.
    if (limites.latitudeSpan < SEPARACION_MINIMA && limites.longitudeSpanWithDateLine < SEPARACION_MINIMA) {
        mapa.controller.setZoom(ZOOM_UN_GASTO)
        mapa.controller.setCenter(limites.centerWithDateLine)
    } else {
        // Hasta que el mapa se mide, zoomToBoundingBox no tiene tamaño con el cual calcular.
        mapa.post { mapa.zoomToBoundingBox(limites, false, MARGEN_PX) }
    }
}
