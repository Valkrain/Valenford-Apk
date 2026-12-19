package com.example.game.model

data class SkillInfo(
    val id: SkillId,
    val name: String,
    val category: SkillCategory,
    val description: String,
)

data class ItemQuantity(
    val templateId: String,
    val quantity: Int,
)

data class SpellResearchCost(
    val minMagery: Double,
    val gold: Int,
    val items: List<ItemQuantity>,
)

data class SpellDef(
    val id: SpellId,
    val name: String,
    val tier: SpellTier,
    val kind: SpellKind,
    val school: SpellSchool = SpellSchool.UTILITY,
    val availability: SpellAvailability = SpellAvailability.BASIC,
    val minMagery: Double,
    val manaCost: Int,
    val cooldown: Double,
    val basePower: Int,
    val mageryScale: Double,
    val equipScale: Double,
    val color: String,
    val aoeRadius: Double? = null,
    val chainTargets: Int? = null,
    val lifeStealRatio: Double? = null,
    val slowDuration: Double? = null,
    val wardDuration: Double? = null,
    val multiCount: Int? = null,
    val blinkDistance: Double? = null,
    val buffKind: BuffKind? = null,
    val buffDurationSec: Double? = null,
    val manaRestore: Int? = null,
    val knockbackPower: Double? = null,
    val pullRadius: Double? = null,
    val starterKnown: Boolean = false,
    val casterOriginKnown: Boolean = false,
    val castReagents: List<ItemQuantity> = emptyList(),
    val researchCost: SpellResearchCost? = null,
    val tutorCostGold: Int? = null,
    val unlockHint: String = "",
    val discoverySource: String,
    val description: String,
)

data class MaterialDef(
    val id: MaterialId,
    val name: String,
    val tier: Int,
    val primaryColor: String,
    val highlightColor: String,
    val shadowColor: String,
    val damageBonus: Int,
    val armorBonus: Int,
    val durabilityBase: Int,
    val valueMult: Double,
    val skillRequired: Double,
)

data class ItemVisuals(
    val archetype: ItemArchetype,
    val material: MaterialId,
    val style: VisualStyle = VisualStyle.CLASSIC,
    val trim: TrimStyle = TrimStyle.NONE,
    val dyeColor: String = "#ffffff",
)

data class ItemEnchantment(
    val id: String,
    val suffix: String,
    val label: String,
    val minDmgBonus: Int = 0,
    val maxDmgBonus: Int = 0,
    val armorBonus: Int = 0,
    val magicBonus: Int = 0,
    val critBonus: Double = 0.0,
    val speedBonus: Double = 0.0,
    val durabilityBonus: Int = 0,
    val procId: String? = null,
    val procSummary: String? = null,
)

data class ItemStatRollInfo(
    val normalMinDmg: Pair<Int, Int>? = null,
    val normalMaxDmg: Pair<Int, Int>? = null,
    val normalArmor: Pair<Int, Int>? = null,
    val normalMagic: Pair<Int, Int>? = null,
    val overLevelPct: Int = 0,
    val tierSteps: Int = 0,
)

data class TimedBuff(
    val id: String,
    val kind: BuffKind,
    val label: String,
    val color: String,
    var remainingSec: Double,
    val durationSec: Double,
    val summary: String,
)

data class GameItem(
    val id: String,
    val templateId: String,
    var name: String,
    val category: ItemCategory,
    val slot: EquipSlot? = null,
    val stackable: Boolean = false,
    var quantity: Int = 1,
    val baseValue: Int = 1,
    val weight: Double? = null,
    var description: String = "",
    // Equipment fields
    val visuals: ItemVisuals? = null,
    val quality: QualityTier? = null,
    val isSuperior: Boolean = false,
    val isUnidentified: Boolean = false,
    val damage: Int? = null,
    val minDamage: Int? = null,
    val maxDamage: Int? = null,
    val armor: Int? = null,
    val critBonus: Double? = null,
    val magicBonus: Int? = null,
    val speedMod: Double? = null,
    var durability: Int? = null,
    var maxDurability: Int? = null,
    val craftedBy: String? = null,
    val enchantment: ItemEnchantment? = null,
    val statRollInfo: ItemStatRollInfo? = null,
    var sockets: Int = 0,
    var embeddedGems: List<String> = emptyList(),
    var quenchedElement: String? = null,
    var enchantmentBonus: Double? = null,
    var liningId: String? = null,
    var liningLabel: String? = null,
    var craftFocus: String? = null,
    // Consumable & Buff fields
    val healHp: Int? = null,
    val healMp: Int? = null,
    val healStam: Int? = null,
    val restoreFood: Int? = null,
    val restoreWater: Int? = null,
    val restoreRest: Int? = null,
    val buffKind: BuffKind? = null,
    val buffDurationSec: Int? = null,
    val buffLabel: String? = null,
    val buffSummary: String? = null,
    val buffColor: String? = null,
    val setId: String? = null,
    var locked: Boolean = false,
    var isStolen: Boolean = false,
)

data class ActiveSetBonusInfo(
    val setId: String,
    val setName: String,
    val realmLabel: String,
    val accentHex: String,
    val equippedCount: Int,
    val totalPieces: Int = 4,
    val twoPieceSummary: String,
    val fourPieceSummary: String,
    val twoPieceActive: Boolean,
    val fourPieceActive: Boolean,
)

data class CharacterAppearance(
    val name: String,
    val origin: CharacterOrigin,
    val customSkills: Pair<SkillId, SkillId>? = null,
    val gender: CharacterGender = CharacterGender.MALE,
    val skinColor: String,
    val hairStyle: HairStyle,
    val hairColor: String,
    val facialHair: FacialHairStyle = FacialHairStyle.NONE,
    val eyeColor: String = "#3a2518",
)

data class FishCatchRecord(
    var count: Int = 0,
    var heaviestLb: Double = 0.0,
)

