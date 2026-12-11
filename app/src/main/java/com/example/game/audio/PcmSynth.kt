package com.example.game.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.math.*
import kotlin.random.Random

enum class Waveform {
    SINE,
    TRIANGLE,
    SAWTOOTH,
    SQUARE,
    BUFFER
}

enum class FilterKind {
    NONE,
    LOWPASS,
    BANDPASS,
    HIGHPASS
}

enum class AudioBus {
    SFX,
    MUSIC,
    AMBIENT
}

class PcmSynth {
    companion object {
        const val SAMPLE_RATE = 22050
        private const val CHUNK_FRAMES = 512
        private const val MAX_VOICES = 48
    }

    val whiteNoise: FloatArray
    val pinkNoise: FloatArray
    val pinkLoop: FloatArray
    val anvilBuffers: Array<FloatArray>

    private val voices = CopyOnWriteArrayList<ActiveVoice>()
    private val beds = CopyOnWriteArrayList<ContinuousBed>()

    @Volatile var masterVolume: Float = 0.9f
    @Volatile var musicVolume: Float = 0.75f
    @Volatile var sfxVolume: Float = 0.9f
    @Volatile var ambientVolume: Float = 0.85f
    @Volatile var muted: Boolean = false
    @Volatile var screenSilent: Boolean = false
    @Volatile var spiritMode: Boolean = false
    @Volatile var pausedByLifecycle: Boolean = false

    @Volatile private var running = false
    private var audioTrack: AudioTrack? = null
    private var renderThread: Thread? = null

    init {
        val len = SAMPLE_RATE * 2
        whiteNoise = FloatArray(len) { Random.nextFloat() * 2f - 1f }

        pinkNoise = FloatArray(len).also { out ->
            var b0 = 0.0; var b1 = 0.0; var b2 = 0.0
            var b3 = 0.0; var b4 = 0.0; var b5 = 0.0; var b6 = 0.0
            for (i in 0 until len) {
                val w = Random.nextDouble() * 2.0 - 1.0
                b0 = 0.99886 * b0 + w * 0.0555179
                b1 = 0.99332 * b1 + w * 0.0750759
                b2 = 0.96900 * b2 + w * 0.1538520
                b3 = 0.86650 * b3 + w * 0.3104856
                b4 = 0.55000 * b4 + w * 0.5329522
                b5 = -0.7616 * b5 - w * 0.0168980
                out[i] = ((b0 + b1 + b2 + b3 + b4 + b5 + b6 + w * 0.5362) * 0.075).toFloat().coerceIn(-1f, 1f)
                b6 = w * 0.115926
            }
        }

        val loopLen = SAMPLE_RATE * 6
        pinkLoop = FloatArray(loopLen).also { out ->
            var b0 = 0.0; var b1 = 0.0; var b2 = 0.0
            var b3 = 0.0; var b4 = 0.0; var b5 = 0.0; var b6 = 0.0
            for (i in 0 until loopLen) {
                val w = Random.nextDouble() * 2.0 - 1.0
                b0 = 0.99886 * b0 + w * 0.0555179
                b1 = 0.99332 * b1 + w * 0.0750759
                b2 = 0.96900 * b2 + w * 0.1538520
                b3 = 0.86650 * b3 + w * 0.3104856
                b4 = 0.55000 * b4 + w * 0.5329522
                b5 = -0.7616 * b5 - w * 0.0168980
                out[i] = ((b0 + b1 + b2 + b3 + b4 + b5 + b6 + w * 0.5362) * 0.08).toFloat().coerceIn(-1f, 1f)
                b6 = w * 0.115926
            }
            val fade = (SAMPLE_RATE * 0.2).toInt()
            for (i in 0 until fade) {
                val t = i.toFloat() / fade
                val tailIdx = loopLen - fade + i
                val blended = out[i] * t + out[tailIdx] * (1f - t)
                out[i] = blended
                out[tailIdx] = out[i]
            }
        }

        val durSec = 1.65
        val anvilFrames = (SAMPLE_RATE * durSec).toInt()
        val modesHz = doubleArrayOf(612.0, 918.0, 1274.0, 1682.0, 2110.0, 2596.0, 3148.0, 3810.0, 4620.0, 5680.0, 7120.0, 8840.0)
        val modesGain = doubleArrayOf(0.55, 0.34, 1.0, 0.72, 0.62, 0.44, 0.36, 0.24, 0.16, 0.095, 0.05, 0.025)
        val modesDecay = doubleArrayOf(0.58, 0.45, 0.88, 0.72, 0.64, 0.52, 0.41, 0.31, 0.22, 0.14, 0.085, 0.05)

        anvilBuffers = Array(4) { variant ->
            val pitchRatio = when (variant) {
                1 -> 0.94
                2 -> 1.07
                3 -> 1.015
                else -> 1.0
            }
            val buf = FloatArray(anvilFrames)
            for (m in modesHz.indices) {
                val freq = modesHz[m] * pitchRatio * (1.0 + (Random.nextDouble() - 0.5) * 0.008)
                val gain = modesGain[m]
                val tau = modesDecay[m]
                val phaseOffset = Random.nextDouble() * PI * 2.0
                val w = 2.0 * PI * freq / SAMPLE_RATE
                val decayStep = exp(-1.0 / (SAMPLE_RATE * tau))
                var env = gain * 0.24
                for (i in 0 until anvilFrames) {
                    val attack = if (i < 44) i / 44.0 else 1.0
                    buf[i] += (sin(i * w + phaseOffset) * env * attack).toFloat()
                    env *= decayStep
                    if (env < 1e-5) break
                }
            }
            // Add crisp hammer-to-face transient ping in first 12ms
            val pingFrames = (SAMPLE_RATE * 0.018).toInt().coerceAtMost(anvilFrames)
            for (i in 0 until pingFrames) {
                val t = i.toDouble() / SAMPLE_RATE
                val env = exp(-t / 0.004) * 0.18
                buf[i] += (sin(2.0 * PI * 3650.0 * pitchRatio * t) * env).toFloat()
            }
            buf
        }
    }

