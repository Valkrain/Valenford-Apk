import { AmbientContextState, AmbientLoopManager } from './ambientAudio';
import { EnemyKind, NPC } from './types';

export type FootstepSurface = 'grass' | 'stone' | 'wood' | 'sand' | 'water';
export type CreatureAudioEvent = 'aggro' | 'attack' | 'hurt' | 'death' | 'idle';
export type HumanVoiceProfile =
  | 'warden'
  | 'merchant'
  | 'scholar'
  | 'healer'
  | 'hermit'
  | 'bandit'
  | 'archer';
export type HumanVoiceEvent = 'greet' | 'bark' | 'aggro' | 'attack' | 'hurt' | 'death';

const FEMALE_NPC_IDS = new Set([
  'npc_lyra',
  'npc_mira',
  'npc_healer_town',
  'npc_yara_woods',
  'npc_mirella_coast',
  'npc_veyra_ruins',
  'npc_vesper_ruins',
]);

export function getNpcVoiceProfile(npc: { id?: string; role: NPC['role'] | string }): HumanVoiceProfile {
  switch (npc.role) {
    case 'BanditChief':
      return 'bandit';
    case 'Scout':
      return 'archer';
    case 'Blacksmith':
    case 'Mayor':
    case 'Ranger':
    case 'Herald':
      return 'warden';
    case 'Merchant':
      return 'merchant';
    case 'Scholar':
    case 'Alchemist':
      return 'scholar';
    case 'Healer':
      return 'healer';
    case 'Hermit':
      return 'hermit';
    default:
      return 'merchant';
  }
}

export function getNpcPitchBias(npc: { id?: string; role: NPC['role'] | string }): number {
  if (npc.id && FEMALE_NPC_IDS.has(npc.id)) {
    if (npc.id === 'npc_healer_town' || npc.id === 'npc_mira') return 1.24;
    if (npc.id === 'npc_lyra' || npc.id === 'npc_yara_woods') return 1.16;
    return 1.2;
  }
  if (npc.role === 'Blacksmith' || npc.role === 'BanditChief') return 0.88;
  if (npc.role === 'Hermit') return 0.92;
  if (npc.role === 'Mayor') return 0.94;
  return 1.0;
}

class SoundEngine {
  private ctx: AudioContext | null = null;
  private masterGain: GainNode | null = null;
  private sfxGain: GainNode | null = null;
  private musicGain: GainNode | null = null;
  private ambientGain: GainNode | null = null;
  private noiseBuffer: AudioBuffer | null = null;
  private pinkNoiseBuffer: AudioBuffer | null = null;
  private brownNoiseBuffer: AudioBuffer | null = null;
  private anvilBuffers: AudioBuffer[] = [];
  private anvilRivetBuffer: AudioBuffer | null = null;

  private musicTimer: number | null = null;
  private musicStep = 0;
  private musicPlaying = false;
  private ambientActive = false;
  private spiritMode = false;
  private screenSilent = true;
  private bypassCooldown = false;
  private voiceCooldowns = new Map<string, number>();
  private lastAnyCreatureVoiceAt = 0;
  private ambient = new AmbientLoopManager(() => this.muted || this.screenSilent);

  public muted = false;
  public musicEnabled = true;
  public masterVolume = 0.9;
  public sfxVolume = 0.9;
  public musicVolume = 0.75;
  public ambientVolume = 0.85;

  private ensureCtx(): AudioContext | null {
    if (this.muted || this.screenSilent) return null;
    if (!this.ctx && typeof window !== 'undefined') {
      const AudioCtx =
        window.AudioContext ||
        (window as unknown as { webkitAudioContext: typeof AudioContext }).webkitAudioContext;
      if (AudioCtx) {
        const ctx = new AudioCtx();
        const comp = ctx.createDynamicsCompressor();
        comp.threshold.value = -16;
        comp.knee.value = 18;
        comp.ratio.value = 4;

        const master = ctx.createGain();
        master.gain.value = this.muted ? 0 : this.masterVolume;

        const sfxBus = ctx.createGain();
        sfxBus.gain.value = this.sfxVolume * 0.95;

        const musBus = ctx.createGain();
        musBus.gain.value = this.musicEnabled ? this.musicVolume * 0.45 : 0;

        const ambBus = ctx.createGain();
        ambBus.gain.value = this.ambientVolume;

        sfxBus.connect(comp);
        musBus.connect(comp);
        ambBus.connect(comp);
        comp.connect(master);
        master.connect(ctx.destination);

        this.ctx = ctx;
        this.masterGain = master;
        this.sfxGain = sfxBus;
        this.musicGain = musBus;
        this.ambientGain = ambBus;
        this.noiseBuffer = this.createNoiseBuffer(ctx);
        this.pinkNoiseBuffer = this.createPinkNoiseBuffer(ctx);
        this.brownNoiseBuffer = this.createBrownNoiseBuffer(ctx);
        this.anvilBuffers = [
          this.createAnvilBuffer(ctx, 1),
          this.createAnvilBuffer(ctx, 2),
          this.createAnvilBuffer(ctx, 3),
        ];
        this.anvilRivetBuffer = this.createAnvilBuffer(ctx, 0);
      }
    }
    if (this.ctx && this.ctx.state === 'suspended') {
      this.ctx.resume().catch(() => {});
    }
    return this.ctx;
  }

  public unlock() {
    if (this.muted) return;
    const prevSilent = this.screenSilent;
    this.screenSilent = false;
    try {
      this.ensureCtx();
    } finally {
      this.screenSilent = prevSilent;
    }
  }

  /**
   * Plays a sound effect preview even when screenSilent is active (e.g. Title Options Debug Soundboard),
   * while still respecting user mute.
   */
  public previewSfx(playFn: () => void) {
    if (this.muted) return;
    const prevSilent = this.screenSilent;
    const prevBypass = this.bypassCooldown;
    this.screenSilent = false;
    this.bypassCooldown = true;
    try {
      this.ensureCtx();
      playFn();
    } finally {
      this.screenSilent = prevSilent;
      this.bypassCooldown = prevBypass;
    }
  }

  private createNoiseBuffer(ctx: AudioContext): AudioBuffer {
    const length = ctx.sampleRate * 1.0;
    const buffer = ctx.createBuffer(1, length, ctx.sampleRate);
    const data = buffer.getChannelData(0);
    for (let i = 0; i < length; i++) {
      data[i] = Math.random() * 2 - 1;
    }
    return buffer;
  }

  private createPinkNoiseBuffer(ctx: AudioContext): AudioBuffer {
    const length = ctx.sampleRate * 1.5;
    const buffer = ctx.createBuffer(1, length, ctx.sampleRate);
    const data = buffer.getChannelData(0);
    let b0 = 0, b1 = 0, b2 = 0, b3 = 0, b4 = 0, b5 = 0, b6 = 0;
    for (let i = 0; i < length; i++) {
      const white = Math.random() * 2 - 1;
      b0 = 0.99886 * b0 + white * 0.0555179;
      b1 = 0.99332 * b1 + white * 0.0750759;
      b2 = 0.96900 * b2 + white * 0.1538520;
      b3 = 0.86650 * b3 + white * 0.3104856;
      b4 = 0.55000 * b4 + white * 0.5329522;
      b5 = -0.7616 * b5 - white * 0.0168980;
      data[i] = Math.max(-1, Math.min(1, (b0 + b1 + b2 + b3 + b4 + b5 + b6 + white * 0.5362) * 0.12));
      b6 = white * 0.115926;
    }
    return buffer;
  }

  private createBrownNoiseBuffer(ctx: AudioContext): AudioBuffer {
    const length = ctx.sampleRate * 1.5;
    const buffer = ctx.createBuffer(1, length, ctx.sampleRate);
    const data = buffer.getChannelData(0);
    let lastOut = 0;
    for (let i = 0; i < length; i++) {
      const white = Math.random() * 2 - 1;
      lastOut = (lastOut + 0.045 * white) / 1.045;
      data[i] = Math.max(-1, Math.min(1, lastOut * 2.8));
    }
    return buffer;
  }

  /**
   * Sample-accurate physical-modeling blacksmith anvil strike buffer.
   * Strike 0 = light rivet tap, 1 & 2 = firm hot-iron blows, 3 = heavy finishing blow.
   * Combines instantaneous steel-on-iron contact crack, heavily damped non-tonal oak-stump punch,
   * 13 dispersed beating steel modes (no sustained <500Hz tone, no musical octaves/fifths),
   * and 5 stone-smithy room early reflections.
   */
  private createAnvilBuffer(ctx: AudioContext, strike: 0 | 1 | 2 | 3): AudioBuffer {
    const sr = ctx.sampleRate;
    const dur = strike === 0 ? 0.34 : strike === 3 ? 0.92 : 0.64;
    const length = Math.floor(sr * dur);
    const buffer = ctx.createBuffer(1, length, sr);
    const out = buffer.getChannelData(0);
    const dry = new Float32Array(length);

    // Deterministic-ish natural modal variations per strike spot on the anvil face
    const pitchScale =
      strike === 0 ? 1.24 : strike === 1 ? 1.03 : strike === 2 ? 0.985 : 0.955;
    const ringScale = strike === 0 ? 0.42 : strike === 3 ? 1.35 : 0.78;
    const impactForce = strike === 0 ? 0.65 : strike === 3 ? 1.22 : 1.0;

    // Cast-steel anvil modes: non-musical ratios with beating doublets (no pure fifths/octaves)
    // Lower waist modes decay in <55ms so there is NO lingering 400Hz synth tone/beep!
    const modes: Array<{ freq: number; amp: number; tau: number; phase: number }> = [
      { freq: 560 * pitchScale, amp: 0.28, tau: 0.028 * ringScale, phase: 0.4 },
      { freq: 795 * pitchScale, amp: 0.34, tau: 0.042 * ringScale, phase: 1.7 },
      { freq: 1122 * pitchScale, amp: 0.42, tau: 0.145 * ringScale, phase: 2.3 },
      { freq: 1141 * pitchScale, amp: 0.36, tau: 0.135 * ringScale, phase: 0.9 }, // 19Hz metallic beating
      { freq: 1648 * pitchScale, amp: 0.34, tau: 0.115 * ringScale, phase: 3.1 },
      { freq: 1677 * pitchScale, amp: 0.28, tau: 0.105 * ringScale, phase: 5.0 }, // 29Hz beating
      { freq: 2295 * pitchScale, amp: 0.26, tau: 0.075 * ringScale, phase: 1.2 },
      { freq: 2334 * pitchScale, amp: 0.22, tau: 0.068 * ringScale, phase: 4.4 },
      { freq: 2980 * pitchScale, amp: 0.2, tau: 0.045 * ringScale, phase: 2.8 },
      { freq: 3710 * pitchScale, amp: 0.16, tau: 0.03 * ringScale, phase: 0.6 },
      { freq: 4520 * pitchScale, amp: 0.13, tau: 0.018 * ringScale, phase: 3.9 },
      { freq: 5640 * pitchScale, amp: 0.09, tau: 0.01 * ringScale, phase: 5.4 },
    ];

    let lpNoise = 0;
    let prevWhite = 0;
    let bodyNoise = 0;

    for (let i = 0; i < length; i++) {
      const t = i / sr;

      // 1. Instantaneous steel-on-steel contact shockwave (0ms start, crisp 1-7ms clatter)
      const white = Math.random() * 2 - 1;
      const hpNoise = white - 0.62 * prevWhite;
      prevWhite = white;

      // Short metallic scrape/grit at impact + subtle hot-scale spark ticks
      const shockEnv = Math.exp(-t / 0.0032);
      const gritEnv = Math.exp(-t / 0.014);
      const sparkTick =
        t > 0.008 && t < 0.2 && Math.random() < 0.012
          ? (Math.random() * 2 - 1) * 0.22 * Math.exp(-t * 14)
          : 0;
      const contactBurst =
        (hpNoise * shockEnv * 1.35 + white * gritEnv * 0.55) * impactForce + sparkTick;

      // 2. Heavy oak-stump + hammer-mass kinetic thump (fast pitch sweep -> vanishes by 65ms)
      bodyNoise = bodyNoise * 0.94 + white * 0.06;
      const stumpFreq = 54 + 88 * Math.exp(-t * 58);
      const stumpThump =
        (Math.sin(2 * Math.PI * stumpFreq * t) * 0.68 + bodyNoise * 1.45) *
        Math.exp(-t / 0.026) *
        impactForce;

      // 3. Dispersed cast-steel anvil modes with brief contact roughness on attack
      let steelSum = 0;
      for (let m = 0; m < modes.length; m++) {
        const mode = modes[m];
        if (t > mode.tau * 7.5) continue;
        steelSum +=
          mode.amp *
          Math.exp(-t / mode.tau) *
          Math.sin(2 * Math.PI * mode.freq * t + mode.phase);
      }

      // Nonlinear contact crush during the first 12ms smears clean modes into real struck steel
      const contactSat = 1.0 + 1.85 * Math.exp(-t / 0.008);
      const combined = Math.tanh((contactBurst * 0.9 + steelSum * 0.62) * contactSat);

      // Subtle iron-scale high-frequency damping tail
      lpNoise = lpNoise * 0.85 + hpNoise * 0.15;
      const hearthSizzle =
        strike === 3 ? lpNoise * 0.12 * Math.exp(-t / 0.16) : 0;

      dry[i] = combined * 0.78 + stumpThump * 0.52 + hearthSizzle;
    }

    // 4. Stone-smithy room early reflections (5 primes-spaced damped taps)
    const taps = [
      { delaySec: 0.0073, gain: 0.28 },
      { delaySec: 0.0137, gain: 0.21 },
      { delaySec: 0.0219, gain: 0.15 },
      { delaySec: 0.0347, gain: 0.1 },
      { delaySec: 0.0513, gain: 0.06 },
    ];
    let peak = 0;
    for (let i = 0; i < length; i++) {
      let s = dry[i];
      for (let tIdx = 0; tIdx < taps.length; tIdx++) {
        const d = Math.floor(taps[tIdx].delaySec * sr);
        if (i >= d) {
          // Simple 2-point air/stone absorption average
          const refl = i > d ? 0.55 * dry[i - d] + 0.45 * dry[i - d - 1] : dry[i - d];
          s += refl * taps[tIdx].gain;
        }
      }
      // Smooth final 12ms fade-out so buffer end never clicks
      const rem = length - 1 - i;
      const fadeSamples = Math.floor(sr * 0.012);
      if (rem < fadeSamples) {
        s *= rem / Math.max(1, fadeSamples);
      }
      out[i] = s;
      const abs = Math.abs(s);
      if (abs > peak) peak = abs;
    }

    const norm = peak > 0.001 ? 0.9 / peak : 1;
    for (let i = 0; i < length; i++) {
      out[i] *= norm;
    }
    return buffer;
  }

