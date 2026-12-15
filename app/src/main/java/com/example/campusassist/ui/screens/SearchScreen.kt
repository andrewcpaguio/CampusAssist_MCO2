package com.example.campusassist.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Domain
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ManageSearch
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PinDrop
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.campusassist.data.CampusData
import com.example.campusassist.data.CampusForm
import com.example.campusassist.data.CampusService
import com.example.campusassist.data.Hotline
import com.example.campusassist.data.Office
import com.example.campusassist.data.Tag
import com.example.campusassist.data.Tone
import com.example.campusassist.ui.components.CampusCard
import com.example.campusassist.ui.components.CampusSearchField
import com.example.campusassist.ui.components.ChoiceChipRow
import com.example.campusassist.ui.components.EmptyState
import com.example.campusassist.ui.components.IconBox
import com.example.campusassist.ui.components.IconTextRow
import com.example.campusassist.ui.components.Overline
import com.example.campusassist.ui.components.TagPill
import com.example.campusassist.ui.components.colors
import com.example.campusassist.util.dialNumber
import com.example.campusassist.util.rememberCurrentTime
import com.example.campusassist.ui.SearchViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

/** Enum defining searchable offline database scopes (All, Offices, Services, Requirements, Emergency). */
enum class SearchScope(val label: String) {
    ALL("All"), OFFICES("Offices"), SERVICES("Services"), REQUIREMENTS("Requirements"), EMERGENCY("Emergency")
}

/** Result of searching the offline database; a plain data holder makes it easy to unit test. */
data class SearchResults(
    val services: List<CampusService>,
    val offices: List<Office>,
    val forms: List<CampusForm>,
    val hotlines: List<Hotline>
) {
    val total: Int get() = services.size + offices.size + forms.size + hotlines.size
}

/**
 * Searches offline CampusData based on query string and selected search scope.
 * Handles blank queries by returning empty results.
 */
fun searchCampus(query: String, scope: SearchScope): SearchResults {
    if (query.isBlank()) return SearchResults(emptyList(), emptyList(), emptyList(), emptyList())
    fun allowed(s: SearchScope) = scope == SearchScope.ALL || scope == s
    return SearchResults(
        services = if (allowed(SearchScope.SERVICES)) CampusData.services.filter { it.matches(query) } else emptyList(),
        offices = if (allowed(SearchScope.OFFICES)) CampusData.offices.filter { it.matches(query) } else emptyList(),
        forms = if (allowed(SearchScope.REQUIREMENTS)) CampusData.forms.filter { it.matches(query) } else emptyList(),
        hotlines = if (allowed(SearchScope.EMERGENCY)) CampusData.hotlines.filter { it.matches(query) } else emptyList()
    )
}

/**
 * Screen: Search screen where users search the offline campus database across all or filtered scopes, view matching services, offices, forms, and hotlines, and access recent search history and related queries.
 * States: Initial / Blank (showing recent search history), Results (matching services, offices, forms, hotlines), Empty (no matches found for query), Error (none, purely offline local search).
 * Connects to: Office Detail (Routes.OFFICE_DETAIL), Services Procedures (Routes.SERVICES), Emergency Hotline dialer.
 * UI track: Stateful search screen hoisting query and scope via SearchViewModel (SavedStateHandle), debounced search input (250ms), and sample guide dialogs (rememberSaveable). Uses Material 3 LazyColumn, CampusSearchField, ChoiceChipRow, AssistChip, and AlertDialog.
 * Logic track: ViewModel (SearchViewModel), StateFlow, debounced Flow query (debounce(250L)), flowOn(Dispatchers.Default), Room recent searches flow collection.
 */
