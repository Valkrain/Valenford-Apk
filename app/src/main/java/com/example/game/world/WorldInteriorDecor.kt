package com.example.game.world

import com.example.game.data.isWalkableDecorativeNodeKind
import com.example.game.model.BuildingPortal
import com.example.game.model.NodeKind
import com.example.game.model.TileType
import com.example.game.model.WorldNode
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

internal fun ZoneBuilder.findInteriorBuilding(interiorId: String): BuildingPortal? =
    buildings.firstOrNull { it.interiorId == interiorId }

internal fun paintTileRect(
    bldg: BuildingPortal,
    x0: Int,
    y0: Int,
    x1: Int,
    y1: Int,
    tile: TileType,
) {
    val map = bldg.interiorMap
    val doorX = bldg.exitDoorX.roundToInt()
    val doorY = bldg.exitDoorY.roundToInt()
    for (y in y0..y1) {
        if (y !in 1 until (map.height - 1)) continue
        for (x in x0..x1) {
            if (x !in 1 until (map.width - 1)) continue
            if (x == doorX && y == doorY) continue
            val cur = map.tiles[y][x]
            if (cur == TileType.WALL || cur == TileType.WATER) continue
            map.tiles[y][x] = tile
        }
    }
}

internal fun paintTileBorder(
    bldg: BuildingPortal,
    tile: TileType,
    x0: Int = 1,
    y0: Int = 1,
    x1: Int = bldg.interiorMap.width - 2,
    y1: Int = bldg.interiorMap.height - 2,
) {
    val map = bldg.interiorMap
    val doorX = bldg.exitDoorX.roundToInt()
    val doorY = bldg.exitDoorY.roundToInt()
    for (y in y0..y1) {
        if (y !in 1 until (map.height - 1)) continue
        for (x in x0..x1) {
            if (x !in 1 until (map.width - 1)) continue
            if (x != x0 && x != x1 && y != y0 && y != y1) continue
            if (x == doorX && y == doorY) continue
            val cur = map.tiles[y][x]
            if (cur == TileType.WALL || cur == TileType.WATER) continue
            map.tiles[y][x] = tile
        }
    }
}

internal fun ZoneBuilder.placeInteriorProp(
    bldg: BuildingPortal,
    idSuffix: String,
    kind: NodeKind,
    name: String,
    x: Double,
    y: Double,
): Boolean {
    val map = bldg.interiorMap
    val tx = x.roundToInt()
    val ty = y.roundToInt()
    if (tx !in 1 until (map.width - 1) || ty !in 1 until (map.height - 1)) return false
    val tile = map.tiles[ty][tx]
    if (tile == TileType.WALL || tile == TileType.WATER) return false

    val isWalkable = isWalkableDecorativeNodeKind(kind)
    val doorClearDist = if (isWalkable) 1.3 else 2.0
    if (hypot(x - bldg.exitDoorX, y - bldg.exitDoorY) < doorClearDist) return false
    if (!isWalkable && hypot(x - bldg.spawnX, y - bldg.spawnY) < 1.7) return false

    val minNodeGap = if (isWalkable) 0.95 else 1.2
    val iid = bldg.interiorId
    for (n in nodes) {
        if (n.interiorId != iid) continue
        // Allow floor props to sit cleanly away from other props, and block solid props near interactive stations/nodes
        val sameWalkableFloor = isWalkable && isWalkableDecorativeNodeKind(n.kind)
        if (!sameWalkableFloor && abs(n.x - x) < minNodeGap && abs(n.y - y) < minNodeGap) return false
        if (sameWalkableFloor && abs(n.x - x) < 1.0 && abs(n.y - y) < 1.0) return false
    }
    if (!isWalkable) {
        for (npc in npcs) {
            if (npc.interiorId != iid) continue
            val nx = npc.homeX ?: npc.x
            val ny = npc.homeY ?: npc.y
            if (hypot(nx - x, ny - y) < 1.55) return false
        }
        for (en in enemies) {
            if (en.interiorId != iid) continue
            if (hypot(en.x - x, en.y - y) < 1.8) return false
        }
        // Keep central exit aisle clear inside 13x13 and 15x15 buildings
        if (!bldg.isDungeon && abs(x - bldg.exitDoorX) < 0.95 && y >= bldg.spawnY - 1.0) return false
    }

    nodes += WorldNode(
        id = "decor_int_${iid}_$idSuffix",
        kind = kind,
        name = name,
        x = x,
        y = y,
        hp = 999.0,
        maxHp = 999.0,
        biome = bldg.zoneId,
        blocksMovement = !isWalkable,
        interiorId = iid,
    )
    return true
}

