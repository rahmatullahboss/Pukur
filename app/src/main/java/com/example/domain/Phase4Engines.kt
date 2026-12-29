package com.example.domain

import com.example.core.BanglaUtils
import com.example.data.local.MarketPriceGradeEntity
import java.util.Calendar
import kotlin.math.roundToInt

// ==================== Module 11: Traditional vs Integrated & 10-Month Cashflow ====================

data class ComparisonModelResult(
    val titleBn: String,
    val feedCostBdt: Double,
    val feedSharePercent: Int,
    val totalCostBdt: Double,
    val expectedRevenueBdt: Double,
    val netProfitBdt: Double,
    val roiPercent: Int,
    val riskSummaryBn: String
)

data class CostComparisonResult(
    val areaDecimal: Double,
    val traditional: ComparisonModelResult,
    val integrated: ComparisonModelResult,
    val feedSavedBdt: Double,
    val feedSavedPercent: Int,
    val extraProfitBdt: Double
)

data class MonthlyCashflowRow(
    val monthNumber: Int,
    val labelBn: String,
    val outflowBdt: Double,
    val eggVegInflowBdt: Double,
    val fishInflowBdt: Double,
    val netMonthBdt: Double,
    val cumulativeBdt: Double,
    val noteBn: String
)

data class TenMonthCashflowResult(
    val rows: List<MonthlyCashflowRow>,
    val totalOutflowBdt: Double,
    val totalInflowBdt: Double,
    val totalNetProfitBdt: Double,
    val roiPercent: Int,
    val breakEvenMonth: Int?
)

object CostComparisonEngine {
    fun compare(
        areaDecimal: Double,
        budgetBdt: Double,
        fishPricePerKg: Double,
        eggPricePerPiece: Double
    ): CostComparisonResult {
        val area = areaDecimal.coerceIn(5.0, 200.0)
        val scale = area / 20.0
        val baseBudget = budgetBdt.coerceAtLeast(15_000.0)

        // Traditional Feed-Only: ~60% feed cost, single harvest at cycle end
        val tradTotal = baseBudget
        val tradFeed = tradTotal * 0.60
        val tradYieldKg = 24.0 * area // conservative beginner feed-only yield
        val tradRevenue = tradYieldKg * fishPricePerKg
        val tradProfit = tradRevenue - tradTotal
        val tradRoi = ((tradProfit / tradTotal) * 100.0).roundToInt()

        // Integrated Zero-Waste: duck manure plankton + bank grass cuts feed ~45%
        val intFeed = tradFeed * 0.55 // 45% feed cost saved
        val nonFeedCost = tradTotal * 0.40
        val intDuckSetup = 4_000.0 * scale
        val intTotal = (intFeed + nonFeedCost + intDuckSetup).coerceAtLeast(10_000.0)
        val intYieldKg = 28.0 * area
        val ducksCount = (2.5 * area).roundToInt()
        val eggIncome = ducksCount * 0.55 * 180 * eggPricePerPiece // ~6 months laying
        val vegIncome = 6_500.0 * scale
        val intRevenue = (intYieldKg * fishPricePerKg) + eggIncome + vegIncome
        val intProfit = intRevenue - intTotal
        val intRoi = ((intProfit / intTotal) * 100.0).roundToInt()

        val feedSaved = (tradFeed - intFeed).coerceAtLeast(0.0)
        val savedPct = if (tradFeed > 0) ((feedSaved / tradFeed) * 100.0).roundToInt() else 0

        return CostComparisonResult(
            areaDecimal = area,
            traditional = ComparisonModelResult(
                titleBn = "গতানুগতিক বাণিজ্যিক চাষ (শুধু ফিড)",
                feedCostBdt = tradFeed,
                feedSharePercent = 60,
                totalCostBdt = tradTotal,
                expectedRevenueBdt = tradRevenue,
                netProfitBdt = tradProfit,
                roiPercent = tradRoi,
                riskSummaryBn = "শেষ না হওয়া পর্যন্ত কোনো আয় নেই; ফিডের দাম বাড়লে ক্ষতির ঝুঁকি বেশি।"
            ),
            integrated = ComparisonModelResult(
                titleBn = "সমন্বিত জিরো-ওয়েস্ট (মাছ + হাঁস + সবজি)",
                feedCostBdt = intFeed,
                feedSharePercent = ((intFeed / intTotal) * 100.0).roundToInt(),
                totalCostBdt = intTotal,
                expectedRevenueBdt = intRevenue,
                netProfitBdt = intProfit,
                roiPercent = intRoi,
                riskSummaryBn = "ডিম ও সবজি থেকে ৪র্থ মাস থেকেই নগদ আয় এবং খাবারের খরচ প্রায় অর্ধেক!"
            ),
            feedSavedBdt = feedSaved,
            feedSavedPercent = savedPct,
            extraProfitBdt = intProfit - tradProfit
        )
    }

