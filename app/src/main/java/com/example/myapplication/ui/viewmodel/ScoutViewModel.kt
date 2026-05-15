package com.example.myapplication.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.AppDatabase
import com.example.myapplication.data.Athlete
import com.example.myapplication.data.Trial
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class ScoutViewModel(application: Application) : AndroidViewModel(application) {
    private val athleteDao = AppDatabase.getDatabase(application).athleteDao()

    val allAthletes: Flow<List<Athlete>> = athleteDao.getAllAthletes()

    fun getAthleteById(id: Long, onResult: (Athlete?) -> Unit) {
        viewModelScope.launch {
            onResult(athleteDao.getAthleteById(id))
        }
    }

    fun addAthlete(name: String, age: Int, sport: String) {
        viewModelScope.launch {
            athleteDao.insertAthlete(Athlete(name = name, age = age, primarySport = sport))
        }
    }

    fun addTrial(athleteId: Long, trialType: String, value: Double) {
        viewModelScope.launch {
            athleteDao.insertTrial(Trial(athleteId = athleteId, trialType = trialType, value = value))
        }
    }

    fun getTrialsForAthlete(athleteId: Long): Flow<List<Trial>> {
        return athleteDao.getTrialsForAthlete(athleteId)
    }

    fun getLeaderboard(trialType: String): Flow<List<Trial>> {
        return athleteDao.getTrialsByType(trialType)
    }

    // Structured Benchmarks
    data class Benchmark(val type: String, val threshold: Double, val badgeName: String, val isLowerBetter: Boolean)

    private val benchmarks = listOf(
        Benchmark("100m Sprint", 13.0, "District Level Ready (Sprint)", true),
        Benchmark("100m Sprint", 11.5, "State Level Ready (Sprint)", true),
        Benchmark("Long Jump", 5.0, "District Level Ready (Jump)", false),
        Benchmark("Long Jump", 6.5, "State Level Ready (Jump)", false),
        Benchmark("Shot Put", 8.0, "District Level Ready (Shot Put)", false)
    )

    fun getBadges(trials: List<Trial>): List<String> {
        val earnedBadges = mutableListOf<String>()
        benchmarks.forEach { benchmark ->
            val bestTrial = trials.filter { it.trialType == benchmark.type }
                .let { if (benchmark.isLowerBetter) it.minByOrNull { t -> t.value } else it.maxByOrNull { t -> t.value } }
            
            if (bestTrial != null) {
                val earned = if (benchmark.isLowerBetter) bestTrial.value <= benchmark.threshold else bestTrial.value >= benchmark.threshold
                if (earned) earnedBadges.add(benchmark.badgeName)
            }
        }
        return earnedBadges
    }

    fun getUpcomingMilestones(trials: List<Trial>): List<String> {
        val earned = getBadges(trials)
        return benchmarks.filter { !earned.contains(it.badgeName) }
            .map { "${it.type}: ${it.threshold}${if (it.type.contains("Sprint")) "s" else "m"} for ${it.badgeName}" }
    }
}
