package com.example.game.engine

import com.example.game.audio.sfx
import com.example.game.data.*
import com.example.game.model.*
import com.example.game.world.MAP_SIZE
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private fun riftInteriorForBoss(bossId: String): String = when (bossId) {
    "boss_woods_warren" -> "interior_woods_warren"
    "boss_coast_cavern" -> "interior_coast_cavern"
    "boss_ironcrag_mine" -> "interior_ironcrag_mine"
    "boss_caldera_sanctum" -> "interior_caldera_sanctum"
    else -> "interior_ruins_catacombs"
}

fun startRiftTrial(
    session: GameWorldSession,
    bossId: String,
    mythicTier: Int,
    affixes: Set<RiftAffix>,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    val p = session.player
    if (p.isDead) {
        setStatus(session, "Spirits cannot enter Astral Rift Trials — resurrect first.")
        return false
    }
    if (session.activeRiftTrial != null || session.activeArenaSession != null) {
        setStatus(session, "Complete or leave your active trial before opening another Rift.")
        return false
    }

    val preset = RIFT_BOSS_PRESETS.firstOrNull { it.bossId == bossId } ?: return false
    if (!isRiftBossUnlocked(p, session.quests, preset.bossId)) {
        setStatus(session, "Echo sealed: ${getRiftBossUnlockHint(preset.bossId)} to unlock this Rift Trial.")
        return false
    }
    val scalars = getRiftTierScalars(mythicTier)
    val ironcladMult = if (RiftAffix.IRONCLAD in affixes) 1.35 else 1.0
    val frenziedMult = if (RiftAffix.FRENZIED in affixes) 1.22 else 1.0

    val targetZoneId = preset.originZone
    val targetInteriorId = riftInteriorForBoss(preset.bossId)
    val targetZone = session.world[targetZoneId] ?: return false
    if (targetZone.buildings.none { it.interiorId == targetInteriorId }) return false

    val retZone = session.currentZone
    val retInterior = session.currentInterior
    val retX = p.x
    val retY = p.y

    val riftEnemyId = "rift_boss_${preset.bossId}_${System.nanoTime()}"
    val scaledHp = (preset.baseHp * scalars.hpMult * ironcladMult).roundToInt().toDouble()
    val scaledDmg = (preset.baseDamage * scalars.dmgMult).roundToInt().toDouble()
    val scaledSpeed = preset.speed * scalars.speedMult * frenziedMult

    // Clear any lingering temporary rift bosses or summoned minions in that room
    targetZone.enemies.removeAll {
        it.interiorId == targetInteriorId && (it.mythicTier > 0 || it.id.startsWith("boss_skel_"))
    }
    // Temporarily suppress living normal bosses in the sanctum so only the Mythic Rift encounter spawns cleanly
    val suppressedNormalIds = mutableListOf<String>()
    for (en in targetZone.enemies) {
        if (en.interiorId == targetInteriorId && en.isBoss && en.mythicTier == 0 && !en.dead) {
            en.dead = true
            en.respawnTimer = 600.0
            suppressedNormalIds += en.id
        }
    }

    val riftBoss = Enemy(
        id = riftEnemyId,
        kind = preset.kind,
        name = "Mythic ${preset.name}",
        disposition = CreatureDisposition.HOSTILE,
        alignment = Alignment.EVIL,
        provoked = true,
        x = 12.0,
        y = 8.5,
        homeX = 12.0,
        homeY = 8.5,
        hp = scaledHp,
        maxHp = scaledHp,
        damage = scaledDmg,
        speed = scaledSpeed,
        aggroRange = 22.0,
        attackRange = preset.attackRange,
        attackCooldown = 0.0,
        isBoss = true,
        lootTable = listOf("mithril_ingot", "obsidian_shard", "blank_runestone", "soul_seal"),
        goldDrop = (scalars.baseGold / 2) to scalars.baseGold,
        zoneId = targetZoneId,
        interiorId = targetInteriorId,
        aiState = AiState.CHASE,
        specialCooldown = 2.0,
        mythicTier = mythicTier.coerceIn(1, 3),
        riftAffixes = affixes,
    )
    targetZone.enemies += riftBoss

    session.currentZone = targetZoneId
    session.currentInterior = targetInteriorId
    applyPersistedDungeonStates(session)
    // Spawn directly inside the Boss Arena (y=7..13, x=5..19) facing the Mythic Boss at (12.0, 8.5)
    // so unopened dungeon wing seals never wall off the Rift encounter.
    p.x = 12.0
    p.y = 12.4
    p.facing = Direction.N
    p.targetX = null
    p.targetY = null
    p.invulnTimer = 0.8
    session.projectiles.clear()
    session.groundTelegraphs.clear()
    session.lockedEnemyId = riftEnemyId
    session.activeRiftTrial = RiftTrialSessionState(
        bossId = preset.bossId,
        bossName = riftBoss.name,
        mythicTier = mythicTier.coerceIn(1, 3),
        affixes = affixes,
        spawnedEnemyId = riftEnemyId,
        returnZone = retZone,
        returnInteriorId = retInterior,
        returnX = retX,
        returnY = retY,
        suppressedNormalBossIds = suppressedNormalIds,
    )
    getActiveCompanions(p).forEachIndexed { idx, c ->
        c.x = p.x + if (idx == 0) -1.2 else 1.2
        c.y = p.y + 0.2
    }
    session.rebuildPartition(targetZoneId)
    session.minimapNeedsRebuild = true
    session.worldTileChunkDirty = true

    sfx.cast()
    spawnParticles(session, p.x, p.y, scalars.colorHex, 24, 3.2)
    spawnFloatingText(session, p.x, p.y - 1.5, "${scalars.label} Rift Opened!", scalars.colorHex, 2.2)
    setStatus(session, "Entered ${scalars.label} Rift against ${riftBoss.name} (Safe Evacuation if defeated)!")
    return true
}

