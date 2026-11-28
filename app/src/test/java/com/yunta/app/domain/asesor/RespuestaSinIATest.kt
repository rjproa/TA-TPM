package com.yunta.app.domain.asesor

import com.yunta.app.domain.Periodo
import com.yunta.app.domain.EstadoGrupo
import com.yunta.app.domain.EstadoPresupuesto
import com.yunta.app.domain.model.GrupoPresupuesto
import com.yunta.app.domain.model.Racha
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class RespuestaSinIATest {

    private val hoy = LocalDate.parse("2026-11-26")

    private fun contexto(gustosGastados: Long = 10_000L, dias: Int = 10): ContextoFinanciero {
        // Ingreso de S/ 2,000: gustos tiene S/ 600 asignados.
        val grupos = listOf(
            EstadoGrupo(GrupoPresupuesto.NECESIDAD, 100_000, 50_000),
            EstadoGrupo(GrupoPresupuesto.GUSTO, 60_000, gustosGastados),
            EstadoGrupo(GrupoPresupuesto.AHORRO, 40_000, 0),
        )
        val presupuesto = EstadoPresupuesto(
            periodo = Periodo(hoy.minusDays(19), hoy.plusDays(dias - 1L)),
            ingresoMensualCentimos = 200_000,
            grupos = grupos,
            gastadoTotalCentimos = grupos.sumOf { it.gastadoCentimos },
        )
        return ContextoFinanciero(hoy, presupuesto, dias, emptyList(), Racha(2, 4))
    }

    @Test
    fun avisaQueNoSePudoConsultarAYunta() {
        val texto = respuestaSinIA("hola", contexto())
        assertTrue(texto.contains("no pude consultar a Yunta"))
    }

    @Test
    fun sinGrupoDaElDisponibleTotalYLosDias() {
        val texto = respuestaSinIA("¿cuánto me queda?", contexto())
        assertTrue(texto, texto.contains("S/ 1,400.00 en total"))
        assertTrue(texto, texto.contains("Faltan 10 días para tu cobro."))
    }

    @Test
    fun conGustosYMontoQueAlcanzaMuestraLoQueSobra() {
        val texto = respuestaSinIA("¿puedo comprarme un polo de 60 soles?", contexto())
        assertTrue(texto, texto.contains("te quedan S/ 500.00 en Gustos"))
        assertTrue(texto, texto.contains("con S/ 60.00 te quedarías en S/ 440.00"))
    }

    @Test
    fun conGustosYMontoQueNoAlcanzaMuestraElExceso() {
        val texto = respuestaSinIA("¿me compro un polo de 60 soles?", contexto(gustosGastados = 58_000))
        assertTrue(texto, texto.contains("te quedan S/ 20.00 en Gustos"))
        assertTrue(texto, texto.contains("te pasarías por S/ 40.00"))
    }

    @Test
    fun conGastosYaPasadosDelLimiteNoDiceQueQuedaDinero() {
        val texto = respuestaSinIA("quiero comprar ropa de 30", contexto(gustosGastados = 65_000))
        assertTrue(texto, texto.contains("en Gustos ya no te queda nada"))
        assertTrue(texto, texto.contains("te pasarías por S/ 80.00"))
    }

    @Test
    fun grupoSinMontoDaLoQueQuedaDelLimite() {
        val texto = respuestaSinIA("cómo voy en gustos", contexto())
        assertTrue(texto, texto.contains("en Gustos te quedan S/ 500.00 de S/ 600.00"))
    }

    @Test
    fun conUnSoloDiaUsaElSingular() {
        val texto = respuestaSinIA("cuanto me queda", contexto(dias = 1))
        assertTrue(texto, texto.contains("Falta 1 día para tu cobro."))
    }

    @Test
    fun sinPresupuestoConfiguradoPideConfigurarlo() {
        val texto = respuestaSinIA("cuanto me queda", null)
        assertTrue(texto.contains("Ajustes"))
        assertFalse(texto.contains("S/"))
    }
}
