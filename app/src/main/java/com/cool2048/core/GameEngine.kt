package com.cool2048.core

import kotlin.random.Random

class GameEngine(
    val gridSize: Int = 4,
    private val random: Random = Random.Default
) {
    var tiles: List<Tile> = emptyList(); private set
    var score: Int = 0; private set
    var gameOver: Boolean = false; private set
    var won: Boolean = false; private set
    private var nextId = 1L
    private val history = ArrayDeque<GameSnapshot>()

    fun newGame() {
        tiles = emptyList()
        score = 0
        gameOver = false
        won = false
        history.clear()
        spawn()
        spawn()
    }

    fun snapshot() = GameSnapshot(tiles, score, gameOver, won, nextId)

    fun restore(s: GameSnapshot) {
        tiles = s.tiles
        score = s.score
        gameOver = s.gameOver || !canMove()
        won = s.won
        nextId = s.nextId
        history.clear()
    }

    fun canUndo(): Boolean = history.isNotEmpty()

    fun undo(): Boolean {
        val s = history.removeLastOrNull() ?: return false
        tiles = s.tiles
        score = s.score
        gameOver = s.gameOver
        won = s.won
        nextId = s.nextId
        return true
    }

    fun gridValues(): List<List<Int>> {
        val g = MutableList(gridSize) { MutableList(gridSize) { 0 } }
        for (t in tiles) g[t.row][t.col] = t.value
        return g
    }

    fun canMove(): Boolean = GameLogic.canMove(gridValues())

    fun move(dir: Direction): MoveResult {
        if (gameOver) {
            return MoveResult(emptyList(), 0, 0, moved = false, gameOver = true, wonJustNow = false)
        }
        val before = snapshot()
        val events = mutableListOf<TileEvent>()
        val newTiles = mutableListOf<Tile>()
        var scoreDelta = 0
        var mergeCount = 0

        for (lineIndex in 0 until gridSize) {
            val coords = GameLogic.lineCoords(gridSize, dir, lineIndex)
            val lineTiles = coords.mapNotNull { (r, c) ->
                tiles.firstOrNull { it.row == r && it.col == c }
            }
            var target = 0
            var i = 0
            while (i < lineTiles.size) {
                val cur = lineTiles[i]
                val (tr, tc) = coords[target]
                if (i + 1 < lineTiles.size && lineTiles[i + 1].value == cur.value) {
                    val nxt = lineTiles[i + 1]
                    val merged = Tile(nextId++, cur.value * 2, tr, tc)
                    events += TileEvent.Merged(cur.id to nxt.id, merged.id, merged.value, tr, tc)
                    scoreDelta += merged.value
                    mergeCount++
                    newTiles += merged
                    i += 2
                } else {
                    if (cur.row != tr || cur.col != tc) {
                        events += TileEvent.Moved(cur.id, tr, tc)
                    }
                    newTiles += cur.copy(row = tr, col = tc)
                    i += 1
                }
                target++
            }
        }

        if (events.isEmpty()) {
            gameOver = !canMove()
            return MoveResult(emptyList(), 0, 0, moved = false, gameOver = gameOver, wonJustNow = false)
        }

        history.addLast(before)
        tiles = newTiles
        score += scoreDelta
        spawn()?.let { events += TileEvent.Spawned(it.id, it.value, it.row, it.col) }
        val wonJustNow = !won && tiles.any { it.value >= 2048 }
        if (wonJustNow) won = true
        gameOver = !canMove()
        return MoveResult(events, scoreDelta, mergeCount, moved = true, gameOver = gameOver, wonJustNow = wonJustNow)
    }

    private fun spawn(): Tile? {
        val empty = GameLogic.emptyCells(gridValues())
        if (empty.isEmpty()) return null
        val (r, c) = empty.random(random)
        val t = Tile(nextId++, if (random.nextFloat() < 0.9f) 2 else 4, r, c)
        tiles = tiles + t
        return t
    }
}
