package com.yunta.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.yunta.app.R
import com.yunta.app.domain.aSoles
import com.yunta.app.domain.model.MedioPago
import com.yunta.app.domain.model.Movimiento
import com.yunta.app.domain.model.OrigenMovimiento
import com.yunta.app.domain.model.TipoMovimiento
import com.yunta.app.ui.theme.YuntaTheme

@Composable
fun ItemMovimiento(
    movimiento: Movimiento,
    modifier: Modifier = Modifier,
    mostrarFecha: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    val esIngreso = movimiento.tipo == TipoMovimiento.INGRESO
    val detalle = listOf(
        if (mostrarFecha) movimiento.fecha.textoCorto() else "",
        stringResource(movimiento.medioPago.etiqueta()),
        when (movimiento.origen) {
            OrigenMovimiento.RECURRENTE -> stringResource(R.string.movimiento_gasto_fijo)
            OrigenMovimiento.CHAT -> stringResource(R.string.movimiento_desde_chat)
            else -> ""
        },
        movimiento.nota,
    ).filter { it.isNotBlank() }.joinToString(" · ")

    ListItem(
        headlineContent = { Text(movimiento.categoria.nombre) },
        supportingContent = { Text(detalle) },
        trailingContent = {
            Text(
                text = (if (esIngreso) "+ " else "- ") + movimiento.montoCentimos.aSoles(),
                style = MaterialTheme.typography.titleMedium,
                color = if (esIngreso) YuntaTheme.colores.ingreso else YuntaTheme.colores.gasto,
            )
        },
        modifier = if (onClick != null) modifier.clickable(onClick = onClick) else modifier,
    )
}

fun MedioPago.etiqueta(): Int = when (this) {
    MedioPago.EFECTIVO -> R.string.medio_efectivo
    MedioPago.YAPE_PLIN -> R.string.medio_yape_plin
    MedioPago.TARJETA -> R.string.medio_tarjeta
}
