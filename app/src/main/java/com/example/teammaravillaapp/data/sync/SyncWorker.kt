package com.example.teammaravillaapp.data.sync

import android.content.Context
import androidx.work.*
import dagger.Lazy
import javax.inject.Inject

class SyncWorker(context: Context, parameters: WorkerParameters, private val engine: SyncEngine) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result {
        val owner = inputData.getString("owner") ?: return Result.failure()
        return when (engine.synchronize(owner)) {
            SyncResult.RETRY, SyncResult.DEFERRED -> Result.retry()
            // Auth y validación requieren acción; no se elimina ningún pendiente.
            else -> Result.success()
        }
    }
}
class SyncWorkerFactory @Inject constructor(private val engine: Lazy<SyncEngine>) : WorkerFactory() {
    override fun createWorker(appContext: Context, workerClassName: String, workerParameters: WorkerParameters): ListenableWorker? =
        if (workerClassName == SyncWorker::class.java.name) SyncWorker(appContext, workerParameters, engine.get()) else null
}
