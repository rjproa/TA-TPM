package com.yunta.app.trabajo

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.yunta.app.R
import com.yunta.app.YuntaApplication
import java.time.LocalDate

class RecurrentesWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val contenedor = (applicationContext as YuntaApplication).container
        val aplicados = contenedor.gastoRecurrenteRepository.aplicarPendientes(LocalDate.now())
        if (aplicados.isNotEmpty()) {
            Notificaciones.notificar(
                applicationContext,
                Notificaciones.ID_RECURRENTES,
                applicationContext.getString(R.string.app_name),
                textoGastosAplicados(applicationContext.resources, aplicados),
            )
        }
        return Result.success()
    }
}