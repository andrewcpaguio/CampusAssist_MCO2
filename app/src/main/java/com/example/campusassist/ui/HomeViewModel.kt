package com.example.campusassist.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.campusassist.CampusAssistApplication
import com.example.campusassist.data.CampusData
import com.example.campusassist.data.CampusRepository
import com.example.campusassist.data.Persona
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val selectedChip: String = CampusData.dashboardChips.firstOrNull() ?: "All",
    val persona: Persona = Persona.STUDENTS,
    val recentSearches: List<String> = emptyList()
)

/** ViewModel managing dashboard chip filter, audience persona selection, and recent searches. */
class HomeViewModel(
    private val repository: CampusRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    val chip: StateFlow<String> = savedStateHandle.getStateFlow(KEY_CHIP, CampusData.dashboardChips.firstOrNull() ?: "All")
    val personaName: StateFlow<String> = savedStateHandle.getStateFlow(KEY_PERSONA, Persona.STUDENTS.name)

    val uiState: StateFlow<HomeUiState> =
        combine(chip, personaName, repository.recentSearches) { c, p, recent ->
            val personaEnum = Persona.entries.firstOrNull { it.name == p } ?: Persona.STUDENTS
            HomeUiState(selectedChip = c, persona = personaEnum, recentSearches = recent)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState()
        )

    fun onChipSelected(newChip: String) {
        savedStateHandle[KEY_CHIP] = newChip
    }

    fun onPersonaSelected(newPersona: Persona) {
        savedStateHandle[KEY_PERSONA] = newPersona.name
    }

    companion object {
        private const val KEY_CHIP = "selected_chip"
        private const val KEY_PERSONA = "selected_persona"

        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as CampusAssistApplication
                HomeViewModel(app.container.repository, createSavedStateHandle())
            }
        }
    }
}
