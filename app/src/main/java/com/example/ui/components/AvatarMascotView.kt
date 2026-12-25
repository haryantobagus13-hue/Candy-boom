package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AvatarAccessory
import com.example.model.AvatarAura
import com.example.model.AvatarConfig
import com.example.model.AvatarFrame
import com.example.model.AvatarHat
import com.example.ui.theme.BerryPrimary
import com.example.ui.theme.GrapeTertiary
import com.example.ui.theme.InfoCyan
import com.example.ui.theme.MintSecondary
import com.example.ui.theme.SugarGold
import com.example.ui.theme.SugarGoldLight

@Composable
fun AvatarMascotView(
    config: AvatarConfig,
    size: Dp = 84.dp,
    modifier: Modifier = Modifier,
) {
    val auraColor = when (config.aura) {
        AvatarAura.PINK -> BerryPrimary
        AvatarAura.MINT -> MintSecondary
        AvatarAura.GOLD -> SugarGold
        AvatarAura.COSMIC -> GrapeTertiary
    }

    val frameBrush = when (config.frame) {
        AvatarFrame.CLASSIC -> Brush.linearGradient(listOf(BerryPrimary, Color(0xFFFF8BC3), BerryPrimary))
        AvatarFrame.GOLD -> Brush.linearGradient(listOf(SugarGoldLight, SugarGold, Color(0xFFD98200)))
        AvatarFrame.RAINBOW -> Brush.sweepGradient(
            listOf(BerryPrimary, SugarGold, MintSecondary, InfoCyan, GrapeTertiary, BerryPrimary)
        )
        AvatarFrame.FROST -> Brush.linearGradient(listOf(Color.White, InfoCyan, Color(0xFFB3E8FF)))
    }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_avatar_mascot)
    } else null

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        // Outer aura halo
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(auraColor.copy(alpha = 0.52f), Color.Transparent),
                    )
                ),
        )
        // Mascot portrait inside glossy custom frame
        Box(
            modifier = Modifier
                .size(size * 0.84f)
                .shadow(6.dp, CircleShape, ambientColor = auraColor, spotColor = auraColor)
                .clip(CircleShape)
                .border(width = (size * 0.055f).coerceAtLeast(2.5.dp), brush = frameBrush, shape = CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(
                model = R.drawable.img_avatar_mascot,
                contentDescription = config.displayName,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }

        // Custom rendered Hat & Accessory overlays
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height

            // Hats drawn above ears
            when (config.hat) {
                AvatarHat.NONE -> Unit
                AvatarHat.CROWN -> {
                    val path = Path().apply {
                        moveTo(w * 0.30f, h * 0.25f)
                        lineTo(w * 0.26f, h * 0.07f)
                        lineTo(w * 0.40f, h * 0.17f)
                        lineTo(w * 0.50f, h * 0.04f)
                        lineTo(w * 0.60f, h * 0.17f)
                        lineTo(w * 0.74f, h * 0.07f)
                        lineTo(w * 0.70f, h * 0.25f)
                        close()
                    }
                    drawPath(path, brush = Brush.verticalGradient(listOf(SugarGoldLight, SugarGold, Color(0xFFD67E00))))
                    drawPath(path, color = Color(0xFF7D4900), style = Stroke(width = w * 0.018f))
                    drawCircle(BerryPrimary, radius = w * 0.025f, center = Offset(w * 0.50f, h * 0.20f))
                    drawCircle(InfoCyan, radius = w * 0.018f, center = Offset(w * 0.38f, h * 0.21f))
                    drawCircle(MintSecondary, radius = w * 0.018f, center = Offset(w * 0.62f, h * 0.21f))
                }
                AvatarHat.CHEF -> {
                    drawCircle(Color.White, radius = w * 0.10f, center = Offset(w * 0.39f, h * 0.13f))
                    drawCircle(Color.White, radius = w * 0.115f, center = Offset(w * 0.50f, h * 0.10f))
                    drawCircle(Color.White, radius = w * 0.10f, center = Offset(w * 0.61f, h * 0.13f))
                    drawRoundRect(
                        color = Color(0xFFF3E8FF),
                        topLeft = Offset(w * 0.34f, h * 0.17f),
                        size = Size(w * 0.32f, h * 0.09f),
                        cornerRadius = CornerRadius(w * 0.03f),
                    )
                }
                AvatarHat.WIZARD -> {
                    val brim = Path().apply {
                        moveTo(w * 0.22f, h * 0.24f)
                        quadraticTo(w * 0.50f, h * 0.19f, w * 0.78f, h * 0.24f)
                        quadraticTo(w * 0.50f, h * 0.30f, w * 0.22f, h * 0.24f)
                        close()
                    }
                    val cone = Path().apply {
                        moveTo(w * 0.34f, h * 0.23f)
                        lineTo(w * 0.54f, h * 0.02f)
                        lineTo(w * 0.66f, h * 0.23f)
                        close()
                    }
                    drawPath(cone, brush = Brush.verticalGradient(listOf(Color(0xFF9C6BFF), Color(0xFF421299))))
                    drawPath(brim, color = Color(0xFF561CC7))
                    drawCircle(SugarGoldLight, radius = w * 0.028f, center = Offset(w * 0.50f, h * 0.16f))
                }
                AvatarHat.PARTY -> {
                    val cone = Path().apply {
                        moveTo(w * 0.38f, h * 0.24f)
                        lineTo(w * 0.50f, h * 0.03f)
                        lineTo(w * 0.62f, h * 0.24f)
                        close()
                    }
                    drawPath(cone, brush = Brush.verticalGradient(listOf(BerryPrimary, SugarGold)))
                    drawCircle(Color.White, radius = w * 0.038f, center = Offset(w * 0.50f, h * 0.03f))
                }
            }

            // Accessories
            when (config.accessory) {
                AvatarAccessory.NONE -> Unit
                AvatarAccessory.STAR_SHADES -> {
                    drawRoundRect(
                        color = Color(0xFF1F1238),
                        topLeft = Offset(w * 0.29f, h * 0.43f),
                        size = Size(w * 0.18f, h * 0.11f),
                        cornerRadius = CornerRadius(w * 0.04f),
                    )
                    drawRoundRect(
                        color = Color(0xFF1F1238),
                        topLeft = Offset(w * 0.53f, h * 0.43f),
                        size = Size(w * 0.18f, h * 0.11f),
                        cornerRadius = CornerRadius(w * 0.04f),
                    )
                    drawLine(SugarGold, Offset(w * 0.47f, h * 0.47f), Offset(w * 0.53f, h * 0.47f), strokeWidth = w * 0.022f)
                    drawCircle(SugarGoldLight, radius = w * 0.022f, center = Offset(w * 0.34f, h * 0.46f))
                    drawCircle(SugarGoldLight, radius = w * 0.022f, center = Offset(w * 0.58f, h * 0.46f))
                }
                AvatarAccessory.HEART_GLASSES -> {
                    drawCircle(BerryPrimary.copy(alpha = 0.88f), radius = w * 0.078f, center = Offset(w * 0.38f, h * 0.48f))
                    drawCircle(BerryPrimary.copy(alpha = 0.88f), radius = w * 0.078f, center = Offset(w * 0.62f, h * 0.48f))
                    drawLine(Color.White, Offset(w * 0.45f, h * 0.48f), Offset(w * 0.55f, h * 0.48f), strokeWidth = w * 0.020f)
                }
                AvatarAccessory.BOWTIE -> {
                    val left = Path().apply {
                        moveTo(w * 0.50f, h * 0.72f)
                        lineTo(w * 0.34f, h * 0.65f)
                        lineTo(w * 0.34f, h * 0.79f)
                        close()
                    }
                    val right = Path().apply {
                        moveTo(w * 0.50f, h * 0.72f)
                        lineTo(w * 0.66f, h * 0.65f)
                        lineTo(w * 0.66f, h * 0.79f)
                        close()
                    }
                    drawPath(left, color = MintSecondary)
                    drawPath(right, color = MintSecondary)
                    drawCircle(SugarGold, radius = w * 0.042f, center = Offset(w * 0.50f, h * 0.72f))
                }
            }
        }
    }
}
