export type GameScreen = 'TITLE' | 'PLAYING' | 'DEFEATED';

export type SkillId =
  | 'swordsmanship'
  | 'tactics'
  | 'parrying'
  | 'magery'
  | 'archery'
  | 'mining'
  | 'lumberjacking'
  | 'blacksmithing'
  | 'tailoring'
  | 'alchemy'
  | 'cooking'
  | 'tinkering'
  | 'runecraft'
  | 'mercantile'
  | 'taming'
  | 'cartography'
  | 'fishing'
  | 'athletics'
  | 'survival';

export interface SkillInfo {
  id: SkillId;
  name: string;
  category: 'Combat' | 'Gathering' | 'Crafting' | 'Trade' | 'Beastcraft' | 'Exploration' | 'Fieldcraft';
  description: string;
}

export type SpellId =
  | 'spark_dart'
  | 'mend_flesh'
  | 'arcane_bolt'
  | 'frost_shard'
  | 'venom_nova'
  | 'aether_ward'
  | 'chain_lightning'
  | 'soul_drain'
  | 'meteor_cataclysm'
  | 'astral_sovereign';

export type SpellTier = 'Cantrip' | 'Initiate' | 'Adept' | 'Master' | 'Archmage';

export type SpellKind =
  | 'projectile'
  | 'self_heal'
  | 'aoe_proj'
  | 'chain_proj'
  | 'drain_proj'
  | 'ward'
  | 'nova_lance';

export interface SpellDef {
  id: SpellId;
  name: string;
  tier: SpellTier;
  kind: SpellKind;
  minMagery: number;
  manaCost: number;
  cooldown: number;
  basePower: number;
  mageryScale: number;
  equipScale: number;
  color: string;
  aoeRadius?: number;
  chainTargets?: number;
  lifeStealRatio?: number;
  slowDuration?: number;
  wardDuration?: number;
  starterKnown?: boolean;
  casterOriginKnown?: boolean;
  castReagents: { templateId: string; quantity: number }[];
  researchCost?: {
    minMagery: number;
    gold: number;
    items: { templateId: string; quantity: number }[];
  };
  tutorCostGold?: number;
  discoverySource: string;
  description: string;
}

export type MaterialId =
  | 'oak'
  | 'yew'
  | 'leather'
  | 'copper'
  | 'iron'
  | 'steel'
  | 'mithril'
  | 'obsidian';

export interface MaterialDef {
  id: MaterialId;
  name: string;
  tier: number;
  primaryColor: string;
  highlightColor: string;
  shadowColor: string;
  damageBonus: number;
  armorBonus: number;
  durabilityBase: number;
  valueMult: number;
  skillRequired: number;
}

export type EquipSlot =
  | 'head'
  | 'chest'
  | 'legs'
  | 'arms'
  | 'cloak'
  | 'weapon'
  | 'offhand'
  | 'ring'
  | 'bracelet'
  | 'necklace';

export type WeaponArchetype =
  | 'dagger'
  | 'shortsword'
  | 'broadsword'
  | 'battleaxe'
  | 'greatsword'
  | 'warstaff'
  | 'bow';

export type ArmorArchetype =
  | 'tunic'
  | 'jerkin'
  | 'hauberk'
  | 'plate'
  | 'cap'
  | 'hood'
  | 'ironhelm'
  | 'greathelm'
  | 'crownedhelm'
  | 'trousers'
  | 'leather_greaves'
  | 'chain_leggings'
  | 'plate_greaves'
  | 'bracers'
  | 'chain_gloves'
  | 'plate_gauntlets'
  | 'buckler'
  | 'kiteshield'
  | 'towershield'
  | 'grimoire'
  | 'parryblade'
  | 'fishing_rod'
  | 'cloak'
  | 'signet_ring'
  | 'gem_ring'
  | 'cuff_bracelet'
  | 'runed_bangle'
  | 'pendant'
  | 'amulet';

export type ItemArchetype = WeaponArchetype | ArmorArchetype;