data class FishingStats(
    var totalCaught: Int = 0,
    var coffersOpened: Int = 0,
    var mapsFished: Int = 0,
    var monstersHooked: Int = 0,
    var trashCaught: Int = 0,
    var trashSalvaged: Int = 0,
    var cursedCaught: Int = 0,
    var loreScrollsFound: Int = 0,
    var preferredLureId: String? = null, // null = Auto-best eligible, "none" = Bare hook, or templateId
    var preferredRodId: String? = null,  // null = Auto-best eligible rod, or templateId
    val species: MutableMap<String, FishCatchRecord> = mutableMapOf(),
    val claimedMilestones: MutableList<Int> = mutableListOf(),
)

data class GuildContract(
    val id: String,
    val title: String,
    val kind: ContractKind,
    val targetKey: String,
    val targetLabel: String,
    var progress: Int = 0,
    val goal: Int,
    val rewardGold: Int,
    val rewardFame: Int,
    val rewardRep: Int,
    val rewardSkill: SkillId,
    val rewardXp: Double,
    var completed: Boolean = false,
    var claimed: Boolean = false,
    val isAwakenedHunt: Boolean = false,
    val eliteId: String? = null,
)

data class CustomWaypoint(
    val zoneId: BiomeId,
    val x: Double,
    val y: Double,
    val label: String? = null,
)

data class TreasureMapClue(
    val id: String,
    val title: String,
    val zoneId: BiomeId,
    val x: Int,
    val y: Int,
    val tier: Int, // 1, 2, or 3
    val kind: TreasureClueKind = TreasureClueKind.STANDARD,
    val riddleText: String? = null,
    val hintLandmarkId: String? = null,
    val coordsRevealed: Boolean = true,
    val chainId: String? = null,
    val chainStep: Int = 1,
    val chainTotal: Int = 1,
    val interiorId: String? = null,
    val guardianAmbush: Boolean = false,
    val revealedBySpyglass: Boolean = false,
)

data class RealmExplorationSummary(
    val zoneId: BiomeId,
    val realmName: String,
    val accentHex: String,
    val exploredTiles: Int,
    val totalTiles: Int,
    val tilePct: Int,
    val landmarksDiscovered: Int,
    val landmarksTotal: Int,
    val structuresDiscovered: Int,
    val structuresTotal: Int,
    val waystonesAttuned: Int,
    val waystonesTotal: Int,
    val completionPct: Int,
    val claimedTiers: List<Int>,
    val nextClaimableTier: Int?,
)

data class PendingTreasureAmbush(
    val id: String,
    val clueTitle: String,
    val tier: Int,
    val zoneId: BiomeId,
    val interiorId: String? = null,
    val chestX: Double,
    val chestY: Double,
    val guardianIds: MutableList<String> = mutableListOf(),
)

data class SpyglassPulseEffect(
    val id: String,
    val x: Double,
    val y: Double,
    val radius: Double,
    val zoneId: BiomeId,
    val interiorId: String? = null,
    var elapsed: Double = 0.0,
    val duration: Double = 1.4,
)

