package com.example.game.engine

import com.example.game.audio.CreatureAudioEvent
import com.example.game.audio.VoiceEmotion
import com.example.game.audio.sfx
import com.example.game.data.*
import com.example.game.model.*
import com.example.game.world.BIOME_META
import com.example.game.world.PLAYER_SPAWN
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

interface SimulationCallbacks {
    fun onOpenDialogue(npc: NPC)
    fun onOpenMarket(npc: NPC)
    fun onOpenForge()
    fun onOpenBank()
    fun onOpenBountyBoard()
    fun onOpenLoreBook(bookId: String)
    fun onOpenHouseStation(station: HouseStationKind)
    fun onOpenLockpick(node: WorldNode)
    fun onOpenTavernDice()
    fun onOpenRiftTrial()
    fun onOpenHomesteadBuilder()
    fun onPlayerDied(cause: String)
    fun onSkillTracked(skillId: SkillId)
    fun onSaveRequested(silent: Boolean)
}

fun gainSkill(
    session: GameWorldSession,
    skillId: SkillId,
    rawXp: Double,
    difficulty: Double? = null,
    callbacks: SimulationCallbacks? = null,
) {
    val p = session.player
    val prevVal = p.skills[skillId] ?: 0.0
    if (prevVal >= 100.0) return

    var effXp = rawXp
    if (difficulty != null) {
        val diff = prevVal - difficulty
        val scale = when {
            diff <= 5 -> 1.0
            diff <= 15 -> 0.55
            diff <= 25 -> 0.28
            diff <= 38 -> 0.1
            else -> 0.03
        }
        effXp = rawXp * scale
    }

    val tierDrag = when {
        prevVal >= 85 -> 0.18
        prevVal >= 65 -> 0.34
        prevVal >= 40 -> 0.58
        prevVal >= 18 -> 0.8
        else -> 1.0
    }
    val restXpMult = getEffectiveBuffModifiers(p.activeBuffs).xpBonusMult
    val homesteadXpMult = if (isPlayerNearOwnHomestead(session, 7.5)) 1.20 else 1.0
    effXp = max(0.015, effXp * tierDrag * restXpMult * homesteadXpMult * p.difficulty.xpMult)

    var newVal = min(100.0, prevVal + effXp)
    newVal = (newVal * 10.0).roundToInt() / 10.0
    p.skills[skillId] = newVal
    p.skillXp[skillId] = (p.skillXp[skillId] ?: 0.0) + effXp

    if (skillId == SkillId.TACTICS) {
        val nextMaxStam = 100.0 + (newVal * 0.6).toInt()
        if (nextMaxStam > p.maxStamina) {
            p.stamina = min(nextMaxStam, p.stamina + (nextMaxStam - p.maxStamina))
            p.maxStamina = nextMaxStam
        }
    }

    // Keep the player's explicitly pinned HUD skill locked; do not auto-switch on background XP.

    val prevMilestone = floor(prevVal / 10.0).toInt()
    val newMilestone = floor(newVal / 10.0).toInt()
    if (newMilestone > prevMilestone && newVal >= 10.0) {
        val rank = getSkillRankInfo(newVal)
        spawnFloatingText(session, p.x, p.y - 1.3, "${getSkillDisplayName(skillId)} ${newVal.toInt()}! (${rank.current.title})", "#c89b3c", 1.8)
        sfx.skillUp()
        setStatus(session, "Skill Milestone! ${getSkillDisplayName(skillId)} reached ${newVal.toInt()}.0 (${rank.current.title}).")
        awardFame(session, 5, "Mastering ${getSkillDisplayName(skillId)}")
    }
    if (skillId in setOf(SkillId.BLACKSMITHING, SkillId.TAILORING, SkillId.ALCHEMY, SkillId.TINKERING, SkillId.RUNECRAFT)) {
        syncCraftingMilestonePerks(session)
    }
}

fun awardFame(session: GameWorldSession, amount: Int, reason: String? = null) {
    if (amount <= 0) return
    val p = session.player
    val prevTier = getFameInfo(p.fame).tierIndex
    p.fame += amount
    val nextInfo = getFameInfo(p.fame)
    if (nextInfo.tierIndex > prevTier) {
        sfx.skillUp()
        spawnFloatingText(session, p.x, p.y - 1.5, "Renown: ${nextInfo.label}!", nextInfo.colorHex, 2.2)
        val suffix = if (reason != null) " ($reason)" else ""
        setStatus(session, "Your renown grows across the valley$suffix — people now call you \"${nextInfo.label}\"!")
    }
}

fun advanceBountyProgress(session: GameWorldSession, kind: ContractKind, key: String, amount: Int = 1) {
    val p = session.player
    for (c in p.contracts) {
        if (c.claimed || c.completed || c.kind != kind) continue
        val matches = when (kind) {
            ContractKind.HUNT -> c.targetKey == key || (key == "bandit_archer" && c.targetKey == "bandit")
            ContractKind.FISH -> {
                c.targetKey == key ||
                    c.targetKey == "fish_trout" ||
                    (c.targetKey == "fish_moonbass" && key in setOf(
                        "fish_pike", "fish_snapper", "fish_carp", "fish_moonbass",
                        "fish_reefeel", "fish_cinderloach", "fish_sturgeon", "fish_astralkoi", "fish_abyssray",
                    ))
            }
            ContractKind.CRAFT -> c.targetKey == key
        }
        if (matches) {
            c.progress = min(c.goal, c.progress + amount)
            if (c.progress >= c.goal) {
                c.completed = true
                spawnFloatingText(session, p.x, p.y - 1.45, "Contract Complete: ${c.title}!", "#fbbf24", 1.7)
                setStatus(session, "Guild Contract Ready! Claim \"${c.title}\" in Character -> Quests.")
                sfx.landmark()
            }
        }
    }
}

fun unlockChronicle(session: GameWorldSession, chronicleId: String) {
    val p = session.player
    if (chronicleId !in p.knownChronicles) {
        p.knownChronicles += chronicleId
        val entry = WORLD_CHRONICLE_ENTRIES.firstOrNull { it.id == chronicleId }
        if (entry != null) {
            spawnFloatingText(session, p.x, p.y - 1.4, "Chronicle Recorded", "#c89b3c", 1.4)
        }
    }
}

fun unlockRealmLore(session: GameWorldSession, zoneId: BiomeId) {
    val p = session.player
    if (zoneId !in p.discoveredRealms) {
        p.discoveredRealms += zoneId
    }
}

fun markNpcMet(session: GameWorldSession, npcId: String) {
    val p = session.player
    if (npcId !in p.metNpcs) {
        p.metNpcs += npcId
    }
}

fun addInventoryItem(session: GameWorldSession, item: GameItem) {
    val p = session.player
    val withWeight = if (item.weight == null) item.copy(weight = getItemUnitWeight(item)) else item
    if (withWeight.stackable) {
        val existing = p.inventory.firstOrNull {
            it.templateId == withWeight.templateId && it.isStolen == withWeight.isStolen
        }
        if (existing != null) {
            existing.quantity += withWeight.quantity
        } else {
            p.inventory += withWeight
        }
    } else {
        p.inventory += withWeight
    }
    syncEncumbranceStatus(session)
}

fun consumeInventoryQty(player: PlayerState, templateId: String, qty: Int): Int {
    var remaining = qty
    val iter = player.inventory.iterator()
    while (iter.hasNext() && remaining > 0) {
        val it = iter.next()
        if (it.templateId != templateId) continue
        if (it.quantity <= remaining) {
            remaining -= it.quantity
            iter.remove()
        } else {
            it.quantity -= remaining
            remaining = 0
        }
    }
    return qty - remaining
}

fun getInventoryResourceQty(player: PlayerState, templateId: String): Int =
    player.inventory.filter { it.templateId == templateId }.sumOf { it.quantity }

fun getAvailableResourceQty(player: PlayerState, templateId: String, nearAnvilOrBank: Boolean): Int {
    val inv = getInventoryResourceQty(player, templateId)
    if (!nearAnvilOrBank) return inv
    val bank = player.bankItems.filter { it.templateId == templateId }.sumOf { it.quantity }
    return inv + bank
}

fun consumeCraftingResourceQty(player: PlayerState, templateId: String, qty: Int, allowBank: Boolean): Boolean {
    val avail = getAvailableResourceQty(player, templateId, allowBank)
    if (avail < qty) return false
    var rem = qty
    val invTaken = consumeInventoryQty(player, templateId, rem)
    rem -= invTaken
    if (rem > 0 && allowBank) {
        val iter = player.bankItems.iterator()
        while (iter.hasNext() && rem > 0) {
            val it = iter.next()
            if (it.templateId != templateId) continue
            if (it.quantity <= rem) {
                rem -= it.quantity
                iter.remove()
            } else {
                it.quantity -= rem
                rem = 0
            }
        }
    }
    return rem <= 0
}

fun syncEncumbranceStatus(session: GameWorldSession) {
    val p = session.player
    val weight = getInventoryWeight(p.inventory)
    val maxCarry = getPlayerMaxCarryWeight(p)
    val info = getEncumbranceInfo(weight, maxCarry.toDouble(), p.skills[SkillId.ATHLETICS] ?: 0.0)
    if (info.tier == EncumbranceTier.OVERBURDENED) {
        setStatus(session, "Overloaded (${weight.roundToInt()}/$maxCarry lb)! Drop, smelt, sell, or bank heavy materials.")
    }
}

fun consumeWeaponDurability(session: GameWorldSession) {
    val p = session.player
    val wep = p.equipment[EquipSlot.WEAPON] ?: return
    val curDur = wep.durability ?: return
    if (curDur <= 0) return
    if (Random.nextDouble() < 0.25) {
        wep.durability = max(0, curDur - 1)
        if (wep.durability == 0) {
            setStatus(session, "${wep.name} is Worn (0 durability)! Repair it at a Forge or use a Repair Kit.")
        }
    }
}

fun consumeArmorDurability(session: GameWorldSession) {
    val p = session.player
    val slots = listOf(EquipSlot.CHEST, EquipSlot.HEAD, EquipSlot.LEGS, EquipSlot.ARMS, EquipSlot.OFFHAND)
    val wornSlots = slots.mapNotNull { slot -> p.equipment[slot]?.takeIf { (it.durability ?: 0) > 0 } }
    if (wornSlots.isEmpty()) return
    if (Random.nextDouble() < 0.3) {
        val chosen = wornSlots.random()
        val cur = chosen.durability ?: return
        chosen.durability = max(0, cur - 1)
        if (chosen.durability == 0) {
            setStatus(session, "${chosen.name} is Worn (0 durability) — repair it to restore full armor.")
        }
    }
}

fun applyKillRewardAndReputation(
    session: GameWorldSession,
    alignment: Alignment,
    kindOrRole: String,
    targetName: String,
    isBoss: Boolean,
    x: Double,
    y: Double,
    eliteId: String? = null,
    callbacks: SimulationCallbacks? = null,
) {
    val p = session.player
    val repDelta = getReputationDeltaForKill(alignment, kindOrRole, isBoss)
    if (repDelta != 0) {
        p.reputation += repDelta
        val color = if (repDelta > 0) "#6ee7b7" else "#f87171"
        val sign = if (repDelta > 0) "+" else ""
        spawnFloatingText(session, x, y - 1.35, "$sign$repDelta Rep", color, 1.3)
    }

    val fameGain = getFameGainForKill(alignment, kindOrRole, isBoss)
    if (fameGain > 0) {
        awardFame(session, fameGain, "slaying $targetName")
    }

    if (eliteId != null && eliteId !in p.defeatedElites) {
        p.defeatedElites += eliteId
        val eliteSpec = ELITE_QUARRY_DEFS.firstOrNull { it.id == eliteId }
        if (eliteSpec != null) {
            awardFame(session, eliteSpec.fameReward, "slaying Elite Quarry ${eliteSpec.name}")
            setStatus(session, "Elite Quarry Slain! ${eliteSpec.name} (${eliteSpec.title}) defeated (+${eliteSpec.fameReward} Fame).")
        }
        sfx.skillUp()
    }

    if (alignment == Alignment.GOOD && repDelta < 0) {
        setStatus(session, "You slew $targetName! Reputation fell by ${abs(repDelta)} (${getReputationTitle(p.reputation).label}).")
    } else if (kindOrRole == "BanditChief") {
        setStatus(session, "Chief Vane defeated! Collect his Dwarven Ember-Coal and return to Master Torin.")
    }

    val wepTemplate = p.equipment[EquipSlot.WEAPON]?.visuals?.archetype
    val combatSkill = when {
        isRangedWeaponArchetype(wepTemplate) -> SkillId.ARCHERY
        wepTemplate == ItemArchetype.WARSTAFF || isArcaneFocusItem(p.equipment[EquipSlot.WEAPON]) -> SkillId.MAGERY
        else -> SkillId.SWORDSMANSHIP
    }
    gainSkill(session, combatSkill, if (isBoss) 0.9 else 0.35, null, callbacks)
    gainSkill(session, SkillId.TACTICS, if (isBoss) 0.7 else 0.25, null, callbacks)
}

