package com.example.core

data class DistrictInfo(
    val id: String,
    val nameBn: String,
    val divisionBn: String,
    val lat: Double,
    val lon: Double
)

object BangladeshDistricts {
    val all: List<DistrictInfo> = listOf(
        // ঢাকা বিভাগ (13)
        DistrictInfo("dhaka", "ঢাকা", "ঢাকা", 23.8103, 90.4125),
        DistrictInfo("gazipur", "গাজীপুর", "ঢাকা", 23.9999, 90.4203),
        DistrictInfo("narayanganj", "নারায়ণগঞ্জ", "ঢাকা", 23.6238, 90.5000),
        DistrictInfo("narsingdi", "নরসিংদী", "ঢাকা", 23.9322, 90.7154),
        DistrictInfo("munshiganj", "মুন্সীগঞ্জ", "ঢাকা", 23.5422, 90.5305),
        DistrictInfo("manikganj", "মানিকগঞ্জ", "ঢাকা", 23.8617, 90.0003),
        DistrictInfo("tangail", "টাঙ্গাইল", "ঢাকা", 24.2513, 89.9167),
        DistrictInfo("kishoreganj", "কিশোরগঞ্জ", "ঢাকা", 24.4449, 90.7766),
        DistrictInfo("faridpur", "ফরিদপুর", "ঢাকা", 23.6071, 89.8429),
        DistrictInfo("gopalganj", "গোপালগঞ্জ", "ঢাকা", 23.0051, 89.8266),
        DistrictInfo("madaripur", "মাদারীপুর", "ঢাকা", 23.1641, 90.1897),
        DistrictInfo("rajbari", "রাজবাড়ী", "ঢাকা", 23.7574, 89.6445),
        DistrictInfo("shariatpur", "শরীয়তপুর", "ঢাকা", 23.2423, 90.4348),
        // ময়মনসিংহ বিভাগ (4)
        DistrictInfo("mymensingh", "ময়মনসিংহ", "ময়মনসিংহ", 24.7471, 90.4203),
        DistrictInfo("jamalpur", "জামালপুর", "ময়মনসিংহ", 24.9375, 89.9378),
        DistrictInfo("netrokona", "নেত্রকোনা", "ময়মনসিংহ", 24.8700, 90.7279),
        DistrictInfo("sherpur", "শেরপুর", "ময়মনসিংহ", 25.0205, 90.0153),
        // চট্টগ্রাম বিভাগ (11)
        DistrictInfo("chattogram", "চট্টগ্রাম", "চট্টগ্রাম", 22.3569, 91.7832),
        DistrictInfo("coxsbazar", "কক্সবাজার", "চট্টগ্রাম", 21.4272, 92.0058),
        DistrictInfo("cumilla", "কুমিল্লা", "চট্টগ্রাম", 23.4607, 91.1809),
        DistrictInfo("brahmanbaria", "ব্রাহ্মণবাড়িয়া", "চট্টগ্রাম", 23.9571, 91.1119),
        DistrictInfo("chandpur", "চাঁদপুর", "চট্টগ্রাম", 23.2333, 90.6713),
        DistrictInfo("feni", "ফেনী", "চট্টগ্রাম", 23.0159, 91.3976),
        DistrictInfo("noakhali", "নোয়াখালী", "চট্টগ্রাম", 22.8696, 91.0994),
        DistrictInfo("lakshmipur", "লক্ষ্মীপুর", "চট্টগ্রাম", 22.9425, 90.8412),
        DistrictInfo("khagrachari", "খাগড়াছড়ি", "চট্টগ্রাম", 23.1193, 91.9847),
        DistrictInfo("rangamati", "রাঙ্গামাটি", "চট্টগ্রাম", 22.7324, 92.2985),
        DistrictInfo("bandarban", "বান্দরবান", "চট্টগ্রাম", 22.1953, 92.2184),
        // রাজশাহী বিভাগ (8)
        DistrictInfo("rajshahi", "রাজশাহী", "রাজশাহী", 24.3745, 88.6042),
        DistrictInfo("bogura", "বগুড়া", "রাজশাহী", 24.8465, 89.3776),
        DistrictInfo("pabna", "পাবনা", "রাজশাহী", 24.0064, 89.2372),
        DistrictInfo("sirajganj", "সিরাজগঞ্জ", "রাজশাহী", 24.4534, 89.7007),
        DistrictInfo("naogaon", "নওগাঁ", "রাজশাহী", 24.7936, 88.9318),
        DistrictInfo("natore", "নাটোর", "রাজশাহী", 24.4206, 89.0006),
        DistrictInfo("chapainawabganj", "চাঁপাইনবাবগঞ্জ", "রাজশাহী", 24.5965, 88.2775),
        DistrictInfo("joypurhat", "জয়পুরহাট", "রাজশাহী", 25.0968, 89.0227),
        // খুলনা বিভাগ (10)
        DistrictInfo("khulna", "খুলনা", "খুলনা", 22.8456, 89.5403),
        DistrictInfo("jashore", "যশোর", "খুলনা", 23.1664, 89.2081),
        DistrictInfo("satkhira", "সাতক্ষীরা", "খুলনা", 22.7185, 89.0705),
        DistrictInfo("bagerhat", "বাগেরহাট", "খুলনা", 22.6516, 89.7859),
        DistrictInfo("jhenaidah", "ঝিনাইদহ", "খুলনা", 23.5450, 89.1726),
        DistrictInfo("magura", "মাগুরা", "খুলনা", 23.4873, 89.4199),
        DistrictInfo("narail", "নড়াইল", "খুলনা", 23.1725, 89.5127),
        DistrictInfo("kushtia", "কুষ্টিয়া", "খুলনা", 23.9013, 89.1205),
        DistrictInfo("chuadanga", "চুয়াডাঙ্গা", "খুলনা", 23.6402, 88.8418),
        DistrictInfo("meherpur", "মেহেরপুর", "খুলনা", 23.7622, 88.6318),
        // বরিশাল বিভাগ (6)
        DistrictInfo("barishal", "বরিশাল", "বরিশাল", 22.7010, 90.3535),
        DistrictInfo("bhola", "ভোলা", "বরিশাল", 22.6859, 90.6482),
        DistrictInfo("patuakhali", "পটুয়াখালী", "বরিশাল", 22.3596, 90.3299),
        DistrictInfo("pirojpur", "পিরোজপুর", "বরিশাল", 22.5841, 89.9720),
        DistrictInfo("jhalokati", "ঝালকাঠি", "বরিশাল", 22.6406, 90.1987),
        DistrictInfo("barguna", "বরগুনা", "বরিশাল", 22.1592, 90.1256),
        // সিলেট বিভাগ (4)
        DistrictInfo("sylhet", "সিলেট", "সিলেট", 24.8949, 91.8687),
        DistrictInfo("moulvibazar", "মৌলভীবাজার", "সিলেট", 24.4829, 91.7774),
        DistrictInfo("habiganj", "হবিগঞ্জ", "সিলেট", 24.3749, 91.4155),
        DistrictInfo("sunamganj", "সুনামগঞ্জ", "সিলেট", 25.0658, 91.3950),
        // রংপুর বিভাগ (8)
        DistrictInfo("rangpur", "রংপুর", "রংপুর", 25.7439, 89.2752),
        DistrictInfo("dinajpur", "দিনাজপুর", "রংপুর", 25.6279, 88.6332),
        DistrictInfo("gaibandha", "গাইবান্ধা", "রংপুর", 25.3290, 89.5416),
        DistrictInfo("kurigram", "কুড়িগ্রাম", "রংপুর", 25.8054, 89.6362),
        DistrictInfo("lalmonirhat", "লালমনিরহাট", "রংপুর", 25.9923, 89.2847),
        DistrictInfo("nilphamari", "নীলফামারী", "রংপুর", 25.9318, 88.8560),
        DistrictInfo("panchagarh", "পঞ্চগড়", "রংপুর", 26.3411, 88.5542),
        DistrictInfo("thakurgaon", "ঠাকুরগাঁও", "রংপুর", 26.0337, 88.4616)
    )

    fun findById(id: String): DistrictInfo = all.firstOrNull { it.id == id } ?: all.first { it.id == "mymensingh" }
    fun findByName(nameBn: String): DistrictInfo = all.firstOrNull { it.nameBn == nameBn } ?: all.first { it.id == "mymensingh" }
}
