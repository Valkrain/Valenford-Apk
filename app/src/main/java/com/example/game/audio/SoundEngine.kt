package com.example.game.audio

import com.example.game.model.BiomeId
import com.example.game.model.DayPhase
import com.example.game.model.EnemyKind
import com.example.game.model.WeatherKind
import java.util.Timer
import java.util.TimerTask
import kotlin.random.Random

enum class MusicThemeId {
    TOWN_DAY,
    TOWN_NIGHT,
    WOODS,
    COAST,
    IRONCRAG,
    CALDERA,
    RUINS,
    DUNGEON,
    COMBAT,
    BOSS,
    SPIRIT,
}

data class MusicContext(
    val biome: BiomeId = BiomeId.VALENFORD,
    val isIndoors: Boolean = false,
    val isDungeon: Boolean = false,
    val isDead: Boolean = false,
    val inCombat: Boolean = false,
    val isBossFight: Boolean = false,
    val bossPhase: Int = 1,
    val dayPhase: DayPhase = DayPhase.DAY,
)

enum class HumanVoiceProfile(val wire: String) {
    MASCULINE_STERN("masculine_stern"),
    MASCULINE_WARM("masculine_warm"),
    MASCULINE_GRUFF("masculine_gruff"),
    MASCULINE_ROUGH("masculine_rough"),
    FEMININE_CLEAR("feminine_clear"),
    FEMININE_SOFT("feminine_soft"),
    NEUTRAL_MYSTIC("neutral_mystic");
}

enum class VoiceEmotion(val wire: String) {
    GREET("greet"),
    MURMUR("murmur"),
    GRUFF("gruff"),
    WARN("warn"),
    WARM("warm"),
    MYSTIC("mystic");
}

enum class CreatureAudioEvent(val wire: String) {
    AGGRO("aggro"),
    HIT("hit"),
    DEATH("death"),
    AMBIENT("ambient");
}

object sfx {
    private val synth = PcmSynth()
    private val ambience = AmbientAudioEngine(synth)

    @Volatile private var musicRunning = false
    @Volatile private var musicEnabled = true
    @Volatile private var pendingMusicContext = MusicContext()
    private var activeMusicTheme = MusicThemeId.TOWN_DAY
    private var musicTimer: Timer? = null
    private var musicStep = 0
    private var musicCycle = 0
    private var lastMusicStepAtMs = 0L

    private var lastHitAt = 0L
    private var lastHurtAt = 0L
    private var lastSwingAt = 0L
    private var lastStepAt = 0L
    private var lastHumanVoiceAt = 0L
    private var lastCreatureSoundAt = 0L
    private var lastAnvilVariant = -1

    fun warmUp() {
        synth.ensureStarted()
    }

    fun setMasterVolume(v: Float) { synth.masterVolume = v.coerceIn(0f, 1.5f) }
    fun setMusicVolume(v: Float) { synth.musicVolume = v.coerceIn(0f, 1.5f) }
    fun setSfxVolume(v: Float) { synth.sfxVolume = v.coerceIn(0f, 1.5f) }
    fun setAmbientVolume(v: Float) { synth.ambientVolume = v.coerceIn(0f, 1.5f) }
    fun setHearthVolume(v: Float) { synth.hearthVolume = v.coerceIn(0f, 1.5f) }
    fun setAnomalyVolume(v: Float) { synth.anomalyVolume = v.coerceIn(0f, 1.5f) }
    fun setMuted(muted: Boolean) { synth.muted = muted }

    fun setMusicEnabled(enabled: Boolean) {
        musicEnabled = enabled
        if (enabled && !synth.screenSilent) startMusic() else if (!enabled) stopMusic()
    }

    fun setScreenSilent(silent: Boolean) {
        synth.screenSilent = silent
        if (silent) {
            stopMusic()
            stopAmbience()
        }
    }

    fun setSpiritMode(spirit: Boolean) { synth.spiritMode = spirit }

    fun onAppPause() {
        synth.pausedByLifecycle = true
    }

    fun onAppResume(resumeMusic: Boolean = true) {
        synth.pausedByLifecycle = false
        synth.ensureStarted()
        if (resumeMusic && !synth.screenSilent && musicEnabled && !musicRunning) {
            startMusic()
        }
    }

    fun startAmbience() = ambience.start()
    fun stopAmbience() = ambience.stop()

    fun updateAmbience(
        timeOfDay: Double,
        biome: BiomeId,
        isIndoors: Boolean,
        isDead: Boolean,
        paused: Boolean,
        weather: WeatherKind,
    ) {
        ambience.update(timeOfDay, AmbientContext(biome, isIndoors, isDead, paused, weather))
    }

    fun updateMusicContext(ctx: MusicContext) {
        pendingMusicContext = ctx
    }

    fun swing(pan: Float = 0f) {
        val now = System.currentTimeMillis()
        if (now - lastSwingAt < 55) return
        lastSwingAt = now
        val p = 1f + (Random.nextFloat() - 0.5f) * 0.14f
        synth.playTone(Waveform.BUFFER, 1000f, 1000f, 0.13f, 0.44f, pan = pan, filterType = FilterKind.BANDPASS, filterFreq = 880f * p, filterFreqEnd = 280f, filterQ = 1.5f, buffer = synth.whiteNoise)
        synth.playTone(Waveform.TRIANGLE, 270f * p, 95f, 0.10f, 0.30f, pan = pan)
    }

    fun hit(heavy: Boolean = false, pan: Float = 0f) {
        val now = System.currentTimeMillis()
        if (now - lastHitAt < 45) return
        lastHitAt = now
        val v = 1f + (Random.nextFloat() - 0.5f) * 0.12f
        if (heavy) {
            synth.playTone(Waveform.SAWTOOTH, 175f * v, 42f, 0.20f, 0.58f, pan = pan, filterType = FilterKind.LOWPASS, filterFreq = 1050f)
            synth.playTone(Waveform.BUFFER, 1000f, 1000f, 0.15f, 0.50f, pan = pan, filterType = FilterKind.LOWPASS, filterFreq = 1800f, buffer = synth.whiteNoise)
        } else {
            synth.playTone(Waveform.TRIANGLE, 215f * v, 65f, 0.12f, 0.44f, pan = pan)
            synth.playTone(Waveform.BUFFER, 1000f, 1000f, 0.09f, 0.36f, pan = pan, filterType = FilterKind.BANDPASS, filterFreq = 1150f, buffer = synth.whiteNoise)
        }
    }

    fun hurt(pan: Float = 0f) {
        val now = System.currentTimeMillis()
        if (now - lastHurtAt < 65) return
        lastHurtAt = now
        synth.playTone(Waveform.SAWTOOTH, 150f, 66f, 0.18f, 0.52f, pan = pan, filterType = FilterKind.LOWPASS, filterFreq = 720f)
        synth.playTone(Waveform.BUFFER, 1000f, 1000f, 0.10f, 0.34f, pan = pan, filterType = FilterKind.BANDPASS, filterFreq = 820f, buffer = synth.whiteNoise)
    }

    fun parry(pan: Float = 0f) {
        val pitch = 1f + (Random.nextFloat() - 0.5f) * 0.08f
        synth.playTone(Waveform.TRIANGLE, 1180f * pitch, 840f, 0.16f, 0.50f, pan = pan)
        synth.playTone(Waveform.SINE, 1760f * pitch, 1460f, 0.22f, 0.36f, pan = pan)
    }

    fun dodge(pan: Float = 0f) {
        synth.playTone(Waveform.BUFFER, 1000f, 1000f, 0.15f, 0.40f, pan = pan, filterType = FilterKind.BANDPASS, filterFreq = 420f, filterFreqEnd = 980f, filterQ = 1.4f, buffer = synth.pinkNoise)
        synth.playTone(Waveform.TRIANGLE, 185f, 330f, 0.12f, 0.26f, pan = pan)
    }

    fun step(terrain: String = "grass", spirit: Boolean = false) {
        val now = System.currentTimeMillis()
        if (now - lastStepAt < 180) return
        lastStepAt = now
        val jitter = 0.9f + Random.nextFloat() * 0.2f
        if (spirit) {
            synth.playTone(Waveform.SINE, 520f * jitter, 460f, 0.09f, 0.11f)
            return
        }
        val (freq, q, g) = when (terrain) {
            "stone", "cobble", "ruins_floor", "forge_floor" -> Triple(680f * jitter, 2.2f, 0.20f)
            "wood_floor", "bridge" -> Triple(340f * jitter, 2.4f, 0.22f)
            "water" -> Triple(920f * jitter, 1.3f, 0.28f)
            "sand" -> Triple(1280f * jitter, 1.1f, 0.18f)
            else -> Triple(540f * jitter, 1.5f, 0.17f)
        }
        synth.playTone(Waveform.BUFFER, 1000f, 1000f, 0.065f, g, filterType = FilterKind.BANDPASS, filterFreq = freq, filterQ = q, buffer = synth.pinkNoise)
    }

