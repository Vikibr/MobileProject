package com.example.hw1_spaceship_game.game

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.hw1_spaceship_game.utilities.SignalManager
import kotlin.random.Random

// Core game engine controlling state, 3-lane spaceship position, falling asteroids, collisions, and scores.
class GameEngine {

    var gameState by mutableStateOf(GameState())
        private set

    private var nextAsteroidId = 1L
    private var spawnCounter = 0

    companion object {
        const val TOTAL_LANES = 3
        const val SPACESHIP_ROW = 5
    }

    // Shifts spaceship left by 1 lane and checks for collisions
    fun moveLeft() {
        if (gameState.isPaused) return
        if (gameState.currentLane > 0) {
            val newLane = gameState.currentLane - 1
            gameState = gameState.copy(currentLane = newLane)
            checkImmediateCollision(newLane)
        }
    }

    // Shifts spaceship right by 1 lane and checks for collisions
    fun moveRight() {
        if (gameState.isPaused) return
        if (gameState.currentLane < TOTAL_LANES - 1) {
            val newLane = gameState.currentLane + 1
            gameState = gameState.copy(currentLane = newLane)
            checkImmediateCollision(newLane)
        }
    }

    fun pauseGame() {
        gameState = gameState.copy(isPaused = true)
    }

    fun resumeGame() {
        gameState = gameState.copy(isPaused = false)
    }

    /**
     * Main game loop tick:
     * 1. Advances active asteroids down 1 row.
     * 2. Spawns new asteroids at top row.
     * 3. Handles collisions and auto-restarts with 3 lives when lives reach 0.
     */
    fun gameTick() {
        if (gameState.isPaused) return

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
            // Automatically restart game with 3 lives when reaching 0 lives
            SignalManager.getInstance().toast("Game Over! Restarting...")
            gameState = gameState.copy(
                screen = GameScreen.GAMEPLAY,
                currentLane = 1,
                lives = 3,
                score = 0,
                activeAsteroids = emptyList(),
                activeExplosions = emptyList(),
            )
            spawnCounter = 0
        } else {
            if (hasCrashThisTick) {
                SignalManager.getInstance().toast("Crash! -1 Life")
            }
            gameState = gameState.copy(
                lives = newLives,
                score = newScore,
                activeAsteroids = finalAsteroids,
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
            // Automatically restart game with 3 lives when reaching 0 lives
            SignalManager.getInstance().toast("Game Over! Restarting...")
            gameState = gameState.copy(
                screen = GameScreen.GAMEPLAY,
                currentLane = 1,
                lives = 3,
                score = 0,
                activeAsteroids = emptyList(),
                activeExplosions = emptyList(),
            )
            spawnCounter = 0
        } else {
            SignalManager.getInstance().toast("Crash! -1 Life")
            val updatedAsteroids = gameState.activeAsteroids.map {
                if (it.id == hitAsteroid.id) it.copy(hasHitPlayer = true) else it
            }
            gameState = gameState.copy(
                lives = newLives,
                activeAsteroids = updatedAsteroids,
            )
        }
    }
}