fun handleEnemyDeath(
    session: GameWorldSession,
    en: Enemy,
    callbacks: SimulationCallbacks? = null,
) {
    val p = session.player
    en.dead = true
    en.hp = 0.0
    en.provoked = false
    en.respawnTimer = if (en.isBoss || en.isElite) 90.0 else 30.0
    if (session.lockedEnemyId == en.id) session.lockedEnemyId = null

    p.kills++
    if (en.kind !in p.encounteredCreatures) {
        p.encounteredCreatures += en.kind
    }

    val align = getEnemyAlignment(en)
    applyKillRewardAndReputation(
        session = session,
        alignment = align,
        kindOrRole = en.kind.wire,
        targetName = en.name,
        isBoss = en.isBoss,
        x = en.x,
        y = en.y,
        eliteId = en.eliteId,
        callbacks = callbacks,
    )

    sfx.creatureSound(en.kind, CreatureAudioEvent.DEATH, calcAudioPan(en.x, p.x))

    for (activeComp in getActiveCompanions(p)) {
        val rawCompXp = if (en.isBoss || en.isElite) 6.5 else max(1.4, getCreatureLevel(en) * 0.45)
        val xpRes = awardActiveCompanionXp(activeComp, rawCompXp)
        if (xpRes.levelsGained > 0) {
            sfx.skillUp()
            spawnFloatingText(session, activeComp.x, activeComp.y - 1.1, "${activeComp.name} Lv.${xpRes.newLevel}!", "#fbbf24", 1.8)
            setStatus(session, "${activeComp.name} reached Level ${xpRes.newLevel} (+${xpRes.hpGain.roundToInt()} HP, +${xpRes.dmgGain.roundToInt()} DMG)!")
        } else if (xpRes.bondRankUp) {
            sfx.skillUp()
            spawnFloatingText(session, activeComp.x, activeComp.y - 1.35, "${activeComp.name} Bond Rk ${activeComp.bondRank}!", "#fbbf24", 1.7)
            setStatus(session, "${activeComp.name}'s Bond rose to Rank ${activeComp.bondRank}/5!")
        }
    }

    advanceBountyProgress(session, ContractKind.HUNT, en.kind.wire, 1)

    val (minGold, maxGold) = en.goldDrop
    val baseGoldAmt = minGold + Random.nextInt(max(1, maxGold - minGold + 1))
    val goldAmt = (baseGoldAmt * p.difficulty.goldBonusMult).roundToInt()
    val dropItems = mutableListOf<GameItem>()
    if (en.lootTable.isNotEmpty()) {
        val count = if (en.isBoss || en.isElite) 2 else 1
        repeat(count) {
            val tpl = en.lootTable.random()
            val mapped = if (tpl == "raw_hide") "cured_hide" else if (tpl == "venison") "roasted_venison" else tpl
            if (mapped == "tax_ledger") {
                val ledgerQuest = session.quests.firstOrNull { it.id == "mayors_ledger" }
                if (ledgerQuest != null && ledgerQuest.stage >= 1 && ledgerQuest.stage < 99) {
                    dropItems += createItemFromTemplate("tax_ledger", 1)
                }
            } else if (mapped == "dwarven_coal") {
                dropItems += createItemFromTemplate("dwarven_coal", 1)
            } else {
                dropItems += createItemFromTemplate(mapped, 1)
            }
        }
    }

    val bonusDrop = getBonusMonsterReagentDrop(en.kind, en.isBoss)
    if (bonusDrop != null && Random.nextDouble() < bonusDrop.chance) {
        dropItems += createItemFromTemplate(bonusDrop.templateId, 1)
    }

    // Survival field dressing bonus on beasts
    val survSkill = p.skills[SkillId.SURVIVAL] ?: 0.0
    val isBeast = en.kind in setOf(
        EnemyKind.WOLF, EnemyKind.BOAR, EnemyKind.STAG, EnemyKind.FOX,
        EnemyKind.HARE, EnemyKind.RAM, EnemyKind.ASH_WYVERN, EnemyKind.TIDE_DRAKE,
    )
    if (isBeast) {
        if (Random.nextDouble() < 0.45 + survSkill * 0.004) {
            dropItems += createItemFromTemplate("cured_hide", 1)
        }
        if (Random.nextDouble() < 0.50 + survSkill * 0.004) {
            dropItems += createItemFromTemplate("roasted_venison", 1)
        }
        gainSkill(session, SkillId.SURVIVAL, 0.25, null, callbacks)
    }

    if ((en.isBoss || en.isElite || en.kind == EnemyKind.GOLEM || en.kind == EnemyKind.LICH_LORD) && Random.nextDouble() < (if (en.isBoss || en.isElite) 0.72 else 0.24)) {
        dropItems += createUnidentifiedRelic(if (en.isBoss || en.isElite) 3 else 2, en.zoneId)
    }

    val mapChance = if (en.isBoss || en.isElite) 0.42 else 0.06
    if (Random.nextDouble() < mapChance) {
        val dropTpl = if (en.isBoss || en.isElite) {
            when (Random.nextInt(4)) {
                0 -> "dungeon_vault_chart"
                1 -> "expedition_chain_ledger"
                2 -> "riddle_treasure_scroll"
                else -> "treasure_map"
            }
        } else {
            if (Random.nextDouble() < 0.35) "riddle_treasure_scroll" else "treasure_map"
        }
        dropItems += createItemFromTemplate(dropTpl, 1)
    }

    // Lost Spell Scroll drop from bosses, elites & mystic enemies
    val scrollChance = when {
        en.isBoss || en.isElite -> 0.58
        en.kind in setOf(EnemyKind.LICH_LORD, EnemyKind.GOLEM, EnemyKind.ASH_WYVERN, EnemyKind.TIDE_DRAKE, EnemyKind.GLOOM_STALKER) -> 0.14
        else -> 0.025
    }
    val scrollTier = if (en.isBoss || en.isElite) 3 else 2
    rollLostSpellScrollDrop(en.zoneId, scrollTier, p.knownSpells, scrollChance)?.let { scroll ->
        dropItems += scroll
    }

    if (en.kind == EnemyKind.LICH_LORD) {
        val ledgerQuest = session.quests.firstOrNull { it.id == "mayors_ledger" }
        if (ledgerQuest != null && ledgerQuest.stage == 1 && dropItems.none { it.templateId == "tax_ledger" }) {
            dropItems += createItemFromTemplate("tax_ledger", 1)
            ledgerQuest.stage = 2
            setStatus(session, "Malakor fell! Recovered the Sealed Tax Ledger — return to Mayor Aldric or speak to Mira.")
        }
        val saga = session.quests.firstOrNull { it.id == "main_accord_saga" }
        if (saga != null && saga.stage == 8) {
            if (p.inventory.none { it.templateId == "shattered_pale_crown" } && dropItems.none { it.templateId == "shattered_pale_crown" }) {
                addInventoryItem(session, createItemFromTemplate("shattered_pale_crown", 1))
            }
            saga.stage = 9
            sfx.skillUp()
            spawnFloatingText(session, en.x, en.y - 1.5, "Shattered Pale Crown!", "#fde047", 2.2)
            setStatus(session, "Malakor vanquished! Claimed the Shattered Pale Crown — return to Valenford Town Hall for the final Accord!")
        }
    }

    // Expanded Quest Kill Progression & Relic Drops
    val wolfBane = session.quests.firstOrNull { it.id == "timberwatch_wolf_bane" }
    if (wolfBane != null && wolfBane.stage == 1 && en.zoneId == BiomeId.WOODS) {
        if (en.eliteId == "elite_fenris_alpha") {
            wolfBane.subProgress = wolfBane.subGoal
            spawnFloatingText(session, en.x, en.y - 1.4, "Wolf Pack Broken!", "#fbbf24", 1.8)
            setStatus(session, "Fenris the Pale Alpha slain! Return to Ranger Kaelen at Timberwatch.")
        } else if (en.kind == EnemyKind.WOLF || en.kind == EnemyKind.THORN_SPRITE) {
            if (wolfBane.subProgress < wolfBane.subGoal) {
                wolfBane.subProgress += 1
                spawnFloatingText(session, en.x, en.y - 1.3, "Pack Culled ${wolfBane.subProgress}/${wolfBane.subGoal}", "#fbbf24", 1.4)
                if (wolfBane.subProgress >= wolfBane.subGoal) {
                    setStatus(session, "Northern wolf pack culled (${wolfBane.subGoal}/${wolfBane.subGoal})! Report back to Ranger Kaelen.")
                }
            }
        }
    }

    val mithrilClaim = session.quests.firstOrNull { it.id == "durns_mithril_claim" }
    if (mithrilClaim != null && mithrilClaim.stage == 1 && en.zoneId == BiomeId.IRONCRAG) {
        if (en.eliteId == "elite_grimjaw_golem") {
            mithrilClaim.subProgress = mithrilClaim.subGoal
            spawnFloatingText(session, en.x, en.y - 1.4, "Mithril Shaft Cleared!", "#38bdf8", 1.8)
            setStatus(session, "Grimjaw shattered! The mithril shaft is safe — return to Prospector Durn.")
        } else if (en.kind == EnemyKind.GOLEM || en.kind == EnemyKind.BANDIT) {
            if (mithrilClaim.subProgress < mithrilClaim.subGoal) {
                mithrilClaim.subProgress += 1
                spawnFloatingText(session, en.x, en.y - 1.3, "Ironcrag Cleared ${mithrilClaim.subProgress}/${mithrilClaim.subGoal}", "#38bdf8", 1.4)
                if (mithrilClaim.subProgress >= mithrilClaim.subGoal) {
                    setStatus(session, "Cleared ${mithrilClaim.subGoal} Ironcrag threats! Return to Prospector Durn.")
                }
            }
        }
    }

    val westfieldQ = session.quests.firstOrNull { it.id == "westfield_wolf_scare" }
    if (westfieldQ != null && westfieldQ.stage == 1 && en.zoneId == BiomeId.VALENFORD &&
        (en.kind == EnemyKind.FOX || en.kind == EnemyKind.WOLF || en.kind == EnemyKind.BOAR)
    ) {
        if (westfieldQ.subProgress < westfieldQ.subGoal) {
            westfieldQ.subProgress += 1
            spawnFloatingText(session, en.x, en.y - 1.3, "Westfield Fold ${westfieldQ.subProgress}/${westfieldQ.subGoal}", "#fbbf24", 1.4)
            if (westfieldQ.subProgress >= westfieldQ.subGoal) {
                setStatus(session, "Westfield pasture cleared (${westfieldQ.subGoal}/${westfieldQ.subGoal})! Return to Old Shepherd Tomas.")
            }
        }
    }

    val tideNetsQ = session.quests.firstOrNull { it.id == "driftwood_tide_nets" }
    if (tideNetsQ != null && tideNetsQ.stage == 1 && en.zoneId == BiomeId.COAST &&
        (en.kind == EnemyKind.CRAB || en.kind == EnemyKind.TIDE_DRAKE)
    ) {
        if (tideNetsQ.subProgress < tideNetsQ.subGoal) {
            tideNetsQ.subProgress += 1
            spawnFloatingText(session, en.x, en.y - 1.3, "Tide Pests ${tideNetsQ.subProgress}/${tideNetsQ.subGoal}", "#38bdf8", 1.4)
            if (tideNetsQ.subProgress >= tideNetsQ.subGoal) {
                setStatus(session, "Coastline pests cleared (${tideNetsQ.subGoal}/${tideNetsQ.subGoal})! Return to Fisherwoman Maris.")
            }
        }
    }

    val salamanderQ = session.quests.firstOrNull { it.id == "caldera_salamander_watch" }
    if (salamanderQ != null && salamanderQ.stage == 1 && en.zoneId == BiomeId.CALDERA &&
        (en.kind == EnemyKind.EMBER_SALAMANDER || en.kind == EnemyKind.ASH_WYVERN)
    ) {
        if (salamanderQ.subProgress < salamanderQ.subGoal) {
            salamanderQ.subProgress += 1
            spawnFloatingText(session, en.x, en.y - 1.3, "Rim Patrol ${salamanderQ.subProgress}/${salamanderQ.subGoal}", "#fb923c", 1.4)
            if (salamanderQ.subProgress >= salamanderQ.subGoal) {
                setStatus(session, "Caldera threat thinned (${salamanderQ.subGoal}/${salamanderQ.subGoal})! Report to Ash-Scout Veylan.")
            }
        }
    }

    val ruinsLanternQ = session.quests.firstOrNull { it.id == "ruins_signal_lanterns" }
    if (ruinsLanternQ != null && ruinsLanternQ.stage == 1 && en.zoneId == BiomeId.RUINS &&
        (en.kind == EnemyKind.SKELETON || en.kind == EnemyKind.GLOOM_STALKER)
    ) {
        if (ruinsLanternQ.subProgress < ruinsLanternQ.subGoal) {
            ruinsLanternQ.subProgress += 1
            spawnFloatingText(session, en.x, en.y - 1.3, "North Watch ${ruinsLanternQ.subProgress}/${ruinsLanternQ.subGoal}", "#c084fc", 1.4)
            if (ruinsLanternQ.subProgress >= ruinsLanternQ.subGoal) {
                setStatus(session, "North Ruins undead thinned (${ruinsLanternQ.subGoal}/${ruinsLanternQ.subGoal})! Bring 2x Spectral Ectoplasm to Scout Pell.")
            }
        }
    }

    val saga = session.quests.firstOrNull { it.id == "main_accord_saga" }
    if (saga != null) {
        if (saga.stage == 2 && (en.isBoss || en.isElite) && (en.zoneId == BiomeId.WOODS || en.interiorId == "interior_woods_warren")) {
            if (p.inventory.none { it.templateId == "sylvan_accord_seal" }) {
                addInventoryItem(session, createItemFromTemplate("sylvan_accord_seal", 1))
                spawnFloatingText(session, en.x, en.y - 1.4, "Sylvan Accord Seal!", "#4ade80", 2.0)
                setStatus(session, "Recovered the Sylvan Accord Seal! Return to Captain Lyra at the North Gate.")
            }
        } else if (saga.stage == 3 && en.zoneId == BiomeId.COAST && (en.isBoss || en.isElite || en.kind == EnemyKind.BANDIT || en.kind == EnemyKind.TIDE_DRAKE)) {
            if (p.inventory.none { it.templateId == "tidecaller_nav_seal" }) {
                addInventoryItem(session, createItemFromTemplate("tidecaller_nav_seal", 1))
                spawnFloatingText(session, en.x, en.y - 1.4, "Tidecaller Seal!", "#38bdf8", 2.0)
                setStatus(session, "Recovered the Tidecaller Navigation Seal! Bring it to Harbor Master Orin.")
            }
        } else if (saga.stage == 4 && en.zoneId == BiomeId.IRONCRAG && (en.eliteId == "elite_grimjaw_golem" || en.isBoss || en.isElite)) {
            if (p.inventory.none { it.templateId == "highland_stone_heart" }) {
                addInventoryItem(session, createItemFromTemplate("highland_stone_heart", 1))
                spawnFloatingText(session, en.x, en.y - 1.4, "Highland Stone-Heart!", "#fb923c", 2.0)
                setStatus(session, "Claimed the Highland Stone-Heart! Bring it to Master Torin at Valenford Smithy.")
            }
        }
    }

    val smugglerQ = session.quests.firstOrNull { it.id == "smugglers_beacon" }
    if (smugglerQ != null && smugglerQ.stage == 1 && en.zoneId == BiomeId.COAST &&
        (en.kind == EnemyKind.BANDIT || en.kind == EnemyKind.TIDE_DRAKE || en.isBoss)
    ) {
        if (p.inventory.none { it.templateId == "smuggler_cipher" }) {
            addInventoryItem(session, createItemFromTemplate("smuggler_cipher", 1))
        }
        smugglerQ.stage = 2
        spawnFloatingText(session, en.x, en.y - 1.4, "Smuggler Cipher Found!", "#38bdf8", 1.8)
        setStatus(session, "Captured the Smuggler Beacon Cipher! Return to Harbor Master Orin at Saltreach.")
    }

    val veyraQ = session.quests.firstOrNull { it.id == "veyras_sealed_tomes" }
    if (veyraQ != null && veyraQ.stage == 1 && en.zoneId == BiomeId.RUINS &&
        (en.eliteId == "elite_vaelor_knight" || en.isBoss || en.kind == EnemyKind.LICH_LORD || (en.kind == EnemyKind.SKELETON && Random.nextDouble() < 0.45))
    ) {
        if (p.inventory.none { it.templateId == "malakor_journal" }) {
            addInventoryItem(session, createItemFromTemplate("malakor_journal", 1))
        }
        veyraQ.stage = 2
        spawnFloatingText(session, en.x, en.y - 1.4, "Malakor's Journal!", "#c084fc", 1.8)
        setStatus(session, "Recovered Malakor's Shattered Journal! Bring it to Archivist Veyra in the Haunted Ruins.")
    }

    rollBossTrophyDrop(en)?.let { trophy ->
        dropItems += trophy
        spawnFloatingText(session, en.x, en.y - 1.65, "★ Trophy: ${trophy.name}!", "#fbbf24", 2.0)
    }

    session.groundLoot += GroundLoot(
        id = "loot_${System.nanoTime()}",
        x = en.x,
        y = en.y,
        gold = goldAmt,
        items = dropItems,
        ttl = 120.0,
        pickupCooldown = 0.25,
        zoneId = en.zoneId,
        interiorId = en.interiorId,
    )
    onDungeonBossDefeated(session, en)
    if (en.isBoss && en.mythicTier == 0) {
        val canonicalBossId = when {
            en.id in RIFT_BOSS_PRESET_IDS -> en.id
            en.kind == EnemyKind.LICH_LORD && en.interiorId == null -> "boss_malakor"
            else -> null
        }
        if (canonicalBossId != null && canonicalBossId !in p.defeatedBosses) {
            p.defeatedBosses += canonicalBossId
            spawnFloatingText(session, en.x, en.y - 1.85, "Astral Rift Echo Unlocked!", "#c084fc", 2.1)
            setStatus(session, "${en.name} vanquished! Its Mythic Echo is now unlocked at Valenford's Astral Rift Obelisk.")
        }
    }
    onTreasureGuardianSlain(session, en, callbacks)
    handleRoadsideEnemyDefeated(session, en.id, callbacks)
    onRiftBossDefeated(session, en, callbacks)
    onArenaEnemyDefeated(session, en.id, callbacks)
    onAwakenedEliteDefeated(session, en, callbacks)
    triggerOnKillSetProcs(session, en, callbacks)
    if ((en.isBoss || en.isElite) && Random.nextDouble() < 0.24) {
        tryUnlockRareBlueprint(session, en.name)
    }
    spawnParticles(session, en.x, en.y, "#f59e0b", 10, 2.4)
}

