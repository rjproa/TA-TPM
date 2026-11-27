package com.yunta.app

import android.app.Application
import com.yunta.app.di.AppContainer
import com.yunta.app.trabajo.Notificaciones

class YuntaApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }

    override fun onCreate() {
        super.onCreate()
        Notificaciones.crearCanal(this)
    }
}
