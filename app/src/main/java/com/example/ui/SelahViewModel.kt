package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.LocalDevotionalPrefs
import com.example.data.OfflinePreferencesStore
import com.example.data.SelahRepository
import com.example.model.CommunityCategory
import com.example.model.CommunityPrayer
import com.example.model.PrayerCategory
import com.example.model.PrayerEntry
import com.example.model.SubscriptionTier
import com.example.model.UiState
import com.example.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class JournalDraft(
    val title: String = "",
    val scriptureRef: String = "",
    val category: PrayerCategory = PrayerCategory.PETITION
)

class SelahViewModel(
    private val repository: SelahRepository,
    private val offlineStore: OfflinePreferencesStore,
    private val currentUserId: String,
    private val initialDisplayName: String
) : ViewModel() {

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents = _snackbarEvents.asSharedFlow()

    private val _pendingJournalDraft = MutableStateFlow<JournalDraft?>(null)
    val pendingJournalDraft = _pendingJournalDraft.asStateFlow()

    val localPrefs: StateFlow<LocalDevotionalPrefs> = offlineStore.prefsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = LocalDevotionalPrefs()
        )

    val userProfileState: StateFlow<UiState<UserProfile?>> = repository.observeUserProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing user profile", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Unable to sync profile."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val prayersState: StateFlow<UiState<List<PrayerEntry>>> = repository.observePrayers(currentUserId)
        .map<List<PrayerEntry>, UiState<List<PrayerEntry>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing prayer journal", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Unable to load prayer journal."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val communityPrayersState: StateFlow<UiState<List<CommunityPrayer>>> =
        repository.observeCommunityPrayers(currentUserId)
            .map<List<CommunityPrayer>, UiState<List<CommunityPrayer>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing community prayers", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "Unable to load community prayer board."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val prayedCommunityIds: StateFlow<Set<String>> =
        repository.observePrayedCommunityIds(currentUserId)
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing prayed markers", firestoreError ?: error)
                emit(emptySet())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = emptySet()
            )

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(initialDisplayName)
            offlineStore.recordTodayDevotionalRead()
        }
    }

    fun requestJournalWithDraft(title: String, scriptureRef: String, category: PrayerCategory) {
        _pendingJournalDraft.value = JournalDraft(
            title = title,
            scriptureRef = scriptureRef,
            category = category
        )
    }

    fun clearPendingJournalDraft() {
        _pendingJournalDraft.value = null
    }

    fun toggleSavedWoman(womanId: String, currentSaved: List<String>) {
        viewModelScope.launch {
            val result = repository.toggleSavedWoman(womanId, currentSaved)
            result.onFailure {
                _snackbarEvents.tryEmit(it.localizedMessage ?: "Could not update bookmark.")
            }
        }
    }

    fun toggleBookmarkedDevotional(devotionalId: String, currentBookmarked: List<String>) {
        viewModelScope.launch {
            val result = repository.toggleBookmarkedDevotional(devotionalId, currentBookmarked)
            result.onSuccess {
                val added = devotionalId !in currentBookmarked
                _snackbarEvents.tryEmit(if (added) "Reflection saved to favorites" else "Removed from favorites")
            }.onFailure {
                _snackbarEvents.tryEmit(it.localizedMessage ?: "Could not save reflection.")
            }
        }
    }

    fun updateSubscription(tier: SubscriptionTier, active: Boolean) {
        viewModelScope.launch {
            repository.updateSubscription(tier, active)
                .onSuccess {
                    val msg = if (active && tier != SubscriptionTier.FREE) {
                        "Welcome to ${tier.label}! All studies and series are unlocked."
                    } else {
                        "Membership updated to Free Sanctuary."
                    }
                    _snackbarEvents.tryEmit(msg)
                }
                .onFailure {
                    _snackbarEvents.tryEmit(it.localizedMessage ?: "Could not update membership.")
                }
        }
    }

    fun updateReminderSettings(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            offlineStore.saveReminderSchedule(enabled, hour, minute)
            repository.updateReminderSettings(enabled, hour, minute)
                .onSuccess {
                    val msg = if (enabled) {
                        "Morning reminder set for ${formatTime(hour, minute)}"
                    } else {
                        "Morning reminders paused"
                    }
                    _snackbarEvents.tryEmit(msg)
                }
                .onFailure {
                    _snackbarEvents.tryEmit("Saved locally; cloud sync will retry when online.")
                }
        }
    }

    fun addPrayer(
        title: String,
        content: String,
        category: PrayerCategory,
        scriptureRef: String?
    ) {
        viewModelScope.launch {
            repository.addPrayer(title, content, category, scriptureRef)
                .onSuccess { _snackbarEvents.tryEmit("Prayer added to your journal") }
                .onFailure { _snackbarEvents.tryEmit(it.localizedMessage ?: "Failed to save prayer") }
        }
    }

    fun updatePrayer(
        prayerId: String,
        title: String,
        content: String,
        category: PrayerCategory,
        scriptureRef: String?,
        answered: Boolean,
        answeredNote: String?
    ) {
        viewModelScope.launch {
            repository.updatePrayer(prayerId, title, content, category, scriptureRef, answered, answeredNote)
                .onSuccess { _snackbarEvents.tryEmit("Prayer updated") }
                .onFailure { _snackbarEvents.tryEmit(it.localizedMessage ?: "Failed to update prayer") }
        }
    }

    fun togglePrayerAnswered(prayerId: String, answered: Boolean, answeredNote: String?) {
        viewModelScope.launch {
            repository.togglePrayerAnswered(prayerId, answered, answeredNote)
                .onSuccess {
                    _snackbarEvents.tryEmit(
                        if (answered) "Praise God! Marked as answered prayer" else "Moved back to active prayers"
                    )
                }
                .onFailure { _snackbarEvents.tryEmit(it.localizedMessage ?: "Could not update prayer") }
        }
    }

    fun deletePrayer(prayerId: String) {
        viewModelScope.launch {
            repository.deletePrayer(prayerId)
                .onSuccess { _snackbarEvents.tryEmit("Prayer removed") }
                .onFailure { _snackbarEvents.tryEmit(it.localizedMessage ?: "Could not delete prayer") }
        }
    }

    fun addCommunityPrayer(
        displayName: String,
        anonymousPost: Boolean,
        category: CommunityCategory,
        requestText: String
    ) {
        viewModelScope.launch {
            repository.addCommunityPrayer(displayName, anonymousPost, category, requestText)
                .onSuccess { _snackbarEvents.tryEmit("Shared with the sisterhood prayer board") }
                .onFailure { _snackbarEvents.tryEmit(it.localizedMessage ?: "Could not post prayer request") }
        }
    }

    fun prayForCommunityRequest(prayerId: String) {
        viewModelScope.launch {
            repository.prayForCommunityRequest(prayerId)
                .onSuccess { _snackbarEvents.tryEmit("Lifted up in prayer") }
                .onFailure { _snackbarEvents.tryEmit(it.localizedMessage ?: "Already prayed or offline") }
        }
    }

    fun deleteCommunityPrayer(prayerId: String) {
        viewModelScope.launch {
            repository.deleteCommunityPrayer(prayerId)
                .onSuccess { _snackbarEvents.tryEmit("Community request removed") }
                .onFailure { _snackbarEvents.tryEmit(it.localizedMessage ?: "Could not remove request") }
        }
    }

    fun showMessage(msg: String) {
        _snackbarEvents.tryEmit(msg)
    }

    companion object {
        private const val TAG = "SelahViewModel"
        private const val STOP_TIMEOUT_MILLIS = 5000L

        fun formatTime(hour: Int, minute: Int): String {
            val suffix = if (hour < 12) "AM" else "PM"
            val hour12 = when (val h = hour % 12) {
                0 -> 12
                else -> h
            }
            return String.format("%d:%02d %s", hour12, minute, suffix)
        }
    }
}
