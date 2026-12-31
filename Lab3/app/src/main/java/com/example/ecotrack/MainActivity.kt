package com.example.ecotrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ecotrack.ui.theme.EcoTrackTheme

// ===========================================================
// LAB 3 - MATERIAL DESIGN
// Lab 2 behaviour is kept exactly the same (greeting + water
// logging with hoisted state); everything visual now comes
// from the Material 3 theme:
//
//   1. Theming  - MaterialTheme.colorScheme / typography /
//                 shapes, wrapped by EcoTrackTheme().
//   2. Cards    - every section is a Card composable using the
//                 theme elevation, shape and container colours.
//   3. Animation- activity cards expand/collapse with
//                 animateContentSize(), the chevron rotates
//                 with animateFloatAsState() and the progress
//                 bar animates to its new value.
// ===========================================================

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Android 15+ draws edge-to-edge anyway; this also lets the system pick
        // dark status-bar icons in the light theme and light ones in dark.
        enableEdgeToEdge()
        setContent {
            // The single entry point of the design system.
            EcoTrackTheme {
                EcoTrackApp()
            }
        }
    }
}

@Composable
fun EcoTrackApp() {

    // ===========================================================
    // STATE HOISTING (same pattern as Lab 2)
    // All mutable state lives here, at the top of the screen, so
    // every card below is a stateless composable that receives a
    // value and a callback.
    // ===========================================================
    var nameInput by remember { mutableStateOf("") }
    var greeting by remember { mutableStateOf("") }
    var greetingIsError by remember { mutableStateOf(false) }

    var waterInput by remember { mutableStateOf("") }
    var waterSaved by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf("") }
    var feedbackIsError by remember { mutableStateOf(false) }

    var selectedTab by remember { mutableIntStateOf(0) }

    val dailyGoal = 20
    val progress = (waterSaved.toFloat() / dailyGoal).coerceIn(0f, 1f)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { EcoTrackTopBar() },
        bottomBar = { EcoTrackBottomBar(selectedTab) { selectedTab = it } }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            HeroCard()

            GreetingCard(
                name = nameInput,
                onNameChange = { nameInput = it },
                message = greeting,
                isError = greetingIsError,
                onSayHello = {
                    if (nameInput.isBlank()) {
                        greeting = "Please type your name first."
                        greetingIsError = true
                    } else {
                        greeting = "Welcome, ${nameInput.trim()}! Let's save water today."
                        greetingIsError = false
                    }
                }
            )

            ChallengeCard(
                waterInput = waterInput,
                onWaterChange = { waterInput = it },
                feedback = feedback,
                isError = feedbackIsError,
                onLogWater = {
                    val litres = waterInput.toIntOrNull()
                    when {
                        litres == null -> {
                            feedback = "Please enter a number (e.g. 5)."
                            feedbackIsError = true
                        }

                        litres <= 0 -> {
                            feedback = "The number must be more than zero."
                            feedbackIsError = true
                        }

                        else -> {
                            waterSaved += litres
                            waterInput = ""
                            feedback = "Logged $litres L. Total saved today: $waterSaved L."
                            feedbackIsError = false
                        }
                    }
                },
                onReset = {
                    waterSaved = 0
                    waterInput = ""
                    feedback = "Counter reset. Start again!"
                    feedbackIsError = false
                }
            )

            ProgressCard(saved = waterSaved, goal = dailyGoal, progress = progress)

            SectionHeader(
                title = "More Eco Activities",
                subtitle = "Tap a card to expand it"
            )

            EcoActivityCard(
                symbol = "E",
                title = "Save Energy",
                description = "Turn off unused lights",
                detail = "Unplug chargers and switch off lights when you leave a room. " +
                    "A single LED bulb left on all day wastes about 0.2 kWh."
            )

            EcoActivityCard(
                symbol = "R",
                title = "Recycle Waste",
                description = "Separate plastic and paper",
                detail = "Rinse containers and keep paper dry. Sorted waste is recycled " +
                    "far more often than mixed waste from a single bin."
            )

            EcoActivityCard(
                symbol = "S",
                title = "Shop Local",
                description = "Buy what grows nearby",
                detail = "Local produce travels shorter distances, so the same meal can " +
                    "carry a much smaller carbon footprint."
            )

            Spacer(Modifier.height(4.dp))
        }
    }
}

