package com.example.campusassist.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.campusassist.CampusAssistApplication
import com.example.campusassist.data.BackupManager
import com.example.campusassist.data.CampusRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * ViewModel managing settings actions: clearing recent searches, clearing pinned offices, resetting checklist progress, clearing all data, and data export/import backup.
 */
class SettingsViewModel(
    private val repository: CampusRepository
) : ViewModel() {

    // [LOGIC] One-time event stream (SharedFlow) for UI snackbar notifications.
    private val _userMessage = MutableSharedFlow<String>()
    val userMessage: SharedFlow<String> = _userMessage.asSharedFlow()

    /**
     * Clears recent searches table in Room database.
     */
    fun clearRecentSearches(successMessage: String) {
        // [DEMO] Tap Clear recent searches -> clearRecentSearches() -> Room delete -> snackbar shows success message.
        viewModelScope.launch {
            try {
                repository.clearRecentSearches()
                _userMessage.emit(successMessage)
            } catch (e: Exception) {
                _userMessage.emit("Failed to clear recent searches: ${e.localizedMessage}")
            }
        }
    }

    /**
     * Clears pinned offices table in Room database.
     */
    fun clearPinnedOffices(successMessage: String) {
        // [DEMO] Tap Clear pinned offices -> clearPinnedOffices() -> Room delete -> snackbar shows success message.
        viewModelScope.launch {
            try {
                repository.clearPinnedOffices()
                _userMessage.emit(successMessage)
            } catch (e: Exception) {
                _userMessage.emit("Failed to clear pinned offices: ${e.localizedMessage}")
            }
        }
    }

    /**
     * Resets service checklist progress in Room database.
     */
    fun resetChecklistProgress(successMessage: String) {
        // [DEMO] Tap Reset checklist -> resetChecklistProgress() -> Room delete -> snackbar shows success message.
        viewModelScope.launch {
            try {
                repository.clearCheckedRequirements()
                _userMessage.emit(successMessage)
            } catch (e: Exception) {
                _userMessage.emit("Failed to reset checklist progress: ${e.localizedMessage}")
            }
        }
    }

    /**
     * Clears all user data (searches, pins, checklist, overrides) from Room database transactionally.
     */
    fun clearAllData(successMessage: String) {
        // [DEMO] Tap Clear all my data -> clearAllData() -> Room transaction delete -> all user data cleared.
        viewModelScope.launch {
            try {
                repository.clearAllData()
                _userMessage.emit(successMessage)
            } catch (e: Exception) {
                _userMessage.emit("Failed to clear all data: ${e.localizedMessage}")
            }
        }
    }

    /**
     * Exports current pinned offices and checklist requirements to JSON format.
     */
    suspend fun exportData(): String {
        // [DEMO] Tap Export my data -> exportData() -> BackupManager JSON serialization -> file saved via SAF.
        val pins = repository.pinnedOfficeIds.first()
        val checked = repository.checkedRequirements.first()
        return BackupManager.exportToJson(pins, checked)
    }

    /**
     * Imports and restores backup JSON data into Room database.
     */
    fun importData(jsonString: String, successTemplate: String) {
        // [DEMO] Confirm import dialog -> importData() -> BackupManager validation & Room restore -> snackbar shows summary.
        viewModelScope.launch {
            try {
                val result = BackupManager.importFromJson(jsonString)
                repository.restoreBackup(result.restoredPins, result.restoredRequirements)
                val summary = "${result.pinCount} pins, ${result.reqCount} checklist items restored"
                _userMessage.emit(String.format(successTemplate, summary))
            } catch (e: Exception) {
                _userMessage.emit("Import failed: ${e.localizedMessage ?: "Invalid or corrupted backup file"}")
            }
        }
    }

    companion object {
        // [LOGIC] Factory creating SettingsViewModel with repository.
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as CampusAssistApplication
                SettingsViewModel(app.container.repository)
            }
        }
    }
}
