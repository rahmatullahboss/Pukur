package com.example.domain

import com.example.core.BanglaUtils
import com.example.data.local.PondProfile
import com.example.data.remote.WeatherRiskAssessment
import kotlin.math.roundToInt

enum class WaterType(val code: String, val labelBn: String) {
    FRESH("FRESH", "মিঠা পানি"),
    LOW_SALINE("LOW_SALINE", "স্বল্প লোনা"),
    SALINE("SALINE", "লোনা পানি");

    companion object {
        fun fromCode(code: String): WaterType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: FRESH
    }
}

enum class FarmingSystem(
    val code: String,
    val titleBn: String,
    val shortTitleBn: String,
    val subtitleBn: String,
    val defaultSpeciesBn: String,
    val stockingDensityMinPerDec: Int,
    val stockingDensityMaxPerDec: Int,
    val proteinPercentBn: String,
    val targetFcrMin: Double,
    val targetFcrMax: Double,
    val harvestMonthsMin: Int,
    val harvestMonthsMax: Int,
    val estimatedRoiBn: String,
    val riskLevelBn: String,
    val requiresElectricity: Boolean,
    val hasDucks: Boolean,
    val needsPerimeterNetting: Boolean,
    val needsSalinityMolting: Boolean,
    val needsHighDensityAmmonia: Boolean,
    val keyRuleBannerTitleBn: String,
    val keyRuleBannerBodyBn: String,
    val speciesRatios: List<Triple<String, String, Pair<Int, String>>>,
    val systemChecklistBn: List<Pair<String, String>>
) {
    INTEGRATED_ZERO_WASTE(
        code = "INTEGRATED_ZERO_WASTE",
        titleBn = "সমন্বিত জিরো-ওয়েস্ট চাষ",
        shortTitleBn = "সমন্বিত জিরো-ওয়েস্ট",
        subtitleBn = "কার্প + হাঁস/মুরগি + পাড়ের সবজি ও ঘাস",
        defaultSpeciesBn = "রুই, কাতলা, সিলভার, গ্রাস ও কমন কার্প",
        stockingDensityMinPerDec = 40,
        stockingDensityMaxPerDec = 45,
        proteinPercentBn = "১৮–২২% (অধিকাংশ খাবার প্রাকৃতিক)",
        targetFcrMin = 0.8,
        targetFcrMax = 1.3,
        harvestMonthsMin = 8,
        harvestMonthsMax = 10,
        estimatedRoiBn = "৬৫–৯৫%",
        riskLevelBn = "কম ঝুঁকি",
        requiresElectricity = false,
        hasDucks = true,
        needsPerimeterNetting = false,
        needsSalinityMolting = false,
        needsHighDensityAmmonia = false,
        keyRuleBannerTitleBn = "হাঁসসহ ৪-ইঞ্চি পোনা নিয়ম",
        keyRuleBannerBodyBn = "হাঁস রাখলে প্রতিটি পোনা কমপক্ষে ৪ ইঞ্চি বড় হতে হবে এবং শতাংশে সর্বোচ্চ ২–৩টি হাঁস রাখুন।",
        speciesRatios = listOf(
            Triple("উপরের স্তর", "সিলভার কার্প", 32 to "সবুজ শেওলা খায় (খরচ প্রায় শূন্য)"),
            Triple("মাঝ-উপরের স্তর", "কাতলা / বিগহেড", 13 to "ক্ষুদ্র প্ল্যাংকটন খায়"),
            Triple("মাঝের স্তর", "রুই", 22 to "জনপ্রিয় ও ভালো বাজারদর"),
            Triple("কিনারা", "গ্রাস কার্প", 10 to "পাড়ের ঘাস ও কলাপাতা খায়"),
            Triple("নিচের স্তর", "কমন কার্প / মৃগেল", 23 to "তলার কাদা ও অবশিষ্ট খাবার খায়")
        ),
        systemChecklistBn = listOf(
            "পানির ওপর বাঁশের হাঁসের মাচা" to "প্রতি শতাংশে সর্বোচ্চ ২–৩টি হাঁস রাখুন এবং প্রতিদিন ঘর পরিষ্কার করুন।",
            "৪-ইঞ্চি বড় পোনা নিশ্চিতকরণ" to "হাঁস যেন ছোট পোনা গিলে না খায় সেজন্য এক সাইজের বড় পোনা ছাড়ুন।",
            "পাড়ে ঘাস ও সবজির মাচা" to "গ্রাস কার্পের জন্য নেপিয়ার ঘাস/কলাপাতা এবং বাড়তি আয়ের জন্য শিম-লাউ লাগান।"
        )
    ),
    COMMERCIAL_CARP_POLY(
        code = "COMMERCIAL_CARP_POLY",
        titleBn = "বাণিজ্যিক কার্প মিশ্র চাষ",
        shortTitleBn = "কার্প মিশ্র চাষ",
        subtitleBn = "রুই, কাতলা, মৃগেল, কালিবাউস, সিলভার ও গ্রাস কার্প",
        defaultSpeciesBn = "রুই, কাতলা, মৃগেল, কালিবাউস, সিলভার কার্প",
        stockingDensityMinPerDec = 45,
        stockingDensityMaxPerDec = 55,
        proteinPercentBn = "২২–২৬% প্রোটিন (খৈল-কুঁড়া/মিশ্র ফিড)",
        targetFcrMin = 1.3,
        targetFcrMax = 1.6,
        harvestMonthsMin = 8,
        harvestMonthsMax = 12,
        estimatedRoiBn = "৭৫–১২০%",
        riskLevelBn = "মাঝারি-কম ঝুঁকি",
        requiresElectricity = false,
        hasDucks = false,
        needsPerimeterNetting = false,
        needsSalinityMolting = false,
        needsHighDensityAmmonia = false,
        keyRuleBannerTitleBn = "স্তরভিত্তিক খাবার ও আংশিক আহরণ",
        keyRuleBannerBodyBn = "হাঁস ছাড়াই প্রাকৃতিক সার + সুষম ফিডে বড় সাইজের (>১ কেজি) রুই-কাতলা তৈরি করে বেশি বাজারদর পান।",
        speciesRatios = listOf(
            Triple("মাঝের স্তর (প্রধান)", "রুই", 30 to "উচ্চ বাজারদর ও স্থিতিশীল বৃদ্ধি"),
            Triple("মাঝ-উপরের স্তর", "কাতলা", 20 to "দ্রুত ১ কেজি+ ওজনে পৌঁছায়"),
            Triple("নিচের স্তর", "মৃগেল ও কালিবাউস", 20 to "তলার জৈব খাবার ও কাদা পরিষ্কার করে"),
            Triple("উপরের স্তর", "সিলভার কার্প", 18 to "শেওলা নিয়ন্ত্রণ ও পানি পরিষ্কার রাখে"),
            Triple("কিনারা", "গ্রাস কার্প", 12 to "ঘাস খেয়ে ফিড খরচ কমায়")
        ),
        systemChecklistBn = listOf(
            "পানির স্বচ্ছতা পরীক্ষা (সেকি ডিস্ক)" to "হাত ডোবানোর গভীরতা ১০–১৪ ইঞ্চি রাখুন যাতে শেওলা অতিরিক্ত না বাড়ে।",
            "৩০-মিনিট ফিড ট্রে পরীক্ষা" to "অতিরিক্ত ফিড তলায় জমে গ্যাস তৈরি হওয়া ঠেকান।",
            "মাসিক চুন ও হররা" to "প্রতি মাসে ২০০–২৫০ গ্রাম চুন/শতাংশ এবং ১০–১৫ দিন পর হররা টানুন।"
        )
    ),
    HIGH_DENSITY_PANGAS_TILAPIA(
        code = "HIGH_DENSITY_PANGAS_TILAPIA",
        titleBn = "বাণিজ্যিক পাঙ্গাস / তেলাপিয়া চাষ",
        shortTitleBn = "পাঙ্গাস / তেলাপিয়া",
        subtitleBn = "উচ্চ ঘনত্ব, প্রোটিন ফিড ও দ্রুত ফলন",
        defaultSpeciesBn = "পাঙ্গাস ও মনোসেক্স তেলাপিয়া",
        stockingDensityMinPerDec = 140,
        stockingDensityMaxPerDec = 200,
        proteinPercentBn = "২৮–৩২% ভাসমান প্রোটিন ফিড",
        targetFcrMin = 1.3,
        targetFcrMax = 1.7,
        harvestMonthsMin = 4,
        harvestMonthsMax = 7,
        estimatedRoiBn = "৯০–১৪৫%",
        riskLevelBn = "মাঝারি-উচ্চ ঝুঁকি",
        requiresElectricity = true,
        hasDucks = false,
        needsPerimeterNetting = false,
        needsSalinityMolting = false,
        needsHighDensityAmmonia = true,
        keyRuleBannerTitleBn = "উচ্চ ঘনত্ব: অ্যামোনিয়া ও পানি পরিবর্তন সতর্কতা!",
        keyRuleBannerBodyBn = "পাঙ্গাস/তেলাপিয়ায় বেশি ফিডের কারণে দ্রুত অ্যামোনিয়া জমে। প্রতিদিন এয়ারেটর চালান ও প্রতি ১৫ দিনে ২০–৩০% পানি বদলান।",
        speciesRatios = listOf(
            Triple("প্রধান মাছ", "পাঙ্গাস / মনোসেক্স তেলাপিয়া", 85 to "দ্রুত বৃদ্ধি ও বাজারের বড় চাহিদা"),
            Triple("পানি পরিষ্কারক", "সিলভার কার্প / কাতলা", 10 to "অতিরিক্ত শেওলা ও উচ্ছিষ্ট কমায়"),
            Triple("তলার পরিষ্কারক", "কমন কার্প / মৃগেল", 5 to "তলায় পড়া ফিড খেয়ে গ্যাস কমায়")
        ),
        systemChecklistBn = listOf(
            "অ্যামোনিয়া ও pH নিয়মিত মাপা" to "প্রতি ৭ দিন পর অ্যামোনিয়া কিট দিয়ে যাচাই করুন; ০.৫ ppm-এর বেশি হলে খাবার বন্ধ রাখুন।",
            "২০–৩০% পানি পরিবর্তন ব্যবস্থা" to "প্রতি ১৫ দিনে তলার দূষিত পানি বের করে পরিষ্কার পানি প্রবেশ করান।",
            "এয়ারেটর ও ব্যাকআপ বিদ্যুৎ" to "ভোরে ও অতিরিক্ত গরমে ১ HP প্যাডেল হুইল এয়ারেটর চালু রাখুন।"
        )
    ),
    HIGH_VALUE_CATFISH(
        code = "HIGH_VALUE_CATFISH",
        titleBn = "উচ্চমূল্যের দেশি মাছ (শিং/মাগুর/পাবদা/গুলশা/কৈ)",
        shortTitleBn = "দেশি শিং-পাবদা-কৈ",
        subtitleBn = "বেশি দাম, ছোট পুকুরেও বেশি লাভ",
        defaultSpeciesBn = "শিং, পাবদা, গুলশা ও দেশি কৈ",
        stockingDensityMinPerDec = 250,
        stockingDensityMaxPerDec = 400,
        proteinPercentBn = "৩২–৩৮% উচ্চ প্রোটিন পাউডার/দানাদার ফিড",
        targetFcrMin = 1.1,
        targetFcrMax = 1.5,
        harvestMonthsMin = 5,
        harvestMonthsMax = 8,
        estimatedRoiBn = "১১০–১৬৫%",
        riskLevelBn = "মাঝারি ঝুঁকি",
        requiresElectricity = false,
        hasDucks = false,
        needsPerimeterNetting = true,
        needsSalinityMolting = false,
        needsHighDensityAmmonia = true,
        keyRuleBannerTitleBn = "বাধ্যতামূলক পাড় ঘেরা জাল (Escape-Netting)!",
        keyRuleBannerBodyBn = "বৃষ্টির রাতে শিং, মাগুর ও কৈ হেঁটে পাড় দিয়ে পালিয়ে যায়। পুকুরের চারদিকে কমপক্ষে ২.৫ ফুট উঁচু নাইলন জাল দিন।",
        speciesRatios = listOf(
            Triple("তলার উচ্চমূল্যের মাছ", "শিং / মাগুর", 55 to "অধিক বাজারমূল্য ও কম পানিতেও বাঁচে"),
            Triple("মাঝের স্তর", "পাবদা / গুলশা", 30 to "হালকা ফিডে দ্রুত বিক্রিযোগ্য হয়"),
            Triple("সর্বভুক সাথী", "থাই/দেশি কৈ বা অল্প কার্প", 15 to "উপলব্ধ খাবার ভালোভাবে কাজে লাগায়")
        ),
        systemChecklistBn = listOf(
            "পাড় ঘিরে ২.৫ ফুট নাইলন জাল" to "বর্ষা ও ভারী বৃষ্টিতে শিং/মাগুর/কৈ পালিয়ে যাওয়া ১০০% ঠেকান।",
            "গ্রেডিং (সাইজ আলাদা করা)" to "পোনা ছাড়ার ১–২ মাস পর বড় ও ছোট মাছ আলাদা করুন, নাহলে ছোটগুলো খাওয়া পড়বে।",
            "তাজা পানি ও অ্যামোনিয়া রোধ" to "প্রতি ১০–১৫ দিনে সামান্য পানি বদলান ও সপ্তাহে ১ দিন খাবার বন্ধ রাখুন।"
        )
    ),
    SHRIMP_PRAWN_MIXED(
        code = "SHRIMP_PRAWN_MIXED",
        titleBn = "চিংড়ি / গলদা-কার্প মিশ্র চাষ (বাগদা ও গলদা)",
        shortTitleBn = "চিংড়ি / গলদা-কার্প",
        subtitleBn = "রপ্তানিযোগ্য উচ্চমূল্যের লোনা/স্বল্প লোনা চাষ",
        defaultSpeciesBn = "গলদা/বাগদা চিংড়ি + রুই-কাতলা",
        stockingDensityMinPerDec = 40,
        stockingDensityMaxPerDec = 80,
        proteinPercentBn = "৩০–৩৫% ডুবন্ত চিংড়ি ফিড",
        targetFcrMin = 1.2,
        targetFcrMax = 1.6,
        harvestMonthsMin = 5,
        harvestMonthsMax = 8,
        estimatedRoiBn = "১০০–১৭০%",
        riskLevelBn = "মাঝারি-উচ্চ ঝুঁকি",
        requiresElectricity = true,
        hasDucks = false,
        needsPerimeterNetting = true,
        needsSalinityMolting = true,
        needsHighDensityAmmonia = false,
        keyRuleBannerTitleBn = "লবণাক্ততা ও খোলস বদল (Molting) সতর্কতা!",
        keyRuleBannerBodyBn = "পূর্ণিমা ও অমাবস্যার আগে চিংড়ি খোলস বদলায় — তখন পানিতে মিনারেল, ডলোমাইট চুন ও পর্যাপ্ত অক্সিজেন নিশ্চিত করুন।",
        speciesRatios = listOf(
            Triple("তলার প্রধান ফসল", "গলদা / বাগদা চিংড়ি", 75 to "সর্বোচ্চ রপ্তানি ও স্থানীয় বাজারদর"),
            Triple("উপরের সাথী", "কাতলা / সিলভার (অল্প)", 15 to "পানির উপরের শেওলা খেয়ে স্বচ্ছ রাখে"),
            Triple("মাঝের সাথী", "রুই", 10 to "প্রাকৃতিক খাবার কাজে লাগায়")
        ),
        systemChecklistBn = listOf(
            "লবণাক্ততা (Salinity) যাচাই" to "গলদার জন্য ০–৫ ppt এবং বাগদার জন্য ১০–২৫ ppt আদর্শ মাত্রা রাখুন।",
            "খোলস বদলের আগে মিনারেল ও ডলোমাইট" to "পূর্ণিমা/অমাবস্যার ৩ দিন আগে প্রতি শতাংশে ডলোমাইট চুন ও মিনারেল দিন।",
            "আশ্রয়স্থল (নারিকেল পাতা/পাইপ)" to "খোলস বদলের সময় নরম চিংড়িকে অন্য চিংড়ির আক্রমণ থেকে বাঁচাতে আশ্রয় রাখুন।"
        )
    );

    companion object {
        fun fromCode(code: String): FarmingSystem =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: INTEGRATED_ZERO_WASTE
    }
}

