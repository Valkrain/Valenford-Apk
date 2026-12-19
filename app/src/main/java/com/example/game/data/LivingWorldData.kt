package com.example.game.data

import com.example.game.model.*
import kotlin.math.max
import kotlin.random.Random

const val DAYS_PER_SEASON: Int = 7

fun getSeasonForDay(dayCount: Int): Season =
    Season.entries[((max(1, dayCount) - 1) / DAYS_PER_SEASON) % Season.entries.size]

fun getDayWithinSeason(dayCount: Int): Int =
    ((max(1, dayCount) - 1) % DAYS_PER_SEASON) + 1

fun getSeasonalWeatherModifier(season: Season, weather: WeatherKind): Double = when (season) {
    Season.SPRING -> when (weather) {
        WeatherKind.RAIN -> 1.38
        WeatherKind.CLEAR -> 1.15
        WeatherKind.FOG -> 1.05
        WeatherKind.BLIZZARD -> 0.55
        WeatherKind.HEATWAVE -> 0.65
        WeatherKind.STORM -> 1.0
    }
    Season.SUMMER -> when (weather) {
        WeatherKind.HEATWAVE -> 1.48
        WeatherKind.CLEAR -> 1.32
        WeatherKind.STORM -> 1.18
        WeatherKind.RAIN -> 0.88
        WeatherKind.FOG -> 0.72
        WeatherKind.BLIZZARD -> 0.35
    }
    Season.AUTUMN -> when (weather) {
        WeatherKind.FOG -> 1.42
        WeatherKind.STORM -> 1.25
        WeatherKind.RAIN -> 1.22
        WeatherKind.CLEAR -> 0.90
        WeatherKind.HEATWAVE -> 0.58
        WeatherKind.BLIZZARD -> 0.85
    }
    Season.WINTER -> when (weather) {
        WeatherKind.BLIZZARD -> 1.65
        WeatherKind.FOG -> 1.22
        WeatherKind.RAIN -> 1.15
        WeatherKind.STORM -> 1.05
        WeatherKind.CLEAR -> 0.82
        WeatherKind.HEATWAVE -> 0.42
    }
}

fun rollSeasonalNextWeather(
    zoneId: BiomeId,
    prevWeather: WeatherKind,
    dayPhase: DayPhase? = null,
    season: Season = Season.SPRING,
): WeatherKind {
    val profile = getBiomeClimateProfile(zoneId)
    val effective = getEffectiveWeatherWeights(zoneId, dayPhase)
    val adjusted = LinkedHashMap<WeatherKind, Double>()
    for ((weather, weight) in effective) {
        val prevFactor = when {
            weather != prevWeather -> 1.0
            weather == profile.dominantWeather -> 0.72
            weather == WeatherKind.CLEAR -> 0.65
            else -> 0.45
        }
        adjusted[weather] = weight * prevFactor * getSeasonalWeatherModifier(season, weather)
    }
    val total = adjusted.values.sum()
    if (total <= 0.0) return WeatherKind.CLEAR
    var roll = Random.nextDouble() * total
    for ((weather, w) in adjusted) {
        roll -= w
        if (roll <= 0.0) return weather
    }
    return adjusted.keys.last()
}

fun adaptSeasonalWeatherForBiomeEntry(
    zoneId: BiomeId,
    currentWeather: WeatherKind,
    dayPhase: DayPhase? = null,
    season: Season = Season.SPRING,
): WeatherKind {
    val profile = getBiomeClimateProfile(zoneId)
    val baseWeight = profile.baseWeights[currentWeather] ?: 0
    if (baseWeight <= 0) {
        return rollSeasonalNextWeather(zoneId, currentWeather, dayPhase, season)
    }
    val keepChance = (baseWeight / 100.0 * 0.80).coerceIn(0.10, 0.50)
    if (Random.nextDouble() < keepChance) return currentWeather
    return rollSeasonalNextWeather(zoneId, currentWeather, dayPhase, season)
}

fun getSeasonalCreatureFlavor(season: Season, zoneId: BiomeId): String = when (season) {
    Season.SPRING -> when (zoneId) {
        BiomeId.WOODS -> "Spring thaw awakens stags and lumimoths around Moonleaf blooms."
        BiomeId.COAST -> "Spawning shoals draw seabirds and tide-drakes closer to the reef."
        BiomeId.IRONCRAG -> "Meltwater streams swell beneath highland crags as rams descend."
        else -> "Mild spring breezes coax fresh herbs and wandering wildlife onto the roads."
    }
    Season.SUMMER -> when (zoneId) {
        BiomeId.CALDERA -> "Summer thermals carry ash-wyverns high above volcanic vents."
        BiomeId.COAST -> "Warm surf brings gleaming schools and bold coastal crabs ashore."
        else -> "Long sunlit afternoons drive beasts deep into shaded thickets."
    }
    Season.AUTUMN -> when (zoneId) {
        BiomeId.WOODS -> "Crisp autumn winds scatter amber leaves while packs prowl early dusk."
        BiomeId.RUINS -> "Autumn mists thicken over old masonry, stirring restless shades."
        else -> "Brisk autumn gales speed caravans rushing supplies before first frost."
    }
    Season.WINTER -> when (zoneId) {
        BiomeId.IRONCRAG -> "Heavy mountain snows push frostmane beasts near the lower passes."
        BiomeId.CALDERA -> "Even in dead winter, caldera vents hiss with scorching steam."
        else -> "Sharp winter chill sharpens wolves' hunger along lonely crossroads."
    }
}

