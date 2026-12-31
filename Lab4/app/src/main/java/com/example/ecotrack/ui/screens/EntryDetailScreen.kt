package com.example.ecotrack.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ecotrack.data.EcoEntry
import com.example.ecotrack.ui.components.EcoCard
import com.example.ecotrack.ui.components.EcoPrimaryButton
import com.example.ecotrack.ui.components.EcoStatRow
import com.example.ecotrack.ui.components.EcoTonalButton
import com.example.ecotrack.ui.components.Eyebrow
import com.example.ecotrack.ui.components.SectionHeader

// ===========================================================
// SCREEN 4 of 5 - ENTRY DETAIL  (route: "entry/{entryId}")
//
// The interesting part of Lab 4: the route carries ONE int.
// The screen receives the already-resolved EcoEntry from the
// NavHost, which got it from EcoViewModel.entryById(id).
// ===========================================================
@Composable
fun EntryDetailScreen(
    entry: EcoEntry?,
    entryId: Int,
    onBack: () -> Unit,
    onLogAnother: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (entry == null) {
            SectionHeader(
                title = "Entry #$entryId",
                subtitle = "This entry is no longer in the ViewModel."
            )
            EcoCard {
                Eyebrow("NOT FOUND")
                Text(
                    text = "This route points to an entry that has been reset on " +
                        "another screen, so entryById($entryId) returned null.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                EcoTonalButton(
                    text = "BACK TO HISTORY",
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            return@Column
        }

        SectionHeader(
            title = entry.activity,
            subtitle = "Logged on ${entry.dateLabel}"
        )

        EcoCard {
            Eyebrow("WHAT YOU DID")
            EcoStatRow(label = "Activity", value = entry.activity)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            EcoStatRow(label = "Water saved", value = "${entry.litres} L")
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            EcoStatRow(
                label = "Note",
                value = entry.note.ifBlank { "No note added" }
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            EcoStatRow(label = "Entry id", value = "#${entry.id}")
        }

        EcoCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
            Eyebrow(
                text = "HOW THIS SCREEN GOT THE DATA",
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = "Route: entry/${entry.id}\n\n" +
                    "The NavHost read the id from the navigation arguments and asked " +
                    "EcoViewModel.entryById(${entry.id}) for the object, so every field " +
                    "above comes from the shared ViewModel - not from a copy on this screen.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            EcoTonalButton(
                text = "BACK",
                onClick = onBack,
                modifier = Modifier.weight(1f)
            )
            EcoPrimaryButton(
                text = "LOG ANOTHER",
                onClick = onLogAnother,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
