package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Cookie
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.BoardTheme
import com.example.model.CandyColor
import com.example.model.ObjectiveType
import com.example.ui.theme.CandyBlueCore
import com.example.ui.theme.CandyGreenCore
import com.example.ui.theme.CandyOrangeCore
import com.example.ui.theme.CandyPurpleCore
import com.example.ui.theme.CandyRedCore
import com.example.ui.theme.CandyYellowCore
import com.example.ui.theme.DangerCoral
import com.example.ui.theme.InfoCyan
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SugarGold
import com.example.ui.theme.SugarGoldDark
import com.example.ui.theme.SugarGoldLight
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun GameplayThemeBackdrop(
    theme: BoardTheme,
    darkMode: Boolean,
    modifier: Modifier = Modifier,
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_gameplay_bg) else null
    val transition = rememberInfiniteTransition(label = "themeAmbient")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(11000, easing = LinearEasing), RepeatMode.Restart),
        label = "ambientDrift",
    )
    val motes = remember {
        List(18) { idx ->
            Triple(Random.nextFloat(), Random.nextFloat(), 3f + (idx % 4) * 2.8f)
        }
    }

    val tintOverlay = if (darkMode) {
        Brush.verticalGradient(
            listOf(
                Color(theme.bgDarkA).copy(alpha = 0.72f),
                Color(theme.bgDarkB).copy(alpha = 0.56f),
                Color(theme.bgDarkC).copy(alpha = 0.80f),
            )
        )
    } else {
        when (theme) {
            BoardTheme.CLASSIC -> Brush.verticalGradient(
                listOf(Color(0x28FFD6EC), Color(0x0FFFFFFF), Color(0x36FBE4FF))
            )
            else -> Brush.verticalGradient(
                listOf(
                    Color(theme.bgLightA).copy(alpha = 0.58f),
                    Color(theme.bgLightB).copy(alpha = 0.34f),
                    Color(theme.bgLightC).copy(alpha = 0.62f),
                )
            )
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Illustrated 3D Candy Kingdom gameplay artwork
        AsyncImage(
            model = R.drawable.img_gameplay_bg,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // Theme color grading & dark-mode atmospheric veil
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(tintOverlay),
        )

        // Theme-specific floating ambient particles (leaves, sea bubbles, gold glitter, neon stars, sparkles)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cycle = drift / (2f * PI).toFloat()
            motes.forEachIndexed { idx, (fx, fy, rad) ->
                val sway = sin(drift + idx * 0.9f) * 22f
                val rise = theme == BoardTheme.TROPICAL_BEACH || theme == BoardTheme.CLASSIC
                val yFrac = if (rise) {
                    (fy - cycle * 0.28f + 1f) % 1f
                } else {
                    (fy + cycle * 0.22f) % 1f
                }
                val x = fx * size.width + sway
                val y = yFrac * size.height
                val pulseA = 0.32f + 0.24f * sin(drift * 2f + idx).toFloat()
                when (theme) {
                    BoardTheme.MATCHA_FOREST -> {
                        rotate(degrees = (drift * 25f + idx * 35f), pivot = Offset(x, y)) {
                            val leaf = Path().apply {
                                moveTo(x, y - rad * 1.9f)
                                quadraticTo(x + rad * 1.4f, y, x, y + rad * 1.9f)
                                quadraticTo(x - rad * 1.4f, y, x, y - rad * 1.9f)
                                close()
                            }
                            drawPath(leaf, color = (if (idx % 2 == 0) Color(0xFF7BFF9F) else Color(0xFFE0FFB8)).copy(alpha = pulseA))
                        }
                    }
                    BoardTheme.TROPICAL_BEACH -> {
                        drawCircle(
                            color = Color.White.copy(alpha = pulseA * 0.85f),
                            radius = rad * 1.15f,
                            center = Offset(x, y),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.2f),
                        )
                        drawCircle(
                            color = Color(0xFFA0F4FF).copy(alpha = pulseA * 0.38f),
                            radius = rad * 1.15f,
                            center = Offset(x, y),
                        )
                    }
                    BoardTheme.NEON_CASTLE -> {
                        val c = if (idx % 2 == 0) Color(0xFF00F0FF) else Color(0xFFFF4DA6)
                        val r = rad * 1.35f
                        val star = Path().apply {
                            moveTo(x, y - r)
                            quadraticTo(x, y, x + r, y)
                            quadraticTo(x, y, x, y + r)
                            quadraticTo(x, y, x - r, y)
                            quadraticTo(x, y, x, y - r)
                            close()
                        }
                        drawPath(star, color = c.copy(alpha = pulseA + 0.14f))
                    }
                    BoardTheme.ROYAL_GOLD -> {
                        rotate(degrees = drift * 40f + idx * 24f, pivot = Offset(x, y)) {
                            drawRect(
                                color = (if (idx % 2 == 0) SugarGoldLight else SugarGold).copy(alpha = pulseA + 0.1f),
                                topLeft = Offset(x - rad, y - rad * 0.55f),
                                size = Size(rad * 2f, rad * 1.1f),
                            )
                        }
                    }
                    BoardTheme.CLASSIC -> {
                        drawCircle(
                            color = (if (idx % 2 == 0) Color.White else StarGoldTint).copy(alpha = pulseA),
                            radius = rad,
                            center = Offset(x, y),
                        )
                    }
                }
            }
        }
    }
}

