package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppTab
import com.example.ui.components.LiveOnBoardTrackerSheet
import com.example.ui.components.LiveRunningHighlightBar
import com.example.ui.components.ReservedAdBannerSlot
import com.example.ui.components.TransitHeaderBar
import com.example.ui.components.TwelveTabNavigationBar
import com.example.ui.screens.CabBikeTab
import com.example.ui.screens.CommunityPostsTab
import com.example.ui.screens.ExpressTrainsTab
import com.example.ui.screens.FerryGhatTab
import com.example.ui.screens.GovtBusTab
import com.example.ui.screens.HospitalsBloodTab
import com.example.ui.screens.HotelsSpotsTab
import com.example.ui.screens.LocalTrainsTab
import com.example.ui.screens.MetroRailTab
import com.example.ui.screens.SatelliteMapTab
import com.example.ui.screens.SosMedicalIdTab
import com.example.ui.screens.TripToolsTab
import com.example.ui.theme.IndianTravelTheme
import com.example.viewmodel.TransitViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IndianTravelTrackerApp()
        }
    }
}

@Composable
fun IndianTravelTrackerApp(viewModel: TransitViewModel = viewModel()) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val clockState by viewModel.clockState.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val activeTracker by viewModel.activeTracker.collectAsStateWithLifecycle()
    val gpsTelemetry by viewModel.gpsTelemetry.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val isSyncingLive by viewModel.isSyncingLive.collectAsStateWithLifecycle()
    val weatherAlert by viewModel.weatherAlert.collectAsStateWithLifecycle()
    val weatherLoading by viewModel.weatherLoading.collectAsStateWithLifecycle()
    val liveOsmHotels by viewModel.liveOsmHotels.collectAsStateWithLifecycle()
    val hotelsLoading by viewModel.hotelsLoading.collectAsStateWithLifecycle()
    val liveOsmHospitals by viewModel.liveOsmHospitals.collectAsStateWithLifecycle()
    val liveOsmPharmacies by viewModel.liveOsmPharmacies.collectAsStateWithLifecycle()
    val hospitalsLoading by viewModel.hospitalsLoading.collectAsStateWithLifecycle()
    val mapFocusTarget by viewModel.mapFocusTarget.collectAsStateWithLifecycle()
    val liveOsmAmenities by viewModel.liveOsmAmenities.collectAsStateWithLifecycle()
    val isSirenActive by viewModel.isSirenActive.collectAsStateWithLifecycle()
    val liveTrainBoard by viewModel.liveTrainBoard.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    BackHandler(enabled = activeTracker != null || selectedTab != AppTab.LOCAL_TRAINS) {
        if (activeTracker != null) {
            viewModel.closeTracker()
        } else {
            viewModel.selectTab(AppTab.LOCAL_TRAINS)
        }
    }

    IndianTravelTheme(
        darkTheme = prefs.isDarkMode,
        oledMode = prefs.isOledMode
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                Column {
                    TransitHeaderBar(
                        clockState = clockState,
                        isOnline = isOnline,
                        isDarkMode = prefs.isDarkMode,
                        isOledMode = prefs.isOledMode,
                        selectedState = prefs.selectedState,
                        isSyncingLive = isSyncingLive,
                        lastLiveSyncLabel = prefs.lastLiveSyncLabel,
                        onToggleDarkMode = viewModel::toggleDarkMode,
                        onToggleOledMode = viewModel::toggleOledMode,
                        onSelectState = viewModel::selectState,
                        onLiveSyncClick = viewModel::syncLiveGovtAndRoutes
                    )
                    TwelveTabNavigationBar(
                        selectedTab = selectedTab,
                        onSelectTab = viewModel::selectTab
                    )
                }
            },
            bottomBar = {
                ReservedAdBannerSlot()
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                LiveRunningHighlightBar(
                    snapshot = liveTrainBoard,
                    onTrackLocalTrain = viewModel::openLocalTrainTracker,
                    onTrackExpressTrain = viewModel::openExpressTrainTracker
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                ) {
                Crossfade(
                    targetState = selectedTab,
                    label = "transit_tab_crossfade"
                ) { tab ->
                    when (tab) {
                        AppTab.LOCAL_TRAINS -> LocalTrainsTab(
                            liveTrainBoard = liveTrainBoard,
                            alertTrainIds = prefs.dailyAlertTrainIds,
                            onToggleAlert = viewModel::toggleTrainAlert,
                            onOpenOnBoardTracker = viewModel::openLocalTrainTracker
                        )
                        AppTab.EXPRESS_TRAINS -> ExpressTrainsTab(
                            selectedState = prefs.selectedState,
                            liveTrainBoard = liveTrainBoard,
                            onOpenLiveTracker = viewModel::openExpressTrainTracker
                        )
                        AppTab.METRO_RAIL -> MetroRailTab(
                            selectedState = prefs.selectedState
                        )
                        AppTab.GOVT_BUS -> GovtBusTab(
                            selectedState = prefs.selectedState,
                            onOpenBusTracker = viewModel::openGovtBusTracker,
                            onAnnounceBusStop = { stop -> viewModel.announceStop(stop, isBus = true) }
                        )
                        AppTab.FERRY_GHAT -> FerryGhatTab(
                            isOnline = isOnline,
                            gpsTelemetry = gpsTelemetry,
                            weatherAlert = weatherAlert,
                            weatherLoading = weatherLoading,
                            alertFerryIds = prefs.dailyAlertFerryIds,
                            onRefreshWeather = { viewModel.refreshCoastalWeather() },
                            onToggleFerryAlert = viewModel::toggleFerryAlert,
                            onOpenCrossingTracker = viewModel::openFerryCrossingTracker,
                            onFocusOnSatelliteMap = viewModel::focusLocationOnSatelliteMap
                        )
                        AppTab.CAB_BIKE -> CabBikeTab(
                            gpsTelemetry = gpsTelemetry,
                            safeNightEnabled = prefs.safeNightEnabled,
                            safeNightPhone = prefs.safeNightPhone.ifBlank { prefs.medicalId.emergencyPhone },
                            onSetSafeNight = viewModel::setSafeNightJourney,
                            onRequestGps = viewModel::startGpsTracking
                        )
                        AppTab.HOTELS_SPOTS -> HotelsSpotsTab(
                            selectedState = prefs.selectedState,
                            isOnline = isOnline,
                            liveOsmHotels = liveOsmHotels,
                            isLoadingLive = hotelsLoading,
                            onRefreshLiveHotels = viewModel::refreshNearbyHotelsOsm,
                            onViewOnSatelliteMap = viewModel::focusLocationOnSatelliteMap
                        )
                        AppTab.HOSPITALS_BLOOD -> HospitalsBloodTab(
                            isOnline = isOnline,
                            gpsTelemetry = gpsTelemetry,
                            liveOsmHospitals = liveOsmHospitals,
                            liveOsmPharmacies = liveOsmPharmacies,
                            isLoadingLive = hospitalsLoading,
                            onRequestGps = viewModel::startGpsTracking,
                            onPermissionDenied = viewModel::markGpsPermissionDenied,
                            onFindNearestNow = viewModel::refreshNearbyMedicalOsm,
                            onViewOnSatelliteMap = viewModel::focusLocationOnSatelliteMap
                        )
                        AppTab.SATELLITE_MAP -> SatelliteMapTab(
                            isOnline = isOnline,
                            gpsTelemetry = gpsTelemetry,
                            mapFocusTarget = mapFocusTarget,
                            liveOsmAmenities = liveOsmAmenities,
                            groupRoomId = prefs.groupRoomId,
                            groupUserName = prefs.groupUserName,
                            groupCompanions = prefs.groupCompanions,
                            onRequestGps = viewModel::startGpsTracking,
                            onPermissionDenied = viewModel::markGpsPermissionDenied,
                            onRefreshAmenities = viewModel::refreshNearbyAmenitiesOsm,
                            onJoinOrCreateRoom = viewModel::joinOrCreateGroupRoom,
                            onAddCompanion = viewModel::addGroupCompanion,
                            onRemoveCompanion = viewModel::removeGroupCompanion,
                            onLeaveRoom = viewModel::leaveGroupRoom,
                            onTriggerWakeUpAlarm = viewModel::triggerProximityWakeUpAlarm
                        )
                        AppTab.TRIP_TOOLS -> TripToolsTab(
                            tripExpenses = prefs.tripExpenses,
                            checkedPackingIds = prefs.checkedPackingIds,
                            vaultPin = prefs.vaultPin,
                            vaultPhotos = prefs.vaultPhotos,
                            onAddExpense = viewModel::addTripExpense,
                            onDeleteExpense = viewModel::deleteTripExpense,
                            onClearExpenses = viewModel::clearAllExpenses,
                            onTogglePackingItem = viewModel::togglePackingItem,
                            onSetVaultPin = viewModel::setVaultPin,
                            onAddVaultPhoto = viewModel::addVaultPhoto,
                            onDeleteVaultPhoto = viewModel::deleteVaultPhoto,
                            onResetVault = viewModel::resetVault,
                            onSpeakPhrase = viewModel::speakPhrase
                        )
                        AppTab.SOS_MEDICAL -> SosMedicalIdTab(
                            medicalId = prefs.medicalId,
                            gpsTelemetry = gpsTelemetry,
                            isSirenActive = isSirenActive,
                            onToggleSiren = viewModel::toggleEmergencySiren,
                            onStopSiren = viewModel::stopEmergencySiren,
                            onSaveMedicalId = viewModel::saveMedicalId,
                            onShowMessage = viewModel::showMessage
                        )
                        AppTab.COMMUNITY_POSTS -> CommunityPostsTab(
                            selectedState = prefs.selectedState,
                            gpsTelemetry = gpsTelemetry,
                            savedPosts = prefs.communityPostsV2,
                            onAddPost = viewModel::addCommunityPostV2,
                            onDeletePost = viewModel::deleteCommunityPostV2
                        )
                    }
                }
                }
            }
        }

        // Unified "I Am On Board" Live GPS Progress Tracker & Voice Announcer Sheet
        activeTracker?.let { trackerTarget ->
            LiveOnBoardTrackerSheet(
                target = trackerTarget,
                gpsTelemetry = gpsTelemetry,
                voiceLanguage = prefs.voiceLanguage,
                onSelectVoiceLanguage = viewModel::setVoiceLanguage,
                onRequestStartGps = viewModel::startGpsTracking,
                onMarkPermissionDenied = viewModel::markGpsPermissionDenied,
                onAnnounceStop = viewModel::announceStop,
                onStopVoice = viewModel::stopVoice,
                onDismiss = viewModel::closeTracker
            )
        }
    }
}
