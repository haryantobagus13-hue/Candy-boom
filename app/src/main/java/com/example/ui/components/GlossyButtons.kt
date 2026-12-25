package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BerryPrimary
import com.example.ui.theme.BerryPrimaryDark
import com.example.ui.theme.StarEmpty
import com.example.ui.theme.StarFilled

@Composable
fun GlossyCandyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    topColor: Color = BerryPrimary,
    bottomColor: Color = BerryPrimaryDark,
    bevelColor: Color = Color(0xFF7B003F),
    textColor: Color = Color.White,
    icon: ImageVector? = null,
    height: Dp = 58.dp,
    fontSize: Int = 18,
    enabled: Boolean = true,
    tag: String = "candy_button",
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (pressed) 4.dp else 0.dp,
        animationSpec = spring(stiffness = 700f, dampingRatio = 0.55f),
        label = "candyBtnPress",
    )
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(stiffness = 650f, dampingRatio = 0.5f),
        label = "candyBtnScale",
    )
    val shineTransition = rememberInfiniteTransition(label = "btnShine")
    val shineX by shineTransition.animateFloat(
        initialValue = -1.2f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shineSweep",
    )
    val effectiveTop = if (enabled) topColor else Color(0xFF9F96AD)
    val effectiveBottom = if (enabled) bottomColor else Color(0xFF7B7387)
    val effectiveBevel = if (enabled) bevelColor else Color(0xFF565061)
    val shape = RoundedCornerShape(30.dp)

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .defaultMinSize(minHeight = height + 6.dp)
            .testTag(tag),
        contentAlignment = Alignment.TopCenter,
    ) {
        // 3D bottom extrusion bevel
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .offset(y = 6.dp)
                .shadow(8.dp, shape, ambientColor = effectiveBevel, spotColor = effectiveBevel)
                .clip(shape)
                .background(effectiveBevel),
        )
        // Main glossy face
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .offset(y = pressOffset)
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(effectiveTop, effectiveBottom),
                    )
                )
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = ripple(color = Color.White.copy(alpha = 0.35f)),
                    onClick = onClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            // Subtle moving specular shine sweep
            if (enabled) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .graphicsLayer {
                            translationX = shineX * 260f
                            rotationZ = 22f
                        }
                        .width(34.dp)
                        .fillMaxHeight(1.6f)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.Transparent, Color.White.copy(alpha = 0.24f), Color.Transparent)
                            )
                        ),
                )
            }
            // Top glossy specular highlight arc
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth(0.88f)
                    .height(height * 0.40f)
                    .padding(top = 4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.42f),
                                Color.White.copy(alpha = 0.06f),
                            )
                        )
                    ),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = 20.dp),
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = textColor,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Text(
                    text = text,
                    color = textColor,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = fontSize.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                    ),
                )
            }
        }
    }
}

@Composable
fun GlossyBadgePill(
    text: String,
    icon: ImageVector,
    iconTint: Color,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
) {
    Row(
        modifier = modifier
            .shadow(4.dp, RoundedCornerShape(50))
            .clip(RoundedCornerShape(50))
            .background(containerColor)
            .padding(padding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = text,
            color = contentColor,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
        )
    }
}

@Composable
fun StarRow(
    stars: Int,
    maxStars: Int = 3,
    starSize: Dp = 20.dp,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(maxStars) { index ->
            val filled = index < stars
            val starScale by animateFloatAsState(
                targetValue = if (filled) 1.08f else 0.92f,
                animationSpec = spring(dampingRatio = 0.42f, stiffness = 420f),
                label = "starPop_$index",
            )
            Icon(
                imageVector = if (filled) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                contentDescription = if (filled) "Star" else "Empty Star",
                tint = if (filled) StarFilled else StarEmpty.copy(alpha = 0.7f),
                modifier = Modifier
                    .size(starSize)
                    .graphicsLayer {
                        scaleX = starScale
                        scaleY = starScale
                    },
            )
        }
    }
}