  private playAnvilBuffer(buf: AudioBuffer | null, gainVal: number, rate = 1.0, delay = 0) {
    const ctx = this.ensureCtx();
    if (!ctx || !this.sfxGain || !buf) return;
    const now = ctx.currentTime + delay;
    const src = ctx.createBufferSource();
    src.buffer = buf;
    src.playbackRate.setValueAtTime(rate, now);

    const g = ctx.createGain();
    g.gain.setValueAtTime(gainVal, now);

    src.connect(g);
    this.connectSfxNode(ctx, g, 0);
    src.start(now);
  }

  public setScreenSilent(silent: boolean) {
    this.screenSilent = silent;
    if (silent) {
      this.stopMusic();
      this.stopAmbience();
      if (this.masterGain && this.ctx) {
        this.masterGain.gain.setTargetAtTime(0, this.ctx.currentTime, 0.02);
      }
      if (this.ctx && this.ctx.state === 'running') {
        this.ctx.suspend().catch(() => {});
      }
    } else {
      if (this.ctx && this.ctx.state === 'suspended') {
        this.ctx.resume().catch(() => {});
      }
      if (this.masterGain && this.ctx) {
        this.masterGain.gain.setTargetAtTime(
          this.muted ? 0 : this.masterVolume,
          this.ctx.currentTime,
          0.04
        );
      }
    }
  }

  public setMuted(mute: boolean) {
    this.muted = mute;
    if (this.masterGain && this.ctx) {
      this.masterGain.gain.setTargetAtTime(
        mute || this.screenSilent ? 0 : this.masterVolume,
        this.ctx.currentTime,
        0.04
      );
    }
    if (!mute && !this.screenSilent && this.musicEnabled && !this.musicPlaying) {
      this.startMusic();
    }
    if (!mute && !this.screenSilent && this.ambientActive && !this.ambient.isRunning()) {
      this.startAmbience();
    }
  }

  public setMusicEnabled(enabled: boolean) {
    this.musicEnabled = enabled;
    if (this.musicGain && this.ctx) {
      this.musicGain.gain.setTargetAtTime(enabled ? this.musicVolume * 0.45 : 0, this.ctx.currentTime, 0.12);
    }
    if (enabled && !this.muted && !this.screenSilent) {
      this.startMusic();
    }
  }

  public setMasterVolume(vol: number) {
    this.masterVolume = Math.max(0, Math.min(1, vol));
    if (this.masterGain && this.ctx) {
      this.masterGain.gain.setTargetAtTime(
        this.muted || this.screenSilent ? 0 : this.masterVolume,
        this.ctx.currentTime,
        0.04
      );
    }
  }

  public setSfxVolume(vol: number) {
    this.sfxVolume = Math.max(0, Math.min(1, vol));
    if (this.sfxGain && this.ctx) {
      this.sfxGain.gain.setTargetAtTime(this.sfxVolume * 0.95, this.ctx.currentTime, 0.04);
    }
  }

  public setMusicVolume(vol: number) {
    this.musicVolume = Math.max(0, Math.min(1, vol));
    if (this.musicGain && this.ctx) {
      const target = this.musicEnabled ? this.musicVolume * 0.45 : 0;
      this.musicGain.gain.setTargetAtTime(target, this.ctx.currentTime, 0.08);
    }
  }

  public setAmbientVolume(vol: number) {
    this.ambientVolume = Math.max(0, Math.min(1, vol));
    if (this.ambientGain && this.ctx) {
      this.ambientGain.gain.setTargetAtTime(this.ambientVolume, this.ctx.currentTime, 0.08);
    }
  }

  public setSpiritMode(dead: boolean) {
    this.spiritMode = dead;
  }

  private jitter(base: number, amt = 0.08): number {
    return base * (1 + (Math.random() * 2 - 1) * amt);
  }

  private connectSfxNode(ctx: AudioContext, node: AudioNode, pan = 0) {
    if (!this.sfxGain) return;
    if (pan !== 0 && typeof ctx.createStereoPanner === 'function') {
      const panner = ctx.createStereoPanner();
      panner.pan.value = Math.max(-0.9, Math.min(0.9, pan));
      node.connect(panner);
      panner.connect(this.sfxGain);
    } else {
      node.connect(this.sfxGain);
    }
  }

  private playFilteredOsc(opts: {
    freq: number;
    endFreq?: number;
    duration: number;
    type?: OscillatorType;
    gain: number;
    delay?: number;
    attack?: number;
    filterType?: BiquadFilterType;
    cutoff: number;
    endCutoff?: number;
    q?: number;
    pan?: number;
  }) {
    const ctx = this.ensureCtx();
    if (!ctx || !this.sfxGain) return;
    const delay = opts.delay ?? 0;
    const now = ctx.currentTime + delay;
    const dur = Math.max(0.02, opts.duration);

    const osc = ctx.createOscillator();
    osc.type = opts.type ?? 'triangle';
    osc.frequency.setValueAtTime(Math.max(20, opts.freq), now);
    if (opts.endFreq && opts.endFreq !== opts.freq) {
      osc.frequency.exponentialRampToValueAtTime(Math.max(20, opts.endFreq), now + dur);
    }

    const filter = ctx.createBiquadFilter();
    filter.type = opts.filterType ?? 'lowpass';
    filter.frequency.setValueAtTime(Math.max(40, opts.cutoff), now);
    if (opts.endCutoff && opts.endCutoff !== opts.cutoff) {
      filter.frequency.exponentialRampToValueAtTime(Math.max(40, opts.endCutoff), now + dur);
    }
    filter.Q.value = opts.q ?? 0.8;

    const gain = ctx.createGain();
    const att = Math.min(opts.attack ?? 0.008, dur * 0.3);
    gain.gain.setValueAtTime(0.0001, now);
    gain.gain.linearRampToValueAtTime(opts.gain, now + att);
    gain.gain.exponentialRampToValueAtTime(0.0001, now + dur);

    osc.connect(filter);
    filter.connect(gain);
    this.connectSfxNode(ctx, gain, opts.pan ?? 0);

    osc.start(now);
    osc.stop(now + dur + 0.025);
  }

  private playNoise(
    duration: number,
    filterType: BiquadFilterType,
    freq: number,
    endFreq: number,
    gainVal: number,
    q = 1.2,
    delay = 0,
    color: 'white' | 'pink' | 'brown' = 'pink',
    attack = 0.006,
    pan = 0
  ) {
    const ctx = this.ensureCtx();
    if (!ctx || !this.sfxGain) return;
    const buf =
      color === 'brown'
        ? this.brownNoiseBuffer ?? this.noiseBuffer
        : color === 'pink'
        ? this.pinkNoiseBuffer ?? this.noiseBuffer
        : this.noiseBuffer;
    if (!buf) return;

    const now = ctx.currentTime + delay;
    const src = ctx.createBufferSource();
    src.buffer = buf;
    const maxOffset = Math.max(0, buf.duration - duration - 0.05);
    const offset = maxOffset > 0.05 ? Math.random() * maxOffset : 0;

    const filter = ctx.createBiquadFilter();
    filter.type = filterType;
    filter.frequency.setValueAtTime(Math.max(35, freq), now);
    if (endFreq !== freq) {
      filter.frequency.exponentialRampToValueAtTime(Math.max(35, endFreq), now + duration);
    }
    filter.Q.value = q;

    const gain = ctx.createGain();
    const att = Math.min(attack, duration * 0.35);
    gain.gain.setValueAtTime(0.0001, now);
    gain.gain.linearRampToValueAtTime(gainVal, now + att);
    gain.gain.exponentialRampToValueAtTime(0.0001, now + duration);

    src.connect(filter);
    filter.connect(gain);
    this.connectSfxNode(ctx, gain, pan);
    src.start(now, offset);
    src.stop(now + duration + 0.025);
  }

  // --- Combat & Movement SFX ---
  swing(heavy = false) {
    if (heavy) {
      this.playNoise(0.21, 'bandpass', this.jitter(520, 0.08), 160, 0.16, 1.15, 0, 'pink', 0.014);
      this.playNoise(0.15, 'bandpass', this.jitter(1150, 0.08), 380, 0.065, 1.5, 0.015, 'white', 0.01);
      this.playFilteredOsc({
        freq: this.jitter(155, 0.07),
        endFreq: 68,
        duration: 0.16,
        type: 'triangle',
        gain: 0.05,
        cutoff: 420,
        endCutoff: 140,
      });
    } else {
      this.playNoise(0.125, 'bandpass', this.jitter(920, 0.09), 280, 0.115, 1.35, 0, 'pink', 0.008);
      this.playNoise(0.085, 'bandpass', this.jitter(1850, 0.09), 640, 0.045, 1.6, 0.008, 'white', 0.006);
    }
  }

  hit(crit = false) {
    // Physical body/armor impact thud + leather/flesh slap
    this.playFilteredOsc({
      freq: this.jitter(crit ? 142 : 124, 0.08),
      endFreq: 38,
      duration: crit ? 0.13 : 0.095,
      type: 'sine',
      gain: crit ? 0.14 : 0.105,
      attack: 0.002,
      cutoff: 280,
      endCutoff: 90,
    });
    this.playFilteredOsc({
      freq: this.jitter(210, 0.08),
      endFreq: 76,
      duration: 0.07,
      type: 'triangle',
      gain: 0.06,
      attack: 0.002,
      cutoff: 480,
    });
    this.playNoise(0.065, 'bandpass', this.jitter(680, 0.1), 220, 0.115, 0.9, 0, 'pink', 0.002);
    if (crit) {
      // Sharp steel edge bite + resonant heavy crunch (grounded, no coin chime)
      this.playNoise(0.045, 'bandpass', 2100, 720, 0.095, 1.2, 0.004, 'white', 0.001);
      this.playFilteredOsc({
        freq: this.jitter(520, 0.06),
        endFreq: 310,
        duration: 0.12,
        type: 'triangle',
        gain: 0.055,
        delay: 0.008,
        cutoff: 1400,
        endCutoff: 480,
      });
    }
  }

