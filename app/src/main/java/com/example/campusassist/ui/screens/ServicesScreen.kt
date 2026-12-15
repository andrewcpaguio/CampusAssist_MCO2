package com.example.campusassist.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.ManageSearch
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.PinDrop
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.campusassist.data.CampusData
import com.example.campusassist.data.CampusService
import com.example.campusassist.data.ServiceCategory
import com.example.campusassist.data.Tag
import com.example.campusassist.data.Tone
import com.example.campusassist.ui.components.CampusCard
import com.example.campusassist.ui.components.CampusSearchField
import com.example.campusassist.ui.components.ChoiceChipRow
import com.example.campusassist.ui.components.EmptyState
import com.example.campusassist.ui.components.IconBox
import com.example.campusassist.ui.components.NumberedStep
import com.example.campusassist.ui.components.Overline
import com.example.campusassist.ui.components.TagPill

/** Formats unique key used to store a checked requirement in Room: "serviceId#requirementId". */
fun requirementKey(serviceId: String, requirementId: String) = "$serviceId#$requirementId"

private const val HEADER_ITEMS = 3

/**
 * Screen: Services screen where users explore campus services and procedures, track document requirements with a live progress bar, check off items stored in Room database, and view clearance routes.
 * States: Loaded (populated service list with checklist items), Empty (no matching campus services for query/category), Error (none, offline cache).
 * Connects to: Office Detail (Routes.OFFICE_DETAIL), Multi-stop map dialog.
 * UI track: Stateful screen hoisting search query (rememberSaveable), category filter (rememberSaveable), expanded service IDs (rememberSaveable), and target service auto-scroll (LaunchedEffect with rememberLazyListState). Uses Material 3 LazyColumn, ChoiceChipRow, Checkbox, LinearProgressIndicator, and AlertDialog.
 * Logic track: Room Flow queries observing checked requirements via checkedRequirements set, suspend callbacks for requirement toggling (onToggleRequirement), auto-scrolling with LaunchedEffect(initialServiceId).
 */
