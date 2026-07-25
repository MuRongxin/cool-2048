package com.cool2048.core

object GameLogic {

    /** 将一行向索引 0 方向滑动并合并，返回新行（长度不变）与本次得分。 */
    fun slideLine(line: List<Int>): Pair<List<Int>, Int> {
        val compact = line.filter { it != 0 }
        val result = mutableListOf<Int>()
        var score = 0
        var i = 0
        while (i < compact.size) {
            if (i + 1 < compact.size && compact[i] == compact[i + 1]) {
                val merged = compact[i] * 2
                result.add(merged)
                score += merged
                i += 2
            } else {
                result.add(compact[i])
                i += 1
            }
        }
        while (result.size < line.size) result.add(0)
        return result to score
    }

    fun canMove(grid: List<List<Int>>): Boolean {
        val size = grid.size
        for (r in 0 until size) {
            for (c in 0 until size) {
                if (grid[r][c] == 0) return true
                if (c + 1 < size && grid[r][c] == grid[r][c + 1]) return true
                if (r + 1 < size && grid[r][c] == grid[r + 1][c]) return true
            }
        }
        return false
    }

    fun emptyCells(grid: List<List<Int>>): List<Pair<Int, Int>> {
        val cells = mutableListOf<Pair<Int, Int>>()
        for (r in grid.indices) {
            for (c in grid[r].indices) {
                if (grid[r][c] == 0) cells.add(r to c)
            }
        }
        return cells
    }

    /** 对整个棋盘做一次纯滑动合并；若无任何变化返回 null。供 AI 模拟使用。 */
    fun moveGrid(grid: List<List<Int>>, dir: Direction): Pair<List<List<Int>>, Int>? {
        val size = grid.size
        val out = MutableList(size) { MutableList(size) { 0 } }
        var totalScore = 0
        val lines = lines(size, dir)
        for (line in 0 until size) {
            val coords = lines[line]
            val values = coords.map { (r, c) -> grid[r][c] }
            val (newValues, score) = slideLine(values)
            totalScore += score
            coords.forEachIndexed { k, (r, c) -> out[r][c] = newValues[k] }
        }
        val result = out.map { it.toList() }
        return if (result == grid) null else (result to totalScore)
    }

    /** 线坐标缓存：AI 搜索反复调用 moveGrid，避免每次重建坐标列表。 */
    private val linesCache = HashMap<Pair<Int, Direction>, List<List<Pair<Int, Int>>>>()

    private fun lines(size: Int, dir: Direction): List<List<Pair<Int, Int>>> =
        linesCache.getOrPut(size to dir) { (0 until size).map { lineCoords(size, dir, it) } }

    /** 某条线的坐标，按“移动目的地在前”的顺序排列。 */
    fun lineCoords(size: Int, dir: Direction, lineIndex: Int): List<Pair<Int, Int>> {
        val last = size - 1
        return (0 until size).map { k ->
            when (dir) {
                Direction.LEFT -> lineIndex to k
                Direction.RIGHT -> lineIndex to (last - k)
                Direction.UP -> k to lineIndex
                Direction.DOWN -> (last - k) to lineIndex
            }
        }
    }
}
