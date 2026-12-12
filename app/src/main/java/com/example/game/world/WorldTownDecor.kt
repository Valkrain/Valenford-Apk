package com.example.game.world

import com.example.game.data.isWalkableDecorativeNodeKind
import com.example.game.model.NodeKind
import com.example.game.model.WorldNode
import kotlin.math.abs

private fun ZoneBuilder.placeScenicProp(
    id: String,
    kind: NodeKind,
    name: String,
    x: Int,
    y: Int,
) {
    if (!isTileFreeForDecor(x, y)) return
    if (nodes.any { it.interiorId == null && abs(it.x - x) < 0.8 && abs(it.y - y) < 0.8 }) return
    if (npcs.any { it.interiorId == null && abs(it.x - x) < 1.2 && abs(it.y - y) < 1.2 }) return
    val walkable = isWalkableDecorativeNodeKind(kind)
    nodes += WorldNode(
        id = id,
        kind = kind,
        name = name,
        x = x.toDouble(),
        y = y.toDouble(),
        hp = 999.0,
        maxHp = 999.0,
        biome = zoneId,
        blocksMovement = !walkable,
    )
    if (!walkable) {
        markOcc(x, y)
    }
    markWildResourceBuffer(x, y, 2)
}

private fun ZoneBuilder.placeDecorBatch(prefix: String, items: List<Triple<NodeKind, String, Pair<Int, Int>>>) {
    items.forEachIndexed { idx, (kind, name, pos) ->
        placeScenicProp("${prefix}_$idx", kind, name, pos.first, pos.second)
    }
}

