package com.example.hw1_spaceship_game.utilities

import android.content.Context
import android.content.SharedPreferences

class SharedPreferencesManager private constructor(context: Context) {
    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences(SP_FILE_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val SP_FILE_NAME = "SPACESHIP_GAME_SP"
        private const val HIGH_SCORE_KEY = "HIGH_SCORE_KEY"

        @Volatile
        private var instance: SharedPreferencesManager? = null

        fun init(context: Context): SharedPreferencesManager {
            return instance ?: synchronized(this) {
                instance ?: SharedPreferencesManager(context).also { instance = it }
            }
        }

        fun getInstance(): SharedPreferencesManager {
            return instance ?: throw IllegalStateException(
                "SharedPreferencesManager must be initialized by calling init(context) before use."
            )
        }
    }

    fun putInt(key: String, value: Int) {
        sharedPreferences.edit().putInt(key, value).apply()
    }

    fun getInt(key: String, defaultValue: Int = 0): Int {
        return sharedPreferences.getInt(key, defaultValue)
    }

    fun saveHighScore(score: Int) {
        val currentBest = getHighScore()
        if (score > currentBest) {
            putInt(HIGH_SCORE_KEY, score)
        }
    }

    fun getHighScore(): Int {
        return getInt(HIGH_SCORE_KEY, 0)
    }
}
