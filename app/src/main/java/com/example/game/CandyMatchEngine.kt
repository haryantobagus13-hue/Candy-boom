package com.example.game

import com.example.model.CandyCell
import com.example.model.CandyColor
import com.example.model.GameContent
import com.example.model.LaserBeam
import com.example.model.LevelConfig
import com.example.model.SpecialType
import kotlin.math.abs
import kotlin.random.Random

data class MatchGroup(
    val cells: List<Pair<Int, Int>>,
    val color: CandyColor,
    val isHorizontal: Boolean,
)

data class ResolutionStep(
    val clearedCells: Set<Pair<Int, Int>>,
    val clearedColors: Map<CandyColor, Int>,
    val jellyCleared: Int,
    val chocolateCleared: Int,
    val iceCleared: Int = 0,
    val locksCleared: Int = 0,
    val bombsCleared: Int = 0,
    val specialsCreated: List<Triple<Pair<Int, Int>, CandyColor, SpecialType>>,
    val lasers: List<LaserBeam>,
    val bombCenters: List<Pair<Int, Int>>,
    val rainbowUsed: Boolean,
    val scoreGained: Int,
    val newGridAfterClear: Array<Array<CandyCell?>>,
)

class CandyMatchEngine(private val size: Int = GameContent.BOARD_SIZE) {

    private var nextId = 1L

    private fun allocateId(): Long = nextId++

    fun randomColor(colorCount: Int): CandyColor {
        val count = colorCount.coerceIn(4, CandyColor.entries.size)
        return CandyColor.entries[Random.nextInt(count)]
    }

    fun generateBoard(level: LevelConfig): Array<Array<CandyCell?>> {
        val grid = Array(size) { Array<CandyCell?>(size) { null } }
        for (r in 0 until size) {
            for (c in 0 until size) {
                var color = randomColor(level.colorCount)
                var guard = 0
                while (guard < 25 && createsImmediateMatch(grid, r, c, color)) {
                    color = randomColor(level.colorCount)
                    guard++
                }
                val jelly = when {
                    (r to c) in level.doubleJellyCells -> 2
                    (r to c) in level.jellyCells -> 1
                    else -> 0
                }
                val choco = (r to c) in level.chocolateCells
                val ice = when {
                    choco -> 0
                    (r to c) in level.doubleIceCells -> 2
                    (r to c) in level.iceCells -> 1
                    else -> 0
                }
                val locked = !choco && ice == 0 && (r to c) in level.lockedCells
                val bombTimer = if (!choco && ice == 0 && !locked) level.bombCells[r to c] else null
                grid[r][c] = CandyCell(
                    id = allocateId(),
                    color = color,
                    special = SpecialType.NONE,
                    jellyLayers = jelly,
                    hasChocolate = choco,
                    iceLayers = ice,
                    isLocked = locked,
                    bombMovesLeft = bombTimer,
                )
            }
        }
        // Ensure at least one valid move exists
        if (findHintMove(grid) == null) {
            shuffleBoardColors(grid, level.colorCount)
        }
        return grid
    }

    private fun createsImmediateMatch(
        grid: Array<Array<CandyCell?>>,
        r: Int,
        c: Int,
        color: CandyColor,
    ): Boolean {
        if (c >= 2 && grid[r][c - 1]?.color == color && grid[r][c - 2]?.color == color) return true
        if (r >= 2 && grid[r - 1][c]?.color == color && grid[r - 2][c]?.color == color) return true
        return false
    }

    fun areAdjacent(a: Pair<Int, Int>, b: Pair<Int, Int>): Boolean =
        abs(a.first - b.first) + abs(a.second - b.second) == 1

