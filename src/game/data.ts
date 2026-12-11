import {
  Alignment,
  BiomeId,
  BuffKind,
  CharacterAppearance,
  CharacterOrigin,
  CreatureTamingSpec,
  DialogueContext,
  DialogueNode,
  Enemy,
  EnemyKind,
  EquipSlot,
  FacialHairStyle,
  FishingStats,
  GameItem,
  GuildContract,
  HairStyle,
  HandbookSection,
  ItemArchetype,
  ItemEnchantment,
  ItemStatRollInfo,
  ItemVisuals,
  MarketEvent,
  MaterialDef,
  MaterialId,
  NPC,
  NodeKind,
  NpcDirectoryEntry,
  NpcProfile,
  OriginStoryBlurb,
  PlayerState,
  QualityTier,
  QuestProgress,
  RealmLoreEntry,
  RumorEntry,
  SkillId,
  SkillInfo,
  SpellDef,
  SpellId,
  StoryChronicleEntry,
  TamedCompanion,
  TimedBuff,
  TreasureMapClue,
  TrimStyle,
  VisualStyle,
  WeatherKind,
  WorldNode,
} from './types';

export const SKILLS: SkillInfo[] = [
  { id: 'swordsmanship', name: 'Swordsmanship', category: 'Combat', description: 'Increases melee weapon damage and critical strike chance.' },
  { id: 'archery', name: 'Archery', category: 'Combat', description: 'Fires bows from range with [Space] / [Q] power arrows, boosting bolt velocity, piercing power, and crit chance.' },
  { id: 'tactics', name: 'Tactics', category: 'Combat', description: 'Improves attack speed, max stamina, and combat readiness.' },
  { id: 'parrying', name: 'Parrying', category: 'Combat', description: 'Reduces incoming damage when blocking with a shield or blade.' },
  { id: 'magery', name: 'Magery', category: 'Combat', description: 'Boosts arcane bolt damage, max mana, and mana recovery.' },
  { id: 'mining', name: 'Mining', category: 'Gathering', description: 'Yields more ore per strike and unlocks rare mithril & obsidian veins.' },
  { id: 'lumberjacking', name: 'Lumberjacking', category: 'Gathering', description: 'Harvests extra oak and yew timber from woodland trees.' },
  { id: 'fishing', name: 'Fishing', category: 'Gathering', description: 'Cast into rivers, lakes, springs, and coastal waters (6+ nearby water tiles) to haul tiered fish, sunken relics, treasure maps, and rare aquatic foes.' },
  { id: 'blacksmithing', name: 'Blacksmithing', category: 'Crafting', description: 'Unlocks higher-tier metals and boosts Masterwork forging odds.' },
  { id: 'tailoring', name: 'Tailoring', category: 'Crafting', description: 'Crafts finer leather armor, bows & cloaks with bonus stamina and dodge.' },
  { id: 'alchemy', name: 'Alchemy', category: 'Crafting', description: 'Brews healing tonics and timed elixirs (Fire Ward, Frost-Skin, Venom Edge, Treasure Luck) from herbs and fish essences.' },
  { id: 'cooking', name: 'Cooking', category: 'Crafting', description: 'Prepares campfire meals and hearty feasts from fish, venison, and herbs that grant multi-minute stat buffs.' },
  { id: 'tinkering', name: 'Tinkering', category: 'Crafting', description: 'Crafts lockpicks, repair kits, arrows, and oils—and picks locked treasure chests across frontier dungeons.' },
  { id: 'runecraft', name: 'Runecraft', category: 'Crafting', description: 'Identifies Unidentified Relics directly in your pack, levels from lore & shrines, and etches runes onto weapons & armor.' },
  { id: 'mercantile', name: 'Mercantile', category: 'Trade', description: 'Improves merchant buy/sell exchange rates across Valenford.' },
  { id: 'taming', name: 'Taming', category: 'Beastcraft', description: 'Calms and bonds with non-human creatures across the realms. Higher skill unlocks rarer beasts and strengthens companions.' },
  { id: 'cartography', name: 'Cartography', category: 'Exploration', description: 'Passively levels by clearing Fog of War and finding landmarks, dungeons, and secret areas. Expands reveal range, senses hidden entrances, and boosts Treasure Map & event finds.' },
  { id: 'athletics', name: 'Athletics', category: 'Fieldcraft', description: 'Passively levels by dodging, blocking, and traveling under load. Boosts max carry weight (+0.5 lb/lv), softens encumbrance, and cuts dodge stamina cost.' },
  { id: 'survival', name: 'Survival', category: 'Fieldcraft', description: 'Levels from foraging, wild water, camping, weather endurance & skinning. Slows hunger/thirst decay, yields bonus hides/meat, and reveals nearby creature tracks.' },
];

export interface SkillRankTier {
  min: number;
  title: string;
  fameReward: number;
  perkHint: string;
}

export const SKILL_RANK_TIERS: SkillRankTier[] = [
  { min: 0, title: 'Apprentice', fameReward: 0, perkHint: 'Foundation training' },
  { min: 25, title: 'Journeyman', fameReward: 15, perkHint: 'Steady form & mid-tier unlocks' },
  { min: 50, title: 'Artisan', fameReward: 30, perkHint: 'Proven craft & tier III mastery' },
  { min: 70, title: 'Expert', fameReward: 50, perkHint: 'Elite command & rare discoveries' },
  { min: 90, title: 'Master', fameReward: 85, perkHint: 'Renowned virtuoso across the realms' },
  { min: 100, title: 'Grandmaster', fameReward: 150, perkHint: 'Peak legend of Valenford' },
];

export function getSkillRankInfo(val: number): {
  current: SkillRankTier;
  next: SkillRankTier | null;
} {
  let current = SKILL_RANK_TIERS[0];
  let next: SkillRankTier | null = SKILL_RANK_TIERS[1];
  for (let i = SKILL_RANK_TIERS.length - 1; i >= 0; i--) {
    if (val >= SKILL_RANK_TIERS[i].min) {
      current = SKILL_RANK_TIERS[i];
      next = SKILL_RANK_TIERS[i + 1] ?? null;
      break;
    }
  }
  return { current, next };
}

/**
 * Deliberately paced XP divisor across 0–100:
 * ~3.2x slower than the original baseline at level 0, scaling smoothly to ~16.5x near 95.
 * Higher-tier nodes, tougher monsters, masterwork crafts, and high-value trades grant larger raw XP.
 */
export function computeSkillDifficulty(level: number): number {
  const lv = Math.max(0, Math.min(100, level));
  return 3.2 + lv * 0.085 + (lv * lv) / 1700;
}

export function getSkillMasterySummary(skillId: SkillId, level: number): string {
  const lv = Math.max(0, level);
  switch (skillId) {
    case 'swordsmanship':
      return `+${Math.floor(lv * 0.28)} Melee DMG · +${(lv * 0.15).toFixed(1)}% Crit · +${Math.floor(lv * 0.8)} Max HP`;
    case 'archery':
      return `+${Math.floor(lv * 0.34)} Bow DMG · +${(lv * 0.18).toFixed(1)}% Ranged Crit · ${Math.round(Math.min(45, lv * 0.45))}% Ammo Reuse`;
    case 'tactics':
      return `+${Math.floor(lv * 0.12)} Weapon DMG · +${Math.round(lv * 0.4)}% ATK Speed · +${Math.floor(lv * 0.6)} Max Stam`;
    case 'parrying':
      return `${Math.min(80, Math.round(45 + lv * 0.4))}% Block Mitigation · +${Math.floor(lv * 0.8)} Max HP`;
    case 'magery':
      return `+${Math.round(lv * 0.4)} Spell DMG · +${Math.floor(lv * 1.2)} Max MP · +${(lv * 0.03).toFixed(1)}/s MP Regen`;
    case 'mining':
      return `${12 + Math.floor(lv * 0.4)} Pick Power · ${
        lv >= 65 ? 'Obsidian & Mithril' : lv >= 45 ? 'Mithril (Obsidian @65)' : 'Copper & Iron (Mithril @45)'
      }`;
    case 'lumberjacking':
      return `${12 + Math.floor(lv * 0.4)} Chop Power · ${lv >= 30 ? 'Oak & Yew Heartwood' : 'Oak Timber (Yew @30)'}`;
    case 'blacksmithing': {
      const tierLabel =
        lv >= 80 ? 'Obsidian' : lv >= 65 ? 'Mithril' : lv >= 45 ? 'Steel' : lv >= 20 ? 'Iron' : 'Copper';
      return `Tier: ${tierLabel} · +15% Skill: Superior Craft · +30%+: Minor Enchant`;
    }
    case 'tailoring': {
      const tierLabel = lv >= 80 ? 'Obsidian' : lv >= 65 ? 'Mithril' : lv >= 35 ? 'Yew' : 'Oak & Hide';
      return `Tier: ${tierLabel} · +15% Skill: Superior Craft · +30%+: Minor Enchant`;
    }
    case 'alchemy': {
      const savePct = Math.min(40, Math.round(lv * 0.4));
      const durMult = Math.round(lv * 0.5);
      return `+${durMult}% Elixir Duration · ${savePct}% Brew Save · Unlock Tier III Tonics`;
    }
    case 'cooking': {
      const bonusPotency = Math.round(lv * 0.4);
      return `+${bonusPotency}% Meal Recovery · +${Math.round(lv * 0.5)}% Feast Duration`;
    }
    case 'tinkering': {
      const lockBonus = Math.round(lv * 0.65);
      const savePick = Math.min(55, Math.round(lv * 0.55));
      return `+${lockBonus}% Lockpick Odds · ${savePick}% Pick Save · +${Math.round(lv * 0.4)}% Repair Quality`;
    }
    case 'runecraft': {
      const disc = Math.round(lv * 0.4);
      const tierTxt = lv >= 55 ? 'Grand Runes' : lv >= 25 ? 'Adept Runes' : 'Minor Runes';
      return `Free In-Pack Relic ID · ${tierTxt} · +${disc}% Rune Etch Potency`;
    }
    case 'mercantile': {
      const buyDisc = Math.min(24, Math.round(lv * 0.25));
      const sellBonus = Math.min(35, Math.round(lv * 0.35));
      return `-${buyDisc}% Buy Prices · +${sellBonus}% Sell Value`;
    }
    case 'taming': {
      const dmgBonus = Math.round(lv * 0.45);
      const regen = (1.2 + lv * 0.025).toFixed(1);
      return `+${dmgBonus}% Companion Power · ${regen} HP/s Regen`;
    }
    case 'cartography': {
      const radius = getCartographyRevealRadius(lv);
      const senseRange = getCartographySecretSenseRange(lv);
      const findPct = Math.round(getCartographyTreasureChance(lv) * 100);
      return `Reveal ${radius}t · Secret Sense ${senseRange}t · ${findPct}% Treasure & Event Odds`;
    }
    case 'fishing': {
      const tier = lv >= 75 ? 'IV (Master)' : lv >= 50 ? 'III (Artisan)' : lv >= 25 ? 'II (Journeyman)' : 'I (Apprentice)';
      const treasurePct = (3 + lv * 0.14).toFixed(0);
      const speedPct = Math.round(lv * 0.35);
      return `Tier ${tier} · +${speedPct}% Bite Speed · ${treasurePct}% Treasure & Map Odds`;
    }
    case 'athletics': {
      const carryBonus = Math.round(lv * 0.5);
      const stamSave = Math.min(35, Math.round(lv * 0.35));
      return `+${carryBonus} lb Carry Cap · -${stamSave}% Dodge Cost · Softer Encumbrance`;
    }
    case 'survival': {
      const decaySave = Math.min(40, Math.round(lv * 0.4));
      const trackRange = Math.round(12 + lv * 0.25);
      const lootPct = Math.round(lv * 0.45);
      return `-${decaySave}% Needs Decay · +${lootPct}% Skinning Yield · Track ${trackRange}t`;
    }
  }
}

export type ResourceGroup = 'tree' | 'ore' | 'herb';

export function isResourceNodeKind(kind: NodeKind): boolean {
  return (
    kind === 'tree_oak' ||
    kind === 'tree_yew' ||
    kind === 'ore_copper' ||
    kind === 'ore_iron' ||
    kind === 'ore_mithril' ||
    kind === 'ore_obsidian' ||
    kind === 'herb_patch'
  );
}

export function getResourceGroup(kind: NodeKind): ResourceGroup | null {
  if (kind === 'tree_oak' || kind === 'tree_yew') return 'tree';
  if (
    kind === 'ore_copper' ||
    kind === 'ore_iron' ||
    kind === 'ore_mithril' ||
    kind === 'ore_obsidian'
  ) {
    return 'ore';
  }
  if (kind === 'herb_patch') return 'herb';
  return null;
}

export function getResourceBaseRespawnSeconds(kind: NodeKind): number {
  switch (kind) {
    case 'herb_patch':
      return 30;
    case 'tree_oak':
      return 35;
    case 'tree_yew':
      return 55;
    case 'ore_copper':
      return 35;
    case 'ore_iron':
      return 50;
    case 'ore_mithril':
      return 75;
    case 'ore_obsidian':
      return 95;
    default:
      return 35;
  }
}

export interface NodeDepletionPenalty {
  baseSeconds: number;
  recoveryRate: number;
  effectiveSeconds: number;
  localSameType: number;
  zoneSameType: number;
  totalPressure: number;
}

/**
 * Slows resource regrowth dynamically based on how many nearby & biome-wide nodes
 * are currently depleted, discouraging clear-cutting groves or strip-mining ridges.
 */
export function computeNodeDepletionPenalty(
  target: WorldNode,
  respawningNodes: Iterable<WorldNode>
): NodeDepletionPenalty {
  const baseSeconds = getResourceBaseRespawnSeconds(target.kind);
  const targetGroup = getResourceGroup(target.kind);
  if (!targetGroup) {
    return {
      baseSeconds,
      recoveryRate: 1,
      effectiveSeconds: baseSeconds,
      localSameType: 0,
      zoneSameType: 0,
      totalPressure: 0,
    };
  }

  let localSameType = 0;
  let localOtherResource = 0;
  let zoneSameType = 0;
  const localRadius = 20;

  for (const other of respawningNodes) {
    if (other === target || other.respawnTimer <= 0) continue;
    if (other.biome !== target.biome) continue;
    const otherGroup = getResourceGroup(other.kind);
    if (!otherGroup) continue;

    const dx = other.x - target.x;
    const dy = other.y - target.y;
    const inLocalArea = dx * dx + dy * dy <= localRadius * localRadius;

    if (otherGroup === targetGroup) {
      zoneSameType++;
      if (inLocalArea) localSameType++;
    } else if (inLocalArea) {
      localOtherResource++;
    }
  }

  const localPressure = localSameType * 0.42 + localOtherResource * 0.16;
  const zonePressure = Math.max(0, zoneSameType - localSameType) * 0.08;
  const totalPressure = Math.min(5.0, localPressure + zonePressure);
  const recoveryRate = 1 / (1 + totalPressure);

  return {
    baseSeconds,
    recoveryRate,
    effectiveSeconds: Math.round(baseSeconds / recoveryRate),
    localSameType,
    zoneSameType,
    totalPressure,
  };
}

export const MATERIALS: Record<MaterialId, MaterialDef> = {
  oak: {
    id: 'oak',
    name: 'Oak Timber',
    tier: 1,
    primaryColor: '#8d5b34',
    highlightColor: '#b87d4b',
    shadowColor: '#5c381c',
    damageBonus: 2,
    armorBonus: 2,
    durabilityBase: 45,
    valueMult: 1,
    skillRequired: 0,
  },
  yew: {
    id: 'yew',
    name: 'Yew Heartwood',
    tier: 3,
    primaryColor: '#6d3c2c',
    highlightColor: '#9e5840',
    shadowColor: '#452217',
    damageBonus: 6,
    armorBonus: 5,
    durabilityBase: 70,
    valueMult: 1.8,
    skillRequired: 35,
  },
  leather: {
    id: 'leather',
    name: 'Cured Hide',
    tier: 1,
    primaryColor: '#7a4928',
    highlightColor: '#a6683c',
    shadowColor: '#4d2b15',
    damageBonus: 0,
    armorBonus: 3,
    durabilityBase: 55,
    valueMult: 1.1,
    skillRequired: 0,
  },
  copper: {
    id: 'copper',
    name: 'Copper',
    tier: 1,
    primaryColor: '#c26b3d',
    highlightColor: '#e69463',
    shadowColor: '#7d3f1f',
    damageBonus: 4,
    armorBonus: 4,
    durabilityBase: 60,
    valueMult: 1.2,
    skillRequired: 0,
  },
  iron: {
    id: 'iron',
    name: 'Iron',
    tier: 2,
    primaryColor: '#8d96a3',
    highlightColor: '#c4cdd9',
    shadowColor: '#545b66',
    damageBonus: 7,
    armorBonus: 7,
    durabilityBase: 85,
    valueMult: 1.6,
    skillRequired: 20,
  },
  steel: {
    id: 'steel',
    name: 'Tempered Steel',
    tier: 3,
    primaryColor: '#a6b8cc',
    highlightColor: '#e1ebf5',
    shadowColor: '#5a6b7d',
    damageBonus: 11,
    armorBonus: 11,
    durabilityBase: 110,
    valueMult: 2.4,
    skillRequired: 45,
  },
  mithril: {
    id: 'mithril',
    name: 'Mithril',
    tier: 4,
    primaryColor: '#5ea4c7',
    highlightColor: '#a8e2ff',
    shadowColor: '#31627d',
    damageBonus: 16,
    armorBonus: 15,
    durabilityBase: 145,
    valueMult: 3.8,
    skillRequired: 65,
  },
  obsidian: {
    id: 'obsidian',
    name: 'Volcanic Obsidian',
    tier: 5,
    primaryColor: '#3a2d4d',
    highlightColor: '#8b68bd',
    shadowColor: '#1b1426',
    damageBonus: 21,
    armorBonus: 19,
    durabilityBase: 175,
    valueMult: 5.2,
    skillRequired: 80,
  },
};

export interface ForgeBlueprint {
  archetype: ItemArchetype;
  name: string;
  slot: EquipSlot;
  craftSkill: 'blacksmithing' | 'tailoring';
  allowedMaterials: MaterialId[];
  costQty: number;
  secondaryRes?: { templateId: string; name: string; qty: number };
  baseDamage: number;
  baseArmor: number;
  baseValue: number;
  speedMod: number;
  critBonus: number;
  magicBonus: number;
  description: string;
}

export const FORGE_BLUEPRINTS: ForgeBlueprint[] = [
  {
    archetype: 'dagger',
    name: 'Dirk Dagger',
    slot: 'weapon',
    craftSkill: 'blacksmithing',
    allowedMaterials: ['copper', 'iron', 'steel', 'mithril', 'obsidian'],
    costQty: 2,
    baseDamage: 7,
    baseArmor: 0,
    baseValue: 28,
    speedMod: 1.25,
    critBonus: 0.14,
    magicBonus: 0,
    description: 'Swift close-quarters blade with high critical strike potential.',
  },
  {
    archetype: 'shortsword',
    name: 'Shortsword',
    slot: 'weapon',
    craftSkill: 'blacksmithing',
    allowedMaterials: ['copper', 'iron', 'steel', 'mithril', 'obsidian'],
    costQty: 3,
    baseDamage: 10,
    baseArmor: 0,
    baseValue: 42,
    speedMod: 1.1,
    critBonus: 0.08,
    magicBonus: 0,
    description: 'Balanced single-handed blade favored by Valenford militia.',
  },
  {
    archetype: 'broadsword',
    name: 'Broadsword',
    slot: 'weapon',
    craftSkill: 'blacksmithing',
    allowedMaterials: ['copper', 'iron', 'steel', 'mithril', 'obsidian'],
    costQty: 4,
    secondaryRes: { templateId: 'cured_hide', name: 'Cured Hide', qty: 1 },
    baseDamage: 14,
    baseArmor: 1,
    baseValue: 64,
    speedMod: 1.0,
    critBonus: 0.06,
    magicBonus: 0,
    description: 'Wide-bladed knightly sword built for sustained melee.',
  },
  {
    archetype: 'battleaxe',
    name: 'Battleaxe',
    slot: 'weapon',
    craftSkill: 'blacksmithing',
    allowedMaterials: ['copper', 'iron', 'steel', 'mithril', 'obsidian'],
    costQty: 5,
    secondaryRes: { templateId: 'oak_timber', name: 'Oak Timber', qty: 2 },
    baseDamage: 18,
    baseArmor: 0,
    baseValue: 78,
    speedMod: 0.86,
    critBonus: 0.11,
    magicBonus: 0,
    description: 'Heavy cleaving axe capable of shattering bandit shields.',
  },
  {
    archetype: 'greatsword',
    name: 'Greatsword',
    slot: 'weapon',
    craftSkill: 'blacksmithing',
    allowedMaterials: ['iron', 'steel', 'mithril', 'obsidian'],
    costQty: 6,
    secondaryRes: { templateId: 'cured_hide', name: 'Cured Hide', qty: 2 },
    baseDamage: 22,
    baseArmor: 2,
    baseValue: 110,
    speedMod: 0.78,
    critBonus: 0.12,
    magicBonus: 0,
    description: 'Two-handed colossus of the forge with sweeping reach.',
  },
  {
    archetype: 'warstaff',
    name: 'Runed Warstaff',
    slot: 'weapon',
    craftSkill: 'tailoring',
    allowedMaterials: ['oak', 'yew', 'mithril', 'obsidian'],
    costQty: 3,
    secondaryRes: { templateId: 'arcane_herb', name: 'Moonleaf Herb', qty: 2 },
    baseDamage: 9,
    baseArmor: 0,
    baseValue: 68,
    speedMod: 1.0,
    critBonus: 0.05,
    magicBonus: 14,
    description: 'Channels arcane bolts and deepens spell reserves.',
  },
  {
    archetype: 'bow',
    name: 'Recurve Bow',
    slot: 'weapon',
    craftSkill: 'tailoring',
    allowedMaterials: ['oak', 'yew', 'mithril', 'obsidian'],
    costQty: 3,
    secondaryRes: { templateId: 'cured_hide', name: 'Cured Hide', qty: 2 },
    baseDamage: 12,
    baseArmor: 0,
    baseValue: 56,
    speedMod: 1.06,
    critBonus: 0.1,
    magicBonus: 0,
    description: 'Laminated recurve hunting bow firing swift arrows at range ([Space] shoot, [Q] twin power volley).',
  },
  {
    archetype: 'jerkin',
    name: 'Reinforced Jerkin',
    slot: 'chest',
    craftSkill: 'tailoring',
    allowedMaterials: ['leather', 'copper', 'iron'],
    costQty: 4,
    baseDamage: 0,
    baseArmor: 7,
    baseValue: 48,
    speedMod: 1.05,
    critBonus: 0.03,
    magicBonus: 0,
    description: 'Supple torso armor offering agility and solid protection.',
  },
  {
    archetype: 'hauberk',
    name: 'Chain Hauberk',
    slot: 'chest',
    craftSkill: 'blacksmithing',
    allowedMaterials: ['copper', 'iron', 'steel', 'mithril'],
    costQty: 5,
    baseDamage: 0,
    baseArmor: 11,
    baseValue: 82,
    speedMod: 1.0,
    critBonus: 0,
    magicBonus: 0,
    description: 'Interlocking rings forged to deflect slashing blows.',
  },
  {
    archetype: 'plate',
    name: 'Cuirass Plate',
    slot: 'chest',
    craftSkill: 'blacksmithing',
    allowedMaterials: ['iron', 'steel', 'mithril', 'obsidian'],
    costQty: 7,
    secondaryRes: { templateId: 'cured_hide', name: 'Cured Hide', qty: 2 },
    baseDamage: 0,
    baseArmor: 17,
    baseValue: 130,
    speedMod: 0.94,
    critBonus: 0,
    magicBonus: 0,
    description: 'Articulated full-chest armor prized by seasoned knights.',
  },
  {
    archetype: 'hood',
    name: 'Ranger Hood',
    slot: 'head',
    craftSkill: 'tailoring',
    allowedMaterials: ['leather', 'oak', 'yew', 'mithril'],
    costQty: 2,
    baseDamage: 0,
    baseArmor: 3,
    baseValue: 26,
    speedMod: 1.03,
    critBonus: 0.02,
    magicBonus: 3,
    description: 'Stitched traveling cowl that keeps keen sight and nimble footing.',
  },
  {
    archetype: 'ironhelm',
    name: 'Nasal Helm',
    slot: 'head',
    craftSkill: 'blacksmithing',
    allowedMaterials: ['copper', 'iron', 'steel', 'mithril'],
    costQty: 3,
    baseDamage: 0,
    baseArmor: 5,
    baseValue: 40,
    speedMod: 1.0,
    critBonus: 0,
    magicBonus: 0,
    description: 'Open-faced helm guarding brow and crown without obscuring sight.',
  },
  {
    archetype: 'greathelm',
    name: 'Visored Greathelm',
    slot: 'head',
    craftSkill: 'blacksmithing',
    allowedMaterials: ['iron', 'steel', 'mithril', 'obsidian'],
    costQty: 4,
    baseDamage: 0,
    baseArmor: 9,
    baseValue: 74,
    speedMod: 1.0,
    critBonus: 0,
    magicBonus: 0,
    description: 'Enclosed knightly helm built to turn aside heavy strikes.',
  },
  {
    archetype: 'crownedhelm',
    name: 'Sovereign Crowned Helm',
    slot: 'head',
    craftSkill: 'blacksmithing',
    allowedMaterials: ['steel', 'mithril', 'obsidian'],
    costQty: 5,
    secondaryRes: { templateId: 'arcane_herb', name: 'Moonleaf Herb', qty: 1 },
    baseDamage: 2,
    baseArmor: 12,
    baseValue: 125,
    speedMod: 1.0,
    critBonus: 0.04,
    magicBonus: 5,
    description: 'Masterwork war-crown etched with ancient guild wards.',
  },
  {
    archetype: 'leather_greaves',
    name: 'Ranger Greaves',
    slot: 'legs',
    craftSkill: 'tailoring',
    allowedMaterials: ['leather', 'oak', 'yew', 'mithril'],
    costQty: 3,
    baseDamage: 0,
    baseArmor: 4,
    baseValue: 34,
    speedMod: 1.04,
    critBonus: 0.01,
    magicBonus: 0,
    description: 'Reinforced thigh guards and supple boots built for long marches.',
  },
  {
    archetype: 'chain_leggings',
    name: 'Chain Leggings',
    slot: 'legs',
    craftSkill: 'blacksmithing',
    allowedMaterials: ['copper', 'iron', 'steel', 'mithril'],
    costQty: 4,
    baseDamage: 0,
    baseArmor: 7,
    baseValue: 58,
    speedMod: 1.0,
    critBonus: 0,
    magicBonus: 0,
    description: 'Riveted mail chausses protecting knee and shin in melee.',
  },
  {
    archetype: 'plate_greaves',
    name: 'Plate Greaves',
    slot: 'legs',
    craftSkill: 'blacksmithing',
    allowedMaterials: ['iron', 'steel', 'mithril', 'obsidian'],
    costQty: 5,
    secondaryRes: { templateId: 'cured_hide', name: 'Cured Hide', qty: 1 },
    baseDamage: 0,
    baseArmor: 11,
    baseValue: 96,
    speedMod: 0.96,
    critBonus: 0,
    magicBonus: 0,
    description: 'Articulated steel-shod greaves anchored with leather straps.',
  },
  {
    archetype: 'bracers',
    name: 'Studded Vambraces',
    slot: 'arms',
    craftSkill: 'tailoring',
    allowedMaterials: ['leather', 'copper', 'iron', 'mithril'],
    costQty: 2,
    baseDamage: 1,
    baseArmor: 3,
    baseValue: 28,
    speedMod: 1.02,
    critBonus: 0.02,
    magicBonus: 0,
    description: 'Fitted forearm guards that steady strikes and quicken parries.',
  },
  {
    archetype: 'chain_gloves',
    name: 'Mail Gauntlets',
    slot: 'arms',
    craftSkill: 'blacksmithing',
    allowedMaterials: ['copper', 'iron', 'steel', 'mithril'],
    costQty: 3,
    baseDamage: 2,
    baseArmor: 5,
    baseValue: 48,
    speedMod: 1.0,
    critBonus: 0.02,
    magicBonus: 0,
    description: 'Linked mail cuffs and knuckle guards for steady weapon grip.',
  },
  {
    archetype: 'plate_gauntlets',
    name: 'Crusader Gauntlets',
    slot: 'arms',
    craftSkill: 'blacksmithing',
    allowedMaterials: ['iron', 'steel', 'mithril', 'obsidian'],
    costQty: 4,
    baseDamage: 3,
    baseArmor: 8,
    baseValue: 82,
    speedMod: 0.98,
    critBonus: 0.03,
    magicBonus: 0,
    description: 'Fluted steel gauntlets adding crushing weight to every swing.',
  },
  {
    archetype: 'buckler',
    name: 'Oak Buckler',
    slot: 'offhand',
    craftSkill: 'tailoring',
    allowedMaterials: ['oak', 'yew', 'copper', 'iron'],
    costQty: 3,
    baseDamage: 0,
    baseArmor: 5,
    baseValue: 35,
    speedMod: 1.05,
    critBonus: 0,
    magicBonus: 0,
    description: 'Compact round shield ideal for brisk parries.',
  },
  {
    archetype: 'kiteshield',
    name: 'Kite Shield',
    slot: 'offhand',
    craftSkill: 'blacksmithing',
    allowedMaterials: ['copper', 'iron', 'steel', 'mithril', 'obsidian'],
    costQty: 4,
    secondaryRes: { templateId: 'oak_timber', name: 'Oak Timber', qty: 1 },
    baseDamage: 0,
    baseArmor: 9,
    baseValue: 68,
    speedMod: 1.0,
    critBonus: 0,
    magicBonus: 0,
    description: 'Teardrop infantry shield emblazoned with custom trim.',
  },
  {
    archetype: 'towershield',
    name: 'Bulwark Tower Shield',
    slot: 'offhand',
    craftSkill: 'blacksmithing',
    allowedMaterials: ['iron', 'steel', 'mithril', 'obsidian'],
    costQty: 6,
    baseDamage: 0,
    baseArmor: 14,
    baseValue: 112,
    speedMod: 0.94,
    critBonus: 0,
    magicBonus: 0,
    description: 'Massive fortress shield capable of halting boss charges.',
  },
  {
    archetype: 'grimoire',
    name: 'Arcane Grimoire',
    slot: 'offhand',
    craftSkill: 'tailoring',
    allowedMaterials: ['leather', 'oak', 'yew', 'mithril'],
    costQty: 2,
    secondaryRes: { templateId: 'arcane_herb', name: 'Moonleaf Herb', qty: 2 },
    baseDamage: 0,
    baseArmor: 2,
    baseValue: 58,
    speedMod: 1.02,
    critBonus: 0.02,
    magicBonus: 10,
    description: 'Bound spellbook carried in the offhand to amplify arcane bolts.',
  },
  {
    archetype: 'parryblade',
    name: 'Main-Gauche Dirk',
    slot: 'offhand',
    craftSkill: 'blacksmithing',
    allowedMaterials: ['copper', 'iron', 'steel', 'mithril', 'obsidian'],
    costQty: 2,
    baseDamage: 4,
    baseArmor: 3,
    baseValue: 46,
    speedMod: 1.04,
    critBonus: 0.06,
    magicBonus: 0,
    description: 'Offhand parrying dagger built to turn blades and punish openings.',
  },
  {
    archetype: 'fishing_rod',
    name: "Angler's Rod",
    slot: 'offhand',
    craftSkill: 'tailoring',
    allowedMaterials: ['oak', 'yew', 'mithril'],
    costQty: 3,
    secondaryRes: { templateId: 'cured_hide', name: 'Cured Hide', qty: 1 },
    baseDamage: 1,
    baseArmor: 1,
    baseValue: 42,
    speedMod: 1.04,
    critBonus: 0.04,
    magicBonus: 2,
    description: 'Balanced whip-flex fishing rod carved for deep waters. Boosts bite speed, fish tier odds, and sunken treasure finds when equipped or carried.',
  },
  {
    archetype: 'cloak',
    name: 'Woven Mantle',
    slot: 'cloak',
    craftSkill: 'tailoring',
    allowedMaterials: ['leather', 'oak', 'yew', 'mithril'],
    costQty: 3,
    baseDamage: 0,
    baseArmor: 3,
    baseValue: 44,
    speedMod: 1.05,
    critBonus: 0.03,
    magicBonus: 6,
    description: 'Dyed traveler cloak that bolsters stamina and arcane flow.',
  },
  {
    archetype: 'signet_ring',
    name: 'Guild Signet Ring',
    slot: 'ring',
    craftSkill: 'blacksmithing',
    allowedMaterials: ['copper', 'iron', 'steel', 'mithril', 'obsidian'],
    costQty: 1,
    baseDamage: 2,
    baseArmor: 1,
    baseValue: 38,
    speedMod: 1.0,
    critBonus: 0.04,
    magicBonus: 3,
    description: 'Stamped artisan band honing precision and melee strikes.',
  },
  {
    archetype: 'gem_ring',
    name: 'Moonstone Ring',
    slot: 'ring',
    craftSkill: 'tailoring',
    allowedMaterials: ['copper', 'mithril', 'obsidian'],
    costQty: 1,
    secondaryRes: { templateId: 'arcane_herb', name: 'Moonleaf Herb', qty: 1 },
    baseDamage: 0,
    baseArmor: 1,
    baseValue: 48,
    speedMod: 1.0,
    critBonus: 0.03,
    magicBonus: 7,
    description: 'Silver-filigree band inset with an arcane-resonant stone.',
  },
  {
    archetype: 'cuff_bracelet',
    name: 'Engraved Wrist Cuff',
    slot: 'bracelet',
    craftSkill: 'blacksmithing',
    allowedMaterials: ['copper', 'iron', 'steel', 'mithril', 'obsidian'],
    costQty: 2,
    baseDamage: 2,
    baseArmor: 2,
    baseValue: 44,
    speedMod: 1.03,
    critBonus: 0.03,
    magicBonus: 2,
    description: 'Balanced wrist cuff that steadies swordplay and footwork.',
  },
  {
    archetype: 'runed_bangle',
    name: 'Warded Bangle',
    slot: 'bracelet',
    craftSkill: 'tailoring',
    allowedMaterials: ['oak', 'yew', 'mithril', 'obsidian'],
    costQty: 2,
    secondaryRes: { templateId: 'arcane_herb', name: 'Moonleaf Herb', qty: 1 },
    baseDamage: 0,
    baseArmor: 2,
    baseValue: 52,
    speedMod: 1.03,
    critBonus: 0.02,
    magicBonus: 6,
    description: 'Carved charm bracelet etched with protective sigils.',
  },
  {
    archetype: 'pendant',
    name: 'Talisman Pendant',
    slot: 'necklace',
    craftSkill: 'blacksmithing',
    allowedMaterials: ['copper', 'iron', 'steel', 'mithril', 'obsidian'],
    costQty: 2,
    secondaryRes: { templateId: 'cured_hide', name: 'Cured Hide', qty: 1 },
    baseDamage: 1,
    baseArmor: 3,
    baseValue: 50,
    speedMod: 1.0,
    critBonus: 0.03,
    magicBonus: 5,
    description: 'Heavy medallion hung on cord to guard the heart and focus spirit.',
  },
  {
    archetype: 'amulet',
    name: 'Archmage Amulet',
    slot: 'necklace',
    craftSkill: 'tailoring',
    allowedMaterials: ['yew', 'mithril', 'obsidian'],
    costQty: 1,
    secondaryRes: { templateId: 'arcane_herb', name: 'Moonleaf Herb', qty: 2 },
    baseDamage: 0,
    baseArmor: 2,
    baseValue: 74,
    speedMod: 1.01,
    critBonus: 0.02,
    magicBonus: 11,
    description: 'Channeling jewel suspended on fine chain to empower spellcraft.',
  },
];

export const MATERIAL_TO_RESOURCE_ID: Record<MaterialId, string> = {
  oak: 'oak_timber',
  yew: 'yew_timber',
  leather: 'cured_hide',
  copper: 'copper_ingot',
  iron: 'iron_ingot',
  steel: 'steel_ingot',
  mithril: 'mithril_ingot',
  obsidian: 'obsidian_shard',
};

export const RESOURCE_ITEMS: Record<string, Omit<GameItem, 'id' | 'quantity'>> = {
  copper_ore: {
    templateId: 'copper_ore',
    name: 'Copper Ore',
    category: 'resource',
    stackable: true,
    baseValue: 6,
    description: 'Raw greenish-orange ore mined from Ironcrag veins. Smelt into Copper Ingots.',
  },
  iron_ore: {
    templateId: 'iron_ore',
    name: 'Iron Ore',
    category: 'resource',
    stackable: true,
    baseValue: 11,
    description: 'Dense grey ore ready for the smelter.',
  },
  mithril_ore: {
    templateId: 'mithril_ore',
    name: 'Mithril Ore',
    category: 'resource',
    stackable: true,
    baseValue: 28,
    description: 'Luminous silver-blue ore prized by Grandmaster smiths.',
  },
  obsidian_shard: {
    templateId: 'obsidian_shard',
    name: 'Obsidian Shard',
    category: 'resource',
    stackable: true,
    baseValue: 42,
    description: 'Razor-sharp volcanic glass pulsing with dark heat.',
  },
  copper_ingot: {
    templateId: 'copper_ingot',
    name: 'Copper Ingot',
    category: 'resource',
    stackable: true,
    baseValue: 10,
    description: 'Refined copper bar used in early weapon and armor smithing.',
  },
  iron_ingot: {
    templateId: 'iron_ingot',
    name: 'Iron Ingot',
    category: 'resource',
    stackable: true,
    baseValue: 18,
    description: 'Sturdy forged iron bar.',
  },
  steel_ingot: {
    templateId: 'steel_ingot',
    name: 'Steel Ingot',
    category: 'resource',
    stackable: true,
    baseValue: 30,
    description: 'Carbon-hardened iron smelted with coal.',
  },
  mithril_ingot: {
    templateId: 'mithril_ingot',
    name: 'Mithril Ingot',
    category: 'resource',
    stackable: true,
    baseValue: 52,
    description: 'Featherweight, shimmering bar of mythic strength.',
  },
  oak_timber: {
    templateId: 'oak_timber',
    name: 'Oak Timber',
    category: 'resource',
    stackable: true,
    baseValue: 7,
    description: 'Seasoned hardwood logs chopped in Whispering Woods.',
  },
  yew_timber: {
    templateId: 'yew_timber',
    name: 'Yew Heartwood',
    category: 'resource',
    stackable: true,
    baseValue: 20,
    description: 'Resilient crimson-grained wood ideal for staves and shields.',
  },
  cured_hide: {
    templateId: 'cured_hide',
    name: 'Cured Hide',
    category: 'resource',
    stackable: true,
    baseValue: 12,
    description: 'Tanned wolf and beast pelts used in leatherwork and hilts.',
  },
  arcane_herb: {
    templateId: 'arcane_herb',
    name: 'Moonleaf Herb',
    category: 'resource',
    stackable: true,
    baseValue: 14,
    description: 'Silvery woodland herb used for alchemical tonics, staves, and Adept spellcraft.',
  },
  fey_dust: {
    templateId: 'fey_dust',
    name: 'Luminous Fey-Pollen',
    category: 'resource',
    stackable: true,
    baseValue: 24,
    description: 'Shimmering spore-dust gathered from rare Moonleaf blooms and woodland fey creatures. Required for Adept & Master spells.',
  },
  spider_venom: {
    templateId: 'spider_venom',
    name: 'Venomous Fang Sac',
    category: 'resource',
    stackable: true,
    baseValue: 22,
    description: 'Potent toxin gland harvested from giant spiders, scuttlers, and marsh lurkers. Channelled in Blighted Miasma.',
  },
  ectoplasm: {
    templateId: 'ectoplasm',
    name: 'Spectral Ectoplasm',
    category: 'resource',
    stackable: true,
    baseValue: 44,
    description: 'Chilled ethereal residue dropped by wraiths, skeletal mages, and undead knights in the Haunted Ruins.',
  },
  wyvern_scale: {
    templateId: 'wyvern_scale',
    name: 'Cinderheart Scale',
    category: 'resource',
    stackable: true,
    baseValue: 68,
    description: 'Incandescent draconic scale shed by Ash Wyverns, Salamanders, and Caldera Golems. Used in Archmage incantations.',
  },
  coal: {
    templateId: 'coal',
    name: 'Forge Coal',
    category: 'resource',
    stackable: true,
    baseValue: 9,
    description: 'High-heat coal required to alloy Iron into Tempered Steel.',
  },
  taming_treat: {
    templateId: 'taming_treat',
    name: 'Savory Beast Treat',
    category: 'resource',
    stackable: true,
    baseValue: 12,
    description: 'Honeyed jerky biscuit used to coax wild beasts into bonding.',
  },
  silken_snare: {
    templateId: 'silken_snare',
    name: 'Silken Beast Snare',
    category: 'resource',
    stackable: true,
    baseValue: 26,
    description: 'Supple braided tether that calms swift coastal and mountain predators.',
  },
  rune_tether: {
    templateId: 'rune_tether',
    name: 'Runed Binding Sigil',
    category: 'resource',
    stackable: true,
    baseValue: 58,
    description: 'Etched arcane talisman used when taming fey, shadow, and undead creatures.',
  },
  ember_lure: {
    templateId: 'ember_lure',
    name: 'Ember-Spice Lure',
    category: 'resource',
    stackable: true,
    baseValue: 64,
    description: 'Fiery volcanic spice charm prized by salamanders, drakes, and ash wyverns.',
  },
  soul_seal: {
    templateId: 'soul_seal',
    name: 'Sovereign Soul-Seal',
    category: 'resource',
    stackable: true,
    baseValue: 140,
    description: 'Ancient reliquary seal required to bind apex arcane sovereigns.',
  },
  healing_potion: {
    templateId: 'healing_potion',
    name: 'Crimson Vial',
    category: 'consumable',
    stackable: true,
    baseValue: 22,
    healHp: 45,
    restoreWater: 15,
    description: 'Restores 45 Health and 15 Hydration immediately.',
  },
  mana_potion: {
    templateId: 'mana_potion',
    name: 'Sapphire Draught',
    category: 'consumable',
    stackable: true,
    baseValue: 24,
    healMp: 40,
    restoreWater: 20,
    description: 'Restores 40 Mana and 20 Hydration immediately.',
  },
  bandage: {
    templateId: 'bandage',
    name: 'Linen Bandage',
    category: 'consumable',
    stackable: true,
    baseValue: 10,
    healHp: 22,
    healStam: 20,
    description: 'Binds wounds for 22 Health and 20 Stamina.',
  },
  wild_berries: {
    templateId: 'wild_berries',
    name: 'Wild Berries',
    category: 'consumable',
    stackable: true,
    baseValue: 5,
    healHp: 8,
    restoreFood: 22,
    restoreWater: 10,
    description: 'Sweet foraged berries. Restores 22 Food, 10 Water, and 8 HP.',
  },
  hearth_bread: {
    templateId: 'hearth_bread',
    name: 'Hearthloaf Bread',
    category: 'consumable',
    stackable: true,
    baseValue: 8,
    healHp: 12,
    restoreFood: 40,
    description: 'Crusty baked loaf from Valenford ovens. Restores 40 Food and 12 HP.',
  },
  trail_rations: {
    templateId: 'trail_rations',
    name: 'Trail Rations',
    category: 'consumable',
    stackable: true,
    baseValue: 14,
    healHp: 12,
    healStam: 18,
    restoreFood: 55,
    description: 'Salted journey provisions. Restores 55 Food, 18 Stamina, and 12 HP.',
  },
  roasted_venison: {
    templateId: 'roasted_venison',
    name: 'Roasted Venison',
    category: 'consumable',
    stackable: true,
    baseValue: 22,
    healHp: 25,
    healStam: 25,
    restoreFood: 75,
    description: 'Savory seared cut. Restores 75 Food, 25 HP, and 25 Stamina.',
  },
  spring_waterskin: {
    templateId: 'spring_waterskin',
    name: 'Spring Waterskin',
    category: 'consumable',
    stackable: true,
    baseValue: 9,
    healStam: 15,
    restoreWater: 65,
    description: 'Cool spring water. Restores 65 Water and 15 Stamina.',
  },
  spiced_cider: {
    templateId: 'spiced_cider',
    name: 'Valenford Spiced Cider',
    category: 'consumable',
    stackable: true,
    baseValue: 16,
    healMp: 18,
    restoreFood: 18,
    restoreWater: 55,
    restoreRest: 12,
    description: 'Warm spiced cider. Restores 55 Water, 18 Food, 12 Rest, and 18 MP.',
  },
  treasure_map: {
    templateId: 'treasure_map',
    name: 'Weathered Treasure Map',
    category: 'consumable',
    stackable: true,
    baseValue: 48,
    description: 'Use from your pack to chart a buried treasure X-mark onto your Atlas. Cartography raises the odds of finding high-tier caches.',
  },
  // --- Fishing Bait & Lures ---
  bait_grub: {
    templateId: 'bait_grub',
    name: 'Grub & Berry Bait',
    category: 'resource',
    stackable: true,
    baseValue: 6,
    description: 'Fresh river-grub and crushed berry bait. Auto-consumed on Fishing casts (+15% Bite Speed, +10% Tier Luck).',
  },
  lure_copper: {
    templateId: 'lure_copper',
    name: 'Copper Spinner Lure',
    category: 'resource',
    stackable: true,
    baseValue: 16,
    description: 'Glinting copper spoon-lure forged by smiths. Auto-consumed on cast (+20% Bite Speed, +16% Tier II–III & +6% Treasure Odds).',
  },
  lure_fey: {
    templateId: 'lure_fey',
    name: 'Luminous Fey-Fly',
    category: 'resource',
    stackable: true,
    baseValue: 30,
    description: 'Glowing Moonleaf-pollen fly tied onto yew hooks. Auto-consumed on cast (+25% Bite Speed, +24% Tier III–IV & +10% Map/Treasure Odds).',
  },
  lure_mithril: {
    templateId: 'lure_mithril',
    name: 'Mithril Deep-Jig',
    category: 'resource',
    stackable: true,
    baseValue: 54,
    description: 'Weighted silver-blue deepwater jig. Auto-consumed on cast (+30% Bite Speed, +32% Trophy Fish, +15% Sunken Relic & Rare Encounter Odds).',
  },
  // --- Fish Species (Tier I - Apprentice) ---
  fish_minnow: {
    templateId: 'fish_minnow',
    name: 'Silverwind Minnow',
    category: 'consumable',
    stackable: true,
    baseValue: 7,
    healHp: 8,
    restoreFood: 14,
    description: 'Tier I Catch. Brisk silver stream fish; eat raw or dress into fillets and beast-oil treats.',
  },
  fish_trout: {
    templateId: 'fish_trout',
    name: 'Brook Trout',
    category: 'consumable',
    stackable: true,
    baseValue: 11,
    healHp: 14,
    restoreFood: 24,
    description: 'Tier I Catch. Speckled freshwater trout prized along Valenford brooks.',
  },
  fish_sunfish: {
    templateId: 'fish_sunfish',
    name: 'Spotted Sunfish',
    category: 'consumable',
    stackable: true,
    baseValue: 10,
    healHp: 10,
    healStam: 14,
    restoreFood: 22,
    description: 'Tier I Catch. Warm-water panfish that restores 22 Food, 14 Stamina, and 10 HP.',
  },
  // --- Fish Species (Tier II - Journeyman 25+) ---
  fish_pike: {
    templateId: 'fish_pike',
    name: 'River Pike',
    category: 'consumable',
    stackable: true,
    baseValue: 20,
    healHp: 20,
    healStam: 15,
    restoreFood: 36,
    description: 'Tier II Catch. Fierce green river hunter; restores 36 Food, 20 HP, and 15 Stamina.',
  },
  fish_snapper: {
    templateId: 'fish_snapper',
    name: 'Coastal Snapper',
    category: 'consumable',
    stackable: true,
    baseValue: 22,
    healHp: 22,
    restoreFood: 38,
    description: 'Tier II Catch. Saltwater harbor snapper sought by Sunlit Coast cooks.',
  },
  fish_carp: {
    templateId: 'fish_carp',
    name: 'Amber Carp',
    category: 'consumable',
    stackable: true,
    baseValue: 21,
    healHp: 14,
    healMp: 18,
    restoreFood: 34,
    description: 'Tier II Catch. Golden-scaled carp; restores 34 Food, 18 MP, and 14 HP.',
  },
  // --- Fish Species (Tier III - Artisan 50+) ---
  fish_moonbass: {
    templateId: 'fish_moonbass',
    name: 'Moonscale Bass',
    category: 'consumable',
    stackable: true,
    baseValue: 36,
    healHp: 18,
    healMp: 28,
    restoreFood: 48,
    description: 'Tier III Catch. Shimmering dusk-feeder; restores 48 Food, 28 MP, and 18 HP or distills into arcane tonics.',
  },
  fish_reefeel: {
    templateId: 'fish_reefeel',
    name: 'Crimson Reef-Eel',
    category: 'consumable',
    stackable: true,
    baseValue: 38,
    healHp: 26,
    healStam: 24,
    restoreFood: 46,
    description: 'Tier III Catch. Wiry deepwater eel; restores 46 Food, 26 HP, and 24 Stamina.',
  },
  fish_cinderloach: {
    templateId: 'fish_cinderloach',
    name: 'Cinder-Fin Loach',
    category: 'consumable',
    stackable: true,
    baseValue: 40,
    healHp: 30,
    healStam: 20,
    restoreFood: 45,
    description: 'Tier III Catch. Heat-hardened loach thriving in volcanic and highland springs.',
  },
  // --- Fish Species (Tier IV - Expert/Master 75+) ---
  fish_sturgeon: {
    templateId: 'fish_sturgeon',
    name: 'Gilded Leviathan Sturgeon',
    category: 'consumable',
    stackable: true,
    baseValue: 68,
    healHp: 45,
    healStam: 35,
    restoreFood: 70,
    description: 'Tier IV Trophy Catch. Ancient armored sturgeon prized by guild nobles and frontier cooks alike.',
  },
  fish_astralkoi: {
    templateId: 'fish_astralkoi',
    name: 'Astral Koi',
    category: 'consumable',
    stackable: true,
    baseValue: 74,
    healHp: 35,
    healMp: 50,
    restoreFood: 60,
    description: 'Tier IV Trophy Catch. Star-flecked mystic koi; restores 60 Food, 50 MP, and 35 HP.',
  },
  fish_abyssray: {
    templateId: 'fish_abyssray',
    name: 'Obsidian Abyss-Ray',
    category: 'consumable',
    stackable: true,
    baseValue: 82,
    healHp: 45,
    healStam: 40,
    restoreFood: 65,
    description: 'Tier IV Trophy Catch. Velvet-black abyssal ray fetching top coin from any merchant.',
  },
  // --- Prepared Angler Provisions ---
  seared_fillet: {
    templateId: 'seared_fillet',
    name: 'Seared River Fillet',
    category: 'consumable',
    stackable: true,
    baseValue: 24,
    healHp: 34,
    healStam: 24,
    restoreFood: 65,
    description: 'Crisp herb-seared catch. Restores 65 Food, 34 HP, and 24 Stamina.',
  },
  harbor_chowder: {
    templateId: 'harbor_chowder',
    name: 'Spiced Harbor Chowder',
    category: 'consumable',
    stackable: true,
    baseValue: 38,
    healHp: 45,
    healMp: 28,
    restoreFood: 80,
    restoreWater: 45,
    description: 'Rich coastal fish stew. Restores 80 Food, 45 Water, 45 HP, and 28 MP.',
  },
  // --- Archery Ammo ---
  copper_arrow: {
    templateId: 'copper_arrow',
    name: 'Copper-Tipped Arrows',
    category: 'resource',
    stackable: true,
    baseValue: 4,
    damage: 4,
    description: 'Feathered oak shafts tipped in copper (+4 Bow DMG when carried; arrows fall back to light shafts at 0).',
  },
  iron_arrow: {
    templateId: 'iron_arrow',
    name: 'Bodkin Iron Arrows',
    category: 'resource',
    stackable: true,
    baseValue: 8,
    damage: 8,
    description: 'Armor-piercing iron bodkins (+8 Bow DMG when carried).',
  },
  mithril_arrow: {
    templateId: 'mithril_arrow',
    name: 'Mithril Broadheads',
    category: 'resource',
    stackable: true,
    baseValue: 18,
    damage: 14,
    description: 'Razor-winged mithril hunting arrows (+14 Bow DMG & +5% Ranged Crit).',
  },
  // --- Tinkering, Repair & Runecraft Supplies ---
  lockpick: {
    templateId: 'lockpick',
    name: 'Tempered Lockpick',
    category: 'resource',
    stackable: true,
    baseValue: 9,
    description: 'Spring-steel pick used with Tinkering to crack locked dungeon & smuggler chests.',
  },
  repair_kit: {
    templateId: 'repair_kit',
    name: 'Whetstone Repair Kit',
    category: 'consumable',
    stackable: true,
    baseValue: 22,
    description: 'Use from Pack to restore +45 Durability to equipped or Worn gear anywhere on the road.',
  },
  lantern_oil: {
    templateId: 'lantern_oil',
    name: 'Sun-Glow Lantern Oil',
    category: 'consumable',
    stackable: true,
    baseValue: 18,
    restoreRest: 12,
    buffKind: 'night_sight',
    buffDurationSec: 210,
    buffLabel: 'Night-Sight',
    buffSummary: 'Brighter night vision & +12% Crit at dusk/night',
    buffColor: '#fde047',
    description: 'Brightens darkness & fog around you and grants +12% Crit during dusk/night for 3.5m.',
  },
  blank_runestone: {
    templateId: 'blank_runestone',
    name: 'Carved Runestone',
    category: 'resource',
    stackable: true,
    baseValue: 30,
    description: 'Inscribed stone wafer used with Runecrafting to etch permanent enchantments onto gear.',
  },
  leather_saddlebag: {
    templateId: 'leather_saddlebag',
    name: 'Reinforced Saddlebags',
    category: 'consumable',
    stackable: false,
    baseValue: 68,
    description: 'Use from Pack to permanently expand your Carry Weight capacity (+18 lb per upgrade tier, up to +54 lb).',
  },
  // --- Alchemy Elixirs & Blade Coatings ---
  elixir_fire_ward: {
    templateId: 'elixir_fire_ward',
    name: 'Fire-Ward Draught',
    category: 'consumable',
    stackable: true,
    baseValue: 28,
    healHp: 18,
    restoreWater: 25,
    buffKind: 'fire_ward',
    buffDurationSec: 210,
    buffLabel: 'Fire Ward',
    buffSummary: 'Negates Caldera heatwaves & -25% fire/magic damage',
    buffColor: '#fb923c',
    description: 'Chilled tonic guarding against Caldera heatwaves & reducing elemental damage by 25% for 3.5m.',
  },
  elixir_frost_skin: {
    templateId: 'elixir_frost_skin',
    name: 'Frost-Skin Tonic',
    category: 'consumable',
    stackable: true,
    baseValue: 30,
    healHp: 20,
    restoreWater: 20,
    buffKind: 'frost_skin',
    buffDurationSec: 210,
    buffLabel: 'Frost-Skin',
    buffSummary: 'Resists blizzards & grants +8 Defense',
    buffColor: '#38bdf8',
    description: 'Hardens skin with mineral rime: resists blizzards and grants +8 DEF for 3.5m.',
  },
  elixir_stamina_surge: {
    templateId: 'elixir_stamina_surge',
    name: 'Windstrider Elixir',
    category: 'consumable',
    stackable: true,
    baseValue: 26,
    healStam: 55,
    restoreWater: 30,
    restoreRest: 15,
    buffKind: 'stamina_surge',
    buffDurationSec: 180,
    buffLabel: 'Windstrider',
    buffSummary: '+14% Move Speed & +45% Stamina Regen',
    buffColor: '#34d399',
    description: 'Brisk herbal draught granting +14% Move Speed and +45% Stamina Regen for 3m.',
  },
  elixir_venom_edge: {
    templateId: 'elixir_venom_edge',
    name: 'Venom-Edge Phial',
    category: 'consumable',
    stackable: true,
    baseValue: 34,
    buffKind: 'venom_edge',
    buffDurationSec: 180,
    buffLabel: 'Venom Edge',
    buffSummary: '+22% Weapon & Bow Damage + Slows struck foes',
    buffColor: '#a3e635',
    description: 'Alchemical blade & arrowhead oil adding +22% Weapon/Bow DMG and slowing targets for 3m.',
  },
  elixir_treasure_luck: {
    templateId: 'elixir_treasure_luck',
    name: 'Gilded Seeker Draught',
    category: 'consumable',
    stackable: true,
    baseValue: 40,
    restoreWater: 20,
    buffKind: 'treasure_luck',
    buffDurationSec: 240,
    buffLabel: 'Seeker Luck',
    buffSummary: '+20% Fishing Tier, Treasure & Relic Odds',
    buffColor: '#fbbf24',
    description: 'Shimmering golden tonic boosting Fishing tier luck, treasure maps, and rare drop odds for 4m.',
  },
  // --- Cooking Provisions & Timed Feasts ---
  cooked_steak_herb: {
    templateId: 'cooked_steak_herb',
    name: 'Herb-Crusted Venison',
    category: 'consumable',
    stackable: true,
    baseValue: 28,
    healHp: 38,
    healStam: 35,
    restoreFood: 85,
    buffKind: 'iron_stomach',
    buffDurationSec: 240,
    buffLabel: 'Hearty Cut',
    buffSummary: '+15 Max HP & +12% Melee/Bow DMG',
    buffColor: '#f87171',
    description: 'Savory Moonleaf-seared roast. Restores 85 Food, 38 HP & grants +15 Max HP and +12% DMG for 4m.',
  },
  spiced_moonbass_plate: {
    templateId: 'spiced_moonbass_plate',
    name: 'Spiced Moonbass Platter',
    category: 'consumable',
    stackable: true,
    baseValue: 46,
    healHp: 42,
    healMp: 45,
    restoreFood: 85,
    buffKind: 'mana_clarity',
    buffDurationSec: 240,
    buffLabel: 'Arcane Clarity',
    buffSummary: '+25% MP Regen & +12% Spell Power',
    buffColor: '#60a5fa',
    description: 'Delicate poached Moonscale Bass. Restores 45 MP, 85 Food & empowers spellcraft for 4m.',
  },
  angler_crown_chowder: {
    templateId: 'angler_crown_chowder',
    name: "Captain's Feast Chowder",
    category: 'consumable',
    stackable: true,
    baseValue: 64,
    healHp: 60,
    healMp: 35,
    healStam: 45,
    restoreFood: 100,
    restoreWater: 60,
    restoreRest: 20,
    buffKind: 'well_fed_feast',
    buffDurationSec: 300,
    buffLabel: 'Royal Feast',
    buffSummary: '+25 lb Carry Cap, +10% All DMG & Storm Ward',
    buffColor: '#c084fc',
    description: 'Grand celebratory sturgeon stew: fills Food/Water, boosts Carry Weight +25 lb & shields from harsh weather for 5m.',
  },
  dwarven_coal: {
    templateId: 'dwarven_coal',
    name: 'Dwarven Ember-Coal',
    category: 'quest',
    stackable: true,
    baseValue: 0,
    description: 'Rare blue-burning coal sought by Master Torin of Valenford.',
  },
  blighted_heartwood: {
    templateId: 'blighted_heartwood',
    name: 'Blighted Heartwood',
    category: 'quest',
    stackable: true,
    baseValue: 0,
    description: 'Dark sap-infused wood pulsing with ancient forest magic.',
  },
  tax_ledger: {
    templateId: 'tax_ledger',
    name: 'Sealed Tax Ledger',
    category: 'quest',
    stackable: false,
    baseValue: 0,
    description: 'Contains incriminating tariff records from Valenford Market.',
  },
  ranger_hood: {
    templateId: 'ranger_hood',
    name: 'Ranger Leather Hood',
    category: 'equipment',
    slot: 'head',
    stackable: false,
    baseValue: 32,
    quality: 'Standard',
    armor: 4,
    magicBonus: 2,
    critBonus: 0.02,
    speedMod: 1.02,
    durability: 60,
    maxDurability: 60,
    visuals: { archetype: 'hood', material: 'leather', style: 'classic', trim: 'brass', dyeColor: '#2d5c3b' },
    description: 'Supple forest hood guarding head and neck.',
  },
  traveler_trousers: {
    templateId: 'traveler_trousers',
    name: 'Stitched Hide Leggings',
    category: 'equipment',
    slot: 'legs',
    stackable: false,
    baseValue: 30,
    quality: 'Standard',
    armor: 4,
    speedMod: 1.02,
    durability: 65,
    maxDurability: 65,
    visuals: { archetype: 'leather_greaves', material: 'leather', style: 'classic', trim: 'none', dyeColor: '#28456c' },
    description: 'Reinforced traveler leggings built for rough trails.',
  },
  iron_greaves: {
    templateId: 'iron_greaves',
    name: 'Iron Chain Leggings',
    category: 'equipment',
    slot: 'legs',
    stackable: false,
    baseValue: 64,
    quality: 'Fine',
    armor: 9,
    speedMod: 1.0,
    durability: 90,
    maxDurability: 90,
    visuals: { archetype: 'chain_leggings', material: 'iron', style: 'classic', trim: 'brass', dyeColor: '#28456c' },
    description: 'Linked iron leggings favored by Valenford road wardens.',
  },
  leather_bracers: {
    templateId: 'leather_bracers',
    name: 'Cured Hide Vambraces',
    category: 'equipment',
    slot: 'arms',
    stackable: false,
    baseValue: 28,
    quality: 'Standard',
    damage: 1,
    armor: 4,
    critBonus: 0.02,
    speedMod: 1.02,
    durability: 60,
    maxDurability: 60,
    visuals: { archetype: 'bracers', material: 'leather', style: 'classic', trim: 'brass', dyeColor: '#8f2929' },
    description: 'Padded forearm guards with brass buckles.',
  },
  iron_gauntlets: {
    templateId: 'iron_gauntlets',
    name: 'Iron Mail Gauntlets',
    category: 'equipment',
    slot: 'arms',
    stackable: false,
    baseValue: 58,
    quality: 'Fine',
    damage: 2,
    armor: 7,
    critBonus: 0.02,
    durability: 90,
    maxDurability: 90,
    visuals: { archetype: 'chain_gloves', material: 'iron', style: 'classic', trim: 'gold', dyeColor: '#28456c' },
    description: 'Articulated iron gauntlets lending heft to sword strikes.',
  },
  apprentice_grimoire: {
    templateId: 'apprentice_grimoire',
    name: 'Moonleaf Grimoire',
    category: 'equipment',
    slot: 'offhand',
    stackable: false,
    baseValue: 54,
    quality: 'Fine',
    armor: 2,
    magicBonus: 9,
    critBonus: 0.02,
    durability: 70,
    maxDurability: 70,
    visuals: { archetype: 'grimoire', material: 'oak', style: 'runed', trim: 'azure', dyeColor: '#28456c' },
    description: 'Runed offhand spellbook amplifying arcane bolts.',
  },
  parry_dirk: {
    templateId: 'parry_dirk',
    name: 'Iron Main-Gauche',
    category: 'equipment',
    slot: 'offhand',
    stackable: false,
    baseValue: 52,
    quality: 'Fine',
    damage: 5,
    armor: 4,
    critBonus: 0.06,
    speedMod: 1.03,
    durability: 85,
    maxDurability: 85,
    visuals: { archetype: 'parryblade', material: 'iron', style: 'classic', trim: 'brass', dyeColor: '#8f2929' },
    description: 'Offhand parrying blade built for swift counter-strikes.',
  },
  copper_ring: {
    templateId: 'copper_ring',
    name: 'Guild Copper Signet',
    category: 'equipment',
    slot: 'ring',
    stackable: false,
    baseValue: 36,
    quality: 'Standard',
    damage: 2,
    armor: 2,
    critBonus: 0.04,
    magicBonus: 2,
    durability: 80,
    maxDurability: 80,
    visuals: { archetype: 'signet_ring', material: 'copper', style: 'classic', trim: 'gold', dyeColor: '#b88b28' },
    description: 'Engraved merchant-guild signet ring.',
  },
  mithril_ring: {
    templateId: 'mithril_ring',
    name: 'Mithril Moonstone Ring',
    category: 'equipment',
    slot: 'ring',
    stackable: false,
    baseValue: 110,
    quality: 'Masterwork',
    damage: 2,
    armor: 3,
    critBonus: 0.05,
    magicBonus: 9,
    durability: 140,
    maxDurability: 140,
    visuals: { archetype: 'gem_ring', material: 'mithril', style: 'runed', trim: 'azure', dyeColor: '#3b82c4' },
    description: 'Luminous mithril band set with a shimmering Moonstone.',
  },
  silver_bracelet: {
    templateId: 'silver_bracelet',
    name: 'Steel Wrist Cuff',
    category: 'equipment',
    slot: 'bracelet',
    stackable: false,
    baseValue: 48,
    quality: 'Fine',
    damage: 2,
    armor: 3,
    critBonus: 0.03,
    speedMod: 1.03,
    durability: 95,
    maxDurability: 95,
    visuals: { archetype: 'cuff_bracelet', material: 'steel', style: 'classic', trim: 'gold', dyeColor: '#28456c' },
    description: 'Polished wrist cuff that steadies parry and swing.',
  },
  warded_bangle: {
    templateId: 'warded_bangle',
    name: 'Yew Warded Bangle',
    category: 'equipment',
    slot: 'bracelet',
    stackable: false,
    baseValue: 62,
    quality: 'Fine',
    armor: 3,
    magicBonus: 7,
    critBonus: 0.02,
    speedMod: 1.03,
    durability: 90,
    maxDurability: 90,
    visuals: { archetype: 'runed_bangle', material: 'yew', style: 'runed', trim: 'azure', dyeColor: '#2d5c3b' },
    description: 'Carved yew bangle pulsing with protective woodland wards.',
  },
  amber_pendant: {
    templateId: 'amber_pendant',
    name: 'Sun-Amber Pendant',
    category: 'equipment',
    slot: 'necklace',
    stackable: false,
    baseValue: 52,
    quality: 'Standard',
    damage: 1,
    armor: 3,
    critBonus: 0.03,
    magicBonus: 5,
    durability: 85,
    maxDurability: 85,
    visuals: { archetype: 'pendant', material: 'copper', style: 'classic', trim: 'gold', dyeColor: '#b88b28' },
    description: 'Warm amber talisman worn over armor.',
  },
  arcane_amulet: {
    templateId: 'arcane_amulet',
    name: 'Mithril Archmage Amulet',
    category: 'equipment',
    slot: 'necklace',
    stackable: false,
    baseValue: 128,
    quality: 'Masterwork',
    armor: 4,
    critBonus: 0.03,
    magicBonus: 13,
    speedMod: 1.02,
    durability: 145,
    maxDurability: 145,
    visuals: { archetype: 'amulet', material: 'mithril', style: 'runed', trim: 'azure', dyeColor: '#28456c' },
    description: 'Ancient spellward medallion overflowing with arcane potency.',
  },
  // --- Waystone Network & Wilderness Camping ---
  waystone_charge: {
    templateId: 'waystone_charge',
    name: 'Waystone Aether-Charge',
    category: 'consumable',
    stackable: true,
    baseValue: 26,
    description: 'Crystallized ley-spark used to traverse the Attuned Waystone Network across the realms.',
  },
  campfire_kit: {
    templateId: 'campfire_kit',
    name: 'Frontier Campfire & Bedroll Kit',
    category: 'consumable',
    stackable: true,
    baseValue: 24,
    description: 'Use outdoors to pitch a crackling 3-minute campfire for field smelting, cooking, warmth regen, and camping until Dawn or Dusk.',
  },
  // --- Regional Tavern & Outfitter Signature Dishes & Brews ---
  valenford_hearth_pie: {
    templateId: 'valenford_hearth_pie',
    name: 'Valenford Golden Hearth-Pie',
    category: 'consumable',
    stackable: true,
    baseValue: 34,
    healHp: 42,
    restoreFood: 75,
    restoreRest: 22,
    buffKind: 'well_fed_feast',
    buffDurationSec: 480,
    buffLabel: 'Valenford Hearth-Feast',
    buffSummary: '+15 Max HP · +12% Melee & Bow DMG (8m)',
    buffColor: '#f59e0b',
    description: 'Valenford signature crust baked with spiced game and hearth herbs. Grants +15 Max HP & +12% Physical DMG for 8m.',
  },
  elderwood_venison_stew: {
    templateId: 'elderwood_venison_stew',
    name: 'Elderwood Moon-Herb Stew',
    category: 'consumable',
    stackable: true,
    baseValue: 36,
    healHp: 38,
    healStam: 30,
    restoreFood: 70,
    restoreWater: 30,
    buffKind: 'stamina_surge',
    buffDurationSec: 480,
    buffLabel: 'Sylvan Stride',
    buffSummary: '+14% Move Speed · +45% Stamina Regen (8m)',
    buffColor: '#10b981',
    description: 'Whispering Woods ranger pot simmered with Moonleaf and wild berries. Grants +14% Move Speed & +45% Stamina Regen for 8m.',
  },
  ironcrag_miner_stout: {
    templateId: 'ironcrag_miner_stout',
    name: 'Ironcrag Malt & Stone-Ale',
    category: 'consumable',
    stackable: true,
    baseValue: 35,
    healHp: 30,
    restoreFood: 35,
    restoreWater: 65,
    buffKind: 'frost_skin',
    buffDurationSec: 480,
    buffLabel: 'Highland Grit',
    buffSummary: '+8 Defense · Blizzard Immunity (8m)',
    buffColor: '#38bdf8',
    description: 'Dark highland brew aged in iron-hooped casks. Grants +8 Defense and negates blizzard chill for 8m.',
  },
  sunlit_saffron_bisque: {
    templateId: 'sunlit_saffron_bisque',
    name: 'Sunlit Harbor Saffron Bisque',
    category: 'consumable',
    stackable: true,
    baseValue: 38,
    healHp: 36,
    healMp: 32,
    restoreFood: 65,
    restoreWater: 45,
    buffKind: 'treasure_luck',
    buffDurationSec: 480,
    buffLabel: "Mariner's Fortune",
    buffSummary: '+35% Fishing Luck · Higher Map & Coffer Odds (8m)',
    buffColor: '#fbbf24',
    description: 'Creamy coastal bisque steeped with sea-saffron and coastal catch. Boosts Fishing tier luck & treasure odds for 8m.',
  },
  caldera_cinder_chili: {
    templateId: 'caldera_cinder_chili',
    name: 'Caldera Cinder-Pepper Roast',
    category: 'consumable',
    stackable: true,
    baseValue: 40,
    healHp: 46,
    healStam: 25,
    restoreFood: 75,
    buffKind: 'fire_ward',
    buffDurationSec: 480,
    buffLabel: 'Basalt Ward',
    buffSummary: 'Heatwave Immunity · -35% Fire & Burn DMG (8m)',
    buffColor: '#f97316',
    description: 'Volcanic game roast seasoned with ember-peppers. Grants Heatwave Immunity & -35% Fire/Elemental DMG for 8m.',
  },
  ruins_astral_nectar: {
    templateId: 'ruins_astral_nectar',
    name: 'Sanctum Astral Nectar',
    category: 'consumable',
    stackable: true,
    baseValue: 42,
    healHp: 25,
    healMp: 55,
    restoreWater: 65,
    restoreRest: 25,
    buffKind: 'mana_clarity',
    buffDurationSec: 480,
    buffLabel: 'Astral Clarity',
    buffSummary: '+20% Spell DMG · +50% MP Regen (8m)',
    buffColor: '#a855f7',
    description: 'Luminous draught distilled from Fey-Pollen and sacred spring water. Grants +20% Spell Power & +50% Mana Regen for 8m.',
  },
};

export const VISUAL_STYLES: { id: VisualStyle; name: string; desc: string }[] = [
  { id: 'classic', name: 'Classic', desc: 'Clean traditional guild silhouette' },
  { id: 'serrated', name: 'Serrated', desc: 'Notched edge & rugged plates (+2% Crit)' },
  { id: 'crescent', name: 'Crescent', desc: 'Curved hooked profile (+2 Damage)' },
  { id: 'runed', name: 'Runed', desc: 'Etched arcane channels (+3 Magery)' },
];

export const TRIM_STYLES: { id: TrimStyle; name: string; color: string }[] = [
  { id: 'none', name: 'Raw Finish', color: '#64748b' },
  { id: 'brass', name: 'Brass Studs', color: '#b48232' },
  { id: 'gold', name: 'Gold Filigree', color: '#e5b94c' },
  { id: 'crimson', name: 'Crimson Enamel', color: '#b83232' },
  { id: 'azure', name: 'Azure Inlay', color: '#3b82c4' },
];

export const DYE_PALETTE = [
  { name: 'Guild Navy', hex: '#28456c' },
  { name: 'Crimson Guard', hex: '#8f2929' },
  { name: 'Forest Ranger', hex: '#2d5c3b' },
  { name: 'Royal Gold', hex: '#b88b28' },
  { name: 'Obsidian Ash', hex: '#2e2c36' },
  { name: 'Ivory Linen', hex: '#c9c1b2' },
];

export const SKIN_TONES = [
  '#f6d8c0',
  '#f2cbb0',
  '#dfb08c',
  '#c68c63',
  '#a66d46',
  '#8f5a38',
  '#6e4226',
  '#4a2b18',
];

export const HAIR_COLORS = [
  '#1c1613',
  '#4a2e1b',
  '#6b4226',
  '#8c2d19',
  '#c65f28',
  '#d49b35',
  '#9ba3b0',
  '#e2e8f0',
];

export const EYE_COLORS = [
  '#18181b',
  '#2563eb',
  '#059669',
  '#d97706',
  '#7c3aed',
  '#dc2626',
];

export const HAIR_STYLE_OPTIONS: { id: HairStyle; label: string }[] = [
  { id: 'short', label: 'Cropped' },
  { id: 'swept', label: 'Wind-Swept' },
  { id: 'long', label: 'Flowing' },
  { id: 'braid', label: 'Braid' },
  { id: 'ponytail', label: 'Ponytail' },
  { id: 'topknot', label: 'Topknot' },
  { id: 'mohawk', label: 'Crest' },
  { id: 'curls', label: 'Curls' },
  { id: 'tonsure', label: 'Tonsure' },
  { id: 'bald', label: 'Shaved' },
];

export const FACIAL_HAIR_OPTIONS: { id: FacialHairStyle; label: string }[] = [
  { id: 'none', label: 'Clean' },
  { id: 'stubble', label: 'Stubble' },
  { id: 'mustache', label: 'Mustache' },
  { id: 'goatee', label: 'Goatee' },
  { id: 'short_beard', label: 'Boxed Beard' },
  { id: 'full_beard', label: 'Long Beard' },
  { id: 'braided_beard', label: 'Twin-Braid' },
];

export const ITEM_WEIGHTS: Record<string, number> = {
  // Ores, Ingots & Bulk Crafting Goods
  copper_ore: 1.5,
  iron_ore: 1.8,
  mithril_ore: 1.4,
  obsidian_shard: 1.6,
  copper_ingot: 2.0,
  iron_ingot: 2.2,
  steel_ingot: 2.0,
  mithril_ingot: 1.2,
  oak_timber: 1.6,
  yew_timber: 1.4,
  cured_hide: 0.9,
  coal: 0.8,
  // Herbs, Reagents & Monster Drops
  arcane_herb: 0.2,
  fey_dust: 0.1,
  spider_venom: 0.3,
  ectoplasm: 0.2,
  wyvern_scale: 0.8,
  // Taming Gear
  taming_treat: 0.2,
  silken_snare: 0.4,
  rune_tether: 0.3,
  ember_lure: 0.4,
  soul_seal: 0.5,
  // Consumables & Provisions
  healing_potion: 0.5,
  mana_potion: 0.5,
  bandage: 0.2,
  wild_berries: 0.2,
  hearth_bread: 0.5,
  trail_rations: 0.6,
  roasted_venison: 0.8,
  spring_waterskin: 1.0,
  spiced_cider: 0.9,
  treasure_map: 0.2,
  bait_grub: 0.1,
  lure_copper: 0.15,
  lure_fey: 0.1,
  lure_mithril: 0.2,
  fish_minnow: 0.3,
  fish_trout: 0.6,
  fish_sunfish: 0.5,
  fish_pike: 1.1,
  fish_snapper: 1.0,
  fish_carp: 1.1,
  fish_moonbass: 1.3,
  fish_reefeel: 1.4,
  fish_cinderloach: 1.2,
  fish_sturgeon: 2.2,
  fish_astralkoi: 1.6,
  fish_abyssray: 2.0,
  seared_fillet: 0.6,
  harbor_chowder: 0.9,
  copper_arrow: 0.05,
  iron_arrow: 0.06,
  mithril_arrow: 0.04,
  lockpick: 0.05,
  repair_kit: 0.8,
  lantern_oil: 0.5,
  blank_runestone: 0.4,
  leather_saddlebag: 1.5,
  elixir_fire_ward: 0.45,
  elixir_frost_skin: 0.45,
  elixir_stamina_surge: 0.45,
  elixir_venom_edge: 0.4,
  elixir_treasure_luck: 0.45,
  cooked_steak_herb: 0.7,
  spiced_moonbass_plate: 0.7,
  angler_crown_chowder: 1.0,
  waystone_charge: 0.2,
  campfire_kit: 1.4,
  valenford_hearth_pie: 0.7,
  elderwood_venison_stew: 0.8,
  ironcrag_miner_stout: 0.8,
  sunlit_saffron_bisque: 0.8,
  caldera_cinder_chili: 0.8,
  ruins_astral_nectar: 0.6,
  // Quest Items (kept light)
  dwarven_coal: 0.5,
  blighted_heartwood: 0.8,
  tax_ledger: 0.4,
};

const EQUIPMENT_BASE_WEIGHTS: Record<ItemArchetype, number> = {
  dagger: 1.5,
  shortsword: 3.0,
  broadsword: 4.5,
  battleaxe: 6.0,
  greatsword: 8.5,
  warstaff: 4.0,
  bow: 2.6,
  tunic: 3.0,
  jerkin: 4.5,
  hauberk: 9.0,
  plate: 14.0,
  cap: 1.0,
  hood: 1.2,
  ironhelm: 3.2,
  greathelm: 4.8,
  crownedhelm: 4.2,
  trousers: 2.0,
  leather_greaves: 2.8,
  chain_leggings: 5.5,
  plate_greaves: 8.0,
  bracers: 1.6,
  chain_gloves: 2.6,
  plate_gauntlets: 3.8,
  buckler: 2.8,
  kiteshield: 5.5,
  towershield: 9.5,
  grimoire: 2.2,
  parryblade: 1.8,
  fishing_rod: 1.6,
  cloak: 1.8,
  signet_ring: 0.2,
  gem_ring: 0.2,
  cuff_bracelet: 0.4,
  runed_bangle: 0.4,
  pendant: 0.3,
  amulet: 0.4,
};

const MATERIAL_WEIGHT_MULT: Record<MaterialId, number> = {
  oak: 0.9,
  yew: 0.85,
  leather: 0.85,
  copper: 1.05,
  iron: 1.15,
  steel: 1.05,
  mithril: 0.55,
  obsidian: 1.2,
};

export function getItemUnitWeight(item?: Partial<GameItem> | null): number {
  if (!item) return 0;
  if (typeof item.weight === 'number' && Number.isFinite(item.weight) && item.weight > 0) {
    return Number(item.weight.toFixed(1));
  }
  if (item.templateId && ITEM_WEIGHTS[item.templateId] !== undefined) {
    return ITEM_WEIGHTS[item.templateId];
  }
  if (item.visuals) {
    const base = EQUIPMENT_BASE_WEIGHTS[item.visuals.archetype] ?? 2.5;
    const matMult = MATERIAL_WEIGHT_MULT[item.visuals.material] ?? 1.0;
    return Math.max(0.1, Number((base * matMult).toFixed(1)));
  }
  if (item.category === 'equipment') return 3.0;
  if (item.category === 'quest') return 0.4;
  return 0.5;
}

export function getInventoryWeight(inventory: GameItem[] | undefined | null): number {
  if (!Array.isArray(inventory) || inventory.length === 0) return 0;
  let total = 0;
  for (const it of inventory) {
    total += getItemUnitWeight(it) * Math.max(1, it.quantity ?? 1);
  }
  return Number(total.toFixed(1));
}

export function getMaxCarryWeight(
  maxHp: number,
  maxStamina: number,
  athleticsLevel = 0,
  saddlebagTier = 0,
  companionBonusLb = 0,
  buffBonusLb = 0
): number {
  const base = maxHp * 0.4 + maxStamina * 0.6;
  const ath = Math.max(0, athleticsLevel) * 0.5;
  const bag = Math.max(0, saddlebagTier) * 18;
  return Math.round(Math.max(50, base + ath + bag + companionBonusLb + buffBonusLb));
}

export type EncumbranceTier = 'normal' | 'burdened' | 'encumbered' | 'overburdened';

export interface EncumbranceInfo {
  tier: EncumbranceTier;
  label: string;
  color: string;
  ratio: number;
  pct: number;
  moveMult: number;
  stamRegenMult: number;
  stamCostMult: number;
  attackCooldownMult: number;
  moveStamDrainPerSec: number;
  canDodge: boolean;
  dodgeSpeedMult: number;
  exertionMult: number;
  summary: string;
}

export function getPlayerMaxCarryWeight(player: PlayerState): number {
  const activeComp = (player.companions ?? []).find((c) => c.active);
  const compBonus = getCompanionPlayerBonuses(activeComp).carryBonusLb;
  const buffBonus = getEffectiveBuffModifiers(player.activeBuffs).carryWeightBonus;
  return getMaxCarryWeight(
    player.maxHp,
    player.maxStamina,
    player.skills?.athletics ?? 0,
    player.saddlebagTier ?? 0,
    compBonus,
    buffBonus
  );
}

export function getEncumbranceInfo(
  currentWeight: number,
  maxWeight: number,
  athleticsLevel = 0
): EncumbranceInfo {
  const safeMax = Math.max(1, maxWeight);
  const ratio = Math.max(0, currentWeight / safeMax);
  const pct = Math.round(ratio * 100);
  const athMit = Math.min(0.35, Math.max(0, athleticsLevel) * 0.0035);
  const softenPenalty = (mult: number) => Number((mult + (1 - mult) * athMit).toFixed(3));
  const softenIncrease = (mult: number) => Number((mult - (mult - 1) * athMit).toFixed(3));

  if (ratio >= 1.25) {
    return {
      tier: 'overburdened',
      label: 'Overburdened',
      color: '#ef4444',
      ratio,
      pct,
      moveMult: softenPenalty(0.45),
      stamRegenMult: softenPenalty(0.2),
      stamCostMult: softenIncrease(1.6),
      attackCooldownMult: softenIncrease(1.3),
      moveStamDrainPerSec: Number((7.5 * (1 - athMit)).toFixed(2)),
      canDodge: athleticsLevel >= 40,
      dodgeSpeedMult: athleticsLevel >= 40 ? 0.5 : 0,
      exertionMult: softenIncrease(1.35),
      summary:
        athleticsLevel >= 40
          ? '-55% Move Speed (Athletics mitigated) · Heavy Stamina Drain & Swing Delay.'
          : '-55% Move Speed · -80% Stamina Regen · Cannot Dodge · Heavy Stamina Drain & +30% Swing Delay.',
    };
  }
  if (ratio >= 1.0) {
    return {
      tier: 'encumbered',
      label: 'Encumbered',
      color: '#fb923c',
      ratio,
      pct,
      moveMult: softenPenalty(0.68),
      stamRegenMult: softenPenalty(0.45),
      stamCostMult: softenIncrease(1.5),
      attackCooldownMult: softenIncrease(1.15),
      moveStamDrainPerSec: Number((3.5 * (1 - athMit)).toFixed(2)),
      canDodge: true,
      dodgeSpeedMult: softenPenalty(0.75),
      exertionMult: softenIncrease(1.2),
      summary:
        '-32% Move Speed · -55% Stamina Regen · Moving Drains Stamina · +50% Dodge/Power Cost · +15% Swing Delay.',
    };
  }
  if (ratio >= 0.75) {
    return {
      tier: 'burdened',
      label: 'Burdened',
      color: '#fbbf24',
      ratio,
      pct,
      moveMult: softenPenalty(0.88),
      stamRegenMult: softenPenalty(0.75),
      stamCostMult: softenIncrease(1.25),
      attackCooldownMult: 1.0,
      moveStamDrainPerSec: 0,
      canDodge: true,
      dodgeSpeedMult: softenPenalty(0.9),
      exertionMult: softenIncrease(1.08),
      summary: '-12% Move Speed · -25% Stamina Regen · +25% Dodge & Power Strike Stamina Cost.',
    };
  }
  return {
    tier: 'normal',
    label: 'Light',
    color: '#34d399',
    ratio,
    pct,
    moveMult: 1.0,
    stamRegenMult: 1.0,
    stamCostMult: 1.0,
    attackCooldownMult: 1.0,
    moveStamDrainPerSec: 0,
    canDodge: true,
    dodgeSpeedMult: 1.0,
    exertionMult: 1.0,
    summary: 'Unburdened — full movement agility and stamina recovery.',
  };
}

export function createItemFromTemplate(
  templateId: string,
  quantity = 1,
  overrides?: Partial<GameItem>
): GameItem {
  const res = RESOURCE_ITEMS[templateId];
  if (res) {
    const baseItem: GameItem = {
      ...res,
      id: `${templateId}_${Math.random().toString(36).slice(2, 9)}`,
      quantity,
      ...overrides,
    };
    baseItem.weight = getItemUnitWeight(baseItem);
    return baseItem;
  }
  const fallbackItem: GameItem = {
    id: `${templateId}_${Math.random().toString(36).slice(2, 9)}`,
    templateId,
    name: templateId,
    category: 'resource',
    stackable: true,
    quantity,
    baseValue: 5,
    description: 'Trade goods.',
    ...overrides,
  };
  fallbackItem.weight = getItemUnitWeight(fallbackItem);
  return fallbackItem;
}

export type ArchetypeOrigin = 'Warrior' | 'Caster' | 'Crafter' | 'Merchant';

export interface ArchetypeDef {
  id: ArchetypeOrigin;
  title: string;
  subtitle: string;
  gold: number;
  skillBonuses: Partial<Record<SkillId, number>>;
  starterPack: { templateId: string; quantity: number }[];
}

export const ARCHETYPE_LOADOUTS: Record<ArchetypeOrigin, ArchetypeDef> = {
  Warrior: {
    id: 'Warrior',
    title: 'Warrior',
    subtitle: 'Heavy vanguard trained in swordplay, shield defense, and battlefield tactics.',
    gold: 65,
    skillBonuses: {
      swordsmanship: 20,
      parrying: 16,
      tactics: 14,
    },
    starterPack: [
      { templateId: 'bandage', quantity: 5 },
      { templateId: 'healing_potion', quantity: 2 },
      { templateId: 'trail_rations', quantity: 3 },
      { templateId: 'spring_waterskin', quantity: 2 },
      { templateId: 'copper_ingot', quantity: 2 },
    ],
  },
  Caster: {
    id: 'Caster',
    title: 'Caster',
    subtitle: 'Arcane initiate wielding runed focus staves, grimoires, and woodland herbs.',
    gold: 75,
    skillBonuses: {
      magery: 20,
      tailoring: 10,
      tactics: 8,
    },
    starterPack: [
      { templateId: 'mana_potion', quantity: 3 },
      { templateId: 'healing_potion', quantity: 1 },
      { templateId: 'arcane_herb', quantity: 4 },
      { templateId: 'bandage', quantity: 2 },
      { templateId: 'hearth_bread', quantity: 2 },
      { templateId: 'spring_waterskin', quantity: 2 },
    ],
  },
  Crafter: {
    id: 'Crafter',
    title: 'Crafter',
    subtitle: 'Workshop artisan fluent in smelting ore, hewing timber, smithing, and leatherwork.',
    gold: 75,
    skillBonuses: {
      blacksmithing: 18,
      mining: 16,
      tailoring: 12,
      lumberjacking: 12,
    },
    starterPack: [
      { templateId: 'copper_ore', quantity: 6 },
      { templateId: 'iron_ore', quantity: 4 },
      { templateId: 'coal', quantity: 4 },
      { templateId: 'copper_ingot', quantity: 4 },
      { templateId: 'oak_timber', quantity: 6 },
      { templateId: 'cured_hide', quantity: 4 },
      { templateId: 'trail_rations', quantity: 2 },
      { templateId: 'spring_waterskin', quantity: 2 },
      { templateId: 'bandage', quantity: 2 },
    ],
  },
  Merchant: {
    id: 'Merchant',
    title: 'Merchant',
    subtitle: 'Caravan broker starting with deep coffers, trade stock, and travel gear.',
    gold: 195,
    skillBonuses: {
      mercantile: 20,
      taming: 10,
      tactics: 8,
    },
    starterPack: [
      { templateId: 'copper_ingot', quantity: 3 },
      { templateId: 'oak_timber', quantity: 3 },
      { templateId: 'cured_hide', quantity: 3 },
      { templateId: 'arcane_herb', quantity: 2 },
      { templateId: 'spiced_cider', quantity: 2 },
      { templateId: 'taming_treat', quantity: 3 },
      { templateId: 'bandage', quantity: 2 },
      { templateId: 'healing_potion', quantity: 1 },
    ],
  },
};

export interface ArchetypeBaseRanges {
  baselineMaterial: MaterialId;
  minDmg?: [number, number];
  maxDmg?: [number, number];
  armor?: [number, number];
  magic?: [number, number];
}

export const ARCHETYPE_BASE_RANGES: Record<ItemArchetype, ArchetypeBaseRanges> = {
  // Weapons (Copper Dagger = 1-3 Min, 4-6 Max)
  dagger: { baselineMaterial: 'copper', minDmg: [1, 3], maxDmg: [4, 6] },
  shortsword: { baselineMaterial: 'copper', minDmg: [2, 4], maxDmg: [5, 8] },
  broadsword: { baselineMaterial: 'copper', minDmg: [3, 5], maxDmg: [7, 10], armor: [1, 2] },
  battleaxe: { baselineMaterial: 'copper', minDmg: [4, 7], maxDmg: [9, 13] },
  greatsword: { baselineMaterial: 'iron', minDmg: [7, 10], maxDmg: [14, 18], armor: [1, 3] },
  warstaff: { baselineMaterial: 'oak', minDmg: [2, 4], maxDmg: [5, 7], magic: [6, 9] },
  bow: { baselineMaterial: 'oak', minDmg: [4, 7], maxDmg: [9, 13] },
  // Chest Armor (Leather Armor / Jerkin = 3-5 Defense)
  tunic: { baselineMaterial: 'leather', armor: [2, 4], magic: [2, 4] },
  jerkin: { baselineMaterial: 'leather', armor: [3, 5] },
  hauberk: { baselineMaterial: 'copper', armor: [5, 7] },
  plate: { baselineMaterial: 'iron', armor: [9, 12] },
  // Headgear
  cap: { baselineMaterial: 'leather', armor: [1, 3] },
  hood: { baselineMaterial: 'leather', armor: [1, 3], magic: [1, 3] },
  ironhelm: { baselineMaterial: 'copper', armor: [2, 4] },
  greathelm: { baselineMaterial: 'iron', armor: [5, 7] },
  crownedhelm: { baselineMaterial: 'steel', minDmg: [1, 2], maxDmg: [2, 4], armor: [8, 11], magic: [3, 5] },
  // Legwear
  trousers: { baselineMaterial: 'leather', armor: [2, 4] },
  leather_greaves: { baselineMaterial: 'leather', armor: [2, 4] },
  chain_leggings: { baselineMaterial: 'copper', armor: [3, 5] },
  plate_greaves: { baselineMaterial: 'iron', armor: [6, 8] },
  // Arms / Hands
  bracers: { baselineMaterial: 'leather', minDmg: [1, 1], maxDmg: [1, 2], armor: [1, 3] },
  chain_gloves: { baselineMaterial: 'copper', minDmg: [1, 2], maxDmg: [2, 3], armor: [2, 4] },
  plate_gauntlets: { baselineMaterial: 'iron', minDmg: [1, 3], maxDmg: [3, 5], armor: [4, 6] },
  // Offhand
  buckler: { baselineMaterial: 'oak', armor: [2, 4] },
  kiteshield: { baselineMaterial: 'copper', armor: [4, 6] },
  towershield: { baselineMaterial: 'iron', armor: [8, 11] },
  grimoire: { baselineMaterial: 'leather', armor: [1, 2], magic: [5, 8] },
  parryblade: { baselineMaterial: 'copper', minDmg: [1, 2], maxDmg: [3, 5], armor: [1, 3] },
  fishing_rod: { baselineMaterial: 'oak', minDmg: [1, 2], maxDmg: [2, 3], armor: [1, 2], magic: [2, 4] },
  // Cloak & Accessories
  cloak: { baselineMaterial: 'leather', armor: [1, 3], magic: [3, 5] },
  signet_ring: { baselineMaterial: 'copper', minDmg: [1, 2], maxDmg: [2, 3], armor: [1, 2], magic: [1, 3] },
  gem_ring: { baselineMaterial: 'copper', armor: [1, 2], magic: [4, 6] },
  cuff_bracelet: { baselineMaterial: 'copper', minDmg: [1, 2], maxDmg: [2, 3], armor: [1, 3], magic: [1, 2] },
  runed_bangle: { baselineMaterial: 'oak', armor: [1, 3], magic: [3, 5] },
  pendant: { baselineMaterial: 'copper', minDmg: [1, 1], maxDmg: [1, 2], armor: [1, 3], magic: [2, 4] },
  amulet: { baselineMaterial: 'yew', armor: [1, 3], magic: [6, 9] },
};

const MATERIAL_PROGRESSION_OFFSET: Record<
  MaterialId,
  { minDmg: number; maxDmg: number; armor: number; magic: number }
> = {
  oak: { minDmg: 0, maxDmg: 0, armor: 0, magic: 0 },
  leather: { minDmg: 0, maxDmg: 0, armor: 0, magic: 0 },
  copper: { minDmg: 0, maxDmg: 0, armor: 1, magic: 0 },
  iron: { minDmg: 2, maxDmg: 4, armor: 3, magic: 2 },
  yew: { minDmg: 3, maxDmg: 5, armor: 4, magic: 4 },
  steel: { minDmg: 5, maxDmg: 8, armor: 6, magic: 5 },
  mithril: { minDmg: 8, maxDmg: 13, armor: 9, magic: 8 },
  obsidian: { minDmg: 12, maxDmg: 18, armor: 12, magic: 11 },
};

export interface BlueprintAttributeRanges {
  normalMinDmg: [number, number];
  normalMaxDmg: [number, number];
  normalArmor: [number, number];
  normalMagic: [number, number];
  superiorMinDmg: [number, number];
  superiorMaxDmg: [number, number];
  superiorArmor: [number, number];
  superiorMagic: [number, number];
}

export function getBlueprintAttributeRanges(
  archetype: ItemArchetype,
  materialId: MaterialId,
  style: VisualStyle = 'classic',
  tierSteps = 1
): BlueprintAttributeRanges {
  const spec = ARCHETYPE_BASE_RANGES[archetype] ?? ARCHETYPE_BASE_RANGES.dagger;
  const baseMatOff = MATERIAL_PROGRESSION_OFFSET[spec.baselineMaterial];
  const currMatOff = MATERIAL_PROGRESSION_OFFSET[materialId];

  const dMinDmg = Math.max(0, currMatOff.minDmg - baseMatOff.minDmg) + (style === 'crescent' ? 1 : 0);
  const dMaxDmg = Math.max(0, currMatOff.maxDmg - baseMatOff.maxDmg) + (style === 'crescent' ? 2 : 0);
  const dArmor = Math.max(0, currMatOff.armor - baseMatOff.armor);
  const dMagic = Math.max(0, currMatOff.magic - baseMatOff.magic) + (style === 'runed' ? 2 : 0);

  const supStep = Math.max(1, tierSteps);
  const makeSupRange = (norm: [number, number]): [number, number] => {
    if (norm[1] <= 0) return [0, 0];
    const spread = Math.max(2, norm[1] - norm[0]);
    const lowBoost = Math.max(1, Math.floor(supStep * 0.6));
    const highBoost = Math.max(2, spread + Math.floor(supStep * 0.85));
    return [norm[1] + lowBoost - 1, norm[1] + highBoost];
  };

  const normalMinDmg: [number, number] = spec.minDmg
    ? [spec.minDmg[0] + dMinDmg, spec.minDmg[1] + dMinDmg]
    : [0, 0];
  const normalMaxDmg: [number, number] = spec.maxDmg
    ? [spec.maxDmg[0] + dMaxDmg, spec.maxDmg[1] + dMaxDmg]
    : [0, 0];
  const normalArmor: [number, number] = spec.armor
    ? [spec.armor[0] + dArmor, spec.armor[1] + dArmor]
    : [0, 0];
  const normalMagic: [number, number] =
    spec.magic || style === 'runed'
      ? [
          (spec.magic ? spec.magic[0] : 1) + dMagic,
          (spec.magic ? spec.magic[1] : 2) + dMagic,
        ]
      : [0, 0];

  return {
    normalMinDmg,
    normalMaxDmg,
    normalArmor,
    normalMagic,
    superiorMinDmg: makeSupRange(normalMinDmg),
    superiorMaxDmg: makeSupRange(normalMaxDmg),
    superiorArmor: makeSupRange(normalArmor),
    superiorMagic: makeSupRange(normalMagic),
  };
}

function makeStarterItem(
  idSuffix: string,
  templateId: string,
  name: string,
  slot: EquipSlot,
  visuals: ItemVisuals,
  stats: {
    baseValue: number;
    description: string;
    damage?: number;
    minDamage?: number;
    maxDamage?: number;
    armor?: number;
    critBonus?: number;
    magicBonus?: number;
    speedMod?: number;
    durability?: number;
  }
): GameItem {
  const dur = stats.durability ?? 60;
  const ranges = getBlueprintAttributeRanges(visuals.archetype, visuals.material, visuals.style);
  const hasWeaponDmg = (stats.damage ?? 0) > 0 || ranges.normalMaxDmg[1] > 0;
  const minDamage =
    stats.minDamage ??
    (ranges.normalMaxDmg[1] > 0
      ? Math.round((ranges.normalMinDmg[0] + ranges.normalMinDmg[1]) / 2)
      : hasWeaponDmg
      ? Math.max(1, Math.floor((stats.damage ?? 2) * 0.35))
      : undefined);
  const maxDamage =
    stats.maxDamage ??
    (ranges.normalMaxDmg[1] > 0
      ? Math.round((ranges.normalMaxDmg[0] + ranges.normalMaxDmg[1]) / 2)
      : hasWeaponDmg
      ? Math.max((minDamage ?? 1) + 2, Math.ceil((stats.damage ?? 4) * 0.65))
      : undefined);
  const armorVal =
    ranges.normalArmor[1] > 0 && (stats.armor ?? 0) > 0
      ? Math.round((ranges.normalArmor[0] + ranges.normalArmor[1]) / 2)
      : stats.armor ?? 0;

  const starterItem: GameItem = {
    id: `starter_${idSuffix}`,
    templateId,
    name,
    category: 'equipment',
    slot,
    stackable: false,
    quantity: 1,
    baseValue: stats.baseValue,
    description: stats.description,
    visuals,
    quality: 'Standard',
    damage: minDamage !== undefined && maxDamage !== undefined ? Math.round((minDamage + maxDamage) / 2) : stats.damage ?? 0,
    minDamage,
    maxDamage,
    armor: armorVal,
    critBonus: stats.critBonus,
    magicBonus: stats.magicBonus,
    speedMod: stats.speedMod,
    durability: dur,
    maxDurability: dur,
    statRollInfo: {
      normalMinDmg: ranges.normalMaxDmg[1] > 0 ? ranges.normalMinDmg : undefined,
      normalMaxDmg: ranges.normalMaxDmg[1] > 0 ? ranges.normalMaxDmg : undefined,
      normalArmor: ranges.normalArmor[1] > 0 ? ranges.normalArmor : undefined,
      normalMagic: ranges.normalMagic[1] > 0 ? ranges.normalMagic : undefined,
    },
  };
  starterItem.weight = getItemUnitWeight(starterItem);
  return starterItem;
}

export interface SkillStarterGrant {
  skill: SkillId;
  bonus: number;
  bonusGold?: number;
  summary: string;
  equipment: GameItem[];
  pack: { templateId: string; quantity: number }[];
}

export const SKILL_STARTER_GRANTS: Record<SkillId, SkillStarterGrant> = {
  swordsmanship: {
    skill: 'swordsmanship',
    bonus: 15,
    summary: 'Broadsword, copper bracers & healing bandages',
    equipment: [
      makeStarterItem(
        'skill_sword_wep',
        'copper_broadsword',
        'Copper Arming Broadsword',
        'weapon',
        { archetype: 'broadsword', material: 'copper', style: 'classic', trim: 'brass', dyeColor: '#28456c' },
        { baseValue: 38, description: 'Balanced Valenford militia broadsword.', damage: 14, critBonus: 0.06, speedMod: 1.05 }
      ),
      makeStarterItem(
        'skill_sword_arms',
        'copper_bracers',
        'Copper Militia Bracers',
        'arms',
        { archetype: 'bracers', material: 'copper', style: 'classic', trim: 'brass', dyeColor: '#28456c' },
        { baseValue: 24, description: 'Sturdy forearm guards for swordplay.', damage: 1, armor: 4 }
      ),
    ],
    pack: [
      { templateId: 'bandage', quantity: 3 },
      { templateId: 'healing_potion', quantity: 1 },
    ],
  },
  tactics: {
    skill: 'tactics',
    bonus: 15,
    summary: 'Scout hood, swift hide greaves & trail rations',
    equipment: [
      makeStarterItem(
        'skill_tactics_head',
        'ranger_hood',
        'Pathfinder Hood',
        'head',
        { archetype: 'hood', material: 'leather', style: 'classic', trim: 'brass', dyeColor: '#28456c' },
        { baseValue: 28, description: 'Supple scout hood offering clear sightlines.', armor: 4, critBonus: 0.02, speedMod: 1.02 }
      ),
      makeStarterItem(
        'skill_tactics_legs',
        'traveler_trousers',
        'Swift Hide Greaves',
        'legs',
        { archetype: 'leather_greaves', material: 'leather', style: 'classic', trim: 'none', dyeColor: '#28456c' },
        { baseValue: 28, description: 'Fitted trail greaves cut for nimble footwork.', armor: 4, speedMod: 1.03 }
      ),
    ],
    pack: [
      { templateId: 'trail_rations', quantity: 2 },
      { templateId: 'bandage', quantity: 2 },
    ],
  },
  parrying: {
    skill: 'parrying',
    bonus: 15,
    summary: 'Oak buckler, copper chain hauberk & repair ingots',
    equipment: [
      makeStarterItem(
        'skill_parry_off',
        'oak_buckler',
        'Oak Militia Buckler',
        'offhand',
        { archetype: 'buckler', material: 'oak', style: 'classic', trim: 'brass', dyeColor: '#28456c' },
        { baseValue: 28, description: 'Light shield painted in Valenford colors.', armor: 6 }
      ),
      makeStarterItem(
        'skill_parry_chest',
        'copper_hauberk',
        'Copper Chain Hauberk',
        'chest',
        { archetype: 'hauberk', material: 'copper', style: 'classic', trim: 'brass', dyeColor: '#28456c' },
        { baseValue: 38, description: 'Riveted copper mail shirt.', armor: 9 }
      ),
    ],
    pack: [
      { templateId: 'copper_ingot', quantity: 2 },
      { templateId: 'bandage', quantity: 2 },
    ],
  },
  magery: {
    skill: 'magery',
    bonus: 15,
    summary: 'Apprentice warstaff, spell grimoire & mana draughts',
    equipment: [
      makeStarterItem(
        'skill_mage_wep',
        'oak_warstaff',
        'Oak Apprentice Staff',
        'weapon',
        { archetype: 'warstaff', material: 'oak', style: 'runed', trim: 'azure', dyeColor: '#28456c' },
        { baseValue: 36, description: 'Runed focus staff for channeling arcane bolts.', damage: 11, magicBonus: 12, speedMod: 1.04 }
      ),
      makeStarterItem(
        'skill_mage_off',
        'apprentice_grimoire',
        'Novice Spell Grimoire',
        'offhand',
        { archetype: 'grimoire', material: 'oak', style: 'runed', trim: 'azure', dyeColor: '#28456c' },
        { baseValue: 32, description: 'Bound treatise amplifying arcane potency.', armor: 2, magicBonus: 7 }
      ),
    ],
    pack: [
      { templateId: 'mana_potion', quantity: 3 },
      { templateId: 'arcane_herb', quantity: 3 },
    ],
  },
  mining: {
    skill: 'mining',
    bonus: 15,
    summary: 'Iron mining cleaver, miner helm & ore satchel',
    equipment: [
      makeStarterItem(
        'skill_mine_wep',
        'iron_cleaver',
        'Iron Mining Cleaver',
        'weapon',
        { archetype: 'battleaxe', material: 'iron', style: 'classic', trim: 'brass', dyeColor: '#8f2929' },
        { baseValue: 40, description: 'Hefty iron cleaver forged for rock and foe alike.', damage: 15, critBonus: 0.05, speedMod: 0.94 }
      ),
      makeStarterItem(
        'skill_mine_head',
        'miner_cap',
        'Iron-Brimmed Miner Cap',
        'head',
        { archetype: 'ironhelm', material: 'copper', style: 'classic', trim: 'brass', dyeColor: '#8f2929' },
        { baseValue: 28, description: 'Reinforced helm built to deflect falling stone.', armor: 5 }
      ),
    ],
    pack: [
      { templateId: 'copper_ore', quantity: 5 },
      { templateId: 'iron_ore', quantity: 3 },
      { templateId: 'coal', quantity: 3 },
    ],
  },
  lumberjacking: {
    skill: 'lumberjacking',
    bonus: 15,
    summary: 'Woodsman hand-axe, ranger hood & seasoned timber',
    equipment: [
      makeStarterItem(
        'skill_lumber_wep',
        'copper_battleaxe',
        'Woodsman Hand-Axe',
        'weapon',
        { archetype: 'battleaxe', material: 'copper', style: 'classic', trim: 'brass', dyeColor: '#2d5c3b' },
        { baseValue: 34, description: 'Balanced felling axe that splits oak and shields.', damage: 13, critBonus: 0.05, speedMod: 1.0 }
      ),
      makeStarterItem(
        'skill_lumber_head',
        'ranger_hood',
        'Forester Wool Hood',
        'head',
        { archetype: 'hood', material: 'leather', style: 'classic', trim: 'none', dyeColor: '#2d5c3b' },
        { baseValue: 24, description: 'Moss-green hood worn by woodland timberwrights.', armor: 4 }
      ),
    ],
    pack: [
      { templateId: 'oak_timber', quantity: 6 },
      { templateId: 'yew_timber', quantity: 2 },
      { templateId: 'wild_berries', quantity: 3 },
    ],
  },
  blacksmithing: {
    skill: 'blacksmithing',
    bonus: 15,
    summary: 'Forge apron hauberk, smith bracers & smelted ingots',
    equipment: [
      makeStarterItem(
        'skill_smith_chest',
        'forge_jerkin',
        'Forgemaster Apron',
        'chest',
        { archetype: 'hauberk', material: 'copper', style: 'classic', trim: 'brass', dyeColor: '#8f2929' },
        { baseValue: 36, description: 'Thick forge apron studded with copper plates.', armor: 8 }
      ),
      makeStarterItem(
        'skill_smith_arms',
        'leather_bracers',
        'Heavy Smith Bracers',
        'arms',
        { archetype: 'bracers', material: 'leather', style: 'classic', trim: 'brass', dyeColor: '#2e2c36' },
        { baseValue: 22, description: 'Heat-resistant leather wrist guards.', damage: 1, armor: 4 }
      ),
    ],
    pack: [
      { templateId: 'copper_ingot', quantity: 4 },
      { templateId: 'iron_ingot', quantity: 2 },
      { templateId: 'coal', quantity: 3 },
    ],
  },
  tailoring: {
    skill: 'tailoring',
    bonus: 15,
    summary: 'Tailored traveler cloak, hide leggings & cured hides',
    equipment: [
      makeStarterItem(
        'skill_tailor_cloak',
        'traveler_cloak',
        'Artisan Woven Mantle',
        'cloak',
        { archetype: 'cloak', material: 'leather', style: 'classic', trim: 'gold', dyeColor: '#28456c' },
        { baseValue: 30, description: 'Finely stitched mantle offering wind protection.', armor: 3, magicBonus: 3, speedMod: 1.02 }
      ),
      makeStarterItem(
        'skill_tailor_legs',
        'traveler_trousers',
        'Cured Hide Leggings',
        'legs',
        { archetype: 'leather_greaves', material: 'leather', style: 'classic', trim: 'brass', dyeColor: '#2d5c3b' },
        { baseValue: 26, description: 'Supple hand-tailored leather leggings.', armor: 5 }
      ),
    ],
    pack: [
      { templateId: 'cured_hide', quantity: 5 },
      { templateId: 'oak_timber', quantity: 2 },
      { templateId: 'arcane_herb', quantity: 2 },
    ],
  },
  mercantile: {
    skill: 'mercantile',
    bonus: 15,
    bonusGold: 75,
    summary: 'Merchant signet ring, copper cuff, cider & +75 Gold',
    equipment: [
      makeStarterItem(
        'skill_merc_ring',
        'copper_ring',
        'Merchant Guild Signet',
        'ring',
        { archetype: 'signet_ring', material: 'copper', style: 'classic', trim: 'gold', dyeColor: '#b88b28' },
        { baseValue: 34, description: 'Licensed road-trader signet ring.', damage: 1, armor: 1, critBonus: 0.03, magicBonus: 2 }
      ),
      makeStarterItem(
        'skill_merc_bracelet',
        'copper_bracelet',
        'Guild Copper Cuff',
        'bracelet',
        { archetype: 'cuff_bracelet', material: 'copper', style: 'classic', trim: 'gold', dyeColor: '#b88b28' },
        { baseValue: 28, description: 'Stamped caravan wrist cuff.', armor: 2, magicBonus: 2 }
      ),
    ],
    pack: [
      { templateId: 'spiced_cider', quantity: 2 },
      { templateId: 'hearth_bread', quantity: 2 },
    ],
  },
  taming: {
    skill: 'taming',
    bonus: 15,
    summary: 'Beastcaller cloak, amber charm, 5x beast treats & 2x snares',
    equipment: [
      makeStarterItem(
        'skill_tame_cloak',
        'traveler_cloak',
        'Beastcaller Mantle',
        'cloak',
        { archetype: 'cloak', material: 'leather', style: 'classic', trim: 'brass', dyeColor: '#2d5c3b' },
        { baseValue: 30, description: 'Earth-scented woodland cloak that calms wary creatures.', armor: 3, magicBonus: 3 }
      ),
      makeStarterItem(
        'skill_tame_neck',
        'amber_pendant',
        'Sun-Amber Beast Charm',
        'necklace',
        { archetype: 'pendant', material: 'copper', style: 'classic', trim: 'gold', dyeColor: '#b88b28' },
        { baseValue: 34, description: 'Warm resin pendant carried by Valenford tamers.', armor: 2, magicBonus: 4 }
      ),
    ],
    pack: [
      { templateId: 'taming_treat', quantity: 5 },
      { templateId: 'silken_snare', quantity: 2 },
      { templateId: 'wild_berries', quantity: 3 },
    ],
  },
  cartography: {
    skill: 'cartography',
    bonus: 15,
    summary: 'Pathfinder hood, traveler cloak, treasure map & trail provisions',
    equipment: [
      makeStarterItem(
        'skill_carto_head',
        'ranger_hood',
        'Surveyor Pathfinder Hood',
        'head',
        { archetype: 'hood', material: 'leather', style: 'classic', trim: 'brass', dyeColor: '#2d5c3b' },
        { baseValue: 28, description: 'Weathered surveyor hood shaded for long frontier marches.', armor: 4, speedMod: 1.02 }
      ),
      makeStarterItem(
        'skill_carto_cloak',
        'traveler_cloak',
        'Wayfarer Chart Cloak',
        'cloak',
        { archetype: 'cloak', material: 'leather', style: 'classic', trim: 'gold', dyeColor: '#28456c' },
        { baseValue: 32, description: 'Pockets lined with brass compasses and waxed parchment.', armor: 3, magicBonus: 2, speedMod: 1.03 }
      ),
    ],
    pack: [
      { templateId: 'treasure_map', quantity: 1 },
      { templateId: 'trail_rations', quantity: 2 },
      { templateId: 'spring_waterskin', quantity: 2 },
    ],
  },
  fishing: {
    skill: 'fishing',
    bonus: 15,
    summary: "Oak angler's rod, grub bait, cured hides & river trout",
    equipment: [
      makeStarterItem(
        'skill_fish_rod',
        'oak_fishing_rod',
        "Oak Angler's Rod",
        'offhand',
        { archetype: 'fishing_rod', material: 'oak', style: 'classic', trim: 'brass', dyeColor: '#28456c' },
        { baseValue: 38, description: 'Supple oak rod fitted with brass line rings.', damage: 2, armor: 1, critBonus: 0.04, magicBonus: 2, speedMod: 1.04 }
      ),
      makeStarterItem(
        'skill_fish_cloak',
        'traveler_cloak',
        'Shoreline Oilskin Mantle',
        'cloak',
        { archetype: 'cloak', material: 'leather', style: 'classic', trim: 'azure', dyeColor: '#28456c' },
        { baseValue: 30, description: 'Waxed coastal mantle built for misty mornings by the water.', armor: 3, magicBonus: 2 }
      ),
    ],
    pack: [
      { templateId: 'bait_grub', quantity: 6 },
      { templateId: 'fish_trout', quantity: 2 },
      { templateId: 'spring_waterskin', quantity: 2 },
    ],
  },
  archery: {
    skill: 'archery',
    bonus: 15,
    summary: 'Oak Recurve Bow, copper arrows & ranger hood',
    equipment: [
      makeStarterItem(
        'skill_arch_bow',
        'oak_recurve_bow',
        'Oak Recurve Bow',
        'weapon',
        { archetype: 'bow', material: 'oak', style: 'classic', trim: 'brass', dyeColor: '#2d5c3b' },
        { baseValue: 44, description: 'Crisp laminated bow firing swift arrows at range.', damage: 13, critBonus: 0.08, speedMod: 1.06 }
      ),
      makeStarterItem(
        'skill_arch_hood',
        'ranger_hood',
        'Fletcher Hood',
        'head',
        { archetype: 'hood', material: 'leather', style: 'classic', trim: 'brass', dyeColor: '#2d5c3b' },
        { baseValue: 26, description: 'Trim leather hood keeping wind from the eye.', armor: 4, critBonus: 0.02 }
      ),
    ],
    pack: [
      { templateId: 'copper_arrow', quantity: 24 },
      { templateId: 'trail_rations', quantity: 2 },
      { templateId: 'bandage', quantity: 2 },
    ],
  },
  alchemy: {
    skill: 'alchemy',
    bonus: 15,
    summary: 'Moonleaf satchel, Windstrider & Fire-Ward draughts',
    equipment: [
      makeStarterItem(
        'skill_alch_chest',
        'scholar_tunic',
        'Apothecary Herbal Coat',
        'chest',
        { archetype: 'tunic', material: 'leather', style: 'runed', trim: 'azure', dyeColor: '#2d5c3b' },
        { baseValue: 34, description: 'Pocketed leather coat lined for reagent phials.', armor: 5, magicBonus: 4 }
      ),
    ],
    pack: [
      { templateId: 'arcane_herb', quantity: 5 },
      { templateId: 'wild_berries', quantity: 4 },
      { templateId: 'elixir_stamina_surge', quantity: 2 },
      { templateId: 'elixir_fire_ward', quantity: 1 },
      { templateId: 'healing_potion', quantity: 2 },
    ],
  },
  cooking: {
    skill: 'cooking',
    bonus: 15,
    summary: 'Herb-crusted venison, brook trout & feast ingredients',
    equipment: [
      makeStarterItem(
        'skill_cook_cloak',
        'traveler_cloak',
        'Hearthkeeper Mantle',
        'cloak',
        { archetype: 'cloak', material: 'leather', style: 'classic', trim: 'brass', dyeColor: '#8f2929' },
        { baseValue: 30, description: 'Heavy wool-lined traveler cloak spiced with camp smoke.', armor: 3, magicBonus: 2 }
      ),
    ],
    pack: [
      { templateId: 'cooked_steak_herb', quantity: 2 },
      { templateId: 'roasted_venison', quantity: 2 },
      { templateId: 'fish_trout', quantity: 2 },
      { templateId: 'spring_waterskin', quantity: 2 },
    ],
  },
  tinkering: {
    skill: 'tinkering',
    bonus: 15,
    summary: 'Lockpicks, whetstone repair kits & lantern oil',
    equipment: [
      makeStarterItem(
        'skill_tink_arms',
        'leather_bracers',
        'Artisan Tool Bracers',
        'arms',
        { archetype: 'bracers', material: 'copper', style: 'classic', trim: 'brass', dyeColor: '#b88b28' },
        { baseValue: 28, description: 'Reinforced wrist cuffs fitted with pick sleeves.', damage: 1, armor: 4 }
      ),
    ],
    pack: [
      { templateId: 'lockpick', quantity: 6 },
      { templateId: 'repair_kit', quantity: 2 },
      { templateId: 'lantern_oil', quantity: 2 },
      { templateId: 'copper_ingot', quantity: 2 },
    ],
  },
  runecraft: {
    skill: 'runecraft',
    bonus: 15,
    summary: 'Carved runestones, warded bangle & arcane reagents',
    equipment: [
      makeStarterItem(
        'skill_rune_brac',
        'warded_bangle',
        'Runed Carver Bangle',
        'bracelet',
        { archetype: 'runed_bangle', material: 'yew', style: 'runed', trim: 'azure', dyeColor: '#28456c' },
        { baseValue: 42, description: 'Etched yew bangle resonating with spell-stone harmonics.', armor: 3, magicBonus: 6 }
      ),
    ],
    pack: [
      { templateId: 'blank_runestone', quantity: 2 },
      { templateId: 'fey_dust', quantity: 2 },
      { templateId: 'mana_potion', quantity: 2 },
    ],
  },
  athletics: {
    skill: 'athletics',
    bonus: 15,
    summary: 'Swift leather greaves, saddlebags & windstrider tonic',
    equipment: [
      makeStarterItem(
        'skill_ath_legs',
        'traveler_trousers',
        'Strider Hide Greaves',
        'legs',
        { archetype: 'leather_greaves', material: 'leather', style: 'classic', trim: 'brass', dyeColor: '#28456c' },
        { baseValue: 34, description: 'Nimble trail greaves tailored for tireless marches.', armor: 5, speedMod: 1.05 }
      ),
    ],
    pack: [
      { templateId: 'leather_saddlebag', quantity: 1 },
      { templateId: 'elixir_stamina_surge', quantity: 2 },
      { templateId: 'spring_waterskin', quantity: 2 },
    ],
  },
  survival: {
    skill: 'survival',
    bonus: 15,
    summary: 'Ranger hood, lantern oil, trail rations & berries',
    equipment: [
      makeStarterItem(
        'skill_surv_cloak',
        'traveler_cloak',
        'Storm-Waxed Ranger Cloak',
        'cloak',
        { archetype: 'cloak', material: 'leather', style: 'classic', trim: 'brass', dyeColor: '#2d5c3b' },
        { baseValue: 34, description: 'Oiled weather-proof cloak turning rain and blizzard gale.', armor: 4, speedMod: 1.02 }
      ),
    ],
    pack: [
      { templateId: 'lantern_oil', quantity: 2 },
      { templateId: 'trail_rations', quantity: 3 },
      { templateId: 'wild_berries', quantity: 4 },
      { templateId: 'bandage', quantity: 3 },
    ],
  },
};

export interface StarterLoadout {
  skills: Record<SkillId, number>;
  skillXp: Record<SkillId, number>;
  gold: number;
  equipment: Partial<Record<EquipSlot, GameItem>>;
  inventory: GameItem[];
}

export function normalizeOriginToCurrent(origin: CharacterOrigin): ArchetypeOrigin | 'Custom' {
  if (origin === 'Squire') return 'Warrior';
  if (origin === 'Apprentice') return 'Caster';
  if (origin === 'Miner') return 'Crafter';
  if (origin === 'Peddler') return 'Merchant';
  return origin;
}

export function createStarterLoadout(appearanceOrOrigin: CharacterAppearance | CharacterOrigin): StarterLoadout {
  const appearance: CharacterAppearance =
    typeof appearanceOrOrigin === 'string'
      ? { name: 'Alden', origin: appearanceOrOrigin, skinColor: '#dfb08c', hairStyle: 'short', hairColor: '#6b4226' }
      : appearanceOrOrigin;

  const skills: Record<SkillId, number> = {
    swordsmanship: 0,
    archery: 0,
    tactics: 0,
    parrying: 0,
    magery: 0,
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
  };
  const skillXp: Record<SkillId, number> = {
    swordsmanship: 0,
    archery: 0,
    tactics: 0,
    parrying: 0,
    magery: 0,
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
  };

  const resolvedOrigin = normalizeOriginToCurrent(appearance.origin);
  const equipment: Partial<Record<EquipSlot, GameItem>> = {};
  const packCounts = new Map<string, number>();
  const extraUnstackableGear: GameItem[] = [];
  let gold = 65;

  const addPack = (templateId: string, qty: number) => {
    packCounts.set(templateId, (packCounts.get(templateId) ?? 0) + qty);
  };
  addPack('lockpick', 2);

  if (resolvedOrigin === 'Custom') {
    const picked = appearance.customSkills && appearance.customSkills.length === 2
      ? appearance.customSkills
      : (['swordsmanship', 'taming'] as [SkillId, SkillId]);
    const uniquePicks = Array.from(new Set(picked));

    for (const sid of uniquePicks) {
      const grant = SKILL_STARTER_GRANTS[sid];
      skills[sid] = Math.min(100, skills[sid] + grant.bonus);
      if (grant.bonusGold) gold += grant.bonusGold;
      for (const eq of grant.equipment) {
        const slot = eq.slot!;
        if (!equipment[slot]) {
          equipment[slot] = { ...eq };
        } else {
          // If both chosen skills grant the same slot, keep primary equipped and place secondary into pack
          extraUnstackableGear.push({ ...eq, id: `${eq.id}_pack` });
        }
      }
      for (const pItem of grant.pack) {
        addPack(pItem.templateId, pItem.quantity);
      }
    }

    // Ensure baseline weapon, chest, and legs are always equipped even for non-martial skill pairs
    if (!equipment.weapon) {
      equipment.weapon = makeStarterItem(
        'custom_base_wep',
        'copper_shortsword',
        'Copper Shortsword',
        'weapon',
        { archetype: 'shortsword', material: 'copper', style: 'classic', trim: 'brass', dyeColor: '#28456c' },
        { baseValue: 32, description: 'Dependable travel blade.', damage: 12, critBonus: 0.05, speedMod: 1.08 }
      );
    }
    if (!equipment.chest) {
      equipment.chest = makeStarterItem(
        'custom_base_chest',
        'starter_tunic',
        'Cured Leather Jerkin',
        'chest',
        { archetype: 'jerkin', material: 'leather', style: 'classic', trim: 'none', dyeColor: '#28456c' },
        { baseValue: 30, description: 'Sturdy traveler attire.', armor: 6 }
      );
    }
    if (!equipment.legs) {
      equipment.legs = makeStarterItem(
        'custom_base_legs',
        'traveler_trousers',
        'Stitched Traveler Leggings',
        'legs',
        { archetype: 'trousers', material: 'leather', style: 'classic', trim: 'none', dyeColor: '#28456c' },
        { baseValue: 26, description: 'Dependable lower-body protection.', armor: 4, speedMod: 1.02 }
      );
    }
    addPack('spring_waterskin', 2);
    addPack('trail_rations', 1);
    if (!packCounts.has('healing_potion')) addPack('healing_potion', 1);
  } else {
    const def = ARCHETYPE_LOADOUTS[resolvedOrigin];
    gold = def.gold;
    for (const [sid, amt] of Object.entries(def.skillBonuses)) {
      skills[sid as SkillId] = Math.min(100, skills[sid as SkillId] + (amt ?? 0));
    }
    for (const pItem of def.starterPack) {
      addPack(pItem.templateId, pItem.quantity);
    }

    if (resolvedOrigin === 'Warrior') {
      equipment.weapon = makeStarterItem(
        'war_wep',
        'copper_broadsword',
        'Vanguard Broadsword',
        'weapon',
        { archetype: 'broadsword', material: 'iron', style: 'classic', trim: 'brass', dyeColor: '#28456c' },
        { baseValue: 44, description: 'Heavy iron arming sword carried by Valenford warriors.', damage: 15, critBonus: 0.06, speedMod: 1.04 }
      );
      equipment.offhand = makeStarterItem(
        'war_off',
        'oak_buckler',
        'Oak Militia Buckler',
        'offhand',
        { archetype: 'buckler', material: 'oak', style: 'classic', trim: 'brass', dyeColor: '#28456c' },
        { baseValue: 26, description: 'Light shield painted in Valenford colors.', armor: 6 }
      );
      equipment.head = makeStarterItem(
        'war_head',
        'copper_helm',
        'Warden Iron Helm',
        'head',
        { archetype: 'ironhelm', material: 'copper', style: 'classic', trim: 'brass', dyeColor: '#28456c' },
        { baseValue: 30, description: 'Open-faced militia helm.', armor: 5 }
      );
      equipment.chest = makeStarterItem(
        'war_chest',
        'copper_hauberk',
        'Copper Chain Hauberk',
        'chest',
        { archetype: 'hauberk', material: 'copper', style: 'classic', trim: 'brass', dyeColor: '#28456c' },
        { baseValue: 38, description: 'Riveted chain mail tunic.', armor: 9 }
      );
      equipment.legs = makeStarterItem(
        'war_legs',
        'chain_leggings',
        'Copper Chain Leggings',
        'legs',
        { archetype: 'chain_leggings', material: 'copper', style: 'classic', trim: 'brass', dyeColor: '#28456c' },
        { baseValue: 30, description: 'Linked copper leggings.', armor: 6 }
      );
      equipment.arms = makeStarterItem(
        'war_arms',
        'copper_bracers',
        'Copper Militia Bracers',
        'arms',
        { archetype: 'bracers', material: 'copper', style: 'classic', trim: 'brass', dyeColor: '#28456c' },
        { baseValue: 24, description: 'Sturdy copper forearm guards.', damage: 1, armor: 4 }
      );
    } else if (resolvedOrigin === 'Caster') {
      equipment.weapon = makeStarterItem(
        'cast_wep',
        'oak_warstaff',
        'Oak Apprentice Staff',
        'weapon',
        { archetype: 'warstaff', material: 'oak', style: 'runed', trim: 'azure', dyeColor: '#28456c' },
        { baseValue: 38, description: 'Runed stave attuned to arcane bolts.', damage: 11, critBonus: 0.05, magicBonus: 13, speedMod: 1.05 }
      );
      equipment.offhand = makeStarterItem(
        'cast_off',
        'apprentice_grimoire',
        'Novice Spell Grimoire',
        'offhand',
        { archetype: 'grimoire', material: 'oak', style: 'runed', trim: 'azure', dyeColor: '#28456c' },
        { baseValue: 32, description: 'Annotated treatise on Valenford arcane bolts.', armor: 2, magicBonus: 8 }
      );
      equipment.head = makeStarterItem(
        'cast_head',
        'scholar_hood',
        'Scholar Hood',
        'head',
        { archetype: 'hood', material: 'leather', style: 'runed', trim: 'azure', dyeColor: '#28456c' },
        { baseValue: 26, description: 'Lined hood favored by grove initiates.', armor: 3, magicBonus: 3 }
      );
      equipment.chest = makeStarterItem(
        'cast_chest',
        'scholar_tunic',
        'Runed Apprentice Robe',
        'chest',
        { archetype: 'tunic', material: 'leather', style: 'runed', trim: 'azure', dyeColor: '#28456c' },
        { baseValue: 34, description: 'Supple stitched vestments woven for casting.', armor: 5, magicBonus: 4 }
      );
      equipment.legs = makeStarterItem(
        'cast_legs',
        'traveler_trousers',
        'Woven Scholar Trousers',
        'legs',
        { archetype: 'trousers', material: 'leather', style: 'classic', trim: 'azure', dyeColor: '#28456c' },
        { baseValue: 26, description: 'Light linen-trimmed travel trousers.', armor: 4, magicBonus: 2, speedMod: 1.02 }
      );
      equipment.necklace = makeStarterItem(
        'cast_neck',
        'amber_pendant',
        'Apprentice Focus Pendant',
        'necklace',
        { archetype: 'pendant', material: 'copper', style: 'runed', trim: 'azure', dyeColor: '#28456c' },
        { baseValue: 30, description: 'Warm focus pendant hung over robes.', armor: 2, magicBonus: 5 }
      );
    } else if (resolvedOrigin === 'Crafter') {
      equipment.weapon = makeStarterItem(
        'craft_wep',
        'iron_cleaver',
        'Iron Forging Axe',
        'weapon',
        { archetype: 'battleaxe', material: 'iron', style: 'classic', trim: 'brass', dyeColor: '#8f2929' },
        { baseValue: 40, description: 'Balanced iron axe suited for timber and combat.', damage: 14, critBonus: 0.05, speedMod: 0.96 }
      );
      equipment.head = makeStarterItem(
        'craft_head',
        'miner_cap',
        'Iron-Brimmed Miner Cap',
        'head',
        { archetype: 'ironhelm', material: 'copper', style: 'classic', trim: 'brass', dyeColor: '#8f2929' },
        { baseValue: 28, description: 'Reinforced helm built to deflect falling stone.', armor: 5 }
      );
      equipment.chest = makeStarterItem(
        'craft_chest',
        'forge_jerkin',
        'Artisan Forge Apron',
        'chest',
        { archetype: 'jerkin', material: 'leather', style: 'classic', trim: 'brass', dyeColor: '#8f2929' },
        { baseValue: 34, description: 'Thick cured-hide smithing apron.', armor: 7 }
      );
      equipment.legs = makeStarterItem(
        'craft_legs',
        'traveler_trousers',
        'Reinforced Work Leggings',
        'legs',
        { archetype: 'leather_greaves', material: 'leather', style: 'classic', trim: 'brass', dyeColor: '#2e2c36' },
        { baseValue: 28, description: 'Heavy stitched leggings for mine and workshop.', armor: 5 }
      );
      equipment.arms = makeStarterItem(
        'craft_arms',
        'leather_bracers',
        'Heavy Artisan Bracers',
        'arms',
        { archetype: 'bracers', material: 'leather', style: 'classic', trim: 'brass', dyeColor: '#2e2c36' },
        { baseValue: 22, description: 'Thick leather wrist guards for swinging heavy tools.', damage: 1, armor: 4 }
      );
    } else {
      // Merchant
      equipment.weapon = makeStarterItem(
        'merc_wep',
        'copper_shortsword',
        'Guild Traveler Shortsword',
        'weapon',
        { archetype: 'shortsword', material: 'copper', style: 'classic', trim: 'gold', dyeColor: '#2d5c3b' },
        { baseValue: 35, description: 'Trim sidearm carried along trade roads.', damage: 12, critBonus: 0.06, speedMod: 1.1 }
      );
      equipment.chest = makeStarterItem(
        'merc_chest',
        'starter_tunic',
        'Emerald Guild Tunic',
        'chest',
        { archetype: 'jerkin', material: 'leather', style: 'classic', trim: 'gold', dyeColor: '#2d5c3b' },
        { baseValue: 34, description: 'Fine cured-leather merchant coat.', armor: 6 }
      );
      equipment.legs = makeStarterItem(
        'merc_legs',
        'traveler_trousers',
        'Traveler Riding Trousers',
        'legs',
        { archetype: 'trousers', material: 'leather', style: 'classic', trim: 'none', dyeColor: '#2d5c3b' },
        { baseValue: 28, description: 'Supple trousers tailored for long caravan roads.', armor: 4, speedMod: 1.03 }
      );
      equipment.cloak = makeStarterItem(
        'merc_cloak',
        'traveler_cloak',
        'Merchant Mantle',
        'cloak',
        { archetype: 'cloak', material: 'leather', style: 'classic', trim: 'gold', dyeColor: '#8f2929' },
        { baseValue: 32, description: 'Fine woven traveling cloak.', armor: 4, magicBonus: 4 }
      );
      equipment.ring = makeStarterItem(
        'merc_ring',
        'copper_ring',
        'Merchant Guild Signet',
        'ring',
        { archetype: 'signet_ring', material: 'copper', style: 'classic', trim: 'gold', dyeColor: '#b88b28' },
        { baseValue: 34, description: 'Stamped copper signet worn by licensed road traders.', damage: 1, armor: 1, critBonus: 0.03, magicBonus: 2 }
      );
      equipment.bracelet = makeStarterItem(
        'merc_bracelet',
        'copper_bracelet',
        'Guild Copper Cuff',
        'bracelet',
        { archetype: 'cuff_bracelet', material: 'copper', style: 'classic', trim: 'gold', dyeColor: '#b88b28' },
        { baseValue: 26, description: 'Gilded merchant wrist cuff.', armor: 2, magicBonus: 2 }
      );
    }
  }

  const inventory: GameItem[] = [
    ...Array.from(packCounts.entries()).map(([tid, qty]) => createItemFromTemplate(tid, qty)),
    ...extraUnstackableGear,
  ];

  return { skills, skillXp, gold, equipment, inventory };
}

export function createStarterEquipment(
  appearanceOrOrigin: CharacterAppearance | CharacterOrigin
): Partial<Record<EquipSlot, GameItem>> {
  return createStarterLoadout(appearanceOrOrigin).equipment;
}

export function normalizeEquipSlot(rawSlot?: string): EquipSlot | undefined {
  if (!rawSlot) return undefined;
  if (rawSlot === 'helm') return 'head';
  if (rawSlot === 'shield') return 'offhand';
  if (
    rawSlot === 'head' ||
    rawSlot === 'chest' ||
    rawSlot === 'legs' ||
    rawSlot === 'arms' ||
    rawSlot === 'cloak' ||
    rawSlot === 'weapon' ||
    rawSlot === 'offhand' ||
    rawSlot === 'ring' ||
    rawSlot === 'bracelet' ||
    rawSlot === 'necklace'
  ) {
    return rawSlot;
  }
  return undefined;
}

export function normalizePlayerEquipment(player: PlayerState): void {
  const rawEquip = (player.equipment ?? {}) as Record<string, GameItem | undefined>;
  const normalized: Partial<Record<EquipSlot, GameItem>> = {};
  for (const [k, item] of Object.entries(rawEquip)) {
    if (!item) continue;
    const mapped = normalizeEquipSlot(k) ?? normalizeEquipSlot(item.slot as string | undefined);
    if (!mapped) continue;
    normalized[mapped] = { ...item, slot: mapped };
  }
  player.equipment = normalized;
  if (Array.isArray(player.inventory)) {
    for (const item of player.inventory) {
      if (item.slot) {
        const mapped = normalizeEquipSlot(item.slot as string);
        if (mapped) item.slot = mapped;
      }
    }
  }
}

export function createInitialQuests(): QuestProgress[] {
  return [
    {
      id: 'fractured_anvil',
      title: 'The Fractured Anvil',
      giver: 'Master Torin',
      stage: 0,
      summary: 'Bandits in the Ironcrag Foothills hijacked a shipment of Dwarven Ember-Coal.',
      objectives: {
        0: 'Speak with Master Torin at the Valenford Forge.',
        1: 'Head east to Ironcrag Foothills to recover Dwarven Ember-Coal from Bandits, or speak with Chief Vane.',
        2: 'Return to Master Torin with the Ember-Coal, or deliver forged Iron blades to Vane.',
        99: 'Resolved the Ember-Coal crisis.',
      },
    },
    {
      id: 'whispering_blight',
      title: 'Shadows in Whispering Woods',
      giver: 'Captain Lyra',
      stage: 0,
      summary: 'A creeping blight twists the northern grove. Purify the shrine or claim its dark power.',
      objectives: {
        0: 'Speak with Ranger Captain Lyra near the northern gate.',
        1: 'Venture north into Whispering Woods and locate the Ancient Shrine.',
        2: 'Report your choice to Captain Lyra.',
        99: 'The Whispering Woods shrine has been settled.',
      },
    },
    {
      id: 'mayors_ledger',
      title: "The Mayor's Missing Ledger",
      giver: 'Mayor Aldric',
      stage: 0,
      summary: 'A tax ledger vanished into the Haunted Ruins to the southeast.',
      objectives: {
        0: 'Speak with Mayor Aldric in Valenford Market Square.',
        1: 'Defeat the Lich Lord or search the Haunted Ruins in the southeast for the Sealed Tax Ledger.',
        2: 'Return the Sealed Tax Ledger to Mayor Aldric (or trade it to Alchemist Mira).',
        99: 'The matter of the Valenford Tax Ledger is closed.',
      },
    },
  ];
}

export const MARKET_EVENTS: Omit<MarketEvent, 'remainingSec'>[] = [
  {
    id: 'border_skirmish',
    title: 'Border Garrison Alert',
    description: 'Militia patrols are buying blades and plate armor at +30% premium.',
    modifiers: { weapon: 0.3, armor: 0.25, iron_ingot: 0.2, steel_ingot: 0.25 },
  },
  {
    id: 'caravan_arrival',
    title: 'Southern Caravan Arrived',
    description: 'Surplus timber and hides lower raw wood & leather prices by 20%.',
    modifiers: { oak_timber: -0.2, cured_hide: -0.2, copper_ingot: -0.15 },
  },
  {
    id: 'guild_smelt',
    title: 'Guild Smelting Rush',
    description: 'Artisans bid heavily for raw ores and coal (+25%).',
    modifiers: { copper_ore: 0.25, iron_ore: 0.25, mithril_ore: 0.3, coal: 0.3 },
  },
  {
    id: 'alchemist_boom',
    title: 'Plague Scare Rumors',
    description: 'Tonics, bandages, and Moonleaf Herbs fetch +30% in the square.',
    modifiers: { healing_potion: 0.3, mana_potion: 0.25, bandage: 0.3, arcane_herb: 0.25 },
  },
];

export const MERCHANT_CATALOGS: Record<'smith_supply' | 'armory' | 'alchemist', string[]> = {
  smith_supply: [
    'copper_ore',
    'iron_ore',
    'coal',
    'copper_ingot',
    'iron_ingot',
    'oak_timber',
    'cured_hide',
    'hearth_bread',
    'spring_waterskin',
    'taming_treat',
    'bait_grub',
    'copper_arrow',
    'lockpick',
    'repair_kit',
    'campfire_kit',
    'waystone_charge',
    'valenford_hearth_pie',
    'ironcrag_miner_stout',
    'caldera_cinder_chili',
  ],
  armory: [
    'ranger_hood',
    'traveler_trousers',
    'iron_greaves',
    'leather_bracers',
    'iron_gauntlets',
    'parry_dirk',
    'iron_ingot',
    'steel_ingot',
    'cured_hide',
    'yew_timber',
    'bandage',
    'trail_rations',
    'spring_waterskin',
    'taming_treat',
    'silken_snare',
    'ember_lure',
    'bait_grub',
    'lure_copper',
    'copper_arrow',
    'iron_arrow',
    'lockpick',
    'repair_kit',
    'leather_saddlebag',
    'campfire_kit',
    'waystone_charge',
    'valenford_hearth_pie',
    'elderwood_venison_stew',
    'sunlit_saffron_bisque',
  ],
  alchemist: [
    'apprentice_grimoire',
    'copper_ring',
    'silver_bracelet',
    'amber_pendant',
    'healing_potion',
    'mana_potion',
    'bandage',
    'arcane_herb',
    'fey_dust',
    'spider_venom',
    'ectoplasm',
    'wyvern_scale',
    'obsidian_shard',
    'spiced_cider',
    'trail_rations',
    'wild_berries',
    'taming_treat',
    'rune_tether',
    'ember_lure',
    'soul_seal',
    'lure_fey',
    'treasure_map',
    'elixir_fire_ward',
    'elixir_frost_skin',
    'elixir_stamina_surge',
    'elixir_venom_edge',
    'lantern_oil',
    'blank_runestone',
    'waystone_charge',
    'campfire_kit',
    'ruins_astral_nectar',
  ],
};

export const SPELLS: SpellDef[] = [
  {
    id: 'spark_dart',
    name: 'Spark Dart',
    tier: 'Cantrip',
    kind: 'projectile',
    minMagery: 0,
    manaCost: 7,
    cooldown: 0.36,
    basePower: 8,
    mageryScale: 0.26,
    equipScale: 0.55,
    color: '#38bdf8',
    starterKnown: true,
    castReagents: [],
    discoverySource: 'Innate Cantrip (Known by all adventurers)',
    description: 'Fires a swift, low-mana spark of raw aether. Easy to cast with no reagent cost, ideal for training early Magery.',
  },
  {
    id: 'mend_flesh',
    name: 'Lesser Mend',
    tier: 'Initiate',
    kind: 'self_heal',
    minMagery: 0,
    manaCost: 14,
    cooldown: 2.0,
    basePower: 18,
    mageryScale: 0.38,
    equipScale: 0.6,
    color: '#34d399',
    starterKnown: true,
    castReagents: [],
    discoverySource: 'Innate Initiate Orison (Known by all adventurers)',
    description: 'Weaves gentle restorative light to mend minor wounds immediately without requiring reagents.',
  },
  {
    id: 'arcane_bolt',
    name: 'Arcane Bolt',
    tier: 'Initiate',
    kind: 'projectile',
    minMagery: 6,
    manaCost: 12,
    cooldown: 0.44,
    basePower: 14,
    mageryScale: 0.4,
    equipScale: 0.85,
    color: '#60a5fa',
    casterOriginKnown: true,
    castReagents: [],
    researchCost: {
      minMagery: 6,
      gold: 25,
      items: [{ templateId: 'arcane_herb', quantity: 1 }],
    },
    tutorCostGold: 30,
    discoverySource: 'Known by Casters · Research at Magery 6 or learn from Apothecary Elara / Healers',
    description: 'Focused bolt of condensed aether dealing steady single-target damage with no reagent requirement.',
  },
  {
    id: 'frost_shard',
    name: 'Glacial Lance',
    tier: 'Adept',
    kind: 'projectile',
    minMagery: 15,
    manaCost: 16,
    cooldown: 0.62,
    basePower: 24,
    mageryScale: 0.52,
    equipScale: 1.0,
    color: '#67e8f9',
    slowDuration: 3.5,
    castReagents: [{ templateId: 'arcane_herb', quantity: 1 }],
    researchCost: {
      minMagery: 15,
      gold: 55,
      items: [{ templateId: 'arcane_herb', quantity: 3 }],
    },
    tutorCostGold: 70,
    discoverySource: 'Research in Grimoire (Magery 15 + 3 Moonleaf) or taught by Apothecary Elara & Healers',
    description: 'Hurls a crystalline ice spear that pierces targets and Chills them for 3.5s, slowing their movement and attacks.',
  },
  {
    id: 'venom_nova',
    name: 'Blighted Miasma',
    tier: 'Adept',
    kind: 'aoe_proj',
    minMagery: 24,
    manaCost: 20,
    cooldown: 0.95,
    basePower: 29,
    mageryScale: 0.58,
    equipScale: 1.05,
    color: '#a3e635',
    aoeRadius: 2.6,
    slowDuration: 2.5,
    castReagents: [{ templateId: 'spider_venom', quantity: 1 }],
    researchCost: {
      minMagery: 24,
      gold: 85,
      items: [
        { templateId: 'spider_venom', quantity: 2 },
        { templateId: 'arcane_herb', quantity: 2 },
      ],
    },
    tutorCostGold: 110,
    discoverySource: 'Seek out Hermit / Woods Mentors or research with Venomous Fang Sacs from spiders & lurkers',
    description: 'Launches an unstable globe of marsh toxin that bursts in a 2.6-tile cloud, damaging and weakening all foes caught inside.',
  },
  {
    id: 'aether_ward',
    name: 'Runic Aegis',
    tier: 'Adept',
    kind: 'ward',
    minMagery: 32,
    manaCost: 24,
    cooldown: 3.6,
    basePower: 34,
    mageryScale: 0.6,
    equipScale: 0.9,
    color: '#c084fc',
    wardDuration: 1.8,
    castReagents: [{ templateId: 'fey_dust', quantity: 1 }],
    researchCost: {
      minMagery: 32,
      gold: 120,
      items: [
        { templateId: 'fey_dust', quantity: 2 },
        { templateId: 'arcane_herb', quantity: 2 },
      ],
    },
    tutorCostGold: 150,
    discoverySource: 'Meditate at a Waystone Shrine or research with Luminous Fey-Pollen from woodland fey',
    description: 'Restores vital health & stamina while erecting an impenetrable Runic Barrier for 1.8s and repelling adjacent foes.',
  },
  {
    id: 'chain_lightning',
    name: 'Stormcall Arc',
    tier: 'Master',
    kind: 'chain_proj',
    minMagery: 44,
    manaCost: 28,
    cooldown: 1.05,
    basePower: 42,
    mageryScale: 0.76,
    equipScale: 1.25,
    color: '#fde047',
    chainTargets: 3,
    castReagents: [
      { templateId: 'fey_dust', quantity: 1 },
      { templateId: 'arcane_herb', quantity: 1 },
    ],
    researchCost: {
      minMagery: 44,
      gold: 180,
      items: [
        { templateId: 'fey_dust', quantity: 3 },
        { templateId: 'ectoplasm', quantity: 2 },
      ],
    },
    tutorCostGold: 220,
    discoverySource: 'Taught by Mystic Mentors & Shrines or researched with Fey-Pollen and Spectral Ectoplasm',
    description: 'Unleashes a high-voltage lightning bolt that leaps from the primary target to up to 3 additional nearby enemies.',
  },
  {
    id: 'soul_drain',
    name: 'Wraith Harvest',
    tier: 'Master',
    kind: 'drain_proj',
    minMagery: 56,
    manaCost: 32,
    cooldown: 1.2,
    basePower: 52,
    mageryScale: 0.88,
    equipScale: 1.4,
    color: '#f43f5e',
    lifeStealRatio: 0.45,
    castReagents: [{ templateId: 'ectoplasm', quantity: 1 }],
    researchCost: {
      minMagery: 56,
      gold: 250,
      items: [
        { templateId: 'ectoplasm', quantity: 4 },
        { templateId: 'spider_venom', quantity: 2 },
      ],
    },
    tutorCostGold: 300,
    discoverySource: 'Sought out in the Haunted Ruins (Malakor / Ruins Shrines) or researched from Spectral Ectoplasm',
    description: 'Fires a ravenous necrotic bolt that devours life force, restoring 45% of all damage dealt directly to your Health.',
  },
  {
    id: 'meteor_cataclysm',
    name: 'Caldera Cataclysm',
    tier: 'Archmage',
    kind: 'aoe_proj',
    minMagery: 70,
    manaCost: 40,
    cooldown: 1.55,
    basePower: 74,
    mageryScale: 1.15,
    equipScale: 1.75,
    color: '#fb923c',
    aoeRadius: 3.5,
    castReagents: [
      { templateId: 'wyvern_scale', quantity: 1 },
      { templateId: 'coal', quantity: 1 },
    ],
    researchCost: {
      minMagery: 70,
      gold: 360,
      items: [
        { templateId: 'wyvern_scale', quantity: 3 },
        { templateId: 'obsidian_shard', quantity: 2 },
      ],
    },
    tutorCostGold: 440,
    discoverySource: 'Sought out in the Obsidian Caldera or researched using Cinderheart Scales & Obsidian Shards',
    description: 'Hurls a miniature volcanic star that detonates across a 3.5-tile blast zone in searing magma and shockwaves.',
  },
  {
    id: 'astral_sovereign',
    name: 'Astral Nova',
    tier: 'Archmage',
    kind: 'nova_lance',
    minMagery: 84,
    manaCost: 48,
    cooldown: 2.1,
    basePower: 92,
    mageryScale: 1.35,
    equipScale: 2.0,
    color: '#e879f9',
    aoeRadius: 3.8,
    castReagents: [
      { templateId: 'ectoplasm', quantity: 1 },
      { templateId: 'wyvern_scale', quantity: 1 },
    ],
    researchCost: {
      minMagery: 84,
      gold: 520,
      items: [
        { templateId: 'ectoplasm', quantity: 3 },
        { templateId: 'wyvern_scale', quantity: 3 },
        { templateId: 'fey_dust', quantity: 3 },
      ],
    },
    tutorCostGold: 620,
    discoverySource: 'Ancient Waystone Mystery or Archmage Research using Ectoplasm, Cinderheart Scales & Fey-Pollen',
    description: 'Detonates a celestial supernova around the caster while firing an astral lance, devastating foes and healing 40 HP.',
  },
];

export const SPELL_MAP: Record<SpellId, SpellDef> = SPELLS.reduce(
  (acc, sp) => {
    acc[sp.id] = sp;
    return acc;
  },
  {} as Record<SpellId, SpellDef>
);

export function getStarterKnownSpells(appearance: CharacterAppearance): SpellId[] {
  const base: SpellId[] = ['spark_dart', 'mend_flesh'];
  const isCaster =
    appearance.origin === 'Caster' ||
    appearance.origin === 'Apprentice' ||
    (appearance.origin === 'Custom' && appearance.customSkills?.includes('magery'));
  if (isCaster) {
    base.push('arcane_bolt');
  }
  return base;
}

export function getSpellPower(spell: SpellDef, player: PlayerState): number {
  const equipMagic = Object.values(player.equipment).reduce((a, b) => a + (b?.magicBonus ?? 0), 0);
  const activeCompBonus = getCompanionPlayerBonuses(player.companions?.find((c) => c.active));
  const grimoireBonus = player.equipment.offhand?.visuals?.archetype === 'grimoire' ? 1.12 : 1.0;
  return Math.round(
    (spell.basePower +
      (player.skills.magery ?? 0) * spell.mageryScale +
      (equipMagic + activeCompBonus.magicBonus) * spell.equipScale) *
      grimoireBonus
  );
}

/**
 * Returns the probability (0..0.55) that a caster's Magery mastery preserves reagents on cast.
 */
export function getSpellReagentSaveChance(spell: SpellDef, magerySkill: number): number {
  if (spell.castReagents.length === 0) return 1;
  const surplus = Math.max(0, magerySkill - spell.minMagery);
  return Math.min(0.55, surplus * 0.01);
}

/**
 * Returns an optional arcane reagent templateId dropped by specific creature families.
 */
export function getBonusMonsterReagentDrop(kind: EnemyKind | string, isBoss?: boolean): { templateId: string; chance: number } | null {
  switch (kind) {
    case 'spider':
    case 'bog_lurker':
    case 'sand_scorpion':
    case 'crab':
      return { templateId: 'spider_venom', chance: isBoss ? 1.0 : 0.62 };
    case 'lumimoth':
    case 'star_fawn':
    case 'thorn_sprite':
    case 'treant':
    case 'crystal_fox':
      return { templateId: 'fey_dust', chance: isBoss ? 1.0 : 0.6 };
    case 'skeleton':
    case 'wraith':
    case 'necromancer':
    case 'lich_boss':
    case 'jelly_wisp':
    case 'lantern_wisp':
    case 'gloom_stalker':
      return { templateId: 'ectoplasm', chance: isBoss ? 1.0 : 0.65 };
    case 'ember_salamander':
    case 'ash_wyvern':
    case 'lava_golem':
    case 'tide_drake':
    case 'golem_boss':
      return { templateId: 'wyvern_scale', chance: isBoss ? 1.0 : 0.68 };
    default:
      return null;
  }
}

export interface FieldCraftRecipe {
  id: string;
  name: string;
  categoryLabel:
    | 'Survival'
    | 'Alchemy'
    | 'Cooking'
    | 'Tinkering'
    | 'Runecraft'
    | 'Archery'
    | 'Taming Lure'
    | 'Fishing Bait'
    | 'Angler Fare'
    | 'Regional Fare';
  outputId: string;
  outputQty: number;
  skillUsed:
    | 'tailoring'
    | 'magery'
    | 'alchemy'
    | 'cooking'
    | 'tinkering'
    | 'runecraft'
    | 'archery'
    | 'taming'
    | 'fishing'
    | 'blacksmithing';
  minSkill: number;
  xpGain: number;
  inputs: { templateId: string; name: string; qty: number }[];
  description: string;
}

export const FIELD_CRAFT_RECIPES: FieldCraftRecipe[] = [
  {
    id: 'craft_bandage',
    name: 'Linen Bandage',
    categoryLabel: 'Survival',
    outputId: 'bandage',
    outputQty: 2,
    skillUsed: 'tailoring',
    minSkill: 0,
    xpGain: 0.4,
    inputs: [{ templateId: 'cured_hide', name: 'Cured Hide', qty: 1 }],
    description: 'Cut and bind clean strips from cured pelts to dress wounds in the wild.',
  },
  {
    id: 'craft_waterskin',
    name: 'Spring Waterskin',
    categoryLabel: 'Survival',
    outputId: 'spring_waterskin',
    outputQty: 1,
    skillUsed: 'tailoring',
    minSkill: 0,
    xpGain: 0.4,
    inputs: [{ templateId: 'cured_hide', name: 'Cured Hide', qty: 1 }],
    description: 'Stitch a supple hide flask ready for springs and long marches.',
  },
  {
    id: 'craft_rations',
    name: 'Trail Rations',
    categoryLabel: 'Survival',
    outputId: 'trail_rations',
    outputQty: 2,
    skillUsed: 'tailoring',
    minSkill: 0,
    xpGain: 0.45,
    inputs: [
      { templateId: 'roasted_venison', name: 'Roasted Venison', qty: 1 },
      { templateId: 'wild_berries', name: 'Wild Berries', qty: 2 },
    ],
    description: 'Dry and pack salted meat with tart berries into long-lasting rations.',
  },
  {
    id: 'craft_healing_potion',
    name: 'Crimson Vial',
    categoryLabel: 'Alchemy',
    outputId: 'healing_potion',
    outputQty: 1,
    skillUsed: 'magery',
    minSkill: 0,
    xpGain: 0.5,
    inputs: [
      { templateId: 'arcane_herb', name: 'Moonleaf Herb', qty: 2 },
      { templateId: 'wild_berries', name: 'Wild Berries', qty: 1 },
    ],
    description: 'Steep Moonleaf and crushed berries over camp embers into a healing tonic.',
  },
  {
    id: 'craft_mana_potion',
    name: 'Sapphire Draught',
    categoryLabel: 'Alchemy',
    outputId: 'mana_potion',
    outputQty: 1,
    skillUsed: 'magery',
    minSkill: 5,
    xpGain: 0.55,
    inputs: [{ templateId: 'arcane_herb', name: 'Moonleaf Herb', qty: 3 }],
    description: 'Distill concentrated Moonleaf essence to replenish arcane reserves.',
  },
  {
    id: 'craft_taming_treat',
    name: 'Savory Beast Treat',
    categoryLabel: 'Taming Lure',
    outputId: 'taming_treat',
    outputQty: 2,
    skillUsed: 'taming',
    minSkill: 0,
    xpGain: 0.4,
    inputs: [{ templateId: 'wild_berries', name: 'Wild Berries', qty: 2 }],
    description: 'Press sweet trail berries into aromatic bites that calm timid beasts.',
  },
  {
    id: 'craft_silken_snare',
    name: 'Silken Beast Snare',
    categoryLabel: 'Taming Lure',
    outputId: 'silken_snare',
    outputQty: 1,
    skillUsed: 'taming',
    minSkill: 15,
    xpGain: 0.65,
    inputs: [
      { templateId: 'cured_hide', name: 'Cured Hide', qty: 2 },
      { templateId: 'oak_timber', name: 'Oak Timber', qty: 1 },
    ],
    description: 'Braid supple hide cord onto a stave toggle to tame swift predators.',
  },
  {
    id: 'craft_rune_tether',
    name: 'Runed Binding Sigil',
    categoryLabel: 'Taming Lure',
    outputId: 'rune_tether',
    outputQty: 1,
    skillUsed: 'taming',
    minSkill: 30,
    xpGain: 0.85,
    inputs: [
      { templateId: 'yew_timber', name: 'Yew Heartwood', qty: 1 },
      { templateId: 'arcane_herb', name: 'Moonleaf Herb', qty: 2 },
    ],
    description: 'Carve Yew Heartwood and anoint it with Moonleaf to bind fey or shadow beasts.',
  },
  {
    id: 'craft_ember_lure',
    name: 'Ember-Spice Lure',
    categoryLabel: 'Taming Lure',
    outputId: 'ember_lure',
    outputQty: 1,
    skillUsed: 'taming',
    minSkill: 40,
    xpGain: 0.95,
    inputs: [
      { templateId: 'coal', name: 'Forge Coal', qty: 2 },
      { templateId: 'arcane_herb', name: 'Moonleaf Herb', qty: 1 },
    ],
    description: 'Blend smoldering coal dust with fragrant leaf to entice salamanders and drakes.',
  },
  {
    id: 'craft_soul_seal',
    name: 'Sovereign Soul-Seal',
    categoryLabel: 'Taming Lure',
    outputId: 'soul_seal',
    outputQty: 1,
    skillUsed: 'taming',
    minSkill: 55,
    xpGain: 1.25,
    inputs: [
      { templateId: 'mithril_ingot', name: 'Mithril Ingot', qty: 1 },
      { templateId: 'obsidian_shard', name: 'Obsidian Shard', qty: 1 },
      { templateId: 'arcane_herb', name: 'Moonleaf Herb', qty: 1 },
    ],
    description: 'Etch a mithril-obsidian sigil capable of binding apex arcane sovereigns.',
  },
  {
    id: 'craft_bait_grub',
    name: 'Grub & Berry Bait',
    categoryLabel: 'Fishing Bait',
    outputId: 'bait_grub',
    outputQty: 4,
    skillUsed: 'fishing',
    minSkill: 0,
    xpGain: 0.35,
    inputs: [
      { templateId: 'wild_berries', name: 'Wild Berries', qty: 2 },
      { templateId: 'cured_hide', name: 'Cured Hide', qty: 1 },
    ],
    description: 'Mix sweet crushed berries and hide-oil grubs to hasten river and coastal bites.',
  },
  {
    id: 'craft_lure_copper',
    name: 'Copper Spinner Lure',
    categoryLabel: 'Fishing Bait',
    outputId: 'lure_copper',
    outputQty: 3,
    skillUsed: 'blacksmithing',
    minSkill: 10,
    xpGain: 0.65,
    inputs: [
      { templateId: 'copper_ingot', name: 'Copper Ingot', qty: 1 },
      { templateId: 'oak_timber', name: 'Oak Timber', qty: 1 },
    ],
    description: 'Hammer flashing copper spoons onto carved oak floats for Tier II–III fish and sunken finds.',
  },
  {
    id: 'craft_lure_fey',
    name: 'Luminous Fey-Fly',
    categoryLabel: 'Fishing Bait',
    outputId: 'lure_fey',
    outputQty: 3,
    skillUsed: 'magery',
    minSkill: 20,
    xpGain: 0.85,
    inputs: [
      { templateId: 'fey_dust', name: 'Luminous Fey-Pollen', qty: 1 },
      { templateId: 'yew_timber', name: 'Yew Heartwood', qty: 1 },
    ],
    description: 'Bind glowing Moonleaf pollen onto Yew Heartwood to attract Tier III–IV catches and maps.',
  },
  {
    id: 'craft_lure_mithril',
    name: 'Mithril Deep-Jig',
    categoryLabel: 'Fishing Bait',
    outputId: 'lure_mithril',
    outputQty: 3,
    skillUsed: 'blacksmithing',
    minSkill: 45,
    xpGain: 1.15,
    inputs: [
      { templateId: 'mithril_ingot', name: 'Mithril Ingot', qty: 1 },
      { templateId: 'taming_treat', name: 'Savory Beast Treat', qty: 1 },
    ],
    description: 'Forge weighted mithril jigs scented with savory bait for trophy fish, relics, and sea monsters.',
  },
  {
    id: 'craft_seared_fillet',
    name: 'Seared River Fillet',
    categoryLabel: 'Angler Fare',
    outputId: 'seared_fillet',
    outputQty: 2,
    skillUsed: 'fishing',
    minSkill: 0,
    xpGain: 0.45,
    inputs: [
      { templateId: 'fish_trout', name: 'Brook Trout', qty: 1 },
      { templateId: 'wild_berries', name: 'Wild Berries', qty: 1 },
    ],
    description: 'Pan-sear freshly landed trout with tart berries into hearty camp fillets.',
  },
  {
    id: 'craft_harbor_chowder',
    name: 'Spiced Harbor Chowder',
    categoryLabel: 'Angler Fare',
    outputId: 'harbor_chowder',
    outputQty: 2,
    skillUsed: 'fishing',
    minSkill: 25,
    xpGain: 0.75,
    inputs: [
      { templateId: 'fish_pike', name: 'River Pike', qty: 1 },
      { templateId: 'spring_waterskin', name: 'Spring Waterskin', qty: 1 },
      { templateId: 'wild_berries', name: 'Wild Berries', qty: 1 },
    ],
    description: 'Simmer River Pike in spring water and wild herbs for heavy Health, Mana, Food & Water restoration.',
  },
  {
    id: 'craft_fish_oil_treat',
    name: 'Fish-Oil Beast Treats',
    categoryLabel: 'Taming Lure',
    outputId: 'taming_treat',
    outputQty: 3,
    skillUsed: 'taming',
    minSkill: 5,
    xpGain: 0.5,
    inputs: [{ templateId: 'fish_minnow', name: 'Silverwind Minnow', qty: 2 }],
    description: 'Smoke Silverwind Minnows into fragrant jerky treats beloved by wolves, crabs, and drakes.',
  },
  {
    id: 'craft_moonscale_elixir',
    name: 'Moonscale Mana Infusion',
    categoryLabel: 'Alchemy',
    outputId: 'mana_potion',
    outputQty: 2,
    skillUsed: 'alchemy',
    minSkill: 20,
    xpGain: 0.9,
    inputs: [
      { templateId: 'fish_moonbass', name: 'Moonscale Bass', qty: 1 },
      { templateId: 'arcane_herb', name: 'Moonleaf Herb', qty: 1 },
    ],
    description: 'Extract luminous Moonscale essence with Moonleaf into potent Sapphire Draughts.',
  },
  // --- New Alchemy Recipes ---
  {
    id: 'craft_fire_ward',
    name: 'Fire-Ward Draught',
    categoryLabel: 'Alchemy',
    outputId: 'elixir_fire_ward',
    outputQty: 1,
    skillUsed: 'alchemy',
    minSkill: 5,
    xpGain: 0.7,
    inputs: [
      { templateId: 'arcane_herb', name: 'Moonleaf Herb', qty: 2 },
      { templateId: 'coal', name: 'Forge Coal', qty: 1 },
    ],
    description: 'Steep cooling herbs over ember-ash to negate Caldera heatwaves & cut elemental damage.',
  },
  {
    id: 'craft_frost_skin',
    name: 'Frost-Skin Tonic',
    categoryLabel: 'Alchemy',
    outputId: 'elixir_frost_skin',
    outputQty: 1,
    skillUsed: 'alchemy',
    minSkill: 15,
    xpGain: 0.85,
    inputs: [
      { templateId: 'arcane_herb', name: 'Moonleaf Herb', qty: 2 },
      { templateId: 'iron_ore', name: 'Iron Ore', qty: 1 },
    ],
    description: 'Mineral frost suspension resisting blizzards and granting +8 Defense for 3.5m.',
  },
  {
    id: 'craft_stamina_surge',
    name: 'Windstrider Elixir',
    categoryLabel: 'Alchemy',
    outputId: 'elixir_stamina_surge',
    outputQty: 1,
    skillUsed: 'alchemy',
    minSkill: 0,
    xpGain: 0.6,
    inputs: [
      { templateId: 'wild_berries', name: 'Wild Berries', qty: 2 },
      { templateId: 'arcane_herb', name: 'Moonleaf Herb', qty: 1 },
    ],
    description: 'Tart herbal stimulant granting +14% Move Speed & +45% Stamina Regen for 3m.',
  },
  {
    id: 'craft_venom_edge',
    name: 'Venom-Edge Phial',
    categoryLabel: 'Alchemy',
    outputId: 'elixir_venom_edge',
    outputQty: 1,
    skillUsed: 'alchemy',
    minSkill: 25,
    xpGain: 0.95,
    inputs: [
      { templateId: 'spider_venom', name: 'Venomous Fang Sac', qty: 1 },
      { templateId: 'arcane_herb', name: 'Moonleaf Herb', qty: 1 },
    ],
    description: 'Distilled weapon coating adding +22% Weapon/Bow DMG and slowing targets for 3m.',
  },
  {
    id: 'craft_treasure_luck',
    name: 'Gilded Seeker Draught',
    categoryLabel: 'Alchemy',
    outputId: 'elixir_treasure_luck',
    outputQty: 1,
    skillUsed: 'alchemy',
    minSkill: 35,
    xpGain: 1.15,
    inputs: [
      { templateId: 'fey_dust', name: 'Luminous Fey-Pollen', qty: 1 },
      { templateId: 'fish_carp', name: 'Amber Carp', qty: 1 },
    ],
    description: 'Golden seeker brew boosting Fishing tier luck, treasure map & relic odds for 4m.',
  },
  // --- Cooking Recipes ---
  {
    id: 'craft_cooked_steak_herb',
    name: 'Herb-Crusted Venison',
    categoryLabel: 'Cooking',
    outputId: 'cooked_steak_herb',
    outputQty: 2,
    skillUsed: 'cooking',
    minSkill: 0,
    xpGain: 0.65,
    inputs: [
      { templateId: 'roasted_venison', name: 'Roasted Venison', qty: 1 },
      { templateId: 'arcane_herb', name: 'Moonleaf Herb', qty: 1 },
    ],
    description: 'Sear venison with fragrant herbs for 85 Food + 4m +15 Max HP & +12% DMG buff.',
  },
  {
    id: 'craft_cooked_sunfish_fillet',
    name: 'Pan-Seared Sunfish',
    categoryLabel: 'Cooking',
    outputId: 'seared_fillet',
    outputQty: 2,
    skillUsed: 'cooking',
    minSkill: 0,
    xpGain: 0.55,
    inputs: [
      { templateId: 'fish_sunfish', name: 'Spotted Sunfish', qty: 1 },
      { templateId: 'wild_berries', name: 'Wild Berries', qty: 1 },
    ],
    description: 'Crisp camp fillets from Spotted Sunfish and berries.',
  },
  {
    id: 'craft_spiced_moonbass',
    name: 'Spiced Moonbass Platter',
    categoryLabel: 'Cooking',
    outputId: 'spiced_moonbass_plate',
    outputQty: 2,
    skillUsed: 'cooking',
    minSkill: 20,
    xpGain: 0.9,
    inputs: [
      { templateId: 'fish_moonbass', name: 'Moonscale Bass', qty: 1 },
      { templateId: 'arcane_herb', name: 'Moonleaf Herb', qty: 1 },
    ],
    description: 'Poach Moonscale Bass in aromatic leaf for 45 MP + 4m Spell Power & Clarity buff.',
  },
  {
    id: 'craft_angler_crown_chowder',
    name: "Captain's Feast Chowder",
    categoryLabel: 'Cooking',
    outputId: 'angler_crown_chowder',
    outputQty: 2,
    skillUsed: 'cooking',
    minSkill: 45,
    xpGain: 1.35,
    inputs: [
      { templateId: 'fish_sturgeon', name: 'Gilded Leviathan Sturgeon', qty: 1 },
      { templateId: 'spring_waterskin', name: 'Spring Waterskin', qty: 1 },
      { templateId: 'arcane_herb', name: 'Moonleaf Herb', qty: 1 },
    ],
    description: 'Trophy sturgeon feast granting full Food/Water, +25 lb Carry Cap, +10% All DMG & Storm Ward for 5m.',
  },
  // --- Archery Ammo ---
  {
    id: 'craft_copper_arrows',
    name: 'Copper-Tipped Arrows',
    categoryLabel: 'Archery',
    outputId: 'copper_arrow',
    outputQty: 15,
    skillUsed: 'archery',
    minSkill: 0,
    xpGain: 0.5,
    inputs: [
      { templateId: 'oak_timber', name: 'Oak Timber', qty: 1 },
      { templateId: 'copper_ingot', name: 'Copper Ingot', qty: 1 },
    ],
    description: 'Fletch 15 copper-tipped hunting arrows (+4 Bow DMG).',
  },
  {
    id: 'craft_iron_arrows',
    name: 'Bodkin Iron Arrows',
    categoryLabel: 'Archery',
    outputId: 'iron_arrow',
    outputQty: 15,
    skillUsed: 'archery',
    minSkill: 20,
    xpGain: 0.8,
    inputs: [
      { templateId: 'oak_timber', name: 'Oak Timber', qty: 1 },
      { templateId: 'iron_ingot', name: 'Iron Ingot', qty: 1 },
    ],
    description: 'Fletch 15 armor-piercing iron bodkins (+8 Bow DMG).',
  },
  {
    id: 'craft_mithril_arrows',
    name: 'Mithril Broadheads',
    categoryLabel: 'Archery',
    outputId: 'mithril_arrow',
    outputQty: 15,
    skillUsed: 'archery',
    minSkill: 50,
    xpGain: 1.2,
    inputs: [
      { templateId: 'yew_timber', name: 'Yew Heartwood', qty: 1 },
      { templateId: 'mithril_ingot', name: 'Mithril Ingot', qty: 1 },
    ],
    description: 'Fletch 15 razor-winged mithril arrows (+14 Bow DMG & +5% Ranged Crit).',
  },
  // --- Tinkering, Runecraft & Saddlebags ---
  {
    id: 'craft_lockpicks',
    name: 'Tempered Lockpicks',
    categoryLabel: 'Tinkering',
    outputId: 'lockpick',
    outputQty: 4,
    skillUsed: 'tinkering',
    minSkill: 0,
    xpGain: 0.55,
    inputs: [{ templateId: 'iron_ingot', name: 'Iron Ingot', qty: 1 }],
    description: 'File 4 spring-steel lockpicks for opening locked dungeon & frontier chests.',
  },
  {
    id: 'craft_repair_kit',
    name: 'Whetstone Repair Kit',
    categoryLabel: 'Tinkering',
    outputId: 'repair_kit',
    outputQty: 2,
    skillUsed: 'tinkering',
    minSkill: 0,
    xpGain: 0.65,
    inputs: [
      { templateId: 'copper_ingot', name: 'Copper Ingot', qty: 1 },
      { templateId: 'cured_hide', name: 'Cured Hide', qty: 1 },
    ],
    description: 'Assemble 2 travel repair kits that restore +45 Durability to equipped or Worn gear.',
  },
  {
    id: 'craft_lantern_oil',
    name: 'Sun-Glow Lantern Oil',
    categoryLabel: 'Tinkering',
    outputId: 'lantern_oil',
    outputQty: 2,
    skillUsed: 'tinkering',
    minSkill: 10,
    xpGain: 0.65,
    inputs: [
      { templateId: 'fish_minnow', name: 'Silverwind Minnow', qty: 1 },
      { templateId: 'coal', name: 'Forge Coal', qty: 1 },
    ],
    description: 'Render clear fish-oil fuel for bright night vision and +12% nocturnal Crit.',
  },
  {
    id: 'craft_saddlebag',
    name: 'Reinforced Saddlebags',
    categoryLabel: 'Tinkering',
    outputId: 'leather_saddlebag',
    outputQty: 1,
    skillUsed: 'tinkering',
    minSkill: 15,
    xpGain: 1.0,
    inputs: [
      { templateId: 'cured_hide', name: 'Cured Hide', qty: 4 },
      { templateId: 'iron_ingot', name: 'Iron Ingot', qty: 1 },
    ],
    description: 'Use from Pack to permanently raise Carry Weight capacity (+18 lb per tier, up to +54 lb).',
  },
  {
    id: 'craft_runestone',
    name: 'Carved Runestone',
    categoryLabel: 'Runecraft',
    outputId: 'blank_runestone',
    outputQty: 2,
    skillUsed: 'runecraft',
    minSkill: 0,
    xpGain: 0.8,
    inputs: [
      { templateId: 'fey_dust', name: 'Luminous Fey-Pollen', qty: 1 },
      { templateId: 'iron_ore', name: 'Iron Ore', qty: 1 },
    ],
    description: 'Channel Fey-Pollen into dressed ironstone for permanent Runecraft weapon & armor etching.',
  },
  {
    id: 'craft_waystone_charge',
    name: 'Waystone Aether-Charge',
    categoryLabel: 'Runecraft',
    outputId: 'waystone_charge',
    outputQty: 2,
    skillUsed: 'runecraft',
    minSkill: 0,
    xpGain: 0.65,
    inputs: [
      { templateId: 'arcane_herb', name: 'Moonleaf Herb', qty: 1 },
      { templateId: 'copper_ore', name: 'Copper Ore', qty: 1 },
    ],
    description: 'Condense Moonleaf essence into copper ley-sparks. Consumed 1 per fast-travel jump between Attuned Waystones.',
  },
  {
    id: 'craft_campfire_kit',
    name: 'Frontier Campfire & Bedroll Kit',
    categoryLabel: 'Survival',
    outputId: 'campfire_kit',
    outputQty: 1,
    skillUsed: 'tailoring',
    minSkill: 0,
    xpGain: 0.6,
    inputs: [
      { templateId: 'oak_timber', name: 'Oak Timber', qty: 2 },
      { templateId: 'cured_hide', name: 'Cured Hide', qty: 1 },
    ],
    description: 'Bundle seasoned kindling and a hide bedroll. Deploy outdoors for a 3m campfire (smelting, cooking, warmth & rest).',
  },
  // --- Regional Signature Dishes & Brews ---
  {
    id: 'craft_valenford_pie',
    name: 'Valenford Golden Hearth-Pie',
    categoryLabel: 'Regional Fare',
    outputId: 'valenford_hearth_pie',
    outputQty: 2,
    skillUsed: 'cooking',
    minSkill: 5,
    xpGain: 0.75,
    inputs: [
      { templateId: 'hearth_bread', name: 'Hearth Bread', qty: 1 },
      { templateId: 'roasted_venison', name: 'Roasted Venison', qty: 1 },
    ],
    description: 'Valenford tavern favorite granting +42 HP, 75 Food, 22 Rest & 8m Hearth-Feast (+15 HP, +12% DMG).',
  },
  {
    id: 'craft_elderwood_stew',
    name: 'Elderwood Moon-Herb Stew',
    categoryLabel: 'Regional Fare',
    outputId: 'elderwood_venison_stew',
    outputQty: 2,
    skillUsed: 'cooking',
    minSkill: 10,
    xpGain: 0.8,
    inputs: [
      { templateId: 'roasted_venison', name: 'Roasted Venison', qty: 1 },
      { templateId: 'arcane_herb', name: 'Moonleaf Herb', qty: 1 },
      { templateId: 'wild_berries', name: 'Wild Berries', qty: 1 },
    ],
    description: 'Whispering Woods ranger stew granting +38 HP, +30 Stam, 70 Food & 8m Sylvan Stride (+14% Speed, +45% Stam Regen).',
  },
  {
    id: 'craft_ironcrag_stout',
    name: 'Ironcrag Malt & Stone-Ale',
    categoryLabel: 'Regional Fare',
    outputId: 'ironcrag_miner_stout',
    outputQty: 2,
    skillUsed: 'cooking',
    minSkill: 15,
    xpGain: 0.85,
    inputs: [
      { templateId: 'spring_waterskin', name: 'Spring Waterskin', qty: 1 },
      { templateId: 'hearth_bread', name: 'Hearth Bread', qty: 1 },
      { templateId: 'wild_berries', name: 'Wild Berries', qty: 1 },
    ],
    description: 'Highland miner stout granting +30 HP, 65 Water & 8m Highland Grit (+8 Defense & Blizzard Immunity).',
  },
  {
    id: 'craft_sunlit_bisque',
    name: 'Sunlit Harbor Saffron Bisque',
    categoryLabel: 'Regional Fare',
    outputId: 'sunlit_saffron_bisque',
    outputQty: 2,
    skillUsed: 'cooking',
    minSkill: 20,
    xpGain: 0.9,
    inputs: [
      { templateId: 'fish_snapper', name: 'Coastal Snapper', qty: 1 },
      { templateId: 'spring_waterskin', name: 'Spring Waterskin', qty: 1 },
      { templateId: 'arcane_herb', name: 'Moonleaf Herb', qty: 1 },
    ],
    description: "Sunlit Harbor delicacy granting +36 HP, +32 MP, 65 Food & 8m Mariner's Fortune (+35% Fishing & Treasure Luck).",
  },
  {
    id: 'craft_caldera_chili',
    name: 'Caldera Cinder-Pepper Roast',
    categoryLabel: 'Regional Fare',
    outputId: 'caldera_cinder_chili',
    outputQty: 2,
    skillUsed: 'cooking',
    minSkill: 30,
    xpGain: 1.05,
    inputs: [
      { templateId: 'roasted_venison', name: 'Roasted Venison', qty: 1 },
      { templateId: 'fish_cinderloach', name: 'Cinder-Fin Loach', qty: 1 },
    ],
    description: 'Volcanic outpost roast granting +46 HP, 75 Food & 8m Basalt Ward (Heatwave Immunity & -35% Fire DMG).',
  },
  {
    id: 'craft_ruins_nectar',
    name: 'Sanctum Astral Nectar',
    categoryLabel: 'Regional Fare',
    outputId: 'ruins_astral_nectar',
    outputQty: 2,
    skillUsed: 'alchemy',
    minSkill: 30,
    xpGain: 1.1,
    inputs: [
      { templateId: 'fey_dust', name: 'Luminous Fey-Pollen', qty: 1 },
      { templateId: 'spring_waterskin', name: 'Spring Waterskin', qty: 1 },
      { templateId: 'arcane_herb', name: 'Moonleaf Herb', qty: 1 },
    ],
    description: 'Luminous archivist draught granting +55 MP, 65 Water & 8m Astral Clarity (+20% Spell DMG & +50% MP Regen).',
  },
];

export const RUMOR_ENTRIES: RumorEntry[] = [
  {
    id: 'valenford_halls',
    title: 'The Four Guildhalls of Valenford',
    category: 'Realm Lore',
    region: 'valenford',
    sourceHint: 'Ask Herald Rowan in Valenford Square',
    text: 'Around Valenford Capital Plaza stand four stone halls: the Guild Smithy (NW, Master Torin & Master Anvil), Town Hall & Armory (NE, Mayor Aldric), Sanctuary of Light (SW, Healer Elara), and Mira’s Apothecary (SE, Alchemist Mira). Captain Lyra keeps watch by the North Gate.',
  },
  {
    id: 'frontier_highways',
    title: 'Highways Across the Six Realms',
    category: 'Realm Lore',
    region: 'all',
    sourceHint: 'Ask Herald Rowan in Valenford Square',
    text: 'Valenford’s three gates lead to the Whispering Woods (North), Ironcrag Foothills (East), and Sunlit Coast (South). Beyond them, Ironcrag North or the Woods NE trail climb into Ashen Caldera, while Ironcrag South or Coast East descend into the Haunted Ruins.',
  },
  {
    id: 'ironcrag_vane_pact',
    title: 'Chief Vane’s Iron Stockade Deal',
    category: 'Quest Lead',
    region: 'ironcrag',
    questId: 'fractured_anvil',
    sourceHint: 'Ask Master Torin, Herald Rowan, or Chief Vane',
    text: 'Bandit Chief Vane holds the walled stockade northeast of Ironcrag Crossroads (285, 136). Instead of slaying his raiders for the Dwarven Ember-Coal, travelers carrying 3 Iron Ingots can strike a lucrative pact with Vane—though Valenford’s smithing prices will climb.',
  },
  {
    id: 'woods_shrine_choice',
    title: 'Two Fates of the Grove Shrine',
    category: 'Quest Lead',
    region: 'woods',
    questId: 'whispering_blight',
    sourceHint: 'Ask Captain Lyra or Wandering Healer Galen',
    text: 'At the far northern clearing of Whispering Woods (190, 52) stands the Ancient Grove Shrine. Channeling Magery (15+) purifies it for Ranger Yew Heartwood; cleaving it instead yields Blighted Heartwood and an Obsidian Shard.',
  },
  {
    id: 'mira_ledger_interest',
    title: 'Mira’s Quiet Offer for the Ledger',
    category: 'Quest Lead',
    region: 'valenford',
    questId: 'mayors_ledger',
    sourceHint: 'Ask Alchemist Mira or Herald Rowan',
    text: 'Alchemist Mira in SE Valenford secretly pays 320 gold, healing tonics, and permanent potion discounts if Mayor Aldric’s Sealed Tax Ledger is brought to her instead of Town Hall.',
  },
  {
    id: 'lich_citadel_ledger',
    title: 'The Lich Lord’s Sealed Vault',
    category: 'Quest Lead',
    region: 'ruins',
    questId: 'mayors_ledger',
    sourceHint: 'Ask Mayor Aldric, Herald Rowan, or Healer Soren',
    text: 'Malakor the Lich Lord commands Risen Knights inside the walled Haunted Citadel at the center of the Haunted Ruins (190, 190). Defeating Malakor drops the Sealed Tax Ledger and opens access to the Lich Lord Treasury inside the keep.',
  },
  {
    id: 'smugglers_cove_stash',
    title: 'Smuggler’s Cove & Pier Lockbox',
    category: 'Secret & Loot',
    region: 'coast',
    sourceHint: 'Ask Mariner Corin at Sunlit Harbor or Healer Bram',
    text: 'Follow the sandy western shore from Sunlit Harbor to Smuggler’s Cove (42, 252) to find a guarded Smuggler’s Strongbox. Another Mariner Lockbox sits at the far southern end of the wooden Harbor Pier (190, 324).',
  },
  {
    id: 'caldera_volcanic_anvil',
    title: 'Borin’s Volcanic Anvil & Mithril Spires',
    category: 'Trade & Craft',
    region: 'caldera',
    sourceHint: 'Ask Hermit Smith Borin, Master Torin, or Healer Lyssa',
    text: 'Deep in the Ashen Caldera (190, 182), Hermit Smith Borin tends an outpost forge surrounded by Mithril Veins and Obsidian Spires. High Mining and Blacksmithing let artisans turn those ores into Masterwork end-game gear.',
  },
  {
    id: 'taming_lures_secrets',
    title: 'Lures, Weakening & Multi-Skill Taming',
    category: 'Trade & Craft',
    region: 'valenford',
    sourceHint: 'Ask Alchemist Mira, Captain Lyra, Trapper Yara, or Mariner Corin',
    text: 'Any non-human creature can be tamed with [T]. Rare beasts need special lures—Taming Treats, Silken Snares, Rune Tethers, Ember Lures, or Soul Seals—crafted anywhere via Field Craft [B] or bought from Mira, Corin, Yara, and Vesper.',
  },
  {
    id: 'resurrection_corpse_rules',
    title: 'Spirit Form, Waystones & Corpse Recovery',
    category: 'Realm Lore',
    region: 'all',
    sourceHint: 'Ask Healer Elara or any Frontier Healer',
    text: 'Fallen adventurers enter Spirit Form and drop their pack gold and unequipped items at a red Corpse marker. Touch any glowing Waystone Shrine, speak to any Healer, or return to Valenford to revive—then reclaim your corpse safely.',
  },
  {
    id: 'reputation_fame_ways',
    title: 'Alignment, Reputation & Fame Tiers',
    category: 'Realm Lore',
    region: 'all',
    sourceHint: 'Ask Herald Rowan, Mayor Aldric, or Chief Vane',
    text: 'Every NPC and creature is attackable. Slaying good townsfolk or spirit fauna lowers Reputation; neutral wildlife leaves it unchanged; defeating raiders and monsters raises honor. Quests, kills, and forging grow Fame from Utterly Unknown to Known Throughout All the Lands.',
  },
  {
    id: 'survival_brook_rest',
    title: 'Living Off the Land & Well-Kept Bonus',
    category: 'Trade & Craft',
    region: 'valenford',
    sourceHint: 'Ask Herald Rowan, Trapper Yara, or Wandering Healer Talia',
    text: 'Press [F] or [4] near any brook, river, or freshwater spring in any realm to drink free water (north Silverwind River on the Coast is fresh too). Press [B] anywhere for Field Craft—tailoring, potions, lures, and campfire smelting—and visit outdoor anvils and frontier peddlers across the wilds.',
  },
  {
    id: 'old_forge_accord',
    title: 'The Accord of the First Anvil',
    category: 'Realm Lore',
    region: 'valenford',
    sourceHint: 'Ask Chronicler Orin inside Valenford Town Hall',
    text: 'Long before Chief Vane or Malakor’s fall, dwarven smiths of Ironcrag, grove wardens, and Silverwind arcanists swore the Accord over Torin’s ancestor-anvil—binding valley trade with Dwarven Ember-Coal, seasoned yew, and coastal salt-silver.',
  },
  {
    id: 'timberwatch_hollowroot',
    title: 'Timberwatch & the Hollowroot Beast',
    category: 'Secret & Loot',
    region: 'woods',
    sourceHint: 'Ask Watch-Scout Kaelen in Timberwatch Tower or Captain Lyra',
    text: 'Watch-Scout Kaelen holds Timberwatch Ranger Tower (296, 108) on the eastern woods ridge. His scouts warn that dark sap has driven a hulking Alpha into Hollowroot Warren (96, 128)—and speak of unmapped glades tucked northwest.',
  },
  {
    id: 'tidewatch_lighthouse_notes',
    title: 'Tidewatch Signals & Sunken Sea-Cavern',
    category: 'Secret & Loot',
    region: 'coast',
    sourceHint: 'Ask Tide-Watch Mirella in Cliffside Tidewatch Tower',
    text: 'From Cliffside Tidewatch Tower (292, 166), Mirella logs smugglers’ lantern signals west along Smuggler’s Cove and beneath Sunken Sea-Cavern (64, 212). Old mariners whisper of a tide-carved cave hidden somewhere along the southern cliffs.',
  },
  {
    id: 'veyra_malakor_notes',
    title: 'Veyra’s Notes on Malakor’s Fall',
    category: 'Realm Lore',
    region: 'ruins',
    sourceHint: 'Ask Scholar Veyra or Chronicler Orin',
    text: 'Before Malakor claimed the Pale Crown, he was Valenford’s own High Arcanist. Scholar Veyra remains barricaded inside the Sealed Scriptorium (92, 282), trading alchemical supplies and piecing together the Pale Crown Catacombs (264, 112).',
  },
];

export const STARTER_RUMOR_IDS: string[] = [];

export const OPENING_VALENFORD_INTRO = {
  heading: 'The Hearth Fires of Valenford Grow Cold',
  paragraphs: [
    'For three generations, the old guild accords kept Valenford’s crossroads alive—highland ore feeding town hearths, northern timber bracing harbor hulls, and ancient stones standing quiet watch at the edges of the valley.',
    'Now winter threatens and every outer road carries uneasy murmurs. Caravan wagons stall along the eastern crags, strange rot stains the northern groves, and old curses stir beyond the southern cliffs.',
    'Your ledger opens blank upon the flagstones of Valenford Square. Seek out the guildhalls, speak with townsfolk and watchers, and uncover the truth of these realms firsthand.',
  ],
};

export const WORLD_CHRONICLE_ENTRIES: StoryChronicleEntry[] = [
  {
    id: 'chronicle_accord',
    chapter: 'Chapter I',
    title: 'The Accord of the First Anvil',
    era: 'Founding Era · 118 Years Past',
    region: 'valenford',
    excerpt: 'How four guilds and three highland clans bound the valley in iron, yew, and warded stone.',
    paragraphs: [
      'When the first settlers raised Valenford’s square beside Silverwind Brook, winter raids and caldera tremors threatened to scatter every steading. It was Master Torin’s forebear who dragged an ironstone block from the eastern crags and struck the First Anvil.',
      'Over that anvil, highland dwarven miners pledged shipments of blue-burning Ember-Coal, woodland rangers vowed to shelter the timber roads, and Silverwind arcanists etched protective runes into the four guildhall lintels. Valenford became a crossroads where steel, herbcraft, and free trade answered to no distant emperor.',
    ],
  },
  {
    id: 'chronicle_caldera',
    chapter: 'Chapter II',
    title: 'The Sundering of Ashen Caldera',
    era: 'The Ember Years · 42 Years Past',
    region: 'caldera',
    excerpt: 'Volcanic fire swallowed the northern deep-mines—and forged Borin’s solitary vigil.',
    paragraphs: [
      'Greed drove the old guild miners too deep beneath the northern peaks. One autumn night, a shaft pierced a chamber of living magma; ash choked the sky for seven days, waking stone golems and driving ember-scaled drakes from the fissures.',
      'The upper passes were sealed, save for one stubborn smith. Borin, once Torin’s own mentor, refused to abandon the volcanic vents where mithril and obsidian still ran hot enough to shape legendary blades.',
    ],
  },
  {
    id: 'chronicle_malakor',
    chapter: 'Chapter III',
    title: 'Malakor and the Pale Crown',
    era: 'The Fracture · 14 Years Past',
    region: 'ruins',
    excerpt: 'Valenford’s foremost mage sought an edge against death—and left the southern citadel in bone and shadow.',
    paragraphs: [
      'Arch-Arcanist Malakor once sat beside Mayor Aldric’s father on the civic council. Fearing the valley’s wards were fading, he descended into the Pale Crown Catacombs seeking pre-Accord sorcery that could preserve life indefinitely.',
      'Instead, the Pale Crown hollowed his humanity. When his apprentices tried to seal the scriptorium above him, Malakor’s risen knights overran the southern citadel—turning a thriving garrison town into the Haunted Ruins. Only Scholar Veyra still lingers inside the barricaded Scriptorium to record what remains.',
    ],
  },
  {
    id: 'chronicle_blight',
    chapter: 'Chapter IV',
    title: 'Shadows Over Whispering Woods',
    era: 'Recent Months',
    region: 'woods',
    excerpt: 'Corrupted aether seeping north twists the Ancient Grove Shrine and maddens the pack.',
    paragraphs: [
      'Within the last season, rangers along Whispering Brook noticed dark sap weeping from oak bark and wolves howling through midday sun. The root-lines connecting the valley’s old waystones appear to carry foul residue from the Ruins straight up toward the Ancient Grove Shrine.',
      'Captain Lyra holds Valenford’s North Gate to keep stray beasts off the square, while Watch-Scout Kaelen mans Timberwatch Tower alone—watching both the blighted hollow and the mountain smugglers’ pass.',
    ],
  },
  {
    id: 'chronicle_ironcrag',
    chapter: 'Chapter V',
    title: 'Chief Vane’s Highland Toll',
    era: 'This Turn of the Season',
    region: 'ironcrag',
    excerpt: 'An ambitious quartermaster turns desperate miners into a rival power along the eastern pass.',
    paragraphs: [
      'When Mayor Aldric raised tariffs to cover missing revenue and castle guards marched south without returning, quartermaster Vane broke away with half the eastern wagon escort. From a timber stockade in Ironcrag Foothills, he now holds Torin’s Dwarven Ember-Coal hostage.',
      'To Valenford’s smiths, Vane is a highwayman starving the forge. To prospectors struggling in the crags, he is a pragmatist offering coin and obsidian to anyone sharp enough to deal.',
    ],
  },
  {
    id: 'chronicle_crossroads',
    chapter: 'Chapter VI',
    title: 'Strangers at the Square',
    era: 'Today · Day 1',
    region: 'all',
    excerpt: 'Every guild looks to uncommitted hands as three crises converge at once.',
    paragraphs: [
      'Torin needs ember-coal before his quench troughs go dry. Lyra needs eyes on the northern shrine before winter closes the trails. Aldric—and quietly, Alchemist Mira—both watch the southeastern road for word of a vanished courier carrying Valenford’s Sealed Tax Ledger.',
      'Whether you uphold the old guilds, broker your own fortune with frontier outlaws, chart every hidden sanctum across the six realms, or master spells and beasts alike, your ledger begins empty in Valenford square.',
    ],
  },
];

export function getOriginStoryBlurb(appearance: CharacterAppearance): OriginStoryBlurb {
  const charName = appearance.name?.trim() || 'Traveler';
  const origin = normalizeOriginToCurrent(appearance.origin);
  if (origin === 'Warrior') {
    return {
      origin: 'Warrior',
      hookTitle: 'Sellsword of the Open Road',
      arrivalReason: `You rode into Valenford at dawn with tempered iron and hard-won grit—drawn by whispers of stalled caravans, bold outlaws on highland trails, and work waiting for steady steel.`,
      summary: 'Trained for shield-wall skirmishes, highway raids, and close-quarters endurance.',
      firstLead: 'Step out into Valenford Square to hear what trouble presses the town.',
    };
  }
  if (origin === 'Caster') {
    return {
      origin: 'Caster',
      hookTitle: 'Initiate of Shifting Aether',
      arrivalReason: `Arcane tremors along Silverwind Brook drew you down the valley road. Rumor speaks of fraying old wards beyond the frontier—and rare Moonleaf and forgotten spellcraft awaiting diligent study.`,
      summary: 'Adept in early spellcraft, mana recovery, and reading shifting aether across the valley.',
      firstLead: 'Explore the square and beyond to uncover arcane lore and rare reagents.',
    };
  }
  if (origin === 'Crafter') {
    return {
      origin: 'Crafter',
      hookTitle: 'Journeyman of the Guild Hammer',
      arrivalReason: `Word of cold hearths and scarce metal brought your pack tools to Valenford plaza. With mountain passes unsettled and frontier anvils waiting, skilled hands can forge a name across the valley.`,
      summary: 'Proven hands at mining veins, smelting bars, tailoring hide, and tempering field gear.',
      firstLead: 'Seek out local hearths and frontier veins to put your hammer and needle to work.',
    };
  }
  if (origin === 'Merchant') {
    return {
      origin: 'Merchant',
      hookTitle: 'Factor of the Valley Charter',
      arrivalReason: `Where scarcity rattles town councils, sharp traders find fortune. Carrying a healthy purse and keen Mercantile instincts, you entered Valenford as shifting shortages began reshaping every counter.`,
      summary: 'Sharp-eyed broker able to bend market swings, sway tough bargains, and bond beasts of burden.',
      firstLead: 'Survey the town’s stalls and listen closely before choosing where to invest your coin.',
    };
  }
  const skillNames = (appearance.customSkills ?? ['swordsmanship', 'taming'])
    .map((id) => getSkillDisplayName(id))
    .join(' & ');
  return {
    origin: 'Custom',
    hookTitle: `Drifter of ${skillNames}`,
    arrivalReason: `${charName} arrived at Valenford’s flagstones beholden to no single guild—carrying hard-won instincts in ${skillNames} and an open road stretching toward every frontier gate.`,
    summary: `Self-forged wanderer blending ${skillNames} to carve an independent path.`,
    firstLead: 'Take your bearings in Valenford Square and chart your own path.',
  };
}

export const QUEST_LOCATION_HINTS: Record<
  string,
  { patronLocation: string; destinationHint: string; relatedRumors: string[] }
> = {
  fractured_anvil: {
    patronLocation: 'Valenford Guild Smithy — NW Capital Plaza (181, 183)',
    destinationHint:
      'Exit Valenford via the East Gate to Ironcrag Foothills. Raiders patrol the roads and Stockade (285, 136).',
    relatedRumors: ['ironcrag_vane_pact', 'caldera_volcanic_anvil'],
  },
  whispering_blight: {
    patronLocation: 'Valenford North Gate — Outdoors (189, 176)',
    destinationHint:
      'Travel north from Valenford into Whispering Woods, cross the Brook Bridge, and head straight north to the Ancient Shrine (190, 52).',
    relatedRumors: ['woods_shrine_choice', 'timberwatch_hollowroot'],
  },
  mayors_ledger: {
    patronLocation: 'Valenford Town Hall & Armory — NE Capital Plaza (199, 183)',
    destinationHint:
      'Reach Haunted Ruins (South from Ironcrag or East from Sunlit Coast) and breach Malakor’s Citadel (190, 190).',
    relatedRumors: ['lich_citadel_ledger', 'mira_ledger_interest', 'veyra_malakor_notes'],
  },
};

export const NPC_DIRECTORY: NpcDirectoryEntry[] = [
  {
    id: 'npc_crier',
    name: 'Herald Rowan',
    role: 'Town Herald',
    zoneId: 'valenford',
    location: 'Valenford Capital Plaza',
    services: ['Rumors', 'Realm Directions', 'Field Advice'],
    notes: 'Stands beside the central plaza brazier; shares city layout, highway routes, and rumors around town.',
  },
  {
    id: 'npc_torin',
    name: 'Master Torin',
    role: 'Guild Blacksmith',
    zoneId: 'valenford',
    location: 'Valenford Guild Smithy (NW Plaza)',
    services: ['Forge Anvil', 'Smith Supply Market', 'Contract'],
    questTitle: 'The Fractured Anvil',
    notes: 'Sells basic ores, ingots, timber, rations, and taming treats; houses the Guild Master Anvil.',
  },
  {
    id: 'npc_aldric',
    name: 'Mayor Aldric',
    role: 'Town Mayor',
    zoneId: 'valenford',
    location: 'Valenford Town Hall & Armory (NE Plaza)',
    services: ['Armory & Provisions Market', 'Contract'],
    questTitle: "The Mayor's Missing Ledger",
    notes: 'Sells armor pieces, steel/yew materials, bandages, snares, and ember lures.',
  },
  {
    id: 'npc_orin_archivist',
    name: 'Chronicler Orin',
    role: 'Guild Archivist',
    zoneId: 'valenford',
    location: 'Valenford Town Hall & Armory (NE Plaza)',
    services: ['Valley History', 'Cartography Tips', 'Rumors'],
    notes: 'Tends Town Hall’s archive shelves and records valley history and frontier scout reports.',
  },
  {
    id: 'npc_mira',
    name: 'Alchemist Mira',
    role: 'Master Alchemist',
    zoneId: 'valenford',
    location: "Mira's Apothecary (SE Plaza)",
    services: ['Apothecary & Lures Market', 'Spell Counsel'],
    notes: 'Sells potions, jewelry, grimoires, and rare taming lures (Rune Tether, Ember Lure, Soul Seal).',
  },
  {
    id: 'npc_healer_town',
    name: 'Healer Elara',
    role: 'Sanctuary Healer',
    zoneId: 'valenford',
    location: 'Sanctuary of Light (SW Plaza)',
    services: ['Free Healing', 'Resurrection', 'Sanctuary Font'],
    notes: 'Automatically mends wounds nearby and revives fallen spirits inside the Sanctuary.',
  },
  {
    id: 'npc_lyra',
    name: 'Captain Lyra',
    role: 'Ranger Captain',
    zoneId: 'valenford',
    location: 'Valenford North Gate',
    services: ['Contract', 'Woodland & Taming Advice'],
    questTitle: 'Shadows in Whispering Woods',
    notes: 'Guards the North Road leading into Whispering Woods and tracks woodland activity.',
  },
  {
    id: 'npc_yara_woods',
    name: 'Trapper Yara',
    role: 'Frontier Outfitter',
    zoneId: 'woods',
    location: 'Whispering Woods Brook Camp',
    services: ['Armory & Provisions Market', 'Woodland Survival Tips'],
    notes: 'Camps beside Whispering Brook; trades pelts, timber, snares, rations, waterskins, and leather gear.',
  },
  {
    id: 'npc_kaelen_woods',
    name: 'Watch-Scout Kaelen',
    role: 'Tower Ranger',
    zoneId: 'woods',
    location: 'Timberwatch Ranger Tower (NE Woods)',
    services: ['Frontier Intel', 'Woodland Lore', 'Rumors'],
    notes: 'Watches the northern forest trails and eastern mountain passes from Timberwatch Tower.',
  },
  {
    id: 'npc_vane',
    name: 'Chief Vane',
    role: 'Bandit Chief',
    zoneId: 'ironcrag',
    location: 'Ironcrag Bandit Stockade',
    services: ['Outlaw Parley', 'Highland Rumors'],
    notes: 'Ex-guild quartermaster holding a fortified highland stockade in Ironcrag Foothills.',
  },
  {
    id: 'npc_durn_ironcrag',
    name: 'Prospector Durn',
    role: 'Highland Peddler',
    zoneId: 'ironcrag',
    location: 'Ironcrag Crossroads Camp',
    services: ['Smith Supply Market', 'Outdoor Anvil Nearby', 'Mining Tips'],
    notes: 'Trades ores, ingots, coal, rations, and taming treats beside the open-air Highland Camp Anvil.',
  },
  {
    id: 'npc_corin',
    name: 'Mariner Corin',
    role: 'Harbor Merchant',
    zoneId: 'coast',
    location: 'Sunlit Harbor Chandlery (South Pier)',
    services: ['Armory & Supply Market', 'Harbor Rumors'],
    notes: 'Stocks frontier armor, rations, waterskins, snares, and taming lures along the harbor.',
  },
  {
    id: 'npc_mirella_coast',
    name: 'Tide-Watch Mirella',
    role: 'Lighthouse Keeper',
    zoneId: 'coast',
    location: 'Cliffside Tidewatch Tower (East Coast)',
    services: ['Coastal Charts', 'Smuggler Signals', 'Rumors'],
    notes: 'Keeps the eastern cliff beacon watching coastal coves, reefs, and approaches to the east.',
  },
  {
    id: 'npc_borin',
    name: 'Hermit Smith Borin',
    role: 'Master Hermit Smith',
    zoneId: 'caldera',
    location: 'Caldera Forge Outpost',
    services: ['Outpost Anvil', 'Smith Supply Market', 'High-Tier Lore'],
    notes: 'Maintains a volcanic anvil steps away from rich Mithril Veins and Obsidian Spires; once taught Master Torin.',
  },
  {
    id: 'npc_vesper_ruins',
    name: 'Relic Peddler Vesper',
    role: 'Wandering Apothecary',
    zoneId: 'ruins',
    location: 'Ruins North Watchfire',
    services: ['Apothecary & Lures Market', 'Outdoor Anvil Nearby'],
    notes: 'Camps near the northern ruins spring; sells potions, bandages, jewelry, and high-tier taming lures.',
  },
  {
    id: 'npc_veyra_ruins',
    name: 'Scholar Veyra',
    role: 'Arcane Chronicler',
    zoneId: 'ruins',
    location: "Scholar's Sealed Scriptorium (SW Ruins)",
    services: ['Apothecary & Grimoire Market', 'Arcane Lore', 'Magery Counsel'],
    notes: 'Barricaded inside the ruins archive studying Malakor’s notebooks and high-tier reagent spellcraft.',
  },
  {
    id: 'healers_frontier',
    name: 'Order of Light Healers',
    role: 'Wandering Healers',
    zoneId: 'valenford',
    location: 'Patrolling main roads across the realms',
    services: ['Free Healing Aura', 'Resurrection'],
    notes: 'Wandering healers mend wounds for free and restore fallen spirits along realm highways.',
  },
];

export const REALM_LORE_ENTRIES: RealmLoreEntry[] = [
  {
    id: 'valenford',
    name: 'Town of Valenford',
    danger: 'Sanctuary · Heart of the Accord',
    routes: ['North Gate → Whispering Woods', 'East Gate → Ironcrag Foothills', 'South Gate → Sunlit Coast'],
    resources: ['Oak Trees', 'Copper Veins', 'Moonleaf Patches', 'Silverwind Brook'],
    sites: [],
    description:
      'Founded over a century ago around the First Anvil, Valenford’s walled square still anchors valley trade—though dwindling shipments and frontier rumors keep the guilds on edge.',
  },
  {
    id: 'woods',
    name: 'Whispering Woods',
    danger: 'Tier I · Woodland Frontier',
    routes: ['South → Valenford', 'East → Ironcrag Foothills', 'Northeast Pass → Ashen Caldera'],
    resources: ['Oak & Yew Trees', 'Moonleaf Herbs', 'Whispering Brook'],
    sites: [],
    description:
      'Old-growth woodland along Whispering Brook where rangers keep watch from Timberwatch Tower while strange blight seeps through the deeper thickets.',
  },
  {
    id: 'ironcrag',
    name: 'Ironcrag Foothills',
    danger: 'Tier II · Highland Mines',
    routes: ['West → Valenford', 'Northwest → Whispering Woods', 'North → Ashen Caldera', 'South → Haunted Ruins'],
    resources: ['Copper, Iron & Mithril Veins', 'Crossroads & Ridge Springs'],
    sites: [],
    description:
      'Craggy mineral ridge that once fed every forge in the Accord. Outlaw tolls and stone golems test prospectors along its windswept passes.',
  },
  {
    id: 'coast',
    name: 'Sunlit Coast',
    danger: 'Tier I · Maritime Trade & Coves',
    routes: ['North → Valenford', 'East → Haunted Ruins'],
    resources: ['Coastal Oaks', 'Moonleaf Herbs', 'Silverwind River'],
    sites: [],
    description:
      'Wind-swept southern harbor where Silverwind Brook meets the bay, bordered by smuggling coves, sea caves, and a steep eastern cliff road.',
  },
  {
    id: 'caldera',
    name: 'Ashen Caldera',
    danger: 'Tier III · Volcanic Peaks',
    routes: ['South → Ironcrag Foothills', 'West → Whispering Woods'],
    resources: ['Mithril Veins', 'Obsidian Spires', 'Caldera Oasis Spring'],
    sites: [],
    description:
      'Scarred volcanic basin left by deep-mine eruptions decades ago. Scorchwing Drakes and Obsidian Golems stalk ridges rich in pure Mithril and Obsidian.',
  },
  {
    id: 'ruins',
    name: 'Haunted Ruins',
    danger: 'Tier IV · Lich Stronghold',
    routes: ['North → Ironcrag Foothills', 'West → Sunlit Coast'],
    resources: ['Obsidian Spires', 'Mithril Veins', 'Ruins Springs'],
    sites: [],
    description:
      'Once Valenford’s southern arcane ward-keep, now fallen into bone and shadow where risen knights patrol shattered flagstones.',
  },
];

export const NPC_PROFILES: Record<string, NpcProfile> = {
  npc_crier: {
    id: 'npc_crier',
    title: 'Voice of the Plaza',
    faction: 'Valenford Civic Watch',
    dispositionNote: 'Quick-tongued, observant, always half-listening to caravan gossip.',
    mannerism: 'Adjusts his rolled proclamation parchment and scans every approaching traveler.',
    gender: 'male',
    hairStyle: 'swept',
    facialHair: 'none',
    chestArchetype: 'tunic',
    chestMaterial: 'leather',
    chestTrim: 'gold',
    headArchetype: 'cap',
    headMaterial: 'leather',
    headDye: '#9b7128',
    headTrim: 'gold',
    cloakColor: '#6d4b18',
    ambientBarks: {
      day: [
        'Hear ye! Coal shortage hits the Guild Smithy!',
        'North Gate to Woods, East to Ironcrag, South to the Coast!',
        'Keep your waterskin full and your map keen!',
      ],
      night: [
        'Braziers lit till dawn—watch the gates after dusk!',
        'Quiet square tonight... though wolves howl north.',
      ],
      questHook: ['Have a word with Torin or Mayor Aldric if you want coin!'],
    },
  },
  npc_torin: {
    id: 'npc_torin',
    title: 'Master of the First Anvil',
    faction: 'Valenford Smiths Guild',
    dispositionNote: 'Blunt, proud of honest steel, slow to forget broken bargains.',
    mannerism: 'Tests the heft of a soot-darkened hammer against his scarred palm.',
    gender: 'male',
    hairStyle: 'short',
    facialHair: 'braided_beard',
    chestArchetype: 'hauberk',
    chestMaterial: 'iron',
    chestTrim: 'brass',
    cloakColor: '#4c2c1b',
    weaponArchetype: 'battleaxe',
    weaponMaterial: 'iron',
    ambientBarks: {
      day: [
        'Cold slag and thin coal... I need dwarven ember-stock.',
        'Good steel sings when quenched right.',
        'Use the guild anvil whenever your hammer arm is steady.',
      ],
      night: [
        'Forge fires never sleep when steel needs tempering.',
      ],
      questHook: ['Still waiting on word from the Ironcrag coal road...'],
    },
  },
  npc_aldric: {
    id: 'npc_aldric',
    title: 'Mayor of Valenford',
    faction: 'Valenford Council',
    dispositionNote: 'Burdened by dwindling coffers, torn between law and survival.',
    mannerism: 'Fingers a heavy brass signet beside stacks of unsealed tax writs.',
    gender: 'male',
    hairStyle: 'swept',
    facialHair: 'goatee',
    chestArchetype: 'plate',
    chestMaterial: 'steel',
    chestTrim: 'gold',
    headArchetype: 'cap',
    headMaterial: 'steel',
    headDye: '#2b3d63',
    headTrim: 'gold',
    cloakColor: '#25395e',
    ambientBarks: {
      day: [
        'Every caravan late from the east drains the treasury further.',
        'Law and sturdy armor keep this valley standing.',
      ],
      night: ['Lantern oil costs double what it did last spring...'],
      questHook: ['A courier lost our tax ledger down in the Haunted Ruins...'],
    },
  },
  npc_orin_archivist: {
    id: 'npc_orin_archivist',
    title: 'Keeper of the Accord',
    faction: 'Valenford Council Archive',
    dispositionNote: 'Gentle scholar fascinated by maps, charters, and forgotten ruins.',
    mannerism: 'Traces inked valley routes along a weathered parchment scroll.',
    gender: 'male',
    hairStyle: 'swept',
    facialHair: 'goatee',
    chestArchetype: 'tunic',
    chestMaterial: 'oak',
    chestTrim: 'gold',
    cloakColor: '#3e335c',
    offhandArchetype: 'grimoire',
    offhandMaterial: 'yew',
    ambientBarks: {
      day: [
        'Every road in this valley still remembers the First Accord.',
        'Chart new hills—maps hold more truth than rumors.',
      ],
      night: ['Candlelight and old charters keep good company.'],
    },
  },
  npc_mira: {
    id: 'npc_mira',
    title: 'Mistress of Tinctures',
    faction: 'Apothecary Guild',
    dispositionNote: 'Silky-voiced pragmatist who prizes secrets above council etiquette.',
    mannerism: 'Swirls a violet vial gently against the lantern glow.',
    gender: 'female',
    hairStyle: 'long',
    facialHair: 'none',
    chestArchetype: 'tunic',
    chestMaterial: 'leather',
    chestTrim: 'gold',
    cloakColor: '#4c265e',
    offhandArchetype: 'grimoire',
    offhandMaterial: 'obsidian',
    ambientBarks: {
      day: [
        'Fresh Moonleaf, rune tethers, and quiet truths inside.',
        'Aldric frets over paper while beasts prowl the roads.',
      ],
      night: ['Night-brewed tonics settle sharper than morning draughts.'],
      questHook: ['Should you find a certain ledger in the ruins... see me first.'],
    },
  },
  npc_healer_town: {
    id: 'npc_healer_town',
    title: 'Keeper of the Sanctuary',
    faction: 'Order of Light',
    dispositionNote: 'Calm, steadfast, unshakable even before wounded spirits.',
    mannerism: 'Holds a warm silvered oak staff beside the Sanctuary font.',
    gender: 'female',
    hairStyle: 'long',
    facialHair: 'none',
    chestArchetype: 'tunic',
    chestMaterial: 'yew',
    chestTrim: 'azure',
    cloakColor: '#cbd5e1',
    weaponArchetype: 'warstaff',
    weaponMaterial: 'yew',
    ambientBarks: {
      day: ['Step near the font—light mends both body and spirit.'],
      night: ['The Sanctuary lamps stay lit for every wandering soul.'],
    },
  },
  npc_lyra: {
    id: 'npc_lyra',
    title: 'Captain of the North Gate',
    faction: 'Valenford Border Rangers',
    dispositionNote: 'Vigilant, crisp, deeply protective of the northern woods.',
    mannerism: 'Scans the northern treeline with one gloved hand on her hilt.',
    gender: 'female',
    hairStyle: 'ponytail',
    facialHair: 'none',
    chestArchetype: 'jerkin',
    chestMaterial: 'leather',
    chestTrim: 'brass',
    headArchetype: 'hood',
    headMaterial: 'leather',
    headDye: '#254f34',
    cloakColor: '#1f472d',
    weaponArchetype: 'shortsword',
    weaponMaterial: 'steel',
    ambientBarks: {
      day: [
        'Eyes sharp on the North Road—wolves grow bolder by the hour.',
        'Stay near Whispering Brook if you need clean water.',
      ],
      night: ['Hear that howling? Even Timberwatch stays on double watch.'],
      questHook: ['The northern Grove Shrine needs someone steady right now.'],
    },
  },
  npc_yara_woods: {
    id: 'npc_yara_woods',
    title: 'Brookside Outfitter',
    faction: 'Free Trappers',
    dispositionNote: 'Cheerfully self-reliant woodsman who prefers pines to stone walls.',
    mannerism: 'Checks the tension on a bundled snare cord by her campfire.',
    gender: 'female',
    hairStyle: 'ponytail',
    facialHair: 'none',
    chestArchetype: 'jerkin',
    chestMaterial: 'leather',
    chestTrim: 'brass',
    headArchetype: 'hood',
    headMaterial: 'leather',
    headDye: '#3f5c35',
    cloakColor: '#364d2b',
    weaponArchetype: 'dagger',
    weaponMaterial: 'iron',
    ambientBarks: {
      day: [
        'Brook’s running cold and clear today—refill your skins!',
        'Got pelts or yew logs? My camp pays fair coin.',
      ],
      night: ['Keep your fire small after dark in the deep woods.'],
    },
  },
  npc_kaelen_woods: {
    id: 'npc_kaelen_woods',
    title: 'Timberwatch Sentinel',
    faction: 'Valenford Border Rangers',
    dispositionNote: 'Weather-beaten scout who knows every hollow oak and warren track.',
    mannerism: 'Peers out through the watchtower slit toward the northern ridges.',
    gender: 'male',
    hairStyle: 'short',
    facialHair: 'short_beard',
    chestArchetype: 'jerkin',
    chestMaterial: 'leather',
    chestTrim: 'brass',
    headArchetype: 'hood',
    headMaterial: 'leather',
    headDye: '#2b4730',
    cloakColor: '#233d27',
    weaponArchetype: 'broadsword',
    weaponMaterial: 'steel',
    ambientBarks: {
      day: [
        'Good roof overhead—Watchtower keeps the Timber Wolves out.',
        'Hollowroot Warren west of here stinks of dark sap.',
      ],
      night: ['Lanterns up—night mist creeps off the northeastern pass.'],
    },
  },
  npc_vane: {
    id: 'npc_vane',
    title: 'Ironcrag Stockade Commander',
    faction: 'Ironcrag Freebooters',
    dispositionNote: 'Cynical tactician who respects steel, coin, and nerve equally.',
    mannerism: 'Rests a notched broadsword across his shoulder while sizing you up.',
    gender: 'male',
    hairStyle: 'swept',
    facialHair: 'short_beard',
    chestArchetype: 'plate',
    chestMaterial: 'iron',
    chestTrim: 'crimson',
    chestStyle: 'serrated',
    cloakColor: '#591818',
    weaponArchetype: 'broadsword',
    weaponMaterial: 'steel',
    ambientBarks: {
      day: [
        'Another errand runner from Valenford? Let’s talk terms before blades.',
        'Town council pays copper for iron work—we pay real coin.',
      ],
      night: ['Keep clear of our stockade torches unless you come to trade.'],
    },
  },
  npc_durn_ironcrag: {
    id: 'npc_durn_ironcrag',
    title: 'Highland Camp Prospector',
    faction: 'Independent Miners',
    dispositionNote: 'Grit-toothed veteran who stayed behind at the crossroads anvil.',
    mannerism: 'Knocks grey rock dust from his leather gloves.',
    gender: 'male',
    hairStyle: 'short',
    facialHair: 'braided_beard',
    chestArchetype: 'hauberk',
    chestMaterial: 'iron',
    chestTrim: 'brass',
    headArchetype: 'cap',
    headMaterial: 'iron',
    headDye: '#6b4728',
    cloakColor: '#573a22',
    weaponArchetype: 'battleaxe',
    weaponMaterial: 'iron',
    ambientBarks: {
      day: [
        'Anvil’s hot and the spring’s cold—no need to haul raw ore to town!',
        'Keep one eye north for Crag Golems if you dig high veins.',
      ],
      night: ['Firelight at the crossroads keeps the highwaymen honest.'],
    },
  },
  npc_corin: {
    id: 'npc_corin',
    title: 'Harbor Chandlery Master',
    faction: 'Sunlit Harbor Mariners',
    dispositionNote: 'Salt-seasoned quartermaster with a keen eye for smugglers.',
    mannerism: 'Taps a brass harbor ledger against a coil of hemp line.',
    gender: 'male',
    hairStyle: 'swept',
    facialHair: 'short_beard',
    chestArchetype: 'jerkin',
    chestMaterial: 'leather',
    chestTrim: 'azure',
    headArchetype: 'cap',
    headMaterial: 'leather',
    headDye: '#213d61',
    cloakColor: '#1b3454',
    weaponArchetype: 'shortsword',
    weaponMaterial: 'iron',
    ambientBarks: {
      day: [
        'Fresh rations, snares, and calm tides at the south pier!',
        'West beach smells of smuggler smoke again...',
      ],
      night: ['Harbor lanterns stay lit till the last cutter clears the bay.'],
    },
  },
  npc_mirella_coast: {
    id: 'npc_mirella_coast',
    title: 'Cliffside Beacon Keeper',
    faction: 'Sunlit Harbor Mariners',
    dispositionNote: 'Sharp-eyed watcher charting coves, tides, and eastern ruin patrols.',
    mannerism: 'Polishes a brass spyglass beside the lighthouse parapet.',
    gender: 'female',
    hairStyle: 'ponytail',
    facialHair: 'none',
    chestArchetype: 'jerkin',
    chestMaterial: 'leather',
    chestTrim: 'azure',
    cloakColor: '#1d4466',
    weaponArchetype: 'shortsword',
    weaponMaterial: 'steel',
    ambientBarks: {
      day: [
        'Low tide opens the Sunken Sea-Cavern across the western strand.',
        'Smugglers flash lanterns west of the pier after dusk.',
      ],
      night: ['Keep the beacon bright—eastern cliff fog hides undead patrols.'],
    },
  },
  npc_borin: {
    id: 'npc_borin',
    title: 'Volcanic Forgemaster',
    faction: 'Old Accord Smiths',
    dispositionNote: 'Gruff elder artisan who remembers the caldera before the Sundering.',
    mannerism: 'Wipes ash from his white beard with a heat-blackened sleeve.',
    gender: 'male',
    hairStyle: 'long',
    facialHair: 'braided_beard',
    chestArchetype: 'plate',
    chestMaterial: 'mithril',
    chestTrim: 'crimson',
    cloakColor: '#45281c',
    weaponArchetype: 'battleaxe',
    weaponMaterial: 'mithril',
    ambientBarks: {
      day: [
        'Volcanic vents beat any coal hearth down in Valenford.',
        'If Torin sent you, tell him his hammer swing is still crooked.',
      ],
      night: ['Magma light turns Mithril seams silver in the dark.'],
    },
  },
  npc_vesper_ruins: {
    id: 'npc_vesper_ruins',
    title: 'Watchfire Relic Peddler',
    faction: 'Free Reliquarians',
    dispositionNote: 'Wry, unshakeable merchant who camps boldly beside the Ruins gate.',
    mannerism: 'Counts obsidian shards with calm, ink-stained fingers.',
    gender: 'female',
    hairStyle: 'long',
    facialHair: 'none',
    chestArchetype: 'tunic',
    chestMaterial: 'obsidian',
    chestTrim: 'crimson',
    headArchetype: 'hood',
    headMaterial: 'leather',
    headDye: '#3a2757',
    cloakColor: '#2d1e47',
    offhandArchetype: 'grimoire',
    offhandMaterial: 'obsidian',
    ambientBarks: {
      day: [
        'Potions, tethers, and a working anvil right here—save your boots!',
        'Don’t march into Malakor’s courtyard dry on bandages.',
      ],
      night: ['Night falls colder in the Ruins than anywhere in the valley.'],
    },
  },
  npc_veyra_ruins: {
    id: 'npc_veyra_ruins',
    title: 'Archivist of the Sealed Wing',
    faction: 'Silverwind Arcanists',
    dispositionNote: 'Haunted but resolute mage preserving Malakor’s pre-fall chronicles.',
    mannerism: 'Holds an obsidian-bound grimoire open over a faint ward rune.',
    gender: 'female',
    hairStyle: 'long',
    facialHair: 'none',
    chestArchetype: 'tunic',
    chestMaterial: 'obsidian',
    chestTrim: 'azure',
    chestStyle: 'runed',
    headArchetype: 'hood',
    headMaterial: 'obsidian',
    headDye: '#2b2747',
    cloakColor: '#241f3d',
    weaponArchetype: 'warstaff',
    weaponMaterial: 'mithril',
    offhandArchetype: 'grimoire',
    offhandMaterial: 'obsidian',
    ambientBarks: {
      day: [
        'The Scriptorium seals hold—for now. Step lightly around old wards.',
        'Malakor was our teacher once, before he reached for the Pale Crown.',
      ],
      night: ['Hear those footsteps in the courtyard? The Risen Knights never rest.'],
    },
  },
  npc_healer_val_field: {
    id: 'npc_healer_val_field',
    title: 'Meadow Warden',
    faction: 'Order of Light',
    dispositionNote: 'Warm-hearted traveler tending the road toward Westfield Waystone.',
    mannerism: 'Pauses along the meadow track to bless passing travelers.',
    gender: 'female',
    hairStyle: 'ponytail',
    facialHair: 'none',
    chestArchetype: 'tunic',
    chestMaterial: 'yew',
    chestTrim: 'azure',
    cloakColor: '#cbd5e1',
    weaponArchetype: 'warstaff',
    weaponMaterial: 'oak',
    ambientBarks: {
      day: ['Walk in peace across the western meadows.'],
      night: ['Lantern light will see you home to Westfield Waystone.'],
    },
  },
  npc_healer_wandering_1: {
    id: 'npc_healer_wandering_1',
    title: 'Grove Pilgrim',
    faction: 'Order of Light',
    dispositionNote: 'Gentle woodsman-cleric watching for timber wolf wounds.',
    mannerism: 'Taps his yew staff softly along the mossy forest trail.',
    gender: 'male',
    hairStyle: 'short',
    facialHair: 'goatee',
    chestArchetype: 'tunic',
    chestMaterial: 'yew',
    chestTrim: 'azure',
    cloakColor: '#cbd5e1',
    weaponArchetype: 'warstaff',
    weaponMaterial: 'yew',
    ambientBarks: {
      day: ['If the woodland wolves catch you unaware, return to my road.'],
      night: ['Stay near the Brook lantern if darkness catches you.'],
    },
  },
  npc_healer_ironcrag: {
    id: 'npc_healer_ironcrag',
    title: 'Crag Confessor',
    faction: 'Order of Light',
    dispositionNote: 'Stoic cleric tending battered prospectors on the Ironcrag road.',
    mannerism: 'Cleans soot from his white stole against the highland wind.',
    gender: 'male',
    hairStyle: 'short',
    facialHair: 'short_beard',
    chestArchetype: 'tunic',
    chestMaterial: 'iron',
    chestTrim: 'azure',
    cloakColor: '#cbd5e1',
    weaponArchetype: 'warstaff',
    weaponMaterial: 'iron',
    ambientBarks: {
      day: ['Bandits strike hard up the pass—step close if you bleed.'],
      night: ['Cold wind off the crags; stay warm beside my light.'],
    },
  },
  npc_healer_wandering_4: {
    id: 'npc_healer_wandering_4',
    title: 'Harbortide Almoner',
    faction: 'Order of Light',
    dispositionNote: 'Seabreeze-weathered healer tending sailors and cove explorers.',
    mannerism: 'Carries salt-bleached bandages beneath his white cloak.',
    gender: 'male',
    hairStyle: 'swept',
    facialHair: 'none',
    chestArchetype: 'tunic',
    chestMaterial: 'yew',
    chestTrim: 'azure',
    cloakColor: '#cbd5e1',
    weaponArchetype: 'warstaff',
    weaponMaterial: 'oak',
    ambientBarks: {
      day: ['Fair tides and mended bones to all who walk the coast.'],
      night: ['Beware the sea-cavern reefs after sundown.'],
    },
  },
  npc_healer_wandering_3: {
    id: 'npc_healer_wandering_3',
    title: 'Ash-Road Sister',
    faction: 'Order of Light',
    dispositionNote: 'Courageous medic tending explorers braving the Caldera vents.',
    mannerism: 'Wraps an ash-cloth around her brow as embers drift past.',
    gender: 'female',
    hairStyle: 'long',
    facialHair: 'none',
    chestArchetype: 'tunic',
    chestMaterial: 'yew',
    chestTrim: 'azure',
    cloakColor: '#e2e8f0',
    weaponArchetype: 'warstaff',
    weaponMaterial: 'mithril',
    ambientBarks: {
      day: ['Heat and ash wear down the strongest knight—rest beside me.'],
      night: ['Watch the lava glow; drakes hunt near dusk.'],
    },
  },
  npc_healer_wandering_2: {
    id: 'npc_healer_wandering_2',
    title: 'Ruins Beacon Cleric',
    faction: 'Order of Light',
    dispositionNote: 'Grimly devoted healer holding vigil inside the Haunted Ruins.',
    mannerism: 'Keeps a bright ward-staff raised against the cursed air.',
    gender: 'male',
    hairStyle: 'short',
    facialHair: 'short_beard',
    chestArchetype: 'tunic',
    chestMaterial: 'steel',
    chestTrim: 'azure',
    cloakColor: '#cbd5e1',
    weaponArchetype: 'warstaff',
    weaponMaterial: 'mithril',
    ambientBarks: {
      day: ['Stand beside my light if Malakor’s knights drive you back.'],
      night: ['Even in these ruins, the Order refuses to abandon the fallen.'],
    },
  },
};

export function getNpcProfile(npc: Pick<NPC, 'id' | 'role'>): NpcProfile | null {
  if (NPC_PROFILES[npc.id]) return NPC_PROFILES[npc.id];
  return null;
}

const npcRenderSpecCache = new Map<
  string,
  { appearance: CharacterAppearance; equipment: Partial<Record<EquipSlot, GameItem>> }
>();

export function getNpcRenderSpec(npc: NPC): {
  appearance: CharacterAppearance;
  equipment: Partial<Record<EquipSlot, GameItem>>;
} {
  const cached = npcRenderSpecCache.get(npc.id);
  if (cached) return cached;

  const profile = NPC_PROFILES[npc.id];
  const isFemale =
    profile?.gender === 'female' ||
    npc.id.includes('lyra') ||
    npc.id.includes('mira') ||
    npc.id.includes('elara') ||
    npc.id.includes('yara') ||
    npc.id.includes('talia') ||
    npc.id.includes('lyssa') ||
    npc.id.includes('veyra') ||
    npc.id.includes('mirella');

  const appearance: CharacterAppearance = {
    name: npc.name,
    origin: 'Squire',
    gender: profile?.gender ?? (isFemale ? 'female' : 'male'),
    skinColor: npc.skinColor,
    hairStyle: profile?.hairStyle ?? (isFemale ? (npc.role === 'Ranger' ? 'ponytail' : 'long') : 'short'),
    hairColor: npc.hairColor,
    facialHair:
      profile?.facialHair ??
      (isFemale
        ? 'none'
        : npc.role === 'Blacksmith' || npc.role === 'Hermit'
        ? 'braided_beard'
        : npc.role === 'Mayor' || npc.role === 'Scholar'
        ? 'goatee'
        : npc.role === 'BanditChief'
        ? 'short_beard'
        : 'none'),
  };

  const makeVisualItem = (
    slot: EquipSlot,
    archetype: ItemArchetype,
    material: MaterialId,
    dyeColor: string,
    trim: TrimStyle = 'gold',
    style: VisualStyle = 'classic'
  ): GameItem => ({
    id: `npc_vis_${npc.id}_${slot}`,
    templateId: `npc_${slot}`,
    name: archetype,
    category: 'equipment',
    slot,
    stackable: false,
    quantity: 1,
    baseValue: 0,
    description: '',
    visuals: { archetype, material, style, trim, dyeColor },
  });

  const equip: Partial<Record<EquipSlot, GameItem>> = {
    chest: makeVisualItem(
      'chest',
      profile?.chestArchetype ?? (npc.role === 'Blacksmith' ? 'hauberk' : 'jerkin'),
      profile?.chestMaterial ?? (npc.role === 'Blacksmith' ? 'iron' : 'leather'),
      npc.shirtColor,
      profile?.chestTrim ?? 'gold',
      profile?.chestStyle ?? 'classic'
    ),
  };

  if (profile?.headArchetype) {
    equip.head = makeVisualItem(
      'head',
      profile.headArchetype,
      profile.headMaterial ?? 'leather',
      profile.headDye ?? npc.shirtColor,
      profile.headTrim ?? 'brass'
    );
  }
  if (profile?.cloakColor) {
    equip.cloak = makeVisualItem(
      'cloak',
      'cloak',
      'leather',
      profile.cloakColor,
      profile.chestTrim ?? 'gold'
    );
  }
  if (profile?.weaponArchetype) {
    equip.weapon = makeVisualItem(
      'weapon',
      profile.weaponArchetype,
      profile.weaponMaterial ?? 'iron',
      npc.shirtColor,
      profile.chestTrim ?? 'brass'
    );
  }
  if (profile?.offhandArchetype) {
    equip.offhand = makeVisualItem(
      'offhand',
      profile.offhandArchetype,
      profile.offhandMaterial ?? 'yew',
      npc.shirtColor,
      profile.chestTrim ?? 'gold'
    );
  }

  const out = { appearance, equipment: equip };
  npcRenderSpecCache.set(npc.id, out);
  return out;
}

export function getNpcAmbientBark(
  npc: NPC,
  quests: QuestProgress[],
  dayPhase: 'Dawn' | 'Day' | 'Dusk' | 'Night',
  context?: {
    weather?: WeatherKind;
    player?: PlayerState;
  }
): string | null {
  const profile = NPC_PROFILES[npc.id];
  if (!profile) return null;

  const hasOpenQuest =
    npc.questId && quests.some((q) => q.id === npc.questId && q.stage === 0);
  if (hasOpenQuest && profile.ambientBarks.questHook?.length && Math.random() < 0.45) {
    const arr = profile.ambientBarks.questHook;
    return arr[Math.floor(Math.random() * arr.length)];
  }

  // Dynamic Weather, Fame, Companion & Gear Recognition Barks (D4)
  if (context && Math.random() < 0.42) {
    const dynamicPool: string[] = [];
    const weather = context.weather;
    const player = context.player;

    if (weather === 'rain') {
      dynamicPool.push(
        'Mind your footing on the cobblestones—this rain shows no sign of letting up.',
        'At least the rain keeps the hearth-smoke down and the cisterns brimming.'
      );
    } else if (weather === 'storm') {
      dynamicPool.push(
        'Thunder over the ridge! Best keep your steel dry and your lantern lit.',
        'Storm winds like these stir up the deep-water leviathans along the coast.'
      );
    } else if (weather === 'blizzard') {
      dynamicPool.push(
        'Biting squall today! Keep near a brazier or pack some Ironcrag Stone-Ale.',
        'The mountain frost will sap your stamina if you stray far from a fire.'
      );
    } else if (weather === 'heatwave') {
      dynamicPool.push(
        'Cinder-wind off the Caldera today... keep a full waterskin at your belt.',
        'Even the stone feels hot to the touch. Drink plenty of spring water, traveler.'
      );
    } else if (weather === 'fog') {
      dynamicPool.push(
        'Thick mist rolling through... keep your ears sharp for wolves in the gloom.',
        'Lantern oil is worth its weight in silver when the valley fog settles in.'
      );
    }

    if (player) {
      const activeComp = player.companions?.find((c) => c.active);
      if (activeComp) {
        dynamicPool.push(
          `By the stars—that ${activeComp.name} walks right at your heel! Fine beastcraft.`,
          `Keep that ${activeComp.name} well fed with treats and it'll guard you through any storm.`
        );
      }
      if ((player.fame ?? 0) >= 280) {
        dynamicPool.push(
          `Word of ${player.appearance.name}'s deeds has reached every hall in the valley!`,
          `An honor to see a champion of your renown walking our roads.`
        );
      }
      const wepMat = player.equipment.weapon?.visuals?.material;
      const chestMat = player.equipment.chest?.visuals?.material;
      if (wepMat === 'mithril' || chestMat === 'mithril') {
        dynamicPool.push(
          'That silver-blue sheen... genuine Mithril craft! A rare sight indeed.',
          'Mithril-forged arms! Not even the crag golems can dent workmanship like that.'
        );
      } else if (wepMat === 'obsidian' || chestMat === 'obsidian') {
        dynamicPool.push(
          'Volcanic Obsidian glass-steel! You must have braved the deep Caldera.',
          'Careful with that Obsidian edge—it looks sharp enough to cleave shadow.'
        );
      }
      if ((player.defeatedElites?.length ?? 0) >= 3) {
        dynamicPool.push(
          'They say you have felled the great Elite Quarry beasts of the frontier!',
          'The bards are already trading verses about your hunts across the realms.'
        );
      }
    }

    if (dynamicPool.length > 0) {
      return dynamicPool[Math.floor(Math.random() * dynamicPool.length)];
    }
  }

  if (dayPhase === 'Night' && profile.ambientBarks.night?.length) {
    const arr = profile.ambientBarks.night;
    return arr[Math.floor(Math.random() * arr.length)];
  }
  const pool = profile.ambientBarks.day;
  if (!pool.length) return null;
  return pool[Math.floor(Math.random() * pool.length)];
}

export const GAME_HANDBOOK_SECTIONS: HandbookSection[] = [
  {
    id: 'controls_combat',
    title: 'Movement & Combat Techniques',
    summary: 'Responsive real-time melee, shielding, dodging, and arcane casting.',
    bullets: [
      { label: 'Move & Aim', detail: 'Move with WASD / Arrow Keys or click-to-walk. Camera rotates with [ / ] and zooms with + / -.' },
      { label: 'Quick Strike & Power', detail: 'Left-click or [Space] performs a fast strike; Right-click or [Q] unleashes a heavy Power Strike (stamina cost).' },
      { label: 'Arcane Spells', detail: 'Press [R] to cast your active spell from the Grimoire ([G]), or research rarer spells using reagents and mastery.' },
      { label: 'Dodge & Interact', detail: 'Press [Shift] to dodge-roll through telegraphed red enemy windups, and [F] to talk, harvest, enter dungeons, or dig treasure.' },
    ],
  },
  {
    id: 'dungeons_cartography',
    title: 'Dungeons, Secret Areas & Cartography',
    summary: 'Delve instanced caverns & watchtowers across all frontier biomes and train passive Cartography.',
    bullets: [
      { label: 'Passive Cartography', detail: 'Clearing Fog of War, charting landmarks, entering dungeons, and unearthing hidden shrines passively trains Cartography (0–100).' },
      { label: 'Cartography Perks', detail: 'Higher Cartography widens your map reveal radius, grants passive Secret Sense near hidden areas, and improves Treasure Map & exploration event finds.' },
      { label: 'Dungeons & Watchtowers', detail: 'All five frontier realms contain enterable watchtowers, multi-room caverns/crypts with interior bosses & veins, and secret sanctums hidden off the beaten road.' },
      { label: 'Treasure Maps', detail: 'Use a Weathered Treasure Map from your pack to mark a golden X on your Atlas ([M]), then walk to the spot and press [F] to dig scaled relics.' },
    ],
  },
  {
    id: 'gathering_forging',
    title: 'Field Craft, Gathering & Wilderness Anvils',
    summary: 'Live completely off the land with camp crafting [B] or visit anvils across every frontier.',
    bullets: [
      { label: 'Field Craft Anywhere [B]', detail: 'Press [B] (or open Craft) anywhere in the wild to sew Tailoring/Woodcraft gear, smelt Copper & Iron over campfires, and craft bandages, potions, rations, waterskins, and taming lures.' },
      { label: 'Wilderness Anvils', detail: 'Heavy Blacksmithing and Steel/Mithril alloys work at Torin’s Anvil (Valenford) as well as outdoor anvils at Ironcrag Crossroads, Sunlit Harbor Pier, Ruins North, and Borin’s Caldera Outpost.' },
      { label: 'Frontier Traders', detail: 'Train Mercantile and trade loot without entering town via Trapper Yara (Woods), Prospector Durn (Ironcrag), Mariner Corin (Coast), Hermit Borin (Caldera), and Peddler Vesper (Ruins).' },
      { label: 'Sustainable Harvesting', detail: 'Clear-cutting groves or strip-mining one ridge slows nearby regrowth dramatically. Rotate across biomes so trees and veins recover cleanly.' },
    ],
  },
  {
    id: 'skills_mastery',
    title: 'Skills, Progression & Tracked Bar',
    summary: 'All 12 skills level dynamically from 0.0 to 100.0 through action—no town trainers required.',
    bullets: [
      { label: 'Use-Based Growth', detail: 'Swinging blades trains Swordsmanship & Tactics; blocking trains Parrying; casting & alchemy train Magery; trading trains Mercantile; exploring trains Cartography; casting into deep water ([H]) trains Fishing.' },
      { label: 'Fishing & Cross-Skill Gear', detail: 'Stand beside any river, lake, spring, or coast with 6+ nearby water tiles and press [H] to cast and reel bites. Craft Angler Rods ([B] Tailor & Wood) and Blacksmith/Magery/Taming lures for higher-tier fish, Treasure Maps, sunken relics, and rare aquatic foes.' },
      { label: 'HUD Skill Tracker', detail: 'Pin any skill in the Skills tab to monitor its live progress bar directly on your HUD.' },
      { label: 'Skill Synergies', detail: 'Higher skills unlock higher-tier materials, harder-to-tame beasts, rarer quality crafting, and richer treasure discoveries.' },
    ],
  },
  {
    id: 'taming_companions',
    title: 'Beastcraft, Taming & Companions',
    summary: 'Every non-human creature across all realms can be tamed as a loyal companion.',
    bullets: [
      { label: 'How to Tame', detail: 'Stand beside a wild animal or fantastical creature and press [T] (or tap the Tame button). Humanoids cannot be tamed.' },
      { label: 'Requirements & Lures', detail: 'Starter wildlife needs only basic Taming; rarer beasts require supplemental skills, weakening their HP first, or carrying lures crafted via [B] or bought from traders.' },
      { label: 'Summoned Pet XP & Leveling', detail: 'While summoned, your active pet earns a share of your skill XP gains. Reaching 100 XP levels up the pet, boosting both its combat abilities and the passive bonus it grants you—but stabling, swapping pets, or dying resets any unbanked XP toward the next level.' },
      { label: 'Repeat Taming & Bestiary', detail: 'Re-taming a species you already own rolls bonus stats on that pet. Open Companions ([V]) to inspect your Bestiary, view pet levels/bonuses, or switch active companions.' },
    ],
  },
  {
    id: 'survival_death',
    title: 'Survival Needs, Waystones & Death',
    summary: 'Sustain yourself indefinitely outdoors and revive cleanly anywhere if defeated.',
    bullets: [
      { label: 'Wild Water & Well-Kept Buff', detail: 'Press [F] or [4] beside brooks, Silverwind River (north Coast), or springs in Ironcrag, Caldera, and Ruins to drink free water and refill a waterskin. Staying >60% Hunger/Water/Rest grants speed and regen bonuses.' },
      { label: 'Camp Supplies & Spirit Revival', detail: 'Press [5] away from enemies to rest (short cooldown prevents spam). Indoors or in Valenford takes 1 Food (or 8g); Campfires, Shrines, and Waystones take 1 Food; rough wilderness camping requires 1 Food + 1 Kindling (Timber, Coal, or Oil; Survival 60+ forages kindling freely). At 0 HP you become a Spirit—touch any Waystone Shrine or Wandering Healer to revive.' },
      { label: 'Corpse Recovery', detail: 'Open the Atlas ([M]) to spot your red Corpse marker across realms and press [F] over it to reclaim all dropped goods.' },
    ],
  },
  {
    id: 'reputation_fame',
    title: 'Alignment, Reputation, Fame & Markets',
    summary: 'Every soul in the valley remembers your deeds—and prices shift with world events.',
    bullets: [
      { label: 'Attack Anyone', detail: 'Every NPC and creature is attackable. Slaying good citizens/spirits lowers Reputation; neutral beasts have no effect; slaying raiders/monsters earns honor.' },
      { label: 'Fame Scale', detail: 'Kills, quests, and forging grow Fame from Utterly Unknown through 8 tiers to Known Throughout All the Lands.' },
      { label: 'Living Market', detail: 'World events and quest choices shift supply & demand (0.6x–1.8x). Watch prices before unloading crafted stock at town or frontier peddlers.' },
    ],
  },
];

export function getDialogueTree(
  npcId: string,
  quests: QuestProgress[],
  skills: Record<SkillId, number>,
  ctx?: DialogueContext
): Record<string, DialogueNode> {
  const anvilQuest = quests.find((q) => q.id === 'fractured_anvil')!;
  const woodsQuest = quests.find((q) => q.id === 'whispering_blight')!;
  const ledgerQuest = quests.find((q) => q.id === 'mayors_ledger')!;

  const charName = ctx?.appearance?.name?.trim() || 'traveler';
  const origin = normalizeOriginToCurrent(ctx?.appearance?.origin ?? 'Warrior');
  const rep = ctx?.reputation ?? 0;
  const fame = ctx?.fame ?? 0;
  const isNight = ctx?.dayPhase === 'Night';
  const fameInfo = getFameInfo(fame);
  const heroTone = rep >= 40;
  const outlawTone = rep <= -25;
  const cartographySkill = Math.floor(skills.cartography ?? 0);
  const magerySkill = Math.floor(skills.magery ?? 0);

  if (npcId === 'npc_crier') {
    const crisisCount = [anvilQuest, woodsQuest, ledgerQuest].filter((q) => q.stage === 99).length;
    const greetingPrefix = isNight
      ? `Lanterns burn bright tonight, ${charName}!`
      : crisisCount >= 2
      ? `Huzzah—your deeds echo across the square, ${charName}!`
      : heroTone
      ? `Good light on you, ${charName}—honest folk speak your name kindly.`
      : outlawTone
      ? `Easy now, ${charName}. Watch your step around Town Hall with blood on your ledger.`
      : `Hail, ${charName}! Valenford stands open to bold hands and curious minds.`;
    const originGreeting =
      origin === 'Crafter'
        ? ' Master Torin has been roaring about coal shortages—a pair of skilled hands like yours is sorely needed.'
        : origin === 'Caster'
        ? ' Word says Alchemist Mira and Scholar Orin in Town Hall have both been asking for sharp arcane minds.'
        : origin === 'Merchant'
        ? ' Market swings are lively this week—check prices carefully before unloading packs.'
        : origin === 'Warrior'
        ? ' Keep your blade oiled; raiders hold the eastern ridge and beasts stir north.'
        : '';

    return {
      root: {
        id: 'root',
        speaker: 'Herald Rowan',
        text: `${greetingPrefix}${originGreeting} Whether you seek the four guildhalls, frontier roads, or whispers from the six realms, ask and I shall share what the town knows.`,
        choices: [
          {
            label: 'Where are Valenford’s buildings and key townsfolk?',
            effect: { unlockRumorId: 'valenford_halls' },
            nextNodeId: 'town_guide',
          },
          {
            label: 'How do the roads connect to the other realms?',
            effect: { unlockRumorId: 'frontier_highways' },
            nextNodeId: 'realm_routes',
          },
          {
            label: 'What rumors are circulating around the square?',
            effect: { unlockChronicleId: 'chronicle_crossroads' },
            nextNodeId: 'rumor_hub',
          },
          {
            label: 'Tell me the deeper story behind Valenford and the First Anvil.',
            effect: { unlockRumorId: 'old_forge_accord', unlockChronicleId: 'chronicle_accord' },
            nextNodeId: 'valenford_story',
          },
          {
            label: 'Any practical survival, forging, or combat advice?',
            effect: { unlockRumorId: 'survival_brook_rest' },
            nextNodeId: 'survival_tips',
          },
          { label: 'Thank you, Herald.' },
        ],
      },
      town_guide: {
        id: 'town_guide',
        speaker: 'Herald Rowan',
        text: 'Four stone halls frame this square: Guild Smithy in the NW (Master Torin & Anvil), Town Hall in the NE (Mayor Aldric & Chronicler Orin), Sanctuary of Light in the SW (Healer Elara), and Mira’s Apothecary in the SE. Captain Lyra watches the North Gate just above us.',
        choices: [
          { label: 'Tell me about something else.', nextNodeId: 'root' },
          { label: 'Farewell.' },
        ],
      },
      realm_routes: {
        id: 'realm_routes',
        speaker: 'Herald Rowan',
        text: 'Three highways leave Valenford: North to Whispering Woods (Tier I), East to Ironcrag Foothills (Tier II), and South to Sunlit Coast (Tier I). From Ironcrag you can climb North to Ashen Caldera (Tier III) or descend South to the Haunted Ruins (Tier IV). Press [M] anytime for your Atlas.',
        choices: [
          { label: 'Tell me about something else.', nextNodeId: 'root' },
          { label: 'Safe watch, Herald.' },
        ],
      },
      valenford_story: {
        id: 'valenford_story',
        speaker: 'Herald Rowan',
        text: 'Over a century ago, highland smiths, woodland rangers, and Silverwind arcanists sealed the Accord of the First Anvil right here on these flagstones. Today Chief Vane chokes the coal pass, dark sap fouls the northern trees, and Malakor’s shadow hangs over the southeast. Visit Chronicler Orin inside Town Hall for the full records.',
        choices: [
          { label: 'Back to other questions.', nextNodeId: 'root' },
          { label: 'Good to know.' },
        ],
      },
      rumor_hub: {
        id: 'rumor_hub',
        speaker: 'Herald Rowan',
        text: 'Caravans bring big tales this week: raiders holding Torin’s coal in Ironcrag, quiet offers surrounding Mayor Aldric’s missing Tax Ledger, watchtowers manned on the frontiers, and how Fame shapes your standing.',
        choices: [
          {
            label: 'Tell me about the Ironcrag raiders & Chief Vane.',
            effect: { unlockRumorId: 'ironcrag_vane_pact', unlockChronicleId: 'chronicle_ironcrag' },
            nextNodeId: 'rumor_vane',
          },
          {
            label: 'What whispers surround the Mayor’s Tax Ledger?',
            effect: { unlockRumorId: 'mira_ledger_interest' },
            nextNodeId: 'rumor_ledger',
          },
          {
            label: 'How do Fame and Reputation work in these lands?',
            effect: { unlockRumorId: 'reputation_fame_ways' },
            nextNodeId: 'rumor_rep',
          },
          { label: 'Back to other questions.', nextNodeId: 'root' },
        ],
      },
      rumor_vane: {
        id: 'rumor_vane',
        speaker: 'Herald Rowan',
        text: 'Chief Vane fortified an Ironcrag stockade northeast of the crossroads (285, 136). Word says Vane used to be a guild quartermaster—carry 3 Iron Ingots if you mean to strike terms rather than cross blades.',
        choices: [
          { label: 'Any other rumors?', nextNodeId: 'rumor_hub' },
          { label: 'Much obliged.' },
        ],
      },
      rumor_ledger: {
        id: 'rumor_ledger',
        speaker: 'Herald Rowan',
        text: 'Aldric’s courier never returned from Malakor’s Citadel in the Haunted Ruins—yet Alchemist Mira in SE Valenford has been quietly offering generous gold and tonic discounts to anyone who brings that Sealed Tax Ledger to her door first.',
        choices: [
          { label: 'Any other rumors?', nextNodeId: 'rumor_hub' },
          { label: 'Interesting...' },
        ],
      },
      rumor_rep: {
        id: 'rumor_rep',
        speaker: 'Herald Rowan',
        text: `Right now word names you "${fameInfo.label}". Slaying good citizens or sacred spirits stains Reputation; hunting bandits, undead, and monsters builds honor—and every deed across the realms leaves a mark.`,
        choices: [
          { label: 'Back to main questions.', nextNodeId: 'root' },
          { label: 'Farewell.' },
        ],
      },
      survival_tips: {
        id: 'survival_tips',
        speaker: 'Herald Rowan',
        text: 'Drink directly from Silverwind Brook (southwest meadow) or any river with [F] to stay hydrated for free. Keep Hunger, Hydration, and Rest above 60% for the Well-Kept bonus, and press [B] anywhere for Field Craft!',
        choices: [
          { label: 'Back to main questions.', nextNodeId: 'root' },
          { label: 'Good counsel, thank you.' },
        ],
      },
    };
  }

  if (npcId === 'npc_orin_archivist') {
    const resolvedList: string[] = [];
    if (anvilQuest.stage === 99) resolvedList.push(anvilQuest.branch === 'bandit_pact' ? 'Vane’s coal pact' : 'Torin’s Ember-Coal');
    if (woodsQuest.stage === 99) resolvedList.push(woodsQuest.branch === 'harvested' ? 'the blighted heartwood harvest' : 'the northern Grove purification');
    if (ledgerQuest.stage === 99) resolvedList.push(ledgerQuest.branch === 'sold_to_mira' ? 'the vanished tariff ledger' : 'Malakor’s Citadel recovery');

    const statusLine =
      resolvedList.length > 0
        ? `I have already inked notes of ${resolvedList.join(', ')} into the town register, ${charName}. `
        : '';

    return {
      root: {
        id: 'root',
        speaker: 'Chronicler Orin',
        text: `${statusLine}${
          cartographySkill >= 15
            ? `Ah, a keen eye for ink and contour lines! With Cartography ${cartographySkill}, you’ve seen roads beyond town walls.`
            : 'Mind the parchment stacks, traveler. Someone must record how the Accord of the First Anvil holds together while the frontier frays.'
        }`,
        choices: [
          {
            label: 'Tell me about the Accord of the First Anvil.',
            effect: { unlockRumorId: 'old_forge_accord', unlockChronicleId: 'chronicle_accord' },
            nextNodeId: 'accord_lore',
          },
          {
            label: 'Who is Arch-Lich Malakor, and why is he in the Ruins?',
            effect: { unlockRumorId: 'veyra_malakor_notes', unlockChronicleId: 'chronicle_malakor' },
            nextNodeId: 'malakor_lore',
          },
          {
            label: 'Have your scouts sent word from the frontier watchtowers?',
            effect: { unlockRumorId: 'timberwatch_hollowroot', unlockChronicleId: 'chronicle_crossroads' },
            nextNodeId: 'scout_reports',
          },
          {
            label: '[Cartography 15+] Compare frontier charts and hidden shrines.',
            requiresSkill: { skill: 'cartography', min: 15 },
            effect: { unlockRumorId: 'tidewatch_lighthouse_notes' },
            nextNodeId: 'chart_exchange',
          },
          { label: 'Back to your ink, Chronicler.' },
        ],
      },
      accord_lore: {
        id: 'accord_lore',
        speaker: 'Chronicler Orin',
        text: 'One hundred and eighteen years back, Master Torin’s ancestor, the Silverwind arcanists, and the highland clan-smiths swore mutual supply over one anvil. Dwarven Ember-Coal kept hammers singing; Valenford kept the roads patrolled. Open your Journal ([J] → Chronicle) anytime to read the valley charters in full.',
        choices: [
          { label: 'Ask about another chronicle.', nextNodeId: 'root' },
          { label: 'Thank you, Orin.' },
        ],
      },
      malakor_lore: {
        id: 'malakor_lore',
        speaker: 'Chronicler Orin',
        text: 'Before the fall, Malakor sat on Valenford’s very council as High Arcanist. Seeking a ward against mortality in the Pale Crown Catacombs, he loosed a curse that claimed the southern garrison. My colleague Scholar Veyra still holds out inside the Sealed Scriptorium in southwest Haunted Ruins.',
        choices: [
          { label: 'Ask about another chronicle.', nextNodeId: 'root' },
          { label: 'A grim tale.' },
        ],
      },
      scout_reports: {
        id: 'scout_reports',
        speaker: 'Chronicler Orin',
        text: 'Watch-Scout Kaelen still mans Timberwatch Tower in northeast Whispering Woods, tracking creatures crawling out of Hollowroot Warren. On the coast, Tide-Watch Mirella watches smuggler lanterns from Cliffside Tidewatch Tower.',
        choices: [
          { label: 'Ask about another chronicle.', nextNodeId: 'root' },
          { label: 'I’ll look them up on my travels.' },
        ],
      },
      chart_exchange: {
        id: 'chart_exchange',
        speaker: 'Chronicler Orin',
        text: 'Splendid brushwork on your margins! Watch for unmapped gaps in cliff walls and groves—each frontier biome hides an ancient secret sanctum and sunken sea or vault grottos. Let your Cartography instincts guide you when the compass tingles.',
        choices: [
          { label: 'Ask about another chronicle.', nextNodeId: 'root' },
          { label: 'Fair winds and clear ink.' },
        ],
      },
    };
  }

  if (npcId === 'npc_torin') {
    const smithRespect = origin === 'Crafter' ? `Another pair of calloused hands—welcome to the hearth, ${charName}. ` : '';
    if (anvilQuest.stage === 0) {
      return {
        root: {
          id: 'root',
          speaker: 'Master Torin',
          text: `${smithRespect}Hear the quench trough hissing? Barely. Raiders out in Ironcrag Foothills seized our Dwarven Ember-Coal wagon. Without blue coal, Valenford's steel dries up and old Hermit Borin up in the Caldera will laugh me out of the guild.`,
          choices: [
            {
              label: 'I will recover your Ember-Coal from Ironcrag.',
              effect: {
                questId: 'fractured_anvil',
                setQuestStage: 1,
                unlockChronicleId: 'chronicle_ironcrag',
                unlockRealmId: 'ironcrag',
              },
              nextNodeId: 'accepted',
            },
            {
              label: 'Can I use your forge in the meantime?',
              nextNodeId: 'forge_hint',
            },
            {
              label: 'You mentioned Hermit Borin—where can I mine Mithril or Obsidian?',
              effect: { unlockRumorId: 'caldera_volcanic_anvil', unlockChronicleId: 'chronicle_caldera' },
              nextNodeId: 'metal_rumor',
            },
            { label: 'Farewell.' },
          ],
        },
        accepted: {
          id: 'accepted',
          speaker: 'Master Torin',
          text: 'Good steel in your spine. Follow the eastern road into Ironcrag Foothills. Bring back Dwarven Ember-Coal from raiders or Chief Vane’s stockade (285, 136)—and don’t let that smooth-talking ex-quartermaster buy you off. I pay 140 gold and tempered guild steel.',
          choices: [{ label: 'I am on my way.' }],
        },
        forge_hint: {
          id: 'forge_hint',
          speaker: 'Master Torin',
          text: 'The hearth is always lit for working hands. Click the glowing Anvil beside me (or "Open Forge" above) to smelt ores, craft custom weapons and armor, or repair worn gear.',
          choices: [
            { label: 'Anything else?', nextNodeId: 'root' },
            { label: 'Thank you, Master Torin.' },
          ],
        },
        metal_rumor: {
          id: 'metal_rumor',
          speaker: 'Master Torin',
          text: 'Borin taught me half what I know before the deep-mine Sundering drove everyone down from Ashen Caldera. Only he stayed by the volcanic vents (190, 182), surrounded by Mithril Veins and Obsidian Spires. Tell him Torin’s forge still stands if you make it up there.',
          choices: [
            { label: 'Back to other matters.', nextNodeId: 'root' },
            { label: 'Good to know.' },
          ],
        },
      };
    }
    if (anvilQuest.stage === 1 || anvilQuest.stage === 2) {
      return {
        root: {
          id: 'root',
          speaker: 'Master Torin',
          text: 'Have you reclaimed the Dwarven Ember-Coal from those Ironcrag cutthroats?',
          choices: [
            {
              label: 'Here is the Ember-Coal. (Complete Quest)',
              requiresItem: { templateId: 'dwarven_coal', quantity: 1 },
              effect: {
                questId: 'fractured_anvil',
                completeQuest: true,
                branchChoice: 'guild_loyalist',
                takeItem: { templateId: 'dwarven_coal', quantity: 1 },
                giveGold: 140,
                giveItem: { templateId: 'steel_ingot', quantity: 3 },
                marketShift: { iron_ingot: -0.15, steel_ingot: -0.2 },
                unlockChronicleId: 'chronicle_accord',
              },
              nextNodeId: 'reward',
            },
            {
              label: 'Where exactly do the bandits camp in Ironcrag?',
              effect: { unlockRumorId: 'ironcrag_vane_pact', unlockChronicleId: 'chronicle_ironcrag' },
              nextNodeId: 'vane_hint',
            },
            {
              label: 'Still hunting them down.',
            },
          ],
        },
        vane_hint: {
          id: 'vane_hint',
          speaker: 'Master Torin',
          text: 'Raiders patrol all along the Ironcrag Foothills road east of Valenford, and Chief Vane fortifies a timber stockade northeast of the crossroads (285, 136). Watch your step—Vane used to run Aldric’s wagon books, so he’ll try bargaining with Iron Ingots before drawing steel.',
          choices: [
            { label: 'Back to business.', nextNodeId: 'root' },
            { label: 'I’ll track them down.' },
          ],
        },
        reward: {
          id: 'reward',
          speaker: 'Master Torin',
          text: 'By the old hammers, you did it! Hear that coal crackle? Take this gold and tempered steel—ingot prices in town will ease now that the foundry roars again.',
          choices: [{ label: 'Glad to serve the guild.' }],
        },
      };
    }
    return {
      root: {
        id: 'root',
        speaker: 'Master Torin',
        text:
          anvilQuest.branch === 'bandit_pact'
            ? "Word reached me you armed Vane's brigands instead of bringing back our coal. Use my anvil if you pay market price, but don't ask for favors."
            : `The forge burns bright thanks to you, ${charName}. Strike true, and bring me Mithril when you brave the northern peaks!`,
        choices: [
          {
            label: 'Where can I mine Mithril & Obsidian?',
            effect: { unlockRumorId: 'caldera_volcanic_anvil', unlockChronicleId: 'chronicle_caldera' },
            nextNodeId: 'caldera_tip',
          },
          { label: 'Back to work.' },
        ],
      },
      caldera_tip: {
        id: 'caldera_tip',
        speaker: 'Master Torin',
        text: 'Take the northern road out of Ironcrag—or the northeast trail through Whispering Woods—into Ashen Caldera. Hermit Smith Borin tends an outpost anvil at the caldera center (190, 182) amidst Mithril and Obsidian deposits.',
        choices: [{ label: 'Thanks, Master Torin.' }],
      },
    };
  }

  if (npcId === 'npc_vane') {
    if (anvilQuest.stage === 1) {
      return {
        root: {
          id: 'root',
          speaker: 'Bandit Chief Vane',
          text: `Hold your blade, ${charName}. Torin sent you for the blue coal, didn't he? Look around: Mayor Aldric bled every highland toll dry and left wagon guards to starve. Supply me 3 Iron Ingots instead, and we split the plunder like real professionals.`,
          choices: [
            {
              label: 'Deal. Here are 3 Iron Ingots. (Side with Bandits)',
              requiresItem: { templateId: 'iron_ingot', quantity: 3 },
              effect: {
                questId: 'fractured_anvil',
                completeQuest: true,
                branchChoice: 'bandit_pact',
                takeItem: { templateId: 'iron_ingot', quantity: 3 },
                giveGold: 220,
                giveItem: { templateId: 'obsidian_shard', quantity: 2 },
                marketShift: { iron_ingot: 0.3, steel_ingot: 0.3 },
                unlockRumorId: 'ironcrag_vane_pact',
                unlockChronicleId: 'chronicle_ironcrag',
              },
              nextNodeId: 'pact_done',
            },
            {
              label: '[Mercantile 25+] Double the gold or I take the coal by force.',
              requiresSkill: { skill: 'mercantile', min: 25 },
              requiresItem: { templateId: 'iron_ingot', quantity: 3 },
              effect: {
                questId: 'fractured_anvil',
                completeQuest: true,
                branchChoice: 'bandit_pact',
                takeItem: { templateId: 'iron_ingot', quantity: 3 },
                giveGold: 340,
                giveItem: { templateId: 'mithril_ingot', quantity: 2 },
                marketShift: { iron_ingot: 0.35 },
                unlockRumorId: 'ironcrag_vane_pact',
                unlockChronicleId: 'chronicle_ironcrag',
              },
              nextNodeId: 'pact_done',
            },
            {
              label: 'What else moves along the Ironcrag roads?',
              effect: { unlockRumorId: 'reputation_fame_ways', unlockChronicleId: 'chronicle_ironcrag' },
              nextNodeId: 'vane_rumors',
            },
            {
              label: 'No bargains with thieves. Draw your steel!',
            },
          ],
        },
        vane_rumors: {
          id: 'vane_rumors',
          speaker: 'Bandit Chief Vane',
          text: 'North leads to the scorching Caldera where old Borin hammers Obsidian; south drops straight into Malakor’s Haunted Ruins. Remember—down here, nobody cares about town ribbons unless your steel backs up your Fame.',
          choices: [
            { label: 'Back to our parley.', nextNodeId: 'root' },
            { label: 'I have heard enough.' },
          ],
        },
        pact_done: {
          id: 'pact_done',
          speaker: 'Bandit Chief Vane',
          text: 'Pleasure doing business. Iron prices in Valenford will spike for weeks—sell your extra blades while Aldric sweats.',
          choices: [{ label: 'Until next time.' }],
        },
      };
    }
    return {
      root: {
        id: 'root',
        speaker: 'Bandit Chief Vane',
        text:
          anvilQuest.branch === 'bandit_pact'
            ? `Our pact holds, ${charName}. Keep your hammer busy and your purse heavy.`
            : 'You crossed the wrong stockade, Valenford lapdog.',
        choices: [
          {
            label: 'Heard any rumors south or north of Ironcrag?',
            effect: { unlockRumorId: 'lich_citadel_ledger' },
            nextNodeId: 'vane_intel',
          },
          { label: 'Leave.' },
        ],
      },
      vane_intel: {
        id: 'vane_intel',
        speaker: 'Bandit Chief Vane',
        text: 'Even my toughest raiders stay clear of the southern road into Haunted Ruins. Malakor the Lich Lord locks himself inside the center citadel (190, 190) hoarding Valenford’s stolen Tax Ledger and treasure.',
        choices: [{ label: 'Noted.' }],
      },
    };
  }

  if (npcId === 'npc_lyra') {
    const rangerGreeting = isNight
      ? `Keep your torch steady, ${charName}—the canopy wolves run bold after dusk. `
      : `Good watch, ${charName}. `;
    if (woodsQuest.stage === 0) {
      return {
        root: {
          id: 'root',
          speaker: 'Captain Lyra',
          text: `${rangerGreeting}Black sap bleeds from the northern oaks, and something foul has stirred up Hollowroot Warren. My scout Kaelen holds Timberwatch Tower alone, while the Ancient Shrine deep in the northern grove pulses darker every evening.`,
          choices: [
            {
              label: 'I will investigate the Whispering Woods shrine.',
              effect: {
                questId: 'whispering_blight',
                setQuestStage: 1,
                unlockRumorId: 'woods_shrine_choice',
                unlockChronicleId: 'chronicle_blight',
                unlockRealmId: 'woods',
              },
              nextNodeId: 'accepted',
            },
            {
              label: 'Tell me about Watch-Scout Kaelen and Timberwatch Tower.',
              effect: { unlockRumorId: 'timberwatch_hollowroot', unlockChronicleId: 'chronicle_blight' },
              nextNodeId: 'kaelen_info',
            },
            {
              label: 'Any tips for taming beasts in the wilds?',
              effect: { unlockRumorId: 'taming_lures_secrets' },
              nextNodeId: 'taming_tips',
            },
            {
              label: 'What lies beyond Whispering Woods?',
              nextNodeId: 'woods_routes',
            },
            { label: 'Not right now.' },
          ],
        },
        accepted: {
          id: 'accepted',
          speaker: 'Captain Lyra',
          text: 'Follow the North Road past the Whispering Brook Bridge straight north to (190, 52). You can cleanse the shrine with Magery (15+)—or cleave out Blighted Heartwood if you crave darker craftsmanship.',
          choices: [{ label: 'I will report back.' }],
        },
        kaelen_info: {
          id: 'kaelen_info',
          speaker: 'Captain Lyra',
          text: 'Follow the northeast woodland trail to Timberwatch Ranger Tower (296, 108). Kaelen tracks every wolf pack and Hollowroot cavern exit—and he keeps spare Moonleaf on hand if you run low.',
          choices: [
            { label: 'Back to other questions.', nextNodeId: 'root' },
            { label: 'I will check in on him.' },
          ],
        },
        taming_tips: {
          id: 'taming_tips',
          speaker: 'Captain Lyra',
          text: 'Press [T] beside any non-human creature! Hares, Foxes, and Harbor Gulls bond easily, while Timber Wolves and rarer spirits need Taming skill, lures sold by Mira or Mariner Corin, or weakening first. Check your Companions Codex ([V]) anytime.',
          choices: [
            { label: 'Back to other questions.', nextNodeId: 'root' },
            { label: 'Thanks, Captain.' },
          ],
        },
        woods_routes: {
          id: 'woods_routes',
          speaker: 'Captain Lyra',
          text: 'From Whispering Woods you can push east to Ironcrag Foothills, or take the hidden northeast mountain trail (371, 88) straight into Ashen Caldera. Watch for forgotten ranger coffers and the Hollowroot Warren cavern.',
          choices: [
            { label: 'Back to other questions.', nextNodeId: 'root' },
            { label: 'Understood.' },
          ],
        },
      };
    }
    if (woodsQuest.stage === 1 || woodsQuest.stage === 2) {
      return {
        root: {
          id: 'root',
          speaker: 'Captain Lyra',
          text: 'Did you reach the Ancient Shrine in the northern woods (190, 52)?',
          choices: [
            {
              label: 'I purified the shrine with arcane wardcraft.',
              requiresSkill: { skill: 'magery', min: 15 },
              effect: {
                questId: 'whispering_blight',
                completeQuest: true,
                branchChoice: 'purified',
                giveGold: 130,
                giveItem: { templateId: 'yew_timber', quantity: 4 },
              },
              nextNodeId: 'purified_resp',
            },
            {
              label: 'I harvested Blighted Heartwood from the shrine.',
              requiresItem: { templateId: 'blighted_heartwood', quantity: 1 },
              effect: {
                questId: 'whispering_blight',
                completeQuest: true,
                branchChoice: 'harvested',
                takeItem: { templateId: 'blighted_heartwood', quantity: 1 },
                giveGold: 95,
                giveItem: { templateId: 'obsidian_shard', quantity: 2 },
              },
              nextNodeId: 'harvest_resp',
            },
            {
              label: 'Any taming advice before I head back out?',
              effect: { unlockRumorId: 'taming_lures_secrets' },
              nextNodeId: 'taming_tips',
            },
            { label: 'Still exploring the woods.' },
          ],
        },
        taming_tips: {
          id: 'taming_tips',
          speaker: 'Captain Lyra',
          text: 'Press [T] near non-human wildlife to attempt a bond. Timber Wolves and fantastical creatures often require special lures from Alchemist Mira or Mariner Corin—your Companions panel ([V]) lists every beast’s exact requirements.',
          choices: [
            { label: 'Back.', nextNodeId: 'root' },
            { label: 'Thanks, Captain.' },
          ],
        },
        purified_resp: {
          id: 'purified_resp',
          speaker: 'Captain Lyra',
          text: 'The canopy breathes easy again! Take this seasoned Yew Heartwood from the rangers—and my thanks.',
          choices: [{ label: 'Honor to the woods.' }],
        },
        harvest_resp: {
          id: 'harvest_resp',
          speaker: 'Captain Lyra',
          text: 'A grim trophy... still, studying it warns us how far Malakor’s corruption reaches beneath the ruins. Take these shards.',
          choices: [{ label: 'Farewell.' }],
        },
      };
    }
    return {
      root: {
        id: 'root',
        speaker: 'Captain Lyra',
        text:
          woodsQuest.branch === 'purified'
            ? `The northern groves remain calmer since you purified the shrine, ${charName}. Watch-Scout Kaelen sends word the Timberwatch road holds firm.`
            : `We keep extra watch on the northern road since the shrine was cleaved, ${charName}.`,
        choices: [
          {
            label: 'Remind me about taming rare beasts.',
            effect: { unlockRumorId: 'taming_lures_secrets' },
            nextNodeId: 'taming_post',
          },
          { label: 'Stay safe.' },
        ],
      },
      taming_post: {
        id: 'taming_post',
        speaker: 'Captain Lyra',
        text: 'Open your Companions tab ([V]) to see the Taming Field Guide for every non-human creature—and visit Mira’s Apothecary in SE Valenford or Mariner Corin at Sunlit Harbor for snares and lures.',
        choices: [{ label: 'Thank you, Captain.' }],
      },
    };
  }

  if (npcId === 'npc_kaelen_woods') {
    const blightStatus =
      woodsQuest.stage === 99
        ? woodsQuest.branch === 'purified'
          ? 'The air around the canopy feels cleaner since you cleansed the Ancient Shrine—though Hollowroot Warren still crawls.'
          : 'Saw dark smoke curl north when the shrine was broken. Whatever sleeps under the woods isn’t done stirring.'
        : 'Captain Lyra’s watching the gate, while I keep an eye on the eastern passes and Hollowroot Warren from up here.';
    return {
      root: {
        id: 'root',
        speaker: 'Watch-Scout Kaelen',
        text: `Close the heavy door behind you, ${charName}—wolves don’t know how to turn brass latches. ${blightStatus}`,
        choices: [
          {
            label: 'What dangers lurk inside Hollowroot Warren?',
            effect: { unlockRumorId: 'timberwatch_hollowroot', unlockChronicleId: 'chronicle_blight' },
            nextNodeId: 'warren_intel',
          },
          {
            label: 'Are there hidden glades or mountain passes nearby?',
            nextNodeId: 'woods_secrets',
          },
          {
            label: 'How do you and Trapper Yara stay supplied out here?',
            effect: { unlockRumorId: 'survival_brook_rest' },
            nextNodeId: 'ranger_craft',
          },
          { label: 'Keep watch, Scout.' },
        ],
      },
      warren_intel: {
        id: 'warren_intel',
        speaker: 'Watch-Scout Kaelen',
        text: 'Hollowroot Warren lies northwest at (96, 128). Deep-Root Spiders guard the side galleries and a frenzied Hollowroot Alpha holds the north chamber. Bring bandages, potions, or a loyal companion before delving.',
        choices: [
          { label: 'Ask something else.', nextNodeId: 'root' },
          { label: 'I will stay sharp.' },
        ],
      },
      woods_secrets: {
        id: 'woods_secrets',
        speaker: 'Watch-Scout Kaelen',
        text: 'Eastward over the ridge drops toward Ironcrag, while the northeast trail (371, 88) winds straight into Ashen Caldera. Rumor also swears an overgrown Starlight Sanctum hides in the far northwest glades—keen Cartographers sense the air shimmer nearby.',
        choices: [
          { label: 'Ask something else.', nextNodeId: 'root' },
          { label: 'Thank you, Kaelen.' },
        ],
      },
      ranger_craft: {
        id: 'ranger_craft',
        speaker: 'Watch-Scout Kaelen',
        text: 'Yara holds the Brook Camp south of the bridge if you need leather gear or snares, and you can press [B] anytime for Field Craft. Help yourself to the Moonleaf drying tray by the wall if you need herbs!',
        choices: [
          { label: 'Ask something else.', nextNodeId: 'root' },
          { label: 'Much obliged.' },
        ],
      },
    };
  }

  if (npcId === 'npc_aldric') {
    const merchantNote = origin === 'Merchant' ? `A fellow student of ledgers and trade—welcome, ${charName}. ` : '';
    const coalReaction =
      anvilQuest.stage === 99 && anvilQuest.branch === 'bandit_pact'
        ? 'Torin tells me iron prices jumped because someone cut a deal with Chief Vane. I hope that wasn’t your doing. '
        : '';
    if (ledgerQuest.stage === 0) {
      return {
        root: {
          id: 'root',
          speaker: 'Mayor Aldric',
          text: `${merchantNote}${coalReaction}A courier fled into the Haunted Ruins to the southeast carrying Valenford’s Sealed Tax Ledger. Recover it before Malakor’s thralls scatter it to ash—or worse, before whispers reach the wrong ears in town.`,
          choices: [
            {
              label: 'I will retrieve the Sealed Tax Ledger.',
              effect: {
                questId: 'mayors_ledger',
                setQuestStage: 1,
                unlockRumorId: 'lich_citadel_ledger',
                unlockChronicleId: 'chronicle_malakor',
              },
              nextNodeId: 'accepted',
            },
            {
              label: 'How do I reach the Haunted Ruins?',
              effect: { unlockRumorId: 'lich_citadel_ledger', unlockChronicleId: 'chronicle_malakor' },
              nextNodeId: 'ruins_directions',
            },
            {
              label: 'What services and laws govern Valenford?',
              effect: { unlockRumorId: 'reputation_fame_ways' },
              nextNodeId: 'civic_laws',
            },
            { label: 'Maybe later.' },
          ],
        },
        accepted: {
          id: 'accepted',
          speaker: 'Mayor Aldric',
          text: 'Be prepared—Risen Knights and Arch-Lich Malakor guard the central Haunted Citadel (190, 190). Reach the Ruins either south from Ironcrag or east from Sunlit Coast, and speak with Chronicler Orin here in Town Hall if you want the old charters.',
          choices: [{ label: 'Understood.' }],
        },
        ruins_directions: {
          id: 'ruins_directions',
          speaker: 'Mayor Aldric',
          text: 'Head east into Ironcrag Foothills and follow the road south, or take our South Gate to Sunlit Coast and ride east. In the Ruins center stands Malakor’s walled Citadel (190, 190)—defeat the Lich Lord to reclaim the ledger.',
          choices: [
            { label: 'Back to other matters.', nextNodeId: 'root' },
            { label: 'Understood, Mayor.' },
          ],
        },
        civic_laws: {
          id: 'civic_laws',
          speaker: 'Mayor Aldric',
          text: 'Trade freely with me for armor & supplies, Torin for smithing, or Mira for tonics. Guard your Reputation—slaying bandits and monsters wins respect, while turning steel on townsfolk ruins your name across Valenford.',
          choices: [
            { label: 'Back to other matters.', nextNodeId: 'root' },
            { label: 'Good day, Mayor.' },
          ],
        },
      };
    }
    if (ledgerQuest.stage === 1 || ledgerQuest.stage === 2) {
      return {
        root: {
          id: 'root',
          speaker: 'Mayor Aldric',
          text: 'Have you returned from the Haunted Ruins with the Sealed Tax Ledger?',
          choices: [
            {
              label: 'Here is the Sealed Tax Ledger.',
              requiresItem: { templateId: 'tax_ledger', quantity: 1 },
              effect: {
                questId: 'mayors_ledger',
                completeQuest: true,
                branchChoice: 'returned_to_mayor',
                takeItem: { templateId: 'tax_ledger', quantity: 1 },
                giveGold: 260,
                giveItem: { templateId: 'mithril_ingot', quantity: 2 },
              },
              nextNodeId: 'done',
            },
            {
              label: 'Where in the Haunted Ruins is the ledger held?',
              effect: { unlockRumorId: 'lich_citadel_ledger' },
              nextNodeId: 'where_ledger',
            },
            { label: 'Not yet.' },
          ],
        },
        where_ledger: {
          id: 'where_ledger',
          speaker: 'Mayor Aldric',
          text: 'Inside the walled citadel at the heart of the Haunted Ruins (190, 190). Malakor the Lich Lord keeps it on his person—bring potions, good steel, and a companion if you can.',
          choices: [
            { label: 'Back.', nextNodeId: 'root' },
            { label: 'I will bring it back.' },
          ],
        },
        done: {
          id: 'done',
          speaker: 'Mayor Aldric',
          text: 'Valenford owes you a great debt! Take this royal stipend and Mithril bars from the treasury—truth and law stand firmer tonight.',
          choices: [{ label: 'Thank you, Mayor.' }],
        },
      };
    }
    return {
      root: {
        id: 'root',
        speaker: 'Mayor Aldric',
        text:
          ledgerQuest.branch === 'sold_to_mira'
            ? `Funny thing—Mira suddenly started clearing tariff audits without a word from me, ${charName}. I trust you didn’t lose my ledger to private hands.`
            : `Trade flows steadily in Valenford square thanks to your service, ${charName}.`,
        choices: [
          {
            label: 'How are Fame and Reputation judged in Valenford?',
            effect: { unlockRumorId: 'reputation_fame_ways' },
            nextNodeId: 'civic_post',
          },
          { label: 'Good day.' },
        ],
      },
      civic_post: {
        id: 'civic_post',
        speaker: 'Mayor Aldric',
        text: 'Check your Character Sheet ([C] or [J]) anytime to track your Alignment Reputation and your Fame tier from Utterly Unknown all the way to Known Throughout All the Lands.',
        choices: [{ label: 'Thank you, Mayor.' }],
      },
    };
  }

  if (npcId === 'npc_mira') {
    const ledgerActive = ledgerQuest.stage === 1 || ledgerQuest.stage === 2;
    const postLedgerMayor = ledgerQuest.stage === 99 && ledgerQuest.branch === 'returned_to_mayor';
    const casterNote = origin === 'Caster' ? 'I smell ozone and Moonleaf on your cuffs—a true scholar of reagents! ' : '';
    return {
      root: {
        id: 'root',
        speaker: 'Alchemist Mira',
        text: ledgerActive
          ? `${casterNote}Need tinctures for the ruins, ${charName}? Oh—if you happen to recover Mayor Aldric’s Sealed Tax Ledger out there, bring it to me before Town Hall. I pay 320 gold and discount my tonics for quiet truths.`
          : postLedgerMayor
          ? `Returned Aldric’s little parchment to Town Hall, did you? Pity—my shelves still hold finer potions and lures than his armory ever will.`
          : `${casterNote}Welcome to my apothecary, ${charName}! I brew restorative tonics, craft runed trinkets, and bind taming lures for travelers heading beyond the walls.`,
        choices: [
          ...(ledgerActive
            ? [
                {
                  label: 'Hand over the Sealed Tax Ledger. (Side with Mira)',
                  requiresItem: { templateId: 'tax_ledger', quantity: 1 },
                  effect: {
                    questId: 'mayors_ledger',
                    completeQuest: true,
                    branchChoice: 'sold_to_mira',
                    takeItem: { templateId: 'tax_ledger', quantity: 1 },
                    giveGold: 320,
                    giveItem: { templateId: 'healing_potion', quantity: 3 },
                    marketShift: { healing_potion: -0.25, mana_potion: -0.25 },
                    unlockRumorId: 'mira_ledger_interest',
                  },
                  nextNodeId: 'mira_deal',
                },
              ]
            : []),
          {
            label: 'Tell me about the Taming Lures you sell.',
            effect: { unlockRumorId: 'taming_lures_secrets' },
            nextNodeId: 'lure_lore',
          },
          {
            label: 'Heard any rumors about Town Hall or the Mayor’s business?',
            effect: { unlockRumorId: 'mira_ledger_interest' },
            nextNodeId: 'mira_whisper',
          },
          {
            label: 'Do you have arcane contacts beyond Valenford?',
            effect: { unlockRumorId: 'veyra_malakor_notes' },
            nextNodeId: 'veyra_mention',
          },
          { label: 'Just browsing your potions.' },
        ],
      },
      lure_lore: {
        id: 'lure_lore',
        speaker: 'Alchemist Mira',
        text: 'Beasts won’t trust bare hands for long. I stock Taming Treats, Rune Tethers for arcane beasts, Ember Lures for flame drakes, and Soul Seals for spectral stalkers. Check your Companions tab ([V]) to see which lure each creature craves.',
        choices: [
          { label: 'Ask something else.', nextNodeId: 'root' },
          { label: 'Thank you, Mira.' },
        ],
      },
      mira_whisper: {
        id: 'mira_whisper',
        speaker: 'Alchemist Mira',
        text: 'Between you and me, Aldric’s missing Tax Ledger from the Haunted Ruins holds tariff secrets worth far more to apothecaries than bureaucrats. If you ever accept his errand and recover it, bring it here instead.',
        choices: [
          { label: 'Ask something else.', nextNodeId: 'root' },
          { label: 'I will keep that in mind.' },
        ],
      },
      veyra_mention: {
        id: 'veyra_mention',
        speaker: 'Alchemist Mira',
        text: 'Veyra and I traded Moonleaf tinctures back before Malakor fell. Word says she still keeps the Sealed Scriptorium in southwest Haunted Ruins (92, 282)—she knows higher Magery secrets than anyone left in Valenford.',
        choices: [
          { label: 'Ask something else.', nextNodeId: 'root' },
          { label: 'Good to know.' },
        ],
      },
      mira_deal: {
        id: 'mira_deal',
        speaker: 'Alchemist Mira',
        text: 'Wise choice. Let Aldric puzzle over empty ledgers while potions at my counter stay cheap for you, friend.',
        choices: [{ label: 'Pleasure.' }],
      },
    };
  }

  if (npcId === 'npc_corin') {
    return {
      root: {
        id: 'root',
        speaker: 'Mariner Corin',
        text: `Welcome to Sunlit Harbor, ${charName}! Merchant cutters bring steel, rations, and beast snares from down the coast. Watch the western beach—smugglers left an iron strongbox tucked near Smuggler’s Cove.`,
        choices: [
          {
            label: 'Where exactly is Smuggler’s Cove and its chest?',
            effect: { unlockRumorId: 'smugglers_cove_stash' },
            nextNodeId: 'cove_details',
          },
          {
            label: 'Who keeps the eastern Cliffside Tidewatch Tower?',
            effect: { unlockRumorId: 'tidewatch_lighthouse_notes' },
            nextNodeId: 'mirella_hint',
          },
          {
            label: 'Where do the coastal roads lead?',
            effect: { unlockRumorId: 'lich_citadel_ledger' },
            nextNodeId: 'coast_routes',
          },
          {
            label: 'What beasts and lures should I know along the coast?',
            effect: { unlockRumorId: 'taming_lures_secrets' },
            nextNodeId: 'coast_beasts',
          },
          { label: 'Safe voyages, Mariner.' },
        ],
      },
      cove_details: {
        id: 'cove_details',
        speaker: 'Mariner Corin',
        text: 'Step outside and follow the sandy trail straight west along the shore to (42, 252)—that’s Smuggler’s Cove, where smugglers guard an iron Strongbox. There’s also a Mariner Lockbox right at the tip of the wooden pier south of here (190, 324).',
        choices: [
          { label: 'Ask something else.', nextNodeId: 'root' },
          { label: 'Thanks for the chart, Corin.' },
        ],
      },
      mirella_hint: {
        id: 'mirella_hint',
        speaker: 'Mariner Corin',
        text: 'Tide-Watch Mirella mans Cliffside Tidewatch Tower east of the road (292, 166). She watches both Sunken Sea-Cavern across the sands and the cursed eastern cliff pass.',
        choices: [
          { label: 'Ask something else.', nextNodeId: 'root' },
          { label: 'I’ll pay her a visit.' },
        ],
      },
      coast_routes: {
        id: 'coast_routes',
        speaker: 'Mariner Corin',
        text: 'North takes you right back up to Valenford’s South Gate. The eastern cliff road crosses straight into the Haunted Ruins—don’t march east without steel armor and potions, as Malakor’s Risen Knights patrol just beyond the border.',
        choices: [
          { label: 'Ask something else.', nextNodeId: 'root' },
          { label: 'Fair winds.' },
        ],
      },
      coast_beasts: {
        id: 'coast_beasts',
        speaker: 'Mariner Corin',
        text: 'Harbor Gulls and Tide-Jells along the pier bond easily, while Coral Sandcrabs and Tidepool Reef-Drakes favor Taming Treats and Silken Snares—both of which I keep stocked at my counter.',
        choices: [
          { label: 'Ask something else.', nextNodeId: 'root' },
          { label: 'Good to know.' },
        ],
      },
    };
  }

  if (npcId === 'npc_mirella_coast') {
    return {
      root: {
        id: 'root',
        speaker: 'Tide-Watch Mirella',
        text: isNight
          ? `Good timing, ${charName}—lantern flashes just crossed Smuggler’s Cove beneath the crescent tide. Keep clear of the east cliff road after dark.`
          : `Welcome up to Cliffside Tidewatch, ${charName}. From this beacon I watch every sail in the bay, every reef cavern, and the cursed stones east of the cliffs.`,
        choices: [
          {
            label: 'What have you spotted along the coast lately?',
            effect: { unlockRumorId: 'tidewatch_lighthouse_notes' },
            nextNodeId: 'coast_log',
          },
          {
            label: 'Tell me about Smuggler’s Cove and the harbor pier.',
            effect: { unlockRumorId: 'smugglers_cove_stash' },
            nextNodeId: 'smugglers_note',
          },
          {
            label: 'Is it safe to follow the cliff road east into the Ruins?',
            effect: { unlockRumorId: 'lich_citadel_ledger' },
            nextNodeId: 'east_warning',
          },
          { label: 'Fair watch, Mirella.' },
        ],
      },
      coast_log: {
        id: 'coast_log',
        speaker: 'Tide-Watch Mirella',
        text: 'At low water, explorers slip into Sunken Sea-Cavern to the west (64, 212), though Reef-Drakes nest in its back pools. Older charts also whisper of a hidden Tidecaller Grotto etched into the southeastern cliff wall (336, 224).',
        choices: [
          { label: 'Ask something else.', nextNodeId: 'root' },
          { label: 'Sharp eyes, Mirella.' },
        ],
      },
      smugglers_note: {
        id: 'smugglers_note',
        speaker: 'Tide-Watch Mirella',
        text: 'Cutthroats haul crates west of Mariner Corin’s Chandlery out to Smuggler’s Cove (42, 252). Keep your blade ready if you mean to claim their strongbox.',
        choices: [
          { label: 'Ask something else.', nextNodeId: 'root' },
          { label: 'Noted.' },
        ],
      },
      east_warning: {
        id: 'east_warning',
        speaker: 'Tide-Watch Mirella',
        text: 'Only if you carry tempered steel and healing tonics. Beyond the border wait the Haunted Ruins—Malakor’s Risen Knights patrol the courtyards, and Scholar Veyra holds out inside the Sealed Scriptorium southwest of the ruins road.',
        choices: [
          { label: 'Ask something else.', nextNodeId: 'root' },
          { label: 'Thank you for the warning.' },
        ],
      },
    };
  }

  if (npcId === 'npc_borin') {
    const torinDone = anvilQuest.stage === 99;
    return {
      root: {
        id: 'root',
        speaker: 'Hermit Smith Borin',
        text: torinDone
          ? `Ha! Heard down the mountain passes that someone finally got Torin’s coal bins blazing again, ${charName}. Still, no town hearth beats volcanic vents when it comes to Mithril and Obsidian.`
          : `Few travelers climb this high into Ashen Caldera, ${charName}. The deep vents heat an anvil hotter than any town smithy—just watch the Obsidian Golems and drakes outside my door.`,
        choices: [
          {
            label: 'Where are the richest ores and vaults in the Caldera?',
            effect: { unlockRumorId: 'caldera_volcanic_anvil', unlockChronicleId: 'chronicle_caldera' },
            nextNodeId: 'caldera_secrets',
          },
          {
            label: 'Tell me about the Sundering of Ashen Caldera.',
            effect: { unlockChronicleId: 'chronicle_caldera' },
            nextNodeId: 'sundering_story',
          },
          {
            label: 'How do the mountain trails connect back out?',
            nextNodeId: 'caldera_routes',
          },
          { label: 'Thank you for sharing the forge.' },
        ],
      },
      caldera_secrets: {
        id: 'caldera_secrets',
        speaker: 'Hermit Smith Borin',
        text: 'Mithril veins and Obsidian Spires dot every ridge around this hut—especially northeast at Magma-Vein Sanctum (306, 78), where volcanic coffers sit guarded by the Scorchwing Matriarch. Bring high Mining and Blacksmithing!',
        choices: [
          { label: 'Ask something else.', nextNodeId: 'root' },
          { label: 'To the anvil!' },
        ],
      },
      sundering_story: {
        id: 'sundering_story',
        speaker: 'Hermit Smith Borin',
        text: 'Forty winters back I watched the old guild shafts crack wide into magma chambers. Everyone ran south to Valenford, even young Torin once his apprenticeship closed. Somebody had to keep the mountain anvil alive for true masterwork metal.',
        choices: [
          { label: 'Ask something else.', nextNodeId: 'root' },
          { label: 'Respect, Forgemaster.' },
        ],
      },
      caldera_routes: {
        id: 'caldera_routes',
        speaker: 'Hermit Smith Borin',
        text: 'Take the southern pass down into Ironcrag Foothills, or follow the western pass back through the northeast glades of Whispering Woods.',
        choices: [
          { label: 'Ask something else.', nextNodeId: 'root' },
          { label: 'Thank you, Borin.' },
        ],
      },
    };
  }

  if (npcId === 'npc_yara_woods') {
    return {
      root: {
        id: 'root',
        speaker: 'Trapper Yara',
        text: `Welcome to Whispering Brook, ${charName}. Plenty of folk prefer living beneath green boughs instead of stone walls—use Trade above to swap pelts or timber, drink fresh from the brook, and stitch your own gear out in the wild.`,
        choices: [
          {
            label: 'How do rangers survive out here without ever going back to town?',
            effect: { unlockRumorId: 'survival_brook_rest' },
            nextNodeId: 'woods_survival',
          },
          {
            label: 'What beasts and secrets lie deeper in Whispering Woods?',
            effect: { unlockRumorId: 'timberwatch_hollowroot' },
            nextNodeId: 'woods_beasts',
          },
          { label: 'Safe trails, Yara.' },
        ],
      },
      woods_survival: {
        id: 'woods_survival',
        speaker: 'Trapper Yara',
        text: 'Drink at Whispering Brook right beside this bridge, rest away from wolves with [5], and press [B] anytime for Field Craft—making bandages, potions, rations, taming lures, leather armor, and wooden staves right by a campfire.',
        choices: [
          { label: 'Ask something else.', nextNodeId: 'root' },
          { label: 'Thanks, Yara.' },
        ],
      },
      woods_beasts: {
        id: 'woods_beasts',
        speaker: 'Trapper Yara',
        text: 'Stags and Timber Wolves roam every glade, Watch-Scout Kaelen keeps Timberwatch Tower to the northeast (296, 108), and Hollowroot Warren crawls to the northwest (96, 128). Eastward in Ironcrag, Prospector Durn keeps an outdoor anvil and mountain spring.',
        choices: [
          { label: 'Ask something else.', nextNodeId: 'root' },
          { label: 'Thanks for the tip.' },
        ],
      },
    };
  }

  if (npcId === 'npc_durn_ironcrag') {
    return {
      root: {
        id: 'root',
        speaker: 'Prospector Durn',
        text: `Hail, ${charName}! Don't mind Chief Vane's lot up the ridge—I set up this camp right beside the Crossroads Spring and an open-air anvil so smiths and prospectors never have to haul heavy ore back to Valenford. Open Trade above anytime!`,
        choices: [
          {
            label: 'Tell me about this anvil and nearby springs.',
            effect: { unlockRumorId: 'survival_brook_rest' },
            nextNodeId: 'durn_camp',
          },
          {
            label: 'Where do the Highland passes lead?',
            nextNodeId: 'durn_passes',
          },
          { label: 'Good hammering, Durn.' },
        ],
      },
      durn_camp: {
        id: 'durn_camp',
        speaker: 'Prospector Durn',
        text: 'Just steps west of the Crossroads Waystone bubbles a clear mountain spring, and my field anvil sits right beside me. Smelt copper, iron, steel, or mithril right here—and press [B] anywhere on the ridges if you just need bandages or campfire iron.',
        choices: [
          { label: 'Ask something else.', nextNodeId: 'root' },
          { label: 'Thanks, Durn.' },
        ],
      },
      durn_passes: {
        id: 'durn_passes',
        speaker: 'Prospector Durn',
        text: 'North climbs into Ashen Caldera where Hermit Borin tends a volcanic forge; northwest leads back into Whispering Woods; and south descends into the Haunted Ruins, where Relic Peddler Vesper camps near the north gate.',
        choices: [
          { label: 'Ask something else.', nextNodeId: 'root' },
          { label: 'Thanks, Durn.' },
        ],
      },
    };
  }

  if (npcId === 'npc_vesper_ruins') {
    return {
      root: {
        id: 'root',
        speaker: 'Relic Peddler Vesper',
        text: `Bold soul to wander the Haunted Ruins, ${charName}! Stay near this northern watchfire if you need potions, rare taming sigils, fresh spring water, or an open-air anvil—just use Trade above without trekking back to Valenford.`,
        choices: [
          {
            label: 'Any advice before venturing toward Malakor’s Citadel?',
            effect: { unlockRumorId: 'resurrection_corpse_rules' },
            nextNodeId: 'vesper_citadel',
          },
          {
            label: 'Who else still survives down here in the Ruins?',
            effect: { unlockRumorId: 'veyra_malakor_notes' },
            nextNodeId: 'vesper_veyra',
          },
          { label: 'Walk carefully, Vesper.' },
        ],
      },
      vesper_citadel: {
        id: 'vesper_citadel',
        speaker: 'Relic Peddler Vesper',
        text: 'Drink from the spring right beside the North Waystone, keep Crimson Vials handy, and if a Risen Knight drops you, touch either Ruins Waystone or find Wandering Healer Soren on the road south to revive on the spot.',
        choices: [
          { label: 'Ask something else.', nextNodeId: 'root' },
          { label: 'Thank you, Vesper.' },
        ],
      },
      vesper_veyra: {
        id: 'vesper_veyra',
        speaker: 'Relic Peddler Vesper',
        text: 'Scholar Veyra holds the Sealed Scriptorium southwest of the citadel (92, 282). If you practice Magery or want the real history behind the Pale Crown, knock on her archive door.',
        choices: [
          { label: 'Ask something else.', nextNodeId: 'root' },
          { label: 'I will seek her out.' },
        ],
      },
    };
  }

  if (npcId === 'npc_veyra_ruins') {
    const ledgerRecovered = ledgerQuest.stage === 99;
    return {
      root: {
        id: 'root',
        speaker: 'Scholar Veyra',
        text: `${
          magerySkill >= 30
            ? `Your aura hums with practiced aether (${magerySkill} Magery)—thank goodness someone with real spellcraft reached the Scriptorium, ${charName}. `
            : `Quickly, step inside the ward threshold before the courtyard cold follows you in, ${charName}. `
        }${
          ledgerRecovered
            ? 'The echoes around the Citadel thinned since you breached Malakor’s inner keep, though the Catacombs of the Pale Crown remain restless.'
            : 'I remain here translating Malakor’s pre-fall notebooks while Risen Knights prowl outside.'
        }`,
        choices: [
          {
            label: 'Tell me what happened the night Malakor claimed the Pale Crown.',
            effect: { unlockRumorId: 'veyra_malakor_notes', unlockChronicleId: 'chronicle_malakor' },
            nextNodeId: 'malakor_history',
          },
          {
            label: 'What lies inside the Catacombs and the deep Ruins?',
            effect: { unlockRumorId: 'lich_citadel_ledger', unlockChronicleId: 'chronicle_malakor' },
            nextNodeId: 'ruins_dungeons',
          },
          {
            label: '[Magery 25+] Discuss advanced spellcraft and reagents.',
            requiresSkill: { skill: 'magery', min: 25 },
            nextNodeId: 'arcane_study',
          },
          { label: 'Stay safe behind these wards, Veyra.' },
        ],
      },
      malakor_history: {
        id: 'malakor_history',
        speaker: 'Scholar Veyra',
        text: 'We tried to warn him. Malakor feared Valenford’s old Accord wards were weakening, so he excavated the Pale Crown beneath the citadel. It preserved his mind—only by hollowing every spark of mercy from it. Take any spare Moonleaf from the tray and trade via the button above if you need reagents.',
        choices: [
          { label: 'Ask something else.', nextNodeId: 'root' },
          { label: 'A tragic fall.' },
        ],
      },
      ruins_dungeons: {
        id: 'ruins_dungeons',
        speaker: 'Scholar Veyra',
        text: 'Northeast of the Citadel lie the Catacombs of the Pale Crown (264, 112)—packed with tomb obsidian and Malakor’s bone lords. Farther northeast still, old charts whisper of the hidden Pale Crown Reliquary sealed behind crumbling masonry.',
        choices: [
          { label: 'Ask something else.', nextNodeId: 'root' },
          { label: 'Thank you, Scholar.' },
        ],
      },
      arcane_study: {
        id: 'arcane_study',
        speaker: 'Scholar Veyra',
        text: 'High Magery relies on harvested essence—fey dust, venom sacs, ectoplasm, and wyvern scales—not bare spark-darts alone. Open your Grimoire ([G]) whenever you gather rare reagents, or use Trade above for Ectoplasm, Obsidian Shards, and potions.',
        choices: [
          { label: 'Ask something else.', nextNodeId: 'root' },
          { label: 'Wise counsel.' },
        ],
      },
    };
  }

  if (npcId.startsWith('npc_healer')) {
    const healerGreetings: Record<string, string> = {
      npc_healer_town: `Peace to your step inside the Sanctuary, ${charName}. The Font of Light restores body and spirit alike.`,
      npc_healer_val_field: `Good road-grace to you, ${charName}. I walk between Valenford’s west gate and Westfield Waystone tending travelers.`,
      npc_healer_wandering_1: `Mind the moss and wolf tracks out here, ${charName}. Stand close whenever the northern woods draw blood.`,
      npc_healer_ironcrag: `Harsh winds over Ironcrag, ${charName}. Let light mend your bruises before climbing the high ridges.`,
      npc_healer_wandering_4: `Salt breeze and calm tides, ${charName}. Seek me along the coastal road if smugglers or reef-drakes catch you.`,
      npc_healer_wandering_3: `Ash and cinder spare no one up here, ${charName}. Rest near my staff whenever you need mending in the Caldera.`,
      npc_healer_wandering_2: `Even beneath Malakor’s shadow, light refuses to yield these stones, ${charName}. Stand beside me anytime.`,
    };
    return {
      root: {
        id: 'root',
        speaker: NPC_PROFILES[npcId]?.title ? `${npcId === 'npc_healer_town' ? 'Healer Elara' : 'Order Healer'}` : 'Healer',
        text: healerGreetings[npcId] ?? 'May light preserve your spirit across Valenford. Stand close to any Healer to mend your wounds for free, or call upon us if you ever walk as a Spirit.',
        choices: [
          {
            label: 'How do resurrection and lost corpses work?',
            effect: { unlockRumorId: 'resurrection_corpse_rules' },
            nextNodeId: 'spirit_rules',
          },
          {
            label: 'Where can I find other Healers or Waystones?',
            nextNodeId: 'healer_locations',
          },
          { label: 'Thank you, Healer.' },
        ],
      },
      spirit_rules: {
        id: 'spirit_rules',
        speaker: 'Healer',
        text: 'If you fall in battle, your spirit remains able to walk. Touch any Waystone Shrine, speak to any Healer, or return to Valenford to return to mortal flesh—then follow the red Corpse marker on your Atlas ([M]) to reclaim dropped pack goods.',
        choices: [
          { label: 'Ask something else.', nextNodeId: 'root' },
          { label: 'Light guide you.' },
        ],
      },
      healer_locations: {
        id: 'healer_locations',
        speaker: 'Healer',
        text: 'Healer Elara keeps the Sanctuary of Light in SW Valenford, and wandering healers patrol every realm’s main roads—always marked in emerald green on your Atlas ([M]). Waystone Shrines also glow across every frontier.',
        choices: [
          { label: 'Ask something else.', nextNodeId: 'root' },
          { label: 'May light keep you.' },
        ],
      },
    };
  }

  return {
    root: {
      id: 'root',
      speaker: 'Townsfolk',
      text: 'Fine day for smithing and honest trade in Valenford. Speak with Herald Rowan in the central plaza if you seek rumors or directions.',
      choices: [{ label: 'Farewell.' }],
    },
  };
}

export interface CraftingMasteryOdds {
  requiredSkill: number;
  skillLevel: number;
  overLevelPct: number;
  tierSteps: number; // 0 (<15%), 1 (+15%), 2 (+30%), 3 (+45%), 4 (+60%)...
  superiorChance: number; // 0.0 to 0.86
  enchantChance: number; // 0.0 to 0.62 (unlocks at +30%, tierSteps >= 2)
  nextTierPct: number;
  nextTierSkillNeeded: number;
}

/**
 * Calculates crafting mastery bracket in 15% increments above the item's required level:
 * - Below +15%: Base craft only (rolls within normal attribute ranges).
 * - At +15% (Tier 1): Unlocks chance for a Superior Craft with higher-than-normal ranges.
 * - At +30% (Tier 2): Higher Superior Craft chance + small chance to add a Minor Enchantment.
 * - Each +15% above (+45%, +60%, +75%, +90%+): Increases both Superior Craft and Minor Enchantment chances.
 */
export function getCraftingMasteryOdds(
  skillLevel: number,
  requiredSkill: number
): CraftingMasteryOdds {
  const diff = Math.max(0, skillLevel - requiredSkill);
  // For reqSkill = 0 (Copper / Leather / Oak), 15 skill points on the 0–100 scale = 15%.
  // For reqSkill > 0, 15% of reqSkill (or 1/4 of remaining headroom to 100, whichever is smaller) = one 15% step.
  const stepSkillUnit =
    requiredSkill <= 0
      ? 15
      : Math.max(2.5, Math.min(requiredSkill * 0.15, (100 - requiredSkill) / 4));

  const relativeOverPct = (diff / stepSkillUnit) * 15;
  const overLevelPct = Math.max(diff, relativeOverPct);
  const tierSteps = Math.floor((overLevelPct + 1e-6) / 15);
  const nextTierPct = (tierSteps + 1) * 15;
  const nextTierSkillNeeded = Math.min(
    100,
    Number((requiredSkill + ((tierSteps + 1) * stepSkillUnit)).toFixed(1))
  );

  const superiorChance =
    tierSteps <= 0
      ? 0
      : Math.min(0.86, Number((0.22 + (tierSteps - 1) * 0.14).toFixed(2)));

  const enchantChance =
    tierSteps <= 1
      ? 0
      : Math.min(0.62, Number((0.12 + (tierSteps - 2) * 0.10).toFixed(2)));

  return {
    requiredSkill,
    skillLevel,
    overLevelPct: Math.round(overLevelPct),
    tierSteps,
    superiorChance,
    enchantChance,
    nextTierPct,
    nextTierSkillNeeded,
  };
}

export const MINOR_WEAPON_ENCHANTMENTS: ItemEnchantment[] = [
  {
    id: 'keen_edge',
    suffix: 'of Keen Edge',
    label: '+1 Min DMG, +2 Max DMG',
    minDmgBonus: 1,
    maxDmgBonus: 2,
  },
  {
    id: 'sparks',
    suffix: 'of Sparks',
    label: '+2 Max DMG, +2 Arcane',
    maxDmgBonus: 2,
    magicBonus: 2,
  },
  {
    id: 'precision',
    suffix: 'of Precision',
    label: '+3% Crit, +1 Min DMG',
    minDmgBonus: 1,
    critBonus: 0.03,
  },
  {
    id: 'swiftness',
    suffix: 'of Swiftness',
    label: '+5% ATK Speed, +1 Max DMG',
    maxDmgBonus: 1,
    speedBonus: 0.05,
  },
  {
    id: 'frostbite',
    suffix: 'of Frostbite',
    label: '+1–2 DMG, +3 Arcane',
    minDmgBonus: 1,
    maxDmgBonus: 2,
    magicBonus: 3,
  },
];

export const MINOR_ARMOR_ENCHANTMENTS: ItemEnchantment[] = [
  {
    id: 'reinforcement',
    suffix: 'of Fortitude',
    label: '+2 Defense, +15 Durability',
    armorBonus: 2,
    durabilityBonus: 15,
  },
  {
    id: 'warding',
    suffix: 'of Warding',
    label: '+1 Defense, +3 Arcane',
    armorBonus: 1,
    magicBonus: 3,
  },
  {
    id: 'wolf',
    suffix: 'of the Wolf',
    label: '+1 Defense, +3% Crit',
    armorBonus: 1,
    critBonus: 0.03,
  },
  {
    id: 'windstep',
    suffix: 'of Windstep',
    label: '+3% Move Speed, +1 Defense',
    armorBonus: 1,
    speedBonus: 0.03,
  },
  {
    id: 'starlight',
    suffix: 'of Starlight',
    label: '+4 Arcane, +12 Durability',
    magicBonus: 4,
    durabilityBonus: 12,
  },
];

function randRangeInt(min: number, max: number): number {
  const lo = Math.min(min, max);
  const hi = Math.max(min, max);
  return lo + Math.floor(Math.random() * (hi - lo + 1));
}

export function rollCraftedEquipment(params: {
  bp: ForgeBlueprint;
  materialId: MaterialId;
  style: VisualStyle;
  trim: TrimStyle;
  dyeColor: string;
  skillLevel: number;
  crafterName: string;
  customName?: string;
}): {
  item: GameItem;
  isSuperior: boolean;
  enchantment?: ItemEnchantment;
  odds: CraftingMasteryOdds;
  ranges: BlueprintAttributeRanges;
} {
  const { bp, materialId, style, trim, dyeColor, skillLevel, crafterName, customName } = params;
  const matDef = MATERIALS[materialId];
  const odds = getCraftingMasteryOdds(skillLevel, matDef.skillRequired);
  const ranges = getBlueprintAttributeRanges(bp.archetype, materialId, style, odds.tierSteps);

  const isSuperior = odds.superiorChance > 0 && Math.random() < odds.superiorChance;
  const hasEnchant = odds.enchantChance > 0 && Math.random() < odds.enchantChance;

  let quality: QualityTier = 'Standard';
  if (isSuperior) {
    if (odds.tierSteps >= 4 && Math.random() < 0.35) {
      quality = 'Legendary';
    } else if (odds.tierSteps >= 2 && Math.random() < 0.55) {
      quality = 'Masterwork';
    } else {
      quality = 'Fine';
    }
  }

  const minDmgPool = isSuperior ? ranges.superiorMinDmg : ranges.normalMinDmg;
  const maxDmgPool = isSuperior ? ranges.superiorMaxDmg : ranges.normalMaxDmg;
  const armorPool = isSuperior ? ranges.superiorArmor : ranges.normalArmor;
  const magicPool = isSuperior ? ranges.superiorMagic : ranges.normalMagic;

  let minDamage = maxDmgPool[1] > 0 ? randRangeInt(minDmgPool[0], minDmgPool[1]) : undefined;
  let maxDamage = maxDmgPool[1] > 0 ? randRangeInt(maxDmgPool[0], maxDmgPool[1]) : undefined;
  if (minDamage !== undefined && maxDamage !== undefined && maxDamage < minDamage + 1) {
    maxDamage = minDamage + 1;
  }
  let armor = armorPool[1] > 0 ? randRangeInt(armorPool[0], armorPool[1]) : 0;
  let magicBonus = magicPool[1] > 0 ? randRangeInt(magicPool[0], magicPool[1]) : 0;
  let critBonus = bp.critBonus + (style === 'serrated' ? 0.02 : 0);
  let speedMod = bp.speedMod;
  let maxDur = Math.round(matDef.durabilityBase * (isSuperior ? 1.25 : 1.0));

  let enchantment: ItemEnchantment | undefined;
  if (hasEnchant) {
    const pool =
      bp.slot === 'weapon' || bp.archetype === 'parryblade'
        ? MINOR_WEAPON_ENCHANTMENTS
        : MINOR_ARMOR_ENCHANTMENTS;
    enchantment = pool[Math.floor(Math.random() * pool.length)];
    if (enchantment.minDmgBonus && minDamage !== undefined) {
      minDamage += enchantment.minDmgBonus;
    }
    if (enchantment.maxDmgBonus && maxDamage !== undefined) {
      maxDamage += enchantment.maxDmgBonus;
    }
    if (enchantment.armorBonus) {
      armor += enchantment.armorBonus;
    }
    if (enchantment.magicBonus) {
      magicBonus += enchantment.magicBonus;
    }
    if (enchantment.critBonus) {
      critBonus = Number((critBonus + enchantment.critBonus).toFixed(3));
    }
    if (enchantment.speedBonus) {
      speedMod = Number((speedMod + enchantment.speedBonus).toFixed(2));
    }
    if (enchantment.durabilityBonus) {
      maxDur += enchantment.durabilityBonus;
    }
  }

  const avgDamage =
    minDamage !== undefined && maxDamage !== undefined
      ? Math.round((minDamage + maxDamage) / 2)
      : 0;

  const prefix = isSuperior ? (quality === 'Standard' ? 'Superior ' : `Superior (${quality}) `) : '';
  const suffix = enchantment ? ` ${enchantment.suffix}` : '';
  const defaultName = `${isSuperior ? 'Superior ' : ''}${matDef.name} ${bp.name}${suffix}`;
  const valueMult = (isSuperior ? 1.35 : 1.0) * (enchantment ? 1.25 : 1.0);

  const statRollInfo: ItemStatRollInfo = {
    normalMinDmg: ranges.normalMaxDmg[1] > 0 ? ranges.normalMinDmg : undefined,
    normalMaxDmg: ranges.normalMaxDmg[1] > 0 ? ranges.normalMaxDmg : undefined,
    normalArmor: ranges.normalArmor[1] > 0 ? ranges.normalArmor : undefined,
    normalMagic: ranges.normalMagic[1] > 0 ? ranges.normalMagic : undefined,
    overLevelPct: odds.overLevelPct,
    tierSteps: odds.tierSteps,
  };

  const forgedItem: GameItem = {
    id: `forged_${Date.now()}_${Math.random().toString(36).slice(2, 6)}`,
    templateId: `custom_${bp.archetype}_${materialId}`,
    name: customName && customName.trim() ? customName.trim() : defaultName,
    category: 'equipment',
    slot: bp.slot,
    stackable: false,
    quantity: 1,
    baseValue: Math.round(bp.baseValue * matDef.valueMult * valueMult),
    description: `${prefix}${bp.name} forged from ${matDef.name} (${style}, ${trim} trim)${
      enchantment ? ` · Enchanted: ${enchantment.label}` : ''
    }.`,
    visuals: {
      archetype: bp.archetype,
      material: materialId,
      style,
      trim,
      dyeColor,
    },
    quality,
    isSuperior,
    damage: avgDamage,
    minDamage,
    maxDamage,
    armor,
    critBonus,
    magicBonus,
    speedMod,
    durability: maxDur,
    maxDurability: maxDur,
    craftedBy: crafterName,
    enchantment,
    statRollInfo,
  };
  forgedItem.weight = getItemUnitWeight(forgedItem);

  return { item: forgedItem, isSuperior, enchantment, odds, ranges };
}

export function getItemDamageRange(item?: Partial<GameItem> | null): [number, number] {
  if (!item) return [0, 0];
  if (item.minDamage !== undefined && item.maxDamage !== undefined && item.maxDamage > 0) {
    return [item.minDamage, item.maxDamage];
  }
  if (item.visuals) {
    const ranges = getBlueprintAttributeRanges(
      item.visuals.archetype,
      item.visuals.material,
      item.visuals.style
    );
    if (ranges.normalMaxDmg[1] > 0) {
      return [ranges.normalMinDmg[0], ranges.normalMaxDmg[1]];
    }
  }
  if (item.damage && item.damage > 0) {
    const min = Math.max(1, Math.floor(item.damage * 0.35));
    const max = Math.max(min + 2, Math.ceil(item.damage * 0.65));
    return [min, max];
  }
  return [0, 0];
}

export function calculateQuality(skillLevel: number): { quality: QualityTier; statMult: number } {
  const odds = getCraftingMasteryOdds(skillLevel, 0);
  if (odds.superiorChance > 0 && Math.random() < odds.superiorChance) {
    if (odds.tierSteps >= 4) return { quality: 'Legendary', statMult: 1.35 };
    if (odds.tierSteps >= 2) return { quality: 'Masterwork', statMult: 1.22 };
    return { quality: 'Fine', statMult: 1.15 };
  }
  return { quality: 'Standard', statMult: 1.0 };
}

export function getReputationTitle(rep: number): { label: string; color: string } {
  if (rep >= 100) return { label: 'Paragon', color: '#34d399' };
  if (rep >= 40) return { label: 'Renowned', color: '#6ee7b7' };
  if (rep >= 10) return { label: 'Respected', color: '#86efac' };
  if (rep <= -100) return { label: 'Dreaded', color: '#ef4444' };
  if (rep <= -40) return { label: 'Notorious', color: '#f87171' };
  if (rep <= -10) return { label: 'Disreputable', color: '#fb923c' };
  return { label: 'Neutral', color: '#a1a1aa' };
}

export interface FameTier {
  min: number;
  label: string;
  color: string;
  description: string;
}

export const FAME_TIERS: FameTier[] = [
  {
    min: 0,
    label: 'Utterly Unknown',
    color: '#8f96a3',
    description: 'No one beyond your own shadow knows your name.',
  },
  {
    min: 15,
    label: 'Vaguely Rumored',
    color: '#cbd5e1',
    description: 'A few road wardens and tavern-keepers have heard whispers.',
  },
  {
    min: 50,
    label: 'Locally Known',
    color: '#a7f3d0',
    description: 'Townsfolk and nearby traders recognize you on sight.',
  },
  {
    min: 120,
    label: 'Noted Wanderer',
    color: '#93c5fd',
    description: 'Stories of your deeds circulate along the frontier roads.',
  },
  {
    min: 250,
    label: 'Talk of the Realm',
    color: '#38bdf8',
    description: 'Bards and merchants speak your name from hearth to market.',
  },
  {
    min: 450,
    label: 'Celebrated Name',
    color: '#c084fc',
    description: 'Your exploits are recounted across every stronghold and ward.',
  },
  {
    min: 750,
    label: 'Storied Legend',
    color: '#fbbf24',
    description: 'Songs of your triumphs echo through distant mountain passes.',
  },
  {
    min: 1200,
    label: 'Known Throughout All the Lands',
    color: '#f59e0b',
    description: 'Your name is spoken in every corner of the realm.',
  },
];

export const MAX_FAME_SCALE = 1200;

export function getFameInfo(fame: number): {
  fame: number;
  tierIndex: number;
  label: string;
  color: string;
  description: string;
  tierMin: number;
  nextTierMin: number | null;
  nextTierLabel: string | null;
  tierProgress: number;
  scaleProgress: number;
} {
  const safeFame = Math.max(0, Math.floor(fame));
  let idx = 0;
  for (let i = FAME_TIERS.length - 1; i >= 0; i--) {
    if (safeFame >= FAME_TIERS[i].min) {
      idx = i;
      break;
    }
  }
  const current = FAME_TIERS[idx];
  const next = idx < FAME_TIERS.length - 1 ? FAME_TIERS[idx + 1] : null;
  const tierProgress = next
    ? Math.max(0, Math.min(1, (safeFame - current.min) / (next.min - current.min)))
    : 1;
  const maxStep = Math.max(1, FAME_TIERS.length - 1);
  const scaleProgress = next
    ? Math.max(0, Math.min(1, (idx + tierProgress) / maxStep))
    : 1;

  return {
    fame: safeFame,
    tierIndex: idx,
    label: current.label,
    color: current.color,
    description: current.description,
    tierMin: current.min,
    nextTierMin: next ? next.min : null,
    nextTierLabel: next ? next.label : null,
    tierProgress,
    scaleProgress,
  };
}

export function getFameGainForKill(
  alignment: Alignment,
  kindOrRole: string,
  isBoss?: boolean
): number {
  if (isBoss) return 40;
  if (kindOrRole === 'Mayor' || kindOrRole === 'BanditChief') return 25;
  if (
    kindOrRole === 'Blacksmith' ||
    kindOrRole === 'Ranger' ||
    kindOrRole === 'Healer' ||
    kindOrRole === 'Alchemist' ||
    kindOrRole === 'Merchant' ||
    kindOrRole === 'Hermit'
  ) {
    return 15;
  }
  if (kindOrRole === 'golem' || kindOrRole === 'ash_wyvern') return 8;
  if (
    kindOrRole === 'thorn_sprite' ||
    kindOrRole === 'gloom_stalker' ||
    kindOrRole === 'tide_drake' ||
    kindOrRole === 'ember_salamander'
  ) {
    return 6;
  }
  if (alignment === 'evil') return 5;
  if (
    kindOrRole === 'hare' ||
    kindOrRole === 'seabird' ||
    kindOrRole === 'lumimoth' ||
    kindOrRole === 'moss_turtle'
  ) {
    return 1;
  }
  return 3;
}

export function getEnemyAlignment(enemy: Enemy): Alignment {
  if (enemy.alignment) return enemy.alignment;
  if (enemy.disposition === 'friendly') return 'good';
  if (enemy.disposition === 'neutral') return 'neutral';
  return 'evil';
}

export function getNpcAlignment(npc: NPC): Alignment {
  if (npc.alignment) return npc.alignment;
  if (npc.role === 'BanditChief') return 'evil';
  if (npc.role === 'Hermit') return 'neutral';
  return 'good';
}

export function getReputationDeltaForKill(
  alignment: Alignment,
  kindOrRole: string,
  isBoss?: boolean
): number {
  if (alignment === 'neutral') return 0;
  if (alignment === 'good') {
    if (kindOrRole === 'Mayor') return -25;
    if (kindOrRole === 'Blacksmith' || kindOrRole === 'Ranger') return -20;
    if (kindOrRole === 'Healer' || kindOrRole === 'Scout') return -18;
    if (
      kindOrRole === 'Merchant' ||
      kindOrRole === 'Alchemist' ||
      kindOrRole === 'Herald' ||
      kindOrRole === 'Scholar'
    ) {
      return -15;
    }
    if (
      kindOrRole === 'star_fawn' ||
      kindOrRole === 'lantern_wisp' ||
      kindOrRole === 'lumimoth' ||
      kindOrRole === 'jelly_wisp'
    ) {
      return -8;
    }
    return -5;
  }
  // alignment === 'evil' -> killing enemies raises reputation
  if (isBoss) return 35;
  if (kindOrRole === 'BanditChief') return 20;
  if (kindOrRole === 'golem' || kindOrRole === 'ash_wyvern') return 8;
  if (kindOrRole === 'thorn_sprite' || kindOrRole === 'gloom_stalker') return 6;
  return 5;
}

export function ensureNpcCombatStats(npc: NPC): void {
  if (npc.homeX === undefined) npc.homeX = npc.x;
  if (npc.homeY === undefined) npc.homeY = npc.y;
  if (npc.alignment === undefined) npc.alignment = getNpcAlignment(npc);
  if (npc.maxHp !== undefined && npc.hp !== undefined) return;

  switch (npc.role) {
    case 'BanditChief':
      npc.maxHp = 135;
      npc.damage = 16;
      npc.speed = 2.65;
      npc.aggroRange = 9;
      npc.attackRange = 1.55;
      npc.goldDrop = [35, 65];
      npc.lootTable = ['dwarven_coal', 'iron_ingot', 'steel_ingot', 'healing_potion'];
      break;
    case 'Blacksmith':
      npc.maxHp = 130;
      npc.damage = 16;
      npc.speed = 2.4;
      npc.aggroRange = 7;
      npc.attackRange = 1.5;
      npc.goldDrop = [24, 48];
      npc.lootTable = ['steel_ingot', 'iron_ingot', 'copper_ingot'];
      break;
    case 'Ranger':
    case 'Scout':
      npc.maxHp = 120;
      npc.damage = 15;
      npc.speed = 2.75;
      npc.aggroRange = 9;
      npc.attackRange = 5.8;
      npc.goldDrop = [22, 42];
      npc.lootTable = ['cured_hide', 'healing_potion', 'trail_rations'];
      break;
    case 'Hermit':
      npc.maxHp = 115;
      npc.damage = 14;
      npc.speed = 2.3;
      npc.aggroRange = 7;
      npc.attackRange = 1.5;
      npc.goldDrop = [18, 36];
      npc.lootTable = ['obsidian_shard', 'iron_ingot', 'healing_potion'];
      break;
    case 'Mayor':
      npc.maxHp = 85;
      npc.damage = 10;
      npc.speed = 2.2;
      npc.aggroRange = 7;
      npc.attackRange = 1.45;
      npc.goldDrop = [45, 85];
      npc.lootTable = ['tax_ledger', 'healing_potion', 'spiced_cider'];
      break;
    case 'Alchemist':
    case 'Scholar':
      npc.maxHp = 85;
      npc.damage = 12;
      npc.speed = 2.3;
      npc.aggroRange = 8;
      npc.attackRange = 5.4;
      npc.goldDrop = [20, 38];
      npc.lootTable = ['healing_potion', 'mana_potion', 'arcane_herb'];
      break;
    case 'Merchant':
      npc.maxHp = 95;
      npc.damage = 12;
      npc.speed = 2.4;
      npc.aggroRange = 7;
      npc.attackRange = 1.5;
      npc.goldDrop = [30, 58];
      npc.lootTable = ['trail_rations', 'spring_waterskin', 'iron_ingot'];
      break;
    case 'Herald':
      npc.maxHp = 95;
      npc.damage = 11;
      npc.speed = 2.4;
      npc.aggroRange = 7;
      npc.attackRange = 1.5;
      npc.goldDrop = [15, 32];
      npc.lootTable = ['hearth_bread', 'spring_waterskin', 'trail_rations'];
      break;
    case 'Healer':
    default:
      npc.maxHp = 90;
      npc.damage = 10;
      npc.speed = 2.35;
      npc.aggroRange = 8;
      npc.attackRange = 5.0;
      npc.goldDrop = [12, 24];
      npc.lootTable = ['healing_potion', 'bandage', 'arcane_herb'];
      break;
  }
  npc.hp = npc.maxHp;
  npc.dead = false;
  npc.provoked = false;
  npc.hitFlash = 0;
  npc.attackCooldown = 0;
  npc.windupTimer = 0;
  npc.respawnTimer = 0;
  npc.walkCycle = 0;
  npc.aiState = 'idle';
}

// --- Extensible Creature Taming Registry ---
// Add any new EnemyKind here so compile-time exhaustiveness checks keep metadata aligned.
// Unknown/custom runtime kinds also fall back safely via getCreatureTamingSpec().
export const CREATURE_DEFINITIONS: Record<EnemyKind, CreatureTamingSpec> = {
  // Humanoids (explicitly NOT tameable)
  bandit: {
    kind: 'bandit',
    label: 'Bandit Marauder',
    isHuman: true,
    tameable: false,
    minTaming: 999,
    rarityLabel: 'Common',
    companionRole: 'melee',
    loreHint: 'Human brigands cannot be tamed as animal companions.',
  },
  bandit_archer: {
    kind: 'bandit_archer',
    label: 'Bandit Marksman',
    isHuman: true,
    tameable: false,
    isRanged: true,
    projectileColor: '#f59e0b',
    minTaming: 999,
    rarityLabel: 'Common',
    companionRole: 'ranged',
    loreHint: 'Human archers cannot be tamed as animal companions.',
  },

  // Real Fauna
  hare: {
    kind: 'hare',
    label: 'Meadow Hare',
    isHuman: false,
    tameable: true,
    minTaming: 0,
    rarityLabel: 'Common',
    companionRole: 'support',
    loreHint: 'Gentle starter companion. Easily calmed with patience alone.',
  },
  seabird: {
    kind: 'seabird',
    label: 'Coastal Gull',
    isHuman: false,
    tameable: true,
    minTaming: 5,
    rarityLabel: 'Common',
    companionRole: 'support',
    loreHint: 'Quick coastal scout that swoops beside travelers.',
  },
  moss_turtle: {
    kind: 'moss_turtle',
    label: 'Mossback Turtle',
    isHuman: false,
    tameable: true,
    minTaming: 10,
    rarityLabel: 'Common',
    companionRole: 'melee',
    loreHint: 'Sturdy shelled companion that shrugs off early skirmishes.',
  },
  fox: {
    kind: 'fox',
    label: 'Red Fox',
    isHuman: false,
    tameable: true,
    minTaming: 14,
    rarityLabel: 'Common',
    companionRole: 'melee',
    loreHint: 'Nimble woodland hunter loyal once earned.',
  },
  crab: {
    kind: 'crab',
    label: 'Reef Pinchcrab',
    isHuman: false,
    tameable: true,
    minTaming: 18,
    rarityLabel: 'Common',
    companionRole: 'melee',
    loreHint: 'Snapping tidepool crustacean with armored claws.',
  },
  stag: {
    kind: 'stag',
    label: 'Sylvan Stag',
    isHuman: false,
    tameable: true,
    minTaming: 22,
    requiredItem: { templateId: 'wild_berries', quantity: 2, consume: true },
    rarityLabel: 'Wild',
    companionRole: 'melee',
    loreHint: 'Proud antlered guardian coaxed with fresh Wild Berries.',
  },
  ram: {
    kind: 'ram',
    label: 'Craghorn Ram',
    isHuman: false,
    tameable: true,
    minTaming: 25,
    supplementalSkills: [{ skill: 'tactics', min: 15 }],
    requiredItem: { templateId: 'taming_treat', quantity: 1, consume: true },
    rarityLabel: 'Wild',
    companionRole: 'melee',
    loreHint: 'Headstrong mountain charger; respects firm tactics and a Savory Beast Treat.',
  },
  boar: {
    kind: 'boar',
    label: 'Tusked Boar',
    isHuman: false,
    tameable: true,
    minTaming: 30,
    supplementalSkills: [{ skill: 'tactics', min: 18 }],
    requiredItem: { templateId: 'taming_treat', quantity: 1, consume: true },
    rarityLabel: 'Wild',
    companionRole: 'melee',
    loreHint: 'Fierce charging brawler drawn by Savory Beast Treats.',
  },
  wolf: {
    kind: 'wolf',
    label: 'Timber Wolf',
    isHuman: false,
    tameable: true,
    minTaming: 35,
    supplementalSkills: [{ skill: 'tactics', min: 20 }],
    requiredItem: { templateId: 'taming_treat', quantity: 1, consume: true },
    rarityLabel: 'Wild',
    companionRole: 'melee',
    loreHint: 'Pack predator that respects tactical command and a Savory Beast Treat.',
  },

  // Fantastical, Arcane, Construct & Undead Creatures
  lumimoth: {
    kind: 'lumimoth',
    label: 'Lumimoth',
    isHuman: false,
    tameable: true,
    minTaming: 12,
    supplementalSkills: [{ skill: 'magery', min: 8 }],
    rarityLabel: 'Wild',
    companionRole: 'support',
    loreHint: 'Luminous twilight moth attuned to gentle arcane resonance.',
  },
  jelly_wisp: {
    kind: 'jelly_wisp',
    label: 'Aether Jelly',
    isHuman: false,
    tameable: true,
    minTaming: 28,
    supplementalSkills: [{ skill: 'magery', min: 15 }],
    requiredItem: { templateId: 'arcane_herb', quantity: 1, consume: true },
    rarityLabel: 'Wild',
    companionRole: 'support',
    loreHint: 'Floating coastal spirit soothed by Moonleaf Herb.',
  },
  lantern_wisp: {
    kind: 'lantern_wisp',
    label: 'Lantern Wisp',
    isHuman: false,
    tameable: true,
    minTaming: 32,
    supplementalSkills: [{ skill: 'magery', min: 20 }],
    requiredItem: { templateId: 'arcane_herb', quantity: 1, consume: true },
    rarityLabel: 'Rare',
    companionRole: 'support',
    loreHint: 'Wandering forest sprite lured by Moonleaf Herb.',
  },
  star_fawn: {
    kind: 'star_fawn',
    label: 'Starlight Fawn',
    isHuman: false,
    tameable: true,
    minTaming: 40,
    supplementalSkills: [{ skill: 'magery', min: 25 }],
    requiredItem: { templateId: 'arcane_herb', quantity: 2, consume: true },
    rarityLabel: 'Rare',
    companionRole: 'support',
    loreHint: 'Celestial stag-kin requiring pure arcane affinity and Moonleaf Herbs.',
  },
  tide_drake: {
    kind: 'tide_drake',
    label: 'Tidepool Drake',
    isHuman: false,
    tameable: true,
    isRanged: true,
    projectileColor: '#38bdf8',
    minTaming: 46,
    supplementalSkills: [{ skill: 'tactics', min: 28 }],
    requiredItem: { templateId: 'silken_snare', quantity: 1, consume: true },
    weakenBelowRatio: 0.65,
    rarityLabel: 'Rare',
    companionRole: 'ranged',
    loreHint: 'Spits pressurized brine bolts. Weaken and secure with a Silken Beast Snare.',
  },
  crystal_fox: {
    kind: 'crystal_fox',
    label: 'Crystal Vulpine',
    isHuman: false,
    tameable: true,
    isRanged: true,
    projectileColor: '#67e8f9',
    minTaming: 52,
    supplementalSkills: [{ skill: 'magery', min: 35 }],
    requiredItem: { templateId: 'mithril_ore', quantity: 1, consume: true },
    rarityLabel: 'Rare',
    companionRole: 'ranged',
    loreHint: 'Fires prismatic shards; craves raw Mithril Ore and arcane focus.',
  },
  thorn_sprite: {
    kind: 'thorn_sprite',
    label: 'Thornbound Bramble',
    isHuman: false,
    tameable: true,
    minTaming: 54,
    supplementalSkills: [
      { skill: 'lumberjacking', min: 30 },
      { skill: 'magery', min: 25 },
    ],
    requiredItem: { templateId: 'rune_tether', quantity: 1, consume: true },
    rarityLabel: 'Rare',
    companionRole: 'melee',
    loreHint: 'Living briar guardian tamed via woodland lore, Magery, and a Runed Binding Sigil.',
  },
  ember_salamander: {
    kind: 'ember_salamander',
    label: 'Ember Salamander',
    isHuman: false,
    tameable: true,
    isRanged: true,
    projectileColor: '#fb923c',
    minTaming: 58,
    supplementalSkills: [{ skill: 'mining', min: 30 }],
    requiredItem: { templateId: 'ember_lure', quantity: 1, consume: true },
    weakenBelowRatio: 0.65,
    rarityLabel: 'Rare',
    companionRole: 'ranged',
    loreHint: 'Volcanic fire-spitter calmed with an Ember-Spice Lure after weakening.',
  },
  skeleton: {
    kind: 'skeleton',
    label: 'Risen Skeleton',
    isHuman: false,
    tameable: true,
    minTaming: 62,
    supplementalSkills: [{ skill: 'magery', min: 42 }],
    requiredItem: { templateId: 'rune_tether', quantity: 1, consume: true },
    weakenBelowRatio: 0.6,
    rarityLabel: 'Rare',
    companionRole: 'melee',
    loreHint: 'Animate bone warrior bound back to service using Magery and a Runed Binding Sigil.',
  },
  gloom_stalker: {
    kind: 'gloom_stalker',
    label: 'Gloom Stalker',
    isHuman: false,
    tameable: true,
    minTaming: 68,
    supplementalSkills: [
      { skill: 'magery', min: 45 },
      { skill: 'tactics', min: 35 },
    ],
    requiredItem: { templateId: 'rune_tether', quantity: 1, consume: true },
    weakenBelowRatio: 0.55,
    rarityLabel: 'Mythic',
    companionRole: 'melee',
    loreHint: 'Shadow-realm prowler demanding strong Magery, Tactics, and a Runed Binding Sigil.',
  },
  ash_wyvern: {
    kind: 'ash_wyvern',
    label: 'Ashwing Wyvern',
    isHuman: false,
    tameable: true,
    isRanged: true,
    projectileColor: '#f97316',
    minTaming: 75,
    supplementalSkills: [
      { skill: 'swordsmanship', min: 50 },
      { skill: 'tactics', min: 45 },
    ],
    requiredItem: { templateId: 'ember_lure', quantity: 1, consume: true },
    weakenBelowRatio: 0.5,
    rarityLabel: 'Mythic',
    companionRole: 'ranged',
    loreHint: 'Apex cinder-drake. Prove martial prowess, weaken below 50% HP, and offer an Ember-Spice Lure.',
  },
  golem: {
    kind: 'golem',
    label: 'Runed Stone Golem',
    isHuman: false,
    tameable: true,
    minTaming: 78,
    supplementalSkills: [
      { skill: 'mining', min: 55 },
      { skill: 'blacksmithing', min: 45 },
    ],
    requiredItem: { templateId: 'mithril_ingot', quantity: 1, consume: true },
    weakenBelowRatio: 0.5,
    rarityLabel: 'Mythic',
    companionRole: 'melee',
    loreHint: 'Ancient forge colossus. Re-key its rune core with a Mithril Ingot once battered.',
  },
  lich_lord: {
    kind: 'lich_lord',
    label: 'Lich Lord',
    isHuman: false,
    tameable: true,
    isRanged: true,
    projectileColor: '#c084fc',
    minTaming: 85,
    supplementalSkills: [
      { skill: 'magery', min: 70 },
      { skill: 'tactics', min: 55 },
    ],
    requiredItem: { templateId: 'soul_seal', quantity: 1, consume: true },
    weakenBelowRatio: 0.35,
    rarityLabel: 'Apex',
    companionRole: 'ranged',
    loreHint: 'Sovereign necromancer. Shatter below 35% HP and bind with a Sovereign Soul-Seal.',
  },
};

export const TAMEABLE_CREATURE_SPECS: CreatureTamingSpec[] = (
  Object.values(CREATURE_DEFINITIONS) as CreatureTamingSpec[]
)
  .filter((spec) => spec.tameable && !spec.isHuman)
  .sort((a, b) => a.minTaming - b.minTaming);

export function isHumanCreatureKind(kind: EnemyKind | string): boolean {
  const known = CREATURE_DEFINITIONS[kind as EnemyKind];
  if (known) return known.isHuman;
  const normalized = String(kind).toLowerCase();
  return (
    normalized.includes('human') ||
    normalized.includes('bandit') ||
    normalized.includes('guard') ||
    normalized.includes('knight') ||
    normalized.includes('villager')
  );
}

/**
 * Resolves taming requirements for any Enemy (built-in or newly added in the future).
 * Any non-human creature without an explicit entry in CREATURE_DEFINITIONS automatically
 * receives balanced, tier-appropriate requirements based on its stats and disposition.
 */
export function getCreatureTamingSpec(enemyOrKind: Enemy | EnemyKind): CreatureTamingSpec {
  const kind = typeof enemyOrKind === 'string' ? enemyOrKind : enemyOrKind.kind;
  const known = CREATURE_DEFINITIONS[kind];
  if (known) return known;

  const isHuman = isHumanCreatureKind(kind);
  const label =
    typeof enemyOrKind === 'string'
      ? kind
          .split('_')
          .map((s) => s.charAt(0).toUpperCase() + s.slice(1))
          .join(' ')
      : enemyOrKind.name;

  if (isHuman) {
    return {
      kind,
      label,
      isHuman: true,
      tameable: false,
      minTaming: 999,
      rarityLabel: 'Common',
      companionRole: 'melee',
      loreHint: 'Humans cannot be tamed as beast companions.',
    };
  }

  const enemy = typeof enemyOrKind === 'string' ? null : enemyOrKind;
  const maxHp = enemy?.maxHp ?? 60;
  const dmg = enemy?.damage ?? 8;
  const isBoss = !!enemy?.isBoss;
  const isRanged = (enemy?.attackRange ?? 1.5) > 2.4;
  const minTaming = isBoss
    ? 82
    : Math.max(0, Math.min(80, Math.round((maxHp * 0.32 + dmg * 1.4) / 5) * 5));

  const supplementalSkills: { skill: SkillId; min: number }[] = [];
  if (minTaming >= 45) {
    supplementalSkills.push({
      skill: isRanged ? 'magery' : 'tactics',
      min: Math.max(15, Math.round(minTaming * 0.65)),
    });
  }

  const requiredItem = isBoss
    ? { templateId: 'soul_seal', quantity: 1, consume: true }
    : minTaming >= 60
    ? { templateId: 'rune_tether', quantity: 1, consume: true }
    : minTaming >= 40
    ? { templateId: 'silken_snare', quantity: 1, consume: true }
    : minTaming >= 25
    ? { templateId: 'taming_treat', quantity: 1, consume: true }
    : undefined;

  return {
    kind,
    label,
    isHuman: false,
    tameable: true,
    isRanged,
    projectileColor: isRanged ? '#60a5fa' : undefined,
    minTaming,
    supplementalSkills: supplementalSkills.length > 0 ? supplementalSkills : undefined,
    requiredItem,
    weakenBelowRatio: isBoss ? 0.4 : minTaming >= 55 ? 0.6 : undefined,
    rarityLabel: isBoss ? 'Apex' : minTaming >= 65 ? 'Mythic' : minTaming >= 40 ? 'Rare' : minTaming >= 20 ? 'Wild' : 'Common',
    companionRole: isRanged ? 'ranged' : dmg <= 0 ? 'support' : 'melee',
    loreHint: 'Wild creature adapted automatically to Beastcraft taming.',
  };
}

export interface TamingCheckResult {
  canAttempt: boolean;
  spec: CreatureTamingSpec;
  missingReasons: string[];
  shortTag: string;
  successChance: number;
}

export function getSkillDisplayName(skillId: SkillId): string {
  return SKILLS.find((s) => s.id === skillId)?.name ?? skillId;
}

export function getItemDisplayName(templateId: string): string {
  return RESOURCE_ITEMS[templateId]?.name ?? templateId;
}

export function evaluateTamingAttempt(enemy: Enemy, player: PlayerState): TamingCheckResult {
  const spec = getCreatureTamingSpec(enemy);
  const missingReasons: string[] = [];
  let shortTag = 'Ready';

  if (spec.isHuman || !spec.tameable) {
    return {
      canAttempt: false,
      spec,
      missingReasons: ['Humans cannot be tamed.'],
      shortTag: 'Human (Untameable)',
      successChance: 0,
    };
  }

  const playerTaming = player.skills.taming ?? 0;
  if (playerTaming < spec.minTaming) {
    missingReasons.push(`Taming ${spec.minTaming} (have ${playerTaming.toFixed(1)})`);
    if (shortTag === 'Ready') shortTag = `Need Taming ${spec.minTaming}`;
  }

  if (spec.supplementalSkills) {
    for (const req of spec.supplementalSkills) {
      const val = player.skills[req.skill] ?? 0;
      if (val < req.min) {
        const sName = getSkillDisplayName(req.skill);
        missingReasons.push(`${sName} ${req.min} (have ${val.toFixed(1)})`);
        if (shortTag === 'Ready') shortTag = `Need ${sName} ${req.min}`;
      }
    }
  }

  if (spec.requiredItem) {
    const owned = player.inventory
      .filter((i) => i.templateId === spec.requiredItem!.templateId)
      .reduce((sum, i) => sum + i.quantity, 0);
    if (owned < spec.requiredItem.quantity) {
      const iName = getItemDisplayName(spec.requiredItem.templateId);
      missingReasons.push(`${spec.requiredItem.quantity}x ${iName}`);
      if (shortTag === 'Ready') shortTag = `Need ${iName}`;
    }
  }

  const hpRatio = enemy.maxHp > 0 ? enemy.hp / enemy.maxHp : 1;
  if (spec.weakenBelowRatio !== undefined && hpRatio > spec.weakenBelowRatio) {
    const pct = Math.round(spec.weakenBelowRatio * 100);
    missingReasons.push(`Weaken below ${pct}% HP (now ${Math.round(hpRatio * 100)}%)`);
    if (shortTag === 'Ready') shortTag = `Weaken <${pct}% HP`;
  }

  // Success chance scales upward with Taming mastery above minimum + missing enemy HP
  const skillMargin = Math.max(0, playerTaming - spec.minTaming);
  const baseChance = spec.minTaming <= 15 ? 0.78 : spec.minTaming <= 40 ? 0.64 : 0.52;
  const hpBonus = (1 - Math.max(0, Math.min(1, hpRatio))) * 0.25;
  const successChance = Math.max(0.45, Math.min(0.98, baseChance + skillMargin * 0.012 + hpBonus));

  return {
    canAttempt: missingReasons.length === 0,
    spec,
    missingReasons,
    shortTag,
    successChance,
  };
}

export function createCompanionFromEnemy(
  enemy: Enemy,
  tamingLevel: number,
  zoneId: BiomeId
): TamedCompanion {
  const spec = getCreatureTamingSpec(enemy);
  const scaleMult = 1 + Math.max(0, tamingLevel - spec.minTaming) * 0.006;
  const baseHp = Math.max(45, Math.round(enemy.maxHp * 1.15 * scaleMult));
  const baseDamage =
    enemy.damage > 0
      ? Math.max(4, Math.round(enemy.damage * 0.92 * scaleMult))
      : spec.companionRole === 'support'
      ? Math.max(3, Math.round(4 + tamingLevel * 0.08))
      : 6;

  return {
    id: `comp_${enemy.kind}_${Date.now()}_${Math.random().toString(36).slice(2, 6)}`,
    kind: enemy.kind,
    name: enemy.name,
    x: enemy.x,
    y: enemy.y,
    facing: enemy.facing,
    hp: baseHp,
    maxHp: baseHp,
    damage: baseDamage,
    speed: Math.max(2.9, enemy.speed * 1.08),
    attackRange: spec.isRanged ? Math.max(4.8, enemy.attackRange) : Math.max(1.5, enemy.attackRange),
    attackCooldown: 0,
    windupTimer: 0,
    hitFlash: 0,
    walkCycle: 0,
    aiState: 'idle',
    stance: 'assist',
    active: true,
    isBoss: enemy.isBoss,
    rarityLabel: spec.rarityLabel,
    companionRole: spec.companionRole,
    isRanged: spec.isRanged,
    projectileColor: spec.projectileColor,
    tamedAtZone: zoneId,
    tameCount: 1,
    upgradeCount: 0,
    bonusHp: 0,
    bonusDamage: 0,
    bonusSpeed: 0,
    baseMaxHp: baseHp,
    baseDamage,
    level: 1,
    xp: 0,
  };
}

export function getDuplicateTameUpgradeChance(existing: TamedCompanion, tamingSkill: number): number {
  const upgrades = existing.upgradeCount ?? 0;
  const raw = 0.52 + Math.min(0.38, Math.max(0, tamingSkill) * 0.0038) - upgrades * 0.035;
  return Math.max(0.25, Math.min(0.92, raw));
}

export interface DuplicateTameResult {
  upgraded: boolean;
  hpGain: number;
  dmgGain: number;
  spdGain: number;
  upgradeChance: number;
  tameCount: number;
  upgradeCount: number;
}

export function applyDuplicateTameTraining(
  existing: TamedCompanion,
  tamingSkill: number
): DuplicateTameResult {
  const prevTameCount = existing.tameCount ?? 1;
  const upgrades = existing.upgradeCount ?? 0;
  const baseHp = existing.baseMaxHp ?? existing.maxHp;
  const baseDmg = existing.baseDamage ?? existing.damage;
  existing.baseMaxHp = baseHp;
  existing.baseDamage = baseDmg;
  existing.tameCount = prevTameCount + 1;

  const upgradeChance = getDuplicateTameUpgradeChance(existing, tamingSkill);
  const upgraded = Math.random() < upgradeChance;

  if (upgraded) {
    const hpGain = Math.max(5, Math.round(baseHp * 0.09));
    const dmgGain = upgrades % 2 === 0 || baseDmg >= 12 ? Math.max(1, Math.round(baseDmg * 0.09)) : 1;
    const spdGain = (existing.bonusSpeed ?? 0) < 1.2 && upgrades % 3 === 2 ? 0.15 : 0;

    existing.maxHp += hpGain;
    existing.hp = Math.min(existing.maxHp, existing.hp + hpGain + Math.round(existing.maxHp * 0.2));
    existing.damage += dmgGain;
    if (spdGain > 0) {
      existing.speed = Number((existing.speed + spdGain).toFixed(2));
    }
    existing.upgradeCount = upgrades + 1;
    existing.bonusHp = (existing.bonusHp ?? 0) + hpGain;
    existing.bonusDamage = (existing.bonusDamage ?? 0) + dmgGain;
    existing.bonusSpeed = Number(((existing.bonusSpeed ?? 0) + spdGain).toFixed(2));

    return {
      upgraded: true,
      hpGain,
      dmgGain,
      spdGain,
      upgradeChance,
      tameCount: existing.tameCount,
      upgradeCount: existing.upgradeCount,
    };
  }

  existing.hp = Math.min(existing.maxHp, existing.hp + Math.max(6, Math.round(existing.maxHp * 0.15)));
  return {
    upgraded: false,
    hpGain: 0,
    dmgGain: 0,
    spdGain: 0,
    upgradeChance,
    tameCount: existing.tameCount,
    upgradeCount: upgrades,
  };
}

export interface CompanionPlayerBonus {
  damageBonus: number;
  armorBonus: number;
  magicBonus: number;
  critBonus: number;
  hpRegenBonus: number;
  mpRegenBonus: number;
  carryBonusLb: number;
  summary: string;
}

export function getCompanionPlayerBonuses(
  comp: TamedCompanion | null | undefined
): CompanionPlayerBonus {
  if (!comp) {
    return {
      damageBonus: 0,
      armorBonus: 0,
      magicBonus: 0,
      critBonus: 0,
      hpRegenBonus: 0,
      mpRegenBonus: 0,
      carryBonusLb: 0,
      summary: 'None',
    };
  }
  const lv = Math.max(1, comp.level ?? 1);
  if (comp.companionRole === 'ranged') {
    const damageBonus = 1 + Math.floor(lv * 0.75);
    const magicBonus = 1 + Math.floor(lv * 0.85);
    const critBonus = Math.min(0.12, Number(((1 + Math.floor(lv * 0.65)) * 0.01).toFixed(2)));
    const carryBonusLb = 6 + lv * 1;
    return {
      damageBonus,
      armorBonus: Math.floor(lv * 0.35),
      magicBonus,
      critBonus,
      hpRegenBonus: 0,
      mpRegenBonus: Number((0.15 + lv * 0.12).toFixed(2)),
      carryBonusLb,
      summary: `+${damageBonus} DMG · +${magicBonus} MAG · +${Math.round(critBonus * 100)}% CRIT · +${carryBonusLb} lb`,
    };
  }
  if (comp.companionRole === 'support') {
    const armorBonus = 1 + Math.floor(lv * 0.75);
    const magicBonus = 1 + Math.floor(lv * 0.85);
    const hpRegenBonus = Number((0.35 + lv * 0.25).toFixed(2));
    const mpRegenBonus = Number((0.4 + lv * 0.28).toFixed(2));
    const carryBonusLb = 8 + lv * 2;
    return {
      damageBonus: Math.floor(lv * 0.45),
      armorBonus,
      magicBonus,
      critBonus: Math.min(0.08, Number((Math.floor(lv * 0.4) * 0.01).toFixed(2))),
      hpRegenBonus,
      mpRegenBonus,
      carryBonusLb,
      summary: `+${armorBonus} ARM · +${magicBonus} MAG · +${hpRegenBonus}/s Regen · +${carryBonusLb} lb`,
    };
  }
  // melee role
  const damageBonus = 1 + Math.floor(lv * 0.9);
  const armorBonus = 1 + Math.floor(lv * 0.65);
  const critBonus = Math.min(0.1, Number((Math.floor(lv * 0.55) * 0.01).toFixed(2)));
  const carryBonusLb = 10 + lv * 2;
  return {
    damageBonus,
    armorBonus,
    magicBonus: Math.floor(lv * 0.3),
    critBonus,
    hpRegenBonus: Number((0.15 + lv * 0.1).toFixed(2)),
    mpRegenBonus: 0,
    carryBonusLb,
    summary: `+${damageBonus} DMG · +${armorBonus} ARM${critBonus > 0 ? ` · +${Math.round(critBonus * 100)}% CRIT` : ''} · +${carryBonusLb} lb`,
  };
}

export interface CompanionXpGainResult {
  xpAdded: number;
  levelsGained: number;
  newLevel: number;
  hpGain: number;
  dmgGain: number;
}

export function awardActiveCompanionXp(
  comp: TamedCompanion,
  playerRawXpGain: number
): CompanionXpGainResult {
  const curLevel = Math.max(1, comp.level ?? 1);
  const curXp = Math.max(0, comp.xp ?? 0);
  // Active pet earns a small share of player XP toward its 100-XP bar, scaling gently with level
  const levelDivisor = 1 + (curLevel - 1) * 0.14;
  const xpAdded = Math.max(0.2, Number(((playerRawXpGain * 3.6) / levelDivisor).toFixed(2)));

  let nextXp = curXp + xpAdded;
  let nextLevel = curLevel;
  let levelsGained = 0;
  let totalHpGain = 0;
  let totalDmgGain = 0;

  while (nextXp >= 100) {
    nextXp -= 100;
    nextLevel += 1;
    levelsGained += 1;

    const baseHp = comp.baseMaxHp ?? comp.maxHp;
    const baseDmg = comp.baseDamage ?? comp.damage;
    comp.baseMaxHp = baseHp;
    comp.baseDamage = baseDmg;

    const hpStep = Math.max(4, Math.round(baseHp * 0.065));
    const dmgStep =
      comp.companionRole === 'support'
        ? nextLevel % 2 === 0
          ? 1
          : 1
        : Math.max(1, Math.round(baseDmg * 0.075));

    comp.maxHp += hpStep;
    comp.hp = comp.maxHp;
    comp.damage += dmgStep;
    comp.bonusHp = (comp.bonusHp ?? 0) + hpStep;
    comp.bonusDamage = (comp.bonusDamage ?? 0) + dmgStep;

    if (comp.isRanged && comp.attackRange < 7.2 && nextLevel % 3 === 0) {
      comp.attackRange = Number((comp.attackRange + 0.15).toFixed(2));
    } else if (!comp.isRanged && (comp.bonusSpeed ?? 0) < 1.2 && nextLevel % 3 === 0) {
      comp.speed = Number((comp.speed + 0.1).toFixed(2));
      comp.bonusSpeed = Number(((comp.bonusSpeed ?? 0) + 0.1).toFixed(2));
    }

    totalHpGain += hpStep;
    totalDmgGain += dmgStep;
  }

  comp.level = nextLevel;
  comp.xp = Number(nextXp.toFixed(1));

  return {
    xpAdded,
    levelsGained,
    newLevel: nextLevel,
    hpGain: totalHpGain,
    dmgGain: totalDmgGain,
  };
}

// =============================================================================
// CARTOGRAPHY, EXPLORATION EVENTS & TREASURE MAPS
// =============================================================================

export function getCartographyRevealRadius(level: number): number {
  return 11 + Math.floor(Math.max(0, Math.min(100, level)) / 18);
}

export function getCartographySecretSenseRange(level: number): number {
  return 11 + Math.floor(Math.max(0, Math.min(100, level)) * 0.14);
}

export function getCartographyTreasureChance(level: number): number {
  return Number((0.06 + Math.min(0.44, Math.max(0, level) * 0.0044)).toFixed(3));
}

interface CuratedTreasureSpot {
  title: string;
  zoneId: BiomeId;
  x: number;
  y: number;
  tier: 1 | 2 | 3;
}

const CURATED_TREASURE_SPOTS: CuratedTreasureSpot[] = [
  { title: 'Buried Ranger Stash', zoneId: 'woods', x: 118, y: 274, tier: 1 },
  { title: 'Mossbrook Hollow Cache', zoneId: 'woods', x: 76, y: 208, tier: 1 },
  { title: 'Elderwood Bough Stash', zoneId: 'woods', x: 266, y: 126, tier: 1 },
  { title: 'Pirate Tide-Chest', zoneId: 'coast', x: 112, y: 242, tier: 1 },
  { title: 'Driftwood Smuggler Cache', zoneId: 'coast', x: 264, y: 242, tier: 1 },
  { title: 'Silverwind Bend Coffer', zoneId: 'coast', x: 132, y: 116, tier: 1 },
  { title: "Prospector's Lost Strongbox", zoneId: 'ironcrag', x: 128, y: 214, tier: 2 },
  { title: 'Raider Paymaster Coffer', zoneId: 'ironcrag', x: 244, y: 162, tier: 2 },
  { title: 'Highland Vein Lockbox', zoneId: 'ironcrag', x: 318, y: 238, tier: 2 },
  { title: 'Cinder-Vault Strongbox', zoneId: 'caldera', x: 142, y: 228, tier: 3 },
  { title: 'Obsidian Hermit Cache', zoneId: 'caldera', x: 248, y: 134, tier: 3 },
  { title: 'Ashfall Reliquary Chest', zoneId: 'caldera', x: 268, y: 262, tier: 3 },
  { title: 'Sunken Catacomb Coffer', zoneId: 'ruins', x: 126, y: 148, tier: 3 },
  { title: 'Barrow Warden Strongbox', zoneId: 'ruins', x: 268, y: 246, tier: 3 },
  { title: 'Forgotten Reliquary Cache', zoneId: 'ruins', x: 148, y: 312, tier: 3 },
];

export function generateTreasureClue(
  cartographyLevel: number,
  existingClues: TreasureMapClue[] = [],
  preferredZone?: BiomeId
): TreasureMapClue {
  const activeKeys = new Set(existingClues.map((c) => `${c.zoneId}:${c.x},${c.y}`));
  const maxTier: 1 | 2 | 3 = cartographyLevel >= 45 ? 3 : cartographyLevel >= 18 ? 2 : 1;

  let pool = CURATED_TREASURE_SPOTS.filter(
    (sp) => sp.tier <= maxTier && !activeKeys.has(`${sp.zoneId}:${sp.x},${sp.y}`)
  );
  if (pool.length === 0) {
    pool = CURATED_TREASURE_SPOTS.filter((sp) => !activeKeys.has(`${sp.zoneId}:${sp.x},${sp.y}`));
  }
  if (pool.length === 0) {
    pool = CURATED_TREASURE_SPOTS;
  }

  if (preferredZone && preferredZone !== 'valenford') {
    const localPool = pool.filter((sp) => sp.zoneId === preferredZone);
    if (localPool.length > 0 && Math.random() < 0.65) {
      pool = localPool;
    }
  }

  const picked = pool[Math.floor(Math.random() * pool.length)];
  return {
    id: `clue_${Date.now()}_${Math.random().toString(36).slice(2, 6)}`,
    title: picked.title,
    zoneId: picked.zoneId,
    x: picked.x,
    y: picked.y,
    tier: picked.tier,
  };
}

export const DAY_CYCLE_SECONDS = 2400; // 40 real-time minutes per full day-night cycle

export interface ExplorationEventFind {
  label: string;
  gold: number;
  items: GameItem[];
  color: string;
}

export function rollExplorationEventDrop(
  zoneId: BiomeId,
  cartographyLevel: number,
  dayPhase?: 'Night' | 'Dawn' | 'Day' | 'Dusk'
): ExplorationEventFind | null {
  if (zoneId === 'valenford') return null;
  const triggerChance = 0.24 + Math.min(0.46, Math.max(0, cartographyLevel) * 0.0046);
  if (Math.random() > triggerChance) return null;

  const mapChance = getCartographyTreasureChance(cartographyLevel);
  const roll = Math.random();

  if (roll < mapChance) {
    const mapItem = createItemFromTemplate('treasure_map', 1);
    return {
      label: dayPhase === 'Night' ? 'Starlit Treasure Map' : 'Chartered Treasure Map',
      gold: 8 + Math.floor(Math.random() * 14),
      items: mapItem ? [mapItem] : [],
      color: '#fbbf24',
    };
  }

  const byZone: Record<Exclude<BiomeId, 'valenford'>, string[]> = {
    woods: ['arcane_herb', 'fey_dust', 'yew_timber', 'taming_treat', 'mana_potion'],
    coast: ['arcane_herb', 'spiced_cider', 'silken_snare', 'copper_ingot', 'healing_potion'],
    ironcrag: ['iron_ore', 'coal', 'mithril_ore', 'bandage', 'ember_lure'],
    caldera: ['mithril_ore', 'obsidian_shard', 'wyvern_scale', 'healing_potion', 'ember_lure'],
    ruins: ['ectoplasm', 'obsidian_shard', 'mithril_ore', 'mana_potion', 'rune_tether'],
  };

  const phaseBonusPool: Record<'Night' | 'Dawn' | 'Day' | 'Dusk', string[]> = {
    Dawn: ['arcane_herb', 'spring_waterskin', 'fey_dust'],
    Day: ['trail_rations', 'iron_ingot', 'bandage'],
    Dusk: ['spiced_cider', 'silken_snare', 'ember_lure'],
    Night: ['ectoplasm', 'fey_dust', 'rune_tether', 'mana_potion'],
  };

  const zoneKey = zoneId as Exclude<BiomeId, 'valenford'>;
  const baseTable = byZone[zoneKey] ?? byZone.woods;
  const usePhasePool = dayPhase && Math.random() < 0.3;
  const table = usePhasePool ? phaseBonusPool[dayPhase] : baseTable;
  const templateId = table[Math.floor(Math.random() * table.length)];
  const qty = Math.random() < 0.25 + cartographyLevel * 0.003 ? 2 : 1;
  const item = createItemFromTemplate(templateId, qty);
  const gold =
    (zoneId === 'ruins' || zoneId === 'caldera' ? 18 : zoneId === 'ironcrag' ? 12 : 8) +
    Math.floor(Math.random() * 15);

  return {
    label: item ? `${item.name}` : 'Traveler Coin Pouch',
    gold,
    items: item ? [item] : [],
    color: dayPhase === 'Night' ? '#a78bfa' : dayPhase === 'Dusk' ? '#fb923c' : '#34d399',
  };
}

export interface TimeRealmEventResult {
  id: string;
  phase: 'Night' | 'Dawn' | 'Day' | 'Dusk';
  kind: 'loot_drop' | 'vital_boon' | 'market_shift' | 'sighting' | 'survey_clear';
  title: string;
  floatText: string;
  statusMessage: string;
  color: string;
  gold?: number;
  items?: GameItem[];
  restoreHp?: number;
  restoreMp?: number;
  restoreStam?: number;
  restoreWater?: number;
  restoreRest?: number;
  skillBonus?: { skillId: SkillId; xp: number };
  revealBonusRadius?: number;
  marketShift?: Record<string, number>;
  spawnCreature?: {
    kind: EnemyKind;
    name: string;
    hp: number;
    damage: number;
    speed: number;
    disposition: 'hostile' | 'neutral' | 'friendly';
    isRanged?: boolean;
    attackRange?: number;
    goldDrop: [number, number];
    lootTable: string[];
  };
}

export function rollTimeSpecificRealmEvent(params: {
  zoneId: BiomeId;
  dayPhase: 'Night' | 'Dawn' | 'Day' | 'Dusk';
  cartographyLevel: number;
  mercantileLevel: number;
  isIndoors: boolean;
  hpRatio: number;
}): TimeRealmEventResult | null {
  const { zoneId, dayPhase, cartographyLevel, mercantileLevel, isIndoors, hpRatio } = params;
  const candidates: (() => TimeRealmEventResult)[] = [];

  if (dayPhase === 'Dawn') {
    if (zoneId !== 'caldera') {
      candidates.push(() => {
        const rare = Math.random() < 0.32 + cartographyLevel * 0.002;
        const it = createItemFromTemplate(rare ? 'fey_dust' : 'arcane_herb', 1);
        return {
          id: 'dawn_herbal_dew',
          phase: 'Dawn',
          kind: 'vital_boon',
          title: 'Morning Dew Bloom',
          floatText: 'Dawn Dew: +Stam & Moonleaf',
          statusMessage: 'Dawn Event — Cool morning dew revives your stride and reveals wild Moonleaf.',
          color: '#f6ad7b',
          items: it ? [it] : [],
          restoreStam: 20,
          restoreWater: 16,
          skillBonus: { skillId: 'cartography', xp: 0.25 },
        };
      });
    }
    candidates.push(() => {
      const it = createItemFromTemplate(Math.random() < 0.5 ? 'hearth_bread' : 'trail_rations', 1);
      return {
        id: 'dawn_caravan_dispatch',
        phase: 'Dawn',
        kind: 'market_shift',
        title: 'First-Light Caravan',
        floatText: 'Dawn Caravan Shift!',
        statusMessage: 'Dawn Event — Early supply wagons roll along the valley road, shifting trade rates and leaving a stray parcel.',
        color: '#fbbf24',
        gold: 10 + Math.floor(Math.random() * 14),
        items: it ? [it] : [],
        marketShift: { coal: -0.14, iron_ingot: -0.1, copper_ingot: 0.12 },
      };
    });
    if (!isIndoors) {
      candidates.push(() => ({
        id: 'dawn_horizon_clear',
        phase: 'Dawn',
        kind: 'survey_clear',
        title: 'Crisp Dawn Sightline',
        floatText: 'Dawn Mist Lifts!',
        statusMessage: 'Dawn Event — Rising sunlight scatters the mist, expanding your horizon and sharpening your bearings.',
        color: '#fde68a',
        restoreMp: 18,
        revealBonusRadius: 19,
        skillBonus: { skillId: 'cartography', xp: 0.45 },
      }));
    }
    if (!isIndoors && (zoneId === 'woods' || zoneId === 'coast')) {
      candidates.push(() => ({
        id: 'dawn_star_fawn',
        phase: 'Dawn',
        kind: 'sighting',
        title: 'Dawn-Strider Sighting',
        floatText: 'A Star Fawn appears at dawn!',
        statusMessage: 'Dawn Event — A shy Star Fawn steps into the first light nearby ([T] to tame).',
        color: '#f9a8d4',
        spawnCreature: {
          kind: 'star_fawn',
          name: 'Dawn Star-Fawn',
          hp: 48,
          damage: 6,
          speed: 3.1,
          disposition: 'friendly',
          goldDrop: [6, 14],
          lootTable: ['arcane_herb', 'fey_dust', 'cured_hide'],
        },
      }));
    }
  } else if (dayPhase === 'Day') {
    candidates.push(() => {
      const pool = ['bandage', 'spring_waterskin', 'taming_treat', 'copper_ingot'];
      const picked = pool[Math.floor(Math.random() * pool.length)];
      const it = createItemFromTemplate(picked, 1);
      return {
        id: 'day_tinker_satchel',
        phase: 'Day',
        kind: 'loot_drop',
        title: 'Passing Tinker Satchel',
        floatText: 'Road Tinker Parcel!',
        statusMessage: 'Daylight Event — A hurried road caravan dropped a travel satchel nearby.',
        color: '#f5e6c4',
        gold: 14 + Math.floor(Math.random() * 16),
        items: it ? [it] : [],
      };
    });
    if (!isIndoors && zoneId !== 'valenford') {
      candidates.push(() => {
        const findMap = Math.random() < Math.min(0.32, 0.08 + cartographyLevel * 0.0025);
        const tpl = findMap
          ? 'treasure_map'
          : zoneId === 'caldera'
          ? 'obsidian_shard'
          : zoneId === 'ruins'
          ? 'mithril_ore'
          : zoneId === 'ironcrag'
          ? 'iron_ore'
          : 'yew_timber';
        const it = createItemFromTemplate(tpl, 1);
        return {
          id: 'day_sunlit_glint',
          phase: 'Day',
          kind: 'loot_drop',
          title: 'High-Sun Glint',
          floatText: findMap ? 'Sun-Glint: Treasure Map!' : 'Sun-Glint Cache!',
          statusMessage: `Daylight Event — Midday glare catches a ${it?.name ?? 'glinting cache'} just off the path.`,
          color: '#fbbf24',
          gold: 12 + Math.floor(Math.random() * 18),
          items: it ? [it] : [],
        };
      });
    }
    candidates.push(() => {
      const dividend = mercantileLevel >= 15 ? 14 + Math.floor(mercantileLevel * 0.25) : 0;
      return {
        id: 'day_midday_trade',
        phase: 'Day',
        kind: 'market_shift',
        title: 'Midday Market Bell',
        floatText: dividend > 0 ? `Trade Surge (+${dividend}g)` : 'Midday Market Surge',
        statusMessage:
          dividend > 0
            ? `Daylight Event — Guild demand surges across Valenford; your trade ties yield +${dividend}g.`
            : 'Daylight Event — Midday guild bells shift demand for forged goods and timber across the realm.',
        color: '#34d399',
        gold: dividend,
        marketShift: { iron_ingot: 0.16, yew_timber: 0.14, healing_potion: 0.12 },
        skillBonus: { skillId: 'mercantile', xp: 0.3 },
      };
    });
  } else if (dayPhase === 'Dusk') {
    if (zoneId === 'coast' || zoneId === 'ironcrag' || zoneId === 'ruins') {
      candidates.push(() => {
        const mapRoll = Math.random() < Math.min(0.34, 0.1 + cartographyLevel * 0.0025);
        const it = createItemFromTemplate(
          mapRoll ? 'treasure_map' : zoneId === 'coast' ? 'silken_snare' : 'spiced_cider',
          1
        );
        return {
          id: 'dusk_smuggler_drift',
          phase: 'Dusk',
          kind: 'loot_drop',
          title: 'Twilight Smuggler Cache',
          floatText: 'Dusk Stash Spotted!',
          statusMessage: `Dusk Event — Long twilight shadows reveal a ${it?.name ?? 'smuggler stash'} nearby.`,
          color: '#fb923c',
          gold: 18 + Math.floor(Math.random() * 18),
          items: it ? [it] : [],
        };
      });
    }
    if (zoneId === 'caldera' || zoneId === 'ironcrag') {
      candidates.push(() => {
        const it = createItemFromTemplate(zoneId === 'caldera' ? 'mithril_ore' : 'coal', 2);
        return {
          id: 'dusk_ember_vent',
          phase: 'Dusk',
          kind: 'loot_drop',
          title: 'Cooling Vent Seam',
          floatText: 'Twilight Ore Seam!',
          statusMessage: 'Dusk Event — Cooling evening air cracks a shallow seam, spilling ore nearby.',
          color: '#f97316',
          gold: 10 + Math.floor(Math.random() * 14),
          items: it ? [it] : [],
        };
      });
    }
    candidates.push(() => {
      const cider = Math.random() < 0.45 ? createItemFromTemplate('spiced_cider', 1) : null;
      return {
        id: 'dusk_lantern_vigil',
        phase: 'Dusk',
        kind: 'vital_boon',
        title: 'Dusk Brazier Vigil',
        floatText: 'Dusk Warmth: +Rest & MP',
        statusMessage: 'Dusk Event — As twilight settles, hearth-warmth steadies your breath and spirit.',
        color: '#e8886f',
        items: cider ? [cider] : [],
        restoreRest: 18,
        restoreMp: 16,
      };
    });
    if (!isIndoors && (zoneId === 'woods' || zoneId === 'caldera')) {
      candidates.push(() => ({
        id: 'dusk_lantern_wisp',
        phase: 'Dusk',
        kind: 'sighting',
        title: 'Twilight Wisp Drift',
        floatText: 'A Lantern Wisp drifts by!',
        statusMessage: 'Dusk Event — A glowing Lantern Wisp floats out of the twilight brush ([T] to tame).',
        color: '#fbbf24',
        spawnCreature: {
          kind: 'lantern_wisp',
          name: 'Twilight Lantern-Wisp',
          hp: 58,
          damage: 11,
          speed: 2.9,
          disposition: 'neutral',
          isRanged: true,
          attackRange: 4.8,
          goldDrop: [12, 24],
          lootTable: ['fey_dust', 'arcane_herb', 'rune_tether'],
        },
      }));
    }
  } else {
    // Night
    candidates.push(() => {
      const it = createItemFromTemplate(
        zoneId === 'ruins' ? 'ectoplasm' : Math.random() < 0.5 ? 'fey_dust' : 'arcane_herb',
        1
      );
      return {
        id: 'night_starfall_wisp',
        phase: 'Night',
        kind: 'vital_boon',
        title: 'Starfall Aether Convergence',
        floatText: 'Starfall Boon: +MP & Magery',
        statusMessage: 'Night Event — Pale starlight pools around you, surging Mana and arcane focus.',
        color: '#93c5fd',
        items: it ? [it] : [],
        restoreMp: 30,
        skillBonus: { skillId: 'magery', xp: 0.45 },
      };
    });
    if (zoneId !== 'valenford') {
      candidates.push(() => {
        const it = createItemFromTemplate(
          zoneId === 'ruins'
            ? 'ectoplasm'
            : zoneId === 'caldera'
            ? 'wyvern_scale'
            : 'rune_tether',
          1
        );
        return {
          id: 'night_pale_reliquary',
          phase: 'Night',
          kind: 'loot_drop',
          title: 'Moonlit Reliquary Find',
          floatText: 'Moonlit Cache Uncovered!',
          statusMessage: `Night Event — Cold moonlight catches a forgotten ${it?.name ?? 'reliquary pouch'} nearby.`,
          color: '#c084fc',
          gold: 20 + Math.floor(Math.random() * 20),
          items: it ? [it] : [],
        };
      });
    }
    if (!isIndoors && (zoneId === 'woods' || zoneId === 'coast')) {
      candidates.push(() => ({
        id: 'night_lumimoth_flight',
        phase: 'Night',
        kind: 'sighting',
        title: 'Nocturnal Lumimoth',
        floatText: 'A Rare Lumimoth flutters near!',
        statusMessage: 'Night Event — A radiant Lumimoth glides through the night air ([T] to tame).',
        color: '#a78bfa',
        spawnCreature: {
          kind: 'lumimoth',
          name: 'Moonwing Lumimoth',
          hp: 52,
          damage: 9,
          speed: 3.2,
          disposition: 'friendly',
          isRanged: true,
          attackRange: 4.5,
          goldDrop: [10, 20],
          lootTable: ['fey_dust', 'arcane_herb'],
        },
      }));
    }
    if (!isIndoors && zoneId !== 'valenford' && hpRatio >= 0.35) {
      candidates.push(() => {
        const prowlerByZone: Record<
          Exclude<BiomeId, 'valenford'>,
          NonNullable<TimeRealmEventResult['spawnCreature']>
        > = {
          woods: {
            kind: 'wolf',
            name: 'Night-Stalker Wolf',
            hp: 64,
            damage: 13,
            speed: 3.55,
            disposition: 'hostile',
            goldDrop: [12, 24],
            lootTable: ['cured_hide', 'taming_treat', 'roasted_venison'],
          },
          coast: {
            kind: 'tide_drake',
            name: 'Moon-Tide Drake',
            hp: 86,
            damage: 16,
            speed: 3.2,
            disposition: 'hostile',
            isRanged: true,
            attackRange: 5.0,
            goldDrop: [18, 32],
            lootTable: ['silken_snare', 'spiced_cider', 'mana_potion'],
          },
          ironcrag: {
            kind: 'bandit_archer',
            name: 'Midnight Highwayman',
            hp: 76,
            damage: 15,
            speed: 3.15,
            disposition: 'hostile',
            isRanged: true,
            attackRange: 5.6,
            goldDrop: [22, 38],
            lootTable: ['iron_ore', 'bandage', 'treasure_map'],
          },
          caldera: {
            kind: 'ember_salamander',
            name: 'Night-Cinder Salamander',
            hp: 105,
            damage: 20,
            speed: 3.35,
            disposition: 'hostile',
            isRanged: true,
            attackRange: 5.2,
            goldDrop: [26, 44],
            lootTable: ['wyvern_scale', 'obsidian_shard', 'ember_lure'],
          },
          ruins: {
            kind: 'skeleton',
            name: 'Midnight Bone-Reaver',
            hp: 108,
            damage: 21,
            speed: 3.1,
            disposition: 'hostile',
            goldDrop: [28, 46],
            lootTable: ['ectoplasm', 'mana_potion', 'rune_tether'],
          },
        };
        const spec = prowlerByZone[zoneId as Exclude<BiomeId, 'valenford'>];
        return {
          id: 'night_nocturnal_prowl',
          phase: 'Night',
          kind: 'sighting',
          title: 'Nocturnal Prowler',
          floatText: `${spec.name} stalks the night!`,
          statusMessage: `Night Event — A ${spec.name} emerges from the darkness nearby!`,
          color: '#ef4444',
          spawnCreature: spec,
        };
      });
    }
  }

  if (candidates.length === 0) return null;
  return candidates[Math.floor(Math.random() * candidates.length)]();
}

export function rollTreasureDigLoot(
  tier: 1 | 2 | 3,
  zoneId: BiomeId,
  cartographyLevel: number
): { gold: number; items: GameItem[] } {
  const baseGold = tier === 3 ? 130 : tier === 2 ? 75 : 42;
  const bonusGold = Math.floor(Math.random() * (tier * 35)) + Math.round(cartographyLevel * 0.8);
  const gold = baseGold + bonusGold;

  const items: GameItem[] = [];
  const supplyPool =
    tier === 3
      ? ['mithril_ingot', 'obsidian_shard', 'wyvern_scale', 'ectoplasm', 'soul_seal', 'healing_potion', 'mana_potion']
      : tier === 2
      ? ['iron_ingot', 'steel_ingot', 'fey_dust', 'spider_venom', 'rune_tether', 'healing_potion']
      : ['copper_ingot', 'yew_timber', 'arcane_herb', 'taming_treat', 'healing_potion', 'mana_potion'];

  const pickA = supplyPool[Math.floor(Math.random() * supplyPool.length)];
  const pickB = supplyPool[Math.floor(Math.random() * supplyPool.length)];
  const itemA = createItemFromTemplate(pickA, tier === 3 ? 2 : 1);
  if (itemA) items.push(itemA);
  if (pickB !== pickA) {
    const itemB = createItemFromTemplate(pickB, 1);
    if (itemB) items.push(itemB);
  }

  // Chance at finding another higher-tier map inside buried caches
  if (Math.random() < 0.14 + cartographyLevel * 0.0025) {
    const bonusMap = createItemFromTemplate('treasure_map', 1);
    if (bonusMap) items.push(bonusMap);
  }

  // Roll a level- & tier-scaled piece of equipment using existing range & enchantment system
  const matPool: MaterialId[] =
    tier === 3 || zoneId === 'caldera' || zoneId === 'ruins'
      ? cartographyLevel >= 55
        ? ['mithril', 'obsidian', 'steel']
        : ['steel', 'mithril']
      : tier === 2 || zoneId === 'ironcrag'
      ? ['iron', 'steel', 'yew']
      : ['copper', 'iron', 'leather', 'oak'];

  const candidateBps = FORGE_BLUEPRINTS.filter((bp) =>
    bp.allowedMaterials.some((m) => matPool.includes(m))
  );
  if (candidateBps.length > 0) {
    const bp = candidateBps[Math.floor(Math.random() * candidateBps.length)];
    const validMats = bp.allowedMaterials.filter((m) => matPool.includes(m));
    const matId = validMats[Math.floor(Math.random() * validMats.length)];
    const styleOptions: VisualStyle[] = ['classic', 'serrated', 'crescent', 'runed'];
    const trimOptions: TrimStyle[] = ['brass', 'gold', 'crimson', 'azure'];
    const effSkill = Math.min(100, tier * 24 + Math.round(cartographyLevel * 0.65));
    const { item: relic } = rollCraftedEquipment({
      bp,
      materialId: matId,
      style: styleOptions[Math.floor(Math.random() * styleOptions.length)],
      trim: trimOptions[Math.floor(Math.random() * trimOptions.length)],
      dyeColor: tier === 3 ? '#7c3aed' : tier === 2 ? '#c89b3c' : '#28456c',
      skillLevel: effSkill,
      crafterName: 'Sunken Treasury',
    });
    const biomeLabels: Record<BiomeId, string> = {
      valenford: 'Valenford',
      woods: 'Elderwood Weald',
      coast: 'Moonstone Coast',
      ironcrag: 'Ironcrag Peaks',
      caldera: 'Emberforge Caldera',
      ruins: 'Sunken Ruins',
    };
    relic.description = `Unearthed buried treasure (${biomeLabels[zoneId]}). ${relic.description}`;
    items.push(relic);
  }

  return { gold, items };
}

// ============================================================
// FISHING SKILL SYSTEM (Water Proximity, Rods, Baits, Catch & Encounters)
// ============================================================

export interface FishableWaterSpot {
  wx: number;
  wy: number;
  otherWaterCount: number;
}

/**
 * Finds the nearest water tile within reach (dist <= 2.6) that has at least
 * 6 other water tiles in proximity (7x7 neighborhood), distinguishing rivers,
 * lakes, harbors, bays, and springs from isolated puddles or indoor wells.
 */
export function findFishableWaterSpot(
  wx: number,
  wy: number,
  tiles: string[][],
  isIndoors: boolean
): FishableWaterSpot | null {
  if (isIndoors || !tiles.length) return null;
  const h = tiles.length;
  const w = tiles[0].length;
  const px = Math.floor(wx + 0.5);
  const py = Math.floor(wy + 0.5);

  let best: FishableWaterSpot | null = null;
  let bestDistSq = 999;

  for (let dy = -2; dy <= 2; dy++) {
    for (let dx = -2; dx <= 2; dx++) {
      const tx = px + dx;
      const ty = py + dy;
      if (tx < 0 || tx >= w || ty < 0 || ty >= h) continue;
      if (tiles[ty][tx] !== 'water') continue;
      const distSq = (tx - wx) * (tx - wx) + (ty - wy) * (ty - wy);
      if (distSq > 7.2) continue;

      let otherWaterCount = 0;
      for (let ny = -3; ny <= 3; ny++) {
        const wy2 = ty + ny;
        if (wy2 < 0 || wy2 >= h) continue;
        const row = tiles[wy2];
        for (let nx = -3; nx <= 3; nx++) {
          if (nx === 0 && ny === 0) continue;
          const wx2 = tx + nx;
          if (wx2 < 0 || wx2 >= w) continue;
          if (row[wx2] === 'water') {
            otherWaterCount++;
            if (otherWaterCount >= 6 && distSq >= bestDistSq) break;
          }
        }
        if (otherWaterCount >= 6 && distSq >= bestDistSq) break;
      }

      if (otherWaterCount >= 6 && distSq < bestDistSq) {
        bestDistSq = distSq;
        best = { wx: tx, wy: ty, otherWaterCount };
      }
    }
  }

  return best;
}

export interface FishingGearAndBaitInfo {
  rodTier: number;
  rodName: string | null;
  rodEquipped: boolean;
  speedBonus: number;
  tierLuckBonus: number;
  treasureBonus: number;
  baitId: string | null;
  baitName: string | null;
}

const BAIT_PRIORITY: {
  id: string;
  name: string;
  speedBonus: number;
  tierLuckBonus: number;
  treasureBonus: number;
}[] = [
  { id: 'lure_mithril', name: 'Mithril Deep-Jig', speedBonus: 0.3, tierLuckBonus: 0.32, treasureBonus: 0.15 },
  { id: 'lure_fey', name: 'Luminous Fey-Fly', speedBonus: 0.25, tierLuckBonus: 0.24, treasureBonus: 0.1 },
  { id: 'lure_copper', name: 'Copper Spinner Lure', speedBonus: 0.2, tierLuckBonus: 0.16, treasureBonus: 0.06 },
  { id: 'bait_grub', name: 'Grub & Berry Bait', speedBonus: 0.15, tierLuckBonus: 0.1, treasureBonus: 0.02 },
];

export function getPlayerFishingGearAndBait(player: {
  equipment: Partial<Record<EquipSlot, GameItem>>;
  inventory: GameItem[];
}): FishingGearAndBaitInfo {
  const matTier = (it?: GameItem): number => {
    if (!it || it.visuals?.archetype !== 'fishing_rod') return 0;
    const m = it.visuals.material;
    if (m === 'mithril' || m === 'obsidian') return 3;
    if (m === 'yew' || m === 'steel') return 2;
    return 1;
  };

  let bestTier = 0;
  let rodName: string | null = null;
  let rodEquipped = false;

  const offhandTier = matTier(player.equipment.offhand);
  const weaponTier = matTier(player.equipment.weapon);
  if (offhandTier >= weaponTier && offhandTier > 0) {
    bestTier = offhandTier;
    rodName = player.equipment.offhand?.name ?? null;
    rodEquipped = true;
  } else if (weaponTier > 0) {
    bestTier = weaponTier;
    rodName = player.equipment.weapon?.name ?? null;
    rodEquipped = true;
  }

  for (const item of player.inventory) {
    const t = matTier(item);
    if (t > bestTier) {
      bestTier = t;
      rodName = item.name;
      rodEquipped = false;
    }
  }

  const rodMult = rodEquipped ? 1.0 : 0.7;
  const rodSpeed = bestTier * 0.09 * rodMult;
  const rodLuck = bestTier * 0.08 * rodMult;
  const rodTreasure = bestTier * 0.035 * rodMult;

  let chosenBait: (typeof BAIT_PRIORITY)[number] | null = null;
  for (const b of BAIT_PRIORITY) {
    if (player.inventory.some((it) => it.templateId === b.id && it.quantity > 0)) {
      chosenBait = b;
      break;
    }
  }

  return {
    rodTier: bestTier,
    rodName,
    rodEquipped,
    speedBonus: rodSpeed + (chosenBait?.speedBonus ?? 0),
    tierLuckBonus: rodLuck + (chosenBait?.tierLuckBonus ?? 0),
    treasureBonus: rodTreasure + (chosenBait?.treasureBonus ?? 0),
    baitId: chosenBait?.id ?? null,
    baitName: chosenBait?.name ?? null,
  };
}

export interface FishingCatchResult {
  kind: 'fish' | 'treasure_map' | 'sunken_treasure' | 'rare_enemy';
  tier: 1 | 2 | 3 | 4;
  xpGain: number;
  gold: number;
  fame: number;
  items: GameItem[];
  title: string;
  floatText: string;
  statusMessage: string;
  color: string;
  spawnEnemy?: NonNullable<TimeRealmEventResult['spawnCreature']>;
}

export function rollFishingCatch(params: {
  fishingLevel: number;
  cartographyLevel: number;
  zoneId: BiomeId;
  dayPhase: TimeRealmEventResult['phase'];
  gear: FishingGearAndBaitInfo;
}): FishingCatchResult {
  const { fishingLevel, cartographyLevel, zoneId, dayPhase, gear } = params;
  const lv = Math.max(0, Math.min(100, fishingLevel));

  // 1. Check Rare Enemy Spawn (higher Fishing & deep jigs increase odds up to ~7%)
  const enemyChance =
    (lv >= 20 ? 0.015 : 0.006) +
    lv * 0.0004 +
    (gear.baitId === 'lure_mithril' ? 0.025 : gear.baitId === 'lure_fey' ? 0.01 : 0);

  if (Math.random() < enemyChance) {
    const enemyByZone: Record<BiomeId, NonNullable<TimeRealmEventResult['spawnCreature']>> = {
      valenford: {
        kind: 'crab',
        name: 'Giant Snapping River-Crab',
        hp: Math.round(52 + lv * 0.45),
        damage: Math.round(9 + lv * 0.1),
        speed: 2.5,
        disposition: 'hostile',
        goldDrop: [18, 36],
        lootTable: ['fish_pike', 'fish_trout', 'copper_ingot', 'treasure_map'],
      },
      woods: {
        kind: 'jelly_wisp',
        name: 'Luminous Brook-Wisp',
        hp: Math.round(62 + lv * 0.5),
        damage: Math.round(12 + lv * 0.12),
        speed: 2.75,
        disposition: 'hostile',
        isRanged: true,
        attackRange: 4.8,
        goldDrop: [22, 42],
        lootTable: ['fey_dust', 'fish_moonbass', 'mana_potion', 'lure_fey'],
      },
      ironcrag: {
        kind: 'crab',
        name: 'Iron-Shell Mire-Crab',
        hp: Math.round(82 + lv * 0.6),
        damage: Math.round(14 + lv * 0.14),
        speed: 2.45,
        disposition: 'hostile',
        goldDrop: [28, 50],
        lootTable: ['iron_ore', 'fish_cinderloach', 'steel_ingot', 'treasure_map'],
      },
      coast: {
        kind: 'tide_drake',
        name: 'Reef-Tide Drake',
        hp: Math.round(88 + lv * 0.65),
        damage: Math.round(15 + lv * 0.15),
        speed: 3.05,
        disposition: 'hostile',
        isRanged: true,
        attackRange: 5.0,
        goldDrop: [30, 56],
        lootTable: ['fish_snapper', 'fish_reefeel', 'silken_snare', 'treasure_map'],
      },
      caldera: {
        kind: 'ember_salamander',
        name: 'Thermal Oasis Salamander',
        hp: Math.round(108 + lv * 0.7),
        damage: Math.round(19 + lv * 0.16),
        speed: 3.15,
        disposition: 'hostile',
        isRanged: true,
        attackRange: 5.2,
        goldDrop: [36, 68],
        lootTable: ['wyvern_scale', 'fish_cinderloach', 'obsidian_shard', 'ember_lure'],
      },
      ruins: {
        kind: 'skeleton',
        name: 'Drowned Crypt-Knight',
        hp: Math.round(112 + lv * 0.75),
        damage: Math.round(20 + lv * 0.16),
        speed: 2.95,
        disposition: 'hostile',
        goldDrop: [40, 74],
        lootTable: ['ectoplasm', 'fish_abyssray', 'mithril_ingot', 'treasure_map'],
      },
    };
    const spec = enemyByZone[zoneId];
    const bonusFish = createItemFromTemplate(lv >= 50 ? 'fish_reefeel' : 'fish_pike', 1);
    return {
      kind: 'rare_enemy',
      tier: lv >= 75 ? 4 : lv >= 50 ? 3 : lv >= 25 ? 2 : 1,
      xpGain: Number((1.1 + lv * 0.015).toFixed(2)),
      gold: 0,
      fame: 8,
      items: [bonusFish],
      title: `Hooked ${spec.name}!`,
      floatText: `Hooked: ${spec.name}!`,
      statusMessage: `Your line thrashes violently—a ${spec.name} surges onto the bank!`,
      color: '#ef4444',
      spawnEnemy: spec,
    };
  }

  // 2. Check Weathered Treasure Map (scales with Fishing + Cartography + Lures)
  const mapChance =
    (lv >= 15 ? 0.018 : 0.005) +
    lv * 0.00095 +
    cartographyLevel * 0.00035 +
    gear.treasureBonus * 0.55;

  if (Math.random() < mapChance) {
    const mapItem = createItemFromTemplate('treasure_map', 1);
    return {
      kind: 'treasure_map',
      tier: lv >= 60 ? 3 : 2,
      xpGain: Number((1.05 + lv * 0.012).toFixed(2)),
      gold: Math.round(8 + lv * 0.2),
      fame: 10,
      items: [mapItem],
      title: 'Bottle & Treasure Map',
      floatText: 'Reeled in: Weathered Treasure Map!',
      statusMessage: 'You haul up a wax-sealed bottle containing a Weathered Treasure Map!',
      color: '#fbbf24',
    };
  }

  // 3. Check Sunken Treasure (Gold, rare mats, and chance at rolled Relic gear)
  const sunkenChance = 0.025 + lv * 0.0014 + gear.treasureBonus;
  if (Math.random() < sunkenChance) {
    const t: 1 | 2 | 3 = lv >= 65 ? 3 : lv >= 30 ? 2 : 1;
    const gold =
      (t === 3 ? 58 : t === 2 ? 34 : 18) +
      Math.floor(Math.random() * (18 * t)) +
      Math.round(lv * 0.45);
    const items: GameItem[] = [];
    const matPool =
      t === 3
        ? ['mithril_ingot', 'obsidian_shard', 'fey_dust', 'ectoplasm', 'lure_mithril']
        : t === 2
        ? ['iron_ingot', 'steel_ingot', 'yew_timber', 'lure_fey', 'healing_potion']
        : ['copper_ingot', 'oak_timber', 'lure_copper', 'mana_potion'];
    items.push(createItemFromTemplate(matPool[Math.floor(Math.random() * matPool.length)], 1));

    let relicName = '';
    if (lv >= 30 && Math.random() < 0.35 + lv * 0.004) {
      const matOpts: MaterialId[] =
        t === 3 ? ['mithril', 'steel', 'yew'] : ['iron', 'copper', 'oak', 'leather'];
      const cands = FORGE_BLUEPRINTS.filter((bp) =>
        bp.allowedMaterials.some((m) => matOpts.includes(m))
      );
      if (cands.length > 0) {
        const bp = cands[Math.floor(Math.random() * cands.length)];
        const validMats = bp.allowedMaterials.filter((m) => matOpts.includes(m));
        const matId = validMats[Math.floor(Math.random() * validMats.length)];
        const { item: relic } = rollCraftedEquipment({
          bp,
          materialId: matId,
          style: Math.random() < 0.35 ? 'runed' : 'classic',
          trim: 'gold',
          dyeColor: '#0284c7',
          skillLevel: Math.min(100, lv + 10),
          crafterName: 'Sunken Depths',
        });
        relic.description = `Barnacle-worn relic salvaged while fishing. ${relic.description}`;
        items.push(relic);
        relicName = ` + ${relic.name}`;
      }
    }

    return {
      kind: 'sunken_treasure',
      tier: t,
      xpGain: Number((0.95 + t * 0.25).toFixed(2)),
      gold,
      fame: 6 * t,
      items,
      title: 'Sunken Coffer',
      floatText: `Sunken Coffer: +${gold}g${relicName}!`,
      statusMessage: `You snag a waterlogged coffer holding ${gold}g, ${items[0].name}${relicName}!`,
      color: '#38bdf8',
    };
  }

  // 4. Roll Tiered Fish Catch (multiple types per tier, biome & dusk/night aware)
  const nightBonus = dayPhase === 'Dusk' || dayPhase === 'Night' ? 0.08 : 0;
  const luck = gear.tierLuckBonus + nightBonus;
  let fishTier: 1 | 2 | 3 | 4 = 1;

  if (lv >= 75 && Math.random() < Math.min(0.45, 0.14 + (lv - 75) * 0.008 + luck * 0.45)) {
    fishTier = 4;
  } else if (lv >= 50 && Math.random() < Math.min(0.55, 0.22 + (lv - 50) * 0.007 + luck * 0.5)) {
    fishTier = 3;
  } else if (lv >= 25 && Math.random() < Math.min(0.7, 0.36 + (lv - 25) * 0.008 + luck * 0.55)) {
    fishTier = 2;
  }

  let pool: string[];
  if (fishTier === 4) {
    pool =
      zoneId === 'coast' || zoneId === 'ruins'
        ? ['fish_abyssray', 'fish_sturgeon', 'fish_astralkoi']
        : ['fish_sturgeon', 'fish_astralkoi', 'fish_abyssray'];
  } else if (fishTier === 3) {
    pool =
      zoneId === 'caldera' || zoneId === 'ironcrag'
        ? ['fish_cinderloach', 'fish_moonbass', 'fish_reefeel']
        : zoneId === 'coast'
        ? ['fish_reefeel', 'fish_moonbass', 'fish_cinderloach']
        : ['fish_moonbass', 'fish_reefeel', 'fish_cinderloach'];
  } else if (fishTier === 2) {
    pool =
      zoneId === 'coast'
        ? ['fish_snapper', 'fish_pike', 'fish_carp']
        : ['fish_pike', 'fish_carp', 'fish_snapper'];
  } else {
    pool = ['fish_minnow', 'fish_trout', 'fish_sunfish'];
  }

  const pickedId = pool[Math.floor(Math.random() * pool.length)];
  const qty = fishTier === 1 && Math.random() < Math.min(0.4, 0.1 + lv * 0.004) ? 2 : 1;
  const fishItem = createItemFromTemplate(pickedId, qty);
  const tierColor =
    fishTier === 4
      ? '#c084fc'
      : fishTier === 3
      ? '#38bdf8'
      : fishTier === 2
      ? '#34d399'
      : '#93c5fd';

  return {
    kind: 'fish',
    tier: fishTier,
    xpGain: Number((0.45 + fishTier * 0.28).toFixed(2)),
    gold: 0,
    fame: fishTier >= 3 ? fishTier : 0,
    items: [fishItem],
    title: fishItem.name,
    floatText: `Caught ${qty > 1 ? `${qty}x ` : ''}${fishItem.name}!`,
    statusMessage: `Landed ${qty > 1 ? `${qty}x ` : ''}${fishItem.name} (Tier ${fishTier} Catch).`,
    color: tierColor,
  };
}

// ============================================================
// EXPANSION SYSTEMS: WEATHER, BUFFS, DURABILITY, SALVAGE,
// RUNECRAFT, LOCKPICKING, ANGLER'S LOG & BOUNTY CONTRACTS
// ============================================================

export const BIOME_WEATHER_META: Record<
  WeatherKind,
  { label: string; color: string; hint: string }
> = {
  clear: {
    label: 'Clear Skies',
    color: '#cbd5e1',
    hint: 'Calm travel & steady stamina recovery.',
  },
  rain: {
    label: 'Silver Rain',
    color: '#38bdf8',
    hint: '+22% Fishing bite speed & gentle mist.',
  },
  storm: {
    label: 'Tempest',
    color: '#60a5fa',
    hint: '+35% Fishing rare odds · Wear a Cloak or Feast/Ward to shield speed.',
  },
  fog: {
    label: 'Dense Fog',
    color: '#94a3b8',
    hint: 'Softly narrows view · Lantern Oil cuts right through the mist.',
  },
  blizzard: {
    label: 'Highland Blizzard',
    color: '#bae6fd',
    hint: 'Biting wind taxes stamina unless wearing a Cloak, Armor or Frost-Skin Tonic.',
  },
  heatwave: {
    label: 'Caldera Heatwave',
    color: '#fb923c',
    hint: 'Scorching air increases thirst unless cooled by Fire-Ward Draught or Feast.',
  },
};

export function rollNextWeather(zoneId: BiomeId, prevWeather: WeatherKind): WeatherKind {
  const poolByZone: Record<BiomeId, WeatherKind[]> = {
    valenford: ['clear', 'clear', 'clear', 'rain', 'fog'],
    woods: ['clear', 'clear', 'rain', 'rain', 'fog'],
    coast: ['clear', 'clear', 'rain', 'storm', 'fog'],
    ironcrag: ['clear', 'clear', 'rain', 'blizzard', 'fog'],
    caldera: ['clear', 'clear', 'heatwave', 'heatwave', 'storm'],
    ruins: ['fog', 'fog', 'clear', 'rain', 'storm'],
  };
  const pool = poolByZone[zoneId] ?? ['clear'];
  // Avoid repeating heavy hazards twice in a row so weather stays dynamic
  const filtered =
    prevWeather !== 'clear' && Math.random() < 0.65
      ? pool.filter((w) => w === 'clear' || w !== prevWeather)
      : pool;
  const src = filtered.length > 0 ? filtered : pool;
  return src[Math.floor(Math.random() * src.length)];
}

export interface EffectiveBuffModifiers {
  dmgMult: number;
  spellMult: number;
  armorBonus: number;
  maxHpBonus: number;
  speedMult: number;
  stamRegenMult: number;
  mpRegenMult: number;
  critBonus: number;
  treasureLuckBonus: number;
  carryWeightBonus: number;
  elementalResist: number;
  fireImmune: boolean;
  frostImmune: boolean;
  nightSight: boolean;
  venomSlow: boolean;
}

export function getEffectiveBuffModifiers(
  buffs: TimedBuff[] | undefined,
  isDarkHours = false
): EffectiveBuffModifiers {
  const mods: EffectiveBuffModifiers = {
    dmgMult: 1,
    spellMult: 1,
    armorBonus: 0,
    maxHpBonus: 0,
    speedMult: 1,
    stamRegenMult: 1,
    mpRegenMult: 1,
    critBonus: 0,
    treasureLuckBonus: 0,
    carryWeightBonus: 0,
    elementalResist: 0,
    fireImmune: false,
    frostImmune: false,
    nightSight: false,
    venomSlow: false,
  };
  if (!buffs || buffs.length === 0) return mods;
  for (const b of buffs) {
    if (b.remainingSec <= 0) continue;
    switch (b.kind) {
      case 'fire_ward':
        mods.fireImmune = true;
        mods.elementalResist += 0.25;
        break;
      case 'frost_skin':
        mods.frostImmune = true;
        mods.armorBonus += 8;
        break;
      case 'stamina_surge':
        mods.speedMult += 0.14;
        mods.stamRegenMult += 0.45;
        break;
      case 'night_sight':
        mods.nightSight = true;
        if (isDarkHours) mods.critBonus += 0.12;
        break;
      case 'venom_edge':
        mods.dmgMult += 0.22;
        mods.venomSlow = true;
        break;
      case 'treasure_luck':
        mods.treasureLuckBonus += 0.2;
        break;
      case 'iron_stomach':
        mods.maxHpBonus += 15;
        mods.dmgMult += 0.12;
        break;
      case 'mana_clarity':
        mods.mpRegenMult += 0.25;
        mods.spellMult += 0.12;
        break;
      case 'well_fed_feast':
        mods.carryWeightBonus += 25;
        mods.dmgMult += 0.1;
        mods.spellMult += 0.1;
        mods.fireImmune = true;
        mods.frostImmune = true;
        break;
    }
  }
  return mods;
}

export function isItemWorn(item?: Partial<GameItem> | null): boolean {
  if (!item || item.category !== 'equipment') return false;
  return typeof item.maxDurability === 'number' && item.maxDurability > 0 && (item.durability ?? 1) <= 0;
}

/**
 * Equipment hitting 0 durability becomes *Worn* (-30% combat stats) instead of breaking permanently.
 */
export function getItemEffectiveMultiplier(item?: Partial<GameItem> | null): number {
  return isItemWorn(item) ? 0.7 : 1.0;
}

export function getBestCarriedArrows(inventory: GameItem[]): {
  templateId: string | null;
  name: string;
  bonusDmg: number;
  critBonus: number;
  quantity: number;
} {
  const tiers = [
    { templateId: 'mithril_arrow', name: 'Mithril Broadhead', bonusDmg: 14, critBonus: 0.05 },
    { templateId: 'iron_arrow', name: 'Bodkin Iron Arrow', bonusDmg: 8, critBonus: 0.02 },
    { templateId: 'copper_arrow', name: 'Copper Arrow', bonusDmg: 4, critBonus: 0 },
  ];
  for (const t of tiers) {
    const qty = inventory
      .filter((i) => i.templateId === t.templateId && i.quantity > 0)
      .reduce((s, i) => s + i.quantity, 0);
    if (qty > 0) {
      return { ...t, quantity: qty };
    }
  }
  // Unlimited light wooden shafts fallback so bows never soft-lock!
  return { templateId: null, name: 'Light Training Arrow', bonusDmg: 0, critBonus: 0, quantity: 999 };
}

export interface ItemComparisonDeltas {
  hasEquipped: boolean;
  dmgDelta: number;
  armorDelta: number;
  magicDelta: number;
  critDeltaPct: number;
  weightDelta: number;
}

export function getItemComparisonDeltas(
  candidate: Omit<GameItem, 'id' | 'quantity'> & { id?: string; quantity?: number },
  equipped?: GameItem | null
): ItemComparisonDeltas | null {
  if (candidate.category !== 'equipment' || !candidate.slot || candidate.isUnidentified) return null;
  const candMult = getItemEffectiveMultiplier(candidate);
  const candDmg = Math.round((candidate.damage ?? 0) * candMult);
  const candArmor = Math.round((candidate.armor ?? 0) * candMult);
  const candMagic = Math.round((candidate.magicBonus ?? 0) * candMult);
  const candCrit = Math.round((candidate.critBonus ?? 0) * 100);
  const candWeight = getItemUnitWeight(candidate);

  if (!equipped || (candidate.id && equipped.id === candidate.id)) {
    return {
      hasEquipped: false,
      dmgDelta: candDmg,
      armorDelta: candArmor,
      magicDelta: candMagic,
      critDeltaPct: candCrit,
      weightDelta: candWeight,
    };
  }
  const eqMult = getItemEffectiveMultiplier(equipped);
  return {
    hasEquipped: true,
    dmgDelta: candDmg - Math.round((equipped.damage ?? 0) * eqMult),
    armorDelta: candArmor - Math.round((equipped.armor ?? 0) * eqMult),
    magicDelta: candMagic - Math.round((equipped.magicBonus ?? 0) * eqMult),
    critDeltaPct: candCrit - Math.round((equipped.critBonus ?? 0) * 100),
    weightDelta: Number((candWeight - getItemUnitWeight(equipped)).toFixed(1)),
  };
}

export function rollGearSalvage(item: GameItem): {
  items: GameItem[];
  skillId: 'blacksmithing' | 'tailoring';
  xpGain: number;
} {
  const mat = item.visuals?.material ?? 'copper';
  const matRes = MATERIAL_TO_RESOURCE_ID[mat] ?? 'copper_ingot';
  const qty = item.isSuperior ? 2 : 1;
  const items: GameItem[] = [createItemFromTemplate(matRes, qty)];
  if ((item.enchantment || item.quality === 'Masterwork' || item.quality === 'Legendary') && Math.random() < 0.65) {
    items.push(createItemFromTemplate('fey_dust', 1));
  }
  const isMetal = mat === 'copper' || mat === 'iron' || mat === 'steel' || mat === 'mithril' || mat === 'obsidian';
  return {
    items,
    skillId: isMetal ? 'blacksmithing' : 'tailoring',
    xpGain: Number((0.45 + (MATERIALS[mat]?.tier ?? 1) * 0.2).toFixed(2)),
  };
}

export function createUnidentifiedRelic(tier: 1 | 2 | 3, zoneId: BiomeId): GameItem {
  const tierLabels: Record<1 | 2 | 3, string> = {
    1: 'Weathered Unidentified Relic',
    2: 'Runed Unidentified Relic',
    3: 'Ancient Sovereign Relic',
  };
  const slotPool: EquipSlot[] = ['weapon', 'offhand', 'head', 'chest', 'ring', 'necklace', 'cloak'];
  const slot = slotPool[Math.floor(Math.random() * slotPool.length)];
  const matPool: MaterialId[] =
    tier === 3 ? ['mithril', 'obsidian', 'steel'] : tier === 2 ? ['iron', 'steel', 'yew'] : ['copper', 'iron', 'oak', 'leather'];
  const mat = matPool[Math.floor(Math.random() * matPool.length)];
  const cands = FORGE_BLUEPRINTS.filter((b) => b.slot === slot && b.allowedMaterials.includes(mat));
  const bp = cands[0] ?? FORGE_BLUEPRINTS[Math.floor(Math.random() * FORGE_BLUEPRINTS.length)];
  const validMat = bp.allowedMaterials.includes(mat) ? mat : bp.allowedMaterials[0];
  return {
    id: `relic_${Date.now().toString(36)}_${Math.random().toString(36).slice(2, 6)}`,
    templateId: `unidentified_relic_t${tier}`,
    name: `${tierLabels[tier]} (${bp.slot})`,
    category: 'equipment',
    slot: bp.slot,
    stackable: false,
    quantity: 1,
    baseValue: 35 * tier,
    weight: 1.8,
    isUnidentified: true,
    quality: tier === 3 ? 'Masterwork' : tier === 2 ? 'Fine' : 'Standard',
    description: `Mysterious ${zoneId} artifact sealed in ancient wards. Click Identify in your Pack to reveal its true stats (trains Runecraft).`,
    visuals: {
      archetype: bp.archetype,
      material: validMat,
      style: 'runed',
      trim: 'azure',
      dyeColor: tier === 3 ? '#7c3aed' : '#28456c',
    },
  };
}

export function identifyRelicItem(relic: GameItem, runecraftLevel: number): {
  identified: GameItem;
  xpGain: number;
} {
  const tierGuess: 1 | 2 | 3 = relic.templateId.includes('t3') ? 3 : relic.templateId.includes('t2') ? 2 : 1;
  const vis = relic.visuals ?? {
    archetype: 'broadsword',
    material: tierGuess === 3 ? 'mithril' : tierGuess === 2 ? 'iron' : 'copper',
    style: 'runed',
    trim: 'gold',
    dyeColor: '#7c3aed',
  };
  const bp = FORGE_BLUEPRINTS.find((b) => b.archetype === vis.archetype) ?? FORGE_BLUEPRINTS[2];
  const validMat = bp.allowedMaterials.includes(vis.material) ? vis.material : bp.allowedMaterials[0];
  const styles: VisualStyle[] = ['classic', 'serrated', 'crescent', 'runed'];
  const trims: TrimStyle[] = ['brass', 'gold', 'crimson', 'azure'];
  const effSkill = Math.min(100, tierGuess * 22 + Math.round(runecraftLevel * 0.65) + 18);
  const { item } = rollCraftedEquipment({
    bp,
    materialId: validMat,
    style: styles[Math.floor(Math.random() * styles.length)],
    trim: trims[Math.floor(Math.random() * trims.length)],
    dyeColor: vis.dyeColor,
    skillLevel: effSkill,
    crafterName: 'Unsealed Relic',
  });
  item.id = relic.id;
  item.isUnidentified = false;
  item.description = `Identified antique artifact. ${item.description}`;
  return {
    identified: item,
    xpGain: Number((0.9 + tierGuess * 0.55).toFixed(2)),
  };
}

export interface RuneEtchRecipe {
  id: string;
  name: string;
  minRunecraft: number;
  targetType: 'weapon' | 'armor';
  enchantment: ItemEnchantment;
  extraReagent?: { templateId: string; name: string; qty: number };
}

export const RUNE_ETCH_RECIPES: RuneEtchRecipe[] = [
  {
    id: 'rune_keen',
    name: 'Rune of Keen Edge',
    minRunecraft: 0,
    targetType: 'weapon',
    enchantment: {
      id: 'keen_edge',
      suffix: 'of Keen Edge',
      label: '+2 Min DMG, +3 Max DMG',
      minDmgBonus: 2,
      maxDmgBonus: 3,
    },
  },
  {
    id: 'rune_frost',
    name: 'Rune of Rime & Arcana',
    minRunecraft: 20,
    targetType: 'weapon',
    enchantment: {
      id: 'frostbite',
      suffix: 'of Frostbite',
      label: '+2–3 DMG, +5 Arcane, +3% Crit',
      minDmgBonus: 2,
      maxDmgBonus: 3,
      magicBonus: 5,
      critBonus: 0.03,
    },
    extraReagent: { templateId: 'fey_dust', name: 'Luminous Fey-Pollen', qty: 1 },
  },
  {
    id: 'rune_fortitude',
    name: 'Rune of Iron Fortitude',
    minRunecraft: 0,
    targetType: 'armor',
    enchantment: {
      id: 'reinforcement',
      suffix: 'of Fortitude',
      label: '+3 Defense, +20 Durability',
      armorBonus: 3,
      durabilityBonus: 20,
    },
  },
  {
    id: 'rune_windstep',
    name: 'Rune of Windstep',
    minRunecraft: 25,
    targetType: 'armor',
    enchantment: {
      id: 'windstep',
      suffix: 'of Windstep',
      label: '+4% Move Speed, +2 DEF, +4 Arcane',
      armorBonus: 2,
      speedBonus: 0.04,
      magicBonus: 4,
    },
    extraReagent: { templateId: 'fey_dust', name: 'Luminous Fey-Pollen', qty: 1 },
  },
];

export function attemptLockpick(lockTier: 1 | 2 | 3, tinkeringSkill: number): {
  success: boolean;
  pickBroken: boolean;
  chancePct: number;
  xpGain: number;
} {
  const baseOdds = lockTier === 1 ? 0.62 : lockTier === 2 ? 0.42 : 0.25;
  const skillBoost = Math.min(0.68, tinkeringSkill * 0.0068);
  const chance = Math.max(0.18, Math.min(0.96, baseOdds + skillBoost));
  const success = Math.random() < chance;
  // Fair anti-frustration rule: high Tinkering often preserves picks even on miss!
  const keepPickChance = Math.min(0.65, 0.2 + tinkeringSkill * 0.0055);
  const pickBroken = !success && Math.random() >= keepPickChance;
  return {
    success,
    pickBroken,
    chancePct: Math.round(chance * 100),
    xpGain: Number(((success ? 0.95 : 0.35) + lockTier * 0.4).toFixed(2)),
  };
}

export interface FishSpeciesMeta {
  templateId: string;
  name: string;
  tier: 1 | 2 | 3 | 4;
  minWeightLb: number;
  maxWeightLb: number;
  regions: string;
}

export const FISHING_COMPENDIUM_SPECIES: FishSpeciesMeta[] = [
  { templateId: 'fish_minnow', name: 'Silverwind Minnow', tier: 1, minWeightLb: 0.2, maxWeightLb: 0.9, regions: 'All fresh streams' },
  { templateId: 'fish_trout', name: 'Brook Trout', tier: 1, minWeightLb: 0.8, maxWeightLb: 3.4, regions: 'Valenford & Woods' },
  { templateId: 'fish_sunfish', name: 'Spotted Sunfish', tier: 1, minWeightLb: 0.5, maxWeightLb: 2.2, regions: 'Valenford & Coast' },
  { templateId: 'fish_pike', name: 'River Pike', tier: 2, minWeightLb: 2.8, maxWeightLb: 11.5, regions: 'Woods & Ironcrag' },
  { templateId: 'fish_snapper', name: 'Coastal Snapper', tier: 2, minWeightLb: 2.2, maxWeightLb: 9.8, regions: 'Sunlit Coast' },
  { templateId: 'fish_carp', name: 'Amber Carp', tier: 2, minWeightLb: 3.0, maxWeightLb: 13.0, regions: 'Valenford & Woods' },
  { templateId: 'fish_moonbass', name: 'Moonscale Bass', tier: 3, minWeightLb: 4.5, maxWeightLb: 16.5, regions: 'Woods, Coast & Ruins' },
  { templateId: 'fish_reefeel', name: 'Crimson Reef-Eel', tier: 3, minWeightLb: 3.8, maxWeightLb: 18.2, regions: 'Sunlit Coast' },
  { templateId: 'fish_cinderloach', name: 'Cinder-Fin Loach', tier: 3, minWeightLb: 3.2, maxWeightLb: 14.4, regions: 'Ironcrag & Caldera' },
  { templateId: 'fish_sturgeon', name: 'Gilded Leviathan Sturgeon', tier: 4, minWeightLb: 16.0, maxWeightLb: 58.0, regions: 'Deep Rivers & Coast' },
  { templateId: 'fish_astralkoi', name: 'Astral Koi', tier: 4, minWeightLb: 9.0, maxWeightLb: 32.0, regions: 'Sacred Springs & Ruins' },
  { templateId: 'fish_abyssray', name: 'Obsidian Abyss-Ray', tier: 4, minWeightLb: 18.0, maxWeightLb: 64.0, regions: 'Deep Coast & Ruins' },
];

export const FISHING_MILESTONES = [
  { speciesGoal: 3, label: 'River Apprentice', rewardGold: 45, rewardFame: 20, rewardItem: 'lure_copper', rewardQty: 3 },
  { speciesGoal: 6, label: 'Coastline Journeyman', rewardGold: 95, rewardFame: 40, rewardItem: 'lure_fey', rewardQty: 3 },
  { speciesGoal: 9, label: 'Deepwater Artisan', rewardGold: 160, rewardFame: 75, rewardItem: 'lure_mithril', rewardQty: 4 },
  { speciesGoal: 12, label: 'Grandmaster Angler of Valenford', rewardGold: 320, rewardFame: 150, rewardItem: 'angler_crown_chowder', rewardQty: 3 },
];

export function rollFishCatchWeightLb(templateId: string, fishingLevel: number): number {
  const meta = FISHING_COMPENDIUM_SPECIES.find((s) => s.templateId === templateId);
  if (!meta) return 1.0;
  const skillBoost = Math.min(0.45, Math.max(0, fishingLevel) * 0.0045);
  const roll = Math.min(1, Math.pow(Math.random(), 1.15 - skillBoost));
  return Number((meta.minWeightLb + (meta.maxWeightLb - meta.minWeightLb) * roll).toFixed(1));
}

export function createInitialFishingStats(): FishingStats {
  return {
    totalCaught: 0,
    coffersOpened: 0,
    mapsFished: 0,
    monstersHooked: 0,
    species: {},
    claimedMilestones: [],
  };
}

export function rollBountyContracts(existingIds: string[] = []): GuildContract[] {
  const pool: Omit<GuildContract, 'progress' | 'completed' | 'claimed'>[] = [
    {
      id: 'bounty_wolves',
      title: 'Cull Timber Wolves',
      kind: 'hunt',
      targetKey: 'wolf',
      targetLabel: 'Timber / Night Wolves',
      goal: 4,
      rewardGold: 65,
      rewardFame: 20,
      rewardRep: 6,
      rewardSkill: 'tactics',
      rewardXp: 1.5,
    },
    {
      id: 'bounty_bandits',
      title: 'Break Highway Raiders',
      kind: 'hunt',
      targetKey: 'bandit',
      targetLabel: 'Ironcrag Bandits',
      goal: 4,
      rewardGold: 95,
      rewardFame: 28,
      rewardRep: 10,
      rewardSkill: 'swordsmanship',
      rewardXp: 1.8,
    },
    {
      id: 'bounty_skeletons',
      title: 'Purge Risen Knights',
      kind: 'hunt',
      targetKey: 'skeleton',
      targetLabel: 'Haunted Ruins Undead',
      goal: 4,
      rewardGold: 135,
      rewardFame: 40,
      rewardRep: 12,
      rewardSkill: 'archery',
      rewardXp: 2.0,
    },
    {
      id: 'bounty_trout',
      title: 'Valenford Mess Hall Catch',
      kind: 'fish',
      targetKey: 'fish_trout',
      targetLabel: 'Brook Trout (or any Fish)',
      goal: 4,
      rewardGold: 60,
      rewardFame: 18,
      rewardRep: 5,
      rewardSkill: 'fishing',
      rewardXp: 1.6,
    },
    {
      id: 'bounty_moonbass',
      title: 'Apothecary Moonscale Order',
      kind: 'fish',
      targetKey: 'fish_moonbass',
      targetLabel: 'Tier II+ Fish Caught',
      goal: 3,
      rewardGold: 110,
      rewardFame: 32,
      rewardRep: 8,
      rewardSkill: 'alchemy',
      rewardXp: 1.8,
    },
    {
      id: 'bounty_forge_ingots',
      title: 'Garrison Armory Supply',
      kind: 'craft',
      targetKey: 'ingot',
      targetLabel: 'Ingots Smelted / Items Forged',
      goal: 3,
      rewardGold: 85,
      rewardFame: 24,
      rewardRep: 8,
      rewardSkill: 'blacksmithing',
      rewardXp: 1.7,
    },
    {
      id: 'bounty_field_brews',
      title: 'Frontier Relief Tonics',
      kind: 'craft',
      targetKey: 'consumable',
      targetLabel: 'Potions, Meals or Kits Crafted',
      goal: 3,
      rewardGold: 75,
      rewardFame: 22,
      rewardRep: 8,
      rewardSkill: 'cooking',
      rewardXp: 1.6,
    },
  ];
  const shuffled = [...pool].sort((a, b) => {
    const aUsed = existingIds.includes(a.id) ? 1 : 0;
    const bUsed = existingIds.includes(b.id) ? 1 : 0;
    if (aUsed !== bUsed) return aUsed - bUsed;
    return Math.random() - 0.5;
  });
  return shuffled.slice(0, 3).map((c) => ({
    ...c,
    progress: 0,
    completed: false,
    claimed: false,
  }));
}

export interface EliteQuarryDef {
  id: string;
  name: string;
  title: string;
  kind: EnemyKind;
  zoneId: BiomeId;
  locationHint: string;
  x: number;
  y: number;
  hp: number;
  damage: number;
  fameReward: number;
  goldDrop: [number, number];
  lootTable: string[];
  lore: string;
}

export const ELITE_QUARRY_DEFS: EliteQuarryDef[] = [
  {
    id: 'elite_aurelius_stag',
    name: 'Aurelius the Gilded Monarch',
    title: 'Sovereign of the Outer Meadows',
    kind: 'stag',
    zoneId: 'valenford',
    locationHint: 'Northwest Silverwind Highlands (78, 96)',
    x: 78,
    y: 96,
    hp: 135,
    damage: 14,
    fameReward: 35,
    goldDrop: [32, 55],
    lootTable: ['valenford_hearth_pie', 'cured_hide', 'fey_dust', 'waystone_charge'],
    lore: 'A towering twelve-point stag whose antlers gleam with old-world gold leaf.',
  },
  {
    id: 'elite_fenris_alpha',
    name: 'Fenris the Gloom-Fang',
    title: 'Apex Terror of Whispering Woods',
    kind: 'wolf',
    zoneId: 'woods',
    locationHint: 'Deep Northwest Bramble Glade (82, 74)',
    x: 82,
    y: 74,
    hp: 175,
    damage: 17,
    fameReward: 45,
    goldDrop: [42, 72],
    lootTable: ['elderwood_venison_stew', 'fey_dust', 'treasure_map', 'silken_snare'],
    lore: 'Battle-scarred dire wolf leader that stalks the northern moonleaf thickets.',
  },
  {
    id: 'elite_grimjaw_golem',
    name: 'Grimjaw the Mithril-Breaker',
    title: 'Runed Colossus of Ironcrag',
    kind: 'golem',
    zoneId: 'ironcrag',
    locationHint: 'Northern Basalt Escarpment (168, 46)',
    x: 168,
    y: 46,
    hp: 240,
    damage: 23,
    fameReward: 60,
    goldDrop: [58, 96],
    lootTable: ['mithril_ingot', 'ironcrag_miner_stout', 'blank_runestone', 'treasure_map'],
    lore: 'An ancient dwarven siege-automaton overloaded with raw mithril resonance.',
  },
  {
    id: 'elite_razortide_drake',
    name: 'Razortide the Reef Sovereign',
    title: 'Scourge of the Sunken Shoals',
    kind: 'tide_drake',
    zoneId: 'coast',
    locationHint: 'Eastern Tidepool Cliffs (316, 236)',
    x: 316,
    y: 236,
    hp: 195,
    damage: 19,
    fameReward: 50,
    goldDrop: [48, 84],
    lootTable: ['sunlit_saffron_bisque', 'lure_mithril', 'treasure_map', 'fey_dust'],
    lore: 'A crested sea-drake wreathed in bioluminescent spray and barnacled ship-plate.',
  },
  {
    id: 'elite_ignis_wyvern',
    name: 'Ignis the Cinder-Tyrant',
    title: 'Winged Sovereign of the Rim',
    kind: 'ash_wyvern',
    zoneId: 'caldera',
    locationHint: 'Northeast Magma Ridge (274, 88)',
    x: 274,
    y: 88,
    hp: 280,
    damage: 25,
    fameReward: 75,
    goldDrop: [75, 125],
    lootTable: ['caldera_cinder_chili', 'wyvern_scale', 'mithril_ingot', 'obsidian_shard'],
    lore: 'An elder volcanic wyvern whose wings scatter white-hot basalt embers.',
  },
  {
    id: 'elite_vaelor_knight',
    name: 'Lord Marshal Vaelor',
    title: 'Undying Champion of the Pale Crown',
    kind: 'skeleton',
    zoneId: 'ruins',
    locationHint: 'Southern Barrow Courtyard (188, 258)',
    x: 188,
    y: 258,
    hp: 265,
    damage: 24,
    fameReward: 75,
    goldDrop: [72, 120],
    lootTable: ['ruins_astral_nectar', 'mithril_ingot', 'ectoplasm', 'soul_seal'],
    lore: 'Malakor’s undefeated field marshal, still guarding the outer causeway in runed plate.',
  },
];
