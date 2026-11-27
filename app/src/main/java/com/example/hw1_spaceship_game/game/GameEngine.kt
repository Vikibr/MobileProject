package com.example.hw1_spaceship_game.game

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.hw1_spaceship_game.utils.VibrationHelper
import kotlin.random.Random

class GameEngine {

    var gameState by mutableStateOf(GameState())
        private set

    private var nextAsteroidId = 1L
    private var spawnCounter = 0

    companion object {
        const val TOTAL_LANES = 3
        const val SPACESHIP_ROW = 5
    }

    fun selectSpeed(speed: GameSpeed) {
        gameState = gameState.copy(speed = speed)
    }

    fun startGame() {
        gameState = gameState.copy(
            screen = GameScreen.GAMEPLAY,
            currentLane = 1,
            lives = 3,
            score = 0,
            activeAsteroids = emptyList(),
            activeExplosions = emptyList(),
            isPaused = false,
        )
        spawnCounter = 0
    }

    fun moveLeft(context: Context, onToast: (String) -> Unit) {
        if ((gameState.screen != GameScreen.GAMEPLAY) || gameState.isPaused) return
        if (gameState.currentLane > 0) {
            val newLane = gameState.currentLane - 1
            gameState = gameState.copy(currentLane = newLane)
            checkImmediateCollision(context, newLane, onToast)
        }
    }

    fun moveRight(context: Context, onToast: (String) -> Unit) {
        if ((gameState.screen != GameScreen.GAMEPLAY) || gameState.isPaused) return
        if (gameState.currentLane < TOTAL_LANES - 1) {
            val newLane = gameState.currentLane + 1
            gameState = gameState.copy(currentLane = newLane)
            checkImmediateCollision(context, newLane, onToast)
        }
    }

    fun pauseGame() {
        if (gameState.screen == GameScreen.GAMEPLAY) {
            gameState = gameState.copy(isPaused = true)
        }
    }

    fun resumeGame() {
        if (gameState.screen == GameScreen.GAMEPLAY) {
            gameState = gameState.copy(isPaused = false)
        }
    }

    fun goToMainMenu() {
        gameState = gameState.copy(
            screen = GameScreen.MAIN_MENU,
            isPaused = false,
        )
    }

    /**
     * Executes discrete matrix grid step movement based on guyhon/Spaceship_Game logic:
     * 1. Advances active asteroids by 1 grid row step (row -> row + 1).
     * 2. Spawns new asteroid at row 0.
     * 3. Checks collision when an asteroid reaches SPACESHIP_ROW (row 5).
     */
    fun gameTick(context: Context, onToast: (String) -> Unit) {
        if ((gameState.screen != GameScreen.GAMEPLAY) || gameState.isPaused) return

        // 1. Advance existing asteroids by 1 row step
        val updatedAsteroids = mutableListOf<Asteroid>()
        var newlyScoredPoints = 0

        for (ast in gameState.activeAsteroids) {
            val nextRow = ast.row + 1
            if (nextRow > SPACESHIP_ROW) {
                // Passed spaceship safely beyond grid
                if (!ast.hasHitPlayer) {
                    newlyScoredPoints += 10
                }
            } else {
                updatedAsteroids.add(ast.copy(row = nextRow))
            }
        }

        // 2. Spawn new asteroid at top row (row 0)
        spawnCounter++
        if (spawnCounter % 2 == 0) {
            val occupiedTopLanes = updatedAsteroids.filter { it.row == 0 }.map { it.lane }.toSet()
            if (occupiedTopLanes.size < TOTAL_LANES - 1) {
                val availableLanes = (0 until TOTAL_LANES).filter { it !in occupiedTopLanes }
                if (availableLanes.isNotEmpty()) {
                    val spawnLane = availableLanes[Random.nextInt(availableLanes.size)]
                    updatedAsteroids.add(
                        Asteroid(
                            id = nextAsteroidId++,
                            lane = spawnLane,
                            row = 0,
                        )
                    )
                }
            }
        }

        // 3. Collision detection at bottom row (SPACESHIP_ROW)
        val remainingExplosions = mutableListOf<Pair<Int, Int>>()
        var newLives = gameState.lives
        var hasCrashThisTick = false

        val finalAsteroids = updatedAsteroids.map { ast ->
            if (ast.row == SPACESHIP_ROW && ast.lane == gameState.currentLane && !ast.hasHitPlayer) {
                hasCrashThisTick = true
                remainingExplosions.add(Pair(ast.lane, ast.row))
                ast.copy(hasHitPlayer = true)
            } else {
                ast
            }
        }

        if (hasCrashThisTick) {
            newLives -= 1
            VibrationHelper.triggerVibration(context, 500L)
            onToast("Crash! -1 Life")
        }

        val newScore = gameState.score + newlyScoredPoints
        val newHighScore = maxOf(gameState.highScore, newScore)

        if (newLives <= 0) {
            gameState = gameState.copy(
                lives = 0,
                score = newScore,
                highScore = newHighScore,
                screen = GameScreen.GAME_OVER,
                activeAsteroids = finalAsteroids,
                activeExplosions = remainingExplosions,
            )
        } else {
            gameState = gameState.copy(
                lives = newLives,
                score = newScore,
                highScore = newHighScore,
                activeAsteroids = finalAsteroids,
                activeExplosions = remainingExplosions,
            )
        }
    }

    private fun checkImmediateCollision(context: Context, newLane: Int, onToast: (String) -> Unit) {
        val hitAsteroid = gameState.activeAsteroids.find {
            it.row == SPACESHIP_ROW && it.lane == newLane && !it.hasHitPlayer
        } ?: return

        val updatedAsteroids = gameState.activeAsteroids.map {
            if (it.id == hitAsteroid.id) it.copy(hasHitPlayer = true) else it
        }

        val newLives = gameState.lives - 1
        val newHighScore = maxOf(gameState.highScore, gameState.score)

        VibrationHelper.triggerVibration(context, 500L)
        onToast("Crash! -1 Life")

        if (newLives <= 0) {
            gameState = gameState.copy(
                lives = 0,
                highScore = newHighScore,
                screen = GameScreen.GAME_OVER,
                activeAsteroids = updatedAsteroids,
                activeExplosions = listOf(Pair(newLane, SPACESHIP_ROW)),
            )
        } else {
            gameState = gameState.copy(
                lives = newLives,
                highScore = newHighScore,
                activeAsteroids = updatedAsteroids,
                activeExplosions = listOf(Pair(newLane, SPACESHIP_ROW)),
            )
        }
    }
}
