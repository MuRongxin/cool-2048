package com.cool2048.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cool2048.core.TileEvent
import com.cool2048.theme.GameTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.log2
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.flow.first

@Composable
fun GameBoard(state: GameUiState, theme: GameTheme, modifier: Modifier = Modifier) {
    val n = state.gridSize
    BoxWithConstraints(
        modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(14.dp))
            .background(theme.boardColor)
    ) {
        val gap = 8.dp
        val cell = (maxWidth - gap * (n + 1)) / n

        // 空格底
        for (r in 0 until n) {
            for (c in 0 until n) {
                Box(
                    Modifier
                        .offset(x = gap + (cell + gap) * c, y = gap + (cell + gap) * r)
                        .size(cell)
                        .clip(RoundedCornerShape(theme.tileCorner))
                        .background(theme.emptyCellColor)
                )
            }
        }

        // 方块
        state.tiles.forEach { t -> key(t.id) { AnimatedTile(t, cell, gap, theme) } }

        // 粒子叠加层（Task 12 实现）
        ParticleOverlay(state, theme, cell, gap)
    }
}

@Composable
private fun AnimatedTile(t: UiTile, cell: Dp, gap: Dp, theme: GameTheme) {
    val x by animateDpAsState(gap + (cell + gap) * t.col, tween(120), label = "x")
    val y by animateDpAsState(gap + (cell + gap) * t.row, tween(120), label = "y")
    val scale = remember(t.id) { Animatable(if (t.spawned) 0f else 1f) }

    LaunchedEffect(t.id) {
        if (t.spawned) {
            scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        }
    }
    LaunchedEffect(t.merged) {
        if (t.merged) {
            scale.animateTo(1.25f, tween(70))
            scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        }
    }

    val shape = RoundedCornerShape(theme.tileCorner)
    val textColor = theme.tileTextColor(t.value)
    val borderColor = theme.tileBorder(t.value)
    Box(
        modifier = Modifier
            .offset(x, y)
            .size(cell)
            .graphicsLayer { scaleX = scale.value; scaleY = scale.value }
            .shadow(theme.glowFor(t.value), shape, clip = false, ambientColor = textColor, spotColor = textColor)
            .clip(shape)
            .background(theme.tileColor(t.value))
            .then(if (borderColor != null) Modifier.border(2.dp, borderColor, shape) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "${t.value}",
            color = textColor,
            fontWeight = FontWeight.ExtraBold,
            fontSize = when {
                t.value < 100 -> (cell.value * 0.42).sp
                t.value < 1000 -> (cell.value * 0.34).sp
                else -> (cell.value * 0.27).sp
            }
        )
    }
}

private data class Particle(
    var x: Float,
    var y: Float,
    val vx: Float,
    var vy: Float,
    var age: Int,
    val maxAge: Int,
    val color: Color,
    val size: Float
)

@Composable
private fun ParticleOverlay(state: GameUiState, theme: GameTheme, cell: Dp, gap: Dp) {
    val particles = remember { mutableStateListOf<Particle>() }
    val density = LocalDensity.current

    // 每次成功移动后，在各合并点爆发粒子
    LaunchedEffect(state.moveCounter) {
        if (state.moveCounter == 0L) return@LaunchedEffect
        val cellPx = with(density) { cell.toPx() }
        val gapPx = with(density) { gap.toPx() }
        state.lastMoveEvents.filterIsInstance<TileEvent.Merged>().forEach { m ->
            val cx = gapPx + (cellPx + gapPx) * m.col + cellPx / 2
            val cy = gapPx + (cellPx + gapPx) * m.row + cellPx / 2
            val count = (6 + log2(m.value.toFloat())).toInt().coerceIn(6, 24)
            repeat(count) {
                val angle = Random.nextDouble(0.0, 2 * PI)
                val speed = 4f + Random.nextFloat() * 10f
                particles += Particle(
                    x = cx, y = cy,
                    vx = (cos(angle) * speed).toFloat(),
                    vy = (sin(angle) * speed).toFloat() - 4f,
                    age = 0, maxAge = 22 + Random.nextInt(14),
                    color = theme.particleColors.random(),
                    size = 4f + Random.nextFloat() * 8f
                )
            }
        }
    }

    // 帧循环：有粒子时逐帧更新，空时挂起等待新爆发
    LaunchedEffect(Unit) {
        while (true) {
            if (particles.isEmpty()) {
                snapshotFlow { particles.isNotEmpty() }.first { it }
            }
            withFrameMillis {
                particles.forEach { p ->
                    p.x += p.vx
                    p.y += p.vy
                    p.vy += 0.5f
                    p.age++
                }
                particles.removeAll { it.age >= it.maxAge }
            }
        }
    }

    Canvas(Modifier.fillMaxSize()) {
        particles.forEach { p ->
            val alpha = 1f - p.age.toFloat() / p.maxAge
            drawCircle(p.color, radius = p.size * alpha, center = Offset(p.x, p.y), alpha = alpha)
        }
    }
}
