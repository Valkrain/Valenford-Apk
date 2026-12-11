package com.example.game.audio

import com.example.game.model.BiomeId
import com.example.game.model.EnemyKind
import com.example.game.model.WeatherKind
import java.util.Timer
import java.util.TimerTask
import kotlin.math.pow
import kotlin.random.Random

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

    private var musicRunning = false
    private var musicEnabled = true
    private var musicTimer: Timer? = null
    private var musicStep = 0
    private var musicCycle = 0

    private var lastHitAt = 0L
    private var lastHurtAt = 0L
    private var lastSwingAt = 0L
    private var lastStepAt = 0L
    private var lastHumanVoiceAt = 0L
    private var lastCreatureSoundAt = 0L
    private var lastAnvilVariant = -1

    fun setMasterVolume(v: Float) { synth.masterVolume = v.coerceIn(0f, 1.5f) }
    fun setMusicVolume(v: Float) { synth.musicVolume = v.coerceIn(0f, 1.5f) }
    fun setSfxVolume(v: Float) { synth.sfxVolume = v.coerceIn(0f, 1.5f) }
    fun setAmbientVolume(v: Float) { synth.ambientVolume = v.coerceIn(0f, 1.5f) }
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

    fun onAppResume() {
        synth.pausedByLifecycle = false
        if (!synth.screenSilent && musicEnabled && !musicRunning) {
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

    fun swing(pan: Float = 0f) {
        val now = System.currentTimeMillis()
        if (now - lastSwingAt < 55) return
        lastSwingAt = now
        val p = 1f + (Random.nextFloat() - 0.5f) * 0.14f
        synth.playTone(Waveform.BUFFER, 1000f, 1000f, 0.12f, 0.2f, pan = pan, filterType = FilterKind.BANDPASS, filterFreq = 850f * p, filterFreqEnd = 280f, filterQ = 1.6f, buffer = synth.whiteNoise)
        synth.playTone(Waveform.TRIANGLE, 260f * p, 95f, 0.09f, 0.14f, pan = pan)
    }

    fun hit(heavy: Boolean = false, pan: Float = 0f) {
        val now = System.currentTimeMillis()
        if (now - lastHitAt < 45) return
        lastHitAt = now
        val v = 1f + (Random.nextFloat() - 0.5f) * 0.12f
        if (heavy) {
            synth.playTone(Waveform.SAWTOOTH, 175f * v, 42f, 0.18f, 0.28f, pan = pan, filterType = FilterKind.LOWPASS, filterFreq = 950f)
            synth.playTone(Waveform.BUFFER, 1000f, 1000f, 0.14f, 0.24f, pan = pan, filterType = FilterKind.LOWPASS, filterFreq = 1600f, buffer = synth.whiteNoise)
        } else {
            synth.playTone(Waveform.TRIANGLE, 210f * v, 65f, 0.11f, 0.2f, pan = pan)
            synth.playTone(Waveform.BUFFER, 1000f, 1000f, 0.08f, 0.16f, pan = pan, filterType = FilterKind.BANDPASS, filterFreq = 1100f, buffer = synth.whiteNoise)
        }
    }

    fun hurt(pan: Float = 0f) {
        val now = System.currentTimeMillis()
        if (now - lastHurtAt < 65) return
        lastHurtAt = now
        synth.playTone(Waveform.SAWTOOTH, 145f, 68f, 0.16f, 0.24f, pan = pan, filterType = FilterKind.LOWPASS, filterFreq = 680f)
        synth.playTone(Waveform.BUFFER, 1000f, 1000f, 0.09f, 0.14f, pan = pan, filterType = FilterKind.BANDPASS, filterFreq = 780f, buffer = synth.whiteNoise)
    }

    fun parry(pan: Float = 0f) {
        val pitch = 1f + (Random.nextFloat() - 0.5f) * 0.08f
        synth.playTone(Waveform.TRIANGLE, 1180f * pitch, 820f, 0.14f, 0.24f, pan = pan)
        synth.playTone(Waveform.SINE, 1760f * pitch, 1420f, 0.18f, 0.16f, pan = pan)
    }

    fun dodge(pan: Float = 0f) {
        synth.playTone(Waveform.BUFFER, 1000f, 1000f, 0.14f, 0.18f, pan = pan, filterType = FilterKind.BANDPASS, filterFreq = 420f, filterFreqEnd = 960f, filterQ = 1.4f, buffer = synth.pinkNoise)
        synth.playTone(Waveform.TRIANGLE, 180f, 320f, 0.11f, 0.12f, pan = pan)
    }

    fun step(terrain: String = "grass", spirit: Boolean = false) {
        val now = System.currentTimeMillis()
        if (now - lastStepAt < 180) return
        lastStepAt = now
        val jitter = 0.9f + Random.nextFloat() * 0.2f
        if (spirit) {
            synth.playTone(Waveform.SINE, 520f * jitter, 460f, 0.09f, 0.045f)
            return
        }
        val (freq, q, g) = when (terrain) {
            "stone", "cobble", "ruins_floor", "forge_floor" -> Triple(680f * jitter, 2.2f, 0.08f)
            "wood_floor", "bridge" -> Triple(340f * jitter, 2.6f, 0.09f)
            "water" -> Triple(920f * jitter, 1.3f, 0.12f)
            "sand" -> Triple(1280f * jitter, 1.1f, 0.075f)
            else -> Triple(540f * jitter, 1.5f, 0.07f)
        }
        synth.playTone(Waveform.BUFFER, 1000f, 1000f, 0.06f, g, filterType = FilterKind.BANDPASS, filterFreq = freq, filterQ = q, buffer = synth.pinkNoise)
    }

    fun mine(pan: Float = 0f) {
        val p = 1f + (Random.nextFloat() - 0.5f) * 0.1f
        synth.playTone(Waveform.TRIANGLE, 1340f * p, 920f, 0.14f, 0.2f, pan = pan)
        synth.playTone(Waveform.BUFFER, 1000f, 1000f, 0.08f, 0.14f, pan = pan, filterType = FilterKind.BANDPASS, filterFreq = 1850f, buffer = synth.whiteNoise)
    }

    fun chop(pan: Float = 0f) {
        val p = 1f + (Random.nextFloat() - 0.5f) * 0.12f
        synth.playTone(Waveform.TRIANGLE, 240f * p, 115f, 0.12f, 0.22f, pan = pan)
        synth.playTone(Waveform.BUFFER, 1000f, 1000f, 0.07f, 0.13f, pan = pan, filterType = FilterKind.BANDPASS, filterFreq = 720f, filterQ = 2.0f, buffer = synth.pinkNoise)
    }

    fun herb(pan: Float = 0f) {
        synth.playTone(Waveform.BUFFER, 1000f, 1000f, 0.11f, 0.12f, pan = pan, filterType = FilterKind.BANDPASS, filterFreq = 1900f, filterFreqEnd = 2400f, filterQ = 1.8f, buffer = synth.pinkNoise)
    }

    fun splash(pan: Float = 0f) {
        synth.playTone(Waveform.BUFFER, 1000f, 1000f, 0.24f, 0.2f, pan = pan, filterType = FilterKind.BANDPASS, filterFreq = 1150f, filterFreqEnd = 420f, filterQ = 1.2f, buffer = synth.pinkNoise)
        synth.playTone(Waveform.SINE, 520f, 280f, 0.14f, 0.1f, delaySec = 0.03f, pan = pan)
    }

    fun fishCatch() {
        val notes = floatArrayOf(523.25f, 659.25f, 783.99f, 1046.5f)
        notes.forEachIndexed { idx, f ->
            synth.playTone(Waveform.TRIANGLE, f, f * 1.01f, 0.16f, 0.16f, delaySec = idx * 0.065f)
        }
    }

    fun anvilStrike(strikeIndex: Int = 0) {
        var variant = strikeIndex.coerceIn(0, 3)
        if (strikeIndex <= 0) {
            variant = Random.nextInt(4)
            if (variant == lastAnvilVariant) variant = (variant + 1) % 4
        }
        lastAnvilVariant = variant
        val rate = if (strikeIndex > 0) 0.94f + strikeIndex * 0.04f else 0.96f + Random.nextFloat() * 0.08f
        synth.playTone(Waveform.BUFFER, 1000f, 1000f, 1.55f, 0.65f, attackSec = 0.002f, buffer = synth.anvilBuffers[variant], bufferRate = rate)
        // Smithy early-reflection echo
        synth.playTone(Waveform.BUFFER, 1000f, 1000f, 1.1f, 0.16f, delaySec = 0.038f, pan = -0.35f, buffer = synth.anvilBuffers[variant], bufferRate = rate)
    }

    fun forge() {
        anvilStrike(0)
        synth.playTone(Waveform.SINE, 587.33f, 880f, 0.24f, 0.14f, delaySec = 0.14f)
    }

    fun smelt() {
        synth.playTone(Waveform.BUFFER, 1000f, 1000f, 0.35f, 0.22f, filterType = FilterKind.BANDPASS, filterFreq = 620f, filterFreqEnd = 1480f, buffer = synth.pinkNoise)
        synth.playTone(Waveform.TRIANGLE, 293.66f, 440f, 0.22f, 0.12f, delaySec = 0.08f)
    }

    fun bowLoose(pan: Float = 0f) {
        synth.playTone(Waveform.TRIANGLE, 320f, 145f, 0.14f, 0.22f, pan = pan)
        synth.playTone(Waveform.BUFFER, 1000f, 1000f, 0.09f, 0.12f, pan = pan, filterType = FilterKind.HIGHPASS, filterFreq = 1600f, buffer = synth.whiteNoise)
    }

    fun lockpick(success: Boolean = true) {
        synth.playTone(Waveform.SQUARE, 1420f, 1400f, 0.045f, 0.09f)
        if (success) {
            synth.playTone(Waveform.TRIANGLE, 880f, 1174f, 0.12f, 0.14f, delaySec = 0.08f)
        } else {
            synth.playTone(Waveform.SAWTOOTH, 240f, 150f, 0.11f, 0.12f, delaySec = 0.07f, filterType = FilterKind.LOWPASS, filterFreq = 800f)
        }
    }

    fun repair() {
        anvilStrike(1)
        synth.playTone(Waveform.TRIANGLE, 659.25f, 783.99f, 0.16f, 0.12f, delaySec = 0.1f)
    }

    fun alchemy() {
        val notes = floatArrayOf(587.33f, 739.99f, 880f)
        notes.forEachIndexed { idx, f ->
            synth.playTone(Waveform.SINE, f, f * 1.03f, 0.15f, 0.13f, delaySec = idx * 0.06f)
        }
        synth.playTone(Waveform.BUFFER, 1000f, 1000f, 0.18f, 0.08f, filterType = FilterKind.BANDPASS, filterFreq = 2200f, buffer = synth.pinkNoise)
    }

    fun cast(pan: Float = 0f) {
        synth.playTone(Waveform.SINE, 380f, 920f, 0.24f, 0.18f, pan = pan)
        synth.playTone(Waveform.TRIANGLE, 760f, 1260f, 0.22f, 0.12f, delaySec = 0.03f, pan = pan)
        synth.playTone(Waveform.BUFFER, 1000f, 1000f, 0.2f, 0.11f, pan = pan, filterType = FilterKind.BANDPASS, filterFreq = 2100f, filterFreqEnd = 900f, buffer = synth.pinkNoise)
    }

    fun coin() {
        synth.playTone(Waveform.SINE, 1318.51f, 1318.51f, 0.09f, 0.14f)
        synth.playTone(Waveform.SINE, 1760f, 1760f, 0.18f, 0.14f, delaySec = 0.055f)
    }

    fun equip() {
        synth.playTone(Waveform.TRIANGLE, 320f, 480f, 0.09f, 0.15f)
        synth.playTone(Waveform.BUFFER, 1000f, 1000f, 0.06f, 0.1f, filterType = FilterKind.BANDPASS, filterFreq = 1200f, buffer = synth.pinkNoise)
    }

    fun click() {
        synth.playTone(Waveform.TRIANGLE, 740f, 520f, 0.045f, 0.09f)
    }

    fun door() {
        synth.playTone(Waveform.SAWTOOTH, 145f, 96f, 0.18f, 0.18f, filterType = FilterKind.LOWPASS, filterFreq = 460f)
        synth.playTone(Waveform.TRIANGLE, 110f, 75f, 0.16f, 0.14f, delaySec = 0.08f)
    }

    fun heal() {
        val notes = floatArrayOf(440f, 554.37f, 659.25f, 880f)
        notes.forEachIndexed { idx, f ->
            synth.playTone(Waveform.SINE, f, f * 1.01f, 0.22f, 0.13f, delaySec = idx * 0.07f)
        }
    }

    fun tame(success: Boolean = true) {
        if (success) {
            val notes = floatArrayOf(392f, 493.88f, 587.33f, 783.99f)
            notes.forEachIndexed { idx, f ->
                synth.playTone(Waveform.TRIANGLE, f, f, 0.2f, 0.15f, delaySec = idx * 0.075f)
            }
        } else {
            synth.playTone(Waveform.SAWTOOTH, 220f, 145f, 0.18f, 0.14f, filterType = FilterKind.LOWPASS, filterFreq = 650f)
        }
    }

    fun chest() {
        synth.playTone(Waveform.TRIANGLE, 280f, 360f, 0.12f, 0.15f)
        val chord = floatArrayOf(587.33f, 739.99f, 880f, 1174.66f)
        chord.forEachIndexed { idx, f ->
            synth.playTone(Waveform.SINE, f, f, 0.24f, 0.14f, delaySec = 0.08f + idx * 0.055f)
        }
    }

    fun skillUp() {
        val notes = floatArrayOf(523.25f, 659.25f, 783.99f, 1046.5f)
        notes.forEachIndexed { idx, f ->
            synth.playTone(Waveform.TRIANGLE, f, f, 0.24f, 0.17f, delaySec = idx * 0.08f)
        }
    }

    fun landmark() {
        val notes = floatArrayOf(392f, 587.33f, 783.99f)
        notes.forEachIndexed { idx, f ->
            synth.playTone(Waveform.SINE, f, f * 1.005f, 0.36f, 0.15f, delaySec = idx * 0.1f)
        }
    }

    fun death() {
        val notes = floatArrayOf(329.63f, 293.66f, 246.94f, 196f)
        notes.forEachIndexed { idx, f ->
            synth.playTone(Waveform.SAWTOOTH, f, f * 0.94f, 0.34f, 0.18f, delaySec = idx * 0.18f, filterType = FilterKind.LOWPASS, filterFreq = 720f)
        }
    }

    fun resurrect() {
        val notes = floatArrayOf(293.66f, 440f, 587.33f, 880f)
        notes.forEachIndexed { idx, f ->
            synth.playTone(Waveform.SINE, f, f * 1.01f, 0.34f, 0.17f, delaySec = idx * 0.09f)
        }
    }

    fun getNpcVoiceProfile(role: String): HumanVoiceProfile = when (role) {
        "Blacksmith", "Hermit" -> HumanVoiceProfile.MASCULINE_GRUFF
        "Mayor", "Herald" -> HumanVoiceProfile.MASCULINE_STERN
        "BanditChief" -> HumanVoiceProfile.MASCULINE_ROUGH
        "Ranger" -> HumanVoiceProfile.FEMININE_CLEAR
        "Alchemist" -> HumanVoiceProfile.FEMININE_SOFT
        "Healer" -> HumanVoiceProfile.NEUTRAL_MYSTIC
        else -> HumanVoiceProfile.MASCULINE_WARM
    }

    fun getNpcPitchBias(npcId: String): Float = when (npcId) {
        "npc_lyra", "npc_mira", "npc_healer_town", "npc_yara_woods",
        "npc_mirella_coast", "npc_vesper_ruins", "npc_veyra_ruins",
        "npc_healer_val_field", "npc_healer_wandering_3" -> 1.18f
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
        synth.playTone(Waveform.SAWTOOTH, baseF0, fEnd, 0.16f, 0.11f, pan = pan, filterType = FilterKind.BANDPASS, filterFreq = 580f * pitchBias, filterQ = 3.2f)
        synth.playTone(Waveform.TRIANGLE, baseF0, fEnd, 0.16f, 0.08f, pan = pan, filterType = FilterKind.BANDPASS, filterFreq = 1340f * pitchBias, filterQ = 4.0f)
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
            CreatureAudioEvent.AGGRO -> 1.15f
            CreatureAudioEvent.DEATH -> 1.2f
            CreatureAudioEvent.HIT -> 0.85f
            CreatureAudioEvent.AMBIENT -> 0.65f
        }

        when (kind) {
            EnemyKind.WOLF, EnemyKind.FOX, EnemyKind.CRYSTAL_FOX -> {
                val base = if (kind == EnemyKind.WOLF) 230f else 480f
                val end = if (event == CreatureAudioEvent.DEATH) base * 0.55f else base * 1.38f
                synth.playTone(Waveform.SAWTOOTH, base, end, 0.24f, 0.15f * gainMult, pan = pan, filterType = FilterKind.BANDPASS, filterFreq = base * 2.4f, filterQ = 2.2f)
            }
            EnemyKind.BOAR, EnemyKind.RAM -> {
                synth.playTone(Waveform.SAWTOOTH, 130f, 82f, 0.22f, 0.18f * gainMult, pan = pan, filterType = FilterKind.LOWPASS, filterFreq = 480f)
            }
            EnemyKind.STAG -> {
                synth.playTone(Waveform.SAWTOOTH, 240f, 175f, 0.28f, 0.14f * gainMult, pan = pan, filterType = FilterKind.BANDPASS, filterFreq = 780f)
            }
            EnemyKind.BANDIT, EnemyKind.BANDIT_ARCHER -> {
                humanVoice(HumanVoiceProfile.MASCULINE_ROUGH, if (event == CreatureAudioEvent.AGGRO) VoiceEmotion.WARN else VoiceEmotion.GRUFF, 0.94f, pan)
            }
            EnemyKind.SKELETON, EnemyKind.LICH_LORD -> {
                val pitch = if (kind == EnemyKind.LICH_LORD) 0.72f else 1.0f
                synth.playTone(Waveform.BUFFER, 1000f, 1000f, 0.14f, 0.16f * gainMult, pan = pan, filterType = FilterKind.BANDPASS, filterFreq = 1650f * pitch, filterQ = 3.5f, buffer = synth.whiteNoise)
                if (kind == EnemyKind.LICH_LORD) {
                    synth.playTone(Waveform.SAWTOOTH, 98f, 68f, 0.36f, 0.18f * gainMult, pan = pan, filterType = FilterKind.LOWPASS, filterFreq = 420f)
                }
            }
            EnemyKind.GOLEM -> {
                synth.playTone(Waveform.SAWTOOTH, 74f, 48f, 0.35f, 0.24f * gainMult, pan = pan, filterType = FilterKind.LOWPASS, filterFreq = 240f)
            }
            EnemyKind.ASH_WYVERN, EnemyKind.TIDE_DRAKE, EnemyKind.EMBER_SALAMANDER -> {
                val f = if (kind == EnemyKind.ASH_WYVERN) 195f else 280f
                synth.playTone(Waveform.SAWTOOTH, f, f * 0.68f, 0.34f, 0.2f * gainMult, pan = pan, filterType = FilterKind.BANDPASS, filterFreq = f * 3.1f, filterQ = 1.8f)
            }
            EnemyKind.SEABIRD -> {
                synth.playTone(Waveform.SINE, 1650f, 1280f, 0.18f, 0.11f * gainMult, pan = pan)
            }
            EnemyKind.LUMIMOTH, EnemyKind.JELLY_WISP, EnemyKind.LANTERN_WISP, EnemyKind.STAR_FAWN, EnemyKind.THORN_SPRITE -> {
                synth.playTone(Waveform.SINE, 760f, 1140f, 0.2f, 0.1f * gainMult, vibratoHz = 6f, vibratoDepthHz = 28f, pan = pan)
            }
            EnemyKind.GLOOM_STALKER -> {
                synth.playTone(Waveform.SAWTOOTH, 185f, 115f, 0.26f, 0.18f * gainMult, pan = pan, filterType = FilterKind.BANDPASS, filterFreq = 720f, filterQ = 2.6f)
            }
            else -> {
                // HARE, MOSS_TURTLE, CRAB
                synth.playTone(Waveform.TRIANGLE, 640f, 480f, 0.09f, 0.09f * gainMult, pan = pan)
            }
        }
    }

    // "Breeze Over Valenford" — 8-bar D-Dorian procedural lute + pastoral flute
    fun startMusic() {
        if (musicRunning || !musicEnabled || synth.screenSilent) return
        musicRunning = true
        synth.ensureStarted()

        val barBass = floatArrayOf(146.83f, 130.81f, 116.54f, 130.81f, 146.83f, 164.81f, 130.81f, 146.83f)
        val barFifth = floatArrayOf(220.0f, 196.0f, 174.61f, 196.0f, 220.0f, 246.94f, 196.0f, 220.0f)

        val melodyA = floatArrayOf(
            587.33f, 0f, 659.25f, 698.46f,
            659.25f, 0f, 587.33f, 523.25f,
            440.00f, 0f, 523.25f, 587.33f,
            523.25f, 0f, 440.00f, 0f,
            587.33f, 0f, 698.46f, 783.99f,
            698.46f, 0f, 659.25f, 587.33f,
            523.25f, 587.33f, 440.00f, 392.00f,
            440.00f, 0f, 0f, 0f,
        )
        val melodyB = floatArrayOf(
            659.25f, 0f, 783.99f, 698.46f,
            659.25f, 587.33f, 523.25f, 0f,
            440.00f, 523.25f, 587.33f, 0f,
            659.25f, 587.33f, 440.00f, 0f,
            698.46f, 0f, 783.99f, 880.00f,
            783.99f, 0f, 698.46f, 659.25f,
            587.33f, 523.25f, 440.00f, 523.25f,
            587.33f, 0f, 0f, 0f,
        )

        musicTimer = Timer("ValenfordMusic", true).apply {
            scheduleAtFixedRate(object : TimerTask() {
                override fun run() {
                    if (!musicRunning || !musicEnabled || synth.muted || synth.screenSilent || synth.pausedByLifecycle) return
                    val step = musicStep % 32
                    val bar = step / 4
                    val beat = step % 4

                    // Plucked lute bass/fifth arpeggio
                    val luteFreq = when (beat) {
                        0 -> barBass[bar]
                        1 -> barFifth[bar]
                        2 -> barBass[bar] * 2f
                        else -> barFifth[bar]
                    }
                    synth.playTone(
                        waveform = Waveform.TRIANGLE,
                        freqStart = luteFreq,
                        freqEnd = luteFreq,
                        durationSec = 0.42f,
                        gain = 0.085f,
                        attackSec = 0.008f,
                        pan = -0.22f,
                        bus = AudioBus.MUSIC,
                        filterType = FilterKind.LOWPASS,
                        filterFreq = 1350f,
                    )

                    // Pastoral flute melody
                    val activeMelody = if (musicCycle % 2 == 0) melodyA else melodyB
                    val melFreq = activeMelody[step]
                    if (melFreq > 0f) {
                        synth.playTone(
                            waveform = Waveform.SINE,
                            freqStart = melFreq,
                            freqEnd = melFreq,
                            durationSec = 0.48f,
                            gain = 0.068f,
                            attackSec = 0.035f,
                            pan = 0.18f,
                            bus = AudioBus.MUSIC,
                            vibratoHz = 4.6f,
                            vibratoDepthHz = 3.2f,
                        )
                    }

                    musicStep++
                    if (musicStep >= 32) {
                        musicStep = 0
                        musicCycle++
                    }
                }
            }, 180L, 310L)
        }
    }

    fun stopMusic() {
        musicRunning = false
        musicTimer?.cancel()
        musicTimer = null
    }

    fun previewSfx() {
        forge()
    }
}
