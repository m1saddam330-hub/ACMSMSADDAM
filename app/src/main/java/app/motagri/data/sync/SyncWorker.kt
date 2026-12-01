package app.motagri.data.sync
import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import app.motagri.data.local.daos.SyncQueueDao
import app.motagri.data.repository.SettingsRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.util.concurrent.TimeUnit

@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context, @Assisted params: WorkerParameters,
    private val queueDao: SyncQueueDao, private val sb: SupabaseClient,
    private val settings: SettingsRepository
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            if (settings.storeId() == null) return@withContext Result.failure()
            val pending = queueDao.pending(100)
            for (entry in pending) {
                try {
                    val payload = kotlinx.serialization.json.Json
                        .parseToJsonElement(entry.payload).jsonObject
                    when (entry.operation) {
                        "insert", "update" -> sb.from(entry.entityType).upsert(payload)
                        "delete" -> sb.from(entry.entityType).update(
                            { set("deleted_at", Instant.now().toString()) }
                        ) { eq("id", entry.entityId) }
                    }
                    queueDao.delete(entry.id)
                } catch (e: Exception) {
                    queueDao.markError(entry.id, e.message ?: "unknown"); throw e
                }
            }
            settings.setLastPullAt(Instant.now().toString())
            Result.success()
        } catch (e: Exception) {
            if (runAttemptCount < 5) Result.retry() else Result.failure()
        }
    }
    companion object {
        fun schedule(ctx: Context) {
            val req = PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
                .setConstraints(Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED).build())
                .build()
            WorkManager.getInstance(ctx).enqueueUniquePeriodicWork(
                "sync_worker", ExistingPeriodicWorkPolicy.KEEP, req)
        }
    }
}