// ==================== System-Specific Disease Playbooks (100% Offline) ====================

data class SystemDiseasePlaybook(
    val id: String,
    val titleBn: String,
    val symptomsBn: String,
    val urgencyBn: String,
    val stepsBn: List<String>,
    val dontsBn: List<String>,
    val dosageChemical: ChemicalItem? = null
)

object SystemPlaybookProvider {
    fun getPlaybooksFor(system: FarmingSystem): List<SystemDiseasePlaybook> {
        return when (system) {
            FarmingSystem.SHRIMP_PRAWN_MIXED -> listOf(
                SystemDiseasePlaybook(
                    id = "shrimp_molting",
                    titleBn = "খোলস বদল সমস্যা ও নরম খোলস (Soft Shell)",
                    symptomsBn = "চিংড়ির খোলস পাতলা বা নরম হয়ে যাওয়া, খাবারে অনীহা ও ধীরে চলাচল।",
                    urgencyBn = "জরুরি",
                    stepsBn = listOf(
                        "পানির লবণাক্ততা (Salinity) ও pH পরীক্ষা করুন (আদর্শ pH ৭.৫–৮.৫)।",
                        "প্রতি শতাংশে ২০০–৩০০ গ্রাম ডলোমাইট চুন ও মিনারেল মিক্স প্রয়োগ করুন।",
                        "পূর্ণিমা ও অমাবস্যার আগে রাতে অক্সিজেন সাপোর্ট চালু রাখুন।"
                    ),
                    dontsBn = listOf(
                        "খোলস বদলের সময় পানি পুরোপুরি পরিবর্তন বা জাল টানা যাবে না।",
                        "অতিরিক্ত ইউরিয়া সার প্রয়োগ করবেন না।"
                    ),
                    dosageChemical = ChemicalItem.LIME_MONTHLY
                ),
                SystemDiseasePlaybook(
                    id = "shrimp_wssv",
                    titleBn = "সাদা দাগ বা লেজ পচা সন্দেহ (White Spot / Vibrio)",
                    symptomsBn = "মাথার খোলসে সাদা গোল দাগ, লালচে শরীর বা পাড়ে এসে জমে থাকা।",
                    urgencyBn = "অতি জরুরি",
                    stepsBn = listOf(
                        "আক্রান্ত চিংড়ি আলাদা করে উপজেলা মৎস্য কর্মকর্তার সাথে দ্রুত যোগাযোগ করুন।",
                        "খাওয়ানো ৫০% কমিয়ে পানিতে জিওলাইট প্রয়োগ করুন।",
                        "অন্য ঘেরে সংক্রমণ ঠেকাতে জাল ও বালতি আলাদা রাখুন।"
                    ),
                    dontsBn = listOf(
                        "মৃত বা দুর্বল চিংড়ি পাশের ঘেরের পানিতে ফেলবেন না।"
                    ),
                    dosageChemical = ChemicalItem.ZEOLITE
                )
            )
            FarmingSystem.HIGH_VALUE_CATFISH -> listOf(
                SystemDiseasePlaybook(
                    id = "catfish_barbel",
                    titleBn = "শিং/মাগুরের গোঁফ পচা ও পেট ফোলা",
                    symptomsBn = "মাছের গোঁফ সাদা/ক্ষয় হওয়া, গায়ে লাল দাগ বা পেট ফুলে উল্টে যাওয়া।",
                    urgencyBn = "জরুরি",
                    stepsBn = listOf(
                        "২ দিন খাবার সম্পূর্ণ বন্ধ রাখুন ও ২০% পানি পরিবর্তন করুন।",
                        "চুন ও লবণ নির্ধারিত অনুপাতে প্রয়োগ করুন (একদিনে চুন, ২ দিন পর লবণ)।",
                        "নরম বা নষ্ট ফিড অবিলম্বে ব্যবহার বন্ধ করুন।"
                    ),
                    dontsBn = listOf(
                        "তীব্র রোদে বা মেঘলা বিকালে অতিরিক্ত ওষুধ দেবেন না।"
                    ),
                    dosageChemical = ChemicalItem.SALT
                ),
                SystemDiseasePlaybook(
                    id = "catfish_escape",
                    titleBn = "বৃষ্টির রাতে মাছ পালিয়ে যাওয়ার ঝুঁকি",
                    symptomsBn = "ভারী বৃষ্টি শুরু হলে শিং, মাগুর ও কৈ পাড়ে উঠে আসে।",
                    urgencyBn = "সতর্কতা",
                    stepsBn = listOf(
                        "পুকুরের চারপাশে ২.৫ ফুট উঁচু নাইলন জাল (Escape-Net) মজবুত করুন।",
                        "ওভারফ্লো পাইপের মুখে সূক্ষ্ম জালি লাগান।"
                    ),
                    dontsBn = listOf(
                        "খোলা পাড়ে কখনোই বর্ষায় শিং-মাগুর-কৈ রাখবেন না।"
                    )
                )
            )
            FarmingSystem.HIGH_DENSITY_PANGAS_TILAPIA -> listOf(
                SystemDiseasePlaybook(
                    id = "pangas_ammonia",
                    titleBn = "উচ্চ ঘনত্বে অ্যামোনিয়া স্পাইক ও ফুলকা পচা",
                    symptomsBn = "গাঢ় সবুজ/কালচে পানি, পচা গন্ধ, মাছের ফুলকা লাল বা ফ্যাকাশে হওয়া।",
                    urgencyBn = "অতি জরুরি",
                    stepsBn = listOf(
                        "ফিড দেওয়া সাথে সাথে বন্ধ রাখুন এবং এয়ারেটর একটানা চালান।",
                        "তলার দূষিত পানির ২০–৩০% বের করে নতুন পরিষ্কার পানি দিন।",
                        "নির্ধারিত মাত্রায় জিওলাইট পুরো পুকুরে ছড়িয়ে দিন।"
                    ),
                    dontsBn = listOf(
                        "এই অবস্থায় উচ্চ প্রোটিন ফিড এক মুঠোও দেবেন না।"
                    ),
                    dosageChemical = ChemicalItem.ZEOLITE
                )
            )
            else -> emptyList()
        }
    }
}

