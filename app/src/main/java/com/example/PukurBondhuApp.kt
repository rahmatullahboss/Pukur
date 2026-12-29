package com.example

import android.app.Application
import com.example.data.local.AppDatabase
import com.example.data.local.AppPreferences
import com.example.data.remote.AuthRepository
import com.example.data.remote.CloudAndGuestAuthRepository
import com.example.data.remote.CloudSyncService
import com.example.data.remote.GeminiAiService
import com.example.data.repository.PukurRepository
import com.example.work.NotificationHelper
import com.example.work.WorkScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AppContainer(app: Application) {
    val database: AppDatabase by lazy { AppDatabase.getInstance(app) }
    val repository: PukurRepository by lazy { PukurRepository(database) }
    val preferences: AppPreferences by lazy { AppPreferences(app) }
    val authRepository: AuthRepository by lazy { CloudAndGuestAuthRepository(preferences) }
    val geminiAiService: GeminiAiService by lazy { GeminiAiService(preferences) }
    val cloudSyncService: CloudSyncService by lazy { CloudSyncService(preferences) }
}

class PukurBondhuApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.createChannels(this)
        // Schedule background reminders & offline-first cloud sync for signed-in users
        CoroutineScope(Dispatchers.IO).launch {
            val prefs = container.preferences.current()
            if (prefs.notificationsEnabled) {
                WorkScheduler.scheduleAll(
                    this@PukurBondhuApp,
                    weatherHour = prefs.weatherCheckHour,
                    enabled = true
                )
            }
            if (prefs.authMode == "ACCOUNT" && prefs.pendingSync && container.cloudSyncService.isCloudSyncConfigured()) {
                WorkScheduler.scheduleCloudSync(this@PukurBondhuApp)
            }
        }
    }
}