fun handleNpcDeath(
    session: GameWorldSession,
    npc: NPC,
    callbacks: SimulationCallbacks? = null,
) {
    val p = session.player
    npc.dead = true
    npc.hp = 0.0
    npc.provoked = false
    npc.respawnTimer = 65.0

    val align = getNpcAlignment(npc)
    applyKillRewardAndReputation(
        session = session,
        alignment = align,
        kindOrRole = npc.role.wire,
        targetName = npc.name,
        isBoss = npc.role == NpcRole.BANDIT_CHIEF,
        x = npc.x,
        y = npc.y,
        callbacks = callbacks,
    )
    sfx.humanVoice(sfx.getNpcVoiceProfile(npc.role.wire), VoiceEmotion.WARN, sfx.getNpcPitchBias(npc.id), calcAudioPan(npc.x, p.x))

    val (minGold, maxGold) = npc.goldDrop ?: (12 to 28)
    val baseGoldAmt = minGold + Random.nextInt(max(1, maxGold - minGold + 1))
    val goldAmt = (baseGoldAmt * p.difficulty.goldBonusMult).roundToInt()
    val dropItems = mutableListOf<GameItem>()
    val table = npc.lootTable ?: emptyList()
    if (table.isNotEmpty()) {
        for (tpl in table.take(2)) {
            if (tpl == "tax_ledger") {
                val ledgerQuest = session.quests.firstOrNull { it.id == "mayors_ledger" }
                if (ledgerQuest != null && ledgerQuest.stage in 1 until 99) {
                    dropItems += createItemFromTemplate("tax_ledger", 1)
                }
            } else {
                dropItems += createItemFromTemplate(tpl, 1)
            }
        }
    }
    if (npc.role == NpcRole.BANDIT_CHIEF) {
        if (dropItems.none { it.templateId == "dwarven_coal" }) {
            dropItems += createItemFromTemplate("dwarven_coal", 1)
        }
        val anvilQuest = session.quests.firstOrNull { it.id == "fractured_anvil" }
        if (anvilQuest != null && anvilQuest.stage == 1) {
            anvilQuest.stage = 2
            anvilQuest.branch = "combat_recovered"
        }
    }

    session.groundLoot += GroundLoot(
        id = "loot_npc_${System.nanoTime()}",
        x = npc.x,
        y = npc.y,
        gold = goldAmt,
        items = dropItems,
        ttl = 120.0,
        pickupCooldown = 0.25,
        zoneId = npc.zoneId,
        interiorId = npc.interiorId,
    )
    spawnParticles(session, npc.x, npc.y, "#ef4444", 10, 2.2)
}

fun triggerPlayerDeath(
    session: GameWorldSession,
    cause: String,
    callbacks: SimulationCallbacks? = null,
) {
    val p = session.player
    if (p.isDead) return

    if (session.activeRiftTrial != null) {
        evacuateOrLeaveRiftTrial(session, defeated = true)
        return
    }
    if (session.activeArenaSession != null) {
        evacuateOrForfeitArena(session, defeated = true)
        return
    }

    p.isDead = true
    p.hp = 0.0
    p.blocking = false
    p.actionKind = null
    p.targetX = null
    p.targetY = null
    session.isHoldingAttack = false
    session.autoGatherTargetNodeId = null
    session.fishingPhase = "idle"
    session.lockedEnemyId = null

    if (!p.difficulty.keepInventoryOnDeath) {
        val droppedItems = p.inventory.toList()
        val droppedGold = p.gold
        p.inventory.clear()
        p.gold = 0

        if (droppedGold > 0 || droppedItems.isNotEmpty()) {
            session.corpses += PlayerCorpse(
                id = "corpse_${System.currentTimeMillis()}",
                x = p.x,
                y = p.y,
                name = "${p.appearance.name}'s Remains",
                gold = droppedGold,
                items = droppedItems,
                zoneId = session.currentZone,
                interiorId = session.currentInterior,
            )
        }
    }

    sfx.setSpiritMode(true)
    sfx.death()
    val deathNote = if (p.difficulty.keepInventoryOnDeath) {
        "Slain by $cause! (Story Mode: Pack & gold preserved.) Walk as a Spirit to Valenford, any Healer, or a Waystone Shrine to resurrect."
    } else {
        "Slain by $cause! You now walk as a Spirit. Return to Valenford, any Healer, or a Waystone Shrine to resurrect."
    }
    setStatus(session, deathNote)
    callbacks?.onPlayerDied(cause)
}

fun resurrectPlayer(session: GameWorldSession, sourceLabel: String) {
    val p = session.player
    if (!p.isDead) return
    p.isDead = false
    p.hp = p.maxHp
    p.mp = p.maxMp
    p.stamina = p.maxStamina
    p.hunger = max(p.hunger, 65.0)
    p.hydration = max(p.hydration, 65.0)
    p.rest = max(p.rest, 75.0)
    p.invulnTimer = 2.0

    getActiveCompanions(p).forEachIndexed { idx, activeComp ->
        activeComp.hp = activeComp.maxHp
        activeComp.x = p.x + if (idx == 0) 1.0 else -1.0
        activeComp.y = p.y + 1.0
    }

    sfx.setSpiritMode(false)
    sfx.resurrect()
    spawnParticles(session, p.x, p.y, "#34d399", 18, 2.8)
    spawnFloatingText(session, p.x, p.y - 1.3, "Resurrected!", "#34d399", 1.8)
    setStatus(session, "$sourceLabel restored you to mortal flesh! Reclaim your corpse marker to recover dropped items.")
}

fun lootCorpse(session: GameWorldSession, corpse: PlayerCorpse) {
    val p = session.player
    if (p.isDead) {
        setStatus(session, "You must resurrect before looting your remains.")
        return
    }
    p.gold += corpse.gold
    for (it in corpse.items) {
        addInventoryItem(session, it)
    }
    session.corpses.removeAll { it.id == corpse.id }
    sfx.chest()
    spawnFloatingText(session, p.x, p.y - 1.2, "Recovered ${corpse.gold}g & ${corpse.items.size} items!", "#fbbf24", 1.6)
    setStatus(session, "Reclaimed your belongings (${corpse.gold}g and ${corpse.items.size} items) from your remains!")
}

fun interactWithNpc(
    session: GameWorldSession,
    npc: NPC,
    callbacks: SimulationCallbacks? = null,
) {
    val p = session.player
    if (p.isDead) {
        if (npc.role == NpcRole.HEALER) {
            resurrectPlayer(session, npc.name)
            return
        }
        setStatus(session, "${npc.name} shudders as your spirit approaches — seek a Healer, Waystone, or Valenford to resurrect.")
        return
    }

    markNpcMet(session, npc.id)
    val voice = sfx.getNpcVoiceProfile(npc.role.wire)
    val emotion = when {
        npc.role == NpcRole.BANDIT_CHIEF -> VoiceEmotion.GRUFF
        npc.role == NpcRole.HEALER -> VoiceEmotion.MYSTIC
        else -> VoiceEmotion.GREET
    }
    sfx.humanVoice(voice, emotion, sfx.getNpcPitchBias(npc.id), calcAudioPan(npc.x, p.x))

    if (npc.role == NpcRole.HEALER) {
        p.hp = p.maxHp
        p.mp = p.maxMp
        p.stamina = p.maxStamina
        p.hunger = max(p.hunger, 75.0)
        p.hydration = max(p.hydration, 75.0)
        p.rest = max(p.rest, 80.0)
        sfx.heal()
        spawnParticles(session, p.x, p.y, "#34d399", 10, 2.0)
        spawnFloatingText(session, p.x, p.y - 1.2, "Healed & Restored!", "#34d399", 1.3)
        setStatus(session, "${npc.name} tends your wounds and restores Health, Mana, Stamina & Survival!")
    }

    if (npc.questId != null) {
        callbacks?.onOpenDialogue(npc)
        return
    }
    if (npc.opensForge) {
        callbacks?.onOpenForge()
        return
    }
    if (npc.opensMarket != null && npc.id != "npc_mira" && !npc.id.startsWith("traveler_")) {
        callbacks?.onOpenMarket(npc)
        return
    }
    callbacks?.onOpenDialogue(npc)
}

