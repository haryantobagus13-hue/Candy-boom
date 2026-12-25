package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localization.AppStrings
import com.example.model.AppLanguage
import com.example.model.GameContent
import com.example.model.PlayerData
import com.example.model.SpinReward
import com.example.ui.components.GlossyBadgePill
import com.example.ui.components.GlossyCandyButton
import com.example.ui.components.VictoryConfettiOverlay
import com.example.ui.theme.BerryPrimary
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.SugarGold
import com.example.ui.theme.SugarGoldDark
import com.example.ui.theme.SugarGoldLight
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun LuckySpinScreen(
    playerData: PlayerData,
    strings: AppStrings,
    isFreeAvailable: Boolean,
    onBack: () -> Unit,
    onCanStartPaidSpin: () -> Boolean,
    onSpinComplete: (SpinReward, Boolean) -> Unit,
) {
    val isId = playerData.language == AppLanguage.INDONESIAN
    val rewards = GameContent.spinRewards
    val sliceAngle = 360f / rewards.size
    val rotation = remember { Animatable(0f) }
    var isSpinning by remember { mutableStateOf(false) }
    var lastWon by remember { mutableStateOf<SpinReward?>(null) }
    val scope = rememberCoroutineScope()
    val textMeasurer = rememberTextMeasurer()

    val bgBrush = if (playerData.darkMode) {
        Brush.verticalGradient(listOf(Color(0xFF1D093A), Color(0xFF3E125E), Color(0xFF160B2E)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFFFDEF1), Color(0xFFFFF4D1), Color(0xFFE7DAFF)))
    }

    Box(modifier = Modifier.fillMaxSize().background(bgBrush)) {
        if (lastWon != null && !isSpinning) {
            VictoryConfettiOverlay()
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("spin_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.back, tint = MaterialTheme.colorScheme.onBackground)
                    }
                    Text(strings.luckySpin, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
                }
                GlossyBadgePill(
                    text = "${playerData.coins}",
                    icon = Icons.Rounded.MonetizationOn,
                    iconTint = SugarGoldDark,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = strings.luckySpinSub,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(18.dp))

            // 3D Glossy Spinning Prize Wheel + Top Pointer
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.90f)
                    .widthIn(max = 360.dp)
                    .aspectRatio(1f),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp)
                        .shadow(18.dp, CircleShape, ambientColor = BerryPrimary, spotColor = BerryPrimary),
                ) {
                    val diameter = size.minDimension
                    val radius = diameter / 2f
                    val center = Offset(size.width / 2f, size.height / 2f)

                    // Rotating slices
                    rotate(degrees = rotation.value, pivot = center) {
                        rewards.forEachIndexed { idx, reward ->
                            val startDeg = idx * sliceAngle - 90f
                            drawArc(
                                color = Color(reward.colorArgb),
                                startAngle = startDeg,
                                sweepAngle = sliceAngle,
                                useCenter = true,
                                topLeft = Offset(center.x - radius, center.y - radius),
                                size = Size(diameter, diameter),
                            )
                            drawArc(
                                color = Color.White.copy(alpha = 0.7f),
                                startAngle = startDeg,
                                sweepAngle = sliceAngle,
                                useCenter = true,
                                topLeft = Offset(center.x - radius, center.y - radius),
                                size = Size(diameter, diameter),
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f),
                            )

                            // Reward label placed along slice midpoint
                            val midAngle = (startDeg + sliceAngle / 2f)
                            val rad = midAngle * PI / 180.0
                            val tx = center.x + (cos(rad) * radius * 0.62f).toFloat()
                            val ty = center.y + (sin(rad) * radius * 0.62f).toFloat()
                            val label = if (isId) reward.labelId else reward.labelEn
                            val measured = textMeasurer.measure(
                                text = label,
                                style = TextStyle(
                                    fontFamily = FredokaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color.White,
                                ),
                            )
                            rotate(degrees = midAngle, pivot = Offset(tx, ty)) {
                                drawText(
                                    measured,
                                    topLeft = Offset(tx - measured.size.width / 2f, ty - measured.size.height / 2f),
                                )
                            }
                        }
                    }

                    // Thick golden outer rim with bulb dots
                    drawCircle(
                        brush = Brush.linearGradient(listOf(SugarGoldLight, SugarGold, SugarGoldDark)),
                        radius = radius,
                        center = center,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 16f),
                    )
                    for (i in 0 until 16) {
                        val a = i * (2 * PI / 16)
                        val bx = center.x + (cos(a) * radius).toFloat()
                        val by = center.y + (sin(a) * radius).toFloat()
                        drawCircle(if (i % 2 == 0) Color.White else SugarGoldLight, radius = 5f, center = Offset(bx, by))
                    }

                    // Glossy center hub
                    drawCircle(
                        brush = Brush.radialGradient(listOf(SugarGoldLight, BerryPrimary)),
                        radius = radius * 0.16f,
                        center = center,
                    )
                    drawCircle(Color.White, radius = radius * 0.16f, center = center, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 5f))
                }

                // Top stationary golden pointer arrow
                Canvas(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .size(44.dp),
                ) {
                    val p = Path().apply {
                        moveTo(size.width * 0.5f, size.height * 0.92f)
                        lineTo(size.width * 0.14f, size.height * 0.12f)
                        lineTo(size.width * 0.86f, size.height * 0.12f)
                        close()
                    }
                    drawPath(p, brush = Brush.verticalGradient(listOf(SugarGoldLight, SugarGoldDark)))
                    drawPath(p, color = Color.White, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f))
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Prize result banner
            lastWon?.let { won ->
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 6.dp,
                    modifier = Modifier.padding(bottom = 14.dp),
                ) {
                    Text(
                        text = "${strings.wonReward} ${if (isId) won.labelId else won.labelEn}!",
                        style = MaterialTheme.typography.titleLarge,
                        color = BerryPrimary,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                    )
                }
            }

            // Spin button
            GlossyCandyButton(
                text = when {
                    isSpinning -> strings.spinning
                    isFreeAvailable -> strings.spinFree
                    else -> strings.spinCoins
                },
                icon = Icons.Rounded.Casino,
                enabled = !isSpinning,
                topColor = if (isFreeAvailable) Color(0xFF42E67C) else SugarGold,
                bottomColor = if (isFreeAvailable) Color(0xFF0FA84A) else SugarGoldDark,
                bevelColor = if (isFreeAvailable) Color(0xFF0A662D) else Color(0xFF8C5300),
                tag = "spin_wheel_button",
                onClick = {
                    val wasFree = isFreeAvailable
                    if (!wasFree && !onCanStartPaidSpin()) return@GlossyCandyButton
                    isSpinning = true
                    lastWon = null
                    val winnerIndex = Random.nextInt(rewards.size)
                    val targetOffset = 360f - (winnerIndex * sliceAngle + sliceAngle / 2f)
                    val currentMod = rotation.value % 360f
                    val delta = (360f * 5f) + ((targetOffset - currentMod + 360f) % 360f)
                    scope.launch {
                        rotation.animateTo(
                            targetValue = rotation.value + delta,
                            animationSpec = tween(
                                durationMillis = 3600,
                                easing = CubicBezierEasing(0.14f, 0.85f, 0.25f, 1.0f),
                            ),
                        )
                        val prize = rewards[winnerIndex]
                        lastWon = prize
                        isSpinning = false
                        onSpinComplete(prize, wasFree)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .widthIn(max = 360.dp),
            )
        }
    }
}
