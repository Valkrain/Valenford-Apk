package com.example.game.world

import com.example.game.model.BiomeId
import com.example.game.model.BuildingPortal
import com.example.game.model.NodeKind
import com.example.game.model.TileType
import kotlin.math.abs

internal fun ZoneBuilder.populateZoneInteriors(biome: BiomeId) {
    if (biome == BiomeId.VALENFORD) {
        populateValenfordInteriors()
    } else {
        populateOutpostTowerInteriors()
    }
    populateMinorSiteInteriors(biome)
    populateDungeonAndSecretInteriors(biome)
}

private fun ZoneBuilder.decorateShackInterior(
    b: BuildingPortal,
    theme: String,
    rugTile: TileType = TileType.CARPET,
    floorPatch: TileType? = null,
) {
    if (floorPatch != null) paintTileRect(b, 2, 2, 5, 5, floorPatch)
    paintTileRect(b, 5, 5, 7, 10, rugTile)
    addEntrySconces(b)
    placeInteriorProp(b, "rug_c", NodeKind.DECOR_RUG, "Woven Cabin Rug", 6.0, 7.6)
    placeInteriorProp(b, "sconce_n", NodeKind.DECOR_SCONCE, "Wall Sconce", 7.8, 1.8)
    when (theme) {
        "shepherd" -> {
            placeInteriorProp(b, "table_se", NodeKind.DECOR_TABLE, "Shepherd's Meal Table", 8.5, 9.8)
            placeInteriorProp(b, "crates_nw", NodeKind.DECOR_CRATES, "Wool & Hay Bales", 1.8, 2.0)
            placeInteriorProp(b, "crates_sw", NodeKind.DECOR_CRATES, "Milk Churn & Crates", 1.8, 10.4)
            placeInteriorProp(b, "pillar_e", NodeKind.DECOR_PILLAR, "Timber Cabin Post", 10.6, 5.6)
        }
        "watch_leanto" -> {
            placeInteriorProp(b, "rack_n", NodeKind.DECOR_RACK_WEAPONS, "Patrol Spear Rack", 7.8, 2.0)
            placeInteriorProp(b, "armor_e", NodeKind.DECOR_ARMOR_STAND, "Warden Brigandine Stand", 10.6, 5.8)
            placeInteriorProp(b, "table_sw", NodeKind.DECOR_TABLE, "Road Patrol Map Table", 2.0, 10.0)
            placeInteriorProp(b, "crates_nw", NodeKind.DECOR_CRATES, "Lantern Oil Crates", 1.8, 1.8)
        }
        "woodsman" -> {
            placeInteriorProp(b, "pillar_nw", NodeKind.DECOR_PILLAR, "Seasoned Oak Post", 1.8, 1.8)
            placeInteriorProp(b, "pillar_se", NodeKind.DECOR_PILLAR, "Seasoned Oak Post", 10.6, 10.4)
            placeInteriorProp(b, "rack_e", NodeKind.DECOR_RACK_WEAPONS, "Seasoned Yew Bows", 10.6, 5.6)
            placeInteriorProp(b, "table_sw", NodeKind.DECOR_TABLE, "Woodsman Table", 2.2, 10.2)
            placeInteriorProp(b, "crates_n", NodeKind.DECOR_CRATES, "Stacked Firewood Crates", 7.8, 2.0)
        }
        "trapper" -> {
            // 15x13 with hidden alcove on east (x=11 cracked wall, x=12..13 alcove)
            paintTileRect(b, 2, 2, 9, 5, TileType.WOOD_FLOOR)
            placeInteriorProp(b, "rack_nw", NodeKind.DECOR_RACK_WEAPONS, "Trapper Hunting Bows", 1.8, 1.8)
            placeInteriorProp(b, "table_sw", NodeKind.DECOR_TABLE, "Pelt & Snare Table", 2.0, 10.0)
            placeInteriorProp(b, "crates_nw", NodeKind.DECOR_CRATES, "Pelt & Rope Crates", 5.8, 1.8)
            placeInteriorProp(b, "crates_alc", NodeKind.DECOR_CRATES, "Smuggled Peltry Box", 13.0, 4.5)
        }
        "assay" -> {
            placeInteriorProp(b, "crystal_n", NodeKind.DECOR_CRYSTAL, "Assay Mithril Sample", 7.8, 1.8)
            placeInteriorProp(b, "crates_nw", NodeKind.DECOR_CRATES, "Ore Sample Crates", 1.8, 1.8)
            placeInteriorProp(b, "crates_sw", NodeKind.DECOR_CRATES, "Highland Coal Sacks", 1.8, 10.4)
            placeInteriorProp(b, "table_e", NodeKind.DECOR_TABLE, "Scale & Assay Desk", 10.2, 5.6)
        }
        "fisher" -> {
            placeInteriorProp(b, "crates_nw", NodeKind.DECOR_CRATES, "Brine & Bait Crates", 1.8, 1.8)
            placeInteriorProp(b, "crates_e", NodeKind.DECOR_CRATES, "Salted Catch Barrels", 10.6, 5.6)
            placeInteriorProp(b, "table_sw", NodeKind.DECOR_TABLE, "Net-Mending Table", 2.0, 10.2)
            placeInteriorProp(b, "book_se", NodeKind.DECOR_BOOKCASE, "Coastal Chart Shelf", 10.4, 10.2)
        }
        "caldera_scout" -> {
            placeInteriorProp(b, "cauldron_n", NodeKind.DECOR_CAULDRON, "Ash-Filter Cauldron", 7.8, 1.8)
            placeInteriorProp(b, "crystal_nw", NodeKind.DECOR_CRYSTAL, "Warm Basalt Crystal", 1.8, 1.8)
            placeInteriorProp(b, "rack_e", NodeKind.DECOR_RACK_WEAPONS, "Scout Spear Rack", 10.6, 5.6)
            placeInteriorProp(b, "crates_sw", NodeKind.DECOR_CRATES, "Basalt Ration Crates", 1.8, 10.4)
        }
        "ruins_watch" -> {
            placeInteriorProp(b, "rack_nw", NodeKind.DECOR_RACK_WEAPONS, "Silvered Blade Rack", 1.8, 1.8)
            placeInteriorProp(b, "armor_e", NodeKind.DECOR_ARMOR_STAND, "Warden Chainmail Stand", 10.6, 5.6)
            placeInteriorProp(b, "candel_n", NodeKind.DECOR_CANDELABRA, "Watch-Post Candelabra", 7.8, 1.8)
            placeInteriorProp(b, "crates_sw", NodeKind.DECOR_CRATES, "Silver-Salt Crates", 1.8, 10.4)
        }
    }
}

