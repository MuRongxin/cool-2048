package com.cool2048.ui

data class AchievementDef(val id: String, val title: String, val desc: String)

object AchievementChecker {
    val defs = listOf(
        AchievementDef("first_128", "小有成就", "首次合成 128"),
        AchievementDef("first_512", "渐入佳境", "首次合成 512"),
        AchievementDef("first_2048", "传说达成", "首次合成 2048"),
        AchievementDef("first_4096", "超越极限", "首次合成 4096"),
        AchievementDef("score_10k", "万分先生", "单局得分 10,000"),
        AchievementDef("score_50k", "五万传说", "单局得分 50,000"),
        AchievementDef("combo_3", "连击王", "单步完成 3 次合并"),
        AchievementDef("master_6x6", "六阶大师", "在 6×6 棋盘上合成 2048")
    )

    /** 返回本次应新解锁的成就（排除 already 中已有的）。 */
    fun check(score: Int, maxTile: Int, combo: Int, gridSize: Int, already: Set<String>): List<AchievementDef> {
        val out = mutableListOf<AchievementDef>()
        fun add(id: String, cond: Boolean) {
            if (cond && id !in already) out += defs.first { it.id == id }
        }
        add("first_128", maxTile >= 128)
        add("first_512", maxTile >= 512)
        add("first_2048", maxTile >= 2048)
        add("first_4096", maxTile >= 4096)
        add("score_10k", score >= 10_000)
        add("score_50k", score >= 50_000)
        add("combo_3", combo >= 3)
        add("master_6x6", gridSize == 6 && maxTile >= 2048)
        return out
    }
}
