package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MonetizationOn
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.localization.AppStrings
import com.example.model.AppLanguage
import com.example.model.GameContent
import com.example.model.PlayerData
import com.example.ui.components.GlossyCandyButton
import com.example.ui.theme.BerryPrimary
import com.example.ui.theme.GrapeTertiary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SugarGold
import com.example.ui.theme.SugarGoldDark

@Composable
fun AchievementsScreen(
    playerData: PlayerData,
    strings: AppStrings,
    onBack: () -> Unit,
    onClaim: (String) -> Unit,
) {
    val isId = playerData.language == AppLanguage.INDONESIAN
    val bgBrush = if (playerData.darkMode) {
        Brush.verticalGradient(listOf(Color(0xFF1A0A3A), Color(0xFF2B1056)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFEDE2FF), Color(0xFFFFE5F3)))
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
                IconButton(onClick = onBack, modifier = Modifier.testTag("ach_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.back, tint = MaterialTheme.colorScheme.onBackground)
                }
                Column {
                    Text(strings.achievements, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
                    Text(strings.achievementsSubtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 580.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(GameContent.achievements, key = { it.id }) { def ->
                    val current = GameContent.achievementProgress(def, playerData)
                    val ratio = (current / def.target.toFloat()).coerceIn(0f, 1f)
                    val unlocked = current >= def.target
                    val claimed = def.id in playerData.claimedAchievements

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
                                    .background(
                                        if (claimed) Brush.verticalGradient(listOf(SuccessGreen, Color(0xFF148A4B)))
                                        else if (unlocked) Brush.verticalGradient(listOf(SugarGold, SugarGoldDark))
                                        else Brush.verticalGradient(listOf(GrapeTertiary.copy(alpha = 0.65f), GrapeTertiary))
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (claimed) Icons.Rounded.CheckCircle else Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = if (isId) def.titleId else def.titleEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = if (isId) def.descId else def.descEn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    LinearProgressIndicator(
                                        progress = { ratio },
                                        color = if (unlocked) SuccessGreen else BerryPrimary,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(50)),
                                    )
                                    Text(
                                        text = "${current.coerceAtMost(def.target)}/${def.target}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            if (claimed) {
                                Text(
                                    text = strings.claimed,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SuccessGreen,
                                )
                            } else if (unlocked) {
                                GlossyCandyButton(
                                    text = "+${def.rewardCoins}",
                                    icon = Icons.Rounded.MonetizationOn,
                                    height = 40.dp,
                                    fontSize = 13,
                                    topColor = Color(0xFF42E67C),
                                    bottomColor = Color(0xFF0FA84A),
                                    bevelColor = Color(0xFF0A662D),
                                    onClick = { onClaim(def.id) },
                                    tag = "ach_claim_${def.id}",
                                    modifier = Modifier.widthIn(min = 84.dp),
                                )
                            } else {
                                Text(
                                    text = "+${def.rewardCoins}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SugarGoldDark,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