    fun swapCopy(
        grid: Array<Array<CandyCell?>>,
        r1: Int,
        c1: Int,
        r2: Int,
        c2: Int,
    ): Array<Array<CandyCell?>> {
        val copy = Array(size) { r -> Array(size) { c -> grid[r][c] } }
        val a = copy[r1][c1]
        val b = copy[r2][c2]
        if (a == null || b == null || a.hasChocolate || b.hasChocolate || a.iceLayers > 0 || b.iceLayers > 0 || a.isLocked || b.isLocked) return copy
        // Preserve tile obstacle states (jelly) at their grid positions while moving candies
        copy[r1][c1] = b.copy(jellyLayers = a.jellyLayers, hasChocolate = false, iceLayers = 0, isLocked = false)
        copy[r2][c2] = a.copy(jellyLayers = b.jellyLayers, hasChocolate = false, iceLayers = 0, isLocked = false)
        return copy
    }

    fun isSpecialComboSwap(grid: Array<Array<CandyCell?>>, r1: Int, c1: Int, r2: Int, c2: Int): Boolean {
        val a = grid[r1][c1] ?: return false
        val b = grid[r2][c2] ?: return false
        if (a.hasChocolate || b.hasChocolate || a.iceLayers > 0 || b.iceLayers > 0 || a.isLocked || b.isLocked) return false
        if (a.special == SpecialType.RAINBOW || b.special == SpecialType.RAINBOW) return true
        return a.special != SpecialType.NONE && b.special != SpecialType.NONE
    }

    fun resolveSpecialCombo(
        grid: Array<Array<CandyCell?>>,
        r1: Int,
        c1: Int,
        r2: Int,
        c2: Int,
        combo: Int,
    ): ResolutionStep {
        val copy = Array(size) { r -> Array(size) { c -> grid[r][c] } }
        val a = copy[r1][c1]!!
        val b = copy[r2][c2]!!
        val toClear = mutableSetOf<Pair<Int, Int>>()
        val lasers = mutableListOf<LaserBeam>()
        val bombs = mutableListOf<Pair<Int, Int>>()
        var rainbowUsed = false

        when {
            a.special == SpecialType.RAINBOW && b.special == SpecialType.RAINBOW -> {
                rainbowUsed = true
                for (r in 0 until size) for (c in 0 until size) toClear.add(r to c)
                bombs.add(r2 to c2)
            }
            a.special == SpecialType.RAINBOW || b.special == SpecialType.RAINBOW -> {
                rainbowUsed = true
                val other = if (a.special == SpecialType.RAINBOW) b else a
                toClear.add(r1 to c1)
                toClear.add(r2 to c2)
                for (r in 0 until size) {
                    for (c in 0 until size) {
                        val cell = copy[r][c]
                        if (cell != null && cell.color == other.color) {
                            toClear.add(r to c)
                        }
                    }
                }
                bombs.add(r2 to c2)
            }
            (a.special == SpecialType.WRAPPED && b.special == SpecialType.WRAPPED) -> {
                for (dr in -2..2) for (dc in -2..2) {
                    val nr = r2 + dr
                    val nc = c2 + dc
                    if (nr in 0 until size && nc in 0 until size) toClear.add(nr to nc)
                }
                bombs.add(r2 to c2)
            }
            (a.special == SpecialType.WRAPPED || b.special == SpecialType.WRAPPED) -> {
                for (offset in -1..1) {
                    val rr = r2 + offset
                    val cc = c2 + offset
                    if (rr in 0 until size) {
                        lasers.add(LaserBeam(true, rr, 0xFFFFD53DL, 1f))
                        for (c in 0 until size) toClear.add(rr to c)
                    }
                    if (cc in 0 until size) {
                        lasers.add(LaserBeam(false, cc, 0xFFFF2E93L, 1f))
                        for (r in 0 until size) toClear.add(r to cc)
                    }
                }
                bombs.add(r2 to c2)
            }
            else -> {
                // Striped + Striped -> Cross laser blast!
                lasers.add(LaserBeam(true, r2, 0xFF00C2FFL, 1f))
                lasers.add(LaserBeam(false, c2, 0xFFFF2E93L, 1f))
                for (c in 0 until size) toClear.add(r2 to c)
                for (r in 0 until size) toClear.add(r to c2)
            }
        }

        return applyClears(copy, toClear, emptyList(), lasers, bombs, rainbowUsed, combo)
    }

