# Valenford: Chronicles of the Anvil — Complete Lore Bible & Quest Logic Audit

> **Audit Scope:** Extracted read-only from the project repository (`app/src/main/java/com/example/game/**` and `app/src/main/java/com/example/ui/**`) and the full conversation design history. **No existing code files were modified.**

---

## 1. Executive Overview & Canon Premise

- **Title:** *Valenford: Chronicles of the Anvil* (Opening Cutscene: *"FORGE YOUR FATE"*; Settings subtitle: *Realms of Valenford*)
- **Core Premise (`OPENING_VALENFORD_INTRO` — *"The Hearth Fires of Valenford Grow Cold"*):**
  > For three generations, the old guild accords kept Valenford's crossroads alive—highland ore feeding town hearths, northern timber bracing harbor hulls, and ancient stones standing quiet watch at the edges of the valley. Now winter threatens and every outer road carries uneasy murmurs. Caravan wagons stall along the eastern crags, strange rot stains the northern groves, and old curses stir beyond the southern cliffs. Your ledger opens blank upon the flagstones of Valenford Square. Seek out the guildhalls, speak with townsfolk and watchers, and uncover the truth of these realms firsthand.
- **Canonical Timeline (`WORLD_CHRONICLE_ENTRIES`):**
  1. **Founding Era · 118 Years Past (`chronicle_accord` — Chapter I: *The Accord of the First Anvil*):** Master Torin's forebear dragged ironstone from Ironcrag to strike the First Anvil. Highland dwarven miners pledged blue-burning Ember-Coal, woodland rangers vowed to shelter timber roads, Silverwind arcanists etched runes into four guildhall lintels, and Sunlit Harbor weighed salt-silver. Three Accord Seals were struck from the First Anvil's parent stone: the **Sylvan Accord Seal**, the **Tidecaller Navigation Seal**, and the **Highland Stone-Heart**.
  2. **Year 24–94 (`chronicle_sunken_mint`, `book_town_toll_ledger`):** Spring meltwaters collapsed the old stone river-bridge across Silverwind Brook, sinking four ironbound mint coffers and the bronze Bridge-Toll Bell downstream toward Westfield bend.
  3. **63 Years Past (`chronicle_sunken_storm_log`):** The Great Squall wrecked three merchant barques off Sunlit Coast after crews ignored scarlet tide-lanterns, scattering copper chests, astrolabes, and tackle across the outer reef.
  4. **The Ember Years · 42 Years Past (`chronicle_caldera` — Chapter II: *The Sundering of Ashen Caldera*):** Greedy guild miners pierced living magma beneath the northern peaks; ash choked the sky for seven days, waking stone golems and ember-scaled drakes. Only **Hermit Smith Borin** (Torin's old mentor) stayed at the volcanic vents.
  5. **19 Years Past (`chronicle_sunken_abyss`):** Tidewatcher's Abyssal Warning cautions against ringing drowned ship-bells and haunted sea-relics hauled from deep ruins waters.
  6. **The Fracture · 14 Years Past (`chronicle_malakor` — Chapter III: *Malakor and the Pale Crown*):** Arch-Arcanist **Malakor** (once sitting on the civic council beside **Aldric II**, father of Mayor **Aldric III** and grandson of Bursar **Aldric I "the Elder"**) descended into the Pale Crown Catacombs seeking pre-Accord sorcery to sustain the valley's fading wards and defy death. The **Pale Crown** hollowed his humanity, binding guard captain **Lord Marshal Vaelor** and turning the southern garrison town into the Haunted Ruins. Only **Scholar Veyra** still holds the barricaded Scriptorium.
  7. **Recent Months (`chronicle_blight` — Chapter IV: *Shadows Over Whispering Woods*):** Dark sap bleeds from northern oaks along root-lines carrying foul residue from the Ruins up toward the Ancient Grove Shrine. Wolves howl at midday.
  8. **This Turn of the Season (`chronicle_ironcrag` — Chapter V: *Chief Vane's Highland Toll*):** Former quartermaster **Vane** broke away with half the eastern wagon escort after Mayor Aldric III raised tariffs and guards failed to return from the south. He holds Torin's Dwarven Ember-Coal hostage at Ironcrag Stockade.
  9. **Today · Day 1 (`chronicle_crossroads` — Chapter VI: *Strangers at the Square*):** All three immediate crises converge as the player arrives in Valenford Square.
  10. **A New Age (`chronicle_accord_reforged` — Chapter VII · Epilogue: *The Reforged Accord of Valenford*):** Recorded upon completing Act IX of `main_accord_saga`.

### Player Origins (`getOriginStoryBlurb`)

| Origin | Hook Title | Arrival Reason & Role |
|---|---|---|
| **Warrior** | *Sellsword of the Open Road* | Rode into Valenford at dawn drawn by stalled caravans and highland outlaws; trained for shield-wall skirmishes and endurance. |
| **Caster** | *Initiate of Shifting Aether* | Drawn by arcane tremors along Silverwind Brook and rumors of fraying old wards, Moonleaf, and lost spellcraft. |
| **Crafter** | *Journeyman of the Guild Hammer* | Brought pack tools after hearing of cold hearths and scarce metal; proven at mining, smelting, tailoring, and field gear. |
| **Merchant** | *Factor of the Valley Charter* | Entered carrying a healthy purse and Mercantile instincts as shortages reshape Valenford's market counters. |
| **Custom** | *Drifter of [Skill A] & [Skill B]* | Arrived beholden to no guild, blending two chosen skills along an open road. |

---

## 2. Chat-History Design Decisions & Canon Notes

Key product and worldbuilding decisions established across our conversation history:
- **6 Visual UI Themes:** `Standard`, `Parchment & Paper Scroll`, `Forged Iron & Carved Stone`, `Retro 16-Bit Pixel Bevel`, `Stitched Leather & Burnished Wood`, and `Arcane Crystal & Filigree`, paired with color-only palette overrides.
- **Harvesting & Herbalism Consolidation:** Auto-swing harvesting with auto-best pack tools, biome-specific nodes, Gatherer Sense, and **Herbalism merged directly into `SkillId.ALCHEMY`**.
- **Station-Aware & Level-Gated Crafting + Recipe Book:** All tabs remain browsable anywhere, but individual recipes are gated:
  - Wildcrafting at **Lv 0** unlocks basic recipes.
  - Wildcrafting at **Lv 20+** unlocks mid-tier recipes.
  - **Appropriate crafting station** is required for top-tier recipes (and unlocks every craftable recipe).
  - Deployable **Campfire Kit** unlocks **Cooking & basic Survival food only**.
  - Separate **Recipe Book** button in the Craft header lets players inspect ingredients and requirements for any known recipe regardless of location.
- **Living World Expansion (Phases A–D):**
  - *Phase A:* 4 clue-chained **Mystery Investigations** across cozy, grounded, dark-intrigue, and mythic tones with moral branches & `worldAftermathTags`.
  - *Phase B:* **Field Bestiary** kill tracking (`bestiaryKills`), catalogued creature specs.
  - *Phase C:* **6 Dynamic World Anomalies** (sky/atmosphere events with modifiers and rare drops) + procedural audio mixer.
  - *Phase D:* **8 Hearth-Letters**, balanced contextual overhead barks (weather, anomalies, aftermath, companions, enemies, bosses, biome arrival thoughts), and the **Era Chronicle** (`buildEraChronicleEntries`).
- **Debug Workbench Passcode (referenced in chat query):** `xtmn8` (case-insensitive, verified in `GameViewModel.kt:1923`).

---

## 3. Factions, Guilds & Civic Reputation Ranks

### Consolidated Canonical Factions (14 Total)

| Faction Name | Source File(s) | Known Members / Representatives |
|---|---|---|
| `Order of Light` | `NpcProfilesAndDialogues.kt`, `DungeonAndFrontierData.kt`, `MinorSitesData.kt`, `LivingWorldData.kt` | Healer Elara, Warden-Paladin Cassian, Scout-Initiate Pell, Pilgrim Mireth, Wandering Healers Linnea, Galen, Dain, Bram, Lyssa, Soren |
| `Valenford Civic Council` | `NpcProfilesAndDialogues.kt`, `MinorSitesData.kt` | Mayor Aldric III, Chronicler Orin, Herald Rowan, Watchman Merrick, Steward Aurelia, Arena Master Gareth, Old Shepherd Tomas |
| `Silverwind Rangers` | `NpcProfilesAndDialogues.kt`, `DungeonAndFrontierData.kt`, `MinorSitesData.kt` | Captain Lyra, Watch-Scout Kaelen, Fletcher Oswin, Trapper Yara, Old Woodsman Garret, Ash-Scout Veylan |
| `Sunlit Mariners Guild` | `NpcProfilesAndDialogues.kt`, `DungeonAndFrontierData.kt`, `MinorSitesData.kt` | Mariner Corin, Tide-Watch Mirella, Quartermaster Halia, Fisherwoman Maris |
| `Free Road Guild` | `NpcProfilesAndDialogues.kt`, `LivingWorldData.kt` | Merchant Varik, Relic Peddler Vesper, Bounty-Tracker Kael, Pathfinder Sera |
| `Guild of the First Anvil` | `NpcProfilesAndDialogues.kt`, `DungeonAndFrontierData.kt` | Master Torin, Hermit Smith Borin, Ember-Alchemist Talia |
| `Ironcrag Miners` | `NpcProfilesAndDialogues.kt`, `DungeonAndFrontierData.kt`, `MinorSitesData.kt` | Prospector Durn, Quartermaster Orla, Retired Assayer Halvard |
| `Hearthstone Players` | `NpcProfilesAndDialogues.kt`, `LivingWorldData.kt` | Innkeeper Bramwell, Minstrel Barden, Bard Corvus |
| `Silverwind Collegium` | `NpcProfilesAndDialogues.kt`, `LivingWorldData.kt` | Scholar Veyra, Scholar Lyris |
| `The Silkhand Network` | `NpcProfilesAndDialogues.kt` | Vex "Silkhand" Locke, Quartermaster Mirek |
| `Apothecary Guild` | `NpcProfilesAndDialogues.kt` | Alchemist Mira |
| `Leather & Loom Guild` | `NpcProfilesAndDialogues.kt` | Fenna the Tanner |
| `Brookside Anglers` | `NpcProfilesAndDialogues.kt` | Old Barnaby |
| `Ironcrag Freebooters` | `NpcProfilesAndDialogues.kt` | Chief Vane |

### Civic Reputation Tiers (`getCivicReputationPerks` in `SkillsAndStats.kt`)

| Reputation | Civic Title | Buy / Sell Modifier | Perks / Consequences |
|---|---|---|---|
| `>= +100` | **Paragon of the Accord** | `-20%` / `+15%` | Free tavern & shelter stays; free minstrel ballads |
| `>= +40` | **Chartered Warden** | `-12%` / `+10%` | Free tavern & shelter stays; free minstrel ballads |
| `>= +10` | **Friend of the Watch** | `-5%` / `+5%` | Free tavern & shelter stays |
| `-9 .. +9` | *(none)* | `0%` / `0%` | Standard Valenford prices |
| `<= -10` | *(Wanted)* | `+12%` / `-5%` | Watch guards demand restitution fine |
| `<= -40` | *(Wanted)* | `+18%` / `-10%` | Watch guards issue steeper fines |
| `<= -100` | *(Wanted)* | `+25%` / `-15%` | Highest markup; Watch enforces restitution |

### Act VI Main-Saga Pledge Factions (`main_accord_saga`)
- **Guild Compact** (`guild_compact`) — Pledged to Master Torin or Mayor Aldric III.
- **Arcane Covenant** (`arcane_covenant`) — Pledged to Alchemist Mira.
- **Frontier Charter** (`frontier_charter`) — Pledged to Captain Lyra (340g, +70 Fame) or Chief Vane (380g, +70 Fame, -5 Rep).

---

## 4. Complete Character & NPC Directory

### A. Town of Valenford

| NPC ID | Name | Role / Title | Faction | Location | Disposition & Mannerism |
|---|---|---|---|---|---|
| `npc_torin` | Master Torin | Master of the First Anvil (`BLACKSMITH`) | Guild of the First Anvil | Guild Smithy (interior) | Blunt, proud of honest steel, slow to forget broken bargains; tests soot-darkened hammer against scarred palm. |
| `npc_aldric` | Mayor Aldric III | Mayor of Valenford (`MAYOR`) | Valenford Civic Council | Town Hall & Armory (interior) | Burdened by dwindling coffers; fingers brass signet beside unsealed tax writs (Aldric III lineage). |
| `npc_orin_archivist` | Chronicler Orin | Keeper of the Accord (`SCHOLAR`) | Valenford Civic Council | Town Hall & Armory (interior) | Gentle scholar fascinated by maps, charters, and ruins; traces inked valley routes. |
| `npc_mira` | Alchemist Mira | Mistress of Tinctures (`ALCHEMIST`) | Apothecary Guild | Mira's Apothecary (interior) | Silky-voiced pragmatist prizing secrets above council etiquette; swirls violet vial. |
| `npc_healer_town` | Healer Elara | Keeper of the Sanctuary (`HEALER`) | Order of Light | Sanctuary of Light (interior) | Calm, steadfast beside the Sanctuary font with a silvered oak staff. |
| `npc_bramwell` | Innkeeper Bramwell | Master of the Hearthstone (`INNKEEPER`) | Hearthstone Players | The Hearthstone Tavern (interior) | Booming laugh, generous ladle, keeps ear on every caravan road. |
| `npc_barden_minstrel` | Minstrel Barden | Hearthstone Balladeer (`MINSTREL`) | Hearthstone Players | The Hearthstone Tavern (interior) | Quick-witted lute player turning deeds and Crown & Bones upsets into song. |
| `npc_fenna` | Fenna the Tanner | Valenford Master Tanner (`ARTISAN`) | Leather & Loom Guild | Fenna's Leather & Loom (interior) | Brisk perfectionist valuing durable stitching over ornament. |
| `npc_barnaby` | Old Barnaby | Silverwind Veteran Angler (`ANGLER`) | Brookside Anglers | Old Barnaby's Angler Shack (interior) | Weathered storyteller who knows every eddy from brook to reef. |
| `npc_lyra` | Captain Lyra | Captain of the North Gate (`RANGER`) | Silverwind Rangers | North Gate `(189, 176)` | Vigilant, crisp, deeply protective of the northern woods. |
| `npc_merrick` | Watchman Merrick | South Gate Watchman (`GUARD`) | Valenford Civic Council | South Gate patrol `(191, 204)` | Steady, neighborly sentry who knows every house and highway; handles civic restitution fines. |
| `npc_crier` | Herald Rowan | Voice of the Plaza (`HERALD`) | Valenford Civic Council | Central Plaza `(192, 188)` | Quick-tongued, observant proclamation reader tracking caravan gossip. |
| `npc_aurelia_festival` | Steward Aurelia | Keeper of the Seasonal Pavilion (`FESTIVAL_STEWARD`) | Valenford Civic Council | Central Plaza `(193, 194)` | Radiant organizer dressing the square for every season's fair. |
| `npc_gareth_arena` | Arena Master Gareth | Master of the Proving Grounds (`ARENA_MASTER`) | Valenford Civic Council | East Gate Arena `(221, 189)` | Booming pit veteran running 3 tiers of Arena bouts. |
| `npc_vex_fence` | Vex "Silkhand" Locke | Back-Alley Broker (`FENCE`) | The Silkhand Network | Behind Hearthstone `(177.5, 212.5)` | Velvet-voiced fixer laundering stolen goods & bribing Watch clerks. |
| `npc_healer_val_field` | Wandering Healer Linnea | Meadow Warden (`HEALER`) | Order of Light | West road `(102, 186)` | Warm-hearted traveler tending the road to Westfield Waystone. |
| `npc_tomas_shepherd` | Old Shepherd Tomas | Westfield Shepherd (`HERMIT`) | Valenford Civic Council | Westfield Shepherd's Shack (interior) | Gentle elder leaning on ash crook beside spiced cider stove. |

### B. Frontier Realms & Minor Sites

| NPC ID | Name | Role / Title | Faction | Realm / Location | Key Note |
|---|---|---|---|---|---|
| `npc_yara_woods` | Trapper Yara | Brookside Outfitter (`MERCHANT`) | Silverwind Rangers | Whispering Woods `(186, 174)` | Prefers pines to stone walls; sells lures & gives taming errand. |
| `npc_kaelen_woods` | Watch-Scout Kaelen | Timberwatch Sentinel (`SCOUT`) | Silverwind Rangers | Woods — Timberwatch Tower | Weather-beaten scout watching Hollowroot Warren. |
| `npc_oswin_timberwatch` | Fletcher Oswin | Timberwatch Master Fletcher (`MERCHANT`) | Silverwind Rangers | Woods — Timberwatch Tower | Carves yew shafts & venom-tipped arrows; workbench/cot host. |
| `npc_garret_woodsman` | Old Woodsman Garret | Fernhollow Woodsman (`HERMIT`) | Silverwind Rangers | Woods — Fernhollow Hut | Quiet woodsman tending old-growth yew stands. |
| `npc_healer_wandering_1` | Wandering Healer Galen | Grove Pilgrim (`HEALER`) | Order of Light | Woods `(180, 228)` | Woodsman-cleric tending wolf wounds. |
| `npc_vane` | Chief Vane | Ironcrag Stockade Commander (`BANDIT_CHIEF`) | Ironcrag Freebooters | Ironcrag Stockade `(285, 136)` | Cynical tactician respecting steel, coin, and nerve; Act VI Frontier Charter option. |
| `npc_durn_ironcrag` | Prospector Durn | Highland Camp Prospector (`MERCHANT`) | Ironcrag Miners | Ironcrag Crossroads `(194, 183)` | Grit-toothed veteran driven from northern basalt vein. |
| `npc_orla_ironcrag` | Quartermaster Orla | Highland Garrison Quartermaster (`BLACKSMITH`) | Ironcrag Miners | Ironcrag — Eastern Watchtower | No-nonsense smith-soldier keeping garrison supplied. |
| `npc_halvard_assayer` | Retired Assayer Halvard | Retired Guild Assayer (`BLACKSMITH`) | Ironcrag Miners | Ironcrag — Old Assay Office | Sharp-eyed old mineralogist testing highland ore purity. |
| `npc_healer_ironcrag` | Wandering Healer Dain | Crag Confessor (`HEALER`) | Order of Light | Ironcrag `(168, 214)` | Stoic cleric tending battered prospectors. |
| `npc_corin` | Mariner Corin | Harbor Chandlery Master (`MERCHANT`) | Sunlit Mariners Guild | Coast — Harbor Chandlery | Salt-seasoned quartermaster with a keen eye for smugglers. |
| `npc_halia_harbor` | Quartermaster Halia | Harbor Provisioner & Apothecary (`ALCHEMIST`) | Sunlit Mariners Guild | Coast — Harbor Chandlery | Brews sea-mist salves & saffron bisque. |
| `npc_mirella_coast` | Tide-Watch Mirella | Cliffside Beacon Keeper (`SCOUT`) | Sunlit Mariners Guild | Coast — Tidewatch Tower | Sharp-eyed lighthouse keeper logging crimson flashes. |
| `npc_maris_fisher` | Fisherwoman Maris | Tide-Mouth Fisherwoman (`ANGLER`) | Sunlit Mariners Guild | Coast — Driftwood Fisher's Hut | Netmender where Silverwind Brook meets surf. |
| `npc_mirek_fence` | Quartermaster Mirek | Smuggler's Cove Quartermaster (`FENCE`) | The Silkhand Network | Coast — Smuggler's Cove `(51, 253)` | Salt-hardened contrabandist moving hot cargo & Forged Writs. |
| `npc_healer_wandering_4` | Wandering Healer Bram | Harbortide Almoner (`HEALER`) | Order of Light | Coast `(172, 168)` | Sea-weathered healer tending sailors. |
| `npc_borin` | Hermit Smith Borin | Volcanic Forgemaster (`HERMIT`) | Guild of the First Anvil | Caldera — Forge Outpost | Torin's gruff elder mentor remembering pre-Sundering caldera. |
| `npc_talia_caldera` | Ember-Alchemist Talia | Volcanic Blade-Oil Alchemist (`ALCHEMIST`) | Guild of the First Anvil | Caldera — Forge Outpost | Distills Rime Oil & frost-wards beside Borin's anvil. |
| `npc_veylan_scout` | Ash-Scout Veylan | Ashen Rim Scout (`SCOUT`) | Silverwind Rangers | Caldera — Cinder-Scout's Refuge | Charts volcanic vents & salamander nests. |
| `npc_healer_wandering_3` | Wandering Healer Lyssa | Ash-Road Sister (`HEALER`) | Order of Light | Caldera `(168, 212)` | Ash-cloth medic tending explorers near caldera vents. |
| `npc_vesper_ruins` | Relic Peddler Vesper | Watchfire Relic Peddler (`MERCHANT`) | Free Road Guild | Ruins gate `(194, 41)` | Wry merchant camping boldly outside Haunted Ruins. |
| `npc_veyra_ruins` | Scholar Veyra | Archivist of the Sealed Wing (`SCHOLAR`) | Silverwind Collegium | Ruins — Sealed Scriptorium | Haunted mage preserving Malakor's pre-fall journals. |
| `npc_cassian_ruins` | Warden-Paladin Cassian | Order of Light Vanguard (`GUARD`) | Order of Light | Ruins — Sealed Scriptorium | Steadfast paladin guarding Veyra with Argent Silver Oil. |
| `npc_pell_scout` | Scout-Initiate Pell | Watch-Shack Initiate (`SCOUT`) | Order of Light | Ruins — Overrun Watch-Shack | Young scout refusing to yield NW ruins post. |
| `npc_healer_wandering_2` | Wandering Healer Soren | Ruins Beacon Cleric (`HEALER`) | Order of Light | Ruins `(170, 102)` | Holds vigil beneath cursed air with raised ward-staff. |

### C. Roaming Traveling NPCs (`TRAVELING_NPC_SPECS`)
All six migrate between biome route anchors: Valenford `(174,191)`, Woods `(186,179)`, Ironcrag `(187,184)`, Coast `(183,244)`, Caldera `(183,189)`, Ruins `(167,181)`.

| ID | Name | Title | Faction | Function / Special |
|---|---|---|---|---|
| `traveler_caravan_merchant` | Merchant Varik | Silkroad Caravan Master | Free Road Guild | Opens `CARAVAN_EXCHANGE` market (gems, linings, artificer cores) |
| `traveler_wandering_scholar` | Scholar Lyris | Itinerant Rune-Scholar | Silverwind Collegium | Teaches Rare Blueprints (`75g` -> unlocks blueprint or Runecraft XP + `gem_jade`); shrine lore; dusk ghost tale |
| `traveler_pilgrim_healer` | Pilgrim Mireth | Wayfaring Sun-Pilgrim | Order of Light | Free heal/restore (`+2 Rep`); survival tips (`survival_brook_rest`) |
| `traveler_campfire_minstrel` | Bard Corvus | Wandering Hearth-Minstrel | Hearthstone Players | Hearth Ballad buff (`+Rest`, `+Athletics`); dusk ghost story (`+8 Fame`, unlocks `chronicle_malakor` & `lich_citadel_ledger`) |
| `traveler_bounty_hunter` | Bounty-Tracker Kael | Iron-Writ Hunter | Free Road Guild | Quarry notes (`+0.55 Tactics XP`, unlocks `reputation_fame_ways`) |
| `traveler_rival_ranger` | Pathfinder Sera | Dawnblade Rival | Free Road Guild | Friendly rivalry (`+0.55 Cartography XP`, `+5 Fame`, unlocks `tidewatch_lighthouse_notes`) |

### D. Named Historical / Off-Screen Characters (Books & Lore)
- **Bursar Aldric I "the Elder"** — Author of *Silverwind River-Bridge & Tariff Roll* (`book_town_toll_ledger`). Grandfather of Mayor Aldric III (via Aldric II).
- **Miller Hobb** — Former miller of *Silverwind Old Millhouse Ruins* (`book_minor_val_mill`).
- **Warden Hal** — Author of *Mossbank Road-Warden's Roster* (`book_minor_val_leanto`).
- **Trapper Fennick** — Former keeper of *Briarbrook Trapper's Shack* (`book_minor_woods_trapper`).
- **Quarrymaster Thrain** — Issued lockdown order at *Golem-Shattered Quarry Ruin* (`book_minor_ironcrag_quarry`).
- **Bell-Keeper Alden** — Author of *Bell-Keeper's Last Litany* (`book_minor_ruins_chapel`).
- **Apprentice Veren** — Author of *Apprentice's Warning on the Crown* (`book_minor_ruins_study`).
- **Grand Champion Kael-Vorn** — Elite Champion Arena boss (Wave 7 `LICH_LORD`).

### E. Named Elite Quarries & Bosses
- **Open-World Elite Quarries (`ELITE_QUARRY_DEFS`):**
  1. `elite_aurelius_stag` — **Aurelius the Gilded Monarch** (Valenford NW `(78, 96)`, Stag, 135 HP)
  2. `elite_fenris_alpha` — **Fenris the Gloom-Fang** (Whispering Woods `(82, 74)`, Wolf, 175 HP)
  3. `elite_grimjaw_golem` — **Grimjaw the Mithril-Breaker** (Ironcrag `(168, 46)`, Golem, 240 HP)
  4. `elite_razortide_drake` — **Razortide the Reef Sovereign** (Sunlit Coast `(316, 236)`, Tide Drake, 195 HP)
  5. `elite_ignis_wyvern` — **Ignis the Cinder-Tyrant** (Ashen Caldera `(274, 88)`, Ash Wyvern, 280 HP)
  6. `elite_vaelor_knight` — **Lord Marshal Vaelor** (Haunted Ruins `(188, 258)`, Skeleton, 265 HP)
- **Additional Minor-Site Elites spotted in World Zones:** `elite_woods_treant_stalker`, `elite_ironcrag_quarry_warden`, `elite_ruins_bell_wraith`.
- **Dungeon & Astral Rift Bosses (`RIFT_BOSS_PRESETS`):**
  1. `boss_woods_warren` — **Elderroot Alpha** (*Warden of the Rootbound Deep*, Hollowroot Warren, 340 base HP)
  2. `boss_coast_cavern` — **Abyssal Tide-Drake** (*Sovereign of Sunken Tides*, Sunken Sea-Cavern, 410 base HP)
  3. `boss_ironcrag_mine` — **Mithril Core Colossus** (*Forged Heart of the Deep Vein*, Collapsed Mithril Mineshaft, 520 base HP)
  4. `boss_caldera_sanctum` — **Scorchwing Matriarch** (*Ash-Crowned Tyrant of the Rim*, Magma-Vein Sanctum, 590 base HP)
  5. `boss_ruins_catacombs` — **Pale Crown Warden** (*Keeper of the Ossuary Seal*, Catacombs of the Pale Crown, 650 base HP)
  6. `boss_malakor` — **Malakor the Lich Lord** (*Undying Sovereign of the Pale Crown*, Haunted Citadel, 760 base HP)
  - *Mythic Rift Scalars:* **Mythic I** (1.5x HP, 1.3x DMG, 2 Sigils), **Mythic II** (2.15x HP, 1.62x DMG, 4 Sigils), **Mythic III** (3.0x HP, 2.05x DMG, 8 Sigils).

---

## 5. World Geography, Dungeons, Minor Sites & Shrines

### Six Realms (`REALM_LORE_ENTRIES`)

| Biome | Danger Tier | Major Hubs & Dungeons | Secret Sanctum | Minor Sites |
|---|---|---|---|---|
| **Town of Valenford** (`VALENFORD`) | Sanctuary · Heart of the Accord | Guild Smithy, Town Hall & Armory, Sanctuary of Light, Mira's Apothecary, The Hearthstone Tavern, Fenna's Leather & Loom, Old Barnaby's Angler Shack | *(none)* | Silverwind Old Millhouse Ruins, Westfield Shepherd's Shack, Mossbank Watchman's Lean-to |
| **Whispering Woods** (`WOODS`) | Tier I · Woodland Frontier | Timberwatch Ranger Tower, **Hollowroot Warren** (`interior_woods_warren`) | **Starlight Sanctum** | Fernhollow Woodsman's Hut, Sylvan Waystone Ruin, Briarbrook Trapper's Shack |
| **Ironcrag Foothills** (`IRONCRAG`) | Tier II · Highland Mines | Eastern Watchtower Garrison, **Collapsed Mithril Mineshaft** (`interior_ironcrag_mine`) | **Smuggler's Sealed Vault** | Old Assay Office Shack, Golem-Shattered Quarry Ruin |
| **Sunlit Coast** (`COAST`) | Tier I · Maritime Trade & Coves | Sunlit Harbor Chandlery, Cliffside Tidewatch Tower, **Sunken Sea-Cavern** (`interior_coast_cavern`) | **Tidecaller Sanctum** | Driftwood Fisher's Hut, Sunken Sea-Chapel Ruin |
| **Ashen Caldera** (`CALDERA`) | Tier III · Volcanic Peaks | Caldera Forge Outpost, Ashen Watchtower, **Magma-Vein Sanctum** (`interior_caldera_sanctum`) | **Forgotten Ember Shrine** | Cinder-Scout's Refuge Hut, Sunken Dwarven Crucible Ruin |
| **Haunted Ruins** (`RUINS`) | Tier IV · Lich Stronghold | Scholar's Sealed Scriptorium, **Catacombs of the Pale Crown** (`interior_ruins_catacombs`), **Haunted Citadel** `(190,190)` | **Pale Crown Reliquary** | Warden's Overrun Watch-Shack, Bell-Keeper's Shattered Chapel, Shattered Arcanist's Study |

### Six Hidden Lore Shrines (`HIDDEN_LORE_SHRINES`)
Each grants a regional shrine blessing, unlocks its linked Chronicle + Rumor, and reveals a **nighttime ghost story** at Dusk/Night (`+8 Fame`, `+0.55 Runecraft XP`):
1. `lore_shrine_valenford` — **Silverwind Covenant Stele** `(144, 242)` — Phantom wagon driver counting crates of dwarven coal at midnight.
2. `lore_shrine_woods` — **Moss-Carved Elder Obelisk** `(84, 140)` — Hollow lantern-wisps of lost trail-wardens pointing toward Hollowroot.
3. `lore_shrine_ironcrag` — **Stonewarden Boundary Cairn** `(296, 208)` — Spectral pickaxes ringing inside abandoned shafts on freezing nights.
4. `lore_shrine_coast` — **Sunken Mariner Pillar** `(94, 218)` — Ghostly brass bell warning ships from Sunken Sea-Cavern reefs.
5. `lore_shrine_caldera` — **Ember-Oath Monolith** `(122, 142)` — Crimson silhouettes of old deep-mine smiths guarding mithril veins.
6. `lore_shrine_ruins` — **Weeping Bell Reliquary** `(112, 120)` — Pale blue embers & phantom roll-call of garrison knights before the Pale Crown.

### Homestead System (`HomesteadAndDeedsData.kt`)
- **Acquisition:** `homestead_deed` (*Homestead Land Deed*) — 100,000g+ from Mayor Aldric III OR Field-Crafted (Tinkering 25+: 80 Oak, 45 Yew, 60 Iron, 35 Steel, 45 Hide, 30 Coal, 8 Jade). Claims a permanent `9x9` plot in any biome outside 9 formal settlement exclusion zones.
- **Tiers:** Tier 1 (*Wayfarer Camp*, 5 decor options: Lantern, Planter, Bench, Barrels, Pennant) → Tier 2 (*Timber Cottage*, 240g + materials + Lumberjacking 15) → Tier 3 (*Grand Manor*, 580g + materials + Blacksmithing 30).
- **Wings (`HOMESTEAD_UPGRADE_DEFS`):** `HEARTH`, `ALCHEMY`, `FORGE`, `TROPHY_VAULT` (displays 5 boss trophies for passive buffs), `COMPANION_GARDEN`.

---

## 6. Background Lore Archive

### A. Readable Books, Tablets & Charters (`LORE_BOOKS` — 39 Total)
- **Valenford (9):** `book_accord_charter`, `book_town_toll_ledger`, `book_smithy_alloy_manual`, `book_sanctuary_hymnal`, `book_mira_herbarium`, `book_tavern_almanac`, `book_tanners_pattern_book`, `book_silverwind_tide_almanac`, `book_malakor_fall_record`.
- **Frontier Hubs (10):** `book_timberwatch_patrol_log`, `book_hollowroot_field_notes`, `book_saltreach_tide_ledger`, `book_tidewatch_signal_manual`, `book_ironcrag_garrison_roll`, `book_mithril_shaft_survey`, `book_borin_obsidian_notes`, `book_magma_vein_seal_chronicle`, `book_pale_crown_treatise`, `book_scriptorium_last_dispatches`.
- **5 Boss-Sealed Inner Sanctum Tablets:** `book_sanctum_hollowroot_tablet` (*Sylvan Accord*), `book_sanctum_seacavern_tablet` (*Maritime Oath*), `book_sanctum_mithrilmine_tablet` (*Highland Forge-Vow*), `book_sanctum_magmavein_tablet` (*Volcanic Quench*), `book_sanctum_catacombs_tablet` (*Uncrowned Arcanist*).
- **15 Minor-Site Volumes:** `book_minor_val_mill`, `book_minor_val_shepherd`, `book_minor_val_leanto`, `book_minor_woods_hermit`, `book_minor_woods_shrine`, `book_minor_woods_trapper`, `book_minor_coast_fisher`, `book_minor_coast_chapel`, `book_minor_ironcrag_assay`, `book_minor_ironcrag_quarry`, `book_minor_caldera_scout`, `book_minor_caldera_crucible`, `book_minor_ruins_watch`, `book_minor_ruins_chapel`, `book_minor_ruins_study`.

### B. Rumors (`RUMOR_ENTRIES` — 42 Total)
- **24 Core Rumors:** `valenford_halls`, `frontier_highways`, `ironcrag_vane_pact`, `woods_shrine_choice`, `mira_ledger_interest`, `lich_citadel_ledger`, `smugglers_cove_stash`, `caldera_volcanic_anvil`, `taming_lures_secrets`, `resurrection_corpse_rules`, `reputation_fame_ways`, `survival_brook_rest`, `old_forge_accord`, `timberwatch_hollowroot`, `tidewatch_lighthouse_notes`, `veyra_malakor_notes`, `tavern_crown_and_bones`, `minstrel_hearth_ballads`, `night_watch_restitution`, `valenford_civic_honors`, `valenford_seasonal_festivals`, `valenford_proving_grounds`, `astral_rift_obelisks`, `valenford_camp_homestead`.
- **6 Minor-Site Rumors:** `rumor_minor_val_shepherd`, `rumor_minor_woods_hermit`, `rumor_minor_coast_fisher`, `rumor_minor_ironcrag_assay`, `rumor_minor_caldera_scout`, `rumor_minor_ruins_watch`.
- **12 Hidden Spell Rumors (`HIDDEN_SPELL_RUMORS`):** `rumor_spell_lumina` (`LUMINA_ORB`), `rumor_spell_pebble` (`PEBBLE_LASH`), `rumor_spell_sunflare` (`SUNFLARE_RING`), `rumor_spell_bone` (`BONE_VOLLEY`), `rumor_spell_phase` (`PHASE_BLINK`), `rumor_spell_frostbite` (`FROSTBITE_RING`), `rumor_spell_eclipse` (`ECLIPSE_RAY`), `rumor_spell_sanctified` (`SANCTIFIED_NOVA`), `rumor_spell_chrono` (`CHRONOSTASIS_PULSE`), `rumor_spell_void` (`VOID_SINGULARITY`), `rumor_spell_phoenix` (`PHOENIX_ASCENSION`), `rumor_spell_omnicast` (`SOVEREIGN_OMNICAST`).

### C. Hearth-Letters (`HEARTH_LETTERS` — 8 Total, Phase D)
1. `letter_bramwell_welcome` — *A Warm Seat by the Hearth* (Starter letter, Innkeeper Bramwell)
2. `letter_mira_spring` — *Notes on the Eastern Spring* (Unlocked by `mystery_eastern_wellspring`)
3. `letter_barnaby_bell` — *The River Keeps Good Time* (Unlocked by `mystery_silverwind_bell`)
4. `letter_mirella_cove` — *Lanterns Above the Tide* (Unlocked by `mystery_red_tide_lanterns`)
5. `letter_orin_echoes` — *Addendum to the First Accord* (Unlocked by `mystery_first_arcanist`)
6. `letter_fenna_stitch` — *Waxed Seams for Storm Season* (Fenna the Tanner)
7. `letter_starfall_watcher` — *Folded Slip Under a Waystone* (Anonymous Stargazer)
8. `letter_blood_moon_vigil` — *Sanctuary Warning Slip* (Preceptor Elara)

### D. Seasonal Festivals (`SEASONAL_FESTIVALS`) & Sky Anomalies (`WORLD_ANOMALY_DEFS`)
- **4 Festivals (7 in-game days per season):**
  - **Spring Blossom Fair** (`FESTIVAL_BLOOM`): `+15% Gather Yield, +15% Stam Regen, +12% Loot & Tame Luck` — *Honey-Blossom Tart*, *Vernal Blossom Crown*.
  - **Summer Sunfire Tourney** (`FESTIVAL_SUNFIRE`): `+12% Weapon/Spell DMG, +8% Crit, Fire Immunity` — *Sunfire Pepper Skewer*, *Sunfire Tourney Signet*.
  - **Autumn Lantern Harvest** (`FESTIVAL_HARVEST`): `+18% Skill XP, +18% Loot Luck, +12% Carry Capacity` — *Lantern-Spiced Harvest Cider*, *Amber Lantern Bangle*.
  - **Winter Frosthearth Feast** (`FESTIVAL_FROSTHEARTH`): `+25 Max HP, +10 DEF, +25% MP Regen, Cold Immunity` — *Frosthearth Spiced Pudding*, *Frosthearth Evergreen Pendant*.
- **6 Dynamic Sky Anomalies (Phase C):**
  1. `STARFALL` (*Starfall Shower*, Night): `+18% Magery & Cartography XP`, spawns *Star-Glass Shards* (`fey_dust`).
  2. `BLOOD_MOON` (*Blood Moon Vigil*, Night): Foes `+15% DMG`, `+30% Rare Loot`, `+25% Essence`, `+15% Combat XP` (`ectoplasm`).
  3. `KING_TIDE` (*King Tide & Singing Mist*, Day/Night, Coast/Valenford): `+25% Rare Fishing`, surfaces relics, triggers `mystery_silverwind_bell` clue.
  4. `BLOSSOM_DRIFT` (*Amber Blossom Drift*, Day, Valenford/Woods): `+25% Flora yield`, `+20% Stam Regen`, `+15% Taming Calm` (`arcane_herb`).
  5. `THUNDER_CHARGE` (*Thunderhead Charge*, Day): Lightning rings charge veins for `+35% Mining yield` (`mithril_ore`).
  6. `EMBER_STORM` (*Cinder Ember-Storm*, Day, Caldera/Ironcrag): `+20% Blacksmithing & Smelting XP`, drifts `obsidian_shard`, mild heat exposure.

### E. Treasure Chains (`TREASURE_CHAIN_DEFS`) & Riddle Treasures
- **4 Multi-Stage Treasure Chains:** `chain_tidecaller_meridian` (*The Tidecaller's Meridian*), `chain_elderwood_survey` (*Charter of the Silver Stag*), `chain_ironcrag_vault` (*Durn's Lost Mithril Ledger*, Carto 20+), `chain_archon_atlas` (*The Pale Crown Grand Survey*, Carto 35+).
- **15 Curated Treasure Spots** across Woods/Coast/Ironcrag/Caldera/Ruins, **12 Riddle Treasures**, and **10 Dungeon Wing/Alcove/Sanctum Treasures**.

### F. Bestiary (`BeastData.kt` — 31 Tameable + Untameable Lich Lord & 2 Humans)
- Non-tameable: `BANDIT`, `BANDIT_ARCHER`, `LICH_LORD` (sentient undead sovereign).
- T1 Common (Lv 0–18): Meadow Hare, Coastal Gull, Mossback Turtle, Red Fox, Peregrine Falcon, Reef Pinchcrab.
- T2 Wild (Lv 20–38): Lumimoth, Sylvan Stag, Craghorn Ram, Aether Jelly, Tusked Boar, Timber Wolf, Ironback Grizzly.
- T3 Rare (Lv 40–58): Lantern Wisp, Starlight Fawn, Tidepool Drake, Crystal Vulpine, Thornbound Bramble, Ember Salamander.
- T4 Elite (Lv 62–77): Risen Skeleton, Stormcrest Griffin, Gloom Stalker, Frostmane Manticore, Ashwing Wyvern, Runed Stone Golem.
- T5 Mythic/Apex (Lv 80–98): Moonveil Unicorn, Cinderborn Phoenix, Tidebound Leviathan, Obsidian Behemoth, Astral Sentinel, Elder Void-Dragon.

---

## 7. Item, Gear, Relic, Set & Consumable Catalog

> **251 explicit `GameItem` templates** verified across `game/data/*.kt` (plus procedural crafting materials).

### A. Quest & Key Saga Items (`ItemsAndLoadouts.kt`)
- `dwarven_coal` **Dwarven Ember-Coal:** Rare blue-burning coal sought by Master Torin of Valenford.
- `blighted_heartwood` **Blighted Heartwood:** Dark sap-infused wood pulsing with ancient forest magic.
- `tax_ledger` **Sealed Tax Ledger:** Contains incriminating tariff records from Valenford Market.
- `sylvan_accord_seal` **Sylvan Accord Seal:** Carved emerald-yew seal of the First Accord recovered from Whispering Woods.
- `tidecaller_nav_seal` **Tidecaller Navigation Seal:** Salt-silver mariner astrolabe seal of the First Accord recovered from Sunlit Coast.
- `highland_stone_heart` **Highland Stone-Heart:** Runed dwarven ironstone seal of the First Accord claimed in Ironcrag Foothills.
- `reforged_anvil_core` **Reforged Anvil Core:** All three Accord Seals tempered with Caldera mithril and obsidian by Hermit Smith Borin. Shatters Malakor's bone-wards.
- `shattered_pale_crown` **Shattered Pale Crown:** The cracked bone-and-obsidian diadem wrenched from Malakor the Lich Lord.
- `consecrated_oil` **Consecrated Vigil Oil:** Blessed lantern oil from Healer Elara for wandering road healers.
- `silverwind_toll_bell` **Silverwind Bridge Bell:** Verdigris-stained bronze bell stamped with Valenford's founding mint seal.
- `smuggler_cipher` **Smuggler Signal Cipher:** Coded coastal lantern tables used by Cove Smugglers.
- `durn_survey_deed` **Durn's Basalt Claim Deed:** Iron-bound mining charter proving Durn's grandfather staked the northern seam.
- `malakor_journal` **Malakor's Pre-Fall Journal:** Faded arcane notes written before Malakor claimed the Pale Crown.
- `fenna_leather_bundle` **Fenna's Smithy Apron Bundle:** Heavy oiled leather forge aprons stitched to settle Fenna's debt with Torin.
- `accord_sovereign_signet` **Signet of the Reforged Accord:** Legendary heirloom honoring the hero who united Valenford's Six Realms.

### B. 5 Dungeon Inner-Sanctum Relics (`DUNGEON_RELIC_TEMPLATES`)
- `relic_elderroot_spear` **Elderroot Hunting Spear** — Sylvan Relic from Hollowroot Warren (24 DMG, +14% Crit).
- `relic_tidecaller_crossbow` **Tidecaller Boarding Crossbow** — Maritime Relic from Sunken Sea-Cavern (28 DMG, +16% Crit).
- `relic_ironcrag_warhammer` **Ironcrag Breaker Warhammer** — Highland Relic from Collapsed Mithril Mine (34 DMG, +12% Crit).
- `relic_cinderheart_greatsword` **Cinderheart Runed Greatsword** — Volcanic Relic from Magma-Vein Sanctum (40 DMG, +6 Magic, +15% Crit).
- `relic_palecrown_signet` **Pale Crown Accord Signet** — Pre-fall Arcanist ring from Catacombs (8 DMG, 7 ARM, +14 Magic, +12% Crit).

### C. 5 Boss-Tier Legendary Forge Sets (`BOSS_LEGENDARY_SETS`)

| Set Name (Realm) | Trophy Required | 2-Piece Bonus | 4-Piece Bonus | Pieces |
|---|---|---|---|---|
| **Warden of the Woods** (`WOODS`) | `trophy_elderwood_antler` | +12% Move Speed · +14% Crit | *Sylvan Mending:* 24% on hit heal 10 HP & cleanse Poison | Heartwood Gale-Bow, Sylvan Ranger Brigandine, Antler-Crest Stalker Hood, Mantle of the Whispering Canopy |
| **Tidebreaker Corsair** (`COAST`) | `trophy_abyssal_tidescale` | +14% Atk Speed · +25% Rain Insul · +8% Crit | *Tidal Cleave:* Crits splash 38% bonus DMG | Tidebreaker Cutlass, Storm-Scale Captain Hauberk, Abyssal Corsair Bicorne, Riptide Parry-Dirk |
| **Ironcrag Juggernaut** (`IRONCRAG`) | `trophy_ironcrag_core` | *(High DEF/Poise bastion)* | *(Juggernaut wall)* | Warhammer/Plate: Highland Bastion Cuirass, Runecore Greathelm, Cragwall Tower Shield |
| **Cinderlord Sovereign** (`CALDERA`) | `trophy_cinderheart_gland` | +18% All DMG · +35% Heat Insul | *Infernal Sovereign:* Ignite Burn & Magma Nova on kill | Ember-Sovereign Claymore, Obsidian Drake-Plate, Cinder-Crown Visor, Ash-Wyvern Mantle |
| **Pale Crown Arcanist** (`RUINS`) | `trophy_palecrown_shard` | +24 Arcane · +35 Max MP · +25% MP Regen | *Aether Siphon:* Spells siphon 8% DMG as HP/MP, -18% CD | Scepter of the Pale Crown, Archivist Vestments of Eternity, Diadem of the Shattered Veil, Phylactery Aether-Band |

### D. Proc Runes & Grand Gem Runes (`EXPANDED_RUNE_ETCH_RECIPES`)
- **6 Realm Proc Runes:** `rune_sylvan_leech` (22% drain 8 HP), `rune_stormchain` (24% lightning arc), `rune_frost_shatter` (Chill + 22% shatter DMG), `rune_magma_ignition` (25% ember splash + Burn), `rune_soul_siphon` (25% +6 MP, +20% vs Undead), `rune_valenford_aegis` (20% ward heal 12 HP/10 Stam).
- **4 Grand Gem Runes:** `rune_grand_garnet` (+25% Execute vs <35% HP & Bleed), `rune_grand_sunstone` (30% radiant burst), `rune_grand_amethyst` (22% +14 MP & shock), `rune_grand_heartwood` (16 thorns DMG & heal 5 HP).

### E. Notable Specialty Categories
- **Subterfuge (`SubterfugeAndCrimeData.kt`):** `smoke_pellet` (*Shadow Smoke Pellet*), `forged_watch_writ` (*Forged Watch Writ*, erases up to 150g Bounty), `cutpurse_gloves` (*Velvet Cutpurse Gloves*), `shadow_hood` (*Nightstalker Hood*), `shadow_cloak` (*Silkhand Shadow Cloak*).
- **Resources, Gems & Linings (`ItemsAndLoadouts.kt`, `SurvivalAndGatheringData.kt`):** Copper/Iron/Mithril ores & ingots, Steel Ingot, Obsidian Shard, Forge Coal, Oak/Yew Timber, Gnarled Heartwood, Cured Hide, Moonleaf Herb (`arcane_herb`), Luminous Fey-Pollen (`fey_dust`), Venomous Fang Sac, Spectral Ectoplasm, Cinderheart Scale, Golden Amber Resin, Dewdrop Pearl, Rough Garnet, Star Sapphire, Caldera Sunstone, Void Amethyst, Forest Jade, Blood Ruby, Arcane Fire Opal; Linings (`lining_shadowweave`, `lining_stormpelt`, `lining_runesilk`); Artificer devices (`artificer_ward_core`, `construct_automaton_core`); reusable Camp Gear (`camp_bedroll`, `camp_tent`, `camp_brazier_kit`).
- **Taming Lures:** `taming_treat`, `silken_snare`, `rune_tether`, `ember_lure`, `soul_seal`.
- **Oils, Arrows, Elixirs & Bombs:** Blade Oils (`oil_fire`, `oil_frost`, `oil_venom`, `oil_silver`), Elemental Arrows (`copper_arrow`, `iron_arrow`, `mithril_arrow`, `arrow_fire`, `arrow_frost`, `arrow_venom`, `arrow_silver`), Combat Elixirs (`elixir_keen_eye`, `elixir_archmage_surge`, `elixir_ironbark_bulwark`, `elixir_berserk`, `elixir_fire_ward`, `elixir_frost_skin`, `elixir_stamina_surge`, `elixir_venom_edge`, `elixir_treasure_luck`), Utility Tonics (`tonic_prospector_fortune`, `tonic_weather_balm`), Bombs (`bomb_cinderblast`, `bomb_rimeshatter`, `bomb_blightcloud`, `bomb_aethershock`).
- **Regional Signature Meals & Feasts:** `valenford_hearth_pie`, `elderwood_venison_stew`, `ironcrag_miner_stout`, `sunlit_saffron_bisque`, `caldera_cinder_chili`, `ruins_astral_nectar`, `meal_smoked_trout_platter`, `meal_saltreach_seastew`, `meal_accord_banquet`, `meal_leviathan_feast`, `angler_crown_chowder`, `seared_fillet`, `harbor_chowder`.
- **Fishing Ecosystem (`FishingExpansionData.kt` & `FishingItemTemplates.kt`):** 27 fish species across Tiers I–V (from `fish_minnow` to `fish_celestial_leviathan`), 6 level-gated rods (Oak → Astral Sovereign), 11 visible angler accessories, 10 lures/baits, 8 salvageable trash items, 4 sunken chests, 4 sunken curios, 4 sunken lore scrolls, 4 cursed haunted catches.
- **Regional Cartography Artifacts (`CartographyExpansionData.kt`):** `carto_brass_compass`, `carto_horizon_cloak`, `carto_aether_spyglass`, `carto_winged_boots`, `carto_chart_coat`, `carto_relic_signet`, `riddle_treasure_scroll`, `expedition_chain_ledger`.

---

## 8. Comprehensive Quest, Mystery & Contract Logic Map

### A. Main Story Saga — `main_accord_saga` (*The Reforged Accord*)
- **Category:** `MAIN_STORY` | **Givers:** Chronicler Orin & Master Torin | **Region:** All 6 Realms

| Stage | Act Label | Prerequisite / Trigger | Step Objective | Transition / Branch / Rewards |
|---|---|---|---|---|
| `0` | Prologue | Start of game | Speak with Chronicler Orin (Town Hall) or Master Torin (Smithy) | `npc_orin_archivist`: Sets stage `1`, unlocks `chronicle_accord` & `old_forge_accord` |
| `1` | Act I · Embers of the Accord | `stage == 1` | Read `book_accord_charter` on Town Hall Lectern, return to Orin | Sets stage `2`, **+20 Fame, +2.0 Cartography XP** |
| `2` | Act II · The Sylvan Seal | `stage == 2` | Woods boss/elite OR Hollowroot Warren chest drops `sylvan_accord_seal`; OR turn in after `whispering_blight == 99` via Lyra | **Via Orin** (requires `sylvan_accord_seal`): stage `3`, **+180g, +40 Fame**. **Via Lyra** (if `whispering_blight.stage == 99`): gives `sylvan_accord_seal`, stage `3`, **+35 Fame**. |
| `3` | Act III · Tides of Silverwind | `stage == 3` | Coast boss/elite/Bandit/Tide Drake OR Coast chest drops `tidecaller_nav_seal` | **Via Orin** (requires `tidecaller_nav_seal`): stage `4`, **+220g, +50 Fame** |
| `4` | Act IV · The Ironcrag Oath | `stage == 4` | Defeat Grimjaw / Ironcrag boss / elite for `highland_stone_heart` **OR** pay Chief Vane `3x steel_ingot` | **Via Orin** (requires `highland_stone_heart`): stage `5`, **+280g, +60 Fame**. **Via Vane** (`-3x steel_ingot`): gives `highland_stone_heart`, stage `5`, **+50 Fame**. |
| `5` | Act V · The Mentor's Anvil | `stage == 5` | Visit Hermit Smith Borin in Ashen Caldera; carry `2x mithril_ingot` *(waived if Ignis defeated)* | Gives `reforged_anvil_core`, stage `6`, **+90 Fame, +4.0 Blacksmithing XP** |
| `6` | Act VI · Council of Valenford | `stage == 6`, requires `reforged_anvil_core` | Pledge Accord to **1 of 3 Factions** | **`guild_compact` (Torin):** stage `7`, +320g, +65 Fame, +20 Rep. **`guild_compact` (Aldric):** stage `7`, +350g, +65 Fame, +20 Rep. **`arcane_covenant` (Mira):** stage `7`, +300g, +65 Fame, +4x `mana_potion`. **`frontier_charter` (Lyra):** stage `7`, +340g, +70 Fame, +3x `waystone_charge`. |
| `7` | Act VII · Pale Crown Wards | `stage == 7` | Consult Scholar Veyra in Ruins Scriptorium (after Catacombs/Vaelor) | Sets stage `8`, **+85 Fame** |
| `8` | Act VIII · Reckoning at the Citadel | `stage == 8` | Defeat `EnemyKind.LICH_LORD` (Malakor) at Haunted Citadel `(190, 190)` | Auto-grants `shattered_pale_crown`, sets stage `9` (`CombatAndActions.kt:452`) |
| `9` | Act IX · Fate of the Crown | `stage == 9`, requires `shattered_pale_crown` | Choose the Crown's fate in Valenford (**consumes Crown**) | **`shatter_crown` (Torin):** stage `99`, +800g, +250 Fame, +50 Rep, `accord_sovereign_signet`, +6.0 Smithing XP. **`seal_crown` (Elara):** stage `99`, +800g, +250 Fame, +55 Rep, `accord_sovereign_signet`, +6.0 Magery XP. **`bind_crown` (Mira):** stage `99`, +950g, +260 Fame, **-20 Rep**, `accord_sovereign_signet`, +6.5 Magery XP. All unlock `chronicle_accord_reforged`. |
| `99` | Epilogue · Legend of Valenford | Complete | *(Finished)* | Counts toward `deed_accord_saga` (+450g, +220 Fame, +40 Rep, +18 HP, +12 MP, +4% DMG) |

### B. Core & Expanded Side Quests (`SIDE_QUEST` — 16 Total)

| Quest ID | Title | Giver | Prereq / Acceptance | Step Objectives & Flags | Branches & Exact Rewards |
|---|---|---|---|---|---|
| `fractured_anvil` | The Fractured Anvil | Master Torin | Talk to Torin (`stage 0→1`, unlocks `chronicle_ironcrag`) | Stage 1: Recover `dwarven_coal` from Ironcrag bandits OR trade `3x steel/iron_ingot` to Chief Vane | **`guild_loyalist` (Torin, `-1x dwarven_coal`):** +140g, +3x `steel_ingot`, unlocks `chronicle_accord`. **`bandit_pact` (Vane, `-3x iron_ingot`):** +220g, +2x `obsidian_shard`. **`bandit_pact` (Vane, Mercantile 25+, `-3x iron_ingot`):** +340g, +2x `mithril_ingot`. CompleteQuest grants +35 Fame, +15 Rep (or **-10 Rep** on `bandit_pact`). |
| `whispering_blight` | Shadows in Whispering Woods | Captain Lyra | Talk to Lyra (`stage 0→1`, unlocks `woods_shrine_choice`, `chronicle_blight`) | Stage 1: Resolve Ancient Grove Shrine `(190, 52)` via `handleShrineResolution` (`stage→2`). Purify: +14 Rep, full HP/MP, +1.2 Magery. Harvest: -12 Rep, +3 `fey_dust`, +3 `arcane_herb`, +1.4 Magery. | **`purified` (Lyra, requires Magery 15+):** +130g, +4x `yew_timber`. **`harvested` (Lyra, `-1x blighted_heartwood`):** +95g, +2x `obsidian_shard`. |
| `mayors_ledger` | The Mayor's Missing Ledger | Mayor Aldric III | Talk to Aldric III (`stage 0→1`, unlocks `lich_citadel_ledger`, `chronicle_malakor`) | Stage 1: Defeat Malakor (`boss_malakor`, drops `tax_ledger`, sets `stage→2`) | **`returned_to_mayor` (Aldric III, `-1x tax_ledger`):** +260g, +2x `mithril_ingot`. **`sold_to_mira` (Mira, `-1x tax_ledger`):** +320g, +3x `healing_potion`, unlocks `mira_ledger_interest`, **-10 Rep** (+ potion discount). |
| `hearth_and_grain` | Hearthbread for the Watch | Innkeeper Bramwell | Talk to Bramwell (`stage 0→1`) | Stage 1: Deliver `2x hearth_bread` OR `2x roasted_venison` to Captain Lyra (`stage→2`, +10/+12 Rep) | Return to Bramwell (`stage→99`): **+120g, +22 Fame, +12 Rep, +2x `valenford_hearth_pie`, +2.5 Cooking XP** |
| `tanners_craft` | Hides of the Meadow | Fenna the Tanner | Talk to Fenna (`stage 0→1`) | Stage 1: Give `4x cured_hide` + `2x oak_timber` to Fenna → gives `fenna_leather_bundle` (`stage→2`). Deliver bundle to Torin (`stage→3`, +8 Rep, +1.5 Smithing XP). | Return to Fenna (`stage→99`): **+145g, +25 Fame, +12 Rep, +1x `ranger_hood`, +2.8 Tailoring XP** |
| `bell_of_silverwind` | The Drowned Bridge Bell | Old Barnaby | Talk to Barnaby (`stage 0→1`) | Stage 1: Catch 3 fish in Silverwind Brook (`subGoal=3` → awards `silverwind_toll_bell`). Stage 2: Read `book_town_toll_ledger` (`CraftingEconomyAndQuests.kt:1017` → `stage=3`). | Return to Barnaby (`-1x silverwind_toll_bell`, `stage→99`): **+185g, +32 Fame, +14 Rep, +3x `lure_fey`, +3.2 Fishing XP, unlocks `chronicle_sunken_mint`** |
| `apprentice_reagents` | Moonleaf & Mortar | Alchemist Mira | Talk to Mira (`stage 0→1`) | Stage 1: Carry `3x arcane_herb` (Moonleaf) | Turn in to Mira (`-3x arcane_herb`, `stage→99`): **+155g, +28 Fame, +2x `elixir_fire_ward`, +3.0 Alchemy XP** |
| `sanctuary_vigil` | Lanterns Against the Dusk | Healer Elara | Talk to Elara (`stage 0→1`, grants `2x consecrated_oil`) | Stage 1: Give `1x consecrated_oil` to Linnea `(102, 186)` (`stage→2`, +8 Rep). Stage 2: Give `1x consecrated_oil` to Galen `(180, 228)` (`stage→3`, +10 Rep). | Return to Elara (`stage→99`): **+165g, +35 Fame, +22 Rep, +3x `healing_potion`, +2.5 Magery XP** |
| `chronicle_of_stones` | Echoes of the Six Waystones | Chronicler Orin | Talk to Orin (`stage 0→1`) | Stage 1: Attune 4+ Waystones & read 3+ lore books | Return to Orin (`stage→99`): **+240g, +45 Fame, +4x `waystone_charge`, +4.0 Cartography XP** |
| `timberwatch_wolf_bane` | Howls of Hollowroot | Watch-Scout Kaelen | Talk to Kaelen (`stage 0→1`) | Stage 1: Kill 4 Wolves/Thorn Sprites OR slay `elite_fenris_alpha` in Woods (`subGoal=4`) | Return to Kaelen (`stage→99`): **+195g, +40 Fame, +15 Rep, +2x `elderwood_venison_stew`, +3.0 Archery XP** |
| `trapper_snare_line` | Furs & Fey-Dust | Trapper Yara | Talk to Yara (`stage 0→1`) | Stage 1: Deliver `3x cured_hide` **OR** `2x fey_dust` | **Hide:** +170g, +35 Fame, +3x `silken_snare`, +3.2 Taming XP. **Fey Dust:** +210g, +40 Fame, +2x `rune_tether`, +3.8 Taming XP. |
| `smugglers_beacon` | Lanterns of Smuggler's Cove | Tide-Watch Mirella | Talk to Mirella (`stage 0→1`) | Stage 1: Defeat Coast Bandit/Tide Drake/boss OR loot Coast chest → grants `smuggler_cipher` (`stage→2`) | **`harbor_honor` (Mirella, `-1x smuggler_cipher`):** +230g, +45 Fame, +20 Rep, +2x `sunlit_saffron_bisque`, +3.0 Cartography XP. **`corin_deal` (Corin, `-1x smuggler_cipher`):** +290g, +35 Fame, **-8 Rep**, +2x `lure_mithril`, +3.0 Mercantile XP. |
| `durns_mithril_claim` | The Lost Claim of Ironcrag | Prospector Durn | Talk to Durn (`stage 0→1`) | Stage 1: Slay 3 Ironcrag Golems/Bandits OR `elite_grimjaw_golem` (`subGoal=3`) + bring `2x iron_ingot` | Return to Durn (`-2x iron_ingot`, `stage→99`): **+250g, +50 Fame, +15 Rep, +2x `mithril_ingot`, +3.5 Mining XP** |
| `borins_obsidian_temper` | Trial of the Volcanic Anvil | Hermit Smith Borin | Talk to Borin (`stage 0→1`) | Stage 1: Bring `1x wyvern_scale` (Cinderheart Scale) **OR** defeat `elite_ignis_wyvern` & bring `2x obsidian_shard` | Return to Borin (`stage→99`): **+320g, +65 Fame (+75 with Ignis), +2x `caldera_cinder_chili`, +4.5 Blacksmithing XP** |
| `veyras_sealed_tomes` | Pages of the Fallen Arcanist | Scholar Veyra | Talk to Veyra (`stage 0→1`) | Stage 1: Defeat Vaelor/boss/Lich/Skeleton (45%) OR loot Ruins chest → grants `malakor_journal` (`stage→2`) | Return to Veyra (`-1x malakor_journal`, `stage→99`): **+380g, +80 Fame, +2x `ruins_astral_nectar`, +5.0 Magery XP, unlocks `chronicle_malakor`** |
| `sanctums_of_the_six` | Vaults Beyond the Map | Chronicler Orin | Talk to Orin (`stage 0→1`) | Stage 1: Discover 2+ Secret Sanctums across frontier biomes | Return to Orin (`stage→99`): **+360g, +75 Fame, +3x `treasure_map`, +5.0 Cartography XP** |

### C. Minor-Site Errand Quests (`MINOR_SITE_QUESTS` — 6 Total)

| Quest ID | Title | Giver (Location) | Stage 1 Requirement | Exact Reward (`stage→99`) |
|---|---|---|---|---|
| `westfield_wolf_scare` | Wolves at Westfield Fold | Old Shepherd Tomas (Valenford) | Kill 3 Fox/Wolf/Boar in Valenford (`subGoal=3`) | +110g, +20 Fame, +10 Rep, +3x `taming_treat`, +2.2 Survival XP |
| `fernhollow_yew_wards` | Yew Stakes for Fernhollow | Old Woodsman Garret (Woods) | Turn in `3x yew_timber` | +145g, +28 Fame, +12 Rep, +2x `silken_snare`, +2.8 Lumberjacking XP |
| `driftwood_tide_nets` | Crabs in the Tide Nets | Fisherwoman Maris (Coast) | Kill 3 Crab/Tide Drake in Coast (`subGoal=3`) | +160g, +30 Fame, +12 Rep, +3x `lure_copper`, +3.0 Fishing XP |
| `assay_ore_samples` | Highland Assay Weights | Retired Assayer Halvard (Ironcrag) | Turn in `3x iron_ore` | +190g, +35 Fame, +14 Rep, +2x `steel_ingot`, +3.2 Mining XP |
| `caldera_salamander_watch` | Salamanders by the Rim | Ash-Scout Veylan (Caldera) | Kill 3 Salamander/Wyvern in Caldera (`subGoal=3`) | +240g, +45 Fame, +15 Rep, +2x `elixir_fire_ward`, +3.5 Tactics XP |
| `ruins_signal_lanterns` | Lanterns for the North Watch | Scout-Initiate Pell (Ruins) | Kill 3 Skeleton/Gloom Stalker in Ruins (`subGoal=3`) + turn in `2x ectoplasm` | +280g, +55 Fame, +18 Rep, +2x `oil_silver`, +3.8 Parrying XP |

### D. Phase A Clue-Chained Mysteries (`MYSTERY_DEFINITIONS` — 4 Total)

| Mystery ID | Tone / Region | 3 Clue Triggers | Choices → Aftermath Tag & Rewards | Letter Unlocked |
|---|---|---|---|---|
| `mystery_eastern_wellspring` | Grounded Mystery · Valenford | `book_mira_herbarium` (or `npc_mira`), enter `IRONCRAG`, `book_tavern_almanac` | **`well_expose` (`wellspring_exposed`):** +18 Rep, +35 Fame, +140g, +2.0 Mercantile. **`well_purify` (`wellspring_purified`):** +12 Rep, +30 Fame, +80g, +3.0 Alchemy, +3x `arcane_herb`. **`well_conceal` (`wellspring_concealed`):** -10 Rep, +15 Fame, +310g, +2.5 Subterfuge, +2x `ectoplasm`. | `letter_mira_spring` |
| `mystery_silverwind_bell` | Cozy Adventure · Valenford | `book_town_toll_ledger`, `book_silverwind_tide_almanac`, enter `COAST` or witness `KING_TIDE` | **`bell_restore` (`bell_restored`):** +24 Rep, +48 Fame, +180g, +2.5 Fishing. **`bell_mint` (`bell_salvaged`):** -4 Rep, +22 Fame, +390g, +2.0 Cartography. | `letter_barnaby_bell` |
| `mystery_red_tide_lanterns` | Dark Intrigue · Coast | `book_tavern_almanac`, enter `COAST`, `book_tanners_pattern_book` | **`red_watch` (`red_tide_broken`):** +20 Rep, +40 Fame, +210g, +2.0 Tactics. **`red_pact` (`red_tide_pact`):** -12 Rep, +25 Fame, +350g, +3.0 Subterfuge. | `letter_mirella_cove` |
| `mystery_first_arcanist` | Mythic Lore · Ruins | `book_accord_charter`, `book_smithy_alloy_manual` or `CALDERA`, enter `RUINS` or witness `STARFALL` | **`arc_preserve` (`arcanist_archived`):** +16 Rep, +55 Fame, +175g, +3.0 Magery. **`arc_absorb` (`arcanist_absorbed`):** -6 Rep, +42 Fame, +120g, +3.5 Runecraft, +3x `fey_dust`. | `letter_orin_echoes` |

### E. Rotating Guild Bounty Contracts (`rollExpandedBountyContracts`)
- **Hunt:** `bounty_wolves` (4), `bounty_bandits` (4), `bounty_skeletons` (4), `bounty_golems` (3), `bounty_drakes` (2), `bounty_sprites` (3).
- **Fish:** `bounty_trout` (4), `bounty_snapper` (3), `bounty_moonbass` (3).
- **Craft:** `bounty_forge_ingots` (3), `bounty_field_brews` (3), `bounty_hearth_feast` (4), `bounty_guild_tailor` (3).
- **Awakened Elite Bounties:** Dynamic `awakened_<eliteId>` contracts unlocked for every elite quarry already in `player.defeatedElites` (2.1x gold, +45 bonus fame, +18 rep, +3.2 Tactics XP).

---

## 9. Progression & Save Schema Reference (`saveSchemaVersion = 1`)

- **Immutable Compiled Registries (`com.example.game.data`):** `GameSchemas.kt`, `NpcData.kt`, `QuestData.kt`, `LoreData.kt`, and `WorldRegistry.kt` (with debug-only `validateIntegrity()`).
- **Lightweight Save Progress Fields (`SaveRepository.kt`):**
  - `saveSchemaVersion = 1` (strictly enforced — legacy/mismatched/corrupt saves are wiped and reinitialized cleanly)
  - `activeQuestSteps` (`Map<String, Int>`), `completedQuestIds` (`Set<String>`), `unlockedLoreIds` (`Set<String>`), `worldFlags` (`Set<String>`)
- **Runtime Progression Collections (`PlayerState`):**
  - `reputation` / `fame` / `bountyGold`
  - `knownRumors`, `knownChronicles`, `discoveredRealms`, `discoveredStructures`, `attunedWaystones`
  - `defeatedElites`, `defeatedBosses`, `claimedRelicChests`, `unlockedMechanisms`
  - `readLoreBooks`, `resolvedLoreShrines`, `claimedRealmMilestones`, `unlockedCartographerRecipes`, `treasureHuntsCompleted`
  - `discoveredBlueprints`, `unlockedCraftingPerks`, `festivalsAttended`, `claimedDeeds`
  - `mysteryProgress`, `worldAftermathTags`, `bestiaryKills`, `discoveredAnomalies`, `receivedLetters`

---

## 10. Audit Findings — Resolution Status

All 8 audit items have been resolved in the Kotlin codebase:
1. **`"moonleaf_herb"` → `"arcane_herb"`** fixed in `ExpansionMysteriesData.kt`, `ExpansionAnomaliesAndBarksData.kt`, and `ExpansionWorldSystem.kt`.
2. **Stale turn-in status strings** fixed in `CombatAndActions.kt` (Tidecaller Seal & Highland Stone-Heart → Chronicler Orin; Smuggler Signal Cipher → Tide-Watch Mirella or Mariner Corin).
3. **`valenford_camp_homestead` rumor** updated in `LoreAndDirectoryData.kt` to match the `homestead_deed` economy (`100,000g+` / Tinkering `25+`).
4. **Overlapping names resolved:** `Fletcher Oswin`, `Vex "Silkhand" Locke`, `Apprentice Veren`, `Wandering Healer Linnea`, `Quarrymaster Thrain`; **Aldric I → II → III** lineage clarified.
5. **Fragmented factions consolidated** into 14 canonical factions (including `The Silkhand Network`).
6. **Missing `NpcProfile` entries** added for `npc_vex_fence` and `npc_mirek_fence`.
7. **Quest objective/dialogue gates synced** (`main_accord_saga` Act VI on `npc_vane`, `borins_obsidian_temper` Ignis/Cinderheart Scale check, `chronicle_of_stones`, and `trapper_snare_line`).
8. **Herbalism terminology cleaned up** (`Flora & Apothecary yield`).

---

## 11. Locked-In Canon Updates & Additions (NpcData · LoreData · QuestData)

### 11.1 Canonical Factions (10 Locked Strings)
All 52 NPC definitions in `NpcData.kt` now use exclusively these 10 canonical faction names:
1. `Guild of the First Anvil`
2. `Valenford Civic Council`
3. `Silverwind Collegium`
4. `Order of Light`
5. `Free Road Guild`
6. `Sunlit Mariners Guild`
7. `Silverwind Rangers`
8. `The Silkhand Network`
9. `Ironcrag Freebooters`
10. `Ironcrag Miners`

### 11.2 Newly Added Canon NPCs (+4 → 52 Total)
| ID | Name | Title | Faction | Location / Zone |
|---|---|---|---|---|
| `npc_pip_clerk` | **Archivist Pip** | Town Ledger Clerk | `Valenford Civic Council` | `valenford_town_hall` (`VALENFORD`) |
| `npc_brokk_envoy` | **Brokk Coppervein** | Deep-Gate Factor | `Ironcrag Miners` | `ironcrag_mine_camp` (`IRONCRAG`) |
| `npc_renna_shipwright` | **Shipwright Renna** | Reef-Hull Wright | `Sunlit Mariners Guild` | `coast_drydock_pier` (`COAST`) |
| `npc_malen_riftwatcher` | **Rift-Seer Malen** | Astral Surveyor | `Silverwind Collegium` | `roaming_valley_circuit` (`VALENFORD`) |

All roaming travelers (`traveler_caravan_merchant`, `traveler_wandering_scholar`, `traveler_pilgrim_healer`, `traveler_campfire_minstrel`, `traveler_bounty_hunter`, `traveler_rival_ranger`, and `npc_malen_riftwatcher`) now anchor to `zoneId = BiomeId.VALENFORD` with `defaultLocationId = "roaming_valley_circuit"`.

### 11.3 Notable Conditional Dialogue Hooks Added to `NpcData.kt`
- **Master Torin (`npc_torin`):** `torin_aftermath` (`HasFlag("aftermath_shatter_crown")`)
- **Chronicler Orin (`npc_orin_archivist`):** `orin_aftermath_arc` (`HasFlag("aftermath_arcanist_archived")`)
- **Alchemist Mira (`npc_mira`):** `mira_aftermath` (`HasFlag("aftermath_bind_crown")`)
- **Healer Elara (`npc_healer_town`):** `elara_aftermath` (`HasFlag("aftermath_seal_crown")`)
- **Old Barnaby (`npc_barnaby`):** `barnaby_bell_aftermath` (`HasFlag("aftermath_bell_restored")`)
- **Chief Vane (`npc_vane`):** `vane_accord_ally` (`AllOf(QuestAtStep("main_accord_saga", 6), HasFlag("choice_fractured_anvil_bandit_pact"))`)
- **Tide-Watch Mirella (`npc_mirella_coast`):** `mirella_aftermath` (`HasFlag("aftermath_red_tide_broken")`)
- **Quartermaster Mirek (`npc_mirek_fence`):** `mirek_red_pact` (`HasFlag("aftermath_red_tide_pact")`)

### 11.4 Newly Added Historical Lore Entries (+7)
| ID | Category | Title | Author | Region | Unlock Flag |
|---|---|---|---|---|---|
| `book_caldris_ley_treatise` | `BOOK` | *On Uncrowned Stone and Ley-Lines* | Magister Caldris the Uncrowned | `RUINS` | `lore_book_caldris_ley_treatise` |
| `book_dorak_ember_oath` | `BOOK` | *The Ember-Coal Oath of Thane Dorak* | Thane Dorak Stone-Heart | `IRONCRAG` | `lore_book_dorak_ember_oath` |
| `book_council_fracture_minutes` | `BOOK` | *Sealed Council Minutes · Year 104* | Chronicler Orin (Clerk) | `VALENFORD` | `lore_book_council_fracture_minutes` |
| `book_gilded_gale_manifest` | `BOOK` | *Cargo Manifest of the Gilded Gale* | Commodore Barret | `COAST` | `lore_book_gilded_gale_manifest` |
| `rumor_roric_basalt_seam` | `RUMOR` | *Prospector Roric's Northern Seam* | Prospector Durn | `IRONCRAG` | `lore_rumor_roric_basalt_seam` |
| `book_vaelor_garrison_orders` | `BOOK` | *Lord Marshal Vaelor's Final Dispatch* | Lord Marshal Vaelor | `RUINS` | `lore_book_vaelor_garrison_orders` |
| `rumor_kael_vorn_gauntlet` | `RUMOR` | *The Iron Gauntlet of Kael-Vorn* | Arena Master Gareth | `VALENFORD` | `lore_rumor_kael_vorn_gauntlet` |

### 11.5 Historical Attribution & Copy Fixes Applied in `LoreData.kt`
- `chronicle_accord`: Names **Forgemaster Dunstan**, **Thane Dorak Stone-Heart**, **Warden-Elder Elowen**, and **Admiral Isolde Tidecaller** as First Accord signers.
- `chronicle_caldera`: Names **Guildmaster Roderic Mercer** as the mining syndic who pierced magma against Hermit Smith Borin's warnings.
- `chronicle_sunken_storm_log`: Names **Commodore Barret** of the *Gilded Gale* as the captain who ignored the scarlet tide-lanterns.
- `chronicle_sunken_abyss`: Sets `author = "Tidewatcher Eamon"`.
- `chronicle_malakor`: Names **Mayor Aldric II** as the Council father beside Malakor.
- `book_town_toll_ledger`: Sets `author = "Bursar Aldric I"`.
- `book_minor_ironcrag_quarry`: Sets `author = "Quarrymaster Thrain"`.
- `book_minor_ruins_study`: Sets `author = "Apprentice Veren"`.
- `book_minor_val_leanto`: Adds roster note confirming young **Quartermaster Vane**'s loyal Valenford Watch service under **Warden Hal**.
- `valenford_camp_homestead`: Confirms **Homestead Land Deed** copy (`100,000g+` from **Mayor Aldric III** or Field-Crafted at Tinkering `25+`) for any `9×9` frontier plot outside formal settlement zones.

### 11.6 Patched Quest Definitions Applied in `QuestData.kt`
- **`sanctuary_vigil` (*Lanterns Against the Dusk*):** Updates step 1 target to **Wandering Healer Linnea** (`npc_healer_val_field`), step 2 to **Wandering Healer Galen** (`npc_healer_wandering_1`), step 3 to **Healer Elara** (`npc_healer_town`), explicit completion flags (`sanctuary_vigil_step1`, `sanctuary_vigil_step2`, `sanctuary_vigil_complete`), and locked rewards (`165g`, `35 Fame`, `22 Rep`, `3x healing_potion`, `+2.5 Magery XP`).
- **`trapper_snare_line` (*Furs & Fey-Dust*):** Explicit `CollectItem("cured_hide", 3, altItemId = "fey_dust", altQuantity = 2)` with locked rewards (`170g`, `35 Fame`, `3x silken_snare`, `+3.2 Taming XP`; Fey-Dust branch note: `210g`, `40 Fame`, `2x rune_tether`, `+3.8 Taming XP`).
- **`borins_obsidian_temper` (*Trial of the Volcanic Anvil*):** Synced `Composite` objective (`2x obsidian_shard` + `DefeatTarget("elite_ignis_wyvern", 1, "Ignis the Cinder-Tyrant")`) and locked rewards (`320g`, `65 Fame`, `2x caldera_cinder_chili`, `+4.5 Blacksmithing XP`).
- **`main_accord_saga` (Act VI):** Updates `stepIndex = 6` description to explicitly include **Chief Vane** if already allied (`accord_faction_pledged`, `completionFlag = "main_accord_act6_complete"`).


---

## 12. Tameable Beasts Bestiary (`BeastData.kt`)

All 31 tameable beast species (plus untameable Lich Lord) compiled into DEX bytecode via `BeastData.entries` and accessed at runtime through `WorldRegistry.beasts`. IDs follow the canonical `beast_<region>_<name>` schema and link directly to `LoreData.entries` and `RESOURCE_ITEMS`.

### 12.1 Common Tier (Taming 0–18)

| ID | Name | Species / Type | Habitats | Base Stats (HP / DMG / SPD / Range / Aggro / Wander / Disp / Role) | Taming Requirements | Abilities / Signature | Loot Drops (`goldDrop`) | `loreId` |
|---|---|---|---|---|---|---|---|---|
| `beast_valenford_meadow_hare` | Meadow Hare | Common Fauna · Lagomorph | `valenford`, `ironcrag`, `coast` | `30` / `0` / `2.2` / `1.45` / `8.0` / `6.0` / `FRIENDLY` / `SUPPORT` | Taming `0`, Bait `wild_berries`, Calm `2`, Patience `4` | Fleet Burrow (Stamina restore & brisk vigor) | `cured_hide`, `wild_berries` (`1–4g`) | `realm:valenford` |
| `beast_coast_coastal_gull` | Coastal Gull | Common Fauna · Seabird | `coast` | `28` / `0` / `2.1` / `1.45` / `8.0` / `6.0` / `FRIENDLY` / `SUPPORT` | Taming `4`, Bait `fish_snapper`, Calm `2`, Patience `4` | Sea-Eye Scout (Focus restore & critical eye boost) | `cured_hide`, `wild_berries` (`1–4g`) | `realm:coast` |
| `beast_valenford_mossback_turtle` | Mossback Turtle | Common Fauna · River Tortoise | `valenford`, `woods` | `30` / `0` / `0.85` / `1.45` / `8.0` / `6.0` / `FRIENDLY` / `MELEE` | Taming `8`, Bait `wild_berries`, Calm `2`, Patience `5` | Verdant Shell (Self-mend & player defense guard) | `cured_hide`, `wild_berries` (`1–4g`) | `realm:valenford` |
| `beast_valenford_red_fox` | Red Fox | Common Fauna · Vulpine | `valenford`, `woods` | `30` / `5` / `2.35` / `1.45` / `8.0` / `6.0` / `FRIENDLY` / `MELEE` | Taming `11`, Bait `roasted_venison`, Calm `2`, Patience `4` | Sly Pounce (Guaranteed high-crit lunge & coin sniff) | `cured_hide`, `wild_berries` (`1–4g`) | `realm:valenford` |
| `beast_ironcrag_peregrine_falcon` | Peregrine Falcon | Common Fauna · Raptor | `valenford`, `ironcrag` | `38` / `7` / `2.6` / `1.45` / `8.0` / `7.0` / `NEUTRAL` / `RANGED` (`#e2e8f0`) | Taming `15`, Bait `roasted_venison`, Calm `2`, Patience `4` | Sky-Dive Talons (Piercing diving ranged strike) | `cured_hide`, `roasted_venison` (`3–7g`) | `realm:ironcrag` |
| `beast_coast_reef_pinchcrab` | Reef Pinchcrab | Common Fauna · Crustacean | `coast` | `44` / `8` / `1.85` / `1.45` / `8.0` / `4.5` / `NEUTRAL` / `MELEE` | Taming `18`, Bait `fish_snapper`, Calm `2`, Patience `4` | Iron Carapace (Heavy counter-pinch armor snap) | `spring_waterskin`, `cured_hide`, `copper_ore` (`5–13g`) | `realm:coast` |

### 12.2 Wild Tier (Taming 20–38)

| ID | Name | Species / Type | Habitats | Base Stats (HP / DMG / SPD / Range / Aggro / Wander / Disp / Role) | Taming Requirements | Abilities / Signature | Loot Drops (`goldDrop`) | `loreId` |
|---|---|---|---|---|---|---|---|---|
| `beast_woods_lumimoth` | Lumimoth | Wild Fey-Fauna · Moth | `valenford`, `woods` | `30` / `0` / `1.5` / `1.45` / `8.0` / `6.0` / `FRIENDLY` / `SUPPORT` | Taming `20`, Magery `8`, Bait `arcane_herb`, Calm `2`, Patience `4` | Lumen Pollen (Restores player HP & Mana) | `arcane_herb`, `mana_potion` (`1–4g`) | `realm:woods` |
| `beast_woods_sylvan_stag` | Sylvan Stag | Wild Fauna · Cervid | `woods`, `valenford`, `coast` | `62` / `10` / `2.6` / `1.45` / `8.0` / `6.0` / `NEUTRAL` / `MELEE` | Taming `23`, Req `1x wild_berries`, Bait `wild_berries`, Calm `2`, Patience `4` | Antler Charge (Knockback antler rush) | `roasted_venison`, `cured_hide`, `wild_berries` (`5–12g`) | `realm:woods` |
| `beast_ironcrag_craghorn_ram` | Craghorn Ram | Wild Fauna · Highland Caprid | `ironcrag` | `76` / `13` / `2.45` / `1.45` / `8.0` / `5.5` / `NEUTRAL` / `MELEE` | Taming `26`, Tactics `14`, Req `1x taming_treat`, Bait `taming_treat`, Calm `3`, Patience `4` | Crag Bash (Heavy staggering horn slam) | `cured_hide`, `roasted_venison`, `iron_ore` (`8–18g`) | `realm:ironcrag` |
| `beast_coast_aether_jelly` | Aether Jelly | Wild Arcane Fauna · Pelagic Spirit | `coast`, `interior_coast_secret` | `28` / `5` / `1.3` / `1.45` / `8.0` / `6.0` / `FRIENDLY` / `SUPPORT` (`#22d3ee`) | Taming `29`, Magery `15`, Req `1x arcane_herb`, Bait `arcane_herb`, Calm `3`, Patience `4` | Aether Shock (Crackling arc that damages & restores Mana) | `arcane_herb`, `mana_potion` (`1–4g`) | `realm:coast` |
| `beast_woods_tusked_boar` | Tusked Boar | Wild Fauna · Suidae | `woods`, `valenford`, `ironcrag` | `68` / `12` / `2.4` / `1.45` / `8.0` / `5.0` / `NEUTRAL` / `MELEE` | Taming `32`, Tactics `18`, Req `1x taming_treat`, Bait `taming_treat`, Calm `3`, Patience `4` | Tusk Gore (Armor-piercing tusk uppercut) | `roasted_venison`, `cured_hide` (`7–15g`) | `realm:woods` |
| `beast_woods_timber_wolf` | Timber Wolf | Wild Predator · Canid | `woods`, `valenford`, `coast`, `ironcrag`, `interior_woods_warren` | `52` / `8` / `2.75` / `1.45` / `8.0` / `5.0` / `HOSTILE` / `MELEE` | Taming `35`, Tactics `20`, Req `1x taming_treat`, Bait `taming_treat`, Calm `3`, Patience `4` | Pack Howl (Restores Stamina & boosts strike ferocity) | `cured_hide`, `arcane_herb`, `roasted_venison` (`7–16g`) | `realm:woods` |
| `beast_woods_ironback_grizzly` | Ironback Grizzly | Wild Predator · Ursine | `woods`, `ironcrag` | `92` / `15` / `2.25` / `1.45` / `8.0` / `5.5` / `NEUTRAL` / `MELEE` | Taming `38`, Tactics `24`, Req `1x taming_treat`, Bait `roasted_venison`, Weaken `<75%`, Calm `3`, Patience `4` | Territorial Roar (Thunderous maul, slam & HP bolster) | `roasted_venison`, `cured_hide`, `taming_treat` (`12–24g`) | `realm:woods` |

### 12.3 Rare Tier (Taming 40–62)

| ID | Name | Species / Type | Habitats | Base Stats (HP / DMG / SPD / Range / Aggro / Wander / Disp / Role) | Taming Requirements | Abilities / Signature | Loot Drops (`goldDrop`) | `loreId` |
|---|---|---|---|---|---|---|---|---|
| `beast_woods_lantern_wisp` | Lantern Wisp | Rare Fey-Spirit · Wisp | `woods`, `ruins`, `caldera` | `40` / `6` / `1.4` / `1.45` / `8.0` / `4.5` / `FRIENDLY` / `SUPPORT` | Taming `40`, Magery `20`, Req `1x arcane_herb`, Bait `arcane_herb`, Calm `3`, Patience `4` | Sanctuary Lamp (Emerald lantern light HP & MP mend) | `arcane_herb`, `mana_potion` (`2–6g`) | `chronicle:chronicle_blight` |
| `beast_woods_starlight_fawn` | Starlight Fawn | Rare Celestial Fauna · Kirin-Fawn | `valenford`, `woods`, `interior_woods_secret` | `32` / `5` / `2.1` / `1.45` / `8.0` / `5.5` / `FRIENDLY` / `SUPPORT` | Taming `44`, Magery `25`, Req `2x arcane_herb`, Bait `fey_dust`, Calm `3`, Patience `4` | Starlight Benediction (Heals player & active companions) | `arcane_herb`, `mana_potion`, `fey_dust` (`1–4g`) | `realm:woods` |
| `beast_coast_tidepool_drake` | Tidepool Drake | Rare Elemental Reptile · Sea-Drake | `coast`, `interior_coast_cavern` | `68` / `12` / `2.35` / `5.2` / `8.0` / `5.0` / `NEUTRAL` / `RANGED` (`#38bdf8`) | Taming `48`, Tactics `28`, Req `1x silken_snare`, Bait `silken_snare`, Weaken `<65%`, Calm `3`, Patience `4` | Brine Bolt (Ranged), Brine Surge (Chilling tidal slow blast) | `spring_waterskin`, `arcane_herb`, `cured_hide` (`10–22g`) | `chronicle:chronicle_sunken_abyss` |
| `beast_ironcrag_crystal_vulpine` | Crystal Vulpine | Rare Arcane Fauna · Prism-Fox | `ironcrag`, `ruins`, `interior_ironcrag_secret` | `84` / `14` / `2.65` / `5.2` / `8.0` / `5.5` / `NEUTRAL` / `RANGED` (`#67e8f9`) | Taming `52`, Magery `34`, Req `1x mithril_ore`, Bait `mithril_ore`, Calm `3`, Patience `4` | Prismatic Shard (Ranged), Prismatic Barrage (Twin high-crit bolts) | `mithril_ore`, `arcane_herb`, `mana_potion` (`14–28g`) | `realm:ironcrag` |
| `beast_woods_thornbound_bramble` | Thornbound Bramble | Rare Plant-Spirit · Briar Husk | `woods`, `interior_woods_warren` | `66` / `11` / `2.25` / `1.45` / `8.0` / `5.0` / `HOSTILE` / `MELEE` | Taming `55`, Lumberjacking `30`, Magery `25`, Req `1x rune_tether`, Bait `rune_tether`, Calm `3`, Patience `4` | Briar Snare (Living bramble lash & slow) | `oak_timber`, `yew_timber`, `arcane_herb`, `wild_berries` (`10–22g`) | `chronicle:chronicle_blight` |
| `beast_caldera_ember_salamander` | Ember Salamander | Rare Elemental Reptile · Cinder-Scale | `caldera`, `interior_caldera_sanctum` | `86` / `15` / `2.3` / `5.2` / `8.0` / `5.0` / `NEUTRAL` / `RANGED` (`#fb923c`) | Taming `58`, Mining `30`, Req `1x ember_lure`, Bait `ember_lure`, Weaken `<65%`, Calm `3`, Patience `4` | Cinder Bolt (Ranged), Cinder Volley (Splash scorch embers) | `coal`, `obsidian_shard`, `roasted_venison` (`14–28g`) | `chronicle:chronicle_caldera` |
| `beast_ruins_risen_skeleton` | Risen Skeleton | Rare Bound Undead · Bone Knight | `ruins`, `interior_ruins_catacombs`, `interior_ruins_secret` | `100` / `17` / `2.2` / `1.45` / `8.0` / `5.0` / `HOSTILE` / `MELEE` | Taming `62`, Magery `40`, Req `1x rune_tether`, Bait `rune_tether`, Weaken `<60%`, Calm `3`, Patience `4` | Grave Cleave (Sweeping heavy melee cleave) | `steel_ingot`, `healing_potion`, `obsidian_shard` (`24–46g`) | `chronicle:chronicle_malakor` |

### 12.4 Mythic Tier (Taming 65–80)

| ID | Name | Species / Type | Habitats | Base Stats (HP / DMG / SPD / Range / Aggro / Wander / Disp / Role) | Taming Requirements | Abilities / Signature | Loot Drops (`goldDrop`) | `loreId` |
|---|---|---|---|---|---|---|---|---|
| `beast_ironcrag_stormcrest_griffin` | Stormcrest Griffin | Mythic Hybrid · Highland Sovereign | `ironcrag` | `138` / `19` / `2.65` / `1.45` / `8.0` / `6.0` / `HOSTILE` / `MELEE` | Taming `65`, Tactics `36`, Req `1x silken_snare`, Bait `taming_treat`, Weaken `<60%`, Calm `3`, Patience `4` | Gale Swoop (Thunderous wind-shear dive slam) | `cured_hide`, `silken_snare`, `mithril_ore` (`26–48g`) | `realm:ironcrag` |
| `beast_ruins_gloom_stalker` | Gloom Stalker | Mythic Shadow Beast · Wraith-Hound | `ruins`, `interior_ruins_catacombs` | `92` / `16` / `2.9` / `1.45` / `8.0` / `5.0` / `HOSTILE` / `MELEE` | Taming `68`, Magery `44`, Tactics `35`, Req `1x rune_tether`, Bait `rune_tether`, Weaken `<55%`, Calm `3`, Patience `4` | Shadow Ambush (Phase-strike critical shadow burst) | `obsidian_shard`, `mana_potion`, `cured_hide` (`18–36g`) | `realm:ruins` |
| `beast_ironcrag_frostmane_manticore` | Frostmane Manticore | Mythic Beast · Glacial Ridge-Stalker | `ironcrag`, `caldera` | `152` / `21` / `2.5` / `1.45` / `8.0` / `5.5` / `HOSTILE` / `RANGED` (`#93c5fd`) | Taming `71`, Tactics `42`, Req `1x silken_snare`, Bait `ember_lure`, Weaken `<55%`, Calm `3`, Patience `4` | Frost-Quill Salvo (Piercing barbed ice quill fan) | `mithril_ore`, `silken_snare`, `ember_lure` (`30–56g`) | `chronicle:chronicle_ironcrag` |
| `beast_caldera_ashwing_wyvern` | Ashwing Wyvern | Mythic Draconic · Cinder-Drake | `caldera`, `interior_caldera_sanctum` | `118` / `18` / `2.45` / `5.2` / `8.0` / `5.0` / `HOSTILE` / `RANGED` (`#f97316`) | Taming `74`, Swordsmanship `48`, Tactics `44`, Req `1x ember_lure`, Bait `ember_lure`, Weaken `<50%`, Calm `4`, Patience `4` | Ember Volley (Ranged), Scorchwing Breath (Multi-foe fire torrent) | `obsidian_shard`, `coal`, `healing_potion`, `mithril_ore` (`22–44g`) | `chronicle:chronicle_caldera` |
| `beast_ironcrag_runed_stone_golem` | Runed Stone Golem | Mythic Construct · Forge Colossus | `ironcrag`, `caldera`, `interior_ironcrag_mine`, `interior_caldera_sanctum` | `135` / `19` / `1.5` / `1.45` / `8.0` / `5.0` / `HOSTILE` / `MELEE` | Taming `77`, Mining `52`, Blacksmithing `42`, Req `1x mithril_ingot`, Bait `mithril_ingot`, Weaken `<50%`, Calm `4`, Patience `5` | Runic Quake (Ground shockwave & player Armor ward) | `iron_ingot`, `mithril_ore`, `coal` (`24–48g`) | `chronicle:chronicle_ironcrag` |
| `beast_woods_moonveil_unicorn` | Moonveil Unicorn | Mythic Fey-Sovereign · Unicorn | `woods`, `ruins` | `148` / `18` / `2.7` / `1.45` / `8.0` / `6.5` / `NEUTRAL` / `SUPPORT` | Taming `80`, Magery `54`, Req `2x fey_dust`, Bait `fey_dust`, Calm `4`, Patience `4` | Purifying Pulse (Party heal, Mana & Stamina restore) | `fey_dust`, `arcane_herb`, `mana_potion` (`28–52g`) | `realm:woods` |

### 12.5 Apex Tier (Taming 83–98)

| ID | Name | Species / Type | Habitats | Base Stats (HP / DMG / SPD / Range / Aggro / Wander / Disp / Role) | Taming Requirements | Abilities / Signature | Loot Drops (`goldDrop`) | `loreId` |
|---|---|---|---|---|---|---|---|---|
| `beast_caldera_cinderborn_phoenix` | Cinderborn Phoenix | Apex Sovereign · Solar Firebird | `caldera` | `215` / `23` / `2.65` / `1.45` / `8.0` / `6.0` / `HOSTILE` / `SUPPORT` (`#fbbf24`) | Taming `83`, Magery `60`, Req `2x ember_lure`, Bait `ember_lure`, Weaken `<45%`, Calm `4`, Patience `4` | Solar Rebirth (Golden flame wave + HP & MP surge) | `ember_lure`, `wyvern_scale`, `fey_dust`, `mana_potion` (`54–92g`) | `chronicle:chronicle_caldera` |
| `beast_ruins_lich_lord` | Lich Lord | Apex Sovereign · Bound Necromancer | `ruins`, `interior_ruins_catacombs` | `320` / `28` / `1.85` / `5.2` / `8.0` / `5.0` / `HOSTILE` / `RANGED` (`#c084fc`) | Taming `86`, Magery `66`, Tactics `52`, Req `1x soul_seal`, Bait `soul_seal`, Weaken `<40%`, Calm `4`, Patience `4` | Necrotic Bolt (Ranged), Sovereign Soul-Drain (Siphons HP & MP) | `mithril_ingot`, `obsidian_shard`, `tax_ledger`, `mana_potion` (`130–210g`) | `chronicle:chronicle_malakor` |
| `beast_coast_tidebound_leviathan` | Tidebound Leviathan | Apex Sovereign · Primordial Sea-Serpent | `coast` | `240` / `24` / `2.35` / `1.45` / `8.0` / `5.5` / `HOSTILE` / `RANGED` (`#06b6d4`) | Taming `89`, Fishing `55`, Tactics `55`, Req `2x silken_snare`, Bait `soul_seal`, Weaken `<40%`, Calm `4`, Patience `4` | Abyssal Maelstrom (Crushing oceanic AoE slow torrent) | `mithril_ore`, `silken_snare`, `soul_seal`, `fey_dust` (`58–96g`) | `chronicle:chronicle_sunken_abyss` |
| `beast_caldera_obsidian_behemoth` | Obsidian Behemoth | Apex Titan · Volcanic Forge-Titan | `caldera`, `ironcrag` | `285` / `27` / `1.65` / `1.45` / `8.0` / `4.5` / `HOSTILE` / `MELEE` | Taming `92`, Mining `65`, Blacksmithing `60`, Req `2x mithril_ingot`, Bait `mithril_ingot`, Weaken `<40%`, Calm `4`, Patience `5` | Magma Cataclysm (Molten shockwave AoE slam) | `mithril_ingot`, `obsidian_shard`, `wyvern_scale` (`68–115g`) | `chronicle:chronicle_caldera` |
| `beast_ruins_astral_sentinel` | Astral Sentinel | Apex Construct · Runic Star-Warden | `ruins` | `255` / `25` / `2.1` / `1.45` / `8.0` / `5.0` / `HOSTILE` / `SUPPORT` (`#818cf8`) | Taming `95`, Magery `75`, Req `1x soul_seal`, Bait `soul_seal`, Weaken `<35%`, Calm `4`, Patience `4` | Astral Aegis (Starlight beam strike + party HP & MP flood) | `ectoplasm`, `mithril_ingot`, `soul_seal`, `mana_potion` (`66–110g`) | `book:book_caldris_ley_treatise` |
| `beast_caldera_elder_void_dragon` | Elder Void-Dragon | Apex Dragon · Primordial Void Sovereign | `ruins`, `caldera` | `345` / `30` / `2.4` / `1.45` / `8.0` / `5.0` / `HOSTILE` / `RANGED` (`#d946ef`) | Taming `98`, Magery `80`, Tactics `75`, Req `1x soul_seal`, Bait `soul_seal`, Weaken `<35%`, Calm `4`, Patience `4` | Void-Rift Cataclysm (Arcane lightning rift across foes) | `soul_seal`, `mithril_ingot`, `obsidian_shard`, `wyvern_scale` (`115–190g`) | `chronicle:chronicle_malakor` |

---

## 13. Enemies & Hostiles (`EnemyData.kt`)

All 61 hostile enemy archetypes, dungeon guardians, named elites, realm/world bosses, aquatic fishing encounters, dynamic dungeon ambushes, treasure guardians, harvesting guardians, roadside ambushers, and East Gate Arena champions compiled into DEX bytecode via `EnemyData.entries` and exposed through `WorldRegistry.enemies`.

### 13.1 Humanoid Bandits, Raiders & Smugglers

| ID | Name | Faction / Type | Habitats | Stats (HP / DMG / SPD / Aggro / Range) | AI Pattern & Abilities | Loot Drops | Rewards (Gold / Fame / Skill XP) | `loreId` |
|---|---|---|---|---|---|---|---|---|
| `enemy_ironcrag_raider` | Ironcrag Raider | Ironcrag Bandits · Human Melee | `ironcrag`, `valenford` | `78` / `13` / `2.3` / `8.0` / `1.45` | Flanking melee patrol; Shield Guard, Melee Flank Strike | `iron_ore`, `coal`, `dwarven_coal`, `bandage`, `trail_rations` | `16–34g` / `8` / `0.35 / 0.25` | `chronicle:chronicle_ironcrag` |
| `enemy_ironcrag_crossbowman` | Ironcrag Crossbowman | Ironcrag Bandits · Human Ranged | `ironcrag`, `valenford` | `62` / `11` / `2.1` / `8.0` / `5.2` | Ranged skirmisher; Crossbow Volley | `cured_hide`, `copper_ingot`, `dwarven_coal`, `spring_waterskin`, `trail_rations` | `14–29g` / `8` / `0.35 / 0.25` | `chronicle:chronicle_ironcrag` |
| `enemy_coast_cove_smuggler` | Cove Smuggler | Smuggler's Cove Crew · Human Melee | `coast` | `74` / `12` / `2.25` / `8.0` / `1.45` | Territorial cache guard; Cutlass Slash | `iron_ore`, `cured_hide`, `bandage`, `trail_rations`, `spring_waterskin` | `16–32g` / `8` / `0.35 / 0.25` | `realm:coast` |
| `enemy_ironcrag_shaft_looter` | Shaft Looter | Ironcrag Bandits · Dungeon Melee | `ironcrag`, `interior_ironcrag_mine` | `82` / `13` / `2.3` / `8.0` / `1.45` | Interior mine rusher; Pick-Club Cleave | `iron_ore`, `coal`, `healing_potion` | `16–32g` / `8` / `0.35 / 0.25` | `chronicle:chronicle_ironcrag` |
| `enemy_ironcrag_shaft_crossbowman` | Shaft Crossbowman | Ironcrag Bandits · Dungeon Ranged | `ironcrag`, `interior_ironcrag_mine` | `66` / `12` / `2.1` / `8.0` / `5.2` | Interior chokepoint sniper; Crossbow Volley | `copper_ingot`, `trail_rations`, `treasure_map` | `16–30g` / `8` / `0.35 / 0.25` | `chronicle:chronicle_ironcrag` |
| `enemy_coast_cavern_freebooter` | Cavern Freebooter | Smuggler's Cove Crew · Dungeon Melee | `coast`, `interior_coast_cavern` | `76` / `12` / `2.3` / `8.0` / `1.45` | Interior grotto guard; Boarding Axe Strike | `copper_ingot`, `spiced_cider`, `treasure_map` | `16–30g` / `8` / `0.35 / 0.25` | `chronicle:chronicle_sunken_storm_log` |

### 13.2 Regional Hostiles & Dungeon Guards

| ID | Name | Faction / Type | Habitats | Stats (HP / DMG / SPD / Aggro / Range) | AI Pattern & Abilities | Loot Drops | Rewards (Gold / Fame / Skill XP) | `loreId` |
|---|---|---|---|---|---|---|---|---|
| `enemy_woods_warren_pack_wolf` | Warren Pack-Wolf | Hollowroot Pack · Dungeon Beast | `woods`, `interior_woods_warren` | `56` / `9` / `2.75` / `8.0` / `1.45` | Fast cavern rusher; Pack Lunge | `cured_hide`, `roasted_venison` | `8–16g` / `5` / `0.35 / 0.25` | `chronicle:chronicle_blight` |
| `enemy_woods_hollowroot_creeper` | Hollowroot Creeper | Blighted Flora · Dungeon Spirit | `woods`, `interior_woods_warren` | `68` / `11` / `2.2` / `8.0` / `1.45` | East wing ambush; Briar Lash | `yew_timber`, `fey_dust`, `arcane_herb` | `12–24g` / `6` / `0.35 / 0.25` | `chronicle:chronicle_blight` |
| `enemy_woods_cave_timber_stalker` | Cave Timber Stalker | Hollowroot Pack · Dungeon Beast | `woods`, `interior_woods_warren` | `64` / `10` / `2.8` / `8.0` / `1.45` | Central chamber flanker; Rend Bite | `cured_hide`, `arcane_herb`, `healing_potion` | `10–20g` / `6` / `0.35 / 0.25` | `chronicle:chronicle_blight` |
| `enemy_coast_cavern_coralback` | Cavern Coralback | Grotto Fauna · Dungeon Crustacean | `coast`, `interior_coast_cavern` | `52` / `9` / `1.9` / `8.0` / `1.45` | Armored approach guard; Crushing Pincer | `spring_waterskin`, `cured_hide` | `8–16g` / `5` / `0.35 / 0.25` | `chronicle:chronicle_sunken_abyss` |
| `enemy_coast_grotto_reef_drake` | Grotto Reef-Drake | Abyssal Brood · Dungeon Ranged | `coast`, `interior_coast_cavern` | `72` / `13` / `2.4` / `8.0` / `5.2` | Ranged sentry; Brine Bolt | `arcane_herb`, `mana_potion` | `12–24g` / `7` / `0.35 / 0.25` | `chronicle:chronicle_sunken_abyss` |
| `enemy_ironcrag_deep_vein_golem` | Deep-Vein Stone Golem | Corrupted Constructs · Dungeon Heavy | `ironcrag`, `interior_ironcrag_mine` | `140` / `18` / `1.5` / `8.0` / `1.45` | Telegraphed cone slams; Stone Slam, Runed Plating | `iron_ingot`, `mithril_ore`, `coal` | `24–48g` / `10` / `0.35 / 0.25` | `chronicle:chronicle_ironcrag` |
| `enemy_caldera_obsidian_crag_golem` | Obsidian Crag Golem | Volcanic Constructs · Heavy Melee | `caldera`, `interior_caldera_sanctum` | `145` / `21` / `1.5` / `8.0` / `1.45` | Lava ridge juggernaut; Obsidian Slam, Heat-Forged Shell | `iron_ingot`, `mithril_ore`, `obsidian_shard`, `coal` | `28–55g` / `12` / `0.35 / 0.25` | `chronicle:chronicle_caldera` |
| `enemy_caldera_sanctum_salamander` | Sanctum Salamander | Volcanic Brood · Dungeon Ranged | `caldera`, `interior_caldera_sanctum` | `92` / `15` / `2.35` / `8.0` / `5.2` | Ranged sanctum patrol; Ember Spit | `coal`, `obsidian_shard`, `wyvern_scale` | `18–34g` / `8` / `0.35 / 0.25` | `chronicle:chronicle_caldera` |
| `enemy_caldera_sanctum_obsidian_guard` | Sanctum Obsidian Guard | Volcanic Constructs · Dungeon Heavy | `caldera`, `interior_caldera_sanctum` | `155` / `21` / `1.5` / `8.0` / `1.45` | Heavy east trap guard; Magma Bash | `obsidian_shard`, `mithril_ore`, `coal` | `30–56g` / `12` / `0.35 / 0.25` | `chronicle:chronicle_caldera` |
| `enemy_caldera_cinder_sanctum_drake` | Cinder Sanctum Drake | Volcanic Brood · Dungeon Ranged | `caldera`, `interior_caldera_sanctum` | `128` / `18` / `2.4` / `8.0` / `5.2` | Central corridor defender; Cinder Volley | `obsidian_shard`, `wyvern_scale`, `healing_potion` | `24–44g` / `10` / `0.35 / 0.25` | `chronicle:chronicle_caldera` |
| `enemy_ruins_risen_knight` | Risen Knight | Pale Crown Undead · Infantry | `ruins`, `interior_ruins_catacombs`, `interior_ruins_secret` | `100` / `17` / `2.2` / `8.0` / `1.45` | Disciplined melee guard; Grave Cleave, Shield Guard | `steel_ingot`, `healing_potion`, `obsidian_shard` | `24–46g` / `10` / `0.35 / 0.25` | `chronicle:chronicle_malakor` |
| `enemy_ruins_catacomb_guard` | Catacomb Guard | Pale Crown Undead · Dungeon Infantry | `ruins`, `interior_ruins_catacombs` | `108` / `18` / `2.25` / `8.0` / `1.45` | West entrance sentry; Crypt Slash | `steel_ingot`, `ectoplasm`, `healing_potion` | `24–46g` / `10` / `0.35 / 0.25` | `chronicle:chronicle_malakor` |
| `enemy_ruins_crypt_wraith_hound` | Crypt Wraith-Hound | Pale Crown Undead · Dungeon Prowler | `ruins`, `interior_ruins_catacombs` | `98` / `17` / `2.85` / `8.0` / `1.45` | Fast shadow flanker; Shadow Ambush | `ectoplasm`, `obsidian_shard`, `mana_potion` | `24–44g` / `10` / `0.35 / 0.25` | `chronicle:chronicle_malakor` |
| `enemy_ruins_tomb_sentinel` | Tomb Sentinel | Pale Crown Undead · Dungeon Veteran | `ruins`, `interior_ruins_catacombs` | `114` / `18` / `2.25` / `8.0` / `1.45` | Boss threshold guard; Tomb Cleave | `mithril_ore`, `ectoplasm`, `treasure_map` | `26–48g` / `12` / `0.35 / 0.25` | `chronicle:chronicle_malakor` |
| `enemy_ruins_ossuary_guardian` | Ossuary Guardian | Pale Crown Undead · Vault Sentinel | `ruins`, `interior_ruins_secret` | `112` / `18` / `2.2` / `8.0` / `1.45` | Hidden reliquary guard; Reliquary Cleave | `ectoplasm`, `obsidian_shard`, `treasure_map` | `28–52g` / `12` / `0.35 / 0.25` | `chronicle:chronicle_malakor` |
| `enemy_ruins_risen_guard_summon` | Risen Guard | Pale Crown Undead · Boss Summon | `ruins`, `interior_ruins_catacombs` | `48` / `11` / `2.4` / `10.0` / `1.6` | Boss summon immediate CHASE; Grave Rush | `ectoplasm` | `6–14g` / `2` / `0.35 / 0.25` | `chronicle:chronicle_malakor` |

### 13.3 Named Elite Quarry & Minor-Site Elites

| ID | Name | Title / Faction | Location | Stats (HP / DMG / SPD / Range / Disp) | Abilities | Loot Drops | Rewards (Gold / Fame / Skill XP) | `loreId` |
|---|---|---|---|---|---|---|---|---|
| `enemy_valenford_aurelius_stag` | Aurelius the Gilded Monarch | Sovereign of the Outer Meadows | `valenford` (`78, 96`) | `135` / `14` / `2.65` / `1.45` / `NEUTRAL` | Gilded Antler Charge, Elite Boss Cap Scaling | `valenford_hearth_pie`, `cured_hide`, `fey_dust`, `waystone_charge` | `32–55g` / `35` / `0.9 / 0.7` | `realm:valenford` |
| `enemy_woods_fenris_alpha` | Fenris the Gloom-Fang | Apex Terror of Whispering Woods | `woods` (`82, 74`) | `175` / `17` / `2.85` / `1.45` / `HOSTILE` | Gloom-Fang Lunge, Pack Howl | `elderwood_venison_stew`, `fey_dust`, `treasure_map`, `silken_snare` | `42–72g` / `45` / `0.9 / 0.7` | `chronicle:chronicle_blight` |
| `enemy_woods_treant_stalker` | Moss-Bound Treant Stalker | Guardian of the Sylvan Waystone | `interior_woods_shrine_ruin` (`6, 5.5`) | `145` / `16` / `2.3` / `1.45` / `HOSTILE` | Rootbound Cleave, Briar Snare | `yew_timber`, `fey_dust`, `arcane_herb`, `treasure_map` | `30–55g` / `25` / `0.9 / 0.7` | `chronicle:chronicle_blight` |
| `enemy_ironcrag_grimjaw_golem` | Grimjaw the Mithril-Breaker | Runed Colossus of Ironcrag | `ironcrag` (`168, 46`) | `240` / `23` / `1.6` / `1.45` / `HOSTILE` | Mithril Quake, Runic Armor Shell | `mithril_ingot`, `ironcrag_miner_stout`, `blank_runestone`, `treasure_map` | `58–96g` / `60` / `0.9 / 0.7` | `chronicle:chronicle_ironcrag` |
| `enemy_ironcrag_quarry_warden` | Runed Quarry Warden | Awakened Quarry Automaton | `interior_ironcrag_quarry_ruin` (`7, 5.5`) | `195` / `21` / `1.55` / `1.45` / `HOSTILE` | Quarry Smash, Runic Plating | `mithril_ore`, `iron_ingot`, `dwarven_coal`, `treasure_map` | `40–72g` / `30` / `0.9 / 0.7` | `book:book_minor_ironcrag_quarry` |
| `enemy_coast_razortide_drake` | Razortide the Reef Sovereign | Scourge of the Sunken Shoals | `coast` (`316, 236`) | `195` / `19` / `2.45` / `5.2` / `HOSTILE` | Brine Surge, Tidal Spray Telegraph | `sunlit_saffron_bisque`, `lure_mithril`, `treasure_map`, `fey_dust` | `48–84g` / `50` / `0.9 / 0.7` | `chronicle:chronicle_sunken_abyss` |
| `enemy_caldera_ignis_wyvern` | Ignis the Cinder-Tyrant | Winged Sovereign of the Rim | `caldera` (`274, 88`) | `280` / `25` / `2.55` / `5.2` / `HOSTILE` | Cinder Volley, Rim-Fire Cone | `caldera_cinder_chili`, `wyvern_scale`, `mithril_ingot`, `obsidian_shard` | `75–125g` / `75` / `0.9 / 0.7` | `chronicle:chronicle_caldera` |
| `enemy_ruins_vaelor_knight` | Lord Marshal Vaelor | Undying Champion of the Pale Crown | `ruins` (`188, 258`) | `265` / `24` / `2.3` / `1.45` / `HOSTILE` | Runed Halberd Cleave, Shield-Wall Parry | `ruins_astral_nectar`, `mithril_ingot`, `ectoplasm`, `soul_seal` | `72–120g` / `75` / `0.9 / 0.7` | `book:book_vaelor_garrison_orders` |
| `enemy_ruins_bell_wraith` | Bell-Tower Wraith | Haunting Spirit of the Shattered Belfry | `interior_ruins_bell_chapel` (`7, 5.5`) | `225` / `22` / `2.6` / `1.45` / `HOSTILE` | Belfry Shriek, Shadow Ambush | `ectoplasm`, `soul_seal`, `obsidian_shard`, `treasure_map` | `55–95g` / `45` / `0.9 / 0.7` | `chronicle:chronicle_malakor` |

### 13.4 Dungeon Bosses, Realm Bosses & Apex World Bosses

| ID | Name | Realm / Sanctum | World Stats (HP / DMG / SPD / Range) | Rift Echo Base (HP / DMG) | Abilities | Loot Drops | Rewards (Gold / Fame / Skill XP) | `loreId` |
|---|---|---|---|---|---|---|---|---|
| `enemy_woods_elderroot_alpha` | Elderroot Alpha | `interior_woods_warren` (`12, 10`) | `165` / `14` / `2.85` / `1.45` | `340` / `24` | Rootbound Charge, Pack Howl, Rift Echo Scaling | `cured_hide`, `fey_dust`, `treasure_map`, `mana_potion` | `35–65g` / `40` / `0.9 / 0.7` | `chronicle:chronicle_blight` |
| `enemy_coast_abyssal_tide_drake` | Abyssal Tide-Drake | `interior_coast_cavern` (`12, 10`) | `175` / `16` / `2.5` / `5.2` | `410` / `27` | Brine Bolt Volley, Storm Surge AoE, Rift Echo Scaling | `arcane_herb`, `treasure_map`, `healing_potion` | `38–70g` / `45` / `0.9 / 0.7` | `chronicle:chronicle_sunken_abyss` |
| `enemy_ironcrag_mithril_colossus` | Mithril Core Colossus | `interior_ironcrag_mine` (`12, 10`) | `215` / `22` / `1.65` / `1.45` | `520` / `32` | Mithril Shockwave, Runic Carapace, Rift Echo Scaling | `mithril_ingot`, `mithril_ore`, `treasure_map`, `coal` | `55–95g` / `60` / `0.9 / 0.7` | `chronicle:chronicle_ironcrag` |
| `enemy_caldera_scorchwing_matriarch` | Scorchwing Matriarch | `interior_caldera_sanctum` (`12, 10`) | `255` / `24` / `2.5` / `5.2` | `590` / `36` | Volcanic Ember Volley, Scorchwing Breath Cone, Rift Echo Scaling | `wyvern_scale`, `mithril_ingot`, `treasure_map`, `obsidian_shard` | `75–130g` / `75` / `0.9 / 0.7` | `chronicle:chronicle_caldera` |
| `enemy_ruins_pale_crown_warden` | Pale Crown Warden | `interior_ruins_catacombs` (`12, 10`) | `275` / `25` / `1.9` / `5.2` | `650` / `39` | Frost-Shadow Bolt, Summon Risen Guard, Rift Echo Scaling | `mithril_ingot`, `ectoplasm`, `obsidian_shard`, `treasure_map`, `soul_seal` | `100–165g` / `90` / `0.9 / 0.7` | `chronicle:chronicle_malakor` |
| `enemy_ruins_malakor_lich_lord` | Malakor the Lich Lord | `ruins` Citadel (`190, 190`) | `320` / `28` / `1.85` / `5.2` | `760` / `44` | Sovereign Soul-Drain, Summon Risen Guard, Pale Crown Cataclysm | `mithril_ingot`, `obsidian_shard`, `tax_ledger`, `mana_potion` | `130–210g` / `120` / `0.9 / 0.7` | `chronicle:chronicle_malakor` |
| `enemy_ruins_vaelith_void_dragon` | Vaelith, Elder Void-Dragon | `ruins` Outer Realms (`312, 292`) | `350` / `31` / `2.4` / `1.45` | — | Void-Rift Cataclysm, Apex Boss Cap Scaling | `soul_seal`, `mithril_ingot`, `obsidian_shard`, `ectoplasm` | `125–200g` / `110` / `0.9 / 0.7` | `book:book_caldris_ley_treatise` |

### 13.5 Fishing, Dynamic Ambush, Treasure, Harvest, Roadside & Arena Encounters

| ID | Name | Category | Habitats | Base Stats (HP / DMG / SPD / Range) | Scaling / Behavior | Loot Drops | Gold / Fame | `loreId` |
|---|---|---|---|---|---|---|---|---|
| `enemy_coast_drowned_wraith` | Drowned Abyss-Wraith | Haunted Fishing Catch | All biomes | `78` / `13` / `2.85` / `4.8` | `+0.72 HP/lv, +0.14 DMG/lv`; Storm-Call Curse | `ectoplasm`, `relic_valenford_doubloon`, `lure_siren_chum`, `sunken_lockbox` | `28–52g` / `12` | `chronicle:chronicle_sunken_abyss` |
| `enemy_valenford_river_crab` | Giant Snapping River-Crab | Fishing Monster | `valenford` | `52` / `9` / `2.5` / `1.5` | `+0.45 HP/lv, +0.10 DMG/lv` | `fish_pike`, `fish_trout`, `copper_ingot`, `bottled_treasure_map` | `18–36g` / `8` | `realm:valenford` |
| `enemy_woods_brook_wisp` | Luminous Brook-Wisp | Fishing Monster | `woods` | `62` / `12` / `2.75` / `4.8` | `+0.50 HP/lv, +0.12 DMG/lv` (Ranged) | `fey_dust`, `fish_moonbass`, `mana_potion`, `lure_fey` | `22–42g` / `8` | `realm:woods` |
| `enemy_ironcrag_mire_crab` | Iron-Shell Mire-Crab | Fishing Monster | `ironcrag` | `82` / `14` / `2.45` / `1.5` | `+0.60 HP/lv, +0.14 DMG/lv` | `iron_ore`, `fish_cinderloach`, `steel_ingot`, `sunken_lockbox` | `28–50g` / `8` | `realm:ironcrag` |
| `enemy_coast_reef_tide_drake` | Reef-Tide Drake | Fishing Monster | `coast` | `88` / `15` / `3.05` / `5.0` | `+0.65 HP/lv, +0.15 DMG/lv` (Ranged) | `fish_snapper`, `fish_reefeel`, `lure_sardine_plug`, `sunken_sea_chest` | `30–56g` / `8` | `realm:coast` |
| `enemy_caldera_oasis_salamander` | Thermal Oasis Salamander | Fishing Monster | `caldera` | `108` / `19` / `3.15` / `5.2` | `+0.70 HP/lv, +0.16 DMG/lv` (Ranged) | `wyvern_scale`, `fish_cinderloach`, `obsidian_shard`, `lure_cinder_spoon` | `36–68g` / `8` | `chronicle:chronicle_caldera` |
| `enemy_ruins_drowned_crypt_knight` | Drowned Crypt-Knight | Fishing Monster | `ruins` | `112` / `20` / `2.95` / `1.6` | `+0.75 HP/lv, +0.16 DMG/lv` | `ectoplasm`, `fish_abyssray`, `mithril_ingot`, `sunken_abyssal_coffer` | `40–74g` / `8` | `chronicle:chronicle_malakor` |
| `enemy_ruins_ambush_shade_lord` | Ambush Shade-Lord | Dungeon Ambush T4 | `ruins`, `caldera` | `180` / `22` / `2.4` / `1.8` | Paired interior ambush (pLv 4+) | `obsidian_shard`, `gem_amethyst`, `gem_ruby`, `mana_potion` | `12–28g` / `10` | `chronicle:chronicle_malakor` |
| `enemy_ruins_ambush_risen_assassin` | Ambush Risen Assassin | Dungeon Ambush T3 | `ruins`, `ironcrag` | `120` / `18` / `2.3` / `1.5` | Paired interior ambush (pLv 3+) | `ectoplasm`, `arcane_herb`, `healing_potion`, `gem_sapphire` | `8–20g` / `8` | `chronicle:chronicle_malakor` |
| `enemy_ironcrag_ambush_cutthroat` | Ambush Cutthroat | Dungeon Ambush T2 | `ironcrag`, `coast` | `85` / `14` / `2.2` / `1.4` | Paired interior ambush (pLv 2+) | `iron_ore`, `bandage`, `lockpick`, `gem_garnet` | `5–14g` / `6` | `chronicle:chronicle_ironcrag` |
| `enemy_woods_ambush_den_stalker` | Ambush Den Stalker | Dungeon Ambush T1 | `woods`, `valenford` | `55` / `10` / `2.5` / `1.2` | Paired interior ambush (pLv 1; canonicalized loot) | `roasted_venison`, `cured_hide`, `bandage` | `3–9g` / `5` | `realm:woods` |
| `enemy_valenford_road_raider` | Road Raider | Roadside Event | Frontier zones | `80` / `13.5` / `3.5` / `1.5` | `52 + tier*28 HP`, `9 + tier*4.5 DMG` | `cured_hide`, `iron_ingot`, `trail_rations` | `12–24g × tier` / `8` | `chronicle:chronicle_crossroads` |
| `enemy_valenford_harvest_guardian_golem` | Seam-Crystal Guardian | Harvest Flush | Frontier zones | `58` / `9` / `2.6` / `1.45` | `5.5%` high-tier vein spawn (`+1.15 HP/sk`) | `cracked_geode`, `gem_sapphire`, `fey_dust` (+node yield) | `22–42g + sk` / `10` | `realm:ironcrag` |
| `enemy_woods_harvest_bramble_sprite` | Rootbound Bramble-Sprite | Harvest Flush | Frontier zones | `58` / `9` / `2.6` / `1.45` | `5.5%` high-tier flora spawn (`+1.15 HP/sk`) | `cracked_geode`, `gem_sapphire`, `fey_dust` (+node yield) | `22–42g + sk` / `10` | `realm:woods` |
| `enemy_woods_relic_warden_stalker` | Relic Warden Stalker | Treasure Guardian | `woods` | `95` / `14` / `3.3` / `1.7` | Pair/trio; lead Captain `+25% HP` | `fey_dust`, `yew_timber`, `healing_potion` | `18–32g` / `8` | `realm:woods` |
| `enemy_coast_sunken_reef_guardian` | Sunken Reef Guardian | Treasure Guardian | `coast` | `105` / `15` / `3.1` / `4.8` | Pair/trio; lead Captain `+25% HP` (Ranged) | `silken_snare`, `gem_sapphire`, `mana_potion` | `36–64g` / `10` | `realm:coast` |
| `enemy_ironcrag_vault_sentinel_golem` | Vault Sentinel Golem | Treasure Guardian | `ironcrag` | `130` / `17` / `2.5` / `1.7` | Pair/trio; lead Captain `+25% HP` | `iron_ingot`, `mithril_ore`, `blank_runestone` | `36–64g` / `10` | `realm:ironcrag` |
| `enemy_caldera_cinder_vault_drake` | Cinder-Vault Drake | Treasure Guardian | `caldera` | `155` / `20` / `3.2` / `1.7` | Pair/trio; lead Captain `+25% HP` (Ranged) | `wyvern_scale`, `obsidian_shard`, `gem_sunstone` | `54–96g` / `12` | `realm:caldera` |
| `enemy_ruins_pale_crown_custodian` | Pale Crown Custodian | Treasure Guardian | `ruins` | `150` / `19` / `3.0` / `1.7` | Pair/trio; lead Captain `+25% HP` | `ectoplasm`, `mithril_ingot`, `soul_seal` | `54–96g` / `12` | `realm:ruins` |
| `enemy_valenford_tomb_raider_ambush` | Tomb Raider Ambush | Treasure Guardian | `valenford` | `72` / `12` / `3.1` / `4.8` | Pair; lead Captain `+25% HP` (Ranged) | `copper_ingot`, `lockpick`, `bandage` | `18–32g` / `6` | `realm:valenford` |
| `enemy_valenford_arena_initiate_champion` | Initiate Champion | Arena Wave 3 Final | `valenford` | `105` / `14.5` / `3.6` / `1.6` | Elite arena duelist | None | `4–8g` / `0` | `rumor:rumor_kael_vorn_gauntlet` |
| `enemy_valenford_arena_crowned_bear` | Crowned Pit Bear | Arena Wave 5 Final | `valenford` | `185` / `23` / `3.2` / `1.7` | Elite arena brawler | None | `4–8g` / `0` | `rumor:rumor_kael_vorn_gauntlet` |
| `enemy_valenford_arena_kael_vorn` | Grand Champion Kael-Vorn | Arena Wave 7 Final | `valenford` | `285` / `31` / `2.8` / `6.2` | Elite ranged necromantic warlord | None | `4–8g` / `0` | `rumor:rumor_kael_vorn_gauntlet` |

---

## Apex World Bosses & Astral Rift Echoes (`EnemyData.kt` & `BeastData.kt` Sync)

### 1. Vaelith, Elder Void-Dragon (`enemy_ruins_vaelith_void_dragon`)
- **Location:** Haunted Ruins Outer Rim `(312.0, 292.0)` · Ranged Apex World Boss (`attackRange = 5.2`)
- **Lore (`chronicle_vaelith` & `book_caldris_ley_treatise`):** Unlike Ashen Caldera's volcanic ash-wyverns, Vaelith is a primordial void-drake drawn across the firmament to the Starfall-infused limestone south of Valenford long before the Founding Era. When **Magister Caldris the Uncrowned** etched the First Accord runes into Valenford's four guildhall lintels, those wards sealed the southern veil and drove Vaelith beyond the outer ridge for over a century. Fourteen years ago, when Arch-Arcanist Malakor forced the Pale Crown onto his brow, the shock cracked the southern rim—allowing Vaelith to return and roost among the shattered eastern ruins.

### 2. Astral Rift Echoes (`RiftBossStats` · Mythic Tiers I–III)
- **Lore (`book_astral_rift_echoes`):** Recorded by **Rift-Seer Malen**, Rift Echoes are lingering ley-line imprints left behind whenever Valenford's six Realm Guardians fall in mortal combat. Astral Rift Obelisks draw those scarred memories back into living form across **Mythic I** (`1.5x HP, 1.3x DMG, 2 Sigils`), **Mythic II** (`2.15x HP, 1.62x DMG, 4 Sigils`), and **Mythic III** (`3.0x HP, 2.05x DMG, 8 Sigils`) trials:
  1. **Elderroot Alpha** (`boss_woods_warren`) — *Warden of the Rootbound Deep* · **Hollowroot Warren (Whispering Woods)**
  2. **Abyssal Tide-Drake** (`boss_coast_cavern`) — *Sovereign of Sunken Tides* · **Sunken Sea-Cavern (Sunlit Coast)**
  3. **Mithril Core Colossus** (`boss_ironcrag_mine`) — *Forged Heart of the Deep Vein* · **Collapsed Mithril Mineshaft (Ironcrag Foothills)**
  4. **Scorchwing Matriarch** (`boss_caldera_sanctum`) — *Ash-Crowned Tyrant of the Rim* · **Magma-Vein Sanctum (Ashen Caldera)**
  5. **Pale Crown Warden** (`boss_ruins_catacombs`) — *Keeper of the Ossuary Seal* · **Catacombs of the Pale Crown (Haunted Ruins)**
  6. **Malakor the Lich Lord** (`boss_malakor`) — *Undying Sovereign of the Pale Crown* · **Haunted Citadel (Haunted Ruins)**

### 3. Combat & Taming Canon Rules
- **Untameable Humanoids (`EnemyKind.BANDIT`, `EnemyKind.BANDIT_ARCHER`):** No human brigands, crossbowmen, cove smugglers, shaft looters, cavern freebooters, road raiders, tomb raiders, or human East Gate Arena challengers can be tamed as animal companions.
- **Canonical Ranged Combat Baseline:** All standard ranged enemies, apex ranged bosses (including Vaelith), and ranged tameable beasts (`Frostmane Manticore`, `Cinderborn Phoenix`, `Tidebound Leviathan`, `Astral Sentinel`, `Elder Void-Dragon`) operate on the canonical `5.2` base attack range (`Rift` echoes and `Arena` champions scale upward within their arena/rift presets).

