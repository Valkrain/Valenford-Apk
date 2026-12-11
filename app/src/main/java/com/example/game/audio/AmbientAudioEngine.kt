package com.example.game.audio

import com.example.game.model.BiomeId
import com.example.game.model.WeatherKind
import java.util.Timer
import java.util.TimerTask
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

data class AmbientWeights(
    val day: Double,
    val dusk: Double,
    val night: Double,
    val twilight: Double,
    val breeze: Double,
    val weather: WeatherKind,
)

data class AmbientContext(
    val biome: BiomeId = BiomeId.VALENFORD,
    val isIndoors: Boolean = false,
    val isDead: Boolean = false,
    val paused: Boolean = false,
    val weather: WeatherKind = WeatherKind.CLEAR,
)

class AmbientAudioEngine(private val synth: PcmSynth) {
    private var running = false
    private var timer: Timer? = null
    private var lastWeights = AmbientWeights(0.8, 0.0, 0.0, 0.0, 0.5, WeatherKind.CLEAR)
    private var lastContext = AmbientContext()
    private var nextTickAtMs = 0L

    private var dayWindBed: ContinuousBed? = null
    private var leafShimmerBed: ContinuousBed? = null
    private var nightAirBed: ContinuousBed? = null
    private var nightLeafBed: ContinuousBed? = null
    private var biomeBed: ContinuousBed? = null
    private var weatherBed: ContinuousBed? = null

    private var lastBirdAtMs = 0L
    private var lastDistantBirdAtMs = 0L
    private var lastCricketAtMs = 0L
    private var lastKatydidAtMs = 0L
    private var lastOwlAtMs = 0L
    private var lastNightjarAtMs = 0L
    private var lastFrogAtMs = 0L
    private var lastGustAtMs = 0L
    private var lastRustleAtMs = 0L
    private var lastThunderAtMs = 0L
    private var lastSongPhase = -1

    fun start() {
        if (running) return
        running = true
        synth.ensureStarted()

        dayWindBed = ContinuousBed(
            buffer = synth.pinkLoop,
            filterType = FilterKind.BANDPASS,
            baseCutoffHz = 285f,
            filterQ = 0.85f,
            lfoRateHz = 0.055f,
            lfoDepthHz = 70f,
            pan = -0.1f,
            bus = AudioBus.AMBIENT,
        ).also { synth.addBed(it) }

        leafShimmerBed = ContinuousBed(
            buffer = synth.pinkLoop,
            filterType = FilterKind.BANDPASS,
            baseCutoffHz = 1850f,
            filterQ = 1.15f,
            lfoRateHz = 0.09f,
            lfoDepthHz = 260f,
            pan = 0.14f,
            bus = AudioBus.AMBIENT,
        ).also { synth.addBed(it) }

        nightAirBed = ContinuousBed(
            buffer = synth.pinkLoop,
            filterType = FilterKind.BANDPASS,
            baseCutoffHz = 210f,
            filterQ = 0.8f,
            lfoRateHz = 0.042f,
            lfoDepthHz = 48f,
            pan = 0.08f,
            bus = AudioBus.AMBIENT,
        ).also { synth.addBed(it) }

        nightLeafBed = ContinuousBed(
            buffer = synth.pinkLoop,
            filterType = FilterKind.BANDPASS,
            baseCutoffHz = 1280f,
            filterQ = 1.0f,
            lfoRateHz = 0.07f,
            lfoDepthHz = 160f,
            pan = -0.15f,
            bus = AudioBus.AMBIENT,
        ).also { synth.addBed(it) }

        biomeBed = ContinuousBed(
            buffer = synth.pinkLoop,
            filterType = FilterKind.BANDPASS,
            baseCutoffHz = 420f,
            filterQ = 0.9f,
            lfoRateHz = 0.06f,
            lfoDepthHz = 95f,
            pan = 0f,
            bus = AudioBus.AMBIENT,
        ).also { synth.addBed(it) }

        weatherBed = ContinuousBed(
            buffer = synth.pinkLoop,
            filterType = FilterKind.LOWPASS,
            baseCutoffHz = 1200f,
            filterQ = 0.65f,
            lfoRateHz = 0.08f,
            lfoDepthHz = 220f,
            pan = 0f,
            bus = AudioBus.AMBIENT,
        ).also { synth.addBed(it) }

        nextTickAtMs = System.currentTimeMillis() + 350L
        timer = Timer("ValenfordAmbience", true).apply {
            scheduleAtFixedRate(object : TimerTask() {
                override fun run() {
                    if (!running) return
                    val now = System.currentTimeMillis()
                    if (now < nextTickAtMs) return
                    if (lastContext.paused || synth.muted || synth.screenSilent || synth.pausedByLifecycle) {
                        nextTickAtMs = now + 400L
                        return
                    }
                    tickScheduledCalls(now)
                    nextTickAtMs = now + 220L + Random.nextLong(140)
                }
            }, 250L, 220L)
        }
    }

