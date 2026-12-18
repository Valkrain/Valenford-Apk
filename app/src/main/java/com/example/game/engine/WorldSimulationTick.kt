package com.example.game.engine

import com.example.game.audio.CreatureAudioEvent
import com.example.game.audio.MusicContext
import com.example.game.audio.VoiceEmotion
import com.example.game.audio.sfx
import com.example.game.data.*
import com.example.game.model.*
import com.example.game.storage.SaveRepository
import com.example.game.world.BIOME_META
import com.example.game.world.BIOME_ORDER
import com.example.game.world.MAP_SIZE
import com.example.game.world.PLAYER_SPAWN
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

data class ProximitySnapshot(
    val nearNpc: NPC? = null,
    val nearForge: Boolean = false,
    val nearAnvilOrBank: Boolean = false,
    val stationContext: CraftingStationContext = CraftingStationContext(),
    val nearChest: WorldNode? = null,
    val nearShrine: WorldNode? = null,
    val nearWaystone: WorldNode? = null,
    val nearResourceNode: WorldNode? = null,
    val nearBrazier: WorldNode? = null,
    val nearStation: WorldNode? = null,
    val nearWaterBasin: WorldNode? = null,
    val nearLoreBook: WorldNode? = null,
    val nearSupplyChest: WorldNode? = null,
    val nearDiceTable: WorldNode? = null,
    val nearDungeonMechanism: WorldNode? = null,
    val nearRestBed: WorldNode? = null,
    val nearRiftObelisk: WorldNode? = null,
    val nearArenaTotem: WorldNode? = null,
    val nearFestivalShrine: WorldNode? = null,
    val nearHomesteadSign: WorldNode? = null,
    val nearBuildingDoor: BuildingPortal? = null,
    val atExitDoor: Boolean = false,
    val nearPortal: ZonePortal? = null,
    val nearCorpse: PlayerCorpse? = null,
    val nearTreasureClue: TreasureMapClue? = null,
    val nearFriendlyCreature: Enemy? = null,
    val canFishHere: Boolean = false,
    val canTameTarget: Enemy? = null,
    val nearWater: Boolean = false,
    val lockedEnemy: Enemy? = null,
    val primaryInteractLabel: String? = null,
)

data class PlayerInputVector(
    val dx: Double = 0.0,
    val dy: Double = 0.0,
)

