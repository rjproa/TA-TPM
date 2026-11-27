package com.yunta.app.ui.recurrentes

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.yunta.app.R
import com.yunta.app.YuntaApplication
import com.yunta.app.data.repository.CategoriaRepository
import com.yunta.app.data.repository.GastoRecurrenteRepository
import com.yunta.app.domain.aTextoEditable
import com.yunta.app.domain.model.Categoria
import com.yunta.app.domain.model.GastoRecurrente
import com.yunta.app.domain.model.MedioPago
import com.yunta.app.domain.model.TipoMovimiento
import com.yunta.app.domain.parsearMonto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EdicionRecurrente(
    /** Nulo al crear. */
    val original: GastoRecurrente? = null,
    val montoTexto: String = "",
    val categoria: Categoria? = null,
    val medioPago: MedioPago = MedioPago.EFECTIVO,
    val diaTexto: String = "",
    val nota: String = "",
    @param:StringRes val errorMonto: Int? = null,
    @param:StringRes val errorCategoria: Int? = null,
    @param:StringRes val errorDia: Int? = null,
    val confirmandoEliminacion: Boolean = false,
) {
    val esNuevo: Boolean get() = original == null
}

data class RecurrentesUiState(
    val gastos: List<GastoRecurrente> = emptyList(),
    val categorias: List<Categoria> = emptyList(),
    val edicion: EdicionRecurrente? = null,
    @param:StringRes val mensaje: Int? = null,
) {
    /** Solo categorías de gasto visibles, salvo la que ya tiene el gasto que se edita. */
    val categoriasDisponibles: List<Categoria>
        get() = categorias.filter {
            it.tipo == TipoMovimiento.GASTO && (it.visible || it.id == edicion?.categoria?.id)
        }
}

class RecurrentesViewModel(
    private val repositorio: GastoRecurrenteRepository,
    categorias: CategoriaRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecurrentesUiState())
    val uiState: StateFlow<RecurrentesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repositorio.gastos.collect { lista -> _uiState.update { it.copy(gastos = lista) } }
        }
        viewModelScope.launch {
            categorias.categorias.collect { lista -> _uiState.update { it.copy(categorias = lista) } }
        }
    }

    fun nuevo() = _uiState.update { it.copy(edicion = EdicionRecurrente()) }

    fun editar(gasto: GastoRecurrente) = _uiState.update {
        it.copy(
            edicion = EdicionRecurrente(
                original = gasto,
                montoTexto = gasto.montoCentimos.aTextoEditable(),
                categoria = gasto.categoria,
                medioPago = gasto.medioPago,
                diaTexto = gasto.diaDelMes.toString(),
                nota = gasto.nota,
            ),
        )
    }

    fun cancelar() = _uiState.update { it.copy(edicion = null) }

    fun onMonto(texto: String) = editar { it.copy(montoTexto = texto, errorMonto = null) }

    fun onCategoria(categoria: Categoria) = editar { it.copy(categoria = categoria, errorCategoria = null) }

    fun onMedioPago(medio: MedioPago) = editar { it.copy(medioPago = medio) }

    fun onDia(texto: String) = editar { it.copy(diaTexto = texto.filter(Char::isDigit).take(2), errorDia = null) }

    fun onNota(texto: String) = editar { it.copy(nota = texto) }

    fun alternarActivo(gasto: GastoRecurrente) {
        viewModelScope.launch { repositorio.activar(gasto.id, !gasto.activo) }
    }

    fun guardar() {
        val edicion = _uiState.value.edicion ?: return
        val monto = parsearMonto(edicion.montoTexto)
        val errorMonto = when {
            edicion.montoTexto.isBlank() -> R.string.error_monto_vacio
            monto == null -> R.string.error_monto_invalido
            monto == 0L -> R.string.error_monto_cero
            else -> null
        }
        val dia = edicion.diaTexto.toIntOrNull()?.takeIf { it in 1..31 }
        val errorCategoria = if (edicion.categoria == null) R.string.error_categoria else null
        val errorDia = if (dia == null) R.string.error_dia_cobro else null

        if (monto == null || errorMonto != null || edicion.categoria == null || dia == null) {
            editar { it.copy(errorMonto = errorMonto, errorCategoria = errorCategoria, errorDia = errorDia) }
            return
        }
        val gasto = GastoRecurrente(
            id = edicion.original?.id ?: 0,
            montoCentimos = monto,
            categoria = edicion.categoria,
            medioPago = edicion.medioPago,
            diaDelMes = dia,
            nota = edicion.nota.trim(),
            activo = edicion.original?.activo ?: true,
            ultimoMesAplicado = edicion.original?.ultimoMesAplicado,
        )
        viewModelScope.launch {
            if (edicion.esNuevo) repositorio.crear(gasto) else repositorio.actualizar(gasto)
            _uiState.update { it.copy(edicion = null, mensaje = R.string.recurrentes_guardado) }
        }
    }

    fun pedirEliminacion() = editar { it.copy(confirmandoEliminacion = true) }

    fun cancelarEliminacion() = editar { it.copy(confirmandoEliminacion = false) }

    fun eliminar() {
        val id = _uiState.value.edicion?.original?.id ?: return
        viewModelScope.launch {
            repositorio.eliminar(id)
            _uiState.update { it.copy(edicion = null, mensaje = R.string.recurrentes_eliminado) }
        }
    }

    fun mensajeMostrado() = _uiState.update { it.copy(mensaje = null) }

    private fun editar(cambio: (EdicionRecurrente) -> EdicionRecurrente) =
        _uiState.update { estado -> estado.copy(edicion = estado.edicion?.let(cambio)) }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as YuntaApplication
                RecurrentesViewModel(app.container.gastoRecurrenteRepository, app.container.categoriaRepository)
            }
        }
    }
}