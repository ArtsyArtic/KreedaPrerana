package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myapplication.ui.screens.*
import com.example.myapplication.ui.viewmodel.ScoutViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KreedaPreranaApp()
        }
    }
}

@Composable
fun KreedaPreranaApp() {
    val navController = rememberNavController()
    val viewModel: ScoutViewModel = viewModel()

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate("dashboard") },
                    icon = { Text("DB") },
                    label = { Text("Dashboard") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate("athletes") },
                    icon = { Text("AT") },
                    label = { Text("Athletes") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate("leaderboard") },
                    icon = { Text("LB") },
                    label = { Text("Leaderboard") }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "dashboard",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("dashboard") { DashboardScreen(navController, viewModel) }
            composable("athletes") { AthleteListScreen(navController, viewModel) }
            composable("add_athlete") { AddAthleteScreen(navController, viewModel) }
            composable(
                "athlete_details/{athleteId}",
                arguments = listOf(navArgument("athleteId") { type = NavType.LongType })
            ) { backStackEntry ->
                val athleteId = backStackEntry.arguments?.getLong("athleteId") ?: 0L
                AthleteDetailsScreen(athleteId, navController, viewModel)
            }
            composable(
                "trial_logger/{athleteId}",
                arguments = listOf(navArgument("athleteId") { type = NavType.LongType })
            ) { backStackEntry ->
                val athleteId = backStackEntry.arguments?.getLong("athleteId") ?: 0L
                TrialLoggerScreen(athleteId, navController, viewModel)
            }
            composable("leaderboard") { LeaderboardScreen(viewModel) }
            composable("batch_entry") { BatchEntryScreen(navController, viewModel) }
        }
    }
}
