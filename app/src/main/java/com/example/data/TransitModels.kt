package com.example.data

import androidx.compose.ui.graphics.Color

enum class IndianState(
    val id: String,
    val englishName: String,
    val nativeName: String,
    val primaryHub: String
) {
    WEST_BENGAL("WB", "West Bengal", "পশ্চিমবঙ্গ", "Kolkata / Howrah / Sealdah"),
    MAHARASHTRA("MH", "Maharashtra", "महाराष्ट्र", "Mumbai / Pune"),
    DELHI_NCR("DL", "Delhi NCR", "दिल्ली", "New Delhi / Anand Vihar"),
    TAMIL_NADU("TN", "Tamil Nadu", "தமிழ்நாடு", "Chennai Central / Egmore"),
    KARNATAKA("KA", "Karnataka", "ಕರ್ನಾಟಕ", "KSR Bengaluru / Yesvantpur"),
    ODISHA("OD", "Odisha", "ଓଡ଼ିଶା", "Bhubaneswar / Puri / Cuttack"),
    ASSAM("AS", "Assam", "অসম", "Guwahati / Kamakhya");

    val displayLabel: String
        get() = "$englishName / $nativeName"
}

enum class AppTab(
    val index: Int,
    val titleEn: String,
    val titleBn: String
) {
    LOCAL_TRAINS(0, "Local Trains", "লোকাল ট্রেন"),
    EXPRESS_TRAINS(1, "Express Trains", "এক্সপ্রেস ট্রেন"),
    METRO_RAIL(2, "Metro Rail", "মেট্রো রেল"),
    GOVT_BUS(3, "Govt Bus", "সরকারি বাস"),
    FERRY_GHAT(4, "Ferry Ghat", "ফেরি ঘাট"),
    CAB_BIKE(5, "Cab & Bike", "ক্যাব ও বাইক"),
    HOTELS_SPOTS(6, "Hotels & Spots", "হোটেল ও দর্শনীয়"),
    HOSPITALS_BLOOD(7, "Hospitals & Blood", "হাসপাতাল ও ব্লাড"),
    SATELLITE_MAP(8, "Satellite Map", "স্যাটেলাইট ম্যাপ"),
    TRIP_TOOLS(9, "Trip Tools", "ট্রিপ টুলস"),
    SOS_MEDICAL(10, "SOS & Medical ID", "এসওএস ও মেডিক্যাল"),
    COMMUNITY_POSTS(11, "Community Posts", "কমিউনিটি পোস্ট")
}

enum class LocalCorridor(
    val id: String,
    val labelEn: String,
    val labelBn: String
) {
    ALL("ALL", "All Corridors", "সব রুট"),
    SEALDAH_SOUTH("SDAH_SOUTH", "Sealdah South", "শিয়ালদহ দক্ষিণ"),
    SEALDAH_NORTH("SDAH_NORTH", "Sealdah North", "শিয়ালদহ উত্তর"),
    HOWRAH("HOWRAH", "Howrah Div", "হাওড়া ডিভিশন"),
    NORTH_BENGAL("NORTH_BENGAL", "North Bengal", "উত্তরবঙ্গ")
}

enum class SealdahSouthBranch(val label: String) {
    ALL("All South"),
    NAMKHANA("Namkhana"),
    KAKDWIP("Kakdwip"),
    DIAMOND_HARBOUR("Diamond Harbour"),
    CANNING("Canning"),
    LAKSHMIKANTAPUR("Lakshmikantapur")
}

enum class VoiceLanguage(val code: String, val label: String) {
    BILINGUAL("BN_EN", "বাংলা + EN"),
    BENGALI("BN", "বাংলা"),
    ENGLISH("EN", "English")
}

data class RouteStop(
    val nameEn: String,
    val nameBn: String,
    val code: String,
    val scheduledTime: String,
    val distanceKm: Double,
    val latitude: Double,
    val longitude: Double,
    val platformHint: String = "PF 1"
)

data class LocalTrain(
    val id: String,
    val number: String,
    val nameEn: String,
    val nameBn: String,
    val corridor: LocalCorridor,
    val southBranch: SealdahSouthBranch = SealdahSouthBranch.ALL,
    val departureTime: String,
    val arrivalTime: String,
    val frequency: String,
    val coaches: String,
    val isLadiesSpecial: Boolean = false,
    val platform: String,
    val fareInr: Int,
    val stops: List<RouteStop>
)

data class StationCodeEntry(
    val code: String,
    val nameEn: String,
    val nameBn: String,
    val division: String,
    val corridorHint: String
)

