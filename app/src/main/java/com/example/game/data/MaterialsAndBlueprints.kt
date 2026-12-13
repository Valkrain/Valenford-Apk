package com.example.game.data

import com.example.game.model.*
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

val MATERIALS: Map<MaterialId, MaterialDef> = mapOf(
    MaterialId.OAK to MaterialDef(MaterialId.OAK, "Oak Timber", 1, "#8d5b34", "#b87d4b", "#5c381c", 2, 2, 45, 1.0, 0.0),
    MaterialId.YEW to MaterialDef(MaterialId.YEW, "Yew Heartwood", 3, "#6d3c2c", "#9e5840", "#452217", 6, 5, 70, 1.8, 35.0),
    MaterialId.LEATHER to MaterialDef(MaterialId.LEATHER, "Cured Hide", 1, "#7a4928", "#a6683c", "#4d2b15", 0, 3, 55, 1.1, 0.0),
    MaterialId.COPPER to MaterialDef(MaterialId.COPPER, "Copper", 1, "#c26b3d", "#e69463", "#7d3f1f", 4, 4, 60, 1.2, 0.0),
    MaterialId.IRON to MaterialDef(MaterialId.IRON, "Iron", 2, "#8d96a3", "#c4cdd9", "#545b66", 7, 7, 85, 1.6, 20.0),
    MaterialId.STEEL to MaterialDef(MaterialId.STEEL, "Tempered Steel", 3, "#a6b8cc", "#e1ebf5", "#5a6b7d", 11, 11, 110, 2.4, 45.0),
    MaterialId.MITHRIL to MaterialDef(MaterialId.MITHRIL, "Mithril", 4, "#5ea4c7", "#a8e2ff", "#31627d", 16, 15, 145, 3.8, 65.0),
    MaterialId.OBSIDIAN to MaterialDef(MaterialId.OBSIDIAN, "Volcanic Obsidian", 5, "#3a2d4d", "#8b68bd", "#1b1426", 21, 19, 175, 5.2, 80.0),
)

val MATERIAL_TO_RESOURCE_ID: Map<MaterialId, String> = mapOf(
    MaterialId.OAK to "oak_timber",
    MaterialId.YEW to "yew_timber",
    MaterialId.LEATHER to "cured_hide",
    MaterialId.COPPER to "copper_ingot",
    MaterialId.IRON to "iron_ingot",
    MaterialId.STEEL to "steel_ingot",
    MaterialId.MITHRIL to "mithril_ingot",
    MaterialId.OBSIDIAN to "obsidian_shard",
)

data class ForgeBlueprintDef(
    val archetype: ItemArchetype,
    val name: String,
    val slot: EquipSlot,
    val craftSkill: SkillId,
    val allowedMaterials: List<MaterialId>,
    val costQty: Int,
    val secondaryRes: Triple<String, String, Int>? = null, // templateId, name, qty
    val baseDamage: Int,
    val baseArmor: Int,
    val baseValue: Int,
    val speedMod: Double,
    val critBonus: Double,
    val magicBonus: Int,
    val description: String,
)

