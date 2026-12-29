package com.example.hw1_spaceship_game.ui.highscores

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.commit
import com.example.hw1_spaceship_game.R

class HighScoresActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_high_scores)

        if (savedInstanceState == null) {
            supportFragmentManager.commit {
                replace(R.id.table_fragment_container, HighScoresTableFragment())
                replace(R.id.map_fragment_container, MapFragment())
            }
        }
    }
}
