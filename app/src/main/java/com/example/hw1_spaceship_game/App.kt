package com.example.hw1_spaceship_game

import android.app.Application
import com.example.hw1_spaceship_game.utilities.SharedPreferencesManager
import com.example.hw1_spaceship_game.utilities.SignalManager

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        SignalManager.init(this)
        SharedPreferencesManager.init(this)
    }
}