val FORGE_BLUEPRINTS: List<ForgeBlueprintDef> = listOf(
    ForgeBlueprintDef(ItemArchetype.DAGGER, "Dirk Dagger", EquipSlot.WEAPON, SkillId.BLACKSMITHING, listOf(MaterialId.COPPER, MaterialId.IRON, MaterialId.STEEL, MaterialId.MITHRIL, MaterialId.OBSIDIAN), 2, null, 7, 0, 28, 1.25, 0.14, 0, "Swift close-quarters blade with high critical strike potential."),
    ForgeBlueprintDef(ItemArchetype.SHORTSWORD, "Shortsword", EquipSlot.WEAPON, SkillId.BLACKSMITHING, listOf(MaterialId.COPPER, MaterialId.IRON, MaterialId.STEEL, MaterialId.MITHRIL, MaterialId.OBSIDIAN), 3, null, 10, 0, 42, 1.1, 0.08, 0, "Balanced single-handed blade favored by Valenford militia."),
    ForgeBlueprintDef(ItemArchetype.BROADSWORD, "Broadsword", EquipSlot.WEAPON, SkillId.BLACKSMITHING, listOf(MaterialId.COPPER, MaterialId.IRON, MaterialId.STEEL, MaterialId.MITHRIL, MaterialId.OBSIDIAN), 4, Triple("cured_hide", "Cured Hide", 1), 14, 1, 64, 1.0, 0.06, 0, "Wide-bladed knightly sword built for sustained melee."),
    ForgeBlueprintDef(ItemArchetype.BATTLEAXE, "Battleaxe", EquipSlot.WEAPON, SkillId.BLACKSMITHING, listOf(MaterialId.COPPER, MaterialId.IRON, MaterialId.STEEL, MaterialId.MITHRIL, MaterialId.OBSIDIAN), 5, Triple("oak_timber", "Oak Timber", 2), 18, 0, 78, 0.86, 0.11, 0, "Heavy cleaving axe capable of shattering bandit shields."),
    ForgeBlueprintDef(ItemArchetype.GREATSWORD, "Greatsword", EquipSlot.WEAPON, SkillId.BLACKSMITHING, listOf(MaterialId.IRON, MaterialId.STEEL, MaterialId.MITHRIL, MaterialId.OBSIDIAN), 6, Triple("cured_hide", "Cured Hide", 2), 22, 2, 110, 0.78, 0.12, 0, "Two-handed colossus of the forge with sweeping reach."),
    ForgeBlueprintDef(ItemArchetype.SPEAR, "War Spear", EquipSlot.WEAPON, SkillId.BLACKSMITHING, listOf(MaterialId.COPPER, MaterialId.IRON, MaterialId.STEEL, MaterialId.MITHRIL, MaterialId.OBSIDIAN), 4, Triple("oak_timber", "Oak Timber", 2), 14, 1, 66, 1.04, 0.10, 0, "Long-reach polearm built for piercing thrusts and Phalanx Skewer lunges."),
    ForgeBlueprintDef(ItemArchetype.WARHAMMER, "Siege Warhammer", EquipSlot.WEAPON, SkillId.BLACKSMITHING, listOf(MaterialId.COPPER, MaterialId.IRON, MaterialId.STEEL, MaterialId.MITHRIL, MaterialId.OBSIDIAN), 6, Triple("oak_timber", "Oak Timber", 2), 21, 1, 98, 0.80, 0.08, 0, "Crushing maul that shatters shields, sunders armor, and unleashes Earthshaker Slams."),
    ForgeBlueprintDef(ItemArchetype.WARSTAFF, "Arcane Staff", EquipSlot.WEAPON, SkillId.TAILORING, listOf(MaterialId.OAK, MaterialId.YEW, MaterialId.MITHRIL, MaterialId.OBSIDIAN), 3, Triple("arcane_herb", "Moonleaf Herb", 2), 9, 0, 68, 1.0, 0.05, 14, "Mainhand Arcane Focus. Perk: +24% Elemental & Shadow Power · +25 Max Mana."),
    ForgeBlueprintDef(ItemArchetype.WAND, "Arcane Wand", EquipSlot.WEAPON, SkillId.TAILORING, listOf(MaterialId.OAK, MaterialId.YEW, MaterialId.MITHRIL, MaterialId.OBSIDIAN), 2, Triple("arcane_herb", "Moonleaf Herb", 1), 5, 0, 52, 1.18, 0.10, 11, "Mainhand Arcane Focus. Perk: -20% Spell Cooldown · +15% Spell Crit."),
    ForgeBlueprintDef(ItemArchetype.ARCANE_ORB, "Crystal Orb", EquipSlot.WEAPON, SkillId.TINKERING, listOf(MaterialId.COPPER, MaterialId.IRON, MaterialId.MITHRIL, MaterialId.OBSIDIAN), 2, Triple("arcane_herb", "Moonleaf Herb", 2), 4, 1, 64, 1.06, 0.06, 13, "Mainhand Arcane Focus. Perk: -18% Mana Cost · +15% AoE & Chain Reach."),
    ForgeBlueprintDef(ItemArchetype.SCEPTER, "Runed Scepter", EquipSlot.WEAPON, SkillId.BLACKSMITHING, listOf(MaterialId.COPPER, MaterialId.IRON, MaterialId.STEEL, MaterialId.MITHRIL, MaterialId.OBSIDIAN), 3, Triple("arcane_herb", "Moonleaf Herb", 2), 8, 2, 72, 1.03, 0.06, 13, "Mainhand Arcane Focus. Perk: +18% Light & Utility Power · +12% Reagent Save."),
    ForgeBlueprintDef(ItemArchetype.BOW, "Recurve Bow", EquipSlot.WEAPON, SkillId.TAILORING, listOf(MaterialId.OAK, MaterialId.YEW, MaterialId.MITHRIL, MaterialId.OBSIDIAN), 3, Triple("cured_hide", "Cured Hide", 2), 12, 0, 56, 1.06, 0.10, 0, "Laminated recurve hunting bow with timed Sweet-Spot draw crits and Hunter's Volley."),
    ForgeBlueprintDef(ItemArchetype.CROSSBOW, "Arbalest Crossbow", EquipSlot.WEAPON, SkillId.TINKERING, listOf(MaterialId.OAK, MaterialId.YEW, MaterialId.IRON, MaterialId.STEEL, MaterialId.MITHRIL, MaterialId.OBSIDIAN), 4, Triple("iron_ingot", "Iron Ingot", 2), 17, 0, 76, 0.88, 0.12, 0, "Heavy geared arbalest firing armor-piercing bolts and shield-breaking Siege Bolts."),
    ForgeBlueprintDef(ItemArchetype.JERKIN, "Reinforced Jerkin", EquipSlot.CHEST, SkillId.TAILORING, listOf(MaterialId.LEATHER, MaterialId.COPPER, MaterialId.IRON), 4, null, 0, 7, 48, 1.05, 0.03, 0, "Supple torso armor offering agility and solid protection."),
    ForgeBlueprintDef(ItemArchetype.HAUBERK, "Chain Hauberk", EquipSlot.CHEST, SkillId.BLACKSMITHING, listOf(MaterialId.COPPER, MaterialId.IRON, MaterialId.STEEL, MaterialId.MITHRIL), 5, null, 0, 11, 82, 1.0, 0.0, 0, "Interlocking rings forged to deflect slashing blows."),
    ForgeBlueprintDef(ItemArchetype.PLATE, "Cuirass Plate", EquipSlot.CHEST, SkillId.BLACKSMITHING, listOf(MaterialId.IRON, MaterialId.STEEL, MaterialId.MITHRIL, MaterialId.OBSIDIAN), 7, Triple("cured_hide", "Cured Hide", 2), 0, 17, 130, 0.94, 0.0, 0, "Articulated full-chest armor prized by seasoned knights."),
    ForgeBlueprintDef(ItemArchetype.HOOD, "Ranger Hood", EquipSlot.HEAD, SkillId.TAILORING, listOf(MaterialId.LEATHER, MaterialId.OAK, MaterialId.YEW, MaterialId.MITHRIL), 2, null, 0, 3, 26, 1.03, 0.02, 3, "Stitched traveling cowl that keeps keen sight and nimble footing."),
    ForgeBlueprintDef(ItemArchetype.IRONHELM, "Nasal Helm", EquipSlot.HEAD, SkillId.BLACKSMITHING, listOf(MaterialId.COPPER, MaterialId.IRON, MaterialId.STEEL, MaterialId.MITHRIL), 3, null, 0, 5, 40, 1.0, 0.0, 0, "Open-faced helm guarding brow and crown without obscuring sight."),
    ForgeBlueprintDef(ItemArchetype.GREATHELM, "Visored Greathelm", EquipSlot.HEAD, SkillId.BLACKSMITHING, listOf(MaterialId.IRON, MaterialId.STEEL, MaterialId.MITHRIL, MaterialId.OBSIDIAN), 4, null, 0, 9, 74, 1.0, 0.0, 0, "Enclosed knightly helm built to turn aside heavy strikes."),
    ForgeBlueprintDef(ItemArchetype.CROWNEDHELM, "Sovereign Crowned Helm", EquipSlot.HEAD, SkillId.BLACKSMITHING, listOf(MaterialId.STEEL, MaterialId.MITHRIL, MaterialId.OBSIDIAN), 5, Triple("arcane_herb", "Moonleaf Herb", 1), 2, 12, 125, 1.0, 0.04, 5, "Masterwork war-crown etched with ancient guild wards."),
    ForgeBlueprintDef(ItemArchetype.LEATHER_GREAVES, "Ranger Greaves", EquipSlot.LEGS, SkillId.TAILORING, listOf(MaterialId.LEATHER, MaterialId.OAK, MaterialId.YEW, MaterialId.MITHRIL), 3, null, 0, 4, 34, 1.04, 0.01, 0, "Reinforced thigh guards and supple boots built for long marches."),
    ForgeBlueprintDef(ItemArchetype.CHAIN_LEGGINGS, "Chain Leggings", EquipSlot.LEGS, SkillId.BLACKSMITHING, listOf(MaterialId.COPPER, MaterialId.IRON, MaterialId.STEEL, MaterialId.MITHRIL), 4, null, 0, 7, 58, 1.0, 0.0, 0, "Riveted mail chausses protecting knee and shin in melee."),
    ForgeBlueprintDef(ItemArchetype.PLATE_GREAVES, "Plate Greaves", EquipSlot.LEGS, SkillId.BLACKSMITHING, listOf(MaterialId.IRON, MaterialId.STEEL, MaterialId.MITHRIL, MaterialId.OBSIDIAN), 5, Triple("cured_hide", "Cured Hide", 1), 0, 11, 96, 0.96, 0.0, 0, "Articulated steel-shod greaves anchored with leather straps."),
    ForgeBlueprintDef(ItemArchetype.BRACERS, "Studded Vambraces", EquipSlot.ARMS, SkillId.TAILORING, listOf(MaterialId.LEATHER, MaterialId.COPPER, MaterialId.IRON, MaterialId.MITHRIL), 2, null, 1, 3, 28, 1.02, 0.02, 0, "Fitted forearm guards that steady strikes and quicken parries."),
    ForgeBlueprintDef(ItemArchetype.CHAIN_GLOVES, "Mail Gauntlets", EquipSlot.ARMS, SkillId.BLACKSMITHING, listOf(MaterialId.COPPER, MaterialId.IRON, MaterialId.STEEL, MaterialId.MITHRIL), 3, null, 2, 5, 48, 1.0, 0.02, 0, "Linked mail cuffs and knuckle guards for steady weapon grip."),
    ForgeBlueprintDef(ItemArchetype.PLATE_GAUNTLETS, "Crusader Gauntlets", EquipSlot.ARMS, SkillId.BLACKSMITHING, listOf(MaterialId.IRON, MaterialId.STEEL, MaterialId.MITHRIL, MaterialId.OBSIDIAN), 4, null, 3, 8, 82, 0.98, 0.03, 0, "Fluted steel gauntlets adding crushing weight to every swing."),
    ForgeBlueprintDef(ItemArchetype.BUCKLER, "Oak Buckler", EquipSlot.OFFHAND, SkillId.TAILORING, listOf(MaterialId.OAK, MaterialId.YEW, MaterialId.COPPER, MaterialId.IRON), 3, null, 0, 5, 35, 1.05, 0.0, 0, "Compact round shield ideal for brisk parries."),
    ForgeBlueprintDef(ItemArchetype.KITESHIELD, "Kite Shield", EquipSlot.OFFHAND, SkillId.BLACKSMITHING, listOf(MaterialId.COPPER, MaterialId.IRON, MaterialId.STEEL, MaterialId.MITHRIL, MaterialId.OBSIDIAN), 4, Triple("oak_timber", "Oak Timber", 1), 0, 9, 68, 1.0, 0.0, 0, "Teardrop infantry shield emblazoned with custom trim."),
    ForgeBlueprintDef(ItemArchetype.TOWERSHIELD, "Bulwark Tower Shield", EquipSlot.OFFHAND, SkillId.BLACKSMITHING, listOf(MaterialId.IRON, MaterialId.STEEL, MaterialId.MITHRIL, MaterialId.OBSIDIAN), 6, null, 0, 14, 112, 0.94, 0.0, 0, "Massive fortress shield capable of halting boss charges."),
    ForgeBlueprintDef(ItemArchetype.GRIMOIRE, "Arcane Grimoire", EquipSlot.WEAPON, SkillId.TAILORING, listOf(MaterialId.LEATHER, MaterialId.OAK, MaterialId.YEW, MaterialId.MITHRIL, MaterialId.OBSIDIAN), 2, Triple("arcane_herb", "Moonleaf Herb", 2), 4, 2, 62, 1.04, 0.04, 13, "Mainhand Arcane Focus (Tome). Perk: +15% Spell Power · +25% Reagent Save · +15% Magery XP."),
    ForgeBlueprintDef(ItemArchetype.PARRYBLADE, "Main-Gauche Dirk", EquipSlot.OFFHAND, SkillId.BLACKSMITHING, listOf(MaterialId.COPPER, MaterialId.IRON, MaterialId.STEEL, MaterialId.MITHRIL, MaterialId.OBSIDIAN), 2, null, 4, 3, 46, 1.04, 0.06, 0, "Offhand parrying dagger built to turn blades and punish openings."),
    ForgeBlueprintDef(ItemArchetype.FISHING_ROD, "Angler's Rod", EquipSlot.OFFHAND, SkillId.TAILORING, listOf(MaterialId.OAK, MaterialId.YEW, MaterialId.MITHRIL), 3, Triple("cured_hide", "Cured Hide", 1), 1, 1, 42, 1.04, 0.04, 2, "Balanced whip-flex fishing rod carved for deep waters. Boosts bite speed, fish tier odds, and sunken treasure finds when equipped or carried."),
    ForgeBlueprintDef(ItemArchetype.CLOAK, "Woven Mantle", EquipSlot.CLOAK, SkillId.TAILORING, listOf(MaterialId.LEATHER, MaterialId.OAK, MaterialId.YEW, MaterialId.MITHRIL), 3, null, 0, 3, 44, 1.05, 0.03, 6, "Dyed traveler cloak that bolsters stamina and arcane flow."),
    ForgeBlueprintDef(ItemArchetype.SIGNET_RING, "Guild Signet Ring", EquipSlot.RING, SkillId.BLACKSMITHING, listOf(MaterialId.COPPER, MaterialId.IRON, MaterialId.STEEL, MaterialId.MITHRIL, MaterialId.OBSIDIAN), 1, null, 2, 1, 38, 1.0, 0.04, 3, "Stamped artisan band honing precision and melee strikes."),
    ForgeBlueprintDef(ItemArchetype.GEM_RING, "Moonstone Ring", EquipSlot.RING, SkillId.TAILORING, listOf(MaterialId.COPPER, MaterialId.MITHRIL, MaterialId.OBSIDIAN), 1, Triple("arcane_herb", "Moonleaf Herb", 1), 0, 1, 48, 1.0, 0.03, 7, "Silver-filigree band inset with an arcane-resonant stone."),
    ForgeBlueprintDef(ItemArchetype.CUFF_BRACELET, "Engraved Wrist Cuff", EquipSlot.BRACELET, SkillId.BLACKSMITHING, listOf(MaterialId.COPPER, MaterialId.IRON, MaterialId.STEEL, MaterialId.MITHRIL, MaterialId.OBSIDIAN), 2, null, 2, 2, 44, 1.03, 0.03, 2, "Balanced wrist cuff that steadies swordplay and footwork."),
    ForgeBlueprintDef(ItemArchetype.RUNED_BANGLE, "Warded Bangle", EquipSlot.BRACELET, SkillId.TAILORING, listOf(MaterialId.OAK, MaterialId.YEW, MaterialId.MITHRIL, MaterialId.OBSIDIAN), 2, Triple("arcane_herb", "Moonleaf Herb", 1), 0, 2, 52, 1.03, 0.02, 6, "Carved charm bracelet etched with protective sigils."),
    ForgeBlueprintDef(ItemArchetype.PENDANT, "Talisman Pendant", EquipSlot.NECKLACE, SkillId.BLACKSMITHING, listOf(MaterialId.COPPER, MaterialId.IRON, MaterialId.STEEL, MaterialId.MITHRIL, MaterialId.OBSIDIAN), 2, Triple("cured_hide", "Cured Hide", 1), 1, 3, 50, 1.0, 0.03, 5, "Heavy medallion hung on cord to guard the heart and focus spirit."),
    ForgeBlueprintDef(ItemArchetype.AMULET, "Archmage Amulet", EquipSlot.NECKLACE, SkillId.TAILORING, listOf(MaterialId.YEW, MaterialId.MITHRIL, MaterialId.OBSIDIAN), 1, Triple("arcane_herb", "Moonleaf Herb", 2), 0, 2, 74, 1.01, 0.02, 11, "Channeling jewel suspended on fine chain to empower spellcraft."),
)

