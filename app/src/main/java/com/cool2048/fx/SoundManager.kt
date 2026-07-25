package com.cool2048.fx

import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.sin

class SoundManager {
    @Volatile
    var enabled: Boolean = true
    private val executor = Executors.newSingleThreadExecutor()

    /** 移动：极短的促音（手机扬声器友好频段）。 */
    fun onMove() = play(520.0, 40)

    /** 无效滑动（撞墙）：下滑音。 */
    fun onInvalid() = playSweep(320.0, 180.0, 90)

    /** 悔棋：下行滑音。 */
    fun onUndo() = playSweep(660.0, 330.0, 90)

    /** 新局/按钮：轻脆点击。 */
    fun onButton() = play(900.0, 30)

    /** 成就解锁：清脆双音风铃。 */
    fun onAchievement() {
        listOf(1046.5, 1318.5).forEachIndexed { i, f ->
            runCatching { executor.execute { Thread.sleep(i * 90L); synth(f, 110) } }
        }
    }

    /** 计时模式最后 10 秒滴答。 */
    fun onTick() = play(1200.0, 25)

    /** 合并：音高沿五声音阶随连击数爬升（combo 从 1 开始）。 */
    fun onMerge(combo: Int) {
        val semitones = intArrayOf(0, 3, 5, 7, 10, 12, 15, 17, 19, 22, 24)
        val idx = (combo - 1).coerceIn(0, semitones.lastIndex)
        play(440.0 * 2.0.pow(semitones[idx] / 12.0), 120)
    }

    /** 大数字合并（>=256）：合并音之上叠加纯五度和声。 */
    fun onBigMerge(combo: Int) {
        val semitones = intArrayOf(0, 3, 5, 7, 10, 12, 15, 17, 19, 22, 24)
        val idx = (combo - 1).coerceIn(0, semitones.lastIndex)
        val base = 440.0 * 2.0.pow(semitones[idx] / 12.0)
        play(base, 140)
        play(base * 1.5, 140) // 纯五度
    }

    /** 胜利：上行琶音。 */
    fun onWin() {
        listOf(523.2, 659.2, 784.0, 1046.5).forEachIndexed { i, f ->
            runCatching { executor.execute { Thread.sleep(i * 110L); synth(f, 220) } }
        }
    }

    /** 失败：下行两音。 */
    fun onLose() {
        listOf(440.0, 293.7).forEachIndexed { i, f ->
            runCatching { executor.execute { Thread.sleep(i * 200L); synth(f, 260) } }
        }
    }

    fun release() = executor.shutdown()

    private fun play(freq: Double, durationMs: Int) {
        runCatching { executor.execute { synth(freq, durationMs) } }
    }

    /** 滑音：频率从 fromHz 线性滑到 toHz。 */
    private fun playSweep(fromHz: Double, toHz: Double, durationMs: Int) {
        runCatching { executor.execute { synthSweep(fromHz, toHz, durationMs) } }
    }

    private fun synthSweep(fromHz: Double, toHz: Double, durationMs: Int) {
        if (!enabled) return
        runCatching {
            val sampleRate = 22050
            val n = sampleRate * durationMs / 1000
            val buf = ShortArray(n)
            var phase = 0.0
            for (i in 0 until n) {
                val progress = i.toDouble() / n
                val freq = fromHz + (toHz - fromHz) * progress
                phase += 2 * PI * freq / sampleRate
                val envelope = 1.0 - progress
                buf[i] = (sin(phase) * envelope * 20000).toInt().toShort()
            }
            playBuffer(buf, durationMs)
        }
    }

    private fun synth(freq: Double, durationMs: Int) {
        if (!enabled) return
        runCatching {
            val sampleRate = 22050
            val n = sampleRate * durationMs / 1000
            val buf = ShortArray(n)
            for (i in 0 until n) {
                val t = i.toDouble() / sampleRate
                val envelope = 1.0 - i.toDouble() / n
                buf[i] = (sin(2 * PI * freq * t) * envelope * 20000).toInt().toShort()
            }
            playBuffer(buf, durationMs)
        }
    }

    private fun playBuffer(buf: ShortArray, durationMs: Int) {
        val sampleRate = 22050
        val track = AudioTrack(
            AudioManager.STREAM_MUSIC, sampleRate,
            AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT,
            buf.size * 2, AudioTrack.MODE_STATIC
        )
        track.write(buf, 0, buf.size)
        track.play()
        Thread.sleep(durationMs.toLong() + 30)
        track.stop()
        track.release()
    }
}
