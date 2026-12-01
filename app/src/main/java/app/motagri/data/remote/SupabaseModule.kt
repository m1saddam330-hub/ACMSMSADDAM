package app.motagri.data.remote
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.GoTrue
import io.github.jan.supabase.postgrest.Postgrest

object SupabaseModule {
    const val URL = "https://YOUR_PROJECT.supabase.co"
    const val KEY = "YOUR_ANON_KEY"
    val client: SupabaseClient by lazy {
        createSupabaseClient(URL, KEY) { install(GoTrue); install(Postgrest) }
    }
}