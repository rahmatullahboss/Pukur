package com.example.data.remote

import com.example.data.local.AppPreferences
import com.example.data.local.GUEST_USER_ID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Offline-first sync client for the developer's Cloudflare Worker + D1 database.
 * Local Room DB is always the primary store; this client runs only for signed-in
 * ACCOUNT users when internet is available and BuildConfig.WORKER_BASE_URL is configured.
 */
class CloudSyncService(
    private val prefs: AppPreferences
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    fun isCloudSyncConfigured(): Boolean = SecureUrlValidator.isWorkerConfigured()

    suspend fun pushSnapshot(userId: String, sessionToken: String, snapshotJson: String): Result<Long> =
        withContext(Dispatchers.IO) {
            if (userId.isBlank() || userId == GUEST_USER_ID || sessionToken.isBlank()) {
                return@withContext Result.failure(IllegalStateException("অফলাইন Guest মোডে ক্লাউড সিঙ্ক প্রযোজ্য নয়।"))
            }
            val base = SecureUrlValidator.developerWorkerBaseUrl()
            if (base.isBlank() || !SecureUrlValidator.isSafeHttpsBaseUrl(base)) {
                return@withContext Result.failure(IllegalStateException("ক্লাউড সিঙ্ক সার্ভার এখনো চালু হয়নি। তথ্য ফোনে নিরাপদ আছে।"))
            }
            runCatching {
                val payload = JSONObject().apply {
                    put("snapshot", JSONObject(snapshotJson))
                    put("clientUpdatedAt", System.currentTimeMillis())
                }
                val req = Request.Builder()
                    .url("$base/api/v1/sync")
                    .post(payload.toString().toRequestBody(jsonMediaType))
                    .addHeader("Authorization", "Bearer $sessionToken")
                    .build()
                client.newCall(req).execute().use { resp ->
                    val raw = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) {
                        error("সিঙ্ক ব্যর্থ হয়েছে (${resp.code})")
                    }
                    val serverTs = runCatching {
                        JSONObject(raw).optLong("syncedAtMillis", System.currentTimeMillis())
                    }.getOrDefault(System.currentTimeMillis())
                    prefs.markSyncCompleted(serverTs)
                    serverTs
                }
            }
        }

    suspend fun pullSnapshot(sessionToken: String): Result<String?> =
        withContext(Dispatchers.IO) {
            if (sessionToken.isBlank()) return@withContext Result.success(null)
            val base = SecureUrlValidator.developerWorkerBaseUrl()
            if (base.isBlank() || !SecureUrlValidator.isSafeHttpsBaseUrl(base)) {
                return@withContext Result.success(null)
            }
            runCatching {
                val req = Request.Builder()
                    .url("$base/api/v1/sync")
                    .get()
                    .addHeader("Authorization", "Bearer $sessionToken")
                    .build()
                client.newCall(req).execute().use { resp ->
                    if (resp.code == 204 || resp.code == 404) return@use null
                    if (!resp.isSuccessful) error("ক্লাউড ব্যাকআপ আনা যায়নি (${resp.code})")
                    val raw = resp.body?.string().orEmpty()
                    if (raw.isBlank()) return@use null
                    val obj = JSONObject(raw)
                    val snapObj = obj.optJSONObject("snapshot") ?: obj
                    snapObj.toString()
                }
            }
        }
}
