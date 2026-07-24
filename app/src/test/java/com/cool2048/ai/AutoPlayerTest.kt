package com.cool2048.ai

import com.cool2048.core.Direction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AutoPlayerTest {

    private val ai = AutoPlayer()

    @Test
    fun `returns null when no move is possible`() {
        val grid = listOf(
            listOf(2, 4, 8, 16),
            listOf(4, 8, 16, 32),
            listOf(8, 16, 32, 64),
            listOf(16, 32, 64, 128)
        )
        assertNull(ai.bestMove(grid))
    }

    @Test
    fun `never returns an invalid direction`() {
        // 只有 UP 无效，其余方向都合法
        val grid = listOf(
            listOf(0, 2, 0, 0),
            listOf(0, 0, 0, 0),
            listOf(0, 0, 0, 0),
            listOf(0, 0, 0, 0)
        )
        val move = ai.bestMove(grid)
        assertNotNull(move)
        assertTrue(move != Direction.UP)
    }

    @Test
    fun `prefers a merging direction when merges are available`() {
        // 满盘，只有 LEFT/RIGHT 能产生合并
        val grid = listOf(
            listOf(2, 2, 8, 16),
            listOf(4, 8, 16, 32),
            listOf(8, 16, 32, 64),
            listOf(16, 32, 64, 128)
        )
        val move = ai.bestMove(grid)
        assertTrue(move == Direction.LEFT || move == Direction.RIGHT)
    }

    @Test
    fun `evaluate prefers emptier boards`() {
        val crowded = listOf(
            listOf(2, 4, 8, 16),
            listOf(4, 8, 16, 32),
            listOf(8, 16, 32, 64),
            listOf(16, 32, 64, 0)
        )
        val sparse = listOf(
            listOf(2, 0, 0, 0),
            listOf(0, 0, 0, 0),
            listOf(0, 0, 0, 4),
            listOf(0, 0, 0, 0)
        )
        assertTrue(ai.evaluate(sparse) > ai.evaluate(crowded))
    }
}
