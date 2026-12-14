package com.example.campusassist.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.campusassist.CampusAssistApplication
import com.example.campusassist.data.CampusRepository
import com.example.campusassist.data.DataValidator
import com.example.campusassist.data.Hotline
import com.example.campusassist.data.Office
import com.example.campusassist.data.Persona
import com.example.campusassist.data.UserPreferencesRepository
import com.example.campusassist.data.local.AuditLogEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** App-wide user data observed by every screen. */
data class UserDataUiState(
    val pinnedOfficeIds: Set<String> = emptySet(),
    val checkedRequirements: Set<String> = emptySet(),
    val isOnboardingCompleted: Boolean = false,
    val selectedPersona: Persona? = null,
    val hasDataProblems: Boolean = false
)

/** Activity-scoped ViewModel: survives rotation and exposes Room data as a StateFlow. */
class CampusViewModel(
    private val repository: CampusRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _userMessage = MutableSharedFlow<String>()
    val userMessage: SharedFlow<String> = _userMessage.asSharedFlow()

    private val _hasDataProblems = MutableStateFlow(false)

    val auditLogs: Flow<List<AuditLogEntity>> = repository.auditLogsFlow
    val offices: Flow<List<Office>> = repository.officesFlow
    val hotlines: Flow<List<Hotline>> = repository.hotlinesFlow

    init {
        viewModelScope.launch(Dispatchers.Default) {
            val problems = DataValidator.validate()
            if (problems.isNotEmpty()) {
                _hasDataProblems.value = true
            }
        }
    }

    val uiState: StateFlow<UserDataUiState> =
        combine(
            repository.pinnedOfficeIds,
            repository.checkedRequirements,
            userPreferencesRepository.isOnboardingCompleted,
            userPreferencesRepository.selectedPersona,
            _hasDataProblems
        ) { pins, checked, onboardingCompleted, persona, hasProblems ->
            UserDataUiState(
                pinnedOfficeIds = pins,
                checkedRequirements = checked,
                isOnboardingCompleted = onboardingCompleted,
                selectedPersona = persona,
                hasDataProblems = hasProblems
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserDataUiState()
        )

    fun completeOnboarding(persona: Persona?) {
        viewModelScope.launch {
            userPreferencesRepository.setOnboardingCompleted(persona)
        }
    }

    fun toggleBookmark(officeId: String) {
        viewModelScope.launch {
            try {
                repository.togglePin(officeId)
            } catch (e: Exception) {
                _userMessage.emit("Database operation failed: ${e.localizedMessage ?: "Unknown error"}")
            }
        }
    }

    fun toggleRequirement(key: String) {
        viewModelScope.launch {
            try {
                repository.toggleRequirement(key)
            } catch (e: Exception) {
                _userMessage.emit("Database operation failed: ${e.localizedMessage ?: "Unknown error"}")
            }
        }
    }

    suspend fun saveOfficeHoursOverride(officeId: String, opensAt: String?, closesAt: String?, note: String?) {
        repository.saveOfficeHoursOverride(officeId, opensAt, closesAt, note)
    }

    suspend fun revertOfficeHours(officeId: String) {
        repository.revertOfficeHours(officeId)
    }

    suspend fun saveHotlineOverride(hotlineId: String, numbers: List<String>) {
        repository.saveHotlineOverride(hotlineId, numbers)
    }

    suspend fun revertHotline(hotlineId: String) {
        repository.revertHotline(hotlineId)
    }

    suspend fun recordAuditLog(action: String, target: String, oldValue: String, newValue: String) {
        repository.recordAuditLog(action, target, oldValue, newValue)
    }

    fun showMessage(message: String) {
        viewModelScope.launch {
            _userMessage.emit(message)
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as CampusAssistApplication
                CampusViewModel(app.container.repository, app.container.userPreferencesRepository)
            }
        }
    }
}
