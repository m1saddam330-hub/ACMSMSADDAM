package app.motagri.data.repository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.providers.builtin.Email
import io.github.jan.supabase.postgrest.from
import java.util.UUID

class AuthRepository(private val sb: SupabaseClient, private val settings: SettingsRepository) {
    suspend fun signInWithEmail(email: String, password: String): Result<Unit> = runCatching {
        sb.auth.signInWith(Email) { this.email = email; this.password = password }
        settings.setUserId(sb.auth.currentSessionOrNull()?.user?.id)
    }
    suspend fun signUpWithEmail(email: String, password: String, storeName: String): Result<Unit> =
        runCatching {
            sb.auth.signUpWith(Email) { this.email = email; this.password = password }
            val userId = sb.auth.currentSessionOrNull()?.user?.id ?: error("فشل")
            val storeId = UUID.randomUUID().toString()
            sb.from("stores").insert(mapOf("id" to storeId, "name" to storeName, "owner_id" to userId))
            sb.from("store_members").insert(mapOf("store_id" to storeId, "user_id" to userId, "role" to "owner"))
            settings.setStoreId(storeId); settings.setUserId(userId)
        }
    suspend fun signOut() { sb.auth.signOut(); settings.clearAuth() }
}