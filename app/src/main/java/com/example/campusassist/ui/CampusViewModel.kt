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

/**
 * UI State holding app-wide reactive user data observed across screens (pinned offices, checked requirements, onboarding status, and data validation warnings).
 */
data class UserDataUiState(
    val pinnedOfficeIds: Set<String> = emptySet(),
    val checkedRequirements: Set<String> = emptySet(),
    val isOnboardingCompleted: Boolean = false,
    val selectedPersona: Persona? = null,
    val hasDataProblems: Boolean = false
)

/**
 * Activity-scoped ViewModel surviving configuration changes, exposing Room and DataStore data as reactive StateFlows.
 */
class CampusViewModel(
    private val repository: CampusRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    // [LOGIC] One-time event stream (SharedFlow) for UI snackbar notifications, preventing event replays.
    private val _userMessage = MutableSharedFlow<String>()
    val userMessage: SharedFlow<String> = _userMessage.asSharedFlow()

    // [LOGIC] Internal StateFlow tracking if DataValidator found any structural data integrity problems.
    private val _hasDataProblems = MutableStateFlow(false)

    // [LOGIC] Exposed flows for offices (with overrides), hotlines (with overrides), and audit logs.
    val auditLogs: Flow<List<AuditLogEntity>> = repository.auditLogsFlow
    val offices: Flow<List<Office>> = repository.officesFlow
    val hotlines: Flow<List<Hotline>> = repository.hotlinesFlow

    init {
        // [LOGIC] Run data validation off main thread on IO/Default dispatcher at app startup.
        viewModelScope.launch(Dispatchers.Default) {
            val problems = DataValidator.validate()
            if (problems.isNotEmpty()) {
                _hasDataProblems.value = true
            }
        }
    }

    /**
     * [STATE] Combines multiple upstream Flows (Room DAO flows and DataStore preferences) into a single [UserDataUiState] StateFlow.
     * Uses stateIn with [SharingStarted.WhileSubscribed(5_000)] to keep upstream flows active for 5 seconds during configuration changes (e.g. rotation).
     */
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

    /**
     * Completes onboarding and optionally saves the selected persona in DataStore.
     * @param persona selected audience persona.
     */
    fun completeOnboarding(persona: Persona?) {
        // [DEMO] User finishes onboarding -> completeOnboarding() -> DataStore update -> UI navigates to Home.
        viewModelScope.launch {
            userPreferencesRepository.setOnboardingCompleted(persona)
        }
    }

    /**
     * Toggles pin/bookmark status for an office in Room database.
     * @param officeId unique identifier of the office.
     */
    fun toggleBookmark(officeId: String) {
        // [DEMO] Tap the pin icon -> toggleBookmark() -> Room insert/delete -> Flow updates UI.
        viewModelScope.launch {
            try {
                repository.togglePin(officeId)
            } catch (e: Exception) {
                _userMessage.emit("Database operation failed: ${e.localizedMessage ?: "Unknown error"}")
            }
        }
    }

    /**
     * Toggles requirement completion state in Room database.
     * @param key requirement unique key ("serviceId#requirementId").
     */
    fun toggleRequirement(key: String) {
        // [DEMO] Tap checklist checkbox -> toggleRequirement() -> Room insert/delete -> Flow updates UI progress.
        viewModelScope.launch {
            try {
                repository.toggleRequirement(key)
            } catch (e: Exception) {
                _userMessage.emit("Database operation failed: ${e.localizedMessage ?: "Unknown error"}")
            }
        }
    }

    /**
     * Saves staff override for office operating hours.
     */
    suspend fun saveOfficeHoursOverride(officeId: String, opensAt: String?, closesAt: String?, note: String?) {
        // [DEMO] Staff submits hours edit -> saveOfficeHoursOverride() -> Room override table & audit log update.
        repository.saveOfficeHoursOverride(officeId, opensAt, closesAt, note)
    }

    /**
     * Reverts office operating hours override back to default CampusData.
     */
    suspend fun revertOfficeHours(officeId: String) {
        // [DEMO] Staff clicks revert -> revertOfficeHours() -> Room override delete & audit log update.
        repository.revertOfficeHours(officeId)
    }

    /**
     * Saves staff override for hotline phone numbers.
     */
    suspend fun saveHotlineOverride(hotlineId: String, numbers: List<String>) {
        // [DEMO] Staff submits hotline edit -> saveHotlineOverride() -> Room override table & audit log update.
        repository.saveHotlineOverride(hotlineId, numbers)
    }

    /**
     * Reverts hotline phone numbers override back to default CampusData.
     */
    suspend fun revertHotline(hotlineId: String) {
        // [DEMO] Staff clicks revert -> revertHotline() -> Room override delete & audit log update.
        repository.revertHotline(hotlineId)
    }

    /**
     * Records a security or audit event in the Room audit log table.
     */
    suspend fun recordAuditLog(action: String, target: String, oldValue: String, newValue: String) {
        // [LOGIC] Records immutable audit trail entry.
        repository.recordAuditLog(action, target, oldValue, newValue)
    }

    /**
     * Emits a user message to the SharedFlow stream for snackbar display.
     */
    fun showMessage(message: String) {
        // [DEMO] Action triggers notification -> showMessage() -> SharedFlow emit -> Snackbar appears.
        viewModelScope.launch {
            _userMessage.emit(message)
        }
    }

    companion object {
        // [LOGIC] ViewModel factory supplying manual AppContainer dependencies to CampusViewModel.
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as CampusAssistApplication
                CampusViewModel(app.container.repository, app.container.userPreferencesRepository)
            }
        }
    }
}