    fun mine(pan: Float = 0f) {
        val p = 1f + (Random.nextFloat() - 0.5f) * 0.1f
        synth.playTone(Waveform.TRIANGLE, 1340f * p, 920f, 0.15f, 0.45f, pan = pan)
        synth.playTone(Waveform.BUFFER, 1000f, 1000f, 0.09f, 0.34f, pan = pan, filterType = FilterKind.BANDPASS, filterFreq = 1950f, buffer = synth.whiteNoise)
    }

    fun chop(pan: Float = 0f) {
        val p = 1f + (Random.nextFloat() - 0.5f) * 0.12f
        synth.playTone(Waveform.TRIANGLE, 240f * p, 110f, 0.14f, 0.48f, pan = pan)
        synth.playTone(Waveform.BUFFER, 1000f, 1000f, 0.08f, 0.32f, pan = pan, filterType = FilterKind.BANDPASS, filterFreq = 720f, filterQ = 1.9f, buffer = synth.pinkNoise)
    }

    fun herb(pan: Float = 0f) {
        synth.playTone(Waveform.BUFFER, 1000f, 1000f, 0.12f, 0.28f, pan = pan, filterType = FilterKind.BANDPASS, filterFreq = 1900f, filterFreqEnd = 2450f, filterQ = 1.7f, buffer = synth.pinkNoise)
    }

    fun splash(pan: Float = 0f) {
        synth.playTone(Waveform.BUFFER, 1000f, 1000f, 0.25f, 0.44f, pan = pan, filterType = FilterKind.BANDPASS, filterFreq = 1150f, filterFreqEnd = 420f, filterQ = 1.2f, buffer = synth.pinkNoise)
        synth.playTone(Waveform.SINE, 520f, 280f, 0.15f, 0.24f, delaySec = 0.03f, pan = pan)
    }

    fun fishCatch() {
        val notes = floatArrayOf(523.25f, 659.25f, 783.99f, 1046.5f)
        notes.forEachIndexed { idx, f ->
            synth.playTone(Waveform.TRIANGLE, f, f * 1.01f, 0.20f, 0.36f, delaySec = idx * 0.065f)
        }
    }

    fun anvilStrike(strikeIndex: Int = 0) {
        synth.ensureStarted()
        var variant = strikeIndex.coerceIn(0, 3)
        if (strikeIndex <= 0) {
            variant = Random.nextInt(4)
            if (variant == lastAnvilVariant) variant = (variant + 1) % 4
        }
        lastAnvilVariant = variant
        val rate = if (strikeIndex > 0) 0.94f + strikeIndex * 0.038f else 0.96f + Random.nextFloat() * 0.08f

        // 1. Primary forged-iron modal ring (preserving natural pre-synthesized metallic decay)
        synth.playTone(
            waveform = Waveform.BUFFER,
            freqStart = 1000f,
            freqEnd = 1000f,
            durationSec = 1.62f,
            gain = 0.95f,
            attackSec = 0.0015f,
            buffer = synth.anvilBuffers[variant],
            bufferRate = rate,
            preserveBufferEnvelope = true,
        )
        // 2. Heavy iron-on-stump physical impact body thump
        synth.playTone(
            waveform = Waveform.TRIANGLE,
            freqStart = 175f * rate,
            freqEnd = 46f,
            durationSec = 0.14f,
            gain = 0.50f,
            attackSec = 0.0015f,
        )
        // 3. Crisp hammer-face steel spark transient
        synth.playTone(
            waveform = Waveform.BUFFER,
            freqStart = 1000f,
            freqEnd = 1000f,
            durationSec = 0.055f,
            gain = 0.34f,
            attackSec = 0.0015f,
            filterType = FilterKind.BANDPASS,
            filterFreq = 4200f * rate,
            filterFreqEnd = 2400f,
            filterQ = 1.6f,
            buffer = synth.whiteNoise,
        )
        // 4. Smithy early-reflection stereo echo
        synth.playTone(
            waveform = Waveform.BUFFER,
            freqStart = 1000f,
            freqEnd = 1000f,
            durationSec = 1.20f,
            gain = 0.28f,
            delaySec = 0.042f,
            pan = -0.34f,
            buffer = synth.anvilBuffers[variant],
            bufferRate = rate,
            preserveBufferEnvelope = true,
        )
    }

    fun forgeHearthWarmth() {
        synth.ensureStarted()
        // Low roaring hearth draft + ember crackle for opening cutscene entry
        synth.playTone(
            waveform = Waveform.BUFFER,
            freqStart = 1000f,
            durationSec = 1.3f,
            gain = 0.30f,
            attackSec = 0.35f,
            filterType = FilterKind.LOWPASS,
            filterFreq = 320f,
            filterFreqEnd = 520f,
            filterQ = 0.9f,
            buffer = synth.pinkNoise,
        )
        synth.playTone(
            waveform = Waveform.BUFFER,
            freqStart = 1000f,
            durationSec = 0.22f,
            gain = 0.20f,
            delaySec = 0.35f,
            pan = 0.25f,
            filterType = FilterKind.BANDPASS,
            filterFreq = 2600f,
            filterQ = 2.8f,
            buffer = synth.whiteNoise,
        )
    }

    fun cutsceneReveal() {
        // Warm heroic D-Dorian reveal chord when "VALENFORD" appears
        val notes = floatArrayOf(146.83f, 220.0f, 293.66f, 440.0f, 587.33f)
        notes.forEachIndexed { idx, f ->
            synth.playTone(
                waveform = if (idx < 2) Waveform.TRIANGLE else Waveform.SINE,
                freqStart = f,
                freqEnd = f * 1.003f,
                durationSec = 1.45f,
                gain = if (idx < 2) 0.26f else 0.22f,
                delaySec = idx * 0.06f,
                attackSec = 0.09f,
                pan = (idx - 2) * 0.16f,
                bus = AudioBus.MUSIC,
            )
        }
    }

    fun forge() {
        anvilStrike(0)
        synth.playTone(Waveform.SINE, 587.33f, 880f, 0.28f, 0.30f, delaySec = 0.14f)
    }

    fun smelt() {
        synth.playTone(Waveform.BUFFER, 1000f, 1000f, 0.38f, 0.44f, filterType = FilterKind.BANDPASS, filterFreq = 620f, filterFreqEnd = 1520f, buffer = synth.pinkNoise)
        synth.playTone(Waveform.TRIANGLE, 293.66f, 440f, 0.26f, 0.28f, delaySec = 0.08f)
    }

    fun bowLoose(pan: Float = 0f) {
        synth.playTone(Waveform.TRIANGLE, 320f, 145f, 0.15f, 0.46f, pan = pan)
        synth.playTone(Waveform.BUFFER, 1000f, 1000f, 0.10f, 0.28f, pan = pan, filterType = FilterKind.HIGHPASS, filterFreq = 1600f, buffer = synth.whiteNoise)
    }

    fun lockpick(success: Boolean = true) {
        synth.playTone(Waveform.SQUARE, 1420f, 1400f, 0.05f, 0.22f)
        if (success) {
            synth.playTone(Waveform.TRIANGLE, 880f, 1174f, 0.14f, 0.32f, delaySec = 0.08f)
        } else {
            synth.playTone(Waveform.SAWTOOTH, 240f, 150f, 0.12f, 0.28f, delaySec = 0.07f, filterType = FilterKind.LOWPASS, filterFreq = 800f)
        }
    }

    fun repair() {
        anvilStrike(1)
        synth.playTone(Waveform.TRIANGLE, 659.25f, 783.99f, 0.18f, 0.26f, delaySec = 0.1f)
    }

    fun alchemy() {
        val notes = floatArrayOf(587.33f, 739.99f, 880f)
        notes.forEachIndexed { idx, f ->
            synth.playTone(Waveform.SINE, f, f * 1.03f, 0.18f, 0.30f, delaySec = idx * 0.06f)
        }
        synth.playTone(Waveform.BUFFER, 1000f, 1000f, 0.20f, 0.22f, filterType = FilterKind.BANDPASS, filterFreq = 2200f, buffer = synth.pinkNoise)
    }

