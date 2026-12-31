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
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ecotrack.data.EcoChallenge
import com.example.ecotrack.data.EcoChallenges
import com.example.ecotrack.ui.components.EcoCard
import com.example.ecotrack.ui.components.EcoPrimaryButton
import com.example.ecotrack.ui.components.EcoProgressBar
import com.example.ecotrack.ui.components.Eyebrow
import com.example.ecotrack.ui.components.SectionHeader
import com.example.ecotrack.viewmodel.EcoViewModel

// ===========================================================
// SCREEN 2 of 5 - GOALS  (route: "goals")
//
// Read-only view of the shared ViewModel: it never keeps its own
// copy of the data, it only derives progress from totalLitres.
// ===========================================================
@Composable
fun GoalsScreen(
    viewModel: EcoViewModel,
    onOpenHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val entries by viewModel.entries.collectAsStateWithLifecycle()
    val totalLitres by viewModel.totalLitres.collectAsStateWithLifecycle()

    val goal = EcoViewModel.DAILY_GOAL_LITRES
    val progress = totalLitres.toFloat() / goal.toFloat()
    val remaining = (goal - totalLitres).coerceAtLeast(0)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionHeader(
            title = "Today's goals",
            subtitle = "Twenty litres a day, one habit at a time."
        )

        // ---------- Daily target ----------
        EcoCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
            Eyebrow(
                text = "DAILY TARGET",
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "$goal L",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "  of water per day",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            EcoProgressBar(progress = progress)

            Text(
                text = if (remaining == 0) {
                    "Goal reached! You logged ${entries.size} action(s) and saved $totalLitres L."
                } else {
                    "$remaining L to go - ${entries.size} action(s) logged so far."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        // ---------- Suggested challenges ----------
        EcoCard {
            Eyebrow("SUGGESTED CHALLENGES")

            EcoChallenges.all.forEachIndexed { index, challenge ->
                if (index > 0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
                ChallengeRow(challenge = challenge)
            }
        }

        // ---------- Why 20 litres? ----------
        EcoCard {
            Eyebrow("WHY 20 LITRES?")
            Text(
                text = "A five minute shower uses about 45 L of water. Saving 20 L a day " +
                    "is a small, repeatable habit that adds up to 7,300 L a year - the " +
                    "practical side of SDG 12 (Responsible Consumption).",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        EcoPrimaryButton(
            text = "LOG AN ECO ACTION",
            onClick = onOpenHome,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ChallengeRow(challenge: EcoChallenge) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .background(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(text = challenge.emoji, fontSize = 18.sp)
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = challenge.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = challenge.hint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
