package com.example.hw1_spaceship_game.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.hw1_spaceship_game.game.ControlMode
import com.example.hw1_spaceship_game.game.GameEngine
import com.example.hw1_spaceship_game.game.GameScreen
import com.example.hw1_spaceship_game.ui.components.StarfieldBackground
import com.example.hw1_spaceship_game.ui.components.ThreeLaneGameArea
import com.example.hw1_spaceship_game.utilities.SensorControlHelper
import kotlinx.coroutines.delay

@Composable
fun GameplayScreen(
    gameEngine: GameEngine,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val gameState = gameEngine.gameState

    // Sensor mode controller binding - registered when active, unregistered when paused or destroyed
    DisposableEffect(context, gameState.controlMode, gameState.isPaused) {
        if (gameState.controlMode == ControlMode.SENSOR && !gameState.isPaused) {
            val sensorHelper = SensorControlHelper(
                context = context,
                onMoveLeft = { gameEngine.moveLeft() },
                onMoveRight = { gameEngine.moveRight() },
                onSpeedChange = { speed -> gameEngine.setSpeed(speed) }
            )
            sensorHelper.start()
            onDispose {
                sensorHelper.stop()
            }
        } else {
            onDispose {}
        }
    }

    // Game loop tick effect
    LaunchedEffect(gameState.screen, gameState.isPaused, gameState.speed) {
        while (gameState.screen == GameScreen.GAMEPLAY && !gameState.isPaused) {
            delay(gameState.speed.tickIntervalMs)
            gameEngine.gameTick(context)
        }
    }

    StarfieldBackground(modifier = modifier) {
        ThreeLaneGameArea(
            gameState = gameState,
            onMoveLeft = { gameEngine.moveLeft() },
            onMoveRight = { gameEngine.moveRight() },
            onBackToMenu = { gameEngine.goToMainMenu() }
        )
    }
}
