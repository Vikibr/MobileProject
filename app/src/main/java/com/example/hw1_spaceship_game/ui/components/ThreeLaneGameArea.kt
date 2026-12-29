package com.example.hw1_spaceship_game.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hw1_spaceship_game.R
import com.example.hw1_spaceship_game.game.Asteroid
import com.example.hw1_spaceship_game.game.ControlMode
import com.example.hw1_spaceship_game.game.GameEngine
import com.example.hw1_spaceship_game.game.GameState
import com.example.hw1_spaceship_game.ui.theme.HW1SpaceshipGameTheme
import kotlin.math.roundToInt

@Composable
fun ThreeLaneGameArea(
    gameState: GameState,
    onMoveLeft: () -> Unit,
    onMoveRight: () -> Unit,
    onBackToMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(bottom = 16.dp)
    ) {
        // 1. Top Bar (Safely below status/notification bar)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = onBackToMenu,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1E293B)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFF00E5FF)),
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text(
                        text = "⬅️ Menu",
                        color = Color(0xFF00E5FF),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                LivesIndicator(currentLives = gameState.lives)
            }

            Box(
                modifier = Modifier
                    .background(
                        Color(0xFF162447).copy(alpha = 0.8f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .border(1.dp, Color(0xFF00E5FF), RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "SCORE: ${gameState.score}",
                    color = Color(0xFF00E5FF),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // 2. Main 5-Lane Grid Play Area
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .background(
                    Color(0xFF0F172A).copy(alpha = 0.7f),
                    shape = RoundedCornerShape(16.dp)
                )
                .border(2.dp, Color(0xFF1E293B), RoundedCornerShape(16.dp))
        ) {
            val totalWidthPx = constraints.maxWidth.toFloat()
            val totalHeightPx = constraints.maxHeight.toFloat()
            val laneWidthPx = totalWidthPx / GameEngine.TOTAL_LANES.toFloat() // 5 Lanes
            val rowHeightPx = totalHeightPx / 8f // 8 Rows (0..7)

            val astSizePx = with(density) { 42.dp.toPx() }
            val shipSizePx = with(density) { 48.dp.toPx() }

            // 5 Vertical Lane Dividers
            Row(modifier = Modifier.fillMaxSize()) {
                repeat(GameEngine.TOTAL_LANES) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .border(
                                width = 0.5.dp,
                                color = Color(0xFF334155).copy(alpha = 0.5f)
                            )
                    )
                }
            }

            // Render Moving Asteroids across 5 lanes
            for (asteroid in gameState.activeAsteroids) {
                val yPos = asteroid.row * rowHeightPx + (rowHeightPx / 2f) - (astSizePx / 2f)
                val xPos = asteroid.lane * laneWidthPx + (laneWidthPx / 2f) - (astSizePx / 2f)

                if (asteroid.hasHitPlayer) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_explosion),
                        contentDescription = "Explosion",
                        modifier = Modifier
                            .size(46.dp)
                            .offset { IntOffset(xPos.roundToInt(), yPos.roundToInt()) }
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.ic_asteroid),
                        contentDescription = "Asteroid",
                        modifier = Modifier
                            .size(42.dp)
                            .offset { IntOffset(xPos.roundToInt(), yPos.roundToInt()) }
                    )
                }
            }

            // Render Player Spaceship at Row 7 across 5 lanes (0..4)
            val animatedSpaceshipX by animateFloatAsState(
                targetValue = gameState.currentLane * laneWidthPx + (laneWidthPx / 2f) - (shipSizePx / 2f),
                animationSpec = tween(durationMillis = 150),
                label = "SpaceshipLaneAnimation"
            )
            val spaceshipY = GameEngine.SPACESHIP_ROW * rowHeightPx + (rowHeightPx / 2f) - (shipSizePx / 2f)

            Image(
                painter = painterResource(id = R.drawable.ic_spaceship),
                contentDescription = "Spaceship",
                modifier = Modifier
                    .size(48.dp)
                    .offset { IntOffset(animatedSpaceshipX.roundToInt(), spaceshipY.roundToInt()) }
            )
        }

        // 3. Bottom Controls - Show arrow buttons ONLY when NOT in Sensor Mode
        if (gameState.controlMode != ControlMode.SENSOR) {
            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onMoveLeft,
                    modifier = Modifier
                        .weight(1f)
                        .height(68.dp)
                        .padding(end = 12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1E293B)
                    ),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, Color(0xFF00E5FF))
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_left),
                        contentDescription = "Move Left",
                        tint = Color(0xFF00E5FF),
                        modifier = Modifier.size(44.dp)
                    )
                }

                Button(
                    onClick = onMoveRight,
                    modifier = Modifier
                        .weight(1f)
                        .height(68.dp)
                        .padding(start = 12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1E293B)
                    ),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, Color(0xFF00E5FF))
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_right),
                        contentDescription = "Move Right",
                        tint = Color(0xFF00E5FF),
                        modifier = Modifier.size(44.dp)
                    )
                }
            }
        }
    }
}

// For screen preview
@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
fun ThreeLaneGameAreaPreview() {
    HW1SpaceshipGameTheme {
        StarfieldBackground {
            ThreeLaneGameArea(
                gameState = GameState(
                    lives = 3,
                    score = 120,
                    activeAsteroids = listOf(
                        Asteroid(id = 1L, lane = 0, row = 1),
                        Asteroid(id = 2L, lane = 4, row = 3)
                    )
                ),
                onMoveLeft = {},
                onMoveRight = {},
                onBackToMenu = {}
            )
        }
    }
}