fun evacuateOrLeaveRiftTrial(session: GameWorldSession, defeated: Boolean) {
    val trial = session.activeRiftTrial ?: return
    val p = session.player
    val riftInteriorId = session.currentInterior
    session.world[session.currentZone]?.let { z ->
        z.enemies.removeAll {
            it.id == trial.spawnedEnemyId ||
                (riftInteriorId != null && it.interiorId == riftInteriorId && (it.mythicTier > 0 || it.id.startsWith("boss_skel_")))
        }
        if (trial.suppressedNormalBossIds.isNotEmpty()) {
            for (en in z.enemies) {
                if (en.id in trial.suppressedNormalBossIds) {
                    en.dead = false
                    en.hp = en.maxHp
                    en.respawnTimer = 0.0
                    en.x = en.homeX
                    en.y = en.homeY
                    en.provoked = false
                    en.aiState = AiState.IDLE
                    en.bossPhase = 1
                    en.statusEffects.clear()
                }
            }
        }
        session.rebuildPartition(z.id)
    }
    session.projectiles.clear()
    session.groundTelegraphs.clear()
    session.lockedEnemyId = null

    session.currentZone = trial.returnZone
    session.currentInterior = trial.returnInteriorId
    p.x = trial.returnX
    p.y = trial.returnY
    p.targetX = null
    p.targetY = null
    p.blocking = false
    p.actionKind = null
    p.statusEffects.clear()

    if (defeated) {
        p.isDead = false
        p.hp = max(12.0, p.maxHp * 0.35)
        p.mp = max(10.0, p.mp.coerceAtLeast(p.maxMp * 0.35))
        p.stamina = max(15.0, p.stamina.coerceAtLeast(p.maxStamina * 0.45))
        p.invulnTimer = 2.0
        sfx.heal()
        setStatus(session, "Astral Anchor pulled you safely out of the Rift (all gear & gold preserved).")
    } else {
        sfx.door()
        setStatus(session, "Returned safely from the Astral Rift Trial.")
    }

    getActiveCompanions(p).forEachIndexed { idx, c ->
        c.x = p.x + if (idx == 0) -1.0 else 1.0
        c.y = p.y + 0.8
    }
    session.activeRiftTrial = null
    session.rebuildPartition(session.currentZone)
    session.minimapNeedsRebuild = true
    session.worldTileChunkDirty = true
}

