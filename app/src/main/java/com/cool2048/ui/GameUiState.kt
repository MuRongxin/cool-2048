package com.cool2048.ui

import com.cool2048.core.TileEvent

data class UiTile(
    val id: Long,
    val value: Int,
    val row: Int,
    val col: Int,
    val spawned: Boolean = false,
    val merged: Boolean = false
)

data class GameUiState(
    val gridSize: Int = 4,
    val tiles: List<UiTile> = emptyList(),
    val score: Int = 0,
    val best: Int = 0,
    val gameOver: Boolean = false,
    val won: Boolean = false,
    val wonDialogSeen: Boolean = false,
    val mode: GameMode = GameMode.CLASSIC,
    val themeId: String = "neon",
    val soundOn: Boolean = true,
    val hapticsOn: Boolean = true,
    val canUndo: Boolean = false,
    val timeLeftSec: Int = 180,
    val aiPlaying: Boolean = false,
    /** AI 演示每步间隔（毫秒），可在设置中调节。 */
    val aiDelayMs: Long = 350,
    val lastMoveEvents: List<TileEvent> = emptyList(),
    val combo: Int = 0,
    val scoreDelta: Int = 0,
    val newAchievement: AchievementDef? = null,
    /** 每成功移动一次 +1，UI 用它触发粒子/音效/飘字。 */
    val moveCounter: Long = 0,
    /** 每次无效滑动 +1，UI 用它触发"撞墙"音效与震动。 */
    val invalidMoveCounter: Long = 0
)
