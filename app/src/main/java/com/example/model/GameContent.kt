package com.example.model

import java.util.Calendar
import java.util.TimeZone
import kotlin.random.Random

object GameContent {
    const val BOARD_SIZE = 8
    const val TOTAL_LEVELS = 1000
    const val LEVELS_PER_WORLD = 100
    const val WORLD_COUNT = TOTAL_LEVELS / LEVELS_PER_WORLD
    const val STARS_PER_CHEST = 20

    val levels: List<LevelConfig> = listOf(
        LevelConfig(
            number = 1,
            nameId = "Taman Stroberi",
            nameEn = "Strawberry Garden",
            difficulty = LevelDifficulty.EASY,
            moves = 18,
            starThresholds = Triple(900, 1800, 3000),
            objectives = listOf(
                LevelObjective(ObjectiveType.SCORE, 900),
                LevelObjective(ObjectiveType.COLLECT_COLOR, 14, CandyColor.RED),
            ),
            coinReward = 60,
            colorCount = 5,
        ),
        LevelConfig(
            number = 2,
            nameId = "Danau Permen Biru",
            nameEn = "Blueberry Lagoon",
            difficulty = LevelDifficulty.EASY,
            moves = 20,
            starThresholds = Triple(1300, 2500, 4200),
            objectives = listOf(
                LevelObjective(ObjectiveType.JELLY, 8),
            ),
            jellyCells = setOf(
                2 to 2, 2 to 3, 2 to 4, 2 to 5,
                3 to 2, 3 to 5, 4 to 2, 4 to 5,
            ),
            coinReward = 70,
            colorCount = 5,
        ),
        LevelConfig(
            number = 3,
            nameId = "Bukit Lemon Berkilau",
            nameEn = "Sparkling Lemon Hill",
            difficulty = LevelDifficulty.EASY,
            moves = 20,
            starThresholds = Triple(1600, 3000, 4800),
            objectives = listOf(
                LevelObjective(ObjectiveType.COLLECT_COLOR, 18, CandyColor.YELLOW),
                LevelObjective(ObjectiveType.COLLECT_COLOR, 16, CandyColor.GREEN),
            ),
            jellyCells = setOf(3 to 3, 3 to 4, 4 to 3, 4 to 4),
            coinReward = 80,
            colorCount = 5,
        ),
        LevelConfig(
            number = 4,
            nameId = "Kastil Jeli Beku",
            nameEn = "Frost Jelly Castle",
            difficulty = LevelDifficulty.MEDIUM,
            moves = 22,
            starThresholds = Triple(2200, 4000, 6200),
            objectives = listOf(
                LevelObjective(ObjectiveType.JELLY, 12),
            ),
            jellyCells = setOf(1 to 3, 1 to 4, 6 to 3, 6 to 4),
            doubleJellyCells = setOf(
                2 to 2, 2 to 5, 3 to 3, 3 to 4, 4 to 3, 4 to 4, 5 to 2, 5 to 5,
            ),
            coinReward = 95,
            colorCount = 5,
        ),
        LevelConfig(
            number = 5,
            nameId = "Lembah Cokelat Renyah",
            nameEn = "Crisp Choco Valley",
            difficulty = LevelDifficulty.MEDIUM,
            moves = 22,
            starThresholds = Triple(2500, 4500, 6800),
            objectives = listOf(
                LevelObjective(ObjectiveType.CHOCOLATE, 6),
                LevelObjective(ObjectiveType.SCORE, 2500),
            ),
            chocolateCells = setOf(
                2 to 3, 2 to 4, 4 to 2, 4 to 5, 5 to 3, 5 to 4,
            ),
            coinReward = 110,
            colorCount = 5,
        ),
        LevelConfig(
            number = 6,
            nameId = "Jembatan Pelangi",
            nameEn = "Rainbow Bridge",
            difficulty = LevelDifficulty.MEDIUM,
            moves = 24,
            starThresholds = Triple(2800, 5000, 7600),
            objectives = listOf(
                LevelObjective(ObjectiveType.COLLECT_COLOR, 20, CandyColor.PURPLE),
                LevelObjective(ObjectiveType.ICE, 4),
            ),
            jellyCells = setOf(
                3 to 1, 3 to 2, 3 to 5, 3 to 6,
                4 to 1, 4 to 2, 4 to 5, 4 to 6,
            ),
            iceCells = setOf(2 to 3, 2 to 4, 5 to 3, 5 to 4),
            coinReward = 120,
            colorCount = 6,
        ),
        LevelConfig(
            number = 7,
            nameId = "Menara Gula Kristal",
            nameEn = "Crystal Sugar Spire",
            difficulty = LevelDifficulty.HARD,
            moves = 24,
            starThresholds = Triple(3400, 6000, 9000),
            objectives = listOf(
                LevelObjective(ObjectiveType.LOCK, 4),
                LevelObjective(ObjectiveType.JELLY, 8),
            ),
            jellyCells = setOf(
                2 to 3, 2 to 4, 3 to 2, 3 to 5,
                4 to 2, 4 to 5, 5 to 3, 5 to 4,
            ),
            lockedCells = setOf(3 to 3, 3 to 4, 4 to 3, 4 to 4),
            coinReward = 140,
            colorCount = 5,
        ),
        LevelConfig(
            number = 8,
            nameId = "Kawah Permen Oranye",
            nameEn = "Citrus Boom Crater",
            difficulty = LevelDifficulty.HARD,
            moves = 23,
            starThresholds = Triple(3800, 6600, 9800),
            objectives = listOf(
                LevelObjective(ObjectiveType.COLLECT_COLOR, 24, CandyColor.ORANGE),
                LevelObjective(ObjectiveType.CHOCOLATE, 4),
            ),
            chocolateCells = setOf(
                1 to 1, 1 to 6, 6 to 1, 6 to 6,
            ),
            bombCells = mapOf(3 to 3 to 9, 4 to 4 to 9),
            coinReward = 150,
            colorCount = 6,
        ),
        LevelConfig(
            number = 9,
            nameId = "Istana Es Mint",
            nameEn = "Mint Glacier Palace",
            difficulty = LevelDifficulty.HARD,
            moves = 25,
            starThresholds = Triple(4200, 7400, 11000),
            objectives = listOf(
                LevelObjective(ObjectiveType.JELLY, 20),
            ),
            jellyCells = setOf(
                0 to 3, 0 to 4, 7 to 3, 7 to 4,
                3 to 0, 4 to 0, 3 to 7, 4 to 7,
            ),
            doubleJellyCells = setOf(
                2 to 2, 2 to 3, 2 to 4, 2 to 5,
                3 to 2, 3 to 5, 4 to 2, 4 to 5,
                5 to 2, 5 to 3, 5 to 4, 5 to 5,
            ),
            coinReward = 165,
            colorCount = 6,
        ),
        LevelConfig(
            number = 10,
            nameId = "Raja Cokelat ★",
            nameEn = "Chocolate King ★",
            difficulty = LevelDifficulty.MASTER,
            moves = 26,
            starThresholds = Triple(5000, 8800, 13000),
            objectives = listOf(
                LevelObjective(ObjectiveType.BOSS, 1200),
                LevelObjective(ObjectiveType.CHOCOLATE, 6),
            ),
            chocolateCells = setOf(
                2 to 1, 2 to 6, 3 to 3, 4 to 4, 5 to 1, 5 to 6,
            ),
            lockedCells = setOf(3 to 4, 4 to 3),
            isBoss = true,
            bossNameId = "Raja Cokelat",
            bossNameEn = "Chocolate King",
            bossMaxHp = 1200,
            coinReward = 260,
            colorCount = 6,
        ),
        LevelConfig(
            number = 11,
            nameId = "Mahkota Berlian Gula",
            nameEn = "Sugar Diamond Crown",
            difficulty = LevelDifficulty.MASTER,
            moves = 27,
            starThresholds = Triple(5600, 9600, 14500),
            objectives = listOf(
                LevelObjective(ObjectiveType.JELLY, 20),
                LevelObjective(ObjectiveType.CHOCOLATE, 6),
            ),
            doubleJellyCells = setOf(
                1 to 3, 1 to 4, 2 to 2, 2 to 3, 2 to 4, 2 to 5,
                3 to 1, 3 to 2, 3 to 5, 3 to 6,
                4 to 1, 4 to 2, 4 to 5, 4 to 6,
                5 to 2, 5 to 3, 5 to 4, 5 to 5,
                6 to 3, 6 to 4,
            ),
            chocolateCells = setOf(0 to 0, 0 to 7, 3 to 3, 4 to 4, 7 to 0, 7 to 7),
            coinReward = 220,
            colorCount = 6,
        ),
        LevelConfig(
            number = 12,
            nameId = "Singgasana Candy Boom",
            nameEn = "Candy Boom Throne",
            difficulty = LevelDifficulty.MASTER,
            moves = 30,
            starThresholds = Triple(7000, 12000, 18000),
            objectives = listOf(
                LevelObjective(ObjectiveType.SCORE, 7000),
                LevelObjective(ObjectiveType.JELLY, 16),
                LevelObjective(ObjectiveType.CHOCOLATE, 8),
            ),
            doubleJellyCells = setOf(
                1 to 2, 1 to 3, 1 to 4, 1 to 5,
                2 to 1, 2 to 6, 5 to 1, 5 to 6,
                6 to 2, 6 to 3, 6 to 4, 6 to 5,
                3 to 1, 3 to 6, 4 to 1, 4 to 6,
            ),
            chocolateCells = setOf(
                2 to 3, 2 to 4, 3 to 2, 3 to 5,
                4 to 2, 4 to 5, 5 to 3, 5 to 4,
            ),
            coinReward = 350,
            colorCount = 6,
        ),
    )

