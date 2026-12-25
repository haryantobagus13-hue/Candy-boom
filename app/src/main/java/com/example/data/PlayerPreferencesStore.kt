package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.AvatarAccessory
import com.example.model.AvatarAura
import com.example.model.AvatarConfig
import com.example.model.AvatarFrame
import com.example.model.AvatarHat
import com.example.model.BoardTheme
import com.example.model.GameContent
import com.example.model.LeaderboardEntry
import com.example.model.PlayerData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.candyDataStore by preferencesDataStore(name = "candy_boom_prefs")

class PlayerPreferencesStore(private val context: Context) {

    private object Keys {
        val COINS = intPreferencesKey("coins")
        val TOTAL_COINS = intPreferencesKey("total_coins_earned")
        val HIGHEST_LEVEL = intPreferencesKey("highest_unlocked_level")
        val LEVEL_STARS = stringPreferencesKey("level_stars_csv")
        val LEVEL_SCORES = stringPreferencesKey("level_scores_csv")
        val HAMMERS = intPreferencesKey("hammers")
        val BOMBS = intPreferencesKey("bombs")
        val EXTRA_MOVES = intPreferencesKey("extra_moves_boosters")
        val SHUFFLES = intPreferencesKey("shuffles")
        val TOTAL_POPS = intPreferencesKey("total_pops")
        val MAX_COMBO = intPreferencesKey("max_combo")
        val SPECIALS_CREATED = intPreferencesKey("specials_created")
        val BOOSTERS_USED = intPreferencesKey("boosters_used")
        val AVATAR_CUSTOMIZED = booleanPreferencesKey("avatar_customized")
        val DAILY_CLAIMS = intPreferencesKey("daily_bonus_claims")
        val LAST_DAILY_DAY = longPreferencesKey("last_daily_bonus_day")
        val LAST_SPIN_DAY = longPreferencesKey("last_spin_day")
        val LOGIN_STREAK_DAY = intPreferencesKey("login_streak_day")
        val LAST_LOGIN_CLAIM_DAY = longPreferencesKey("last_login_claim_day")
        val STAR_CHESTS_CLAIMED = intPreferencesKey("star_chests_claimed")
        val TIME_ATTACK_BEST = intPreferencesKey("time_attack_best_score")
        val WEEKLY_SCORE = intPreferencesKey("weekly_score")
        val WEEKLY_KEY = stringPreferencesKey("weekly_key")
        val SELECTED_THEME = stringPreferencesKey("selected_board_theme")
        val UNLOCKED_THEMES = stringSetPreferencesKey("unlocked_board_themes")
        val SEEN_TUTORIALS = stringSetPreferencesKey("seen_tutorials")
        val WIN_STREAK = intPreferencesKey("win_streak")
        val BEST_WIN_STREAK = intPreferencesKey("best_win_streak")
        val DAILY_QUEST_DAY = longPreferencesKey("daily_quest_day")
        val DAILY_POPS = intPreferencesKey("daily_pops_today")
        val DAILY_WINS = intPreferencesKey("daily_wins_today")
        val DAILY_COMBO = intPreferencesKey("daily_max_combo_today")
        val CLAIMED_DAILY_QUESTS = stringSetPreferencesKey("claimed_daily_quests")
        val CLAIMED_ACHIEVEMENTS = stringSetPreferencesKey("claimed_achievements")
        val CLAIMED_EVENT_TIERS = stringSetPreferencesKey("claimed_event_tiers")
        val LOCAL_SCORES = stringPreferencesKey("local_scores_encoded")
        val AVATAR_NAME = stringPreferencesKey("avatar_name")
        val AVATAR_HAT = stringPreferencesKey("avatar_hat")
        val AVATAR_ACCESSORY = stringPreferencesKey("avatar_accessory")
        val AVATAR_FRAME = stringPreferencesKey("avatar_frame")
        val AVATAR_AURA = stringPreferencesKey("avatar_aura")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val LANGUAGE = stringPreferencesKey("language")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val SFX_ENABLED = booleanPreferencesKey("sfx_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
    }