private val StarGoldTint = Color(0xFFFFEA8A)

@Composable
fun BossBattleBanner(
    bossLabel: String,
    bossName: String,
    hpRemaining: Int,
    maxHp: Int,
    hitFlash: Boolean,
    hitKey: Int,
    modifier: Modifier = Modifier,
) {
    val safeMax = maxHp.coerceAtLeast(1)
    val targetFrac = (hpRemaining / safeMax.toFloat()).coerceIn(0f, 1f)
    val animatedHp by animateFloatAsState(
        targetValue = targetFrac,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 240f),
        label = "bossHpSmooth",
    )
    val isEnraged = targetFrac <= 0.35f && hpRemaining > 0

    // Shake + recoil squash on every hit
    var recoil by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(hitKey) {
        if (hitKey > 0) {
            recoil = 1f
            delay(220)
            recoil = 0f
        }
    }
    val shakeOffset by animateFloatAsState(
        targetValue = if (recoil > 0f) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.25f, stiffness = 900f),
        label = "bossRecoil",
    )
    val idleTransition = rememberInfiniteTransition(label = "bossIdle")
    val bob by idleTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(if (isEnraged) 500 else 1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bossBob",
    )
    val cardColor by animateColorAsState(
        targetValue = when {
            hitFlash || recoil > 0f -> Color(0xFFD91E4B).copy(alpha = 0.95f)
            isEnraged -> Color(0xFF5A0D32).copy(alpha = 0.95f)
            else -> Color(0xFF3A0F42).copy(alpha = 0.94f)
        },
        animationSpec = tween(140),
        label = "bossCardColor",
    )
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_boss_portrait) else null

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = cardColor,
        shadowElevation = if (isEnraged) 12.dp else 7.dp,
        modifier = modifier
            .fillMaxWidth()
            .offset { IntOffset((shakeOffset * 10f).roundToInt(), 0) }
            .border(
                width = 2.dp,
                brush = Brush.linearGradient(
                    if (isEnraged) listOf(Color(0xFFFF5252), SugarGoldLight)
                    else listOf(SugarGold, Color(0xFFB64BFF))
                ),
                shape = RoundedCornerShape(20.dp),
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Animated 3D Boss Portrait Bust
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .graphicsLayer {
                        translationY = bob
                        val s = if (recoil > 0f) 0.90f else if (isEnraged) 1.05f else 1f
                        scaleX = s
                        scaleY = s
                        rotationZ = shakeOffset * -8f
                    }
                    .shadow(6.dp, CircleShape)
                    .clip(CircleShape)
                    .border(2.5.dp, if (isEnraged) DangerCoral else SugarGoldLight, CircleShape),
            ) {
                AsyncImage(
                    model = R.drawable.img_boss_portrait,
                    contentDescription = bossName,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                if (hitFlash || recoil > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.White.copy(alpha = 0.35f)),
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            Icons.Rounded.Whatshot,
                            contentDescription = bossLabel,
                            tint = if (isEnraged) Color(0xFFFF8A80) else SugarGoldLight,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = bossName,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                            maxLines = 1,
                        )
                    }
                    Text(
                        text = "$hpRemaining/$maxHp HP",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = SugarGoldLight,
                    )
                }
                // Glossy Animated HP Gauge
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.Black.copy(alpha = 0.35f))
                        .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(50)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(animatedHp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    if (isEnraged) listOf(Color(0xFFFF1744), Color(0xFFFF9100))
                                    else listOf(Color(0xFFFF2E93), Color(0xFFFF6D00), SugarGold)
                                )
                            ),
                    )
                    // Specular gloss strip
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedHp)
                            .height(4.dp)
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.38f)),
                    )
                }
            }
        }
    }
}