data class RareBlueprintDiscoveryDef(
    val blueprintId: String,
    val title: String,
    val blueprint: ForgeBlueprintDef,
)

val RARE_DISCOVERY_BLUEPRINTS: List<RareBlueprintDiscoveryDef> = listOf(
    RareBlueprintDiscoveryDef(
        blueprintId = "rare_bp_runeblade",
        title = "Scroll of the Runeforged Sabre",
        blueprint = ForgeBlueprintDef(
            ItemArchetype.BROADSWORD, "Runeforged Sabre", EquipSlot.WEAPON, SkillId.BLACKSMITHING,
            listOf(MaterialId.IRON, MaterialId.STEEL, MaterialId.MITHRIL, MaterialId.OBSIDIAN), 4,
            Triple("gem_ruby", "Blood Ruby", 1), 18, 2, 118, 1.08, 0.12, 8,
            "Rare Blueprint: Balanced duelist saber inlaid with ruby runes for keen critical strikes & spell resonance.",
        ),
    ),
    RareBlueprintDiscoveryDef(
        blueprintId = "rare_bp_shadowcloak",
        title = "Pattern of the Nightveil Cloak",
        blueprint = ForgeBlueprintDef(
            ItemArchetype.CLOAK, "Nightveil Mantle", EquipSlot.CLOAK, SkillId.TAILORING,
            listOf(MaterialId.LEATHER, MaterialId.YEW, MaterialId.MITHRIL), 3,
            Triple("gem_jade", "Forest Jade", 1), 2, 6, 98, 1.08, 0.08, 10,
            "Rare Blueprint: Whisper-quiet cloak woven for ambush mobility and critical precision.",
        ),
    ),
    RareBlueprintDiscoveryDef(
        blueprintId = "rare_bp_clockwork_arbalest",
        title = "Schematic: Clockwork Arbalest",
        blueprint = ForgeBlueprintDef(
            ItemArchetype.CROSSBOW, "Clockwork Arbalest", EquipSlot.WEAPON, SkillId.TINKERING,
            listOf(MaterialId.STEEL, MaterialId.MITHRIL, MaterialId.OBSIDIAN), 4,
            Triple("gem_sunstone", "Caldera Sunstone", 1), 23, 0, 145, 0.96, 0.15, 4,
            "Rare Blueprint: Geared repeater arbalest with sunstone sights and heavy armor penetration.",
        ),
    ),
    RareBlueprintDiscoveryDef(
        blueprintId = "rare_bp_astral_grimoire",
        title = "Codex of the Astral Grimoire",
        blueprint = ForgeBlueprintDef(
            ItemArchetype.GRIMOIRE, "Astral Grimoire", EquipSlot.WEAPON, SkillId.RUNECRAFT,
            listOf(MaterialId.YEW, MaterialId.MITHRIL, MaterialId.OBSIDIAN), 2,
            Triple("gem_opal", "Arcane Fire Opal", 1), 5, 3, 148, 1.08, 0.09, 20,
            "Rare Blueprint: Luminous focus bound in opal filigree for devastating spellcraft.",
        ),
    ),
)

fun getAvailableForgeBlueprints(player: PlayerState): List<ForgeBlueprintDef> {
    val rareUnlocked = RARE_DISCOVERY_BLUEPRINTS
        .filter { it.blueprintId in player.discoveredBlueprints }
        .map { it.blueprint }
    return FORGE_BLUEPRINTS + rareUnlocked
}

data class ItemAugmentBonuses(
    val damageBonus: Int = 0,
    val armorBonus: Int = 0,
    val magicBonus: Int = 0,
    val critBonus: Double = 0.0,
    val speedBonus: Double = 0.0,
    val maxHpBonus: Int = 0,
    val maxMpBonus: Int = 0,
    val maxStamBonus: Int = 0,
    val mpRegenBonus: Double = 0.0,
    val undeadDamageMultBonus: Double = 0.0,
)

