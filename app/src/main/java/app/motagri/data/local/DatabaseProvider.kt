package app.motagri.data.local
import android.content.Context
import androidx.room.Room
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory

object DatabaseProvider {
    @Volatile private var instance: AppDatabase? = null
    fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
        instance ?: build(context).also { instance = it }
    }
    private fun build(context: Context): AppDatabase {
        System.loadLibrary("sqlcipher")
        val pass = DatabaseKeyManager(context).getOrCreateKey()
        return Room.databaseBuilder(context.applicationContext,
            AppDatabase::class.java, "motagri.db")
            .openHelperFactory(SupportOpenHelperFactory(pass))
            .build()
    }
}