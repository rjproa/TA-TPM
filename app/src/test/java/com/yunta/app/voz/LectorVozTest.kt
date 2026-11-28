package com.yunta.app.voz

import org.junit.Assert.assertEquals
import org.junit.Test

class LectorVozTest {

    @Test
    fun quitaNegritasCursivasYTitulos() {
        assertEquals("Te quedan 200 soles este mes",limpiarTextoParaVoz("Te quedan **S/ 200.00** este *mes*"))
        assertEquals("Resumen", limpiarTextoParaVoz("## Resumen"))
    }

    @Test
    fun quitaVinetasYConservaElTexto() {
        assertEquals("Comida Transporte", limpiarTextoParaVoz("- Comida\n- Transporte"))
    }

    @Test
    fun enlacesQuedanSoloConSuTexto() {
        assertEquals("mira esto", limpiarTextoParaVoz("mira [esto](https://ejemplo.com)"))
    }

    @Test
    fun quitaEmojis() {
        assertEquals("Buen trabajo", limpiarTextoParaVoz("Buen trabajo 🎉👍"))
        assertEquals("Ahorra", limpiarTextoParaVoz("Ahorra ✅"))
    }

    @Test
    fun conservaTildesYSignos() {
        assertEquals("¿Cuánto gasté en comida?", limpiarTextoParaVoz("¿Cuánto gasté en comida?"))
    }

    @Test
    fun textoSoloDeFormato_quedaVacio() {
        assertEquals("", limpiarTextoParaVoz(" ** 🎉 ** "))
    }

    @Test
    fun montosSeLeenComoSoles() {
        assertEquals("1074 soles con 50 céntimos", limpiarTextoParaVoz("S/ 1,074.50"))
        assertEquals("20 soles", limpiarTextoParaVoz("S/ 20.00"))
        assertEquals("un sol", limpiarTextoParaVoz("S/ 1.00"))
        assertEquals("50 céntimos", limpiarTextoParaVoz("S/ 0.50"))
        assertEquals("un sol con un céntimo", limpiarTextoParaVoz("S/ 1.01"))
    }

    @Test
    fun montosAdmitenSinEspacioYEnMedioDeTexto() {
        assertEquals("Te quedan 200 soles este mes", limpiarTextoParaVoz("Te quedan **S/200.00** este mes"))
        assertEquals("Gasté 5 soles.", limpiarTextoParaVoz("Gasté S/ 5."))
    }

    @Test
    fun montosNegativos_seLeenConMenos() {
        assertEquals("menos 55 soles", limpiarTextoParaVoz("-S/ 55.00"))
        assertEquals("menos 55 soles", limpiarTextoParaVoz("S/ -55.00"))
    }
}
