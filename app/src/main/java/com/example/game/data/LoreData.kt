package com.example.game.data

import com.example.game.model.BiomeId
import com.example.game.model.SkillId
import java.util.Collections

/**
 * Immutable compiled registry of all lore entries across Valenford:
 * Chronicles, Readable Books, Rumors, Realms, Hearth Letters, Hidden Lore Shrines,
 * and the 7 locked-in historical canon entries.
 *
 * Composite map keys (`"<category>:<rawId>"`) prevent cross-category ID collisions while
 * preserving exact raw IDs inside [LoreEntry.id].
 */
object LoreData {
    fun keyFor(category: LoreCategory, rawId: String): String =
        "${category.name.lowercase()}:$rawId"

    /**
     * Locked-in standalone historical LoreEntry records.
     */
    private val newHistoricalLoreEntries: List<LoreEntry> = listOf(
        LoreEntry(
            id = "book_caldris_ley_treatise",
            category = LoreCategory.BOOK,
            title = "On Uncrowned Stone and Ley-Lines",
            subtitle = "Fragments of Magister Caldris",
            author = "Magister Caldris the Uncrowned",
            location = "Sealed Scriptorium",
            region = BiomeId.RUINS,
            unlockFlag = "lore_book_caldris_ley_treatise",
            insightSkill = SkillId.MAGERY,
            sourceHint = "Found inside Scholar Veyra's Sealed Scriptorium or Pale Crown Catacombs.",
            unlocksRumorId = "veyra_malakor_notes",
            bodyText = "A crown binds the wearer to the stone, never the stone to the wearer. When the four guilds raise their hall lintels, let no single hand hoard the key beneath the southern cliffs.",
            pages = listOf(
                "Before the Accord, the southern limestone drank Starfall water and hummed beneath bare soles. I etched the lintel-keys so Valenford's hearths might borrow warmth without waking what sleeps below.",
                "Whoever seeks an immortal diadem down in the deep ossuary will learn too late: the Pale Crown does not grant mastery over death—it merely collects the debt of every ward you force it to carry."
            )
        ),
        LoreEntry(
            id = "book_dorak_ember_oath",
            category = LoreCategory.BOOK,
            title = "The Ember-Coal Oath of Thane Dorak",
            subtitle = "Dwarven Accord Tally",
            author = "Thane Dorak Stone-Heart",
            location = "Old Assay Office",
            region = BiomeId.IRONCRAG,
            unlockFlag = "lore_book_dorak_ember_oath",
            insightSkill = SkillId.MINING,
            sourceHint = "Recovered at Ironcrag Assay Office or Collapsed Mithril Mineshaft.",
            unlocksChronicleId = "chronicle_accord",
            bodyText = "Blue-burning Ember-Coal for Forgemaster Dunstan's anvil, oak and yew props from Elowen's woods, and honest silver weighed by Tidecaller hands. So long as surface picks respect the living fire, the Deep Gates stand open.",
            pages = listOf(
                "Dunstan hauled ironstone through blizzard drifts to meet us at the boundary cairn. A smith who bleeds before he bargains is kin enough for Stone-Heart halls.",
                "Let future guildmasters remember: mithril sleeps beside magma for a reason. Pierce the deep seal out of greed, and the iron gates below Ironcrag will answer with silence."
            )
        ),
        LoreEntry(
            id = "book_council_fracture_minutes",
            category = LoreCategory.BOOK,
            title = "Sealed Council Minutes · Year 104",
            subtitle = "The Vote of Aldric II and Malakor",
            author = "Chronicler Orin (Clerk)",
            location = "Valenford Town Hall Archive",
            region = BiomeId.VALENFORD,
            unlockFlag = "lore_book_council_fracture_minutes",
            insightSkill = SkillId.CARTOGRAPHY,
            sourceHint = "Shelved in the inner archive of Valenford Town Hall.",
            unlocksChronicleId = "chronicle_malakor",
            bodyText = "Mayor Aldric II trusted Arch-Arcanist Malakor as a brother when the northern lintel runes dimmed. Too late did the Council learn what Malakor sought beneath the southern garrison.",
            pages = listOf(
                "Third frost of Year 104: Malakor argued the First Accord's wards were bleeding dry and pledged to reinforce them using pre-Accord vaults south of the river. Aldric II signed the charter with trembling ink.",
                "Seven nights later, pale mist swallowed the southern bridge. Aldric II stood at South Gate until his boots froze to the stones, welcoming every survivor Lord Marshal Vaelor's shield-wall bought time to save."
            )
        ),
        LoreEntry(
            id = "book_gilded_gale_manifest",
            category = LoreCategory.BOOK,
            title = "Cargo Manifest of the Gilded Gale",
            subtitle = "Last Sailing Before the Great Squall",
            author = "Commodore Barret",
            location = "Cliffside Tidewatch Tower",
            region = BiomeId.COAST,
            unlockFlag = "lore_book_gilded_gale_manifest",
            insightSkill = SkillId.CARTOGRAPHY,
            sourceHint = "Logged in Tidewatch Tower or washed up near Sunken Sea-Cavern.",
            unlocksChronicleId = "chronicle_sunken_storm_log",
            bodyText = "Three heavy barques cleared Saltreach Pier against crimson Tidewatch lanterns on Commodore Barret's signed authority. None made outer water before the gale broke.",
            pages = listOf(
                "Commodore Barret struck through the harbormaster's storm warning in red wax: 'Copper coffers and astrolabes wait for no red wick.'",
                "Only splintered oak and brass tackle washed back through the reef mouth. Harbor mothers still teach apprentices: never race Barret's tide."
            )
        ),
        LoreEntry(
            id = "rumor_roric_basalt_seam",
            category = LoreCategory.RUMOR,
            title = "Prospector Roric's Northern Seam",
            subtitle = "Highland Claim Rumor",
            author = "Prospector Durn",
            location = "Ironcrag Crossroads",
            region = BiomeId.IRONCRAG,
            unlockFlag = "lore_rumor_roric_basalt_seam",
            insightSkill = SkillId.MINING,
            sourceHint = "Heard from Prospector Durn or Retired Assayer Halvard in Ironcrag.",
            bodyText = "Old Prospector Roric staked an iron-bound basalt vein north of Ironcrag before Guild syndics crowded independent miners off the ridge. Durn still hunts the deed his grandfather lost to golems.",
            pages = emptyList()
        ),
        LoreEntry(
            id = "book_vaelor_garrison_orders",
            category = LoreCategory.BOOK,
            title = "Lord Marshal Vaelor's Final Dispatch",
            subtitle = "Southern Garrison Evacuation Order",
            author = "Lord Marshal Vaelor",
            location = "Overrun Watch-Shack",
            region = BiomeId.RUINS,
            unlockFlag = "lore_book_vaelor_garrison_orders",
            insightSkill = SkillId.TACTICS,
            sourceHint = "Pinned inside the Overrun Watch-Shack in Haunted Ruins.",
            unlocksChronicleId = "chronicle_malakor",
            bodyText = "Civilians cross the northern causeway first. Bell-Keeper Alden holds the tower signal until the last cart clears the gate. My shield line meets Malakor on the parade stones.",
            pages = listOf(
                "To Watch-Sergeant Cassian and the Scriptorium guard: seal Scholar Veyra's door from the inside if my banner falls. Do not open for my voice if the Pale Crown claims it."
            )
        ),
        LoreEntry(
            id = "rumor_kael_vorn_gauntlet",
            category = LoreCategory.RUMOR,
            title = "The Iron Gauntlet of Kael-Vorn",
            subtitle = "Proving Grounds Legend",
            author = "Arena Master Gareth",
            location = "East Gate Arena",
            region = BiomeId.VALENFORD,
            unlockFlag = "lore_rumor_kael_vorn_gauntlet",
            insightSkill = SkillId.TACTICS,
            sourceHint = "Spoken by Arena Master Gareth when challenging the Champion tier.",
            bodyText = "Above East Gate Arena hangs a riveted iron gauntlet scorched black at the wrist. Gareth swears it belonged to Grand Champion Kael-Vorn—an undefeated warlord who refused to stay dead when his final bout ended.",
            pages = emptyList()
        ),
        LoreEntry(
            id = "chronicle_vaelith",
            category = LoreCategory.CHRONICLE,
            title = "Vaelith, Sovereign of the Outer Rift",
            subtitle = "Pre-Accord Legend · Haunted Ruins Outer Rim",
            author = "Magister Caldris & Scholar Veyra",
            location = "Haunted Ruins Outer Rim",
            region = BiomeId.RUINS,
            unlockFlag = "lore_chronicle_vaelith",
            insightSkill = SkillId.MAGERY,
            sourceHint = "Uncovered via Magister Caldris's Ley Treatise or upon confronting Vaelith in the Haunted Ruins.",
            unlocksRumorId = "astral_rift_obelisks",
            bodyText = "Before the First Accord raised four guildhalls, the primordial Elder Void-Dragon Vaelith circled the Starfall limestone south of Silverwind Brook. Magister Caldris's ancient lintel-wards held the outer veil shut for over a century—until Malakor's Pale Crown fractured the sky and drew Vaelith back to roost.",
            pages = listOf(
                "Unlike Ashen Caldera's ash-wyverns, Vaelith was never hatched from mountain magma. Pre-Accord stargazers carved warnings of a winged void-drake drawn to places where Starfall glass pierced deep limestone.",
                "When Magister Caldris etched the First Accord lintels, those runes anchored the southern veil and drove Vaelith beyond the outer ridge. Fourteen years past, when Arch-Arcanist Malakor forced the Pale Crown onto his brow, the shock cracked the outer rim—allowing Vaelith to reclaim the ruins at (312, 292)."
            )
        ),
        LoreEntry(
            id = "book_astral_rift_echoes",
            category = LoreCategory.BOOK,
            title = "On Rift Echoes and Mythic Resonances",
            subtitle = "Field Treatise of the Fractured Firmament",
            author = "Rift-Seer Malen",
            location = "Roaming Valley Circuit · Town Hall Archive",
            region = BiomeId.VALENFORD,
            unlockFlag = "lore_book_astral_rift_echoes",
            insightSkill = SkillId.MAGERY,
            sourceHint = "Studied with Rift-Seer Malen or discovered beside an Astral Rift Obelisk.",
            unlocksRumorId = "astral_rift_obelisks",
            bodyText = "When a great realm guardian falls, its fury leaves a lingering imprint in Valenford's fractured ley-lines. Astral Rift Obelisks can summon these Rift Echoes across Mythic I, II, and III trials—testing heroes against the valley's apex memories.",
            pages = listOf(
                "Do not mistake a Rift Echo for mere resurrection. Whenever Elderroot Alpha, Abyssal Tide-Drake, Mithril Core Colossus, Scorchwing Matriarch, Pale Crown Warden, or Malakor himself falls in mortal combat, the valley's Starfall stone remembers the weight of their malice.",
                "An Astral Rift Obelisk folds that memory into living pressure—sharpening speed, strike force, and arcane resonance across Mythic I, II, and III tiers. Those who conquer the Echoes draw Rift Sigils straight from the stabilized ley-current."
            )
        )
    )

