package com.example.ecotrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DarkGreen = Color(0xFF245B39)
private val MainGreen = Color(0xFF36854D)
private val LightGreen = Color(0xFFDCECE0)
private val PageBackground = Color(0xFFF4F8F2)
private val GrayText = Color(0xFF718575)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EcoTrackScreen()
        }
    }
}

@Composable
fun EcoTrackScreen() {

    // ===========================================================
    // STATE HOISTING
    // All mutable state lives here, at the top of the screen
    // composable, so every child (TextField / Button / Text) can
    // read it and Compose can recompose when it changes.
    // ===========================================================
    var nameInput by remember { mutableStateOf("") }        // TextField #1
    var welcomeMessage by remember { mutableStateOf("") }   // dynamic UI #1
    var waterInput by remember { mutableStateOf("") }       // TextField #2
    var waterSaved by remember { mutableStateOf(0) }        // running total
    var logMessage by remember { mutableStateOf("") }       // dynamic UI #2

    val dailyGoal = 20                      // litres
    val progress = (waterSaved.toFloat() / dailyGoal).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBackground)
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // ---------- App header + matric number badge ----------
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Your Green Companion",
                        fontSize = 13.sp,
                        color = GrayText
                    )

                    Text(
                        text = "EcoTrack",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreen
                    )
                }

                Box(
                    modifier = Modifier
                        .background(MainGreen, RoundedCornerShape(20.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "A206675",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // ---------- Interactive greeting card ----------
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(20.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "WHO IS TRACKING TODAY?",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MainGreen
                )

                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("Enter your name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MainGreen,
                        focusedLabelColor = MainGreen,
                        cursorColor = MainGreen
                    )
                )

                Button(
                    onClick = {
                        welcomeMessage = if (nameInput.isBlank()) {
                            "Please type your name first."
                        } else {
                            "Welcome, ${nameInput.trim()}! Let's save water today."
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MainGreen
                    )
                ) {
                    Text(
                        text = "SAY HELLO",
                        fontWeight = FontWeight.Bold
                    )
                }

                // Only rendered once the button has been pressed.
                if (welcomeMessage.isNotEmpty()) {
                    Text(
                        text = welcomeMessage,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreen,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(LightGreen, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    )
                }
            }

            // ---------- Daily challenge card (interactive) ----------
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(LightGreen, RoundedCornerShape(20.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "DAILY ECO CHALLENGE",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MainGreen
                        )

                        Spacer(Modifier.height(10.dp))

                        Text(
                            text = "SAVE WATER TODAY!",
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 30.sp,
                            color = DarkGreen
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = "Small actions make a big difference.",
                            fontSize = 13.sp,
                            color = DarkGreen
                        )
                    }

                    Image(
                        painter = painterResource(
                            id = android.R.drawable.ic_menu_gallery
                        ),
                        contentDescription = "Eco challenge image",
                        modifier = Modifier.size(55.dp)
                    )
                }

                OutlinedTextField(
                    value = waterInput,
                    onValueChange = { waterInput = it },
                    label = { Text("Litres of water you saved") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MainGreen,
                        focusedLabelColor = MainGreen,
                        cursorColor = MainGreen
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            val litres = waterInput.toIntOrNull()
                            logMessage = when {
                                litres == null -> "Please enter a number (e.g. 5)."
                                litres <= 0 -> "The number must be more than zero."
                                else -> {
                                    waterSaved += litres
                                    waterInput = ""
                                    "Logged $litres L. Total saved today: $waterSaved L."
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DarkGreen
                        )
                    ) {
                        Text(text = "LOG WATER", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            waterSaved = 0
                            waterInput = ""
                            logMessage = "Counter reset. Start again!"
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = DarkGreen
                        )
                    ) {
                        Text(text = "RESET", fontWeight = FontWeight.Bold)
                    }
                }

                if (logMessage.isNotEmpty()) {
                    Text(
                        text = logMessage,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreen
                    )
                }
            }

            // ---------- Progress card (dynamic) ----------
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(20.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(15.dp)
            ) {
                Text(
                    text = "YOUR GREEN JOURNEY",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreen
                )

                Text(
                    text = "Water saved today",
                    fontSize = 15.sp,
                    color = GrayText
                )

                Text(
                    text = "$waterSaved L / $dailyGoal L",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = MainGreen
                )

                // Progress bar follows the state above.
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .background(LightGreen, RoundedCornerShape(10.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .fillMaxHeight()
                            .background(MainGreen, RoundedCornerShape(10.dp))
                    )
                }

                Text(
                    text = if (progress >= 1f) {
                        "Daily goal reached. Amazing work!"
                    } else {
                        "Keep going! Every litre counts."
                    },
                    fontSize = 13.sp,
                    color = GrayText
                )
            }

            // ---------- Weekly strip ----------
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val days = listOf("M", "T", "W", "T", "F", "S", "S")

                days.forEachIndexed { index, day ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = day, fontSize = 12.sp, color = GrayText)

                        Spacer(Modifier.height(7.dp))

                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(
                                    if (index < 4) Color(0xFFB9E2BD) else Color(0xFFE9EEE9),
                                    RoundedCornerShape(50)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${index + 1}",
                                fontSize = 13.sp,
                                color = DarkGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // ---------- More activities ----------
            Text(
                text = "More Eco Activities",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = DarkGreen
            )

            EcoActivity("Save Energy", "Turn off unused lights", "E")
            EcoActivity("Recycle Waste", "Separate plastic and paper", "R")
        }

        Spacer(modifier = Modifier.height(10.dp))

        // ---------- Bottom navigation ----------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(16.dp))
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Text("Home", color = MainGreen, fontSize = 13.sp)
            Text("Goals", color = GrayText, fontSize = 13.sp)
            Text("Stats", color = GrayText, fontSize = 13.sp)
            Text("Profile", color = GrayText, fontSize = 13.sp)
        }
    }
}

@Composable
fun EcoActivity(
    title: String,
    description: String,
    symbol: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(15.dp))
            .padding(15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .background(LightGreen, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = symbol,
                color = DarkGreen,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column {
            Text(
                text = title,
                color = DarkGreen,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )

            Text(
                text = description,
                color = GrayText,
                fontSize = 12.sp
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EcoTrackPreview() {
    EcoTrackScreen()
}