    fun findMatchGroups(grid: Array<Array<CandyCell?>>): List<MatchGroup> {
        val groups = mutableListOf<MatchGroup>()
        // Horizontal runs
        for (r in 0 until size) {
            var c = 0
            while (c < size) {
                val cell = grid[r][c]
                if (cell == null || cell.hasChocolate || cell.special == SpecialType.RAINBOW) {
                    c++
                    continue
                }
                var end = c + 1
                while (end < size) {
                    val next = grid[r][end]
                    if (next != null && !next.hasChocolate && next.special != SpecialType.RAINBOW && next.color == cell.color) {
                        end++
                    } else break
                }
                if (end - c >= 3) {
                    groups.add(MatchGroup((c until end).map { r to it }, cell.color, true))
                }
                c = end
            }
        }
        // Vertical runs
        for (c in 0 until size) {
            var r = 0
            while (r < size) {
                val cell = grid[r][c]
                if (cell == null || cell.hasChocolate || cell.special == SpecialType.RAINBOW) {
                    r++
                    continue
                }
                var end = r + 1
                while (end < size) {
                    val next = grid[end][c]
                    if (next != null && !next.hasChocolate && next.special != SpecialType.RAINBOW && next.color == cell.color) {
                        end++
                    } else break
                }
                if (end - r >= 3) {
                    groups.add(MatchGroup((r until end).map { it to c }, cell.color, false))
                }
                r = end
            }
        }
        return groups
    }

    fun resolveMatches(
        grid: Array<Array<CandyCell?>>,
        combo: Int,
        preferredSpawnCells: Set<Pair<Int, Int>> = emptySet(),
    ): ResolutionStep? {
        val groups = findMatchGroups(grid)
        if (groups.isEmpty()) return null

        val copy = Array(size) { r -> Array(size) { c -> grid[r][c] } }
        val toClear = mutableSetOf<Pair<Int, Int>>()
        val spawnList = mutableListOf<Triple<Pair<Int, Int>, CandyColor, SpecialType>>()
        val spawnPositions = mutableSetOf<Pair<Int, Int>>()

        // Detect L/T intersections for Wrapped bombs
        val cellCounts = mutableMapOf<Pair<Int, Int>, Int>()
        groups.forEach { g ->
            g.cells.forEach { pos ->
                cellCounts[pos] = (cellCounts[pos] ?: 0) + 1
                toClear.add(pos)
            }
        }

        val intersections = cellCounts.filterValues { it >= 2 }.keys
        for (pos in intersections) {
            val cell = copy[pos.first][pos.second] ?: continue
            if (pos !in spawnPositions) {
                spawnList.add(Triple(pos, cell.color, SpecialType.WRAPPED))
                spawnPositions.add(pos)
            }
        }

        // Detect 5-in-a-row (Rainbow) and 4-in-a-row (Striped)
        for (group in groups) {
            if (group.cells.any { it in spawnPositions }) continue
            val anchor = group.cells.firstOrNull { it in preferredSpawnCells }
                ?: group.cells[group.cells.size / 2]
            when {
                group.cells.size >= 5 -> {
                    spawnList.add(Triple(anchor, group.color, SpecialType.RAINBOW))
                    spawnPositions.add(anchor)
                }
                group.cells.size == 4 -> {
                    val sType = if (group.isHorizontal) SpecialType.STRIPED_V else SpecialType.STRIPED_H
                    spawnList.add(Triple(anchor, group.color, sType))
                    spawnPositions.add(anchor)
                }
            }
        }

        // Expand any triggered special candies already inside toClear
        val lasers = mutableListOf<LaserBeam>()
        val bombs = mutableListOf<Pair<Int, Int>>()
        val visitedSpecials = mutableSetOf<Pair<Int, Int>>()
        var rainbowUsed = false

        val queue = ArrayDeque(toClear)
        while (queue.isNotEmpty()) {
            val pos = queue.removeFirst()
            if (!visitedSpecials.add(pos)) continue
            val cell = copy[pos.first][pos.second] ?: continue
            when (cell.special) {
                SpecialType.STRIPED_H -> {
                    lasers.add(LaserBeam(true, pos.first, 0xFF00C2FFL, 1f))
                    for (c in 0 until size) {
                        if (toClear.add(pos.first to c)) queue.add(pos.first to c)
                    }
                }
                SpecialType.STRIPED_V -> {
                    lasers.add(LaserBeam(false, pos.second, 0xFFFF2E93L, 1f))
                    for (r in 0 until size) {
                        if (toClear.add(r to pos.second)) queue.add(r to pos.second)
                    }
                }
                SpecialType.WRAPPED -> {
                    bombs.add(pos)
                    for (dr in -1..1) for (dc in -1..1) {
                        val nr = pos.first + dr
                        val nc = pos.second + dc
                        if (nr in 0 until size && nc in 0 until size && toClear.add(nr to nc)) {
                            queue.add(nr to nc)
                        }
                    }
                }
                SpecialType.RAINBOW -> {
                    rainbowUsed = true
                    bombs.add(pos)
                    val targetColor = CandyColor.entries.random()
                    for (r in 0 until size) for (c in 0 until size) {
                        if (copy[r][c]?.color == targetColor && toClear.add(r to c)) {
                            queue.add(r to c)
                        }
                    }
                }
                SpecialType.NONE -> Unit
            }
        }

        return applyClears(copy, toClear, spawnList, lasers, bombs, rainbowUsed, combo)
    }