    val entries: Map<String, LoreEntry> by lazy {
        val out = LinkedHashMap<String, LoreEntry>()

        for (c in WORLD_CHRONICLE_ENTRIES) {
            val k = keyFor(LoreCategory.CHRONICLE, c.id)
            out[k] = LoreEntry(
                id = c.id,
                category = LoreCategory.CHRONICLE,
                title = c.title,
                subtitle = "${c.chapter} · ${c.era}",
                author = c.author ?: "",
                bodyText = c.paragraphs.joinToString("\n\n"),
                unlockFlag = "chronicle:${c.id}",
                region = c.region,
                pages = c.paragraphs,
            )
        }

        for (b in LORE_BOOKS.values) {
            val k = keyFor(LoreCategory.BOOK, b.id)
            out[k] = LoreEntry(
                id = b.id,
                category = LoreCategory.BOOK,
                title = b.title,
                subtitle = b.subtitle,
                author = b.author,
                location = b.location,
                bodyText = b.pages.joinToString("\n\n"),
                unlockFlag = "book:${b.id}",
                pages = b.pages,
                insightSkill = b.insightSkill,
                unlocksChronicleId = b.unlocksChronicleId,
                unlocksRumorId = b.unlocksRumorId,
            )
        }

        for (r in RUMOR_ENTRIES) {
            val k = keyFor(LoreCategory.RUMOR, r.id)
            out[k] = LoreEntry(
                id = r.id,
                category = LoreCategory.RUMOR,
                title = r.title,
                subtitle = r.category.name,
                bodyText = r.text,
                unlockFlag = "rumor:${r.id}",
                region = r.region,
                sourceHint = r.sourceHint,
            )
        }

        for (realm in REALM_LORE_ENTRIES) {
            val k = keyFor(LoreCategory.REALM, realm.id.wire)
            out[k] = LoreEntry(
                id = realm.id.wire,
                category = LoreCategory.REALM,
                title = realm.name,
                subtitle = realm.danger,
                bodyText = realm.description,
                unlockFlag = "realm:${realm.id.wire}",
                region = realm.id,
            )
        }

        for (letter in HEARTH_LETTERS) {
            val k = keyFor(LoreCategory.LETTER, letter.id)
            out[k] = LoreEntry(
                id = letter.id,
                category = LoreCategory.LETTER,
                title = letter.title,
                subtitle = letter.tone.label,
                author = letter.sender,
                bodyText = letter.body.joinToString("\n\n"),
                unlockFlag = "letter:${letter.id}",
                pages = letter.body,
            )
        }

        for (shrine in HIDDEN_LORE_SHRINES) {
            val k = keyFor(LoreCategory.SHRINE, shrine.id)
            out[k] = LoreEntry(
                id = shrine.id,
                category = LoreCategory.SHRINE,
                title = shrine.name,
                bodyText = shrine.inscription,
                unlockFlag = "shrine:${shrine.id}",
                region = shrine.biome,
                unlocksChronicleId = shrine.chronicleId,
                unlocksRumorId = shrine.rumorId,
            )
        }

        for (historical in newHistoricalLoreEntries) {
            out[keyFor(historical.category, historical.id)] = historical
        }

        Collections.unmodifiableMap(out)
    }

    fun get(category: LoreCategory, rawId: String): LoreEntry? = entries[keyFor(category, rawId)]

    fun byCategory(category: LoreCategory): List<LoreEntry> =
        entries.values.filter { it.category == category }
}
