package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BoardTheme
import com.example.model.CandyCell
import com.example.model.CandyColor
import com.example.model.GameContent
import com.example.model.ParticleShape
import com.example.model.SpecialType
import com.example.ui.theme.CandyBlueCore
import com.example.ui.theme.CandyBlueDark
import com.example.ui.theme.CandyBlueGlow
import com.example.ui.theme.CandyGreenCore
import com.example.ui.theme.CandyGreenDark
import com.example.ui.theme.CandyGreenGlow
import com.example.ui.theme.CandyOrangeCore
import com.example.ui.theme.CandyOrangeDark
import com.example.ui.theme.CandyOrangeGlow
import com.example.ui.theme.CandyPurpleCore
import com.example.ui.theme.CandyPurpleDark
import com.example.ui.theme.CandyPurpleGlow
import com.example.ui.theme.CandyRedCore
import com.example.ui.theme.CandyRedDark
import com.example.ui.theme.CandyRedGlow
import com.example.ui.theme.CandyYellowCore
import com.example.ui.theme.CandyYellowDark
import com.example.ui.theme.CandyYellowGlow
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.SugarGold
import com.example.ui.theme.SugarGoldLight
import com.example.viewmodel.BoardUiState
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun CandyBoardCanvas(
    state: BoardUiState,
    darkTheme: Boolean,
    boardTheme: BoardTheme = BoardTheme.CLASSIC,
    showTutorialArrow: Boolean = false,
    onCellTap: (Int, Int) -> Unit,
    onCellDrag: (Int, Int, Int, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val sizeN = GameContent.BOARD_SIZE
    val textMeasurer = rememberTextMeasurer()

    val transition = rememberInfiniteTransition(label = "boardAnim")
    val rainbowAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "rainbowSpin",
    )
    val pulse by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "hintPulse",
    )

    // Micro screen shake offset during explosions
    val shakeX = if (state.shakeIntensity > 0f) {
        (sin(rainbowAngle * 0.7f) * state.shakeIntensity).roundToInt()
    } else 0
    val shakeY = if (state.shakeIntensity > 0f) {
        (cos(rainbowAngle * 0.9f) * state.shakeIntensity * 0.6f).roundToInt()
    } else 0

    var dragStartCell by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var dragTriggered by remember { mutableStateOf(false) }

    val frameColors = listOf(
        Color(boardTheme.frameTop),
        Color(boardTheme.frameMid),
        Color(boardTheme.frameBottom),
    )

    val isHotCombo = state.comboCount >= 2 && state.isBusy
    val rimColors = if (isHotCombo) {
        listOf(SugarGoldLight, Color(0xFFFF4DA6), SugarGoldLight)
    } else {
        listOf(Color.White.copy(alpha = 0.82f), SugarGold.copy(alpha = 0.62f))
    }

    Box(
        modifier = modifier
            .offset { IntOffset(shakeX, shakeY) }
            .aspectRatio(1f)
            .shadow(
                elevation = if (isHotCombo) 24.dp else 18.dp,
                shape = RoundedCornerShape(30.dp),
                ambientColor = if (isHotCombo) Color(0xCCFF2E93) else Color(0x99350066),
                spotColor = if (isHotCombo) Color(0xCCFFD53D) else Color(0x99350066),
            )
            .clip(RoundedCornerShape(30.dp))
            .background(Brush.verticalGradient(frameColors))
            .border(if (isHotCombo) 4.dp else 3.dp, Brush.linearGradient(rimColors), RoundedCornerShape(30.dp))
            .padding(8.dp)
            .testTag("candy_board_canvas"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(22.dp))
                .clipToBounds()
                .background(Color(if (darkTheme) boardTheme.trayDark else boardTheme.trayLight)),
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .clipToBounds()
                    .pointerInput(state.isBusy, state.activeBooster, state.status, state.boardRevision) {
                        detectTapGestures { offset ->
                            val cellW = size.width / sizeN.toFloat()
                            val cellH = size.height / sizeN.toFloat()
                            val c = (offset.x / cellW).toInt().coerceIn(0, sizeN - 1)
                            val r = (offset.y / cellH).toInt().coerceIn(0, sizeN - 1)
                            onCellTap(r, c)
                        }
                    }
                    .pointerInput(state.isBusy, state.activeBooster, state.status, state.boardRevision) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                val cellW = size.width / sizeN.toFloat()
                                val cellH = size.height / sizeN.toFloat()
                                val c = (offset.x / cellW).toInt().coerceIn(0, sizeN - 1)
                                val r = (offset.y / cellH).toInt().coerceIn(0, sizeN - 1)
                                dragStartCell = r to c
                                dragTriggered = false
                            },
                            onDragEnd = {
                                dragStartCell = null
                                dragTriggered = false
                            },
                            onDragCancel = {
                                dragStartCell = null
                                dragTriggered = false
                            },
                            onDrag = { change, dragAmount ->
                                if (dragTriggered) return@detectDragGestures
                                val start = dragStartCell ?: return@detectDragGestures
                                val cellW = size.width / sizeN.toFloat()
                                val threshold = cellW * 0.28f
                                val dx = dragAmount.x
                                val dy = dragAmount.y
                                val currentX = change.position.x - (start.second + 0.5f) * cellW
                                val currentY = change.position.y - (start.first + 0.5f) * cellW
                                val effectiveX = if (abs(currentX) > abs(dx)) currentX else dx
                                val effectiveY = if (abs(currentY) > abs(dy)) currentY else dy
                                if (abs(effectiveX) >= threshold || abs(effectiveY) >= threshold) {
                                    dragTriggered = true
                                    if (abs(effectiveX) > abs(effectiveY)) {
                                        val dc = if (effectiveX > 0) 1 else -1
                                        onCellDrag(start.first, start.second, start.first, start.second + dc)
                                    } else {
                                        val dr = if (effectiveY > 0) 1 else -1
                                        onCellDrag(start.first, start.second, start.first + dr, start.second)
                                    }
                                }
                            },
                        )
                    },
            ) {
                val cellSize = min(this.size.width, this.size.height) / sizeN.toFloat()
                val grid = state.grid
                if (grid.isEmpty()) return@Canvas

                // 1. Alternating glossy board cells + Jelly underlay
                for (r in 0 until sizeN) {
                    for (c in 0 until sizeN) {
                        val isEven = (r + c) % 2 == 0
                        val bg = Color(
                            when {
                                darkTheme && isEven -> boardTheme.tileDarkA
                                darkTheme -> boardTheme.tileDarkB
                                isEven -> boardTheme.tileLightA
                                else -> boardTheme.tileLightB
                            }
                        )
                        val left = c * cellSize
                        val top = r * cellSize
                        drawRoundRect(
                            color = bg,
                            topLeft = Offset(left + 2f, top + 2f),
                            size = Size(cellSize - 4f, cellSize - 4f),
                            cornerRadius = CornerRadius(cellSize * 0.18f),
                        )

                        // Frosted Jelly Layers (1 = cyan gloss, 2 = thick icy double layer)
                        val jelly = grid.getOrNull(r)?.getOrNull(c)?.jellyLayers ?: 0
                        if (jelly > 0) {
                            drawRoundRect(
                                brush = Brush.linearGradient(
                                    colors = if (jelly >= 2) listOf(Color(0xFF8CEEFF), Color(0xFF289EFF), Color(0xFFD6FAFF))
                                    else listOf(Color(0xAAE2FAFF), Color(0xAA7CE5FF)),
                                    start = Offset(left, top),
                                    end = Offset(left + cellSize, top + cellSize),
                                ),
                                topLeft = Offset(left + 2f, top + 2f),
                                size = Size(cellSize - 4f, cellSize - 4f),
                                cornerRadius = CornerRadius(cellSize * 0.22f),
                            )
                            drawRoundRect(
                                color = Color.White.copy(alpha = if (jelly >= 2) 0.9f else 0.65f),
                                topLeft = Offset(left + 3f, top + 3f),
                                size = Size(cellSize - 6f, cellSize - 6f),
                                cornerRadius = CornerRadius(cellSize * 0.20f),
                                style = Stroke(width = if (jelly >= 2) 4f else 2f),
                            )
                        }
                    }
                }

                // 2. Hint & selection glow halos
                val hint = state.hintPair
                if (hint != null && !state.isBusy) {
                    listOf(hint.first, hint.second).forEach { (r, c) ->
                        val cx = (c + 0.5f) * cellSize
                        val cy = (r + 0.5f) * cellSize
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(SugarGoldLight.copy(alpha = 0.78f), Color.Transparent),
                                center = Offset(cx, cy),
                                radius = cellSize * 0.56f * pulse,
                            ),
                            radius = cellSize * 0.56f * pulse,
                            center = Offset(cx, cy),
                        )
                    }
                }

                state.selectedCell?.let { (r, c) ->
                    val left = c * cellSize
                    val top = r * cellSize
                    drawRoundRect(
                        color = SugarGold,
                        topLeft = Offset(left + 2f, top + 2f),
                        size = Size(cellSize - 4f, cellSize - 4f),
                        cornerRadius = CornerRadius(cellSize * 0.22f),
                        style = Stroke(width = 5f),
                    )
                    // Special Combo Preview: highlight adjacent candies that trigger a mega-combo
                    val sel = grid.getOrNull(r)?.getOrNull(c)
                    if (sel != null && !sel.hasChocolate && sel.iceLayers == 0 && sel.special != SpecialType.NONE) {
                        val dirs = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
                        val sx = (c + 0.5f) * cellSize
                        val sy = (r + 0.5f) * cellSize
                        for ((dr, dc) in dirs) {
                            val nr = r + dr
                            val nc = c + dc
                            if (nr !in 0 until sizeN || nc !in 0 until sizeN) continue
                            val neighbor = grid.getOrNull(nr)?.getOrNull(nc) ?: continue
                            if (neighbor.hasChocolate || neighbor.iceLayers > 0) continue
                            val triggersCombo = sel.special == SpecialType.RAINBOW || neighbor.special != SpecialType.NONE
                            if (triggersCombo) {
                                val nx = (nc + 0.5f) * cellSize
                                val ny = (nr + 0.5f) * cellSize
                                drawLine(
                                    color = SugarGoldLight.copy(alpha = 0.85f),
                                    start = Offset(sx, sy),
                                    end = Offset(nx, ny),
                                    strokeWidth = 6f,
                                    cap = StrokeCap.Round,
                                )
                                drawCircle(
                                    color = SugarGoldLight.copy(alpha = 0.9f),
                                    radius = cellSize * 0.48f * pulse,
                                    center = Offset(nx, ny),
                                    style = Stroke(width = 4.5f),
                                )
                            }
                        }
                    }
                }

                // 3. Draw all 3D candies & chocolate crates with real per-cell physics
                val swap = state.swapAnim
                val remainingFallFrac = (1f - state.fallProgress)
                for (r in 0 until sizeN) {
                    for (c in 0 until sizeN) {
                        val cell = grid.getOrNull(r)?.getOrNull(c) ?: continue
                        if (cell.id <= 0L) continue

                        var cx = (c + 0.5f) * cellSize
                        var cy = (r + 0.5f) * cellSize

                        // Swap interpolation offset (cubic ease / rubber-band)
                        if (swap != null) {
                            if (r == swap.r1 && c == swap.c1) {
                                cx += (swap.c2 - swap.c1) * cellSize * swap.progress
                                cy += (swap.r2 - swap.r1) * cellSize * swap.progress
                            } else if (r == swap.r2 && c == swap.c2) {
                                cx += (swap.c1 - swap.c2) * cellSize * swap.progress
                                cy += (swap.r1 - swap.r2) * cellSize * swap.progress
                            }
                        }

                        // Real per-cell gravity drop from exact source row / staggered top spawn
                        val distRows = state.fallDistances[cell.id] ?: 0f
                        val isMovingVert = distRows > 0f && state.fallProgress < 1f
                        if (isMovingVert) {
                            cy -= distRows * cellSize * remainingFallFrac
                        }

                        // Anticipation swell -> pop fade-out, or special spawn bounce, or idle hint pulse
                        val isClearing = (r to c) in state.clearingCells
                        val isNewSpecial = cell.id in state.spawnPopIds && state.spawnPopProgress < 1f
                        val baseScale = when {
                            isClearing -> {
                                val p = state.clearProgress
                                if (p < 0.3f) 1f + (p / 0.3f) * 0.26f
                                else (1.26f * (1f - (p - 0.3f) / 0.7f)).coerceAtLeast(0.04f)
                            }
                            isNewSpecial -> {
                                val p = state.spawnPopProgress
                                0.55f + 0.45f * p + sin(p * PI.toFloat()) * 0.32f
                            }
                            hint != null && (hint.first == (r to c) || hint.second == (r to c)) -> pulse
                            state.selectedCell == (r to c) -> 1.12f
                            else -> 1f
                        }
                        // Brief squash-and-stretch on landing (locked/ice tiles never squash)
                        val isFixed = cell.hasChocolate || cell.iceLayers > 0 || cell.isLocked
                        val sxFactor = when {
                            isMovingVert && !isFixed -> (1f - (distRows * 0.025f).coerceAtMost(0.10f))
                            state.landSquash > 0f && !isFixed -> 1f + state.landSquash
                            else -> 1f
                        }
                        val syFactor = when {
                            isMovingVert && !isFixed -> (1f + (distRows * 0.03f).coerceAtMost(0.12f))
                            state.landSquash > 0f && !isFixed -> 1f - state.landSquash
                            else -> 1f
                        }
                        val alpha = if (isClearing) {
                            if (state.clearProgress < 0.25f) 1f
                            else (1f - (state.clearProgress - 0.25f) / 0.75f).coerceIn(0f, 1f)
                        } else 1f

                        withTransform({
                            scale(sxFactor, syFactor, pivot = Offset(cx, cy + cellSize * 0.22f))
                        }) {
                            if (cell.hasChocolate) {
                                drawChocolateCrate(Offset(cx, cy), cellSize * 0.43f * baseScale, alpha)
                            } else {
                                draw3DCandy(
                                    center = Offset(cx, cy),
                                    radius = cellSize * 0.40f * baseScale,
                                    cell = cell,
                                    rainbowAngle = rainbowAngle,
                                    alpha = alpha,
                                )
                                if (cell.iceLayers > 0) {
                                    drawIceOverlay(
                                        center = Offset(cx, cy),
                                        halfSize = cellSize * 0.44f,
                                        layers = cell.iceLayers,
                                        alpha = alpha,
                                    )
                                }
                                if (cell.isLocked) {
                                    drawLockOverlay(
                                        center = Offset(cx, cy),
                                        halfSize = cellSize * 0.43f,
                                        alpha = alpha,
                                    )
                                }
                                cell.bombMovesLeft?.let { movesLeft ->
                                    drawCandyBombBadge(
                                        center = Offset(cx, cy),
                                        cellSize = cellSize,
                                        movesLeft = movesLeft,
                                        pulse = pulse,
                                        alpha = alpha,
                                        textMeasurer = textMeasurer,
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. Striped laser beams
                state.lasers.forEach { beam ->
                    val beamColor = Color(beam.colorArgb).copy(alpha = beam.life.coerceIn(0f, 1f))
                    val thickness = cellSize * 0.56f * beam.life
                    if (beam.isHorizontal) {
                        val cy = (beam.rowOrCol + 0.5f) * cellSize
                        drawRect(
                            brush = Brush.verticalGradient(
                                listOf(Color.Transparent, beamColor, Color.White, beamColor, Color.Transparent),
                                startY = cy - thickness,
                                endY = cy + thickness,
                            ),
                            topLeft = Offset(0f, cy - thickness),
                            size = Size(this.size.width, thickness * 2f),
                        )
                    } else {
                        val cx = (beam.rowOrCol + 0.5f) * cellSize
                        drawRect(
                            brush = Brush.horizontalGradient(
                                listOf(Color.Transparent, beamColor, Color.White, beamColor, Color.Transparent),
                                startX = cx - thickness,
                                endX = cx + thickness,
                            ),
                            topLeft = Offset(cx - thickness, 0f),
                            size = Size(thickness * 2f, this.size.height),
                        )
                    }
                }

                // 4b. Electric zigzag Rainbow Lightning Arcs
                state.lightningArcs.forEach { arc ->
                    val alpha = arc.life.coerceIn(0f, 1f)
                    val sx = (arc.fromCol + 0.5f) * cellSize
                    val sy = (arc.fromRow + 0.5f) * cellSize
                    val ex = (arc.toCol + 0.5f) * cellSize
                    val ey = (arc.toRow + 0.5f) * cellSize
                    val mx1 = sx + (ex - sx) * 0.33f + sin(rainbowAngle * 0.5f + arc.toRow) * cellSize * 0.24f
                    val my1 = sy + (ey - sy) * 0.33f + cos(rainbowAngle * 0.5f + arc.toCol) * cellSize * 0.24f
                    val mx2 = sx + (ex - sx) * 0.66f - cos(rainbowAngle * 0.6f + arc.toCol) * cellSize * 0.24f
                    val my2 = sy + (ey - sy) * 0.66f + sin(rainbowAngle * 0.6f + arc.toRow) * cellSize * 0.24f
                    val bolt = Path().apply {
                        moveTo(sx, sy)
                        lineTo(mx1, my1)
                        lineTo(mx2, my2)
                        lineTo(ex, ey)
                    }
                    drawPath(
                        bolt,
                        color = Color(arc.colorArgb).copy(alpha = alpha * 0.88f),
                        style = Stroke(width = 10f * alpha + 2f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                    drawPath(
                        bolt,
                        color = Color.White.copy(alpha = alpha),
                        style = Stroke(width = 4f * alpha + 1f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                }

                // 5. Shockwave explosion rings
                state.shockwaves.forEach { ring ->
                    val cx = (ring.col + 0.5f) * cellSize
                    val cy = (ring.row + 0.5f) * cellSize
                    val maxR = cellSize * 2.5f
                    val rNow = cellSize * 0.3f + maxR * ring.progress
                    drawCircle(
                        color = Color(ring.colorArgb).copy(alpha = (1f - ring.progress).coerceIn(0f, 1f)),
                        radius = rNow,
                        center = Offset(cx, cy),
                        style = Stroke(width = 12f * (1f - ring.progress) + 2f),
                    )
                }

                // 6. Confetti, sparkles, ice shards, golden chain links & chocolate crumbs
                state.particles.forEach { p ->
                    val px = p.x * this.size.width
                    val py = p.y * this.size.height
                    val pr = p.radius * this.size.width
                    val col = Color(p.colorArgb).copy(alpha = p.life.coerceIn(0f, 1f))
                    when (p.shape) {
                        ParticleShape.STAR -> {
                            rotate(degrees = p.rotation, pivot = Offset(px, py)) {
                                val star = Path().apply {
                                    moveTo(px, py - pr * 1.45f)
                                    quadraticTo(px, py, px + pr * 1.45f, py)
                                    quadraticTo(px, py, px, py + pr * 1.45f)
                                    quadraticTo(px, py, px - pr * 1.45f, py)
                                    quadraticTo(px, py, px, py - pr * 1.45f)
                                    close()
                                }
                                drawPath(star, color = col)
                            }
                        }
                        ParticleShape.ICE_SHARD -> {
                            rotate(degrees = p.rotation, pivot = Offset(px, py)) {
                                val shard = Path().apply {
                                    moveTo(px, py - pr * 1.55f)
                                    lineTo(px + pr * 0.85f, py + pr * 0.35f)
                                    lineTo(px - pr * 0.35f, py + pr * 1.15f)
                                    lineTo(px - pr * 0.90f, py - pr * 0.25f)
                                    close()
                                }
                                drawPath(shard, color = col)
                                drawPath(shard, color = Color.White.copy(alpha = p.life * 0.85f), style = Stroke(width = 1.6f))
                            }
                        }
                        ParticleShape.CHAIN_LINK -> {
                            rotate(degrees = p.rotation, pivot = Offset(px, py)) {
                                drawOval(
                                    color = Color(0xFF7A4B00).copy(alpha = p.life * 0.85f),
                                    topLeft = Offset(px - pr * 1.1f, py - pr * 0.65f),
                                    size = Size(pr * 2.2f, pr * 1.3f),
                                    style = Stroke(width = pr * 0.55f + 1.5f),
                                )
                                drawOval(
                                    color = col,
                                    topLeft = Offset(px - pr * 1.1f, py - pr * 0.65f),
                                    size = Size(pr * 2.2f, pr * 1.3f),
                                    style = Stroke(width = pr * 0.32f + 1f),
                                )
                            }
                        }
                        ParticleShape.CHOCO_CRUMB -> {
                            rotate(degrees = p.rotation, pivot = Offset(px, py)) {
                                drawRoundRect(
                                    color = col,
                                    topLeft = Offset(px - pr * 0.9f, py - pr * 0.7f),
                                    size = Size(pr * 1.8f, pr * 1.4f),
                                    cornerRadius = CornerRadius(pr * 0.35f),
                                )
                            }
                        }
                        ParticleShape.CIRCLE -> {
                            drawCircle(color = col, radius = pr, center = Offset(px, py))
                            drawCircle(color = Color.White.copy(alpha = p.life * 0.75f), radius = pr * 0.42f, center = Offset(px - pr * 0.26f, py - pr * 0.26f))
                        }
                    }
                }

                // 6b. Brief golden/rainbow impact flash overlay on big combos
                if (state.boardFlashAlpha > 0.01f) {
                    drawRect(
                        color = Color(0xFFFFF8E1).copy(alpha = state.boardFlashAlpha.coerceIn(0f, 0.6f)),
                        size = this.size,
                    )
                }

                // 7. Floating scaled score popups with pop curve
                state.popups.forEach { popup ->
                    val px = (popup.col + 0.5f) * cellSize
                    val py = (popup.row + 0.35f) * cellSize - cellSize * 1.25f * popup.progress
                    val alpha = (1f - (popup.progress * popup.progress)).coerceIn(0f, 1f)
                    val popCurve = if (popup.progress < 0.2f) 0.7f + (popup.progress / 0.2f) * 0.5f else 1.2f - (popup.progress - 0.2f) * 0.25f
                    val fontSp = (16f * popup.scale * popCurve).coerceIn(13f, 28f).sp
                    val measured = textMeasurer.measure(
                        text = popup.text,
                        style = TextStyle(
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = fontSp,
                        ),
                    )
                    val drawPos = Offset(
                        (px - measured.size.width / 2f).coerceIn(4f, this.size.width - measured.size.width - 4f),
                        py.coerceIn(4f, this.size.height - measured.size.height - 4f),
                    )
                    drawText(
                        measured,
                        color = Color(0xFF3A0059).copy(alpha = alpha * 0.92f),
                        topLeft = drawPos + Offset(2f, 2.5f),
                    )
                    drawText(
                        measured,
                        color = Color(popup.colorArgb).copy(alpha = alpha),
                        topLeft = drawPos,
                    )
                }

                // 8. Interactive tutorial animated swap guide arrow
                if (showTutorialArrow && hint != null && !state.isBusy) {
                    val (r1, c1) = hint.first
                    val (r2, c2) = hint.second
                    val sx = (c1 + 0.5f) * cellSize
                    val sy = (r1 + 0.5f) * cellSize
                    val ex = (c2 + 0.5f) * cellSize
                    val ey = (r2 + 0.5f) * cellSize
                    val slide = ((rainbowAngle % 120f) / 120f).coerceIn(0f, 1f)
                    val px = sx + (ex - sx) * slide
                    val py = sy + (ey - sy) * slide
                    drawLine(
                        color = Color.White.copy(alpha = 0.92f),
                        start = Offset(sx, sy),
                        end = Offset(ex, ey),
                        strokeWidth = 10f,
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = SugarGold.copy(alpha = 0.95f),
                        start = Offset(sx, sy),
                        end = Offset(ex, ey),
                        strokeWidth = 5f,
                        cap = StrokeCap.Round,
                    )
                    drawCircle(
                        color = Color.White,
                        radius = cellSize * 0.22f,
                        center = Offset(px, py),
                    )
                    drawCircle(
                        color = Color(0xFFFF2E93),
                        radius = cellSize * 0.14f,
                        center = Offset(px, py),
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawChocolateCrate(center: Offset, radius: Float, alpha: Float) {
    val tl = Offset(center.x - radius, center.y - radius)
    val sz = Size(radius * 2f, radius * 2f)
    // Soft drop shadow
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.32f * alpha),
        topLeft = tl + Offset(0f, radius * 0.14f),
        size = sz,
        cornerRadius = CornerRadius(radius * 0.30f),
    )
    // Milk chocolate 3D bevel base
    drawRoundRect(
        brush = Brush.verticalGradient(
            listOf(Color(0xFF8D4D2E).copy(alpha = alpha), Color(0xFF421C0D).copy(alpha = alpha)),
            startY = tl.y,
            endY = tl.y + sz.height,
        ),
        topLeft = tl,
        size = sz,
        cornerRadius = CornerRadius(radius * 0.28f),
    )
    // Raised wafer grid bars
    val inset = radius * 0.24f
    drawRoundRect(
        brush = Brush.linearGradient(
            listOf(Color(0xFFC27A4E).copy(alpha = alpha), Color(0xFF6B3219).copy(alpha = alpha)),
            start = tl,
            end = tl + Offset(sz.width, sz.height),
        ),
        topLeft = tl + Offset(inset, inset),
        size = Size(sz.width - inset * 2f, sz.height - inset * 2f),
        cornerRadius = CornerRadius(radius * 0.18f),
    )
    // Cross icing ribbons
    drawLine(
        color = Color(0xFFFFD8BA).copy(alpha = 0.55f * alpha),
        start = Offset(center.x - radius * 0.55f, center.y),
        end = Offset(center.x + radius * 0.55f, center.y),
        strokeWidth = radius * 0.12f,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = Color(0xFFFFD8BA).copy(alpha = 0.55f * alpha),
        start = Offset(center.x, center.y - radius * 0.55f),
        end = Offset(center.x, center.y + radius * 0.55f),
        strokeWidth = radius * 0.12f,
        cap = StrokeCap.Round,
    )
}

private fun DrawScope.drawIceOverlay(
    center: Offset,
    halfSize: Float,
    layers: Int,
    alpha: Float,
) {
    val tl = Offset(center.x - halfSize, center.y - halfSize)
    val sz = Size(halfSize * 2f, halfSize * 2f)
    val fillAlpha = if (layers >= 2) 0.62f else 0.38f
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFFE3FBFF).copy(alpha = (fillAlpha + 0.14f) * alpha),
                Color(0xFF4FC3F7).copy(alpha = fillAlpha * alpha),
                Color(0xFFB3F5FF).copy(alpha = (fillAlpha + 0.08f) * alpha),
            ),
            start = tl,
            end = tl + Offset(sz.width, sz.height),
        ),
        topLeft = tl,
        size = sz,
        cornerRadius = CornerRadius(halfSize * 0.36f),
    )
    drawRoundRect(
        color = Color.White.copy(alpha = (if (layers >= 2) 0.92f else 0.72f) * alpha),
        topLeft = tl,
        size = sz,
        cornerRadius = CornerRadius(halfSize * 0.36f),
        style = Stroke(width = if (layers >= 2) 4.2f else 2.5f),
    )
    // Glossy diagonal frost shine
    drawLine(
        color = Color.White.copy(alpha = 0.78f * alpha),
        start = Offset(center.x - halfSize * 0.60f, center.y - halfSize * 0.20f),
        end = Offset(center.x - halfSize * 0.15f, center.y - halfSize * 0.65f),
        strokeWidth = halfSize * 0.14f,
        cap = StrokeCap.Round,
    )
    if (layers == 1) {
        // Fracture crack lines on thinned ice
        val crack = Path().apply {
            moveTo(center.x - halfSize * 0.1f, center.y - halfSize * 0.62f)
            lineTo(center.x + halfSize * 0.08f, center.y - halfSize * 0.1f)
            lineTo(center.x - halfSize * 0.22f, center.y + halfSize * 0.35f)
            moveTo(center.x + halfSize * 0.08f, center.y - halfSize * 0.1f)
            lineTo(center.x + halfSize * 0.50f, center.y + halfSize * 0.22f)
        }
        drawPath(
            crack,
            color = Color.White.copy(alpha = 0.85f * alpha),
            style = Stroke(width = 2.6f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    } else {
        // Double-layer crystal diamond badge
        val d = halfSize * 0.22f
        val diamond = Path().apply {
            moveTo(center.x + halfSize * 0.52f, center.y + halfSize * 0.52f - d)
            lineTo(center.x + halfSize * 0.52f + d, center.y + halfSize * 0.52f)
            lineTo(center.x + halfSize * 0.52f, center.y + halfSize * 0.52f + d)
            lineTo(center.x + halfSize * 0.52f - d, center.y + halfSize * 0.52f)
            close()
        }
        drawPath(diamond, color = Color.White.copy(alpha = 0.90f * alpha))
    }
}

private fun DrawScope.draw3DCandy(
    center: Offset,
    radius: Float,
    cell: CandyCell,
    rainbowAngle: Float,
    alpha: Float,
) {
    // Ground contact shadow for rich 3D elevation
    drawOval(
        color = Color(0xFF23003D).copy(alpha = 0.28f * alpha),
        topLeft = Offset(center.x - radius * 0.85f, center.y + radius * 0.55f),
        size = Size(radius * 1.7f, radius * 0.52f),
    )

    // Special Rainbow Color Bomb (rotating cosmic disco truffle!)
    if (cell.special == SpecialType.RAINBOW) {
        rotate(degrees = rainbowAngle, pivot = center) {
            drawCircle(
                brush = Brush.sweepGradient(
                    listOf(
                        CandyRedCore, CandyOrangeCore, CandyYellowCore,
                        CandyGreenCore, CandyBlueCore, CandyPurpleCore, CandyRedCore,
                    ),
                    center = center,
                ),
                radius = radius * 1.04f,
                center = center,
                alpha = alpha,
            )
        }
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color.White.copy(alpha = 0.9f * alpha), Color(0xFF2C0E4F).copy(alpha = 0.45f * alpha)),
                center = Offset(center.x - radius * 0.30f, center.y - radius * 0.30f),
                radius = radius * 1.1f,
            ),
            radius = radius * 0.94f,
            center = center,
        )
        // Sparkling sprinkles
        for (i in 0 until 6) {
            val a = (rainbowAngle * PI / 180.0) + i * (PI / 3.0)
            val sx = center.x + (cos(a) * radius * 0.58f).toFloat()
            val sy = center.y + (sin(a) * radius * 0.58f).toFloat()
            drawCircle(Color.White.copy(alpha = alpha), radius = radius * 0.13f, center = Offset(sx, sy))
        }
        return
    }

    val (core, dark, glow) = when (cell.color) {
        CandyColor.RED -> Triple(CandyRedCore, CandyRedDark, CandyRedGlow)
        CandyColor.BLUE -> Triple(CandyBlueCore, CandyBlueDark, CandyBlueGlow)
        CandyColor.GREEN -> Triple(CandyGreenCore, CandyGreenDark, CandyGreenGlow)
        CandyColor.YELLOW -> Triple(CandyYellowCore, CandyYellowDark, CandyYellowGlow)
        CandyColor.PURPLE -> Triple(CandyPurpleCore, CandyPurpleDark, CandyPurpleGlow)
        CandyColor.ORANGE -> Triple(CandyOrangeCore, CandyOrangeDark, CandyOrangeGlow)
    }

    val fillBrush = Brush.radialGradient(
        colors = listOf(glow.copy(alpha = alpha), core.copy(alpha = alpha), dark.copy(alpha = alpha)),
        center = Offset(center.x - radius * 0.30f, center.y - radius * 0.32f),
        radius = radius * 1.55f,
    )

    // Sculpt distinct 3D silhouette for each candy flavor
    val shapePath = when (cell.color) {
        CandyColor.RED -> heartPath(center, radius * 1.04f)
        CandyColor.BLUE -> dropDiamondPath(center, radius * 1.05f)
        CandyColor.GREEN -> roundedSquarePath(center, radius * 0.95f)
        CandyColor.YELLOW -> polygonPath(center, radius * 1.04f, sides = 6, rotationDeg = 30f)
        CandyColor.PURPLE -> pillBlobPath(center, radius)
        CandyColor.ORANGE -> null
    }

    if (shapePath != null) {
        // Bevel rim shadow
        withTransform({ translate(0f, radius * 0.10f) }) {
            drawPath(shapePath, color = dark.copy(alpha = 0.85f * alpha))
        }
        drawPath(shapePath, brush = fillBrush)
        drawPath(
            shapePath,
            color = Color.White.copy(alpha = 0.38f * alpha),
            style = Stroke(width = radius * 0.09f, join = StrokeJoin.Round),
        )
    } else {
        drawCircle(color = dark.copy(alpha = 0.85f * alpha), radius = radius, center = center + Offset(0f, radius * 0.10f))
        drawCircle(brush = fillBrush, radius = radius, center = center)
        drawCircle(color = Color.White.copy(alpha = 0.38f * alpha), radius = radius, center = center, style = Stroke(width = radius * 0.08f))
    }

    // Thick glossy specular reflection crescent (3D Max jelly shine!)
    drawOval(
        brush = Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.85f * alpha), Color.White.copy(alpha = 0.05f)),
            startY = center.y - radius * 0.72f,
            endY = center.y - radius * 0.05f,
        ),
        topLeft = Offset(center.x - radius * 0.56f, center.y - radius * 0.68f),
        size = Size(radius * 0.88f, radius * 0.44f),
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.90f * alpha),
        radius = radius * 0.13f,
        center = Offset(center.x + radius * 0.25f, center.y - radius * 0.42f),
    )

    // Special Power Candy overlays with lively pulsing shine!
    val shimmer = 0.78f + 0.22f * sin(rainbowAngle * PI / 90.0).toFloat()
    when (cell.special) {
        SpecialType.STRIPED_H -> {
            drawCircle(
                color = Color.White.copy(alpha = 0.26f * shimmer * alpha),
                radius = radius * 1.06f,
                center = center,
            )
            for (dy in listOf(-0.34f, 0f, 0.34f)) {
                drawLine(
                    color = Color.White.copy(alpha = (0.72f + 0.25f * shimmer) * alpha),
                    start = Offset(center.x - radius * 0.84f, center.y + radius * dy),
                    end = Offset(center.x + radius * 0.84f, center.y + radius * dy),
                    strokeWidth = radius * 0.16f,
                    cap = StrokeCap.Round,
                )
            }
        }
        SpecialType.STRIPED_V -> {
            drawCircle(
                color = Color.White.copy(alpha = 0.26f * shimmer * alpha),
                radius = radius * 1.06f,
                center = center,
            )
            for (dx in listOf(-0.34f, 0f, 0.34f)) {
                drawLine(
                    color = Color.White.copy(alpha = (0.72f + 0.25f * shimmer) * alpha),
                    start = Offset(center.x + radius * dx, center.y - radius * 0.84f),
                    end = Offset(center.x + radius * dx, center.y + radius * 0.84f),
                    strokeWidth = radius * 0.16f,
                    cap = StrokeCap.Round,
                )
            }
        }
        SpecialType.WRAPPED -> {
            drawRoundRect(
                color = SugarGoldLight.copy(alpha = (0.70f + 0.28f * shimmer) * alpha),
                topLeft = Offset(center.x - radius * 1.06f, center.y - radius * 1.06f),
                size = Size(radius * 2.12f, radius * 2.12f),
                cornerRadius = CornerRadius(radius * 0.36f),
                style = Stroke(width = radius * 0.20f),
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.65f * shimmer * alpha),
                topLeft = Offset(center.x - radius * 0.90f, center.y - radius * 0.90f),
                size = Size(radius * 1.80f, radius * 1.80f),
                cornerRadius = CornerRadius(radius * 0.30f),
                style = Stroke(width = radius * 0.08f),
            )
            // Sparkling corner stars
            val spR = radius * 0.22f * shimmer
            listOf(-0.88f to -0.88f, 0.88f to 0.88f).forEach { (ox, oy) ->
                drawCircle(Color.White.copy(alpha = 0.9f * alpha), radius = spR, center = Offset(center.x + radius * ox, center.y + radius * oy))
            }
        }
        else -> Unit
    }
}

