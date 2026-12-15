package com.example.campusassist.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.campusassist.R
import com.example.campusassist.data.BackupManager
import com.example.campusassist.ui.SettingsViewModel
import kotlinx.coroutines.launch

/** Enum defining active data clearance confirmation dialog types. */
enum class ClearDialogType {
    NONE, RECENT_SEARCHES, PINNED_OFFICES, CHECKLIST_PROGRESS, ALL_DATA
}

/**
 * Screen: Settings and Privacy screen where users manage offline data controls (clearing recent searches, clearing pinned offices, resetting checklist progress, and clearing all app data), and perform backup data export and import operations via Storage Access Framework.
 * States: Loaded (standard settings list), Confirmation Dialogs (for clearing data or restoring backup).
 * Connects to: Staff mode navigation (onOpenStaffMode), Storage Access Framework file pickers.
 * UI track: Stateful settings screen hoisting active confirmation dialog state (rememberSaveable) and pending import JSON state. Uses Material 3 LazyColumn / Column, Card, ListItem, and AlertDialog.
 * Logic track: ViewModel (SettingsViewModel), SharedFlow user messages, Storage Access Framework (CreateDocument and OpenDocument).
 */
@Composable
fun SettingsScreen(
    contentPadding: PaddingValues,
    onShowSnackbar: ((String) -> Unit)? = null,
    onOpenStaffMode: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory)
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    // [STATE] Active confirmation dialog state hoisted in remember.
    var activeDialog by remember { mutableStateOf(ClearDialogType.NONE) }

    val msgSearchesCleared = stringResource(R.string.msg_recent_searches_cleared)
    val msgPinsCleared = stringResource(R.string.msg_pinned_offices_cleared)
    val msgChecklistReset = stringResource(R.string.msg_checklist_reset)
    val msgAllCleared = stringResource(R.string.msg_all_data_cleared)

    val msgExportSuccess = stringResource(R.string.msg_export_success)
    val msgImportFailed = stringResource(R.string.msg_import_failed)
    val successTemplate = stringResource(R.string.msg_import_success)
    val defaultBackupFilename = stringResource(R.string.backup_file_name)

    // [STATE] Pending import JSON and summary text for confirmation dialog.
    var pendingImportJson by remember { mutableStateOf<String?>(null) }
    var importSummaryText by remember { mutableStateOf("") }

    // [LOGIC] Storage Access Framework CreateDocument launcher for exporting backup JSON.
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val json = viewModel.exportData()
                    context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                        outputStream.write(json.toByteArray(Charsets.UTF_8))
                    }
                    onShowSnackbar?.invoke(msgExportSuccess)
                } catch (e: Exception) {
                    onShowSnackbar?.invoke("Export failed: ${e.localizedMessage}")
                }
            }
        }
    }

    // [LOGIC] Storage Access Framework OpenDocument launcher for importing backup JSON.
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val jsonContent = context.contentResolver.openInputStream(uri)?.use { inputStream ->
                        inputStream.readBytes().toString(Charsets.UTF_8)
                    } ?: throw IllegalStateException("Cannot read file")

                    val result = BackupManager.importFromJson(jsonContent)
                    val summary = "${result.pinCount} pins, ${result.reqCount} checklist items"
                    importSummaryText = summary
                    pendingImportJson = jsonContent
                } catch (e: Exception) {
                    onShowSnackbar?.invoke(msgImportFailed)
                }
            }
        }
    }

    // [LOGIC] Collects one-time snackbar messages from SettingsViewModel.
    LaunchedEffect(Unit) {
        viewModel.userMessage.collect { message ->
            onShowSnackbar?.invoke(message)
        }
    }

    Column(
        modifier = modifier
            .verticalScroll(scrollState)
            .padding(contentPadding)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Short Privacy Card
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Security,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = stringResource(R.string.privacy_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.privacy_card_text),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Text(
            text = stringResource(R.string.data_controls_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(top = 8.dp)
        )

        // Action: Export my data
        Card(
            // [DEMO] Tap Export my data -> exportLauncher.launch() -> SAF file picker opens.
            onClick = { exportLauncher.launch(defaultBackupFilename) },
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            ListItem(
                headlineContent = { Text(stringResource(R.string.export_my_data)) },
                supportingContent = { Text(stringResource(R.string.export_my_data_desc)) },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Filled.SaveAlt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            )
        }

        // Action: Import my data
        Card(
            // [DEMO] Tap Import my data -> importLauncher.launch() -> SAF file picker opens.
            onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            ListItem(
                headlineContent = { Text(stringResource(R.string.import_my_data)) },
                supportingContent = { Text(stringResource(R.string.import_my_data_desc)) },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Filled.FolderOpen,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            )
        }

        // Action 1: Clear recent searches
        Card(
            onClick = { activeDialog = ClearDialogType.RECENT_SEARCHES },
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            ListItem(
                headlineContent = { Text(stringResource(R.string.clear_recent_searches)) },
                supportingContent = { Text(stringResource(R.string.clear_recent_searches_desc)) },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Filled.History,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            )
        }

        // Action 2: Clear pinned offices
        Card(
            onClick = { activeDialog = ClearDialogType.PINNED_OFFICES },
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            ListItem(
                headlineContent = { Text(stringResource(R.string.clear_pinned_offices)) },
                supportingContent = { Text(stringResource(R.string.clear_pinned_offices_desc)) },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Filled.Bookmark,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
            )
        }

        // Action 3: Reset checklist progress
        Card(
            onClick = { activeDialog = ClearDialogType.CHECKLIST_PROGRESS },
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            ListItem(
                headlineContent = { Text(stringResource(R.string.reset_checklist_progress)) },
                supportingContent = { Text(stringResource(R.string.reset_checklist_progress_desc)) },
                leadingContent = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.FactCheck,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                }
            )
        }

        // Action 4: Staff mode
        Card(
            // [DEMO] Tap Staff mode -> onOpenStaffMode callback -> navigates to Staff Login or Dashboard.
            onClick = onOpenStaffMode,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            ListItem(
                headlineContent = { Text(stringResource(R.string.staff_mode_title)) },
                supportingContent = { Text(stringResource(R.string.staff_mode_desc)) },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Filled.AdminPanelSettings,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            )
        }

        // Action 5: Clear all my data
        Card(
            onClick = { activeDialog = ClearDialogType.ALL_DATA },
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.errorContainer
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            ListItem(
                headlineContent = {
                    Text(
                        stringResource(R.string.clear_all_data),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                },
                supportingContent = {
                    Text(
                        stringResource(R.string.clear_all_data_desc),
                        color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f)
                    )
                },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Filled.DeleteForever,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                },
                colors = ListItemDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            )
        }
    }

    // Confirmation Dialogs
    if (pendingImportJson != null) {
        AlertDialog(
            onDismissRequest = { pendingImportJson = null },
            title = { Text(stringResource(R.string.confirm_import_title)) },
            text = { Text(stringResource(R.string.confirm_import_message, importSummaryText)) },
            confirmButton = {
                TextButton(
                    // [DEMO] Confirm backup restore -> viewModel.importData() -> Room database restored.
                    onClick = {
                        val json = pendingImportJson
                        pendingImportJson = null
                        if (json != null) {
                            viewModel.importData(json, successTemplate)
                        }
                    }
                ) {
                    Text("Restore")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingImportJson = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    when (activeDialog) {
        ClearDialogType.RECENT_SEARCHES -> {
            AlertDialog(
                onDismissRequest = { activeDialog = ClearDialogType.NONE },
                title = { Text(stringResource(R.string.confirm_clear_searches_title)) },
                text = { Text(stringResource(R.string.confirm_clear_searches_message)) },
                confirmButton = {
                    TextButton(
                        // [DEMO] Confirm clear recent searches -> clearRecentSearches() -> Room delete.
                        onClick = {
                            activeDialog = ClearDialogType.NONE
                            viewModel.clearRecentSearches(msgSearchesCleared)
                        }
                    ) {
                        Text(stringResource(R.string.action_clear))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { activeDialog = ClearDialogType.NONE }) {
                        Text(stringResource(R.string.action_cancel))
                    }
                }
            )
        }
        ClearDialogType.PINNED_OFFICES -> {
            AlertDialog(
                onDismissRequest = { activeDialog = ClearDialogType.NONE },
                title = { Text(stringResource(R.string.confirm_clear_pins_title)) },
                text = { Text(stringResource(R.string.confirm_clear_pins_message)) },
                confirmButton = {
                    TextButton(
                        // [DEMO] Confirm clear pinned offices -> clearPinnedOffices() -> Room delete.
                        onClick = {
                            activeDialog = ClearDialogType.NONE
                            viewModel.clearPinnedOffices(msgPinsCleared)
                        }
                    ) {
                        Text(stringResource(R.string.action_clear))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { activeDialog = ClearDialogType.NONE }) {
                        Text(stringResource(R.string.action_cancel))
                    }
                }
            )
        }
        ClearDialogType.CHECKLIST_PROGRESS -> {
            AlertDialog(
                onDismissRequest = { activeDialog = ClearDialogType.NONE },
                title = { Text(stringResource(R.string.confirm_reset_checklist_title)) },
                text = { Text(stringResource(R.string.confirm_reset_checklist_message)) },
                confirmButton = {
                    TextButton(
                        // [DEMO] Confirm reset checklist -> resetChecklistProgress() -> Room delete.
                        onClick = {
                            activeDialog = ClearDialogType.NONE
                            viewModel.resetChecklistProgress(msgChecklistReset)
                        }
                    ) {
                        Text(stringResource(R.string.action_reset))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { activeDialog = ClearDialogType.NONE }) {
                        Text(stringResource(R.string.action_cancel))
                    }
                }
            )
        }
        ClearDialogType.ALL_DATA -> {
            AlertDialog(
                onDismissRequest = { activeDialog = ClearDialogType.NONE },
                title = { Text(stringResource(R.string.confirm_clear_all_title)) },
                text = { Text(stringResource(R.string.confirm_clear_all_message)) },
                confirmButton = {
                    TextButton(
                        // [DEMO] Confirm clear all data -> clearAllData() -> Room transaction delete.
                        onClick = {
                            activeDialog = ClearDialogType.NONE
                            viewModel.clearAllData(msgAllCleared)
                        }
                    ) {
                        Text(
                            stringResource(R.string.action_clear_all),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                },
                dismissButton = {
                    TextButton(onClick = { activeDialog = ClearDialogType.NONE }) {
                        Text(stringResource(R.string.action_cancel))
                    }
                }
            )
        }
        ClearDialogType.NONE -> {}
    }
}