  hurt() {
    this.playFilteredOsc({
      freq: this.jitter(145, 0.08),
      endFreq: 54,
      duration: 0.14,
      type: 'sawtooth',
      gain: 0.085,
      attack: 0.003,
      cutoff: 360,
      endCutoff: 130,
    });
    this.playNoise(0.09, 'lowpass', 480, 160, 0.105, 0.95, 0, 'brown', 0.003);
  }

  parry() {
    // Authentic crossed-steel blade clang with tight metallic scrape
    const f = this.jitter(790, 0.06);
    this.playNoise(0.045, 'bandpass', 2600, 980, 0.09, 1.3, 0, 'white', 0.001);
    this.playFilteredOsc({
      freq: f,
      endFreq: f * 0.98,
      duration: 0.21,
      type: 'triangle',
      gain: 0.07,
      attack: 0.002,
      cutoff: 2600,
      endCutoff: 950,
    });
    this.playFilteredOsc({
      freq: f * 1.62,
      endFreq: f * 1.59,
      duration: 0.15,
      type: 'sine',
      gain: 0.05,
      attack: 0.002,
      cutoff: 3000,
      endCutoff: 1100,
    });
    this.playFilteredOsc({
      freq: f * 2.41,
      endFreq: f * 2.36,
      duration: 0.09,
      type: 'sine',
      gain: 0.032,
      attack: 0.002,
      cutoff: 3200,
    });
  }

  dodge() {
    // Quick cloak billow + boot scuff on earth
    this.playNoise(0.13, 'bandpass', 520, 1150, 0.075, 1.0, 0, 'pink', 0.01);
    this.playNoise(0.055, 'lowpass', 420, 180, 0.055, 0.8, 0.018, 'brown', 0.004);
  }

  step(surface: FootstepSurface = 'grass') {
    if (surface === 'water') {
      this.playNoise(0.085, 'bandpass', this.jitter(740, 0.1), 360, 0.038, 1.4, 0, 'pink', 0.006);
      this.playFilteredOsc({
        freq: this.jitter(310, 0.12),
        endFreq: 520,
        duration: 0.038,
        type: 'sine',
        gain: 0.015,
        delay: 0.025,
        cutoff: 900,
      });
    } else if (surface === 'stone') {
      const f = this.jitter(290, 0.12);
      this.playFilteredOsc({
        freq: f,
        endFreq: f * 0.45,
        duration: 0.038,
        type: 'triangle',
        gain: 0.024,
        attack: 0.002,
        cutoff: 780,
      });
      this.playNoise(0.03, 'bandpass', this.jitter(1150, 0.12), 520, 0.022, 1.2, 0, 'pink', 0.002);
    } else if (surface === 'wood') {
      // Hollow wooden plank step resonance
      const f = this.jitter(165, 0.1);
      this.playFilteredOsc({
        freq: f,
        endFreq: f * 0.62,
        duration: 0.055,
        type: 'sine',
        gain: 0.032,
        attack: 0.003,
        cutoff: 420,
      });
      this.playNoise(0.032, 'lowpass', 480, 210, 0.02, 0.9, 0, 'brown', 0.002);
    } else if (surface === 'sand') {
      this.playNoise(0.065, 'bandpass', this.jitter(1450, 0.1), 880, 0.024, 0.85, 0, 'pink', 0.008);
    } else {
      // Soft grass tuft brush + heel pressure
      this.playNoise(0.055, 'lowpass', this.jitter(640, 0.12), 260, 0.024, 0.75, 0, 'pink', 0.006);
      this.playNoise(0.04, 'bandpass', this.jitter(1350, 0.14), 780, 0.012, 1.0, 0.006, 'pink', 0.005);
    }
  }

  // --- Gathering & Crafting SFX ---
  mine() {
    // Pickaxe striking rock: sharp stone crack + rock mass thud + muted pick tang + pebble scatter
    const f = this.jitter(680, 0.09);
    this.playFilteredOsc({
      freq: 145,
      endFreq: 52,
      duration: 0.095,
      type: 'sine',
      gain: 0.09,
      attack: 0.002,
      cutoff: 280,
    });
    this.playNoise(0.048, 'bandpass', 1480, 420, 0.095, 1.1, 0, 'white', 0.001);
    this.playFilteredOsc({
      freq: f,
      endFreq: f * 0.94,
      duration: 0.09,
      type: 'triangle',
      gain: 0.042,
      attack: 0.002,
      cutoff: 1600,
      endCutoff: 620,
    });
    this.playFilteredOsc({
      freq: f * 1.61,
      endFreq: f * 1.54,
      duration: 0.06,
      type: 'sine',
      gain: 0.024,
      attack: 0.002,
      cutoff: 1800,
    });
    // Tiny falling rock chips
    this.playNoise(0.03, 'bandpass', 1800, 900, 0.024, 1.6, 0.045, 'pink', 0.002);
    this.playNoise(0.025, 'bandpass', 2200, 1100, 0.018, 1.8, 0.088, 'pink', 0.002);
  }

  chop() {
    // Axe biting solid wood trunk: dense timber thump + crisp wood-fiber split
    const f = this.jitter(142, 0.09);
    this.playFilteredOsc({
      freq: f,
      endFreq: 48,
      duration: 0.11,
      type: 'sine',
      gain: 0.11,
      attack: 0.002,
      cutoff: 310,
    });
    this.playFilteredOsc({
      freq: f * 1.48,
      endFreq: 86,
      duration: 0.075,
      type: 'triangle',
      gain: 0.06,
      attack: 0.002,
      cutoff: 450,
    });
    this.playNoise(0.055, 'bandpass', this.jitter(820, 0.1), 260, 0.095, 1.1, 0, 'pink', 0.001);
    this.playNoise(0.03, 'bandpass', 1450, 620, 0.038, 1.4, 0.028, 'white', 0.002);
  }

  herb() {
    // Leafy brush + gentle stem snip
    this.playNoise(0.095, 'bandpass', this.jitter(1400, 0.1), 2100, 0.048, 1.2, 0, 'pink', 0.01);
    this.playNoise(0.025, 'bandpass', 2400, 1200, 0.032, 1.8, 0.035, 'white', 0.002);
  }

  splash(heavy = false) {
    // Real water entry: low-mid displaced splash + rising bubble plop + droplets
    const dur = heavy ? 0.28 : 0.18;
    this.playFilteredOsc({
      freq: this.jitter(heavy ? 185 : 240, 0.08),
      endFreq: heavy ? 410 : 520,
      duration: 0.065,
      type: 'sine',
      gain: heavy ? 0.075 : 0.05,
      attack: 0.003,
      cutoff: 950,
    });
    this.playNoise(dur, 'bandpass', heavy ? 780 : 1080, 290, heavy ? 0.13 : 0.085, 1.0, 0.006, 'pink', 0.006);
    this.playNoise(dur * 0.7, 'lowpass', 420, 140, heavy ? 0.08 : 0.045, 0.8, 0, 'brown', 0.005);
    // Trailing water droplets
    this.playFilteredOsc({
      freq: this.jitter(540, 0.12),
      endFreq: 920,
      duration: 0.045,
      type: 'sine',
      gain: 0.026,
      delay: 0.075,
      cutoff: 1400,
    });
    if (heavy) {
      this.playFilteredOsc({
        freq: this.jitter(440, 0.12),
        endFreq: 760,
        duration: 0.05,
        type: 'sine',
        gain: 0.024,
        delay: 0.135,
        cutoff: 1200,
      });
    }
  }

  fishCatch(rare = false) {
    this.splash(rare);
    const notes = rare ? [440, 554.37, 659.25, 880] : [392, 493.88, 587.33];
    notes.forEach((n, idx) => {
      this.playFilteredOsc({
        freq: n,
        endFreq: n * 1.005,
        duration: 0.22,
        type: 'triangle',
        gain: 0.052,
        delay: 0.05 + idx * 0.068,
        attack: 0.008,
        cutoff: 1650,
        endCutoff: 650,
      });
    });
  }

  forge() {
    const ctx = this.ensureCtx();
    if (!ctx) return;
    const b1 = this.anvilBuffers[0] ?? null;
    const b2 = this.anvilBuffers[1] ?? b1;
    this.playAnvilBuffer(b1, 0.26, this.jitter(1.0, 0.03), 0);
    this.playAnvilBuffer(b2, 0.23, this.jitter(0.98, 0.03), 0.19);
    // Subtle hot iron quench sizzle after the second strike
    this.playNoise(0.16, 'bandpass', 1850, 820, 0.034, 1.1, 0.24, 'pink', 0.02);
  }

  /**
   * Plays a pre-rendered physical-modeling blacksmith hammer-on-anvil strike
   * for the opening cinematic, bypassing screenSilent (while respecting user mute).
   */
  anvilStrike(strikeNumber: 1 | 2 | 3 = 1) {
    if (this.muted) return;
    const prevSilent = this.screenSilent;
    this.screenSilent = false;
    try {
      const ctx = this.ensureCtx();
      if (!ctx || !this.sfxGain) return;
      const idx = strikeNumber === 1 ? 0 : strikeNumber === 2 ? 1 : 2;
      const buf = this.anvilBuffers[idx] ?? null;
      const gain = strikeNumber === 3 ? 0.42 : strikeNumber === 2 ? 0.34 : 0.3;
      const rate = strikeNumber === 3 ? 1.0 : this.jitter(1.0, 0.018);
      this.playAnvilBuffer(buf, gain, rate, 0);
    } finally {
      this.screenSilent = prevSilent;
    }
  }

  smelt() {
    // Bellows air blast into hot coals + bubbling molten pour + cooled ingot clunk
    this.playNoise(0.32, 'bandpass', 240, 620, 0.105, 0.85, 0, 'brown', 0.04);
    this.playNoise(0.22, 'bandpass', 1900, 920, 0.045, 1.3, 0.09, 'pink', 0.025);
    this.playFilteredOsc({
      freq: 210,
      endFreq: 110,
      duration: 0.14,
      type: 'sine',
      gain: 0.055,
      delay: 0.21,
      cutoff: 480,
    });
  }

  bowLoose(power = false) {
    // Bowstring twang + wooden limb snap + arrow fletching air zip
    const f = this.jitter(power ? 158 : 185, 0.06);
    this.playFilteredOsc({
      freq: f,
      endFreq: f * 0.52,
      duration: power ? 0.15 : 0.11,
      type: 'triangle',
      gain: power ? 0.095 : 0.075,
      attack: 0.002,
      cutoff: 680,
      endCutoff: 210,
    });
    this.playNoise(0.035, 'bandpass', 920, 380, 0.05, 1.2, 0, 'pink', 0.002);
    this.playNoise(power ? 0.11 : 0.075, 'bandpass', 2500, 1250, 0.055, 1.4, 0.008, 'white', 0.003);
  }

  lockpick(success: boolean) {
    if (success) {
      // Pin tumbler click + heavy brass lock bolt sliding open
      this.playNoise(0.022, 'bandpass', 2400, 1400, 0.055, 1.8, 0, 'white', 0.001);
      this.playFilteredOsc({
        freq: 760,
        endFreq: 680,
        duration: 0.045,
        type: 'triangle',
        gain: 0.045,
        delay: 0.015,
        cutoff: 1800,
      });
      this.playFilteredOsc({
        freq: 280,
        endFreq: 390,
        duration: 0.08,
        type: 'triangle',
        gain: 0.06,
        delay: 0.065,
        cutoff: 920,
      });
      this.playNoise(0.04, 'bandpass', 1200, 600, 0.04, 1.3, 0.065, 'pink', 0.004);
    } else {
      // Pin slip snap + dull iron rattle
      this.playNoise(0.032, 'bandpass', 1950, 820, 0.06, 1.7, 0, 'white', 0.001);
      this.playFilteredOsc({
        freq: 290,
        endFreq: 145,
        duration: 0.075,
        type: 'triangle',
        gain: 0.05,
        delay: 0.012,
        cutoff: 680,
      });
    }
  }

  repair() {
    const ctx = this.ensureCtx();
    if (!ctx) return;
    this.playAnvilBuffer(this.anvilRivetBuffer, 0.22, this.jitter(1.0, 0.04), 0);
    this.playAnvilBuffer(this.anvilRivetBuffer, 0.19, this.jitter(1.07, 0.04), 0.1);
  }