data class PlayerState(
    var x: Double,
    var y: Double,
    var vx: Double = 0.0,
    var vy: Double = 0.0,
    var targetX: Double? = null,
    var targetY: Double? = null,
    var facing: Direction = Direction.S,
    var hp: Double,
    var maxHp: Double,
    var mp: Double,
    var maxMp: Double,
    var stamina: Double,
    var maxStamina: Double,
    var gold: Int,
    var appearance: CharacterAppearance,
    val skills: MutableMap<SkillId, Double>,
    val skillXp: MutableMap<SkillId, Double>,
    val equipment: MutableMap<EquipSlot, GameItem>,
    var altWeapon: GameItem? = null,
    var altOffhand: GameItem? = null,
    val inventory: MutableList<GameItem> = mutableListOf(),
    val bankItems: MutableList<GameItem> = mutableListOf(),
    var saddlebagTier: Int = 0,
    val activeBuffs: MutableList<TimedBuff> = mutableListOf(),
    var fishingStats: FishingStats = FishingStats(),
    val contracts: MutableList<GuildContract> = mutableListOf(),
    var attackTimer: Double = 0.0,
    var attackCooldown: Double = 0.0,
    var actionKind: ActionKind? = null,
    var actionDuration: Double? = null,
    var blocking: Boolean = false,
    var dodgeTimer: Double = 0.0,
    var dodgeCooldown: Double = 0.0,
    var invulnTimer: Double = 0.0,
    var walkCycle: Double = 0.0,
    var moveBlend: Double = 0.0,
    var hitFlash: Double = 0.0,
    var kills: Int = 0,
    var itemsForged: Int = 0,
    var reputation: Int = 0,
    var fame: Int = 0,
    var isDead: Boolean = false,
    var hunger: Double = 100.0,
    var hydration: Double = 100.0,
    var rest: Double = 100.0,
    // Weather exposure meters (0.0 .. 100.0)
    var exposureWet: Double = 0.0,
    var exposureCold: Double = 0.0,
    var exposureHeat: Double = 0.0,
    val companions: MutableList<TamedCompanion> = mutableListOf(),
    val encounteredCreatures: MutableList<EnemyKind> = mutableListOf(),
    val knownRumors: MutableList<String> = mutableListOf(),
    val knownChronicles: MutableList<String> = mutableListOf(),
    val discoveredRealms: MutableList<BiomeId> = mutableListOf(),
    val metNpcs: MutableList<String> = mutableListOf(),
    val knownSpells: MutableList<SpellId> = mutableListOf(),
    var activeSpellId: SpellId = SpellId.SPARK_DART,
    val quickSpellSlots: MutableList<SpellId?> = mutableListOf(null, null, null),
    val hintedSpells: MutableList<SpellId> = mutableListOf(),
    val treasureClues: MutableList<TreasureMapClue> = mutableListOf(),
    val discoveredStructures: MutableList<String> = mutableListOf(),
    val attunedWaystones: MutableList<String> = mutableListOf(),
    val pinnedSpells: MutableList<SpellId> = mutableListOf(),
    var customWaypoint: CustomWaypoint? = null,
    val defeatedElites: MutableList<String> = mutableListOf(),
    val defeatedBosses: MutableList<String> = mutableListOf(),
    val readLoreBooks: MutableList<String> = mutableListOf(),
    val unlockedMechanisms: MutableList<String> = mutableListOf(),
    val claimedRelicChests: MutableList<String> = mutableListOf(),
    // Martial & Archery combat state
    var combatStance: CombatStance = CombatStance.BALANCED,
    var activeBladeOil: BladeOilKind = BladeOilKind.NONE,
    var bladeOilRemainingSec: Double = 0.0,
    var activeAmmoKind: SpecialAmmoKind = SpecialAmmoKind.STANDARD,
    var techniqueCooldown: Double = 0.0,
    var parryWindowSec: Double = 0.0,
    var riposteReadySec: Double = 0.0,
    var dodgeDirX: Double = 0.0,
    var dodgeDirY: Double = 0.0,
    var bowDrawing: Boolean = false,
    var bowDrawSec: Double = 0.0,
    var crossbowReloadSec: Double = 0.0,
    val statusEffects: MutableList<CombatStatusEffect> = mutableListOf(),
    // Cartography & Treasure Hunting state
    val claimedRealmMilestones: MutableList<String> = mutableListOf(),
    val unlockedCartographerRecipes: MutableList<String> = mutableListOf(),
    var treasureHuntsCompleted: Int = 0,
    var spyglassCooldownSec: Double = 0.0,
    // Expanded Crafting & Living World state
    val discoveredBlueprints: MutableList<String> = mutableListOf(),
    val unlockedCraftingPerks: MutableList<String> = mutableListOf(),
    val resolvedLoreShrines: MutableList<String> = mutableListOf(),
    var difficulty: DifficultyMode = DifficultyMode.CLASSIC,
    // Tavern lodging, nightlife & Crown and Bones counters
    var lastLodgingBonusDay: Int = 0,
    var tavernDiceWinsDay: Int = 0,
    var tavernDiceWinsCount: Int = 0,
    var tavernDiceLifetimeWins: Int = 0,
    var lastFestivalRibbonDay: Int = 0,
    // Camp-to-Homestead progression & customization
    var homesteadTier: Int = 0, // 0 = unowned, 1 = Wayfarer Camp, 2 = Timber Cottage, 3 = Grand Manor
    var homesteadZone: BiomeId? = null,
    var homesteadX: Int? = null,
    var homesteadY: Int? = null,
    var campStyle: CampStyle = CampStyle.PAVILION,
    var houseMaterial: HouseMaterial = HouseMaterial.TIMBER_THATCH,
    var homesteadPrimaryColor: String = "#b45309",
    var homesteadRoofColor: String = "#7c2d12",
    var homesteadAccentColor: String = "#fbbf24",
    val campDecorUnlocked: MutableList<String> = mutableListOf(),
    val homesteadUpgrades: MutableList<String> = mutableListOf(),
    // Endgame Arena, Astral Rifts, Awakened Hunts, Festivals, Roadside & Grandmaster Deeds
    var arenaBestWaveTier: Int = 0,
    var arenaTokens: Int = 0,
    var mythicSigils: Int = 0,
    var mythicRiftClears: Int = 0,
    var awakenedElitesSlain: Int = 0,
    var festivalRibbons: Int = 0,
    val festivalsAttended: MutableList<String> = mutableListOf(),
    var caravansRescued: Int = 0,
    val claimedDeeds: MutableList<String> = mutableListOf(),
    // Subterfuge, Crime, Witness & Bounty tracking
    var bountyGold: Int = 0,
    var crimeHeat: Double = 0.0,
    var totalPickpockets: Int = 0,
    var totalHeists: Int = 0,
    var lifetimeStolenValue: Int = 0,
    val pickpocketCooldowns: MutableMap<String, Int> = mutableMapOf(),
    // Resource harvesting career counters & Gatherer Sense cooldown
    var totalNodesMined: Int = 0,
    var totalTreesFelled: Int = 0,
    var totalFloraHarvested: Int = 0,
    var totalRareHarvestEvents: Int = 0,
    var totalToolsCrafted: Int = 0,
    var gathererSenseCooldownSec: Double = 0.0,
    // Expansion Phases A–D: Mysteries, Bestiary Kills, World Anomalies, Hearth-Letters & Aftermath
    val mysteryProgress: MutableMap<String, MysteryProgress> = mutableMapOf(),
    val bestiaryKills: MutableMap<String, Int> = mutableMapOf(),
    val discoveredAnomalies: MutableMap<String, AnomalyDiscoveryRecord> = mutableMapOf(),
    val receivedLetters: MutableList<String> = mutableListOf("letter_bramwell_welcome"),
    val readLetters: MutableList<String> = mutableListOf(),
    val worldAftermathTags: MutableList<String> = mutableListOf(),
)

data class GathererSensePulse(
    val x: Double,
    val y: Double,
    val maxRadius: Double,
    var elapsedSec: Double = 0.0,
    val durationSec: Double = 1.4,
    val highlightDurationSec: Double = 10.0,
    val colorHex: String = "#34d399",
)

enum class StealthEyeState(val label: String) {
    HIDDEN("Hidden"),
    SUSPICIOUS("Suspicious"),
    SPOTTED("Spotted"),
}

data class PickpocketSessionState(
    val targetId: String,
    val targetName: String,
    val isEnemyTarget: Boolean = false,
    val wealthLabel: String,
    val cursorPos: Double = 0.0, // 0.0..1.0 oscillating needle
    val cursorDir: Int = 1,
    val cursorSpeed: Double = 0.72,
    val sweetStart: Double = 0.34,
    val sweetEnd: Double = 0.66,
    val jackpotStart: Double = 0.45,
    val jackpotEnd: Double = 0.55,
    val attemptsLeft: Int = 2,
    val successOddsPct: Int = 55,
    val behindBonus: Boolean = false,
    val nightBonus: Boolean = false,
    val witnessRiskCount: Int = 0,
    val statusNote: String = "Tap Lift Pouch when the needle enters the gold/emerald zone!",
)

