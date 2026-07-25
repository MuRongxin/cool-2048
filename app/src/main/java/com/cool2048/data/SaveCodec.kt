package com.cool2048.data

import com.cool2048.core.GameSnapshot
import com.cool2048.core.Tile

/** 对局存档的纯文本编解码：gridSize|score|value:row:col,... */
object SaveCodec {

    fun encode(tiles: List<Tile>, score: Int, gridSize: Int): String {
        val body = tiles.joinToString(",") { "${it.value}:${it.row}:${it.col}" }
        return "$gridSize|$score|$body"
    }

    /** 成功返回 (gridSize, snapshot)，snapshot 内 id 重新分配、nextId 顺延；失败返回 null。 */
    fun decode(s: String): Pair<Int, GameSnapshot>? = runCatching {
        val parts = s.split("|")
        require(parts.size == 3)
        val gridSize = parts[0].toInt()
        val score = parts[1].toInt()
        var id = 1L
        val tiles = if (parts[2].isEmpty()) {
            emptyList()
        } else {
            parts[2].split(",").map { cell ->
                val nums = cell.split(":").map { it.toInt() }
                require(nums.size == 3)
                Tile(id++, nums[0], nums[1], nums[2])
            }
        }
        gridSize to GameSnapshot(
            tiles = tiles,
            score = score,
            gameOver = false,
            won = tiles.any { it.value >= 2048 },
            nextId = id
        )
    }.getOrNull()
}