@Composable
fun ServicesScreen(
    initialServiceId: String?,
    checkedRequirements: Set<String>,
    onToggleRequirement: (String) -> Unit,
    onOpenOffice: (String) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    // [STATE] Search query, category filter, and expanded service IDs hoisted in rememberSaveable.
    var query by rememberSaveable { mutableStateOf("") }
    var categoryName by rememberSaveable { mutableStateOf<String?>(null) }
    var expandedIds by rememberSaveable {
        mutableStateOf(listOfNotNull(initialServiceId ?: CampusData.services.first().id))
    }
    var mapService by rememberSaveable { mutableStateOf<String?>(null) }
    val category = categoryName?.let { ServiceCategory.valueOf(it) }
    // [LOGIC] Derived state: filters services based on query and category.
    val results = remember(query, category) {
        CampusData.services.filter { it.matches(query) && (category == null || it.category == category) }
    }
    val listState = rememberLazyListState()

    // [LOGIC] LaunchedEffect auto-scrolls to target service item when opened from dashboard with initialServiceId.
    LaunchedEffect(initialServiceId) {
        val index = results.indexOfFirst { it.id == initialServiceId }
        if (index >= 0) listState.animateScrollToItem(index + HEADER_ITEMS)
    }

    LazyColumn(
        state = listState,
        modifier = modifier,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CampusSearchField(
                query = query,
                // [DEMO] Type query -> updates query state -> filters service list.
                onQueryChange = { query = it },
                placeholder = "Search ID, transcript, clearance…",
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp)
            )
        }
        item {
            CampusCard(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CloudSync, null, tint = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.width(8.dp))
                    Text("Offline Checklist Ready", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    TagPill(Tag("SAVED", tone = Tone.SECONDARY))
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "View requirements offline before visiting offices to save time, dodge queues, and verify forms anytime.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item {
            val filters: List<ServiceCategory?> = listOf(null) + ServiceCategory.entries
            ChoiceChipRow(
                items = filters,
                selected = category,
                // [DEMO] Tap service category chip -> updates categoryName state -> filters services.
                onSelected = { categoryName = it?.name },
                label = { it?.label ?: "All Services" },
                icon = { if (it == null) Icons.Filled.DoneAll else null }
            )
        }
        // [EDGE] Empty state shown when filter yields no matching services.
        if (results.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Filled.ManageSearch,
                    title = "No services found",
                    message = "Try searching for different keywords like 'ID', 'Transcript', 'Health', or 'Clearance'.",
                    actionLabel = "Clear Filters",
                    // [DEMO] Tap Clear Filters -> query and category cleared.
                    onAction = { query = ""; categoryName = null }
                )
            }
        }
        items(results, key = { it.id }) { service ->
            ServiceCard(
                service = service,
                expanded = service.id in expandedIds,
                // [DEMO] Tap service card -> toggles expandedIds state -> expands service details.
                onToggleExpanded = {
                    expandedIds = if (service.id in expandedIds) expandedIds - service.id else expandedIds + service.id
                },
                checkedRequirements = checkedRequirements,
                onToggleRequirement = onToggleRequirement,
                onOpenOffice = onOpenOffice,
                // [DEMO] Tap Multi-Stop Campus Navigation Map -> mapService = service.id -> opens route dialog.
                onShowMap = { mapService = service.id },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        item { Spacer(Modifier.height(8.dp)) }
    }

    mapService?.let { CampusData.service(it) }?.let { service ->
        AlertDialog(
            onDismissRequest = { mapService = null },
            icon = { Icon(Icons.Filled.Map, null) },
            title = { Text("Multi-Stop Route") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    service.clearanceRoute.forEachIndexed { i, step ->
                        val office = step.officeId?.let { CampusData.office(it) }
                        Text("${i + 1}. ${step.title.substringAfter(". ")}", fontWeight = FontWeight.SemiBold)
                        office?.let {
                            Text(it.floor, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { mapService = null }) { Text("Close") } }
        )
    }
}

/**
 * Service card composable rendering service summary, duration/fee tags, and expanding to show single-office checklist requirements or multi-stop clearance route.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ServiceCard(
    service: CampusService,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    checkedRequirements: Set<String>,
    onToggleRequirement: (String) -> Unit,
    onOpenOffice: (String) -> Unit,
    onShowMap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rotation by animateFloatAsState(if (expanded) 180f else 0f, label = "chevron")
    CampusCard(modifier = modifier, onClick = onToggleExpanded) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBox(icon = service.icon, size = 44.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(service.title, style = MaterialTheme.typography.titleLarge)
                Text(service.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Filled.ExpandMore, if (expanded) "Collapse" else "Expand", modifier = Modifier.rotate(rotation))
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            TagPill(service.durationTag)
            TagPill(Tag(service.fee, Icons.Filled.Payments, Tone.PRIMARY))
        }
        AnimatedVisibility(visible = expanded) {
            Column(Modifier.padding(top = 12.dp)) {
                if (service.isMultiOffice) {
                    MultiOfficeContent(service, onOpenOffice, onShowMap)
                } else {
                    SingleOfficeContent(service, checkedRequirements, onToggleRequirement, onOpenOffice)
                }
            }
        }
    }
}

/**
 * Content for single-office services displaying office location, interactive requirement checklist with live progress bar stored in Room, and step-by-step procedure.
 */
@Composable
private fun SingleOfficeContent(
    service: CampusService,
    checkedRequirements: Set<String>,
    onToggleRequirement: (String) -> Unit,
    onOpenOffice: (String) -> Unit
) {
    CampusCard(color = MaterialTheme.colorScheme.surfaceContainerLow, contentPadding = PaddingValues(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(service.officeIcon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(service.officeName, style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.PinDrop, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(service.locationNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            FilledTonalIconButton(
                // [DEMO] Tap office location button -> onOpenOffice() -> navigates to Office Detail.
                onClick = { onOpenOffice(service.officeId) }
            ) {
                Icon(Icons.Filled.NearMe, contentDescription = "Open ${service.officeName}")
            }
        }
    }
    Spacer(Modifier.height(14.dp))

    val readyCount = service.requirements.count { requirementKey(service.id, it.id) in checkedRequirements }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Checklist, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text("Required Documents", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        TagPill(Tag("$readyCount / ${service.requirements.size} ready", tone = if (readyCount == service.requirements.size) Tone.SECONDARY else Tone.NEUTRAL))
    }
    Spacer(Modifier.height(6.dp))
    // [UI] Linear progress bar reflecting completion ratio of requirements checked off in Room database.
    LinearProgressIndicator(
        progress = { if (service.requirements.isEmpty()) 0f else readyCount / service.requirements.size.toFloat() },
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.secondary,
        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
    )
    Spacer(Modifier.height(4.dp))
    service.requirements.forEach { requirement ->
        val key = requirementKey(service.id, requirement.id)
        val checked = key in checkedRequirements
        Row(
            modifier = Modifier
                .fillMaxWidth()
                // [DEMO] Tap requirement checkbox -> onToggleRequirement(key) -> Room insert/delete -> UI progress updates.
                .toggleable(value = checked, role = Role.Checkbox, onValueChange = { onToggleRequirement(key) }),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = null,
                modifier = Modifier.padding(12.dp),
                colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.secondary)
            )
            Text(
                requirement.text,
                style = MaterialTheme.typography.bodyMedium,
                textDecoration = if (checked) TextDecoration.LineThrough else null,
                color = if (checked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
            )
        }
    }
    HorizontalDivider(Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh)
    Overline("Step-by-Step Procedure")
    Spacer(Modifier.height(10.dp))
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        service.steps.forEachIndexed { i, step -> NumberedStep(i + 1, step) }
    }
}

/**
 * Content for multi-office services displaying involved offices, sequential clearance route steps, and button to view multi-stop navigation map.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MultiOfficeContent(service: CampusService, onOpenOffice: (String) -> Unit, onShowMap: () -> Unit) {
    Overline("Offices Involved")
    Spacer(Modifier.height(6.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        service.involvedOffices.forEach { TagPill(it) }
    }
    Spacer(Modifier.height(14.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.AccountTree, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text("Sequential Clearance Route", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        TagPill(Tag("Follow Order", tone = Tone.TERTIARY))
    }
    Spacer(Modifier.height(10.dp))
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        service.clearanceRoute.forEachIndexed { i, step ->
            NumberedStep(
                number = i + 1,
                step = step,
                badgeColor = MaterialTheme.colorScheme.secondary,
                trailing = step.officeId?.let { officeId ->
                    {
                        IconButton(
                            // [DEMO] Tap office pin on clearance route -> onOpenOffice() -> navigates to Office Detail.
                            onClick = { onOpenOffice(officeId) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Filled.PinDrop, contentDescription = "Locate office", tint = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            )
        }
    }
    Spacer(Modifier.height(14.dp))
    FilledTonalButton(onClick = onShowMap, modifier = Modifier.fillMaxWidth()) {
        Icon(Icons.Filled.Map, null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text("View Multi-Stop Campus Navigation Map")
    }
}