fun getItemAugmentBonuses(item: GameItem?, runecraftSkill: Double = 0.0): ItemAugmentBonuses {
    if (item == null) return ItemAugmentBonuses()
    var dmg = 0
    var armor = 0
    var magic = 0
    var crit = 0.0
    var speed = 0.0
    var hp = 0
    var mp = 0
    var stam = 0
    var mpRegen = 0.0
    var undeadBonus = 0.0

    val gemScale = if (runecraftSkill >= 25.0) 1.15 else 1.0
    for (gemId in item.embeddedGems) {
        when (gemId) {
            "gem_garnet" -> {
                dmg += (3 * gemScale).roundToInt()
                crit += 0.03 * gemScale
            }
            "gem_jade" -> {
                speed += 0.04 * gemScale
                stam += (15 * gemScale).roundToInt()
            }
            "gem_sapphire" -> {
                magic += (5 * gemScale).roundToInt()
                mp += (15 * gemScale).roundToInt()
            }
            "gem_ruby" -> {
                dmg += (4 * gemScale).roundToInt()
                hp += (18 * gemScale).roundToInt()
            }
            "gem_sunstone" -> {
                dmg += (4 * gemScale).roundToInt()
                magic += (4 * gemScale).roundToInt()
                crit += 0.02 * gemScale
            }
            "gem_amethyst" -> {
                magic += (7 * gemScale).roundToInt()
                mp += (20 * gemScale).roundToInt()
                mpRegen += 0.10 * gemScale
            }
            "gem_opal" -> {
                magic += (6 * gemScale).roundToInt()
                crit += 0.03 * gemScale
                mp += (20 * gemScale).roundToInt()
            }
            "amber_resin" -> {
                armor += (3 * gemScale).roundToInt()
                stam += (12 * gemScale).roundToInt()
            }
            "dewdrop_pearl" -> {
                armor += (4 * gemScale).roundToInt()
                hp += (12 * gemScale).roundToInt()
                mpRegen += 0.10 * gemScale
            }
        }
    }

    when (item.liningId) {
        "lining_shadowweave" -> {
            crit += 0.06
            speed += 0.05
        }
        "lining_stormpelt" -> {
            armor += 4
            hp += 15
        }
        "lining_runesilk" -> {
            magic += 10
            mp += 15
            mpRegen += 0.15
        }
    }

    when (item.quenchedElement) {
        "Fire" -> dmg += 5
        "Frost" -> dmg += 4
        "Venom" -> dmg += 4
        "Silver" -> {
            dmg += 5
            undeadBonus += 0.35
        }
        "Aether" -> magic += 6
    }

    return ItemAugmentBonuses(
        damageBonus = dmg,
        armorBonus = armor,
        magicBonus = magic,
        critBonus = crit,
        speedBonus = speed,
        maxHpBonus = hp,
        maxMpBonus = mp,
        maxStamBonus = stam,
        mpRegenBonus = mpRegen,
        undeadDamageMultBonus = undeadBonus,
    )
}

fun getPlayerEquippedAugmentTotals(player: PlayerState): ItemAugmentBonuses {
    val rc = player.skills[SkillId.RUNECRAFT] ?: 0.0
    val tail = player.skills[SkillId.TAILORING] ?: 0.0
    val bs = player.skills[SkillId.BLACKSMITHING] ?: 0.0
    var dmg = 0
    var armor = 0
    var magic = 0
    var crit = 0.0
    var speed = 0.0
    var hp = 0
    var mp = 0
    var stam = 0
    var mpRegen = 0.0
    var undeadBonus = 0.0

    for (item in player.equipment.values) {
        val b = getItemAugmentBonuses(item, rc)
        val quenchMult = if (bs >= 25.0 && item.quenchedElement != null) 1.25 else 1.0
        val liningMult = if (tail >= 25.0 && item.liningId != null) 1.15 else 1.0
        dmg += ((b.damageBonus) * quenchMult).roundToInt()
        armor += ((b.armorBonus) * liningMult).roundToInt()
        magic += b.magicBonus
        crit += b.critBonus
        speed += b.speedBonus
        hp += b.maxHpBonus
        mp += b.maxMpBonus
        stam += b.maxStamBonus
        mpRegen += b.mpRegenBonus
        undeadBonus += b.undeadDamageMultBonus
    }
    if (tail >= 100.0) {
        speed += 0.05
    }
    if (rc >= 100.0) {
        magic += 6
    }
    return ItemAugmentBonuses(dmg, armor, magic, crit, speed, hp, mp, stam, mpRegen, undeadBonus)
}

data class VisualStyleOption(val id: VisualStyle, val name: String, val desc: String)
val VISUAL_STYLES: List<VisualStyleOption> = listOf(
    VisualStyleOption(VisualStyle.CLASSIC, "Classic", "Clean traditional guild silhouette"),
    VisualStyleOption(VisualStyle.SERRATED, "Serrated", "Notched edge & rugged plates (+2% Crit)"),
    VisualStyleOption(VisualStyle.CRESCENT, "Crescent", "Curved hooked profile (+2 Damage)"),
    VisualStyleOption(VisualStyle.RUNED, "Runed", "Etched arcane channels (+3 Magery)"),
)

data class TrimStyleOption(val id: TrimStyle, val name: String, val colorHex: String)
val TRIM_STYLES: List<TrimStyleOption> = listOf(
    TrimStyleOption(TrimStyle.NONE, "Raw Finish", "#64748b"),
    TrimStyleOption(TrimStyle.BRASS, "Brass Studs", "#b48232"),
    TrimStyleOption(TrimStyle.GOLD, "Gold Filigree", "#e5b94c"),
    TrimStyleOption(TrimStyle.CRIMSON, "Crimson Enamel", "#b83232"),
    TrimStyleOption(TrimStyle.AZURE, "Azure Inlay", "#3b82c4"),
)

data class DyeOption(val name: String, val hex: String)
val DYE_PALETTE: List<DyeOption> = listOf(
    DyeOption("Guild Navy", "#28456c"),
    DyeOption("Crimson Guard", "#8f2929"),
    DyeOption("Forest Ranger", "#2d5c3b"),
    DyeOption("Royal Gold", "#b88b28"),
    DyeOption("Obsidian Ash", "#2e2c36"),
    DyeOption("Ivory Linen", "#c9c1b2"),
)

val SKIN_TONES = listOf("#f6d8c0", "#f2cbb0", "#dfb08c", "#c68c63", "#a66d46", "#8f5a38", "#6e4226", "#4a2b18")
val HAIR_COLORS = listOf("#1c1613", "#4a2e1b", "#6b4226", "#8c2d19", "#c65f28", "#d49b35", "#9ba3b0", "#e2e8f0")
val EYE_COLORS = listOf("#18181b", "#2563eb", "#059669", "#d97706", "#7c3aed", "#dc2626")

val HAIR_STYLE_OPTIONS: List<Pair<HairStyle, String>> = listOf(
    HairStyle.SHORT to "Cropped",
    HairStyle.SWEPT to "Wind-Swept",
    HairStyle.LONG to "Flowing",
    HairStyle.BRAID to "Braid",
    HairStyle.PONYTAIL to "Ponytail",
    HairStyle.TOPKNOT to "Topknot",
    HairStyle.MOHAWK to "Crest",
    HairStyle.CURLS to "Curls",
    HairStyle.TONSURE to "Tonsure",
    HairStyle.BALD to "Shaved",
)

val FACIAL_HAIR_OPTIONS: List<Pair<FacialHairStyle, String>> = listOf(
    FacialHairStyle.NONE to "Clean",
    FacialHairStyle.STUBBLE to "Stubble",
    FacialHairStyle.MUSTACHE to "Mustache",
    FacialHairStyle.GOATEE to "Goatee",
    FacialHairStyle.SHORT_BEARD to "Boxed Beard",
    FacialHairStyle.FULL_BEARD to "Long Beard",
    FacialHairStyle.BRAIDED_BEARD to "Twin-Braid",
)

data class ArchetypeBaseRange(
    val baselineMaterial: MaterialId,
    val minDmg: Pair<Int, Int>? = null,
    val maxDmg: Pair<Int, Int>? = null,
    val armor: Pair<Int, Int>? = null,
    val magic: Pair<Int, Int>? = null,
)

