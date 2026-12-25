package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localization.AppStrings
import com.example.model.AppLanguage
import com.example.model.GameContent
import com.example.model.LevelConfig
import com.example.model.LevelDifficulty
import com.example.model.ObjectiveType
import com.example.model.PlayerData
import com.example.ui.components.GlossyBadgePill
import com.example.ui.components.GlossyCandyButton
import com.example.ui.components.StarRow
import com.example.ui.theme.BerryPrimary
import com.example.ui.theme.BerryPrimaryDark
import com.example.ui.theme.GrapeTertiary
import com.example.ui.theme.MintDark
import com.example.ui.theme.StarFilled
import com.example.ui.theme.SugarGold
import com.example.ui.theme.SugarGoldDark
import kotlinx.coroutines.launch

@Composable
fun LevelMapScreen(
    playerData: PlayerData,
    strings: AppStrings,
    onBack: () -> Unit,
    onStartLevel: (Int) -> Unit,
) {
    val isId = playerData.language == AppLanguage.INDONESIAN
    val initialWorld = ((playerData.highestUnlockedLevel - 1) / GameContent.LEVELS_PER_WORLD)
        .coerceIn(0, GameContent.WORLD_COUNT - 1)
    var selectedWorld by remember { mutableIntStateOf(initialWorld) }
    var previewLevel by remember { mutableStateOf<LevelConfig?>(null) }

    val worldLevels = remember(selectedWorld) { GameContent.levelsInWorld(selectedWorld) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val bgBrush = if (playerData.darkMode) {
        Brush.verticalGradient(listOf(Color(0xFF1A0A3A), Color(0xFF2D125E), Color(0xFF160B2E)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFFFD6EC), Color(0xFFE7F3FF), Color(0xFFFDE4FF)))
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
            // Top bar with Back, Title (1000 Levels), Jump-to-Current, Stars
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("map_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = strings.back,
                            tint = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                    Column {
                        Text(
                            text = strings.levelMap,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "${GameContent.TOTAL_LEVELS} ${strings.levelLabel} • ${GameContent.WORLD_COUNT} ${if (isId) "Dunia" else "Worlds"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    IconButton(
                        onClick = {
                            val currentWorld = ((playerData.highestUnlockedLevel - 1) / GameContent.LEVELS_PER_WORLD)
                                .coerceIn(0, GameContent.WORLD_COUNT - 1)
                            selectedWorld = currentWorld
                            val localIndex = ((playerData.highestUnlockedLevel - 1) % GameContent.LEVELS_PER_WORLD) + 1
                            scope.launch { listState.animateScrollToItem(localIndex) }
                        },
                        modifier = Modifier.testTag("map_jump_current"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = if (isId) "Ke Level Aktif" else "Jump to Current",
                            tint = BerryPrimary,
                        )
                    }
                    GlossyBadgePill(
                        text = "${playerData.totalStars}/${GameContent.TOTAL_LEVELS * 3}",
                        icon = Icons.Rounded.Star,
                        iconTint = StarFilled,
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            // World Selector Strip (10 worlds x 100 levels = 1000 levels)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                for (w in 0 until GameContent.WORLD_COUNT) {
                    val startLvl = w * GameContent.LEVELS_PER_WORLD + 1
                    val endLvl = startLvl + GameContent.LEVELS_PER_WORLD - 1
                    val selected = w == selectedWorld
                    FilterChip(
                        selected = selected,
                        onClick = {
                            selectedWorld = w
                            scope.launch { listState.scrollToItem(0) }
                        },
                        label = {
                            Text(
                                text = "$startLvl–$endLvl",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BerryPrimary,
                            selectedLabelColor = Color.White,
                        ),
                        modifier = Modifier.testTag("world_chip_${w + 1}"),
                    )
                }
            }

            // Active World Banner Title
            Text(
                text = "${if (isId) "Dunia" else "World"} ${selectedWorld + 1}: ${GameContent.worldName(selectedWorld, isId)}",
                style = MaterialTheme.typography.titleMedium,
                color = BerryPrimary,
                modifier = Modifier.padding(top = 4.dp, bottom = 2.dp),
            )

            // Winding Candy Saga Map (100 levels per selected world for 60fps smoothness)
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 560.dp),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Endless Sugar Rush Card
                item(key = "endless_card") {
                    Surface(
                        onClick = { previewLevel = GameContent.endlessLevel },
                        shape = RoundedCornerShape(24.dp),
                        shadowElevation = 8.dp,
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("level_endless_card"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(GrapeTertiary.copy(alpha = 0.16f), BerryPrimary.copy(alpha = 0.14f))
                                    )
                                )
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(Brush.verticalGradient(listOf(BerryPrimary, GrapeTertiary))),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.AllInclusive, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(strings.endlessMode, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                                Text(strings.endlessDesc, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                text = "${playerData.levelBestScores[GameContent.endlessLevel.number] ?: 0}",
                                style = MaterialTheme.typography.labelLarge,
                                color = BerryPrimary,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        onClick = { previewLevel = GameContent.timeAttackLevel },
                        shape = RoundedCornerShape(24.dp),
                        shadowElevation = 8.dp,
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("level_time_attack_card"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(SugarGold.copy(alpha = 0.22f), Color(0xFFFF7A21).copy(alpha = 0.16f))
                                    )
                                )
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(Brush.verticalGradient(listOf(SugarGold, Color(0xFFFF6B00)))),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.Timer, contentDescription = strings.timeAttackMode, tint = Color.White, modifier = Modifier.size(30.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(strings.timeAttackMode, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                                Text(strings.timeAttackDesc, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                text = "${playerData.timeAttackBestScore}",
                                style = MaterialTheme.typography.labelLarge,
                                color = SugarGoldDark,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }

                itemsIndexed(worldLevels, key = { _, lvl -> lvl.number }) { index, level ->
                    val unlocked = level.number <= playerData.highestUnlockedLevel
                    val isBoss = level.number % 10 == 0
                    val stars = playerData.levelStars[level.number] ?: 0
                    val bestScore = playerData.levelBestScores[level.number] ?: 0
                    val diffColor = difficultyColor(level.difficulty)
                    val diffLabel = difficultyLabel(level.difficulty, strings)
                    val xOffset = when (index % 4) {
                        0 -> (-36).dp
                        1 -> 34.dp
                        2 -> 42.dp
                        else -> (-28).dp
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(102.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (index < worldLevels.lastIndex) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 40.dp),
                            ) {
                                val startX = size.width / 2f + xOffset.toPx()
                                val nextXOff = when ((index + 1) % 4) {
                                    0 -> -36.dp.toPx()
                                    1 -> 34.dp.toPx()
                                    2 -> 42.dp.toPx()
                                    else -> -28.dp.toPx()
                                }
                                drawLine(
                                    color = if (unlocked) BerryPrimary.copy(alpha = 0.45f) else Color.Gray.copy(alpha = 0.35f),
                                    start = Offset(startX, size.height * 0.55f),
                                    end = Offset(size.width / 2f + nextXOff, size.height * 1.15f),
                                    strokeWidth = 10f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 16f)),
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .offset(x = xOffset)
                                .shadow(if (unlocked) 8.dp else 2.dp, RoundedCornerShape(26.dp))
                                .clip(RoundedCornerShape(26.dp))
                                .background(
                                    if (unlocked) MaterialTheme.colorScheme.surface
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
                                )
                                .border(
                                    width = if (level.number == playerData.highestUnlockedLevel || isBoss) 3.dp else 1.5.dp,
                                    color = when {
                                        level.number == playerData.highestUnlockedLevel -> SugarGold
                                        isBoss && unlocked -> SugarGoldDark
                                        else -> diffColor.copy(alpha = 0.45f)
                                    },
                                    shape = RoundedCornerShape(26.dp),
                                )
                                .clickable(enabled = unlocked) { previewLevel = level }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .testTag("level_node_${level.number}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (unlocked) Brush.verticalGradient(listOf(diffColor.copy(alpha = 0.9f), diffColor))
                                        else Brush.verticalGradient(listOf(Color(0xFFA098AD), Color(0xFF70687C)))
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (unlocked) {
                                    Text(
                                        text = "${level.number}",
                                        color = Color.White,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = if (level.number >= 100) 17.sp else 21.sp,
                                        ),
                                    )
                                } else {
                                    Icon(Icons.Rounded.Lock, contentDescription = strings.locked, tint = Color.White, modifier = Modifier.size(22.dp))
                                }
                            }
                            Column(modifier = Modifier.widthIn(min = 128.dp, max = 188.dp)) {
                                Text(
                                    text = if (isId) level.nameId else level.nameEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = if (isBoss) "$diffLabel ★" else diffLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (unlocked) diffColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    StarRow(stars = stars, starSize = 15.dp)
                                }
                                if (bestScore > 0) {
                                    Text(
                                        text = "${strings.bestScore}: $bestScore",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    previewLevel?.let { lvl ->
        val lvlTitle = if (isId) lvl.nameId else lvl.nameEn
        AlertDialog(
            onDismissRequest = { previewLevel = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = when {
                            lvl.isTimeAttack -> strings.timeAttackMode
                            lvl.isEndless -> strings.endlessMode
                            else -> "${strings.levelLabel} ${lvl.number}"
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        color = BerryPrimary,
                    )
                    Text(
                        text = lvlTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    val limitLabel = if (lvl.isTimeAttack) {
                        "${lvl.timeAttackSeconds}${strings.secondsLeft}"
                    } else {
                        "${lvl.moves} ${strings.moves}"
                    }
                    Text(
                        text = "${difficultyLabel(lvl.difficulty, strings)} • $limitLabel",
                        style = MaterialTheme.typography.labelLarge,
                        color = difficultyColor(lvl.difficulty),
                    )
                    Text(strings.goals, style = MaterialTheme.typography.titleMedium)
                    lvl.objectives.forEach { obj ->
                        val desc = when (obj.type) {
                            ObjectiveType.SCORE -> "${strings.target}: ${obj.target}"
                            ObjectiveType.JELLY -> "${if (isId) "Bersihkan Jeli" else "Clear Jelly"}: ${obj.target}"
                            ObjectiveType.CHOCOLATE -> "${if (isId) "Hancurkan Cokelat" else "Break Chocolate"}: ${obj.target}"
                            ObjectiveType.ICE -> "${strings.iceLabel}: ${obj.target}"
                            ObjectiveType.LOCK -> "${strings.lockLabel}: ${obj.target}"
                            ObjectiveType.BOSS -> "${strings.bossLabel}: ${obj.target} HP"
                            ObjectiveType.COLLECT_COLOR -> "${if (isId) "Kumpulkan" else "Collect"} ${obj.color?.name}: ${obj.target}"
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "• $desc",
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                    }
                    GlossyCandyButton(
                        text = strings.startLevel,
                        icon = Icons.Rounded.PlayArrow,
                        topColor = Color(0xFF42E67C),
                        bottomColor = Color(0xFF0FA84A),
                        bevelColor = Color(0xFF0A662D),
                        height = 52.dp,
                        tag = "start_level_confirm",
                        onClick = {
                            val num = lvl.number
                            previewLevel = null
                            onStartLevel(num)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                    )
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { previewLevel = null }) {
                    Text(strings.cancel)
                }
            },
        )
    }
}

private fun difficultyColor(diff: LevelDifficulty): Color = when (diff) {
    LevelDifficulty.EASY -> MintDark
    LevelDifficulty.MEDIUM -> SugarGoldDark
    LevelDifficulty.HARD -> BerryPrimaryDark
    LevelDifficulty.MASTER -> GrapeTertiary
}

private fun difficultyLabel(diff: LevelDifficulty, strings: AppStrings): String = when (diff) {
    LevelDifficulty.EASY -> strings.easy
    LevelDifficulty.MEDIUM -> strings.medium
    LevelDifficulty.HARD -> strings.hard
    LevelDifficulty.MASTER -> strings.master
}
