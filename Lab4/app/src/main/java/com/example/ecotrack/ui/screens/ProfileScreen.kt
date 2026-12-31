package com.example.ecotrack.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ecotrack.ui.components.EcoCard
import com.example.ecotrack.ui.components.EcoStatRow
import com.example.ecotrack.ui.components.EcoTonalButton
import com.example.ecotrack.ui.components.Eyebrow
import com.example.ecotrack.ui.components.SectionHeader
import com.example.ecotrack.viewmodel.EcoViewModel

// ===========================================================
// SCREEN 5 of 5 - PROFILE  (route: "profile")
//
// Proves the point of the ViewModel: the numbers here, on Home,
// on Goals and on Stats are the same object, so a RESET in one
// place is visible everywhere immediately.
// ===========================================================
@Composable
fun ProfileScreen(
    viewModel: EcoViewModel,
    modifier: Modifier = Modifier
) {
    val trackerName by viewModel.trackerName.collectAsStateWithLifecycle()
    val entries by viewModel.entries.collectAsStateWithLifecycle()
    val totalLitres by viewModel.totalLitres.collectAsStateWithLifecycle()

    val displayName = trackerName.ifBlank { "Eco friend" }
    val initial = displayName.trim().firstOrNull()?.uppercase() ?: "E"

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionHeader(
            title = "Profile",
            subtitle = "A206675 · TM2213 Mobile Application Programming"
        )

        EcoCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .background(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initial,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = badgeFor(totalLitres),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        EcoCard {
            Eyebrow("YOUR NUMBERS")
            EcoStatRow(label = "Entries logged", value = "${entries.size}")
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            EcoStatRow(label = "Total water saved", value = "$totalLitres L")
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            EcoStatRow(
                label = "Daily goal",
                value = "${EcoViewModel.DAILY_GOAL_LITRES} L"
            )
        }

        EcoCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
            Eyebrow(
                text = "WHY THIS DATA SURVIVES",
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = "Everything above lives in EcoViewModel, not in a Composable. " +
                    "Rotate the device: the Activity is recreated, this ViewModel is " +
                    "retained, and the numbers stay exactly the same.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        EcoCard {
            Eyebrow("ABOUT THIS BUILD")
            EcoStatRow(label = "Course", value = "TM2213")
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            EcoStatRow(label = "Lab", value = "Lab 4")
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            EcoStatRow(label = "Version", value = "1.0")
            EcoTonalButton(
                text = "RESET TODAY'S LOG",
                onClick = { viewModel.resetToday() },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

private fun badgeFor(totalLitres: Int): String = when {
    totalLitres >= EcoViewModel.DAILY_GOAL_LITRES -> "Water Warrior"
    totalLitres >= 10 -> "Green Sprout"
    totalLitres > 0 -> "Eco Starter"
    else -> "Newcomer"
}