data class WatchConfrontationState(
    val guardNpcId: String,
    val guardName: String,
    val bountyGold: Int,
    val stolenItemCount: Int,
    val hasForgedWrit: Boolean,
    val reputation: Int,
    val summary: String,
)

data class HomesteadPlacementState(
    val isRelocation: Boolean = false,
    val usesGoldRelocationFee: Boolean = false,
    val zoneId: BiomeId = BiomeId.VALENFORD,
    val centerX: Int = 0,
    val centerY: Int = 0,
    val valid: Boolean = false,
    val clearTileCount: Int = 0,
    val requiredTileCount: Int = 81,
    val statusReason: String = "",
    val nearestSettlementName: String? = null,
    val nearestSettlementDist: Int = 999,
    val nearestSettlementReq: Int = 0,
    val tileValidity: List<Boolean> = emptyList(),
)

data class SaveSlotSummary(
    val slotIndex: Int,
    val occupied: Boolean = false,
    val characterName: String = "",
    val origin: CharacterOrigin = CharacterOrigin.WARRIOR,
    val difficulty: DifficultyMode = DifficultyMode.CLASSIC,
    val biome: BiomeId = BiomeId.VALENFORD,
    val dayCount: Int = 1,
    val season: Season = Season.SPRING,
    val gold: Int = 0,
    val fame: Int = 0,
    val isDead: Boolean = false,
    val topSkillLabel: String = "",
    val lastSavedAtMs: Long = 0L,
    val appearance: CharacterAppearance? = null,
    val equipmentPreview: Map<EquipSlot, GameItem> = emptyMap(),
)

data class GearInsulationProfile(
    val coldPct: Int = 0,
    val heatPct: Int = 0,
    val rainPct: Int = 0,
    val hasBedroll: Boolean = false,
    val hasTent: Boolean = false,
    val hasBrazierKit: Boolean = false,
)

data class LockpickSessionState(
    val nodeId: String,
    val chestName: String,
    val tier: Int,
    val chambersTotal: Int,
    val chambersUnlocked: Int = 0,
    val sweetSpotAngle: Float,
    val sweetSpotWidth: Float,
    val pickAngle: Float = 0f,
    val cylinderTurn: Float = 0f,
    val pickStress: Float = 0f,
    val lockpicksOwned: Int = 0,
    val tinkeringLevel: Int = 0,
    val forcePryOddsPct: Int = 35,
    val isTownOwned: Boolean = false,
    val feedbackText: String = "Slide the pick around the dial and tap Turn Cylinder to feel for the sweet spot.",
    val feedbackColorHex: String = "#cbd5e1",
    val lastResultKind: String = "idle", // idle, warm, close, click, bind, snapped
)

enum class TavernDicePhase {
    CHOOSING_STAKE,
    REROLL_OFFER,
    RESOLVED,
}

data class TavernDiceSessionState(
    val sourceLabel: String = "Crown & Bones Dice Table",
    val stakeGold: Int = 10,
    val phase: TavernDicePhase = TavernDicePhase.CHOOSING_STAKE,
    val playerDice: Pair<Int, Int> = 0 to 0,
    val houseDice: Pair<Int, Int> = 0 to 0,
    val rerollAvailable: Boolean = false,
    val rerollUsed: Boolean = false,
    val lastNetGold: Int = 0,
    val lastOutcomeLabel: String = "",
    val lastOutcomeColorHex: String = "#fde047",
    val headline: String = "Choose your stake and roll 2d6 against the house.",
)

data class CombatStatusEffect(
    val kind: CombatStatusKind,
    var remainingSec: Double,
    val durationSec: Double,
    val dps: Double = 0.0,
    val sourceName: String = "",
    var tickAccumulator: Double = 0.0,
)

data class GroundTelegraph(
    val id: String,
    val x: Double,
    val y: Double,
    val targetX: Double,
    val targetY: Double,
    val radius: Double,
    val angle: Double = 0.0,
    val arcWidth: Double = 1.2,
    val shape: TelegraphShape = TelegraphShape.CIRCLE,
    var elapsed: Double = 0.0,
    val duration: Double = 1.0,
    val colorHex: String = "#ef4444",
    val damage: Double = 14.0,
    val statusKind: CombatStatusKind? = null,
    val statusDuration: Double = 0.0,
    val sourceEnemyId: String = "",
    val sourceName: String = "",
    val isElemental: Boolean = false,
    val zoneId: BiomeId = BiomeId.VALENFORD,
    val interiorId: String? = null,
    var resolved: Boolean = false,
)

data class PlayerCorpse(
    val id: String,
    val x: Double,
    val y: Double,
    val name: String,
    val gold: Int,
    val items: List<GameItem>,
    val zoneId: BiomeId? = null,
    val interiorId: String? = null,
)

data class Landmark(
    val id: String,
    val name: String,
    val x: Int,
    val y: Int,
    val radius: Int,
    val biome: BiomeId,
    var discovered: Boolean = false,
    val isSecret: Boolean = false,
    val interiorId: String? = null,
)

data class WorldNode(
    val id: String,
    val kind: NodeKind,
    val name: String,
    val x: Double,
    val y: Double,
    var hp: Double,
    val maxHp: Double,
    var respawnTimer: Double = 0.0,
    val biome: BiomeId,
    var blocksMovement: Boolean,
    val interiorId: String? = null,
    val lockDifficulty: Int? = null, // 1, 2, or 3
    var unlocked: Boolean = false,
    var ttl: Double? = null,
    val loreBookId: String? = null,
    val stationDiscipline: String? = null,
    val isTownOwned: Boolean = false,
    // Interactive dungeon mechanisms, traps, secrets & relic vaults
    val mechanismGroupId: String? = null,
    val requiresBossId: String? = null,
    var triggered: Boolean = false,
    val trapCycleSec: Double = 3.2,
    val trapOffsetSec: Double = 0.0,
    val trapDamage: Double = 14.0,
    var trapCooldownSec: Double = 0.0,
    val relicLootId: String? = null,
    // Rare pristine glowing resource node flag
    var isPristine: Boolean = false,
    // Ephemeral harvest strike wobble & visual tool accent (not persisted)
    var hitShakeSec: Double = 0.0,
    var lastHitAccentHex: String? = null,
)

