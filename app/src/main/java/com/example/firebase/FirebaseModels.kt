package com.example.firebase

import androidx.annotation.Keep
import com.example.model.AvatarAccessory
import com.example.model.AvatarAura
import com.example.model.AvatarFrame
import com.example.model.AvatarHat
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class CloudUserProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Pemain",
    val coins: Long = 250L,
    val totalCoinsEarned: Long = 250L,
    val highestUnlockedLevel: Long = 1L,
    val totalStars: Long = 0L,
    val bestScore: Long = 0L,
    val hammers: Long = 3L,
    val bombs: Long = 2L,
    val extraMovesBoosters: Long = 2L,
    val shuffles: Long = 3L,
    val winStreak: Long = 0L,
    val bestWinStreak: Long = 0L,
    val totalPops: Long = 0L,
    val maxCombo: Long = 0L,
    val avatarHat: String = AvatarHat.CROWN.name,
    val avatarAccessory: String = AvatarAccessory.NONE.name,
    val avatarFrame: String = AvatarFrame.CLASSIC.name,
    val avatarAura: String = AvatarAura.PINK.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudLeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Pemain",
    val bestScore: Long = 0L,
    val totalStars: Long = 0L,
    val highestLevel: Long = 1L,
    val avatarHat: String = AvatarHat.CROWN.name,
    val avatarFrame: String = AvatarFrame.CLASSIC.name,
    val avatarAura: String = AvatarAura.PINK.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun safeHat(): AvatarHat =
        enumValues<AvatarHat>().firstOrNull { it.name == avatarHat } ?: AvatarHat.CROWN

    fun safeFrame(): AvatarFrame =
        enumValues<AvatarFrame>().firstOrNull { it.name == avatarFrame } ?: AvatarFrame.CLASSIC

    fun safeAura(): AvatarAura =
        enumValues<AvatarAura>().firstOrNull { it.name == avatarAura } ?: AvatarAura.PINK
}

sealed interface CloudUiState<out T> {
    data object Idle : CloudUiState<Nothing>
    data object Loading : CloudUiState<Nothing>
    data class Success<T>(val data: T) : CloudUiState<T>
    data class Error(val message: String) : CloudUiState<Nothing>
}
