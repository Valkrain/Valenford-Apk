package com.example.game.data

import com.example.game.model.*
import kotlin.random.Random

val RIFT_BOSS_PRESETS: List<RiftBossPreset> = listOf(
    RiftBossPreset(
        bossId = "boss_woods_warren",
        title = "Warden of the Rootbound Deep",
        name = "Elderroot Alpha",
        kind = EnemyKind.WOLF,
        realmLabel = "Whispering Woods",
        originZone = BiomeId.WOODS,
        baseHp = 165.0,
        baseDamage = 14.0,
        speed = 2.9,
        attackRange = 1.6,
        accentHex = "#4ade80",
        loreNote = "An astral projection of the ancient timberland pack-lord, faster and hungrier inside the Rift.",
    ),
    RiftBossPreset(
        bossId = "boss_coast_cavern",
        title = "Sovereign of Sunken Tides",
        name = "Abyssal Tide-Drake",
        kind = EnemyKind.TIDE_DRAKE,
        realmLabel = "Sunlit Coast",
        originZone = BiomeId.COAST,
        baseHp = 185.0,
        baseDamage = 16.5,
        speed = 2.6,
        attackRange = 5.4,
        accentHex = "#38bdf8",
        loreNote = "Calls crushing brine bolts and storm surges from the drowned sea-grotto.",
    ),
    RiftBossPreset(
        bossId = "boss_ironcrag_mine",
        title = "Forged Heart of the Deep Vein",
        name = "Mithril Core Colossus",
        kind = EnemyKind.GOLEM,
        realmLabel = "Ironcrag Mountains",
        originZone = BiomeId.IRONCRAG,
        baseHp = 230.0,
        baseDamage = 22.0,
        speed = 1.75,
        attackRange = 1.85,
        accentHex = "#94a3b8",
        loreNote = "A runed dwarven titan brimming with unstable mithril shockwaves.",
    ),
    RiftBossPreset(
        bossId = "boss_caldera_sanctum",
        title = "Ash-Crowned Tyrant of the Rim",
        name = "Scorchwing Matriarch",
        kind = EnemyKind.ASH_WYVERN,
        realmLabel = "Caldera Wastes",
        originZone = BiomeId.CALDERA,
        baseHp = 265.0,
        baseDamage = 24.5,
        speed = 2.6,
        attackRange = 5.8,
        accentHex = "#f97316",
        loreNote = "Incandescent wyvern matriarch raining volcanic ember-volleys.",
    ),
    RiftBossPreset(
        bossId = "boss_ruins_catacombs",
        title = "Keeper of the Ossuary Seal",
        name = "Pale Crown Warden",
        kind = EnemyKind.LICH_LORD,
        realmLabel = "Haunted Ruins",
        originZone = BiomeId.RUINS,
        baseHp = 290.0,
        baseDamage = 26.0,
        speed = 2.0,
        attackRange = 6.2,
        accentHex = "#c084fc",
        loreNote = "Bound sentinel of the sunken catacombs wielding frost-shadow sorcery.",
    ),
    RiftBossPreset(
        bossId = "boss_malakor",
        title = "Undying Sovereign of the Pale Crown",
        name = "Malakor the Lich Lord",
        kind = EnemyKind.LICH_LORD,
        realmLabel = "Haunted Ruins Citadel",
        originZone = BiomeId.RUINS,
        baseHp = 335.0,
        baseDamage = 29.0,
        speed = 2.1,
        attackRange = 6.8,
        accentHex = "#e879f9",
        loreNote = "An astral echo of Malakor at full mythic fury — the ultimate crucible of Valenford.",
    ),
)

data class RiftTierScalars(
    val tier: Int,
    val label: String,
    val hpMult: Double,
    val dmgMult: Double,
    val speedMult: Double,
    val baseSigils: Int,
    val baseGold: Int,
    val baseFame: Int,
    val colorHex: String,
)