enum class CoachType(val shortLabel: String) {
    ENGINE("ENG"),
    GENERATOR("EOG"),
    GENERAL("GEN"),
    SLEEPER("SL"),
    AC_3("3A"),
    AC_2("2A"),
    AC_1("1A"),
    PANTRY("PC"),
    CHAIR_CAR("CC"),
    EXEC_CHAIR("EC"),
    LADIES("LADY")
}

data class CoachUnit(
    val label: String,
    val type: CoachType,
    val detail: String
)

data class ExpressTrain(
    val id: String,
    val number: String,
    val nameEn: String,
    val nameBn: String,
    val category: String, // Vande Bharat, Rajdhani, Superfast, Mail/Express
    val fromStation: String,
    val fromCode: String,
    val toStation: String,
    val toCode: String,
    val departureTime: String,
    val arrivalTime: String,
    val duration: String,
    val runningDays: List<Boolean>, // Sun..Sat or Mon..Sun -> Mon(0)..Sun(6)
    val platform: String,
    val classes: List<String>,
    val hasPantry: Boolean,
    val stateTags: List<String>,
    val coaches: List<CoachUnit>,
    val stops: List<RouteStop>
)

data class MetroLine(
    val id: String,
    val nameEn: String,
    val nameBn: String,
    val corridorSummary: String,
    val color: Color,
    val firstTrain: String,
    val lastTrain: String,
    val headwayMinutes: String,
    val fareRange: String,
    val interchanges: String,
    val stations: List<String>
)

data class MetroSystem(
    val id: String,
    val cityEn: String,
    val cityBn: String,
    val stateId: String,
    val smartCardNote: String,
    val lines: List<MetroLine>
)

enum class BusOperator(val code: String, val fullName: String) {
    ALL("ALL", "All Operators"),
    WBTC("WBTC", "WBTC (West Bengal)"),
    SBSTC("SBSTC", "SBSTC (South Bengal)"),
    NBSTC("NBSTC", "NBSTC (North Bengal)"),
    OTHER("STATE", "Inter-State RTC")
}

data class GovtBus(
    val id: String,
    val routeCode: String,
    val nameEn: String,
    val nameBn: String,
    val operator: BusOperator,
    val busType: String, // AC Volvo, Non-AC Express, Electric AC
    val departureTimes: String,
    val duration: String,
    val fareInr: String,
    val depot: String,
    val stateId: String,
    val stops: List<RouteStop>
)

data class TotoAutoFare(
    val id: String,
    val routeEn: String,
    val routeBn: String,
    val mode: String, // Toto / Auto
    val sharedFare: String,
    val reserveFare: String,
    val region: String
)

data class FerryRoute(
    val id: String,
    val ghatFrom: String,
    val ghatTo: String,
    val routeBn: String,
    val firstVessel: String,
    val lastVessel: String,
    val frequency: String,
    val fare: String,
    val advisory: String,
    val latitude: Double,
    val longitude: Double
)

data class TravelSpot(
    val id: String,
    val nameEn: String,
    val nameBn: String,
    val district: String,
    val stateId: String,
    val nearestRail: String,
    val bestSeason: String,
    val budgetStayRange: String,
    val highlights: String,
    val latitude: Double,
    val longitude: Double
)

data class HospitalInfo(
    val id: String,
    val nameEn: String,
    val nameBn: String,
    val district: String,
    val stateId: String,
    val emergencyPhone: String,
    val bloodBankStatus: String,
    val address: String,
    val latitude: Double,
    val longitude: Double
)

data class MedicalId(
    val fullName: String = "",
    val bloodGroup: String = "O+",
    val emergencyContactName: String = "",
    val emergencyPhone: String = "",
    val allergies: String = "",
    val medicalNotes: String = ""
)

data class PackingItem(
    val id: String,
    val labelEn: String,
    val labelBn: String
)

data class CommunityPost(
    val id: String,
    val author: String,
    val category: String,
    val message: String,
    val timestamp: String,
    val isUserCreated: Boolean = false
)

enum class TrackerKind(val label: String) {
    LOCAL_TRAIN("Local Train On-Board"),
    EXPRESS_TRAIN("Express Live ETA"),
    GOVT_BUS("Govt Bus Live ETA"),
    FERRY_CROSSING("Ferry Live Crossing")
}

data class ActiveTrackerTarget(
    val id: String,
    val kind: TrackerKind,
    val codeNumber: String,
    val titleEn: String,
    val titleBn: String,
    val subtitle: String,
    val stops: List<RouteStop>
)

data class GpsTelemetry(
    val latitude: Double? = null,
    val longitude: Double? = null,
    val speedKmh: Float = 0f,
    val accuracyMeters: Float = 0f,
    val altitudeMeters: Double = 0.0,
    val hasFix: Boolean = false,
    val isPermissionGranted: Boolean = false,
    val providerLabel: String = "Waiting for GPS"
)
