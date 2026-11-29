package com.yunta.app.data.remote.firebase

import com.yunta.app.data.local.entity.AjustesEntity
import com.yunta.app.data.local.entity.CategoriaEntity
import com.yunta.app.data.local.entity.DiaSinGastoEntity
import com.yunta.app.data.local.entity.GastoRecurrenteEntity
import com.yunta.app.data.local.entity.ID_AJUSTES
import com.yunta.app.data.local.entity.MovimientoEntity
import com.yunta.app.domain.model.GrupoPresupuesto
import com.yunta.app.domain.model.MedioPago
import com.yunta.app.domain.model.OrigenMovimiento
import com.yunta.app.domain.model.TipoMovimiento
import java.time.LocalDate

const val VERSION_RESPALDO = 1

/** Nombres de las subcolecciones de `usuarios/{uid}` y del documento de ajustes. */
object Colecciones {
    const val USUARIOS = "usuarios"
    const val MOVIMIENTOS = "movimientos"
    const val CATEGORIAS = "categorias"
    const val GASTOS_RECURRENTES = "gastosRecurrentes"
    const val DIAS_SIN_GASTO = "diasSinGasto"
    const val CONFIG = "config"
    const val ID_DOC_AJUSTES = "ajustes"
}

/** Copia completa de los datos locales que viajan al respaldo. */
data class DatosRespaldo(
    val categorias: List<CategoriaEntity>,
    val movimientos: List<MovimientoEntity>,
    val gastosRecurrentes: List<GastoRecurrenteEntity>,
    val diasSinGasto: List<DiaSinGastoEntity>,
    val ajustes: AjustesEntity?,
)

private fun Map<String, Any?>.largo(clave: String): Long = (requireNotNull(this[clave]) { clave } as Number).toLong()

private fun Map<String, Any?>.entero(clave: String): Int = (requireNotNull(this[clave]) { clave } as Number).toInt()

private fun Map<String, Any?>.texto(clave: String): String = requireNotNull(this[clave]) { clave } as String

private fun Map<String, Any?>.booleano(clave: String): Boolean = requireNotNull(this[clave]) { clave } as Boolean

private fun Map<String, Any?>.textoONulo(clave: String): String? = this[clave] as String?

private fun Map<String, Any?>.decimalONulo(clave: String): Double? = (this[clave] as Number?)?.toDouble()

fun CategoriaEntity.aMapa(): Map<String, Any?> = mapOf(
    "id" to id,
    "nombre" to nombre,
    "tipo" to tipo.name,
    "grupo" to grupo?.name,
    "visible" to visible,
)

fun Map<String, Any?>.aCategoria() = CategoriaEntity(
    id = largo("id"),
    nombre = texto("nombre"),
    tipo = TipoMovimiento.valueOf(texto("tipo")),
    grupo = textoONulo("grupo")?.let(GrupoPresupuesto::valueOf),
    visible = booleano("visible"),
)

fun MovimientoEntity.aMapa(): Map<String, Any?> = mapOf(
    "id" to id,
    "tipo" to tipo.name,
    "montoCentimos" to montoCentimos,
    "categoriaId" to categoriaId,
    "fecha" to fecha.toString(),
    "medioPago" to medioPago.name,
    "nota" to nota,
    "origen" to origen.name,
    "latitud" to latitud,
    "longitud" to longitud,
)

fun Map<String, Any?>.aMovimiento() = MovimientoEntity(
    id = largo("id"),
    tipo = TipoMovimiento.valueOf(texto("tipo")),
    montoCentimos = largo("montoCentimos"),
    categoriaId = largo("categoriaId"),
    fecha = LocalDate.parse(texto("fecha")),
    medioPago = MedioPago.valueOf(texto("medioPago")),
    nota = texto("nota"),
    origen = OrigenMovimiento.valueOf(texto("origen")),
    latitud = decimalONulo("latitud"),
    longitud = decimalONulo("longitud"),
)

fun GastoRecurrenteEntity.aMapa(): Map<String, Any?> = mapOf(
    "id" to id,
    "montoCentimos" to montoCentimos,
    "categoriaId" to categoriaId,
    "medioPago" to medioPago.name,
    "diaDelMes" to diaDelMes,
    "nota" to nota,
    "activo" to activo,
    "ultimoMesAplicado" to ultimoMesAplicado,
)