    fun simulateTenMonthCashflow(
        areaDecimal: Double,
        budgetBdt: Double,
        fishPricePerKg: Double,
        eggPricePerPiece: Double
    ): TenMonthCashflowResult {
        val area = areaDecimal.coerceIn(5.0, 200.0)
        val comp = compare(area, budgetBdt, fishPricePerKg, eggPricePerPiece)
        val totalCost = comp.integrated.totalCostBdt
        val scale = area / 20.0
        val ducks = (2.5 * area).roundToInt()
        val monthlyEggIncome = ducks * 0.52 * 30 * eggPricePerPiece
        val monthlyVegIncome = 1_100.0 * scale
        val totalFishKg = 28.0 * area
        val partialFishRev = (totalFishKg * 0.35) * (fishPricePerKg * 0.95)
        val finalFishRev = (totalFishKg * 0.65) * (fishPricePerKg * 1.12)
        val duckResale = ducks * 320.0

        val outflows = listOf(
            totalCost * 0.28, // M1: prep, lime, cleaning
            totalCost * 0.22, // M2: fingerlings + duck house
            totalCost * 0.14, // M3: initial feed + ducks
            totalCost * 0.06, // M4
            totalCost * 0.06, // M5
            totalCost * 0.06, // M6
            totalCost * 0.05, // M7
            totalCost * 0.05, // M8
            totalCost * 0.04, // M9
            totalCost * 0.04  // M10
        )

        val rows = mutableListOf<MonthlyCashflowRow>()
        var cumulative = 0.0
        var totalIn = 0.0
        var totalOut = 0.0
        var breakEven: Int? = null

        for (m in 1..10) {
            val out = outflows[m - 1]
            val eggVeg = when (m) {
                in 1..3 -> 0.0
                4 -> monthlyVegIncome * 0.8 + monthlyEggIncome * 0.3
                in 5..9 -> monthlyVegIncome + monthlyEggIncome
                else -> monthlyEggIncome + duckResale
            }
            val fishIn = when (m) {
                6 -> partialFishRev * 0.6
                7 -> partialFishRev * 0.4
                10 -> finalFishRev
                else -> 0.0
            }
            val net = (eggVeg + fishIn) - out
            cumulative += net
            totalOut += out
            totalIn += (eggVeg + fishIn)
            if (breakEven == null && cumulative >= 0.0 && m >= 5) {
                breakEven = m
            }
            val note = when (m) {
                1 -> "পুকুর শুকানো, চুন ও পাড় প্রস্তুতি"
                2 -> "৪-ইঞ্চি পোনা ও বাঁশের হাঁসের ঘর"
                3 -> "হাঁস আনা, টিকা ও প্রাকৃতিক খাবার"
                4 -> "সবজি ও প্রথম ডিমের আয় শুরু"
                5 -> "ডিম + সবজিতে চলতি খরচ সাশ্রয়"
                6 -> "আংশিক আহরণ (বড় মাছ বিক্রি)"
                7 -> "আংশিক আহরণ ও বড় পোনা ছাড়া"
                8 -> "নিয়মিত ডিম, সবজি ও নমুনা ওজন"
                9 -> "শীত প্রস্তুতি ও বাজার দর যাচাই"
                else -> "চূড়ান্ত আহরণ + হাঁসের বাজারমূল্য"
            }
            rows += MonthlyCashflowRow(
                monthNumber = m,
                labelBn = "মাস ${BanglaUtils.toBn(m)}",
                outflowBdt = out,
                eggVegInflowBdt = eggVeg,
                fishInflowBdt = fishIn,
                netMonthBdt = net,
                cumulativeBdt = cumulative,
                noteBn = note
            )
        }

        val netProfit = totalIn - totalOut
        val roi = if (totalOut > 0) ((netProfit / totalOut) * 100.0).roundToInt() else 0
        return TenMonthCashflowResult(
            rows = rows,
            totalOutflowBdt = totalOut,
            totalInflowBdt = totalIn,
            totalNetProfitBdt = netProfit,
            roiPercent = roi,
            breakEvenMonth = breakEven
        )
    }
}

