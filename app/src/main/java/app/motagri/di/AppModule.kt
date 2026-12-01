package app.motagri.di
import android.content.Context
import app.motagri.data.local.AppDatabase
import app.motagri.data.local.DatabaseProvider
import app.motagri.data.local.daos.PosDao
import app.motagri.data.local.daos.SyncQueueDao
import app.motagri.data.remote.SupabaseModule
import app.motagri.data.repository.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.github.jan.supabase.SupabaseClient
import javax.inject.Singleton

@Module @InstallIn(SingletonComponent::class)
object AppModule {
    @Provides @Singleton fun db(@ApplicationContext c: Context): AppDatabase = DatabaseProvider.get(c)
    @Provides fun posDao(db: AppDatabase): PosDao = db.posDao()
    @Provides fun syncDao(db: AppDatabase): SyncQueueDao = db.syncQueueDao()
    @Provides @Singleton fun supabase(): SupabaseClient = SupabaseModule.client
    @Provides @Singleton fun settings(@ApplicationContext c: Context): SettingsRepository = SettingsRepository(c)
    @Provides @Singleton fun posRepo(dao: PosDao, db: AppDatabase): PosRepository = PosRepository(dao, db)
    @Provides @Singleton fun returnRepo(dao: PosDao, db: AppDatabase): ReturnRepository = ReturnRepository(dao, db)
    @Provides @Singleton fun authRepo(sb: SupabaseClient, s: SettingsRepository): AuthRepository = AuthRepository(sb, s)
}