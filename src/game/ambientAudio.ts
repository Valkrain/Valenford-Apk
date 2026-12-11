import { BiomeId, WeatherKind } from './types';

export interface AmbientContextState {
  biome: BiomeId;
  isIndoors: boolean;
  isDead: boolean;
  paused: boolean;
  weather?: WeatherKind;
}

export interface AmbientWeights {
  day: number;
  night: number;
  twilight: number;
}

function clamp01(v: number): number {
  return v < 0 ? 0 : v > 1 ? 1 : v;
}

function smoothstep(edge0: number, edge1: number, x: number): number {
  const t = clamp01((x - edge0) / (edge1 - edge0));
  return t * t * (3 - 2 * t);
}

function randRange(min: number, max: number): number {
  return min + Math.random() * (max - min);
}

function randInt(min: number, max: number): number {
  return Math.floor(randRange(min, max + 1));
}

/**
 * Computes continuous crossfade weights from normalized timeOfDay [0, 1).
 * Aligned with getDayPhaseInfo:
 *   Night (Moon):        t < 0.20 || t >= 0.85
 *   Dawn (Sunrise):      0.20 <= t < 0.29
 *   Day (Sun):           0.29 <= t < 0.74
 *   Dusk (Sunset):       0.74 <= t < 0.85
 */
export function computeAmbientWeights(timeOfDay: number): AmbientWeights {
  const t = ((timeOfDay % 1) + 1) % 1;

  // Night dominates Moon phase and tapers smoothly across Dawn (0.18..0.28) and Dusk (0.76..0.87)
  const dawnNightFade = 1 - smoothstep(0.18, 0.28, t);
  const duskNightFade = smoothstep(0.76, 0.87, t);
  const night = clamp01(dawnNightFade + duskNightFade);

  // Day dominates Sun phase and fades smoothly through Sunrise/Sunset
  const dawnDayRise = smoothstep(0.21, 0.31, t);
  const duskDayFall = 1 - smoothstep(0.73, 0.84, t);
  const day = clamp01(Math.min(dawnDayRise, duskDayFall));

  // Twilight blooms during Sunrise (~0.245) and Sunset (~0.795) for dawn/dusk chorus
  const sunriseBell =
    smoothstep(0.18, 0.245, t) * (1 - smoothstep(0.245, 0.32, t));
  const sunsetBell =
    smoothstep(0.72, 0.795, t) * (1 - smoothstep(0.795, 0.87, t));
  const twilight = clamp01(Math.max(sunriseBell, sunsetBell));

  return { day, night, twilight };
}

interface CricketVoice {
  baseFreq: number;
  pan: number;
  nextBurstAt: number;
  pulseCountRange: [number, number];
  pulseSpacing: number;
  gainScale: number;
}

/**
 * Procedural Web Audio Ambient Loop Manager.
 * Combines prime-length crossfaded pink-noise beds with a multi-voice
 * randomized scheduler so birdsong, wind gusts, crickets, owls, frogs,
 * and forest rustles smoothly crossfade with timeOfDay without audible loops.
 */
export class AmbientLoopManager {
  private ctx: AudioContext | null = null;
  private outputNode: AudioNode | null = null;
  private isMutedFn: () => boolean;

  private rootGain: GainNode | null = null;
  private masterFilter: BiquadFilterNode | null = null;

  // Continuous bed gains
  private dayWindGain: GainNode | null = null;
  private leafShimmerGain: GainNode | null = null;
  private nightAirGain: GainNode | null = null;
  private nightLeafGain: GainNode | null = null;
  private biomeBedGain: GainNode | null = null;
  private biomeBedFilter: BiquadFilterNode | null = null;
  private weatherBedGain: GainNode | null = null;
  private weatherBedFilter: BiquadFilterNode | null = null;

  private activeLoops: AudioBufferSourceNode[] = [];
  private activeLfoOscs: OscillatorNode[] = [];
  private noiseBuffers: AudioBuffer[] = [];

  private schedulerTimer: number | null = null;
  private running = false;
  private lastRampUpdateMs = 0;

  private currentTimeOfDay = 0.36;
  private currentWeights: AmbientWeights = computeAmbientWeights(0.36);
  private currentState: AmbientContextState = {
    biome: 'valenford',
    isIndoors: false,
    isDead: false,
    paused: false,
    weather: 'clear',
  };

  // Independent per-voice next-trigger timestamps (AudioContext time in seconds)
  private nextBirdAt = 0;
  private nextDistantBirdAt = 0;
  private nextWindGustAt = 0;
  private nextNightGustAt = 0;
  private nextKatydidAt = 0;
  private nextOwlAt = 0;
  private nextNightjarAt = 0;
  private nextFrogAt = 0;
  private nextCreakAt = 0;
  private nextThunderAt = 0;
  private lastBirdStyle = -1;
  private lastNightStyle = -1;

  private crickets: CricketVoice[] = [
    { baseFreq: 3920, pan: -0.78, nextBurstAt: 0, pulseCountRange: [3, 5], pulseSpacing: 0.036, gainScale: 0.9 },
    { baseFreq: 4280, pan: -0.22, nextBurstAt: 0, pulseCountRange: [4, 6], pulseSpacing: 0.031, gainScale: 1.0 },
    { baseFreq: 4610, pan: 0.34, nextBurstAt: 0, pulseCountRange: [3, 5], pulseSpacing: 0.039, gainScale: 0.82 },
    { baseFreq: 4980, pan: 0.81, nextBurstAt: 0, pulseCountRange: [4, 5], pulseSpacing: 0.029, gainScale: 0.72 },
  ];

  constructor(isMutedFn: () => boolean) {
    this.isMutedFn = isMutedFn;
  }

