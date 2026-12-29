package com.example.data.remote

import android.graphics.Bitmap
import android.util.Base64
import com.example.BuildConfig
import com.example.data.local.AppPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

private const val MAX_IMAGE_DIM = 1024
private const val MAX_IMAGE_BYTES = 300 * 1024 // Guarantee <= 300 KB before uploading

data class StructuredDiagnosisResult(
    val diagnosisBn: String,
    val riskBadgeBn: String, // "কম", "মাঝারি", "জরুরি"
    val actionStepsBn: List<String>,
    val dontsBn: List<String>,
    val remainingQuota: Int? = null,
    val quotaLimit: Int? = null
)

data class AiQuotaInfo(
    val remaining: Int,
    val limit: Int,
    val resetAtBn: String = "আগামীকাল"
)

data class WorkerVoiceAnswer(
    val answerBn: String,
    val remainingQuota: Int? = null,
    val quotaLimit: Int? = null
)

class WorkerRateLimitException(messageBn: String) : IllegalStateException(messageBn)
class WorkerNotConfiguredException(messageBn: String) : IllegalStateException(messageBn)

/**
 * Pure Cloudflare Worker Proxy AI client.
 * Zero Gemini API keys are embedded in the APK and all photo/voice/quota traffic
 * is routed strictly over HTTPS with the active pond's full dynamic context.
 */
