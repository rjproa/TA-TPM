package com.yunta.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.yunta.app.data.local.entity.AjustesEntity
import com.yunta.app.data.local.entity.CategoriaEntity
import com.yunta.app.data.local.entity.DiaSinGastoEntity
import com.yunta.app.data.local.entity.GastoRecurrenteEntity
import com.yunta.app.data.local.entity.MovimientoEntity

/** Lectura y reemplazo completo de los datos que se respaldan en la nube. */
@Dao
interface RespaldoDao {

    @Query("SELECT * FROM categorias")
    suspend fun categorias(): List<CategoriaEntity>

    @Query("SELECT * FROM movimientos")
    suspend fun movimientos(): List<MovimientoEntity>

    @Query("SELECT * FROM gastos_recurrentes")
    suspend fun gastosRecurrentes(): List<GastoRecurrenteEntity>

    @Query("SELECT * FROM dias_sin_gasto")
    suspend fun diasSinGasto(): List<DiaSinGastoEntity>

    @Query("SELECT * FROM ajustes WHERE id = 1")
    suspend fun ajustes(): AjustesEntity?

    @Query("SELECT COUNT(*) FROM movimientos")
    suspend fun contarMovimientos(): Int

    @Query("DELETE FROM movimientos")
    suspend fun borrarMovimientos()

    @Query("DELETE FROM gastos_recurrentes")
    suspend fun borrarGastosRecurrentes()

    @Query("DELETE FROM categorias")
    suspend fun borrarCategorias()

    @Query("DELETE FROM dias_sin_gasto")
    suspend fun borrarDiasSinGasto()

    @Query("DELETE FROM ajustes")
    suspend fun borrarAjustes()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarCategorias(categorias: List<CategoriaEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarMovimientos(movimientos: List<MovimientoEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarGastosRecurrentes(gastos: List<GastoRecurrenteEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarDiasSinGasto(dias: List<DiaSinGastoEntity>)

    @Upsert
    suspend fun guardarAjustes(ajustes: AjustesEntity)
}