  private createSeamlessPinkNoiseBuffer(ctx: AudioContext, durationSec: number): AudioBuffer {
    const length = Math.max(ctx.sampleRate, Math.floor(ctx.sampleRate * durationSec));
    const buffer = ctx.createBuffer(1, length, ctx.sampleRate);
    const data = buffer.getChannelData(0);

    // Paul Kellet's refined pink-noise filter for warm, natural air & foliage texture
    let b0 = 0;
    let b1 = 0;
    let b2 = 0;
    let b3 = 0;
    let b4 = 0;
    let b5 = 0;
    let b6 = 0;

    for (let i = 0; i < length; i++) {
      const white = Math.random() * 2 - 1;
      b0 = 0.99886 * b0 + white * 0.0555179;
      b1 = 0.99332 * b1 + white * 0.0750759;
      b2 = 0.96900 * b2 + white * 0.1538520;
      b3 = 0.86650 * b3 + white * 0.3104856;
      b4 = 0.55000 * b4 + white * 0.5329522;
      b5 = -0.7616 * b5 - white * 0.0168980;
      const pink = (b0 + b1 + b2 + b3 + b4 + b5 + b6 + white * 0.5362) * 0.11;
      b6 = white * 0.115926;
      data[i] = Math.max(-1, Math.min(1, pink));
    }

    // Equal-power crossfade across loop seam so loop boundaries are completely inaudible
    const fadeSamples = Math.min(Math.floor(ctx.sampleRate * 0.65), Math.floor(length * 0.2));
    for (let i = 0; i < fadeSamples; i++) {
      const t = i / fadeSamples;
      const fadeIn = Math.sin(t * Math.PI * 0.5);
      const fadeOut = Math.cos(t * Math.PI * 0.5);
      const tailIdx = length - fadeSamples + i;
      const blended = data[i] * fadeIn + data[tailIdx] * fadeOut;
      data[i] = blended;
      data[tailIdx] = blended * fadeOut + data[i] * fadeIn * 0.15;
    }

    return buffer;
  }

  private buildGraph(ctx: AudioContext, outputNode: AudioNode) {
    this.ctx = ctx;
    this.outputNode = outputNode;

    // Three non-multiple prime-ish buffer lengths (7.31s, 11.17s, 13.73s)
    // ensure layered textures stay phase-desynchronized for ~18+ minutes.
    if (this.noiseBuffers.length === 0) {
      this.noiseBuffers = [
        this.createSeamlessPinkNoiseBuffer(ctx, 7.31),
        this.createSeamlessPinkNoiseBuffer(ctx, 11.17),
        this.createSeamlessPinkNoiseBuffer(ctx, 13.73),
      ];
    }

    const masterFilter = ctx.createBiquadFilter();
    masterFilter.type = 'lowpass';
    masterFilter.frequency.value = 18000;
    masterFilter.Q.value = 0.6;

    const rootGain = ctx.createGain();
    rootGain.gain.value = 0.0001;

    masterFilter.connect(rootGain);
    rootGain.connect(outputNode);

    this.masterFilter = masterFilter;
    this.rootGain = rootGain;

    // 1. Daytime Warm Breeze Bed
    this.dayWindGain = this.createModulatedNoiseLayer(
      ctx,
      this.noiseBuffers[0],
      'bandpass',
      310,
      0.85,
      0.073,
      115,
      masterFilter
    );

    // 2. Daytime / Twilight Leaf-Rustle Shimmer Bed
    this.leafShimmerGain = this.createModulatedNoiseLayer(
      ctx,
      this.noiseBuffers[1],
      'bandpass',
      1850,
      1.15,
      0.113,
      620,
      masterFilter
    );

    // 3. Night-time Deep Forest Air Bed
    this.nightAirGain = this.createModulatedNoiseLayer(
      ctx,
      this.noiseBuffers[2],
      'lowpass',
      235,
      0.7,
      0.059,
      65,
      masterFilter
    );

    // 4. Night-time High Pine / Canopy Sigh Bed
    this.nightLeafGain = this.createModulatedNoiseLayer(
      ctx,
      this.noiseBuffers[0],
      'bandpass',
      1120,
      1.3,
      0.091,
      290,
      masterFilter
    );

    // 5. Biome-colored continuous layer (coastal surf, caldera rumble, etc.)
    const biomeFilter = ctx.createBiquadFilter();
    biomeFilter.type = 'lowpass';
    biomeFilter.frequency.value = 320;
    biomeFilter.Q.value = 0.7;

    const biomeLfo = ctx.createOscillator();
    biomeLfo.type = 'sine';
    biomeLfo.frequency.value = 0.115;
    const biomeLfoGain = ctx.createGain();
    biomeLfoGain.gain.value = 140;
    biomeLfo.connect(biomeLfoGain);
    biomeLfoGain.connect(biomeFilter.frequency);

    const biomeSrc = ctx.createBufferSource();
    biomeSrc.buffer = this.noiseBuffers[1];
    biomeSrc.loop = true;

    const biomeGain = ctx.createGain();
    biomeGain.gain.value = 0.0001;

    biomeSrc.connect(biomeFilter);
    biomeFilter.connect(biomeGain);
    biomeGain.connect(masterFilter);

    biomeLfo.start();
    biomeSrc.start(0, randRange(0, 6));

    this.activeLoops.push(biomeSrc);
    this.activeLfoOscs.push(biomeLfo);
    this.biomeBedFilter = biomeFilter;
    this.biomeBedGain = biomeGain;

    // 6. Dynamic Weather Layer (rain patter, storm wash, blizzard gale)
    const weatherFilter = ctx.createBiquadFilter();
    weatherFilter.type = 'bandpass';
    weatherFilter.frequency.value = 1200;
    weatherFilter.Q.value = 0.65;

    const weatherLfo = ctx.createOscillator();
    weatherLfo.type = 'sine';
    weatherLfo.frequency.value = 0.17;
    const weatherLfoGain = ctx.createGain();
    weatherLfoGain.gain.value = 210;
    weatherLfo.connect(weatherLfoGain);
    weatherLfoGain.connect(weatherFilter.frequency);

    const weatherSrc = ctx.createBufferSource();
    weatherSrc.buffer = this.noiseBuffers[2];
    weatherSrc.loop = true;

    const weatherGain = ctx.createGain();
    weatherGain.gain.value = 0.0001;

    weatherSrc.connect(weatherFilter);
    weatherFilter.connect(weatherGain);
    weatherGain.connect(masterFilter);

    weatherLfo.start();
    weatherSrc.start(0, randRange(0, 7));

    this.activeLoops.push(weatherSrc);
    this.activeLfoOscs.push(weatherLfo);
    this.weatherBedFilter = weatherFilter;
    this.weatherBedGain = weatherGain;
  }