fun getRiftTierScalars(tier: Int): RiftTierScalars = when (tier.coerceIn(1, 3)) {
    1 -> RiftTierScalars(1, "Mythic I", 1.35, 1.20, 1.04, 2, 110, 45, "#38bdf8")
    2 -> RiftTierScalars(2, "Mythic II", 1.85, 1.48, 1.12, 4, 210, 90, "#c084fc")
    else -> RiftTierScalars(3, "Mythic III", 2.50, 1.82, 1.20, 7, 360, 165, "#f43f5e")
}

data class ArenaWaveEnemySpec(
    val kind: EnemyKind,
    val name: String,
    val hp: Double,
    val damage: Double,
    val speed: Double,
    val attackRange: Double,
    val isElite: Boolean = false,
)

fun buildArenaWaveEnemies(tier: ArenaTier, wave: Int): List<ArenaWaveEnemySpec> = when (tier) {
    ArenaTier.INITIATE -> when (wave) {
        1 -> listOf(
            ArenaWaveEnemySpec(EnemyKind.WOLF, "Arena Timber Wolf", 48.0, 9.0, 3.6, 1.4),
            ArenaWaveEnemySpec(EnemyKind.BOAR, "Tusked Pit Boar", 56.0, 10.0, 3.2, 1.45),
        )
        2 -> listOf(
            ArenaWaveEnemySpec(EnemyKind.BANDIT, "Pit Cutthroat", 64.0, 11.5, 3.4, 1.5),
            ArenaWaveEnemySpec(EnemyKind.BANDIT_ARCHER, "Pit Marksman", 52.0, 11.0, 3.1, 6.0),
        )
        else -> listOf(
            ArenaWaveEnemySpec(EnemyKind.THORN_SPRITE, "Bramble Scrapper", 68.0, 12.0, 3.3, 1.6),
            ArenaWaveEnemySpec(EnemyKind.BANDIT, "Initiate Champion", 105.0, 14.5, 3.6, 1.6, isElite = true),
        )
    }
    ArenaTier.GLADIATOR -> when (wave) {
        1 -> listOf(
            ArenaWaveEnemySpec(EnemyKind.BANDIT, "Ironcrag Raider", 86.0, 15.0, 3.5, 1.5),
            ArenaWaveEnemySpec(EnemyKind.BANDIT_ARCHER, "Ironcrag Crossbowman", 72.0, 14.5, 3.2, 6.2),
            ArenaWaveEnemySpec(EnemyKind.WOLF, "War-Hound", 76.0, 14.0, 3.8, 1.45),
        )
        2 -> listOf(
            ArenaWaveEnemySpec(EnemyKind.GOLEM, "Granite Brawler", 118.0, 17.5, 2.3, 1.7),
            ArenaWaveEnemySpec(EnemyKind.CRAB, "Armored Reef-Crusher", 95.0, 16.0, 3.0, 1.5),
        )
        3 -> listOf(
            ArenaWaveEnemySpec(EnemyKind.SKELETON, "Oathbound Halberdier", 108.0, 18.0, 3.2, 1.6),
            ArenaWaveEnemySpec(EnemyKind.EMBER_SALAMANDER, "Cinder Spitter", 94.0, 17.0, 3.3, 5.4),
        )
        4 -> listOf(
            ArenaWaveEnemySpec(EnemyKind.TIDE_DRAKE, "Tidepool Striker", 125.0, 19.5, 3.1, 5.4),
            ArenaWaveEnemySpec(EnemyKind.BANDIT, "Gladiator Duelist", 122.0, 19.0, 3.7, 1.55),
        )
        else -> listOf(
            ArenaWaveEnemySpec(EnemyKind.IRONBACK_BEAR, "Crowned Pit Bear", 185.0, 23.0, 3.2, 1.7, isElite = true),
            ArenaWaveEnemySpec(EnemyKind.BANDIT_ARCHER, "Arena Tactician", 95.0, 17.5, 3.2, 6.4),
        )
    }
    ArenaTier.CHAMPION -> when (wave) {
        1 -> listOf(
            ArenaWaveEnemySpec(EnemyKind.SKELETON, "Crypt Vanguard", 125.0, 20.0, 3.3, 1.6),
            ArenaWaveEnemySpec(EnemyKind.GLOOM_STALKER, "Shadow Prowler", 118.0, 21.0, 4.0, 1.5),
            ArenaWaveEnemySpec(EnemyKind.BANDIT_ARCHER, "Veteran Arbalest", 104.0, 19.5, 3.3, 6.5),
        )
        2 -> listOf(
            ArenaWaveEnemySpec(EnemyKind.GOLEM, "Obsidian Sentinel", 155.0, 22.5, 2.4, 1.75),
            ArenaWaveEnemySpec(EnemyKind.CRYSTAL_FOX, "Prism-Tail Caster", 120.0, 21.0, 3.7, 5.8),
        )
        3 -> listOf(
            ArenaWaveEnemySpec(EnemyKind.ASH_WYVERN, "Rim-Wing Diver", 145.0, 23.5, 3.4, 5.8),
            ArenaWaveEnemySpec(EnemyKind.EMBER_SALAMANDER, "Magma Lasher", 132.0, 22.0, 3.3, 5.5),
        )
        4 -> listOf(
            ArenaWaveEnemySpec(EnemyKind.STORMCREST_GRIFFIN, "Stormcrest Terror", 175.0, 25.0, 3.8, 1.75),
            ArenaWaveEnemySpec(EnemyKind.TIDE_DRAKE, "Deepwater Ravager", 150.0, 23.0, 3.2, 5.6),
        )
        5 -> listOf(
            ArenaWaveEnemySpec(EnemyKind.FROSTMANE_MANTICORE, "Frostmane Stalker", 195.0, 26.5, 3.6, 1.75),
            ArenaWaveEnemySpec(EnemyKind.SKELETON, "Tomb Guard", 145.0, 22.5, 3.3, 1.6),
        )
        6 -> listOf(
            ArenaWaveEnemySpec(EnemyKind.OBSIDIAN_BEHEMOTH, "Obsidian Juggernaut", 240.0, 28.0, 2.5, 1.85),
            ArenaWaveEnemySpec(EnemyKind.ASTRAL_SENTINEL, "Rift-Touched Warder", 185.0, 25.5, 3.4, 5.8),
        )
        else -> listOf(
            ArenaWaveEnemySpec(EnemyKind.LICH_LORD, "Grand Champion Kael-Vorn", 285.0, 31.0, 2.8, 6.2, isElite = true),
            ArenaWaveEnemySpec(EnemyKind.GLOOM_STALKER, "Arena Shade", 150.0, 23.0, 3.9, 1.6),
        )
    }
}

