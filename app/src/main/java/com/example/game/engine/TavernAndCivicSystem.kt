package com.example.game.engine

import com.example.game.audio.sfx
import com.example.game.data.*
import com.example.game.model.*
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

val TAVERN_DICE_STAKES: List<Int> = listOf(10, 25, 60)

fun hasTavernDiceRerollPerk(player: PlayerState): Boolean {
    val hasTavernRested = player.activeBuffs.any { it.kind == BuffKind.RESTED_TAVERN && it.remainingSec > 0.0 }
    return hasTavernRested || player.fame >= 120
}

fun startTavernDiceSession(
    session: GameWorldSession,
    sourceLabel: String = "Crown & Bones Dice Table",
): TavernDiceSessionState {
    val p = session.player
    val defaultStake = when {
        p.gold >= 25 -> 25
        else -> 10
    }
    val rerollPerk = hasTavernDiceRerollPerk(p)
    val state = TavernDiceSessionState(
        sourceLabel = sourceLabel,
        stakeGold = defaultStake,
        phase = TavernDicePhase.CHOOSING_STAKE,
        rerollAvailable = rerollPerk,
        rerollUsed = false,
        headline = "Choose your stake and roll 2d6 against the house.",
    )
    session.activeTavernDice = state
    return state
}

fun setTavernDiceStake(session: GameWorldSession, stake: Int) {
    val cur = session.activeTavernDice ?: return
    if (cur.phase == TavernDicePhase.REROLL_OFFER) return
    val clamped = if (stake in TAVERN_DICE_STAKES) stake else 10
    session.activeTavernDice = cur.copy(
        stakeGold = clamped,
        phase = TavernDicePhase.CHOOSING_STAKE,
        headline = "Stake set to ${clamped}g. Roll when ready!",
    )
}

fun rollTavernDice(
    session: GameWorldSession,
    callbacks: SimulationCallbacks? = null,
) {
    val p = session.player
    val cur = session.activeTavernDice ?: startTavernDiceSession(session)
    if (cur.phase == TavernDicePhase.REROLL_OFFER) return

    val stake = cur.stakeGold.coerceIn(10, 60)
    if (p.gold < stake) {
        setStatus(session, "You need ${stake}g to wager on Crown & Bones.")
        session.activeTavernDice = cur.copy(
            headline = "Not enough Valenford gold (${p.gold}g / ${stake}g).",
        )
        return
    }

    p.gold -= stake
    val d1 = Random.nextInt(1, 7)
    val d2 = Random.nextInt(1, 7)
    val h1 = Random.nextInt(1, 7)
    val h2 = Random.nextInt(1, 7)
    sfx.diceRoll()

    val canReroll = hasTavernDiceRerollPerk(p)
    val nextState = cur.copy(
        stakeGold = stake,
        phase = if (canReroll) TavernDicePhase.REROLL_OFFER else TavernDicePhase.RESOLVED,
        playerDice = d1 to d2,
        houseDice = h1 to h2,
        rerollAvailable = canReroll,
        rerollUsed = false,
        lastNetGold = 0,
        lastOutcomeLabel = "",
        headline = if (canReroll) {
            "You rolled ${d1 + d2} ($d1 + $d2) vs House ${h1 + h2} — Tap a die to re-roll once or Stand!"
        } else {
            "Rolling Crown & Bones..."
        },
    )
    session.activeTavernDice = nextState
    if (!canReroll) {
        settleTavernDice(session, nextState, callbacks)
    }
}

fun rerollTavernDie(
    session: GameWorldSession,
    dieIndex: Int,
    callbacks: SimulationCallbacks? = null,
) {
    val cur = session.activeTavernDice ?: return
    if (cur.phase != TavernDicePhase.REROLL_OFFER || !cur.rerollAvailable || cur.rerollUsed) return
    val newVal = Random.nextInt(1, 7)
    val updatedDice = if (dieIndex == 0) newVal to cur.playerDice.second else cur.playerDice.first to newVal
    sfx.diceRoll()
    val updated = cur.copy(
        playerDice = updatedDice,
        rerollAvailable = false,
        rerollUsed = true,
    )
    settleTavernDice(session, updated, callbacks)
}