fun harvestNode(
    session: GameWorldSession,
    node: WorldNode,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    val p = session.player
    if (node.respawnTimer > 0.0 || isDecorativeNodeKind(node.kind)) return false

    if (node.kind == NodeKind.WAYSTONE) {
        if (node.id !in p.attunedWaystones) {
            p.attunedWaystones += node.id
            sfx.landmark()
            spawnFloatingText(session, node.x, node.y - 1.3, "Waystone Attuned!", "#38bdf8", 1.7)
            awardFame(session, 10, "attuning ${node.name}")
        }
        if (p.isDead) {
            resurrectPlayer(session, node.name)
            return true
        }
        p.hp = min(p.maxHp, p.hp + 25.0)
        p.mp = min(p.maxMp, p.mp + 25.0)
        p.stamina = min(p.maxStamina, p.stamina + 30.0)
        sfx.heal()
        spawnParticles(session, node.x, node.y, "#38bdf8", 10, 2.2)

        // Check Hidden Shrine / Waystone Spell Mystery for this biome
        val shrineSpell = SHRINE_WAYSTONE_SPELL_UNLOCKS.firstOrNull { it.biome == node.biome }
        if (shrineSpell != null && shrineSpell.spellId !in p.knownSpells) {
            val mag = p.skills[SkillId.MAGERY] ?: 0.0
            val spDef = SPELL_MAP[shrineSpell.spellId]
            if (spDef != null && mag >= shrineSpell.minMagery && p.fame >= shrineSpell.minFame) {
                p.knownSpells += spDef.id
                ensureQuickSpellSlotsValid(p)
                val emptyIdx = p.quickSpellSlots.indexOfFirst { it == null }
                if (emptyIdx >= 0) p.quickSpellSlots[emptyIdx] = spDef.id
                if (spDef.id !in p.hintedSpells) p.hintedSpells += spDef.id
                gainSkill(session, SkillId.MAGERY, 1.4, spDef.minMagery, callbacks)
                awardFame(session, 18, "awakening ${spDef.name}")
                sfx.skillUp()
                spawnParticles(session, node.x, node.y, spDef.color, 20, 3.2)
                spawnFloatingText(session, node.x, node.y - 1.5, "Awakened: ${spDef.name}!", spDef.color, 2.2)
                setStatus(session, "${shrineSpell.flavorText} (${spDef.name} added to Grimoire!)")
                return true
            } else if (spDef != null) {
                if (spDef.id !in p.hintedSpells) p.hintedSpells += spDef.id
                val fameReq = if (shrineSpell.minFame > 0) " & Fame ${shrineSpell.minFame}+" else ""
                setStatus(session, "${node.name} hums with a veiled spell mystery (requires Magery ${shrineSpell.minMagery.toInt()}+$fameReq). Clue recorded in Grimoire.")
                return true
            }
        }
        setStatus(session, "${node.name} pulses with Aether (+HP/MP/Stam). Open World Atlas to fast-travel between attuned shrines.")
        return true
    }

    if (p.isDead) {
        setStatus(session, "Spirits cannot harvest or pry chests — resurrect at a Waystone, Healer, or Valenford first.")
        return false
    }

    if (interactWithDungeonNode(session, node, callbacks)) {
        return true
    }

    if (node.kind == NodeKind.ANVIL_FORGE || node.kind == NodeKind.CAMPFIRE) {
        callbacks?.onOpenForge()
        return true
    }

    if (node.kind == NodeKind.BANK_CHEST) {
        callbacks?.onOpenBank()
        return true
    }

    if (node.kind == NodeKind.BOUNTY_BOARD) {
        callbacks?.onOpenBountyBoard()
        return true
    }

    if (node.kind == NodeKind.DICE_TABLE) {
        startTavernDiceSession(session, node.name)
        sfx.click()
        callbacks?.onOpenTavernDice()
        return true
    }

    if (node.kind == NodeKind.FESTIVAL_SHRINE) {
        interactFestivalShrine(session, node, callbacks)
        return true
    }

    if (node.kind == NodeKind.RIFT_OBELISK) {
        sfx.cast()
        callbacks?.onOpenRiftTrial()
        return true
    }

    if (node.kind == NodeKind.ARENA_TOTEM) {
        val gareth = session.getActiveNpcs().firstOrNull { it.role == NpcRole.ARENA_MASTER }
            ?: session.world[BiomeId.VALENFORD]?.npcs?.firstOrNull { it.role == NpcRole.ARENA_MASTER }
        if (gareth != null) {
            interactWithNpc(session, gareth, callbacks)
        } else {
            setStatus(session, "Speak with Arena Master Gareth beside the Proving Grounds gate to enter a bout.")
        }
        return true
    }

    if (node.kind == NodeKind.HOMESTEAD_DEED_SIGN || node.kind == NodeKind.HOMESTEAD_TROPHY_RACK) {
        sfx.click()
        callbacks?.onOpenHomesteadBuilder()
        return true
    }

    if (node.kind == NodeKind.CARAVAN_WAGON) {
        val ev = session.activeRoadsideEvent
        if (ev != null && ev.kind == RoadsideEventKind.CARAVAN_ESCORT) {
            val remaining = ev.raiderIds.count { eid -> session.getActiveEnemies().any { it.id == eid && !it.dead } }
            if (remaining > 0) {
                setStatus(session, "Merchant Caravan under ambush! Defeat $remaining remaining raider(s) nearby to claim the escort reward.")
            } else {
                setStatus(session, "Caravan secured! Safe passage confirmed.")
            }
        } else {
            setStatus(session, "${node.name} rests along the frontier road.")
        }
        return true
    }

    if (node.kind == NodeKind.MARKET_STALL) {
        callbacks?.onOpenMarket(
            NPC(
                id = "npc_stall_${node.id}",
                name = node.name,
                role = NpcRole.MERCHANT,
                x = node.x,
                y = node.y,
                shirtColor = "#7c5838",
                hairColor = "#2d1d12",
                skinColor = "#dfb08c",
                opensMarket = MarketKind.SMITH_SUPPLY,
                zoneId = node.biome,
            ),
        )
        return true
    }

    if (node.kind == NodeKind.LANTERN) {
        p.rest = min(100.0, p.rest + 18.0)
        p.stamina = min(p.maxStamina, p.stamina + 20.0)
        sfx.heal()
        spawnFloatingText(session, p.x, p.y - 1.1, "Hearth Warmth (+Rest)", "#fb923c", 1.2)
        setStatus(session, "Warmed by ${node.name} (+Rest & Stamina). Open Forge near an anvil or campfire to smelt & cook.")
        return true
    }

    if (node.kind == NodeKind.COOKING_HEARTH) {
        p.rest = min(100.0, p.rest + 14.0)
        sfx.heal()
        spawnParticles(session, node.x, node.y, "#fb923c", 8, 1.8)
        setStatus(session, "Cooking at ${node.name} (+15% Cooking & Camp XP).")
        callbacks?.onOpenHouseStation(HouseStationKind.COOKING_HEARTH)
        return true
    }

    if (node.kind == NodeKind.ALCHEMY_TABLE) {
        sfx.alchemy()
        spawnParticles(session, node.x, node.y, "#a855f7", 8, 1.8)
        setStatus(session, "Brewing at ${node.name} (+15% Alchemy XP & 20% Reagent Save).")
        callbacks?.onOpenHouseStation(HouseStationKind.ALCHEMY_TABLE)
        return true
    }

    if (node.kind == NodeKind.CRAFTING_BENCH) {
        sfx.forge()
        spawnParticles(session, node.x, node.y, "#f59e0b", 8, 1.8)
        setStatus(session, "Working at ${node.name} (+15% Tailoring, Woodcraft & Tinkering XP).")
        callbacks?.onOpenHouseStation(HouseStationKind.CRAFTING_BENCH)
        return true
    }

    if (node.kind == NodeKind.WATER_BASIN) {
        p.hydration = 100.0
        p.stamina = min(p.maxStamina, p.stamina + 16.0)
        var extra = ""
        if (p.inventory.none { it.templateId == "spring_waterskin" }) {
            addInventoryItem(session, createItemFromTemplate("spring_waterskin", 1))
            extra = " + Refilled Spring Waterskin!"
        }
        sfx.splash()
        spawnParticles(session, node.x, node.y, "#38bdf8", 12, 2.2)
        spawnFloatingText(session, p.x, p.y - 1.15, "Refreshed! Water 100%", "#38bdf8", 1.45)
        setStatus(session, "Drank clean water from ${node.name} (Hydration 100%, +16 Stamina)$extra.")
        return true
    }

    if (node.kind == NodeKind.BOOKSHELF || node.kind == NodeKind.LORE_LECTERN) {
        val bookId = node.loreBookId ?: "book_valenford_founding"
        sfx.click()
        handleReadLoreBook(session, bookId, callbacks)
        callbacks?.onOpenLoreBook(bookId)
        return true
    }

    if (node.kind == NodeKind.SUPPLY_CHEST) {
        session.openedChests += node.id
        node.hp = 0.0
        node.respawnTimer = 999999.0
        session.getZone().nodes.removeAll { it.id == node.id }
        session.rebuildBlockedNodeGridsForZone(session.currentZone)
        session.rebuildPartition(session.currentZone)

        val bundle: List<Pair<String, Int>> = when {
            node.id.contains("minor_val_mill") -> listOf("hearth_bread" to 3, "spiced_cider" to 1, "copper_ingot" to 1)
            node.id.contains("minor_val_shepherd") -> listOf("taming_treat" to 2, "roasted_venison" to 2, "bandage" to 2)
            node.id.contains("minor_val_leanto") -> listOf("lantern_oil" to 1, "repair_kit" to 1, "trail_rations" to 2)
            node.id.contains("minor_woods_trapper") -> listOf("cured_hide" to 3, "silken_snare" to 1, "lockpick" to 2)
            node.id.contains("minor_coast_fisher") -> listOf("bait_grub" to 4, "lure_copper" to 1, "spiced_cider" to 1)
            node.id.contains("minor_iron_assay") -> listOf("iron_ore" to 3, "coal" to 2, "repair_kit" to 1)
            node.id.contains("minor_cal_scout") -> listOf("oil_frost" to 1, "spring_waterskin" to 2, "healing_potion" to 1)
            node.id.contains("minor_ruins_watch") -> listOf("arrow_silver" to 10, "oil_silver" to 1, "bandage" to 2)
            node.id.contains("smithy") -> listOf("iron_ore" to 3, "coal" to 3, "repair_kit" to 1)
            node.id.contains("townhall") -> listOf("hearth_bread" to 2, "spring_waterskin" to 1, "lockpick" to 2)
            node.id.contains("sanctuary") -> listOf("bandage" to 3, "healing_potion" to 2, "arcane_herb" to 2)
            node.id.contains("apothecary") -> listOf("arcane_herb" to 3, "mana_potion" to 2, "blank_runestone" to 1)
            node.id.contains("tavern") -> listOf("hearth_bread" to 2, "spiced_cider" to 2, "wild_berries" to 3)
            node.id.contains("tannery") -> listOf("cured_hide" to 3, "silken_snare" to 1, "taming_treat" to 2)
            node.id.contains("angler") -> listOf("bait_grub" to 4, "lure_copper" to 1, "hearth_bread" to 1)
            node.id.contains("woods_tower") -> listOf("arrow_venom" to 10, "yew_timber" to 3, "hearth_bread" to 2)
            node.id.contains("harbor") -> listOf("lure_copper" to 2, "oil_frost" to 1, "spring_waterskin" to 2)
            node.id.contains("iron_tower") -> listOf("iron_ingot" to 3, "repair_kit" to 2, "arrow_fire" to 10)
            node.id.contains("caldera") -> listOf("oil_frost" to 2, "arrow_frost" to 10, "mithril_ore" to 2)
            node.id.contains("ruins_scriptorium") -> listOf("oil_silver" to 2, "arrow_silver" to 12, "mana_potion" to 2)
            else -> listOf("hearth_bread" to 2, "bandage" to 2)
        }
        val names = mutableListOf<String>()
        for ((tid, qty) in bundle) {
            val item = createItemFromTemplate(tid, qty)
            addInventoryItem(session, item)
            names += "${qty}x ${item.name}"
        }
        sfx.chest()
        spawnParticles(session, node.x, node.y, "#f59e0b", 12, 2.2)
        spawnFloatingText(session, node.x, node.y - 1.15, "Gathered Supplies!", "#fde68a", 1.55)
        setStatus(session, "Took supplies from ${node.name}: ${names.joinToString(", ")}.")
        return true
    }

    if (node.kind == NodeKind.SHRINE) {
        if (node.id == "node_shrine_woods") {
            val groveMystery = SHRINE_WAYSTONE_SPELL_UNLOCKS.firstOrNull { it.biome == node.biome }
            if (groveMystery != null && groveMystery.spellId !in p.knownSpells) {
                val spDef = SPELL_MAP[groveMystery.spellId]
                val mag = p.skills[SkillId.MAGERY] ?: 0.0
                if (spDef != null && mag >= groveMystery.minMagery && p.fame >= groveMystery.minFame) {
                    p.knownSpells += spDef.id
                    ensureQuickSpellSlotsValid(p)
                    val emptyIdx = p.quickSpellSlots.indexOfFirst { it == null }
                    if (emptyIdx >= 0) p.quickSpellSlots[emptyIdx] = spDef.id
                    if (spDef.id !in p.hintedSpells) p.hintedSpells += spDef.id
                    gainSkill(session, SkillId.MAGERY, 1.4, spDef.minMagery, callbacks)
                    sfx.skillUp()
                    spawnParticles(session, node.x, node.y, spDef.color, 18, 3.0)
                    spawnFloatingText(session, node.x, node.y - 1.5, "Awakened: ${spDef.name}!", spDef.color, 2.0)
                    setStatus(session, "${groveMystery.flavorText} (${spDef.name} added to Grimoire!)")
                } else if (spDef != null && spDef.id !in p.hintedSpells) {
                    p.hintedSpells += spDef.id
                }
            }
            callbacks?.onOpenDialogue(
                NPC(
                    id = "__shrine_whispering",
                    name = "Ancient Grove Shrine",
                    role = NpcRole.HEALER,
                    x = node.x,
                    y = node.y,
                    shirtColor = "#34d399",
                    hairColor = "#ffffff",
                    skinColor = "#ffffff",
                    questId = "whispering_blight",
                    zoneId = BiomeId.WOODS,
                ),
            )
            return true
        }

        if (node.id.startsWith("lore_shrine_")) {
            interactWithLoreShrine(session, node, callbacks)
            return true
        }

        // Regional & Minor Ruin Shrine Blessings
        applyRegionalShrineBlessing(session, node.biome, node.name)
        return true
    }

    if (node.kind == NodeKind.CAMP_TENT) {
        setStatus(session, "${node.name} shields you from Rain, Blizzards & Heatwaves. Tap Camp to rest with Outpost-grade comfort!")
        spawnParticles(session, node.x, node.y, "#fbbf24", 6, 1.4)
        return true
    }

    if (node.kind == NodeKind.TREASURE_CHEST) {
        val lockDiff = node.lockDifficulty ?: 0
        if (lockDiff > 0 && !node.unlocked) {
            startLockpickSessionForNode(session, node)
            callbacks?.onOpenLockpick(node)
            return false
        }
        lootTreasureChestNode(session, node, callbacks)
        return true
    }

    // Standard Resource Node (Tree, Ore, Herb)
    val isTree = node.kind == NodeKind.TREE_OAK || node.kind == NodeKind.TREE_YEW
    val isOre = node.kind.name.startsWith("ORE_")
    val gatherSkill = when {
        isTree -> SkillId.LUMBERJACKING
        isOre -> SkillId.MINING
        else -> SkillId.MAGERY
    }

    val skillVal = p.skills[gatherSkill] ?: 0.0
    val streakSpeedMult = 1.0 + session.gatherStreak * 0.08
    val hitPower = if (isTree || isOre) (12.0 + skillVal * 0.36) * streakSpeedMult else 999.0
    node.hp -= hitPower

    when {
        isTree -> sfx.chop(calcAudioPan(node.x, p.x))
        isOre -> sfx.mine(calcAudioPan(node.x, p.x))
        else -> sfx.herb(calcAudioPan(node.x, p.x))
    }
    spawnParticles(
        session,
        node.x,
        node.y,
        if (node.isPristine) "#fde047" else if (isOre) "#94a3b8" else if (isTree) "#a16207" else "#4ade80",
        if (node.isPristine) 9 else 6,
        1.9,
    )

    if (node.hp > 0.0) {
        gainSkill(session, gatherSkill, 0.14, null, callbacks)
        spawnFloatingText(session, node.x, node.y - 0.9, "-${hitPower.roundToInt()}", "#cbd5e1", 0.7)
        session.autoGatherTargetNodeId = node.id
        return false
    }

    // Node depleted
    session.autoGatherTargetNodeId = null
    val penalty = computeNodeDepletionPenalty(node, session.getZone().nodes)
    node.hp = 0.0
    node.respawnTimer = penalty.effectiveSeconds.toDouble()
    session.rebuildBlockedNodeGridsForZone(session.currentZone)

    val season = getSeasonForDay(session.dayCount)
    val isBerryPatch = node.kind == NodeKind.HERB_PATCH &&
        (node.name.contains("Berry", ignoreCase = true) || Random.nextDouble() < 0.35)
    val herbBoost = if (node.kind == NodeKind.HERB_PATCH) {
        getSeasonalHerbBoost(season, isBerryPatch)
    } else {
        null
    }

    val (yieldTemplate, baseQty, baseXp) = when (node.kind) {
        NodeKind.TREE_OAK -> Triple("oak_timber", 2 + if (skillVal >= 35 && Random.nextBoolean()) 1 else 0, 0.55)
        NodeKind.TREE_YEW -> Triple("yew_timber", 2 + if (skillVal >= 55 && Random.nextBoolean()) 1 else 0, 0.9)
        NodeKind.ORE_COPPER -> Triple("copper_ore", 2 + if (skillVal >= 30 && Random.nextBoolean()) 1 else 0, 0.5)
        NodeKind.ORE_IRON -> Triple("iron_ore", 2 + if (skillVal >= 45 && Random.nextBoolean()) 1 else 0, 0.75)
        NodeKind.ORE_MITHRIL -> Triple("mithril_ore", 1 + if (skillVal >= 70 && Random.nextDouble() < 0.45) 1 else 0, 1.2)
        NodeKind.ORE_OBSIDIAN -> Triple("obsidian_shard", 1 + if (skillVal >= 75 && Random.nextDouble() < 0.45) 1 else 0, 1.35)
        NodeKind.HERB_PATCH -> if (isBerryPatch) {
            Triple("wild_berries", 2 + (herbBoost?.bonusHerbQty ?: 0), 0.35)
        } else {
            Triple("arcane_herb", 2 + (herbBoost?.bonusHerbQty ?: 0), 0.55)
        }
        else -> Triple("oak_timber", 1, 0.3)
    }

    val outcome = applyGatherStreakAndRareDrops(session, node, baseQty, baseXp, callbacks)
    val qty = outcome.finalQty
    val xp = outcome.finalXp

    val item = createItemFromTemplate(yieldTemplate, qty)
    addInventoryItem(session, item)
    if (isOre && Random.nextDouble() < 0.25) {
        addInventoryItem(session, createItemFromTemplate("coal", 1))
    }
    var seasonalExtraNote = ""
    if (node.kind == NodeKind.HERB_PATCH) {
        val feyChance = (if (yieldTemplate == "arcane_herb") 0.16 else 0.0) + (herbBoost?.bonusFeyDustChance ?: 0.0)
        if (feyChance > 0.0 && Random.nextDouble() < feyChance) {
            addInventoryItem(session, createItemFromTemplate("fey_dust", 1))
            seasonalExtraNote += " + Fey Dust"
        }
        val amberChance = herbBoost?.bonusAmberChance ?: 0.0
        if (amberChance > 0.0 && Random.nextDouble() < amberChance) {
            addInventoryItem(session, createItemFromTemplate("amber_resin", 1))
            seasonalExtraNote += " + Amber Resin"
        }
    }

    gainSkill(session, gatherSkill, xp, null, callbacks)
    val streakTag = if (outcome.streakLevel >= 2) " (Streak x${outcome.streakLevel})" else ""
    val pristineTag = if (outcome.wasPristine) "Pristine " else ""
    val rareTag = outcome.rareDropName?.let { " + ★ $it!" } ?: ""
    val seasonTag = if (herbBoost != null && (herbBoost.bonusHerbQty > 0 || seasonalExtraNote.isNotEmpty())) {
        herbBoost.note?.let { " [$it]" } ?: ""
    } else ""
    spawnFloatingText(session, node.x, node.y - 1.0, "+${qty}x ${item.name}", if (outcome.wasPristine) "#38bdf8" else "#4ade80", 1.25)
    setStatus(session, "Harvested ${pristineTag}${qty}x ${item.name}$seasonalExtraNote$streakTag$rareTag$seasonTag.")
    return true
}

