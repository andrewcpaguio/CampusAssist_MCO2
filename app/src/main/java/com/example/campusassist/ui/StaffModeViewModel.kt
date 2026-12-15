package com.example.campusassist.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.campusassist.CampusAssistApplication
import com.example.campusassist.data.UserPreferencesRepository
import com.example.campusassist.security.StaffAuth
import com.example.campusassist.security.StaffSessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/**
 * UI State holding staff PIN configuration status, session authentication state, and lockout countdown timer.
 */
data class StaffModeUiState(
    val isPinSet: Boolean = false,
    val isAuthenticated: Boolean = false,
    val isLockedOut: Boolean = false,
    val remainingLockoutSeconds: Long = 0L,
    val failedAttempts: Int = 0,
    val userMessage: String? = null
)

/**
 * ViewModel managing staff authentication, PBKDF2 PIN hashing setup, login verification, failed attempt lockout tracking, and in-memory session logout.
 */
class StaffModeViewModel(
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    // [STATE] Exposes staff salt and pin hash flows from DataStore.
    val staffSalt: StateFlow<String?> = userPreferencesRepository.staffSalt.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null
    )

    val staffPinHash: StateFlow<String?> = userPreferencesRepository.staffPinHash.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null
    )

    private val _userMessage = MutableStateFlow<String?>(null)

    /**
     * Combines DataStore PIN setup status, failed attempts, lockout timestamp, StaffSessionManager session state, and user messages into StaffModeUiState using stateIn with SharingStarted.WhileSubscribed(5_000).
     */
    val uiState: StateFlow<StaffModeUiState> =
        combine(
            userPreferencesRepository.isStaffPinSet,
            userPreferencesRepository.failedAttempts,
            userPreferencesRepository.lockoutTimestamp,
            StaffSessionManager.isStaffSessionActive,
            _userMessage
        ) { isPinSet, failedAttempts, lockoutTimestamp, isAuthenticated, userMsg ->
            val currentTime = System.currentTimeMillis()
            val isLocked = lockoutTimestamp > currentTime
            val remainingSec = if (isLocked) (lockoutTimestamp - currentTime + 999) / 1000 else 0L

            StaffModeUiState(
                isPinSet = isPinSet,
                isAuthenticated = isAuthenticated,
                isLockedOut = isLocked,
                remainingLockoutSeconds = remainingSec,
                failedAttempts = failedAttempts,
                userMessage = userMsg
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StaffModeUiState()
        )

    /**
     * Clears temporary user message in UI state.
     */
    fun clearUserMessage() {
        _userMessage.value = null
    }

    /**
     * Sets up a new 6-digit staff PIN by generating a 16-byte random salt and hashing with PBKDF2WithHmacSHA256 (120,000+ iterations).
     */
    suspend fun setupPin(pin: String, confirmPin: String, successMessage: String, mismatchMessage: String, invalidLengthMessage: String): Boolean {
        // [DEMO] Staff submits new PIN -> setupPin() -> PBKDF2 hash & DataStore save -> session starts.
        if (pin.length != StaffAuth.PIN_LENGTH) {
            _userMessage.value = invalidLengthMessage
            return false
        }
        if (pin != confirmPin) {
            _userMessage.value = mismatchMessage
            return false
        }

        val salt = StaffAuth.generateSalt()
        val hash = StaffAuth.hashPin(pin, salt)

        val saltBase64 = StaffAuth.encodeBase64(salt)
        val hashBase64 = StaffAuth.encodeBase64(hash)

        userPreferencesRepository.saveStaffPin(saltBase64, hashBase64)
        StaffSessionManager.startSession()
        _userMessage.value = successMessage
        return true
    }

    /**
     * Verifies entered PIN against stored hash in constant time and tracks failed attempts / lockout state.
     */
    suspend fun login(pin: String, saltBase64: String?, hashBase64: String?, lockoutMessage: String, incorrectMessage: String): Boolean {
        // [DEMO] Staff submits login PIN -> login() -> StaffAuth.verifyPin() (constant time) -> success or lockout -> session starts or failed attempt recorded.
        val currentState = uiState.value

        if (currentState.isLockedOut) {
            _userMessage.value = lockoutMessage
            return false
        }

        if (saltBase64.isNullOrBlank() || hashBase64.isNullOrBlank()) {
            _userMessage.value = incorrectMessage
            return false
        }

        val isValid = StaffAuth.verifyPin(pin, saltBase64, hashBase64)
        if (isValid) {
            userPreferencesRepository.resetFailedAttempts()
            StaffSessionManager.startSession()
            _userMessage.value = null
            return true
        } else {
            userPreferencesRepository.recordFailedAttempt(currentState.failedAttempts, StaffAuth.LOCKOUT_DURATION_MS)
            _userMessage.value = incorrectMessage
            return false
        }
    }

    /**
     * Ends the active in-memory staff session.
     */
    fun logout() {
        // [DEMO] Click Log out -> logout() -> StaffSessionManager ends session -> banner disappears and routes lock.
        StaffSessionManager.endSession()
    }

    companion object {
        // [LOGIC] Factory creating StaffModeViewModel with UserPreferencesRepository.
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as CampusAssistApplication
                StaffModeViewModel(app.container.userPreferencesRepository)
            }
        }
    }
}
