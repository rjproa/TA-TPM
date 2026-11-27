package com.yunta.app.ubicacion

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

data class Coordenadas(val latitud: Double, val longitud: Double)

/** Los ViewModel dependen de esta interfaz para poder sustituirla en las pruebas. */
interface ProveedorUbicacion {
    /** Nulo si no hay permiso, si el sistema no la entrega o si pasan 10 segundos. */
    suspend fun obtenerActual(): Coordenadas?
}

private const val TIEMPO_LIMITE_MS = 10_000L

/** Ubicación aproximada con Google Play Services; basta el permiso ACCESS_COARSE_LOCATION. */
class ProveedorUbicacionFused(context: Context) : ProveedorUbicacion {

    private val contexto = context.applicationContext
    private val cliente = LocationServices.getFusedLocationProviderClient(contexto)

    override suspend fun obtenerActual(): Coordenadas? {
        val permiso = ContextCompat.checkSelfPermission(contexto, Manifest.permission.ACCESS_COARSE_LOCATION)
        if (permiso != PackageManager.PERMISSION_GRANTED) return null

        return withTimeoutOrNull(TIEMPO_LIMITE_MS) {
            suspendCancellableCoroutine { continuacion ->
                val cancelacion = CancellationTokenSource()
                continuacion.invokeOnCancellation { cancelacion.cancel() }
                try {
                    cliente.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cancelacion.token)
                        .addOnSuccessListener { ubicacion ->
                            continuacion.resume(ubicacion?.let { Coordenadas(it.latitude, it.longitude) })
                        }
                        .addOnFailureListener { continuacion.resume(null) }
                } catch (_: SecurityException) {
                    continuacion.resume(null)
                }
            }
        }
    }
}
