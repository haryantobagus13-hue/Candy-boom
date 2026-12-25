package com.example.ui.screens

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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.localization.AppStrings
import com.example.model.PlayerData
import com.example.model.ScreenRoute
import com.example.ui.components.AvatarMascotView
import com.example.ui.components.CandyBoomLogo
import com.example.ui.components.GlossyBadgePill
import com.example.ui.components.GlossyCandyButton
import com.example.ui.theme.BerryPrimary
import com.example.ui.theme.BerryPrimaryDark
import com.example.ui.theme.GrapeDark
import com.example.ui.theme.GrapeTertiary
import com.example.ui.theme.MintDark
import com.example.ui.theme.MintSecondary
import com.example.ui.theme.StarFilled
import com.example.ui.theme.SugarGold
import com.example.ui.theme.SugarGoldDark
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun MainMenuScreen(
    playerData: PlayerData,
    strings: AppStrings,
    showRewardBadge: Boolean,
    onPlayClicked: () -> Unit,
    onNavigate: (ScreenRoute) -> Unit,
    onOpenDailyRewards: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val bgRes = if (playerData.darkMode) R.drawable.img_menu_hero_dark_bg else R.drawable.img_menu_hero_bg
    val previewPainter = if (LocalInspectionMode.current) painterResource(bgRes) else null

    val infinite = rememberInfiniteTransition(label = "menuBokeh")
    val drift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "bokehDrift",
    )
    val bubbles = remember {
        List(14) {
            Triple(Random.nextFloat(), Random.nextFloat(), 4f + Random.nextFloat() * 10f)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-bleed 3D Candy Kingdom Hero Artwork (adapts to Light & Dark Mode)
        AsyncImage(
            model = bgRes,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // Subtle atmospheric legibility scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = if (playerData.darkMode) {
                            listOf(Color(0x5512062B), Color(0x281B0942), Color(0x8812062B))
                        } else {
                            listOf(Color(0x2A3B0069), Color(0x10FFFFFF), Color(0x663B0069))
                        }
                    )
                ),
        )

        // Floating golden sparkle bokeh
        Canvas(modifier = Modifier.fillMaxSize()) {
            bubbles.forEachIndexed { idx, (fx, fy, rad) ->
                val x = fx * size.width + sin(drift + idx) * 18f
                val y = ((fy + drift / (2f * PI.toFloat()) * 0.14f) % 1f) * size.height
                drawCircle(
                    color = if (idx % 2 == 0) Color.White.copy(alpha = 0.45f) else StarFilled.copy(alpha = 0.42f),
                    radius = rad,
                    center = Offset(x, y),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top HUD Bar: Mascot + Coins + Stars + Settings
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier
                        .shadow(6.dp, RoundedCornerShape(50))
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.90f))
                        .clickable { onNavigate(ScreenRoute.AVATAR) }
                        .padding(start = 4.dp, end = 12.dp, top = 4.dp, bottom = 4.dp)
                        .testTag("menu_avatar_pill"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AvatarMascotView(config = playerData.avatar, size = 40.dp)
                    Column {
                        Text(
                            text = playerData.avatar.displayName,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Icon(Icons.Rounded.CloudOff, contentDescription = null, modifier = Modifier.size(11.dp), tint = MintDark)
                            Text(
                                text = strings.offlineReady,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = MintDark,
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    GlossyBadgePill(
                        text = playerData.coins.toString(),
                        icon = Icons.Rounded.MonetizationOn,
                        iconTint = SugarGoldDark,
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    )
                    GlossyBadgePill(
                        text = playerData.totalStars.toString(),
                        icon = Icons.Rounded.Star,
                        iconTint = StarFilled,
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    )
                    Box {
                        IconButton(
                            onClick = onOpenDailyRewards,
                            modifier = Modifier
                                .shadow(6.dp, CircleShape)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f))
                                .testTag("menu_daily_rewards_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CardGiftcard,
                                contentDescription = strings.dailyRewardsTitle,
                                tint = BerryPrimary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        if (showRewardBadge) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 6.dp, end = 6.dp)
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFFF2E5B)),
                            )
                        }
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .shadow(6.dp, CircleShape)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f))
                            .testTag("menu_settings_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = strings.settings,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Animated 3D Glossy Candy Boom Logo & Title
            CandyBoomLogo(subtitle = strings.subtitle)

            Spacer(modifier = Modifier.height(26.dp))

            // Primary 3D Play CTA + Quick Lucky Spin Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GlossyCandyButton(
                    text = strings.play,
                    onClick = onPlayClicked,
                    topColor = Color(0xFF42E67C),
                    bottomColor = Color(0xFF0FA84A),
                    bevelColor = Color(0xFF0A662D),
                    icon = Icons.Rounded.PlayArrow,
                    height = 62.dp,
                    fontSize = 18,
                    tag = "menu_play_button",
                    modifier = Modifier.weight(1.75f),
                )
                GlossyCandyButton(
                    text = strings.luckySpin,
                    onClick = { onNavigate(ScreenRoute.LUCKY_SPIN) },
                    topColor = SugarGold,
                    bottomColor = SugarGoldDark,
                    bevelColor = Color(0xFF8C5300),
                    icon = Icons.Rounded.Casino,
                    height = 62.dp,
                    fontSize = 13,
                    tag = "menu_spin_button",
                    modifier = Modifier.weight(1f),
                )
            }

            if (playerData.winStreak > 0) {
                Spacer(modifier = Modifier.height(10.dp))
                GlossyBadgePill(
                    text = "${strings.winStreak}: ${playerData.winStreak} 🔥",
                    icon = Icons.Rounded.LocalFireDepartment,
                    iconTint = Color(0xFFFF7A21),
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    contentColor = MaterialTheme.colorScheme.onSurface,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Seasonal Monthly Event Banner Card
            Surface(
                onClick = { onNavigate(ScreenRoute.EVENT) },
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .testTag("menu_event_card"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    AsyncImage(
                        model = R.drawable.img_seasonal_banner,
                        contentDescription = strings.eventTitle,
                        placeholder = if (LocalInspectionMode.current) painterResource(R.drawable.img_seasonal_banner) else null,
                        error = if (LocalInspectionMode.current) painterResource(R.drawable.img_seasonal_banner) else null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(width = 86.dp, height = 54.dp)
                            .clip(RoundedCornerShape(14.dp)),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Rounded.Celebration, contentDescription = null, tint = BerryPrimary, modifier = Modifier.size(16.dp))
                            Text(
                                text = strings.eventTimerNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = BerryPrimary,
                            )
                        }
                        Text(
                            text = strings.eventTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = SugarGoldDark,
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .size(24.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Quick Feature Grid (Shop, Avatar, Achievements, Rankings)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MenuTileButton(
                    label = strings.shop,
                    icon = Icons.Rounded.Storefront,
                    accentStart = SugarGold,
                    accentEnd = SugarGoldDark,
                    onClick = { onNavigate(ScreenRoute.SHOP) },
                    tag = "menu_shop_button",
                    modifier = Modifier.weight(1f),
                )
                MenuTileButton(
                    label = strings.avatar,
                    icon = Icons.Rounded.Face,
                    accentStart = BerryPrimary,
                    accentEnd = BerryPrimaryDark,
                    onClick = { onNavigate(ScreenRoute.AVATAR) },
                    tag = "menu_avatar_button",
                    modifier = Modifier.weight(1f),
                )
                MenuTileButton(
                    label = strings.achievements,
                    icon = Icons.Rounded.EmojiEvents,
                    accentStart = GrapeTertiary,
                    accentEnd = GrapeDark,
                    onClick = { onNavigate(ScreenRoute.ACHIEVEMENTS) },
                    tag = "menu_achievements_button",
                    modifier = Modifier.weight(1f),
                )
                MenuTileButton(
                    label = strings.leaderboard,
                    icon = Icons.Rounded.Leaderboard,
                    accentStart = MintSecondary,
                    accentEnd = MintDark,
                    onClick = { onNavigate(ScreenRoute.LEADERBOARD) },
                    tag = "menu_leaderboard_button",
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@Composable
private fun MenuTileButton(
    label: String,
    icon: ImageVector,
    accentStart: Color,
    accentEnd: Color,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.91f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 560f),
        label = "menuTileScale",
    )

    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        shadowElevation = if (pressed) 3.dp else 7.dp,
        modifier = modifier
            .height(88.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .testTag(tag),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .shadow(4.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(accentStart, accentEnd))),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 3.dp)
                        .size(width = 24.dp, height = 10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.36f)),
                )
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}
