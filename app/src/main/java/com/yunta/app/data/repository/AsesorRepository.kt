package com.yunta.app.data.repository

import com.yunta.app.data.local.dao.MensajeChatDao
import com.yunta.app.data.local.entity.aDominio
import com.yunta.app.data.local.entity.aEntidad
import com.yunta.app.data.remote.ia.ProveedorIA
import com.yunta.app.domain.asesor.ContextoFinanciero
import com.yunta.app.domain.asesor.PersonalidadYunta
import com.yunta.app.domain.asesor.armarHistorial
import com.yunta.app.domain.asesor.construirContexto
import com.yunta.app.domain.asesor.model.AutorMensaje
import com.yunta.app.domain.asesor.model.MensajeChat
import com.yunta.app.domain.asesor.respuestaSinIA
import com.yunta.app.domain.model.FiltrosHistorial
import com.yunta.app.domain.periodoQueContiene
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withTimeoutOrNull
import java.time.LocalDate

private const val ESPERA_MAXIMA_MS = 28_000L
private const val MENSAJES_ANTERIORES = 6

interface AsesorRepository {
    val mensajes: Flow<List<MensajeChat>>

    /** Guarda el mensaje del usuario, consulta a Yunta y guarda la respuesta (de la IA o, si falla, con cálculos propios). */
    suspend fun enviar(texto: String)

    /** Agrega un mensaje al chat sin consultar a la IA. */
    suspend fun agregarMensaje(autor: AutorMensaje, texto: String)

    suspend fun borrarHistorial()
}

class AsesorRepositoryRoom(
    private val dao: MensajeChatDao,
    private val ajustes: AjustesRepository,
    private val movimientos: MovimientoRepository,
    private val racha: RachaRepository,
    private val proveedor: ProveedorIA,
) : AsesorRepository {

    override val mensajes: Flow<List<MensajeChat>> =
        dao.observarTodos().map { filas -> filas.map { it.aDominio() } }

    override suspend fun enviar(texto: String) {
        // Se leen los anteriores antes de guardar el nuevo, para no repetirlo en el historial.
        val anteriores = dao.ultimos(MENSAJES_ANTERIORES).reversed().map { it.aDominio() }
        agregarMensaje(AutorMensaje.USUARIO, texto)

        val contexto = try {
            leerContexto()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }

        val respuesta = withTimeoutOrNull(ESPERA_MAXIMA_MS) {
            proveedor.responder(
                sistema = PersonalidadYunta.promptSistema(contexto),
                historial = armarHistorial(anteriores),
                mensaje = texto,
            )
        }?.getOrNull()

        if (respuesta != null) {
            agregarMensaje(AutorMensaje.YUNTA, respuesta)
        } else {
            dao.insertar(
                MensajeChat(
                    autor = AutorMensaje.YUNTA,
                    texto = respuestaSinIA(texto, contexto),
                    fechaHora = System.currentTimeMillis(),
                    sinIA = true,
                ).aEntidad()
            )
        }
    }

    override suspend fun agregarMensaje(autor: AutorMensaje, texto: String) {
        dao.insertar(MensajeChat(autor = autor, texto = texto, fechaHora = System.currentTimeMillis()).aEntidad())
    }

    override suspend fun borrarHistorial() = dao.borrarTodos()

    private suspend fun leerContexto(): ContextoFinanciero? {
        val actuales = ajustes.ajustes.first() ?: return null
        val hoy = LocalDate.now()
        val periodo = periodoQueContiene(hoy, actuales.diaInicioPeriodo)
        val delPeriodo = movimientos.observar(FiltrosHistorial(desde = periodo.desde, hasta = periodo.hasta)).first()
        return construirContexto(actuales, delPeriodo, racha.diasConRegistro.first(), hoy)
    }
}
