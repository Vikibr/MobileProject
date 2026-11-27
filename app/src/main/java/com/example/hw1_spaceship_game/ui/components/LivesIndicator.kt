package com.example.hw1_spaceship_game.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.hw1_spaceship_game.R

@Composable
fun LivesIndicator(
    currentLives: Int,
    maxLives: Int = 3,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier) {
        for (i in 1..maxLives) {
            val painter = if (i <= currentLives) {
                painterResource(id = R.drawable.ic_heart)
            } else {
                painterResource(id = R.drawable.ic_heart_empty)
            }
            Image(
                painter = painter,
                contentDescription = "Life $i",
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .size(36.dp)
            )
        }
    }
}
