package com.yunta.app.trabajo

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Resources
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.yunta.app.MainActivity
import com.yunta.app.R
import com.yunta.app.domain.aSoles
import com.yunta.app.domain.model.GastoAplicado

object Notificaciones {
    const val CANAL_RECORDATORIOS = "recordatorios"
    const val ID_RECORDATORIO = 1
    const val ID_RECURRENTES = 2

    /** El permiso se pide una sola vez por proceso. */
    var permisoSolicitadoEnProceso = false

    fun crearCanal(context: Context) {
        val canal = NotificationChannel(
            CANAL_RECORDATORIOS,
            context.getString(R.string.canal_recordatorios),
            NotificationManager.IMPORTANCE_DEFAULT,
        )
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
    }

    fun permisoConcedido(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    fun notificar(context: Context, id: Int, titulo: String, texto: String) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
        ) return
        val abrirApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val notificacion = NotificationCompat.Builder(context, CANAL_RECORDATORIOS)
            .setSmallIcon(R.drawable.ic_notificacion)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .setContentIntent(abrirApp)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(id, notificacion)
    }
}

/** «Se registró Alquiler: S/ 700.00» o «Se registraron 2 gastos fijos». */
fun textoGastosAplicados(recursos: Resources, aplicados: List<GastoAplicado>): String =
    if (aplicados.size == 1) {
        recursos.getString(R.string.recurrentes_registrado, aplicados[0].categoria, aplicados[0].montoCentimos.aSoles())
    } else {
        recursos.getQuantityString(R.plurals.recurrentes_registrados, aplicados.size, aplicados.size)
    }