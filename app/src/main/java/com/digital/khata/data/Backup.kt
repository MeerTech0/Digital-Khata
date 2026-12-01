package com.digital.khata.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

/**
 * Cloud backup/restore via the Supabase Edge Function `khata-backup`.
 * Khata 100% offline chalta hai — backup sirf data safe rakhne ke liye hai.
 */
object Backup {

    const val FUNCTION_URL = "https://euqcvplrlbzgvwwzlgqf.supabase.co/functions/v1/khata-backup"

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()
    private val json = Json { ignoreUnknownKeys = true }

    @Serializable
    private data class Req(val action: String, val phone: String = "", val pinHash: String = "", val data: String = "")

    @Serializable
    private data class Res(val ok: Boolean = true, val data: String = "", val error: String = "")

    private suspend fun call(req: Req): Res = withContext(Dispatchers.IO) {
        try {
            val body = json.encodeToString(Req.serializer(), req)
            val http = Request.Builder().url(FUNCTION_URL)
                .addHeader("Content-Type", "application/json")
                .post(body.toRequestBody("application/json".toMediaType()))
                .build()
            client.newCall(http).execute().use { r ->
                val t = r.body?.string().orEmpty()
                if (r.isSuccessful) json.decodeFromString(Res.serializer(), t) else Res(ok = false, error = "server")
            }
        } catch (e: Exception) {
            Res(ok = false, error = "network")
        }
    }

    suspend fun save(): String? {
        val p = Store.profile.value ?: return "profile"
        val r = call(Req("save", p.phone, p.pinHash, Store.exportJson()))
        return if (r.ok) null else r.error.ifBlank { "server" }
    }

    /** Returns restored json on success, null + error via callback style result. */
    suspend fun restore(): Pair<String?, String?> {
        val p = Store.profile.value ?: return null to "profile"
        val r = call(Req("restore", p.phone, p.pinHash))
        return if (r.ok && r.data.isNotBlank()) r.data to null else null to r.error.ifBlank { "not found" }
    }
}
