package com.example.game.engine

import com.example.game.data.createItemFromTemplate
import com.example.game.model.*
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

internal data class DynamicEncounterResult(
    val title: String,
    val message: String,
    val colorHex: String,
    val goldReward: Int = 0,
    val itemRewards: List<GameItem> = emptyList(),
    val spawnEnemies: List<Enemy> = emptyList(),
)

internal data class EnemySpec(
    val kind: EnemyKind,
    val name: String,
    val hp: Double,
    val damage: Double,
    val speed: Double,
    val attackRange: Double,
    val goldDrop: Pair<Int, Int>,
    val lootTable: List<String>,
)

private fun findSafeAmbushSpawns(
    session: GameWorldSession,
    zone: ZoneData,
    building: BuildingPortal,
    count: Int,
): List<Pair<Double, Double>> {
    val p = session.player
    val map = building.interiorMap
    val candidates = mutableListOf<Pair<Double, Double>>()
    val radii = listOf(2.4, 1.8, 3.0, 1.4)
    val angleSteps = 12

    for (r in radii) {
        for (i in 0 until angleSteps) {
            val angle = (i.toDouble() / angleSteps) * Math.PI * 2.0
            val tx = p.x + cos(angle) * r
            val ty = p.y + sin(angle) * r
            if (!isWalkableForEnemy(session, map, tx, ty, zone, building.interiorId)) continue
            if (candidates.any { hypot(it.first - tx, it.second - ty) < 1.3 }) continue
            candidates += tx to ty
            if (candidates.size >= count) return candidates
        }
    }

    while (candidates.size < count) {
        candidates += building.spawnX to building.spawnY
    }
    return candidates
}