internal fun ZoneBuilder.addEntrySconces(bldg: BuildingPortal, yWall: Double? = null) {
    val y = yWall ?: (bldg.interiorMap.height - 1.8)
    val dx = bldg.exitDoorX
    placeInteriorProp(bldg, "sconce_entry_l", NodeKind.DECOR_SCONCE, "Wall Sconce", dx - 2.4, y)
    placeInteriorProp(bldg, "sconce_entry_r", NodeKind.DECOR_SCONCE, "Wall Sconce", dx + 2.4, y)
}

internal fun ZoneBuilder.populateValenfordInteriors() {
    // 1. Valenford Guild Smithy (13x13)
    findInteriorBuilding("interior_smithy")?.let { b ->
        paintTileBorder(b, TileType.COBBLE)
        paintTileRect(b, 4, 2, 8, 3, TileType.CHECKER_FLOOR)
        paintTileRect(b, 5, 5, 7, 11, TileType.STONE)
        addEntrySconces(b)
        placeInteriorProp(b, "rack_w", NodeKind.DECOR_RACK_WEAPONS, "Forged Blade Rack", 5.2, 1.8)
        placeInteriorProp(b, "armor_e", NodeKind.DECOR_ARMOR_STAND, "Guild Plate Stand", 10.6, 5.6)
        placeInteriorProp(b, "crates_ne", NodeKind.DECOR_CRATES, "Coal & Ingot Crates", 10.6, 2.0)
        placeInteriorProp(b, "crates_sw", NodeKind.DECOR_CRATES, "Bellows Fuel Crates", 1.8, 10.4)
        placeInteriorProp(b, "pillar_nw", NodeKind.DECOR_PILLAR, "Timber Support Beam", 1.8, 5.4)
        placeInteriorProp(b, "pillar_se", NodeKind.DECOR_PILLAR, "Timber Support Beam", 10.6, 10.4)
        placeInteriorProp(b, "sconce_n", NodeKind.DECOR_SCONCE, "Forge Sconce", 7.8, 1.8)
        placeInteriorProp(b, "rug_c", NodeKind.DECOR_RUG, "Hearth Rug", 6.0, 8.2)
    }

    // 2. Valenford Town Hall & Armory (13x13)
    findInteriorBuilding("interior_townhall")?.let { b ->
        paintTileBorder(b, TileType.COBBLE)
        paintTileRect(b, 3, 2, 9, 9, TileType.CHECKER_FLOOR)
        paintTileRect(b, 5, 3, 7, 11, TileType.CARPET)
        paintTileRect(b, 5, 6, 7, 8, TileType.MOSAIC_FLOOR)
        addEntrySconces(b)
        placeInteriorProp(b, "candel_nw", NodeKind.DECOR_CANDELABRA, "Brass Candelabra", 4.3, 1.8)
        placeInteriorProp(b, "candel_ne", NodeKind.DECOR_CANDELABRA, "Brass Candelabra", 7.7, 1.8)
        placeInteriorProp(b, "armor_nw", NodeKind.DECOR_ARMOR_STAND, "Honor Guard Armor", 1.8, 1.8)
        placeInteriorProp(b, "book_ne", NodeKind.DECOR_BOOKCASE, "Accord Archive Shelf", 10.6, 1.8)
        placeInteriorProp(b, "table_se", NodeKind.DECOR_TABLE, "Province Map Table", 8.6, 9.6)
        placeInteriorProp(b, "rack_e", NodeKind.DECOR_RACK_WEAPONS, "Militia Halberd Rack", 10.6, 5.5)
        placeInteriorProp(b, "pillar_sw", NodeKind.DECOR_PILLAR, "Limestone Column", 1.8, 10.4)
        placeInteriorProp(b, "pillar_se", NodeKind.DECOR_PILLAR, "Limestone Column", 10.6, 10.4)
        placeInteriorProp(b, "sconce_w", NodeKind.DECOR_SCONCE, "Hall Sconce", 1.6, 5.8)
        placeInteriorProp(b, "rug_c", NodeKind.DECOR_RUG, "Crested Hall Carpet", 6.0, 8.2)
    }

    // 3. Sanctuary of Light (13x13)
    findInteriorBuilding("interior_sanctuary")?.let { b ->
        paintTileBorder(b, TileType.CHECKER_FLOOR)
        paintTileRect(b, 3, 2, 9, 5, TileType.MOSAIC_FLOOR)
        paintTileRect(b, 5, 5, 7, 11, TileType.CARPET)
        addEntrySconces(b)
        placeInteriorProp(b, "candel_nw", NodeKind.DECOR_CANDELABRA, "Sanctuary Candelabra", 3.4, 1.8)
        placeInteriorProp(b, "candel_ne", NodeKind.DECOR_CANDELABRA, "Sanctuary Candelabra", 8.6, 1.8)
        placeInteriorProp(b, "pillar_nw", NodeKind.DECOR_PILLAR, "Marble Sanctuary Pillar", 1.8, 2.0)
        placeInteriorProp(b, "pillar_ne", NodeKind.DECOR_PILLAR, "Marble Sanctuary Pillar", 10.6, 2.0)
        placeInteriorProp(b, "pillar_sw", NodeKind.DECOR_PILLAR, "Marble Sanctuary Pillar", 1.8, 10.4)
        placeInteriorProp(b, "pillar_se", NodeKind.DECOR_PILLAR, "Marble Sanctuary Pillar", 10.6, 10.4)
        placeInteriorProp(b, "pew_w", NodeKind.DECOR_PEW, "Oak Sanctuary Pew", 3.8, 9.5)
        placeInteriorProp(b, "pew_e", NodeKind.DECOR_PEW, "Oak Sanctuary Pew", 8.2, 9.5)
        placeInteriorProp(b, "sconce_w", NodeKind.DECOR_SCONCE, "Vigil Sconce", 1.6, 5.6)
        placeInteriorProp(b, "sconce_e", NodeKind.DECOR_SCONCE, "Vigil Sconce", 10.6, 5.6)
        placeInteriorProp(b, "rug_c", NodeKind.DECOR_RUG, "Vigil Medallion Rug", 6.0, 6.4)
    }

    // 4. Mira's Apothecary (13x13)
    findInteriorBuilding("interior_apothecary")?.let { b ->
        paintTileBorder(b, TileType.MOSS_STONE, 8, 2, 10, 4)
        paintTileRect(b, 4, 4, 8, 8, TileType.MOSAIC_FLOOR)
        paintTileRect(b, 5, 6, 7, 11, TileType.CARPET)
        addEntrySconces(b)
        placeInteriorProp(b, "cauldron_nw", NodeKind.DECOR_CAULDRON, "Simmering Herb Cauldron", 1.8, 2.0)
        placeInteriorProp(b, "book_ne", NodeKind.DECOR_BOOKCASE, "Reagent Jar Shelf", 10.6, 1.8)
        placeInteriorProp(b, "book_w", NodeKind.DECOR_BOOKCASE, "Elixir Reagent Shelf", 1.6, 5.8)
        placeInteriorProp(b, "book_e", NodeKind.DECOR_BOOKCASE, "Tincture Vial Shelf", 10.6, 5.6)
        placeInteriorProp(b, "crystal_n", NodeKind.DECOR_CRYSTAL, "Aether Catalyst Crystal", 7.8, 1.8)
        placeInteriorProp(b, "candel_n", NodeKind.DECOR_CANDELABRA, "Brass Candelabra", 4.4, 1.8)
        placeInteriorProp(b, "table_se", NodeKind.DECOR_TABLE, "Herb Drying Table", 8.6, 9.6)
        placeInteriorProp(b, "crates_sw", NodeKind.DECOR_CRATES, "Glass Vial Crates", 1.8, 10.4)
        placeInteriorProp(b, "rug_c", NodeKind.DECOR_RUG, "Apothecary Rug", 6.0, 7.6)
    }

    // 5. The Hearthstone Tavern (13x13)
    findInteriorBuilding("interior_tavern")?.let { b ->
        paintTileRect(b, 8, 2, 10, 5, TileType.CHECKER_FLOOR)
        paintTileRect(b, 4, 5, 8, 10, TileType.CARPET)
        addEntrySconces(b)
        placeInteriorProp(b, "table_sw", NodeKind.DECOR_TABLE, "Ale & Roast Feast Table", 4.0, 9.6)
        placeInteriorProp(b, "table_se", NodeKind.DECOR_TABLE, "Ale & Tankard Table", 8.2, 9.6)
        placeInteriorProp(b, "crates_w", NodeKind.DECOR_CRATES, "Cider & Ale Casks", 1.8, 5.4)
        placeInteriorProp(b, "crates_sw", NodeKind.DECOR_CRATES, "Pantry Grain Sacks", 1.8, 10.4)
        placeInteriorProp(b, "pillar_nw", NodeKind.DECOR_PILLAR, "Oak Timber Post", 1.8, 2.0)
        placeInteriorProp(b, "pillar_se", NodeKind.DECOR_PILLAR, "Oak Timber Post", 10.6, 10.4)
        placeInteriorProp(b, "sconce_n", NodeKind.DECOR_SCONCE, "Hearth Sconce", 8.2, 1.8)
        placeInteriorProp(b, "sconce_e", NodeKind.DECOR_SCONCE, "Tavern Sconce", 10.6, 5.6)
        placeInteriorProp(b, "rug_c", NodeKind.DECOR_RUG, "Hearthstone Rug", 6.0, 7.6)
    }

    // 6. Fenna's Leather & Loom Cottage (13x13)
    findInteriorBuilding("interior_tannery")?.let { b ->
        paintTileRect(b, 2, 2, 5, 6, TileType.CHECKER_FLOOR)
        paintTileRect(b, 5, 5, 7, 10, TileType.CARPET)
        addEntrySconces(b)
        placeInteriorProp(b, "book_nw", NodeKind.DECOR_BOOKCASE, "Dyed Cloth Bolt Rack", 1.8, 1.8)
        placeInteriorProp(b, "book_e", NodeKind.DECOR_BOOKCASE, "Linen & Wool Bolt Shelf", 10.6, 5.6)
        placeInteriorProp(b, "armor_n", NodeKind.DECOR_ARMOR_STAND, "Tooled Leather Jerkin", 7.8, 1.8)
        placeInteriorProp(b, "armor_sw", NodeKind.DECOR_ARMOR_STAND, "Tailored Brigandine", 2.0, 10.2)
        placeInteriorProp(b, "crates_se", NodeKind.DECOR_CRATES, "Raw Hide & Wool Bales", 10.4, 10.2)
        placeInteriorProp(b, "table_se", NodeKind.DECOR_TABLE, "Pattern Cutting Table", 8.4, 9.6)
        placeInteriorProp(b, "pillar_nw", NodeKind.DECOR_PILLAR, "Cottage Timber Post", 4.4, 1.8)
        placeInteriorProp(b, "rug_c", NodeKind.DECOR_RUG, "Woven Loom Carpet", 6.0, 7.6)
    }

    // 7. Old Barnaby's Angler Shack (13x13)
    findInteriorBuilding("interior_angler_shack")?.let { b ->
        paintTileRect(b, 8, 2, 10, 4, TileType.COBBLE)
        paintTileRect(b, 4, 6, 8, 9, TileType.CARPET)
        addEntrySconces(b)
        placeInteriorProp(b, "crates_nw", NodeKind.DECOR_CRATES, "Salted Fish & Rope Crates", 1.8, 1.8)
        placeInteriorProp(b, "crates_e", NodeKind.DECOR_CRATES, "Driftwood Net Crates", 10.6, 5.6)
        placeInteriorProp(b, "table_se", NodeKind.DECOR_TABLE, "Tide Chart & Lure Table", 8.4, 9.6)
        placeInteriorProp(b, "book_sw", NodeKind.DECOR_BOOKCASE, "River Tide Charts", 1.8, 10.2)
        placeInteriorProp(b, "sconce_n", NodeKind.DECOR_SCONCE, "Shack Lantern Sconce", 7.8, 1.8)
        placeInteriorProp(b, "rug_c", NodeKind.DECOR_RUG, "Braided Reed Rug", 6.0, 7.6)
    }
}

