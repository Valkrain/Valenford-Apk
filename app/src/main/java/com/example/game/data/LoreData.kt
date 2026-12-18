package com.example.game.data

/**
 * Immutable compiled registry of all lore entries across Valenford:
 * Chronicles, Readable Books, Rumors, Realms, Hearth Letters, and Hidden Lore Shrines.
 *
 * Composite map keys (`"<category>:<rawId>"`) prevent cross-category ID collisions while
 * preserving exact raw IDs inside [LoreEntry.id].
 */
object LoreData {
    fun keyFor(category: LoreCategory, rawId: String): String =
        "${category.name.lowercase()}:$rawId"

    val entries: Map<String, LoreEntry> by lazy {
        val out = LinkedHashMap<String, LoreEntry>()

        for (c in WORLD_CHRONICLE_ENTRIES) {
            val k = keyFor(LoreCategory.CHRONICLE, c.id)
            out[k] = LoreEntry(
                id = c.id,
                category = LoreCategory.CHRONICLE,
                title = c.title,
                subtitle = "${c.chapter} · ${c.era}",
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

        java.util.Collections.unmodifiableMap(out)
    }

    fun get(category: LoreCategory, rawId: String): LoreEntry? = entries[keyFor(category, rawId)]

    fun byCategory(category: LoreCategory): List<LoreEntry> =
        entries.values.filter { it.category == category }
}
