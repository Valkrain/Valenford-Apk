package com.example.game.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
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
        private const val TAG = "ValenfordAudio"
        const val SAMPLE_RATE = 44100
        private const val CHUNK_FRAMES = 1024
        private const val MAX_VOICES = 56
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
    @Volatile var hearthVolume: Float = 0.80f
    @Volatile var anomalyVolume: Float = 0.85f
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
                out[i] = ((b0 + b1 + b2 + b3 + b4 + b5 + b6 + w * 0.5362) * 0.08).toFloat().coerceIn(-1f, 1f)
                b6 = w * 0.115926
            }
        }

        val loopLen = SAMPLE_RATE * 4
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
                out[i] = ((b0 + b1 + b2 + b3 + b4 + b5 + b6 + w * 0.5362) * 0.085).toFloat().coerceIn(-1f, 1f)
                b6 = w * 0.115926
            }
            val fade = (SAMPLE_RATE * 0.18).toInt()
            for (i in 0 until fade) {
                val t = i.toFloat() / fade
                val tailIdx = loopLen - fade + i
                val blended = out[i] * t + out[tailIdx] * (1f - t)
                out[i] = blended
                out[tailIdx] = blended
            }
        }

        // Synthesize 4 resonant forged-steel blacksmith anvil strike buffers at 44.1 kHz
        val durSec = 1.65
        val anvilFrames = (SAMPLE_RATE * durSec).toInt()
        val modesHz = doubleArrayOf(
            584.0, 912.0, 1286.0, 1715.0, 2178.0, 2710.0,
            3340.0, 4120.0, 5040.0, 6180.0, 7640.0, 9320.0
        )
        val modesGain = doubleArrayOf(
            0.62, 0.42, 1.00, 0.78, 0.66, 0.52,
            0.42, 0.30, 0.21, 0.13, 0.075, 0.04
        )
        val modesDecay = doubleArrayOf(
            0.68, 0.54, 1.05, 0.84, 0.72, 0.58,
            0.46, 0.35, 0.25, 0.16, 0.10, 0.06
        )

        anvilBuffers = Array(4) { variant ->
            val pitchRatio = when (variant) {
                1 -> 0.945
                2 -> 1.065
                3 -> 1.015
                else -> 1.0
            }
            val buf = FloatArray(anvilFrames)
            val attackSamples = (SAMPLE_RATE * 0.0018).toInt().coerceAtLeast(1)

            // Fast trig-recurrence modal bank
            for (m in modesHz.indices) {
                val freq = modesHz[m] * pitchRatio * (1.0 + (Random.nextDouble() - 0.5) * 0.007)
                if (freq >= SAMPLE_RATE * 0.46) continue
                val tau = modesDecay[m]
                val w = 2.0 * PI * freq / SAMPLE_RATE
                val cosW = cos(w)
                val sinW = sin(w)
                val phase0 = Random.nextDouble() * PI * 2.0
                var s = sin(phase0)
                var c = cos(phase0)
                val decayStep = exp(-1.0 / (SAMPLE_RATE * tau))
                var env = modesGain[m]
                for (i in 0 until anvilFrames) {
                    val att = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
                    buf[i] += (s * env * att).toFloat()
                    val nextS = s * cosW + c * sinW
                    val nextC = c * cosW - s * sinW
                    s = nextS
                    c = nextC
                    env *= decayStep
                    if (env < 1e-4) break
                }
            }

            // Crisp hammer-to-face steel impact ping (first 24ms) + iron-block body thud (first 45ms)
            val transFrames = (SAMPLE_RATE * 0.045).toInt().coerceAtMost(anvilFrames)
            for (i in 0 until transFrames) {
                val t = i.toDouble() / SAMPLE_RATE
                val pingEnv = exp(-t / 0.0055) * 0.75
                val ping = sin(2.0 * PI * 3780.0 * pitchRatio * t) + 0.55 * sin(2.0 * PI * 5420.0 * pitchRatio * t)
                val thudEnv = exp(-t / 0.014) * 0.95
                val thudFreq = 155.0 * exp(-t * 28.0) + 52.0
                val thud = sin(2.0 * PI * thudFreq * t)
                buf[i] += (ping * pingEnv + thud * thudEnv).toFloat()
            }

            // Peak-normalize to 0.92f so anvil strikes always hit with commanding volume
            var peak = 0.001f
            for (v in buf) {
                val a = abs(v)
                if (a > peak) peak = a
            }
            val norm = 0.92f / peak
            for (i in buf.indices) {
                buf[i] *= norm
            }
            buf
        }
    }

    @Synchronized
    fun ensureStarted() {
        if (running && renderThread?.isAlive == true) return
        running = true

        val sysMin = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_STEREO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        val bufBytes = if (sysMin > 0) {
            max(sysMin * 2, CHUNK_FRAMES * 8)
        } else {
            CHUNK_FRAMES * 16
        }

        val track = try {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                        .build()
                )
                .setBufferSizeInBytes(bufBytes)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to build AudioTrack", t)
            running = false
            return
        }

        if (track.state != AudioTrack.STATE_INITIALIZED) {
            Log.e(TAG, "AudioTrack uninitialized (state=${track.state})")
            try { track.release() } catch (_: Throwable) {}
            running = false
            return
        }

        audioTrack = track
        try {
            track.play()
        } catch (t: Throwable) {
            Log.e(TAG, "AudioTrack.play() failed", t)
            try { track.release() } catch (_: Throwable) {}
            audioTrack = null
            running = false
            return
        }

        renderThread = Thread({
            val mixL = FloatArray(CHUNK_FRAMES)
            val mixR = FloatArray(CHUNK_FRAMES)
            val pcm = ShortArray(CHUNK_FRAMES * 2)
            val silence = ShortArray(CHUNK_FRAMES * 2)
            var trackPaused = false

            try {
                while (running) {
                    if (pausedByLifecycle) {
                        if (!trackPaused) {
                            try { track.pause() } catch (_: Throwable) {}
                            trackPaused = true
                        }
                        try {
                            Thread.sleep(30)
                        } catch (_: InterruptedException) {
                            break
                        }
                        advanceSilentVoices(0.030f)
                        continue
                    } else if (trackPaused) {
                        try { track.play() } catch (_: Throwable) {}
                        trackPaused = false
                    }

                    if (muted || screenSilent || masterVolume <= 0.001f) {
                        advanceSilentVoices(CHUNK_FRAMES.toFloat() / SAMPLE_RATE)
                        val written = try {
                            track.write(silence, 0, silence.size, AudioTrack.WRITE_BLOCKING)
                        } catch (t: Throwable) {
                            Log.w(TAG, "AudioTrack silence write failed", t)
                            break
                        }
                        if (written < 0) {
                            Log.w(TAG, "AudioTrack silence write returned $written")
                            break
                        }
                        continue
                    }

                    mixL.fill(0f)
                    mixR.fill(0f)

                    val spiritFactor = if (spiritMode) 0.58f else 1f
                    val mGain = masterVolume.coerceIn(0f, 1.5f) * 1.25f
                    val sfxG = sfxVolume.coerceIn(0f, 1.5f) * mGain * spiritFactor
                    val musG = musicVolume.coerceIn(0f, 1.5f) * mGain * (if (spiritMode) 0.68f else 1f)
                    val ambG = ambientVolume.coerceIn(0f, 1.5f) * mGain * (if (spiritMode) 0.55f else 1f)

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
                        // Warm soft limiting so boosted cues stay rich and punchy without harsh clipping
                        val l = tanh(mixL[i].toDouble()).toFloat()
                        val r = tanh(mixR[i].toDouble()).toFloat()
                        pcm[i * 2] = (l * 32767f).toInt().coerceIn(-32768, 32767).toShort()
                        pcm[i * 2 + 1] = (r * 32767f).toInt().coerceIn(-32768, 32767).toShort()
                    }

                    val written = try {
                        track.write(pcm, 0, pcm.size, AudioTrack.WRITE_BLOCKING)
                    } catch (t: Throwable) {
                        Log.w(TAG, "AudioTrack write failed", t)
                        break
                    }
                    if (written < 0) {
                        Log.w(TAG, "AudioTrack write returned error $written")
                        break
                    }
                }
            } finally {
                // Always reset state cleanly so a disconnect/error auto-recovers on next ensureStarted()
                running = false
                try { track.pause() } catch (_: Throwable) {}
                try { track.flush() } catch (_: Throwable) {}
                try { track.release() } catch (_: Throwable) {}
                synchronized(this@PcmSynth) {
                    if (audioTrack === track) {
                        audioTrack = null
                    }
                    if (renderThread === Thread.currentThread()) {
                        renderThread = null
                    }
                }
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

    @Synchronized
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
        preserveBufferEnvelope: Boolean = false,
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
                attackSec = attackSec.coerceIn(0.0015f, durationSec * 0.8f),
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
                preserveBufferEnvelope = preserveBufferEnvelope,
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
    val preserveBufferEnvelope: Boolean,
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
            val env = if (preserveBufferEnvelope) {
                val attackEnv = if (localT < attackSec) (localT / attackSec) else 1f
                val tailSec = 0.03f
                val remain = durationSec - localT
                val tailEnv = if (remain < tailSec) (remain / tailSec).coerceIn(0f, 1f) else 1f
                gain * attackEnv * tailEnv
            } else if (localT < attackSec) {
                (localT / attackSec) * gain
            } else {
                val relFrac = ((localT - attackSec) / (durationSec - attackSec).coerceAtLeast(0.005f)).coerceIn(0f, 1f)
                val expDecay = 0.008.pow(relFrac.toDouble()).toFloat()
                gain * expDecay * (1f - relFrac * 0.06f)
            }

            var sample = if (waveform == Waveform.BUFFER && buffer != null && buffer.isNotEmpty()) {
                val idx = bufPos.toInt()
                if (preserveBufferEnvelope && idx >= buffer.size - 1) return false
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
        val step = 0.0008f

        for (i in 0 until frames) {
            currentGain += (targetGain - currentGain) * step
            if (currentGain < 0.0001f && targetGain < 0.0001f) {
                idx = (idx + 1) % buffer.size
                continue
            }
            lfoPhase += 2.0 * PI * lfoRateHz * dt
            if ((updateCount++ and 63) == 0) {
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
        if (!y.isFinite()) {
            x1 = 0.0; x2 = 0.0; y1 = 0.0; y2 = 0.0
            return 0f
        }
        x2 = x1
        x1 = xd
        y2 = y1
        y1 = y
        return y.toFloat()
    }
}