export type VisualStyle = 'classic' | 'serrated' | 'crescent' | 'runed';
export type TrimStyle = 'none' | 'brass' | 'gold' | 'crimson' | 'azure';

export type QualityTier = 'Standard' | 'Fine' | 'Masterwork' | 'Legendary';

export interface ItemVisuals {
  archetype: ItemArchetype;
  material: MaterialId;
  style: VisualStyle;
  trim: TrimStyle;
  dyeColor: string;
}

export type ItemCategory = 'equipment' | 'resource' | 'consumable' | 'quest';

export interface ItemEnchantment {
  id: string;
  suffix: string;
  label: string;
  minDmgBonus?: number;
  maxDmgBonus?: number;
  armorBonus?: number;
  magicBonus?: number;
  critBonus?: number;
  speedBonus?: number;
  durabilityBonus?: number;
}

export interface ItemStatRollInfo {
  normalMinDmg?: [number, number];
  normalMaxDmg?: [number, number];
  normalArmor?: [number, number];
  normalMagic?: [number, number];
  overLevelPct?: number;
  tierSteps?: number;
}

export type BuffKind =
  | 'fire_ward'
  | 'frost_skin'
  | 'stamina_surge'
  | 'night_sight'
  | 'venom_edge'
  | 'treasure_luck'
  | 'iron_stomach'
  | 'well_fed_feast'
  | 'mana_clarity';

export interface TimedBuff {
  id: string;
  kind: BuffKind;
  label: string;
  color: string;
  remainingSec: number;
  durationSec: number;
  summary: string;
}

export interface GameItem {
  id: string;
  templateId: string;
  name: string;
  category: ItemCategory;
  slot?: EquipSlot;
  stackable: boolean;
  quantity: number;
  baseValue: number;
  weight?: number;
  description: string;
  // Equipment fields
  visuals?: ItemVisuals;
  quality?: QualityTier;
  isSuperior?: boolean;
  isUnidentified?: boolean;
  damage?: number;
  minDamage?: number;
  maxDamage?: number;
  armor?: number;
  critBonus?: number;
  magicBonus?: number;
  speedMod?: number;
  durability?: number;
  maxDurability?: number;
  craftedBy?: string;
  enchantment?: ItemEnchantment;
  statRollInfo?: ItemStatRollInfo;
  // Consumable & Buff fields
  healHp?: number;
  healMp?: number;
  healStam?: number;
  restoreFood?: number;
  restoreWater?: number;
  restoreRest?: number;
  buffKind?: BuffKind;
  buffDurationSec?: number;
  buffLabel?: string;
  buffSummary?: string;
  buffColor?: string;
  locked?: boolean;
}

export type CharacterOrigin =
  | 'Warrior'
  | 'Caster'
  | 'Crafter'
  | 'Merchant'
  | 'Custom'
  | 'Squire'
  | 'Miner'
  | 'Apprentice'
  | 'Peddler';

export type CharacterGender = 'male' | 'female';

export type HairStyle =
  | 'short'
  | 'swept'
  | 'long'
  | 'braid'
  | 'ponytail'
  | 'topknot'
  | 'mohawk'
  | 'curls'
  | 'tonsure'
  | 'bald';

export type FacialHairStyle =
  | 'none'
  | 'stubble'
  | 'mustache'
  | 'goatee'
  | 'short_beard'
  | 'full_beard'
  | 'braided_beard';

export interface CharacterAppearance {
  name: string;
  origin: CharacterOrigin;
  customSkills?: [SkillId, SkillId];
  gender?: CharacterGender;
  skinColor: string;
  hairStyle: HairStyle;
  hairColor: string;
  facialHair?: FacialHairStyle;
  eyeColor?: string;
}

export type Direction = 'S' | 'SE' | 'E' | 'NE' | 'N' | 'NW' | 'W' | 'SW';

export type WeatherKind = 'clear' | 'rain' | 'storm' | 'fog' | 'blizzard' | 'heatwave';

