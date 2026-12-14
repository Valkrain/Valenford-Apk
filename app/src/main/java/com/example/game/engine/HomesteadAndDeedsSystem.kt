package com.example.game.engine

import com.example.game.audio.sfx
import com.example.game.data.*
import com.example.game.model.*
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Keeps Southeast Valenford Plot (`bldg_homestead`, x=194..204, y=205..217) and its
 * `interior_homestead` room synchronized with the player's current Camp/House tier,
 * unlocked yard decor, and built Homestead wings.
 */
fun syncHomesteadPlotAndInterior(session: GameWorldSession) {
    val p = session.player
    val valenford = session.world[BiomeId.VALENFORD] ?: return
    val bldg = valenford.buildings.firstOrNull { it.id == "bldg_homestead" }
    val interiorReady = bldg != null

    // 1. Update BuildingPortal display name based on tier
    if (bldg != null) {
        bldg.name = when {
            p.homesteadTier >= 3 -> "Grand Valenford Manor"
            p.homesteadTier == 2 -> "Valenford Timber Cottage"
            p.homesteadTier == 1 -> "Wayfarer Camp"
            else -> "Homestead Plot"
        }
        bldg.kind = when {
            p.homesteadTier >= 3 -> BuildingKind.MANOR
            p.homesteadTier == 2 -> BuildingKind.COTTAGE
            else -> BuildingKind.COTTAGE
        }
        bldg.discovered = p.homesteadTier > 0
    }

    // 2. Sync overworld camp & yard decor props on the Southeast plot (x=194..204, y=205..217)
    valenford.nodes.removeAll { it.id.startsWith("homestead_plot_") }

    // Deed sign is always present just beside the plot entrance
    val signLabel = when {
        p.homesteadTier >= 3 -> "Manor Architect Sign"
        p.homesteadTier == 2 -> "Cottage Architect Sign"
        p.homesteadTier == 1 -> "Camp Customization Sign"
        else -> "Claimable Camp Plot (60g / Craft)"
    }
    valenford.nodes += WorldNode(
        id = "homestead_plot_deed_sign",
        kind = NodeKind.HOMESTEAD_DEED_SIGN,
        name = signLabel,
        x = 195.8,
        y = 213.6,
        hp = 999.0,
        maxHp = 999.0,
        biome = BiomeId.VALENFORD,
        blocksMovement = false,
    )

    if (p.homesteadTier == 1) {
        // Stage 1 Wayfarer Camp functional yard nodes!
        valenford.nodes += WorldNode(
            id = "homestead_plot_camp_fire",
            kind = NodeKind.CAMPFIRE,
            name = "Camp Hearth Firepit",
            x = 199.6,
            y = 213.4,
            hp = 999.0,
            maxHp = 999.0,
            biome = BiomeId.VALENFORD,
            blocksMovement = false,
        )
        valenford.nodes += WorldNode(
            id = "homestead_plot_camp_bed",
            kind = NodeKind.REST_BED,
            name = "Camp Canvas Bedroll",
            x = 197.4,
            y = 211.8,
            hp = 999.0,
            maxHp = 999.0,
            biome = BiomeId.VALENFORD,
            blocksMovement = false,
        )
        valenford.nodes += WorldNode(
            id = "homestead_plot_camp_stash",
            kind = NodeKind.BANK_CHEST,
            name = "Camp Pack Stash",
            x = 200.6,
            y = 211.8,
            hp = 999.0,
            maxHp = 999.0,
            biome = BiomeId.VALENFORD,
            blocksMovement = false,
        )
    }

    if (p.homesteadTier >= 1) {
        if ("lantern" in p.campDecorUnlocked) {
            valenford.nodes += WorldNode(
                id = "homestead_plot_decor_lantern",
                kind = NodeKind.LANTERN,
                name = "Brass Yard Lantern",
                x = 200.8,
                y = 213.6,
                hp = 999.0,
                maxHp = 999.0,
                biome = BiomeId.VALENFORD,
                blocksMovement = false,
            )
        }
        if ("planter" in p.campDecorUnlocked) {
            valenford.nodes += WorldNode(
                id = "homestead_plot_decor_planter",
                kind = NodeKind.DECOR_FLOWERBED,
                name = "Moonleaf Planter Box",
                x = 195.8,
                y = 211.2,
                hp = 999.0,
                maxHp = 999.0,
                biome = BiomeId.VALENFORD,
                blocksMovement = false,
            )
        }
        if ("bench" in p.campDecorUnlocked) {
            valenford.nodes += WorldNode(
                id = "homestead_plot_decor_bench",
                kind = NodeKind.DECOR_BENCH,
                name = "Carved Timber Bench",
                x = 201.4,
                y = 212.4,
                hp = 999.0,
                maxHp = 999.0,
                biome = BiomeId.VALENFORD,
                blocksMovement = false,
            )
        }
        if ("barrels" in p.campDecorUnlocked) {
            valenford.nodes += WorldNode(
                id = "homestead_plot_decor_barrels",
                kind = NodeKind.DECOR_BARRELS,
                name = "Supply Casks",
                x = 195.6,
                y = 210.0,
                hp = 999.0,
                maxHp = 999.0,
                biome = BiomeId.VALENFORD,
                blocksMovement = false,
            )
        }
        if ("banner" in p.campDecorUnlocked) {
            valenford.nodes += WorldNode(
                id = "homestead_plot_decor_banner",
                kind = NodeKind.DECOR_SIGNPOST,
                name = "Heraldic Pennant",
                x = 201.5,
                y = 210.4,
                hp = 999.0,
                maxHp = 999.0,
                biome = BiomeId.VALENFORD,
                blocksMovement = false,
            )
        }
    }

    // 3. Sync `interior_homestead` room props for Tier 2 & Tier 3
    if (interiorReady) {
        valenford.nodes.removeAll { it.interiorId == "interior_homestead" }
        valenford.nodes += WorldNode(
            id = "homestead_int_bed",
            kind = NodeKind.REST_BED,
            name = if (p.homesteadTier >= 3) "Master Canopy Bed" else "Cottage Feather Bed",
            x = 2.6,
            y = 3.0,
            hp = 999.0,
            maxHp = 999.0,
            biome = BiomeId.VALENFORD,
            interiorId = "interior_homestead",
            blocksMovement = false,
        )
        valenford.nodes += WorldNode(
            id = "homestead_int_architect",
            kind = NodeKind.HOMESTEAD_DEED_SIGN,
            name = "Architect's Blueprint Desk",
            x = 7.0,
            y = 2.6,
            hp = 999.0,
            maxHp = 999.0,
            biome = BiomeId.VALENFORD,
            interiorId = "interior_homestead",
            blocksMovement = false,
        )
        valenford.nodes += WorldNode(
            id = "homestead_int_lantern",
            kind = NodeKind.LANTERN,
            name = "Homestead Hearth Brazier",
            x = 10.6,
            y = 3.0,
            hp = 999.0,
            maxHp = 999.0,
            biome = BiomeId.VALENFORD,
            interiorId = "interior_homestead",
            blocksMovement = false,
        )
        if (HomesteadWing.HEARTH.wire in p.homesteadUpgrades) {
            valenford.nodes += WorldNode(
                id = "homestead_int_hearth",
                kind = NodeKind.COOKING_HEARTH,
                name = "Homestead Hearth & Oven",
                x = 11.2,
                y = 5.4,
                hp = 999.0,
                maxHp = 999.0,
                biome = BiomeId.VALENFORD,
                interiorId = "interior_homestead",
                blocksMovement = false,
            )
        }
        if (HomesteadWing.ALCHEMY.wire in p.homesteadUpgrades) {
            valenford.nodes += WorldNode(
                id = "homestead_int_alchemy",
                kind = NodeKind.ALCHEMY_TABLE,
                name = "Private Alchemist Study",
                x = 2.6,
                y = 6.2,
                hp = 999.0,
                maxHp = 999.0,
                biome = BiomeId.VALENFORD,
                interiorId = "interior_homestead",
                blocksMovement = false,
            )
            valenford.nodes += WorldNode(
                id = "homestead_int_basin",
                kind = NodeKind.WATER_BASIN,
                name = "Spring Cistern Basin",
                x = 4.6,
                y = 2.6,
                hp = 999.0,
                maxHp = 999.0,
                biome = BiomeId.VALENFORD,
                interiorId = "interior_homestead",
                blocksMovement = false,
            )
        }
        if (HomesteadWing.FORGE.wire in p.homesteadUpgrades) {
            valenford.nodes += WorldNode(
                id = "homestead_int_forge",
                kind = NodeKind.ANVIL_FORGE,
                name = "Homestead Master Anvil",
                x = 11.2,
                y = 7.6,
                hp = 999.0,
                maxHp = 999.0,
                biome = BiomeId.VALENFORD,
                interiorId = "interior_homestead",
                blocksMovement = false,
            )
            valenford.nodes += WorldNode(
                id = "homestead_int_bench",
                kind = NodeKind.CRAFTING_BENCH,
                name = "Artisan Joinery Bench",
                x = 9.0,
                y = 7.6,
                hp = 999.0,
                maxHp = 999.0,
                biome = BiomeId.VALENFORD,
                interiorId = "interior_homestead",
                blocksMovement = false,
            )
        }
        if (HomesteadWing.TROPHY_VAULT.wire in p.homesteadUpgrades) {
            valenford.nodes += WorldNode(
                id = "homestead_int_bank",
                kind = NodeKind.BANK_CHEST,
                name = "Private Vault Chest",
                x = 5.2,
                y = 7.6,
                hp = 999.0,
                maxHp = 999.0,
                biome = BiomeId.VALENFORD,
                interiorId = "interior_homestead",
                blocksMovement = false,
            )
            valenford.nodes += WorldNode(
                id = "homestead_int_trophy_rack",
                kind = NodeKind.HOMESTEAD_TROPHY_RACK,
                name = "Hall of Boss Trophies",
                x = 9.0,
                y = 2.6,
                hp = 999.0,
                maxHp = 999.0,
                biome = BiomeId.VALENFORD,
                interiorId = "interior_homestead",
                blocksMovement = false,
            )
        }
        if (HomesteadWing.COMPANION_GARDEN.wire in p.homesteadUpgrades) {
            valenford.nodes += WorldNode(
                id = "homestead_int_bookcase",
                kind = NodeKind.BOOKSHELF,
                name = "Estate Study & Codex",
                x = 2.6,
                y = 8.4,
                hp = 999.0,
                maxHp = 999.0,
                biome = BiomeId.VALENFORD,
                interiorId = "interior_homestead",
                loreBookId = "book_valenford_founding",
                blocksMovement = false,
            )
        }
    }

    session.rebuildBlockedNodeGridsForZone(BiomeId.VALENFORD)
    session.rebuildPartition(BiomeId.VALENFORD)
    session.worldTileChunkDirty = true
    session.minimapNeedsRebuild = true
}

