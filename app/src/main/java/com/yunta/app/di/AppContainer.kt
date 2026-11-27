package com.yunta.app.di

import android.content.Context
import com.yunta.app.data.local.YuntaDatabase
import com.yunta.app.data.repository.AjustesRepository
import com.yunta.app.data.repository.AjustesRepositoryRoom
import com.yunta.app.data.repository.CategoriaRepository
import com.yunta.app.data.repository.CategoriaRepositoryRoom
import com.yunta.app.data.repository.GastoRecurrenteRepository
import com.yunta.app.data.repository.GastoRecurrenteRepositoryRoom
import com.yunta.app.data.repository.MovimientoRepository
import com.yunta.app.data.repository.MovimientoRepositoryRoom
import com.yunta.app.data.repository.RachaRepository
import com.yunta.app.data.repository.RachaRepositoryRoom
import com.yunta.app.data.repository.ResumenRepository
import com.yunta.app.data.repository.ResumenRepositoryRoom
import com.yunta.app.trabajo.ProgramadorTareas
import com.yunta.app.ubicacion.ProveedorUbicacion
import com.yunta.app.ubicacion.ProveedorUbicacionFused

/** Crea una sola vez los objetos que comparten las pantallas. */
class AppContainer(context: Context) {
    private val database = YuntaDatabase.crear(context)

    val programador = ProgramadorTareas(context)

    val movimientoRepository: MovimientoRepository = MovimientoRepositoryRoom(database.movimientoDao())
    val categoriaRepository: CategoriaRepository = CategoriaRepositoryRoom(database.categoriaDao())
    val ajustesRepository: AjustesRepository = AjustesRepositoryRoom(database.ajustesDao())
    val rachaRepository: RachaRepository = RachaRepositoryRoom(database.movimientoDao(), database.diaSinGastoDao())
    val gastoRecurrenteRepository: GastoRecurrenteRepository = GastoRecurrenteRepositoryRoom(database)
    val resumenRepository: ResumenRepository = ResumenRepositoryRoom(database.resumenDao())
    val proveedorUbicacion: ProveedorUbicacion = ProveedorUbicacionFused(context)
}
