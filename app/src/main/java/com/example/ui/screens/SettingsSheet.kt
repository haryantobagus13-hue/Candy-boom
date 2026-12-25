package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import com.example.firebase.GoogleSignInButton
import com.example.localization.AppStrings
import com.example.model.AppLanguage
import com.example.model.PlayerData
import com.example.notifications.CandyNotificationHelper
import com.example.ui.theme.BerryPrimary
import com.example.ui.theme.MintDark
import com.example.viewmodel.AuthSummary
import com.example.viewmodel.SyncBadgeState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
    playerData: PlayerData,
    strings: AppStrings,
    authUser: AuthSummary?,
    syncState: SyncBadgeState,
    onDismiss: () -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onToggleSfx: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onNotificationsChange: (Boolean) -> Unit,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit,
    onToast: (String) -> Unit,
) {
    val context = LocalContext.current
    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            CandyNotificationHelper.sendWelcomeReminder(context)
            onNotificationsChange(true)
            onToast(strings.notificationSent)
        } else {
            onNotificationsChange(false)
            onToast(strings.notificationDenied)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = strings.settings,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = strings.accountCloud,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (authUser == null) {
                        GoogleSignInButton(
                            label = strings.signInWithGoogle,
                            onAuthSuccess = onAuthSuccess,
                            onAuthError = onAuthError,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        val (syncIcon, syncLabel, syncTint) = when (syncState) {
                            SyncBadgeState.SYNCING -> Triple(Icons.Rounded.CloudQueue, strings.syncing, BerryPrimary)
                            SyncBadgeState.SYNCED -> Triple(Icons.Rounded.CloudDone, strings.cloudSynced, MintDark)
                            SyncBadgeState.ERROR -> Triple(Icons.Rounded.CloudOff, strings.syncFailed, MaterialTheme.colorScheme.error)
                            SyncBadgeState.OFFLINE -> Triple(Icons.Rounded.CloudQueue, strings.offlineReady, MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(syncIcon, contentDescription = null, tint = syncTint, modifier = Modifier.size(20.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = authUser.displayName,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = syncLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = syncTint,
                                )
                            }
                            IconButton(
                                onClick = onSyncNow,
                                modifier = Modifier.testTag("settings_sync_button"),
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = strings.syncNow, tint = MaterialTheme.colorScheme.primary)
                            }
                            OutlinedButton(
                                onClick = onSignOut,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_sign_out_button"),
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = strings.signOut, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            SettingSwitchRow(
                icon = Icons.Rounded.DarkMode,
                title = strings.darkMode,
                checked = playerData.darkMode,
                onCheckedChange = onToggleDarkMode,
                tag = "setting_dark_mode",
            )
            SettingSwitchRow(
                icon = Icons.Rounded.MusicNote,
                title = strings.music,
                checked = playerData.musicEnabled,
                onCheckedChange = onToggleMusic,
                tag = "setting_music",
            )
            SettingSwitchRow(
                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                title = strings.sfx,
                checked = playerData.sfxEnabled,
                onCheckedChange = onToggleSfx,
                tag = "setting_sfx",
            )
            SettingSwitchRow(
                icon = Icons.Rounded.Vibration,
                title = strings.haptics,
                checked = playerData.hapticsEnabled,
                onCheckedChange = onToggleHaptics,
                tag = "setting_haptics",
            )
            SettingSwitchRow(
                icon = Icons.Rounded.NotificationsActive,
                title = strings.notifications,
                subtitle = strings.notificationsDesc,
                checked = playerData.notificationsEnabled,
                onCheckedChange = { enable ->
                    if (enable) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            CandyNotificationHelper.sendWelcomeReminder(context)
                            onNotificationsChange(true)
                            onToast(strings.notificationSent)
                        }
                    } else {
                        onNotificationsChange(false)
                    }
                },
                tag = "setting_notifications",
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(Icons.Rounded.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(strings.language, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AppLanguage.entries.forEach { lang ->
                    FilterChip(
                        selected = playerData.language == lang,
                        onClick = { onLanguageChange(lang) },
                        label = { Text(lang.label) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("setting_lang_${lang.code}"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun SettingSwitchRow(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String,
    subtitle: String? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag),
        )
    }
}
