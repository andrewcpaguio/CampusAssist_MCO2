package com.example.campusassist.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CorporateFare
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.NorthEast
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Task
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import com.example.campusassist.ui.CampusViewModel
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.campusassist.util.sanitizeQuery
import com.example.campusassist.R
import com.example.campusassist.data.CampusData
import com.example.campusassist.data.CampusService
import com.example.campusassist.data.Persona
import com.example.campusassist.data.Spotlight
import com.example.campusassist.ui.HomeViewModel
import com.example.campusassist.ui.components.CampusCard
import com.example.campusassist.ui.components.CampusSearchField
import com.example.campusassist.ui.components.ChoiceChipRow
import com.example.campusassist.ui.components.EmptyState
import com.example.campusassist.ui.components.IconBox
import com.example.campusassist.ui.components.SectionHeader
import com.example.campusassist.ui.components.TagPill
import com.example.campusassist.ui.components.colors
import com.example.campusassist.util.dialNumber

/** Filters the dashboard "Frequently Searched" list dynamically based on office matching. */
internal fun servicesForChip(chip: String): List<CampusService> {
    if (chip.equals("All", ignoreCase = true)) {
        return CampusData.frequentServiceIds.mapNotNull { CampusData.service(it) }
    }
    val matchingOffice = CampusData.offices.find { office ->
        office.id.equals(chip, ignoreCase = true) ||
        office.name.equals(chip, ignoreCase = true) ||
        office.name.contains(chip, ignoreCase = true) ||
        office.department.contains(chip, ignoreCase = true)
    }
    return if (matchingOffice != null) {
        CampusData.services.filter { it.officeId == matchingOffice.id }
    } else {
        CampusData.services.filter { it.officeName.contains(chip, ignoreCase = true) }
    }
}