    val endlessLevel = LevelConfig(
        number = 9999,
        nameId = "Sugar Rush Tanpa Batas",
        nameEn = "Endless Sugar Rush",
        difficulty = LevelDifficulty.MASTER,
        moves = 25,
        starThresholds = Triple(3500, 7500, 14000),
        objectives = listOf(LevelObjective(ObjectiveType.SCORE, 3500)),
        coinReward = 120,
        colorCount = 6,
        isEndless = true,
    )

    val timeAttackLevel = LevelConfig(
        number = 9998,
        nameId = "Time Attack 60 Detik",
        nameEn = "60s Time Attack",
        difficulty = LevelDifficulty.HARD,
        moves = 999,
        starThresholds = Triple(3000, 6500, 12000),
        objectives = listOf(LevelObjective(ObjectiveType.SCORE, 3000)),
        coinReward = 100,
        colorCount = 5,
        isTimeAttack = true,
        timeAttackSeconds = 60,
    )

    private val worldNamesId = listOf(
        "Taman Stroberi",
        "Danau Permen Biru",
        "Kastil Jeli Beku",
        "Lembah Cokelat",
        "Jembatan Pelangi",
        "Menara Gula Kristal",
        "Kawah Citrus Boom",
        "Istana Es Mint",
        "Galaksi Nebula Manis",
        "Singgasana Candy Boom",
    )

