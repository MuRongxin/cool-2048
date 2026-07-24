package com.cool2048.core

data class Tile(val id: Long, val value: Int, val row: Int, val col: Int)

sealed interface TileEvent {
    data class Moved(val id: Long, val toRow: Int, val toCol: Int) : TileEvent
    data class Merged(
        val consumedIds: Pair<Long, Long>,
        val newId: Long,
        val value: Int,
        val row: Int,
        val col: Int
    ) : TileEvent
    data class Spawned(val id: Long, val value: Int, val row: Int, val col: Int) : TileEvent
}

data class MoveResult(
    val events: List<TileEvent>,
    val scoreDelta: Int,
    val mergeCount: Int,
    val moved: Boolean,
    val gameOver: Boolean,
    val wonJustNow: Boolean
)

data class GameSnapshot(
    val tiles: List<Tile>,
    val score: Int,
    val gameOver: Boolean,
    val won: Boolean,
    val nextId: Long
)
