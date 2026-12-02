package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActiveTrackerTarget
import com.example.data.AmenityCategory
import com.example.data.AppTab
import com.example.data.CommunityCategory
import com.example.data.CommunityPostV2
import com.example.data.CrowdLevel
import com.example.data.ExpenseCategory
import com.example.data.ExpressTrain
import com.example.data.FerryRouteDetailed
import com.example.data.GovtBus
import com.example.data.GpsTelemetry
import com.example.data.GroupCompanion
import com.example.data.HospitalDetail
import com.example.data.IndianState
import com.example.data.LiveTrainBoardSnapshot
import com.example.data.LiveTrainStatusEngine
import com.example.data.LocalTrain
import com.example.data.MapAmenityPin
import com.example.data.MapFocusTarget
import com.example.data.MedicalId
import com.example.data.OfflinePreferencesRepository
import com.example.data.OfflineUserPreferences
import com.example.data.PharmacyItem
import com.example.data.RouteStop
import com.example.data.StayOrSpotItem
import com.example.data.TrackerKind
import com.example.data.TripExpense
import com.example.data.VaultPhotoItem
import com.example.data.VoiceLanguage
import com.example.data.WeatherAlertData
import com.example.platform.EmergencySirenPlayer
import com.example.platform.ExternalLinksHelper
import com.example.platform.LiveGpsTracker
import com.example.platform.LiveTransitApiClient
import com.example.platform.NetworkMonitor
import com.example.platform.PhotoStorageHelper
import com.example.platform.VoiceAnnouncer
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ClockState(
    val timeText: String = "00:00:00",
    val dateText: String = ""
)

class TransitViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = OfflinePreferencesRepository(application)
    private val networkMonitor = NetworkMonitor(application)
    private val gpsTracker = LiveGpsTracker(application)
    private val voiceAnnouncer = VoiceAnnouncer(application)
    private val sirenPlayer = EmergencySirenPlayer()

    val preferences: StateFlow<OfflineUserPreferences> = prefsRepo.preferencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = OfflineUserPreferences()
    )

    val isOnline: StateFlow<Boolean> = networkMonitor.isOnline
    val gpsTelemetry: StateFlow<GpsTelemetry> = gpsTracker.telemetry

    private val _selectedTab = MutableStateFlow(AppTab.LOCAL_TRAINS)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _clockState = MutableStateFlow(currentClockState())
    val clockState: StateFlow<ClockState> = _clockState.asStateFlow()

    private val _activeTracker = MutableStateFlow<ActiveTrackerTarget?>(null)
    val activeTracker: StateFlow<ActiveTrackerTarget?> = _activeTracker.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    // Live Sync state (Header "Live Govt & Route Sync" button)
    private val _isSyncingLive = MutableStateFlow(false)
    val isSyncingLive: StateFlow<Boolean> = _isSyncingLive.asStateFlow()

    // Tab 5: Live Weather & Coastal Wind Alert
    private val _weatherAlert = MutableStateFlow<WeatherAlertData?>(null)
    val weatherAlert: StateFlow<WeatherAlertData?> = _weatherAlert.asStateFlow()

    private val _weatherLoading = MutableStateFlow(false)
    val weatherLoading: StateFlow<Boolean> = _weatherLoading.asStateFlow()

    // Tab 7: Live OSM Nearby Hotels
    private val _liveOsmHotels = MutableStateFlow<List<StayOrSpotItem>>(emptyList())
    val liveOsmHotels: StateFlow<List<StayOrSpotItem>> = _liveOsmHotels.asStateFlow()

    private val _hotelsLoading = MutableStateFlow(false)
    val hotelsLoading: StateFlow<Boolean> = _hotelsLoading.asStateFlow()

    // Tab 8: Live OSM Nearby Hospitals & Pharmacies
    private val _liveOsmHospitals = MutableStateFlow<List<HospitalDetail>>(emptyList())
    val liveOsmHospitals: StateFlow<List<HospitalDetail>> = _liveOsmHospitals.asStateFlow()

    private val _liveOsmPharmacies = MutableStateFlow<List<PharmacyItem>>(emptyList())
    val liveOsmPharmacies: StateFlow<List<PharmacyItem>> = _liveOsmPharmacies.asStateFlow()

    private val _hospitalsLoading = MutableStateFlow(false)
    val hospitalsLoading: StateFlow<Boolean> = _hospitalsLoading.asStateFlow()

    // Tab 9: Satellite Map Focus & Live Amenities
    private val _mapFocusTarget = MutableStateFlow<MapFocusTarget?>(null)
    val mapFocusTarget: StateFlow<MapFocusTarget?> = _mapFocusTarget.asStateFlow()

    private val _liveOsmAmenities = MutableStateFlow<List<MapAmenityPin>>(emptyList())
    val liveOsmAmenities: StateFlow<List<MapAmenityPin>> = _liveOsmAmenities.asStateFlow()

    // Tab 11: Emergency Siren Active State
    private val _isSirenActive = MutableStateFlow(false)
    val isSirenActive: StateFlow<Boolean> = _isSirenActive.asStateFlow()

    // Real-Time Live Running Train Priority & Auto-Sorting Board (auto-updates every 30s)
    private val _liveTrainBoard = MutableStateFlow(LiveTrainStatusEngine.computeSnapshot())
    val liveTrainBoard: StateFlow<LiveTrainBoardSnapshot> = _liveTrainBoard.asStateFlow()

    init {
        viewModelScope.launch {
            while (true) {
                _clockState.value = currentClockState()
                delay(1000L)
            }
        }
        viewModelScope.launch {
            while (true) {
                _liveTrainBoard.value = LiveTrainStatusEngine.computeSnapshot()
                delay(30_000L)
            }
        }
    }

    private fun currentClockState(): ClockState {
        val now = Date()
        val timeFmt = SimpleDateFormat("hh:mm:ss a", Locale.ENGLISH)
        val dateFmt = SimpleDateFormat("EEE, dd MMM yyyy", Locale.ENGLISH)
        return ClockState(timeText = timeFmt.format(now), dateText = dateFmt.format(now))
    }

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun focusLocationOnSatelliteMap(label: String, lat: Double, lon: Double) {
        _mapFocusTarget.value = MapFocusTarget(label = label, latitude = lat, longitude = lon)
        _selectedTab.value = AppTab.SATELLITE_MAP
    }

    /**
     * Header "Live Govt & Route Sync": Network-first refresh of Open-Meteo & OpenStreetMap feeds
     * with automatic offline fallback cache preservation.
     */
    fun syncLiveGovtAndRoutes() {
        _liveTrainBoard.value = LiveTrainStatusEngine.computeSnapshot()
        if (_isSyncingLive.value) return
        if (!isOnline.value) {
            _snackbarMessage.value = "Offline Mode: Live train positions refreshed & local cache active (${preferences.value.lastLiveSyncLabel})"
            return
        }
        viewModelScope.launch {
            _isSyncingLive.value = true
            val lat = gpsTelemetry.value.latitude ?: 22.5656
            val lon = gpsTelemetry.value.longitude ?: 88.3705
            val weatherDef = async { LiveTransitApiClient.fetchLiveWeather(lat, lon, if (gpsTelemetry.value.hasFix) "Live GPS Zone" else "Kolkata / Coastal WB") }
            val hotelsDef = async { LiveTransitApiClient.fetchNearbyHotelsOsm(lat, lon) }
            val hospDef = async { LiveTransitApiClient.fetchNearbyHospitalsOsm(lat, lon) }
            val pharmDef = async { LiveTransitApiClient.fetchNearbyPharmaciesOsm(lat, lon) }
            val amenDef = async { LiveTransitApiClient.fetchNearbyAmenitiesOsm(lat, lon, AmenityCategory.ALL) }

            weatherDef.await()?.let { _weatherAlert.value = it }
            val hList = hotelsDef.await()
            if (hList.isNotEmpty()) _liveOsmHotels.value = hList
            val hospList = hospDef.await()
            if (hospList.isNotEmpty()) _liveOsmHospitals.value = hospList
            val pList = pharmDef.await()
            if (pList.isNotEmpty()) _liveOsmPharmacies.value = pList
            val aList = amenDef.await()
            if (aList.isNotEmpty()) _liveOsmAmenities.value = aList

            val stamp = SimpleDateFormat("hh:mm a", Locale.ENGLISH).format(Date())
            prefsRepo.setLastLiveSyncLabel("Synced $stamp")
            _isSyncingLive.value = false
            _snackbarMessage.value = "Live Sync Complete ($stamp): Open-Meteo Weather, OSM Hotels, Hospitals & Routes updated!"
        }
    }

    fun toggleDarkMode() {
        viewModelScope.launch {
            val current = preferences.value
            if (current.isOledMode) {
                prefsRepo.setOledMode(false)
                prefsRepo.setDarkMode(false)
            } else {
                prefsRepo.setDarkMode(!current.isDarkMode)
            }
        }
    }

    fun toggleOledMode() {
        viewModelScope.launch {
            val next = !preferences.value.isOledMode
            prefsRepo.setOledMode(next)
            _snackbarMessage.value = if (next) {
                "Ultra Low-Battery OLED Mode ON (Pure Black #000000)"
            } else {
                "Ultra Low-Battery OLED Mode OFF"
            }
        }
    }

    fun selectState(state: IndianState) {
        viewModelScope.launch {
            prefsRepo.setSelectedState(state)
            _snackbarMessage.value = "Switched region to ${state.displayLabel}"
        }
    }

    fun toggleTrainAlert(train: LocalTrain) {
        viewModelScope.launch {
            val active = prefsRepo.toggleTrainAlert(train.id)
            _snackbarMessage.value = if (active) {
                "Daily Alert set for ${train.number} ${train.nameEn} (${train.departureTime})"
            } else {
                "Daily Alert removed for ${train.number}"
            }
        }
    }

    fun toggleFerryAlert(ferry: FerryRouteDetailed) {
        viewModelScope.launch {
            val active = prefsRepo.toggleFerryAlert(ferry.id)
            _snackbarMessage.value = if (active) {
                "Daily Ferry Alert ON for ${ferry.ghatFrom} ↔ ${ferry.ghatTo}"
            } else {
                "Daily Ferry Alert removed"
            }
        }
    }

    fun setVoiceLanguage(language: VoiceLanguage) {
        viewModelScope.launch { prefsRepo.setVoiceLanguage(language) }
    }

    fun openLocalTrainTracker(train: LocalTrain) {
        _activeTracker.value = ActiveTrackerTarget(
            id = train.id, kind = TrackerKind.LOCAL_TRAIN, codeNumber = train.number,
            titleEn = train.nameEn, titleBn = train.nameBn,
            subtitle = "${train.coaches} • ${train.platform} • Dep ${train.departureTime}", stops = train.stops
        )
    }

    fun openExpressTrainTracker(train: ExpressTrain) {
        _activeTracker.value = ActiveTrackerTarget(
            id = train.id, kind = TrackerKind.EXPRESS_TRAIN, codeNumber = train.number,
            titleEn = train.nameEn, titleBn = train.nameBn,
            subtitle = "${train.category} • ${train.fromCode} → ${train.toCode} • ${train.duration}", stops = train.stops
        )
    }

    fun openGovtBusTracker(bus: GovtBus) {
        _activeTracker.value = ActiveTrackerTarget(
            id = bus.id, kind = TrackerKind.GOVT_BUS, codeNumber = bus.routeCode,
            titleEn = bus.nameEn, titleBn = bus.nameBn,
            subtitle = "${bus.operator.code} • ${bus.busType} • ${bus.fareInr}", stops = bus.stops
        )
    }

    fun openFerryCrossingTracker(ferry: FerryRouteDetailed) {
        _activeTracker.value = ActiveTrackerTarget(
            id = ferry.id, kind = TrackerKind.FERRY_CROSSING, codeNumber = ferry.region.label.take(8).uppercase(),
            titleEn = "${ferry.ghatFrom} → ${ferry.ghatTo}", titleBn = ferry.routeBn,
            subtitle = "${ferry.fareInr} • ${ferry.crossingDuration} • ${ferry.frequency}", stops = ferry.stops
        )
    }

    fun closeTracker() {
        voiceAnnouncer.stopSpeaking()
        _activeTracker.value = null
    }

    fun startGpsTracking() = gpsTracker.startUpdates()
    fun markGpsPermissionDenied() = gpsTracker.markPermissionDenied()

    fun announceStop(stop: RouteStop, isBus: Boolean = false) {
        voiceAnnouncer.announceStop(stop, preferences.value.voiceLanguage, isBus)
    }

    fun speakPhrase(text: String, languageTag: String) {
        voiceAnnouncer.speakPhrase(text, languageTag)
    }

    fun triggerProximityWakeUpAlarm(destinationName: String) {
        ExternalLinksHelper.playProximityAlarmBeep()
        voiceAnnouncer.announceCustomAlert(
            bengaliMsg = "সতর্কতা! আপনার গন্তব্য $destinationName আর ২ কিলোমিটারের মধ্যে। দয়া করে নামার প্রস্তুতি নিন।",
            englishMsg = "Wake up alert! You are within 2 kilometers of $destinationName. Please prepare to alight."
        )
        _snackbarMessage.value = "WAKE-UP ALARM: Within 2 km of $destinationName!"
    }

    fun stopVoice() = voiceAnnouncer.stopSpeaking()

    fun toggleEmergencySiren() {
        val next = !_isSirenActive.value
        _isSirenActive.value = next
        if (next) {
            sirenPlayer.start(viewModelScope)
            _snackbarMessage.value = "SOS Emergency Siren ACTIVE — Tap again to silence"
        } else {
            sirenPlayer.stop()
        }
    }

    fun stopEmergencySiren() {
        _isSirenActive.value = false
        sirenPlayer.stop()
    }

    fun refreshCoastalWeather(lat: Double? = null, lon: Double? = null, label: String? = null) {
        if (!isOnline.value) return
        viewModelScope.launch {
            _weatherLoading.value = true
            val targetLat = lat ?: gpsTelemetry.value.latitude ?: 21.8763
            val targetLon = lon ?: gpsTelemetry.value.longitude ?: 88.1852
            val targetLabel = label ?: if (gpsTelemetry.value.hasFix) "Live GPS Coastal Zone" else "Kakdwip / Namkhana Estuary"
            LiveTransitApiClient.fetchLiveWeather(targetLat, targetLon, targetLabel)?.let { _weatherAlert.value = it }
            _weatherLoading.value = false
        }
    }

    fun setSafeNightJourney(enabled: Boolean, phone: String? = null) {
        viewModelScope.launch {
            prefsRepo.setSafeNightJourney(enabled, phone)
            _snackbarMessage.value = if (enabled) {
                "Safe Night Journey ON: 10-min WhatsApp live location reminder active"
            } else {
                "Safe Night Journey turned OFF"
            }
        }
    }

    fun refreshNearbyHotelsOsm() {
        if (!isOnline.value) return
        viewModelScope.launch {
            _hotelsLoading.value = true
            val lat = gpsTelemetry.value.latitude ?: 22.5656
            val lon = gpsTelemetry.value.longitude ?: 88.3705
            _liveOsmHotels.value = LiveTransitApiClient.fetchNearbyHotelsOsm(lat, lon)
            _hotelsLoading.value = false
        }
    }

    fun refreshNearbyMedicalOsm() {
        if (!isOnline.value) return
        viewModelScope.launch {
            _hospitalsLoading.value = true
            val lat = gpsTelemetry.value.latitude ?: 22.5656
            val lon = gpsTelemetry.value.longitude ?: 88.3705
            _liveOsmHospitals.value = LiveTransitApiClient.fetchNearbyHospitalsOsm(lat, lon)
            _liveOsmPharmacies.value = LiveTransitApiClient.fetchNearbyPharmaciesOsm(lat, lon)
            _hospitalsLoading.value = false
        }
    }

    fun refreshNearbyAmenitiesOsm(category: AmenityCategory) {
        if (!isOnline.value) return
        viewModelScope.launch {
            val lat = _mapFocusTarget.value?.latitude ?: gpsTelemetry.value.latitude ?: 22.5656
            val lon = _mapFocusTarget.value?.longitude ?: gpsTelemetry.value.longitude ?: 88.3705
            val pins = LiveTransitApiClient.fetchNearbyAmenitiesOsm(lat, lon, category)
            if (pins.isNotEmpty()) _liveOsmAmenities.value = pins
        }
    }

    fun joinOrCreateGroupRoom(roomId: String, userName: String) {
        val cleanRoom = roomId.trim().uppercase().ifBlank { "GRP-${(1000..9999).random()}" }
        val cleanName = userName.trim().ifBlank { "Traveler" }
        viewModelScope.launch {
            prefsRepo.setGroupRoom(cleanRoom, cleanName)
            _snackbarMessage.value = "Group Radar Room $cleanRoom active"
        }
    }

    fun addGroupCompanion(name: String, note: String, lat: Double, lon: Double) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val stamp = SimpleDateFormat("hh:mm a", Locale.ENGLISH).format(Date())
            prefsRepo.addGroupCompanion(
                GroupCompanion(System.currentTimeMillis().toString(), name.trim(), note.ifBlank { "On route" }, lat, lon, stamp)
            )
            _snackbarMessage.value = "Companion $name pinned on Group Radar"
        }
    }

    fun removeGroupCompanion(companionId: String) {
        viewModelScope.launch { prefsRepo.removeGroupCompanion(companionId) }
    }

    fun leaveGroupRoom() {
        viewModelScope.launch {
            prefsRepo.clearGroupRoom()
            _snackbarMessage.value = "Left Group Radar Room"
        }
    }

    // Tab 10: Trip Expenses & PIN Photo Vault
    fun addTripExpense(category: ExpenseCategory, amount: Double, note: String) {
        if (amount <= 0.0) return
        viewModelScope.launch {
            val stamp = SimpleDateFormat("dd MMM, hh:mm a", Locale.ENGLISH).format(Date())
            prefsRepo.addTripExpense(
                TripExpense(System.currentTimeMillis().toString(), category, amount, note.ifBlank { category.label }, stamp)
            )
            _snackbarMessage.value = "Added ₹${amount.toInt()} (${category.label}) offline"
        }
    }

    fun deleteTripExpense(expenseId: String) {
        viewModelScope.launch { prefsRepo.deleteTripExpense(expenseId) }
    }

    fun clearAllExpenses() {
        viewModelScope.launch {
            prefsRepo.clearAllExpenses()
            _snackbarMessage.value = "Trip expenses cleared"
        }
    }

    fun setVaultPin(pin: String) {
        if (pin.length != 4 || !pin.all { it.isDigit() }) return
        viewModelScope.launch {
            prefsRepo.setVaultPin(pin)
            _snackbarMessage.value = "4-Digit Ticket & ID Vault PIN saved offline"
        }
    }

    fun addVaultPhoto(title: String, filePath: String) {
        viewModelScope.launch {
            val stamp = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(Date())
            prefsRepo.addVaultPhoto(
                VaultPhotoItem(System.currentTimeMillis().toString(), title.ifBlank { "Ticket / ID Document" }, filePath, stamp)
            )
            _snackbarMessage.value = "Document saved offline in PIN Vault"
        }
    }

    fun deleteVaultPhoto(photo: VaultPhotoItem) {
        viewModelScope.launch {
            PhotoStorageHelper.deletePhotoFile(photo.filePath)
            prefsRepo.deleteVaultPhoto(photo.id)
        }
    }

    fun resetVault() {
        viewModelScope.launch {
            preferences.value.vaultPhotos.forEach { PhotoStorageHelper.deletePhotoFile(it.filePath) }
            prefsRepo.resetVault()
            _snackbarMessage.value = "Vault PIN & local documents reset"
        }
    }

    fun saveMedicalId(medicalId: MedicalId) {
        viewModelScope.launch {
            prefsRepo.saveMedicalId(medicalId)
            _snackbarMessage.value = "Emergency Medical ID saved offline"
        }
    }

    fun togglePackingItem(itemId: String) {
        viewModelScope.launch { prefsRepo.togglePackingItem(itemId) }
    }

    // Tab 12: Community Help Feed V2
    fun addCommunityPostV2(
        author: String,
        category: CommunityCategory,
        crowdLevel: CrowdLevel,
        message: String,
        photoPath: String?,
        gpsLabel: String
    ) {
        if (message.isBlank() && photoPath == null) return
        viewModelScope.launch {
            val stamp = SimpleDateFormat("dd MMM, hh:mm a", Locale.ENGLISH).format(Date())
            val post = CommunityPostV2(
                id = System.currentTimeMillis().toString(),
                author = author.ifBlank { "Traveler" },
                category = category,
                crowdLevel = crowdLevel,
                message = message.trim().ifBlank { "Photo report submitted" },
                photoPath = photoPath,
                gpsLabel = gpsLabel,
                timestamp = stamp,
                isUserCreated = true
            )
            prefsRepo.addCommunityPostV2(post)
            _snackbarMessage.value = "Community update saved offline!"
        }
    }

    fun deleteCommunityPostV2(post: CommunityPostV2) {
        viewModelScope.launch {
            PhotoStorageHelper.deletePhotoFile(post.photoPath)
            prefsRepo.deleteCommunityPostV2(post.id)
        }
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    override fun onCleared() {
        super.onCleared()
        sirenPlayer.stop()
        networkMonitor.release()
        gpsTracker.stopUpdates()
        voiceAnnouncer.shutdown()
    }
}