    fun stop() {
        running = false
        timer?.cancel()
        timer = null
        dayWindBed?.let { synth.removeBed(it) }
        leafShimmerBed?.let { synth.removeBed(it) }
        nightAirBed?.let { synth.removeBed(it) }
        nightLeafBed?.let { synth.removeBed(it) }
        biomeBed?.let { synth.removeBed(it) }
        weatherBed?.let { synth.removeBed(it) }
        dayWindBed = null
        leafShimmerBed = null
        nightAirBed = null
        nightLeafBed = null
        biomeBed = null
        weatherBed = null
    }

    fun update(timeOfDay: Double, ctx: AmbientContext) {
        lastContext = ctx
        val w = computeAmbientWeights(timeOfDay, ctx.biome, ctx.isIndoors, ctx.isDead, ctx.weather)
        lastWeights = w
        if (!running) return

        val quietMult = when {
            ctx.paused -> 0.15f
            ctx.isIndoors -> 0.28f
            ctx.isDead -> 0.45f
            else -> 1.0f
        }
        val biomeWindBoost = when (ctx.biome) {
            BiomeId.COAST -> 1.35f
            BiomeId.IRONCRAG -> 1.28f
            BiomeId.CALDERA -> 1.15f
            BiomeId.WOODS -> 0.92f
            else -> 1.0f
        }

        dayWindBed?.targetGain = (w.day * 0.13 + w.breeze * 0.05).toFloat() * biomeWindBoost * quietMult
        leafShimmerBed?.targetGain =
            if (ctx.biome == BiomeId.WOODS || ctx.biome == BiomeId.VALENFORD) {
                (w.day * 0.036 * w.breeze).toFloat() * quietMult
            } else {
                0f
            }
        nightAirBed?.targetGain = (w.night * 0.11 + w.dusk * 0.04).toFloat() * quietMult
        nightLeafBed?.targetGain =
            if (ctx.biome == BiomeId.WOODS || ctx.biome == BiomeId.VALENFORD) {
                (w.night * 0.025).toFloat() * quietMult
            } else {
                0f
            }

        when (ctx.biome) {
            BiomeId.COAST -> {
                biomeBed?.dynamicCutoffHz = 460f
                biomeBed?.targetGain = 0.095f * quietMult
            }
            BiomeId.CALDERA -> {
                biomeBed?.dynamicCutoffHz = 165f
                biomeBed?.targetGain = 0.085f * quietMult
            }
            BiomeId.IRONCRAG -> {
                biomeBed?.dynamicCutoffHz = 360f
                biomeBed?.targetGain = 0.058f * quietMult
            }
            BiomeId.RUINS -> {
                biomeBed?.dynamicCutoffHz = 230f
                biomeBed?.targetGain = 0.048f * quietMult
            }
            BiomeId.WOODS -> {
                biomeBed?.dynamicCutoffHz = 620f
                biomeBed?.targetGain = 0.032f * quietMult
            }
            BiomeId.VALENFORD -> {
                biomeBed?.dynamicCutoffHz = 510f
                biomeBed?.targetGain = 0.022f * quietMult
            }
        }

        when (ctx.weather) {
            WeatherKind.RAIN -> {
                weatherBed?.dynamicCutoffHz = 1950f
                weatherBed?.targetGain = 0.145f * quietMult
            }
            WeatherKind.STORM -> {
                weatherBed?.dynamicCutoffHz = 2400f
                weatherBed?.targetGain = 0.21f * quietMult
            }
            WeatherKind.BLIZZARD -> {
                weatherBed?.dynamicCutoffHz = 720f
                weatherBed?.targetGain = 0.175f * quietMult
            }
            WeatherKind.FOG -> {
                weatherBed?.dynamicCutoffHz = 380f
                weatherBed?.targetGain = 0.045f * quietMult
            }
            WeatherKind.HEATWAVE -> {
                weatherBed?.dynamicCutoffHz = 290f
                weatherBed?.targetGain = 0.055f * quietMult
            }
            WeatherKind.CLEAR -> {
                weatherBed?.targetGain = 0f
            }
        }
    }