fun onRiftBossDefeated(
    session: GameWorldSession,
    en: Enemy,
    callbacks: SimulationCallbacks? = null,
) {
    val trial = session.activeRiftTrial ?: return
    if (en.id != trial.spawnedEnemyId) return

    val p = session.player
    val scalars = getRiftTierScalars(trial.mythicTier)
    val extraAffixBonus = max(0, trial.affixes.size - 1)
    val sigils = scalars.baseSigils + extraAffixBonus
    val goldReward = scalars.baseGold + extraAffixBonus * 35
    val fameReward = scalars.baseFame + extraAffixBonus * 15

    p.mythicSigils += sigils
    p.mythicRiftClears += 1
    p.gold += goldReward
    awardFame(session, fameReward, "conquering ${trial.bossName} (${scalars.label})")

    val relic = createUnidentifiedRelic(3, en.zoneId)
    addInventoryItem(session, relic)
    addInventoryItem(session, createItemFromTemplate("blank_runestone", 1 + (trial.mythicTier / 2)))
    if (Random.nextDouble() < 0.65) {
        tryUnlockRareBlueprint(session, trial.bossName)
    }

    // Clear any lingering boss, summoned minions, or affix hazards so nothing strikes or respawns after victory
    val riftInteriorId = session.currentInterior
    session.world[session.currentZone]?.let { z ->
        z.enemies.removeAll {
            it.id == trial.spawnedEnemyId ||
                (riftInteriorId != null && it.interiorId == riftInteriorId && (it.mythicTier > 0 || it.id.startsWith("boss_skel_")))
        }
        session.rebuildPartition(z.id)
    }
    session.groundTelegraphs.clear()
    session.projectiles.clear()
    session.lockedEnemyId = null
    p.statusEffects.clear()

    trial.bossDefeated = true
    sfx.skillUp()
    spawnParticles(session, en.x, en.y, scalars.colorHex, 28, 3.6)
    spawnFloatingText(session, p.x, p.y - 1.6, "Rift Cleared! +$sigils Sigils!", scalars.colorHex, 2.4)
    setStatus(
        session,
        "${scalars.label} Rift Victory! +$sigils Mythic Sigils, +${goldReward}g, +${fameReward} Fame & ${relic.name}! Collect your loot and tap Return on the Rift banner.",
    )
}

fun tickRiftTrialAffixes(
    session: GameWorldSession,
    dt: Double,
    buffs: EffectiveBuffModifiers,
    callbacks: SimulationCallbacks? = null,
) {
    val trial = session.activeRiftTrial ?: return
    val p = session.player
    if (p.isDead) return
    val boss = session.getActiveEnemies().firstOrNull { it.id == trial.spawnedEnemyId && !it.dead } ?: return

    if (RiftAffix.FRENZIED in trial.affixes && boss.attackCooldown > 0.0) {
        boss.attackCooldown = max(0.0, boss.attackCooldown - dt * 0.22)
    }

    trial.affixPulseTimer -= dt
    if (trial.affixPulseTimer > 0.0) return
    trial.affixPulseTimer = if (RiftAffix.FRENZIED in trial.affixes) 3.8 else 4.8

    if (RiftAffix.EMBER_WREATHED in trial.affixes) {
        session.groundTelegraphs += GroundTelegraph(
            id = "rift_ember_${System.nanoTime()}",
            x = p.x,
            y = p.y,
            targetX = p.x,
            targetY = p.y,
            radius = 2.1,
            duration = 1.05,
            colorHex = "#f97316",
            damage = boss.damage * 0.72,
            statusKind = CombatStatusKind.BURN,
            statusDuration = 4.0,
            sourceEnemyId = boss.id,
            sourceName = "Ember-Wreathed Rift",
            isElemental = true,
            zoneId = session.currentZone,
            interiorId = session.currentInterior,
        )
    }
    if (RiftAffix.RIMEBOUND in trial.affixes) {
        session.groundTelegraphs += GroundTelegraph(
            id = "rift_rime_${System.nanoTime()}",
            x = p.x + 0.6,
            y = p.y - 0.5,
            targetX = p.x + 0.6,
            targetY = p.y - 0.5,
            radius = 2.0,
            duration = 1.1,
            colorHex = "#38bdf8",
            damage = boss.damage * 0.65,
            statusKind = CombatStatusKind.STAGGER,
            statusDuration = 2.0,
            sourceEnemyId = boss.id,
            sourceName = "Rimebound Rift",
            isElemental = true,
            zoneId = session.currentZone,
            interiorId = session.currentInterior,
        )
    }
    if (RiftAffix.IRONCLAD in trial.affixes && !boss.shieldGuardActive && boss.hp < boss.maxHp * 0.75) {
        boss.shieldGuardActive = true
        boss.shieldGuardCooldown = 4.0
        spawnFloatingText(session, boss.x, boss.y - 1.4, "Ironclad Ward!", "#94a3b8", 1.3)
    }
}

