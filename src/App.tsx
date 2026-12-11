import { MutableRefObject, useCallback, useEffect, useRef, useState } from 'react';
import { BankModal } from './components/BankModal';
import { CharacterPanel } from './components/CharacterPanel';
import { DialogueModal } from './components/DialogueModal';
import { ForgeModal, SmeltRecipe } from './components/ForgeModal';
import {
  ActiveCompanionCard,
  CameraControlsCluster,
  ContextualActionButtons,
  DesktopFooter,
  HudPanelType,
  MobileControlPads,
  MobileNavDock,
  MobileVitalsCard,
  PlayHeader,
} from './components/GameHud';
import { MarketModal } from './components/MarketModal';
import { OpeningCutscene } from './components/OpeningCutscene';
import { DebugBridge } from './components/DebugTabPanel';
import { SettingsModal } from './components/SettingsModal';
import { StoryIntroModal } from './components/StoryIntroModal';
import { TitleScreen } from './components/TitleScreen';
import { TrackedSkillBar } from './components/TrackedSkillBar';
import { WorldMapModal } from './components/WorldMapModal';
import { Minus, Plus } from 'lucide-react';
import {
  GameSettings,
  DEFAULT_SETTINGS,
  loadStoredSettings,
  saveStoredSettings,
  applyGlobalTheme,
  getAccentHsl,
} from './game/settings';
import {
  BIOME_WEATHER_META,
  DAY_CYCLE_SECONDS,
  EncumbranceTier,
  FISHING_MILESTONES,
  FORGE_BLUEPRINTS,
  FieldCraftRecipe,
  MARKET_EVENTS,
  MATERIALS,
  RESOURCE_ITEMS,
  RUMOR_ENTRIES,
  RUNE_ETCH_RECIPES,
  SPELLS,
  SPELL_MAP,
  STARTER_RUMOR_IDS,
  WORLD_CHRONICLE_ENTRIES,
  applyDuplicateTameTraining,
  attemptLockpick,
  awardActiveCompanionXp,
  computeNodeDepletionPenalty,
  computeSkillDifficulty,
  createCompanionFromEnemy,
  createInitialFishingStats,
  createInitialQuests,
  createItemFromTemplate,
  createStarterLoadout,
  createUnidentifiedRelic,
  ensureNpcCombatStats,
  evaluateTamingAttempt,
  findFishableWaterSpot,
  generateTreasureClue,
  getBestCarriedArrows,
  getBonusMonsterReagentDrop,
  getCartographyRevealRadius,
  getCartographySecretSenseRange,
  getCompanionPlayerBonuses,
  getCreatureTamingSpec,
  getDialogueTree,
  getEffectiveBuffModifiers,
  getEncumbranceInfo,
  getEnemyAlignment,
  getFameGainForKill,
  getFameInfo,
  getInventoryWeight,
  getItemDamageRange,
  getItemDisplayName,
  getItemEffectiveMultiplier,
  getNpcAlignment,
  getNpcAmbientBark,
  getPlayerFishingGearAndBait,
  getPlayerMaxCarryWeight,
  getReputationDeltaForKill,
  getReputationTitle,
  getResourceBaseRespawnSeconds,
  getSkillDisplayName,
  getSkillRankInfo,
  getSpellPower,
  getSpellReagentSaveChance,
  getStarterKnownSpells,
  identifyRelicItem,
  isItemWorn,
  isResourceNodeKind,
  normalizeEquipSlot,
  normalizeOriginToCurrent,
  normalizePlayerEquipment,
  rollBountyContracts,
  rollExplorationEventDrop,
  rollFishCatchWeightLb,
  rollFishingCatch,
  rollGearSalvage,
  rollCraftedEquipment,
  rollNextWeather,
  rollTimeSpecificRealmEvent,
  rollTreasureDigLoot,
} from './game/data';
import {
  getDayPhaseInfo,
  invalidateNodeChunkCache,
  isoToWorldRot,
  renderWorldScene,
  unrotateGrid,
  worldToIsoRot,
} from './game/pixelRenderer';
import { getNpcPitchBias, getNpcVoiceProfile, sfx } from './game/sound';
import {
  BiomeId,
  BuildingPortal,
  CharacterAppearance,
  CompanionStance,
  DialogueChoice,
  EconomyState,
  Enemy,
  EquipSlot,
  FloatingText,
  GameItem,
  GameScreen,
  GroundLoot,
  ItemArchetype,
  MaterialId,
  NPC,
  Particle,
  PlayerCorpse,
  PlayerState,
  Projectile,
  QuestProgress,
  SkillId,
  SpellId,
  TileType,
  TimedBuff,
  TreasureMapClue,
  WeatherKind,
  WorldMap,
  WorldNode,
  ZoneData,
  ZonePortal,
} from './game/types';
import { BIOME_META, BIOME_ORDER, MAP_SIZE, PLAYER_SPAWN, generateWorld } from './game/worldGen';

const SAVE_KEY = 'valenford_rpg_save_v1';

function calcAudioPan(entityX: number, playerX: number): number {
  const rel = (entityX - playerX) / 9;
  return rel < -0.85 ? -0.85 : rel > 0.85 ? 0.85 : rel;
}

const MINIMAP_TILE_RGB: Record<TileType, [number, number, number]> = {
  grass: [61, 94, 55],
  forest_floor: [38, 64, 38],
  dirt: [122, 90, 61],
  cobble: [99, 104, 115],
  forge_floor: [122, 69, 54],
  stone: [85, 89, 97],
  ruins_floor: [50, 55, 66],
  water: [43, 93, 130],
  sand: [184, 154, 100],
  bridge: [141, 91, 52],
  wood_floor: [124, 88, 56],
  carpet: [139, 38, 53],
  wall: [31, 34, 41],
};

const MINIMAP_TILE_HEX: Record<TileType, string> = {
  grass: '#3d5e37',
  forest_floor: '#264026',
  dirt: '#7a5a3d',
  cobble: '#636873',
  forge_floor: '#7a4536',
  stone: '#555961',
  ruins_floor: '#323742',
  water: '#2b5d82',
  sand: '#b89a64',
  bridge: '#8d5b34',
  wood_floor: '#7c5838',
  carpet: '#8b2635',
  wall: '#1f2229',
};

function useLazyRef<T>(init: () => T): MutableRefObject<T> {
  const ref = useRef<T | null>(null);
  if (ref.current === null) {
    ref.current = init();
  }
  return ref as MutableRefObject<T>;
}

function getCreatureLevel(enemy: { maxHp: number; damage: number; isBoss?: boolean; isElite?: boolean }): number {
  let base = Math.max(1, Math.round((enemy.maxHp + enemy.damage * 2.5) / 10));
  if (enemy.isElite) base = Math.round(base * 1.5);
  if (enemy.isBoss) base = Math.round(base * 2.5);
  return Math.max(1, Math.min(100, base));
}

const REST_FOOD_PRIORITY = [
  'trail_rations',
  'wild_berries',
  'hearth_bread',
  'seared_fillet',
  'roasted_venison',
  'cooked_steak_herb',
  'spiced_cider',
];

const REST_KINDLING_PRIORITY = ['oak_timber', 'coal', 'yew_timber', 'lantern_oil'];

const TOWN_HEARTH_FEE = 8;

function findRestFood(inventory: GameItem[]): GameItem | undefined {
  for (const tid of REST_FOOD_PRIORITY) {
    const match = inventory.find((i) => i.templateId === tid && i.quantity > 0);
    if (match) return match;
  }
  return inventory.find((i) => (i.restoreFood ?? 0) > 0 && i.quantity > 0);
}

function findRestKindling(inventory: GameItem[]): GameItem | undefined {
  for (const tid of REST_KINDLING_PRIORITY) {
    const match = inventory.find((i) => i.templateId === tid && i.quantity > 0);
    if (match) return match;
  }
  return undefined;
}

function createFreshPlayer(appearance: CharacterAppearance): PlayerState {
  const loadout = createStarterLoadout(appearance);
  const startMaxHp = 100 + Math.floor((loadout.skills.swordsmanship + loadout.skills.parrying) * 0.8);
  const startMaxMp = 50 + Math.floor(loadout.skills.magery * 1.2);
  const startMaxStam = 100 + Math.floor((loadout.skills.tactics ?? 0) * 0.6);

  return {
    x: PLAYER_SPAWN.x,
    y: PLAYER_SPAWN.y,
    vx: 0,
    vy: 0,
    targetX: null,
    targetY: null,
    facing: 'S',
    hp: startMaxHp,
    maxHp: startMaxHp,
    mp: startMaxMp,
    maxMp: startMaxMp,
    stamina: startMaxStam,
    maxStamina: startMaxStam,
    gold: loadout.gold,
    appearance,
    skills: loadout.skills,
    skillXp: loadout.skillXp,
    equipment: loadout.equipment,
    altWeapon: null,
    altOffhand: null,
    inventory: loadout.inventory,
    bankItems: [],
    saddlebagTier: 0,
    activeBuffs: [],
    fishingStats: createInitialFishingStats(),
    contracts: rollBountyContracts(),
    attackTimer: 0,
    attackCooldown: 0,
    blocking: false,
    dodgeTimer: 0,
    dodgeCooldown: 0,
    invulnTimer: 0,
    walkCycle: 0,
    moveBlend: 0,
    hitFlash: 0,
    kills: 0,
    itemsForged: 0,
    reputation: 0,
    fame: 0,
    isDead: false,
    hunger: 100,
    hydration: 100,
    rest: 100,
    companions: [],
    encounteredCreatures: [],
    knownRumors: [...STARTER_RUMOR_IDS],
    knownChronicles: [],
    discoveredRealms: ['valenford'],
    metNpcs: [],
    knownSpells: getStarterKnownSpells(appearance),
    pinnedSpells: getStarterKnownSpells(appearance).slice(0, 4),
    attunedWaystones: ['waystone_valenford_west'],
    customWaypoint: null,
    defeatedElites: [],
    treasureClues: [],
    discoveredStructures: [],
    activeSpellId:
      appearance.origin === 'Caster' ||
      (appearance.origin === 'Custom' && appearance.customSkills?.includes('magery'))
        ? 'arcane_bolt'
        : 'spark_dart',
  };
}

function createInitialEconomy(): EconomyState {
  const firstEvt = MARKET_EVENTS[0];
  return {
    supplyDemand: {},
    activeEvent: { ...firstEvt, remainingSec: 95 },
    tickTimer: 0,
  };
}

export default function App() {
  const [screen, setScreen] = useState<GameScreen>('TITLE');
  const [hasSave, setHasSave] = useState<boolean>(() => {
    try {
      return !!localStorage.getItem(SAVE_KEY);
    } catch {
      return false;
    }
  });

  const buildBlockedNodeGrids = (zones: Record<BiomeId, ZoneData>) => {
    const byZone = {} as Record<BiomeId, Map<number, WorldNode>>;
    const interiors = new Map<string, Map<number, WorldNode>>();
    for (const zoneId of BIOME_ORDER) {
      const zMap = new Map<number, WorldNode>();
      for (const n of zones[zoneId].nodes) {
        if (!n.blocksMovement) continue;
        const key = (n.y << 10) | n.x;
        if (n.interiorId) {
          let mapGrid = interiors.get(n.interiorId);
          if (!mapGrid) {
            mapGrid = new Map<number, WorldNode>();
            interiors.set(n.interiorId, mapGrid);
          }
          mapGrid.set(key, n);
        } else {
          zMap.set(key, n);
        }
      }
      byZone[zoneId] = zMap;
    }
    return { byZone, interiors };
  };

  type ZoneScenePartition = {
    outdoorNodes: WorldNode[];
    outdoorNodeGrid: Map<number, WorldNode[]>;
    interiorNodes: Map<string, WorldNode[]>;
    outdoorNpcs: NPC[];
    interiorNpcs: Map<string, NPC[]>;
    outdoorEnemies: Enemy[];
    interiorEnemies: Map<string, Enemy[]>;
    buildingsByInterior: Map<string, BuildingPortal>;
  };

  const buildScenePartition = (zones: Record<BiomeId, ZoneData>): Record<BiomeId, ZoneScenePartition> => {
    const out = {} as Record<BiomeId, ZoneScenePartition>;
    for (const zoneId of BIOME_ORDER) {
      const z = zones[zoneId];
      const outdoorNodes: WorldNode[] = [];
      const outdoorNodeGrid = new Map<number, WorldNode[]>();
      const interiorNodes = new Map<string, WorldNode[]>();
      for (const n of z.nodes) {
        if (n.interiorId) {
          let list = interiorNodes.get(n.interiorId);
          if (!list) {
            list = [];
            interiorNodes.set(n.interiorId, list);
          }
          list.push(n);
        } else {
          outdoorNodes.push(n);
          const cellKey = ((Math.floor(n.y) >> 2) << 10) | (Math.floor(n.x) >> 2);
          let cellList = outdoorNodeGrid.get(cellKey);
          if (!cellList) {
            cellList = [];
            outdoorNodeGrid.set(cellKey, cellList);
          }
          cellList.push(n);
        }
      }
      const outdoorNpcs: NPC[] = [];
      const interiorNpcs = new Map<string, NPC[]>();
      for (const npc of z.npcs) {
        ensureNpcCombatStats(npc);
        if (npc.interiorId) {
          let list = interiorNpcs.get(npc.interiorId);
          if (!list) {
            list = [];
            interiorNpcs.set(npc.interiorId, list);
          }
          list.push(npc);
        } else {
          outdoorNpcs.push(npc);
        }
      }
      const outdoorEnemies: Enemy[] = [];
      const interiorEnemies = new Map<string, Enemy[]>();
      for (const en of z.enemies) {
        if (en.interiorId) {
          let list = interiorEnemies.get(en.interiorId);
          if (!list) {
            list = [];
            interiorEnemies.set(en.interiorId, list);
          }
          list.push(en);
        } else {
          outdoorEnemies.push(en);
        }
      }
      const buildingsByInterior = new Map<string, BuildingPortal>();
      for (const b of z.buildings) {
        buildingsByInterior.set(b.interiorId, b);
      }
      out[zoneId] = {
        outdoorNodes,
        outdoorNodeGrid,
        interiorNodes,
        outdoorNpcs,
        interiorNpcs,
        outdoorEnemies,
        interiorEnemies,
        buildingsByInterior,
      };
    }
    return out;
  };

  // Mutable simulation refs for smooth 60fps canvas loop (lazy-initialized once per mount)
  const worldRef = useLazyRef<{ zones: Record<BiomeId, ZoneData> }>(() => generateWorld());
  const blockedNodeGridsRef = useLazyRef<{
    byZone: Record<BiomeId, Map<number, WorldNode>>;
    interiors: Map<string, Map<number, WorldNode>>;
  }>(() => buildBlockedNodeGrids(worldRef.current.zones));
  const scenePartitionRef = useLazyRef<Record<BiomeId, ZoneScenePartition>>(() =>
    buildScenePartition(worldRef.current.zones)
  );
  const respawningNodesRef = useRef<Set<WorldNode>>(new Set());
  const nodeRecoveryRatesRef = useRef<Map<WorldNode, number>>(new Map());
  const openedChestIdsRef = useRef<Set<string>>(new Set());
  const currentZoneRef = useRef<BiomeId>('valenford');

  const createEmptyExplored = () =>
    Array.from({ length: MAP_SIZE }, () => Array<boolean>(MAP_SIZE).fill(false));
  const createEmptyExploredByZone = () => {
    const obj = {} as Record<BiomeId, boolean[][]>;
    for (const id of BIOME_ORDER) obj[id] = createEmptyExplored();
    return obj;
  };
  const exploredByZoneRef = useLazyRef<Record<BiomeId, boolean[][]>>(() => createEmptyExploredByZone());
  const cachedExploredRleRef = useRef<Partial<Record<BiomeId, string>>>({});
  const dirtyExploredZonesRef = useRef<Set<BiomeId>>(new Set(BIOME_ORDER));

  const encodeExplored = (grid: boolean[][]): string => {
    const parts: string[] = [];
    let curr = false;
    let run = 0;
    for (let y = 0; y < MAP_SIZE; y++) {
      const row = grid[y];
      for (let x = 0; x < MAP_SIZE; x++) {
        const val = !!(row && row[x]);
        if (run === 0) {
          curr = val;
          run = 1;
        } else if (val === curr) {
          run++;
        } else {
          parts.push(`${curr ? '1' : '0'}:${run}`);
          curr = val;
          run = 1;
        }
      }
    }
    if (run > 0) parts.push(`${curr ? '1' : '0'}:${run}`);
    return parts.join(',');
  };

  const decodeExplored = (raw: unknown): boolean[][] => {
    const grid = createEmptyExplored();
    if (typeof raw === 'string') {
      const tokens = raw.split(',');
      let idx = 0;
      for (const tok of tokens) {
        const [flag, countStr] = tok.split(':');
        const val = flag === '1';
        const count = Number(countStr) || 0;
        if (val) {
          for (let k = 0; k < count && idx < MAP_SIZE * MAP_SIZE; k++) {
            const y = Math.floor(idx / MAP_SIZE);
            const x = idx % MAP_SIZE;
            grid[y][x] = true;
            idx++;
          }
        } else {
          idx += count;
        }
      }
      return grid;
    }
    if (Array.isArray(raw) && raw.length === MAP_SIZE) {
      return raw;
    }
    return grid;
  };

  const playerRef = useLazyRef<PlayerState>(() =>
    createFreshPlayer({
      name: 'Alden',
      origin: 'Warrior',
      skinColor: '#dfb08c',
      hairStyle: 'short',
      hairColor: '#6b4226',
    })
  );
  const questsRef = useLazyRef<QuestProgress[]>(() => createInitialQuests());
  const economyRef = useLazyRef<EconomyState>(() => createInitialEconomy());
  const lootRef = useRef<GroundLoot[]>([]);
  const corpsesRef = useRef<PlayerCorpse[]>([]);
  const projectilesRef = useRef<Projectile[]>([]);
  const particlesRef = useRef<Particle[]>([]);
  const floatTextsRef = useRef<FloatingText[]>([]);
  const keysRef = useRef<Set<string>>(new Set());
  const joystickRef = useRef<{ active: boolean; x: number; y: number }>({ active: false, x: 0, y: 0 });
  const joystickPointerIdRef = useRef<number | null>(null);
  const joystickBaseRef = useRef<HTMLDivElement | null>(null);
  const joystickKnobRef = useRef<HTMLDivElement | null>(null);
  const touchBlockingRef = useRef<boolean>(false);
  const stepTimerRef = useRef<number>(0);
  const timeOfDayRef = useRef<number>(0.36);
  const dayCountRef = useRef<number>(1);
  const survivalWarnRef = useRef<{ hunger: boolean; hydration: boolean; rest: boolean }>({
    hunger: false,
    hydration: false,
    rest: false,
  });
  const lastAutoSaveAtRef = useRef<number>(0);
  const autoSaveTimerRef = useRef<number | null>(null);
  const lastFogRevealPosRef = useRef<{ x: number; y: number }>({ x: PLAYER_SPAWN.x, y: PLAYER_SPAWN.y });
  const fogTileXpAccumRef = useRef<number>(0);
  const cartographyEventAccumRef = useRef<number>(0);
  const timeEventCheckAccumRef = useRef<number>(0);
  const lastTimeEventAtRef = useRef<number>(0);
  const sensedSecretsRef = useRef<Set<string>>(new Set());
  const hoverWorldRef = useRef<{ wx: number; wy: number } | null>(null);
  const currentInteriorRef = useRef<string | null>(null);
  const overworldReturnPosRef = useRef<{ x: number; y: number }>({ x: PLAYER_SPAWN.x, y: PLAYER_SPAWN.y });
  const pendingBuildingEnterRef = useRef<string | null>(null);
  const pendingZonePortalRef = useRef<string | null>(null);
  const pendingNpcTalkRef = useRef<string | null>(null);
  const pendingNodeHarvestRef = useRef<string | null>(null);
  const holdActionRef = useRef<{
    kind: 'melee' | 'power' | 'gather';
    nodeId?: string;
    enemyId?: string;
  } | null>(null);
  const bufferedActionRef = useRef<{
    kind: 'melee' | 'power' | 'cast' | 'gather';
    nodeId?: string;
    expiresAt: number;
  } | null>(null);
  const lastProximityKeyRef = useRef<string>('');
  const lastVitalsKeyRef = useRef<string>('');
  const lastEncumbranceTierRef = useRef<EncumbranceTier>('normal');
  const doorGraceTimerRef = useRef<number>(0);
  const cameraZoomRef = useRef<number>(1);
  const cameraRotRef = useRef<number>(0);
  const pinchRef = useRef<{ dist: number; zoom: number } | null>(null);
  const justPinchedRef = useRef<number>(0);
  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const minimapRef = useRef<HTMLCanvasElement | null>(null);
  const minimapZoneCanvasesRef = useRef<Partial<Record<BiomeId, HTMLCanvasElement>>>({});
  const minimapZoneReadyRef = useRef<Set<BiomeId>>(new Set());
  const minimapInteriorCacheRef = useRef<WeakMap<WorldMap, HTMLCanvasElement>>(new WeakMap());
  const nearbyNodeRef = useRef<WorldNode | null>(null);
  const nearbyNpcRef = useRef<NPC | null>(null);
  const nearbyCorpseRef = useRef<PlayerCorpse | null>(null);
  const canvasSizeRef = useRef<{ width: number; height: number }>({ width: 0, height: 0 });
  const pausedRef = useRef<boolean>(false);
  const npcBarkCooldownRef = useRef<Map<string, number>>(new Map());
  const lastAnyNpcBarkAtRef = useRef<number>(0);
  const creatureAggroVoiceAtRef = useRef<Map<string, number>>(new Map());
  const ambientCreatureCallTimerRef = useRef<number>(4.5);
  const fishingCastRef = useRef<{
    zoneId: BiomeId;
    waterX: number;
    waterY: number;
    phase: 'waiting' | 'bite';
    timer: number;
    castAt: number;
  } | null>(null);
  const fishingBobberScratchRef = useRef<{
    x: number;
    y: number;
    biteReady: boolean;
    castAt: number;
  }>({ x: 0, y: 0, biteReady: false, castAt: 0 });
  const weatherRef = useRef<WeatherKind>('clear');
  const weatherTimerRef = useRef<number>(95);
  const weatherHazardAccumRef = useRef<number>(0);
  const debugFreezeTimeRef = useRef<boolean>(false);
  const lockedEnemyIdRef = useRef<string | null>(null);
  const athleticsWalkAccumRef = useRef<number>(0);

  // React UI mirror state (throttled updates + modals)
  const [, setHudTick] = useState(0);
  const [muted, setMuted] = useState(false);
  const [musicOn, setMusicOn] = useState(true);
  const [touchBlockingUI, setTouchBlockingUI] = useState(false);
  const [panelOpen, setPanelOpen] = useState<'character' | 'pack' | 'skills' | 'spells' | 'quests' | 'companions' | null>(null);
  const [journalSubView, setJournalSubView] = useState<'quests' | 'chronicle' | 'rumors' | 'people' | 'guide' | 'fishing' | 'contracts'>('quests');
  const [forgeMode, setForgeMode] = useState<'anvil' | 'field' | null>(null);
  const forgeOpen = forgeMode !== null;
  const [bankModalOpen, setBankModalOpen] = useState(false);
  const [mapOpen, setMapOpen] = useState(false);
  const [autoMarchActive, setAutoMarchActive] = useState(false);
  const autoMarchActiveRef = useRef(false);
  autoMarchActiveRef.current = autoMarchActive;
  const companionScentTimerRef = useRef(18);
  const companionPetCooldownRef = useRef(0);
  const restCooldownRef = useRef<number>(0);
  const [marketState, setMarketState] = useState<{
    npcName: string;
    catalogKey: 'smith_supply' | 'armory' | 'alchemist';
  } | null>(null);
  const [dialogueState, setDialogueState] = useState<{
    npc: NPC;
    nodeId: string;
  } | null>(null);
  const [storyIntroOpen, setStoryIntroOpen] = useState(false);
  const [shrinePromptOpen, setShrinePromptOpen] = useState(false);
  const [exitConfirmOpen, setExitConfirmOpen] = useState(false);
  const [settingsOpen, setSettingsOpen] = useState(false);
  const [showOpeningCutscene, setShowOpeningCutscene] = useState(true);
  const [settings, setSettings] = useState<GameSettings>(() => loadStoredSettings());
  const settingsRef = useRef<GameSettings>(settings);
  settingsRef.current = settings;

  const [statusBoxClosed, setStatusBoxClosed] = useState(false);
  const [statusBoxMinimized, setStatusBoxMinimized] = useState(false);
  const [skillBarClosed, setSkillBarClosed] = useState(false);
  const [skillBarMinimized, setSkillBarMinimized] = useState(false);
  const [companionCardClosed, setCompanionCardClosed] = useState(false);
  const [companionCardMinimized, setCompanionCardMinimized] = useState(false);

  // Sync audio engine whenever volume or mute settings change
  useEffect(() => {
    sfx.setMasterVolume(settings.masterVolume / 100);
    sfx.setMusicVolume(settings.musicVolume / 100);
    sfx.setSfxVolume(settings.sfxVolume / 100);
    sfx.setAmbientVolume(settings.ambientVolume / 100);
    sfx.setMuted(settings.muted);
    sfx.setMusicEnabled(settings.musicEnabled);
    setMuted(settings.muted);
    setMusicOn(settings.musicEnabled);
  }, [
    settings.masterVolume,
    settings.musicVolume,
    settings.sfxVolume,
    settings.ambientVolume,
    settings.muted,
    settings.musicEnabled,
  ]);

  // Keep the login/start screen completely silent
  useEffect(() => {
    sfx.setScreenSilent(screen === 'TITLE');
  }, [screen]);

  // Synchronize dynamic UI colors, button styles, and modal glass opacity across the entire UI
  useEffect(() => {
    applyGlobalTheme(settings);
  }, [settings]);

  const handleUpdateSettings = useCallback((updater: (prev: GameSettings) => GameSettings) => {
    setSettings((prev) => {
      const next = updater(prev);
      saveStoredSettings(next);
      return next;
    });
  }, []);

  const handleResetDefaults = useCallback(() => {
    const reset = { ...DEFAULT_SETTINGS };
    setSettings(reset);
    saveStoredSettings(reset);
  }, []);

  const [trackedSkill, setTrackedSkill] = useState<SkillId>(() => {
    if (typeof window === 'undefined') return 'swordsmanship';
    try {
      const raw = localStorage.getItem('valenford_tracked_skill_v1');
      if (
        raw &&
        [
          'swordsmanship',
          'tactics',
          'parrying',
          'magery',
          'archery',
          'mining',
          'lumberjacking',
          'blacksmithing',
          'tailoring',
          'alchemy',
          'cooking',
          'tinkering',
          'runecraft',
          'mercantile',
          'taming',
          'cartography',
          'fishing',
          'athletics',
          'survival',
        ].includes(raw)
      ) {
        return raw as SkillId;
      }
    } catch {}
    return 'swordsmanship';
  });

  const handleSelectTrackedSkill = useCallback((skillId: SkillId) => {
    setTrackedSkill(skillId);
    try {
      localStorage.setItem('valenford_tracked_skill_v1', skillId);
    } catch {}
    sfx.click();
    keysRef.current.clear();
    if (typeof document !== 'undefined' && document.activeElement instanceof HTMLElement) {
      document.activeElement.blur();
    }
    canvasRef.current?.focus();
  }, []);

  const [statusMessage, setStatusMessage] = useState<string>(
    'Explore Valenford or head straight into the wilds—press [B] anytime for Field Craft.'
  );

  const addFloatText = useCallback((x: number, y: number, text: string, color: string) => {
    const arr = floatTextsRef.current;
    if (arr.length >= 24) arr.shift();
    arr.push({
      id: `${Date.now()}_${Math.random()}`,
      x,
      y,
      text,
      color,
      ttl: 1.15,
      maxTtl: 1.15,
    });
  }, []);

  const spawnParticles = useCallback((x: number, y: number, color: string, count = 8) => {
    const arr = particlesRef.current;
    const room = 140 - arr.length;
    if (room < count && arr.length > 0) {
      arr.splice(0, Math.min(arr.length, count - room));
    }
    for (let i = 0; i < count; i++) {
      arr.push({
        x,
        y,
        z: 10 + Math.random() * 12,
        vx: (Math.random() - 0.5) * 2.6,
        vy: (Math.random() - 0.5) * 2.6,
        vz: 18 + Math.random() * 20,
        color,
        size: 3,
        ttl: 0.45 + Math.random() * 0.25,
      });
    }
  }, []);

  const syncEncumbranceStatus = useCallback(
    (announce = true) => {
      const p = playerRef.current;
      const curWeight = getInventoryWeight(p.inventory);
      const maxWeight = getPlayerMaxCarryWeight(p);
      const enc = getEncumbranceInfo(curWeight, maxWeight, p.skills.athletics ?? 0);
      const prev = lastEncumbranceTierRef.current;
      if (enc.tier === prev) return;
      lastEncumbranceTierRef.current = enc.tier;
      if (!announce || p.isDead) return;
      const tierOrder: Record<EncumbranceTier, number> = {
        normal: 0,
        burdened: 1,
        encumbered: 2,
        overburdened: 3,
      };
      if (tierOrder[enc.tier] > tierOrder[prev]) {
        addFloatText(p.x, p.y - 0.55, `${enc.label} (${curWeight.toFixed(1)}/${maxWeight} lb)`, enc.color);
        setStatusMessage(
          `Pack ${enc.label} (${curWeight.toFixed(1)}/${maxWeight} lb): ${enc.summary}`
        );
      } else if (tierOrder[enc.tier] === 0 && tierOrder[prev] >= 2) {
        addFloatText(p.x, p.y - 0.45, 'Pack Lightened', '#34d399');
        setStatusMessage('Your pack is light enough to move and dodge freely.');
      }
    },
    [addFloatText]
  );

  const addInventoryItem = useCallback(
    (item: GameItem) => {
      const p = playerRef.current;
      if (item.stackable) {
        const existing = p.inventory.find((i) => i.templateId === item.templateId);
        if (existing) {
          existing.quantity += item.quantity;
          syncEncumbranceStatus(true);
          return;
        }
      }
      p.inventory.push(item);
      syncEncumbranceStatus(true);
    },
    [syncEncumbranceStatus]
  );

  const consumeInventoryQty = useCallback(
    (templateId: string, qty: number): boolean => {
      const p = playerRef.current;
      const total = p.inventory
        .filter((i) => i.templateId === templateId)
        .reduce((a, b) => a + b.quantity, 0);
      if (total < qty) return false;
      let rem = qty;
      for (let idx = p.inventory.length - 1; idx >= 0 && rem > 0; idx--) {
        if (p.inventory[idx].templateId !== templateId) continue;
        if (p.inventory[idx].quantity <= rem) {
          rem -= p.inventory[idx].quantity;
          p.inventory.splice(idx, 1);
        } else {
          p.inventory[idx].quantity -= rem;
          rem = 0;
        }
      }
      syncEncumbranceStatus(true);
      return true;
    },
    [syncEncumbranceStatus]
  );

  const consumeCraftingResourceQty = useCallback(
    (templateId: string, qty: number, allowVault = false): boolean => {
      const p = playerRef.current;
      const invTotal = p.inventory
        .filter((i) => i.templateId === templateId)
        .reduce((a, b) => a + b.quantity, 0);
      const bankTotal =
        allowVault && p.bankItems
          ? p.bankItems
              .filter((i) => i.templateId === templateId)
              .reduce((a, b) => a + b.quantity, 0)
          : 0;
      if (invTotal + bankTotal < qty) return false;
      let rem = qty;
      for (let idx = p.inventory.length - 1; idx >= 0 && rem > 0; idx--) {
        if (p.inventory[idx].templateId !== templateId) continue;
        if (p.inventory[idx].quantity <= rem) {
          rem -= p.inventory[idx].quantity;
          p.inventory.splice(idx, 1);
        } else {
          p.inventory[idx].quantity -= rem;
          rem = 0;
        }
      }
      if (rem > 0 && allowVault && p.bankItems) {
        for (let idx = p.bankItems.length - 1; idx >= 0 && rem > 0; idx--) {
          if (p.bankItems[idx].templateId !== templateId) continue;
          if (p.bankItems[idx].quantity <= rem) {
            rem -= p.bankItems[idx].quantity;
            p.bankItems.splice(idx, 1);
          } else {
            p.bankItems[idx].quantity -= rem;
            rem = 0;
          }
        }
      }
      syncEncumbranceStatus(true);
      return true;
    },
    [syncEncumbranceStatus]
  );

  const awardFame = useCallback(
    (amount: number, fx?: number, fy?: number, silent = false) => {
      if (amount <= 0) return;
      const p = playerRef.current;
      const prevTier = getFameInfo(p.fame ?? 0).tierIndex;
      p.fame = (p.fame ?? 0) + amount;
      const nextInfo = getFameInfo(p.fame);
      if (!silent && fx !== undefined && fy !== undefined) {
        addFloatText(fx, fy, `+${amount} Fame`, '#fbbf24');
      }
      if (nextInfo.tierIndex > prevTier) {
        const px = fx ?? p.x;
        const py = fy ?? p.y;
        addFloatText(px, py - 0.95, `Fame: ${nextInfo.label}!`, nextInfo.color);
        setStatusMessage(`Your renown spreads — you are now ${nextInfo.label}!`);
      }
      setHudTick((t) => t + 1);
    },
    [addFloatText]
  );

  const gainSkill = useCallback(
    (skillId: SkillId, xpGain: number, minSkill = 0) => {
      const p = playerRef.current;
      if (xpGain <= 0) return;

      const CRAFTING_SKILLS: SkillId[] = ['blacksmithing', 'tailoring', 'alchemy', 'cooking', 'tinkering', 'runecraft'];
      if (CRAFTING_SKILLS.includes(skillId) && minSkill >= 0) {
        const playerVal = p.skills[skillId];
        if (playerVal > minSkill) {
          const diff = playerVal - minSkill;
          const craftMult = Math.max(0.15, 1.0 - diff * 0.035);
          xpGain *= craftMult;
        }
      }

      const CREATURE_SKILLS: SkillId[] = ['swordsmanship', 'archery', 'tactics', 'parrying', 'magery', 'taming'];
      if (CREATURE_SKILLS.includes(skillId)) {
        const zoneId = currentZoneRef.current;
        const zone = worldRef.current.zones[zoneId];
        if (zone) {
          const interiorId = currentInteriorRef.current;
          const enemies = interiorId
            ? zone.enemies.filter((e) => e.interiorId === interiorId && !e.dead)
            : zone.enemies.filter((e) => !e.interiorId && !e.dead);
          let target: Enemy | null = null;
          if (lockedEnemyIdRef.current) {
            target = enemies.find((e) => e.id === lockedEnemyIdRef.current) ?? null;
          }
          if (!target) {
            let minDist = 6.0;
            for (const e of enemies) {
              const dx = e.x - p.x;
              const dy = e.y - p.y;
              const dist = Math.sqrt(dx * dx + dy * dy);
              if (dist < minDist) {
                minDist = dist;
                target = e;
              }
            }
          }
          if (target) {
            const creatureLv = getCreatureLevel(target);
            const playerLv = p.skills[skillId];
            if (playerLv > creatureLv) {
              const levelDiff = playerLv - creatureLv;
              const mult = Math.max(0.15, 1.0 - levelDiff * 0.04);
              xpGain *= mult;
            }
          }
        }
      }

      // Cumulative skill points earned soft cap: every 100 cumulative skill points earned lowers overall xp gain by 1%
      const totalSkillPoints = Object.values(p.skills).reduce((sum, val) => sum + (typeof val === 'number' ? val : 0), 0);
      const baselinePoints = 200;
      const pointsEarned = Math.max(0, totalSkillPoints - baselinePoints);
      const penaltyPercent = Math.floor(pointsEarned / 100);
      if (penaltyPercent > 0) {
        const globalMultiplier = Math.max(0.1, 1.0 - penaltyPercent * 0.01);
        xpGain *= globalMultiplier;
      }

      // Summoned active companion earns a small percentage of the player's XP gain toward its 100-XP level bar
      if (!p.isDead && p.companions) {
        const activeComp = p.companions.find((c) => c.active);
        if (activeComp) {
          const petXpRes = awardActiveCompanionXp(activeComp, xpGain);
          if (petXpRes.levelsGained > 0) {
            sfx.skillUp();
            spawnParticles(activeComp.x, activeComp.y, '#34d399', 14);
            addFloatText(
              activeComp.x,
              activeComp.y - 0.45,
              `${activeComp.name} Lv.${petXpRes.newLevel}!`,
              '#34d399'
            );
            setStatusMessage(
              `${activeComp.name} reached Level ${petXpRes.newLevel}! Companion abilities (+${petXpRes.hpGain} HP, +${petXpRes.dmgGain} ATK) and player bond bonus increased!`
            );
          }
        }
      }

      if (p.skills[skillId] >= 100) {
        setHudTick((t) => t + 1);
        return;
      }

      const difficulty = computeSkillDifficulty(p.skills[skillId]);
      p.skillXp[skillId] += xpGain / difficulty;

      let totalGained = 0;
      let fameBurst = 0;
      let achievedRank: { title: string; min: number; fameReward: number } | null = null;

      while (p.skillXp[skillId] >= 1 && p.skills[skillId] < 100) {
        p.skillXp[skillId] -= 1;
        const prevVal = p.skills[skillId];
        const prevFloor = Math.floor(prevVal);
        const prevRank = getSkillRankInfo(prevVal).current;
        const nextVal = Math.min(100, Number((prevVal + 0.5).toFixed(1)));
        p.skills[skillId] = nextVal;
        totalGained += Number((nextVal - prevVal).toFixed(1));

        if (skillId === 'swordsmanship' || skillId === 'parrying') {
          const buffBonus = getEffectiveBuffModifiers(p.activeBuffs, false).maxHpBonus;
          p.maxHp = 100 + Math.floor((p.skills.swordsmanship + p.skills.parrying) * 0.8) + buffBonus;
          syncEncumbranceStatus(false);
        }
        if (skillId === 'magery') {
          p.maxMp = 50 + Math.floor(p.skills.magery * 1.2);
        }
        if (skillId === 'tactics') {
          p.maxStamina = 100 + Math.floor(p.skills.tactics * 0.6);
          syncEncumbranceStatus(false);
        }
        if (skillId === 'athletics') {
          syncEncumbranceStatus(false);
        }
        if (Math.floor(nextVal) > prevFloor) {
          fameBurst += nextVal >= 50 ? 3 : 2;
        }
        const nextRank = getSkillRankInfo(nextVal).current;
        if (nextRank.min > prevRank.min) {
          achievedRank = nextRank;
          fameBurst += nextRank.fameReward;
        }
        if (nextVal >= 100) {
          p.skillXp[skillId] = 0;
          break;
        }
      }

      if (totalGained > 0) {
        const skillLabel = getSkillDisplayName(skillId);
        sfx.skillUp();
        addFloatText(p.x, p.y - 0.3, `+${totalGained.toFixed(1)} ${skillLabel}`, '#f59e0b');
        if (achievedRank) {
          if (!p.isDead) {
            p.hp = Math.min(p.maxHp, p.hp + Math.round(p.maxHp * 0.35));
            p.mp = Math.min(p.maxMp, p.mp + Math.round(p.maxMp * 0.35));
            p.stamina = Math.min(p.maxStamina, p.stamina + Math.round(p.maxStamina * 0.35));
          }
          spawnParticles(p.x, p.y, '#fbbf24', 16);
          addFloatText(
            p.x,
            p.y - 0.65,
            `${achievedRank.title} ${skillLabel}!`,
            achievedRank.min >= 90 ? '#fbbf24' : '#34d399'
          );
          setStatusMessage(
            `Skill Milestone! ${skillLabel} reached ${achievedRank.title} (${p.skills[skillId].toFixed(1)}): +${achievedRank.fameReward} Fame & Second Wind restored!`
          );
        }
        if (fameBurst > 0) {
          awardFame(fameBurst, p.x, p.y - 0.9, !achievedRank);
        }
      }

      setHudTick((t) => t + 1);
    },
    [addFloatText, awardFame, spawnParticles]
  );

  const revealAround = useCallback(
    (cx: number, cy: number, radius = 11, zoneId: BiomeId = currentZoneRef.current): number => {
      const grid = exploredByZoneRef.current[zoneId];
      if (!grid) return 0;
      const minX = Math.max(0, Math.floor(cx - radius));
      const maxX = Math.min(MAP_SIZE - 1, Math.ceil(cx + radius));
      const minY = Math.max(0, Math.floor(cy - radius));
      const maxY = Math.min(MAP_SIZE - 1, Math.ceil(cy + radius));
      const r2 = radius * radius;
      const mmCanvas = minimapZoneReadyRef.current.has(zoneId)
        ? minimapZoneCanvasesRef.current[zoneId]
        : undefined;
      const mmCtx = mmCanvas ? mmCanvas.getContext('2d') : null;
      const zoneTiles = mmCtx ? worldRef.current.zones[zoneId].map.tiles : null;
      let newlyRevealed = 0;
      for (let y = minY; y <= maxY; y++) {
        const row = grid[y];
        const tileRow = zoneTiles ? zoneTiles[y] : null;
        const dy = y - cy;
        const dy2 = dy * dy;
        for (let x = minX; x <= maxX; x++) {
          if (!row[x] && (x - cx) * (x - cx) + dy2 <= r2) {
            row[x] = true;
            newlyRevealed++;
            if (mmCtx && tileRow) {
              mmCtx.fillStyle = MINIMAP_TILE_HEX[tileRow[x]] ?? '#3d5e37';
              mmCtx.fillRect(x, y, 1, 1);
            }
          }
        }
      }
      if (newlyRevealed > 0) {
        dirtyExploredZonesRef.current.add(zoneId);
      }
      return newlyRevealed;
    },
    []
  );

  const saveGame = useCallback((silent = false) => {
    try {
      const exploredByZoneRle = {} as Record<BiomeId, string>;
      const allLandmarks: { id: string; discovered: boolean }[] = [];
      for (const id of BIOME_ORDER) {
        const z = worldRef.current.zones[id];
        if (dirtyExploredZonesRef.current.has(id) || !cachedExploredRleRef.current[id]) {
          cachedExploredRleRef.current[id] = encodeExplored(exploredByZoneRef.current[id]);
          dirtyExploredZonesRef.current.delete(id);
        }
        exploredByZoneRle[id] = cachedExploredRleRef.current[id]!;
        for (const l of z.landmarks) allLandmarks.push({ id: l.id, discovered: l.discovered });
      }
      const openedChests = Array.from(openedChestIdsRef.current);
      const depletedNodes: { id: string; biome: BiomeId; respawnTimer: number }[] = [];
      respawningNodesRef.current.forEach((n) => {
        if (n.respawnTimer > 0 && isResourceNodeKind(n.kind)) {
          depletedNodes.push({
            id: n.id,
            biome: n.biome,
            respawnTimer: Number(n.respawnTimer.toFixed(1)),
          });
        }
      });
      const payload = {
        worldFormat: 'separated_biomes_v1',
        player: playerRef.current,
        currentZone: currentZoneRef.current,
        currentInterior: currentInteriorRef.current,
        overworldReturnPos: overworldReturnPosRef.current,
        quests: questsRef.current,
        economy: economyRef.current,
        corpses: corpsesRef.current,
        mapSize: MAP_SIZE,
        exploredByZoneRle,
        landmarks: allLandmarks,
        openedChests,
        depletedNodes,
        groundLoot: lootRef.current,
        timeOfDay: timeOfDayRef.current,
        dayCount: dayCountRef.current,
        weather: weatherRef.current,
        cameraZoom: cameraZoomRef.current,
        cameraRot: cameraRotRef.current,
      };

      const writeToDisk = () => {
        try {
          localStorage.setItem(SAVE_KEY, JSON.stringify(payload));
          lastAutoSaveAtRef.current = performance.now();
          setHasSave((prev) => (prev ? prev : true));
        } catch {
          // ignore background storage errors
        }
      };

      if (silent) {
        // Defer serialization and storage write out of current 60fps frame
        if (typeof window !== 'undefined' && 'requestIdleCallback' in window) {
          (window as unknown as { requestIdleCallback: (cb: () => void) => void }).requestIdleCallback(writeToDisk);
        } else {
          setTimeout(writeToDisk, 0);
        }
      } else {
        writeToDisk();
        setStatusMessage('Progress saved locally.');
      }
    } catch {
      if (!silent) {
        setStatusMessage('Unable to access local storage for saving.');
      }
    }
  }, []);

  const scheduleAutoSave = useCallback(() => {
    if (screen !== 'PLAYING') return;
    const elapsed = performance.now() - lastAutoSaveAtRef.current;
    if (elapsed >= 10000) {
      if (autoSaveTimerRef.current !== null) {
        clearTimeout(autoSaveTimerRef.current);
        autoSaveTimerRef.current = null;
      }
      saveGame(true);
    } else if (autoSaveTimerRef.current === null) {
      autoSaveTimerRef.current = window.setTimeout(() => {
        autoSaveTimerRef.current = null;
        saveGame(true);
      }, 10000 - elapsed);
    }
  }, [saveGame, screen]);

  const unlockChronicle = useCallback(
    (chronicleId: string, silent = false): boolean => {
      const p = playerRef.current;
      const list = p.knownChronicles ?? (p.knownChronicles = []);
      if (list.includes(chronicleId)) return false;
      list.push(chronicleId);
      const entry = WORLD_CHRONICLE_ENTRIES.find((c) => c.id === chronicleId);
      if (entry && !silent) {
        addFloatText(p.x, p.y - 0.95, `Chronicle: ${entry.title}`, '#c89b3c');
        setStatusMessage(`Chronicle Recorded in Journal [J]: ${entry.chapter} — ${entry.title}`);
        sfx.coin();
      }
      gainSkill('runecraft', 0.45);
      return true;
    },
    [addFloatText, gainSkill]
  );

  const unlockRealm = useCallback((zoneId: BiomeId): boolean => {
    const p = playerRef.current;
    const list = p.discoveredRealms ?? (p.discoveredRealms = ['valenford']);
    if (list.includes(zoneId)) return false;
    list.push(zoneId);
    return true;
  }, []);

  const markNpcMet = useCallback(
    (npcId: string): boolean => {
      const p = playerRef.current;
      const list = p.metNpcs ?? (p.metNpcs = []);
      if (list.includes(npcId)) return false;
      list.push(npcId);
      scheduleAutoSave();
      setHudTick((t) => t + 1);
      return true;
    },
    [scheduleAutoSave]
  );

  const closeDialogue = useCallback(() => {
    setDialogueState((prev) => {
      if (prev?.npc) {
        const npc = prev.npc;
        npc.pauseTimer = 3.5;
        if (npc.homeX !== undefined && npc.homeY !== undefined) {
          npc.patrolProgress = Math.atan2((npc.y - npc.homeY) / 0.75, npc.x - npc.homeX);
        }
      }
      return null;
    });
  }, []);

  const clearMovementInputs = useCallback(() => {
    keysRef.current.clear();
    holdActionRef.current = null;
    bufferedActionRef.current = null;
    joystickPointerIdRef.current = null;
    joystickRef.current = { active: false, x: 0, y: 0 };
    if (joystickKnobRef.current) {
      joystickKnobRef.current.style.transform = 'translate3d(0px, 0px, 0)';
    }
    touchBlockingRef.current = false;
    setTouchBlockingUI(false);
  }, []);

  const closeModalWindows = useCallback(() => {
    setForgeMode(null);
    setBankModalOpen(false);
    setMarketState(null);
    closeDialogue();
    setPanelOpen(null);
    setMapOpen(false);
    setStoryIntroOpen(false);
    setShrinePromptOpen(false);
    setExitConfirmOpen(false);
    setSettingsOpen(false);
    clearMovementInputs();
    if (typeof document !== 'undefined' && document.activeElement instanceof HTMLElement) {
      document.activeElement.blur();
    }
    canvasRef.current?.focus();
  }, [clearMovementInputs, closeDialogue]);

  // Clear stuck movement inputs whenever any modal opens or closes, and return focus to canvas on close
  const anyModalActive = !!(
    forgeOpen ||
    bankModalOpen ||
    marketState ||
    dialogueState ||
    panelOpen ||
    mapOpen ||
    storyIntroOpen ||
    shrinePromptOpen ||
    exitConfirmOpen ||
    settingsOpen
  );
  pausedRef.current = anyModalActive;

  useEffect(() => {
    if (screen !== 'PLAYING') return;
    const canvas = canvasRef.current;
    if (!canvas) return;
    const syncSize = () => {
      const rect = canvas.getBoundingClientRect();
      const rw = Math.max(320, Math.floor(rect.width));
      const rh = Math.max(240, Math.floor(rect.height));
      canvasSizeRef.current.width = rw;
      canvasSizeRef.current.height = rh;
      if (canvas.width !== rw || canvas.height !== rh) {
        canvas.width = rw;
        canvas.height = rh;
      }
    };
    syncSize();
    if (typeof ResizeObserver !== 'undefined') {
      const ro = new ResizeObserver(syncSize);
      ro.observe(canvas);
      return () => ro.disconnect();
    }
    window.addEventListener('resize', syncSize);
    return () => window.removeEventListener('resize', syncSize);
  }, [screen]);

  useEffect(() => {
    if (screen !== 'PLAYING') return;
    clearMovementInputs();
    if (!anyModalActive) {
      if (typeof document !== 'undefined' && document.activeElement instanceof HTMLElement) {
        if (document.activeElement !== canvasRef.current) {
          document.activeElement.blur();
        }
      }
      canvasRef.current?.focus();
    }
  }, [screen, anyModalActive, clearMovementInputs]);

  const adjustZoom = useCallback(
    (deltaOrValue: number, absolute = false) => {
      const raw = absolute ? deltaOrValue : cameraZoomRef.current + deltaOrValue;
      const next = Math.max(0.55, Math.min(2.2, Number(raw.toFixed(2))));
      if (next === cameraZoomRef.current) return;
      cameraZoomRef.current = next;
      hoverWorldRef.current = null;
      scheduleAutoSave();
      setHudTick((t) => t + 1);
    },
    [scheduleAutoSave]
  );

  const rotateCamera = useCallback(
    (delta: number) => {
      cameraRotRef.current = ((cameraRotRef.current + delta) % 4 + 4) % 4;
      hoverWorldRef.current = null;
      scheduleAutoSave();
      setHudTick((t) => t + 1);
    },
    [scheduleAutoSave]
  );

  // Flush auto-save immediately on tab switch, mobile app backgrounding, or page close
  useEffect(() => {
    if (screen !== 'PLAYING') return;
    const flushSave = () => {
      if (autoSaveTimerRef.current !== null) {
        clearTimeout(autoSaveTimerRef.current);
        autoSaveTimerRef.current = null;
      }
      saveGame(true);
    };
    const onVisibilityChange = () => {
      if (document.visibilityState === 'hidden') flushSave();
    };
    document.addEventListener('visibilitychange', onVisibilityChange);
    window.addEventListener('pagehide', flushSave);
    window.addEventListener('beforeunload', flushSave);
    return () => {
      document.removeEventListener('visibilitychange', onVisibilityChange);
      window.removeEventListener('pagehide', flushSave);
      window.removeEventListener('beforeunload', flushSave);
      if (autoSaveTimerRef.current !== null) {
        clearTimeout(autoSaveTimerRef.current);
        autoSaveTimerRef.current = null;
      }
    };
  }, [saveGame, screen]);

  const handleStartNew = (appearance: CharacterAppearance) => {
    worldRef.current = generateWorld();
    blockedNodeGridsRef.current = buildBlockedNodeGrids(worldRef.current.zones);
    scenePartitionRef.current = buildScenePartition(worldRef.current.zones);
    respawningNodesRef.current.clear();
    nodeRecoveryRatesRef.current.clear();
    openedChestIdsRef.current.clear();
    exploredByZoneRef.current = createEmptyExploredByZone();
    cachedExploredRleRef.current = {};
    dirtyExploredZonesRef.current = new Set(BIOME_ORDER);
    minimapZoneReadyRef.current.clear();
    currentZoneRef.current = 'valenford';
    currentInteriorRef.current = null;
    overworldReturnPosRef.current = { x: PLAYER_SPAWN.x, y: PLAYER_SPAWN.y };
    pendingBuildingEnterRef.current = null;
    pendingZonePortalRef.current = null;
    doorGraceTimerRef.current = 0;
    playerRef.current = createFreshPlayer(appearance);
    revealAround(PLAYER_SPAWN.x, PLAYER_SPAWN.y, 14, 'valenford');
    lastFogRevealPosRef.current = { x: PLAYER_SPAWN.x, y: PLAYER_SPAWN.y };
    fogTileXpAccumRef.current = 0;
    cartographyEventAccumRef.current = 0;
    timeEventCheckAccumRef.current = 0;
    lastTimeEventAtRef.current = 0;
    sensedSecretsRef.current.clear();
    questsRef.current = createInitialQuests();
    economyRef.current = createInitialEconomy();
    lootRef.current = [];
    corpsesRef.current = [];
    projectilesRef.current = [];
    particlesRef.current = [];
    floatTextsRef.current = [];
    timeOfDayRef.current = 0.36;
    dayCountRef.current = 1;
    weatherRef.current = 'clear';
    weatherTimerRef.current = 95;
    weatherHazardAccumRef.current = 0;
    lockedEnemyIdRef.current = null;
    athleticsWalkAccumRef.current = 0;
    survivalWarnRef.current = { hunger: false, hydration: false, rest: false };
    lastEncumbranceTierRef.current = getEncumbranceInfo(
      getInventoryWeight(playerRef.current.inventory),
      getPlayerMaxCarryWeight(playerRef.current),
      playerRef.current.skills.athletics ?? 0
    ).tier;
    cameraZoomRef.current = 1;
    cameraRotRef.current = 0;
    const normalizedOrigin = normalizeOriginToCurrent(appearance.origin);
    const defaultTracked: SkillId =
      normalizedOrigin === 'Custom'
        ? appearance.customSkills?.[0] ?? 'swordsmanship'
        : normalizedOrigin === 'Crafter'
        ? 'blacksmithing'
        : normalizedOrigin === 'Caster'
        ? 'magery'
        : normalizedOrigin === 'Merchant'
        ? 'mercantile'
        : 'swordsmanship';
    setTrackedSkill(defaultTracked);
    try {
      localStorage.setItem('valenford_tracked_skill_v1', defaultTracked);
    } catch {}
    npcBarkCooldownRef.current.clear();
    restCooldownRef.current = 0;
    lastAnyNpcBarkAtRef.current = 0;
    creatureAggroVoiceAtRef.current.clear();
    ambientCreatureCallTimerRef.current = 4.5;
    setJournalSubView('quests');
    setExitConfirmOpen(false);
    setStoryIntroOpen(true);
    debugFreezeTimeRef.current = false;
    setSettings((prev) => (prev.debugUnlocked ? { ...prev, debugUnlocked: false } : prev));
    setScreen('PLAYING');
    sfx.setScreenSilent(false);
    sfx.setSpiritMode(false);
    sfx.startMusic();
    sfx.startAmbience();
    sfx.updateAmbience(timeOfDayRef.current, {
      biome: currentZoneRef.current,
      isIndoors: false,
      isDead: false,
      paused: false,
      weather: weatherRef.current,
    });
    saveGame(true);
    setStatusMessage(
      `Welcome to Valenford, ${appearance.name}. Speak with Herald Rowan in the plaza or open your Journal (J) & Atlas (M) anytime.`
    );
  };

  const handleLoadSave = () => {
    try {
      const raw = localStorage.getItem(SAVE_KEY);
      if (!raw) return;
      const parsed = JSON.parse(raw);
      worldRef.current = generateWorld();
      blockedNodeGridsRef.current = buildBlockedNodeGrids(worldRef.current.zones);
      scenePartitionRef.current = buildScenePartition(worldRef.current.zones);
      respawningNodesRef.current.clear();
      nodeRecoveryRatesRef.current.clear();
      openedChestIdsRef.current.clear();
      cachedExploredRleRef.current = {};
      dirtyExploredZonesRef.current = new Set(BIOME_ORDER);
      minimapZoneReadyRef.current.clear();
      playerRef.current = {
        isDead: false,
        hunger: 100,
        hydration: 100,
        rest: 100,
        reputation: 0,
        fame: 0,
        companions: [],
        ...parsed.player,
        skills: {
          swordsmanship: 0,
          tactics: 0,
          parrying: 0,
          magery: 0,
          archery: 0,
          mining: 0,
          lumberjacking: 0,
          blacksmithing: 0,
          tailoring: 0,
          alchemy: 0,
          cooking: 0,
          tinkering: 0,
          runecraft: 0,
          mercantile: 0,
          taming: 0,
          cartography: 0,
          fishing: 0,
          athletics: 0,
          survival: 0,
          ...(parsed.player?.skills ?? {}),
        },
        skillXp: {
          swordsmanship: 0,
          tactics: 0,
          parrying: 0,
          magery: 0,
          archery: 0,
          mining: 0,
          lumberjacking: 0,
          blacksmithing: 0,
          tailoring: 0,
          alchemy: 0,
          cooking: 0,
          tinkering: 0,
          runecraft: 0,
          mercantile: 0,
          taming: 0,
          cartography: 0,
          fishing: 0,
          athletics: 0,
          survival: 0,
          ...(parsed.player?.skillXp ?? {}),
        },
      };
      if (!Array.isArray(playerRef.current.companions)) playerRef.current.companions = [];
      if (!Array.isArray(playerRef.current.bankItems)) playerRef.current.bankItems = [];
      if (typeof playerRef.current.saddlebagTier !== 'number') playerRef.current.saddlebagTier = 0;
      if (!Array.isArray(playerRef.current.activeBuffs)) playerRef.current.activeBuffs = [];
      if (!playerRef.current.fishingStats) playerRef.current.fishingStats = createInitialFishingStats();
      if (!Array.isArray(playerRef.current.contracts) || playerRef.current.contracts.length === 0) {
        playerRef.current.contracts = rollBountyContracts();
      }
      if (!Array.isArray(playerRef.current.treasureClues)) playerRef.current.treasureClues = [];
      if (!Array.isArray(playerRef.current.discoveredStructures)) {
        playerRef.current.discoveredStructures = [];
      }
      fogTileXpAccumRef.current = 0;
      cartographyEventAccumRef.current = 0;
      timeEventCheckAccumRef.current = 0;
      lastTimeEventAtRef.current = 0;
      sensedSecretsRef.current.clear();
      const savedEncountered = Array.isArray(playerRef.current.encounteredCreatures)
        ? playerRef.current.encounteredCreatures
        : [];
      const tamedSpecies = playerRef.current.companions.map((c) => c.kind);
      playerRef.current.encounteredCreatures = Array.from(
        new Set([...savedEncountered, ...tamedSpecies])
      );
      const savedRumors = Array.isArray(playerRef.current.knownRumors)
        ? playerRef.current.knownRumors
        : [];
      playerRef.current.knownRumors = Array.from(new Set([...STARTER_RUMOR_IDS, ...savedRumors]));
      playerRef.current.knownChronicles = Array.isArray(parsed.player?.knownChronicles)
        ? Array.from(new Set(parsed.player.knownChronicles))
        : [];
      playerRef.current.discoveredRealms = Array.isArray(parsed.player?.discoveredRealms)
        ? Array.from(new Set<BiomeId>(['valenford', ...parsed.player.discoveredRealms]))
        : ['valenford'];
      playerRef.current.metNpcs = Array.isArray(parsed.player?.metNpcs)
        ? Array.from(new Set(parsed.player.metNpcs))
        : [];
      const starterSpells = getStarterKnownSpells(playerRef.current.appearance);
      const savedSpells = Array.isArray(playerRef.current.knownSpells)
        ? playerRef.current.knownSpells
        : [];
      playerRef.current.knownSpells = Array.from(new Set([...starterSpells, ...savedSpells]));
      if (
        !playerRef.current.activeSpellId ||
        !playerRef.current.knownSpells.includes(playerRef.current.activeSpellId)
      ) {
        playerRef.current.activeSpellId = playerRef.current.knownSpells.includes('arcane_bolt')
          ? 'arcane_bolt'
          : 'spark_dart';
      }
      if (typeof playerRef.current.hunger !== 'number') playerRef.current.hunger = 100;
      if (typeof playerRef.current.hydration !== 'number') playerRef.current.hydration = 100;
      if (typeof playerRef.current.rest !== 'number') playerRef.current.rest = 100;
      if (typeof playerRef.current.reputation !== 'number') playerRef.current.reputation = 0;
      const tacticsMaxStam = 100 + Math.floor((playerRef.current.skills.tactics ?? 0) * 0.6);
      playerRef.current.maxStamina = Math.max(playerRef.current.maxStamina ?? 100, tacticsMaxStam);
      playerRef.current.stamina = Math.min(
        playerRef.current.maxStamina,
        playerRef.current.stamina ?? playerRef.current.maxStamina
      );
      if (typeof parsed.player?.fame !== 'number') {
        playerRef.current.fame =
          (playerRef.current.kills ?? 0) * 4 + (playerRef.current.itemsForged ?? 0) * 3;
      }
      normalizePlayerEquipment(playerRef.current);
      survivalWarnRef.current = {
        hunger: playerRef.current.hunger < 25,
        hydration: playerRef.current.hydration < 25,
        rest: playerRef.current.rest < 25,
      };
      pendingBuildingEnterRef.current = null;
      pendingZonePortalRef.current = null;
      doorGraceTimerRef.current = 0;

      const allBuildings = BIOME_ORDER.flatMap((id) => worldRef.current.zones[id].buildings);
      const isSeparatedSave =
        parsed.worldFormat === 'separated_biomes_v1' && parsed.mapSize === MAP_SIZE;

      if (!isSeparatedSave) {
        currentZoneRef.current = 'valenford';
        currentInteriorRef.current = null;
        overworldReturnPosRef.current = { x: PLAYER_SPAWN.x, y: PLAYER_SPAWN.y };
        playerRef.current.x = PLAYER_SPAWN.x;
        playerRef.current.y = PLAYER_SPAWN.y;
        exploredByZoneRef.current = createEmptyExploredByZone();
        corpsesRef.current = Array.isArray(parsed.corpses)
          ? parsed.corpses.map((c: PlayerCorpse) => ({
              ...c,
              x: PLAYER_SPAWN.x + 2,
              y: PLAYER_SPAWN.y + 2,
              zoneId: 'valenford' as BiomeId,
            }))
          : [];
        lootRef.current = [];
      } else {
        const loadedZone: BiomeId = BIOME_ORDER.includes(parsed.currentZone)
          ? parsed.currentZone
          : 'valenford';
        currentZoneRef.current = loadedZone;
        const savedBuilding =
          typeof parsed.currentInterior === 'string'
            ? allBuildings.find((b) => b.interiorId === parsed.currentInterior)
            : undefined;
        if (savedBuilding) {
          currentZoneRef.current = savedBuilding.zoneId;
          currentInteriorRef.current = savedBuilding.interiorId;
          overworldReturnPosRef.current =
            parsed.overworldReturnPos &&
            typeof parsed.overworldReturnPos.x === 'number' &&
            typeof parsed.overworldReturnPos.y === 'number'
              ? parsed.overworldReturnPos
              : { x: savedBuilding.doorX, y: savedBuilding.doorY + 0.55 };
          if (
            playerRef.current.x < 1 ||
            playerRef.current.x >= savedBuilding.interiorMap.width - 1 ||
            playerRef.current.y < 1 ||
            playerRef.current.y >= savedBuilding.interiorMap.height
          ) {
            playerRef.current.x = savedBuilding.spawnX;
            playerRef.current.y = savedBuilding.spawnY;
          }
        } else {
          currentInteriorRef.current = null;
          if (
            playerRef.current.x < 2 ||
            playerRef.current.x > MAP_SIZE - 2 ||
            playerRef.current.y < 2 ||
            playerRef.current.y > MAP_SIZE - 2
          ) {
            playerRef.current.x = PLAYER_SPAWN.x;
            playerRef.current.y = PLAYER_SPAWN.y;
          }
          overworldReturnPosRef.current = { x: playerRef.current.x, y: playerRef.current.y };
        }
        const loadedExplored = createEmptyExploredByZone();
        if (parsed.exploredByZoneRle && typeof parsed.exploredByZoneRle === 'object') {
          dirtyExploredZonesRef.current.clear();
          for (const id of BIOME_ORDER) {
            const rawRle = parsed.exploredByZoneRle[id];
            loadedExplored[id] = decodeExplored(rawRle);
            if (typeof rawRle === 'string' && rawRle.length > 0) {
              cachedExploredRleRef.current[id] = rawRle;
            } else {
              dirtyExploredZonesRef.current.add(id);
            }
          }
        }
        exploredByZoneRef.current = loadedExplored;
        corpsesRef.current = Array.isArray(parsed.corpses)
          ? parsed.corpses.map((c: PlayerCorpse) => ({
              ...c,
              zoneId: BIOME_ORDER.includes(c.zoneId as BiomeId) ? c.zoneId : 'valenford',
            }))
          : [];
        lootRef.current = Array.isArray(parsed.groundLoot)
          ? parsed.groundLoot.map((g: GroundLoot) => ({
              ...g,
              zoneId: BIOME_ORDER.includes(g.zoneId as BiomeId) ? g.zoneId : 'valenford',
            }))
          : [];
      }

      if (Array.isArray(parsed.landmarks)) {
        const allLandmarks = BIOME_ORDER.flatMap((id) => worldRef.current.zones[id].landmarks);
        for (const savedLm of parsed.landmarks) {
          const target = allLandmarks.find((l) => l.id === savedLm.id);
          if (target) target.discovered = !!savedLm.discovered;
        }
      }
      if (playerRef.current.discoveredStructures && playerRef.current.discoveredStructures.length > 0) {
        const discSet = new Set(playerRef.current.discoveredStructures);
        for (const id of BIOME_ORDER) {
          for (const b of worldRef.current.zones[id].buildings) {
            if (discSet.has(b.id)) b.discovered = true;
          }
        }
      }
      if (Array.isArray(parsed.openedChests)) {
        const openedSet = new Set<string>(parsed.openedChests);
        openedChestIdsRef.current = openedSet;
        for (const id of BIOME_ORDER) {
          for (const node of worldRef.current.zones[id].nodes) {
            if (node.kind === 'treasure_chest' && openedSet.has(node.id)) {
              node.respawnTimer = 99999;
              node.unlocked = true;
            }
          }
        }
      }
      if (Array.isArray(parsed.depletedNodes)) {
        const byZoneMap: Partial<Record<BiomeId, Map<string, number>>> = {};
        for (const entry of parsed.depletedNodes) {
          if (
            entry &&
            typeof entry.id === 'string' &&
            BIOME_ORDER.includes(entry.biome) &&
            typeof entry.respawnTimer === 'number' &&
            entry.respawnTimer > 0
          ) {
            if (!byZoneMap[entry.biome as BiomeId]) {
              byZoneMap[entry.biome as BiomeId] = new Map();
            }
            byZoneMap[entry.biome as BiomeId]!.set(entry.id, Math.min(600, entry.respawnTimer));
          }
        }
        for (const id of BIOME_ORDER) {
          const timerMap = byZoneMap[id];
          if (!timerMap || timerMap.size === 0) continue;
          for (const node of worldRef.current.zones[id].nodes) {
            const savedTimer = timerMap.get(node.id);
            if (savedTimer && savedTimer > 0 && isResourceNodeKind(node.kind)) {
              node.respawnTimer = savedTimer;
              respawningNodesRef.current.add(node);
            }
          }
        }
        respawningNodesRef.current.forEach((n) => {
          nodeRecoveryRatesRef.current.set(
            n,
            computeNodeDepletionPenalty(n, respawningNodesRef.current).recoveryRate
          );
        });
      }
      const revPos = currentInteriorRef.current ? overworldReturnPosRef.current : playerRef.current;
      revealAround(revPos.x, revPos.y, 14, currentZoneRef.current);
      lastFogRevealPosRef.current = { x: revPos.x, y: revPos.y };
      questsRef.current = parsed.quests;
      // Backfill discoveredRealms / quest patrons for legacy pre-update saves only where already explored/acquired
      if (!Array.isArray(parsed.player?.discoveredRealms)) {
        const realms = new Set<BiomeId>(['valenford', currentZoneRef.current]);
        for (const id of BIOME_ORDER) {
          if (id === 'valenford') continue;
          const grid = exploredByZoneRef.current[id];
          if (grid?.some((row) => row.some(Boolean))) {
            realms.add(id);
          }
        }
        playerRef.current.discoveredRealms = Array.from(realms);
      }
      if (!Array.isArray(parsed.player?.metNpcs)) {
        const met = new Set<string>(playerRef.current.metNpcs ?? []);
        for (const q of questsRef.current) {
          if (q.stage > 0) {
            if (q.id === 'fractured_anvil') met.add('npc_torin');
            else if (q.id === 'whispering_blight') met.add('npc_lyra');
            else if (q.id === 'mayors_ledger') met.add('npc_aldric');
          }
        }
        playerRef.current.metNpcs = Array.from(met);
      }
      if (!Array.isArray(parsed.player?.knownChronicles)) {
        const ch = new Set<string>(playerRef.current.knownChronicles ?? []);
        for (const id of BIOME_ORDER) {
          for (const lm of worldRef.current.zones[id].landmarks) {
            if (!lm.discovered) continue;
            if (lm.id === 'lm_shrine' || lm.id === 'lm_hollowroot') ch.add('chronicle_blight');
            else if (lm.id === 'lm_stockade') ch.add('chronicle_ironcrag');
            else if (lm.id === 'lm_caldera' || lm.id === 'lm_obsidian_crater') ch.add('chronicle_caldera');
            else if (lm.id === 'lm_citadel' || lm.id === 'lm_barrows' || lm.id === 'lm_pale_catacombs') {
              ch.add('chronicle_malakor');
            }
          }
        }
        playerRef.current.knownChronicles = Array.from(ch);
      }
      economyRef.current = parsed.economy;
      timeOfDayRef.current = typeof parsed.timeOfDay === 'number' ? parsed.timeOfDay : 0.36;
      dayCountRef.current =
        typeof parsed.dayCount === 'number' && parsed.dayCount >= 1
          ? Math.floor(parsed.dayCount)
          : 1;
      weatherRef.current =
        parsed.weather && parsed.weather in BIOME_WEATHER_META ? (parsed.weather as WeatherKind) : 'clear';
      weatherTimerRef.current = 90;
      weatherHazardAccumRef.current = 0;
      lockedEnemyIdRef.current = null;
      athleticsWalkAccumRef.current = 0;
      cameraZoomRef.current =
        typeof parsed.cameraZoom === 'number'
          ? Math.max(0.55, Math.min(2.2, parsed.cameraZoom))
          : 1;
      cameraRotRef.current =
        typeof parsed.cameraRot === 'number' ? ((Math.round(parsed.cameraRot) % 4) + 4) % 4 : 0;
      projectilesRef.current = [];
      lastEncumbranceTierRef.current = getEncumbranceInfo(
        getInventoryWeight(playerRef.current.inventory),
        getPlayerMaxCarryWeight(playerRef.current),
        playerRef.current.skills.athletics ?? 0
      ).tier;
      npcBarkCooldownRef.current.clear();
      restCooldownRef.current = 0;
      lastAnyNpcBarkAtRef.current = 0;
      creatureAggroVoiceAtRef.current.clear();
      ambientCreatureCallTimerRef.current = 4.5;
      setBankModalOpen(false);
      setJournalSubView('quests');
      setStoryIntroOpen(false);
      setExitConfirmOpen(false);
      debugFreezeTimeRef.current = false;
      setSettings((prev) => (prev.debugUnlocked ? { ...prev, debugUnlocked: false } : prev));
      setScreen('PLAYING');
      sfx.setScreenSilent(false);
      sfx.setSpiritMode(!!playerRef.current.isDead);
      sfx.startMusic();
      sfx.startAmbience();
      sfx.updateAmbience(timeOfDayRef.current, {
        biome: currentZoneRef.current,
        isIndoors: !!currentInteriorRef.current,
        isDead: !!playerRef.current.isDead,
        paused: false,
        weather: weatherRef.current,
      });
      setStatusMessage(`Welcome back, ${parsed.player.appearance.name}.`);
    } catch {
      setStatusMessage('Failed to load save file.');
    }
  };

  const enterBuilding = useCallback(
    (b: BuildingPortal) => {
      const p = playerRef.current;
      const zone = worldRef.current.zones[b.zoneId];
      overworldReturnPosRef.current = { x: b.doorX, y: b.doorY + 0.55 };
      currentInteriorRef.current = b.interiorId;
      pendingBuildingEnterRef.current = null;
      pendingZonePortalRef.current = null;
      doorGraceTimerRef.current = 0.75;
      p.x = b.spawnX;
      p.y = b.spawnY;
      p.targetX = null;
      p.targetY = null;
      p.facing = 'N';
      const activeComp = p.companions?.find((c) => c.active);
      if (activeComp) {
        activeComp.x = b.spawnX - 0.8;
        activeComp.y = b.spawnY + 0.5;
        activeComp.aiState = 'idle';
      }
      projectilesRef.current = [];
      particlesRef.current = [];
      sfx.door();

      if (!p.discoveredStructures) p.discoveredStructures = [];
      const firstEntry = !b.discovered && !p.discoveredStructures.includes(b.id);
      if (firstEntry) {
        b.discovered = true;
        p.discoveredStructures.push(b.id);
        if (b.isSecret) {
          const linkedLm = zone.landmarks.find((lm) => lm.interiorId === b.interiorId);
          if (linkedLm && !linkedLm.discovered) linkedLm.discovered = true;
          gainSkill('cartography', 0.9);
          awardFame(25, b.spawnX, b.spawnY - 0.5, false);
          addFloatText(b.spawnX, b.spawnY - 0.3, `Secret Vault: ${b.name}!`, '#38bdf8');
        } else if (b.isDungeon || b.kind === 'watchtower') {
          gainSkill('cartography', 0.55);
          awardFame(12, b.spawnX, b.spawnY - 0.5, false);
          addFloatText(b.spawnX, b.spawnY - 0.3, `Charted: ${b.name}!`, '#c084fc');
        }
        if (b.interiorId === 'interior_woods_warren') unlockChronicle('chronicle_blight', true);
        else if (b.interiorId === 'interior_caldera' || b.interiorId === 'interior_caldera_sanctum') {
          unlockChronicle('chronicle_caldera', true);
        } else if (
          b.interiorId === 'interior_ruins_scriptorium' ||
          b.interiorId === 'interior_ruins_catacombs'
        ) {
          unlockChronicle('chronicle_malakor', true);
        }
      }

      setStatusMessage(
        b.subtitle ? `Entered ${b.name} — ${b.subtitle}.` : `Entered ${b.name}.`
      );
      scheduleAutoSave();
      setHudTick((t) => t + 1);
    },
    [addFloatText, awardFame, gainSkill, scheduleAutoSave, unlockChronicle]
  );

  const exitBuilding = useCallback(() => {
    const p = playerRef.current;
    const zone = worldRef.current.zones[currentZoneRef.current];
    const b = zone.buildings.find((bu) => bu.interiorId === currentInteriorRef.current);
    const ret = b ? { x: b.doorX, y: b.doorY + 0.55 } : overworldReturnPosRef.current;
    currentInteriorRef.current = null;
    pendingBuildingEnterRef.current = null;
    pendingZonePortalRef.current = null;
    doorGraceTimerRef.current = 0.75;
    p.x = ret.x;
    p.y = ret.y;
    p.targetX = null;
    p.targetY = null;
    p.facing = 'S';
    const activeComp = p.companions?.find((c) => c.active);
    if (activeComp) {
      activeComp.x = ret.x - 1.0;
      activeComp.y = ret.y + 0.6;
      activeComp.aiState = 'idle';
    }
    projectilesRef.current = [];
    particlesRef.current = [];
    sfx.door();
    setStatusMessage(b ? `Stepped outside ${b.name}.` : 'Stepped back outside.');
    scheduleAutoSave();
    setHudTick((t) => t + 1);
  }, [scheduleAutoSave]);

  const travelViaPortal = useCallback(
    (portal: ZonePortal) => {
      const p = playerRef.current;
      currentZoneRef.current = portal.toZone;
      currentInteriorRef.current = null;
      pendingBuildingEnterRef.current = null;
      pendingZonePortalRef.current = null;
      doorGraceTimerRef.current = 0.9;
      p.x = portal.targetX;
      p.y = portal.targetY;
      p.targetX = null;
      p.targetY = null;
      p.facing = portal.direction;
      const activeComp = p.companions?.find((c) => c.active);
      if (activeComp) {
        activeComp.x = portal.targetX - 1.1;
        activeComp.y = portal.targetY + 0.8;
        activeComp.aiState = 'idle';
      }
      projectilesRef.current = [];
      particlesRef.current = [];
      hoverWorldRef.current = null;
      unlockRealm(portal.toZone);
      revealAround(portal.targetX, portal.targetY, 13, portal.toZone);
      weatherRef.current = rollNextWeather(portal.toZone, weatherRef.current);
      weatherTimerRef.current = 95 + Math.random() * 50;
      lockedEnemyIdRef.current = null;
      sfx.door();
      const wMeta = BIOME_WEATHER_META[weatherRef.current];
      setStatusMessage(
        weatherRef.current === 'clear'
          ? `Traveled to ${BIOME_META[portal.toZone].name}.`
          : `Traveled to ${BIOME_META[portal.toZone].name} (${wMeta.label}).`
      );
      scheduleAutoSave();
      setHudTick((t) => t + 1);
    },
    [revealAround, scheduleAutoSave, unlockRealm]
  );

  const handleExitGame = useCallback(() => {
    if (autoSaveTimerRef.current !== null) {
      clearTimeout(autoSaveTimerRef.current);
      autoSaveTimerRef.current = null;
    }
    saveGame(true);
    sfx.setScreenSilent(true);
    sfx.stopMusic();
    sfx.stopAmbience();
    keysRef.current.clear();
    touchBlockingRef.current = false;
    setTouchBlockingUI(false);
    setForgeMode(null);
    setMarketState(null);
    setDialogueState(null);
    setPanelOpen(null);
    setMapOpen(false);
    setShrinePromptOpen(false);
    setExitConfirmOpen(false);
    setSettingsOpen(false);
    debugFreezeTimeRef.current = false;
    setSettings((prev) => (prev.debugUnlocked ? { ...prev, debugUnlocked: false } : prev));
    setScreen('TITLE');
  }, [saveGame]);

  const triggerPlayerDeath = useCallback(() => {
    const p = playerRef.current;
    if (p.isDead) return;
    const droppedItems: GameItem[] = [];
    for (const eq of Object.values(p.equipment)) {
      if (eq) droppedItems.push(eq);
    }
    for (const inv of p.inventory) {
      droppedItems.push(inv);
    }
    if (droppedItems.length > 0 || p.gold > 0) {
      corpsesRef.current.push({
        id: `corpse_${Date.now()}_${Math.random()}`,
        x: p.x,
        y: p.y,
        name: p.appearance.name,
        gold: p.gold,
        items: droppedItems,
        zoneId: currentZoneRef.current,
        interiorId: currentInteriorRef.current ?? null,
      });
    }
    p.equipment = {};
    p.inventory = [];
    p.gold = 0;
    p.isDead = true;
    p.hp = 0;
    p.mp = 0;
    p.blocking = false;
    p.targetX = null;
    p.targetY = null;
    // Caveat: player death resets any accumulated XP toward the summoned pet's next level
    if (p.companions) {
      for (const comp of p.companions) {
        if ((comp.xp ?? 0) > 0) {
          comp.xp = 0;
        }
      }
    }
    setForgeMode(null);
    setMarketState(null);
    setDialogueState(null);
    setShrinePromptOpen(false);
    sfx.setSpiritMode(true);
    sfx.death();
    addFloatText(p.x, p.y - 0.3, 'You have died', '#e4e4e7');
    setStatusMessage(
      'You are dead. Your corpse remains where you fell. Reach Valenford Town, a Wandering Healer, or a Waystone Shrine to resurrect.'
    );
    scheduleAutoSave();
    setHudTick((t) => t + 1);
  }, [addFloatText, scheduleAutoSave]);

  const resurrectPlayer = useCallback(
    (source: string) => {
      const p = playerRef.current;
      if (!p.isDead) return;
      p.isDead = false;
      p.hp = Math.round(p.maxHp * 0.65);
      p.mp = Math.round(p.maxMp * 0.5);
      p.stamina = p.maxStamina;
      p.hunger = Math.max(p.hunger ?? 100, 70);
      p.hydration = Math.max(p.hydration ?? 100, 70);
      p.rest = Math.max(p.rest ?? 100, 75);
      survivalWarnRef.current = { hunger: false, hydration: false, rest: false };
      p.invulnTimer = 1.5;
      sfx.setSpiritMode(false);
      sfx.resurrect();
      spawnParticles(p.x, p.y, '#f59e0b', 14);
      addFloatText(p.x, p.y - 0.3, 'Resurrected!', '#f59e0b');
      setStatusMessage(
        `Resurrected by ${source}! Follow the red marker on your map to reclaim your corpse.`
      );
      scheduleAutoSave();
      setHudTick((t) => t + 1);
    },
    [addFloatText, scheduleAutoSave, spawnParticles]
  );

  const lootCorpse = useCallback(
    (corpseIdx: number) => {
      const p = playerRef.current;
      const corpse = corpsesRef.current[corpseIdx];
      if (!corpse || p.isDead) return;
      p.gold += corpse.gold;
      for (const item of corpse.items) {
        const mappedSlot = item.slot ? normalizeEquipSlot(item.slot as string) : undefined;
        if (mappedSlot) item.slot = mappedSlot;
        if (item.category === 'equipment' && mappedSlot && !p.equipment[mappedSlot]) {
          p.equipment[mappedSlot] = item;
        } else {
          addInventoryItem(item);
        }
      }
      corpsesRef.current.splice(corpseIdx, 1);
      sfx.coin();
      spawnParticles(corpse.x, corpse.y, '#e5b94c', 10);
      addFloatText(p.x, p.y, 'Reclaimed Corpse Gear!', '#e5b94c');
      setStatusMessage('You reclaimed all equipment and items from your corpse.');
      scheduleAutoSave();
      setHudTick((t) => t + 1);
    },
    [addFloatText, addInventoryItem, scheduleAutoSave, spawnParticles]
  );

  const advanceBountyProgress = useCallback(
    (kind: 'hunt' | 'fish' | 'craft', targetKey: string, amount = 1) => {
      const p = playerRef.current;
      if (!p.contracts || p.contracts.length === 0) return;
      let changed = false;
      for (const c of p.contracts) {
        if (c.kind !== kind || c.completed || c.claimed) continue;
        let matches = false;
        if (kind === 'hunt') {
          matches =
            targetKey.includes(c.targetKey) ||
            (c.targetKey === 'skeleton' && (targetKey === 'lich_lord' || targetKey === 'wraith'));
        } else if (kind === 'fish') {
          matches =
            c.targetKey === 'fish_trout'
              ? targetKey.startsWith('fish_')
              : c.targetKey === 'fish_moonbass'
              ? ['fish_pike', 'fish_snapper', 'fish_carp', 'fish_moonbass', 'fish_reefeel', 'fish_cinderloach', 'fish_sturgeon', 'fish_astralkoi', 'fish_abyssray'].includes(targetKey)
              : targetKey === c.targetKey;
        } else if (kind === 'craft') {
          matches = targetKey === c.targetKey;
        }
        if (matches) {
          c.progress = Math.min(c.goal, c.progress + amount);
          if (c.progress >= c.goal) {
            c.completed = true;
            addFloatText(p.x, p.y - 0.9, `Bounty Ready: ${c.title}!`, '#fbbf24');
            setStatusMessage(`Bounty Complete: ${c.title} — claim reward in Journal > Bounties!`);
            sfx.skillUp();
          }
          changed = true;
        }
      }
      if (changed) setHudTick((t) => t + 1);
    },
    [addFloatText]
  );

  const applyKillRewardAndReputation = useCallback(
    (
      name: string,
      alignment: 'good' | 'neutral' | 'evil',
      kindOrRole: string,
      x: number,
      y: number,
      goldDrop: [number, number],
      lootTable: string[],
      zoneId: BiomeId,
      interiorId: string | null,
      isBoss?: boolean,
      eliteId?: string
    ) => {
      const p = playerRef.current;
      p.kills += 1;
      if (eliteId) {
        if (!p.defeatedElites) p.defeatedElites = [];
        if (!p.defeatedElites.includes(eliteId)) {
          p.defeatedElites.push(eliteId);
          addFloatText(x, y - 1.5, `♛ Elite Quarry Vanquished: ${name}!`, '#fde047');
        }
      }

      const repDelta = getReputationDeltaForKill(alignment, kindOrRole, isBoss);
      if (repDelta !== 0) {
        p.reputation = (p.reputation ?? 0) + repDelta;
      }
      const fameDelta = getFameGainForKill(alignment, kindOrRole, isBoss);

      const gold =
        goldDrop[0] + Math.floor(Math.random() * Math.max(1, goldDrop[1] - goldDrop[0] + 1));
      const droppedItems: GameItem[] = [];
      for (const tid of lootTable) {
        if (tid === 'dwarven_coal') {
          const q = questsRef.current.find((qu) => qu.id === 'fractured_anvil');
          if (q && q.stage === 1) {
            droppedItems.push(createItemFromTemplate('dwarven_coal', 1));
          }
        } else if (tid === 'tax_ledger') {
          const q = questsRef.current.find((qu) => qu.id === 'mayors_ledger');
          if (q && q.stage === 1) {
            droppedItems.push(createItemFromTemplate('tax_ledger', 1));
          }
        } else if (Math.random() < 0.65) {
          droppedItems.push(createItemFromTemplate(tid, 1));
        }
      }

      // Bonus arcane reagent drop from specific creature families (spiders, fey, undead, drakes/wyverns)
      const bonusReagent = getBonusMonsterReagentDrop(kindOrRole, isBoss);
      if (bonusReagent && Math.random() < bonusReagent.chance) {
        const qty = isBoss ? 2 : 1;
        droppedItems.push(createItemFromTemplate(bonusReagent.templateId, qty));
      }

      // Survival Field-Dressing: skin/butcher extra hides & meat from beasts
      const beastKinds = new Set(['wolf', 'boar', 'bear', 'crab', 'crystal_fox', 'star_fawn', 'tide_drake', 'ember_salamander', 'ash_wyvern']);
      if (beastKinds.has(kindOrRole)) {
        const survLv = p.skills.survival ?? 0;
        const buffLuck = getEffectiveBuffModifiers(p.activeBuffs, false).treasureLuckBonus;
        if (Math.random() < 0.24 + survLv * 0.0045 + buffLuck * 0.35) {
          droppedItems.push(createItemFromTemplate(Math.random() < 0.55 ? 'raw_hide' : 'venison', 1));
          gainSkill('survival', isBoss ? 0.65 : 0.3);
        }
      }

      // Unidentified Relic chance on bosses / dangerous elites
      if (isBoss && Math.random() < 0.55) {
        const tRelic: 1 | 2 | 3 = zoneId === 'caldera' || zoneId === 'ruins' ? 3 : zoneId === 'ironcrag' ? 2 : 1;
        droppedItems.push(createUnidentifiedRelic(tRelic, zoneId));
      }

      // Defeating a Boss can also grant an arcane breakthrough for an unlearned spell within reach
      if (isBoss) {
        const knownSet = new Set<SpellId>(
          p.knownSpells && p.knownSpells.length > 0
            ? p.knownSpells
            : getStarterKnownSpells(p.appearance)
        );
        const unlockableSpell = SPELLS.find(
          (sp) => !knownSet.has(sp.id) && sp.minMagery <= (p.skills.magery ?? 0) + 18
        );
        if (unlockableSpell) {
          p.knownSpells = Array.from(new Set([...knownSet, unlockableSpell.id]));
          addFloatText(x, y - 1.25, `Learned Spell: ${unlockableSpell.name}!`, '#c084fc');
          setStatusMessage(
            `Arcane Tome recovered from ${name}: learned ${unlockableSpell.name} (${unlockableSpell.tier})!`
          );
          sfx.skillUp();
        }
      }

      if (gold > 0 || droppedItems.length > 0) {
        const hasQuestDrop = droppedItems.some((it) => it.category === 'quest');
        lootRef.current.push({
          id: `loot_${Date.now()}_${Math.random()}`,
          x,
          y,
          gold,
          items: droppedItems,
          ttl: hasQuestDrop ? 300 : 90,
          zoneId,
          interiorId,
        });
      }

      advanceBountyProgress('hunt', kindOrRole, 1);

      addFloatText(x, y - 0.3, `Defeated ${name}`, '#e5b94c');
      if (repDelta > 0) {
        addFloatText(x, y - 0.65, `+${repDelta} Reputation`, '#34d399');
      } else if (repDelta < 0) {
        addFloatText(x, y - 0.65, `${repDelta} Reputation`, '#f87171');
      }
      awardFame(fameDelta, x, y - 0.98, fameDelta < 5);
      scheduleAutoSave();
      setHudTick((t) => t + 1);
    },
    [addFloatText, advanceBountyProgress, awardFame, gainSkill, scheduleAutoSave]
  );

  const getFacingDistanceDiscount = useCallback(
    (px: number, py: number, facing: PlayerState['facing'], tx: number, ty: number): number => {
      const dx = tx - px;
      const dy = ty - py;
      const dist = Math.hypot(dx, dy);
      if (dist < 0.05) return 0.55;
      const nx = dx / dist;
      const ny = dy / dist;
      let fx = facing.includes('W') ? -1 : facing.includes('E') ? 1 : 0;
      let fy = facing.includes('N') ? -1 : facing.includes('S') ? 1 : 0;
      const flen = Math.hypot(fx, fy) || 1;
      fx /= flen;
      fy /= flen;
      const dot = nx * fx + ny * fy; // +1 directly ahead, -1 directly behind
      return dot * 0.55;
    },
    []
  );

  const findClosestNpcInRange = useCallback(
    (
      px: number,
      py: number,
      maxRange: number,
      zoneId: BiomeId,
      interiorId: string | null,
      facing: PlayerState['facing']
    ): { npc: NPC | null; dist: number; weightedScore: number } => {
      const part = scenePartitionRef.current[zoneId];
      const npcs = interiorId ? part.interiorNpcs.get(interiorId) ?? [] : part.outdoorNpcs;
      let bestNpc: NPC | null = null;
      let bestDist = maxRange;
      let bestScore = Infinity;
      for (let i = 0; i < npcs.length; i++) {
        const n = npcs[i];
        if (n.dead || n.provoked) continue;
        if (Math.abs(n.x - px) > maxRange || Math.abs(n.y - py) > maxRange) continue;
        const d = Math.hypot(n.x - px, n.y - py);
        if (d > maxRange) continue;
        const score = d - getFacingDistanceDiscount(px, py, facing, n.x, n.y);
        if (score < bestScore) {
          bestScore = score;
          bestDist = d;
          bestNpc = n;
        }
      }
      return { npc: bestNpc, dist: bestDist, weightedScore: bestScore };
    },
    [getFacingDistanceDiscount]
  );

  const findClosestNodeInRange = useCallback(
    (
      px: number,
      py: number,
      maxRange: number,
      zoneId: BiomeId,
      interiorId: string | null,
      facing: PlayerState['facing'],
      resourceOnly = false
    ): { node: WorldNode | null; dist: number; weightedScore: number } => {
      const part = scenePartitionRef.current[zoneId];
      let bestNode: WorldNode | null = null;
      let bestDist = maxRange;
      let bestScore = Infinity;

      const evaluateCandidate = (n: WorldNode) => {
        if (n.kind === 'lantern' || n.respawnTimer > 0) return;
        if (resourceOnly && !isResourceNodeKind(n.kind)) return;
        if (Math.abs(n.x - px) > maxRange || Math.abs(n.y - py) > maxRange) return;
        const d = Math.hypot(n.x - px, n.y - py);
        if (d > maxRange) return;
        const score = d - getFacingDistanceDiscount(px, py, facing, n.x, n.y);
        if (score < bestScore) {
          bestScore = score;
          bestDist = d;
          bestNode = n;
        }
      };

      if (interiorId) {
        const list = part.interiorNodes.get(interiorId) ?? [];
        for (let i = 0; i < list.length; i++) evaluateCandidate(list[i]);
      } else {
        const cx = Math.floor(px) >> 2;
        const cy = Math.floor(py) >> 2;
        const grid = part.outdoorNodeGrid;
        for (let gy = cy - 1; gy <= cy + 1; gy++) {
          for (let gx = cx - 1; gx <= cx + 1; gx++) {
            const cell = grid.get((gy << 10) | gx);
            if (!cell) continue;
            for (let i = 0; i < cell.length; i++) evaluateCandidate(cell[i]);
          }
        }
      }
      return { node: bestNode, dist: bestDist, weightedScore: bestScore };
    },
    [getFacingDistanceDiscount]
  );

  const interactWithNpc = useCallback(
    (npc: NPC) => {
      const p = playerRef.current;
      if (npc.dead || npc.provoked) return;
      if (p.isDead) {
        if (npc.role === 'Healer') {
          resurrectPlayer(npc.name);
        } else {
          addFloatText(p.x, p.y, 'Seek a Healer, Town, or Shrine', '#e4e4e7');
        }
        return;
      }
      npc.pauseTimer = 999;
      npc.facing = p.x < npc.x ? 'W' : 'E';
      p.facing = npc.x < p.x ? 'W' : 'E';
      markNpcMet(npc.id);
      sfx.humanVoice(
        getNpcVoiceProfile(npc),
        'greet',
        calcAudioPan(npc.x, p.x),
        1,
        getNpcPitchBias(npc)
      );
      setDialogueState({ npc, nodeId: 'root' });
    },
    [addFloatText, markNpcMet, resurrectPlayer]
  );

  const harvestNode = useCallback(
    (node: WorldNode, fromMeleeSwing = false) => {
      const p = playerRef.current;
      if (node.respawnTimer > 0) return;

      if (p.isDead) {
        if (node.kind === 'waystone' || node.kind === 'shrine') {
          resurrectPlayer(node.name);
        } else {
          addFloatText(p.x, p.y, 'Cannot gather as a spirit', '#a1a1aa');
        }
        return;
      }

      if (node.kind === 'anvil_forge') {
        setForgeMode('anvil');
        return;
      }
      if (node.kind === 'bank_chest') {
        setBankModalOpen(true);
        return;
      }
      if (node.kind === 'bounty_board') {
        setJournalSubView('contracts');
        setPanelOpen('quests');
        return;
      }
      if (node.kind === 'shrine') {
        if (node.id === 'node_shrine_woods') {
          setShrinePromptOpen(true);
        } else {
          p.hp = p.maxHp;
          p.mp = p.maxMp;
          p.stamina = p.maxStamina;
          if (p.companions) {
            for (const c of p.companions) c.hp = c.maxHp;
          }
          p.rest = Math.min(100, (p.rest ?? 100) + 45);
          p.hydration = Math.min(100, (p.hydration ?? 100) + 35);
          if (p.rest >= 35) survivalWarnRef.current.rest = false;
          if (p.hydration >= 35) survivalWarnRef.current.hydration = false;
          sfx.heal();
          spawnParticles(node.x, node.y, '#60a5fa', 10);
          addFloatText(p.x, p.y, 'Blessed by the Light', '#93c5fd');
          setStatusMessage(`${node.name} restored your Vitals and refreshed your spirit.`);
          scheduleAutoSave();
          setHudTick((t) => t + 1);
        }
        return;
      }
      if (node.kind === 'campfire') {
        setForgeMode('field');
        p.rest = Math.min(100, (p.rest ?? 100) + 25);
        addFloatText(p.x, p.y, 'Warmed by Campfire (+25% Rest)', '#fb923c');
        setStatusMessage('Tended the campfire. Field Crafting & Smelting opened.');
        setHudTick((t) => t + 1);
        return;
      }
      if (node.kind === 'waystone') {
        p.hp = p.maxHp;
        p.mp = p.maxMp;
        p.stamina = p.maxStamina;
        if (p.companions) {
          for (const c of p.companions) c.hp = c.maxHp;
        }
        p.rest = Math.min(100, (p.rest ?? 100) + 45);
        p.hydration = Math.min(100, (p.hydration ?? 100) + 35);
        if (p.rest >= 35) survivalWarnRef.current.rest = false;
        if (p.hydration >= 35) survivalWarnRef.current.hydration = false;
        if (!p.attunedWaystones) p.attunedWaystones = ['waystone_valenford_west'];
        const newlyAttuned = !p.attunedWaystones.includes(node.id);
        if (newlyAttuned) {
          p.attunedWaystones.push(node.id);
        }
        sfx.heal();
        spawnParticles(node.x, node.y, '#34d399', 10);
        addFloatText(
          p.x,
          p.y,
          newlyAttuned ? `Waystone Attuned: ${node.name}!` : 'Waystone Refreshed You',
          '#34d399'
        );
        setStatusMessage(
          `Attuned to ${node.name}. Vitals refreshed — choose any Attuned Waystone to travel (costs 1 Aether-Charge).`
        );
        setMapOpen(true);
        scheduleAutoSave();
        setHudTick((t) => t + 1);
        return;
      }
      if (node.kind === 'treasure_chest') {
        if (node.lockDifficulty && !node.unlocked) {
          const picksOwned = p.inventory
            .filter((i) => i.templateId === 'lockpick')
            .reduce((sum, i) => sum + i.quantity, 0);
          if (picksOwned > 0) {
            const pickRes = attemptLockpick(node.lockDifficulty, p.skills.tinkering ?? 0);
            gainSkill('tinkering', pickRes.xpGain);
            if (!pickRes.success) {
              if (pickRes.pickBroken) {
                consumeInventoryQty('lockpick', 1);
              }
              sfx.lockpick(false);
              addFloatText(
                node.x,
                node.y - 0.35,
                pickRes.pickBroken ? 'Pick Snapped!' : `Lock Held (${pickRes.chancePct}%)`,
                '#fb923c'
              );
              setStatusMessage(
                `${node.name} (Lock Tier ${node.lockDifficulty}): ${
                  pickRes.pickBroken ? 'Iron Lockpick snapped!' : 'Tumblers slipped, pick kept.'
                } (${pickRes.chancePct}% odds)`
              );
              scheduleAutoSave();
              setHudTick((t) => t + 1);
              return;
            }
            node.unlocked = true;
            sfx.lockpick(true);
            addFloatText(node.x, node.y - 0.55, `Picked Lock! (${pickRes.chancePct}%)`, '#34d399');
          } else {
            // Zero picks fallback: allow Force Pry with Stamina so players never soft-lock
            if (p.stamina < 24) {
              addFloatText(node.x, node.y - 0.35, 'Locked! Need Lockpick or 24 Stam', '#f59e0b');
              setStatusMessage(
                `${node.name} is locked (Tier ${node.lockDifficulty}). Craft an Iron Lockpick [B] or gather 24 Stamina to Force Pry.`
              );
              return;
            }
            p.stamina = Math.max(0, p.stamina - 24);
            const pryOdds = Math.min(0.88, 0.5 + (p.skills.athletics ?? 0) * 0.004);
            gainSkill('athletics', 0.4);
            if (Math.random() >= pryOdds) {
              sfx.lockpick(false);
              addFloatText(node.x, node.y - 0.35, 'Force Pry Failed (-24 Stam)', '#fb923c');
              setStatusMessage(
                `Failed to pry open ${node.name} (${Math.round(pryOdds * 100)}% odds). Try again or craft Iron Lockpicks [B].`
              );
              setHudTick((t) => t + 1);
              return;
            }
            node.unlocked = true;
            sfx.lockpick(true);
            addFloatText(node.x, node.y - 0.55, 'Forced Latch Open!', '#34d399');
          }
        }

        node.respawnTimer = 99999; // One-time discovery treasure
        openedChestIdsRef.current.add(node.id);
        const bonusGold = 45 + Math.floor(Math.random() * 55) + (node.lockDifficulty ? node.lockDifficulty * 18 : 0);
        p.gold += bonusGold;
        const chestLoot =
          node.biome === 'caldera' || node.biome === 'ruins'
            ? ['mithril_ingot', 'obsidian_shard', 'ectoplasm', 'wyvern_scale', Math.random() < 0.5 ? 'mithril_ring' : 'arcane_amulet']
            : node.biome === 'ironcrag'
            ? ['steel_ingot', 'iron_ingot', 'fey_dust', 'healing_potion', Math.random() < 0.5 ? 'iron_greaves' : 'iron_gauntlets']
            : ['iron_ingot', 'yew_timber', 'fey_dust', 'spider_venom', Math.random() < 0.5 ? 'copper_ring' : 'amber_pendant'];
        chestLoot.forEach((tid) => addInventoryItem(createItemFromTemplate(tid, 1)));
        if (Math.random() < (node.lockDifficulty ? 0.6 : 0.35)) {
          const rTier: 1 | 2 | 3 =
            node.lockDifficulty ?? (node.biome === 'caldera' || node.biome === 'ruins' ? 3 : node.biome === 'ironcrag' ? 2 : 1);
          addInventoryItem(createUnidentifiedRelic(rTier, node.biome));
        }
        if (Math.random() < 0.35) {
          addInventoryItem(createItemFromTemplate('blank_runestone', 1));
        }

        // Chance to discover an Ancient Spell Scroll inside the chest
        const knownSet = new Set<SpellId>(
          p.knownSpells && p.knownSpells.length > 0
            ? p.knownSpells
            : getStarterKnownSpells(p.appearance)
        );
        const chestSpell =
          Math.random() < 0.5
            ? SPELLS.find((sp) => !knownSet.has(sp.id) && sp.minMagery <= (p.skills.magery ?? 0) + 15)
            : undefined;
        if (chestSpell) {
          p.knownSpells = Array.from(new Set([...knownSet, chestSpell.id]));
          addFloatText(node.x, node.y - 0.45, `Scroll Found: ${chestSpell.name}!`, '#c084fc');
          setStatusMessage(
            `Opened ${node.name}: found ${bonusGold}g, reagents, and a Scroll of ${chestSpell.name}!`
          );
        } else {
          addFloatText(node.x, node.y, `+${bonusGold}g & Chest Loot!`, '#e5b94c');
          setStatusMessage(`Opened ${node.name}: found ${bonusGold}g and rare arcane & crafting supplies!`);
        }
        sfx.chest();
        spawnParticles(node.x, node.y, '#f59e0b', 14);
        scheduleAutoSave();
        setHudTick((t) => t + 1);
        return;
      }

      if (!fromMeleeSwing && (p.attackCooldown > 0 || p.dodgeTimer > 0)) {
        if (p.attackCooldown <= 0.22) {
          bufferedActionRef.current = {
            kind: 'gather',
            nodeId: node.id,
            expiresAt: performance.now() + 180,
          };
        }
        return;
      }

      if (node.kind === 'ore_mithril' && p.skills.mining < 45) {
        addFloatText(node.x, node.y, 'Need 45 Mining', '#f59e0b');
        return;
      }
      if (node.kind === 'ore_obsidian' && p.skills.mining < 65) {
        addFloatText(node.x, node.y, 'Need 65 Mining', '#f59e0b');
        return;
      }
      if (node.kind === 'tree_yew' && p.skills.lumberjacking < 30) {
        addFloatText(node.x, node.y, 'Need 30 Lumberjacking', '#f59e0b');
        return;
      }

      p.facing = node.x < p.x ? 'W' : 'E';
      p.actionKind = 'gather';
      p.actionDuration = 0.24;
      p.attackTimer = 0.24;
      if (!fromMeleeSwing) {
        p.attackCooldown = 0.34;
      }
      const isOre = node.kind.startsWith('ore_');
      const isTree = node.kind.startsWith('tree_');
      const gatherPower = isOre
        ? 12 + Math.floor(p.skills.mining * 0.4)
        : isTree
        ? 12 + Math.floor(p.skills.lumberjacking * 0.4)
        : 15;

      node.hp -= gatherPower;
      const oreSwingXp =
        node.kind === 'ore_obsidian'
          ? 1.45
          : node.kind === 'ore_mithril'
          ? 1.05
          : node.kind === 'ore_iron'
          ? 0.7
          : 0.45;
      const treeSwingXp = node.kind === 'tree_yew' ? 0.85 : 0.45;
      if (isOre) {
        sfx.mine();
        spawnParticles(node.x, node.y, '#fbbf24', 6);
        gainSkill('mining', oreSwingXp);
      } else if (isTree) {
        sfx.chop();
        spawnParticles(node.x, node.y, '#8d5b34', 6);
        gainSkill('lumberjacking', treeSwingXp);
      } else {
        sfx.herb();
        spawnParticles(node.x, node.y, '#60a5fa', 5);
      }

      if (node.hp <= 0) {
        node.respawnTimer = getResourceBaseRespawnSeconds(node.kind);
        node.hp = node.maxHp;
        respawningNodesRef.current.add(node);
        const bonusQty = Math.random() < 0.3 ? 2 : 1;
        if (node.kind === 'ore_copper') {
          addInventoryItem(createItemFromTemplate('copper_ore', 1 + bonusQty));
          if (Math.random() < 0.4) addInventoryItem(createItemFromTemplate('coal', 1));
          addFloatText(node.x, node.y, `+${1 + bonusQty} Copper Ore`, '#e69463');
          gainSkill('mining', 0.35);
        } else if (node.kind === 'ore_iron') {
          addInventoryItem(createItemFromTemplate('iron_ore', 1 + bonusQty));
          if (Math.random() < 0.55) addInventoryItem(createItemFromTemplate('coal', 1));
          addFloatText(node.x, node.y, `+${1 + bonusQty} Iron Ore`, '#cbd5e1');
          gainSkill('mining', 0.55);
        } else if (node.kind === 'ore_mithril') {
          addInventoryItem(createItemFromTemplate('mithril_ore', bonusQty));
          addFloatText(node.x, node.y, `+${bonusQty} Mithril Ore`, '#7dd3fc');
          gainSkill('mining', 0.8);
        } else if (node.kind === 'ore_obsidian') {
          addInventoryItem(createItemFromTemplate('obsidian_shard', bonusQty));
          addFloatText(node.x, node.y, `+${bonusQty} Obsidian Shard`, '#c084fc');
          gainSkill('mining', 1.1);
        } else if (node.kind === 'tree_oak') {
          addInventoryItem(createItemFromTemplate('oak_timber', 1 + bonusQty));
          addFloatText(node.x, node.y, `+${1 + bonusQty} Oak Timber`, '#d97706');
          gainSkill('lumberjacking', 0.35);
        } else if (node.kind === 'tree_yew') {
          addInventoryItem(createItemFromTemplate('yew_timber', bonusQty));
          addFloatText(node.x, node.y, `+${bonusQty} Yew Heartwood`, '#f87171');
          gainSkill('lumberjacking', 0.65);
        } else if (node.kind === 'herb_patch') {
          addInventoryItem(createItemFromTemplate('arcane_herb', 2));
          const berryQty = Math.random() < 0.55 ? 2 : 1;
          addInventoryItem(createItemFromTemplate('wild_berries', berryQty));
          const feyChance = 0.35 + (p.skills.magery ?? 0) * 0.004;
          if (Math.random() < feyChance) {
            addInventoryItem(createItemFromTemplate('fey_dust', 1));
            addFloatText(node.x, node.y, `+2 Herb, +1 Fey-Pollen & +${berryQty} Berries`, '#c084fc');
          } else {
            addFloatText(node.x, node.y, `+2 Herb & +${berryQty} Berries`, '#93c5fd');
          }
          gainSkill('magery', 0.25);
          gainSkill('survival', 0.32);
        }

        const dep = computeNodeDepletionPenalty(node, respawningNodesRef.current);
        nodeRecoveryRatesRef.current.set(node, dep.recoveryRate);
        if (dep.localSameType >= 2 || dep.recoveryRate <= 0.65) {
          const pct = Math.round(dep.recoveryRate * 100);
          addFloatText(node.x, node.y - 0.5, `Slowed regrowth (${pct}%)`, '#fb923c');
          if (isTree) {
            setStatusMessage(
              `Clear-cut warning: ${dep.localSameType + 1} stumps nearby — trees here regrow at ${pct}% speed (~${dep.effectiveSeconds}s).`
            );
          } else if (isOre) {
            setStatusMessage(
              `Strip-mine warning: ${dep.localSameType + 1} veins depleted nearby — ore reforms at ${pct}% speed (~${dep.effectiveSeconds}s).`
            );
          } else {
            setStatusMessage(
              `Patch over-foraged (${dep.localSameType + 1} depleted nearby) — herbs regrow at ${pct}% speed (~${dep.effectiveSeconds}s).`
            );
          }
        }
        // Smart Auto-Chain Gathering (C2): automatically chain to an adjacent undepleted node of the same kind within 2.8 tiles
        const activeZoneNodes = scenePartitionRef.current[currentZoneRef.current].outdoorNodes;
        let nextChainNode: WorldNode | null = null;
        let bestChainDist = 2.85;
        for (const cand of activeZoneNodes) {
          if (cand.id === node.id || cand.kind !== node.kind || cand.respawnTimer > 0) continue;
          const d = Math.hypot(cand.x - p.x, cand.y - p.y);
          if (d < bestChainDist) {
            bestChainDist = d;
            nextChainNode = cand;
          }
        }
        if (nextChainNode) {
          holdActionRef.current = { kind: 'gather', nodeId: nextChainNode.id };
          addFloatText(nextChainNode.x, nextChainNode.y - 0.4, 'Chain Gather →', '#38bdf8');
        }
        scheduleAutoSave();
      }
      setHudTick((t) => t + 1);
    },
    [addFloatText, addInventoryItem, gainSkill, resurrectPlayer, scheduleAutoSave, spawnParticles]
  );

  // Combat & Action handlers
  const performMeleeAttack = useCallback(
    (powerStrike = false) => {
      const p = playerRef.current;
      if (p.isDead) {
        addFloatText(p.x, p.y, 'Spirit cannot strike', '#a1a1aa');
        return;
      }
      if (p.attackCooldown > 0 || p.dodgeTimer > 0) {
        if (p.attackCooldown <= 0.22) {
          bufferedActionRef.current = {
            kind: powerStrike ? 'power' : 'melee',
            expiresAt: performance.now() + 180,
          };
        }
        return;
      }
      const encInfo = getEncumbranceInfo(
        getInventoryWeight(p.inventory),
        getPlayerMaxCarryWeight(p),
        p.skills.athletics ?? 0
      );
      const isBow = p.equipment.weapon?.visuals?.archetype === 'bow';
      const powerStamCost = Math.round((isBow ? 18 : 25) * encInfo.stamCostMult);
      if (powerStrike && p.stamina < powerStamCost) {
        addFloatText(p.x, p.y, 'Low Stamina', '#94a3b8');
        return;
      }

      const dayPhaseNow = getDayPhaseInfo(timeOfDayRef.current).phase;
      const buffMods = getEffectiveBuffModifiers(
        p.activeBuffs,
        dayPhaseNow === 'Night' || dayPhaseNow === 'Dusk'
      );
      const speedMod = p.equipment.weapon?.speedMod ?? 1.0;
      const tacticBonus = 1 + p.skills.tactics * 0.004;
      const zoneId = currentZoneRef.current;
      const interiorId = currentInteriorRef.current;
      const zone = worldRef.current.zones[zoneId];
      const hungerMult = p.hunger <= 12 ? 0.88 : 1.0;
      const activeCompBonus = getCompanionPlayerBonuses(p.companions?.find((c) => c.active));
      const equipCrit = Object.values(p.equipment).reduce(
        (sum, it) => sum + (it?.critBonus ?? 0) * getItemEffectiveMultiplier(it),
        0
      );

      // A4 Archery Bow Branch: ranged rapid shot ([Space]) or 3-arrow Power Volley ([Q])
      if (isBow) {
        p.actionKind = powerStrike ? 'power' : 'melee';
        p.actionDuration = powerStrike ? 0.3 : 0.22;
        p.attackTimer = p.actionDuration;
        p.attackCooldown =
          Math.max(0.24, (powerStrike ? 0.62 : 0.44) / (speedMod * tacticBonus)) *
          encInfo.attackCooldownMult;
        if (powerStrike) p.stamina = Math.max(0, p.stamina - powerStamCost);

        const arrowInfo = getBestCarriedArrows(p.inventory);
        const arrowRecoveryChance = Math.min(0.45, 0.1 + (p.skills.archery ?? 0) * 0.004);
        if (arrowInfo.templateId) {
          const shotCount = powerStrike ? Math.min(3, arrowInfo.quantity) : 1;
          let spent = 0;
          for (let a = 0; a < shotCount; a++) {
            if (Math.random() >= arrowRecoveryChance) spent++;
          }
          if (spent > 0) consumeInventoryQty(arrowInfo.templateId, spent);
        }

        const part = scenePartitionRef.current[zoneId];
        const activeEnemies = interiorId
          ? part.interiorEnemies.get(interiorId) ?? []
          : part.outdoorEnemies;

        let dirX = p.facing === 'W' ? -1 : p.facing === 'E' ? 1 : 0;
        let dirY = p.facing === 'N' ? -1 : p.facing === 'S' ? 1 : 0;
        if (dirX === 0 && dirY === 0) dirY = 1;

        let chosenEnemy: Enemy | null = null;
        if (lockedEnemyIdRef.current) {
          const locked = activeEnemies.find(
            (e) =>
              e.id === lockedEnemyIdRef.current &&
              !e.dead &&
              Math.hypot(e.x - p.x, e.y - p.y) <= 12.5
          );
          if (locked) chosenEnemy = locked;
        }
        if (!chosenEnemy && hoverWorldRef.current) {
          const hw = hoverWorldRef.current;
          let bestH = 2.4;
          for (const e of activeEnemies) {
            if (e.dead) continue;
            const d = Math.hypot(e.x - hw.wx, e.y - hw.wy);
            if (d < bestH && Math.hypot(e.x - p.x, e.y - p.y) <= 12.5) {
              bestH = d;
              chosenEnemy = e;
            }
          }
        }
        if (!chosenEnemy) {
          let bestDist = 11.5;
          for (const e of activeEnemies) {
            if (e.dead) continue;
            if ((e.disposition ?? 'hostile') === 'hostile' || e.provoked) {
              const d = Math.hypot(e.x - p.x, e.y - p.y);
              if (d < bestDist) {
                bestDist = d;
                chosenEnemy = e;
              }
            }
          }
        }
        if (chosenEnemy) {
          const dLen = Math.hypot(chosenEnemy.x - p.x, chosenEnemy.y - p.y) || 1;
          dirX = (chosenEnemy.x - p.x) / dLen;
          dirY = (chosenEnemy.y - p.y) / dLen;
          lockedEnemyIdRef.current = chosenEnemy.id;
        } else if (hoverWorldRef.current) {
          const hdx = hoverWorldRef.current.wx - p.x;
          const hdy = hoverWorldRef.current.wy - p.y;
          const hLen = Math.hypot(hdx, hdy);
          if (hLen > 0.2) {
            dirX = hdx / hLen;
            dirY = hdy / hLen;
          }
        }
        p.facing = Math.abs(dirX) >= Math.abs(dirY) ? (dirX < 0 ? 'W' : 'E') : dirY < 0 ? 'N' : 'S';

        const bowMult = getItemEffectiveMultiplier(p.equipment.weapon);
        const [minBowD, maxBowD] = getItemDamageRange(p.equipment.weapon);
        const rolledBow =
          maxBowD > minBowD ? minBowD + Math.floor(Math.random() * (maxBowD - minBowD + 1)) : minBowD;
        const otherEquipDmg = Object.entries(p.equipment).reduce((sum, [sl, it]) => {
          if (!it || sl === 'weapon') return sum;
          const [a, b] = getItemDamageRange(it);
          const r = b > a ? a + Math.floor(Math.random() * (b - a + 1)) : a;
          return sum + Math.round(r * getItemEffectiveMultiplier(it));
        }, 0);
        const bowCritChance =
          0.08 +
          equipCrit +
          arrowInfo.critBonus +
          activeCompBonus.critBonus +
          buffMods.critBonus +
          (p.skills.archery ?? 0) * 0.002;
        const angles = powerStrike ? [-0.18, 0, 0.18] : [0];
        const baseAngle = Math.atan2(dirY, dirX);
        const arrowColor =
          arrowInfo.templateId === 'mithril_arrow'
            ? '#7dd3fc'
            : arrowInfo.templateId === 'iron_arrow'
            ? '#cbd5e1'
            : '#e5b94c';
        for (const offsetAng of angles) {
          const isCrit = Math.random() < bowCritChance;
          const dmg = Math.max(
            1,
            Math.round(
              (8 +
                (rolledBow * bowMult + arrowInfo.bonusDmg) * 1.75 +
                otherEquipDmg +
                activeCompBonus.damageBonus +
                Math.floor((p.skills.archery ?? 0) * 0.34) +
                Math.floor(p.skills.tactics * 0.12)) *
                hungerMult *
                buffMods.dmgMult *
                (powerStrike ? 0.85 : 1) *
                (isCrit ? 1.55 : 1)
            )
          );
          const ang = baseAngle + offsetAng;
          projectilesRef.current.push({
            id: `arrow_${Date.now()}_${Math.random()}`,
            x: p.x + Math.cos(ang) * 0.35,
            y: p.y + Math.sin(ang) * 0.35,
            vx: Math.cos(ang) * 13.5,
            vy: Math.sin(ang) * 13.5,
            damage: dmg,
            fromPlayer: true,
            color: arrowColor,
            radius: 3,
            ttl: 0.95,
            isArrow: true,
            isCrit,
            slowDuration: buffMods.venomSlow ? 2.4 : 0,
          });
        }
        sfx.bowLoose(powerStrike);
        if (
          p.equipment.weapon &&
          typeof p.equipment.weapon.maxDurability === 'number' &&
          p.equipment.weapon.maxDurability > 0 &&
          Math.random() < 0.28
        ) {
          const prevDur = p.equipment.weapon.durability ?? p.equipment.weapon.maxDurability;
          if (prevDur > 0) {
            p.equipment.weapon.durability = Math.max(0, prevDur - 1);
            if (p.equipment.weapon.durability === 0) {
              addFloatText(p.x, p.y - 0.55, `${p.equipment.weapon.name} Worn!`, '#fb923c');
              setStatusMessage(
                `${p.equipment.weapon.name} is Worn (-30% DMG) — repair with a Field Repair Kit or at an Anvil Forge.`
              );
            }
          }
        }
        return;
      }

      p.actionKind = powerStrike ? 'power' : 'melee';
      p.actionDuration = powerStrike ? 0.34 : 0.25;
      p.attackTimer = p.actionDuration;
      p.attackCooldown =
        Math.max(0.24, (powerStrike ? 0.65 : 0.45) / (speedMod * tacticBonus)) *
        encInfo.attackCooldownMult;
      if (powerStrike) p.stamina = Math.max(0, p.stamina - powerStamCost);
      sfx.swing(powerStrike);

      const reach = p.equipment.weapon?.visuals?.archetype === 'greatsword' ? 2.3 : 1.85;
      const equipRolledDmg = Object.values(p.equipment).reduce((sum, it) => {
        if (!it) return sum;
        const [minD, maxD] = getItemDamageRange(it);
        if (maxD <= 0) return sum;
        const rolled =
          maxD > minD ? minD + Math.floor(Math.random() * (maxD - minD + 1)) : minD;
        return sum + Math.round(rolled * getItemEffectiveMultiplier(it));
      }, 0);
      const baseDmg = Math.round(
        (8 +
          equipRolledDmg * 1.85 +
          activeCompBonus.damageBonus +
          Math.floor(p.skills.swordsmanship * 0.28) +
          Math.floor(p.skills.tactics * 0.12)) *
          hungerMult *
          buffMods.dmgMult
      );
      const critChance =
        0.08 + equipCrit + activeCompBonus.critBonus + buffMods.critBonus + p.skills.swordsmanship * 0.0015;

      let hitAny = false;
      let killMasteryBonus = 0;
      let challengeBonus = 0;

      // 1. Check hits against ALL creatures in active scene (outdoors or dungeon interior)
      const part = scenePartitionRef.current[zoneId];
      const activeEnemies = interiorId
        ? part.interiorEnemies.get(interiorId) ?? []
        : part.outdoorEnemies;
      for (const enemy of activeEnemies) {
        if (enemy.dead) continue;
        const dist = Math.hypot(enemy.x - p.x, enemy.y - p.y);
        if (dist <= reach) {
          hitAny = true;
          lockedEnemyIdRef.current = enemy.id;
          challengeBonus = Math.max(
            challengeBonus,
            enemy.isBoss ? 0.45 : enemy.maxHp >= 110 ? 0.2 : 0.05
          );
          const isCrit = Math.random() < critChance;
          let dmg = Math.round(baseDmg * (powerStrike ? 1.75 : 1) * (isCrit ? 1.55 : 1));
          dmg = Math.max(1, dmg);
          enemy.hp -= dmg;
          enemy.hitFlash = 0.15;
          if (buffMods.venomSlow) {
            enemy.slowTimer = Math.max(enemy.slowTimer ?? 0, 2.4);
          }
          let justProvoked = false;
          if ((enemy.disposition === 'neutral' || enemy.disposition === 'friendly') && !enemy.provoked) {
            enemy.provoked = true;
            enemy.aiState = 'chase';
            justProvoked = true;
            addFloatText(
              enemy.x,
              enemy.y - 0.45,
              enemy.disposition === 'friendly' ? `${enemy.name} startled!` : `${enemy.name} enraged!`,
              enemy.disposition === 'friendly' ? '#fb923c' : '#eab308'
            );
          }
          const nx = (enemy.x - p.x) / (dist || 1);
          const ny = (enemy.y - p.y) / (dist || 1);
          enemy.knockbackVx = nx * (powerStrike ? 7.5 : 3.8);
          enemy.knockbackVy = ny * (powerStrike ? 7.5 : 3.8);
          addFloatText(
            enemy.x,
            enemy.y,
            isCrit ? `${dmg}!` : `${dmg}`,
            isCrit ? '#f59e0b' : '#f87171'
          );
          spawnParticles(enemy.x, enemy.y, '#ef4444', 6);
          sfx.hit(isCrit);
          const enPan = calcAudioPan(enemy.x, p.x);

          if (enemy.hp <= 0) {
            enemy.dead = true;
            enemy.provoked = false;
            enemy.respawnTimer = enemy.isBoss ? 90 : 35;
            sfx.creatureSound(enemy.kind, 'death', enPan, enemy.isBoss ? 1.15 : 1);
            killMasteryBonus += enemy.isBoss ? 1.85 : enemy.maxHp >= 110 ? 0.75 : 0.35;
            applyKillRewardAndReputation(
              enemy.name,
              getEnemyAlignment(enemy),
              enemy.kind,
              enemy.x,
              enemy.y,
              enemy.goldDrop,
              enemy.lootTable,
              zoneId,
              interiorId ?? null,
              enemy.isBoss,
              enemy.eliteId
            );
          } else {
            sfx.creatureSound(
              enemy.kind,
              justProvoked ? 'aggro' : 'hurt',
              enPan,
              enemy.isBoss ? 1.1 : 1
            );
          }
        }
      }

      // 2. Check hits against ALL NPCs in active scene (outdoors or indoors)
      for (const npc of zone.npcs) {
        if (npc.dead || (npc.interiorId ?? null) !== interiorId) continue;
        ensureNpcCombatStats(npc);
        const dist = Math.hypot(npc.x - p.x, npc.y - p.y);
        if (dist <= reach) {
          hitAny = true;
          challengeBonus = Math.max(challengeBonus, 0.15);
          const isCrit = Math.random() < critChance;
          let dmg = Math.round(baseDmg * (powerStrike ? 1.75 : 1) * (isCrit ? 1.55 : 1));
          dmg = Math.max(1, dmg);
          npc.hp = (npc.hp ?? npc.maxHp ?? 90) - dmg;
          npc.hitFlash = 0.15;
          npc.pauseTimer = 0;
          let justProvokedNpc = false;
          if (!npc.provoked) {
            npc.provoked = true;
            npc.aiState = 'chase';
            justProvokedNpc = true;
            addFloatText(npc.x, npc.y - 0.45, `${npc.name} turns hostile!`, '#ef4444');
          }
          addFloatText(
            npc.x,
            npc.y,
            isCrit ? `${dmg}!` : `${dmg}`,
            isCrit ? '#f59e0b' : '#f87171'
          );
          spawnParticles(npc.x, npc.y, '#ef4444', 6);
          sfx.hit(isCrit);
          const npcPan = calcAudioPan(npc.x, p.x);

          if ((npc.hp ?? 0) <= 0) {
            npc.dead = true;
            npc.provoked = false;
            npc.aiState = 'idle';
            npc.respawnTimer = 75;
            sfx.humanVoice(getNpcVoiceProfile(npc), 'death', npcPan, 1, getNpcPitchBias(npc));
            killMasteryBonus += 0.55;
            setDialogueState((prev) => (prev?.npc.id === npc.id ? null : prev));
            applyKillRewardAndReputation(
              npc.name,
              getNpcAlignment(npc),
              npc.role,
              npc.x,
              npc.y,
              npc.goldDrop ?? [15, 30],
              npc.lootTable ?? ['healing_potion'],
              zoneId,
              interiorId ?? null
            );
          } else {
            sfx.humanVoice(
              getNpcVoiceProfile(npc),
              justProvokedNpc ? 'aggro' : 'hurt',
              npcPan,
              1,
              getNpcPitchBias(npc)
            );
          }
        }
      }

      if (hitAny) {
        gainSkill('swordsmanship', (powerStrike ? 0.55 : 0.35) + challengeBonus + killMasteryBonus);
        gainSkill('tactics', 0.28 + challengeBonus * 0.8 + killMasteryBonus * 0.75);
        if (
          p.equipment.weapon &&
          typeof p.equipment.weapon.maxDurability === 'number' &&
          p.equipment.weapon.maxDurability > 0 &&
          Math.random() < 0.3
        ) {
          const prevDur = p.equipment.weapon.durability ?? p.equipment.weapon.maxDurability;
          if (prevDur > 0) {
            p.equipment.weapon.durability = Math.max(0, prevDur - 1);
            if (p.equipment.weapon.durability === 0) {
              addFloatText(p.x, p.y - 0.55, `${p.equipment.weapon.name} Worn!`, '#fb923c');
              setStatusMessage(
                `${p.equipment.weapon.name} is Worn (-30% DMG) — repair with a Field Repair Kit or at an Anvil Forge.`
              );
            }
          }
        }
      } else if (!powerStrike) {
        // 3. If no creature or NPC was struck, swinging near a resource node (tree/ore/herb) harvests it!
        const { node: closestNode } = findClosestNodeInRange(
          p.x,
          p.y,
          2.85,
          zoneId,
          interiorId,
          p.facing,
          true
        );
        if (closestNode) {
          harvestNode(closestNode, true);
        }
      }
    },
    [
      addFloatText,
      applyKillRewardAndReputation,
      consumeInventoryQty,
      findClosestNodeInRange,
      gainSkill,
      harvestNode,
      spawnParticles,
    ]
  );

  const performArcaneBolt = useCallback((overrideSpellId?: SpellId) => {
    const p = playerRef.current;
    if (p.isDead) {
      addFloatText(p.x, p.y, 'Spirit cannot cast', '#a1a1aa');
      return;
    }

    const knownList =
      p.knownSpells && p.knownSpells.length > 0
        ? p.knownSpells
        : getStarterKnownSpells(p.appearance);
    if (overrideSpellId && knownList.includes(overrideSpellId)) {
      p.activeSpellId = overrideSpellId;
    }
    const activeSpellId: SpellId =
      overrideSpellId && knownList.includes(overrideSpellId)
        ? overrideSpellId
        : p.activeSpellId && knownList.includes(p.activeSpellId)
          ? p.activeSpellId
          : 'spark_dart';
    const spell = SPELL_MAP[activeSpellId] ?? SPELLS[0];

    if ((p.skills.magery ?? 0) < spell.minMagery) {
      addFloatText(p.x, p.y, `Need ${spell.minMagery} Magery for ${spell.name}`, '#fbbf24');
      setStatusMessage(`${spell.name} requires Magery ${spell.minMagery}. Equip an easier spell in your Grimoire [G].`);
      return;
    }

    if (p.mp < spell.manaCost || p.attackCooldown > 0) {
      if (p.mp < spell.manaCost) {
        addFloatText(p.x, p.y, `Low Mana (${spell.manaCost} MP)`, '#60a5fa');
      } else if (p.attackCooldown <= 0.22) {
        bufferedActionRef.current = {
          kind: 'cast',
          expiresAt: performance.now() + 180,
        };
      }
      return;
    }

    // Check required casting reagents (early spells have none; higher spells require herbs/monster drops)
    for (const req of spell.castReagents) {
      const owned = p.inventory
        .filter((i) => i.templateId === req.templateId)
        .reduce((s, i) => s + i.quantity, 0);
      if (owned < req.quantity) {
        const itemName = getItemDisplayName(req.templateId);
        addFloatText(p.x, p.y, `Need ${req.quantity}x ${itemName}`, '#f87171');
        setStatusMessage(
          `Cannot cast ${spell.name}: requires ${req.quantity}x ${itemName}. Switch spells with [X] or open Grimoire [G].`
        );
        return;
      }
    }

    // Consume reagents (with a Magery mastery chance to conserve them)
    if (spell.castReagents.length > 0) {
      const saveChance = getSpellReagentSaveChance(spell, p.skills.magery ?? 0);
      if (Math.random() < saveChance) {
        addFloatText(p.x, p.y - 0.45, 'Reagents Conserved!', '#93c5fd');
      } else {
        for (const req of spell.castReagents) {
          consumeInventoryQty(req.templateId, req.quantity);
        }
      }
    }

    p.mp -= spell.manaCost;
    p.attackCooldown = spell.cooldown;
    p.actionKind = 'cast';
    p.actionDuration = 0.28;
    p.attackTimer = 0.28;

    const spellDayPhase = getDayPhaseInfo(timeOfDayRef.current).phase;
    const spellBuffMods = getEffectiveBuffModifiers(
      p.activeBuffs,
      spellDayPhase === 'Night' || spellDayPhase === 'Dusk'
    );
    const power = Math.round(getSpellPower(spell, p) * spellBuffMods.spellMult);
    const castXp =
      spell.tier === 'Archmage'
        ? 0.48
        : spell.tier === 'Master'
        ? 0.36
        : spell.tier === 'Adept'
        ? 0.26
        : 0.18;

    // 1. Self-Heal Spell (Lesser Mend)
    if (spell.kind === 'self_heal') {
      sfx.heal();
      const prevHp = p.hp;
      p.hp = Math.min(p.maxHp, p.hp + power);
      const healed = Math.max(1, Math.round(p.hp - prevHp));
      spawnParticles(p.x, p.y, spell.color, 10);
      addFloatText(p.x, p.y - 0.25, `+${healed} HP (${spell.name})`, '#34d399');
      gainSkill('magery', castXp);
      scheduleAutoSave();
      setHudTick((t) => t + 1);
      return;
    }

    // 2. Runic Ward Spell (Runic Aegis)
    if (spell.kind === 'ward') {
      sfx.heal();
      p.hp = Math.min(p.maxHp, p.hp + power);
      p.stamina = Math.min(p.maxStamina, p.stamina + 28);
      p.invulnTimer = Math.max(p.invulnTimer, spell.wardDuration ?? 1.8);
      spawnParticles(p.x, p.y, spell.color, 16);
      addFloatText(p.x, p.y - 0.3, `Runic Aegis (+${power} HP)`, '#c084fc');

      // Repel & lightly shock adjacent hostile enemies (outdoors or dungeon interior)
      const partWard = scenePartitionRef.current[currentZoneRef.current];
      const wardEnemies = currentInteriorRef.current
        ? partWard.interiorEnemies.get(currentInteriorRef.current) ?? []
        : partWard.outdoorEnemies;
      for (const en of wardEnemies) {
        if (en.dead) continue;
        const d = Math.hypot(en.x - p.x, en.y - p.y);
        if (d <= 2.7) {
          const wardPulseDmg = Math.round(power * 0.45);
          en.hp -= wardPulseDmg;
          en.hitFlash = 0.15;
          en.slowTimer = 2.0;
          const pushX = ((en.x - p.x) / (d || 1)) * 1.1;
          const pushY = ((en.y - p.y) / (d || 1)) * 1.1;
          if (!currentInteriorRef.current) {
            en.x = Math.max(2, Math.min(MAP_SIZE - 2, en.x + pushX));
            en.y = Math.max(2, Math.min(MAP_SIZE - 2, en.y + pushY));
          }
          addFloatText(en.x, en.y, `${wardPulseDmg}`, spell.color);
        }
      }
      gainSkill('magery', castXp + 0.12);
      scheduleAutoSave();
      setHudTick((t) => t + 1);
      return;
    }

    sfx.cast();

    const zone = worldRef.current.zones[currentZoneRef.current];
    const partCast = scenePartitionRef.current[currentZoneRef.current];
    const interiorId = currentInteriorRef.current;
    const activeEnemies = (
      interiorId ? partCast.interiorEnemies.get(interiorId) ?? [] : partCast.outdoorEnemies
    ).filter((e) => !e.dead);
    const activeNpcs = zone.npcs.filter((n) => !n.dead && (n.interiorId ?? null) === interiorId);

    // 3. Astral Nova (AoE burst around caster + forward lance)
    if (spell.kind === 'nova_lance') {
      p.hp = Math.min(p.maxHp, p.hp + 40);
      spawnParticles(p.x, p.y, spell.color, 20);
      addFloatText(p.x, p.y - 0.35, 'Astral Nova! (+40 HP)', spell.color);
      for (const en of activeEnemies) {
        const d = Math.hypot(en.x - p.x, en.y - p.y);
        if (d <= (spell.aoeRadius ?? 3.8)) {
          const novaDmg = Math.round(power * 0.65);
          en.hp -= novaDmg;
          en.hitFlash = 0.2;
          en.slowTimer = 2.5;
          spawnParticles(en.x, en.y, spell.color, 8);
          addFloatText(en.x, en.y, `${novaDmg}`, spell.color);
        }
      }
    }

    // Aim priority: hovered creature/NPC -> nearest hostile/provoked -> cursor -> nearest living target
    let dirX = 0;
    let dirY = 1;
    let chosen: { x: number; y: number } | null = null;

    if (hoverWorldRef.current) {
      const hw = hoverWorldRef.current;
      let bestHover = 2.2;
      for (const e of activeEnemies) {
        const d = Math.hypot(e.x - hw.wx, e.y - hw.wy);
        if (d < bestHover) {
          bestHover = d;
          chosen = e;
        }
      }
      for (const n of activeNpcs) {
        const d = Math.hypot(n.x - hw.wx, n.y - hw.wy);
        if (d < bestHover) {
          bestHover = d;
          chosen = n;
        }
      }
    }

    if (!chosen) {
      let bestAgg = 9;
      for (const e of activeEnemies) {
        if ((e.disposition ?? 'hostile') === 'hostile' || e.provoked) {
          const d = Math.hypot(e.x - p.x, e.y - p.y);
          if (d < bestAgg) {
            bestAgg = d;
            chosen = e;
          }
        }
      }
      for (const n of activeNpcs) {
        if (n.provoked || getNpcAlignment(n) === 'evil') {
          const d = Math.hypot(n.x - p.x, n.y - p.y);
          if (d < bestAgg) {
            bestAgg = d;
            chosen = n;
          }
        }
      }
    }

    if (chosen) {
      const len = Math.hypot(chosen.x - p.x, chosen.y - p.y) || 1;
      dirX = (chosen.x - p.x) / len;
      dirY = (chosen.y - p.y) / len;
    } else if (hoverWorldRef.current) {
      const dx = hoverWorldRef.current.wx - p.x;
      const dy = hoverWorldRef.current.wy - p.y;
      const len = Math.hypot(dx, dy) || 1;
      dirX = dx / len;
      dirY = dy / len;
    } else {
      let bestAny = 9;
      for (const e of activeEnemies) {
        const d = Math.hypot(e.x - p.x, e.y - p.y);
        if (d < bestAny) {
          bestAny = d;
          chosen = e;
        }
      }
      for (const n of activeNpcs) {
        const d = Math.hypot(n.x - p.x, n.y - p.y);
        if (d < bestAny) {
          bestAny = d;
          chosen = n;
        }
      }
      if (chosen) {
        const len = Math.hypot(chosen.x - p.x, chosen.y - p.y) || 1;
        dirX = (chosen.x - p.x) / len;
        dirY = (chosen.y - p.y) / len;
      }
    }

    const projSpeed =
      spell.id === 'spark_dart'
        ? 10.8
        : spell.id === 'chain_lightning'
        ? 11.5
        : spell.kind === 'aoe_proj'
        ? 8.2
        : 9.5;
    const projRadius =
      spell.tier === 'Archmage' ? 7 : spell.tier === 'Master' ? 6 : spell.id === 'spark_dart' ? 4 : 5;

    projectilesRef.current.push({
      id: `proj_${Date.now()}_${Math.random()}`,
      x: p.x,
      y: p.y,
      vx: dirX * projSpeed,
      vy: dirY * projSpeed,
      damage: power,
      fromPlayer: true,
      color: spell.color,
      radius: projRadius,
      ttl: 1.35,
      spellId: spell.id,
      aoeRadius: spell.aoeRadius,
      chainTargets: spell.chainTargets,
      lifeStealRatio: spell.lifeStealRatio,
      slowDuration: spell.slowDuration,
    });
    gainSkill('magery', castXp);
    setHudTick((t) => t + 1);
  }, [addFloatText, consumeInventoryQty, gainSkill, scheduleAutoSave, spawnParticles]);

  const handleSelectActiveSpell = useCallback(
    (spellId: SpellId) => {
      const p = playerRef.current;
      const known =
        p.knownSpells && p.knownSpells.length > 0
          ? p.knownSpells
          : getStarterKnownSpells(p.appearance);
      if (!known.includes(spellId)) return;
      p.activeSpellId = spellId;
      const sp = SPELL_MAP[spellId];
      if (sp) {
        sfx.equip();
        setStatusMessage(`Equipped Spell: ${sp.name} (${sp.manaCost} MP). Press [R] to cast.`);
      }
      scheduleAutoSave();
      setHudTick((t) => t + 1);
    },
    [scheduleAutoSave]
  );

  const handleTogglePinSpell = useCallback(
    (spellId: SpellId) => {
      const p = playerRef.current;
      const known =
        p.knownSpells && p.knownSpells.length > 0
          ? p.knownSpells
          : getStarterKnownSpells(p.appearance);
      if (!known.includes(spellId)) return;
      const current = p.pinnedSpells && p.pinnedSpells.length > 0 ? [...p.pinnedSpells] : known.slice(0, 4);
      const idx = current.indexOf(spellId);
      if (idx >= 0) {
        current.splice(idx, 1);
      } else {
        if (current.length >= 4) current.shift();
        current.push(spellId);
      }
      p.pinnedSpells = current;
      sfx.click();
      scheduleAutoSave();
      setHudTick((t) => t + 1);
    },
    [scheduleAutoSave]
  );

  const handleCycleActiveSpell = useCallback(() => {
    const p = playerRef.current;
    const known =
      p.knownSpells && p.knownSpells.length > 0
        ? p.knownSpells
        : getStarterKnownSpells(p.appearance);
    if (known.length === 0) return;
    const currentIdx = known.indexOf(p.activeSpellId ?? 'spark_dart');
    const nextId = known[(currentIdx + 1) % known.length];
    p.activeSpellId = nextId;
    const sp = SPELL_MAP[nextId];
    if (sp) {
      sfx.click();
      addFloatText(p.x, p.y - 0.35, `Spell: ${sp.name}`, sp.color);
      setStatusMessage(`Active Spell: ${sp.name} (${sp.manaCost} MP · ${sp.tier})`);
    }
    scheduleAutoSave();
    setHudTick((t) => t + 1);
  }, [addFloatText, scheduleAutoSave]);

  const handleResearchSpell = useCallback(
    (spellId: SpellId, viaTutor = false) => {
      const p = playerRef.current;
      const sp = SPELL_MAP[spellId];
      if (!sp) return;
      const known =
        p.knownSpells && p.knownSpells.length > 0
          ? p.knownSpells
          : getStarterKnownSpells(p.appearance);
      if (known.includes(spellId)) return;

      if (viaTutor) {
        const tutorCost = sp.tutorCostGold ?? 100;
        const reqMagery = Math.max(0, sp.minMagery - 4);
        if ((p.skills.magery ?? 0) < reqMagery || p.gold < tutorCost) return;
        p.gold -= tutorCost;
      } else {
        const rc = sp.researchCost;
        if (!rc) return;
        if ((p.skills.magery ?? 0) < rc.minMagery || p.gold < rc.gold) return;
        for (const req of rc.items) {
          const have = p.inventory
            .filter((i) => i.templateId === req.templateId)
            .reduce((s, i) => s + i.quantity, 0);
          if (have < req.quantity) return;
        }
        p.gold -= rc.gold;
        for (const req of rc.items) {
          consumeInventoryQty(req.templateId, req.quantity);
        }
      }

      p.knownSpells = [...known, spellId];
      p.activeSpellId = spellId;
      gainSkill('magery', viaTutor ? 0.9 : 1.5);
      sfx.skillUp();
      spawnParticles(p.x, p.y, sp.color, 14);
      addFloatText(p.x, p.y - 0.35, `Learned ${sp.name}!`, sp.color);
      setStatusMessage(`Mastered new ${sp.tier} spell: ${sp.name}! Equipped on [R].`);
      scheduleAutoSave();
      setHudTick((t) => t + 1);
    },
    [addFloatText, consumeInventoryQty, gainSkill, scheduleAutoSave, spawnParticles]
  );

  const performDodge = useCallback(() => {
    const p = playerRef.current;
    const encInfo = getEncumbranceInfo(
      getInventoryWeight(p.inventory),
      getPlayerMaxCarryWeight(p),
      p.skills.athletics ?? 0
    );
    if (!encInfo.canDodge) {
      addFloatText(p.x, p.y, 'Too heavy to dodge!', '#ef4444');
      setStatusMessage('Overburdened: drop/store pack items or train 40 Athletics to regain dodge roll.');
      return;
    }
    const athDiscount = 1 - Math.min(0.4, (p.skills.athletics ?? 0) * 0.004);
    const dodgeCost = Math.round(20 * encInfo.stamCostMult * athDiscount);
    if (p.dodgeCooldown > 0 || p.stamina < dodgeCost) return;
    p.stamina -= dodgeCost;
    p.dodgeTimer = 0.22;
    p.dodgeCooldown = 0.9;
    p.invulnTimer = 0.3;
    gainSkill('athletics', 0.38);
    sfx.dodge();
    spawnParticles(p.x, p.y, '#cbd5e1', 5);
  }, [addFloatText, gainSkill, spawnParticles]);

  const performSwapLoadout = useCallback(() => {
    const p = playerRef.current;
    if (p.isDead) return;
    const curWep = p.equipment.weapon ?? null;
    const curOff = p.equipment.offhand ?? null;
    const altWep = p.altWeapon ?? null;
    const altOff = p.altOffhand ?? null;
    if (!curWep && !curOff && !altWep && !altOff) {
      addFloatText(p.x, p.y - 0.3, 'No weapon or alternate set to swap', '#94a3b8');
      setStatusMessage('Equip a weapon/bow or set an alternate loadout first before swapping [Z].');
      return;
    }
    if (altWep) p.equipment.weapon = altWep;
    else delete p.equipment.weapon;
    if (altOff) p.equipment.offhand = altOff;
    else delete p.equipment.offhand;
    p.altWeapon = curWep;
    p.altOffhand = curOff;
    syncEncumbranceStatus(true);
    sfx.equip();
    const activeName = p.equipment.weapon?.name || p.equipment.offhand?.name || 'Unarmed';
    addFloatText(p.x, p.y - 0.35, `Swapped: ${activeName}`, '#60a5fa');
    setStatusMessage(`Loadout swapped to ${activeName} [Z].`);
    scheduleAutoSave();
    setHudTick((t) => t + 1);
  }, [addFloatText, scheduleAutoSave, syncEncumbranceStatus]);

  const performTame = useCallback(() => {
    const p = playerRef.current;
    if (p.isDead) {
      addFloatText(p.x, p.y, 'Spirits cannot tame', '#a1a1aa');
      return;
    }
    if (currentInteriorRef.current) {
      addFloatText(p.x, p.y, 'Go outdoors to tame creatures', '#fbbf24');
      setStatusMessage('Taming requires open air — step outside to bond with wild creatures.');
      return;
    }

    const zoneId = currentZoneRef.current;
    const partTame = scenePartitionRef.current[zoneId];
    let target: Enemy | null = null;

    if (hoverWorldRef.current) {
      const hw = hoverWorldRef.current;
      let bestHover = 1.9;
      for (const en of partTame.outdoorEnemies) {
        if (en.dead) continue;
        if (Math.hypot(en.x - p.x, en.y - p.y) > 4.2) continue;
        const spec = getCreatureTamingSpec(en);
        if (spec.isHuman || !spec.tameable) continue;
        const d = Math.hypot(en.x - hw.wx, en.y - hw.wy);
        if (d < bestHover) {
          bestHover = d;
          target = en;
        }
      }
    }

    if (!target) {
      let bestCreatureDist = 4.2;
      let fallbackHuman: Enemy | null = null;
      let bestHumanDist = 4.2;
      for (const en of partTame.outdoorEnemies) {
        if (en.dead) continue;
        const d = Math.hypot(en.x - p.x, en.y - p.y);
        if (d > 4.2) continue;
        const spec = getCreatureTamingSpec(en);
        if (!spec.isHuman && spec.tameable) {
          if (d < bestCreatureDist) {
            bestCreatureDist = d;
            target = en;
          }
        } else if (d < bestHumanDist) {
          bestHumanDist = d;
          fallbackHuman = en;
        }
      }
      if (!target) target = fallbackHuman;
    }

    if (!target) {
      const zone = worldRef.current.zones[zoneId];
      const nearbyHumanNpc = zone.npcs.find(
        (n) => !n.dead && (n.interiorId ?? null) === null && Math.hypot(n.x - p.x, n.y - p.y) < 3.2
      );
      if (nearbyHumanNpc) {
        addFloatText(nearbyHumanNpc.x, nearbyHumanNpc.y - 0.35, 'Cannot tame humans', '#f87171');
        setStatusMessage(`${nearbyHumanNpc.name} is human and cannot be tamed.`);
      } else {
        addFloatText(p.x, p.y, 'No creature in taming range', '#94a3b8');
        setStatusMessage('Move close to a wild creature outdoors to attempt taming [T].');
      }
      return;
    }

    const check = evaluateTamingAttempt(target, p);
    if (!check.spec.isHuman && check.spec.tameable) {
      if (!p.encounteredCreatures) p.encounteredCreatures = [];
      if (!p.encounteredCreatures.includes(target.kind)) {
        p.encounteredCreatures.push(target.kind);
      }
    }
    if (!check.canAttempt) {
      if (check.spec.isHuman || !check.spec.tameable) {
        addFloatText(target.x, target.y - 0.35, 'Cannot tame humans', '#f87171');
        setStatusMessage(`${target.name} is human and cannot be tamed.`);
      } else {
        addFloatText(target.x, target.y - 0.35, check.shortTag, '#fbbf24');
        setStatusMessage(`Cannot tame ${target.name} yet: ${check.missingReasons.join(' · ')}.`);
      }
      return;
    }

    p.facing = target.x < p.x ? 'W' : 'E';
    p.actionKind = 'cast';
    p.actionDuration = 0.28;
    p.attackTimer = 0.28;
    p.attackCooldown = 0.7;

    if (Math.random() > check.successChance) {
      gainSkill('taming', 0.35);
      sfx.creatureSound(target.kind, 'aggro', calcAudioPan(target.x, p.x), 0.78);
      spawnParticles(target.x, target.y, '#fbbf24', 6);
      addFloatText(target.x, target.y - 0.35, `Resisted (${Math.round(check.successChance * 100)}%)`, '#fbbf24');
      setStatusMessage(
        `${target.name} resisted taming (${Math.round(check.successChance * 100)}% odds). Try again — bonding item kept.`
      );
      scheduleAutoSave();
      setHudTick((t) => t + 1);
      return;
    }

    if (check.spec.requiredItem && check.spec.requiredItem.consume !== false) {
      consumeInventoryQty(check.spec.requiredItem.templateId, check.spec.requiredItem.quantity);
    }

    if (!p.companions) p.companions = [];
    const existingSameKind = p.companions.find((c) => c.kind === target.kind);

    target.dead = true;
    target.provoked = false;
    target.aiState = 'idle';
    target.respawnTimer = target.isBoss ? 120 : 50;

    if (existingSameKind) {
      const training = applyDuplicateTameTraining(existingSameKind, p.skills.taming ?? 0);
      gainSkill('taming', Math.min(3.8, 1.0 + check.spec.minTaming * 0.035));
      awardFame(
        training.upgraded ? (target.isBoss ? 18 : check.spec.minTaming >= 45 ? 7 : 3) : 1,
        target.x,
        target.y - 0.55,
        false
      );

      if (training.upgraded) {
        const gainParts = [`+${training.hpGain} HP`, `+${training.dmgGain} ATK`];
        if (training.spdGain > 0) gainParts.push(`+${training.spdGain.toFixed(2)} SPD`);
        sfx.skillUp();
        spawnParticles(target.x, target.y, '#fbbf24', 16);
        addFloatText(target.x, target.y - 0.3, `${existingSameKind.name} +Stats!`, '#fbbf24');
        setStatusMessage(
          `Bonded with another ${target.name} (tame #${training.tameCount})! Your ${existingSameKind.name} grew stronger (${gainParts.join(', ')}).`
        );
      } else {
        sfx.tame();
        sfx.creatureSound(target.kind, 'idle', calcAudioPan(target.x, p.x), 0.85);
        spawnParticles(target.x, target.y, '#34d399', 10);
        addFloatText(target.x, target.y - 0.3, `Trained ${existingSameKind.name}`, '#34d399');
        setStatusMessage(
          `Tamed another ${target.name} (tame #${training.tameCount}) — stats didn't rise this time (${Math.round(training.upgradeChance * 100)}% odds), vigor restored (+Taming XP).`
        );
      }
      scheduleAutoSave();
      setHudTick((t) => t + 1);
      return;
    }

    const companion = createCompanionFromEnemy(target, p.skills.taming ?? 0, zoneId);
    for (const existing of p.companions) {
      if (existing.active) {
        existing.xp = 0;
      }
      existing.active = false;
    }
    p.companions.push(companion);

    gainSkill('taming', Math.min(4.2, 1.2 + check.spec.minTaming * 0.04));
    awardFame(target.isBoss ? 25 : check.spec.minTaming >= 45 ? 10 : 4, target.x, target.y - 0.55, false);
    sfx.tame();
    sfx.creatureSound(target.kind, 'idle', calcAudioPan(target.x, p.x), 0.85);
    spawnParticles(target.x, target.y, '#34d399', 14);
    addFloatText(target.x, target.y - 0.3, `Tamed ${target.name}!`, '#34d399');
    setStatusMessage(`Tamed ${target.name}! It now fights beside you as an active companion.`);
    scheduleAutoSave();
    setHudTick((t) => t + 1);
  }, [addFloatText, awardFame, consumeInventoryQty, gainSkill, scheduleAutoSave, spawnParticles]);

  const handleToggleCompanionActive = useCallback(
    (companionId: string) => {
      const p = playerRef.current;
      if (!p.companions) return;
      const target = p.companions.find((c) => c.id === companionId);
      if (!target) return;
      const activating = !target.active;
      const prevActive = p.companions.find((c) => c.active && c.id !== target.id);
      const lostTargetXp = Math.floor(target.xp ?? 0);
      const lostSwapXp = prevActive ? Math.floor(prevActive.xp ?? 0) : 0;

      // Caveat: stabling or swapping pets resets any accumulated XP toward the next level
      for (const c of p.companions) {
        if (c.active) {
          c.xp = 0;
        }
        c.active = false;
      }
      if (activating) {
        target.active = true;
        target.xp = 0;
        target.x = p.x - 1.0;
        target.y = p.y + 0.6;
        target.aiState = 'idle';
        target.attackCooldown = 0.2;
        if (target.hp < 1) target.hp = Math.max(1, Math.round(target.maxHp * 0.3));
        sfx.tame();
        sfx.creatureSound(target.kind, 'idle', -0.15, 0.85);
        addFloatText(p.x, p.y - 0.3, `Summoned ${target.name}`, '#34d399');
        setStatusMessage(
          prevActive && lostSwapXp > 0
            ? `Swapped to ${target.name} (${prevActive.name} lost ${lostSwapXp} unbanked XP toward next level).`
            : `${target.name} (Lv.${target.level ?? 1}) is now following beside you.`
        );
      } else {
        sfx.click();
        setStatusMessage(
          lostTargetXp > 0
            ? `${target.name} was stabled (${lostTargetXp} unbanked XP toward next level was lost).`
            : `${target.name} was stabled in your Companions roster.`
        );
      }
      scheduleAutoSave();
      setHudTick((t) => t + 1);
    },
    [addFloatText, scheduleAutoSave]
  );

  const handleSetCompanionStance = useCallback(
    (companionId: string, stance: CompanionStance) => {
      const p = playerRef.current;
      const target = p.companions?.find((c) => c.id === companionId);
      if (!target) return;
      target.stance = stance;
      sfx.click();
      setStatusMessage(`${target.name} stance set to ${stance.charAt(0).toUpperCase() + stance.slice(1)}.`);
      scheduleAutoSave();
      setHudTick((t) => t + 1);
    },
    [scheduleAutoSave]
  );

  const handleHealCompanion = useCallback(
    (companionId: string) => {
      const p = playerRef.current;
      const target = p.companions?.find((c) => c.id === companionId);
      if (!target || target.hp >= target.maxHp) return;
      let healAmt = Math.max(12, Math.round(target.maxHp * 0.28));
      let usedLabel = 'Field Tending';
      if (consumeInventoryQty('bandage', 1)) {
        healAmt = Math.max(24, Math.round(target.maxHp * 0.5));
        usedLabel = 'Linen Bandage';
      } else if (consumeInventoryQty('wild_berries', 1)) {
        healAmt = Math.max(18, Math.round(target.maxHp * 0.4));
        usedLabel = 'Wild Berries';
      } else if (consumeInventoryQty('healing_potion', 1)) {
        healAmt = target.maxHp;
        usedLabel = 'Crimson Vial';
      }
      target.hp = Math.min(target.maxHp, target.hp + healAmt);
      gainSkill('taming', 0.3);
      sfx.heal();
      spawnParticles(target.active ? target.x : p.x, target.active ? target.y : p.y, '#34d399', 8);
      addFloatText(target.active ? target.x : p.x, (target.active ? target.y : p.y) - 0.3, `+${healAmt} HP (${target.name})`, '#34d399');
      setStatusMessage(`Tended ${target.name} with ${usedLabel} (+${healAmt} HP).`);
      scheduleAutoSave();
      setHudTick((t) => t + 1);
    },
    [addFloatText, consumeInventoryQty, gainSkill, scheduleAutoSave, spawnParticles]
  );

  const handleReleaseCompanion = useCallback(
    (companionId: string) => {
      const p = playerRef.current;
      if (!p.companions) return;
      const idx = p.companions.findIndex((c) => c.id === companionId);
      if (idx === -1) return;
      const [removed] = p.companions.splice(idx, 1);
      sfx.click();
      setStatusMessage(`Released ${removed.name} back into the wilds.`);
      scheduleAutoSave();
      setHudTick((t) => t + 1);
    },
    [scheduleAutoSave]
  );

  const handlePetCompanion = useCallback(
    (companionId?: string) => {
      const p = playerRef.current;
      const comp = companionId
        ? p.companions?.find((c) => c.id === companionId)
        : p.companions?.find((c) => c.active);
      if (!comp) return;
      const nowSec = performance.now() / 1000;
      const onCd = nowSec < companionPetCooldownRef.current;
      const usedTreat =
        !onCd &&
        (consumeInventoryQty('spiced_venison', 1) ||
          consumeInventoryQty('wild_berries', 1) ||
          consumeInventoryQty('cooked_fish', 1));
      const healAmt = Math.max(10, Math.round(comp.maxHp * (usedTreat ? 0.35 : 0.15)));
      comp.hp = Math.min(comp.maxHp, comp.hp + healAmt);
      sfx.creatureSound(comp.kind, 'idle', 0, 0.95);
      const cx = comp.active ? comp.x : p.x;
      const cy = comp.active ? comp.y : p.y;
      spawnParticles(cx, cy, '#f472b6', 10);
      if (!onCd) {
        companionPetCooldownRef.current = nowSec + 10;
        const lvRes = awardActiveCompanionXp(comp, usedTreat ? 3.5 : 1.5);
        gainSkill('taming', usedTreat ? 0.35 : 0.18);
        if (lvRes.levelsGained > 0) {
          addFloatText(cx, cy - 0.5, `${comp.name} reached Lv.${lvRes.newLevel}!`, '#fbbf24');
        } else {
          addFloatText(
            cx,
            cy - 0.35,
            usedTreat ? `♥ Treat Fed! (+${healAmt} HP)` : `♥ Happy ${comp.name}! (+${healAmt} HP)`,
            '#f9a8d4'
          );
        }
      } else {
        addFloatText(cx, cy - 0.35, `♥ ${comp.name} purrs happily`, '#f9a8d4');
      }
      setStatusMessage(
        usedTreat
          ? `Fed ${comp.name} a treat — restored +${healAmt} HP and boosted loyalty XP!`
          : `You petted ${comp.name}. It vocalizes happily (+${healAmt} HP).`
      );
      scheduleAutoSave();
      setHudTick((t) => t + 1);
    },
    [addFloatText, consumeInventoryQty, gainSkill, scheduleAutoSave, spawnParticles]
  );

  const isNearFreshWater = useCallback(
    (wx: number, wy: number, zoneId: BiomeId, isIndoors: boolean): boolean => {
      if (isIndoors) return false;
      // Southern Sunlit Coast bay/ocean is saltwater; northern Silverwind River (wy < 235) is fresh
      if (zoneId === 'coast' && wy >= 235) return false;
      const map = worldRef.current.zones[zoneId].map;
      const cx = Math.floor(wx + 0.5);
      const cy = Math.floor(wy + 0.5);
      for (let dy = -2; dy <= 2; dy++) {
        for (let dx = -2; dx <= 2; dx++) {
          const tx = cx + dx;
          const ty = cy + dy;
          if (tx >= 0 && tx < map.width && ty >= 0 && ty < map.height) {
            if (map.tiles[ty][tx] === 'water') return true;
          }
        }
      }
      return false;
    },
    []
  );

  const performFish = useCallback(() => {
    const p = playerRef.current;
    if (p.isDead) return;
    if (currentInteriorRef.current) {
      setStatusMessage('Step outdoors beside a river, lake, spring, or coast to fish.');
      return;
    }

    const activeCast = fishingCastRef.current;
    if (activeCast) {
      if (activeCast.phase === 'waiting') {
        fishingCastRef.current = null;
        sfx.click();
        setStatusMessage('You reel your fishing line back in.');
        setHudTick((t) => t + 1);
        return;
      }

      // Active bite! Reel catch
      const zoneId = currentZoneRef.current;
      const zone = worldRef.current.zones[zoneId];
      const gear = getPlayerFishingGearAndBait(p);
      if (gear.baitId) {
        consumeInventoryQty(gear.baitId, 1);
      }

      const curW = weatherRef.current;
      const weatherLuckBonus = curW === 'storm' ? 0.35 : curW === 'rain' ? 0.15 : 0;
      const buffLuckBonus = getEffectiveBuffModifiers(p.activeBuffs, false).treasureLuckBonus;
      const catchRes = rollFishingCatch({
        fishingLevel: p.skills.fishing ?? 0,
        cartographyLevel: p.skills.cartography ?? 0,
        zoneId,
        dayPhase: getDayPhaseInfo(timeOfDayRef.current).phase,
        gear: {
          ...gear,
          tierLuckBonus: gear.tierLuckBonus + weatherLuckBonus,
          treasureBonus: gear.treasureBonus + buffLuckBonus,
        },
      });

      fishingCastRef.current = null;
      p.actionKind = 'gather';
      p.actionDuration = 0.28;
      p.attackTimer = 0.28;

      gainSkill('fishing', catchRes.xpGain);
      if (catchRes.gold > 0) p.gold += catchRes.gold;
      for (const it of catchRes.items) addInventoryItem(it);
      if (catchRes.fame > 0) awardFame(catchRes.fame, p.x, p.y - 0.7, false);

      if (!p.fishingStats) p.fishingStats = createInitialFishingStats();
      let extraCatchNote = '';
      if (catchRes.kind === 'fish') {
        const caughtFish = catchRes.items[0];
        if (caughtFish) {
          p.fishingStats.totalCaught += 1;
          const weightLb = rollFishCatchWeightLb(caughtFish.templateId, p.skills.fishing ?? 0);
          const prevRec = p.fishingStats.species[caughtFish.templateId];
          const isNewSpecies = !prevRec;
          const isRecord = !prevRec || weightLb > prevRec.heaviestLb;
          p.fishingStats.species[caughtFish.templateId] = {
            count: (prevRec?.count ?? 0) + 1,
            heaviestLb: Math.max(prevRec?.heaviestLb ?? 0, weightLb),
          };
          extraCatchNote = ` (${weightLb.toFixed(1)} lb${isNewSpecies ? ' · NEW!' : isRecord ? ' · Record!' : ''})`;
          advanceBountyProgress('fish', caughtFish.templateId, 1);
        }
      } else if (catchRes.kind === 'treasure_map') {
        p.fishingStats.mapsFished += 1;
      } else if (catchRes.kind === 'sunken_treasure') {
        p.fishingStats.coffersOpened += 1;
        if (Math.random() < 0.35) {
          const rTier: 1 | 2 | 3 = zoneId === 'caldera' || zoneId === 'ruins' ? 3 : zoneId === 'ironcrag' ? 2 : 1;
          addInventoryItem(createUnidentifiedRelic(rTier, zoneId));
          extraCatchNote = ' + Unidentified Relic!';
        }
      } else if (catchRes.kind === 'rare_enemy') {
        p.fishingStats.monstersHooked += 1;
      }

      sfx.splash(catchRes.kind !== 'fish');
      if (catchRes.kind !== 'rare_enemy') {
        sfx.fishCatch(catchRes.tier >= 3 || catchRes.kind !== 'fish');
      }
      spawnParticles(activeCast.waterX, activeCast.waterY, catchRes.color, catchRes.kind === 'fish' ? 9 : 14);
      addFloatText(activeCast.waterX, activeCast.waterY - 0.2, `${catchRes.floatText}${extraCatchNote}`, catchRes.color);
      setStatusMessage(`${catchRes.statusMessage}${extraCatchNote}`);

      if (catchRes.spawnEnemy) {
        const sc = catchRes.spawnEnemy;
        let spawnX: number | null = null;
        let spawnY: number | null = null;
        const baseAng = Math.atan2(p.y - activeCast.waterY, p.x - activeCast.waterX);
        const canSpawnLand = (wx: number, wy: number) => {
          const tx = Math.floor(wx + 0.5);
          const ty = Math.floor(wy + 0.5);
          if (tx < 0 || ty < 0 || tx >= zone.map.width || ty >= zone.map.height) return false;
          const t = zone.map.tiles[ty][tx];
          if (t === 'wall' || t === 'water') return false;
          for (const b of zone.buildings) {
            if (Math.abs(wx - b.overworldX) <= 1.46 && Math.abs(wy - b.overworldY) <= 1.46) return false;
          }
          const nGrid = blockedNodeGridsRef.current.byZone[zoneId];
          if (nGrid) {
            for (let ny = ty - 1; ny <= ty + 1; ny++) {
              for (let nx = tx - 1; nx <= tx + 1; nx++) {
                const n = nGrid.get((ny << 10) | nx);
                if (n && n.respawnTimer <= 0 && Math.abs(n.x - wx) < 0.65 && Math.abs(n.y - wy) < 0.65) {
                  return false;
                }
              }
            }
          }
          return true;
        };
        for (let r = 1.6; r <= 4.6 && spawnX === null; r += 0.9) {
          for (let a = 0; a < 10; a++) {
            const ang = baseAng + (a * Math.PI) / 5;
            const cx = p.x + Math.cos(ang) * r;
            const cy = p.y + Math.sin(ang) * r;
            if (canSpawnLand(cx, cy)) {
              spawnX = cx;
              spawnY = cy;
              break;
            }
          }
        }
        if (spawnX !== null && spawnY !== null) {
          const slotId = `evt_fish_${zoneId}`;
          const existing = zone.enemies.find((e) => e.id === slotId);
          if (!existing) {
            const spawned: Enemy = {
              id: slotId,
              name: sc.name,
              kind: sc.kind,
              x: spawnX,
              y: spawnY,
              homeX: spawnX,
              homeY: spawnY,
              facing: 'S',
              hp: sc.hp,
              maxHp: sc.hp,
              damage: sc.damage,
              speed: sc.speed,
              attackRange: sc.attackRange ?? 1.4,
              aggroRange: 10,
              aiState: 'chase',
              attackTimer: 0,
              windupTimer: 0,
              attackCooldown: 0.5,
              respawnTimer: 0,
              walkCycle: 0,
              dead: false,
              goldDrop: sc.goldDrop,
              lootTable: sc.lootTable,
              hitFlash: 0,
              zoneId,
              disposition: sc.disposition,
              provoked: true,
            };
            zone.enemies.push(spawned);
            scenePartitionRef.current[zoneId].outdoorEnemies.push(spawned);
          } else {
            existing.name = sc.name;
            existing.kind = sc.kind;
            existing.x = spawnX;
            existing.y = spawnY;
            existing.homeX = spawnX;
            existing.homeY = spawnY;
            existing.facing = 'S';
            existing.hp = sc.hp;
            existing.maxHp = sc.hp;
            existing.damage = sc.damage;
            existing.speed = sc.speed;
            existing.attackRange = sc.attackRange ?? 1.4;
            existing.aggroRange = 10;
            existing.aiState = 'chase';
            existing.windupTimer = 0;
            existing.attackCooldown = 0.5;
            existing.respawnTimer = 0;
            existing.dead = false;
            existing.goldDrop = sc.goldDrop;
            existing.lootTable = sc.lootTable;
            existing.hitFlash = 0;
            existing.disposition = sc.disposition;
            existing.provoked = true;
          }
          spawnParticles(spawnX, spawnY, '#ef4444', 12);
        }
      }

      scheduleAutoSave();
      setHudTick((t) => t + 1);
      return;
    }

    // Start new cast if near a qualifying water cluster (6+ other water tiles in proximity)
    const zoneId = currentZoneRef.current;
    const zone = worldRef.current.zones[zoneId];
    const spot = findFishableWaterSpot(p.x, p.y, zone.map.tiles, false);
    if (!spot) {
      addFloatText(p.x, p.y - 0.5, 'Need deeper water (6+ nearby tiles)', '#94a3b8');
      setStatusMessage('Stand beside any river, lake, spring, or coast with at least 6 nearby water tiles to fish.');
      return;
    }
    if (p.stamina < 6) {
      addFloatText(p.x, p.y - 0.5, 'Too exhausted to cast!', '#fb923c');
      return;
    }

    p.stamina = Math.max(0, p.stamina - 6);
    p.targetX = null;
    p.targetY = null;
    p.facing =
      spot.wx < p.x - 0.35 ? 'W' : spot.wx > p.x + 0.35 ? 'E' : spot.wy < p.y ? 'N' : 'S';
    p.actionKind = 'gather';
    p.actionDuration = 0.25;
    p.attackTimer = 0.25;

    const gear = getPlayerFishingGearAndBait(p);
    const fishLv = p.skills.fishing ?? 0;
    const weatherSpeedBoost = weatherRef.current === 'rain' ? 0.22 : weatherRef.current === 'storm' ? 0.14 : 0;
    const baseWait = Math.max(1.3, 2.75 - fishLv * 0.011);
    const waitDuration = Math.max(
      0.95,
      baseWait * (1 - Math.min(0.68, gear.speedBonus * 0.55 + weatherSpeedBoost)) + Math.random() * 0.55
    );

    fishingCastRef.current = {
      zoneId,
      waterX: spot.wx,
      waterY: spot.wy,
      phase: 'waiting',
      timer: waitDuration,
      castAt: performance.now() / 1000,
    };

    sfx.splash(false);
    spawnParticles(spot.wx, spot.wy, '#7dd3fc', 8);
    addFloatText(
      spot.wx,
      spot.wy - 0.25,
      gear.baitName ? `Cast (${gear.baitName})` : 'Line Cast...',
      '#7dd3fc'
    );
    setStatusMessage(
      `Line cast (${spot.otherWaterCount + 1} water tiles nearby)${gear.rodName ? ` · ${gear.rodName}` : ''}${
        gear.baitName ? ` · ${gear.baitName}` : ''
      }. Wait for a bite!`
    );
    setHudTick((t) => t + 1);
  }, [addFloatText, addInventoryItem, advanceBountyProgress, awardFame, consumeInventoryQty, gainSkill, scheduleAutoSave, spawnParticles]);

  const applyConsumableEffects = useCallback(
    (item: GameItem) => {
      const p = playerRef.current;
      if (item.buffKind && item.buffDurationSec) {
        const nextBuff: TimedBuff = {
          id: item.templateId,
          kind: item.buffKind,
          label: item.buffLabel ?? item.name,
          color: item.buffColor ?? '#c084fc',
          remainingSec: item.buffDurationSec,
          durationSec: item.buffDurationSec,
          summary: item.buffSummary ?? item.description,
        };
        p.activeBuffs = [...(p.activeBuffs ?? []).filter((b) => b.kind !== item.buffKind), nextBuff];
        const newHpBonus = getEffectiveBuffModifiers(p.activeBuffs, false).maxHpBonus;
        p.maxHp = 100 + Math.floor((p.skills.swordsmanship + p.skills.parrying) * 0.8) + newHpBonus;
        if (item.buffKind === 'iron_stomach') {
          p.hp = Math.min(p.maxHp, p.hp + 15);
        }
        syncEncumbranceStatus(false);
      }

      if (item.healHp) p.hp = Math.min(p.maxHp, p.hp + item.healHp);
      if (item.healMp) p.mp = Math.min(p.maxMp, p.mp + item.healMp);
      if (item.healStam) p.stamina = Math.min(p.maxStamina, p.stamina + item.healStam);
      if (item.restoreFood) p.hunger = Math.min(100, (p.hunger ?? 100) + item.restoreFood);
      if (item.restoreWater) p.hydration = Math.min(100, (p.hydration ?? 100) + item.restoreWater);
      if (item.restoreRest) p.rest = Math.min(100, (p.rest ?? 100) + item.restoreRest);

      if (p.hunger >= 35) survivalWarnRef.current.hunger = false;
      if (p.hydration >= 35) survivalWarnRef.current.hydration = false;
      if (p.rest >= 35) survivalWarnRef.current.rest = false;

      const tags: string[] = [];
      if (item.buffLabel) tags.push(item.buffLabel);
      if (item.restoreFood) tags.push(`+${item.restoreFood} Food`);
      if (item.restoreWater) tags.push(`+${item.restoreWater} Water`);
      if (item.restoreRest) tags.push(`+${item.restoreRest} Rest`);
      if (item.healHp && !item.restoreFood) tags.push(`+${item.healHp} HP`);
      if (item.healMp && !item.restoreWater) tags.push(`+${item.healMp} MP`);
      const label = tags.length > 0 ? tags.slice(0, 2).join(' ') : 'Recovered';
      const color =
        item.buffColor ?? (item.restoreFood ? '#fb923c' : item.restoreWater ? '#38bdf8' : '#10b981');
      addFloatText(p.x, p.y, label, color);
      if (
        item.buffKind &&
        ['fire_ward', 'frost_skin', 'stamina_surge', 'venom_edge', 'treasure_luck', 'night_sight'].includes(
          item.buffKind
        )
      ) {
        sfx.alchemy();
      } else {
        sfx.heal();
      }
      if (item.buffLabel) {
        setStatusMessage(`Active Buff: ${item.buffLabel} (${item.buffSummary ?? item.description})`);
      }
    },
    [addFloatText, syncEncumbranceStatus]
  );

  const useQuickConsumable = useCallback(
    (templateId: string) => {
      const p = playerRef.current;
      if (p.isDead) return;
      const item = p.inventory.find((i) => i.templateId === templateId);
      if (!item) {
        addFloatText(p.x, p.y, `No ${RESOURCE_ITEMS[templateId]?.name || 'Item'}`, '#94a3b8');
        return;
      }
      applyConsumableEffects(item);
      consumeInventoryQty(templateId, 1);
      scheduleAutoSave();
      setHudTick((t) => t + 1);
    },
    [addFloatText, applyConsumableEffects, consumeInventoryQty, scheduleAutoSave]
  );

  const useBestFood = useCallback(() => {
    const p = playerRef.current;
    if (p.isDead) return;
    const priority = [
      'wild_berries',
      'hearth_bread',
      'trail_rations',
      'roasted_venison',
      'cooked_steak_herb',
      'seared_fillet',
      'spiced_moonbass_plate',
      'angler_crown_chowder',
      'spiced_cider',
    ];
    let food = p.inventory.find((i) => priority.includes(i.templateId));
    if (!food) {
      food = p.inventory.find((i) => (i.restoreFood ?? 0) > 0);
    } else {
      for (const tid of priority) {
        const match = p.inventory.find((i) => i.templateId === tid);
        if (match) {
          food = match;
          break;
        }
      }
    }
    if (!food) {
      addFloatText(p.x, p.y, 'No food — forage berries or buy rations', '#fbbf24');
      setStatusMessage('Out of food! Forage Wild Berries from herb patches or visit a merchant.');
      return;
    }
    applyConsumableEffects(food);
    consumeInventoryQty(food.templateId, 1);
    setStatusMessage(`Ate ${food.name}. Nourishment: ${Math.round(p.hunger)}%.`);
    scheduleAutoSave();
    setHudTick((t) => t + 1);
  }, [addFloatText, applyConsumableEffects, consumeInventoryQty, scheduleAutoSave]);

  const useBestDrink = useCallback(() => {
    const p = playerRef.current;
    if (p.isDead) return;
    const zoneId = currentZoneRef.current;
    if (isNearFreshWater(p.x, p.y, zoneId, !!currentInteriorRef.current)) {
      p.hydration = 100;
      p.stamina = Math.min(p.maxStamina, p.stamina + 18);
      survivalWarnRef.current.hydration = false;
      gainSkill('survival', 0.25);
      const hasWaterskin = p.inventory.some((i) => i.templateId === 'spring_waterskin');
      if (!hasWaterskin) {
        addInventoryItem(createItemFromTemplate('spring_waterskin', 1));
        addFloatText(p.x, p.y, 'Drank & Refilled Waterskin', '#38bdf8');
        setStatusMessage('Drank fresh water and filled a Spring Waterskin.');
      } else {
        addFloatText(p.x, p.y, 'Hydration 100%', '#38bdf8');
        setStatusMessage('Drank cool fresh water from the stream.');
      }
      sfx.heal();
      spawnParticles(p.x, p.y, '#38bdf8', 7);
      scheduleAutoSave();
      setHudTick((t) => t + 1);
      return;
    }

    const priority = ['spring_waterskin', 'spiced_cider', 'wild_berries'];
    let drink: GameItem | undefined;
    for (const tid of priority) {
      const match = p.inventory.find((i) => i.templateId === tid);
      if (match) {
        drink = match;
        break;
      }
    }
    if (!drink) {
      addFloatText(p.x, p.y, 'No water — visit a spring or craft [B]', '#38bdf8');
      setStatusMessage(
        'Out of drinks! Stand beside any stream or spring, or craft a Spring Waterskin via Field Craft [B].'
      );
      return;
    }
    applyConsumableEffects(drink);
    consumeInventoryQty(drink.templateId, 1);
    setStatusMessage(`Drank ${drink.name}. Hydration: ${Math.round(p.hydration)}%.`);
    scheduleAutoSave();
    setHudTick((t) => t + 1);
  }, [
    addFloatText,
    addInventoryItem,
    applyConsumableEffects,
    consumeInventoryQty,
    gainSkill,
    isNearFreshWater,
    scheduleAutoSave,
    spawnParticles,
  ]);

  const performRest = useCallback((mode: 'quick' | 'dawn' | 'dusk' | 'night' = 'quick') => {
    const p = playerRef.current;
    if (p.isDead) {
      addFloatText(p.x, p.y, 'Spirits do not need rest', '#a1a1aa');
      return;
    }

    if (restCooldownRef.current > 0) {
      const rem = Math.ceil(restCooldownRef.current);
      addFloatText(p.x, p.y, `Rest Ready in ${rem}s`, '#94a3b8');
      setStatusMessage(`You recently rested. Wait ${rem}s before making camp again.`);
      return;
    }

    const zoneId = currentZoneRef.current;
    const zone = worldRef.current.zones[zoneId];
    const isIndoors = !!currentInteriorRef.current;
    const inTownSanctuary =
      !isIndoors &&
      zoneId === 'valenford' &&
      Math.hypot(p.x - PLAYER_SPAWN.x, p.y - PLAYER_SPAWN.y) < 18;
    const nearShelter = isIndoors || inTownSanctuary;
    const nearCampfire =
      !isIndoors &&
      zone.nodes.some(
        (n) => !n.interiorId && n.kind === 'campfire' && Math.hypot(n.x - p.x, n.y - p.y) < 4.5
      );
    const nearAnchor =
      !isIndoors &&
      zone.nodes.some(
        (n) =>
          !n.interiorId &&
          (n.kind === 'waystone' || n.kind === 'shrine') &&
          Math.hypot(n.x - p.x, n.y - p.y) < 4.5
      );
    const nearSanctuary = nearCampfire || inTownSanctuary || nearAnchor;

    const provokedNpcNear = zone.npcs.some(
      (n) =>
        !n.dead &&
        !!n.provoked &&
        (n.interiorId ?? null) === currentInteriorRef.current &&
        Math.hypot(n.x - p.x, n.y - p.y) < 10
    );
    if (provokedNpcNear) {
      addFloatText(p.x, p.y, 'In combat!', '#ef4444');
      setStatusMessage('Cannot rest while someone is attacking you.');
      return;
    }

    if (!isIndoors && !nearSanctuary) {
      const enemyNear = zone.enemies.some(
        (en) =>
          !en.dead &&
          ((en.disposition ?? 'hostile') === 'hostile' || !!en.provoked) &&
          Math.hypot(en.x - p.x, en.y - p.y) < 9.5
      );
      if (enemyNear) {
        addFloatText(p.x, p.y, 'Enemies nearby!', '#ef4444');
        setStatusMessage('Cannot make camp while hostile creatures are nearby.');
        return;
      }
    }

    // Prevent accidental supply waste on Quick Rest when already topped off
    const activeComp = p.companions?.find((c) => c.active);
    const compHealthy = !activeComp || activeComp.hp >= activeComp.maxHp * 0.95;
    const alreadyWellRested =
      (p.rest ?? 100) >= 92 &&
      p.hp >= p.maxHp &&
      p.mp >= p.maxMp &&
      p.stamina >= p.maxStamina &&
      compHealthy;
    if (mode === 'quick' && alreadyWellRested) {
      addFloatText(p.x, p.y, 'Already Well-Rested', '#cbd5e1');
      setStatusMessage(
        'You are already well-rested and at full vitals. Use the Rest menu (▴) to pass time to Dawn, Dusk, or Night.'
      );
      return;
    }

    // Location-tiered camp supply requirements
    const survivalLv = p.skills.survival ?? 0;
    const foodItem = findRestFood(p.inventory);
    const kindlingItem = findRestKindling(p.inventory);
    let spentSummary = '';
    let foodRestore = 0;
    let cooldownSec = 35;

    if (nearShelter) {
      cooldownSec = 25;
      if (foodItem) {
        foodRestore = foodItem.restoreFood ?? 18;
        consumeInventoryQty(foodItem.templateId, 1);
        spentSummary = `1 ${foodItem.name}`;
      } else if (p.gold >= TOWN_HEARTH_FEE) {
        p.gold -= TOWN_HEARTH_FEE;
        foodRestore = 18;
        spentSummary = `${TOWN_HEARTH_FEE}g hearth & board`;
      } else {
        addFloatText(p.x, p.y, `Need 1 Food or ${TOWN_HEARTH_FEE}g`, '#fbbf24');
        setStatusMessage(
          `Resting in town or indoors requires 1 Food or ${TOWN_HEARTH_FEE}g for hearth & board. Forage Wild Berries nearby or earn a few coins.`
        );
        return;
      }
    } else if (nearCampfire || nearAnchor) {
      cooldownSec = 35;
      if (!foodItem) {
        addFloatText(p.x, p.y, 'Need 1 Food to rest', '#fbbf24');
        setStatusMessage(
          'Resting beside a campfire, shrine, or waystone requires 1 Food ration. Forage Wild Berries or pack Trail Rations.'
        );
        return;
      }
      foodRestore = foodItem.restoreFood ?? 18;
      consumeInventoryQty(foodItem.templateId, 1);
      spentSummary = `1 ${foodItem.name}`;
    } else {
      cooldownSec = 45;
      const autoForageKindling = survivalLv >= 60;
      const needsKindlingItem = !autoForageKindling;
      if (!foodItem && needsKindlingItem && !kindlingItem) {
        addFloatText(p.x, p.y, 'Need 1 Food + 1 Kindling', '#fbbf24');
        setStatusMessage(
          'Wilderness camping requires 1 Food and 1 Kindling (Timber, Coal, or Lantern Oil) — or rest near a Campfire, Waystone, or Town.'
        );
        return;
      }
      if (!foodItem) {
        addFloatText(p.x, p.y, 'Need 1 Food to camp', '#fbbf24');
        setStatusMessage(
          'Making camp in the wilds requires 1 Food ration. Forage Wild Berries from herb patches or pack provisions.'
        );
        return;
      }
      if (needsKindlingItem && !kindlingItem) {
        addFloatText(p.x, p.y, 'Need Kindling (Timber/Coal)', '#fbbf24');
        setStatusMessage(
          'Rough wilderness camping requires 1 Kindling (Oak/Yew Timber, Coal, or Lantern Oil). Pitch a Campfire Kit, reach a Waystone/Town, or train Survival to 60+.'
        );
        return;
      }
      foodRestore = foodItem.restoreFood ?? 18;
      consumeInventoryQty(foodItem.templateId, 1);
      if (autoForageKindling) {
        spentSummary = `1 ${foodItem.name} (foraged kindling)`;
      } else {
        const spareChance =
          survivalLv >= 30 ? Math.min(40, Math.floor((survivalLv - 20) * 0.5)) / 100 : 0;
        if (spareChance > 0 && Math.random() < spareChance) {
          spentSummary = `1 ${foodItem.name} (spared kindling)`;
        } else if (kindlingItem) {
          consumeInventoryQty(kindlingItem.templateId, 1);
          spentSummary = `1 ${foodItem.name} + 1 ${kindlingItem.name}`;
        }
      }
    }

    // Track meaningful recovery before mutating vitals to prevent Survival XP farming
    const neededMeaningfulRecovery =
      (p.rest ?? 100) < 82 || p.hp < p.maxHp * 0.85 || p.mp < p.maxMp * 0.85;

    const curTod = timeOfDayRef.current;
    let advanceHours = isIndoors || nearSanctuary ? 4 : 3;
    if (mode === 'dawn' || mode === 'dusk' || mode === 'night') {
      const targetTod = mode === 'dawn' ? 0.25 : mode === 'dusk' ? 0.75 : 0.9;
      let deltaTod = targetTod - curTod;
      if (deltaTod <= 0.02) deltaTod += 1;
      advanceHours = Math.max(1, Math.round(deltaTod * 24));
      if (curTod + deltaTod >= 1) dayCountRef.current += 1;
      timeOfDayRef.current = targetTod;
    } else {
      const nextTod = curTod + advanceHours / 24;
      if (nextTod >= 1) dayCountRef.current += Math.floor(nextTod);
      timeOfDayRef.current = nextTod % 1;
    }

    if (respawningNodesRef.current.size > 0) {
      const restPassSec = advanceHours * 12;
      respawningNodesRef.current.forEach((n) => {
        const rate =
          nodeRecoveryRatesRef.current.get(n) ??
          computeNodeDepletionPenalty(n, respawningNodesRef.current).recoveryRate;
        n.respawnTimer = Math.max(0, n.respawnTimer - restPassSec * rate);
        if (n.respawnTimer <= 0) {
          const sameZone = n.biome === zoneId && (n.interiorId ?? null) === currentInteriorRef.current;
          if (sameZone && Math.abs(n.x - p.x) < 0.85 && Math.abs(n.y - p.y) < 0.85) {
            n.respawnTimer = 0.5;
          } else {
            respawningNodesRef.current.delete(n);
            nodeRecoveryRatesRef.current.delete(n);
          }
        }
      });
    }

    // Camp meal restores modest hunger while elapsed hours draw hydration (unless near fresh water)
    const hungerNet = Math.round(foodRestore * 0.65) - Math.min(12, advanceHours * 1.4);
    p.hunger = Math.max(0, Math.min(100, (p.hunger ?? 100) + hungerNet));
    if (p.hunger >= 35) survivalWarnRef.current.hunger = false;

    const byFreshWater = isNearFreshWater(p.x, p.y, zoneId, isIndoors);
    if (!byFreshWater) {
      const hydrationLoss = Math.min(18, Math.round(advanceHours * (nearShelter ? 1.5 : 2.2)));
      p.hydration = Math.max(5, (p.hydration ?? 100) - hydrationLoss);
    }

    if (isIndoors || nearSanctuary) {
      p.rest = 100;
      p.hp = p.maxHp;
      p.mp = p.maxMp;
      p.stamina = p.maxStamina;
      if (p.companions) {
        for (const c of p.companions) c.hp = c.maxHp;
      }
      addFloatText(p.x, p.y, `Well-Rested! (+${advanceHours}h)`, '#a78bfa');
      setStatusMessage(
        isIndoors
          ? `Rested warmly indoors (${spentSummary}). Vitals fully restored.`
          : `Rested beside the sanctuary light (${spentSummary}). Vitals restored.`
      );
    } else {
      p.rest = Math.min(100, (p.rest ?? 100) + 68);
      p.hp = Math.min(p.maxHp, p.hp + Math.round(p.maxHp * 0.45));
      p.mp = Math.min(p.maxMp, p.mp + Math.round(p.maxMp * 0.5));
      p.stamina = p.maxStamina;
      if (p.companions) {
        for (const c of p.companions) {
          c.hp = Math.min(c.maxHp, c.hp + Math.round(c.maxHp * 0.55));
        }
      }
      addFloatText(p.x, p.y, `Made Camp (+${advanceHours}h)`, '#a78bfa');
      setStatusMessage(`Made camp in the wilds (${spentSummary}) and caught some rest.`);
    }

    if (p.rest >= 35) survivalWarnRef.current.rest = false;
    restCooldownRef.current = cooldownSec;
    gainSkill(
      'survival',
      neededMeaningfulRecovery ? (isIndoors || nearSanctuary ? 0.35 : 0.55) : 0.15
    );
    sfx.heal();
    spawnParticles(p.x, p.y, '#a78bfa', 10);
    scheduleAutoSave();
    setHudTick((t) => t + 1);
  }, [
    addFloatText,
    consumeInventoryQty,
    gainSkill,
    isNearFreshWater,
    scheduleAutoSave,
    spawnParticles,
  ]);

  const interactWithFriendlyCreature = useCallback(
    (creature: Enemy) => {
      const p = playerRef.current;
      creature.facing = p.x < creature.x ? 'W' : 'E';
      if ((creature.interactCooldown ?? 0) > 0) {
        addFloatText(creature.x, creature.y - 0.3, `${creature.name} is content`, '#6ee7b7');
        return;
      }
      creature.interactCooldown = 12;
      const mystical =
        creature.kind === 'star_fawn' ||
        creature.kind === 'lantern_wisp' ||
        creature.kind === 'lumimoth' ||
        creature.kind === 'jelly_wisp';
      const creaturePan = calcAudioPan(creature.x, p.x);
      if (mystical) {
        p.mp = Math.min(p.maxMp, p.mp + 14);
        p.hp = Math.min(p.maxHp, p.hp + 8);
        sfx.heal();
        sfx.creatureSound(creature.kind, 'idle', creaturePan, 0.9);
        spawnParticles(creature.x, creature.y, '#67e8f9', 8);
        addFloatText(creature.x, creature.y - 0.35, `Blessed by ${creature.name} (+14 MP)`, '#6ee7b7');
      } else {
        p.stamina = Math.min(p.maxStamina, p.stamina + 18);
        p.hp = Math.min(p.maxHp, p.hp + 5);
        sfx.herb();
        sfx.creatureSound(creature.kind, 'idle', creaturePan, 0.9);
        spawnParticles(creature.x, creature.y, '#34d399', 6);
        addFloatText(creature.x, creature.y - 0.35, `Befriended ${creature.name} (+18 Stam)`, '#6ee7b7');
      }
      setHudTick((t) => t + 1);
    },
    [addFloatText, spawnParticles]
  );

  const digTreasureClue = useCallback(
    (clue: TreasureMapClue) => {
      const p = playerRef.current;
      if (p.isDead) return;
      const dig = rollTreasureDigLoot(clue.tier, clue.zoneId, p.skills.cartography ?? 0);
      p.gold += dig.gold;
      dig.items.forEach((it) => addInventoryItem(it));
      p.treasureClues = (p.treasureClues ?? []).filter((c) => c.id !== clue.id);
      sfx.chest();
      spawnParticles(clue.x, clue.y, '#fbbf24', 18);
      addFloatText(clue.x, clue.y - 0.35, `Unearthed ${clue.title}! (+${dig.gold}g)`, '#fbbf24');
      setStatusMessage(
        `Unearthed ${clue.title}: recovered ${dig.gold}g and ${dig.items.length} treasure items!`
      );
      gainSkill('cartography', 0.75 + clue.tier * 0.25);
      awardFame(15 + clue.tier * 10, clue.x, clue.y - 0.85, false);
      scheduleAutoSave();
      setHudTick((t) => t + 1);
    },
    [addFloatText, addInventoryItem, awardFame, gainSkill, scheduleAutoSave, spawnParticles]
  );

  const interactNearest = useCallback(() => {
    const p = playerRef.current;
    const zoneId = currentZoneRef.current;
    const zone = worldRef.current.zones[zoneId];
    const part = scenePartitionRef.current[zoneId];
    const interiorId = currentInteriorRef.current;
    const activeBuilding = interiorId ? part.buildingsByInterior.get(interiorId) ?? null : null;

    if (p.isDead) {
      const { npc: healerNpc } = findClosestNpcInRange(p.x, p.y, 3.2, zoneId, interiorId, p.facing);
      if (healerNpc && healerNpc.role === 'Healer') {
        resurrectPlayer(healerNpc.name);
        return;
      }
      const { node: nearSanctNode } = findClosestNodeInRange(p.x, p.y, 3.0, zoneId, interiorId, p.facing);
      if (nearSanctNode && (nearSanctNode.kind === 'waystone' || nearSanctNode.kind === 'shrine')) {
        resurrectPlayer(nearSanctNode.name);
        return;
      }
      if (activeBuilding) {
        if (Math.hypot(activeBuilding.exitDoorX - p.x, activeBuilding.exitDoorY - p.y) < 2.5) {
          exitBuilding();
          return;
        }
      } else {
        for (const portal of zone.portals) {
          if (Math.hypot(portal.x - p.x, portal.y - p.y) < 2.8) {
            travelViaPortal(portal);
            return;
          }
        }
        for (const b of zone.buildings) {
          if (Math.hypot(b.doorX - p.x, b.doorY - p.y) < 2.5) {
            enterBuilding(b);
            return;
          }
        }
        if (zoneId === 'valenford' && Math.hypot(p.x - PLAYER_SPAWN.x, p.y - PLAYER_SPAWN.y) < 16) {
          resurrectPlayer('Valenford Sanctuary');
          return;
        }
      }
      addFloatText(p.x, p.y, 'Reach Town, Healer, or Shrine', '#e4e4e7');
      return;
    }

    // 0. Check player corpse in active scene (outdoors or indoors) to reclaim gear
    for (let i = corpsesRef.current.length - 1; i >= 0; i--) {
      const c = corpsesRef.current[i];
      if ((c.zoneId ?? 'valenford') !== zoneId) continue;
      if ((c.interiorId ?? null) !== interiorId) continue;
      if (Math.hypot(c.x - p.x, c.y - p.y) < 2.8) {
        lootCorpse(i);
        return;
      }
    }

    // 1. Check nearby loot (outdoors or indoors)
    for (let i = lootRef.current.length - 1; i >= 0; i--) {
      const bag = lootRef.current[i];
      if ((bag.zoneId ?? 'valenford') !== zoneId) continue;
      if ((bag.interiorId ?? null) !== interiorId) continue;
      if (Math.hypot(bag.x - p.x, bag.y - p.y) < 2.6) {
        p.gold += bag.gold;
        bag.items.forEach((it) => addInventoryItem(it));
        addFloatText(p.x, p.y, `+${bag.gold}g${bag.items.length ? ` +${bag.items.length} items` : ''}`, '#e5b94c');
        sfx.coin();
        lootRef.current.splice(i, 1);
        scheduleAutoSave();
        setHudTick((t) => t + 1);
        return;
      }
    }

    // 1b. Check nearby Charted Treasure X (outdoors)
    if (!activeBuilding && p.treasureClues && p.treasureClues.length > 0) {
      const nearClue = p.treasureClues.find(
        (c) => c.zoneId === zoneId && Math.hypot(c.x - p.x, c.y - p.y) < 2.6
      );
      if (nearClue) {
        digTreasureClue(nearClue);
        return;
      }
    }

    // 2 & 3. Compare facing-weighted score between closest peaceful NPC and closest interactable Node
    const { npc: closestNpc, weightedScore: npcScore } = findClosestNpcInRange(
      p.x,
      p.y,
      3.2,
      zoneId,
      interiorId,
      p.facing
    );
    const { node: closestNode, weightedScore: nodeScore } = findClosestNodeInRange(
      p.x,
      p.y,
      3.0,
      zoneId,
      interiorId,
      p.facing
    );

    if (closestNpc && closestNode) {
      if (nodeScore <= npcScore) {
        if (isResourceNodeKind(closestNode.kind)) {
          holdActionRef.current = { kind: 'gather', nodeId: closestNode.id };
        }
        harvestNode(closestNode);
      } else {
        interactWithNpc(closestNpc);
      }
      return;
    }
    if (closestNpc) {
      interactWithNpc(closestNpc);
      return;
    }
    if (closestNode) {
      if (isResourceNodeKind(closestNode.kind)) {
        holdActionRef.current = { kind: 'gather', nodeId: closestNode.id };
      }
      harvestNode(closestNode);
      return;
    }

    // 4. Check nearby Building Door / Exit Door / Zone Portal
    if (activeBuilding) {
      if (Math.hypot(activeBuilding.exitDoorX - p.x, activeBuilding.exitDoorY - p.y) < 2.5) {
        exitBuilding();
        return;
      }
    } else {
      for (const portal of zone.portals) {
        if (Math.hypot(portal.x - p.x, portal.y - p.y) < 2.8) {
          travelViaPortal(portal);
          return;
        }
      }
      for (const b of zone.buildings) {
        if (Math.hypot(b.doorX - p.x, b.doorY - p.y) < 2.5) {
          enterBuilding(b);
          return;
        }
      }
      // 3b. Check nearby calm Friendly Creature in outdoors
      for (const en of part.outdoorEnemies) {
        if (en.dead || en.provoked || (en.disposition ?? 'hostile') !== 'friendly') continue;
        if (Math.hypot(en.x - p.x, en.y - p.y) < 2.8) {
          interactWithFriendlyCreature(en);
          return;
        }
      }
      if (isNearFreshWater(p.x, p.y, zoneId, false)) {
        useBestDrink();
        return;
      }
    }
  }, [
    addFloatText,
    addInventoryItem,
    digTreasureClue,
    enterBuilding,
    exitBuilding,
    findClosestNodeInRange,
    findClosestNpcInRange,
    harvestNode,
    interactWithFriendlyCreature,
    interactWithNpc,
    isNearFreshWater,
    lootCorpse,
    resurrectPlayer,
    scheduleAutoSave,
    travelViaPortal,
    useBestDrink,
  ]);

  // Keyboard & Global Pointer Release Listeners
  useEffect(() => {
    if (screen !== 'PLAYING') return;
    const onKeyDown = (e: KeyboardEvent) => {
      // Ignore keyboard events when typing into an input/textarea/select
      const target = e.target;
      if (
        target instanceof HTMLInputElement ||
        target instanceof HTMLTextAreaElement ||
        target instanceof HTMLSelectElement
      ) {
        if (e.key === 'Escape') {
          target.blur();
        }
        return;
      }

      const isAnyModalOpen =
        forgeOpen ||
        bankModalOpen ||
        marketState ||
        dialogueState ||
        panelOpen ||
        mapOpen ||
        storyIntroOpen ||
        shrinePromptOpen ||
        exitConfirmOpen ||
        settingsOpen;

      const k = e.key.toLowerCase();

      if (isAnyModalOpen) {
        if (e.repeat) return;
        if (e.key === 'Escape') {
          closeModalWindows();
          return;
        }
        if (k === 'k' && panelOpen === 'skills') {
          closeModalWindows();
          return;
        }
        if (k === 'b' && forgeMode === 'field') {
          closeModalWindows();
          return;
        }
        if (k === 'c' && (panelOpen === 'character' || panelOpen === 'pack')) {
          closeModalWindows();
          return;
        }
        if (k === 'j' && panelOpen === 'quests') {
          closeModalWindows();
          return;
        }
        if (k === 'v' && panelOpen === 'companions') {
          closeModalWindows();
          return;
        }
        if (k === 'g' && panelOpen === 'spells') {
          closeModalWindows();
          return;
        }
        if (k === 'm' && mapOpen) {
          closeModalWindows();
          return;
        }
        if (k === 'o' && settingsOpen) {
          closeModalWindows();
          return;
        }
        return;
      }

      // Do not register browser modifier shortcuts (Ctrl/Cmd/Alt) as stuck movement keys
      if (e.ctrlKey || e.metaKey || e.altKey) {
        return;
      }

      // If a HUD button retained focus, blur it on gameplay key presses so Space/Enter/WASD don't trigger buttons
      if (
        typeof document !== 'undefined' &&
        document.activeElement instanceof HTMLElement &&
        document.activeElement !== canvasRef.current &&
        document.activeElement !== document.body
      ) {
        document.activeElement.blur();
        canvasRef.current?.focus();
      }

      if (k === 'arrowup' || k === 'arrowdown' || k === 'arrowleft' || k === 'arrowright') {
        e.preventDefault();
      }

      keysRef.current.add(k);

      if (k === ' ') {
        e.preventDefault();
        holdActionRef.current = { kind: 'melee' };
        if (!e.repeat) performMeleeAttack(false);
      } else if (k === 'q') {
        holdActionRef.current = { kind: 'power' };
        if (!e.repeat) performMeleeAttack(true);
      } else if (k === 'r') {
        if (!e.repeat) performArcaneBolt();
      } else if (k === 'x') {
        if (!e.repeat) handleCycleActiveSpell();
      } else if (k === 't') {
        if (!e.repeat) performTame();
      } else if (k === 'shift') {
        if (!e.repeat) performDodge();
      } else if (k === 'z') {
        if (!e.repeat) performSwapLoadout();
      } else if (k === 'f') {
        if (!e.repeat) interactNearest();
      } else if (k === 'h') {
        if (!e.repeat) performFish();
      } else if (!e.repeat) {
        if (k === '1') {
          useQuickConsumable('bandage');
        } else if (k === '2') {
          useQuickConsumable('healing_potion');
        } else if (k === '3') {
          useBestFood();
        } else if (k === '4') {
          useBestDrink();
        } else if (k === '5') {
          performRest();
        } else if (k === 'c') {
          setPanelOpen('character');
        } else if (k === 'k') {
          setPanelOpen('skills');
        } else if (k === 'g') {
          setPanelOpen('spells');
        } else if (k === 'b') {
          setForgeMode('field');
        } else if (k === 'j') {
          setJournalSubView('quests');
          setPanelOpen('quests');
        } else if (k === 'v') {
          setPanelOpen('companions');
        } else if (k === 'm') {
          setMapOpen(true);
        } else if (k === 'n') {
          if (playerRef.current.customWaypoint && playerRef.current.customWaypoint.zoneId === currentZoneRef.current) {
            setAutoMarchActive((prev) => {
              const next = !prev;
              if (!next) {
                playerRef.current.targetX = null;
                playerRef.current.targetY = null;
              }
              return next;
            });
          }
        } else if (k === 'o') {
          setSettingsOpen((prev) => !prev);
        } else if (k === '[' || k === ',') {
          rotateCamera(-1);
        } else if (k === ']' || k === '.') {
          rotateCamera(1);
        } else if (k === '-' || k === '_') {
          adjustZoom(-0.15);
        } else if (k === '=' || k === '+') {
          adjustZoom(0.15);
        } else if (k === '0') {
          adjustZoom(1, true);
        }
      }
    };

    const onKeyUp = (e: KeyboardEvent) => {
      const k = e.key.toLowerCase();
      keysRef.current.delete(k);
      if (k === ' ' && holdActionRef.current?.kind === 'melee') {
        holdActionRef.current = null;
      } else if (k === 'q' && holdActionRef.current?.kind === 'power') {
        holdActionRef.current = null;
      } else if (k === 'f' && holdActionRef.current?.kind === 'gather') {
        holdActionRef.current = null;
      }
    };

    const onGlobalPointerEnd = () => {
      holdActionRef.current = null;
    };

    const onWindowBlur = () => {
      clearMovementInputs();
    };

    const onVisibilityChange = () => {
      if (document.hidden) {
        clearMovementInputs();
      }
    };

    window.addEventListener('keydown', onKeyDown);
    window.addEventListener('keyup', onKeyUp);
    window.addEventListener('pointerup', onGlobalPointerEnd);
    window.addEventListener('pointercancel', onGlobalPointerEnd);
    window.addEventListener('blur', onWindowBlur);
    document.addEventListener('visibilitychange', onVisibilityChange);
    return () => {
      window.removeEventListener('keydown', onKeyDown);
      window.removeEventListener('keyup', onKeyUp);
      window.removeEventListener('pointerup', onGlobalPointerEnd);
      window.removeEventListener('pointercancel', onGlobalPointerEnd);
      window.removeEventListener('blur', onWindowBlur);
      document.removeEventListener('visibilitychange', onVisibilityChange);
    };
  }, [
    screen,
    forgeOpen,
    forgeMode,
    bankModalOpen,
    marketState,
    dialogueState,
    panelOpen,
    mapOpen,
    shrinePromptOpen,
    exitConfirmOpen,
    settingsOpen,
    clearMovementInputs,
    closeModalWindows,
    performMeleeAttack,
    performArcaneBolt,
    performTame,
    performFish,
    performDodge,
    performSwapLoadout,
    interactNearest,
    useQuickConsumable,
    useBestFood,
    useBestDrink,
    performRest,
    adjustZoom,
    rotateCamera,
  ]);

  // Main 60FPS Game Loop
  useEffect(() => {
    if (screen !== 'PLAYING') return;
    let raf = 0;
    let lastTime = performance.now();
    let hudAccumulator = 0;
    let minimapAccumulator = 1; // draw immediately on first frame
    let questMarkerAccumulator = 1;
    let otherZoneAccumulator = 0;
    let nodeRateRefreshAccum = 0.5;
    let ambienceAccumulator = 1;
    let lastAmbKey = '';
    let autoSaveAccumulator = 0;
    let lastMmKey = '';
    const zoneLootScratch: GroundLoot[] = [];
    const zoneCorpsesScratch: PlayerCorpse[] = [];
    const questMarkersScratch: Record<string, boolean> = {};
    const renderOptionsScratch = {
      lightingIntensity: settingsRef.current.lightingIntensity,
      shadowOpacity: settingsRef.current.shadowOpacity,
      renderDistance: settingsRef.current.renderDistance,
      enableBloom: settingsRef.current.enableBloom,
      fastLighting: settingsRef.current.fastLighting,
      weather: weatherRef.current,
      nightSight: false,
      lockedEnemyId: lockedEnemyIdRef.current,
      survivalLevel: playerRef.current.skills.survival ?? 0,
    };

    const isWalkableInMap = (wx: number, wy: number, zoneId: BiomeId, interiorId: string | null) => {
      const zone = worldRef.current.zones[zoneId];
      const part = scenePartitionRef.current[zoneId];
      const bldg = interiorId ? part.buildingsByInterior.get(interiorId) ?? null : null;
      const targetMap = bldg ? bldg.interiorMap : zone.map;
      const tx = Math.floor(wx + 0.5);
      const ty = Math.floor(wy + 0.5);
      if (tx < 0 || ty < 0 || tx >= targetMap.width || ty >= targetMap.height) return false;
      const tile = targetMap.tiles[ty][tx];
      if (tile === 'wall' || tile === 'water') return false;
      if (!bldg) {
        for (const b of zone.buildings) {
          if (Math.abs(wx - b.overworldX) <= 1.46 && Math.abs(wy - b.overworldY) <= 1.46) {
            return false;
          }
        }
      }
      const nodeGrid = bldg
        ? blockedNodeGridsRef.current.interiors.get(bldg.interiorId)
        : blockedNodeGridsRef.current.byZone[zoneId];
      if (nodeGrid) {
        for (let ny = ty - 1; ny <= ty + 1; ny++) {
          for (let nx = tx - 1; nx <= tx + 1; nx++) {
            const n = nodeGrid.get((ny << 10) | nx);
            if (n && n.respawnTimer <= 0 && Math.abs(n.x - wx) < 0.65 && Math.abs(n.y - wy) < 0.65) {
              return false;
            }
          }
        }
      }
      return true;
    };

    const loop = (now: number) => {
      const dt = Math.max(0.001, Math.min(0.04, (now - lastTime) / 1000));
      lastTime = now;
      const timeSec = now / 1000;

      const paused = pausedRef.current;

      const p = playerRef.current;
      let activeZoneId = currentZoneRef.current;
      let zone = worldRef.current.zones[activeZoneId];
      let activeInteriorId = currentInteriorRef.current;
      let activeBuilding = activeInteriorId
        ? scenePartitionRef.current[activeZoneId].buildingsByInterior.get(activeInteriorId) ?? null
        : null;

      const dayPhaseNow = getDayPhaseInfo(timeOfDayRef.current).phase;
      const isDarkHours = dayPhaseNow === 'Night' || dayPhaseNow === 'Dusk';
      let buffMods = getEffectiveBuffModifiers(p.activeBuffs, isDarkHours);

      if (!paused) {
        if (!debugFreezeTimeRef.current) {
          const nextTod = timeOfDayRef.current + dt / DAY_CYCLE_SECONDS;
          if (nextTod >= 1) {
            dayCountRef.current += Math.floor(nextTod);
          }
          timeOfDayRef.current = nextTod % 1;
        }
        doorGraceTimerRef.current = Math.max(0, doorGraceTimerRef.current - dt);
        if (restCooldownRef.current > 0) {
          restCooldownRef.current = Math.max(0, restCooldownRef.current - dt);
        }

        // Timed Alchemy & Cooking Buff countdown
        if (p.activeBuffs && p.activeBuffs.length > 0) {
          let anyExpired = false;
          for (let i = p.activeBuffs.length - 1; i >= 0; i--) {
            p.activeBuffs[i].remainingSec -= dt;
            if (p.activeBuffs[i].remainingSec <= 0) {
              anyExpired = true;
              p.activeBuffs.splice(i, 1);
            }
          }
          if (anyExpired) {
            buffMods = getEffectiveBuffModifiers(p.activeBuffs, isDarkHours);
            p.maxHp =
              100 +
              Math.floor((p.skills.swordsmanship + p.skills.parrying) * 0.8) +
              buffMods.maxHpBonus;
            p.hp = Math.min(p.hp, p.maxHp);
            syncEncumbranceStatus(false);
          }
        }

        // Dynamic Weather Cycle & Mild Biome Hazards
        weatherTimerRef.current -= dt;
        if (weatherTimerRef.current <= 0) {
          const nextW = rollNextWeather(activeZoneId, weatherRef.current);
          weatherRef.current = nextW;
          weatherTimerRef.current = 85 + Math.random() * 55;
          if (!activeBuilding) {
            const wMeta = BIOME_WEATHER_META[nextW];
            setStatusMessage(
              `Weather in ${BIOME_META[activeZoneId].name}: ${wMeta.label} — ${wMeta.hint}`
            );
            setHudTick((t) => t + 1);
          }
        }

        const packWeightNow = getInventoryWeight(p.inventory);
        const maxCarryNow = getPlayerMaxCarryWeight(p);
        const encNow = getEncumbranceInfo(packWeightNow, maxCarryNow, p.skills.athletics ?? 0);

        // Survival needs drain calibrated to extended 40-minute in-game days + Survival skill mitigation
        if (!p.isDead) {
          const dayFrac = dt / DAY_CYCLE_SECONDS;
          const survDecayMult = 1 - Math.min(0.4, (p.skills.survival ?? 0) * 0.004);
          const isNightOutdoors =
            !activeBuilding && getDayPhaseInfo(timeOfDayRef.current).phase === 'Night';
          const curWeather = activeBuilding ? 'clear' : weatherRef.current;
          const hasWinterWarmth = !!(p.equipment.cloak || p.equipment.chest) || buffMods.frostImmune;
          const heatwaveWaterMult = curWeather === 'heatwave' && !buffMods.fireImmune ? 1.45 : 1.0;

          if ((curWeather === 'blizzard' && !hasWinterWarmth) || (curWeather === 'heatwave' && !buffMods.fireImmune)) {
            weatherHazardAccumRef.current += dt;
            if (curWeather === 'blizzard' && !hasWinterWarmth) {
              p.stamina = Math.max(0, p.stamina - dt * 1.25);
            }
            if (weatherHazardAccumRef.current >= 12) {
              weatherHazardAccumRef.current = 0;
              gainSkill('survival', 0.35);
            }
          } else {
            weatherHazardAccumRef.current = 0;
          }

          const hungerDrain = dayFrac * 66.7 * encNow.exertionMult * survDecayMult; // ~1.5 in-game days
          const hydrationDrain =
            dayFrac * 80.0 * (activeZoneId === 'caldera' ? 1.2 : 1.0) * heatwaveWaterMult * encNow.exertionMult * survDecayMult;
          const restDrain = dayFrac * 50.0 * (isNightOutdoors ? 1.2 : 1.0) * survDecayMult; // ~2.0 in-game days

          p.hunger = Math.max(0, (p.hunger ?? 100) - hungerDrain);
          p.hydration = Math.max(0, (p.hydration ?? 100) - hydrationDrain);
          p.rest = Math.max(0, (p.rest ?? 100) - restDrain);

          if (p.hunger < 25 && !survivalWarnRef.current.hunger) {
            survivalWarnRef.current.hunger = true;
            addFloatText(p.x, p.y - 0.3, 'Getting Hungry', '#fb923c');
            setStatusMessage('You are growing hungry. Eat rations or forage Wild Berries ([3]).');
          }
          if (p.hydration < 25 && !survivalWarnRef.current.hydration) {
            survivalWarnRef.current.hydration = true;
            addFloatText(p.x, p.y - 0.3, 'Growing Thirsty', '#38bdf8');
            setStatusMessage('You are growing thirsty. Drink from a Waterskin or brook ([4]).');
          }
          if (p.rest < 25 && !survivalWarnRef.current.rest) {
            survivalWarnRef.current.rest = true;
            addFloatText(p.x, p.y - 0.3, 'Fatigue Setting In', '#a78bfa');
            setStatusMessage('You need rest soon. Make camp or rest indoors ([5]).');
          }
        }

        // 1. Player Movement (Screen-aligned WASD / Thumbstick rotated by cameraRot OR Click-to-move)
        let moveX = 0;
        let moveY = 0;
        let screenIsoX = 0;
        let screenIsoY = 0;
        const keys = keysRef.current;
        if (keys.has('w') || keys.has('arrowup')) {
          screenIsoX -= 1;
          screenIsoY -= 1;
        }
        if (keys.has('s') || keys.has('arrowdown')) {
          screenIsoX += 1;
          screenIsoY += 1;
        }
        if (keys.has('a') || keys.has('arrowleft')) {
          screenIsoX -= 1;
          screenIsoY += 1;
        }
        if (keys.has('d') || keys.has('arrowright')) {
          screenIsoX += 1;
          screenIsoY -= 1;
        }
        if (joystickRef.current.active) {
          const sx = joystickRef.current.x;
          const sy = joystickRef.current.y;
          if (Math.hypot(sx, sy) > 0.12) {
            screenIsoX += sx + sy;
            screenIsoY += -sx + sy;
          }
        }
        if (screenIsoX !== 0 || screenIsoY !== 0) {
          const [unrotX, unrotY] = unrotateGrid(screenIsoX, screenIsoY, cameraRotRef.current);
          moveX = unrotX;
          moveY = unrotY;
        }

        p.blocking = keys.has('e') || touchBlockingRef.current;

        if (moveX !== 0 || moveY !== 0) {
          p.targetX = null;
          p.targetY = null;
          pendingBuildingEnterRef.current = null;
          pendingZonePortalRef.current = null;
          pendingNpcTalkRef.current = null;
          pendingNodeHarvestRef.current = null;
        } else if (p.targetX !== null && p.targetY !== null) {
          const dx = p.targetX - p.x;
          const dy = p.targetY - p.y;
          const dist = Math.hypot(dx, dy);
          if (dist < 0.18) {
            p.targetX = null;
            p.targetY = null;
          } else {
            moveX = dx / dist;
            moveY = dy / dist;
          }
        }

        const wellKept = !p.isDead && p.hunger >= 60 && p.hydration >= 60 && p.rest >= 60;
        const survivalSpeedMult = wellKept ? 1.08 : p.rest <= 12 && !p.isDead ? 0.86 : 1.0;
        let equipMoveMod = 1.0;
        for (const [slotKey, eqItem] of Object.entries(p.equipment)) {
          if (slotKey !== 'weapon' && eqItem?.speedMod) {
            equipMoveMod *= eqItem.speedMod;
          }
        }
        equipMoveMod = Math.max(0.8, Math.min(1.25, equipMoveMod));
        const isMovingInput = moveX !== 0 || moveY !== 0;
        const exhaustedHeavySlow =
          !p.isDead && encNow.moveStamDrainPerSec > 0 && p.stamina <= 0 && isMovingInput ? 0.85 : 1.0;
        const weatherStormSlow =
          !p.isDead && !activeBuilding && weatherRef.current === 'storm' && !p.equipment.cloak
            ? 0.94
            : 1.0;
        const speedMult =
          (p.dodgeTimer > 0
            ? 2.4 * Math.max(0.6, encNow.dodgeSpeedMult)
            : p.blocking
            ? 0.55
            : 1) *
          equipMoveMod *
          survivalSpeedMult *
          (!p.isDead ? encNow.moveMult * buffMods.speedMult * weatherStormSlow : 1.0) *
          exhaustedHeavySlow;
        const speed = 4.6 * speedMult;

        if (moveX !== 0 || moveY !== 0) {
          const len = Math.hypot(moveX, moveY) || 1;
          const nx = (moveX / len) * speed * dt;
          const ny = (moveY / len) * speed * dt;
          const currentlyWalkable = isWalkableInMap(p.x, p.y, activeZoneId, activeInteriorId);

          const canMoveStep = (candX: number, candY: number) => {
            if (isWalkableInMap(candX, candY, activeZoneId, activeInteriorId)) return true;
            if (currentlyWalkable) return false;
            // If currently overlapping an obstacle (e.g., building/node edge), allow stepping if it moves onto valid terrain and away from nearest blocker
            const part = scenePartitionRef.current[activeZoneId];
            const bldg = activeInteriorId ? part.buildingsByInterior.get(activeInteriorId) ?? null : null;
            const targetMap = bldg ? bldg.interiorMap : zone.map;
            const tx = Math.floor(candX + 0.5);
            const ty = Math.floor(candY + 0.5);
            if (tx < 0 || ty < 0 || tx >= targetMap.width || ty >= targetMap.height) return false;
            const tile = targetMap.tiles[ty][tx];
            if (tile === 'wall' || tile === 'water') return false;
            let curPen = 0;
            let nextPen = 0;
            if (!bldg) {
              for (const b of zone.buildings) {
                const cd = Math.hypot(p.x - b.overworldX, p.y - b.overworldY);
                if (cd < 2.2) curPen += Math.max(0, 1.5 - cd);
                const nd = Math.hypot(candX - b.overworldX, candY - b.overworldY);
                if (nd < 2.2) nextPen += Math.max(0, 1.5 - nd);
              }
            }
            const nodeGrid = bldg
              ? blockedNodeGridsRef.current.interiors.get(bldg.interiorId)
              : blockedNodeGridsRef.current.byZone[activeZoneId];
            if (nodeGrid) {
              for (let gy = ty - 1; gy <= ty + 1; gy++) {
                for (let gx = tx - 1; gx <= tx + 1; gx++) {
                  const n = nodeGrid.get((gy << 10) | gx);
                  if (n && n.respawnTimer <= 0) {
                    const cd = Math.hypot(p.x - n.x, p.y - n.y);
                    if (cd < 1.0) curPen += Math.max(0, 0.9 - cd);
                    const nd = Math.hypot(candX - n.x, candY - n.y);
                    if (nd < 1.0) nextPen += Math.max(0, 0.9 - nd);
                  }
                }
              }
            }
            return nextPen < curPen;
          };

          const prevX = p.x;
          const prevY = p.y;
          if (canMoveStep(p.x + nx, p.y)) p.x += nx;
          if (canMoveStep(p.x, p.y + ny)) p.y += ny;
          const movedDist = Math.hypot(p.x - prevX, p.y - prevY);
          if (movedDist > 0.0005 || p.dodgeTimer > 0) {
            p.walkCycle += dt * (p.dodgeTimer > 0 ? 14 : 9.5 * (!p.isDead ? Math.max(0.55, encNow.moveMult) : 1));
            p.moveBlend = Math.min(1, (p.moveBlend ?? 0) + dt * 10);
            if (!p.isDead && p.dodgeTimer <= 0 && encNow.moveStamDrainPerSec > 0 && movedDist > 0.0005) {
              p.stamina = Math.max(0, p.stamina - encNow.moveStamDrainPerSec * dt);
            }
            if (!p.isDead && movedDist > 0.0005) {
              const encMult =
                encNow.tier === 'overburdened'
                  ? 2.2
                  : encNow.tier === 'encumbered'
                  ? 1.55
                  : encNow.tier === 'burdened'
                  ? 1.2
                  : 0.65;
              athleticsWalkAccumRef.current += movedDist * encMult;
              if (athleticsWalkAccumRef.current >= 22) {
                athleticsWalkAccumRef.current %= 22;
                gainSkill('athletics', 0.28);
              }
            }
          } else {
            p.moveBlend = Math.max(0, (p.moveBlend ?? 0) - dt * 8);
          }

          // Surface footstep SFX (silent when floating as spirit)
          if (!p.isDead) {
            stepTimerRef.current -= dt;
            if (stepTimerRef.current <= 0) {
              stepTimerRef.current = p.dodgeTimer > 0 ? 0.16 : 0.32;
              const curMap = activeBuilding ? activeBuilding.interiorMap : zone.map;
              const stx = Math.max(0, Math.min(curMap.width - 1, Math.floor(p.x)));
              const sty = Math.max(0, Math.min(curMap.height - 1, Math.floor(p.y)));
              const tile = curMap.tiles[sty][stx];
              const surface =
                tile === 'bridge' || tile === 'wood_floor'
                  ? 'wood'
                  : tile === 'cobble' || tile === 'stone' || tile === 'forge_floor' || tile === 'ruins_floor'
                  ? 'stone'
                  : tile === 'sand'
                  ? 'sand'
                  : 'grass';
              sfx.step(surface);
            }
          }

          // Update facing
          if (moveX < -0.2) p.facing = 'W';
          else if (moveX > 0.2) p.facing = 'E';
          else if (moveY < -0.2) p.facing = 'N';
          else p.facing = 'S';

          // Update Fog-of-War, Passive Cartography XP, Secret Sense, & Landmark Discovery while outdoors
          if (!activeBuilding) {
            const cartographyLv = p.skills.cartography ?? 0;
            const fogDx = p.x - lastFogRevealPosRef.current.x;
            const fogDy = p.y - lastFogRevealPosRef.current.y;
            if (fogDx * fogDx + fogDy * fogDy >= 0.20) {
              lastFogRevealPosRef.current.x = p.x;
              lastFogRevealPosRef.current.y = p.y;
              const revRadius = getCartographyRevealRadius(cartographyLv);
              const newlyRevealed = revealAround(p.x, p.y, revRadius, activeZoneId);
              if (newlyRevealed > 0) {
                fogTileXpAccumRef.current += newlyRevealed;
                if (fogTileXpAccumRef.current >= 40) {
                  const batches = Math.floor(fogTileXpAccumRef.current / 40);
                  fogTileXpAccumRef.current %= 40;
                  gainSkill('cartography', Math.min(0.2, batches * 0.05));
                }
                if (!p.isDead && activeZoneId !== 'valenford') {
                  cartographyEventAccumRef.current += newlyRevealed;
                  if (cartographyEventAccumRef.current >= 32) {
                    cartographyEventAccumRef.current %= 32;
                    const find = rollExplorationEventDrop(
                      activeZoneId,
                      cartographyLv,
                      getDayPhaseInfo(timeOfDayRef.current).phase
                    );
                    if (find) {
                      if (find.gold > 0) p.gold += find.gold;
                      for (const it of find.items) addInventoryItem(it);
                      sfx.coin();
                      addFloatText(
                        p.x,
                        p.y - 0.7,
                        `Survey Find: ${find.label}${find.gold > 0 ? ` (+${find.gold}g)` : ''}`,
                        find.color
                      );
                      setStatusMessage(
                        `Cartography survey uncovered ${find.label}${find.gold > 0 ? ` and ${find.gold}g` : ''}!`
                      );
                      gainSkill('cartography', 0.25);
                      scheduleAutoSave();
                    }
                  }
                }
              }
            }

            // Passive Secret Sense near hidden shrines/vaults (range scales with Cartography)
            const senseRange = getCartographySecretSenseRange(cartographyLv);
            for (const lm of zone.landmarks) {
              const dLm = Math.hypot(lm.x - p.x, lm.y - p.y);
              if (lm.isSecret && !lm.discovered && dLm <= senseRange && !sensedSecretsRef.current.has(lm.id)) {
                sensedSecretsRef.current.add(lm.id);
                addFloatText(p.x, p.y - 0.65, 'Hidden Site Sensed Nearby...', '#38bdf8');
                setStatusMessage(
                  'Your Cartography instinct senses a sealed shrine or secret passage nearby...'
                );
              }
              if (!lm.discovered && dLm <= lm.radius) {
                lm.discovered = true;
                const lmGold = lm.isSecret ? 55 : 25;
                p.gold += lmGold;
                sfx.landmark();
                addFloatText(
                  p.x,
                  p.y - 0.5,
                  `${lm.isSecret ? 'Secret Uncovered' : 'Discovered'}: ${lm.name} (+${lmGold}g)`,
                  lm.isSecret ? '#38bdf8' : '#e5b94c'
                );
                setStatusMessage(
                  `${lm.isSecret ? 'Secret Area Found' : 'Charted Landmark'}: ${lm.name} (+${lmGold}g & Cartography XP)`
                );
                awardFame(lm.isSecret ? 30 : 15, p.x, p.y - 0.85, false);
                gainSkill('cartography', lm.isSecret ? 0.85 : 0.4);
                if (lm.interiorId) {
                  const linkedBldg = zone.buildings.find((b) => b.interiorId === lm.interiorId);
                  if (linkedBldg && !linkedBldg.discovered) {
                    linkedBldg.discovered = true;
                    if (!p.discoveredStructures) p.discoveredStructures = [];
                    if (!p.discoveredStructures.includes(linkedBldg.id)) {
                      p.discoveredStructures.push(linkedBldg.id);
                    }
                  }
                }
                if (lm.id === 'lm_shrine' || lm.id === 'lm_hollowroot') {
                  unlockChronicle('chronicle_blight', true);
                } else if (lm.id === 'lm_stockade') {
                  unlockChronicle('chronicle_ironcrag', true);
                } else if (lm.id === 'lm_caldera' || lm.id === 'lm_obsidian_crater') {
                  unlockChronicle('chronicle_caldera', true);
                } else if (
                  lm.id === 'lm_citadel' ||
                  lm.id === 'lm_barrows' ||
                  lm.id === 'lm_pale_catacombs'
                ) {
                  unlockChronicle('chronicle_malakor', true);
                }
                scheduleAutoSave();
              }
            }
          }
        } else {
          p.moveBlend = Math.max(0, (p.moveBlend ?? 0) - dt * 8);
        }

        // B3: Auto-March toward custom Atlas waypoint pin when active
        if (!p.isDead && autoMarchActiveRef.current && p.customWaypoint) {
          if (activeBuilding || p.customWaypoint.zoneId !== activeZoneId) {
            setAutoMarchActive(false);
          } else {
            const distWp = Math.hypot(p.customWaypoint.x - p.x, p.customWaypoint.y - p.y);
            if (distWp <= 1.8) {
              p.targetX = null;
              p.targetY = null;
              setAutoMarchActive(false);
              addFloatText(p.x, p.y - 0.35, 'Arrived at Waypoint!', '#22d3ee');
              setStatusMessage('Reached your pinned Atlas waypoint.');
            } else {
              p.targetX = p.customWaypoint.x;
              p.targetY = p.customWaypoint.y;
            }
          }
        }

        // Auto-talk / auto-harvest on arrival from canvas click
        if (!p.isDead && pendingNpcTalkRef.current) {
          const targetNpc = zone.npcs.find(
            (n) =>
              n.id === pendingNpcTalkRef.current &&
              !n.dead &&
              !n.provoked &&
              (n.interiorId ?? null) === activeInteriorId
          );
          if (!targetNpc) {
            pendingNpcTalkRef.current = null;
          } else if (Math.hypot(p.x - targetNpc.x, p.y - targetNpc.y) <= 2.95) {
            pendingNpcTalkRef.current = null;
            p.targetX = null;
            p.targetY = null;
            targetNpc.pauseTimer = 999;
            targetNpc.facing = p.x < targetNpc.x ? 'W' : 'E';
            markNpcMet(targetNpc.id);
            setDialogueState({ npc: targetNpc, nodeId: 'root' });
          }
        }
        if (!p.isDead && pendingNodeHarvestRef.current) {
          const targetNode = zone.nodes.find(
            (n) =>
              n.id === pendingNodeHarvestRef.current &&
              n.respawnTimer <= 0 &&
              (n.interiorId ?? null) === activeInteriorId
          );
          if (!targetNode) {
            pendingNodeHarvestRef.current = null;
          } else if (Math.hypot(p.x - targetNode.x, p.y - targetNode.y) <= 2.75) {
            pendingNodeHarvestRef.current = null;
            p.targetX = null;
            p.targetY = null;
            harvestNode(targetNode);
          }
        }

        // Building & Biome Path Portal auto-enter / auto-exit transitions
        if (activeBuilding) {
          if (
            doorGraceTimerRef.current <= 0 &&
            Math.hypot(p.x - activeBuilding.exitDoorX, p.y - activeBuilding.exitDoorY) < 0.78
          ) {
            exitBuilding();
            activeInteriorId = null;
            activeBuilding = null;
          }
        } else {
          if (pendingBuildingEnterRef.current) {
            const targetB = zone.buildings.find((b) => b.id === pendingBuildingEnterRef.current);
            if (targetB && Math.hypot(p.x - targetB.doorX, p.y - targetB.doorY) < 1.15) {
              enterBuilding(targetB);
              activeInteriorId = targetB.interiorId;
              activeBuilding = targetB;
            }
          }
          if (!activeBuilding && pendingZonePortalRef.current) {
            const targetP = zone.portals.find((pt) => pt.id === pendingZonePortalRef.current);
            if (targetP && Math.hypot(p.x - targetP.x, p.y - targetP.y) < 1.85) {
              travelViaPortal(targetP);
              activeZoneId = targetP.toZone;
              zone = worldRef.current.zones[activeZoneId];
            }
          }
          if (!activeBuilding && doorGraceTimerRef.current <= 0) {
            let transitionedZone = false;
            for (const portal of zone.portals) {
              const nearCenter = Math.hypot(p.x - portal.x, p.y - portal.y) < 1.65;
              const crossedEdge =
                (portal.direction === 'N' && p.y <= portal.y + 0.4 && Math.abs(p.x - portal.x) <= 2.4) ||
                (portal.direction === 'S' && p.y >= portal.y - 0.4 && Math.abs(p.x - portal.x) <= 2.4) ||
                (portal.direction === 'W' && p.x <= portal.x + 0.4 && Math.abs(p.y - portal.y) <= 2.4) ||
                (portal.direction === 'E' && p.x >= portal.x - 0.4 && Math.abs(p.y - portal.y) <= 2.4);
              if (nearCenter || crossedEdge) {
                travelViaPortal(portal);
                activeZoneId = portal.toZone;
                zone = worldRef.current.zones[activeZoneId];
                transitionedZone = true;
                break;
              }
            }
            if (!transitionedZone) {
              for (const b of zone.buildings) {
                if (Math.hypot(p.x - b.doorX, p.y - b.doorY) < 0.68) {
                  enterBuilding(b);
                  activeInteriorId = b.interiorId;
                  activeBuilding = b;
                  break;
                }
              }
            }
          }
        }

        // Regen & Timers
        p.attackTimer = Math.max(0, p.attackTimer - dt);
        p.attackCooldown = Math.max(0, p.attackCooldown - dt);
        p.dodgeTimer = Math.max(0, p.dodgeTimer - dt);
        p.dodgeCooldown = Math.max(0, p.dodgeCooldown - dt);
        p.invulnTimer = Math.max(0, p.invulnTimer - dt);
        p.hitFlash = Math.max(0, p.hitFlash - dt);

        // Execute 150ms buffered input or continuous hold-to-gather / hold-to-strike as soon as swing cooldown clears
        if (!p.isDead && p.attackCooldown <= 0 && p.dodgeTimer <= 0) {
          const buf = bufferedActionRef.current;
          if (buf) {
            bufferedActionRef.current = null;
            if (now <= buf.expiresAt) {
              if (buf.kind === 'melee') {
                performMeleeAttack(false);
              } else if (buf.kind === 'power') {
                performMeleeAttack(true);
              } else if (buf.kind === 'cast') {
                performArcaneBolt();
              } else if (buf.kind === 'gather') {
                const targetN =
                  (buf.nodeId
                    ? scenePartitionRef.current[activeZoneId].outdoorNodes.find(
                        (n) => n.id === buf.nodeId && n.respawnTimer <= 0
                      ) ??
                      (activeInteriorId
                        ? (scenePartitionRef.current[activeZoneId].interiorNodes.get(activeInteriorId) ?? []).find(
                            (n) => n.id === buf.nodeId && n.respawnTimer <= 0
                          )
                        : undefined)
                    : undefined) ??
                  findClosestNodeInRange(p.x, p.y, 3.0, activeZoneId, activeInteriorId, p.facing, true).node;
                if (targetN && Math.hypot(targetN.x - p.x, targetN.y - p.y) <= 3.0) {
                  harvestNode(targetN);
                }
              }
            }
          }

          const held = holdActionRef.current;
          if (held && p.attackCooldown <= 0) {
            if (held.kind === 'melee') {
              if (held.enemyId) {
                const partHold = scenePartitionRef.current[activeZoneId];
                const holdList = activeInteriorId
                  ? partHold.interiorEnemies.get(activeInteriorId) ?? []
                  : partHold.outdoorEnemies;
                const heldEn = holdList.find((e) => e.id === held.enemyId && !e.dead);
                if (!heldEn) {
                  holdActionRef.current = null;
                } else {
                  const dEn = Math.hypot(heldEn.x - p.x, heldEn.y - p.y);
                  const bowReach = p.equipment.weapon?.visuals?.archetype === 'bow' ? 10.5 : 2.3;
                  if (dEn <= bowReach) {
                    p.targetX = null;
                    p.targetY = null;
                    performMeleeAttack(false);
                  } else if (dEn <= 11.5) {
                    p.targetX = heldEn.x;
                    p.targetY = heldEn.y;
                  }
                }
              } else {
                performMeleeAttack(false);
              }
            } else if (held.kind === 'power') {
              if (p.stamina >= Math.round(25 * encNow.stamCostMult)) {
                performMeleeAttack(true);
              }
            } else if (held.kind === 'gather') {
              const { node: nearResNode } = findClosestNodeInRange(
                p.x,
                p.y,
                3.0,
                activeZoneId,
                activeInteriorId,
                p.facing,
                true
              );
              const heldNode =
                held.nodeId && nearResNode?.id === held.nodeId
                  ? nearResNode
                  : nearResNode;
              if (heldNode && heldNode.respawnTimer <= 0) {
                held.nodeId = heldNode.id;
                harvestNode(heldNode);
              } else if (!pendingNodeHarvestRef.current) {
                holdActionRef.current = null;
              }
            }
          }
        }
        const stamSurvivalMult = wellKept
          ? 1.2
          : p.hunger <= 12 || p.hydration <= 12 || p.rest <= 12
          ? 0.65
          : 1.0;
        const mpSurvivalMult = wellKept ? 1.2 : p.hydration <= 12 ? 0.65 : 1.0;
        p.stamina = Math.min(
          p.maxStamina,
          p.stamina + dt * (p.blocking ? 4 : 15) * stamSurvivalMult * encNow.stamRegenMult * buffMods.stamRegenMult
        );
        const activeCompBonus = getCompanionPlayerBonuses(p.companions?.find((c) => c.active));
        if (!p.isDead) {
          if (activeCompBonus.hpRegenBonus > 0 && p.hp < p.maxHp) {
            p.hp = Math.min(p.maxHp, p.hp + dt * activeCompBonus.hpRegenBonus);
          }
          p.mp = Math.min(
            p.maxMp,
            p.mp +
              dt *
                (2.2 + p.skills.magery * 0.04 + activeCompBonus.mpRegenBonus) *
                mpSurvivalMult *
                buffMods.mpRegenMult
          );
        }

        const totalArmor =
          Object.values(p.equipment).reduce(
            (sum, it) => sum + Math.round((it?.armor ?? 0) * getItemEffectiveMultiplier(it)),
            0
          ) +
          activeCompBonus.armorBonus +
          buffMods.armorBonus +
          Math.floor(p.skills.parrying * 0.1);

        // NPC Respawn, Combat (when provoked), Peaceful Patrol, & Living Ambient Barks
        const currentDayPhase = getDayPhaseInfo(timeOfDayRef.current).phase;
        for (const npc of zone.npcs) {
          ensureNpcCombatStats(npc);
          if (npc.dead) {
            npc.respawnTimer = (npc.respawnTimer ?? 0) - dt;
            if ((npc.respawnTimer ?? 0) <= 0) {
              npc.dead = false;
              npc.hp = npc.maxHp;
              npc.x = npc.homeX ?? npc.x;
              npc.y = npc.homeY ?? npc.y;
              npc.provoked = false;
              npc.aiState = 'idle';
              npc.windupTimer = 0;
              npc.attackCooldown = 0.5;
              npc.hitFlash = 0;
            }
            continue;
          }

          if ((npc.interiorId ?? null) !== activeInteriorId) continue;

          npc.hitFlash = Math.max(0, (npc.hitFlash ?? 0) - dt);
          npc.attackCooldown = Math.max(0, (npc.attackCooldown ?? 0) - dt);
          const dist = Math.hypot(p.x - npc.x, p.y - npc.y);

          if (npc.provoked) {
            if (p.isDead || (!activeBuilding && dist > 18)) {
              npc.provoked = false;
              npc.aiState = 'idle';
              continue;
            }
            const npcDmg = npc.damage ?? 12;
            const npcSpeed = npc.speed ?? 2.4;
            const npcRange = npc.attackRange ?? 1.5;
            const isRangedNpc =
              npc.role === 'Ranger' ||
              npc.role === 'Scout' ||
              npc.role === 'Alchemist' ||
              npc.role === 'Scholar' ||
              npc.role === 'Healer';

            if (npc.aiState === 'windup') {
              npc.windupTimer = (npc.windupTimer ?? 0) - dt;
              if ((npc.windupTimer ?? 0) <= 0) {
                sfx.humanVoice(
                  getNpcVoiceProfile(npc),
                  'attack',
                  calcAudioPan(npc.x, p.x),
                  0.92,
                  getNpcPitchBias(npc)
                );
                if (isRangedNpc) {
                  const dx = (p.x - npc.x) / (dist || 1);
                  const dy = (p.y - npc.y) / (dist || 1);
                  const boltCol =
                    npc.role === 'Alchemist'
                      ? '#a855f7'
                      : npc.role === 'Scholar'
                      ? '#818cf8'
                      : npc.role === 'Healer'
                      ? '#34d399'
                      : '#f59e0b';
                  projectilesRef.current.push({
                    id: `nproj_${Date.now()}_${Math.random()}`,
                    x: npc.x,
                    y: npc.y,
                    vx: dx * 7.2,
                    vy: dy * 7.2,
                    damage: npcDmg,
                    fromPlayer: false,
                    color: boltCol,
                    radius: 4,
                    ttl: 1.5,
                  });
                } else if (dist <= npcRange + 0.5 && p.invulnTimer <= 0) {
                  let incoming = Math.max(2, npcDmg - Math.floor(totalArmor * 0.35));
                  if (p.blocking) {
                    const preBlock = incoming;
                    const blockReduction = Math.min(0.8, 0.45 + p.skills.parrying * 0.004);
                    incoming = Math.max(1, Math.round(incoming * (1 - blockReduction)));
                    sfx.parry();
                    addFloatText(p.x, p.y, `Parried (-${incoming})`, '#60a5fa');
                    gainSkill('parrying', 0.45 + Math.min(0.65, (preBlock - incoming) / 20));
                  } else {
                    sfx.hurt();
                    addFloatText(p.x, p.y, `-${incoming}`, '#ef4444');
                    p.hitFlash = 0.16;
                  }
                  p.hp -= incoming;
                  if (p.hp <= 0) triggerPlayerDeath();
                }
                npc.aiState = 'recover';
                npc.attackCooldown = 1.25;
              }
            } else {
              npc.facing = p.x < npc.x ? 'W' : 'E';
              if (dist <= npcRange && (npc.attackCooldown ?? 0) <= 0) {
                npc.aiState = 'windup';
                npc.windupTimer = 0.4;
              } else if (dist > npcRange * 0.85) {
                npc.aiState = 'chase';
                const dx = ((p.x - npc.x) / (dist || 1)) * npcSpeed * dt;
                const dy = ((p.y - npc.y) / (dist || 1)) * npcSpeed * dt;
                if (isWalkableInMap(npc.x + dx, npc.y, activeZoneId, activeInteriorId)) npc.x += dx;
                if (isWalkableInMap(npc.x, npc.y + dy, activeZoneId, activeInteriorId)) npc.y += dy;
                npc.walkCycle = (npc.walkCycle ?? 0) + dt * 8;
              }
            }
            continue;
          }

          // Peaceful patrol with natural stops, collision safety, and player awareness
          if (npc.patrolRadius && npc.homeX !== undefined && npc.homeY !== undefined) {
            if (npc.pauseTimer && npc.pauseTimer > 0) {
              npc.pauseTimer = Math.max(0, npc.pauseTimer - dt);
              if (!p.isDead && dist < 3.4) {
                npc.facing = p.x < npc.x ? 'W' : 'E';
              }
            } else {
              if (npc.patrolProgress === undefined) {
                npc.patrolProgress = (npc.homeX * 1.7 + npc.homeY * 2.3) % (Math.PI * 2);
              }
              const targetNx = npc.homeX + Math.cos(npc.patrolProgress) * npc.patrolRadius;
              const targetNy = npc.homeY + Math.sin(npc.patrolProgress * 0.7) * (npc.patrolRadius * 0.75);
              const dx = targetNx - npc.x;
              const dy = targetNy - npc.y;
              const pDist = Math.hypot(dx, dy);
              if (pDist < 0.25) {
                npc.patrolProgress += 0.9 + Math.random() * 1.2;
                npc.pauseTimer = 2.0 + Math.random() * 2.6;
              } else {
                const walkSpeed = 1.15;
                const step = Math.min(pDist, walkSpeed * dt);
                const nextX = npc.x + (dx / pDist) * step;
                const nextY = npc.y + (dy / pDist) * step;
                const clearOfPlayer = Math.hypot(nextX - p.x, nextY - p.y) > 0.72;
                if (clearOfPlayer && isWalkableInMap(nextX, nextY, activeZoneId, activeInteriorId)) {
                  npc.x = nextX;
                  npc.y = nextY;
                  npc.facing = dx < -0.06 ? 'W' : dx > 0.06 ? 'E' : npc.facing;
                  npc.walkCycle = (npc.walkCycle ?? 0) + dt * 4.2;
                } else {
                  npc.patrolProgress += 0.8;
                  npc.pauseTimer = 0.8 + Math.random() * 0.8;
                }
              }
            }
          } else if (!p.isDead && dist < 3.4) {
            npc.facing = p.x < npc.x ? 'W' : 'E';
          }

          if (!p.isDead && dist < 3.5 && (!p.metNpcs || !p.metNpcs.includes(npc.id))) {
            markNpcMet(npc.id);
          }

          // Context-aware overhead ambient speech barks when approaching peaceful NPCs
          if (!p.isDead && dist < 4.35 && now > 2500) {
            const nextAllowedAt = npcBarkCooldownRef.current.get(npc.id);
            if (nextAllowedAt === undefined) {
              npcBarkCooldownRef.current.set(npc.id, now + 1000 + Math.random() * 3200);
            } else if (now >= nextAllowedAt && now - lastAnyNpcBarkAtRef.current >= 6500) {
              npcBarkCooldownRef.current.set(npc.id, now + 26000 + Math.random() * 16000);
              const bark = getNpcAmbientBark(npc, questsRef.current, currentDayPhase, {
                weather: weatherRef.current,
                player: p,
              });
              if (bark) {
                lastAnyNpcBarkAtRef.current = now;
                sfx.humanVoice(
                  getNpcVoiceProfile(npc),
                  'bark',
                  calcAudioPan(npc.x, p.x),
                  0.72,
                  getNpcPitchBias(npc)
                );
                addFloatText(npc.x, npc.y - 1.15, bark, '#f5e6c4');
              }
            }
          }
        }

        // Auto-resurrect when spirit walks directly onto a living peaceful Healer, Waystone, or Shrine
        if (p.isDead) {
          for (const npc of zone.npcs) {
            if (npc.dead || npc.provoked || (npc.interiorId ?? null) !== activeInteriorId) continue;
            if (npc.role === 'Healer' && Math.hypot(npc.x - p.x, npc.y - p.y) < 1.8) {
              resurrectPlayer(npc.name);
              break;
            }
          }
          if (p.isDead) {
            for (const n of zone.nodes) {
              if ((n.interiorId ?? null) !== activeInteriorId) continue;
              if ((n.kind === 'waystone' || n.kind === 'shrine') && Math.hypot(n.x - p.x, n.y - p.y) < 1.7) {
                resurrectPlayer(n.name);
                break;
              }
            }
          }
        } else {
          // Auto-pickup gold/loot when walking right over it (alive, outdoors or indoors)
          for (let i = lootRef.current.length - 1; i >= 0; i--) {
            const bag = lootRef.current[i];
            bag.ttl -= dt;
            if (bag.pickupCooldown && bag.pickupCooldown > 0) {
              bag.pickupCooldown = Math.max(0, bag.pickupCooldown - dt);
            }
            if (bag.ttl <= 0) {
              lootRef.current.splice(i, 1);
              continue;
            }
            if ((bag.zoneId ?? 'valenford') !== activeZoneId) continue;
            if ((bag.interiorId ?? null) !== activeInteriorId) continue;
            if (bag.pickupCooldown && bag.pickupCooldown > 0) continue;
            if (Math.hypot(bag.x - p.x, bag.y - p.y) < 1.1) {
              p.gold += bag.gold;
              bag.items.forEach((it) => addInventoryItem(it));
              addFloatText(p.x, p.y, `+${bag.gold}g${bag.items.length ? ` +${bag.items.length} loot` : ''}`, '#e5b94c');
              sfx.coin();
              lootRef.current.splice(i, 1);
              scheduleAutoSave();
            }
          }
        }

        // Node respawn (slows dynamically when nearby/biome nodes are heavily depleted)
        if (respawningNodesRef.current.size > 0) {
          nodeRateRefreshAccum += dt;
          const refreshRates = nodeRateRefreshAccum >= 0.5;
          if (refreshRates) nodeRateRefreshAccum = 0;

          respawningNodesRef.current.forEach((n) => {
            if (refreshRates || !nodeRecoveryRatesRef.current.has(n)) {
              nodeRecoveryRatesRef.current.set(
                n,
                computeNodeDepletionPenalty(n, respawningNodesRef.current).recoveryRate
              );
            }
            const rate = nodeRecoveryRatesRef.current.get(n) ?? 1;
            if (n.respawnTimer > 0) {
              n.respawnTimer = Math.max(0, n.respawnTimer - dt * rate);
            }
            if (n.respawnTimer <= 0) {
              // Defer respawn briefly if player is standing right on top of the node to avoid trapping them
              const sameZone = n.biome === activeZoneId && (n.interiorId ?? null) === activeInteriorId;
              if (sameZone && Math.abs(n.x - p.x) < 0.85 && Math.abs(n.y - p.y) < 0.85) {
                n.respawnTimer = 0.5;
              } else {
                respawningNodesRef.current.delete(n);
                nodeRecoveryRatesRef.current.delete(n);
              }
            }
          });
        } else {
          nodeRecoveryRatesRef.current.clear();
          nodeRateRefreshAccum = 0.5;
        }

        // D1: Temporary Deployed Campfire TTL & Warmth Aura
        let campfireExpired = false;
        const outdoorNodeList = scenePartitionRef.current[activeZoneId].outdoorNodes;
        for (let i = outdoorNodeList.length - 1; i >= 0; i--) {
          const cn = outdoorNodeList[i];
          if (cn.kind !== 'campfire' || cn.ttl === undefined) continue;
          cn.ttl -= dt;
          if (!activeBuilding && !p.isDead && Math.hypot(cn.x - p.x, cn.y - p.y) <= 4.2) {
            p.rest = Math.min(100, (p.rest ?? 100) + dt * 1.4);
            p.hp = Math.min(p.maxHp, p.hp + dt * 0.8);
          }
          if (cn.ttl <= 0) {
            outdoorNodeList.splice(i, 1);
            const zIdx = zone.nodes.findIndex((zn) => zn.id === cn.id);
            if (zIdx >= 0) zone.nodes.splice(zIdx, 1);
            campfireExpired = true;
          }
        }
        if (campfireExpired) {
          invalidateNodeChunkCache(zone.nodes);
        }

        // D3: Active Companion Keen Scent Periodic Discovery
        if (!activeBuilding && !p.isDead) {
          const activeCompScent = p.companions?.find((c) => c.active);
          if (activeCompScent) {
            companionScentTimerRef.current -= dt;
            if (companionScentTimerRef.current <= 0) {
              companionScentTimerRef.current = 22 + Math.random() * 10;
              const nearChestOrHerb = outdoorNodeList.find(
                (n) =>
                  n.respawnTimer <= 0 &&
                  (n.kind === 'treasure_chest' || n.kind === 'herb_patch' || n.kind === 'ore_mithril') &&
                  Math.hypot(n.x - p.x, n.y - p.y) <= 9.5
              );
              const nearClue = (p.treasureClues ?? []).find(
                (cl) => cl.zoneId === activeZoneId && Math.hypot(cl.x - p.x, cl.y - p.y) <= 12
              );
              if (nearClue) {
                sfx.creatureSound(activeCompScent.kind, 'idle', calcAudioPan(activeCompScent.x, p.x), 0.75);
                addFloatText(
                  activeCompScent.x,
                  activeCompScent.y - 0.5,
                  `! Keen Scent: Buried Treasure (${nearClue.x}, ${nearClue.y})`,
                  '#fbbf24'
                );
              } else if (nearChestOrHerb) {
                sfx.creatureSound(activeCompScent.kind, 'idle', calcAudioPan(activeCompScent.x, p.x), 0.7);
                addFloatText(
                  activeCompScent.x,
                  activeCompScent.y - 0.5,
                  `! Keen Scent: ${nearChestOrHerb.name}`,
                  '#34d399'
                );
              }
            }
          }
        }

        // Active Fishing Cast Update
        if (fishingCastRef.current) {
          const fc = fishingCastRef.current;
          if (
            p.isDead ||
            activeBuilding !== null ||
            fc.zoneId !== activeZoneId ||
            Math.hypot(p.x - fc.waterX, p.y - fc.waterY) > 3.6
          ) {
            fishingCastRef.current = null;
            setStatusMessage('Fishing line reeled in as you moved away.');
            setHudTick((t) => t + 1);
          } else {
            fc.timer -= dt;
            if (fc.phase === 'waiting' && fc.timer <= 0) {
              fc.phase = 'bite';
              fc.timer = 2.85;
              sfx.splash(true);
              spawnParticles(fc.waterX, fc.waterY, '#bae6fd', 10);
              addFloatText(fc.waterX, fc.waterY - 0.45, 'BITE! Press [H] to Reel!', '#38bdf8');
              setStatusMessage('A fish is biting! Press [H] or tap REEL BITE now!');
              setHudTick((t) => t + 1);
            } else if (fc.phase === 'bite' && fc.timer <= 0) {
              fishingCastRef.current = null;
              gainSkill('fishing', 0.12);
              addFloatText(fc.waterX, fc.waterY - 0.35, 'Slipped off the hook!', '#94a3b8');
              setStatusMessage('The bite slipped off the hook—cast again with [H].');
              setHudTick((t) => t + 1);
            }
          }
        }

        // Creature & Enemy AI & Real-Time Combat
        for (const en of zone.enemies) {
          if (en.dead) {
            if (en.id.startsWith('evt_time_') || en.id.startsWith('evt_fish_')) continue;
            en.respawnTimer -= dt;
            if (en.respawnTimer <= 0) {
              en.dead = false;
              en.hp = en.maxHp;
              en.x = en.homeX;
              en.y = en.homeY;
              en.aiState = 'idle';
              en.provoked = false;
              en.windupTimer = 0;
              en.attackCooldown = 0.5;
              en.wanderX = undefined;
              en.wanderY = undefined;
              en.wanderTimer = 1 + Math.random() * 2;
            }
            continue;
          }

          if ((en.interiorId ?? null) !== activeInteriorId) continue;
          if (!activeBuilding && (Math.abs(en.x - p.x) > 42 || Math.abs(en.y - p.y) > 42)) continue;
          const enInteriorId = en.interiorId ?? null;

          en.hitFlash = Math.max(0, en.hitFlash - dt);
          en.attackCooldown = Math.max(0, en.attackCooldown - dt);
          if ((en.slowTimer ?? 0) > 0) {
            en.slowTimer = Math.max(0, (en.slowTimer ?? 0) - dt);
          }
          if (en.knockbackVx || en.knockbackVy) {
            const kbx = (en.knockbackVx ?? 0) * dt;
            const kby = (en.knockbackVy ?? 0) * dt;
            if (kbx !== 0 && isWalkableInMap(en.x + kbx, en.y, activeZoneId, enInteriorId)) {
              en.x += kbx;
            }
            if (kby !== 0 && isWalkableInMap(en.x, en.y + kby, activeZoneId, enInteriorId)) {
              en.y += kby;
            }
            const decay = Math.max(0, 1 - dt * 10);
            en.knockbackVx = Math.abs((en.knockbackVx ?? 0) * decay) < 0.08 ? 0 : (en.knockbackVx ?? 0) * decay;
            en.knockbackVy = Math.abs((en.knockbackVy ?? 0) * decay) < 0.08 ? 0 : (en.knockbackVy ?? 0) * decay;
          }
          const chillMult = (en.slowTimer ?? 0) > 0 ? 0.55 : 1.0;
          if ((en.interactCooldown ?? 0) > 0) {
            en.interactCooldown = Math.max(0, (en.interactCooldown ?? 0) - dt);
          }

          const dist = Math.hypot(p.x - en.x, p.y - en.y);
          if (dist <= 9.5) {
            if (!p.encounteredCreatures) p.encounteredCreatures = [];
            if (!p.encounteredCreatures.includes(en.kind)) {
              const tSpec = getCreatureTamingSpec(en);
              if (!tSpec.isHuman && tSpec.tameable) {
                p.encounteredCreatures.push(en.kind);
              }
            }
          }
          const disp = en.disposition ?? 'hostile';
          const isTimidFlee = disp === 'friendly' && en.damage <= 0;
          const isAggressive =
            disp === 'hostile' || ((disp === 'neutral' || disp === 'friendly') && !!en.provoked && !isTimidFlee);

          if (isTimidFlee && en.provoked) {
            if (p.isDead || dist > 14 || Math.hypot(en.homeX - en.x, en.homeY - en.y) > 16) {
              en.provoked = false;
              en.aiState = 'idle';
            } else {
              const fleeSpd = en.speed * 1.15 * chillMult;
              const dx = ((en.x - p.x) / (dist || 1)) * fleeSpd * dt;
              const dy = ((en.y - p.y) / (dist || 1)) * fleeSpd * dt;
              if (isWalkableInMap(en.x + dx, en.y, activeZoneId, enInteriorId)) en.x += dx;
              if (isWalkableInMap(en.x, en.y + dy, activeZoneId, enInteriorId)) en.y += dy;
              en.facing = dx < -0.001 ? 'W' : dx > 0.001 ? 'E' : en.facing;
              en.walkCycle += dt * 9 * chillMult;
              continue;
            }
          }

          if (en.aiState === 'windup') {
            if (!isAggressive || p.isDead) {
              en.aiState = 'idle';
              continue;
            }
            en.windupTimer -= dt;
            if (en.windupTimer <= 0) {
              sfx.creatureSound(en.kind, 'attack', calcAudioPan(en.x, p.x), en.isBoss ? 1.15 : 1);
              const isRangedKind =
                en.kind === 'bandit_archer' ||
                en.kind === 'lich_lord' ||
                en.kind === 'crystal_fox' ||
                en.kind === 'tide_drake' ||
                en.kind === 'ember_salamander' ||
                en.kind === 'ash_wyvern';
              if (isRangedKind) {
                const dx = (p.x - en.x) / (dist || 1);
                const dy = (p.y - en.y) / (dist || 1);
                const projCol =
                  en.kind === 'lich_lord'
                    ? '#c084fc'
                    : en.kind === 'crystal_fox'
                    ? '#67e8f9'
                    : en.kind === 'tide_drake'
                    ? '#38bdf8'
                    : en.kind === 'ember_salamander'
                    ? '#fb923c'
                    : en.kind === 'ash_wyvern'
                    ? '#f97316'
                    : '#f59e0b';
                projectilesRef.current.push({
                  id: `eproj_${Date.now()}_${Math.random()}`,
                  x: en.x,
                  y: en.y,
                  vx: dx * 7.2,
                  vy: dy * 7.2,
                  damage: en.damage,
                  fromPlayer: false,
                  color: projCol,
                  radius: en.isBoss ? 6 : 4,
                  ttl: 1.6,
                });
              } else if (dist <= en.attackRange + 0.5) {
                const activeDefender = p.companions?.find(
                  (c) =>
                    c.active &&
                    c.hp > 0 &&
                    c.stance !== 'passive' &&
                    Math.hypot(en.x - c.x, en.y - c.y) < dist &&
                    Math.hypot(en.x - c.x, en.y - c.y) <= en.attackRange + 0.55
                );
                if (activeDefender) {
                  const compDmg = Math.max(2, Math.round(en.damage * 0.72));
                  activeDefender.hp -= compDmg;
                  activeDefender.hitFlash = 0.16;
                  sfx.hurt();
                  sfx.creatureSound(activeDefender.kind, 'hurt', calcAudioPan(activeDefender.x, p.x), 0.85);
                  spawnParticles(activeDefender.x, activeDefender.y, '#f87171', 5);
                  addFloatText(activeDefender.x, activeDefender.y, `-${compDmg}`, '#fb923c');
                  if (activeDefender.hp <= 0) {
                    activeDefender.hp = Math.max(1, Math.round(activeDefender.maxHp * 0.2));
                    activeDefender.active = false;
                    activeDefender.aiState = 'idle';
                    addFloatText(activeDefender.x, activeDefender.y - 0.4, `${activeDefender.name} retreated!`, '#fbbf24');
                    setStatusMessage(`${activeDefender.name} retreated to your Companions roster to recover.`);
                    setHudTick((t) => t + 1);
                  }
                } else if (p.invulnTimer <= 0) {
                  let incoming = Math.max(2, en.damage - Math.floor(totalArmor * 0.35));
                  if (p.blocking) {
                    const preBlock = incoming;
                    const blockReduction = Math.min(0.8, 0.45 + p.skills.parrying * 0.004);
                    incoming = Math.max(1, Math.round(incoming * (1 - blockReduction)));
                    sfx.parry();
                    addFloatText(p.x, p.y, `Parried (-${incoming})`, '#60a5fa');
                    gainSkill('parrying', 0.45 + Math.min(0.65, (preBlock - incoming) / 20));
                    gainSkill('athletics', 0.16);
                  } else {
                    sfx.hurt();
                    addFloatText(p.x, p.y, `-${incoming}`, '#ef4444');
                    p.hitFlash = 0.16;
                  }
                  if (Math.random() < 0.25) {
                    const wearTarget =
                      p.blocking && p.equipment.offhand
                        ? p.equipment.offhand
                        : p.equipment.chest ?? p.equipment.legs ?? p.equipment.head ?? p.equipment.arms ?? p.equipment.cloak;
                    if (wearTarget && typeof wearTarget.maxDurability === 'number' && wearTarget.maxDurability > 0) {
                      const prevDur = wearTarget.durability ?? wearTarget.maxDurability;
                      if (prevDur > 0) {
                        wearTarget.durability = Math.max(0, prevDur - 1);
                        if (wearTarget.durability === 0) {
                          addFloatText(p.x, p.y - 0.6, `${wearTarget.name} Worn!`, '#fb923c');
                          setStatusMessage(`${wearTarget.name} is Worn (-30% stats) — repair with a Field Repair Kit or at an Anvil Forge.`);
                        }
                      }
                    }
                  }
                  p.hp -= incoming;
                  if (p.hp <= 0) {
                    triggerPlayerDeath();
                  }
                }
              }
              en.aiState = 'recover';
              en.attackCooldown = (en.isBoss ? 1.15 : 1.35) / chillMult;
            }
          } else if (isAggressive && !p.isDead && dist <= Math.max(en.aggroRange, 7) * (en.provoked ? 1.5 : 1)) {
            if (en.aiState === 'idle') {
              const lastAggroAt = creatureAggroVoiceAtRef.current.get(en.id) ?? 0;
              if (now - lastAggroAt >= 12000) {
                creatureAggroVoiceAtRef.current.set(en.id, now);
                sfx.creatureSound(en.kind, 'aggro', calcAudioPan(en.x, p.x), en.isBoss ? 1.15 : 0.95);
              }
            }
            en.facing = p.x < en.x ? 'W' : 'E';
            if (dist <= en.attackRange && en.attackCooldown <= 0) {
              en.aiState = 'windup';
              en.windupTimer = (en.isBoss ? 0.55 : 0.42) / chillMult;
            } else if (dist > en.attackRange * 0.85) {
              en.aiState = 'chase';
              const dx = ((p.x - en.x) / (dist || 1)) * en.speed * chillMult * dt;
              const dy = ((p.y - en.y) / (dist || 1)) * en.speed * chillMult * dt;
              if (isWalkableInMap(en.x + dx, en.y, activeZoneId, enInteriorId)) en.x += dx;
              if (isWalkableInMap(en.x, en.y + dy, activeZoneId, enInteriorId)) en.y += dy;
              en.walkCycle += dt * 8 * chillMult;
            }
          } else {
            if ((disp === 'neutral' || disp === 'friendly') && en.provoked && (p.isDead || dist > Math.max(en.aggroRange * 2.1, 14))) {
              en.provoked = false;
            }
            en.aiState = 'idle';
            const wanderRad = en.wanderRadius ?? (disp === 'friendly' ? 6.5 : 4.5);
            const homeDist = Math.hypot(en.homeX - en.x, en.homeY - en.y);
            if (homeDist > wanderRad + 2.5) {
              const dx = ((en.homeX - en.x) / (homeDist || 1)) * en.speed * 0.55 * dt;
              const dy = ((en.homeY - en.y) / (homeDist || 1)) * en.speed * 0.55 * dt;
              if (isWalkableInMap(en.x + dx, en.y, activeZoneId, enInteriorId)) en.x += dx;
              if (isWalkableInMap(en.x, en.y + dy, activeZoneId, enInteriorId)) en.y += dy;
              en.facing = dx < -0.001 ? 'W' : dx > 0.001 ? 'E' : en.facing;
              en.walkCycle += dt * 5;
            } else {
              en.wanderTimer = (en.wanderTimer ?? Math.random() * 2) - dt;
              if ((en.wanderTimer ?? 0) <= 0) {
                if (en.wanderX !== undefined || Math.random() < 0.32) {
                  en.wanderX = undefined;
                  en.wanderY = undefined;
                  en.wanderTimer = 1.4 + Math.random() * 2.2;
                } else {
                  const ang = Math.random() * Math.PI * 2;
                  const rad = 1.5 + Math.random() * (wanderRad - 1);
                  const tx = en.homeX + Math.cos(ang) * rad;
                  const ty = en.homeY + Math.sin(ang) * rad;
                  if (isWalkableInMap(tx, ty, activeZoneId, enInteriorId)) {
                    en.wanderX = tx;
                    en.wanderY = ty;
                    en.wanderTimer = 2.4 + Math.random() * 3.0;
                  } else {
                    en.wanderTimer = 1.0 + Math.random() * 1.5;
                  }
                }
              }
              if (en.wanderX !== undefined && en.wanderY !== undefined) {
                const wx = en.wanderX - en.x;
                const wy = en.wanderY - en.y;
                const wDist = Math.hypot(wx, wy);
                if (wDist < 0.35) {
                  en.wanderX = undefined;
                  en.wanderY = undefined;
                  en.wanderTimer = 1.5 + Math.random() * 2.5;
                } else {
                  const stepSpd = en.speed * (disp === 'friendly' ? 0.52 : 0.44);
                  const dx = (wx / wDist) * stepSpd * dt;
                  const dy = (wy / wDist) * stepSpd * dt;
                  let moved = false;
                  if (isWalkableInMap(en.x + dx, en.y, activeZoneId, enInteriorId)) {
                    en.x += dx;
                    moved = true;
                  }
                  if (isWalkableInMap(en.x, en.y + dy, activeZoneId, enInteriorId)) {
                    en.y += dy;
                    moved = true;
                  }
                  if (moved) {
                    en.facing = dx < -0.001 ? 'W' : dx > 0.001 ? 'E' : en.facing;
                    en.walkCycle += dt * 4.5;
                  } else {
                    en.wanderX = undefined;
                    en.wanderY = undefined;
                    en.wanderTimer = 1.0 + Math.random() * 1.5;
                  }
                }
              }
            }
          }
        }

        // Sparse atmospheric creature calls from nearby idle wildlife & spirits
        if (!p.isDead) {
          ambientCreatureCallTimerRef.current -= dt;
          if (ambientCreatureCallTimerRef.current <= 0) {
            ambientCreatureCallTimerRef.current = 4.8 + Math.random() * 4.2;
            const callPart = scenePartitionRef.current[activeZoneId];
            const callList = activeInteriorId
              ? callPart.interiorEnemies.get(activeInteriorId) ?? []
              : callPart.outdoorEnemies;
            let picked: Enemy | null = null;
            let pickedDist = 11.5;
            let seenCount = 0;
            for (const en of callList) {
              if (en.dead || en.aiState !== 'idle') continue;
              if (en.kind === 'bandit' || en.kind === 'bandit_archer') continue;
              const d = Math.hypot(en.x - p.x, en.y - p.y);
              if (d <= 11.5) {
                seenCount += 1;
                if (Math.random() < 1 / seenCount) {
                  picked = en;
                  pickedDist = d;
                }
              }
            }
            if (picked) {
              const atten = Math.max(0.28, (1 - pickedDist / 13) * 0.72);
              sfx.creatureSound(picked.kind, 'idle', calcAudioPan(picked.x, p.x), atten);
            }
          }
        }

        // Active Tamed Companion AI (Follow & Combat Assist)
        const activeComp = p.companions?.find((c) => c.active);
        if (activeComp) {
          activeComp.hitFlash = Math.max(0, activeComp.hitFlash - dt);
          activeComp.attackCooldown = Math.max(0, activeComp.attackCooldown - dt);
          if (activeComp.hp < activeComp.maxHp && activeComp.aiState === 'idle') {
            const regenRate = 1.2 + (p.skills.taming ?? 0) * 0.025;
            activeComp.hp = Math.min(activeComp.maxHp, activeComp.hp + regenRate * dt);
          }

          if (!p.isDead) {
            const distToPlayer = Math.hypot(p.x - activeComp.x, p.y - activeComp.y);
            if (distToPlayer > 9.0) {
              const snapX = isWalkableInMap(p.x - 0.65, p.y + 0.35, activeZoneId, activeInteriorId) ? p.x - 0.65 : p.x;
              const snapY = isWalkableInMap(p.x - 0.65, p.y + 0.35, activeZoneId, activeInteriorId) ? p.y + 0.35 : p.y;
              activeComp.x = snapX;
              activeComp.y = snapY;
              activeComp.aiState = 'idle';
            }

            let targetEnemy: Enemy | null = null;
            let targetNpc: NPC | null = null;
            // Only engage targets if the pet is within the player's close leash (<= 4.2 tiles)
            if (activeComp.stance !== 'passive' && distToPlayer <= 4.2) {
              const engageRadius = activeComp.stance === 'guard' ? 3.2 : 4.6;
              let bestDist = Infinity;
              const compPart = scenePartitionRef.current[activeZoneId];
              const compSceneEnemies = activeInteriorId
                ? compPart.interiorEnemies.get(activeInteriorId) ?? []
                : compPart.outdoorEnemies;
              for (const en of compSceneEnemies) {
                if (en.dead) continue;
                const enDisp = en.disposition ?? 'hostile';
                const hostileNow = enDisp === 'hostile' || !!en.provoked;
                if (!hostileNow) continue;
                if (Math.hypot(en.x - p.x, en.y - p.y) > engageRadius) continue;
                const dComp = Math.hypot(en.x - activeComp.x, en.y - activeComp.y);
                if (dComp < bestDist) {
                  bestDist = dComp;
                  targetEnemy = en;
                }
              }
              for (const npc of zone.npcs) {
                if (npc.dead || !npc.provoked || (npc.interiorId ?? null) !== activeInteriorId) continue;
                if (Math.hypot(npc.x - p.x, npc.y - p.y) > engageRadius) continue;
                const dComp = Math.hypot(npc.x - activeComp.x, npc.y - activeComp.y);
                if (dComp < bestDist) {
                  bestDist = dComp;
                  targetEnemy = null;
                  targetNpc = npc;
                }
              }
            }

            const combatTarget = targetEnemy ?? targetNpc;
            if (combatTarget) {
              const tDist = Math.hypot(combatTarget.x - activeComp.x, combatTarget.y - activeComp.y);
              activeComp.facing = combatTarget.x < activeComp.x ? 'W' : 'E';

              if (activeComp.aiState === 'windup') {
                activeComp.windupTimer -= dt;
                if (activeComp.windupTimer <= 0) {
                  const compPan = calcAudioPan(activeComp.x, p.x);
                  sfx.creatureSound(activeComp.kind, 'attack', compPan, 0.82);
                  if (activeComp.isRanged) {
                    const dx = (combatTarget.x - activeComp.x) / (tDist || 1);
                    const dy = (combatTarget.y - activeComp.y) / (tDist || 1);
                    projectilesRef.current.push({
                      id: `cproj_${Date.now()}_${Math.random()}`,
                      x: activeComp.x,
                      y: activeComp.y,
                      vx: dx * 8.4,
                      vy: dy * 8.4,
                      damage: activeComp.damage,
                      fromPlayer: true,
                      color: activeComp.projectileColor ?? '#34d399',
                      radius: 4,
                      ttl: 1.25,
                    });
                    sfx.cast();
                  } else if (tDist <= activeComp.attackRange + 0.55) {
                    const dmg = Math.max(1, activeComp.damage);
                    if (targetEnemy) {
                      targetEnemy.hp -= dmg;
                      targetEnemy.hitFlash = 0.15;
                      if (!targetEnemy.provoked) {
                        targetEnemy.provoked = true;
                        targetEnemy.aiState = 'chase';
                      }
                      addFloatText(targetEnemy.x, targetEnemy.y, `${dmg}`, '#34d399');
                      spawnParticles(targetEnemy.x, targetEnemy.y, '#34d399', 5);
                      sfx.hit();
                      const tPan = calcAudioPan(targetEnemy.x, p.x);
                      gainSkill('taming', targetEnemy.hp <= 0 ? 0.55 : 0.22);
                      if (targetEnemy.hp <= 0) {
                        targetEnemy.dead = true;
                        targetEnemy.provoked = false;
                        targetEnemy.respawnTimer = targetEnemy.isBoss ? 90 : 35;
                        sfx.creatureSound(targetEnemy.kind, 'death', tPan, targetEnemy.isBoss ? 1.15 : 1);
                        applyKillRewardAndReputation(
                          targetEnemy.name,
                          getEnemyAlignment(targetEnemy),
                          targetEnemy.kind,
                          targetEnemy.x,
                          targetEnemy.y,
                          targetEnemy.goldDrop,
                          targetEnemy.lootTable,
                          activeZoneId,
                          activeInteriorId ?? null,
                          targetEnemy.isBoss,
                          targetEnemy.eliteId
                        );
                      } else {
                        sfx.creatureSound(targetEnemy.kind, 'hurt', tPan, 0.92);
                      }
                    } else if (targetNpc) {
                      ensureNpcCombatStats(targetNpc);
                      targetNpc.hp = (targetNpc.hp ?? targetNpc.maxHp ?? 90) - dmg;
                      targetNpc.hitFlash = 0.15;
                      addFloatText(targetNpc.x, targetNpc.y, `${dmg}`, '#34d399');
                      spawnParticles(targetNpc.x, targetNpc.y, '#34d399', 5);
                      sfx.hit();
                      const tNpcPan = calcAudioPan(targetNpc.x, p.x);
                      gainSkill('taming', (targetNpc.hp ?? 0) <= 0 ? 0.5 : 0.22);
                      if ((targetNpc.hp ?? 0) <= 0) {
                        targetNpc.dead = true;
                        targetNpc.provoked = false;
                        targetNpc.aiState = 'idle';
                        targetNpc.respawnTimer = 75;
                        sfx.humanVoice(getNpcVoiceProfile(targetNpc), 'death', tNpcPan, 1, getNpcPitchBias(targetNpc));
                        setDialogueState((prev) => (prev?.npc.id === targetNpc.id ? null : prev));
                        applyKillRewardAndReputation(
                          targetNpc.name,
                          getNpcAlignment(targetNpc),
                          targetNpc.role,
                          targetNpc.x,
                          targetNpc.y,
                          targetNpc.goldDrop ?? [15, 30],
                          targetNpc.lootTable ?? ['healing_potion'],
                          activeZoneId,
                          activeInteriorId ?? null
                        );
                      } else {
                        sfx.humanVoice(getNpcVoiceProfile(targetNpc), 'hurt', tNpcPan, 0.92, getNpcPitchBias(targetNpc));
                      }
                    }
                  }
                  activeComp.aiState = 'recover';
                  activeComp.attackCooldown = activeComp.isRanged ? 1.35 : 1.1;
                }
              } else if (tDist <= activeComp.attackRange && activeComp.attackCooldown <= 0) {
                activeComp.aiState = 'windup';
                activeComp.windupTimer = 0.3;
              } else if (tDist > activeComp.attackRange * 0.88 && distToPlayer < 4.5) {
                activeComp.aiState = 'chase';
                const stepSpd = Math.max(activeComp.speed * 1.15, 4.2) * dt;
                const dx = ((combatTarget.x - activeComp.x) / (tDist || 1)) * stepSpd;
                const dy = ((combatTarget.y - activeComp.y) / (tDist || 1)) * stepSpd;
                if (isWalkableInMap(activeComp.x + dx, activeComp.y, activeZoneId, activeInteriorId)) activeComp.x += dx;
                if (isWalkableInMap(activeComp.x, activeComp.y + dy, activeZoneId, activeInteriorId)) activeComp.y += dy;
                activeComp.walkCycle += dt * 8.5;
              } else {
                activeComp.aiState = 'idle';
              }
            } else {
              activeComp.windupTimer = 0;
              const prefX = p.x - 0.65;
              const prefY = p.y + 0.35;
              const followX = isWalkableInMap(prefX, prefY, activeZoneId, activeInteriorId) ? prefX : p.x;
              const followY = isWalkableInMap(prefX, prefY, activeZoneId, activeInteriorId) ? prefY : p.y;
              const fx = followX - activeComp.x;
              const fy = followY - activeComp.y;
              const fDist = Math.hypot(fx, fy);
              const closeRadius = 1.65;
              const outsideSmallRadius = distToPlayer > closeRadius || fDist > 1.15;

              if (fDist > 0.32) {
                activeComp.aiState = 'chase';
                const excessDist = Math.max(0, distToPlayer - closeRadius);
                const baseFollowSpd = outsideSmallRadius
                  ? Math.max(activeComp.speed * (1.45 + Math.min(1.4, excessDist * 0.38)), 6.6 + excessDist * 1.5)
                  : Math.max(activeComp.speed * 1.12, 4.8);
                const step = Math.min(fDist, baseFollowSpd * dt);
                const dx = (fx / fDist) * step;
                const dy = (fy / fDist) * step;
                let moved = false;
                if (isWalkableInMap(activeComp.x + dx, activeComp.y, activeZoneId, activeInteriorId)) {
                  activeComp.x += dx;
                  moved = true;
                }
                if (isWalkableInMap(activeComp.x, activeComp.y + dy, activeZoneId, activeInteriorId)) {
                  activeComp.y += dy;
                  moved = true;
                }
                if (moved) {
                  activeComp.facing = dx < -0.001 ? 'W' : dx > 0.001 ? 'E' : activeComp.facing;
                  activeComp.walkCycle += dt * (outsideSmallRadius ? 12.5 : 8.5);
                }
              } else {
                activeComp.aiState = 'idle';
              }
            }
          } else {
            activeComp.aiState = 'idle';
          }
        }

        // Projectiles
        const projPart = scenePartitionRef.current[activeZoneId];
        const projEnemies = activeInteriorId
          ? projPart.interiorEnemies.get(activeInteriorId) ?? []
          : projPart.outdoorEnemies;
        const projMap = activeBuilding ? activeBuilding.interiorMap : zone.map;
        for (let i = projectilesRef.current.length - 1; i >= 0; i--) {
          const pr = projectilesRef.current[i];
          pr.x += pr.vx * dt;
          pr.y += pr.vy * dt;
          pr.ttl -= dt;
          let remove = pr.ttl <= 0;

          if (!remove) {
            const ptx = Math.floor(pr.x + 0.5);
            const pty = Math.floor(pr.y + 0.5);
            if (
              ptx < 0 ||
              pty < 0 ||
              ptx >= projMap.width ||
              pty >= projMap.height ||
              projMap.tiles[pty][ptx] === 'wall'
            ) {
              spawnParticles(pr.x, pr.y, pr.color || '#cbd5e1', 4);
              remove = true;
            }
          }

          if (!remove && pr.fromPlayer) {
            const isCompProj = pr.id.startsWith('cproj_');
            for (const en of projEnemies) {
              if (en.dead) continue;
              if (Math.hypot(en.x - pr.x, en.y - pr.y) < 0.95) {
                const projColor = pr.isArrow
                  ? pr.isCrit
                    ? '#f59e0b'
                    : '#f87171'
                  : pr.color || '#60a5fa';
                en.hp -= pr.damage;
                en.hitFlash = 0.15;
                if (!isCompProj) {
                  lockedEnemyIdRef.current = en.id;
                  if (pr.isArrow) {
                    const pSpeed = Math.hypot(pr.vx, pr.vy) || 1;
                    en.knockbackVx = (pr.vx / pSpeed) * 3.2;
                    en.knockbackVy = (pr.vy / pSpeed) * 3.2;
                  }
                }
                let justProvokedProj = false;
                if ((en.disposition === 'neutral' || en.disposition === 'friendly') && !en.provoked) {
                  en.provoked = true;
                  en.aiState = 'chase';
                  justProvokedProj = true;
                  addFloatText(
                    en.x,
                    en.y - 0.45,
                    en.disposition === 'friendly' ? `${en.name} startled!` : `${en.name} enraged!`,
                    en.disposition === 'friendly' ? '#fb923c' : '#eab308'
                  );
                }
                addFloatText(
                  en.x,
                  en.y,
                  pr.isArrow && pr.isCrit ? `${pr.damage}!` : `${pr.damage}`,
                  projColor
                );
                spawnParticles(en.x, en.y, projColor, pr.isArrow ? 5 : 8);
                sfx.hit(!!pr.isCrit);
                const projPan = calcAudioPan(en.x, p.x);
                if (en.hp <= 0) {
                  sfx.creatureSound(en.kind, 'death', projPan, en.isBoss ? 1.15 : 1);
                } else {
                  sfx.creatureSound(en.kind, justProvokedProj ? 'aggro' : 'hurt', projPan, en.isBoss ? 1.1 : 1);
                }
                remove = true;

                if (!isCompProj) {
                  if (pr.slowDuration && pr.slowDuration > 0) {
                    en.slowTimer = Math.max(en.slowTimer ?? 0, pr.slowDuration);
                    addFloatText(en.x, en.y - 0.35, 'Chilled!', '#67e8f9');
                  }
                  if (pr.lifeStealRatio && pr.lifeStealRatio > 0 && !p.isDead) {
                    const healAmt = Math.max(1, Math.round(pr.damage * pr.lifeStealRatio));
                    p.hp = Math.min(p.maxHp, p.hp + healAmt);
                    addFloatText(p.x, p.y - 0.35, `+${healAmt} HP`, '#c084fc');
                    spawnParticles(p.x, p.y, '#c084fc', 5);
                  }
                  if (pr.aoeRadius && pr.aoeRadius > 0) {
                    const splashDmg = Math.max(1, Math.round(pr.damage * 0.65));
                    spawnParticles(en.x, en.y, projColor, 14);
                    for (const other of projEnemies) {
                      if (other.dead || other.id === en.id) continue;
                      if (Math.hypot(other.x - en.x, other.y - en.y) <= pr.aoeRadius) {
                        other.hp -= splashDmg;
                        other.hitFlash = 0.14;
                        if ((other.disposition === 'neutral' || other.disposition === 'friendly') && !other.provoked) {
                          other.provoked = true;
                          other.aiState = 'chase';
                        }
                        if (pr.slowDuration && pr.slowDuration > 0) {
                          other.slowTimer = Math.max(other.slowTimer ?? 0, pr.slowDuration * 0.75);
                        }
                        addFloatText(other.x, other.y, `${splashDmg}`, projColor);
                        spawnParticles(other.x, other.y, projColor, 6);
                        if (other.hp <= 0) {
                          other.dead = true;
                          other.provoked = false;
                          other.respawnTimer = other.isBoss ? 90 : 35;
                          sfx.creatureSound(other.kind, 'death', calcAudioPan(other.x, p.x), other.isBoss ? 1.15 : 1);
                          applyKillRewardAndReputation(
                            other.name,
                            getEnemyAlignment(other),
                            other.kind,
                            other.x,
                            other.y,
                            other.goldDrop,
                            other.lootTable,
                            activeZoneId,
                            activeInteriorId ?? null,
                            other.isBoss,
                            other.eliteId
                          );
                        }
                      }
                    }
                  }
                  if (pr.chainTargets && pr.chainTargets > 0) {
                    const chainDmg = Math.max(1, Math.round(pr.damage * 0.72));
                    const candidates = projEnemies
                      .filter((other) => !other.dead && other.id !== en.id && Math.hypot(other.x - en.x, other.y - en.y) <= 4.5)
                      .sort((a, b) => Math.hypot(a.x - en.x, a.y - en.y) - Math.hypot(b.x - en.x, b.y - en.y))
                      .slice(0, pr.chainTargets);
                    for (const arcTarget of candidates) {
                      arcTarget.hp -= chainDmg;
                      arcTarget.hitFlash = 0.14;
                      if ((arcTarget.disposition === 'neutral' || arcTarget.disposition === 'friendly') && !arcTarget.provoked) {
                        arcTarget.provoked = true;
                        arcTarget.aiState = 'chase';
                      }
                      addFloatText(arcTarget.x, arcTarget.y, `⚡${chainDmg}`, '#fde047');
                      spawnParticles(arcTarget.x, arcTarget.y, '#fde047', 7);
                      if (arcTarget.hp <= 0) {
                        arcTarget.dead = true;
                        arcTarget.provoked = false;
                        arcTarget.respawnTimer = arcTarget.isBoss ? 90 : 35;
                        sfx.creatureSound(arcTarget.kind, 'death', calcAudioPan(arcTarget.x, p.x), arcTarget.isBoss ? 1.15 : 1);
                        applyKillRewardAndReputation(
                          arcTarget.name,
                          getEnemyAlignment(arcTarget),
                          arcTarget.kind,
                          arcTarget.x,
                          arcTarget.y,
                          arcTarget.goldDrop,
                          arcTarget.lootTable,
                          activeZoneId,
                          activeInteriorId ?? null,
                          arcTarget.isBoss,
                          arcTarget.eliteId
                        );
                      }
                    }
                  }
                }

                const felled = en.hp <= 0;
                if (isCompProj) {
                  gainSkill('taming', felled ? 0.55 : 0.22);
                } else if (pr.isArrow) {
                  const hitXp = en.isBoss ? 1.0 : en.maxHp >= 110 ? 0.5 : 0.32;
                  const killXp = felled ? (en.isBoss ? 1.65 : en.maxHp >= 110 ? 0.65 : 0.35) : 0;
                  gainSkill('archery', hitXp + killXp);
                  gainSkill('tactics', 0.22 + (felled ? 0.35 : 0));
                } else {
                  const hitXp = en.isBoss ? 1.1 : en.maxHp >= 110 ? 0.55 : 0.35;
                  const killXp = felled ? (en.isBoss ? 1.6 : en.maxHp >= 110 ? 0.65 : 0.35) : 0;
                  gainSkill('magery', hitXp + killXp);
                }
                if (felled) {
                  en.dead = true;
                  en.provoked = false;
                  en.respawnTimer = en.isBoss ? 90 : 35;
                  applyKillRewardAndReputation(
                    en.name,
                    getEnemyAlignment(en),
                    en.kind,
                    en.x,
                    en.y,
                    en.goldDrop,
                    en.lootTable,
                    activeZoneId,
                    activeInteriorId ?? null,
                    en.isBoss,
                    en.eliteId
                  );
                }
                break;
              }
            }
            if (!remove) {
              for (const npc of zone.npcs) {
                if (npc.dead || (npc.interiorId ?? null) !== activeInteriorId) continue;
                ensureNpcCombatStats(npc);
                if (Math.hypot(npc.x - pr.x, npc.y - pr.y) < 0.9) {
                  npc.hp = (npc.hp ?? npc.maxHp ?? 90) - pr.damage;
                  npc.hitFlash = 0.15;
                  npc.pauseTimer = 0;
                  let justProvokedNpcProj = false;
                  if (!npc.provoked) {
                    npc.provoked = true;
                    npc.aiState = 'chase';
                    justProvokedNpcProj = true;
                    addFloatText(npc.x, npc.y - 0.45, `${npc.name} turns hostile!`, '#ef4444');
                  }
                  addFloatText(npc.x, npc.y, `${pr.damage}`, '#60a5fa');
                  spawnParticles(npc.x, npc.y, '#60a5fa', 7);
                  sfx.hit();
                  const npcProjPan = calcAudioPan(npc.x, p.x);
                  remove = true;
                  const felledNpc = (npc.hp ?? 0) <= 0;
                  if (isCompProj) {
                    gainSkill('taming', felledNpc ? 0.5 : 0.22);
                  } else if (pr.isArrow) {
                    gainSkill('archery', felledNpc ? 0.85 : 0.35);
                    gainSkill('tactics', 0.2);
                  } else {
                    gainSkill('magery', felledNpc ? 0.9 : 0.4);
                  }
                  if (felledNpc) {
                    npc.dead = true;
                    npc.provoked = false;
                    npc.aiState = 'idle';
                    npc.respawnTimer = 75;
                    sfx.humanVoice(getNpcVoiceProfile(npc), 'death', npcProjPan, 1, getNpcPitchBias(npc));
                    setDialogueState((prev) => (prev?.npc.id === npc.id ? null : prev));
                    applyKillRewardAndReputation(
                      npc.name,
                      getNpcAlignment(npc),
                      npc.role,
                      npc.x,
                      npc.y,
                      npc.goldDrop ?? [15, 30],
                      npc.lootTable ?? ['healing_potion'],
                      activeZoneId,
                      activeInteriorId ?? null
                    );
                  } else {
                    sfx.humanVoice(
                      getNpcVoiceProfile(npc),
                      justProvokedNpcProj ? 'aggro' : 'hurt',
                      npcProjPan,
                      1,
                      getNpcPitchBias(npc)
                    );
                  }
                  break;
                }
              }
            }
          } else if (!remove && !pr.fromPlayer && !p.isDead) {
            if (Math.hypot(p.x - pr.x, p.y - pr.y) < 0.75 && p.invulnTimer <= 0) {
              const rawProjDmg = Math.round(pr.damage * (1 - Math.min(0.5, buffMods.elementalResist)));
              let dmg = Math.max(2, rawProjDmg - Math.floor(totalArmor * 0.3));
              if (p.blocking) {
                const preBlock = dmg;
                dmg = Math.max(1, Math.round(dmg * 0.4));
                sfx.parry();
                addFloatText(p.x, p.y, `Blocked (-${dmg})`, '#60a5fa');
                gainSkill('parrying', 0.45 + Math.min(0.6, (preBlock - dmg) / 18));
                gainSkill('athletics', 0.14);
              } else {
                sfx.hurt();
                addFloatText(p.x, p.y, `-${dmg}`, '#ef4444');
                p.hitFlash = 0.16;
              }
              if (Math.random() < 0.22) {
                const wearTarget =
                  p.blocking && p.equipment.offhand
                    ? p.equipment.offhand
                    : p.equipment.chest ?? p.equipment.head ?? p.equipment.cloak;
                if (wearTarget && typeof wearTarget.maxDurability === 'number' && wearTarget.maxDurability > 0) {
                  const prevDur = wearTarget.durability ?? wearTarget.maxDurability;
                  if (prevDur > 0) {
                    wearTarget.durability = Math.max(0, prevDur - 1);
                    if (wearTarget.durability === 0) {
                      addFloatText(p.x, p.y - 0.6, `${wearTarget.name} Worn!`, '#fb923c');
                    }
                  }
                }
              }
              p.hp -= dmg;
              remove = true;
              if (p.hp <= 0) {
                triggerPlayerDeath();
              }
            }
          }

          if (remove) projectilesRef.current.splice(i, 1);
        }

        // Particles & Floating text
        for (let i = particlesRef.current.length - 1; i >= 0; i--) {
          const pt = particlesRef.current[i];
          pt.x += pt.vx * dt;
          pt.y += pt.vy * dt;
          pt.z = Math.max(0, pt.z + pt.vz * dt);
          pt.vz -= 65 * dt;
          pt.ttl -= dt;
          if (pt.ttl <= 0) particlesRef.current.splice(i, 1);
        }

        for (let i = floatTextsRef.current.length - 1; i >= 0; i--) {
          floatTextsRef.current[i].ttl -= dt;
          if (floatTextsRef.current[i].ttl <= 0) floatTextsRef.current.splice(i, 1);
        }

        // Dynamic Economy Simulation Tick
        const econ = economyRef.current;
        if (econ.activeEvent) {
          econ.activeEvent.remainingSec -= dt;
          if (econ.activeEvent.remainingSec <= 0) {
            const nextEvt = MARKET_EVENTS[Math.floor(Math.random() * MARKET_EVENTS.length)];
            econ.activeEvent = { ...nextEvt, remainingSec: 90 };
          }
        }

        // Small-chance Time-Specific Realm Events (Dawn / Day / Dusk / Night)
        timeEventCheckAccumRef.current += dt;
        if (timeEventCheckAccumRef.current >= 42.0) {
          timeEventCheckAccumRef.current = 0;
          if (
            !p.isDead &&
            now - lastTimeEventAtRef.current >= 105000 &&
            Math.random() < 0.24
          ) {
            const phaseNow = getDayPhaseInfo(timeOfDayRef.current).phase;
            const evt = rollTimeSpecificRealmEvent({
              zoneId: activeZoneId,
              dayPhase: phaseNow,
              cartographyLevel: p.skills.cartography ?? 0,
              mercantileLevel: p.skills.mercantile ?? 0,
              isIndoors: !!activeBuilding,
              hpRatio: p.hp / Math.max(1, p.maxHp),
            });
            if (evt) {
              lastTimeEventAtRef.current = now;
              if (evt.restoreHp) p.hp = Math.min(p.maxHp, p.hp + evt.restoreHp);
              if (evt.restoreMp) p.mp = Math.min(p.maxMp, p.mp + evt.restoreMp);
              if (evt.restoreStam) p.stamina = Math.min(p.maxStamina, p.stamina + evt.restoreStam);
              if (evt.restoreWater) {
                p.hydration = Math.min(100, (p.hydration ?? 100) + evt.restoreWater);
                if (p.hydration >= 30) survivalWarnRef.current.hydration = false;
              }
              if (evt.restoreRest) {
                p.rest = Math.min(100, (p.rest ?? 100) + evt.restoreRest);
                if (p.rest >= 30) survivalWarnRef.current.rest = false;
              }
              if (evt.revealBonusRadius && !activeBuilding) {
                revealAround(p.x, p.y, evt.revealBonusRadius, activeZoneId);
              }
              if (evt.marketShift) {
                for (const [k, delta] of Object.entries(evt.marketShift)) {
                  const curr = economyRef.current.supplyDemand[k] ?? 1.0;
                  economyRef.current.supplyDemand[k] = Math.max(0.65, Math.min(1.65, curr + delta));
                }
              }
              if (evt.skillBonus) {
                gainSkill(evt.skillBonus.skillId, evt.skillBonus.xp);
              }

              const hasLoot = (evt.gold ?? 0) > 0 || (evt.items?.length ?? 0) > 0;
              if (evt.kind === 'loot_drop' && hasLoot) {
                let dropX = p.x;
                let dropY = p.y;
                let foundSpot = false;
                const baseAngle = Math.random() * Math.PI * 2;
                for (let step = 0; step < 8; step++) {
                  const ang = baseAngle + (step * Math.PI) / 4;
                  const candX = p.x + Math.cos(ang) * 2.5;
                  const candY = p.y + Math.sin(ang) * 2.5;
                  if (isWalkableInMap(candX, candY, activeZoneId, activeInteriorId)) {
                    dropX = candX;
                    dropY = candY;
                    foundSpot = true;
                    break;
                  }
                }
                if (foundSpot) {
                  lootRef.current.push({
                    id: `tevt_${Date.now()}_${Math.random().toString(36).slice(2, 6)}`,
                    x: dropX,
                    y: dropY,
                    gold: evt.gold ?? 0,
                    items: evt.items ?? [],
                    ttl: 140,
                    zoneId: activeZoneId,
                    interiorId: activeInteriorId ?? null,
                  });
                  spawnParticles(dropX, dropY, evt.color, 12);
                } else {
                  if (evt.gold) p.gold += evt.gold;
                  evt.items?.forEach((it) => addInventoryItem(it));
                }
                sfx.coin();
              } else if (hasLoot) {
                if (evt.gold) p.gold += evt.gold;
                evt.items?.forEach((it) => addInventoryItem(it));
                sfx.coin();
              }

              if (evt.spawnCreature && !activeBuilding) {
                const sc = evt.spawnCreature;
                const minR = sc.disposition === 'hostile' ? 6.5 : 4.2;
                const maxR = sc.disposition === 'hostile' ? 8.5 : 5.8;
                const baseAngle = Math.random() * Math.PI * 2;
                let spawnX: number | null = null;
                let spawnY: number | null = null;
                for (let a = 0; a < 12; a++) {
                  const ang = baseAngle + (a * Math.PI) / 6;
                  const distR = minR + Math.random() * (maxR - minR);
                  const cx = p.x + Math.cos(ang) * distR;
                  const cy = p.y + Math.sin(ang) * distR;
                  if (isWalkableInMap(cx, cy, activeZoneId, null)) {
                    spawnX = cx;
                    spawnY = cy;
                    break;
                  }
                }
                if (spawnX !== null && spawnY !== null) {
                  const slotId = `evt_time_${activeZoneId}`;
                  const existingSlot = zone.enemies.find((e) => e.id === slotId);
                  if (!existingSlot) {
                    const createdSlot: Enemy = {
                      id: slotId,
                      name: sc.name,
                      kind: sc.kind,
                      x: spawnX,
                      y: spawnY,
                      homeX: spawnX,
                      homeY: spawnY,
                      facing: 'S',
                      hp: sc.hp,
                      maxHp: sc.hp,
                      damage: sc.damage,
                      speed: sc.speed,
                      attackRange: sc.attackRange ?? 1.4,
                      aggroRange: sc.disposition === 'hostile' ? 11 : 6,
                      aiState: sc.disposition === 'hostile' ? 'chase' : 'idle',
                      attackTimer: 0,
                      windupTimer: 0,
                      attackCooldown: 0.6,
                      respawnTimer: 0,
                      walkCycle: 0,
                      dead: false,
                      goldDrop: sc.goldDrop,
                      lootTable: sc.lootTable,
                      hitFlash: 0,
                      zoneId: activeZoneId,
                      disposition: sc.disposition,
                      provoked: false,
                    };
                    zone.enemies.push(createdSlot);
                    scenePartitionRef.current[activeZoneId].outdoorEnemies.push(createdSlot);
                    spawnParticles(spawnX, spawnY, evt.color, 14);
                  } else if (existingSlot.dead) {
                    existingSlot.name = sc.name;
                    existingSlot.kind = sc.kind;
                    existingSlot.x = spawnX;
                    existingSlot.y = spawnY;
                    existingSlot.homeX = spawnX;
                    existingSlot.homeY = spawnY;
                    existingSlot.facing = 'S';
                    existingSlot.hp = sc.hp;
                    existingSlot.maxHp = sc.hp;
                    existingSlot.damage = sc.damage;
                    existingSlot.speed = sc.speed;
                    existingSlot.attackRange = sc.attackRange ?? 1.4;
                    existingSlot.aggroRange = sc.disposition === 'hostile' ? 11 : 6;
                    existingSlot.aiState = sc.disposition === 'hostile' ? 'chase' : 'idle';
                    existingSlot.attackTimer = 0;
                    existingSlot.windupTimer = 0;
                    existingSlot.attackCooldown = 0.6;
                    existingSlot.respawnTimer = 0;
                    existingSlot.walkCycle = 0;
                    existingSlot.dead = false;
                    existingSlot.goldDrop = sc.goldDrop;
                    existingSlot.lootTable = sc.lootTable;
                    existingSlot.hitFlash = 0;
                    existingSlot.disposition = sc.disposition;
                    existingSlot.provoked = false;
                    spawnParticles(spawnX, spawnY, evt.color, 14);
                  }
                }
              }

              addFloatText(p.x, p.y - 0.85, evt.floatText, evt.color);
              setStatusMessage(evt.statusMessage);
              scheduleAutoSave();
            }
          }
        }

        // Advance dead NPC/creature respawns in off-screen biomes once per second
        otherZoneAccumulator += dt;
        if (otherZoneAccumulator >= 1.0) {
          const stepSec = otherZoneAccumulator;
          otherZoneAccumulator = 0;
          for (const zId of BIOME_ORDER) {
            if (zId === activeZoneId) continue;
            const z = worldRef.current.zones[zId];
            for (const npc of z.npcs) {
              if (!npc.dead) continue;
              npc.respawnTimer = (npc.respawnTimer ?? 0) - stepSec;
              if ((npc.respawnTimer ?? 0) <= 0) {
                ensureNpcCombatStats(npc);
                npc.dead = false;
                npc.hp = npc.maxHp;
                npc.x = npc.homeX ?? npc.x;
                npc.y = npc.homeY ?? npc.y;
                npc.provoked = false;
                npc.aiState = 'idle';
                npc.windupTimer = 0;
                npc.attackCooldown = 0.5;
                npc.hitFlash = 0;
              }
            }
            for (const en of z.enemies) {
              if (!en.dead || en.id.startsWith('evt_time_') || en.id.startsWith('evt_fish_')) continue;
              en.respawnTimer -= stepSec;
              if (en.respawnTimer <= 0) {
                en.dead = false;
                en.hp = en.maxHp;
                en.x = en.homeX;
                en.y = en.homeY;
                en.aiState = 'idle';
                en.provoked = false;
                en.windupTimer = 0;
                en.attackCooldown = 0.5;
                en.hitFlash = 0;
              }
            }
          }
        }
      }

      ambienceAccumulator += dt;
      const ambKey = `${activeZoneId}|${activeBuilding ? 1 : 0}|${p.isDead ? 1 : 0}|${paused ? 1 : 0}|${weatherRef.current}`;
      if (ambienceAccumulator >= 0.25 || ambKey !== lastAmbKey) {
        ambienceAccumulator = 0;
        lastAmbKey = ambKey;
        sfx.updateAmbience(timeOfDayRef.current, {
          biome: activeZoneId,
          isIndoors: !!activeBuilding,
          isDead: p.isDead,
          paused,
          weather: weatherRef.current,
        });
      }

      // Render Canvas using cached per-scene arrays (preserves spatial nodeChunkCache WeakMap!)
      const part = scenePartitionRef.current[activeZoneId];
      const sceneNodes = activeInteriorId
        ? part.interiorNodes.get(activeInteriorId) ?? []
        : part.outdoorNodes;
      const sceneNpcs = activeInteriorId
        ? part.interiorNpcs.get(activeInteriorId) ?? []
        : part.outdoorNpcs;
      const sceneEnemies = activeInteriorId
        ? part.interiorEnemies.get(activeInteriorId) ?? []
        : part.outdoorEnemies;
      const activeZoneClues = (p.treasureClues ?? []).filter((c) => c.zoneId === activeZoneId);

      zoneLootScratch.length = 0;
      for (let i = 0; i < lootRef.current.length; i++) {
        const l = lootRef.current[i];
        if ((l.zoneId ?? 'valenford') === activeZoneId && (l.interiorId ?? null) === activeInteriorId) {
          zoneLootScratch.push(l);
        }
      }
      zoneCorpsesScratch.length = 0;
      for (let i = 0; i < corpsesRef.current.length; i++) {
        const c = corpsesRef.current[i];
        if ((c.zoneId ?? 'valenford') === activeZoneId && (c.interiorId ?? null) === activeInteriorId) {
          zoneCorpsesScratch.push(c);
        }
      }

      questMarkerAccumulator += dt;
      if (questMarkerAccumulator >= 0.3) {
        questMarkerAccumulator = 0;
        for (const key of Object.keys(questMarkersScratch)) {
          delete questMarkersScratch[key];
        }
        for (const npc of zone.npcs) {
          if (npc.dead) continue;
          if (npc.questId) {
            const q = questsRef.current.find((qu) => qu.id === npc.questId);
            if (q && q.stage < 99) {
              questMarkersScratch[npc.id] = true;
              if (npc.interiorId) {
                const hostBldg = part.buildingsByInterior.get(npc.interiorId);
                if (hostBldg) questMarkersScratch[hostBldg.id] = true;
              }
            }
          }
        }
      }

      const canvas = canvasRef.current;
      if (canvas) {
        const ctx = canvas.getContext('2d');
        if (ctx) {
          let rw = canvasSizeRef.current.width;
          let rh = canvasSizeRef.current.height;
          if (rw === 0 || rh === 0) {
            const rect = canvas.getBoundingClientRect();
            rw = Math.max(320, Math.floor(rect.width));
            rh = Math.max(240, Math.floor(rect.height));
            canvasSizeRef.current.width = rw;
            canvasSizeRef.current.height = rh;
          }
          if (canvas.width !== rw || canvas.height !== rh) {
            canvas.width = rw;
            canvas.height = rh;
          }

          if (lockedEnemyIdRef.current) {
            const lockedStillActive = sceneEnemies.some(
              (e) =>
                e.id === lockedEnemyIdRef.current &&
                !e.dead &&
                Math.hypot(e.x - p.x, e.y - p.y) <= 16
            );
            if (!lockedStillActive) lockedEnemyIdRef.current = null;
          }
          const renderDayPhase = getDayPhaseInfo(timeOfDayRef.current).phase;
          const renderDarkHours = renderDayPhase === 'Night' || renderDayPhase === 'Dusk';
          const renderBuffMods = getEffectiveBuffModifiers(p.activeBuffs, renderDarkHours);

          renderOptionsScratch.lightingIntensity = settingsRef.current.lightingIntensity;
          renderOptionsScratch.shadowOpacity = settingsRef.current.shadowOpacity;
          renderOptionsScratch.renderDistance = settingsRef.current.renderDistance;
          renderOptionsScratch.enableBloom = settingsRef.current.enableBloom;
          renderOptionsScratch.fastLighting = settingsRef.current.fastLighting;
          renderOptionsScratch.weather = activeBuilding ? 'clear' : weatherRef.current;
          renderOptionsScratch.nightSight = renderBuffMods.nightSight;
          renderOptionsScratch.lockedEnemyId = lockedEnemyIdRef.current;
          renderOptionsScratch.survivalLevel = p.skills.survival ?? 0;

          const activeFc = fishingCastRef.current;
          let bobberRender: { x: number; y: number; biteReady: boolean; castAt: number } | null = null;
          if (activeFc && !activeBuilding && activeFc.zoneId === activeZoneId && !p.isDead) {
            fishingBobberScratchRef.current.x = activeFc.waterX;
            fishingBobberScratchRef.current.y = activeFc.waterY;
            fishingBobberScratchRef.current.biteReady = activeFc.phase === 'bite';
            fishingBobberScratchRef.current.castAt = activeFc.castAt;
            bobberRender = fishingBobberScratchRef.current;
          }

          renderWorldScene(
            ctx,
            canvas.width,
            canvas.height,
            activeBuilding ? activeBuilding.interiorMap : zone.map,
            p,
            sceneNodes,
            sceneNpcs,
            sceneEnemies,
            zoneLootScratch,
            zoneCorpsesScratch,
            projectilesRef.current,
            particlesRef.current,
            floatTextsRef.current,
            timeSec,
            questMarkersScratch,
            hoverWorldRef.current,
            timeOfDayRef.current,
            zone.buildings,
            activeBuilding,
            cameraZoomRef.current,
            cameraRotRef.current,
            activeBuilding ? [] : zone.portals,
            renderOptionsScratch,
            activeZoneClues,
            bobberRender
          );
        }
      }

      // Render Corner Mini-Map (cached offscreen terrain + throttled ~7-10Hz entity pins)
      minimapAccumulator += dt;
      const pxTile = Math.floor(p.x);
      const pyTile = Math.floor(p.y);
      const mmKey = `${activeZoneId}|${activeInteriorId ?? ''}|${pxTile},${pyTile}|${p.isDead ? 1 : 0}`;
      if (minimapAccumulator >= 0.25 || (minimapAccumulator >= 0.12 && mmKey !== lastMmKey)) {
        minimapAccumulator = 0;
        lastMmKey = mmKey;
        const mm = minimapRef.current;
        if (mm) {
          const mctx = mm.getContext('2d');
          if (mctx) {
            mctx.imageSmoothingEnabled = false;
            mctx.fillStyle = '#0d0f14';
            mctx.fillRect(0, 0, mm.width, mm.height);

            if (activeBuilding) {
              const imap = activeBuilding.interiorMap;
              const cell = mm.width / imap.width;
              let interiorBg = minimapInteriorCacheRef.current.get(imap);
              if (!interiorBg) {
                interiorBg = document.createElement('canvas');
                interiorBg.width = imap.width;
                interiorBg.height = imap.height;
                const ic = interiorBg.getContext('2d');
                if (ic) {
                  for (let ty = 0; ty < imap.height; ty++) {
                    const row = imap.tiles[ty];
                    for (let tx = 0; tx < imap.width; tx++) {
                      ic.fillStyle = MINIMAP_TILE_HEX[row[tx]] ?? '#7c5838';
                      ic.fillRect(tx, ty, 1, 1);
                    }
                  }
                }
                minimapInteriorCacheRef.current.set(imap, interiorBg);
              }
              mctx.drawImage(interiorBg, 0, 0, mm.width, mm.height);
              mctx.fillStyle = '#e5b94c';
              mctx.fillRect(
                activeBuilding.exitDoorX * cell - 1,
                activeBuilding.exitDoorY * cell - 1,
                Math.ceil(cell) + 2,
                Math.ceil(cell) + 2
              );
              for (const npc of sceneNpcs) {
                if (npc.dead) continue;
                mctx.fillStyle = npc.provoked
                  ? '#ef4444'
                  : getNpcAlignment(npc) === 'evil'
                  ? '#fb923c'
                  : npc.role === 'Healer'
                  ? '#34d399'
                  : '#38bdf8';
                mctx.fillRect(npc.x * cell - 1, npc.y * cell - 1, 4, 4);
              }
              for (const en of sceneEnemies) {
                if (en.dead) continue;
                mctx.fillStyle = en.isBoss ? '#c084fc' : '#ef4444';
                mctx.fillRect(en.x * cell - 1, en.y * cell - 1, 4, 4);
              }
              mctx.fillStyle = '#f59e0b';
              mctx.fillRect(p.x * cell - 2, p.y * cell - 2, 5, 5);
            } else {
              const half = 22;
              const cell = mm.width / (half * 2);
              const zoneExplored = exploredByZoneRef.current[activeZoneId];
              let zoneMmCanvas = minimapZoneCanvasesRef.current[activeZoneId];
              if (!zoneMmCanvas) {
                zoneMmCanvas = document.createElement('canvas');
                zoneMmCanvas.width = MAP_SIZE;
                zoneMmCanvas.height = MAP_SIZE;
                minimapZoneCanvasesRef.current[activeZoneId] = zoneMmCanvas;
              }
              if (!minimapZoneReadyRef.current.has(activeZoneId)) {
                const zctx = zoneMmCanvas.getContext('2d');
                if (zctx) {
                  const img = zctx.createImageData(MAP_SIZE, MAP_SIZE);
                  const data = img.data;
                  const tiles = zone.map.tiles;
                  for (let y = 0; y < MAP_SIZE; y++) {
                    const expRow = zoneExplored?.[y];
                    const tileRow = tiles[y];
                    for (let x = 0; x < MAP_SIZE; x++) {
                      const idx = (y * MAP_SIZE + x) * 4;
                      if (!expRow?.[x]) {
                        data[idx] = 13;
                        data[idx + 1] = 15;
                        data[idx + 2] = 20;
                        data[idx + 3] = 255;
                      } else {
                        const rgb = MINIMAP_TILE_RGB[tileRow[x]] ?? MINIMAP_TILE_RGB.grass;
                        data[idx] = rgb[0];
                        data[idx + 1] = rgb[1];
                        data[idx + 2] = rgb[2];
                        data[idx + 3] = 255;
                      }
                    }
                  }
                  zctx.putImageData(img, 0, 0);
                  minimapZoneReadyRef.current.add(activeZoneId);
                }
              }

              const sx0 = pxTile - half;
              const sy0 = pyTile - half;
              const cx0 = Math.max(0, sx0);
              const cy0 = Math.max(0, sy0);
              const cx1 = Math.min(MAP_SIZE, pxTile + half);
              const cy1 = Math.min(MAP_SIZE, pyTile + half);
              if (cx1 > cx0 && cy1 > cy0) {
                mctx.drawImage(
                  zoneMmCanvas,
                  cx0,
                  cy0,
                  cx1 - cx0,
                  cy1 - cy0,
                  (cx0 - sx0) * cell,
                  (cy0 - sy0) * cell,
                  (cx1 - cx0) * cell,
                  (cy1 - cy0) * cell
                );
              }

              for (const portal of zone.portals) {
                const dx = portal.x - pxTile;
                const dy = portal.y - pyTile;
                if (Math.abs(dx) < half && Math.abs(dy) < half) {
                  mctx.fillStyle = '#38bdf8';
                  mctx.fillRect((dx + half) * cell - 3, (dy + half) * cell - 3, 6, 6);
                }
              }
              for (const b of zone.buildings) {
                if (b.isSecret && !b.discovered) continue;
                const bx = Math.round(b.overworldX);
                const by = Math.round(b.overworldY);
                if (!zoneExplored?.[by]?.[bx] && !b.discovered) continue;
                const dx = b.overworldX - pxTile;
                const dy = b.overworldY - pyTile;
                if (Math.abs(dx) < half && Math.abs(dy) < half) {
                  mctx.fillStyle = b.isDungeon
                    ? '#a855f7'
                    : b.isSecret
                    ? '#38bdf8'
                    : '#c89b3c';
                  mctx.fillRect((dx + half) * cell - 3, (dy + half) * cell - 3, 6, 6);
                }
              }
              for (const clue of activeZoneClues) {
                const dx = clue.x - pxTile;
                const dy = clue.y - pyTile;
                if (Math.abs(dx) < half && Math.abs(dy) < half) {
                  const mx = (dx + half) * cell;
                  const my = (dy + half) * cell;
                  mctx.strokeStyle = '#fbbf24';
                  mctx.lineWidth = 2;
                  mctx.beginPath();
                  mctx.moveTo(mx - 4, my - 4);
                  mctx.lineTo(mx + 4, my + 4);
                  mctx.moveTo(mx + 4, my - 4);
                  mctx.lineTo(mx - 4, my + 4);
                  mctx.stroke();
                }
              }
              for (const npc of sceneNpcs) {
                if (npc.dead) continue;
                const dx = npc.x - pxTile;
                const dy = npc.y - pyTile;
                if (Math.abs(dx) < half && Math.abs(dy) < half) {
                  mctx.fillStyle = npc.provoked
                    ? '#ef4444'
                    : getNpcAlignment(npc) === 'evil'
                    ? '#fb923c'
                    : npc.role === 'Healer'
                    ? '#34d399'
                    : '#38bdf8';
                  mctx.fillRect((dx + half) * cell - 1, (dy + half) * cell - 1, 3, 3);
                }
              }
              for (const en of sceneEnemies) {
                if (en.dead) continue;
                const dx = en.x - pxTile;
                const dy = en.y - pyTile;
                if (Math.abs(dx) < half && Math.abs(dy) < half) {
                  const disp = en.disposition ?? 'hostile';
                  mctx.fillStyle = en.isBoss
                    ? '#c084fc'
                    : disp === 'friendly'
                    ? '#34d399'
                    : disp === 'neutral' && !en.provoked
                    ? '#eab308'
                    : '#ef4444';
                  mctx.fillRect((dx + half) * cell - 1, (dy + half) * cell - 1, 3, 3);
                }
              }
              for (const c of zoneCorpsesScratch) {
                const dx = c.x - pxTile;
                const dy = c.y - pyTile;
                if (Math.abs(dx) < half && Math.abs(dy) < half) {
                  mctx.fillStyle = '#ffffff';
                  mctx.fillRect((dx + half) * cell - 2, (dy + half) * cell - 2, 4, 4);
                }
              }
              const activeCompMm = p.companions?.find((c) => c.active);
              if (activeCompMm) {
                const cdx = activeCompMm.x - pxTile;
                const cdy = activeCompMm.y - pyTile;
                if (Math.abs(cdx) < half && Math.abs(cdy) < half) {
                  mctx.fillStyle = '#34d399';
                  mctx.fillRect((cdx + half) * cell - 2, (cdy + half) * cell - 2, 4, 4);
                }
              }
              if (p.customWaypoint && p.customWaypoint.zoneId === activeZoneId) {
                const wdx = Math.max(-half + 2, Math.min(half - 2, p.customWaypoint.x - pxTile));
                const wdy = Math.max(-half + 2, Math.min(half - 2, p.customWaypoint.y - pyTile));
                mctx.fillStyle = '#22d3ee';
                mctx.fillRect((wdx + half) * cell - 2, (wdy + half) * cell - 2, 5, 5);
              }
              mctx.fillStyle = '#f59e0b';
              mctx.fillRect(mm.width / 2 - 2, mm.height / 2 - 2, 4, 4);
            }
          }
        }
      }

      if (!paused) {
        // A1: Dirty-checked proximity signature for instant 60fps contextual button updates without unnecessary re-renders
        const { npc: proxNpc } = findClosestNpcInRange(
          p.x,
          p.y,
          3.2,
          activeZoneId,
          activeInteriorId,
          p.facing
        );
        const { node: proxNode } = findClosestNodeInRange(
          p.x,
          p.y,
          3.0,
          activeZoneId,
          activeInteriorId,
          p.facing
        );
        let proxTameKey = '';
        if (!activeBuilding && !p.isDead) {
          let bestTameEn: Enemy | null = null;
          let bestTameDist = 4.2;
          let fallbackHuman: Enemy | null = null;
          let bestHumanDist = 4.2;
          for (let i = 0; i < zone.enemies.length; i++) {
            const en = zone.enemies[i];
            if (en.dead) continue;
            if (Math.abs(en.x - p.x) > 4.25 || Math.abs(en.y - p.y) > 4.25) continue;
            const d = Math.hypot(en.x - p.x, en.y - p.y);
            if (d > 4.2) continue;
            const spec = getCreatureTamingSpec(en);
            if (!spec.isHuman && spec.tameable) {
              if (d < bestTameDist) {
                bestTameDist = d;
                bestTameEn = en;
              }
            } else if (d < bestHumanDist) {
              bestHumanDist = d;
              fallbackHuman = en;
            }
          }
          const chosenTame = bestTameEn ?? fallbackHuman;
          if (chosenTame) {
            const chk = evaluateTamingAttempt(chosenTame, p);
            proxTameKey = `${chosenTame.id}:${chk.canAttempt ? 1 : 0}:${Math.round(chk.successChance * 100)}:${chk.shortTag}`;
          }
        }
        const nearCorpse = !p.isDead && zoneCorpsesScratch.some((c) => Math.hypot(c.x - p.x, c.y - p.y) < 2.8);
        const nearLoot = !p.isDead && zoneLootScratch.some((b) => Math.hypot(b.x - p.x, b.y - p.y) < 2.6);
        const nearClueId =
          !activeBuilding && !p.isDead && p.treasureClues
            ? p.treasureClues.find(
                (c) => c.zoneId === activeZoneId && Math.hypot(c.x - p.x, c.y - p.y) < 2.6
              )?.id ?? ''
            : '';
        const nearPortalId = !activeBuilding
          ? zone.portals.find((pt) => Math.hypot(pt.x - p.x, pt.y - p.y) < 2.8)?.id ?? ''
          : '';
        const nearDoorId = !activeBuilding
          ? zone.buildings.find((b) => Math.hypot(b.doorX - p.x, b.doorY - p.y) < 2.5)?.id ?? ''
          : '';
        const nearExit = activeBuilding
          ? Math.hypot(activeBuilding.exitDoorX - p.x, activeBuilding.exitDoorY - p.y) < 2.5
          : false;
        const nearFriendlyId = !activeBuilding
          ? part.outdoorEnemies.find(
              (en) =>
                !en.dead &&
                !en.provoked &&
                (en.disposition ?? 'hostile') === 'friendly' &&
                Math.abs(en.x - p.x) < 2.8 &&
                Math.abs(en.y - p.y) < 2.8 &&
                Math.hypot(en.x - p.x, en.y - p.y) < 2.8
            )?.id ?? ''
          : '';
        const nearWater = !activeBuilding && isNearFreshWater(p.x, p.y, activeZoneId, false);
        const nearFishSpot =
          !activeBuilding && !p.isDead && findFishableWaterSpot(p.x, p.y, zone.map.tiles, false) !== null;
        const fishCastKey = fishingCastRef.current ? fishingCastRef.current.phase : 'none';
        const inSanctuary =
          !activeBuilding &&
          activeZoneId === 'valenford' &&
          Math.hypot(p.x - PLAYER_SPAWN.x, p.y - PLAYER_SPAWN.y) < 16;

        const proximityKey = `${p.isDead ? 1 : 0}|${nearCorpse ? 1 : 0}|${nearLoot ? 1 : 0}|${nearClueId}|${
          proxNpc?.id ?? ''
        }|${proxNode?.id ?? ''}|${proxTameKey}|${nearPortalId}|${nearDoorId}|${nearExit ? 1 : 0}|${nearFriendlyId}|${
          nearWater ? 1 : 0
        }|${nearFishSpot ? 1 : 0}:${fishCastKey}|${inSanctuary ? 1 : 0}`;

        if (proximityKey !== lastProximityKeyRef.current) {
          lastProximityKeyRef.current = proximityKey;
          hudAccumulator = 0;
          setHudTick((t) => t + 1);
        } else {
          hudAccumulator += dt;
          if (hudAccumulator >= 0.25) {
            hudAccumulator = 0;
            const activeCompVitals = p.companions?.find((c) => c.active);
            const hudPackW = getInventoryWeight(p.inventory);
            const hudMaxCarry = getPlayerMaxCarryWeight(p);
            const buffTickKey =
              p.activeBuffs && p.activeBuffs.length > 0
                ? p.activeBuffs.map((b) => `${b.kind}:${Math.ceil(b.remainingSec)}`).join(',')
                : '';
            const vitalsKey = `${Math.ceil(p.hp)}|${Math.floor(p.mp)}|${Math.floor(p.stamina)}|${Math.round(
              p.hunger ?? 100
            )}|${Math.round(p.hydration ?? 100)}|${Math.round(p.rest ?? 100)}|${Math.round(
              hudPackW * 10
            )}/${hudMaxCarry}|${Math.floor(timeOfDayRef.current * 1440)}|${
              activeBuilding ? 'clear' : weatherRef.current
            }|${buffTickKey}|${
              activeCompVitals ? `${Math.ceil(activeCompVitals.hp)}:${Math.floor(activeCompVitals.xp ?? 0)}` : ''
            }|rc:${Math.ceil(restCooldownRef.current)}`;
            if (vitalsKey !== lastVitalsKeyRef.current) {
              lastVitalsKeyRef.current = vitalsKey;
              setHudTick((t) => t + 1);
            }
          }
        }

        autoSaveAccumulator += dt;
        if (autoSaveAccumulator >= 60.0) {
          autoSaveAccumulator = 0;
          saveGame(true);
        }
      }

      raf = requestAnimationFrame(loop);
    };

    raf = requestAnimationFrame(loop);
    return () => cancelAnimationFrame(raf);
  }, [
    screen,
    addFloatText,
    addInventoryItem,
    applyKillRewardAndReputation,
    awardFame,
    enterBuilding,
    exitBuilding,
    findClosestNodeInRange,
    findClosestNpcInRange,
    gainSkill,
    harvestNode,
    isNearFreshWater,
    performArcaneBolt,
    performMeleeAttack,
    resurrectPlayer,
    revealAround,
    saveGame,
    scheduleAutoSave,
    spawnParticles,
    travelViaPortal,
    triggerPlayerDeath,
  ]);

  useEffect(() => {
    return () => {
      sfx.stopMusic();
      sfx.stopAmbience();
    };
  }, []);

  // Mouse click / hover / touch on world canvas
  const screenToWorld = (clientX: number, clientY: number) => {
    const canvas = canvasRef.current;
    if (!canvas) return null;
    const rect = canvas.getBoundingClientRect();
    const sx = clientX - rect.left;
    const sy = clientY - rect.top;
    const p = playerRef.current;
    const rot = cameraRotRef.current;
    const zoom = cameraZoomRef.current;
    const camIso = worldToIsoRot(p.x + 0.5, p.y + 0.5, rot);
    const ix = (sx - canvas.width / 2) / zoom + camIso.ix;
    const iy = (sy - canvas.height / 2) / zoom + camIso.iy;
    const raw = isoToWorldRot(ix, iy, rot);
    return { wx: raw.wx - 0.5, wy: raw.wy - 0.5, sx, sy, camIso, zoom, rot };
  };

  // D1: Isometric screen-space sprite bounding-box + foot radius hybrid hit test
  const hitTestIsoSprite = (
    click: { wx: number; wy: number; sx: number; sy: number; camIso: { ix: number; iy: number }; zoom: number; rot: number },
    entityWx: number,
    entityWy: number,
    halfWidthPx: number,
    topHeightPx: number,
    bottomPadPx: number,
    footRadiusWorld: number
  ): { hit: boolean; score: number } => {
    const canvas = canvasRef.current;
    const worldDist = Math.hypot(entityWx - click.wx, entityWy - click.wy);
    if (!canvas) {
      return { hit: worldDist <= footRadiusWorld, score: worldDist };
    }
    const entIso = worldToIsoRot(entityWx + 0.5, entityWy + 0.5, click.rot);
    const entSx = canvas.width / 2 + (entIso.ix - click.camIso.ix) * click.zoom;
    const entSy = canvas.height / 2 + (entIso.iy - click.camIso.iy) * click.zoom;
    const dxPx = (click.sx - entSx) / click.zoom;
    const dyPx = (click.sy - entSy) / click.zoom;

    const inSpriteBox =
      Math.abs(dxPx) <= halfWidthPx && dyPx >= -topHeightPx && dyPx <= bottomPadPx;
    const inFootRadius = worldDist <= footRadiusWorld;
    if (!inSpriteBox && !inFootRadius) {
      return { hit: false, score: Infinity };
    }
    const centerDy = dyPx + topHeightPx * 0.42;
    const pxScore = Math.hypot(dxPx / Math.max(12, halfWidthPx), centerDy / Math.max(16, topHeightPx * 0.65));
    return { hit: true, score: Math.min(worldDist * 0.85, pxScore) };
  };

  const handleCanvasPointerDown = (e: React.PointerEvent<HTMLCanvasElement>) => {
    if (e.button !== 0 && e.pointerType === 'mouse') return;
    if (typeof document !== 'undefined' && document.activeElement instanceof HTMLElement) {
      if (document.activeElement !== canvasRef.current) {
        document.activeElement.blur();
      }
    }
    canvasRef.current?.focus();
    if (pinchRef.current || performance.now() - justPinchedRef.current < 280) return;
    const pos = screenToWorld(e.clientX, e.clientY);
    if (!pos) return;
    hoverWorldRef.current = { wx: pos.wx, wy: pos.wy };

    const p = playerRef.current;
    const zoneId = currentZoneRef.current;
    const zone = worldRef.current.zones[zoneId];
    const part = scenePartitionRef.current[zoneId];
    const interiorId = currentInteriorRef.current;
    const activeBuilding = interiorId ? part.buildingsByInterior.get(interiorId) ?? null : null;

    // 0. Clicked Player Corpse in active scene -> Reclaim if alive & close, else walk toward
    if (!p.isDead) {
      for (let i = corpsesRef.current.length - 1; i >= 0; i--) {
        const c = corpsesRef.current[i];
        if ((c.zoneId ?? 'valenford') !== zoneId) continue;
        if ((c.interiorId ?? null) !== interiorId) continue;
        const test = hitTestIsoSprite(pos, c.x, c.y, 26, 28, 14, 1.45);
        if (test.hit) {
          pendingBuildingEnterRef.current = null;
          pendingZonePortalRef.current = null;
          pendingNpcTalkRef.current = null;
          pendingNodeHarvestRef.current = null;
          if (Math.hypot(c.x - p.x, c.y - p.y) <= 2.8) {
            lootCorpse(i);
          } else {
            p.targetX = c.x;
            p.targetY = c.y;
          }
          return;
        }
      }
    }

    // Evaluate best clicked entity across Creatures, NPCs, and Nodes using isometric sprite bounding boxes
    let bestEnemy: Enemy | null = null;
    let bestEnemyScore = Infinity;
    if (!p.isDead) {
      const clickEnemies = interiorId
        ? part.interiorEnemies.get(interiorId) ?? []
        : part.outdoorEnemies;
      for (let i = 0; i < clickEnemies.length; i++) {
        const en = clickEnemies[i];
        if (en.dead) continue;
        if (Math.abs(en.x - pos.wx) > 3.6 || Math.abs(en.y - pos.wy) > 3.6) continue;
        const halfW = en.isBoss ? 34 : 26;
        const topH = en.isBoss ? 64 : 46;
        const test = hitTestIsoSprite(pos, en.x, en.y, halfW, topH, 14, 1.35);
        if (test.hit && test.score < bestEnemyScore) {
          bestEnemyScore = test.score;
          bestEnemy = en;
        }
      }
    }

    let bestNpc: NPC | null = null;
    let bestNpcScore = Infinity;
    const sceneNpcs = interiorId ? part.interiorNpcs.get(interiorId) ?? [] : part.outdoorNpcs;
    for (let i = 0; i < sceneNpcs.length; i++) {
      const npc = sceneNpcs[i];
      if (npc.dead) continue;
      if (Math.abs(npc.x - pos.wx) > 3.6 || Math.abs(npc.y - pos.wy) > 3.6) continue;
      const test = hitTestIsoSprite(pos, npc.x, npc.y, 26, 52, 14, 1.65);
      if (test.hit && test.score < bestNpcScore) {
        bestNpcScore = test.score;
        bestNpc = npc;
      }
    }

    let bestNode: WorldNode | null = null;
    let bestNodeScore = Infinity;
    const checkNodeHit = (node: WorldNode) => {
      if (node.kind === 'lantern' || node.respawnTimer > 0) return;
      if (Math.abs(node.x - pos.wx) > 3.8 || Math.abs(node.y - pos.wy) > 3.8) return;
      const isTallTree = node.kind.startsWith('tree_');
      const isMonument = node.kind === 'shrine' || node.kind === 'waystone' || node.kind === 'anvil_forge';
      const halfW = isTallTree ? 32 : isMonument ? 28 : 24;
      const topH = isTallTree ? 72 : isMonument ? 54 : 32;
      const test = hitTestIsoSprite(pos, node.x, node.y, halfW, topH, 14, 1.65);
      if (test.hit && test.score < bestNodeScore) {
        bestNodeScore = test.score;
        bestNode = node;
      }
    };
    if (interiorId) {
      const list = part.interiorNodes.get(interiorId) ?? [];
      for (let i = 0; i < list.length; i++) checkNodeHit(list[i]);
    } else {
      const cx = Math.floor(pos.wx) >> 2;
      const cy = Math.floor(pos.wy) >> 2;
      for (let gy = cy - 1; gy <= cy + 1; gy++) {
        for (let gx = cx - 1; gx <= cx + 1; gx++) {
          const cell = part.outdoorNodeGrid.get((gy << 10) | gx);
          if (!cell) continue;
          for (let i = 0; i < cell.length; i++) checkNodeHit(cell[i]);
        }
      }
    }

    // Dispatch whichever hit target (Enemy, NPC, or Node) had the best visual sprite hit score
    if (bestEnemy && bestEnemyScore <= bestNpcScore && bestEnemyScore <= bestNodeScore) {
      pendingBuildingEnterRef.current = null;
      pendingZonePortalRef.current = null;
      pendingNpcTalkRef.current = null;
      pendingNodeHarvestRef.current = null;
      if ((bestEnemy.disposition ?? 'hostile') === 'friendly' && !bestEnemy.provoked) {
        if (Math.hypot(bestEnemy.x - p.x, bestEnemy.y - p.y) <= 2.8) {
          interactWithFriendlyCreature(bestEnemy);
        } else {
          p.targetX = bestEnemy.x;
          p.targetY = bestEnemy.y;
        }
        return;
      }
      lockedEnemyIdRef.current = bestEnemy.id;
      const usingBow = p.equipment.weapon?.visuals?.archetype === 'bow';
      const engageDist = usingBow ? 10.5 : 2.3;
      holdActionRef.current = { kind: 'melee', enemyId: bestEnemy.id };
      if (Math.hypot(bestEnemy.x - p.x, bestEnemy.y - p.y) <= engageDist) {
        performMeleeAttack(false);
      } else {
        p.targetX = bestEnemy.x;
        p.targetY = bestEnemy.y;
      }
      return;
    }

    if (bestNpc && bestNpcScore <= bestNodeScore) {
      pendingBuildingEnterRef.current = null;
      pendingZonePortalRef.current = null;
      pendingNodeHarvestRef.current = null;
      if (bestNpc.provoked && !p.isDead) {
        pendingNpcTalkRef.current = null;
        holdActionRef.current = { kind: 'melee' };
        if (Math.hypot(bestNpc.x - p.x, bestNpc.y - p.y) <= 2.35) {
          performMeleeAttack(false);
        } else {
          p.targetX = bestNpc.x;
          p.targetY = bestNpc.y;
        }
        return;
      }
      if (Math.hypot(bestNpc.x - p.x, bestNpc.y - p.y) <= 3.2) {
        pendingNpcTalkRef.current = null;
        interactWithNpc(bestNpc);
      } else {
        pendingNpcTalkRef.current = bestNpc.id;
        p.targetX = bestNpc.x;
        p.targetY = bestNpc.y;
      }
      return;
    }

    if (bestNode) {
      const targetNode: WorldNode = bestNode;
      pendingBuildingEnterRef.current = null;
      pendingZonePortalRef.current = null;
      pendingNpcTalkRef.current = null;
      if (isResourceNodeKind(targetNode.kind)) {
        holdActionRef.current = { kind: 'gather', nodeId: targetNode.id };
      }
      if (Math.hypot(targetNode.x - p.x, targetNode.y - p.y) <= 3.0) {
        pendingNodeHarvestRef.current = null;
        harvestNode(targetNode);
      } else {
        pendingNodeHarvestRef.current = targetNode.id;
        p.targetX = targetNode.x;
        p.targetY = targetNode.y;
      }
      return;
    }

    // 4. Clicked Building exterior / doorway / ZonePortal OR indoor Exit Door
    if (activeBuilding) {
      if (Math.hypot(activeBuilding.exitDoorX - pos.wx, activeBuilding.exitDoorY - pos.wy) < 1.55) {
        if (Math.hypot(activeBuilding.exitDoorX - p.x, activeBuilding.exitDoorY - p.y) <= 2.5) {
          exitBuilding();
        } else {
          p.targetX = activeBuilding.exitDoorX;
          p.targetY = activeBuilding.exitDoorY;
        }
        return;
      }
    } else {
      for (const portal of zone.portals) {
        if (Math.hypot(portal.x - pos.wx, portal.y - pos.wy) < 2.3) {
          if (Math.hypot(portal.x - p.x, portal.y - p.y) <= 2.8) {
            travelViaPortal(portal);
          } else {
            pendingBuildingEnterRef.current = null;
            pendingZonePortalRef.current = portal.id;
            p.targetX = portal.x;
            p.targetY = portal.y;
          }
          return;
        }
      }
      const [roofOffX, roofOffY] = unrotateGrid(1.35, 1.35, cameraRotRef.current);
      for (const b of zone.buildings) {
        const hitBase =
          Math.abs(pos.wx - b.overworldX) <= 1.55 && Math.abs(pos.wy - b.overworldY) <= 1.55;
        const hitRoof =
          Math.abs(pos.wx + roofOffX - b.overworldX) <= 1.6 &&
          Math.abs(pos.wy + roofOffY - b.overworldY) <= 1.6;
        const hitDoor = Math.hypot(b.doorX - pos.wx, b.doorY - pos.wy) < 1.45;
        if (hitBase || hitRoof || hitDoor) {
          if (Math.hypot(b.doorX - p.x, b.doorY - p.y) <= 2.5) {
            enterBuilding(b);
          } else {
            pendingZonePortalRef.current = null;
            pendingBuildingEnterRef.current = b.id;
            p.targetX = b.doorX;
            p.targetY = b.doorY;
          }
          return;
        }
      }
      if (!p.isDead && p.treasureClues && p.treasureClues.length > 0) {
        const clickedClue = p.treasureClues.find(
          (c) => c.zoneId === zoneId && Math.hypot(c.x - pos.wx, c.y - pos.wy) < 1.85
        );
        if (clickedClue) {
          if (Math.hypot(clickedClue.x - p.x, clickedClue.y - p.y) <= 2.6) {
            digTreasureClue(clickedClue);
          } else {
            p.targetX = clickedClue.x;
            p.targetY = clickedClue.y;
          }
          return;
        }
      }
    }

    // 5. Click-to-move
    pendingBuildingEnterRef.current = null;
    pendingZonePortalRef.current = null;
    pendingNpcTalkRef.current = null;
    pendingNodeHarvestRef.current = null;
    if (activeBuilding) {
      p.targetX = Math.max(0.8, Math.min(activeBuilding.interiorMap.width - 1.8, pos.wx));
      p.targetY = Math.max(0.8, Math.min(activeBuilding.interiorMap.height - 0.8, pos.wy));
    } else {
      p.targetX = Math.max(0.5, Math.min(MAP_SIZE - 1.5, pos.wx));
      p.targetY = Math.max(0.5, Math.min(MAP_SIZE - 1.5, pos.wy));
    }
  };

  const handleCanvasMove = (e: React.MouseEvent<HTMLCanvasElement>) => {
    const pos = screenToWorld(e.clientX, e.clientY);
    if (pos) hoverWorldRef.current = { wx: pos.wx, wy: pos.wy };
  };

  const handleCanvasContextMenu = (e: React.MouseEvent<HTMLCanvasElement>) => {
    e.preventDefault();
    if (typeof document !== 'undefined' && document.activeElement instanceof HTMLElement) {
      if (document.activeElement !== canvasRef.current) {
        document.activeElement.blur();
      }
    }
    canvasRef.current?.focus();
    const pos = screenToWorld(e.clientX, e.clientY);
    if (!pos) return;
    hoverWorldRef.current = { wx: pos.wx, wy: pos.wy };

    const p = playerRef.current;
    if (p.isDead) return;

    const zoneId = currentZoneRef.current;
    const zone = worldRef.current.zones[zoneId];
    const interiorId = currentInteriorRef.current;

    const partCtx = scenePartitionRef.current[zoneId];
    const ctxEnemies = interiorId
      ? partCtx.interiorEnemies.get(interiorId) ?? []
      : partCtx.outdoorEnemies;
    for (const en of ctxEnemies) {
      if (en.dead) continue;
      const test = hitTestIsoSprite(pos, en.x, en.y, en.isBoss ? 34 : 26, en.isBoss ? 64 : 46, 14, 1.45);
      if (test.hit) {
        pendingBuildingEnterRef.current = null;
        pendingZonePortalRef.current = null;
        lockedEnemyIdRef.current = en.id;
        p.facing = en.x < p.x ? 'W' : 'E';
        const usingBow = p.equipment.weapon?.visuals?.archetype === 'bow';
        const engageDist = usingBow ? 10.5 : 2.3;
        holdActionRef.current = { kind: 'melee', enemyId: en.id };
        if (Math.hypot(en.x - p.x, en.y - p.y) <= engageDist) {
          performMeleeAttack(false);
        } else {
          p.targetX = en.x;
          p.targetY = en.y;
        }
        return;
      }
    }

    for (const npc of zone.npcs) {
      if (npc.dead || (npc.interiorId ?? null) !== interiorId) continue;
      const test = hitTestIsoSprite(pos, npc.x, npc.y, 26, 52, 14, 1.45);
      if (test.hit) {
        pendingBuildingEnterRef.current = null;
        pendingZonePortalRef.current = null;
        p.facing = npc.x < p.x ? 'W' : 'E';
        holdActionRef.current = { kind: 'melee' };
        if (Math.hypot(npc.x - p.x, npc.y - p.y) <= 2.3) {
          performMeleeAttack(false);
        } else {
          p.targetX = npc.x;
          p.targetY = npc.y;
        }
        return;
      }
    }
  };

  // Modal Handlers
  const handleSmelt = (rec: SmeltRecipe, count = 1) => {
    const batchCount = Math.max(1, Math.floor(count));
    const allowVault = forgeMode === 'anvil';
    let smelted = 0;
    for (let c = 0; c < batchCount; c++) {
      let canAfford = true;
      for (const inp of rec.inputs) {
        const invOwned = playerRef.current.inventory
          .filter((i) => i.templateId === inp.templateId)
          .reduce((a, b) => a + b.quantity, 0);
        const bankOwned =
          allowVault && playerRef.current.bankItems
            ? playerRef.current.bankItems
                .filter((i) => i.templateId === inp.templateId)
                .reduce((a, b) => a + b.quantity, 0)
            : 0;
        if (invOwned + bankOwned < inp.qty) {
          canAfford = false;
          break;
        }
      }
      if (!canAfford) break;
      for (const inp of rec.inputs) {
        consumeCraftingResourceQty(inp.templateId, inp.qty, allowVault);
      }
      addInventoryItem(createItemFromTemplate(rec.outputId, 1));
      smelted++;
    }
    if (smelted === 0) return;
    const smeltXp =
      rec.id === 'smelt_mithril'
        ? 1.55
        : rec.id === 'smelt_steel'
        ? 1.15
        : rec.id === 'smelt_iron'
        ? 0.75
        : 0.45;
    const smeltMinSkill = rec.id === 'smelt_mithril' ? 45 : rec.id === 'smelt_steel' ? 30 : rec.id === 'smelt_iron' ? 15 : 0;
    gainSkill('blacksmithing', Number((smeltXp * smelted).toFixed(2)), smeltMinSkill);
    advanceBountyProgress('craft', 'ingot', smelted);
    setStatusMessage(`Smelted ${smelted}x ${getItemDisplayName(rec.outputId)}.`);
    scheduleAutoSave();
    setHudTick((t) => t + 1);
  };

  const handleCraftSupply = (rec: FieldCraftRecipe, count = 1) => {
    const p = playerRef.current;
    if (p.skills[rec.skillUsed] < rec.minSkill) return;
    const batchCount = Math.max(1, Math.floor(count));
    const allowVault = forgeMode === 'anvil';
    let craftedBatches = 0;
    for (let c = 0; c < batchCount; c++) {
      let canAfford = true;
      for (const inp of rec.inputs) {
        const invOwned = p.inventory
          .filter((i) => i.templateId === inp.templateId)
          .reduce((acc, i) => acc + i.quantity, 0);
        const bankOwned =
          allowVault && p.bankItems
            ? p.bankItems
                .filter((i) => i.templateId === inp.templateId)
                .reduce((acc, i) => acc + i.quantity, 0)
            : 0;
        if (invOwned + bankOwned < inp.qty) {
          canAfford = false;
          break;
        }
      }
      if (!canAfford) break;
      for (const inp of rec.inputs) {
        consumeCraftingResourceQty(inp.templateId, inp.qty, allowVault);
      }
      addInventoryItem(createItemFromTemplate(rec.outputId, rec.outputQty));
      craftedBatches++;
    }
    if (craftedBatches === 0) return;
    const totalOut = rec.outputQty * craftedBatches;
    gainSkill(rec.skillUsed, Number((rec.xpGain * craftedBatches).toFixed(2)), rec.minSkill);
    advanceBountyProgress('craft', 'consumable', totalOut);
    setStatusMessage(`Crafted ${totalOut > 1 ? `${totalOut}x ` : ''}${rec.name}.`);
    scheduleAutoSave();
    setHudTick((t) => t + 1);
  };

  const handleCraftItem = (
    item: GameItem,
    consumedResources: { templateId: string; qty: number }[],
    skillUsed: 'blacksmithing' | 'tailoring',
    autoEquip: boolean
  ) => {
    const allowVault = forgeMode === 'anvil';
    for (const res of consumedResources) {
      consumeCraftingResourceQty(res.templateId, res.qty, allowVault);
    }
    const p = playerRef.current;
    p.itemsForged += 1;
    advanceBountyProgress('craft', 'ingot', 1);
    if (autoEquip && item.slot) {
      const prev = p.equipment[item.slot];
      if (prev) addInventoryItem(prev);
      p.equipment[item.slot] = item;
    } else {
      addInventoryItem(item);
    }
    const matTier = item.visuals?.material ? MATERIALS[item.visuals.material]?.tier ?? 1 : 1;
    const qualityXpBonus =
      (item.quality === 'Legendary'
        ? 1.6
        : item.quality === 'Masterwork'
        ? 0.9
        : item.quality === 'Fine'
        ? 0.45
        : 0) + (item.enchantment ? 0.55 : 0);
    const minSkill = Math.max(0, (matTier - 1) * 15);
    gainSkill(skillUsed, Number((0.75 + matTier * 0.4 + qualityXpBonus).toFixed(2)), minSkill);
    const craftFame =
      (item.quality === 'Legendary'
        ? 25
        : item.quality === 'Masterwork'
        ? 12
        : item.quality === 'Fine'
        ? 5
        : 2) + (item.enchantment ? 8 : 0);
    awardFame(craftFame, p.x, p.y - 0.6, craftFame < 5);
    const [minDmg, maxDmg] = getItemDamageRange(item);
    const statSummary =
      maxDmg > 0
        ? `${minDmg}–${maxDmg} DMG`
        : item.armor
        ? `${item.armor} DEF`
        : item.magicBonus
        ? `+${item.magicBonus} MAG`
        : '';
    const enchantNote = item.enchantment ? ` [${item.enchantment.label}]` : '';
    setStatusMessage(
      `Forged ${item.name} (${item.isSuperior ? `Superior ${item.quality}` : 'Standard'}${
        statSummary ? ` · ${statSummary}` : ''
      })${enchantNote}.`
    );
    scheduleAutoSave();
    setHudTick((t) => t + 1);
  };

  const handleEquipItem = (item: GameItem) => {
    const mappedSlot = normalizeEquipSlot(item.slot as string | undefined);
    if (!mappedSlot) return;
    item.slot = mappedSlot;
    const p = playerRef.current;
    const idx = p.inventory.findIndex((i) => i.id === item.id);
    if (idx === -1) return;
    p.inventory.splice(idx, 1);
    const prev = p.equipment[mappedSlot];
    if (prev) p.inventory.push(prev);
    p.equipment[mappedSlot] = item;
    syncEncumbranceStatus(true);
    sfx.equip();
    scheduleAutoSave();
    setHudTick((t) => t + 1);
  };

  const handleUnequipSlot = (slot: EquipSlot) => {
    const p = playerRef.current;
    const eq = p.equipment[slot];
    if (!eq) return;
    delete p.equipment[slot];
    p.inventory.push(eq);
    syncEncumbranceStatus(true);
    sfx.equip();
    scheduleAutoSave();
    setHudTick((t) => t + 1);
  };

  const handleDropItem = (itemId: string, qty = 1) => {
    const p = playerRef.current;
    const idx = p.inventory.findIndex((i) => i.id === itemId);
    if (idx === -1) return;
    const item = p.inventory[idx];
    if (item.category === 'quest') {
      setStatusMessage('Quest items cannot be discarded.');
      return;
    }
    const dropQty = Math.max(1, Math.min(item.quantity, qty));
    const droppedItem: GameItem =
      dropQty >= item.quantity
        ? item
        : {
            ...item,
            id: `${item.templateId}_${Date.now()}_${Math.random().toString(36).slice(2, 6)}`,
            quantity: dropQty,
          };
    if (dropQty >= item.quantity) {
      p.inventory.splice(idx, 1);
    } else {
      item.quantity -= dropQty;
    }
    lootRef.current.push({
      id: `drop_${Date.now()}_${Math.random().toString(36).slice(2, 6)}`,
      x: p.x,
      y: p.y,
      gold: 0,
      items: [droppedItem],
      ttl: 180,
      pickupCooldown: 4.0,
      zoneId: currentZoneRef.current,
      interiorId: currentInteriorRef.current,
    });
    sfx.click();
    addFloatText(
      p.x,
      p.y - 0.3,
      `Dropped ${item.name}${dropQty > 1 ? ` x${dropQty}` : ''}`,
      '#cbd0da'
    );
    setStatusMessage(
      `Dropped ${item.name}${dropQty > 1 ? ` x${dropQty}` : ''} on the ground (Press [F] to pick back up).`
    );
    syncEncumbranceStatus(true);
    scheduleAutoSave();
    setHudTick((t) => t + 1);
  };

  const handleUseConsumable = (item: GameItem) => {
    const p = playerRef.current;
    if (item.templateId === 'treasure_map') {
      const clue = generateTreasureClue(
        p.skills.cartography ?? 0,
        p.treasureClues ?? [],
        currentZoneRef.current
      );
      if (!p.treasureClues) p.treasureClues = [];
      p.treasureClues.push(clue);
      consumeInventoryQty(item.templateId, 1);
      sfx.landmark();
      gainSkill('cartography', 0.45);
      addFloatText(p.x, p.y - 0.35, `Charted: ${clue.title}!`, '#fbbf24');
      setStatusMessage(
        `Charted Treasure Clue: ${clue.title} in ${BIOME_META[clue.zoneId].name} near (${clue.x}, ${clue.y}) — marked with X on your Atlas [M].`
      );
      scheduleAutoSave();
      setHudTick((t) => t + 1);
      return;
    }
    if (item.templateId === 'leather_saddlebag') {
      const curTier = p.saddlebagTier ?? 0;
      if (curTier >= 3) {
        addFloatText(p.x, p.y - 0.3, 'Saddlebags already Tier III!', '#fbbf24');
        setStatusMessage('Pack Saddlebags are already upgraded to Tier III Master capacity (+54 lb).');
        return;
      }
      p.saddlebagTier = curTier + 1;
      consumeInventoryQty(item.templateId, 1);
      syncEncumbranceStatus(true);
      sfx.equip();
      gainSkill('tinkering', 0.55);
      addFloatText(p.x, p.y - 0.35, `Saddlebags Tier ${p.saddlebagTier} (+18 lb)!`, '#34d399');
      setStatusMessage(
        `Fitted Reinforced Saddlebag Tier ${p.saddlebagTier}: permanent +18 lb carry capacity (${getPlayerMaxCarryWeight(p)} lb total)!`
      );
      scheduleAutoSave();
      setHudTick((t) => t + 1);
      return;
    }
    if (item.templateId === 'repair_kit') {
      const eqDamaged = Object.values(p.equipment).filter(
        (it): it is GameItem =>
          !!it && typeof it.maxDurability === 'number' && (it.durability ?? it.maxDurability) < it.maxDurability
      );
      const packDamaged = p.inventory.filter(
        (it) =>
          it.category === 'equipment' &&
          typeof it.maxDurability === 'number' &&
          (it.durability ?? it.maxDurability) < it.maxDurability
      );
      const targets = eqDamaged.length > 0 ? eqDamaged : packDamaged;
      if (targets.length === 0) {
        addFloatText(p.x, p.y - 0.3, 'Gear already at 100%!', '#94a3b8');
        setStatusMessage('All equipped and carried gear is already at full durability.');
        return;
      }
      const repairAmt = 35 + Math.floor((p.skills.tinkering ?? 0) * 0.45);
      for (const tItem of targets) {
        const maxD = tItem.maxDurability ?? 50;
        tItem.durability = Math.min(maxD, (tItem.durability ?? maxD) + repairAmt);
      }
      consumeInventoryQty(item.templateId, 1);
      sfx.repair();
      gainSkill('tinkering', 0.65);
      addFloatText(p.x, p.y - 0.35, `Repaired ${targets.length} Gear!`, '#38bdf8');
      setStatusMessage(`Field-repaired ${targets.length} worn piece(s) (+${repairAmt} Durability).`);
      scheduleAutoSave();
      setHudTick((t) => t + 1);
      return;
    }
    if (item.templateId === 'campfire_kit') {
      if (currentInteriorRef.current) {
        addFloatText(p.x, p.y - 0.3, 'Pitch Campfire Outdoors!', '#fb923c');
        setStatusMessage('Step outdoors to pitch a Wilderness Campfire & Bedroll Kit.');
        return;
      }
      const zone = worldRef.current.zones[currentZoneRef.current];
      const campNode: WorldNode = {
        id: `campfire_${Date.now()}_${Math.random().toString(36).slice(2, 6)}`,
        kind: 'campfire',
        name: 'Deployed Campfire',
        x: Math.round(p.x * 10) / 10,
        y: Math.round((p.y + 0.55) * 10) / 10,
        hp: 999,
        maxHp: 999,
        respawnTimer: 0,
        biome: currentZoneRef.current,
        blocksMovement: false,
        ttl: 180,
      };
      zone.nodes.push(campNode);
      scenePartitionRef.current[currentZoneRef.current].outdoorNodes.push(campNode);
      invalidateNodeChunkCache(zone.nodes);
      consumeInventoryQty(item.templateId, 1);
      sfx.smelt();
      gainSkill('survival', 0.65);
      p.rest = Math.min(100, (p.rest ?? 100) + 35);
      addFloatText(p.x, p.y - 0.35, 'Pitched Campfire (3m)!', '#fb923c');
      setStatusMessage(
        'Pitched a Wilderness Campfire (lasts 3m). Stand near the flames for Warmth & Rest regen or press [F] to Cook/Smelt.'
      );
      scheduleAutoSave();
      setHudTick((t) => t + 1);
      return;
    }
    applyConsumableEffects(item);
    consumeInventoryQty(item.templateId, 1);
    scheduleAutoSave();
    setHudTick((t) => t + 1);
  };

  const handleRepairItem = (item: GameItem) => {
    const p = playerRef.current;
    const maxD = item.maxDurability ?? 50;
    if ((item.durability ?? maxD) >= maxD) return;
    const zone = worldRef.current.zones[currentZoneRef.current];
    const nearAnvil = zone.nodes.some(
      (n) =>
        n.kind === 'anvil_forge' &&
        (n.interiorId ?? null) === currentInteriorRef.current &&
        Math.hypot(n.x - p.x, n.y - p.y) <= 4.0
    );
    if (!nearAnvil && !consumeInventoryQty('repair_kit', 1)) {
      addFloatText(p.x, p.y - 0.3, 'Need Repair Kit or Anvil', '#fbbf24');
      setStatusMessage('Craft a Field Repair Kit [B] or stand near an Anvil Forge to repair.');
      return;
    }
    item.durability = maxD;
    sfx.repair();
    gainSkill(nearAnvil ? 'blacksmithing' : 'tinkering', 0.55);
    addFloatText(p.x, p.y - 0.3, `Repaired ${item.name}!`, '#38bdf8');
    setStatusMessage(`Restored ${item.name} to 100% durability (${maxD}/${maxD}).`);
    scheduleAutoSave();
    setHudTick((t) => t + 1);
  };

  const handleRepairAll = () => {
    const p = playerRef.current;
    const allGear: GameItem[] = [
      ...Object.values(p.equipment).filter((it): it is GameItem => !!it),
      ...p.inventory.filter((it) => it.category === 'equipment'),
    ];
    const damaged = allGear.filter(
      (it) => typeof it.maxDurability === 'number' && (it.durability ?? it.maxDurability) < it.maxDurability
    );
    if (damaged.length === 0) return;
    if (forgeMode === 'field' && !consumeInventoryQty('repair_kit', 1)) {
      setStatusMessage('Craft a Field Repair Kit or visit an Anvil Forge for free repairs.');
      return;
    }
    for (const g of damaged) {
      g.durability = g.maxDurability;
    }
    if (forgeMode === 'anvil') {
      sfx.forge();
      gainSkill('blacksmithing', 0.65);
      setStatusMessage(`Anvil-repaired ${damaged.length} item(s) to full durability!`);
    } else {
      sfx.repair();
      gainSkill('tinkering', 0.65);
      setStatusMessage(`Field-repaired ${damaged.length} item(s) using a Repair Kit!`);
    }
    scheduleAutoSave();
    setHudTick((t) => t + 1);
  };

  const handleToggleLockItem = useCallback(
    (itemId: string) => {
      const p = playerRef.current;
      const invItem = p.inventory.find((i) => i.id === itemId);
      if (invItem) {
        invItem.locked = !invItem.locked;
      } else if (p.bankItems) {
        const bankItem = p.bankItems.find((i) => i.id === itemId);
        if (bankItem) bankItem.locked = !bankItem.locked;
      }
      sfx.click();
      scheduleAutoSave();
      setHudTick((t) => t + 1);
    },
    [scheduleAutoSave]
  );

  const handleSalvageItem = (item: GameItem) => {
    if (item.locked) {
      setStatusMessage(`${item.name} is locked (★). Unlock it before salvaging.`);
      return;
    }
    const p = playerRef.current;
    const idx = p.inventory.findIndex((i) => i.id === item.id);
    if (idx === -1) return;
    p.inventory.splice(idx, 1);
    const res = rollGearSalvage(item);
    for (const matItem of res.items) {
      addInventoryItem(matItem);
    }
    sfx.smelt();
    gainSkill(res.skillId, res.xpGain);
    syncEncumbranceStatus(true);
    const matNames = res.items.map((m) => `${m.quantity}x ${m.name}`).join(', ');
    addFloatText(p.x, p.y - 0.35, `Salvaged: ${matNames}`, '#fbbf24');
    setStatusMessage(`Salvaged ${item.name} into ${matNames}.`);
    scheduleAutoSave();
    setHudTick((t) => t + 1);
  };

  const handleSalvageBatch = (items: GameItem[]) => {
    const p = playerRef.current;
    let count = 0;
    for (const target of items) {
      if (target.locked) continue;
      const idx = p.inventory.findIndex((i) => i.id === target.id);
      if (idx === -1) continue;
      const [removed] = p.inventory.splice(idx, 1);
      const res = rollGearSalvage(removed);
      for (const matItem of res.items) {
        addInventoryItem(matItem);
      }
      gainSkill(res.skillId, res.xpGain);
      count++;
    }
    if (count === 0) return;
    sfx.smelt();
    syncEncumbranceStatus(true);
    addFloatText(p.x, p.y - 0.35, `Salvaged ${count} Gear!`, '#fbbf24');
    setStatusMessage(`Batch-salvaged ${count} unlocked standard equipment piece(s) into raw materials.`);
    scheduleAutoSave();
    setHudTick((t) => t + 1);
  };

  const handleIdentifyRelic = (item: GameItem) => {
    const p = playerRef.current;
    const idx = p.inventory.findIndex((i) => i.id === item.id);
    if (idx === -1 || !item.isUnidentified) return;
    const res = identifyRelicItem(item, p.skills.runecraft ?? 0);
    p.inventory[idx] = res.identified;
    sfx.alchemy();
    gainSkill('runecraft', res.xpGain);
    addFloatText(p.x, p.y - 0.4, `Identified: ${res.identified.name}!`, '#c084fc');
    setStatusMessage(`Relic Unsealed: ${res.identified.name} (${res.identified.quality ?? 'Standard'})!`);
    scheduleAutoSave();
    setHudTick((t) => t + 1);
  };

  const handleEtchRune = (slot: EquipSlot, runeId: string) => {
    const p = playerRef.current;
    const rec = RUNE_ETCH_RECIPES.find((r) => r.id === runeId);
    const target = p.equipment[slot];
    if (!rec || !target || (p.skills.runecraft ?? 0) < rec.minRunecraft) return;
    const hasStone = p.inventory.some((i) => i.templateId === 'blank_runestone' && i.quantity >= 1);
    const hasExtra = rec.extraReagent
      ? p.inventory
          .filter((i) => i.templateId === rec.extraReagent!.templateId)
          .reduce((s, i) => s + i.quantity, 0) >= rec.extraReagent.qty
      : true;
    if (!hasStone || !hasExtra) return;
    consumeInventoryQty('blank_runestone', 1);
    if (rec.extraReagent) consumeInventoryQty(rec.extraReagent.templateId, rec.extraReagent.qty);

    if (target.enchantment) {
      const prev = target.enchantment;
      if (prev.minDmgBonus && target.minDamage) target.minDamage = Math.max(1, target.minDamage - prev.minDmgBonus);
      if (prev.maxDmgBonus && target.maxDamage) target.maxDamage = Math.max(1, target.maxDamage - prev.maxDmgBonus);
      if (prev.armorBonus && target.armor) target.armor = Math.max(0, target.armor - prev.armorBonus);
      if (prev.magicBonus && target.magicBonus) target.magicBonus = Math.max(0, target.magicBonus - prev.magicBonus);
      if (prev.critBonus && target.critBonus) target.critBonus = Math.max(0, Number((target.critBonus - prev.critBonus).toFixed(3)));
      if (prev.speedBonus && target.speedMod) target.speedMod = Number((target.speedMod - prev.speedBonus).toFixed(2));
      if (prev.durabilityBonus && target.maxDurability) {
        target.maxDurability = Math.max(20, target.maxDurability - prev.durabilityBonus);
        target.durability = Math.min(target.durability ?? target.maxDurability, target.maxDurability);
      }
      if (target.name.endsWith(` ${prev.suffix}`)) {
        target.name = target.name.slice(0, -(prev.suffix.length + 1));
      }
    }

    const enc = rec.enchantment;
    if (enc.minDmgBonus) target.minDamage = (target.minDamage ?? target.damage ?? 4) + enc.minDmgBonus;
    if (enc.maxDmgBonus) target.maxDamage = (target.maxDamage ?? target.damage ?? 6) + enc.maxDmgBonus;
    if (target.maxDamage) target.damage = target.maxDamage;
    if (enc.armorBonus) target.armor = (target.armor ?? 0) + enc.armorBonus;
    if (enc.magicBonus) target.magicBonus = (target.magicBonus ?? 0) + enc.magicBonus;
    if (enc.critBonus) target.critBonus = Number(((target.critBonus ?? 0) + enc.critBonus).toFixed(3));
    if (enc.speedBonus) target.speedMod = Number(((target.speedMod ?? 1.0) + enc.speedBonus).toFixed(2));
    if (enc.durabilityBonus) {
      target.maxDurability = (target.maxDurability ?? 60) + enc.durabilityBonus;
      target.durability = (target.durability ?? target.maxDurability) + enc.durabilityBonus;
    }
    target.enchantment = enc;
    target.name = `${target.name} ${enc.suffix}`;
    if (target.visuals) target.visuals.style = 'runed';

    sfx.alchemy();
    gainSkill('runecraft', Number((0.95 + rec.minRunecraft * 0.025).toFixed(2)), rec.minRunecraft);
    setStatusMessage(`Etched ${rec.name} onto ${target.name} (${enc.label}).`);
    scheduleAutoSave();
    setHudTick((t) => t + 1);
  };

  const handleDepositBank = (itemId: string, qty: number) => {
    const p = playerRef.current;
    const idx = p.inventory.findIndex((i) => i.id === itemId);
    if (idx === -1) return;
    const item = p.inventory[idx];
    if (item.category === 'quest') return;
    const moveQty = Math.max(1, Math.min(item.quantity, qty));
    if (!p.bankItems) p.bankItems = [];

    if (item.stackable) {
      const existing = p.bankItems.find((b) => b.templateId === item.templateId);
      if (existing) {
        existing.quantity += moveQty;
      } else {
        p.bankItems.push({ ...item, id: `bank_${item.templateId}_${Date.now()}`, quantity: moveQty });
      }
    } else {
      p.bankItems.push(item);
    }

    if (moveQty >= item.quantity) {
      p.inventory.splice(idx, 1);
    } else {
      item.quantity -= moveQty;
    }
    sfx.click();
    syncEncumbranceStatus(true);
    scheduleAutoSave();
    setHudTick((t) => t + 1);
  };

  const handleWithdrawBank = (itemId: string, qty: number) => {
    const p = playerRef.current;
    if (!p.bankItems) return;
    const idx = p.bankItems.findIndex((i) => i.id === itemId);
    if (idx === -1) return;
    const item = p.bankItems[idx];
    const moveQty = Math.max(1, Math.min(item.quantity, qty));

    if (item.stackable) {
      addInventoryItem({ ...item, id: `${item.templateId}_${Date.now()}_${Math.random().toString(36).slice(2, 5)}`, quantity: moveQty });
    } else {
      addInventoryItem(item);
    }

    if (moveQty >= item.quantity) {
      p.bankItems.splice(idx, 1);
    } else {
      item.quantity -= moveQty;
    }
    sfx.click();
    scheduleAutoSave();
    setHudTick((t) => t + 1);
  };

  const handleClaimFishingMilestone = (speciesGoal: number) => {
    const p = playerRef.current;
    const ms = FISHING_MILESTONES.find((m) => m.speciesGoal === speciesGoal);
    if (!ms) return;
    if (!p.fishingStats) p.fishingStats = createInitialFishingStats();
    const claimed = p.fishingStats.claimedMilestones ?? [];
    const caughtCount = Object.keys(p.fishingStats.species).length;
    if (claimed.includes(speciesGoal) || caughtCount < speciesGoal) return;
    p.fishingStats.claimedMilestones = [...claimed, speciesGoal];
    p.gold += ms.rewardGold;
    addInventoryItem(createItemFromTemplate(ms.rewardItem, ms.rewardQty));
    awardFame(ms.rewardFame, p.x, p.y - 0.5, false);
    gainSkill('fishing', 1.25);
    sfx.chest();
    setStatusMessage(`Claimed Angler Milestone "${ms.label}": +${ms.rewardGold}g & ${ms.rewardQty}x Supply!`);
    scheduleAutoSave();
    setHudTick((t) => t + 1);
  };

  const handleClaimContract = (contractId: string) => {
    const p = playerRef.current;
    const c = p.contracts?.find((ct) => ct.id === contractId);
    if (!c || !c.completed || c.claimed) return;
    c.claimed = true;
    p.gold += c.rewardGold;
    p.reputation = (p.reputation ?? 0) + c.rewardRep;
    awardFame(c.rewardFame, p.x, p.y - 0.5, false);
    gainSkill(c.rewardSkill, c.rewardXp);
    sfx.coin();
    setStatusMessage(
      `Bounty Claimed (${c.title}): +${c.rewardGold}g, +${c.rewardFame} Fame, +${c.rewardRep} Rep & ${getSkillDisplayName(c.rewardSkill)} XP!`
    );
    scheduleAutoSave();
    setHudTick((t) => t + 1);
  };

  const handleRefreshContracts = () => {
    const p = playerRef.current;
    p.contracts = rollBountyContracts();
    sfx.click();
    setStatusMessage('Posted a fresh set of Guild Bounty Contracts.');
    scheduleAutoSave();
    setHudTick((t) => t + 1);
  };

  const handleDepositAllMaterials = () => {
    const p = playerRef.current;
    if (!p.bankItems) p.bankItems = [];
    let movedStacks = 0;
    for (let idx = p.inventory.length - 1; idx >= 0; idx--) {
      const item = p.inventory[idx];
      if (item.locked || item.category !== 'resource') continue;
      if (item.stackable) {
        const existing = p.bankItems.find((b) => b.templateId === item.templateId);
        if (existing) {
          existing.quantity += item.quantity;
        } else {
          p.bankItems.push({ ...item, id: `bank_${item.templateId}_${Date.now()}_${idx}` });
        }
      } else {
        p.bankItems.push(item);
      }
      p.inventory.splice(idx, 1);
      movedStacks++;
    }
    if (movedStacks === 0) return;
    sfx.click();
    syncEncumbranceStatus(true);
    setStatusMessage(`Stored ${movedStacks} unlocked crafting material stack(s) in your Guild Vault.`);
    scheduleAutoSave();
    setHudTick((t) => t + 1);
  };

  const handleDepositMatchingStacks = () => {
    const p = playerRef.current;
    if (!p.bankItems || p.bankItems.length === 0) return;
    const bankTemplateSet = new Set(p.bankItems.filter((b) => b.stackable).map((b) => b.templateId));
    let movedStacks = 0;
    for (let idx = p.inventory.length - 1; idx >= 0; idx--) {
      const item = p.inventory[idx];
      if (item.locked || !item.stackable || item.category === 'quest') continue;
      if (!bankTemplateSet.has(item.templateId)) continue;
      const existing = p.bankItems.find((b) => b.templateId === item.templateId);
      if (existing) {
        existing.quantity += item.quantity;
        p.inventory.splice(idx, 1);
        movedStacks++;
      }
    }
    if (movedStacks === 0) return;
    sfx.click();
    syncEncumbranceStatus(true);
    setStatusMessage(`Restocked ${movedStacks} matching stack(s) into your Guild Vault.`);
    scheduleAutoSave();
    setHudTick((t) => t + 1);
  };

  const handleBuyMarket = (templateId: string, unitPrice: number, qty = 1) => {
    const p = playerRef.current;
    const buyQty = Math.max(1, Math.floor(qty));
    const totalCost = unitPrice * buyQty;
    if (p.gold < totalCost) return;
    p.gold -= totalCost;
    addInventoryItem(createItemFromTemplate(templateId, buyQty));
    const curr = economyRef.current.supplyDemand[templateId] ?? 1.0;
    economyRef.current.supplyDemand[templateId] = Math.min(
      1.65,
      Number((curr + 0.04 * Math.min(5, buyQty)).toFixed(2))
    );
    gainSkill('mercantile', Number(((0.3 + Math.min(0.95, unitPrice / 160)) * Math.min(4, buyQty)).toFixed(2)));
    scheduleAutoSave();
    setHudTick((t) => t + 1);
  };

  const handleSellMarket = (itemId: string, unitPrice: number, qty = 1) => {
    const p = playerRef.current;
    const idx = p.inventory.findIndex((i) => i.id === itemId);
    if (idx === -1) return;
    const item = p.inventory[idx];
    if (item.locked) {
      setStatusMessage(`${item.name} is locked (★). Unlock it before selling.`);
      return;
    }
    const sellQty = Math.max(1, Math.min(item.quantity, Math.floor(qty)));
    p.gold += unitPrice * sellQty;
    const curr = economyRef.current.supplyDemand[item.templateId] ?? 1.0;
    economyRef.current.supplyDemand[item.templateId] = Math.max(
      0.6,
      Number((curr - 0.04 * Math.min(5, sellQty)).toFixed(2))
    );
    if (item.quantity > sellQty) {
      item.quantity -= sellQty;
    } else {
      p.inventory.splice(idx, 1);
    }
    syncEncumbranceStatus(true);
    gainSkill('mercantile', Number(((0.35 + Math.min(1.0, unitPrice / 150)) * Math.min(4, sellQty)).toFixed(2)));
    scheduleAutoSave();
    setHudTick((t) => t + 1);
  };

  const handleSellMarketBatch = (entries: { itemId: string; unitPrice: number; qty: number }[]) => {
    const p = playerRef.current;
    let totalGold = 0;
    let totalSold = 0;
    for (const entry of entries) {
      const idx = p.inventory.findIndex((i) => i.id === entry.itemId);
      if (idx === -1) continue;
      const item = p.inventory[idx];
      if (item.locked) continue;
      const sellQty = Math.max(1, Math.min(item.quantity, entry.qty));
      totalGold += entry.unitPrice * sellQty;
      totalSold += sellQty;
      const curr = economyRef.current.supplyDemand[item.templateId] ?? 1.0;
      economyRef.current.supplyDemand[item.templateId] = Math.max(0.6, Number((curr - 0.03).toFixed(2)));
      if (item.quantity > sellQty) {
        item.quantity -= sellQty;
      } else {
        p.inventory.splice(idx, 1);
      }
    }
    if (totalSold === 0) return;
    p.gold += totalGold;
    sfx.coin();
    syncEncumbranceStatus(true);
    gainSkill('mercantile', Number(Math.min(2.5, 0.25 * totalSold).toFixed(2)));
    setStatusMessage(`Bulk-sold ${totalSold} item(s) for +${totalGold}g.`);
    scheduleAutoSave();
    setHudTick((t) => t + 1);
  };

  const handleWaystoneFastTravel = useCallback(
    (targetZoneId: BiomeId, waystoneId: string) => {
      const p = playerRef.current;
      if (p.isDead) {
        setStatusMessage('Spirits cannot traverse the Waystone Aether network.');
        return;
      }
      const enc = getEncumbranceInfo(
        getInventoryWeight(p.inventory),
        getPlayerMaxCarryWeight(p),
        p.skills.athletics ?? 0
      );
      if (enc.tier === 'overburdened') {
        setStatusMessage('Cannot fast-travel while Overburdened (>100% Carry Weight).');
        return;
      }
      const targetZone = worldRef.current.zones[targetZoneId];
      const wsNode = targetZone?.nodes.find((n) => n.id === waystoneId && n.kind === 'waystone');
      if (!wsNode) return;
      if (!consumeInventoryQty('waystone_charge', 1)) {
        setStatusMessage('Requires 1 Waystone Aether-Charge (craftable in Field Supplies [B]).');
        return;
      }
      currentZoneRef.current = targetZoneId;
      currentInteriorRef.current = null;
      pendingBuildingEnterRef.current = null;
      pendingZonePortalRef.current = null;
      p.x = wsNode.x;
      p.y = wsNode.y + 1.1;
      p.targetX = null;
      p.targetY = null;
      setAutoMarchActive(false);
      const activeComp = p.companions?.find((c) => c.active);
      if (activeComp) {
        activeComp.x = p.x - 1.0;
        activeComp.y = p.y + 0.6;
        activeComp.aiState = 'idle';
      }
      projectilesRef.current = [];
      particlesRef.current = [];
      unlockRealm(targetZoneId);
      revealAround(p.x, p.y, 14, targetZoneId);
      sfx.heal();
      spawnParticles(p.x, p.y, '#38bdf8', 18);
      addFloatText(p.x, p.y - 0.4, `Waystone Travel: ${wsNode.name}`, '#38bdf8');
      setStatusMessage(`Traversed the Aether network to ${wsNode.name} (${BIOME_META[targetZoneId].name}).`);
      setMapOpen(false);
      scheduleAutoSave();
      setHudTick((t) => t + 1);
    },
    [addFloatText, consumeInventoryQty, revealAround, scheduleAutoSave, spawnParticles, unlockRealm]
  );

  const handleSetCustomWaypoint = useCallback(
    (wp: { zoneId: BiomeId; x: number; y: number; label?: string } | null) => {
      playerRef.current.customWaypoint = wp;
      if (!wp) {
        setAutoMarchActive(false);
        playerRef.current.targetX = null;
        playerRef.current.targetY = null;
      }
      sfx.click();
      scheduleAutoSave();
      setHudTick((t) => t + 1);
    },
    [scheduleAutoSave]
  );

  const handleToggleAutoMarch = useCallback(() => {
    const p = playerRef.current;
    if (!p.customWaypoint || p.customWaypoint.zoneId !== currentZoneRef.current) return;
    setAutoMarchActive((prev) => {
      const next = !prev;
      if (!next) {
        p.targetX = null;
        p.targetY = null;
      }
      return next;
    });
  }, []);

  const handleQuickRepairHud = useCallback(() => {
    const p = playerRef.current;
    const kit = p.inventory.find((i) => i.templateId === 'repair_kit');
    if (kit) {
      handleUseConsumable(kit);
    }
  }, []);

  const handleDialogueChoice = (choice: DialogueChoice) => {
    const p = playerRef.current;
    if (choice.effect) {
      const eff = choice.effect;
      if (eff.takeItem) consumeInventoryQty(eff.takeItem.templateId, eff.takeItem.quantity);
      if (eff.giveGold) {
        p.gold += eff.giveGold;
        sfx.coin();
      }
      if (eff.giveItem) {
        addInventoryItem(createItemFromTemplate(eff.giveItem.templateId, eff.giveItem.quantity));
      }
      if (eff.questId) {
        const q = questsRef.current.find((qu) => qu.id === eff.questId);
        if (q) {
          const wasDone = q.stage === 99;
          if (eff.completeQuest) q.stage = 99;
          else if (eff.setQuestStage !== undefined) q.stage = eff.setQuestStage;
          if (eff.branchChoice) q.branch = eff.branchChoice;
          setStatusMessage(`Quest Updated: ${q.title}`);
          if (eff.completeQuest && !wasDone) {
            awardFame(50, p.x, p.y - 0.6, false);
          }
        }
      }
      if (eff.marketShift) {
        for (const [k, delta] of Object.entries(eff.marketShift)) {
          const curr = economyRef.current.supplyDemand[k] ?? 1.0;
          economyRef.current.supplyDemand[k] = Math.max(0.6, Math.min(1.8, curr + delta));
        }
      }
      if (eff.unlockRumorId) {
        const list = p.knownRumors ?? (p.knownRumors = [...STARTER_RUMOR_IDS]);
        if (!list.includes(eff.unlockRumorId)) {
          list.push(eff.unlockRumorId);
          const rumor = RUMOR_ENTRIES.find((r) => r.id === eff.unlockRumorId);
          if (rumor) {
            addFloatText(p.x, p.y - 0.85, `Rumor: ${rumor.title}`, '#fbbf24');
            setStatusMessage(`New Rumor Recorded in Journal [J]: ${rumor.title}`);
            sfx.coin();
          }
        }
      }
      if (eff.unlockChronicleId) {
        unlockChronicle(eff.unlockChronicleId, !!eff.unlockRumorId);
      }
      if (eff.unlockRealmId) {
        unlockRealm(eff.unlockRealmId);
      }
    }

    if (choice.nextNodeId && dialogueState) {
      setDialogueState({ ...dialogueState, nodeId: choice.nextNodeId });
    } else {
      closeDialogue();
    }
    scheduleAutoSave();
    setHudTick((t) => t + 1);
  };

  // Stable callbacks for React.memo HUD components (D2)
  const handleOpenPanel = useCallback((panel: HudPanelType) => {
    setJournalSubView('quests');
    setPanelOpen(panel);
  }, []);
  const handleOpenPack = useCallback(() => setPanelOpen('pack'), []);
  const handleOpenSkillsPanel = useCallback(() => setPanelOpen('skills'), []);
  const handleOpenSpellsPanel = useCallback(() => setPanelOpen('spells'), []);
  const handleOpenCompanionsPanel = useCallback(() => setPanelOpen('companions'), []);
  const handleOpenForge = useCallback(() => setForgeMode('field'), []);
  const handleOpenMap = useCallback(() => setMapOpen(true), []);
  const handleOpenSettings = useCallback(() => setSettingsOpen(true), []);
  const handleCloseSettings = useCallback(() => setSettingsOpen(false), []);
  const handleSaveGameBtn = useCallback(() => saveGame(false), [saveGame]);
  const handleToggleMusic = useCallback(() => {
    setMusicOn((prev) => {
      const next = !prev;
      sfx.setMusicEnabled(next);
      return next;
    });
  }, []);
  const handleToggleMuted = useCallback(() => {
    setMuted((prev) => {
      const next = !prev;
      sfx.setMuted(next);
      return next;
    });
  }, []);
  const handleOpenExitConfirm = useCallback(() => setExitConfirmOpen(true), []);
  const handleResetCamera = useCallback(() => {
    cameraRotRef.current = 0;
    cameraZoomRef.current = 1;
    hoverWorldRef.current = null;
    scheduleAutoSave();
    setHudTick((t) => t + 1);
  }, [scheduleAutoSave]);
  const handleCycleCompanionStance = useCallback(
    (companionId: string, nextStance: CompanionStance) => {
      handleSetCompanionStance(companionId, nextStance);
      canvasRef.current?.focus();
    },
    [handleSetCompanionStance]
  );
  const handleDualGather = useCallback(() => {
    const node = nearbyNodeRef.current;
    if (!node) return;
    if (isResourceNodeKind(node.kind)) {
      holdActionRef.current = { kind: 'gather', nodeId: node.id };
    }
    harvestNode(node);
    canvasRef.current?.focus();
  }, [harvestNode]);
  const handleDualTalk = useCallback(() => {
    const npc = nearbyNpcRef.current;
    if (!npc) return;
    interactWithNpc(npc);
    canvasRef.current?.focus();
  }, [interactWithNpc]);
  const handlePrimaryInteract = useCallback(() => {
    const pCurr = playerRef.current;
    const node = nearbyNodeRef.current;
    if (
      !pCurr.isDead &&
      !nearbyCorpseRef.current &&
      !nearbyNpcRef.current &&
      node &&
      isResourceNodeKind(node.kind)
    ) {
      holdActionRef.current = { kind: 'gather', nodeId: node.id };
      harvestNode(node);
    } else {
      interactNearest();
    }
    canvasRef.current?.focus();
  }, [harvestNode, interactNearest]);
  const handleContextualTame = useCallback(() => {
    performTame();
    canvasRef.current?.focus();
  }, [performTame]);
  const handleMeleeHoldStart = useCallback(
    (power: boolean) => {
      holdActionRef.current = { kind: power ? 'power' : 'melee' };
      performMeleeAttack(power);
      canvasRef.current?.focus();
    },
    [performMeleeAttack]
  );
  const handleCastSpellFocus = useCallback(() => {
    performArcaneBolt();
    canvasRef.current?.focus();
  }, [performArcaneBolt]);
  const handleCastSpecificSpellFocus = useCallback(
    (spellId: SpellId) => {
      performArcaneBolt(spellId);
      canvasRef.current?.focus();
    },
    [performArcaneBolt]
  );
  const handleCycleSpellFocus = useCallback(() => {
    handleCycleActiveSpell();
    canvasRef.current?.focus();
  }, [handleCycleActiveSpell]);
  const handleInteractNearestFocus = useCallback(() => {
    interactNearest();
    canvasRef.current?.focus();
  }, [interactNearest]);
  const handlePerformDodgeFocus = useCallback(() => {
    performDodge();
    canvasRef.current?.focus();
  }, [performDodge]);
  const handleUseQuickConsumableFocus = useCallback(
    (kind: 'bandage' | 'healing_potion') => {
      useQuickConsumable(kind);
      canvasRef.current?.focus();
    },
    [useQuickConsumable]
  );
  const handleUseBestFoodFocus = useCallback(() => {
    useBestFood();
    canvasRef.current?.focus();
  }, [useBestFood]);
  const handleUseBestDrinkFocus = useCallback(() => {
    useBestDrink();
    canvasRef.current?.focus();
  }, [useBestDrink]);
  const handlePerformRestFocus = useCallback(
    (mode: 'quick' | 'dawn' | 'dusk' | 'night' = 'quick') => {
      performRest(mode);
      canvasRef.current?.focus();
    },
    [performRest]
  );
  const handleSwapLoadoutFocus = useCallback(() => {
    performSwapLoadout();
    canvasRef.current?.focus();
  }, [performSwapLoadout]);
  const handleBlockStart = useCallback(() => {
    touchBlockingRef.current = true;
    setTouchBlockingUI(true);
  }, []);
  const handleBlockEnd = useCallback(() => {
    touchBlockingRef.current = false;
    setTouchBlockingUI(false);
  }, []);
  const updateJoystickFromClient = useCallback((clientX: number, clientY: number) => {
    const base = joystickBaseRef.current;
    if (!base) return;
    const rect = base.getBoundingClientRect();
    const cx = rect.left + rect.width / 2;
    const cy = rect.top + rect.height / 2;
    const maxR = rect.width * 0.38;
    let dx = clientX - cx;
    let dy = clientY - cy;
    const dist = Math.hypot(dx, dy);
    if (dist > maxR && dist > 0) {
      dx = (dx / dist) * maxR;
      dy = (dy / dist) * maxR;
    }
    joystickRef.current = {
      active: true,
      x: dx / maxR,
      y: dy / maxR,
    };
    if (joystickKnobRef.current) {
      joystickKnobRef.current.style.transform = `translate3d(${dx}px, ${dy}px, 0)`;
    }
  }, []);
  const resetJoystick = useCallback(() => {
    joystickPointerIdRef.current = null;
    joystickRef.current = { active: false, x: 0, y: 0 };
    if (joystickKnobRef.current) {
      joystickKnobRef.current.style.transform = 'translate3d(0px, 0px, 0)';
    }
  }, []);
  const handleJoystickPointerDown = useCallback(
    (e: React.PointerEvent<HTMLDivElement>) => {
      e.preventDefault();
      e.stopPropagation();
      joystickPointerIdRef.current = e.pointerId;
      e.currentTarget.setPointerCapture(e.pointerId);
      updateJoystickFromClient(e.clientX, e.clientY);
    },
    [updateJoystickFromClient]
  );
  const handleJoystickPointerMove = useCallback(
    (e: React.PointerEvent<HTMLDivElement>) => {
      if (joystickPointerIdRef.current !== e.pointerId) return;
      e.preventDefault();
      updateJoystickFromClient(e.clientX, e.clientY);
    },
    [updateJoystickFromClient]
  );
  const handleJoystickPointerUp = useCallback(
    (e: React.PointerEvent<HTMLDivElement>) => {
      if (joystickPointerIdRef.current !== e.pointerId) return;
      resetJoystick();
    },
    [resetJoystick]
  );

  const recalcDebugPlayerBounds = (pl: PlayerState) => {
    const buffBonus = getEffectiveBuffModifiers(pl.activeBuffs, false).maxHpBonus;
    pl.maxHp = 100 + Math.floor((pl.skills.swordsmanship + pl.skills.parrying) * 0.8) + buffBonus;
    pl.maxMp = 50 + Math.floor(pl.skills.magery * 1.2);
    pl.maxStamina = 100 + Math.floor(pl.skills.tactics * 0.6);
    pl.hp = Math.min(pl.hp, pl.maxHp);
    pl.mp = Math.min(pl.mp, pl.maxMp);
    pl.stamina = Math.min(pl.stamina, pl.maxStamina);
    syncEncumbranceStatus(false);
  };

  const debugBridge: DebugBridge = {
    inGame: screen === 'PLAYING',
    timeOfDay: timeOfDayRef.current,
    dayCount: dayCountRef.current,
    weather: weatherRef.current,
    freezeTime: debugFreezeTimeRef.current,
    zoneId: currentZoneRef.current,
    playerSnapshot:
      screen === 'PLAYING'
        ? {
            hp: playerRef.current.hp,
            maxHp: playerRef.current.maxHp,
            mp: playerRef.current.mp,
            maxMp: playerRef.current.maxMp,
            stamina: playerRef.current.stamina,
            maxStamina: playerRef.current.maxStamina,
            gold: playerRef.current.gold,
            fame: playerRef.current.fame ?? 0,
            reputation: playerRef.current.reputation ?? 0,
            hunger: playerRef.current.hunger,
            hydration: playerRef.current.hydration,
            rest: playerRef.current.rest,
            saddlebagTier: playerRef.current.saddlebagTier ?? 0,
            skills: { ...playerRef.current.skills },
          }
        : null,
    onSetTimeOfDay: (tod) => {
      timeOfDayRef.current = ((tod % 1) + 1) % 1;
      sfx.updateAmbience(timeOfDayRef.current, {
        biome: currentZoneRef.current,
        isIndoors: !!currentInteriorRef.current,
        isDead: playerRef.current.isDead,
        paused: pausedRef.current,
        weather: weatherRef.current,
      });
      setHudTick((t) => t + 1);
    },
    onToggleFreezeTime: (freeze) => {
      debugFreezeTimeRef.current = freeze;
      setHudTick((t) => t + 1);
    },
    onSetWeather: (w) => {
      weatherRef.current = w;
      weatherTimerRef.current = 120;
      sfx.updateAmbience(timeOfDayRef.current, {
        biome: currentZoneRef.current,
        isIndoors: !!currentInteriorRef.current,
        isDead: playerRef.current.isDead,
        paused: pausedRef.current,
        weather: w,
      });
      setStatusMessage(`[Debug] Weather set to ${BIOME_WEATHER_META[w].label}.`);
      setHudTick((t) => t + 1);
    },
    onSetSkillLevel: (skillId, level) => {
      const pl = playerRef.current;
      const clamped = Math.max(0, Math.min(100, Number(level.toFixed(1))));
      pl.skills[skillId] = clamped;
      pl.skillXp[skillId] = 0;
      recalcDebugPlayerBounds(pl);
      scheduleAutoSave();
      setHudTick((t) => t + 1);
    },
    onSetAllSkills: (level) => {
      const pl = playerRef.current;
      const clamped = Math.max(0, Math.min(100, Number(level.toFixed(1))));
      (Object.keys(pl.skills) as SkillId[]).forEach((k) => {
        pl.skills[k] = clamped;
        pl.skillXp[k] = 0;
      });
      recalcDebugPlayerBounds(pl);
      sfx.previewSfx(() => sfx.skillUp());
      setStatusMessage(`[Debug] All skills set to ${clamped}.`);
      scheduleAutoSave();
      setHudTick((t) => t + 1);
    },
    onPatchPlayerVitals: (patch) => {
      const pl = playerRef.current;
      if (typeof patch.hp === 'number') pl.hp = Math.max(1, Math.min(pl.maxHp, patch.hp));
      if (typeof patch.mp === 'number') pl.mp = Math.max(0, Math.min(pl.maxMp, patch.mp));
      if (typeof patch.stamina === 'number') {
        pl.stamina = Math.max(0, Math.min(pl.maxStamina, patch.stamina));
      }
      if (typeof patch.gold === 'number') pl.gold = Math.max(0, Math.round(patch.gold));
      if (typeof patch.fame === 'number') pl.fame = Math.max(0, Math.round(patch.fame));
      if (typeof patch.reputation === 'number') {
        pl.reputation = Math.max(-100, Math.min(500, Math.round(patch.reputation)));
      }
      if (typeof patch.hunger === 'number') pl.hunger = Math.max(0, Math.min(100, patch.hunger));
      if (typeof patch.hydration === 'number') {
        pl.hydration = Math.max(0, Math.min(100, patch.hydration));
      }
      if (typeof patch.rest === 'number') pl.rest = Math.max(0, Math.min(100, patch.rest));
      if (typeof patch.saddlebagTier === 'number') {
        pl.saddlebagTier = Math.max(0, Math.min(3, Math.floor(patch.saddlebagTier)));
        syncEncumbranceStatus(false);
      }
      scheduleAutoSave();
      setHudTick((t) => t + 1);
    },
    onFullRestore: () => {
      const pl = playerRef.current;
      recalcDebugPlayerBounds(pl);
      pl.isDead = false;
      pl.hp = pl.maxHp;
      pl.mp = pl.maxMp;
      pl.stamina = pl.maxStamina;
      pl.hunger = 100;
      pl.hydration = 100;
      pl.rest = 100;
      sfx.previewSfx(() => sfx.heal());
      setStatusMessage('[Debug] Vitals and survival needs fully restored.');
      scheduleAutoSave();
      setHudTick((t) => t + 1);
    },
    onGiveItem: (templateId, qty = 1) => {
      const pl = playerRef.current;
      const item = createItemFromTemplate(templateId, qty);
      addInventoryItem(item);
      sfx.previewSfx(() => sfx.coin());
      setStatusMessage(`[Debug] Added ${qty}x ${item.name} to pack.`);
      addFloatText(pl.x, pl.y - 0.35, `+${qty} ${item.name}`, '#38bdf8');
      scheduleAutoSave();
      setHudTick((t) => t + 1);
    },
    onGiveCraftedGear: (archetype, materialId, craftSkillLevel) => {
      const bp = FORGE_BLUEPRINTS.find((b) => b.archetype === archetype);
      if (!bp) return;
      const pl = playerRef.current;
      const res = rollCraftedEquipment({
        bp,
        materialId,
        style: 'runed',
        trim: 'gold',
        dyeColor: '#c89b3c',
        skillLevel: craftSkillLevel,
        crafterName: 'Debug Forge',
      });
      addInventoryItem(res.item);
      sfx.previewSfx(() => sfx.forge());
      setStatusMessage(`[Debug] Spawned ${res.item.name} in pack.`);
      addFloatText(pl.x, pl.y - 0.35, `Spawned ${res.item.name}`, '#fbbf24');
      scheduleAutoSave();
      setHudTick((t) => t + 1);
    },
    onTeleportZone: (zoneId) => {
      const fromZone = currentZoneRef.current;
      if (zoneId === 'valenford') {
        travelViaPortal({
          id: 'debug_warp_valenford',
          x: 0,
          y: 0,
          fromZone,
          toZone: 'valenford',
          targetX: PLAYER_SPAWN.x,
          targetY: PLAYER_SPAWN.y,
          label: 'Valenford',
          direction: 'S',
        });
        return;
      }
      let targetX = 190;
      let targetY = 190;
      outer: for (const zKey of BIOME_ORDER) {
        for (const pr of worldRef.current.zones[zKey].portals) {
          if (pr.toZone === zoneId) {
            targetX = pr.targetX;
            targetY = pr.targetY;
            break outer;
          }
        }
      }
      travelViaPortal({
        id: `debug_warp_${zoneId}`,
        x: 0,
        y: 0,
        fromZone,
        toZone: zoneId,
        targetX,
        targetY,
        label: BIOME_META[zoneId].name,
        direction: 'S',
      });
    },
    onUnlockAllSpells: () => {
      const pl = playerRef.current;
      pl.knownSpells = SPELLS.map((s) => s.id);
      sfx.previewSfx(() => sfx.cast());
      setStatusMessage(`[Debug] Unlocked all ${SPELLS.length} spells in Grimoire.`);
      scheduleAutoSave();
      setHudTick((t) => t + 1);
    },
    onRevealZoneMap: () => {
      const zId = currentZoneRef.current;
      const grid = exploredByZoneRef.current[zId];
      if (grid) {
        for (let y = 0; y < grid.length; y++) {
          grid[y].fill(true);
        }
        minimapZoneReadyRef.current.delete(zId);
      }
      sfx.previewSfx(() => sfx.landmark());
      setStatusMessage(`[Debug] Revealed full Atlas for ${BIOME_META[zId].name}.`);
      scheduleAutoSave();
      setHudTick((t) => t + 1);
    },
    onRepairAllGear: () => {
      const pl = playerRef.current;
      const allGear: GameItem[] = [
        ...Object.values(pl.equipment).filter((it): it is GameItem => !!it),
        ...pl.inventory.filter((it) => it.category === 'equipment'),
      ];
      let count = 0;
      for (const it of allGear) {
        if (typeof it.maxDurability === 'number' && (it.durability ?? it.maxDurability) < it.maxDurability) {
          it.durability = it.maxDurability;
          count++;
        }
      }
      sfx.previewSfx(() => sfx.repair());
      setStatusMessage(
        count > 0
          ? `[Debug] Repaired ${count} damaged item(s) to 100% durability.`
          : '[Debug] All equipped & carried gear is already at 100% durability.'
      );
      scheduleAutoSave();
      setHudTick((t) => t + 1);
    },
    onReplayCutscene: () => {
      setSettingsOpen(false);
      setShowOpeningCutscene(true);
    },
  };

  if (screen === 'TITLE') {
    return (
      <>
        {showOpeningCutscene && (
          <OpeningCutscene onComplete={() => setShowOpeningCutscene(false)} />
        )}
        <TitleScreen
          hasSave={hasSave}
          onStartNew={handleStartNew}
          onLoadSave={handleLoadSave}
          onOpenSettings={handleOpenSettings}
          onReplayIntro={() => setShowOpeningCutscene(true)}
        />
        <SettingsModal
          isOpen={settingsOpen}
          settings={settings}
          onUpdateSettings={handleUpdateSettings}
          onResetDefaults={handleResetDefaults}
          onClose={handleCloseSettings}
          debug={debugBridge}
        />
      </>
    );
  }

  const p = playerRef.current;
  const activeZoneId = currentZoneRef.current;
  const activeZone = worldRef.current.zones[activeZoneId];
  const activePart = scenePartitionRef.current[activeZoneId];
  const activeInteriorId = currentInteriorRef.current;
  const activeBuilding = activeInteriorId
    ? activePart.buildingsByInterior.get(activeInteriorId) ?? null
    : null;
  const displayCoordX = activeBuilding ? overworldReturnPosRef.current.x : p.x;
  const displayCoordY = activeBuilding ? overworldReturnPosRef.current.y : p.y;
  const biomeLabel = activeBuilding ? activeBuilding.name : BIOME_META[activeZoneId].name;

  // Detect closest nearby interactables for contextual buttons (strictly matching interactNearest ranges & spatial grid)
  const nearbyCorpse = !p.isDead
    ? corpsesRef.current.find(
        (c) =>
          (c.zoneId ?? 'valenford') === activeZoneId &&
          (c.interiorId ?? null) === activeInteriorId &&
          Math.hypot(c.x - p.x, c.y - p.y) < 2.8
      )
    : null;

  const { npc: nearbyNpc, weightedScore: nearbyNpcScore } = findClosestNpcInRange(
    p.x,
    p.y,
    3.2,
    activeZoneId,
    activeInteriorId,
    p.facing
  );

  const { node: nearbyNode, weightedScore: nearbyNodeScore } = findClosestNodeInRange(
    p.x,
    p.y,
    3.0,
    activeZoneId,
    activeInteriorId,
    p.facing
  );

  const nearbyPortal = !activeBuilding
    ? activeZone.portals.find((pt) => Math.hypot(pt.x - p.x, pt.y - p.y) < 2.8)
    : null;
  const nearbyDoor = !activeBuilding
    ? activeZone.buildings.find((b) => Math.hypot(b.doorX - p.x, b.doorY - p.y) < 2.5)
    : null;
  const nearExitDoor = activeBuilding
    ? Math.hypot(activeBuilding.exitDoorX - p.x, activeBuilding.exitDoorY - p.y) < 2.5
    : false;
  const nearbyTreasureClue =
    !activeBuilding && !p.isDead && p.treasureClues
      ? p.treasureClues.find(
          (c) => c.zoneId === activeZoneId && Math.hypot(c.x - p.x, c.y - p.y) < 2.6
        ) ?? null
      : null;
  const nearbyFriendly = !activeBuilding
    ? activePart.outdoorEnemies.find(
        (en) =>
          !en.dead &&
          !en.provoked &&
          (en.disposition ?? 'hostile') === 'friendly' &&
          Math.abs(en.x - p.x) < 2.8 &&
          Math.abs(en.y - p.y) < 2.8 &&
          Math.hypot(en.x - p.x, en.y - p.y) < 2.8
      )
    : undefined;
  const nearFreshWater = isNearFreshWater(p.x, p.y, activeZoneId, !!activeBuilding);
  const nearFishSpot =
    !activeBuilding && !p.isDead
      ? findFishableWaterSpot(p.x, p.y, activeZone.map.tiles, false)
      : null;
  const activeFishCast = fishingCastRef.current;
  const fishPhase: 'idle' | 'waiting' | 'bite' = activeFishCast ? activeFishCast.phase : 'idle';
  const fishActionLabel =
    !activeBuilding && !p.isDead
      ? activeFishCast
        ? activeFishCast.phase === 'bite'
          ? 'REEL BITE! (H)'
          : 'Fishing... Cancel (H)'
        : nearFishSpot
        ? 'Cast Line (H)'
        : null
      : null;
  const inTownSanctuary =
    !activeBuilding &&
    activeZoneId === 'valenford' &&
    Math.hypot(p.x - PLAYER_SPAWN.x, p.y - PLAYER_SPAWN.y) < 16;

  const nodeActionVerb = nearbyNode
    ? nearbyNode.kind === 'anvil_forge'
      ? 'Open Forge'
      : nearbyNode.kind === 'bank_chest'
      ? 'Open Guild Vault'
      : nearbyNode.kind === 'bounty_board'
      ? 'View Bounty Board'
      : nearbyNode.kind === 'shrine'
      ? 'Inspect Shrine'
      : nearbyNode.kind === 'waystone'
      ? `Attune / Travel: ${nearbyNode.name}`
      : nearbyNode.kind === 'campfire'
      ? 'Use Campfire (Cook / Smelt)'
      : nearbyNode.kind === 'treasure_chest'
      ? nearbyNode.lockDifficulty && !nearbyNode.unlocked
        ? `Unlock: ${nearbyNode.name}`
        : `Open: ${nearbyNode.name}`
      : `Gather: ${nearbyNode.name}`
    : null;

  // B1: When both a peaceful NPC and an interactable Node are in range simultaneously (and player is alive with no corpse),
  // show dedicated side-by-side buttons so wandering NPCs never mask resource gathering (or vice versa).
  const showDualNpcAndNode = !p.isDead && !nearbyCorpse && !!nearbyNpc && !!nearbyNode;
  const nodePreferredByFacing = nearbyNodeScore <= nearbyNpcScore;

  const interactLabel = p.isDead
    ? nearbyNpc?.role === 'Healer'
      ? `Resurrect at ${nearbyNpc.name} (F)`
      : nearbyNode && (nearbyNode.kind === 'waystone' || nearbyNode.kind === 'shrine')
      ? `Resurrect at ${nearbyNode.name} (F)`
      : nearExitDoor
      ? 'Exit Building (F)'
      : nearbyPortal
      ? `Travel to ${nearbyPortal.label} (F)`
      : nearbyDoor
      ? `Enter ${nearbyDoor.name} (F)`
      : inTownSanctuary
      ? 'Resurrect at Valenford Sanctuary (F)'
      : null
    : nearbyCorpse
    ? `Reclaim Corpse Gear (F)`
    : nearbyTreasureClue
    ? `Dig: ${nearbyTreasureClue.title} (F)`
    : showDualNpcAndNode
    ? null
    : nearbyNpc
    ? `Talk: ${nearbyNpc.name} (F)`
    : nearbyNode && nodeActionVerb
    ? `${nodeActionVerb} (F)`
    : nearExitDoor
    ? 'Exit Building (F)'
    : nearbyPortal
    ? `Travel to ${nearbyPortal.label} (F)`
    : nearbyDoor
    ? `Enter ${nearbyDoor.name} (F)`
    : nearbyFriendly
    ? `${
        nearbyFriendly.kind === 'star_fawn' ||
        nearbyFriendly.kind === 'lantern_wisp' ||
        nearbyFriendly.kind === 'lumimoth' ||
        nearbyFriendly.kind === 'jelly_wisp'
          ? 'Commune'
          : 'Pet'
      }: ${nearbyFriendly.name} (F)`
    : nearFreshWater
    ? 'Drink Fresh Water (F)'
    : null;

  const activeCompanion = p.companions?.find((c) => c.active) ?? null;
  let nearbyTameEnemy: Enemy | null = null;
  if (!activeBuilding && !p.isDead) {
    let bestCreatureScore = 4.2;
    let fallbackHuman: Enemy | null = null;
    let bestHumanScore = 4.2;
    for (const en of activeZone.enemies) {
      if (en.dead) continue;
      if (Math.abs(en.x - p.x) > 4.3 || Math.abs(en.y - p.y) > 4.3) continue;
      const d = Math.hypot(en.x - p.x, en.y - p.y);
      if (d > 4.2) continue;
      const score = d - getFacingDistanceDiscount(p.x, p.y, p.facing, en.x, en.y);
      const spec = getCreatureTamingSpec(en);
      if (!spec.isHuman && spec.tameable) {
        if (score < bestCreatureScore) {
          bestCreatureScore = score;
          nearbyTameEnemy = en;
        }
      } else if (score < bestHumanScore) {
        bestHumanScore = score;
        fallbackHuman = en;
      }
    }
    if (!nearbyTameEnemy) nearbyTameEnemy = fallbackHuman;
  }
  const nearbyTameCheck = nearbyTameEnemy ? evaluateTamingAttempt(nearbyTameEnemy, p) : null;
  nearbyNodeRef.current = nearbyNode;
  nearbyNpcRef.current = nearbyNpc;
  nearbyCorpseRef.current = nearbyCorpse ?? null;

  const bandageCount = p.inventory
    .filter((i) => i.templateId === 'bandage')
    .reduce((a, i) => a + i.quantity, 0);
  const potionCount = p.inventory
    .filter((i) => i.templateId === 'healing_potion')
    .reduce((a, i) => a + i.quantity, 0);
  const foodCount = p.inventory
    .filter((i) => (i.restoreFood ?? 0) > 0)
    .reduce((a, i) => a + i.quantity, 0);
  const drinkCount = p.inventory
    .filter((i) => i.templateId === 'spring_waterskin' || i.templateId === 'spiced_cider')
    .reduce((a, i) => a + i.quantity, 0);
  const hungerPct = Math.round(p.hunger ?? 100);
  const hydrationPct = Math.round(p.hydration ?? 100);
  const restPct = Math.round(p.rest ?? 100);
  const wellKept = !p.isDead && hungerPct >= 60 && hydrationPct >= 60 && restPct >= 60;

  const restCooldownSec = Math.ceil(restCooldownRef.current);
  const hudInTownSanctuary =
    !activeBuilding &&
    activeZoneId === 'valenford' &&
    Math.hypot(p.x - PLAYER_SPAWN.x, p.y - PLAYER_SPAWN.y) < 18;
  const hudNearShelter = !!activeBuilding || hudInTownSanctuary;
  const hudNearCampfireOrAnchor =
    !activeBuilding &&
    activeZone.nodes.some(
      (n) =>
        !n.interiorId &&
        (n.kind === 'campfire' || n.kind === 'waystone' || n.kind === 'shrine') &&
        Math.hypot(n.x - p.x, n.y - p.y) < 4.5
    );
  const hudHasRestFood = !!findRestFood(p.inventory);
  const hudHasRestKindling = !!findRestKindling(p.inventory);
  const hudSurvivalLv = p.skills.survival ?? 0;
  let restCanAfford = false;
  let restCostLabel = '1 Food';
  if (hudNearShelter) {
    restCanAfford = hudHasRestFood || p.gold >= TOWN_HEARTH_FEE;
    restCostLabel = hudHasRestFood ? '1 Food (Shelter)' : `${TOWN_HEARTH_FEE}g (Hearth)`;
  } else if (hudNearCampfireOrAnchor) {
    restCanAfford = hudHasRestFood;
    restCostLabel = '1 Food (Campfire/Anchor)';
  } else if (hudSurvivalLv >= 60) {
    restCanAfford = hudHasRestFood;
    restCostLabel = '1 Food (Wild Forage)';
  } else {
    restCanAfford = hudHasRestFood && hudHasRestKindling;
    restCostLabel = '1 Food + 1 Kindling';
  }

  const dayInfo = getDayPhaseInfo(timeOfDayRef.current);

  const accentHsl = getAccentHsl(
    settings.uiAccentHue,
    settings.uiAccentSaturation,
    settings.uiAccentLightness
  );

  const rep = p.reputation ?? 0;
  const repInfo = getReputationTitle(rep);
  const fameInfo = getFameInfo(p.fame ?? 0);
  const activeSpell = SPELL_MAP[p.activeSpellId ?? 'spark_dart'] ?? SPELLS[0];
  const nearbyMentorName =
    nearbyNpc &&
    (nearbyNpc.role === 'Alchemist' ||
      nearbyNpc.role === 'Healer' ||
      nearbyNpc.role === 'Hermit' ||
      nearbyNpc.role === 'Scholar')
      ? nearbyNpc.name
      : nearbyNode && (nearbyNode.kind === 'shrine' || nearbyNode.kind === 'waystone')
      ? nearbyNode.name
      : null;

  const hpRounded = Math.ceil(p.hp);
  const mpRounded = Math.floor(p.mp);
  const staminaRounded = Math.floor(p.stamina);
  const packWeight = getInventoryWeight(p.inventory);
  const maxCarryWeight = getPlayerMaxCarryWeight(p);
  const encumbranceInfo = getEncumbranceInfo(packWeight, maxCarryWeight, p.skills.athletics ?? 0);
  const tameLabel =
    nearbyTameEnemy && nearbyTameCheck
      ? nearbyTameCheck.canAttempt
        ? p.companions?.some((c) => c.kind === nearbyTameEnemy.kind)
          ? `Train ${nearbyTameEnemy.name} (T · ${Math.round(nearbyTameCheck.successChance * 100)}%)`
          : `Tame ${nearbyTameEnemy.name} (T · ${Math.round(nearbyTameCheck.successChance * 100)}%)`
        : `${nearbyTameEnemy.name}: ${nearbyTameCheck.shortTag} (T)`
      : null;

  const isBowEquippedHud = p.equipment.weapon?.visuals?.archetype === 'bow';
  const totalArrowCountHud = isBowEquippedHud
    ? p.inventory
        .filter(
          (i) =>
            i.templateId === 'mithril_arrow' ||
            i.templateId === 'iron_arrow' ||
            i.templateId === 'copper_arrow'
        )
        .reduce((acc, i) => acc + i.quantity, 0)
    : null;
  const lowDurabilityCountHud = Object.values(p.equipment).filter(
    (it): it is GameItem =>
      !!it &&
      typeof it.maxDurability === 'number' &&
      (it.durability ?? it.maxDurability) / Math.max(1, it.maxDurability) <= 0.22
  ).length;
  const hasRepairKitHud = p.inventory.some((i) => i.templateId === 'repair_kit' && i.quantity > 0);
  const customWaypointSummaryHud =
    p.customWaypoint && p.customWaypoint.zoneId === activeZoneId
      ? `(${p.customWaypoint.x},${p.customWaypoint.y}) · ${Math.round(
          Math.hypot(p.customWaypoint.x - p.x, p.customWaypoint.y - p.y)
        )}m`
      : null;

  return (
    <div
      className={`h-[100dvh] w-screen bg-[#0f1115] text-[#e7e5e0] flex flex-col overflow-hidden select-none ${
        p.isDead ? 'grayscale' : ''
      }`}
      style={{
        '--theme-accent': accentHsl,
        '--theme-accent-border': `${accentHsl}66`,
      } as React.CSSProperties}
    >
      {/* Top Bar (Memoized against 4Hz vitals regen ticks) */}
      <PlayHeader
        playerName={p.appearance.name}
        isDead={p.isDead}
        biomeLabel={biomeLabel}
        gold={p.gold}
        rep={rep}
        repLabel={repInfo.label}
        repColor={repInfo.color}
        fame={fameInfo.fame}
        fameLabel={fameInfo.label}
        fameColor={fameInfo.color}
        fameNextTierMin={fameInfo.nextTierMin}
        fameNextTierLabel={fameInfo.nextTierLabel}
        fameDescription={fameInfo.description}
        fameScaleProgress={fameInfo.scaleProgress}
        dayCount={dayCountRef.current}
        dayPhase={dayInfo.phase}
        dayClock={dayInfo.clock}
        weather={activeBuilding ? 'clear' : weatherRef.current}
        activeBuffs={p.activeBuffs ?? []}
        accentHsl={accentHsl}
        companionCount={p.companions?.length ?? 0}
        settingsOpen={settingsOpen}
        musicOn={musicOn}
        muted={muted}
        onOpenPanel={handleOpenPanel}
        onOpenForge={handleOpenForge}
        onOpenMap={handleOpenMap}
        onOpenSettings={handleOpenSettings}
        onSaveGame={handleSaveGameBtn}
        onToggleMusic={handleToggleMusic}
        onToggleMuted={handleToggleMuted}
        onOpenExitConfirm={handleOpenExitConfirm}
        arrowCount={totalArrowCountHud}
        lowDurabilityCount={lowDurabilityCountHud}
        hasRepairKit={hasRepairKitHud}
        onQuickRepair={handleQuickRepairHud}
        customWaypointSummary={customWaypointSummaryHud}
        autoMarchActive={autoMarchActive}
        onToggleAutoMarch={handleToggleAutoMarch}
        onClearWaypoint={() => handleSetCustomWaypoint(null)}
      />

      {/* Main 2.5D Isometric Viewport */}
      <main className="relative flex-1 min-h-0">
        <canvas
          ref={canvasRef}
          tabIndex={-1}
          onPointerDown={handleCanvasPointerDown}
          onContextMenu={handleCanvasContextMenu}
          onMouseMove={handleCanvasMove}
          onWheel={(e) => {
            adjustZoom(e.deltaY < 0 ? 0.12 : -0.12);
          }}
          onTouchStart={(e) => {
            if (e.touches.length === 2) {
              const dx = e.touches[0].clientX - e.touches[1].clientX;
              const dy = e.touches[0].clientY - e.touches[1].clientY;
              pinchRef.current = {
                dist: Math.max(10, Math.hypot(dx, dy)),
                zoom: cameraZoomRef.current,
              };
            }
          }}
          onTouchMove={(e) => {
            if (e.touches.length === 2 && pinchRef.current) {
              const dx = e.touches[0].clientX - e.touches[1].clientX;
              const dy = e.touches[0].clientY - e.touches[1].clientY;
              const dist = Math.hypot(dx, dy);
              const next = Math.max(
                0.55,
                Math.min(2.2, Number((pinchRef.current.zoom * (dist / pinchRef.current.dist)).toFixed(2)))
              );
              if (next !== cameraZoomRef.current) {
                cameraZoomRef.current = next;
                justPinchedRef.current = performance.now();
                setHudTick((t) => t + 1);
              }
            }
          }}
          onTouchEnd={(e) => {
            if (e.touches.length < 2 && pinchRef.current) {
              pinchRef.current = null;
              justPinchedRef.current = performance.now();
              scheduleAutoSave();
            }
          }}
          onTouchCancel={() => {
            pinchRef.current = null;
          }}
          className="w-full h-full block cursor-crosshair touch-none outline-none"
        />

        {/* Top-Left Vitals (Mobile) + Status / Market Event */}
        <div className="pointer-events-none absolute top-2.5 left-2.5 sm:top-3 sm:left-3 flex flex-col gap-1.5 max-w-[205px] sm:max-w-md">
          {/* Compact Mobile Vitals */}
          <MobileVitalsCard
            hp={hpRounded}
            maxHp={p.maxHp}
            mp={mpRounded}
            maxMp={p.maxMp}
            stamina={staminaRounded}
            maxStamina={p.maxStamina}
            hungerPct={hungerPct}
            hydrationPct={hydrationPct}
            restPct={restPct}
            packWeight={packWeight}
            maxCarryWeight={maxCarryWeight}
            encumbranceTier={encumbranceInfo.tier}
            encumbranceLabel={encumbranceInfo.label}
            encumbranceColor={encumbranceInfo.color}
            onOpenPack={handleOpenPack}
          />

          {settings.showHudInfoBoxes && (
            <>
              {/* Status / Market Event Box */}
              {!statusBoxClosed && (
                statusBoxMinimized ? (
                  <div className="pointer-events-auto bg-[#111317]/90 border border-[#2a2f3b] rounded px-2.5 py-1 flex items-center justify-between gap-2 text-[11px] shadow-md font-mono-num">
                    <div className="flex items-center gap-1.5 min-w-0">
                      <span className="font-semibold text-[#f5e6c4] truncate">Status</span>
                      <span className="text-[#cbd0da] truncate max-w-[120px]">{statusMessage}</span>
                    </div>
                    <div className="flex items-center gap-1 shrink-0">
                      <button
                        type="button"
                        onClick={() => setStatusBoxMinimized(false)}
                        title="Expand status box"
                        className="p-1 rounded text-[#8f96a3] hover:text-white"
                      >
                        <Plus className="w-3 h-3" />
                      </button>
                      <button
                        type="button"
                        onClick={() => setStatusBoxClosed(true)}
                        title="Close status box"
                        className="p-1 rounded text-[#8f96a3] hover:text-red-400"
                      >
                        ×
                      </button>
                    </div>
                  </div>
                ) : (
                  <div className="pointer-events-auto bg-[#111317]/95 border border-[#2a2f3b] rounded px-2.5 py-1.5 text-[11px] sm:text-xs text-[#cbd0da] shadow-lg">
                    <div className="flex items-center justify-between gap-1.5 mb-1 pb-1 border-b border-[#222732]">
                      <span className="font-semibold text-[#f5e6c4] text-[10px] tracking-wider uppercase">Activity & Status</span>
                      <div className="flex items-center gap-1">
                        <button
                          type="button"
                          onClick={() => setStatusBoxMinimized(true)}
                          title="Minimize status box"
                          className="p-0.5 rounded text-[#8f96a3] hover:text-white"
                        >
                          <Minus className="w-3 h-3" />
                        </button>
                        <button
                          type="button"
                          onClick={() => setStatusBoxClosed(true)}
                          title="Close status box"
                          className="p-0.5 rounded text-[#8f96a3] hover:text-red-400"
                        >
                          ×
                        </button>
                      </div>
                    </div>
                    <div className="line-clamp-2">{statusMessage}</div>
                    {economyRef.current.activeEvent && (
                      <div className="text-[#c89b3c] mt-0.5 truncate">
                        Market: {economyRef.current.activeEvent.title}
                      </div>
                    )}
                  </div>
                )
              )}

              {/* Tracked Skill Progression Bar on Play Screen */}
              {!skillBarClosed && (
                <TrackedSkillBar
                  player={p}
                  trackedSkill={trackedSkill}
                  skillVal={p.skills[trackedSkill] ?? 0}
                  skillXp={p.skillXp[trackedSkill] ?? 0}
                  onSelectTrackedSkill={handleSelectTrackedSkill}
                  onOpenSkillsPanel={handleOpenSkillsPanel}
                  minimized={skillBarMinimized}
                  onToggleMinimize={() => setSkillBarMinimized((prev) => !prev)}
                  onClose={() => setSkillBarClosed(true)}
                />
              )}

              {/* Active Tamed Companion Widget */}
              {activeCompanion && !companionCardClosed && (
                <ActiveCompanionCard
                  companionId={activeCompanion.id}
                  name={activeCompanion.name}
                  level={activeCompanion.level ?? 1}
                  hp={Math.ceil(activeCompanion.hp)}
                  maxHp={activeCompanion.maxHp}
                  xp={Math.floor(activeCompanion.xp ?? 0)}
                  stance={activeCompanion.stance}
                  onOpenCompanions={handleOpenCompanionsPanel}
                  onCycleStance={handleCycleCompanionStance}
                  onPetCompanion={handlePetCompanion}
                  minimized={companionCardMinimized}
                  onToggleMinimize={() => setCompanionCardMinimized((prev) => !prev)}
                  onClose={() => setCompanionCardClosed(true)}
                />
              )}

              {/* Restore Toolbar when boxes are closed */}
              {(statusBoxClosed || skillBarClosed || (activeCompanion && companionCardClosed)) && (
                <div className="pointer-events-auto bg-[#111317]/90 border border-[#2a2f3b] rounded px-2.5 py-1 flex items-center gap-2 text-[10px] text-[#8f96a3] shadow-md font-mono-num">
                  <span className="text-[#f5e6c4]">Restore:</span>
                  {statusBoxClosed && (
                    <button
                      type="button"
                      onClick={() => setStatusBoxClosed(false)}
                      className="hover:text-white underline"
                    >
                      [Status]
                    </button>
                  )}
                  {skillBarClosed && (
                    <button
                      type="button"
                      onClick={() => setSkillBarClosed(false)}
                      className="hover:text-white underline"
                    >
                      [Skill Bar]
                    </button>
                  )}
                  {activeCompanion && companionCardClosed && (
                    <button
                      type="button"
                      onClick={() => setCompanionCardClosed(false)}
                      className="hover:text-white underline"
                    >
                      [Companion]
                    </button>
                  )}
                </div>
              )}
            </>
          )}
        </div>

        {/* Clickable Live Corner Mini-Map */}
        <button
          type="button"
          onClick={handleOpenMap}
          title="Open Cartography Map (M)"
          className="absolute top-2.5 right-2.5 sm:top-3 sm:right-3 min-w-[44px] min-h-[44px] bg-[#111317]/90 border border-[#343a48] hover:border-[#c89b3c] rounded p-1 shadow-lg transition-colors"
        >
          <canvas
            ref={minimapRef}
            width={112}
            height={112}
            className="pixelated block rounded-sm w-[76px] h-[76px] sm:w-[112px] sm:h-[112px]"
          />
          <div className="text-[10px] font-mono-num text-[#a6acb8] text-center mt-0.5">
            {activeBuilding ? 'Indoors' : `${Math.round(displayCoordX)}, ${Math.round(displayCoordY)}`}
          </div>
        </button>

        {/* Camera Zoom & View Rotation Cluster */}
        <CameraControlsCluster
          cameraZoom={cameraZoomRef.current}
          cameraRot={cameraRotRef.current}
          onRotateCamera={rotateCamera}
          onAdjustZoom={adjustZoom}
          onResetCamera={handleResetCamera}
        />

        {/* Contextual Interaction, Taming & Fishing Buttons */}
        <ContextualActionButtons
          showDualNpcAndNode={showDualNpcAndNode}
          nodePreferredByFacing={nodePreferredByFacing}
          nodeActionVerb={nodeActionVerb}
          nearbyNpcName={nearbyNpc?.name ?? null}
          interactLabel={interactLabel}
          tameLabel={tameLabel}
          tameCanAttempt={nearbyTameCheck?.canAttempt ?? false}
          fishLabel={fishActionLabel}
          fishPhase={fishPhase}
          onDualGather={handleDualGather}
          onDualTalk={handleDualTalk}
          onPrimaryInteract={handlePrimaryInteract}
          onPerformTame={handleContextualTame}
          onPerformFish={performFish}
        />

        {/* Mobile Virtual Controls & Survival/Combat Pads */}
        <MobileControlPads
          isDead={p.isDead}
          drinkCount={drinkCount}
          foodCount={foodCount}
          potionCount={potionCount}
          bandageCount={bandageCount}
          touchBlockingUI={touchBlockingUI}
          activeSpellName={activeSpell.name}
          activeSpellManaCost={activeSpell.manaCost}
          activeSpellColor={activeSpell.color}
          joystickBaseRef={joystickBaseRef}
          joystickKnobRef={joystickKnobRef}
          onJoystickPointerDown={handleJoystickPointerDown}
          onJoystickPointerMove={handleJoystickPointerMove}
          onJoystickPointerUp={handleJoystickPointerUp}
          onJoystickReset={resetJoystick}
          onPerformRest={performRest}
          onUseBestDrink={useBestDrink}
          onUseBestFood={useBestFood}
          onPerformTame={performTame}
          onPerformDodge={performDodge}
          onUseQuickConsumable={useQuickConsumable}
          onBlockStart={handleBlockStart}
          onBlockEnd={handleBlockEnd}
          onCycleActiveSpell={handleCycleActiveSpell}
          onCastSpell={performArcaneBolt}
          onMeleeHoldStart={handleMeleeHoldStart}
          onSwapLoadout={handleSwapLoadoutFocus}
          restCooldownSec={restCooldownSec}
          restCanAfford={restCanAfford}
          restCostLabel={restCostLabel}
        />
      </main>

      {/* Mobile Bottom Navigation Dock */}
      <MobileNavDock
        onOpenPanel={handleOpenPanel}
        onOpenForge={handleOpenForge}
        onOpenMap={handleOpenMap}
      />

      {/* Desktop Bottom Vital Bars & Combat Hotbar */}
      <DesktopFooter
        hp={hpRounded}
        maxHp={p.maxHp}
        mp={mpRounded}
        maxMp={p.maxMp}
        stamina={staminaRounded}
        maxStamina={p.maxStamina}
        hungerPct={hungerPct}
        hydrationPct={hydrationPct}
        restPct={restPct}
        wellKept={wellKept}
        foodCount={foodCount}
        drinkCount={drinkCount}
        activeSpellName={activeSpell.name}
        activeSpellManaCost={activeSpell.manaCost}
        player={p}
        trackedSkill={trackedSkill}
        trackedSkillVal={p.skills[trackedSkill] ?? 0}
        trackedSkillXp={p.skillXp[trackedSkill] ?? 0}
        packWeight={packWeight}
        maxCarryWeight={maxCarryWeight}
        encumbranceTier={encumbranceInfo.tier}
        encumbranceLabel={encumbranceInfo.label}
        encumbranceColor={encumbranceInfo.color}
        encumbranceSummary={encumbranceInfo.summary}
        onOpenPack={handleOpenPack}
        onSelectTrackedSkill={handleSelectTrackedSkill}
        onOpenSkillsPanel={handleOpenSkillsPanel}
        onOpenSpellsPanel={handleOpenSpellsPanel}
        onMeleeHoldStart={handleMeleeHoldStart}
        onCastSpell={handleCastSpellFocus}
        onCycleActiveSpell={handleCycleSpellFocus}
        onInteractNearest={handleInteractNearestFocus}
        onPerformTame={handleContextualTame}
        onPerformDodge={handlePerformDodgeFocus}
        onUseQuickConsumable={handleUseQuickConsumableFocus}
        onUseBestFood={handleUseBestFoodFocus}
        onUseBestDrink={handleUseBestDrinkFocus}
        onPerformRest={handlePerformRestFocus}
        onCastSpecificSpell={handleCastSpecificSpellFocus}
        onSwapLoadout={handleSwapLoadoutFocus}
        altWeaponName={p.altWeapon?.name ?? null}
        restCooldownSec={restCooldownSec}
        restCanAfford={restCanAfford}
        restCostLabel={restCostLabel}
      />

      {/* Modals */}
      {forgeMode && (
        <ForgeModal
          player={p}
          stationMode={forgeMode}
          onClose={() => setForgeMode(null)}
          onSmelt={handleSmelt}
          onCraftSupply={handleCraftSupply}
          onCraftItem={handleCraftItem}
          onRepairAll={handleRepairAll}
          onSalvageItem={handleSalvageItem}
          onSalvageBatch={handleSalvageBatch}
          onToggleLockItem={handleToggleLockItem}
          onEtchRune={handleEtchRune}
        />
      )}

      {bankModalOpen && (
        <BankModal
          player={p}
          onClose={closeModalWindows}
          onDeposit={handleDepositBank}
          onWithdraw={handleWithdrawBank}
          onDepositAllMaterials={handleDepositAllMaterials}
          onDepositMatchingStacks={handleDepositMatchingStacks}
          onToggleLockItem={handleToggleLockItem}
        />
      )}

      {marketState && (
        <MarketModal
          merchantName={marketState.npcName}
          catalogKey={marketState.catalogKey}
          player={p}
          economy={economyRef.current}
          onClose={() => setMarketState(null)}
          onBuy={handleBuyMarket}
          onSell={handleSellMarket}
          onSellBatch={handleSellMarketBatch}
          onToggleLockItem={handleToggleLockItem}
        />
      )}

      {dialogueState && (
        <DialogueModal
          npc={dialogueState.npc}
          nodes={getDialogueTree(dialogueState.npc.id, questsRef.current, p.skills, {
            appearance: p.appearance,
            reputation: rep,
            fame: p.fame ?? 0,
            dayPhase: dayInfo.phase,
            knownRumors: p.knownRumors,
          })}
          currentNodeId={dialogueState.nodeId}
          player={p}
          onSelectChoice={handleDialogueChoice}
          onOpenForge={
            dialogueState.npc.opensForge
              ? () => {
                  closeDialogue();
                  setForgeMode('anvil');
                }
              : undefined
          }
          onOpenMarket={
            dialogueState.npc.opensMarket
              ? () => {
                  const npc = dialogueState.npc;
                  closeDialogue();
                  setMarketState({
                    npcName: npc.name,
                    catalogKey: npc.opensMarket!,
                  });
                }
              : undefined
          }
          onClose={closeModalWindows}
        />
      )}

      {panelOpen && (
        <CharacterPanel
          player={p}
          quests={questsRef.current}
          initialTab={panelOpen}
          initialJournalView={journalSubView}
          trackedSkill={trackedSkill}
          onSelectTrackedSkill={handleSelectTrackedSkill}
          onClose={closeModalWindows}
          onEquipItem={handleEquipItem}
          onUnequipSlot={handleUnequipSlot}
          onUseConsumable={handleUseConsumable}
          onDropItem={handleDropItem}
          onSwapLoadout={handleSwapLoadoutFocus}
          onIdentifyRelic={handleIdentifyRelic}
          onRepairItem={handleRepairItem}
          onSalvageItem={handleSalvageItem}
          onClaimFishingMilestone={handleClaimFishingMilestone}
          onClaimContract={handleClaimContract}
          onRefreshContracts={handleRefreshContracts}
          onToggleCompanionActive={handleToggleCompanionActive}
          onSetCompanionStance={handleSetCompanionStance}
          onHealCompanion={handleHealCompanion}
          onReleaseCompanion={handleReleaseCompanion}
          onSelectActiveSpell={handleSelectActiveSpell}
          onTogglePinSpell={handleTogglePinSpell}
          onResearchSpell={handleResearchSpell}
          onToggleLockItem={handleToggleLockItem}
          onPetCompanion={handlePetCompanion}
          nearbyMentorName={nearbyMentorName}
          onOpenStoryIntro={() => {
            setPanelOpen(null);
            setStoryIntroOpen(true);
          }}
          zones={worldRef.current.zones}
        />
      )}

      {storyIntroOpen && (
        <StoryIntroModal
          player={p}
          onClose={() => setStoryIntroOpen(false)}
          onOpenChronicle={() => {
            setStoryIntroOpen(false);
            setJournalSubView('chronicle');
            setPanelOpen('quests');
          }}
        />
      )}

      {mapOpen && (
        <WorldMapModal
          zones={worldRef.current.zones}
          activeZoneId={activeZoneId}
          player={p}
          quests={questsRef.current}
          overworldPos={activeBuilding ? overworldReturnPosRef.current : undefined}
          corpses={corpsesRef.current}
          exploredByZone={exploredByZoneRef.current}
          onFastTravelWaystone={handleWaystoneFastTravel}
          onSetCustomWaypoint={handleSetCustomWaypoint}
          autoMarchActive={autoMarchActive}
          onToggleAutoMarch={handleToggleAutoMarch}
          onClose={closeModalWindows}
        />
      )}

      {/* Ancient Grove Shrine Branching Interaction */}
      {shrinePromptOpen && (
        <div className="fixed inset-0 z-50 bg-black/75 flex items-end sm:items-center justify-center p-0 sm:p-4">
          <div className="max-w-md w-full bg-[#161920] border border-[#343a48] rounded-t-2xl sm:rounded-lg p-5 space-y-4">
            <h3 className="text-base font-bold text-[#f5e6c4]">Ancient Grove Shrine</h3>
            <p className="text-xs text-[#b4bac4] leading-relaxed">
              Dark sap seeps across the mossy shrine runes. Purify it with Magery, or harvest its blighted heartwood.
            </p>
            <div className="space-y-2">
              <button
                type="button"
                onClick={() => {
                  gainSkill('magery', 1.8);
                  const q = questsRef.current.find((qu) => qu.id === 'whispering_blight');
                  if (q && q.stage === 1) q.stage = 2;
                  setStatusMessage('You purified the Ancient Shrine! Report back to Captain Lyra.');
                  sfx.skillUp();
                  scheduleAutoSave();
                  setShrinePromptOpen(false);
                }}
                className="w-full min-h-[48px] text-left px-4 py-2.5 rounded bg-[#111317] border border-[#2d3340] hover:border-[#60a5fa] text-xs sm:text-sm text-[#93c5fd]"
              >
                Purify Shrine (+Magery)
              </button>
              <button
                type="button"
                onClick={() => {
                  addInventoryItem(createItemFromTemplate('blighted_heartwood', 1));
                  addInventoryItem(createItemFromTemplate('obsidian_shard', 1));
                  const q = questsRef.current.find((qu) => qu.id === 'whispering_blight');
                  if (q && q.stage === 1) q.stage = 2;
                  setStatusMessage('Harvested Blighted Heartwood & Obsidian Shard!');
                  sfx.chop();
                  scheduleAutoSave();
                  setShrinePromptOpen(false);
                }}
                className="w-full min-h-[48px] text-left px-4 py-2.5 rounded bg-[#111317] border border-[#2d3340] hover:border-[#c084fc] text-xs sm:text-sm text-[#d8b4fe]"
              >
                Harvest Blighted Heartwood (+Obsidian Shard)
              </button>
              <button
                type="button"
                onClick={() => setShrinePromptOpen(false)}
                className="w-full min-h-[44px] px-4 py-2 rounded border border-[#2a2f3b] text-xs text-[#8f96a3] hover:text-white"
              >
                Step Back
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Save & Exit Confirmation Modal */}
      {exitConfirmOpen && (
        <div className="fixed inset-0 z-50 bg-black/75 flex items-end sm:items-center justify-center p-0 sm:p-4">
          <div className="max-w-sm w-full bg-[#161920] border border-[#343a48] rounded-t-2xl sm:rounded-lg p-5 space-y-4">
            <div>
              <h3 className="text-base font-bold text-[#f5e6c4]">Leave Valenford?</h3>
              <p className="text-xs text-[#b4bac4] mt-1.5 leading-relaxed">
                Progress, gear, quests, and charted map will be saved locally before returning to the title screen.
              </p>
            </div>
            <div className="flex flex-col-reverse sm:flex-row gap-2">
              <button
                type="button"
                onClick={() => setExitConfirmOpen(false)}
                className="flex-1 min-h-[44px] px-4 py-2 rounded-md border border-[#343a48] bg-[#1d212b] text-xs sm:text-sm font-medium text-[#e7e5e0] hover:bg-[#262b38]"
              >
                Keep Playing
              </button>
              <button
                type="button"
                onClick={handleExitGame}
                className="flex-1 min-h-[44px] px-4 py-2 rounded-md bg-[#c89b3c] text-[#111317] text-xs sm:text-sm font-semibold hover:bg-[#d9ac4b]"
              >
                Save & Exit
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Game Settings Modal */}
      <SettingsModal
        isOpen={settingsOpen}
        settings={settings}
        onUpdateSettings={handleUpdateSettings}
        onResetDefaults={handleResetDefaults}
        onClose={handleCloseSettings}
        debug={debugBridge}
      />
    </div>
  );
}
