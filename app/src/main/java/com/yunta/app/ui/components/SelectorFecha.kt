package com.yunta.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.yunta.app.R
import java.time.LocalDate

/** No se pueden registrar movimientos con fecha futura. */
@OptIn(ExperimentalMaterial3Api::class)
private object HastaHoy : SelectableDates {
    override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis.aFechaUtc() <= LocalDate.now()
    override fun isSelectableYear(year: Int) = year <= LocalDate.now().year
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectorFecha(
    fecha: LocalDate,
    onFechaElegida: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    var abierto by rememberSaveable { mutableStateOf(false) }

    Column(modifier) {
        Text(stringResource(R.string.formulario_fecha), style = MaterialTheme.typography.titleSmall)
        OutlinedButton(onClick = { abierto = true }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.CalendarMonth, contentDescription = null)
            Text("  " + textoDia(fecha))
        }
    }

    if (abierto) {
        val estado = rememberDatePickerState(
            initialSelectedDateMillis = fecha.aMilisUtc(),
            selectableDates = remember { HastaHoy },
        )
        DatePickerDialog(
            onDismissRequest = { abierto = false },
            confirmButton = {
                TextButton(onClick = {
                    estado.selectedDateMillis?.let { onFechaElegida(it.aFechaUtc()) }
                    abierto = false
                }) { Text(stringResource(R.string.accion_aceptar)) }
            },
            dismissButton = {
                TextButton(onClick = { abierto = false }) { Text(stringResource(R.string.accion_cancelar)) }
            },
        ) {
            DatePicker(state = estado)
        }
    }
}