internal fun ZoneBuilder.populateValenfordTownDecor() {
    markWildResourceBuffer(52, 186, 5)
    markWildResourceBuffer(162, 260, 5)
    placeDecorBatch(
        "decor_val",
        listOf(
            // Grand Central Plaza Fountain & Seating
            Triple(NodeKind.DECOR_FOUNTAIN, "Valenford Square Fountain", 190 to 183),
            Triple(NodeKind.DECOR_BENCH, "Oak Plaza Bench", 186 to 184),
            Triple(NodeKind.DECOR_BENCH, "Oak Plaza Bench", 194 to 184),
            Triple(NodeKind.DECOR_BENCH, "Oak Plaza Bench", 186 to 195),
            Triple(NodeKind.DECOR_BENCH, "Oak Plaza Bench", 194 to 195),

            // Stone Wells
            Triple(NodeKind.DECOR_WELL, "Sanctuary Courtyard Well", 176 to 196),
            Triple(NodeKind.DECOR_WELL, "Hearthstone Tavern Well", 177 to 214),

            // Wooden Signposts & Directional Markers
            Triple(NodeKind.DECOR_SIGNPOST, "Capital Plaza Signpost", 195 to 188),
            Triple(NodeKind.DECOR_SIGNPOST, "North Gate Road Sign", 186 to 176),
            Triple(NodeKind.DECOR_SIGNPOST, "South Ward & Tavern Sign", 186 to 217),
            Triple(NodeKind.DECOR_SIGNPOST, "Westfield Gate Sign", 162 to 187),
            Triple(NodeKind.DECOR_SIGNPOST, "Silverwind Brook Sign", 164 to 256),
            Triple(NodeKind.DECOR_SIGNPOST, "Westfield Crossroads Sign", 54 to 184),

            // Heraldic Town Banners (Gates & Town Hall)
            Triple(NodeKind.DECOR_BANNER, "Valenford Standard", 185 to 175),
            Triple(NodeKind.DECOR_BANNER, "Valenford Standard", 195 to 175),
            Triple(NodeKind.DECOR_BANNER, "Valenford Standard", 185 to 218),
            Triple(NodeKind.DECOR_BANNER, "Valenford Standard", 195 to 218),
            Triple(NodeKind.DECOR_BANNER, "Valenford Standard", 161 to 186),
            Triple(NodeKind.DECOR_BANNER, "Valenford Standard", 161 to 194),
            Triple(NodeKind.DECOR_BANNER, "Valenford Standard", 205 to 186),
            Triple(NodeKind.DECOR_BANNER, "Valenford Standard", 205 to 194),
            Triple(NodeKind.DECOR_BANNER, "Town Hall Crest Banner", 196 to 183),
            Triple(NodeKind.DECOR_BANNER, "Town Hall Crest Banner", 202 to 183),

            // Cobblestone Flower Planters
            Triple(NodeKind.DECOR_PLANTER, "Cobble Flower Planter", 178 to 187),
            Triple(NodeKind.DECOR_PLANTER, "Cobble Flower Planter", 178 to 193),
            Triple(NodeKind.DECOR_PLANTER, "Cobble Flower Planter", 202 to 187),
            Triple(NodeKind.DECOR_PLANTER, "Cobble Flower Planter", 202 to 193),
            Triple(NodeKind.DECOR_PLANTER, "Cobble Flower Planter", 184 to 179),
            Triple(NodeKind.DECOR_PLANTER, "Cobble Flower Planter", 196 to 179),
            Triple(NodeKind.DECOR_PLANTER, "Cobble Flower Planter", 184 to 201),
            Triple(NodeKind.DECOR_PLANTER, "Cobble Flower Planter", 196 to 201),

            // Manicured Town Hedges
            Triple(NodeKind.DECOR_HEDGE, "Trimmed Town Hedge", 177 to 199),
            Triple(NodeKind.DECOR_HEDGE, "Trimmed Town Hedge", 177 to 201),
            Triple(NodeKind.DECOR_HEDGE, "Trimmed Town Hedge", 185 to 201),
            Triple(NodeKind.DECOR_HEDGE, "Trimmed Town Hedge", 203 to 180),
            Triple(NodeKind.DECOR_HEDGE, "Trimmed Town Hedge", 203 to 182),
            Triple(NodeKind.DECOR_HEDGE, "Trimmed Town Hedge", 203 to 198),
            Triple(NodeKind.DECOR_HEDGE, "Trimmed Town Hedge", 203 to 200),
            Triple(NodeKind.DECOR_HEDGE, "Trimmed Town Hedge", 180 to 217),

            // Ornamental Shade & Blossom Trees (Non-Harvestable)
            Triple(NodeKind.DECOR_BLOSSOM_TREE, "Silver Blossom Tree", 177 to 194),
            Triple(NodeKind.DECOR_BLOSSOM_TREE, "Silver Blossom Tree", 203 to 194),
            Triple(NodeKind.DECOR_BLOSSOM_TREE, "Silver Blossom Tree", 177 to 177),
            Triple(NodeKind.DECOR_BLOSSOM_TREE, "Silver Blossom Tree", 203 to 177),
            Triple(NodeKind.DECOR_BLOSSOM_TREE, "Tavern Blossom Tree", 177 to 216),
            Triple(NodeKind.DECOR_SHADE_TREE, "Town Shade Oak", 177 to 203),
            Triple(NodeKind.DECOR_SHADE_TREE, "Town Shade Oak", 203 to 203),
            Triple(NodeKind.DECOR_SHADE_TREE, "Tannery Courtyard Oak", 163 to 181),
            Triple(NodeKind.DECOR_SHADE_TREE, "Brookside Shade Oak", 166 to 255),

            // Cooperage Barrels & Crates
            Triple(NodeKind.DECOR_BARRELS, "Smithy Supply Barrels", 177 to 183),
            Triple(NodeKind.DECOR_BARRELS, "Tavern Ale Casks", 186 to 211),
            Triple(NodeKind.DECOR_BARRELS, "Tannery Hide Barrels", 169 to 182),
            Triple(NodeKind.DECOR_BARRELS, "Angler Tackle Barrels", 159 to 259),

            // Walkable Wildflower Beds
            Triple(NodeKind.DECOR_FLOWERBED, "Town Flowerbed", 178 to 197),
            Triple(NodeKind.DECOR_FLOWERBED, "Town Flowerbed", 184 to 198),
            Triple(NodeKind.DECOR_FLOWERBED, "Town Flowerbed", 179 to 203),
            Triple(NodeKind.DECOR_FLOWERBED, "Town Flowerbed", 196 to 202),
            Triple(NodeKind.DECOR_FLOWERBED, "Town Flowerbed", 201 to 202),
            Triple(NodeKind.DECOR_FLOWERBED, "Town Flowerbed", 196 to 177),
            Triple(NodeKind.DECOR_FLOWERBED, "Town Flowerbed", 202 to 177),
            Triple(NodeKind.DECOR_FLOWERBED, "Town Flowerbed", 179 to 210),
            Triple(NodeKind.DECOR_FLOWERBED, "Town Flowerbed", 186 to 215),
            Triple(NodeKind.DECOR_FLOWERBED, "Town Flowerbed", 164 to 187),
            Triple(NodeKind.DECOR_FLOWERBED, "Town Flowerbed", 169 to 187),
            Triple(NodeKind.DECOR_FLOWERBED, "Meadow Flowerbed", 50 to 188),
            Triple(NodeKind.DECOR_FLOWERBED, "Meadow Flowerbed", 54 to 188),
        ),
    )
}

