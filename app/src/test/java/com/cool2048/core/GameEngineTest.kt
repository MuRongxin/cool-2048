package com.cool2048.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameEngineTest {

    private fun engineWith(grid: List<List<Int>>, size: Int = 4): GameEngine {
        val e = GameEngine(size, Random(42))
        var id = 1L
        val tiles = mutableListOf<Tile>()
        for (r in grid.indices) for (c in grid.indices) {
            if (grid[r][c] != 0) tiles += Tile(id++, grid[r][c], r, c)
        }
        e.restore(GameSnapshot(tiles, score = 0, gameOver = false, won = false, nextId = id))
        return e
    }

    @Test
    fun `newGame spawns two tiles with zero score`() {
        val e = GameEngine(4, Random(1))
        e.newGame()
        assertEquals(2, e.tiles.size)
        assertEquals(0, e.score)
        assertFalse(e.gameOver)
    }

    @Test
    fun `move left merges and reports events`() {
        val e = engineWith(listOf(
            listOf(2, 2, 0, 0),
            listOf(0, 0, 0, 0),
            listOf(0, 0, 0, 0),
            listOf(0, 0, 0, 0)
        ))
        val result = e.move(Direction.LEFT)
        assertTrue(result.moved)
        assertEquals(4, result.scoreDelta)
        assertEquals(1, result.mergeCount)
        assertEquals(1, result.events.filterIsInstance<TileEvent.Merged>().size)
        // 合并成 1 块 + 新生成 1 块 = 2 块
        assertEquals(2, e.tiles.size)
        assertEquals(4, e.score)
    }

    @Test
    fun `invalid move returns moved false and spawns nothing`() {
        val e = engineWith(listOf(
            listOf(2, 4, 8, 16),
            listOf(4, 8, 16, 32),
            listOf(8, 16, 32, 64),
            listOf(16, 32, 64, 128)
        ))
        val before = e.tiles.size
        val result = e.move(Direction.LEFT)
        assertFalse(result.moved)
        assertEquals(before, e.tiles.size)
        assertFalse(e.canUndo())
    }

    @Test
    fun `wonJustNow fires when 2048 first appears`() {
        val e = engineWith(listOf(
            listOf(1024, 1024, 0, 0),
            listOf(0, 0, 0, 0),
            listOf(0, 0, 0, 0),
            listOf(0, 0, 0, 0)
        ))
        val result = e.move(Direction.LEFT)
        assertTrue(result.wonJustNow)
        assertTrue(e.won)
    }

    @Test
    fun `gameOver on full board without merges`() {
        val e = engineWith(listOf(
            listOf(2, 4, 8, 16),
            listOf(4, 8, 16, 32),
            listOf(8, 16, 32, 64),
            listOf(16, 32, 64, 128)
        ))
        assertFalse(e.canMove())
        assertTrue(e.move(Direction.LEFT).gameOver)
    }

    @Test
    fun `move up merges column`() {
        val e = engineWith(listOf(
            listOf(2, 0, 0, 0),
            listOf(2, 0, 0, 0),
            listOf(4, 0, 0, 0),
            listOf(0, 0, 0, 0)
        ))
        val result = e.move(Direction.UP)
        assertEquals(4, result.scoreDelta)
        val values = e.gridValues()
        assertEquals(4, values[0][0])
        assertEquals(4, values[1][0])
    }

    @Test
    fun `engine does not chain merges`() {
        val e = engineWith(listOf(
            listOf(2, 2, 2, 2),
            listOf(0, 0, 0, 0),
            listOf(0, 0, 0, 0),
            listOf(0, 0, 0, 0)
        ))
        val result = e.move(Direction.LEFT)
        assertEquals(8, result.scoreDelta) // [2,2,2,2] -> [4,4]，而不是 [8]
        assertEquals(2, result.mergeCount)
        val row0 = e.gridValues()[0]
        assertEquals(4, row0[0])
        assertEquals(4, row0[1])
    }
}
