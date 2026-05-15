package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.myapplication.ui.viewmodel.ScoutViewModel

@Composable
fun DashboardScreen(navController: NavController, viewModel: ScoutViewModel) {
    val athletes by viewModel.allAthletes.collectAsState(initial = emptyList())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Kreeda-Prerana Scout", style = MaterialTheme.typography.headlineLarge)
        Spacer(modifier = Modifier.height(24.dp))
        
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Total Athletes Tracked", style = MaterialTheme.typography.titleMedium)
                Text("${athletes.size}", style = MaterialTheme.typography.displayMedium)
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(
            onClick = { navController.navigate("batch_entry") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Launch Batch Entry")
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Button(
            onClick = { navController.navigate("add_athlete") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add New Athlete")
        }
    }
}
