package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.viewmodel.ScoutViewModel
import java.util.Locale

@Composable
fun LeaderboardScreen(viewModel: ScoutViewModel) {
    // Standardized Categories
    val types = listOf("100m Sprint", "Long Jump")
    var selectedType by remember { mutableStateOf(types[0]) }
    
    val trials by viewModel.getLeaderboard(selectedType).collectAsState(initial = emptyList())
    val athletes by viewModel.allAthletes.collectAsState(initial = emptyList())
    
    val isLowerBetter = selectedType.contains("Sprint")

    // Logic to get best trial per athlete and sort
    val leaderboardData = trials
        .groupBy { it.athleteId }
        .mapNotNull { (_, athleteTrials) ->
            if (isLowerBetter) {
                athleteTrials.minByOrNull { it.value }
            } else {
                athleteTrials.maxByOrNull { it.value }
            }
        }
        .sortedBy { if (isLowerBetter) it.value else -it.value }

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Leaderboard", style = MaterialTheme.typography.headlineMedium)
        
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            types.forEach { type ->
                FilterChip(
                    selected = selectedType == type,
                    onClick = { selectedType = type },
                    label = { Text(type) },
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (leaderboardData.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text("No data recorded for $selectedType", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.secondary)
            }
        } else {
            LazyColumn {
                itemsIndexed(leaderboardData) { index, trial ->
                    val athleteName = athletes.find { it.id == trial.athleteId }?.name ?: "Unknown Athlete"
                    ListItem(
                        headlineContent = { Text("#${index + 1} - $athleteName") },
                        supportingContent = { 
                            val unit = if (isLowerBetter) "s" else "m"
                            Text("Result: ${String.format(Locale.getDefault(), "%.2f", trial.value)}$unit") 
                        }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}