    private val worldNamesEn = listOf(
        "Strawberry Garden",
        "Blueberry Lagoon",
        "Frost Jelly Castle",
        "Choco Valley",
        "Rainbow Bridge",
        "Crystal Sugar Spire",
        "Citrus Boom Crater",
        "Mint Glacier Palace",
        "Sweet Nebula Galaxy",
        "Candy Boom Throne",
    )

    private val bossRoster = listOf(
        "Raja Cokelat" to "Chocolate King",
        "Ratu Es Kristal" to "Frost Queen",
        "Kaisar Gula" to "Sugar Emperor",
        "Naga Karamel" to "Caramel Dragon",
        "Penyihir Berry" to "Berry Witch",
    )

    fun currentWeekKey(): String {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        cal.firstDayOfWeek = Calendar.MONDAY
        cal.minimalDaysInFirstWeek = 4
        val week = cal.get(Calendar.WEEK_OF_YEAR)
        val year = cal.get(Calendar.YEAR)
        // Adjust year when week wraps around New Year boundary
        val adjYear = when {
            week >= 52 && cal.get(Calendar.MONTH) == Calendar.JANUARY -> year - 1
            week == 1 && cal.get(Calendar.MONTH) == Calendar.DECEMBER -> year + 1
            else -> year
        }
        return "$adjYear-W${week.toString().padStart(2, '0')}"
    }

    fun worldName(worldIndex: Int, isIndonesian: Boolean): String {
        val safe = worldIndex.coerceIn(0, WORLD_COUNT - 1)
        return if (isIndonesian) worldNamesId[safe] else worldNamesEn[safe]
    }

    fun levelsInWorld(worldIndex: Int): List<LevelConfig> {
        val safe = worldIndex.coerceIn(0, WORLD_COUNT - 1)
        val start = safe * LEVELS_PER_WORLD + 1
        val end = (start + LEVELS_PER_WORLD - 1).coerceAtMost(TOTAL_LEVELS)
        return (start..end).map { levelByNumber(it) }
    }

    private val generatedCache = HashMap<Int, LevelConfig>()

    fun levelByNumber(number: Int): LevelConfig {
        if (number == endlessLevel.number) return endlessLevel
        if (number == timeAttackLevel.number) return timeAttackLevel
        val clamped = number.coerceIn(1, TOTAL_LEVELS)
        levels.firstOrNull { it.number == clamped }?.let { return it }
        return generatedCache.getOrPut(clamped) { generateLevel(clamped) }
    }

