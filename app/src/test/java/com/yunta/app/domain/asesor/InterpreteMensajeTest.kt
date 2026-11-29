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

    private fun fechaDe(mensaje: String, hoyFijo: LocalDate = hoy): LocalDate =
        (InterpreteMensaje.interpretar(mensaje, categorias, hoyFijo) as Intencion.RegistrarGasto).fecha

    @Test
    fun haceNDiasConCifra() {
        val r = registro("hace 3 días gasté 5 en comida")
        assertEquals(hoy.minusDays(3), r.fecha)
        assertEquals(500L, r.montoCentimos)
        assertEquals(hoy.minusDays(1), fechaDe("hace 1 dia gasté 5 en comida"))
        assertEquals(hoy.minusDays(10), fechaDe("gasté 8 en comida hace 10 dias"))
    }

    @Test
    fun haceNDiasConPalabra() {
        assertEquals(hoy.minusDays(2), fechaDe("hace dos días gasté 5 en comida"))
        assertEquals(hoy.minusDays(1), fechaDe("hace un día gasté 5 en comida"))
        assertEquals(hoy.minusDays(10), fechaDe("hace diez dias pagué 40 de luz"))
    }

    @Test
    fun diaDeLaSemanaTomaLaFechaMasRecienteAnterior() {
        // 2026-11-26 es jueves
        assertEquals(LocalDate.parse("2026-11-23"), fechaDe("el lunes gasté 20 en comida"))
        assertEquals(LocalDate.parse("2026-11-24"), fechaDe("el martes pasado gasté 20 en comida"))
        assertEquals(LocalDate.parse("2026-11-25"), fechaDe("gasté 20 en comida el miércoles"))
        assertEquals(LocalDate.parse("2026-11-25"), fechaDe("el miercoles gasté 20 en comida"))
        assertEquals(LocalDate.parse("2026-11-21"), fechaDe("sábado gasté 20 en comida"))
        assertEquals(LocalDate.parse("2026-11-21"), fechaDe("sabado gasté 20 en comida"))
        assertEquals(LocalDate.parse("2026-11-22"), fechaDe("el domingo gasté 20 en comida"))
        assertEquals(LocalDate.parse("2026-11-20"), fechaDe("el viernes gasté 20 en comida"))
    }

    @Test
    fun siHoyEsEseDiaDeLaSemanaSonSieteDiasAtras() {
        val lunes = LocalDate.parse("2026-11-23")
        assertEquals(lunes.minusDays(7), fechaDe("el lunes gasté 20 en comida", lunes))
        assertEquals(hoy.minusDays(7), fechaDe("el jueves gasté 20 en comida"))
    }

    @Test
    fun diaDelMesActualSiYaPasoOEsHoy() {
        assertEquals(LocalDate.parse("2026-11-25"), fechaDe("el 25 gasté 30 en comida"))
        assertEquals(LocalDate.parse("2026-11-10"), fechaDe("el día 10 gasté 30 en comida"))
        assertEquals(hoy, fechaDe("el 26 gasté 30 en comida"))
    }

    @Test
    fun diaDelMesDelMesAnteriorSiTodaviaNoLlego() {
        assertEquals(LocalDate.parse("2026-10-28"), fechaDe("el 28 gasté 30 en comida"))
        assertEquals(LocalDate.parse("2026-10-31"), fechaDe("el 31 gasté 30 en comida"))
        assertEquals(LocalDate.parse("2026-11-28"), fechaDe("el día 28 gasté 5 en comida", LocalDate.parse("2026-12-05")))
    }

    @Test
    fun cambioDeAnioAlRetrocederUnMes() {
        val enero = LocalDate.parse("2027-01-05")
        assertEquals(LocalDate.parse("2026-12-28"), fechaDe("el 28 gasté 30 en comida", enero))
    }

    @Test
    fun diaQueNoExisteEnElMesUsaHoy() {
        val diciembre = LocalDate.parse("2026-12-05")
        assertEquals(diciembre, fechaDe("el 31 gasté 30 en comida", diciembre))
        assertEquals(hoy, fechaDe("el 0 gasté 30 en comida"))
        assertEquals(hoy, fechaDe("el 45 gasté 30 en comida"))
    }

    @Test
    fun elMontoNoSeTomaComoDia() {
        val r = registro("gasté 25 en comida")
        assertEquals(hoy, r.fecha)
        assertEquals(2500L, r.montoCentimos)
        assertEquals(hoy, fechaDe("gasté 31 en comida"))
        assertEquals(hoy, fechaDe("hoy 25 en comida"))
    }

    @Test
    fun diaYMontoJuntos() {
        val r = registro("el 20 gasté 25 en comida")
        assertEquals(LocalDate.parse("2026-11-20"), r.fecha)
        assertEquals(2500L, r.montoCentimos)
    }

    @Test
    fun fechaRelativaAlInicioRegistraSinVerbo() {
        val r = registro("el lunes 20 en pasajes")
        assertEquals(LocalDate.parse("2026-11-23"), r.fecha)
        assertEquals(2000L, r.montoCentimos)
        assertEquals(transporte, r.categoria)
    }

    @Test
    fun fechaDeMasDeSesentaDiasUsaHoy() {
        assertEquals(hoy.minusDays(60), fechaDe("hace 60 días gasté 5 en comida"))
        assertEquals(hoy, fechaDe("hace 61 días gasté 5 en comida"))
        assertEquals(hoy, fechaDe("hace 400 días gasté 5 en comida"))
    }

    @Test
    fun nuncaDaFechaFutura() {
        listOf(
            "el lunes", "el martes", "el viernes", "el domingo", "el 1", "el 15", "el 30", "el 31", "hace 1 día",
        ).forEach { expresion ->
            assertTrue(expresion, !fechaDe("$expresion gasté 5 en comida").isAfter(hoy))
        }
    }

    @Test
    fun ayerYAnteayerSiguenFuncionando() {
        assertEquals(hoy.minusDays(1), fechaDe("ayer gasté 5 en comida"))
        assertEquals(hoy.minusDays(2), fechaDe("anteayer gasté 5 en comida"))
    }
}