  alchemy() {
    // Glass vial clink + effervescent liquid simmer + warm harmonic shimmer
    this.playFilteredOsc({
      freq: 1420,
      endFreq: 1380,
      duration: 0.09,
      type: 'sine',
      gain: 0.04,
      cutoff: 2600,
    });
    this.playNoise(0.16, 'bandpass', 1250, 2400, 0.04, 1.6, 0.02, 'pink', 0.015);
    const notes = [440, 554.37, 659.25, 880];
    notes.forEach((n, i) => {
      this.playFilteredOsc({
        freq: n,
        endFreq: n * 1.01,
        duration: 0.18,
        type: 'sine',
        gain: 0.042,
        delay: 0.04 + i * 0.058,
        attack: 0.01,
        cutoff: 1900,
      });
    });
  }

  // --- Magic, Economy, Quests & Spirit SFX ---
  cast() {
    const f = this.jitter(360, 0.05);
    this.playNoise(0.16, 'bandpass', 950, 2200, 0.055, 1.5, 0, 'pink', 0.012);
    this.playFilteredOsc({
      freq: f,
      endFreq: f * 1.95,
      duration: 0.21,
      type: 'sine',
      gain: 0.06,
      attack: 0.012,
      cutoff: 1850,
    });
    this.playFilteredOsc({
      freq: f * 1.498,
      endFreq: f * 2.4,
      duration: 0.19,
      type: 'triangle',
      gain: 0.036,
      delay: 0.018,
      attack: 0.012,
      cutoff: 1650,
    });
  }

  coin() {
    // Crisp metallic coin-on-coin clink pair (tight high inharmonic partials)
    const f1 = this.jitter(2180, 0.04);
    this.playFilteredOsc({
      freq: f1,
      endFreq: f1 * 0.995,
      duration: 0.075,
      type: 'sine',
      gain: 0.048,
      attack: 0.002,
      cutoff: 3600,
      pan: -0.08,
    });
    this.playFilteredOsc({
      freq: f1 * 1.42,
      endFreq: f1 * 1.41,
      duration: 0.055,
      type: 'sine',
      gain: 0.032,
      attack: 0.002,
      cutoff: 4200,
      pan: -0.08,
    });
    const f2 = f1 * 1.18;
    this.playFilteredOsc({
      freq: f2,
      endFreq: f2 * 0.996,
      duration: 0.11,
      type: 'sine',
      gain: 0.052,
      delay: 0.055,
      attack: 0.002,
      cutoff: 3800,
      pan: 0.08,
    });
    this.playFilteredOsc({
      freq: f2 * 1.41,
      endFreq: f2 * 1.4,
      duration: 0.085,
      type: 'sine',
      gain: 0.034,
      delay: 0.055,
      attack: 0.002,
      cutoff: 4200,
      pan: 0.08,
    });
  }

  equip() {
    // Leather strap pull + light buckle/metal settle
    this.playNoise(0.055, 'bandpass', 1200, 680, 0.05, 1.1, 0, 'pink', 0.004);
    this.playFilteredOsc({
      freq: 260,
      endFreq: 410,
      duration: 0.055,
      type: 'triangle',
      gain: 0.042,
      delay: 0.018,
      cutoff: 1100,
    });
  }

  click() {
    // Subtle wooden/parchment UI tap
    this.playFilteredOsc({
      freq: 520,
      endFreq: 340,
      duration: 0.032,
      type: 'triangle',
      gain: 0.036,
      attack: 0.002,
      cutoff: 1200,
    });
    this.playNoise(0.018, 'bandpass', 1600, 900, 0.016, 1.3, 0, 'pink', 0.001);
  }

  door() {
    // Solid oak latch + brief hinge creak + frame thump
    this.playNoise(0.03, 'bandpass', 1600, 750, 0.045, 1.5, 0, 'white', 0.001);
    this.playFilteredOsc({
      freq: 145,
      endFreq: 88,
      duration: 0.14,
      type: 'triangle',
      gain: 0.07,
      delay: 0.025,
      cutoff: 420,
    });
    this.playNoise(0.09, 'lowpass', 520, 210, 0.05, 0.9, 0.03, 'brown', 0.005);
  }

  heal() {
    const notes = [440, 554.37, 659.25];
    notes.forEach((n, idx) => {
      this.playFilteredOsc({
        freq: n,
        endFreq: n * 1.008,
        duration: 0.24,
        type: 'sine',
        gain: 0.046,
        delay: idx * 0.068,
        attack: 0.014,
        cutoff: 1800,
      });
    });
  }

  tame() {
    const notes = [392.0, 493.88, 587.33, 783.99, 987.77];
    notes.forEach((n, idx) => {
      this.playFilteredOsc({
        freq: n,
        endFreq: n * 1.01,
        duration: 0.24,
        type: idx % 2 === 0 ? 'sine' : 'triangle',
        gain: 0.048,
        delay: idx * 0.062,
        attack: 0.012,
        cutoff: 1750,
      });
    });
  }

  chest() {
    // Heavy iron chest unlatch clunk + short creak + warm golden reveal chord
    this.playFilteredOsc({
      freq: 145,
      endFreq: 95,
      duration: 0.11,
      type: 'triangle',
      gain: 0.065,
      cutoff: 380,
    });
    this.playNoise(0.075, 'bandpass', 950, 450, 0.045, 1.2, 0.015, 'pink', 0.004);
    const fanfare = [523.25, 659.25, 783.99, 1046.5];
    fanfare.forEach((n, idx) => {
      this.playFilteredOsc({
        freq: n,
        endFreq: n,
        duration: 0.24,
        type: 'triangle',
        gain: 0.052,
        delay: 0.08 + idx * 0.072,
        attack: 0.01,
        cutoff: 2100,
        endCutoff: 900,
      });
    });
  }

  skillUp() {
    const notes = [440, 554.37, 659.25, 880];
    notes.forEach((n, idx) => {
      this.playFilteredOsc({
        freq: n,
        endFreq: n * 1.005,
        duration: 0.22,
        type: 'triangle',
        gain: 0.052,
        delay: idx * 0.082,
        attack: 0.01,
        cutoff: 1950,
        endCutoff: 850,
      });
    });
  }

  landmark() {
    const notes = [349.23, 440, 523.25, 698.46];
    notes.forEach((n, idx) => {
      this.playFilteredOsc({
        freq: n,
        endFreq: n,
        duration: 0.32,
        type: 'triangle',
        gain: 0.052,
        delay: idx * 0.098,
        attack: 0.016,
        cutoff: 1600,
        endCutoff: 700,
      });
    });
  }

  death() {
    this.playFilteredOsc({
      freq: 196,
      endFreq: 174.61,
      duration: 0.36,
      type: 'triangle',
      gain: 0.075,
      attack: 0.015,
      cutoff: 680,
    });
    this.playFilteredOsc({
      freq: 164.81,
      endFreq: 138.59,
      duration: 0.48,
      type: 'triangle',
      gain: 0.075,
      delay: 0.22,
      attack: 0.015,
      cutoff: 560,
    });
    this.playFilteredOsc({
      freq: 130.81,
      endFreq: 98,
      duration: 0.72,
      type: 'sine',
      gain: 0.068,
      delay: 0.48,
      attack: 0.02,
      cutoff: 420,
    });
    this.playNoise(0.75, 'lowpass', 380, 130, 0.065, 0.9, 0.08, 'brown', 0.04);
  }

  resurrect() {
    const chord = [293.66, 369.99, 440, 587.33, 739.99];
    chord.forEach((n, idx) => {
      this.playFilteredOsc({
        freq: n,
        endFreq: n * 1.004,
        duration: 0.45,
        type: idx % 2 === 0 ? 'triangle' : 'sine',
        gain: 0.055,
        delay: idx * 0.085,
        attack: 0.02,
        cutoff: 1750,
      });
    });
  }

  // --- Creature & Human Vocalization Primitives ---
  private shouldThrottleVoice(key: string, minKeyGapMs: number, minGlobalGapMs = 35): boolean {
    if (this.bypassCooldown) return false;
    const now = typeof performance !== 'undefined' ? performance.now() : Date.now();
    if (now - this.lastAnyCreatureVoiceAt < minGlobalGapMs) return true;
    const lastKey = this.voiceCooldowns.get(key) ?? 0;
    if (now - lastKey < minKeyGapMs) return true;
    this.voiceCooldowns.set(key, now);
    this.lastAnyCreatureVoiceAt = now;
    if (this.voiceCooldowns.size > 96) {
      for (const [k, ts] of this.voiceCooldowns) {
        if (now - ts > 8000) this.voiceCooldowns.delete(k);
      }
    }
    return false;
  }

  /**
   * Dual-formant vocal tract synthesizer (glottal pulse + optional growl vibrato + two vocal formants + optional breath).
   * Produces organic throats, barks, roars, bleats, and human syllables instead of bare oscillators.
   */
  private playFormantVoice(opts: {
    f0: number;
    midF0?: number;
    endF0: number;
    duration: number;
    f1: number;
    endF1?: number;
    f2: number;
    endF2?: number;
    q1?: number;
    q2?: number;
    gain: number;
    delay?: number;
    attack?: number;
    type?: OscillatorType;
    vibratoRate?: number;
    vibratoDepth?: number;
    breathGain?: number;
    breathFreq?: number;
    breathEndFreq?: number;
    breathColor?: 'white' | 'pink' | 'brown';
    pan?: number;
  }) {
    const ctx = this.ensureCtx();
    if (!ctx || !this.sfxGain) return;
    const delay = opts.delay ?? 0;
    const now = ctx.currentTime + delay;
    const dur = Math.max(0.035, opts.duration);

    const osc = ctx.createOscillator();
    osc.type = opts.type ?? 'sawtooth';
    osc.frequency.setValueAtTime(Math.max(24, opts.f0), now);
    if (opts.midF0 !== undefined) {
      osc.frequency.linearRampToValueAtTime(Math.max(24, opts.midF0), now + dur * 0.42);
      osc.frequency.exponentialRampToValueAtTime(Math.max(24, opts.endF0), now + dur);
    } else if (opts.endF0 !== opts.f0) {
      osc.frequency.exponentialRampToValueAtTime(Math.max(24, opts.endF0), now + dur);
    }

    let lfo: OscillatorNode | null = null;
    if (opts.vibratoRate && opts.vibratoDepth) {
      lfo = ctx.createOscillator();
      lfo.type = 'sine';
      lfo.frequency.setValueAtTime(opts.vibratoRate, now);
      const lfoGain = ctx.createGain();
      lfoGain.gain.setValueAtTime(opts.vibratoDepth, now);
      lfo.connect(lfoGain);
      lfoGain.connect(osc.frequency);
    }

    // Formant 1 (chest / throat cavity)
    const bp1 = ctx.createBiquadFilter();
    bp1.type = 'bandpass';
    bp1.frequency.setValueAtTime(Math.max(80, opts.f1), now);
    if (opts.endF1 && opts.endF1 !== opts.f1) {
      bp1.frequency.exponentialRampToValueAtTime(Math.max(80, opts.endF1), now + dur);
    }
    bp1.Q.value = opts.q1 ?? 2.8;

    // Formant 2 (mouth / snout articulation)
    const bp2 = ctx.createBiquadFilter();
    bp2.type = 'bandpass';
    bp2.frequency.setValueAtTime(Math.max(120, opts.f2), now);
    if (opts.endF2 && opts.endF2 !== opts.f2) {
      bp2.frequency.exponentialRampToValueAtTime(Math.max(120, opts.endF2), now + dur);
    }
    bp2.Q.value = opts.q2 ?? 3.6;

    const g1 = ctx.createGain();
    g1.gain.value = 0.72;
    const g2 = ctx.createGain();
    g2.gain.value = 0.42;

    const masterEnv = ctx.createGain();
    const att = Math.min(opts.attack ?? 0.016, dur * 0.32);
    masterEnv.gain.setValueAtTime(0.0001, now);
    masterEnv.gain.linearRampToValueAtTime(opts.gain, now + att);
    masterEnv.gain.setValueAtTime(opts.gain * 0.85, Math.max(now + att + 0.004, now + dur * 0.55));
    masterEnv.gain.exponentialRampToValueAtTime(0.0001, now + dur);

    osc.connect(bp1);
    osc.connect(bp2);
    bp1.connect(g1);
    bp2.connect(g2);
    g1.connect(masterEnv);
    g2.connect(masterEnv);
    this.connectSfxNode(ctx, masterEnv, opts.pan ?? 0);

    osc.start(now);
    if (lfo) lfo.start(now);
    osc.stop(now + dur + 0.03);
    if (lfo) lfo.stop(now + dur + 0.03);

    if (opts.breathGain && opts.breathGain > 0) {
      this.playNoise(
        dur * 0.92,
        'bandpass',
        opts.breathFreq ?? opts.f2,
        opts.breathEndFreq ?? (opts.endF2 ?? opts.f2) * 0.85,
        opts.breathGain,
        1.4,
        delay,
        opts.breathColor ?? 'pink',
        Math.min(0.014, dur * 0.25),
        opts.pan ?? 0
      );
    }
  }