// ==================== Module 12: 3-Tier Farming Modes & Pond Reality Adapter ====================

enum class FarmingMode(
    val code: Int,
    val titleBn: String,
    val subtitleBn: String,
    val fingerlingMinPerDec: Int,
    val fingerlingMaxPerDec: Int,
    val duckMinPerDec: Double,
    val duckMaxPerDec: Double,
    val requiresAerator: Boolean,
    val feedGuideBn: String
) {
    BEGINNER_SAFE(
        code = 1,
        titleBn = "মোড ১: নতুনদের নিরাপদ জিরো-ওয়েস্ট",
        subtitleBn = "সাইকেল-১ • এয়ারেটর ছাড়াই সবচেয়ে কম মৃত্যুঝুঁকি",
        fingerlingMinPerDec = 40,
        fingerlingMaxPerDec = 45,
        duckMinPerDec = 2.0,
        duckMaxPerDec = 3.0,
        requiresAerator = false,
        feedGuideBn = "প্রাকৃতিক প্ল্যাংকটন + ফ্রি ঘাস + সামান্য সম্পূরক খাবার।"
    ),
    HIGH_VALUE_HYBRID(
        code = 2,
        titleBn = "মোড ২: দামি মাছের হাইব্রিড চাষ",
        subtitleBn = "রুই-কাতলা-মৃগেল বেশি • তবুও অর্ধেক ফিড খরচ",
        fingerlingMinPerDec = 45,
        fingerlingMaxPerDec = 50,
        duckMinPerDec = 2.0,
        duckMaxPerDec = 2.5,
        requiresAerator = false,
        feedGuideBn = "ঘরোয়া খৈল-কুঁড়া + ভাসমান/ডুবন্ত মিশ্র ফিড ও ফ্রি ঘাস।"
    ),
    COMMERCIAL_INTENSIVE(
        code = 3,
        titleBn = "মোড ৩: বাণিজ্যিক উচ্চ-ঘনত্ব (সাইকেল-২)",
        subtitleBn = "৬০–৬৫টি বড় পোনা (>১০ সেমি) • ১ HP এয়ারেটর বাধ্যতামূলক",
        fingerlingMinPerDec = 60,
        fingerlingMaxPerDec = 65,
        duckMinPerDec = 1.3,
        duckMaxPerDec = 1.5,
        requiresAerator = true,
        feedGuideBn = "৬০% ডুবন্ত + ৪০% ভাসমান ফিড (সর্বোচ্চ ফলন: ~৫০ কেজি/শতাংশ)।"
    );

    companion object {
        fun fromCode(code: Int): FarmingMode = entries.firstOrNull { it.code == code } ?: BEGINNER_SAFE
    }
}

