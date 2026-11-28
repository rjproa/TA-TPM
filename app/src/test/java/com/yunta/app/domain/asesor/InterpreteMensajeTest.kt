package com.yunta.app.domain.asesor

import com.yunta.app.domain.asesor.model.Intencion
import com.yunta.app.domain.model.Categoria
import com.yunta.app.domain.model.GrupoPresupuesto
import com.yunta.app.domain.model.TipoMovimiento
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class InterpreteMensajeTest {

    private val hoy = LocalDate.parse("2026-11-26")

    private fun gasto(id: Long, nombre: String, visible: Boolean = true) =
        Categoria(id, nombre, TipoMovimiento.GASTO, GrupoPresupuesto.NECESIDAD, visible)

    private val comida = gasto(1, "Comida")
    private val transporte = gasto(2, "Transporte")
    private val servicios = gasto(3, "Servicios")
    private val suscripciones = gasto(4, "Suscripciones")
    private val ocio = gasto(5, "Ocio")
    private val ropa = gasto(6, "Ropa")
    private val categorias = listOf(comida, transporte, servicios, suscripciones, ocio, ropa)

    private fun interpretar(mensaje: String, lista: List<Categoria> = categorias) =
        InterpreteMensaje.interpretar(mensaje, lista, hoy)

    private fun registro(mensaje: String, lista: List<Categoria> = categorias) =
        interpretar(mensaje, lista) as Intencion.RegistrarGasto

    @Test
    fun gastoConNombreDeCategoria() {
        val r = registro("gasté 30 soles en comida")
        assertEquals(3000L, r.montoCentimos)
        assertEquals(comida, r.categoria)
        assertEquals(hoy, r.fecha)
    }

    @Test
    fun aceptaMontoConPunto() {
        val r = registro("gaste 12.50 en taxi")
        assertEquals(1250L, r.montoCentimos)
        assertEquals(transporte, r.categoria)
    }

    @Test
    fun aceptaMontoConComaDecimal() {
        assertEquals(3050L, registro("gasté 30,50 en menú").montoCentimos)
    }

    @Test
    fun aceptaMontoConSimboloDeSoles() {
        assertEquals(4500L, registro("pagué S/ 45 de luz").montoCentimos)
        assertEquals(4500L, registro("pagué s/45 de luz").montoCentimos)
    }

    @Test
    fun aceptaLucasComoSoles() {
        assertEquals(3000L, registro("gasté 30 lucas en pollo").montoCentimos)
    }

    @Test
    fun aceptaComaDeMiles() {
        assertEquals(150000L, registro("pagué 1,500 de alquiler").montoCentimos)
    }

    @Test
    fun ayerRestaUnDia() {
        val r = registro("ayer gasté 15 en menú")
        assertEquals(hoy.minusDays(1), r.fecha)
        assertEquals(comida, r.categoria)
    }

    @Test
    fun anteayerRestaDosDias() {
        assertEquals(hoy.minusDays(2), registro("anteayer gasté 8 en micro").fecha)
    }

    @Test
    fun fechaAlInicioSinVerboTambienCuenta() {
        val r = registro("hoy 20 en pasajes")
        assertEquals(2000L, r.montoCentimos)
        assertEquals(transporte, r.categoria)
    }

    @Test
    fun sinonimosApuntanALaCategoriaCorrecta() {
        assertEquals(suscripciones, registro("pagué 35 de netflix").categoria)
        assertEquals(ocio, registro("gasté 40 en el cine").categoria)
        assertEquals(ropa, registro("compré unas zapatillas por 120").categoria)
        assertEquals(servicios, registro("pagué 60 de internet").categoria)
    }

    @Test
    fun sinCategoriaReconocidaQuedaEnNulo() {
        val r = registro("gasté 25 soles")
        assertEquals(2500L, r.montoCentimos)
        assertNull(r.categoria)
    }

    @Test
    fun usaElNombreQueElUsuarioLePusoALaCategoria() {
        val propia = gasto(9, "Mascotas")
        assertEquals(propia, registro("gasté 50 en mascotas", categorias + propia).categoria)
    }

    @Test
    fun noOfreceCategoriasOcultasNiDeIngreso() {
        val oculta = categorias.map { if (it.id == 2L) it.copy(visible = false) else it }
        assertNull(registro("gasté 10 en taxi", oculta).categoria)
        val sueldo = Categoria(10, "Sueldo", TipoMovimiento.INGRESO)
        assertNull(registro("gasté 10 en sueldo", categorias + sueldo).categoria)
    }

    @Test
    fun preguntarSiSePuedeComprarNoEsRegistro() {
        assertEquals(Intencion.Pregunta, interpretar("¿puedo comprarme un polo de 60 soles?"))
        assertEquals(Intencion.Pregunta, interpretar("puedo comprar un polo de 60 soles"))
    }

    @Test
    fun preguntaSobreElSaldoEsPregunta() {
        assertEquals(Intencion.Pregunta, interpretar("¿Cuánto me queda este mes?"))
        assertEquals(Intencion.Pregunta, interpretar("cuanto he gastado en comida"))
    }

    @Test
    fun planesFuturosNoSeRegistran() {
        assertEquals(Intencion.Pregunta, interpretar("voy a gastar 100 en ropa"))
        assertEquals(Intencion.Pregunta, interpretar("quiero comprar zapatillas de 200"))
    }

    @Test
    fun negacionesNoSeRegistran() {
        assertEquals(Intencion.Pregunta, interpretar("no gasté 30 en comida"))
    }

    @Test
    fun sinMontoNoHayRegistro() {
        assertEquals(Intencion.Pregunta, interpretar("gasté en comida"))
        assertEquals(Intencion.Pregunta, interpretar("hola yunta"))
    }

    @Test
    fun montoSinVerboNiFechaNoEsRegistro() {
        assertTrue(interpretar("mi sueldo es 2500") is Intencion.Pregunta)
    }
}
