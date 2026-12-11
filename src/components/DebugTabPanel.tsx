import React, { useMemo, useState } from 'react';
import {
  Clock,
  Volume2,
  User,
  Award,
  Compass,
  Package,
  Lock,
  Sparkles,
  CloudRain,
  Wrench,
  Film,
  Snowflake,
  Play,
} from 'lucide-react';
import {
  BiomeId,
  EnemyKind,
  ItemArchetype,
  MaterialId,
  SkillId,
  WeatherKind,
} from '../game/types';
import {
  BIOME_WEATHER_META,
  FORGE_BLUEPRINTS,
  MATERIALS,
  RESOURCE_ITEMS,
  SKILLS,
} from '../game/data';
import { BIOME_META, BIOME_ORDER } from '../game/worldGen';
import { getDayPhaseInfo } from '../game/pixelRenderer';
import {
  CreatureAudioEvent,
  HumanVoiceEvent,
  HumanVoiceProfile,
  sfx,
} from '../game/sound';

export interface DebugBridge {
  inGame: boolean;
  timeOfDay: number;
  dayCount: number;
  weather: WeatherKind;
  freezeTime: boolean;
  zoneId: BiomeId;
  playerSnapshot: {
    hp: number;
    maxHp: number;
    mp: number;
    maxMp: number;
    stamina: number;
    maxStamina: number;
    gold: number;
    fame: number;
    reputation: number;
    hunger: number;
    hydration: number;
    rest: number;
    saddlebagTier: number;
    skills: Record<SkillId, number>;
  } | null;
  onSetTimeOfDay: (tod: number) => void;
  onToggleFreezeTime: (freeze: boolean) => void;
  onSetWeather: (w: WeatherKind) => void;
  onSetSkillLevel: (skillId: SkillId, level: number) => void;
  onSetAllSkills: (level: number) => void;
  onPatchPlayerVitals: (patch: {
    hp?: number;
    mp?: number;
    stamina?: number;
    gold?: number;
    fame?: number;
    reputation?: number;
    hunger?: number;
    hydration?: number;
    rest?: number;
    saddlebagTier?: number;
  }) => void;
  onFullRestore: () => void;
  onGiveItem: (templateId: string, qty?: number) => void;
  onGiveCraftedGear: (
    archetype: ItemArchetype,
    materialId: MaterialId,
    craftSkillLevel: number
  ) => void;
  onTeleportZone: (zoneId: BiomeId) => void;
  onUnlockAllSpells: () => void;
  onRevealZoneMap: () => void;
  onRepairAllGear: () => void;
  onReplayCutscene: () => void;
}

interface DebugTabPanelProps {
  debug?: DebugBridge;
  onLockDebug: () => void;
  onCloseModal: () => void;
}

interface SoundCueDef {
  id: string;
  label: string;
  group: string;
  play: () => void;
}

const SOUND_CUES: SoundCueDef[] = [
  // Cutscene & Smithing
  { id: 'anvil1', label: 'Anvil Strike 1', group: 'Cutscene & Smithy', play: () => sfx.anvilStrike(1) },
  { id: 'anvil2', label: 'Anvil Strike 2', group: 'Cutscene & Smithy', play: () => sfx.anvilStrike(2) },
  { id: 'anvil3', label: 'Anvil Strike 3', group: 'Cutscene & Smithy', play: () => sfx.anvilStrike(3) },
  { id: 'forge', label: 'Forge Hammer', group: 'Cutscene & Smithy', play: () => sfx.forge() },
  { id: 'repair', label: 'Repair Tap', group: 'Cutscene & Smithy', play: () => sfx.repair() },
  { id: 'smelt', label: 'Smelt Furnace', group: 'Cutscene & Smithy', play: () => sfx.smelt() },

  // Combat & Magic
  { id: 'swing', label: 'Swing Light', group: 'Combat & Magic', play: () => sfx.swing(false) },
  { id: 'swingHeavy', label: 'Swing Heavy', group: 'Combat & Magic', play: () => sfx.swing(true) },
  { id: 'hit', label: 'Hit', group: 'Combat & Magic', play: () => sfx.hit(false) },
  { id: 'crit', label: 'Crit Hit', group: 'Combat & Magic', play: () => sfx.hit(true) },
  { id: 'hurt', label: 'Player Hurt', group: 'Combat & Magic', play: () => sfx.hurt() },
  { id: 'parry', label: 'Parry Clang', group: 'Combat & Magic', play: () => sfx.parry() },
  { id: 'dodge', label: 'Dodge', group: 'Combat & Magic', play: () => sfx.dodge() },
  { id: 'bow', label: 'Bow Loose', group: 'Combat & Magic', play: () => sfx.bowLoose(false) },
  { id: 'bowPower', label: 'Bow Power', group: 'Combat & Magic', play: () => sfx.bowLoose(true) },
  { id: 'cast', label: 'Spell Cast', group: 'Combat & Magic', play: () => sfx.cast() },

  // Gathering & World
  { id: 'mine', label: 'Mine Ore', group: 'Gathering & World', play: () => sfx.mine() },
  { id: 'chop', label: 'Chop Wood', group: 'Gathering & World', play: () => sfx.chop() },
  { id: 'herb', label: 'Gather Herb', group: 'Gathering & World', play: () => sfx.herb() },
  { id: 'splash', label: 'Splash', group: 'Gathering & World', play: () => sfx.splash(false) },
  { id: 'splashHeavy', label: 'Splash Heavy', group: 'Gathering & World', play: () => sfx.splash(true) },
  { id: 'fish', label: 'Fish Catch', group: 'Gathering & World', play: () => sfx.fishCatch(false) },
  { id: 'fishRare', label: 'Rare Catch', group: 'Gathering & World', play: () => sfx.fishCatch(true) },
  { id: 'lockOk', label: 'Lockpick OK', group: 'Gathering & World', play: () => sfx.lockpick(true) },
  { id: 'lockFail', label: 'Lockpick Fail', group: 'Gathering & World', play: () => sfx.lockpick(false) },
  { id: 'door', label: 'Oak Door', group: 'Gathering & World', play: () => sfx.door() },
  { id: 'chest', label: 'Treasure Chest', group: 'Gathering & World', play: () => sfx.chest() },

  // Steps & Progression
  { id: 'stepGrass', label: 'Step Grass', group: 'Steps & UI', play: () => sfx.step('grass') },
  { id: 'stepStone', label: 'Step Stone', group: 'Steps & UI', play: () => sfx.step('stone') },
  { id: 'stepWood', label: 'Step Wood', group: 'Steps & UI', play: () => sfx.step('wood') },
  { id: 'stepSand', label: 'Step Sand', group: 'Steps & UI', play: () => sfx.step('sand') },
  { id: 'stepWater', label: 'Step Water', group: 'Steps & UI', play: () => sfx.step('water') },
  { id: 'coin', label: 'Coin Clink', group: 'Steps & UI', play: () => sfx.coin() },
  { id: 'equip', label: 'Equip Gear', group: 'Steps & UI', play: () => sfx.equip() },
  { id: 'click', label: 'UI Tap', group: 'Steps & UI', play: () => sfx.click() },
  { id: 'alchemy', label: 'Alchemy Brew', group: 'Steps & UI', play: () => sfx.alchemy() },
  { id: 'heal', label: 'Heal Chime', group: 'Steps & UI', play: () => sfx.heal() },
  { id: 'tame', label: 'Beast Tame', group: 'Steps & UI', play: () => sfx.tame() },
  { id: 'skillUp', label: 'Skill Up', group: 'Steps & UI', play: () => sfx.skillUp() },
  { id: 'landmark', label: 'Landmark', group: 'Steps & UI', play: () => sfx.landmark() },
  { id: 'death', label: 'Spirit Death', group: 'Steps & UI', play: () => sfx.death() },
  { id: 'resurrect', label: 'Resurrect', group: 'Steps & UI', play: () => sfx.resurrect() },
];