internal fun ZoneBuilder.populateMinorSiteInteriors(biome: BiomeId) {
    when (biome) {
        BiomeId.VALENFORD -> {
            findInteriorBuilding("interior_val_mill_ruin")?.let { b ->
                paintTileBorder(b, TileType.MOSS_STONE, 1, 1, 10, 11)
                paintTileRect(b, 5, 3, 8, 9, TileType.COBBLE)
                addEntrySconces(b)
                placeInteriorProp(b, "crates_nw", NodeKind.DECOR_CRATES, "Rotted Flour Sacks", 1.8, 2.0)
                placeInteriorProp(b, "table_sw", NodeKind.DECOR_TABLE, "Miller's Broken Table", 2.0, 9.8)
                placeInteriorProp(b, "rubble_ne", NodeKind.DECOR_RUBBLE, "Fallen Millstone Rubble", 9.6, 1.8)
                placeInteriorProp(b, "rubble_se", NodeKind.DECOR_RUBBLE, "Collapsed Beam Rubble", 9.6, 10.2)
                placeInteriorProp(b, "rubble_alc", NodeKind.DECOR_RUBBLE, "Cellar Mortar Rubble", 12.6, 4.5)
                placeInteriorProp(b, "sconce_n", NodeKind.DECOR_SCONCE, "Rusty Wall Sconce", 6.2, 1.8)
            }
            findInteriorBuilding("interior_val_shepherd_shack")?.let { decorateShackInterior(it, "shepherd") }
            findInteriorBuilding("interior_val_watch_leanto")?.let { decorateShackInterior(it, "watch_leanto", floorPatch = TileType.COBBLE) }
        }

        BiomeId.WOODS -> {
            findInteriorBuilding("interior_woods_hermit_hut")?.let { decorateShackInterior(it, "woodsman") }
            findInteriorBuilding("interior_woods_trapper_shack")?.let { decorateShackInterior(it, "trapper", floorPatch = TileType.MOSS_STONE) }
            findInteriorBuilding("interior_woods_shrine_ruin")?.let { b ->
                paintTileBorder(b, TileType.MOSS_STONE)
                paintTileRect(b, 4, 2, 8, 5, TileType.MOSAIC_FLOOR)
                addEntrySconces(b)
                placeInteriorProp(b, "crystal_nw", NodeKind.DECOR_CRYSTAL, "Sylvan Emerald Cluster", 1.8, 2.0)
                placeInteriorProp(b, "crystal_ne", NodeKind.DECOR_CRYSTAL, "Sylvan Emerald Cluster", 10.6, 2.0)
                placeInteriorProp(b, "rubble_sw", NodeKind.DECOR_RUBBLE, "Mossy Altar Rubble", 1.8, 10.2)
                placeInteriorProp(b, "rubble_se", NodeKind.DECOR_RUBBLE, "Carved Stone Rubble", 10.6, 10.2)
                placeInteriorProp(b, "candel_n", NodeKind.DECOR_CANDELABRA, "Tarnished Grove Candelabra", 3.8, 1.8)
            }
        }

        BiomeId.IRONCRAG -> {
            findInteriorBuilding("interior_ironcrag_assay_shack")?.let { decorateShackInterior(it, "assay", floorPatch = TileType.STONE) }
            findInteriorBuilding("interior_ironcrag_quarry_ruin")?.let { b ->
                paintTileBorder(b, TileType.STONE, 1, 1, 10, 11)
                paintTileRect(b, 5, 3, 8, 9, TileType.CHECKER_FLOOR)
                addEntrySconces(b)
                placeInteriorProp(b, "rubble_nw", NodeKind.DECOR_RUBBLE, "Shattered Quarry Slab", 1.8, 2.0)
                placeInteriorProp(b, "rubble_sw", NodeKind.DECOR_RUBBLE, "Golem-Crushed Masonry", 1.8, 10.2)
                placeInteriorProp(b, "crystal_ne", NodeKind.DECOR_CRYSTAL, "Raw Quarry Crystal", 9.6, 1.8)
                placeInteriorProp(b, "crates_se", NodeKind.DECOR_CRATES, "Iron Mining Crates", 9.6, 10.2)
                placeInteriorProp(b, "armor_w", NodeKind.DECOR_ARMOR_STAND, "Clan Guard Armor", 1.8, 7.2)
                placeInteriorProp(b, "sconce_n", NodeKind.DECOR_SCONCE, "Quarry Sconce", 6.2, 1.8)
            }
        }

        BiomeId.COAST -> {
            findInteriorBuilding("interior_coast_fisher_hut")?.let { decorateShackInterior(it, "fisher") }
            findInteriorBuilding("interior_coast_chapel_ruin")?.let { b ->
                paintTileBorder(b, TileType.MOSS_STONE, 1, 1, 10, 11)
                paintTileRect(b, 4, 2, 8, 9, TileType.MOSAIC_FLOOR)
                paintTileRect(b, 6, 4, 8, 11, TileType.CARPET)
                addEntrySconces(b)
                placeInteriorProp(b, "candel_nw", NodeKind.DECOR_CANDELABRA, "Tideward Candelabra", 3.6, 1.8)
                placeInteriorProp(b, "candel_ne", NodeKind.DECOR_CANDELABRA, "Tideward Candelabra", 8.6, 1.8)
                placeInteriorProp(b, "pew_se", NodeKind.DECOR_PEW, "Salt-Worn Chapel Pew", 9.0, 9.6)
                placeInteriorProp(b, "rubble_sw", NodeKind.DECOR_RUBBLE, "Fallen Arch Rubble", 1.8, 10.2)
                placeInteriorProp(b, "crystal_nw", NodeKind.DECOR_CRYSTAL, "Brine Prism Crystal", 1.8, 1.8)
                placeInteriorProp(b, "crates_alc", NodeKind.DECOR_CRATES, "Smuggler Contraband Casks", 13.0, 8.0)
                placeInteriorProp(b, "rug_c", NodeKind.DECOR_RUG, "Tideward Chapel Rug", 7.0, 6.2)
            }
        }

        BiomeId.CALDERA -> {
            findInteriorBuilding("interior_caldera_scout_hut")?.let { decorateShackInterior(it, "caldera_scout", floorPatch = TileType.STONE) }
            findInteriorBuilding("interior_caldera_crucible_ruin")?.let { b ->
                paintTileBorder(b, TileType.FORGE_FLOOR, 1, 1, 10, 11)
                paintTileRect(b, 4, 2, 8, 9, TileType.CHECKER_FLOOR)
                addEntrySconces(b)
                placeInteriorProp(b, "cauldron_ne", NodeKind.DECOR_CAULDRON, "Dwarven Crucible Pot", 9.6, 1.8)
                placeInteriorProp(b, "crystal_alc", NodeKind.DECOR_CRYSTAL, "Ember Shard Cluster", 13.0, 4.5)
                placeInteriorProp(b, "rack_w", NodeKind.DECOR_RACK_WEAPONS, "Dwarven Hammer Rack", 1.8, 1.8)
                placeInteriorProp(b, "rubble_sw", NodeKind.DECOR_RUBBLE, "Scorched Basalt Rubble", 1.8, 10.2)
                placeInteriorProp(b, "rubble_se", NodeKind.DECOR_RUBBLE, "Cracked Crucible Stone", 9.6, 10.2)
                placeInteriorProp(b, "crates_n", NodeKind.DECOR_CRATES, "Cinder Coal Crates", 8.0, 1.8)
                placeInteriorProp(b, "sconce_n", NodeKind.DECOR_SCONCE, "Crucible Sconce", 6.2, 1.8)
            }
        }

        BiomeId.RUINS -> {
            findInteriorBuilding("interior_ruins_watch_shack")?.let { decorateShackInterior(it, "ruins_watch", floorPatch = TileType.CHECKER_FLOOR) }
            findInteriorBuilding("interior_ruins_bell_chapel")?.let { b ->
                paintTileBorder(b, TileType.RUINS_FLOOR, 1, 1, 10, 11)
                paintTileRect(b, 4, 2, 8, 9, TileType.MOSAIC_FLOOR)
                paintTileRect(b, 6, 4, 8, 11, TileType.CARPET)
                addEntrySconces(b)
                placeInteriorProp(b, "candel_nw", NodeKind.DECOR_CANDELABRA, "Belfry Candelabra", 3.6, 1.8)
                placeInteriorProp(b, "candel_ne", NodeKind.DECOR_CANDELABRA, "Belfry Candelabra", 8.6, 1.8)
                placeInteriorProp(b, "crystal_nw", NodeKind.DECOR_CRYSTAL, "Soul-Amethyst Cluster", 1.8, 1.8)
                placeInteriorProp(b, "pew_se", NodeKind.DECOR_PEW, "Shattered Oak Pew", 9.0, 9.8)
                placeInteriorProp(b, "bones_sw", NodeKind.DECOR_BONES, "Fallen Vigil Bones", 1.8, 10.2)
                placeInteriorProp(b, "rubble_ne", NodeKind.DECOR_RUBBLE, "Bell-Tower Rubble", 9.6, 1.8)
                placeInteriorProp(b, "rug_c", NodeKind.DECOR_RUG, "Bell-Keeper Tapestry Rug", 7.0, 7.6)
            }
            findInteriorBuilding("interior_ruins_arcanist_study")?.let { b ->
                paintTileBorder(b, TileType.CHECKER_FLOOR, 1, 1, 10, 11)
                paintTileRect(b, 4, 3, 8, 8, TileType.MOSAIC_FLOOR)
                addEntrySconces(b)
                placeInteriorProp(b, "book_n1", NodeKind.DECOR_BOOKCASE, "Scorched Grimoire Shelf", 6.0, 1.8)
                placeInteriorProp(b, "book_ne", NodeKind.DECOR_BOOKCASE, "Seal Research Shelf", 9.4, 1.8)
                placeInteriorProp(b, "cauldron_sw", NodeKind.DECOR_CAULDRON, "Alchemical Focus Pot", 1.8, 10.2)
                placeInteriorProp(b, "table_se", NodeKind.DECOR_TABLE, "Arcanist Study Desk", 9.0, 9.8)
                placeInteriorProp(b, "crystal_nw", NodeKind.DECOR_CRYSTAL, "Focus Amethyst Spire", 1.8, 1.8)
                placeInteriorProp(b, "candel_c", NodeKind.DECOR_CANDELABRA, "Study Candelabra", 4.8, 9.8)
                placeInteriorProp(b, "rubble_alc", NodeKind.DECOR_RUBBLE, "Fallen Masonry", 13.0, 8.0)
            }
        }
    }
}

