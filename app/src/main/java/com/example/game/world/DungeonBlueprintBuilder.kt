package com.example.game.world

import com.example.game.model.BiomeId
import com.example.game.model.NodeKind
import com.example.game.model.TileType
import com.example.game.model.WorldMap
import com.example.game.model.WorldNode

const val DUNGEON_WIDTH = 25
const val DUNGEON_HEIGHT = 29
const val DUNGEON_SPAWN_X = 12.0
const val DUNGEON_SPAWN_Y = 26.2
const val DUNGEON_EXIT_X = 12.0
const val DUNGEON_EXIT_Y = 28.0

internal data class DungeonSuiteConfig(
    val interiorId: String,
    val biome: BiomeId,
    val bossId: String,
    val bossChestId: String,
    val bossChestName: String,
    val relicLootId: String,
    val sanctumLoreBookId: String,
    val sanctumLoreTitle: String,
    val secretOnEast: Boolean,
    val westTrapKind: NodeKind,
    val eastTrapKind: NodeKind,
    val trapDamage: Double,
    val secretOreKind: NodeKind,
    val secretOreName: String,
    val sanctumResourceKind: NodeKind,
    val sanctumResourceName: String,
)

/**
 * Generates a 25x29 multi-chamber puzzle dungeon map:
 * - Inner Sanctum Vault (North): y = 1..5, x = 7..17, sealed by Boss Gate at (12, 6)
 * - Boss Arena (Upper Center): y = 7..13, x = 5..19, sealed by Trigger Vault Gate at (12, 14)
 * - Central Entry Hall: y = 15..27, x = 10..14, exit door at (12, 28)
 * - West Puzzle Wing: y = 15..23, x = 4..8, connected via archway at x = 9, y = 20..21
 * - East Puzzle Wing: y = 15..23, x = 16..20, connected via archway at x = 15, y = 20..21
 * - Hidden Secret Alcove behind a destructible CRACKED_WALL at (21, 17) [East] or (3, 17) [West]
 */
internal fun createMultiChamberDungeonMap(
    biome: BiomeId,
    variant: DungeonVariant,
    secretOnEast: Boolean,
): WorldMap {
    val width = DUNGEON_WIDTH
    val height = DUNGEON_HEIGHT
    val floorTile = if (variant == DungeonVariant.CAVERN) TileType.MOSS_STONE else TileType.RUINS_FLOOR
    val accentTile = if (variant == DungeonVariant.CAVERN) TileType.COBBLE else TileType.CHECKER_FLOOR
    val sanctumTile = if (variant == DungeonVariant.CAVERN) TileType.MOSAIC_FLOOR else TileType.MOSAIC_FLOOR

    val tiles = Array(height) { Array(width) { TileType.WALL } }
    val biomes = Array(height) { Array(width) { biome } }

    fun carveRect(x0: Int, y0: Int, x1: Int, y1: Int, tile: TileType) {
        for (y in y0..y1) {
            for (x in x0..x1) {
                if (x in 1 until (width - 1) && y in 1 until (height - 1)) {
                    tiles[y][x] = tile
                }
            }
        }
    }

    // 1. Inner Sanctum Vault (North)
    carveRect(7, 1, 17, 5, if (variant == DungeonVariant.CAVERN) TileType.STONE else TileType.CHECKER_FLOOR)
    carveRect(10, 2, 14, 4, sanctumTile)
    // Doorway from Boss Arena into Inner Sanctum
    tiles[6][12] = accentTile

    // 2. Boss Arena (Upper Center)
    carveRect(5, 7, 19, 13, floorTile)
    carveRect(10, 8, 14, 12, if (variant == DungeonVariant.CAVERN) TileType.STONE else TileType.CHECKER_FLOOR)
    carveRect(11, 7, 13, 13, accentTile)
    tiles[10][12] = sanctumTile
    // Doorway from Central Hall into Boss Arena
    tiles[14][12] = accentTile

    // 3. Central Entry Hall & Vestibule
    carveRect(10, 15, 14, 27, floorTile)
    carveRect(11, 15, 13, 27, accentTile)
    tiles[28][12] = TileType.WOOD_FLOOR // Exit door

    // 4. West Puzzle Wing & Archway
    carveRect(4, 15, 8, 23, floorTile)
    carveRect(5, 16, 7, 22, if (variant == DungeonVariant.CAVERN) TileType.STONE else TileType.RUINS_FLOOR)
    tiles[20][9] = accentTile
    tiles[21][9] = accentTile

    // 5. East Puzzle Wing & Archway
    carveRect(16, 15, 20, 23, floorTile)
    carveRect(17, 16, 19, 22, if (variant == DungeonVariant.CAVERN) TileType.STONE else TileType.RUINS_FLOOR)
    tiles[20][15] = accentTile
    tiles[21][15] = accentTile

    // 6. Hidden Secret Treasure Alcove (breached through CRACKED_WALL)
    if (secretOnEast) {
        carveRect(22, 16, 23, 18, sanctumTile)
        tiles[17][21] = floorTile // Occupied by CRACKED_WALL node
    } else {
        carveRect(1, 16, 2, 18, sanctumTile)
        tiles[17][3] = floorTile // Occupied by CRACKED_WALL node
    }

    // 7. Decorative regional details inside Boss Arena corners (non-blocking visual flavor)
    if (variant == DungeonVariant.CAVERN) {
        tiles[7][5] = TileType.WATER
        tiles[7][6] = TileType.WATER
        tiles[7][18] = TileType.WATER
        tiles[7][19] = TileType.WATER
    } else {
        tiles[8][7] = TileType.WALL
        tiles[8][17] = TileType.WALL
        tiles[12][7] = TileType.WALL
        tiles[12][17] = TileType.WALL
    }

    return WorldMap(width, height, tiles, biomes)
}

