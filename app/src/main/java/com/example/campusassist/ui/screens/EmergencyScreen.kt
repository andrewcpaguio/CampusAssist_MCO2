package com.example.campusassist.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sos
import androidx.compose.material.icons.filled.SyncLock
import androidx.compose.ui.res.stringResource
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.campusassist.data.CampusData
import com.example.campusassist.data.EmergencyProtocol
import com.example.campusassist.data.Hotline
import com.example.campusassist.data.HotlineGroup
import com.example.campusassist.data.Tone
import com.example.campusassist.ui.components.CampusCard
import com.example.campusassist.ui.components.EmptyState
import com.example.campusassist.ui.components.IconBox
import com.example.campusassist.ui.components.NumberedStep
import com.example.campusassist.ui.components.PulsingDot
import com.example.campusassist.ui.components.SectionHeader
import com.example.campusassist.ui.components.colors
import com.example.campusassist.util.dialNumber
import androidx.compose.ui.res.stringResource
import com.example.campusassist.R

/** Sorts emergency hotlines by urgency tone (ERROR first, then PRIMARY, SECONDARY, TERTIARY, NEUTRAL). */
private fun List<Hotline>.sortedByUrgency(): List<Hotline> = sortedBy { hotline ->
    when (hotline.tone) {
        Tone.ERROR -> 0
        Tone.PRIMARY -> 1
        Tone.SECONDARY -> 2
        Tone.TERTIARY -> 3
        Tone.NEUTRAL -> 4
    }
}

/**
 * Screen: Emergency and Safety screen providing instant offline access to campus hotlines, SOS security call FAB, assembly points, safety tips, and action protocols.
 * States: Loaded (populated hotlines and emergency protocols), Empty (when emergency hotlines are unavailable in database).
 * Connects to: Staff edit hotline route (Routes.STAFF_EDIT), phone dialer intent (dialNumber).
 * UI track: Stateful emergency screen hoisting expanded protocol state (rememberSaveable), safety tips collapse state (rememberSaveable), and Floating Action Button (SOS). Uses Material 3 LazyColumn, ExtendedFloatingActionButton, CampusCard, and AlertDialog.
 * Logic track: Immutable static CampusData hotlines and protocols, phone dialer intent via ACTION_DIAL (no telephony permission required).
 */
