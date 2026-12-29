package com.example.domain

import kotlin.math.roundToInt

data class StockingSpeciesPlan(
    val layerBn: String,
    val speciesBn: String,
    val roleBn: String,
    val minPerDecimal: Int,
    val maxPerDecimal: Int,
    val totalMin: Int,
    val totalMax: Int
)

data class PrepInputPlan(
    val labelBn: String,
    val amountTextBn: String,
    val noteBn: String
)

data class StockingCalculationResult(
    val areaDecimal: Double,
    val depthFeet: Double,
    val layers: List<StockingSpeciesPlan>,
    val totalFingerlingsMin: Int,
    val totalFingerlingsMax: Int,
    val ducksMin: Int,
    val ducksMax: Int,
    val prepInputs: List<PrepInputPlan>,
    val depthScaleFactor: Double
)

enum class ChemicalItem(
    val id: String,
    val nameBn: String,
    val baseGramsPerDecMin: Double,
    val baseGramsPerDecMax: Double,
    val usageNoteBn: String,
    val warningBn: String? = null,
    val group: String // "LIME", "FERTILIZER", "OXYGEN", "GAS", "POTASH", "SALT", "ROTENONE"
) {
    LIME_PREP(
        id = "lime_prep",
        nameBn = "কৃষি চুন (পুকুর প্রস্তুতি)",
        baseGramsPerDecMin = 1000.0,
        baseGramsPerDecMax = 1000.0,
        usageNoteBn = "পোনা ছাড়ার ১৫ দিন আগে। পানিতে গুলে ঠান্ডা করে সমানভাবে ছিটান।",
        group = "LIME"
    ),
    LIME_MONTHLY(
        id = "lime_monthly",
        nameBn = "কৃষি চুন (মাসিক পরিচর্যা)",
        baseGramsPerDecMin = 200.0,
        baseGramsPerDecMax = 250.0,
        usageNoteBn = "প্রতি ৩০ দিনে একবার পানির pH ও জীবাণু নিয়ন্ত্রণে।",
        group = "LIME"
    ),
    LIME_WINTER(
        id = "lime_winter",
        nameBn = "কৃষি চুন (শীতকালীন প্রতিরোধ)",
        baseGramsPerDecMin = 1000.0,
        baseGramsPerDecMax = 1000.0,
        usageNoteBn = "নভেম্বর মাসে ক্ষত রোগ প্রতিরোধে ১ কেজি/শতাংশ লবণের সাথে (২-৩ দিন ব্যবধানে)।",
        group = "LIME"
    ),
    SALT(
        id = "salt",
        nameBn = "আয়োডিনবিহীন লবণ (মাসিক/শীত)",
        baseGramsPerDecMin = 200.0,
        baseGramsPerDecMax = 200.0,
        usageNoteBn = "মাসিক ২০০ গ্রাম/শতাংশ; শীতকালীন প্রতিরোধে ১ কেজি/শতাংশ পর্যন্ত দেওয়া যায়।",
        group = "SALT"
    ),
    SALT_WINTER(
        id = "salt_winter",
        nameBn = "লবণ (শীতকালীন ক্ষত প্রতিরোধ)",
        baseGramsPerDecMin = 1000.0,
        baseGramsPerDecMax = 1000.0,
        usageNoteBn = "নভেম্বরে শীত শুরুর আগে মাছের গায়ে ক্ষত ও ছত্রাক প্রতিরোধে।",
        group = "SALT"
    ),
    ZEOLITE(
        id = "zeolite",
        nameBn = "জিওলাইট (গ্যাস ও অ্যামোনিয়া)",
        baseGramsPerDecMin = 200.0,
        baseGramsPerDecMax = 300.0,
        usageNoteBn = "পানিতে পচা গন্ধ বা অ্যামোনিয়া গ্যাস হলে সমগ্র পুকুরে ছিটিয়ে দিন।",
        group = "GAS"
    ),
    OXYGEN_TAB(
        id = "oxygen_tab",
        nameBn = "অক্সিজেন ট্যাবলেট",
        baseGramsPerDecMin = 5.0,
        baseGramsPerDecMax = 10.0,
        usageNoteBn = "মাছ খাবি খেলে জরুরি অবস্থায় ছড়িয়ে দিন এবং পানি নাড়ুন।",
        group = "OXYGEN"
    ),
    POTASSIUM(
        id = "potassium",
        nameBn = "পটাশিয়াম পারম্যাঙ্গানেট",
        baseGramsPerDecMin = 10.0,
        baseGramsPerDecMax = 15.0,
        usageNoteBn = "পানিতে হালকা গোলাপি আভা আসা মাত্র বন্ধ করুন; গোসলের জন্য আলাদা পাত্রে ১০ গ্রাম/১০০ লিটার।",
        warningBn = "কঠোর সতর্কতা: মাত্রার সামান্য বেশি হলে মাছের ফুলকা পুড়ে মারা যাবে এবং পানির অক্সিজেন কমে যাবে!",
        group = "POTASH"
    ),
    COW_DUNG(
        id = "cow_dung",
        nameBn = "পচা গোবর (প্রাকৃতিক খাবার)",
        baseGramsPerDecMin = 5000.0,
        baseGramsPerDecMax = 7000.0,
        usageNoteBn = "চুন প্রয়োগের কমপক্ষে ৫–৭ দিন পর প্রাকৃতিক প্লাঙ্কটন তৈরির জন্য।",
        group = "FERTILIZER"
    ),
    UREA(
        id = "urea",
        nameBn = "ইউরিয়া সার",
        baseGramsPerDecMin = 100.0,
        baseGramsPerDecMax = 100.0,
        usageNoteBn = "পানির সবুজ রঙ কম হলে রোদেলা সকালে গুলে ছিটান।",
        warningBn = "মেঘলা দিনে বা চুন দেওয়ার ৫–৭ দিনের মধ্যে কখনো ইউরিয়া দেবেন না!",
        group = "FERTILIZER"
    ),
    TSP(
        id = "tsp",
        nameBn = "টিএসপি (TSP) সার",
        baseGramsPerDecMin = 50.0,
        baseGramsPerDecMax = 75.0,
        usageNoteBn = "আগের রাতে ভিজিয়ে রেখে পরদিন রোদেলা সকালে ছিটিয়ে দিন।",
        group = "FERTILIZER"
    ),
    ROTENONE(
        id = "rotenone",
        nameBn = "রোটেনন (রাক্ষুসে মাছ দমন)",
        baseGramsPerDecMin = 20.0,
        baseGramsPerDecMax = 30.0,
        usageNoteBn = "পুকুর না শুকালে শোল/টাকি দমনে। ৭–১০ দিন পর পোনা ছাড়বেন এবং বালতি পরীক্ষা বাধ্যতামূলক।",
        warningBn = "প্রয়োগের পর ৭–১০ দিন এই পানি ব্যবহার বা মাছ ছাড়া সম্পূর্ণ নিষেধ।",
        group = "ROTENONE"
    )
}

