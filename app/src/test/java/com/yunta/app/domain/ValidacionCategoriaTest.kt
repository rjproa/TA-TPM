package com.yunta.app.domain

import com.yunta.app.domain.model.Categoria
import com.yunta.app.domain.model.GrupoPresupuesto
import com.yunta.app.domain.model.TipoMovimiento
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidacionCategoriaTest {

    private val existentes = listOf(
        Categoria(1, "Comida", TipoMovimiento.GASTO, GrupoPresupuesto.NECESIDAD),
        Categoria(2, "Sueldo", TipoMovimiento.INGRESO),
    )

    @Test
    fun nombreValido_sinErrores() {
        val errores = validarCategoria("Mascotas", TipoMovimiento.GASTO, GrupoPresupuesto.GUSTO, existentes)
        assertFalse(errores.hayErrores)
    }

    @Test
    fun nombreVacioOLargo_seRechaza() {
        assertEquals(ErrorNombreCategoria.VACIO, validarCategoria("   ", TipoMovimiento.INGRESO, null, existentes).nombre)
        val largo = "x".repeat(LARGO_MAXIMO_NOMBRE_CATEGORIA + 1)
        assertEquals(ErrorNombreCategoria.MUY_LARGO, validarCategoria(largo, TipoMovimiento.INGRESO, null, existentes).nombre)
    }

    @Test
    fun nombreRepetido_noDistingueMayusculasNiEspacios() {
        val errores = validarCategoria("  comida ", TipoMovimiento.GASTO, GrupoPresupuesto.NECESIDAD, existentes)
        assertEquals(ErrorNombreCategoria.REPETIDO, errores.nombre)
    }

    @Test
    fun mismoNombreEnOtroTipo_sePermite() {
        assertNull(validarCategoria("Comida", TipoMovimiento.INGRESO, null, existentes).nombre)
    }

    @Test
    fun editarSinCambiarElNombre_noCuentaComoRepetido() {
        assertNull(validarCategoria("Comida", TipoMovimiento.GASTO, GrupoPresupuesto.NECESIDAD, existentes, idActual = 1).nombre)
    }

    @Test
    fun gastoSinGrupo_seRechaza_ingresoSinGrupo_no() {
        assertTrue(validarCategoria("Regalos", TipoMovimiento.GASTO, null, existentes).faltaGrupo)
        assertFalse(validarCategoria("Bonos", TipoMovimiento.INGRESO, null, existentes).faltaGrupo)
    }
}