  private createModulatedNoiseLayer(
    ctx: AudioContext,
    buffer: AudioBuffer,
    filterType: BiquadFilterType,
    baseFreq: number,
    q: number,
    lfoHz: number,
    lfoDepthHz: number,
    dest: AudioNode
  ): GainNode {
    const src = ctx.createBufferSource();
    src.buffer = buffer;
    src.loop = true;

    const filter = ctx.createBiquadFilter();
    filter.type = filterType;
    filter.frequency.value = baseFreq;
    filter.Q.value = q;

    const lfo = ctx.createOscillator();
    lfo.type = 'sine';
    lfo.frequency.value = lfoHz;
    const lfoGain = ctx.createGain();
    lfoGain.gain.value = lfoDepthHz;
    lfo.connect(lfoGain);
    lfoGain.connect(filter.frequency);

    const gain = ctx.createGain();
    gain.gain.value = 0.0001;

    src.connect(filter);
    filter.connect(gain);
    gain.connect(dest);

    lfo.start();
    src.start(0, randRange(0, Math.max(0.5, buffer.duration - 1)));

    this.activeLoops.push(src);
    this.activeLfoOscs.push(lfo);
    return gain;
  }

  public start(ctx: AudioContext, outputNode: AudioNode) {
    if (this.running) return;
    this.running = true;

    if (!this.rootGain || this.ctx !== ctx || this.outputNode !== outputNode) {
      this.teardownNodes();
      this.buildGraph(ctx, outputNode);
    }

    const now = ctx.currentTime;
    this.nextBirdAt = now + randRange(0.4, 1.8);
    this.nextDistantBirdAt = now + randRange(2.0, 5.0);
    this.nextWindGustAt = now + randRange(1.2, 4.5);
    this.nextNightGustAt = now + randRange(1.8, 5.5);
    this.nextKatydidAt = now + randRange(1.5, 4.5);
    this.nextOwlAt = now + randRange(4.0, 11.0);
    this.nextNightjarAt = now + randRange(6.0, 15.0);
    this.nextFrogAt = now + randRange(2.5, 7.5);
    this.nextCreakAt = now + randRange(5.0, 12.0);
    this.nextThunderAt = now + randRange(5.0, 14.0);
    for (let i = 0; i < this.crickets.length; i++) {
      this.crickets[i].nextBurstAt = now + randRange(0.15, 1.9) + i * 0.25;
    }

    this.applyCrossfade(true);

    if (this.schedulerTimer === null) {
      this.schedulerTimer = window.setInterval(() => this.schedulerTick(), 340);
    }
  }

  public stop() {
    this.running = false;
    if (this.schedulerTimer !== null) {
      clearInterval(this.schedulerTimer);
      this.schedulerTimer = null;
    }
    if (this.ctx && this.rootGain) {
      this.rootGain.gain.setTargetAtTime(0.0001, this.ctx.currentTime, 0.22);
    }
    this.teardownNodes();
  }

  private teardownNodes() {
    for (const src of this.activeLoops) {
      try {
        src.stop();
        src.disconnect();
      } catch {
        // Ignore already-stopped nodes
      }
    }
    for (const osc of this.activeLfoOscs) {
      try {
        osc.stop();
        osc.disconnect();
      } catch {
        // Ignore already-stopped oscillators
      }
    }
    this.activeLoops = [];
    this.activeLfoOscs = [];
    this.rootGain = null;
    this.masterFilter = null;
    this.dayWindGain = null;
    this.leafShimmerGain = null;
    this.nightAirGain = null;
    this.nightLeafGain = null;
    this.biomeBedGain = null;
    this.biomeBedFilter = null;
    this.weatherBedGain = null;
    this.weatherBedFilter = null;
  }

  public isRunning(): boolean {
    return this.running;
  }

  public update(timeOfDay: number, state: AmbientContextState) {
    this.currentTimeOfDay = timeOfDay;
    this.currentWeights = computeAmbientWeights(timeOfDay);
    this.currentState = state;

    if (!this.running || !this.ctx || !this.rootGain) return;

    const nowMs = performance.now();
    if (nowMs - this.lastRampUpdateMs >= 110) {
      this.lastRampUpdateMs = nowMs;
      this.applyCrossfade(false);
    }
  }

