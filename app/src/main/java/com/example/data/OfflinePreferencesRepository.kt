package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.transitDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "indian_travel_tracker_offline"
)

data class OfflineUserPreferences(
    val isDarkMode: Boolean = false,
    val isOledMode: Boolean = false,
    val selectedState: IndianState = IndianState.WEST_BENGAL,
    val dailyAlertTrainIds: Set<String> = emptySet(),
    val dailyAlertFerryIds: Set<String> = emptySet(),
    val voiceLanguage: VoiceLanguage = VoiceLanguage.BILINGUAL,
    val safeNightEnabled: Boolean = false,
    val safeNightPhone: String = "",
    val groupRoomId: String = "",
    val groupUserName: String = "",
    val groupCompanions: List<GroupCompanion> = emptyList(),
    val medicalId: MedicalId = MedicalId(),
    val checkedPackingIds: Set<String> = setOf("pack_charger", "pack_id"),
    val tripExpenses: List<TripExpense> = emptyList(),
    val vaultPin: String = "",
    val vaultPhotos: List<VaultPhotoItem> = emptyList(),
    val communityPostsV2: List<CommunityPostV2> = emptyList(),
    val lastLiveSyncLabel: String = "Offline Ready"
)

class OfflinePreferencesRepository(private val context: Context) {

    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val OLED_MODE = booleanPreferencesKey("oled_mode")
        val SELECTED_STATE = stringPreferencesKey("selected_state")
        val ALERT_TRAIN_IDS = stringSetPreferencesKey("alert_train_ids")
        val ALERT_FERRY_IDS = stringSetPreferencesKey("alert_ferry_ids")
        val VOICE_LANG = stringPreferencesKey("voice_lang")
        val SAFE_NIGHT_ENABLED = booleanPreferencesKey("safe_night_enabled")
        val SAFE_NIGHT_PHONE = stringPreferencesKey("safe_night_phone")
        val GROUP_ROOM_ID = stringPreferencesKey("group_room_id")
        val GROUP_USER_NAME = stringPreferencesKey("group_user_name")
        val GROUP_COMPANIONS = stringSetPreferencesKey("group_companions")
        val MED_NAME = stringPreferencesKey("med_name")
        val MED_BLOOD = stringPreferencesKey("med_blood")
        val MED_CONTACT_NAME = stringPreferencesKey("med_contact_name")
        val MED_CONTACT_PHONE = stringPreferencesKey("med_contact_phone")
        val MED_ALLERGIES = stringPreferencesKey("med_allergies")
        val MED_NOTES = stringPreferencesKey("med_notes")
        val PACKING_CHECKED = stringSetPreferencesKey("packing_checked_v2")
        val TRIP_EXPENSES = stringSetPreferencesKey("trip_expenses")
        val VAULT_PIN = stringPreferencesKey("vault_pin")
        val VAULT_PHOTOS = stringSetPreferencesKey("vault_photos")
        val COMMUNITY_POSTS_V2 = stringSetPreferencesKey("community_posts_v2")
        val LAST_LIVE_SYNC = stringPreferencesKey("last_live_sync")
    }

    val preferencesFlow: Flow<OfflineUserPreferences> = context.transitDataStore.data.map { prefs ->
        val stateId = prefs[Keys.SELECTED_STATE] ?: IndianState.WEST_BENGAL.id
        val state = IndianState.entries.firstOrNull { it.id == stateId } ?: IndianState.WEST_BENGAL
        val voiceCode = prefs[Keys.VOICE_LANG] ?: VoiceLanguage.BILINGUAL.code
        val voice = VoiceLanguage.entries.firstOrNull { it.code == voiceCode } ?: VoiceLanguage.BILINGUAL

        val parsedCompanions = (prefs[Keys.GROUP_COMPANIONS] ?: emptySet()).mapNotNull { encoded ->
            val parts = encoded.split("|||")
            if (parts.size >= 6) {
                val lat = parts[3].toDoubleOrNull() ?: return@mapNotNull null
                val lon = parts[4].toDoubleOrNull() ?: return@mapNotNull null
                GroupCompanion(parts[0], parts[1], parts[2], lat, lon, parts[5])
            } else null
        }.sortedByDescending { it.id }

        val parsedExpenses = (prefs[Keys.TRIP_EXPENSES] ?: emptySet()).mapNotNull { encoded ->
            val parts = encoded.split("|||")
            if (parts.size >= 5) {
                val cat = ExpenseCategory.entries.firstOrNull { it.name == parts[1] } ?: ExpenseCategory.TRAIN
                val amt = parts[2].toDoubleOrNull() ?: return@mapNotNull null
                TripExpense(parts[0], cat, amt, parts[3], parts[4])
            } else null
        }.sortedByDescending { it.id }

        val parsedVaultPhotos = (prefs[Keys.VAULT_PHOTOS] ?: emptySet()).mapNotNull { encoded ->
            val parts = encoded.split("|||")
            if (parts.size >= 4) {
                VaultPhotoItem(parts[0], parts[1], parts[2], parts[3])
            } else null
        }.sortedByDescending { it.id }

        val parsedPostsV2 = (prefs[Keys.COMMUNITY_POSTS_V2] ?: emptySet()).mapNotNull { encoded ->
            val parts = encoded.split("|||")
            if (parts.size >= 8) {
                val cat = CommunityCategory.entries.firstOrNull { it.name == parts[2] } ?: CommunityCategory.CROWD_JAM
                val crowd = CrowdLevel.entries.firstOrNull { it.id == parts[3] } ?: CrowdLevel.NONE
                CommunityPostV2(
                    id = parts[0],
                    author = parts[1],
                    category = cat,
                    crowdLevel = crowd,
                    message = parts[4],
                    photoPath = parts[5].ifBlank { null },
                    gpsLabel = parts[6],
                    timestamp = parts[7],
                    isUserCreated = true
                )
            } else null
        }.sortedByDescending { it.id }

        OfflineUserPreferences(
            isDarkMode = prefs[Keys.DARK_MODE] ?: false,
            isOledMode = prefs[Keys.OLED_MODE] ?: false,
            selectedState = state,
            dailyAlertTrainIds = prefs[Keys.ALERT_TRAIN_IDS] ?: emptySet(),
            dailyAlertFerryIds = prefs[Keys.ALERT_FERRY_IDS] ?: emptySet(),
            voiceLanguage = voice,
            safeNightEnabled = prefs[Keys.SAFE_NIGHT_ENABLED] ?: false,
            safeNightPhone = prefs[Keys.SAFE_NIGHT_PHONE] ?: "",
            groupRoomId = prefs[Keys.GROUP_ROOM_ID] ?: "",
            groupUserName = prefs[Keys.GROUP_USER_NAME] ?: "",
            groupCompanions = parsedCompanions,
            medicalId = MedicalId(
                fullName = prefs[Keys.MED_NAME] ?: "",
                bloodGroup = prefs[Keys.MED_BLOOD] ?: "O+",
                emergencyContactName = prefs[Keys.MED_CONTACT_NAME] ?: "",
                emergencyPhone = prefs[Keys.MED_CONTACT_PHONE] ?: "",
                allergies = prefs[Keys.MED_ALLERGIES] ?: "",
                medicalNotes = prefs[Keys.MED_NOTES] ?: ""
            ),
            checkedPackingIds = prefs[Keys.PACKING_CHECKED] ?: setOf("pack_charger", "pack_id"),
            tripExpenses = parsedExpenses,
            vaultPin = prefs[Keys.VAULT_PIN] ?: "",
            vaultPhotos = parsedVaultPhotos,
            communityPostsV2 = parsedPostsV2,
            lastLiveSyncLabel = prefs[Keys.LAST_LIVE_SYNC] ?: "Offline Ready"
        )
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.transitDataStore.edit { prefs ->
            prefs[Keys.DARK_MODE] = enabled
            if (enabled && (prefs[Keys.OLED_MODE] == true)) {
                prefs[Keys.OLED_MODE] = false
            }
        }
    }

    suspend fun setOledMode(enabled: Boolean) {
        context.transitDataStore.edit { prefs ->
            prefs[Keys.OLED_MODE] = enabled
            if (enabled) prefs[Keys.DARK_MODE] = true
        }
    }

    suspend fun setSelectedState(state: IndianState) {
        context.transitDataStore.edit { prefs -> prefs[Keys.SELECTED_STATE] = state.id }
    }

    suspend fun toggleTrainAlert(trainId: String): Boolean {
        var isNowActive = false
        context.transitDataStore.edit { prefs ->
            val current = prefs[Keys.ALERT_TRAIN_IDS]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(trainId)) {
                current.remove(trainId); isNowActive = false
            } else {
                current.add(trainId); isNowActive = true
            }
            prefs[Keys.ALERT_TRAIN_IDS] = current
        }
        return isNowActive
    }

    suspend fun toggleFerryAlert(ferryId: String): Boolean {
        var isNowActive = false
        context.transitDataStore.edit { prefs ->
            val current = prefs[Keys.ALERT_FERRY_IDS]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(ferryId)) {
                current.remove(ferryId); isNowActive = false
            } else {
                current.add(ferryId); isNowActive = true
            }
            prefs[Keys.ALERT_FERRY_IDS] = current
        }
        return isNowActive
    }

    suspend fun setVoiceLanguage(language: VoiceLanguage) {
        context.transitDataStore.edit { prefs -> prefs[Keys.VOICE_LANG] = language.code }
    }

    suspend fun setSafeNightJourney(enabled: Boolean, phone: String? = null) {
        context.transitDataStore.edit { prefs ->
            prefs[Keys.SAFE_NIGHT_ENABLED] = enabled
            if (phone != null) prefs[Keys.SAFE_NIGHT_PHONE] = phone
        }
    }

    suspend fun setGroupRoom(roomId: String, userName: String) {
        context.transitDataStore.edit { prefs ->
            prefs[Keys.GROUP_ROOM_ID] = roomId
            prefs[Keys.GROUP_USER_NAME] = userName
        }
    }

    suspend fun addGroupCompanion(companion: GroupCompanion) {
        val encoded = "${companion.id}|||${companion.name.replace("|||", " ")}|||${companion.statusNote.replace("|||", " ")}|||${companion.latitude}|||${companion.longitude}|||${companion.updatedAt}"
        context.transitDataStore.edit { prefs ->
            val current = prefs[Keys.GROUP_COMPANIONS]?.toMutableSet() ?: mutableSetOf()
            current.add(encoded)
            prefs[Keys.GROUP_COMPANIONS] = current
        }
    }

    suspend fun removeGroupCompanion(companionId: String) {
        context.transitDataStore.edit { prefs ->
            val current = prefs[Keys.GROUP_COMPANIONS]?.toMutableSet() ?: mutableSetOf()
            current.removeAll { it.startsWith("$companionId|||") }
            prefs[Keys.GROUP_COMPANIONS] = current
        }
    }

    suspend fun clearGroupRoom() {
        context.transitDataStore.edit { prefs ->
            prefs[Keys.GROUP_ROOM_ID] = ""
            prefs[Keys.GROUP_COMPANIONS] = emptySet()
        }
    }

    suspend fun saveMedicalId(medicalId: MedicalId) {
        context.transitDataStore.edit { prefs ->
            prefs[Keys.MED_NAME] = medicalId.fullName
            prefs[Keys.MED_BLOOD] = medicalId.bloodGroup
            prefs[Keys.MED_CONTACT_NAME] = medicalId.emergencyContactName
            prefs[Keys.MED_CONTACT_PHONE] = medicalId.emergencyPhone
            prefs[Keys.MED_ALLERGIES] = medicalId.allergies
            prefs[Keys.MED_NOTES] = medicalId.medicalNotes
        }
    }

    suspend fun togglePackingItem(itemId: String) {
        context.transitDataStore.edit { prefs ->
            val current = prefs[Keys.PACKING_CHECKED]?.toMutableSet() ?: mutableSetOf("pack_charger", "pack_id")
            if (current.contains(itemId)) current.remove(itemId) else current.add(itemId)
            prefs[Keys.PACKING_CHECKED] = current
        }
    }

    suspend fun addTripExpense(expense: TripExpense) {
        val encoded = "${expense.id}|||${expense.category.name}|||${expense.amountInr}|||${expense.note.replace("|||", " ")}|||${expense.timestamp}"
        context.transitDataStore.edit { prefs ->
            val current = prefs[Keys.TRIP_EXPENSES]?.toMutableSet() ?: mutableSetOf()
            current.add(encoded)
            prefs[Keys.TRIP_EXPENSES] = current
        }
    }

    suspend fun deleteTripExpense(expenseId: String) {
        context.transitDataStore.edit { prefs ->
            val current = prefs[Keys.TRIP_EXPENSES]?.toMutableSet() ?: mutableSetOf()
            current.removeAll { it.startsWith("$expenseId|||") }
            prefs[Keys.TRIP_EXPENSES] = current
        }
    }

    suspend fun clearAllExpenses() {
        context.transitDataStore.edit { prefs -> prefs[Keys.TRIP_EXPENSES] = emptySet() }
    }

    suspend fun setVaultPin(pin: String) {
        context.transitDataStore.edit { prefs -> prefs[Keys.VAULT_PIN] = pin }
    }

    suspend fun addVaultPhoto(photo: VaultPhotoItem) {
        val encoded = "${photo.id}|||${photo.title.replace("|||", " ")}|||${photo.filePath}|||${photo.addedAt}"
        context.transitDataStore.edit { prefs ->
            val current = prefs[Keys.VAULT_PHOTOS]?.toMutableSet() ?: mutableSetOf()
            current.add(encoded)
            prefs[Keys.VAULT_PHOTOS] = current
        }
    }

    suspend fun deleteVaultPhoto(photoId: String) {
        context.transitDataStore.edit { prefs ->
            val current = prefs[Keys.VAULT_PHOTOS]?.toMutableSet() ?: mutableSetOf()
            current.removeAll { it.startsWith("$photoId|||") }
            prefs[Keys.VAULT_PHOTOS] = current
        }
    }

    suspend fun resetVault() {
        context.transitDataStore.edit { prefs ->
            prefs[Keys.VAULT_PIN] = ""
            prefs[Keys.VAULT_PHOTOS] = emptySet()
        }
    }

    suspend fun addCommunityPostV2(post: CommunityPostV2) {
        val encoded = listOf(
            post.id,
            post.author.replace("|||", " "),
            post.category.name,
            post.crowdLevel.id,
            post.message.replace("|||", " "),
            post.photoPath ?: "",
            post.gpsLabel.replace("|||", " "),
            post.timestamp
        ).joinToString("|||")
        context.transitDataStore.edit { prefs ->
            val current = prefs[Keys.COMMUNITY_POSTS_V2]?.toMutableSet() ?: mutableSetOf()
            current.add(encoded)
            prefs[Keys.COMMUNITY_POSTS_V2] = current
        }
    }

    suspend fun deleteCommunityPostV2(postId: String) {
        context.transitDataStore.edit { prefs ->
            val current = prefs[Keys.COMMUNITY_POSTS_V2]?.toMutableSet() ?: mutableSetOf()
            current.removeAll { it.startsWith("$postId|||") }
            prefs[Keys.COMMUNITY_POSTS_V2] = current
        }
    }

    suspend fun setLastLiveSyncLabel(label: String) {
        context.transitDataStore.edit { prefs -> prefs[Keys.LAST_LIVE_SYNC] = label }
    }
}