fun startArenaBout(
    session: GameWorldSession,
    tier: ArenaTier,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    val p = session.player
    if (p.isDead) {
        setStatus(session, "Spirits cannot enter the Proving Grounds — resurrect first.")
        return false
    }
    if (session.activeArenaSession != null || session.activeRiftTrial != null) {
        setStatus(session, "Already inside an active combat trial!")
        return false
    }
    if (p.gold < tier.entryGold) {
        setStatus(session, "Need ${tier.entryGold}g entry purse for ${tier.label}.")
        return false
    }

    p.gold -= tier.entryGold
    if (session.currentZone != BiomeId.VALENFORD || session.currentInterior != null) {
        session.currentZone = BiomeId.VALENFORD
        session.currentInterior = null
    }
    val retX = if (hypot(p.x - 228.0, p.y - 183.0) <= 12.0) p.x else 222.0
    val retY = if (hypot(p.x - 228.0, p.y - 183.0) <= 12.0) p.y else 189.0

    p.x = 229.0
    p.y = 184.0
    p.targetX = null
    p.targetY = null
    p.hp = min(p.maxHp, max(p.hp, p.maxHp * 0.85))
    p.stamina = p.maxStamina
    p.invulnTimer = 1.2
    p.statusEffects.clear()
    session.projectiles.clear()
    session.groundTelegraphs.clear()
    session.lockedEnemyId = null
    getActiveCompanions(p).forEachIndexed { idx, c ->
        c.x = p.x + if (idx == 0) -1.2 else 1.2
        c.y = p.y + 0.5
    }

    val arena = ArenaSessionState(
        tier = tier,
        currentWave = 1,
        totalWaves = tier.waves,
        returnX = retX,
        returnY = retY,
    )
    session.activeArenaSession = arena
    spawnArenaWave(session, arena, 1)
    session.minimapNeedsRebuild = true
    session.worldTileChunkDirty = true
    return true
}

fun spawnArenaWave(
    session: GameWorldSession,
    arena: ArenaSessionState,
    waveNum: Int,
) {
    val zone = session.world[BiomeId.VALENFORD] ?: return
    // Purge any dead/lingering challengers from prior waves so they never respawn mid-bout
    zone.enemies.removeAll { it.arenaWaveTag != null }
    val specs = buildArenaWaveEnemies(arena.tier, waveNum)
    arena.waveEnemyIds.clear()
    val angleStep = (Math.PI * 2.0) / max(1, specs.size)
    specs.forEachIndexed { idx, spec ->
        val ang = -Math.PI / 2.0 + idx * angleStep
        val sx = (229.0 + cos(ang) * 4.2).coerceIn(222.5, 235.5)
        val sy = (182.0 + sin(ang) * 3.2).coerceIn(177.5, 186.5)
        val eId = "arena_${arena.tier.wire}_w${waveNum}_${System.nanoTime()}_$idx"
        zone.enemies += Enemy(
            id = eId,
            kind = spec.kind,
            name = spec.name,
            disposition = CreatureDisposition.HOSTILE,
            alignment = Alignment.EVIL,
            provoked = true,
            isElite = spec.isElite,
            x = sx,
            y = sy,
            homeX = sx,
            homeY = sy,
            hp = spec.hp,
            maxHp = spec.hp,
            damage = spec.damage,
            speed = spec.speed,
            aggroRange = 18.0,
            attackRange = spec.attackRange,
            attackCooldown = 0.0,
            lootTable = emptyList(),
            goldDrop = 4 to 8,
            zoneId = BiomeId.VALENFORD,
            aiState = AiState.CHASE,
            arenaWaveTag = "arena_w$waveNum",
        )
        arena.waveEnemyIds += eId
    }
    session.rebuildPartition(BiomeId.VALENFORD)
    sfx.parry()
    spawnParticles(session, 229.0, 182.0, arena.tier.colorHex, 18, 2.8)
    spawnFloatingText(session, session.player.x, session.player.y - 1.5, "Wave $waveNum / ${arena.totalWaves}!", arena.tier.colorHex, 2.0)
    setStatus(session, "${arena.tier.label} — Wave $waveNum of ${arena.totalWaves}: Defeat ${specs.size} challengers!")
}

