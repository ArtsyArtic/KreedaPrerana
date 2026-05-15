package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.myapplication.ui.viewmodel.ScoutViewModel
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun TrialLoggerScreen(athleteId: Long, navController: NavController, viewModel: ScoutViewModel) {
    // Simplified and Clear Categories
    val trialTypes = listOf("100m Sprint", "Long Jump")
    var trialType by remember { mutableStateOf(trialTypes[0]) }
    var timerRunning by remember { mutableStateOf(false) }
    var timeMillis by remember { mutableLongStateOf(0L) }
    var distanceInput by remember { mutableStateOf("") }

    val isTimeBased = trialType == "100m Sprint"

    LaunchedEffect(timerRunning) {
        if (timerRunning) {
            var lastTime = System.currentTimeMillis()
            while (timerRunning) {
                delay(10)
                val currentTime = System.currentTimeMillis()
                timeMillis += (currentTime - lastTime)
                lastTime = currentTime
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Digital Scout Logger", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(16.dp))

        // Fixed Tab Layout
        TabRow(selectedTabIndex = trialTypes.indexOf(trialType)) {
            trialTypes.forEach { type ->
                Tab(
                    selected = trialType == type,
                    onClick = { 
                        trialType = type 
                        timerRunning = false
                        timeMillis = 0L
                        distanceInput = ""
                    },
                    text = { Text(type) }
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        if (isTimeBased) {
            Text(
                "High-Precision Stopwatch",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                String.format(Locale.getDefault(), "%.2f", timeMillis / 1000.0),
                style = MaterialTheme.typography.displayLarge
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row {
                Button(
                    onClick = { timerRunning = !timerRunning },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (timerRunning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(if (timerRunning) "STOP" else "START")
                }
                Spacer(modifier = Modifier.width(16.dp))
                OutlinedButton(
                    onClick = { 
                        timerRunning = false
                        timeMillis = 0L 
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("RESET")
                }
            }
        } else {
            Text(
                "Log Jump Distance",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = distanceInput,
                onValueChange = { distanceInput = it },
                label = { Text("Result in Meters (m)") },
                placeholder = { Text("e.g. 5.45") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal
                ),
                singleLine = true
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                val value = if (isTimeBased) timeMillis / 1000.0 else distanceInput.toDoubleOrNull() ?: 0.0
                if (value > 0) {
                    viewModel.addTrial(athleteId, trialType, value)
                    navController.popBackStack()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = (isTimeBased && timeMillis > 0) || (!isTimeBased && distanceInput.toDoubleOrNull() != null)
        ) {
            Text("SAVE RESULT")
        }
    }
}
