package com.example.teammaravillaapp.data.sync

import android.content.Context
import androidx.room.withTransaction
import androidx.work.*
import com.example.teammaravillaapp.data.local.db.AppDatabase
import com.example.teammaravillaapp.data.session.SessionStore
import com.example.teammaravillaapp.di.ApplicationScope
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

@Singleton
class SyncScheduler @Inject constructor(@param:ApplicationContext private val context: Context,
    private val store: SessionStore, private val db: AppDatabase,
    @param:ApplicationScope private val scope: CoroutineScope) {
    private val started = AtomicBoolean()
    private val work get() = WorkManager.getInstance(context)
    private val network = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
    @OptIn(FlowPreview::class)
    fun start() {
        if (!started.compareAndSet(false, true)) return
        scope.launch {
            store.awaitReady()
            store.session.collectLatest { session ->
                val owner = session?.userId ?: return@collectLatest
                if (session.usableToken() == null) return@collectLatest
                try {
                    val periodic = PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
                        .setInitialDelay(15, TimeUnit.MINUTES).setConstraints(network).setInputData(workDataOf("owner" to owner))
                        .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS).build()
                    work.enqueueUniquePeriodicWork("sync-periodic-$owner", ExistingPeriodicWorkPolicy.KEEP, periodic)
                    db.syncDao().observeRevision(owner).distinctUntilChanged().debounce(500).collect { enqueue(owner) }
                } finally {
                    work.cancelUniqueWork("sync-$owner")
                    work.cancelUniqueWork("sync-periodic-$owner")
                }
            }
        }
    }
    fun enqueue(owner: String) {
        // La cola WorkManager solo contiene el UUID; la credencial se vincula al ejecutar.
        val request = OneTimeWorkRequestBuilder<SyncWorker>().setConstraints(network)
            .setInputData(workDataOf("owner" to owner))
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS).build()
        work.enqueueUniqueWork("sync-$owner", ExistingWorkPolicy.APPEND_OR_REPLACE, request)
    }
    suspend fun retry() {
        val owner = store.session.value?.userId ?: return
        db.withTransaction {
            if (db.accountDao().current() != owner) return@withTransaction
            db.syncDao().retry(owner)
            db.syncDao().clock(SyncClock(owner)); db.syncDao().tick(owner)
        }
        enqueue(owner)
    }
}
