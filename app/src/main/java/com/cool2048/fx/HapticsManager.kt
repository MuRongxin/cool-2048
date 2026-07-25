package com.cool2048.fx

import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator

class HapticsManager(context: Context) {
    @Volatile
    var enabled: Boolean = true
    private val vibrator = context.getSystemService(Vibrator::class.java)

    /** 移动：轻触。 */
    fun onMove() = vib(18, 60)

    /** 合并：强度随数值缩放（1~10）。 */
    fun onMerge(strength: Int) = vib(30, (60 + strength * 20).coerceAtMost(255))

    /** 失败：长震。 */
    fun onGameOver() = vib(280, 200)

    /** 无效滑动：短促双震。 */
    fun onInvalid() {
        if (!enabled) return
        runCatching {
            vibrator?.vibrate(
                VibrationEffect.createWaveform(
                    longArrayOf(0, 25, 50, 25),
                    intArrayOf(0, 90, 0, 90),
                    -1
                )
            )
        }
    }

    /** 成就解锁：轻快一击。 */
    fun onAchievement() = vib(40, 160)

    private fun vib(ms: Long, amplitude: Int) {
        if (!enabled) return
        runCatching {
            vibrator?.vibrate(VibrationEffect.createOneShot(ms, amplitude))
        }
    }
}
