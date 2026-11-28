package com.yunta.app.domain.asesor

import com.yunta.app.domain.asesor.model.AutorMensaje
import com.yunta.app.domain.asesor.model.AutorTurno
import com.yunta.app.domain.asesor.model.MensajeChat
import com.yunta.app.domain.model.Ajustes
import com.yunta.app.domain.model.Categoria
import com.yunta.app.domain.model.GrupoPresupuesto
import com.yunta.app.domain.model.MedioPago
import com.yunta.app.domain.model.Movimiento
import com.yunta.app.domain.model.TipoMovimiento
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ContextoYHistorialTest {

    private val hoy = LocalDate.parse("2026-11-26")
    private val comida = Categoria(1, "Comida", TipoMovimiento.GASTO, GrupoPresupuesto.NECESIDAD)
    private val ropa = Categoria(2, "Ropa", TipoMovimiento.GASTO, GrupoPresupuesto.GUSTO)
    private val ajustes = Ajustes(ingresoMensualCentimos = 200_000, diaInicioPeriodo = 15)

    private fun gasto(categoria: Categoria, centimos: Long, fecha: LocalDate, nota: String = "") =
        Movimiento(
            tipo = TipoMovimiento.GASTO,
            montoCentimos = centimos,
            categoria = categoria,
            fecha = fecha,
            medioPago = MedioPago.EFECTIVO,
            nota = nota,
        )

    @Test
    fun elContextoSoloCuentaElPeriodoYOrdenaLasCategorias() {
        val movimientos = listOf(
            gasto(comida, 5_000, hoy),
            gasto(ropa, 12_000, hoy.minusDays(3)),
            gasto(comida, 99_000, LocalDate.parse("2026-11-01")),
        )
        val contexto = construirContexto(ajustes, movimientos, setOf(hoy), hoy)
        assertEquals(listOf("Ropa", "Comida"), contexto.topCategorias.map { it.nombre })
        assertEquals(17_000L, contexto.presupuesto.gastadoTotalCentimos)
        assertEquals(1, contexto.racha.actual)
    }

    @Test
    fun elTextoDelContextoTieneLosNumerosPeroNoLasNotas() {
        val movimientos = listOf(gasto(comida, 5_000, hoy, nota = "cumpleaños de Lucho"))
        val texto = construirContexto(ajustes, movimientos, emptySet(), hoy).aTexto()
        assertTrue(texto, texto.contains("Ingreso mensual: S/ 2,000.00"))
        assertTrue(texto, texto.contains("- Necesidades: límite S/ 1,000.00, gastado S/ 50.00"))
        assertTrue(texto, texto.contains("- Comida: S/ 50.00"))
        assertFalse(texto, texto.contains("Lucho"))
    }

    private fun mensaje(autor: AutorMensaje, texto: String, sinIA: Boolean = false) =
        MensajeChat(autor = autor, texto = texto, fechaHora = 0, sinIA = sinIA)

    @Test
    fun elHistorialOmiteRespuestasSinIAYEmpiezaConElUsuario() {
        val historial = armarHistorial(
            listOf(
                mensaje(AutorMensaje.YUNTA, "Hola"),
                mensaje(AutorMensaje.USUARIO, "cuánto me queda"),
                mensaje(AutorMensaje.YUNTA, "respuesta propia", sinIA = true),
                mensaje(AutorMensaje.USUARIO, "y en gustos"),
            )
        )
        assertEquals(listOf(AutorTurno.USUARIO), historial.map { it.autor })
        assertEquals("cuánto me queda\ny en gustos", historial.single().texto)
    }

    @Test
    fun elHistorialSeLimitaALosUltimosMensajes() {
        val mensajes = (1..10).map {
            mensaje(if (it % 2 == 1) AutorMensaje.USUARIO else AutorMensaje.YUNTA, "m$it")
        }
        val historial = armarHistorial(mensajes, maximo = 6)
        // Los últimos seis son m5 a m10; m5 es del usuario, así que se conservan los seis.
        assertEquals(listOf("m5", "m6", "m7", "m8", "m9", "m10"), historial.map { it.texto })
    }
}
