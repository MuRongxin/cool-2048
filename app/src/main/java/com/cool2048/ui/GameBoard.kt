package com.cool2048.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cool2048.theme.GameTheme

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

@Composable
private fun ParticleOverlay(state: GameUiState, theme: GameTheme, cell: Dp, gap: Dp) {
    // Task 12 替换为真实粒子系统
}
