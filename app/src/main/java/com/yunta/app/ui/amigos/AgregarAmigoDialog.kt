package com.yunta.app.ui.amigos

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.yunta.app.R
import com.yunta.app.domain.LARGO_CODIGO_AMIGO

@Composable
fun AgregarAmigoDialog(
    estado: FormularioUiState,
    onAgregar: (codigo: String) -> Unit,
    onCambioTexto: () -> Unit,
    onCancelar: () -> Unit,
) {
    var codigo by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = { if (!estado.ocupado) onCancelar() },
        title = { Text(stringResource(R.string.ranking_agregar)) },
        text = {
            OutlinedTextField(
                value = codigo,
                onValueChange = {
                    // El margen sobre el largo del código deja pegar con espacios o guiones.
                    codigo = it.take(LARGO_CODIGO_AMIGO + 3)
                    onCambioTexto()
                },
                label = { Text(stringResource(R.string.ranking_agregar_codigo)) },
                singleLine = true,
                enabled = !estado.ocupado,
                isError = estado.error != null,
                supportingText = estado.error?.let { error -> { Text(stringResource(error)) } },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
            )
        },
        confirmButton = {
            TextButton(onClick = { onAgregar(codigo) }, enabled = !estado.ocupado) {
                Text(stringResource(R.string.ranking_agregar_confirmar))
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar, enabled = !estado.ocupado) {
                Text(stringResource(R.string.accion_cancelar))
            }
        },
    )
}
