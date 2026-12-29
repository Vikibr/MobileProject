package com.example.hw1_spaceship_game.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hw1_spaceship_game.game.ControlMode
import com.example.hw1_spaceship_game.ui.components.StarfieldBackground

@Composable
fun MainMenuScreen(
    onStartGame: (ControlMode) -> Unit,
    onOpenHighScores: () -> Unit,
    modifier: Modifier = Modifier
) {
    StarfieldBackground(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Section: Game Title
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 24.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            brush = Brush.verticalGradient(
                                listOf(
                                    Color(0xFF1E293B).copy(alpha = 0.9f),
                                    Color(0xFF0F172A).copy(alpha = 0.9f)
                                )
                            ),
                            shape = RoundedCornerShape(20.dp)
                        )
                        .border(
                            2.dp,
                            Brush.horizontalGradient(
                                listOf(Color(0xFF00E5FF), Color(0xFFFF2A6D))
                            ),
                            RoundedCornerShape(20.dp)
                        )
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "🚀 SPACESHIP",
                            color = Color(0xFF00E5FF),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 2.sp
                        )
                        Text(
                            text = "SURVIVAL",
                            color = Color(0xFFFF2A6D),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 4.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "SELECT YOUR MISSION MODE",
                    color = Color(0xFF94A3B8),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp
                )
            }

            // Middle Section: 4 Main Action Buttons
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Button 1: Button Mode - Slow
                MenuOptionButton(
                    icon = "🚀",
                    title = "Button Mode – Slow",
                    subtitle = "Standard speed with touch controls",
                    accentColor = Color(0xFF00E5FF),
                    onClick = { onStartGame(ControlMode.BUTTON_SLOW) }
                )

                // Button 2: Button Mode - Fast
                MenuOptionButton(
                    icon = "⚡",
                    title = "Button Mode – Fast",
                    subtitle = "High speed obstacle challenge",
                    accentColor = Color(0xFFFF9F1C),
                    onClick = { onStartGame(ControlMode.BUTTON_FAST) }
                )

                // Button 3: Sensor Mode
                MenuOptionButton(
                    icon = "📱",
                    title = "Sensor Mode",
                    subtitle = "Control spaceship via device tilt",
                    accentColor = Color(0xFF2EC4B6),
                    onClick = { onStartGame(ControlMode.SENSOR) }
                )

                // Button 4: High Scores
                MenuOptionButton(
                    icon = "🏆",
                    title = "High Scores",
                    subtitle = "View leaderboard & mission map",
                    accentColor = Color(0xFFFF2A6D),
                    onClick = onOpenHighScores
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun MenuOptionButton(
    icon: String,
    title: String,
    subtitle: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF1E293B).copy(alpha = 0.85f)
        ),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, accentColor)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Text(
                text = icon,
                fontSize = 26.sp,
                modifier = Modifier.padding(end = 16.dp)
            )
            Column {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp
                )
            }
        }
    }
}
