package com.yunta.app.ui.categorias

import android.database.sqlite.SQLiteConstraintException
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.yunta.app.R
import com.yunta.app.YuntaApplication
import com.yunta.app.data.repository.CategoriaRepository
import com.yunta.app.domain.ErrorNombreCategoria
import com.yunta.app.domain.ErroresCategoria
import com.yunta.app.domain.model.Categoria
import com.yunta.app.domain.model.GrupoPresupuesto
import com.yunta.app.domain.model.TipoMovimiento
import com.yunta.app.domain.validarCategoria
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CategoriaEnEdicion(
    val id: Long? = null,
    val nombre: String = "",
    val tipo: TipoMovimiento = TipoMovimiento.GASTO,
    val grupo: GrupoPresupuesto? = null,
    val visible: Boolean = true,
    val errores: ErroresCategoria = ErroresCategoria(),
) {
    val esNueva: Boolean get() = id == null
}

data class CategoriasUiState(
    val gastos: List<Categoria> = emptyList(),
    val ingresos: List<Categoria> = emptyList(),
    val edicion: CategoriaEnEdicion? = null,
    @param:StringRes val mensaje: Int? = null,
)

class CategoriasViewModel(private val repository: CategoriaRepository) : ViewModel() {

    private var todas: List<Categoria> = emptyList()
    private val _uiState = MutableStateFlow(CategoriasUiState())
    val uiState: StateFlow<CategoriasUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.categorias.collect { lista ->
                todas = lista
                _uiState.update { estado ->
                    estado.copy(
                        gastos = lista.filter { it.tipo == TipoMovimiento.GASTO },
                        ingresos = lista.filter { it.tipo == TipoMovimiento.INGRESO },
                    )
                }
            }
        }
    }

    fun nueva() = _uiState.update { it.copy(edicion = CategoriaEnEdicion()) }

    fun editar(categoria: Categoria) = _uiState.update {
        it.copy(edicion = CategoriaEnEdicion(categoria.id, categoria.nombre, categoria.tipo, categoria.grupo, categoria.visible))
    }

    fun cancelar() = _uiState.update { it.copy(edicion = null) }

    private fun editarCampos(cambio: (CategoriaEnEdicion) -> CategoriaEnEdicion) =
        _uiState.update { estado -> estado.copy(edicion = estado.edicion?.let(cambio)) }

    fun onNombre(nombre: String) = editarCampos { it.copy(nombre = nombre, errores = it.errores.copy(nombre = null)) }

    fun onTipo(tipo: TipoMovimiento) = editarCampos {
        // Las categorías de ingreso no pertenecen a ningún grupo del presupuesto.
        it.copy(tipo = tipo, grupo = if (tipo == TipoMovimiento.INGRESO) null else it.grupo, errores = ErroresCategoria())
    }

    fun onGrupo(grupo: GrupoPresupuesto) = editarCampos { it.copy(grupo = grupo, errores = it.errores.copy(faltaGrupo = false)) }

    fun onVisible(visible: Boolean) = editarCampos { it.copy(visible = visible) }

    fun guardar() {
        val edicion = _uiState.value.edicion ?: return
        val errores = validarCategoria(edicion.nombre, edicion.tipo, edicion.grupo, todas, edicion.id)
        if (errores.hayErrores) {
            editarCampos { it.copy(errores = errores) }
            return
        }
        val categoria = Categoria(edicion.id ?: 0, edicion.nombre.trim(), edicion.tipo, edicion.grupo, edicion.visible)
        viewModelScope.launch {
            try {
                if (edicion.esNueva) repository.agregar(categoria) else repository.actualizar(categoria)
                _uiState.update { it.copy(edicion = null, mensaje = R.string.categorias_guardada) }
            } catch (_: SQLiteConstraintException) {
                // Respaldo por si la lista en memoria aún no reflejaba una categoría recién creada.
                editarCampos { it.copy(errores = ErroresCategoria(nombre = ErrorNombreCategoria.REPETIDO)) }
            }
        }
    }

    fun alternarVisible(categoria: Categoria) {
        viewModelScope.launch { repository.actualizar(categoria.copy(visible = !categoria.visible)) }
    }

    fun mensajeMostrado() = _uiState.update { it.copy(mensaje = null) }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as YuntaApplication
                CategoriasViewModel(app.container.categoriaRepository)
            }
        }
    }
}