    val playerData: Flow<PlayerData> = context.candyDataStore.data.map { prefs ->
        val today = System.currentTimeMillis() / 86_400_000L
        val storedQuestDay = prefs[Keys.DAILY_QUEST_DAY] ?: 0L
        val isSameQuestDay = storedQuestDay == today
        val currentWeek = GameContent.currentWeekKey()
        val storedWeek = prefs[Keys.WEEKLY_KEY].orEmpty()
        val isSameWeek = storedWeek == currentWeek
        PlayerData(
            coins = prefs[Keys.COINS] ?: 250,
            totalCoinsEarned = prefs[Keys.TOTAL_COINS] ?: 250,
            highestUnlockedLevel = prefs[Keys.HIGHEST_LEVEL] ?: 1,
            levelStars = decodeIntMap(prefs[Keys.LEVEL_STARS]),
            levelBestScores = decodeIntMap(prefs[Keys.LEVEL_SCORES]),
            hammers = prefs[Keys.HAMMERS] ?: 3,
            bombs = prefs[Keys.BOMBS] ?: 2,
            extraMovesBoosters = prefs[Keys.EXTRA_MOVES] ?: 2,
            shuffles = prefs[Keys.SHUFFLES] ?: 3,
            totalPops = prefs[Keys.TOTAL_POPS] ?: 0,
            maxCombo = prefs[Keys.MAX_COMBO] ?: 0,
            specialsCreated = prefs[Keys.SPECIALS_CREATED] ?: 0,
            boostersUsed = prefs[Keys.BOOSTERS_USED] ?: 0,
            avatarCustomized = prefs[Keys.AVATAR_CUSTOMIZED] ?: false,
            dailyBonusClaims = prefs[Keys.DAILY_CLAIMS] ?: 0,
            lastDailyBonusDay = prefs[Keys.LAST_DAILY_DAY] ?: 0L,
            lastSpinDay = prefs[Keys.LAST_SPIN_DAY] ?: 0L,
            loginStreakDay = prefs[Keys.LOGIN_STREAK_DAY] ?: 0,
            lastLoginClaimDay = prefs[Keys.LAST_LOGIN_CLAIM_DAY] ?: 0L,
            starChestsClaimed = prefs[Keys.STAR_CHESTS_CLAIMED] ?: 0,
            timeAttackBestScore = prefs[Keys.TIME_ATTACK_BEST] ?: 0,
            weeklyScore = if (isSameWeek) (prefs[Keys.WEEKLY_SCORE] ?: 0) else 0,
            weeklyKey = currentWeek,
            selectedTheme = enumSafe(prefs[Keys.SELECTED_THEME], BoardTheme.CLASSIC),
            unlockedThemes = (prefs[Keys.UNLOCKED_THEMES] ?: emptySet()) + BoardTheme.CLASSIC.name,
            seenTutorials = prefs[Keys.SEEN_TUTORIALS] ?: emptySet(),
            winStreak = prefs[Keys.WIN_STREAK] ?: 0,
            bestWinStreak = prefs[Keys.BEST_WIN_STREAK] ?: 0,
            dailyQuestDay = today,
            dailyPopsToday = if (isSameQuestDay) (prefs[Keys.DAILY_POPS] ?: 0) else 0,
            dailyWinsToday = if (isSameQuestDay) (prefs[Keys.DAILY_WINS] ?: 0) else 0,
            dailyMaxComboToday = if (isSameQuestDay) (prefs[Keys.DAILY_COMBO] ?: 0) else 0,
            claimedDailyQuests = if (isSameQuestDay) (prefs[Keys.CLAIMED_DAILY_QUESTS] ?: emptySet()) else emptySet(),
            claimedAchievements = prefs[Keys.CLAIMED_ACHIEVEMENTS] ?: emptySet(),
            claimedEventTiers = prefs[Keys.CLAIMED_EVENT_TIERS] ?: emptySet(),
            localScores = decodeLeaderboard(prefs[Keys.LOCAL_SCORES]),
            avatar = AvatarConfig(
                displayName = prefs[Keys.AVATAR_NAME]?.takeIf { it.isNotBlank() } ?: "Pemain",
                hat = enumSafe(prefs[Keys.AVATAR_HAT], AvatarHat.CROWN),
                accessory = enumSafe(prefs[Keys.AVATAR_ACCESSORY], AvatarAccessory.NONE),
                frame = enumSafe(prefs[Keys.AVATAR_FRAME], AvatarFrame.CLASSIC),
                aura = enumSafe(prefs[Keys.AVATAR_AURA], AvatarAura.PINK),
            ),
            darkMode = prefs[Keys.DARK_MODE] ?: false,
            language = enumSafe(prefs[Keys.LANGUAGE], AppLanguage.INDONESIAN),
            musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
            sfxEnabled = prefs[Keys.SFX_ENABLED] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: false,
        )
    }

