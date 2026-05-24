package com.example.aubeventapp.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlin.random.Random

@Composable
fun StarfieldBackground() {
    val stars = remember {
        List(60) {
            Triple(
                Random.nextFloat(),
                Random.nextFloat(),
                Random.nextFloat()
            )
        }
    }
    Canvas(Modifier.fillMaxSize()) {
        stars.forEach { (xFrac, yFrac, alpha) ->
            // Pink sparkles instead of white stars
            drawCircle(
                color  = Color(0xFFE91E8C).copy(alpha = alpha * 0.3f + 0.05f),
                radius = if (alpha > 0.7f) 2f else 1.2f,
                center = Offset(xFrac * size.width, yFrac * size.height)
            )
        }
    }
}