    private fun generateLevel(number: Int): LevelConfig {
        val rng = Random(number * 7919 + 131)
        val worldIndex = (number - 1) / LEVELS_PER_WORLD
        val isBoss = number % 10 == 0
        val stageTier = (number - 1) / 250

        val difficulty = when {
            isBoss -> LevelDifficulty.MASTER
            number % 4 == 0 -> LevelDifficulty.HARD
            number % 2 == 0 -> LevelDifficulty.MEDIUM
            stageTier >= 2 -> LevelDifficulty.HARD
            stageTier == 1 -> LevelDifficulty.MEDIUM
            else -> LevelDifficulty.EASY
        }

        val colorCount = if (worldIndex == 0 && number < 30) 5 else 6
        val baseMoves = when (difficulty) {
            LevelDifficulty.EASY -> 20 + rng.nextInt(4)
            LevelDifficulty.MEDIUM -> 22 + rng.nextInt(4)
            LevelDifficulty.HARD -> 24 + rng.nextInt(4)
            LevelDifficulty.MASTER -> 26 + rng.nextInt(5)
        }

        val patternType = number % 6
        val jellyCells = mutableSetOf<Pair<Int, Int>>()
        val doubleJellyCells = mutableSetOf<Pair<Int, Int>>()
        val chocolateCells = mutableSetOf<Pair<Int, Int>>()

        when (patternType) {
            0 -> { // Diamond core
                for (r in 1..6) for (c in 1..6) {
                    val d = kotlin.math.abs(r - 3.5) + kotlin.math.abs(c - 3.5)
                    if (d <= 2.2) doubleJellyCells.add(r to c)
                    else if (d <= 3.1) jellyCells.add(r to c)
                }
            }
            1 -> { // Cross + corners chocolate
                for (i in 1..6) {
                    jellyCells.add(3 to i)
                    jellyCells.add(i to 3)
                }
                chocolateCells.addAll(listOf(2 to 2, 2 to 5, 5 to 2, 5 to 5))
                if (isBoss) chocolateCells.addAll(listOf(1 to 1, 1 to 6, 6 to 1, 6 to 6))
            }
            2 -> { // Checkerboard jelly
                for (r in 2..5) for (c in 2..5) {
                    if ((r + c) % 2 == 0) doubleJellyCells.add(r to c) else jellyCells.add(r to c)
                }
            }
            3 -> { // Twin chocolate pillars
                for (r in 2..5) {
                    chocolateCells.add(r to 2)
                    chocolateCells.add(r to 5)
                }
                jellyCells.addAll(listOf(3 to 3, 3 to 4, 4 to 3, 4 to 4))
            }
            4 -> { // Outer frame frost
                for (i in 1..6) {
                    jellyCells.add(1 to i)
                    jellyCells.add(6 to i)
                    jellyCells.add(i to 1)
                    jellyCells.add(i to 6)
                }
                if (difficulty == LevelDifficulty.HARD || difficulty == LevelDifficulty.MASTER) {
                    chocolateCells.addAll(listOf(3 to 3, 3 to 4, 4 to 3, 4 to 4))
                }
            }
            else -> { // Boss hybrid crown
                for (r in 1..6) for (c in 2..5) {
                    if ((r + c) % 3 == 0) doubleJellyCells.add(r to c)
                    else if (rng.nextFloat() < 0.35f) jellyCells.add(r to c)
                }
                if (rng.nextBoolean()) {
                    chocolateCells.addAll(listOf(2 to 1, 2 to 6, 5 to 1, 5 to 6))
                }
            }
        }

        // Remove overlaps cleanly (chocolate sits on empty or single tile)
        jellyCells.removeAll(doubleJellyCells)
        jellyCells.removeAll(chocolateCells)
        doubleJellyCells.removeAll(chocolateCells)

        // Add crystal ice obstacles on every 5th level (and double ice in higher worlds)
        val iceCells = mutableSetOf<Pair<Int, Int>>()
        val doubleIceCells = mutableSetOf<Pair<Int, Int>>()
        if (number >= 15 && (number % 5 == 0 || (worldIndex >= 2 && number % 7 == 0))) {
            val candidates = listOf(2 to 3, 2 to 4, 5 to 3, 5 to 4, 3 to 1, 4 to 6)
            candidates.filter { it !in chocolateCells }.take(if (isBoss) 6 else 4).forEach { pos ->
                if (worldIndex >= 3 && (pos.first + pos.second) % 2 == 0) doubleIceCells.add(pos)
                else iceCells.add(pos)
            }
        }
        val iceTotal = iceCells.size + doubleIceCells.size * 2

        // Lock chains on multiples of 6 (>= 16) and Bomb hazards on multiples of 8 (>= 18)
        val lockedCells = mutableSetOf<Pair<Int, Int>>()
        if (number >= 16 && number % 6 == 0) {
            listOf(3 to 2, 3 to 5, 4 to 2, 4 to 5)
                .filter { it !in chocolateCells && it !in iceCells && it !in doubleIceCells }
                .forEach { lockedCells.add(it) }
        }
        val bombCells = mutableMapOf<Pair<Int, Int>, Int>()
        if (number >= 18 && number % 8 == 0) {
            val timer = if (stageTier >= 2) 8 else 10
            listOf(2 to 2, 5 to 5)
                .filter { it !in chocolateCells && it !in iceCells && it !in doubleIceCells && it !in lockedCells }
                .forEach { bombCells[it] = timer }
        }
        val bossPair = bossRoster[((number / 10) - 1).coerceAtLeast(0) % bossRoster.size]
        val bossMaxHp = if (isBoss) 1200 + (number / 10).coerceAtMost(50) * 180 else 0

        val jellyTotal = jellyCells.size + doubleJellyCells.size * 2
        val chocoTotal = chocolateCells.size

        val baseScoreTarget = 1600 + number * 18 + (if (isBoss) 900 else 0)
        val star1 = baseScoreTarget
        val star2 = (baseScoreTarget * 1.65f).toInt()
        val star3 = (baseScoreTarget * 2.4f).toInt()

        val objectives = mutableListOf<LevelObjective>()
        when {
            isBoss -> {
                objectives.add(LevelObjective(ObjectiveType.BOSS, bossMaxHp))
                if (chocoTotal > 0) objectives.add(LevelObjective(ObjectiveType.CHOCOLATE, chocoTotal))
                else if (iceTotal > 0) objectives.add(LevelObjective(ObjectiveType.ICE, iceTotal))
            }
            lockedCells.isNotEmpty() -> {
                objectives.add(LevelObjective(ObjectiveType.LOCK, lockedCells.size))
                objectives.add(LevelObjective(ObjectiveType.SCORE, star1))
            }
            iceTotal > 0 -> {
                objectives.add(LevelObjective(ObjectiveType.ICE, iceTotal))
                objectives.add(LevelObjective(ObjectiveType.SCORE, star1))
            }
            number % 3 == 0 && jellyTotal > 0 -> {
                objectives.add(LevelObjective(ObjectiveType.JELLY, jellyTotal))
                if (chocoTotal > 0) objectives.add(LevelObjective(ObjectiveType.CHOCOLATE, chocoTotal))
            }
            number % 3 == 1 -> {
                val c1 = CandyColor.entries[rng.nextInt(colorCount)]
                var c2 = CandyColor.entries[rng.nextInt(colorCount)]
                if (c2 == c1) c2 = CandyColor.entries[(c1.id + 1) % colorCount]
                val count = (16 + (number / 50).coerceAtMost(14)).coerceAtMost(32)
                objectives.add(LevelObjective(ObjectiveType.COLLECT_COLOR, count, c1))
                objectives.add(LevelObjective(ObjectiveType.COLLECT_COLOR, count - 2, c2))
            }
            else -> {
                objectives.add(LevelObjective(ObjectiveType.SCORE, star1))
                if (chocoTotal > 0) objectives.add(LevelObjective(ObjectiveType.CHOCOLATE, chocoTotal))
                else if (jellyTotal > 0) objectives.add(LevelObjective(ObjectiveType.JELLY, jellyTotal))
            }
        }

        val coinReward = 65 + (worldIndex * 12) + (if (isBoss) 140 else 0)
        val wNameId = worldNamesId[worldIndex]
        val wNameEn = worldNamesEn[worldIndex]
        val titleId = if (isBoss) "${bossPair.first} #$number ★" else "$wNameId #$number"
        val titleEn = if (isBoss) "${bossPair.second} #$number ★" else "$wNameEn #$number"

        return LevelConfig(
            number = number,
            nameId = titleId,
            nameEn = titleEn,
            difficulty = difficulty,
            moves = baseMoves,
            starThresholds = Triple(star1, star2, star3),
            objectives = objectives,
            jellyCells = jellyCells,
            doubleJellyCells = doubleJellyCells,
            chocolateCells = chocolateCells,
            iceCells = iceCells,
            doubleIceCells = doubleIceCells,
            lockedCells = lockedCells,
            bombCells = bombCells,
            isBoss = isBoss,
            bossNameId = if (isBoss) bossPair.first else "",
            bossNameEn = if (isBoss) bossPair.second else "",
            bossMaxHp = bossMaxHp,
            coinReward = coinReward,
            colorCount = colorCount,
        )
    }

