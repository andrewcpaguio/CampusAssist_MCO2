package com.example.campusassist.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.campusassist.CampusAssistApplication
import com.example.campusassist.data.CampusRepository
import com.example.campusassist.navigation.Routes
import com.example.campusassist.ui.screens.SearchResults
import com.example.campusassist.ui.screens.SearchScope
import com.example.campusassist.ui.screens.searchCampus
import com.example.campusassist.util.sanitizeQuery
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SearchUiState(
    val scope: SearchScope = SearchScope.ALL,
    val results: SearchResults = searchCampus("", SearchScope.ALL),
    val recentSearches: List<String> = emptyList()
)

/**
 * Search screen ViewModel. The query arrives as a navigation argument and is kept in
 * [SavedStateHandle], so it also survives process death.
 */
@OptIn(FlowPreview::class)
class SearchViewModel(
    private val repository: CampusRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    /** Exposed separately so the text field updates synchronously while typing. */
    val query: StateFlow<String> = savedStateHandle.getStateFlow(Routes.ARG_QUERY, "")
    private val scope: StateFlow<String> = savedStateHandle.getStateFlow(KEY_SCOPE, SearchScope.ALL.name)

    val uiState: StateFlow<SearchUiState> =
        combine(
            query.debounce(250L),
            scope,
            repository.recentSearches
        ) { q, s, recent ->
            val searchScope = SearchScope.entries.firstOrNull { it.name == s } ?: SearchScope.ALL
            SearchUiState(searchScope, searchCampus(q, searchScope), recent)
        }.flowOn(Dispatchers.Default)
         .stateIn(
             scope = viewModelScope,
             started = SharingStarted.WhileSubscribed(5_000),
             initialValue = SearchUiState(
                 scope = SearchScope.entries.firstOrNull { it.name == scope.value } ?: SearchScope.ALL,
                 results = searchCampus(query.value, SearchScope.entries.firstOrNull { it.name == scope.value } ?: SearchScope.ALL)
             )
         )

    init {
        if (query.value.isNotBlank()) saveCurrentQuery()
    }

    fun onQueryChange(newQuery: String) {
        savedStateHandle[Routes.ARG_QUERY] = newQuery
    }

    fun onScopeChange(newScope: SearchScope) {
        savedStateHandle[KEY_SCOPE] = newScope.name
    }

    /** Called when the user presses the keyboard search action or taps a suggestion. */
    fun saveCurrentQuery() {
        val sanitized = sanitizeQuery(query.value)
        if (sanitized.isNotBlank()) {
            viewModelScope.launch { repository.saveSearch(sanitized) }
        }
    }

    fun selectSuggestion(suggestion: String) {
        onQueryChange(suggestion)
        saveCurrentQuery()
    }

    fun clearRecentSearches() {
        viewModelScope.launch { repository.clearRecentSearches() }
    }

    fun reset() {
        onQueryChange("")
        onScopeChange(SearchScope.ALL)
    }

    companion object {
        private const val KEY_SCOPE = "scope"

        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as CampusAssistApplication
                SearchViewModel(app.container.repository, createSavedStateHandle())
            }
        }
    }
}