fun onArenaEnemyDefeated(
    session: GameWorldSession,
    enemyId: String,
    callbacks: SimulationCallbacks? = null,
) {
    val arena = session.activeArenaSession ?: return
    if (enemyId !in arena.waveEnemyIds) return
    arena.waveEnemyIds.remove(enemyId)
    if (arena.waveEnemyIds.isNotEmpty()) return

    if (arena.currentWave < arena.totalWaves) {
        arena.currentWave += 1
        arena.intermissionSec = 2.2
        val p = session.player
        p.hp = min(p.maxHp, p.hp + p.maxHp * 0.18)
        p.stamina = min(p.maxStamina, p.stamina + p.maxStamina * 0.35)
        spawnFloatingText(session, p.x, p.y - 1.3, "Wave Cleared! Next up...", "#4ade80", 1.7)
        setStatus(session, "Wave ${arena.currentWave - 1} cleared! Preparing Wave ${arena.currentWave}/${arena.totalWaves}...")
        return
    }

    // Arena Tier Completed!
    val p = session.player
    val tier = arena.tier
    p.arenaTokens += tier.rewardTokens
    p.gold += tier.rewardGold
    awardFame(session, tier.rewardFame, "winning ${tier.label} in the Proving Grounds")
    p.reputation += 8
    val tierNum = when (tier) {
        ArenaTier.INITIATE -> 1
        ArenaTier.GLADIATOR -> 2
        ArenaTier.CHAMPION -> 3
    }
    p.arenaBestWaveTier = max(p.arenaBestWaveTier, tierNum)
    p.hp = p.maxHp
    p.mp = p.maxMp
    p.stamina = p.maxStamina

    val bonusTpl = when (tier) {
        ArenaTier.INITIATE -> listOf("repair_kit", "spiced_cider", "oil_fire").random()
        ArenaTier.GLADIATOR -> listOf("gem_jade", "blank_runestone", "elixir_berserk").random()
        ArenaTier.CHAMPION -> listOf("gem_sunstone", "blank_runestone", "soul_seal").random()
    }
    val prize = createItemFromTemplate(bonusTpl, 1)
    addInventoryItem(session, prize)
    if (tier == ArenaTier.CHAMPION) {
        addInventoryItem(session, createUnidentifiedRelic(3, BiomeId.VALENFORD))
    }

    // Auto-collect any uncollected loot drops inside the Arena ring before returning the player
    val lootIter = session.groundLoot.iterator()
    while (lootIter.hasNext()) {
        val gl = lootIter.next()
        if (gl.zoneId == BiomeId.VALENFORD && gl.interiorId == null && hypot(gl.x - 229.0, gl.y - 182.0) <= 10.0) {
            if (gl.gold > 0) p.gold += gl.gold
            for (it in gl.items) {
                addInventoryItem(session, it)
            }
            lootIter.remove()
        }
    }

    session.world[BiomeId.VALENFORD]?.let { z ->
        z.enemies.removeAll { it.arenaWaveTag != null }
        session.rebuildPartition(BiomeId.VALENFORD)
    }
    session.projectiles.clear()
    session.groundTelegraphs.clear()
    session.lockedEnemyId = null
    p.statusEffects.clear()
    p.x = arena.returnX
    p.y = arena.returnY
    p.targetX = null
    p.targetY = null
    p.blocking = false
    p.actionKind = null
    p.invulnTimer = max(p.invulnTimer, 1.0)
    getActiveCompanions(p).forEachIndexed { idx, c ->
        c.x = p.x + if (idx == 0) -1.0 else 1.0
        c.y = p.y + 0.8
    }
    session.activeArenaSession = null

    sfx.skillUp()
    spawnParticles(session, p.x, p.y, "#fbbf24", 26, 3.4)
    spawnFloatingText(session, p.x, p.y - 1.6, "${tier.label} Victory!", tier.colorHex, 2.3)
    setStatus(
        session,
        "${tier.label} Victorious! +${tier.rewardTokens} Arena Marks, +${tier.rewardGold}g, +${tier.rewardFame} Fame & 1x ${prize.name}!",
    )
}

