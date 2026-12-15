package com.example.game.world

import com.example.game.model.*
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin

internal fun generateValenfordZone(rng: SeededRng): ZoneData {
    val (tiles, biomes) = createBlankBiomeGrid(BiomeId.VALENFORD, rng) { x, y, r ->
        if (x in 176..204 && y in 176..204) {
            if (x in 178..187 && y in 177..187) TileType.FORGE_FLOOR else TileType.COBBLE
        } else {
            if (r < 0.86) TileType.GRASS else TileType.DIRT
        }
    }

    for (x in 4 until 162) {
        val ry = (272.0 + sin(x * 0.05) * 9.0).roundToInt()
        for (dy in -1..1) {
            if (ry + dy in 3 until (MAP_SIZE - 3)) tiles[ry + dy][x] = TileType.WATER
        }
    }

    val roadMask = BooleanArray(MAP_SIZE * MAP_SIZE)
    carveWindingRoad(tiles, 190, 174, 190, 9, 0.5, roadMask = roadMask)
    carveWindingRoad(tiles, 206, 190, 371, 190, 1.3, roadMask = roadMask)
    carveWindingRoad(tiles, 190, 220, 190, 371, 2.1, roadMask = roadMask)
    carveWindingRoad(tiles, 159, 190, 46, 190, 2.9, roadMask = roadMask)

    for (y in 176..204) {
        for (x in 176..204) {
            tiles[y][x] = if (x in 178..187 && y in 177..187) TileType.FORGE_FLOOR else TileType.COBBLE
        }
    }
    // Expanded Western & Southern Town Wards (enclosing Tannery & Tavern inside Valenford)
    for (y in 188..192) for (x in 160..176) tiles[y][x] = TileType.COBBLE
    for (y in 180..187) for (x in 163..176) tiles[y][x] = TileType.COBBLE
    for (y in 205..219) for (x in 188..192) tiles[y][x] = TileType.COBBLE
    for (y in 205..217) for (x in 178..187) tiles[y][x] = TileType.COBBLE

    for (x in 160..206) {
        if (abs(x - 190) > 2) {
            tiles[174][x] = TileType.WALL
            tiles[219][x] = TileType.WALL
        }
    }
    for (y in 174..219) {
        if (abs(y - 190) > 2) {
            tiles[y][160] = TileType.WALL
            tiles[y][206] = TileType.WALL
        }
    }
    addBorderWalls(tiles)

    val z = ZoneBuilder(BiomeId.VALENFORD, tiles, biomes, rng, roadMask = roadMask)

    z.addPortal(ZonePortal("portal_val_woods", BiomeId.VALENFORD, BiomeId.WOODS, "Whispering Woods", 190, 9, 190.0, 365.0, PortalDirection.N))
    z.addPortal(ZonePortal("portal_val_ironcrag", BiomeId.VALENFORD, BiomeId.IRONCRAG, "Ironcrag Foothills", 371, 190, 15.0, 190.0, PortalDirection.E))
    z.addPortal(ZonePortal("portal_val_coast", BiomeId.VALENFORD, BiomeId.COAST, "Sunlit Coast", 190, 371, 190.0, 15.0, PortalDirection.S))

    z.addBuilding(BuildingPortal(
        id = "bldg_smithy", name = "Valenford Guild Smithy", kind = BuildingKind.SMITHY,
        interiorId = "interior_smithy", zoneId = BiomeId.VALENFORD, overworldX = 181, overworldY = 181, doorX = 181, doorY = 183,
        interiorMap = createInteriorMap(13, 13, TileType.FORGE_FLOOR, TileType.STONE, BiomeId.VALENFORD),
        spawnX = 6.0, spawnY = 10.2, exitDoorX = 6.0, exitDoorY = 12.0, ambientRgb = Triple(152, 128, 114),
    ))
    z.addBuilding(BuildingPortal(
        id = "bldg_townhall", name = "Valenford Town Hall & Armory", kind = BuildingKind.TOWNHALL,
        interiorId = "interior_townhall", zoneId = BiomeId.VALENFORD, overworldX = 199, overworldY = 181, doorX = 199, doorY = 183,
        interiorMap = createInteriorMap(13, 13, TileType.WOOD_FLOOR, TileType.CARPET, BiomeId.VALENFORD),
        spawnX = 6.0, spawnY = 10.2, exitDoorX = 6.0, exitDoorY = 12.0, ambientRgb = Triple(168, 158, 146),
    ))
    z.addBuilding(BuildingPortal(
        id = "bldg_sanctuary", name = "Sanctuary of Light", kind = BuildingKind.SANCTUARY,
        interiorId = "interior_sanctuary", zoneId = BiomeId.VALENFORD, overworldX = 181, overworldY = 198, doorX = 181, doorY = 200,
        interiorMap = createInteriorMap(13, 13, TileType.COBBLE, TileType.CARPET, BiomeId.VALENFORD),
        spawnX = 6.0, spawnY = 10.2, exitDoorX = 6.0, exitDoorY = 12.0, ambientRgb = Triple(148, 160, 184),
    ))
    z.addBuilding(BuildingPortal(
        id = "bldg_apothecary", name = "Mira's Apothecary", kind = BuildingKind.APOTHECARY,
        interiorId = "interior_apothecary", zoneId = BiomeId.VALENFORD, overworldX = 199, overworldY = 198, doorX = 199, doorY = 200,
        interiorMap = createInteriorMap(13, 13, TileType.WOOD_FLOOR, TileType.CARPET, BiomeId.VALENFORD),
        spawnX = 6.0, spawnY = 10.2, exitDoorX = 6.0, exitDoorY = 12.0, ambientRgb = Triple(146, 152, 174),
    ))
    z.addBuilding(BuildingPortal(
        id = "bldg_tavern", name = "The Hearthstone Tavern", subtitle = "Alehouse & Warm Hearth", kind = BuildingKind.TAVERN,
        interiorId = "interior_tavern", zoneId = BiomeId.VALENFORD, overworldX = 182, overworldY = 212, doorX = 182, doorY = 214,
        interiorMap = createInteriorMap(13, 13, TileType.WOOD_FLOOR, TileType.CARPET, BiomeId.VALENFORD),
        spawnX = 6.0, spawnY = 10.2, exitDoorX = 6.0, exitDoorY = 12.0, ambientRgb = Triple(172, 138, 108),
    ))
    z.addBuilding(BuildingPortal(
        id = "bldg_tannery", name = "Fenna's Leather & Loom", subtitle = "Tannery Cottage", kind = BuildingKind.COTTAGE,
        interiorId = "interior_tannery", zoneId = BiomeId.VALENFORD, overworldX = 166, overworldY = 183, doorX = 166, doorY = 185,
        interiorMap = createInteriorMap(13, 13, TileType.WOOD_FLOOR, TileType.CARPET, BiomeId.VALENFORD),
        spawnX = 6.0, spawnY = 10.2, exitDoorX = 6.0, exitDoorY = 12.0, ambientRgb = Triple(162, 146, 126),
    ))
    z.addBuilding(BuildingPortal(
        id = "bldg_angler_shack", name = "Old Barnaby's Angler Shack", subtitle = "Silverwind Brookside", kind = BuildingKind.ANGLER_SHACK,
        interiorId = "interior_angler_shack", zoneId = BiomeId.VALENFORD, overworldX = 162, overworldY = 258, doorX = 162, doorY = 260,
        interiorMap = createInteriorMap(13, 13, TileType.WOOD_FLOOR, null, BiomeId.VALENFORD),
        spawnX = 6.0, spawnY = 10.2, exitDoorX = 6.0, exitDoorY = 12.0, ambientRgb = Triple(144, 158, 166),
    ))

    z.addBuilding(BuildingPortal(
        id = "bldg_val_mill_ruin", name = "Silverwind Old Millhouse Ruins", subtitle = "Weathered Flour Mill",
        kind = BuildingKind.STONE_RUIN, interiorId = "interior_val_mill_ruin", zoneId = BiomeId.VALENFORD,
        overworldX = 116, overworldY = 246, doorX = 116, doorY = 248,
        interiorMap = createMinorSiteInteriorMap(BiomeId.VALENFORD, isRuin = true, hasHiddenAlcove = true),
        spawnX = 7.0, spawnY = 10.2, exitDoorX = 7.0, exitDoorY = 12.0, ambientRgb = Triple(138, 138, 128),
        isMinorSite = true, discoveryChronicleId = "chronicle_minor_val_mill",
    ))
    z.addBuilding(BuildingPortal(
        id = "bldg_val_shepherd_shack", name = "Westfield Shepherd's Shack", subtitle = "Old Tomas's Fold",
        kind = BuildingKind.HERMIT_SHACK, interiorId = "interior_val_shepherd_shack", zoneId = BiomeId.VALENFORD,
        overworldX = 64, overworldY = 216, doorX = 64, doorY = 218,
        interiorMap = createMinorSiteInteriorMap(BiomeId.VALENFORD, isRuin = false, hasHiddenAlcove = false),
        spawnX = 6.0, spawnY = 10.2, exitDoorX = 6.0, exitDoorY = 12.0, ambientRgb = Triple(164, 144, 118),
        isMinorSite = true, discoveryChronicleId = "chronicle_minor_val_shepherd", rumorLeadId = "rumor_minor_val_shepherd",
    ))
    z.addBuilding(BuildingPortal(
        id = "bldg_val_watch_leanto", name = "Mossbank Watchman's Lean-to", subtitle = "Border Patrol Shelter",
        kind = BuildingKind.WOODLAND_HUT, interiorId = "interior_val_watch_leanto", zoneId = BiomeId.VALENFORD,
        overworldX = 284, overworldY = 274, doorX = 284, doorY = 276,
        interiorMap = createMinorSiteInteriorMap(BiomeId.VALENFORD, isRuin = false, hasHiddenAlcove = false),
        spawnX = 6.0, spawnY = 10.2, exitDoorX = 6.0, exitDoorY = 12.0, ambientRgb = Triple(156, 148, 126),
        isMinorSite = true, discoveryChronicleId = "chronicle_minor_val_leanto",
    ))

    // Yards & path connections for Tavern, East Gate Proving Grounds, Tannery, Angler Shack & Minor Sites
    for (y in 209..216) for (x in 179..188) if (tiles[y][x] != TileType.WALL) tiles[y][x] = TileType.COBBLE
    for (y in 176..188) for (x in 222..236) {
        val isRim = y == 176 || y == 188 || x == 222 || x == 236
        tiles[y][x] = if (isRim) TileType.COBBLE else TileType.SAND
        z.markOcc(x, y)
    }
    for (y in 180..189) for (x in 163..172) if (tiles[y][x] != TileType.WALL) tiles[y][x] = TileType.COBBLE
    for (y in 255..264) for (x in 158..166) {
        if (tiles[y][x] != TileType.WATER) tiles[y][x] = TileType.DIRT
        z.markRoadTile(x, y)
    }
    carveWindingRoad(tiles, 189, 220, 162, 260, 1.7, roadMask = roadMask)
    for (y in 209..216) for (x in 178..187) z.markOcc(x, y)
    for (y in 180..188) for (x in 162..170) z.markOcc(x, y)
    for (y in 255..263) for (x in 158..166) z.markOcc(x, y)
    for ((mx, my) in listOf(116 to 246, 64 to 216, 284 to 274)) {
        for (sy in (my - 3)..(my + 4)) for (sx in (mx - 3)..(mx + 3)) z.markOcc(sx, sy)
        for (sy in (my + 1)..(my + 3)) for (sx in (mx - 1)..(mx + 1)) {
            if (tiles[sy][sx] == TileType.GRASS) tiles[sy][sx] = TileType.DIRT
            z.markRoadTile(sx, sy)
        }
    }

    z.nodes += listOf(
        // Valenford Guild Smithy (interior_smithy)
        WorldNode("node_anvil_main", NodeKind.ANVIL_FORGE, "Guild Master Anvil", 4.0, 4.0, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_smithy"),
        WorldNode("node_smithy_bench", NodeKind.CRAFTING_BENCH, "Armor & Rivet Workbench", 9.5, 4.0, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_smithy", stationDiscipline = "tinkering"),
        WorldNode("node_smithy_bookshelf", NodeKind.BOOKSHELF, "Ember-Steel Forge Manual", 2.5, 7.5, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_smithy", loreBookId = "book_smithy_alloy_manual"),
        WorldNode("node_smithy_basin", NodeKind.WATER_BASIN, "Quench & Spring Trough", 9.5, 7.5, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_smithy"),
        WorldNode("node_smithy_supply", NodeKind.SUPPLY_CHEST, "Guild Smithy Supply Crate", 2.5, 2.5, 1.0, 1.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_smithy"),

        // Valenford Town Hall & Armory (interior_townhall)
        WorldNode("node_bank_val", NodeKind.BANK_CHEST, "Guild Vault Strongbox", 3.0, 4.0, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_townhall"),
        WorldNode("node_townhall_lectern", NodeKind.LORE_LECTERN, "Charter of the First Accord", 6.0, 5.5, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_townhall", loreBookId = "book_accord_charter"),
        WorldNode("node_townhall_records", NodeKind.BOOKSHELF, "Silverwind Tariff & Bridge Roll", 10.0, 3.5, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_townhall", loreBookId = "book_town_toll_ledger"),
        WorldNode("node_townhall_chronicles", NodeKind.BOOKSHELF, "Veyra's Pale Crown Dispatches", 10.0, 7.5, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_townhall", loreBookId = "book_malakor_fall_record"),
        WorldNode("chest_townhall_strongbox", NodeKind.TREASURE_CHEST, "Armory Tax Strongbox", 2.5, 8.0, 1.0, 1.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_townhall", lockDifficulty = 2, isTownOwned = true),

        // Sanctuary of Light (interior_sanctuary)
        WorldNode("node_shrine_sanctuary", NodeKind.SHRINE, "Sanctuary Font of Light", 4.0, 4.0, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_sanctuary"),
        WorldNode("node_sanctuary_lectern", NodeKind.LORE_LECTERN, "Vigil of the Order of Light", 9.0, 4.0, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_sanctuary", loreBookId = "book_sanctuary_hymnal"),
        WorldNode("node_sanctuary_basin", NodeKind.WATER_BASIN, "Blessed Cleansing Basin", 3.0, 7.5, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_sanctuary"),
        WorldNode("node_sanctuary_alchemy", NodeKind.ALCHEMY_TABLE, "Sanctuary Balm & Salve Table", 9.5, 7.5, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_sanctuary", stationDiscipline = "alchemy"),
        WorldNode("node_sanctuary_supply", NodeKind.SUPPLY_CHEST, "Order Alms & Bandage Chest", 6.0, 2.5, 1.0, 1.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_sanctuary"),

        // Mira's Apothecary (interior_apothecary)
        WorldNode("node_herb_apothecary", NodeKind.HERB_PATCH, "Apothecary Herb Planter", 9.5, 3.5, 15.0, 15.0, 0.0, BiomeId.VALENFORD, false, interiorId = "interior_apothecary"),
        WorldNode("node_mira_alchemy", NodeKind.ALCHEMY_TABLE, "Mira's Distillation Table", 3.5, 4.0, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_apothecary", stationDiscipline = "alchemy"),
        WorldNode("node_mira_bookshelf", NodeKind.BOOKSHELF, "Compendium of Night-Tinctures", 3.0, 7.5, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_apothecary", loreBookId = "book_mira_herbarium"),
        WorldNode("node_mira_basin", NodeKind.WATER_BASIN, "Distilled Spring Basin", 9.5, 7.5, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_apothecary"),
        WorldNode("chest_mira_strongbox", NodeKind.TREASURE_CHEST, "Mira's Locked Reagent Coffer", 6.0, 2.5, 1.0, 1.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_apothecary", lockDifficulty = 1, isTownOwned = true),

        // The Hearthstone Tavern (interior_tavern)
        WorldNode("node_tavern_hearth", NodeKind.COOKING_HEARTH, "Hearthstone Cooking Fireplace", 3.5, 3.5, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_tavern", stationDiscipline = "cooking"),
        WorldNode("node_tavern_basin", NodeKind.WATER_BASIN, "Tavern Spring & Cider Cask", 9.5, 4.0, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_tavern"),
        WorldNode("node_tavern_bookshelf", NodeKind.LORE_LECTERN, "Hearthstone Traveler's Almanac", 3.0, 7.5, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_tavern", loreBookId = "book_tavern_almanac"),
        WorldNode("node_tavern_supply", NodeKind.SUPPLY_CHEST, "Bramwell's Kitchen Pantry", 9.5, 7.5, 1.0, 1.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_tavern"),
        WorldNode("node_tavern_rest_bed", NodeKind.REST_BED, "Hearthstone Guest Featherbed", 6.2, 2.4, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_tavern"),
        WorldNode("node_tavern_dice_table", NodeKind.DICE_TABLE, "Crown & Bones Dice Table", 8.2, 9.6, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_tavern"),
        WorldNode("chest_tavern_cellar", NodeKind.TREASURE_CHEST, "Tavern Cellar Strongbox", 10.0, 2.5, 1.0, 1.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_tavern", lockDifficulty = 1, isTownOwned = true),

        // Fenna's Leather & Loom Cottage (interior_tannery)
        WorldNode("node_tannery_bench", NodeKind.CRAFTING_BENCH, "Fenna's Leather & Loom Bench", 3.5, 4.0, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_tannery", stationDiscipline = "tailoring"),
        WorldNode("node_tannery_hearth", NodeKind.COOKING_HEARTH, "Cottage Wax & Stew Hearth", 9.5, 3.5, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_tannery", stationDiscipline = "cooking"),
        WorldNode("node_tannery_bookshelf", NodeKind.BOOKSHELF, "Guide to Hide, Loom & Rivet", 3.0, 7.5, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_tannery", loreBookId = "book_tanners_pattern_book"),
        WorldNode("node_tannery_basin", NodeKind.WATER_BASIN, "Tanning & Spring Basin", 9.5, 7.5, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_tannery"),
        WorldNode("node_tannery_supply", NodeKind.SUPPLY_CHEST, "Tanner's Hide & Twine Trunk", 6.0, 2.5, 1.0, 1.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_tannery"),

        // Old Barnaby's Angler Shack (interior_angler_shack)
        WorldNode("node_angler_bench", NodeKind.CRAFTING_BENCH, "Barnaby's Lure & Rod Bench", 3.5, 4.0, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_angler_shack", stationDiscipline = "tinkering"),
        WorldNode("node_angler_hearth", NodeKind.COOKING_HEARTH, "Smoked-Trout Iron Stove", 9.5, 3.5, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_angler_shack", stationDiscipline = "cooking"),
        WorldNode("node_angler_bookshelf", NodeKind.LORE_LECTERN, "Silverwind & Reef Angler's Log", 3.0, 7.5, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_angler_shack", loreBookId = "book_silverwind_tide_almanac"),
        WorldNode("node_angler_basin", NodeKind.WATER_BASIN, "Brook-Water Livewell Basin", 9.5, 7.5, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_angler_shack"),
        WorldNode("node_angler_supply", NodeKind.SUPPLY_CHEST, "Barnaby's Bait & Tackle Chest", 6.0, 2.5, 1.0, 1.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_angler_shack"),

        // Silverwind Old Millhouse Ruins (interior_val_mill_ruin)
        WorldNode("lectern_minor_val_mill", NodeKind.LORE_LECTERN, "Silverwind Miller's Ledger", 4.0, 3.0, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_val_mill_ruin", loreBookId = "book_minor_val_mill"),
        WorldNode("supply_minor_val_mill", NodeKind.SUPPLY_CHEST, "Crumbled Grain Sack Crate", 8.5, 3.5, 1.0, 1.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_val_mill_ruin"),
        WorldNode("cracked_minor_val_mill", NodeKind.CRACKED_WALL, "Fractured Sluice Mortar", 11.0, 6.0, 24.0, 24.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_val_mill_ruin"),
        WorldNode("chest_minor_val_mill", NodeKind.TREASURE_CHEST, "Miller's Cellar Coffer", 13.0, 6.0, 1.0, 1.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_val_mill_ruin", lockDifficulty = 1),
        WorldNode("ore_minor_val_mill", NodeKind.ORE_COPPER, "Exposed Brookside Copper", 13.0, 8.0, 30.0, 30.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_val_mill_ruin"),

        // Westfield Shepherd's Shack (interior_val_shepherd_shack)
        WorldNode("hearth_minor_val_shepherd", NodeKind.COOKING_HEARTH, "Shepherd's Peat Hearth", 3.5, 3.5, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_val_shepherd_shack", stationDiscipline = "cooking"),
        WorldNode("basin_minor_val_shepherd", NodeKind.WATER_BASIN, "Pasture Spring Cask", 9.5, 4.0, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_val_shepherd_shack"),
        WorldNode("book_minor_val_shepherd", NodeKind.BOOKSHELF, "Westfield Pasture & Flock Log", 3.0, 7.5, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_val_shepherd_shack", loreBookId = "book_minor_val_shepherd"),
        WorldNode("bed_minor_val_shepherd", NodeKind.REST_BED, "Shepherd's Spare Cot", 9.5, 7.5, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_val_shepherd_shack"),
        WorldNode("supply_minor_val_shepherd", NodeKind.SUPPLY_CHEST, "Fold Provision Barrel", 6.0, 2.5, 1.0, 1.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_val_shepherd_shack"),

        // Mossbank Watchman's Lean-to (interior_val_watch_leanto)
        WorldNode("bench_minor_val_leanto", NodeKind.CRAFTING_BENCH, "Warden Repair Bench", 3.5, 4.0, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_val_watch_leanto"),
        WorldNode("bed_minor_val_leanto", NodeKind.REST_BED, "Patrolman's Dry Cot", 9.5, 4.0, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_val_watch_leanto"),
        WorldNode("book_minor_val_leanto", NodeKind.BOOKSHELF, "Mossbank Road-Warden's Roster", 3.0, 7.5, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_val_watch_leanto", loreBookId = "book_minor_val_leanto"),
        WorldNode("supply_minor_val_leanto", NodeKind.SUPPLY_CHEST, "Spare Lantern Crate", 9.5, 7.5, 1.0, 1.0, 0.0, BiomeId.VALENFORD, true, interiorId = "interior_val_watch_leanto"),

        // Overworld Valenford Plaza, Festival Pavilion, Astral Rift Obelisk, Proving Grounds & Waystone
        WorldNode("node_bounty_board_val", NodeKind.BOUNTY_BOARD, "Valenford Bounty Board", 187.0, 189.0, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true),
        WorldNode("node_festival_shrine_val", NodeKind.FESTIVAL_SHRINE, "Seasonal Festival Pavilion", 190.0, 195.0, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true),
        WorldNode("node_rift_obelisk_val", NodeKind.RIFT_OBELISK, "Sanctuary Astral Rift Obelisk", 174.0, 203.0, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true),
        WorldNode("node_arena_totem_val", NodeKind.ARENA_TOTEM, "Proving Grounds Challenge Standard", 223.0, 188.0, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true),
        WorldNode("waystone_valenford_west", NodeKind.WAYSTONE, "Westfield Crossroads Waystone", 52.0, 186.0, 999.0, 999.0, 0.0, BiomeId.VALENFORD, true),
    )
    z.markOcc(187, 189)
    z.markOcc(190, 195)
    z.markOcc(174, 203)
    z.markOcc(223, 188)

    val braziers = listOf(
        Triple("lantern_sq_nw", 186, 187), Triple("lantern_sq_ne", 194, 187),
        Triple("lantern_sq_sw", 186, 193), Triple("lantern_sq_se", 194, 193),
        Triple("lantern_gate_n1", 187, 173), Triple("lantern_gate_n2", 193, 173),
        Triple("lantern_gate_s1", 187, 220), Triple("lantern_gate_s2", 193, 220),
        Triple("lantern_gate_w1", 159, 187), Triple("lantern_gate_w2", 159, 193),
        Triple("lantern_gate_e1", 207, 187), Triple("lantern_gate_e2", 207, 193),
        Triple("lantern_tavern_door", 185, 214),
        Triple("lantern_tannery_door", 169, 185),
        Triple("lantern_angler_dock", 165, 260),
    )
    for ((id, x, y) in braziers) {
        z.nodes += WorldNode(id, NodeKind.LANTERN, "Iron Brazier", x.toDouble(), y.toDouble(), 999.0, 999.0, 0.0, BiomeId.VALENFORD, true)
        z.markOcc(x, y)
    }

    z.npcs += listOf(
        NPC("npc_torin", "Master Torin", role = NpcRole.BLACKSMITH, x = 7.0, y = 4.0, homeX = 7.0, homeY = 4.0, patrolRadius = 1.2, facing = Direction.S, shirtColor = "#6b3e26", hairColor = "#5c5552", skinColor = "#dfb08c", questId = "fractured_anvil", opensMarket = MarketKind.SMITH_SUPPLY, opensForge = true, interiorId = "interior_smithy", zoneId = BiomeId.VALENFORD),
        NPC("npc_aldric", "Mayor Aldric", role = NpcRole.MAYOR, x = 5.5, y = 3.5, homeX = 5.5, homeY = 3.5, patrolRadius = 1.0, facing = Direction.S, shirtColor = "#364d7a", hairColor = "#c9cdd4", skinColor = "#f2cbb0", questId = "mayors_ledger", opensMarket = MarketKind.ARMORY, interiorId = "interior_townhall", zoneId = BiomeId.VALENFORD),
        NPC("npc_orin_archivist", "Chronicler Orin", role = NpcRole.SCHOLAR, x = 8.5, y = 5.5, homeX = 8.5, homeY = 5.5, patrolRadius = 1.1, facing = Direction.SW, shirtColor = "#4c3e73", hairColor = "#9ca3af", skinColor = "#e8bfa0", questId = "main_accord_saga", interiorId = "interior_townhall", zoneId = BiomeId.VALENFORD),
        NPC("npc_mira", "Alchemist Mira", role = NpcRole.ALCHEMIST, x = 6.5, y = 4.2, homeX = 6.5, homeY = 4.2, patrolRadius = 1.1, facing = Direction.S, shirtColor = "#5e3b6e", hairColor = "#8c2d19", skinColor = "#f2cbb0", questId = "apprentice_reagents", opensMarket = MarketKind.ALCHEMIST, interiorId = "interior_apothecary", zoneId = BiomeId.VALENFORD),
        NPC("npc_healer_town", "Healer Elara", role = NpcRole.HEALER, x = 7.0, y = 4.5, homeX = 7.0, homeY = 4.5, patrolRadius = 1.1, facing = Direction.S, shirtColor = "#e2e8f0", hairColor = "#b8823c", skinColor = "#f2cbb0", questId = "sanctuary_vigil", interiorId = "interior_sanctuary", zoneId = BiomeId.VALENFORD),
        NPC("npc_bramwell", "Innkeeper Bramwell", role = NpcRole.INNKEEPER, x = 6.5, y = 4.5, homeX = 6.5, homeY = 4.5, patrolRadius = 1.3, facing = Direction.S, shirtColor = "#854d0e", hairColor = "#713f12", skinColor = "#dfb08c", questId = "hearth_and_grain", opensMarket = MarketKind.TAVERN_PROVISIONS, interiorId = "interior_tavern", zoneId = BiomeId.VALENFORD),
        NPC("npc_fenna", "Fenna the Tanner", role = NpcRole.ARTISAN, x = 6.5, y = 4.8, homeX = 6.5, homeY = 4.8, patrolRadius = 1.2, facing = Direction.S, shirtColor = "#7c2d12", hairColor = "#451a03", skinColor = "#d9a47e", questId = "tanners_craft", opensMarket = MarketKind.TANNERY_GOODS, interiorId = "interior_tannery", zoneId = BiomeId.VALENFORD),
        NPC("npc_barnaby", "Old Barnaby", role = NpcRole.ANGLER, x = 6.5, y = 4.8, homeX = 6.5, homeY = 4.8, patrolRadius = 1.2, facing = Direction.S, shirtColor = "#1e40af", hairColor = "#cbd5e1", skinColor = "#c98e68", questId = "bell_of_silverwind", opensMarket = MarketKind.ANGLER_TACKLE, interiorId = "interior_angler_shack", zoneId = BiomeId.VALENFORD),
        NPC("npc_barden_minstrel", "Minstrel Barden", role = NpcRole.MINSTREL, x = 4.2, y = 5.2, homeX = 4.2, homeY = 5.2, patrolRadius = 1.0, facing = Direction.SE, shirtColor = "#7c3aed", hairColor = "#6b4226", skinColor = "#f2cbb0", interiorId = "interior_tavern", zoneId = BiomeId.VALENFORD),
        NPC("npc_lyra", "Captain Lyra", role = NpcRole.RANGER, x = 189.0, y = 176.0, homeX = 189.0, homeY = 176.0, patrolRadius = 1.4, facing = Direction.N, shirtColor = "#2d5c3b", hairColor = "#b8823c", skinColor = "#c68c63", questId = "whispering_blight", zoneId = BiomeId.VALENFORD, nightInteriorId = "interior_tavern", nightX = 4.6, nightY = 5.8),
        NPC("npc_merrick", "Watchman Merrick", role = NpcRole.GUARD, x = 191.0, y = 204.0, homeX = 191.0, homeY = 204.0, patrolRadius = 3.2, facing = Direction.S, shirtColor = "#334155", hairColor = "#3b2416", skinColor = "#dfb08c", zoneId = BiomeId.VALENFORD, nightPatrolWaypoints = listOf(190.0 to 217.0, 185.0 to 216.0, 190.0 to 204.0, 190.0 to 195.0, 191.0 to 204.0)),
        NPC("npc_healer_val_field", "Wandering Healer Talia", role = NpcRole.HEALER, x = 102.0, y = 186.0, homeX = 102.0, homeY = 186.0, patrolRadius = 5.0, facing = Direction.E, shirtColor = "#cbd5e1", hairColor = "#6b4226", skinColor = "#dfb08c", zoneId = BiomeId.VALENFORD),
        NPC("npc_crier", "Herald Rowan", role = NpcRole.HERALD, x = 192.0, y = 188.0, homeX = 192.0, homeY = 188.0, patrolRadius = 1.8, facing = Direction.SW, shirtColor = "#8f6b24", hairColor = "#4a3525", skinColor = "#f2cbb0", zoneId = BiomeId.VALENFORD, nightInteriorId = "interior_tavern", nightX = 8.2, nightY = 5.8),
        NPC("npc_aurelia_festival", "Steward Aurelia", role = NpcRole.FESTIVAL_STEWARD, x = 193.0, y = 194.0, homeX = 193.0, homeY = 194.0, patrolRadius = 1.1, facing = Direction.SW, shirtColor = "#be185d", hairColor = "#6b4226", skinColor = "#f2cbb0", opensMarket = MarketKind.FESTIVAL_STALL, zoneId = BiomeId.VALENFORD, nightInteriorId = "interior_tavern", nightX = 6.5, nightY = 8.0),
        NPC("npc_gareth_arena", "Arena Master Gareth", role = NpcRole.ARENA_MASTER, x = 221.0, y = 189.0, homeX = 221.0, homeY = 189.0, patrolRadius = 1.0, facing = Direction.S, shirtColor = "#7f1d1d", hairColor = "#3b2416", skinColor = "#dfb08c", zoneId = BiomeId.VALENFORD),
        NPC("npc_tomas_shepherd", "Old Shepherd Tomas", role = NpcRole.HERMIT, x = 6.5, y = 4.5, homeX = 6.5, homeY = 4.5, patrolRadius = 1.1, facing = Direction.S, shirtColor = "#78716c", hairColor = "#cbd5e1", skinColor = "#dfb08c", questId = "westfield_wolf_scare", interiorId = "interior_val_shepherd_shack", zoneId = BiomeId.VALENFORD),
        NPC("npc_vex_fence", "Vex \"Silkhand\" Corvus", role = NpcRole.FENCE, x = 177.5, y = 212.5, homeX = 177.5, homeY = 212.5, patrolRadius = 1.0, facing = Direction.E, shirtColor = "#1e1b4b", hairColor = "#1f2937", skinColor = "#d9a47e", opensMarket = MarketKind.BLACK_MARKET_FENCE, zoneId = BiomeId.VALENFORD, nightInteriorId = "interior_tavern", nightX = 10.2, nightY = 8.8),
    )
    z.markOcc(189, 176)
    z.markOcc(192, 188)
    z.markOcc(193, 194)
    z.markOcc(191, 204)
    z.markOcc(221, 189)
    z.markOcc(177, 212)
    z.markOcc(PLAYER_SPAWN.first, PLAYER_SPAWN.second)
    z.markOcc(52, 186)

    z.landmarks += listOf(
        Landmark("lm_valenford", "Valenford Capital Plaza", 190, 190, 18, BiomeId.VALENFORD, discovered = true),
        Landmark("lm_hearthstone_tavern", "The Hearthstone Tavern", 182, 214, 10, BiomeId.VALENFORD, discovered = true),
        Landmark("lm_fenna_tannery", "Fenna's Leather & Loom", 166, 185, 10, BiomeId.VALENFORD, discovered = false),
        Landmark("lm_barnaby_brook", "Barnaby's Silverwind Dock", 162, 260, 12, BiomeId.VALENFORD, discovered = false),
        Landmark("lm_westfield", "Westfield Meadow", 52, 188, 14, BiomeId.VALENFORD, discovered = false),
    )

    z.populateValenfordTownDecor()

    var count = 1
    for (i in 0 until 2400) {
        val x = floor(rng.next() * (MAP_SIZE - 10)).toInt() + 5
        val y = floor(rng.next() * (MAP_SIZE - 10)).toInt() + 5
        if (x in 157..210 && y in 170..223) continue
        if (x in 218..240 && y in 173..193) continue
        if (x in 156..168 && y in 252..266) continue
        if (!z.isClear(x, y)) continue
        val r = rng.next()
        when {
            r < 0.44 -> z.nodes += WorldNode("node_val_${count++}", NodeKind.TREE_OAK, "Oak Tree", x.toDouble(), y.toDouble(), 32.0, 32.0, 0.0, BiomeId.VALENFORD, true)
            r < 0.56 -> z.nodes += WorldNode("node_val_${count++}", NodeKind.TREE_ASHWOOD, "Silver Ashwood", x.toDouble(), y.toDouble(), 44.0, 44.0, 0.0, BiomeId.VALENFORD, true)
            r < 0.84 -> z.nodes += WorldNode("node_val_${count++}", NodeKind.ORE_COPPER, "Copper Vein", x.toDouble(), y.toDouble(), 34.0, 34.0, 0.0, BiomeId.VALENFORD, true)
            r < 0.94 -> z.nodes += WorldNode("node_val_${count++}", NodeKind.HERB_PATCH, "Moonleaf Patch", x.toDouble(), y.toDouble(), 20.0, 20.0, 0.0, BiomeId.VALENFORD, false)
            else -> z.nodes += WorldNode("node_val_${count++}", NodeKind.FLORA_SUNPETAL, "Sunpetal Bloom", x.toDouble(), y.toDouble(), 26.0, 26.0, 0.0, BiomeId.VALENFORD, false)
        }
        z.markOcc(x, y)
    }

    data class FriendlySpawn(val kind: EnemyKind, val name: String, val x: Double, val y: Double, val spd: Double)
    val valFriendly = listOf(
        FriendlySpawn(EnemyKind.HARE, "Meadow Hare", 152.0, 184.0, 2.2),
        FriendlySpawn(EnemyKind.HARE, "Meadow Hare", 242.0, 166.0, 2.2),
        FriendlySpawn(EnemyKind.HARE, "Meadow Hare", 164.0, 224.0, 2.2),
        FriendlySpawn(EnemyKind.HARE, "Meadow Hare", 218.0, 232.0, 2.2),
        FriendlySpawn(EnemyKind.HARE, "Meadow Hare", 74.0, 176.0, 2.2),
        FriendlySpawn(EnemyKind.HARE, "Meadow Hare", 112.0, 212.0, 2.2),
        FriendlySpawn(EnemyKind.HARE, "Meadow Hare", 298.0, 152.0, 2.2),
        FriendlySpawn(EnemyKind.HARE, "Meadow Hare", 262.0, 256.0, 2.2),
        FriendlySpawn(EnemyKind.FOX, "Red Fox", 138.0, 148.0, 2.35),
        FriendlySpawn(EnemyKind.FOX, "Red Fox", 246.0, 134.0, 2.35),
        FriendlySpawn(EnemyKind.FOX, "Red Fox", 88.0, 218.0, 2.35),
        FriendlySpawn(EnemyKind.FOX, "Red Fox", 310.0, 218.0, 2.35),
        FriendlySpawn(EnemyKind.FOX, "Red Fox", 142.0, 294.0, 2.35),
        FriendlySpawn(EnemyKind.LUMIMOTH, "Moonlight Flutterwing", 184.0, 166.0, 1.5),
        FriendlySpawn(EnemyKind.LUMIMOTH, "Moonlight Flutterwing", 214.0, 198.0, 1.5),
        FriendlySpawn(EnemyKind.LUMIMOTH, "Moonlight Flutterwing", 124.0, 174.0, 1.5),
        FriendlySpawn(EnemyKind.LUMIMOTH, "Moonlight Flutterwing", 268.0, 178.0, 1.5),
        FriendlySpawn(EnemyKind.LUMIMOTH, "Moonlight Flutterwing", 66.0, 192.0, 1.5),
        FriendlySpawn(EnemyKind.MOSS_TURTLE, "Mossback River Tortoise", 42.0, 266.0, 0.85),
        FriendlySpawn(EnemyKind.MOSS_TURTLE, "Mossback River Tortoise", 84.0, 264.0, 0.85),
        FriendlySpawn(EnemyKind.MOSS_TURTLE, "Mossback River Tortoise", 118.0, 278.0, 0.85),
        FriendlySpawn(EnemyKind.MOSS_TURTLE, "Mossback River Tortoise", 154.0, 268.0, 0.85),
        FriendlySpawn(EnemyKind.STAR_FAWN, "Starlight Kirin-Fawn", 62.0, 164.0, 2.1),
        FriendlySpawn(EnemyKind.STAR_FAWN, "Starlight Kirin-Fawn", 276.0, 114.0, 2.1),
        FriendlySpawn(EnemyKind.STAR_FAWN, "Starlight Kirin-Fawn", 128.0, 316.0, 2.1),
    )
    for (sp in valFriendly) {
        val isSpirit = sp.kind == EnemyKind.STAR_FAWN || sp.kind == EnemyKind.LUMIMOTH
        val defDmg = if (sp.kind == EnemyKind.FOX || sp.kind == EnemyKind.STAR_FAWN) 5.0 else 0.0
        z.spawnEnemy(
            sp.kind, sp.name, sp.x, sp.y, 30.0, defDmg, sp.spd,
            if (isSpirit) listOf("arcane_herb", "mana_potion") else listOf("cured_hide", "wild_berries"),
            1 to 4, disposition = CreatureDisposition.FRIENDLY, wanderRadius = 6.0,
        )
    }

    val valStags = listOf(94 to 122, 288 to 92, 72 to 242, 296 to 286, 134 to 82, 244 to 308, 326 to 146)
    for ((sx, sy) in valStags) {
        z.spawnEnemy(EnemyKind.STAG, "Crown Stag", sx.toDouble(), sy.toDouble(), 58.0, 9.0, 2.55, listOf("roasted_venison", "cured_hide"), 4 to 10, disposition = CreatureDisposition.NEUTRAL, wanderRadius = 6.5)
    }
    listOf(108 to 156, 258 to 164, 152 to 274, 242 to 278, 304 to 108).forEach { (fx, fy) ->
        z.spawnEnemy(EnemyKind.PEREGRINE_FALCON, "Peregrine Falcon", fx.toDouble(), fy.toDouble(), 38.0, 7.0, 2.6, listOf("cured_hide", "roasted_venison"), 3 to 7, disposition = CreatureDisposition.NEUTRAL, wanderRadius = 7.0)
    }
    listOf(46 to 232, 58 to 152).forEach { (wx, wy) ->
        z.spawnEnemy(EnemyKind.WOLF, "Stray Pasture Wolf", wx.toDouble(), wy.toDouble(), 44.0, 7.0, 2.6, listOf("cured_hide", "roasted_venison"), 5 to 11, disposition = CreatureDisposition.HOSTILE, wanderRadius = 5.0)
    }
    z.spawnEnemy(EnemyKind.BOAR, "Wild Pasture Boar", 74.0, 248.0, 56.0, 9.0, 2.35, listOf("roasted_venison", "cured_hide"), 5 to 12, disposition = CreatureDisposition.NEUTRAL, wanderRadius = 5.0)

    z.spawnEnemy(
        EnemyKind.STAG, "Aurelius the Gilded Monarch", 78.0, 96.0, 135.0, 14.0, 2.65,
        listOf("valenford_hearth_pie", "cured_hide", "fey_dust", "waystone_charge"),
        32 to 55, disposition = CreatureDisposition.NEUTRAL, wanderRadius = 5.5,
        isElite = true, eliteId = "elite_aurelius_stag", eliteTitle = "Sovereign of the Outer Meadows",
    )

    z.populateZoneInteriors(BiomeId.VALENFORD)
    return z.build()
}

internal fun generateWoodsZone(rng: SeededRng): ZoneData {
    val (tiles, biomes) = createBlankBiomeGrid(BiomeId.WOODS, rng) { _, _, r ->
        if (r < 0.74) TileType.FOREST_FLOOR else TileType.GRASS
    }

    for (x in 2 until (MAP_SIZE - 2)) {
        val ry = (166.0 + sin(x * 0.055) * 9.0 + cos(x * 0.024) * 5.0).roundToInt()
        for (dy in -1..1) tiles[ry + dy][x] = TileType.WATER
        val ry2 = (78.0 + sin(x * 0.07) * 6.0).roundToInt()
        for (dy in 0..1) tiles[ry2 + dy][x] = TileType.WATER
    }

    val roadMask = BooleanArray(MAP_SIZE * MAP_SIZE)
    carveWindingRoad(tiles, 190, 371, 190, 56, 0.7, roadMask = roadMask)
    carveWindingRoad(tiles, 190, 190, 371, 190, 1.4, roadMask = roadMask)
    carveWindingRoad(tiles, 190, 190, 48, 190, 2.2, roadMask = roadMask)
    carveWindingRoad(tiles, 254, 190, 371, 88, 3.0, roadMask = roadMask)
    carveSecretEnclosure(tiles, 62, 46, TileType.FOREST_FLOOR, PortalDirection.S)
    addBorderWalls(tiles)

    val z = ZoneBuilder(BiomeId.WOODS, tiles, biomes, rng, roadMask = roadMask)

    z.addPortal(ZonePortal("portal_woods_val", BiomeId.WOODS, BiomeId.VALENFORD, "Town of Valenford", 190, 371, 190.0, 15.0, PortalDirection.S))
    z.addPortal(ZonePortal("portal_woods_ironcrag", BiomeId.WOODS, BiomeId.IRONCRAG, "Ironcrag Foothills", 371, 190, 15.0, 96.0, PortalDirection.E))
    z.addPortal(ZonePortal("portal_woods_caldera", BiomeId.WOODS, BiomeId.CALDERA, "Ashen Caldera", 371, 88, 15.0, 190.0, PortalDirection.E))

    z.addBuilding(BuildingPortal(
        id = "bldg_woods_tower", name = "Timberwatch Ranger Tower", subtitle = "Watchtower Outpost",
        kind = BuildingKind.WATCHTOWER, interiorId = "interior_woods_tower", zoneId = BiomeId.WOODS,
        overworldX = 296, overworldY = 108, doorX = 296, doorY = 110,
        interiorMap = createDungeonInteriorMap(BiomeId.WOODS, DungeonVariant.WATCHTOWER),
        spawnX = 7.0, spawnY = 12.2, exitDoorX = 7.0, exitDoorY = 14.0, ambientRgb = Triple(162, 158, 138),
    ))
    z.addBuilding(BuildingPortal(
        id = "bldg_woods_warren", name = "Hollowroot Warren", subtitle = "Tier I Cavern Dungeon",
        kind = BuildingKind.CAVE_GROTTO, interiorId = "interior_woods_warren", zoneId = BiomeId.WOODS,
        overworldX = 96, overworldY = 128, doorX = 96, doorY = 130,
        interiorMap = createDungeonInteriorMap(BiomeId.WOODS, DungeonVariant.CAVERN, secretOnEast = true),
        spawnX = DUNGEON_SPAWN_X, spawnY = DUNGEON_SPAWN_Y, exitDoorX = DUNGEON_EXIT_X, exitDoorY = DUNGEON_EXIT_Y,
        ambientRgb = Triple(96, 114, 108), isDungeon = true,
    ))
    z.addBuilding(BuildingPortal(
        id = "bldg_woods_secret", name = "Starlight Sanctum", subtitle = "Secret Sylvan Vault",
        kind = BuildingKind.SECRET_SANCTUM, interiorId = "interior_woods_secret", zoneId = BiomeId.WOODS,
        overworldX = 62, overworldY = 44, doorX = 62, doorY = 46,
        interiorMap = createDungeonInteriorMap(BiomeId.WOODS, DungeonVariant.SANCTUM),
        spawnX = 7.0, spawnY = 12.2, exitDoorX = 7.0, exitDoorY = 14.0, ambientRgb = Triple(128, 168, 178), isSecret = true, discovered = false,
    ))
    z.addBuilding(BuildingPortal(
        id = "bldg_woods_hermit_hut", name = "Fernhollow Woodsman's Hut", subtitle = "Garret's Yew Cabin",
        kind = BuildingKind.WOODLAND_HUT, interiorId = "interior_woods_hermit_hut", zoneId = BiomeId.WOODS,
        overworldX = 76, overworldY = 272, doorX = 76, doorY = 274,
        interiorMap = createMinorSiteInteriorMap(BiomeId.WOODS, isRuin = false, hasHiddenAlcove = false),
        spawnX = 6.0, spawnY = 10.2, exitDoorX = 6.0, exitDoorY = 12.0, ambientRgb = Triple(144, 162, 134),
        isMinorSite = true, discoveryChronicleId = "chronicle_minor_woods_hermit", rumorLeadId = "rumor_minor_woods_hermit",
    ))
    z.addBuilding(BuildingPortal(
        id = "bldg_woods_shrine_ruin", name = "Sylvan Waystone Ruin", subtitle = "Overgrown Grove Altar",
        kind = BuildingKind.STONE_RUIN, interiorId = "interior_woods_shrine_ruin", zoneId = BiomeId.WOODS,
        overworldX = 292, overworldY = 292, doorX = 292, doorY = 294,
        interiorMap = createMinorSiteInteriorMap(BiomeId.WOODS, isRuin = true, hasHiddenAlcove = false),
        spawnX = 6.0, spawnY = 10.2, exitDoorX = 6.0, exitDoorY = 12.0, ambientRgb = Triple(118, 162, 138),
        isMinorSite = true, discoveryChronicleId = "chronicle_minor_woods_shrine",
    ))
    z.addBuilding(BuildingPortal(
        id = "bldg_woods_trapper_shack", name = "Briarbrook Trapper's Shack", subtitle = "Abandoned Peltry Camp",
        kind = BuildingKind.HERMIT_SHACK, interiorId = "interior_woods_trapper_shack", zoneId = BiomeId.WOODS,
        overworldX = 118, overworldY = 52, doorX = 118, doorY = 54,
        interiorMap = createMinorSiteInteriorMap(BiomeId.WOODS, isRuin = false, hasHiddenAlcove = true),
        spawnX = 7.0, spawnY = 10.2, exitDoorX = 7.0, exitDoorY = 12.0, ambientRgb = Triple(138, 146, 128),
        isMinorSite = true, discoveryChronicleId = "chronicle_minor_woods_trapper",
    ))

    z.nodes += listOf(
        // Timberwatch Ranger Tower furnished hub
        WorldNode("chest_woods_tower", NodeKind.TREASURE_CHEST, "Ranger Tower Footlocker", 7.0, 3.0, 1.0, 1.0, 0.0, BiomeId.WOODS, true, "interior_woods_tower", lockDifficulty = 1),
        WorldNode("herb_woods_tower", NodeKind.HERB_PATCH, "Dried Moonleaf Bundle", 11.0, 6.0, 15.0, 15.0, 0.0, BiomeId.WOODS, false, "interior_woods_tower"),
        WorldNode("bench_woods_tower", NodeKind.CRAFTING_BENCH, "Timberwatch Fletching Bench", 12.0, 8.0, 999.0, 999.0, 0.0, BiomeId.WOODS, true, "interior_woods_tower"),
        WorldNode("hearth_woods_tower", NodeKind.COOKING_HEARTH, "Ranger Stew Hearth", 2.0, 7.0, 999.0, 999.0, 0.0, BiomeId.WOODS, true, "interior_woods_tower"),
        WorldNode("basin_woods_tower", NodeKind.WATER_BASIN, "Timberwatch Rain Barrel", 2.0, 11.0, 999.0, 999.0, 0.0, BiomeId.WOODS, true, "interior_woods_tower"),
        WorldNode("bed_woods_tower", NodeKind.REST_BED, "Ranger Bunk Cot", 12.0, 12.0, 999.0, 999.0, 0.0, BiomeId.WOODS, true, "interior_woods_tower"),
        WorldNode("supply_woods_tower", NodeKind.SUPPLY_CHEST, "Ranger Ration Crate", 12.0, 5.0, 999.0, 999.0, 0.0, BiomeId.WOODS, true, "interior_woods_tower"),
        WorldNode("book_woods_tower_log", NodeKind.BOOKSHELF, "Timberwatch Patrol Log", 3.0, 2.0, 999.0, 999.0, 0.0, BiomeId.WOODS, true, "interior_woods_tower", loreBookId = "book_timberwatch_patrol_log"),
        WorldNode("lectern_woods_tower_notes", NodeKind.LORE_LECTERN, "Hollowroot Survey Folio", 11.0, 2.0, 999.0, 999.0, 0.0, BiomeId.WOODS, true, "interior_woods_tower", loreBookId = "book_hollowroot_field_notes"),
        // Hollowroot Warren wing resources
        WorldNode("herb_warren_west", NodeKind.HERB_PATCH, "Cavern Moonleaf", 5.0, 16.0, 15.0, 15.0, 0.0, BiomeId.WOODS, false, "interior_woods_warren"),
        WorldNode("ore_warren_east", NodeKind.ORE_COPPER, "Rootbound Copper Vein", 19.0, 16.0, 30.0, 30.0, 0.0, BiomeId.WOODS, true, "interior_woods_warren"),
        // Starlight Sanctum secret cave
        WorldNode("chest_woods_secret", NodeKind.TREASURE_CHEST, "Fey Starlight Coffer", 7.0, 3.0, 1.0, 1.0, 0.0, BiomeId.WOODS, true, "interior_woods_secret", lockDifficulty = 2),
        WorldNode("herb_woods_secret", NodeKind.HERB_PATCH, "Luminous Starleaf", 3.0, 7.0, 15.0, 15.0, 0.0, BiomeId.WOODS, false, "interior_woods_secret"),

        // Fernhollow Woodsman's Hut (interior_woods_hermit_hut)
        WorldNode("bench_minor_woods_hermit", NodeKind.CRAFTING_BENCH, "Yew Stave Carving Bench", 3.5, 4.0, 999.0, 999.0, 0.0, BiomeId.WOODS, true, "interior_woods_hermit_hut"),
        WorldNode("hearth_minor_woods_hermit", NodeKind.COOKING_HEARTH, "Pine-Smoke Cabin Hearth", 9.5, 3.5, 999.0, 999.0, 0.0, BiomeId.WOODS, true, "interior_woods_hermit_hut", stationDiscipline = "cooking"),
        WorldNode("book_minor_woods_hermit", NodeKind.BOOKSHELF, "Garret's Yew-Seasoning Notes", 3.0, 7.5, 999.0, 999.0, 0.0, BiomeId.WOODS, true, "interior_woods_hermit_hut", loreBookId = "book_minor_woods_hermit"),
        WorldNode("bed_minor_woods_hermit", NodeKind.REST_BED, "Garret's Moss-Quilt Bunk", 9.5, 7.5, 999.0, 999.0, 0.0, BiomeId.WOODS, true, "interior_woods_hermit_hut"),
        WorldNode("basin_minor_woods_hermit", NodeKind.WATER_BASIN, "Cabin Rainwater Barrel", 6.0, 2.5, 999.0, 999.0, 0.0, BiomeId.WOODS, true, "interior_woods_hermit_hut"),

        // Sylvan Waystone Ruin (interior_woods_shrine_ruin)
        WorldNode("shrine_minor_woods_sylvan", NodeKind.SHRINE, "Sylvan Waystone Shrine", 6.0, 3.5, 999.0, 999.0, 0.0, BiomeId.WOODS, true, "interior_woods_shrine_ruin"),
        WorldNode("lectern_minor_woods_shrine", NodeKind.LORE_LECTERN, "Stele of the Green Waystone", 3.0, 7.5, 999.0, 999.0, 0.0, BiomeId.WOODS, true, "interior_woods_shrine_ruin", loreBookId = "book_minor_woods_shrine"),
        WorldNode("herb_minor_woods_shrine", NodeKind.HERB_PATCH, "Wild Grove Moonleaf", 9.5, 7.5, 15.0, 15.0, 0.0, BiomeId.WOODS, false, "interior_woods_shrine_ruin"),
        WorldNode("chest_minor_woods_shrine", NodeKind.TREASURE_CHEST, "Moss-Draped Offering Chest", 9.5, 3.5, 1.0, 1.0, 0.0, BiomeId.WOODS, true, "interior_woods_shrine_ruin", lockDifficulty = 1),

        // Briarbrook Trapper's Shack (interior_woods_trapper_shack)
        WorldNode("bench_minor_woods_trapper", NodeKind.CRAFTING_BENCH, "Trapper's Snare Bench", 3.5, 4.0, 999.0, 999.0, 0.0, BiomeId.WOODS, true, "interior_woods_trapper_shack"),
        WorldNode("book_minor_woods_trapper", NodeKind.BOOKSHELF, "Briarbrook Trapper's Tally", 3.5, 7.5, 999.0, 999.0, 0.0, BiomeId.WOODS, true, "interior_woods_trapper_shack", loreBookId = "book_minor_woods_trapper"),
        WorldNode("supply_minor_woods_trapper", NodeKind.SUPPLY_CHEST, "Abandoned Pelt Sack", 8.5, 3.5, 1.0, 1.0, 0.0, BiomeId.WOODS, true, "interior_woods_trapper_shack"),
        WorldNode("cracked_minor_woods_trapper", NodeKind.CRACKED_WALL, "Cracked Root-Cellar Stone", 11.0, 6.0, 24.0, 24.0, 0.0, BiomeId.WOODS, true, "interior_woods_trapper_shack"),
        WorldNode("chest_minor_woods_trapper", NodeKind.TREASURE_CHEST, "Fennick's Hidden Lockbox", 13.0, 6.0, 1.0, 1.0, 0.0, BiomeId.WOODS, true, "interior_woods_trapper_shack", lockDifficulty = 2),
        WorldNode("herb_minor_woods_trapper", NodeKind.HERB_PATCH, "Cellar Shadeleaf", 13.0, 8.0, 15.0, 15.0, 0.0, BiomeId.WOODS, false, "interior_woods_trapper_shack"),
    )
    z.addDungeonInteractiveSuite(
        DungeonSuiteConfig(
            interiorId = "interior_woods_warren",
            biome = BiomeId.WOODS,
            bossId = "boss_woods_warren",
            bossChestId = "chest_warren_boss",
            bossChestName = "Hollowroot Sanctum Relic Hoard",
            relicLootId = "relic_elderroot_spear",
            sanctumLoreBookId = "book_sanctum_hollowroot_tablet",
            sanctumLoreTitle = "Tablet of the Sylvan Accord",
            secretOnEast = true,
            westTrapKind = NodeKind.TRAP_SPIKE,
            eastTrapKind = NodeKind.TRAP_SPIKE,
            trapDamage = 14.0,
            secretOreKind = NodeKind.ORE_IRON,
            secretOreName = "Hidden Rootbound Iron Vein",
            sanctumResourceKind = NodeKind.HERB_PATCH,
            sanctumResourceName = "Ancient Sylvan Moonleaf",
        ),
    )
    for (sy in 38..56) for (sx in 54..70) z.markOcc(sx, sy)
    for (sy in 106..114) for (sx in 292..300) z.markOcc(sx, sy)
    for (sy in 126..134) for (sx in 92..100) z.markOcc(sx, sy)
    for ((mx, my) in listOf(76 to 272, 292 to 292, 118 to 52)) {
        for (sy in (my - 3)..(my + 4)) for (sx in (mx - 3)..(mx + 3)) z.markOcc(sx, sy)
        for (sy in (my + 1)..(my + 3)) for (sx in (mx - 1)..(mx + 1)) {
            if (tiles[sy][sx] == TileType.FOREST_FLOOR || tiles[sy][sx] == TileType.GRASS) tiles[sy][sx] = TileType.DIRT
            z.markRoadTile(sx, sy)
        }
    }

    z.nodes += listOf(
        WorldNode("node_shrine_woods", NodeKind.SHRINE, "Ancient Grove Shrine", 190.0, 52.0, 999.0, 999.0, 0.0, BiomeId.WOODS, true),
        WorldNode("waystone_woods_north", NodeKind.WAYSTONE, "Northern Grove Waystone", 222.0, 98.0, 999.0, 999.0, 0.0, BiomeId.WOODS, true),
        WorldNode("waystone_woods_west", NodeKind.WAYSTONE, "Mossbrook Waystone", 48.0, 186.0, 999.0, 999.0, 0.0, BiomeId.WOODS, true),
        WorldNode("lantern_woods_brook_1", NodeKind.LANTERN, "Iron Brazier", 187.0, 162.0, 999.0, 999.0, 0.0, BiomeId.WOODS, true),
        WorldNode("lantern_woods_brook_2", NodeKind.LANTERN, "Iron Brazier", 193.0, 170.0, 999.0, 999.0, 0.0, BiomeId.WOODS, true),
    )
    z.markOcc(190, 52); z.markOcc(222, 98); z.markOcc(48, 186); z.markOcc(187, 162); z.markOcc(193, 170)

    listOf(
        Triple("chest_woods_west", "Mossbound Chest", 36 to 98),
        Triple("chest_woods_deep", "Elder Bough Cache", 112 to 34),
        Triple("chest_woods_east", "Ranger Cache", 316 to 48),
        Triple("chest_woods_south", "Briarwood Coffer", 44 to 312),
    ).forEach { (id, name, pos) ->
        z.nodes += WorldNode(id, NodeKind.TREASURE_CHEST, name, pos.first.toDouble(), pos.second.toDouble(), 1.0, 1.0, 0.0, BiomeId.WOODS, true)
        z.markOcc(pos.first, pos.second)
    }

    z.npcs += listOf(
        NPC("npc_healer_wandering_1", "Wandering Healer Galen", role = NpcRole.HEALER, x = 180.0, y = 228.0, homeX = 180.0, homeY = 228.0, patrolRadius = 6.0, facing = Direction.S, shirtColor = "#cbd5e1", hairColor = "#c9cdd4", skinColor = "#dfb08c", zoneId = BiomeId.WOODS),
        NPC("npc_yara_woods", "Trapper Yara", role = NpcRole.MERCHANT, x = 186.0, y = 174.0, homeX = 186.0, homeY = 174.0, patrolRadius = 1.4, facing = Direction.S, shirtColor = "#2d5c3b", hairColor = "#5c2c16", skinColor = "#d9a47e", opensMarket = MarketKind.ARMORY, zoneId = BiomeId.WOODS, nightInteriorId = "interior_woods_tower", nightX = 5.0, nightY = 9.0),
        NPC("npc_kaelen_woods", "Watch-Scout Kaelen", role = NpcRole.SCOUT, x = 6.5, y = 6.5, homeX = 6.5, homeY = 6.5, patrolRadius = 1.3, facing = Direction.S, shirtColor = "#2b4d34", hairColor = "#4a3222", skinColor = "#d69d76", interiorId = "interior_woods_tower", zoneId = BiomeId.WOODS),
        NPC("npc_rowan_timberwatch", "Fletcher Rowan", role = NpcRole.MERCHANT, x = 9.0, y = 7.5, homeX = 9.0, homeY = 7.5, patrolRadius = 1.2, facing = Direction.W, shirtColor = "#1f4f32", hairColor = "#7c4722", skinColor = "#dfb08c", opensMarket = MarketKind.ARMORY, interiorId = "interior_woods_tower", zoneId = BiomeId.WOODS),
        NPC("npc_garret_woodsman", "Old Woodsman Garret", role = NpcRole.HERMIT, x = 6.5, y = 4.5, homeX = 6.5, homeY = 4.5, patrolRadius = 1.1, facing = Direction.S, shirtColor = "#14532d", hairColor = "#9ca3af", skinColor = "#d9a47e", questId = "fernhollow_yew_wards", interiorId = "interior_woods_hermit_hut", zoneId = BiomeId.WOODS),
    )
    z.markOcc(186, 174)

    z.landmarks += listOf(
        Landmark("lm_brook_crossing", "Whispering Brook Bridge", 190, 166, 14, BiomeId.WOODS),
        Landmark("lm_shrine", "Ancient Grove Shrine", 190, 52, 15, BiomeId.WOODS),
        Landmark("lm_timberwatch", "Timberwatch Ranger Tower", 296, 108, 15, BiomeId.WOODS),
        Landmark("lm_hollowroot", "Hollowroot Warren", 96, 128, 14, BiomeId.WOODS),
        Landmark("lm_mossbrook", "Mossbrook Crossing", 48, 188, 14, BiomeId.WOODS),
        Landmark("lm_secret_sylvan", "Sylvan Starlight Alcove", 62, 48, 9, BiomeId.WOODS, isSecret = true, interiorId = "interior_woods_secret"),
    )

    z.populateWoodsOutpostDecor()

    var count = 1
    for (i in 0 until 6200) {
        val x = floor(rng.next() * (MAP_SIZE - 10)).toInt() + 5
        val y = floor(rng.next() * (MAP_SIZE - 10)).toInt() + 5
        if (!z.isClear(x, y)) continue
        val r = rng.next()
        when {
            r < 0.34 -> z.nodes += WorldNode("node_w_${count++}", NodeKind.TREE_OAK, "Oak Tree", x.toDouble(), y.toDouble(), 34.0, 34.0, 0.0, BiomeId.WOODS, true)
            r < 0.46 -> z.nodes += WorldNode("node_w_${count++}", NodeKind.TREE_ASHWOOD, "Silver Ashwood", x.toDouble(), y.toDouble(), 46.0, 46.0, 0.0, BiomeId.WOODS, true)
            r < 0.68 -> z.nodes += WorldNode("node_w_${count++}", NodeKind.TREE_YEW, "Ancient Yew", x.toDouble(), y.toDouble(), 56.0, 56.0, 0.0, BiomeId.WOODS, true)
            r < 0.74 -> z.nodes += WorldNode("node_w_${count++}", NodeKind.TREE_ELDERWOOD, "Elderwood Spire", x.toDouble(), y.toDouble(), 90.0, 90.0, 0.0, BiomeId.WOODS, true)
            r < 0.80 -> z.nodes += WorldNode("node_w_${count++}", NodeKind.ORE_IRON, "Forest Iron Seam", x.toDouble(), y.toDouble(), 52.0, 52.0, 0.0, BiomeId.WOODS, true)
            r < 0.88 -> z.nodes += WorldNode("node_w_${count++}", NodeKind.HERB_PATCH, "Moonleaf Patch", x.toDouble(), y.toDouble(), 20.0, 20.0, 0.0, BiomeId.WOODS, false)
            else -> z.nodes += WorldNode("node_w_${count++}", NodeKind.FLORA_SILVERLEAF, "Silverleaf & Shadowcap", x.toDouble(), y.toDouble(), 32.0, 32.0, 0.0, BiomeId.WOODS, false)
        }
        z.markOcc(x, y)
    }

    val wolfCoords = listOf(
        138 to 304, 242 to 308, 94 to 268, 286 to 262, 62 to 224, 312 to 224,
        128 to 198, 246 to 174, 96 to 134, 282 to 132, 58 to 92, 326 to 98,
        146 to 94, 234 to 62, 84 to 48, 296 to 44, 192 to 118, 46 to 326, 332 to 318,
    )
    for ((ax, ay) in wolfCoords) {
        z.spawnEnemy(EnemyKind.WOLF, "Timber Wolf", ax.toDouble(), ay.toDouble(), 52.0, 8.0, 2.75, listOf("cured_hide", "arcane_herb", "roasted_venison"), 7 to 16)
        z.spawnEnemy(EnemyKind.WOLF, "Timber Wolf", (ax + 4).toDouble(), (ay - 3).toDouble(), 52.0, 8.0, 2.75, listOf("cured_hide", "arcane_herb", "roasted_venison"), 7 to 16)
    }

    val spriteCoords = listOf(76 to 112, 156 to 72, 246 to 84, 316 to 128, 64 to 276, 298 to 288, 116 to 48, 268 to 42)
    for ((sx, sy) in spriteCoords) {
        z.spawnEnemy(EnemyKind.THORN_SPRITE, "Bramble Husk-Drifter", sx.toDouble(), sy.toDouble(), 66.0, 11.0, 2.25, listOf("oak_timber", "yew_timber", "arcane_herb", "wild_berries"), 10 to 22)
    }

    data class WoodsFriendly(val kind: EnemyKind, val name: String, val x: Double, val y: Double, val spd: Double)
    val woodsFriendly = listOf(
        WoodsFriendly(EnemyKind.LUMIMOTH, "Moonlight Flutterwing", 184.0, 338.0, 1.5),
        WoodsFriendly(EnemyKind.LUMIMOTH, "Moonlight Flutterwing", 196.0, 294.0, 1.5),
        WoodsFriendly(EnemyKind.LUMIMOTH, "Moonlight Flutterwing", 178.0, 152.0, 1.5),
        WoodsFriendly(EnemyKind.LUMIMOTH, "Moonlight Flutterwing", 202.0, 68.0, 1.5),
        WoodsFriendly(EnemyKind.LUMIMOTH, "Moonlight Flutterwing", 98.0, 184.0, 1.5),
        WoodsFriendly(EnemyKind.LUMIMOTH, "Moonlight Flutterwing", 274.0, 186.0, 1.5),
        WoodsFriendly(EnemyKind.FOX, "Red Fox", 162.0, 314.0, 2.35),
        WoodsFriendly(EnemyKind.FOX, "Red Fox", 224.0, 258.0, 2.35),
        WoodsFriendly(EnemyKind.FOX, "Red Fox", 112.0, 212.0, 2.35),
        WoodsFriendly(EnemyKind.FOX, "Red Fox", 262.0, 148.0, 2.35),
        WoodsFriendly(EnemyKind.MOSS_TURTLE, "Mossback River Tortoise", 168.0, 160.0, 0.85),
        WoodsFriendly(EnemyKind.MOSS_TURTLE, "Mossback River Tortoise", 214.0, 162.0, 0.85),
        WoodsFriendly(EnemyKind.MOSS_TURTLE, "Mossback River Tortoise", 142.0, 74.0, 0.85),
        WoodsFriendly(EnemyKind.STAR_FAWN, "Starlight Kirin-Fawn", 182.0, 58.0, 2.1),
        WoodsFriendly(EnemyKind.STAR_FAWN, "Starlight Kirin-Fawn", 200.0, 60.0, 2.1),
        WoodsFriendly(EnemyKind.STAR_FAWN, "Starlight Kirin-Fawn", 292.0, 112.0, 2.1),
    )
    for (sp in woodsFriendly) {
        val isSpirit = sp.kind == EnemyKind.STAR_FAWN || sp.kind == EnemyKind.LUMIMOTH
        val defDmg = if (sp.kind == EnemyKind.FOX || sp.kind == EnemyKind.STAR_FAWN) 5.0 else 0.0
        z.spawnEnemy(
            sp.kind, sp.name, sp.x, sp.y, 32.0, defDmg, sp.spd,
            if (isSpirit) listOf("arcane_herb", "mana_potion") else listOf("cured_hide", "wild_berries"),
            1 to 4, disposition = CreatureDisposition.FRIENDLY, wanderRadius = 5.5,
        )
    }

    listOf(154 to 246, 234 to 212, 74 to 168, 296 to 162, 174 to 118, 218 to 92).forEach { (sx, sy) ->
        z.spawnEnemy(EnemyKind.STAG, "Crown Stag", sx.toDouble(), sy.toDouble(), 62.0, 10.0, 2.6, listOf("roasted_venison", "cured_hide", "wild_berries"), 5 to 12, disposition = CreatureDisposition.NEUTRAL, wanderRadius = 6.0)
    }
    listOf(118 to 284, 268 to 288, 148 to 146, 254 to 118, 84 to 218, 308 to 206).forEach { (bx, by) ->
        z.spawnEnemy(EnemyKind.BOAR, "Briarback Boar", bx.toDouble(), by.toDouble(), 68.0, 12.0, 2.4, listOf("roasted_venison", "cured_hide"), 7 to 15, disposition = CreatureDisposition.NEUTRAL, wanderRadius = 5.0)
    }
    listOf(72 to 252, 276 to 248, 128 to 88, 258 to 68, 168 to 198).forEach { (bx, by) ->
        z.spawnEnemy(EnemyKind.IRONBACK_BEAR, "Ironback Grizzly", bx.toDouble(), by.toDouble(), 92.0, 15.0, 2.25, listOf("roasted_venison", "cured_hide", "taming_treat"), 12 to 24, disposition = CreatureDisposition.NEUTRAL, wanderRadius = 5.5)
    }
    listOf(188 to 44, 66 to 56, 286 to 62).forEach { (ux, uy) ->
        z.spawnEnemy(EnemyKind.MOONVEIL_UNICORN, "Moonveil Unicorn", ux.toDouble(), uy.toDouble(), 148.0, 18.0, 2.7, listOf("fey_dust", "arcane_herb", "mana_potion"), 28 to 52, disposition = CreatureDisposition.NEUTRAL, wanderRadius = 6.5)
    }

    z.spawnEnemy(EnemyKind.WOLF, "Warren Pack-Wolf", 6.0, 22.0, 56.0, 9.0, 2.75, listOf("cured_hide", "roasted_venison"), 8 to 16, interiorId = "interior_woods_warren", wanderRadius = 2.0)
    z.spawnEnemy(EnemyKind.THORN_SPRITE, "Hollowroot Creeper", 18.0, 22.0, 68.0, 11.0, 2.2, listOf("yew_timber", "fey_dust", "arcane_herb"), 12 to 24, interiorId = "interior_woods_warren", wanderRadius = 2.0)
    z.spawnEnemy(EnemyKind.WOLF, "Cave Timber Stalker", 12.0, 19.0, 64.0, 10.0, 2.8, listOf("cured_hide", "arcane_herb", "healing_potion"), 10 to 20, interiorId = "interior_woods_warren", wanderRadius = 2.2)
    z.spawnEnemy(EnemyKind.WOLF, "Elderroot Alpha", 12.0, 10.0, 165.0, 14.0, 2.85, listOf("cured_hide", "fey_dust", "treasure_map", "mana_potion"), 35 to 65, isBoss = true, interiorId = "interior_woods_warren", wanderRadius = 2.2, customId = "boss_woods_warren")
    z.spawnEnemy(EnemyKind.STAR_FAWN, "Sanctum Kirin-Fawn", 7.0, 7.0, 38.0, 6.0, 1.9, listOf("fey_dust", "arcane_herb"), 4 to 9, disposition = CreatureDisposition.FRIENDLY, interiorId = "interior_woods_secret", wanderRadius = 2.5)

    z.spawnEnemy(
        EnemyKind.WOLF, "Fenris the Gloom-Fang", 82.0, 74.0, 175.0, 17.0, 2.85,
        listOf("elderwood_venison_stew", "fey_dust", "treasure_map", "silken_snare"), 42 to 72,
        wanderRadius = 4.5, isElite = true, eliteId = "elite_fenris_alpha", eliteTitle = "Apex Terror of Whispering Woods",
    )
    z.spawnEnemy(
        EnemyKind.THORN_SPRITE, "Moss-Bound Treant Stalker", 6.0, 5.5, 145.0, 16.0, 2.3,
        listOf("yew_timber", "fey_dust", "arcane_herb", "treasure_map"), 30 to 55,
        interiorId = "interior_woods_shrine_ruin", wanderRadius = 1.8, isElite = true,
        eliteId = "elite_woods_treant_stalker", eliteTitle = "Guardian of the Sylvan Waystone",
    )

    z.populateZoneInteriors(BiomeId.WOODS)
    return z.build()
}

internal fun generateIroncragZone(rng: SeededRng): ZoneData {
    val (tiles, biomes) = createBlankBiomeGrid(BiomeId.IRONCRAG, rng) { _, _, r ->
        if (r < 0.66) TileType.STONE else TileType.DIRT
    }

    val roadMask = BooleanArray(MAP_SIZE * MAP_SIZE)
    carveWindingRoad(tiles, 9, 190, 336, 190, 0.9, roadMask = roadMask)
    carveWindingRoad(tiles, 9, 96, 190, 190, 1.7, roadMask = roadMask)
    carveWindingRoad(tiles, 190, 190, 190, 9, 2.4, roadMask = roadMask)
    carveWindingRoad(tiles, 190, 190, 190, 371, 3.1, roadMask = roadMask)
    carveWindingRoad(tiles, 210, 190, 285, 136, 3.8, roadMask = roadMask)

    for (x in 275..295) {
        if (abs(x - 285) > 2) {
            tiles[128][x] = TileType.WALL
            tiles[144][x] = TileType.WALL
        }
    }
    for (y in 128..144) {
        if (abs(y - 136) > 2) {
            tiles[y][275] = TileType.WALL
            tiles[y][295] = TileType.WALL
        }
    }
    for (y in 194..197) for (x in 175..178) tiles[y][x] = TileType.WATER
    for (y in 184..186) for (x in 342..344) tiles[y][x] = TileType.WATER
    for (y in 182..186) for (x in 193..197) if (tiles[y][x] == TileType.WALL) tiles[y][x] = TileType.STONE
    carveSecretEnclosure(tiles, 60, 310, TileType.STONE, PortalDirection.E)
    addBorderWalls(tiles)

    val z = ZoneBuilder(BiomeId.IRONCRAG, tiles, biomes, rng, roadMask = roadMask)

    z.addBuilding(BuildingPortal(
        id = "bldg_ironcrag_tower", name = "Eastern Watchtower", subtitle = "Highland Garrison",
        kind = BuildingKind.WATCHTOWER, interiorId = "interior_ironcrag_tower", zoneId = BiomeId.IRONCRAG,
        overworldX = 336, overworldY = 194, doorX = 336, doorY = 196,
        interiorMap = createDungeonInteriorMap(BiomeId.IRONCRAG, DungeonVariant.WATCHTOWER),
        spawnX = 7.0, spawnY = 12.2, exitDoorX = 7.0, exitDoorY = 14.0, ambientRgb = Triple(164, 148, 132),
    ))
    z.addBuilding(BuildingPortal(
        id = "bldg_ironcrag_mine", name = "Collapsed Mithril Mineshaft", subtitle = "Tier II Cavern Dungeon",
        kind = BuildingKind.CAVE_GROTTO, interiorId = "interior_ironcrag_mine", zoneId = BiomeId.IRONCRAG,
        overworldX = 108, overworldY = 66, doorX = 108, doorY = 68,
        interiorMap = createDungeonInteriorMap(BiomeId.IRONCRAG, DungeonVariant.CAVERN, secretOnEast = true),
        spawnX = DUNGEON_SPAWN_X, spawnY = DUNGEON_SPAWN_Y, exitDoorX = DUNGEON_EXIT_X, exitDoorY = DUNGEON_EXIT_Y,
        ambientRgb = Triple(104, 118, 134), isDungeon = true,
    ))
    z.addBuilding(BuildingPortal(
        id = "bldg_ironcrag_secret", name = "Smuggler's Sealed Vault", subtitle = "Secret Highland Cache",
        kind = BuildingKind.SECRET_SANCTUM, interiorId = "interior_ironcrag_secret", zoneId = BiomeId.IRONCRAG,
        overworldX = 60, overworldY = 308, doorX = 60, doorY = 310,
        interiorMap = createDungeonInteriorMap(BiomeId.IRONCRAG, DungeonVariant.SANCTUM),
        spawnX = 7.0, spawnY = 12.2, exitDoorX = 7.0, exitDoorY = 14.0, ambientRgb = Triple(134, 152, 168), isSecret = true, discovered = false,
    ))
    z.addBuilding(BuildingPortal(
        id = "bldg_ironcrag_assay_shack", name = "Old Assay Office Shack", subtitle = "Halvard's Claim House",
        kind = BuildingKind.HERMIT_SHACK, interiorId = "interior_ironcrag_assay_shack", zoneId = BiomeId.IRONCRAG,
        overworldX = 78, overworldY = 240, doorX = 78, doorY = 242,
        interiorMap = createMinorSiteInteriorMap(BiomeId.IRONCRAG, isRuin = false, hasHiddenAlcove = false),
        spawnX = 6.0, spawnY = 10.2, exitDoorX = 6.0, exitDoorY = 12.0, ambientRgb = Triple(160, 140, 122),
        isMinorSite = true, discoveryChronicleId = "chronicle_minor_ironcrag_assay", rumorLeadId = "rumor_minor_ironcrag_assay",
    ))
    z.addBuilding(BuildingPortal(
        id = "bldg_ironcrag_quarry_ruin", name = "Golem-Shattered Quarry Ruin", subtitle = "Overrun Clan Outpost",
        kind = BuildingKind.STONE_RUIN, interiorId = "interior_ironcrag_quarry_ruin", zoneId = BiomeId.IRONCRAG,
        overworldX = 310, overworldY = 94, doorX = 310, doorY = 96,
        interiorMap = createMinorSiteInteriorMap(BiomeId.IRONCRAG, isRuin = true, hasHiddenAlcove = true),
        spawnX = 7.0, spawnY = 10.2, exitDoorX = 7.0, exitDoorY = 12.0, ambientRgb = Triple(132, 140, 152),
        isMinorSite = true, discoveryChronicleId = "chronicle_minor_ironcrag_quarry",
    ))

    z.nodes += listOf(
        // Eastern Watchtower Highland Garrison furnished hub
        WorldNode("node_bank_iron", NodeKind.BANK_CHEST, "Outpost Courier Vault", 3.0, 5.0, 999.0, 999.0, 0.0, BiomeId.IRONCRAG, true, "interior_ironcrag_tower"),
        WorldNode("chest_iron_tower", NodeKind.TREASURE_CHEST, "Watchtower Armory Chest", 7.0, 3.0, 1.0, 1.0, 0.0, BiomeId.IRONCRAG, true, "interior_ironcrag_tower", lockDifficulty = 1),
        WorldNode("anvil_iron_tower", NodeKind.ANVIL_FORGE, "Garrison Field Anvil", 12.0, 6.0, 999.0, 999.0, 0.0, BiomeId.IRONCRAG, true, "interior_ironcrag_tower"),
        WorldNode("bench_iron_tower", NodeKind.CRAFTING_BENCH, "Siege Rivet Workbench", 12.0, 9.0, 999.0, 999.0, 0.0, BiomeId.IRONCRAG, true, "interior_ironcrag_tower"),
        WorldNode("hearth_iron_tower", NodeKind.COOKING_HEARTH, "Garrison Mess Hearth", 2.0, 8.0, 999.0, 999.0, 0.0, BiomeId.IRONCRAG, true, "interior_ironcrag_tower"),
        WorldNode("basin_iron_tower", NodeKind.WATER_BASIN, "Highland Quench Barrel", 2.0, 11.0, 999.0, 999.0, 0.0, BiomeId.IRONCRAG, true, "interior_ironcrag_tower"),
        WorldNode("bed_iron_tower", NodeKind.REST_BED, "Garrison Barracks Cot", 12.0, 12.0, 999.0, 999.0, 0.0, BiomeId.IRONCRAG, true, "interior_ironcrag_tower"),
        WorldNode("supply_iron_tower", NodeKind.SUPPLY_CHEST, "Garrison Quartermaster Crate", 12.0, 4.0, 999.0, 999.0, 0.0, BiomeId.IRONCRAG, true, "interior_ironcrag_tower"),
        WorldNode("book_iron_tower_roll", NodeKind.BOOKSHELF, "Highland Garrison Roll", 3.0, 2.0, 999.0, 999.0, 0.0, BiomeId.IRONCRAG, true, "interior_ironcrag_tower", loreBookId = "book_ironcrag_garrison_roll"),
        WorldNode("lectern_iron_tower_survey", NodeKind.LORE_LECTERN, "Mithril Shaft Survey", 11.0, 2.0, 999.0, 999.0, 0.0, BiomeId.IRONCRAG, true, "interior_ironcrag_tower", loreBookId = "book_mithril_shaft_survey"),
        // Mithril Mine wing resources
        WorldNode("ore_mine_mithril_1", NodeKind.ORE_MITHRIL, "Deep Mithril Seam", 5.0, 16.0, 70.0, 70.0, 0.0, BiomeId.IRONCRAG, true, "interior_ironcrag_mine"),
        WorldNode("ore_mine_mithril_2", NodeKind.ORE_MITHRIL, "Deep Mithril Seam", 19.0, 16.0, 70.0, 70.0, 0.0, BiomeId.IRONCRAG, true, "interior_ironcrag_mine"),
        // Smuggler's Secret Vault
        WorldNode("ore_iron_secret", NodeKind.ORE_MITHRIL, "Smuggled Mithril Cluster", 11.0, 6.0, 70.0, 70.0, 0.0, BiomeId.IRONCRAG, true, "interior_ironcrag_secret"),
        WorldNode("chest_iron_secret", NodeKind.TREASURE_CHEST, "Sealed Smuggler Strongbox", 7.0, 3.0, 1.0, 1.0, 0.0, BiomeId.IRONCRAG, true, "interior_ironcrag_secret", lockDifficulty = 3),

        // Old Assay Office Shack (interior_ironcrag_assay_shack)
        WorldNode("anvil_minor_iron_assay", NodeKind.ANVIL_FORGE, "Halvard's Assay Anvil", 3.5, 4.0, 999.0, 999.0, 0.0, BiomeId.IRONCRAG, true, "interior_ironcrag_assay_shack"),
        WorldNode("bench_minor_iron_assay", NodeKind.CRAFTING_BENCH, "Ore Scale & Rivet Bench", 9.5, 4.0, 999.0, 999.0, 0.0, BiomeId.IRONCRAG, true, "interior_ironcrag_assay_shack"),
        WorldNode("book_minor_iron_assay", NodeKind.BOOKSHELF, "Halvard's Crag Assay Ledger", 3.0, 7.5, 999.0, 999.0, 0.0, BiomeId.IRONCRAG, true, "interior_ironcrag_assay_shack", loreBookId = "book_minor_ironcrag_assay"),
        WorldNode("bed_minor_iron_assay", NodeKind.REST_BED, "Assayer's Field Bunk", 9.5, 7.5, 999.0, 999.0, 0.0, BiomeId.IRONCRAG, true, "interior_ironcrag_assay_shack"),
        WorldNode("supply_minor_iron_assay", NodeKind.SUPPLY_CHEST, "Crag Sample Crate", 6.0, 2.5, 1.0, 1.0, 0.0, BiomeId.IRONCRAG, true, "interior_ironcrag_assay_shack"),

        // Golem-Shattered Quarry Ruin (interior_ironcrag_quarry_ruin)
        WorldNode("lectern_minor_iron_quarry", NodeKind.LORE_LECTERN, "Quarrymaster's Lockdown Order", 3.5, 3.5, 999.0, 999.0, 0.0, BiomeId.IRONCRAG, true, "interior_ironcrag_quarry_ruin", loreBookId = "book_minor_ironcrag_quarry"),
        WorldNode("ore_minor_iron_quarry_m", NodeKind.ORE_MITHRIL, "Exposed Quarry Mithril", 3.5, 7.5, 70.0, 70.0, 0.0, BiomeId.IRONCRAG, true, "interior_ironcrag_quarry_ruin"),
        WorldNode("cracked_minor_iron_quarry", NodeKind.CRACKED_WALL, "Fractured Quarry Shale", 11.0, 6.0, 24.0, 24.0, 0.0, BiomeId.IRONCRAG, true, "interior_ironcrag_quarry_ruin"),
        WorldNode("chest_minor_iron_quarry", NodeKind.TREASURE_CHEST, "Quarrymaster's Strongbox", 13.0, 6.0, 1.0, 1.0, 0.0, BiomeId.IRONCRAG, true, "interior_ironcrag_quarry_ruin", lockDifficulty = 2),
        WorldNode("ore_minor_iron_quarry_i", NodeKind.ORE_IRON, "Sealed Assay Vein", 13.0, 8.0, 45.0, 45.0, 0.0, BiomeId.IRONCRAG, true, "interior_ironcrag_quarry_ruin"),
    )
    z.addDungeonInteractiveSuite(
        DungeonSuiteConfig(
            interiorId = "interior_ironcrag_mine",
            biome = BiomeId.IRONCRAG,
            bossId = "boss_ironcrag_mine",
            bossChestId = "chest_iron_mine_boss",
            bossChestName = "Collapsed Shaft Relic Treasury",
            relicLootId = "relic_ironcrag_warhammer",
            sanctumLoreBookId = "book_sanctum_mithrilmine_tablet",
            sanctumLoreTitle = "Tablet of the Highland Forge-Vow",
            secretOnEast = true,
            westTrapKind = NodeKind.TRAP_SPIKE,
            eastTrapKind = NodeKind.TRAP_SPIKE,
            trapDamage = 18.0,
            secretOreKind = NodeKind.ORE_MITHRIL,
            secretOreName = "Foreman's Rich Mithril Seam",
            sanctumResourceKind = NodeKind.ORE_MITHRIL,
            sanctumResourceName = "Pure Accord Mithril Cluster",
        ),
    )
    for (sy in 302..318) for (sx in 52..68) z.markOcc(sx, sy)
    for (sy in 64..72) for (sx in 104..112) z.markOcc(sx, sy)
    for (sy in 192..200) for (sx in 332..340) z.markOcc(sx, sy)
    for ((mx, my) in listOf(78 to 240, 310 to 94)) {
        for (sy in (my - 3)..(my + 4)) for (sx in (mx - 3)..(mx + 3)) z.markOcc(sx, sy)
        for (sy in (my + 1)..(my + 3)) for (sx in (mx - 1)..(mx + 1)) {
            if (tiles[sy][sx] == TileType.STONE) tiles[sy][sx] = TileType.DIRT
            z.markRoadTile(sx, sy)
        }
    }

    z.addPortal(ZonePortal("portal_iron_val", BiomeId.IRONCRAG, BiomeId.VALENFORD, "Town of Valenford", 9, 190, 365.0, 190.0, PortalDirection.W))
    z.addPortal(ZonePortal("portal_iron_woods", BiomeId.IRONCRAG, BiomeId.WOODS, "Whispering Woods", 9, 96, 365.0, 190.0, PortalDirection.W))
    z.addPortal(ZonePortal("portal_iron_caldera", BiomeId.IRONCRAG, BiomeId.CALDERA, "Ashen Caldera", 190, 9, 190.0, 365.0, PortalDirection.N))
    z.addPortal(ZonePortal("portal_iron_ruins", BiomeId.IRONCRAG, BiomeId.RUINS, "Haunted Ruins", 190, 371, 190.0, 15.0, PortalDirection.S))

    z.nodes += listOf(
        WorldNode("waystone_ironcrag", NodeKind.WAYSTONE, "Ironcrag Crossroads Waystone", 186.0, 186.0, 999.0, 999.0, 0.0, BiomeId.IRONCRAG, true),
        WorldNode("waystone_east_ridge", NodeKind.WAYSTONE, "Eastern Ridge Waystone", 334.0, 186.0, 999.0, 999.0, 0.0, BiomeId.IRONCRAG, true),
        WorldNode("lantern_ironcrag_ws", NodeKind.LANTERN, "Iron Brazier", 194.0, 186.0, 999.0, 999.0, 0.0, BiomeId.IRONCRAG, true),
        WorldNode("node_anvil_ironcrag", NodeKind.ANVIL_FORGE, "Highland Camp Anvil", 196.0, 184.0, 999.0, 999.0, 0.0, BiomeId.IRONCRAG, true),
    )
    z.markOcc(186, 186); z.markOcc(334, 186); z.markOcc(194, 186); z.markOcc(196, 184)

    listOf(
        Triple("chest_stockade", "Bandit Spoils Chest", 291 to 134),
        Triple("chest_iron_east", "Prospector Vault", 348 to 224),
        Triple("chest_iron_south", "Highland Miner Coffer", 86 to 304),
    ).forEach { (id, name, pos) ->
        z.nodes += WorldNode(id, NodeKind.TREASURE_CHEST, name, pos.first.toDouble(), pos.second.toDouble(), 1.0, 1.0, 0.0, BiomeId.IRONCRAG, true)
        z.markOcc(pos.first, pos.second)
    }

    z.npcs += listOf(
        NPC("npc_vane", "Chief Vane", role = NpcRole.BANDIT_CHIEF, x = 285.0, y = 136.0, facing = Direction.W, shirtColor = "#692222", hairColor = "#2b1e16", skinColor = "#c68c63", questId = "fractured_anvil", zoneId = BiomeId.IRONCRAG),
        NPC("npc_healer_ironcrag", "Wandering Healer Dain", role = NpcRole.HEALER, x = 168.0, y = 214.0, homeX = 168.0, homeY = 214.0, patrolRadius = 6.0, facing = Direction.N, shirtColor = "#cbd5e1", hairColor = "#5c5552", skinColor = "#dfb08c", zoneId = BiomeId.IRONCRAG),
        NPC("npc_durn_ironcrag", "Prospector Durn", role = NpcRole.MERCHANT, x = 194.0, y = 183.0, homeX = 194.0, homeY = 183.0, patrolRadius = 1.4, facing = Direction.S, shirtColor = "#7c4d2b", hairColor = "#9ca3af", skinColor = "#c98e68", opensMarket = MarketKind.SMITH_SUPPLY, zoneId = BiomeId.IRONCRAG, nightInteriorId = "interior_ironcrag_tower", nightX = 5.0, nightY = 8.8),
        NPC("npc_orla_ironcrag", "Quartermaster Orla", role = NpcRole.BLACKSMITH, x = 8.5, y = 6.5, homeX = 8.5, homeY = 6.5, patrolRadius = 1.2, facing = Direction.S, shirtColor = "#7f1d1d", hairColor = "#3b271c", skinColor = "#d9a27e", opensMarket = MarketKind.SMITH_SUPPLY, opensForge = true, interiorId = "interior_ironcrag_tower", zoneId = BiomeId.IRONCRAG),
        NPC("npc_halvard_assayer", "Retired Assayer Halvard", role = NpcRole.BLACKSMITH, x = 6.5, y = 4.5, homeX = 6.5, homeY = 4.5, patrolRadius = 1.1, facing = Direction.S, shirtColor = "#44403c", hairColor = "#9ca3af", skinColor = "#dfb08c", questId = "assay_ore_samples", opensForge = true, interiorId = "interior_ironcrag_assay_shack", zoneId = BiomeId.IRONCRAG),
    )
    z.markOcc(285, 136); z.markOcc(194, 183)

    z.landmarks += listOf(
        Landmark("lm_iron_crossroads", "Ironcrag Crossroads", 190, 190, 15, BiomeId.IRONCRAG),
        Landmark("lm_stockade", "Ironcrag Bandit Stockade", 285, 136, 16, BiomeId.IRONCRAG),
        Landmark("lm_east_ridge", "Eastern Watchtower", 336, 194, 15, BiomeId.IRONCRAG),
        Landmark("lm_mithril_mine", "Collapsed Mithril Mineshaft", 108, 66, 14, BiomeId.IRONCRAG),
        Landmark("lm_secret_iron_vault", "Hidden Smuggler Vault", 60, 310, 9, BiomeId.IRONCRAG, isSecret = true, interiorId = "interior_ironcrag_secret"),
    )

    z.populateIroncragOutpostDecor()

    var count = 1
    for (i in 0 until 5500) {
        val x = floor(rng.next() * (MAP_SIZE - 10)).toInt() + 5
        val y = floor(rng.next() * (MAP_SIZE - 10)).toInt() + 5
        if (x in 273..297 && y in 126..146) continue
        if (!z.isClear(x, y)) continue
        val r = rng.next()
        when {
            r < 0.18 -> z.nodes += WorldNode("node_ir_${count++}", NodeKind.ORE_COPPER, "Copper Vein", x.toDouble(), y.toDouble(), 34.0, 34.0, 0.0, BiomeId.IRONCRAG, true)
            r < 0.46 -> z.nodes += WorldNode("node_ir_${count++}", NodeKind.ORE_IRON, "Iron Vein", x.toDouble(), y.toDouble(), 52.0, 52.0, 0.0, BiomeId.IRONCRAG, true)
            r < 0.60 -> z.nodes += WorldNode("node_ir_${count++}", NodeKind.ORE_SILVER_CRYSTAL, "Silver-Crystal Seam", x.toDouble(), y.toDouble(), 68.0, 68.0, 0.0, BiomeId.IRONCRAG, true)
            r < 0.76 -> z.nodes += WorldNode("node_ir_${count++}", NodeKind.ORE_MITHRIL, "Mithril Vein", x.toDouble(), y.toDouble(), 78.0, 78.0, 0.0, BiomeId.IRONCRAG, true)
            r < 0.86 -> z.nodes += WorldNode("node_ir_${count++}", NodeKind.TREE_IRONBARK, "Ironbark Pine", x.toDouble(), y.toDouble(), 76.0, 76.0, 0.0, BiomeId.IRONCRAG, true)
            r < 0.92 -> z.nodes += WorldNode("node_ir_${count++}", NodeKind.FLORA_SILVERLEAF, "Highland Silverleaf", x.toDouble(), y.toDouble(), 32.0, 32.0, 0.0, BiomeId.IRONCRAG, false)
            else -> z.nodes += WorldNode("node_ir_${count++}", NodeKind.FLORA_FROSTBLOOM, "Frostbloom Flora", x.toDouble(), y.toDouble(), 40.0, 40.0, 0.0, BiomeId.IRONCRAG, false)
        }
        z.markOcc(x, y)
    }

    val banditCoords = listOf(
        68 to 174, 96 to 212, 124 to 146, 148 to 224, 224 to 162, 248 to 218,
        276 to 132, 292 to 138, 282 to 142, 262 to 112, 318 to 152, 336 to 212,
        348 to 178, 134 to 68, 248 to 62, 86 to 286, 234 to 294, 312 to 298,
    )
    banditCoords.forEachIndexed { idx, (ax, ay) ->
        val isMelee = idx % 2 == 0
        z.spawnEnemy(
            if (isMelee) EnemyKind.BANDIT else EnemyKind.BANDIT_ARCHER,
            if (isMelee) "Ironcrag Raider" else "Ironcrag Crossbowman",
            ax.toDouble(), ay.toDouble(),
            if (isMelee) 78.0 else 62.0,
            if (isMelee) 13.0 else 11.0,
            if (isMelee) 2.3 else 2.1,
            if (isMelee) listOf("iron_ore", "coal", "dwarven_coal", "bandage", "trail_rations")
            else listOf("cured_hide", "copper_ingot", "dwarven_coal", "spring_waterskin"),
            if (isMelee) 16 to 34 else 14 to 29,
        )
        if (idx % 3 == 0) {
            z.spawnEnemy(
                EnemyKind.BANDIT_ARCHER, "Ironcrag Crossbowman", (ax + 3).toDouble(), (ay + 3).toDouble(),
                62.0, 11.0, 2.1, listOf("cured_hide", "copper_ingot", "dwarven_coal", "trail_rations"), 14 to 29,
            )
        }
    }
    listOf(218 to 48, 324 to 68, 142 to 42).forEach { (gx, gy) ->
        z.spawnEnemy(EnemyKind.GOLEM, "Ironcrag Stone Golem", gx.toDouble(), gy.toDouble(), 135.0, 19.0, 1.5, listOf("iron_ingot", "mithril_ore", "coal"), 24 to 48)
    }

    listOf(42 to 182, 64 to 206, 82 to 148, 134 to 184).forEach { (hx, hy) ->
        z.spawnEnemy(EnemyKind.HARE, "Crag Hare", hx.toDouble(), hy.toDouble(), 28.0, 0.0, 2.2, listOf("cured_hide", "wild_berries"), 1 to 3, disposition = CreatureDisposition.FRIENDLY, wanderRadius = 5.0)
    }
    listOf(108 to 118, 164 to 142, 206 to 224, 268 to 246, 308 to 198, 178 to 294, 294 to 78).forEach { (rx, ry) ->
        z.spawnEnemy(EnemyKind.RAM, "Highland Crag Ram", rx.toDouble(), ry.toDouble(), 76.0, 13.0, 2.45, listOf("cured_hide", "roasted_venison", "iron_ore"), 8 to 18, disposition = CreatureDisposition.NEUTRAL, wanderRadius = 5.5)
    }
    listOf(56 to 242, 136 to 268, 218 to 298, 332 to 264).forEach { (bx, by) ->
        z.spawnEnemy(EnemyKind.BOAR, "Briarback Boar", bx.toDouble(), by.toDouble(), 72.0, 13.0, 2.4, listOf("roasted_venison", "cured_hide"), 8 to 16, disposition = CreatureDisposition.NEUTRAL, wanderRadius = 5.0)
    }
    listOf(162 to 68, 238 to 72, 322 to 112, 212 to 128, 116 to 312).forEach { (fx, fy) ->
        z.spawnEnemy(EnemyKind.CRYSTAL_FOX, "Prism-Tail Vulpine", fx.toDouble(), fy.toDouble(), 84.0, 14.0, 2.65, listOf("mithril_ore", "arcane_herb", "mana_potion"), 14 to 28, disposition = CreatureDisposition.NEUTRAL, wanderRadius = 5.5)
    }
    listOf(78 to 96, 246 to 176, 312 to 248).forEach { (px, py) ->
        z.spawnEnemy(EnemyKind.PEREGRINE_FALCON, "Crag Peregrine", px.toDouble(), py.toDouble(), 42.0, 8.0, 2.65, listOf("cured_hide", "roasted_venison"), 5 to 11, disposition = CreatureDisposition.NEUTRAL, wanderRadius = 6.5)
    }
    listOf(112 to 238, 264 to 272, 144 to 108).forEach { (bx, by) ->
        z.spawnEnemy(EnemyKind.IRONBACK_BEAR, "Ironback Grizzly", bx.toDouble(), by.toDouble(), 96.0, 16.0, 2.25, listOf("roasted_venison", "cured_hide", "taming_treat"), 14 to 26, disposition = CreatureDisposition.NEUTRAL, wanderRadius = 5.0)
    }
    listOf(188 to 68, 294 to 92, 92 to 276, 234 to 318).forEach { (gx, gy) ->
        z.spawnEnemy(EnemyKind.STORMCREST_GRIFFIN, "Stormcrest Griffin", gx.toDouble(), gy.toDouble(), 138.0, 19.0, 2.65, listOf("cured_hide", "silken_snare", "mithril_ore"), 26 to 48, disposition = CreatureDisposition.HOSTILE, wanderRadius = 6.0)
    }
    listOf(336 to 84, 152 to 54, 276 to 308).forEach { (mx, my) ->
        z.spawnEnemy(EnemyKind.FROSTMANE_MANTICORE, "Frostmane Manticore", mx.toDouble(), my.toDouble(), 152.0, 21.0, 2.5, listOf("mithril_ore", "silken_snare", "ember_lure"), 30 to 56, disposition = CreatureDisposition.HOSTILE, wanderRadius = 5.5)
    }

    z.spawnEnemy(EnemyKind.BANDIT, "Shaft Looter", 6.0, 22.0, 82.0, 13.0, 2.3, listOf("iron_ore", "coal", "healing_potion"), 16 to 32, interiorId = "interior_ironcrag_mine", wanderRadius = 2.0)
    z.spawnEnemy(EnemyKind.BANDIT_ARCHER, "Shaft Crossbowman", 18.0, 22.0, 66.0, 12.0, 2.1, listOf("copper_ingot", "trail_rations", "treasure_map"), 16 to 30, interiorId = "interior_ironcrag_mine", wanderRadius = 2.0)
    z.spawnEnemy(EnemyKind.GOLEM, "Deep-Vein Stone Golem", 12.0, 19.0, 140.0, 18.0, 1.5, listOf("iron_ingot", "mithril_ore", "coal"), 24 to 48, interiorId = "interior_ironcrag_mine", wanderRadius = 2.2)
    z.spawnEnemy(EnemyKind.GOLEM, "Mithril Core Colossus", 12.0, 10.0, 215.0, 22.0, 1.65, listOf("mithril_ingot", "mithril_ore", "treasure_map", "coal"), 55 to 95, isBoss = true, interiorId = "interior_ironcrag_mine", wanderRadius = 2.2, customId = "boss_ironcrag_mine")
    z.spawnEnemy(EnemyKind.CRYSTAL_FOX, "Vault Prism-Vulpine", 7.0, 7.0, 80.0, 13.0, 2.5, listOf("mithril_ore", "mana_potion"), 14 to 26, disposition = CreatureDisposition.NEUTRAL, interiorId = "interior_ironcrag_secret", wanderRadius = 2.4)

    z.spawnEnemy(
        EnemyKind.GOLEM, "Grimjaw the Mithril-Breaker", 168.0, 46.0, 240.0, 23.0, 1.6,
        listOf("mithril_ingot", "ironcrag_miner_stout", "blank_runestone", "treasure_map"), 58 to 96,
        wanderRadius = 4.0, isElite = true, eliteId = "elite_grimjaw_golem", eliteTitle = "Runed Colossus of Ironcrag",
    )
    z.spawnEnemy(
        EnemyKind.GOLEM, "Runed Quarry Warden", 7.0, 5.5, 195.0, 21.0, 1.55,
        listOf("mithril_ore", "iron_ingot", "dwarven_coal", "treasure_map"), 40 to 72,
        interiorId = "interior_ironcrag_quarry_ruin", wanderRadius = 1.8, isElite = true,
        eliteId = "elite_ironcrag_quarry_warden", eliteTitle = "Awakened Quarry Automaton",
    )

    z.populateZoneInteriors(BiomeId.IRONCRAG)
    return z.build()
}
