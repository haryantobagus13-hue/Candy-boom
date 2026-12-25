package com.example.model

enum class ScreenRoute {
    MENU,
    LEVEL_MAP,
    GAME,
    SHOP,
    AVATAR,
    ACHIEVEMENTS,
    EVENT,
    LEADERBOARD,
    LUCKY_SPIN,
}

enum class AppLanguage(val code: String, val label: String) {
    INDONESIAN("id", "Bahasa Indonesia"),
    ENGLISH("en", "English"),
}

enum class CandyColor(val id: Int) {
    RED(0),
    BLUE(1),
    GREEN(2),
    YELLOW(3),
    PURPLE(4),
    ORANGE(5),
}

enum class SpecialType {
    NONE,
    STRIPED_H,
    STRIPED_V,
    WRAPPED,
    RAINBOW,
}

data class CandyCell(
    val id: Long,
    val color: CandyColor,
    val special: SpecialType = SpecialType.NONE,
    val jellyLayers: Int = 0, // 0, 1, or 2
    val hasChocolate: Boolean = false,
    val iceLayers: Int = 0, // 0, 1, or 2 — blocks swapping until thawed
    val isLocked: Boolean = false, // golden chain lock — match in place to unlock
    val bombMovesLeft: Int? = null, // ticking candy bomb countdown
)

enum class LevelDifficulty {
    EASY,
    MEDIUM,
    HARD,
    MASTER,
}

enum class ObjectiveType {
    SCORE,
    JELLY,
    COLLECT_COLOR,
    CHOCOLATE,
    ICE,
    LOCK,
    BOSS,
}

data class LevelObjective(
    val type: ObjectiveType,
    val target: Int,
    val color: CandyColor? = null,
)

data class LevelConfig(
    val number: Int,
    val nameId: String,
    val nameEn: String,
    val difficulty: LevelDifficulty,
    val moves: Int,
    val starThresholds: Triple<Int, Int, Int>,
    val objectives: List<LevelObjective>,
    val jellyCells: Set<Pair<Int, Int>> = emptySet(),
    val doubleJellyCells: Set<Pair<Int, Int>> = emptySet(),
    val chocolateCells: Set<Pair<Int, Int>> = emptySet(),
    val iceCells: Set<Pair<Int, Int>> = emptySet(),
    val doubleIceCells: Set<Pair<Int, Int>> = emptySet(),
    val lockedCells: Set<Pair<Int, Int>> = emptySet(),
    val bombCells: Map<Pair<Int, Int>, Int> = emptyMap(),
    val isBoss: Boolean = false,
    val bossNameId: String = "",
    val bossNameEn: String = "",
    val bossMaxHp: Int = 0,
    val coinReward: Int = 60,
    val colorCount: Int = 5,
    val isEndless: Boolean = false,
    val isTimeAttack: Boolean = false,
    val timeAttackSeconds: Int = 60,
)