data class Enemy(
    val id: String,
    val kind: EnemyKind,
    var name: String,
    val disposition: CreatureDisposition? = null,
    val alignment: Alignment? = null,
    var provoked: Boolean = false,
    val isElite: Boolean = false,
    val eliteId: String? = null,
    val eliteTitle: String? = null,
    var x: Double,
    var y: Double,
    val homeX: Double,
    val homeY: Double,
    var facing: Direction = Direction.S,
    var hp: Double,
    val maxHp: Double,
    val damage: Double,
    val speed: Double,
    val aggroRange: Double,
    val attackRange: Double,
    var attackCooldown: Double,
    var attackTimer: Double = 0.0,
    var windupTimer: Double = 0.0,
    val isBoss: Boolean = false,
    var hitFlash: Double = 0.0,
    var respawnTimer: Double = 0.0,
    var dead: Boolean = false,
    val lootTable: List<String>,
    val goldDrop: Pair<Int, Int>,
    var walkCycle: Double = 0.0,
    var aiState: AiState = AiState.IDLE,
    val zoneId: BiomeId,
    val interiorId: String? = null,
    var wanderX: Double? = null,
    var wanderY: Double? = null,
    var wanderTimer: Double? = null,
    val wanderRadius: Double? = null,
    var interactCooldown: Double = 0.0,
    var slowTimer: Double = 0.0,
    var knockbackVx: Double = 0.0,
    var knockbackVy: Double = 0.0,
    // Expanded combat AI & status state
    var shieldGuardActive: Boolean = false,
    var shieldGuardCooldown: Double = 0.0,
    var bossPhase: Int = 1,
    var specialCooldown: Double = 3.2,
    var flankDir: Double = 1.0,
    val statusEffects: MutableList<CombatStatusEffect> = mutableListOf(),
    val treasureAmbushId: String? = null,
    // Endgame Rift, Arena & Awakened Elite flags
    val mythicTier: Int = 0,
    val riftAffixes: Set<RiftAffix> = emptySet(),
    val isAwakened: Boolean = false,
    val arenaWaveTag: String? = null,
)

data class SkillRequirement(
    val skill: SkillId,
    val min: Double,
)

data class TameItemRequirement(
    val templateId: String,
    val quantity: Int,
    val consume: Boolean = false,
)

data class PetSignatureSpec(
    val name: String,
    val effect: PetSignatureEffect,
    val description: String,
    val cooldownSec: Double = 24.0,
    val accentHex: String = "#fbbf24",
)

data class CreatureTamingSpec(
    val kind: EnemyKind,
    val label: String,
    val isHuman: Boolean,
    val tameable: Boolean,
    val isRanged: Boolean = false,
    val projectileColor: String? = null,
    val minTaming: Double,
    val supplementalSkills: List<SkillRequirement> = emptyList(),
    val requiredItem: TameItemRequirement? = null,
    val favoredBaitId: String? = null,
    val weakenBelowRatio: Double? = null,
    val rarityLabel: CreatureRarity,
    val companionRole: CompanionRole,
    val habitats: List<BiomeId> = emptyList(),
    val calmSteps: Int = 2,
    val maxPatience: Int = 4,
    val signature: PetSignatureSpec? = null,
    val loreHint: String,
)

data class ActiveTamingSession(
    val targetEnemyId: String,
    val targetKind: EnemyKind,
    val targetName: String,
    val rarityLabel: CreatureRarity,
    val calmProgress: Double = 0.0, // 0.0 .. 100.0
    val patience: Int = 4,
    val maxPatience: Int = 4,
    val stepsTaken: Int = 0,
    val baitsOffered: Int = 0,
    val favoredBaitUsed: Boolean = false,
    val lastFeedback: String = "Approach calmly or offer a favored treat to earn trust.",
)

data class TamedCompanion(
    val id: String,
    val kind: EnemyKind,
    var name: String,
    var x: Double,
    var y: Double,
    var facing: Direction = Direction.S,
    var hp: Double,
    var maxHp: Double,
    var damage: Double,
    var speed: Double,
    val attackRange: Double,
    var attackCooldown: Double,
    var windupTimer: Double = 0.0,
    var hitFlash: Double = 0.0,
    var walkCycle: Double = 0.0,
    var aiState: AiState = AiState.IDLE,
    var stance: CompanionStance = CompanionStance.ASSIST,
    var active: Boolean = false,
    val isBoss: Boolean = false,
    val rarityLabel: CreatureRarity = CreatureRarity.COMMON,
    val companionRole: CompanionRole = CompanionRole.MELEE,
    val isRanged: Boolean = false,
    val projectileColor: String? = null,
    val tamedAtZone: BiomeId? = null,
    var tameCount: Int = 1,
    var upgradeCount: Int = 0,
    var bonusHp: Double = 0.0,
    var bonusDamage: Double = 0.0,
    var bonusSpeed: Double = 0.0,
    val baseMaxHp: Double? = null,
    val baseDamage: Double? = null,
    var level: Int = 1,
    var xp: Double = 0.0,
    var bondRank: Int = 1,
    var bondXp: Double = 0.0,
    var awakeningStage: Int = 0,
    var signatureCooldown: Double = 0.0,
)

data class GroundLoot(
    val id: String,
    val x: Double,
    val y: Double,
    var gold: Int,
    val items: MutableList<GameItem>,
    var ttl: Double,
    var pickupCooldown: Double = 0.0,
    val zoneId: BiomeId? = null,
    val interiorId: String? = null,
)

