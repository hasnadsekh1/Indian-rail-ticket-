package com.example.data

enum class FerryRegion(val label: String) {
    ALL("All India"),
    WEST_BENGAL("West Bengal"),
    MUMBAI("Mumbai"),
    KERALA("Kerala Water Metro"),
    GOA("Goa"),
    ASSAM("Assam (Majuli)"),
    ANDAMAN("Andaman")
}

data class FerryRouteDetailed(
    val id: String,
    val region: FerryRegion,
    val ghatFrom: String,
    val ghatTo: String,
    val routeBn: String,
    val fareInr: String,
    val crossingDuration: String,
    val firstVessel: String,
    val lastVessel: String,
    val frequency: String,
    val tidalAdvisory: String,
    val stops: List<RouteStop>
)

data class WeatherAlertData(
    val locationLabel: String,
    val temperatureC: Double,
    val humidityPct: Int,
    val windSpeedKmh: Double,
    val windGustsKmh: Double,
    val visibilityKm: Double,
    val conditionText: String,
    val fogAlertLevel: String, // Low, Moderate Morning Fog, Dense Fog Alert
    val coastalWindAlert: String, // Safe, Caution, High Wind Warning
    val isLiveFromApi: Boolean,
    val fetchedAt: String
)

enum class HotelCategory(val label: String) {
    ALL("All"),
    FEATURED("⭐ Featured/Verified"),
    GOVT_IRCTC("Govt Lodge & IRCTC"),
    BUDGET("Private Budget"),
    NIGHT_SHELTER("Night Shelter / Dharmashala"),
    TOURIST_SPOT("Must-Visit Spots")
}

data class StayOrSpotItem(
    val id: String,
    val nameEn: String,
    val nameBn: String,
    val category: HotelCategory,
    val cityRegion: String,
    val stateId: String,
    val tariffRange: String,
    val phone: String,
    val nearestHub: String,
    val highlights: String,
    val latitude: Double,
    val longitude: Double,
    val isLiveOsm: Boolean = false
)

data class HospitalDetail(
    val id: String,
    val nameEn: String,
    val nameBn: String,
    val cityState: String,
    val stateId: String,
    val typeBadge: String, // 24x7 Govt Medical College / Trauma Center / Live OSM
    val emergencyPhone: String,
    val bloodGroupsAvailable: List<String>,
    val bloodBankInfo: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val isLiveOsm: Boolean = false
)

data class PharmacyItem(
    val id: String,
    val nameEn: String,
    val nameBn: String,
    val area: String,
    val hours: String,
    val phone: String,
    val latitude: Double,
    val longitude: Double,
    val isLiveOsm: Boolean = false
)

data class FirstAidTopic(
    val id: String,
    val titleEn: String,
    val titleBn: String,
    val urgencyBadge: String,
    val doStepsBn: List<String>,
    val doStepsEn: List<String>,
    val avoidWarning: String
)

enum class AmenityCategory(val id: String, val label: String, val markerHex: String) {
    ALL("ALL", "All Pins", "#0B3D91"),
    TOILET("TOILET", "Toilets", "#0284C7"),
    WATER("WATER", "Drinking Water", "#06B6D4"),
    CHARGING_WIFI("WIFI", "Charging / RailWire", "#7C3AED"),
    PARKING("PARKING", "Bike/Car Parking", "#475569"),
    CANTEEN("CANTEEN", "Govt Canteens", "#D97706"),
    PETROL_MECHANIC("PETROL", "Petrol / Mechanic", "#EA580C"),
    POLICE_GRP("POLICE", "Police / GRP", "#DC2626")
}

data class MapAmenityPin(
    val id: String,
    val name: String,
    val detail: String,
    val category: AmenityCategory,
    val latitude: Double,
    val longitude: Double,
    val isLiveOsm: Boolean = false
)

data class GroupCompanion(
    val id: String,
    val name: String,
    val statusNote: String,
    val latitude: Double,
    val longitude: Double,
    val updatedAt: String
)

data class MapFocusTarget(
    val label: String,
    val latitude: Double,
    val longitude: Double
)
