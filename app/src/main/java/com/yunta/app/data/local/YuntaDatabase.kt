package com.yunta.app.data.local

import android.content.Context
import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.yunta.app.data.local.dao.AjustesDao
import com.yunta.app.data.local.dao.CategoriaDao
import com.yunta.app.data.local.dao.DiaSinGastoDao
import com.yunta.app.data.local.dao.GastoRecurrenteDao
import com.yunta.app.data.local.dao.MensajeChatDao
import com.yunta.app.data.local.dao.MovimientoDao
import com.yunta.app.data.local.dao.RespaldoDao
import com.yunta.app.data.local.dao.ResumenDao
import com.yunta.app.data.local.entity.AjustesEntity
import com.yunta.app.data.local.entity.CategoriaEntity
import com.yunta.app.data.local.entity.DiaSinGastoEntity
import com.yunta.app.data.local.entity.GastoRecurrenteEntity
import com.yunta.app.data.local.entity.MensajeChatEntity
import com.yunta.app.data.local.entity.MovimientoEntity

@Database(
    entities = [
        CategoriaEntity::class,
        MovimientoEntity::class,
        AjustesEntity::class,
        DiaSinGastoEntity::class,
        GastoRecurrenteEntity::class,
        MensajeChatEntity::class,
    ],
    version = 6,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3),
        AutoMigration(from = 3, to = 4),
        AutoMigration(from = 4, to = 5),
        AutoMigration(from = 5, to = 6),
    ],
    exportSchema = true,
)
@TypeConverters(Convertidores::class)
abstract class YuntaDatabase : RoomDatabase() {

    abstract fun categoriaDao(): CategoriaDao
    abstract fun movimientoDao(): MovimientoDao
    abstract fun ajustesDao(): AjustesDao
    abstract fun diaSinGastoDao(): DiaSinGastoDao
    abstract fun gastoRecurrenteDao(): GastoRecurrenteDao
    abstract fun resumenDao(): ResumenDao
    abstract fun mensajeChatDao(): MensajeChatDao
    abstract fun respaldoDao(): RespaldoDao

    companion object {
        fun crear(context: Context): YuntaDatabase =
            Room.databaseBuilder(context, YuntaDatabase::class.java, "yunta.db")
                .addCallback(CargarCategoriasIniciales)
                .build()
    }

    private object CargarCategoriasIniciales : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            CategoriasIniciales.lista.forEach { semilla ->
                db.execSQL(
                    "INSERT INTO categorias (nombre, tipo, grupo, visible) VALUES (?, ?, ?, 1)",
                    arrayOf(semilla.nombre, semilla.tipo.name, semilla.grupo?.name),
                )
            }
        }
    }
}