val ARCHETYPE_BASE_RANGES: Map<ItemArchetype, ArchetypeBaseRange> = mapOf(
    ItemArchetype.DAGGER to ArchetypeBaseRange(MaterialId.COPPER, 1 to 3, 4 to 6),
    ItemArchetype.SHORTSWORD to ArchetypeBaseRange(MaterialId.COPPER, 2 to 4, 5 to 8),
    ItemArchetype.BROADSWORD to ArchetypeBaseRange(MaterialId.COPPER, 3 to 5, 7 to 10, 1 to 2),
    ItemArchetype.BATTLEAXE to ArchetypeBaseRange(MaterialId.COPPER, 4 to 7, 9 to 13),
    ItemArchetype.GREATSWORD to ArchetypeBaseRange(MaterialId.IRON, 7 to 10, 14 to 18, 1 to 3),
    ItemArchetype.SPEAR to ArchetypeBaseRange(MaterialId.COPPER, 4 to 6, 8 to 12, 1 to 2),
    ItemArchetype.WARHAMMER to ArchetypeBaseRange(MaterialId.COPPER, 6 to 9, 13 to 17, 1 to 2),
    ItemArchetype.WARSTAFF to ArchetypeBaseRange(MaterialId.OAK, 2 to 4, 5 to 7, null, 7 to 10),
    ItemArchetype.WAND to ArchetypeBaseRange(MaterialId.OAK, 2 to 3, 4 to 6, null, 6 to 9),
    ItemArchetype.ARCANE_ORB to ArchetypeBaseRange(MaterialId.COPPER, 1 to 2, 3 to 5, 1 to 2, 7 to 10),
    ItemArchetype.SCEPTER to ArchetypeBaseRange(MaterialId.COPPER, 2 to 4, 5 to 8, 1 to 3, 7 to 10),
    ItemArchetype.BOW to ArchetypeBaseRange(MaterialId.OAK, 4 to 7, 9 to 13),
    ItemArchetype.CROSSBOW to ArchetypeBaseRange(MaterialId.OAK, 6 to 9, 13 to 17),
    ItemArchetype.TUNIC to ArchetypeBaseRange(MaterialId.LEATHER, null, null, 2 to 4, 2 to 4),
    ItemArchetype.JERKIN to ArchetypeBaseRange(MaterialId.LEATHER, null, null, 3 to 5),
    ItemArchetype.HAUBERK to ArchetypeBaseRange(MaterialId.COPPER, null, null, 5 to 7),
    ItemArchetype.PLATE to ArchetypeBaseRange(MaterialId.IRON, null, null, 9 to 12),
    ItemArchetype.CAP to ArchetypeBaseRange(MaterialId.LEATHER, null, null, 1 to 3),
    ItemArchetype.HOOD to ArchetypeBaseRange(MaterialId.LEATHER, null, null, 1 to 3, 1 to 3),
    ItemArchetype.IRONHELM to ArchetypeBaseRange(MaterialId.COPPER, null, null, 2 to 4),
    ItemArchetype.GREATHELM to ArchetypeBaseRange(MaterialId.IRON, null, null, 5 to 7),
    ItemArchetype.CROWNEDHELM to ArchetypeBaseRange(MaterialId.STEEL, 1 to 2, 2 to 4, 8 to 11, 3 to 5),
    ItemArchetype.TROUSERS to ArchetypeBaseRange(MaterialId.LEATHER, null, null, 2 to 4),
    ItemArchetype.LEATHER_GREAVES to ArchetypeBaseRange(MaterialId.LEATHER, null, null, 2 to 4),
    ItemArchetype.CHAIN_LEGGINGS to ArchetypeBaseRange(MaterialId.COPPER, null, null, 3 to 5),
    ItemArchetype.PLATE_GREAVES to ArchetypeBaseRange(MaterialId.IRON, null, null, 6 to 8),
    ItemArchetype.BRACERS to ArchetypeBaseRange(MaterialId.LEATHER, 1 to 1, 1 to 2, 1 to 3),
    ItemArchetype.CHAIN_GLOVES to ArchetypeBaseRange(MaterialId.COPPER, 1 to 2, 2 to 3, 2 to 4),
    ItemArchetype.PLATE_GAUNTLETS to ArchetypeBaseRange(MaterialId.IRON, 1 to 3, 3 to 5, 4 to 6),
    ItemArchetype.BUCKLER to ArchetypeBaseRange(MaterialId.OAK, null, null, 2 to 4),
    ItemArchetype.KITESHIELD to ArchetypeBaseRange(MaterialId.COPPER, null, null, 4 to 6),
    ItemArchetype.TOWERSHIELD to ArchetypeBaseRange(MaterialId.IRON, null, null, 8 to 11),
    ItemArchetype.GRIMOIRE to ArchetypeBaseRange(MaterialId.LEATHER, null, null, 1 to 2, 5 to 8),
    ItemArchetype.PARRYBLADE to ArchetypeBaseRange(MaterialId.COPPER, 1 to 2, 3 to 5, 1 to 3),
    ItemArchetype.FISHING_ROD to ArchetypeBaseRange(MaterialId.OAK, 1 to 2, 2 to 3, 1 to 2, 2 to 4),
    ItemArchetype.CLOAK to ArchetypeBaseRange(MaterialId.LEATHER, null, null, 1 to 3, 3 to 5),
    ItemArchetype.SIGNET_RING to ArchetypeBaseRange(MaterialId.COPPER, 1 to 2, 2 to 3, 1 to 2, 1 to 3),
    ItemArchetype.GEM_RING to ArchetypeBaseRange(MaterialId.COPPER, null, null, 1 to 2, 4 to 6),
    ItemArchetype.CUFF_BRACELET to ArchetypeBaseRange(MaterialId.COPPER, 1 to 2, 2 to 3, 1 to 3, 1 to 2),
    ItemArchetype.RUNED_BANGLE to ArchetypeBaseRange(MaterialId.OAK, null, null, 1 to 3, 3 to 5),
    ItemArchetype.PENDANT to ArchetypeBaseRange(MaterialId.COPPER, 1 to 1, 1 to 2, 1 to 3, 2 to 4),
    ItemArchetype.AMULET to ArchetypeBaseRange(MaterialId.YEW, null, null, 1 to 3, 6 to 9),
)

private data class MatOffset(val minDmg: Int, val maxDmg: Int, val armor: Int, val magic: Int)

private val MATERIAL_PROGRESSION_OFFSET: Map<MaterialId, MatOffset> = mapOf(
    MaterialId.OAK to MatOffset(0, 0, 0, 0),
    MaterialId.LEATHER to MatOffset(0, 0, 0, 0),
    MaterialId.COPPER to MatOffset(0, 0, 1, 0),
    MaterialId.IRON to MatOffset(2, 4, 3, 2),
    MaterialId.YEW to MatOffset(3, 5, 4, 4),
    MaterialId.STEEL to MatOffset(5, 8, 6, 5),
    MaterialId.MITHRIL to MatOffset(8, 13, 9, 8),
    MaterialId.OBSIDIAN to MatOffset(12, 18, 12, 11),
)

data class BlueprintAttributeRanges(
    val normalMinDmg: Pair<Int, Int>,
    val normalMaxDmg: Pair<Int, Int>,
    val normalArmor: Pair<Int, Int>,
    val normalMagic: Pair<Int, Int>,
    val superiorMinDmg: Pair<Int, Int>,
    val superiorMaxDmg: Pair<Int, Int>,
    val superiorArmor: Pair<Int, Int>,
    val superiorMagic: Pair<Int, Int>,
)

