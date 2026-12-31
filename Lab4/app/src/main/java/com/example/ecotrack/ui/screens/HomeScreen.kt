package com.example.ecotrack.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ecotrack.data.EcoChallenges
import com.example.ecotrack.ui.components.EcoCard
import com.example.ecotrack.ui.components.EcoChallengeChip
import com.example.ecotrack.ui.components.EcoField
import com.example.ecotrack.ui.components.EcoPrimaryButton
import com.example.ecotrack.ui.components.EcoProgressBar
import com.example.ecotrack.ui.components.EcoStatRow
import com.example.ecotrack.ui.components.EcoTonalButton
import com.example.ecotrack.ui.components.EcoWeekdayStrip
import com.example.ecotrack.ui.components.Eyebrow
import com.example.ecotrack.ui.components.SectionHeader
import com.example.ecotrack.viewmodel.EcoViewModel

// ===========================================================
// SCREEN 1 of 5 - HOME  (route: "home")
//
// Lab 3 kept all of this state inside EcoTrackApp(). Lab 4 moves
// it into EcoViewModel, so leaving this screen and coming back
// (or rotating the device) no longer loses the name or the log.
// ===========================================================
@Composable
fun HomeScreen(
    viewModel: EcoViewModel,
    onOpenStats: () -> Unit,
    modifier: Modifier = Modifier
) {
    val trackerName by viewModel.trackerName.collectAsStateWithLifecycle()
    val entries by viewModel.entries.collectAsStateWithLifecycle()
    val totalLitres by viewModel.totalLitres.collectAsStateWithLifecycle()

    var nameInput by rememberSaveable { mutableStateOf("") }
    var litresInput by rememberSaveable { mutableStateOf("") }
    var noteInput by rememberSaveable { mutableStateOf("") }
    var selectedChallenge by rememberSaveable { mutableIntStateOf(0) }

    val challenge = EcoChallenges.all[selectedChallenge]
    val litres = litresInput.toIntOrNull() ?: 0
    val goal = EcoViewModel.DAILY_GOAL_LITRES
    val progress = totalLitres.toFloat() / goal.toFloat()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionHeader(
            title = "Today's log",
            subtitle = "Log what you saved - it follows you to every screen."
        )

        // ---------- Who is tracking today? ----------
        EcoCard {
            Eyebrow("WHO IS TRACKING TODAY?")

            EcoField(
                value = nameInput,
                onValueChange = { nameInput = it },
                label = "Enter your name"
            )

            EcoPrimaryButton(
                text = "SAY HELLO",
                onClick = { viewModel.updateTrackerName(nameInput) },
                modifier = Modifier.fillMaxWidth()
            )

            if (trackerName.isNotBlank()) {
                Text(
                    text = "Hi $trackerName! Ready to save the planet today?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // ---------- Daily eco challenge (hero card) ----------
        EcoCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
            Eyebrow(
                text = "DAILY ECO CHALLENGE",
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = "${challenge.title.uppercase()} TODAY!",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = "Small actions make a big difference.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EcoChallenges.all.forEachIndexed { index, item ->
                    EcoChallengeChip(
                        challenge = item,
                        selected = index == selectedChallenge,
                        onClick = { selectedChallenge = index },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            EcoField(
                value = litresInput,
                onValueChange = { input -> litresInput = input.filter { it.isDigit() } },
                label = "Litres of water you saved",
                keyboardType = KeyboardType.Number
            )
            EcoField(
                value = noteInput,
                onValueChange = { noteInput = it },
                label = "Add a note (optional)"
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                EcoPrimaryButton(
                    text = "LOG ACTION",
                    onClick = {
                        viewModel.logEntry(
                            activity = challenge.title,
                            litres = litres,
                            note = noteInput
                        )
                        litresInput = ""
                        noteInput = ""
                        // The entry now lives in the ViewModel, so the next
                        // screen can read it straight away.
                        onOpenStats()
                    },
                    modifier = Modifier.weight(1f),
                    enabled = litres > 0
                )
                EcoTonalButton(
                    text = "RESET",
                    onClick = {
                        litresInput = ""
                        noteInput = ""
                        viewModel.resetToday()
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // ---------- Your green journey ----------
        EcoCard {
            Eyebrow("YOUR GREEN JOURNEY")

            EcoStatRow(label = "Water saved today", value = "$totalLitres L / $goal L")

            EcoProgressBar(progress = progress)

            Text(
                text = if (entries.isEmpty()) {
                    "No entries yet - log your first action above."
                } else {
                    "Keep going! Every litre counts."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            EcoWeekdayStrip()

            EcoTonalButton(
                text = "VIEW MY HISTORY",
                onClick = onOpenStats,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