data class SeasonalHerbBoost(
    val bonusHerbQty: Int = 0,
    val bonusFeyDustChance: Double = 0.0,
    val bonusAmberChance: Double = 0.0,
    val note: String? = null,
)

fun getSeasonalHerbBoost(season: Season, isBerry: Boolean): SeasonalHerbBoost = when (season) {
    Season.SPRING -> if (isBerry) {
        SeasonalHerbBoost(bonusHerbQty = 1, note = "Spring Bloom")
    } else {
        SeasonalHerbBoost(bonusHerbQty = 1, bonusFeyDustChance = 0.22, note = "Spring Bloom")
    }
    Season.SUMMER -> if (isBerry) {
        SeasonalHerbBoost(bonusHerbQty = 2, note = "Summer Harvest")
    } else {
        SeasonalHerbBoost(bonusHerbQty = 0, bonusFeyDustChance = 0.12, note = "Summer Pollen")
    }
    Season.AUTUMN -> SeasonalHerbBoost(
        bonusHerbQty = if (isBerry) 1 else 0,
        bonusAmberChance = 0.22,
        note = "Autumn Resin",
    )
    Season.WINTER -> SeasonalHerbBoost(
        bonusHerbQty = 0,
        bonusFeyDustChance = 0.18,
        note = "Winter Frost-Bloom",
    )
}

data class SeasonalFishingBonus(
    val tierLuckBonus: Double,
    val trophyWeightBonus: Double,
    val preferredFamily: FishFamily?,
    val familyMult: Double,
    val label: String,
)

fun getSeasonalFishingBonus(season: Season): SeasonalFishingBonus = when (season) {
    Season.SPRING -> SeasonalFishingBonus(0.08, 0.06, FishFamily.STREAM, 1.35, "Spring Spawning")
    Season.SUMMER -> SeasonalFishingBonus(0.06, 0.12, FishFamily.COAST_REEF, 1.35, "Summer Currents")
    Season.AUTUMN -> SeasonalFishingBonus(0.11, 0.09, FishFamily.MARSH_LAKE, 1.40, "Autumn Tide")
    Season.WINTER -> SeasonalFishingBonus(0.10, 0.14, FishFamily.MYSTIC_ABYSSAL, 1.40, "Winter Deepwater")
}

data class TravelingNpcSpec(
    val id: String,
    val name: String,
    val title: String,
    val role: NpcRole,
    val shirtColor: String,
    val hairColor: String,
    val skinColor: String,
    val opensMarket: MarketKind? = null,
    val opensForge: Boolean = false,
    val routeOffset: Int,
)

val TRAVELING_NPC_SPECS: List<TravelingNpcSpec> = listOf(
    TravelingNpcSpec(
        id = "traveler_caravan_merchant",
        name = "Merchant Varik",
        title = "Silkroad Caravan Master",
        role = NpcRole.MERCHANT,
        shirtColor = "#7c2d12",
        hairColor = "#292524",
        skinColor = "#c98e68",
        opensMarket = MarketKind.CARAVAN_EXCHANGE,
        routeOffset = 0,
    ),
    TravelingNpcSpec(
        id = "traveler_wandering_scholar",
        name = "Scholar Lyris",
        title = "Itinerant Rune-Scholar",
        role = NpcRole.SCHOLAR,
        shirtColor = "#312e81",
        hairColor = "#e2e8f0",
        skinColor = "#f2cbb0",
        routeOffset = 1,
    ),
    TravelingNpcSpec(
        id = "traveler_pilgrim_healer",
        name = "Pilgrim Mireth",
        title = "Wayfaring Sun-Pilgrim",
        role = NpcRole.HEALER,
        shirtColor = "#e2e8f0",
        hairColor = "#92400e",
        skinColor = "#dfb08c",
        routeOffset = 2,
    ),
    TravelingNpcSpec(
        id = "traveler_campfire_minstrel",
        name = "Bard Corvus",
        title = "Wandering Hearth-Minstrel",
        role = NpcRole.HERALD,
        shirtColor = "#9d174d",
        hairColor = "#1f2937",
        skinColor = "#e8bfa0",
        routeOffset = 3,
    ),
    TravelingNpcSpec(
        id = "traveler_bounty_hunter",
        name = "Bounty-Tracker Kael",
        title = "Iron-Writ Hunter",
        role = NpcRole.RANGER,
        shirtColor = "#3f3f46",
        hairColor = "#451a03",
        skinColor = "#c68c63",
        routeOffset = 4,
    ),
    TravelingNpcSpec(
        id = "traveler_rival_ranger",
        name = "Pathfinder Sera",
        title = "Dawnblade Rival",
        role = NpcRole.SCOUT,
        shirtColor = "#065f46",
        hairColor = "#991b1b",
        skinColor = "#f2cbb0",
        routeOffset = 5,
    ),
    TravelingNpcSpec(
        id = "npc_malen_riftwatcher",
        name = "Rift-Seer Malen",
        title = "Astral Surveyor",
        role = NpcRole.SCHOLAR,
        shirtColor = "#4338ca",
        hairColor = "#cbd5e1",
        skinColor = "#e8bfa0",
        routeOffset = 6,
    ),
)

