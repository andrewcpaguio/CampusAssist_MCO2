package com.example.campusassist.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Domain
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.PersonPin
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.campusassist.data.CampusData
import com.example.campusassist.data.HandledService
import com.example.campusassist.data.Office
import com.example.campusassist.data.Tag
import com.example.campusassist.data.Tone
import com.example.campusassist.ui.components.CampusCard
import com.example.campusassist.ui.components.EmptyState
import com.example.campusassist.ui.components.IconBox
import com.example.campusassist.ui.components.NumberedStep
import com.example.campusassist.ui.components.Overline
import com.example.campusassist.ui.components.PulsingDot
import com.example.campusassist.ui.components.SectionHeader
import com.example.campusassist.ui.components.TagPill
import com.example.campusassist.util.dialNumber
import com.example.campusassist.util.canResolveEmail
import com.example.campusassist.util.sendEmail
import com.example.campusassist.util.rememberCurrentTime
import com.example.campusassist.util.shareText
import com.example.campusassist.util.toggle
import androidx.compose.ui.res.stringResource
import com.example.campusassist.R
import androidx.compose.material3.OutlinedButton

/**
 * Screen: Office Detail view showing complete information for a selected campus office, including direct directory contacts, operating schedule with open/closed status indicator, landmark notes, rooms by floor, handled services with expandable descriptions, wayfinding route steps, floor diagrams, and report-wrong-information email generator.
 * States: Loaded (complete office details), Empty / Not Found (when officeId is invalid or missing).
 * Connects to: Back navigation, Staff Edit hours (Routes.STAFF_EDIT), email draft intent (sendEmail), phone dialer intent (dialNumber).
 * UI track: Stateful detail screen hoisting expanded services state (rememberSaveable), floor diagram dialog (rememberSaveable), and bookmark status. Uses Material 3 LazyColumn, CampusCard, ScheduleCard, LandmarkCard, HandledServiceItem, and AlertDialog.
 * Logic track: Immutable office lookup via CampusData.office(officeId), Room bookmark operations, coroutines for intent launching.
 */