fun keepAndSettleTavernDice(
    session: GameWorldSession,
    callbacks: SimulationCallbacks? = null,
) {
    val cur = session.activeTavernDice ?: return
    if (cur.phase != TavernDicePhase.REROLL_OFFER) return
    settleTavernDice(session, cur.copy(rerollAvailable = false), callbacks)
}

private fun settleTavernDice(
    session: GameWorldSession,
    state: TavernDiceSessionState,
    callbacks: SimulationCallbacks?,
) {
    val p = session.player
    val pSum = state.playerDice.first + state.playerDice.second
    val hSum = state.houseDice.first + state.houseDice.second
    val isCrownRoll = state.playerDice.first == 6 && state.playerDice.second == 6
    val stake = state.stakeGold

    val (payout, netGold, label, colorHex, headline) = when {
        pSum > hSum -> {
            val totalPayout = if (isCrownRoll) (stake * 5) / 2 else stake * 2
            val net = totalPayout - stake
            val winTitle = if (isCrownRoll) "Crown Roll (12)! +${net}g" else "Victory! +${net}g"
            RollOutcome(
                payout = totalPayout,
                net = net,
                label = winTitle,
                colorHex = "#fde047",
                headline = "Your $pSum beats the house's $hSum! Won ${totalPayout}g (+${net}g profit).",
            )
        }
        pSum == hSum -> {
            RollOutcome(
                payout = stake,
                net = 0,
                label = "Stand-Off (Stake Returned)",
                colorHex = "#38bdf8",
                headline = "Tied at $pSum apiece — your ${stake}g stake slides safely back.",
            )
        }
        else -> {
            RollOutcome(
                payout = 0,
                net = -stake,
                label = "House Takes ${stake}g",
                colorHex = "#f87171",
                headline = "House's $hSum edges your $pSum. Better luck on the next cast.",
            )
        }
    }

    if (payout > 0) {
        p.gold += payout
    }

    var bonusNote = ""
    if (netGold > 0) {
        sfx.coin()
        p.tavernDiceLifetimeWins += 1
        if (p.tavernDiceWinsDay != session.dayCount) {
            p.tavernDiceWinsDay = session.dayCount
            p.tavernDiceWinsCount = 0
        }
        if (p.tavernDiceWinsCount < 3) {
            p.tavernDiceWinsCount += 1
            awardFame(session, 4, "winning at Crown & Bones")
            gainSkill(session, SkillId.MERCANTILE, 0.25, null, callbacks)
            bonusNote = " (+4 Fame, +Mercantile XP)"
        }
        setStatus(session, "Crown & Bones: $headline$bonusNote")
    } else {
        setStatus(session, "Crown & Bones: $headline")
    }

    session.activeTavernDice = state.copy(
        phase = TavernDicePhase.RESOLVED,
        lastNetGold = netGold,
        lastOutcomeLabel = label,
        lastOutcomeColorHex = colorHex,
        headline = "$headline$bonusNote",
    )
}

private data class RollOutcome(
    val payout: Int,
    val net: Int,
    val label: String,
    val colorHex: String,
    val headline: String,
)

fun bookTavernOrOutpostLodging(
    session: GameWorldSession,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    val p = session.player
    val isTavern = session.currentInterior == "interior_tavern" || session.currentZone == BiomeId.VALENFORD
    val perks = getCivicReputationPerks(p.reputation)
    val baseFee = if (isTavern) 15 else 10
    val fee = if (perks.freeInnStays) 0 else baseFee

    if (fee > 0 && p.gold < fee) {
        setStatus(session, "A private room costs ${fee}g (complimentary at Respected +10 Reputation).")
        return false
    }
    if (fee > 0) {
        p.gold -= fee
    }

    p.hp = p.maxHp
    p.mp = p.maxMp
    p.stamina = p.maxStamina
    p.rest = 100.0
    p.hunger = max(p.hunger, if (isTavern) 90.0 else 82.0)
    p.hydration = max(p.hydration, if (isTavern) 90.0 else 82.0)
    p.exposureWet = 0.0
    p.exposureCold = 0.0
    p.exposureHeat = 0.0

    val tier = if (isTavern) 3 else 2
    applyTieredRestBuff(session, tier = tier)
    gainSkill(session, SkillId.SURVIVAL, if (isTavern) 0.55 else 0.45, null, callbacks)

    var giftText = ""
    if (p.lastLodgingBonusDay < session.dayCount) {
        p.lastLodgingBonusDay = session.dayCount
        if (isTavern) {
            addInventoryItem(session, createItemFromTemplate("valenford_hearth_pie", 1))
            addInventoryItem(session, createItemFromTemplate("spiced_cider", 1))
            giftText = " + 1x Valenford Hearth Pie & Spiced Cider"
        } else {
            addInventoryItem(session, createItemFromTemplate("hearth_bread", 1))
            addInventoryItem(session, createItemFromTemplate("spring_waterskin", 1))
            giftText = " + 1x Hearthloaf & Spring Waterskin"
        }
    }

    sfx.heal()
    if (fee > 0) sfx.coin()
    val buffTag = if (isTavern) "Tavern-Rested (Tier III)" else "Outpost-Rested (Tier II)"
    spawnParticles(session, p.x, p.y, "#fde047", 18, 2.5)
    spawnFloatingText(session, p.x, p.y - 1.35, buffTag, "#fde047", 1.8)
    val costTag = if (fee == 0) "Complimentary Stay (${perks.civicTitle ?: "Respected"})" else "Paid ${fee}g"
    setStatus(session, "$costTag: Restored full vitals, cleared weather exposure & gained $buffTag$giftText!")
    return true
}