fun lootTreasureChestNode(
    session: GameWorldSession,
    node: WorldNode,
    callbacks: SimulationCallbacks? = null,
) {
    val p = session.player
    val lockDiff = node.lockDifficulty ?: 0

    // Open Chest Loot
    session.openedChests += node.id
    node.hp = 0.0
    node.respawnTimer = 999999.0
    session.getZone().nodes.removeAll { it.id == node.id }
    session.rebuildBlockedNodeGridsForZone(session.currentZone)
    session.rebuildPartition(session.currentZone)

    val zoneDanger = when (session.currentZone) {
        BiomeId.RUINS, BiomeId.CALDERA -> 3
        BiomeId.IRONCRAG -> 2
        else -> 1
    }
    val tier = max(zoneDanger, lockDiff)
    val goldDrop = ((24 * tier + Random.nextInt(18 * tier + 1)) * p.difficulty.goldBonusMult).roundToInt()
    p.gold += goldDrop

    val lootCandidates = when (tier) {
        3 -> listOf("mithril_ingot", "obsidian_shard", "fey_dust", "ectoplasm", "soul_seal", "healing_potion", "mana_potion")
        2 -> listOf("iron_ingot", "steel_ingot", "yew_timber", "lure_fey", "rune_tether", "healing_potion")
        else -> listOf("copper_ingot", "oak_timber", "taming_treat", "lure_copper", "healing_potion", "lockpick")
    }
    val lootItem = createItemFromTemplate(lootCandidates.random(), if (tier >= 2) 2 else 1).apply {
        if (node.isTownOwned) isStolen = true
    }
    addInventoryItem(session, lootItem)

    var extraSummary = ""
    if (Random.nextDouble() < 0.35 + tier * 0.12) {
        val relic = createUnidentifiedRelic(tier, session.currentZone)
        addInventoryItem(session, relic)
        extraSummary += " + ${relic.name}"
    }
    if (Random.nextDouble() < 0.28) {
        val map = createItemFromTemplate("treasure_map", 1)
        addInventoryItem(session, map)
        extraSummary += " + Treasure Map"
    }
    // Lost Spell Scroll drop chance (higher in secret/boss/locked chests)
    val isArcaneChest = node.id.contains("secret", ignoreCase = true) ||
        node.id.contains("boss", ignoreCase = true) ||
        node.id.contains("scriptorium", ignoreCase = true)
    val scrollChance = if (isArcaneChest) 0.72 else (0.34 + tier * 0.08)
    rollLostSpellScrollDrop(session.currentZone, tier, p.knownSpells, scrollChance)?.let { scroll ->
        addInventoryItem(session, scroll)
        extraSummary += " + ${scroll.name}!"
    }

    // Guaranteed Named Regional Relic from Boss-Sealed Inner Sanctum chests
    extraSummary += grantRelicChestLootIfEligible(session, node)

    // Quest-linked Chest Relics
    val saga = session.quests.firstOrNull { it.id == "main_accord_saga" }
    if (saga != null && saga.stage == 2 &&
        (node.id.contains("warren", true) || session.currentInterior == "interior_woods_warren") &&
        p.inventory.none { it.templateId == "sylvan_accord_seal" }
    ) {
        addInventoryItem(session, createItemFromTemplate("sylvan_accord_seal", 1))
        extraSummary += " + Sylvan Accord Seal!"
    }
    if (saga != null && saga.stage == 3 && session.currentZone == BiomeId.COAST &&
        p.inventory.none { it.templateId == "tidecaller_nav_seal" }
    ) {
        addInventoryItem(session, createItemFromTemplate("tidecaller_nav_seal", 1))
        extraSummary += " + Tidecaller Seal!"
    }
    val smugglerQ = session.quests.firstOrNull { it.id == "smugglers_beacon" }
    if (smugglerQ != null && smugglerQ.stage == 1 && session.currentZone == BiomeId.COAST) {
        if (p.inventory.none { it.templateId == "smuggler_cipher" }) {
            addInventoryItem(session, createItemFromTemplate("smuggler_cipher", 1))
        }
        smugglerQ.stage = 2
        extraSummary += " + Smuggler Cipher!"
    }
    val veyraQ = session.quests.firstOrNull { it.id == "veyras_sealed_tomes" }
    if (veyraQ != null && veyraQ.stage == 1 && session.currentZone == BiomeId.RUINS) {
        if (p.inventory.none { it.templateId == "malakor_journal" }) {
            addInventoryItem(session, createItemFromTemplate("malakor_journal", 1))
        }
        veyraQ.stage = 2
        extraSummary += " + Malakor's Journal!"
    }

    if (node.isTownOwned) {
        p.lifetimeStolenValue += goldDrop + lootItem.baseValue
        val witnesses = findCrimeWitnesses(session, radius = 8.0)
        val subLv = p.skills[SkillId.SUBTERFUGE] ?: 0.0
        if (witnesses.isNotEmpty() || (!session.isSneaking && subLv < 30.0 && session.getActiveNpcs().any { !it.dead && it.role != NpcRole.FENCE })) {
            val witness = witnesses.firstOrNull() ?: session.getActiveNpcs().firstOrNull { !it.dead && it.role != NpcRole.FENCE }
            recordWitnessedCrime(
                session = session,
                crimeLabel = "Town Burglary",
                bountyAdd = 45 + tier * 25,
                repLoss = 8,
                witness = witness,
                provokeWitness = witness?.role == NpcRole.GUARD || witness?.role == NpcRole.RANGER,
            )
            extraSummary += " (Spotted breaking town strongbox!)"
        } else {
            p.totalHeists += 1
            gainSkill(session, SkillId.SUBTERFUGE, 1.65 + tier * 0.45, tier * 18.0, callbacks)
            extraSummary += " (Silent Heist · Unseen! Loot marked STOLEN)"
        }
    }

    sfx.chest()
    spawnParticles(session, node.x, node.y, "#fbbf24", 14, 2.8)
    spawnFloatingText(session, node.x, node.y - 1.2, "+${goldDrop}g & ${lootItem.name}!", "#fbbf24", 1.7)
    awardFame(session, if (node.isTownOwned) 2 else 5 * tier, "opening ${node.name}")
    if (!node.isTownOwned && tier >= 2 && Random.nextDouble() < 0.22) {
        tryUnlockRareBlueprint(session, node.name)
    }
    setStatus(session, "Looted ${node.name}: +${goldDrop}g, ${lootItem.quantity}x ${lootItem.name}$extraSummary!")
}

fun performMeleeAttack(
    session: GameWorldSession,
    powerStrike: Boolean = false,
    callbacks: SimulationCallbacks? = null,
) {
    val p = session.player
    if (p.isDead) {
        setStatus(session, "You are a Spirit and cannot attack — seek a Healer, Waystone, or Valenford.")
        return
    }
    if (p.attackCooldown > 0.0) {
        session.bufferedAttack = true
        return
    }

    val wep = p.equipment[EquipSlot.WEAPON]
    val off = p.equipment[EquipSlot.OFFHAND]
    if (isArcaneFocusItem(wep)) {
        // Strict Mainhand Focus Exclusivity: Arcane focuses use the 3 Quick Spell buttons instead of melee
        setStatus(session, "Wielding ${wep?.name ?: "Arcane Focus"} — cast with your 3 Spell Slots, or Swap to a weapon.")
        return
    }
    val arch = wep?.visuals?.archetype
    if (isRangedWeaponArchetype(arch)) {
        if (powerStrike) {
            performWeaponTechnique(session, callbacks)
        } else {
            fireRangedShot(session, drawSec = if (arch == ItemArchetype.CROSSBOW) 0.72 else 0.42, isVolley = false, isSiegeBolt = false, callbacks = callbacks)
        }
        return
    }

    // Melee Attack or Harvest nearby Node if no enemy in front
    val stanceMods = getStanceCombatMods(p.combatStance)
    val baseReach = when (arch) {
        ItemArchetype.SPEAR -> 2.55
        ItemArchetype.GREATSWORD -> 2.30
        ItemArchetype.WARHAMMER, ItemArchetype.BATTLEAXE -> 2.05
        ItemArchetype.DAGGER -> 1.72
        else -> 1.88
    }
    val atkRange = baseReach + stanceMods.reachBonus
    val activeEnemies = session.getActiveEnemies()
    val targetEnemy = activeEnemies
        .filter { !it.dead && hypot(it.x - p.x, it.y - p.y) <= atkRange }
        .minByOrNull { hypot(it.x - p.x, it.y - p.y) - getFacingDistanceDiscount(p.facing, p.x, p.y, it.x, it.y) }

    val targetNpc = if (targetEnemy == null) {
        session.getActiveNpcs()
            .filter { !it.dead && it.provoked && hypot(it.x - p.x, it.y - p.y) <= atkRange }
            .minByOrNull { hypot(it.x - p.x, it.y - p.y) }
    } else null

    if (targetEnemy == null && targetNpc == null && !powerStrike) {
        // Check cracked hidden dungeon walls or resource nodes
        val nearNode = findClosestNodeInRange(session, 2.2) {
            isResourceNodeKind(it.kind) ||
                it.kind == NodeKind.TREASURE_CHEST ||
                it.kind == NodeKind.SHRINE ||
                (it.kind == NodeKind.CRACKED_WALL && !it.unlocked)
        }
        if (nearNode != null) {
            p.facing = computeFacingToward(p.x, p.y, nearNode.x, nearNode.y)
            p.actionKind = if (nearNode.kind == NodeKind.CRACKED_WALL) ActionKind.MELEE else ActionKind.GATHER
            p.attackTimer = 0.24
            p.actionDuration = 0.24
            p.attackCooldown = 0.34
            harvestNode(session, nearNode, callbacks)
            return
        }
    }

    if (powerStrike) {
        performWeaponTechnique(session, callbacks)
        return
    }

    val encumbrance = getEncumbranceInfo(getInventoryWeight(p.inventory), getPlayerMaxCarryWeight(p).toDouble(), p.skills[SkillId.ATHLETICS] ?: 0.0)
    val isRiposte = p.riposteReadySec > 0.0
    if (isRiposte) {
        p.riposteReadySec = 0.0
    } else if (p.combatStance == CombatStance.AGGRESSIVE && p.stamina >= 4.0) {
        p.stamina = max(0.0, p.stamina - 4.0 * encumbrance.stamCostMult)
    }

    val buffs = getEffectiveBuffModifiers(p.activeBuffs, getDayPhaseInfo(session.timeOfDay).darkness > 0.35)
    val setBonuses = getEffectiveSetBonuses(p)
    val augTotals = getPlayerEquippedAugmentTotals(p)
    p.actionKind = if (isRiposte) ActionKind.POWER else ActionKind.MELEE
    p.attackTimer = 0.26
    p.actionDuration = 0.26
    val spdMod = ((wep?.speedMod ?: 1.0) * stanceMods.speedMult * buffs.attackSpeedMult * setBonuses.attackSpeedMult * (1.0 + augTotals.speedBonus)).coerceIn(0.65, 1.95)
    p.attackCooldown = (0.43 * encumbrance.attackCooldownMult) / spdMod
    sfx.swing(0f)

    val swordSkill = p.skills[SkillId.SWORDSMANSHIP] ?: 0.0
    val tacticsSkill = p.skills[SkillId.TACTICS] ?: 0.0
    val (minD, maxD) = getItemDamageRange(wep)
    val wepRoll = if (maxD > 0) minD + Random.nextInt(maxD - minD + 1) else 5
    val offParryDmg = if (off?.visuals?.archetype == ItemArchetype.PARRYBLADE) (off.damage ?: 2) else 0
    val ringAccDmg = listOfNotNull(p.equipment[EquipSlot.RING], p.equipment[EquipSlot.BRACELET], p.equipment[EquipSlot.NECKLACE])
        .sumOf { ((it.damage ?: 0) * getItemEffectiveMultiplier(it)).roundToInt() }
    val activeCompBonus = getCombinedCompanionPlayerBonuses(getActiveCompanions(p))
    val riposteMult = if (isRiposte) 1.85 else 1.0
    val deedDmgMult = 1.0 + computeHeroicDeedMasteryBonuses(p).bonusDamagePct
    val rawBase = (wepRoll + offParryDmg + ringAccDmg + augTotals.damageBonus + activeCompBonus.damageBonus + swordSkill * 0.25 + tacticsSkill * 0.12) *
        getItemEffectiveMultiplier(wep) * buffs.dmgMult * setBonuses.dmgMult * stanceMods.dmgMult * riposteMult * deedDmgMult
    val critChance = 0.08 + (wep?.critBonus ?: 0.0) + augTotals.critBonus + stanceMods.critBonus + swordSkill * 0.002 + buffs.critBonus + setBonuses.critBonus + activeCompBonus.critBonus
    val isCrit = isRiposte || Random.nextDouble() < critChance
    val armorBreak = isRiposte || stanceMods.armorBreak || arch == ItemArchetype.WARHAMMER

    if (targetEnemy != null) {
        p.facing = computeFacingToward(p.x, p.y, targetEnemy.x, targetEnemy.y)
        session.lockedEnemyId = targetEnemy.id
        val wasHidden = isPlayerHiddenInStealth(session)
        val fromBehind = wasHidden && isPositionBehindEntity(targetEnemy.x, targetEnemy.y, targetEnemy.facing, p.x, p.y)
        val subLv = (p.skills[SkillId.SUBTERFUGE] ?: 0.0).coerceIn(0.0, 100.0)
        val ambushMult = if (wasHidden) computeAmbushMultiplier(subLv, fromBehind) else 1.0
        val effectiveCrit = isCrit || wasHidden
        val finalDmg = computeMartialHitDamage(session, targetEnemy, rawBase * ambushMult, effectiveCrit, armorBreak || wasHidden)
        val knockback = isRiposte || arch == ItemArchetype.WARHAMMER || (p.combatStance == CombatStance.AGGRESSIVE && Random.nextDouble() < 0.35)
        if (wasHidden) {
            breakStealth(session)
            gainSkill(session, SkillId.SUBTERFUGE, if (fromBehind) 1.35 else 0.95, null, callbacks)
            val label = if (fromBehind) "AMBUSH BACKSTAB!" else "STEALTH AMBUSH!"
            spawnFloatingText(session, targetEnemy.x, targetEnemy.y - 1.55, label, "#c084fc", 1.55)
            spawnParticles(session, targetEnemy.x, targetEnemy.y, "#a855f7", 16, 3.0)
        } else if (isRiposte) {
            spawnFloatingText(session, targetEnemy.x, targetEnemy.y - 1.45, "COUNTER-RIPOSTE!", "#fde047", 1.35)
            spawnParticles(session, targetEnemy.x, targetEnemy.y, "#fde047", 14, 2.8)
        }
        damageEnemy(session, targetEnemy, finalDmg, effectiveCrit, knockback, buffs.venomSlow, callbacks)
        triggerOnHitRuneAndSetProcs(session, targetEnemy, finalDmg, effectiveCrit, isSpell = false, callbacks = callbacks)
        if (!targetEnemy.dead) {
            applyActiveBladeOilOnHit(session, targetEnemy, rawBase)
            if (wasHidden && subLv >= 35.0) {
                applyCombatStatusToEnemy(session, targetEnemy, CombatStatusKind.BLEED, 5.0, max(3.5, rawBase * 0.18), "Ambush")
            }
            if (wasHidden && subLv >= 60.0) {
                applyCombatStatusToEnemy(session, targetEnemy, CombatStatusKind.STAGGER, 2.6, 0.0, "Ambush")
            }
            if (arch == ItemArchetype.WARHAMMER && Random.nextDouble() < 0.32) {
                applyCombatStatusToEnemy(session, targetEnemy, CombatStatusKind.SUNDER, 5.5, 0.0, "Warhammer")
            } else if (arch == ItemArchetype.DAGGER && effectiveCrit) {
                applyCombatStatusToEnemy(session, targetEnemy, CombatStatusKind.BLEED, 4.5, max(2.5, rawBase * 0.14), "Dagger")
            }
            if (isRiposte) {
                applyCombatStatusToEnemy(session, targetEnemy, CombatStatusKind.SUNDER, 6.0, 0.0, "Riposte")
            }
        }
        consumeWeaponDurability(session)
    } else if (targetNpc != null) {
        p.facing = computeFacingToward(p.x, p.y, targetNpc.x, targetNpc.y)
        val wasHidden = isPlayerHiddenInStealth(session)
        if (wasHidden) breakStealth(session)
        val npcDmg = max(2.0, if (isCrit || wasHidden) rawBase * 1.55 else rawBase)
        damageNpc(session, targetNpc, npcDmg, isCrit || wasHidden, callbacks)
        consumeWeaponDurability(session)
    } else {
        tryDamageCrackedWallsInArc(session, p.x, p.y, atkRange + 0.35, rawBase)
    }
}

