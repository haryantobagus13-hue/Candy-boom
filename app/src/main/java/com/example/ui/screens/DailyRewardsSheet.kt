package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Hardware
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localization.AppStrings
import com.example.model.GameContent
import com.example.model.LoginRewardDef
import com.example.model.PlayerData
import com.example.ui.components.GlossyCandyButton
import com.example.ui.theme.BerryPrimary
import com.example.ui.theme.GrapeTertiary
import com.example.ui.theme.MintDark
import com.example.ui.theme.StarFilled
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SugarGold
import com.example.ui.theme.SugarGoldDark

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyRewardsBottomSheet(
    playerData: PlayerData,
    strings: AppStrings,
    loginClaimAvailable: Boolean,
    nextLoginDay: Int,
    onClaimLoginDay: () -> Unit,
    onClaimStarChest: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = strings.dailyRewardsTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            // Star Chest Card (unlocks every 20 stars)
            val chestProgress = (playerData.starsInCurrentChest / GameContent.STARS_PER_CHEST.toFloat()).coerceIn(0f, 1f)
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = if (playerData.isStarChestReady) 2.5.dp else 1.dp,
                        color = if (playerData.isStarChestReady) SugarGold else Color.Transparent,
                        shape = RoundedCornerShape(22.dp),
                    ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(SugarGold.copy(alpha = 0.16f), BerryPrimary.copy(alpha = 0.10f))
                            )
                        )
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Brush.verticalGradient(listOf(SugarGold, SugarGoldDark))),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.starChestTitle,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "${playerData.totalStars}/${playerData.nextStarChestTarget} ★  •  200 ${strings.coins} + 1 ${strings.hammerName} + 1 ${strings.bombName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    LinearProgressIndicator(
                        progress = { if (playerData.isStarChestReady) 1f else chestProgress },
                        color = SugarGoldDark,
                        trackColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50)),
                    )
                    if (playerData.isStarChestReady) {
                        GlossyCandyButton(
                            text = strings.openChest,
                            icon = Icons.Rounded.CardGiftcard,
                            topColor = SugarGold,
                            bottomColor = SugarGoldDark,
                            bevelColor = Color(0xFF8C5300),
                            height = 48.dp,
                            tag = "claim_star_chest_button",
                            onClick = onClaimStarChest,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            // 7-Day Login Calendar
            Text(
                text = strings.loginCalendarTitle,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )

            val days = GameContent.loginCalendar
            // Row 1: Days 1..4
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                days.take(4).forEach { reward ->
                    LoginDayCard(
                        reward = reward,
                        strings = strings,
                        isClaimed = reward.day < nextLoginDay || (reward.day == nextLoginDay && !loginClaimAvailable && playerData.loginStreakDay >= reward.day),
                        isCurrent = reward.day == nextLoginDay && loginClaimAvailable,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            // Row 2: Days 5..7 (Day 7 wider jackpot)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                days.drop(4).take(2).forEach { reward ->
                    LoginDayCard(
                        reward = reward,
                        strings = strings,
                        isClaimed = reward.day < nextLoginDay || (reward.day == nextLoginDay && !loginClaimAvailable && playerData.loginStreakDay >= reward.day),
                        isCurrent = reward.day == nextLoginDay && loginClaimAvailable,
                        modifier = Modifier.weight(1f),
                    )
                }
                val jackpot = days.last()
                LoginDayCard(
                    reward = jackpot,
                    strings = strings,
                    isClaimed = jackpot.day < nextLoginDay || (jackpot.day == nextLoginDay && !loginClaimAvailable && playerData.loginStreakDay >= jackpot.day),
                    isCurrent = jackpot.day == nextLoginDay && loginClaimAvailable,
                    isJackpot = true,
                    modifier = Modifier.weight(1.45f),
                )
            }

            GlossyCandyButton(
                text = if (loginClaimAvailable) "${strings.claim} (${strings.dayLabel} $nextLoginDay)" else strings.claimed,
                icon = if (loginClaimAvailable) Icons.Rounded.CardGiftcard else Icons.Rounded.CheckCircle,
                topColor = if (loginClaimAvailable) Color(0xFF42E67C) else Color(0xFFA098AD),
                bottomColor = if (loginClaimAvailable) Color(0xFF0FA84A) else Color(0xFF6B6577),
                bevelColor = if (loginClaimAvailable) Color(0xFF0A662D) else Color(0xFF4A4454),
                height = 52.dp,
                tag = "claim_login_day_button",
                onClick = { if (loginClaimAvailable) onClaimLoginDay() },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            )

            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun LoginDayCard(
    reward: LoginRewardDef,
    strings: AppStrings,
    isClaimed: Boolean,
    isCurrent: Boolean,
    isJackpot: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val borderColor = when {
        isCurrent -> BerryPrimary
        isClaimed -> SuccessGreen
        isJackpot -> SugarGold
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val bgBrush = when {
        isCurrent -> Brush.verticalGradient(listOf(BerryPrimary.copy(alpha = 0.22f), GrapeTertiary.copy(alpha = 0.14f)))
        isJackpot -> Brush.verticalGradient(listOf(SugarGold.copy(alpha = 0.28f), SugarGoldDark.copy(alpha = 0.14f)))
        else -> Brush.verticalGradient(listOf(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.surfaceVariant))
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bgBrush)
            .border(width = if (isCurrent || isJackpot) 2.5.dp else 1.dp, color = borderColor, shape = RoundedCornerShape(16.dp))
            .padding(horizontal = 6.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = "${strings.dayLabel} ${reward.day}",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
            color = if (isCurrent) BerryPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (isClaimed) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = strings.claimed, tint = SuccessGreen, modifier = Modifier.size(22.dp))
        } else {
            Icon(
                imageVector = when {
                    isJackpot -> Icons.Rounded.Star
                    reward.bombs > 0 -> Icons.Rounded.LocalFireDepartment
                    reward.hammers > 0 -> Icons.Rounded.Hardware
                    else -> Icons.Rounded.MonetizationOn
                },
                contentDescription = null,
                tint = if (isJackpot) StarFilled else SugarGoldDark,
                modifier = Modifier.size(22.dp),
            )
        }
        Text(
            text = "${reward.coins}",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold, fontSize = 12.sp),
            color = MaterialTheme.colorScheme.onSurface,
        )
        val bonusCount = reward.hammers + reward.bombs + reward.extraMoves + reward.shuffles
        if (bonusCount > 0) {
            Text(
                text = "+$bonusCount item",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = MintDark,
                textAlign = TextAlign.Center,
            )
        }
    }
}