/**
 * Populates a 25x29 dungeon interior with its full interactive puzzle & reward suite:
 * - West Lever + East Pressure Plate linked to the Boss Vault Gate at (12, 14)
 * - 4 staggered timed floor traps across the West & East wings
 * - 1 destructible Cracked Wall hiding a secret lockpick chest + rare vein
 * - Boss-Sealed Inner Sanctum Gate at (12, 6) that auto-opens when the dungeon boss falls
 * - Inner Sanctum Relic Chest, Main Saga Lore Tablet Lectern, regional vein, and braziers
 */
internal fun ZoneBuilder.addDungeonInteractiveSuite(cfg: DungeonSuiteConfig) {
    val groupId = "${cfg.interiorId}_boss_seal"
    val trapLabel: (NodeKind) -> String = { kind ->
        when (kind) {
            NodeKind.TRAP_SPIKE -> "Floor Spike Trap"
            NodeKind.TRAP_DART -> "Venom Dart Trap"
            NodeKind.TRAP_FLAME -> "Flame Grate Trap"
            else -> "Dungeon Trap"
        }
    }

    // 1. Trigger-Sealed Boss Vault Gate at (12, 14)
    nodes += WorldNode(
        id = "gate_vault_${cfg.interiorId}",
        kind = NodeKind.DUNGEON_GATE,
        name = "Sealed Vault Portcullis",
        x = 12.0,
        y = 14.0,
        hp = 999.0,
        maxHp = 999.0,
        biome = cfg.biome,
        blocksMovement = true,
        interiorId = cfg.interiorId,
        mechanismGroupId = groupId,
    )

    // 2. West Wing Lever & East Wing Pressure Plate
    nodes += WorldNode(
        id = "lever_west_${cfg.interiorId}",
        kind = NodeKind.DUNGEON_LEVER,
        name = "West Seal Lever",
        x = 6.0,
        y = 16.0,
        hp = 999.0,
        maxHp = 999.0,
        biome = cfg.biome,
        blocksMovement = true,
        interiorId = cfg.interiorId,
        mechanismGroupId = groupId,
    )
    nodes += WorldNode(
        id = "plate_east_${cfg.interiorId}",
        kind = NodeKind.PRESSURE_PLATE,
        name = "East Rune Pressure Plate",
        x = 18.0,
        y = 16.0,
        hp = 999.0,
        maxHp = 999.0,
        biome = cfg.biome,
        blocksMovement = false,
        interiorId = cfg.interiorId,
        mechanismGroupId = groupId,
    )

    // 3. Staggered Timed Floor Traps across both wings
    nodes += listOf(
        WorldNode(
            id = "trap_w1_${cfg.interiorId}",
            kind = cfg.westTrapKind,
            name = trapLabel(cfg.westTrapKind),
            x = 7.0,
            y = 20.0,
            hp = 999.0,
            maxHp = 999.0,
            biome = cfg.biome,
            blocksMovement = false,
            interiorId = cfg.interiorId,
            trapCycleSec = 3.2,
            trapOffsetSec = 0.0,
            trapDamage = cfg.trapDamage,
        ),
        WorldNode(
            id = "trap_w2_${cfg.interiorId}",
            kind = cfg.westTrapKind,
            name = trapLabel(cfg.westTrapKind),
            x = 6.0,
            y = 18.0,
            hp = 999.0,
            maxHp = 999.0,
            biome = cfg.biome,
            blocksMovement = false,
            interiorId = cfg.interiorId,
            trapCycleSec = 3.2,
            trapOffsetSec = 1.4,
            trapDamage = cfg.trapDamage,
        ),
        WorldNode(
            id = "trap_e1_${cfg.interiorId}",
            kind = cfg.eastTrapKind,
            name = trapLabel(cfg.eastTrapKind),
            x = 17.0,
            y = 20.0,
            hp = 999.0,
            maxHp = 999.0,
            biome = cfg.biome,
            blocksMovement = false,
            interiorId = cfg.interiorId,
            trapCycleSec = 3.2,
            trapOffsetSec = 0.7,
            trapDamage = cfg.trapDamage,
        ),
        WorldNode(
            id = "trap_e2_${cfg.interiorId}",
            kind = cfg.eastTrapKind,
            name = trapLabel(cfg.eastTrapKind),
            x = 18.0,
            y = 18.0,
            hp = 999.0,
            maxHp = 999.0,
            biome = cfg.biome,
            blocksMovement = false,
            interiorId = cfg.interiorId,
            trapCycleSec = 3.2,
            trapOffsetSec = 2.1,
            trapDamage = cfg.trapDamage,
        ),
    )

    // 4. Cracked Hidden Wall + Secret Treasure Alcove
    val wallX = if (cfg.secretOnEast) 21.0 else 3.0
    val chestX = if (cfg.secretOnEast) 23.0 else 1.0
    val veinX = if (cfg.secretOnEast) 23.0 else 1.0
    val torchX = if (cfg.secretOnEast) 22.0 else 2.0
    val secretResHp = if (cfg.secretOreKind == NodeKind.HERB_PATCH) 15.0 else 70.0
    nodes += listOf(
        WorldNode(
            id = "cracked_wall_${cfg.interiorId}",
            kind = NodeKind.CRACKED_WALL,
            name = "Cracked Masonry Wall",
            x = wallX,
            y = 17.0,
            hp = 24.0,
            maxHp = 24.0,
            biome = cfg.biome,
            blocksMovement = true,
            interiorId = cfg.interiorId,
        ),
        WorldNode(
            id = "chest_secret_alcove_${cfg.interiorId}",
            kind = NodeKind.TREASURE_CHEST,
            name = "Hidden Alcove Coffer",
            x = chestX,
            y = 17.0,
            hp = 1.0,
            maxHp = 1.0,
            biome = cfg.biome,
            blocksMovement = true,
            interiorId = cfg.interiorId,
            lockDifficulty = 2,
        ),
        WorldNode(
            id = "res_secret_alcove_${cfg.interiorId}",
            kind = cfg.secretOreKind,
            name = cfg.secretOreName,
            x = veinX,
            y = 18.0,
            hp = secretResHp,
            maxHp = secretResHp,
            biome = cfg.biome,
            blocksMovement = cfg.secretOreKind != NodeKind.HERB_PATCH,
            interiorId = cfg.interiorId,
        ),
        WorldNode(
            id = "torch_secret_alcove_${cfg.interiorId}",
            kind = NodeKind.LANTERN,
            name = "Alcove Sconce",
            x = torchX,
            y = 16.0,
            hp = 999.0,
            maxHp = 999.0,
            biome = cfg.biome,
            blocksMovement = true,
            interiorId = cfg.interiorId,
        ),
    )

    // 5. Boss-Sealed Inner Sanctum Gate at (12, 6)
    nodes += WorldNode(
        id = "gate_sanctum_${cfg.interiorId}",
        kind = NodeKind.DUNGEON_GATE,
        name = "Boss-Sealed Sanctum Gate",
        x = 12.0,
        y = 6.0,
        hp = 999.0,
        maxHp = 999.0,
        biome = cfg.biome,
        blocksMovement = true,
        interiorId = cfg.interiorId,
        requiresBossId = cfg.bossId,
    )

    // 6. Inner Sanctum Rewards (Relic Chest, Saga Tablet, Rare Resource, Braziers)
    val sanctumResHp = if (cfg.sanctumResourceKind == NodeKind.HERB_PATCH) 15.0 else 75.0
    nodes += listOf(
        WorldNode(
            id = cfg.bossChestId,
            kind = NodeKind.TREASURE_CHEST,
            name = cfg.bossChestName,
            x = 12.0,
            y = 2.0,
            hp = 1.0,
            maxHp = 1.0,
            biome = cfg.biome,
            blocksMovement = true,
            interiorId = cfg.interiorId,
            lockDifficulty = 0,
            relicLootId = cfg.relicLootId,
        ),
        WorldNode(
            id = "lectern_sanctum_${cfg.interiorId}",
            kind = NodeKind.LORE_LECTERN,
            name = cfg.sanctumLoreTitle,
            x = 9.0,
            y = 3.0,
            hp = 999.0,
            maxHp = 999.0,
            biome = cfg.biome,
            blocksMovement = true,
            interiorId = cfg.interiorId,
            loreBookId = cfg.sanctumLoreBookId,
        ),
        WorldNode(
            id = "res_sanctum_${cfg.interiorId}",
            kind = cfg.sanctumResourceKind,
            name = cfg.sanctumResourceName,
            x = 15.0,
            y = 3.0,
            hp = sanctumResHp,
            maxHp = sanctumResHp,
            biome = cfg.biome,
            blocksMovement = cfg.sanctumResourceKind != NodeKind.HERB_PATCH,
            interiorId = cfg.interiorId,
        ),
        WorldNode(
            id = "brazier_sanctum_l_${cfg.interiorId}",
            kind = NodeKind.LANTERN,
            name = "Sanctum Brazier",
            x = 8.0,
            y = 5.0,
            hp = 999.0,
            maxHp = 999.0,
            biome = cfg.biome,
            blocksMovement = true,
            interiorId = cfg.interiorId,
        ),
        WorldNode(
            id = "brazier_sanctum_r_${cfg.interiorId}",
            kind = NodeKind.LANTERN,
            name = "Sanctum Brazier",
            x = 16.0,
            y = 5.0,
            hp = 999.0,
            maxHp = 999.0,
            biome = cfg.biome,
            blocksMovement = true,
            interiorId = cfg.interiorId,
        ),
        // Arena framing torches
        WorldNode(
            id = "brazier_arena_l_${cfg.interiorId}",
            kind = NodeKind.LANTERN,
            name = "Arena Torch",
            x = 6.0,
            y = 13.0,
            hp = 999.0,
            maxHp = 999.0,
            biome = cfg.biome,
            blocksMovement = true,
            interiorId = cfg.interiorId,
        ),
        WorldNode(
            id = "brazier_arena_r_${cfg.interiorId}",
            kind = NodeKind.LANTERN,
            name = "Arena Torch",
            x = 18.0,
            y = 13.0,
            hp = 999.0,
            maxHp = 999.0,
            biome = cfg.biome,
            blocksMovement = true,
            interiorId = cfg.interiorId,
        ),
    )
}
