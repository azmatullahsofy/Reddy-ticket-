package com.example.data

enum class AppLanguage { EN, HI }

enum class RailClass(
    val code: String,
    val label: String,
    val isAc: Boolean,
    val tatkalHourIst: Int
) {
    FIRST_AC("1A", "First AC", true, 10),
    SECOND_AC("2A", "AC 2 Tier", true, 10),
    THIRD_AC("3A", "AC 3 Tier", true, 10),
    THIRD_ECONOMY("3E", "AC 3 Economy", true, 10),
    CHAIR_CAR("CC", "AC Chair Car", true, 10),
    EXEC_CHAIR("EC", "Exec. Chair Car", true, 10),
    SLEEPER("SL", "Sleeper", false, 11),
    SECOND_SITTING("2S", "Second Sitting", false, 11);

    companion object {
        fun fromCode(code: String): RailClass =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: THIRD_AC
    }
}

enum class QuotaType(val code: String, val label: String, val isTatkal: Boolean) {
    TATKAL("TQ", "Tatkal", true),
    PREMIUM_TATKAL("PT", "Premium Tatkal", true),
    GENERAL("GN", "General", false),
    LADIES("LD", "Ladies", false);

    companion object {
        fun fromCode(code: String): QuotaType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: TATKAL
    }
}

enum class BerthPreference(val code: String, val label: String) {
    NO_PREF("NP", "No Preference"),
    LOWER("LB", "Lower"),
    MIDDLE("MB", "Middle"),
    UPPER("UB", "Upper"),
    SIDE_LOWER("SL", "Side Lower"),
    SIDE_UPPER("SU", "Side Upper"),
    WINDOW("WS", "Window Side");

    companion object {
        fun fromCode(code: String): BerthPreference =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: NO_PREF
    }
}

enum class FoodPreference(val code: String, val label: String) {
    NO_FOOD("N", "No Food"),
    VEG("V", "Veg"),
    NON_VEG("NV", "Non-Veg");

    companion object {
        fun fromCode(code: String): FoodPreference =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: NO_FOOD
    }
}

enum class PaymentMethod(val code: String, val label: String) {
    UPI("UPI", "UPI (BHIM / GPay / PhonePe)"),
    EWALLET("EWALLET", "IRCTC eWallet"),
    NET_BANKING("NB", "Net Banking"),
    CARD("CARD", "Debit / Credit Card");

    companion object {
        fun fromCode(code: String): PaymentMethod =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: UPI
    }
}

enum class GenderOption(val code: String, val label: String) {
    MALE("M", "Male"),
    FEMALE("F", "Female"),
    TRANSGENDER("T", "Transgender");

    companion object {
        fun fromCode(code: String): GenderOption =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: MALE
    }
}

data class StationInfo(
    val code: String,
    val name: String,
    val city: String
)

