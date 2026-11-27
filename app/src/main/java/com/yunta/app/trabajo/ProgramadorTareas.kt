package com.yunta.app.trabajo

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.yunta.app.domain.demoraHastaRecordatorio
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

class ProgramadorTareas(context: Context) {

    private val workManager = WorkManager.getInstance(context)

    /** Reprograma el aviso diario a la hora indicada, o lo cancela si está desactivado. */
    fun programarRecordatorio(activo: Boolean, minutosDelDia: Int) {
        if (!activo) {
            workManager.cancelUniqueWork(TRABAJO_RECORDATORIO)
            return
        }
        val pedido = PeriodicWorkRequestBuilder<RecordatorioWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(demoraHastaRecordatorio(LocalDateTime.now(), minutosDelDia))
            .build()
        workManager.enqueueUniquePeriodicWork(TRABAJO_RECORDATORIO, ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE, pedido)
    }

    fun programarRecurrentes() {
        val pedido = PeriodicWorkRequestBuilder<RecurrentesWorker>(1, TimeUnit.DAYS).build()
        workManager.enqueueUniquePeriodicWork(TRABAJO_RECURRENTES, ExistingPeriodicWorkPolicy.KEEP, pedido)
    }

    companion object {
        const val TRABAJO_RECORDATORIO = "recordatorio_diario"
        const val TRABAJO_RECURRENTES = "gastos_recurrentes"
    }
}