fun stepSimulation(
    session: GameWorldSession,
    dt: Double,
    nowMs: Long,
    inputVec: PlayerInputVector,
    nightSightSetting: Boolean = false,
    callbacks: SimulationCallbacks? = null,
    barkFrequency: BarkFrequency = BarkFrequency.BALANCED,
    freezeTime: Boolean = false,
): ProximitySnapshot {
    val p = session.player
    val zone = session.getZone()
    val currentMap = session.getActiveMap()
    val currentBuilding = session.getCurrentBuilding()

    session.statusAge += dt
    session.worldTimeSec += dt

    // 1. Day/Night, Season & Weather Clocks
    val prevTod = session.timeOfDay
    session.timeOfDay = (session.timeOfDay + dt / DAY_CYCLE_SECONDS) % 1.0
    if (session.timeOfDay < prevTod) {
        val prevSeason = getSeasonForDay(session.dayCount)
        session.dayCount += 1
        val newSeason = getSeasonForDay(session.dayCount)
        if (newSeason != prevSeason) {
            spawnFloatingText(session, p.x, p.y - 1.5, "${newSeason.label} Arrives!", newSeason.accentHex, 2.2)
            setStatus(session, "Season shifted to ${newSeason.label}: ${getSeasonalCreatureFlavor(newSeason, session.currentZone)}")
        }
    }
    if (session.lastTravelerRefreshDay != session.dayCount || session.lastTravelerRefreshBiome != session.currentZone) {
        ensureLoreShrinesInSession(session)
        syncTravelingNpcsForActiveZone(session)
    }
    if (session.activeHomesteadPlacement != null) {
        updateHomesteadPlacementPreview(session)
    }
    val dayInfo = getDayPhaseInfo(session.timeOfDay)
    val isDarkHours = dayInfo.darkness > 0.35

    session.weatherTimer -= dt
    if (session.weatherTimer <= 0.0) {
        val season = getSeasonForDay(session.dayCount)
        val nextW = rollSeasonalNextWeather(session.currentZone, session.weather, dayInfo.phase, season)
        session.weatherTimer = rollWeatherDuration(session.currentZone, nextW)
        if (nextW != session.weather) {
            session.weather = nextW
            val meta = getBiomeWeatherMeta(session.currentZone, nextW)
            setStatus(session, "${season.label} weather shifted: ${meta.label} — ${meta.hint}")
        }
    }

    // Buff expiry
    if (p.activeBuffs.isNotEmpty()) {
        val iter = p.activeBuffs.iterator()
        while (iter.hasNext()) {
            val b = iter.next()
            b.remainingSec -= dt
            if (b.remainingSec <= 0.0) iter.remove()
        }
    }

    val buffs = getEffectiveBuffModifiers(p.activeBuffs, isDarkHours)
    val encumbrance = getEncumbranceInfo(getInventoryWeight(p.inventory), getPlayerMaxCarryWeight(p).toDouble(), p.skills[SkillId.ATHLETICS] ?: 0.0)

    // Weather exposure, gear insulation & gathering streak timer tick
    tickWeatherExposureAndInsulation(session, dt, buffs, isDarkHours, nowMs)

    // 2. Cooldowns & Martial Combat Timers / Statuses
    if (p.attackTimer > 0.0) p.attackTimer = max(0.0, p.attackTimer - dt)
    if (p.attackCooldown > 0.0) p.attackCooldown = max(0.0, p.attackCooldown - dt)
    if (p.dodgeTimer > 0.0) p.dodgeTimer = max(0.0, p.dodgeTimer - dt)
    if (p.dodgeCooldown > 0.0) p.dodgeCooldown = max(0.0, p.dodgeCooldown - dt)
    if (p.invulnTimer > 0.0) p.invulnTimer = max(0.0, p.invulnTimer - dt)
    if (p.hitFlash > 0.0) p.hitFlash = max(0.0, p.hitFlash - dt)
    if (p.spyglassCooldownSec > 0.0) p.spyglassCooldownSec = max(0.0, p.spyglassCooldownSec - dt)
    if (session.spyglassPulses.isNotEmpty()) {
        val spIter = session.spyglassPulses.iterator()
        while (spIter.hasNext()) {
            val sp = spIter.next()
            sp.elapsed += dt
            if (sp.elapsed >= sp.duration) spIter.remove()
        }
    }
    tickMartialCombatTimersAndStatuses(session, dt, buffs, callbacks)
    tickArtificerConstructAndWard(session, dt, callbacks)
    tickGroundTelegraphs(session, dt, buffs, callbacks)
    tickDungeonMechanismsAndTraps(session, dt, buffs, callbacks)
    tickRiftTrialAffixes(session, dt, buffs, callbacks)
    tickArenaSession(session, dt)
    stepStealthAndCrimeTick(session, dt, dayInfo, callbacks)

    // Fishing wait / bite loop
    if (session.fishingPhase == "waiting") {
        session.fishingTimer -= dt
        if (session.fishingTimer <= 0.0) {
            session.fishingPhase = "bite"
            session.fishingBiteWindow = 2.8
            sfx.splash(calcAudioPan(session.fishingSpotX, p.x))
            spawnParticles(session, session.fishingSpotX, session.fishingSpotY, "#fbbf24", 10, 2.1)
            spawnFloatingText(session, session.fishingSpotX, session.fishingSpotY - 0.7, "BITE! Tap Reel!", "#fbbf24", 2.0)
            setStatus(session, "A catch tugs the line! Tap Fish / Reel now!")
        }
    } else if (session.fishingPhase == "bite") {
        session.fishingBiteWindow -= dt
        if (session.fishingBiteWindow <= 0.0) {
            session.fishingPhase = "idle"
            setStatus(session, "The catch slipped off the hook!")
        }
    }

    // 3. Movement
    var mx = inputVec.dx
    var my = inputVec.dy
    if (abs(mx) > 0.05 || abs(my) > 0.05) {
        p.targetX = null
        p.targetY = null
        session.autoMarchActive = false
    } else if (session.autoMarchActive) {
        val (fx, fy) = when (p.facing) {
            Direction.N -> 0.0 to -1.0
            Direction.S -> 0.0 to 1.0
            Direction.E -> 1.0 to 0.0
            Direction.W -> -1.0 to 0.0
            Direction.NE -> 0.707 to -0.707
            Direction.NW -> -0.707 to -0.707
            Direction.SE -> 0.707 to 0.707
            Direction.SW -> -0.707 to 0.707
        }
        mx = fx; my = fy
    } else if (p.targetX != null && p.targetY != null) {
        val tx = p.targetX!!
        val ty = p.targetY!!
        val dx = tx - p.x
        val dy = ty - p.y
        val dist = hypot(dx, dy)
        if (dist <= 0.22) {
            p.targetX = null
            p.targetY = null
        } else {
            mx = dx / dist
            my = dy / dist
        }
    }

    val mag = hypot(mx, my)
    if (mag > 1.0) {
        mx /= mag
        my /= mag
    }

    if (session.dodgeTapReady && p.dodgeTimer > 0.0) {
        mx = session.dodgeTapX
        my = session.dodgeTapY
    } else if (p.dodgeTimer <= 0.0) {
        session.dodgeTapReady = false
    }

    val athleticsSkill = p.skills[SkillId.ATHLETICS] ?: 0.0
    val stormPenalty = if (session.weather == WeatherKind.STORM && session.currentInterior == null && p.equipment[EquipSlot.CLOAK] == null && !buffs.fireImmune) 0.88 else 1.0
    val baseSpeed = 4.6 + athleticsSkill * 0.022
    val dodgeMult = if (p.dodgeTimer > 0.0) 2.4 else 1.0
    val spiritMult = if (p.isDead) 1.25 else 1.0
    val staggerSlow = if (hasCombatStatus(p.statusEffects, CombatStatusKind.STAGGER)) 0.65 else 1.0
    val drawSlow = if (p.bowDrawing) 0.72 else 1.0
    val sneakMult = if (session.isSneaking && p.dodgeTimer <= 0.0) {
        computeStealthSpeedMultiplier(p, session.stealthSmokeTimerSec > 0.0)
    } else 1.0
    val setBonuses = getEffectiveSetBonuses(p)
    val augTotals = getPlayerEquippedAugmentTotals(p)
    val speed = baseSpeed * buffs.speedMult * setBonuses.speedMult * (1.0 + augTotals.speedBonus) * encumbrance.moveMult * stormPenalty * dodgeMult * spiritMult * staggerSlow * drawSlow * sneakMult

    val moving = mag > 0.04 || p.dodgeTimer > 0.0
    if (moving) {
        if (session.fishingPhase != "idle" && hypot(mx, my) > 0.25 && p.dodgeTimer <= 0.0) {
            session.fishingPhase = "idle"
        }
        val stepX = mx * speed * dt
        val stepY = my * speed * dt
        val nextX = p.x + stepX
        val nextY = p.y + stepY

        if (isWalkableInMap(session, currentMap, nextX, nextY, session.currentInterior)) {
            p.x = nextX
            p.y = nextY
        } else {
            if (isWalkableInMap(session, currentMap, nextX, p.y, session.currentInterior)) {
                p.x = nextX
            } else if (isWalkableInMap(session, currentMap, p.x, nextY, session.currentInterior)) {
                p.y = nextY
            } else if (p.targetX != null) {
                p.targetX = null
                p.targetY = null
            }
        }

        if (abs(mx) >= abs(my)) {
            p.facing = if (mx >= 0) Direction.E else Direction.W
        } else {
            p.facing = if (my >= 0) Direction.S else Direction.N
        }

        p.walkCycle += dt * speed * 2.1
        p.moveBlend = min(1.0, p.moveBlend + dt * 9.0)

        session.stepAccumulator += dt * speed
        if (session.stepAccumulator >= 1.6) {
            session.stepAccumulator = 0.0
            val curTile = currentMap.tiles.getOrNull(p.y.roundToInt())?.getOrNull(p.x.roundToInt()) ?: TileType.GRASS
            sfx.step(curTile.wire, p.isDead)
        }
        session.walkXpAccumulator += dt
        if (session.walkXpAccumulator >= 2.2) {
            session.walkXpAccumulator = 0.0
            gainSkill(session, SkillId.ATHLETICS, 0.14, null, callbacks)
        }
    } else {
        p.moveBlend = max(0.0, p.moveBlend - dt * 8.0)
    }

    // 4. Fog-of-War & Landmarks (Overworld)
    if (session.currentInterior == null) {
        val tx = p.x.roundToInt()
        val ty = p.y.roundToInt()
        if (tx != session.lastRevealX || ty != session.lastRevealY || session.lastRevealZone != session.currentZone) {
            val prevX = session.lastRevealX
            val prevY = session.lastRevealY
            session.lastRevealX = tx
            session.lastRevealY = ty
            session.lastRevealZone = session.currentZone

            val exploredGrid = session.exploredByZone.getOrPut(session.currentZone) { SaveRepository.createEmptyExplored() }
            val cartSkill = p.skills[SkillId.CARTOGRAPHY] ?: 0.0
            val cartoGear = getCartographyGearBonuses(p, session.currentZone)
            val revealRad = getCartographyRevealRadius(cartSkill) + cartoGear.revealRadiusBonus
            val changed = revealAround(zone, exploredGrid, tx, ty, revealRad)
            if (changed) {
                session.minimapNeedsRebuild = true
                session.exploredRleCache.remove(session.currentZone)
                if (prevX != -999 && hypot((tx - prevX).toDouble(), (ty - prevY).toDouble()) >= 6.0) {
                    gainSkill(session, SkillId.CARTOGRAPHY, 0.14 * cartoGear.cartoXpMult, null, callbacks)
                }
                if (nowMs - session.lastSurveyFindAt > 300_000L &&
                    session.lastCartographyEventDay < session.dayCount &&
                    session.lastRandomEventDay < session.dayCount &&
                    session.currentZone != BiomeId.VALENFORD &&
                    !p.isDead
                ) {
                    val drop = rollExplorationEventDrop(session.currentZone, cartSkill, dayInfo.phase)
                    if (drop != null) {
                        session.lastSurveyFindAt = nowMs
                        session.lastCartographyEventDay = session.dayCount
                        session.lastRandomEventDay = session.dayCount
                        session.scheduledEventTod = -1.0
                        val scaledGold = (drop.gold * p.difficulty.goldBonusMult).roundToInt()
                        p.gold += scaledGold
                        drop.items.forEach { addInventoryItem(session, it) }
                        spawnFloatingText(session, p.x, p.y - 1.3, "Survey Find: ${drop.label}!", drop.colorHex, 1.8)
                        setStatus(session, "Cartography Survey! Uncovered ${drop.label} (+${scaledGold}g).")
                        sfx.chest()
                    }
                }
            }

            // Landmarks, Buildings & Secrets
            val senseRad = getCartographySecretSenseRange(cartSkill) + cartoGear.spyglassRadiusBonus / 2
            for (lm in zone.landmarks) {
                if (!lm.discovered) {
                    val d = hypot(lm.x - p.x, lm.y - p.y)
                    val triggerRad = if (lm.isSecret) senseRad.toDouble() else lm.radius.toDouble()
                    if (d <= triggerRad) {
                        lm.discovered = true
                        gainSkill(session, SkillId.CARTOGRAPHY, (if (lm.isSecret) 1.4 else 0.7) * cartoGear.cartoXpMult, null, callbacks)
                        awardFame(session, if (lm.isSecret) 18 else 8, "discovering ${lm.name}")
                        sfx.landmark()
                        spawnFloatingText(session, p.x, p.y - 1.4, "Discovered: ${lm.name}!", "#fbbf24", 2.0)
                        setStatus(session, "Landmark Discovered: ${lm.name}!")
                    }
                }
            }
            for (b in zone.buildings) {
                if (!b.discovered) {
                    val bRad = when {
                        b.isSecret -> senseRad.toDouble()
                        b.isMinorSite -> 12.0
                        else -> 9.0
                    }
                    if (hypot(b.doorX - p.x, b.doorY - p.y) <= bRad) {
                        discoverStructureAndChronicle(session, b, entered = false, callbacks)
                    }
                }
            }
            checkRiddleLandmarkProximity(session, callbacks)
        }
    }

    // 5. Auto-Transition Building Exit / Overworld Portals when walking straight into them
    if (currentBuilding != null && hypot(currentBuilding.exitDoorX - p.x, currentBuilding.exitDoorY - p.y) <= 0.85 && my > 0.25) {
        exitBuilding(session)
    } else if (session.currentInterior == null) {
        val hitPortal = zone.portals.firstOrNull { hypot(it.x - p.x, it.y - p.y) <= 1.15 }
        if (hitPortal != null) {
            travelViaPortal(session, hitPortal)
        }
    }

    // 6. Auto-Gather / Hold Attack / Buffered Attack
    if (!p.isDead && p.attackCooldown <= 0.0) {
        if (session.autoGatherTargetNodeId != null) {
            val gNode = session.getActiveNodes().firstOrNull { it.id == session.autoGatherTargetNodeId && it.respawnTimer <= 0.0 }
            if (gNode != null && hypot(gNode.x - p.x, gNode.y - p.y) <= 2.4) {
                p.facing = computeFacingToward(p.x, p.y, gNode.x, gNode.y)
                p.actionKind = ActionKind.GATHER
                p.attackTimer = 0.24
                p.actionDuration = 0.24
                p.attackCooldown = computeAutoGatherCooldown(p, gNode)
                harvestNode(session, gNode, callbacks)
            } else {
                session.autoGatherTargetNodeId = null
            }
        } else if (session.bufferedAttack || (session.isHoldingAttack && !p.bowDrawing && p.equipment[EquipSlot.WEAPON]?.visuals?.archetype != ItemArchetype.BOW)) {
            session.bufferedAttack = false
            performMeleeAttack(session, false, callbacks)
        }
    }

    // 7. Vitals & Survival Drain / Regen
    if (!p.isDead) {
        p.hunger = max(0.0, p.hunger - dt * 0.065)
        p.hydration = max(0.0, p.hydration - dt * 0.085)
        p.rest = max(0.0, p.rest - dt * 0.055)

        val wellKept = p.hunger >= 60.0 && p.hydration >= 60.0 && p.rest >= 60.0
        val survMult = if (wellKept) 1.25 else if (p.hunger < 15.0 || p.hydration < 15.0) 0.4 else 0.9

        val sanctuaryHeal = if (session.currentZone == BiomeId.VALENFORD && hypot(p.x - 190.0, p.y - 190.0) <= 16.0) 1.8 else 0.0
        val activeCompBonus = getCombinedCompanionPlayerBonuses(getActiveCompanions(p))
        val compRegen = activeCompBonus.hpRegenBonus
        val gearMagicTotal = p.equipment.values.sumOf { it.magicBonus ?: 0 } + augTotals.magicBonus
        val deedMastery = computeHeroicDeedMasteryBonuses(p)
        val targetMaxHp = 100.0 + buffs.maxHpBonus + setBonuses.maxHpBonus + augTotals.maxHpBonus + deedMastery.bonusMaxHp
        if (targetMaxHp > p.maxHp) {
            p.hp = min(targetMaxHp, p.hp + (targetMaxHp - p.maxHp))
        }
        p.maxHp = max(100.0, targetMaxHp)
        if (p.hp > p.maxHp) p.hp = p.maxHp

        val targetMaxMp = 50.0 + floor((p.skills[SkillId.MAGERY] ?: 0.0) * 0.6) + getFocusBonusMaxMana(p) + gearMagicTotal * 0.45 + setBonuses.maxMpBonus + augTotals.maxMpBonus + deedMastery.bonusMaxMp
        p.maxMp = max(50.0, targetMaxMp)
        if (p.mp > p.maxMp) p.mp = p.maxMp

        val targetMaxStam = 100.0 + ((p.skills[SkillId.TACTICS] ?: 0.0) * 0.6).toInt() + augTotals.maxStamBonus + deedMastery.bonusMaxStamina
        if (targetMaxStam > p.maxStamina) {
            p.stamina = min(targetMaxStam, p.stamina + (targetMaxStam - p.maxStamina))
        }
        p.maxStamina = max(100.0, targetMaxStam)
        if (p.stamina > p.maxStamina) p.stamina = p.maxStamina

        p.hp = min(p.maxHp, p.hp + (0.65 * survMult + sanctuaryHeal + compRegen) * dt)
        p.mp = min(p.maxMp, p.mp + (1.45 * (buffs.mpRegenMult + augTotals.mpRegenBonus) * setBonuses.mpRegenMult + activeCompBonus.mpRegenBonus + (p.skills[SkillId.MAGERY] ?: 0.0) * 0.025) * dt)

        val stamDrain = if (p.blocking) 5.5 else 0.0
        val poisonStamMult = if (hasCombatStatus(p.statusEffects, CombatStatusKind.POISON)) 0.70 else 1.0
        val coldStamMult = if (p.exposureCold >= 55.0) 0.80 else 1.0
        val stamRegen = (if (p.blocking) 0.0 else (11.5 * buffs.stamRegenMult * survMult * encumbrance.stamRegenMult * poisonStamMult * coldStamMult))
        p.stamina = (p.stamina + (stamRegen - stamDrain) * dt).coerceIn(0.0, p.maxStamina)

        if ((p.hunger < 12.0 || p.hydration < 12.0 || p.rest < 12.0) && nowMs - session.survivalWarnAt > 25000L) {
            session.survivalWarnAt = nowMs
            val msg = when {
                p.hydration < 12.0 -> "Thirsty! Drink water from a stream/spring or Waterskin."
                p.hunger < 12.0 -> "Hungry! Eat rations, berries, or cooked meat/fish."
                else -> "Exhausted! Rest near a brazier, campfire, or bedroll."
            }
            setStatus(session, msg)
        }
    } else if (session.currentZone == BiomeId.VALENFORD && hypot(p.x - 190.0, p.y - 190.0) <= 9.5) {
        resurrectPlayer(session, "Valenford Square Sanctuary")
    }

    // 8. NPC Update (Schedules, Patrol, Ambient Barks, Provoked Combat, Respawn)
    updateNpcSchedules(session, zone, dayInfo.phase, dt)
    var nearestNpcDist = 999.0
    for (npc in session.getActiveNpcs()) {
        if (npc.dead) {
            npc.respawnTimer -= dt
            if (npc.respawnTimer <= 0.0) {
                npc.dead = false
                npc.provoked = false
                npc.hp = npc.maxHp ?: 90.0
                npc.x = npc.homeX ?: npc.x
                npc.y = npc.homeY ?: npc.y
            }
            continue
        }
        if (npc.hitFlash > 0.0) npc.hitFlash = max(0.0, npc.hitFlash - dt)
        if ((npc.attackCooldown ?: 0.0) > 0.0) npc.attackCooldown = max(0.0, (npc.attackCooldown ?: 0.0) - dt)
        if (npc.warningCooldownSec > 0.0) npc.warningCooldownSec = max(0.0, npc.warningCooldownSec - dt)

        val distToP = hypot(npc.x - p.x, npc.y - p.y)
        if (distToP < nearestNpcDist) nearestNpcDist = distToP

        if ((npc.role == NpcRole.GUARD || npc.role == NpcRole.RANGER) &&
            !npc.provoked &&
            !p.isDead &&
            (p.bountyGold > 0 || p.reputation <= -10) &&
            distToP <= 5.5 &&
            npc.warningCooldownSec <= 0.0 &&
            !isPlayerHiddenInStealth(session)
        ) {
            triggerWatchConfrontationIfNeeded(session, npc)
        }

        val hasNightPatrol = npc.nightPatrolWaypoints.isNotEmpty() &&
            (dayInfo.phase == DayPhase.DUSK || dayInfo.phase == DayPhase.NIGHT)

        if (npc.provoked && !p.isDead) {
            ensureNpcCombatStats(npc)
            val atkR = npc.attackRange ?: 1.5
            if (distToP <= atkR) {
                npc.facing = computeFacingToward(npc.x, npc.y, p.x, p.y)
                if ((npc.attackCooldown ?: 0.0) <= 0.0) {
                    npc.attackCooldown = 1.1
                    val dmg = npc.damage ?: 12.0
                    applyDamageToPlayer(session, dmg, npc.name, false, buffs, callbacks)
                }
            } else if (distToP <= 14.0) {
                val spd = npc.speed ?: 2.4
                val dx = (p.x - npc.x) / max(0.1, distToP)
                val dy = (p.y - npc.y) / max(0.1, distToP)
                val nx = npc.x + dx * spd * dt
                val ny = npc.y + dy * spd * dt
                if (isWalkableForEnemy(session, currentMap, nx, ny, zone, session.currentInterior)) {
                    npc.x = nx; npc.y = ny
                    npc.facing = computeFacingToward(npc.x, npc.y, p.x, p.y)
                    npc.walkCycle += dt * spd * 2.0
                }
            } else {
                npc.provoked = false
            }
        } else if (hasNightPatrol && npc.scheduleState != NpcScheduleState.COMMUTING_IN && npc.scheduleState != NpcScheduleState.COMMUTING_OUT) {
            if (npc.pauseTimer > 0.0) {
                npc.pauseTimer -= dt
            } else {
                val wpIdx = npc.patrolWpIdx.mod(npc.nightPatrolWaypoints.size)
                val (targetX, targetY) = npc.nightPatrolWaypoints[wpIdx]
                val dx = targetX - npc.x
                val dy = targetY - npc.y
                val d = hypot(dx, dy)
                if (d <= 0.45) {
                    npc.patrolWpIdx = (wpIdx + 1) % npc.nightPatrolWaypoints.size
                    npc.pauseTimer = 1.6 + Random.nextDouble() * 1.4
                } else {
                    val spd = 1.45
                    val nx = npc.x + (dx / d) * spd * dt
                    val ny = npc.y + (dy / d) * spd * dt
                    if (isWalkableForEnemy(session, currentMap, nx, ny, zone, session.currentInterior)) {
                        npc.x = nx; npc.y = ny
                        npc.facing = computeFacingToward(npc.x, npc.y, targetX, targetY)
                        npc.walkCycle += dt * 2.9
                    } else {
                        npc.patrolWpIdx = (wpIdx + 1) % npc.nightPatrolWaypoints.size
                        npc.pauseTimer = 1.0
                    }
                }
            }
        } else if (
            (npc.patrolRadius ?: 0.0) > 0.1 &&
            npc.homeX != null &&
            npc.homeY != null &&
            npc.scheduleState != NpcScheduleState.COMMUTING_IN &&
            npc.scheduleState != NpcScheduleState.COMMUTING_OUT
        ) {
            if (npc.pauseTimer > 0.0) {
                npc.pauseTimer -= dt
            } else {
                val hx = npc.homeX ?: npc.x
                val hy = npc.homeY ?: npc.y
                npc.patrolProgress += dt * 0.45
                val targetX = hx + cos(npc.patrolProgress) * (npc.patrolRadius ?: 1.0)
                val targetY = hy + sin(npc.patrolProgress * 0.8) * (npc.patrolRadius ?: 1.0)
                val dx = targetX - npc.x
                val dy = targetY - npc.y
                val d = hypot(dx, dy)
                if (d > 0.15) {
                    val spd = 1.15
                    val nx = npc.x + (dx / d) * spd * dt
                    val ny = npc.y + (dy / d) * spd * dt
                    if (isWalkableForEnemy(session, currentMap, nx, ny, zone, session.currentInterior)) {
                        npc.x = nx; npc.y = ny
                        npc.facing = computeFacingToward(npc.x, npc.y, targetX, targetY)
                        npc.walkCycle += dt * 2.5
                    }
                }
                if (Random.nextDouble() < 0.004) npc.pauseTimer = 1.5 + Random.nextDouble() * 2.0
            }
        }

        // Ambient NPC Barks
        if (distToP <= 4.8 && !npc.provoked && nowMs - session.lastAmbientBarkAt > 16000L && Random.nextDouble() < 0.015) {
            val bark = getNpcAmbientBark(npc, session.quests, dayInfo.phase, session.weather, p)
            if (bark != null) {
                session.lastAmbientBarkAt = nowMs
                spawnFloatingText(session, npc.x, npc.y - 1.35, "\"$bark\"", "#e2e8f0", 3.2)
                sfx.humanVoice(sfx.getNpcVoiceProfile(npc.role.wire), VoiceEmotion.MURMUR, sfx.getNpcPitchBias(npc.id), calcAudioPan(npc.x, p.x))
            }
        }
    }
    session.nearestNpcDist = nearestNpcDist

    // 9. Ground Loot Auto-Pickup & TTL
    if (session.groundLoot.isNotEmpty()) {
        val iter = session.groundLoot.iterator()
        while (iter.hasNext()) {
            val gl = iter.next()
            gl.ttl -= dt
            if (gl.pickupCooldown > 0.0) gl.pickupCooldown -= dt
            if (gl.ttl <= 0.0) {
                iter.remove()
                continue
            }
            if (!p.isDead && gl.pickupCooldown <= 0.0 && gl.zoneId == session.currentZone && gl.interiorId == session.currentInterior) {
                if (hypot(gl.x - p.x, gl.y - p.y) <= 1.85) {
                    if (gl.gold > 0) p.gold += gl.gold
                    for (it in gl.items) {
                        addInventoryItem(session, it)
                        if (it.templateId == "dwarven_coal") {
                            val q = session.quests.firstOrNull { it.id == "fractured_anvil" }
                            if (q != null && q.stage == 1) q.stage = 2
                        }
                        if (it.templateId == "tax_ledger") {
                            val q = session.quests.firstOrNull { it.id == "mayors_ledger" }
                            if (q != null && q.stage == 1) q.stage = 2
                        }
                    }
                    sfx.coin()
                    val summary = buildString {
                        if (gl.gold > 0) append("+${gl.gold}g")
                        if (gl.items.isNotEmpty()) {
                            if (isNotEmpty()) append(" · ")
                            append(gl.items.joinToString { "${it.quantity}x ${it.name}" })
                        }
                    }
                    if (summary.isNotEmpty()) {
                        spawnFloatingText(session, p.x, p.y - 1.15, summary, "#fbbf24", 1.3)
                    }
                    iter.remove()
                }
            }
        }
    }

    // 10. Active Nodes (Respawn & Temporary Campfires)
    var nodeGridDirty = false
    val nodeIter = zone.nodes.iterator()
    while (nodeIter.hasNext()) {
        val n = nodeIter.next()
        if (n.ttl != null) {
            n.ttl = n.ttl!! - dt
            if (n.ttl!! <= 0.0) {
                nodeIter.remove()
                nodeGridDirty = true
                continue
            }
        }
        if (n.hitShakeSec > 0.0) {
            n.hitShakeSec = max(0.0, n.hitShakeSec - dt)
        }
        if (n.respawnTimer > 0.0 && n.kind != NodeKind.TREASURE_CHEST && n.kind != NodeKind.SUPPLY_CHEST) {
            n.respawnTimer -= dt
            if (n.respawnTimer <= 0.0) {
                n.respawnTimer = 0.0
                n.hp = n.maxHp
                rollPristineOnRespawn(n, p)
                nodeGridDirty = true
            }
        }
    }
    if (nodeGridDirty) session.rebuildPartition(session.currentZone)

    // Gatherer Sense cooldown, highlight window & expanding pulse waves
    if (p.gathererSenseCooldownSec > 0.0) {
        p.gathererSenseCooldownSec = max(0.0, p.gathererSenseCooldownSec - dt)
    }
    if (session.gathererSenseHighlightTimer > 0.0) {
        session.gathererSenseHighlightTimer = max(0.0, session.gathererSenseHighlightTimer - dt)
    }
    if (session.gathererSensePulses.isNotEmpty()) {
        val pulseIter = session.gathererSensePulses.iterator()
        while (pulseIter.hasNext()) {
            val pulse = pulseIter.next()
            pulse.elapsedSec += dt
            if (pulse.elapsedSec >= pulse.durationSec) {
                pulseIter.remove()
            }
        }
    }

    // 10b. Active Taming Ritual distance & liveness tick
    tickActiveTamingSession(session)

    // 11. Active Companion(s) AI, Signature Abilities & Keen Scent
    val activeComps = getActiveCompanions(p)
    val allActiveEnemies = session.getActiveEnemies()
    val tamingTargetId = session.activeTaming?.targetEnemyId
    if (activeComps.isNotEmpty()) {
        // Keen Scent resource hint
        session.keenScentTimer -= dt
        if (session.keenScentTimer <= 0.0) {
            session.keenScentTimer = 15.0
            val scentNode = session.getActiveNodes().firstOrNull {
                it.respawnTimer <= 0.0 &&
                    (it.kind == NodeKind.TREASURE_CHEST || it.isPristine || getHarvestNodeSpec(it.kind)?.isHighTier == true) &&
                    hypot(it.x - p.x, it.y - p.y) in 3.5..12.0
            }
            if (scentNode != null) {
                spawnParticles(session, scentNode.x, scentNode.y, "#34d399", 5, 1.5)
            }
        }

        activeComps.forEachIndexed { idx, activeComp ->
            if (activeComp.hitFlash > 0.0) activeComp.hitFlash = max(0.0, activeComp.hitFlash - dt)
            if (activeComp.attackCooldown > 0.0) activeComp.attackCooldown = max(0.0, activeComp.attackCooldown - dt)
            if (activeComp.signatureCooldown > 0.0) activeComp.signatureCooldown = max(0.0, activeComp.signatureCooldown - dt)

            // Never attack the beast the player is actively calming in a taming ritual
            val compTarget = if (activeComp.stance != CompanionStance.PASSIVE && !p.isDead) {
                allActiveEnemies
                    .filter {
                        !it.dead &&
                            it.id != tamingTargetId &&
                            (it.disposition == CreatureDisposition.HOSTILE || it.provoked) &&
                            hypot(it.x - p.x, it.y - p.y) <= 10.5
                    }
                    .minByOrNull { hypot(it.x - activeComp.x, it.y - activeComp.y) }
            } else null

            // Trigger unique species Signature Ability when off cooldown
            if (!p.isDead && activeComp.signatureCooldown <= 0.0) {
                val canCastSig = activeComp.stance != CompanionStance.PASSIVE || activeComp.companionRole == CompanionRole.SUPPORT
                if (canCastSig) {
                    val inSigRange = compTarget == null || hypot(compTarget.x - activeComp.x, compTarget.y - activeComp.y) <= max(5.2, activeComp.attackRange + 1.5)
                    if (inSigRange) {
                        triggerCompanionSignature(session, activeComp, compTarget, allActiveEnemies, callbacks)
                    }
                }
            }

            if (compTarget != null) {
                val d = hypot(compTarget.x - activeComp.x, compTarget.y - activeComp.y)
                if (d <= activeComp.attackRange) {
                    activeComp.facing = computeFacingToward(activeComp.x, activeComp.y, compTarget.x, compTarget.y)
                    if (activeComp.attackCooldown <= 0.0) {
                        activeComp.attackCooldown = 1.05
                        if (activeComp.isRanged) {
                            val dx = (compTarget.x - activeComp.x) / max(0.1, d)
                            val dy = (compTarget.y - activeComp.y) / max(0.1, d)
                            session.projectiles += Projectile(
                                id = "cproj_${System.nanoTime()}",
                                x = activeComp.x,
                                y = activeComp.y,
                                vx = dx * 10.5,
                                vy = dy * 10.5,
                                damage = activeComp.damage,
                                fromPlayer = true,
                                color = activeComp.projectileColor ?: "#38bdf8",
                                radius = 0.4,
                                ttl = 1.0,
                            )
                        } else {
                            damageEnemy(session, compTarget, activeComp.damage, false, false, 0.0, callbacks)
                        }
                    }
                } else {
                    val nx = activeComp.x + ((compTarget.x - activeComp.x) / d) * activeComp.speed * dt
                    val ny = activeComp.y + ((compTarget.y - activeComp.y) / d) * activeComp.speed * dt
                    if (isWalkableForEnemy(session, currentMap, nx, ny, zone, session.currentInterior)) {
                        activeComp.x = nx; activeComp.y = ny
                        activeComp.facing = computeFacingToward(activeComp.x, activeComp.y, compTarget.x, compTarget.y)
                        activeComp.walkCycle += dt * activeComp.speed * 2.0
                    }
                }
            } else {
                // Flank formation: slot 0 trails back-left, slot 1 trails back-right
                val flankX = if (idx == 0) -1.2 else 1.2
                val flankY = if (idx == 0) -0.85 else 0.75
                val followX = p.x + flankX
                val followY = p.y + flankY
                val d = hypot(followX - activeComp.x, followY - activeComp.y)
                if (d > 14.0) {
                    activeComp.x = p.x + (if (idx == 0) -1.0 else 1.0)
                    activeComp.y = p.y + 0.8
                } else if (d > 1.1) {
                    val spd = activeComp.speed * (if (d > 4.5) 1.25 else 0.95)
                    val nx = activeComp.x + ((followX - activeComp.x) / d) * spd * dt
                    val ny = activeComp.y + ((followY - activeComp.y) / d) * spd * dt
                    if (isWalkableForEnemy(session, currentMap, nx, ny, zone, session.currentInterior)) {
                        activeComp.x = nx; activeComp.y = ny
                        activeComp.facing = computeFacingToward(activeComp.x, activeComp.y, followX, followY)
                        activeComp.walkCycle += dt * spd * 2.0
                    }
                }
            }
        }
    }

    // 12. Enemies AI, Knockback & Ambient Sound Selection
    var bestAmbSound: CachedAmbientSound? = null
    var anyHostileEngaged = false
    var highestBossPhase = 0
    val enemyLoopZone = session.currentZone
    val enemyLoopInterior = session.currentInterior
    for (en in allActiveEnemies.toList()) {
        if (session.currentZone != enemyLoopZone || session.currentInterior != enemyLoopInterior) break
        if (en.dead) {
            if (en.arenaWaveTag != null || en.mythicTier > 0 || en.id.startsWith("boss_skel_")) {
                continue
            }
            en.respawnTimer -= dt
            if (en.respawnTimer <= 0.0) {
                en.dead = false
                en.hp = en.maxHp
                en.provoked = false
                en.x = en.homeX
                en.y = en.homeY
                en.aiState = AiState.IDLE
                en.bossPhase = 1
                en.shieldGuardActive = false
                en.shieldGuardCooldown = 0.0
                en.specialCooldown = 3.2
                en.statusEffects.clear()
            }
            continue
        }
        if (en.hitFlash > 0.0) en.hitFlash = max(0.0, en.hitFlash - dt)
        if (en.slowTimer > 0.0) en.slowTimer = max(0.0, en.slowTimer - dt)
        if (en.interactCooldown > 0.0) en.interactCooldown = max(0.0, en.interactCooldown - dt)
        if (en.attackCooldown > 0.0) en.attackCooldown = max(0.0, en.attackCooldown - dt)

        // Knockback velocity decay
        if (abs(en.knockbackVx) > 0.1 || abs(en.knockbackVy) > 0.1) {
            val kx = en.x + en.knockbackVx * dt
            val ky = en.y + en.knockbackVy * dt
            if (isWalkableForEnemy(session, currentMap, kx, ky, zone, session.currentInterior)) {
                en.x = kx; en.y = ky
            }
            en.knockbackVx *= 0.82
            en.knockbackVy *= 0.82
        }

        val dist = hypot(p.x - en.x, p.y - en.y)
        if (dist <= 11.0 && (bestAmbSound == null || dist < bestAmbSound.dist)) {
            bestAmbSound = CachedAmbientSound(en.kind, en.name, en.x, en.y, dist)
        }

        // Keep the beast calm and attentive during an active taming ritual
        if (tamingTargetId == en.id) {
            en.facing = computeFacingToward(en.x, en.y, p.x, p.y)
            en.aiState = AiState.IDLE
            continue
        }

        val aggressive = (en.disposition == CreatureDisposition.HOSTILE || en.provoked) && !p.isDead
        val slowMult = if (en.slowTimer > 0.0) 0.55 else 1.0
        val effSpeed = en.speed * slowMult * (if (en.bossPhase >= 3) 1.18 else if (en.bossPhase == 2) 1.08 else 1.0)

        val effAggroRange = computeEffectiveEnemyAggroRange(session, en, en.aggroRange, dayInfo.phase)
        if (aggressive && dist <= effAggroRange + (if (en.provoked) 4.0 else 0.0)) {
            anyHostileEngaged = true
            if (en.isBoss || en.isElite) {
                highestBossPhase = max(highestBossPhase, en.bossPhase.coerceIn(1, 3))
            }
            if (en.aiState != AiState.CHASE && dist <= effAggroRange) {
                en.aiState = AiState.CHASE
                sfx.creatureSound(en.kind, CreatureAudioEvent.AGGRO, calcAudioPan(en.x, p.x))
            }
            val handledSpecialMove = stepEnemyArchetypeAndBossAi(
                session = session,
                en = en,
                dist = dist,
                effSpeed = effSpeed,
                slowMult = slowMult,
                dt = dt,
                buffs = buffs,
                currentMap = currentMap,
                zone = zone,
                callbacks = callbacks,
            )
            if (handledSpecialMove) {
                continue
            }
            if (dist <= en.attackRange) {
                en.facing = computeFacingToward(en.x, en.y, p.x, p.y)
                if (en.attackCooldown <= 0.0) {
                    val phaseCdMult = when (en.bossPhase) {
                        3 -> 0.78
                        2 -> 0.88
                        else -> 1.0
                    }
                    val mythicCdMult = if (en.mythicTier > 0) (1.0 - en.mythicTier * 0.08).coerceAtLeast(0.72) else 1.0
                    en.attackCooldown = (1.25 * phaseCdMult * mythicCdMult) / slowMult
                    val isRanged = en.attackRange > 2.2
                    if (isRanged) {
                        val dx = (p.x - en.x) / max(0.1, dist)
                        val dy = (p.y - en.y) / max(0.1, dist)
                        session.projectiles += Projectile(
                            id = "eproj_${System.nanoTime()}",
                            x = en.x,
                            y = en.y,
                            vx = dx * 8.5,
                            vy = dy * 8.5,
                            damage = en.damage,
                            fromPlayer = false,
                            color = if (en.kind == EnemyKind.LICH_LORD) "#c084fc" else "#fb923c",
                            radius = 0.4,
                            ttl = 1.15,
                        )
                    } else {
                        val isElem = en.kind in setOf(EnemyKind.EMBER_SALAMANDER, EnemyKind.ASH_WYVERN, EnemyKind.LICH_LORD, EnemyKind.TIDE_DRAKE)
                        applyDamageToPlayer(session, en.damage, en.name, isElem, buffs, callbacks, attackerEnemy = en)
                        if (session.currentZone != enemyLoopZone || session.currentInterior != enemyLoopInterior) break
                    }
                }
            } else {
                val dx = (p.x - en.x) / max(0.1, dist)
                val dy = (p.y - en.y) / max(0.1, dist)
                val nx = en.x + dx * effSpeed * dt
                val ny = en.y + dy * effSpeed * dt
                if (isWalkableForEnemy(session, currentMap, nx, ny, zone, session.currentInterior)) {
                    en.x = nx; en.y = ny
                    en.facing = computeFacingToward(en.x, en.y, p.x, p.y)
                    en.walkCycle += dt * effSpeed * 2.0
                }
            }
        } else {
            en.aiState = AiState.IDLE
            // Gentle wander
            val wr = en.wanderRadius ?: 3.2
            if (wr > 0.2) {
                en.wanderTimer = (en.wanderTimer ?: 0.0) - dt
                if ((en.wanderTimer ?: 0.0) <= 0.0) {
                    en.wanderTimer = 2.0 + Random.nextDouble() * 3.0
                    val ang = Random.nextDouble() * PI * 2.0
                    val rad = Random.nextDouble() * wr
                    en.wanderX = en.homeX + cos(ang) * rad
                    en.wanderY = en.homeY + sin(ang) * rad
                }
                val wx = en.wanderX
                val wy = en.wanderY
                if (wx != null && wy != null) {
                    val wd = hypot(wx - en.x, wy - en.y)
                    if (wd > 0.25) {
                        val nx = en.x + ((wx - en.x) / wd) * (effSpeed * 0.5) * dt
                        val ny = en.y + ((wy - en.y) / wd) * (effSpeed * 0.5) * dt
                        if (isWalkableForEnemy(session, currentMap, nx, ny, zone, session.currentInterior)) {
                            en.x = nx; en.y = ny
                            en.facing = computeFacingToward(en.x, en.y, wx, wy)
                            en.walkCycle += dt * effSpeed
                        }
                    }
                }
            }
        }
    }
    if (anyHostileEngaged) {
        session.combatMusicTimer = max(session.combatMusicTimer, 5.5)
    } else {
        session.combatMusicTimer = max(0.0, session.combatMusicTimer - dt)
    }
    if (highestBossPhase > 0) {
        session.activeBossPhase = highestBossPhase
    } else {
        val livingBossStillEngaged = allActiveEnemies.any {
            !it.dead && (it.isBoss || it.isElite) && (it.provoked || it.aiState != AiState.IDLE) && hypot(it.x - p.x, it.y - p.y) <= it.aggroRange + 8.0
        }
        if (!livingBossStillEngaged || session.combatMusicTimer <= 0.0) {
            session.activeBossPhase = 0
        }
    }
    session.closestAmbientEnemy = bestAmbSound
    if (bestAmbSound != null && nowMs - session.lastAmbientCreatureAt > 12000L && Random.nextDouble() < 0.02) {
        session.lastAmbientCreatureAt = nowMs
        sfx.creatureSound(bestAmbSound.kind, CreatureAudioEvent.AMBIENT, calcAudioPan(bestAmbSound.x, p.x))
    }

    // 13. Projectiles (snapshot iteration prevents ConcurrentModificationException on Rift/Arena evacuation or boss defeat cleanup)
    if (session.projectiles.isNotEmpty()) {
        val projStartZone = session.currentZone
        val projStartInterior = session.currentInterior
        val projSnapshot = session.projectiles.toList()
        val removedProjIds = HashSet<String>()
        for (pr in projSnapshot) {
            if (session.projectiles.isEmpty() || session.currentZone != projStartZone || session.currentInterior != projStartInterior) {
                break
            }
            pr.ttl -= dt
            pr.x += pr.vx * dt
            pr.y += pr.vy * dt
            if (pr.ttl <= 0.0) {
                removedProjIds += pr.id
                continue
            }
            val tile = currentMap.tiles.getOrNull(pr.y.roundToInt())?.getOrNull(pr.x.roundToInt())
            if (tile == null || tile == TileType.WALL) {
                removedProjIds += pr.id
                continue
            }

            if (pr.fromPlayer) {
                if (tryDamageCrackedWallAtPoint(session, pr.x, pr.y, pr.damage)) {
                    if (!pr.piercing) {
                        removedProjIds += pr.id
                        continue
                    }
                }
                val hitEn = session.getActiveEnemies().firstOrNull {
                    !it.dead && it.id !in pr.hitEnemyIds && hypot(it.x - pr.x, it.y - pr.y) <= (pr.radius + 0.55)
                }
                if (hitEn != null) {
                    pr.hitEnemyIds += hitEn.id
                    fun computeProjDmgFor(target: Enemy): Double {
                        var d = pr.damage
                        if (pr.ammoKind == SpecialAmmoKind.SILVER && isUndeadOrSpectral(target.kind)) {
                            d *= pr.ammoKind.undeadBonusMult
                        }
                        if (hasCombatStatus(target.statusEffects, CombatStatusKind.SUNDER)) d *= 1.25
                        if (hasCombatStatus(target.statusEffects, CombatStatusKind.STAGGER)) d *= 1.25
                        if (target.shieldGuardActive) {
                            if (pr.piercing || pr.isWeakSpot) {
                                target.shieldGuardActive = false
                                target.shieldGuardCooldown = 5.5
                                spawnFloatingText(session, target.x, target.y - 1.5, "GUARD PIERCED!", "#fde047", 1.2)
                            } else {
                                d *= 0.5
                                spawnFloatingText(session, target.x, target.y - 1.3, "GUARDED", "#93c5fd", 0.9)
                            }
                        }
                        return d
                    }
                    fun applyProjStatusTo(target: Enemy) {
                        if (target.dead) return
                        val sk = pr.statusKind ?: return
                        if (pr.statusDuration <= 0.0) return
                        val dot = when (sk) {
                            CombatStatusKind.POISON, CombatStatusKind.BLEED -> max(3.0, pr.damage * 0.16)
                            else -> 0.0
                        }
                        if (sk == CombatStatusKind.STAGGER && pr.ammoKind == SpecialAmmoKind.SILVER && !isUndeadOrSpectral(target.kind) && !pr.piercing) {
                            return
                        }
                        applyCombatStatusToEnemy(session, target, sk, pr.statusDuration, dot, pr.ammoKind.label)
                    }

                    if (pr.aoeRadius != null) {
                        var totalAoeDmg = 0.0
                        for (other in session.getActiveEnemies().toList()) {
                            if (!other.dead && other.disposition != CreatureDisposition.FRIENDLY && hypot(other.x - pr.x, other.y - pr.y) <= pr.aoeRadius) {
                                val effD = computeProjDmgFor(other)
                                damageEnemy(session, other, effD, pr.isCrit, pr.knockback > 0.0, pr.slowDuration ?: 0.0, callbacks)
                                triggerOnHitRuneAndSetProcs(session, other, effD, pr.isCrit, isSpell = pr.spellId != null, callbacks = callbacks)
                                applyProjStatusTo(other)
                                totalAoeDmg += effD
                            }
                        }
                        if (pr.lifeStealRatio != null && pr.lifeStealRatio > 0.0 && totalAoeDmg > 0.0) {
                            val leech = (totalAoeDmg * pr.lifeStealRatio * 0.6).roundToInt().coerceAtLeast(1)
                            p.hp = min(p.maxHp, p.hp + leech)
                            spawnFloatingText(session, p.x, p.y - 1.1, "+$leech HP", pr.color, 0.9)
                        }
                        spawnParticles(session, pr.x, pr.y, pr.color, 16, 3.0)
                    } else {
                        val effD = computeProjDmgFor(hitEn)
                        if (pr.isWeakSpot) {
                            spawnFloatingText(session, hitEn.x, hitEn.y - 1.45, "WEAK SPOT!", "#fde047", 1.15)
                        }
                        damageEnemy(session, hitEn, effD, pr.isCrit, pr.knockback > 0.0, pr.slowDuration ?: 0.0, callbacks)
                        triggerOnHitRuneAndSetProcs(session, hitEn, effD, pr.isCrit, isSpell = pr.spellId != null, callbacks = callbacks)
                        applyProjStatusTo(hitEn)
                        if (pr.knockback > 0.0 && !hitEn.dead) {
                            val kbMult = when {
                                hitEn.mythicTier > 0 -> 0.25
                                hitEn.isBoss -> 0.45
                                else -> 1.0
                            }
                            val len = max(0.1, hypot(pr.vx, pr.vy))
                            hitEn.knockbackVx = (pr.vx / len) * pr.knockback * kbMult
                            hitEn.knockbackVy = (pr.vy / len) * pr.knockback * kbMult
                        }
                        if (pr.lifeStealRatio != null && pr.lifeStealRatio > 0.0) {
                            val leech = (effD * pr.lifeStealRatio).roundToInt().coerceAtLeast(1)
                            p.hp = min(p.maxHp, p.hp + leech)
                            spawnFloatingText(session, p.x, p.y - 1.1, "+$leech HP", "#f43f5e", 0.9)
                        }
                        if (pr.chainTargets != null && pr.chainTargets > 0) {
                            val chainRange = 4.5 * (getArcaneFocusPerk(p)?.aoeRadiusMult ?: 1.0)
                            var chained = 0
                            for (other in session.getActiveEnemies().toList()) {
                                if (chained >= pr.chainTargets) break
                                if (!other.dead && other.id != hitEn.id && other.disposition != CreatureDisposition.FRIENDLY && hypot(other.x - hitEn.x, other.y - hitEn.y) <= chainRange) {
                                    damageEnemy(session, other, effD * 0.72, false, false, 0.0, callbacks)
                                    spawnParticles(session, other.x, other.y, pr.color, 8, 2.2)
                                    chained++
                                }
                            }
                        }
                    }
                    if (pr.isArrow) {
                        gainSkill(session, SkillId.ARCHERY, 0.22, null, callbacks)
                    }
                    if (!pr.piercing) {
                        removedProjIds += pr.id
                    }
                }
            } else {
                if (!p.isDead && hypot(p.x - pr.x, p.y - pr.y) <= pr.radius + 0.5) {
                    applyDamageToPlayer(session, pr.damage, "Ranged Strike", true, buffs, callbacks)
                    removedProjIds += pr.id
                }
            }
        }
        if (removedProjIds.isNotEmpty() && session.projectiles.isNotEmpty()) {
            session.projectiles.removeAll { it.id in removedProjIds }
        }
    }

    // 14. Particles & Floating Text
    if (session.particles.isNotEmpty()) {
        val partIter = session.particles.iterator()
        while (partIter.hasNext()) {
            val pt = partIter.next()
            pt.ttl -= dt
            if (pt.ttl <= 0.0) {
                partIter.remove()
                continue
            }
            pt.x += pt.vx * dt
            pt.y += pt.vy * dt
            pt.z = max(0.0, pt.z + pt.vz * dt)
            pt.vz -= 6.5 * dt
        }
    }
    if (session.floatingTexts.isNotEmpty()) {
        val ftIter = session.floatingTexts.iterator()
        while (ftIter.hasNext()) {
            val ft = ftIter.next()
            ft.ttl -= dt
            ft.y -= dt * 0.55
            if (ft.ttl <= 0.0) ftIter.remove()
        }
    }

    // 15. Economy Event Tick (once per in-game day)
    session.economy.activeEvent?.let { evt ->
        evt.remainingSec -= dt
        if (evt.remainingSec <= 0.0) {
            val nextEvt = MARKET_EVENTS.filter { it.id != evt.id }.random()
            session.economy.activeEvent = MarketEvent(nextEvt.id, nextEvt.title, nextEvt.description, nextEvt.modifiers, DAY_CYCLE_SECONDS)
            setStatus(session, "Market Bell: ${nextEvt.title} — ${nextEvt.description}")
        }
    }

    // 16. Randomized Realm Events (At most once per in-game day, not guaranteed)
    if (session.randomEventAttemptedDay < session.dayCount) {
        session.randomEventAttemptedDay = session.dayCount
        if (Random.nextDouble() < 0.45 && session.timeOfDay < 0.88) {
            val remaining = (0.94 - session.timeOfDay).coerceAtLeast(0.06)
            session.scheduledEventTod = (session.timeOfDay + 0.05 + Random.nextDouble() * remaining).coerceAtMost(0.96)
        } else {
            session.scheduledEventTod = -1.0
        }
    }
    if (session.scheduledEventTod >= 0.0 &&
        session.lastRandomEventDay < session.dayCount &&
        session.timeOfDay >= session.scheduledEventTod &&
        !p.isDead
    ) {
        session.scheduledEventTod = -1.0
        session.lastRandomEventDay = session.dayCount
        val ev = rollTimeSpecificRealmEvent(
            zoneId = session.currentZone,
            dayPhase = dayInfo.phase,
            cartographyLevel = p.skills[SkillId.CARTOGRAPHY] ?: 0.0,
            mercantileLevel = p.skills[SkillId.MERCANTILE] ?: 0.0,
            isIndoors = session.currentInterior != null,
            hpRatio = p.hp / max(1.0, p.maxHp),
        )
        if (ev != null) {
                if (ev.gold > 0) p.gold += ev.gold
                ev.items.forEach { addInventoryItem(session, it) }
                if (ev.restoreHp > 0) p.hp = min(p.maxHp, p.hp + ev.restoreHp)
                if (ev.restoreMp > 0) p.mp = min(p.maxMp, p.mp + ev.restoreMp)
                if (ev.restoreStam > 0) p.stamina = min(p.maxStamina, p.stamina + ev.restoreStam)
                if (ev.restoreWater > 0) p.hydration = min(100.0, p.hydration + ev.restoreWater)
                if (ev.restoreRest > 0) p.rest = min(100.0, p.rest + ev.restoreRest)
                ev.skillBonus?.let { (sk, xp) -> gainSkill(session, sk, xp, null, callbacks) }
                ev.marketShift?.forEach { (k, v) ->
                    session.economy.supplyDemand[k] = ((session.economy.supplyDemand[k] ?: 1.0) + v).coerceIn(0.6, 1.65)
                }
                if (ev.revealBonusRadius > 0 && session.currentInterior == null) {
                    val grid = session.exploredByZone[session.currentZone]
                    if (grid != null) {
                        revealAround(zone, grid, p.x.roundToInt(), p.y.roundToInt(), ev.revealBonusRadius)
                        session.minimapNeedsRebuild = true
                    }
                }
                ev.spawnCreature?.let { spec ->
                    zone.enemies += Enemy(
                        id = "realm_ev_${System.nanoTime()}",
                        kind = spec.kind,
                        name = spec.name,
                        disposition = spec.disposition,
                        x = p.x + 2.4,
                        y = p.y - 1.6,
                        homeX = p.x + 2.4,
                        homeY = p.y - 1.6,
                        hp = spec.hp,
                        maxHp = spec.hp,
                        damage = spec.damage,
                        speed = spec.speed,
                        aggroRange = 7.5,
                        attackRange = spec.attackRange,
                        attackCooldown = 0.0,
                        lootTable = spec.lootTable,
                        goldDrop = spec.goldDrop,
                        zoneId = session.currentZone,
                        aiState = AiState.IDLE,
                    )
                    session.rebuildPartition(session.currentZone)
                }
            spawnFloatingText(session, p.x, p.y - 1.4, ev.floatText, ev.colorHex, 2.0)
            setStatus(session, ev.statusMessage)
        }
    }

    // 16b. Seasonal Festival Announcements & Frontier Roadside Events
    tickSeasonalFestivalAndRoadside(session, dt, callbacks)

    // 17. Off-zone node/enemy respawn catch-up every 2 seconds
    session.offzoneRespawnTick += dt
    if (session.offzoneRespawnTick >= 2.0) {
        val elapsed = session.offzoneRespawnTick
        session.offzoneRespawnTick = 0.0
        for (zId in BIOME_ORDER) {
            if (zId == session.currentZone) continue
            val oz = session.world.getValue(zId)
            var ozNodesDirty = false
            for (n in oz.nodes) {
                if (n.respawnTimer > 0.0 && n.kind != NodeKind.TREASURE_CHEST && n.kind != NodeKind.SUPPLY_CHEST) {
                    n.respawnTimer = max(0.0, n.respawnTimer - elapsed)
                    if (n.respawnTimer <= 0.0) {
                        n.respawnTimer = 0.0
                        n.hp = n.maxHp
                        rollPristineOnRespawn(n, p)
                        ozNodesDirty = true
                    }
                }
            }
            if (ozNodesDirty && (session.partitions.containsKey(zId) || session.blockedOverworldGrids.containsKey(zId))) {
                session.rebuildPartition(zId)
            }
            for (en in oz.enemies) {
                if (en.dead) {
                    if (en.arenaWaveTag != null || en.mythicTier > 0 || en.id.startsWith("boss_skel_")) {
                        continue
                    }
                    en.respawnTimer = max(0.0, en.respawnTimer - elapsed)
                    if (en.respawnTimer <= 0.0) {
                        en.dead = false
                        en.hp = en.maxHp
                        en.x = en.homeX
                        en.y = en.homeY
                    }
                }
            }
        }
    }

    // 18. Ambience & Reactive Music Audio Sync
    sfx.updateAmbience(
        timeOfDay = session.timeOfDay,
        biome = session.currentZone,
        isIndoors = session.currentInterior != null,
        isDead = p.isDead,
        paused = false,
        weather = session.weather,
    )
    sfx.updateMusicContext(
        MusicContext(
            biome = session.currentZone,
            isIndoors = session.currentInterior != null,
            isDungeon = currentBuilding?.isDungeon == true || currentBuilding?.isSecret == true,
            isDead = p.isDead,
            inCombat = session.combatMusicTimer > 0.0 || zone.npcs.any { !it.dead && it.provoked },
            isBossFight = session.activeBossPhase > 0,
            bossPhase = session.activeBossPhase.coerceIn(1, 3),
            dayPhase = dayInfo.phase,
        ),
    )

    // 18b. Expansion Phases A–D: Mystery zone triggers, World Anomalies, Overhead Barks & Hearth Crackle
    if (session.currentInterior == null) {
        checkMysteryZoneTriggers(session, session.currentZone)
        emitPlayerAtmosphereThought(session, barkFrequency)
    } else if (Random.nextDouble() < dt * 0.65) {
        // Subtle hearth crackle inside Valenford tavern, homes, or smithy
        sfx.hearthCrackle(Random.nextFloat() * 0.4f - 0.2f)
    }
    tickWorldAnomalyDirector(session, dt, freezeTime)
    tickOverheadBarks(session, dt, barkFrequency)

    // 19. Compute Proximity Snapshot for Context HUD
    val nearNpc = findClosestNpcInRange(session, 2.8)
    val nearAnvil = findClosestNodeInRange(session, 3.0) { it.kind == NodeKind.ANVIL_FORGE }
    val nearCampfire = findClosestNodeInRange(session, 3.0) { it.kind == NodeKind.CAMPFIRE }
    val nearBankChest = findClosestNodeInRange(session, 2.8) { it.kind == NodeKind.BANK_CHEST }
    val nearBountyBoard = findClosestNodeInRange(session, 2.8) { it.kind == NodeKind.BOUNTY_BOARD }
    val nearDiceTable = findClosestNodeInRange(session, 2.6) { it.kind == NodeKind.DICE_TABLE }
    val nearChest = findClosestNodeInRange(session, 2.5) { it.kind == NodeKind.TREASURE_CHEST }
    val nearSupplyChest = findClosestNodeInRange(session, 2.5) { it.kind == NodeKind.SUPPLY_CHEST }
    val nearCookingHearth = findClosestNodeInRange(session, 2.7) { it.kind == NodeKind.COOKING_HEARTH }
    val nearAlchemyTable = findClosestNodeInRange(session, 2.7) { it.kind == NodeKind.ALCHEMY_TABLE }
    val nearWorkbench = findClosestNodeInRange(session, 2.7) { it.kind == NodeKind.CRAFTING_BENCH }
    val nearStation = listOfNotNull(nearCookingHearth, nearAlchemyTable, nearWorkbench)
        .minByOrNull { hypot(it.x - p.x, it.y - p.y) }
    val nearWaterBasin = findClosestNodeInRange(session, 2.5) { it.kind == NodeKind.WATER_BASIN }
    val nearLoreBook = findClosestNodeInRange(session, 2.5) { it.kind == NodeKind.BOOKSHELF || it.kind == NodeKind.LORE_LECTERN }
    val nearDungeonMech = findClosestNodeInRange(session, 2.5) {
        (it.kind == NodeKind.DUNGEON_LEVER && !it.triggered) ||
            (it.kind == NodeKind.CRACKED_WALL && !it.unlocked) ||
            (it.kind == NodeKind.DUNGEON_GATE && !it.unlocked)
    }
    val nearRestBed = findClosestNodeInRange(session, 2.5) { it.kind == NodeKind.REST_BED }
    val nearRiftObelisk = findClosestNodeInRange(session, 2.8) { it.kind == NodeKind.RIFT_OBELISK }
    val nearArenaTotem = findClosestNodeInRange(session, 2.8) { it.kind == NodeKind.ARENA_TOTEM }
    val nearFestivalShrine = findClosestNodeInRange(session, 2.8) { it.kind == NodeKind.FESTIVAL_SHRINE }
    val nearHomesteadSign = findClosestNodeInRange(session, 2.8) { it.kind == NodeKind.HOMESTEAD_DEED_SIGN || it.kind == NodeKind.HOMESTEAD_TROPHY_RACK }
    val nearCaravanWagon = findClosestNodeInRange(session, 2.8) { it.kind == NodeKind.CARAVAN_WAGON }
    val nearShrine = findClosestNodeInRange(session, 2.6) { it.kind == NodeKind.SHRINE }
    val nearWaystone = findClosestNodeInRange(session, 2.7) { it.kind == NodeKind.WAYSTONE }
    val nearBrazier = findClosestNodeInRange(session, 2.5) { it.kind == NodeKind.LANTERN }
    val nearResource = findClosestNodeInRange(session, 2.3) { isResourceNodeKind(it.kind) }
    val nearBldg = if (session.currentInterior == null) zone.buildings.firstOrNull { hypot(it.doorX - p.x, it.doorY - p.y) <= 2.2 } else null
    val atExit = currentBuilding != null && hypot(currentBuilding.exitDoorX - p.x, currentBuilding.exitDoorY - p.y) <= 2.2
    val nearPortal = if (session.currentInterior == null) zone.portals.firstOrNull { hypot(it.x - p.x, it.y - p.y) <= 2.6 } else null
    val nearCorpse = session.corpses.firstOrNull { it.zoneId == session.currentZone && it.interiorId == session.currentInterior && hypot(it.x - p.x, it.y - p.y) <= 2.5 }
    val nearClue = p.treasureClues.firstOrNull {
        it.zoneId == session.currentZone && it.interiorId == session.currentInterior && hypot(it.x - p.x, it.y - p.y) <= 3.2
    }
    val nearFriendly = session.getActiveEnemies().firstOrNull { !it.dead && it.disposition == CreatureDisposition.FRIENDLY && hypot(it.x - p.x, it.y - p.y) <= 2.6 }
    val nearWater = isNearFreshWater(session, p.x, p.y, 3.2)
    val canFish = !p.isDead && (session.fishingPhase != "idle" || findFishableWaterSpot(p.x, p.y, currentMap.tiles, session.currentInterior != null) != null)
    val tameCand = if (!p.isDead) {
        session.getActiveEnemies().filter { !it.dead && hypot(it.x - p.x, it.y - p.y) <= 3.6 }.minByOrNull { hypot(it.x - p.x, it.y - p.y) }
    } else null
    val lockedEn = session.lockedEnemyId?.let { id -> session.getActiveEnemies().firstOrNull { it.id == id && !it.dead } }

    val primaryLabel = when {
        nearClue != null && !p.isDead -> "Dig Treasure"
        nearCorpse != null && !p.isDead -> "Loot Corpse"
        atExit -> if (session.activeRiftTrial != null) "Exit Rift Trial" else "Exit Building"
        nearBldg != null -> if (nearBldg.id == "bldg_homestead" && p.homesteadTier < 2) {
            "Manage Wayfarer Camp"
        } else {
            "Enter ${nearBldg.name}"
        }
        nearPortal != null -> "Travel -> ${biomeName(nearPortal.toZone)}"
        nearNpc != null -> "Talk: ${nearNpc.name}"
        nearRiftObelisk != null -> "Open Astral Rift"
        nearArenaTotem != null -> "Proving Grounds"
        nearFestivalShrine != null -> "Festival Shrine"
        nearHomesteadSign != null -> "Camp & Homestead"
        nearCaravanWagon != null -> "Inspect Caravan"
        nearDungeonMech != null -> when (nearDungeonMech.kind) {
            NodeKind.DUNGEON_LEVER -> "Pull ${nearDungeonMech.name}"
            NodeKind.CRACKED_WALL -> "Break ${nearDungeonMech.name}"
            else -> "Inspect ${nearDungeonMech.name}"
        }
        nearBankChest != null -> "Open Bank Vault"
        nearBountyBoard != null -> "Guild Bounties"
        nearDiceTable != null -> "Play Crown & Bones"
        nearWaystone != null -> if (p.isDead) "Resurrect at Waystone" else "Attune Waystone"
        nearShrine != null -> "Examine Shrine"
        nearLoreBook != null -> "Read: ${nearLoreBook.name}"
        nearRestBed != null -> "Rest: ${nearRestBed.name}"
        nearWaterBasin != null -> "Drink Basin"
        nearStation != null -> when (nearStation.kind) {
            NodeKind.COOKING_HEARTH -> "Cook Hearth (+15%)"
            NodeKind.ALCHEMY_TABLE -> "Brew Table (+15%)"
            else -> "Craft Bench (+15%)"
        }
        nearSupplyChest != null -> "Open ${nearSupplyChest.name}"
        nearChest != null -> if ((nearChest.lockDifficulty ?: 0) > 0 && !nearChest.unlocked) "Unlock ${nearChest.name}" else "Open Chest"
        nearAnvil != null -> "Open Forge"
        nearCampfire != null -> "Campfire"
        nearFriendly != null -> "Pet ${nearFriendly.name}"
        nearWater && p.hydration < 88.0 -> "Drink Water"
        nearResource != null -> "Gather"
        else -> null
    }

    val hasAnvil = nearAnvil != null || nearNpc?.opensForge == true
    val hasCookingHearth = nearCookingHearth != null
    val hasCampfire = nearCampfire != null
    val hasAlchemyTable = nearAlchemyTable != null
    val hasWorkbench = nearWorkbench != null
    val nearBankAccess = hasAnvil || nearBankChest != null || hasCookingHearth || hasAlchemyTable || hasWorkbench || nearNpc?.opensMarket != null
    val stationCtx = CraftingStationContext(
        hasAnvil = hasAnvil,
        hasCookingHearth = hasCookingHearth,
        hasCampfire = hasCampfire,
        hasAlchemyTable = hasAlchemyTable,
        hasWorkbench = hasWorkbench,
        nearBankAccess = nearBankAccess,
    )

    return ProximitySnapshot(
        nearNpc = nearNpc,
        nearForge = stationCtx.hasAnyStation,
        nearAnvilOrBank = stationCtx.nearBankAccess,
        stationContext = stationCtx,
        nearChest = nearChest,
        nearShrine = nearShrine,
        nearWaystone = nearWaystone,
        nearResourceNode = nearResource,
        nearBrazier = nearBrazier,
        nearStation = nearStation,
        nearWaterBasin = nearWaterBasin,
        nearLoreBook = nearLoreBook,
        nearSupplyChest = nearSupplyChest,
        nearDiceTable = nearDiceTable,
        nearDungeonMechanism = nearDungeonMech,
        nearRestBed = nearRestBed,
        nearRiftObelisk = nearRiftObelisk,
        nearArenaTotem = nearArenaTotem,
        nearFestivalShrine = nearFestivalShrine,
        nearHomesteadSign = nearHomesteadSign,
        nearBuildingDoor = nearBldg,
        atExitDoor = atExit,
        nearPortal = nearPortal,
        nearCorpse = nearCorpse,
        nearTreasureClue = nearClue,
        nearFriendlyCreature = nearFriendly,
        canFishHere = canFish,
        canTameTarget = tameCand,
        nearWater = nearWater,
        lockedEnemy = lockedEn,
        primaryInteractLabel = primaryLabel,
    )
}

