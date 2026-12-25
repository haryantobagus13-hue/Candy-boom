package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.localization.AppStrings
import com.example.model.AppLanguage
import com.example.model.AvatarAccessory
import com.example.model.AvatarAura
import com.example.model.AvatarConfig
import com.example.model.AvatarFrame
import com.example.model.AvatarHat
import com.example.model.PlayerData
import com.example.ui.components.AvatarMascotView
import com.example.ui.components.GlossyCandyButton

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AvatarScreen(
    playerData: PlayerData,
    strings: AppStrings,
    onBack: () -> Unit,
    onSaveAvatar: (AvatarConfig) -> Unit,
) {
    var draft by remember(playerData.avatar) { mutableStateOf(playerData.avatar) }
    val isId = playerData.language == AppLanguage.INDONESIAN

    val bgBrush = if (playerData.darkMode) {
        Brush.verticalGradient(listOf(Color(0xFF1A0A3A), Color(0xFF2F145E)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFFFDEF1), Color(0xFFEDE2FF)))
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
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("avatar_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.back, tint = MaterialTheme.colorScheme.onBackground)
                }
                Text(strings.avatar, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 560.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Live 3D Mascot Preview Pedestal
                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 22.dp, horizontal = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        AvatarMascotView(config = draft, size = 148.dp)
                        OutlinedTextField(
                            value = draft.displayName,
                            onValueChange = { draft = draft.copy(displayName = it.take(18)) },
                            label = { Text(strings.playerName) },
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("avatar_name_input"),
                        )
                    }
                }

                // Hat selector
                OptionCard(title = strings.hatSection) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        AvatarHat.entries.forEach { hat ->
                            FilterChip(
                                selected = draft.hat == hat,
                                onClick = { draft = draft.copy(hat = hat) },
                                label = { Text(if (isId) hat.labelId else hat.labelEn) },
                                modifier = Modifier.testTag("avatar_hat_${hat.name}"),
                            )
                        }
                    }
                }

                // Accessory selector
                OptionCard(title = strings.accessorySection) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        AvatarAccessory.entries.forEach { acc ->
                            FilterChip(
                                selected = draft.accessory == acc,
                                onClick = { draft = draft.copy(accessory = acc) },
                                label = { Text(if (isId) acc.labelId else acc.labelEn) },
                                modifier = Modifier.testTag("avatar_acc_${acc.name}"),
                            )
                        }
                    }
                }

                // Frame selector
                OptionCard(title = strings.frameSection) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        AvatarFrame.entries.forEach { fr ->
                            FilterChip(
                                selected = draft.frame == fr,
                                onClick = { draft = draft.copy(frame = fr) },
                                label = { Text(if (isId) fr.labelId else fr.labelEn) },
                                modifier = Modifier.testTag("avatar_frame_${fr.name}"),
                            )
                        }
                    }
                }

                // Aura selector
                OptionCard(title = strings.auraSection) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        AvatarAura.entries.forEach { aura ->
                            FilterChip(
                                selected = draft.aura == aura,
                                onClick = { draft = draft.copy(aura = aura) },
                                label = { Text(if (isId) aura.labelId else aura.labelEn) },
                                modifier = Modifier.testTag("avatar_aura_${aura.name}"),
                            )
                        }
                    }
                }

                GlossyCandyButton(
                    text = strings.saveAvatar,
                    icon = Icons.Rounded.Check,
                    topColor = Color(0xFF42E67C),
                    bottomColor = Color(0xFF0FA84A),
                    bevelColor = Color(0xFF0A662D),
                    onClick = { onSaveAvatar(draft) },
                    tag = "avatar_save_button",
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun OptionCard(title: String, content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            content()
        }
    }
}