  private applyCrossfade(immediate: boolean) {
    const ctx = this.ctx;
    if (!ctx || !this.rootGain || !this.masterFilter) return;

    const now = ctx.currentTime;
    const tau = immediate ? 0.15 : 0.45;
    const w = this.currentWeights;
    const st = this.currentState;

    // Smoothly attenuate & muffle outdoors ambience when inside buildings or paused
    let masterTarget = this.isMutedFn() ? 0.0001 : 0.85;
    if (st.isIndoors) masterTarget *= 0.26;
    if (st.paused) masterTarget *= 0.52;

    const cutoff = st.isIndoors ? 540 : st.isDead ? 2800 : 18000;

    this.rootGain.gain.setTargetAtTime(Math.max(0.0001, masterTarget), now, tau);
    this.masterFilter.frequency.setTargetAtTime(cutoff, now, tau);

    // Biome multipliers for wind vs foliage
    const isCaldera = st.biome === 'caldera';
    const isWoods = st.biome === 'woods';
    const isCoast = st.biome === 'coast';
    const foliageScale = isCaldera ? 0.35 : isWoods ? 1.25 : 1.0;

    const dayWindTarget = (w.day * 0.095 + w.twilight * 0.075) * (isCaldera ? 0.85 : 1.0);
    const leafShimmerTarget = (w.day * 0.048 + w.twilight * 0.036) * foliageScale;
    const nightAirTarget = (w.night * 0.092 + w.twilight * 0.028) * (isCaldera ? 0.9 : 1.0);
    const nightLeafTarget = (w.night * 0.032 + w.twilight * 0.018) * foliageScale;

    this.dayWindGain?.gain.setTargetAtTime(Math.max(0.0001, dayWindTarget), now, tau);
    this.leafShimmerGain?.gain.setTargetAtTime(Math.max(0.0001, leafShimmerTarget), now, tau);
    this.nightAirGain?.gain.setTargetAtTime(Math.max(0.0001, nightAirTarget), now, tau);
    this.nightLeafGain?.gain.setTargetAtTime(Math.max(0.0001, nightLeafTarget), now, tau);

    if (this.biomeBedGain && this.biomeBedFilter) {
      let biomeTarget = 0.0001;
      let biomeFreq = 320;
      if (isCoast) {
        // Gentle ocean surf wash day and night
        biomeTarget = 0.078;
        biomeFreq = 460;
      } else if (isCaldera) {
        // Deep volcanic thermal rumble
        biomeTarget = 0.085;
        biomeFreq = 135;
      } else if (st.biome === 'ruins' || st.biome === 'ironcrag') {
        biomeTarget = 0.036;
        biomeFreq = 260;
      }
      this.biomeBedGain.gain.setTargetAtTime(biomeTarget, now, tau);
      this.biomeBedFilter.frequency.setTargetAtTime(biomeFreq, now, tau);
    }

    if (this.weatherBedGain && this.weatherBedFilter) {
      let weatherTarget = 0.0001;
      let weatherFreq = 1200;
      const wx = st.weather ?? 'clear';
      if (wx === 'rain') {
        weatherTarget = 0.068;
        weatherFreq = 1380;
      } else if (wx === 'storm') {
        weatherTarget = 0.115;
        weatherFreq = 1580;
      } else if (wx === 'blizzard') {
        weatherTarget = 0.095;
        weatherFreq = 620;
      } else if (wx === 'heatwave') {
        weatherTarget = 0.024;
        weatherFreq = 420;
      }
      this.weatherBedGain.gain.setTargetAtTime(weatherTarget, now, tau);
      this.weatherBedFilter.frequency.setTargetAtTime(weatherFreq, now, tau);
    }
  }

  private connectWithPan(node: AudioNode, pan: number, dest: AudioNode) {
    const ctx = this.ctx;
    if (!ctx) return;
    if (typeof ctx.createStereoPanner === 'function') {
      const panner = ctx.createStereoPanner();
      panner.pan.value = Math.max(-0.95, Math.min(0.95, pan));
      node.connect(panner);
      panner.connect(dest);
    } else {
      node.connect(dest);
    }
  }

  /**
   * Schedules varied, stereo-positioned one-shots and short organic phrases
   * scaled smoothly by day, twilight, and night weights.
   */
  private schedulerTick() {
    if (!this.running || !this.ctx || !this.masterFilter || this.isMutedFn()) return;
    if (this.ctx.state !== 'running') return;

    const ctx = this.ctx;
    const now = ctx.currentTime;
    const w = this.currentWeights;
    const st = this.currentState;

    const isCaldera = st.biome === 'caldera';
    const isRuins = st.biome === 'ruins';
    const isWoods = st.biome === 'woods';
    const isCoast = st.biome === 'coast';
    const isValenford = st.biome === 'valenford';

    // 1. Daytime & Sunrise/Sunset Birdsong (boosted slightly during dawn/dusk chorus)
    const birdActivity = clamp01(w.day * 0.95 + w.twilight * 1.25);
    const biomeBirdMult = isCaldera ? 0.15 : isRuins ? 0.25 : isWoods ? 1.25 : 1.0;

    if (birdActivity > 0.04 && biomeBirdMult > 0.1 && now >= this.nextBirdAt) {
      const vol = birdActivity * biomeBirdMult * randRange(0.7, 1.05);
      this.spawnVariedBirdCall(now + randRange(0.02, 0.28), vol, w.twilight);
      const densityScale = 1 / Math.max(0.35, birdActivity * biomeBirdMult);
      this.nextBirdAt = now + randRange(1.3, 3.8) * densityScale;
    }

    // Occasional distant echoing bird (cuckoo / dove / meadowlark) for spatial depth
    if (birdActivity > 0.06 && biomeBirdMult > 0.2 && now >= this.nextDistantBirdAt) {
      const vol = birdActivity * biomeBirdMult * randRange(0.45, 0.75);
      this.spawnDistantBirdCall(now + randRange(0.05, 0.3), vol);
      this.nextDistantBirdAt = now + randRange(4.8, 11.5) / Math.max(0.4, birdActivity);
    }

    // 2. Daytime / Twilight Wind-Rustling Gusts through leaves
    const dayWindActivity = clamp01(w.day * 0.9 + w.twilight * 0.85);
    if (dayWindActivity > 0.05 && now >= this.nextWindGustAt) {
      this.spawnWindRustleGust(
        now + randRange(0.05, 0.25),
        dayWindActivity * (isCaldera ? 0.55 : isWoods ? 1.15 : 1.0),
        true
      );
      this.nextWindGustAt = now + randRange(3.2, 8.2);
    }

    // 3. Night-time Multi-Voice Crickets (Moon phase + twilight edges)
    const cricketActivity = clamp01(w.night * 1.0 + w.twilight * 0.38);
    const biomeCricketMult = isCaldera ? 0.2 : isRuins ? 0.55 : isWoods ? 1.15 : 1.0;

    if (cricketActivity > 0.04 && biomeCricketMult > 0.1) {
      for (let i = 0; i < this.crickets.length; i++) {
        const cr = this.crickets[i];
        if (now >= cr.nextBurstAt) {
          // Occasional natural pause so crickets breathe like real insects
          if (Math.random() < 0.82) {
            const vol = cricketActivity * biomeCricketMult * cr.gainScale * randRange(0.72, 1.08);
            this.spawnCricketBurst(now + randRange(0.02, 0.22), cr, vol);
          }
          const pauseChance = Math.random() < 0.22 ? randRange(1.4, 3.6) : 0;
          const speedFactor = 1 / Math.max(0.45, cricketActivity);
          cr.nextBurstAt = now + (randRange(0.65, 1.85) + pauseChance) * speedFactor;
        }
      }

      // Katydid / Cicada rasp layer
      if (now >= this.nextKatydidAt) {
        this.spawnKatydidRasp(now + randRange(0.05, 0.25), cricketActivity * biomeCricketMult);
        this.nextKatydidAt = now + randRange(3.6, 8.8) / Math.max(0.45, cricketActivity);
      }
    }

    // 4. Night-time Forest Sounds (Owls, Nightjars, Frogs, Dark Canopy Gusts, Creaks)
    const nightForestActivity = clamp01(w.night * 1.0 + w.twilight * 0.22);
    if (nightForestActivity > 0.05) {
      if (now >= this.nextNightGustAt) {
        this.spawnWindRustleGust(
          now + randRange(0.05, 0.25),
          nightForestActivity * (isWoods ? 1.1 : 0.85),
          false
        );
        this.nextNightGustAt = now + randRange(4.0, 9.5);
      }

      if (!isCaldera && now >= this.nextOwlAt) {
        this.spawnOwlHoot(
          now + randRange(0.05, 0.3),
          nightForestActivity * (isWoods || isRuins ? 1.15 : 0.85)
        );
        this.nextOwlAt = now + randRange(9.5, 22.0) / Math.max(0.5, nightForestActivity);
      }

      if ((isWoods || isValenford || isCoast) && now >= this.nextNightjarAt) {
        this.spawnNightjarWhistle(now + randRange(0.05, 0.25), nightForestActivity);
        this.nextNightjarAt = now + randRange(12.0, 26.0);
      }

      if ((isWoods || isValenford || isCoast) && now >= this.nextFrogAt) {
        this.spawnFrogCroak(now + randRange(0.04, 0.25), nightForestActivity * (isCoast || isWoods ? 1.15 : 0.8));
        this.nextFrogAt = now + randRange(4.8, 12.5) / Math.max(0.5, nightForestActivity);
      }

      if ((isWoods || isRuins || isIroncragLike(st.biome)) && now >= this.nextCreakAt) {
        this.spawnNightForestRustle(now + randRange(0.04, 0.2), nightForestActivity);
        this.nextCreakAt = now + randRange(6.5, 15.0);
      }
    }

    // 5. Distant Storm Thunder Rumble
    if (st.weather === 'storm' && now >= this.nextThunderAt) {
      this.spawnDistantThunder(now + randRange(0.1, 0.5), st.isIndoors ? 0.45 : 1.0);
      this.nextThunderAt = now + randRange(11.0, 24.0);
    }
  }

