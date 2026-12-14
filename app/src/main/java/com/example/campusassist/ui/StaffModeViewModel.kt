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

data class StaffModeUiState(
    val isPinSet: Boolean = false,
    val isAuthenticated: Boolean = false,
    val isLockedOut: Boolean = false,
    val remainingLockoutSeconds: Long = 0L,
    val failedAttempts: Int = 0,
    val userMessage: String? = null
)

class StaffModeViewModel(
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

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

    fun clearUserMessage() {
        _userMessage.value = null
    }

    suspend fun setupPin(pin: String, confirmPin: String, successMessage: String, mismatchMessage: String, invalidLengthMessage: String): Boolean {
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

    suspend fun login(pin: String, saltBase64: String?, hashBase64: String?, lockoutMessage: String, incorrectMessage: String): Boolean {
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

    fun logout() {
        StaffSessionManager.endSession()
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as CampusAssistApplication
                StaffModeViewModel(app.container.userPreferencesRepository)
            }
        }
    }
}