fun claimOrUpgradeHomesteadTier(
    session: GameWorldSession,
    useCrafting: Boolean,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    val p = session.player
    val nextTier = (p.homesteadTier + 1).coerceIn(1, 3)
    if (p.homesteadTier >= 3) {
        setStatus(session, "Your Grand Valenford Manor is already at maximum architectural tier!")
        return false
    }
    val cost = HOMESTEAD_TIER_COSTS[nextTier] ?: return false

    if (useCrafting) {
        val sk = p.skills[cost.requiredSkill] ?: 0.0
        if (sk < cost.minSkill) {
            setStatus(session, "Crafting ${cost.title} requires ${getSkillDisplayName(cost.requiredSkill)} ${cost.minSkill.toInt()}+ (currently ${sk.toInt()}).")
            return false
        }
        val allowBank = p.homesteadTier >= 1 || hypotToHomestead(p) <= 10.0
        for (req in cost.craftMaterials) {
            if (getAvailableResourceQty(p, req.templateId, allowBank) < req.quantity) {
                setStatus(session, "Missing materials: need ${req.quantity}x ${getItemDisplayName(req.templateId)}.")
                return false
            }
        }
        for (req in cost.craftMaterials) {
            consumeCraftingResourceQty(p, req.templateId, req.quantity, allowBank)
        }
        gainSkill(session, cost.requiredSkill, 1.8 + nextTier * 0.6, cost.minSkill, callbacks)
    } else {
        if (p.gold < cost.goldCost) {
            setStatus(session, "Need ${cost.goldCost}g to commission ${cost.title} (or switch to Craft Materials).")
            return false
        }
        p.gold -= cost.goldCost
    }

    p.homesteadTier = nextTier
    if (nextTier == 2 && p.houseMaterial.minTier > 2) {
        p.houseMaterial = HouseMaterial.TIMBER_THATCH
    }
    syncHomesteadPlotAndInterior(session)
    awardFame(session, nextTier * 20, cost.title)
    p.reputation += nextTier * 4
    sfx.skillUp()
    spawnParticles(session, p.x, p.y, "#fbbf24", 24, 3.2)
    spawnFloatingText(session, p.x, p.y - 1.5, "${cost.title}!", "#fbbf24", 2.2)
    setStatus(session, "${cost.title} complete! Customize style, colors & decor anytime from your Homestead Builder.")
    return true
}