val TRAVELER_ROUTE_ANCHORS: Map<BiomeId, Pair<Double, Double>> = mapOf(
    BiomeId.VALENFORD to (174.0 to 191.0),
    BiomeId.WOODS to (186.0 to 179.0),
    BiomeId.IRONCRAG to (187.0 to 184.0),
    BiomeId.COAST to (183.0 to 244.0),
    BiomeId.CALDERA to (183.0 to 189.0),
    BiomeId.RUINS to (167.0 to 181.0),
)

data class HiddenLoreShrineSpec(
    val id: String,
    val name: String,
    val biome: BiomeId,
    val anchorX: Double,
    val anchorY: Double,
    val inscription: String,
    val chronicleId: String,
    val rumorId: String,
    val ghostStoryNight: String,
)

val HIDDEN_LORE_SHRINES: List<HiddenLoreShrineSpec> = listOf(
    HiddenLoreShrineSpec(
        id = "lore_shrine_valenford",
        name = "Silverwind Covenant Stele",
        biome = BiomeId.VALENFORD,
        anchorX = 144.0,
        anchorY = 242.0,
        inscription = "Carved along Silverwind Brook before Valenford's walls rose: 'Four halls, one anvil; let no winter divide hearth from highland road.'",
        chronicleId = "chronicle_accord",
        rumorId = "old_forge_accord",
        ghostStoryNight = "Lantern-bearers claim a phantom wagon driver still halts beside this stele at midnight, counting phantom crates of dwarven coal before vanishing into mist.",
    ),
    HiddenLoreShrineSpec(
        id = "lore_shrine_woods",
        name = "Moss-Carved Elder Obelisk",
        biome = BiomeId.WOODS,
        anchorX = 84.0,
        anchorY = 140.0,
        inscription = "Silver runes wind up the mossy plinth: 'Where yew roots drink deep, wardens swore silence so the elder forest might endure.'",
        chronicleId = "chronicle_blight",
        rumorId = "timberwatch_hollowroot",
        ghostStoryNight = "When dusk fog settles over Whispering Woods, hollow lantern-wisps circle this obelisk—guides say they are the spirits of lost trail-wardens pointing toward Hollowroot.",
    ),
    HiddenLoreShrineSpec(
        id = "lore_shrine_ironcrag",
        name = "Stonewarden Boundary Cairn",
        biome = BiomeId.IRONCRAG,
        anchorX = 296.0,
        anchorY = 208.0,
        inscription = "Hammer-chiselled granite marks the clan border: 'Honest iron tempers the valley; oath-breakers answer to the peak.'",
        chronicleId = "chronicle_ironcrag",
        rumorId = "ironcrag_vane_pact",
        ghostStoryNight = "Miners whisper that on freezing nights, spectral pickaxes ring inside the abandoned shafts nearby—echoing the dwarven surveyors who refused to leave the seam.",
    ),
    HiddenLoreShrineSpec(
        id = "lore_shrine_coast",
        name = "Sunken Mariner Pillar",
        biome = BiomeId.COAST,
        anchorX = 94.0,
        anchorY = 218.0,
        inscription = "Barnacled limestone bears a compass rose: 'To all sailors beneath squall and starlight, the Tideward lantern never goes out.'",
        chronicleId = "chronicle_accord",
        rumorId = "smugglers_cove_stash",
        ghostStoryNight = "Fishermen swear a ghostly brass bell tolls under the surf when squalls blow in—warning ships away from the Sunken Sea-Cavern rocks.",
    ),
    HiddenLoreShrineSpec(
        id = "lore_shrine_caldera",
        name = "Ember-Oath Monolith",
        biome = BiomeId.CALDERA,
        anchorX = 122.0,
        anchorY = 142.0,
        inscription = "Obsidian letters glow faint amber: 'The deep mountain remembers every hammer blow struck in courage.'",
        chronicleId = "chronicle_caldera",
        rumorId = "caldera_volcanic_anvil",
        ghostStoryNight = "Ash-prospectors tell of crimson silhouettes marching across the basalt ridge after sundown—embers of the old deep-mine guild still guarding the mithril veins.",
    ),
    HiddenLoreShrineSpec(
        id = "lore_shrine_ruins",
        name = "Weeping Bell Reliquary",
        biome = BiomeId.RUINS,
        anchorX = 112.0,
        anchorY = 120.0,
        inscription = "A cracked silver plaque endures amidst ruin: 'Here stood the garrison bell of Silverwind South. Remember who kept faith before the Pale Crown.'",
        chronicleId = "chronicle_malakor",
        rumorId = "veyra_malakor_notes",
        ghostStoryNight = "At the stroke of night, pale blue embers drift around this reliquary as the fallen knights' phantom roll-call drifts across the broken flagstones.",
    ),
)

