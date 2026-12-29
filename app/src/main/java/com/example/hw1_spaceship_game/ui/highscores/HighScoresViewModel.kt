package com.example.hw1_spaceship_game.ui.highscores

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.hw1_spaceship_game.data.HighScoreEntity
import com.example.hw1_spaceship_game.data.HighScoreRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HighScoresViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = HighScoreRepository(application)

    private val _top10Scores = MutableStateFlow<List<HighScoreEntity>>(emptyList())
    val top10Scores: StateFlow<List<HighScoreEntity>> = _top10Scores.asStateFlow()

    private val _selectedScore = MutableStateFlow<HighScoreEntity?>(null)
    val selectedScore: StateFlow<HighScoreEntity?> = _selectedScore.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getTop10Scores().collect { scores ->
                _top10Scores.value = scores
                if (_selectedScore.value == null && scores.isNotEmpty()) {
                    _selectedScore.value = scores.firstOrNull { it.latitude != null && it.longitude != null }
                }
            }
        }
    }

    fun selectScore(score: HighScoreEntity) {
        _selectedScore.value = score
    }
}