data class ModeSpeciesAllocation(
    val layerBn: String,
    val speciesBn: String,
    val sharePercent: Int,
    val countMin: Int,
    val countMax: Int,
    val roleBn: String
)

data class ModeStockingResult(
    val mode: FarmingMode,
    val effectiveAreaDecimal: Double,
    val shallowDepthApplied: Boolean,
    val densityFactor: Double,
    val mode3BlockedByDepth: Boolean,
    val totalMin: Int,
    val totalMax: Int,
    val ducksMin: Int,
    val ducksMax: Int,
    val species: List<ModeSpeciesAllocation>,
    val prepInputs: List<PrepInputPlan>,
    val commercialYieldKg: Double?,
    val commercialCostBdt: Double?,
    val commercialRevenueBdt: Double?,
    val commercialNetProfitBdt: Double?,
    val commercialRoiPercent: Int?
)

object FarmingModeEngine {
    fun calculate(
        areaDecimal: Double,
        depthFeet: Double,
        duckEnabled: Boolean,
        requestedModeCode: Int,
        marketPricePerKg: Double = 240.0
    ): ModeStockingResult {
        val area = areaDecimal.coerceAtLeast(1.0)
        val isShallow = depthFeet < 3.5
        val requested = FarmingMode.fromCode(requestedModeCode)
        val mode3Blocked = isShallow && requested == FarmingMode.COMMERCIAL_INTENSIVE
        val activeMode = if (mode3Blocked) FarmingMode.BEGINNER_SAFE else requested
        val densityFactor = if (isShallow) 0.80 else 1.0 // 20% reduction for shallow ponds

        val minPerDec = activeMode.fingerlingMinPerDec * densityFactor
        val maxPerDec = activeMode.fingerlingMaxPerDec * densityFactor
        val totalMin = (minPerDec * area).roundToInt()
        val totalMax = (maxPerDec * area).roundToInt()

        val specs = when (activeMode) {
            FarmingMode.BEGINNER_SAFE -> listOf(
                Triple("উপরের স্তর", "সিলভার কার্প", 32 to "সবুজ শেওলা খায় (খরচ শূন্যের কাছাকাছি)"),
                Triple("মাঝের উপরের স্তর", "বিগহেড / কাতলা", 13 to "পানির ক্ষুদ্র পোকা খায়"),
                Triple("মাঝের স্তর", "রুই", 22 to "জনপ্রিয় ও বাজারমূল্য ভালো"),
                Triple("কিনারা/উপরিতল", "গ্রাস কার্প", 10 to "পাড়ের ঘাস ও কলাপাতা খায়"),
                Triple("নিচের স্তর", "কমন কার্প / মৃগেল", 23 to "তলার কাদা ও আবর্জনা খায়")
            )
            FarmingMode.HIGH_VALUE_HYBRID -> listOf(
                Triple("মাঝের স্তর (দামি)", "রুই", 30 to "উচ্চ বাজারদর ও দ্রুত বৃদ্ধি"),
                Triple("মাঝের উপরের স্তর (দামি)", "কাতলা", 20 to "ওজন দ্রুত ১ কেজি+ হয়"),
                Triple("নিচের স্তর", "মৃগেল", 15 to "তলার উচ্ছিষ্ট খাবার পরিষ্কার করে"),
                Triple("নিচের স্তর", "কমন কার্প", 15 to "কাদার খাবার ও পোকামাকড় খায়"),
                Triple("উপরের স্তর (ফ্রি ফিল্টার)", "সিলভার কার্প", 12 to "অতিরিক্ত শেওলা কমিয়ে পানি পরিষ্কার রাখে"),
                Triple("কিনারা (ফ্রি ঘাস)", "গ্রাস কার্প", 8 to "ঘাস খেয়ে অন্য মাছের প্রাকৃতিক সার তৈরি করে")
            )
            FarmingMode.COMMERCIAL_INTENSIVE -> listOf(
                Triple("মাঝের স্তর (বাণিজ্যিক)", "রুই (>১০ সেমি)", 32 to "৫০–১০০ গ্রাম বড় পোনা"),
                Triple("মাঝের উপরের স্তর", "কাতলা (>১০ সেমি)", 22 to "উচ্চ দামের প্রধান মাছ"),
                Triple("নিচের স্তর", "মৃগেল", 15 to "তলার বর্জ্য নিয়ন্ত্রণ"),
                Triple("নিচের স্তর", "কমন কার্প", 13 to "অপচয়কৃত ফিড খায়"),
                Triple("উপরের স্তর", "সিলভার কার্প", 10 to "শেওলা ও পানির স্বচ্ছতা নিয়ন্ত্রণ"),
                Triple("কিনারা", "গ্রাস কার্প", 8 to "ফ্রি ঘাস ও সবুজ পাতা খায়")
            )
        }

        val speciesList = specs.map { (layer, name, pair) ->
            val pct = pair.first
            ModeSpeciesAllocation(
                layerBn = layer,
                speciesBn = name,
                sharePercent = pct,
                countMin = (totalMin * pct / 100.0).roundToInt(),
                countMax = (totalMax * pct / 100.0).roundToInt(),
                roleBn = pair.second
            )
        }

        val scale = PondCalculator.depthScaleFactor(depthFeet)
        val prep = listOf(
            PrepInputPlan(
                "কৃষি চুন (প্রস্তুতি)",
                BanglaUtils.formatWeightGrams(1000.0 * area * scale),
                "৪.৫ ফুট গভীরতার অনুপাতে"
            ),
            PrepInputPlan(
                "পচা গোবর",
                "${BanglaUtils.formatWeightGrams(5000.0 * area * scale)} – ${BanglaUtils.formatWeightGrams(7000.0 * area * scale)}",
                "চুন দেওয়ার ৫–৭ দিন পর"
            ),
            PrepInputPlan(
                "ইউরিয়া সার",
                BanglaUtils.formatWeightGrams(100.0 * area * scale),
                "রোদেলা সকালে গুলে ছিটান"
            ),
            PrepInputPlan(
                "টিএসপি (TSP)",
                "${BanglaUtils.formatWeightGrams(50.0 * area * scale)} – ${BanglaUtils.formatWeightGrams(75.0 * area * scale)}",
                "আগের রাতে ভিজিয়ে রাখুন"
            )
        )

        val ducksMin = if (duckEnabled) (activeMode.duckMinPerDec * area).roundToInt().coerceAtLeast(1) else 0
        val ducksMax = if (duckEnabled) (activeMode.duckMaxPerDec * area).roundToInt().coerceAtLeast(2) else 0

        // Cycle 2 projection (~50 kg/dec, ~140%+ ROI with aeration)
        val isComm = activeMode == FarmingMode.COMMERCIAL_INTENSIVE
        val commYield = if (isComm) 50.0 * area else null
        val commRev = commYield?.let { it * marketPricePerKg * 1.12 } // larger grade bonus
        val commCost = commRev?.let { it / 2.42 } // targets ~142% ROI
        val commProfit = if (commRev != null && commCost != null) commRev - commCost else null
        val commRoi = if (commProfit != null && commCost != null && commCost > 0) ((commProfit / commCost) * 100.0).roundToInt() else null

        return ModeStockingResult(
            mode = activeMode,
            effectiveAreaDecimal = area,
            shallowDepthApplied = isShallow,
            densityFactor = densityFactor,
            mode3BlockedByDepth = mode3Blocked,
            totalMin = totalMin,
            totalMax = totalMax,
            ducksMin = ducksMin,
            ducksMax = ducksMax,
            species = speciesList,
            prepInputs = prep,
            commercialYieldKg = commYield,
            commercialCostBdt = commCost,
            commercialRevenueBdt = commRev,
            commercialNetProfitBdt = commProfit,
            commercialRoiPercent = commRoi
        )
    }

