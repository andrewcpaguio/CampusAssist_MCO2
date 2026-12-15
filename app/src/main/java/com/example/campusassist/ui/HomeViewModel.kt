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

/**
 * UI State holding dashboard selected category chip filter, audience persona, and recent searches.
 */
data class HomeUiState(
    val selectedChip: String = CampusData.dashboardChips.firstOrNull() ?: "All",
    val persona: Persona = Persona.STUDENTS,
    val recentSearches: List<String> = emptyList()
)

/**
 * ViewModel managing dashboard chip filter, audience persona selection, and recent searches.
 * Uses SavedStateHandle to survive process death and configuration changes.
 */
class HomeViewModel(
    private val repository: CampusRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    // [STATE] SavedStateHandle state flows retaining chip and persona across process death.
    val chip: StateFlow<String> = savedStateHandle.getStateFlow(KEY_CHIP, CampusData.dashboardChips.firstOrNull() ?: "All")
    val personaName: StateFlow<String> = savedStateHandle.getStateFlow(KEY_PERSONA, Persona.STUDENTS.name)

    /**
     * Combines chip selection, persona name, and recent searches repository flow into HomeUiState StateFlow using stateIn with SharingStarted.WhileSubscribed(5_000).
     */
    val uiState: StateFlow<HomeUiState> =
        combine(chip, personaName, repository.recentSearches) { c, p, recent ->
            val personaEnum = Persona.entries.firstOrNull { it.name == p } ?: Persona.STUDENTS
            HomeUiState(selectedChip = c, persona = personaEnum, recentSearches = recent)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState()
        )

    /**
     * Updates selected dashboard category chip.
     */
    fun onChipSelected(newChip: String) {
        // [DEMO] Tap filter chip -> onChipSelected() -> SavedStateHandle update -> UI StateFlow updates frequently searched services.
        savedStateHandle[KEY_CHIP] = newChip
    }

    /**
     * Updates selected audience persona.
     */
    fun onPersonaSelected(newPersona: Persona) {
        // [DEMO] Tap persona button -> onPersonaSelected() -> SavedStateHandle update -> Spotlight and recommended content update.
        savedStateHandle[KEY_PERSONA] = newPersona.name
    }

    companion object {
        private const val KEY_CHIP = "selected_chip"
        private const val KEY_PERSONA = "selected_persona"

        // [LOGIC] Factory creating HomeViewModel with repository and SavedStateHandle.
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as CampusAssistApplication
                HomeViewModel(app.container.repository, createSavedStateHandle())
            }
        }
    }
}
