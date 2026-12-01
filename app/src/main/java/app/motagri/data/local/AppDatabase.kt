package app.motagri.data.local
import androidx.room.Database
import androidx.room.RoomDatabase
import app.motagri.data.local.daos.*
import app.motagri.data.local.entities.*

@Database(
    entities = [ProductEntity::class, InvoiceEntity::class, InvoiceItemEntity::class,
        StockMovementEntity::class, JournalEntryEntity::class, JournalLineEntity::class,
        CustomerEntity::class, SupplierEntity::class, SyncQueueEntity::class],
    version = 1, exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun posDao(): PosDao
    abstract fun syncQueueDao(): SyncQueueDao
}