    val shopItems: List<ShopItem> = listOf(
        ShopItem(
            id = "hammer_1",
            titleId = "Palu Permen x2",
            titleEn = "Candy Hammer x2",
            descId = "Hancurkan satu permen atau penghalang di papan",
            descEn = "Smash any single candy or obstacle instantly",
            costCoins = 120,
            grantsHammer = 2,
        ),
        ShopItem(
            id = "bomb_1",
            titleId = "Bom Ledak x2",
            titleEn = "Boom Blaster x2",
            descId = "Ledakkan area 3×3 dengan gelombang kejut",
            descEn = "Blast a 3×3 candy area with shockwave FX",
            costCoins = 180,
            grantsBomb = 2,
        ),
        ShopItem(
            id = "moves_pack",
            titleId = "Ekstra Langkah +5 x2",
            titleEn = "+5 Extra Moves x2",
            descId = "Tambahkan 5 langkah tambahan saat hampir menang",
            descEn = "Add 5 extra moves when you're close to winning",
            costCoins = 150,
            grantsExtraMoves = 2,
        ),
        ShopItem(
            id = "shuffle_pack",
            titleId = "Pengacak Pelangi x3",
            titleEn = "Rainbow Shuffle x3",
            descId = "Acak seluruh permen di papan untuk peluang combo baru",
            descEn = "Reshuffle the board for fresh mega combos",
            costCoins = 90,
            grantsShuffle = 3,
        ),
        ShopItem(
            id = "mega_bundle",
            titleId = "Paket Super Boom",
            titleEn = "Super Boom Bundle",
            descId = "3 Palu + 3 Bom + 2 (+5 Langkah) + 3 Pengacak",
            descEn = "3 Hammers + 3 Bombs + 2 (+5 Moves) + 3 Shuffles",
            costCoins = 380,
            grantsHammer = 3,
            grantsBomb = 3,
            grantsExtraMoves = 2,
            grantsShuffle = 3,
            badgeId = "HEMAT 30%",
            badgeEn = "SAVE 30%",
        ),
    )

