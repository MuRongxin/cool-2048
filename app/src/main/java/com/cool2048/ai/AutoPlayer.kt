package com.cool2048.ai

import com.cool2048.core.Direction
import com.cool2048.core.GameLogic
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.pow
import kotlin.random.Random

class AutoPlayer(private val random: Random = Random.Default) {

    /** 返回最佳方向；无可走步时返回 null。depth 为 expectimax 前瞻的额外玩家步数。 */
    fun bestMove(grid: List<List<Int>>, depth: Int = 2): Direction? {
        var best: Direction? = null
        var bestScore = Double.NEGATIVE_INFINITY
        for (dir in Direction.entries) {
            val (newGrid, gained) = GameLogic.moveGrid(grid, dir) ?: continue
            val score = gained.toDouble() + expectimax(newGrid, depth)
            // 加微小抖动避免平局时总选同一方向
            val jittered = score + random.nextDouble() * 1e-6
            if (jittered > bestScore) {
                bestScore = jittered
                best = dir
            }
        }
        return best
    }

    /**
     * 随机层：grid 是玩家刚走完的局面，系统在空格随机生成 2（90%）或 4（10%），
     * 对所有生成结果按概率取期望值。depth 耗尽时直接评估当前局面；
     * 空格过多时均匀抽样以控制分支规模（6×6 更激进，上限 6 个）。
     */
    private fun expectimax(grid: List<List<Int>>, depth: Int): Double {
        if (depth <= 0) return evaluate(grid)
        val empty = GameLogic.emptyCells(grid)
        if (empty.isEmpty()) return playerNode(grid, depth)
        val cap = if (grid.size >= 6) 6 else 10
        val cells = if (empty.size <= cap) {
            empty
        } else {
            empty.chunked((empty.size + cap - 1) / cap).map { it.first() }
        }
        var expected = 0.0
        val p2 = 0.9 / cells.size
        val p4 = 0.1 / cells.size
        for ((r, c) in cells) {
            expected += p2 * playerNode(grid.withCell(r, c, 2), depth)
            expected += p4 * playerNode(grid.withCell(r, c, 4), depth)
        }
        return expected
    }

    /** 玩家层：四个方向中取（本步得分 + 后续期望）最大的；depth 耗尽或死局时退回启发式评估。 */
    private fun playerNode(grid: List<List<Int>>, depth: Int): Double {
        if (depth <= 0) return evaluate(grid)
        var best = Double.NEGATIVE_INFINITY
        var anyMove = false
        for (dir in Direction.entries) {
            val (newGrid, gained) = GameLogic.moveGrid(grid, dir) ?: continue
            anyMove = true
            val s = gained.toDouble() + expectimax(newGrid, depth - 1)
            if (s > best) best = s
        }
        return if (anyMove) best else evaluate(grid)
    }

    /** 返回把 (r, c) 设为 value 的新棋盘（不可变拷贝）。 */
    private fun List<List<Int>>.withCell(r: Int, c: Int, value: Int): List<List<Int>> =
        mapIndexed { ri, row ->
            if (ri != r) row else row.mapIndexed { ci, v -> if (ci == c) value else v }
        }

    /** 启发式评估：空格越多越好、相邻越平滑越好、行列越单调越好、最大数在角上加分。 */
    fun evaluate(grid: List<List<Int>>): Double {
        val size = grid.size
        var empty = 0
        var smoothness = 0.0
        var monotonicity = 0.0
        var maxVal = 0

        // 单遍扫描：空格数 + 最大值 + 平滑度（仅向右/向下，每对计一次）
        for (r in 0 until size) {
            for (c in 0 until size) {
                val v = grid[r][c]
                if (v == 0) {
                    empty++
                    continue
                }
                if (v > maxVal) maxVal = v
                val lv = logv(v)
                if (c + 1 < size && grid[r][c + 1] != 0) {
                    smoothness -= abs(lv - logv(grid[r][c + 1]))
                }
                if (r + 1 < size && grid[r + 1][c] != 0) {
                    smoothness -= abs(lv - logv(grid[r + 1][c]))
                }
            }
        }

        // 单调性：每行/列取递增/递减中惩罚较小者（零分配内联）
        for (i in 0 until size) {
            monotonicity += monoLine(grid, i, isRow = true)
            monotonicity += monoLine(grid, i, isRow = false)
        }

        val inCorner = grid[0][0] == maxVal || grid[0][size - 1] == maxVal ||
            grid[size - 1][0] == maxVal || grid[size - 1][size - 1] == maxVal
        val cornerBonus = if (maxVal > 0 && inCorner) logv(maxVal) * 10.0 else 0.0

        return empty * 270.0 + smoothness * 0.1 + monotonicity * 1.0 + cornerBonus
    }

    /** ln 查表：方块值恒为 2^k（k 为二进制末尾零位数），避免大量 ln() 调用。 */
    private val lnTable = DoubleArray(18) { k -> ln(2.0.pow(k.toDouble())) }

    private fun logv(v: Int): Double = lnTable[Integer.numberOfTrailingZeros(v)]

    /** 单线单调性：跳过空格，取递增/递减两种趋势中惩罚较小的。 */
    private fun monoLine(grid: List<List<Int>>, index: Int, isRow: Boolean): Double {
        var prev = 0.0
        var hasPrev = false
        var inc = 0.0
        var dec = 0.0
        for (j in grid.indices) {
            val v = if (isRow) grid[index][j] else grid[j][index]
            if (v == 0) continue
            val lv = logv(v)
            if (hasPrev) {
                val d = lv - prev
                if (d > 0) dec -= d else inc += d
            }
            prev = lv
            hasPrev = true
        }
        return maxOf(inc, dec)
    }
}
