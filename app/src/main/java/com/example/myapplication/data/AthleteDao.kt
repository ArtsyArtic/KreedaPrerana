package com.example.myapplication.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AthleteDao {
    @Query("SELECT * FROM athletes ORDER BY name ASC")
    fun getAllAthletes(): Flow<List<Athlete>>

    @Query("SELECT * FROM athletes WHERE id = :id")
    suspend fun getAthleteById(id: Long): Athlete?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAthlete(athlete: Athlete): Long

    @Delete
    suspend fun deleteAthlete(athlete: Athlete)

    @Query("SELECT * FROM trials WHERE athleteId = :athleteId ORDER BY date DESC")
    fun getTrialsForAthlete(athleteId: Long): Flow<List<Trial>>

    @Insert
    suspend fun insertTrial(trial: Trial)

    // Using a more flexible query for leaderboard
    @Query("SELECT * FROM trials WHERE trialType = :trialType")
    fun getTrialsByType(trialType: String): Flow<List<Trial>>
}