    val achievements: List<AchievementDef> = listOf(
        AchievementDef(
            id = "first_pop",
            titleId = "Ledakan Pertama",
            titleEn = "First Pop",
            descId = "Ledakkan 30 permen warna-warni",
            descEn = "Pop 30 colorful candies",
            metric = AchievementMetric.TOTAL_POPS,
            target = 30,
            rewardCoins = 80,
        ),
        AchievementDef(
            id = "pop_master",
            titleId = "Pemburu Permen",
            titleEn = "Candy Hunter",
            descId = "Ledakkan total 300 permen",
            descEn = "Pop 300 total candies",
            metric = AchievementMetric.TOTAL_POPS,
            target = 300,
            rewardCoins = 160,
        ),
        AchievementDef(
            id = "combo_3",
            titleId = "Rantai Manis",
            titleEn = "Sweet Chain",
            descId = "Capai kombo beruntun 3×",
            descEn = "Reach a 3× combo chain",
            metric = AchievementMetric.MAX_COMBO,
            target = 3,
            rewardCoins = 90,
        ),
        AchievementDef(
            id = "combo_5",
            titleId = "Ledakan Legendaris",
            titleEn = "Legend Combo",
            descId = "Capai kombo beruntun 5×",
            descEn = "Reach a 5× combo chain",
            metric = AchievementMetric.MAX_COMBO,
            target = 5,
            rewardCoins = 200,
        ),
        AchievementDef(
            id = "stars_6",
            titleId = "Kolektor Bintang",
            titleEn = "Star Collector",
            descId = "Kumpulkan total 6 bintang",
            descEn = "Collect 6 total stars",
            metric = AchievementMetric.TOTAL_STARS,
            target = 6,
            rewardCoins = 120,
        ),
        AchievementDef(
            id = "stars_18",
            titleId = "Raja Bintang",
            titleEn = "Star Monarch",
            descId = "Kumpulkan total 18 bintang",
            descEn = "Collect 18 total stars",
            metric = AchievementMetric.TOTAL_STARS,
            target = 18,
            rewardCoins = 250,
        ),
        AchievementDef(
            id = "special_5",
            titleId = "Ahli Permen Spesial",
            titleEn = "Special Crafter",
            descId = "Ciptakan 5 permen spesial (garis/bom/pelangi)",
            descEn = "Create 5 special candies",
            metric = AchievementMetric.SPECIALS_CREATED,
            target = 5,
            rewardCoins = 140,
        ),
        AchievementDef(
            id = "booster_3",
            titleId = "Ahli Strategi",
            titleEn = "Tactician",
            descId = "Gunakan 3 item bantuan di dalam level",
            descEn = "Use 3 boosters during gameplay",
            metric = AchievementMetric.BOOSTERS_USED,
            target = 3,
            rewardCoins = 100,
        ),
        AchievementDef(
            id = "clear_5",
            titleId = "Penjelajah Level",
            titleEn = "Map Explorer",
            descId = "Selesaikan 5 level berbeda",
            descEn = "Clear 5 different levels",
            metric = AchievementMetric.LEVELS_CLEARED,
            target = 5,
            rewardCoins = 180,
        ),
        AchievementDef(
            id = "fashion_star",
            titleId = "Ikon Gaya",
            titleEn = "Style Icon",
            descId = "Kustomisasi karakter maskot Candy Boom",
            descEn = "Customize your Candy Boom mascot",
            metric = AchievementMetric.AVATAR_CUSTOMIZED,
            target = 1,
            rewardCoins = 75,
        ),
    )