data class Projectile(
    val id: String,
    var x: Double,
    var y: Double,
    var vx: Double,
    var vy: Double,
    val damage: Double,
    val fromPlayer: Boolean,
    val color: String,
    val radius: Double,
    var ttl: Double,
    val isArrow: Boolean = false,
    val isCrit: Boolean = false,
    val spellId: SpellId? = null,
    val school: SpellSchool? = null,
    val aoeRadius: Double? = null,
    val chainTargets: Int? = null,
    val lifeStealRatio: Double? = null,
    val manaLeechRatio: Double? = null,
    val slowDuration: Double? = null,
    val knockback: Double = 0.0,
    val ammoKind: SpecialAmmoKind = SpecialAmmoKind.STANDARD,
    val piercing: Boolean = false,
    val isWeakSpot: Boolean = false,
    val hitEnemyIds: MutableSet<String> = mutableSetOf(),
    val statusKind: CombatStatusKind? = null,
    val statusDuration: Double = 0.0,
)

data class FloatingText(
    val id: String,
    var x: Double,
    var y: Double,
    val text: String,
    val color: String,
    var ttl: Double,
    val maxTtl: Double,
)

data class Particle(
    var x: Double,
    var y: Double,
    var z: Double,
    var vx: Double,
    var vy: Double,
    var vz: Double,
    val color: String,
    val size: Double,
    var ttl: Double,
)

enum class NpcScheduleState {
    DAY_POST,
    COMMUTING_IN,
    NIGHT_SHELTER,
    COMMUTING_OUT,
}

data class NPC(
    val id: String,
    val name: String,
    val title: String? = null,
    val role: NpcRole,
    val alignment: Alignment? = null,
    var x: Double,
    var y: Double,
    var homeX: Double? = null,
    var homeY: Double? = null,
    val patrolRadius: Double? = null,
    var patrolProgress: Double = 0.0,
    var pauseTimer: Double = 0.0,
    var facing: Direction = Direction.S,
    val shirtColor: String,
    val hairColor: String,
    val skinColor: String,
    val questId: String? = null,
    val opensMarket: MarketKind? = null,
    val opensForge: Boolean = false,
    var interiorId: String? = null,
    val zoneId: BiomeId,
    // Combat & mortality fields
    var hp: Double? = null,
    var maxHp: Double? = null,
    var damage: Double? = null,
    var speed: Double? = null,
    var aggroRange: Double? = null,
    var attackRange: Double? = null,
    var attackCooldown: Double? = null,
    var windupTimer: Double = 0.0,
    var hitFlash: Double = 0.0,
    var respawnTimer: Double = 0.0,
    var dead: Boolean = false,
    var provoked: Boolean = false,
    var walkCycle: Double = 0.0,
    var aiState: AiState = AiState.IDLE,
    var goldDrop: Pair<Int, Int>? = null,
    var lootTable: List<String>? = null,
    // Day/night shelter routine metadata
    val dayPostX: Double? = homeX,
    val dayPostY: Double? = homeY,
    val dayInteriorId: String? = interiorId,
    val nightInteriorId: String? = null,
    val nightX: Double? = null,
    val nightY: Double? = null,
    var scheduleState: NpcScheduleState = NpcScheduleState.DAY_POST,
    var scheduleCommuteTimer: Double = 0.0,
    val nightPatrolWaypoints: List<Pair<Double, Double>> = emptyList(),
    var patrolWpIdx: Int = 0,
    var warningCooldownSec: Double = 0.0,
)

data class DialogueEffect(
    val questId: String? = null,
    val setQuestStage: Int? = null,
    val completeQuest: Boolean = false,
    val branchChoice: String? = null,
    val giveGold: Int? = null,
    val takeGold: Int? = null,
    val giveItem: ItemQuantity? = null,
    val takeItem: ItemQuantity? = null,
    val marketShift: Map<String, Double>? = null,
    val spawnGuardShift: Boolean = false,
    val unlockRumorId: String? = null,
    val unlockChronicleId: String? = null,
    val unlockRealmId: BiomeId? = null,
    val giveFame: Int? = null,
    val giveReputation: Int? = null,
    val giveSkillXp: Pair<SkillId, Double>? = null,
    val pinWaypoint: CustomWaypoint? = null,
    val teachRareBlueprint: Boolean = false,
    val healAndRestore: Boolean = false,
    val grantCampSongBuff: Boolean = false,
    val markLoreShrineId: String? = null,
    val clearWantedFine: Boolean = false,
    val bookTavernLodging: Boolean = false,
    val commissionMinstrelBuff: Boolean = false,
    val grantFestivalBlessing: Boolean = false,
    val openHomesteadBuilder: Boolean = false,
    val openRiftTrialModal: Boolean = false,
    val startArenaTier: ArenaTier? = null,
)

data class DialogueChoice(
    val label: String,
    val nextNodeId: String? = null,
    val requiresSkill: SkillRequirement? = null,
    val requiresItem: ItemQuantity? = null,
    val effect: DialogueEffect? = null,
)

data class DialogueNode(
    val id: String,
    val speaker: String,
    val text: String,
    val choices: List<DialogueChoice>,
)

data class DialogueContext(
    val appearance: CharacterAppearance? = null,
    val reputation: Int = 0,
    val fame: Int = 0,
    val dayPhase: DayPhase = DayPhase.DAY,
    val weather: WeatherKind = WeatherKind.CLEAR,
    val knownRumors: List<String> = emptyList(),
    val readLoreBooks: List<String> = emptyList(),
    val defeatedElites: List<String> = emptyList(),
    val attunedWaystones: List<String> = emptyList(),
    val discoveredStructures: List<String> = emptyList(),
    val companionCount: Int = 0,
    val fishSpeciesCount: Int = 0,
    val season: Season = Season.SPRING,
    val arenaBestWaveTier: Int = 0,
    val homesteadTier: Int = 0,
)

