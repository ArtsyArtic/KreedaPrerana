package com.example.myapplication.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.myapplication.ui.viewmodel.ScoutViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AthleteListScreen(navController: NavController, viewModel: ScoutViewModel) {
    val athletes by viewModel.allAthletes.collectAsState(initial = emptyList())

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate("add_athlete") }) {
                Icon(Icons.Default.Add, contentDescription = "Add Athlete")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            Text(
                "Athletes",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(16.dp)
            )
            LazyColumn {
                items(athletes) { athlete ->
                    ListItem(
                        headlineContent = { Text(athlete.name) },
                        supportingContent = { Text("${athlete.primarySport} | Age: ${athlete.age}") },
                        modifier = Modifier.clickable {
                            navController.navigate("athlete_details/${athlete.id}")
                        }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}