private fun resolveAimVector(session: GameWorldSession, maxRange: Double): Pair<Double, Double> {
    val p = session.player
    val locked = session.lockedEnemyId?.let { id -> session.getActiveEnemies().firstOrNull { it.id == id && !it.dead } }
    val target = locked ?: session.getActiveEnemies()
        .filter { !it.dead && it.disposition != CreatureDisposition.FRIENDLY && hypot(it.x - p.x, it.y - p.y) <= maxRange }
        .minByOrNull { hypot(it.x - p.x, it.y - p.y) }
    if (target != null) {
        val dx = target.x - p.x
        val dy = target.y - p.y
        val len = hypot(dx, dy)
        if (len > 0.05) {
            p.facing = computeFacingToward(p.x, p.y, target.x, target.y)
            return (dx / len) to (dy / len)
        }
    }
    return when (p.facing) {
        Direction.N -> 0.0 to -1.0
        Direction.S -> 0.0 to 1.0
        Direction.E -> 1.0 to 0.0
        Direction.W -> -1.0 to 0.0
        Direction.NE -> 0.707 to -0.707
        Direction.NW -> -0.707 to -0.707
        Direction.SE -> 0.707 to 0.707
        Direction.SW -> -0.707 to 0.707
    }
}

fun damageEnemy(
    session: GameWorldSession,
    en: Enemy,
    dmg: Double,
    isCrit: Boolean,
    knockback: Boolean = false,
    applySlowSec: Double = 0.0,
    callbacks: SimulationCallbacks? = null,
) {
    val p = session.player
    if (session.activeTaming?.targetEnemyId == en.id) {
        cancelTamingRitual(session, "Attacking ${en.name} broke the calming ritual!")
    }
    en.hp -= dmg
    en.hitFlash = 0.22
    en.provoked = true
    session.combatMusicTimer = max(session.combatMusicTimer, 7.5)
    if (en.isBoss || en.isElite) {
        session.activeBossPhase = max(session.activeBossPhase, en.bossPhase.coerceIn(1, 3))
    }
    if (en.aiState == AiState.IDLE) en.aiState = AiState.CHASE
    if (applySlowSec > 0.0) en.slowTimer = max(en.slowTimer, applySlowSec)
    if (knockback) {
        val kbMult = when {
            en.mythicTier > 0 -> 0.25
            en.isBoss -> 0.45
            else -> 1.0
        }
        val dx = en.x - p.x
        val dy = en.y - p.y
        val len = max(0.1, hypot(dx, dy))
        en.knockbackVx = (dx / len) * 6.5 * kbMult
        en.knockbackVy = (dy / len) * 6.5 * kbMult
    }
    sfx.hit(isCrit || knockback, calcAudioPan(en.x, p.x))
    spawnFloatingText(
        session, en.x, en.y - 1.0,
        "${dmg.roundToInt()}${if (isCrit) "!" else ""}",
        if (isCrit) "#fbbf24" else "#ffffff",
        0.95,
    )
    spawnParticles(session, en.x, en.y, if (isCrit) "#fbbf24" else "#ef4444", if (isCrit) 10 else 6, 2.1)

    if (en.hp <= 0.0) {
        handleEnemyDeath(session, en, callbacks)
    } else {
        gainSkill(session, SkillId.SWORDSMANSHIP, 0.12, null, callbacks)
        gainSkill(session, SkillId.TACTICS, 0.1, null, callbacks)
    }
}

fun damageEnemy(
    session: GameWorldSession,
    en: Enemy,
    dmg: Double,
    isCrit: Boolean,
    knockback: Boolean,
    venomSlow: Boolean,
    callbacks: SimulationCallbacks?,
) {
    damageEnemy(session, en, dmg, isCrit, knockback, if (venomSlow) 2.5 else 0.0, callbacks)
}

fun damageNpc(
    session: GameWorldSession,
    npc: NPC,
    dmg: Double,
    isCrit: Boolean,
    callbacks: SimulationCallbacks? = null,
) {
    ensureNpcCombatStats(npc)
    val wasAlreadyProvoked = npc.provoked
    npc.provoked = true
    session.combatMusicTimer = max(session.combatMusicTimer, 7.5)
    npc.aiState = AiState.CHASE
    npc.hp = (npc.hp ?: 80.0) - dmg
    npc.hitFlash = 0.22
    if (!wasAlreadyProvoked && npc.role != NpcRole.FENCE) {
        val witness = findCrimeWitnesses(session, radius = 9.0, excludeNpcId = npc.id).firstOrNull() ?: npc
        recordWitnessedCrime(
            session = session,
            crimeLabel = "Assault on ${npc.name}",
            bountyAdd = 65,
            repLoss = 10,
            witness = witness,
            provokeWitness = true,
        )
    }
    sfx.hit(isCrit, calcAudioPan(npc.x, session.player.x))
    spawnFloatingText(session, npc.x, npc.y - 1.0, "${dmg.roundToInt()}", "#f87171", 0.95)
    spawnParticles(session, npc.x, npc.y, "#ef4444", 6, 1.9)
    if ((npc.hp ?: 0.0) <= 0.0) {
        handleNpcDeath(session, npc, callbacks)
    }
}

fun performArcaneBolt(
    session: GameWorldSession,
    explicitSpellId: SpellId? = null,
    callbacks: SimulationCallbacks? = null,
) {
    val p = session.player
    if (p.isDead) {
        setStatus(session, "Spirits cannot weave spells — resurrect first.")
        return
    }
    if (p.attackCooldown > 0.0) return

    // Strict Mainhand Arcane Focus Gate
    val focus = getEquippedArcaneFocus(p)
    if (focus == null) {
        setStatus(session, "Equip a Mainhand Arcane Focus (Wand, Crystal Orb, Scepter, Tome, or Staff) to cast spells!")
        return
    }

    val spellId = explicitSpellId ?: p.activeSpellId
    val spell = SPELL_MAP[spellId] ?: SPELL_MAP.getValue(SpellId.SPARK_DART)
    if (spell.id !in p.knownSpells) {
        setStatus(session, "You have not learned ${spell.name} yet.")
        return
    }

    val magery = p.skills[SkillId.MAGERY] ?: 0.0
    val manaCost = getEffectiveSpellManaCost(spell, p)
    if (p.mp < manaCost) {
        setStatus(session, "Need $manaCost MP to cast ${spell.name}!")
        return
    }

    // Check Reagents (with Magery + Focus reagent conservation)
    if (spell.castReagents.isNotEmpty()) {
        for (req in spell.castReagents) {
            if (getInventoryResourceQty(p, req.templateId) < req.quantity) {
                val resName = RESOURCE_ITEMS[req.templateId]?.name ?: req.templateId
                setStatus(session, "${spell.name} requires ${req.quantity}x $resName!")
                return
            }
        }
        val rcSaveBonus = if ((p.skills[SkillId.RUNECRAFT] ?: 0.0) >= 75.0) 0.15 else 0.0
        val saveChance = min(0.75, getEffectiveFocusReagentSave(spell, p) + rcSaveBonus)
        if (Random.nextDouble() >= saveChance) {
            for (req in spell.castReagents) {
                consumeInventoryQty(p, req.templateId, req.quantity)
            }
        }
    }

    p.mp -= manaCost
    val buffs = getEffectiveBuffModifiers(p.activeBuffs, getDayPhaseInfo(session.timeOfDay).darkness > 0.35)
    val setBonuses = getEffectiveSetBonuses(p)
    val augTotals = getPlayerEquippedAugmentTotals(p)
    val deedDmgMult = 1.0 + computeHeroicDeedMasteryBonuses(p).bonusDamagePct
    val basePower = (getSpellPower(spell, p) * buffs.spellMult * setBonuses.spellMult * deedDmgMult)
    val isSpellCrit = Random.nextDouble() < (getEffectiveSpellCritChance(p) + (buffs.critBonus + setBonuses.critBonus + augTotals.critBonus) * 0.5)
    val power = (if (isSpellCrit) basePower * 1.55 else basePower).roundToInt()
    val aoeRad = getEffectiveSpellAoeRadius(spell.aoeRadius, p)
    val xpMult = getEffectiveFocusXpMult(p)

    p.actionKind = ActionKind.CAST
    p.attackTimer = 0.28
    p.actionDuration = 0.28
    p.attackCooldown = max(0.22, getEffectiveSpellCooldown(spell, p) * buffs.spellCooldownMult * setBonuses.spellCooldownMult)
    if (Random.nextDouble() < 0.34) consumeWeaponDurability(session)
    sfx.cast(0f)

    fun applySpellBuffIfPresent() {
        val bKind = spell.buffKind ?: return
        val dur = spell.buffDurationSec ?: 35.0
        val summary = when (bKind) {
            BuffKind.NIGHT_SIGHT -> "Pierces darkness · +12% Night Crit (${dur.toInt()}s)"
            BuffKind.AETHER_STRIDE -> "+20% Move Speed · +35% Stam & MP Regen (${dur.toInt()}s)"
            BuffKind.MIRROR_WARD -> "+12 Armor · +20% Spell Power · +25% Resist (${dur.toInt()}s)"
            BuffKind.MANA_CLARITY -> "+25% MP Regen · +12% Spell Power (${dur.toInt()}s)"
            BuffKind.PHOENIX_AEGIS -> "+25% Spell Power · Fire Immunity · +25 Max HP (${dur.toInt()}s)"
            else -> "${spell.name} active (${dur.toInt()}s)"
        }
        p.activeBuffs.removeAll { it.kind == bKind }
        p.activeBuffs += TimedBuff(
            id = "spell_buff_${bKind.wire}_${System.nanoTime()}",
            kind = bKind,
            label = spell.name,
            color = spell.color,
            remainingSec = dur,
            durationSec = dur,
            summary = summary,
        )
    }

    when (spell.kind) {
        SpellKind.SELF_HEAL -> {
            p.hp = min(p.maxHp, p.hp + power)
            if (spell.id == SpellId.SANCTUARY_GRACE) {
                p.stamina = min(p.maxStamina, p.stamina + 25.0)
            }
            sfx.heal()
            spawnParticles(session, p.x, p.y, spell.color, 14, 2.4)
            spawnFloatingText(session, p.x, p.y - 1.2, "+$power HP${if (isSpellCrit) "!" else ""}", spell.color, 1.25)
            gainSkill(session, SkillId.MAGERY, (0.45 + spell.minMagery * 0.006) * xpMult, spell.minMagery, callbacks)
        }
        SpellKind.BUFF_AURA -> {
            applySpellBuffIfPresent()
            spell.manaRestore?.let { mGain ->
                p.mp = min(p.maxMp, p.mp + mGain)
            }
            spell.wardDuration?.let { wDur ->
                p.invulnTimer = max(p.invulnTimer, wDur)
            }
            sfx.heal()
            spawnParticles(session, p.x, p.y, spell.color, 16, 2.8)
            val txt = spell.manaRestore?.let { "${spell.name} (+$it MP)" } ?: spell.name
            spawnFloatingText(session, p.x, p.y - 1.3, txt, spell.color, 1.5)
            gainSkill(session, SkillId.MAGERY, (0.55 + spell.minMagery * 0.008) * xpMult, spell.minMagery, callbacks)
        }
        SpellKind.BLINK_STEP -> {
            val (dirX, dirY) = resolveAimVector(session, 9.0)
            val maxDist = spell.blinkDistance ?: 3.5
            val map = session.getActiveMap()
            var targetX = p.x
            var targetY = p.y
            val steps = 10
            for (s in 1..steps) {
                val frac = s.toDouble() / steps
                val cx = p.x + dirX * maxDist * frac
                val cy = p.y + dirY * maxDist * frac
                val tile = map.tiles.getOrNull(cy.roundToInt())?.getOrNull(cx.roundToInt())
                if (tile == null || tile == TileType.WALL || tile == TileType.WATER) break
                targetX = cx
                targetY = cy
            }
            spawnParticles(session, p.x, p.y, spell.color, 12, 2.4)
            p.x = targetX
            p.y = targetY
            p.invulnTimer = max(p.invulnTimer, spell.wardDuration ?: 0.5)
            spawnParticles(session, p.x, p.y, spell.color, 16, 2.8)
            if (aoeRad != null) {
                for (en in session.getActiveEnemies()) {
                    if (!en.dead && en.disposition != CreatureDisposition.FRIENDLY && hypot(en.x - p.x, en.y - p.y) <= aoeRad) {
                        damageEnemy(session, en, power.toDouble(), isSpellCrit, true, spell.slowDuration ?: 0.0, callbacks)
                    }
                }
            }
            spawnFloatingText(session, p.x, p.y - 1.2, spell.name, spell.color, 1.15)
            gainSkill(session, SkillId.MAGERY, (0.52 + spell.minMagery * 0.008) * xpMult, spell.minMagery, callbacks)
        }
        SpellKind.RADIANT_PULSE -> {
            val rad = aoeRad ?: 3.4
            // Optional gravity pull (Void Singularity)
            spell.pullRadius?.let { pullRad ->
                for (en in session.getActiveEnemies()) {
                    if (!en.dead && en.disposition != CreatureDisposition.FRIENDLY) {
                        val d = hypot(en.x - p.x, en.y - p.y)
                        if (d > 1.2 && d <= pullRad) {
                            val dx = p.x - en.x
                            val dy = p.y - en.y
                            en.x += dx * 0.48
                            en.y += dy * 0.48
                        }
                    }
                }
            }
            for (en in session.getActiveEnemies()) {
                if (!en.dead && en.disposition != CreatureDisposition.FRIENDLY && hypot(en.x - p.x, en.y - p.y) <= rad) {
                    damageEnemy(session, en, power.toDouble(), isSpellCrit, (spell.knockbackPower ?: 0.0) > 0.0, spell.slowDuration ?: 0.0, callbacks)
                    if (!en.dead && (spell.knockbackPower ?: 0.0) > 0.0) {
                        val kbMult = when {
                            en.mythicTier > 0 -> 0.25
                            en.isBoss -> 0.45
                            else -> 1.0
                        }
                        val dx = en.x - p.x
                        val dy = en.y - p.y
                        val len = max(0.1, hypot(dx, dy))
                        en.knockbackVx = (dx / len) * (spell.knockbackPower ?: 6.5) * kbMult
                        en.knockbackVy = (dy / len) * (spell.knockbackPower ?: 6.5) * kbMult
                    }
                }
            }
            if (spell.id == SpellId.SANCTIFIED_NOVA) {
                p.hp = min(p.maxHp, p.hp + 48.0)
                sfx.heal()
            }
            applySpellBuffIfPresent()
            spawnParticles(session, p.x, p.y, spell.color, 22, 3.4)
            spawnFloatingText(session, p.x, p.y - 1.3, "${spell.name}${if (isSpellCrit) "!" else ""}", spell.color, 1.35)
            gainSkill(session, SkillId.MAGERY, (0.65 + spell.minMagery * 0.009) * xpMult, spell.minMagery, callbacks)
        }
        SpellKind.WARD -> {
            p.hp = min(p.maxHp, p.hp + power)
            p.stamina = min(p.maxStamina, p.stamina + 24.0)
            p.invulnTimer = max(p.invulnTimer, spell.wardDuration ?: 1.8)
            val rad = aoeRad ?: 2.8
            val kb = spell.knockbackPower ?: 7.0
            for (en in session.getActiveEnemies()) {
                if (!en.dead && en.disposition != CreatureDisposition.FRIENDLY && hypot(en.x - p.x, en.y - p.y) <= rad) {
                    if (spell.aoeRadius != null) {
                        damageEnemy(session, en, power * 0.78, isSpellCrit, true, 0.0, callbacks)
                    }
                    if (!en.dead) {
                        val kbMult = when {
                            en.mythicTier > 0 -> 0.25
                            en.isBoss -> 0.45
                            else -> 1.0
                        }
                        val dx = en.x - p.x
                        val dy = en.y - p.y
                        val len = max(0.1, hypot(dx, dy))
                        en.knockbackVx = (dx / len) * kb * kbMult
                        en.knockbackVy = (dy / len) * kb * kbMult
                    }
                }
            }
            applySpellBuffIfPresent()
            sfx.heal()
            spawnParticles(session, p.x, p.y, spell.color, 18, 3.0)
            spawnFloatingText(session, p.x, p.y - 1.3, "${spell.name} (+$power HP)", spell.color, 1.45)
            gainSkill(session, SkillId.MAGERY, (0.75 + spell.minMagery * 0.008) * xpMult, spell.minMagery, callbacks)
        }
        SpellKind.NOVA_LANCE -> {
            val healAmt = if (spell.id == SpellId.SOVEREIGN_OMNICAST) 55.0 else 45.0
            p.hp = min(p.maxHp, p.hp + healAmt)
            val rad = aoeRad ?: 3.8
            for (en in session.getActiveEnemies()) {
                if (!en.dead && en.disposition != CreatureDisposition.FRIENDLY && hypot(en.x - p.x, en.y - p.y) <= rad) {
                    damageEnemy(session, en, (power * 0.85), isSpellCrit, true, 0.0, callbacks)
                }
            }
            val (dirX, dirY) = resolveAimVector(session, 11.0)
            val baseAngle = atan2(dirY, dirX)
            val count = spell.multiCount ?: 1
            val spread = if (count > 1) 0.24 else 0.0
            for (i in 0 until count) {
                val offset = if (count == 1) 0.0 else (i - (count - 1) / 2.0) * spread
                val ang = baseAngle + offset
                val vx = cos(ang) * 14.5
                val vy = sin(ang) * 14.5
                val lanceColor = when {
                    spell.id != SpellId.SOVEREIGN_OMNICAST -> spell.color
                    i == 0 -> "#fb923c"
                    i == 1 -> "#fef08a"
                    else -> "#c084fc"
                }
                session.projectiles += Projectile(
                    id = "spell_${System.nanoTime()}_$i",
                    x = p.x + cos(ang) * 0.55,
                    y = p.y + sin(ang) * 0.55,
                    vx = vx,
                    vy = vy,
                    damage = power.toDouble(),
                    fromPlayer = true,
                    color = lanceColor,
                    radius = 0.58,
                    ttl = 1.05,
                    isCrit = isSpellCrit,
                    spellId = spell.id,
                    school = spell.school,
                    aoeRadius = rad * 0.72,
                    chainTargets = spell.chainTargets,
                )
            }
            spawnParticles(session, p.x, p.y, spell.color, 22, 3.5)
            gainSkill(session, SkillId.MAGERY, 1.15 * xpMult, spell.minMagery, callbacks)
        }
        SpellKind.MULTI_PROJ -> {
            val (dirX, dirY) = resolveAimVector(session, 10.5)
            val baseAngle = atan2(dirY, dirX)
            val count = spell.multiCount ?: 3
            val spread = if (count >= 7) 0.14 else 0.19
            for (i in 0 until count) {
                val offset = (i - (count - 1) / 2.0) * spread
                val ang = baseAngle + offset
                session.projectiles += Projectile(
                    id = "spell_${System.nanoTime()}_$i",
                    x = p.x + cos(ang) * 0.5,
                    y = p.y + sin(ang) * 0.5,
                    vx = cos(ang) * 13.5,
                    vy = sin(ang) * 13.5,
                    damage = power.toDouble(),
                    fromPlayer = true,
                    color = spell.color,
                    radius = 0.46,
                    ttl = 1.0,
                    isCrit = isSpellCrit,
                    spellId = spell.id,
                    school = spell.school,
                    aoeRadius = aoeRad,
                    slowDuration = spell.slowDuration,
                    knockback = spell.knockbackPower ?: 0.0,
                )
            }
            spawnParticles(session, p.x, p.y, spell.color, 10, 2.2)
            gainSkill(session, SkillId.MAGERY, (0.45 + spell.minMagery * 0.01) * xpMult, spell.minMagery, callbacks)
        }
        else -> {
            val (dirX, dirY) = resolveAimVector(session, 10.8)
            spell.manaRestore?.let { mGain ->
                p.mp = min(p.maxMp, p.mp + mGain)
                spawnFloatingText(session, p.x, p.y - 1.15, "+$mGain MP", "#60a5fa", 0.95)
            }
            session.projectiles += Projectile(
                id = "spell_${System.nanoTime()}",
                x = p.x + dirX * 0.5,
                y = p.y + dirY * 0.5,
                vx = dirX * 13.2,
                vy = dirY * 13.2,
                damage = power.toDouble(),
                fromPlayer = true,
                color = spell.color,
                radius = 0.52,
                ttl = 1.05,
                isCrit = isSpellCrit,
                spellId = spell.id,
                school = spell.school,
                aoeRadius = aoeRad,
                chainTargets = spell.chainTargets,
                lifeStealRatio = spell.lifeStealRatio,
                slowDuration = spell.slowDuration,
                knockback = spell.knockbackPower ?: 0.0,
            )
            gainSkill(session, SkillId.MAGERY, (0.36 + spell.minMagery * 0.01) * xpMult, spell.minMagery, callbacks)
        }
    }
}