  /**
   * Dry resonant knock/click burst for bone clacks, chitinous crab pincers, antler clashes, or pebble taps.
   */
  private playResonantTap(
    freq: number,
    duration: number,
    gainVal: number,
    delay = 0,
    pan = 0,
    q = 4.2
  ) {
    this.playFilteredOsc({
      freq,
      endFreq: freq * 0.62,
      duration,
      type: 'triangle',
      gain: gainVal,
      delay,
      attack: 0.002,
      filterType: 'bandpass',
      cutoff: freq * 1.15,
      endCutoff: freq * 0.72,
      q,
      pan,
    });
    this.playNoise(
      Math.min(0.025, duration * 0.65),
      'bandpass',
      freq * 1.4,
      freq * 0.85,
      gainVal * 0.55,
      1.8,
      delay,
      'white',
      0.001,
      pan
    );
  }

  // --- Human & NPC Voices ---
  humanVoice(
    profile: HumanVoiceProfile,
    event: HumanVoiceEvent,
    pan = 0,
    volumeScale = 1,
    pitchBias = 1
  ) {
    const minGap = event === 'bark' ? 350 : event === 'aggro' ? 320 : 85;
    if (this.shouldThrottleVoice(`human:${profile}:${event}`, minGap)) return;
    const ctx = this.ensureCtx();
    if (!ctx) return;

    const v = Math.max(0.2, Math.min(1.2, volumeScale));
    const isRough = profile === 'bandit' || profile === 'hermit';
    const isSoft = profile === 'healer' || profile === 'scholar';
    const baseF0 =
      (profile === 'bandit'
        ? 104
        : profile === 'hermit'
        ? 112
        : profile === 'archer'
        ? 136
        : profile === 'warden'
        ? 122
        : profile === 'merchant'
        ? 132
        : profile === 'scholar'
        ? 144
        : 152) *
      pitchBias *
      this.jitter(1, 0.045);

    const f1Base = isRough ? 440 : isSoft ? 480 : 460;
    const f2Base = (isRough ? 1080 : isSoft ? 1480 : 1280) * (pitchBias > 1.1 ? 1.12 : 1);

    if (event === 'greet') {
      // Two-syllable warm human greeting inflection ("Ah, hello!" / "Hm-hmm")
      const rise = profile === 'merchant' || profile === 'healer' ? 1.16 : profile === 'bandit' ? 0.94 : 1.08;
      this.playFormantVoice({
        f0: baseF0 * 0.95,
        midF0: baseF0 * 1.06,
        endF0: baseF0 * 0.98,
        duration: 0.085,
        f1: f1Base * 0.95,
        endF1: f1Base * 1.12,
        f2: f2Base * 0.88,
        endF2: f2Base * 1.14,
        q1: 2.8,
        q2: 3.8,
        gain: 0.082 * v,
        attack: 0.014,
        vibratoRate: isRough ? 24 : 5,
        vibratoDepth: isRough ? 3.5 : 1.5,
        breathGain: 0.018 * v,
        pan,
      });
      this.playFormantVoice({
        f0: baseF0 * 1.02,
        midF0: baseF0 * rise * 1.08,
        endF0: baseF0 * (profile === 'scholar' ? 1.12 : 0.92),
        duration: 0.135,
        f1: f1Base * 1.05,
        endF1: f1Base * 0.88,
        f2: f2Base * 1.18,
        endF2: f2Base * 0.94,
        q1: 2.6,
        q2: 3.4,
        gain: 0.095 * v,
        delay: 0.095,
        attack: 0.016,
        breathGain: 0.02 * v,
        pan,
      });
    } else if (event === 'bark') {
      // Short subtle conversational murmur / throat-clear for ambient bubbles
      this.playFormantVoice({
        f0: baseF0 * 0.96,
        midF0: baseF0 * 1.05,
        endF0: baseF0 * 0.9,
        duration: 0.105,
        f1: f1Base,
        endF1: f1Base * 0.9,
        f2: f2Base * 0.92,
        endF2: f2Base * 1.06,
        gain: 0.068 * v,
        attack: 0.018,
        vibratoRate: isRough ? 28 : 4.5,
        vibratoDepth: isRough ? 4 : 1.2,
        breathGain: 0.016 * v,
        pan,
      });
    } else if (event === 'aggro') {
      // Sharp warning shout / outlaw snarl ("Hey!" / "Stand!")
      this.playFormantVoice({
        f0: baseF0 * 1.12,
        midF0: baseF0 * 1.32,
        endF0: baseF0 * 0.88,
        duration: 0.18,
        f1: f1Base * 1.25,
        endF1: f1Base * 0.95,
        f2: f2Base * 1.18,
        endF2: f2Base * 0.9,
        q1: 2.4,
        q2: 3.2,
        gain: 0.125 * v,
        attack: 0.01,
        vibratoRate: isRough ? 34 : 16,
        vibratoDepth: isRough ? 7 : 3,
        breathGain: 0.042 * v,
        breathFreq: 1650,
        breathEndFreq: 950,
        pan,
      });
    } else if (event === 'attack') {
      // Tight physical combat exertion ("Hah!" / "Hyah!")
      this.playFormantVoice({
        f0: baseF0 * 1.18,
        endF0: baseF0 * 0.78,
        duration: 0.115,
        f1: f1Base * 1.32,
        endF1: f1Base * 0.9,
        f2: f2Base * 1.1,
        endF2: f2Base * 0.82,
        gain: 0.105 * v,
        attack: 0.008,
        vibratoRate: isRough ? 32 : 12,
        vibratoDepth: isRough ? 6 : 2,
        breathGain: 0.048 * v,
        breathFreq: 1900,
        breathEndFreq: 850,
        pan,
      });
    } else if (event === 'hurt') {
      // Sudden chest recoil ("Ugh!" / "Argh!")
      this.playFormantVoice({
        f0: baseF0 * 1.14,
        endF0: baseF0 * 0.62,
        duration: 0.145,
        f1: f1Base * 1.05,
        endF1: f1Base * 0.72,
        f2: f2Base * 0.85,
        endF2: f2Base * 0.68,
        gain: 0.12 * v,
        attack: 0.005,
        vibratoRate: 30,
        vibratoDepth: 6.5,
        breathGain: 0.045 * v,
        breathFreq: 950,
        breathEndFreq: 380,
        breathColor: 'brown',
        pan,
      });
    } else {
      // 'death' — falling weary groan + breath exhale
      this.playFormantVoice({
        f0: baseF0 * 0.96,
        endF0: baseF0 * 0.48,
        duration: 0.34,
        f1: f1Base * 0.9,
        endF1: f1Base * 0.62,
        f2: f2Base * 0.8,
        endF2: f2Base * 0.56,
        gain: 0.12 * v,
        attack: 0.015,
        vibratoRate: 22,
        vibratoDepth: 5,
        breathGain: 0.045 * v,
        breathFreq: 760,
        breathEndFreq: 240,
        breathColor: 'brown',
        pan,
      });
    }
  }

