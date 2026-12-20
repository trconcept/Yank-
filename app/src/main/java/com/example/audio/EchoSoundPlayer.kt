package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.SystemClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Lightweight procedural chime synthesizer for Yankı echo waves, discoveries,
 * chests, upgrades, and level-ups. Includes voice limiting, throttling, and
 * instant cancellation when muted or paused so queued sounds never leak.
 */
class EchoSoundPlayer {
    private val supervisor = SupervisorJob()
    private val scope = CoroutineScope(supervisor + Dispatchers.Default)
    private val sampleRate = 22050

    private val activeTracks: MutableSet<AudioTrack> =
        Collections.newSetFromMap(ConcurrentHashMap<AudioTrack, Boolean>())
    private val activeVoices = AtomicInteger(0)
    private val lastPlayMs = ConcurrentHashMap<String, Long>()

    @Volatile
    var isEnabled: Boolean = true
        set(value) {
            field = value
            if (!value) {
                stopAll()
            }
        }

    fun stopAll() {
        supervisor.cancelChildren()
        val snapshot = activeTracks.toList()
        activeTracks.clear()
        for (track in snapshot) {
            try {
                track.pause()
                track.flush()
                track.stop()
            } catch (_: Exception) {
                // Track may already be stopping/released
            } finally {
                try {
                    track.release()
                } catch (_: Exception) {
                    // Ignore double release
                }
            }
        }
        activeVoices.set(0)
    }

    fun release() {
        isEnabled = false
        stopAll()
    }

    fun playEchoPulse(superWave: Boolean = false) {
        if (!canPlay(key = "echo", minGapMs = 110L)) return
        val baseFreq = if (superWave) 260.0 else 330.0
        val harmFreq = if (superWave) 520.0 else 495.0
        playTone(durationMs = if (superWave) 300 else 190) { t, dur ->
            val sweep = baseFreq * (1.0 - 0.18 * (t / dur))
            val env = exp(-4.8 * t / dur) * (t / 0.008).coerceAtMost(1.0)
            val s = 0.65 * sin(2.0 * PI * sweep * t) + 0.35 * sin(2.0 * PI * harmFreq * t) * exp(-6.0 * t / dur)
            s * env * 0.28
        }
    }

    fun playDiscover(rare: Boolean = false) {
        if (!canPlay(key = if (rare) "discover_rare" else "discover", minGapMs = 95L)) return
        val f1 = if (rare) 587.33 else 523.25
        val f2 = if (rare) 880.0 else 783.99
        playTone(durationMs = if (rare) 280 else 170) { t, dur ->
            val active = if (t < dur * 0.42) f1 else f2
            val env = exp(-4.2 * t / dur) * (t / 0.005).coerceAtMost(1.0)
            (0.75 * sin(2.0 * PI * active * t) + 0.25 * sin(2.0 * PI * active * 2.0 * t)) * env * 0.24
        }
    }

    fun playUpgrade() {
        if (!canPlay(key = "upgrade", minGapMs = 160L)) return
        val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.50)
        playTone(durationMs = 360) { t, dur ->
            val idx = ((t / dur) * notes.size).toInt().coerceIn(0, notes.lastIndex)
            val localT = (t % (dur / notes.size)) / (dur / notes.size)
            val env = exp(-3.5 * localT) * (localT / 0.05).coerceAtMost(1.0)
            sin(2.0 * PI * notes[idx] * t) * env * 0.24
        }
    }

    fun playChestOpen() {
        if (!canPlay(key = "chest", minGapMs = 240L)) return
        val notes = doubleArrayOf(440.0, 554.37, 659.25, 880.0)
        playTone(durationMs = 420) { t, dur ->
            val env = exp(-2.8 * t / dur) * (t / 0.01).coerceAtMost(1.0)
            val wave = notes.withIndex().sumOf { (i, f) ->
                val start = i * 0.06
                if (t < start) 0.0 else sin(2.0 * PI * f * (t - start)) * exp(-3.2 * (t - start))
            }
            (wave / notes.size) * env * 0.45
        }
    }

    private fun canPlay(key: String, minGapMs: Long): Boolean {
        if (!isEnabled) return false
        if (activeVoices.get() >= MAX_CONCURRENT_VOICES) return false
        val now = SystemClock.elapsedRealtime()
        val prev = lastPlayMs[key] ?: 0L
        if (now - prev < minGapMs) return false
        lastPlayMs[key] = now
        return true
    }

    private fun playTone(durationMs: Int, sampleGen: (t: Double, dur: Double) -> Double) {
        if (!isEnabled) return
        if (activeVoices.incrementAndGet() > MAX_CONCURRENT_VOICES) {
            activeVoices.decrementAndGet()
            return
        }
        scope.launch {
            var track: AudioTrack? = null
            try {
                if (!isEnabled || !isActive) return@launch
                val numSamples = (sampleRate * durationMs) / 1000
                val buffer = ShortArray(numSamples)
                val durSec = durationMs / 1000.0
                for (i in 0 until numSamples) {
                    if (!isEnabled || !isActive) return@launch
                    val t = i.toDouble() / sampleRate
                    val v = sampleGen(t, durSec).coerceIn(-0.95, 0.95)
                    buffer[i] = (v * Short.MAX_VALUE).toInt().toShort()
                }
                if (!isEnabled || !isActive) return@launch

                val built = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(buffer.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track = built
                if (!isEnabled || !isActive) return@launch

                activeTracks.add(built)
                built.write(buffer, 0, buffer.size)
                if (!isEnabled || !isActive) return@launch
                built.play()

                val stepMs = 20L
                var elapsed = 0L
                val totalMs = durationMs.toLong() + 30L
                while (elapsed < totalMs && isEnabled && isActive) {
                    Thread.sleep(stepMs)
                    elapsed += stepMs
                }
            } catch (_: InterruptedException) {
                // Cancelled via stopAll()
            } catch (_: Exception) {
                // Ignore audio hardware failures gracefully in headless/emulator envs
            } finally {
                if (track != null) {
                    activeTracks.remove(track)
                    try {
                        track.stop()
                    } catch (_: Exception) {
                    }
                    try {
                        track.release()
                    } catch (_: Exception) {
                    }
                }
                activeVoices.updateAndGet { (it - 1).coerceAtLeast(0) }
            }
        }
    }

    private companion object {
        const val MAX_CONCURRENT_VOICES = 4
    }
}