internal fun rollDungeonOrRuinEncounter(
    session: GameWorldSession,
    zone: ZoneData,
    building: BuildingPortal,
): DynamicEncounterResult? {
    val isDungeonOrRuin = building.isDungeon || building.kind in setOf(
        BuildingKind.DUNGEON_CRYPT,
        BuildingKind.CAVE_GROTTO,
        BuildingKind.SECRET_SANCTUM,
        BuildingKind.STONE_RUIN,
    )
    if (!isDungeonOrRuin) return null

    // Enforce a 2-day re-entry cooldown per dungeon/ruin interior
    val lastDay = session.dungeonEncounterCooldowns[building.interiorId] ?: -99
    if (session.dayCount - lastDay < 2) return null

    if (Random.nextDouble() > 0.42) return null
    session.dungeonEncounterCooldowns[building.interiorId] = session.dayCount

    val p = session.player
    val pLv = max(1, ((p.skills.values.sum() / max(1, p.skills.size)) * 0.25).toInt())
    val roll = Random.nextDouble()

    when {
        roll < 0.28 -> {
            // 1. Fallen Adventurer Corpse
            val gold = 10 + Random.nextInt(22) * pLv
            val dropItem = when (Random.nextInt(5)) {
                0 -> createItemFromTemplate("healing_potion", 1 + Random.nextInt(2))
                1 -> createItemFromTemplate("mana_potion", 1)
                2 -> createItemFromTemplate("iron_ingot", 1 + Random.nextInt(2))
                3 -> createItemFromTemplate("bandage", 2)
                else -> createItemFromTemplate("trail_rations", 2)
            }
            p.gold += gold
            addInventoryItem(session, dropItem)
            val unlockedBp = if (Random.nextDouble() < 0.25) {
                tryUnlockRareBlueprint(session, "Fallen Adventurer's Journal")
            } else {
                null
            }
            val bpSuffix = if (unlockedBp != null) " Deciphered Rare Blueprint: ${unlockedBp.blueprint.name}!" else ""
            return DynamicEncounterResult(
                title = "Fallen Adventurer Remains",
                message = "Discovered a fallen traveler's pack (+${gold}g, +${dropItem.quantity}x ${dropItem.name}, and journal notes).$bpSuffix",
                colorHex = "#f59e0b",
                goldReward = gold,
                itemRewards = listOf(dropItem),
            )
        }
        roll < 0.54 -> {
            // 2. Wounded Wanderer (consumes real bandages or healing potion)
            val hasBandage = getInventoryResourceQty(p, "bandage") >= 1
            val hasPotion = getInventoryResourceQty(p, "healing_potion") >= 1
            if (hasBandage) {
                consumeInventoryQty(p, "bandage", 1)
                val rewardGold = 18 * pLv
                p.gold += rewardGold
                val giftId = when (Random.nextInt(3)) {
                    0 -> "arcane_herb"
                    1 -> "mithril_ore"
                    else -> "gem_jade"
                }
                val gift = createItemFromTemplate(giftId, 1)
                addInventoryItem(session, gift)
                p.rest = min(100.0, p.rest + 25.0)
                gainSkill(session, SkillId.SURVIVAL, 0.45)
                awardFame(session, 6, "tending a wounded explorer")
                return DynamicEncounterResult(
                    title = "Aided Wounded Wanderer",
                    message = "Used 1x Bandage to treat an injured explorer (+${rewardGold}g, +1x ${gift.name}, +Rest & Survival XP).",
                    colorHex = "#34d399",
                    goldReward = rewardGold,
                    itemRewards = listOf(gift),
                )
            }
            if (hasPotion) {
                consumeInventoryQty(p, "healing_potion", 1)
                val rewardGold = 12 * pLv
                p.gold += rewardGold
                val gift = createItemFromTemplate("arcane_herb", 1)
                addInventoryItem(session, gift)
                p.rest = min(100.0, p.rest + 15.0)
                gainSkill(session, SkillId.SURVIVAL, 0.35)
                awardFame(session, 4, "sharing a healing draught")
                return DynamicEncounterResult(
                    title = "Aided Wounded Wanderer",
                    message = "Shared 1x Healing Potion with a stranded explorer (+${rewardGold}g, +1x ${gift.name}).",
                    colorHex = "#34d399",
                    goldReward = rewardGold,
                    itemRewards = listOf(gift),
                )
            }
            return DynamicEncounterResult(
                title = "Wounded Wanderer Needs Aid",
                message = "A wounded explorer pleads for Bandages or a Healing Potion, but your Pack holds none.",
                colorHex = "#94a3b8",
            )
        }
        roll < 0.82 -> {
            // 3. Level-Tiered Ambush with safe walkable spawns
            zone.enemies.removeAll { it.interiorId == building.interiorId && it.id.startsWith("ambush_") && it.dead }
            val existingAmbush = zone.enemies.count { it.interiorId == building.interiorId && it.id.startsWith("ambush_") && !it.dead }
            if (existingAmbush >= 2) return null

            val enemySpec = when {
                pLv >= 4 -> EnemySpec(
                    EnemyKind.LICH_LORD,
                    "Ambush Shade-Lord",
                    180.0,
                    22.0,
                    2.4,
                    1.8,
                    12 to 28,
                    listOf("obsidian_shard", "gem_amethyst", "gem_ruby", "mana_potion"),
                )
                pLv >= 3 -> EnemySpec(
                    EnemyKind.SKELETON,
                    "Ambush Risen Assassin",
                    120.0,
                    18.0,
                    2.3,
                    1.5,
                    8 to 20,
                    listOf("ectoplasm", "arcane_herb", "healing_potion", "gem_sapphire"),
                )
                pLv >= 2 -> EnemySpec(
                    EnemyKind.BANDIT,
                    "Ambush Cutthroat",
                    85.0,
                    14.0,
                    2.2,
                    1.4,
                    5 to 14,
                    listOf("iron_ore", "bandage", "lockpick", "gem_garnet"),
                )
                else -> EnemySpec(
                    EnemyKind.WOLF,
                    "Ambush Den Stalker",
                    55.0,
                    10.0,
                    2.5,
                    1.2,
                    3 to 9,
                    listOf("raw_meat", "wolf_pelt", "leather_hide", "bandage"),
                )
            }
            val spawns = findSafeAmbushSpawns(session, zone, building, 2)
            val stamp = System.nanoTime()
            val enemy1 = Enemy(
                id = "ambush_1_$stamp",
                kind = enemySpec.kind,
                name = enemySpec.name,
                disposition = CreatureDisposition.HOSTILE,
                x = spawns[0].first,
                y = spawns[0].second,
                homeX = spawns[0].first,
                homeY = spawns[0].second,
                hp = enemySpec.hp,
                maxHp = enemySpec.hp,
                damage = enemySpec.damage,
                speed = enemySpec.speed,
                aggroRange = 8.0,
                attackRange = enemySpec.attackRange,
                attackCooldown = 0.0,
                lootTable = enemySpec.lootTable,
                goldDrop = enemySpec.goldDrop,
                zoneId = session.currentZone,
                interiorId = building.interiorId,
                aiState = AiState.CHASE,
                provoked = true,
            )
            val enemy2 = enemy1.copy(
                id = "ambush_2_$stamp",
                x = spawns[1].first,
                y = spawns[1].second,
                homeX = spawns[1].first,
                homeY = spawns[1].second,
            )
            zone.enemies += listOf(enemy1, enemy2)
            session.rebuildPartition(session.currentZone)
            return DynamicEncounterResult(
                title = "Sudden Tiered Ambush!",
                message = "Hostile ${enemySpec.name}s emerge from the shadows!",
                colorHex = "#ef4444",
                spawnEnemies = listOf(enemy1, enemy2),
            )
        }
        else -> {
            // 4. Elusive Treasure Goblin / Loot Glimmer Sprite
            val goblinGold = 45 * pLv
            p.gold += goblinGold
            val gemPool = listOf("gem_sunstone", "gem_sapphire", "gem_jade", "gem_ruby", "gem_opal")
            val rareGem = createItemFromTemplate(gemPool[Random.nextInt(gemPool.size)], 1)
            addInventoryItem(session, rareGem)
            return DynamicEncounterResult(
                title = "Treasure Glimmer Sprite",
                message = "Cornered a fleeing treasure sprite before it vanished (+${goblinGold}g, +1x ${rareGem.name}!).",
                colorHex = "#38bdf8",
                goldReward = goblinGold,
                itemRewards = listOf(rareGem),
            )
        }
    }
}