    fun cast(pan: Float = 0f) {
        synth.playTone(Waveform.SINE, 380f, 920f, 0.26f, 0.40f, pan = pan)
        synth.playTone(Waveform.TRIANGLE, 760f, 1260f, 0.24f, 0.28f, delaySec = 0.03f, pan = pan)
        synth.playTone(Waveform.BUFFER, 1000f, 1000f, 0.22f, 0.26f, pan = pan, filterType = FilterKind.BANDPASS, filterFreq = 2100f, filterFreqEnd = 900f, buffer = synth.pinkNoise)
    }

    fun coin() {
        synth.playTone(Waveform.SINE, 1318.51f, 1318.51f, 0.10f, 0.32f)
        synth.playTone(Waveform.SINE, 1760f, 1760f, 0.22f, 0.32f, delaySec = 0.055f)
    }

    fun equip() {
        synth.playTone(Waveform.TRIANGLE, 320f, 480f, 0.10f, 0.34f)
        synth.playTone(Waveform.BUFFER, 1000f, 1000f, 0.07f, 0.24f, filterType = FilterKind.BANDPASS, filterFreq = 1200f, buffer = synth.pinkNoise)
    }

    fun click() {
        synth.playTone(Waveform.TRIANGLE, 780f, 540f, 0.048f, 0.24f)
    }

    fun door() {
        synth.playTone(Waveform.SAWTOOTH, 145f, 96f, 0.20f, 0.40f, filterType = FilterKind.LOWPASS, filterFreq = 480f)
        synth.playTone(Waveform.TRIANGLE, 110f, 75f, 0.18f, 0.32f, delaySec = 0.08f)
    }

    fun heal() {
        val notes = floatArrayOf(440f, 554.37f, 659.25f, 880f)
        notes.forEachIndexed { idx, f ->
            synth.playTone(Waveform.SINE, f, f * 1.01f, 0.26f, 0.30f, delaySec = idx * 0.07f)
        }
    }

    fun tame(success: Boolean = true) {
        if (success) {
            val notes = floatArrayOf(392f, 493.88f, 587.33f, 783.99f)
            notes.forEachIndexed { idx, f ->
                synth.playTone(Waveform.TRIANGLE, f, f, 0.24f, 0.34f, delaySec = idx * 0.075f)
            }
        } else {
            synth.playTone(Waveform.SAWTOOTH, 220f, 145f, 0.20f, 0.32f, filterType = FilterKind.LOWPASS, filterFreq = 650f)
        }
    }

    fun chest() {
        synth.playTone(Waveform.TRIANGLE, 280f, 360f, 0.14f, 0.34f)
        val chord = floatArrayOf(587.33f, 739.99f, 880f, 1174.66f)
        chord.forEachIndexed { idx, f ->
            synth.playTone(Waveform.SINE, f, f, 0.28f, 0.32f, delaySec = 0.08f + idx * 0.055f)
        }
    }

    fun skillUp() {
        val notes = floatArrayOf(523.25f, 659.25f, 783.99f, 1046.5f)
        notes.forEachIndexed { idx, f ->
            synth.playTone(Waveform.TRIANGLE, f, f, 0.28f, 0.38f, delaySec = idx * 0.08f)
        }
    }

    fun landmark() {
        val notes = floatArrayOf(392f, 587.33f, 783.99f)
        notes.forEachIndexed { idx, f ->
            synth.playTone(Waveform.SINE, f, f * 1.005f, 0.42f, 0.34f, delaySec = idx * 0.1f)
        }
    }

    fun death() {
        val notes = floatArrayOf(329.63f, 293.66f, 246.94f, 196f)
        notes.forEachIndexed { idx, f ->
            synth.playTone(Waveform.SAWTOOTH, f, f * 0.94f, 0.38f, 0.38f, delaySec = idx * 0.18f, filterType = FilterKind.LOWPASS, filterFreq = 720f)
        }
    }

    fun resurrect() {
        val notes = floatArrayOf(293.66f, 440f, 587.33f, 880f)
        notes.forEachIndexed { idx, f ->
            synth.playTone(Waveform.SINE, f, f * 1.01f, 0.38f, 0.36f, delaySec = idx * 0.09f)
        }
    }

    fun diceRoll(pan: Float = 0f) {
        val jitter = 0.94f + Random.nextFloat() * 0.14f
        synth.playTone(Waveform.TRIANGLE, 290f * jitter, 140f, 0.055f, 0.28f, pan = pan)
        synth.playTone(Waveform.TRIANGLE, 460f * jitter, 220f, 0.045f, 0.24f, delaySec = 0.055f, pan = pan)
        synth.playTone(Waveform.SINE, 680f * jitter, 340f, 0.045f, 0.22f, delaySec = 0.115f, pan = pan)
        synth.playTone(Waveform.BUFFER, 900f, 900f, 0.06f, 0.16f, delaySec = 0.03f, pan = pan, filterType = FilterKind.BANDPASS, filterFreq = 1200f, buffer = synth.whiteNoise)
    }

    fun getNpcVoiceProfile(role: String): HumanVoiceProfile = when (role) {
        "Blacksmith", "Hermit" -> HumanVoiceProfile.MASCULINE_GRUFF
        "Mayor", "Herald", "ArenaMaster" -> HumanVoiceProfile.MASCULINE_STERN
        "BanditChief" -> HumanVoiceProfile.MASCULINE_ROUGH
        "Ranger", "FestivalSteward" -> HumanVoiceProfile.FEMININE_CLEAR
        "Alchemist" -> HumanVoiceProfile.FEMININE_SOFT
        "Healer" -> HumanVoiceProfile.NEUTRAL_MYSTIC
        "Minstrel" -> HumanVoiceProfile.MASCULINE_WARM
        else -> HumanVoiceProfile.MASCULINE_WARM
    }

    fun getNpcPitchBias(npcId: String): Float = when (npcId) {
        "npc_lyra", "npc_mira", "npc_healer_town", "npc_yara_woods",
        "npc_mirella_coast", "npc_vesper_ruins", "npc_veyra_ruins",
        "npc_healer_val_field", "npc_healer_wandering_3", "npc_aurelia_festival" -> 1.18f
        else -> 0.94f
    }

    fun humanVoice(
        profile: HumanVoiceProfile,
        emotion: VoiceEmotion = VoiceEmotion.GREET,
        pitchBias: Float = 1.0f,
        pan: Float = 0f,
    ) {
        val now = System.currentTimeMillis()
        if (now - lastHumanVoiceAt < 220) return
        lastHumanVoiceAt = now

        val baseF0 = when (profile) {
            HumanVoiceProfile.MASCULINE_GRUFF -> 112f
            HumanVoiceProfile.MASCULINE_ROUGH -> 118f
            HumanVoiceProfile.MASCULINE_STERN -> 132f
            HumanVoiceProfile.MASCULINE_WARM -> 144f
            HumanVoiceProfile.NEUTRAL_MYSTIC -> 185f
            HumanVoiceProfile.FEMININE_SOFT -> 212f
            HumanVoiceProfile.FEMININE_CLEAR -> 230f
        } * pitchBias * (0.94f + Random.nextFloat() * 0.12f)

        val fEnd = when (emotion) {
            VoiceEmotion.GREET, VoiceEmotion.WARM -> baseF0 * 1.16f
            VoiceEmotion.WARN, VoiceEmotion.GRUFF -> baseF0 * 0.84f
            VoiceEmotion.MYSTIC -> baseF0 * 1.05f
            VoiceEmotion.MURMUR -> baseF0 * 0.95f
        }

        // Formant pair simulation: fundamental glottal pulse + vowel formant BPF
        synth.playTone(Waveform.SAWTOOTH, baseF0, fEnd, 0.17f, 0.28f, pan = pan, filterType = FilterKind.BANDPASS, filterFreq = 580f * pitchBias, filterQ = 3.0f)
        synth.playTone(Waveform.TRIANGLE, baseF0, fEnd, 0.17f, 0.20f, pan = pan, filterType = FilterKind.BANDPASS, filterFreq = 1340f * pitchBias, filterQ = 3.6f)
    }