internal fun ZoneBuilder.populateOutpostTowerInteriors() {
    // 1. Timberwatch Ranger Tower (15x15, pillars at 4/10)
    findInteriorBuilding("interior_woods_tower")?.let { b ->
        paintTileBorder(b, TileType.COBBLE)
        paintTileRect(b, 5, 5, 9, 9, TileType.CARPET)
        addEntrySconces(b)
        placeInteriorProp(b, "rack_nw", NodeKind.DECOR_RACK_WEAPONS, "Yew Longbow Rack", 1.8, 1.8)
        placeInteriorProp(b, "rack_ne", NodeKind.DECOR_RACK_WEAPONS, "Ranger Quiver Rack", 12.8, 1.8)
        placeInteriorProp(b, "armor_n", NodeKind.DECOR_ARMOR_STAND, "Scout Leather Armor", 9.0, 2.0)
        placeInteriorProp(b, "table_w", NodeKind.DECOR_TABLE, "Woods Patrol Map Table", 2.0, 4.6)
        placeInteriorProp(b, "crates_sw", NodeKind.DECOR_CRATES, "Arrowhead Supply Crates", 2.0, 12.8)
        placeInteriorProp(b, "crates_se", NodeKind.DECOR_CRATES, "Timber Watch Rations", 12.6, 10.2)
        placeInteriorProp(b, "sconce_w", NodeKind.DECOR_SCONCE, "Tower Sconce", 1.6, 9.0)
        placeInteriorProp(b, "sconce_e", NodeKind.DECOR_SCONCE, "Tower Sconce", 12.8, 3.6)
        placeInteriorProp(b, "rug_c", NodeKind.DECOR_RUG, "Ranger Hearth Rug", 7.0, 8.8)
    }

    // 2. Ironcrag Eastern Watchtower (15x15)
    findInteriorBuilding("interior_ironcrag_tower")?.let { b ->
        paintTileBorder(b, TileType.CHECKER_FLOOR)
        paintTileRect(b, 5, 5, 9, 9, TileType.CARPET)
        addEntrySconces(b)
        placeInteriorProp(b, "rack_n1", NodeKind.DECOR_RACK_WEAPONS, "Highland Blade Rack", 5.0, 2.0)
        placeInteriorProp(b, "rack_n2", NodeKind.DECOR_RACK_WEAPONS, "Steel Halberd Rack", 9.0, 2.0)
        placeInteriorProp(b, "armor_nw", NodeKind.DECOR_ARMOR_STAND, "Garrison Steel Plate", 1.8, 2.2)
        placeInteriorProp(b, "table_sw", NodeKind.DECOR_TABLE, "Crag Watch Strategy Table", 5.0, 8.8)
        placeInteriorProp(b, "crates_sw", NodeKind.DECOR_CRATES, "Iron Rivet Crates", 2.0, 12.8)
        placeInteriorProp(b, "sconce_w", NodeKind.DECOR_SCONCE, "Garrison Sconce", 1.6, 6.4)
        placeInteriorProp(b, "sconce_e", NodeKind.DECOR_SCONCE, "Garrison Sconce", 12.8, 2.2)
        placeInteriorProp(b, "rug_c", NodeKind.DECOR_RUG, "Garrison Banner Rug", 7.0, 8.8)
    }

    // 3. Sunlit Harbor Chandlery (13x13)
    findInteriorBuilding("interior_harbor")?.let { b ->
        paintTileRect(b, 2, 2, 10, 3, TileType.CHECKER_FLOOR)
        paintTileRect(b, 5, 4, 7, 10, TileType.CARPET)
        addEntrySconces(b)
        placeInteriorProp(b, "table_n", NodeKind.DECOR_TABLE, "Sea Chart & Tide Table", 6.0, 2.0)
        placeInteriorProp(b, "crates_nw", NodeKind.DECOR_CRATES, "Canvas & Tar Crates", 1.8, 2.2)
        placeInteriorProp(b, "crates_se", NodeKind.DECOR_CRATES, "Harbor Salt Barrels", 10.5, 10.6)
        placeInteriorProp(b, "book_ne", NodeKind.DECOR_BOOKCASE, "Maritime Ledger Shelf", 10.5, 2.2)
        placeInteriorProp(b, "rack_w", NodeKind.DECOR_RACK_WEAPONS, "Harpoon & Cutlass Rack", 3.6, 10.6)
        placeInteriorProp(b, "sconce_w", NodeKind.DECOR_SCONCE, "Brass Harbor Sconce", 1.6, 4.2)
        placeInteriorProp(b, "rug_c", NodeKind.DECOR_RUG, "Mariner Woven Rug", 6.0, 7.6)
    }

    // 4. Cliffside Tidewatch Tower (15x15)
    findInteriorBuilding("interior_coast_tower")?.let { b ->
        paintTileBorder(b, TileType.COBBLE)
        paintTileRect(b, 5, 4, 9, 9, TileType.MOSAIC_FLOOR)
        paintTileRect(b, 6, 4, 8, 12, TileType.CARPET)
        addEntrySconces(b)
        placeInteriorProp(b, "book_nw", NodeKind.DECOR_BOOKCASE, "Beacon Signal Logbooks", 2.8, 2.0)
        placeInteriorProp(b, "table_e", NodeKind.DECOR_TABLE, "Coastal Reef Chart Table", 12.0, 5.5)
        placeInteriorProp(b, "armor_e", NodeKind.DECOR_ARMOR_STAND, "Tidewatch Coat Stand", 12.2, 8.6)
        placeInteriorProp(b, "crystal_n1", NodeKind.DECOR_CRYSTAL, "Sea-Prism Focus", 5.0, 2.0)
        placeInteriorProp(b, "crystal_n2", NodeKind.DECOR_CRYSTAL, "Sea-Prism Focus", 9.0, 2.0)
        placeInteriorProp(b, "crates_sw", NodeKind.DECOR_CRATES, "Beacon Oil Crates", 2.0, 12.8)
        placeInteriorProp(b, "crates_ne", NodeKind.DECOR_CRATES, "Dry Rope Coils", 12.6, 2.4)
        placeInteriorProp(b, "sconce_w", NodeKind.DECOR_SCONCE, "Beacon Sconce", 1.6, 5.6)
        placeInteriorProp(b, "rug_c", NodeKind.DECOR_RUG, "Tidewatch Rug", 7.0, 8.8)
    }

    // 5. Caldera Forge Outpost (13x13)
    findInteriorBuilding("interior_caldera")?.let { b ->
        paintTileBorder(b, TileType.STONE)
        paintTileRect(b, 3, 3, 9, 5, TileType.CHECKER_FLOOR)
        paintTileRect(b, 5, 5, 7, 11, TileType.COBBLE)
        addEntrySconces(b)
        placeInteriorProp(b, "pillar_nw", NodeKind.DECOR_PILLAR, "Runed Basalt Pillar", 1.6, 2.0)
        placeInteriorProp(b, "pillar_ne", NodeKind.DECOR_PILLAR, "Runed Basalt Pillar", 10.6, 2.0)
        placeInteriorProp(b, "cauldron_w", NodeKind.DECOR_CAULDRON, "Ember-Quench Cauldron", 1.8, 4.0)
        placeInteriorProp(b, "crystal_n", NodeKind.DECOR_CRYSTAL, "Volcanic Ember Shard", 4.6, 1.8)
        placeInteriorProp(b, "rack_sw", NodeKind.DECOR_RACK_WEAPONS, "Tempered Blade Rack", 1.8, 10.6)
        placeInteriorProp(b, "crates_se", NodeKind.DECOR_CRATES, "Obsidian & Coal Crates", 10.6, 10.6)
        placeInteriorProp(b, "armor_e", NodeKind.DECOR_ARMOR_STAND, "Basalt Plate Armor", 10.6, 4.0)
        placeInteriorProp(b, "rug_c", NodeKind.DECOR_RUG, "Forge Outpost Rug", 6.0, 7.8)
    }

    // 6. Ashen Watchtower (15x15)
    findInteriorBuilding("interior_caldera_tower")?.let { b ->
        paintTileBorder(b, TileType.FORGE_FLOOR)
        paintTileRect(b, 5, 5, 9, 9, TileType.CHECKER_FLOOR)
        paintTileRect(b, 6, 4, 8, 12, TileType.CARPET)
        addEntrySconces(b)
        placeInteriorProp(b, "pillar_nw", NodeKind.DECOR_PILLAR, "Basalt Bastion Pillar", 2.0, 2.6)
        placeInteriorProp(b, "pillar_ne", NodeKind.DECOR_PILLAR, "Basalt Bastion Pillar", 12.6, 2.6)
        placeInteriorProp(b, "candel_n1", NodeKind.DECOR_CANDELABRA, "Iron Candelabra", 5.0, 2.4)
        placeInteriorProp(b, "candel_n2", NodeKind.DECOR_CANDELABRA, "Iron Candelabra", 9.0, 2.4)
        placeInteriorProp(b, "book_nw", NodeKind.DECOR_BOOKCASE, "Bastion Watch Records", 3.4, 1.8)
        placeInteriorProp(b, "crystal_ne", NodeKind.DECOR_CRYSTAL, "Ember Ward Crystal", 11.0, 1.8)
        placeInteriorProp(b, "table_c", NodeKind.DECOR_TABLE, "Caldera Rim Strategy Table", 5.4, 7.2)
        placeInteriorProp(b, "rack_w", NodeKind.DECOR_RACK_WEAPONS, "Basalt Halberd Rack", 1.8, 6.2)
        placeInteriorProp(b, "armor_e", NodeKind.DECOR_ARMOR_STAND, "Dark Bastion Armor", 12.6, 6.2)
        placeInteriorProp(b, "crates_sw", NodeKind.DECOR_CRATES, "Obsidian Supply Crates", 2.0, 11.8)
        placeInteriorProp(b, "crates_se", NodeKind.DECOR_CRATES, "Dwarven Coal Sacks", 12.2, 9.6)
        placeInteriorProp(b, "rug_c", NodeKind.DECOR_RUG, "Ember Bastion Rug", 7.0, 8.8)
    }

    // 7. Scholar's Sealed Scriptorium (15x15)
    findInteriorBuilding("interior_ruins_scriptorium")?.let { b ->
        paintTileBorder(b, TileType.CHECKER_FLOOR)
        paintTileRect(b, 4, 3, 10, 10, TileType.MOSAIC_FLOOR)
        paintTileRect(b, 6, 4, 8, 12, TileType.CARPET)
        addEntrySconces(b)
        placeInteriorProp(b, "book_n1", NodeKind.DECOR_BOOKCASE, "Ancient Archive Tome Shelf", 5.0, 1.8)
        placeInteriorProp(b, "book_n2", NodeKind.DECOR_BOOKCASE, "Pale Crown Scroll Shelf", 9.0, 1.8)
        placeInteriorProp(b, "table_w", NodeKind.DECOR_TABLE, "Scholar Desk & Quills", 2.0, 3.8)
        placeInteriorProp(b, "table_e", NodeKind.DECOR_TABLE, "Cartographer Desk", 12.4, 3.2)
        placeInteriorProp(b, "candel_n1", NodeKind.DECOR_CANDELABRA, "Scriptorium Candelabra", 5.4, 4.4)
        placeInteriorProp(b, "candel_n2", NodeKind.DECOR_CANDELABRA, "Scriptorium Candelabra", 8.6, 4.4)
        placeInteriorProp(b, "crystal_sw", NodeKind.DECOR_CRYSTAL, "Arcane Ward Crystal", 1.8, 10.6)
        placeInteriorProp(b, "crystal_se", NodeKind.DECOR_CRYSTAL, "Arcane Ward Crystal", 12.6, 10.4)
        placeInteriorProp(b, "sconce_w", NodeKind.DECOR_SCONCE, "Violet Ward Sconce", 1.6, 4.8)
        placeInteriorProp(b, "rug_c", NodeKind.DECOR_RUG, "Sanctified Archive Rug", 7.0, 9.4)
    }
}
