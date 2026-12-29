package com.example.work

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.data.local.AppDatabase
import com.example.data.local.AppPreferences
import com.example.data.local.GUEST_USER_ID
import com.example.data.remote.CloudSyncService
import com.example.data.remote.OpenMeteoClient
import com.example.data.repository.PukurRepository
import com.example.domain.FarmingSystem
import java.util.Calendar
import java.util.concurrent.TimeUnit

class CloudSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefs = AppPreferences(applicationContext)
        val cur = prefs.current()
        if (cur.authMode != "ACCOUNT" || cur.activeUserId == GUEST_USER_ID || cur.sessionToken.isBlank()) {
            return Result.success()
        }
        val syncService = CloudSyncService(prefs)
        if (!syncService.isCloudSyncConfigured()) {
            return Result.success()
        }
        val repo = PukurRepository(AppDatabase.getInstance(applicationContext))
        val snapshot = repo.exportBackupJson(cur.activeUserId)
        val res = syncService.pushSnapshot(cur.activeUserId, cur.sessionToken, snapshot)
        return if (res.isSuccess) Result.success() else Result.retry()
    }
}

class WeatherRiskWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val activeUserId = AppPreferences(applicationContext).current().activeUserId
        val repo = PukurRepository(AppDatabase.getInstance(applicationContext))
        val pond = repo.getPrimaryPond(activeUserId) ?: return Result.success()
        val fetched = repo.refreshWeather(pond).getOrNull() ?: return Result.retry()
        val risk = OpenMeteoClient.assessRisk(fetched)

        if (risk.oxygenCrashRisk) {
            NotificationHelper.showNotification(
                context = applicationContext,
                id = 1001,
                channelId = NotificationHelper.CHANNEL_EMERGENCY,
                title = "জরুরি অক্সিজেন সতর্কতা!",
                body = "আগামীকাল ভোরে অক্সিজেন কমে যাওয়ার ঝুঁকি বেশি! আজ বিকেল থেকে খাবার ও সার দেওয়া বন্ধ রাখুন এবং অক্সিজেন ট্যাবলেট বা এয়ারেটার প্রস্তুত রাখুন।"
            )
        }
        if (risk.heavyRainRisk) {
            NotificationHelper.showNotification(
                context = applicationContext,
                id = 1002,
                channelId = NotificationHelper.CHANNEL_EMERGENCY,
                title = "ভারী বৃষ্টি ও বন্যা সতর্কতা",
                body = "আগামী ২৪ ঘণ্টায় ভারী বৃষ্টি হতে পারে। পাড়ের উচ্চতা ও নাইলন ওভারফ্লো জাল পরীক্ষা করুন যাতে মাছ বেরিয়ে না যায়।"
            )
        }
        if (risk.winterColdRisk) {
            NotificationHelper.showNotification(
                context = applicationContext,
                id = 1003,
                channelId = NotificationHelper.CHANNEL_REMINDER,
                title = "শীতের চাপ সতর্কতা",
                body = "তাপমাত্রা ১৮° সেঃ-এর নিচে নামছে। খাবার ৫০% কমান ও মাছের গায়ে ক্ষত পরীক্ষা করুন।"
            )
        }
        return Result.success()
    }
}

class CareReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val activeUserId = AppPreferences(applicationContext).current().activeUserId
        val db = AppDatabase.getInstance(applicationContext)
        val pond = db.pondDao().getPrimaryPond(activeUserId) ?: return Result.success()
        val activeSystem = FarmingSystem.fromCode(pond.farmingSystem)
        val now = System.currentTimeMillis()
        val daysSinceStart = ((now - pond.startDateMillis) / (24L * 60 * 60 * 1000)).coerceAtLeast(0L)

        // Periodic bottom / water quality reminder every 12 days
        if (daysSinceStart > 0 && daysSinceStart % 12L == 0L) {
            val (title, body) = when {
                activeSystem.needsSalinityMolting ->
                    "লবণাক্ততা ও পানির গুণমান যাচাই" to "চিংড়ির খোলস বদলের আগে পানির লবণাক্ততা (ppt), pH ও তলার কাদা পরীক্ষা করুন।"
                activeSystem.needsHighDensityAmmonia ->
                    "পানি পরিবর্তন ও অ্যামোনিয়া পরীক্ষা" to "উচ্চ ঘনত্ব চাষে ২০–৩০% পানি পরিবর্তন করুন এবং অ্যামোনিয়া মাত্রা যাচাই করুন।"
                else ->
                    "হররা টানার সময় হয়েছে" to "তলার বিষাক্ত অ্যামোনিয়া গ্যাস ছাড়তে আজ রোদেলা দুপুরে ইট বাঁধা দড়ি দিয়ে পুকুরে হররা টানুন।"
            }
            NotificationHelper.showNotification(
                context = applicationContext,
                id = 2001,
                channelId = NotificationHelper.CHANNEL_REMINDER,
                title = title,
                body = body
            )
        }
        // Monthly mineral / lime & salt reminder every 30 days
        if (daysSinceStart > 0 && daysSinceStart % 30L == 0L) {
            val (title, body) = when {
                activeSystem.needsSalinityMolting ->
                    "মাসিক ডলোমাইট ও মিনারেল পরিচর্যা" to "পূর্ণিমা বা অমাবস্যার আগে প্রতি শতাংশে ২০০–৩০০ গ্রাম ডলোমাইট চুন ও মিনারেল মিক্স দিন।"
                else ->
                    "মাসিক চুন ও লবণ পরিচর্যা" to "প্রতি শতাংশে ২০০–২৫০ গ্রাম কৃষি চুন ও ২০০ গ্রাম লবণ প্রয়োগের সময় হয়েছে।"
            }
            NotificationHelper.showNotification(
                context = applicationContext,
                id = 2002,
                channelId = NotificationHelper.CHANNEL_REMINDER,
                title = title,
                body = body
            )
        }
        // Duck vaccine due within next 24h (ONLY for systems that support ducks AND duck toggle enabled)
        val dueVaccines = db.duckVaccineDao().getAllVaccines().filter {
            !it.isDone && it.dueDateMillis in now..(now + 24L * 60 * 60 * 1000)
        }
        if (dueVaccines.isNotEmpty() && activeSystem.hasDucks && pond.duckEnabled) {
            NotificationHelper.showNotification(
                context = applicationContext,
                id = 2003,
                channelId = NotificationHelper.CHANNEL_REMINDER,
                title = "হাঁসের টিকার সময় হয়েছে",
                body = dueVaccines.joinToString(", ") { it.titleBn }
            )
        }
        // November winter ulcer prevention
        val month = Calendar.getInstance().get(Calendar.MONTH)
        if (month == Calendar.NOVEMBER && Calendar.getInstance().get(Calendar.DAY_OF_MONTH) == 1) {
            val body = if (activeSystem.needsSalinityMolting) {
                "নভেম্বর শুরু হয়েছে — চিংড়ির পানির তাপমাত্রা ও লবণাক্ততা পর্যবেক্ষণ করুন এবং খাবার কমিয়ে দিন।"
            } else {
                "নভেম্বর শুরু হয়েছে — প্রতি শতাংশে ১ কেজি চুন ও ১ কেজি লবণ প্রয়োগ করে শীতকালীন ক্ষত ঠেকান।"
            }
            NotificationHelper.showNotification(
                context = applicationContext,
                id = 2004,
                channelId = NotificationHelper.CHANNEL_REMINDER,
                title = "শীতকালীন রোগ প্রতিরোধ",
                body = body
            )
        }
        return Result.success()
    }
}

object WorkScheduler {
    private const val WEATHER_WORK = "pukur_weather_risk_work"
    private const val CARE_WORK = "pukur_care_reminder_work"
    private const val CLOUD_SYNC_WORK = "pukur_cloud_sync_work"

    fun scheduleCloudSync(context: Context) {
        val req = OneTimeWorkRequestBuilder<CloudSyncWorker>()
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            CLOUD_SYNC_WORK,
            ExistingWorkPolicy.REPLACE,
            req
        )
    }

    fun scheduleAll(context: Context, weatherHour: Int = 17, enabled: Boolean = true) {
        val wm = WorkManager.getInstance(context)
        if (!enabled) {
            wm.cancelUniqueWork(WEATHER_WORK)
            wm.cancelUniqueWork(CARE_WORK)
            return
        }

        val initialDelayMs = millisUntilHour(weatherHour)
        val weatherRequest = PeriodicWorkRequestBuilder<WeatherRiskWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(initialDelayMs, TimeUnit.MILLISECONDS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .build()

        wm.enqueueUniquePeriodicWork(
            WEATHER_WORK,
            ExistingPeriodicWorkPolicy.UPDATE,
            weatherRequest
        )

        val careRequest = PeriodicWorkRequestBuilder<CareReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(millisUntilHour(8), TimeUnit.MILLISECONDS)
            .build()

        wm.enqueueUniquePeriodicWork(
            CARE_WORK,
            ExistingPeriodicWorkPolicy.UPDATE,
            careRequest
        )
    }

    private fun millisUntilHour(targetHour: Int): Long {
        val now = Calendar.getInstance()
        val next = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, targetHour)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= now.timeInMillis) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        return (next.timeInMillis - now.timeInMillis).coerceAtLeast(60_000L)
    }
}
