package com.cool2048.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AchievementCheckerTest {

    @Test
    fun `unlocks first 2048 achievement`() {
        val got = AchievementChecker.check(
            score = 20000, maxTile = 2048, combo = 1, gridSize = 4, already = emptySet()
        ).map { it.id }
        assertTrue("first_2048" in got)
        assertTrue("first_128" in got)
        assertTrue("score_10k" in got)
        assertTrue("combo_3" !in got)
        assertTrue("master_6x6" !in got)
    }

    @Test
    fun `combo 3 unlocks combo achievement`() {
        val got = AchievementChecker.check(0, 4, combo = 3, gridSize = 4, already = emptySet())
        assertTrue(got.any { it.id == "combo_3" })
    }

    @Test
    fun `6x6 2048 unlocks master achievement`() {
        val got = AchievementChecker.check(0, 2048, 1, gridSize = 6, already = emptySet())
        assertTrue(got.any { it.id == "master_6x6" })
    }

    @Test
    fun `already unlocked achievements are not returned again`() {
        val got = AchievementChecker.check(0, 2048, 1, 4, already = setOf("first_2048", "first_128", "first_512"))
        assertTrue(got.none { it.id == "first_2048" })
    }

    @Test
    fun `all defs have unique ids`() {
        assertEquals(AchievementChecker.defs.size, AchievementChecker.defs.map { it.id }.toSet().size)
    }
}
