package com.cool2048.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GridSizeTest {

    @Test
    fun `newGame works for 4 5 6`() {
        for (size in listOf(4, 5, 6)) {
            val e = GameEngine(size, Random(size.toLong()))
            e.newGame()
            assertEquals(2, e.tiles.size)
            assertTrue(e.tiles.all { it.row in 0 until size && it.col in 0 until size })
            assertTrue(e.canMove())
        }
    }

    @Test
    fun `gameOver detection works on 5x5`() {
        val e = GameEngine(5, Random(5))
        var id = 1L
        val tiles = mutableListOf<Tile>()
        // 交错棋盘：满盘且无任何相邻相等
        for (r in 0 until 5) for (c in 0 until 5) {
            tiles += Tile(id++, if ((r + c) % 2 == 0) 2 else 4, r, c)
        }
        e.restore(GameSnapshot(tiles, 0, gameOver = false, won = false, nextId = id))
        assertFalse(e.canMove())
        assertTrue(e.move(Direction.LEFT).gameOver)
    }

    @Test
    fun `move merges across full 6x6 line`() {
        val e = GameEngine(6, Random(6))
        e.restore(GameSnapshot(
            listOf(
                Tile(1, 2, 0, 0), Tile(2, 2, 0, 1), Tile(3, 2, 0, 2),
                Tile(4, 4, 0, 3), Tile(5, 4, 0, 4), Tile(6, 4, 0, 5)
            ),
            0, gameOver = false, won = false, nextId = 7
        ))
        val result = e.move(Direction.LEFT)
        assertEquals(4 + 8, result.scoreDelta)
        assertEquals(2, result.mergeCount)
        // 滑动合并后 row0 = [4, 2, 8, 4, 0, 0]
        val row0 = e.gridValues()[0]
        assertEquals(4, row0[0])
        assertEquals(2, row0[1])
        assertEquals(8, row0[2])
    }
}