  // --- Creature Audio (All 24 EnemyKind variants) ---
  creatureSound(
    kind: EnemyKind,
    event: CreatureAudioEvent,
    pan = 0,
    volumeScale = 1
  ) {
    const minGap =
      event === 'idle' ? 950 : event === 'aggro' ? 420 : event === 'attack' ? 110 : 80;
    if (this.shouldThrottleVoice(`cr:${kind}:${event}`, minGap, event === 'idle' ? 180 : 30)) {
      return;
    }
    const ctx = this.ensureCtx();
    if (!ctx) return;

    const v = Math.max(0.18, Math.min(1.25, volumeScale));

    // Route human enemy kinds to human voices + slight gear/weapon nuance
    if (kind === 'bandit' || kind === 'bandit_archer') {
      const hEvt: HumanVoiceEvent =
        event === 'idle' ? 'bark' : event;
      const prof: HumanVoiceProfile = kind === 'bandit_archer' ? 'archer' : 'bandit';
      this.humanVoice(prof, hEvt, pan, v, kind === 'bandit' ? 0.92 : 1.04);
      return;
    }

    switch (kind) {
      case 'wolf': {
        if (event === 'aggro') {
          // Low rolling snarl + sharp canine bark
          this.playFormantVoice({
            f0: this.jitter(115, 0.06),
            midF0: 145,
            endF0: 96,
            duration: 0.24,
            f1: 380,
            endF1: 460,
            f2: 920,
            endF2: 780,
            gain: 0.12 * v,
            vibratoRate: 36,
            vibratoDepth: 11,
            breathGain: 0.04 * v,
            breathFreq: 1350,
            breathEndFreq: 720,
            pan,
          });
        } else if (event === 'attack') {
          this.playFormantVoice({
            f0: this.jitter(165, 0.08),
            endF0: 92,
            duration: 0.13,
            f1: 480,
            endF1: 340,
            f2: 1220,
            endF2: 800,
            gain: 0.125 * v,
            attack: 0.006,
            vibratoRate: 40,
            vibratoDepth: 10,
            breathGain: 0.055 * v,
            breathFreq: 1700,
            breathEndFreq: 680,
            pan,
          });
        } else if (event === 'hurt') {
          this.playFormantVoice({
            f0: this.jitter(440, 0.08),
            endF0: 210,
            duration: 0.14,
            f1: 720,
            endF1: 440,
            f2: 1750,
            endF2: 1050,
            gain: 0.105 * v,
            attack: 0.005,
            pan,
          });
        } else if (event === 'death') {
          this.playFormantVoice({
            f0: 310,
            endF0: 110,
            duration: 0.38,
            f1: 580,
            endF1: 300,
            f2: 1320,
            endF2: 680,
            gain: 0.11 * v,
            vibratoRate: 18,
            vibratoDepth: 6,
            breathGain: 0.035 * v,
            pan,
          });
        } else {
          // idle: soft low timber-wolf throat rumble
          this.playFormantVoice({
            f0: this.jitter(98, 0.06),
            endF0: 84,
            duration: 0.22,
            f1: 320,
            f2: 780,
            gain: 0.065 * v,
            attack: 0.035,
            vibratoRate: 30,
            vibratoDepth: 8,
            breathGain: 0.018 * v,
            pan,
          });
        }
        break;
      }

      case 'fox': {
        if (event === 'aggro' || event === 'attack') {
          // Crisp vulpine double-yip
          this.playFormantVoice({
            f0: this.jitter(540, 0.07),
            midF0: 820,
            endF0: 460,
            duration: 0.085,
            f1: 880,
            f2: 1950,
            gain: 0.095 * v,
            attack: 0.006,
            pan,
          });
          if (event === 'aggro') {
            this.playFormantVoice({
              f0: 590,
              midF0: 890,
              endF0: 490,
              duration: 0.095,
              f1: 920,
              f2: 2050,
              gain: 0.088 * v,
              delay: 0.11,
              attack: 0.006,
              pan,
            });
          }
        } else if (event === 'hurt') {
          this.playFormantVoice({
            f0: 880,
            endF0: 430,
            duration: 0.11,
            f1: 980,
            f2: 2200,
            gain: 0.092 * v,
            attack: 0.004,
            pan,
          });
        } else if (event === 'death') {
          this.playFormantVoice({
            f0: 660,
            endF0: 250,
            duration: 0.28,
            f1: 780,
            endF1: 450,
            f2: 1650,
            endF2: 900,
            gain: 0.088 * v,
            pan,
          });
        } else {
          // idle chirp
          this.playFormantVoice({
            f0: this.jitter(510, 0.08),
            midF0: 710,
            endF0: 540,
            duration: 0.08,
            f1: 820,
            f2: 1800,
            gain: 0.058 * v,
            attack: 0.01,
            pan,
          });
        }
        break;
      }

      case 'hare': {
        if (event === 'hurt' || event === 'death') {
          // Sharp high startled squeal
          this.playFormantVoice({
            f0: event === 'death' ? 1120 : 1280,
            endF0: event === 'death' ? 460 : 760,
            duration: event === 'death' ? 0.22 : 0.1,
            f1: 1200,
            f2: 2600,
            gain: 0.078 * v,
            attack: 0.004,
            type: 'triangle',
            pan,
          });
        } else {
          // Quick ground thump + soft nose sniff/squeak
          this.playFilteredOsc({
            freq: 135,
            endFreq: 52,
            duration: 0.055,
            type: 'sine',
            gain: 0.068 * v,
            attack: 0.002,
            cutoff: 280,
            pan,
          });
          this.playNoise(0.04, 'bandpass', 1900, 1200, 0.032 * v, 1.5, 0.02, 'pink', 0.004, pan);
          if (event === 'aggro' || event === 'attack') {
            this.playFormantVoice({
              f0: 980,
              endF0: 1260,
              duration: 0.06,
              f1: 1150,
              f2: 2400,
              gain: 0.048 * v,
              delay: 0.01,
              type: 'triangle',
              pan,
            });
          }
        }
        break;
      }

      case 'seabird': {
        if (event === 'aggro' || event === 'idle') {
          const g = event === 'idle' ? 0.062 * v : 0.092 * v;
          // Coastal gull nasal squawk
          this.playFormantVoice({
            f0: this.jitter(1150, 0.08),
            midF0: 1580,
            endF0: 940,
            duration: 0.16,
            f1: 1250,
            f2: 2350,
            q1: 3.4,
            q2: 4.0,
            gain: g,
            attack: 0.012,
            vibratoRate: 38,
            vibratoDepth: 22,
            breathGain: 0.032 * v,
            breathFreq: 2100,
            pan,
          });
        } else if (event === 'attack') {
          // Sharp swoop wing-flap + beak screech
          this.playNoise(0.11, 'bandpass', 620, 1400, 0.068 * v, 1.0, 0, 'pink', 0.008, pan);
          this.playFormantVoice({
            f0: 1480,
            endF0: 980,
            duration: 0.11,
            f1: 1400,
            f2: 2600,
            gain: 0.095 * v,
            attack: 0.005,
            vibratoRate: 44,
            vibratoDepth: 24,
            pan,
          });
        } else if (event === 'hurt') {
          this.playFormantVoice({
            f0: 1620,
            endF0: 840,
            duration: 0.12,
            f1: 1400,
            f2: 2500,
            gain: 0.095 * v,
            attack: 0.004,
            pan,
          });
        } else {
          this.playFormantVoice({
            f0: 1320,
            endF0: 540,
            duration: 0.28,
            f1: 1100,
            endF1: 680,
            f2: 2100,
            endF2: 1200,
            gain: 0.088 * v,
            breathGain: 0.035 * v,
            pan,
          });
        }
        break;
      }

      case 'moss_turtle': {
        if (event === 'aggro' || event === 'idle') {
          // Damp low reptile hiss + mossy shell knock
          this.playNoise(0.18, 'bandpass', 1200, 620, (event === 'idle' ? 0.042 : 0.072) * v, 1.5, 0, 'pink', 0.018, pan);
          this.playResonantTap(210, 0.07, 0.055 * v, 0.02, pan, 3.0);
        } else if (event === 'attack') {
          // Heavy snapping jaw clack + low hiss
          this.playResonantTap(360, 0.055, 0.085 * v, 0, pan, 3.6);
          this.playNoise(0.12, 'bandpass', 1450, 520, 0.07 * v, 1.4, 0.01, 'pink', 0.004, pan);
        } else if (event === 'hurt') {
          // Hard hollow rock-like shell knock
          this.playResonantTap(290, 0.08, 0.095 * v, 0, pan, 4.5);
          this.playResonantTap(430, 0.06, 0.05 * v, 0.008, pan, 4.0);
        } else {
          // Heavy air-exhale hiss + shell thump
          this.playNoise(0.32, 'lowpass', 980, 260, 0.085 * v, 1.1, 0, 'brown', 0.01, pan);
          this.playFilteredOsc({ freq: 115, endFreq: 48, duration: 0.14, type: 'sine', gain: 0.08 * v, delay: 0.08, cutoff: 260, pan });
        }
        break;
      }

      case 'stag': {
        if (event === 'aggro') {
          // Nasal deer snort + proud woodland bugle
          this.playNoise(0.08, 'bandpass', 950, 1650, 0.065 * v, 1.4, 0, 'pink', 0.006, pan);
          this.playFormantVoice({
            f0: this.jitter(195, 0.06),
            midF0: 320,
            endF0: 170,
            duration: 0.28,
            f1: 520,
            f2: 1380,
            gain: 0.105 * v,
            delay: 0.04,
            attack: 0.024,
            breathGain: 0.025 * v,
            pan,
          });
        } else if (event === 'attack') {
          // Antler clash + heavy hoof stomp
          this.playFilteredOsc({ freq: 110, endFreq: 44, duration: 0.09, type: 'sine', gain: 0.095 * v, cutoff: 240, pan });
          this.playResonantTap(680, 0.05, 0.065 * v, 0.01, pan, 4.5);
          this.playResonantTap(890, 0.045, 0.045 * v, 0.032, pan, 4.5);
        } else if (event === 'hurt') {
          this.playFormantVoice({
            f0: 330,
            endF0: 165,
            duration: 0.16,
            f1: 620,
            f2: 1450,
            gain: 0.095 * v,
            attack: 0.006,
            pan,
          });
        } else if (event === 'death') {
          this.playFormantVoice({
            f0: 250,
            endF0: 88,
            duration: 0.36,
            f1: 480,
            endF1: 280,
            f2: 1180,
            endF2: 650,
            gain: 0.105 * v,
            breathGain: 0.03 * v,
            pan,
          });
        } else {
          // idle gentle snort
          this.playNoise(0.075, 'bandpass', 780, 1280, 0.042 * v, 1.3, 0, 'pink', 0.01, pan);
        }
        break;
      }

      case 'boar': {
        if (event === 'aggro' || event === 'idle') {
          // Choppy coarse boar grunts
          const count = event === 'aggro' ? 2 : 1;
          for (let i = 0; i < count; i++) {
            this.playFormantVoice({
              f0: this.jitter(92, 0.08),
              midF0: 128,
              endF0: 82,
              duration: 0.11,
              f1: 350,
              f2: 880,
              gain: (event === 'idle' ? 0.068 : 0.11) * v,
              delay: i * 0.13,
              attack: 0.01,
              vibratoRate: 38,
              vibratoDepth: 12,
              breathGain: 0.038 * v,
              breathFreq: 680,
              breathColor: 'brown',
              pan,
            });
          }
        } else if (event === 'attack') {
          // Rising tusk charge squeal-grunt
          this.playFormantVoice({
            f0: 118,
            midF0: 245,
            endF0: 145,
            duration: 0.17,
            f1: 460,
            endF1: 680,
            f2: 1150,
            endF2: 1480,
            gain: 0.115 * v,
            vibratoRate: 42,
            vibratoDepth: 14,
            breathGain: 0.042 * v,
            pan,
          });
        } else if (event === 'hurt') {
          this.playFormantVoice({
            f0: 360,
            midF0: 460,
            endF0: 195,
            duration: 0.15,
            f1: 720,
            f2: 1650,
            gain: 0.11 * v,
            vibratoRate: 34,
            vibratoDepth: 12,
            pan,
          });
        } else {
          this.playFormantVoice({
            f0: 260,
            endF0: 76,
            duration: 0.34,
            f1: 520,
            endF1: 260,
            f2: 1220,
            endF2: 580,
            gain: 0.11 * v,
            vibratoRate: 26,
            vibratoDepth: 9,
            breathGain: 0.04 * v,
            pan,
          });
        }
        break;
      }

      case 'crab': {
        if (event === 'aggro' || event === 'idle') {
          // Chitinous pincer click-clack trio
          const taps = event === 'idle' ? [1280, 1520] : [1320, 1680, 1190];
          taps.forEach((f, i) =>
            this.playResonantTap(this.jitter(f, 0.08), 0.036, (event === 'idle' ? 0.045 : 0.072) * v, i * 0.055, pan, 4.8)
          );
        } else if (event === 'attack') {
          // Heavy double claw snap
          this.playResonantTap(980, 0.045, 0.092 * v, 0, pan, 5.2);
          this.playResonantTap(1480, 0.038, 0.08 * v, 0.028, pan, 5.2);
        } else if (event === 'hurt') {
          // Shell crack
          this.playResonantTap(740, 0.055, 0.09 * v, 0, pan, 3.8);
          this.playNoise(0.04, 'bandpass', 2200, 950, 0.06 * v, 1.4, 0, 'white', 0.001, pan);
        } else {
          // Clattering shell collapse + wet bubble
          [1100, 820, 1340, 620].forEach((f, i) =>
            this.playResonantTap(f, 0.045, 0.068 * v, i * 0.048, pan, 4.0)
          );
          this.playFilteredOsc({ freq: 260, endFreq: 540, duration: 0.09, type: 'sine', gain: 0.04 * v, delay: 0.12, cutoff: 950, pan });
        }
        break;
      }

      case 'ram': {
        if (event === 'aggro' || event === 'idle') {
          // Nasal bighorn bleat
          this.playFormantVoice({
            f0: this.jitter(158, 0.06),
            midF0: 174,
            endF0: 142,
            duration: event === 'idle' ? 0.16 : 0.24,
            f1: 540,
            f2: 1420,
            gain: (event === 'idle' ? 0.065 : 0.1) * v,
            vibratoRate: 24,
            vibratoDepth: 9,
            pan,
          });
        } else if (event === 'attack') {
          // Massive skull/horn headbutt crack + heavy thump
          this.playFilteredOsc({ freq: 135, endFreq: 42, duration: 0.12, type: 'sine', gain: 0.12 * v, attack: 0.002, cutoff: 260, pan });
          this.playResonantTap(460, 0.055, 0.09 * v, 0, pan, 4.2);
          this.playFormantVoice({ f0: 185, endF0: 120, duration: 0.11, f1: 520, f2: 1280, gain: 0.075 * v, delay: 0.015, pan });
        } else if (event === 'hurt') {
          this.playFormantVoice({ f0: 265, endF0: 155, duration: 0.14, f1: 600, f2: 1520, gain: 0.095 * v, vibratoRate: 26, vibratoDepth: 10, pan });
        } else {
          this.playFormantVoice({ f0: 205, endF0: 78, duration: 0.3, f1: 480, endF1: 280, f2: 1200, endF2: 650, gain: 0.098 * v, vibratoRate: 20, vibratoDepth: 7, pan });
        }
        break;
      }

      case 'golem': {
        if (event === 'aggro' || event === 'idle') {
          // Grinding granite slab rumble
          this.playFilteredOsc({
            freq: this.jitter(64, 0.08),
            endFreq: 46,
            duration: event === 'idle' ? 0.24 : 0.34,
            type: 'triangle',
            gain: (event === 'idle' ? 0.075 : 0.12) * v,
            attack: 0.03,
            cutoff: 220,
            pan,
          });
          this.playNoise(0.24, 'bandpass', 420, 220, (event === 'idle' ? 0.05 : 0.09) * v, 1.3, 0.02, 'brown', 0.02, pan);
        } else if (event === 'attack') {
          // Boulder slam impact
          this.playFilteredOsc({ freq: 92, endFreq: 32, duration: 0.18, type: 'sine', gain: 0.145 * v, attack: 0.002, cutoff: 190, pan });
          this.playNoise(0.14, 'lowpass', 620, 140, 0.12 * v, 0.9, 0, 'brown', 0.003, pan);
        } else if (event === 'hurt') {
          // Chiseled stone crunch
          this.playResonantTap(320, 0.06, 0.085 * v, 0, pan, 3.2);
          this.playNoise(0.08, 'bandpass', 1100, 420, 0.078 * v, 1.1, 0.01, 'pink', 0.002, pan);
        } else {
          // Cascading boulder collapse
          this.playFilteredOsc({ freq: 88, endFreq: 28, duration: 0.42, type: 'sine', gain: 0.14 * v, cutoff: 200, pan });
          [380, 260, 190].forEach((f, i) =>
            this.playResonantTap(f, 0.075, 0.075 * v, 0.04 + i * 0.085, pan, 2.8)
          );
          this.playNoise(0.38, 'lowpass', 540, 130, 0.1 * v, 0.9, 0.02, 'brown', 0.01, pan);
        }
        break;
      }

      case 'skeleton': {
        if (event === 'aggro' || event === 'idle') {
          // Dry hollow calcium bone rattle
          const freqs = event === 'idle' ? [1180, 1490] : [1120, 1540, 960, 1360];
          freqs.forEach((f, i) =>
            this.playResonantTap(this.jitter(f, 0.07), 0.038, (event === 'idle' ? 0.045 : 0.075) * v, i * 0.048, pan, 5.4)
          );
        } else if (event === 'attack') {
          // Sharp rib/jaw snap + bone rattle
          this.playResonantTap(1420, 0.04, 0.085 * v, 0, pan, 5.2);
          this.playResonantTap(980, 0.045, 0.072 * v, 0.035, pan, 4.8);
          this.playNoise(0.07, 'bandpass', 1800, 720, 0.048 * v, 1.4, 0, 'white', 0.002, pan);
        } else if (event === 'hurt') {
          this.playResonantTap(860, 0.055, 0.095 * v, 0, pan, 4.6);
          this.playResonantTap(1320, 0.04, 0.065 * v, 0.018, pan, 5.0);
        } else {
          // Full scattered pile-of-bones collapse
          [1360, 980, 1580, 790, 1210, 640].forEach((f, i) =>
            this.playResonantTap(f, 0.05, 0.075 * v, i * 0.052, pan, 5.0)
          );
        }
        break;
      }

      case 'lich_lord': {
        if (event === 'aggro') {
          // Cavernous undead voice + icy crypt wind
          this.playFormantVoice({
            f0: 72,
            midF0: 88,
            endF0: 56,
            duration: 0.44,
            f1: 310,
            endF1: 220,
            f2: 780,
            endF2: 520,
            gain: 0.13 * v,
            attack: 0.04,
            vibratoRate: 14,
            vibratoDepth: 4,
            breathGain: 0.065 * v,
            breathFreq: 1400,
            breathEndFreq: 480,
            pan,
          });
        } else if (event === 'attack') {
          // Necromantic curse snap + dark sub-pulse
          this.playNoise(0.19, 'bandpass', 1950, 680, 0.085 * v, 1.8, 0, 'pink', 0.006, pan);
          this.playFormantVoice({
            f0: 112,
            endF0: 62,
            duration: 0.24,
            f1: 420,
            endF1: 240,
            f2: 1120,
            endF2: 640,
            gain: 0.115 * v,
            vibratoRate: 24,
            vibratoDepth: 8,
            pan,
          });
        } else if (event === 'hurt') {
          this.playFormantVoice({
            f0: 240,
            endF0: 98,
            duration: 0.2,
            f1: 620,
            endF1: 340,
            f2: 1580,
            endF2: 820,
            gain: 0.11 * v,
            vibratoRate: 28,
            vibratoDepth: 10,
            breathGain: 0.045 * v,
            pan,
          });
        } else if (event === 'death') {
          // Prolonged dissolving spectral collapse
          this.playFormantVoice({
            f0: 190,
            endF0: 44,
            duration: 0.62,
            f1: 520,
            endF1: 180,
            f2: 1320,
            endF2: 380,
            gain: 0.135 * v,
            vibratoRate: 18,
            vibratoDepth: 8,
            breathGain: 0.075 * v,
            breathFreq: 1600,
            breathEndFreq: 260,
            pan,
          });
        } else {
          // idle crypt whisper
          this.playNoise(0.28, 'bandpass', 880, 420, 0.042 * v, 1.9, 0, 'pink', 0.04, pan);
          this.playFormantVoice({ f0: 68, endF0: 58, duration: 0.28, f1: 290, f2: 720, gain: 0.055 * v, attack: 0.05, pan });
        }
        break;
      }

      case 'lumimoth': {
        // Soft papery wing-flutters + delicate luminous dust chime
        const flutterCount = event === 'idle' ? 2 : 3;
        for (let i = 0; i < flutterCount; i++) {
          this.playNoise(
            0.045,
            'bandpass',
            this.jitter(1250, 0.12),
            850,
            (event === 'idle' ? 0.03 : 0.048) * v,
            1.3,
            i * 0.055,
            'pink',
            0.008,
            pan
          );
        }
        if (event === 'hurt' || event === 'death') {
          this.playFilteredOsc({
            freq: event === 'death' ? 780 : 940,
            endFreq: event === 'death' ? 390 : 620,
            duration: event === 'death' ? 0.28 : 0.12,
            type: 'sine',
            gain: 0.055 * v,
            cutoff: 1800,
            pan,
          });
        } else {
          this.playFilteredOsc({
            freq: this.jitter(event === 'attack' ? 880 : 740, 0.06),
            endFreq: event === 'attack' ? 1120 : 790,
            duration: 0.16,
            type: 'sine',
            gain: (event === 'idle' ? 0.028 : 0.045) * v,
            delay: 0.02,
            cutoff: 1900,
            pan,
          });
        }
        break;
      }

      case 'star_fawn': {
        // Gentle celestial fawn bleat + soft astral bell harmonic
        const dur = event === 'death' ? 0.34 : event === 'idle' ? 0.14 : 0.2;
        this.playFormantVoice({
          f0: event === 'hurt' ? 740 : event === 'death' ? 620 : this.jitter(520, 0.06),
          midF0: event === 'idle' ? 610 : event === 'attack' ? 710 : undefined,
          endF0: event === 'death' ? 310 : event === 'hurt' ? 420 : 540,
          duration: dur,
          f1: 780,
          f2: 1880,
          gain: (event === 'idle' ? 0.052 : 0.078) * v,
          type: 'triangle',
          attack: 0.015,
          pan,
        });
        this.playFilteredOsc({
          freq: event === 'attack' ? 1174.66 : 987.77,
          endFreq: event === 'death' ? 659.25 : 1046.5,
          duration: dur + 0.08,
          type: 'sine',
          gain: (event === 'idle' ? 0.024 : 0.038) * v,
          delay: 0.015,
          cutoff: 2400,
          pan,
        });
        break;
      }

      case 'jelly_wisp': {
        // Bubbly aqueous wobble + damp membrane hum
        const pops = event === 'death' ? [520, 420, 310, 220] : event === 'attack' ? [340, 620] : [290, 440];
        pops.forEach((f, i) => {
          this.playFilteredOsc({
            freq: this.jitter(f, 0.1),
            endFreq: event === 'death' ? f * 0.65 : f * 1.48,
            duration: 0.075,
            type: 'sine',
            gain: (event === 'idle' ? 0.036 : 0.062) * v,
            delay: i * 0.055,
            cutoff: 1300,
            pan,
          });
        });
        if (event === 'attack') {
          this.playNoise(0.11, 'bandpass', 1500, 620, 0.055 * v, 1.6, 0.01, 'pink', 0.005, pan);
        } else if (event === 'hurt') {
          this.playNoise(0.08, 'bandpass', 880, 340, 0.065 * v, 1.4, 0, 'pink', 0.003, pan);
        }
        break;
      }

      case 'lantern_wisp': {
        // Warm hearth flame crackle + delicate glass-lantern ping
        this.playNoise(
          event === 'attack' ? 0.18 : 0.12,
          'bandpass',
          event === 'attack' ? 1400 : 1850,
          920,
          (event === 'idle' ? 0.032 : 0.065) * v,
          1.4,
          0,
          'pink',
          0.01,
          pan
        );
        const ping = event === 'death' ? 680 : event === 'hurt' ? 920 : 1240;
        this.playFilteredOsc({
          freq: this.jitter(ping, 0.05),
          endFreq: event === 'death' ? 380 : ping * 1.03,
          duration: event === 'death' ? 0.28 : 0.16,
          type: 'sine',
          gain: (event === 'idle' ? 0.03 : 0.052) * v,
          attack: 0.006,
          cutoff: 2400,
          pan,
        });
        break;
      }

      case 'crystal_fox': {
        // Vulpine yip + crystalline frost chime tail
        const yipFreq = event === 'hurt' ? 940 : event === 'death' ? 680 : 610;
        this.playFormantVoice({
          f0: this.jitter(yipFreq, 0.06),
          midF0: event === 'death' ? undefined : yipFreq * 1.38,
          endF0: event === 'death' ? 270 : yipFreq * 0.82,
          duration: event === 'death' ? 0.26 : 0.095,
          f1: 920,
          f2: 2050,
          gain: (event === 'idle' ? 0.052 : 0.085) * v,
          attack: 0.006,
          pan,
        });
        // Quartz shimmer
        const chime = event === 'attack' ? 1760 : 1567.98;
        this.playFilteredOsc({
          freq: chime,
          endFreq: event === 'death' ? 987 : chime * 1.01,
          duration: event === 'death' ? 0.3 : 0.18,
          type: 'sine',
          gain: (event === 'idle' ? 0.025 : 0.044) * v,
          delay: 0.02,
          cutoff: 3200,
          pan,
        });
        break;
      }

      case 'tide_drake': {
        if (event === 'aggro' || event === 'attack') {
          // Aquatic reptilian throat roar + crashing surf spray
          this.playFormantVoice({
            f0: this.jitter(118, 0.07),
            midF0: 162,
            endF0: 86,
            duration: event === 'attack' ? 0.24 : 0.3,
            f1: 380,
            endF1: 520,
            f2: 960,
            endF2: 680,
            gain: 0.115 * v,
            vibratoRate: 28,
            vibratoDepth: 9,
            breathGain: 0.065 * v,
            breathFreq: 1350,
            breathEndFreq: 420,
            pan,
          });
        } else if (event === 'hurt') {
          this.playFormantVoice({ f0: 290, endF0: 135, duration: 0.14, f1: 620, f2: 1480, gain: 0.1 * v, breathGain: 0.04 * v, pan });
        } else if (event === 'death') {
          this.playFormantVoice({ f0: 210, endF0: 66, duration: 0.42, f1: 420, endF1: 220, f2: 920, endF2: 440, gain: 0.115 * v, breathGain: 0.055 * v, pan });
        } else {
          this.playNoise(0.18, 'bandpass', 960, 420, 0.048 * v, 1.3, 0, 'pink', 0.015, pan);
          this.playFormantVoice({ f0: 108, endF0: 92, duration: 0.18, f1: 340, f2: 820, gain: 0.052 * v, vibratoRate: 22, vibratoDepth: 5, pan });
        }
        break;
      }

      case 'ember_salamander': {
        // Lizard hiss + hot coal snap-crackle
        this.playNoise(
          event === 'attack' ? 0.2 : 0.14,
          'bandpass',
          event === 'attack' ? 2100 : 1750,
          760,
          (event === 'idle' ? 0.042 : 0.088) * v,
          1.4,
          0,
          'pink',
          0.008,
          pan
        );
        if (event === 'attack' || event === 'aggro') {
          this.playResonantTap(1650, 0.03, 0.052 * v, 0.02, pan, 3.2);
          this.playFormantVoice({ f0: 210, endF0: 130, duration: 0.14, f1: 580, f2: 1450, gain: 0.075 * v, vibratoRate: 36, vibratoDepth: 10, pan });
        } else if (event === 'hurt') {
          this.playFormantVoice({ f0: 420, endF0: 190, duration: 0.12, f1: 720, f2: 1680, gain: 0.088 * v, pan });
        } else if (event === 'death') {
          // Steam quench + fading hiss
          this.playNoise(0.32, 'bandpass', 2400, 680, 0.095 * v, 1.1, 0, 'white', 0.01, pan);
          this.playFormantVoice({ f0: 280, endF0: 95, duration: 0.25, f1: 480, f2: 1050, gain: 0.075 * v, pan });
        }
        break;
      }

      case 'thorn_sprite': {
        // Brittle bramble twig rustle + tiny wicked reedy cackle
        this.playNoise(0.08, 'bandpass', 2100, 1100, (event === 'idle' ? 0.03 : 0.055) * v, 1.4, 0, 'white', 0.004, pan);
        if (event === 'aggro' || event === 'idle') {
          this.playFormantVoice({
            f0: this.jitter(590, 0.08),
            midF0: 760,
            endF0: 520,
            duration: 0.095,
            f1: 880,
            f2: 2150,
            gain: (event === 'idle' ? 0.048 : 0.082) * v,
            vibratoRate: 42,
            vibratoDepth: 18,
            pan,
          });
        } else if (event === 'attack') {
          // Briar whip-crack + chitter
          this.playNoise(0.055, 'bandpass', 2800, 1200, 0.078 * v, 1.6, 0, 'white', 0.001, pan);
          this.playFormantVoice({ f0: 680, endF0: 460, duration: 0.09, f1: 920, f2: 2250, gain: 0.08 * v, delay: 0.015, pan });
        } else if (event === 'hurt') {
          this.playFormantVoice({ f0: 920, endF0: 440, duration: 0.11, f1: 1050, f2: 2400, gain: 0.088 * v, pan });
        } else {
          this.playFormantVoice({ f0: 720, endF0: 240, duration: 0.25, f1: 820, endF1: 440, f2: 1950, endF2: 900, gain: 0.082 * v, pan });
        }
        break;
      }

      case 'ash_wyvern': {
        if (event === 'aggro' || event === 'attack') {
          // Leathery wingbeat + tearing draconic wyvern roar/shriek
          this.playNoise(0.16, 'lowpass', 480, 160, 0.095 * v, 0.9, 0, 'brown', 0.015, pan);
          this.playFormantVoice({
            f0: event === 'attack' ? 168 : 132,
            midF0: event === 'attack' ? 235 : 185,
            endF0: 92,
            duration: event === 'attack' ? 0.34 : 0.4,
            f1: 520,
            endF1: 340,
            f2: 1380,
            endF2: 860,
            gain: 0.14 * v,
            delay: 0.02,
            vibratoRate: 30,
            vibratoDepth: 12,
            breathGain: 0.078 * v,
            breathFreq: 1850,
            breathEndFreq: 640,
            pan,
          });
        } else if (event === 'hurt') {
          this.playFormantVoice({ f0: 295, endF0: 132, duration: 0.2, f1: 680, f2: 1620, gain: 0.125 * v, vibratoRate: 32, vibratoDepth: 11, breathGain: 0.05 * v, pan });
        } else if (event === 'death') {
          this.playFormantVoice({ f0: 245, endF0: 54, duration: 0.56, f1: 540, endF1: 220, f2: 1320, endF2: 460, gain: 0.14 * v, vibratoRate: 22, vibratoDepth: 9, breathGain: 0.07 * v, pan });
          this.playFilteredOsc({ freq: 86, endFreq: 34, duration: 0.22, type: 'sine', gain: 0.12 * v, delay: 0.28, cutoff: 190, pan });
        } else {
          // idle wing-gust + low drake rumble
          this.playNoise(0.15, 'lowpass', 420, 180, 0.062 * v, 0.9, 0, 'brown', 0.02, pan);
          this.playFormantVoice({ f0: 98, endF0: 82, duration: 0.22, f1: 340, f2: 840, gain: 0.065 * v, vibratoRate: 24, vibratoDepth: 6, pan });
        }
        break;
      }

      case 'gloom_stalker': {
        if (event === 'aggro' || event === 'idle') {
          // Sinister chittering clicks + shadow hiss
          [1650, 2050, 1480].forEach((f, i) =>
            this.playResonantTap(f, 0.028, (event === 'idle' ? 0.036 : 0.058) * v, i * 0.042, pan, 4.5)
          );
          this.playNoise(0.18, 'bandpass', 1750, 620, (event === 'idle' ? 0.038 : 0.068) * v, 1.8, 0.02, 'pink', 0.012, pan);
        } else if (event === 'attack') {
          // Razor shadow screech + slash wind
          this.playNoise(0.12, 'bandpass', 2500, 820, 0.088 * v, 1.4, 0, 'white', 0.004, pan);
          this.playFormantVoice({ f0: 440, midF0: 660, endF0: 260, duration: 0.17, f1: 860, f2: 2050, gain: 0.105 * v, vibratoRate: 44, vibratoDepth: 16, pan });
        } else if (event === 'hurt') {
          this.playFormantVoice({ f0: 680, endF0: 280, duration: 0.14, f1: 920, f2: 2100, gain: 0.1 * v, vibratoRate: 40, vibratoDepth: 14, pan });
        } else {
          this.playFormantVoice({ f0: 480, endF0: 110, duration: 0.36, f1: 680, endF1: 240, f2: 1620, endF2: 520, gain: 0.105 * v, breathGain: 0.06 * v, breathFreq: 1900, breathEndFreq: 420, pan });
        }
        break;
      }
    }
  }

