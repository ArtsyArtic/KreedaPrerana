package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.myapplication.ui.viewmodel.ScoutViewModel

@Composable
fun BatchEntryScreen(navController: NavController, viewModel: ScoutViewModel) {
    val athletes by viewModel.allAthletes.collectAsState(initial = emptyList())
    var trialType by remember { mutableStateOf("100m Sprint") }
    val entryValues = remember { mutableStateMapOf<Long, String>() }

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Batch Results Logger", style = MaterialTheme.typography.headlineSmall)
        Text("Quickly enter manual results for the whole class", style = MaterialTheme.typography.bodySmall)
        
        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            FilterChip(
                selected = trialType == "100m Sprint",
                onClick = { trialType = "100m Sprint" },
                label = { Text("Sprint (s)") }
            )
            Spacer(modifier = Modifier.width(16.dp))
            FilterChip(
                selected = trialType == "Long Jump",
                onClick = { trialType = "Long Jump" },
                label = { Text("Jump (m)") }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(athletes) { athlete ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Text(
                        athlete.name, 
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    OutlinedTextField(
                        value = entryValues[athlete.id] ?: "",
                        onValueChange = { entryValues[athlete.id] = it },
                        placeholder = { Text("0.00") },
                        modifier = Modifier.width(100.dp),
                        singleLine = true,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal
                        )
                    )
                }
                HorizontalDivider()
            }
        }

        Button(
            onClick = {
                entryValues.forEach { (id, value) ->
                    val dValue = value.toDoubleOrNull()
                    if (dValue != null && dValue > 0) {
                        viewModel.addTrial(id, trialType, dValue)
                    }
                }
                navController.popBackStack()
            },
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
        ) {
            Text("Save All Results")
        }
    }
}
