package com.example.platform

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.Uri
import android.os.Bundle
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.widget.Toast
import com.example.data.GpsTelemetry
import com.example.data.RouteStop
import com.example.data.VoiceLanguage
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

class NetworkMonitor(context: Context) {
    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val _isOnline = MutableStateFlow(checkCurrentConnectivity())
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            _isOnline.value = true
        }

        override fun onLost(network: Network) {
            _isOnline.value = checkCurrentConnectivity()
        }

        override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
            _isOnline.value = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }
    }

    init {
        runCatching {
            val request = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            connectivityManager.registerNetworkCallback(request, callback)
        }
    }

    private fun checkCurrentConnectivity(): Boolean {
        return runCatching {
            val active = connectivityManager.activeNetwork ?: return false
            val caps = connectivityManager.getNetworkCapabilities(active) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }.getOrDefault(false)
    }

    fun release() {
        runCatching { connectivityManager.unregisterNetworkCallback(callback) }
    }
}

class VoiceAnnouncer(context: Context) : TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    private var isReady = false

    override fun onInit(status: Int) {
        isReady = (status == TextToSpeech.SUCCESS)
    }

    fun announceStop(
        stop: RouteStop,
        language: VoiceLanguage,
        isBus: Boolean = false
    ) {
        if (!isReady) return
        val engine = tts ?: return
        engine.stop()

        val bnLocale = Locale("bn", "IN")
        val enLocale = Locale("en", "IN")
        val bnAvailable = engine.isLanguageAvailable(bnLocale) >= TextToSpeech.LANG_AVAILABLE

        val stopWordEn = if (isBus) "bus stop" else "station"
        val stopWordBn = if (isBus) "বাস স্টপ" else "স্টেশন"
        val platformText = if (isBus) "" else " Expected ${stop.platformHint}."

        when (language) {
            VoiceLanguage.BENGALI -> {
                if (bnAvailable) {
                    engine.language = bnLocale
                    val msg = "যাত্রী সাধারণের দৃষ্টি আকর্ষণ করছি। পরবর্তী $stopWordBn ${stop.nameBn}।"
                    engine.speak(msg, TextToSpeech.QUEUE_FLUSH, null, "stop_bn")
                } else {
                    engine.language = enLocale
                    val msg = "Next $stopWordEn is ${stop.nameEn}.$platformText"
                    engine.speak(msg, TextToSpeech.QUEUE_FLUSH, null, "stop_en_fb")
                }
            }
            VoiceLanguage.ENGLISH -> {
                engine.language = enLocale
                val msg = "Attention passengers. Next $stopWordEn is ${stop.nameEn}.$platformText"
                engine.speak(msg, TextToSpeech.QUEUE_FLUSH, null, "stop_en")
            }
            VoiceLanguage.BILINGUAL -> {
                if (bnAvailable) {
                    engine.language = bnLocale
                    val msgBn = "পরবর্তী $stopWordBn ${stop.nameBn}।"
                    engine.speak(msgBn, TextToSpeech.QUEUE_FLUSH, null, "stop_bi_bn")
                    engine.language = enLocale
                    val msgEn = "Next $stopWordEn is ${stop.nameEn}.$platformText"
                    engine.speak(msgEn, TextToSpeech.QUEUE_ADD, null, "stop_bi_en")
                } else {
                    engine.language = enLocale
                    val msg = "Next $stopWordEn is ${stop.nameEn}.$platformText"
                    engine.speak(msg, TextToSpeech.QUEUE_FLUSH, null, "stop_bi_en_only")
                }
            }
        }
    }

    fun stopSpeaking() {
        tts?.stop()
    }

    fun announceCustomAlert(bengaliMsg: String, englishMsg: String) {
        if (!isReady) return
        val engine = tts ?: return
        engine.stop()
        val bnLocale = Locale("bn", "IN")
        val enLocale = Locale("en", "IN")
        val bnAvailable = engine.isLanguageAvailable(bnLocale) >= TextToSpeech.LANG_AVAILABLE
        if (bnAvailable) {
            engine.language = bnLocale
            engine.speak(bengaliMsg, TextToSpeech.QUEUE_FLUSH, null, "custom_bn")
            engine.language = enLocale
            engine.speak(englishMsg, TextToSpeech.QUEUE_ADD, null, "custom_en")
        } else {
            engine.language = enLocale
            engine.speak(englishMsg, TextToSpeech.QUEUE_FLUSH, null, "custom_en_only")
        }
    }

    fun speakPhrase(text: String, languageTag: String) {
        if (!isReady) return
        val engine = tts ?: return
        engine.stop()
        val targetLocale = when (languageTag) {
            "hi" -> Locale("hi", "IN")
            "bn" -> Locale("bn", "IN")
            else -> Locale("en", "IN")
        }
        val available = engine.isLanguageAvailable(targetLocale) >= TextToSpeech.LANG_AVAILABLE
        engine.language = if (available) targetLocale else Locale("en", "IN")
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "phrase_$languageTag")
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}

class LiveGpsTracker(private val context: Context) {
    private val fusedClient = LocationServices.getFusedLocationProviderClient(context)
    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    private val _telemetry = MutableStateFlow(GpsTelemetry())
    val telemetry: StateFlow<GpsTelemetry> = _telemetry.asStateFlow()

