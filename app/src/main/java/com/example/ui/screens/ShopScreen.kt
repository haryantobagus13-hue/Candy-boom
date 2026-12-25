package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Hardware
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.localization.AppStrings
import com.example.model.AppLanguage
import com.example.model.BoardTheme
import com.example.model.GameContent
import com.example.model.PlayerData
import com.example.model.ShopItem
import com.example.ui.components.GlossyBadgePill
import com.example.ui.components.GlossyCandyButton
import com.example.ui.theme.BerryPrimary
import com.example.ui.theme.CandyOrangeCore
import com.example.ui.theme.GrapeTertiary
import com.example.ui.theme.InfoCyan
import com.example.ui.theme.MintDark
import com.example.ui.theme.SugarGold
import com.example.ui.theme.SugarGoldDark

@Composable
fun ShopScreen(
    playerData: PlayerData,
    strings: AppStrings,
    dailyBonusAvailable: Boolean,
    onBack: () -> Unit,
    onClaimDailyBonus: () -> Unit,
    onBuyItem: (ShopItem) -> Unit,
    onSelectOrBuyTheme: (BoardTheme) -> Unit,
) {
    val bgBrush = if (playerData.darkMode) {
        Brush.verticalGradient(listOf(Color(0xFF1A0A3A), Color(0xFF28124D)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFFFE6F4), Color(0xFFFFF8E1)))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush),
    ) {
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
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("shop_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.back, tint = MaterialTheme.colorScheme.onBackground)
                    }
                    Text(strings.shop, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
                }
                GlossyBadgePill(
                    text = "${playerData.coins}",
                    icon = Icons.Rounded.MonetizationOn,
                    iconTint = SugarGoldDark,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 580.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Live Booster Inventory Strip
                item(key = "inventory_strip") {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp, horizontal = 10.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            InventoryMini(Icons.Rounded.Hardware, BerryPrimary, playerData.hammers, strings.hammerName)
                            InventoryMini(Icons.Rounded.LocalFireDepartment, CandyOrangeCore, playerData.bombs, strings.bombName)
                            InventoryMini(Icons.Rounded.Shuffle, InfoCyan, playerData.shuffles, strings.shuffleName)
                            InventoryMini(Icons.Rounded.AddCircle, MintDark, playerData.extraMovesBoosters, strings.extraMovesName)
                        }
                    }
                }

                // Daily Free Bonus Card
                item(key = "daily_bonus") {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 6.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.horizontalGradient(listOf(SugarGold.copy(alpha = 0.22f), BerryPrimary.copy(alpha = 0.14f))))
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(Brush.verticalGradient(listOf(SugarGold, SugarGoldDark))),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(strings.dailyBonus, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                Text("+120 ${strings.coins} • +1 ${strings.hammerName}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            GlossyCandyButton(
                                text = if (dailyBonusAvailable) strings.claim else strings.claimed,
                                enabled = dailyBonusAvailable,
                                height = 42.dp,
                                fontSize = 13,
                                topColor = Color(0xFF42E67C),
                                bottomColor = Color(0xFF0FA84A),
                                bevelColor = Color(0xFF0A662D),
                                onClick = onClaimDailyBonus,
                                tag = "shop_claim_daily",
                                modifier = Modifier.widthIn(min = 104.dp),
                            )
                        }
                    }
                }

                items(GameContent.shopItems, key = { it.id }) { item ->
                    val isId = playerData.language == AppLanguage.INDONESIAN
                    val icon = when {
                        item.badgeId != null -> Icons.Rounded.CardGiftcard
                        item.grantsHammer > 0 -> Icons.Rounded.Hardware
                        item.grantsBomb > 0 -> Icons.Rounded.LocalFireDepartment
                        item.grantsExtraMoves > 0 -> Icons.Rounded.AddCircle
                        else -> Icons.Rounded.Shuffle
                    }
                    val accent = when {
                        item.badgeId != null -> GrapeTertiary
                        item.grantsHammer > 0 -> BerryPrimary
                        item.grantsBomb > 0 -> CandyOrangeCore
                        item.grantsExtraMoves > 0 -> MintDark
                        else -> InfoCyan
                    }
                    val badge = if (isId) item.badgeId else item.badgeEn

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
                                    .size(50.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Brush.verticalGradient(listOf(accent.copy(alpha = 0.85f), accent))),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = if (isId) item.titleId else item.titleEn,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    if (badge != null) {
                                        Text(
                                            text = badge,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = BerryPrimary,
                                        )
                                    }
                                }
                                Text(
                                    text = if (isId) item.descId else item.descEn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            GlossyCandyButton(
                                text = "${item.costCoins}",
                                icon = Icons.Rounded.MonetizationOn,
                                height = 42.dp,
                                fontSize = 14,
                                topColor = SugarGold,
                                bottomColor = SugarGoldDark,
                                bevelColor = Color(0xFF8C5300),
                                onClick = { onBuyItem(item) },
                                tag = "shop_buy_${item.id}",
                                modifier = Modifier.widthIn(min = 96.dp),
                            )
                        }
                    }
                }

                item(key = "themes_header") {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 4.dp),
                    ) {
                        Icon(Icons.Rounded.Palette, contentDescription = null, tint = BerryPrimary)
                        Text(
                            text = strings.boardThemesTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                }

                items(BoardTheme.entries, key = { "theme_${it.name}" }) { theme ->
                    val isId = playerData.language == AppLanguage.INDONESIAN
                    val unlocked = theme.name in playerData.unlockedThemes || theme.costCoins == 0
                    val active = playerData.selectedTheme == theme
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
                                    .size(50.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color(theme.frameTop), Color(theme.frameMid), Color(theme.frameBottom))
                                        )
                                    ),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isId) theme.titleId else theme.titleEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = when {
                                        active -> strings.equipped
                                        unlocked -> if (isId) "Siap dipakai" else "Unlocked"
                                        else -> "${theme.costCoins} ${strings.coins}"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (active) MintDark else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            GlossyCandyButton(
                                text = when {
                                    active -> strings.equipped
                                    unlocked -> strings.equip
                                    else -> "${theme.costCoins}"
                                },
                                icon = if (!unlocked) Icons.Rounded.MonetizationOn else null,
                                enabled = !active,
                                height = 42.dp,
                                fontSize = 13,
                                topColor = if (unlocked) Color(0xFF42E67C) else SugarGold,
                                bottomColor = if (unlocked) Color(0xFF0FA84A) else SugarGoldDark,
                                bevelColor = if (unlocked) Color(0xFF0A662D) else Color(0xFF8C5300),
                                onClick = { onSelectOrBuyTheme(theme) },
                                tag = "shop_theme_${theme.id.lowercase()}",
                                modifier = Modifier.widthIn(min = 104.dp),
                            )
                        }
                    }
                }

                item(key = "shop_note") {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.coinShopNote,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun InventoryMini(icon: ImageVector, color: Color, count: Int, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(18.dp))
        }
        Text("×$count", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
