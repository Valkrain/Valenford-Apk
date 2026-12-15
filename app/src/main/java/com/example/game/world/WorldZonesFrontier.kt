package com.example.game.world

import com.example.game.model.*
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin

internal fun generateCoastZone(rng: SeededRng): ZoneData {
    val (tiles, biomes) = createBlankBiomeGrid(BiomeId.COAST, rng) { x, y, r ->
        val coastLine = 276.0 + sin(x * 0.045) * 11.0 + cos(x * 0.02) * 6.0
        when {
            y > coastLine -> TileType.WATER
            y > coastLine - 24 -> TileType.SAND
            y > coastLine - 48 -> if (r < 0.52) TileType.SAND else TileType.GRASS
            else -> if (r < 0.8) TileType.GRASS else TileType.DIRT
        }
    }

    for (x in 3 until 164) {
        val ry = (138.0 + sin(x * 0.06) * 7.0).roundToInt()
        for (dy in -1..1) tiles[ry + dy][x] = TileType.WATER
    }

    val roadMask = BooleanArray(MAP_SIZE * MAP_SIZE)
    carveWindingRoad(tiles, 190, 9, 190, 272, 1.1, roadMask = roadMask)
    carveWindingRoad(tiles, 190, 190, 371, 190, 1.9, roadMask = roadMask)
    carveWindingRoad(tiles, 190, 252, 48, 252, 2.5, TileType.SAND, roadMask = roadMask)
    for (y in 266..328) {
        tiles[y][189] = TileType.BRIDGE
        tiles[y][190] = TileType.BRIDGE
    }
    carveSecretEnclosure(tiles, 336, 224, TileType.SAND, PortalDirection.W)
    addBorderWalls(tiles)

    val z = ZoneBuilder(BiomeId.COAST, tiles, biomes, rng, roadMask = roadMask)

    z.addPortal(ZonePortal("portal_coast_val", BiomeId.COAST, BiomeId.VALENFORD, "Town of Valenford", 190, 9, 190.0, 365.0, PortalDirection.N))
    z.addPortal(ZonePortal("portal_coast_ruins", BiomeId.COAST, BiomeId.RUINS, "Haunted Ruins", 371, 190, 15.0, 190.0, PortalDirection.E))

    z.addBuilding(BuildingPortal(
        id = "bldg_harbor", name = "Sunlit Harbor Chandlery", subtitle = "Coastal Provisioner Hub", kind = BuildingKind.HARBOR,
        interiorId = "interior_harbor", zoneId = BiomeId.COAST, overworldX = 183, overworldY = 264, doorX = 183, doorY = 266,
        interiorMap = createInteriorMap(13, 13, TileType.WOOD_FLOOR, TileType.CARPET, BiomeId.COAST),
        spawnX = 6.0, spawnY = 10.2, exitDoorX = 6.0, exitDoorY = 12.0, ambientRgb = Triple(172, 162, 144),
    ))
    z.addBuilding(BuildingPortal(
        id = "bldg_coast_tower", name = "Cliffside Tidewatch Tower", subtitle = "Coastal Lighthouse",
        kind = BuildingKind.WATCHTOWER, interiorId = "interior_coast_tower", zoneId = BiomeId.COAST,
        overworldX = 292, overworldY = 166, doorX = 292, doorY = 168,
        interiorMap = createDungeonInteriorMap(BiomeId.COAST, DungeonVariant.WATCHTOWER),
        spawnX = 7.0, spawnY = 12.2, exitDoorX = 7.0, exitDoorY = 14.0, ambientRgb = Triple(162, 170, 178),
    ))
    z.addBuilding(BuildingPortal(
        id = "bldg_coast_cavern", name = "Sunken Sea-Cavern", subtitle = "Tier I Grotto Dungeon",
        kind = BuildingKind.CAVE_GROTTO, interiorId = "interior_coast_cavern", zoneId = BiomeId.COAST,
        overworldX = 64, overworldY = 212, doorX = 64, doorY = 214,
        interiorMap = createDungeonInteriorMap(BiomeId.COAST, DungeonVariant.CAVERN, secretOnEast = false),
        spawnX = DUNGEON_SPAWN_X, spawnY = DUNGEON_SPAWN_Y, exitDoorX = DUNGEON_EXIT_X, exitDoorY = DUNGEON_EXIT_Y,
        ambientRgb = Triple(96, 134, 148), isDungeon = true,
    ))
    z.addBuilding(BuildingPortal(
        id = "bldg_coast_secret", name = "Tidecaller Sanctum", subtitle = "Secret Sea Grotto",
        kind = BuildingKind.SECRET_SANCTUM, interiorId = "interior_coast_secret", zoneId = BiomeId.COAST,
        overworldX = 336, overworldY = 222, doorX = 336, doorY = 224,
        interiorMap = createDungeonInteriorMap(BiomeId.COAST, DungeonVariant.SANCTUM),
        spawnX = 7.0, spawnY = 12.2, exitDoorX = 7.0, exitDoorY = 14.0, ambientRgb = Triple(118, 168, 182), isSecret = true, discovered = false,
    ))
    z.addBuilding(BuildingPortal(
        id = "bldg_coast_fisher_hut", name = "Driftwood Fisher's Hut", subtitle = "Silverwind Mouth",
        kind = BuildingKind.HERMIT_SHACK, interiorId = "interior_coast_fisher_hut", zoneId = BiomeId.COAST,
        overworldX = 78, overworldY = 118, doorX = 78, doorY = 120,
        interiorMap = createMinorSiteInteriorMap(BiomeId.COAST, isRuin = false, hasHiddenAlcove = false),
        spawnX = 6.0, spawnY = 10.2, exitDoorX = 6.0, exitDoorY = 12.0, ambientRgb = Triple(154, 166, 174),
        isMinorSite = true, discoveryChronicleId = "chronicle_minor_coast_fisher", rumorLeadId = "rumor_minor_coast_fisher",
    ))
    z.addBuilding(BuildingPortal(
        id = "bldg_coast_chapel_ruin", name = "Sunken Sea-Chapel Ruin", subtitle = "Tideward Shrine",
        kind = BuildingKind.STONE_RUIN, interiorId = "interior_coast_chapel_ruin", zoneId = BiomeId.COAST,
        overworldX = 304, overworldY = 86, doorX = 304, doorY = 88,
        interiorMap = createMinorSiteInteriorMap(BiomeId.COAST, isRuin = true, hasHiddenAlcove = true),
        spawnX = 7.0, spawnY = 10.2, exitDoorX = 7.0, exitDoorY = 12.0, ambientRgb = Triple(128, 160, 176),
        isMinorSite = true, discoveryChronicleId = "chronicle_minor_coast_chapel",
    ))

    z.nodes += listOf(
        // Sunlit Harbor Chandlery furnished hub
        WorldNode("alchemy_harbor", NodeKind.ALCHEMY_TABLE, "Brine Alchemy Table", 10.0, 5.0, 999.0, 999.0, 0.0, BiomeId.COAST, true, "interior_harbor"),
        WorldNode("bench_harbor", NodeKind.CRAFTING_BENCH, "Chandlery Rigging Bench", 2.0, 6.0, 999.0, 999.0, 0.0, BiomeId.COAST, true, "interior_harbor"),
        WorldNode("hearth_harbor", NodeKind.COOKING_HEARTH, "Harbor Galley Hearth", 2.0, 8.0, 999.0, 999.0, 0.0, BiomeId.COAST, true, "interior_harbor"),
        WorldNode("basin_harbor", NodeKind.WATER_BASIN, "Freshwater Ship Cask", 2.0, 10.0, 999.0, 999.0, 0.0, BiomeId.COAST, true, "interior_harbor"),
        WorldNode("bed_harbor", NodeKind.REST_BED, "Dry Sailor Hammock", 10.0, 9.0, 999.0, 999.0, 0.0, BiomeId.COAST, true, "interior_harbor"),
        WorldNode("supply_harbor", NodeKind.SUPPLY_CHEST, "Harbor Galley Barrel", 10.0, 7.0, 999.0, 999.0, 0.0, BiomeId.COAST, true, "interior_harbor"),
        WorldNode("lectern_harbor_ledger", NodeKind.LORE_LECTERN, "Saltreach Tide Ledger", 4.0, 2.0, 999.0, 999.0, 0.0, BiomeId.COAST, true, "interior_harbor", loreBookId = "book_saltreach_tide_ledger"),
        WorldNode("lamp_harbor_center", NodeKind.LANTERN, "Brass Harbor Lamp", 8.0, 2.0, 999.0, 999.0, 0.0, BiomeId.COAST, true, "interior_harbor"),
        // Cliffside Tidewatch Tower furnished lighthouse
        WorldNode("node_bank_coast", NodeKind.BANK_CHEST, "Harbor Courier Vault", 3.0, 5.0, 999.0, 999.0, 0.0, BiomeId.COAST, true, "interior_coast_tower"),
        WorldNode("chest_coast_tower", NodeKind.TREASURE_CHEST, "Tidewatch Mariner Chest", 7.0, 3.0, 1.0, 1.0, 0.0, BiomeId.COAST, true, "interior_coast_tower", lockDifficulty = 1),
        WorldNode("lectern_coast_tower_manual", NodeKind.LORE_LECTERN, "Tidewatch Signal Manual", 11.0, 2.0, 999.0, 999.0, 0.0, BiomeId.COAST, true, "interior_coast_tower", loreBookId = "book_tidewatch_signal_manual"),
        WorldNode("hearth_coast_tower", NodeKind.COOKING_HEARTH, "Beacon Brazier Hearth", 2.0, 8.0, 999.0, 999.0, 0.0, BiomeId.COAST, true, "interior_coast_tower"),
        WorldNode("basin_coast_tower", NodeKind.WATER_BASIN, "Lighthouse Rain Cask", 2.0, 11.0, 999.0, 999.0, 0.0, BiomeId.COAST, true, "interior_coast_tower"),
        WorldNode("bed_coast_tower", NodeKind.REST_BED, "Lighthouse Keeper Cot", 12.0, 12.0, 999.0, 999.0, 0.0, BiomeId.COAST, true, "interior_coast_tower"),
        // Sunken Sea-Cavern wing resources
        WorldNode("ore_coast_cavern", NodeKind.ORE_COPPER, "Brine Copper Vein", 5.0, 16.0, 32.0, 32.0, 0.0, BiomeId.COAST, true, "interior_coast_cavern"),
        WorldNode("herb_coast_cavern", NodeKind.HERB_PATCH, "Sea-Mist Moonleaf", 19.0, 16.0, 15.0, 15.0, 0.0, BiomeId.COAST, false, "interior_coast_cavern"),
        // Tidecaller Secret Sanctum
        WorldNode("chest_coast_secret", NodeKind.TREASURE_CHEST, "Tidecaller Pearl Coffer", 7.0, 3.0, 1.0, 1.0, 0.0, BiomeId.COAST, true, "interior_coast_secret", lockDifficulty = 2),

        // Driftwood Fisher's Hut (interior_coast_fisher_hut)
        WorldNode("hearth_minor_coast_fisher", NodeKind.COOKING_HEARTH, "Driftwood Chowder Stove", 3.5, 3.5, 999.0, 999.0, 0.0, BiomeId.COAST, true, "interior_coast_fisher_hut", stationDiscipline = "cooking"),
        WorldNode("basin_minor_coast_fisher", NodeKind.WATER_BASIN, "Fresh Brook-Draw Cask", 9.5, 4.0, 999.0, 999.0, 0.0, BiomeId.COAST, true, "interior_coast_fisher_hut"),
        WorldNode("book_minor_coast_fisher", NodeKind.BOOKSHELF, "Maris's Tide-Net Almanac", 3.0, 7.5, 999.0, 999.0, 0.0, BiomeId.COAST, true, "interior_coast_fisher_hut", loreBookId = "book_minor_coast_fisher"),
        WorldNode("bed_minor_coast_fisher", NodeKind.REST_BED, "Dry Sailcloth Cot", 9.5, 7.5, 999.0, 999.0, 0.0, BiomeId.COAST, true, "interior_coast_fisher_hut"),
        WorldNode("supply_minor_coast_fisher", NodeKind.SUPPLY_CHEST, "Tangled Net Crate", 6.0, 2.5, 1.0, 1.0, 0.0, BiomeId.COAST, true, "interior_coast_fisher_hut"),

        // Sunken Sea-Chapel Ruin (interior_coast_chapel_ruin)
        WorldNode("shrine_minor_coast_tideward", NodeKind.SHRINE, "Tideward Mariner Shrine", 6.0, 3.5, 999.0, 999.0, 0.0, BiomeId.COAST, true, "interior_coast_chapel_ruin"),
        WorldNode("lectern_minor_coast_chapel", NodeKind.LORE_LECTERN, "Hymnal of the Tideward Arch", 3.5, 7.5, 999.0, 999.0, 0.0, BiomeId.COAST, true, "interior_coast_chapel_ruin", loreBookId = "book_minor_coast_chapel"),
        WorldNode("cracked_minor_coast_chapel", NodeKind.CRACKED_WALL, "Loose Smuggler Arch-Slab", 11.0, 6.0, 24.0, 24.0, 0.0, BiomeId.COAST, true, "interior_coast_chapel_ruin"),
        WorldNode("chest_minor_coast_chapel", NodeKind.TREASURE_CHEST, "Contraband Tide Coffer", 13.0, 6.0, 1.0, 1.0, 0.0, BiomeId.COAST, true, "interior_coast_chapel_ruin", lockDifficulty = 2),
    )
    z.addDungeonInteractiveSuite(
        DungeonSuiteConfig(
            interiorId = "interior_coast_cavern",
            biome = BiomeId.COAST,
            bossId = "boss_coast_cavern",
            bossChestId = "chest_coast_cavern_boss",
            bossChestName = "Sunken Sanctum Relic Hoard",
            relicLootId = "relic_tidecaller_crossbow",
            sanctumLoreBookId = "book_sanctum_seacavern_tablet",
            sanctumLoreTitle = "Tablet of the Maritime Oath",
            secretOnEast = false,
            westTrapKind = NodeKind.TRAP_DART,
            eastTrapKind = NodeKind.TRAP_DART,
            trapDamage = 15.0,
            secretOreKind = NodeKind.ORE_IRON,
            secretOreName = "Smuggler's Salt-Iron Vein",
            sanctumResourceKind = NodeKind.HERB_PATCH,
            sanctumResourceName = "Luminous Tide-Moonleaf",
        ),
    )
    for (sy in 216..232) for (sx in 328..344) z.markOcc(sx, sy)
    for (sy in 210..218) for (sx in 60..68) z.markOcc(sx, sy)
    for (sy in 164..172) for (sx in 288..296) z.markOcc(sx, sy)
    for ((mx, my) in listOf(78 to 118, 304 to 86)) {
        for (sy in (my - 3)..(my + 4)) for (sx in (mx - 3)..(mx + 3)) z.markOcc(sx, sy)
        for (sy in (my + 1)..(my + 3)) for (sx in (mx - 1)..(mx + 1)) {
            if (tiles[sy][sx] == TileType.GRASS) tiles[sy][sx] = TileType.DIRT
            z.markRoadTile(sx, sy)
        }
    }

    z.nodes += listOf(
        WorldNode("waystone_coast", NodeKind.WAYSTONE, "Harbor Waystone", 185.0, 250.0, 999.0, 999.0, 0.0, BiomeId.COAST, true),
        WorldNode("waystone_cove", NodeKind.WAYSTONE, "Western Cove Waystone", 56.0, 244.0, 999.0, 999.0, 0.0, BiomeId.COAST, true),
        WorldNode("lantern_pier_w", NodeKind.LANTERN, "Iron Brazier", 187.0, 268.0, 999.0, 999.0, 0.0, BiomeId.COAST, true),
        WorldNode("lantern_pier_e", NodeKind.LANTERN, "Iron Brazier", 193.0, 268.0, 999.0, 999.0, 0.0, BiomeId.COAST, true),
        WorldNode("node_anvil_coast", NodeKind.ANVIL_FORGE, "Harbor Pier Anvil", 179.0, 246.0, 999.0, 999.0, 0.0, BiomeId.COAST, true),
    )
    z.markOcc(185, 250); z.markOcc(56, 244); z.markOcc(187, 268); z.markOcc(193, 268); z.markOcc(179, 246)

    listOf(
        Triple("chest_cove", "Smuggler's Strongbox", 42 to 252),
        Triple("chest_coast_east", "Driftwood Chest", 318 to 256),
        Triple("chest_pier", "Mariner Lockbox", 190 to 324),
    ).forEach { (id, name, pos) ->
        z.nodes += WorldNode(id, NodeKind.TREASURE_CHEST, name, pos.first.toDouble(), pos.second.toDouble(), 1.0, 1.0, 0.0, BiomeId.COAST, true)
        z.markOcc(pos.first, pos.second)
    }

    z.npcs += listOf(
        NPC("npc_corin", "Mariner Corin", role = NpcRole.MERCHANT, x = 6.0, y = 4.0, homeX = 6.0, homeY = 4.0, patrolRadius = 1.2, facing = Direction.S, shirtColor = "#28456c", hairColor = "#8c2d19", skinColor = "#c68c63", opensMarket = MarketKind.ARMORY, interiorId = "interior_harbor", zoneId = BiomeId.COAST),
        NPC("npc_halia_harbor", "Quartermaster Halia", role = NpcRole.ALCHEMIST, x = 8.5, y = 6.0, homeX = 8.5, homeY = 6.0, patrolRadius = 1.1, facing = Direction.W, shirtColor = "#0369a1", hairColor = "#4a2e1f", skinColor = "#e2b594", opensMarket = MarketKind.ALCHEMIST, interiorId = "interior_harbor", zoneId = BiomeId.COAST),
        NPC("npc_mirella_coast", "Tide-Watch Mirella", role = NpcRole.SCOUT, x = 7.5, y = 6.5, homeX = 7.5, homeY = 6.5, patrolRadius = 1.3, facing = Direction.S, shirtColor = "#244b73", hairColor = "#3b2416", skinColor = "#e2b594", interiorId = "interior_coast_tower", zoneId = BiomeId.COAST),
        NPC("npc_healer_wandering_4", "Wandering Healer Bram", role = NpcRole.HEALER, x = 172.0, y = 168.0, homeX = 172.0, homeY = 168.0, patrolRadius = 5.0, facing = Direction.S, shirtColor = "#cbd5e1", hairColor = "#5c5552", skinColor = "#dfb08c", zoneId = BiomeId.COAST),
        NPC("npc_maris_fisher", "Fisherwoman Maris", role = NpcRole.ANGLER, x = 6.5, y = 4.5, homeX = 6.5, homeY = 4.5, patrolRadius = 1.1, facing = Direction.S, shirtColor = "#0284c7", hairColor = "#7c4722", skinColor = "#d9a47e", questId = "driftwood_tide_nets", interiorId = "interior_coast_fisher_hut", zoneId = BiomeId.COAST),
        NPC("npc_mirek_fence", "Quartermaster Mirek", role = NpcRole.FENCE, x = 51.0, y = 253.0, homeX = 51.0, homeY = 253.0, patrolRadius = 1.1, facing = Direction.SE, shirtColor = "#1e1b4b", hairColor = "#475569", skinColor = "#c98e68", opensMarket = MarketKind.BLACK_MARKET_FENCE, zoneId = BiomeId.COAST),
    )
    z.markOcc(51, 253)

    z.landmarks += listOf(
        Landmark("lm_harbor", "Sunlit Harbor Pier", 190, 274, 16, BiomeId.COAST),
        Landmark("lm_smugglers", "Smuggler's Cove", 48, 252, 15, BiomeId.COAST),
        Landmark("lm_tidewatch", "Cliffside Tidewatch Tower", 292, 166, 15, BiomeId.COAST),
        Landmark("lm_sea_cavern", "Sunken Sea-Cavern", 64, 212, 14, BiomeId.COAST),
        Landmark("lm_secret_tidepool", "Tidecaller's Hidden Grotto", 336, 224, 9, BiomeId.COAST, isSecret = true, interiorId = "interior_coast_secret"),
    )

    z.populateCoastOutpostDecor()

    var count = 1
    for (i in 0 until 4200) {
        val x = floor(rng.next() * (MAP_SIZE - 10)).toInt() + 5
        val y = floor(rng.next() * (MAP_SIZE - 10)).toInt() + 5
        if (!z.isClear(x, y)) continue
        val r = rng.next()
        when {
            r < 0.24 -> z.nodes += WorldNode("node_co_${count++}", NodeKind.TREE_OAK, "Coastal Oak", x.toDouble(), y.toDouble(), 32.0, 32.0, 0.0, BiomeId.COAST, true)
            r < 0.50 -> z.nodes += WorldNode("node_co_${count++}", NodeKind.TREE_ASHWOOD, "Silver Ashwood", x.toDouble(), y.toDouble(), 44.0, 44.0, 0.0, BiomeId.COAST, true)
            r < 0.64 -> z.nodes += WorldNode("node_co_${count++}", NodeKind.ORE_IRON, "Sea-Cliff Iron", x.toDouble(), y.toDouble(), 52.0, 52.0, 0.0, BiomeId.COAST, true)
            r < 0.78 -> z.nodes += WorldNode("node_co_${count++}", NodeKind.ORE_SILVER_CRYSTAL, "Silver-Crystal Seam", x.toDouble(), y.toDouble(), 66.0, 66.0, 0.0, BiomeId.COAST, true)
            r < 0.84 -> z.nodes += WorldNode("node_co_${count++}", NodeKind.HERB_PATCH, "Moonleaf Patch", x.toDouble(), y.toDouble(), 20.0, 20.0, 0.0, BiomeId.COAST, false)
            else -> z.nodes += WorldNode("node_co_${count++}", NodeKind.FLORA_SUNPETAL, "Sunpetal & Sea-Kelp", x.toDouble(), y.toDouble(), 26.0, 26.0, 0.0, BiomeId.COAST, false)
        }
        z.markOcc(x, y)
    }

    listOf(92 to 84, 288 to 78, 72 to 188, 306 to 152, 112 to 224, 268 to 226, 62 to 232).forEach { (ax, ay) ->
        z.spawnEnemy(EnemyKind.WOLF, "Coastal Wolf", ax.toDouble(), ay.toDouble(), 54.0, 9.0, 2.75, listOf("cured_hide", "arcane_herb", "roasted_venison"), 8 to 18)
        z.spawnEnemy(EnemyKind.WOLF, "Coastal Wolf", (ax + 4).toDouble(), (ay - 2).toDouble(), 54.0, 9.0, 2.75, listOf("cured_hide", "arcane_herb", "roasted_venison"), 8 to 18)
    }
    listOf(54 to 246, 312 to 242).forEach { (ax, ay) ->
        z.spawnEnemy(EnemyKind.BANDIT, "Cove Smuggler", ax.toDouble(), ay.toDouble(), 74.0, 12.0, 2.25, listOf("iron_ore", "cured_hide", "bandage", "trail_rations", "spring_waterskin"), 16 to 32)
    }

    data class CoastFriendly(val kind: EnemyKind, val name: String, val x: Double, val y: Double, val spd: Double)
    val coastFriendly = listOf(
        CoastFriendly(EnemyKind.SEABIRD, "Harbor Gull", 182.0, 258.0, 2.1),
        CoastFriendly(EnemyKind.SEABIRD, "Harbor Gull", 198.0, 260.0, 2.1),
        CoastFriendly(EnemyKind.SEABIRD, "Harbor Gull", 142.0, 264.0, 2.1),
        CoastFriendly(EnemyKind.SEABIRD, "Harbor Gull", 238.0, 258.0, 2.1),
        CoastFriendly(EnemyKind.SEABIRD, "Harbor Gull", 94.0, 256.0, 2.1),
        CoastFriendly(EnemyKind.SEABIRD, "Harbor Gull", 292.0, 262.0, 2.1),
        CoastFriendly(EnemyKind.JELLY_WISP, "Lantern Tide-Jell", 176.0, 268.0, 1.3),
        CoastFriendly(EnemyKind.JELLY_WISP, "Lantern Tide-Jell", 206.0, 266.0, 1.3),
        CoastFriendly(EnemyKind.JELLY_WISP, "Lantern Tide-Jell", 112.0, 266.0, 1.3),
        CoastFriendly(EnemyKind.JELLY_WISP, "Lantern Tide-Jell", 262.0, 266.0, 1.3),
        CoastFriendly(EnemyKind.JELLY_WISP, "Lantern Tide-Jell", 148.0, 148.0, 1.3),
        CoastFriendly(EnemyKind.HARE, "Meadow Hare", 174.0, 82.0, 2.2),
        CoastFriendly(EnemyKind.HARE, "Meadow Hare", 214.0, 122.0, 2.2),
        CoastFriendly(EnemyKind.HARE, "Meadow Hare", 152.0, 184.0, 2.2),
    )
    for (sp in coastFriendly) {
        val isJell = sp.kind == EnemyKind.JELLY_WISP
        z.spawnEnemy(
            sp.kind, sp.name, sp.x, sp.y, 28.0, if (isJell) 5.0 else 0.0, sp.spd,
            if (isJell) listOf("arcane_herb", "mana_potion") else listOf("cured_hide", "wild_berries"),
            1 to 4, disposition = CreatureDisposition.FRIENDLY, wanderRadius = 6.0,
        )
    }

    listOf(74 to 256, 122 to 262, 164 to 262, 218 to 260, 254 to 262, 298 to 258, 336 to 260, 98 to 264, 60 to 128, 98 to 124).forEach { (cx, cy) ->
        z.spawnEnemy(EnemyKind.CRAB, "Coral Sandcrab", cx.toDouble(), cy.toDouble(), 44.0, 8.0, 1.85, listOf("spring_waterskin", "cured_hide", "copper_ore"), 5 to 13, disposition = CreatureDisposition.NEUTRAL, wanderRadius = 4.5)
    }
    listOf(136 to 248, 244 to 248, 86 to 244, 304 to 242, 114 to 144).forEach { (dx, dy) ->
        z.spawnEnemy(EnemyKind.TIDE_DRAKE, "Tidepool Reef-Drake", dx.toDouble(), dy.toDouble(), 68.0, 12.0, 2.35, listOf("spring_waterskin", "arcane_herb", "cured_hide"), 10 to 22, disposition = CreatureDisposition.NEUTRAL, wanderRadius = 5.0)
    }
    listOf(148 to 96, 232 to 108, 268 to 168, 108 to 174).forEach { (sx, sy) ->
        z.spawnEnemy(EnemyKind.STAG, "Crown Stag", sx.toDouble(), sy.toDouble(), 58.0, 9.0, 2.55, listOf("roasted_venison", "cured_hide"), 5 to 11, disposition = CreatureDisposition.NEUTRAL, wanderRadius = 6.0)
    }
    listOf(64 to 264, 286 to 268, 342 to 246).forEach { (lx, ly) ->
        z.spawnEnemy(EnemyKind.TIDEBOUND_LEVIATHAN, "Tidebound Leviathan", lx.toDouble(), ly.toDouble(), 240.0, 24.0, 2.35, listOf("mithril_ore", "silken_snare", "soul_seal", "fey_dust"), 58 to 96, disposition = CreatureDisposition.HOSTILE, wanderRadius = 5.5)
    }

    z.spawnEnemy(EnemyKind.CRAB, "Cavern Coralback", 6.0, 22.0, 52.0, 9.0, 1.9, listOf("spring_waterskin", "cured_hide"), 8 to 16, interiorId = "interior_coast_cavern", wanderRadius = 2.0)
    z.spawnEnemy(EnemyKind.BANDIT, "Cavern Freebooter", 18.0, 22.0, 76.0, 12.0, 2.3, listOf("copper_ingot", "spiced_cider", "treasure_map"), 16 to 30, interiorId = "interior_coast_cavern", wanderRadius = 2.0)
    z.spawnEnemy(EnemyKind.TIDE_DRAKE, "Grotto Reef-Drake", 12.0, 19.0, 72.0, 13.0, 2.4, listOf("arcane_herb", "mana_potion"), 12 to 24, interiorId = "interior_coast_cavern", wanderRadius = 2.2)
    z.spawnEnemy(EnemyKind.TIDE_DRAKE, "Abyssal Tide-Drake", 12.0, 10.0, 175.0, 16.0, 2.5, listOf("arcane_herb", "treasure_map", "healing_potion"), 38 to 70, isBoss = true, interiorId = "interior_coast_cavern", wanderRadius = 2.2, customId = "boss_coast_cavern")
    z.spawnEnemy(EnemyKind.JELLY_WISP, "Sanctum Tide-Jell", 7.0, 7.0, 36.0, 5.0, 1.35, listOf("arcane_herb", "mana_potion"), 4 to 10, disposition = CreatureDisposition.FRIENDLY, interiorId = "interior_coast_secret", wanderRadius = 2.2)

    z.spawnEnemy(
        EnemyKind.TIDE_DRAKE, "Razortide the Reef Sovereign", 316.0, 236.0, 195.0, 19.0, 2.45,
        listOf("sunlit_saffron_bisque", "lure_mithril", "treasure_map", "fey_dust"), 48 to 84,
        wanderRadius = 4.5, isElite = true, eliteId = "elite_razortide_drake", eliteTitle = "Scourge of the Sunken Shoals",
    )

    z.populateZoneInteriors(BiomeId.COAST)
    return z.build()
}

