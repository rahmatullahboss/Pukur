package com.example.data.repository

import com.example.core.BangladeshDistricts
import com.example.data.local.AcademyProgressEntity
import com.example.data.local.AppDatabase
import com.example.data.local.CashflowScenarioEntity
import com.example.data.local.CheckInLogEntity
import com.example.data.local.ChecklistItemEntity
import com.example.data.local.DiagnosisHistoryEntity
import com.example.data.local.DuckVaccineEntity
import com.example.data.local.EmergencyContactEntity
import com.example.data.local.ExpenseLogEntity
import com.example.data.local.FeedMixLogEntity
import com.example.data.local.GUEST_USER_ID
import com.example.data.local.GrowthLogEntity
import com.example.data.local.MarketPriceGradeEntity
import com.example.data.local.MortalityLogEntity
import com.example.data.local.PondProfile
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.RoadmapStepEntity
import com.example.data.local.WeatherCacheEntity
import com.example.data.remote.OpenMeteoClient
import com.example.domain.GuideContent
import com.example.domain.MarketDecisionEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class PukurRepository(private val db: AppDatabase) {

    // Static / Reference guides (not dummy user records)
    val roadmapSteps: Flow<List<RoadmapStepEntity>> = db.roadmapDao().observeSteps()
    val hatcheryChecklist: Flow<List<ChecklistItemEntity>> = db.checklistDao().observeByCategory("hatchery")
    val biosecurityChecklist: Flow<List<ChecklistItemEntity>> = db.checklistDao().observeByCategory("biosecurity")
    val duckVaccines: Flow<List<DuckVaccineEntity>> = db.duckVaccineDao().observeVaccines()
    val marketPriceGrades: Flow<List<MarketPriceGradeEntity>> = db.marketPriceGradeDao().observeGrades()

    // User-scoped reactive flows (ZERO cross-user leaks)
    fun observePonds(userId: String): Flow<List<PondProfile>> = db.pondDao().observePonds(userId)
    fun observePrimaryPond(userId: String): Flow<PondProfile?> = db.pondDao().observePrimaryPond(userId)
    fun observeCheckInLogs(userId: String): Flow<List<CheckInLogEntity>> = db.checkInDao().observeLogs(userId)
    fun observeGrowthLogs(userId: String): Flow<List<GrowthLogEntity>> = db.growthDao().observeLogs(userId)
    fun observeExpenseLogs(userId: String): Flow<List<ExpenseLogEntity>> = db.expenseDao().observeLogs(userId)
    fun observeMortalityLogs(userId: String): Flow<List<MortalityLogEntity>> = db.mortalityDao().observeLogs(userId)
    fun observeDiagnosisHistory(userId: String): Flow<List<DiagnosisHistoryEntity>> = db.diagnosisDao().observeHistory(userId)
    fun observeEmergencyContacts(userId: String): Flow<List<EmergencyContactEntity>> = db.contactDao().observeContacts(userId)
    fun observeCashflowScenarios(userId: String): Flow<List<CashflowScenarioEntity>> = db.cashflowScenarioDao().observeScenarios(userId)
    fun observeFeedMixLogs(userId: String): Flow<List<FeedMixLogEntity>> = db.feedMixDao().observeFeedLogs(userId)
    fun observeAcademyProgress(userId: String): Flow<List<AcademyProgressEntity>> = db.academyProgressDao().observeProgress(userId)
    fun observeQuizAttempts(userId: String): Flow<List<QuizAttemptEntity>> = db.quizAttemptDao().observeAttempts(userId)

    fun observeWeather(districtId: String): Flow<WeatherCacheEntity?> =
        db.weatherDao().observeWeather(districtId)

    /**
     * Seeds ONLY static reference curricula, checklists, vaccine templates, and baseline market grade labels.
     * NEVER seeds fake ponds, sample logs, dummy expenses, or pre-filled contact numbers.
     */
    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (db.roadmapDao().getAllSteps().isEmpty()) {
            db.roadmapDao().insertAll(GuideContent.initialRoadmapSteps())
        }
        if (db.checklistDao().getAllItems().isEmpty()) {
            db.checklistDao().insertAll(GuideContent.initialChecklists())
        }
        if (db.duckVaccineDao().getAllVaccines().isEmpty()) {
            db.duckVaccineDao().insertAll(GuideContent.initialDuckVaccines(System.currentTimeMillis()))
        }
        val existingKeys = db.marketPriceGradeDao().getAllGrades().map { it.speciesKey }.toSet()
        val missingGrades = MarketDecisionEngine.defaultMarketPrices().filter { it.speciesKey !in existingKeys }
        if (missingGrades.isNotEmpty()) {
            db.marketPriceGradeDao().insertAll(missingGrades)
        }
    }

    suspend fun savePond(pond: PondProfile): Long {
        val id = db.pondDao().upsertPond(pond)
        if (pond.isPrimary) {
            db.pondDao().setPrimary(pond.userId, if (pond.id == 0L) id else pond.id)
        }
        return id
    }

    suspend fun setPrimaryPond(userId: String, pondId: Long) = db.pondDao().setPrimary(userId, pondId)

    suspend fun deletePond(pond: PondProfile) = db.pondDao().deletePond(pond)

    suspend fun toggleRoadmapStep(step: RoadmapStepEntity) {
        val updated = step.copy(
            isCompleted = !step.isCompleted,
            completedAtMillis = if (!step.isCompleted) System.currentTimeMillis() else null
        )
        db.roadmapDao().updateStep(updated)
    }

    suspend fun toggleChecklist(id: String, checked: Boolean) = db.checklistDao().setChecked(id, checked)

    suspend fun toggleDuckVaccine(id: String, done: Boolean) = db.duckVaccineDao().setDone(id, done)

    suspend fun rescheduleDuckVaccines(arrivalMillis: Long) {
        val existing = db.duckVaccineDao().getAllVaccines()
        val doneMap = existing.associate { it.id to it.isDone }
        val refreshed = GuideContent.initialDuckVaccines(arrivalMillis).map {
            it.copy(isDone = doneMap[it.id] ?: false)
        }
        db.duckVaccineDao().insertAll(refreshed)
    }

    // Phase 4 repository helpers (userId scoped)
    suspend fun saveCashflowScenario(item: CashflowScenarioEntity) = db.cashflowScenarioDao().insert(item)
    suspend fun deleteCashflowScenario(item: CashflowScenarioEntity) = db.cashflowScenarioDao().delete(item)

    suspend fun insertFeedMixLog(item: FeedMixLogEntity) = db.feedMixDao().insert(item)
    suspend fun deleteFeedMixLog(item: FeedMixLogEntity) = db.feedMixDao().delete(item)

    suspend fun upsertMarketPriceGrade(item: MarketPriceGradeEntity) = db.marketPriceGradeDao().upsert(item)

    suspend fun setLessonCompleted(userId: String, lessonId: String, level: Int, completed: Boolean) {
        db.academyProgressDao().upsert(
            AcademyProgressEntity(
                userId = userId,
                lessonId = lessonId,
                level = level,
                completed = completed,
                completedAtMillis = if (completed) System.currentTimeMillis() else null
            )
        )
    }

    suspend fun insertQuizAttempt(userId: String, score: Int, total: Int) {
        val passed = total > 0 && (score * 100 / total) >= 80
        db.quizAttemptDao().insert(
            QuizAttemptEntity(
                timestampMillis = System.currentTimeMillis(),
                score = score,
                totalQuestions = total,
                passed = passed,
                userId = userId
            )
        )
    }

    suspend fun refreshWeather(pond: PondProfile): Result<WeatherCacheEntity> {
        val district = BangladeshDistricts.findById(pond.districtId)
        val lat = pond.customLat ?: district.lat
        val lon = pond.customLon ?: district.lon
        val result = OpenMeteoClient.fetchWeather(pond.districtId, lat, lon)
        result.onSuccess { db.weatherDao().upsert(it) }
        return result
    }

    suspend fun getCachedWeather(districtId: String): WeatherCacheEntity? =
        db.weatherDao().getWeather(districtId)

    suspend fun getPrimaryPond(userId: String = GUEST_USER_ID): PondProfile? =
        db.pondDao().getPrimaryPond(userId)

    suspend fun insertCheckIn(log: CheckInLogEntity) = db.checkInDao().insert(log)

    suspend fun insertGrowthLog(log: GrowthLogEntity) = db.growthDao().insert(log)
    suspend fun deleteGrowthLog(log: GrowthLogEntity) = db.growthDao().delete(log)

    suspend fun insertExpenseLog(log: ExpenseLogEntity) = db.expenseDao().insert(log)
    suspend fun deleteExpenseLog(log: ExpenseLogEntity) = db.expenseDao().delete(log)

    suspend fun insertMortalityLog(log: MortalityLogEntity) = db.mortalityDao().insert(log)
    suspend fun deleteMortalityLog(log: MortalityLogEntity) = db.mortalityDao().delete(log)

    suspend fun insertDiagnosis(item: DiagnosisHistoryEntity) = db.diagnosisDao().insert(item)
    suspend fun deleteDiagnosis(item: DiagnosisHistoryEntity) = db.diagnosisDao().delete(item)

    suspend fun saveContact(contact: EmergencyContactEntity) = db.contactDao().upsert(contact)
    suspend fun deleteContact(contact: EmergencyContactEntity) = db.contactDao().delete(contact)

    /**
     * Permanently deletes ALL local data for the given user account (Google Play Data Deletion requirement).
     */
    suspend fun deleteAllDataForUser(userId: String) = withContext(Dispatchers.IO) {
        db.pondDao().clearByUser(userId)
        db.checkInDao().clearByUser(userId)
        db.growthDao().clearByUser(userId)
        db.expenseDao().clearByUser(userId)
        db.mortalityDao().clearByUser(userId)
        db.diagnosisDao().clearByUser(userId)
        db.contactDao().clearByUser(userId)
        db.cashflowScenarioDao().clearByUser(userId)
        db.feedMixDao().clearByUser(userId)
        db.academyProgressDao().clearByUser(userId)
        db.quizAttemptDao().clearByUser(userId)
        db.roadmapDao().resetAll()
        db.checklistDao().resetAll()
        db.duckVaccineDao().resetAll()
    }

    suspend fun exportBackupJson(userId: String): String = withContext(Dispatchers.IO) {
        val root = JSONObject()
        root.put("version", 4)
        root.put("userId", userId)
        root.put("exportedAt", System.currentTimeMillis())

        root.put("ponds", JSONArray().apply {
            db.pondDao().getAllPonds(userId).forEach { p ->
                put(JSONObject().apply {
                    put("id", p.id); put("name", p.name); put("areaDecimal", p.areaDecimal)
                    put("avgDepthFeet", p.avgDepthFeet); put("districtId", p.districtId)
                    put("duckEnabled", p.duckEnabled); put("startDateMillis", p.startDateMillis)
                    put("duckArrivalDateMillis", p.duckArrivalDateMillis ?: 0L)
                    put("isPrimary", p.isPrimary)
                    put("farmingMode", p.farmingMode)
                    put("hasRoadAccess", p.hasRoadAccess)
                    put("sunlightHours", p.sunlightHours)
                    put("photoUri", p.photoUri ?: "")
                    put("farmingSystem", p.farmingSystem)
                    put("waterType", p.waterType)
                    put("electricityAvailable", p.electricityAvailable)
                    put("budgetBdt", p.budgetBdt)
                    put("isActiveFarmTakeover", p.isActiveFarmTakeover)
                    put("fishAgeMonths", p.fishAgeMonths)
                    put("currentSpeciesBn", p.currentSpeciesBn)
                    put("currentAvgWeightG", p.currentAvgWeightG)
                    put("currentDailyFeedKg", p.currentDailyFeedKg)
                    put("currentFeedTypeBn", p.currentFeedTypeBn)
                    put("currentWaterConditionBn", p.currentWaterConditionBn)
                    put("salinityPpt", p.salinityPpt)
                })
            }
        })

        root.put("roadmap", JSONArray().apply {
            db.roadmapDao().getAllSteps().forEach { s ->
                put(JSONObject().apply {
                    put("stepNumber", s.stepNumber); put("titleBn", s.titleBn)
                    put("subtitleBn", s.subtitleBn); put("detailsBn", s.detailsBn)
                    put("safetyTipBn", s.safetyTipBn); put("isCompleted", s.isCompleted)
                    put("completedAtMillis", s.completedAtMillis ?: 0L)
                })
            }
        })

        root.put("checkIns", JSONArray().apply {
            db.checkInDao().getAllLogs(userId).forEach { c ->
                put(JSONObject().apply {
                    put("pondId", c.pondId); put("timestampMillis", c.timestampMillis)
                    put("weatherBn", c.weatherBn); put("waterColorBn", c.waterColorBn)
                    put("secchiInches", c.secchiInches); put("smellSurfaceBn", c.smellSurfaceBn)
                    put("fishBehaviorBn", c.fishBehaviorBn); put("riskLevel", c.riskLevel)
                    put("summaryBn", c.summaryBn)
                })
            }
        })

        root.put("growthLogs", JSONArray().apply {
            db.growthDao().getAllLogsAsc(userId).forEach { g ->
                put(JSONObject().apply {
                    put("pondId", g.pondId); put("timestampMillis", g.timestampMillis)
                    put("speciesBn", g.speciesBn); put("avgWeightGrams", g.avgWeightGrams)
                    put("sampleCount", g.sampleCount)
                })
            }
        })

        root.put("expenses", JSONArray().apply {
            db.expenseDao().getAllLogs(userId).forEach { e ->
                put(JSONObject().apply {
                    put("pondId", e.pondId); put("timestampMillis", e.timestampMillis)
                    put("type", e.type); put("categoryBn", e.categoryBn)
                    put("amountBdt", e.amountBdt); put("noteBn", e.noteBn)
                })
            }
        })

        root.put("mortality", JSONArray().apply {
            db.mortalityDao().getAllLogs(userId).forEach { m ->
                put(JSONObject().apply {
                    put("pondId", m.pondId); put("timestampMillis", m.timestampMillis)
                    put("speciesBn", m.speciesBn); put("count", m.count)
                    put("symptomsBn", m.symptomsBn)
                })
            }
        })

        root.put("contacts", JSONArray().apply {
            db.contactDao().getAllContacts(userId).forEach { c ->
                put(JSONObject().apply {
                    put("roleBn", c.roleBn); put("nameBn", c.nameBn); put("phoneNumber", c.phoneNumber)
                })
            }
        })

        root.put("diagnosis", JSONArray().apply {
            db.diagnosisDao().getAllHistory(userId).forEach { d ->
                put(JSONObject().apply {
                    put("timestampMillis", d.timestampMillis); put("modeBn", d.modeBn)
                    put("questionOrNoteBn", d.questionOrNoteBn); put("diagnosisBn", d.diagnosisBn)
                    put("riskBadgeBn", d.riskBadgeBn); put("actionStepsBn", d.actionStepsBn)
                    put("dontsBn", d.dontsBn)
                })
            }
        })

        root.put("cashflowScenarios", JSONArray().apply {
            db.cashflowScenarioDao().getAllScenarios(userId).forEach { s ->
                put(JSONObject().apply {
                    put("nameBn", s.nameBn); put("areaDecimal", s.areaDecimal)
                    put("budgetBdt", s.budgetBdt); put("fishPricePerKg", s.fishPricePerKg)
                    put("eggPricePerPiece", s.eggPricePerPiece); put("farmingMode", s.farmingMode)
                    put("savedAtMillis", s.savedAtMillis)
                })
            }
        })

        root.put("feedMixLogs", JSONArray().apply {
            db.feedMixDao().getAllFeedLogs(userId).forEach { f ->
                put(JSONObject().apply {
                    put("pondId", f.pondId); put("timestampMillis", f.timestampMillis)
                    put("feedTypeBn", f.feedTypeBn); put("quantityKg", f.quantityKg)
                    put("costBdt", f.costBdt); put("soaked24h", f.soaked24h)
                    put("noteBn", f.noteBn)
                })
            }
        })

        root.put("marketPriceGrades", JSONArray().apply {
            db.marketPriceGradeDao().getAllGrades().forEach { g ->
                put(JSONObject().apply {
                    put("speciesKey", g.speciesKey); put("speciesBn", g.speciesBn)
                    put("priceUnder600g", g.priceUnder600g); put("price600to1kg", g.price600to1kg)
                    put("priceOver1kg", g.priceOver1kg); put("updatedAtMillis", g.updatedAtMillis)
                })
            }
        })

        root.put("academyProgress", JSONArray().apply {
            db.academyProgressDao().getAllProgress(userId).forEach { a ->
                put(JSONObject().apply {
                    put("lessonId", a.lessonId); put("level", a.level)
                    put("completed", a.completed); put("completedAtMillis", a.completedAtMillis ?: 0L)
                })
            }
        })

        root.put("quizAttempts", JSONArray().apply {
            db.quizAttemptDao().getAllAttempts(userId).forEach { q ->
                put(JSONObject().apply {
                    put("timestampMillis", q.timestampMillis); put("score", q.score)
                    put("totalQuestions", q.totalQuestions); put("passed", q.passed)
                })
            }
        })

        root.toString(2)
    }

    suspend fun importBackupJson(userId: String, json: String): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val root = JSONObject(json)
            var count = 0

            root.optJSONArray("ponds")?.let { arr ->
                db.pondDao().clearByUser(userId)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val area = o.optDouble("areaDecimal", 0.0)
                    val depth = o.optDouble("avgDepthFeet", 0.0)
                    if (area <= 0.0 || depth <= 0.0) continue
                    db.pondDao().upsertPond(
                        PondProfile(
                            id = 0L,
                            name = o.getString("name"),
                            areaDecimal = area,
                            avgDepthFeet = depth,
                            districtId = o.optString("districtId", "dhaka"),
                            duckEnabled = o.optBoolean("duckEnabled", false),
                            startDateMillis = o.optLong("startDateMillis", System.currentTimeMillis()),
                            duckArrivalDateMillis = o.optLong("duckArrivalDateMillis", 0L).takeIf { it > 0L },
                            isPrimary = o.optBoolean("isPrimary", i == 0),
                            farmingMode = o.optInt("farmingMode", 1),
                            hasRoadAccess = o.optBoolean("hasRoadAccess", true),
                            sunlightHours = o.optInt("sunlightHours", 7),
                            userId = userId,
                            photoUri = o.optString("photoUri", "").takeIf { it.isNotBlank() },
                            farmingSystem = o.optString("farmingSystem", "INTEGRATED_ZERO_WASTE"),
                            waterType = o.optString("waterType", "FRESH"),
                            electricityAvailable = o.optBoolean("electricityAvailable", false),
                            budgetBdt = o.optDouble("budgetBdt", 0.0),
                            isActiveFarmTakeover = o.optBoolean("isActiveFarmTakeover", false),
                            fishAgeMonths = o.optInt("fishAgeMonths", 0),
                            currentSpeciesBn = o.optString("currentSpeciesBn", ""),
                            currentAvgWeightG = o.optDouble("currentAvgWeightG", 0.0),
                            currentDailyFeedKg = o.optDouble("currentDailyFeedKg", 0.0),
                            currentFeedTypeBn = o.optString("currentFeedTypeBn", ""),
                            currentWaterConditionBn = o.optString("currentWaterConditionBn", ""),
                            salinityPpt = o.optDouble("salinityPpt", 0.0)
                        )
                    )
                    count++
                }
            }

            root.optJSONArray("roadmap")?.let { arr ->
                val items = (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    RoadmapStepEntity(
                        stepNumber = o.getInt("stepNumber"),
                        titleBn = o.getString("titleBn"),
                        subtitleBn = o.getString("subtitleBn"),
                        detailsBn = o.getString("detailsBn"),
                        safetyTipBn = o.getString("safetyTipBn"),
                        isCompleted = o.optBoolean("isCompleted", false),
                        completedAtMillis = o.optLong("completedAtMillis", 0L).takeIf { it > 0L }
                    )
                }
                if (items.isNotEmpty()) {
                    db.roadmapDao().insertAll(items)
                    count += items.size
                }
            }

            root.optJSONArray("checkIns")?.let { arr ->
                db.checkInDao().clearByUser(userId)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.checkInDao().insert(
                        CheckInLogEntity(
                            pondId = o.optLong("pondId", 0L),
                            timestampMillis = o.optLong("timestampMillis", System.currentTimeMillis()),
                            weatherBn = o.getString("weatherBn"),
                            waterColorBn = o.getString("waterColorBn"),
                            secchiInches = o.optInt("secchiInches", 14),
                            smellSurfaceBn = o.getString("smellSurfaceBn"),
                            fishBehaviorBn = o.getString("fishBehaviorBn"),
                            riskLevel = o.optString("riskLevel", "SAFE"),
                            summaryBn = o.optString("summaryBn", ""),
                            userId = userId
                        )
                    )
                    count++
                }
            }

            root.optJSONArray("growthLogs")?.let { arr ->
                db.growthDao().clearByUser(userId)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.growthDao().insert(
                        GrowthLogEntity(
                            pondId = o.optLong("pondId", 0L),
                            timestampMillis = o.optLong("timestampMillis", System.currentTimeMillis()),
                            speciesBn = o.getString("speciesBn"),
                            avgWeightGrams = o.getDouble("avgWeightGrams"),
                            sampleCount = o.optInt("sampleCount", 5),
                            userId = userId
                        )
                    )
                    count++
                }
            }

            root.optJSONArray("expenses")?.let { arr ->
                db.expenseDao().clearByUser(userId)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.expenseDao().insert(
                        ExpenseLogEntity(
                            pondId = o.optLong("pondId", 0L),
                            timestampMillis = o.optLong("timestampMillis", System.currentTimeMillis()),
                            type = o.optString("type", "EXPENSE"),
                            categoryBn = o.getString("categoryBn"),
                            amountBdt = o.getDouble("amountBdt"),
                            noteBn = o.optString("noteBn", ""),
                            userId = userId
                        )
                    )
                    count++
                }
            }

            root.optJSONArray("mortality")?.let { arr ->
                db.mortalityDao().clearByUser(userId)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.mortalityDao().insert(
                        MortalityLogEntity(
                            pondId = o.optLong("pondId", 0L),
                            timestampMillis = o.optLong("timestampMillis", System.currentTimeMillis()),
                            speciesBn = o.getString("speciesBn"),
                            count = o.optInt("count", 1),
                            symptomsBn = o.optString("symptomsBn", ""),
                            userId = userId
                        )
                    )
                    count++
                }
            }

            root.optJSONArray("contacts")?.let { arr ->
                db.contactDao().clearByUser(userId)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.contactDao().upsert(
                        EmergencyContactEntity(
                            roleBn = o.getString("roleBn"),
                            nameBn = o.optString("nameBn", ""),
                            phoneNumber = o.optString("phoneNumber", ""),
                            userId = userId
                        )
                    )
                    count++
                }
            }

            root.optJSONArray("diagnosis")?.let { arr ->
                db.diagnosisDao().clearByUser(userId)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.diagnosisDao().insert(
                        DiagnosisHistoryEntity(
                            timestampMillis = o.optLong("timestampMillis", System.currentTimeMillis()),
                            modeBn = o.optString("modeBn", "সাধারণ সমস্যা"),
                            questionOrNoteBn = o.optString("questionOrNoteBn", ""),
                            diagnosisBn = o.optString("diagnosisBn", ""),
                            riskBadgeBn = o.optString("riskBadgeBn", "মাঝারি"),
                            actionStepsBn = o.optString("actionStepsBn", ""),
                            dontsBn = o.optString("dontsBn", ""),
                            userId = userId
                        )
                    )
                    count++
                }
            }

            root.optJSONArray("cashflowScenarios")?.let { arr ->
                db.cashflowScenarioDao().clearByUser(userId)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val area = o.optDouble("areaDecimal", 0.0)
                    if (area <= 0.0) continue
                    db.cashflowScenarioDao().insert(
                        CashflowScenarioEntity(
                            nameBn = o.optString("nameBn", "সংরক্ষিত হিসাব"),
                            areaDecimal = area,
                            budgetBdt = o.optDouble("budgetBdt", 0.0),
                            fishPricePerKg = o.optDouble("fishPricePerKg", 0.0),
                            eggPricePerPiece = o.optDouble("eggPricePerPiece", 0.0),
                            farmingMode = o.optInt("farmingMode", 1),
                            savedAtMillis = o.optLong("savedAtMillis", System.currentTimeMillis()),
                            userId = userId
                        )
                    )
                    count++
                }
            }

            root.optJSONArray("feedMixLogs")?.let { arr ->
                db.feedMixDao().clearByUser(userId)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.feedMixDao().insert(
                        FeedMixLogEntity(
                            pondId = o.optLong("pondId", 0L),
                            timestampMillis = o.optLong("timestampMillis", System.currentTimeMillis()),
                            feedTypeBn = o.optString("feedTypeBn", "ঘরোয়া খৈল-কুঁড়া"),
                            quantityKg = o.optDouble("quantityKg", 0.0),
                            costBdt = o.optDouble("costBdt", 0.0),
                            soaked24h = o.optBoolean("soaked24h", true),
                            noteBn = o.optString("noteBn", ""),
                            userId = userId
                        )
                    )
                    count++
                }
            }

            root.optJSONArray("marketPriceGrades")?.let { arr ->
                val items = (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    MarketPriceGradeEntity(
                        speciesKey = o.getString("speciesKey"),
                        speciesBn = o.optString("speciesBn", ""),
                        priceUnder600g = o.optDouble("priceUnder600g", 0.0),
                        price600to1kg = o.optDouble("price600to1kg", 0.0),
                        priceOver1kg = o.optDouble("priceOver1kg", 0.0),
                        updatedAtMillis = o.optLong("updatedAtMillis", System.currentTimeMillis())
                    )
                }
                if (items.isNotEmpty()) {
                    db.marketPriceGradeDao().clearAll()
                    db.marketPriceGradeDao().insertAll(items)
                    count += items.size
                }
            }

            root.optJSONArray("academyProgress")?.let { arr ->
                db.academyProgressDao().clearByUser(userId)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.academyProgressDao().upsert(
                        AcademyProgressEntity(
                            userId = userId,
                            lessonId = o.getString("lessonId"),
                            level = o.optInt("level", 1),
                            completed = o.optBoolean("completed", false),
                            completedAtMillis = o.optLong("completedAtMillis", 0L).takeIf { it > 0L }
                        )
                    )
                    count++
                }
            }

            root.optJSONArray("quizAttempts")?.let { arr ->
                db.quizAttemptDao().clearByUser(userId)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.quizAttemptDao().insert(
                        QuizAttemptEntity(
                            timestampMillis = o.optLong("timestampMillis", System.currentTimeMillis()),
                            score = o.optInt("score", 0),
                            totalQuestions = o.optInt("totalQuestions", 12),
                            passed = o.optBoolean("passed", false),
                            userId = userId
                        )
                    )
                    count++
                }
            }

            count
        }
    }
}