export interface FishCatchRecord {
  count: number;
  heaviestLb: number;
}

export interface FishingStats {
  totalCaught: number;
  coffersOpened: number;
  mapsFished: number;
  monstersHooked: number;
  species: Record<string, FishCatchRecord>;
  claimedMilestones?: number[];
}

export type ContractKind = 'hunt' | 'fish' | 'craft';

export interface GuildContract {
  id: string;
  title: string;
  kind: ContractKind;
  targetKey: string; // EnemyKind / fish templateId / resource templateId
  targetLabel: string;
  progress: number;
  goal: number;
  rewardGold: number;
  rewardFame: number;
  rewardRep: number;
  rewardSkill: SkillId;
  rewardXp: number;
  completed?: boolean;
  claimed?: boolean;
}

export interface PlayerState {
  x: number;
  y: number;
  vx: number;
  vy: number;
  targetX: number | null;
  targetY: number | null;
  facing: Direction;
  hp: number;
  maxHp: number;
  mp: number;
  maxMp: number;
  stamina: number;
  maxStamina: number;
  gold: number;
  appearance: CharacterAppearance;
  skills: Record<SkillId, number>; // 0.0 to 100.0
  skillXp: Record<SkillId, number>;
  equipment: Partial<Record<EquipSlot, GameItem>>;
  altWeapon?: GameItem | null;
  altOffhand?: GameItem | null;
  inventory: GameItem[];
  bankItems?: GameItem[];
  saddlebagTier?: number;
  activeBuffs?: TimedBuff[];
  fishingStats?: FishingStats;
  contracts?: GuildContract[];
  // Combat & Action timers
  attackTimer: number;
  attackCooldown: number;
  actionKind?: 'melee' | 'power' | 'cast' | 'gather';
  actionDuration?: number;
  blocking: boolean;
  dodgeTimer: number;
  dodgeCooldown: number;
  invulnTimer: number;
  walkCycle: number;
  moveBlend?: number;
  hitFlash: number;
  kills: number;
  itemsForged: number;
  reputation: number;
  fame: number;
  isDead: boolean;
  // Minor survival needs (0 to 100)
  hunger: number;
  hydration: number;
  rest: number;
  companions?: TamedCompanion[];
  encounteredCreatures?: EnemyKind[];
  knownRumors?: string[];
  knownChronicles?: string[];
  discoveredRealms?: BiomeId[];
  metNpcs?: string[];
  knownSpells?: SpellId[];
  activeSpellId?: SpellId;
  treasureClues?: TreasureMapClue[];
  discoveredStructures?: string[];
  attunedWaystones?: string[];
  pinnedSpells?: SpellId[];
  customWaypoint?: {
    zoneId: BiomeId;
    x: number;
    y: number;
    label?: string;
  } | null;
  defeatedElites?: string[];
}

export interface TreasureMapClue {
  id: string;
  title: string;
  zoneId: BiomeId;
  x: number;
  y: number;
  tier: 1 | 2 | 3;
}

export interface PlayerCorpse {
  id: string;
  x: number;
  y: number;
  name: string;
  gold: number;
  items: GameItem[];
  zoneId?: BiomeId;
  interiorId?: string | null;
}

export type TileType =
  | 'grass'
  | 'dirt'
  | 'cobble'
  | 'forest_floor'
  | 'stone'
  | 'water'
  | 'ruins_floor'
  | 'wall'
  | 'forge_floor'
  | 'sand'
  | 'bridge'
  | 'wood_floor'
  | 'carpet';

export type BiomeId = 'valenford' | 'woods' | 'ironcrag' | 'ruins' | 'coast' | 'caldera';

export type NodeKind =
  | 'tree_oak'
  | 'tree_yew'
  | 'ore_copper'
  | 'ore_iron'
  | 'ore_mithril'
  | 'ore_obsidian'
  | 'herb_patch'
  | 'anvil_forge'
  | 'market_stall'
  | 'shrine'
  | 'treasure_chest'
  | 'waystone'
  | 'lantern'
  | 'bounty_board'
  | 'bank_chest'
  | 'campfire';