internal fun generateCalderaZone(rng: SeededRng): ZoneData {
    val (tiles, biomes) = createBlankBiomeGrid(BiomeId.CALDERA, rng) { _, _, r ->
        if (r < 0.72) TileType.RUINS_FLOOR else TileType.STONE
    }

    val roadMask = BooleanArray(MAP_SIZE * MAP_SIZE)
    carveWindingRoad(tiles, 190, 371, 190, 184, 1.2, roadMask = roadMask)
    carveWindingRoad(tiles, 9, 190, 190, 184, 2.3, roadMask = roadMask)
    carveWindingRoad(tiles, 190, 184, 306, 82, 3.4, roadMask = roadMask)
    for (y in 196..199) for (x in 174..177) tiles[y][x] = TileType.WATER
    carveSecretEnclosure(tiles, 72, 296, TileType.RUINS_FLOOR, PortalDirection.N)
    addBorderWalls(tiles)

    val z = ZoneBuilder(BiomeId.CALDERA, tiles, biomes, rng, roadMask = roadMask)

    z.addPortal(ZonePortal("portal_cal_iron", BiomeId.CALDERA, BiomeId.IRONCRAG, "Ironcrag Foothills", 190, 371, 190.0, 15.0, PortalDirection.S))
    z.addPortal(ZonePortal("portal_cal_woods", BiomeId.CALDERA, BiomeId.WOODS, "Whispering Woods", 9, 190, 365.0, 88.0, PortalDirection.W))

    z.addBuilding(BuildingPortal(
        id = "bldg_caldera", name = "Caldera Forge Outpost", subtitle = "Volcanic Smithy & Lab", kind = BuildingKind.CALDERA_HUT,
        interiorId = "interior_caldera", zoneId = BiomeId.CALDERA, overworldX = 190, overworldY = 180, doorX = 190, doorY = 182,
        interiorMap = createInteriorMap(13, 13, TileType.FORGE_FLOOR, TileType.COBBLE, BiomeId.CALDERA),
        spawnX = 6.0, spawnY = 10.2, exitDoorX = 6.0, exitDoorY = 12.0, ambientRgb = Triple(160, 128, 114),
    ))
    z.addBuilding(BuildingPortal(
        id = "bldg_caldera_tower", name = "Ashen Watchtower", subtitle = "Basalt Bastion",
        kind = BuildingKind.WATCHTOWER, interiorId = "interior_caldera_tower", zoneId = BiomeId.CALDERA,
        overworldX = 112, overworldY = 114, doorX = 112, doorY = 116,
        interiorMap = createDungeonInteriorMap(BiomeId.CALDERA, DungeonVariant.WATCHTOWER),
        spawnX = 7.0, spawnY = 12.2, exitDoorX = 7.0, exitDoorY = 14.0, ambientRgb = Triple(152, 120, 108),
    ))
    z.addBuilding(BuildingPortal(
        id = "bldg_caldera_sanctum", name = "Magma-Vein Sanctum", subtitle = "Tier III Crypt Dungeon",
        kind = BuildingKind.DUNGEON_CRYPT, interiorId = "interior_caldera_sanctum", zoneId = BiomeId.CALDERA,
        overworldX = 306, overworldY = 76, doorX = 306, doorY = 78,
        interiorMap = createDungeonInteriorMap(BiomeId.CALDERA, DungeonVariant.CRYPT, secretOnEast = false),
        spawnX = DUNGEON_SPAWN_X, spawnY = DUNGEON_SPAWN_Y, exitDoorX = DUNGEON_EXIT_X, exitDoorY = DUNGEON_EXIT_Y,
        ambientRgb = Triple(148, 96, 86), isDungeon = true,
    ))
    z.addBuilding(BuildingPortal(
        id = "bldg_caldera_secret", name = "Forgotten Ember Shrine", subtitle = "Secret Volcanic Vault",
        kind = BuildingKind.SECRET_SANCTUM, interiorId = "interior_caldera_secret", zoneId = BiomeId.CALDERA,
        overworldX = 72, overworldY = 294, doorX = 72, doorY = 296,
        interiorMap = createDungeonInteriorMap(BiomeId.CALDERA, DungeonVariant.SANCTUM),
        spawnX = 7.0, spawnY = 12.2, exitDoorX = 7.0, exitDoorY = 14.0, ambientRgb = Triple(168, 124, 96), isSecret = true, discovered = false,
    ))
    z.addBuilding(BuildingPortal(
        id = "bldg_caldera_scout_hut", name = "Cinder-Scout's Refuge Hut", subtitle = "Veylan's Rim Camp",
        kind = BuildingKind.WOODLAND_HUT, interiorId = "interior_caldera_scout_hut", zoneId = BiomeId.CALDERA,
        overworldX = 86, overworldY = 234, doorX = 86, doorY = 236,
        interiorMap = createMinorSiteInteriorMap(BiomeId.CALDERA, isRuin = false, hasHiddenAlcove = false),
        spawnX = 6.0, spawnY = 10.2, exitDoorX = 6.0, exitDoorY = 12.0, ambientRgb = Triple(156, 128, 114),
        isMinorSite = true, discoveryChronicleId = "chronicle_minor_caldera_scout", rumorLeadId = "rumor_minor_caldera_scout",
    ))
    z.addBuilding(BuildingPortal(
        id = "bldg_caldera_crucible_ruin", name = "Sunken Dwarven Crucible Ruin", subtitle = "Volcanic Smith-Shrine",
        kind = BuildingKind.STONE_RUIN, interiorId = "interior_caldera_crucible_ruin", zoneId = BiomeId.CALDERA,
        overworldX = 296, overworldY = 266, doorX = 296, doorY = 268,
        interiorMap = createMinorSiteInteriorMap(BiomeId.CALDERA, isRuin = true, hasHiddenAlcove = true),
        spawnX = 7.0, spawnY = 10.2, exitDoorX = 7.0, exitDoorY = 12.0, ambientRgb = Triple(168, 118, 96),
        isMinorSite = true, discoveryChronicleId = "chronicle_minor_caldera_crucible",
    ))

    z.nodes += listOf(
        WorldNode("chest_cal_tower", NodeKind.TREASURE_CHEST, "Ashen Bastion Strongbox", 7.0, 3.0, 1.0, 1.0, 0.0, BiomeId.CALDERA, true, "interior_caldera_tower", lockDifficulty = 2),
        WorldNode("bed_cal_tower", NodeKind.REST_BED, "Bastion Watch Cot", 12.0, 12.0, 999.0, 999.0, 0.0, BiomeId.CALDERA, true, "interior_caldera_tower"),
        // Magma-Vein Sanctum wing resources
        WorldNode("ore_cal_sanctum_1", NodeKind.ORE_OBSIDIAN, "Sanctum Obsidian Vein", 5.0, 16.0, 85.0, 85.0, 0.0, BiomeId.CALDERA, true, "interior_caldera_sanctum"),
        WorldNode("ore_cal_sanctum_2", NodeKind.ORE_MITHRIL, "Magma-Kissed Mithril", 19.0, 16.0, 70.0, 70.0, 0.0, BiomeId.CALDERA, true, "interior_caldera_sanctum"),
        // Forgotten Ember Secret Shrine
        WorldNode("shrine_cal_secret", NodeKind.SHRINE, "Ember Sanctum Font", 11.0, 6.0, 999.0, 999.0, 0.0, BiomeId.CALDERA, true, "interior_caldera_secret"),
        WorldNode("ore_cal_secret", NodeKind.ORE_OBSIDIAN, "Pure Cinder Obsidian", 3.0, 6.0, 85.0, 85.0, 0.0, BiomeId.CALDERA, true, "interior_caldera_secret"),
        WorldNode("chest_cal_secret", NodeKind.TREASURE_CHEST, "Forgotten Ember Vault", 7.0, 3.0, 1.0, 1.0, 0.0, BiomeId.CALDERA, true, "interior_caldera_secret", lockDifficulty = 3),

        // Cinder-Scout's Refuge Hut (interior_caldera_scout_hut)
        WorldNode("alchemy_minor_cal_scout", NodeKind.ALCHEMY_TABLE, "Fire-Ward Alchemy Burner", 3.5, 4.0, 999.0, 999.0, 0.0, BiomeId.CALDERA, true, "interior_caldera_scout_hut"),
        WorldNode("basin_minor_cal_scout", NodeKind.WATER_BASIN, "Cool Basalt Spring Cask", 9.5, 4.0, 999.0, 999.0, 0.0, BiomeId.CALDERA, true, "interior_caldera_scout_hut"),
        WorldNode("book_minor_cal_scout", NodeKind.BOOKSHELF, "Veylan's Caldera Watch-Log", 3.0, 7.5, 999.0, 999.0, 0.0, BiomeId.CALDERA, true, "interior_caldera_scout_hut", loreBookId = "book_minor_caldera_scout"),
        WorldNode("bed_minor_cal_scout", NodeKind.REST_BED, "Scout's Basalt Bunk", 9.5, 7.5, 999.0, 999.0, 0.0, BiomeId.CALDERA, true, "interior_caldera_scout_hut"),
        WorldNode("supply_minor_cal_scout", NodeKind.SUPPLY_CHEST, "Scout Supply Satchel", 6.0, 2.5, 1.0, 1.0, 0.0, BiomeId.CALDERA, true, "interior_caldera_scout_hut"),

        // Sunken Dwarven Crucible Ruin (interior_caldera_crucible_ruin)
        WorldNode("shrine_minor_caldera_crucible", NodeKind.SHRINE, "Dwarven Crucible Shrine", 6.0, 3.5, 999.0, 999.0, 0.0, BiomeId.CALDERA, true, "interior_caldera_crucible_ruin"),
        WorldNode("anvil_minor_caldera_crucible", NodeKind.ANVIL_FORGE, "Ancestral Crucible Anvil", 3.5, 4.0, 999.0, 999.0, 0.0, BiomeId.CALDERA, true, "interior_caldera_crucible_ruin"),
        WorldNode("lectern_minor_caldera_crucible", NodeKind.LORE_LECTERN, "Tablet of the Crucible Vow", 3.5, 7.5, 999.0, 999.0, 0.0, BiomeId.CALDERA, true, "interior_caldera_crucible_ruin", loreBookId = "book_minor_caldera_crucible"),
        WorldNode("cracked_minor_caldera_crucible", NodeKind.CRACKED_WALL, "Cracked Cinder-Brick Wall", 11.0, 6.0, 24.0, 24.0, 0.0, BiomeId.CALDERA, true, "interior_caldera_crucible_ruin"),
        WorldNode("chest_minor_caldera_crucible", NodeKind.TREASURE_CHEST, "Crucible Guild Reserve", 13.0, 6.0, 1.0, 1.0, 0.0, BiomeId.CALDERA, true, "interior_caldera_crucible_ruin", lockDifficulty = 2),
        WorldNode("ore_minor_caldera_crucible", NodeKind.ORE_OBSIDIAN, "Cinder-Sealed Obsidian", 13.0, 8.0, 85.0, 85.0, 0.0, BiomeId.CALDERA, true, "interior_caldera_crucible_ruin"),
    )
    z.addDungeonInteractiveSuite(
        DungeonSuiteConfig(
            interiorId = "interior_caldera_sanctum",
            biome = BiomeId.CALDERA,
            bossId = "boss_caldera_sanctum",
            bossChestId = "chest_cal_sanctum_boss",
            bossChestName = "Magma-Heart Relic Vault",
            relicLootId = "relic_cinderheart_greatsword",
            sanctumLoreBookId = "book_sanctum_magmavein_tablet",
            sanctumLoreTitle = "Tablet of the Volcanic Quench",
            secretOnEast = false,
            westTrapKind = NodeKind.TRAP_FLAME,
            eastTrapKind = NodeKind.TRAP_FLAME,
            trapDamage = 22.0,
            secretOreKind = NodeKind.ORE_OBSIDIAN,
            secretOreName = "Hidden Volcanic Obsidian Spire",
            sanctumResourceKind = NodeKind.ORE_OBSIDIAN,
            sanctumResourceName = "Heart-Vein Obsidian Cluster",
        ),
    )
    for (sy in 288..304) for (sx in 64..80) z.markOcc(sx, sy)
    for (sy in 74..82) for (sx in 302..310) z.markOcc(sx, sy)
    for (sy in 112..120) for (sx in 108..116) z.markOcc(sx, sy)
    for ((mx, my) in listOf(86 to 234, 296 to 266)) {
        for (sy in (my - 3)..(my + 4)) for (sx in (mx - 3)..(mx + 3)) z.markOcc(sx, sy)
    }

    z.nodes += listOf(
        // Caldera Forge Outpost furnished hub
        WorldNode("node_anvil_caldera", NodeKind.ANVIL_FORGE, "Caldera Outpost Anvil", 4.0, 4.0, 999.0, 999.0, 0.0, BiomeId.CALDERA, true, "interior_caldera"),
        WorldNode("node_bank_caldera", NodeKind.BANK_CHEST, "Obsidian Post Vault", 9.0, 4.0, 999.0, 999.0, 0.0, BiomeId.CALDERA, true, "interior_caldera"),
        WorldNode("alchemy_caldera", NodeKind.ALCHEMY_TABLE, "Volcanic Distillation Table", 2.0, 6.0, 999.0, 999.0, 0.0, BiomeId.CALDERA, true, "interior_caldera"),
        WorldNode("hearth_caldera", NodeKind.COOKING_HEARTH, "Cinder Ration Hearth", 2.0, 9.0, 999.0, 999.0, 0.0, BiomeId.CALDERA, true, "interior_caldera"),
        WorldNode("basin_caldera", NodeKind.WATER_BASIN, "Cool Quench Basin", 6.0, 2.0, 999.0, 999.0, 0.0, BiomeId.CALDERA, true, "interior_caldera"),
        WorldNode("bed_caldera", NodeKind.REST_BED, "Ash-Cloth Outpost Cot", 10.0, 9.0, 999.0, 999.0, 0.0, BiomeId.CALDERA, true, "interior_caldera"),
        WorldNode("supply_caldera", NodeKind.SUPPLY_CHEST, "Volcanic Provision Crate", 10.0, 6.0, 999.0, 999.0, 0.0, BiomeId.CALDERA, true, "interior_caldera"),
        WorldNode("book_caldera_borin", NodeKind.BOOKSHELF, "Borin's Tempering Notes", 3.0, 2.0, 999.0, 999.0, 0.0, BiomeId.CALDERA, true, "interior_caldera", loreBookId = "book_borin_obsidian_notes"),
        WorldNode("lectern_caldera_seal", NodeKind.LORE_LECTERN, "Magma-Vein Seal Chronicle", 9.0, 2.0, 999.0, 999.0, 0.0, BiomeId.CALDERA, true, "interior_caldera", loreBookId = "book_magma_vein_seal_chronicle"),
        WorldNode("waystone_caldera", NodeKind.WAYSTONE, "Caldera Rim Waystone", 184.0, 194.0, 999.0, 999.0, 0.0, BiomeId.CALDERA, true),
        WorldNode("lantern_caldera", NodeKind.LANTERN, "Iron Brazier", 195.0, 184.0, 999.0, 999.0, 0.0, BiomeId.CALDERA, true),
    )
    z.markOcc(184, 194); z.markOcc(195, 184)

    listOf(
        Triple("chest_caldera_rim", "Obsidian Cask", 82 to 86),
        Triple("chest_caldera", "Volcanic Vault Chest", 316 to 72),
        Triple("chest_caldera_south", "Basalt Strongbox", 298 to 294),
    ).forEach { (id, name, pos) ->
        z.nodes += WorldNode(id, NodeKind.TREASURE_CHEST, name, pos.first.toDouble(), pos.second.toDouble(), 1.0, 1.0, 0.0, BiomeId.CALDERA, true)
        z.markOcc(pos.first, pos.second)
    }

    z.npcs += listOf(
        NPC("npc_borin", "Hermit Smith Borin", role = NpcRole.HERMIT, x = 7.5, y = 4.5, homeX = 7.5, homeY = 4.5, patrolRadius = 1.1, facing = Direction.S, shirtColor = "#4f3829", hairColor = "#c9cdd4", skinColor = "#dfb08c", opensMarket = MarketKind.SMITH_SUPPLY, opensForge = true, interiorId = "interior_caldera", zoneId = BiomeId.CALDERA),
        NPC("npc_talia_caldera", "Ember-Alchemist Talia", role = NpcRole.ALCHEMIST, x = 4.0, y = 7.0, homeX = 4.0, homeY = 7.0, patrolRadius = 1.1, facing = Direction.E, shirtColor = "#9a3412", hairColor = "#1f1916", skinColor = "#d9a27e", opensMarket = MarketKind.ALCHEMIST, interiorId = "interior_caldera", zoneId = BiomeId.CALDERA),
        NPC("npc_healer_wandering_3", "Wandering Healer Lyssa", role = NpcRole.HEALER, x = 168.0, y = 212.0, homeX = 168.0, homeY = 212.0, patrolRadius = 6.0, facing = Direction.E, shirtColor = "#cbd5e1", hairColor = "#8c2d19", skinColor = "#f2cbb0", zoneId = BiomeId.CALDERA),
        NPC("npc_veylan_scout", "Ash-Scout Veylan", role = NpcRole.SCOUT, x = 6.5, y = 4.5, homeX = 6.5, homeY = 4.5, patrolRadius = 1.1, facing = Direction.S, shirtColor = "#9a3412", hairColor = "#3b271c", skinColor = "#d9a27e", questId = "caldera_salamander_watch", interiorId = "interior_caldera_scout_hut", zoneId = BiomeId.CALDERA),
    )

    z.landmarks += listOf(
        Landmark("lm_caldera", "Ashen Caldera Forge", 190, 184, 16, BiomeId.CALDERA),
        Landmark("lm_ashen_tower", "Ashen Watchtower", 112, 114, 15, BiomeId.CALDERA),
        Landmark("lm_obsidian_crater", "Magma-Vein Sanctum", 306, 78, 15, BiomeId.CALDERA),
        Landmark("lm_secret_caldera", "Cinderheart Hollow", 72, 296, 9, BiomeId.CALDERA, isSecret = true, interiorId = "interior_caldera_secret"),
    )

    z.populateCalderaOutpostDecor()

    var count = 1
    for (i in 0 until 5000) {
        val x = floor(rng.next() * (MAP_SIZE - 10)).toInt() + 5
        val y = floor(rng.next() * (MAP_SIZE - 10)).toInt() + 5
        if (!z.isClear(x, y)) continue
        val r = rng.next()
        when {
            r < 0.28 -> z.nodes += WorldNode("node_cal_${count++}", NodeKind.ORE_MITHRIL, "Mithril Vein", x.toDouble(), y.toDouble(), 78.0, 78.0, 0.0, BiomeId.CALDERA, true)
            r < 0.60 -> z.nodes += WorldNode("node_cal_${count++}", NodeKind.ORE_OBSIDIAN, "Obsidian Spire", x.toDouble(), y.toDouble(), 92.0, 92.0, 0.0, BiomeId.CALDERA, true)
            r < 0.70 -> z.nodes += WorldNode("node_cal_${count++}", NodeKind.ORE_STAR_QUARTZ, "Star-Ore Vein", x.toDouble(), y.toDouble(), 108.0, 108.0, 0.0, BiomeId.CALDERA, true)
            r < 0.82 -> z.nodes += WorldNode("node_cal_${count++}", NodeKind.TREE_IRONBARK, "Charred Ironbark", x.toDouble(), y.toDouble(), 78.0, 78.0, 0.0, BiomeId.CALDERA, true)
            else -> z.nodes += WorldNode("node_cal_${count++}", NodeKind.FLORA_EMBERCAP, "Embercap Cinder-Moss", x.toDouble(), y.toDouble(), 46.0, 46.0, 0.0, BiomeId.CALDERA, false)
        }
        z.markOcc(x, y)
    }

    listOf(
        96 to 108, 268 to 98, 312 to 134, 242 to 48, 134 to 62, 326 to 224,
        276 to 268, 116 to 294, 64 to 248, 246 to 314, 148 to 128, 298 to 68,
    ).forEach { (ax, ay) ->
        z.spawnEnemy(EnemyKind.GOLEM, "Obsidian Crag Golem", ax.toDouble(), ay.toDouble(), 145.0, 21.0, 1.5, listOf("iron_ingot", "mithril_ore", "obsidian_shard", "coal"), 28 to 55)
    }
    listOf(118 to 152, 254 to 158, 286 to 98, 164 to 78, 78 to 198, 218 to 276, 148 to 308, 328 to 184).forEach { (wx, wy) ->
        z.spawnEnemy(EnemyKind.ASH_WYVERN, "Scorchwing Drake", wx.toDouble(), wy.toDouble(), 118.0, 18.0, 2.45, listOf("obsidian_shard", "coal", "healing_potion", "mithril_ore"), 22 to 44)
    }
    listOf(176 to 212, 208 to 218, 134 to 234, 242 to 216, 112 to 124, 248 to 126, 186 to 124, 292 to 248).forEach { (sx, sy) ->
        z.spawnEnemy(EnemyKind.EMBER_SALAMANDER, "Cinder-Scale Salamander", sx.toDouble(), sy.toDouble(), 86.0, 15.0, 2.3, listOf("coal", "obsidian_shard", "roasted_venison"), 14 to 28, disposition = CreatureDisposition.NEUTRAL, wanderRadius = 5.0)
    }
    listOf(182 to 192, 196 to 192, 184 to 258).forEach { (wx, wy) ->
        z.spawnEnemy(EnemyKind.LANTERN_WISP, "Sanctuary Wisp", wx.toDouble(), wy.toDouble(), 40.0, 6.0, 1.4, listOf("arcane_herb", "mana_potion"), 2 to 6, disposition = CreatureDisposition.FRIENDLY, wanderRadius = 4.5)
    }
    listOf(84 to 156, 264 to 228, 152 to 98).forEach { (mx, my) ->
        z.spawnEnemy(EnemyKind.FROSTMANE_MANTICORE, "Ash-Ridge Manticore", mx.toDouble(), my.toDouble(), 156.0, 21.0, 2.5, listOf("obsidian_shard", "ember_lure", "mithril_ore"), 32 to 58, disposition = CreatureDisposition.HOSTILE, wanderRadius = 5.5)
    }
    listOf(144 to 242, 266 to 124, 96 to 68).forEach { (px, py) ->
        z.spawnEnemy(EnemyKind.CINDERBORN_PHOENIX, "Cinderborn Phoenix", px.toDouble(), py.toDouble(), 215.0, 23.0, 2.65, listOf("ember_lure", "wyvern_scale", "fey_dust", "mana_potion"), 54 to 92, disposition = CreatureDisposition.HOSTILE, wanderRadius = 6.0)
    }
    listOf(238 to 288, 318 to 156, 72 to 232).forEach { (bx, by) ->
        z.spawnEnemy(EnemyKind.OBSIDIAN_BEHEMOTH, "Obsidian Behemoth", bx.toDouble(), by.toDouble(), 285.0, 27.0, 1.65, listOf("mithril_ingot", "obsidian_shard", "wyvern_scale"), 68 to 115, disposition = CreatureDisposition.HOSTILE, wanderRadius = 4.5)
    }
    z.spawnEnemy(EnemyKind.ELDER_VOID_DRAGON, "Elder Void-Dragon", 322.0, 62.0, 345.0, 30.0, 2.4, listOf("soul_seal", "mithril_ingot", "obsidian_shard", "wyvern_scale"), 115 to 190, isBoss = true, wanderRadius = 5.0)

    z.spawnEnemy(EnemyKind.EMBER_SALAMANDER, "Sanctum Salamander", 6.0, 22.0, 92.0, 15.0, 2.35, listOf("coal", "obsidian_shard", "wyvern_scale"), 18 to 34, interiorId = "interior_caldera_sanctum", wanderRadius = 2.0)
    z.spawnEnemy(EnemyKind.GOLEM, "Sanctum Obsidian Guard", 18.0, 22.0, 155.0, 21.0, 1.5, listOf("obsidian_shard", "mithril_ore", "coal"), 30 to 56, interiorId = "interior_caldera_sanctum", wanderRadius = 2.0)
    z.spawnEnemy(EnemyKind.ASH_WYVERN, "Cinder Sanctum Drake", 12.0, 19.0, 128.0, 18.0, 2.4, listOf("obsidian_shard", "wyvern_scale", "healing_potion"), 24 to 44, interiorId = "interior_caldera_sanctum", wanderRadius = 2.2)
    z.spawnEnemy(EnemyKind.ASH_WYVERN, "Scorchwing Matriarch", 12.0, 10.0, 255.0, 24.0, 2.5, listOf("wyvern_scale", "mithril_ingot", "treasure_map", "obsidian_shard"), 75 to 130, isBoss = true, interiorId = "interior_caldera_sanctum", wanderRadius = 2.2, customId = "boss_caldera_sanctum")

    z.spawnEnemy(
        EnemyKind.ASH_WYVERN, "Ignis the Cinder-Tyrant", 274.0, 88.0, 280.0, 25.0, 2.55,
        listOf("caldera_cinder_chili", "wyvern_scale", "mithril_ingot", "obsidian_shard"), 75 to 125,
        wanderRadius = 4.5, isElite = true, eliteId = "elite_ignis_wyvern", eliteTitle = "Winged Sovereign of the Rim",
    )

    z.populateZoneInteriors(BiomeId.CALDERA)
    return z.build()
}