    fun creatureSound(
        kind: EnemyKind,
        event: CreatureAudioEvent = CreatureAudioEvent.AMBIENT,
        pan: Float = 0f,
    ) {
        val now = System.currentTimeMillis()
        if (now - lastCreatureSoundAt < 90) return
        lastCreatureSoundAt = now

        val gainMult = when (event) {
            CreatureAudioEvent.AGGRO -> 1.18f
            CreatureAudioEvent.DEATH -> 1.25f
            CreatureAudioEvent.HIT -> 0.92f
            CreatureAudioEvent.AMBIENT -> 0.72f
        }

        when (kind) {
            EnemyKind.WOLF, EnemyKind.FOX, EnemyKind.CRYSTAL_FOX -> {
                val base = if (kind == EnemyKind.WOLF) 230f else 480f
                val end = if (event == CreatureAudioEvent.DEATH) base * 0.55f else base * 1.38f
                synth.playTone(Waveform.SAWTOOTH, base, end, 0.25f, 0.34f * gainMult, pan = pan, filterType = FilterKind.BANDPASS, filterFreq = base * 2.4f, filterQ = 2.1f)
            }
            EnemyKind.BOAR, EnemyKind.RAM -> {
                synth.playTone(Waveform.SAWTOOTH, 130f, 82f, 0.23f, 0.40f * gainMult, pan = pan, filterType = FilterKind.LOWPASS, filterFreq = 500f)
            }
            EnemyKind.STAG -> {
                synth.playTone(Waveform.SAWTOOTH, 240f, 175f, 0.28f, 0.32f * gainMult, pan = pan, filterType = FilterKind.BANDPASS, filterFreq = 780f)
            }
            EnemyKind.BANDIT, EnemyKind.BANDIT_ARCHER -> {
                humanVoice(HumanVoiceProfile.MASCULINE_ROUGH, if (event == CreatureAudioEvent.AGGRO) VoiceEmotion.WARN else VoiceEmotion.GRUFF, 0.94f, pan)
            }
            EnemyKind.SKELETON, EnemyKind.LICH_LORD -> {
                val pitch = if (kind == EnemyKind.LICH_LORD) 0.72f else 1.0f
                synth.playTone(Waveform.BUFFER, 1000f, 1000f, 0.15f, 0.36f * gainMult, pan = pan, filterType = FilterKind.BANDPASS, filterFreq = 1650f * pitch, filterQ = 3.2f, buffer = synth.whiteNoise)
                if (kind == EnemyKind.LICH_LORD) {
                    synth.playTone(Waveform.SAWTOOTH, 98f, 68f, 0.38f, 0.40f * gainMult, pan = pan, filterType = FilterKind.LOWPASS, filterFreq = 440f)
                }
            }
            EnemyKind.GOLEM, EnemyKind.OBSIDIAN_BEHEMOTH -> {
                val base = if (kind == EnemyKind.OBSIDIAN_BEHEMOTH) 58f else 74f
                synth.playTone(Waveform.SAWTOOTH, base, base * 0.62f, 0.40f, 0.55f * gainMult, pan = pan, filterType = FilterKind.LOWPASS, filterFreq = 260f)
            }
            EnemyKind.IRONBACK_BEAR -> {
                synth.playTone(Waveform.SAWTOOTH, 112f, 68f, 0.34f, 0.50f * gainMult, pan = pan, filterType = FilterKind.LOWPASS, filterFreq = 420f)
            }
            EnemyKind.ASH_WYVERN, EnemyKind.TIDE_DRAKE, EnemyKind.EMBER_SALAMANDER, EnemyKind.TIDEBOUND_LEVIATHAN, EnemyKind.ELDER_VOID_DRAGON -> {
                val f = when (kind) {
                    EnemyKind.ELDER_VOID_DRAGON -> 148f
                    EnemyKind.TIDEBOUND_LEVIATHAN -> 165f
                    EnemyKind.ASH_WYVERN -> 195f
                    else -> 280f
                }
                synth.playTone(Waveform.SAWTOOTH, f, f * 0.66f, 0.38f, 0.46f * gainMult, pan = pan, filterType = FilterKind.BANDPASS, filterFreq = f * 3.1f, filterQ = 1.8f)
            }
            EnemyKind.SEABIRD, EnemyKind.PEREGRINE_FALCON, EnemyKind.STORMCREST_GRIFFIN, EnemyKind.CINDERBORN_PHOENIX -> {
                val f = when (kind) {
                    EnemyKind.STORMCREST_GRIFFIN -> 980f
                    EnemyKind.CINDERBORN_PHOENIX -> 1420f
                    EnemyKind.PEREGRINE_FALCON -> 1920f
                    else -> 1650f
                }
                synth.playTone(Waveform.SINE, f, f * 0.74f, 0.22f, 0.28f * gainMult, pan = pan)
            }
            EnemyKind.LUMIMOTH, EnemyKind.JELLY_WISP, EnemyKind.LANTERN_WISP, EnemyKind.STAR_FAWN, EnemyKind.THORN_SPRITE, EnemyKind.MOONVEIL_UNICORN, EnemyKind.ASTRAL_SENTINEL -> {
                val f = if (kind == EnemyKind.ASTRAL_SENTINEL) 620f else 760f
                synth.playTone(Waveform.SINE, f, f * 1.45f, 0.24f, 0.26f * gainMult, vibratoHz = 6f, vibratoDepthHz = 28f, pan = pan)
            }
            EnemyKind.GLOOM_STALKER, EnemyKind.FROSTMANE_MANTICORE -> {
                synth.playTone(Waveform.SAWTOOTH, 185f, 115f, 0.28f, 0.40f * gainMult, pan = pan, filterType = FilterKind.BANDPASS, filterFreq = 720f, filterQ = 2.4f)
            }
            else -> {
                // HARE, MOSS_TURTLE, CRAB
                synth.playTone(Waveform.TRIANGLE, 640f, 480f, 0.10f, 0.20f * gainMult, pan = pan)
            }
        }
    }

    private data class MusicThemeScore(
        val stepMs: Long,
        val bassWave: Waveform,
        val arpWave: Waveform,
        val leadWave: Waveform,
        val leadFilterHz: Float,
        val droneGain: Float,
        val arpGain: Float,
        val leadGain: Float,
        val hasPercussion: Boolean,
        val barBass: FloatArray,
        val barFifth: FloatArray,
        val melodyA: FloatArray,
        val melodyB: FloatArray,
    )