fun getArenaRankTitle(bestTier: Int): String? = when {
    bestTier >= 3 -> "Valenford Champion"
    bestTier == 2 -> "Arena Gladiator"
    bestTier == 1 -> "Pit Victor"
    else -> null
}

fun buildAwakenedEliteBountyContracts(
    defeatedElites: List<String>,
    existingIds: List<String> = emptyList(),
): List<GuildContract> {
    if (defeatedElites.isEmpty()) return emptyList()
    return ELITE_QUARRY_DEFS
        .filter { it.id in defeatedElites }
        .map { spec ->
            GuildContract(
                id = "awakened_${spec.id}",
                title = "Awakened Hunt: ${spec.name}",
                kind = ContractKind.HUNT,
                targetKey = spec.id,
                targetLabel = "Awakened ${spec.name} (${spec.zoneId.wire.replaceFirstChar { c -> c.uppercase() }})",
                progress = 0,
                goal = 1,
                rewardGold = (spec.goldDrop.second * 2.1).toInt(),
                rewardFame = spec.fameReward + 45,
                rewardRep = 18,
                rewardSkill = SkillId.TACTICS,
                rewardXp = 3.2,
                completed = false,
                claimed = false,
                isAwakenedHunt = true,
                eliteId = spec.id,
            )
        }
        .sortedWith(compareBy<GuildContract> { if (it.id in existingIds) 1 else 0 }.thenBy { Random.nextDouble() })
}