val LIVING_WORLD_NPC_PROFILES: Map<String, NpcProfile> = mapOf(
    "traveler_caravan_merchant" to NpcProfile(
        id = "traveler_caravan_merchant",
        title = "Silkroad Caravan Master",
        faction = "Free Road Guild",
        dispositionNote = "Shrewd, well-traveled, always tracking gemstone and reagent demand.",
        mannerism = "Adjusts brass caravan scales dangling beside a velvet gem pouch.",
        gender = CharacterGender.MALE,
        hairStyle = HairStyle.SWEPT,
        facialHair = FacialHairStyle.GOATEE,
        chestArchetype = ItemArchetype.TUNIC,
        chestMaterial = MaterialId.LEATHER,
        chestTrim = TrimStyle.GOLD,
        headArchetype = ItemArchetype.CAP,
        headMaterial = MaterialId.LEATHER,
        headDye = "#7c2d12",
        headTrim = TrimStyle.GOLD,
        cloakColor = "#92400e",
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "Fresh gems, linings, and artificer cores straight off the caravan!",
                "Every realm pays differently when the seasons turn.",
            ),
            night = listOf("Keep a lit lantern near the wagon—bandits love dark roads."),
        ),
    ),
    "traveler_wandering_scholar" to NpcProfile(
        id = "traveler_wandering_scholar",
        title = "Itinerant Rune-Scholar",
        faction = "Silverwind Collegium",
        dispositionNote = "Curious, encyclopedic, delights in lost blueprints and ancient monoliths.",
        mannerism = "Sketches weathered shrine rubbings into a brass-clasped field folio.",
        gender = CharacterGender.FEMALE,
        hairStyle = HairStyle.LONG,
        facialHair = FacialHairStyle.NONE,
        chestArchetype = ItemArchetype.TUNIC,
        chestMaterial = MaterialId.OAK,
        chestTrim = TrimStyle.AZURE,
        cloakColor = "#312e81",
        weaponArchetype = ItemArchetype.WARSTAFF,
        weaponMaterial = MaterialId.YEW,
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "Rare crafting schematics hide in forgotten chests and elder shrines!",
                "Have you noticed how the realm shrines shift with the seasons?",
            ),
            night = listOf("By starlight, old shrine inscriptions shimmer clearest."),
        ),
    ),
    "traveler_pilgrim_healer" to NpcProfile(
        id = "traveler_pilgrim_healer",
        title = "Wayfaring Sun-Pilgrim",
        faction = "Order of Light",
        dispositionNote = "Gentle, tireless, tends wounds of travelers far from Valenford.",
        mannerism = "Warms hands over an alabaster sun-censer hung from her belt.",
        gender = CharacterGender.FEMALE,
        hairStyle = HairStyle.BRAID,
        facialHair = FacialHairStyle.NONE,
        chestArchetype = ItemArchetype.TUNIC,
        chestMaterial = MaterialId.LEATHER,
        chestTrim = TrimStyle.GOLD,
        headArchetype = ItemArchetype.HOOD,
        headMaterial = MaterialId.LEATHER,
        headDye = "#cbd5e1",
        headTrim = TrimStyle.GOLD,
        cloakColor = "#f1f5f9",
        weaponArchetype = ItemArchetype.SCEPTER,
        weaponMaterial = MaterialId.COPPER,
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "Step close if the road wore you thin—light welcomes every wanderer.",
                "Carry bandages into caves; many wounded travelers never make it back.",
            ),
            night = listOf("My lantern burns until dawn for any weary soul on the trail."),
        ),
    ),
    "traveler_campfire_minstrel" to NpcProfile(
        id = "traveler_campfire_minstrel",
        title = "Wandering Hearth-Minstrel",
        faction = "Free Road Guild",
        dispositionNote = "Theatrical storyteller who trades camp songs by day and ghost tales after dusk.",
        mannerism = "Plucks a carved yew lute while glancing slyly toward the shadows.",
        gender = CharacterGender.MALE,
        hairStyle = HairStyle.SWEPT,
        facialHair = FacialHairStyle.MUSTACHE,
        chestArchetype = ItemArchetype.TUNIC,
        chestMaterial = MaterialId.LEATHER,
        chestTrim = TrimStyle.CRIMSON,
        headArchetype = ItemArchetype.CAP,
        headMaterial = MaterialId.LEATHER,
        headDye = "#9d174d",
        headTrim = TrimStyle.GOLD,
        cloakColor = "#831843",
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "A traveling ballad restores weary boots faster than stale rations!",
                "Wait till dusk—that's when the valley's ghost stories wake up.",
            ),
            night = listOf("Gather close... hear the tale of the Pale Bell and the Ash-Miners?"),
        ),
    ),
    "traveler_bounty_hunter" to NpcProfile(
        id = "traveler_bounty_hunter",
        title = "Iron-Writ Hunter",
        faction = "Free Road Guild",
        dispositionNote = "Pragmatic tracker hunting elites, ambushers, and dungeon beasts.",
        mannerism = "Checks notched bolts in a steel quiver while scanning tracks in the dirt.",
        gender = CharacterGender.MALE,
        hairStyle = HairStyle.SHORT,
        facialHair = FacialHairStyle.STUBBLE,
        chestArchetype = ItemArchetype.JERKIN,
        chestMaterial = MaterialId.STEEL,
        chestTrim = TrimStyle.BRASS,
        cloakColor = "#27272a",
        weaponArchetype = ItemArchetype.CROSSBOW,
        weaponMaterial = MaterialId.STEEL,
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "Check Valenford's Bounty Board—or ask me where the big quarry prowls.",
                "Quenched blades and silver arrows pay for themselves tenfold.",
            ),
            night = listOf("Predators stalk closer once darkness drops."),
        ),
    ),
    "traveler_rival_ranger" to NpcProfile(
        id = "traveler_rival_ranger",
        title = "Dawnblade Rival",
        faction = "Free Road Guild",
        dispositionNote = "Competitive, sharp-eyed adventurer racing you to chart realms and bosses.",
        mannerism = "Spins a silver-quenched dagger and grins at your equipped gear.",
        gender = CharacterGender.FEMALE,
        hairStyle = HairStyle.PONYTAIL,
        facialHair = FacialHairStyle.NONE,
        chestArchetype = ItemArchetype.JERKIN,
        chestMaterial = MaterialId.MITHRIL,
        chestTrim = TrimStyle.GOLD,
        cloakColor = "#064e3b",
        weaponArchetype = ItemArchetype.SHORTSWORD,
        weaponMaterial = MaterialId.MITHRIL,
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "Trying to beat my realm survey pace? Good luck keeping up!",
                "Forged anything Masterwork yet, rival?",
            ),
            night = listOf("Smart explorers carry lanterns and Aether Wards after sundown."),
        ),
    ),
    "npc_malen_riftwatcher" to NpcProfile(
        id = "npc_malen_riftwatcher",
        title = "Astral Surveyor",
        faction = "Silverwind Collegium",
        dispositionNote = "Eccentric astronomer tracking Starfall, Blood Moon, and Ember-Storm anomalies as signs of thinning valley wards.",
        mannerism = "Peers briefly through a cracked smoked-glass astrolabe toward the horizon.",
        gender = CharacterGender.MALE,
        hairStyle = HairStyle.SWEPT,
        facialHair = FacialHairStyle.GOATEE,
        chestArchetype = ItemArchetype.TUNIC,
        chestMaterial = MaterialId.OBSIDIAN,
        chestTrim = TrimStyle.AZURE,
        cloakColor = "#312e81",
        offhandArchetype = ItemArchetype.ARCANE_ORB,
        offhandMaterial = MaterialId.OBSIDIAN,
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "Mark the obelisks when the sky goes amber—the Accord wards breathe thin!",
                "Starfall glass hums on the exact note Alchemist Mira warned the Collegium about.",
            ),
            night = listOf(
                "Count the fissures by starlight; a Blood Moon always answers the Pale Crown.",
                "Keep your eyes on the zenith—rifts never ask permission before opening.",
            ),
        ),
    ),
)