    private val themeScores: Map<MusicThemeId, MusicThemeScore> by lazy {
        mapOf(
            // Town Day: D-Dorian "Breeze Over Valenford" — warm lute, pastoral flute & sunlit harp
            MusicThemeId.TOWN_DAY to MusicThemeScore(
                stepMs = 310L,
                bassWave = Waveform.TRIANGLE,
                arpWave = Waveform.TRIANGLE,
                leadWave = Waveform.SINE,
                leadFilterHz = 2100f,
                droneGain = 0.22f,
                arpGain = 0.27f,
                leadGain = 0.24f,
                hasPercussion = false,
                barBass = floatArrayOf(146.83f, 130.81f, 116.54f, 130.81f, 146.83f, 164.81f, 130.81f, 146.83f),
                barFifth = floatArrayOf(220.0f, 196.0f, 174.61f, 196.0f, 220.0f, 246.94f, 196.0f, 220.0f),
                melodyA = floatArrayOf(
                    587.33f, 0f, 659.25f, 698.46f,
                    659.25f, 0f, 587.33f, 523.25f,
                    440.00f, 0f, 523.25f, 587.33f,
                    523.25f, 0f, 440.00f, 0f,
                    587.33f, 0f, 698.46f, 783.99f,
                    698.46f, 0f, 659.25f, 587.33f,
                    523.25f, 587.33f, 440.00f, 392.00f,
                    440.00f, 0f, 0f, 0f,
                ),
                melodyB = floatArrayOf(
                    659.25f, 0f, 783.99f, 698.46f,
                    659.25f, 587.33f, 523.25f, 0f,
                    440.00f, 523.25f, 587.33f, 0f,
                    659.25f, 587.33f, 440.00f, 0f,
                    698.46f, 0f, 783.99f, 880.00f,
                    783.99f, 0f, 698.46f, 659.25f,
                    587.33f, 523.25f, 440.00f, 523.25f,
                    587.33f, 0f, 0f, 0f,
                ),
            ),
            // Town Night: Gentle G-Aeolian / hearth-lullaby harp
            MusicThemeId.TOWN_NIGHT to MusicThemeScore(
                stepMs = 370L,
                bassWave = Waveform.SINE,
                arpWave = Waveform.SINE,
                leadWave = Waveform.SINE,
                leadFilterHz = 1500f,
                droneGain = 0.20f,
                arpGain = 0.21f,
                leadGain = 0.19f,
                hasPercussion = false,
                barBass = floatArrayOf(130.81f, 116.54f, 98.00f, 116.54f, 130.81f, 146.83f, 116.54f, 98.00f),
                barFifth = floatArrayOf(196.00f, 174.61f, 146.83f, 174.61f, 196.00f, 220.00f, 174.61f, 146.83f),
                melodyA = floatArrayOf(
                    392.00f, 0f, 440.00f, 0f,
                    466.16f, 0f, 440.00f, 392.00f,
                    349.23f, 0f, 392.00f, 0f,
                    293.66f, 0f, 0f, 0f,
                    523.25f, 0f, 466.16f, 440.00f,
                    392.00f, 0f, 349.23f, 0f,
                    392.00f, 349.23f, 293.66f, 0f,
                    392.00f, 0f, 0f, 0f,
                ),
                melodyB = floatArrayOf(
                    440.00f, 0f, 523.25f, 0f,
                    466.16f, 440.00f, 392.00f, 0f,
                    349.23f, 0f, 440.00f, 392.00f,
                    349.23f, 0f, 0f, 0f,
                    587.33f, 0f, 523.25f, 466.16f,
                    440.00f, 0f, 392.00f, 349.23f,
                    392.00f, 0f, 293.66f, 0f,
                    392.00f, 0f, 0f, 0f,
                ),
            ),
            // Whispering Woods: E-Dorian Celtic grove air
            MusicThemeId.WOODS to MusicThemeScore(
                stepMs = 335L,
                bassWave = Waveform.TRIANGLE,
                arpWave = Waveform.SINE,
                leadWave = Waveform.SINE,
                leadFilterHz = 1900f,
                droneGain = 0.21f,
                arpGain = 0.24f,
                leadGain = 0.23f,
                hasPercussion = false,
                barBass = floatArrayOf(164.81f, 146.83f, 130.81f, 146.83f, 164.81f, 196.00f, 146.83f, 164.81f),
                barFifth = floatArrayOf(246.94f, 220.00f, 196.00f, 220.00f, 246.94f, 293.66f, 220.00f, 246.94f),
                melodyA = floatArrayOf(
                    659.25f, 0f, 739.99f, 783.99f,
                    659.25f, 587.33f, 493.88f, 0f,
                    523.25f, 0f, 587.33f, 659.25f,
                    587.33f, 493.88f, 440.00f, 0f,
                    659.25f, 739.99f, 880.00f, 0f,
                    783.99f, 659.25f, 587.33f, 0f,
                    523.25f, 587.33f, 493.88f, 440.00f,
                    493.88f, 0f, 0f, 0f,
                ),
                melodyB = floatArrayOf(
                    783.99f, 0f, 880.00f, 783.99f,
                    739.99f, 659.25f, 587.33f, 0f,
                    493.88f, 587.33f, 659.25f, 0f,
                    587.33f, 493.88f, 440.00f, 0f,
                    659.25f, 0f, 783.99f, 880.00f,
                    987.77f, 0f, 880.00f, 783.99f,
                    659.25f, 587.33f, 493.88f, 587.33f,
                    659.25f, 0f, 0f, 0f,
                ),
            ),
            // Sunlit Coast: F-Lydian bright mariner harp & horizon chimes
            MusicThemeId.COAST to MusicThemeScore(
                stepMs = 295L,
                bassWave = Waveform.TRIANGLE,
                arpWave = Waveform.SINE,
                leadWave = Waveform.TRIANGLE,
                leadFilterHz = 2300f,
                droneGain = 0.21f,
                arpGain = 0.25f,
                leadGain = 0.23f,
                hasPercussion = false,
                barBass = floatArrayOf(174.61f, 196.00f, 164.81f, 146.83f, 174.61f, 196.00f, 130.81f, 174.61f),
                barFifth = floatArrayOf(261.63f, 293.66f, 246.94f, 220.00f, 261.63f, 293.66f, 196.00f, 261.63f),
                melodyA = floatArrayOf(
                    698.46f, 0f, 783.99f, 880.00f,
                    987.77f, 0f, 880.00f, 783.99f,
                    659.25f, 0f, 783.99f, 659.25f,
                    587.33f, 0f, 523.25f, 0f,
                    698.46f, 0f, 880.00f, 1046.50f,
                    987.77f, 0f, 880.00f, 783.99f,
                    659.25f, 587.33f, 523.25f, 659.25f,
                    698.46f, 0f, 0f, 0f,
                ),
                melodyB = floatArrayOf(
                    880.00f, 0f, 987.77f, 1046.50f,
                    987.77f, 880.00f, 783.99f, 0f,
                    698.46f, 783.99f, 880.00f, 0f,
                    783.99f, 659.25f, 587.33f, 0f,
                    698.46f, 783.99f, 880.00f, 987.77f,
                    1046.50f, 0f, 987.77f, 880.00f,
                    783.99f, 698.46f, 659.25f, 587.33f,
                    698.46f, 0f, 0f, 0f,
                ),
            ),
            // Ironcrag Foothills: A-Dorian highland horn-fifths & sturdy march
            MusicThemeId.IRONCRAG to MusicThemeScore(
                stepMs = 290L,
                bassWave = Waveform.SAWTOOTH,
                arpWave = Waveform.TRIANGLE,
                leadWave = Waveform.TRIANGLE,
                leadFilterHz = 1650f,
                droneGain = 0.23f,
                arpGain = 0.25f,
                leadGain = 0.24f,
                hasPercussion = true,
                barBass = floatArrayOf(110.00f, 98.00f, 130.81f, 98.00f, 110.00f, 146.83f, 130.81f, 110.00f),
                barFifth = floatArrayOf(164.81f, 146.83f, 196.00f, 146.83f, 164.81f, 220.00f, 196.00f, 164.81f),
                melodyA = floatArrayOf(
                    440.00f, 0f, 523.25f, 587.33f,
                    659.25f, 0f, 587.33f, 523.25f,
                    440.00f, 392.00f, 440.00f, 523.25f,
                    392.00f, 0f, 329.63f, 0f,
                    440.00f, 0f, 659.25f, 587.33f,
                    523.25f, 587.33f, 659.25f, 739.99f,
                    659.25f, 523.25f, 440.00f, 392.00f,
                    440.00f, 0f, 0f, 0f,
                ),
                melodyB = floatArrayOf(
                    659.25f, 0f, 739.99f, 659.25f,
                    587.33f, 523.25f, 440.00f, 0f,
                    523.25f, 587.33f, 659.25f, 0f,
                    523.25f, 440.00f, 392.00f, 0f,
                    440.00f, 523.25f, 659.25f, 739.99f,
                    880.00f, 0f, 739.99f, 659.25f,
                    587.33f, 523.25f, 440.00f, 392.00f,
                    440.00f, 0f, 0f, 0f,
                ),
            ),
            // Ashen Caldera: C#-Phrygian volcanic low brass drone & brooding embers
            MusicThemeId.CALDERA to MusicThemeScore(
                stepMs = 280L,
                bassWave = Waveform.SAWTOOTH,
                arpWave = Waveform.TRIANGLE,
                leadWave = Waveform.SAWTOOTH,
                leadFilterHz = 1280f,
                droneGain = 0.25f,
                arpGain = 0.24f,
                leadGain = 0.20f,
                hasPercussion = true,
                barBass = floatArrayOf(138.59f, 146.83f, 123.47f, 110.00f, 138.59f, 146.83f, 164.81f, 138.59f),
                barFifth = floatArrayOf(207.65f, 220.00f, 185.00f, 164.81f, 207.65f, 220.00f, 246.94f, 207.65f),
                melodyA = floatArrayOf(
                    277.18f, 0f, 293.66f, 329.63f,
                    293.66f, 0f, 277.18f, 246.94f,
                    277.18f, 0f, 415.30f, 369.99f,
                    329.63f, 293.66f, 277.18f, 0f,
                    277.18f, 0f, 369.99f, 415.30f,
                    440.00f, 0f, 415.30f, 369.99f,
                    329.63f, 293.66f, 277.18f, 246.94f,
                    277.18f, 0f, 0f, 0f,
                ),
                melodyB = floatArrayOf(
                    415.30f, 0f, 440.00f, 415.30f,
                    369.99f, 329.63f, 293.66f, 0f,
                    277.18f, 293.66f, 369.99f, 0f,
                    329.63f, 293.66f, 277.18f, 0f,
                    440.00f, 0f, 493.88f, 440.00f,
                    415.30f, 369.99f, 329.63f, 293.66f,
                    277.18f, 293.66f, 246.94f, 293.66f,
                    277.18f, 0f, 0f, 0f,
                ),
            ),
            // Haunted Ruins: C-Harmonic-Minor spectral chimes & mournful strings
            MusicThemeId.RUINS to MusicThemeScore(
                stepMs = 360L,
                bassWave = Waveform.TRIANGLE,
                arpWave = Waveform.SINE,
                leadWave = Waveform.SINE,
                leadFilterHz = 1750f,
                droneGain = 0.22f,
                arpGain = 0.22f,
                leadGain = 0.22f,
                hasPercussion = false,
                barBass = floatArrayOf(130.81f, 103.83f, 98.00f, 123.47f, 130.81f, 103.83f, 87.31f, 98.00f),
                barFifth = floatArrayOf(196.00f, 155.56f, 146.83f, 185.00f, 196.00f, 155.56f, 130.81f, 146.83f),
                melodyA = floatArrayOf(
                    523.25f, 0f, 622.25f, 587.33f,
                    523.25f, 0f, 493.88f, 0f,
                    392.00f, 0f, 493.88f, 523.25f,
                    415.30f, 0f, 392.00f, 0f,
                    523.25f, 0f, 622.25f, 783.99f,
                    739.99f, 0f, 622.25f, 587.33f,
                    523.25f, 493.88f, 415.30f, 392.00f,
                    392.00f, 0f, 0f, 0f,
                ),
                melodyB = floatArrayOf(
                    622.25f, 0f, 783.99f, 622.25f,
                    587.33f, 523.25f, 493.88f, 0f,
                    415.30f, 493.88f, 523.25f, 0f,
                    493.88f, 392.00f, 0f, 0f,
                    783.99f, 0f, 830.61f, 783.99f,
                    622.25f, 587.33f, 523.25f, 0f,
                    493.88f, 415.30f, 392.00f, 493.88f,
                    523.25f, 0f, 0f, 0f,
                ),
            ),
            // Dungeons & Catacombs: B-Phrygian subterranean tension & cold echoes
            MusicThemeId.DUNGEON to MusicThemeScore(
                stepMs = 315L,
                bassWave = Waveform.SAWTOOTH,
                arpWave = Waveform.TRIANGLE,
                leadWave = Waveform.SINE,
                leadFilterHz = 1400f,
                droneGain = 0.24f,
                arpGain = 0.22f,
                leadGain = 0.21f,
                hasPercussion = true,
                barBass = floatArrayOf(123.47f, 130.81f, 110.00f, 98.00f, 123.47f, 130.81f, 146.83f, 110.00f),
                barFifth = floatArrayOf(185.00f, 196.00f, 164.81f, 146.83f, 185.00f, 196.00f, 220.00f, 164.81f),
                melodyA = floatArrayOf(
                    493.88f, 0f, 523.25f, 493.88f,
                    440.00f, 0f, 392.00f, 0f,
                    369.99f, 0f, 392.00f, 440.00f,
                    392.00f, 329.63f, 293.66f, 0f,
                    493.88f, 523.25f, 587.33f, 0f,
                    523.25f, 493.88f, 440.00f, 0f,
                    392.00f, 369.99f, 329.63f, 293.66f,
                    246.94f, 0f, 0f, 0f,
                ),
                melodyB = floatArrayOf(
                    587.33f, 0f, 659.25f, 587.33f,
                    523.25f, 493.88f, 440.00f, 0f,
                    392.00f, 440.00f, 493.88f, 0f,
                    440.00f, 392.00f, 369.99f, 0f,
                    523.25f, 587.33f, 659.25f, 587.33f,
                    523.25f, 493.88f, 440.00f, 392.00f,
                    369.99f, 329.63f, 293.66f, 261.63f,
                    246.94f, 0f, 0f, 0f,
                ),
            ),
            // Active Combat: Brisk D-Minor battle drive with martial percussion
            MusicThemeId.COMBAT to MusicThemeScore(
                stepMs = 205L,
                bassWave = Waveform.SAWTOOTH,
                arpWave = Waveform.SAWTOOTH,
                leadWave = Waveform.TRIANGLE,
                leadFilterHz = 1950f,
                droneGain = 0.25f,
                arpGain = 0.26f,
                leadGain = 0.25f,
                hasPercussion = true,
                barBass = floatArrayOf(146.83f, 146.83f, 116.54f, 130.81f, 146.83f, 174.61f, 164.81f, 130.81f),
                barFifth = floatArrayOf(220.00f, 220.00f, 174.61f, 196.00f, 220.00f, 261.63f, 246.94f, 196.00f),
                melodyA = floatArrayOf(
                    587.33f, 587.33f, 659.25f, 698.46f,
                    587.33f, 0f, 523.25f, 587.33f,
                    466.16f, 523.25f, 587.33f, 466.16f,
                    440.00f, 0f, 392.00f, 440.00f,
                    587.33f, 698.46f, 880.00f, 783.99f,
                    698.46f, 0f, 659.25f, 587.33f,
                    659.25f, 587.33f, 523.25f, 440.00f,
                    587.33f, 0f, 523.25f, 0f,
                ),
                melodyB = floatArrayOf(
                    698.46f, 0f, 880.00f, 783.99f,
                    698.46f, 659.25f, 587.33f, 0f,
                    523.25f, 587.33f, 659.25f, 698.46f,
                    659.25f, 587.33f, 523.25f, 440.00f,
                    587.33f, 698.46f, 880.00f, 1046.50f,
                    932.33f, 880.00f, 783.99f, 698.46f,
                    659.25f, 587.33f, 523.25f, 659.25f,
                    587.33f, 0f, 440.00f, 0f,
                ),
            ),
            // Boss Encounter: Urgent E-Minor/Phrygian war anthem (scales faster in Boss Phase II/III)
            MusicThemeId.BOSS to MusicThemeScore(
                stepMs = 180L,
                bassWave = Waveform.SAWTOOTH,
                arpWave = Waveform.SAWTOOTH,
                leadWave = Waveform.SAWTOOTH,
                leadFilterHz = 2250f,
                droneGain = 0.28f,
                arpGain = 0.28f,
                leadGain = 0.26f,
                hasPercussion = true,
                barBass = floatArrayOf(164.81f, 174.61f, 146.83f, 130.81f, 164.81f, 196.00f, 174.61f, 146.83f),
                barFifth = floatArrayOf(246.94f, 261.63f, 220.00f, 196.00f, 246.94f, 293.66f, 261.63f, 220.00f),
                melodyA = floatArrayOf(
                    659.25f, 659.25f, 783.99f, 698.46f,
                    659.25f, 587.33f, 523.25f, 587.33f,
                    659.25f, 698.46f, 783.99f, 880.00f,
                    783.99f, 698.46f, 659.25f, 587.33f,
                    659.25f, 783.99f, 987.77f, 880.00f,
                    783.99f, 698.46f, 659.25f, 587.33f,
                    523.25f, 587.33f, 659.25f, 783.99f,
                    659.25f, 0f, 659.25f, 0f,
                ),
                melodyB = floatArrayOf(
                    987.77f, 0f, 1046.50f, 987.77f,
                    880.00f, 783.99f, 698.46f, 659.25f,
                    783.99f, 880.00f, 987.77f, 880.00f,
                    783.99f, 698.46f, 659.25f, 587.33f,
                    659.25f, 783.99f, 987.77f, 1174.66f,
                    1046.50f, 987.77f, 880.00f, 783.99f,
                    698.46f, 659.25f, 587.33f, 523.25f,
                    659.25f, 659.25f, 493.88f, 0f,
                ),
            ),
            // Spirit Form: Ethereal A-Aeolian crystalline bells & floating harmonics
            MusicThemeId.SPIRIT to MusicThemeScore(
                stepMs = 420L,
                bassWave = Waveform.SINE,
                arpWave = Waveform.SINE,
                leadWave = Waveform.SINE,
                leadFilterHz = 1400f,
                droneGain = 0.16f,
                arpGain = 0.17f,
                leadGain = 0.18f,
                hasPercussion = false,
                barBass = floatArrayOf(110.00f, 130.81f, 98.00f, 110.00f, 87.31f, 98.00f, 110.00f, 110.00f),
                barFifth = floatArrayOf(164.81f, 196.00f, 146.83f, 164.81f, 130.81f, 146.83f, 164.81f, 164.81f),
                melodyA = floatArrayOf(
                    440.00f, 0f, 523.25f, 0f,
                    659.25f, 0f, 587.33f, 0f,
                    523.25f, 0f, 493.88f, 0f,
                    440.00f, 0f, 0f, 0f,
                    659.25f, 0f, 783.99f, 0f,
                    659.25f, 0f, 523.25f, 0f,
                    493.88f, 0f, 392.00f, 0f,
                    440.00f, 0f, 0f, 0f,
                ),
                melodyB = floatArrayOf(
                    523.25f, 0f, 659.25f, 0f,
                    783.99f, 0f, 659.25f, 0f,
                    587.33f, 0f, 523.25f, 0f,
                    493.88f, 0f, 0f, 0f,
                    880.00f, 0f, 783.99f, 0f,
                    659.25f, 0f, 523.25f, 0f,
                    493.88f, 0f, 440.00f, 0f,
                    440.00f, 0f, 0f, 0f,
                ),
            ),
        )
    }

