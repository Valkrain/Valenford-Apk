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
  5. **19 Years Past (`chronicle_sunken_abyss`):** Tidewatcher's Abyssal Warning cautions against ringing drowned ship-bells and haunted sea-relies hauled from deep ruins waters.
  6. **The Fracture · 14 Years Past (`chronicle_malakor` — Chapter III: *Malakor and the Pale Crown*):** Arch-Arcanist **Malakor** (once sitting on the civic council beside Mayor Aldric's father) descended into the Pale Crown Catacombs seeking pre-Accord sorcery to sustain the valley's fading wards and defy death. The **Pale Crown** hollowed his humanity, binding guard captain **Lord Marshal Vaelor** and turning the southern garrison town into the Haunted Ruins. Only **Scholar Veyra** still holds the barricaded Scriptorium.
  7. **Recent Months (`chronicle_blight` — Chapter IV: *Shadows Over Whispering Woods*):** Dark sap bleeds from northern oaks along root-lines carrying foul residue from the Ruins up toward the Ancient Grove Shrine. Wolves howl at midday.
  8. **This Turn of the Season (`chronicle_ironcrag` — Chapter V: *Chief Vane's Highland Toll*):** Former quartermaster **Vane** broke away with half the eastern wagon escort after Mayor Aldric raised tariffs and guards failed to return from the south. He holds Torin's Dwarven Ember-Coal hostage at Ironcrag Stockade.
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

### Every Faction String Defined Across Project Files

| Faction Name | Source File | Known Members / Representatives |
|---|---|---|
| `Valenford Council` | `NpcProfilesAndDialogues.kt` | Mayor Aldric |
| `Valenford Council Archive` | `NpcProfilesAndDialogues.kt` | Chronicler Orin |
| `Valenford Civic Watch` | `NpcProfilesAndDialogues.kt` | Herald Rowan, Watchman Merrick |
| `Valenford Smiths Guild` | `NpcProfilesAndDialogues.kt` | Master Torin |
| `Apothecary Guild` | `NpcProfilesAndDialogues.kt` | Alchemist Mira |
| `Order of Light` | `NpcProfilesAndDialogues.kt`, `DungeonAndFrontierData.kt` | Healer Elara, Warden-Paladin Cassian, Wandering Healers Talia, Galen, Dain, Bram, Lyssa, Soren |
| `Order of Light Scouts` | `MinorSitesData.kt` | Scout-Initiate Pell |
| `Order of the Dawn Hearth` | `LivingWorldData.kt` | Pilgrim Mireth |
| `Valenford Border Rangers` | `NpcProfilesAndDialogues.kt` | Captain Lyra, Watch-Scout Kaelen |
| `Silverwind Rangers` | `DungeonAndFrontierData.kt` | Fletcher Rowan |
| `Valenford Taverners` | `NpcProfilesAndDialogues.kt` | Innkeeper Bramwell |
| `Hearthstone Players` | `NpcProfilesAndDialogues.kt` | Minstrel Barden |
| `Leather & Loom Guild` | `NpcProfilesAndDialogues.kt` | Fenna the Tanner |
| `Brookside Anglers` | `NpcProfilesAndDialogues.kt` | Old Barnaby |
| `Valenford Civic Festival Guild` | `NpcProfilesAndDialogues.kt` | Steward Aurelia |
| `Valenford Duelists Guild` | `NpcProfilesAndDialogues.kt` | Arena Master Gareth |
| `Free Trappers` | `NpcProfilesAndDialogues.kt` | Trapper Yara |
| `Free Foresters` | `MinorSitesData.kt` | Old Woodsman Garret |
| `Valenford Freeholders` | `MinorSitesData.kt` | Old Shepherd Tomas |
| `Valenford Pathfinders` | `MinorSitesData.kt` | Ash-Scout Veylan |
| `Ironcrag Freebooters` | `NpcProfilesAndDialogues.kt` | Chief Vane |
| `Ironcrag Watch` | `DungeonAndFrontierData.kt` | Quartermaster Orla |
| `Ironcrag Miners` | `MinorSitesData.kt` | Retired Assayer Halvard |
| `Independent Miners` | `NpcProfilesAndDialogues.kt` | Prospector Durn |
| `Sunlit Harbor Mariners` | `NpcProfilesAndDialogues.kt` | Mariner Corin, Tide-Watch Mirella |
| `Sunlit Harbor Guild` | `DungeonAndFrontierData.kt` | Quartermaster Halia |
| `Sunlit Coast Mariners` | `MinorSitesData.kt` | Fisherwoman Maris |
| `Old Accord Smiths` | `NpcProfilesAndDialogues.kt` | Hermit Smith Borin |
| `Caldera Forge Circle` | `DungeonAndFrontierData.kt` | Ember-Alchemist Talia |
| `Free Reliquarians` | `NpcProfilesAndDialogues.kt` | Relic Peddler Vesper |
| `Silverwind Arcanists` | `NpcProfilesAndDialogues.kt` | Scholar Veyra |
| `Silverwind Collegium` | `LivingWorldData.kt` | Scholar Lyris |
| `Free Road Guild` | `LivingWorldData.kt` | Merchant Varik |
| `Highroad Troubadours` | `LivingWorldData.kt` | Bard Corvus |
| `Frontier Bounty Guild` | `LivingWorldData.kt` | Bounty-Tracker Kael |
| `Independent Pathfinder` | `LivingWorldData.kt` | Pathfinder Sera |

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
- **Guild Compact** (`guild_compact`) — Pledged to Master Torin or Mayor Aldric.
- **Arcane Covenant** (`arcane_covenant`) — Pledged to Alchemist Mira.
- **Frontier Charter** (`frontier_charter`) — Pledged to Captain Lyra. *(Note: Quest objective text also mentions Chief Vane, though only Lyra's dialogue sets `frontier_charter`.)*

---

## 4. Complete Character & NPC Directory

### A. Town of Valenford

| NPC ID | Name | Role / Title | Faction | Location | Disposition & Mannerism |
|---|---|---|---|---|---|
| `npc_torin` | Master Torin | Master of the First Anvil (`BLACKSMITH`) | Valenford Smiths Guild | Guild Smithy (interior) | Blunt, proud of honest steel, slow to forget broken bargains; tests soot-darkened hammer against scarred palm. |
| `npc_aldric` | Mayor Aldric | Mayor of Valenford (`MAYOR`) | Valenford Council | Town Hall & Armory (interior) | Burdened by dwindling coffers; fingers brass signet beside unsealed tax writs. |
| `npc_orin_archivist` | Chronicler Orin | Keeper of the Accord (`SCHOLAR`) | Valenford Council Archive | Town Hall & Armory (interior) | Gentle scholar fascinated by maps, charters, and ruins; traces inked valley routes. |
| `npc_mira` | Alchemist Mira | Mistress of Tinctures (`ALCHEMIST`) | Apothecary Guild | Mira's Apothecary (interior) | Silky-voiced pragmatist prizing secrets above council etiquette; swirls violet vial. |
| `npc_healer_town` | Healer Elara | Keeper of the Sanctuary (`HEALER`) | Order of Light | Sanctuary of Light (interior) | Calm, steadfast beside the Sanctuary font with a silvered oak staff. |
| `npc_bramwell` | Innkeeper Bramwell | Master of the Hearthstone (`INNKEEPER`) | Valenford Taverners | The Hearthstone Tavern (interior) | Booming laugh, generous ladle, keeps ear on every caravan road. |
| `npc_barden_minstrel` | Minstrel Barden | Hearthstone Balladeer (`MINSTREL`) | Hearthstone Players | The Hearthstone Tavern (interior) | Quick-witted lute player turning deeds and Crown & Bones upsets into song. |
| `npc_fenna` | Fenna the Tanner | Valenford Master Tanner (`ARTISAN`) | Leather & Loom Guild | Fenna's Leather & Loom (interior) | Brisk perfectionist valuing durable stitching over ornament. |
| `npc_barnaby` | Old Barnaby | Silverwind Veteran Angler (`ANGLER`) | Brookside Anglers | Old Barnaby's Angler Shack (interior) | Weathered storyteller who knows every eddy from brook to reef. |
| `npc_lyra` | Captain Lyra | Captain of the North Gate (`RANGER`) | Valenford Border Rangers | North Gate `(189, 176)` | Vigilant, crisp, deeply protective of the northern woods. |
| `npc_merrick` | Watchman Merrick | South Gate Watchman (`GUARD`) | Valenford Civic Watch | South Gate patrol `(191, 204)` | Steady, neighborly sentry who knows every house and highway; handles civic restitution fines. |
| `npc_crier` | Herald Rowan | Voice of the Plaza (`HERALD`) | Valenford Civic Watch | Central Plaza `(192, 188)` | Quick-tongued, observant proclamation reader tracking caravan gossip. |
| `npc_aurelia_festival` | Steward Aurelia | Keeper of the Seasonal Pavilion (`FESTIVAL_STEWARD`) | Valenford Civic Festival Guild | Central Plaza `(193, 194)` | Radiant organizer dressing the square for every season's fair. |
| `npc_gareth_arena` | Arena Master Gareth | Master of the Proving Grounds (`ARENA_MASTER`) | Valenford Duelists Guild | East Gate Arena `(221, 189)` | Booming pit veteran running 3 tiers of Arena bouts. |
| `npc_vex_fence` | Vex "Silkhand" Corvus | Shadow Fence (`FENCE`) | *(No NpcProfile entry)* | Behind Hearthstone `(177.5, 212.5)` | Buys stolen goods & underworld gear (subterfuge broker). |
| `npc_healer_val_field` | Wandering Healer Talia | Meadow Warden (`HEALER`) | Order of Light | West road `(102, 186)` | Warm-hearted traveler tending the road to Westfield Waystone. |
| `npc_tomas_shepherd` | Old Shepherd Tomas | Westfield Shepherd (`HERMIT`) | Valenford Freeholders | Westfield Shepherd's Shack (interior) | Gentle elder leaning on ash crook beside spiced cider stove. |

### B. Frontier Realms & Minor Sites

| NPC ID | Name | Role / Title | Faction | Realm / Location | Key Note |
|---|---|---|---|---|---|
| `npc_yara_woods` | Trapper Yara | Brookside Outfitter (`MERCHANT`) | Free Trappers | Whispering Woods `(186, 174)` | Prefers pines to stone walls; sells lures & gives taming errand. |
| `npc_kaelen_woods` | Watch-Scout Kaelen | Timberwatch Sentinel (`SCOUT`) | Valenford Border Rangers | Woods — Timberwatch Tower | Weather-beaten scout watching Hollowroot Warren. |
| `npc_rowan_timberwatch` | Fletcher Rowan | Timberwatch Master Fletcher (`MERCHANT`) | Silverwind Rangers | Woods — Timberwatch Tower | Carves yew shafts & venom-tipped arrows; workbench/cot host. |
| `npc_garret_woodsman` | Old Woodsman Garret | Fernhollow Woodsman (`HERMIT`) | Free Foresters | Woods — Fernhollow Hut | Quiet woodsman tending old-growth yew stands. |
| `npc_healer_wandering_1` | Wandering Healer Galen | Grove Pilgrim (`HEALER`) | Order of Light | Woods `(180, 228)` | Woodsman-cleric tending wolf wounds. |
| `npc_vane` | Chief Vane | Ironcrag Stockade Commander (`BANDIT_CHIEF`) | Ironcrag Freebooters | Ironcrag Stockade `(285, 136)` | Cynical tactician respecting steel, coin, and nerve. |
| `npc_durn_ironcrag` | Prospector Durn | Highland Camp Prospector (`MERCHANT`) | Independent Miners | Ironcrag Crossroads `(194, 183)` | Grit-toothed veteran driven from northern basalt vein. |
| `npc_orla_ironcrag` | Quartermaster Orla | Highland Garrison Quartermaster (`BLACKSMITH`) | Ironcrag Watch | Ironcrag — Eastern Watchtower | No-nonsense smith-soldier keeping garrison supplied. |
| `npc_halvard_assayer` | Retired Assayer Halvard | Retired Guild Assayer (`BLACKSMITH`) | Ironcrag Miners | Ironcrag — Old Assay Office | Sharp-eyed old mineralogist testing highland ore purity. |
| `npc_healer_ironcrag` | Wandering Healer Dain | Crag Confessor (`HEALER`) | Order of Light | Ironcrag `(168, 214)` | Stoic cleric tending battered prospectors. |
| `npc_corin` | Mariner Corin | Harbor Chandlery Master (`MERCHANT`) | Sunlit Harbor Mariners | Coast — Harbor Chandlery | Salt-seasoned quartermaster with a keen eye for smugglers. |
| `npc_halia_harbor` | Quartermaster Halia | Harbor Provisioner & Apothecary (`ALCHEMIST`) | Sunlit Harbor Guild | Coast — Harbor Chandlery | Brews sea-mist salves & saffron bisque. |
| `npc_mirella_coast` | Tide-Watch Mirella | Cliffside Beacon Keeper (`SCOUT`) | Sunlit Harbor Mariners | Coast — Tidewatch Tower | Sharp-eyed lighthouse keeper logging crimson flashes. |
| `npc_maris_fisher` | Fisherwoman Maris | Tide-Mouth Fisherwoman (`ANGLER`) | Sunlit Coast Mariners | Coast — Driftwood Fisher's Hut | Netmender where Silverwind Brook meets surf. |
| `npc_mirek_fence` | Quartermaster Mirek | Cove Fence (`FENCE`) | *(No NpcProfile entry)* | Coast — Smuggler's Cove `(51, 253)` | Shadow broker on the western shore. |
| `npc_healer_wandering_4` | Wandering Healer Bram | Harbortide Almoner (`HEALER`) | Order of Light | Coast `(172, 168)` | Sea-weathered healer tending sailors. |
| `npc_borin` | Hermit Smith Borin | Volcanic Forgemaster (`HERMIT`) | Old Accord Smiths | Caldera — Forge Outpost | Torin's gruff elder mentor remembering pre-Sundering caldera. |
| `npc_talia_caldera` | Ember-Alchemist Talia | Volcanic Blade-Oil Alchemist (`ALCHEMIST`) | Caldera Forge Circle | Caldera — Forge Outpost | Distills Rime Oil & frost-wards beside Borin's anvil. |
| `npc_veylan_scout` | Ash-Scout Veylan | Ashen Rim Scout (`SCOUT`) | Valenford Pathfinders | Caldera — Cinder-Scout's Refuge | Charts volcanic vents & salamander nests. |
| `npc_healer_wandering_3` | Wandering Healer Lyssa | Ash-Road Sister (`HEALER`) | Order of Light | Caldera `(168, 212)` | Ash-cloth medic tending explorers near caldera vents. |
| `npc_vesper_ruins` | Relic Peddler Vesper | Watchfire Relic Peddler (`MERCHANT`) | Free Reliquarians | Ruins gate `(194, 41)` | Wry merchant camping boldly outside Haunted Ruins. |
| `npc_veyra_ruins` | Scholar Veyra | Archivist of the Sealed Wing (`SCHOLAR`) | Silverwind Arcanists | Ruins — Sealed Scriptorium | Haunted mage preserving Malakor's pre-fall journals. |
| `npc_cassian_ruins` | Warden-Paladin Cassian | Order of Light Vanguard (`GUARD`) | Order of Light | Ruins — Sealed Scriptorium | Steadfast paladin guarding Veyra with Argent Silver Oil. |
| `npc_pell_scout` | Scout-Initiate Pell | Watch-Shack Initiate (`SCOUT`) | Order of Light Scouts | Ruins — Overrun Watch-Shack | Young scout refusing to yield NW ruins post. |
| `npc_healer_wandering_2` | Wandering Healer Soren | Ruins Beacon Cleric (`HEALER`) | Order of Light | Ruins `(170, 102)` | Holds vigil beneath cursed air with raised ward-staff. |

### C. Roaming Traveling NPCs (`TRAVELING_NPC_SPECS`)
All six migrate between biome route anchors: Valenford `(174,191)`, Woods `(186,179)`, Ironcrag `(187,184)`, Coast `(183,244)`, Caldera `(183,189)`, Ruins `(167,181)`.

| ID | Name | Title | Faction | Function / Special |
|---|---|---|---|---|
| `traveler_caravan_merchant` | Merchant Varik | Silkroad Caravan Master | Free Road Guild | Opens `CARAVAN_EXCHANGE` market (gems, linings, artificer cores) |
| `traveler_wandering_scholar` | Scholar Lyris | Itinerant Rune-Scholar | Silverwind Collegium | Teaches Rare Blueprints (`75g` -> unlocks blueprint or Runecraft XP + `gem_jade`); shrine lore; dusk ghost tale |
| `traveler_pilgrim_healer` | Pilgrim Mireth | Wayfaring Sun-Pilgrim | Order of the Dawn Hearth | Free heal/restore (`+2 Rep`); survival tips (`survival_brook_rest`) |
| `traveler_campfire_minstrel` | Bard Corvus | Wandering Hearth-Minstrel | Highroad Troubadours | Hearth Ballad buff (`+Rest`, `+Athletics`); dusk ghost story (`+8 Fame`, unlocks `chronicle_malakor` & `lich_citadel_ledger`) |
| `traveler_bounty_hunter` | Bounty-Tracker Kael | Iron-Writ Hunter | Frontier Bounty Guild | Quarry notes (`+0.55 Tactics XP`, unlocks `reputation_fame_ways`) |
| `traveler_rival_ranger` | Pathfinder Sera | Dawnblade Rival | Independent Pathfinder | Friendly rivalry (`+0.55 Cartography XP`, `+5 Fame`, unlocks `tidewatch_lighthouse_notes`) |

### D. Named Historical / Off-Screen Characters (Books & Lore)
- **Bursar Aldric the Elder** — Author of *Silverwind River-Bridge & Tariff Roll* (`book_town_toll_ledger`).
- **Miller Hobb** — Former miller of *Silverwind Old Millhouse Ruins* (`book_minor_val_mill`).
- **Warden Hal** — Author of *Mossbank Road-Warden's Roster* (`book_minor_val_leanto`).
- **Trapper Fennick** — Former keeper of *Briarbrook Trapper's Shack* (`book_minor_woods_trapper`).
- **Quarrymaster Boren** — Issued lockdown order at *Golem-Shattered Quarry Ruin* (`book_minor_ironcrag_quarry`).
- **Bell-Keeper Alden** — Author of *Bell-Keeper's Last Litany* (`book_minor_ruins_chapel`).
- **Apprentice Corvus** — Author of *Apprentice's Warning on the Crown* (`book_minor_ruins_study`).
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
- **Acquisition:** `homestead_deed` (*Homestead Land Deed*) — 100,000g+ from Mayor Aldric OR Field-Crafted (Tinkering 25+: 80 Oak, 45 Yew, 60 Iron, 35 Steel, 45 Hide, 30 Coal, 8 Jade). Claims a permanent `9x9` plot in any biome outside 9 formal settlement exclusion zones.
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
  4. `BLOSSOM_DRIFT` (*Amber Blossom Drift*, Day, Valenford/Woods): `+25% Flora yield`, `+20% Stam Regen`, `+15% Taming Calm` *(note: references missing `"moonleaf_herb"` ID)*.
  5. `THUNDER_CHARGE` (*Thunderhead Charge*, Day): Lightning rings charge veins for `+35% Mining yield` (`mithril_ore`).
  6. `EMBER_STORM` (*Cinder Ember-Storm*, Day, Caldera/Ironcrag): `+20% Blacksmithing & Smelting XP`, drifts `obsidian_shard`, mild heat exposure.

### E. Treasure Chains (`TREASURE_CHAIN_DEFS`) & Riddle Treasures
- **4 Multi-Stage Treasure Chains:** `chain_tidecaller_meridian` (*The Tidecaller's Meridian*), `chain_elderwood_survey` (*Charter of the Silver Stag*), `chain_ironcrag_vault` (*Durn's Lost Mithril Ledger*, Carto 20+), `chain_archon_atlas` (*The Pale Crown Grand Survey*, Carto 35+).
- **15 Curated Treasure Spots** across Woods/Coast/Ironcrag/Caldera/Ruins, **12 Riddle Treasures**, and **10 Dungeon Wing/Alcove/Sanctum Treasures**.

### F. Tameable Bestiary (`PetRosterCatalog.kt` — 32 Tameable + 2 Non-Tameable Humans)
- Non-tameable: `BANDIT`, `BANDIT_ARCHER`.
- T1 Common (Lv 0–18): Meadow Hare, Coastal Gull, Mossback Turtle, Red Fox, Peregrine Falcon, Reef Pinchcrab.
- T2 Wild (Lv 20–38): Lumimoth, Sylvan Stag, Craghorn Ram, Aether Jelly, Tusked Boar, Timber Wolf, Ironback Grizzly.
- T3 Rare (Lv 40–58): Lantern Wisp, Starlight Fawn, Tidepool Drake, Crystal Vulpine, Thornbound Bramble, Ember Salamander.
- T4 Elite (Lv 62–77): Risen Skeleton, Stormcrest Griffin, Gloom Stalker, Frostmane Manticore, Ashwing Wyvern, Runed Stone Golem.
- T5 Mythic/Apex (Lv 80–98): Moonveil Unicorn, Cinderborn Phoenix, Lich Lord, Tidebound Leviathan, Obsidian Behemoth, Astral Sentinel, Elder Void-Dragon.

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
| `mayors_ledger` | The Mayor's Missing Ledger | Mayor Aldric | Talk to Aldric (`stage 0→1`, unlocks `lich_citadel_ledger`, `chronicle_malakor`) | Stage 1: Defeat Lich Lord (drops `tax_ledger`, sets `stage→2`) | **`returned_to_mayor` (Aldric, `-1x tax_ledger`):** +260g, +2x `mithril_ingot`. **`sold_to_mira` (Mira, `-1x tax_ledger`):** +320g, +3x `healing_potion`, unlocks `mira_ledger_interest`, **-10 Rep** (+ potion discount). |
| `hearth_and_grain` | Hearthbread for the Watch | Innkeeper Bramwell | Talk to Bramwell (`stage 0→1`) | Stage 1: Deliver `2x hearth_bread` OR `2x roasted_venison` to Captain Lyra (`stage→2`, +10/+12 Rep) | Return to Bramwell (`stage→99`): **+120g, +22 Fame, +12 Rep, +2x `valenford_hearth_pie`, +2.5 Cooking XP** |
| `tanners_craft` | Hides of the Meadow | Fenna the Tanner | Talk to Fenna (`stage 0→1`) | Stage 1: Give `4x cured_hide` to Fenna → gives `fenna_leather_bundle` (`stage→2`). Deliver bundle to Torin (`stage→3`, +8 Rep, +1.5 Smithing XP). | Return to Fenna (`stage→99`): **+145g, +25 Fame, +12 Rep, +1x `ranger_hood`, +2.8 Tailoring XP** |
| `bell_of_silverwind` | The Drowned Bridge Bell | Old Barnaby | Talk to Barnaby (`stage 0→1`) | Stage 1: Catch 3 fish in Silverwind Brook (`subGoal=3` → awards `silverwind_toll_bell`). Stage 2: Read `book_town_toll_ledger` (`CraftingEconomyAndQuests.kt:1017` → `stage=3`). | Return to Barnaby (`-1x silverwind_toll_bell`, `stage→99`): **+185g, +32 Fame, +14 Rep, +3x `lure_fey`, +3.2 Fishing XP, unlocks `chronicle_sunken_mint`** |
| `apprentice_reagents` | Moonleaf & Mortar | Alchemist Mira | Talk to Mira (`stage 0→1`) | Stage 1: Carry `3x arcane_herb` (Moonleaf) | Turn in to Mira (`-3x arcane_herb`, `stage→99`): **+155g, +28 Fame, +2x `elixir_fire_ward`, +3.0 Alchemy XP** |
| `sanctuary_vigil` | Lanterns Against the Dusk | Healer Elara | Talk to Elara (`stage 0→1`, grants `2x consecrated_oil`) | Stage 1: Give `1x consecrated_oil` to Talia `(102, 186)` (`stage→2`, +8 Rep). Stage 2: Give `1x consecrated_oil` to Galen `(180, 228)` (`stage→3`, +10 Rep). | Return to Elara (`stage→99`): **+165g, +35 Fame, +22 Rep, +3x `healing_potion`, +2.5 Magery XP** |
| `chronicle_of_stones` | Echoes of the Six Waystones | Chronicler Orin | Talk to Orin (`stage 0→1`) | Stage 1: Attune 4+ Waystones & read 3+ lore books | Return to Orin (`stage→99`): **+240g, +45 Fame, +4x `waystone_charge`, +4.0 Cartography XP** |
| `timberwatch_wolf_bane` | Howls of Hollowroot | Watch-Scout Kaelen | Talk to Kaelen (`stage 0→1`) | Stage 1: Kill 4 Wolves/Thorn Sprites OR slay `elite_fenris_alpha` in Woods (`subGoal=4`) | Return to Kaelen (`stage→99`): **+195g, +40 Fame, +15 Rep, +2x `elderwood_venison_stew`, +3.0 Archery XP** |
| `trapper_snare_line` | Furs & Fey-Dust | Trapper Yara | Talk to Yara (`stage 0→1`) | Stage 1: Deliver `3x cured_hide` **OR** `2x fey_dust` | **Hide:** +170g, +35 Fame, +3x `silken_snare`, +3.2 Taming XP. **Fey Dust:** +210g, +40 Fame, +2x `rune_tether`, +3.8 Taming XP. |
| `smugglers_beacon` | Lanterns of Smuggler's Cove | Tide-Watch Mirella | Talk to Mirella (`stage 0→1`) | Stage 1: Defeat Coast Bandit/Tide Drake/boss OR loot Coast chest → grants `smuggler_cipher` (`stage→2`) | **`harbor_honor` (Mirella, `-1x smuggler_cipher`):** +230g, +45 Fame, +20 Rep, +2x `sunlit_saffron_bisque`, +3.0 Cartography XP. **`corin_deal` (Corin, `-1x smuggler_cipher`):** +290g, +35 Fame, **-8 Rep**, +2x `lure_mithril`, +3.0 Mercantile XP. |
| `durns_mithril_claim` | The Lost Claim of Ironcrag | Prospector Durn | Talk to Durn (`stage 0→1`) | Stage 1: Slay 3 Ironcrag Golems/Bandits OR `elite_grimjaw_golem` (`subGoal=3`) + bring `2x iron_ingot` | Return to Durn (`-2x iron_ingot`, `stage→99`): **+250g, +50 Fame, +15 Rep, +2x `mithril_ingot`, +3.5 Mining XP** |
| `borins_obsidian_temper` | Trial of the Volcanic Anvil | Hermit Smith Borin | Talk to Borin (`stage 0→1`) | Stage 1: Bring `2x obsidian_shard` *(summary mentions Wyvern Scale/Ignis too; dialogue only requires `2x obsidian_shard`)* | Return to Borin (`-2x obsidian_shard`, `stage→99`): **+320g, +65 Fame, +2x `caldera_cinder_chili`, +4.5 Blacksmithing XP** |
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
| `mystery_eastern_wellspring` | Grounded Mystery · Valenford | `book_mira_herbarium` (or `npc_mira`), enter `IRONCRAG`, `book_tavern_almanac` | **`well_expose` (`wellspring_exposed`):** +18 Rep, +35 Fame, +140g, +2.0 Mercantile. **`well_purify` (`wellspring_purified`):** +12 Rep, +30 Fame, +80g, +3.0 Alchemy, +3x `moonleaf_herb` *(fallback bug — see Audit Findings)*. **`well_conceal` (`wellspring_concealed`):** -10 Rep, +15 Fame, +310g, +2.5 Subterfuge, +2x `ectoplasm`. | `letter_mira_spring` |
| `mystery_silverwind_bell` | Cozy Adventure · Valenford | `book_town_toll_ledger`, `book_silverwind_tide_almanac`, enter `COAST` or witness `KING_TIDE` | **`bell_restore` (`bell_restored`):** +24 Rep, +48 Fame, +180g, +2.5 Fishing. **`bell_mint` (`bell_salvaged`):** -4 Rep, +22 Fame, +390g, +2.0 Cartography. | `letter_barnaby_bell` |
| `mystery_red_tide_lanterns` | Dark Intrigue · Coast | `book_tavern_almanac`, enter `COAST`, `book_tanners_pattern_book` | **`red_watch` (`red_tide_broken`):** +20 Rep, +40 Fame, +210g, +2.0 Tactics. **`red_pact` (`red_tide_pact`):** -12 Rep, +25 Fame, +350g, +3.0 Subterfuge. | `letter_mirella_cove` |
| `mystery_first_arcanist` | Mythic Lore · Ruins | `book_accord_charter`, `book_smithy_alloy_manual` or `CALDERA`, enter `RUINS` or witness `STARFALL` | **`arc_preserve` (`arcanist_archived`):** +16 Rep, +55 Fame, +175g, +3.0 Magery. **`arc_absorb` (`arcanist_absorbed`):** -6 Rep, +42 Fame, +120g, +3.5 Runecraft, +3x `fey_dust`. | `letter_orin_echoes` |

### E. Rotating Guild Bounty Contracts (`rollExpandedBountyContracts`)
- **Hunt:** `bounty_wolves` (4), `bounty_bandits` (4), `bounty_skeletons` (4), `bounty_golems` (3), `bounty_drakes` (2), `bounty_sprites` (3).
- **Fish:** `bounty_trout` (4), `bounty_snapper` (3), `bounty_moonbass` (3).
- **Craft:** `bounty_forge_ingots` (3), `bounty_field_brews` (3), `bounty_hearth_feast` (4), `bounty_guild_tailor` (3).
- **Awakened Elite Bounties:** Dynamic `awakened_<eliteId>` contracts unlocked for every elite quarry already in `player.defeatedElites` (2.1x gold, +45 bonus fame, +18 rep, +3.2 Tactics XP).

---

## 9. Progression & Consistency Flags Reference (`PlayerState`)

- `reputation` / `fame` / `bountyGold`
- `knownRumors` (`List<String>`) & `knownChronicles` (`List<String>`)
- `discoveredRealms` (`List<BiomeId>`), `discoveredStructures` (`List<String>`), `attunedWaystones` (`List<String>`)
- `defeatedElites` (`List<String>`), `defeatedBosses` (`List<String>`), `claimedRelicChests` (`List<String>`)
- `unlockedMechanisms` (`List<String>` — e.g., `gate_sanctum_interior_<dungeon>`)
- `readLoreBooks` (`List<String>`), `resolvedLoreShrines` (`List<String>`)
- `claimedRealmMilestones`, `unlockedCartographerRecipes`, `treasureHuntsCompleted`
- `discoveredBlueprints`, `unlockedCraftingPerks`, `festivalsAttended`, `claimedDeeds` (31 total Heroic Deeds in `HEROIC_DEEDS`)
- `mysteryProgress` (`Map<String, MysteryProgress>`), `worldAftermathTags` (`List<String>`), `bestiaryKills` (`Map<String, Int>`), `discoveredAnomalies` (`Map<String, AnomalyDiscoveryRecord>`), `receivedLetters` (`List<String>`)

---

## 10. Audit Findings & Inconsistencies to Address Later

The following concrete mismatches were uncovered during this read-only audit (left untouched per instructions):

1. **Missing Item Template ID `"moonleaf_herb"`:**
   - The real template ID for *Moonleaf Herb* in `ItemsAndLoadouts.kt` is **`"arcane_herb"`**.
   - Both `ExpansionMysteriesData.kt` (`well_purify` reward) and `ExpansionAnomaliesAndBarksData.kt` (`BLOSSOM_DRIFT.rareDropTemplateId`) reference `"moonleaf_herb"`, causing `createItemFromTemplate()` to fall back to a generic `"Trade goods."` item valued at `5g`.
2. **Stale Quest Turn-In Status Strings (`CombatAndActions.kt`):**
   - Lines 563 & 583 direct the player to *"Harbor Master **Orin** at Saltreach"* (Orin is Chronicler Orin in Valenford Town Hall; Mariner Corin is at Saltreach/Sunlit Harbor).
   - Line 569 directs the player to turn in `highland_stone_heart` to *"Master Torin at Valenford Smithy"*, whereas `ExpandedQuestDialogues.kt` actually accepts it at `npc_orin_archivist`.
3. **Outdated Homestead Rumor Copy (`LoreAndDirectoryData.kt:196–200`):**
   - `valenford_camp_homestead` still advertises claiming a plot *"for just 60 gold"* east of the Hearthstone Tavern, whereas `HomesteadAndDeedsData.kt` now gates homesteads behind the **Homestead Land Deed** (`100,000g+` from Mayor Aldric or high-tier Field Craft).
4. **Overlapping Character Names:**
   - **Rowan:** `npc_crier` (*Herald Rowan*) vs `npc_rowan_timberwatch` (*Fletcher Rowan*).
   - **Corvus:** `traveler_campfire_minstrel` (*Bard Corvus*), `npc_vex_fence` (*Vex "Silkhand" Corvus*), and lore author *Apprentice Corvus*.
   - **Talia:** `npc_healer_val_field` (*Wandering Healer Talia*) vs `npc_talia_caldera` (*Ember-Alchemist Talia*).
   - **Borin / Boren:** `npc_borin` (*Hermit Smith Borin*) vs *Quarrymaster Boren* (`book_minor_ironcrag_quarry`).
5. **Fragmented Faction Naming:**
   - Related civic/guild bodies use distinct faction strings (e.g., `Valenford Border Rangers` vs `Silverwind Rangers`; `Sunlit Harbor Mariners` vs `Sunlit Harbor Guild` vs `Sunlit Coast Mariners`; `Order of Light` vs `Order of Light Scouts` vs `Order of the Dawn Hearth`; `Silverwind Arcanists` vs `Silverwind Collegium`; `Old Accord Smiths` vs `Valenford Smiths Guild`; `Independent Miners` vs `Ironcrag Miners`).
6. **Missing `NpcProfile` Entries:**
   - Both shadow fences (`npc_vex_fence` and `npc_mirek_fence`) spawn in the world without entries in `NPC_PROFILES`.
7. **Quest Objective vs. Actual Requirement Gaps:**
   - `main_accord_saga` Act VI mentions Chief Vane for `frontier_charter`, but only Captain Lyra offers that dialogue branch.
   - `borins_obsidian_temper` summary asks for Obsidian Shards + Wyvern Scale / Ignis, whereas dialogue turn-in only checks `2x obsidian_shard`.
   - `sanctums_of_the_six`, `chronicle_of_stones`, and `trapper_snare_line` describe multi-part prerequisites in objectives that should be cross-checked against dialogue turn-in checks if tightening quest gating later.
8. **Herbalism Terminology Cleanup:**
   - Herbalism is now merged into `SkillId.ALCHEMY`, though a few UI/lore notes still refer to "Herbalism" separately.
