package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.localization.AppStrings
import com.example.model.AppLanguage
import com.example.model.GameContent
import com.example.model.PlayerData
import com.example.ui.components.GlossyCandyButton
import com.example.ui.theme.BerryPrimary
import com.example.ui.theme.InfoCyan
import com.example.ui.theme.StarFilled
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SugarGold
import com.example.ui.theme.SugarGoldDark

@Composable
fun EventScreen(
    playerData: PlayerData,
    strings: AppStrings,
    onBack: () -> Unit,
    onClaimTier: (String) -> Unit,
    onClaimQuest: (String) -> Unit,
) {
    val isId = playerData.language == AppLanguage.INDONESIAN
    val bgBrush = if (playerData.darkMode) {
        Brush.verticalGradient(listOf(Color(0xFF0E1338), Color(0xFF281259)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFDFF4FF), Color(0xFFF3E2FF)))
    }

    Box(modifier = Modifier.fillMaxSize().background(bgBrush)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("event_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.back, tint = MaterialTheme.colorScheme.onBackground)
                }
                Text(strings.eventTitle, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 580.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "event_hero") {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        shadowElevation = 8.dp,
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            AsyncImage(
                                model = R.drawable.img_seasonal_banner,
                                contentDescription = strings.eventTitle,
                                placeholder = if (LocalInspectionMode.current) painterResource(R.drawable.img_seasonal_banner) else null,
                                error = if (LocalInspectionMode.current) painterResource(R.drawable.img_seasonal_banner) else null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f),
                            )
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(strings.eventSubtitle, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                                val maxStars = GameContent.eventTiers.last().starsNeeded
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = StarFilled)
                                    LinearProgressIndicator(
                                        progress = { (playerData.totalStars / maxStars.toFloat()).coerceIn(0f, 1f) },
                                        color = InfoCyan,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(10.dp)
                                            .clip(RoundedCornerShape(50)),
                                    )
                                    Text("${playerData.totalStars}/$maxStars", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }

                items(GameContent.eventTiers, key = { it.id }) { tier ->
                    val unlocked = playerData.totalStars >= tier.starsNeeded
                    val claimed = tier.id in playerData.claimedEventTiers
                    val bonusBits = buildList {
                        add("+${tier.rewardCoins} ${strings.coins}")
                        if (tier.rewardHammer > 0) add("+${tier.rewardHammer} ${strings.hammerName}")
                        if (tier.rewardBomb > 0) add("+${tier.rewardBomb} ${strings.bombName}")
                    }.joinToString(" • ")

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 5.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Brush.verticalGradient(listOf(Color(0xFF66E2FF), InfoCyan))),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (claimed) Icons.Rounded.CheckCircle else Icons.Rounded.AcUnit,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isId) tier.titleId else tier.titleEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "${tier.starsNeeded} ${strings.stars} → $bonusBits",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (claimed) {
                                Text(strings.claimed, style = MaterialTheme.typography.labelLarge, color = SuccessGreen)
                            } else {
                                GlossyCandyButton(
                                    text = strings.claim,
                                    enabled = unlocked,
                                    height = 40.dp,
                                    fontSize = 13,
                                    onClick = { onClaimTier(tier.id) },
                                    tag = "event_claim_${tier.id}",
                                    modifier = Modifier.widthIn(min = 90.dp),
                                )
                            }
                        }
                    }
                }
                item(key = "daily_quests_header") {
                    Text(
                        text = strings.dailyQuests,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 8.dp, start = 4.dp),
                    )
                }

                items(GameContent.dailyQuests, key = { it.id }) { q ->
                    val progress = GameContent.dailyQuestProgress(q, playerData)
                    val done = progress >= q.target
                    val claimed = q.id in playerData.claimedDailyQuests
                    val bonusText = buildString {
                        append("+${q.rewardCoins} ${strings.coins}")
                        if (q.rewardHammer > 0) append(" • +${q.rewardHammer} ${strings.hammerName}")
                    }
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Brush.verticalGradient(listOf(SugarGold, SugarGoldDark))),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (claimed) Icons.Rounded.CheckCircle else Icons.Rounded.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = if (isId) q.titleId else q.titleEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = bonusText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    LinearProgressIndicator(
                                        progress = { (progress / q.target.toFloat()).coerceIn(0f, 1f) },
                                        color = if (done) SuccessGreen else BerryPrimary,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(50)),
                                    )
                                    Text(
                                        text = "${progress.coerceAtMost(q.target)}/${q.target}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            if (claimed) {
                                Text(strings.claimed, style = MaterialTheme.typography.labelLarge, color = SuccessGreen)
                            } else {
                                GlossyCandyButton(
                                    text = strings.claim,
                                    enabled = done,
                                    height = 38.dp,
                                    fontSize = 12,
                                    onClick = { onClaimQuest(q.id) },
                                    tag = "daily_quest_claim_${q.id}",
                                    modifier = Modifier.widthIn(min = 84.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
