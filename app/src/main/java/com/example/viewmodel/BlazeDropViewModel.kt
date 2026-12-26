package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AchievementDef
import com.example.data.CosmeticSkin
import com.example.data.DiamondLedgerEntry
import com.example.data.ExclusiveAvatar
import com.example.data.MatchRecord
import com.example.data.PlayerRepository
import com.example.data.ShopCategory
import com.example.data.TemporaryBooster
import com.example.data.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class MainTab {
    LOBBY,
    MISSIONS,
    SHOP,
    VAULT
}

data class MatchOutcomeSummary(
    val placement: Int,
    val totalPlayers: Int,
    val eliminations: Int,
    val cratesLooted: Int,
    val placementDiamonds: Int,
    val eliminationDiamonds: Int,
    val crateDiamonds: Int,
    val boosterMultiplier: Int,
    val totalDiamondsEarned: Int,
    val survivalSeconds: Int,
    val isVictory: Boolean
)

class BlazeDropViewModel(
    private val repository: PlayerRepository,
    private val currentUserId: String,
    private val defaultDisplayName: String
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(MainTab.LOBBY)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _shopCategory = MutableStateFlow(ShopCategory.ALL)
    val shopCategory: StateFlow<ShopCategory> = _shopCategory.asStateFlow()

    private val _inMatch = MutableStateFlow(false)
    val inMatch: StateFlow<Boolean> = _inMatch.asStateFlow()

    private val _lastMatchSummary = MutableStateFlow<MatchOutcomeSummary?>(null)
    val lastMatchSummary: StateFlow<MatchOutcomeSummary?> = _lastMatchSummary.asStateFlow()

    private val _feedbackBanner = MutableStateFlow<String?>(null)
    val feedbackBanner: StateFlow<String?> = _feedbackBanner.asStateFlow()

    private val _busyActionId = MutableStateFlow<String?>(null)
    val busyActionId: StateFlow<String?> = _busyActionId.asStateFlow()

    val profileState: StateFlow<UiState<UserProfile>> = repository.observeProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile>> { profile ->
            if (profile != null) {
                UiState.Success(profile)
            } else {
                UiState.Loading
            }
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Error observing profile", root)
            emit(UiState.Error(root.localizedMessage ?: "Failed to load player profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val ledgerState: StateFlow<UiState<List<DiamondLedgerEntry>>> =
        repository.observeDiamondLedger(currentUserId)
            .map<List<DiamondLedgerEntry>, UiState<List<DiamondLedgerEntry>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing ledger", root)
                emit(UiState.Error(root.localizedMessage ?: "Failed to load diamond ledger"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val matchHistoryState: StateFlow<UiState<List<MatchRecord>>> =
        repository.observeMatchHistory(currentUserId)
            .map<List<MatchRecord>, UiState<List<MatchRecord>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing match history", root)
                emit(UiState.Error(root.localizedMessage ?: "Failed to load match history"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    init {
        viewModelScope.launch {
            repository.ensureProfileExists(currentUserId, defaultDisplayName)
                .onFailure { err ->
                    _feedbackBanner.value = err.localizedMessage ?: "Unable to initialize squad profile"
                }
        }
    }

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
    }

    fun selectShopCategory(category: ShopCategory) {
        _shopCategory.value = category
    }

    fun clearFeedback() {
        _feedbackBanner.value = null
    }

    fun startMatch() {
        _lastMatchSummary.value = null
        _inMatch.value = true
    }

    fun exitMatchEarly() {
        _inMatch.value = false
    }

    fun dismissMatchSummary() {
        _lastMatchSummary.value = null
        _inMatch.value = false
    }

    fun claimDailyLogin() {
        if (_busyActionId.value != null) return
        _busyActionId.value = "daily_login"
        viewModelScope.launch {
            repository.claimDailyLogin(currentUserId)
                .onSuccess { reward ->
                    _feedbackBanner.value = "Claimed +$reward free diamonds from Daily Supply!"
                }
                .onFailure { err ->
                    _feedbackBanner.value = err.localizedMessage ?: "Could not claim daily reward"
                }
            _busyActionId.value = null
        }
    }

    fun claimAchievement(achievement: AchievementDef) {
        if (_busyActionId.value != null) return
        _busyActionId.value = achievement.id
        viewModelScope.launch {
            repository.claimAchievement(currentUserId, achievement)
                .onSuccess { reward ->
                    _feedbackBanner.value = "Unlocked ${achievement.title}: +$reward free diamonds!"
                }
                .onFailure { err ->
                    _feedbackBanner.value = err.localizedMessage ?: "Could not claim achievement"
                }
            _busyActionId.value = null
        }
    }

    fun purchaseSkin(skin: CosmeticSkin) {
        if (_busyActionId.value != null) return
        _busyActionId.value = skin.id
        viewModelScope.launch {
            repository.purchaseSkin(currentUserId, skin)
                .onSuccess {
                    _feedbackBanner.value = "Unlocked & equipped ${skin.name}!"
                }
                .onFailure { err ->
                    _feedbackBanner.value = err.localizedMessage ?: "Purchase failed"
                }
            _busyActionId.value = null
        }
    }

    fun purchaseAvatar(avatar: ExclusiveAvatar) {
        if (_busyActionId.value != null) return
        _busyActionId.value = avatar.id
        viewModelScope.launch {
            repository.purchaseAvatar(currentUserId, avatar)
                .onSuccess {
                    _feedbackBanner.value = "Unlocked & equipped ${avatar.name} avatar!"
                }
                .onFailure { err ->
                    _feedbackBanner.value = err.localizedMessage ?: "Purchase failed"
                }
            _busyActionId.value = null
        }
    }

    fun purchaseBooster(booster: TemporaryBooster) {
        if (_busyActionId.value != null) return
        _busyActionId.value = booster.id
        viewModelScope.launch {
            repository.purchaseBooster(currentUserId, booster)
                .onSuccess {
                    _feedbackBanner.value = "Activated ${booster.name} (+${booster.chargesGranted} matches)!"
                }
                .onFailure { err ->
                    _feedbackBanner.value = err.localizedMessage ?: "Purchase failed"
                }
            _busyActionId.value = null
        }
    }

    fun equipSkin(skinId: String) {
        if (_busyActionId.value != null) return
        _busyActionId.value = skinId
        viewModelScope.launch {
            repository.equipSkin(currentUserId, skinId)
                .onSuccess { _feedbackBanner.value = "Equipped tactical skin!" }
                .onFailure { err -> _feedbackBanner.value = err.localizedMessage ?: "Equip failed" }
            _busyActionId.value = null
        }
    }

    fun equipAvatar(avatarId: String) {
        if (_busyActionId.value != null) return
        _busyActionId.value = avatarId
        viewModelScope.launch {
            repository.equipAvatar(currentUserId, avatarId)
                .onSuccess { _feedbackBanner.value = "Equipped commander avatar!" }
                .onFailure { err -> _feedbackBanner.value = err.localizedMessage ?: "Equip failed" }
            _busyActionId.value = null
        }
    }

    fun updateCallsign(newName: String) {
        if (_busyActionId.value != null) return
        _busyActionId.value = "callsign"
        viewModelScope.launch {
            repository.updateDisplayName(currentUserId, newName)
                .onSuccess { _feedbackBanner.value = "Callsign updated!" }
                .onFailure { err -> _feedbackBanner.value = err.localizedMessage ?: "Update failed" }
            _busyActionId.value = null
        }
    }

    fun submitMatchOutcome(
        profile: UserProfile,
        placement: Int,
        totalPlayers: Int,
        eliminations: Int,
        cratesLooted: Int,
        survivalSeconds: Int
    ) {
        val placementDiamonds = when {
            placement == 1 -> 50
            placement <= 3 -> 25
            placement <= 5 -> 12
            else -> 5
        }
        val elimDiamonds = eliminations * 4
        val crateDiamonds = cratesLooted * 10
        val hasDoubleDiamonds = profile.boostDoubleDiamonds > 0L
        val multiplier = if (hasDoubleDiamonds) 2 else 1
        val totalEarned = (placementDiamonds + elimDiamonds + crateDiamonds) * multiplier

        _lastMatchSummary.value = MatchOutcomeSummary(
            placement = placement,
            totalPlayers = totalPlayers,
            eliminations = eliminations,
            cratesLooted = cratesLooted,
            placementDiamonds = placementDiamonds,
            eliminationDiamonds = elimDiamonds,
            crateDiamonds = crateDiamonds,
            boosterMultiplier = multiplier,
            totalDiamondsEarned = totalEarned,
            survivalSeconds = survivalSeconds,
            isVictory = placement == 1
        )

        viewModelScope.launch {
            repository.recordMatchResult(
                userId = currentUserId,
                placement = placement,
                totalPlayers = totalPlayers,
                eliminations = eliminations,
                cratesLooted = cratesLooted,
                diamondsEarned = totalEarned,
                survivalSeconds = survivalSeconds,
                skinUsed = profile.equippedSkinId,
                usedDoubleDiamonds = profile.boostDoubleDiamonds > 0L,
                usedTitaniumVest = profile.boostTitaniumVest > 0L,
                usedRadarPulse = profile.boostRadarPulse > 0L,
                usedRapidReload = profile.boostRapidReload > 0L
            ).onFailure { err ->
                _feedbackBanner.value = err.localizedMessage ?: "Failed to sync match rewards"
            }
        }
    }

    fun todayUtcDate(): String = PlayerRepository.currentUtcDate()

    private companion object {
        const val TAG = "BlazeDropVM"
    }
}