    private var isListening = false

    private val fusedCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            result.lastLocation?.let { updateFromLocation(it, "GPS Fused") }
        }
    }

    private val legacyListener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            updateFromLocation(location, "GPS Sensor")
        }
        @Deprecated("Deprecated in Android API")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
        override fun onProviderEnabled(provider: String) {}
        override fun onProviderDisabled(provider: String) {}
    }

    private fun updateFromLocation(loc: Location, label: String) {
        val speedKmh = if (loc.hasSpeed()) (loc.speed * 3.6f).coerceAtLeast(0f) else 0f
        _telemetry.value = GpsTelemetry(
            latitude = loc.latitude,
            longitude = loc.longitude,
            speedKmh = speedKmh,
            accuracyMeters = if (loc.hasAccuracy()) loc.accuracy else 0f,
            altitudeMeters = if (loc.hasAltitude()) loc.altitude else 0.0,
            hasFix = true,
            isPermissionGranted = true,
            providerLabel = label
        )
    }

    @SuppressLint("MissingPermission")
    fun startUpdates() {
        if (isListening) return
        isListening = true
        _telemetry.value = _telemetry.value.copy(
            isPermissionGranted = true,
            providerLabel = "Acquiring GPS Fix..."
        )

        runCatching {
            fusedClient.lastLocation.addOnSuccessListener { loc ->
                if (loc != null) updateFromLocation(loc, "GPS Cached")
            }
            val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 3000L)
                .setMinUpdateIntervalMillis(1500L)
                .build()
            fusedClient.requestLocationUpdates(request, fusedCallback, Looper.getMainLooper())
        }

        runCatching {
            if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    3000L,
                    5f,
                    legacyListener,
                    Looper.getMainLooper()
                )
            }
        }
    }

    fun markPermissionDenied() {
        isListening = false
        _telemetry.value = _telemetry.value.copy(
            isPermissionGranted = false,
            providerLabel = "Location Permission Needed"
        )
    }

    fun stopUpdates() {
        if (!isListening) return
        isListening = false
        runCatching { fusedClient.removeLocationUpdates(fusedCallback) }
        runCatching { locationManager.removeUpdates(legacyListener) }
    }
}

object GeoMath {
    fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }

    fun bearingDegrees(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val phi1 = Math.toRadians(lat1)
        val phi2 = Math.toRadians(lat2)
        val dLon = Math.toRadians(lon2 - lon1)
        val y = sin(dLon) * cos(phi2)
        val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(dLon)
        return (Math.toDegrees(atan2(y, x)) + 360.0) % 360.0
    }

    fun findNearestStopIndex(lat: Double, lon: Double, stops: List<RouteStop>): Pair<Int, Double> {
        if (stops.isEmpty()) return 0 to 0.0
        var bestIdx = 0
        var bestDist = Double.MAX_VALUE
        stops.forEachIndexed { idx, stop ->
            val d = haversineKm(lat, lon, stop.latitude, stop.longitude)
            if (d < bestDist) {
                bestDist = d
                bestIdx = idx
            }
        }
        return bestIdx to bestDist
    }
}

object ExternalLinksHelper {
    fun openUrl(context: Context, url: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, "Unable to open link: $url", Toast.LENGTH_SHORT).show()
        }
    }

    fun dialPhone(context: Context, phoneNumber: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phoneNumber")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, "Dialer unavailable for $phoneNumber", Toast.LENGTH_SHORT).show()
        }
    }

    fun shareWhatsApp(context: Context, phoneRaw: String, message: String) {
        val digits = phoneRaw.filter { it.isDigit() }
        val encoded = Uri.encode(message)
        val waUrl = if (digits.isNotBlank()) {
            val withCountry = if (digits.length == 10) "91$digits" else digits
            "https://wa.me/$withCountry?text=$encoded"
        } else {
            "https://wa.me/?text=$encoded"
        }
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(waUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure {
            sharePlainText(context, message)
        }
    }

    fun sharePlainText(context: Context, message: String) {
        runCatching {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(sendIntent, "Share Live Location").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        }.onFailure {
            Toast.makeText(context, "Share unavailable", Toast.LENGTH_SHORT).show()
        }
    }

    fun playProximityAlarmBeep() {
        runCatching {
            val toneGen = android.media.ToneGenerator(android.media.AudioManager.STREAM_ALARM, 90)
            toneGen.startTone(android.media.ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 800)
        }
    }

    fun openMapsSatellite(context: Context, lat: Double, lon: Double, label: String) {
        val encoded = Uri.encode(label)
        val url = "https://maps.google.com/?t=k&q=$lat,$lon($encoded)"
        openUrl(context, url)
    }

    fun openMapsSearch(context: Context, query: String, lat: Double? = null, lon: Double? = null) {
        val encoded = Uri.encode(query)
        val url = if (lat != null && lon != null) {
            "https://maps.google.com/?t=k&q=$encoded&ll=$lat,$lon"
        } else {
            "https://maps.google.com/?t=k&q=$encoded"
        }
        openUrl(context, url)
    }
}