    val eventTiers: List<EventTierDef> = listOf(
        EventTierDef(
            id = "ev_tier_1",
            titleId = "Keping Salju Manis",
            titleEn = "Sweet Snowflake",
            starsNeeded = 3,
            rewardCoins = 100,
            rewardHammer = 1,
        ),
        EventTierDef(
            id = "ev_tier_2",
            titleId = "Tongkat Permen Kristal",
            titleEn = "Crystal Candy Cane",
            starsNeeded = 9,
            rewardCoins = 180,
            rewardBomb = 1,
        ),
        EventTierDef(
            id = "ev_tier_3",
            titleId = "Mahkota Musim Dingin",
            titleEn = "Winter Crown Chest",
            starsNeeded = 18,
            rewardCoins = 350,
            rewardHammer = 2,
            rewardBomb = 2,
        ),
    )

    val spinRewards: List<SpinReward> = listOf(
        SpinReward("c50", "50 Koin", "50 Coins", coins = 50, colorArgb = 0xFFFF2E93L),
        SpinReward("hammer", "1 Palu", "1 Hammer", hammers = 1, colorArgb = 0xFF7B4DFFL),
        SpinReward("c100", "100 Koin", "100 Coins", coins = 100, colorArgb = 0xFFFFC107L),
        SpinReward("shuffle", "1 Acak", "1 Shuffle", shuffles = 1, colorArgb = 0xFF00C2FFL),
        SpinReward("c200", "200 Koin", "200 Coins", coins = 200, colorArgb = 0xFF28C76FL),
        SpinReward("bomb", "1 Bom", "1 Bomb", bombs = 1, colorArgb = 0xFFFF7A21L),
        SpinReward("moves", "+5 Langkah", "+5 Moves", extraMoves = 1, colorArgb = 0xFF00D1B2L),
        SpinReward("jackpot", "Jackpot 300", "Jackpot 300", coins = 300, hammers = 1, colorArgb = 0xFFE91E63L),
    )

    val loginCalendar: List<LoginRewardDef> = listOf(
        LoginRewardDef(day = 1, coins = 80),
        LoginRewardDef(day = 2, coins = 110, shuffles = 1),
        LoginRewardDef(day = 3, coins = 140, hammers = 1),
        LoginRewardDef(day = 4, coins = 180, extraMoves = 1),
        LoginRewardDef(day = 5, coins = 220, bombs = 1),
        LoginRewardDef(day = 6, coins = 280, hammers = 1, shuffles = 1),
        LoginRewardDef(day = 7, coins = 400, hammers = 2, bombs = 2, extraMoves = 1),
    )

    val dailyQuests: List<DailyQuestDef> = listOf(
        DailyQuestDef("dq_pops", "Ledakkan 40 Permen", "Pop 40 Candies", DailyQuestMetric.POPS_TODAY, 40, rewardCoins = 90),
        DailyQuestDef("dq_wins", "Menangkan 2 Level", "Win 2 Levels", DailyQuestMetric.WINS_TODAY, 2, rewardCoins = 120, rewardHammer = 1),
        DailyQuestDef("dq_combo", "Capai Kombo 3×", "Hit a 3× Combo", DailyQuestMetric.COMBO_TODAY, 3, rewardCoins = 80),
    )

