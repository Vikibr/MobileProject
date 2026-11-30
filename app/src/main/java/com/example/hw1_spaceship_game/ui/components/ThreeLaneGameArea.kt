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
import com.example.hw1_spaceship_game.game.GameState
import com.example.hw1_spaceship_game.ui.theme.HW1SpaceshipGameTheme
import kotlin.math.roundToInt

@Composable
fun ThreeLaneGameArea(
    gameState: GameState,
    onMoveLeft: () -> Unit,
    onMoveRight: () -> Unit,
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
            LivesIndicator(currentLives = gameState.lives)

            Box(
                modifier = Modifier
                    .background(
                        Color(0xFF162447).copy(alpha = 0.8f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .border(1.dp, Color(0xFF00E5FF), RoundedCornerShape(12.dp))
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "SCORE: ${gameState.score}",
                    color = Color(0xFF00E5FF),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // 2. Main 3-Lane Grid Play Area
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .background(
                    Color(0xFF0F172A).copy(alpha = 0.7f),
                    shape = RoundedCornerShape(16.dp)
                )
                .border(2.dp, Color(0xFF1E293B), RoundedCornerShape(16.dp))
        ) {
            val totalWidthPx = constraints.maxWidth.toFloat()
            val totalHeightPx = constraints.maxHeight.toFloat()
            val laneWidthPx = totalWidthPx / 3f
            val rowHeightPx = totalHeightPx / 6f

            val astSizePx = with(density) { 54.dp.toPx() }
            val shipSizePx = with(density) { 60.dp.toPx() }

            // Lane Dividers
            Row(modifier = Modifier.fillMaxSize()) {
                repeat(3) {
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

            // Render Moving Asteroids
            for (asteroid in gameState.activeAsteroids) {
                val yPos = asteroid.row * rowHeightPx + (rowHeightPx / 2f) - (astSizePx / 2f)
                val xPos = asteroid.lane * laneWidthPx + (laneWidthPx / 2f) - (astSizePx / 2f)

                if (asteroid.hasHitPlayer) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_explosion),
                        contentDescription = "Explosion",
                        modifier = Modifier
                            .size(58.dp)
                            .offset { IntOffset(xPos.roundToInt(), yPos.roundToInt()) }
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.ic_asteroid),
                        contentDescription = "Asteroid",
                        modifier = Modifier
                            .size(54.dp)
                            .offset { IntOffset(xPos.roundToInt(), yPos.roundToInt()) }
                    )
                }
            }

            // Render Player Spaceship at Row 5
            val animatedSpaceshipX by animateFloatAsState(
                targetValue = gameState.currentLane * laneWidthPx + (laneWidthPx / 2f) - (shipSizePx / 2f),
                animationSpec = tween(durationMillis = 150),
                label = "SpaceshipLaneAnimation"
            )
            val spaceshipY = 5 * rowHeightPx + (rowHeightPx / 2f) - (shipSizePx / 2f)

            Image(
                painter = painterResource(id = R.drawable.ic_spaceship),
                contentDescription = "Spaceship",
                modifier = Modifier
                    .size(60.dp)
                    .offset { IntOffset(animatedSpaceshipX.roundToInt(), spaceshipY.roundToInt()) }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 3. Arrow-Only Bottom Controls (Safely above system navigation buttons)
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
                        Asteroid(id = 2L, lane = 2, row = 3)
                    )
                ),
                onMoveLeft = {},
                onMoveRight = {}
            )
        }
    }
}