fun commissionMinstrelBallad(
    session: GameWorldSession,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    val p = session.player
    val perks = getCivicReputationPerks(p.reputation)
    val cost = if (perks.freeMinstrelSongs) 0 else 12
    if (cost > 0 && p.gold < cost) {
        setStatus(session, "Tipping for a full Hearthside Ballad takes ${cost}g (complimentary at Renowned +40 Reputation).")
        return false
    }
    if (cost > 0) {
        p.gold -= cost
    }

    p.activeBuffs.removeAll { it.kind == BuffKind.HEARTH_BALLAD }
    p.activeBuffs += TimedBuff(
        id = "buff_hearth_ballad",
        kind = BuffKind.HEARTH_BALLAD,
        label = "Hearthside Ballad",
        color = "#f472b6",
        remainingSec = 360.0,
        durationSec = 360.0,
        summary = "+12% Speed · +20% Stam/MP Regen · +8% Skill XP (6m)",
    )
    p.rest = min(100.0, p.rest + 18.0)
    p.mp = min(p.maxMp, p.mp + 20.0)
    p.stamina = min(p.maxStamina, p.stamina + 25.0)
    gainSkill(session, SkillId.SURVIVAL, 0.3, null, callbacks)

    sfx.skillUp()
    spawnParticles(session, p.x, p.y, "#f472b6", 16, 2.4)
    spawnFloatingText(session, p.x, p.y - 1.35, "Hearthside Ballad! (6m)", "#f472b6", 1.7)
    val feeNote = if (cost == 0) "Complimentary (${perks.civicTitle})" else "${cost}g tip"
    setStatus(session, "Minstrel plays a stirring Hearthside Ballad ($feeNote): +12% Speed, +20% Regen & +8% Skill XP for 6m!")
    return true
}

fun settleCivicRestitutionFine(session: GameWorldSession): Boolean {
    val p = session.player
    val fine = computeCivicRestitutionFine(p.reputation) + p.bountyGold
    if (p.reputation >= 0 && p.bountyGold <= 0) {
        setStatus(session, "Your standing with Valenford's Watch is already clear.")
        return false
    }
    if (p.gold < fine) {
        setStatus(session, "Settling your Watch fine & bounty requires ${fine}g (you have ${p.gold}g).")
        return false
    }
    p.gold -= fine
    p.bountyGold = 0
    p.crimeHeat = 0.0
    if (p.reputation < 0) p.reputation = 0
    session.activeWatchConfrontation = null
    for (zone in session.world.values) {
        for (npc in zone.npcs) {
            if (npc.role == NpcRole.GUARD || npc.role == NpcRole.RANGER) {
                npc.provoked = false
            }
        }
    }
    sfx.coin()
    sfx.resurrect()
    spawnParticles(session, p.x, p.y, "#34d399", 16, 2.4)
    spawnFloatingText(session, p.x, p.y - 1.35, "Watch Record Cleared!", "#34d399", 1.75)
    setStatus(session, "Paid ${fine}g restitution to Valenford's Watch — bounty erased and civic standing restored to Neutral (0)!")
    return true
}
