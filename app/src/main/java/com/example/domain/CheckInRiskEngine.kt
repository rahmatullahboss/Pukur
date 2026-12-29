package com.example.domain

data class CheckInEvaluation(
    val riskLevel: String, // "SAFE", "WARNING", "EMERGENCY"
    val headlineBn: String,
    val actionsBn: List<String>,
    val recommendSos: Boolean,
    val recommendAiDoctor: Boolean
)

object CheckInRiskEngine {
    val weatherOptions = listOf("রোদ", "মেঘলা", "গুমোট গরম", "বৃষ্টি")
    val waterColorOptions = listOf(
        "স্বচ্ছ (খাবার কম)",
        "হালকা সবুজ (আদর্শ)",
        "গাঢ় সবুজ (ঝুঁকি)",
        "লালচে বা কালো (বিপজ্জনক)"
    )
    val smellSurfaceOptions = listOf("স্বাভাবিক", "ফেনা জমেছে", "পচা ডিমের গন্ধ")
    val fishBehaviorOptions = listOf(
        "স্বাভাবিক",
        "ওপরে ভেসে খাবি খাচ্ছে",
        "খাবার খাচ্ছে না",
        "মৃত মাছ দেখা গেছে"
    )

    fun evaluate(
        weatherBn: String,
        waterColorBn: String,
        secchiInches: Int,
        smellSurfaceBn: String,
        fishBehaviorBn: String
    ): CheckInEvaluation {
        val isGasping = fishBehaviorBn.contains("খাবি")
        val hasDeadFish = fishBehaviorBn.contains("মৃত")
        val isRottenSmell = smellSurfaceBn.contains("পচা")
        val isBadColor = waterColorBn.contains("লালচে") || waterColorBn.contains("কালো")
        val isDarkGreen = waterColorBn.contains("গাঢ় সবুজ")
        val isCloudyOrHumid = weatherBn == "মেঘলা" || weatherBn == "গুমোট গরম"
        val isClear = waterColorBn.contains("স্বচ্ছ")
        val isNotEating = fishBehaviorBn.contains("খাবার খাচ্ছে না")
        val isFoam = smellSurfaceBn.contains("ফেনা")

        if (isGasping || hasDeadFish || isRottenSmell || (isCloudyOrHumid && (isDarkGreen || isBadColor))) {
            val actions = mutableListOf<String>()
            if (isGasping || (isCloudyOrHumid && isDarkGreen)) {
                actions += "এখনই খাবার ও সার দেওয়া সম্পূর্ণ বন্ধ রাখুন।"
                actions += "বাঁশ দিয়ে পানি পেটান অথবা পাম্প চালিয়ে পানিতে ঢেউ তুলুন।"
                actions += "জরুরি ভিত্তিতে প্রতি শতাংশে ৫–১০ গ্রাম অক্সিজেন ট্যাবলেট ছড়িয়ে দিন।"
            }
            if (isRottenSmell || isBadColor) {
                actions += "পচা গন্ধ বা কালো পানির জন্য জিওলাইট (২০০–৩০০ গ্রাম/শতাংশ) প্রয়োগ করুন।"
                actions += "২–৩ দিন হাঁসের মল পুকুরে প্রবেশ বন্ধ রাখুন এবং কিছুটা নতুন পানি দিন।"
            }
            if (hasDeadFish) {
                actions += "মৃত মাছ দ্রুত তুলে মাটিতে পুঁতে ফেলুন ও AI ডক্টরে ছবি দেখিয়ে রোগ নিশ্চিত করুন।"
            }
            return CheckInEvaluation(
                riskLevel = "EMERGENCY",
                headlineBn = "জরুরি বিপদ সংকেত! এখনই ব্যবস্থা নিন",
                actionsBn = actions.distinct(),
                recommendSos = true,
                recommendAiDoctor = hasDeadFish || isBadColor
            )
        }

        if (isDarkGreen || isFoam || isNotEating || secchiInches < 10 || secchiInches > 20 || isClear || isBadColor) {
            val actions = mutableListOf<String>()
            if (isDarkGreen || secchiInches < 10) {
                actions += "পানিতে শেওলা বেশি — আজ খাবার ৫০% কমান ও মেঘলা থাকলে সার বন্ধ রাখুন।"
            }
            if (isClear || secchiInches > 20) {
                actions += "প্রাকৃতিক খাবার কম — রোদেলা সকালে অল্প পরিমাণ গোবর বা ইউরিয়া/টিএসপি প্রয়োগ করুন (চুন দেওয়ার ৫–৭ দিন পর)।"
            }
            if (isFoam) {
                actions += "পানির উপর ফেনা জমেছে — হালকা হররা টেনে তলার গ্যাস ছাড়ার ব্যবস্থা করুন।"
            }
            if (isNotEating) {
                actions += "মাছ খাবার খাচ্ছে না — তাপমাত্রা ও অক্সিজেন লক্ষ্য করুন, প্রয়োজনে AI ডক্টরে ছবি পরীক্ষা করুন।"
            }
            return CheckInEvaluation(
                riskLevel = "WARNING",
                headlineBn = "সতর্কতা: পুকুরের অবস্থা পর্যবেক্ষণে রাখুন",
                actionsBn = actions.distinct(),
                recommendSos = false,
                recommendAiDoctor = isNotEating || isFoam
            )
        }

        return CheckInEvaluation(
            riskLevel = "SAFE",
            headlineBn = "সবকিছু স্বাভাবিক ও আদর্শ অবস্থায় আছে!",
            actionsBn = listOf(
                "পানির রঙ ও গভীরতা (১২–১৮ ইঞ্চি) মাছ চাষের জন্য দারুণ উপযোগী।",
                "নিয়মিত গ্রাস কার্পের জন্য নরম ঘাস ও হাঁসের পরিষ্কার পানি নিশ্চিত করুন।"
            ),
            recommendSos = false,
            recommendAiDoctor = false
        )
    }
}
