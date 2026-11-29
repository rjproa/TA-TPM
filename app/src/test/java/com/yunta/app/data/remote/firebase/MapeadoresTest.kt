package com.yunta.app.data.remote.firebase

import com.yunta.app.data.local.entity.AjustesEntity
import com.yunta.app.data.local.entity.CategoriaEntity
import com.yunta.app.data.local.entity.DiaSinGastoEntity
import com.yunta.app.data.local.entity.GastoRecurrenteEntity
import com.yunta.app.data.local.entity.MovimientoEntity
import com.yunta.app.domain.model.GrupoPresupuesto
import com.yunta.app.domain.model.MedioPago
import com.yunta.app.domain.model.OrigenMovimiento
import com.yunta.app.domain.model.TipoMovimiento
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class MapeadoresTest {

    /** Firestore devuelve todos los enteros como Long; esto lo imita. */
    private fun comoFirestore(mapa: Map<String, Any?>): Map<String, Any?> =
        mapa.mapValues { (_, valor) -> if (valor is Int) valor.toLong() else valor }

    @Test
    fun categoriaConGrupoVuelveIgual() {
        val categoria = CategoriaEntity(7, "Comida", TipoMovimiento.GASTO, GrupoPresupuesto.NECESIDAD, visible = false)
        assertEquals(categoria, comoFirestore(categoria.aMapa()).aCategoria())
    }

    @Test
    fun categoriaDeIngresoSinGrupoVuelveIgual() {
        val categoria = CategoriaEntity(2, "Sueldo", TipoMovimiento.INGRESO, null)
        assertEquals(categoria, comoFirestore(categoria.aMapa()).aCategoria())
    }

    @Test
    fun movimientoConUbicacionVuelveIgual() {
        val movimiento = MovimientoEntity(
            id = 15,
            tipo = TipoMovimiento.GASTO,
            montoCentimos = 1250,
            categoriaId = 7,
            fecha = LocalDate.parse("2026-11-26"),
            medioPago = MedioPago.YAPE_PLIN,
            nota = "Almuerzo",
            origen = OrigenMovimiento.VOZ,
            latitud = -12.0464,
            longitud = -77.0428,
        )
        assertEquals(movimiento, comoFirestore(movimiento.aMapa()).aMovimiento())
    }

    @Test
    fun movimientoSinUbicacionConservaLatitudYLongitudNulas() {
        val movimiento = MovimientoEntity(
            id = 3,
            tipo = TipoMovimiento.INGRESO,
            montoCentimos = 300_000,
            categoriaId = 2,
            fecha = LocalDate.parse("2026-11-01"),
            medioPago = MedioPago.EFECTIVO,
            nota = "",
            origen = OrigenMovimiento.MANUAL,
        )
        val mapa = movimiento.aMapa()
        assertEquals(true, mapa.containsKey("latitud"))
        val vuelta = comoFirestore(mapa).aMovimiento()
        assertNull(vuelta.latitud)
        assertNull(vuelta.longitud)
        assertEquals(movimiento, vuelta)
    }

    @Test
    fun latitudEnteraDeFirestoreSeLeeComoDecimal() {
        val mapa = MovimientoEntity(
            id = 1, tipo = TipoMovimiento.GASTO, montoCentimos = 1, categoriaId = 1,
            fecha = LocalDate.parse("2026-01-01"), medioPago = MedioPago.TARJETA, nota = "",
            origen = OrigenMovimiento.CHAT, latitud = 0.0, longitud = 0.0,
        ).aMapa() + mapOf("latitud" to 0L)
        assertEquals(0.0, mapa.aMovimiento().latitud!!, 0.0)
    }

    @Test
    fun gastoRecurrenteVuelveIgualConYSinUltimoMes() {
        val aplicado = GastoRecurrenteEntity(4, 85_000, 9, MedioPago.TARJETA, 5, "Alquiler", true, "2026-10")
        val pendiente = aplicado.copy(id = 5, ultimoMesAplicado = null, activo = false)
        assertEquals(aplicado, comoFirestore(aplicado.aMapa()).aGastoRecurrente())
        assertEquals(pendiente, comoFirestore(pendiente.aMapa()).aGastoRecurrente())
    }

    @Test
    fun diaSinGastoVuelveIgual() {
        val dia = DiaSinGastoEntity(LocalDate.parse("2026-11-20"))
        assertEquals(dia, dia.aMapa().aDiaSinGasto())
    }

    @Test
    fun ajustesVuelvenIgual() {
        val ajustes = AjustesEntity(
            ingresoMensualCentimos = 250_000,
            diaInicioPeriodo = 28,
            pctNecesidades = 50,
            pctGustos = 30,
            pctAhorro = 20,
            horaRecordatorio = 1230,
            recordatorioActivo = false,
            vozActivada = false,
        )
        assertEquals(ajustes, comoFirestore(ajustes.aMapa()).aAjustes())
    }

    @Test
    fun cadaDocumentoUsaSuIdLocalYAjustesVaEnConfig() {
        val datos = DatosRespaldo(
            categorias = listOf(CategoriaEntity(7, "Comida", TipoMovimiento.GASTO, GrupoPresupuesto.GUSTO)),
            movimientos = emptyList(),
            gastosRecurrentes = emptyList(),
            diasSinGasto = listOf(DiaSinGastoEntity(LocalDate.parse("2026-11-20"))),
            ajustes = AjustesEntity(1, 1000, 1, 50, 30, 20),
        )
        val ids = datos.aOperaciones().map { it.coleccion to it.id }
        assertEquals(
            listOf(
                Colecciones.CATEGORIAS to "7",
                Colecciones.DIAS_SIN_GASTO to "2026-11-20",
                Colecciones.CONFIG to Colecciones.ID_DOC_AJUSTES,
            ),
            ids,
        )
    }

    @Test
    fun documentosRemotosSeConviertenEnDatosLocales() {
        val categoria = CategoriaEntity(7, "Comida", TipoMovimiento.GASTO, GrupoPresupuesto.NECESIDAD)
        val remotos = DocumentosRemotos(
            categorias = listOf(comoFirestore(categoria.aMapa())),
            movimientos = emptyList(),
            gastosRecurrentes = emptyList(),
            diasSinGasto = emptyList(),
            ajustes = null,
        )
        assertEquals(listOf(categoria), remotos.aDatos().categorias)
        assertNull(remotos.aDatos().ajustes)
    }
}
