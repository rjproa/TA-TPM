package com.yunta.app.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

/** Expone el texto visible de un botón como descripción, para que los servicios de accesibilidad lo lean. */
fun Modifier.descripcionAccesible(descripcion: String): Modifier =
    semantics { contentDescription = descripcion }
