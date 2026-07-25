package com.cool2048.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cool2048.core.Direction
import com.cool2048.core.TileEvent
import com.cool2048.fx.HapticsManager
import com.cool2048.fx.SoundManager
import com.cool2048.theme.GameTheme
import com.cool2048.theme.Themes
import kotlin.math.abs
import kotlin.math.log2
import kotlin.math.max

@Composable
fun GameScreen(vm: GameViewModel) {
    val state by vm.ui.collectAsState()
    val theme = Themes.byId(state.themeId)
    val context = LocalContext.current
    val sound = remember { SoundManager() }
    val haptics = remember { HapticsManager(context) }
    DisposableEffect(Unit) { onDispose { sound.release() } }
    LaunchedEffect(state.soundOn) { sound.enabled = state.soundOn }
    LaunchedEffect(state.hapticsOn) { haptics.enabled = state.hapticsOn }

    // 移动/合并音效与震动
    LaunchedEffect(state.moveCounter) {
        if (state.moveCounter > 0) {
            sound.onMove()
            haptics.onMove()
            if (state.combo > 0) {
                val maxMerge = state.lastMoveEvents
                    .filterIsInstance<TileEvent.Merged>()
                    .maxOfOrNull { it.value } ?: 2
                if (maxMerge >= 256) sound.onBigMerge(state.combo) else sound.onMerge(state.combo)
                haptics.onMerge(log2(maxMerge.toFloat()).toInt())
            }
        }
    }
    // 无效滑动：撞墙音 + 双震
    LaunchedEffect(state.invalidMoveCounter) {
        if (state.invalidMoveCounter > 0) {
            sound.onInvalid()
            haptics.onInvalid()
        }
    }
    // 成就解锁：风铃 + 轻震
    LaunchedEffect(state.newAchievement?.id) {
        if (state.newAchievement != null) {
            sound.onAchievement()
            haptics.onAchievement()
        }
    }
    // 计时模式最后 10 秒滴答
    LaunchedEffect(state.timeLeftSec) {
        if (state.mode == GameMode.TIMED && state.timeLeftSec in 1..10 && !state.gameOver) {
            sound.onTick()
        }
    }
    LaunchedEffect(state.won) { if (state.won && !state.wonDialogSeen) sound.onWin() }
    LaunchedEffect(state.gameOver) {
        if (state.gameOver) {
            sound.onLose()
            haptics.onGameOver()
        }
    }

    var showSettings by remember { mutableStateOf(false) }
    val shakeX = rememberShake(state)

    Box(
        Modifier
            .fillMaxSize()
            .background(theme.backgroundBrush)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .swipeDetector(vm)
    ) {
        Column(
            Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TopBar(state, theme, onSettings = { showSettings = true })
            Spacer(Modifier.height(12.dp))
            ScoreHud(
                state, vm,
                onUndoClick = { sound.onUndo(); vm.undo() },
                onNewGameClick = { sound.onButton(); vm.newGame() }
            )
            Spacer(Modifier.height(16.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .graphicsLayer { translationX = shakeX }
            ) {
                GameBoard(state, theme, Modifier.fillMaxWidth())
            }
            if (state.mode == GameMode.AI_DEMO) {
                Spacer(Modifier.height(12.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { if (state.aiPlaying) vm.stopAi() else vm.startAi() },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (state.aiPlaying) "⏸ 暂停 AI" else "▶ 启动 AI")
                    }
                    listOf(600L to "慢", 350L to "中", 150L to "快").forEach { (ms, label) ->
                        FilterChip(
                            selected = state.aiDelayMs == ms,
                            onClick = { vm.setAiDelay(ms) },
                            label = { Text(label) }
                        )
                    }
                }
                Text(
                    "滑动屏幕可随时接管",
                    style = MaterialTheme.typography.bodySmall,
                    color = theme.contentColor,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
        AchievementBanner(state, vm, Modifier.align(Alignment.TopCenter).padding(top = 8.dp))
    }

    if (showSettings) SettingsSheet(state, vm) { showSettings = false }
    GameDialogs(state, vm)
}

@Composable
private fun TopBar(state: GameUiState, theme: GameTheme, onSettings: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column {
            Text("2048", fontSize = 32.sp, fontWeight = FontWeight.Black, color = theme.contentColor)
            Text(
                "${state.mode.displayName} · ${state.gridSize}×${state.gridSize}",
                style = MaterialTheme.typography.bodySmall,
                color = theme.contentColor
            )
        }
        Spacer(Modifier.weight(1f))
        if (state.mode == GameMode.TIMED) {
            Text(
                "⏱ ${state.timeLeftSec}s",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = theme.contentColor
            )
        }
        IconButton(onClick = onSettings) {
            Icon(Icons.Default.Settings, contentDescription = "设置", tint = theme.contentColor)
        }
    }
}

@Composable
private fun ScoreHud(
    state: GameUiState,
    vm: GameViewModel,
    onUndoClick: () -> Unit,
    onNewGameClick: () -> Unit
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ScoreCard("得分", state.score, state.scoreDelta, state.moveCounter, Modifier.weight(1f))
        ScoreCard("最高", state.best, 0, 0L, Modifier.weight(1f))
        OutlinedButton(onClick = onUndoClick, enabled = state.canUndo) { Text("悔棋") }
        Button(onClick = onNewGameClick) { Text("新局") }
    }
}

@Composable
private fun ScoreCard(label: String, value: Int, delta: Int, moveCounter: Long, modifier: Modifier) {
    val deltaAlpha = remember { Animatable(0f) }
    LaunchedEffect(moveCounter) {
        if (delta > 0) {
            deltaAlpha.snapTo(1f)
            deltaAlpha.animateTo(0f, tween(900))
        }
    }
    Card(modifier) {
        Box(Modifier.fillMaxWidth().padding(8.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(label, style = MaterialTheme.typography.labelSmall)
                Text("$value", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            if (deltaAlpha.value > 0f && delta > 0) {
                Text(
                    "+$delta",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .graphicsLayer {
                            alpha = deltaAlpha.value
                            translationY = -40f * (1f - deltaAlpha.value)
                        }
                )
            }
        }
    }
}

/** 滑动手势识别：阈值 40dp，取主轴方向。 */
private fun Modifier.swipeDetector(vm: GameViewModel): Modifier = composed {
    val threshold = with(LocalDensity.current) { 40.dp.toPx() }
    pointerInput(Unit) {
        var totalX = 0f
        var totalY = 0f
        detectDragGestures(
            onDragStart = { totalX = 0f; totalY = 0f },
            onDragEnd = {
                if (max(abs(totalX), abs(totalY)) > threshold) {
                    val dir = if (abs(totalX) > abs(totalY)) {
                        if (totalX > 0) Direction.RIGHT else Direction.LEFT
                    } else {
                        if (totalY > 0) Direction.DOWN else Direction.UP
                    }
                    vm.onSwipe(dir)
                }
            }
        ) { change, dragAmount ->
            change.consume()
            totalX += dragAmount.x
            totalY += dragAmount.y
        }
    }
}