  // --- Light Fantasyesque Background Music ("Breeze Over Valenford") ---
  private playMusicPluck(freq: number, duration: number, vol = 0.075) {
    const ctx = this.ensureCtx();
    if (!ctx || !this.musicGain || !this.musicEnabled || this.muted) return;
    const now = ctx.currentTime;

    const osc = ctx.createOscillator();
    const filter = ctx.createBiquadFilter();
    const gain = ctx.createGain();

    osc.type = 'triangle';
    osc.frequency.setValueAtTime(freq, now);

    filter.type = 'lowpass';
    filter.frequency.setValueAtTime(this.spiritMode ? 900 : 1950, now);
    filter.frequency.exponentialRampToValueAtTime(340, now + duration);

    gain.gain.setValueAtTime(0.0001, now);
    gain.gain.linearRampToValueAtTime(vol, now + 0.012);
    gain.gain.exponentialRampToValueAtTime(0.0001, now + duration);

    osc.connect(filter);
    filter.connect(gain);
    gain.connect(this.musicGain);
    osc.start(now);
    osc.stop(now + duration + 0.04);
  }

  private playMusicFlute(freq: number, duration: number, vol = 0.048) {
    const ctx = this.ensureCtx();
    if (!ctx || !this.musicGain || !this.musicEnabled || this.muted) return;
    const now = ctx.currentTime;

    const osc = ctx.createOscillator();
    const lfo = ctx.createOscillator();
    const lfoGain = ctx.createGain();
    const filter = ctx.createBiquadFilter();
    const gain = ctx.createGain();

    osc.type = 'sine';
    osc.frequency.setValueAtTime(freq, now);

    // Subtle medieval flute vibrato
    lfo.type = 'sine';
    lfo.frequency.value = 5.2;
    lfoGain.gain.value = 2.2;
    lfo.connect(lfoGain);
    lfoGain.connect(osc.frequency);

    filter.type = 'lowpass';
    filter.frequency.value = this.spiritMode ? 850 : 1800;

    gain.gain.setValueAtTime(0.0001, now);
    gain.gain.linearRampToValueAtTime(vol, now + 0.08);
    gain.gain.setValueAtTime(vol * 0.85, Math.max(now + 0.09, now + duration - 0.12));
    gain.gain.exponentialRampToValueAtTime(0.0001, now + duration);

    osc.connect(filter);
    filter.connect(gain);
    gain.connect(this.musicGain);

    lfo.start(now);
    osc.start(now);
    lfo.stop(now + duration + 0.04);
    osc.stop(now + duration + 0.04);
  }

