package com.example.hw1_spaceship_game.data

import android.content.Context
import kotlinx.coroutines.flow.Flow

class HighScoreRepository(context: Context) {

    private val dao = AppDatabase.getInstance(context).highScoreDao()

    fun insertScore(score: HighScoreEntity) {
        dao.insertScore(score)
    }

    fun getTop10Scores(): Flow<List<HighScoreEntity>> {
        return dao.getTop10Scores()
    }

    fun getTop10ScoresList(): List<HighScoreEntity> {
        return dao.getTop10ScoresList()
    }
}