private fun hypotToHomestead(p: PlayerState): Double =
    kotlin.math.hypot(p.x - 198.0, p.y - 213.0)

fun customizeHomesteadVisuals(
    session: GameWorldSession,
    campStyle: CampStyle? = null,
    houseMaterial: HouseMaterial? = null,
    primaryColor: String? = null,
    roofColor: String? = null,
    accentColor: String? = null,
) {
    val p = session.player
    if (p.homesteadTier < 1) {
        setStatus(session, "Claim your Wayfarer Camp first before customizing its appearance.")
        return
    }
    campStyle?.let { p.campStyle = it }
    houseMaterial?.let { mat ->
        if (p.homesteadTier >= mat.minTier) {
            p.houseMaterial = mat
        } else {
            setStatus(session, "${mat.label} requires Homestead Tier ${mat.minTier} (Grand Manor).")
            return
        }
    }
    primaryColor?.let { p.homesteadPrimaryColor = it }
    roofColor?.let { p.homesteadRoofColor = it }
    accentColor?.let { p.homesteadAccentColor = it }
    session.worldTileChunkDirty = true
    session.minimapNeedsRebuild = true
    sfx.click()
    setStatus(session, "Updated Homestead visual style and pigment palette!")
}

fun unlockCampDecorOption(
    session: GameWorldSession,
    decorId: String,
    useCrafting: Boolean,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    val p = session.player
    if (p.homesteadTier < 1) {
        setStatus(session, "Claim your Wayfarer Camp first before placing yard decor.")
        return false
    }
    if (decorId in p.campDecorUnlocked) {
        setStatus(session, "That yard decor is already placed on your plot.")
        return false
    }
    val def = CAMP_DECOR_OPTIONS.firstOrNull { it.id == decorId } ?: return false
    if (useCrafting) {
        val allowBank = true
        for (req in def.craftItems) {
            if (getAvailableResourceQty(p, req.templateId, allowBank) < req.quantity) {
                setStatus(session, "Need ${req.quantity}x ${getItemDisplayName(req.templateId)} to craft ${def.label}.")
                return false
            }
        }
        for (req in def.craftItems) {
            consumeCraftingResourceQty(p, req.templateId, req.quantity, allowBank)
        }
        gainSkill(session, SkillId.LUMBERJACKING, 0.75, null, callbacks)
    } else {
        if (p.gold < def.goldCost) {
            setStatus(session, "Need ${def.goldCost}g for ${def.label}.")
            return false
        }
        p.gold -= def.goldCost
    }
    p.campDecorUnlocked += def.id
    syncHomesteadPlotAndInterior(session)
    sfx.forge()
    setStatus(session, "Placed ${def.label} in your Valenford camp/homestead yard!")
    return true
}

