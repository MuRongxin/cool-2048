package com.cool2048.data

import com.cool2048.core.Tile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SaveCodecTest {

    @Test
    fun `encode decode round trip preserves board`() {
        val tiles = listOf(Tile(1, 2, 0, 1), Tile(2, 4, 2, 3), Tile(3, 2048, 3, 3))
        val encoded = SaveCodec.encode(tiles, score = 1234, gridSize = 5)
        val (size, snapshot) = SaveCodec.decode(encoded)!!
        assertEquals(5, size)
        assertEquals(1234, snapshot.score)
        assertTrue(snapshot.won) // 有 2048
        val restored = snapshot.tiles.map { Triple(it.value, it.row, it.col) }.toSet()
        assertEquals(
            setOf(Triple(2, 0, 1), Triple(4, 2, 3), Triple(2048, 3, 3)),
            restored
        )
        assertTrue(snapshot.nextId > snapshot.tiles.maxOf { it.id })
    }

    @Test
    fun `decode returns null on malformed input`() {
        assertNull(SaveCodec.decode("not-a-save"))
        assertNull(SaveCodec.decode(""))
        assertNull(SaveCodec.decode("4|abc|2:0:0"))
    }

    @Test
    fun `encode empty board decodes to empty tiles`() {
        val (size, snapshot) = SaveCodec.decode(SaveCodec.encode(emptyList(), 0, 4))!!
        assertEquals(4, size)
        assertTrue(snapshot.tiles.isEmpty())
    }
}
