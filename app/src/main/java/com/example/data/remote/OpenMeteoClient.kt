package com.example.data.remote

import com.example.data.local.WeatherCacheEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class DailyForecastItem(
    val date: String,
    val minTempC: Double,
    val maxTempC: Double,
    val rainMm: Double,
    val cloudMean: Int
)

data class WeatherRiskAssessment(
    val oxygenCrashRisk: Boolean,
    val heavyRainRisk: Boolean,
    val winterColdRisk: Boolean,
    val feedReductionPercent: Int,
    val summaryBn: String,
    val alertsBn: List<String>
)

object OpenMeteoClient {
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    suspend fun fetchWeather(
        districtId: String,
        lat: Double,
        lon: Double
    ): Result<WeatherCacheEntity> = withContext(Dispatchers.IO) {
        runCatching {
            val url = "https://api.open-meteo.com/v1/forecast" +
                "?latitude=$lat&longitude=$lon" +
                "&current=temperature_2m,relative_humidity_2m,cloud_cover,surface_pressure" +
                "&hourly=temperature_2m,relative_humidity_2m,cloud_cover,precipitation,surface_pressure" +
                "&daily=temperature_2m_max,temperature_2m_min,precipitation_sum" +
                "&timezone=Asia%2FDhaka&forecast_days=3"

            val req = Request.Builder().url(url).get().build()
            val body = httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    error("আবহাওয়া সার্ভার ত্রুটি (${resp.code})")
                }
                resp.body?.string().orEmpty()
            }

            val root = JSONObject(body)
            val current = root.getJSONObject("current")
            val currentTemp = current.optDouble("temperature_2m", 28.0)
            val currentHumidity = current.optInt("relative_humidity_2m", 70)
            val currentCloud = current.optInt("cloud_cover", 40)
            val currentPressure = current.optDouble("surface_pressure", 1010.0)

            val hourly = root.getJSONObject("hourly")
            val hCloud = hourly.getJSONArray("cloud_cover")
            val hHumidity = hourly.getJSONArray("relative_humidity_2m")
            val hPrecip = hourly.getJSONArray("precipitation")
            val hPressure = hourly.getJSONArray("surface_pressure")

            // Estimate next 24h rain & dawn window (hours 24..30 correspond roughly to tomorrow 00:00..06:00 BDT)
            var precip24h = 0.0
            val rainLimit = minOf(24, hPrecip.length())
            for (i in 0 until rainLimit) {
                precip24h += hPrecip.optDouble(i, 0.0)
            }

            val dawnStart = minOf(24, hCloud.length())
            val dawnEnd = minOf(30, hCloud.length())
            var dawnCloudSum = 0
            var dawnHumSum = 0
            var dawnCount = 0
            for (i in dawnStart until dawnEnd) {
                dawnCloudSum += hCloud.optInt(i, currentCloud)
                dawnHumSum += hHumidity.optInt(i, currentHumidity)
                dawnCount++
            }
            val dawnCloud = if (dawnCount > 0) dawnCloudSum / dawnCount else currentCloud
            val dawnHum = if (dawnCount > 0) dawnHumSum / dawnCount else currentHumidity

            val minPressure = (0 until minOf(24, hPressure.length()))
                .minOfOrNull { hPressure.optDouble(it, currentPressure) } ?: currentPressure
            val pressureDrop = (currentPressure - minPressure).coerceAtLeast(0.0)

            val daily = root.getJSONObject("daily")
            val dDates = daily.getJSONArray("time")
            val dMax = daily.getJSONArray("temperature_2m_max")
            val dMin = daily.getJSONArray("temperature_2m_min")
            val dRain = daily.getJSONArray("precipitation_sum")

            val forecastArr = JSONArray()
            for (i in 0 until minOf(3, dDates.length())) {
                forecastArr.put(
                    JSONObject().apply {
                        put("date", dDates.optString(i))
                        put("min", dMin.optDouble(i, currentTemp))
                        put("max", dMax.optDouble(i, currentTemp))
                        put("rain", dRain.optDouble(i, 0.0))
                        put("cloud", if (i == 0) currentCloud else dawnCloud)
                    }
                )
            }