  // --- Varied Daytime / Twilight Birdsong Generators ---
  private spawnVariedBirdCall(start: number, intensity: number, twilightWeight: number) {
    // Pick a different bird style than the previous one to prevent repetition
    let style = randInt(0, 5);
    if (style === this.lastBirdStyle) {
      style = (style + randInt(1, 5)) % 6;
    }
    this.lastBirdStyle = style;

    const pan = randRange(-0.88, 0.88);
    const distAtten = randRange(0.55, 1.0);
    const vol = 0.032 * intensity * distAtten;

    if (style === 0) {
      // Songbird rapid 3-to-5 note melodic cascade
      const notes = randInt(3, 5);
      const base = randRange(2150, 3150);
      let t = start;
      for (let i = 0; i < notes; i++) {
        const dur = randRange(0.055, 0.095);
        const f0 = base * randRange(0.88, 1.24);
        const f1 = f0 * (i % 2 === 0 ? randRange(1.12, 1.32) : randRange(0.76, 0.92));
        this.scheduleChirp(t, dur, f0, f1, vol, pan, 'sine');
        t += dur + randRange(0.028, 0.065);
      }
    } else if (style === 1) {
      // Willow Warbler sweet downward whistle + grace trill
      const fBase = randRange(2500, 3400);
      this.scheduleChirp(start, 0.14, fBase, fBase * 0.78, vol * 0.95, pan, 'sine');
      this.scheduleChirp(start + 0.18, 0.07, fBase * 0.84, fBase * 1.08, vol * 0.8, pan, 'triangle');
      this.scheduleChirp(start + 0.27, 0.11, fBase * 1.05, fBase * 0.92, vol * 0.85, pan, 'sine');
    } else if (style === 2) {
      // Golden-hour / Woodland Thrush (warm flute-like pentatonic phrase, louder in Sunrise/Sunset)
      const boost = 1 + twilightWeight * 0.35;
      const root = randRange(1180, 1680);
      const ratios = [1, 1.25, 1.5, 1.333];
      let t = start;
      const len = randInt(3, 4);
      for (let i = 0; i < len; i++) {
        const f = root * ratios[(i + randInt(0, 2)) % ratios.length];
        const dur = randRange(0.13, 0.22);
        this.scheduleChirp(t, dur, f * 0.96, f * 1.03, vol * 0.95 * boost, pan, 'sine');
        t += dur + randRange(0.06, 0.12);
      }
    } else if (style === 3) {
      // Sparrow / Finch staccato double or triple tweet
      const f = randRange(2950, 3950);
      const count = randInt(2, 3);
      for (let i = 0; i < count; i++) {
        const t = start + i * randRange(0.11, 0.15);
        this.scheduleChirp(t, 0.05, f * randRange(0.95, 1.05), f * 1.22, vol * 0.85, pan, 'triangle');
      }
    } else if (style === 4) {
      // Meadowlark rising bend + fluttering vibrato finish
      const f = randRange(1650, 2350);
      this.scheduleChirp(start, 0.16, f, f * 1.38, vol * 0.9, pan, 'sine');
      this.scheduleVibratoWhistle(start + 0.19, 0.24, f * 1.32, 24, 55, vol * 0.78, pan);
    } else {
      // Quick startled canopy wing-flutter + single chirp
      this.spawnWingFlutter(start, vol * 1.15, pan);
      const f = randRange(2400, 3300);
      this.scheduleChirp(start + 0.08, 0.065, f, f * 1.18, vol * 0.75, pan, 'sine');
    }
  }

