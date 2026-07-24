package com.cool2048.ai

import com.cool2048.core.Direction
import com.cool2048.core.GameLogic
import kotlin.math.abs
import kotlin.math.ln
import kotlin.random.Random

class AutoPlayer(private val random: Random = Random.Default) {

    /** 返回最佳方向；无可走步时返回 null。 */
    fun bestMove(grid: List<List<Int>>): Direction? {
        var best: Direction? = null
        var bestScore = Double.NEGATIVE_INFINITY
        for (dir in Direction.entries) {
            val (newGrid, gained) = GameLogic.moveGrid(grid, dir) ?: continue
            val score = gained.toDouble() + evaluate(newGrid)
            // 加微小抖动避免平局时总选同一方向
            val jittered = score + random.nextDouble() * 1e-6
            if (jittered > bestScore) {
                bestScore = jittered
                best = dir
            }
        }
        return best
    }

    /** 启发式评估：空格越多越好、相邻越平滑越好、行列越单调越好、最大数在角上加分。 */
    fun evaluate(grid: List<List<Int>>): Double {
        val size = grid.size
        val empty = GameLogic.emptyCells(grid).size

        var smoothness = 0.0
        for (r in 0 until size) {
            for (c in 0 until size) {
                val v = grid[r][c]
                if (v == 0) continue
                val lv = ln(v.toDouble())
                if (c + 1 < size && grid[r][c + 1] != 0) {
                    smoothness -= abs(lv - ln(grid[r][c + 1].toDouble()))
                }
                if (r + 1 < size && grid[r + 1][c] != 0) {
                    smoothness -= abs(lv - ln(grid[r + 1][c].toDouble()))
                }
            }
        }

        var monotonicity = 0.0
        for (r in 0 until size) {
            val row = grid[r].filter { it != 0 }.map { ln(it.toDouble()) }
            monotonicity += monoScore(row)
            val col = (0 until size).map { grid[it][r] }.filter { it != 0 }.map { ln(it.toDouble()) }
            monotonicity += monoScore(col)
        }

        val maxVal = grid.flatten().max()
        val inCorner = grid[0][0] == maxVal || grid[0][size - 1] == maxVal ||
            grid[size - 1][0] == maxVal || grid[size - 1][size - 1] == maxVal
        val cornerBonus = if (inCorner) ln(maxVal.toDouble()) * 10.0 else 0.0

        return empty * 270.0 + smoothness * 0.1 + monotonicity * 1.0 + cornerBonus
    }

    /** 单调性：取递增/递减两种趋势中惩罚较小的（即更单调的）。 */
    private fun monoScore(values: List<Double>): Double {
        var inc = 0.0
        var dec = 0.0
        for (i in 0 until values.size - 1) {
            val d = values[i + 1] - values[i]
            if (d > 0) dec -= d else inc += d
        }
        return maxOf(inc, dec)
    }
}