internal fun ZoneBuilder.populateDungeonAndSecretInteriors(biome: BiomeId) {
    // Multi-chamber 25x29 dungeons
    val dungeonIds = listOf(
        "interior_woods_warren",
        "interior_ironcrag_mine",
        "interior_coast_cavern",
        "interior_caldera_sanctum",
        "interior_ruins_catacombs",
    )
    for (did in dungeonIds) {
        val b = findInteriorBuilding(did) ?: continue
        if (b.zoneId != biome) continue
        val isCrypt = did.contains("sanctum") || did.contains("catacombs")
        val isRuins = did.contains("catacombs")

        // Entry Vestibule (x=10..14, y=15..27) — keep x=11..13 center walkway clear!
        placeInteriorProp(b, "entry_sconce_l", NodeKind.DECOR_SCONCE, "Entry Sconce", 10.0, 26.2)
        placeInteriorProp(b, "entry_sconce_r", NodeKind.DECOR_SCONCE, "Entry Sconce", 14.0, 26.2)
        placeInteriorProp(b, "hall_sconce_l", NodeKind.DECOR_SCONCE, "Corridor Sconce", 10.0, 17.5)
        placeInteriorProp(b, "hall_sconce_r", NodeKind.DECOR_SCONCE, "Corridor Sconce", 14.0, 17.5)
        placeInteriorProp(b, "vest_prop_l", if (isCrypt) NodeKind.DECOR_PILLAR else NodeKind.DECOR_RUBBLE, if (isCrypt) "Crypt Pillar" else "Cavern Boulders", 10.0, 23.0)
        placeInteriorProp(b, "vest_prop_r", if (isCrypt) NodeKind.DECOR_CRATES else NodeKind.DECOR_CRYSTAL, if (isCrypt) "Old Tomb Crates" else "Glowing Cavern Crystal", 14.0, 23.0)
        if (isRuins) {
            placeInteriorProp(b, "vest_bones", NodeKind.DECOR_BONES, "Ancient Remains", 10.2, 15.6)
        }

        // West & East Puzzle Wings (safe outer corners away from lever (6,16), plate (18,16), traps (7,20),(6,18),(17,20),(18,18), archways y=20..21)
        placeInteriorProp(b, "west_corner_sconce", NodeKind.DECOR_SCONCE, "Wing Sconce", 4.0, 23.0)
        placeInteriorProp(b, "east_corner_sconce", NodeKind.DECOR_SCONCE, "Wing Sconce", 20.0, 23.0)
        placeInteriorProp(b, "west_wing_prop", if (isCrypt) NodeKind.DECOR_RUBBLE else NodeKind.DECOR_PILLAR, if (isCrypt) "Fallen Crypt Stone" else "Stalagmite Spire", 4.2, 15.2)
        placeInteriorProp(b, "east_wing_prop", if (isCrypt) NodeKind.DECOR_BONES else NodeKind.DECOR_CRYSTAL, if (isCrypt) "Ossuary Bones" else "Cavern Crystal Cluster", 19.8, 15.2)
        placeInteriorProp(b, "west_wing_floor", NodeKind.DECOR_RUBBLE, "Loose Pebbles", 4.2, 19.0)
        placeInteriorProp(b, "east_wing_floor", if (isCrypt) NodeKind.DECOR_RUBBLE else NodeKind.DECOR_BONES, "Shattered Remains", 19.8, 19.0)

        // Boss Arena Perimeter (x=5..19, y=7..13, leaving arena center 8..16 clear for boss fight)
        placeInteriorProp(b, "arena_nw", if (isCrypt) NodeKind.DECOR_CANDELABRA else NodeKind.DECOR_CRYSTAL, if (isCrypt) "Ritual Candelabra" else "Luminous Crystal", 5.2, 8.6)
        placeInteriorProp(b, "arena_ne", if (isCrypt) NodeKind.DECOR_CANDELABRA else NodeKind.DECOR_CRYSTAL, if (isCrypt) "Ritual Candelabra" else "Luminous Crystal", 18.8, 8.6)
        placeInteriorProp(b, "arena_sw", NodeKind.DECOR_RUBBLE, "Shattered Floor Stone", 5.2, 11.4)
        placeInteriorProp(b, "arena_se", if (isCrypt) NodeKind.DECOR_BONES else NodeKind.DECOR_RUBBLE, if (isCrypt) "Fallen Knight Bones" else "Cave Screes", 18.8, 11.4)

        // Inner Sanctum Vault (x=7..17, y=1..5)
        placeInteriorProp(b, "sanctum_candel_l", NodeKind.DECOR_CANDELABRA, "Sanctum Candelabra", 7.4, 2.0)
        placeInteriorProp(b, "sanctum_candel_r", NodeKind.DECOR_CANDELABRA, "Sanctum Candelabra", 16.6, 2.0)
        placeInteriorProp(b, "sanctum_crystal_l", NodeKind.DECOR_CRYSTAL, "Sanctum Relic Crystal", 7.4, 4.0)
        placeInteriorProp(b, "sanctum_crystal_r", NodeKind.DECOR_CRYSTAL, "Sanctum Relic Crystal", 16.6, 4.0)
        placeInteriorProp(b, "sanctum_rug", NodeKind.DECOR_RUG, "Sanctum Altar Carpet", 12.0, 4.0)
        if (isCrypt) {
            placeInteriorProp(b, "sanctum_book", NodeKind.DECOR_BOOKCASE, "Ancient Archive Reliquary", 10.0, 1.4)
            placeInteriorProp(b, "sanctum_armor", NodeKind.DECOR_ARMOR_STAND, "Ancient Guardian Effigy", 14.0, 1.4)
        }
    }

    // Secret Sanctums (15x15, pillars at (4,4),(10,4),(4,10),(10,10), water pools at (2..3,2) and (11..12,2))
    val secretIds = listOf(
        "interior_woods_secret",
        "interior_ironcrag_secret",
        "interior_coast_secret",
        "interior_caldera_secret",
        "interior_ruins_secret",
    )
    for (sid in secretIds) {
        val b = findInteriorBuilding(sid) ?: continue
        if (b.zoneId != biome) continue
        paintTileBorder(b, if (sid.contains("woods")) TileType.MOSS_STONE else TileType.CHECKER_FLOOR)
        paintTileRect(b, 5, 3, 9, 9, TileType.MOSAIC_FLOOR)
        paintTileRect(b, 6, 4, 8, 12, TileType.CARPET)
        addEntrySconces(b)
        placeInteriorProp(b, "rug_c", NodeKind.DECOR_RUG, "Sanctum Medallion Rug", 7.0, 5.2)
        placeInteriorProp(b, "candel_nw", NodeKind.DECOR_CANDELABRA, "Sanctum Candelabra", 5.2, 3.0)
        placeInteriorProp(b, "candel_ne", NodeKind.DECOR_CANDELABRA, "Sanctum Candelabra", 8.8, 3.0)
        placeInteriorProp(b, "crystal_w", NodeKind.DECOR_CRYSTAL, "Sanctum Resonant Crystal", 1.8, 5.2)
        placeInteriorProp(b, "crystal_e", NodeKind.DECOR_CRYSTAL, "Sanctum Resonant Crystal", 12.6, 5.2)

        when (sid) {
            "interior_woods_secret" -> {
                placeInteriorProp(b, "crystal_sw", NodeKind.DECOR_CRYSTAL, "Starlight Emerald Spire", 1.8, 10.6)
                placeInteriorProp(b, "crystal_se", NodeKind.DECOR_CRYSTAL, "Starlight Emerald Spire", 12.6, 10.6)
            }
            "interior_ironcrag_secret" -> {
                placeInteriorProp(b, "crates_sw", NodeKind.DECOR_CRATES, "Smuggler Mithril Crates", 1.8, 10.6)
                placeInteriorProp(b, "rack_se", NodeKind.DECOR_RACK_WEAPONS, "Contraband Blade Rack", 12.6, 10.6)
                placeInteriorProp(b, "armor_e", NodeKind.DECOR_ARMOR_STAND, "Gilded Smuggler Mail", 12.6, 8.2)
            }
            "interior_coast_secret" -> {
                placeInteriorProp(b, "crystal_sw", NodeKind.DECOR_CRYSTAL, "Tidecaller Sea Crystal", 1.8, 10.6)
                placeInteriorProp(b, "crates_se", NodeKind.DECOR_CRATES, "Pearl-Diver Salvage Crates", 12.6, 10.6)
            }
            "interior_caldera_secret" -> {
                placeInteriorProp(b, "cauldron_w", NodeKind.DECOR_CAULDRON, "Ember Offering Brazier", 1.8, 8.6)
                placeInteriorProp(b, "armor_e", NodeKind.DECOR_ARMOR_STAND, "Obsidian Champion Mail", 12.6, 8.6)
                placeInteriorProp(b, "rubble_se", NodeKind.DECOR_RUBBLE, "Volcanic Obsidian Shards", 12.4, 11.4)
            }
            "interior_ruins_secret" -> {
                placeInteriorProp(b, "bones_w", NodeKind.DECOR_BONES, "Ossuary Guardian Bones", 1.8, 8.8)
                placeInteriorProp(b, "book_e", NodeKind.DECOR_BOOKCASE, "Pale Crown Reliquary Shelf", 12.6, 8.8)
                placeInteriorProp(b, "bones_sw", NodeKind.DECOR_BONES, "Ancient Ossuary Remains", 1.8, 12.0)
            }
        }
    }
}
