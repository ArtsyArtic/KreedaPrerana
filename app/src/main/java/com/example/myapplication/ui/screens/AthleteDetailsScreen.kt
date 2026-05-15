package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.myapplication.data.Athlete
import com.example.myapplication.ui.components.TalentCurveGraph
import com.example.myapplication.ui.viewmodel.ScoutViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AthleteDetailsScreen(athleteId: Long, navController: NavController, viewModel: ScoutViewModel) {
    var athlete by remember { mutableStateOf<Athlete?>(null) }
    val trials by viewModel.getTrialsForAthlete(athleteId).collectAsState(initial = emptyList())
    val badges = viewModel.getBadges(trials)

    LaunchedEffect(athleteId) {
        viewModel.getAthleteById(athleteId) { athlete = it }
    }

    athlete?.let { a ->
        val upcoming = viewModel.getUpcomingMilestones(trials)
        
        Column(modifier = Modifier.padding(16.dp)) {
            Text(a.name, style = MaterialTheme.typography.headlineMedium)
            Text("${a.primarySport} | Age: ${a.age}", style = MaterialTheme.typography.titleMedium)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Graph Section (Ensuring it shows up correctly)
            if (trials.isNotEmpty()) {
                TalentCurveGraph(trials = trials, modifier = Modifier.fillMaxWidth().height(220.dp))
            } else {
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
                        Text("Add a trial to see the progress graph", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            
            if (badges.isNotEmpty()) {
                Text("Milestone Badges Earned", style = MaterialTheme.typography.titleSmall)
                Row(modifier = Modifier.padding(vertical = 4.dp)) {
                    badges.forEach { badge ->
                        AssistChip(
                            onClick = {},
                            label = { Text(badge) },
                            modifier = Modifier.padding(end = 4.dp),
                            colors = AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                        )
                    }
                }
            }

            if (upcoming.isNotEmpty()) {
                Text("Next Targets", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                upcoming.take(2).forEach { goal ->
                    Text("• $goal", style = MaterialTheme.typography.bodySmall)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Performance History", style = MaterialTheme.typography.titleLarge)
                Button(onClick = { navController.navigate("trial_logger/${a.id}") }) {
                    Text("New Trial")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn {
                items(trials) { trial ->
                    val unit = if (trial.trialType.contains("Sprint")) "s" else "m"
                    val date = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(trial.date))
                    ListItem(
                        headlineContent = { Text("${trial.trialType}: ${String.format(Locale.getDefault(), "%.2f", trial.value)}$unit") },
                        supportingContent = { Text(date) }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}