const WEATHER_LIST: WeatherKind[] = ['clear', 'rain', 'storm', 'fog', 'blizzard', 'heatwave'];

const CREATURE_AUDIO_LIST: { kind: EnemyKind; label: string }[] = [
  { kind: 'wolf', label: 'Wolf' },
  { kind: 'bandit', label: 'Bandit (Human)' },
  { kind: 'bandit_archer', label: 'Bandit Archer' },
  { kind: 'golem', label: 'Golem' },
  { kind: 'skeleton', label: 'Skeleton' },
  { kind: 'lich_lord', label: 'Lich Lord' },
  { kind: 'hare', label: 'Hare' },
  { kind: 'fox', label: 'Fox' },
  { kind: 'seabird', label: 'Seabird' },
  { kind: 'moss_turtle', label: 'Moss Turtle' },
  { kind: 'stag', label: 'Stag' },
  { kind: 'boar', label: 'Boar' },
  { kind: 'crab', label: 'Crab' },
  { kind: 'ram', label: 'Ram' },
  { kind: 'lumimoth', label: 'Lumimoth' },
  { kind: 'star_fawn', label: 'Star Fawn' },
  { kind: 'jelly_wisp', label: 'Jelly Wisp' },
  { kind: 'lantern_wisp', label: 'Lantern Wisp' },
  { kind: 'crystal_fox', label: 'Crystal Fox' },
  { kind: 'tide_drake', label: 'Tide Drake' },
  { kind: 'ember_salamander', label: 'Ember Salamander' },
  { kind: 'thorn_sprite', label: 'Thorn Sprite' },
  { kind: 'ash_wyvern', label: 'Ash Wyvern' },
  { kind: 'gloom_stalker', label: 'Gloom Stalker' },
];

const CREATURE_EVENTS: { id: CreatureAudioEvent; label: string }[] = [
  { id: 'idle', label: 'Idle / Call' },
  { id: 'aggro', label: 'Aggro' },
  { id: 'attack', label: 'Attack' },
  { id: 'hurt', label: 'Hurt' },
  { id: 'death', label: 'Death' },
];

const HUMAN_VOICE_PRESETS: { id: string; label: string; profile: HumanVoiceProfile; pitch: number }[] = [
  { id: 'torin', label: 'Torin / Blacksmith', profile: 'warden', pitch: 0.88 },
  { id: 'lyra', label: 'Captain Lyra', profile: 'warden', pitch: 1.16 },
  { id: 'merchant', label: 'Merchant / Herald', profile: 'merchant', pitch: 1.0 },
  { id: 'scholar', label: 'Alchemist Mira / Scholar', profile: 'scholar', pitch: 1.2 },
  { id: 'healer', label: 'Healer Elara', profile: 'healer', pitch: 1.24 },
  { id: 'hermit', label: 'Hermit Borin', profile: 'hermit', pitch: 0.92 },
  { id: 'bandit', label: 'Bandit / Chief Vane', profile: 'bandit', pitch: 0.9 },
  { id: 'archer', label: 'Archer / Scout', profile: 'archer', pitch: 1.04 },
];