            val tomorrowIdx = if (dMin.length() > 1) 1 else 0
            val minTomorrow = dMin.optDouble(tomorrowIdx, currentTemp)
            val maxTomorrow = dMax.optDouble(tomorrowIdx, currentTemp)

            WeatherCacheEntity(
                districtId = districtId,
                fetchedAtMillis = System.currentTimeMillis(),
                currentTempC = currentTemp,
                currentHumidity = currentHumidity,
                currentCloudCover = currentCloud,
                currentPressureHpa = currentPressure,
                precipitation24hMm = precip24h,
                minTempTomorrowC = minTomorrow,
                maxTempTomorrowC = maxTomorrow,
                dawnCloudCover = dawnCloud,
                dawnHumidity = dawnHum,
                pressureDropHpa = pressureDrop,
                forecastJson = forecastArr.toString()
            )
        }
    }

    fun parseForecast(cache: WeatherCacheEntity?): List<DailyForecastItem> {
        if (cache == null || cache.forecastJson.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(cache.forecastJson)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                DailyForecastItem(
                    date = obj.optString("date"),
                    minTempC = obj.optDouble("min"),
                    maxTempC = obj.optDouble("max"),
                    rainMm = obj.optDouble("rain"),
                    cloudMean = obj.optInt("cloud")
                )
            }
        }.getOrDefault(emptyList())
    }

    fun assessRisk(cache: WeatherCacheEntity?): WeatherRiskAssessment {
        if (cache == null) {
            return WeatherRiskAssessment(
                oxygenCrashRisk = false,
                heavyRainRisk = false,
                winterColdRisk = false,
                feedReductionPercent = 0,
                summaryBn = "আবহাওয়া আপডেট করতে ইন্টারনেট সংযোগ চালু করে রিফ্রেশ করুন।",
                alertsBn = emptyList()
            )
        }

        val oxygenRisk = (cache.dawnCloudCover > 75 && cache.dawnHumidity > 80) ||
            (cache.currentCloudCover > 80 && cache.currentHumidity > 82) ||
            cache.pressureDropHpa >= 4.0
        val rainRisk = cache.precipitation24hMm > 30.0
        val coldRisk = cache.minTempTomorrowC < 18.0 || cache.currentTempC < 18.0

        val alerts = mutableListOf<String>()
        if (oxygenRisk) {
            alerts += "আগামীকাল ভোরে অক্সিজেন কমে যাওয়ার ঝুঁকি বেশি! আজ বিকেল থেকে খাবার ও সার দেওয়া বন্ধ রাখুন এবং অক্সিজেন ট্যাবলেট বা এয়ারেটার প্রস্তুত রাখুন।"
        }
        if (rainRisk) {
            alerts += "আগামী ২৪ ঘণ্টায় ভারী বৃষ্টির সম্ভাবনা (${com.example.core.BanglaUtils.formatDecimal(cache.precipitation24hMm, 0)} মিমি)! পাড়ের উচ্চতা ও নাইলন ওভারফ্লো জাল পরীক্ষা করুন।"
        }
        if (coldRisk) {
            alerts += "তাপমাত্রা ১৮° সেঃ-এর নিচে নামছে — সম্পূরক খাবার ৫০% কমান এবং মাছের গায়ে শীতকালীন ক্ষত আছে কি না লক্ষ্য করুন।"
        }

        val feedCut = when {
            oxygenRisk -> 100
            coldRisk || cache.currentTempC > 34.0 || cache.currentCloudCover > 70 -> 50
            else -> 0
        }

        val summary = when {
            oxygenRisk -> "উচ্চ ঝুঁকি: ভোরবেলা অক্সিজেন সংকটের আশঙ্কা"
            rainRisk -> "সতর্কতা: ভারী বৃষ্টি ও বন্যা ঝুঁকি"
            coldRisk -> "শীতের সতর্কতা: কম তাপমাত্রা"
            else -> "স্বাভাবিক আবহাওয়া — মাছ চাষের জন্য অনুকূল"
        }

        return WeatherRiskAssessment(
            oxygenCrashRisk = oxygenRisk,
            heavyRainRisk = rainRisk,
            winterColdRisk = coldRisk,
            feedReductionPercent = feedCut,
            summaryBn = summary,
            alertsBn = alerts
        )
    }
}