@Composable
fun EmergencyScreen(
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    onShowSnackbar: ((String) -> Unit)? = null,
    isStaffSessionActive: Boolean = false,
    onEditHotline: ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    // [STATE] Expanded emergency protocol ID hoisted in rememberSaveable.
    var expandedProtocol by rememberSaveable { mutableStateOf<String?>(CampusData.protocols.firstOrNull()?.id) }
    // [LOGIC] Groups and sorts hotlines by urgency.
    val groupedHotlines = remember {
        CampusData.hotlines.groupBy { it.group }.mapValues { (_, list) -> list.sortedByUrgency() }
    }

    Box(modifier) {
        // [EDGE] Handles empty hotline directory gracefully.
        if (CampusData.hotlines.isEmpty()) {
            EmptyState(
                icon = Icons.Filled.Emergency,
                title = "No Hotlines Available",
                message = "Emergency directory is currently unavailable in the local database.",
                actionLabel = "Retry",
                onAction = {},
                modifier = Modifier.padding(contentPadding)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = contentPadding,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { Spacer(Modifier.height(4.dp)) }
                item { EmergencyHeader(Modifier.padding(horizontal = 16.dp)) }
                item { SafetyTipsCard(Modifier.padding(horizontal = 16.dp)) }

                HotlineGroup.entries.forEach { group ->
                    val hotlinesInGroup = groupedHotlines[group].orEmpty()
                    if (hotlinesInGroup.isNotEmpty()) {
                        item {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Filled.PhoneInTalk,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    group.label,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        items(hotlinesInGroup, key = { it.id }) { hotline ->
                            HotlineCard(
                                hotline = hotline,
                                onDial = { number ->
                                    // [DEMO] Tap Hotline button -> dialNumber() intent launched (ACTION_DIAL, no permission needed).
                                    context.dialNumber(number) { errorMsg ->
                                        onShowSnackbar?.invoke(errorMsg)
                                    }
                                },
                                isStaffSessionActive = isStaffSessionActive,
                                onEditHotline = onEditHotline,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }

                item { AssemblyPointsCard(Modifier.padding(horizontal = 16.dp)) }
                item {
                    SectionHeader(
                        title = "Action Protocols",
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        trailing = "Tap step to review",
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                items(CampusData.protocols, key = { "p-" + it.id }) { protocol ->
                    ProtocolAccordion(
                        protocol = protocol,
                        expanded = expandedProtocol == protocol.id,
                        // [DEMO] Tap protocol accordion -> toggles expandedProtocol state -> expands protocol steps.
                        onToggle = { expandedProtocol = if (expandedProtocol == protocol.id) null else protocol.id },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.SyncLock, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "Offline Cache: Emergency Database ${CampusData.CACHE_VERSION}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Text("Updated 2h ago", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                item { Spacer(Modifier.height(72.dp)) }
            }
        }

        // [UI] Material 3 Extended FAB: High-visibility one-tap SOS security call button.
        ExtendedFloatingActionButton(
            onClick = {
                // [DEMO] Tap SOS Security FAB -> finds security guard hotline number -> launches dialNumber() intent.
                val securityNum = CampusData.hotlines.find { it.name.contains("Security Guard", ignoreCase = true) }?.numbers?.firstOrNull() ?: ""
                if (securityNum.isNotEmpty()) {
                    context.dialNumber(securityNum) { errorMsg ->
                        onShowSnackbar?.invoke(errorMsg)
                    }
                }
            },
            icon = { Icon(Icons.Filled.Sos, contentDescription = "SOS Security Call", modifier = Modifier.size(24.dp)) },
            text = { Text("SOS Security", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
            containerColor = MaterialTheme.colorScheme.error,
            contentColor = MaterialTheme.colorScheme.onError,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = contentPadding.calculateBottomPadding() + 16.dp)
        )
    }
}

@Composable
private fun EmergencyHeader(modifier: Modifier = Modifier) {
    CampusCard(modifier, color = MaterialTheme.colorScheme.errorContainer) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBox(
                Icons.Filled.HealthAndSafety,
                container = MaterialTheme.colorScheme.error,
                content = MaterialTheme.colorScheme.onError,
                size = 48.dp,
                iconSize = 28.dp
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PulsingDot(MaterialTheme.colorScheme.error)
                    Spacer(Modifier.width(6.dp))
                    Text("EMERGENCY READY", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                }
                Text("Campus Emergency Protocol", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onErrorContainer)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Instant Offline Access • Dial directly without active data connection",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onErrorContainer
        )
    }
}

@Composable
private fun HotlineCard(
    hotline: Hotline,
    onDial: (String) -> Unit,
    isStaffSessionActive: Boolean = false,
    onEditHotline: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val tone = hotline.tone.colors()
    val isUrgent = hotline.tone == Tone.ERROR
    val buttonColor = if (isUrgent) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val buttonContentColor = if (isUrgent) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimary

    CampusCard(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBox(
                icon = hotline.icon,
                container = tone.container,
                content = tone.content,
                size = 48.dp,
                iconSize = 26.dp
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    hotline.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    hotline.location,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isStaffSessionActive && onEditHotline != null) {
                OutlinedButton(
                    // [DEMO] Staff clicks Edit hotline -> onEditHotline callback -> navigates to staff edit screen.
                    onClick = { onEditHotline(hotline.id) },
                    modifier = Modifier.height(32.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                ) {
                    Text(stringResource(R.string.edit), style = MaterialTheme.typography.labelSmall)
                }
                Spacer(Modifier.width(8.dp))
            }
        }
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            hotline.numbers.forEach { number ->
                Button(
                    // [DEMO] Tap hotline number button -> onDial() intent launched.
                    onClick = { onDial(number) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = buttonColor,
                        contentColor = buttonContentColor
                    )
                ) {
                    Icon(
                        hotline.actionIcon,
                        contentDescription = "Call $number",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        number,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun AssemblyPointsCard(modifier: Modifier = Modifier) {
    CampusCard(modifier, color = MaterialTheme.colorScheme.primaryContainer) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Explore, null, tint = MaterialTheme.colorScheme.secondaryContainer)
            Spacer(Modifier.width(8.dp))
            Text("Assembly Points", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.weight(1f))
            Icon(Icons.Filled.OfflinePin, null, tint = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Map Cached", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondaryContainer)
        }
        Spacer(Modifier.height(10.dp))
        Text("Primary Assembly: Grandstand Oval", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimary)
        Text("Secondary: University Quadrangle Field A/B", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f))
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.Top) {
            Icon(Icons.Filled.Groups, null, tint = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                "Look for Floor Marshals wearing Neon Orange Vests at all major stairwell exits.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun ProtocolAccordion(
    protocol: EmergencyProtocol,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tone = protocol.tone.colors()
    val rotation by animateFloatAsState(if (expanded) 180f else 0f, label = "chevron")
    CampusCard(modifier, onClick = onToggle) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBox(protocol.icon, container = tone.container, content = tone.content)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(protocol.title, style = MaterialTheme.typography.titleMedium)
                Text(protocol.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Filled.ExpandMore, if (expanded) "Collapse" else "Expand", modifier = Modifier.rotate(rotation))
        }
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Column(Modifier.padding(top = 14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                protocol.steps.forEachIndexed { i, step ->
                    NumberedStep(i + 1, step, badgeColor = if (protocol.tone == Tone.NEUTRAL) MaterialTheme.colorScheme.primary else tone.content)
                }
            }
        }
    }
}

@Composable
private fun SafetyTipsCard(modifier: Modifier = Modifier) {
    // [STATE] Expanded safety tips card state hoisted in rememberSaveable.
    var expanded by rememberSaveable { mutableStateOf(false) }
    val rotation by animateFloatAsState(if (expanded) 180f else 0f, label = "chevron")

    CampusCard(modifier = modifier, onClick = { expanded = !expanded }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Security, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(8.dp))
            Text(
                stringResource(R.string.safety_tips_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            Icon(
                Icons.Filled.ExpandMore,
                contentDescription = if (expanded) "Collapse" else "Expand",
                modifier = Modifier.rotate(rotation)
            )
        }
        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier.padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val tips = listOf(
                    stringResource(R.string.safety_tip_1),
                    stringResource(R.string.safety_tip_2),
                    stringResource(R.string.safety_tip_3),
                    stringResource(R.string.safety_tip_4)
                )
                tips.forEachIndexed { index, tip ->
                    Row(verticalAlignment = Alignment.Top) {
                        Text(
                            text = "${index + 1}.",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = tip,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