fun applyDamageToPlayer(
    session: GameWorldSession,
    rawDmg: Double,
    sourceName: String,
    isElemental: Boolean,
    buffs: EffectiveBuffModifiers,
    callbacks: SimulationCallbacks? = null,
    attackerEnemy: Enemy? = null,
) {
    val p = session.player
    if (p.isDead) return
    session.combatMusicTimer = max(session.combatMusicTimer, 7.5)

    // Perfect Parry check takes priority over regular damage when timing window is active!
    if (p.parryWindowSec > 0.0) {
        triggerPerfectParry(session, attackerEnemy, sourceName, callbacks)
        return
    }

    if (p.invulnTimer > 0.0 || p.dodgeTimer > 0.0) return

    val setBonuses = getEffectiveSetBonuses(p)
    val augTotals = getPlayerEquippedAugmentTotals(p)
    val baseArmor = p.equipment.values.sumOf { ((it.armor ?: 0) * getItemEffectiveMultiplier(it)).roundToInt() } +
        augTotals.armorBonus +
        buffs.armorBonus +
        setBonuses.armorBonus +
        getCombinedCompanionPlayerBonuses(getActiveCompanions(p)).armorBonus +
        computeHeroicDeedMasteryBonuses(p).bonusArmor.roundToInt()
    val totalArmor = if (hasCombatStatus(p.statusEffects, CombatStatusKind.SUNDER)) (baseArmor * 0.65) else baseArmor.toDouble()
    val scaledRawDmg = rawDmg * p.difficulty.damageTakenMult
    var dmg = scaledRawDmg * (100.0 / (100.0 + max(0.0, totalArmor) * 2.2))

    if (isElemental) {
        dmg *= max(0.35, 1.0 - buffs.elementalResist)
    }

    val wasBlocked = p.blocking && p.stamina >= 8.0
    if (wasBlocked) {
        p.stamina -= 8.0
        val parrySkill = p.skills[SkillId.PARRYING] ?: 0.0
        val stanceGuardBonus = if (p.combatStance == CombatStance.DEFENSIVE) 0.10 else 0.0
        val mitigation = min(0.86, 0.48 + parrySkill * 0.0034 + stanceGuardBonus)
        dmg *= (1.0 - mitigation)
        gainSkill(session, SkillId.PARRYING, 0.3, null, callbacks)
        sfx.parry(0f)
        spawnFloatingText(session, p.x, p.y - 1.1, "Blocked! -${dmg.roundToInt()}", "#93c5fd", 0.9)
    } else if (session.activeAetherWardShield > 0.0 && session.activeAetherWardTimer > 0.0) {
        val absorbed = min(session.activeAetherWardShield, dmg)
        session.activeAetherWardShield -= absorbed
        dmg -= absorbed
        spawnParticles(session, p.x, p.y, "#38bdf8", 8, 2.2)
        spawnFloatingText(session, p.x, p.y - 1.25, "Ward -${absorbed.roundToInt()}", "#38bdf8", 0.95)
        if (session.activeAetherWardShield <= 0.0) {
            session.activeAetherWardShield = 0.0
            session.activeAetherWardTimer = 0.0
            p.activeBuffs.removeAll { it.kind == BuffKind.ARTIFICER_WARD }
            setStatus(session, "Your Aether Ward shattered!")
        }
    }

    if (!wasBlocked && dmg >= 1.0) {
        sfx.hurt(0f)
        spawnFloatingText(session, p.x, p.y - 1.1, "-${dmg.roundToInt()}", "#ef4444", 0.95)
    }

    consumeArmorDurability(session)
    val finalTaken = if (dmg <= 0.05) 0.0 else max(1.0, dmg)
    p.hp -= finalTaken
    p.hitFlash = 0.24
    p.invulnTimer = 0.35

    if (p.hp <= 0.0) {
        triggerPlayerDeath(session, sourceName, callbacks)
    } else {
        triggerOnPlayerStruckProcs(session, attackerEnemy, finalTaken, wasBlocked, buffs, callbacks)
    }
}
