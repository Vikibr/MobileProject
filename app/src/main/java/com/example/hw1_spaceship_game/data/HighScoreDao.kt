package com.example.hw1_spaceship_game.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HighScoreDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertScore(highScore: HighScoreEntity): Long

    @Query("SELECT * FROM high_scores ORDER BY score DESC, timestamp DESC LIMIT 10")
    fun getTop10Scores(): Flow<List<HighScoreEntity>>

    @Query("SELECT * FROM high_scores ORDER BY score DESC, timestamp DESC LIMIT 10")
    fun getTop10ScoresList(): List<HighScoreEntity>

    @Query("SELECT * FROM high_scores ORDER BY score DESC, timestamp DESC")
    fun getAllScores(): Flow<List<HighScoreEntity>>
}