  private spawnDistantBirdCall(start: number, intensity: number) {
    const pan = (Math.random() < 0.5 ? -1 : 1) * randRange(0.42, 0.92);
    const vol = 0.021 * intensity;

    if (Math.random() < 0.6) {
      // Distant Mourning Dove / Wood Pigeon 3-note hollow coo
      const f = randRange(460, 580);
      this.scheduleChirp(start, 0.22, f * 0.92, f * 1.06, vol, pan, 'sine');
      this.scheduleChirp(start + 0.30, 0.32, f * 1.12, f * 0.96, vol * 1.05, pan, 'sine');
      this.scheduleChirp(start + 0.72, 0.26, f * 0.98, f * 0.88, vol * 0.85, pan, 'sine');
    } else {
      // Distant Cuckoo two-tone
      const f = randRange(640, 760);
      this.scheduleChirp(start, 0.14, f, f * 0.99, vol * 0.9, pan, 'sine');
      this.scheduleChirp(start + 0.24, 0.21, f * 0.83, f * 0.81, vol * 0.85, pan, 'sine');
    }
  }

  // --- Wind-Rustling Gust Generator (Day & Night) ---
  private spawnWindRustleGust(start: number, intensity: number, isDay: boolean) {
    const ctx = this.ctx;
    if (!ctx || !this.masterFilter || this.noiseBuffers.length === 0) return;

    const dur = randRange(2.1, 4.4);
    const buf = this.noiseBuffers[randInt(0, this.noiseBuffers.length - 1)];
    const src = ctx.createBufferSource();
    src.buffer = buf;
    src.loop = true;

    const filter = ctx.createBiquadFilter();
    filter.type = 'bandpass';
    const baseFreq = isDay ? randRange(650, 1250) : randRange(340, 680);
    const peakFreq = baseFreq * randRange(1.35, 1.85);
    filter.frequency.setValueAtTime(baseFreq, start);
    filter.frequency.exponentialRampToValueAtTime(peakFreq, start + dur * 0.42);
    filter.frequency.exponentialRampToValueAtTime(baseFreq * 0.82, start + dur);
    filter.Q.value = isDay ? randRange(0.9, 1.5) : randRange(0.7, 1.1);

    const peakGain = (isDay ? 0.036 : 0.028) * intensity * randRange(0.7, 1.1);
    const gain = ctx.createGain();
    gain.gain.setValueAtTime(0.0001, start);
    gain.gain.linearRampToValueAtTime(peakGain, start + dur * 0.38);
    gain.gain.exponentialRampToValueAtTime(0.0001, start + dur);

    src.connect(filter);
    filter.connect(gain);
    this.connectWithPan(gain, randRange(-0.75, 0.75), this.masterFilter);

    src.start(start, randRange(0, Math.max(0.5, buf.duration - 1)));
    src.stop(start + dur + 0.05);
  }

  // --- Night-time Crickets, Katydids, Owls, Frogs, Forest Rustles ---
  private spawnCricketBurst(start: number, voice: CricketVoice, intensity: number) {
    const ctx = this.ctx;
    if (!ctx || !this.masterFilter) return;

    const pulses = randInt(voice.pulseCountRange[0], voice.pulseCountRange[1]);
    const freq = voice.baseFreq * randRange(0.985, 1.015);
    const spacing = voice.pulseSpacing * randRange(0.94, 1.07);
    const pulseDur = spacing * 0.64;
    const totalDur = pulses * spacing + 0.04;

    const osc = ctx.createOscillator();
    osc.type = 'sine';
    osc.frequency.setValueAtTime(freq, start);

    // Slight harmonic shimmer for realistic stridulation texture
    const harm = ctx.createOscillator();
    harm.type = 'triangle';
    harm.frequency.setValueAtTime(freq * 1.99, start);
    const harmGain = ctx.createGain();
    harmGain.gain.value = 0.16;

    const env = ctx.createGain();
    env.gain.setValueAtTime(0.0001, start);

    const peak = 0.017 * intensity;
    for (let i = 0; i < pulses; i++) {
      const pStart = start + i * spacing;
      const pPeak = pStart + pulseDur * 0.35;
      const pEnd = pStart + pulseDur;
      env.gain.setValueAtTime(0.0001, pStart);
      env.gain.linearRampToValueAtTime(peak * randRange(0.86, 1.08), pPeak);
      env.gain.exponentialRampToValueAtTime(0.0001, pEnd);
    }

    osc.connect(env);
    harm.connect(harmGain);
    harmGain.connect(env);
    this.connectWithPan(env, voice.pan + randRange(-0.08, 0.08), this.masterFilter);

    osc.start(start);
    harm.start(start);
    osc.stop(start + totalDur);
    harm.stop(start + totalDur);
  }

  private spawnKatydidRasp(start: number, intensity: number) {
    const ctx = this.ctx;
    if (!ctx || !this.masterFilter || this.noiseBuffers.length === 0) return;

    const pan = randRange(-0.85, 0.85);
    const pulses = randInt(2, 3);
    const centerFreq = randRange(5100, 6200);
    const vol = 0.015 * intensity * randRange(0.75, 1.05);

    for (let i = 0; i < pulses; i++) {
      const t = start + i * randRange(0.11, 0.15);
      const dur = 0.055;
      const src = ctx.createBufferSource();
      src.buffer = this.noiseBuffers[0];

      const bp = ctx.createBiquadFilter();
      bp.type = 'bandpass';
      bp.frequency.setValueAtTime(centerFreq, t);
      bp.Q.value = 6.5;

      const gain = ctx.createGain();
      gain.gain.setValueAtTime(0.0001, t);
      gain.gain.linearRampToValueAtTime(vol, t + 0.012);
      gain.gain.exponentialRampToValueAtTime(0.0001, t + dur);

      src.connect(bp);
      bp.connect(gain);
      this.connectWithPan(gain, pan, this.masterFilter);

      src.start(t, randRange(0, 4));
      src.stop(t + dur + 0.02);
    }
  }

