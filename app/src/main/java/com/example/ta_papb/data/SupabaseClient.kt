package com.example.ta_papb.data



import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.storage.storage


object SupabaseManager {

    private const val SUPABASE_URL =
        "https://utxciocyiqjxvkdpxfxd.supabase.co"

    private const val SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InV0eGNpb2N5aXFqeHZrZHB4ZnhkIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NjU2NTcwMDYsImV4cCI6MjA4MTIzMzAwNn0.R7OdbgurT28jPc7ngvMeSpeWg2CGzKJlTqm_b92aaVc"

    val client: SupabaseClient = createSupabaseClient(
        supabaseUrl = SUPABASE_URL,
        supabaseKey = SUPABASE_KEY
    ) {
        install(Auth) {
            autoSaveToStorage = true      // simpan session ke storage lokal
            autoLoadFromStorage = true    // muat lagi saat app start
            alwaysAutoRefresh = true      // refresh token otomatis
        }
        install(Postgrest)
        install(Storage)
    }

    val auth get() = client.auth
    val postgrest get() = client.postgrest
    val storage get() = client.storage
}
