package com.cool2048.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlin.math.log2

object NeonTheme : GameTheme {
    override val id = "neon"
    override val displayName = "暗夜霓虹"
    override val backgroundBrush = Brush.verticalGradient(listOf(Color(0xFF0B0E1A), Color(0xFF141A33)))
    override val boardColor = Color(0xFF11162A)
    override val emptyCellColor = Color(0xFF151A30)
    override val tileCorner = 10.dp
    override val particleColors = listOf(
        Color(0xFF4ECDC4), Color(0xFF7B9CFF), Color(0xFFC86BFF),
        Color(0xFFFF6B9D), Color(0xFFFFD166)
    )
    override val contentColor = Color(0xFFE8ECFF)
    private val textColors = mapOf(
        2 to Color(0xFF4ECDC4), 4 to Color(0xFF7B9CFF), 8 to Color(0xFF9D8CFF),
        16 to Color(0xFFC86BFF), 32 to Color(0xFFFF6B9D), 64 to Color(0xFFFF8C5A),
        128 to Color(0xFFFFD166), 256 to Color(0xFFFFE08A), 512 to Color(0xFFFFB84D),
        1024 to Color(0xFFFF5C5C), 2048 to Color(0xFFFFD700), 4096 to Color(0xFFFFFFFF)
    )
    override fun tileColor(value: Int) =
        if (value >= 2048) Color(0xFF3A2E00) else Color(0xFF1C2240)
    override fun tileTextColor(value: Int) =
        textColors[value] ?: Color(0xFFFFFFFF)
    override fun glowFor(value: Int) =
        ((log2(value.toDouble()).toInt() - 1).coerceIn(0, 12) * 2).dp
}

object GlassTheme : GameTheme {
    override val id = "glass"
    override val displayName = "玻璃拟态"
    override val backgroundBrush = Brush.linearGradient(listOf(Color(0xFF667EEA), Color(0xFF764BA2)))
    override val boardColor = Color(0x26FFFFFF)
    override val emptyCellColor = Color(0x14FFFFFF)
    override val tileCorner = 14.dp
    override val particleColors = listOf(
        Color(0xFFFFFFFF), Color(0xFFFFD166), Color(0xFFFF8C8C), Color(0xFFB4A7FF)
    )
    override val contentColor = Color.White
    override fun tileColor(value: Int): Color = when {
        value <= 4 -> Color(0x59FFFFFF)
        value <= 16 -> Color(0x99FFB464)
        value <= 64 -> Color(0xA6FF7878)
        value <= 256 -> Color(0xB3FFC850)
        value <= 1024 -> Color(0xBFFF5050)
        else -> Color(0xE6FFD700)
    }
    override fun tileTextColor(value: Int) = Color.White
    override fun glowFor(value: Int) = if (value >= 2048) 12.dp else 0.dp
}

object ClassicTheme : GameTheme {
    override val id = "classic"
    override val displayName = "经典暖色"
    override val backgroundBrush = Brush.verticalGradient(listOf(Color(0xFFFAF8EF), Color(0xFFF3EDE0)))
    override val boardColor = Color(0xFFBBADA0)
    override val emptyCellColor = Color(0xFFCDC1B4)
    override val tileCorner = 8.dp
    override val particleColors = listOf(
        Color(0xFFEDC53F), Color(0xFFF67C5F), Color(0xFFF59563), Color(0xFFEDC850)
    )
    override val contentColor = Color(0xFF776E65)
    private val colors = mapOf(
        2 to Color(0xFFEEE4DA), 4 to Color(0xFFEDE0C8), 8 to Color(0xFFF2B179),
        16 to Color(0xFFF59563), 32 to Color(0xFFF67C5F), 64 to Color(0xFFF65E3B),
        128 to Color(0xFFEDCF72), 256 to Color(0xFFEDCC61), 512 to Color(0xFFEDC850),
        1024 to Color(0xFFEDC53F), 2048 to Color(0xFFEDC22E)
    )
    override fun tileColor(value: Int) = colors[value] ?: Color(0xFF3C3A32)
    override fun tileTextColor(value: Int) =
        if (value <= 4) Color(0xFF776E65) else Color(0xFFF9F6F2)
    override fun glowFor(value: Int) = if (value >= 2048) 10.dp else 0.dp
}

object PixelTheme : GameTheme {
    override val id = "pixel"
    override val displayName = "赛博像素"
    override val backgroundBrush = Brush.verticalGradient(listOf(Color(0xFF2D1B4E), Color(0xFF1A0F2E)))
    override val boardColor = Color(0xFF1A0F2E)
    override val emptyCellColor = Color(0xFF241545)
    override val tileCorner = 2.dp
    override val particleColors = listOf(
        Color(0xFF00FF9F), Color(0xFF00D4FF), Color(0xFFFF00AA),
        Color(0xFFFFE600), Color(0xFFFF6B35)
    )
    override val contentColor = Color(0xFFE0D6FF)
    private val borders = mapOf(
        2 to Color(0xFF00FF9F), 4 to Color(0xFF00D4FF), 8 to Color(0xFF7B5CBF),
        16 to Color(0xFFFF00AA), 32 to Color(0xFFFF6B35), 64 to Color(0xFFFF9500),
        128 to Color(0xFFFFE600), 256 to Color(0xFFCCFF00), 512 to Color(0xFF00FFB2),
        1024 to Color(0xFFFF3838), 2048 to Color(0xFFFFE600), 4096 to Color(0xFFFFFFFF)
    )
    override fun tileColor(value: Int) =
        if (value >= 2048) Color(0xFFFFE600) else Color(0xFF3D2A6B)
    override fun tileTextColor(value: Int) =
        if (value >= 2048) Color(0xFF1A0F2E) else (borders[value] ?: Color.White)
    override fun tileBorder(value: Int): Color? =
        if (value >= 2048) null else borders[value]
    override fun glowFor(value: Int) = if (value >= 2048) 14.dp else 0.dp
}

object Themes {
    val all: List<GameTheme> = listOf(NeonTheme, GlassTheme, ClassicTheme, PixelTheme)
    fun byId(id: String?): GameTheme = all.firstOrNull { it.id == id } ?: NeonTheme
}