/**
 * Screen: Home dashboard where users view offline status, search the campus, access hub tiles, pinned offices, recent searches, audience persona spotlight, and frequently searched service chips.
 * States: Loaded (populated with hub tiles, pins, recent searches, spotlight, and services), Empty (when selected filter has no services), Error (data integrity warning banner if database anomalies exist).
 * Connects to: Search (Routes.SEARCH), University Map (Routes.MAP), Offices Directory (Routes.OFFICES), Services Procedures (Routes.SERVICES), Emergency (Routes.EMERGENCY), Office Detail (Routes.OFFICE_DETAIL).
 * UI track: Stateful root dashboard hoisting search query (rememberSaveable), filter chip selection (HomeViewModel), and persona selection (HomeViewModel). Uses Material 3 LazyColumn, CampusCard, SegmentedButton, ModalBottomSheet, and AssistChips.
 * Logic track: Collected via HomeViewModel (StateFlow via SavedStateHandle) and CampusViewModel (collectAsStateWithLifecycle for user data and Room repository flows).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onSearch: (String) -> Unit,
    onOpenMap: () -> Unit,
    onOpenOffices: () -> Unit,
    onOpenServices: (serviceId: String?) -> Unit,
    onOpenEmergency: () -> Unit,
    onOpenOffice: (officeId: String) -> Unit,
    contentPadding: PaddingValues,
    bookmarks: Set<String> = emptySet(),
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory),
    campusViewModel: CampusViewModel = viewModel(factory = CampusViewModel.Factory)
) {
    val context = LocalContext.current
    // [STATE] Local search query text hoisted in rememberSaveable to survive configuration rotation.
    var query by rememberSaveable { mutableStateOf("") }
    // [STATE] UI states collected from ViewModels using collectAsStateWithLifecycle.
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val campusUiState by campusViewModel.uiState.collectAsStateWithLifecycle()
    var bannerDismissed by rememberSaveable { mutableStateOf(false) }

    val selectedChip = uiState.selectedChip
    val persona = uiState.persona
    var showGuide by rememberSaveable { mutableStateOf(false) }
    // [LOGIC] Dynamically filters services based on selected category chip.
    val quickServices = remember(selectedChip) { servicesForChip(selectedChip) }

    LazyColumn(
        modifier = modifier,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Spacer(Modifier.height(4.dp)) }

        // [UI] Conditional data integrity problem banner rendered if validator detected anomalies.
        if (campusUiState.hasDataProblems && !bannerDismissed) {
            item {
                DataIntegrityBanner(
                    onDismiss = { bannerDismissed = true },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        item { OfflineStatusCard(Modifier.padding(horizontal = 16.dp)) }

        // 1. Search bar on top
        item {
            CampusSearchField(
                query = query,
                onQueryChange = { query = it },
                placeholder = stringResource(R.string.search_placeholder),
                // [DEMO] Tap search action -> sanitizeQuery() -> onSearch callback -> navigates to Search screen.
                onSearch = { val s = sanitizeQuery(it); if (s.isNotBlank()) onSearch(s) },
                modifier = Modifier.padding(horizontal = 16.dp),
                trailingAction = {
                    IconButton(onClick = { val s = sanitizeQuery(query); if (s.isNotBlank()) onSearch(s) }) {
                        Icon(Icons.Filled.Tune, contentDescription = stringResource(R.string.search_placeholder))
                    }
                }
            )
        }

        // 2. Quick-action cards (Explore Hub)
        item {
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(title = stringResource(R.string.explore_hub), trailing = stringResource(R.string.instant_access))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    HubTile(
                        icon = Icons.Filled.Map,
                        title = stringResource(R.string.university_map),
                        description = stringResource(R.string.university_map_desc),
                        container = MaterialTheme.colorScheme.tertiaryContainer,
                        tint = MaterialTheme.colorScheme.tertiary,
                        // [DEMO] Tap map tile -> onOpenMap() -> navigates to University Map tab.
                        onClick = onOpenMap,
                        modifier = Modifier.weight(1f)
                    )
                    HubTile(
                        icon = Icons.Filled.CorporateFare,
                        title = stringResource(R.string.offices_directory),
                        description = stringResource(R.string.offices_directory_desc),
                        container = MaterialTheme.colorScheme.surfaceContainerHighest,
                        tint = MaterialTheme.colorScheme.primary,
                        // [DEMO] Tap offices tile -> onOpenOffices() -> navigates to Offices tab.
                        onClick = onOpenOffices,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    HubTile(
                        icon = Icons.Filled.Task,
                        title = stringResource(R.string.campus_services),
                        description = stringResource(R.string.campus_services_desc),
                        container = MaterialTheme.colorScheme.secondaryContainer,
                        tint = MaterialTheme.colorScheme.secondary,
                        // [DEMO] Tap services tile -> onOpenServices() -> navigates to Services tab.
                        onClick = { onOpenServices(null) },
                        modifier = Modifier.weight(1f)
                    )
                    HubTile(
                        icon = Icons.Filled.Emergency,
                        title = stringResource(R.string.emergency_help),
                        description = stringResource(R.string.emergency_help_desc),
                        container = MaterialTheme.colorScheme.errorContainer,
                        tint = MaterialTheme.colorScheme.error,
                        // [DEMO] Tap emergency tile -> onOpenEmergency() -> navigates to Emergency tab.
                        onClick = onOpenEmergency,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    HubTile(
                        icon = Icons.Filled.TravelExplore,
                        title = stringResource(R.string.campus_guide),
                        description = stringResource(R.string.campus_guide_desc),
                        container = Color(0xFFFFDCC3),
                        tint = Color(0xFF6E3900),
                        // [DEMO] Tap campus guide tile -> opens bottom sheet.
                        onClick = { showGuide = true },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 3. Pinned offices
        val pinned = bookmarks.mapNotNull { CampusData.office(it) }
        if (pinned.isNotEmpty()) {
            item {
                Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader(title = "Pinned Offices", trailing = "${pinned.size} Pinned")
                    CampusCard(contentPadding = PaddingValues(vertical = 4.dp)) {
                        pinned.forEachIndexed { index, office ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    // [DEMO] Tap pinned office -> onOpenOffice() -> navigates to Office Detail screen.
                                    .clickable { onOpenOffice(office.id) }
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconBox(icon = office.icon, size = 36.dp, iconSize = 18.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(office.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(office.department, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.outline)
                            }
                            if (index < pinned.lastIndex) {
                                HorizontalDivider(modifier = Modifier.padding(start = 64.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh)
                            }
                        }
                    }
                }
            }
        }

        // 4. Recent searches
        if (uiState.recentSearches.isNotEmpty()) {
            item {
                Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader(title = "Recent Searches", trailing = "${uiState.recentSearches.size} Recent")
                    CampusCard(contentPadding = PaddingValues(vertical = 4.dp)) {
                        uiState.recentSearches.forEachIndexed { index, search ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    // [DEMO] Tap recent search item -> onSearch() -> navigates to Search screen with query.
                                    .clickable { onSearch(search) }
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.History, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(12.dp))
                                Text(search, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                Icon(Icons.Filled.NorthEast, contentDescription = null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(16.dp))
                            }
                            if (index < uiState.recentSearches.lastIndex) {
                                HorizontalDivider(modifier = Modifier.padding(start = 48.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh)
                            }
                        }
                    }
                }
            }
        }

        // Persona & Spotlight
        item {
            PersonaSelector(
                selected = persona,
                onSelected = viewModel::onPersonaSelected,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        item {
            val spotlight = CampusData.spotlights[persona] ?: CampusData.spotlights.values.first()
            SpotlightCard(
                spotlight = spotlight,
                // [DEMO] Tap spotlight view route -> onViewRoute() -> navigates to office detail.
                onViewRoute = { onOpenOffice(spotlight.officeId) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Frequently Searched Filter & List
        item {
            ChoiceChipRow(
                items = CampusData.dashboardChips,
                selected = selectedChip,
                onSelected = viewModel::onChipSelected,
                label = { it },
                showCheckWhenSelected = true
            )
        }
        item {
            SectionHeader(
                title = stringResource(R.string.frequently_searched),
                trailing = stringResource(R.string.view_all),
                onTrailingClick = { onOpenServices(null) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        if (quickServices.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Filled.SearchOff,
                    title = stringResource(R.string.nothing_under, selectedChip),
                    message = stringResource(R.string.try_another_filter),
                    actionLabel = stringResource(R.string.show_all),
                    onAction = { viewModel.onChipSelected("All") }
                )
            }
        } else {
            item {
                CampusCard(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    quickServices.forEachIndexed { index, service ->
                        QuickServiceRow(service = service, onClick = { onOpenServices(service.id) })
                        if (index < quickServices.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 68.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                        }
                    }
                }
            }
        }
        item {
            HotlineQuickCard(
                onDial = { context.dialNumber(it) },
                onOpenEmergency = onOpenEmergency,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        item { Spacer(Modifier.height(8.dp)) }
    }

    if (showGuide) {
        ModalBottomSheet(onDismissRequest = { showGuide = false }) {
            CampusGuideSheet()
        }
    }
}

@Composable
private fun OfflineStatusCard(modifier: Modifier = Modifier) {
    CampusCard(modifier = modifier, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBox(
                icon = Icons.Filled.CloudDone,
                container = MaterialTheme.colorScheme.secondaryContainer,
                content = MaterialTheme.colorScheme.secondary,
                shape = CircleShape
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.offline_guide_title), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.offline_guide_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                stringResource(R.string.status_ready),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondary,
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.secondary, RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PersonaSelector(selected: Persona, onSelected: (Persona) -> Unit, modifier: Modifier = Modifier) {
    val personas = Persona.entries
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        personas.forEachIndexed { index, persona ->
            SegmentedButton(
                selected = persona == selected,
                onClick = { onSelected(persona) },
                shape = SegmentedButtonDefaults.itemShape(index, personas.size),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = MaterialTheme.colorScheme.primary,
                    activeContentColor = MaterialTheme.colorScheme.onPrimary,
                    inactiveContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                ),
                icon = {}
            ) {
                Text(persona.label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
            }
        }
    }
}

@Composable
private fun HubTile(
    icon: ImageVector,
    title: String,
    description: String,
    container: Color,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    CampusCard(modifier = modifier, onClick = onClick) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            IconBox(icon = icon, container = container, content = tint)
            Icon(
                Icons.Filled.NorthEast,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(2.dp))
        Text(
            description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            minLines = 2,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SpotlightCard(spotlight: Spotlight, onViewRoute: () -> Unit, modifier: Modifier = Modifier) {
    CampusCard(modifier = modifier, color = MaterialTheme.colorScheme.primaryContainer) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(
                stringResource(R.string.navigator_insight),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondaryContainer,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(spotlight.location, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
        Text(spotlight.title, style = MaterialTheme.typography.headlineSmall, color = Color.White)
        Spacer(Modifier.height(4.dp))
        Text(spotlight.description, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(
                onClick = onViewRoute,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            ) {
                Icon(Icons.AutoMirrored.Filled.DirectionsWalk, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.view_route))
            }
            Spacer(Modifier.width(12.dp))
            Text(spotlight.walkTime, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
        }
    }
}

@Composable
private fun QuickServiceRow(service: CampusService, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        androidx.compose.material3.Surface(
            onClick = onClick,
            color = Color.Transparent,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconBox(icon = service.icon)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            service.title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(Modifier.width(6.dp))
                        TagPill(service.quickBadge)
                    }
                    Text(
                        service.quickLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.outline)
            }
        }
    }
}

@Composable
private fun HotlineQuickCard(onDial: (String) -> Unit, onOpenEmergency: () -> Unit, modifier: Modifier = Modifier) {
    CampusCard(modifier = modifier, color = MaterialTheme.colorScheme.errorContainer) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Call, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.instant_campus_hotlines), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onErrorContainer)
                Text(stringResource(R.string.hotlines_subtitle), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
            }
            androidx.compose.material3.TextButton(onClick = onOpenEmergency) {
                Text(stringResource(R.string.emergency), color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            HotlineMini(Icons.Filled.Shield, stringResource(R.string.security), "8888", onDial, Modifier.weight(1f))
            HotlineMini(Icons.Filled.LocalHospital, stringResource(R.string.clinic), "7777", onDial, Modifier.weight(1f))
        }
    }
}

@Composable
private fun HotlineMini(icon: ImageVector, label: String, ext: String, onDial: (String) -> Unit, modifier: Modifier = Modifier) {
    CampusCard(modifier = modifier, contentPadding = PaddingValues(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.ext_format, ext), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            FilledIconButton(
                onClick = { onDial(ext) },
                modifier = Modifier.size(36.dp),
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.Filled.Phone, contentDescription = "Call $label", modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun CampusGuideSheet() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(stringResource(R.string.campus_guide), style = MaterialTheme.typography.headlineSmall)
        Text(
            stringResource(R.string.quick_answers_stored),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        CampusData.guideTopics.forEach { topic ->
            CampusCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
                Row(verticalAlignment = Alignment.Top) {
                    val tone = com.example.campusassist.data.Tone.TERTIARY.colors()
                    IconBox(icon = topic.icon, container = tone.container, content = tone.content)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(topic.title, style = MaterialTheme.typography.titleMedium)
                        Text(topic.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        Box(Modifier.height(8.dp))
    }
}

@Composable
private fun DataIntegrityBanner(onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    CampusCard(modifier = modifier, color = MaterialTheme.colorScheme.errorContainer) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = stringResource(R.string.data_integrity_warning),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = stringResource(R.string.action_dismiss),
                    tint = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}