  private spawnOwlHoot(start: number, intensity: number) {
    let style = randInt(0, 2);
    if (style === this.lastNightStyle) {
      style = (style + 1) % 3;
    }
    this.lastNightStyle = style;

    const pan = (Math.random() < 0.5 ? -1 : 1) * randRange(0.35, 0.9);
    const base = randRange(355, 445);
    const vol = 0.026 * intensity * randRange(0.7, 1.05);

    if (style === 0) {
      // Classic 4-syllable Horned Owl: "hoo, hoo-hoo, hooo"
      this.scheduleOwlNote(start, 0.24, base, base * 0.95, vol, pan);
      this.scheduleOwlNote(start + 0.42, 0.14, base * 1.04, base * 1.01, vol * 0.9, pan);
      this.scheduleOwlNote(start + 0.62, 0.16, base * 1.02, base * 0.96, vol * 0.92, pan);
      this.scheduleOwlNote(start + 0.96, 0.42, base * 0.97, base * 0.88, vol * 1.02, pan);
    } else if (style === 1) {
      // Distant two-note Barn/Wood Owl query
      this.scheduleOwlNote(start, 0.30, base * 1.08, base * 1.02, vol * 0.9, pan);
      this.scheduleOwlNote(start + 0.55, 0.46, base * 0.95, base * 0.85, vol * 0.95, pan);
    } else {
      // Soft single mournful night hoot
      this.scheduleOwlNote(start, 0.48, base * 0.94, base * 0.84, vol * 0.85, pan);
    }
  }

  private spawnNightjarWhistle(start: number, intensity: number) {
    const pan = randRange(-0.82, 0.82);
    const f = randRange(880, 1220);
    const vol = 0.017 * intensity * randRange(0.65, 1.0);
    this.scheduleChirp(start, 0.11, f, f * 1.05, vol * 0.8, pan, 'sine');
    this.scheduleChirp(start + 0.16, 0.09, f * 0.94, f * 0.96, vol * 0.65, pan, 'sine');
    this.scheduleChirp(start + 0.30, 0.17, f * 1.02, f * 1.38, vol, pan, 'sine');
  }

  private spawnFrogCroak(start: number, intensity: number) {
    const ctx = this.ctx;
    if (!ctx || !this.masterFilter) return;

    const pan = randRange(-0.85, 0.85);
    const count = randInt(1, 2);
    const base = randRange(138, 198);
    const vol = 0.021 * intensity * randRange(0.65, 1.0);

    for (let i = 0; i < count; i++) {
      const t = start + i * randRange(0.28, 0.44);
      const pulses = randInt(3, 4);
      const pulseSpacing = randRange(0.032, 0.042);
      const totalDur = pulses * pulseSpacing + 0.03;

      const osc = ctx.createOscillator();
      osc.type = 'sawtooth';
      osc.frequency.setValueAtTime(base, t);
      osc.frequency.exponentialRampToValueAtTime(base * 0.78, t + totalDur);

      const lpf = ctx.createBiquadFilter();
      lpf.type = 'lowpass';
      lpf.frequency.setValueAtTime(860, t);

      const bp = ctx.createBiquadFilter();
      bp.type = 'bandpass';
      bp.frequency.setValueAtTime(base * 2.45, t);
      bp.Q.value = 2.6;

      const env = ctx.createGain();
      env.gain.setValueAtTime(0.0001, t);
      for (let p = 0; p < pulses; p++) {
        const pStart = t + p * pulseSpacing;
        env.gain.setValueAtTime(0.0001, pStart);
        env.gain.linearRampToValueAtTime(vol * randRange(0.85, 1.05), pStart + 0.008);
        env.gain.exponentialRampToValueAtTime(0.0001, pStart + pulseSpacing * 0.78);
      }

      osc.connect(lpf);
      lpf.connect(bp);
      bp.connect(env);
      this.connectWithPan(env, pan, this.masterFilter);

      osc.start(t);
      osc.stop(t + totalDur + 0.02);
    }
  }

  private spawnDistantThunder(start: number, intensity: number) {
    const ctx = this.ctx;
    if (!ctx || !this.masterFilter || this.noiseBuffers.length === 0) return;

    const pan = randRange(-0.8, 0.8);
    const dur = randRange(1.8, 3.1);
    const src = ctx.createBufferSource();
    src.buffer = this.noiseBuffers[randInt(0, this.noiseBuffers.length - 1)];
    src.loop = true;

    const lpf = ctx.createBiquadFilter();
    lpf.type = 'lowpass';
    lpf.frequency.setValueAtTime(165, start);
    lpf.frequency.exponentialRampToValueAtTime(68, start + dur);
    lpf.Q.value = 0.8;

    const gain = ctx.createGain();
    const peak = 0.068 * intensity * randRange(0.75, 1.05);
    gain.gain.setValueAtTime(0.0001, start);
    gain.gain.linearRampToValueAtTime(peak, start + 0.24);
    gain.gain.linearRampToValueAtTime(peak * 0.65, start + dur * 0.48);
    gain.gain.exponentialRampToValueAtTime(0.0001, start + dur);

    src.connect(lpf);
    lpf.connect(gain);
    this.connectWithPan(gain, pan, this.masterFilter);

    src.start(start, randRange(0, 4));
    src.stop(start + dur + 0.05);
  }

