package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.RewardTransaction
import com.example.data.model.UserProfile
import com.example.data.model.WithdrawalMethod
import com.example.data.model.WithdrawalRequest
import com.example.data.repository.BbDrawReward
import com.example.data.repository.BrainBucksRepository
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

sealed interface ProfileUiState {
    data object Loading : ProfileUiState
    data class Success(val profile: UserProfile) : ProfileUiState
    data class Error(val message: String) : ProfileUiState
}

class MainViewModel(
    private val repository: BrainBucksRepository,
    private val currentUserId: String,
    initialDisplayName: String,
    initialEmail: String
) : ViewModel() {

    val todayKey: String
        get() = repository.todayDateKey()

    private val _statusMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val statusMessage = _statusMessage.asSharedFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    val bbDrawPrizes: List<BbDrawReward> = listOf(
        BbDrawReward("+1 Hint Token", bbPoints = 25L, hints = 1L, freezes = 0L),
        BbDrawReward("+50 BrainPoints", bbPoints = 50L, hints = 0L, freezes = 0L),
        BbDrawReward("+1 Time Freeze", bbPoints = 25L, hints = 0L, freezes = 1L),
        BbDrawReward("+2 Hint Tokens", bbPoints = 30L, hints = 2L, freezes = 0L),
        BbDrawReward("+100 BrainPoints", bbPoints = 100L, hints = 0L, freezes = 0L),
        BbDrawReward("Combo: +1 Hint & +1 Freeze", bbPoints = 40L, hints = 1L, freezes = 1L)
    )

    val profileState: StateFlow<ProfileUiState> = repository.observeUserProfile(currentUserId)
        .map<UserProfile?, ProfileUiState> { profile ->
            if (profile != null) ProfileUiState.Success(profile) else ProfileUiState.Loading
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing profile", rootError)
            emit(ProfileUiState.Error(rootError.localizedMessage ?: "Failed to load player profile."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = ProfileUiState.Loading
        )

    val transactions: StateFlow<List<RewardTransaction>> = repository.observeTransactions(currentUserId)
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing transactions", firestoreError ?: error)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val withdrawals: StateFlow<List<WithdrawalRequest>> = repository.observeWithdrawals(currentUserId)
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing withdrawals", firestoreError ?: error)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            val result = repository.ensureUserProfile(initialDisplayName, initialEmail)
            if (result.isFailure) {
                _statusMessage.tryEmit(
                    result.exceptionOrNull()?.localizedMessage ?: "Could not initialize profile."
                )
            }
        }
    }

    fun retryProfileSync(displayName: String, email: String) {
        viewModelScope.launch {
            val result = repository.ensureUserProfile(displayName, email)
            if (result.isFailure) {
                _statusMessage.tryEmit(
                    result.exceptionOrNull()?.localizedMessage ?: "Profile sync failed."
                )
            }
        }
    }

    fun completeLevel(levelNumber: Int, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val result = repository.completePuzzleLevel(levelNumber)
            result.onSuccess { newlyEarned ->
                onResult(newlyEarned)
            }.onFailure { err ->
                _statusMessage.tryEmit(err.localizedMessage ?: "Failed to save level progress.")
                onResult(false)
            }
        }
    }

    fun consumeHint(onGranted: () -> Unit) {
        viewModelScope.launch {
            val result = repository.consumeBooster(isHint = true)
            result.onSuccess { onGranted() }
                .onFailure { err ->
                    _statusMessage.tryEmit(err.localizedMessage ?: "No hint tokens available.")
                }
        }
    }

    fun consumeFreeze(onGranted: () -> Unit) {
        viewModelScope.launch {
            val result = repository.consumeBooster(isHint = false)
            result.onSuccess { onGranted() }
                .onFailure { err ->
                    _statusMessage.tryEmit(err.localizedMessage ?: "No freeze tokens available.")
                }
        }
    }

    fun claimDailyReward() {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.claimDailyReward()
            _isBusy.value = false
            result.onSuccess { reward ->
                _statusMessage.tryEmit("Daily Reward claimed: +Rs. $reward PKR added to your wallet!")
            }.onFailure { err ->
                _statusMessage.tryEmit(err.localizedMessage ?: "Could not claim Daily Reward.")
            }
        }
    }

    fun claimDailyBonus() {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.claimDailyBonus()
            _isBusy.value = false
            result.onSuccess { reward ->
                _statusMessage.tryEmit("Daily Bonus claimed: +Rs. $reward PKR added!")
            }.onFailure { err ->
                _statusMessage.tryEmit(err.localizedMessage ?: "Could not claim Daily Bonus.")
            }
        }
    }

    fun spinBbDraw(selectedIndex: Int, onComplete: (BbDrawReward) -> Unit) {
        if (_isBusy.value) return
        val prize = bbDrawPrizes[selectedIndex.coerceIn(0, bbDrawPrizes.lastIndex)]
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.claimBbDrawPrize(prize)
            _isBusy.value = false
            result.onSuccess {
                _statusMessage.tryEmit("BB Draw Perk Won: ${prize.label}!")
                onComplete(prize)
            }.onFailure { err ->
                _statusMessage.tryEmit(err.localizedMessage ?: "BB Draw already claimed today.")
            }
        }
    }

    fun submitWithdrawal(
        method: WithdrawalMethod,
        accountTitle: String,
        accountNumber: String,
        amountPkr: Long,
        onSuccess: () -> Unit
    ) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.submitWithdrawal(method, accountTitle, accountNumber, amountPkr)
            _isBusy.value = false
            result.onSuccess {
                _statusMessage.tryEmit("Withdrawal request for Rs. $amountPkr PKR submitted!")
                onSuccess()
            }.onFailure { err ->
                _statusMessage.tryEmit(err.localizedMessage ?: "Failed to submit withdrawal.")
            }
        }
    }

    private companion object {
        const val TAG = "MainViewModel"
    }
}