    private fun tickScheduledCalls(now: Long) {
        val ctx = lastContext
        val w = lastWeights
        val indoorsScale = if (ctx.isIndoors) 0.25f else 1f
        val stormSuppress = if (ctx.weather == WeatherKind.STORM || ctx.weather == WeatherKind.BLIZZARD) 0.35f else 1f

        // Birds active during day & twilight outdoors in vegetated biomes
        val birdChance = (w.day * 0.7 + w.twilight * 0.45) *
            if (ctx.biome in setOf(BiomeId.WOODS, BiomeId.VALENFORD, BiomeId.COAST)) 1.0 else 0.35
        if (!ctx.isIndoors && birdChance > 0.2 && now - lastBirdAtMs > (2600 + Random.nextLong(2400))) {
            if (Random.nextDouble() < birdChance * stormSuppress * 0.55) {
                lastBirdAtMs = now
                playBirdChirp((birdChance * 0.85).toFloat() * indoorsScale)
            }
        }

        // Distant dove/cuckoo
        if (!ctx.isIndoors && (w.day > 0.3 || w.twilight > 0.3) && now - lastDistantBirdAtMs > 9500) {
            if (Random.nextDouble() < 0.22 * stormSuppress) {
                lastDistantBirdAtMs = now
                playDistantBird(0.75f * indoorsScale)
            }
        }

        // Crickets & katydids at dusk/night
        val nightInsectChance = w.night * 0.85 + w.dusk * 0.5
        if (!ctx.isIndoors && nightInsectChance > 0.25 && ctx.biome != BiomeId.CALDERA) {
            if (now - lastCricketAtMs > (1200 + Random.nextLong(1400)) && Random.nextDouble() < nightInsectChance * stormSuppress) {
                lastCricketAtMs = now
                playCricket((nightInsectChance * 0.7f).toFloat() * indoorsScale)
            }
            if (now - lastKatydidAtMs > (3800 + Random.nextLong(2600)) && Random.nextDouble() < nightInsectChance * 0.45 * stormSuppress) {
                lastKatydidAtMs = now
                playKatydid(0.65f * indoorsScale)
            }
        }

        // Owls & nightjars in deep night
        if (!ctx.isIndoors && w.night > 0.35) {
            if (now - lastOwlAtMs > 8800 && Random.nextDouble() < w.night * 0.32 * stormSuppress) {
                lastOwlAtMs = now
                playOwl(0.8f * indoorsScale)
            }
            if (ctx.biome == BiomeId.WOODS && now - lastNightjarAtMs > 12000 && Random.nextDouble() < 0.24) {
                lastNightjarAtMs = now
                playNightjar(0.65f * indoorsScale)
            }
        }

        // Frogs near Woods/Coast at dusk/night
        if (!ctx.isIndoors && (ctx.biome == BiomeId.WOODS || ctx.biome == BiomeId.COAST) &&
            (w.night > 0.25 || w.dusk > 0.35) &&
            now - lastFrogAtMs > 4600 && Random.nextDouble() < 0.36
        ) {
            lastFrogAtMs = now
            playFrog(0.7f * indoorsScale)
        }

        // Gust swells
        if (now - lastGustAtMs > 7500 && Random.nextDouble() < 0.28 * w.breeze) {
            lastGustAtMs = now
            playWindGust((0.6f * w.breeze).toFloat() * indoorsScale)
        }

        // Distant thunder during Storm
        if (ctx.weather == WeatherKind.STORM && now - lastThunderAtMs > 7800 && Random.nextDouble() < 0.42) {
            lastThunderAtMs = now
            playThunder(0.85f * if (ctx.isIndoors) 0.5f else 1f)
        }

        // Soft woodland leaf rustle
        if (!ctx.isIndoors && (ctx.biome == BiomeId.WOODS || ctx.biome == BiomeId.VALENFORD) &&
            now - lastRustleAtMs > 6400 && Random.nextDouble() < 0.25
        ) {
            lastRustleAtMs = now
            playRustle(0.6f)
        }
    }