fun evacuateOrForfeitArena(session: GameWorldSession, defeated: Boolean) {
    val arena = session.activeArenaSession ?: return
    val p = session.player
    session.world[BiomeId.VALENFORD]?.let { z ->
        z.enemies.removeAll { it.arenaWaveTag != null }
        session.rebuildPartition(BiomeId.VALENFORD)
    }
    session.projectiles.clear()
    session.groundTelegraphs.clear()
    session.lockedEnemyId = null
    p.x = arena.returnX
    p.y = arena.returnY
    p.targetX = null
    p.targetY = null
    p.blocking = false
    p.actionKind = null
    p.statusEffects.clear()
    getActiveCompanions(p).forEachIndexed { idx, c ->
        c.x = p.x + if (idx == 0) -1.0 else 1.0
        c.y = p.y + 0.8
    }

    if (defeated) {
        p.isDead = false
        p.hp = max(14.0, p.maxHp * 0.40)
        p.mp = max(10.0, p.mp.coerceAtLeast(p.maxMp * 0.40))
        p.stamina = max(15.0, p.stamina.coerceAtLeast(p.maxStamina * 0.50))
        p.invulnTimer = 2.0
        sfx.heal()
        setStatus(session, "Arena Healers pulled you out of the ring safely (gear & gold preserved).")
    } else {
        sfx.click()
        setStatus(session, "Step-out from ${arena.tier.label} accepted. Challenge Arena Master Gareth anytime!")
    }
    session.activeArenaSession = null
}

fun tickArenaSession(session: GameWorldSession, dt: Double) {
    val arena = session.activeArenaSession ?: return
    if (arena.intermissionSec > 0.0) {
        arena.intermissionSec -= dt
        if (arena.intermissionSec <= 0.0) {
            arena.intermissionSec = 0.0
            spawnArenaWave(session, arena, arena.currentWave)
        }
    }
}

fun spawnAwakenedElite(
    session: GameWorldSession,
    eliteId: String,
): Boolean {
    val spec = ELITE_QUARRY_DEFS.firstOrNull { it.id == eliteId } ?: return false
    val zone = session.world[spec.zoneId] ?: return false
    val alreadyUp = zone.enemies.any { !it.dead && it.isAwakened && it.eliteId == eliteId }
    if (alreadyUp) return false

    val sx = (spec.x + 1.5).coerceIn(8.0, MAP_SIZE - 9.0)
    val sy = (spec.y + 1.5).coerceIn(8.0, MAP_SIZE - 9.0)
    zone.enemies += Enemy(
        id = "awakened_${eliteId}_${System.nanoTime()}",
        kind = spec.kind,
        name = "Awakened ${spec.name}",
        disposition = CreatureDisposition.HOSTILE,
        alignment = Alignment.EVIL,
        provoked = false,
        isElite = true,
        isAwakened = true,
        eliteId = spec.id,
        eliteTitle = "Awakened Apex",
        x = sx,
        y = sy,
        homeX = sx,
        homeY = sy,
        hp = (spec.hp * 1.9).roundToInt().toDouble(),
        maxHp = (spec.hp * 1.9).roundToInt().toDouble(),
        damage = (spec.damage * 1.55).roundToInt().toDouble(),
        speed = 3.5,
        aggroRange = 9.0,
        attackRange = if (spec.kind in setOf(EnemyKind.TIDE_DRAKE, EnemyKind.ASH_WYVERN)) 5.5 else 1.7,
        attackCooldown = 0.0,
        lootTable = spec.lootTable + listOf("blank_runestone", "gem_sunstone"),
        goldDrop = (spec.goldDrop.first * 2) to (spec.goldDrop.second * 2),
        zoneId = spec.zoneId,
        wanderRadius = 2.5,
    )
    if (session.world.isNotEmpty()) {
        session.rebuildPartition(spec.zoneId)
    }
    setStatus(session, "Awakened Quarry Stirred! Awakened ${spec.name} prowls ${biomeName(spec.zoneId)} (${spec.x}, ${spec.y})!")
    return true
}

fun onAwakenedEliteDefeated(
    session: GameWorldSession,
    en: Enemy,
    callbacks: SimulationCallbacks? = null,
) {
    if (!en.isAwakened) return
    val p = session.player
    p.awakenedElitesSlain += 1
    p.mythicSigils += 2
    val eid = en.eliteId ?: return
    advanceBountyProgress(session, ContractKind.HUNT, eid, 1)
    addInventoryItem(session, createItemFromTemplate(listOf("gem_ruby", "gem_sunstone", "gem_sapphire").random(), 1))
    awardFame(session, 45, "slaying Awakened ${en.name}")
    sfx.skillUp()
    spawnFloatingText(session, en.x, en.y - 1.6, "Awakened Quarry Slain! +2 Sigils", "#f43f5e", 2.1)
    setStatus(session, "Vanquished ${en.name}! (+2 Mythic Sigils, +1 Gem, +45 Fame)")
}