fun buildHomesteadWing(
    session: GameWorldSession,
    wing: HomesteadWing,
    useCrafting: Boolean,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    val p = session.player
    if (p.homesteadTier < wing.minTier) {
        setStatus(session, "${wing.label} requires Homestead Tier ${wing.minTier} (${if (wing.minTier >= 3) "Grand Manor" else "Timber Cottage"}). Expand your camp first!")
        return false
    }
    if (wing.wire in p.homesteadUpgrades) {
        setStatus(session, "${wing.label} is already built.")
        return false
    }
    val def = HOMESTEAD_UPGRADE_DEFS.firstOrNull { it.wing == wing } ?: return false
    if (useCrafting) {
        val sk = p.skills[def.craftSkill] ?: 0.0
        if (sk < def.minSkill) {
            setStatus(session, "Crafting ${wing.label} requires ${getSkillDisplayName(def.craftSkill)} ${def.minSkill.toInt()}+.")
            return false
        }
        for (req in def.craftMaterials) {
            if (getAvailableResourceQty(p, req.templateId, true) < req.quantity) {
                setStatus(session, "Need ${req.quantity}x ${getItemDisplayName(req.templateId)} for ${wing.label}.")
                return false
            }
        }
        for (req in def.craftMaterials) {
            consumeCraftingResourceQty(p, req.templateId, req.quantity, true)
        }
        gainSkill(session, def.craftSkill, 1.5, def.minSkill, callbacks)
    } else {
        if (p.gold < def.goldCost) {
            setStatus(session, "Need ${def.goldCost}g to build ${wing.label}.")
            return false
        }
        p.gold -= def.goldCost
    }

    p.homesteadUpgrades += wing.wire
    syncHomesteadPlotAndInterior(session)
    awardFame(session, 18, "building ${wing.label}")
    sfx.skillUp()
    spawnFloatingText(session, p.x, p.y - 1.4, "Built: ${wing.label}!", "#34d399", 2.0)
    setStatus(session, "Constructed ${wing.label} inside your Valenford Homestead!")
    return true
}