    private fun playBirdChirp(scale: Float) {
        val pan = Random.nextFloat() * 1.4f - 0.7f
        val style = if (Random.nextInt(6) == lastSongPhase) (Random.nextInt(5) + 1 + lastSongPhase) % 6 else Random.nextInt(6)
        lastSongPhase = style
        val g = 0.042f * scale
        when (style) {
            0 -> {
                // Songbird sweet 3-note trill
                val notes = floatArrayOf(2180f, 2640f, 2420f)
                notes.forEachIndexed { idx, f ->
                    synth.playTone(Waveform.SINE, f, f * 1.08f, 0.085f, g, delaySec = idx * 0.11f, pan = pan, bus = AudioBus.AMBIENT)
                }
            }
            1 -> {
                // Robin cheerful warble
                val notes = floatArrayOf(1920f, 2320f, 2060f, 2540f)
                notes.forEachIndexed { idx, f ->
                    synth.playTone(Waveform.TRIANGLE, f, f * 0.94f, 0.095f, g * 0.85f, delaySec = idx * 0.115f, pan = pan, filterType = FilterKind.LOWPASS, filterFreq = 3200f, bus = AudioBus.AMBIENT)
                }
            }
            2 -> {
                // Woodland thrush warm flute-like call
                synth.playTone(Waveform.SINE, 1480f, 1780f, 0.19f, g, pan = pan, bus = AudioBus.AMBIENT)
                synth.playTone(Waveform.SINE, 1660f, 1520f, 0.22f, g * 0.9f, delaySec = 0.21f, pan = pan, bus = AudioBus.AMBIENT)
            }
            3 -> {
                // Wren sparkling descending cascade
                for (i in 0 until 5) {
                    val f = 3100f - i * 190f
                    synth.playTone(Waveform.SINE, f, f * 0.92f, 0.055f, g * 0.85f, delaySec = i * 0.065f, pan = pan, bus = AudioBus.AMBIENT)
                }
            }
            4 -> {
                // Rising goldfinch twitter
                for (i in 0 until 3) {
                    val f = 2250f + i * 240f
                    synth.playTone(Waveform.SINE, f, f * 1.15f, 0.065f, g * 0.9f, delaySec = i * 0.08f, pan = pan, bus = AudioBus.AMBIENT)
                }
            }
            else -> {
                // Two-tone chickadee call
                synth.playTone(Waveform.SINE, 2520f, 2500f, 0.11f, g, pan = pan, bus = AudioBus.AMBIENT)
                synth.playTone(Waveform.SINE, 2140f, 2110f, 0.14f, g * 0.9f, delaySec = 0.14f, pan = pan, bus = AudioBus.AMBIENT)
            }
        }
    }