object PondCalculator {
    const val BASELINE_DEPTH_FEET = 4.5

    fun depthScaleFactor(depthFeet: Double): Double {
        val safeDepth = depthFeet.coerceIn(1.5, 12.0)
        return safeDepth / BASELINE_DEPTH_FEET
    }

    fun calculateStocking(
        areaDecimal: Double,
        depthFeet: Double,
        duckEnabled: Boolean
    ): StockingCalculationResult {
        val area = areaDecimal.coerceAtLeast(1.0)
        val scale = depthScaleFactor(depthFeet)

        val layers = listOf(
            StockingSpeciesPlan(
                layerBn = "উপরের স্তর",
                speciesBn = "সিলভার কার্প",
                roleBn = "সবুজ শেওলা খায় (খরচ কমায়)",
                minPerDecimal = 12,
                maxPerDecimal = 15,
                totalMin = (12 * area).roundToInt(),
                totalMax = (15 * area).roundToInt()
            ),
            StockingSpeciesPlan(
                layerBn = "মাঝের উপরের স্তর",
                speciesBn = "বিগহেড / কাতলা",
                roleBn = "পানির ক্ষুদ্র পোকা খায়",
                minPerDecimal = 5,
                maxPerDecimal = 6,
                totalMin = (5 * area).roundToInt(),
                totalMax = (6 * area).roundToInt()
            ),
            StockingSpeciesPlan(
                layerBn = "মাঝের স্তর (লাভজনক)",
                speciesBn = "রুই",
                roleBn = "বাজারমূল্য ভালো ও রোগ প্রতিরোধী",
                minPerDecimal = 8,
                maxPerDecimal = 10,
                totalMin = (8 * area).roundToInt(),
                totalMax = (10 * area).roundToInt()
            ),
            StockingSpeciesPlan(
                layerBn = "কিনারা ও উপরিতল",
                speciesBn = "গ্রাস কার্প",
                roleBn = "পাড়ের ঘাস ও কলাপাতা খায়",
                minPerDecimal = 3,
                maxPerDecimal = 5,
                totalMin = (3 * area).roundToInt(),
                totalMax = (5 * area).roundToInt()
            ),
            StockingSpeciesPlan(
                layerBn = "নিচের স্তর",
                speciesBn = "কমন কার্প / মৃগেল",
                roleBn = "তলার কাদা ও আবর্জনা পরিষ্কার করে",
                minPerDecimal = 8,
                maxPerDecimal = 10,
                totalMin = (8 * area).roundToInt(),
                totalMax = (10 * area).roundToInt()
            )
        )

        val totalMin = (40 * area).roundToInt()
        val totalMax = (45 * area).roundToInt()

        val prepInputs = listOf(
            PrepInputPlan(
                labelBn = "কৃষি চুন (প্রস্তুতি)",
                amountTextBn = formatGramsRange(1000.0 * area * scale, 1000.0 * area * scale),
                noteBn = "১ কেজি/শতাংশ (৪.৫ ফুট গভীরতার অনুপাতে)"
            ),
            PrepInputPlan(
                labelBn = "পচা গোবর",
                amountTextBn = formatGramsRange(5000.0 * area * scale, 7000.0 * area * scale),
                noteBn = "চুন দেওয়ার ৫–৭ দিন পর"
            ),
            PrepInputPlan(
                labelBn = "ইউরিয়া সার",
                amountTextBn = formatGramsRange(100.0 * area * scale, 100.0 * area * scale),
                noteBn = "রোদেলা সকালে গুলে ছিটান"
            ),
            PrepInputPlan(
                labelBn = "টিএসপি (TSP)",
                amountTextBn = formatGramsRange(50.0 * area * scale, 75.0 * area * scale),
                noteBn = "রাতে ভিজিয়ে পরদিন সকালে"
            )
        )

        return StockingCalculationResult(
            areaDecimal = area,
            depthFeet = depthFeet,
            layers = layers,
            totalFingerlingsMin = totalMin,
            totalFingerlingsMax = totalMax,
            ducksMin = if (duckEnabled) (2 * area).roundToInt().coerceAtLeast(1) else 0,
            ducksMax = if (duckEnabled) (3 * area).roundToInt().coerceAtLeast(2) else 0,
            prepInputs = prepInputs,
            depthScaleFactor = scale
        )
    }

