package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.BerryPrimary
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.SugarGold
import com.example.ui.theme.SugarGoldDark
import com.example.ui.theme.SugarGoldLight
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Animated 3D glossy Candy Boom logo lockup with floating candy crest emblem,
 * extruded typography, outer stroke, and orbiting golden stars.
 */
@Composable
fun CandyBoomLogo(
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "logoAnim")
    val floatY by transition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "logoFloat",
    )
    val pulse by transition.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "logoPulse",
    )
    val sparklePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "logoSparkle",
    )

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.ic_candy_boom_fg)
    } else null

    Column(
        modifier = modifier.offset(y = floatY.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        // Floating glossy Candy Boom crest emblem
        Box(
            modifier = Modifier
                .size(102.dp)
                .scale(pulse),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val r = size.minDimension * 0.48f
                val cx = size.width / 2f
                val cy = size.height / 2f
                // Soft golden outer halo
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(SugarGoldLight.copy(alpha = 0.72f), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = r * 1.15f,
                    ),
                    radius = r * 1.15f,
                )
                // Orbiting 4-point sparkles
                for (i in 0 until 5) {
                    val angle = sparklePhase + i * (2f * PI.toFloat() / 5f)
                    val sx = cx + cos(angle) * (r * 0.98f)
                    val sy = cy + sin(angle) * (r * 0.94f)
                    val sr = if (i % 2 == 0) 9f else 6f
                    val starPath = Path().apply {
                        moveTo(sx, sy - sr)
                        quadraticTo(sx, sy, sx + sr, sy)
                        quadraticTo(sx, sy, sx, sy + sr)
                        quadraticTo(sx, sy, sx - sr, sy)
                        quadraticTo(sx, sy, sx, sy - sr)
                        close()
                    }
                    drawPath(starPath, color = if (i % 2 == 0) SugarGoldLight else Color.White)
                }
            }
            AsyncImage(
                model = R.drawable.ic_candy_boom_fg,
                contentDescription = "Candy Boom Logo",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(78.dp)
                    .shadow(12.dp, CircleShape, ambientColor = BerryPrimary, spotColor = BerryPrimary)
                    .clip(CircleShape),
            )
        }

        // Layered 3D Extruded "CANDY"
        Box(contentAlignment = Alignment.Center) {
            val baseStyle = TextStyle(
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 54.sp,
                letterSpacing = 1.5.sp,
            )
            // Deep bevel outline
            Text(
                text = "Candy",
                style = baseStyle.copy(
                    color = Color(0xFF5A006F),
                    drawStyle = Stroke(width = 16f, join = StrokeJoin.Round),
                    shadow = Shadow(color = Color(0x66000000), offset = Offset(0f, 10f), blurRadius = 16f),
                ),
                modifier = Modifier.offset(y = 3.dp),
            )
            // White rim highlight
            Text(
                text = "Candy",
                style = baseStyle.copy(
                    color = Color.White,
                    drawStyle = Stroke(width = 7f, join = StrokeJoin.Round),
                ),
            )
            // Glossy berry gradient fill
            Text(
                text = "Candy",
                style = baseStyle.copy(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFFFD8EC), BerryPrimary, Color(0xFFC90066)),
                    )
                ),
            )
        }

        // Layered 3D Extruded "BOOM!"
        Box(
            modifier = Modifier
                .offset(y = (-12).dp)
                .scale(pulse),
            contentAlignment = Alignment.Center,
        ) {
            val boomStyle = TextStyle(
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 58.sp,
                letterSpacing = 2.sp,
            )
            Text(
                text = "BOOM!",
                style = boomStyle.copy(
                    color = Color(0xFF6B2800),
                    drawStyle = Stroke(width = 18f, join = StrokeJoin.Round),
                    shadow = Shadow(color = Color(0x70000000), offset = Offset(0f, 11f), blurRadius = 18f),
                ),
                modifier = Modifier.offset(y = 4.dp),
            )
            Text(
                text = "BOOM!",
                style = boomStyle.copy(
                    color = Color.White,
                    drawStyle = Stroke(width = 8f, join = StrokeJoin.Round),
                ),
            )
            Text(
                text = "BOOM!",
                style = boomStyle.copy(
                    brush = Brush.verticalGradient(
                        colors = listOf(SugarGoldLight, SugarGold, SugarGoldDark),
                    )
                ),
            )
        }

        // Playful subtitle chip
        Box(
            modifier = Modifier
                .offset(y = (-10).dp)
                .height(30.dp)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = subtitle,
                color = Color.White,
                style = TextStyle(
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    letterSpacing = 0.5.sp,
                    shadow = Shadow(
                        color = Color(0xAA2D004D),
                        offset = Offset(0f, 2f),
                        blurRadius = 6f,
                    ),
                ),
            )
        }
    }
}
