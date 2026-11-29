package com.yunta.app.ui.amigos

import androidx.annotation.StringRes
import com.yunta.app.R
import com.yunta.app.data.remote.firebase.TipoErrorAmigos
import com.yunta.app.domain.ErrorNombrePerfil

@StringRes
fun textoErrorAmigos(tipo: TipoErrorAmigos): Int = when (tipo) {
    TipoErrorAmigos.CODIGO_INVALIDO -> R.string.ranking_error_codigo_invalido
    TipoErrorAmigos.NO_ENCONTRADO -> R.string.ranking_error_no_encontrado
    TipoErrorAmigos.CODIGO_PROPIO -> R.string.ranking_error_codigo_propio
    TipoErrorAmigos.YA_AGREGADO -> R.string.ranking_error_ya_agregado
    TipoErrorAmigos.SIN_CONEXION -> R.string.ranking_error_sin_conexion
    TipoErrorAmigos.TIEMPO_AGOTADO -> R.string.ranking_error_tiempo
    TipoErrorAmigos.SIN_PERMISO -> R.string.ranking_error_permiso
    TipoErrorAmigos.NO_CONFIGURADO -> R.string.cuenta_firebase_falta
    TipoErrorAmigos.OTRO -> R.string.ranking_error_otro
}

@StringRes
fun textoErrorNombre(error: ErrorNombrePerfil): Int = when (error) {
    ErrorNombrePerfil.VACIO -> R.string.ranking_nombre_vacio
    ErrorNombrePerfil.MUY_LARGO -> R.string.ranking_nombre_largo
}

/** Medalla de las tres primeras posiciones; nulo desde la cuarta. */
@StringRes
fun medallaDe(posicion: Int): Int? = when (posicion) {
    1 -> R.string.ranking_posicion_oro
    2 -> R.string.ranking_posicion_plata
    3 -> R.string.ranking_posicion_bronce
    else -> null
}
