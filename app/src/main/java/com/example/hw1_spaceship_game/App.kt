package com.example.hw1_spaceship_game

import android.app.Application
import com.example.hw1_spaceship_game.utilities.SignalManager

/**
 * Base Application class for HW1 Spaceship Game.
 * Initializes app-wide singletons and manager components.
 */
class App : Application() {

    override fun onCreate() {
        super.onCreate()
        // Initialize SignalManager for sound, toast, and haptic feedback
        SignalManager.init(this)
    }
}
