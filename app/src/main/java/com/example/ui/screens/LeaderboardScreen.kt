package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.firebase.CloudLeaderboardEntry
import com.example.firebase.CloudUiState
import com.example.firebase.GoogleSignInButton
import com.example.localization.AppStrings
import com.example.model.AvatarConfig
import com.example.model.GameContent
import com.example.model.PlayerData
import com.example.ui.components.AvatarMascotView
import com.example.ui.components.StarRow
import com.example.ui.theme.BerryPrimary
import com.example.ui.theme.MintDark
import com.example.ui.theme.MintSecondary
import com.example.ui.theme.SugarGold
import com.example.ui.theme.SugarGoldDark
import com.example.viewmodel.AuthSummary
import com.example.viewmodel.SyncBadgeState

@Composable
fun LeaderboardScreen(
    playerData: PlayerData,
    strings: AppStrings,
    authUser: AuthSummary?,
    syncState: SyncBadgeState,
    globalLeaderboard: CloudUiState<List<CloudLeaderboardEntry>>,
    weeklyLeaderboard: CloudUiState<List<CloudLeaderboardEntry>>,
    timeAttackLeaderboard: CloudUiState<List<CloudLeaderboardEntry>>,
    onBack: () -> Unit,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit,
    onRetryGlobal: () -> Unit,
    onShareChallenge: () -> Unit,
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Global, 1 = Time Attack, 2 = Local

    val bgBrush = if (playerData.darkMode) {
        Brush.verticalGradient(listOf(Color(0xFF140B33), Color(0xFF1F2B56)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFD6FFF6), Color(0xFFEDE2FF)))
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
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("leaderboard_back_button"),
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = strings.back,
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                }
                Text(
                    strings.leaderboard,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = onShareChallenge,
                    modifier = Modifier.testTag("leaderboard_share_button"),
                ) {
                    Icon(
                        Icons.Rounded.Share,
                        contentDescription = strings.shareScore,
                        tint = BerryPrimary,
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 580.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Cloud Account & Sync Card
                item(key = "cloud_account_card") {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 5.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        if (authUser == null) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(MintSecondary.copy(alpha = 0.16f), Color.Transparent)
                                        )
                                    )
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(MintDark.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(Icons.Rounded.CloudQueue, contentDescription = null, tint = MintDark)
                                    }
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Text(
                                            strings.rankingCloudTitle,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            strings.rankingCloudDesc,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                GoogleSignInButton(
                                    label = strings.signInWithGoogle,
                                    onAuthSuccess = onAuthSuccess,
                                    onAuthError = onAuthError,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        } else {
                            val (syncIcon, syncLabel, syncTint) = when (syncState) {
                                SyncBadgeState.SYNCING -> Triple(Icons.Rounded.CloudQueue, strings.syncing, BerryPrimary)
                                SyncBadgeState.SYNCED -> Triple(Icons.Rounded.CloudDone, strings.cloudSynced, MintDark)
                                SyncBadgeState.ERROR -> Triple(Icons.Rounded.CloudOff, strings.syncFailed, MaterialTheme.colorScheme.error)
                                SyncBadgeState.OFFLINE -> Triple(Icons.Rounded.CloudQueue, strings.offlineReady, MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(BerryPrimary.copy(alpha = 0.10f), Color.Transparent)
                                        )
                                    )
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    AvatarMascotView(config = playerData.avatar, size = 48.dp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = playerData.avatar.displayName.ifBlank { authUser.displayName },
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Icon(
                                                imageVector = syncIcon,
                                                contentDescription = null,
                                                tint = syncTint,
                                                modifier = Modifier.size(15.dp),
                                            )
                                            Text(
                                                text = syncLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = syncTint,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = onSyncNow,
                                        enabled = syncState != SyncBadgeState.SYNCING,
                                        modifier = Modifier.testTag("leaderboard_sync_button"),
                                    ) {
                                        if (syncState == SyncBadgeState.SYNCING) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(20.dp),
                                                strokeWidth = 2.dp,
                                            )
                                        } else {
                                            Icon(
                                                Icons.Rounded.Refresh,
                                                contentDescription = strings.syncNow,
                                                tint = MaterialTheme.colorScheme.primary,
                                            )
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                ) {
                                    OutlinedButton(
                                        onClick = onSignOut,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("leaderboard_sign_out_button"),
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Rounded.Logout,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.size(6.dp))
                                        Text(strings.signOut)
                                    }
                                }
                            }
                        }
                    }
                }

                // Segmented Global / Local Tabs
                item(key = "leaderboard_tabs") {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            TabPill(
                                label = strings.tabGlobal,
                                icon = Icons.Rounded.Public,
                                selected = selectedTab == 0,
                                onClick = { selectedTab = 0 },
                                tag = "leaderboard_tab_global",
                                modifier = Modifier.widthIn(min = 104.dp),
                            )
                            TabPill(
                                label = strings.weeklyTab,
                                icon = Icons.Rounded.WorkspacePremium,
                                selected = selectedTab == 1,
                                onClick = { selectedTab = 1 },
                                tag = "leaderboard_tab_weekly",
                                modifier = Modifier.widthIn(min = 114.dp),
                            )
                            TabPill(
                                label = strings.timeAttackTab,
                                icon = Icons.Rounded.Timer,
                                selected = selectedTab == 2,
                                onClick = { selectedTab = 2 },
                                tag = "leaderboard_tab_time_attack",
                                modifier = Modifier.widthIn(min = 122.dp),
                            )
                            TabPill(
                                label = strings.tabLocal,
                                icon = Icons.Rounded.Leaderboard,
                                selected = selectedTab == 3,
                                onClick = { selectedTab = 3 },
                                tag = "leaderboard_tab_local",
                                modifier = Modifier.widthIn(min = 96.dp),
                            )
                        }
                    }
                }

                if (selectedTab == 1) {
                    item(key = "weekly_reset_note") {
                        Text(
                            text = "${strings.weeklyTab} (${GameContent.currentWeekKey()}) • ${strings.weeklyResetNote}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp),
                        )
                    }
                }

                if (selectedTab in 0..2) {
                    val activeCloudState = when (selectedTab) {
                        1 -> weeklyLeaderboard
                        2 -> timeAttackLeaderboard
                        else -> globalLeaderboard
                    }
                    val isWeeklyTab = selectedTab == 1
                    val isTimeAttackTab = selectedTab == 2
                    if (authUser == null) {
                        item(key = "global_signin_prompt") {
                            EmptyStatusCard(
                                icon = if (isTimeAttackTab) Icons.Rounded.Timer else Icons.Rounded.Public,
                                message = strings.globalSignInPrompt,
                                action = {
                                    GoogleSignInButton(
                                        label = strings.signInWithGoogle,
                                        onAuthSuccess = onAuthSuccess,
                                        onAuthError = onAuthError,
                                    )
                                },
                            )
                        }
                    } else {
                        when (activeCloudState) {
                            is CloudUiState.Idle,
                            is CloudUiState.Loading,
                            -> {
                                item(key = "global_loading") {
                                    Surface(
                                        shape = RoundedCornerShape(22.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(36.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            CircularProgressIndicator(color = BerryPrimary)
                                        }
                                    }
                                }
                            }

                            is CloudUiState.Error -> {
                                item(key = "global_error") {
                                    EmptyStatusCard(
                                        icon = Icons.Rounded.CloudOff,
                                        message = strings.globalError,
                                        action = {
                                            Button(
                                                onClick = onRetryGlobal,
                                                shape = RoundedCornerShape(16.dp),
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("leaderboard_retry_button"),
                                            ) {
                                                Text(strings.retry)
                                            }
                                        },
                                    )
                                }
                            }

                            is CloudUiState.Success -> {
                                val entries = activeCloudState.data
                                if (entries.isEmpty()) {
                                    item(key = "global_empty") {
                                        EmptyStatusCard(
                                            icon = if (isTimeAttackTab) Icons.Rounded.Timer else Icons.Rounded.Leaderboard,
                                            message = strings.globalEmpty,
                                        )
                                    }
                                } else {
                                    itemsIndexed(
                                        items = entries,
                                        key = { _, item -> "${selectedTab}_${item.userId.ifBlank { item.id }}" },
                                    ) { index, entry ->
                                        val isMe = entry.userId == authUser.uid
                                        GlobalRankRow(
                                            rank = index + 1,
                                            entry = entry,
                                            isCurrentUser = isMe,
                                            isTimeAttack = isTimeAttackTab,
                                            isWeekly = isWeeklyTab,
                                            strings = strings,
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    item(key = "local_header") {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = strings.rankingLocalTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(horizontal = 4.dp),
                        )
                    }

                    if (playerData.localScores.isEmpty()) {
                        item(key = "empty_scores") {
                            EmptyStatusCard(
                                icon = Icons.Rounded.Leaderboard,
                                message = strings.rankingEmpty,
                            )
                        }
                    } else {
                        itemsIndexed(playerData.localScores) { index, entry ->
                            val rankColor = when (index) {
                                0 -> SugarGold
                                1 -> Color(0xFFB8C4D4)
                                2 -> Color(0xFFD98850)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                            val lvlLabel = when (entry.levelNumber) {
                                GameContent.endlessLevel.number -> strings.endlessMode
                                GameContent.timeAttackLevel.number -> strings.timeAttackMode
                                else -> "${strings.levelLabel} ${entry.levelNumber}"
                            }
                            Surface(
                                shape = RoundedCornerShape(20.dp),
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
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(rankColor),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = "#${index + 1}",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = if (index == 0) Color(0xFF4D2E00) else MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            entry.playerName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Text(
                                                lvlLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            if (entry.stars > 0) StarRow(stars = entry.stars, starSize = 13.dp)
                                        }
                                    }
                                    Text(
                                        text = "${entry.score}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = if (index == 0) SugarGoldDark else BerryPrimary,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) BerryPrimary else Color.Transparent,
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(tag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.size(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun GlobalRankRow(
    rank: Int,
    entry: CloudLeaderboardEntry,
    isCurrentUser: Boolean,
    isTimeAttack: Boolean = false,
    isWeekly: Boolean = false,
    strings: AppStrings,
) {
    val rankColor = when (rank) {
        1 -> SugarGold
        2 -> Color(0xFFB8C4D4)
        3 -> Color(0xFFD98850)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val borderMod = if (isCurrentUser) {
        Modifier.border(2.dp, BerryPrimary, RoundedCornerShape(20.dp))
    } else Modifier

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = if (rank <= 3 || isCurrentUser) 6.dp else 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .then(borderMod),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(rankColor),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "#$rank",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (rank == 1) Color(0xFF4D2E00) else MaterialTheme.colorScheme.onSurface,
                )
            }
            AvatarMascotView(
                config = AvatarConfig(
                    displayName = entry.displayName,
                    hat = entry.safeHat(),
                    frame = entry.safeFrame(),
                    aura = entry.safeAura(),
                ),
                size = 42.dp,
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = entry.displayName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (isCurrentUser) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(BerryPrimary.copy(alpha = 0.16f))
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = strings.youBadge,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = BerryPrimary,
                            )
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (isTimeAttack) {
                        Text(
                            text = strings.timeAttackMode,
                            style = MaterialTheme.typography.labelSmall,
                            color = SugarGoldDark,
                        )
                    } else if (isWeekly) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            if (rank <= 3) {
                                Icon(
                                    Icons.Rounded.WorkspacePremium,
                                    contentDescription = null,
                                    tint = SugarGoldDark,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                            Text(
                                text = strings.weeklyTab,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (rank <= 3) SugarGoldDark else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    } else {
                        Text(
                            text = "${strings.levelLabel} ${entry.highestLevel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = SugarGoldDark,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = "${entry.totalStars}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
            Text(
                text = "${entry.bestScore}",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = if (rank == 1) SugarGoldDark else BerryPrimary,
            )
        }
    }
}

@Composable
private fun EmptyStatusCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    message: String,
    action: (@Composable () -> Unit)? = null,
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = BerryPrimary.copy(alpha = 0.65f),
                modifier = Modifier.size(46.dp),
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            if (action != null) {
                action()
            }
        }
    }
}
