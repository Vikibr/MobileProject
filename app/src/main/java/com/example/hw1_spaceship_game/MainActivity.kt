package com.example.hw1_spaceship_game

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.hw1_spaceship_game.game.GameEngine
import com.example.hw1_spaceship_game.game.GameScreen
import com.example.hw1_spaceship_game.ui.screens.GameOverScreen
import com.example.hw1_spaceship_game.ui.screens.GameplayScreen
import com.example.hw1_spaceship_game.ui.screens.MainMenuScreen
import com.example.hw1_spaceship_game.ui.theme.HW1SpaceshipGameTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HW1SpaceshipGameTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF070B19)
                ) {
                    SpaceshipGameApp()
                }
            }
        }
    }
}

@Composable
fun SpaceshipGameApp() {
    val gameEngine = remember { GameEngine() }
    val lifecycleOwner = LocalLifecycleOwner.current

    // Lifecycle observer for pause/resume game logic
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> gameEngine.pauseGame()
                Lifecycle.Event.ON_RESUME -> gameEngine.resumeGame()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    when (gameEngine.gameState.screen) {
        GameScreen.MAIN_MENU -> {
            MainMenuScreen(
                gameState = gameEngine.gameState,
                onSelectSpeed = { speed -> gameEngine.selectSpeed(speed) },
                onStartGame = { gameEngine.startGame() }
            )
        }

        GameScreen.GAMEPLAY -> {
            GameplayScreen(gameEngine = gameEngine)
        }

        GameScreen.GAME_OVER -> {
            GameOverScreen(
                gameState = gameEngine.gameState,
                onRestart = { gameEngine.startGame() },
                onMainMenu = { gameEngine.goToMainMenu() }
            )
        }
    }
}