    fun splitPortableBatches(totalKg: Double, maxBatchKg: Double = 20.0): String {
        if (totalKg <= maxBatchKg) {
            return "১ লটে (${BanglaUtils.formatDecimal(totalKg, 1)} কেজি) বহনযোগ্য"
        }
        val batches = kotlin.math.ceil(totalKg / maxBatchKg).toInt()
        val each = totalKg / batches
        return "${BanglaUtils.toBn(batches)}টি ছোট লট (প্রতি লট ~${BanglaUtils.formatDecimal(each, 1)} কেজি — মাথা/সাইকেলে বহনযোগ্য)"
    }
}

// ==================== Module 13: Smart Feed, Homemade Mix & FCR ====================

data class HomemadeFeedRecipe(
    val totalKg: Double,
    val mustardOilcakeKg: Double, // 30%
    val riceBranKg: Double,       // 45%
    val wheatBranMaizeKg: Double, // 23%
    val saltVitaminKg: Double,    // 2%
    val homemadeCostBdt: Double,
    val commercialCostBdt: Double,
    val savedBdt: Double
)

data class DailyRationPlan(
    val morningGrassKg: Double,
    val afternoonGrassKg: Double,
    val morningSuppKg: Double,
    val afternoonSuppKg: Double,
    val weatherCutPercent: Int
)

