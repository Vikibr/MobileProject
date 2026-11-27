package com.example.hw1_spaceship_game.game

enum class GameScreen {
    MAIN_MENU,
    GAMEPLAY,
    GAME_OVER
}

enum class GameSpeed(val label: String, val tickIntervalMs: Long) {
    SLOW("Slow Mode", 450L),
    FAST("Fast Mode", 280L)
}

data class Asteroid(
    val id: Long,
    val lane: Int,
    var row: Int,
    var hasHitPlayer: Boolean = false
)

data class GameState(
    val screen: GameScreen = GameScreen.MAIN_MENU,
    val currentLane: Int = 1, // 0 = Left, 1 = Center, 2 = Right
    val lives: Int = 3,
    val score: Int = 0,
    val highScore: Int = 0,
    val speed: GameSpeed = GameSpeed.SLOW,
    val isPaused: Boolean = false,
    val activeAsteroids: List<Asteroid> = emptyList(),
    val activeExplosions: List<Pair<Int, Int>> = emptyList() // Pair<lane, row>
)