// ==================== Module 2: Smart Pond Recommender (Offline) ====================

data class RecommenderInput(
    val areaDecimal: Double,
    val depthFeet: Double,
    val waterType: WaterType,
    val sunlightHours: Int,
    val electricityAvailable: Boolean,
    val hasRoadAccess: Boolean,
    val budgetBdt: Double
)

data class SystemRecommendation(
    val system: FarmingSystem,
    val matchScore: Int, // 0..100
    val expectedInvestmentBdt: Double,
    val reasonsBn: List<String>
)

object SmartPondRecommender {
    fun recommendTopTwo(input: RecommenderInput): List<SystemRecommendation> {
        val area = input.areaDecimal.coerceAtLeast(1.0)
        val all = FarmingSystem.entries.map { sys ->
            var score = 50
            val reasons = mutableListOf<String>()
            val estPerDec = when (sys) {
                FarmingSystem.INTEGRATED_ZERO_WASTE -> 2_200.0
                FarmingSystem.COMMERCIAL_CARP_POLY -> 3_000.0
                FarmingSystem.HIGH_DENSITY_PANGAS_TILAPIA -> 6_500.0
                FarmingSystem.HIGH_VALUE_CATFISH -> 7_500.0
                FarmingSystem.SHRIMP_PRAWN_MIXED -> 5_500.0
            }
            val estInvestment = estPerDec * area

            // Water salinity match
            when (input.waterType) {
                WaterType.SALINE -> {
                    if (sys == FarmingSystem.SHRIMP_PRAWN_MIXED) {
                        score += 40; reasons += "লোনা পানির জন্য চিংড়ি/বাগদা মিশ্র চাষ সবচেয়ে উপযোগী।"
                    } else {
                        score -= 40; reasons += "লোনা পানিতে মিঠা পানির মাছ ভালো বাড়ে না।"
                    }
                }
                WaterType.LOW_SALINE -> {
                    if (sys == FarmingSystem.SHRIMP_PRAWN_MIXED) {
                        score += 32; reasons += "স্বল্প লোনা পানিতে গলদা-কার্প মিশ্র চাষ দারুণ লাভজনক।"
                    } else if (sys == FarmingSystem.COMMERCIAL_CARP_POLY) {
                        score += 12; reasons += "কার্প জাতীয় মাছ স্বল্প লোনা পানিতেও সহনশীল।"
                    }
                }
                WaterType.FRESH -> {
                    if (sys == FarmingSystem.SHRIMP_PRAWN_MIXED) {
                        score -= 20; reasons += "চিংড়ির জন্য সাধারণত লোনা বা স্বল্প লোনা পানি বেশি উপযোগী।"
                    } else {
                        score += 12
                    }
                }
            }

            // Electricity / Aerator feasibility
            if (sys.requiresElectricity) {
                if (input.electricityAvailable) {
                    score += 12; reasons += "বিদ্যুৎ থাকায় এয়ারেটর চালিয়ে উচ্চ ফলন নেওয়া নিরাপদ।"
                } else {
                    score -= 25; reasons += "বিদ্যুৎ ছাড়া উচ্চ ঘনত্ব চাষে অক্সিজেন সংকটের ঝুঁকি বেশি।"
                }
            } else {
                if (!input.electricityAvailable) {
                    score += 14; reasons += "বিদ্যুৎ ও এয়ারেটর ছাড়াই নিরাপদে করা যায়।"
                }
            }

            // Depth check
            if (input.depthFeet < 3.5) {
                when (sys) {
                    FarmingSystem.HIGH_VALUE_CATFISH -> {
                        score += 16; reasons += "কম গভীর (${BanglaUtils.formatDecimal(input.depthFeet, 1)} ফুট) পুকুরেও শিং/মাগুর ভালো হয়।"
                    }
                    FarmingSystem.INTEGRATED_ZERO_WASTE -> {
                        score += 10; reasons += "কম খরচে নিরাপদ শুরু করার জন্য ভালো বিকল্প।"
                    }
                    FarmingSystem.HIGH_DENSITY_PANGAS_TILAPIA -> {
                        score -= 20; reasons += "পাঙ্গাস/তেলাপিয়ায় ৪+ ফুট গভীর পানি দরকার।"
                    }
                    else -> Unit
                }
            } else if (input.depthFeet >= 4.5) {
                if (sys == FarmingSystem.COMMERCIAL_CARP_POLY || sys == FarmingSystem.HIGH_DENSITY_PANGAS_TILAPIA) {
                    score += 10; reasons += "পর্যাপ্ত গভীরতা (${BanglaUtils.formatDecimal(input.depthFeet, 1)} ফুট) থাকায় ফলন বেশি হবে।"
                }
            }

            // Area suitability
            if (area <= 15.0) {
                if (sys == FarmingSystem.HIGH_VALUE_CATFISH) {
                    score += 12; reasons += "ছোট পুকুরেও (${BanglaUtils.formatDecimal(area, 0)} শতাংশ) বেশি বাজারদরে ভালো লাভ।"
                } else if (sys == FarmingSystem.INTEGRATED_ZERO_WASTE) {
                    score += 10; reasons += "বাড়ির ছোট পুকুরে পারিবারিক ও বাণিজ্যিক আয়ের সেরা পদ্ধতি।"
                }
            } else if (area >= 30.0) {
                if (sys == FarmingSystem.COMMERCIAL_CARP_POLY || sys == FarmingSystem.HIGH_DENSITY_PANGAS_TILAPIA) {
                    score += 10; reasons += "বড় পুকুরে বাণিজ্যিক স্কেলে খরচ প্রতি কেজিতে কমে আসে।"
                }
            }

            // Budget fit
            if (input.budgetBdt > 0) {
                if (input.budgetBdt >= estInvestment * 0.85) {
                    score += 12; reasons += "আপনার বাজেটের মধ্যে (~${BanglaUtils.formatCurrency(estInvestment)}) সহজেই শুরু করা সম্ভব।"
                } else if (sys == FarmingSystem.INTEGRATED_ZERO_WASTE) {
                    score += 15; reasons += "সীমিত বাজেটে জিরো-ওয়েস্ট পদ্ধতিতে ফিড খরচ প্রায় অর্ধেক বাঁচে।"
                } else {
                    score -= 14; reasons += "আনুমানিক প্রয়োজনীয় পুঁজি ${BanglaUtils.formatCurrency(estInvestment)}।"
                }
            }

            // Sunlight & Road access
            if (input.sunlightHours >= 6 && (sys == FarmingSystem.INTEGRATED_ZERO_WASTE || sys == FarmingSystem.COMMERCIAL_CARP_POLY)) {
                score += 6; reasons += "ভালো রোদ থাকায় প্রাকৃতিক প্ল্যাংকটন প্রচুর তৈরি হবে।"
            }
            if (!input.hasRoadAccess && sys == FarmingSystem.HIGH_DENSITY_PANGAS_TILAPIA) {
                score -= 12; reasons += "গাড়ি ঢোকার রাস্তা না থাকায় বেশি ফিড বহন করা কঠিন হবে।"
            }

            SystemRecommendation(
                system = sys,
                matchScore = score.coerceIn(10, 99),
                expectedInvestmentBdt = estInvestment,
                reasonsBn = reasons.take(3).ifEmpty { listOf(sys.subtitleBn) }
            )
        }
        return all.sortedByDescending { it.matchScore }.take(2)
    }
}

