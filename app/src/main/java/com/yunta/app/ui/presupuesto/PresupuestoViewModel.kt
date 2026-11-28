package com.yunta.app.ui.presupuesto

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.yunta.app.R
import com.yunta.app.YuntaApplication
import com.yunta.app.data.repository.AjustesRepository
import com.yunta.app.domain.ErrorPorcentajes
import com.yunta.app.domain.aTextoEditable
import com.yunta.app.domain.asignar
import com.yunta.app.domain.model.Ajustes
import com.yunta.app.domain.model.GrupoPresupuesto
import com.yunta.app.domain.model.Porcentajes
import com.yunta.app.domain.parsearMonto
import com.yunta.app.domain.validarPorcentajes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PresupuestoUiState(
    val ingresoTexto: String = "",
    val diaTexto: String = "",
    val necesidadesTexto: String = Porcentajes.Defecto.necesidades.toString(),
    val gustosTexto: String = Porcentajes.Defecto.gustos.toString(),
    val ahorroTexto: String = Porcentajes.Defecto.ahorro.toString(),
    @param:StringRes val errorIngreso: Int? = null,
    @param:StringRes val errorDia: Int? = null,
    /** Mensaje para mostrar al guardar; cuando deja de ser nulo, la pantalla termina. */
    @param:StringRes val resultado: Int? = null,
) {
    /** Un campo vacío o ilegible cuenta como 0 para mostrar la suma mientras se escribe. */
    private val valores = listOf(necesidadesTexto, gustosTexto, ahorroTexto).map { it.toIntOrNull() }
    private val porcentajes = Porcentajes(valores[0] ?: 0, valores[1] ?: 0, valores[2] ?: 0)

    val sumaPorcentajes: Int get() = porcentajes.necesidades + porcentajes.gustos + porcentajes.ahorro

    val errorPorcentajes: ErrorPorcentajes?
        get() = if (valores.any { it == null }) ErrorPorcentajes.FUERA_DE_RANGO else validarPorcentajes(porcentajes)

    /** Reparto en céntimos; nulo mientras falte el ingreso o los porcentajes no sean válidos. */
    val vistaPrevia: Map<GrupoPresupuesto, Long>?
        get() {
            val ingreso = parsearMonto(ingresoTexto)?.takeIf { it > 0 } ?: return null
            return if (errorPorcentajes == null) asignar(ingreso, porcentajes) else null
        }

    fun aAjustes(): Ajustes? {
        val ingreso = parsearMonto(ingresoTexto)?.takeIf { it > 0 }
        val dia = diaTexto.toIntOrNull()?.takeIf { it in 1..31 }
        if (ingreso == null || dia == null || errorPorcentajes != null) return null
        return Ajustes(ingreso, dia, porcentajes)
    }
}

class PresupuestoViewModel(private val repositorio: AjustesRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(PresupuestoUiState())
    val uiState: StateFlow<PresupuestoUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repositorio.ajustes.first()?.let { actuales ->
                _uiState.update {
                    it.copy(
                        ingresoTexto = actuales.ingresoMensualCentimos.aTextoEditable(),
                        diaTexto = actuales.diaInicioPeriodo.toString(),
                        necesidadesTexto = actuales.porcentajes.necesidades.toString(),
                        gustosTexto = actuales.porcentajes.gustos.toString(),
                        ahorroTexto = actuales.porcentajes.ahorro.toString(),
                    )
                }
            }
        }
    }

    fun onIngresoCambiado(texto: String) =
        _uiState.update { it.copy(ingresoTexto = texto, errorIngreso = null) }

    fun onDiaCambiado(texto: String) =
        _uiState.update { it.copy(diaTexto = soloDigitos(texto, 2), errorDia = null) }

    fun onNecesidadesCambiadas(texto: String) =
        _uiState.update { it.copy(necesidadesTexto = soloDigitos(texto, 3)) }

    fun onGustosCambiados(texto: String) =
        _uiState.update { it.copy(gustosTexto = soloDigitos(texto, 3)) }

    fun onAhorroCambiado(texto: String) =
        _uiState.update { it.copy(ahorroTexto = soloDigitos(texto, 3)) }

    fun usarPorcentajesPorDefecto() = _uiState.update {
        it.copy(
            necesidadesTexto = Porcentajes.Defecto.necesidades.toString(),
            gustosTexto = Porcentajes.Defecto.gustos.toString(),
            ahorroTexto = Porcentajes.Defecto.ahorro.toString(),
        )
    }

    fun guardar() {
        val estado = _uiState.value
        val ingreso = parsearMonto(estado.ingresoTexto)
        val errorIngreso = when {
            estado.ingresoTexto.isBlank() -> R.string.error_ingreso_vacio
            ingreso == null -> R.string.error_monto_invalido
            ingreso == 0L -> R.string.error_monto_cero
            else -> null
        }
        val errorDia = if (estado.diaTexto.toIntOrNull() in 1..31) null else R.string.error_dia_cobro
        _uiState.update { it.copy(errorIngreso = errorIngreso, errorDia = errorDia) }

        val ajustes = estado.aAjustes() ?: return
        viewModelScope.launch {
            // El recordatorio se configura en Ajustes: al guardar el presupuesto se conserva.
            val actuales = repositorio.ajustes.first()
            repositorio.guardar(
                actuales?.let {
                    ajustes.copy(
                        horaRecordatorio = it.horaRecordatorio,
                        recordatorioActivo = it.recordatorioActivo,
                        vozActivada = it.vozActivada,
                    )
                } ?: ajustes,
            )
            _uiState.update { it.copy(resultado = R.string.presupuesto_guardado) }
        }
    }

    private fun soloDigitos(texto: String, largo: Int) = texto.filter(Char::isDigit).take(largo)

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as YuntaApplication
                PresupuestoViewModel(app.container.ajustesRepository)
            }
        }
    }
}