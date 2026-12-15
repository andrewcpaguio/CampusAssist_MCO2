package com.example.campusassist.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.campusassist.R
import com.example.campusassist.data.Persona
import com.example.campusassist.ui.components.IconBox

/**
 * Screen: Onboarding screen where first-time users select their audience persona (Students, Faculty, Visitors) to tailor campus navigation and spotlight recommendations.
 * States: Persona selection (Students, Faculty, Visitors).
 * Connects to: Home Dashboard (Routes.HOME).
 * UI track: Stateful onboarding screen hoisting selected persona state (remember). Uses Material 3 Scaffold, Card, PersonaOptionCard, and Button.
 * Logic track: Saves selected persona preference via onCompleteOnboarding callback in DataStore.
 */
@Composable
fun OnboardingScreen(
    onCompleteOnboarding: (Persona?) -> Unit,
    modifier: Modifier = Modifier
) {
    // [STATE] Selected persona state hoisted in remember.
    var selectedPersona by remember { mutableStateOf<Persona?>(Persona.STUDENTS) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    // [DEMO] Tap Skip -> onCompleteOnboarding(null) -> completes onboarding without persona.
                    onClick = { onCompleteOnboarding(null) }
                ) {
                    Text("Skip")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(Modifier.height(16.dp))
                Image(
                    painter = painterResource(R.drawable.ic_campus_logo),
                    contentDescription = "CampusAssist Logo",
                    modifier = Modifier.size(80.dp)
                )
                Text(
                    text = "Welcome to CampusAssist",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Select your role to tailor your campus guide and navigator insights.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))

                PersonaOptionCard(
                    persona = Persona.STUDENTS,
                    icon = Icons.Filled.School,
                    subtitle = "Schedules, clearances, registration, & student desks",
                    isSelected = selectedPersona == Persona.STUDENTS,
                    onSelect = { selectedPersona = Persona.STUDENTS }
                )

                PersonaOptionCard(
                    persona = Persona.FACULTY,
                    icon = Icons.Filled.Work,
                    subtitle = "Payroll, faculty rooms, liquidation, & administrative desks",
                    isSelected = selectedPersona == Persona.FACULTY,
                    onSelect = { selectedPersona = Persona.FACULTY }
                )

                PersonaOptionCard(
                    persona = Persona.VISITORS,
                    icon = Icons.Filled.Person,
                    subtitle = "Visitor passes, main gate registration, & campus navigation",
                    isSelected = selectedPersona == Persona.VISITORS,
                    onSelect = { selectedPersona = Persona.VISITORS }
                )
            }

            Button(
                // [DEMO] Tap Get Started -> onCompleteOnboarding(selectedPersona) -> saves persona and navigates to Home.
                onClick = { onCompleteOnboarding(selectedPersona) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Get Started", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun PersonaOptionCard(
    persona: Persona,
    icon: ImageVector,
    subtitle: String,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Card(
        onClick = onSelect,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconBox(
                icon = icon,
                container = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                content = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                size = 48.dp,
                iconSize = 24.dp
            )
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    persona.label,
                    style = MaterialTheme.typography.titleLarge,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isSelected) {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
