package com.example.hw1_spaceship_game.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "high_scores")
data class HighScoreEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val playerName: String,
    val score: Int,
    val timestamp: Long,
    val latitude: Double? = null,
    val longitude: Double? = null
)
