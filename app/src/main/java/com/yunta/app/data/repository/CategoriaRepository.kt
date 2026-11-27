package com.yunta.app.data.repository

import com.yunta.app.data.local.dao.CategoriaDao
import com.yunta.app.data.local.entity.aDominio
import com.yunta.app.data.local.entity.aEntidad
import com.yunta.app.domain.model.Categoria
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface CategoriaRepository {
    /** Todas las categorías, incluidas las ocultas. */
    val categorias: Flow<List<Categoria>>
    suspend fun agregar(categoria: Categoria)
    suspend fun actualizar(categoria: Categoria)
}

class CategoriaRepositoryRoom(private val dao: CategoriaDao) : CategoriaRepository {

    override val categorias: Flow<List<Categoria>> =
        dao.observarTodas().map { filas -> filas.map { it.aDominio() } }

    override suspend fun agregar(categoria: Categoria) {
        dao.insertar(categoria.copy(id = 0).aEntidad())
    }

    override suspend fun actualizar(categoria: Categoria) = dao.actualizar(categoria.aEntidad())
}