    @Synchronized
    fun ensureStarted() {
        if (running) return
        running = true
        val minBuf = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_STEREO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(CHUNK_FRAMES * 8)

        val track = try {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                        .build()
                )
                .setBufferSizeInBytes(minBuf)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        } catch (_: Throwable) {
            running = false
            return
        }

        if (track.state != AudioTrack.STATE_INITIALIZED) {
            try { track.release() } catch (_: Throwable) {}
            running = false
            return
        }

        audioTrack = track
        try {
            track.play()
        } catch (_: Throwable) {
            try { track.release() } catch (_: Throwable) {}
            audioTrack = null
            running = false
            return
        }

        renderThread = Thread({
            val mixL = FloatArray(CHUNK_FRAMES)
            val mixR = FloatArray(CHUNK_FRAMES)
            val pcm = ShortArray(CHUNK_FRAMES * 2)
            while (running) {
                if (pausedByLifecycle || muted || screenSilent || masterVolume <= 0.001f) {
                    try {
                        Thread.sleep(24)
                    } catch (_: InterruptedException) {
                        break
                    }
                    // Advance timers cleanly even while silent so expiring SFX don't queue up
                    advanceSilentVoices(CHUNK_FRAMES.toFloat() / SAMPLE_RATE)
                    continue
                }

                mixL.fill(0f)
                mixR.fill(0f)

                val spiritFactor = if (spiritMode) 0.55f else 1f
                val mGain = masterVolume.coerceIn(0f, 1.5f) * 0.72f
                val sfxG = sfxVolume.coerceIn(0f, 1.5f) * mGain * spiritFactor
                val musG = musicVolume.coerceIn(0f, 1.5f) * mGain * (if (spiritMode) 0.65f else 1f)
                val ambG = ambientVolume.coerceIn(0f, 1.5f) * mGain * (if (spiritMode) 0.5f else 1f)

                for (bed in beds) {
                    val bGain = when (bed.bus) {
                        AudioBus.SFX -> sfxG
                        AudioBus.MUSIC -> musG
                        AudioBus.AMBIENT -> ambG
                    }
                    if (bGain > 0.0005f) {
                        bed.render(mixL, mixR, CHUNK_FRAMES, bGain)
                    }
                }

                for (v in voices) {
                    val vGain = when (v.bus) {
                        AudioBus.SFX -> sfxG
                        AudioBus.MUSIC -> musG
                        AudioBus.AMBIENT -> ambG
                    }
                    val alive = v.render(mixL, mixR, CHUNK_FRAMES, vGain, spiritMode)
                    if (!alive) {
                        voices.remove(v)
                    }
                }

                for (i in 0 until CHUNK_FRAMES) {
                    // Warm soft clipping
                    val l = tanh(mixL[i].toDouble()).toFloat()
                    val r = tanh(mixR[i].toDouble()).toFloat()
                    pcm[i * 2] = (l * 32767f).toInt().coerceIn(-32768, 32767).toShort()
                    pcm[i * 2 + 1] = (r * 32767f).toInt().coerceIn(-32768, 32767).toShort()
                }

                val written = try {
                    track.write(pcm, 0, pcm.size)
                } catch (_: Throwable) {
                    break
                }
                if (written < 0) break
            }
        }, "ValenfordAudioThread").apply {
            isDaemon = true
            priority = Thread.MAX_PRIORITY - 1
            start()
        }
    }

    private fun advanceSilentVoices(dt: Float) {
        for (v in voices) {
            v.elapsed += dt
            if (v.elapsed >= v.totalDuration) {
                voices.remove(v)
            }
        }
    }

    fun shutdown() {
        running = false
        try { renderThread?.interrupt() } catch (_: Throwable) {}
        renderThread = null
        try {
            audioTrack?.pause()
            audioTrack?.flush()
            audioTrack?.release()
        } catch (_: Throwable) {}
        audioTrack = null
        voices.clear()
        beds.clear()
    }

    fun playTone(
        waveform: Waveform = Waveform.TRIANGLE,
        freqStart: Float,
        freqEnd: Float = freqStart,
        durationSec: Float,
        gain: Float,
        delaySec: Float = 0f,
        attackSec: Float = 0.006f,
        pan: Float = 0f,
        bus: AudioBus = AudioBus.SFX,
        filterType: FilterKind = FilterKind.NONE,
        filterFreq: Float = 2000f,
        filterFreqEnd: Float = filterFreq,
        filterQ: Float = 1.0f,
        vibratoHz: Float = 0f,
        vibratoDepthHz: Float = 0f,
        expPitch: Boolean = true,
        buffer: FloatArray? = null,
        bufferRate: Float = 1f,
    ) {
        if (muted || screenSilent || pausedByLifecycle) return
        ensureStarted()
        if (!running) return
        if (voices.size >= MAX_VOICES) {
            voices.firstOrNull()?.let { voices.remove(it) }
        }
        voices.add(
            ActiveVoice(
                waveform = waveform,
                freqStart = freqStart.coerceAtLeast(20f),
                freqEnd = freqEnd.coerceAtLeast(20f),
                durationSec = durationSec.coerceAtLeast(0.015f),
                gain = gain,
                delaySec = delaySec.coerceAtLeast(0f),
                attackSec = attackSec.coerceIn(0.002f, durationSec * 0.8f),
                pan = pan.coerceIn(-1f, 1f),
                bus = bus,
                filterType = filterType,
                filterFreq = filterFreq.coerceIn(40f, SAMPLE_RATE * 0.45f),
                filterFreqEnd = filterFreqEnd.coerceIn(40f, SAMPLE_RATE * 0.45f),
                filterQ = filterQ.coerceIn(0.4f, 12f),
                vibratoHz = vibratoHz,
                vibratoDepthHz = vibratoDepthHz,
                expPitch = expPitch,
                buffer = buffer,
                bufferRate = bufferRate,
            )
        )
    }

    fun addBed(bed: ContinuousBed) {
        beds.addIfAbsent(bed)
    }

    fun removeBed(bed: ContinuousBed) {
        beds.remove(bed)
    }

    fun clearAllVoicesAndBeds() {
        voices.clear()
        beds.clear()
    }
}