fun getBlueprintAttributeRanges(
    archetype: ItemArchetype,
    materialId: MaterialId,
    style: VisualStyle = VisualStyle.CLASSIC,
    tierSteps: Int = 1,
): BlueprintAttributeRanges {
    val spec = ARCHETYPE_BASE_RANGES[archetype] ?: ARCHETYPE_BASE_RANGES.getValue(ItemArchetype.DAGGER)
    val baseMatOff = MATERIAL_PROGRESSION_OFFSET.getValue(spec.baselineMaterial)
    val currMatOff = MATERIAL_PROGRESSION_OFFSET.getValue(materialId)

    val dMinDmg = max(0, currMatOff.minDmg - baseMatOff.minDmg) + (if (style == VisualStyle.CRESCENT) 1 else 0)
    val dMaxDmg = max(0, currMatOff.maxDmg - baseMatOff.maxDmg) + (if (style == VisualStyle.CRESCENT) 2 else 0)
    val dArmor = max(0, currMatOff.armor - baseMatOff.armor)
    val dMagic = max(0, currMatOff.magic - baseMatOff.magic) + (if (style == VisualStyle.RUNED) 2 else 0)

    val supStep = max(1, tierSteps)
    fun makeSupRange(norm: Pair<Int, Int>): Pair<Int, Int> {
        if (norm.second <= 0) return 0 to 0
        val spread = max(2, norm.second - norm.first)
        val lowBoost = max(1, floor(supStep * 0.6).toInt())
        val highBoost = max(2, spread + floor(supStep * 0.85).toInt())
        return (norm.second + lowBoost - 1) to (norm.second + highBoost)
    }

    val normalMinDmg = if (spec.minDmg != null) (spec.minDmg.first + dMinDmg) to (spec.minDmg.second + dMinDmg) else 0 to 0
    val normalMaxDmg = if (spec.maxDmg != null) (spec.maxDmg.first + dMaxDmg) to (spec.maxDmg.second + dMaxDmg) else 0 to 0
    val normalArmor = if (spec.armor != null) (spec.armor.first + dArmor) to (spec.armor.second + dArmor) else 0 to 0
    val normalMagic = if (spec.magic != null || style == VisualStyle.RUNED) {
        val lo = (spec.magic?.first ?: 1) + dMagic
        val hi = (spec.magic?.second ?: 2) + dMagic
        lo to hi
    } else 0 to 0

    return BlueprintAttributeRanges(
        normalMinDmg = normalMinDmg,
        normalMaxDmg = normalMaxDmg,
        normalArmor = normalArmor,
        normalMagic = normalMagic,
        superiorMinDmg = makeSupRange(normalMinDmg),
        superiorMaxDmg = makeSupRange(normalMaxDmg),
        superiorArmor = makeSupRange(normalArmor),
        superiorMagic = makeSupRange(normalMagic),
    )
}

data class CraftingMasteryOdds(
    val requiredSkill: Double,
    val skillLevel: Double,
    val overLevelPct: Int,
    val tierSteps: Int,
    val superiorChance: Double,
    val enchantChance: Double,
    val nextTierPct: Int,
    val nextTierSkillNeeded: Double,
)

fun getCraftingMasteryOdds(skillLevel: Double, requiredSkill: Double): CraftingMasteryOdds {
    val diff = max(0.0, skillLevel - requiredSkill)
    val stepSkillUnit = if (requiredSkill <= 0.0) {
        15.0
    } else {
        max(2.5, min(requiredSkill * 0.15, (100.0 - requiredSkill) / 4.0))
    }
    val relativeOverPct = (diff / stepSkillUnit) * 15.0
    val overLevelPct = max(diff, relativeOverPct)
    val tierSteps = floor((overLevelPct + 1e-6) / 15.0).toInt()
    val nextTierPct = (tierSteps + 1) * 15
    val nextTierSkillNeeded = min(100.0, (requiredSkill + ((tierSteps + 1) * stepSkillUnit)))

    val superiorChance = if (tierSteps <= 0) 0.0 else min(0.86, 0.22 + (tierSteps - 1) * 0.14)
    val enchantChance = if (tierSteps <= 1) 0.0 else min(0.62, 0.12 + (tierSteps - 2) * 0.10)

    return CraftingMasteryOdds(
        requiredSkill = requiredSkill,
        skillLevel = skillLevel,
        overLevelPct = overLevelPct.roundToInt(),
        tierSteps = tierSteps,
        superiorChance = superiorChance,
        enchantChance = enchantChance,
        nextTierPct = nextTierPct,
        nextTierSkillNeeded = (nextTierSkillNeeded * 10.0).roundToInt() / 10.0,
    )
}

val MINOR_WEAPON_ENCHANTMENTS: List<ItemEnchantment> = listOf(
    ItemEnchantment("keen_edge", "of Keen Edge", "+1 Min DMG, +2 Max DMG", minDmgBonus = 1, maxDmgBonus = 2),
    ItemEnchantment("sparks", "of Sparks", "+2 Max DMG, +2 Arcane", maxDmgBonus = 2, magicBonus = 2),
    ItemEnchantment("precision", "of Precision", "+3% Crit, +1 Min DMG", minDmgBonus = 1, critBonus = 0.03),
    ItemEnchantment("swiftness", "of Swiftness", "+5% ATK Speed, +1 Max DMG", maxDmgBonus = 1, speedBonus = 0.05),
    ItemEnchantment("frostbite", "of Frostbite", "+1–2 DMG, +3 Arcane", minDmgBonus = 1, maxDmgBonus = 2, magicBonus = 3),
)

val MINOR_ARMOR_ENCHANTMENTS: List<ItemEnchantment> = listOf(
    ItemEnchantment("reinforcement", "of Fortitude", "+2 Defense, +15 Durability", armorBonus = 2, durabilityBonus = 15),
    ItemEnchantment("warding", "of Warding", "+1 Defense, +3 Arcane", armorBonus = 1, magicBonus = 3),
    ItemEnchantment("wolf", "of the Wolf", "+1 Defense, +3% Crit", armorBonus = 1, critBonus = 0.03),
    ItemEnchantment("windstep", "of Windstep", "+3% Move Speed, +1 Defense", armorBonus = 1, speedBonus = 0.03),
    ItemEnchantment("starlight", "of Starlight", "+4 Arcane, +12 Durability", magicBonus = 4, durabilityBonus = 12),
)

private fun randRangeInt(minVal: Int, maxVal: Int): Int {
    val lo = min(minVal, maxVal)
    val hi = max(minVal, maxVal)
    return lo + Random.nextInt(hi - lo + 1)
}

data class RollCraftedResult(
    val item: GameItem,
    val isSuperior: Boolean,
    val enchantment: ItemEnchantment?,
    val odds: CraftingMasteryOdds,
    val ranges: BlueprintAttributeRanges,
)