internal fun ZoneBuilder.populateWoodsOutpostDecor() {
    markWildResourceBuffer(222, 98, 5)
    markWildResourceBuffer(48, 186, 5)
    markWildResourceBuffer(190, 52, 5)
    markWildResourceBuffer(190, 166, 5)
    placeDecorBatch(
        "decor_woods",
        listOf(
            // Timberwatch Ranger Tower Outpost
            Triple(NodeKind.DECOR_BANNER, "Ranger Watch Standard", 293 to 110),
            Triple(NodeKind.DECOR_BANNER, "Ranger Watch Standard", 299 to 110),
            Triple(NodeKind.DECOR_SIGNPOST, "Timberwatch Trail Sign", 293 to 112),
            Triple(NodeKind.DECOR_WELL, "Ranger Courtyard Well", 292 to 107),
            Triple(NodeKind.DECOR_BARRELS, "Ranger Supply Barrels", 299 to 108),
            Triple(NodeKind.DECOR_BENCH, "Outpost Timber Bench", 299 to 112),
            Triple(NodeKind.DECOR_SHADE_TREE, "Ornamental Grove Oak", 291 to 112),
            Triple(NodeKind.DECOR_BLOSSOM_TREE, "Grove Blossom Tree", 301 to 107),
            Triple(NodeKind.DECOR_FLOWERBED, "Woodland Flowerbed", 294 to 109),
            Triple(NodeKind.DECOR_FLOWERBED, "Woodland Flowerbed", 298 to 111),

            // Northern Grove & Mossbrook Waystones
            Triple(NodeKind.DECOR_SIGNPOST, "Northern Grove Signpost", 225 to 99),
            Triple(NodeKind.DECOR_BENCH, "Wayfarer Bench", 220 to 100),
            Triple(NodeKind.DECOR_BLOSSOM_TREE, "Sylvan Blossom Tree", 219 to 96),
            Triple(NodeKind.DECOR_FLOWERBED, "Grove Flowerbed", 221 to 100),
            Triple(NodeKind.DECOR_SIGNPOST, "Mossbrook Waystone Sign", 51 to 187),
            Triple(NodeKind.DECOR_BENCH, "Mossbrook Bench", 46 to 188),
            Triple(NodeKind.DECOR_SHADE_TREE, "Mossbrook Shade Oak", 45 to 184),
            Triple(NodeKind.DECOR_FLOWERBED, "Mossbrook Flowerbed", 49 to 188),

            // Fernhollow Woodsman's Hut
            Triple(NodeKind.DECOR_BARRELS, "Woodsman Timber Casks", 79 to 273),
            Triple(NodeKind.DECOR_SIGNPOST, "Fernhollow Trail Sign", 73 to 275),
            Triple(NodeKind.DECOR_FLOWERBED, "Cabin Flowerbed", 74 to 274),
            Triple(NodeKind.DECOR_FLOWERBED, "Cabin Flowerbed", 78 to 275),
        ),
    )
}