fun Map<String, Any?>.aGastoRecurrente() = GastoRecurrenteEntity(
    id = largo("id"),
    montoCentimos = largo("montoCentimos"),
    categoriaId = largo("categoriaId"),
    medioPago = MedioPago.valueOf(texto("medioPago")),
    diaDelMes = entero("diaDelMes"),
    nota = texto("nota"),
    activo = booleano("activo"),
    ultimoMesAplicado = textoONulo("ultimoMesAplicado"),
)

fun DiaSinGastoEntity.aMapa(): Map<String, Any?> = mapOf("fecha" to fecha.toString())

fun Map<String, Any?>.aDiaSinGasto() = DiaSinGastoEntity(LocalDate.parse(texto("fecha")))

fun AjustesEntity.aMapa(): Map<String, Any?> = mapOf(
    "ingresoMensualCentimos" to ingresoMensualCentimos,
    "diaInicioPeriodo" to diaInicioPeriodo,
    "pctNecesidades" to pctNecesidades,
    "pctGustos" to pctGustos,
    "pctAhorro" to pctAhorro,
    "horaRecordatorio" to horaRecordatorio,
    "recordatorioActivo" to recordatorioActivo,
    "vozActivada" to vozActivada,
)

fun Map<String, Any?>.aAjustes() = AjustesEntity(
    id = ID_AJUSTES,
    ingresoMensualCentimos = largo("ingresoMensualCentimos"),
    diaInicioPeriodo = entero("diaInicioPeriodo"),
    pctNecesidades = entero("pctNecesidades"),
    pctGustos = entero("pctGustos"),
    pctAhorro = entero("pctAhorro"),
    horaRecordatorio = entero("horaRecordatorio"),
    recordatorioActivo = booleano("recordatorioActivo"),
    vozActivada = booleano("vozActivada"),
)

/** Cada documento usa como id el id local; los días sin gasto, su fecha. */
fun DatosRespaldo.aOperaciones(): List<OperacionRespaldo> =
    categorias.map { OperacionRespaldo(Colecciones.CATEGORIAS, it.id.toString(), it.aMapa()) } +
        movimientos.map { OperacionRespaldo(Colecciones.MOVIMIENTOS, it.id.toString(), it.aMapa()) } +
        gastosRecurrentes.map { OperacionRespaldo(Colecciones.GASTOS_RECURRENTES, it.id.toString(), it.aMapa()) } +
        diasSinGasto.map { OperacionRespaldo(Colecciones.DIAS_SIN_GASTO, it.fecha.toString(), it.aMapa()) } +
        listOfNotNull(
            ajustes?.let { OperacionRespaldo(Colecciones.CONFIG, Colecciones.ID_DOC_AJUSTES, it.aMapa()) },
        )

/** Ids locales de cada subcolección, tal como quedan en Firestore. */
fun DatosRespaldo.idsPorColeccion(): Map<String, Set<String>> = mapOf(
    Colecciones.CATEGORIAS to categorias.map { it.id.toString() }.toSet(),
    Colecciones.MOVIMIENTOS to movimientos.map { it.id.toString() }.toSet(),
    Colecciones.GASTOS_RECURRENTES to gastosRecurrentes.map { it.id.toString() }.toSet(),
    Colecciones.DIAS_SIN_GASTO to diasSinGasto.map { it.fecha.toString() }.toSet(),
)

/** Documentos tal como llegan de Firestore. */
data class DocumentosRemotos(
    val categorias: List<Map<String, Any?>>,
    val movimientos: List<Map<String, Any?>>,
    val gastosRecurrentes: List<Map<String, Any?>>,
    val diasSinGasto: List<Map<String, Any?>>,
    val ajustes: Map<String, Any?>?,
) {
    fun aDatos() = DatosRespaldo(
        categorias = categorias.map { it.aCategoria() },
        movimientos = movimientos.map { it.aMovimiento() },
        gastosRecurrentes = gastosRecurrentes.map { it.aGastoRecurrente() },
        diasSinGasto = diasSinGasto.map { it.aDiaSinGasto() },
        ajustes = ajustes?.aAjustes(),
    )
}