    private fun resolveMusicTheme(ctx: MusicContext): MusicThemeId = when {
        ctx.isDead -> MusicThemeId.SPIRIT
        ctx.isBossFight -> MusicThemeId.BOSS
        ctx.inCombat -> MusicThemeId.COMBAT
        ctx.isDungeon -> MusicThemeId.DUNGEON
        ctx.biome == BiomeId.VALENFORD -> if (ctx.dayPhase == DayPhase.NIGHT) MusicThemeId.TOWN_NIGHT else MusicThemeId.TOWN_DAY
        ctx.biome == BiomeId.WOODS -> MusicThemeId.WOODS
        ctx.biome == BiomeId.COAST -> MusicThemeId.COAST
        ctx.biome == BiomeId.IRONCRAG -> MusicThemeId.IRONCRAG
        ctx.biome == BiomeId.CALDERA -> MusicThemeId.CALDERA
        ctx.biome == BiomeId.RUINS -> MusicThemeId.RUINS
        else -> MusicThemeId.TOWN_DAY
    }

    // Dynamic biome-, dungeon-, combat-, and boss-reactive procedural soundtrack
    @Synchronized
    fun startMusic() {
        if (musicRunning || !musicEnabled || synth.screenSilent) return
        musicRunning = true
        synth.ensureStarted()
        lastMusicStepAtMs = 0L

        musicTimer?.cancel()
        musicTimer = Timer("ValenfordMusic", true).apply {
            scheduleAtFixedRate(object : TimerTask() {
                override fun run() {
                    if (!musicRunning || !musicEnabled || synth.muted || synth.screenSilent || synth.pausedByLifecycle) return

                    val ctx = pendingMusicContext
                    val desired = resolveMusicTheme(ctx)
                    if (desired != activeMusicTheme) {
                        val urgent = desired == MusicThemeId.BOSS || desired == MusicThemeId.COMBAT || desired == MusicThemeId.SPIRIT ||
                            activeMusicTheme == MusicThemeId.BOSS || activeMusicTheme == MusicThemeId.COMBAT || activeMusicTheme == MusicThemeId.SPIRIT
                        val atBoundary = if (urgent) (musicStep % 4 == 0) else (musicStep % 8 == 0)
                        if (atBoundary) {
                            activeMusicTheme = desired
                            musicStep = 0
                        }
                    }

                    val score = themeScores[activeMusicTheme] ?: return
                    val bossPhase = if (activeMusicTheme == MusicThemeId.BOSS) ctx.bossPhase.coerceIn(1, 3) else 1
                    val effectiveStepMs = when {
                        activeMusicTheme == MusicThemeId.BOSS && bossPhase >= 3 -> (score.stepMs * 0.80f).toLong()
                        activeMusicTheme == MusicThemeId.BOSS && bossPhase == 2 -> (score.stepMs * 0.90f).toLong()
                        else -> score.stepMs
                    }
                    val now = System.currentTimeMillis()
                    if (lastMusicStepAtMs != 0L && now - lastMusicStepAtMs < effectiveStepMs) return
                    lastMusicStepAtMs = now

                    val step = musicStep % 32
                    val bar = step / 4
                    val beat = step % 4
                    val indoorDuck = if (ctx.isIndoors && !ctx.isDungeon && activeMusicTheme != MusicThemeId.COMBAT && activeMusicTheme != MusicThemeId.BOSS) 0.84f else 1.0f
                    val stepSec = effectiveStepMs / 1000f

                    // Sustained bass drone on beat 0 (and pulse on beat 2 in combat/boss)
                    if (beat == 0 || (activeMusicTheme == MusicThemeId.BOSS && bossPhase >= 2 && beat == 2)) {
                        synth.playTone(
                            waveform = score.bassWave,
                            freqStart = score.barBass[bar] * 0.5f,
                            freqEnd = score.barBass[bar] * 0.5f,
                            durationSec = if (activeMusicTheme == MusicThemeId.BOSS) stepSec * 2.1f else stepSec * 3.8f,
                            gain = score.droneGain * indoorDuck,
                            attackSec = if (activeMusicTheme == MusicThemeId.COMBAT || activeMusicTheme == MusicThemeId.BOSS) 0.02f else 0.08f,
                            pan = 0f,
                            bus = AudioBus.MUSIC,
                            filterType = FilterKind.LOWPASS,
                            filterFreq = if (activeMusicTheme == MusicThemeId.CALDERA || activeMusicTheme == MusicThemeId.BOSS) 660f else 520f,
                        )
                    }

                    // Rhythmic lute / strings / ostinato arpeggio
                    val arpFreq = when (beat) {
                        0 -> score.barBass[bar]
                        1 -> score.barFifth[bar]
                        2 -> score.barBass[bar] * 2f
                        else -> score.barFifth[bar]
                    }
                    synth.playTone(
                        waveform = score.arpWave,
                        freqStart = arpFreq,
                        freqEnd = arpFreq,
                        durationSec = stepSec * 1.65f,
                        gain = score.arpGain * indoorDuck,
                        attackSec = 0.008f,
                        pan = -0.22f,
                        bus = AudioBus.MUSIC,
                        filterType = FilterKind.LOWPASS,
                        filterFreq = if (activeMusicTheme == MusicThemeId.COMBAT || activeMusicTheme == MusicThemeId.BOSS) 2150f else 1850f,
                    )

                    // Optional martial percussion (Ironcrag / Caldera / Dungeon / Combat / Boss)
                    if (score.hasPercussion) {
                        if (beat == 0 || (bossPhase >= 2 && beat == 2)) {
                            synth.playTone(
                                waveform = Waveform.TRIANGLE,
                                freqStart = 96f,
                                freqEnd = 42f,
                                durationSec = 0.14f,
                                gain = (if (activeMusicTheme == MusicThemeId.BOSS) 0.30f else 0.21f) * indoorDuck,
                                attackSec = 0.002f,
                                bus = AudioBus.MUSIC,
                            )
                        }
                        if (beat == 2 || (activeMusicTheme == MusicThemeId.BOSS && bossPhase >= 3) || (activeMusicTheme == MusicThemeId.COMBAT && beat % 2 == 1)) {
                            synth.playTone(
                                waveform = Waveform.BUFFER,
                                freqStart = 1000f,
                                freqEnd = 1000f,
                                durationSec = 0.06f,
                                gain = (if (activeMusicTheme == MusicThemeId.BOSS) 0.14f else 0.09f) * indoorDuck,
                                attackSec = 0.002f,
                                bus = AudioBus.MUSIC,
                                filterType = FilterKind.BANDPASS,
                                filterFreq = 1450f,
                                filterQ = 1.6f,
                                buffer = synth.pinkNoise,
                            )
                        }
                    }

                    // Shimmer harmonic on beat 2
                    if (beat == 2 && activeMusicTheme != MusicThemeId.DUNGEON) {
                        synth.playTone(
                            waveform = Waveform.SINE,
                            freqStart = score.barFifth[bar] * 2f,
                            freqEnd = score.barFifth[bar] * 2f,
                            durationSec = stepSec * 1.45f,
                            gain = (if (activeMusicTheme == MusicThemeId.COAST || activeMusicTheme == MusicThemeId.SPIRIT) 0.15f else 0.11f) * indoorDuck,
                            attackSec = 0.012f,
                            pan = 0.28f,
                            bus = AudioBus.MUSIC,
                        )
                    }

                    // Theme Lead Voice
                    val activeMelody = if (musicCycle % 2 == 0) score.melodyA else score.melodyB
                    val melFreq = activeMelody[step]
                    if (melFreq > 0f) {
                        synth.playTone(
                            waveform = score.leadWave,
                            freqStart = melFreq,
                            freqEnd = melFreq,
                            durationSec = stepSec * 1.80f,
                            gain = score.leadGain * indoorDuck,
                            attackSec = if (activeMusicTheme == MusicThemeId.COMBAT || activeMusicTheme == MusicThemeId.BOSS) 0.014f else 0.032f,
                            pan = 0.16f,
                            bus = AudioBus.MUSIC,
                            filterType = FilterKind.LOWPASS,
                            filterFreq = score.leadFilterHz,
                            vibratoHz = if (activeMusicTheme == MusicThemeId.SPIRIT) 5.8f else 4.8f,
                            vibratoDepthHz = if (activeMusicTheme == MusicThemeId.BOSS) 2.5f else 3.5f,
                        )
                        // Phase II/III boss octave layer for soaring tension
                        if (activeMusicTheme == MusicThemeId.BOSS && bossPhase >= 2 && step % 2 == 0) {
                            synth.playTone(
                                waveform = Waveform.TRIANGLE,
                                freqStart = melFreq * 0.5f,
                                freqEnd = melFreq * 0.5f,
                                durationSec = stepSec * 1.50f,
                                gain = 0.14f,
                                attackSec = 0.01f,
                                pan = -0.14f,
                                bus = AudioBus.MUSIC,
                            )
                        }
                    }

                    musicStep++
                    if (musicStep >= 32) {
                        musicStep = 0
                        musicCycle++
                    }
                }
            }, 90L, 40L)
        }
    }