private fun heartPath(c: Offset, r: Float): Path = Path().apply {
    moveTo(c.x, c.y + r * 0.86f)
    cubicTo(c.x - r * 1.15f, c.y + r * 0.25f, c.x - r * 1.10f, c.y - r * 0.95f, c.x, c.y - r * 0.30f)
    cubicTo(c.x + r * 1.10f, c.y - r * 0.95f, c.x + r * 1.15f, c.y + r * 0.25f, c.x, c.y + r * 0.86f)
    close()
}

private fun dropDiamondPath(c: Offset, r: Float): Path = Path().apply {
    moveTo(c.x, c.y - r * 0.98f)
    quadraticTo(c.x + r * 0.92f, c.y - r * 0.12f, c.x + r * 0.72f, c.y + r * 0.45f)
    quadraticTo(c.x, c.y + r * 1.08f, c.x - r * 0.72f, c.y + r * 0.45f)
    quadraticTo(c.x - r * 0.92f, c.y - r * 0.12f, c.x, c.y - r * 0.98f)
    close()
}

private fun roundedSquarePath(c: Offset, r: Float): Path = Path().apply {
    addRoundRect(
        androidx.compose.ui.geometry.RoundRect(
            left = c.x - r,
            top = c.y - r,
            right = c.x + r,
            bottom = c.y + r,
            cornerRadius = CornerRadius(r * 0.48f),
        )
    )
}