    private fun playDistantBird(scale: Float) {
        val pan = if (Random.nextBoolean()) -0.68f else 0.68f
        val g = 0.028f * scale
        if (Random.nextBoolean()) {
            // Wood dove coo-ooo
            synth.playTone(Waveform.SINE, 520f, 470f, 0.26f, g, pan = pan, bus = AudioBus.AMBIENT)
            synth.playTone(Waveform.SINE, 480f, 420f, 0.34f, g * 0.9f, delaySec = 0.30f, pan = pan, bus = AudioBus.AMBIENT)
        } else {
            // Distant cuckoo
            synth.playTone(Waveform.SINE, 790f, 775f, 0.16f, g, pan = pan, bus = AudioBus.AMBIENT)
            synth.playTone(Waveform.SINE, 625f, 610f, 0.22f, g * 0.85f, delaySec = 0.22f, pan = pan, bus = AudioBus.AMBIENT)
        }
    }

    private fun playCricket(scale: Float) {
        val pan = Random.nextFloat() * 1.5f - 0.75f
        val base = floatArrayOf(3980f, 4240f, 4480f, 3760f)[Random.nextInt(4)]
        val pulses = 3 + Random.nextInt(2)
        val g = 0.022f * scale
        for (i in 0 until pulses) {
            synth.playTone(
                waveform = Waveform.SINE,
                freqStart = base,
                freqEnd = base * 0.985f,
                durationSec = 0.036f,
                gain = g,
                delaySec = i * 0.055f,
                pan = pan,
                bus = AudioBus.AMBIENT,
            )
        }
    }

    private fun playKatydid(scale: Float) {
        val pan = Random.nextFloat() * 1.4f - 0.7f
        val g = 0.024f * scale
        for (i in 0 until 3) {
            synth.playTone(
                waveform = Waveform.BUFFER,
                freqStart = 1000f,
                durationSec = 0.055f,
                gain = g,
                delaySec = i * 0.085f,
                pan = pan,
                filterType = FilterKind.BANDPASS,
                filterFreq = 3400f,
                filterQ = 4.2f,
                bus = AudioBus.AMBIENT,
                buffer = synth.whiteNoise,
            )
        }
    }

    private fun playOwl(scale: Float) {
        val pan = Random.nextFloat() * 1.3f - 0.65f
        val style = Random.nextInt(3)
        val g = 0.05f * scale
        when (style) {
            0 -> {
                // Tawny hoot: hoo ... h-hoo-ooo
                synth.playTone(Waveform.SINE, 415f, 392f, 0.32f, g, pan = pan, bus = AudioBus.AMBIENT)
                synth.playTone(Waveform.SINE, 430f, 365f, 0.48f, g * 0.9f, delaySec = 0.45f, vibratoHz = 4.5f, vibratoDepthHz = 7f, pan = pan, bus = AudioBus.AMBIENT)
            }
            1 -> {
                // Great horned: 3 deep low hoots
                synth.playTone(Waveform.SINE, 310f, 295f, 0.24f, g, pan = pan, bus = AudioBus.AMBIENT)
                synth.playTone(Waveform.SINE, 305f, 295f, 0.16f, g * 0.85f, delaySec = 0.30f, pan = pan, bus = AudioBus.AMBIENT)
                synth.playTone(Waveform.SINE, 298f, 276f, 0.38f, g, delaySec = 0.52f, pan = pan, bus = AudioBus.AMBIENT)
            }
            else -> {
                // Soft distant pair
                synth.playTone(Waveform.SINE, 470f, 445f, 0.25f, g * 0.8f, pan = pan, bus = AudioBus.AMBIENT)
                synth.playTone(Waveform.SINE, 450f, 410f, 0.30f, g * 0.7f, delaySec = 0.38f, pan = pan, bus = AudioBus.AMBIENT)
            }
        }
    }

    private fun playNightjar(scale: Float) {
        val pan = Random.nextFloat() * 1.2f - 0.6f
        val g = 0.025f * scale
        for (i in 0 until 6) {
            synth.playTone(Waveform.TRIANGLE, 1180f, 1100f, 0.075f, g * (0.7f + 0.06f * i), delaySec = i * 0.09f, pan = pan, filterType = FilterKind.BANDPASS, filterFreq = 1300f, bus = AudioBus.AMBIENT)
        }
    }

