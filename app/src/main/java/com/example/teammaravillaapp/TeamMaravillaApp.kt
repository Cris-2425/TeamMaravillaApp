package com.example.teammaravillaapp

import android.app.Application
import com.example.teammaravillaapp.data.sync.SyncWorkerFactory
import dagger.hilt.android.HiltAndroidApp

/**
 * Clase [Application] de TeamMaravillaApp.
 *
 * Responsabilidades:
 * - Activar el container de inyección de dependencias de Hilt a nivel aplicación.
 *
 * Nota:
 * - No contiene lógica de negocio. Cualquier inicialización global (si la hubiera) debería
 *   ser ligera y preferiblemente delegada a módulos/servicios específicos.
 */
@HiltAndroidApp
class TeamMaravillaApp : Application(), androidx.work.Configuration.Provider {
    @javax.inject.Inject lateinit var syncWorkerFactory: SyncWorkerFactory
    override val workManagerConfiguration: androidx.work.Configuration
        get() = androidx.work.Configuration.Builder().setWorkerFactory(syncWorkerFactory).build()
}
