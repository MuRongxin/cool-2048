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

    /** 移动：极短的低促音。 */
    fun onMove() = play(196.0, 40)

    /** 合并：音高沿五声音阶随连击数爬升（combo 从 1 开始）。 */
    fun onMerge(combo: Int) {
        val semitones = intArrayOf(0, 3, 5, 7, 10, 12, 15, 17, 19, 22, 24)
        val idx = (combo - 1).coerceIn(0, semitones.lastIndex)
        play(220.0 * 2.0.pow(semitones[idx] / 12.0), 120)
    }

    /** 胜利：上行琶音。 */
    fun onWin() {
        listOf(261.6, 329.6, 392.0, 523.2).forEachIndexed { i, f ->
            runCatching { executor.execute { Thread.sleep(i * 110L); synth(f, 220) } }
        }
    }

    /** 失败：下行两音。 */
    fun onLose() {
        listOf(220.0, 146.8).forEachIndexed { i, f ->
            runCatching { executor.execute { Thread.sleep(i * 200L); synth(f, 260) } }
        }
    }

    fun release() = executor.shutdown()

    private fun play(freq: Double, durationMs: Int) {
        runCatching { executor.execute { synth(freq, durationMs) } }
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
                buf[i] = (sin(2 * PI * freq * t) * envelope * 9000).toInt().toShort()
            }
            val track = AudioTrack(
                AudioManager.STREAM_MUSIC, sampleRate,
                AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT,
                n * 2, AudioTrack.MODE_STATIC
            )
            track.write(buf, 0, n)
            track.play()
            Thread.sleep(durationMs.toLong() + 30)
            track.stop()
            track.release()
        }
    }
}