    fun applyBoosterBlast(
        grid: Array<Array<CandyCell?>>,
        centerRow: Int,
        centerCol: Int,
        radius: Int,
    ): ResolutionStep {
        val copy = Array(size) { r -> Array(size) { c -> grid[r][c] } }
        val toClear = mutableSetOf<Pair<Int, Int>>()
        val bombs = listOf(centerRow to centerCol)
        for (dr in -radius..radius) {
            for (dc in -radius..radius) {
                val nr = centerRow + dr
                val nc = centerCol + dc
                if (nr in 0 until size && nc in 0 until size) {
                    toClear.add(nr to nc)
                }
            }
        }
        return applyClears(copy, toClear, emptyList(), emptyList(), bombs, false, 1)
    }

    private fun applyClears(
        grid: Array<Array<CandyCell?>>,
        rawCleared: Set<Pair<Int, Int>>,
        specialsToSpawn: List<Triple<Pair<Int, Int>, CandyColor, SpecialType>>,
        lasers: List<LaserBeam>,
        bombs: List<Pair<Int, Int>>,
        rainbowUsed: Boolean,
        combo: Int,
    ): ResolutionStep {
        val clearedColors = mutableMapOf<CandyColor, Int>()
        var jellyCleared = 0
        var chocolateCleared = 0
        var iceCleared = 0
        var locksCleared = 0
        var bombsCleared = 0
        val effectiveCleared = mutableSetOf<Pair<Int, Int>>()
        val spawnMap = specialsToSpawn.associate { it.first to (it.second to it.third) }

        // Adjacent chocolate crates break and crystal ice thaws whenever a candy next to them matches
        val chocoToBreak = mutableSetOf<Pair<Int, Int>>()
        val iceToThaw = mutableSetOf<Pair<Int, Int>>()
        val dirs = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
        for ((r, c) in rawCleared) {
            val cell = grid[r][c]
            if (cell != null && cell.hasChocolate) {
                chocoToBreak.add(r to c)
            } else if (cell != null && cell.iceLayers > 0) {
                iceToThaw.add(r to c)
            } else {
                for ((dr, dc) in dirs) {
                    val nr = r + dr
                    val nc = c + dc
                    if (nr in 0 until size && nc in 0 until size) {
                        val neighbor = grid[nr][nc]
                        if (neighbor?.hasChocolate == true) chocoToBreak.add(nr to nc)
                        if (neighbor != null && neighbor.iceLayers > 0) iceToThaw.add(nr to nc)
                    }
                }
            }
        }

        for ((r, c) in rawCleared) {
            val cell = grid[r][c] ?: continue
            if (cell.hasChocolate || cell.iceLayers > 0) continue
            // Locked candies break their golden chain first while keeping the candy in place!
            if (cell.isLocked) {
                locksCleared++
                effectiveCleared.add(r to c)
                grid[r][c] = cell.copy(isLocked = false)
                continue
            }
            if (cell.bombMovesLeft != null) {
                bombsCleared++
            }
            effectiveCleared.add(r to c)
            clearedColors[cell.color] = (clearedColors[cell.color] ?: 0) + 1
            val remainingJelly = if (cell.jellyLayers > 0) {
                jellyCleared++
                cell.jellyLayers - 1
            } else 0

            val spawn = spawnMap[r to c]
            if (spawn != null) {
                grid[r][c] = CandyCell(
                    id = allocateId(),
                    color = spawn.first,
                    special = spawn.second,
                    jellyLayers = remainingJelly,
                    hasChocolate = false,
                )
            } else {
                // Keep empty marker with remaining jelly layers so gravity preserves tile ice
                grid[r][c] = if (remainingJelly > 0) {
                    CandyCell(id = -remainingJelly.toLong(), color = cell.color, jellyLayers = remainingJelly)
                } else null
            }
        }

        for ((r, c) in chocoToBreak) {
            val cell = grid[r][c]
            if (cell != null && cell.hasChocolate) {
                chocolateCleared++
                effectiveCleared.add(r to c)
                grid[r][c] = if (cell.jellyLayers > 0) {
                    CandyCell(id = -cell.jellyLayers.toLong(), color = cell.color, jellyLayers = cell.jellyLayers)
                } else null
            }
        }

        for ((r, c) in iceToThaw) {
            val cell = grid[r][c]
            if (cell != null && cell.iceLayers > 0) {
                iceCleared++
                effectiveCleared.add(r to c)
                grid[r][c] = cell.copy(iceLayers = (cell.iceLayers - 1).coerceAtLeast(0))
            }
        }

        val baseScore = effectiveCleared.size * 55 + jellyCleared * 80 + chocolateCleared * 110 +
            iceCleared * 95 + locksCleared * 90 + bombsCleared * 220 + specialsToSpawn.size * 120 + (if (rainbowUsed) 300 else 0)
        val comboMult = 1f + (combo - 1).coerceAtLeast(0) * 0.45f
        val scoreGained = (baseScore * comboMult).toInt()

        return ResolutionStep(
            clearedCells = effectiveCleared,
            clearedColors = clearedColors,
            jellyCleared = jellyCleared,
            chocolateCleared = chocolateCleared,
            iceCleared = iceCleared,
            locksCleared = locksCleared,
            bombsCleared = bombsCleared,
            specialsCreated = specialsToSpawn,
            lasers = lasers,
            bombCenters = bombs,
            rainbowUsed = rainbowUsed,
            scoreGained = scoreGained,
            newGridAfterClear = grid,
        )
    }

