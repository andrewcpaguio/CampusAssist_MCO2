package com.example.campusassist.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.ContactMail
import androidx.compose.material.icons.filled.CrisisAlert
import androidx.compose.material.icons.filled.Diversity3
import androidx.compose.material.icons.filled.Domain
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.ManageSearch
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.campusassist.data.CampusData
import com.example.campusassist.data.Office
import com.example.campusassist.data.OfficeCategory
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
import com.example.campusassist.util.dialNumber
import com.example.campusassist.util.rememberCurrentTime
import com.example.campusassist.util.sendEmail

/** Null = "All Desks". */
private val officeFilters: List<OfficeCategory?> = listOf(null) + OfficeCategory.entries

private fun OfficeCategory?.icon(): ImageVector = when (this) {
    null -> Icons.Filled.Apps
    OfficeCategory.ACADEMIC -> Icons.Filled.School
    OfficeCategory.STUDENT_AFFAIRS -> Icons.Filled.Diversity3
    OfficeCategory.ADMINISTRATIVE -> Icons.Filled.AccountBalance
    OfficeCategory.HEALTH_SAFETY -> Icons.Filled.LocalHospital
    OfficeCategory.FACILITIES -> Icons.Filled.Handyman
}

/**
 * Screen: Offices Directory where users browse, search, and filter campus offices and desks by category, view operating hours and room locations, bookmark offices, and open office profile bottom sheets or details.
 * States: Loaded (populated office cards list), Empty (no matching campus offices for query/category), Error (none, local offline cache).
 * Connects to: Office Detail (Routes.OFFICE_DETAIL).
 * UI track: Stateful screen hoisting query (rememberSaveable), category filter (rememberSaveable), and office profile sheet preview (rememberSaveable). Uses Material 3 LazyColumn, ChoiceChipRow, CampusCard, OfficeCard, and ModalBottomSheet.
 * Logic track: Local derived state with remember(query, category), Room bookmark toggle callbacks via CampusViewModel.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfficesScreen(
    bookmarks: Set<String>,
    onToggleBookmark: (String) -> Unit,
    onOpenOffice: (String) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    // [STATE] Search query and category filter hoisted in rememberSaveable to survive rotation.
    var query by rememberSaveable { mutableStateOf("") }
    var categoryName by rememberSaveable { mutableStateOf<String?>(null) }
    // [STATE] Selected office ID for quick profile bottom sheet preview.
    var previewOfficeId by rememberSaveable { mutableStateOf<String?>(null) }
    val category = categoryName?.let { OfficeCategory.valueOf(it) }

    // [LOGIC] Derived state: recomputed only when query or category changes.
    val results = remember(query, category) {
        CampusData.offices.filter { office ->
            office.matches(query) && (category == null || category in office.categories)
        }
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CampusSearchField(
                query = query,
                // [DEMO] Type query -> updates query state -> filters office list.
                onQueryChange = { query = it },
                placeholder = "Search offices, desks, or services…",
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp)
            )
        }
        item {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.CloudDone, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    "Offline Cache: ${CampusData.offices.size} Campus Desks • Updated Today, 07:30 AM",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Icon(Icons.Filled.Sync, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
            }
        }
        item {
            ChoiceChipRow(
                items = officeFilters,
                selected = category,
                // [DEMO] Tap category filter chip -> updates categoryName state -> filters offices.
                onSelected = { categoryName = it?.name },
                label = { it?.label ?: "All Desks" },
                icon = { it.icon() },
                selectedContainer = MaterialTheme.colorScheme.primary,
                selectedContent = MaterialTheme.colorScheme.onPrimary
            )
        }
        // [EDGE] Empty state shown when filter yields no matching campus offices.
        if (results.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Filled.ManageSearch,
                    title = "No matching campus offices",
                    message = "We couldn't find any desk matching that query in our offline directory cache.",
                    actionLabel = "Reset Filters & Search",
                    // [DEMO] Tap reset filters -> query and category cleared.
                    onAction = { query = ""; categoryName = null }
                )
            }
        } else {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Showing ${results.size} Essential Student Desks",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        "Tap cards for fast actions",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            items(results, key = { it.id }) { office ->
                OfficeCard(
                    office = office,
                    isBookmarked = office.id in bookmarks,
                    // [DEMO] Tap bookmark icon -> onToggleBookmark() -> Room DB update -> Flow updates UI.
                    onToggleBookmark = { onToggleBookmark(office.id) },
                    // [DEMO] Tap card directions -> onOpen() -> navigates to Office Detail.
                    onOpen = { onOpenOffice(office.id) },
                    // [DEMO] Tap details button -> onPreview() -> opens ModalBottomSheet profile.
                    onPreview = { previewOfficeId = office.id },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }

    val preview = previewOfficeId?.let { CampusData.office(it) }
    if (preview != null) {
        ModalBottomSheet(
            onDismissRequest = { previewOfficeId = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            OfficeProfileSheet(
                office = preview,
                onOpenFull = {
                    previewOfficeId = null
                    onOpenOffice(preview.id)
                }
            )
        }
    }
}

/**
 * Stateless office card composable displaying office name, location tags, schedule, expandable rooms by floor, and action buttons (Call, Directions, Details).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OfficeCard(
    office: Office,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onOpen: () -> Unit,
    onPreview: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    // [STATE] Expandable rooms by floor state hoisted per office ID in rememberSaveable.
    var roomsExpanded by rememberSaveable(office.id) { mutableStateOf(false) }

    CampusCard(modifier = modifier, onClick = onOpen) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FlowRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TagPill(office.locationTag, shape = RoundedCornerShape(6.dp))
                TagPill(office.highlightTag, shape = RoundedCornerShape(6.dp))
            }
            IconButton(
                onClick = onToggleBookmark,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Icon(
                    if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                    contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark office",
                    tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(office.name, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(6.dp))
        IconTextRow(icon = Icons.Filled.Place, text = office.address)
        Spacer(Modifier.height(4.dp))
        IconTextRow(
            icon = Icons.Filled.Schedule,
            text = "Hours: ${office.hours.label}",
            trailing = office.hours.note?.let { note ->
                { TagPill(Tag(note, tone = Tone.SECONDARY)) }
            }
        )
        if (office.emergencyLine != null) {
            Spacer(Modifier.height(4.dp))
            IconTextRow(icon = Icons.Filled.CrisisAlert, text = office.emergencyLine, tint = MaterialTheme.colorScheme.error, textColor = MaterialTheme.colorScheme.error)
        }

        if (office.rooms.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainerHigh)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    // [DEMO] Tap rooms header -> toggles roomsExpanded state -> expands rooms list.
                    .clickable { roomsExpanded = !roomsExpanded }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Domain, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "Rooms by Floor (${office.rooms.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Icon(
                    if (roomsExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = "Toggle rooms"
                )
            }
            AnimatedVisibility(visible = roomsExpanded) {
                Column(Modifier.padding(top = 8.dp)) {
                    val hasSections = office.rooms.any { !it.section.isNullOrBlank() }
                    if (hasSections) {
                        val groupedBySection = office.rooms.groupBy { it.section ?: "General" }
                        groupedBySection.forEach { (sectionName, sectionRooms) ->
                            Text(
                                sectionName,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            val groupedByFloor = sectionRooms.groupBy { it.floor ?: "Floor not specified" }
                            groupedByFloor.forEach { (floorName, floorRooms) ->
                                Text(
                                    "• $floorName",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(start = 4.dp)
                                )
                                floorRooms.forEach { room ->
                                    Text(
                                        "  - ${room.name}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                        }
                    } else {
                        val groupedByFloor = office.rooms.groupBy { it.floor ?: "Floor not specified" }
                        groupedByFloor.forEach { (floorName, floorRooms) ->
                            Text(
                                floorName,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            floorRooms.forEach { room ->
                                Text(
                                    "  - ${room.name}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            val hasPhone = office.phoneNumber.isNotBlank() && office.phoneNumber != "TODO"
            if (hasPhone) {
                OutlinedButton(
                    // [DEMO] Tap Call button -> dialNumber() intent launched.
                    onClick = { context.dialNumber(office.phoneNumber) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Call, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Call")
                }
            }
            Button(
                onClick = onOpen,
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Filled.Navigation, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Directions")
            }
            FilledTonalButton(
                onClick = onPreview,
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Filled.Info, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Details")
            }
        }
    }
}

/**
 * Bottom sheet content showing quick office profile overview with direct action buttons.
 */