    fun calculateChemicalDosage(
        item: ChemicalItem,
        areaDecimal: Double,
        depthFeet: Double
    ): Pair<Double, Double> {
        val area = areaDecimal.coerceAtLeast(1.0)
        val scale = depthScaleFactor(depthFeet)
        return (item.baseGramsPerDecMin * area * scale) to (item.baseGramsPerDecMax * area * scale)
    }

    fun detectChemicalConflicts(selected: Set<ChemicalItem>): List<String> {
        val warnings = mutableListOf<String>()
        val hasLime = selected.any { it.group == "LIME" }
        val hasFertilizer = selected.any { it.group == "FERTILIZER" }
        val hasPotash = selected.any { it.group == "POTASH" }
        val hasRotenone = selected.any { it.group == "ROTENONE" }
        val hasGasOrOxygen = selected.any { it.group == "GAS" || it.group == "OXYGEN" }

        if (hasLime && hasFertilizer) {
            warnings += "সতর্কতা: চুন এবং ইউরিয়া/টিএসপি বা গোবর কখনোই একসাথে দেবেন না — কমপক্ষে ৫–৭ দিন বিরতি দিন, নাহলে অ্যামোনিয়া বিষক্রিয়ায় মাছ মারা যাবে!"
        }
        if (hasPotash && hasFertilizer) {
            warnings += "সতর্কতা: পটাশিয়াম পারম্যাঙ্গানেট ও সার একসাথে দিলে অক্সিজেন মারাত্মকভাবে কমে যায়!"
        }
        if (hasPotash && hasLime) {
            warnings += "সতর্কতা: চুন ও পটাশিয়াম পারম্যাঙ্গানেট একসাথে নয় — অন্তত ৩ দিন ব্যবধান রাখুন।"
        }
        if (hasRotenone && (hasLime || hasFertilizer || hasGasOrOxygen)) {
            warnings += "সতর্কতা: রোটেনন প্রয়োগের সময় অন্য কোনো সার বা ওষুধ দেবেন না। কমপক্ষে ৭–১০ দিন অপেক্ষা করুন।"
        }
        return warnings
    }

    private fun formatGramsRange(minG: Double, maxG: Double): String {
        return if ((maxG - minG) < 5.0) {
            com.example.core.BanglaUtils.formatWeightGrams(minG)
        } else {
            "${com.example.core.BanglaUtils.formatWeightGrams(minG)} – ${com.example.core.BanglaUtils.formatWeightGrams(maxG)}"
        }
    }
}