    /** Decrements all ticking candy bomb counters after a turn. Returns true if any bomb reached 0. */
    fun tickBombs(grid: Array<Array<CandyCell?>>): Pair<Array<Array<CandyCell?>>, Boolean> {
        var exploded = false
        val copy = Array(size) { r ->
            Array(size) { c ->
                val cell = grid[r][c]
                if (cell?.bombMovesLeft != null) {
                    val next = (cell.bombMovesLeft - 1).coerceAtLeast(0)
                    if (next == 0) exploded = true
                    cell.copy(bombMovesLeft = next)
                } else cell
            }
        }
        return copy to exploded
    }

    /**
     * Applies gravity collapse while preserving per-tile jelly counts, keeping frozen ice candies locked,
     * and spawning fresh 3D candies from top.
     */
    fun collapseAndRefill(grid: Array<Array<CandyCell?>>, colorCount: Int): Array<Array<CandyCell?>> {
        val result = Array(size) { Array<CandyCell?>(size) { null } }
        for (c in 0 until size) {
            val tileJelly = IntArray(size) { r -> grid[r][c]?.jellyLayers ?: 0 }
            val lockedRows = BooleanArray(size) { r ->
                val cell = grid[r][c]
                (cell?.iceLayers ?: 0) > 0 || (cell?.isLocked == true)
            }
            val living = mutableListOf<CandyCell>()
            for (r in size - 1 downTo 0) {
                val cell = grid[r][c]
                if (lockedRows[r] && cell != null) {
                    result[r][c] = cell
                } else if (cell != null && cell.id > 0L) {
                    living.add(cell)
                }
            }
            var writeRow = size - 1
            for (candy in living) {
                while (writeRow >= 0 && lockedRows[writeRow]) writeRow--
                if (writeRow < 0) break
                result[writeRow][c] = candy.copy(jellyLayers = tileJelly[writeRow])
                writeRow--
            }
            while (writeRow >= 0) {
                if (!lockedRows[writeRow]) {
                    result[writeRow][c] = CandyCell(
                        id = allocateId(),
                        color = randomColor(colorCount),
                        special = SpecialType.NONE,
                        jellyLayers = tileJelly[writeRow],
                        hasChocolate = false,
                        iceLayers = 0,
                    )
                }
                writeRow--
            }
        }
        return result
    }

