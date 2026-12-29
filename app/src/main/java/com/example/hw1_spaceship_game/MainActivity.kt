package com.example.hw1_spaceship_game

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.hw1_spaceship_game.data.HighScoreRepository
import com.example.hw1_spaceship_game.game.GameEngine
import com.example.hw1_spaceship_game.game.GameScreen
import com.example.hw1_spaceship_game.ui.highscores.HighScoresActivity
import com.example.hw1_spaceship_game.ui.screens.GameplayScreen
import com.example.hw1_spaceship_game.ui.screens.MainMenuScreen
import com.example.hw1_spaceship_game.ui.theme.HW1SpaceshipGameTheme

/**
 * Main Activity host for Jetpack Compose UI screens.
 * Manages runtime permissions, screen navigation, and lifecycle observers.
 */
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
    val context = LocalContext.current
    val repository = remember { HighScoreRepository(context) }
    val gameEngine = remember { GameEngine(repository) }
    val lifecycleOwner = LocalLifecycleOwner.current

    // Request runtime location permission on startup so coordinates can be captured on game over
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { _ -> }

    LaunchedEffect(Unit) {
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasFine && !hasCoarse) {
            permissionLauncher.launch(
                arrayOf(
                    android.Manifest.permission.ACCESS_FINE_LOCATION,
                    android.Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    // Pause game loop when app goes to background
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

    // Main screen routing
    when (gameEngine.gameState.screen) {
        GameScreen.MAIN_MENU -> {
            MainMenuScreen(
                onStartGame = { mode -> gameEngine.startGame(mode) },
                onOpenHighScores = {
                    context.startActivity(Intent(context, HighScoresActivity::class.java))
                }
            )
        }

        GameScreen.GAMEPLAY -> {
            GameplayScreen(gameEngine = gameEngine)
        }

        GameScreen.HIGH_SCORES -> {
            LaunchedEffect(Unit) {
                context.startActivity(Intent(context, HighScoresActivity::class.java))
                gameEngine.goToMainMenu()
            }
        }
    }
}
