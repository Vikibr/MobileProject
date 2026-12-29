package com.example.hw1_spaceship_game.game

/**
 * Screen state enum for main navigation.
 */
enum class GameScreen {
    MAIN_MENU,
    GAMEPLAY,
    HIGH_SCORES
}

/**
 * Control modes available from the main menu.
 */
enum class ControlMode {
    BUTTON_SLOW,
    BUTTON_FAST,
    SENSOR
}

/**
 * Game speed configuration mapping tick interval in milliseconds.
 */
enum class GameSpeed(val label: String, val tickIntervalMs: Long) {
    SLOW("Slow Mode", 450L),
    FAST("Fast Mode", 280L)
}

/**
 * Asteroid/Coin obstacle representation sitting on grid.
 */
data class Asteroid(
    val id: Long,
    val lane: Int,
    var row: Int,
    var hasHitPlayer: Boolean = false
)

/**
 * Reactive state snapshot for the current game session.
 */
data class GameState(
    val screen: GameScreen = GameScreen.MAIN_MENU,
    val controlMode: ControlMode = ControlMode.BUTTON_SLOW,
    val currentLane: Int = 2, // 5 Lanes (0..4), default center is 2
    val lives: Int = 3,
    val score: Int = 0,
    val speed: GameSpeed = GameSpeed.SLOW,
    val isPaused: Boolean = false,
    val activeAsteroids: List<Asteroid> = emptyList(),
    val activeExplosions: List<Pair<Int, Int>> = emptyList()
)