private class ActiveVoice(
    val waveform: Waveform,
    val freqStart: Float,
    val freqEnd: Float,
    val durationSec: Float,
    val gain: Float,
    val delaySec: Float,
    val attackSec: Float,
    val pan: Float,
    val bus: AudioBus,
    val filterType: FilterKind,
    val filterFreq: Float,
    val filterFreqEnd: Float,
    val filterQ: Float,
    val vibratoHz: Float,
    val vibratoDepthHz: Float,
    val expPitch: Boolean,
    val buffer: FloatArray?,
    val bufferRate: Float,
) {
    val totalDuration = delaySec + durationSec
    var elapsed = 0f
    private var phase = 0.0
    private var vibPhase = 0.0
    private var bufPos = 0.0
    private var lastFilterFreq = -1f
    private val biquad = BiquadFilter()

    fun render(mixL: FloatArray, mixR: FloatArray, frames: Int, busGain: Float, spiritMode: Boolean): Boolean {
        val dt = 1f / PcmSynth.SAMPLE_RATE
        val panAngle = ((pan + 1f) * 0.5f) * (PI.toFloat() * 0.5f)
        val gL = cos(panAngle) * busGain
        val gR = sin(panAngle) * busGain

        for (i in 0 until frames) {
            elapsed += dt
            if (elapsed < delaySec) continue
            val localT = elapsed - delaySec
            if (localT >= durationSec) return false

            val progress = (localT / durationSec).coerceIn(0f, 1f)
            val env = if (localT < attackSec) {
                (localT / attackSec) * gain
            } else {
                val relFrac = ((localT - attackSec) / (durationSec - attackSec).coerceAtLeast(0.005f)).coerceIn(0f, 1f)
                // Smooth exponential release tail down to zero
                val expDecay = 0.001.pow(relFrac.toDouble()).toFloat()
                gain * expDecay * (1f - relFrac * 0.08f)
            }

            var sample = if (waveform == Waveform.BUFFER && buffer != null && buffer.isNotEmpty()) {
                val idx = bufPos.toInt()
                val frac = (bufPos - idx).toFloat()
                val s0 = buffer[idx % buffer.size]
                val s1 = buffer[(idx + 1) % buffer.size]
                bufPos += bufferRate
                s0 + (s1 - s0) * frac
            } else {
                var f = if (expPitch && freqStart > 0f && freqEnd > 0f && freqStart != freqEnd) {
                    freqStart * (freqEnd / freqStart).toDouble().pow(progress.toDouble()).toFloat()
                } else {
                    freqStart + (freqEnd - freqStart) * progress
                }
                if (vibratoHz > 0f && vibratoDepthHz != 0f) {
                    vibPhase += 2.0 * PI * vibratoHz * dt
                    f += (sin(vibPhase) * vibratoDepthHz).toFloat()
                }
                phase += 2.0 * PI * f.coerceAtLeast(18f) * dt
                if (phase > 2.0 * PI) phase -= 2.0 * PI
                when (waveform) {
                    Waveform.SINE -> sin(phase).toFloat()
                    Waveform.TRIANGLE -> (1.0 - 4.0 * abs((phase / (2.0 * PI) + 0.25) % 1.0 - 0.5)).toFloat()
                    Waveform.SAWTOOTH -> ((phase / PI) - 1.0).toFloat()
                    Waveform.SQUARE -> if (phase < PI) 0.7f else -0.7f
                    Waveform.BUFFER -> 0f
                }
            }

            if (filterType != FilterKind.NONE) {
                var ff = filterFreq + (filterFreqEnd - filterFreq) * progress
                if (spiritMode && filterType == FilterKind.LOWPASS) {
                    ff = min(ff, 1200f)
                }
                if (abs(ff - lastFilterFreq) > 4f) {
                    biquad.configure(filterType, ff.toDouble(), filterQ.toDouble(), PcmSynth.SAMPLE_RATE.toDouble())
                    lastFilterFreq = ff
                }
                sample = biquad.process(sample)
            }

            val out = sample * env
            mixL[i] += out * gL
            mixR[i] += out * gR
        }
        return true
    }
}

