package app.motagri.data.repository
import android.content.Context
import androidx.core.content.edit

class SettingsRepository(ctx: Context) {
    private val prefs = ctx.getSharedPreferences("motagri_prefs", Context.MODE_PRIVATE)
    fun storeId() = prefs.getString("store_id", null)
    fun setStoreId(v: String?) = prefs.edit { if (v==null) remove("store_id") else putString("store_id", v) }
    fun userId() = prefs.getString("user_id", null)
    fun setUserId(v: String?) = prefs.edit { if (v==null) remove("user_id") else putString("user_id", v) }
    fun lastPullAt() = prefs.getString("last_pull_at", null)
    fun setLastPullAt(v: String?) = prefs.edit { if (v==null) remove("last_pull_at") else putString("last_pull_at", v) }
    fun clearAuth() = prefs.edit { remove("user_id"); remove("last_pull_at") }
    fun storeName() = prefs.getString("store_name", "متجري") ?: "متجري"
    fun currency() = prefs.getString("currency", "SAR") ?: "SAR"
    fun biometric() = prefs.getBoolean("biometric", false)
    fun setBiometric(v: Boolean) = prefs.edit { putBoolean("biometric", v) }
}