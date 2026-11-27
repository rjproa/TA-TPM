package com.yunta.app.ui.movimientos

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.yunta.app.R
import com.yunta.app.YuntaApplication
import com.yunta.app.data.repository.CategoriaRepository
import com.yunta.app.data.repository.MovimientoRepository
import com.yunta.app.domain.aTextoEditable
import com.yunta.app.domain.model.Categoria
import com.yunta.app.domain.model.MedioPago
import com.yunta.app.domain.model.Movimiento
import com.yunta.app.domain.model.OrigenMovimiento
import com.yunta.app.domain.model.TipoMovimiento
import com.yunta.app.domain.parsearMonto
import com.yunta.app.ubicacion.Coordenadas
import com.yunta.app.ubicacion.ProveedorUbicacion
import com.yunta.app.ui.navigation.Rutas
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class FormularioUiState(
    /** Nulo al registrar; el id del movimiento al editar. */
    val idEditando: Long? = null,
    val cargando: Boolean = false,
    val tipo: TipoMovimiento = TipoMovimiento.GASTO,
    val montoTexto: String = "",
    val fecha: LocalDate = LocalDate.now(),
    val todasLasCategorias: List<Categoria> = emptyList(),
    val categoriaSeleccionada: Categoria? = null,
    val medioPago: MedioPago = MedioPago.EFECTIVO,
    val nota: String = "",
    val origen: OrigenMovimiento = OrigenMovimiento.MANUAL,
    @param:StringRes val errorMonto: Int? = null,
    @param:StringRes val errorCategoria: Int? = null,
    val guardarUbicacion: Boolean = false,
    /** Ubicación que ya tenía el gasto que se edita; se conserva mientras el interruptor siga encendido. */
    val ubicacionGuardada: Coordenadas? = null,
    val permisoUbicacionDenegado: Boolean = false,
    val guardando: Boolean = false,
    val confirmandoEliminacion: Boolean = false,
    /** Mensaje para mostrar al volver; cuando deja de ser nulo, la pantalla se cierra. */
    @param:StringRes val resultado: Int? = null,
) {
    val editando: Boolean get() = idEditando != null

    /** Las ocultas no se ofrecen, salvo la que ya tenía el movimiento que se edita. */
    val categorias: List<Categoria>
        get() = todasLasCategorias.filter {
            it.tipo == tipo && (it.visible || it.id == categoriaSeleccionada?.id)
        }
}

