package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        PondProfile::class,
        RoadmapStepEntity::class,
        ChecklistItemEntity::class,
        DuckVaccineEntity::class,
        WeatherCacheEntity::class,
        CheckInLogEntity::class,
        GrowthLogEntity::class,
        ExpenseLogEntity::class,
        MortalityLogEntity::class,
        DiagnosisHistoryEntity::class,
        EmergencyContactEntity::class,
        // Phase 4
        CashflowScenarioEntity::class,
        FeedMixLogEntity::class,
        MarketPriceGradeEntity::class,
        AcademyProgressEntity::class,
        QuizAttemptEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun pondDao(): PondDao
    abstract fun roadmapDao(): RoadmapDao
    abstract fun checklistDao(): ChecklistDao
    abstract fun duckVaccineDao(): DuckVaccineDao
    abstract fun weatherDao(): WeatherDao
    abstract fun checkInDao(): CheckInDao
    abstract fun growthDao(): GrowthDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun mortalityDao(): MortalityDao
    abstract fun diagnosisDao(): DiagnosisDao
    abstract fun contactDao(): ContactDao

    // Phase 4 DAOs
    abstract fun cashflowScenarioDao(): CashflowScenarioDao
    abstract fun feedMixDao(): FeedMixDao
    abstract fun marketPriceGradeDao(): MarketPriceGradeDao
    abstract fun academyProgressDao(): AcademyProgressDao
    abstract fun quizAttemptDao(): QuizAttemptDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE ponds ADD COLUMN farmingMode INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE ponds ADD COLUMN hasRoadAccess INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE ponds ADD COLUMN sunlightHours INTEGER NOT NULL DEFAULT 7")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS cashflow_scenarios (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        nameBn TEXT NOT NULL,
                        areaDecimal REAL NOT NULL,
                        budgetBdt REAL NOT NULL,
                        fishPricePerKg REAL NOT NULL,
                        eggPricePerPiece REAL NOT NULL,
                        farmingMode INTEGER NOT NULL,
                        savedAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS feed_mix_logs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        pondId INTEGER NOT NULL,
                        timestampMillis INTEGER NOT NULL,
                        feedTypeBn TEXT NOT NULL,
                        quantityKg REAL NOT NULL,
                        costBdt REAL NOT NULL,
                        soaked24h INTEGER NOT NULL DEFAULT 1,
                        noteBn TEXT NOT NULL DEFAULT ''
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS market_price_grades (
                        speciesKey TEXT NOT NULL PRIMARY KEY,
                        speciesBn TEXT NOT NULL,
                        priceUnder600g REAL NOT NULL,
                        price600to1kg REAL NOT NULL,
                        priceOver1kg REAL NOT NULL,
                        updatedAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS academy_progress (
                        lessonId TEXT NOT NULL PRIMARY KEY,
                        level INTEGER NOT NULL,
                        completed INTEGER NOT NULL DEFAULT 0,
                        completedAtMillis INTEGER
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS quiz_attempts (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        timestampMillis INTEGER NOT NULL,
                        score INTEGER NOT NULL,
                        totalQuestions INTEGER NOT NULL,
                        passed INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE ponds ADD COLUMN userId TEXT NOT NULL DEFAULT 'guest_local'")
                db.execSQL("ALTER TABLE ponds ADD COLUMN photoUri TEXT")
                db.execSQL("ALTER TABLE checkin_logs ADD COLUMN userId TEXT NOT NULL DEFAULT 'guest_local'")
                db.execSQL("ALTER TABLE growth_logs ADD COLUMN userId TEXT NOT NULL DEFAULT 'guest_local'")
                db.execSQL("ALTER TABLE expense_logs ADD COLUMN userId TEXT NOT NULL DEFAULT 'guest_local'")
                db.execSQL("ALTER TABLE mortality_logs ADD COLUMN userId TEXT NOT NULL DEFAULT 'guest_local'")
                db.execSQL("ALTER TABLE diagnosis_history ADD COLUMN userId TEXT NOT NULL DEFAULT 'guest_local'")
                db.execSQL("ALTER TABLE emergency_contacts ADD COLUMN userId TEXT NOT NULL DEFAULT 'guest_local'")
                db.execSQL("ALTER TABLE cashflow_scenarios ADD COLUMN userId TEXT NOT NULL DEFAULT 'guest_local'")
                db.execSQL("ALTER TABLE feed_mix_logs ADD COLUMN userId TEXT NOT NULL DEFAULT 'guest_local'")
                db.execSQL("ALTER TABLE quiz_attempts ADD COLUMN userId TEXT NOT NULL DEFAULT 'guest_local'")

                // Recreate academy_progress with composite primary key (userId, lessonId)
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS academy_progress_new (
                        userId TEXT NOT NULL,
                        lessonId TEXT NOT NULL,
                        level INTEGER NOT NULL,
                        completed INTEGER NOT NULL DEFAULT 0,
                        completedAtMillis INTEGER,
                        PRIMARY KEY(userId, lessonId)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO academy_progress_new (userId, lessonId, level, completed, completedAtMillis)
                    SELECT 'guest_local', lessonId, level, completed, completedAtMillis FROM academy_progress
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE academy_progress")
                db.execSQL("ALTER TABLE academy_progress_new RENAME TO academy_progress")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE ponds ADD COLUMN farmingSystem TEXT NOT NULL DEFAULT 'INTEGRATED_ZERO_WASTE'")
                db.execSQL("ALTER TABLE ponds ADD COLUMN waterType TEXT NOT NULL DEFAULT 'FRESH'")
                db.execSQL("ALTER TABLE ponds ADD COLUMN electricityAvailable INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE ponds ADD COLUMN budgetBdt REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE ponds ADD COLUMN isActiveFarmTakeover INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE ponds ADD COLUMN fishAgeMonths INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE ponds ADD COLUMN currentSpeciesBn TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE ponds ADD COLUMN currentAvgWeightG REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE ponds ADD COLUMN currentDailyFeedKg REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE ponds ADD COLUMN currentFeedTypeBn TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE ponds ADD COLUMN currentWaterConditionBn TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE ponds ADD COLUMN salinityPpt REAL NOT NULL DEFAULT 0.0")
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "pukurbondhu.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