data class FcrStatus(
    val fcrValue: Double?,
    val labelBn: String,
    val adviceBn: String,
    val severity: String // "SAFE", "WARNING", "EMERGENCY"
)

object FeedOptimizerEngine {
    fun buildHomemadeRecipe(totalKg: Double): HomemadeFeedRecipe {
        val kg = totalKg.coerceAtLeast(1.0)
        val oilcake = kg * 0.30
        val riceBran = kg * 0.45
        val wheatMaize = kg * 0.23
        val saltVit = kg * 0.02
        // Typical rural BD prices (BDT/kg)
        val homeCost = (oilcake * 48.0) + (riceBran * 18.0) + (wheatMaize * 34.0) + (saltVit * 120.0)
        val commCost = kg * 62.0 // average commercial floating/sinking carp feed
        return HomemadeFeedRecipe(
            totalKg = kg,
            mustardOilcakeKg = oilcake,
            riceBranKg = riceBran,
            wheatBranMaizeKg = wheatMaize,
            saltVitaminKg = saltVit,
            homemadeCostBdt = homeCost,
            commercialCostBdt = commCost,
            savedBdt = (commCost - homeCost).coerceAtLeast(0.0)
        )
    }

    fun splitDailyRation(
        totalBiomassKg: Double,
        grassCarpBiomassKg: Double,
        weatherFeedCutPercent: Int
    ): DailyRationPlan {
        val mult = (100 - weatherFeedCutPercent).coerceIn(0, 100) / 100.0
        val dailyGrass = grassCarpBiomassKg * 0.25 * mult
        val dailySupp = totalBiomassKg * 0.025 * mult
        return DailyRationPlan(
            morningGrassKg = dailyGrass * 0.50,
            afternoonGrassKg = dailyGrass * 0.50,
            morningSuppKg = dailySupp * 0.55,
            afternoonSuppKg = dailySupp * 0.45,
            weatherCutPercent = weatherFeedCutPercent
        )
    }

