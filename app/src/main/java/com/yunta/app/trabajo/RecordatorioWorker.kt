package com.yunta.app.trabajo

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.yunta.app.R
import com.yunta.app.YuntaApplication
import com.yunta.app.domain.calcularRacha
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class RecordatorioWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val contenedor = (applicationContext as YuntaApplication).container
        val ajustes = contenedor.ajustesRepository.ajustes.first()
        if (ajustes == null || !ajustes.recordatorioActivo) return Result.success()

        val hoy = LocalDate.now()
        if (contenedor.rachaRepository.hayRegistro(hoy)) return Result.success()
        if (!Notificaciones.permisoConcedido(applicationContext)) return Result.success()

        val racha = calcularRacha(contenedor.rachaRepository.diasConRegistro.first(), hoy).actual
        val recursos = applicationContext.resources
        val texto = if (racha > 0) {
            recursos.getQuantityString(R.plurals.recordatorio_con_racha, racha, racha)
        } else {
            recursos.getString(R.string.recordatorio_sin_racha)
        }
        Notificaciones.notificar(
            applicationContext,
            Notificaciones.ID_RECORDATORIO,
            recursos.getString(R.string.app_name),
            texto,
        )
        return Result.success()
    }
}