export interface Landmark {
  id: string;
  name: string;
  x: number;
  y: number;
  radius: number;
  biome: BiomeId;
  discovered: boolean;
  isSecret?: boolean;
  interiorId?: string;
}

export interface WorldNode {
  id: string;
  kind: NodeKind;
  name: string;
  x: number;
  y: number;
  hp: number;
  maxHp: number;
  respawnTimer: number;
  biome: BiomeId;
  blocksMovement: boolean;
  interiorId?: string;
  lockDifficulty?: 1 | 2 | 3;
  unlocked?: boolean;
  ttl?: number;
}

export type Alignment = 'good' | 'neutral' | 'evil';
export type CreatureDisposition = 'friendly' | 'neutral' | 'hostile';

export type EnemyKind =
  | 'wolf'
  | 'bandit'
  | 'bandit_archer'
  | 'golem'
  | 'skeleton'
  | 'lich_lord'
  // Real animals
  | 'hare'
  | 'fox'
  | 'seabird'
  | 'moss_turtle'
  | 'stag'
  | 'boar'
  | 'crab'
  | 'ram'
  // Fantastical creatures
  | 'lumimoth'
  | 'star_fawn'
  | 'jelly_wisp'
  | 'lantern_wisp'
  | 'crystal_fox'
  | 'tide_drake'
  | 'ember_salamander'
  | 'thorn_sprite'
  | 'ash_wyvern'
  | 'gloom_stalker';

export interface Enemy {
  id: string;
  kind: EnemyKind;
  name: string;
  disposition?: CreatureDisposition;
  alignment?: Alignment;
  provoked?: boolean;
  isElite?: boolean;
  eliteId?: string;
  eliteTitle?: string;
  x: number;
  y: number;
  homeX: number;
  homeY: number;
  facing: Direction;
  hp: number;
  maxHp: number;
  damage: number;
  speed: number;
  aggroRange: number;
  attackRange: number;
  attackCooldown: number;
  attackTimer: number;
  windupTimer: number; // telegraphed heavy strike / spell
  isBoss?: boolean;
  hitFlash: number;
  respawnTimer: number;
  dead: boolean;
  lootTable: string[];
  goldDrop: [number, number];
  walkCycle: number;
  aiState: 'idle' | 'chase' | 'windup' | 'recover';
  zoneId: BiomeId;
  interiorId?: string;
  wanderX?: number;
  wanderY?: number;
  wanderTimer?: number;
  wanderRadius?: number;
  interactCooldown?: number;
  slowTimer?: number;
  knockbackVx?: number;
  knockbackVy?: number;
}

export type CompanionStance = 'assist' | 'guard' | 'passive';
export type CreatureRarity = 'Common' | 'Wild' | 'Rare' | 'Mythic' | 'Apex';

export interface CreatureTamingSpec {
  kind: EnemyKind;
  label: string;
  isHuman: boolean;
  tameable: boolean;
  isRanged?: boolean;
  projectileColor?: string;
  minTaming: number;
  supplementalSkills?: { skill: SkillId; min: number }[];
  requiredItem?: { templateId: string; quantity: number; consume?: boolean };
  weakenBelowRatio?: number;
  rarityLabel: CreatureRarity;
  companionRole: 'melee' | 'ranged' | 'support';
  loreHint: string;
}

export interface TamedCompanion {
  id: string;
  kind: EnemyKind;
  name: string;
  x: number;
  y: number;
  facing: Direction;
  hp: number;
  maxHp: number;
  damage: number;
  speed: number;
  attackRange: number;
  attackCooldown: number;
  windupTimer: number;
  hitFlash: number;
  walkCycle: number;
  aiState: 'idle' | 'chase' | 'windup' | 'recover';
  stance: CompanionStance;
  active: boolean;
  isBoss?: boolean;
  rarityLabel: CreatureRarity;
  companionRole: 'melee' | 'ranged' | 'support';
  isRanged?: boolean;
  projectileColor?: string;
  tamedAtZone?: BiomeId;
  tameCount?: number;
  upgradeCount?: number;
  bonusHp?: number;
  bonusDamage?: number;
  bonusSpeed?: number;
  baseMaxHp?: number;
  baseDamage?: number;
  level?: number;
  xp?: number;
}