@Composable
fun ObjectiveBadgeChip(
    type: ObjectiveType,
    color: CandyColor?,
    remaining: Int,
    done: Boolean,
    fallbackLabel: String,
) {
    val bgTint = when (type) {
        ObjectiveType.SCORE -> SugarGoldDark
        ObjectiveType.JELLY -> InfoCyan
        ObjectiveType.CHOCOLATE -> Color(0xFF8D4D2E)
        ObjectiveType.ICE -> Color(0xFF4FC3F7)
        ObjectiveType.LOCK -> SugarGoldDark
        ObjectiveType.BOSS -> DangerCoral
        ObjectiveType.COLLECT_COLOR -> candyChipColor(color ?: CandyColor.RED)
    }

    val scale by animateFloatAsState(
        targetValue = if (done) 1.06f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 420f),
        label = "objChipPop",
    )

    Row(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(50))
            .background(if (done) SuccessGreen.copy(alpha = 0.20f) else bgTint.copy(alpha = 0.16f))
            .border(
                width = 1.2.dp,
                color = if (done) SuccessGreen.copy(alpha = 0.7f) else bgTint.copy(alpha = 0.45f),
                shape = RoundedCornerShape(50),
            )
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (done) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = fallbackLabel, tint = SuccessGreen, modifier = Modifier.size(16.dp))
        } else {
            when (type) {
                ObjectiveType.COLLECT_COLOR -> {
                    val c = color ?: CandyColor.RED
                    MiniCandyIcon(color = c, modifier = Modifier.size(16.dp))
                }
                ObjectiveType.SCORE -> Icon(Icons.Rounded.Star, contentDescription = fallbackLabel, tint = SugarGoldDark, modifier = Modifier.size(16.dp))
                ObjectiveType.JELLY -> Icon(Icons.Rounded.GridView, contentDescription = fallbackLabel, tint = InfoCyan, modifier = Modifier.size(16.dp))
                ObjectiveType.CHOCOLATE -> Icon(Icons.Rounded.Cookie, contentDescription = fallbackLabel, tint = Color(0xFF8D4D2E), modifier = Modifier.size(16.dp))
                ObjectiveType.ICE -> Icon(Icons.Rounded.AcUnit, contentDescription = fallbackLabel, tint = Color(0xFF29B6F6), modifier = Modifier.size(16.dp))
                ObjectiveType.LOCK -> Icon(Icons.Rounded.Lock, contentDescription = fallbackLabel, tint = SugarGoldDark, modifier = Modifier.size(16.dp))
                ObjectiveType.BOSS -> Icon(Icons.Rounded.Whatshot, contentDescription = fallbackLabel, tint = DangerCoral, modifier = Modifier.size(16.dp))
            }
        }
        Text(
            text = if (done) "✓" else "$remaining",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold, fontSize = 12.sp),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun MiniCandyIcon(color: CandyColor, modifier: Modifier = Modifier) {
    val fill = candyChipColor(color)
    Canvas(modifier = modifier) {
        val r = size.minDimension / 2f
        val c = Offset(size.width / 2f, size.height / 2f)
        drawCircle(color = fill, radius = r * 0.92f, center = c)
        drawCircle(
            color = Color.White.copy(alpha = 0.72f),
            radius = r * 0.30f,
            center = Offset(c.x - r * 0.28f, c.y - r * 0.30f),
        )
    }
}

private fun candyChipColor(c: CandyColor): Color = when (c) {
    CandyColor.RED -> CandyRedCore
    CandyColor.BLUE -> CandyBlueCore
    CandyColor.GREEN -> CandyGreenCore
    CandyColor.YELLOW -> CandyYellowCore
    CandyColor.PURPLE -> CandyPurpleCore
    CandyColor.ORANGE -> CandyOrangeCore
}