    private fun playFrog(scale: Float) {
        val pan = Random.nextFloat() * 1.3f - 0.65f
        val g = 0.042f * scale
        synth.playTone(Waveform.SAWTOOTH, 155f, 215f, 0.14f, g, pan = pan, filterType = FilterKind.BANDPASS, filterFreq = 620f, filterQ = 3.2f, bus = AudioBus.AMBIENT)
        synth.playTone(Waveform.SAWTOOTH, 150f, 205f, 0.15f, g * 0.85f, delaySec = 0.19f, pan = pan, filterType = FilterKind.BANDPASS, filterFreq = 580f, filterQ = 3.2f, bus = AudioBus.AMBIENT)
    }

    private fun playWindGust(scale: Float) {
        val pan = Random.nextFloat() * 1.0f - 0.5f
        synth.playTone(
            waveform = Waveform.BUFFER,
            freqStart = 1000f,
            durationSec = 2.1f,
            gain = 0.075f * scale,
            attackSec = 0.7f,
            pan = pan,
            filterType = FilterKind.BANDPASS,
            filterFreq = 340f,
            filterFreqEnd = 680f,
            filterQ = 1.4f,
            bus = AudioBus.AMBIENT,
            buffer = synth.pinkNoise,
        )
    }

    private fun playThunder(scale: Float) {
        synth.playTone(
            waveform = Waveform.BUFFER,
            freqStart = 1000f,
            durationSec = 2.6f,
            gain = 0.24f * scale,
            attackSec = 0.16f,
            pan = Random.nextFloat() * 0.8f - 0.4f,
            filterType = FilterKind.LOWPASS,
            filterFreq = 260f,
            filterFreqEnd = 90f,
            filterQ = 0.9f,
            bus = AudioBus.AMBIENT,
            buffer = synth.pinkNoise,
        )
    }

    private fun playRustle(scale: Float) {
        synth.playTone(
            waveform = Waveform.BUFFER,
            freqStart = 1000f,
            durationSec = 0.75f,
            gain = 0.036f * scale,
            attackSec = 0.18f,
            pan = Random.nextFloat() * 1.2f - 0.6f,
            filterType = FilterKind.BANDPASS,
            filterFreq = 2100f,
            filterFreqEnd = 1400f,
            filterQ = 1.8f,
            bus = AudioBus.AMBIENT,
            buffer = synth.pinkNoise,
        )
    }

    companion object {
        fun computeAmbientWeights(
            timeOfDay: Double,
            biome: BiomeId,
            isIndoors: Boolean,
            isDead: Boolean,
            weather: WeatherKind,
        ): AmbientWeights {
            val t = ((timeOfDay % 1.0) + 1.0) % 1.0
            fun smooth(a: Double, b: Double, x: Double): Double {
                val u = ((x - a) / (b - a)).coerceIn(0.0, 1.0)
                return u * u * (3.0 - 2.0 * u)
            }
            val dawnBlend = smooth(0.18, 0.28, t) - smooth(0.70, 0.80, t)
            val day = dawnBlend.coerceIn(0.0, 1.0)
            val night = 1.0 - day
            val dawnPeak = max(0.0, 1.0 - abs(t - 0.23) / 0.08)
            val duskPeak = max(0.0, 1.0 - abs(t - 0.75) / 0.08)
            val dusk = max(dawnPeak, duskPeak).coerceIn(0.0, 1.0)
            val twilight = dusk
            val breeze = 0.45 + 0.35 * sin(t * PI * 4.0)
            val quiet = if (isIndoors || isDead) 0.35 else 1.0
            val biomeFactor = if (biome == BiomeId.RUINS) 0.78 else 1.0
            return AmbientWeights(
                day = day * quiet * biomeFactor,
                dusk = dusk * quiet,
                night = night * quiet,
                twilight = twilight * quiet,
                breeze = breeze * quiet,
                weather = weather,
            )
        }
    }
}