class ContinuousBed(
    private val buffer: FloatArray,
    private val filterType: FilterKind,
    private val baseCutoffHz: Float,
    private val filterQ: Float,
    private val lfoRateHz: Float,
    private val lfoDepthHz: Float,
    private val pan: Float = 0f,
    val bus: AudioBus = AudioBus.AMBIENT,
) {
    @Volatile var targetGain: Float = 0f
    @Volatile var dynamicCutoffHz: Float = baseCutoffHz
    private var currentGain: Float = 0f
    private var idx = Random.nextInt(max(1, buffer.size))
    private var lfoPhase = Random.nextDouble() * PI * 2.0
    private val biquad = BiquadFilter()
    private var updateCount = 0

    fun render(mixL: FloatArray, mixR: FloatArray, frames: Int, busGain: Float) {
        val dt = 1.0 / PcmSynth.SAMPLE_RATE
        val panAngle = ((pan + 1f) * 0.5f) * (PI.toFloat() * 0.5f)
        val gL = cos(panAngle) * busGain
        val gR = sin(panAngle) * busGain
        val step = 0.0015f

        for (i in 0 until frames) {
            currentGain += (targetGain - currentGain) * step
            if (currentGain < 0.0001f && targetGain < 0.0001f) {
                idx = (idx + 1) % buffer.size
                continue
            }
            lfoPhase += 2.0 * PI * lfoRateHz * dt
            if ((updateCount++ and 31) == 0) {
                val modFreq = (dynamicCutoffHz + sin(lfoPhase).toFloat() * lfoDepthHz)
                    .coerceIn(60f, PcmSynth.SAMPLE_RATE * 0.44f)
                biquad.configure(filterType, modFreq.toDouble(), filterQ.toDouble(), PcmSynth.SAMPLE_RATE.toDouble())
            }
            val raw = buffer[idx]
            idx = (idx + 1) % buffer.size
            val filtered = biquad.process(raw) * currentGain
            mixL[i] += filtered * gL
            mixR[i] += filtered * gR
        }
    }
}