private fun pillBlobPath(c: Offset, r: Float): Path = Path().apply {
    addRoundRect(
        androidx.compose.ui.geometry.RoundRect(
            left = c.x - r * 0.86f,
            top = c.y - r * 0.98f,
            right = c.x + r * 0.86f,
            bottom = c.y + r * 0.98f,
            cornerRadius = CornerRadius(r * 0.82f),
        )
    )
}

private fun polygonPath(c: Offset, r: Float, sides: Int, rotationDeg: Float): Path = Path().apply {
    for (i in 0 until sides) {
        val angle = ((i * 360f / sides) + rotationDeg) * PI / 180.0
        val x = c.x + (cos(angle) * r).toFloat()
        val y = c.y + (sin(angle) * r).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

private fun DrawScope.drawLockOverlay(
    center: Offset,
    halfSize: Float,
    alpha: Float,
) {
    val gold = Color(0xFFFFD53D).copy(alpha = 0.92f * alpha)
    val darkGold = Color(0xFF7A4B00).copy(alpha = 0.88f * alpha)
    val r = halfSize * 0.92f
    // Criss-crossing metallic chains
    drawLine(darkGold, Offset(center.x - r, center.y - r), Offset(center.x + r, center.y + r), strokeWidth = 10f, cap = StrokeCap.Round)
    drawLine(darkGold, Offset(center.x + r, center.y - r), Offset(center.x - r, center.y + r), strokeWidth = 10f, cap = StrokeCap.Round)
    drawLine(gold, Offset(center.x - r, center.y - r), Offset(center.x + r, center.y + r), strokeWidth = 5.5f, cap = StrokeCap.Round)
    drawLine(gold, Offset(center.x + r, center.y - r), Offset(center.x - r, center.y + r), strokeWidth = 5.5f, cap = StrokeCap.Round)
    // Center miniature padlock emblem
    val bodyW = halfSize * 0.56f
    val bodyH = halfSize * 0.44f
    val bodyTop = center.y - bodyH * 0.35f
    drawArc(
        color = gold,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(center.x - bodyW * 0.34f, bodyTop - bodyH * 0.55f),
        size = Size(bodyW * 0.68f, bodyH * 0.88f),
        style = Stroke(width = 4.5f, cap = StrokeCap.Round),
    )
    drawRoundRect(
        color = darkGold,
        topLeft = Offset(center.x - bodyW / 2f - 1.5f, bodyTop - 1.5f),
        size = Size(bodyW + 3f, bodyH + 3f),
        cornerRadius = CornerRadius(6f),
    )
    drawRoundRect(
        color = gold,
        topLeft = Offset(center.x - bodyW / 2f, bodyTop),
        size = Size(bodyW, bodyH),
        cornerRadius = CornerRadius(5f),
    )
    drawCircle(
        color = darkGold,
        radius = bodyW * 0.12f,
        center = Offset(center.x, bodyTop + bodyH * 0.5f),
    )
}

private fun DrawScope.drawCandyBombBadge(
    center: Offset,
    cellSize: Float,
    movesLeft: Int,
    pulse: Float,
    alpha: Float,
    textMeasurer: androidx.compose.ui.text.TextMeasurer,
) {
    val urgent = movesLeft <= 3
    val badgeR = cellSize * 0.23f * (if (urgent) pulse else 1f)
    val badgeCenter = Offset(center.x + cellSize * 0.21f, center.y + cellSize * 0.20f)
    // Dark rim + glowing core
    drawCircle(
        color = Color(0xFF2B000A).copy(alpha = 0.92f * alpha),
        radius = badgeR + 2.5f,
        center = badgeCenter,
    )
    drawCircle(
        color = (if (urgent) Color(0xFFFF1744) else Color(0xFFFF6D00)).copy(alpha = alpha),
        radius = badgeR,
        center = badgeCenter,
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.45f * alpha),
        radius = badgeR * 0.35f,
        center = badgeCenter - Offset(badgeR * 0.28f, badgeR * 0.28f),
    )
    val measured = textMeasurer.measure(
        text = "$movesLeft",
        style = TextStyle(
            fontFamily = FredokaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (cellSize * 0.24f).coerceIn(10f, 16f).sp,
        ),
    )
    drawText(
        measured,
        color = Color.White.copy(alpha = alpha),
        topLeft = Offset(
            badgeCenter.x - measured.size.width / 2f,
            badgeCenter.y - measured.size.height / 2f,
        ),
    )
}