@Composable
fun SearchScreen(
    onOpenOffice: (String) -> Unit,
    onOpenService: (String) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = viewModel(factory = SearchViewModel.Factory)
) {
    val context = LocalContext.current
    // [STATE] Query and UI states collected from SearchViewModel (backed by SavedStateHandle and debounce).
    val query by viewModel.query.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val results = uiState.results
    // [STATE] Dialog state for displaying form sample guides hoisted in rememberSaveable.
    var guideFormCode by rememberSaveable { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CampusSearchField(
                query = query,
                // [DEMO] Type query -> onQueryChange() -> SavedStateHandle update -> debounced search results.
                onQueryChange = viewModel::onQueryChange,
                placeholder = "Search the offline campus database…",
                // [DEMO] Press search action -> saveCurrentQuery() -> Room insert recent searches.
                onSearch = { viewModel.saveCurrentQuery() },
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp)
            )
        }
        item {
            ChoiceChipRow(
                items = SearchScope.entries,
                selected = uiState.scope,
                // [DEMO] Tap scope filter chip -> onScopeChange() -> ViewModel updates scope.
                onSelected = viewModel::onScopeChange,
                label = { it.label },
                showCheckWhenSelected = true
            )
        }
        // [EDGE] Blank search displays recent search history and suggestions.
        if (query.isBlank() && uiState.recentSearches.isNotEmpty()) {
            item {
                RecentSearches(
                    searches = uiState.recentSearches,
                    // [DEMO] Tap recent search item -> selectSuggestion() -> query populated and searched.
                    onSelect = viewModel::selectSuggestion,
                    // [DEMO] Tap Clear recent searches -> clearRecentSearches() -> Room delete.
                    onClear = viewModel::clearRecentSearches,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
        if (query.isNotBlank()) {
            item {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Storage, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "Found ${results.total} matches in local database",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Text("Cached 12m ago", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        // [EDGE] Empty state shown when non-blank query yields zero matches across offline database.
        if (query.isNotBlank() && results.total == 0) {
            item {
                EmptyState(
                    icon = Icons.Filled.ManageSearch,
                    title = "No matches for \"$query\"",
                    message = "Try one of the related queries below or widen the filter.",
                    actionLabel = "Clear Search",
                    // [DEMO] Tap Clear Search -> reset() -> query and scope cleared.
                    onAction = viewModel::reset
                )
            }
        }
        if (results.services.isNotEmpty()) {
            item { ResultHeader(Icons.Filled.AssignmentTurnedIn, "Services (${results.services.size})", "Direct Desk Action") }
            items(results.services, key = { "s-" + it.id }) { service ->
                ServiceResultCard(service, onViewChecklist = { onOpenService(service.id) }, modifier = Modifier.padding(horizontal = 16.dp))
            }
        }
        if (results.offices.isNotEmpty()) {
            item { ResultHeader(Icons.Filled.Domain, "Offices (${results.offices.size})", "Physical Location") }
            items(results.offices, key = { "o-" + it.id }) { office ->
                OfficeResultCard(office, onNavigate = { onOpenOffice(office.id) }, modifier = Modifier.padding(horizontal = 16.dp))
            }
        }
        if (results.forms.isNotEmpty()) {
            item { ResultHeader(Icons.Filled.Description, "Requirements & Forms (${results.forms.size})", "Offline Documents") }
            items(results.forms, key = { "f-" + it.code }) { form ->
                FormResultCard(
                    form = form,
                    onShowGuide = { guideFormCode = form.code },
                    onLocate = { onOpenOffice(form.officeId) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
        if (results.hotlines.isNotEmpty()) {
            item { ResultHeader(Icons.Filled.Emergency, "Emergency (${results.hotlines.size})", "One-Touch Dial") }
            items(results.hotlines, key = { "h-" + it.id }) { hotline ->
                HotlineResultRow(hotline, onDial = { context.dialNumber(hotline.numbers.first()) }, modifier = Modifier.padding(horizontal = 16.dp))
            }
        }
        item {
            RelatedQueries(onQuery = viewModel::selectSuggestion, modifier = Modifier.padding(horizontal = 16.dp))
        }
        item { ZeroDataFooter(Modifier.padding(horizontal = 16.dp)) }
        item { Spacer(Modifier.height(8.dp)) }
    }

    guideFormCode?.let { code -> CampusData.forms.firstOrNull { it.code == code } }?.let { form ->
        AlertDialog(
            onDismissRequest = { guideFormCode = null },
            icon = { Icon(Icons.Filled.Visibility, null) },
            title = { Text("${form.code} Sample Guide") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(form.title, fontWeight = FontWeight.SemiBold)
                    form.sampleGuide.forEachIndexed { i, line ->
                        Text("${i + 1}. $line", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            },
            confirmButton = { TextButton(onClick = { guideFormCode = null }) { Text("Got it") } }
        )
    }
}

@Composable
private fun RecentSearches(searches: List<String>, onSelect: (String) -> Unit, onClear: () -> Unit, modifier: Modifier = Modifier) {
    CampusCard(modifier, contentPadding = PaddingValues(vertical = 8.dp)) {
        Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Recent Searches", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            TextButton(onClick = onClear) { Text("Clear") }
        }
        searches.forEach { search ->
            androidx.compose.material3.ListItem(
                headlineContent = { Text(search) },
                leadingContent = { Icon(Icons.Filled.History, null) },
                modifier = Modifier.clickable { onSelect(search) },
                colors = androidx.compose.material3.ListItemDefaults.colors(containerColor = androidx.compose.ui.graphics.Color.Transparent)
            )
        }
    }
}

@Composable
private fun ResultHeader(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, trailing: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(6.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        Overline(trailing, color = MaterialTheme.colorScheme.secondary)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ServiceResultCard(service: CampusService, onViewChecklist: () -> Unit, modifier: Modifier = Modifier) {
    CampusCard(modifier) {
        Text(service.title, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(4.dp))
        IconTextRow(Icons.Filled.Apartment, service.officeName, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            InfoTile("Processing Window", service.durationTag.text, Icons.Filled.Schedule, Modifier.weight(1f))
            InfoTile("Fees", service.fee, Icons.Filled.Payments, Modifier.weight(1f))
        }
        val prerequisites = service.requirements.map { it.text }.ifEmpty { service.clearanceRoute.map { it.title } }
        if (prerequisites.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Overline("Mandatory Prerequisites")
            Spacer(Modifier.height(6.dp))
            prerequisites.forEach {
                Row(Modifier.padding(vertical = 2.dp)) {
                    Icon(Icons.Filled.CheckCircle, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(it, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        HorizontalDivider(Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.OfflinePin, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Ready for counter submission", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.weight(1f))
            Button(onClick = onViewChecklist) {
                Text("View Checklist")
                Icon(Icons.Filled.ChevronRight, null, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun InfoTile(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(12.dp))
            .padding(10.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(value, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun OfficeResultCard(office: Office, onNavigate: () -> Unit, modifier: Modifier = Modifier) {
    val isOpen = office.hours.isOpenAt(rememberCurrentTime())
    CampusCard(modifier, onClick = onNavigate) {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text(office.name, style = MaterialTheme.typography.titleLarge)
                Text(office.department, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            TagPill(Tag(if (isOpen) "Open" else "Closed", tone = if (isOpen) Tone.SECONDARY else Tone.ERROR))
        }
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            IconTextRow(Icons.Filled.PinDrop, office.address)
            IconTextRow(Icons.Filled.AccessTime, "Hours: ${office.hours.label}")
        }
        Spacer(Modifier.height(10.dp))
        FilledTonalButton(onClick = onNavigate, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.NearMe, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Navigate")
        }
    }
}

@Composable
private fun FormResultCard(form: CampusForm, onShowGuide: () -> Unit, onLocate: () -> Unit, modifier: Modifier = Modifier) {
    CampusCard(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TagPill(Tag(form.code, tone = Tone.PRIMARY), shape = RoundedCornerShape(6.dp))
            Spacer(Modifier.weight(1f))
            Icon(Icons.Filled.OfflinePin, contentDescription = "Saved offline", tint = MaterialTheme.colorScheme.secondary)
        }
        Spacer(Modifier.height(6.dp))
        Text(form.title, style = MaterialTheme.typography.titleLarge)
        Text(form.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(10.dp))
        IconTextRow(Icons.Filled.Storefront, form.availability)
        Spacer(Modifier.height(4.dp))
        IconTextRow(Icons.Filled.Payments, "${form.fee} • ${form.sizeKb} KB cached")
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onShowGuide, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.Visibility, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Sample Guide")
            }
            Button(onClick = onLocate, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.PinDrop, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Locate Desk")
            }
        }
    }
}

@Composable
private fun HotlineResultRow(hotline: Hotline, onDial: () -> Unit, modifier: Modifier = Modifier) {
    val tone = hotline.tone.colors()
    CampusCard(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBox(hotline.icon, container = tone.container, content = tone.content)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(hotline.name, style = MaterialTheme.typography.titleMedium)
                Text("${hotline.location} • ${hotline.numbers.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            FilledIconButton(onClick = onDial) { Icon(Icons.Filled.Call, "Call ${hotline.name}") }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RelatedQueries(onQuery: (String) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Lightbulb, null, tint = Color.TertiaryAccent, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("RelatedQueries", style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CampusData.relatedQueries.forEach { q ->
                AssistChip(
                    onClick = { onQuery(q) },
                    label = { Text(q) },
                    leadingIcon = { Icon(Icons.Filled.Search, null, modifier = Modifier.size(16.dp)) },
                    colors = AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
                )
            }
        }
    }
}

private object Color {
    val TertiaryAccent = androidx.compose.ui.graphics.Color(0xFFD97705)
}

@Composable
private fun ZeroDataFooter(modifier: Modifier = Modifier) {
    CampusCard(modifier, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Filled.WifiOff, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            Text("Zero Data Needed", style = MaterialTheme.typography.titleMedium)
            Text(
                "All data is stored offline on this device. Searches work seamlessly without Wi-Fi or cellular connectivity.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Bolt, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(14.dp))
                Text(
                    " Instant Search • Version ${CampusData.CACHE_VERSION} Local Core",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}