export interface GroundLoot {
  id: string;
  x: number;
  y: number;
  gold: number;
  items: GameItem[];
  ttl: number;
  pickupCooldown?: number;
  zoneId?: BiomeId;
  interiorId?: string | null;
}

export interface Projectile {
  id: string;
  x: number;
  y: number;
  vx: number;
  vy: number;
  damage: number;
  fromPlayer: boolean;
  color: string;
  radius: number;
  ttl: number;
  isArrow?: boolean;
  isCrit?: boolean;
  spellId?: SpellId;
  aoeRadius?: number;
  chainTargets?: number;
  lifeStealRatio?: number;
  slowDuration?: number;
}

export interface FloatingText {
  id: string;
  x: number;
  y: number;
  text: string;
  color: string;
  ttl: number;
  maxTtl: number;
}

export interface Particle {
  x: number;
  y: number;
  z: number;
  vx: number;
  vy: number;
  vz: number;
  color: string;
  size: number;
  ttl: number;
}

export interface NPC {
  id: string;
  name: string;
  title?: string;
  role:
    | 'Blacksmith'
    | 'Merchant'
    | 'Ranger'
    | 'Mayor'
    | 'BanditChief'
    | 'Alchemist'
    | 'Hermit'
    | 'Healer'
    | 'Herald'
    | 'Scholar'
    | 'Scout';
  alignment?: Alignment;
  x: number;
  y: number;
  homeX?: number;
  homeY?: number;
  patrolRadius?: number;
  patrolProgress?: number;
  pauseTimer?: number;
  facing: Direction;
  shirtColor: string;
  hairColor: string;
  skinColor: string;
  questId?: string;
  opensMarket?: 'smith_supply' | 'armory' | 'alchemist';
  opensForge?: boolean;
  interiorId?: string;
  zoneId: BiomeId;
  // Combat & mortality fields
  hp?: number;
  maxHp?: number;
  damage?: number;
  speed?: number;
  aggroRange?: number;
  attackRange?: number;
  attackCooldown?: number;
  windupTimer?: number;
  hitFlash?: number;
  respawnTimer?: number;
  dead?: boolean;
  provoked?: boolean;
  walkCycle?: number;
  aiState?: 'idle' | 'chase' | 'windup' | 'recover';
  goldDrop?: [number, number];
  lootTable?: string[];
}

export interface DialogueChoice {
  label: string;
  nextNodeId?: string;
  requiresSkill?: { skill: SkillId; min: number };
  requiresItem?: { templateId: string; quantity: number };
  effect?: {
    questId?: string;
    setQuestStage?: number;
    completeQuest?: boolean;
    branchChoice?: string;
    giveGold?: number;
    takeGold?: number;
    giveItem?: { templateId: string; quantity: number };
    takeItem?: { templateId: string; quantity: number };
    marketShift?: Record<string, number>;
    spawnGuardShift?: boolean;
    unlockRumorId?: string;
    unlockChronicleId?: string;
    unlockRealmId?: BiomeId;
  };
}

export interface DialogueNode {
  id: string;
  speaker: string;
  text: string;
  choices: DialogueChoice[];
}

export interface DialogueContext {
  appearance?: CharacterAppearance;
  reputation?: number;
  fame?: number;
  dayPhase?: 'Dawn' | 'Day' | 'Dusk' | 'Night';
  knownRumors?: string[];
}

export interface QuestProgress {
  id: string;
  title: string;
  giver: string;
  stage: number; // 0 = not started, 1..n = active, 99 = completed
  branch?: string;
  summary: string;
  objectives: Record<number, string>;
}