fun rollCraftedEquipment(
    bp: ForgeBlueprintDef,
    materialId: MaterialId,
    style: VisualStyle,
    trim: TrimStyle,
    dyeColor: String,
    skillLevel: Double,
    crafterName: String,
    customName: String? = null,
    focus: ModularCraftFocus = ModularCraftFocus.BALANCED,
    masterworkBonusChance: Double = 0.0,
    extraSocketBonus: Int = 0,
): RollCraftedResult {
    val matDef = MATERIALS.getValue(materialId)
    val odds = getCraftingMasteryOdds(skillLevel, matDef.skillRequired)
    val ranges = getBlueprintAttributeRanges(bp.archetype, materialId, style, odds.tierSteps)

    val effectiveSuperiorChance = (odds.superiorChance + masterworkBonusChance).coerceAtMost(0.95)
    val isSuperior = effectiveSuperiorChance > 0.0 && Random.nextDouble() < effectiveSuperiorChance
    val hasEnchant = odds.enchantChance > 0.0 && Random.nextDouble() < odds.enchantChance

    val quality = if (isSuperior) {
        when {
            odds.tierSteps >= 4 && Random.nextDouble() < 0.35 -> QualityTier.LEGENDARY
            odds.tierSteps >= 2 && Random.nextDouble() < 0.55 -> QualityTier.MASTERWORK
            else -> QualityTier.FINE
        }
    } else QualityTier.STANDARD

    val minDmgPool = if (isSuperior) ranges.superiorMinDmg else ranges.normalMinDmg
    val maxDmgPool = if (isSuperior) ranges.superiorMaxDmg else ranges.normalMaxDmg
    val armorPool = if (isSuperior) ranges.superiorArmor else ranges.normalArmor
    val magicPool = if (isSuperior) ranges.superiorMagic else ranges.normalMagic

    var minDamage = if (maxDmgPool.second > 0) randRangeInt(minDmgPool.first, minDmgPool.second) else null
    var maxDamage = if (maxDmgPool.second > 0) randRangeInt(maxDmgPool.first, maxDmgPool.second) else null
    if (minDamage != null && maxDamage != null && maxDamage < minDamage + 1) {
        maxDamage = minDamage + 1
    }
    var armor = if (armorPool.second > 0) randRangeInt(armorPool.first, armorPool.second) else 0
    var magicBonus = if (magicPool.second > 0) randRangeInt(magicPool.first, magicPool.second) else 0
    var critBonus = bp.critBonus + (if (style == VisualStyle.SERRATED) 0.02 else 0.0)
    var speedMod = bp.speedMod
    var maxDur = (matDef.durabilityBase * (if (isSuperior) 1.25 else 1.0)).roundToInt()

    // Apply Modular Craft Focus stat budgeting
    when (focus) {
        ModularCraftFocus.KEEN_EDGE -> {
            if (minDamage != null && maxDamage != null) {
                minDamage = max(1, (minDamage * 1.15).roundToInt())
                maxDamage = max(minDamage + 1, (maxDamage * 1.15).roundToInt())
            }
            critBonus = ((critBonus + 0.04) * 1000.0).roundToInt() / 1000.0
            if (armor > 0) armor = max(0, (armor * 0.90).roundToInt())
        }
        ModularCraftFocus.REINFORCED -> {
            if (armor > 0) armor = max(1, (armor * 1.18).roundToInt())
            maxDur = (maxDur * 1.25).roundToInt()
            speedMod = ((max(0.68, speedMod - 0.04)) * 100.0).roundToInt() / 100.0
        }
        ModularCraftFocus.ARCANE_TUNED -> {
            magicBonus = if (magicBonus > 0) (magicBonus * 1.40).roundToInt() + 2 else 4
            if (minDamage != null && maxDamage != null) {
                minDamage = max(1, (minDamage * 0.90).roundToInt())
                maxDamage = max(minDamage + 1, (maxDamage * 0.90).roundToInt())
            }
        }
        ModularCraftFocus.BALANCED -> Unit
    }

    var enchantment: ItemEnchantment? = null
    if (hasEnchant) {
        val pool = if (bp.slot == EquipSlot.WEAPON || bp.archetype == ItemArchetype.PARRYBLADE) {
            MINOR_WEAPON_ENCHANTMENTS
        } else {
            MINOR_ARMOR_ENCHANTMENTS
        }
        enchantment = pool[Random.nextInt(pool.size)]
        if (enchantment.minDmgBonus != 0 && minDamage != null) minDamage += enchantment.minDmgBonus
        if (enchantment.maxDmgBonus != 0 && maxDamage != null) maxDamage += enchantment.maxDmgBonus
        armor += enchantment.armorBonus
        magicBonus += enchantment.magicBonus
        if (enchantment.critBonus != 0.0) critBonus = ((critBonus + enchantment.critBonus) * 1000.0).roundToInt() / 1000.0
        if (enchantment.speedBonus != 0.0) speedMod = ((speedMod + enchantment.speedBonus) * 100.0).roundToInt() / 100.0
        maxDur += enchantment.durabilityBonus
    }

    val baseSockets = when (quality) {
        QualityTier.LEGENDARY -> if (Random.nextDouble() < 0.6) 3 else 2
        QualityTier.MASTERWORK -> if (Random.nextDouble() < 0.55) 2 else 1
        QualityTier.FINE -> 1
        QualityTier.STANDARD -> if (Random.nextDouble() < 0.30) 1 else 0
    }
    val sockets = (baseSockets + extraSocketBonus).coerceIn(0, 3)

    val avgDamage = if (minDamage != null && maxDamage != null) ((minDamage + maxDamage) / 2.0).roundToInt() else 0
    val prefix = if (isSuperior) {
        if (quality == QualityTier.STANDARD) "Superior " else "Superior (${quality.wire}) "
    } else ""
    val focusTag = if (focus != ModularCraftFocus.BALANCED) " [${focus.label}]" else ""
    val suffix = if (enchantment != null) " ${enchantment.suffix}" else ""
    val defaultName = "${if (isSuperior) "Superior " else ""}${matDef.name} ${bp.name}$suffix"
    val valueMult = (if (isSuperior) 1.35 else 1.0) * (if (enchantment != null) 1.25 else 1.0) * (1.0 + sockets * 0.08)

    val statRollInfo = ItemStatRollInfo(
        normalMinDmg = if (ranges.normalMaxDmg.second > 0) ranges.normalMinDmg else null,
        normalMaxDmg = if (ranges.normalMaxDmg.second > 0) ranges.normalMaxDmg else null,
        normalArmor = if (ranges.normalArmor.second > 0) ranges.normalArmor else null,
        normalMagic = if (ranges.normalMagic.second > 0) ranges.normalMagic else null,
        overLevelPct = odds.overLevelPct,
        tierSteps = odds.tierSteps,
    )

    val forgedItem = GameItem(
        id = "forged_${System.currentTimeMillis()}_${Random.nextInt(1000, 9999)}",
        templateId = "custom_${bp.archetype.wire}_${materialId.wire}",
        name = customName?.trim()?.takeIf { it.isNotEmpty() } ?: defaultName,
        category = ItemCategory.EQUIPMENT,
        slot = bp.slot,
        stackable = false,
        quantity = 1,
        baseValue = (bp.baseValue * matDef.valueMult * valueMult).roundToInt(),
        description = "$prefix${bp.name} forged from ${matDef.name} (${style.wire}, ${trim.wire} trim)$focusTag${if (sockets > 0) " · ${sockets} Socket(s)" else ""}${if (enchantment != null) " · Enchanted: ${enchantment.label}" else ""}.",
        visuals = ItemVisuals(bp.archetype, materialId, style, trim, dyeColor),
        quality = quality,
        isSuperior = isSuperior,
        damage = avgDamage,
        minDamage = minDamage,
        maxDamage = maxDamage,
        armor = armor,
        critBonus = critBonus,
        magicBonus = magicBonus,
        speedMod = speedMod,
        durability = maxDur,
        maxDurability = maxDur,
        craftedBy = crafterName,
        enchantment = enchantment,
        statRollInfo = statRollInfo,
        sockets = sockets,
        craftFocus = focus.wire,
    )
    val finalItem = forgedItem.copy(weight = getItemUnitWeight(forgedItem))

    return RollCraftedResult(finalItem, isSuperior, enchantment, odds, ranges)
}

fun getItemDamageRange(item: GameItem?): Pair<Int, Int> {
    if (item == null) return 0 to 0
    if (item.minDamage != null && item.maxDamage != null && item.maxDamage > 0) {
        return item.minDamage to item.maxDamage
    }
    if (item.visuals != null) {
        val ranges = getBlueprintAttributeRanges(item.visuals.archetype, item.visuals.material, item.visuals.style)
        if (ranges.normalMaxDmg.second > 0) {
            return ranges.normalMinDmg.first to ranges.normalMaxDmg.second
        }
    }
    val d = item.damage ?: 0
    if (d > 0) {
        val lo = max(1, floor(d * 0.35).toInt())
        val hi = max(lo + 2, kotlin.math.ceil(d * 0.65).toInt())
        return lo to hi
    }
    return 0 to 0
}

fun calculateQuality(skillLevel: Double): Pair<QualityTier, Double> {
    val odds = getCraftingMasteryOdds(skillLevel, 0.0)
    if (odds.superiorChance > 0.0 && Random.nextDouble() < odds.superiorChance) {
        return when {
            odds.tierSteps >= 4 -> QualityTier.LEGENDARY to 1.35
            odds.tierSteps >= 2 -> QualityTier.MASTERWORK to 1.22
            else -> QualityTier.FINE to 1.15
        }
    }
    return QualityTier.STANDARD to 1.0
}

fun isItemWorn(item: GameItem?): Boolean {
    if (item == null || item.category != ItemCategory.EQUIPMENT) return false
    val maxD = item.maxDurability ?: return false
    return maxD > 0 && (item.durability ?: 1) <= 0
}

fun getItemEffectiveMultiplier(item: GameItem?): Double =
    if (isItemWorn(item)) 0.7 else 1.0

data class ItemComparisonDeltas(
    val hasEquipped: Boolean,
    val dmgDelta: Int,
    val armorDelta: Int,
    val magicDelta: Int,
    val critDeltaPct: Int,
    val weightDelta: Double,
)

fun getItemComparisonDeltas(candidate: GameItem, equipped: GameItem?): ItemComparisonDeltas? {
    if (candidate.category != ItemCategory.EQUIPMENT || candidate.slot == null || candidate.isUnidentified) return null
    val candMult = getItemEffectiveMultiplier(candidate)
    val candAug = getItemAugmentBonuses(candidate)
    val candDmg = (((candidate.damage ?: 0) + candAug.damageBonus) * candMult).roundToInt()
    val candArmor = (((candidate.armor ?: 0) + candAug.armorBonus) * candMult).roundToInt()
    val candMagic = (((candidate.magicBonus ?: 0) + candAug.magicBonus) * candMult).roundToInt()
    val candCrit = (((candidate.critBonus ?: 0.0) + candAug.critBonus) * 100.0).roundToInt()
    val candWeight = getItemUnitWeight(candidate)

    if (equipped == null || equipped.id == candidate.id) {
        return ItemComparisonDeltas(false, candDmg, candArmor, candMagic, candCrit, candWeight)
    }
    val eqMult = getItemEffectiveMultiplier(equipped)
    val eqAug = getItemAugmentBonuses(equipped)
    val wDelta = ((candWeight - getItemUnitWeight(equipped)) * 10.0).roundToInt() / 10.0
    return ItemComparisonDeltas(
        hasEquipped = true,
        dmgDelta = candDmg - (((equipped.damage ?: 0) + eqAug.damageBonus) * eqMult).roundToInt(),
        armorDelta = candArmor - (((equipped.armor ?: 0) + eqAug.armorBonus) * eqMult).roundToInt(),
        magicDelta = candMagic - (((equipped.magicBonus ?: 0) + eqAug.magicBonus) * eqMult).roundToInt(),
        critDeltaPct = candCrit - (((equipped.critBonus ?: 0.0) + eqAug.critBonus) * 100.0).roundToInt(),
        weightDelta = wDelta,
    )
}