enum class BoardTheme(
    val id: String,
    val titleId: String,
    val titleEn: String,
    val costCoins: Int,
    val frameTop: Long,
    val frameMid: Long,
    val frameBottom: Long,
    val trayLight: Long,
    val trayDark: Long,
    val tileLightA: Long,
    val tileLightB: Long,
    val tileDarkA: Long,
    val tileDarkB: Long,
    val bgLightA: Long,
    val bgLightB: Long,
    val bgLightC: Long,
    val bgDarkA: Long,
    val bgDarkB: Long,
    val bgDarkC: Long,
) {
    CLASSIC(
        id = "CLASSIC",
        titleId = "Kerajaan Berry",
        titleEn = "Berry Kingdom",
        costCoins = 0,
        frameTop = 0xFFD16EFFL, frameMid = 0xFF7B21B5L, frameBottom = 0xFF4B146BL,
        trayLight = 0xFFFBE9FFL, trayDark = 0xFF1F0F3DL,
        tileLightA = 0xB8FFFFFFL, tileLightB = 0xCCEBD2FAL,
        tileDarkA = 0xFF28154FL, tileDarkB = 0xFF321B61L,
        bgLightA = 0xFFFFD6ECL, bgLightB = 0xFFE8F2FFL, bgLightC = 0xFFFBE4FFL,
        bgDarkA = 0xFF160830L, bgDarkB = 0xFF271052L, bgDarkC = 0xFF120629L,
    ),
    MATCHA_FOREST(
        id = "MATCHA_FOREST",
        titleId = "Hutan Matcha",
        titleEn = "Matcha Forest",
        costCoins = 300,
        frameTop = 0xFF66D98CL, frameMid = 0xFF1E8E4FL, frameBottom = 0xFF0E4D2AL,
        trayLight = 0xFFECFFF0L, trayDark = 0xFF0E2918L,
        tileLightA = 0xCCFFFFFFL, tileLightB = 0xCCCEF5D8L,
        tileDarkA = 0xFF153B24L, tileDarkB = 0xFF1C4A2EL,
        bgLightA = 0xFFD6FFE1L, bgLightB = 0xFFEFFFD6L, bgLightC = 0xFFC5F5D4L,
        bgDarkA = 0xFF082114L, bgDarkB = 0xFF103823L, bgDarkC = 0xFF061A10L,
    ),
    TROPICAL_BEACH(
        id = "TROPICAL_BEACH",
        titleId = "Pantai Tropis",
        titleEn = "Tropical Beach",
        costCoins = 450,
        frameTop = 0xFF42E0F5L, frameMid = 0xFF0096C7L, frameBottom = 0xFF025A7AL,
        trayLight = 0xFFE8FBFFL, trayDark = 0xFF0B2536L,
        tileLightA = 0xCCFFFFFFL, tileLightB = 0xCCC9F4FFL,
        tileDarkA = 0xFF12364FL, tileDarkB = 0xFF174563L,
        bgLightA = 0xFFC6F6FFL, bgLightB = 0xFFFFF4D6L, bgLightC = 0xFFFFD8C2L,
        bgDarkA = 0xFF071E2EL, bgDarkB = 0xFF0F354DL, bgDarkC = 0xFF0A2433L,
    ),
    NEON_CASTLE(
        id = "NEON_CASTLE",
        titleId = "Kastil Neon",
        titleEn = "Neon Castle",
        costCoins = 600,
        frameTop = 0xFF00F0FFL, frameMid = 0xFF7B2FF7L, frameBottom = 0xFFFF00AAL,
        trayLight = 0xFF1A1038L, trayDark = 0xFF0E0821L,
        tileLightA = 0xFF281952L, tileLightB = 0xFF332069L,
        tileDarkA = 0xFF1B103DL, tileDarkB = 0xFF241650L,
        bgLightA = 0xFF21094EL, bgLightB = 0xFF3D0C6EL, bgLightC = 0xFF0F2C59L,
        bgDarkA = 0xFF0E0324L, bgDarkB = 0xFF210642L, bgDarkC = 0xFF071B36L,
    ),
    ROYAL_GOLD(
        id = "ROYAL_GOLD",
        titleId = "Istana Emas",
        titleEn = "Royal Gold",
        costCoins = 900,
        frameTop = 0xFFFFE57FL, frameMid = 0xFFD99000L, frameBottom = 0xFF7A4500L,
        trayLight = 0xFFFFF9E8L, trayDark = 0xFF2B1C08L,
        tileLightA = 0xDDFFFFFFL, tileLightB = 0xCCFFEAB3L,
        tileDarkA = 0xFF3D280CL, tileDarkB = 0xFF4C3210L,
        bgLightA = 0xFFFFF0C2L, bgLightB = 0xFFFFE0E8L, bgLightC = 0xFFFFE5A3L,
        bgDarkA = 0xFF261705L, bgDarkB = 0xFF3D2508L, bgDarkC = 0xFF1C1104L,
    ),
}

enum class BoosterType {
    HAMMER,
    BOMB,
    EXTRA_MOVES,
    SHUFFLE,
}