    @Synchronized
    fun stopMusic() {
        musicRunning = false
        musicTimer?.cancel()
        musicTimer = null
    }

    fun previewSfx() {
        forge()
    }

    fun parchmentRustle() {
        synth.playTone(
            waveform = Waveform.BUFFER,
            freqStart = 1200f,
            freqEnd = 1800f,
            durationSec = 0.14f,
            gain = 0.16f * synth.hearthVolume.coerceIn(0f, 1.5f),
            attackSec = 0.02f,
            filterType = FilterKind.BANDPASS,
            filterFreq = 2200f,
            filterQ = 1.6f,
            bus = AudioBus.SFX,
            buffer = synth.pinkNoise,
        )
    }

    fun clueChime() {
        val g = 0.18f
        synth.playTone(waveform = Waveform.SINE, freqStart = 523.25f, freqEnd = 523.25f, durationSec = 0.28f, gain = g, attackSec = 0.015f, pan = -0.18f, bus = AudioBus.SFX)
        synth.playTone(waveform = Waveform.TRIANGLE, freqStart = 659.25f, freqEnd = 659.25f, durationSec = 0.36f, gain = g * 0.9f, delaySec = 0.06f, attackSec = 0.02f, pan = 0.0f, bus = AudioBus.SFX)
        synth.playTone(waveform = Waveform.SINE, freqStart = 783.99f, freqEnd = 783.99f, durationSec = 0.52f, gain = g * 0.85f, delaySec = 0.12f, attackSec = 0.025f, pan = 0.18f, bus = AudioBus.SFX)
    }

