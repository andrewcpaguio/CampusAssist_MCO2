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

/**
 * UI State holding search scope filter, matching search results across offline database, and recent search history.
 */
data class SearchUiState(
    val scope: SearchScope = SearchScope.ALL,
    val results: SearchResults = searchCampus("", SearchScope.ALL),
    val recentSearches: List<String> = emptyList()
)

/**
 * Search screen ViewModel. The query and scope arrive as navigation arguments and are kept in
 * SavedStateHandle, allowing state to survive process death and configuration changes.
 */
@OptIn(FlowPreview::class)
class SearchViewModel(
    private val repository: CampusRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    // [STATE] SavedStateHandle state flow exposing query synchronously while typing and surviving process death.
    val query: StateFlow<String> = savedStateHandle.getStateFlow(Routes.ARG_QUERY, "")
    // [STATE] SavedStateHandle state flow exposing search scope filter surviving process death.
    private val scope: StateFlow<String> = savedStateHandle.getStateFlow(KEY_SCOPE, SearchScope.ALL.name)

    /**
     * Combines debounced query (250ms delay), search scope, and recent searches repository flow into SearchUiState.
     * Uses flowOn(Dispatchers.Default) for background computation and stateIn with SharingStarted.WhileSubscribed(5_000).
     */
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

    /**
     * Updates query text in SavedStateHandle as user types.
     */
    fun onQueryChange(newQuery: String) {
        // [DEMO] Type in search bar -> onQueryChange() -> SavedStateHandle update -> debounced search results update.
        savedStateHandle[Routes.ARG_QUERY] = newQuery
    }

    /**
     * Updates active search scope filter.
     */
    fun onScopeChange(newScope: SearchScope) {
        // [DEMO] Tap search scope filter chip -> onScopeChange() -> SavedStateHandle update -> filtered search results update.
        savedStateHandle[KEY_SCOPE] = newScope.name
    }

    /**
     * Sanitizes and saves current query into Room recent searches database.
     */
    fun saveCurrentQuery() {
        // [DEMO] Press keyboard search action -> saveCurrentQuery() -> sanitizeQuery() -> Room insert -> recent searches list updates.
        val sanitized = sanitizeQuery(query.value)
        if (sanitized.isNotBlank()) {
            viewModelScope.launch { repository.saveSearch(sanitized) }
        }
    }

    /**
     * Selects a recent search suggestion, updating query and saving it.
     */
    fun selectSuggestion(suggestion: String) {
        // [DEMO] Tap recent search suggestion -> selectSuggestion() -> query updated and saved -> results displayed.
        onQueryChange(suggestion)
        saveCurrentQuery()
    }

    /**
     * Clears all recent searches from Room database.
     */
    fun clearRecentSearches() {
        // [DEMO] Tap Clear recent searches -> clearRecentSearches() -> Room delete -> recent searches list empties.
        viewModelScope.launch { repository.clearRecentSearches() }
    }

    /**
     * Resets search query and scope to default.
     */
    fun reset() {
        // [DEMO] Tap Clear Search in empty state -> reset() -> query and scope cleared.
        onQueryChange("")
        onScopeChange(SearchScope.ALL)
    }

    companion object {
        private const val KEY_SCOPE = "scope"

        // [LOGIC] Factory creating SearchViewModel with repository and SavedStateHandle.
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as CampusAssistApplication
                SearchViewModel(app.container.repository, createSavedStateHandle())
            }
        }
    }
}