    fun dailyQuestProgress(def: DailyQuestDef, player: PlayerData): Int = when (def.metric) {
        DailyQuestMetric.POPS_TODAY -> player.dailyPopsToday
        DailyQuestMetric.WINS_TODAY -> player.dailyWinsToday
        DailyQuestMetric.COMBO_TODAY -> player.dailyMaxComboToday
    }

    /**
     * Returns (topBg, midBg, bottomBg) hex ARGB values for each of the 10 Candy Worlds.
     */
    fun worldThemePalette(levelNumber: Int, darkMode: Boolean): Triple<Long, Long, Long> {
        val world = if (levelNumber == endlessLevel.number) 8 else ((levelNumber - 1) / LEVELS_PER_WORLD).coerceIn(0, WORLD_COUNT - 1)
        return if (darkMode) {
            when (world) {
                0 -> Triple(0xFF2B0E2FL, 0xFF47123EL, 0xFF1A0724L) // Strawberry Twilight
                1 -> Triple(0xFF0C1E42L, 0xFF12346BL, 0xFF09122AL) // Blueberry Midnight
                2 -> Triple(0xFF0C263BL, 0xFF144B6EL, 0xFF0A1829L) // Frost Glacier
                3 -> Triple(0xFF2C170FL, 0xFF4A2516L, 0xFF1D0E09L) // Choco Velvet
                4 -> Triple(0xFF211044L, 0xFF44166EL, 0xFF14092EL) // Rainbow Dusk
                5 -> Triple(0xFF2D123EL, 0xFF561D60L, 0xFF1C0926L) // Crystal Rose
                6 -> Triple(0xFF33180CL, 0xFF632612L, 0xFF210E08L) // Citrus Ember
                7 -> Triple(0xFF092A2AL, 0xFF0F4D47L, 0xFF061B1CL) // Mint Aurora
                8 -> Triple(0xFF190A36L, 0xFF2E1266L, 0xFF0E0524L) // Sweet Nebula
                else -> Triple(0xFF2C1D07L, 0xFF54350BL, 0xFF1A1104L) // Royal Gold Throne
            }
        } else {
            when (world) {
                0 -> Triple(0xFFFFD8ECL, 0xFFFFEEF7L, 0xFFFAD0F4L) // Strawberry Pink
                1 -> Triple(0xFFCDE9FFL, 0xFFE6F6FFL, 0xFFD4DFFFL) // Blueberry Lagoon
                2 -> Triple(0xFFC8F7FFL, 0xFFEAFBFFL, 0xFFCFE6FFL) // Frost Jelly
                3 -> Triple(0xFFFFE5D0L, 0xFFFFF3E6L, 0xFFF5D5C0L) // Choco Cream
                4 -> Triple(0xFFFFDAF5L, 0xFFDDF5FFL, 0xFFFFF2C7L) // Rainbow Bridge
                5 -> Triple(0xFFF6D9FFL, 0xFFFFE9F9L, 0xFFDCCBFFL) // Crystal Rose
                6 -> Triple(0xFFFFE4C4L, 0xFFFFF4D1L, 0xFFFFCFA8L) // Citrus Boom
                7 -> Triple(0xFFC8FFEFL, 0xFFE8FFF9L, 0xFFCFF2FFL) // Mint Glacier
                8 -> Triple(0xFFE5D4FFL, 0xFFFCE0FFL, 0xFFD2E4FFL) // Sweet Nebula
                else -> Triple(0xFFFFF0B8L, 0xFFFFF9DEL, 0xFFFFD699L) // Royal Gold Throne
            }
        }
    }

    fun achievementProgress(def: AchievementDef, player: PlayerData): Int = when (def.metric) {
        AchievementMetric.TOTAL_POPS -> player.totalPops
        AchievementMetric.MAX_COMBO -> player.maxCombo
        AchievementMetric.TOTAL_STARS -> player.totalStars
        AchievementMetric.LEVELS_CLEARED -> player.levelsCleared
        AchievementMetric.SPECIALS_CREATED -> player.specialsCreated
        AchievementMetric.BOOSTERS_USED -> player.boostersUsed
        AchievementMetric.COINS_EARNED -> player.totalCoinsEarned
        AchievementMetric.HIGH_SCORE -> player.bestScore
        AchievementMetric.AVATAR_CUSTOMIZED -> if (player.avatarCustomized) 1 else 0
        AchievementMetric.DAILY_CLAIMED -> player.dailyBonusClaims
    }
}