data class QuestProgress(
    val id: String,
    val title: String,
    val giver: String,
    var stage: Int, // 0 = not started, 1..n = active, 99 = completed
    var branch: String? = null,
    val summary: String,
    val objectives: Map<Int, String>,
    val category: QuestCategory = QuestCategory.SIDE_QUEST,
    val region: BiomeId? = null,
    val actLabels: Map<Int, String> = emptyMap(),
    var subProgress: Int = 0,
    val subGoal: Int = 0,
)

data class LoreBookEntry(
    val id: String,
    val title: String,
    val subtitle: String,
    val author: String,
    val location: String,
    val pages: List<String>,
    val unlocksChronicleId: String? = null,
    val unlocksRumorId: String? = null,
    val insightSkill: SkillId = SkillId.CARTOGRAPHY,
)

data class MarketEvent(
    val id: String,
    val title: String,
    val description: String,
    val modifiers: Map<String, Double>,
    var remainingSec: Double,
)

data class EconomyState(
    val supplyDemand: MutableMap<String, Double> = mutableMapOf(),
    var activeEvent: MarketEvent? = null,
    var tickTimer: Double = 0.0,
)

class WorldMap(
    val width: Int,
    val height: Int,
    val tiles: Array<Array<TileType>>,
    val biomes: Array<Array<BiomeId>>,
)

data class BuildingPortal(
    val id: String,
    var name: String,
    val subtitle: String? = null,
    var kind: BuildingKind,
    val interiorId: String,
    val zoneId: BiomeId,
    val overworldX: Int,
    val overworldY: Int,
    val doorX: Int,
    val doorY: Int,
    val interiorMap: WorldMap,
    val spawnX: Double,
    val spawnY: Double,
    val exitDoorX: Double,
    val exitDoorY: Double,
    val ambientRgb: Triple<Int, Int, Int>,
    val isDungeon: Boolean = false,
    val isSecret: Boolean = false,
    var discovered: Boolean = false,
    val isMinorSite: Boolean = false,
    val discoveryChronicleId: String? = null,
    val rumorLeadId: String? = null,
)

data class ZonePortal(
    val id: String,
    val fromZone: BiomeId,
    val toZone: BiomeId,
    val label: String,
    val x: Int,
    val y: Int,
    val targetX: Double,
    val targetY: Double,
    val direction: PortalDirection,
)

data class ZoneData(
    val id: BiomeId,
    val name: String,
    val map: WorldMap,
    val nodes: MutableList<WorldNode>,
    val npcs: MutableList<NPC>,
    val enemies: MutableList<Enemy>,
    val landmarks: MutableList<Landmark>,
    val buildings: MutableList<BuildingPortal>,
    val portals: MutableList<ZonePortal>,
)

data class RumorEntry(
    val id: String,
    val title: String,
    val category: RumorCategory,
    val region: BiomeId?, // null = 'all'
    val sourceHint: String,
    val text: String,
    val starter: Boolean = false,
    val questId: String? = null,
)

data class NpcDirectoryEntry(
    val id: String,
    val name: String,
    val role: String,
    val zoneId: BiomeId,
    val location: String,
    val services: List<String>,
    val questTitle: String? = null,
    val notes: String,
)

data class RealmLoreEntry(
    val id: BiomeId,
    val name: String,
    val danger: String,
    val routes: List<String>,
    val resources: List<String>,
    val sites: List<String>,
    val description: String,
)

data class HandbookBullet(
    val label: String,
    val detail: String,
)

data class HandbookSection(
    val id: String,
    val title: String,
    val summary: String,
    val bullets: List<HandbookBullet>,
)

data class StoryChronicleEntry(
    val id: String,
    val chapter: String,
    val title: String,
    val era: String,
    val region: BiomeId?, // null = 'all'
    val excerpt: String,
    val paragraphs: List<String>,
    val author: String? = null,
)

data class OriginStoryBlurb(
    val origin: String,
    val hookTitle: String,
    val arrivalReason: String,
    val summary: String,
    val firstLead: String,
)

data class NpcAmbientBarks(
    val day: List<String>,
    val night: List<String> = emptyList(),
    val questHook: List<String> = emptyList(),
)

data class NpcProfile(
    val id: String,
    val title: String,
    val faction: String,
    val dispositionNote: String,
    val mannerism: String,
    val gender: CharacterGender,
    val hairStyle: HairStyle,
    val facialHair: FacialHairStyle,
    val chestArchetype: ItemArchetype,
    val chestMaterial: MaterialId,
    val chestTrim: TrimStyle,
    val chestStyle: VisualStyle? = null,
    val headArchetype: ItemArchetype? = null,
    val headMaterial: MaterialId? = null,
    val headDye: String? = null,
    val headTrim: TrimStyle? = null,
    val cloakColor: String? = null,
    val legsArchetype: ItemArchetype? = null,
    val weaponArchetype: ItemArchetype? = null,
    val weaponMaterial: MaterialId? = null,
    val offhandArchetype: ItemArchetype? = null,
    val offhandMaterial: MaterialId? = null,
    val ambientBarks: NpcAmbientBarks,
)

data class ForgeBlueprint(
    val archetype: ItemArchetype,
    val name: String,
    val slot: EquipSlot,
    val craftSkill: SkillId, // blacksmithing or tailoring or tinkering
    val materialCost: Int,
    val baseDamage: Int,
    val baseArmor: Int,
    val speedMod: Double,
    val skillRequired: Double,
    val description: String,
)

data class ResourceTemplate(
    val templateId: String,
    val name: String,
    val category: ItemCategory,
    val baseValue: Int,
    val stackable: Boolean,
    val description: String,
    val healHp: Int? = null,
    val healMp: Int? = null,
    val healStam: Int? = null,
    val restoreFood: Int? = null,
    val restoreWater: Int? = null,
    val restoreRest: Int? = null,
    val buffKind: BuffKind? = null,
    val buffDurationSec: Int? = null,
    val buffLabel: String? = null,
    val buffSummary: String? = null,
    val buffColor: String? = null,
)