fun performDodge(session: GameWorldSession, moveDirX: Double = 0.0, moveDirY: Double = 0.0) {
    val p = session.player
    if (p.isDead || p.dodgeCooldown > 0.0 || p.dodgeTimer > 0.0) return
    if (p.stamina < 16.0) {
        setStatus(session, "Need 16 Stamina to Dodge!")
        return
    }
    p.stamina -= 16.0
    p.dodgeTimer = 0.24
    p.dodgeCooldown = 0.9
    p.invulnTimer = max(p.invulnTimer, 0.32)

    val dx = if (abs(moveDirX) > 0.1 || abs(moveDirY) > 0.1) moveDirX else when (p.facing) {
        Direction.E -> 1.0; Direction.W -> -1.0; else -> 0.0
    }
    val dy = if (abs(moveDirX) > 0.1 || abs(moveDirY) > 0.1) moveDirY else when (p.facing) {
        Direction.S -> 1.0; Direction.N -> -1.0; else -> 0.0
    }
    val len = max(0.1, hypot(dx, dy))
    session.dodgeTapReady = true
    session.dodgeTapX = dx / len
    session.dodgeTapY = dy / len

    sfx.dodge(0f)
    spawnParticles(session, p.x, p.y, "#cbd5e1", 8, 2.2)
}

fun performSwapLoadout(session: GameWorldSession) {
    val p = session.player
    val curWep = p.equipment[EquipSlot.WEAPON]
    val curOff = p.equipment[EquipSlot.OFFHAND]
    if (p.altWeapon == null && p.altOffhand == null) {
        setStatus(session, "Assign a Secondary Weapon/Offhand in Character -> Gear to swap combat sets.")
        return
    }
    if (p.altWeapon != null) p.equipment[EquipSlot.WEAPON] = p.altWeapon!! else p.equipment.remove(EquipSlot.WEAPON)
    if (p.altOffhand != null) p.equipment[EquipSlot.OFFHAND] = p.altOffhand!! else p.equipment.remove(EquipSlot.OFFHAND)
    p.altWeapon = curWep
    p.altOffhand = curOff
    sfx.equip()
    val nowWep = p.equipment[EquipSlot.WEAPON]?.name ?: "Unarmed"
    spawnFloatingText(session, p.x, p.y - 1.1, "Equipped: $nowWep", "#93c5fd", 1.1)
    setStatus(session, "Swapped combat set to $nowWep.")
}

fun performTame(
    session: GameWorldSession,
    callbacks: SimulationCallbacks? = null,
) {
    startTamingRitual(session, callbacks)
}

fun performFish(
    session: GameWorldSession,
    callbacks: SimulationCallbacks? = null,
) {
    val p = session.player
    if (p.isDead) {
        setStatus(session, "Spirits cannot fish — resurrect first.")
        return
    }
    if (session.fishingPhase == "waiting") {
        session.fishingPhase = "idle"
        setStatus(session, "Reeled in your line early.")
        return
    }
    if (session.fishingPhase == "bite") {
        completeFishingCatch(session, callbacks)
        return
    }

    val map = session.getActiveMap()
    val spot = findFishableWaterSpot(p.x, p.y, map.tiles, session.currentInterior != null)
    if (spot == null) {
        setStatus(session, "Stand near river, pond, or coastal water to cast a fishing line.")
        return
    }

    val dayPhase = getDayPhaseInfo(session.timeOfDay).phase
    val gear = getPlayerFishingGearAndBait(p, session.weather, dayPhase)
    val spotX = spot.wx.toDouble()
    val spotY = spot.wy.toDouble()
    p.facing = computeFacingToward(p.x, p.y, spotX, spotY)
    session.fishingPhase = "waiting"
    session.fishingSpotX = spotX
    session.fishingSpotY = spotY
    session.fishingWaterTileX = spot.wx
    session.fishingWaterTileY = spot.wy
    session.fishingZone = session.currentZone

    val baseWait = 2.6 + Random.nextDouble() * 2.2
    val weatherBoost = when (session.weather) {
        WeatherKind.RAIN -> 0.78
        WeatherKind.STORM -> 0.84
        else -> 1.0
    }
    session.fishingTimer = max(0.95, baseWait * (1.0 - gear.speedBonus) * weatherBoost)
    sfx.splash(calcAudioPan(spotX, p.x))
    spawnParticles(session, spotX, spotY, "#67e8f9", 8, 1.8)
    val rodHint = gear.rodName?.let { " [$it]" } ?: ""
    val lureHint = gear.baitName?.let { " + $it" } ?: " (Bare Hook)"
    setStatus(session, "Cast line$rodHint$lureHint... Watch the bobber!")
}

fun completeFishingCatch(
    session: GameWorldSession,
    callbacks: SimulationCallbacks? = null,
) {
    val p = session.player
    session.fishingPhase = "idle"
    val dayPhase = getDayPhaseInfo(session.timeOfDay).phase
    val gear = getPlayerFishingGearAndBait(p, session.weather, dayPhase)
    if (gear.baitId != null) {
        consumeInventoryQty(p, gear.baitId, 1)
    }
    val fishSkill = p.skills[SkillId.FISHING] ?: 0.0
    val cartSkill = p.skills[SkillId.CARTOGRAPHY] ?: 0.0
    val season = getSeasonForDay(session.dayCount)
    val seasonFishBonus = getSeasonalFishingBonus(season)
    val res = rollFishingCatch(fishSkill, cartSkill, session.fishingZone, dayPhase, gear, p.knownChronicles, season)

    sfx.fishCatch()
    spawnParticles(session, session.fishingSpotX, session.fishingSpotY, res.colorHex, 14, 2.5)
    spawnFloatingText(session, p.x, p.y - 1.25, res.floatText, res.colorHex, 1.65)
    gainSkill(session, SkillId.FISHING, res.xpGain, null, callbacks)

    if (res.gold > 0) p.gold += (res.gold * p.difficulty.goldBonusMult).roundToInt()
    if (res.fame > 0) awardFame(session, res.fame, "fishing catch")

    var statusMsg = res.statusMessage
    for (item in res.items) {
        addInventoryItem(session, item)
        if (item.templateId.startsWith("fish_")) {
            p.fishingStats.totalCaught += item.quantity
            val isNew = !p.fishingStats.species.containsKey(item.templateId)
            val rec = p.fishingStats.species.getOrPut(item.templateId) { FishCatchRecord() }
            rec.count += item.quantity
            val w = rollFishCatchWeightLb(item.templateId, fishSkill, gear.trophyWeightBonus + seasonFishBonus.trophyWeightBonus)
            val isRecord = w > rec.heaviestLb
            if (isRecord) rec.heaviestLb = w
            val tag = when {
                isNew -> " NEW SPECIES! (${w} lb)"
                isRecord -> " New Record: ${w} lb!"
                else -> " (${w} lb)"
            }
            statusMsg = "${res.statusMessage}$tag"
            advanceBountyProgress(session, ContractKind.FISH, item.templateId, item.quantity)

            val bellQ = session.quests.firstOrNull { it.id == "bell_of_silverwind" }
            if (bellQ != null && bellQ.stage == 1 && session.currentZone == BiomeId.VALENFORD) {
                bellQ.subProgress = min(bellQ.subGoal, bellQ.subProgress + 1)
                if (bellQ.subProgress >= bellQ.subGoal) {
                    if (p.inventory.none { it.templateId == "silverwind_toll_bell" }) {
                        addInventoryItem(session, createItemFromTemplate("silverwind_toll_bell", 1))
                    }
                    val alreadyRead = "book_town_toll_ledger" in p.readLoreBooks
                    bellQ.stage = if (alreadyRead) 3 else 2
                    sfx.skillUp()
                    spawnFloatingText(session, p.x, p.y - 1.6, "Hooked Silverwind Bell!", "#fde047", 2.0)
                    statusMsg = if (alreadyRead) {
                        "Your line snags the Silverwind Toll Bell! You already read the Toll Ledger — return to Old Barnaby!"
                    } else {
                        "Your line snags the Silverwind Toll Bell! Read the Town Toll Ledger inside Valenford Town Hall."
                    }
                }
            }
        }
    }

    res.grantedBuff?.let { buff ->
        p.activeBuffs.removeAll { it.kind == buff.kind }
        p.activeBuffs += buff
    }
    if (res.triggerStorm && session.currentInterior == null) {
        session.weather = WeatherKind.STORM
    }

    when (res.kind) {
        FishingCatchKind.TRASH -> p.fishingStats.trashCaught++
        FishingCatchKind.SUNKEN_TREASURE -> p.fishingStats.coffersOpened++
        FishingCatchKind.TREASURE_MAP -> p.fishingStats.mapsFished++
        FishingCatchKind.LORE_SCROLL -> p.fishingStats.loreScrollsFound++
        FishingCatchKind.CURSED_CATCH -> {
            p.fishingStats.cursedCaught++
            val spec = res.spawnEnemy
            if (spec != null) {
                val zone = session.getZone()
                zone.enemies += Enemy(
                    id = "fish_cursed_${System.nanoTime()}",
                    kind = spec.kind,
                    name = spec.name,
                    disposition = spec.disposition,
                    provoked = true,
                    x = p.x + 1.2,
                    y = p.y + 0.8,
                    homeX = p.x + 1.2,
                    homeY = p.y + 0.8,
                    hp = spec.hp,
                    maxHp = spec.hp,
                    damage = spec.damage,
                    speed = spec.speed,
                    aggroRange = 9.0,
                    attackRange = spec.attackRange,
                    attackCooldown = 0.0,
                    lootTable = spec.lootTable,
                    goldDrop = spec.goldDrop,
                    zoneId = session.currentZone,
                    interiorId = session.currentInterior,
                    aiState = AiState.CHASE,
                )
                session.rebuildPartition(session.currentZone)
                sfx.creatureSound(spec.kind, CreatureAudioEvent.AGGRO, 0f)
            }
        }
        FishingCatchKind.RARE_ENEMY -> {
            p.fishingStats.monstersHooked++
            val spec = res.spawnEnemy
            if (spec != null) {
                val zone = session.getZone()
                zone.enemies += Enemy(
                    id = "fish_en_${System.nanoTime()}",
                    kind = spec.kind,
                    name = spec.name,
                    disposition = spec.disposition,
                    provoked = true,
                    x = p.x + 1.2,
                    y = p.y + 0.8,
                    homeX = p.x + 1.2,
                    homeY = p.y + 0.8,
                    hp = spec.hp,
                    maxHp = spec.hp,
                    damage = spec.damage,
                    speed = spec.speed,
                    aggroRange = 9.0,
                    attackRange = spec.attackRange,
                    attackCooldown = 0.0,
                    lootTable = spec.lootTable,
                    goldDrop = spec.goldDrop,
                    zoneId = session.currentZone,
                    interiorId = session.currentInterior,
                    aiState = AiState.CHASE,
                )
                session.rebuildPartition(session.currentZone)
                sfx.creatureSound(spec.kind, CreatureAudioEvent.AGGRO, 0f)
            }
        }
        else -> Unit
    }

    setStatus(session, statusMsg)
}