data class SalvageResult(
    val items: List<GameItem>,
    val skillId: SkillId,
    val xpGain: Double,
)

fun rollGearSalvage(item: GameItem): SalvageResult {
    val mat = item.visuals?.material ?: MaterialId.COPPER
    val matRes = MATERIAL_TO_RESOURCE_ID[mat] ?: "copper_ingot"
    val qty = if (item.isSuperior) 2 else 1
    val out = mutableListOf(createItemFromTemplate(matRes, qty))
    if ((item.enchantment != null || item.quality == QualityTier.MASTERWORK || item.quality == QualityTier.LEGENDARY) && Random.nextDouble() < 0.65) {
        out.add(createItemFromTemplate("fey_dust", 1))
    }
    val isMetal = mat in setOf(MaterialId.COPPER, MaterialId.IRON, MaterialId.STEEL, MaterialId.MITHRIL, MaterialId.OBSIDIAN)
    val tier = MATERIALS[mat]?.tier ?: 1
    val xp = ((0.45 + tier * 0.2) * 100.0).roundToInt() / 100.0
    return SalvageResult(out, if (isMetal) SkillId.BLACKSMITHING else SkillId.TAILORING, xp)
}

fun createUnidentifiedRelic(tier: Int, zoneId: BiomeId): GameItem {
    val t = tier.coerceIn(1, 3)
    val tierLabel = when (t) {
        3 -> "Ancient Sovereign Relic"
        2 -> "Runed Unidentified Relic"
        else -> "Weathered Unidentified Relic"
    }
    val slotPool = listOf(EquipSlot.WEAPON, EquipSlot.OFFHAND, EquipSlot.HEAD, EquipSlot.CHEST, EquipSlot.RING, EquipSlot.NECKLACE, EquipSlot.CLOAK)
    val slot = slotPool[Random.nextInt(slotPool.size)]
    val matPool = when (t) {
        3 -> listOf(MaterialId.MITHRIL, MaterialId.OBSIDIAN, MaterialId.STEEL)
        2 -> listOf(MaterialId.IRON, MaterialId.STEEL, MaterialId.YEW)
        else -> listOf(MaterialId.COPPER, MaterialId.IRON, MaterialId.OAK, MaterialId.LEATHER)
    }
    val mat = matPool[Random.nextInt(matPool.size)]
    val cands = FORGE_BLUEPRINTS.filter { it.slot == slot && mat in it.allowedMaterials }
    val bp = cands.firstOrNull() ?: FORGE_BLUEPRINTS[Random.nextInt(FORGE_BLUEPRINTS.size)]
    val validMat = if (mat in bp.allowedMaterials) mat else bp.allowedMaterials.first()
    return GameItem(
        id = "relic_${System.currentTimeMillis()}_${Random.nextInt(100, 999)}",
        templateId = "unidentified_relic_t$t",
        name = "$tierLabel (${bp.slot.wire})",
        category = ItemCategory.EQUIPMENT,
        slot = bp.slot,
        stackable = false,
        quantity = 1,
        baseValue = 35 * t,
        weight = 1.8,
        isUnidentified = true,
        quality = when (t) {
            3 -> QualityTier.MASTERWORK
            2 -> QualityTier.FINE
            else -> QualityTier.STANDARD
        },
        description = "Mysterious ${zoneId.wire} artifact sealed in ancient wards. Tap Identify in your Pack to reveal its true stats (trains Runecraft).",
        visuals = ItemVisuals(bp.archetype, validMat, VisualStyle.RUNED, TrimStyle.AZURE, if (t == 3) "#7c3aed" else "#28456c"),
    )
}

data class IdentifyRelicResult(val identified: GameItem, val xpGain: Double)

fun identifyRelicItem(relic: GameItem, runecraftLevel: Double): IdentifyRelicResult {
    val tierGuess = when {
        relic.templateId.contains("t3") -> 3
        relic.templateId.contains("t2") -> 2
        else -> 1
    }
    val vis = relic.visuals ?: ItemVisuals(
        archetype = ItemArchetype.BROADSWORD,
        material = when (tierGuess) {
            3 -> MaterialId.MITHRIL
            2 -> MaterialId.IRON
            else -> MaterialId.COPPER
        },
        style = VisualStyle.RUNED,
        trim = TrimStyle.GOLD,
        dyeColor = "#7c3aed",
    )
    val bp = FORGE_BLUEPRINTS.firstOrNull { it.archetype == vis.archetype } ?: FORGE_BLUEPRINTS[2]
    val validMat = if (vis.material in bp.allowedMaterials) vis.material else bp.allowedMaterials.first()
    val styles = VisualStyle.entries
    val trims = TrimStyle.entries.filter { it != TrimStyle.NONE }
    val effSkill = min(100.0, tierGuess * 22.0 + (runecraftLevel * 0.65).roundToInt() + 18.0)
    val rolled = rollCraftedEquipment(
        bp = bp,
        materialId = validMat,
        style = styles[Random.nextInt(styles.size)],
        trim = trims[Random.nextInt(trims.size)],
        dyeColor = vis.dyeColor,
        skillLevel = effSkill,
        crafterName = "Unsealed Relic",
    )
    val identified = rolled.item.copy(
        id = relic.id,
        isUnidentified = false,
        description = "Identified antique artifact. ${rolled.item.description}",
    )
    val xp = ((0.9 + tierGuess * 0.55) * 100.0).roundToInt() / 100.0
    return IdentifyRelicResult(identified, xp)
}

data class RuneEtchRecipeDef(
    val id: String,
    val name: String,
    val minRunecraft: Double,
    val targetType: String, // "weapon" or "armor"
    val enchantment: ItemEnchantment,
    val extraReagent: Triple<String, String, Int>? = null,
    val category: String = "Starter",
)

val RUNE_ETCH_RECIPES: List<RuneEtchRecipeDef> = listOf(
    RuneEtchRecipeDef(
        id = "rune_keen",
        name = "Rune of Keen Edge",
        minRunecraft = 0.0,
        targetType = "weapon",
        enchantment = ItemEnchantment("keen_edge", "of Keen Edge", "+2 Min DMG, +3 Max DMG", minDmgBonus = 2, maxDmgBonus = 3),
    ),
    RuneEtchRecipeDef(
        id = "rune_frost",
        name = "Rune of Rime & Arcana",
        minRunecraft = 20.0,
        targetType = "weapon",
        enchantment = ItemEnchantment("frostbite", "of Frostbite", "+2–3 DMG, +5 Arcane, +3% Crit", minDmgBonus = 2, maxDmgBonus = 3, magicBonus = 5, critBonus = 0.03),
        extraReagent = Triple("fey_dust", "Luminous Fey-Pollen", 1),
    ),
    RuneEtchRecipeDef(
        id = "rune_fortitude",
        name = "Rune of Iron Fortitude",
        minRunecraft = 0.0,
        targetType = "armor",
        enchantment = ItemEnchantment("reinforcement", "of Fortitude", "+3 Defense, +20 Durability", armorBonus = 3, durabilityBonus = 20),
    ),
    RuneEtchRecipeDef(
        id = "rune_windstep",
        name = "Rune of Windstep",
        minRunecraft = 25.0,
        targetType = "armor",
        enchantment = ItemEnchantment("windstep", "of Windstep", "+4% Move Speed, +2 DEF, +4 Arcane", armorBonus = 2, speedBonus = 0.04, magicBonus = 4),
        extraReagent = Triple("fey_dust", "Luminous Fey-Pollen", 1),
    ),
) + EXPANDED_RUNE_ETCH_RECIPES
