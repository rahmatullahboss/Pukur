package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

const val GUEST_USER_ID = "guest_local"

@Entity(tableName = "ponds")
data class PondProfile(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val areaDecimal: Double,
    val avgDepthFeet: Double,
    val districtId: String,
    val duckEnabled: Boolean,
    val startDateMillis: Long,
    val duckArrivalDateMillis: Long? = null,
    val isPrimary: Boolean = true,
    val customLat: Double? = null,
    val customLon: Double? = null,
    // Phase 4 fields (added via Migration 1 -> 2)
    val farmingMode: Int = 1, // 1 = Beginner Safe, 2 = High-Value Hybrid, 3 = Commercial Intensive
    val hasRoadAccess: Boolean = true,
    val sunlightHours: Int = 7,
    // Phase 5 fields (added via Migration 2 -> 3)
    val userId: String = GUEST_USER_ID,
    val photoUri: String? = null,
    // Phase 6 fields (added via Migration 3 -> 4)
    val farmingSystem: String = "INTEGRATED_ZERO_WASTE",
    val waterType: String = "FRESH",
    val electricityAvailable: Boolean = true,
    val budgetBdt: Double = 0.0,
    val isActiveFarmTakeover: Boolean = false,
    val fishAgeMonths: Int = 0,
    val currentSpeciesBn: String = "",
    val currentAvgWeightG: Double = 0.0,
    val currentDailyFeedKg: Double = 0.0,
    val currentFeedTypeBn: String = "",
    val currentWaterConditionBn: String = "",
    val salinityPpt: Double = 0.0
)

@Entity(tableName = "roadmap_steps")
data class RoadmapStepEntity(
    @PrimaryKey val stepNumber: Int,
    val titleBn: String,
    val subtitleBn: String,
    val detailsBn: String,
    val safetyTipBn: String,
    val isCompleted: Boolean = false,
    val completedAtMillis: Long? = null
)

@Entity(tableName = "checklist_items")
data class ChecklistItemEntity(
    @PrimaryKey val id: String,
    val category: String, // "hatchery", "biosecurity", "bank_crop"
    val titleBn: String,
    val subtitleBn: String,
    val isChecked: Boolean = false
)

@Entity(tableName = "duck_vaccines")
data class DuckVaccineEntity(
    @PrimaryKey val id: String,
    val titleBn: String,
    val timingNoteBn: String,
    val dayOffset: Int,
    val isDone: Boolean = false,
    val dueDateMillis: Long = 0L
)

@Entity(tableName = "weather_cache")
data class WeatherCacheEntity(
    @PrimaryKey val districtId: String,
    val fetchedAtMillis: Long,
    val currentTempC: Double,
    val currentHumidity: Int,
    val currentCloudCover: Int,
    val currentPressureHpa: Double,
    val precipitation24hMm: Double,
    val minTempTomorrowC: Double,
    val maxTempTomorrowC: Double,
    val dawnCloudCover: Int,
    val dawnHumidity: Int,
    val pressureDropHpa: Double,
    val forecastJson: String
)

@Entity(tableName = "checkin_logs")
data class CheckInLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pondId: Long,
    val timestampMillis: Long,
    val weatherBn: String,
    val waterColorBn: String,
    val secchiInches: Int,
    val smellSurfaceBn: String,
    val fishBehaviorBn: String,
    val riskLevel: String,
    val summaryBn: String,
    val userId: String = GUEST_USER_ID
)

@Entity(tableName = "growth_logs")
data class GrowthLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pondId: Long,
    val timestampMillis: Long,
    val speciesBn: String,
    val avgWeightGrams: Double,
    val sampleCount: Int,
    val userId: String = GUEST_USER_ID
)

@Entity(tableName = "expense_logs")
data class ExpenseLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pondId: Long,
    val timestampMillis: Long,
    val type: String, // "EXPENSE" or "SAVING"
    val categoryBn: String,
    val amountBdt: Double,
    val noteBn: String,
    val userId: String = GUEST_USER_ID
)

@Entity(tableName = "mortality_logs")
data class MortalityLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pondId: Long,
    val timestampMillis: Long,
    val speciesBn: String,
    val count: Int,
    val symptomsBn: String,
    val userId: String = GUEST_USER_ID
)

@Entity(tableName = "diagnosis_history")
data class DiagnosisHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMillis: Long,
    val modeBn: String,
    val questionOrNoteBn: String,
    val diagnosisBn: String,
    val riskBadgeBn: String,
    val actionStepsBn: String,
    val dontsBn: String,
    val imagePath: String? = null,
    val userId: String = GUEST_USER_ID
)

@Entity(tableName = "emergency_contacts")
data class EmergencyContactEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val roleBn: String,
    val nameBn: String,
    val phoneNumber: String,
    val userId: String = GUEST_USER_ID
)

// ==================== Phase 4 Entities ====================

@Entity(tableName = "cashflow_scenarios")
data class CashflowScenarioEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nameBn: String,
    val areaDecimal: Double,
    val budgetBdt: Double,
    val fishPricePerKg: Double,
    val eggPricePerPiece: Double,
    val farmingMode: Int,
    val savedAtMillis: Long,
    val userId: String = GUEST_USER_ID
)

@Entity(tableName = "feed_mix_logs")
data class FeedMixLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pondId: Long,
    val timestampMillis: Long,
    val feedTypeBn: String, // "ঘরোয়া খৈল-কুঁড়া", "ভাসমান ফিড", "ডুবন্ত ফিড", "ফ্রি ঘাস"
    val quantityKg: Double,
    val costBdt: Double,
    val soaked24h: Boolean = true,
    val noteBn: String = "",
    val userId: String = GUEST_USER_ID
)

@Entity(tableName = "market_price_grades")
data class MarketPriceGradeEntity(
    @PrimaryKey val speciesKey: String, // "rui", "catla", "silver", "grass", "common", "egg"
    val speciesBn: String,
    val priceUnder600g: Double,
    val price600to1kg: Double,
    val priceOver1kg: Double,
    val updatedAtMillis: Long
)

@Entity(tableName = "academy_progress", primaryKeys = ["userId", "lessonId"])
data class AcademyProgressEntity(
    val userId: String = GUEST_USER_ID,
    val lessonId: String,
    val level: Int,
    val completed: Boolean = false,
    val completedAtMillis: Long? = null
)

@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMillis: Long,
    val score: Int,
    val totalQuestions: Int,
    val passed: Boolean,
    val userId: String = GUEST_USER_ID
)
