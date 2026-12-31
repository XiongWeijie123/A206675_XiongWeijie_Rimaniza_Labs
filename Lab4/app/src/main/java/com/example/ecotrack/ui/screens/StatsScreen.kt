package com.example.ecotrack.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ecotrack.ui.components.EcoCard
import com.example.ecotrack.ui.components.EcoEntryCard
import com.example.ecotrack.ui.components.EcoPrimaryButton
import com.example.ecotrack.ui.components.EcoStatBlock
import com.example.ecotrack.ui.components.Eyebrow
import com.example.ecotrack.ui.components.SectionHeader
import com.example.ecotrack.viewmodel.EcoViewModel

// ===========================================================
// SCREEN 3 of 5 - STATS  (route: "stats")
//
// Renders every EcoEntry stored in the ViewModel as a card, in
// the same shape Lab 3 used for its activity list. Tapping a
// card pushes "entry/{entryId}", which is where the route
// argument is first used.
// ===========================================================
@Composable
fun StatsScreen(
    viewModel: EcoViewModel,
    onEntryClick: (Int) -> Unit,
    onLogAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val entries by viewModel.entries.collectAsStateWithLifecycle()
    val totalLitres by viewModel.totalLitres.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Your history",
                subtitle = "Every entry below lives in EcoViewModel, not in a screen."
            )
        }

        item {
            EcoCard {
                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    EcoStatBlock(
                        label = "TOTAL SAVED",
                        value = "$totalLitres L",
                        modifier = Modifier.weight(1f)
                    )
                    EcoStatBlock(
                        label = "ENTRIES",
                        value = "${entries.size}",
                        modifier = Modifier.weight(1f)
                    )
                }
                Text(
                    text = "Daily goal: ${EcoViewModel.DAILY_GOAL_LITRES} L",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (entries.isEmpty()) {
            item {
                EcoCard {
                    Eyebrow("NOTHING LOGGED YET")
                    Text(
                        text = "Log your first eco action on the Home screen - it will " +
                            "appear here as a card, and the ViewModel will keep it for you.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    EcoPrimaryButton(
                        text = "LOG AN ECO ACTION",
                        onClick = onLogAction,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        } else {
            item {
                Text(
                    text = "Tap a card to open its detail screen.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            items(items = entries.asReversed(), key = { entry -> entry.id }) { entry ->
                EcoEntryCard(entry = entry, onClick = { onEntryClick(entry.id) })
            }
        }
    }
}
