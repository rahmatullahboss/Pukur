package com.example.data.remote

import android.net.Uri
import com.example.BuildConfig
import com.example.data.local.AppPreferences
import com.example.data.local.GUEST_USER_ID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

data class AuthUserSession(
    val userId: String,
    val displayName: String,
    val email: String,
    val isGuest: Boolean
)

sealed interface AuthResult {
    data class Success(val session: AuthUserSession) : AuthResult
    data class Error(val messageBn: String) : AuthResult
}

interface AuthRepository {
    suspend fun continueAsGuest(): AuthResult
    suspend fun signInWithGoogle(idToken: String, displayNameHint: String, emailHint: String): AuthResult
    suspend fun signIn(email: String, password: String): AuthResult
    suspend fun signUp(name: String, email: String, password: String): AuthResult
    suspend fun deleteRemoteAccount(sessionToken: String): Result<Unit>
    suspend fun signOut()
}

object SecureUrlValidator {
    fun isSafeHttpsBaseUrl(raw: String): Boolean {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return false
        val uri = runCatching { Uri.parse(trimmed) }.getOrNull() ?: return false
        if (!uri.scheme.equals("https", ignoreCase = true)) return false
        val host = uri.host?.lowercase() ?: return false
        if (host.isBlank() || host == "localhost" || host == "127.0.0.1" || host == "0.0.0.0" || host == "169.254.169.254") {
            return false
        }
        if (host.startsWith("10.") || host.startsWith("192.168.")) return false
        val m172 = Regex("^172\\.(1[6-9]|2[0-9]|3[0-1])\\.").containsMatchIn(host)
        if (m172) return false
        return true
    }

    fun developerWorkerBaseUrl(): String = BuildConfig.WORKER_BASE_URL.trim().trimEnd('/')

    fun isWorkerConfigured(): Boolean {
        val base = developerWorkerBaseUrl()
        return base.isNotBlank() && isSafeHttpsBaseUrl(base)
    }
}