    fun findHintMove(grid: Array<Array<CandyCell?>>): Pair<Pair<Int, Int>, Pair<Int, Int>>? {
        for (r in 0 until size) {
            for (c in 0 until size) {
                val cell = grid[r][c] ?: continue
                if (cell.hasChocolate || cell.iceLayers > 0 || cell.isLocked) continue
                val neighbors = listOf(r to (c + 1), (r + 1) to c)
                for ((nr, nc) in neighbors) {
                    if (nr !in 0 until size || nc !in 0 until size) continue
                    val target = grid[nr][nc] ?: continue
                    if (target.hasChocolate || target.iceLayers > 0 || target.isLocked) continue
                    if (isSpecialComboSwap(grid, r, c, nr, nc)) {
                        return (r to c) to (nr to nc)
                    }
                    val swapped = swapCopy(grid, r, c, nr, nc)
                    if (findMatchGroups(swapped).isNotEmpty()) {
                        return (r to c) to (nr to nc)
                    }
                }
            }
        }
        return null
    }

    fun shuffleBoardColors(grid: Array<Array<CandyCell?>>, colorCount: Int): Array<Array<CandyCell?>> {
        val copy = Array(size) { r -> Array(size) { c -> grid[r][c] } }
        var attempts = 0
        do {
            for (r in 0 until size) {
                for (c in 0 until size) {
                    val cell = copy[r][c]
                    if (cell != null && !cell.hasChocolate && cell.iceLayers == 0 && !cell.isLocked && cell.bombMovesLeft == null && cell.special == SpecialType.NONE) {
                        var color = randomColor(colorCount)
                        var guard = 0
                        while (guard < 10 && createsImmediateMatch(copy, r, c, color)) {
                            color = randomColor(colorCount)
                            guard++
                        }
                        copy[r][c] = cell.copy(id = allocateId(), color = color)
                    }
                }
            }
            attempts++
        } while (findHintMove(copy) == null && attempts < 12)
        return copy
    }
}