fun restAtPlayerHomestead(
    session: GameWorldSession,
    callbacks: SimulationCallbacks? = null,
) {
    val p = session.player
    p.hp = p.maxHp
    p.mp = p.maxMp
    p.stamina = p.maxStamina
    p.hunger = min(100.0, max(p.hunger, if (HomesteadWing.HEARTH.wire in p.homesteadUpgrades) 100.0 else 85.0))
    p.hydration = min(100.0, max(p.hydration, 88.0))
    p.rest = 100.0
    p.exposureWet = 0.0
    p.exposureCold = 0.0
    p.exposureHeat = 0.0

    p.activeBuffs.removeAll { it.kind == BuffKind.HOMESTEAD_COMFORT }
    val tier = p.homesteadTier.coerceAtLeast(1)
    p.activeBuffs += TimedBuff(
        id = "buff_homestead_comfort",
        kind = BuffKind.HOMESTEAD_COMFORT,
        label = if (tier >= 3) "Grand Manor Rest" else if (tier == 2) "Hearth & Timber Rest" else "Camp Hearth Rest",
        color = "#fb923c",
        remainingSec = 360.0 + tier * 90.0,
        durationSec = 360.0 + tier * 90.0,
        summary = "+${8 + tier * 4} Max HP, +15% Stam/Mana Regen & +${10 + tier * 5}% Gather/XP (${(6 + tier * 1.5).toInt()}m)",
    )

    if (HomesteadWing.COMPANION_GARDEN.wire in p.homesteadUpgrades) {
        for (c in p.companions) {
            c.hp = c.maxHp
        }
    }

    sfx.heal()
    spawnParticles(session, p.x, p.y, "#fb923c", 16, 2.5)
    spawnFloatingText(session, p.x, p.y - 1.35, "Home Rested!", "#fb923c", 1.8)
    setStatus(session, "Rested soundly at your own Valenford homestead — full vitals & Homestead Comfort buff!")
}

fun claimHeroicDeed(
    session: GameWorldSession,
    deedId: String,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    val p = session.player
    if (deedId in p.claimedDeeds) return false
    val entry = evaluateHeroicDeeds(session).firstOrNull { it.def.id == deedId } ?: return false
    if (!entry.completed) {
        setStatus(session, "${entry.def.title} is not yet complete (${entry.progress}/${entry.def.goal}).")
        return false
    }

    p.claimedDeeds += deedId
    p.gold += entry.def.rewardGold
    p.reputation += entry.def.rewardRep
    awardFame(session, entry.def.rewardFame, "completing Deed: ${entry.def.title}")
    sfx.skillUp()
    spawnParticles(session, p.x, p.y, entry.def.accentHex, 20, 2.8)
    spawnFloatingText(session, p.x, p.y - 1.5, "Deed Claimed: ${entry.def.title}!", entry.def.accentHex, 2.0)
    setStatus(
        session,
        "Grandmaster Deed Claimed: ${entry.def.title} (+${entry.def.rewardGold}g, +${entry.def.rewardFame} Fame, Passive: ${entry.def.perkSummary})!",
    )
    return true
}