class FormularioMovimientoViewModel(
    private val movimientos: MovimientoRepository,
    categorias: CategoriaRepository,
    private val ubicacion: ProveedorUbicacion,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val idEditando: Long? = savedStateHandle.get<Long>(Rutas.ARG_ID)

    private val _uiState = MutableStateFlow(FormularioUiState(idEditando = idEditando, cargando = idEditando != null))
    val uiState: StateFlow<FormularioUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            categorias.categorias.collect { lista ->
                _uiState.update { it.copy(todasLasCategorias = lista) }
            }
        }
        if (idEditando != null) cargar(idEditando)
    }

    private fun cargar(id: Long) {
        viewModelScope.launch {
            val movimiento = movimientos.obtener(id)
            if (movimiento == null) {
                _uiState.update { it.copy(resultado = R.string.formulario_no_encontrado) }
                return@launch
            }
            _uiState.update {
                it.copy(
                    cargando = false,
                    tipo = movimiento.tipo,
                    montoTexto = movimiento.montoCentimos.aTextoEditable(),
                    fecha = movimiento.fecha,
                    categoriaSeleccionada = movimiento.categoria,
                    medioPago = movimiento.medioPago,
                    nota = movimiento.nota,
                    origen = movimiento.origen,
                    guardarUbicacion = movimiento.latitud != null && movimiento.longitud != null,
                    ubicacionGuardada = coordenadasDe(movimiento),
                )
            }
        }
    }

    private fun coordenadasDe(movimiento: Movimiento): Coordenadas? {
        val latitud = movimiento.latitud ?: return null
        val longitud = movimiento.longitud ?: return null
        return Coordenadas(latitud, longitud)
    }

    fun onTipoCambiado(tipo: TipoMovimiento) {
        if (tipo == _uiState.value.tipo) return
        // Las categorías dependen del tipo, así que la elegida deja de ser válida.
        _uiState.update { it.copy(tipo = tipo, categoriaSeleccionada = null, errorCategoria = null) }
    }

    fun onMontoCambiado(texto: String) {
        _uiState.update { it.copy(montoTexto = texto, errorMonto = null) }
    }

    fun onFechaCambiada(fecha: LocalDate) {
        _uiState.update { it.copy(fecha = fecha) }
    }

    fun onCategoriaSeleccionada(categoria: Categoria) {
        _uiState.update { it.copy(categoriaSeleccionada = categoria, errorCategoria = null) }
    }

    fun onMedioPagoCambiado(medioPago: MedioPago) {
        _uiState.update { it.copy(medioPago = medioPago) }
    }

    fun onNotaCambiada(nota: String) {
        _uiState.update { it.copy(nota = nota) }
    }

    fun onGuardarUbicacionCambiado(activo: Boolean) {
        _uiState.update { it.copy(guardarUbicacion = activo, permisoUbicacionDenegado = false) }
    }

    /** El usuario no dio el permiso: el interruptor queda apagado y el gasto se guardará sin ubicación. */
    fun onPermisoUbicacionDenegado() {
        _uiState.update { it.copy(guardarUbicacion = false, permisoUbicacionDenegado = true) }
    }

    fun guardar() {
        val estado = _uiState.value
        if (estado.guardando) return
        val monto = parsearMonto(estado.montoTexto)
        val errorMonto = when {
            estado.montoTexto.isBlank() -> R.string.error_monto_vacio
            monto == null -> R.string.error_monto_invalido
            monto == 0L -> R.string.error_monto_cero
            else -> null
        }
        val errorCategoria =
            if (estado.categoriaSeleccionada == null) R.string.error_categoria else null

        if (monto == null || errorMonto != null || estado.categoriaSeleccionada == null) {
            _uiState.update { it.copy(errorMonto = errorMonto, errorCategoria = errorCategoria) }
            return
        }

        _uiState.update { it.copy(guardando = true) }
        viewModelScope.launch {
            val coordenadas = when {
                estado.tipo != TipoMovimiento.GASTO || !estado.guardarUbicacion -> null
                estado.ubicacionGuardada != null -> estado.ubicacionGuardada
                else -> ubicacion.obtenerActual()
            }
            guardarMovimiento(estado, monto, categoria = estado.categoriaSeleccionada, coordenadas)
        }
    }

    private suspend fun guardarMovimiento(
        estado: FormularioUiState,
        monto: Long,
        categoria: Categoria,
        coordenadas: Coordenadas?,
    ) {
        val movimiento = Movimiento(
            id = estado.idEditando ?: 0,
            tipo = estado.tipo,
            montoCentimos = monto,
            categoria = categoria,
            fecha = estado.fecha,
            medioPago = estado.medioPago,
            nota = estado.nota.trim(),
            origen = estado.origen,
            latitud = coordenadas?.latitud,
            longitud = coordenadas?.longitud,
        )
        if (estado.editando) {
            movimientos.actualizar(movimiento)
            _uiState.update { it.copy(guardando = false, resultado = R.string.formulario_actualizado) }
        } else {
            movimientos.agregar(movimiento)
            _uiState.update { it.copy(guardando = false, resultado = R.string.formulario_guardado) }
        }
    }

    fun pedirEliminacion() = _uiState.update { it.copy(confirmandoEliminacion = true) }

    fun cancelarEliminacion() = _uiState.update { it.copy(confirmandoEliminacion = false) }

    fun eliminar() {
        val id = _uiState.value.idEditando ?: return
        viewModelScope.launch {
            movimientos.eliminar(id)
            _uiState.update { it.copy(confirmandoEliminacion = false, resultado = R.string.formulario_eliminado) }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as YuntaApplication
                FormularioMovimientoViewModel(
                    app.container.movimientoRepository,
                    app.container.categoriaRepository,
                    app.container.proveedorUbicacion,
                    createSavedStateHandle(),
                )
            }
        }
    }
}
