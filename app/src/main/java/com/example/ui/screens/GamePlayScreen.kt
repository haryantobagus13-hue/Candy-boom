package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Hardware
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localization.AppStrings
import com.example.model.AppLanguage
import com.example.model.BoosterType
import com.example.model.CandyColor
import com.example.model.GameStatus
import com.example.model.ObjectiveType
import com.example.model.PlayerData
import com.example.ui.components.BossBattleBanner
import com.example.ui.components.CandyBoardCanvas
import com.example.ui.components.GameplayThemeBackdrop
import com.example.ui.components.GlossyCandyButton
import com.example.ui.components.ObjectiveBadgeChip
import com.example.ui.components.StarRow
import com.example.ui.components.VictoryConfettiOverlay
import com.example.ui.theme.BerryPrimary
import com.example.ui.theme.BerryPrimaryDark
import com.example.ui.theme.CandyOrangeCore
import com.example.ui.theme.DangerCoral
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.GrapeTertiary
import com.example.ui.theme.InfoCyan
import com.example.ui.theme.MintDark
import com.example.ui.theme.StarFilled
import com.example.ui.theme.SugarGold
import com.example.ui.theme.SugarGoldDark
import com.example.ui.theme.SugarGoldLight
import com.example.viewmodel.BoardUiState

