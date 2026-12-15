package com.example.campusassist.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.campusassist.R
import com.example.campusassist.data.CampusData
import com.example.campusassist.ui.CampusViewModel
import com.example.campusassist.ui.components.CampusCard
import com.example.campusassist.util.isValidPhoneNumber
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeParseException

/**
 * Screen: Staff Edit screen where verified staff modify office operating hours overrides or hotline phone numbers, validating time formats and phone numbers before persisting changes to Room and recording audit logs.
 * States: Edit Office Hours (opening time, closing time, note), Edit Hotline Numbers (comma-separated phone numbers).
 * Connects to: Back navigation (onSaved).
 * UI track: Stateful screen hoisting input states (rememberSaveable) for hours and hotlines. Uses Material 3 Column, OutlinedTextField, and Button.
 * Logic track: Validates time format (LocalTime.parse), closing time sequence (closesAt.isAfter(opensAt)), and phone numbers (isValidPhoneNumber), persisting via CampusViewModel and saving audit logs.
 */
@Composable
fun StaffEditScreen(
    editType: String,
    targetId: String,
    onSaved: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    viewModel: CampusViewModel = viewModel(factory = CampusViewModel.Factory)
) {
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    val office = if (editType == "hours") CampusData.office(targetId) else null
    val hotline = if (editType == "hotline") CampusData.hotlines.find { it.id == targetId } else null

    // [STATE] Input values hoisted in rememberSaveable surviving rotation.
    var opensAtInput by rememberSaveable(targetId) { mutableStateOf(office?.hours?.opensAt?.toString() ?: "") }
    var closesAtInput by rememberSaveable(targetId) { mutableStateOf(office?.hours?.closesAt?.toString() ?: "") }
    var noteInput by rememberSaveable(targetId) { mutableStateOf(office?.hours?.note ?: "") }
    var numbersInput by rememberSaveable(targetId) { mutableStateOf(hotline?.numbers?.joinToString(", ") ?: "") }

    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    val msgTimeFormat = stringResource(R.string.invalid_time_format)
    val msgClosingTime = stringResource(R.string.closing_time_error)
    val msgInvalidHotline = stringResource(R.string.invalid_hotline_error)

    Column(
        modifier = modifier
            .verticalScroll(scrollState)
            .padding(contentPadding)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = if (editType == "hours") stringResource(R.string.edit_hours_title) else stringResource(R.string.edit_hotline_title),
            style = MaterialTheme.typography.titleLarge
        )

        CampusCard(modifier = Modifier.fillMaxWidth()) {
            if (editType == "hours") {
                OutlinedTextField(
                    value = opensAtInput,
                    onValueChange = { opensAtInput = it },
                    label = { Text(stringResource(R.string.opens_at_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = closesAtInput,
                    onValueChange = { closesAtInput = it },
                    label = { Text(stringResource(R.string.closes_at_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    label = { Text(stringResource(R.string.hours_note_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                OutlinedTextField(
                    value = numbersInput,
                    onValueChange = { numbersInput = it },
                    label = { Text(stringResource(R.string.hotline_numbers_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            errorMessage?.let { err ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = err, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                // [DEMO] Tap Save Override -> validates input -> viewModel.saveOfficeHoursOverride() or saveHotlineOverride() -> Room update & audit log recorded.
                onClick = {
                    if (editType == "hours") {
                        try {
                            val opens = if (opensAtInput.isNotBlank()) LocalTime.parse(opensAtInput.trim()) else null
                            val closes = if (closesAtInput.isNotBlank()) LocalTime.parse(closesAtInput.trim()) else null
                            // [EDGE] Validates closing time is after opening time.
                            if (opens != null && closes != null && !closes.isAfter(opens)) {
                                errorMessage = msgClosingTime
                                return@Button
                            }
                            scope.launch {
                                viewModel.saveOfficeHoursOverride(
                                    officeId = targetId,
                                    opensAt = opens?.toString(),
                                    closesAt = closes?.toString(),
                                    note = noteInput.takeIf { it.isNotBlank() }
                                )
                                onSaved()
                            }
                        } catch (e: DateTimeParseException) {
                            errorMessage = msgTimeFormat
                        }
                    } else {
                        val parsed = numbersInput.split(",").map { it.trim() }.filter { it.isNotBlank() }
                        // [EDGE] Validates phone numbers using isValidPhoneNumber.
                        if (parsed.isEmpty() || !parsed.all { isValidPhoneNumber(it) }) {
                            errorMessage = msgInvalidHotline
                            return@Button
                        }
                        scope.launch {
                            viewModel.saveHotlineOverride(targetId, parsed)
                            onSaved()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.action_save_override))
            }
        }
    }
}
