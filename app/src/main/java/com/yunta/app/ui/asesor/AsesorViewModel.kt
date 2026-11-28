package com.yunta.app.ui.asesor

import android.content.res.Resources
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.yunta.app.R
import com.yunta.app.YuntaApplication
import com.yunta.app.data.repository.AsesorRepository
import com.yunta.app.data.repository.CategoriaRepository
import com.yunta.app.data.repository.MovimientoRepository
import com.yunta.app.domain.aSoles
import com.yunta.app.domain.asesor.InterpreteMensaje
import com.yunta.app.domain.asesor.model.AutorMensaje
import com.yunta.app.domain.asesor.model.Intencion
import com.yunta.app.domain.asesor.model.MensajeChat
import com.yunta.app.domain.model.Categoria
import com.yunta.app.domain.model.MedioPago
import com.yunta.app.domain.model.Movimiento
import com.yunta.app.domain.model.OrigenMovimiento
import com.yunta.app.domain.model.TipoMovimiento
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Gasto que Yunta entendió del chat y que espera confirmación; todavía no se guardó. */
data class GastoPendiente(
    val montoCentimos: Long,
    val categoria: Categoria?,
    val fecha: LocalDate,
    val medioPago: MedioPago = MedioPago.EFECTIVO,
)

data class AsesorUiState(
    val mensajes: List<MensajeChat> = emptyList(),
    val escribiendo: Boolean = false,
    val gastoPendiente: GastoPendiente? = null,
    /** Categorías de gasto visibles, para elegir en la tarjeta de confirmación. */
    val categorias: List<Categoria> = emptyList(),
)

class AsesorViewModel(
    private val asesor: AsesorRepository,
    private val movimientos: MovimientoRepository,
    categoriaRepository: CategoriaRepository,
    private val recursos: Resources,
) : ViewModel() {

    private val escribiendo = MutableStateFlow(false)
    private val pendiente = MutableStateFlow<GastoPendiente?>(null)

    private val categoriasDeGasto = categoriaRepository.categorias.map { todas ->
        todas.filter { it.visible && it.tipo == TipoMovimiento.GASTO }
    }

    val uiState: StateFlow<AsesorUiState> = combine(
        asesor.mensajes, escribiendo, pendiente, categoriasDeGasto,
    ) { mensajes, esperando, gasto, categorias ->
        AsesorUiState(mensajes, esperando, gasto, categorias)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AsesorUiState())

    fun enviar(texto: String) {
        val mensaje = texto.trim()
        if (mensaje.isEmpty() || escribiendo.value) return
        viewModelScope.launch {
            val categorias = categoriasDeGasto.first()
            when (val intencion = InterpreteMensaje.interpretar(mensaje, categorias, LocalDate.now())) {
                is Intencion.RegistrarGasto -> {
                    asesor.agregarMensaje(AutorMensaje.USUARIO, mensaje)
                    pendiente.value = GastoPendiente(intencion.montoCentimos, intencion.categoria, intencion.fecha)
                    asesor.agregarMensaje(AutorMensaje.YUNTA, recursos.getString(R.string.asesor_gasto_entendido))
                }
                Intencion.Pregunta -> {
                    pendiente.value = null
                    escribiendo.value = true
                    try {
                        asesor.enviar(mensaje)
                    } finally {
                        escribiendo.value = false
                    }
                }
            }
        }
    }

    fun elegirCategoria(categoria: Categoria) = pendiente.update { it?.copy(categoria = categoria) }

    fun elegirFecha(fecha: LocalDate) = pendiente.update { it?.copy(fecha = fecha) }

    fun elegirMedioPago(medio: MedioPago) = pendiente.update { it?.copy(medioPago = medio) }

    fun guardarGasto() {
        val gasto = pendiente.value ?: return
        val categoria = gasto.categoria ?: return
        viewModelScope.launch {
            movimientos.agregar(
                Movimiento(
                    tipo = TipoMovimiento.GASTO,
                    montoCentimos = gasto.montoCentimos,
                    categoria = categoria,
                    fecha = gasto.fecha,
                    medioPago = gasto.medioPago,
                    origen = OrigenMovimiento.CHAT,
                )
            )
            pendiente.value = null
            asesor.agregarMensaje(
                AutorMensaje.YUNTA,
                recursos.getString(R.string.asesor_gasto_guardado, gasto.montoCentimos.aSoles(), categoria.nombre),
            )
        }
    }

    fun cancelarGasto() {
        if (pendiente.value == null) return
        pendiente.value = null
        viewModelScope.launch {
            asesor.agregarMensaje(AutorMensaje.YUNTA, recursos.getString(R.string.asesor_gasto_cancelado))
        }
    }

    fun borrarHistorial() {
        pendiente.value = null
        viewModelScope.launch { asesor.borrarHistorial() }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as YuntaApplication
                AsesorViewModel(
                    app.container.asesorRepository,
                    app.container.movimientoRepository,
                    app.container.categoriaRepository,
                    app.resources,
                )
            }
        }
    }
}