fun buildLivingWorldDialogueTree(
    npcId: String,
    quests: List<QuestProgress>,
    ctx: DialogueContext,
): Map<String, DialogueNode>? {
    val charName = ctx.appearance?.name?.trim()?.ifEmpty { null } ?: "traveler"
    val isDarkHours = ctx.dayPhase == DayPhase.DUSK || ctx.dayPhase == DayPhase.NIGHT

    if (npcId.startsWith("__lore_shrine_")) {
        val shrineId = npcId.removePrefix("__")
        val spec = HIDDEN_LORE_SHRINES.firstOrNull { it.id == shrineId } ?: return null
        val choices = mutableListOf(
            DialogueChoice(
                label = "Meditate upon the inscription (+Blessing & Lore)",
                nextNodeId = "blessing",
                effect = DialogueEffect(
                    markLoreShrineId = spec.id,
                    unlockChronicleId = spec.chronicleId,
                    unlockRumorId = spec.rumorId,
                    healAndRestore = true,
                ),
            ),
        )
        if (isDarkHours) {
            choices += DialogueChoice(
                label = "[Nightfall] Listen to the shrine's lingering ghost whisper",
                nextNodeId = "ghost_whisper",
                effect = DialogueEffect(
                    giveFame = 8,
                    giveSkillXp = SkillId.RUNECRAFT to 0.55,
                    unlockRumorId = spec.rumorId,
                ),
            )
        }
        choices += DialogueChoice("Step back reverently.")
        return mapOf(
            "root" to DialogueNode(
                id = "root",
                speaker = spec.name,
                text = "${spec.inscription}\n\nAncient runes pulse softly along the carved plinth.",
                choices = choices,
            ),
            "blessing" to DialogueNode(
                id = "blessing",
                speaker = spec.name,
                text = "Warm starlight washes through your spirit, mending wounds and etching old valley lore into your memory.",
                choices = listOf(DialogueChoice("Walk onward.")),
            ),
            "ghost_whisper" to DialogueNode(
                id = "ghost_whisper",
                speaker = "${spec.name} (Echo)",
                text = spec.ghostStoryNight,
                choices = listOf(DialogueChoice("Remember the tale.")),
            ),
        )
    }

    return when (npcId) {
        "traveler_caravan_merchant" -> mapOf(
            "root" to DialogueNode(
                id = "root",
                speaker = "Merchant Varik",
                text = "Well met on the road, $charName! My caravan circles every realm seeking gems, linings, and artificer components. Browse my wagon stock anytime—or hear what the roads are paying.",
                choices = listOf(
                    DialogueChoice("Open Caravan Exchange", nextNodeId = "__OPEN_MARKET__"),
                    DialogueChoice(
                        "Any trade news from the outer roads?",
                        nextNodeId = "trade_news",
                        effect = DialogueEffect(unlockRumorId = "frontier_highways"),
                    ),
                    DialogueChoice("Safe trails, Varik."),
                ),
            ),
            "trade_news" to DialogueNode(
                id = "trade_news",
                speaker = "Merchant Varik",
                text = "Socketed gems and tailored armor linings are the hottest craft in six realms! My packs always carry raw gems, Shadowweave or Runesilk kits, and Aether Ward cores if you're heading into a ruin.",
                choices = listOf(
                    DialogueChoice("Let's see your wares.", nextNodeId = "__OPEN_MARKET__"),
                    DialogueChoice("Back", nextNodeId = "root"),
                ),
            ),
        )

        "traveler_wandering_scholar" -> mapOf(
            "root" to DialogueNode(
                id = "root",
                speaker = "Scholar Lyris",
                text = "Ah, another keen-eyed wanderer! I migrate from biome to biome sketching forgotten shrines and deciphering lost crafting blueprints, $charName.",
                choices = listOf(
                    DialogueChoice(
                        "Study Rare Blueprint Schematics (75g -> Unlock Blueprint)",
                        nextNodeId = "blueprint_studied",
                        effect = DialogueEffect(
                            takeGold = 75,
                            teachRareBlueprint = true,
                            giveSkillXp = SkillId.RUNECRAFT to 0.75,
                        ),
                        requiresSkill = null,
                    ),
                    DialogueChoice(
                        "Share notes on hidden Lore Shrines across the realms",
                        nextNodeId = "shrine_lore",
                        effect = DialogueEffect(
                            giveSkillXp = SkillId.CARTOGRAPHY to 0.5,
                            unlockChronicleId = "chronicle_accord",
                        ),
                    ),
                    if (isDarkHours) {
                        DialogueChoice(
                            "[Dusk/Night] Tell me a phantom tale from your archive notes",
                            nextNodeId = "ghost_tale",
                            effect = DialogueEffect(giveFame = 6, unlockRumorId = "veyra_malakor_notes"),
                        )
                    } else {
                        DialogueChoice("Ask about transmutation & runic craft", nextNodeId = "craft_advice")
                    },
                    DialogueChoice("Fair travels, Scholar."),
                ),
            ),
            "blueprint_studied" to DialogueNode(
                id = "blueprint_studied",
                speaker = "Scholar Lyris",
                text = "Splendid! Study those proportions closely—take the schematic back to any Master Anvil or Field Forge to craft it cleanly. (If you already mastered all four rare blueprints, I've sharpened your Runecraft intuition instead.)",
                choices = listOf(DialogueChoice("Back", nextNodeId = "root"), DialogueChoice("Thank you, Lyris.")),
            ),
            "shrine_lore" to DialogueNode(
                id = "shrine_lore",
                speaker = "Scholar Lyris",
                text = "Six forgotten Lore Shrines stand quiet watch outside town walls—in Valenford's south meadow, Whispering Woods' western glade, Ironcrag's ridge, Sunlit Coast's western shore, Ashen Caldera's rim, and the Haunted Ruins.",
                choices = listOf(DialogueChoice("Back", nextNodeId = "root")),
            ),
            "craft_advice" to DialogueNode(
                id = "craft_advice",
                speaker = "Scholar Lyris",
                text = "Use Alchemy Transmutation to step Copper all the way to Obsidian or upgrade rough Garnets up to Arcane Fire Opals. Pair them with a quenched blade and a socketed weapon for unmatched synergy.",
                choices = listOf(DialogueChoice("Back", nextNodeId = "root")),
            ),
            "ghost_tale" to DialogueNode(
                id = "ghost_tale",
                speaker = "Scholar Lyris",
                text = "In the Haunted Ruins, patrols say a silent bell tolls at midnight from the Weeping Reliquary—not to curse the living, but to call lost rangers home before Malakor's knights march.",
                choices = listOf(DialogueChoice("Back", nextNodeId = "root")),
            ),
        )

        "traveler_pilgrim_healer" -> mapOf(
            "root" to DialogueNode(
                id = "root",
                speaker = "Pilgrim Mireth",
                text = "Dawn's warmth upon your pack, $charName. I walk the six highways tending wounded souls who stray too far from Valenford's Sanctuary.",
                choices = listOf(
                    DialogueChoice(
                        "Receive Pilgrim Blessing (Restore Vitals & +Rest)",
                        nextNodeId = "healed",
                        effect = DialogueEffect(healAndRestore = true, giveReputation = 2),
                    ),
                    DialogueChoice(
                        "Share road rations & ask about survival trails",
                        nextNodeId = "pilgrim_tips",
                        effect = DialogueEffect(unlockRumorId = "survival_brook_rest", giveSkillXp = SkillId.SURVIVAL to 0.4),
                    ),
                    DialogueChoice("Walk in peace, Pilgrim."),
                ),
            ),
            "healed" to DialogueNode(
                id = "healed",
                speaker = "Pilgrim Mireth",
                text = "There—your breath steadies and your limbs mend. Always carry Bandages into ancient ruins; stranded explorers owe their lives to spare linen.",
                choices = listOf(DialogueChoice("Gratitude, Mireth.")),
            ),
            "pilgrim_tips" to DialogueNode(
                id = "pilgrim_tips",
                speaker = "Pilgrim Mireth",
                text = "When storms or frostbite creep in, a Stormpelt or Shadowweave lining stitched into your cloak cuts exposure dramatically.",
                choices = listOf(DialogueChoice("Back", nextNodeId = "root")),
            ),
        )

        "traveler_campfire_minstrel" -> mapOf(
            "root" to DialogueNode(
                id = "root",
                speaker = "Bard Corvus",
                text = "Pull up a stone by the road, $charName! Today's wind carries new verses—want a Hearth Ballad to restore your stride, or something stranger?",
                choices = listOf(
                    DialogueChoice(
                        "Listen to a Hearth Ballad (+Rest & Road Buff)",
                        nextNodeId = "song_played",
                        effect = DialogueEffect(grantCampSongBuff = true, giveSkillXp = SkillId.ATHLETICS to 0.35),
                    ),
                    DialogueChoice(
                        if (isDarkHours) "[Dusk/Night] Tell me a Ghost Story from the Six Realms" else "Share a Ghost Story from the Haunted Ruins",
                        nextNodeId = "ghost_story",
                        effect = DialogueEffect(
                            giveFame = 8,
                            unlockChronicleId = "chronicle_malakor",
                            unlockRumorId = "lich_citadel_ledger",
                        ),
                    ),
                    DialogueChoice("Play on, minstrel."),
                ),
            ),
            "song_played" to DialogueNode(
                id = "song_played",
                speaker = "Bard Corvus",
                text = "A brisk marching chord rings across the road! Your shoulders lighten and fatigue melts away.",
                choices = listOf(DialogueChoice("Encore another time!")),
            ),
            "ghost_story" to DialogueNode(
                id = "ghost_story",
                speaker = "Bard Corvus",
                text = if (isDarkHours) {
                    "Listen low, $charName... They say when the Moon turns mist-grey, spectral caravan bells chime beside every crossroad Waystone—and those who answer the Weeping Bell Reliquary in the Ruins hear Malakor's own pre-fall regrets."
                } else {
                    "Wait until dusk falls and I'll chill your marrow! For now, know that the pale echoes circling the Ruins remember every Accord oath ever broken."
                },
                choices = listOf(DialogueChoice("A chilling tale.", nextNodeId = "root")),
            ),
        )

        "traveler_bounty_hunter" -> mapOf(
            "root" to DialogueNode(
                id = "root",
                speaker = "Bounty-Tracker Kael",
                text = "Eyes sharp, $charName. I patrol between biomes tracking elite beasts and dungeon ambushers. You've downed ${ctx.defeatedElites.size} elite quarry so far.",
                choices = listOf(
                    DialogueChoice(
                        "Compare quarry notes (+Tactics XP)",
                        nextNodeId = "quarry_tips",
                        effect = DialogueEffect(giveSkillXp = SkillId.TACTICS to 0.55, unlockRumorId = "reputation_fame_ways"),
                    ),
                    DialogueChoice("Where should I hunt next?", nextNodeId = "hunt_leads"),
                    DialogueChoice("Good hunting, Kael."),
                ),
            ),
            "quarry_tips" to DialogueNode(
                id = "quarry_tips",
                speaker = "Bounty-Tracker Kael",
                text = "Quench weapons at the Forge for permanent Fire, Frost, or Venom resonance—and socket a Garnet or Ruby before stepping into dungeon crypts.",
                choices = listOf(DialogueChoice("Back", nextNodeId = "root")),
            ),
            "hunt_leads" to DialogueNode(
                id = "hunt_leads",
                speaker = "Bounty-Tracker Kael",
                text = "Check the Valenford Bounty Board for rotating guild contracts, or watch dungeon rooms for rare Glimmer Sprites and ambushing raiders.",
                choices = listOf(DialogueChoice("Back", nextNodeId = "root")),
            ),
        )

        "traveler_rival_ranger" -> mapOf(
            "root" to DialogueNode(
                id = "root",
                speaker = "Pathfinder Sera",
                text = "Well, look who made it out this far—$charName! Word has your Fame at ${ctx.fame}. Think you've charted more of the frontier than me?",
                choices = listOf(
                    DialogueChoice(
                        "Trade trail tactics & race waypoints (+Cartography XP)",
                        nextNodeId = "rival_banter",
                        effect = DialogueEffect(
                            giveSkillXp = SkillId.CARTOGRAPHY to 0.55,
                            giveFame = 5,
                            unlockRumorId = "tidewatch_lighthouse_notes",
                        ),
                    ),
                    DialogueChoice("See you at the next crossroads, Sera."),
                ),
            ),
            "rival_banter" to DialogueNode(
                id = "rival_banter",
                speaker = "Pathfinder Sera",
                text = "Not bad! Keep tailoring weatherproof linings and tuning your craft focus—I want a fair race when we cross paths at the next biome gate.",
                choices = listOf(DialogueChoice("Count on it.")),
            ),
        )

        "npc_malen_riftwatcher" -> mapOf(
            "root" to DialogueNode(
                id = "root",
                speaker = "Rift-Seer Malen",
                text = "Hold still—you're casting a slight astral shadow, $charName! Every Starfall tremor, Blood Moon, and Ember-Storm across the six realms beats to the same cracked drum beneath the Haunted Ruins.",
                choices = listOf(
                    DialogueChoice(
                        "What are the Astral Rift Obelisks measuring?",
                        nextNodeId = "malen_rifts",
                        effect = DialogueEffect(
                            unlockRumorId = "astral_rift_obelisks",
                            giveSkillXp = SkillId.RUNECRAFT to 0.5,
                        ),
                    ),
                    DialogueChoice(
                        if (isDarkHours) "[Dusk/Night] Read tonight's sky anomalies (+Lore & Fame)" else "Does Alchemist Mira share your Collegium readings?",
                        nextNodeId = if (isDarkHours) "malen_night_sky" else "malen_mira",
                        effect = if (isDarkHours) {
                            DialogueEffect(giveFame = 8, unlockChronicleId = "chronicle_malakor", unlockRumorId = "astral_rift_obelisks")
                        } else {
                            DialogueEffect(unlockRumorId = "veyra_malakor_notes")
                        },
                    ),
                    DialogueChoice("Clear skies, Malen."),
                ),
            ),
            "malen_rifts" to DialogueNode(
                id = "malen_rifts",
                speaker = "Rift-Seer Malen",
                text = "Think of them as tuning forks planted along Magister Caldris's old ley-lines! When the Pale Crown shifts or a storm tears over the valley, Starfall glass collects around those stones—proving the ancient wards need steady tending, not blind pride.",
                choices = listOf(DialogueChoice("Back.", nextNodeId = "root"), DialogueChoice("Fascinating warning.")),
            ),
            "malen_mira" to DialogueNode(
                id = "malen_mira",
                speaker = "Rift-Seer Malen",
                text = "The Collegium cast Mira out for saying the wards were rotting; they merely laughed at me and sent me out on the roads with a cracked astrolabe. Between us, both Scholar Veyra and Mira read the math clearer than the whole council hall.",
                choices = listOf(DialogueChoice("Back.", nextNodeId = "root"), DialogueChoice("Keep tracking the skies.")),
            ),
            "malen_night_sky" to DialogueNode(
                id = "malen_night_sky",
                speaker = "Rift-Seer Malen",
                text = "Look east of zenith—that pale needle isn't a comet! Whenever the veil thins after dusk, Rift sparks drift closest to ancient shrines and obelisks. Mind your footing if the sky turns crimson tonight.",
                choices = listOf(DialogueChoice("Back.", nextNodeId = "root"), DialogueChoice("I'll watch the stars.")),
            ),
        )

        else -> null
    }
}