internal fun ZoneBuilder.populateIroncragOutpostDecor() {
    markWildResourceBuffer(190, 186, 5)
    markWildResourceBuffer(194, 183, 5)
    markWildResourceBuffer(334, 186, 5)
    placeDecorBatch(
        "decor_ironcrag",
        listOf(
            // Ironcrag Crossroads Camp
            Triple(NodeKind.DECOR_SIGNPOST, "Ironcrag Crossroads Sign", 190 to 188),
            Triple(NodeKind.DECOR_BANNER, "Highland Standard", 184 to 186),
            Triple(NodeKind.DECOR_BANNER, "Highland Standard", 198 to 186),
            Triple(NodeKind.DECOR_WELL, "Crossroads Stone Well", 182 to 189),
            Triple(NodeKind.DECOR_BENCH, "Prospector Bench", 189 to 184),
            Triple(NodeKind.DECOR_BENCH, "Prospector Bench", 192 to 189),
            Triple(NodeKind.DECOR_BARRELS, "Mining Supply Barrels", 198 to 184),
            Triple(NodeKind.DECOR_PLANTER, "Highland Stone Planter", 185 to 189),
            Triple(NodeKind.DECOR_PLANTER, "Highland Stone Planter", 195 to 188),

            // Eastern Watchtower Outpost
            Triple(NodeKind.DECOR_BANNER, "Garrison Standard", 333 to 196),
            Triple(NodeKind.DECOR_BANNER, "Garrison Standard", 339 to 196),
            Triple(NodeKind.DECOR_SIGNPOST, "Eastern Ridge Sign", 331 to 188),
            Triple(NodeKind.DECOR_BARRELS, "Garrison Ration Barrels", 339 to 194),
            Triple(NodeKind.DECOR_BENCH, "Watchtower Bench", 332 to 194),
            Triple(NodeKind.DECOR_PLANTER, "Ridge Stone Planter", 334 to 197),

            // Old Assay Office Shack
            Triple(NodeKind.DECOR_BARRELS, "Assay Ore Barrels", 81 to 241),
            Triple(NodeKind.DECOR_SIGNPOST, "Assay Claim Sign", 75 to 243),
        ),
    )
}

internal fun ZoneBuilder.populateCoastOutpostDecor() {
    markWildResourceBuffer(190, 256, 5)
    markWildResourceBuffer(187, 255, 5)
    markWildResourceBuffer(185, 250, 5)
    markWildResourceBuffer(56, 244, 5)
    placeDecorBatch(
        "decor_coast",
        listOf(
            // Sunlit Harbor Chandlery & Harbor Plaza
            Triple(NodeKind.DECOR_FOUNTAIN, "Sunlit Harbor Fountain", 190 to 256),
            Triple(NodeKind.DECOR_WELL, "Harbor Freshwater Well", 180 to 261),
            Triple(NodeKind.DECOR_SIGNPOST, "Harbor Waystone Sign", 187 to 252),
            Triple(NodeKind.DECOR_SIGNPOST, "Pier & Chandlery Sign", 186 to 264),
            Triple(NodeKind.DECOR_BANNER, "Harbor Guild Banner", 180 to 266),
            Triple(NodeKind.DECOR_BANNER, "Harbor Guild Banner", 194 to 265),
            Triple(NodeKind.DECOR_BARRELS, "Chandlery Cargo Casks", 186 to 266),
            Triple(NodeKind.DECOR_BARRELS, "Pier Rope & Ale Barrels", 192 to 264),
            Triple(NodeKind.DECOR_BARRELS, "Waystone Supply Crates", 181 to 252),
            Triple(NodeKind.DECOR_BENCH, "Harbor Promenade Bench", 188 to 259),
            Triple(NodeKind.DECOR_BENCH, "Harbor Promenade Bench", 192 to 259),
            Triple(NodeKind.DECOR_BLOSSOM_TREE, "Seaside Blossom Tree", 178 to 255),
            Triple(NodeKind.DECOR_SHADE_TREE, "Harbor Shade Tree", 196 to 255),
            Triple(NodeKind.DECOR_SHADE_TREE, "Chandlery Shade Tree", 178 to 265),
            Triple(NodeKind.DECOR_PLANTER, "Harbor Stone Planter", 186 to 257),
            Triple(NodeKind.DECOR_PLANTER, "Harbor Stone Planter", 194 to 257),
            Triple(NodeKind.DECOR_FLOWERBED, "Harbor Flowerbed", 184 to 259),
            Triple(NodeKind.DECOR_FLOWERBED, "Harbor Flowerbed", 194 to 260),

            // Cliffside Tidewatch Tower & Western Cove
            Triple(NodeKind.DECOR_SIGNPOST, "Tidewatch Beacon Sign", 289 to 169),
            Triple(NodeKind.DECOR_BANNER, "Tidewatch Standard", 295 to 168),
            Triple(NodeKind.DECOR_BARRELS, "Lighthouse Oil Barrels", 295 to 166),
            Triple(NodeKind.DECOR_BENCH, "Cliffside Lookout Bench", 289 to 166),
            Triple(NodeKind.DECOR_PLANTER, "Cliffside Planter", 290 to 169),
            Triple(NodeKind.DECOR_SIGNPOST, "Western Cove Sign", 59 to 245),
            Triple(NodeKind.DECOR_BARRELS, "Fisher Casks", 81 to 119),
            Triple(NodeKind.DECOR_SIGNPOST, "Silverwind Mouth Sign", 75 to 121),
        ),
    )
}