  startMusic() {
    if (this.screenSilent || this.musicPlaying) return;
    const ctx = this.ensureCtx();
    if (!ctx) return;
    this.musicPlaying = true;

    // 8-bar D-Dorian pastoral lute + flute progression (8 eighth-note steps per bar = 64 steps)
    // Frequencies in Hz
    const D3 = 146.83, F3 = 174.61, G3 = 196.0, A3 = 220.0, Bb3 = 233.08, C4 = 261.63;
    const D4 = 293.66, E4 = 329.63, F4 = 349.23, G4 = 392.0, A4 = 440.0, Bb4 = 466.16, C5 = 523.25;
    const D5 = 587.33, E5 = 659.25, F5 = 698.46, G5 = 783.99, A5 = 880.0;

    // Lute arpeggio pattern per bar (8 steps each, null = rest/sustain)
    const luteBars: (number | null)[][] = [
      [D3, A3, D4, F4, A4, F4, D4, A3],       // Dm
      [C4, G3, C4, E4, G4, E4, C4, G3],       // C
      [Bb3, F3, Bb3, D4, F4, D4, Bb3, F3],    // Bb
      [A3, E4, A4, C4, E4, A4, E4, null],     // Am7
      [F3, C4, F4, A4, C5, A4, F4, C4],       // F
      [C4, G3, C4, E4, G4, E4, C4, G3],       // C
      [G3, D4, G4, Bb4, D5, Bb4, G4, D4],     // Gm
      [A3, E4, A4, D4, E4, A3, null, null],   // Asus4 -> A
    ];

    // Gentle airy flute melody across the 64 steps (sparse & lyrical)
    const melody: Record<number, { freq: number; beats: number }> = {
      0: { freq: A4, beats: 3 },
      4: { freq: F4, beats: 2 },
      6: { freq: G4, beats: 2 },
      8: { freq: E4, beats: 4 },
      14: { freq: G4, beats: 2 },
      16: { freq: F4, beats: 3 },
      20: { freq: D4, beats: 3 },
      24: { freq: E4, beats: 4 },
      32: { freq: C5, beats: 3 },
      36: { freq: A4, beats: 2 },
      38: { freq: Bb4, beats: 2 },
      40: { freq: G4, beats: 4 },
      46: { freq: A4, beats: 2 },
      48: { freq: Bb4, beats: 3 },
      52: { freq: G4, beats: 3 },
      56: { freq: A4, beats: 5 },
      // Alternate upper-octave variation on repeat handled dynamically
    };

    const melodyAlt: Record<number, { freq: number; beats: number }> = {
      0: { freq: D5, beats: 3 },
      4: { freq: C5, beats: 2 },
      6: { freq: A4, beats: 2 },
      8: { freq: G4, beats: 4 },
      14: { freq: E4, beats: 2 },
      16: { freq: F4, beats: 3 },
      20: { freq: G4, beats: 3 },
      24: { freq: E4, beats: 4 },
      32: { freq: F5, beats: 3 },
      36: { freq: E5, beats: 2 },
      38: { freq: D5, beats: 2 },
      40: { freq: C5, beats: 4 },
      46: { freq: A4, beats: 2 },
      48: { freq: G5, beats: 3 },
      52: { freq: F5, beats: 2 },
      54: { freq: E5, beats: 2 },
      56: { freq: D5, beats: 5 },
    };

    const stepMs = 310; // ~96 BPM eighth-note pulse

    const tick = () => {
      if (!this.musicPlaying) return;
      if (this.musicEnabled && !this.muted) {
        const cycle = Math.floor(this.musicStep / 64);
        const stepInCycle = this.musicStep % 64;
        const barIdx = Math.floor(stepInCycle / 8);
        const stepInBar = stepInCycle % 8;

        const luteNote = luteBars[barIdx][stepInBar];
        if (luteNote !== null) {
          const isDownbeat = stepInBar === 0;
          this.playMusicPluck(
            luteNote,
            isDownbeat ? 1.1 : 0.65,
            isDownbeat ? 0.085 : 0.052
          );
        }

        // Play flute phrase (skip occasionally on spirit mode for sparse atmosphere)
        if (!this.spiritMode || stepInBar === 0) {
          const activeMel = cycle % 2 === 1 ? melodyAlt : melody;
          const mNote = activeMel[stepInCycle];
          if (mNote) {
            this.playMusicFlute(
              mNote.freq,
              (mNote.beats * stepMs) / 1000,
              this.spiritMode ? 0.032 : 0.048
            );
          }
        }
      }
      this.musicStep += 1;
    };

    tick();
    this.musicTimer = window.setInterval(tick, stepMs);
  }

  stopMusic() {
    this.musicPlaying = false;
    if (this.musicTimer !== null) {
      clearInterval(this.musicTimer);
      this.musicTimer = null;
    }
  }

  startAmbience() {
    if (this.screenSilent) return;
    this.ambientActive = true;
    const ctx = this.ensureCtx();
    if (!ctx || !this.ambientGain) return;
    this.ambient.start(ctx, this.ambientGain);
  }

  stopAmbience() {
    this.ambientActive = false;
    this.ambient.stop();
  }

  updateAmbience(timeOfDay: number, state: AmbientContextState) {
    if (this.screenSilent) return;
    if (this.ambientActive && !this.muted && !this.ambient.isRunning()) {
      const ctx = this.ensureCtx();
      if (ctx && this.ambientGain) {
        this.ambient.start(ctx, this.ambientGain);
      }
    }
    this.ambient.update(timeOfDay, state);
  }
}

export const sfx = new SoundEngine();