class CloudAndGuestAuthRepository(
    private val prefs: AppPreferences
) : AuthRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    override suspend fun continueAsGuest(): AuthResult {
        prefs.setGuestSession()
        return AuthResult.Success(
            AuthUserSession(
                userId = GUEST_USER_ID,
                displayName = "অফলাইন ব্যবহারকারী",
                email = "",
                isGuest = true
            )
        )
    }

    override suspend fun signInWithGoogle(
        idToken: String,
        displayNameHint: String,
        emailHint: String
    ): AuthResult {
        if (idToken.isBlank()) {
            return AuthResult.Error("Google সাইন-ইন টোকেন পাওয়া যায়নি। আবার চেষ্টা করুন।")
        }
        return authenticate(
            path = "/auth/google",
            payload = JSONObject().apply {
                put("idToken", idToken)
            },
            fallbackName = displayNameHint.ifBlank { emailHint.substringBefore("@") },
            fallbackEmail = emailHint,
            validatePassword = false
        )
    }

    override suspend fun signIn(email: String, password: String): AuthResult {
        val cleanEmail = email.trim()
        if (!cleanEmail.contains("@") || cleanEmail.length < 5) {
            return AuthResult.Error("সঠিক ইমেইল ঠিকানা লিখুন।")
        }
        return authenticate(
            path = "/auth/login",
            payload = JSONObject().apply {
                put("email", cleanEmail)
                put("password", password)
            },
            fallbackName = cleanEmail.substringBefore("@"),
            fallbackEmail = cleanEmail,
            validatePassword = true
        )
    }

    override suspend fun signUp(name: String, email: String, password: String): AuthResult {
        val cleanEmail = email.trim()
        if (!cleanEmail.contains("@") || cleanEmail.length < 5) {
            return AuthResult.Error("সঠিক ইমেইল ঠিকানা লিখুন।")
        }
        return authenticate(
            path = "/auth/signup",
            payload = JSONObject().apply {
                put("name", name.trim())
                put("email", cleanEmail)
                put("password", password)
            },
            fallbackName = name.trim().ifBlank { cleanEmail.substringBefore("@") },
            fallbackEmail = cleanEmail,
            validatePassword = true
        )
    }

    private suspend fun authenticate(
        path: String,
        payload: JSONObject,
        fallbackName: String,
        fallbackEmail: String,
        validatePassword: Boolean
    ): AuthResult = withContext(Dispatchers.IO) {
        val base = SecureUrlValidator.developerWorkerBaseUrl()
        if (base.isBlank() || !SecureUrlValidator.isSafeHttpsBaseUrl(base)) {
            return@withContext AuthResult.Error(
                "ক্লাউড অ্যাকাউন্ট ও সিঙ্ক সেবা এখনো চালু হয়নি। আপাতত ফোনে সব তথ্য নিরাপদে রাখতে 'অফলাইনে শুরু করুন (Guest)' বেছে নিন।"
            )
        }
        if (validatePassword && payload.optString("password").length < 6) {
            return@withContext AuthResult.Error("পাসওয়ার্ড কমপক্ষে ৬ অক্ষরের হতে হবে।")
        }

        try {
            val req = Request.Builder()
                .url("$base$path")
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()
            client.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    return@withContext when (resp.code) {
                        401, 403 -> AuthResult.Error(
                            if (validatePassword) "ইমেইল বা পাসওয়ার্ড সঠিক নয়।"
                            else "Google অ্যাকাউন্ট যাচাই করা যায়নি। আবার চেষ্টা করুন।"
                        )
                        409 -> AuthResult.Error("এই ইমেইল দিয়ে আগেই অ্যাকাউন্ট তৈরি করা হয়েছে।")
                        429 -> AuthResult.Error("অতিরিক্ত চেষ্টা হয়েছে। কিছুক্ষণ পর আবার চেষ্টা করুন।")
                        else -> AuthResult.Error("ক্লাউড সার্ভারে সাময়িক সমস্যা হয়েছে (${resp.code})। পরে চেষ্টা করুন।")
                    }
                }
                val obj = JSONObject(body)
                val userId = obj.optString("userId").ifBlank { obj.optString("uid") }
                val token = obj.optString("token").ifBlank { obj.optString("sessionToken") }
                val displayName = obj.optString("name").ifBlank { fallbackName }
                val resolvedEmail = obj.optString("email").ifBlank { fallbackEmail }
                if (userId.isBlank() || token.isBlank()) {
                    return@withContext AuthResult.Error("সার্ভার থেকে সঠিক সেশন পাওয়া যায়নি। পরে চেষ্টা করুন।")
                }
                prefs.setAccountSession(
                    userId = userId,
                    displayName = displayName,
                    email = resolvedEmail,
                    token = token
                )
                AuthResult.Success(
                    AuthUserSession(
                        userId = userId,
                        displayName = displayName,
                        email = resolvedEmail,
                        isGuest = false
                    )
                )
            }
        } catch (_: UnknownHostException) {
            AuthResult.Error("ইন্টারনেট সংযোগ নেই। অফলাইনে ব্যবহার করতে 'অফলাইনে শুরু করুন (Guest)' চাপুন।")
        } catch (_: ConnectException) {
            AuthResult.Error("ক্লাউড সার্ভারের সাথে সংযোগ স্থাপন করা যায়নি। পরে চেষ্টা করুন।")
        } catch (_: SocketTimeoutException) {
            AuthResult.Error("সার্ভার থেকে উত্তর আসতে দেরি হয়েছে। আবার চেষ্টা করুন।")
        } catch (_: Exception) {
            AuthResult.Error("লগইন সম্পন্ন করা যায়নি। আবার চেষ্টা করুন।")
        }
    }

    override suspend fun deleteRemoteAccount(sessionToken: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val base = SecureUrlValidator.developerWorkerBaseUrl()
            if (base.isBlank() || sessionToken.isBlank() || !SecureUrlValidator.isSafeHttpsBaseUrl(base)) {
                return@withContext Result.success(Unit)
            }
            runCatching {
                val req = Request.Builder()
                    .url("$base/auth/delete")
                    .delete()
                    .addHeader("Authorization", "Bearer $sessionToken")
                    .build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful && resp.code != 404) {
                        error("সার্ভার থেকে অ্যাকাউন্ট মুছতে সমস্যা হয়েছে (${resp.code})")
                    }
                }
            }
        }

    override suspend fun signOut() {
        prefs.clearSessionAndReset()
    }
}
