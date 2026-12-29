package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PondDao {
    @Query("SELECT * FROM ponds WHERE userId = :userId ORDER BY isPrimary DESC, id ASC")
    fun observePonds(userId: String): Flow<List<PondProfile>>

    @Query("SELECT * FROM ponds WHERE userId = :userId ORDER BY isPrimary DESC, id ASC LIMIT 1")
    fun observePrimaryPond(userId: String): Flow<PondProfile?>

    @Query("SELECT * FROM ponds WHERE userId = :userId ORDER BY isPrimary DESC, id ASC LIMIT 1")
    suspend fun getPrimaryPond(userId: String): PondProfile?

    @Query("SELECT * FROM ponds WHERE userId = :userId")
    suspend fun getAllPonds(userId: String): List<PondProfile>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPond(pond: PondProfile): Long

    @Query("UPDATE ponds SET isPrimary = CASE WHEN id = :pondId THEN 1 ELSE 0 END WHERE userId = :userId")
    suspend fun setPrimary(userId: String, pondId: Long)

    @Delete
    suspend fun deletePond(pond: PondProfile)

    @Query("DELETE FROM ponds WHERE userId = :userId")
    suspend fun clearByUser(userId: String)
}

@Dao
interface RoadmapDao {
    @Query("SELECT * FROM roadmap_steps ORDER BY stepNumber ASC")
    fun observeSteps(): Flow<List<RoadmapStepEntity>>

    @Query("SELECT * FROM roadmap_steps ORDER BY stepNumber ASC")
    suspend fun getAllSteps(): List<RoadmapStepEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(steps: List<RoadmapStepEntity>)

    @Update
    suspend fun updateStep(step: RoadmapStepEntity)

    @Query("UPDATE roadmap_steps SET isCompleted = 0, completedAtMillis = NULL")
    suspend fun resetAll()

    @Query("DELETE FROM roadmap_steps")
    suspend fun clearAll()
}

@Dao
interface ChecklistDao {
    @Query("SELECT * FROM checklist_items WHERE category = :category ORDER BY id ASC")
    fun observeByCategory(category: String): Flow<List<ChecklistItemEntity>>

    @Query("SELECT * FROM checklist_items")
    suspend fun getAllItems(): List<ChecklistItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ChecklistItemEntity>)

    @Query("UPDATE checklist_items SET isChecked = :checked WHERE id = :id")
    suspend fun setChecked(id: String, checked: Boolean)

    @Query("UPDATE checklist_items SET isChecked = 0")
    suspend fun resetAll()

    @Query("DELETE FROM checklist_items")
    suspend fun clearAll()
}

@Dao
interface DuckVaccineDao {
    @Query("SELECT * FROM duck_vaccines ORDER BY dayOffset ASC")
    fun observeVaccines(): Flow<List<DuckVaccineEntity>>

    @Query("SELECT * FROM duck_vaccines ORDER BY dayOffset ASC")
    suspend fun getAllVaccines(): List<DuckVaccineEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<DuckVaccineEntity>)

    @Query("UPDATE duck_vaccines SET isDone = :done WHERE id = :id")
    suspend fun setDone(id: String, done: Boolean)

    @Query("UPDATE duck_vaccines SET isDone = 0")
    suspend fun resetAll()

    @Query("DELETE FROM duck_vaccines")
    suspend fun clearAll()
}

@Dao
interface WeatherDao {
    @Query("SELECT * FROM weather_cache WHERE districtId = :districtId LIMIT 1")
    fun observeWeather(districtId: String): Flow<WeatherCacheEntity?>

    @Query("SELECT * FROM weather_cache WHERE districtId = :districtId LIMIT 1")
    suspend fun getWeather(districtId: String): WeatherCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(cache: WeatherCacheEntity)
}

@Dao
interface CheckInDao {
    @Query("SELECT * FROM checkin_logs WHERE userId = :userId ORDER BY timestampMillis DESC")
    fun observeLogs(userId: String): Flow<List<CheckInLogEntity>>

    @Query("SELECT * FROM checkin_logs WHERE userId = :userId ORDER BY timestampMillis DESC")
    suspend fun getAllLogs(userId: String): List<CheckInLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: CheckInLogEntity)

    @Query("DELETE FROM checkin_logs WHERE userId = :userId")
    suspend fun clearByUser(userId: String)
}

@Dao
interface GrowthDao {
    @Query("SELECT * FROM growth_logs WHERE userId = :userId ORDER BY timestampMillis DESC")
    fun observeLogs(userId: String): Flow<List<GrowthLogEntity>>

    @Query("SELECT * FROM growth_logs WHERE userId = :userId ORDER BY timestampMillis ASC")
    suspend fun getAllLogsAsc(userId: String): List<GrowthLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: GrowthLogEntity)

    @Delete
    suspend fun delete(log: GrowthLogEntity)

    @Query("DELETE FROM growth_logs WHERE userId = :userId")
    suspend fun clearByUser(userId: String)
}

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expense_logs WHERE userId = :userId ORDER BY timestampMillis DESC")
    fun observeLogs(userId: String): Flow<List<ExpenseLogEntity>>

    @Query("SELECT * FROM expense_logs WHERE userId = :userId ORDER BY timestampMillis DESC")
    suspend fun getAllLogs(userId: String): List<ExpenseLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: ExpenseLogEntity)

    @Delete
    suspend fun delete(log: ExpenseLogEntity)

    @Query("DELETE FROM expense_logs WHERE userId = :userId")
    suspend fun clearByUser(userId: String)
}

