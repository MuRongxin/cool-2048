package com.cool2048.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember

/** 连击 >= 3 时返回一段横向震动位移（px），由调用方应用到 graphicsLayer.translationX。 */
@Composable
fun rememberShake(state: GameUiState): Float {
    val shake = remember { Animatable(0f) }
    LaunchedEffect(state.moveCounter) {
        if (state.combo >= 3) {
            shake.animateTo(12f, tween(35))
            shake.animateTo(-9f, tween(35))
            shake.animateTo(0f, spring(dampingRatio = Spring.DampingRatioHighBouncy))
        } else if (shake.value != 0f) {
            shake.animateTo(0f, tween(80))
        }
    }
    return shake.value
}