data class ShopItem(
    val id: String,
    val titleId: String,
    val titleEn: String,
    val descId: String,
    val descEn: String,
    val costCoins: Int,
    val grantsHammer: Int = 0,
    val grantsBomb: Int = 0,
    val grantsExtraMoves: Int = 0,
    val grantsShuffle: Int = 0,
    val badgeId: String? = null,
    val badgeEn: String? = null,
)

enum class AchievementMetric {
    TOTAL_POPS,
    MAX_COMBO,
    TOTAL_STARS,
    LEVELS_CLEARED,
    SPECIALS_CREATED,
    BOOSTERS_USED,
    COINS_EARNED,
    HIGH_SCORE,
    AVATAR_CUSTOMIZED,
    DAILY_CLAIMED,
}

data class AchievementDef(
    val id: String,
    val titleId: String,
    val titleEn: String,
    val descId: String,
    val descEn: String,
    val metric: AchievementMetric,
    val target: Int,
    val rewardCoins: Int,
)

enum class AvatarHat(val labelId: String, val labelEn: String) {
    NONE("Tanpa Topi", "No Hat"),
    CROWN("Mahkota Emas", "Golden Crown"),
    CHEF("Topi Koki", "Chef Hat"),
    WIZARD("Topi Sihir", "Wizard Hat"),
    PARTY("Topi Pesta", "Party Cone"),
}

enum class AvatarAccessory(val labelId: String, val labelEn: String) {
    NONE("Tanpa Aksesori", "None"),
    STAR_SHADES("Kacamata Bintang", "Star Shades"),
    HEART_GLASSES("Kacamata Hati", "Heart Glasses"),
    BOWTIE("Dasi Kupu-kupu", "Bowtie"),
}

enum class AvatarFrame(val labelId: String, val labelEn: String) {
    CLASSIC("Klasik Berry", "Classic Berry"),
    GOLD("Emas Berkilau", "Glossy Gold"),
    RAINBOW("Prisma Pelangi", "Rainbow Prism"),
    FROST("Kristal Salju", "Frost Crystal"),
}

enum class AvatarAura(val labelId: String, val labelEn: String) {
    PINK("Merah Muda", "Berry Pink"),
    MINT("Mint Segar", "Fresh Mint"),
    GOLD("Sinar Emas", "Golden Glow"),
    COSMIC("Galaksi Ungu", "Cosmic Violet"),
}

data class AvatarConfig(
    val displayName: String = "Pemain",
    val hat: AvatarHat = AvatarHat.CROWN,
    val accessory: AvatarAccessory = AvatarAccessory.NONE,
    val frame: AvatarFrame = AvatarFrame.CLASSIC,
    val aura: AvatarAura = AvatarAura.PINK,
)

data class LeaderboardEntry(
    val levelNumber: Int,
    val score: Int,
    val stars: Int,
    val playerName: String,
    val timestampMillis: Long,
)

data class EventTierDef(
    val id: String,
    val titleId: String,
    val titleEn: String,
    val starsNeeded: Int,
    val rewardCoins: Int,
    val rewardHammer: Int = 0,
    val rewardBomb: Int = 0,
)

data class SpinReward(
    val id: String,
    val labelId: String,
    val labelEn: String,
    val coins: Int = 0,
    val hammers: Int = 0,
    val bombs: Int = 0,
    val extraMoves: Int = 0,
    val shuffles: Int = 0,
    val colorArgb: Long,
)

enum class DailyQuestMetric {
    POPS_TODAY,
    WINS_TODAY,
    COMBO_TODAY,
}

data class DailyQuestDef(
    val id: String,
    val titleId: String,
    val titleEn: String,
    val metric: DailyQuestMetric,
    val target: Int,
    val rewardCoins: Int,
    val rewardHammer: Int = 0,
)

data class LoginRewardDef(
    val day: Int,
    val coins: Int,
    val hammers: Int = 0,
    val bombs: Int = 0,
    val extraMoves: Int = 0,
    val shuffles: Int = 0,
)

