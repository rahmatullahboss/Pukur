package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "pukurbondhu_prefs")

data class UserPrefs(
    val notificationsEnabled: Boolean = false,
    val weatherCheckHour: Int = 17, // 5:00 PM BDT default
    val marketPricePerKg: Double = 240.0,
    val expectedSurvivalRate: Double = 0.85,
    val voiceAutoRead: Boolean = true,
    // Onboarding, Auth Session & Offline-First Cloud Sync status
    val onboardingCompleted: Boolean = false,
    val authMode: String = "NONE", // "NONE", "GUEST", "ACCOUNT"
    val activeUserId: String = GUEST_USER_ID,
    val userDisplayName: String = "",
    val userEmail: String = "",
    val sessionToken: String = "",
    val lastSyncMillis: Long = 0L,
    val pendingSync: Boolean = false,
    val privacyPolicyUrl: String = "https://pukurbondhu.app/privacy",
    val termsUrl: String = "https://pukurbondhu.app/terms"
)

class AppPreferences(private val context: Context) {
    private object Keys {
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val WEATHER_CHECK_HOUR = intPreferencesKey("weather_check_hour")
        val MARKET_PRICE_KG = doublePreferencesKey("market_price_kg")
        val SURVIVAL_RATE = doublePreferencesKey("survival_rate")
        val VOICE_AUTO_READ = booleanPreferencesKey("voice_auto_read")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val AUTH_MODE = stringPreferencesKey("auth_mode")
        val ACTIVE_USER_ID = stringPreferencesKey("active_user_id")
        val USER_DISPLAY_NAME = stringPreferencesKey("user_display_name")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val SESSION_TOKEN = stringPreferencesKey("session_token")
        val LAST_SYNC_MILLIS = androidx.datastore.preferences.core.longPreferencesKey("last_sync_millis")
        val PENDING_SYNC = booleanPreferencesKey("pending_sync")
        val PRIVACY_POLICY_URL = stringPreferencesKey("privacy_policy_url")
        val TERMS_URL = stringPreferencesKey("terms_url")
    }

    val prefsFlow: Flow<UserPrefs> = context.dataStore.data.map { p ->
        UserPrefs(
            notificationsEnabled = p[Keys.NOTIFICATIONS_ENABLED] ?: false,
            weatherCheckHour = p[Keys.WEATHER_CHECK_HOUR] ?: 17,
            marketPricePerKg = p[Keys.MARKET_PRICE_KG] ?: 240.0,
            expectedSurvivalRate = p[Keys.SURVIVAL_RATE] ?: 0.85,
            voiceAutoRead = p[Keys.VOICE_AUTO_READ] ?: true,
            onboardingCompleted = p[Keys.ONBOARDING_COMPLETED] ?: false,
            authMode = p[Keys.AUTH_MODE] ?: "NONE",
            activeUserId = p[Keys.ACTIVE_USER_ID] ?: GUEST_USER_ID,
            userDisplayName = p[Keys.USER_DISPLAY_NAME] ?: "",
            userEmail = p[Keys.USER_EMAIL] ?: "",
            sessionToken = p[Keys.SESSION_TOKEN] ?: "",
            lastSyncMillis = p[Keys.LAST_SYNC_MILLIS] ?: 0L,
            pendingSync = p[Keys.PENDING_SYNC] ?: false,
            privacyPolicyUrl = p[Keys.PRIVACY_POLICY_URL] ?: "https://pukurbondhu.app/privacy",
            termsUrl = p[Keys.TERMS_URL] ?: "https://pukurbondhu.app/terms"
        )
    }

    suspend fun current(): UserPrefs = prefsFlow.first()

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setWeatherCheckHour(hour: Int) {
        context.dataStore.edit { it[Keys.WEATHER_CHECK_HOUR] = hour.coerceIn(6, 22) }
    }

    suspend fun setMarketPricePerKg(price: Double) {
        context.dataStore.edit { it[Keys.MARKET_PRICE_KG] = price.coerceIn(50.0, 2000.0) }
    }

    suspend fun setVoiceAutoRead(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VOICE_AUTO_READ] = enabled }
    }

    suspend fun setGuestSession() {
        context.dataStore.edit {
            it[Keys.AUTH_MODE] = "GUEST"
            it[Keys.ACTIVE_USER_ID] = GUEST_USER_ID
            it[Keys.USER_DISPLAY_NAME] = "অফলাইন ব্যবহারকারী"
            it[Keys.USER_EMAIL] = ""
            it[Keys.SESSION_TOKEN] = ""
            it[Keys.PENDING_SYNC] = false
        }
    }

    suspend fun setAccountSession(
        userId: String,
        displayName: String,
        email: String,
        token: String
    ) {
        context.dataStore.edit {
            it[Keys.AUTH_MODE] = "ACCOUNT"
            it[Keys.ACTIVE_USER_ID] = userId
            it[Keys.USER_DISPLAY_NAME] = displayName
            it[Keys.USER_EMAIL] = email
            it[Keys.SESSION_TOKEN] = token
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun markPendingSync(pending: Boolean) {
        context.dataStore.edit { it[Keys.PENDING_SYNC] = pending }
    }

    suspend fun markSyncCompleted(timestampMillis: Long) {
        context.dataStore.edit {
            it[Keys.LAST_SYNC_MILLIS] = timestampMillis
            it[Keys.PENDING_SYNC] = false
        }
    }

    suspend fun clearSessionAndReset() {
        context.dataStore.edit {
            it[Keys.ONBOARDING_COMPLETED] = false
            it[Keys.AUTH_MODE] = "NONE"
            it[Keys.ACTIVE_USER_ID] = GUEST_USER_ID
            it[Keys.USER_DISPLAY_NAME] = ""
            it[Keys.USER_EMAIL] = ""
            it[Keys.SESSION_TOKEN] = ""
            it[Keys.LAST_SYNC_MILLIS] = 0L
            it[Keys.PENDING_SYNC] = false
            it[Keys.NOTIFICATIONS_ENABLED] = false
        }
    }
}