class BiquadFilter {
    private var b0 = 1.0
    private var b1 = 0.0
    private var b2 = 0.0
    private var a1 = 0.0
    private var a2 = 0.0
    private var x1 = 0.0
    private var x2 = 0.0
    private var y1 = 0.0
    private var y2 = 0.0

    fun configure(kind: FilterKind, freqHz: Double, q: Double, sampleRate: Double) {
        val clampedFreq = freqHz.coerceIn(30.0, sampleRate * 0.45)
        val w0 = 2.0 * PI * clampedFreq / sampleRate
        val cosW = cos(w0)
        val sinW = sin(w0)
        val alpha = sinW / (2.0 * q.coerceAtLeast(0.35))
        var a0 = 1.0
        when (kind) {
            FilterKind.LOWPASS -> {
                b0 = (1.0 - cosW) * 0.5
                b1 = 1.0 - cosW
                b2 = (1.0 - cosW) * 0.5
                a0 = 1.0 + alpha
                a1 = -2.0 * cosW
                a2 = 1.0 - alpha
            }
            FilterKind.BANDPASS -> {
                b0 = alpha
                b1 = 0.0
                b2 = -alpha
                a0 = 1.0 + alpha
                a1 = -2.0 * cosW
                a2 = 1.0 - alpha
            }
            FilterKind.HIGHPASS -> {
                b0 = (1.0 + cosW) * 0.5
                b1 = -(1.0 + cosW)
                b2 = (1.0 + cosW) * 0.5
                a0 = 1.0 + alpha
                a1 = -2.0 * cosW
                a2 = 1.0 - alpha
            }
            FilterKind.NONE -> {
                b0 = 1.0; b1 = 0.0; b2 = 0.0; a0 = 1.0; a1 = 0.0; a2 = 0.0
            }
        }
        b0 /= a0; b1 /= a0; b2 /= a0; a1 /= a0; a2 /= a0
    }

    fun process(x: Float): Float {
        val xd = x.toDouble()
        val y = b0 * xd + b1 * x1 + b2 * x2 - a1 * y1 - a2 * y2
        x2 = x1
        x1 = xd
        y2 = y1
        y1 = y
        return y.toFloat()
    }
}