data class FieldCraftRecipe(
    val id: String,
    val name: String,
    val craftSkill: SkillId, // alchemy, cooking, tinkering, tailoring, survival
    val skillRequired: Double,
    val ingredients: List<ItemQuantity>,
    val outputTemplateId: String,
    val outputQty: Int,
    val requiresFire: Boolean = false,
    val description: String,
)

data class RuneEtchRecipe(
    val id: String,
    val label: String,
    val suffix: String,
    val minRunecraft: Double,
    val costGold: Int,
    val materials: List<ItemQuantity>,
    val enchantment: ItemEnchantment,
    val description: String,
)

data class EliteQuarryDef(
    val id: String,
    val title: String,
    val name: String,
    val kind: EnemyKind,
    val zoneId: BiomeId,
    val x: Double,
    val y: Double,
    val hpMult: Double,
    val dmgMult: Double,
    val speedMult: Double,
    val loreNote: String,
)

data class GameSettings(
    val masterVolume: Int = 90,
    val musicVolume: Int = 75,
    val sfxVolume: Int = 90,
    val ambientVolume: Int = 85,
    val hearthVolume: Int = 80,
    val anomalyVolume: Int = 85,
    val barkFrequency: BarkFrequency = BarkFrequency.BALANCED,
    val musicEnabled: Boolean = true,
    val muted: Boolean = false,
    val lightingIntensity: Int = 100,
    val shadowOpacity: Int = 40,
    val renderDistance: Int = 22,
    val enableBloom: Boolean = true,
    val fastLighting: Boolean = false,
    val uiVisualTheme: UiVisualTheme = UiVisualTheme.STANDARD,
    val uiThemePreset: UiThemePresetId = UiThemePresetId.FANTASY,
    val uiSurfaceHue: Int = 28,
    val uiSurfaceSaturation: Int = 24,
    val uiSurfaceLightness: Int = 11,
    val uiBorderContrast: Int = 58,
    val uiBackgroundOpacity: Int = 92,
    val uiCornerStyle: UiCornerStyle = UiCornerStyle.BALANCED,
    val uiFontStyle: UiFontStyle = UiFontStyle.CLASSIC,
    val uiTextTone: UiTextTone = UiTextTone.IVORY,
    val uiAccentHue: Int = 42,
    val uiAccentSaturation: Int = 68,
    val uiAccentLightness: Int = 53,
    val debugUnlocked: Boolean = false,
    val showHudInfoBoxes: Boolean = true,
    val showBeginnerTutorial: Boolean = true,
)

data class SeasonalFestivalDef(
    val season: Season,
    val title: String,
    val subtitle: String,
    val buffKind: BuffKind,
    val buffLabel: String,
    val buffSummary: String,
    val accentHex: String,
    val treatTemplateId: String,
    val keepsakeTemplateId: String,
    val bannerColorA: String,
    val bannerColorB: String,
)

data class ArenaSessionState(
    val tier: ArenaTier,
    var currentWave: Int = 1,
    val totalWaves: Int,
    val waveEnemyIds: MutableList<String> = mutableListOf(),
    var intermissionSec: Double = 0.0,
    var finished: Boolean = false,
    val returnX: Double = 225.0,
    val returnY: Double = 189.0,
)

data class RiftBossPreset(
    val bossId: String,
    val title: String,
    val name: String,
    val kind: EnemyKind,
    val realmLabel: String,
    val originZone: BiomeId,
    val baseHp: Double,
    val baseDamage: Double,
    val speed: Double,
    val attackRange: Double,
    val accentHex: String,
    val loreNote: String,
)

data class RiftTrialSessionState(
    val bossId: String,
    val bossName: String,
    val mythicTier: Int,
    val affixes: Set<RiftAffix>,
    val spawnedEnemyId: String,
    val returnZone: BiomeId,
    val returnInteriorId: String?,
    val returnX: Double,
    val returnY: Double,
    var affixPulseTimer: Double = 4.5,
    var bossDefeated: Boolean = false,
    val suppressedNormalBossIds: List<String> = emptyList(),
)

data class RoadsideEventState(
    val id: String,
    val kind: RoadsideEventKind,
    val title: String,
    val zoneId: BiomeId,
    val x: Double,
    val y: Double,
    val wagonNodeId: String? = null,
    val raiderIds: MutableList<String> = mutableListOf(),
    var ttlSec: Double = 240.0,
    var resolved: Boolean = false,
)

data class CampDecorOptionDef(
    val id: String,
    val label: String,
    val minTier: Int,
    val goldCost: Int,
    val craftLabel: String,
    val craftItems: List<ItemQuantity>,
    val description: String,
)

data class HomesteadUpgradeDef(
    val wing: HomesteadWing,
    val goldCost: Int,
    val craftMaterials: List<ItemQuantity>,
    val craftSkill: SkillId,
    val minSkill: Double,
    val description: String,
)

data class HomesteadTrophyDef(
    val bossId: String,
    val title: String,
    val realmLabel: String,
    val bonusLabel: String,
    val accentHex: String,
)

data class HeroicDeedDef(
    val id: String,
    val title: String,
    val category: HeroicDeedCategory,
    val description: String,
    val goal: Int,
    val rewardGold: Int,
    val rewardFame: Int,
    val rewardRep: Int,
    val perkSummary: String,
    val accentHex: String,
)

data class HeroicDeedProgressEntry(
    val def: HeroicDeedDef,
    val progress: Int,
    val completed: Boolean,
    val claimed: Boolean,
)

data class HeroicDeedMasteryBonus(
    val bonusMaxHp: Double = 0.0,
    val bonusMaxMp: Double = 0.0,
    val bonusMaxStamina: Double = 0.0,
    val bonusDamagePct: Double = 0.0,
    val bonusArmor: Double = 0.0,
    val bonusGatherYieldPct: Double = 0.0,
    val bonusCraftQualityPct: Double = 0.0,
    val bonusTradeDiscountPct: Double = 0.0,
    val claimedCount: Int = 0,
)

