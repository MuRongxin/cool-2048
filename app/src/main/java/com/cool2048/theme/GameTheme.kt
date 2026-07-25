package com.cool2048.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

interface GameTheme {
    val id: String
    val displayName: String
    val backgroundBrush: Brush
    val boardColor: Color
    val emptyCellColor: Color
    val tileCorner: Dp
    val particleColors: List<Color>
    /** HUD 标题等前景文字颜色（与 backgroundBrush 对比度适配）。 */
    val contentColor: Color
    fun tileColor(value: Int): Color
    fun tileTextColor(value: Int): Color
    /** 像素风等需要描边的主题返回描边色，否则 null。 */
    fun tileBorder(value: Int): Color? = null
    /** 发光强度（dp），0 表示不发光。 */
    fun glowFor(value: Int): Dp = 0.dp
}
