package com.example.hw1_spaceship_game.game

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.hw1_spaceship_game.data.HighScoreEntity
import com.example.hw1_spaceship_game.data.HighScoreRepository
import com.example.hw1_spaceship_game.utilities.LocationHelper
import com.example.hw1_spaceship_game.utilities.SignalManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.random.Random

/**
 * Core Game Engine controlling player movement across 5 lanes, falling obstacles,
 * collision detection, scoring, and score persistence to Room Database.
 */
class GameEngine(private val repository: HighScoreRepository) {

    var gameState by mutableStateOf(GameState())
        private set

    private var nextAsteroidId = 1L
    private var spawnCounter = 0

    companion object {
        const val TOTAL_LANES = 5
        const val SPACESHIP_ROW = 7 // 8 rows total: 0..7
    }

    fun setSpeed(speed: GameSpeed) {
        if (gameState.speed != speed) {
            gameState = gameState.copy(speed = speed)
        }
    }

    fun startGame(mode: ControlMode) {
        val selectedSpeed = when (mode) {
            ControlMode.BUTTON_SLOW -> GameSpeed.SLOW
            ControlMode.BUTTON_FAST -> GameSpeed.FAST
            ControlMode.SENSOR -> GameSpeed.SLOW
        }

        gameState = gameState.copy(
            screen = GameScreen.GAMEPLAY,
            controlMode = mode,
            speed = selectedSpeed,
            currentLane = 2,
            lives = 3,
            score = 0,
            activeAsteroids = emptyList(),
            activeExplosions = emptyList(),
            isPaused = false
        )
        spawnCounter = 0
    }

    fun goToMainMenu() {
        gameState = gameState.copy(screen = GameScreen.MAIN_MENU, isPaused = false)
    }

    fun goToHighScores() {
        gameState = gameState.copy(screen = GameScreen.HIGH_SCORES, isPaused = false)
    }

    // Move spaceship 1 lane to the left
    fun moveLeft() {
        if (gameState.isPaused || gameState.screen != GameScreen.GAMEPLAY) return
        if (gameState.currentLane > 0) {
            val newLane = gameState.currentLane - 1
            gameState = gameState.copy(currentLane = newLane)
            checkImmediateCollision(newLane)
        }
    }

    // Move spaceship 1 lane to the right
    fun moveRight() {
        if (gameState.isPaused || gameState.screen != GameScreen.GAMEPLAY) return
        if (gameState.currentLane < TOTAL_LANES - 1) {
            val newLane = gameState.currentLane + 1
            gameState = gameState.copy(currentLane = newLane)
            checkImmediateCollision(newLane)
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

    /**
     * Advances game tick:
     * 1. Moves falling asteroids down 1 row step.
     * 2. Spawns new obstacles at row 0.
     * 3. Checks for collisions at row 7.
     */
    fun gameTick(context: Context) {
        if (gameState.isPaused || gameState.screen != GameScreen.GAMEPLAY) return

        // Advance existing asteroids
        val updatedAsteroids = mutableListOf<Asteroid>()
        var newlyScoredPoints = 0

        for (ast in gameState.activeAsteroids) {
            val nextRow = ast.row + 1
            if (nextRow > SPACESHIP_ROW) {
                if (!ast.hasHitPlayer) {
                    newlyScoredPoints += 10
                }
            } else {
                updatedAsteroids.add(ast.copy(row = nextRow))
            }
        }

        // Spawn new obstacles at top row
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
                            row = 0
                        )
                    )
                }
            }
        }

        // Collision detection at player row
        var newLives = gameState.lives
        var hasCrashThisTick = false

        val finalAsteroids = updatedAsteroids.map { ast ->
            if (ast.row == SPACESHIP_ROW && ast.lane == gameState.currentLane && !ast.hasHitPlayer) {
                hasCrashThisTick = true
                ast.copy(hasHitPlayer = true)
            } else {
                ast
            }
        }

        if (hasCrashThisTick) {
            newLives -= 1
            SignalManager.getInstance().vibrate(500L)
        }

        val newScore = gameState.score + newlyScoredPoints

        if (newLives <= 0) {
            handleGameOver(context, newScore)
        } else {
            if (hasCrashThisTick) {
                SignalManager.getInstance().toast("Crash! -1 Life")
            }
            gameState = gameState.copy(
                lives = newLives,
                score = newScore,
                activeAsteroids = finalAsteroids
            )
        }
    }

    private fun checkImmediateCollision(newLane: Int) {
        val hitAsteroid = gameState.activeAsteroids.find {
            it.row == SPACESHIP_ROW && it.lane == newLane && !it.hasHitPlayer
        } ?: return

        val newLives = gameState.lives - 1
        SignalManager.getInstance().vibrate(500L)

        if (newLives <= 0) {
            gameState = gameState.copy(lives = 0)
        } else {
            SignalManager.getInstance().toast("Crash! -1 Life")
            val updatedAsteroids = gameState.activeAsteroids.map {
                if (it.id == hitAsteroid.id) it.copy(hasHitPlayer = true) else it
            }
            gameState = gameState.copy(
                lives = newLives,
                activeAsteroids = updatedAsteroids
            )
        }
    }

    // Save final score and current device location to Room Database on game over
    private fun handleGameOver(context: Context, finalScore: Int) {
        SignalManager.getInstance().toast("Game Over! Saving Score...")

        CoroutineScope(Dispatchers.IO).launch {
            val location = LocationHelper.getCurrentLocation(context)
            val record = HighScoreEntity(
                playerName = "Space Pilot",
                score = finalScore,
                timestamp = System.currentTimeMillis(),
                latitude = location?.first,
                longitude = location?.second
            )
            repository.insertScore(record)
        }

        gameState = gameState.copy(
            screen = GameScreen.GAMEPLAY,
            controlMode = gameState.controlMode,
            currentLane = 2,
            lives = 3,
            score = 0,
            activeAsteroids = emptyList(),
            activeExplosions = emptyList()
        )
        spawnCounter = 0
    }
}