@Dao
interface MortalityDao {
    @Query("SELECT * FROM mortality_logs WHERE userId = :userId ORDER BY timestampMillis DESC")
    fun observeLogs(userId: String): Flow<List<MortalityLogEntity>>

    @Query("SELECT * FROM mortality_logs WHERE userId = :userId ORDER BY timestampMillis DESC")
    suspend fun getAllLogs(userId: String): List<MortalityLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: MortalityLogEntity)

    @Delete
    suspend fun delete(log: MortalityLogEntity)

    @Query("DELETE FROM mortality_logs WHERE userId = :userId")
    suspend fun clearByUser(userId: String)
}

@Dao
interface DiagnosisDao {
    @Query("SELECT * FROM diagnosis_history WHERE userId = :userId ORDER BY timestampMillis DESC")
    fun observeHistory(userId: String): Flow<List<DiagnosisHistoryEntity>>

    @Query("SELECT * FROM diagnosis_history WHERE userId = :userId ORDER BY timestampMillis DESC")
    suspend fun getAllHistory(userId: String): List<DiagnosisHistoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: DiagnosisHistoryEntity)

    @Delete
    suspend fun delete(item: DiagnosisHistoryEntity)

    @Query("DELETE FROM diagnosis_history WHERE userId = :userId")
    suspend fun clearByUser(userId: String)
}

@Dao
interface ContactDao {
    @Query("SELECT * FROM emergency_contacts WHERE userId = :userId ORDER BY id ASC")
    fun observeContacts(userId: String): Flow<List<EmergencyContactEntity>>

    @Query("SELECT * FROM emergency_contacts WHERE userId = :userId ORDER BY id ASC")
    suspend fun getAllContacts(userId: String): List<EmergencyContactEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(contact: EmergencyContactEntity)

    @Delete
    suspend fun delete(contact: EmergencyContactEntity)

    @Query("DELETE FROM emergency_contacts WHERE userId = :userId")
    suspend fun clearByUser(userId: String)
}

// ==================== Phase 4 DAOs ====================

@Dao
interface CashflowScenarioDao {
    @Query("SELECT * FROM cashflow_scenarios WHERE userId = :userId ORDER BY savedAtMillis DESC")
    fun observeScenarios(userId: String): Flow<List<CashflowScenarioEntity>>

    @Query("SELECT * FROM cashflow_scenarios WHERE userId = :userId ORDER BY savedAtMillis DESC")
    suspend fun getAllScenarios(userId: String): List<CashflowScenarioEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: CashflowScenarioEntity)

    @Delete
    suspend fun delete(item: CashflowScenarioEntity)

    @Query("DELETE FROM cashflow_scenarios WHERE userId = :userId")
    suspend fun clearByUser(userId: String)
}

@Dao
interface FeedMixDao {
    @Query("SELECT * FROM feed_mix_logs WHERE userId = :userId ORDER BY timestampMillis DESC")
    fun observeFeedLogs(userId: String): Flow<List<FeedMixLogEntity>>

    @Query("SELECT * FROM feed_mix_logs WHERE userId = :userId ORDER BY timestampMillis DESC")
    suspend fun getAllFeedLogs(userId: String): List<FeedMixLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: FeedMixLogEntity)

    @Delete
    suspend fun delete(item: FeedMixLogEntity)

    @Query("DELETE FROM feed_mix_logs WHERE userId = :userId")
    suspend fun clearByUser(userId: String)
}

@Dao
interface MarketPriceGradeDao {
    @Query("SELECT * FROM market_price_grades ORDER BY speciesKey ASC")
    fun observeGrades(): Flow<List<MarketPriceGradeEntity>>

    @Query("SELECT * FROM market_price_grades ORDER BY speciesKey ASC")
    suspend fun getAllGrades(): List<MarketPriceGradeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<MarketPriceGradeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: MarketPriceGradeEntity)

    @Query("DELETE FROM market_price_grades")
    suspend fun clearAll()
}

@Dao
interface AcademyProgressDao {
    @Query("SELECT * FROM academy_progress WHERE userId = :userId")
    fun observeProgress(userId: String): Flow<List<AcademyProgressEntity>>

    @Query("SELECT * FROM academy_progress WHERE userId = :userId")
    suspend fun getAllProgress(userId: String): List<AcademyProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: AcademyProgressEntity)

    @Query("DELETE FROM academy_progress WHERE userId = :userId")
    suspend fun clearByUser(userId: String)
}

@Dao
interface QuizAttemptDao {
    @Query("SELECT * FROM quiz_attempts WHERE userId = :userId ORDER BY timestampMillis DESC")
    fun observeAttempts(userId: String): Flow<List<QuizAttemptEntity>>

    @Query("SELECT * FROM quiz_attempts WHERE userId = :userId ORDER BY timestampMillis DESC")
    suspend fun getAllAttempts(userId: String): List<QuizAttemptEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: QuizAttemptEntity)

    @Query("DELETE FROM quiz_attempts WHERE userId = :userId")
    suspend fun clearByUser(userId: String)
}
