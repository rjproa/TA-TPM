package com.yunta.app.ui.ajustes

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.yunta.app.R
import com.yunta.app.data.remote.firebase.TipoErrorRespaldo
import com.yunta.app.ui.components.DiaRespaldo
import com.yunta.app.ui.components.FechaRespaldo

@StringRes
fun textoErrorRespaldo(tipo: TipoErrorRespaldo): Int = when (tipo) {
    TipoErrorRespaldo.SIN_CONEXION -> R.string.respaldo_error_sin_conexion
    TipoErrorRespaldo.TIEMPO_AGOTADO -> R.string.respaldo_error_tiempo
    TipoErrorRespaldo.SIN_RESPALDO -> R.string.respaldo_sin_respaldo
    TipoErrorRespaldo.SIN_PERMISO -> R.string.respaldo_error_permiso
    TipoErrorRespaldo.NO_CONFIGURADO -> R.string.cuenta_firebase_falta
    TipoErrorRespaldo.OTRO -> R.string.respaldo_error_otro
}

/** "hoy 19:05", "ayer 10:12" o "12 nov. 2026, 10:12". */
@Composable
fun textoFechaRespaldo(fecha: FechaRespaldo): String = when (fecha.dia) {
    DiaRespaldo.HOY -> stringResource(R.string.respaldo_fecha_hoy, fecha.hora)
    DiaRespaldo.AYER -> stringResource(R.string.respaldo_fecha_ayer, fecha.hora)
    DiaRespaldo.OTRO -> stringResource(R.string.respaldo_fecha_otro, fecha.fecha, fecha.hora)
}
