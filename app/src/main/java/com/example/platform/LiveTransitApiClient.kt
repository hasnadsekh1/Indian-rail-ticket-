package com.example.platform

import com.example.data.AmenityCategory
import com.example.data.HospitalDetail
import com.example.data.HotelCategory
import com.example.data.MapAmenityPin
import com.example.data.PharmacyItem
import com.example.data.StayOrSpotItem
import com.example.data.WeatherAlertData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object LiveTransitApiClient {

    private fun httpGet(urlStr: String, timeoutMs: Int = 8000): String? {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = timeoutMs
                readTimeout = timeoutMs
                setRequestProperty("User-Agent", "IndianTravelTrackerAndroid/1.0")
            }
            if (conn.responseCode in 200..299) {
                BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
            } else {
                null
            }
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    /**
     * Free Open-Meteo API: live temperature, humidity, wind, gusts & visibility for Ferry/Coastal Alert.
     */
    suspend fun fetchLiveWeather(
        lat: Double,
        lon: Double,
        locationLabel: String
    ): WeatherAlertData? = withContext(Dispatchers.IO) {
        val url = "https://api.open-meteo.com/v1/forecast" +
            "?latitude=$lat&longitude=$lon" +
            "&current=temperature_2m,relative_humidity_2m,wind_speed_10m,wind_gusts_10m,weather_code,visibility" +
            "&timezone=auto"

        val body = httpGet(url) ?: return@withContext null
        try {
            val root = JSONObject(body)
            val current = root.optJSONObject("current") ?: return@withContext null
            val temp = current.optDouble("temperature_2m", 28.0)
            val humidity = current.optInt("relative_humidity_2m", 70)
            val wind = current.optDouble("wind_speed_10m", 12.0)
            val gusts = current.optDouble("wind_gusts_10m", wind + 5.0)
            val visMeters = current.optDouble("visibility", 10000.0)
            val visKm = (visMeters / 1000.0).coerceAtLeast(0.1)
            val code = current.optInt("weather_code", 0)

            val condition = when (code) {
                0 -> "Clear Sky"
                1, 2, 3 -> "Partly Cloudy"
                45, 48 -> "Fog / Mist Detected"
                51, 53, 55, 61, 63, 65 -> "Rain Showers"
                80, 81, 82 -> "Heavy Rain Squalls"
                95, 96, 99 -> "Thunderstorm Warning"
                else -> "Coastal Breeze"
            }

            val fogAlert = when {
                code == 45 || code == 48 || visKm < 1.5 -> "Dense Fog Alert (Low River Visibility)"
                visKm < 4.0 || humidity >= 88 -> "Moderate Morning Fog Risk"
                else -> "Clear Visibility (${String.format(Locale.ENGLISH, "%.1f", visKm)} km)"
            }

            val windAlert = when {
                wind >= 30.0 || gusts >= 42.0 || code >= 95 -> "High Coastal Wind Warning — Check Jetty Suspension"
                wind >= 18.0 || gusts >= 28.0 -> "Moderate River Swell — Caution for Small Boats"
                else -> "Safe Crossing Wind Conditions"
            }

            val stamp = SimpleDateFormat("hh:mm a", Locale.ENGLISH).format(Date())
            WeatherAlertData(
                locationLabel = locationLabel,
                temperatureC = temp,
                humidityPct = humidity,
                windSpeedKmh = wind,
                windGustsKmh = gusts,
                visibilityKm = visKm,
                conditionText = condition,
                fogAlertLevel = fogAlert,
                coastalWindAlert = windAlert,
                isLiveFromApi = true,
                fetchedAt = stamp
            )
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Free OpenStreetMap Overpass API: fetch live nearby Hotels / Guest Houses / Hostels.
     */
    suspend fun fetchNearbyHotelsOsm(lat: Double, lon: Double): List<StayOrSpotItem> = withContext(Dispatchers.IO) {
        val query = "[out:json][timeout:10];node[\"tourism\"~\"hotel|guest_house|hostel\"](around:6000,$lat,$lon);out body 12;"
        val encoded = URLEncoder.encode(query, "UTF-8")
        val body = httpGet("https://overpass-api.de/api/interpreter?data=$encoded", 10000) ?: return@withContext emptyList()
        try {
            val elements = JSONObject(body).optJSONArray("elements") ?: return@withContext emptyList()
            val results = mutableListOf<StayOrSpotItem>()
            for (i in 0 until elements.length()) {
                val obj = elements.optJSONObject(i) ?: continue
                val tags = obj.optJSONObject("tags") ?: continue
                val name = tags.optString("name").ifBlank { continue }
                val nLat = obj.optDouble("lat", lat)
                val nLon = obj.optDouble("lon", lon)
                val phone = tags.optString("phone").ifBlank { tags.optString("contact:phone", "") }
                val tourismType = tags.optString("tourism", "hotel")
                val cat = when (tourismType) {
                    "hostel" -> HotelCategory.NIGHT_SHELTER
                    "guest_house" -> HotelCategory.BUDGET
                    else -> HotelCategory.FEATURED
                }
                results.add(
                    StayOrSpotItem(
                        id = "osm_hotel_${obj.optLong("id", i.toLong())}",
                        nameEn = name,
                        nameBn = "লাইভ ওএসএম লোকেশন",
                        category = cat,
                        cityRegion = "Live Nearby (OSM)",
                        stateId = "LIVE",
                        tariffRange = "Call / Check Desk (Live)",
                        phone = phone.ifBlank { "1363" },
                        nearestHub = "${String.format(Locale.ENGLISH, "%.1f", GeoMath.haversineKm(lat, lon, nLat, nLon))} km from GPS",
                        highlights = "Live OpenStreetMap listing • ${tourismType.replace('_', ' ').replaceFirstChar { it.uppercase() }}",
                        latitude = nLat,
                        longitude = nLon,
                        isLiveOsm = true
                    )
                )
            }
            results
        } catch (_: Exception) {
            emptyList()
        }
    }

    /**
     * Free OpenStreetMap Overpass API: fetch live nearby 24x7 Hospitals & Clinics.
     */
    suspend fun fetchNearbyHospitalsOsm(lat: Double, lon: Double): List<HospitalDetail> = withContext(Dispatchers.IO) {
        val query = "[out:json][timeout:10];node[\"amenity\"=\"hospital\"](around:8000,$lat,$lon);out body 10;"
        val encoded = URLEncoder.encode(query, "UTF-8")
        val body = httpGet("https://overpass-api.de/api/interpreter?data=$encoded", 10000) ?: return@withContext emptyList()
        try {
            val elements = JSONObject(body).optJSONArray("elements") ?: return@withContext emptyList()
            val results = mutableListOf<HospitalDetail>()
            for (i in 0 until elements.length()) {
                val obj = elements.optJSONObject(i) ?: continue
                val tags = obj.optJSONObject("tags") ?: continue
                val name = tags.optString("name").ifBlank { continue }
                val nLat = obj.optDouble("lat", lat)
                val nLon = obj.optDouble("lon", lon)
                val phone = tags.optString("phone").ifBlank { "108" }
                val addr = tags.optString("addr:street").ifBlank { tags.optString("addr:full", "Live GPS Vicinity") }
                results.add(
                    HospitalDetail(
                        id = "osm_hosp_${obj.optLong("id", i.toLong())}",
                        nameEn = name,
                        nameBn = "নিকটবর্তী হাসপাতাল (লাইভ)",
                        cityState = "Live Nearby",
                        stateId = "LIVE",
                        typeBadge = "Live OSM Hospital",
                        emergencyPhone = phone,
                        bloodGroupsAvailable = listOf("A+", "B+", "O+", "AB+", "O-"),
                        bloodBankInfo = "Verify live blood stock via 104 / e-RaktKosh",
                        address = addr,
                        latitude = nLat,
                        longitude = nLon,
                        isLiveOsm = true
                    )
                )
            }
            results
        } catch (_: Exception) {
            emptyList()
        }
    }

    /**
     * Free OpenStreetMap Overpass API: fetch live nearby 24x7 Pharmacies / Medical Stores.
     */
    suspend fun fetchNearbyPharmaciesOsm(lat: Double, lon: Double): List<PharmacyItem> = withContext(Dispatchers.IO) {
        val query = "[out:json][timeout:10];node[\"amenity\"=\"pharmacy\"](around:5000,$lat,$lon);out body 8;"
        val encoded = URLEncoder.encode(query, "UTF-8")
        val body = httpGet("https://overpass-api.de/api/interpreter?data=$encoded", 9000) ?: return@withContext emptyList()
        try {
            val elements = JSONObject(body).optJSONArray("elements") ?: return@withContext emptyList()
            val results = mutableListOf<PharmacyItem>()
            for (i in 0 until elements.length()) {
                val obj = elements.optJSONObject(i) ?: continue
                val tags = obj.optJSONObject("tags") ?: continue
                val name = tags.optString("name").ifBlank { continue }
                val nLat = obj.optDouble("lat", lat)
                val nLon = obj.optDouble("lon", lon)
                results.add(
                    PharmacyItem(
                        id = "osm_pharm_${obj.optLong("id", i.toLong())}",
                        nameEn = name,
                        nameBn = "মেডিক্যাল স্টোর (লাইভ)",
                        area = "${String.format(Locale.ENGLISH, "%.1f", GeoMath.haversineKm(lat, lon, nLat, nLon))} km away",
                        hours = tags.optString("opening_hours", "Open / Verify 24x7"),
                        phone = tags.optString("phone", "104"),
                        latitude = nLat,
                        longitude = nLon,
                        isLiveOsm = true
                    )
                )
            }
            results
        } catch (_: Exception) {
            emptyList()
        }
    }

    /**
     * Free OpenStreetMap Overpass API: fetch nearby Station Amenities (Toilets, Water, Parking, Petrol, Police).
     */
    suspend fun fetchNearbyAmenitiesOsm(
        lat: Double,
        lon: Double,
        category: AmenityCategory
    ): List<MapAmenityPin> = withContext(Dispatchers.IO) {
        val filterExpr = when (category) {
            AmenityCategory.TOILET -> "node[\"amenity\"=\"toilets\"](around:4000,$lat,$lon);"
            AmenityCategory.WATER -> "node[\"amenity\"=\"drinking_water\"](around:4000,$lat,$lon);"
            AmenityCategory.PARKING -> "node[\"amenity\"=\"parking\"](around:4000,$lat,$lon);"
            AmenityCategory.PETROL_MECHANIC -> "node[\"amenity\"=\"fuel\"](around:5000,$lat,$lon);"
            AmenityCategory.POLICE_GRP -> "node[\"amenity\"=\"police\"](around:6000,$lat,$lon);"
            AmenityCategory.CANTEEN -> "node[\"amenity\"~\"fast_food|restaurant|cafe\"](around:3000,$lat,$lon);"
            AmenityCategory.CHARGING_WIFI -> "node[\"internet_access\"](around:4000,$lat,$lon);"
            AmenityCategory.ALL -> "node[\"amenity\"~\"police|fuel|toilets|parking\"](around:4000,$lat,$lon);"
        }
        val query = "[out:json][timeout:8];$filterExpr out body 12;"
        val encoded = URLEncoder.encode(query, "UTF-8")
        val body = httpGet("https://overpass-api.de/api/interpreter?data=$encoded", 9000) ?: return@withContext emptyList()
        try {
            val elements = JSONObject(body).optJSONArray("elements") ?: return@withContext emptyList()
            val results = mutableListOf<MapAmenityPin>()
            for (i in 0 until elements.length()) {
                val obj = elements.optJSONObject(i) ?: continue
                val tags = obj.optJSONObject("tags") ?: continue
                val amenity = tags.optString("amenity", "")
                val resolvedCat = if (category != AmenityCategory.ALL) category else when (amenity) {
                    "toilets" -> AmenityCategory.TOILET
                    "drinking_water" -> AmenityCategory.WATER
                    "parking" -> AmenityCategory.PARKING
                    "fuel" -> AmenityCategory.PETROL_MECHANIC
                    "police" -> AmenityCategory.POLICE_GRP
                    else -> AmenityCategory.CANTEEN
                }
                val name = tags.optString("name").ifBlank { "${resolvedCat.label} (OSM)" }
                val nLat = obj.optDouble("lat", lat)
                val nLon = obj.optDouble("lon", lon)
                results.add(
                    MapAmenityPin(
                        id = "osm_pin_${obj.optLong("id", i.toLong())}",
                        name = name,
                        detail = "Live OSM • ${String.format(Locale.ENGLISH, "%.1f", GeoMath.haversineKm(lat, lon, nLat, nLon))} km away",
                        category = resolvedCat,
                        latitude = nLat,
                        longitude = nLon,
                        isLiveOsm = true
                    )
                )
            }
            results
        } catch (_: Exception) {
            emptyList()
        }
    }
}