const HUMAN_VOICE_EVENTS: { id: HumanVoiceEvent; label: string }[] = [
  { id: 'greet', label: 'Greet' },
  { id: 'bark', label: 'Bark' },
  { id: 'aggro', label: 'Aggro' },
  { id: 'attack', label: 'Attack' },
  { id: 'hurt', label: 'Hurt' },
  { id: 'death', label: 'Death' },
];

function formatClock(tod: number): string {
  const norm = ((tod % 1) + 1) % 1;
  const totalMins = Math.floor(norm * 24 * 60);
  const hh = Math.floor(totalMins / 60)
    .toString()
    .padStart(2, '0');
  const mm = (totalMins % 60).toString().padStart(2, '0');
  return `${hh}:${mm}`;
}

export const DebugTabPanel = React.memo(function DebugTabPanel({
  debug,
  onLockDebug,
  onCloseModal,
}: DebugTabPanelProps) {
  const resourceKeys = useMemo(
    () =>
      Object.keys(RESOURCE_ITEMS).sort((a, b) =>
        RESOURCE_ITEMS[a].name.localeCompare(RESOURCE_ITEMS[b].name)
      ),
    []
  );

  const [selectedItemId, setSelectedItemId] = useState<string>(
    resourceKeys.includes('lockpick') ? 'lockpick' : resourceKeys[0] ?? 'healing_potion'
  );
  const [selectedQty, setSelectedQty] = useState<number>(5);

  const [selectedArchetype, setSelectedArchetype] = useState<ItemArchetype>(
    FORGE_BLUEPRINTS[0]?.archetype ?? 'longsword'
  );
  const activeBp = useMemo(
    () => FORGE_BLUEPRINTS.find((b) => b.archetype === selectedArchetype) ?? FORGE_BLUEPRINTS[0],
    [selectedArchetype]
  );
  const [selectedMat, setSelectedMat] = useState<MaterialId>(
    activeBp?.allowedMaterials[activeBp.allowedMaterials.length - 1] ?? 'steel'
  );
  const effectiveMat = activeBp.allowedMaterials.includes(selectedMat)
    ? selectedMat
    : activeBp.allowedMaterials[0];

  const [lastPlayedId, setLastPlayedId] = useState<string | null>(null);
  const [skillFilter, setSkillFilter] = useState<string>('');
  const [selectedCreature, setSelectedCreature] = useState<EnemyKind>('wolf');
  const [selectedHumanPresetId, setSelectedHumanPresetId] = useState<string>('torin');

  const ps = debug?.playerSnapshot ?? null;
  const inGame = Boolean(debug?.inGame && ps);

  const playCue = (cue: SoundCueDef) => {
    setLastPlayedId(cue.id);
    sfx.previewSfx(cue.play);
  };

  const soundGroups = useMemo(() => {
    const map = new Map<string, SoundCueDef[]>();
    for (const c of SOUND_CUES) {
      const list = map.get(c.group) ?? [];
      list.push(c);
      map.set(c.group, list);
    }
    return Array.from(map.entries());
  }, []);

  const filteredSkills = useMemo(() => {
    const q = skillFilter.trim().toLowerCase();
    if (!q) return SKILLS;
    return SKILLS.filter(
      (s) => s.name.toLowerCase().includes(q) || s.category.toLowerCase().includes(q)
    );
  }, [skillFilter]);

  const dayInfo = debug ? getDayPhaseInfo(debug.timeOfDay) : null;

  return (
    <div className="space-y-4 max-w-2xl mx-auto text-xs text-[#cbd0da]">
      {/* Header Banner */}
      <div className="bg-[#12161f] border border-[#2f455e] rounded-md p-3.5 flex flex-wrap items-center justify-between gap-2">
        <div className="flex items-center gap-2.5">
          <div className="w-8 h-8 rounded bg-[#1a2736] border border-[#38bdf8]/40 flex items-center justify-center text-[#38bdf8]">
            <Wrench className="w-4 h-4" />
          </div>
          <div>
            <div className="text-xs font-bold text-[#e0f2fe] flex items-center gap-2">
              <span>Developer Debug Workbench</span>
              <span className="text-[10px] px-1.5 py-0.5 rounded bg-[#163044] text-[#38bdf8] font-mono">
                xtmn8
              </span>
            </div>
            <div className="text-[11px] text-[#8f96a3]">
              {inGame
                ? 'Live state hooked — changes apply immediately to the world and player.'
                : 'On Title Screen — Audio Soundboard & Cutscene Replay are active. Load or start a game for live world & stat controls.'}
            </div>
          </div>
        </div>
        <div className="flex items-center gap-2">
          {debug && (
            <button
              type="button"
              onClick={() => {
                sfx.previewSfx(() => sfx.click());
                onCloseModal();
                debug.onReplayCutscene();
              }}
              className="flex items-center gap-1.5 px-2.5 py-1.5 rounded bg-[#231d14] border border-[#6a4e23] text-[#f5e6c4] hover:border-[#c89b3c] text-[11px] font-semibold"
            >
              <Film className="w-3.5 h-3.5 text-[#c89b3c]" />
              <span>Replay Intro</span>
            </button>
          )}
          <button
            type="button"
            onClick={() => {
              sfx.previewSfx(() => sfx.click());
              onLockDebug();
            }}
            className="flex items-center gap-1 px-2.5 py-1.5 rounded bg-[#1e171a] border border-[#4a2630] text-[#fca5a5] hover:bg-[#2c1c21] text-[11px] font-medium"
          >
            <Lock className="w-3 h-3" />
            <span>Lock Debug</span>
          </button>
        </div>
      </div>

      {/* SECTION 1: AUDIO TESTER / SOUNDBOARD (Always Available) */}
      <div className="bg-[#12141a] border border-[#262c38] rounded-md p-4 space-y-3">
        <div className="flex items-center justify-between border-b border-[#222632] pb-2">
          <div className="flex items-center gap-2">
            <Volume2 className="w-4 h-4 text-[#38bdf8]" />
            <h4 className="font-bold text-[#f5e6c4] text-xs uppercase tracking-wider">
              Audio Soundboard
            </h4>
          </div>
          <span className="text-[10px] text-[#8f96a3]">
            {lastPlayedId ? `Last cue: ${lastPlayedId}` : 'Click any cue to audition'}
          </span>
        </div>

        <div className="space-y-3">
          {soundGroups.map(([groupName, cues]) => (
            <div key={groupName} className="space-y-1.5">
              <div className="text-[10px] font-semibold uppercase tracking-wider text-[#8f96a3]">
                {groupName}
              </div>
              <div className="flex flex-wrap gap-1.5">
                {cues.map((cue) => (
                  <button
                    key={cue.id}
                    type="button"
                    onClick={() => playCue(cue)}
                    className={`inline-flex items-center gap-1 px-2 py-1 rounded border text-[11px] font-medium transition-colors ${
                      lastPlayedId === cue.id
                        ? 'bg-[#1a2b3c] border-[#38bdf8] text-[#e0f2fe]'
                        : 'bg-[#181c25] border-[#2c3342] text-[#cbd0da] hover:border-[#4b556b] hover:text-white'
                    }`}
                  >
                    <Play className="w-2.5 h-2.5 text-[#38bdf8]" />
                    <span>{cue.label}</span>
                  </button>
                ))}
              </div>
            </div>
          ))}

          {/* Creatures (All 24 Species) */}
          <div className="pt-2 border-t border-[#222632] space-y-2">
            <div className="text-[10px] font-semibold uppercase tracking-wider text-[#8f96a3]">
              Creature Voices (All 24 Species)
            </div>
            <div className="flex flex-wrap items-center gap-1.5">
              <select
                value={selectedCreature}
                onChange={(e) => {
                  const kind = e.target.value as EnemyKind;
                  setSelectedCreature(kind);
                  setLastPlayedId(`creature:${kind}:aggro`);
                  sfx.previewSfx(() => sfx.creatureSound(kind, 'aggro'));
                }}
                className="flex-1 min-w-[160px] bg-[#181c25] border border-[#2c3342] rounded px-2.5 py-1 text-[11px] text-[#f5e6c4]"
              >
                {CREATURE_AUDIO_LIST.map((c) => (
                  <option key={c.kind} value={c.kind}>
                    {c.label}
                  </option>
                ))}
              </select>
              {CREATURE_EVENTS.map((ev) => {
                const cueId = `creature:${selectedCreature}:${ev.id}`;
                return (
                  <button
                    key={ev.id}
                    type="button"
                    onClick={() => {
                      setLastPlayedId(cueId);
                      sfx.previewSfx(() => sfx.creatureSound(selectedCreature, ev.id));
                    }}
                    className={`inline-flex items-center gap-1 px-2 py-1 rounded border text-[11px] font-medium transition-colors ${
                      lastPlayedId === cueId
                        ? 'bg-[#1a2b3c] border-[#38bdf8] text-[#e0f2fe]'
                        : 'bg-[#181c25] border-[#2c3342] text-[#cbd0da] hover:border-[#4b556b] hover:text-white'
                    }`}
                  >
                    <Play className="w-2.5 h-2.5 text-[#38bdf8]" />
                    <span>{ev.label}</span>
                  </button>
                );
              })}
            </div>
          </div>

          {/* Human & NPC Voices */}
          <div className="pt-2 border-t border-[#222632] space-y-2">
            <div className="text-[10px] font-semibold uppercase tracking-wider text-[#8f96a3]">
              Human & NPC Voices
            </div>
            <div className="flex flex-wrap items-center gap-1.5">
              <select
                value={selectedHumanPresetId}
                onChange={(e) => {
                  const id = e.target.value;
                  setSelectedHumanPresetId(id);
                  const preset = HUMAN_VOICE_PRESETS.find((h) => h.id === id) ?? HUMAN_VOICE_PRESETS[0];
                  setLastPlayedId(`human:${id}:greet`);
                  sfx.previewSfx(() => sfx.humanVoice(preset.profile, 'greet', 0, 1, preset.pitch));
                }}
                className="flex-1 min-w-[160px] bg-[#181c25] border border-[#2c3342] rounded px-2.5 py-1 text-[11px] text-[#f5e6c4]"
              >
                {HUMAN_VOICE_PRESETS.map((h) => (
                  <option key={h.id} value={h.id}>
                    {h.label}
                  </option>
                ))}
              </select>
              {HUMAN_VOICE_EVENTS.map((ev) => {
                const preset =
                  HUMAN_VOICE_PRESETS.find((h) => h.id === selectedHumanPresetId) ??
                  HUMAN_VOICE_PRESETS[0];
                const cueId = `human:${preset.id}:${ev.id}`;
                return (
                  <button
                    key={ev.id}
                    type="button"
                    onClick={() => {
                      setLastPlayedId(cueId);
                      sfx.previewSfx(() =>
                        sfx.humanVoice(preset.profile, ev.id, 0, 1, preset.pitch)
                      );
                    }}
                    className={`inline-flex items-center gap-1 px-2 py-1 rounded border text-[11px] font-medium transition-colors ${
                      lastPlayedId === cueId
                        ? 'bg-[#1a2b3c] border-[#38bdf8] text-[#e0f2fe]'
                        : 'bg-[#181c25] border-[#2c3342] text-[#cbd0da] hover:border-[#4b556b] hover:text-white'
                    }`}
                  >
                    <Play className="w-2.5 h-2.5 text-[#38bdf8]" />
                    <span>{ev.label}</span>
                  </button>
                );
              })}
            </div>
          </div>
        </div>
      </div>

      {/* SECTION 2: TIME OF DAY & WEATHER (In-Game) */}
      {inGame && debug && dayInfo && (
        <div className="bg-[#12141a] border border-[#262c38] rounded-md p-4 space-y-3.5">
          <div className="flex flex-wrap items-center justify-between gap-2 border-b border-[#222632] pb-2">
            <div className="flex items-center gap-2">
              <Clock className="w-4 h-4 text-[#f59e0b]" />
              <h4 className="font-bold text-[#f5e6c4] text-xs uppercase tracking-wider">
                Time of Day & Weather
              </h4>
            </div>
            <div className="flex items-center gap-2 text-[11px] font-mono-num">
              <span className="px-2 py-0.5 rounded bg-[#1b202b] border border-[#2e3545] text-[#f5e6c4]">
                Day {debug.dayCount} · {formatClock(debug.timeOfDay)} ({dayInfo.phase})
              </span>
              <button
                type="button"
                onClick={() => debug.onToggleFreezeTime(!debug.freezeTime)}
                className={`inline-flex items-center gap-1 px-2 py-0.5 rounded border text-[11px] font-semibold ${
                  debug.freezeTime
                    ? 'bg-[#173046] border-[#38bdf8] text-[#7dd3fc]'
                    : 'bg-[#1a1e28] border-[#2e3545] text-[#9aa0ac] hover:text-white'
                }`}
              >
                <Snowflake className="w-3 h-3" />
                <span>{debug.freezeTime ? 'Frozen' : 'Freeze Time'}</span>
              </button>
            </div>
          </div>

          <div className="space-y-1.5">
            <input
              type="range"
              min="0"
              max="0.995"
              step="0.005"
              value={debug.timeOfDay}
              onChange={(e) => debug.onSetTimeOfDay(Number(e.target.value))}
              className="w-full h-2 bg-[#252a36] rounded-lg appearance-none cursor-pointer"
            />
            <div className="flex flex-wrap gap-1.5">
              {[
                { label: 'Dawn (05:30)', val: 0.23 },
                { label: 'Morning (09:00)', val: 0.375 },
                { label: 'Noon (12:00)', val: 0.5 },
                { label: 'Dusk (19:00)', val: 0.79 },
                { label: 'Night (23:30)', val: 0.98 },
                { label: '+1h', val: (debug.timeOfDay + 1 / 24) % 1 },
                { label: '+6h', val: (debug.timeOfDay + 6 / 24) % 1 },
              ].map((p) => (
                <button
                  key={p.label}
                  type="button"
                  onClick={() => debug.onSetTimeOfDay(p.val)}
                  className="px-2.5 py-1 rounded bg-[#181c25] border border-[#2c3342] hover:border-[#c89b3c] text-[#e7e5e0] text-[11px]"
                >
                  {p.label}
                </button>
              ))}
            </div>
          </div>

          <div className="pt-1 space-y-1.5">
            <div className="flex items-center gap-1.5 text-[10px] font-semibold uppercase tracking-wider text-[#8f96a3]">
              <CloudRain className="w-3.5 h-3.5 text-[#38bdf8]" />
              <span>Active Weather</span>
            </div>
            <div className="grid grid-cols-3 sm:grid-cols-6 gap-1.5">
              {WEATHER_LIST.map((w) => {
                const active = debug.weather === w;
                const meta = BIOME_WEATHER_META[w];
                return (
                  <button
                    key={w}
                    type="button"
                    onClick={() => debug.onSetWeather(w)}
                    title={meta.hint}
                    className={`px-2 py-1.5 rounded border text-[11px] font-medium capitalize transition-colors ${
                      active
                        ? 'bg-[#1b2b3d] border-[#38bdf8] text-[#e0f2fe]'
                        : 'bg-[#181c25] border-[#2c3342] text-[#9aa0ac] hover:text-white'
                    }`}
                  >
                    {meta.label}
                  </button>
                );
              })}
            </div>
          </div>
        </div>
      )}

      {/* SECTION 3: PLAYER VITALS, PROGRESSION & ASSET SPAWNING (In-Game) */}
      {inGame && debug && ps && (
        <div className="bg-[#12141a] border border-[#262c38] rounded-md p-4 space-y-4">
          <div className="flex flex-wrap items-center justify-between gap-2 border-b border-[#222632] pb-2">
            <div className="flex items-center gap-2">
              <User className="w-4 h-4 text-[#34d399]" />
              <h4 className="font-bold text-[#f5e6c4] text-xs uppercase tracking-wider">
                Player Stats & Quick Actions
              </h4>
            </div>
            <div className="flex flex-wrap gap-1.5">
              <button
                type="button"
                onClick={debug.onFullRestore}
                className="px-2.5 py-1 rounded bg-[#143326] border border-[#276749] text-[#6ee7b7] hover:brightness-110 text-[11px] font-semibold"
              >
                Full Restore
              </button>
              <button
                type="button"
                onClick={debug.onRepairAllGear}
                className="px-2.5 py-1 rounded bg-[#232116] border border-[#6a5223] text-[#fde68a] hover:brightness-110 text-[11px] font-semibold"
              >
                Repair Gear
              </button>
              <button
                type="button"
                onClick={debug.onUnlockAllSpells}
                className="px-2.5 py-1 rounded bg-[#1f1833] border border-[#5b3d99] text-[#ddd6fe] hover:brightness-110 text-[11px] font-semibold"
              >
                All Spells
              </button>
              <button
                type="button"
                onClick={debug.onRevealZoneMap}
                className="px-2.5 py-1 rounded bg-[#172536] border border-[#2e5580] text-[#bae6fd] hover:brightness-110 text-[11px] font-semibold"
              >
                Reveal Zone
              </button>
            </div>
          </div>

          {/* Numeric Vitals & Currencies */}
          <div className="grid grid-cols-2 sm:grid-cols-3 gap-2.5">
            <label className="bg-[#181c25] border border-[#282e3c] rounded p-2 space-y-1">
              <div className="flex justify-between text-[10px] text-[#8f96a3]">
                <span>HP</span>
                <span className="font-mono-num text-[#cbd0da]">max {ps.maxHp}</span>
              </div>
              <input
                type="number"
                min={1}
                max={ps.maxHp}
                value={Math.round(ps.hp)}
                onChange={(e) => debug.onPatchPlayerVitals({ hp: Number(e.target.value) })}
                className="w-full bg-[#101319] border border-[#2d3444] rounded px-2 py-1 text-xs font-mono-num text-[#f5e6c4]"
              />
            </label>

            <label className="bg-[#181c25] border border-[#282e3c] rounded p-2 space-y-1">
              <div className="flex justify-between text-[10px] text-[#8f96a3]">
                <span>MP</span>
                <span className="font-mono-num text-[#cbd0da]">max {ps.maxMp}</span>
              </div>
              <input
                type="number"
                min={0}
                max={ps.maxMp}
                value={Math.round(ps.mp)}
                onChange={(e) => debug.onPatchPlayerVitals({ mp: Number(e.target.value) })}
                className="w-full bg-[#101319] border border-[#2d3444] rounded px-2 py-1 text-xs font-mono-num text-[#f5e6c4]"
              />
            </label>

            <label className="bg-[#181c25] border border-[#282e3c] rounded p-2 space-y-1">
              <div className="flex justify-between text-[10px] text-[#8f96a3]">
                <span>Stamina</span>
                <span className="font-mono-num text-[#cbd0da]">max {ps.maxStamina}</span>
              </div>
              <input
                type="number"
                min={0}
                max={ps.maxStamina}
                value={Math.round(ps.stamina)}
                onChange={(e) => debug.onPatchPlayerVitals({ stamina: Number(e.target.value) })}
                className="w-full bg-[#101319] border border-[#2d3444] rounded px-2 py-1 text-xs font-mono-num text-[#f5e6c4]"
              />
            </label>

            <label className="bg-[#181c25] border border-[#282e3c] rounded p-2 space-y-1">
              <div className="flex justify-between text-[10px] text-[#8f96a3]">
                <span>Gold</span>
                <button
                  type="button"
                  onClick={() => debug.onPatchPlayerVitals({ gold: ps.gold + 1000 })}
                  className="text-[#fbbf24] hover:underline"
                >
                  +1000
                </button>
              </div>
              <input
                type="number"
                min={0}
                max={9999999}
                value={Math.round(ps.gold)}
                onChange={(e) => debug.onPatchPlayerVitals({ gold: Number(e.target.value) })}
                className="w-full bg-[#101319] border border-[#2d3444] rounded px-2 py-1 text-xs font-mono-num text-[#fbbf24]"
              />
            </label>

            <label className="bg-[#181c25] border border-[#282e3c] rounded p-2 space-y-1">
              <div className="flex justify-between text-[10px] text-[#8f96a3]">
                <span>Fame</span>
                <button
                  type="button"
                  onClick={() => debug.onPatchPlayerVitals({ fame: ps.fame + 100 })}
                  className="text-[#fbbf24] hover:underline"
                >
                  +100
                </button>
              </div>
              <input
                type="number"
                min={0}
                max={999999}
                value={Math.round(ps.fame)}
                onChange={(e) => debug.onPatchPlayerVitals({ fame: Number(e.target.value) })}
                className="w-full bg-[#101319] border border-[#2d3444] rounded px-2 py-1 text-xs font-mono-num text-[#f5e6c4]"
              />
            </label>

            <label className="bg-[#181c25] border border-[#282e3c] rounded p-2 space-y-1">
              <div className="flex justify-between text-[10px] text-[#8f96a3]">
                <span>Reputation</span>
                <button
                  type="button"
                  onClick={() => debug.onPatchPlayerVitals({ reputation: ps.reputation + 25 })}
                  className="text-[#34d399] hover:underline"
                >
                  +25
                </button>
              </div>
              <input
                type="number"
                min={-100}
                max={500}
                value={Math.round(ps.reputation)}
                onChange={(e) => debug.onPatchPlayerVitals({ reputation: Number(e.target.value) })}
                className="w-full bg-[#101319] border border-[#2d3444] rounded px-2 py-1 text-xs font-mono-num text-[#f5e6c4]"
              />
            </label>
          </div>

          {/* Survival Needs & Saddlebag */}
          <div className="grid grid-cols-2 sm:grid-cols-4 gap-2.5">
            <label className="bg-[#181c25] border border-[#282e3c] rounded p-2 space-y-1">
              <span className="text-[10px] text-[#8f96a3] block">Hunger (%)</span>
              <input
                type="number"
                min={0}
                max={100}
                value={Math.round(ps.hunger)}
                onChange={(e) => debug.onPatchPlayerVitals({ hunger: Number(e.target.value) })}
                className="w-full bg-[#101319] border border-[#2d3444] rounded px-2 py-1 text-xs font-mono-num text-[#f5e6c4]"
              />
            </label>
            <label className="bg-[#181c25] border border-[#282e3c] rounded p-2 space-y-1">
              <span className="text-[10px] text-[#8f96a3] block">Hydration (%)</span>
              <input
                type="number"
                min={0}
                max={100}
                value={Math.round(ps.hydration)}
                onChange={(e) => debug.onPatchPlayerVitals({ hydration: Number(e.target.value) })}
                className="w-full bg-[#101319] border border-[#2d3444] rounded px-2 py-1 text-xs font-mono-num text-[#f5e6c4]"
              />
            </label>
            <label className="bg-[#181c25] border border-[#282e3c] rounded p-2 space-y-1">
              <span className="text-[10px] text-[#8f96a3] block">Rest (%)</span>
              <input
                type="number"
                min={0}
                max={100}
                value={Math.round(ps.rest)}
                onChange={(e) => debug.onPatchPlayerVitals({ rest: Number(e.target.value) })}
                className="w-full bg-[#101319] border border-[#2d3444] rounded px-2 py-1 text-xs font-mono-num text-[#f5e6c4]"
              />
            </label>
            <label className="bg-[#181c25] border border-[#282e3c] rounded p-2 space-y-1">
              <span className="text-[10px] text-[#8f96a3] block">Saddlebag Tier (0–3)</span>
              <input
                type="number"
                min={0}
                max={3}
                value={ps.saddlebagTier}
                onChange={(e) =>
                  debug.onPatchPlayerVitals({
                    saddlebagTier: Math.max(0, Math.min(3, Math.floor(Number(e.target.value)))),
                  })
                }
                className="w-full bg-[#101319] border border-[#2d3444] rounded px-2 py-1 text-xs font-mono-num text-[#f5e6c4]"
              />
            </label>
          </div>

          {/* Item & Gear Spawner */}
          <div className="pt-2 border-t border-[#222632] space-y-2.5">
            <div className="flex items-center gap-1.5 text-[10px] font-semibold uppercase tracking-wider text-[#8f96a3]">
              <Package className="w-3.5 h-3.5 text-[#c89b3c]" />
              <span>Spawn Items & Equipment</span>
            </div>

            <div className="flex flex-wrap gap-2">
              <select
                value={selectedItemId}
                onChange={(e) => setSelectedItemId(e.target.value)}
                className="flex-1 min-w-[180px] bg-[#181c25] border border-[#2c3342] rounded px-2.5 py-1.5 text-xs text-[#f5e6c4]"
              >
                {resourceKeys.map((k) => (
                  <option key={k} value={k}>
                    {RESOURCE_ITEMS[k].name} ({RESOURCE_ITEMS[k].category})
                  </option>
                ))}
              </select>
              <input
                type="number"
                min={1}
                max={99}
                value={selectedQty}
                onChange={(e) => setSelectedQty(Math.max(1, Math.min(99, Number(e.target.value) || 1)))}
                className="w-16 bg-[#181c25] border border-[#2c3342] rounded px-2 py-1.5 text-xs font-mono-num text-[#f5e6c4]"
              />
              <button
                type="button"
                onClick={() => debug.onGiveItem(selectedItemId, selectedQty)}
                className="px-3 py-1.5 rounded bg-[#c89b3c] text-[#111317] font-bold text-xs hover:brightness-110"
              >
                Give Item
              </button>
            </div>

            <div className="flex flex-wrap gap-2">
              <select
                value={selectedArchetype}
                onChange={(e) => setSelectedArchetype(e.target.value as ItemArchetype)}
                className="flex-1 min-w-[140px] bg-[#181c25] border border-[#2c3342] rounded px-2.5 py-1.5 text-xs text-[#f5e6c4]"
              >
                {FORGE_BLUEPRINTS.map((bp) => (
                  <option key={bp.archetype} value={bp.archetype}>
                    {bp.name} ({bp.slot})
                  </option>
                ))}
              </select>
              <select
                value={effectiveMat}
                onChange={(e) => setSelectedMat(e.target.value as MaterialId)}
                className="bg-[#181c25] border border-[#2c3342] rounded px-2.5 py-1.5 text-xs text-[#f5e6c4]"
              >
                {activeBp.allowedMaterials.map((m) => (
                  <option key={m} value={m}>
                    {MATERIALS[m].name}
                  </option>
                ))}
              </select>
              <button
                type="button"
                onClick={() => debug.onGiveCraftedGear(selectedArchetype, effectiveMat, 100)}
                className="inline-flex items-center gap-1 px-3 py-1.5 rounded bg-[#232b3b] border border-[#4a6285] text-[#e0f2fe] font-semibold text-xs hover:brightness-110"
              >
                <Sparkles className="w-3.5 h-3.5 text-[#38bdf8]" />
                <span>Spawn GM Gear</span>
              </button>
            </div>
          </div>

          {/* Realm Teleport */}
          <div className="pt-2 border-t border-[#222632] space-y-1.5">
            <div className="flex items-center gap-1.5 text-[10px] font-semibold uppercase tracking-wider text-[#8f96a3]">
              <Compass className="w-3.5 h-3.5 text-[#38bdf8]" />
              <span>Teleport Realm</span>
            </div>
            <div className="grid grid-cols-2 sm:grid-cols-3 gap-1.5">
              {BIOME_ORDER.map((bId) => {
                const isHere = debug.zoneId === bId;
                return (
                  <button
                    key={bId}
                    type="button"
                    onClick={() => debug.onTeleportZone(bId)}
                    className={`px-2.5 py-1.5 rounded border text-[11px] font-medium text-left truncate transition-colors ${
                      isHere
                        ? 'bg-[#1a2938] border-[#38bdf8] text-[#e0f2fe]'
                        : 'bg-[#181c25] border-[#2c3342] text-[#cbd0da] hover:border-[#c89b3c]'
                    }`}
                  >
                    {BIOME_META[bId].name}
                  </button>
                );
              })}
            </div>
          </div>
        </div>
      )}

      {/* SECTION 4: SKILL LEVELS EDITOR (In-Game) */}
      {inGame && debug && ps && (
        <div className="bg-[#12141a] border border-[#262c38] rounded-md p-4 space-y-3">
          <div className="flex flex-wrap items-center justify-between gap-2 border-b border-[#222632] pb-2">
            <div className="flex items-center gap-2">
              <Award className="w-4 h-4 text-[#f59e0b]" />
              <h4 className="font-bold text-[#f5e6c4] text-xs uppercase tracking-wider">
                Skill Levels (0 – 100)
              </h4>
            </div>
            <div className="flex flex-wrap gap-1">
              {[0, 25, 50, 75, 100].map((lvl) => (
                <button
                  key={lvl}
                  type="button"
                  onClick={() => debug.onSetAllSkills(lvl)}
                  className="px-2 py-0.5 rounded bg-[#181c25] border border-[#2c3342] hover:border-[#c89b3c] text-[10px] font-mono-num text-[#f5e6c4]"
                >
                  All {lvl}
                </button>
              ))}
            </div>
          </div>

          <input
            type="text"
            value={skillFilter}
            onChange={(e) => setSkillFilter(e.target.value)}
            placeholder="Filter skills (e.g. archery, fishing, survival)..."
            className="w-full bg-[#181c25] border border-[#2c3342] rounded px-2.5 py-1.5 text-xs text-[#f5e6c4] placeholder:text-[#6b7280]"
          />

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
            {filteredSkills.map((sk) => {
              const val = ps.skills[sk.id] ?? 0;
              return (
                <div
                  key={sk.id}
                  className="bg-[#181c25] border border-[#282e3c] rounded p-2.5 space-y-1.5"
                >
                  <div className="flex items-center justify-between gap-2">
                    <div className="min-w-0">
                      <div className="text-[11px] font-bold text-[#f5e6c4] truncate">
                        {sk.name}
                      </div>
                      <div className="text-[10px] text-[#7c8391]">{sk.category}</div>
                    </div>
                    <div className="flex items-center gap-1 shrink-0">
                      <button
                        type="button"
                        onClick={() => debug.onSetSkillLevel(sk.id, Math.max(0, val - 10))}
                        className="px-1.5 py-0.5 rounded bg-[#11141c] border border-[#2e3545] text-[10px] font-mono-num hover:border-[#637089]"
                      >
                        -10
                      </button>
                      <input
                        type="number"
                        min={0}
                        max={100}
                        step={0.5}
                        value={val}
                        onChange={(e) =>
                          debug.onSetSkillLevel(
                            sk.id,
                            Math.max(0, Math.min(100, Number(e.target.value) || 0))
                          )
                        }
                        className="w-14 bg-[#101319] border border-[#2e3545] rounded px-1.5 py-0.5 text-right text-[11px] font-mono-num text-[#f5e6c4]"
                      />
                      <button
                        type="button"
                        onClick={() => debug.onSetSkillLevel(sk.id, Math.min(100, val + 10))}
                        className="px-1.5 py-0.5 rounded bg-[#11141c] border border-[#2e3545] text-[10px] font-mono-num hover:border-[#c89b3c]"
                      >
                        +10
                      </button>
                      <button
                        type="button"
                        onClick={() => debug.onSetSkillLevel(sk.id, 100)}
                        className="px-1.5 py-0.5 rounded bg-[#231d14] border border-[#6a4e23] text-[10px] font-bold text-[#fbbf24]"
                      >
                        GM
                      </button>
                    </div>
                  </div>
                  <input
                    type="range"
                    min={0}
                    max={100}
                    step={0.5}
                    value={val}
                    onChange={(e) => debug.onSetSkillLevel(sk.id, Number(e.target.value))}
                    className="w-full h-1.5 bg-[#252a36] rounded-lg appearance-none cursor-pointer"
                  />
                </div>
              );
            })}
          </div>
        </div>
      )}
    </div>
  );
});
