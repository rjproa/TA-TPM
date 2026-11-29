package com.yunta.app.di

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.MemoryCacheSettings
import com.yunta.app.BuildConfig
import com.yunta.app.data.local.YuntaDatabase
import com.yunta.app.data.remote.firebase.AuthDataSource
import com.yunta.app.data.remote.firebase.FirestoreDataSource
import com.yunta.app.data.remote.ia.ClienteRetrofit
import com.yunta.app.data.remote.ia.ProveedorGemini
import com.yunta.app.data.remote.ia.ProveedorIA
import com.yunta.app.data.repository.AjustesRepository
import com.yunta.app.data.repository.AjustesRepositoryRoom
import com.yunta.app.data.repository.AsesorRepository
import com.yunta.app.data.repository.AsesorRepositoryRoom
import com.yunta.app.data.repository.AuthRepository
import com.yunta.app.data.repository.AuthRepositoryFirebase
import com.yunta.app.data.repository.CategoriaRepository
import com.yunta.app.data.repository.CategoriaRepositoryRoom
import com.yunta.app.data.repository.GastoRecurrenteRepository
import com.yunta.app.data.repository.GastoRecurrenteRepositoryRoom
import com.yunta.app.data.repository.MovimientoRepository
import com.yunta.app.data.repository.MovimientoRepositoryRoom
import com.yunta.app.data.repository.RachaRepository
import com.yunta.app.data.repository.RachaRepositoryRoom
import com.yunta.app.data.repository.RespaldoRepository
import com.yunta.app.data.repository.RespaldoRepositoryFirestore
import com.yunta.app.data.repository.ResumenRepository
import com.yunta.app.data.repository.ResumenRepositoryRoom
import com.yunta.app.trabajo.ProgramadorTareas
import com.yunta.app.ubicacion.ProveedorUbicacion
import com.yunta.app.ubicacion.ProveedorUbicacionFused

/** Crea una sola vez los objetos que comparten las pantallas. */
class AppContainer(context: Context) {
    private val database = YuntaDatabase.crear(context)

    val programador = ProgramadorTareas(context)

    val movimientoRepository: MovimientoRepository = MovimientoRepositoryRoom(database.movimientoDao())
    val categoriaRepository: CategoriaRepository = CategoriaRepositoryRoom(database.categoriaDao())
    val ajustesRepository: AjustesRepository = AjustesRepositoryRoom(database.ajustesDao())
    val rachaRepository: RachaRepository = RachaRepositoryRoom(database.movimientoDao(), database.diaSinGastoDao())
    val gastoRecurrenteRepository: GastoRecurrenteRepository = GastoRecurrenteRepositoryRoom(database)
    val resumenRepository: ResumenRepository = ResumenRepositoryRoom(database.resumenDao())
    private val proveedorIA: ProveedorIA = ProveedorGemini(ClienteRetrofit.geminiApi, BuildConfig.GEMINI_API_KEY)
    val asesorRepository: AsesorRepository = AsesorRepositoryRoom(
        database.mensajeChatDao(),
        ajustesRepository,
        movimientoRepository,
        rachaRepository,
        proveedorIA,
    )
    val proveedorUbicacion: ProveedorUbicacion = ProveedorUbicacionFused(context)

    // Sin google-services.json no hay FirebaseApp: la app abre y la pantalla de acceso lo avisa.
    private val firebaseConfigurado = FirebaseApp.getApps(context).isNotEmpty()

    val authRepository: AuthRepository = AuthRepositoryFirebase(
        AuthDataSource(if (firebaseConfigurado) FirebaseAuth.getInstance() else null),
    )

    val respaldoRepository: RespaldoRepository = RespaldoRepositoryFirestore(
        database,
        FirestoreDataSource(if (firebaseConfigurado) crearFirestore() else null),
        hayConexion = { hayInternet(context) },
    )

    /** Sin caché en disco: respaldar y restaurar son operaciones con el servidor, no escrituras en cola. */
    private fun crearFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance().apply {
        firestoreSettings = FirebaseFirestoreSettings.Builder()
            .setLocalCacheSettings(MemoryCacheSettings.newBuilder().build())
            .build()
    }

    private fun hayInternet(context: Context): Boolean {
        val administrador = context.getSystemService(ConnectivityManager::class.java)
        val capacidades = administrador.getNetworkCapabilities(administrador.activeNetwork) ?: return false
        return capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }
}
