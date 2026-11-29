package com.yunta.app.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.yunta.app.R

/** Secciones que aparecen en la barra inferior. */
enum class DestinoPrincipal(
    val ruta: String,
    @param:StringRes val titulo: Int,
    val icono: ImageVector,
) {
    INICIO("inicio", R.string.nav_inicio, Icons.Filled.Home),
    HISTORIAL("historial", R.string.nav_historial, Icons.AutoMirrored.Filled.ReceiptLong),
    DASHBOARD("dashboard", R.string.nav_dashboard, Icons.Filled.BarChart),
    ASESOR("asesor", R.string.nav_asesor, Icons.AutoMirrored.Filled.Chat),
    AJUSTES("ajustes", R.string.nav_ajustes, Icons.Filled.Settings),
}

/** Pantallas a las que se llega desde otra pantalla, sin barra inferior. */
object Rutas {
    const val ARG_ID = "id"
    const val ARG_DESDE = "desde"
    const val ARG_HASTA = "hasta"
    const val NUEVO_MOVIMIENTO = "movimientos/nuevo"
    const val EDITAR_MOVIMIENTO = "movimientos/editar/{$ARG_ID}"
    const val CATEGORIAS = "ajustes/categorias"
    const val PRESUPUESTO = "ajustes/presupuesto"
    const val RECURRENTES = "ajustes/recurrentes"
    const val RANKING = "amigos/ranking"
    const val MAPA_GASTOS = "dashboard/mapa/{$ARG_DESDE}/{$ARG_HASTA}"

    fun editarMovimiento(id: Long) = "movimientos/editar/$id"

    /** Los extremos del periodo viajan como día de la época (LocalDate.toEpochDay). */
    fun mapaGastos(desde: Long, hasta: Long) = "dashboard/mapa/$desde/$hasta"
}

/** Pantallas que se ven sin sesión; viven en su propio grafo, aparte de la app. */
object RutasCuenta {
    const val LOGIN = "cuenta/login"
    const val REGISTRO = "cuenta/registro"
    const val RECUPERAR = "cuenta/recuperar"
}