    fun evaluateFcr(
        totalCommercialFeedKg: Double,
        totalFishGainKg: Double,
        targetGoodMax: Double = 1.3,
        targetWarnMax: Double = 1.7
    ): FcrStatus {
        if (totalCommercialFeedKg <= 0.0 || totalFishGainKg <= 0.0) {
            return FcrStatus(
                fcrValue = null,
                labelBn = "পর্যাপ্ত তথ্য নেই",
                adviceBn = "FCR দেখতে অন্তত ১টি খাবারের লগ ও ২টি নমুনা ওজন যোগ করুন।",
                severity = "INFO"
            )
        }
        val fcr = totalCommercialFeedKg / totalFishGainKg
        return when {
            fcr <= targetGoodMax -> FcrStatus(
                fcrValue = fcr,
                labelBn = "চমৎকার! (FCR ${BanglaUtils.formatDecimal(fcr, 2)})",
                adviceBn = "খাবারের ব্যবহার খুবই দক্ষ — উৎপাদন খরচ আদর্শ সীমায় রয়েছে।",
                severity = "SAFE"
            )
            fcr <= targetWarnMax -> FcrStatus(
                fcrValue = fcr,
                labelBn = "স্বাভাবিক (FCR ${BanglaUtils.formatDecimal(fcr, 2)})",
                adviceBn = "মাছের বৃদ্ধি স্বাভাবিক। ৩০-মিনিট খাবার ট্রে পরীক্ষা করে অপচয় আরও কমাতে পারেন।",
                severity = "WARNING"
            )
            else -> FcrStatus(
                fcrValue = fcr,
                labelBn = "সতর্কতা! অপচয় হচ্ছে (FCR ${BanglaUtils.formatDecimal(fcr, 2)})",
                adviceBn = "খাবারের পরিমাণ ১৫–২০% কমান এবং ৩০ মিনিটের খাবার ট্রে পরীক্ষা করে তলার পচন ঠেকান।",
                severity = "EMERGENCY"
            )
        }
    }
}

// ==================== Module 16: Sell Now vs. Hold 2 Months Analyzer ====================

data class SellVsHoldResult(
    val currentAvgWeightG: Double,
    val projectedWeightG: Double,
    val currentPricePerKg: Double,
    val projectedPricePerKg: Double,
    val sellNowRevenueBdt: Double,
    val holdExtraCostBdt: Double,
    val holdNetValueBdt: Double,
    val extraProfitBdt: Double,
    val recommendHold: Boolean,
    val adviceBn: String
)

object MarketDecisionEngine {
    fun defaultMarketPrices(now: Long = System.currentTimeMillis()): List<MarketPriceGradeEntity> = listOf(
        MarketPriceGradeEntity("rui", "রুই", 210.0, 260.0, 320.0, now),
        MarketPriceGradeEntity("catla", "কাতলা", 220.0, 275.0, 340.0, now),
        MarketPriceGradeEntity("silver", "সিলভার কার্প", 145.0, 175.0, 210.0, now),
        MarketPriceGradeEntity("grass", "গ্রাস কার্প", 190.0, 235.0, 290.0, now),
        MarketPriceGradeEntity("common", "কমন কার্প / মৃগেল", 180.0, 225.0, 270.0, now),
        MarketPriceGradeEntity("pangas", "পাঙ্গাস", 130.0, 155.0, 180.0, now),
        MarketPriceGradeEntity("tilapia", "মনোসেক্স তেলাপিয়া", 140.0, 175.0, 210.0, now),
        MarketPriceGradeEntity("shing", "শিং / পাবদা / কৈ", 350.0, 440.0, 520.0, now),
        MarketPriceGradeEntity("shrimp", "গলদা / বাগদা চিংড়ি", 650.0, 820.0, 1050.0, now),
        MarketPriceGradeEntity("egg", "হাঁসের ডিম (প্রতি পিস)", 12.0, 13.0, 14.0, now)
    )

