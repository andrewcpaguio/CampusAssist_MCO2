package com.example.campusassist.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.campusassist.R
import com.example.campusassist.data.local.AuditLogEntity
import com.example.campusassist.ui.CampusViewModel
import com.example.campusassist.ui.components.CampusCard
import com.example.campusassist.ui.components.EmptyState
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Screen: Audit Log screen where verified staff view an immutable, tamper-evident record of all staff edits, logins, failures, and lockouts, with options to revert overrides back to default CampusData.
 * States: Loaded (list of audit log entries), Empty (no audit log entries recorded yet).
 * Connects to: Staff Dashboard (Routes.STAFF_DASHBOARD).
 * UI track: Stateful screen collecting audit logs flow from CampusViewModel via collectAsStateWithLifecycle. Uses Material 3 LazyColumn, CampusCard, and OutlinedButton.
 * Logic track: Room Flow query observing audit_log table, revert actions triggering revertOfficeHours or revertHotline.
 */
@Composable
fun AuditLogScreen(
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    viewModel: CampusViewModel = viewModel(factory = CampusViewModel.Factory)
) {
    // [LOGIC] Collects audit logs reactive Flow from Room repository.
    val auditLogs by viewModel.auditLogs.collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()

    // [EDGE] Empty state shown when audit log table contains no entries.
    if (auditLogs.isEmpty()) {
        EmptyState(
            icon = Icons.Filled.History,
            title = stringResource(R.string.audit_log_title),
            message = stringResource(R.string.audit_log_empty),
            actionLabel = "Refresh",
            onAction = {},
            modifier = modifier.padding(contentPadding)
        )
    } else {
        LazyColumn(
            modifier = modifier,
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = stringResource(R.string.audit_log_title),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            items(auditLogs, key = { it.id }) { log ->
                AuditLogItemCard(
                    log = log,
                    // [DEMO] Click Revert on hours edit -> revertOfficeHours() -> Room override delete & audit log entry recorded.
                    onRevertHours = { target ->
                        scope.launch { viewModel.revertOfficeHours(target) }
                    },
                    // [DEMO] Click Revert on hotline edit -> revertHotline() -> Room override delete & audit log entry recorded.
                    onRevertHotline = { target ->
                        scope.launch { viewModel.revertHotline(target) }
                    },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun AuditLogItemCard(
    log: AuditLogEntity,
    onRevertHours: (String) -> Unit,
    onRevertHotline: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    val formattedDate = dateFormat.format(Date(log.timestamp))

    val isHoursEdit = log.action == "HOURS_EDIT"
    val isHotlineEdit = log.action == "HOTLINE_EDIT"

    CampusCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = log.action,
                style = MaterialTheme.typography.titleMedium,
                color = when (log.action) {
                    "LOGIN_SUCCESS" -> MaterialTheme.colorScheme.primary
                    "LOGIN_FAILURE", "LOCKOUT" -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.secondary
                }
            )
            Text(
                text = formattedDate,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Target: ${log.target}",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )

        if (log.oldValue.isNotBlank() || log.newValue.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Old: ${log.oldValue.ifEmpty { "None" }}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "New: ${log.newValue}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        if (isHoursEdit || isHotlineEdit) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = {
                    if (isHoursEdit) onRevertHours(log.target) else onRevertHotline(log.target)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                Text(stringResource(R.string.action_revert))
            }
        }
    }
}