// ==================== Active Farm Takeover Insights (Path B) ====================

data class ActiveFarmSnapshot(
    val recommendedDailyFeedKg: Double,
    val feedAdjustmentBn: String,
    val fcrHealthLabelBn: String,
    val fcrSeverity: String,
    val upcomingScheduleBn: String,
    val projectedHarvestBn: String,
    val monthsRemaining: Int
)

object ActiveTakeoverAnalyzer {
    fun analyze(pond: PondProfile, weatherRisk: WeatherRiskAssessment?): ActiveFarmSnapshot {
        val sys = FarmingSystem.fromCode(pond.farmingSystem)
        val area = pond.areaDecimal.coerceAtLeast(1.0)
        val avgDensity = (sys.stockingDensityMinPerDec + sys.stockingDensityMaxPerDec) / 2.0
        val estFishCount = (area * avgDensity * 0.85).roundToInt()
        val weightG = if (pond.currentAvgWeightG > 0.0) pond.currentAvgWeightG else 200.0
        val totalBiomassKg = (estFishCount * weightG) / 1000.0

        val baseFeedRate = when (sys) {
            FarmingSystem.INTEGRATED_ZERO_WASTE -> 0.02
            FarmingSystem.COMMERCIAL_CARP_POLY -> 0.025
            FarmingSystem.HIGH_DENSITY_PANGAS_TILAPIA -> 0.035
            FarmingSystem.HIGH_VALUE_CATFISH -> 0.04
            FarmingSystem.SHRIMP_PRAWN_MIXED -> 0.03
        }
        val weatherCut = weatherRisk?.feedReductionPercent ?: 0
        val recommendedFeed = totalBiomassKg * baseFeedRate * ((100 - weatherCut).coerceIn(0, 100) / 100.0)

        val currentFeed = pond.currentDailyFeedKg
        val feedAdj = when {
            weatherCut >= 100 -> "অক্সিজেন ঝুঁকির কারণে আজ খাবার সম্পূর্ণ বন্ধ রাখুন।"
            weatherCut > 0 -> "আবহাওয়ার কারণে খাবার ${BanglaUtils.toBn(weatherCut)}% কমিয়ে আজ ~${BanglaUtils.formatDecimal(recommendedFeed, 1)} কেজি দিন।"
            currentFeed <= 0.0 -> "আজ আনুমানিক ~${BanglaUtils.formatDecimal(recommendedFeed, 1)} কেজি (${sys.proteinPercentBn}) দিন।"
            currentFeed > recommendedFeed * 1.25 -> "আপনি বেশি ফিড দিচ্ছেন! অপচয় ও গ্যাস রোধে কমিয়ে ~${BanglaUtils.formatDecimal(recommendedFeed, 1)} কেজি করুন।"
            currentFeed < recommendedFeed * 0.7 -> "মাছের ওজন অনুযায়ী খাবার কিছুটা কম — বাড়িয়ে ~${BanglaUtils.formatDecimal(recommendedFeed, 1)} কেজি করুন।"
            else -> "বর্তমান খাবারের মাত্রা (${BanglaUtils.formatDecimal(currentFeed, 1)} কেজি/দিন) আদর্শ সীমায় আছে।"
        }

        val targetFcrMid = (sys.targetFcrMin + sys.targetFcrMax) / 2.0
        val (fcrLabel, fcrSev) = when {
            currentFeed > recommendedFeed * 1.25 -> "অপচয় ঝুঁকি (লক্ষ্য FCR ${BanglaUtils.formatDecimal(targetFcrMid, 1)})" to "WARNING"
            else -> "সুষম লক্ষ্য FCR: ${BanglaUtils.formatDecimal(sys.targetFcrMin, 1)}–${BanglaUtils.formatDecimal(sys.targetFcrMax, 1)}" to "SAFE"
        }

        val schedule = when {
            sys.needsSalinityMolting -> "আগামী পূর্ণিমা/অমাবস্যার ৩ দিন আগে ডলোমাইট চুন ও মিনারেল দিন (বর্তমান লবণাক্ততা: ${BanglaUtils.formatDecimal(pond.salinityPpt, 1)} ppt)।"
            sys.needsHighDensityAmmonia -> "প্রতি ১৫ দিনে ২০–৩০% পানি পরিবর্তন ও প্রতি ৭ দিনে অ্যামোনিয়া পরীক্ষা করুন।"
            sys.hasDucks -> "প্রতি ১২ দিনে হররা, প্রতি ৩০ দিনে চুন-লবণ এবং হাঁসের টিকার সূচি অনুসরণ করুন।"
            else -> "প্রতি ১০–১৫ দিনে হররা টানা এবং প্রতি ৩০ দিনে চুন-লবণ পরিচর্যা চালু রাখুন।"
        }

        val monthsLeft = (sys.harvestMonthsMax - pond.fishAgeMonths).coerceAtLeast(0)
        val harvestText = if (monthsLeft == 0) {
            "মাছ আহরণের উপযুক্ত সময় হয়েছে! বাজারদর যাচাই করে বিক্রি শুরু করুন।"
        } else {
            "আনুমানিক আরও ${BanglaUtils.toBn(monthsLeft)} মাস পর চূড়ান্ত আহরণ (মোট সময়: ${BanglaUtils.toBn(sys.harvestMonthsMin)}–${BanglaUtils.toBn(sys.harvestMonthsMax)} মাস)।"
        }

        return ActiveFarmSnapshot(
            recommendedDailyFeedKg = recommendedFeed,
            feedAdjustmentBn = feedAdj,
            fcrHealthLabelBn = fcrLabel,
            fcrSeverity = fcrSev,
            upcomingScheduleBn = schedule,
            projectedHarvestBn = harvestText,
            monthsRemaining = monthsLeft
        )
    }
}