data class PlayerData(
    val coins: Int = 250,
    val totalCoinsEarned: Int = 250,
    val highestUnlockedLevel: Int = 1,
    val levelStars: Map<Int, Int> = emptyMap(),
    val levelBestScores: Map<Int, Int> = emptyMap(),
    val hammers: Int = 3,
    val bombs: Int = 2,
    val extraMovesBoosters: Int = 2,
    val shuffles: Int = 3,
    val totalPops: Int = 0,
    val maxCombo: Int = 0,
    val specialsCreated: Int = 0,
    val boostersUsed: Int = 0,
    val avatarCustomized: Boolean = false,
    val dailyBonusClaims: Int = 0,
    val lastDailyBonusDay: Long = 0L,
    val lastSpinDay: Long = 0L,
    val loginStreakDay: Int = 0,
    val lastLoginClaimDay: Long = 0L,
    val starChestsClaimed: Int = 0,
    val timeAttackBestScore: Int = 0,
    val weeklyScore: Int = 0,
    val weeklyKey: String = "",
    val selectedTheme: BoardTheme = BoardTheme.CLASSIC,
    val unlockedThemes: Set<String> = setOf(BoardTheme.CLASSIC.name),
    val seenTutorials: Set<String> = emptySet(),
    val winStreak: Int = 0,
    val bestWinStreak: Int = 0,
    val dailyQuestDay: Long = 0L,
    val dailyPopsToday: Int = 0,
    val dailyWinsToday: Int = 0,
    val dailyMaxComboToday: Int = 0,
    val claimedDailyQuests: Set<String> = emptySet(),
    val claimedAchievements: Set<String> = emptySet(),
    val claimedEventTiers: Set<String> = emptySet(),
    val localScores: List<LeaderboardEntry> = emptyList(),
    val avatar: AvatarConfig = AvatarConfig(),
    val darkMode: Boolean = false,
    val language: AppLanguage = AppLanguage.INDONESIAN,
    val musicEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val notificationsEnabled: Boolean = false,
) {
    val totalStars: Int get() = levelStars.values.sum()
    val levelsCleared: Int get() = levelStars.count { it.value > 0 }
    val bestScore: Int get() = levelBestScores.values.maxOrNull() ?: 0
    val nextStarChestTarget: Int get() = (starChestsClaimed + 1) * 20
    val isStarChestReady: Boolean get() = totalStars >= nextStarChestTarget
    val starsInCurrentChest: Int get() = (totalStars - starChestsClaimed * 20).coerceIn(0, 20)
}

enum class ParticleShape {
    CIRCLE,
    STAR,
    ICE_SHARD,
    CHAIN_LINK,
    CHOCO_CRUMB,
}

// Visual FX models rendered on top of the 3D board canvas
data class BurstParticle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val colorArgb: Long,
    val radius: Float,
    val life: Float, // 1f -> 0f
    val isStar: Boolean = false,
    val shape: ParticleShape = if (isStar) ParticleShape.STAR else ParticleShape.CIRCLE,
    val rotation: Float = 0f,
    val spin: Float = 0f,
    val gravityScale: Float = 1f,
)

data class LaserBeam(
    val isHorizontal: Boolean,
    val rowOrCol: Int,
    val colorArgb: Long,
    val life: Float,
)

data class LightningArc(
    val fromRow: Int,
    val fromCol: Int,
    val toRow: Int,
    val toCol: Int,
    val colorArgb: Long,
    val life: Float,
)

data class ShockwaveRing(
    val row: Float,
    val col: Float,
    val colorArgb: Long,
    val progress: Float, // 0f -> 1f
)

data class FloatingScorePopup(
    val id: Long,
    val row: Float,
    val col: Float,
    val text: String,
    val colorArgb: Long,
    val progress: Float, // 0f -> 1f
    val scale: Float = 1f,
)

data class SwapAnimState(
    val r1: Int,
    val c1: Int,
    val r2: Int,
    val c2: Int,
    val progress: Float, // 0f -> 1f (may slightly overshoot or rubber-band)
    val reversing: Boolean = false,
)

enum class GameStatus {
    PLAYING,
    PAUSED,
    OUT_OF_MOVES,
    VICTORY,
    DEFEAT,
}