object IndianStations {
    val popular: List<StationInfo> = listOf(
        StationInfo("NDLS", "New Delhi", "Delhi"),
        StationInfo("DLI", "Old Delhi", "Delhi"),
        StationInfo("NZM", "Hazrat Nizamuddin", "Delhi"),
        StationInfo("ANVT", "Anand Vihar Terminal", "Delhi"),
        StationInfo("MMCT", "Mumbai Central", "Mumbai"),
        StationInfo("CSMT", "Chhatrapati Shivaji Terminus", "Mumbai"),
        StationInfo("BDTS", "Bandra Terminus", "Mumbai"),
        StationInfo("LTT", "Lokmanya Tilak Terminus", "Mumbai"),
        StationInfo("HWH", "Howrah Junction", "Kolkata"),
        StationInfo("SDAH", "Sealdah", "Kolkata"),
        StationInfo("KOAA", "Kolkata Chitpur", "Kolkata"),
        StationInfo("MAS", "MGR Chennai Central", "Chennai"),
        StationInfo("MS", "Chennai Egmore", "Chennai"),
        StationInfo("SBC", "KSR Bengaluru", "Bengaluru"),
        StationInfo("YPR", "Yesvantpur Junction", "Bengaluru"),
        StationInfo("PNBE", "Patna Junction", "Patna"),
        StationInfo("DNR", "Danapur", "Patna"),
        StationInfo("RJPB", "Rajendra Nagar Terminal", "Patna"),
        StationInfo("LKO", "Lucknow Charbagh", "Lucknow"),
        StationInfo("CNB", "Kanpur Central", "Kanpur"),
        StationInfo("PRYJ", "Prayagraj Junction", "Prayagraj"),
        StationInfo("BSB", "Varanasi Junction", "Varanasi"),
        StationInfo("DDU", "Pt. DD Upadhyaya Jn", "Mughalsarai"),
        StationInfo("GKP", "Gorakhpur Junction", "Gorakhpur"),
        StationInfo("JP", "Jaipur Junction", "Jaipur"),
        StationInfo("ADI", "Ahmedabad Junction", "Ahmedabad"),
        StationInfo("ST", "Surat", "Surat"),
        StationInfo("BRC", "Vadodara Junction", "Vadodara"),
        StationInfo("PUNE", "Pune Junction", "Pune"),
        StationInfo("NGP", "Nagpur Junction", "Nagpur"),
        StationInfo("BPL", "Bhopal Junction", "Bhopal"),
        StationInfo("RKMP", "Rani Kamalapati", "Bhopal"),
        StationInfo("INDB", "Indore Junction", "Indore"),
        StationInfo("SC", "Secunderabad Junction", "Hyderabad"),
        StationInfo("HYB", "Hyderabad Deccan", "Hyderabad"),
        StationInfo("VSKP", "Visakhapatnam", "Visakhapatnam"),
        StationInfo("BZA", "Vijayawada Junction", "Vijayawada"),
        StationInfo("BBS", "Bhubaneswar", "Bhubaneswar"),
        StationInfo("GHY", "Guwahati", "Guwahati"),
        StationInfo("RNC", "Ranchi Junction", "Ranchi"),
        StationInfo("ASR", "Amritsar Junction", "Amritsar"),
        StationInfo("CDG", "Chandigarh", "Chandigarh"),
        StationInfo("JAT", "Jammu Tawi", "Jammu"),
        StationInfo("ERS", "Ernakulam Junction", "Kochi"),
        StationInfo("TVC", "Thiruvananthapuram Central", "Kochi")
    )

    fun search(query: String): List<StationInfo> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return popular.take(8)
        return popular.filter {
            it.code.lowercase().contains(q) ||
                it.name.lowercase().contains(q) ||
                it.city.lowercase().contains(q)
        }.take(8)
    }

    fun displayName(code: String): String {
        val match = popular.firstOrNull { it.code.equals(code.trim(), ignoreCase = true) }
        return match?.name ?: code.uppercase()
    }
}

val IdDocTypes = listOf("None", "Aadhaar", "PAN Card", "Passport", "Voter ID", "Driving License")

data class PassengerEntity(
    val id: Long = 0,
    val fullName: String,
    val age: Int,
    val genderCode: String,
    val berthCode: String = BerthPreference.NO_PREF.code,
    val foodCode: String = FoodPreference.NO_FOOD.code,
    val idDocType: String = "None",
    val nationality: String = "India",
    val createdAt: Long = System.currentTimeMillis()
)

data class TripEntity(
    val id: Long = 0,
    val title: String,
    val fromCode: String,
    val toCode: String,
    val boardingCode: String = "",
    val journeyDateIso: String, // yyyy-MM-dd
    val trainNumber: String = "",
    val trainName: String = "",
    val classCode: String = RailClass.THIRD_AC.code,
    val quotaCode: String = QuotaType.TATKAL.code,
    val paymentMethodCode: String = PaymentMethod.UPI.code,
    val upiHandle: String = "", // Optional UPI VPA handle only (never PIN/password/CVV)
    val prepNote: String = "",
    val passengerIdsCsv: String = "", // comma-separated PassengerEntity ids
    val createdAt: Long = System.currentTimeMillis()
) {
    fun passengerIds(): List<Long> =
        passengerIdsCsv.split(",")
            .mapNotNull { it.trim().toLongOrNull() }
            .distinct()

    val railClass: RailClass get() = RailClass.fromCode(classCode)
    val quota: QuotaType get() = QuotaType.fromCode(quotaCode)
    val paymentMethod: PaymentMethod get() = PaymentMethod.fromCode(paymentMethodCode)
}