@Composable
private fun OfficeProfileSheet(office: Office, onOpenFull: () -> Unit) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBox(icon = office.icon, size = 48.dp)
            Spacer(Modifier.width(12.dp))
            Column {
                Text("Office Profile", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                Text(office.name, style = MaterialTheme.typography.titleLarge)
                Text(office.department, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (office.address.isNotBlank() && office.address != "TODO") {
            ProfileRow(Icons.Filled.Place, "Precise Location", office.address)
        }
        if (office.hours.label.isNotBlank() && office.hours.label != "TODO") {
            ProfileRow(
                Icons.Filled.Alarm, "Operating Hours", office.hours.label,
                extra = if (office.hours.isOpenAt(rememberCurrentTime())) "Open now • Offline verification confirmed" else "Currently closed • Offline verification confirmed"
            )
        }
        val hasPhone = office.phoneNumber.isNotBlank() && office.phoneNumber != "TODO"
        val hasEmail = office.email.isNotBlank() && office.email != "TODO"
        if (hasPhone || hasEmail) {
            ProfileRow(Icons.Filled.Call, "Direct Telephony & Inquiries", listOfNotNull(office.email.takeIf { hasEmail }, office.phoneLabel.takeIf { hasPhone }).joinToString(" • "))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (hasPhone) {
                    // [DEMO] Tap Call Desk -> dialNumber() intent launched.
                    OutlinedButton(onClick = { context.dialNumber(office.phoneNumber) }, modifier = Modifier.weight(1f)) {
                        Text("Call Desk")
                    }
                }
                if (hasEmail) {
                    // [DEMO] Tap Email -> sendEmail() intent launched.
                    OutlinedButton(onClick = { context.sendEmail(office.email, "Inquiry") }, modifier = Modifier.weight(1f)) {
                        Text("Email")
                    }
                }
            }
        }
        if (office.wayfindingNote.isNotBlank() && office.wayfindingNote != "TODO") {
            CampusCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
                Overline("Campus Wayfinding Note")
                Spacer(Modifier.height(4.dp))
                Text(office.wayfindingNote, style = MaterialTheme.typography.bodyMedium)
            }
        }
        if (office.rooms.isNotEmpty()) {
            CampusCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
                Overline("Rooms by Floor")
                Spacer(Modifier.height(6.dp))
                val hasSections = office.rooms.any { !it.section.isNullOrBlank() }
                if (hasSections) {
                    val groupedBySection = office.rooms.groupBy { it.section ?: "General" }
                    groupedBySection.forEach { (sectionName, sectionRooms) ->
                        Text(
                            sectionName,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(2.dp))
                        val groupedByFloor = sectionRooms.groupBy { it.floor ?: "Floor not specified" }
                        groupedByFloor.forEach { (floorName, floorRooms) ->
                            Text(
                                "• $floorName",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                            floorRooms.forEach { room ->
                                Text(
                                    "  - ${room.name}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                    }
                } else {
                    val groupedByFloor = office.rooms.groupBy { it.floor ?: "Floor not specified" }
                    groupedByFloor.forEach { (floorName, floorRooms) ->
                        Text(
                            floorName,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(2.dp))
                        val groupedBySection = floorRooms.groupBy { it.section }
                        groupedBySection.forEach { (sectionName, sectionRooms) ->
                            if (!sectionName.isNullOrBlank()) {
                                Text(
                                    "• $sectionName",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(start = 6.dp)
                                )
                            }
                            sectionRooms.forEach { room ->
                                Text(
                                    "  - ${room.name}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                    }
                }
            }
        }
        Button(onClick = onOpenFull, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.Map, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Open Full Details & Route")
        }
    }
}

@Composable
private fun ProfileRow(icon: ImageVector, label: String, value: String, extra: String? = null) {
    Row(verticalAlignment = Alignment.Top) {
        IconBox(icon = icon, size = 36.dp, iconSize = 18.dp)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            extra?.let {
                Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
            }
        }
    }
}