fun useQuickConsumable(
    session: GameWorldSession,
    kind: String, // "heal" | "mana" | "stamina"
    callbacks: SimulationCallbacks? = null,
) {
    val p = session.player
    if (p.isDead) {
        setStatus(session, "Spirits cannot consume provisions — resurrect first.")
        return
    }
    val item = when (kind) {
        "heal" -> p.inventory.firstOrNull { (it.healHp ?: 0) > 0 && it.quantity > 0 }
        "mana" -> p.inventory.firstOrNull { (it.healMp ?: 0) > 0 && it.quantity > 0 }
        else -> p.inventory.firstOrNull { (it.healStam ?: 0) > 0 && it.quantity > 0 }
    }
    if (item == null) {
        setStatus(session, "No matching $kind item in Pack.")
        return
    }
    consumeInventoryQty(p, item.templateId, 1)
    item.healHp?.let { p.hp = min(p.maxHp, p.hp + it) }
    item.healMp?.let { p.mp = min(p.maxMp, p.mp + it) }
    item.healStam?.let { p.stamina = min(p.maxStamina, p.stamina + it) }
    item.restoreFood?.let { p.hunger = min(100.0, p.hunger + it) }
    item.restoreWater?.let { p.hydration = min(100.0, p.hydration + it) }
    item.restoreRest?.let { p.rest = min(100.0, p.rest + it) }

    sfx.heal()
    spawnFloatingText(session, p.x, p.y - 1.1, "Used ${item.name}", "#34d399", 1.1)
    setStatus(session, "Used ${item.name}.")
    syncEncumbranceStatus(session)
}

fun useBestFood(session: GameWorldSession) {
    val p = session.player
    if (p.isDead) return
    val food = findRestFood(p)
    if (food == null) {
        setStatus(session, "No food in Pack! Hunt beasts, fish, or buy rations.")
        return
    }
    applyConsumableItem(session, food)
}

fun useBestDrink(session: GameWorldSession) {
    val p = session.player
    if (p.isDead) return
    if (isNearFreshWater(session, p.x, p.y, 3.3)) {
        p.hydration = min(100.0, p.hydration + 50.0)
        p.stamina = min(p.maxStamina, p.stamina + 15.0)
        sfx.splash(0f)
        spawnFloatingText(session, p.x, p.y - 1.1, "+50 Hydration (Spring)", "#38bdf8", 1.2)
        setStatus(session, "Drank crisp spring water directly from the bank (+50 Hydration).")
        return
    }
    val drink = p.inventory.firstOrNull { (it.restoreWater ?: 0) > 0 && it.quantity > 0 }
    if (drink == null) {
        setStatus(session, "No waterskin or drink in Pack, and no fresh water nearby.")
        return
    }
    applyConsumableItem(session, drink)
}

fun applyConsumableItem(session: GameWorldSession, item: GameItem) {
    val p = session.player
    consumeInventoryQty(p, item.templateId, 1)
    item.healHp?.let { p.hp = min(p.maxHp, p.hp + it) }
    item.healMp?.let { p.mp = min(p.maxMp, p.mp + it) }
    item.healStam?.let { p.stamina = min(p.maxStamina, p.stamina + it) }
    item.restoreFood?.let { p.hunger = min(100.0, p.hunger + it) }
    item.restoreWater?.let { p.hydration = min(100.0, p.hydration + it) }
    item.restoreRest?.let { p.rest = min(100.0, p.rest + it) }

    val bKind = item.buffKind
    val bDur = item.buffDurationSec
    if (bKind != null && bDur != null && bDur > 0) {
        applyStackedConsumableBuff(p, item)
        sfx.alchemy()
    } else {
        sfx.heal()
    }
    spawnFloatingText(session, p.x, p.y - 1.15, "Used ${item.name}", "#34d399", 1.2)
    setStatus(session, "Consumed ${item.name}.")
    syncEncumbranceStatus(session)
}

fun performRest(
    session: GameWorldSession,
    callbacks: SimulationCallbacks? = null,
) {
    performEnhancedCampRest(session, callbacks)
}

fun interactWithFriendlyCreature(session: GameWorldSession, creature: Enemy) {
    val p = session.player
    if (creature.interactCooldown > 0.0) {
        setStatus(session, "${creature.name} is still resting — wait a moment.")
        return
    }
    creature.interactCooldown = 12.0
    sfx.tame(true)
    val surv = p.skills[SkillId.SURVIVAL] ?: 0.0
    p.rest = min(100.0, p.rest + 14.0 + surv * 0.1)
    p.stamina = min(p.maxStamina, p.stamina + 16.0)
    spawnParticles(session, creature.x, creature.y, "#f472b6", 8, 2.0)
    spawnFloatingText(session, creature.x, creature.y - 1.0, "Comforted (+Rest)", "#f472b6", 1.3)
    setStatus(session, "Gentle moment with ${creature.name} restores +Rest and Stamina.")
}

fun digTreasureClue(
    session: GameWorldSession,
    clue: TreasureMapClue,
    callbacks: SimulationCallbacks? = null,
) {
    executeExpandedTreasureDig(session, clue, callbacks)
}

fun discoverStructureAndChronicle(
    session: GameWorldSession,
    b: BuildingPortal,
    entered: Boolean = false,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    val p = session.player
    val wasNew = !b.discovered || b.id !in p.discoveredStructures
    b.discovered = true
    if (b.id !in p.discoveredStructures) p.discoveredStructures += b.id
    val chronId = b.discoveryChronicleId
    val chronNew = chronId != null && chronId !in p.knownChronicles
    if (chronId != null) {
        unlockChronicle(session, chronId)
    }
    if ((wasNew || chronNew) && b.isMinorSite) {
        if (wasNew) {
            val gear = getCartographyGearBonuses(p, b.zoneId)
            gainSkill(session, SkillId.CARTOGRAPHY, 0.55 * gear.cartoXpMult, null, callbacks)
            awardFame(session, 8, "discovering ${b.name}")
            sfx.landmark()
        }
        val chronTitle = chronId?.let { cid -> WORLD_CHRONICLE_ENTRIES.firstOrNull { it.id == cid }?.title }
        if (!entered) {
            spawnFloatingText(session, p.x, p.y - 1.45, "Discovered: ${b.name}!", "#fbbf24", 1.9)
            setStatus(
                session,
                if (chronTitle != null) "Discovered ${b.name} — Chronicle Logged: \"$chronTitle\"!"
                else "Discovered ${b.name}!",
            )
        }
    }
    return wasNew
}

fun enterBuilding(
    session: GameWorldSession,
    b: BuildingPortal,
    callbacks: SimulationCallbacks? = null,
) {
    val p = session.player
    if (b.id == "bldg_homestead" && p.homesteadTier < 2) {
        callbacks?.onOpenHomesteadBuilder()
        setStatus(
            session,
            if (p.homesteadTier == 0) "No homestead claimed — acquire and use a Homestead Land Deed outdoors first!"
            else "Wayfarer Camp pitched outdoors! Upgrade to Timber Cottage (Tier 2) in the Homestead Builder to step inside.",
        )
        return
    }
    session.overworldReturnPos = b.doorX.toDouble() to (b.doorY + 1.15)
    session.currentInterior = b.interiorId
    val chronNew = b.discoveryChronicleId != null && b.discoveryChronicleId !in p.knownChronicles
    discoverStructureAndChronicle(session, b, entered = true)
    p.x = b.spawnX
    p.y = b.spawnY
    p.targetX = null
    p.targetY = null
    session.fishingPhase = "idle"
    session.activeTaming = null
    session.activeHomesteadPlacement = null
    session.lockedEnemyId = null
    applyPersistedDungeonStates(session)
    session.rebuildPartition(session.currentZone)
    sfx.door()
    val enc = rollDungeonOrRuinEncounter(session, session.getZone(), b)
    if (enc != null) {
        spawnFloatingText(session, p.x, p.y - 1.4, enc.title, enc.colorHex, 2.1)
    }
    val chronTitle = if (chronNew) {
        WORLD_CHRONICLE_ENTRIES.firstOrNull { it.id == b.discoveryChronicleId }?.title
    } else null
    setStatus(
        session,
        when {
            chronTitle != null && enc != null ->
                "Entered ${b.name} — Chronicle Logged: \"$chronTitle\" | ${enc.title}: ${enc.message}"
            chronTitle != null ->
                "Entered ${b.name} — Chronicle Logged: \"$chronTitle\"!"
            enc != null ->
                "Entered ${b.name} — ${enc.title}: ${enc.message}"
            else ->
                "Entered ${b.name}."
        },
    )
}

fun exitBuilding(session: GameWorldSession) {
    if (session.activeRiftTrial != null) {
        evacuateOrLeaveRiftTrial(session, defeated = false)
        return
    }
    val p = session.player
    val b = session.getCurrentBuilding()
    val (rx, ry) = if (b != null) b.doorX.toDouble() to (b.doorY + 1.2) else session.overworldReturnPos
    session.currentInterior = null
    p.x = rx
    p.y = ry
    p.targetX = null
    p.targetY = null
    session.fishingPhase = "idle"
    session.activeTaming = null
    session.lockedEnemyId = null
    session.rebuildPartition(session.currentZone)
    sfx.door()
    setStatus(session, "Stepped outside into ${biomeName(session.currentZone)}.")
}

fun syncWeatherForBiomeTransition(
    session: GameWorldSession,
    prevZone: BiomeId,
    newZone: BiomeId,
): BiomeWeatherMeta? {
    if (prevZone == newZone) return null
    val dayPhase = getDayPhaseInfo(session.timeOfDay).phase
    val season = getSeasonForDay(session.dayCount)
    val nextW = adaptSeasonalWeatherForBiomeEntry(newZone, session.weather, dayPhase, season)
    val changed = nextW != session.weather
    session.weather = nextW
    session.weatherTimer = rollWeatherDuration(newZone, nextW)
    return if (changed) getBiomeWeatherMeta(newZone, nextW) else null
}

fun travelViaPortal(session: GameWorldSession, portal: ZonePortal) {
    val p = session.player
    val prevZone = session.currentZone
    session.currentZone = portal.toZone
    session.currentInterior = null
    p.x = portal.targetX
    p.y = portal.targetY
    p.targetX = null
    p.targetY = null
    session.fishingPhase = "idle"
    session.activeTaming = null
    session.lockedEnemyId = null
    session.autoMarchActive = false
    unlockRealmLore(session, portal.toZone)
    val shiftedWeather = syncWeatherForBiomeTransition(session, prevZone, portal.toZone)

    getActiveCompanions(p).forEachIndexed { idx, activeComp ->
        activeComp.x = p.x + if (idx == 0) 1.0 else -1.0
        activeComp.y = p.y + 0.8
    }

    session.worldTileChunkDirty = true
    session.minimapNeedsRebuild = true
    session.lastRevealX = -999
    session.rebuildPartition(session.currentZone)

    if (portal.toZone == BiomeId.VALENFORD && p.isDead) {
        resurrectPlayer(session, "Valenford Sanctuary")
    } else if (shiftedWeather != null) {
        setStatus(session, "Arrived in ${biomeName(portal.toZone)} · ${shiftedWeather.label}.")
    } else {
        setStatus(session, "Arrived in ${biomeName(portal.toZone)}.")
    }
    sfx.door()
}

fun interactNearest(
    session: GameWorldSession,
    callbacks: SimulationCallbacks? = null,
) {
    val p = session.player
    val zone = session.getZone()

    // 1. Dig treasure clue if standing within 3.2 tiles (overworld or inside matching dungeon)
    val nearClue = p.treasureClues.firstOrNull {
        it.zoneId == session.currentZone && it.interiorId == session.currentInterior && hypot(it.x - p.x, it.y - p.y) <= 3.2
    }
    if (nearClue != null && !p.isDead) {
        digTreasureClue(session, nearClue, callbacks)
        return
    }

    // 2. Corpse recovery
    val nearCorpse = session.corpses.firstOrNull {
        it.zoneId == session.currentZone && it.interiorId == session.currentInterior && hypot(it.x - p.x, it.y - p.y) <= 2.4
    }
    if (nearCorpse != null && !p.isDead) {
        lootCorpse(session, nearCorpse)
        return
    }

    // 3. Building exit/entry
    val curBldg = session.getCurrentBuilding()
    if (curBldg != null && hypot(curBldg.exitDoorX - p.x, curBldg.exitDoorY - p.y) <= 2.2) {
        exitBuilding(session)
        return
    }
    if (session.currentInterior == null) {
        val nearBldg = zone.buildings.firstOrNull { hypot(it.doorX - p.x, it.doorY - p.y) <= 2.2 }
        if (nearBldg != null) {
            enterBuilding(session, nearBldg, callbacks)
            return
        }
        val nearPortal = zone.portals.firstOrNull { hypot(it.x - p.x, it.y - p.y) <= 2.6 }
        if (nearPortal != null) {
            travelViaPortal(session, nearPortal)
            return
        }
    }

    // 4. Closest NPC
    val npc = findClosestNpcInRange(session, 2.8)
    if (npc != null) {
        interactWithNpc(session, npc, callbacks)
        return
    }

    // 5. Closest interactive WorldNode (exclude passive floor traps, decorative scenery, and already-opened gates/walls)
    val node = findClosestNodeInRange(session, 2.8) {
        !isDecorativeNodeKind(it.kind) &&
            it.kind != NodeKind.TRAP_SPIKE &&
            it.kind != NodeKind.TRAP_DART &&
            it.kind != NodeKind.TRAP_FLAME &&
            !(it.kind == NodeKind.DUNGEON_GATE && it.unlocked) &&
            !(it.kind == NodeKind.CRACKED_WALL && it.unlocked) &&
            !(it.kind == NodeKind.PRESSURE_PLATE && it.triggered)
    }
    if (node != null) {
        harvestNode(session, node, callbacks)
        return
    }

    // 6. Friendly creature petting
    val friendly = session.getActiveEnemies().firstOrNull {
        !it.dead && it.disposition == CreatureDisposition.FRIENDLY && hypot(it.x - p.x, it.y - p.y) <= 2.6
    }
    if (friendly != null) {
        interactWithFriendlyCreature(session, friendly)
        return
    }

    // 7. Reel in if fishing
    if (session.fishingPhase != "idle") {
        performFish(session, callbacks)
        return
    }

    // 8. Fresh water drink fallback
    if (isNearFreshWater(session, p.x, p.y, 2.8) && p.hydration < 95.0) {
        useBestDrink(session)
        return
    }

    setStatus(session, "Nothing nearby to interact with.")
}
