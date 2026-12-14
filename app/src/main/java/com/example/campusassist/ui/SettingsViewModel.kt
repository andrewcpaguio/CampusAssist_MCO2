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

class SettingsViewModel(
    private val repository: CampusRepository
) : ViewModel() {

    private val _userMessage = MutableSharedFlow<String>()
    val userMessage: SharedFlow<String> = _userMessage.asSharedFlow()

    fun clearRecentSearches(successMessage: String) {
        viewModelScope.launch {
            try {
                repository.clearRecentSearches()
                _userMessage.emit(successMessage)
            } catch (e: Exception) {
                _userMessage.emit("Failed to clear recent searches: ${e.localizedMessage}")
            }
        }
    }

    fun clearPinnedOffices(successMessage: String) {
        viewModelScope.launch {
            try {
                repository.clearPinnedOffices()
                _userMessage.emit(successMessage)
            } catch (e: Exception) {
                _userMessage.emit("Failed to clear pinned offices: ${e.localizedMessage}")
            }
        }
    }

    fun resetChecklistProgress(successMessage: String) {
        viewModelScope.launch {
            try {
                repository.clearCheckedRequirements()
                _userMessage.emit(successMessage)
            } catch (e: Exception) {
                _userMessage.emit("Failed to reset checklist progress: ${e.localizedMessage}")
            }
        }
    }

    fun clearAllData(successMessage: String) {
        viewModelScope.launch {
            try {
                repository.clearAllData()
                _userMessage.emit(successMessage)
            } catch (e: Exception) {
                _userMessage.emit("Failed to clear all data: ${e.localizedMessage}")
            }
        }
    }

    suspend fun exportData(): String {
        val pins = repository.pinnedOfficeIds.first()
        val checked = repository.checkedRequirements.first()
        return BackupManager.exportToJson(pins, checked)
    }

    fun importData(jsonString: String, successTemplate: String) {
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
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as CampusAssistApplication
                SettingsViewModel(app.container.repository)
            }
        }
    }
}
