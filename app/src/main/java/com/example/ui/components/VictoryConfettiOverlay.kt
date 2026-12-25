package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.ui.theme.BerryPrimary
import com.example.ui.theme.GrapeTertiary
import com.example.ui.theme.InfoCyan
import com.example.ui.theme.MintSecondary
import com.example.ui.theme.SugarGold
import com.example.ui.theme.SugarGoldLight
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiPiece(
    val xFraction: Float,
    val yOffset: Float,
    val speed: Float,
    val size: Float,
    val color: Color,
    val isStar: Boolean,
    val spinSpeed: Float,
)

/**
 * Full-screen celebratory raining 3D star & ribbon confetti overlay for Victory moments.
 */
@Composable
fun VictoryConfettiOverlay(modifier: Modifier = Modifier) {
    val palette = remember {
        listOf(BerryPrimary, SugarGold, SugarGoldLight, MintSecondary, InfoCyan, GrapeTertiary, Color.White)
    }
    val pieces = remember {
        List(42) { i ->
            ConfettiPiece(
                xFraction = Random.nextFloat(),
                yOffset = Random.nextFloat(),
                speed = 0.45f + Random.nextFloat() * 0.55f,
                size = 8f + Random.nextFloat() * 12f,
                color = palette[i % palette.size],
                isStar = i % 3 == 0,
                spinSpeed = (if (i % 2 == 0) 1f else -1f) * (120f + Random.nextFloat() * 200f),
            )
        }
    }
    val transition = rememberInfiniteTransition(label = "victoryConfetti")
    val t by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "confettiFall",
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        pieces.forEachIndexed { idx, p ->
            val progress = (p.yOffset + t * p.speed) % 1f
            val x = p.xFraction * size.width + sin((progress * 6.28f) + idx) * 24f
            val y = progress * (size.height + 60f) - 30f
            rotate(degrees = t * p.spinSpeed, pivot = Offset(x, y)) {
                if (p.isStar) {
                    val r = p.size
                    val star = Path().apply {
                        moveTo(x, y - r)
                        quadraticTo(x, y, x + r, y)
                        quadraticTo(x, y, x, y + r)
                        quadraticTo(x, y, x - r, y)
                        quadraticTo(x, y, x, y - r)
                        close()
                    }
                    drawPath(star, color = p.color)
                } else {
                    drawRect(
                        color = p.color,
                        topLeft = Offset(x - p.size * 0.6f, y - p.size * 0.35f),
                        size = Size(p.size * 1.2f, p.size * 0.7f),
                    )
                }
            }
        }
    }
}