// -----------------------------------------------------------
// 1. THEMED APP BAR
// -----------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EcoTrackTopBar() {
    TopAppBar(
        title = {
            Column {
                Text(
                    text = "EcoTrack",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "YOUR GREEN COMPANION",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        actions = {
            // Matric number badge, kept visible on screen.
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(end = 16.dp)
            ) {
                Text(
                    text = "A206675",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    )
}

// -----------------------------------------------------------
// 2. HERO CARD - primaryContainer + onPrimaryContainer tokens
// -----------------------------------------------------------
@Composable
private fun HeroCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "SDG 12 · RESPONSIBLE CONSUMPTION",
                style = MaterialTheme.typography.labelSmall
            )
            Text(
                text = "Every litre counts.",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "Log the water you save today and watch your green journey grow.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

// -----------------------------------------------------------
// 3. GREETING CARD - inputs + button inside a Card
// -----------------------------------------------------------
@Composable
private fun GreetingCard(
    name: String,
    onNameChange: (String) -> Unit,
    message: String,
    isError: Boolean,
    onSayHello: () -> Unit
) {
    EcoCard {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Eyebrow("WHO IS TRACKING TODAY?")

            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                label = { Text("Enter your name") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = onSayHello,
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(
                    text = "SAY HELLO",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            // Only rendered after the button has been pressed.
            if (message.isNotEmpty()) {
                MessageBox(text = message, isError = isError)
            }
        }
    }
}

// -----------------------------------------------------------
// 4. CHALLENGE CARD - state driven feedback
// -----------------------------------------------------------
@Composable
private fun ChallengeCard(
    waterInput: String,
    onWaterChange: (String) -> Unit,
    feedback: String,
    isError: Boolean,
    onLogWater: () -> Unit,
    onReset: () -> Unit
) {
    EcoCard {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Eyebrow("DAILY ECO CHALLENGE")

            Text(
                text = "Save water today!",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Small actions make a big difference.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = waterInput,
                onValueChange = onWaterChange,
                label = { Text("Litres of water you saved") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onLogWater,
                    modifier = Modifier.weight(1f),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(
                        text = "LOG WATER",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                FilledTonalButton(
                    onClick = onReset,
                    modifier = Modifier.weight(1f),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(
                        text = "RESET",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            if (feedback.isNotEmpty()) {
                MessageBox(text = feedback, isError = isError)
            }
        }
    }
}

// -----------------------------------------------------------
// 5. PROGRESS CARD - animated progress + weekly dots
// -----------------------------------------------------------
@Composable
private fun ProgressCard(saved: Int, goal: Int, progress: Float) {
    // The bar animates to the new value instead of jumping.
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 600),
        label = "progress"
    )

    // Demo week: every 4 litres fills one day dot.
    val daysDone = (saved / 4).coerceIn(0, 7)
    val days = listOf("M", "T", "W", "T", "F", "S", "S")

    EcoCard {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Eyebrow("YOUR GREEN JOURNEY")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "$saved L",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "of $goal L goal",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }

            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(MaterialTheme.shapes.small),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Text(
                text = if (progress >= 1f) {
                    "Daily goal reached. Amazing work!"
                } else {
                    "Keep going! Every litre counts."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Text(
                text = "THIS WEEK · $daysDone OF 7 DAYS",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                days.forEachIndexed { index, day ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = day,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(
                                    color = if (index < daysDone) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${index + 1}",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (index < daysDone) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------
// 6. EXPANDABLE ACTIVITY CARD - the Lab 3 animation
// -----------------------------------------------------------
@Composable
private fun EcoActivityCard(
    symbol: String,
    title: String,
    description: String,
    detail: String
) {
    // UI-only state: it belongs to this card, nothing above cares.
    var expanded by remember { mutableStateOf(false) }

    // Chevron rotates 180 degrees while the card expands.
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMediumLow),
        label = "chevron"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            // animateContentSize() animates the card from its collapsed
            // height to its expanded height, so the extra detail slides
            // open instead of snapping into place.
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = 0.8f,
                    stiffness = Spring.StiffnessMediumLow
                )
            ),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = cardContainer()),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .clickable { expanded = !expanded }
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = symbol,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }

                Spacer(Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = "▾",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.rotate(chevronRotation)
                )
            }

            // The extra content only exists while expanded; the card
            // height animates between the two states.
            if (expanded) {
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(12.dp))
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "TAP AGAIN TO COLLAPSE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

// -----------------------------------------------------------
// 7. SHARED SMALL COMPOSABLES
// -----------------------------------------------------------
// Cards sit one step above the background. In the light scheme that is
// surfaceContainerLowest (pure white); in the dark scheme that token is pure
// black and would sink into the background, so we take surfaceContainer
// instead. Same idea, correct contrast in both schemes.
@Composable
private fun cardContainer(): Color {
    val scheme = MaterialTheme.colorScheme
    return if (scheme.surfaceContainerLowest.luminance() < 0.05f) {
        scheme.surfaceContainer
    } else {
        scheme.surfaceContainerLowest
    }
}

@Composable
private fun EcoCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = cardContainer()),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            content()
        }
    }
}

@Composable
private fun Eyebrow(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun MessageBox(text: String, isError: Boolean) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = if (isError) {
            MaterialTheme.colorScheme.errorContainer
        } else {
            MaterialTheme.colorScheme.secondaryContainer
        },
        contentColor = if (isError) {
            MaterialTheme.colorScheme.onErrorContainer
        } else {
            MaterialTheme.colorScheme.onSecondaryContainer
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(12.dp)
        )
    }
}

@Composable
private fun SectionHeader(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// -----------------------------------------------------------
// 8. BOTTOM NAVIGATION (themed NavigationBar)
// -----------------------------------------------------------
@Composable
private fun EcoTrackBottomBar(selected: Int, onSelect: (Int) -> Unit) {
    val items = listOf("Home", "Goals", "Stats", "Profile")

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 0.dp
    ) {
        items.forEachIndexed { index, label ->
            val isSelected = selected == index
            NavigationBarItem(
                selected = isSelected,
                onClick = { onSelect(index) },
                icon = {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                shape = CircleShape
                            )
                    )
                },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

// -----------------------------------------------------------
// PREVIEWS
// -----------------------------------------------------------
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun EcoTrackLightPreview() {
    EcoTrackTheme(darkTheme = false) {
        EcoTrackApp()
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun EcoTrackDarkPreview() {
    EcoTrackTheme(darkTheme = true) {
        EcoTrackApp()
    }
}
