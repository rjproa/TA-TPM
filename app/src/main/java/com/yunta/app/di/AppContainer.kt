package com.yunta.app.di

import android.content.Context
import com.yunta.app.data.local.YuntaDatabase
import com.yunta.app.data.repository.AjustesRepository
import com.yunta.app.data.repository.AjustesRepositoryRoom
import com.yunta.app.data.repository.CategoriaRepository
import com.yunta.app.data.repository.CategoriaRepositoryRoom
import com.yunta.app.data.repository.MovimientoRepository
import com.yunta.app.data.repository.MovimientoRepositoryRoom

/** Crea una sola vez los objetos que comparten las pantallas. */
class AppContainer(context: Context) {
    private val database = YuntaDatabase.crear(context)

    val movimientoRepository: MovimientoRepository = MovimientoRepositoryRoom(database.movimientoDao())
    val categoriaRepository: CategoriaRepository = CategoriaRepositoryRoom(database.categoriaDao())
    val ajustesRepository: AjustesRepository = AjustesRepositoryRoom(database.ajustesDao())
}