export interface MarketEvent {
  id: string;
  title: string;
  description: string;
  modifiers: Record<string, number>; // category or templateId -> multiplier delta
  remainingSec: number;
}

export interface EconomyState {
  supplyDemand: Record<string, number>; // templateId -> multiplier (0.6 to 1.8)
  activeEvent: MarketEvent | null;
  tickTimer: number;
}

export interface WorldMap {
  width: number;
  height: number;
  tiles: TileType[][];
  biomes: BiomeId[][];
}

export type BuildingKind =
  | 'smithy'
  | 'townhall'
  | 'apothecary'
  | 'sanctuary'
  | 'harbor'
  | 'caldera_hut'
  | 'dungeon_crypt'
  | 'watchtower'
  | 'cave_grotto'
  | 'secret_sanctum';

export interface BuildingPortal {
  id: string;
  name: string;
  subtitle?: string;
  kind: BuildingKind;
  interiorId: string;
  zoneId: BiomeId;
  overworldX: number;
  overworldY: number;
  doorX: number;
  doorY: number;
  interiorMap: WorldMap;
  spawnX: number;
  spawnY: number;
  exitDoorX: number;
  exitDoorY: number;
  ambientRgb: [number, number, number];
  isDungeon?: boolean;
  isSecret?: boolean;
  discovered?: boolean;
}

export interface ZonePortal {
  id: string;
  fromZone: BiomeId;
  toZone: BiomeId;
  label: string;
  x: number;
  y: number;
  targetX: number;
  targetY: number;
  direction: 'N' | 'S' | 'E' | 'W';
}

export interface ZoneData {
  id: BiomeId;
  name: string;
  map: WorldMap;
  nodes: WorldNode[];
  npcs: NPC[];
  enemies: Enemy[];
  landmarks: Landmark[];
  buildings: BuildingPortal[];
  portals: ZonePortal[];
}

export type RumorCategory = 'Quest Lead' | 'Secret & Loot' | 'Realm Lore' | 'Trade & Craft';

export interface RumorEntry {
  id: string;
  title: string;
  category: RumorCategory;
  region: BiomeId | 'all';
  sourceHint: string;
  text: string;
  starter?: boolean;
  questId?: string;
}

export interface NpcDirectoryEntry {
  id: string;
  name: string;
  role: string;
  zoneId: BiomeId;
  location: string;
  services: string[];
  questTitle?: string;
  notes: string;
}

export interface RealmLoreEntry {
  id: BiomeId;
  name: string;
  danger: string;
  routes: string[];
  resources: string[];
  sites: string[];
  description: string;
}

export interface HandbookSection {
  id: string;
  title: string;
  summary: string;
  bullets: { label: string; detail: string }[];
}

export interface StoryChronicleEntry {
  id: string;
  chapter: string;
  title: string;
  era: string;
  region: BiomeId | 'all';
  excerpt: string;
  paragraphs: string[];
}

export interface OriginStoryBlurb {
  origin: string;
  hookTitle: string;
  arrivalReason: string;
  summary: string;
  firstLead: string;
}

export interface NpcProfile {
  id: string;
  title: string;
  faction: string;
  dispositionNote: string;
  mannerism: string;
  gender: CharacterGender;
  hairStyle: HairStyle;
  facialHair: FacialHairStyle;
  chestArchetype: ArmorArchetype;
  chestMaterial: MaterialId;
  chestTrim: TrimStyle;
  chestStyle?: VisualStyle;
  headArchetype?: ArmorArchetype;
  headMaterial?: MaterialId;
  headDye?: string;
  headTrim?: TrimStyle;
  cloakColor?: string;
  legsArchetype?: ArmorArchetype;
  weaponArchetype?: WeaponArchetype;
  weaponMaterial?: MaterialId;
  offhandArchetype?: ArmorArchetype;
  offhandMaterial?: MaterialId;
  ambientBarks: {
    day: string[];
    night?: string[];
    questHook?: string[];
  };
}


