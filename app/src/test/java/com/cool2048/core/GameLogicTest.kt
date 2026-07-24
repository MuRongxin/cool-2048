package com.cool2048.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameLogicTest {

    @Test
    fun `slide moves tiles toward start without merge`() {
        val (line, score) = GameLogic.slideLine(listOf(0, 2, 0, 4))
        assertEquals(listOf(2, 4, 0, 0), line)
        assertEquals(0, score)
    }

    @Test
    fun `adjacent equal tiles merge once`() {
        val (line, score) = GameLogic.slideLine(listOf(2, 2, 4, 0))
        assertEquals(listOf(4, 4, 0, 0), line)
        assertEquals(4, score)
    }

    @Test
    fun `merge does not chain within one move`() {
        val (line, score) = GameLogic.slideLine(listOf(2, 2, 2, 0))
        assertEquals(listOf(4, 2, 0, 0), line)
        assertEquals(4, score)
    }

    @Test
    fun `four equal tiles merge pairwise`() {
        val (line, score) = GameLogic.slideLine(listOf(4, 4, 4, 4))
        assertEquals(listOf(8, 8, 0, 0), line)
        assertEquals(16, score)
    }

    @Test
    fun `gap is closed before merging`() {
        val (line, score) = GameLogic.slideLine(listOf(2, 0, 2, 0))
        assertEquals(listOf(4, 0, 0, 0), line)
        assertEquals(4, score)
    }

    @Test
    fun `canMove is true when empty cell exists`() {
        assertTrue(GameLogic.canMove(listOf(listOf(2, 4), listOf(8, 0))))
    }

    @Test
    fun `canMove is true when adjacent merge exists on full board`() {
        assertTrue(GameLogic.canMove(listOf(listOf(2, 2), listOf(4, 8))))
    }

    @Test
    fun `canMove is false on full board without merges`() {
        assertFalse(GameLogic.canMove(listOf(listOf(2, 4), listOf(8, 2))))
    }

    @Test
    fun `canMove detects vertical adjacent merge on full board`() {
        assertTrue(GameLogic.canMove(listOf(listOf(2, 4), listOf(2, 8))))
    }

    @Test
    fun `emptyCells lists all zero positions`() {
        val cells = GameLogic.emptyCells(listOf(listOf(0, 2), listOf(4, 0)))
        assertEquals(setOf(0 to 0, 1 to 1), cells.toSet())
    }

    @Test
    fun `moveGrid slides entire board left`() {
        val grid = listOf(
            listOf(0, 2, 0, 2),
            listOf(4, 0, 4, 0),
            listOf(0, 0, 0, 0),
            listOf(2, 2, 2, 2)
        )
        val (moved, score) = GameLogic.moveGrid(grid, Direction.LEFT)!!
        assertEquals(listOf(4, 0, 0, 0), moved[0])
        assertEquals(listOf(8, 0, 0, 0), moved[1])
        assertEquals(listOf(0, 0, 0, 0), moved[2])
        assertEquals(listOf(4, 4, 0, 0), moved[3])
        assertEquals(4 + 8 + 4 + 4, score)
    }

    @Test
    fun `moveGrid slides entire board right`() {
        val grid = listOf(
            listOf(2, 0, 2, 0),
            listOf(0, 0, 0, 0),
            listOf(0, 0, 0, 0),
            listOf(0, 0, 0, 0)
        )
        val (moved, score) = GameLogic.moveGrid(grid, Direction.RIGHT)!!
        assertEquals(listOf(0, 0, 0, 4), moved[0])
        assertEquals(4, score)
    }

    @Test
    fun `moveGrid returns null when nothing changes`() {
        val grid = listOf(
            listOf(2, 4, 8, 16),
            listOf(4, 8, 16, 32),
            listOf(8, 16, 32, 64),
            listOf(16, 32, 64, 128)
        )
        assertNull(GameLogic.moveGrid(grid, Direction.LEFT))
        assertNull(GameLogic.moveGrid(grid, Direction.UP))
    }
}
