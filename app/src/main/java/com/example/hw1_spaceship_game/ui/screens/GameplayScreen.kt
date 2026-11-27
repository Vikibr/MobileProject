package com.example.hw1_spaceship_game.ui.screens

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.hw1_spaceship_game.game.GameEngine
import com.example.hw1_spaceship_game.game.GameScreen
import com.example.hw1_spaceship_game.ui.components.StarfieldBackground
import com.example.hw1_spaceship_game.ui.components.ThreeLaneGameArea
import kotlinx.coroutines.delay

@Composable
fun GameplayScreen(
    gameEngine: GameEngine,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val gameState = gameEngine.gameState

    val showToast: (String) -> Unit = { message ->
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    // Game loop tick effect
    LaunchedEffect(gameState.screen, gameState.isPaused, gameState.speed) {
        while (gameState.screen == GameScreen.GAMEPLAY && !gameState.isPaused) {
            delay(gameState.speed.tickIntervalMs)
            gameEngine.gameTick(context, showToast)
        }
    }

    StarfieldBackground(modifier = modifier) {
        ThreeLaneGameArea(
            gameState = gameState,
            onMoveLeft = { gameEngine.moveLeft(context, showToast) },
            onMoveRight = { gameEngine.moveRight(context, showToast) }
        )
    }
}
