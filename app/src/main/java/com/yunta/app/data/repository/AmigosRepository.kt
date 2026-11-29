package com.yunta.app.data.repository

import com.yunta.app.data.remote.firebase.AmigosDataSource
import com.yunta.app.data.remote.firebase.ErrorAmigos
import com.yunta.app.data.remote.firebase.PerfilDataSource
import com.yunta.app.data.remote.firebase.TipoErrorAmigos
import com.yunta.app.data.remote.firebase.traducirErrorAmigos
import com.yunta.app.domain.PuestoRanking
import com.yunta.app.domain.calcularRacha
import com.yunta.app.domain.esCodigoValido
import com.yunta.app.domain.generarCodigoAmigo
import com.yunta.app.domain.model.PerfilPublico
import com.yunta.app.domain.model.Racha
import com.yunta.app.domain.normalizarCodigo
import com.yunta.app.domain.ordenarRanking
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.withTimeout
import java.time.LocalDate

/** Tiempo máximo de cada paso de red; sin conexión Firestore deja las llamadas esperando. */
const val TIEMPO_LIMITE_AMIGOS_MS = 15_000L

private const val INTENTOS_CODIGO = 5
private const val ESPERA_REINTENTO_ESCUCHA_MS = 30_000L

interface AmigosRepository {
    /** Mi perfil público; nulo si todavía no puse mi nombre. */
    fun miPerfil(uid: String): Flow<PerfilPublico?>

    /** Yo y las cuentas que sigo, ordenadas por racha y actualizadas en vivo. */
    fun ranking(uid: String): Flow<List<PuestoRanking>>

    /** Crea el perfil con un código nuevo la primera vez; después solo cambia el nombre. */
    suspend fun guardarNombre(uid: String, nombre: String)

    /** Lanza [ErrorAmigos] con la causa que debe ver el usuario. */
    suspend fun agregarPorCodigo(uid: String, texto: String)

    suspend fun eliminarAmigo(uid: String, amigoUid: String)

    /** Mantiene la racha local publicada en mi perfil hasta que se cancele; no termina sola. */
    suspend fun publicarRacha(uid: String)
}

@OptIn(ExperimentalCoroutinesApi::class)
class AmigosRepositoryFirestore(
    private val perfiles: PerfilDataSource,
    private val amigos: AmigosDataSource,
    private val rachaRepository: RachaRepository,
    private val hayConexion: () -> Boolean,
) : AmigosRepository {

    override fun miPerfil(uid: String): Flow<PerfilPublico?> =
        perfiles.observarPerfiles(listOf(uid)).map { lista -> lista.firstOrNull { it.uid == uid } }

    override fun ranking(uid: String): Flow<List<PuestoRanking>> =
        amigos.observarAmigos(uid)
            .flatMapLatest { seguidos -> perfiles.observarPerfiles(seguidos + uid) }
            .map { ordenarRanking(it, uid) }

    override suspend fun guardarNombre(uid: String, nombre: String) = protegido {
        exigirConexion()
        val existente = conTiempo { perfiles.obtenerPerfil(uid) }
        val perfil = if (existente != null) {
            existente.copy(nombre = nombre.trim())
        } else {
            val racha = rachaLocal().first()
            PerfilPublico(uid, nombre.trim(), codigoLibre(), racha.actual, racha.mejor)
        }
        conTiempo { perfiles.crearOActualizarPerfil(perfil) }
    }

    override suspend fun agregarPorCodigo(uid: String, texto: String) = protegido {
        val codigo = normalizarCodigo(texto)
        if (!esCodigoValido(codigo)) throw ErrorAmigos(TipoErrorAmigos.CODIGO_INVALIDO)
        exigirConexion()
        val encontrado = conTiempo { perfiles.buscarPorCodigo(codigo) }
            ?: throw ErrorAmigos(TipoErrorAmigos.NO_ENCONTRADO)
        if (encontrado.uid == uid) throw ErrorAmigos(TipoErrorAmigos.CODIGO_PROPIO)
        if (conTiempo { amigos.existe(uid, encontrado.uid) }) throw ErrorAmigos(TipoErrorAmigos.YA_AGREGADO)
        conTiempo { amigos.agregar(uid, encontrado.uid) }
    }

    override suspend fun eliminarAmigo(uid: String, amigoUid: String) = protegido {
        exigirConexion()
        conTiempo { amigos.eliminar(uid, amigoUid) }
    }

    override suspend fun publicarRacha(uid: String) {
        // Si la escucha falla (sin red, por ejemplo) se vuelve a intentar sola más tarde.
        val perfil = miPerfil(uid).retryWhen { _, _ ->
            delay(ESPERA_REINTENTO_ESCUCHA_MS)
            true
        }
        combine(perfil, rachaLocal()) { propio, racha -> propio to racha }.collectLatest { (propio, racha) ->
            val desactualizado = propio != null && (propio.racha != racha.actual || propio.mejorRacha != racha.mejor)
            if (desactualizado) {
                try {
                    withTimeout(TIEMPO_LIMITE_AMIGOS_MS) { perfiles.actualizarRacha(uid, racha.actual, racha.mejor) }
                } catch (_: TimeoutCancellationException) {
                    // La escritura queda en cola y se envía al volver la conexión.
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    // Sin red no se avisa: la siguiente racha distinta o la reconexión lo reintenta.
                }
            }
        }
    }

    private fun rachaLocal(): Flow<Racha> =
        rachaRepository.diasConRegistro.map { calcularRacha(it, LocalDate.now()) }

    private suspend fun codigoLibre(): String {
        repeat(INTENTOS_CODIGO) {
            val candidato = generarCodigoAmigo()
            if (conTiempo { perfiles.buscarPorCodigo(candidato) } == null) return candidato
        }
        throw ErrorAmigos(TipoErrorAmigos.OTRO)
    }

    private fun exigirConexion() {
        if (!hayConexion()) throw ErrorAmigos(TipoErrorAmigos.SIN_CONEXION)
    }

    private suspend fun <T> conTiempo(bloque: suspend () -> T): T = try {
        withTimeout(TIEMPO_LIMITE_AMIGOS_MS) { bloque() }
    } catch (e: TimeoutCancellationException) {
        throw ErrorAmigos(TipoErrorAmigos.TIEMPO_AGOTADO, e)
    }

    /** Todo fallo sale como [ErrorAmigos]; la cancelación de la corrutina se respeta. */
    private suspend fun <T> protegido(bloque: suspend () -> T): T = try {
        bloque()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Throwable) {
        throw traducirErrorAmigos(e)
    }
}
