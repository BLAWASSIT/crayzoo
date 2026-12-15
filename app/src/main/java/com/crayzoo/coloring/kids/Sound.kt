package com.crayzoo.coloring.kids

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/**
 * All sounds are synthesized on first launch (no audio files to license), written as small
 * WAV files to the cache, and played through a SoundPool.
 */
class Sound(context: Context, private val prefs: Prefs) {
    enum class Fx { TAP, POP, GOOD, OOPS, WIN, PAINT, FLIP }

    private val pool = SoundPool.Builder()
        .setMaxStreams(8)
        .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
        .build()
    private val ids = java.util.concurrent.ConcurrentHashMap<String, Int>()

    // Synthesizing takes a moment on first launch, so it runs off the main thread.
    init { Thread { loadAll(context) }.start() }

    private fun loadAll(context: Context) {
        val dir = File(context.cacheDir, "sfx-v1").apply { mkdirs() }
        fun load(name: String, make: () -> FloatArray) {
            val f = File(dir, "$name.wav")
            if (!f.exists()) writeWav(f, make())
            ids[name] = pool.load(f.path, 1)
        }
        load("TAP") { tone(880.0, 0.06, decay = 40.0) }
        load("POP") { pop() }
        load("GOOD") { notes(listOf(1046.5, 1318.5, 1568.0), 0.09) }
        load("OOPS") { wobble() }
        load("WIN") { notes(listOf(523.25, 659.25, 783.99, 1046.5, 783.99, 1046.5), 0.12) }
        load("PAINT") { swoosh() }
        load("FLIP") { tone(660.0, 0.05, decay = 60.0) }
        PIANO.forEachIndexed { i, f -> load("piano$i") { piano(f) } }
        PIANO.forEachIndexed { i, f -> load("xylo$i") { xylo(f * 2) } }
        load("drum0") { kick() }
        load("drum1") { snare() }
        load("drum2") { hat() }
        load("drum3") { tom(180.0) }
        load("drum4") { tom(120.0) }
        load("drum5") { clap() }
    }

    fun play(fx: Fx) = playName(fx.name)
    fun piano(i: Int) = playName("piano$i")
    fun xylo(i: Int) = playName("xylo$i")
    fun drum(i: Int) = playName("drum$i")

    private fun playName(name: String) {
        if (!prefs.sound) return
        ids[name]?.let { pool.play(it, 1f, 1f, 1, 0, 1f) }
    }

    fun release() = pool.release()

