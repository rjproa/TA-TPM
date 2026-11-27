package com.yunta.app.data.local

import com.yunta.app.domain.model.GrupoPresupuesto
import com.yunta.app.domain.model.GrupoPresupuesto.AHORRO
import com.yunta.app.domain.model.GrupoPresupuesto.GUSTO
import com.yunta.app.domain.model.GrupoPresupuesto.NECESIDAD
import com.yunta.app.domain.model.TipoMovimiento
import com.yunta.app.domain.model.TipoMovimiento.GASTO
import com.yunta.app.domain.model.TipoMovimiento.INGRESO

/** Se cargan una sola vez, al crear la base de datos. El usuario puede editarlas u ocultarlas. */
object CategoriasIniciales {

    data class Semilla(val nombre: String, val tipo: TipoMovimiento, val grupo: GrupoPresupuesto?)

    val lista = listOf(
        Semilla("Sueldo", INGRESO, null),
        Semilla("Otros ingresos", INGRESO, null),
        Semilla("Comida", GASTO, NECESIDAD),
        Semilla("Transporte", GASTO, NECESIDAD),
        Semilla("Alquiler", GASTO, NECESIDAD),
        Semilla("Servicios", GASTO, NECESIDAD),
        Semilla("Salud", GASTO, NECESIDAD),
        Semilla("Educación", GASTO, NECESIDAD),
        Semilla("Ropa", GASTO, GUSTO),
        Semilla("Ocio", GASTO, GUSTO),
        Semilla("Suscripciones", GASTO, GUSTO),
        Semilla("Ahorro", GASTO, AHORRO),
    )
}
