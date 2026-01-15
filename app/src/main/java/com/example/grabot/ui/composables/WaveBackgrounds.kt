package com.example.grabot.ui.composables

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlin.math.sin

@Composable
fun WaveBackground(isDarkMode: Boolean = false) {
    val infiniteTransition = rememberInfiniteTransition(label = "wave")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing)
        ),
        label = "phase"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        for (x in 0..width.toInt() step 20) {
            val y =
                (height * 0.75f) +
                        sin((x / width * 2f * Math.PI + phase)).toFloat() * 80

            drawCircle(
                color = if (isDarkMode)
                    Color.White.copy(alpha = 0.08f) // 🌙 lembut & nampak
                else
                    Color(0xFFEEEEEE),
                radius = 80f,
                center = Offset(x.toFloat(), y)
            )
        }
    }
}