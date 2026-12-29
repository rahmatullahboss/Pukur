package com.example

import com.example.data.local.PondProfile
import com.example.data.remote.WeatherRiskAssessment
import com.example.domain.ActiveTakeoverAnalyzer
import com.example.domain.FarmingMode
import com.example.domain.FarmingModeEngine
import com.example.domain.FarmingSystem
import com.example.domain.FeedOptimizerEngine
import com.example.domain.MarketDecisionEngine
import com.example.domain.RecommenderInput
import com.example.domain.SmartPondRecommender
import com.example.domain.WaterType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PukurDomainUnitTest {

    @Test
    fun farmingSystem_fromCodeAndDuckInvariants() {
        assertEquals(FarmingSystem.INTEGRATED_ZERO_WASTE, FarmingSystem.fromCode("UNKNOWN_CODE"))
        assertEquals(FarmingSystem.SHRIMP_PRAWN_MIXED, FarmingSystem.fromCode("shrimp_prawn_mixed"))
        assertTrue(FarmingSystem.INTEGRATED_ZERO_WASTE.hasDucks)
        assertFalse(FarmingSystem.COMMERCIAL_CARP_POLY.hasDucks)
        assertFalse(FarmingSystem.HIGH_DENSITY_PANGAS_TILAPIA.hasDucks)
        assertFalse(FarmingSystem.HIGH_VALUE_CATFISH.hasDucks)
        assertFalse(FarmingSystem.SHRIMP_PRAWN_MIXED.hasDucks)
    }

    @Test
    fun smartPondRecommender_salineTopPickIsShrimp() {
        val recs = SmartPondRecommender.recommendTopTwo(
            RecommenderInput(
                areaDecimal = 40.0,
                depthFeet = 4.0,
                waterType = WaterType.SALINE,
                sunlightHours = 7,
                electricityAvailable = true,
                hasRoadAccess = true,
                budgetBdt = 250_000.0
            )
        )
        assertEquals(2, recs.size)
        assertEquals(FarmingSystem.SHRIMP_PRAWN_MIXED, recs.first().system)
        assertTrue(recs.first().matchScore > recs[1].matchScore)
    }

    @Test
    fun smartPondRecommender_shallowNoElectricityFavorsCatfishOrIntegrated() {
        val recs = SmartPondRecommender.recommendTopTwo(
            RecommenderInput(
                areaDecimal = 10.0,
                depthFeet = 2.8,
                waterType = WaterType.FRESH,
                sunlightHours = 6,
                electricityAvailable = false,
                hasRoadAccess = false,
                budgetBdt = 30_000.0
            )
        )
        assertEquals(2, recs.size)
        val topSystem = recs.first().system
        assertTrue(
            topSystem == FarmingSystem.HIGH_VALUE_CATFISH ||
                topSystem == FarmingSystem.INTEGRATED_ZERO_WASTE
        )
        assertFalse(topSystem == FarmingSystem.HIGH_DENSITY_PANGAS_TILAPIA)
    }

    @Test
    fun activeTakeoverAnalyzer_appliesWeatherCutAndOverfeedWarning() {
        val pond = PondProfile(
            name = "পরীক্ষামূলক পুকুর",
            areaDecimal = 20.0,
            avgDepthFeet = 5.0,
            districtId = "mymensingh",
            duckEnabled = false,
            startDateMillis = 1_700_000_000_000L,
            farmingSystem = FarmingSystem.COMMERCIAL_CARP_POLY.code,
            isActiveFarmTakeover = true,
            fishAgeMonths = 4,
            currentAvgWeightG = 250.0,
            currentDailyFeedKg = 25.0
        )
        val base = ActiveTakeoverAnalyzer.analyze(pond, weatherRisk = null)
        assertEquals("WARNING", base.fcrSeverity)
        assertTrue(base.recommendedDailyFeedKg > 0.0)

        val weather = WeatherRiskAssessment(
            oxygenCrashRisk = true,
            heavyRainRisk = false,
            winterColdRisk = false,
            feedReductionPercent = 50,
            summaryBn = "অক্সিজেন ঝুঁকি",
            alertsBn = emptyList()
        )
        val cut = ActiveTakeoverAnalyzer.analyze(pond, weatherRisk = weather)
        assertEquals(base.recommendedDailyFeedKg * 0.5, cut.recommendedDailyFeedKg, 0.01)
    }

    @Test
    fun feedOptimizer_respectsCustomFcrThresholds() {
        val tightGood = FeedOptimizerEngine.evaluateFcr(
            totalCommercialFeedKg = 140.0,
            totalFishGainKg = 100.0,
            targetGoodMax = 1.3,
            targetWarnMax = 1.7
        )
        assertEquals("WARNING", tightGood.severity)

        val widerGood = FeedOptimizerEngine.evaluateFcr(
            totalCommercialFeedKg = 140.0,
            totalFishGainKg = 100.0,
            targetGoodMax = 1.5,
            targetWarnMax = 1.8
        )
        assertEquals("SAFE", widerGood.severity)

        val overLimit = FeedOptimizerEngine.evaluateFcr(
            totalCommercialFeedKg = 190.0,
            totalFishGainKg = 100.0,
            targetGoodMax = 1.3,
            targetWarnMax = 1.6
        )
        assertEquals("EMERGENCY", overLimit.severity)
    }

    @Test
    fun marketDecisionEngine_includesNewSpeciesAndAdaptsTiers() {
        val defaults = MarketDecisionEngine.defaultMarketPrices()
        val keys = defaults.map { it.speciesKey }.toSet()
        assertTrue(keys.containsAll(listOf("rui", "pangas", "tilapia", "shing", "shrimp", "egg")))

        val shrimpGrade = defaults.first { it.speciesKey == "shrimp" }
        val ruiGrade = defaults.first { it.speciesKey == "rui" }

        val shrimpResult = MarketDecisionEngine.analyzeSellVsHold(
            currentAvgWeightG = 35.0,
            estimatedFishCount = 1000,
            grade = shrimpGrade,
            depthFeet = 4.5
        )
        assertEquals(shrimpGrade.price600to1kg, shrimpResult.currentPricePerKg, 0.01)
        assertTrue(shrimpResult.projectedWeightG > 35.0)

        val ruiResult = MarketDecisionEngine.analyzeSellVsHold(
            currentAvgWeightG = 650.0,
            estimatedFishCount = 500,
            grade = ruiGrade,
            depthFeet = 5.0
        )
        assertEquals(ruiGrade.price600to1kg, ruiResult.currentPricePerKg, 0.01)
        assertTrue(ruiResult.projectedWeightG > 650.0)
    }

    @Test
    fun farmingModeEngine_blocksMode3ForShallowPond() {
        val result = FarmingModeEngine.calculate(
            areaDecimal = 20.0,
            depthFeet = 3.0,
            duckEnabled = true,
            requestedModeCode = FarmingMode.COMMERCIAL_INTENSIVE.code
        )
        assertTrue(result.mode3BlockedByDepth)
        assertTrue(result.shallowDepthApplied)
        assertEquals(FarmingMode.BEGINNER_SAFE, result.mode)
    }
}
