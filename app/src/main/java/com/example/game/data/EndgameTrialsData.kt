package com.example.game.data

import com.example.game.model.*
import kotlin.random.Random

private fun riftBossFromRegistry(bossId: String): RiftBossPreset {
    val def = requireNotNull(WorldRegistry.enemyByCustomOrEliteId(bossId)) {
        "Missing boss definition in WorldRegistry: $bossId"
    }
    val rift = requireNotNull(def.riftStats) {
        "Missing riftStats on boss definition in WorldRegistry: $bossId"
    }
    return RiftBossPreset(
        bossId = bossId,
        title = rift.title,
        name = def.name,
        kind = def.enemyKind,
        realmLabel = rift.realmLabel,
        originZone = def.primaryZoneId,
        baseHp = rift.baseHp,
        baseDamage = rift.baseDamage,
        speed = rift.speed,
        attackRange = rift.attackRange,
        accentHex = def.accentHex ?: "#94a3b8",
        loreNote = def.loreNote,
    )
}

val RIFT_BOSS_PRESETS: List<RiftBossPreset> by lazy {
    listOf(
        "boss_woods_warren",
        "boss_coast_cavern",
        "boss_ironcrag_mine",
        "boss_caldera_sanctum",
        "boss_ruins_catacombs",
        "boss_malakor",
    ).map(::riftBossFromRegistry)
}

val RIFT_BOSS_PRESET_IDS: Set<String> get() = RIFT_BOSS_PRESETS.map { it.bossId }.toSet()

fun getRiftBossUnlockHint(bossId: String): String =
    WorldRegistry.enemyByCustomOrEliteId(bossId)?.riftStats?.unlockHint
        ?: "Defeat this realm guardian in the world first"

fun isRiftBossUnlocked(
    player: PlayerState,
    quests: List<QuestProgress>,
    bossId: String,
): Boolean {
    if (bossId in player.defeatedBosses) return true
    // Backward-compatible unlock checks for saves that defeated bosses prior to defeatedBosses tracking
    return when (bossId) {
        "boss_woods_warren" ->
            "gate_sanctum_interior_woods_warren" in player.unlockedMechanisms ||
                "relic_elderroot_spear" in player.claimedRelicChests
        "boss_coast_cavern" ->
            "gate_sanctum_interior_coast_cavern" in player.unlockedMechanisms ||
                "relic_tidecaller_crossbow" in player.claimedRelicChests
        "boss_ironcrag_mine" ->
            "gate_sanctum_interior_ironcrag_mine" in player.unlockedMechanisms ||
                "relic_ironcrag_warhammer" in player.claimedRelicChests
        "boss_caldera_sanctum" ->
            "gate_sanctum_interior_caldera_sanctum" in player.unlockedMechanisms ||
                "relic_cinderheart_greatsword" in player.claimedRelicChests
        "boss_ruins_catacombs" ->
            "gate_sanctum_interior_ruins_catacombs" in player.unlockedMechanisms ||
                "relic_palecrown_signet" in player.claimedRelicChests
        "boss_malakor" ->
            (quests.firstOrNull { it.id == "main_accord_saga" }?.stage ?: 0) >= 9 ||
                player.inventory.any { it.templateId == "shattered_pale_crown" } ||
                player.bankItems.any { it.templateId == "shattered_pale_crown" }
        else -> false
    }
}

fun getUnlockedRiftBossIds(
    player: PlayerState,
    quests: List<QuestProgress>,
): Set<String> = RIFT_BOSS_PRESETS
    .filter { isRiftBossUnlocked(player, quests, it.bossId) }
    .map { it.bossId }
    .toSet()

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
    1 -> RiftTierScalars(1, "Mythic I", 1.50, 1.30, 1.06, 2, 140, 55, "#38bdf8")
    2 -> RiftTierScalars(2, "Mythic II", 2.15, 1.62, 1.14, 4, 260, 110, "#c084fc")
    else -> RiftTierScalars(3, "Mythic III", 3.00, 2.05, 1.22, 8, 450, 200, "#f43f5e")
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

private fun arenaEnemyFromRegistry(enemyDefId: String): ArenaWaveEnemySpec {
    val def = requireNotNull(WorldRegistry.enemy(enemyDefId)) {
        "Missing arena enemy definition in WorldRegistry: $enemyDefId"
    }
    return ArenaWaveEnemySpec(
        kind = def.enemyKind,
        name = def.name,
        hp = def.baseStats.hp,
        damage = def.baseStats.damage,
        speed = def.baseStats.speed,
        attackRange = def.baseStats.attackRange,
        isElite = def.baseStats.isElite,
    )
}

fun buildArenaWaveEnemies(tier: ArenaTier, wave: Int): List<ArenaWaveEnemySpec> {
    val ids = when (tier) {
        ArenaTier.INITIATE -> when (wave) {
            1 -> listOf("enemy_valenford_arena_timber_wolf", "enemy_valenford_arena_pit_boar")
            2 -> listOf("enemy_valenford_arena_pit_cutthroat", "enemy_valenford_arena_pit_marksman")
            else -> listOf("enemy_valenford_arena_bramble_scrapper", "enemy_valenford_arena_initiate_champion")
        }
        ArenaTier.GLADIATOR -> when (wave) {
            1 -> listOf("enemy_valenford_arena_ironcrag_raider", "enemy_valenford_arena_ironcrag_crossbowman", "enemy_valenford_arena_war_hound")
            2 -> listOf("enemy_valenford_arena_granite_brawler", "enemy_valenford_arena_reef_crusher")
            3 -> listOf("enemy_valenford_arena_oathbound_halberdier", "enemy_valenford_arena_cinder_spitter")
            4 -> listOf("enemy_valenford_arena_tidepool_striker", "enemy_valenford_arena_gladiator_duelist")
            else -> listOf("enemy_valenford_arena_crowned_bear", "enemy_valenford_arena_tactician")
        }
        ArenaTier.CHAMPION -> when (wave) {
            1 -> listOf("enemy_valenford_arena_crypt_vanguard", "enemy_valenford_arena_shadow_prowler", "enemy_valenford_arena_veteran_arbalest")
            2 -> listOf("enemy_valenford_arena_obsidian_sentinel", "enemy_valenford_arena_prism_tail_caster")
            3 -> listOf("enemy_valenford_arena_rim_wing_diver", "enemy_valenford_arena_magma_lasher")
            4 -> listOf("enemy_valenford_arena_stormcrest_terror", "enemy_valenford_arena_deepwater_ravager")
            5 -> listOf("enemy_valenford_arena_frostmane_stalker", "enemy_valenford_arena_tomb_guard")
            6 -> listOf("enemy_valenford_arena_obsidian_juggernaut", "enemy_valenford_arena_rift_warder")
            else -> listOf("enemy_valenford_arena_kael_vorn", "enemy_valenford_arena_shade")
        }
    }
    return ids.map(::arenaEnemyFromRegistry)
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