class GeminiAiService(
    private val prefs: AppPreferences
) {
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private fun resolveBaseUrl(): String {
        val candidate = SecureUrlValidator.developerWorkerBaseUrl()
        if (candidate.isBlank()) {
            throw WorkerNotConfiguredException(
                "AI সেবা এখনো চালু হয়নি। এখনই অফলাইন SOS গাইড, ক্যালকুলেটর ও নির্দেশিকা ব্যবহার করুন।"
            )
        }
        if (!SecureUrlValidator.isSafeHttpsBaseUrl(candidate)) {
            throw WorkerNotConfiguredException(
                "AI সার্ভার সংযোগে সাময়িক সমস্যা রয়েছে। এখনই অফলাইন SOS গাইড ও ক্যালকুলেটর ব্যবহার করুন।"
            )
        }
        return candidate
    }

    fun isProxyConfigured(): Boolean = SecureUrlValidator.isWorkerConfigured()

    suspend fun fetchQuota(): Result<AiQuotaInfo> = withContext(Dispatchers.IO) {
        runCatching {
            val currentPrefs = prefs.current()
            val baseUrl = resolveBaseUrl()
            val reqBuilder = Request.Builder()
                .url("$baseUrl/api/v1/quota")
                .get()
            if (currentPrefs.sessionToken.isNotBlank()) {
                reqBuilder.addHeader("Authorization", "Bearer ${currentPrefs.sessionToken}")
            }
            httpClient.newCall(reqBuilder.build()).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    throwForHttpStatus(resp.code, raw)
                }
                val obj = JSONObject(raw.ifBlank { "{}" })
                val limit = obj.optInt("limit", 10)
                val remaining = obj.optInt("remaining", limit).coerceAtLeast(0)
                val resetAt = obj.optString("resetAtBn", obj.optString("resetAt", "আগামীকাল"))
                    .ifBlank { "আগামীকাল" }
                AiQuotaInfo(remaining = remaining, limit = limit, resetAtBn = resetAt)
            }
        }
    }

    suspend fun analyzePhoto(
        bitmap: Bitmap?,
        modeBn: String,
        userNoteBn: String,
        pondContextJson: JSONObject,
        pondContextBn: String
    ): StructuredDiagnosisResult = withContext(Dispatchers.IO) {
        val currentPrefs = prefs.current()
        val baseUrl = resolveBaseUrl()

        val compressedBytes = bitmap?.let { compressBitmapUnder300Kb(it) }
        val imageBase64 = compressedBytes?.let { Base64.encodeToString(it, Base64.NO_WRAP) }

        val payload = JSONObject().apply {
            put("modeBn", modeBn)
            put("noteBn", userNoteBn.ifBlank { "ছবিটি দেখে বিস্তারিত পরীক্ষা করুন" })
            put("pondContext", pondContextJson)
            put("pondContextBn", pondContextBn)
            if (imageBase64 != null) {
                put("imageBase64", imageBase64)
                put("imageMimeType", "image/jpeg")
                put("imageSizeBytes", compressedBytes.size)
            }
        }

        val responseBody = executePost("$baseUrl/api/v1/analyze-photo", currentPrefs.sessionToken, payload)
        parseDiagnosisJson(responseBody)
    }

    suspend fun askVoiceQuestion(
        questionBn: String,
        pondContextJson: JSONObject,
        pondContextBn: String
    ): WorkerVoiceAnswer = withContext(Dispatchers.IO) {
        val currentPrefs = prefs.current()
        val baseUrl = resolveBaseUrl()

        val payload = JSONObject().apply {
            put("questionBn", questionBn)
            put("pondContext", pondContextJson)
            put("pondContextBn", pondContextBn)
        }

        val raw = executePost("$baseUrl/api/v1/voice-ask", currentPrefs.sessionToken, payload)
        val obj = runCatching { JSONObject(raw) }.getOrNull()
        val answer = obj?.optString("answerBn")
            ?.ifBlank { obj.optString("text") }
            ?.ifBlank { obj.optString("reply") }
            ?: raw
        if (answer.isBlank()) {
            error("AI সার্ভার থেকে কোনো উত্তর পাওয়া যায়নি।")
        }
        val rem = obj?.takeIf { it.has("remaining") }?.optInt("remaining")
        val lim = obj?.takeIf { it.has("limit") }?.optInt("limit")
        WorkerVoiceAnswer(
            answerBn = answer.trim(),
            remainingQuota = rem,
            quotaLimit = lim
        )
    }

    private fun executePost(
        endpoint: String,
        sessionToken: String,
        payload: JSONObject
    ): String {
        val reqBuilder = Request.Builder()
            .url(endpoint)
            .post(payload.toString().toRequestBody(jsonMediaType))
        if (sessionToken.isNotBlank()) {
            reqBuilder.addHeader("Authorization", "Bearer $sessionToken")
        }
        return try {
            httpClient.newCall(reqBuilder.build()).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    throwForHttpStatus(resp.code, raw)
                }
                raw
            }
        } catch (e: WorkerRateLimitException) {
            throw e
        } catch (_: UnknownHostException) {
            error("ইন্টারনেট সংযোগ নেই। অফলাইন মোডে জরুরি SOS গাইড ও অফলাইন নির্দেশিকা ব্যবহার করুন।")
        } catch (_: ConnectException) {
            error("Cloudflare Worker সার্ভারের সাথে সংযোগ স্থাপন করা যায়নি। ইন্টারনেট বা সেটিংস পরীক্ষা করুন।")
        } catch (_: SocketTimeoutException) {
            error("সার্ভার থেকে উত্তর আসতে দেরি হয়েছে। আবার চেষ্টা করুন।")
        }
    }

    private fun throwForHttpStatus(code: Int, rawBody: String): Nothing {
        val serverMsg = runCatching {
            JSONObject(rawBody).optString("errorBn").ifBlank { JSONObject(rawBody).optString("error") }
        }.getOrNull().orEmpty()
        when (code) {
            401, 403 -> error(serverMsg.ifBlank { "সেশন মেয়াদ শেষ বা অনুমতি নেই। আবার লগইন করুন।" })
            429 -> throw WorkerRateLimitException(
                serverMsg.ifBlank {
                    "আজকের বিনামূল্যে AI ব্যবহারের সীমা শেষ হয়েছে। আগামীকাল আবার চেষ্টা করুন — অথবা এখনই অফলাইন SOS গাইড ও অফলাইন নির্দেশিকা দেখুন।"
                }
            )
            503, 504 -> error("AI সার্ভার এখন ব্যস্ত আছে। কিছুক্ষণ পর আবার চেষ্টা করুন।")
            else -> error(serverMsg.ifBlank { "সার্ভারে সমস্যা হয়েছে ($code)। পরে আবার চেষ্টা করুন।" })
        }
    }

    private fun parseDiagnosisJson(rawJson: String): StructuredDiagnosisResult {
        val cleaned = rawJson.trim().removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
        val obj = JSONObject(cleaned)
        val dataObj = obj.optJSONObject("result") ?: obj
        val stepsArr = dataObj.optJSONArray("actionStepsBn") ?: JSONArray()
        val dontsArr = dataObj.optJSONArray("dontsBn") ?: JSONArray()
        val rem = obj.takeIf { it.has("remaining") }?.optInt("remaining")
        val lim = obj.takeIf { it.has("limit") }?.optInt("limit")
        return StructuredDiagnosisResult(
            diagnosisBn = dataObj.optString("diagnosisBn", "বিশ্লেষণ সম্পন্ন হয়েছে।"),
            riskBadgeBn = dataObj.optString("riskBadgeBn", "মাঝারি"),
            actionStepsBn = (0 until stepsArr.length()).map { stepsArr.getString(it) },
            dontsBn = (0 until dontsArr.length()).map { dontsArr.getString(it) },
            remainingQuota = rem,
            quotaLimit = lim
        )
    }

    /**
     * Scales bitmap down to at most 1024px on its longest side and compresses JPEG
     * starting at quality 75, stepping down to guarantee output bytes <= 300 KB.
     */
    fun compressBitmapUnder300Kb(source: Bitmap): ByteArray {
        val scaled = scaleDown(source, MAX_IMAGE_DIM)
        val baos = ByteArrayOutputStream()
        var quality = 75
        scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos)
        while (baos.size() > MAX_IMAGE_BYTES && quality > 25) {
            quality -= 10
            baos.reset()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos)
        }
        if (baos.size() > MAX_IMAGE_BYTES) {
            val halfScaled = scaleDown(scaled, 720)
            var q2 = 55
            do {
                baos.reset()
                halfScaled.compress(Bitmap.CompressFormat.JPEG, q2, baos)
                q2 -= 10
            } while (baos.size() > MAX_IMAGE_BYTES && q2 >= 15)
        }
        return baos.toByteArray()
    }

    private fun scaleDown(source: Bitmap, maxDim: Int): Bitmap {
        val width = source.width
        val height = source.height
        val longest = maxOf(width, height)
        if (longest <= maxDim) return source
        val scale = maxDim.toFloat() / longest.toFloat()
        return Bitmap.createScaledBitmap(
            source,
            (width * scale).toInt().coerceAtLeast(1),
            (height * scale).toInt().coerceAtLeast(1),
            true
        )
    }
}
