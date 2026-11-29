package com.yunta.app.data.repository

import androidx.room.withTransaction
import com.yunta.app.data.local.YuntaDatabase
import com.yunta.app.data.remote.firebase.Colecciones
import com.yunta.app.data.remote.firebase.DatosRespaldo
import com.yunta.app.data.remote.firebase.DocumentosRemotos
import com.yunta.app.data.remote.firebase.ErrorRespaldo
import com.yunta.app.data.remote.firebase.FirestoreDataSource
import com.yunta.app.data.remote.firebase.OperacionRespaldo
import com.yunta.app.data.remote.firebase.TipoErrorRespaldo
import com.yunta.app.data.remote.firebase.aOperaciones
import com.yunta.app.data.remote.firebase.idsABorrar
import com.yunta.app.data.remote.firebase.idsPorColeccion
import com.yunta.app.data.remote.firebase.particionarEnLotes
import com.yunta.app.data.remote.firebase.traducirErrorRespaldo
import com.yunta.app.domain.model.UltimoRespaldo
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withTimeout

/** Tiempo máximo de cada paso de red; sin conexión Firestore deja las llamadas esperando. */
const val TIEMPO_LIMITE_RESPALDO_MS = 20_000L

interface RespaldoRepository {
    fun observarUltimoRespaldo(uid: String): Flow<UltimoRespaldo>

    /** Consulta al servidor; lanza [ErrorRespaldo] si no hay conexión. */
    suspend fun consultarUltimoRespaldo(uid: String): UltimoRespaldo

    suspend fun hayMovimientosLocales(): Boolean

    /** Reemplaza el respaldo de la nube con los datos de este teléfono. */
    suspend fun respaldar(uid: String)

    /** Reemplaza los datos de este teléfono con el respaldo de la nube. */
    suspend fun restaurar(uid: String)
}

class RespaldoRepositoryFirestore(
    private val database: YuntaDatabase,
    private val remoto: FirestoreDataSource,
    private val hayConexion: () -> Boolean,
) : RespaldoRepository {

    private val dao = database.respaldoDao()

    override fun observarUltimoRespaldo(uid: String): Flow<UltimoRespaldo> = remoto.observarUltimoRespaldo(uid)

    override suspend fun consultarUltimoRespaldo(uid: String): UltimoRespaldo = protegido {
        exigirConexion()
        conTiempo { remoto.leerUltimoRespaldo(uid) }
    }

    override suspend fun hayMovimientosLocales(): Boolean = dao.contarMovimientos() > 0

    override suspend fun respaldar(uid: String) = protegido {
        exigirConexion()
        val datos = leerLocal()
        val operaciones = datos.aOperaciones().toMutableList()
        // Esta lectura al servidor también confirma que hay conexión antes de escribir nada.
        datos.idsPorColeccion().forEach { (coleccion, locales) ->
            val remotos = conTiempo { remoto.idsDe(uid, coleccion) }
            idsABorrar(remotos, locales).forEach { operaciones += OperacionRespaldo(coleccion, it, null) }
        }
        if (datos.ajustes == null) {
            operaciones += OperacionRespaldo(Colecciones.CONFIG, Colecciones.ID_DOC_AJUSTES, null)
        }
        particionarEnLotes(operaciones).forEach { lote -> conTiempo { remoto.confirmarLote(uid, lote) } }
        conTiempo { remoto.marcarRespaldo(uid, conteos(datos)) }
    }

    override suspend fun restaurar(uid: String) = protegido {
        exigirConexion()
        if (consultarUltimoRespaldo(uid) !is UltimoRespaldo.Fecha) {
            throw ErrorRespaldo(TipoErrorRespaldo.SIN_RESPALDO)
        }
        val documentos = conTiempo {
            DocumentosRemotos(
                categorias = remoto.leerColeccion(uid, Colecciones.CATEGORIAS),
                movimientos = remoto.leerColeccion(uid, Colecciones.MOVIMIENTOS),
                gastosRecurrentes = remoto.leerColeccion(uid, Colecciones.GASTOS_RECURRENTES),
                diasSinGasto = remoto.leerColeccion(uid, Colecciones.DIAS_SIN_GASTO),
                ajustes = remoto.leerAjustes(uid),
            )
        }
        // Se interpreta todo antes de tocar la base: un respaldo dañado no borra los datos locales.
        val datos = documentos.aDatos()
        reemplazarLocal(datos)
    }

    private suspend fun leerLocal(): DatosRespaldo = database.withTransaction {
        DatosRespaldo(
            categorias = dao.categorias(),
            movimientos = dao.movimientos(),
            gastosRecurrentes = dao.gastosRecurrentes(),
            diasSinGasto = dao.diasSinGasto(),
            ajustes = dao.ajustes(),
        )
    }

    /** Borra primero los hijos y luego las categorías; inserta en el orden contrario. */
    private suspend fun reemplazarLocal(datos: DatosRespaldo) {
        database.withTransaction {
            dao.borrarMovimientos()
            dao.borrarGastosRecurrentes()
            dao.borrarCategorias()
            dao.borrarDiasSinGasto()
            dao.borrarAjustes()
            dao.insertarCategorias(datos.categorias)
            dao.insertarMovimientos(datos.movimientos)
            dao.insertarGastosRecurrentes(datos.gastosRecurrentes)
            dao.insertarDiasSinGasto(datos.diasSinGasto)
            if (datos.ajustes != null) dao.guardarAjustes(datos.ajustes)
        }
    }

    private fun conteos(datos: DatosRespaldo) = mapOf(
        Colecciones.MOVIMIENTOS to datos.movimientos.size,
        Colecciones.CATEGORIAS to datos.categorias.size,
        Colecciones.GASTOS_RECURRENTES to datos.gastosRecurrentes.size,
        Colecciones.DIAS_SIN_GASTO to datos.diasSinGasto.size,
    )

    private fun exigirConexion() {
        if (!hayConexion()) throw ErrorRespaldo(TipoErrorRespaldo.SIN_CONEXION)
    }

    private suspend fun <T> conTiempo(bloque: suspend () -> T): T = try {
        withTimeout(TIEMPO_LIMITE_RESPALDO_MS) { bloque() }
    } catch (e: TimeoutCancellationException) {
        throw ErrorRespaldo(TipoErrorRespaldo.TIEMPO_AGOTADO, e)
    }

    /** Todo fallo sale como [ErrorRespaldo]; la cancelación de la corrutina se respeta. */
    private suspend fun <T> protegido(bloque: suspend () -> T): T = try {
        bloque()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Throwable) {
        throw traducirErrorRespaldo(e)
    }
}