    fun starfallChime() {
        val vol = synth.anomalyVolume.coerceIn(0f, 1.5f)
        if (vol <= 0.01f) return
        val base = 987.77f + Random.nextFloat() * 520f
        synth.playTone(waveform = Waveform.SINE, freqStart = base, freqEnd = base * 1.15f, durationSec = 0.72f, gain = 0.11f * vol, attackSec = 0.02f, pan = Random.nextFloat() * 0.8f - 0.4f, bus = AudioBus.AMBIENT)
    }

    fun bellToll(gainScale: Float = 1f) {
        val vol = synth.hearthVolume.coerceIn(0f, 1.5f) * gainScale
        if (vol <= 0.01f) return
        synth.playTone(waveform = Waveform.SINE, freqStart = 196f, freqEnd = 194f, durationSec = 2.8f, gain = 0.24f * vol, attackSec = 0.018f, pan = 0f, bus = AudioBus.AMBIENT)
        synth.playTone(waveform = Waveform.TRIANGLE, freqStart = 392f, freqEnd = 389f, durationSec = 2.1f, gain = 0.11f * vol, attackSec = 0.012f, pan = 0.12f, bus = AudioBus.AMBIENT)
        synth.playTone(waveform = Waveform.SINE, freqStart = 587f, freqEnd = 584f, durationSec = 1.5f, gain = 0.07f * vol, attackSec = 0.01f, pan = -0.12f, bus = AudioBus.AMBIENT)
    }

    fun hearthCrackle(pan: Float = 0f) {
        val vol = synth.hearthVolume.coerceIn(0f, 1.5f)
        if (vol <= 0.01f) return
        synth.playTone(
            waveform = Waveform.BUFFER,
            freqStart = 1800f,
            durationSec = 0.055f,
            gain = 0.07f * vol,
            attackSec = 0.004f,
            pan = pan,
            filterType = FilterKind.BANDPASS,
            filterFreq = 2600f,
            filterQ = 2.0f,
            bus = AudioBus.AMBIENT,
            buffer = synth.whiteNoise,
        )
    }

    fun anomalyHerald(kind: com.example.game.model.WorldAnomalyKind) {
        val vol = synth.anomalyVolume.coerceIn(0f, 1.5f)
        if (vol <= 0.01f) return
        when (kind) {
            com.example.game.model.WorldAnomalyKind.STARFALL -> {
                synth.playTone(waveform = Waveform.SINE, freqStart = 880f, freqEnd = 880f, durationSec = 0.9f, gain = 0.14f * vol, attackSec = 0.04f, pan = -0.25f, bus = AudioBus.AMBIENT)
                synth.playTone(waveform = Waveform.SINE, freqStart = 1318.5f, freqEnd = 1318.5f, durationSec = 1.1f, gain = 0.12f * vol, delaySec = 0.08f, attackSec = 0.04f, pan = 0.25f, bus = AudioBus.AMBIENT)
            }
            com.example.game.model.WorldAnomalyKind.BLOOD_MOON -> {
                synth.playTone(waveform = Waveform.TRIANGLE, freqStart = 110f, freqEnd = 102f, durationSec = 2.2f, gain = 0.20f * vol, attackSec = 0.22f, pan = 0f, bus = AudioBus.AMBIENT)
                bellToll(0.5f * vol)
            }
            com.example.game.model.WorldAnomalyKind.KING_TIDE -> {
                synth.playTone(waveform = Waveform.SINE, freqStart = 146.83f, freqEnd = 138f, durationSec = 2.0f, gain = 0.16f * vol, attackSec = 0.35f, pan = -0.2f, bus = AudioBus.AMBIENT)
            }
            com.example.game.model.WorldAnomalyKind.BLOSSOM_DRIFT -> {
                synth.playTone(waveform = Waveform.SINE, freqStart = 587.3f, freqEnd = 587.3f, durationSec = 0.8f, gain = 0.11f * vol, attackSec = 0.06f, pan = -0.15f, bus = AudioBus.AMBIENT)
                synth.playTone(waveform = Waveform.SINE, freqStart = 740f, freqEnd = 740f, durationSec = 1.0f, gain = 0.10f * vol, delaySec = 0.08f, attackSec = 0.06f, pan = 0.15f, bus = AudioBus.AMBIENT)
            }
            com.example.game.model.WorldAnomalyKind.THUNDER_CHARGE -> {
                synth.playTone(waveform = Waveform.SAWTOOTH, freqStart = 190f, freqEnd = 70f, durationSec = 0.9f, gain = 0.14f * vol, attackSec = 0.02f, pan = 0f, bus = AudioBus.AMBIENT, filterType = FilterKind.LOWPASS, filterFreq = 620f)
            }
            com.example.game.model.WorldAnomalyKind.EMBER_STORM -> {
                synth.playTone(waveform = Waveform.BUFFER, freqStart = 600f, freqEnd = 280f, durationSec = 1.6f, gain = 0.18f * vol, attackSec = 0.3f, pan = 0f, bus = AudioBus.AMBIENT, filterType = FilterKind.BANDPASS, filterFreq = 420f, filterQ = 1.2f, buffer = synth.pinkNoise)
            }
        }
    }
}