  private spawnNightForestRustle(start: number, intensity: number) {
    const ctx = this.ctx;
    if (!ctx || !this.masterFilter || this.noiseBuffers.length === 0) return;

    const pan = randRange(-0.85, 0.85);
    const vol = 0.022 * intensity * randRange(0.65, 1.0);

    // Subtle dry-leaf/twig shift in the dark woods
    const burstCount = randInt(2, 4);
    for (let i = 0; i < burstCount; i++) {
      const t = start + i * randRange(0.08, 0.18);
      const dur = randRange(0.07, 0.14);
      const src = ctx.createBufferSource();
      src.buffer = this.noiseBuffers[2];

      const bp = ctx.createBiquadFilter();
      bp.type = 'bandpass';
      bp.frequency.setValueAtTime(randRange(1100, 2100), t);
      bp.Q.value = 2.0;

      const gain = ctx.createGain();
      gain.gain.setValueAtTime(0.0001, t);
      gain.gain.linearRampToValueAtTime(vol * 0.8, t + 0.015);
      gain.gain.exponentialRampToValueAtTime(0.0001, t + dur);

      src.connect(bp);
      bp.connect(gain);
      this.connectWithPan(gain, pan, this.masterFilter);

      src.start(t, randRange(0, 5));
      src.stop(t + dur + 0.02);
    }
  }

  // --- Low-level Synthesis Helpers ---
  private scheduleChirp(
    start: number,
    dur: number,
    f0: number,
    f1: number,
    vol: number,
    pan: number,
    type: OscillatorType
  ) {
    const ctx = this.ctx;
    if (!ctx || !this.masterFilter) return;

    const osc = ctx.createOscillator();
    osc.type = type;
    osc.frequency.setValueAtTime(Math.max(40, f0), start);
    if (f1 !== f0) {
      osc.frequency.exponentialRampToValueAtTime(Math.max(40, f1), start + dur);
    }

    const lpf = ctx.createBiquadFilter();
    lpf.type = 'lowpass';
    lpf.frequency.setValueAtTime(4800, start);
    lpf.Q.value = 0.6;

    const gain = ctx.createGain();
    gain.gain.setValueAtTime(0.0001, start);
    gain.gain.linearRampToValueAtTime(vol, start + Math.min(0.016, dur * 0.22));
    gain.gain.setValueAtTime(vol * 0.85, Math.max(start + 0.017, start + dur * 0.65));
    gain.gain.exponentialRampToValueAtTime(0.0001, start + dur);

    osc.connect(lpf);
    lpf.connect(gain);
    this.connectWithPan(gain, pan, this.masterFilter);

    osc.start(start);
    osc.stop(start + dur + 0.02);
  }

  private scheduleVibratoWhistle(
    start: number,
    dur: number,
    freq: number,
    lfoHz: number,
    depthHz: number,
    vol: number,
    pan: number
  ) {
    const ctx = this.ctx;
    if (!ctx || !this.masterFilter) return;

    const osc = ctx.createOscillator();
    osc.type = 'sine';
    osc.frequency.setValueAtTime(freq, start);

    const lfo = ctx.createOscillator();
    lfo.type = 'sine';
    lfo.frequency.setValueAtTime(lfoHz, start);
    const lfoGain = ctx.createGain();
    lfoGain.gain.value = depthHz;
    lfo.connect(lfoGain);
    lfoGain.connect(osc.frequency);

    const gain = ctx.createGain();
    gain.gain.setValueAtTime(0.0001, start);
    gain.gain.linearRampToValueAtTime(vol, start + 0.025);
    gain.gain.exponentialRampToValueAtTime(0.0001, start + dur);

    osc.connect(gain);
    this.connectWithPan(gain, pan, this.masterFilter);

    lfo.start(start);
    osc.start(start);
    lfo.stop(start + dur + 0.02);
    osc.stop(start + dur + 0.02);
  }

  private scheduleOwlNote(
    start: number,
    dur: number,
    f0: number,
    f1: number,
    vol: number,
    pan: number
  ) {
    const ctx = this.ctx;
    if (!ctx || !this.masterFilter) return;

    const osc = ctx.createOscillator();
    osc.type = 'sine';
    osc.frequency.setValueAtTime(f0, start);
    osc.frequency.exponentialRampToValueAtTime(f1, start + dur);

    const lpf = ctx.createBiquadFilter();
    lpf.type = 'lowpass';
    lpf.frequency.value = 720;

    const gain = ctx.createGain();
    gain.gain.setValueAtTime(0.0001, start);
    gain.gain.linearRampToValueAtTime(vol, start + Math.min(0.055, dur * 0.3));
    gain.gain.setValueAtTime(vol * 0.88, Math.max(start + 0.06, start + dur * 0.65));
    gain.gain.exponentialRampToValueAtTime(0.0001, start + dur);

    osc.connect(lpf);
    lpf.connect(gain);
    this.connectWithPan(gain, pan, this.masterFilter);

    osc.start(start);
    osc.stop(start + dur + 0.03);
  }

  private spawnWingFlutter(start: number, vol: number, pan: number) {
    const ctx = this.ctx;
    if (!ctx || !this.masterFilter || this.noiseBuffers.length === 0) return;

    const flaps = randInt(2, 4);
    for (let i = 0; i < flaps; i++) {
      const t = start + i * randRange(0.045, 0.065);
      const dur = 0.042;
      const src = ctx.createBufferSource();
      src.buffer = this.noiseBuffers[1];

      const bp = ctx.createBiquadFilter();
      bp.type = 'bandpass';
      bp.frequency.setValueAtTime(randRange(1400, 2200), t);
      bp.Q.value = 1.6;

      const gain = ctx.createGain();
      gain.gain.setValueAtTime(0.0001, t);
      gain.gain.linearRampToValueAtTime(vol * 0.65, t + 0.01);
      gain.gain.exponentialRampToValueAtTime(0.0001, t + dur);

      src.connect(bp);
      bp.connect(gain);
      this.connectWithPan(gain, pan, this.masterFilter);

      src.start(t, randRange(0, 5));
      src.stop(t + dur + 0.02);
    }
  }
}

function isIroncragLike(biome: BiomeId): boolean {
  return biome === 'ironcrag';
}