    suspend fun save(data: PlayerData) {
        context.candyDataStore.edit { prefs ->
            prefs[Keys.COINS] = data.coins
            prefs[Keys.TOTAL_COINS] = data.totalCoinsEarned
            prefs[Keys.HIGHEST_LEVEL] = data.highestUnlockedLevel
            prefs[Keys.LEVEL_STARS] = encodeIntMap(data.levelStars)
            prefs[Keys.LEVEL_SCORES] = encodeIntMap(data.levelBestScores)
            prefs[Keys.HAMMERS] = data.hammers
            prefs[Keys.BOMBS] = data.bombs
            prefs[Keys.EXTRA_MOVES] = data.extraMovesBoosters
            prefs[Keys.SHUFFLES] = data.shuffles
            prefs[Keys.TOTAL_POPS] = data.totalPops
            prefs[Keys.MAX_COMBO] = data.maxCombo
            prefs[Keys.SPECIALS_CREATED] = data.specialsCreated
            prefs[Keys.BOOSTERS_USED] = data.boostersUsed
            prefs[Keys.AVATAR_CUSTOMIZED] = data.avatarCustomized
            prefs[Keys.DAILY_CLAIMS] = data.dailyBonusClaims
            prefs[Keys.LAST_DAILY_DAY] = data.lastDailyBonusDay
            prefs[Keys.LAST_SPIN_DAY] = data.lastSpinDay
            prefs[Keys.LOGIN_STREAK_DAY] = data.loginStreakDay
            prefs[Keys.LAST_LOGIN_CLAIM_DAY] = data.lastLoginClaimDay
            prefs[Keys.STAR_CHESTS_CLAIMED] = data.starChestsClaimed
            prefs[Keys.TIME_ATTACK_BEST] = data.timeAttackBestScore
            prefs[Keys.WEEKLY_SCORE] = data.weeklyScore
            prefs[Keys.WEEKLY_KEY] = data.weeklyKey.ifBlank { GameContent.currentWeekKey() }
            prefs[Keys.SELECTED_THEME] = data.selectedTheme.name
            prefs[Keys.UNLOCKED_THEMES] = data.unlockedThemes + BoardTheme.CLASSIC.name
            prefs[Keys.SEEN_TUTORIALS] = data.seenTutorials
            prefs[Keys.WIN_STREAK] = data.winStreak
            prefs[Keys.BEST_WIN_STREAK] = data.bestWinStreak
            prefs[Keys.DAILY_QUEST_DAY] = data.dailyQuestDay
            prefs[Keys.DAILY_POPS] = data.dailyPopsToday
            prefs[Keys.DAILY_WINS] = data.dailyWinsToday
            prefs[Keys.DAILY_COMBO] = data.dailyMaxComboToday
            prefs[Keys.CLAIMED_DAILY_QUESTS] = data.claimedDailyQuests
            prefs[Keys.CLAIMED_ACHIEVEMENTS] = data.claimedAchievements
            prefs[Keys.CLAIMED_EVENT_TIERS] = data.claimedEventTiers
            prefs[Keys.LOCAL_SCORES] = encodeLeaderboard(data.localScores.take(25))
            prefs[Keys.AVATAR_NAME] = data.avatar.displayName
            prefs[Keys.AVATAR_HAT] = data.avatar.hat.name
            prefs[Keys.AVATAR_ACCESSORY] = data.avatar.accessory.name
            prefs[Keys.AVATAR_FRAME] = data.avatar.frame.name
            prefs[Keys.AVATAR_AURA] = data.avatar.aura.name
            prefs[Keys.DARK_MODE] = data.darkMode
            prefs[Keys.LANGUAGE] = data.language.name
            prefs[Keys.MUSIC_ENABLED] = data.musicEnabled
            prefs[Keys.SFX_ENABLED] = data.sfxEnabled
            prefs[Keys.HAPTICS_ENABLED] = data.hapticsEnabled
            prefs[Keys.NOTIFICATIONS_ENABLED] = data.notificationsEnabled
        }
    }

    private fun encodeIntMap(map: Map<Int, Int>): String =
        map.entries.joinToString(",") { "${it.key}:${it.value}" }

    private fun decodeIntMap(raw: String?): Map<Int, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return raw.split(",").mapNotNull { part ->
            val pieces = part.split(":")
            if (pieces.size == 2) {
                val k = pieces[0].toIntOrNull()
                val v = pieces[1].toIntOrNull()
                if (k != null && v != null) k to v else null
            } else null
        }.toMap()
    }

    private fun encodeLeaderboard(entries: List<LeaderboardEntry>): String =
        entries.joinToString(";") { e ->
            val cleanName = e.playerName.replace("|", "").replace(";", "").take(20)
            "${e.levelNumber}|${e.score}|${e.stars}|$cleanName|${e.timestampMillis}"
        }

    private fun decodeLeaderboard(raw: String?): List<LeaderboardEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split(";").mapNotNull { row ->
            val p = row.split("|")
            if (p.size == 5) {
                val lvl = p[0].toIntOrNull() ?: return@mapNotNull null
                val score = p[1].toIntOrNull() ?: return@mapNotNull null
                val stars = p[2].toIntOrNull() ?: 0
                val ts = p[4].toLongOrNull() ?: 0L
                LeaderboardEntry(lvl, score, stars, p[3].ifBlank { "Pemain" }, ts)
            } else null
        }.sortedByDescending { it.score }
    }

    private inline fun <reified T : Enum<T>> enumSafe(raw: String?, default: T): T =
        enumValues<T>().firstOrNull { it.name == raw } ?: default
}