internal fun ZoneBuilder.populateCalderaOutpostDecor() {
    markWildResourceBuffer(190, 186, 5)
    markWildResourceBuffer(184, 194, 5)
    placeDecorBatch(
        "decor_caldera",
        listOf(
            // Caldera Forge Outpost & Rim Waystone
            Triple(NodeKind.DECOR_SIGNPOST, "Caldera Forge Sign", 187 to 185),
            Triple(NodeKind.DECOR_BANNER, "Forge Outpost Standard", 187 to 182),
            Triple(NodeKind.DECOR_BANNER, "Forge Outpost Standard", 193 to 182),
            Triple(NodeKind.DECOR_WELL, "Basalt Cistern Well", 184 to 183),
            Triple(NodeKind.DECOR_BARRELS, "Quench Water Barrels", 193 to 180),
            Triple(NodeKind.DECOR_BARRELS, "Obsidian Ore Crates", 196 to 186),
            Triple(NodeKind.DECOR_BENCH, "Outpost Stone Bench", 186 to 191),
            Triple(NodeKind.DECOR_BENCH, "Outpost Stone Bench", 193 to 191),
            Triple(NodeKind.DECOR_PLANTER, "Ashen Moss Planter", 188 to 183),
            Triple(NodeKind.DECOR_PLANTER, "Ashen Moss Planter", 192 to 183),

            // Ashen Watchtower & Cinder-Scout's Hut
            Triple(NodeKind.DECOR_BANNER, "Bastion Standard", 109 to 116),
            Triple(NodeKind.DECOR_BARRELS, "Bastion Ration Barrels", 115 to 115),
            Triple(NodeKind.DECOR_SIGNPOST, "Ashen Bastion Sign", 115 to 117),
            Triple(NodeKind.DECOR_BARRELS, "Scout Supply Barrels", 89 to 235),
            Triple(NodeKind.DECOR_SIGNPOST, "Rim Refuge Sign", 83 to 237),
        ),
    )
}

internal fun ZoneBuilder.populateRuinsOutpostDecor() {
    markWildResourceBuffer(190, 38, 5)
    markWildResourceBuffer(184, 36, 5)
    markWildResourceBuffer(194, 41, 5)
    markWildResourceBuffer(164, 186, 5)
    placeDecorBatch(
        "decor_ruins",
        listOf(
            // Scholar's Sealed Scriptorium Outpost
            Triple(NodeKind.DECOR_BANNER, "Order of Light Standard", 89 to 282),
            Triple(NodeKind.DECOR_BANNER, "Order of Light Standard", 95 to 282),
            Triple(NodeKind.DECOR_SIGNPOST, "Scriptorium Signpost", 89 to 284),
            Triple(NodeKind.DECOR_WELL, "Sanctified Courtyard Well", 96 to 279),
            Triple(NodeKind.DECOR_BENCH, "Scholar Stone Bench", 88 to 281),
            Triple(NodeKind.DECOR_PLANTER, "Scriptorium Stone Planter", 90 to 283),
            Triple(NodeKind.DECOR_PLANTER, "Scriptorium Stone Planter", 94 to 283),
            Triple(NodeKind.DECOR_SHADE_TREE, "Ancient Courtyard Oak", 87 to 279),

            // Ruins North Watchfire & Citadel Gate
            Triple(NodeKind.DECOR_SIGNPOST, "Watchfire Camp Sign", 188 to 38),
            Triple(NodeKind.DECOR_BANNER, "Vigil Standard", 182 to 38),
            Triple(NodeKind.DECOR_BARRELS, "Watchfire Supply Barrels", 197 to 37),
            Triple(NodeKind.DECOR_BENCH, "Watchfire Bench", 186 to 40),
            Triple(NodeKind.DECOR_PLANTER, "Watchfire Stone Planter", 189 to 35),
            Triple(NodeKind.DECOR_SIGNPOST, "Citadel Approach Sign", 167 to 186),
            Triple(NodeKind.DECOR_BANNER, "Vigil Standard", 162 to 185),
            Triple(NodeKind.DECOR_BARRELS, "Watch-Shack Barrels", 81 to 85),
            Triple(NodeKind.DECOR_SIGNPOST, "Outer Watch Sign", 75 to 87),
        ),
    )
}