@Composable
fun GamePlayScreen(
    state: BoardUiState,
    playerData: PlayerData,
    strings: AppStrings,
    onCellTap: (Int, Int) -> Unit,
    onCellDrag: (Int, Int, Int, Int) -> Unit,
    onBoosterSelected: (BoosterType) -> Unit,
    onTogglePause: () -> Unit,
    onToggleSfx: () -> Unit,
    onRestart: () -> Unit,
    onNextLevel: () -> Unit,
    onExitToMap: () -> Unit,
    onUseExtraMoves: () -> Unit,
    onDeclineExtraMoves: () -> Unit,
    onDismissTutorial: (String) -> Unit,
) {
    val context = LocalContext.current
    val theme = playerData.selectedTheme
    val hudPulse = rememberInfiniteTransition(label = "hudPulse")
    val dangerScale by hudPulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.11f,
        animationSpec = infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "dangerMovesPulse",
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Illustrated 3D Candy Kingdom gameplay backdrop + animated ambient theme layer
        GameplayThemeBackdrop(theme = theme, darkMode = playerData.darkMode)
        if (state.status == GameStatus.VICTORY) {
            VictoryConfettiOverlay()
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top Controls + Score Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(
                        onClick = onTogglePause,
                        modifier = Modifier
                            .shadow(5.dp, CircleShape)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .testTag("game_pause_button"),
                    ) {
                        Icon(Icons.Rounded.Pause, contentDescription = strings.paused, tint = MaterialTheme.colorScheme.onSurface)
                    }

                    // Level & Moves Center Capsule
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 6.dp,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = when {
                                        state.level.isTimeAttack -> strings.timeAttackMode
                                        state.level.isEndless -> strings.endlessMode
                                        else -> "${strings.levelLabel} ${state.level.number}"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = "${state.score}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = BerryPrimary,
                                )
                                if (playerData.winStreak > 0 && !state.level.isTimeAttack) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Icon(
                                            Icons.Rounded.LocalFireDepartment,
                                            contentDescription = strings.winStreak,
                                            tint = CandyOrangeCore,
                                            modifier = Modifier.size(12.dp),
                                        )
                                        Text(
                                            text = "${strings.winStreak} ${playerData.winStreak}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = CandyOrangeCore,
                                        )
                                    }
                                }
                            }
                            val isDanger = if (state.level.isTimeAttack) state.timeRemainingSec <= 10 else state.movesLeft <= 5
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .graphicsLayer {
                                        val s = if (isDanger) dangerScale else 1f
                                        scaleX = s
                                        scaleY = s
                                    }
                                    .shadow(if (isDanger) 10.dp else 4.dp, CircleShape)
                                    .clip(CircleShape)
                                    .background(
                                        if (isDanger) Brush.verticalGradient(listOf(Color(0xFFFF5252), Color(0xFFB5002B)))
                                        else Brush.verticalGradient(listOf(GrapeTertiary, BerryPrimary))
                                    )
                                    .border(2.dp, Color.White.copy(alpha = 0.65f), CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = if (state.level.isTimeAttack) "${state.timeRemainingSec}" else "${state.movesLeft}",
                                        color = Color.White,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, fontSize = 17.sp),
                                    )
                                    Text(
                                        text = if (state.level.isTimeAttack) strings.secondsLeft else strings.moves.take(4),
                                        color = Color.White.copy(alpha = 0.88f),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                    )
                                }
                            }
                        }
                    }

                    IconButton(
                        onClick = onToggleSfx,
                        modifier = Modifier
                            .shadow(5.dp, CircleShape)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .testTag("game_mute_button"),
                    ) {
                        Icon(
                            imageVector = if (playerData.sfxEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                            contentDescription = strings.sfx,
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                // 3-Star Glossy Progress Gauge + Icon Objective Chips
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    shadowElevation = 5.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        val maxTarget = state.level.starThresholds.third.coerceAtLeast(1)
                        val targetProgress = (state.score / maxTarget.toFloat()).coerceIn(0f, 1f)
                        val smoothProgress by animateFloatAsState(
                            targetValue = targetProgress,
                            animationSpec = spring(dampingRatio = 0.72f, stiffness = 220f),
                            label = "starGaugeSmooth",
                        )
                        val currentStars = when {
                            state.score >= state.level.starThresholds.third -> 3
                            state.score >= state.level.starThresholds.second -> 2
                            state.score >= state.level.starThresholds.first -> 1
                            else -> 0
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(12.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(smoothProgress)
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            Brush.horizontalGradient(listOf(BerryPrimary, Color(0xFFFF6EC7), SugarGold))
                                        ),
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(smoothProgress)
                                        .height(4.dp)
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(Color.White.copy(alpha = 0.45f)),
                                )
                            }
                            StarRow(stars = currentStars, starSize = 20.dp)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            state.level.objectives.forEach { obj ->
                                val (label, remaining) = when (obj.type) {
                                    ObjectiveType.SCORE -> strings.target to (obj.target - state.score).coerceAtLeast(0)
                                    ObjectiveType.JELLY -> "Jeli" to state.jellyRemaining
                                    ObjectiveType.CHOCOLATE -> "Choco" to state.chocolateRemaining
                                    ObjectiveType.ICE -> strings.iceLabel to state.iceRemaining
                                    ObjectiveType.LOCK -> strings.lockLabel to state.locksRemaining
                                    ObjectiveType.BOSS -> strings.bossLabel to state.bossHpRemaining
                                    ObjectiveType.COLLECT_COLOR -> {
                                        val c = obj.color ?: CandyColor.RED
                                        val got = state.collectedColors[c] ?: 0
                                        c.name to (obj.target - got).coerceAtLeast(0)
                                    }
                                }
                                ObjectiveBadgeChip(
                                    type = obj.type,
                                    color = obj.color,
                                    remaining = remaining,
                                    done = remaining == 0,
                                    fallbackLabel = label,
                                )
                            }
                        }
                    }
                }

                // Animated 3D Boss Battle Arena Header
                if (state.level.isBoss && state.level.bossMaxHp > 0) {
                    val isId = playerData.language == AppLanguage.INDONESIAN
                    val bossName = if (isId) state.level.bossNameId else state.level.bossNameEn
                    BossBattleBanner(
                        bossLabel = strings.bossLabel,
                        bossName = bossName,
                        hpRemaining = state.bossHpRemaining,
                        maxHp = state.level.bossMaxHp,
                        hitFlash = state.bossHitFlash,
                        hitKey = state.bossHitKey,
                    )
                }

                // Dismissible First-Time Interactive Tutorial Card with bouncy reveal
                AnimatedVisibility(
                    visible = state.activeTutorialKey != null,
                    enter = slideInVertically(spring(dampingRatio = 0.65f, stiffness = 360f)) + fadeIn(),
                    exit = slideOutVertically() + fadeOut(),
                ) {
                    val tutKey = state.activeTutorialKey.orEmpty()
                    val tutText = when (tutKey) {
                        "boss" -> strings.tutBoss
                        "bomb" -> strings.tutBomb
                        "lock" -> strings.tutLock
                        "ice" -> strings.tutIce
                        else -> strings.tutIntro
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tutorial_tip_card"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = SugarGoldDark, modifier = Modifier.size(22.dp))
                            Text(
                                text = tutText,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(
                                onClick = { if (tutKey.isNotEmpty()) onDismissTutorial(tutKey) },
                                modifier = Modifier.testTag("tutorial_dismiss_button"),
                            ) {
                                Text(strings.tutorialGotIt, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Center 3D Candy Board + Floating Combo Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                CandyBoardCanvas(
                    state = state,
                    darkTheme = playerData.darkMode,
                    boardTheme = playerData.selectedTheme,
                    showTutorialArrow = state.activeTutorialKey == "intro",
                    onCellTap = onCellTap,
                    onCellDrag = onCellDrag,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 480.dp),
                )

                // Shuffling overlay pill
                androidx.compose.animation.AnimatedVisibility(visible = state.isShuffling, enter = fadeIn(), exit = fadeOut()) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = GrapeTertiary,
                        shadowElevation = 10.dp,
                    ) {
                        Text(
                            text = strings.shuffling,
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                        )
                    }
                }

                // Animated Combo Callout Banner
                androidx.compose.animation.AnimatedVisibility(
                    visible = state.comboBannerText != null,
                    enter = scaleIn(spring(stiffness = 500f, dampingRatio = 0.55f)) + fadeIn(),
                    exit = scaleOut() + fadeOut(),
                ) {
                    Text(
                        text = state.comboBannerText.orEmpty(),
                        style = TextStyle(
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 36.sp,
                            color = SugarGoldLight,
                            shadow = Shadow(
                                color = BerryPrimaryDark,
                                offset = Offset(0f, 6f),
                                blurRadius = 14f,
                            ),
                        ),
                    )
                }
            }

            // Active booster selection helper hint
            if (state.activeBooster != null) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = BerryPrimary,
                    modifier = Modifier.padding(bottom = 4.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(strings.selectTileHint, color = Color.White, style = MaterialTheme.typography.labelLarge)
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = strings.cancel,
                            tint = Color.White,
                            modifier = Modifier
                                .size(20.dp)
                                .clickable { onBoosterSelected(state.activeBooster) },
                        )
                    }
                }
            }

            // Bottom Booster Dock
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp)
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BoosterButton(
                    label = strings.hammerName,
                    count = playerData.hammers,
                    icon = Icons.Rounded.Hardware,
                    color = BerryPrimary,
                    selected = state.activeBooster == BoosterType.HAMMER,
                    onClick = { onBoosterSelected(BoosterType.HAMMER) },
                    tag = "booster_hammer",
                )
                BoosterButton(
                    label = strings.bombName,
                    count = playerData.bombs,
                    icon = Icons.Rounded.LocalFireDepartment,
                    color = CandyOrangeCore,
                    selected = state.activeBooster == BoosterType.BOMB,
                    onClick = { onBoosterSelected(BoosterType.BOMB) },
                    tag = "booster_bomb",
                )
                BoosterButton(
                    label = strings.shuffleName,
                    count = playerData.shuffles,
                    icon = Icons.Rounded.Shuffle,
                    color = InfoCyan,
                    selected = false,
                    onClick = { onBoosterSelected(BoosterType.SHUFFLE) },
                    tag = "booster_shuffle",
                )
                BoosterButton(
                    label = strings.extraMovesName,
                    count = playerData.extraMovesBoosters,
                    icon = Icons.Rounded.AddCircle,
                    color = MintDark,
                    selected = false,
                    onClick = { onBoosterSelected(BoosterType.EXTRA_MOVES) },
                    tag = "booster_moves",
                )
            }
        }
    }

    // Pause Dialog
    if (state.status == GameStatus.PAUSED) {
        AlertDialog(
            onDismissRequest = onTogglePause,
            title = { Text(strings.paused, style = MaterialTheme.typography.headlineMedium) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    GlossyCandyButton(
                        text = strings.resume,
                        icon = Icons.Rounded.PlayArrow,
                        topColor = Color(0xFF42E67C),
                        bottomColor = Color(0xFF0FA84A),
                        bevelColor = Color(0xFF0A662D),
                        height = 48.dp,
                        onClick = onTogglePause,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    GlossyCandyButton(
                        text = strings.restart,
                        icon = Icons.Rounded.Refresh,
                        topColor = SugarGold,
                        bottomColor = SugarGoldDark,
                        bevelColor = Color(0xFF8C5300),
                        height = 48.dp,
                        onClick = onRestart,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    TextButton(onClick = onExitToMap, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                        Text(strings.exitToMap)
                    }
                }
            },
            confirmButton = {},
        )
    }

    // Out of Moves Offer
    if (state.status == GameStatus.OUT_OF_MOVES) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text(strings.outOfMoves, style = MaterialTheme.typography.headlineMedium, color = BerryPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    val costLabel = if (playerData.extraMovesBoosters > 0) "${strings.addFiveMoves} (1x)" else "${strings.addFiveMoves} (100)"
                    GlossyCandyButton(
                        text = costLabel,
                        icon = Icons.Rounded.AddCircle,
                        height = 50.dp,
                        onClick = onUseExtraMoves,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    TextButton(onClick = onDeclineExtraMoves) {
                        Text(strings.giveUp)
                    }
                }
            },
            confirmButton = {},
        )
    }

    // Victory Celebration Dialog
    if (state.status == GameStatus.VICTORY) {
        AlertDialog(
            onDismissRequest = {},
            title = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(strings.victoryTitle, style = MaterialTheme.typography.headlineLarge, color = BerryPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    StarRow(stars = state.earnedStars, starSize = 38.dp)
                }
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(strings.victorySub, style = MaterialTheme.typography.bodyLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = StarFilled)
                            Text("${state.score}", style = MaterialTheme.typography.titleLarge)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = SugarGoldDark)
                            Text("+${state.earnedCoins}", style = MaterialTheme.typography.titleLarge)
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    GlossyCandyButton(
                        text = if (state.level.isTimeAttack || state.level.isEndless) strings.restart else strings.nextLevel,
                        icon = Icons.Rounded.PlayArrow,
                        topColor = Color(0xFF42E67C),
                        bottomColor = Color(0xFF0FA84A),
                        bevelColor = Color(0xFF0A662D),
                        height = 52.dp,
                        onClick = onNextLevel,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedButton(
                        onClick = {
                            val modeName = when {
                                state.level.isTimeAttack -> strings.timeAttackMode
                                state.level.isEndless -> strings.endlessMode
                                else -> "${strings.levelLabel} ${state.level.number}"
                            }
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "${strings.challengeShareText} $modeName: ${state.score} (${playerData.avatar.displayName})! #CandyBoom",
                                )
                            }
                            context.startActivity(Intent.createChooser(shareIntent, strings.shareScore))
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("victory_share_button"),
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(strings.shareScore)
                    }
                    TextButton(onClick = onExitToMap) {
                        Text(strings.exitToMap)
                    }
                }
            },
            confirmButton = {},
        )
    }

    // Defeat Dialog
    if (state.status == GameStatus.DEFEAT) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text(strings.defeatTitle, style = MaterialTheme.typography.headlineMedium, color = DangerCoral) },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(strings.defeatSub, style = MaterialTheme.typography.bodyLarge)
                    Text("${strings.score}: ${state.score}", style = MaterialTheme.typography.titleLarge)
                    GlossyCandyButton(
                        text = strings.restart,
                        icon = Icons.Rounded.Refresh,
                        height = 50.dp,
                        onClick = onRestart,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    TextButton(onClick = onExitToMap) {
                        Text(strings.exitToMap)
                    }
                }
            },
            confirmButton = {},
        )
    }
}

@Composable
private fun BoosterButton(
    label: String,
    count: Int,
    icon: ImageVector,
    color: Color,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = when {
            pressed -> 0.88f
            selected -> 1.10f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 550f),
        label = "boosterScale",
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(18.dp))
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 2.dp)
            .testTag(tag),
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .shadow(if (selected) 12.dp else 6.dp, CircleShape)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            if (count > 0) listOf(color.copy(alpha = 0.80f), color)
                            else listOf(Color(0xFFA099AC), Color(0xFF6B6577))
                        )
                    )
                    .border(
                        width = if (selected) 3.5.dp else 2.2.dp,
                        color = if (selected) SugarGoldLight else Color.White.copy(alpha = 0.78f),
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                // Glossy upper specular crescent
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 4.dp)
                        .size(width = 34.dp, height = 16.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.45f), Color.Transparent)
                            )
                        ),
                )
                Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(26.dp))
            }
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.5.dp, color, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "$count",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}