    fun analyzeSellVsHold(
        currentAvgWeightG: Double,
        estimatedFishCount: Int,
        grade: MarketPriceGradeEntity,
        depthFeet: Double
    ): SellVsHoldResult {
        val isShrimp = grade.speciesKey == "shrimp"
        val isCatfish = grade.speciesKey == "shing"
        val minWt = when {
            isShrimp -> 15.0
            isCatfish -> 30.0
            else -> 100.0
        }
        val currentWt = currentAvgWeightG.coerceAtLeast(minWt)
        val currentBiomassKg = (currentWt * estimatedFishCount) / 1000.0

        val (tierLowG, tierHighG) = when {
            isShrimp -> 30.0 to 55.0
            isCatfish -> 70.0 to 120.0
            else -> 600.0 to 1000.0
        }

        val currentPrice = when {
            currentWt < tierLowG -> grade.priceUnder600g
            currentWt < tierHighG -> grade.price600to1kg
            else -> grade.priceOver1kg
        }
        val sellNowRev = currentBiomassKg * currentPrice

        // Project 2 more months growth (season & depth adjusted)
        val month = Calendar.getInstance().get(Calendar.MONTH)
        val isWinterComing = month == Calendar.NOVEMBER || month == Calendar.DECEMBER || month == Calendar.JANUARY
        val isShallow = depthFeet < 3.5
        val gainPerFishG = when {
            isShrimp -> when {
                isWinterComing -> 8.0
                isShallow -> 14.0
                else -> 22.0
            }
            isCatfish -> when {
                isWinterComing -> 18.0
                isShallow -> 28.0
                else -> 45.0
            }
            else -> when {
                isWinterComing -> 110.0
                isShallow -> 170.0
                else -> 280.0
            }
        }
        val projectedWt = currentWt + gainPerFishG
        val survival2Months = if (isShallow || isWinterComing) 0.94 else 0.97
        val projectedBiomassKg = (projectedWt * estimatedFishCount * survival2Months) / 1000.0
        val projectedPrice = when {
            projectedWt < tierLowG -> grade.priceUnder600g
            projectedWt < tierHighG -> grade.price600to1kg
            else -> grade.priceOver1kg
        }
        val extraGainKg = (projectedBiomassKg - currentBiomassKg).coerceAtLeast(0.0)
        val feedCostPerKg = when {
            isShrimp -> 95.0
            isCatfish -> 80.0
            else -> 40.0
        }
        val extraFeedCost = extraGainKg * 1.45 * feedCostPerKg
        val extraLimeSaltCost = if (isShrimp) 850.0 else 450.0
        val holdExtraCost = extraFeedCost + extraLimeSaltCost
        val holdNetVal = (projectedBiomassKg * projectedPrice) - holdExtraCost
        val diff = holdNetVal - sellNowRev
        val recHold = diff > 2_000.0 && !isWinterComing && !isShallow

        val advice = when {
            isWinterComing -> "শীতকাল কাছে আসছে — বৃদ্ধি ধীর হবে ও রোগের ঝুঁকি বাড়বে। এখন বিক্রি করে দেওয়াই নিরাপদ!"
            isShallow -> "পুকুর অগভীর (<৩.৫ ফুট) — তাপ ও অক্সিজেন ঝুঁকির আগে বড় মাছ বিক্রি করে ফেলুন।"
            recHold -> "আরও ২ মাস রাখলে গড় ওজন ${BanglaUtils.formatWeightGrams(projectedWt)} হয়ে উচ্চ দামের স্তরে যাবে — আনুমানিক অতিরিক্ত লাভ ${BanglaUtils.formatCurrency(diff)}!"
            else -> "আরও ২ মাস রাখার বাড়তি খরচ ও ঝুঁকির তুলনায় লাভ কম। এখনই আংশিক বা পূর্ণ বিক্রি করা ভালো।"
        }

        return SellVsHoldResult(
            currentAvgWeightG = currentWt,
            projectedWeightG = projectedWt,
            currentPricePerKg = currentPrice,
            projectedPricePerKg = projectedPrice,
            sellNowRevenueBdt = sellNowRev,
            holdExtraCostBdt = holdExtraCost,
            holdNetValueBdt = holdNetVal,
            extraProfitBdt = diff,
            recommendHold = recHold,
            adviceBn = advice
        )
    }
}