internal fun generateRuinsZone(rng: SeededRng): ZoneData {
    val (tiles, biomes) = createBlankBiomeGrid(BiomeId.RUINS, rng) { _, _, r ->
        if (r < 0.64) TileType.RUINS_FLOOR else TileType.STONE
    }

    val roadMask = BooleanArray(MAP_SIZE * MAP_SIZE)
    carveWindingRoad(tiles, 190, 9, 190, 174, 0.8, roadMask = roadMask)
    carveWindingRoad(tiles, 9, 190, 174, 190, 1.6, roadMask = roadMask)
    carveWindingRoad(tiles, 190, 206, 92, 286, 2.6, roadMask = roadMask)

    for (x in 174..206) {
        if (abs(x - 190) > 2) {
            tiles[174][x] = TileType.WALL
            tiles[206][x] = TileType.WALL
        }
    }
    for (y in 174..206) {
        if (abs(y - 190) > 2) {
            tiles[y][174] = TileType.WALL
            tiles[y][206] = TileType.WALL
        }
    }
    for (y in 38..41) for (x in 175..178) tiles[y][x] = TileType.WATER
    for (y in 181..184) for (x in 156..159) tiles[y][x] = TileType.WATER
    carveSecretEnclosure(tiles, 318, 64, TileType.RUINS_FLOOR, PortalDirection.S)
    addBorderWalls(tiles)

    val z = ZoneBuilder(BiomeId.RUINS, tiles, biomes, rng, roadMask = roadMask)

    z.addPortal(ZonePortal("portal_ruins_iron", BiomeId.RUINS, BiomeId.IRONCRAG, "Ironcrag Foothills", 190, 9, 190.0, 365.0, PortalDirection.N))
    z.addPortal(ZonePortal("portal_ruins_coast", BiomeId.RUINS, BiomeId.COAST, "Sunlit Coast", 9, 190, 365.0, 190.0, PortalDirection.W))

    z.addBuilding(BuildingPortal(
        id = "bldg_ruins_scriptorium", name = "Scholar's Sealed Scriptorium", subtitle = "Sanctified Archive Hub",
        kind = BuildingKind.WATCHTOWER, interiorId = "interior_ruins_scriptorium", zoneId = BiomeId.RUINS,
        overworldX = 92, overworldY = 280, doorX = 92, doorY = 282,
        interiorMap = createDungeonInteriorMap(BiomeId.RUINS, DungeonVariant.WATCHTOWER),
        spawnX = 7.0, spawnY = 12.2, exitDoorX = 7.0, exitDoorY = 14.0, ambientRgb = Triple(150, 138, 170),
    ))
    z.addBuilding(BuildingPortal(
        id = "bldg_ruins_catacombs", name = "Catacombs of the Pale Crown", subtitle = "Tier IV Crypt Dungeon",
        kind = BuildingKind.DUNGEON_CRYPT, interiorId = "interior_ruins_catacombs", zoneId = BiomeId.RUINS,
        overworldX = 264, overworldY = 112, doorX = 264, doorY = 114,
        interiorMap = createDungeonInteriorMap(BiomeId.RUINS, DungeonVariant.CRYPT, secretOnEast = true),
        spawnX = DUNGEON_SPAWN_X, spawnY = DUNGEON_SPAWN_Y, exitDoorX = DUNGEON_EXIT_X, exitDoorY = DUNGEON_EXIT_Y,
        ambientRgb = Triple(112, 108, 142), isDungeon = true,
    ))
    z.addBuilding(BuildingPortal(
        id = "bldg_ruins_secret", name = "Pale Crown Reliquary", subtitle = "Secret Ossuary Vault",
        kind = BuildingKind.SECRET_SANCTUM, interiorId = "interior_ruins_secret", zoneId = BiomeId.RUINS,
        overworldX = 318, overworldY = 62, doorX = 318, doorY = 64,
        interiorMap = createDungeonInteriorMap(BiomeId.RUINS, DungeonVariant.SANCTUM),
        spawnX = 7.0, spawnY = 12.2, exitDoorX = 7.0, exitDoorY = 14.0, ambientRgb = Triple(148, 128, 178), isSecret = true, discovered = false,
    ))
    z.addBuilding(BuildingPortal(
        id = "bldg_ruins_watch_shack", name = "Warden's Overrun Watch-Shack", subtitle = "Pell's Northern Post",
        kind = BuildingKind.HERMIT_SHACK, interiorId = "interior_ruins_watch_shack", zoneId = BiomeId.RUINS,
        overworldX = 78, overworldY = 84, doorX = 78, doorY = 86,
        interiorMap = createMinorSiteInteriorMap(BiomeId.RUINS, isRuin = false, hasHiddenAlcove = false),
        spawnX = 6.0, spawnY = 10.2, exitDoorX = 6.0, exitDoorY = 12.0, ambientRgb = Triple(138, 136, 162),
        isMinorSite = true, discoveryChronicleId = "chronicle_minor_ruins_watch", rumorLeadId = "rumor_minor_ruins_watch",
    ))
    z.addBuilding(BuildingPortal(
        id = "bldg_ruins_bell_chapel", name = "Bell-Keeper's Shattered Chapel", subtitle = "Sanctified Belfry",
        kind = BuildingKind.STONE_RUIN, interiorId = "interior_ruins_bell_chapel", zoneId = BiomeId.RUINS,
        overworldX = 296, overworldY = 260, doorX = 296, doorY = 262,
        interiorMap = createMinorSiteInteriorMap(BiomeId.RUINS, isRuin = true, hasHiddenAlcove = true),
        spawnX = 7.0, spawnY = 10.2, exitDoorX = 7.0, exitDoorY = 12.0, ambientRgb = Triple(142, 134, 174),
        isMinorSite = true, discoveryChronicleId = "chronicle_minor_ruins_chapel",
    ))
    z.addBuilding(BuildingPortal(
        id = "bldg_ruins_arcanist_study", name = "Shattered Arcanist's Study", subtitle = "Abandoned Annex",
        kind = BuildingKind.STONE_RUIN, interiorId = "interior_ruins_arcanist_study", zoneId = BiomeId.RUINS,
        overworldX = 306, overworldY = 156, doorX = 306, doorY = 158,
        interiorMap = createMinorSiteInteriorMap(BiomeId.RUINS, isRuin = true, hasHiddenAlcove = true),
        spawnX = 7.0, spawnY = 10.2, exitDoorX = 7.0, exitDoorY = 12.0, ambientRgb = Triple(136, 128, 168),
        isMinorSite = true, discoveryChronicleId = "chronicle_minor_ruins_study",
    ))

    z.nodes += listOf(
        // Scholar's Sealed Scriptorium furnished sanctuary hub
        WorldNode("chest_ruins_scriptorium", NodeKind.TREASURE_CHEST, "Archmage Archive Coffer", 7.0, 3.0, 1.0, 1.0, 0.0, BiomeId.RUINS, true, "interior_ruins_scriptorium", lockDifficulty = 2),
        WorldNode("herb_ruins_scriptorium", NodeKind.HERB_PATCH, "Preserved Moonleaf Tray", 11.0, 6.0, 15.0, 15.0, 0.0, BiomeId.RUINS, false, "interior_ruins_scriptorium"),
        WorldNode("alchemy_ruins_scriptorium", NodeKind.ALCHEMY_TABLE, "Sanctified Silver Alchemy Table", 2.0, 6.0, 999.0, 999.0, 0.0, BiomeId.RUINS, true, "interior_ruins_scriptorium"),
        WorldNode("bench_ruins_scriptorium", NodeKind.CRAFTING_BENCH, "Runic Repair Workbench", 12.0, 8.0, 999.0, 999.0, 0.0, BiomeId.RUINS, true, "interior_ruins_scriptorium"),
        WorldNode("hearth_ruins_scriptorium", NodeKind.COOKING_HEARTH, "Vigil Hearth", 2.0, 9.0, 999.0, 999.0, 0.0, BiomeId.RUINS, true, "interior_ruins_scriptorium"),
        WorldNode("basin_ruins_scriptorium", NodeKind.WATER_BASIN, "Blessed Font Basin", 2.0, 12.0, 999.0, 999.0, 0.0, BiomeId.RUINS, true, "interior_ruins_scriptorium"),
        WorldNode("bed_ruins_scriptorium", NodeKind.REST_BED, "Sanctuary Vigil Cot", 12.0, 12.0, 999.0, 999.0, 0.0, BiomeId.RUINS, true, "interior_ruins_scriptorium"),
        WorldNode("supply_ruins_scriptorium", NodeKind.SUPPLY_CHEST, "Order of Light Supply Chest", 12.0, 5.0, 999.0, 999.0, 0.0, BiomeId.RUINS, true, "interior_ruins_scriptorium"),
        WorldNode("book_ruins_treatise", NodeKind.BOOKSHELF, "Pale Crown Treatise", 3.0, 2.0, 999.0, 999.0, 0.0, BiomeId.RUINS, true, "interior_ruins_scriptorium", loreBookId = "book_pale_crown_treatise"),
        WorldNode("lectern_ruins_dispatches", NodeKind.LORE_LECTERN, "Last Citadel Dispatches", 11.0, 2.0, 999.0, 999.0, 0.0, BiomeId.RUINS, true, "interior_ruins_scriptorium", loreBookId = "book_scriptorium_last_dispatches"),
        // Catacombs wing resources
        WorldNode("ore_catacombs_obsidian", NodeKind.ORE_OBSIDIAN, "Tomb Obsidian Spire", 5.0, 16.0, 85.0, 85.0, 0.0, BiomeId.RUINS, true, "interior_ruins_catacombs"),
        WorldNode("ore_catacombs_mithril", NodeKind.ORE_MITHRIL, "Crypt Mithril Seam", 19.0, 16.0, 70.0, 70.0, 0.0, BiomeId.RUINS, true, "interior_ruins_catacombs"),
        // Secret Reliquary
        WorldNode("ore_ruins_secret", NodeKind.ORE_OBSIDIAN, "Reliquary Obsidian Vein", 11.0, 6.0, 85.0, 85.0, 0.0, BiomeId.RUINS, true, "interior_ruins_secret"),
        WorldNode("chest_ruins_secret", NodeKind.TREASURE_CHEST, "Sunken Ossuary Cache", 7.0, 3.0, 1.0, 1.0, 0.0, BiomeId.RUINS, true, "interior_ruins_secret", lockDifficulty = 3),

        // Warden's Overrun Watch-Shack (interior_ruins_watch_shack)
        WorldNode("bench_minor_ruins_watch", NodeKind.CRAFTING_BENCH, "Arrowhead & Silvering Bench", 3.5, 4.0, 999.0, 999.0, 0.0, BiomeId.RUINS, true, "interior_ruins_watch_shack"),
        WorldNode("basin_minor_ruins_watch", NodeKind.WATER_BASIN, "Silver-Blessed Cask", 9.5, 4.0, 999.0, 999.0, 0.0, BiomeId.RUINS, true, "interior_ruins_watch_shack"),
        WorldNode("book_minor_ruins_watch", NodeKind.BOOKSHELF, "Outer Watch-Shack Field Orders", 3.0, 7.5, 999.0, 999.0, 0.0, BiomeId.RUINS, true, "interior_ruins_watch_shack", loreBookId = "book_minor_ruins_watch"),
        WorldNode("bed_minor_ruins_watch", NodeKind.REST_BED, "Reinforced Watch Cot", 9.5, 7.5, 999.0, 999.0, 0.0, BiomeId.RUINS, true, "interior_ruins_watch_shack"),
        WorldNode("supply_minor_ruins_watch", NodeKind.SUPPLY_CHEST, "Courier Ration Box", 6.0, 2.5, 1.0, 1.0, 0.0, BiomeId.RUINS, true, "interior_ruins_watch_shack"),

        // Bell-Keeper's Shattered Chapel (interior_ruins_bell_chapel)
        WorldNode("shrine_minor_ruins_sanctified", NodeKind.SHRINE, "Sanctified Belfry Shrine", 6.0, 3.5, 999.0, 999.0, 0.0, BiomeId.RUINS, true, "interior_ruins_bell_chapel"),
        WorldNode("lectern_minor_ruins_chapel", NodeKind.LORE_LECTERN, "Bell-Keeper's Last Litany", 3.5, 7.5, 999.0, 999.0, 0.0, BiomeId.RUINS, true, "interior_ruins_bell_chapel", loreBookId = "book_minor_ruins_chapel"),
        WorldNode("cracked_minor_ruins_chapel", NodeKind.CRACKED_WALL, "Cracked Reliquary Stone", 11.0, 6.0, 24.0, 24.0, 0.0, BiomeId.RUINS, true, "interior_ruins_bell_chapel"),
        WorldNode("chest_minor_ruins_chapel", NodeKind.TREASURE_CHEST, "Bell-Keeper's Reliquary", 13.0, 6.0, 1.0, 1.0, 0.0, BiomeId.RUINS, true, "interior_ruins_bell_chapel", lockDifficulty = 3),

        // Shattered Arcanist's Study (interior_ruins_arcanist_study)
        WorldNode("alchemy_minor_ruins_study", NodeKind.ALCHEMY_TABLE, "Scorched Arcanist Alembic", 3.5, 4.0, 999.0, 999.0, 0.0, BiomeId.RUINS, true, "interior_ruins_arcanist_study"),
        WorldNode("book_minor_ruins_study", NodeKind.BOOKSHELF, "Apprentice's Warning on the Crown", 3.5, 7.5, 999.0, 999.0, 0.0, BiomeId.RUINS, true, "interior_ruins_arcanist_study", loreBookId = "book_minor_ruins_study"),
        WorldNode("cracked_minor_ruins_study", NodeKind.CRACKED_WALL, "Fractured Archive Masonry", 11.0, 6.0, 24.0, 24.0, 0.0, BiomeId.RUINS, true, "interior_ruins_arcanist_study"),
        WorldNode("chest_minor_ruins_study", NodeKind.TREASURE_CHEST, "Sealed Crystal Focus Chest", 13.0, 6.0, 1.0, 1.0, 0.0, BiomeId.RUINS, true, "interior_ruins_arcanist_study", lockDifficulty = 2),
        WorldNode("ore_minor_ruins_study", NodeKind.ORE_MITHRIL, "Arcane Crystal Cluster", 13.0, 4.5, 70.0, 70.0, 0.0, BiomeId.RUINS, true, "interior_ruins_arcanist_study"),
    )
    z.addDungeonInteractiveSuite(
        DungeonSuiteConfig(
            interiorId = "interior_ruins_catacombs",
            biome = BiomeId.RUINS,
            bossId = "boss_ruins_catacombs",
            bossChestId = "chest_catacombs_boss",
            bossChestName = "Pale Crown Sanctum Sarcophagus",
            relicLootId = "relic_palecrown_signet",
            sanctumLoreBookId = "book_sanctum_catacombs_tablet",
            sanctumLoreTitle = "Tablet of the Uncrowned Arcanist",
            secretOnEast = true,
            westTrapKind = NodeKind.TRAP_FLAME,
            eastTrapKind = NodeKind.TRAP_SPIKE,
            trapDamage = 25.0,
            secretOreKind = NodeKind.ORE_OBSIDIAN,
            secretOreName = "Hidden Ossuary Obsidian Vein",
            sanctumResourceKind = NodeKind.ORE_OBSIDIAN,
            sanctumResourceName = "Star-Obsidian Sanctum Spire",
        ),
    )
    for (sy in 56..72) for (sx in 310..326) z.markOcc(sx, sy)
    for (sy in 110..118) for (sx in 260..268) z.markOcc(sx, sy)
    for (sy in 278..286) for (sx in 88..96) z.markOcc(sx, sy)
    for ((mx, my) in listOf(78 to 84, 296 to 260, 306 to 156)) {
        for (sy in (my - 3)..(my + 4)) for (sx in (mx - 3)..(mx + 3)) z.markOcc(sx, sy)
    }

    z.nodes += listOf(
        WorldNode("waystone_ruins", NodeKind.WAYSTONE, "Citadel Gate Waystone", 164.0, 184.0, 999.0, 999.0, 0.0, BiomeId.RUINS, true),
        WorldNode("waystone_ruins_north", NodeKind.WAYSTONE, "Ruins North Waystone", 184.0, 36.0, 999.0, 999.0, 0.0, BiomeId.RUINS, true),
        WorldNode("node_anvil_ruins", NodeKind.ANVIL_FORGE, "Watchfire Field Anvil", 195.0, 36.0, 999.0, 999.0, 0.0, BiomeId.RUINS, true),
        WorldNode("lantern_ruins_north", NodeKind.LANTERN, "Iron Brazier", 192.0, 39.0, 999.0, 999.0, 0.0, BiomeId.RUINS, true),
        WorldNode("node_rift_obelisk_ruins", NodeKind.RIFT_OBELISK, "Scriptorium Astral Rift Obelisk", 97.0, 282.0, 999.0, 999.0, 0.0, BiomeId.RUINS, true),
    )
    z.markOcc(164, 184); z.markOcc(184, 36); z.markOcc(195, 36); z.markOcc(192, 39); z.markOcc(97, 282)

    listOf(
        Triple("chest_ruins_side", "Crypt Reliquary", 92 to 286),
        Triple("chest_ruins_far", "Barrow Coffer", 318 to 294),
        Triple("chest_citadel", "Lich Lord Treasury", 198 to 180),
    ).forEach { (id, name, pos) ->
        z.nodes += WorldNode(id, NodeKind.TREASURE_CHEST, name, pos.first.toDouble(), pos.second.toDouble(), 1.0, 1.0, 0.0, BiomeId.RUINS, true)
        z.markOcc(pos.first, pos.second)
    }

    z.npcs += listOf(
        NPC("npc_healer_wandering_2", "Wandering Healer Soren", role = NpcRole.HEALER, x = 170.0, y = 102.0, homeX = 170.0, homeY = 102.0, patrolRadius = 6.0, facing = Direction.W, shirtColor = "#cbd5e1", hairColor = "#6b4226", skinColor = "#c68c63", zoneId = BiomeId.RUINS),
        NPC("npc_vesper_ruins", "Relic Peddler Vesper", role = NpcRole.MERCHANT, x = 194.0, y = 41.0, homeX = 194.0, homeY = 41.0, patrolRadius = 1.4, facing = Direction.W, shirtColor = "#3e2d5c", hairColor = "#cbd5e1", skinColor = "#dfb08c", opensMarket = MarketKind.ALCHEMIST, zoneId = BiomeId.RUINS, nightInteriorId = "interior_ruins_scriptorium", nightX = 5.0, nightY = 9.5),
        NPC("npc_veyra_ruins", "Scholar Veyra", role = NpcRole.SCHOLAR, x = 6.5, y = 6.5, homeX = 6.5, homeY = 6.5, patrolRadius = 1.2, facing = Direction.S, shirtColor = "#2e264d", hairColor = "#d1d5db", skinColor = "#e9c8b3", opensMarket = MarketKind.ALCHEMIST, interiorId = "interior_ruins_scriptorium", zoneId = BiomeId.RUINS),
        NPC("npc_cassian_ruins", "Warden-Paladin Cassian", role = NpcRole.GUARD, x = 8.5, y = 8.0, homeX = 8.5, homeY = 8.0, patrolRadius = 1.1, facing = Direction.W, shirtColor = "#312e81", hairColor = "#3b271c", skinColor = "#dfb08c", opensMarket = MarketKind.ARMORY, interiorId = "interior_ruins_scriptorium", zoneId = BiomeId.RUINS),
        NPC("npc_pell_scout", "Scout-Initiate Pell", role = NpcRole.SCOUT, x = 6.5, y = 4.5, homeX = 6.5, homeY = 4.5, patrolRadius = 1.1, facing = Direction.S, shirtColor = "#312e81", hairColor = "#1f1916", skinColor = "#e2b594", questId = "ruins_signal_lanterns", interiorId = "interior_ruins_watch_shack", zoneId = BiomeId.RUINS),
    )
    z.markOcc(194, 41)

    z.landmarks += listOf(
        Landmark("lm_citadel", "Malakor's Haunted Citadel", 190, 190, 18, BiomeId.RUINS),
        Landmark("lm_barrows", "Scholar's Sealed Scriptorium", 92, 282, 15, BiomeId.RUINS),
        Landmark("lm_pale_catacombs", "Catacombs of the Pale Crown", 264, 112, 15, BiomeId.RUINS),
        Landmark("lm_secret_ossuary", "Sunken Ossuary Vault", 318, 64, 9, BiomeId.RUINS, isSecret = true, interiorId = "interior_ruins_secret"),
    )

    z.populateRuinsOutpostDecor()

    var count = 1
    for (i in 0 until 2800) {
        val x = floor(rng.next() * (MAP_SIZE - 10)).toInt() + 5
        val y = floor(rng.next() * (MAP_SIZE - 10)).toInt() + 5
        if (x in 170..210 && y in 170..210) continue
        if (!z.isClear(x, y)) continue
        val r = rng.next()
        when {
            r < 0.18 -> z.nodes += WorldNode("node_ru_${count++}", NodeKind.ORE_MITHRIL, "Mithril Vein", x.toDouble(), y.toDouble(), 78.0, 78.0, 0.0, BiomeId.RUINS, true)
            r < 0.50 -> z.nodes += WorldNode("node_ru_${count++}", NodeKind.ORE_OBSIDIAN, "Obsidian Spire", x.toDouble(), y.toDouble(), 92.0, 92.0, 0.0, BiomeId.RUINS, true)
            r < 0.66 -> z.nodes += WorldNode("node_ru_${count++}", NodeKind.ORE_STAR_QUARTZ, "Star-Ore Geode Vein", x.toDouble(), y.toDouble(), 108.0, 108.0, 0.0, BiomeId.RUINS, true)
            r < 0.80 -> z.nodes += WorldNode("node_ru_${count++}", NodeKind.TREE_ELDERWOOD, "Elderwood Spire", x.toDouble(), y.toDouble(), 92.0, 92.0, 0.0, BiomeId.RUINS, true)
            else -> z.nodes += WorldNode("node_ru_${count++}", NodeKind.FLORA_ASTRAL_LOTUS, "Astral Lotus Bloom", x.toDouble(), y.toDouble(), 54.0, 54.0, 0.0, BiomeId.RUINS, false)
        }
        z.markOcc(x, y)
    }

    listOf(
        178 to 180, 200 to 182, 180 to 198, 198 to 198,
        138 to 146, 242 to 138, 134 to 246, 248 to 252,
        94 to 278, 298 to 286, 268 to 86, 88 to 92, 188 to 304, 312 to 178,
    ).forEach { (ax, ay) ->
        z.spawnEnemy(EnemyKind.SKELETON, "Risen Knight", ax.toDouble(), ay.toDouble(), 100.0, 17.0, 2.2, listOf("steel_ingot", "healing_potion", "obsidian_shard"), 24 to 46)
        z.spawnEnemy(EnemyKind.SKELETON, "Risen Knight", (ax + 4).toDouble(), (ay + 2).toDouble(), 100.0, 17.0, 2.2, listOf("steel_ingot", "healing_potion", "obsidian_shard"), 24 to 46)
    }

    z.spawnEnemy(EnemyKind.LICH_LORD, "Malakor the Lich Lord", 190.0, 190.0, 320.0, 28.0, 1.85, listOf("mithril_ingot", "obsidian_shard", "tax_ledger", "mana_potion"), 130 to 210, isBoss = true, customId = "boss_malakor")

    listOf(
        152 to 168, 228 to 164, 146 to 224, 234 to 228,
        116 to 118, 282 to 118, 114 to 268, 284 to 268, 190 to 84,
    ).forEach { (wx, wy) ->
        z.spawnEnemy(EnemyKind.GLOOM_STALKER, "Wraith-Hound", wx.toDouble(), wy.toDouble(), 92.0, 16.0, 2.9, listOf("obsidian_shard", "mana_potion", "cured_hide"), 18 to 36)
    }
    listOf(64 to 178, 178 to 56, 312 to 128, 148 to 318).forEach { (fx, fy) ->
        z.spawnEnemy(EnemyKind.CRYSTAL_FOX, "Prism-Tail Vulpine", fx.toDouble(), fy.toDouble(), 86.0, 14.0, 2.65, listOf("mithril_ore", "mana_potion", "arcane_herb"), 16 to 30, disposition = CreatureDisposition.NEUTRAL, wanderRadius = 5.0)
    }
    listOf(166 to 182, 186 to 42, 192 to 124, 82 to 192).forEach { (wx, wy) ->
        z.spawnEnemy(EnemyKind.LANTERN_WISP, "Sanctuary Wisp", wx.toDouble(), wy.toDouble(), 40.0, 6.0, 1.4, listOf("arcane_herb", "mana_potion"), 2 to 6, disposition = CreatureDisposition.FRIENDLY, wanderRadius = 4.5)
    }
    listOf(76 to 118, 294 to 224).forEach { (ux, uy) ->
        z.spawnEnemy(EnemyKind.MOONVEIL_UNICORN, "Moonveil Unicorn", ux.toDouble(), uy.toDouble(), 152.0, 19.0, 2.7, listOf("fey_dust", "arcane_herb", "mana_potion"), 30 to 56, disposition = CreatureDisposition.NEUTRAL, wanderRadius = 6.0)
    }
    listOf(148 to 96, 248 to 156, 126 to 288, 286 to 274).forEach { (ax, ay) ->
        z.spawnEnemy(EnemyKind.ASTRAL_SENTINEL, "Astral Sentinel", ax.toDouble(), ay.toDouble(), 255.0, 25.0, 2.1, listOf("ectoplasm", "mithril_ingot", "soul_seal", "mana_potion"), 66 to 110, disposition = CreatureDisposition.HOSTILE, wanderRadius = 5.0)
    }
    z.spawnEnemy(EnemyKind.ELDER_VOID_DRAGON, "Vaelith, Elder Void-Dragon", 312.0, 292.0, 350.0, 31.0, 2.4, listOf("soul_seal", "mithril_ingot", "obsidian_shard", "ectoplasm"), 125 to 200, isBoss = true, wanderRadius = 5.0)

    z.spawnEnemy(EnemyKind.SKELETON, "Catacomb Guard", 6.0, 22.0, 108.0, 18.0, 2.25, listOf("steel_ingot", "ectoplasm", "healing_potion"), 24 to 46, interiorId = "interior_ruins_catacombs", wanderRadius = 2.0)
    z.spawnEnemy(EnemyKind.GLOOM_STALKER, "Crypt Wraith-Hound", 18.0, 22.0, 98.0, 17.0, 2.85, listOf("ectoplasm", "obsidian_shard", "mana_potion"), 24 to 44, interiorId = "interior_ruins_catacombs", wanderRadius = 2.0)
    z.spawnEnemy(EnemyKind.SKELETON, "Tomb Sentinel", 12.0, 19.0, 114.0, 18.0, 2.25, listOf("mithril_ore", "ectoplasm", "treasure_map"), 26 to 48, interiorId = "interior_ruins_catacombs", wanderRadius = 2.2)
    z.spawnEnemy(EnemyKind.LICH_LORD, "Pale Crown Warden", 12.0, 10.0, 275.0, 25.0, 1.9, listOf("mithril_ingot", "ectoplasm", "obsidian_shard", "treasure_map", "soul_seal"), 100 to 165, isBoss = true, interiorId = "interior_ruins_catacombs", wanderRadius = 2.2, customId = "boss_ruins_catacombs")
    z.spawnEnemy(EnemyKind.SKELETON, "Ossuary Guardian", 7.0, 7.0, 112.0, 18.0, 2.2, listOf("ectoplasm", "obsidian_shard", "treasure_map"), 28 to 52, interiorId = "interior_ruins_secret", wanderRadius = 2.2)

    z.spawnEnemy(
        EnemyKind.SKELETON, "Lord Marshal Vaelor", 188.0, 258.0, 265.0, 24.0, 2.3,
        listOf("ruins_astral_nectar", "mithril_ingot", "ectoplasm", "soul_seal"), 72 to 120,
        wanderRadius = 4.5, isElite = true, eliteId = "elite_vaelor_knight", eliteTitle = "Undying Champion of the Pale Crown",
    )
    z.spawnEnemy(
        EnemyKind.GLOOM_STALKER, "Bell-Tower Wraith", 7.0, 5.5, 225.0, 22.0, 2.6,
        listOf("ectoplasm", "soul_seal", "obsidian_shard", "treasure_map"), 55 to 95,
        interiorId = "interior_ruins_bell_chapel", wanderRadius = 2.0, isElite = true,
        eliteId = "elite_ruins_bell_wraith", eliteTitle = "Haunting Spirit of the Shattered Belfry",
    )

    z.populateZoneInteriors(BiomeId.RUINS)
    return z.build()
}

fun generateWorld(): Map<BiomeId, ZoneData> {
    val rng = SeededRng(84091)
    return mapOf(
        BiomeId.VALENFORD to generateValenfordZone(rng),
        BiomeId.WOODS to generateWoodsZone(rng),
        BiomeId.IRONCRAG to generateIroncragZone(rng),
        BiomeId.COAST to generateCoastZone(rng),
        BiomeId.CALDERA to generateCalderaZone(rng),
        BiomeId.RUINS to generateRuinsZone(rng),
    )
}
