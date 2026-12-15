package com.example.campusassist.ui.screens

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.campusassist.R
import com.example.campusassist.ui.StaffModeViewModel
import com.example.campusassist.ui.components.CampusCard
import kotlinx.coroutines.launch

/**
 * Screen: Staff Login and Setup screen where staff set up their initial 6-digit staff PIN or authenticate with an existing PIN, handling PBKDF2 hashing, failed attempt tracking, and 5-minute lockout countdowns.
 * States: First-time PIN setup (enter and confirm 6-digit PIN), Login (enter PIN), Locked Out (countdown timer).
 * Connects to: Staff Dashboard (Routes.STAFF_DASHBOARD).
 * UI track: Stateful screen hoisting local PIN and confirmation text input states (rememberSaveable), collecting staff session and authentication state from StaffModeViewModel. Uses Material 3 Column, Card, OutlinedTextField, and Button.
 * Logic track: PBKDF2WithHmacSHA256 salted hashing via StaffAuth, failed attempt lockout timer in DataStore.
 */
@Composable
fun StaffLoginScreen(
    onAuthenticated: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    viewModel: StaffModeViewModel = viewModel(factory = StaffModeViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val saltBase64 by viewModel.staffSalt.collectAsStateWithLifecycle()
    val hashBase64 by viewModel.staffPinHash.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    // [STATE] Local PIN and confirmation input states hoisted in rememberSaveable.
    var pin by rememberSaveable { mutableStateOf("") }
    var confirmPin by rememberSaveable { mutableStateOf("") }

    val msgIncorrect = stringResource(R.string.incorrect_pin)
    val msgMismatch = stringResource(R.string.pin_mismatch)
    val msgLengthError = stringResource(R.string.pin_length_error)
    val msgSuccess = stringResource(R.string.pin_setup_success)

    // [LOGIC] LaunchedEffect navigates to staff dashboard immediately upon successful authentication.
    LaunchedEffect(uiState.isAuthenticated) {
        if (uiState.isAuthenticated) {
            onAuthenticated()
        }
    }

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .verticalScroll(scrollState)
            .padding(contentPadding)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Shield,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = if (!uiState.isPinSet) stringResource(R.string.staff_setup_title) else stringResource(R.string.staff_login_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.staff_mode_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        CampusCard(modifier = Modifier.fillMaxWidth()) {
            if (!uiState.isPinSet) {
                // First-time setup
                Text(
                    text = stringResource(R.string.staff_setup_title),
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = pin,
                    // [EDGE] Restricts input to maximum 6 digits.
                    onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) pin = it },
                    label = { Text(stringResource(R.string.staff_pin_prompt)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = confirmPin,
                    // [EDGE] Restricts confirmation input to maximum 6 digits.
                    onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) confirmPin = it },
                    label = { Text(stringResource(R.string.staff_confirm_pin_prompt)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    leadingIcon = { Icon(Icons.Filled.LockReset, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth()
                )

                uiState.userMessage?.let { msg ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = msg,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    // [DEMO] Tap Set PIN -> viewModel.setupPin() -> hashes PIN and saves to DataStore.
                    onClick = {
                        scope.launch {
                            viewModel.setupPin(
                                pin = pin,
                                confirmPin = confirmPin,
                                successMessage = msgSuccess,
                                mismatchMessage = msgMismatch,
                                invalidLengthMessage = msgLengthError
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.action_set_pin))
                }
            } else {
                // Login
                Text(
                    text = stringResource(R.string.staff_login_title),
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = pin,
                    // [EDGE] Restricts login input to maximum 6 digits.
                    onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) pin = it },
                    label = { Text(stringResource(R.string.staff_pin_prompt)) },
                    singleLine = true,
                    // [EDGE] Disables text field during 5-minute lockout period.
                    enabled = !uiState.isLockedOut,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth()
                )

                if (uiState.isLockedOut) {
                    val minutes = uiState.remainingLockoutSeconds / 60
                    val seconds = uiState.remainingLockoutSeconds % 60
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.locked_out_format, minutes, seconds),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    uiState.userMessage?.let { msg ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = msg,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    // [DEMO] Tap Log In -> viewModel.login() -> verifies PBKDF2 hash or records failed attempt.
                    onClick = {
                        val lockoutMsg = "Locked out. Please wait."
                        scope.launch {
                            viewModel.login(
                                pin = pin,
                                saltBase64 = saltBase64,
                                hashBase64 = hashBase64,
                                lockoutMessage = lockoutMsg,
                                incorrectMessage = msgIncorrect
                            )
                        }
                    },
                    enabled = !uiState.isLockedOut && pin.length == 6,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.action_login))
                }
            }
        }
    }
}