@Composable
fun OfficeDetailScreen(
    officeId: String,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    isStaffSessionActive: Boolean = false,
    onEditHours: (() -> Unit)? = null
) {
    // [LOGIC] Looks up immutable static office data by ID.
    val office = remember(officeId) { CampusData.office(officeId) }
    // [EDGE] Handles missing or invalid office ID gracefully by showing EmptyState.
    if (office == null) {
        EmptyState(
            icon = Icons.Filled.SearchOff,
            title = "Office not found",
            message = "This office is not in the offline directory.",
            actionLabel = "Go Back",
            onAction = onBack,
            modifier = modifier.padding(contentPadding)
        )
        return
    }

    val context = LocalContext.current
    // [STATE] Expanded services indices hoisted in rememberSaveable surviving rotation.
    var expandedServices by rememberSaveable(officeId) { mutableStateOf(setOf<Int>()) }
    var showDiagram by rememberSaveable { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.CloudDone, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    "Offline Directory • Cached Today 07:15 AM",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = {
                    // [DEMO] Tap Save Pin -> onToggleBookmark() -> Room DB update -> toast notification.
                    onToggleBookmark()
                    Toast.makeText(
                        context,
                        if (isBookmarked) "Pin removed" else "Office pinned for quick access",
                        Toast.LENGTH_SHORT
                    ).show()
                }) {
                    Icon(if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkAdd, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (isBookmarked) "Pinned" else "Save Pin")
                }
            }
        }
        item {
            Column(Modifier.padding(horizontal = 16.dp)) {
                Overline(office.department, color = MaterialTheme.colorScheme.secondary)
                Text(office.name, style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Domain, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(office.floor, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item { ScheduleCard(office, isStaffSessionActive, onEditHours, Modifier.padding(horizontal = 16.dp)) }
        val hasHead = office.head.isNotBlank() && office.head != "TODO"
        val hasPhone = office.phoneNumber.isNotBlank() && office.phoneNumber != "TODO"
        val hasEmail = office.email.isNotBlank() && office.email != "TODO"
        if (hasHead || hasPhone || hasEmail) {
            item {
                CampusCard(Modifier.padding(horizontal = 16.dp)) {
                    Overline("Direct Directory")
                    Spacer(Modifier.height(10.dp))
                    var needsDivider = false
                    if (hasHead) {
                        ContactRow(Icons.Filled.PersonPin, office.headTitle, office.head)
                        needsDivider = true
                    }
                    if (hasPhone) {
                        if (needsDivider) HorizontalDivider(Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh)
                        // [DEMO] Tap phone row -> dialNumber() intent launched.
                        ContactRow(Icons.Filled.Call, "Phone Ext", office.phoneLabel) { context.dialNumber(office.phoneNumber) }
                        needsDivider = true
                    }
                    if (hasEmail) {
                        if (needsDivider) HorizontalDivider(Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh)
                        // [DEMO] Tap email row -> sendEmail() intent launched.
                        ContactRow(Icons.Filled.Mail, "Email Desk", office.email) { context.sendEmail(office.email, "Inquiry: ${office.name}") }
                    }
                }
            }
        }
        item { LandmarkCard(office, Modifier.padding(horizontal = 16.dp)) }
        if (office.rooms.isNotEmpty()) {
            item {
                CampusCard(Modifier.padding(horizontal = 16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Domain, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("Rooms by Floor", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        TagPill(Tag("${office.rooms.size} Rooms", tone = Tone.PRIMARY))
                    }
                    Spacer(Modifier.height(12.dp))
                    val hasSections = office.rooms.any { !it.section.isNullOrBlank() }
                    if (hasSections) {
                        val groupedBySection = office.rooms.groupBy { it.section ?: "General" }
                        groupedBySection.forEach { (sectionName, sectionRooms) ->
                            Text(
                                sectionName,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            val groupedByFloor = sectionRooms.groupBy { it.floor ?: "Floor not specified" }
                            groupedByFloor.forEach { (floorName, floorRooms) ->
                                Text(
                                    floorName,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(start = 8.dp, bottom = 2.dp)
                                )
                                floorRooms.forEach { room ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 16.dp, top = 3.dp, bottom = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .background(MaterialTheme.colorScheme.secondary, CircleShape)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(room.name, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                        }
                    } else {
                        val groupedByFloor = office.rooms.groupBy { it.floor ?: "Floor not specified" }
                        groupedByFloor.forEach { (floorName, floorRooms) ->
                            Text(
                                floorName,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            val groupedBySection = floorRooms.groupBy { it.section }
                            groupedBySection.forEach { (sectionName, sectionRooms) ->
                                if (!sectionName.isNullOrBlank()) {
                                    Text(
                                        sectionName,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(start = 8.dp, bottom = 2.dp)
                                    )
                                }
                                sectionRooms.forEach { room ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = if (!sectionName.isNullOrBlank()) 16.dp else 8.dp, top = 3.dp, bottom = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .background(MaterialTheme.colorScheme.secondary, CircleShape)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(room.name, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                }
            }
        }
        item {
            SectionHeader(
                title = "Available Services",
                trailing = "${office.handledServices.size} Services Offline",
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        itemsIndexed(office.handledServices) { index, service ->
            HandledServiceItem(
                service = service,
                expanded = index in expandedServices,
                // [DEMO] Tap service item -> toggles expanded state -> expands service description.
                onToggle = { expandedServices = if (index in expandedServices) expandedServices - index else expandedServices + index },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        item {
            CampusCard(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AssignmentTurnedIn, null, tint = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.width(8.dp))
                    Text("Mandatory Requirements & Tips", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(8.dp))
                Text(office.requirementsNote, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.Top) {
                    Icon(Icons.Filled.PriorityHigh, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(office.tip, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item {
            CampusCard(Modifier.padding(horizontal = 16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Route, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text("Quick Route / Floor Location", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    TagPill(Tag(office.routeLabel, tone = Tone.PRIMARY))
                }
                Spacer(Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    office.routeSteps.forEachIndexed { i, step -> NumberedStep(i + 1, step) }
                }
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // [DEMO] Tap View Floor Diagram -> showDiagram = true -> opens floor diagram AlertDialog.
                    Button(onClick = { showDiagram = true }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.Map, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("View Floor Diagram")
                    }
                    Spacer(Modifier.width(8.dp))
                    // [DEMO] Tap Share icon -> shareText() intent launched.
                    FilledTonalIconButton(onClick = { context.shareText(office.name, office.shareSummary()) }) {
                        Icon(Icons.Filled.Share, contentDescription = "Share office details")
                    }
                }
            }
        }
        item {
            val reportEmail = office.email.ifBlank { "support@nwssu.edu.ph" }
            // [EDGE] Hides Report Wrong Information button if no email client app is available on device.
            if (context.canResolveEmail(reportEmail)) {
                val subject = stringResource(R.string.report_email_subject, office.name)
                val body = stringResource(R.string.report_email_body, office.name)
                OutlinedButton(
                    // [DEMO] Tap Report wrong info -> sendEmail() intent launched with prefilled correction template.
                    onClick = { context.sendEmail(reportEmail, subject, body) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Icon(Icons.Filled.Mail, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.report_wrong_info))
                }
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }

    if (showDiagram) {
        AlertDialog(
            onDismissRequest = { showDiagram = false },
            icon = { Icon(Icons.Filled.Map, null) },
            title = { Text("${office.routeLabel} Diagram") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(office.wayfindingNote, style = MaterialTheme.typography.bodyMedium)
                    office.landmarks.forEachIndexed { i, tag ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("${i + 1}.", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.width(8.dp))
                            TagPill(tag)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showDiagram = false }) { Text("Done") } }
        )
    }
}

private fun Office.shareSummary(): String = buildString {
    appendLine(name)
    appendLine(address)
    appendLine("Hours: ${hours.label}")
    appendLine("Contact: $contactSummary")
    append("Shared from CampusAssist (offline guide)")
}

@Composable
private fun ScheduleCard(
    office: Office,
    isStaffSessionActive: Boolean = false,
    onEditHours: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    // [LOGIC] Evaluates whether office is currently open at current time.
    val isOpen = office.hours.isOpenAt(rememberCurrentTime())
    CampusCard(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Schedule, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(8.dp))
            Text("Operating Schedule", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            if (isStaffSessionActive && onEditHours != null) {
                androidx.compose.material3.OutlinedButton(
                    // [DEMO] Staff clicks Edit hours -> onEditHours callback -> navigates to staff edit screen.
                    onClick = onEditHours,
                    modifier = Modifier.height(32.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                ) {
                    Text(stringResource(R.string.edit), style = MaterialTheme.typography.labelSmall)
                }
                Spacer(Modifier.width(8.dp))
            }
            val tone = if (isOpen) Tone.SECONDARY else Tone.ERROR
            Row(verticalAlignment = Alignment.CenterVertically) {
                PulsingDot(if (isOpen) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error)
                Spacer(Modifier.width(6.dp))
                // [UI] "Open Now" or "Closed" badge with clock status indicator.
                TagPill(Tag(if (isOpen) "Open Now" else "Closed", tone = tone))
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(office.hours.label, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
        office.hours.note?.let {
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Info, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun ContactRow(icon: ImageVector, label: String, value: String, onClick: (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconBox(icon = icon, size = 36.dp, iconSize = 18.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                value,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = if (onClick != null) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LandmarkCard(office: Office, modifier: Modifier = Modifier) {
    CampusCard(modifier, color = MaterialTheme.colorScheme.primaryContainer) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.NearMe, null, tint = MaterialTheme.colorScheme.secondaryContainer)
            Spacer(Modifier.width(8.dp))
            Text("Location & Landmark Guide", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimary)
        }
        Spacer(Modifier.height(8.dp))
        Text(office.landmarkNote, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f))
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Navigation, null, tint = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(office.walkNote, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondaryContainer)
        }
        Spacer(Modifier.height(10.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            office.landmarks.forEach { TagPill(it) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HandledServiceItem(
    service: HandledService,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rotation by animateFloatAsState(if (expanded) 180f else 0f, label = "chevron")
    CampusCard(modifier = modifier, onClick = onToggle, contentPadding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBox(icon = service.icon, size = 36.dp, iconSize = 20.dp)
            Spacer(Modifier.width(12.dp))
            Text(service.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Icon(Icons.Filled.ExpandMore, contentDescription = if (expanded) "Collapse" else "Expand", modifier = Modifier.rotate(rotation))
        }
        AnimatedVisibility(visible = expanded) {
            Column(Modifier.padding(top = 10.dp, start = 48.dp)) {
                Text(service.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    service.tags.forEach { TagPill(it) }
                }
            }
        }
    }
}