    companion object {
        private const val RATE = 22050
        /** C major scale, C4 to C5. */
        val PIANO = doubleArrayOf(261.63, 293.66, 329.63, 349.23, 392.0, 440.0, 493.88, 523.25)

        private fun buf(sec: Double) = FloatArray((sec * RATE).toInt())

        fun tone(freq: Double, sec: Double, decay: Double = 8.0): FloatArray {
            val b = buf(sec)
            for (i in b.indices) { val t = i.toDouble() / RATE; b[i] = (sin(2 * PI * freq * t) * exp(-decay * t) * 0.6).toFloat() }
            return fadeIn(b)
        }

        fun notes(freqs: List<Double>, each: Double): FloatArray {
            val out = buf(each * freqs.size + 0.25)
            freqs.forEachIndexed { k, f ->
                val start = (k * each * RATE).toInt()
                val n = tone(f, each + 0.25, decay = 9.0)
                for (i in n.indices) if (start + i < out.size) out[start + i] += n[i] * 0.7f
            }
            return out
        }

        fun piano(f: Double): FloatArray {
            val b = buf(1.2)
            for (i in b.indices) {
                val t = i.toDouble() / RATE
                val v = sin(2 * PI * f * t) + 0.5 * sin(4 * PI * f * t) + 0.25 * sin(6 * PI * f * t)
                b[i] = (v * exp(-3.2 * t) * 0.32).toFloat()
            }
            return fadeIn(b)
        }

        fun xylo(f: Double): FloatArray {
            val b = buf(0.7)
            for (i in b.indices) {
                val t = i.toDouble() / RATE
                val v = sin(2 * PI * f * t) * exp(-7.0 * t) + 0.3 * sin(2 * PI * f * 3.9 * t) * exp(-25.0 * t)
                b[i] = (v * 0.5).toFloat()
            }
            return fadeIn(b)
        }

        fun kick(): FloatArray {
            val b = buf(0.35); var ph = 0.0
            for (i in b.indices) { val t = i.toDouble() / RATE; ph += 2 * PI * (50 + 120 * exp(-25 * t)) / RATE; b[i] = (sin(ph) * exp(-9 * t) * 0.9).toFloat() }
            return b
        }

        fun snare(): FloatArray {
            val r = Random(1); val b = buf(0.22)
            for (i in b.indices) { val t = i.toDouble() / RATE; b[i] = (((r.nextDouble() * 2 - 1) * 0.6 + sin(2 * PI * 190 * t) * 0.4) * exp(-18 * t) * 0.7).toFloat() }
            return b
        }

        fun hat(): FloatArray {
            val r = Random(2); val b = buf(0.08); var prev = 0.0
            for (i in b.indices) { val t = i.toDouble() / RATE; val n = r.nextDouble() * 2 - 1; val hp = n - prev; prev = n; b[i] = (hp * exp(-50 * t) * 0.4).toFloat() }
            return b
        }

        fun tom(f: Double): FloatArray {
            val b = buf(0.4); var ph = 0.0
            for (i in b.indices) { val t = i.toDouble() / RATE; ph += 2 * PI * (f * (1 + 0.5 * exp(-20 * t))) / RATE; b[i] = (sin(ph) * exp(-8 * t) * 0.8).toFloat() }
            return b
        }

        fun clap(): FloatArray {
            val r = Random(3); val b = buf(0.25)
            for (i in b.indices) {
                val t = i.toDouble() / RATE
                val env = listOf(0.0, 0.012, 0.024).sumOf { d -> if (t >= d) exp(-60 * (t - d)) else 0.0 } + 0.4 * exp(-12 * t)
                b[i] = ((r.nextDouble() * 2 - 1) * env * 0.35).toFloat()
            }
            return b
        }

        fun pop(): FloatArray {
            val b = buf(0.12); var ph = 0.0
            for (i in b.indices) { val t = i.toDouble() / RATE; ph += 2 * PI * (900 * exp(-18 * t) + 200) / RATE; b[i] = (sin(ph) * exp(-30 * t) * 0.8).toFloat() }
            return b
        }

        fun wobble(): FloatArray {
            val b = buf(0.3)
            for (i in b.indices) { val t = i.toDouble() / RATE; b[i] = (sin(2 * PI * (300 - 120 * t) * t + 3 * sin(2 * PI * 12 * t)) * exp(-6 * t) * 0.35).toFloat() }
            return fadeIn(b)
        }

        fun swoosh(): FloatArray {
            val r = Random(4); val b = buf(0.18); var lp = 0.0
            for (i in b.indices) { val t = i.toDouble() / RATE; lp += 0.15 * ((r.nextDouble() * 2 - 1) - lp); b[i] = (lp * sin(PI * t / 0.18).pow(2) * 0.9).toFloat() }
            return b
        }

        private fun fadeIn(b: FloatArray): FloatArray {
            val n = minOf(60, b.size)
            for (i in 0 until n) b[i] *= i / n.toFloat()
            return b
        }

        fun writeWav(f: File, samples: FloatArray) {
            val data = ByteBuffer.allocate(samples.size * 2).order(ByteOrder.LITTLE_ENDIAN)
            for (s in samples) data.putShort((s.coerceIn(-1f, 1f) * 32000).toInt().toShort())
            val h = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)
            h.put("RIFF".toByteArray()); h.putInt(36 + data.capacity()); h.put("WAVE".toByteArray())
            h.put("fmt ".toByteArray()); h.putInt(16); h.putShort(1); h.putShort(1); h.putInt(RATE); h.putInt(RATE * 2); h.putShort(2); h.putShort(16)
            h.put("data".toByteArray()); h.putInt(data.capacity())
            val tmp = File(f.path + ".tmp")
            FileOutputStream(tmp).use { it.write(h.array()); it.write(data.array()) }
            tmp.renameTo(f)
        }
    }
}
