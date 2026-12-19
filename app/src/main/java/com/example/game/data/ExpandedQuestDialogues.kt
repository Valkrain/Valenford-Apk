package com.example.game.data

import com.example.game.model.*

/**
 * Dynamic atmosphere flavor tailored to Valenford NPCs so every resident reacts naturally
 * to time of day, current weather, and Main Saga progress.
 */
private fun valenfordAtmosphereLead(npcId: String, ctx: DialogueContext, sagaStage: Int, sagaBranch: String?): String {
    if (sagaStage >= 99) {
        val endingNote = when (sagaBranch) {
            "shatter_crown" -> "Ever since you shattered the Pale Crown on the First Anvil, the square feels warmer than it has in fourteen winters."
            "seal_crown" -> "Knowing the Pale Crown lies warded beneath the Sanctuary lets the whole valley breathe easier."
            "bind_crown" -> "Folk whisper in awe—and quiet caution—about the Pale Crown's remnant power you bound to yourself."
            else -> "Songs of the Reforged Accord already echo from Silverwind Brook to the northern passes."
        }
        return "$endingNote "
    }
    val weatherLine = when (ctx.weather) {
        WeatherKind.RAIN -> when (npcId) {
            "npc_barnaby" -> "Silver rain pattering on the brook—best biting weather all week! "
            "npc_torin" -> "Rain hissing off the smithy eaves keeps the forge-air brisk. "
            "npc_bramwell" -> "Nothing packs the Hearthstone like a steady Valenford rain. "
            else -> "Mind the slick cobbles in this silver rain. "
        }
        WeatherKind.FOG -> when (npcId) {
            "npc_merrick", "npc_lyra" -> "Thick valley fog tonight—makes keeping watch along the walls twice as tense. "
            "npc_mira" -> "Mist clings to Moonleaf petals just the way I like for distilling. "
            else -> "Heavy mist rolling off Silverwind Brook today. "
        }
        WeatherKind.STORM -> when (npcId) {
            "npc_bramwell" -> "Step inside out of that squall—the hearth fire's roaring! "
            "npc_fenna" -> "Storm winds like these prove why everyone needs an oiled leather cloak. "
            else -> "Fierce tempest rattling the shutters—glad you're out of the wind. "
        }
        WeatherKind.HEATWAVE -> "Rare summer heat shimmering across the valley cobbles—keep a full waterskin handy. "
        WeatherKind.BLIZZARD -> "Biting highland gusts sweeping down the pass—warm yourself indoors! "
        WeatherKind.CLEAR -> when (ctx.dayPhase) {
            DayPhase.DAWN -> "Crisp Valenford dawn—the ovens and anvils are just warming up. "
            DayPhase.DUSK -> "Lanterns are flickering on around the plaza as dusk settles. "
            DayPhase.NIGHT -> "Quiet starlit watch across the square tonight. "
            DayPhase.DAY -> ""
        }
    }
    return weatherLine
}

private fun buildNewValenfordNpcTree(
    npcId: String,
    quests: List<QuestProgress>,
    ctx: DialogueContext,
): Map<String, DialogueNode>? {
    val qMap = quests.associateBy { it.id }
    val saga = qMap["main_accord_saga"]
    val charName = ctx.appearance?.name?.ifBlank { "Traveler" } ?: "Traveler"
    val perks = getCivicReputationPerks(ctx.reputation)
    val civicLead = perks.civicTitle?.let { "Hail, $it! " } ?: ""
    val atmos = valenfordAtmosphereLead(npcId, ctx, saga?.stage ?: 0, saga?.branch) + civicLead

    when (npcId) {
        "npc_bramwell" -> {
            val qHearth = qMap["hearth_and_grain"]
            val roomFeeLabel = if (perks.freeInnStays) "Complimentary · ${perks.civicTitle ?: "Respected"}" else "15g"
            val choices = mutableListOf<DialogueChoice>()
            when (qHearth?.stage ?: 0) {
                0 -> choices += DialogueChoice(
                    label = "[Quest] \"Need a hand with the tavern ovens or North Gate watch?\"",
                    nextNodeId = "hearth_offer",
                )
                1 -> choices += DialogueChoice(
                    label = "[Quest] Remind me what Captain Lyra needs at the North Gate.",
                    nextNodeId = "hearth_active",
                )
                2 -> choices += DialogueChoice(
                    label = "[Quest] \"Captain Lyra received the hot provisions!\"",
                    nextNodeId = "hearth_complete",
                    effect = DialogueEffect(
                        questId = "hearth_and_grain",
                        setQuestStage = 99,
                        completeQuest = true,
                        giveGold = 120,
                        giveFame = 22,
                        giveReputation = 12,
                        giveItem = ItemQuantity("valenford_hearth_pie", 2),
                        giveSkillXp = SkillId.COOKING to 2.5,
                    ),
                )
            }
            choices += DialogueChoice(
                label = "Book a private featherbed room & hot supper ($roomFeeLabel)",
                nextNodeId = "bramwell_lodging",
                effect = DialogueEffect(bookTavernLodging = true),
            )
            choices += DialogueChoice(
                label = "Play Crown & Bones at the tavern dice table",
                nextNodeId = "__OPEN_DICE__",
                effect = DialogueEffect(unlockRumorId = "tavern_crown_and_bones"),
            )
            choices += DialogueChoice("Tell me about the stations inside the Hearthstone.", nextNodeId = "house_tour")
            choices += DialogueChoice("Any evening rumors from traveling caravans?", nextNodeId = "tavern_gossip", effect = DialogueEffect(unlockRumorId = "frontier_highways"))
            choices += DialogueChoice("I'll warm by the hearth awhile.")

            return mapOf(
                "root" to DialogueNode(
                    id = "root",
                    speaker = "Innkeeper Bramwell",
                    text = "${atmos}Welcome to The Hearthstone Tavern, $charName! Pull up a stool—my stew-pot's simmering, Minstrel Barden's tuning by the fire, and the Crown & Bones felt table is open till dawn.",
                    choices = choices,
                ),
                "bramwell_lodging" to DialogueNode(
                    id = "bramwell_lodging",
                    speaker = "Innkeeper Bramwell",
                    text = if (perks.freeInnStays) {
                        "Your upstairs room is kept spotless with fresh cider and hearth-pie, ${perks.civicTitle ?: "friend"}! Complimentary stay on the house—that Tavern-Rested vigor even earns you a lucky dice re-roll at Crown & Bones!"
                    } else {
                        "Right upstairs to our warmest featherbed! Fresh pie, spiced cider, dry clothes, and full Tavern-Rested vigor—that even grants you one lucky dice re-roll at the Crown & Bones table!"
                    },
                    choices = listOf(DialogueChoice("Back to other topics.", nextNodeId = "root"), DialogueChoice("Sleep easy tonight.")),
                ),
                "hearth_offer" to DialogueNode(
                    id = "hearth_offer",
                    speaker = "Innkeeper Bramwell",
                    text = "You've got good timing! Captain Lyra's rangers at the North Gate have been pulling double shifts since wolves started prowling near the timberline. Cook or gather 2x Hearthloaf Bread or Roasted Venison—feel free to use my Cooking Hearth right over there for a +15% Cooking bonus—and carry them up to Captain Lyra!",
                    choices = listOf(
                        DialogueChoice(
                            label = "Accept \"Hearthbread for the Watch\"",
                            nextNodeId = "hearth_accepted",
                            effect = DialogueEffect(
                                questId = "hearth_and_grain",
                                setQuestStage = 1,
                                pinWaypoint = CustomWaypoint(BiomeId.VALENFORD, 189.0, 176.0, "Captain Lyra (North Gate)"),
                            ),
                        ),
                        DialogueChoice("Maybe later, Bramwell.", nextNodeId = "root"),
                    ),
                ),
                "hearth_accepted" to DialogueNode(
                    id = "hearth_accepted",
                    speaker = "Innkeeper Bramwell",
                    text = "Bless your boots! Use my Cooking Fireplace by the north wall whenever you want—it cooks hotter and teaches faster than a trail campfire. Grab a splash from the Spring Cask too if your waterskin's dry.",
                    choices = listOf(DialogueChoice("I'll feed the watch.")),
                ),
                "hearth_active" to DialogueNode(
                    id = "hearth_active",
                    speaker = "Innkeeper Bramwell",
                    text = "Bring 2x Hearthloaf Bread or Roasted Venison up to Captain Lyra standing guard at Valenford's North Gate (189, 176). You can bake bread or roast venison right at my Cooking Fireplace!",
                    choices = listOf(DialogueChoice("Back to other topics.", nextNodeId = "root"), DialogueChoice("On my way.")),
                ),
                "hearth_complete" to DialogueNode(
                    id = "hearth_complete",
                    speaker = "Innkeeper Bramwell",
                    text = "Lyra sent word—her scouts nearly wept over warm loaves! Here's 120 gold and two fresh Valenford Hearth Pies straight from the brick oven. My hearth and pantry are always open to a friend of the watch.",
                    choices = listOf(DialogueChoice("Pleasure doing business, Bramwell.")),
                ),
                "house_tour" to DialogueNode(
                    id = "house_tour",
                    speaker = "Innkeeper Bramwell",
                    text = "Make yourself at home: the Cooking Fireplace grants +15% Cooking mastery when you brew meals, the emerald-felt Crown & Bones table in the southeast corner hosts friendly 2d6 wagers, the Spring & Cider Cask refills hydration free, and the Traveler's Almanac holds road notes.",
                    choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Good to know!")),
                ),
                "tavern_gossip" to DialogueNode(
                    id = "tavern_gossip",
                    speaker = "Innkeeper Bramwell",
                    text = "Caravan drivers swear Chief Vane's boys are taxing Ironcrag East, sailors from Sunlit Coast whisper about false red lanterns near Smuggler's Cove, and Minstrel Barden's been collecting verses about Valenford's Civic Charter honors!",
                    choices = listOf(
                        DialogueChoice("Ask about Valenford's Civic Charter ranks.", nextNodeId = "tavern_charter", effect = DialogueEffect(unlockRumorId = "valenford_civic_honors")),
                        DialogueChoice("Ask something else.", nextNodeId = "root"),
                        DialogueChoice("Thanks for the ear, Bramwell."),
                    ),
                ),
                "tavern_charter" to DialogueNode(
                    id = "tavern_charter",
                    speaker = "Innkeeper Bramwell",
                    text = "Earn +10 Reputation to become a Friend of the Watch (free inn beds & 5% market favor), +40 for Chartered Warden (free minstrel ballads & 12% favor), or +100 for Paragon of the Accord (20% market discount town-wide)!",
                    choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Worth striving for!")),
                ),
            )
        }

        "npc_barden_minstrel" -> {
            val songFeeLabel = if (perks.freeMinstrelSongs) "Complimentary · ${perks.civicTitle ?: "Renowned"}" else "12g"
            return mapOf(
                "root" to DialogueNode(
                    id = "root",
                    speaker = "Minstrel Barden",
                    text = "${atmos}Well met by hearthlight, $charName! Every weary ranger and bold adventurer deserves a chorus before dawn. Fancy a brisk ballad for the road or a hand at Crown & Bones?",
                    choices = listOf(
                        DialogueChoice(
                            label = "Commission a Hearthside Ballad ($songFeeLabel — +12% Speed, +20% Regen, +8% Skill XP)",
                            nextNodeId = "ballad_played",
                            effect = DialogueEffect(commissionMinstrelBuff = true, unlockRumorId = "minstrel_hearth_ballads"),
                        ),
                        DialogueChoice(
                            label = "Toss ivory dice at Crown & Bones",
                            nextNodeId = "__OPEN_DICE__",
                            effect = DialogueEffect(unlockRumorId = "tavern_crown_and_bones"),
                        ),
                        DialogueChoice(
                            label = "What stories and songs are folk trading tonight?",
                            nextNodeId = "minstrel_tales",
                            effect = DialogueEffect(unlockRumorId = "valenford_civic_honors"),
                        ),
                        DialogueChoice("Just enjoying the lute music, Barden."),
                    ),
                ),
                "ballad_played" to DialogueNode(
                    id = "ballad_played",
                    speaker = "Minstrel Barden",
                    text = if (perks.freeMinstrelSongs) {
                        "*Strums a golden silver-pegged chord* Not a copper from a ${perks.civicTitle ?: "friend of the realm"}! Carry that rhythm down the highway (+12% Speed, +20% Stamina/MP Regen, +8% Skill XP for 6 minutes)."
                    } else {
                        "*Strums a lively road cadence* May this chorus keep frost from your cloak and steel light in your hand (+12% Speed, +20% Stamina/MP Regen, +8% Skill XP for 6 minutes)!"
                    },
                    choices = listOf(DialogueChoice("Back to other requests.", nextNodeId = "root"), DialogueChoice("Fine playing, Barden!")),
                ),
                "minstrel_tales" to DialogueNode(
                    id = "minstrel_tales",
                    speaker = "Minstrel Barden",
                    text = "Tonight's crowd sings of Watchman Merrick's lantern rounds past dusk, of Tavern-Rested gamblers rolling double-six Crown Rolls over at Bramwell's green table, and of how Valenford rewards heroes who earn the title of Friend, Warden, or Paragon!",
                    choices = listOf(
                        DialogueChoice("Play a round of Crown & Bones!", nextNodeId = "__OPEN_DICE__"),
                        DialogueChoice("Back.", nextNodeId = "root"),
                    ),
                ),
            )
        }

        "npc_fenna" -> {
            val qTan = qMap["tanners_craft"]
            val choices = mutableListOf<DialogueChoice>()
            when (qTan?.stage ?: 0) {
                0 -> choices += DialogueChoice(
                    label = "[Quest] \"Your loom and workbench look busy—need supplies?\"",
                    nextNodeId = "tan_offer",
                )
                1 -> {
                    choices += DialogueChoice(
                        label = "[Quest] Deliver 4x Cured Hide for the scout cloaks & Torin's aprons",
                        nextNodeId = "tan_stage2",
                        requiresItem = ItemQuantity("cured_hide", 4),
                        effect = DialogueEffect(
                            questId = "tanners_craft",
                            setQuestStage = 2,
                            takeItem = ItemQuantity("cured_hide", 4),
                            giveItem = ItemQuantity("fenna_leather_bundle", 1),
                            pinWaypoint = CustomWaypoint(BiomeId.VALENFORD, 181.0, 183.0, "Master Torin's Smithy"),
                        ),
                    )
                    choices += DialogueChoice("[Quest] Where can I find Cured Hide easily?", nextNodeId = "tan_hint")
                }
                2 -> choices += DialogueChoice(
                    label = "[Quest] Remind me where to deliver the apron bundle.",
                    nextNodeId = "tan_stage2_remind",
                )
                3 -> choices += DialogueChoice(
                    label = "[Quest] \"Master Torin accepted the aprons and marked your rivet debt paid!\"",
                    nextNodeId = "tan_complete",
                    effect = DialogueEffect(
                        questId = "tanners_craft",
                        setQuestStage = 99,
                        completeQuest = true,
                        giveGold = 145,
                        giveFame = 25,
                        giveReputation = 12,
                        giveItem = ItemQuantity("ranger_hood", 1),
                        giveSkillXp = SkillId.TAILORING to 2.8,
                    ),
                )
            }
            choices += DialogueChoice("Can I use your workbench and cottage stations?", nextNodeId = "fenna_house")
            choices += DialogueChoice("What weather gear should I carry into the frontier?", nextNodeId = "fenna_weather")
            choices += DialogueChoice("Keep those stitches tight, Fenna.")

            return mapOf(
                "root" to DialogueNode(
                    id = "root",
                    speaker = "Fenna the Tanner",
                    text = "${atmos}Step in and mind the wax pots, $charName. Good hidework is half of surviving Valenford's outer roads—my loom bench is clear if you've stitching or tailoring to do.",
                    choices = choices,
                ),
                "tan_offer" to DialogueNode(
                    id = "tan_offer",
                    speaker = "Fenna the Tanner",
                    text = "Master Torin lent me three kegs of iron rivets last autumn so I could finish leather harnesses for the town scouts. If you bring me 4x Cured Hide from meadow foxes, stags, or timber wolves, I'll stitch his heavy forge-aprons right here and settle the debt for good.",
                    choices = listOf(
                        DialogueChoice(
                            label = "Accept \"Hides of the Meadow\"",
                            nextNodeId = "tan_accepted",
                            effect = DialogueEffect(questId = "tanners_craft", setQuestStage = 1),
                        ),
                        DialogueChoice("Not right now, Fenna.", nextNodeId = "root"),
                    ),
                ),
                "tan_accepted" to DialogueNode(
                    id = "tan_accepted",
                    speaker = "Fenna the Tanner",
                    text = "Bring 4x Cured Hide back whenever you've hunted or traded for them. You're welcome to use my Leather & Loom Bench anytime for +15% Workshop craft mastery!",
                    choices = listOf(DialogueChoice("I'll gather those hides.")),
                ),
                "tan_hint" to DialogueNode(
                    id = "tan_hint",
                    speaker = "Fenna the Tanner",
                    text = "Meadow hares, red foxes, and crown stags roam Westfield Meadow just west of my door, and timber wolves north of Valenford drop Cured Hide too.",
                    choices = listOf(DialogueChoice("Back.", nextNodeId = "root")),
                ),
                "tan_stage2" to DialogueNode(
                    id = "tan_stage2",
                    speaker = "Fenna the Tanner",
                    text = "Supple grain and barely a nick—magnificent hides! Give me two minutes with the waxed awl... there! Carry this Smithy Apron Bundle over to Master Torin inside Valenford Guild Smithy, then let me know he marked my ledger clear.",
                    choices = listOf(DialogueChoice("I'll take it to Master Torin.")),
                ),
                "tan_stage2_remind" to DialogueNode(
                    id = "tan_stage2_remind",
                    speaker = "Fenna the Tanner",
                    text = "Deliver the Smithy Apron Bundle to Master Torin in the NW Plaza Guild Smithy (181, 183), then return here for your stitched reward.",
                    choices = listOf(DialogueChoice("Back.", nextNodeId = "root")),
                ),
                "tan_complete" to DialogueNode(
                    id = "tan_complete",
                    speaker = "Fenna the Tanner",
                    text = "Torin actually smiled? Now that's worth framing on the wall! Take 145 gold and this finely stitched Ranger Leather Hood—my bench and trade shelf are always yours.",
                    choices = listOf(DialogueChoice("Glad to help, Fenna!")),
                ),
                "fenna_house" to DialogueNode(
                    id = "fenna_house",
                    speaker = "Fenna the Tanner",
                    text = "Use my Leather & Loom Bench for +15% workshop crafting XP, warm up stew on my Cottage Hearth, wash up or refill skins at the Spring Basin, and leaf through my Pattern Guide on the shelf anytime.",
                    choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Thanks, Fenna.")),
                ),
                "fenna_weather" to DialogueNode(
                    id = "fenna_weather",
                    speaker = "Fenna the Tanner",
                    text = "Every realm has its own temperament: Ironcrag's blizzards chew through bare stamina unless you wear a Cloak or armor, Sunlit Coast squalls slow uncloaked travelers, and Ashen Caldera's heatwaves demand Fire-Ward draughts and extra waterskins.",
                    choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Wise advice.")),
                ),
            )
        }

        "npc_barnaby" -> {
            val qBell = qMap["bell_of_silverwind"]
            val readTollBook = "book_town_toll_ledger" in ctx.readLoreBooks
            val choices = mutableListOf<DialogueChoice>()
            when (qBell?.stage ?: 0) {
                0 -> choices += DialogueChoice(
                    label = "[Quest] \"Hear tell you know legends about Silverwind Brook?\"",
                    nextNodeId = "bell_offer",
                )
                1 -> choices += DialogueChoice(
                    label = "[Quest] Where should I cast for the Drowned Bridge Bell?",
                    nextNodeId = "bell_hint",
                )
                2 -> {
                    if (readTollBook) {
                        choices += DialogueChoice(
                            label = "[Quest] \"I verified the Year 24 Mint Bridge collapse in Town Hall and brought the Bell!\"",
                            nextNodeId = "bell_complete",
                            requiresItem = ItemQuantity("silverwind_toll_bell", 1),
                            effect = DialogueEffect(
                                questId = "bell_of_silverwind",
                                setQuestStage = 99,
                                completeQuest = true,
                                takeItem = ItemQuantity("silverwind_toll_bell", 1),
                                giveGold = 185,
                                giveFame = 32,
                                giveReputation = 14,
                                giveItem = ItemQuantity("lure_fey", 3),
                                giveSkillXp = SkillId.FISHING to 3.2,
                                unlockChronicleId = "chronicle_sunken_mint",
                            ),
                        )
                    } else {
                        choices += DialogueChoice(
                            label = "[Quest] \"I hooked the bronze Bridge Bell! What next?\"",
                            nextNodeId = "bell_stage2",
                        )
                    }
                }
                3 -> choices += DialogueChoice(
                    label = "[Quest] Present the verified Silverwind Bridge Bell to Old Barnaby",
                    nextNodeId = "bell_complete",
                    requiresItem = ItemQuantity("silverwind_toll_bell", 1),
                    effect = DialogueEffect(
                        questId = "bell_of_silverwind",
                        setQuestStage = 99,
                        completeQuest = true,
                        takeItem = ItemQuantity("silverwind_toll_bell", 1),
                        giveGold = 185,
                        giveFame = 32,
                        giveReputation = 14,
                        giveItem = ItemQuantity("lure_fey", 3),
                        giveSkillXp = SkillId.FISHING to 3.2,
                        unlockChronicleId = "chronicle_sunken_mint",
                    ),
                )
            }
            if (qBell?.stage == 99) {
                choices += DialogueChoice(
                    label = "How does it feel hearing the Silverwind Bridge Bell again?",
                    nextNodeId = "barnaby_epilogue_bell",
                    effect = DialogueEffect(unlockChronicleId = "chronicle_sunken_mint"),
                )
            }
            choices += DialogueChoice("Tell me about your tackle bench and angler log.", nextNodeId = "barnaby_shack")
            choices += DialogueChoice("Any fishing tips for different weather?", nextNodeId = "barnaby_weather")
            choices += DialogueChoice("Tight lines, Barnaby.")

            return mapOf(
                "root" to DialogueNode(
                    id = "root",
                    speaker = "Old Barnaby",
                    text = "${atmos}Heh—step lightly on the floorboards, $charName! Every plank in this shack smells of brook trout and cedar tar. My tackle shop's stocked if you're wetting a line today.",
                    choices = choices,
                ),
                "bell_offer" to DialogueNode(
                    id = "bell_offer",
                    speaker = "Old Barnaby",
                    text = "Ninety-four years back, the old stone mint-bridge upstream snapped in a spring flood and sent coin coffers and the bronze Bridge-Toll Bell tumbling down Silverwind Brook! Mayor Aldric III's clerks laugh when I tell 'em. Cast along Silverwind Brook just south of my shack—if you land 3 catches there, I'll wager that bronze bell finally snags your hook!",
                    choices = listOf(
                        DialogueChoice(
                            label = "Accept \"The Drowned Bridge Bell\"",
                            nextNodeId = "bell_accepted",
                            effect = DialogueEffect(
                                questId = "bell_of_silverwind",
                                setQuestStage = 1,
                                pinWaypoint = CustomWaypoint(BiomeId.VALENFORD, 142.0, 272.0, "Silverwind Brook"),
                            ),
                        ),
                        DialogueChoice("Maybe another tide, Barnaby.", nextNodeId = "root"),
                    ),
                ),
                "bell_accepted" to DialogueNode(
                    id = "bell_accepted",
                    speaker = "Old Barnaby",
                    text = "Grab a rod and a pinch of Grub Bait from my trade counter or Tackle Chest if you need 'em! Once you haul up the bell from Silverwind Brook, check the old Tariff Roll bookshelf inside Valenford Town Hall to prove its date!",
                    choices = listOf(DialogueChoice("I'll head down to the brook.")),
                ),
                "bell_hint" to DialogueNode(
                    id = "bell_hint",
                    speaker = "Old Barnaby",
                    text = "Walk a few paces south from my shack to Silverwind Brook (around 142, 272) and cast your rod. After 3 brook catches, your line will snag the sunken Silverwind Bridge Bell!",
                    choices = listOf(DialogueChoice("Back.", nextNodeId = "root")),
                ),
                "bell_stage2" to DialogueNode(
                    id = "bell_stage2",
                    speaker = "Old Barnaby",
                    text = "By the silver scales, you actually hauled it up!! Run over to Valenford Town Hall (199, 183) and read the Silverwind Tariff & Bridge Roll bookshelf so we can match the Year 24 mint stamp, then bring the bell right back here!",
                    choices = listOf(
                        DialogueChoice(
                            label = "Pin Town Hall on my map.",
                            nextNodeId = "root",
                            effect = DialogueEffect(pinWaypoint = CustomWaypoint(BiomeId.VALENFORD, 199.0, 183.0, "Town Hall Tariff Roll")),
                        ),
                        DialogueChoice("I'll check the archives."),
                    ),
                ),
                "bell_complete" to DialogueNode(
                    id = "bell_complete",
                    speaker = "Old Barnaby",
                    text = "Year 24, stamped clear as daylight—wait till Chronicler Orin hears of this! Here's 185 gold from my savings and three Luminous Fey-Flies tied by my own fingers. May the big ones never snap your line, $charName!",
                    choices = listOf(DialogueChoice("An honor, Old Barnaby!")),
                ),
                "barnaby_shack" to DialogueNode(
                    id = "barnaby_shack",
                    speaker = "Old Barnaby",
                    text = "My Lure & Rod Bench gives +15% workshop XP when tying lures or tinkering, the iron stove smokes trout with +15% Cooking mastery, my Livewell Basin gives crisp brook water, and the Silverwind Angler's Log on the stand explains every lure tier.",
                    choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Fine little shack, Barnaby.")),
                ),
                "barnaby_weather" to DialogueNode(
                    id = "barnaby_weather",
                    speaker = "Old Barnaby",
                    text = "Silver Rain speeds bites by 22% across Valenford and Whispering Woods—and when a Coastal Squall whips up down on Sunlit Coast, rare deepwater fish and sunken treasure chests rise right to the pier!",
                    choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("I'll watch the skies!")),
                ),
                "barnaby_epilogue_bell" to DialogueNode(
                    id = "barnaby_epilogue_bell",
                    speaker = "Old Barnaby",
                    text = "Even Aldric's clerks stopped smirking once Chronicler Orin stamped that Year 24 bridge seal! Every morning now, when the river fog lifts past the shack, I swear the bronze rings clear across the bend—reminding folk that the valley never forgets honest hands.",
                    choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Long may it ring, Barnaby.")),
                ),
            )
        }

        "npc_merrick" -> {
            val activeCount = quests.count { it.stage in 1..98 }
            val completedCount = quests.count { it.stage >= 99 }
            val isNightShift = ctx.dayPhase == DayPhase.DUSK || ctx.dayPhase == DayPhase.NIGHT
            val merrickChoices = mutableListOf<DialogueChoice>()
            if (ctx.reputation < 0) {
                val fine = computeCivicRestitutionFine(ctx.reputation)
                merrickChoices += DialogueChoice(
                    label = "[Restitution] Pay ${fine}g civic fine to clear my Valenford standing (${ctx.reputation} -> 0)",
                    nextNodeId = "merrick_fine_paid",
                    effect = DialogueEffect(clearWantedFine = true, unlockRumorId = "night_watch_restitution"),
                )
            }
            merrickChoices += DialogueChoice("Where are Valenford's new workshops and tavern?", nextNodeId = "town_guide")
            merrickChoices += DialogueChoice("How do the roads look across the six realms?", nextNodeId = "road_report", effect = DialogueEffect(unlockRumorId = "frontier_highways"))
            merrickChoices += DialogueChoice("How do Watch standing and Civic Charter ranks work?", nextNodeId = "civic_standing", effect = DialogueEffect(unlockRumorId = "valenford_civic_honors"))
            merrickChoices += DialogueChoice("Any tips on staying well-provisioned?", nextNodeId = "watch_tips", effect = DialogueEffect(unlockRumorId = "survival_brook_rest"))
            merrickChoices += DialogueChoice("Stay sharp on watch, Merrick.")

            val patrolLine = if (isNightShift) {
                "My lantern stays lit all shift between the South Gate braziers and Hearthstone Terrace so night patrons walk safely. "
            } else {
                "I patrol the South Gate and Hearthstone Terrace so Bramwell's patrons and south-road caravans sleep easy. "
            }
            val repLine = when {
                ctx.reputation <= -10 -> " Fair warning, $charName—your standing sits at ${ctx.reputation}. Square your civic fine before Watch nerves wear thin."
                perks.civicTitle != null -> " Word of your standing as ${perks.civicTitle} precedes you—merchants and innkeepers alike speak fondly of you."
                else -> " You've got $activeCount active leads and $completedCount settled deeds on your name."
            }

            return mapOf(
                "root" to DialogueNode(
                    id = "root",
                    speaker = "Watchman Merrick",
                    text = "${atmos}Hail, $charName! ${patrolLine}${repLine}",
                    choices = merrickChoices,
                ),
                "merrick_fine_paid" to DialogueNode(
                    id = "merrick_fine_paid",
                    speaker = "Watchman Merrick",
                    text = "If your purse holds the silver, I'll enter your restitution into the Watch ledger right now—clearing your name back to Neutral (0) so every Valenford door opens peacefully.",
                    choices = listOf(DialogueChoice("Thank you, Watchman.", nextNodeId = "root"), DialogueChoice("Peace to the Watch.")),
                ),
                "civic_standing" to DialogueNode(
                    id = "civic_standing",
                    speaker = "Watchman Merrick",
                    text = "Settle town quests, guild bounties, and honest contracts to raise your standing: +10 makes you a Friend of the Watch (free inn stays & 5% trade discount), +40 Chartered Warden (free minstrel ballads & 12% favor), and +100 Paragon of the Accord (20% market discount town-wide)!",
                    choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Good to know!")),
                ),
                "town_guide" to DialogueNode(
                    id = "town_guide",
                    speaker = "Watchman Merrick",
                    text = "Inside the stone square stand the Guild Smithy (NW), Town Hall & Archive (NE), Sanctuary of Light (SW), and Mira's Apothecary (SE). Just outside the South Gate is Bramwell's Hearthstone Tavern (182, 214), outside the West Gate sits Fenna's Leather & Loom Cottage (166, 185), and down by Silverwind Brook stands Old Barnaby's Angler Shack (162, 260). Every one of 'em has working hearths, benches, basins, or books inside!",
                    choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Thanks for the directions!")),
                ),
                "road_report" to DialogueNode(
                    id = "road_report",
                    speaker = "Watchman Merrick",
                    text = "North Gate leads into damp Whispering Woods—watch for wolves near Hollowroot. South Gate runs down to Sunlit Coast where coastal squalls roll in fast. East Gate climbs into Ironcrag Foothills where blizzards and Chief Vane's pickets bite equally hard. Check your World Atlas to read each realm's climate before marching!",
                    choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Good intel, Merrick.")),
                ),
                "watch_tips" to DialogueNode(
                    id = "watch_tips",
                    speaker = "Watchman Merrick",
                    text = "Use the Bounty Board in the plaza whenever you want steady coin and skill XP, cook hot meals at Bramwell's Cooking Hearth for extra XP, and never pass up a freshwater basin indoors to top off your waterskins before heading out.",
                    choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Will do, Watchman.")),
                ),
            )
        }

        "npc_aurelia_festival" -> {
            val fest = SEASONAL_FESTIVALS.getValue(ctx.season)
            val festChoices = listOf(
                DialogueChoice(
                    label = "[Blessing] Claim ${fest.title} Blessing (${fest.buffLabel})",
                    nextNodeId = "fest_blessed",
                    effect = DialogueEffect(
                        grantFestivalBlessing = true,
                        unlockRumorId = "valenford_seasonal_festivals",
                    ),
                ),
                DialogueChoice("Explain this season's festival bonuses & Festival Ribbons.", nextNodeId = "fest_info"),
                DialogueChoice("Tell me about the turning of the Four Seasons.", nextNodeId = "fest_calendar"),
                DialogueChoice("Browse the Festival Stall or step back."),
            )
            return mapOf(
                "root" to DialogueNode(
                    id = "root",
                    speaker = "Steward Aurelia",
                    text = "${atmos}Welcome to the ${fest.title}, $charName! ${fest.subtitle}",
                    choices = festChoices,
                ),
                "fest_blessed" to DialogueNode(
                    id = "fest_blessed",
                    speaker = "Steward Aurelia",
                    text = "May ${fest.buffLabel} light every mile ahead! (${fest.buffSummary}). Check my stall beside the Pavilion to trade Festival Ribbons or Gold for seasonal keepsakes and treats!",
                    choices = listOf(DialogueChoice("Blessings upon Valenford!", nextNodeId = "root"), DialogueChoice("Thank you, Steward!")),
                ),
                "fest_info" to DialogueNode(
                    id = "fest_info",
                    speaker = "Steward Aurelia",
                    text = "Attending each season's Pavilion for the first time awards +2 Festival Ribbons, +12 Civic Reputation, +16 Fame, and a complimentary seasonal dish! My stall trades all four seasons' specialties as well as rare keepsakes.",
                    choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Happy festivities!")),
                ),
                "fest_calendar" to DialogueNode(
                    id = "fest_calendar",
                    speaker = "Steward Aurelia",
                    text = "Each season turns every seven days across the valley: Spring Blossom Fair (gather & tame luck), Summer Sunfire Tourney (damage, crit & fire ward), Autumn Lantern Harvest (skill XP & loot fortune), and Winter Frosthearth Feast (vitality, armor & frost ward).",
                    choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("May every season shine!")),
                ),
            )
        }

        "npc_gareth_arena" -> {
            val rankTitle = getArenaRankTitle(ctx.arenaBestWaveTier)
            val rankNote = if (rankTitle != null) "Proud to welcome our reigning $rankTitle back to the sand! " else ""
            val arenaChoices = listOf(
                DialogueChoice(
                    label = "[Enter Ring] ${ArenaTier.INITIATE.label} (${ArenaTier.INITIATE.waves} Waves · ${ArenaTier.INITIATE.entryGold}g · +${ArenaTier.INITIATE.rewardTokens} Marks)",
                    effect = DialogueEffect(
                        startArenaTier = ArenaTier.INITIATE,
                        unlockRumorId = "valenford_proving_grounds",
                    ),
                ),
                DialogueChoice(
                    label = "[Enter Ring] ${ArenaTier.GLADIATOR.label} (${ArenaTier.GLADIATOR.waves} Waves · ${ArenaTier.GLADIATOR.entryGold}g · +${ArenaTier.GLADIATOR.rewardTokens} Marks)",
                    effect = DialogueEffect(
                        startArenaTier = ArenaTier.GLADIATOR,
                        unlockRumorId = "valenford_proving_grounds",
                    ),
                ),
                DialogueChoice(
                    label = "[Enter Ring] ${ArenaTier.CHAMPION.label} (${ArenaTier.CHAMPION.waves} Waves · ${ArenaTier.CHAMPION.entryGold}g · +${ArenaTier.CHAMPION.rewardTokens} Marks)",
                    effect = DialogueEffect(
                        startArenaTier = ArenaTier.CHAMPION,
                        unlockRumorId = "valenford_proving_grounds",
                    ),
                ),
                DialogueChoice("How do the Proving Grounds rules and safe evacuation work?", nextNodeId = "arena_rules"),
                DialogueChoice("Tell me the legend of Kael-Vorn.", nextNodeId = "gareth_kael_vorn"),
                DialogueChoice("Not right now, Gareth."),
            )
            return mapOf(
                "root" to DialogueNode(
                    id = "root",
                    speaker = "Arena Master Gareth",
                    text = "${atmos}${rankNote}Step up to the East Gate sand, $charName! Three multi-wave brackets test grit and steel alike—pick your bracket when your blade is oiled.",
                    choices = arenaChoices,
                ),
                "arena_rules" to DialogueNode(
                    id = "arena_rules",
                    speaker = "Arena Master Gareth",
                    text = "Each wave spawns inside the sand ring with brief breathers between bouts. Our ringside Sanctuary Healers pull you out at 40% HP if a wave drops you—so you never drop items or coin on defeat! Winning awards Gold, Fame, Arena Marks, and rare Champion relics.",
                    choices = listOf(DialogueChoice("Back to brackets.", nextNodeId = "root"), DialogueChoice("Fair steel, Gareth.")),
                ),
                "gareth_kael_vorn" to DialogueNode(
                    id = "gareth_kael_vorn",
                    speaker = "Arena Master Gareth",
                    text = "Back when I ran Ironcrag caravan steel—before a stone golem clipped two fingers off my left hand—Kael-Vorn cleared the proving ring without taking a single healing draught. Folks swear he chipped his iron gauntlet on the champion pillar before marching north into the mists. Think you've got steel to match his record?",
                    choices = listOf(DialogueChoice("Back to brackets.", nextNodeId = "root"), DialogueChoice("We'll see on the sand, Gareth.")),
                ),
            )
        }

        "npc_vex_fence" -> {
            return mapOf(
                "root" to DialogueNode(
                    id = "root",
                    speaker = "Vex \"Silkhand\" Locke",
                    text = "${atmos}Keep your voice low, $charName. Honest merchants won't touch hot goods marked STOLEN—but the Silkhand Network buys every lifted pouch, scrubs ownership marks clean, and keeps bribed Watch clerks looking the other way.",
                    choices = listOf(
                        DialogueChoice("How do stolen goods, laundering & Watch bribes work?", nextNodeId = "vex_rules"),
                        DialogueChoice("Any pointers for training Subterfuge & Ambush strikes?", nextNodeId = "vex_tips"),
                        DialogueChoice("Who runs your coastal end down at Sunlit Coast?", nextNodeId = "vex_silkhand"),
                        DialogueChoice("I'll keep to the shadows."),
                    ),
                ),
                "vex_rules" to DialogueNode(
                    id = "vex_rules",
                    speaker = "Vex \"Silkhand\" Locke",
                    text = "Open my Shadow Market tab to sell STOLEN goods outright, or pay a small laundering fee to wipe the stolen mark clean so you can keep or resell them anywhere. If Watchman Merrick has a bounty on your head, use my Bribe Watch Ledger button—cheaper than paying the Watch, and you keep every stolen treasure in your pack.",
                    choices = listOf(DialogueChoice("Back.", nextNodeId = "root"), DialogueChoice("Good to know, Vex.")),
                ),
                "vex_tips" to DialogueNode(
                    id = "vex_tips",
                    speaker = "Vex \"Silkhand\" Locke",
                    text = "Toggle Sneak before approaching a mark—dusk, night, and light shadow-cloth keep your Stealth Eye closed while heavy plate clanks loud. Strike from stealth for a guaranteed Ambush Crit, lift rich targets via the Cutpurse timing sweep, and always keep Shadow Smoke Pellets on hand to vanish mid-fight!",
                    choices = listOf(DialogueChoice("Back.", nextNodeId = "root"), DialogueChoice("See you in the dark.")),
                ),
                "vex_silkhand" to DialogueNode(
                    id = "vex_silkhand",
                    speaker = "Vex \"Silkhand\" Locke",
                    text = "Quartermaster Mirek handles our salt-stained cargo inside Smuggler's Cove west of Sunlit Harbor. Used to keep harbor books until a Council audit ruined him—now he and I pass forged tariff stamps straight past Mayor Aldric III's nose.",
                    choices = listOf(DialogueChoice("Back.", nextNodeId = "root"), DialogueChoice("Handy network to know.")),
                ),
            )
        }

        "npc_mirek_fence" -> {
            val qSmug = qMap["smugglers_beacon"]
            val redPact = qSmug?.stage == 99 && qSmug.branch == "corin_deal"
            val mirekChoices = buildList {
                if (redPact) {
                    add(DialogueChoice("How is the Cove holding up since the cipher stayed quiet?", nextNodeId = "mirek_epilogue_pact"))
                }
                add(DialogueChoice("What makes a Forged Watch Writ worth carrying?", nextNodeId = "mirek_writ"))
                add(DialogueChoice("How does Subterfuge mastery improve my cut?", nextNodeId = "mirek_mastery"))
                add(DialogueChoice("What salvage comes off Commodore Barret's reef?", nextNodeId = "mirek_barret", effect = DialogueEffect(unlockChronicleId = "chronicle_sunken_storm_log")))
                add(DialogueChoice("Fair tides, Mirek."))
            }
            return mapOf(
                "root" to DialogueNode(
                    id = "root",
                    speaker = "Quartermaster Mirek",
                    text = "Salt air hides a multitude of sins, $charName. Out here in Smuggler's Cove, no Valenford Watchman checks our manifests—bring me your hot cargo, buy fresh Smoke Pellets or Forged Writs, or let me square your Watch bounty off the books.",
                    choices = mirekChoices,
                ),
                "mirek_epilogue_pact" to DialogueNode(
                    id = "mirek_epilogue_pact",
                    speaker = "Quartermaster Mirek",
                    text = "Smooth seas and shuttered scarlet lanterns! Keeping that cipher out of Mirella's hands saved the Silkhand route for another season—and Corin's quiet bid keeps every Cove deckhand paid.",
                    choices = listOf(DialogueChoice("Back.", nextNodeId = "root"), DialogueChoice("Quiet tides make rich pockets.")),
                ),
                "mirek_writ" to DialogueNode(
                    id = "mirek_writ",
                    speaker = "Quartermaster Mirek",
                    text = "Wave a Forged Watch Writ straight into a Guard's lantern when they try to collar you—or use it from your Pack—and it erases up to 250g of bounty heat on the spot without handing over a single stolen trinket!",
                    choices = listOf(DialogueChoice("Back.", nextNodeId = "root"), DialogueChoice("Smart insurance.")),
                ),
                "mirek_mastery" to DialogueNode(
                    id = "mirek_mastery",
                    speaker = "Quartermaster Mirek",
                    text = "Every level of Subterfuge sharpens Ambush crits, slows down the Cutpurse timing needle, and improves the price I pay for hot goods. Reach Master (Lv 90) and I'll halve my laundering fee and shave down Watch clerk bribes too!",
                    choices = listOf(DialogueChoice("Back.", nextNodeId = "root"), DialogueChoice("I'll earn that cut.")),
                ),
                "mirek_barret" to DialogueNode(
                    id = "mirek_barret",
                    speaker = "Quartermaster Mirek",
                    text = "Commodore Barret sailed the Gilded Gale straight past Tidewatch's scarlet warning lamps in the Great Squall. His crates still wash out of the reef at low neap—brass fittings, spiced brine, and stamped coin older than Aldric's grandfather.",
                    choices = listOf(DialogueChoice("Back.", nextNodeId = "root"), DialogueChoice("A lucrative wreck.")),
                ),
            )
        }

        "npc_pip_clerk" -> {
            return mapOf(
                "root" to DialogueNode(
                    id = "root",
                    speaker = "Archivist Pip",
                    text = "${atmos}Oh—please mind the wet ink, $charName! Mayor Aldric III wants three copies of the tariff roll by noon, Chronicler Orin wants the Year 24 bridge receipt, and I still can't balance the unpaid eastern escort ledger!",
                    choices = listOf(
                        DialogueChoice("Tell me about the Council money troubles and eastern escorts.", nextNodeId = "pip_escorts", effect = DialogueEffect(unlockRumorId = "ironcrag_vane_pact")),
                        DialogueChoice("How do Homestead Land Deeds work?", nextNodeId = "pip_homestead", effect = DialogueEffect(unlockRumorId = "valenford_camp_homestead")),
                        DialogueChoice("Any old records hidden on these Town Hall shelves?", nextNodeId = "pip_archives", effect = DialogueEffect(unlockChronicleId = "chronicle_accord")),
                        DialogueChoice("Steady quill, Pip."),
                    ),
                ),
                "pip_escorts" to DialogueNode(
                    id = "pip_escorts",
                    speaker = "Archivist Pip",
                    text = "Please don't tell the Mayor I slipped this! Half the Ironcrag wagon escorts went unpaid two winters running—back when Chief Vane was still a Watch quartermaster under Warden Hal. That's why everyone east of the bridge mutters about tariffs.",
                    choices = listOf(DialogueChoice("Back.", nextNodeId = "root"), DialogueChoice("I'll keep your secret, Pip.")),
                ),
                "pip_homestead" to DialogueNode(
                    id = "pip_homestead",
                    speaker = "Archivist Pip",
                    text = "Oh, I stamp those! A Homestead Land Deed claims any 9×9 plot outside formal settlement zones—either purchased from Mayor Aldric III's Town Hall treasury (100,000g+) or Field-Crafted once your Tinkering reaches 25+!",
                    choices = listOf(DialogueChoice("Back.", nextNodeId = "root"), DialogueChoice("Good to know, Pip.")),
                ),
                "pip_archives" to DialogueNode(
                    id = "pip_archives",
                    speaker = "Archivist Pip",
                    text = "Chronicler Orin guards Bursar Aldric I's Year 24 Silverwind Tariff Roll right beside the Charter Lectern—and the sealed Year 104 Council minutes from the night Malakor turned. Just wipe your boots before leaning near the dry parchment!",
                    choices = listOf(DialogueChoice("Back.", nextNodeId = "root"), DialogueChoice("I'll handle them carefully.")),
                ),
            )
        }
    }
    return null
}

/**
 * Composes dynamic Valenford atmosphere and injects all 9 Main Saga Acts + 13 Side Quest branches
 * onto existing NPC dialogue trees cleanly without breaking original quests or trade hooks.
 */
fun resolveExpandedDialogueTree(
    npcId: String,
    baseTreeProvider: () -> Map<String, DialogueNode>,
    quests: List<QuestProgress>,
    skills: Map<SkillId, Double>,
    ctx: DialogueContext,
): Map<String, DialogueNode> {
    buildNewValenfordNpcTree(npcId, quests, ctx)?.let { return it }
    buildFrontierNpcDialogueTree(npcId, quests, ctx)?.let { return it }
    buildMinorSiteNpcDialogueTree(npcId, quests, ctx)?.let { return it }
    buildLivingWorldDialogueTree(npcId, quests, ctx)?.let { return it }

    val base = baseTreeProvider().toMutableMap()
    val root = base["root"] ?: return base
    val qMap = quests.associateBy { it.id }
    val saga = qMap["main_accord_saga"]
    val sagaStage = saga?.stage ?: 0
    val extraChoices = mutableListOf<DialogueChoice>()
    val extraNodes = mutableMapOf<String, DialogueNode>()

    val valenfordIds = setOf(
        "npc_torin", "npc_aldric", "npc_orin_archivist", "npc_mira",
        "npc_healer_town", "npc_lyra", "npc_crier",
        "npc_aurelia_festival", "npc_gareth_arena",
    )

    // Helper for adding Main Saga & Side Quest nodes per NPC
    when (npcId) {
        "npc_orin_archivist" -> {
            val readCharter = "book_accord_charter" in ctx.readLoreBooks
            when (sagaStage) {
                0 -> {
                    extraChoices += DialogueChoice(
                        label = "[Main Saga] \"Tell me about the fractured First Accord—can it be reforged?\"",
                        nextNodeId = "saga_act1_offer",
                    )
                    extraNodes["saga_act1_offer"] = DialogueNode(
                        id = "saga_act1_offer",
                        speaker = "Chronicler Orin",
                        text = "At last someone asks the question the whole council fears! One hundred eighteen years ago, three Accord Seals—Sylvan, Tidecaller, and Highland—bound Valenford's six realms against shadow. All three vanished around Malakor's fall. Step over to the Charter Lectern right here in Town Hall and read the Charter of the First Accord, then return to me!",
                        choices = listOf(
                            DialogueChoice(
                                label = "Begin Main Saga: \"The Reforged Accord\"",
                                nextNodeId = "saga_act1_started",
                                effect = DialogueEffect(
                                    questId = "main_accord_saga",
                                    setQuestStage = 1,
                                    unlockChronicleId = "chronicle_accord",
                                    unlockRumorId = "old_forge_accord",
                                ),
                            ),
                            DialogueChoice("Not yet, Orin.", nextNodeId = "root"),
                        ),
                    )
                    extraNodes["saga_act1_started"] = DialogueNode(
                        id = "saga_act1_started",
                        speaker = "Chronicler Orin",
                        text = "Examine the Charter of the First Accord on the central lectern in this hall. Together we will trace every seal across all six realms!",
                        choices = listOf(DialogueChoice("I'll read the Charter right away.")),
                    )
                }
                1 -> {
                    if (readCharter) {
                        extraChoices += DialogueChoice(
                            label = "[Main Saga · Act I] \"I studied the First Accord Charter. Where do we begin?\"",
                            nextNodeId = "saga_act2_start",
                            effect = DialogueEffect(
                                questId = "main_accord_saga",
                                setQuestStage = 2,
                                giveFame = 20,
                                giveSkillXp = SkillId.CARTOGRAPHY to 2.0,
                                pinWaypoint = CustomWaypoint(BiomeId.WOODS, 190.0, 52.0, "Act II: Whispering Woods Shrine"),
                            ),
                        )
                        extraNodes["saga_act2_start"] = DialogueNode(
                            id = "saga_act2_start",
                            speaker = "Chronicler Orin",
                            text = "Then you saw Clause II! First comes the Sylvan Accord Seal, lost north in Whispering Woods. Brave Hollowroot Warren (96, 128) or settle the Ancient Grove Shrine (190, 52) to recover it—Captain Lyra at the North Gate can brief you on the blight.",
                            choices = listOf(DialogueChoice("North into Whispering Woods, then.")),
                        )
                    } else {
                        extraChoices += DialogueChoice(
                            label = "[Main Saga · Act I] Where is the Charter of the First Accord?",
                            nextNodeId = "saga_act1_hint",
                        )
                        extraNodes["saga_act1_hint"] = DialogueNode(
                            id = "saga_act1_hint",
                            speaker = "Chronicler Orin",
                            text = "Walk right up to the wooden Charter Lectern in the middle of Valenford Town Hall and tap Interact to read the Charter of the First Accord, then speak with me again!",
                            choices = listOf(DialogueChoice("I'll read it now.")),
                        )
                    }
                }
                2 -> {
                    extraChoices += DialogueChoice(
                        label = "[Main Saga · Act II] Present the Sylvan Accord Seal to Orin",
                        nextNodeId = "saga_act3_start",
                        requiresItem = ItemQuantity("sylvan_accord_seal", 1),
                        effect = DialogueEffect(
                            questId = "main_accord_saga",
                            setQuestStage = 3,
                            giveGold = 180,
                            giveFame = 40,
                            pinWaypoint = CustomWaypoint(BiomeId.COAST, 64.0, 212.0, "Act III: Sunken Sea-Cavern"),
                        ),
                    )
                    extraNodes["saga_act3_start"] = DialogueNode(
                        id = "saga_act3_start",
                        speaker = "Chronicler Orin",
                        text = "Emerald yew still humming with elder sap—the Sylvan Seal is real! Next lies the Tidecaller Navigation Seal down on Sunlit Coast. Seek Mariner Corin or Tide-Watch Mirella and raid Sunken Sea-Cavern (64, 212) or Smuggler's Cove (48, 252) to reclaim it!",
                        choices = listOf(DialogueChoice("South to Sunlit Coast!")),
                    )
                }
                3 -> {
                    extraChoices += DialogueChoice(
                        label = "[Main Saga · Act III] Show the Tidecaller Navigation Seal to Orin",
                        nextNodeId = "saga_act4_start",
                        requiresItem = ItemQuantity("tidecaller_nav_seal", 1),
                        effect = DialogueEffect(
                            questId = "main_accord_saga",
                            setQuestStage = 4,
                            giveGold = 220,
                            giveFame = 50,
                            pinWaypoint = CustomWaypoint(BiomeId.IRONCRAG, 168.0, 46.0, "Act IV: Ironcrag Ridge / Vane"),
                        ),
                    )
                    extraNodes["saga_act4_start"] = DialogueNode(
                        id = "saga_act4_start",
                        speaker = "Chronicler Orin",
                        text = "Two of the three Accord Seals reclaimed! The third—the Highland Stone-Heart—lies east in Ironcrag Foothills. Best Grimjaw the Mithril-Breaker on the northern basalt ridge (168, 46), or strike a highland pact with Chief Vane at the Stockade (285, 136) to pry it loose.",
                        choices = listOf(DialogueChoice("East into Ironcrag Foothills!")),
                    )
                }
                4 -> {
                    extraChoices += DialogueChoice(
                        label = "[Main Saga · Act IV] Show the Highland Stone-Heart to Orin",
                        nextNodeId = "saga_act5_start",
                        requiresItem = ItemQuantity("highland_stone_heart", 1),
                        effect = DialogueEffect(
                            questId = "main_accord_saga",
                            setQuestStage = 5,
                            giveGold = 280,
                            giveFame = 60,
                            pinWaypoint = CustomWaypoint(BiomeId.CALDERA, 190.0, 182.0, "Act V: Borin's Caldera Forge"),
                        ),
                    )
                    extraNodes["saga_act5_start"] = DialogueNode(
                        id = "saga_act5_start",
                        speaker = "Chronicler Orin",
                        text = "All three Accord Seals reunited! Yet no valley hearth burns hot enough to fuse them. Ascend into Ashen Caldera, gather 2x Mithril Ingots & 2x Obsidian Shards (or fell Ignis the Cinder-Tyrant), and bring the three seals to Master Torin's old mentor—Hermit Smith Borin (190, 182)—to forge the Reforged Anvil Core!",
                        choices = listOf(DialogueChoice("To Ashen Caldera and Borin's Forge!")),
                    )
                }
            }

            // Side Quest: Echoes of the Six Waystones
            val qStones = qMap["chronicle_of_stones"]
            when (qStones?.stage ?: 0) {
                0 -> {
                    extraChoices += DialogueChoice("[Side Quest] \"Need help surveying Waystones & town archives?\"", nextNodeId = "stones_offer")
                    extraNodes["stones_offer"] = DialogueNode(
                        id = "stones_offer",
                        speaker = "Chronicler Orin",
                        text = "Desperately! Attune at least 4 glowing Waystones across the six realms and study 3 Lore Bookshelves or Lecterns anywhere across the realms, then bring me your field surveys.",
                        choices = listOf(
                            DialogueChoice("Accept \"Echoes of the Six Waystones\"", nextNodeId = "root", effect = DialogueEffect(questId = "chronicle_of_stones", setQuestStage = 1)),
                            DialogueChoice("Later, Orin.", nextNodeId = "root"),
                        ),
                    )
                }
                1 -> {
                    val wsDone = ctx.attunedWaystones.size
                    val booksDone = ctx.readLoreBooks.size
                    if (wsDone >= 4 && booksDone >= 3) {
                        extraChoices += DialogueChoice(
                            label = "[Side Quest] Turn in Waystone & Archive Surveys ($wsDone Waystones, $booksDone Books)",
                            nextNodeId = "stones_done",
                            effect = DialogueEffect(
                                questId = "chronicle_of_stones",
                                setQuestStage = 99,
                                completeQuest = true,
                                giveGold = 240,
                                giveFame = 45,
                                giveItem = ItemQuantity("waystone_charge", 4),
                                giveSkillXp = SkillId.CARTOGRAPHY to 4.0,
                            ),
                        )
                        extraNodes["stones_done"] = DialogueNode(
                            id = "stones_done",
                            speaker = "Chronicler Orin",
                            text = "Four Waystones attuned and three realm volumes catalogued! Take 240 gold and four Waystone Aether-Charges—may your leaps across the valley always land true.",
                            choices = listOf(DialogueChoice("Happy to chart the realm.")),
                        )
                    } else {
                        extraChoices += DialogueChoice(
                            label = "[Side Quest] Survey Progress: $wsDone/4 Waystones · $booksDone/3 Books",
                            nextNodeId = "stones_prog",
                        )
                        extraNodes["stones_prog"] = DialogueNode(
                            id = "stones_prog",
                            speaker = "Chronicler Orin",
                            text = "You've attuned $wsDone of 4 Waystones and read $booksDone of 3 Lore Bookshelves or Lecterns. Check Town Hall, the Smithy, Sanctuary, Apothecary, Tavern, Fenna's Cottage, Barnaby's Shack, or any frontier outpost!",
                            choices = listOf(DialogueChoice("Back.", nextNodeId = "root")),
                        )
                    }
                }
            }

            // Side Quest: Vaults Beyond the Map (Secret Sanctums)
            val qSanctums = qMap["sanctums_of_the_six"]
            when (qSanctums?.stage ?: 0) {
                0 -> {
                    extraChoices += DialogueChoice("[Side Quest] \"Tell me about the hidden Secret Sanctums.\"", nextNodeId = "sanctums_offer")
                    extraNodes["sanctums_offer"] = DialogueNode(
                        id = "sanctums_offer",
                        speaker = "Chronicler Orin",
                        text = "Ancient Accord architects tucked Secret Sanctums behind crumbling cliffs and overgrowth across the frontier. Raise your Cartography to sharpen Secret Sense, uncover at least 2 hidden Secret Sanctums, and return to record them in my atlas!",
                        choices = listOf(
                            DialogueChoice("Accept \"Vaults Beyond the Map\"", nextNodeId = "root", effect = DialogueEffect(questId = "sanctums_of_the_six", setQuestStage = 1)),
                            DialogueChoice("Perhaps later.", nextNodeId = "root"),
                        ),
                    )
                }
                1 -> {
                    val found = ctx.discoveredStructures.count { it.contains("secret") }
                    if (found >= 2) {
                        extraChoices += DialogueChoice(
                            label = "[Side Quest] Report $found Secret Sanctums discovered!",
                            nextNodeId = "sanctums_done",
                            effect = DialogueEffect(
                                questId = "sanctums_of_the_six",
                                setQuestStage = 99,
                                completeQuest = true,
                                giveGold = 360,
                                giveFame = 75,
                                giveItem = ItemQuantity("treasure_map", 3),
                                giveSkillXp = SkillId.CARTOGRAPHY to 5.0,
                            ),
                        )
                        extraNodes["sanctums_done"] = DialogueNode(
                            id = "sanctums_done",
                            speaker = "Chronicler Orin",
                            text = "Extraordinary! You found $found forgotten Secret Sanctums! Take 360 gold and three sealed Treasure Maps from the council's private vault—no cartographer in Valenford rivals your eye.",
                            choices = listOf(DialogueChoice("The realm holds fewer secrets now.")),
                        )
                    } else {
                        extraChoices += DialogueChoice("[Side Quest] Secret Sanctums charted: $found / 2", nextNodeId = "sanctums_prog")
                        extraNodes["sanctums_prog"] = DialogueNode(
                            id = "sanctums_prog",
                            speaker = "Chronicler Orin",
                            text = "You've uncovered $found of 2 Secret Sanctums. Rumors speak of the Sylvan Starlight Alcove in NW Whispering Woods (62, 46) and Tidecaller's Hidden Grotto along the SE cliffs of Sunlit Coast (336, 224).",
                            choices = listOf(DialogueChoice("Back.", nextNodeId = "root")),
                        )
                    }
                }
            }
            if (sagaStage >= 99) {
                extraChoices += DialogueChoice(
                    label = "How will the chronicles remember Magister Caldris now?",
                    nextNodeId = "orin_epilogue_caldris",
                    effect = DialogueEffect(unlockChronicleId = "chronicle_malakor"),
                )
                extraNodes["orin_epilogue_caldris"] = DialogueNode(
                    id = "orin_epilogue_caldris",
                    speaker = "Chronicler Orin",
                    text = "At last the ink tells the whole truth! I've shelved Magister Caldris's uncrowned treatise beside the Reforged Accord—no longer buried as heresy, so no future Council repeats the pride of Mayor Aldric II or the fall of Malakor.",
                    choices = listOf(DialogueChoice("Back.", nextNodeId = "root"), DialogueChoice("History well kept, Orin.")),
                )
            }
        }

        "npc_torin" -> {
            // Fenna's apron delivery
            val qTan = qMap["tanners_craft"]
            if (qTan?.stage == 2) {
                extraChoices += DialogueChoice(
                    label = "[Side Quest] Deliver Fenna's Smithy Apron Bundle",
                    nextNodeId = "torin_fenna_aprons",
                    requiresItem = ItemQuantity("fenna_leather_bundle", 1),
                    effect = DialogueEffect(
                        questId = "tanners_craft",
                        setQuestStage = 3,
                        takeItem = ItemQuantity("fenna_leather_bundle", 1),
                        giveReputation = 8,
                        giveSkillXp = SkillId.BLACKSMITHING to 1.5,
                    ),
                )
                extraNodes["torin_fenna_aprons"] = DialogueNode(
                    id = "torin_fenna_aprons",
                    speaker = "Master Torin",
                    text = "Hah! Heavy-oiled hide and double-stitched seams—Fenna always keeps her word. Tell her the iron-rivet tally is paid in full, with my respects!",
                    choices = listOf(DialogueChoice("I'll bring Fenna the good news.")),
                )
            }
            // Main Saga Act VI (Guild Compact) & Act IX (Shatter Pale Crown)
            if (sagaStage == 6) {
                extraChoices += DialogueChoice(
                    label = "[Main Saga · Act VI] Pledge the Reforged Accord to the Guild Compact (Torin & Aldric)",
                    nextNodeId = "saga_act6_guild",
                    requiresItem = ItemQuantity("reforged_anvil_core", 1),
                    effect = DialogueEffect(
                        questId = "main_accord_saga",
                        setQuestStage = 7,
                        branchChoice = "guild_compact",
                        giveGold = 320,
                        giveFame = 65,
                        giveReputation = 20,
                        marketShift = mapOf("iron_ingot" to 0.80, "steel_ingot" to 0.80, "mithril_ingot" to 0.85),
                        pinWaypoint = CustomWaypoint(BiomeId.RUINS, 92.0, 282.0, "Act VII: Scholar Veyra (Ruins)"),
                    ),
                )
                extraNodes["saga_act6_guild"] = DialogueNode(
                    id = "saga_act6_guild",
                    speaker = "Master Torin",
                    text = "Borin's touch on mithril and obsidian—my eyes haven't seen work like this in forty years! With the Guild Compact sworn over the First Anvil, every smithy price in Valenford drops for you. Now march southeast into the Haunted Ruins, consult Scholar Veyra in the Sealed Scriptorium (92, 282), and break Lord Marshal Vaelor's bone-wards!",
                    choices = listOf(DialogueChoice("For Valenford and the First Anvil!")),
                )
            }
            if (sagaStage == 9) {
                extraChoices += DialogueChoice(
                    label = "[Main Saga · Act IX Finale] Shatter the Pale Crown upon the First Anvil!",
                    nextNodeId = "saga_ending_shatter",
                    requiresItem = ItemQuantity("shattered_pale_crown", 1),
                    effect = DialogueEffect(
                        questId = "main_accord_saga",
                        setQuestStage = 99,
                        completeQuest = true,
                        branchChoice = "shatter_crown",
                        takeItem = ItemQuantity("shattered_pale_crown", 1),
                        giveGold = 800,
                        giveFame = 250,
                        giveReputation = 50,
                        giveItem = ItemQuantity("accord_sovereign_signet", 1),
                        giveSkillXp = SkillId.BLACKSMITHING to 6.0,
                        unlockChronicleId = "chronicle_accord_reforged",
                    ),
                )
                extraNodes["saga_ending_shatter"] = DialogueNode(
                    id = "saga_ending_shatter",
                    speaker = "Master Torin",
                    text = "With one thunderous strike of the Guild Hammer against the First Anvil, the Pale Crown bursts into harmless golden cinders! Warmth surges back across Valenford's hearths. Take 800 gold and the legendary Signet of the Reforged Accord—your name will outlive stone itself!",
                    choices = listOf(DialogueChoice("The valley is free at last.")),
                )
            }
            if (sagaStage >= 99 && saga?.branch == "shatter_crown") {
                extraChoices += DialogueChoice(
                    label = "How does Dunstan's anvil feel after shattering the Pale Crown?",
                    nextNodeId = "torin_epilogue_shatter",
                    effect = DialogueEffect(unlockChronicleId = "chronicle_accord"),
                )
                extraNodes["torin_epilogue_shatter"] = DialogueNode(
                    id = "torin_epilogue_shatter",
                    speaker = "Master Torin",
                    text = "Cleanest ring I've heard since I apprenticed under Borin! Not a crack in great-grandfather Dunstan's horn-plate, and the quenching trough hasn't smelled of frost-rot once since those golden cinders died. Valenford's steel belongs to the living again.",
                    choices = listOf(DialogueChoice("Back.", nextNodeId = "root"), DialogueChoice("Well struck, Master Torin.")),
                )
            }
            extraChoices += DialogueChoice("Can I use your workbench and manual inside the Smithy?", nextNodeId = "torin_house")
            extraNodes["torin_house"] = DialogueNode(
                id = "torin_house",
                speaker = "Master Torin",
                text = "Aye! The Guild Master Anvil is hot for heavy forging, my Armor & Rivet Workbench gives +15% workshop XP, the Quench Trough keeps your waterskin cool, and Borin's old Ember-Steel Manual sits on the shelf if you care to read it.",
                choices = listOf(DialogueChoice("Back.", nextNodeId = "root")),
            )
        }

        "npc_aldric" -> {
            if (sagaStage == 6) {
                extraChoices += DialogueChoice(
                    label = "[Main Saga · Act VI] Swear the Reforged Accord to the Guild Compact (Council & Armory)",
                    nextNodeId = "saga_act6_aldric",
                    requiresItem = ItemQuantity("reforged_anvil_core", 1),
                    effect = DialogueEffect(
                        questId = "main_accord_saga",
                        setQuestStage = 7,
                        branchChoice = "guild_compact",
                        giveGold = 350,
                        giveFame = 65,
                        giveReputation = 20,
                        marketShift = mapOf("healing_potion" to 0.85, "iron_ingot" to 0.82),
                        pinWaypoint = CustomWaypoint(BiomeId.RUINS, 92.0, 282.0, "Act VII: Scholar Veyra (Ruins)"),
                    ),
                )
                extraNodes["saga_act6_aldric"] = DialogueNode(
                    id = "saga_act6_aldric",
                    speaker = "Mayor Aldric III",
                    text = "The Reforged Anvil Core... you truly united the valley's three seals! The Council pledges full Guild Compact backing—350 gold from the emergency treasury and lasting trade favor. Seek Scholar Veyra in the Haunted Ruins Scriptorium (92, 282) and shatter Malakor's outer wards!",
                    choices = listOf(DialogueChoice("Onward to the Haunted Ruins.")),
                )
            }
        }

        "npc_mira" -> {
            val qReag = qMap["apprentice_reagents"]
            when (qReag?.stage ?: 0) {
                0 -> {
                    extraChoices += DialogueChoice("[Side Quest] \"Your herbarium mentions tainted water east of town?\"", nextNodeId = "mira_q_offer")
                    extraNodes["mira_q_offer"] = DialogueNode(
                        id = "mira_q_offer",
                        speaker = "Alchemist Mira",
                        text = "Sharp eyes! Bitter residue has been seeping into Valenford's eastern spring. Read my Compendium on the shelf, gather 3x Moonleaf (Arcane Herb), and brew or bring 2x Healing Potions using my Distillation Table (+15% Alchemy mastery) so I can neutralize the wellspring!",
                        choices = listOf(
                            DialogueChoice("Accept \"Moonleaf & Mortar\"", nextNodeId = "root", effect = DialogueEffect(questId = "apprentice_reagents", setQuestStage = 1)),
                            DialogueChoice("Another time, Mira.", nextNodeId = "root"),
                        ),
                    )
                }
                1, 2 -> {
                    extraChoices += DialogueChoice(
                        label = "[Side Quest] Deliver 3x Moonleaf & 2x Healing Potions to Mira",
                        nextNodeId = "mira_q_done",
                        requiresItem = ItemQuantity("arcane_herb", 3),
                        effect = DialogueEffect(
                            questId = "apprentice_reagents",
                            setQuestStage = 99,
                            completeQuest = true,
                            takeItem = ItemQuantity("arcane_herb", 3),
                            giveGold = 155,
                            giveFame = 28,
                            giveItem = ItemQuantity("elixir_fire_ward", 2),
                            giveSkillXp = SkillId.ALCHEMY to 3.0,
                        ),
                    )
                    extraNodes["mira_q_done"] = DialogueNode(
                        id = "mira_q_done",
                        speaker = "Alchemist Mira",
                        text = "Pure, luminous Moonleaf—and cleanly distilled! I'll flush the eastern spring before dusk. Take 155 gold and two Fire-Ward Draughts for when you brave Ashen Caldera's heatwaves!",
                        choices = listOf(DialogueChoice("Glad to keep the water clean, Mira.")),
                    )
                }
            }

            if (sagaStage == 6) {
                extraChoices += DialogueChoice(
                    label = "[Main Saga · Act VI] Pledge the Reforged Accord to the Arcane Covenant (Mira & Veyra)",
                    nextNodeId = "saga_act6_arcane",
                    requiresItem = ItemQuantity("reforged_anvil_core", 1),
                    effect = DialogueEffect(
                        questId = "main_accord_saga",
                        setQuestStage = 7,
                        branchChoice = "arcane_covenant",
                        giveGold = 300,
                        giveFame = 65,
                        giveItem = ItemQuantity("mana_potion", 4),
                        marketShift = mapOf("mana_potion" to 0.72, "arcane_herb" to 0.75, "elixir_fire_ward" to 0.78),
                        pinWaypoint = CustomWaypoint(BiomeId.RUINS, 92.0, 282.0, "Act VII: Scholar Veyra (Ruins)"),
                    ),
                )
                extraNodes["saga_act6_arcane"] = DialogueNode(
                    id = "saga_act6_arcane",
                    speaker = "Alchemist Mira",
                    text = "At last—someone who sees that steel alone cannot hold back the Pale Crown! Under the Arcane Covenant, my apothecary cuts reagent and tonic prices for you permanently. Take 300 gold and four Mana Potions, then meet Scholar Veyra in the Haunted Ruins Scriptorium (92, 282)!",
                    choices = listOf(DialogueChoice("The Arcane Covenant will prevail.")),
                )
            }
            if (sagaStage == 9) {
                extraChoices += DialogueChoice(
                    label = "[Main Saga · Act IX Finale] Bind the Pale Crown's Remnant Power with Mira",
                    nextNodeId = "saga_ending_bind",
                    requiresItem = ItemQuantity("shattered_pale_crown", 1),
                    effect = DialogueEffect(
                        questId = "main_accord_saga",
                        setQuestStage = 99,
                        completeQuest = true,
                        branchChoice = "bind_crown",
                        takeItem = ItemQuantity("shattered_pale_crown", 1),
                        giveGold = 950,
                        giveFame = 260,
                        giveReputation = -20,
                        giveItem = ItemQuantity("accord_sovereign_signet", 1),
                        giveSkillXp = SkillId.MAGERY to 6.5,
                        unlockChronicleId = "chronicle_accord_reforged",
                    ),
                )
                extraNodes["saga_ending_bind"] = DialogueNode(
                    id = "saga_ending_bind",
                    speaker = "Alchemist Mira",
                    text = "Magnificent—terrible, yet magnificent! By distilling the Pale Crown's shattered resonance into this Signet of the Reforged Accord, its necromancy dies while its raw arcane mastery answers only to you. Take 950 gold and the Signet—Valenford enters a bold, enigmatic new age!",
                    choices = listOf(DialogueChoice("Power mastered, never wasted.")),
                )
            }
            if (sagaStage >= 99 && saga?.branch == "bind_crown") {
                extraChoices += DialogueChoice(
                    label = "How are the bound pale-fire wards holding back the Rifts?",
                    nextNodeId = "mira_epilogue_bind",
                    effect = DialogueEffect(unlockRumorId = "astral_rift_obelisks"),
                )
                extraNodes["mira_epilogue_bind"] = DialogueNode(
                    id = "mira_epilogue_bind",
                    speaker = "Alchemist Mira",
                    text = "Steady as trapped starlight. Every glass sigil in my cellar hums in answer to the outer Rift Obelisks—even Healer Elara hasn't found a trace of rot in the east spring. Fear makes folk cautious; geometry keeps the sky shut.",
                    choices = listOf(DialogueChoice("Back.", nextNodeId = "root"), DialogueChoice("Keep a tight stopper on it, Mira.")),
                )
            }
        }

        "npc_healer_town" -> {
            val qVigil = qMap["sanctuary_vigil"]
            when (qVigil?.stage ?: 0) {
                0 -> {
                    extraChoices += DialogueChoice("[Side Quest] \"Do the wandering road healers need supplies?\"", nextNodeId = "vigil_offer")
                    extraNodes["vigil_offer"] = DialogueNode(
                        id = "vigil_offer",
                        speaker = "Healer Elara",
                        text = "Bless you for asking! Carry these two flasks of Consecrated Vigil Oil—first to Wandering Healer Linnea along Valenford's western road (102, 186), then north to Wandering Healer Galen in Whispering Woods (180, 228). Their ward-staves dim fast on stormy nights.",
                        choices = listOf(
                            DialogueChoice(
                                label = "Accept \"Lanterns Against the Dusk\"",
                                nextNodeId = "root",
                                effect = DialogueEffect(
                                    questId = "sanctuary_vigil",
                                    setQuestStage = 1,
                                    giveItem = ItemQuantity("consecrated_oil", 2),
                                    pinWaypoint = CustomWaypoint(BiomeId.VALENFORD, 102.0, 186.0, "Wandering Healer Linnea"),
                                ),
                            ),
                            DialogueChoice("Perhaps later, Elara.", nextNodeId = "root"),
                        ),
                    )
                }
                3 -> {
                    extraChoices += DialogueChoice(
                        label = "[Side Quest] \"Both Linnea and Galen received the Consecrated Vigil Oil!\"",
                        nextNodeId = "vigil_done",
                        effect = DialogueEffect(
                            questId = "sanctuary_vigil",
                            setQuestStage = 99,
                            completeQuest = true,
                            giveGold = 165,
                            giveFame = 35,
                            giveReputation = 22,
                            giveItem = ItemQuantity("healing_potion", 3),
                            giveSkillXp = SkillId.MAGERY to 2.5,
                        ),
                    )
                    extraNodes["vigil_done"] = DialogueNode(
                        id = "vigil_done",
                        speaker = "Healer Elara",
                        text = "May the Light walk beside you! The western meadow and Whispering Brook shine brighter tonight. Take 165 gold and three Sanctuary Healing Potions—and use our Cleansing Basin and Balm Table anytime.",
                        choices = listOf(DialogueChoice("Peace to the Sanctuary, Elara.")),
                    )
                }
            }
            if (sagaStage == 9) {
                extraChoices += DialogueChoice(
                    label = "[Main Saga · Act IX Finale] Seal the Pale Crown inside the Sanctuary Vault",
                    nextNodeId = "saga_ending_seal",
                    requiresItem = ItemQuantity("shattered_pale_crown", 1),
                    effect = DialogueEffect(
                        questId = "main_accord_saga",
                        setQuestStage = 99,
                        completeQuest = true,
                        branchChoice = "seal_crown",
                        takeItem = ItemQuantity("shattered_pale_crown", 1),
                        giveGold = 800,
                        giveFame = 250,
                        giveReputation = 55,
                        giveItem = ItemQuantity("accord_sovereign_signet", 1),
                        giveSkillXp = SkillId.MAGERY to 6.0,
                        unlockChronicleId = "chronicle_accord_reforged",
                    ),
                )
                extraNodes["saga_ending_seal"] = DialogueNode(
                    id = "saga_ending_seal",
                    speaker = "Healer Elara",
                    text = "Beneath the Sanctuary Font, surrounded by silvered wards and Scholar Veyra's notes, the Pale Crown will never harm another soul—yet its warnings will never be forgotten. Accept 800 gold and the Signet of the Reforged Accord, Guardian of Valenford!",
                    choices = listOf(DialogueChoice("Let the valley rest in peace.")),
                )
            }
            if (sagaStage >= 99 && saga?.branch == "seal_crown") {
                extraChoices += DialogueChoice(
                    label = "How holds the vigil beneath the Sanctuary Font?",
                    nextNodeId = "elara_epilogue_seal",
                )
                extraNodes["elara_epilogue_seal"] = DialogueNode(
                    id = "elara_epilogue_seal",
                    speaker = "Healer Elara",
                    text = "Calm as still water. All six of my road healers keep a fresh candle lit against dusk from Westfield to the Ruins gate. The Crown sleeps in silence, and mercy outlasts fear.",
                    choices = listOf(DialogueChoice("Back.", nextNodeId = "root"), DialogueChoice("Peace to the Sanctuary, Elara.")),
                )
            }
        }

        "npc_healer_val_field" -> {
            if (qMap["sanctuary_vigil"]?.stage == 1) {
                extraChoices += DialogueChoice(
                    label = "[Side Quest] Deliver Consecrated Vigil Oil from Healer Elara",
                    nextNodeId = "linnea_oil",
                    requiresItem = ItemQuantity("consecrated_oil", 1),
                    effect = DialogueEffect(
                        questId = "sanctuary_vigil",
                        setQuestStage = 2,
                        takeItem = ItemQuantity("consecrated_oil", 1),
                        giveReputation = 8,
                        pinWaypoint = CustomWaypoint(BiomeId.WOODS, 180.0, 228.0, "Wandering Healer Galen (Woods)"),
                    ),
                )
                extraNodes["linnea_oil"] = DialogueNode(
                    id = "linnea_oil",
                    speaker = "Wandering Healer Linnea",
                    text = "Ah, fresh consecrated oil from Elara! My road lantern already glows twice as warm. Carry the second flask north into Whispering Woods to Wandering Healer Galen (180, 228)!",
                    choices = listOf(DialogueChoice("North to Galen next.")),
                )
            }
        }

        "npc_healer_wandering_1" -> {
            if (qMap["sanctuary_vigil"]?.stage == 2) {
                extraChoices += DialogueChoice(
                    label = "[Side Quest] Deliver Consecrated Vigil Oil from Healer Elara",
                    nextNodeId = "galen_oil",
                    requiresItem = ItemQuantity("consecrated_oil", 1),
                    effect = DialogueEffect(
                        questId = "sanctuary_vigil",
                        setQuestStage = 3,
                        takeItem = ItemQuantity("consecrated_oil", 1),
                        giveReputation = 10,
                        pinWaypoint = CustomWaypoint(BiomeId.VALENFORD, 181.0, 200.0, "Healer Elara (Sanctuary)"),
                    ),
                )
                extraNodes["galen_oil"] = DialogueNode(
                    id = "galen_oil",
                    speaker = "Wandering Healer Galen",
                    text = "Just in time—these woods grow dark early when blight mist rises. Thank you, traveler! Return to Healer Elara inside Valenford's Sanctuary so she knows the outer vigils stand strong.",
                    choices = listOf(DialogueChoice("I'll report back to Elara.")),
                )
            }
        }

        "npc_lyra" -> {
            if (qMap["hearth_and_grain"]?.stage == 1) {
                extraChoices += DialogueChoice(
                    label = "[Side Quest] Deliver 2x Hearthloaf Bread from Bramwell",
                    nextNodeId = "lyra_food_done",
                    requiresItem = ItemQuantity("hearth_bread", 2),
                    effect = DialogueEffect(
                        questId = "hearth_and_grain",
                        setQuestStage = 2,
                        takeItem = ItemQuantity("hearth_bread", 2),
                        giveReputation = 10,
                        pinWaypoint = CustomWaypoint(BiomeId.VALENFORD, 182.0, 214.0, "Innkeeper Bramwell"),
                    ),
                )
                extraChoices += DialogueChoice(
                    label = "[Side Quest] Deliver 2x Roasted Venison from Bramwell",
                    nextNodeId = "lyra_food_done",
                    requiresItem = ItemQuantity("roasted_venison", 2),
                    effect = DialogueEffect(
                        questId = "hearth_and_grain",
                        setQuestStage = 2,
                        takeItem = ItemQuantity("roasted_venison", 2),
                        giveReputation = 12,
                        pinWaypoint = CustomWaypoint(BiomeId.VALENFORD, 182.0, 214.0, "Innkeeper Bramwell"),
                    ),
                )
                extraNodes["lyra_food_done"] = DialogueNode(
                    id = "lyra_food_done",
                    speaker = "Captain Lyra",
                    text = "Hot provisions right at the North Gate—Bramwell's a lifesaver, and so are you! My rangers will eat well tonight. Head back to The Hearthstone Tavern so Bramwell can square up with you.",
                    choices = listOf(DialogueChoice("Happy to feed the watch!")),
                )
            }
            if (sagaStage == 2 && qMap["whispering_blight"]?.stage == 99) {
                extraChoices += DialogueChoice(
                    label = "[Main Saga · Act II] Claim the Sylvan Accord Seal for settling the Woods Shrine",
                    nextNodeId = "lyra_sylvan_seal",
                    effect = DialogueEffect(
                        questId = "main_accord_saga",
                        setQuestStage = 3,
                        giveItem = ItemQuantity("sylvan_accord_seal", 1),
                        giveFame = 35,
                        pinWaypoint = CustomWaypoint(BiomeId.COAST, 64.0, 212.0, "Act III: Sunlit Coast"),
                    ),
                )
                extraNodes["lyra_sylvan_seal"] = DialogueNode(
                    id = "lyra_sylvan_seal",
                    speaker = "Captain Lyra",
                    text = "With the Ancient Grove Shrine settled, my scouts unearthed the emerald Sylvan Accord Seal from beneath its roots! Carry it well—Orin's notes say the second seal, the Tidecaller Seal, lies south along Sunlit Coast.",
                    choices = listOf(DialogueChoice("One seal down—south to Sunlit Coast!")),
                )
            }
            if (sagaStage == 6) {
                extraChoices += DialogueChoice(
                    label = "[Main Saga · Act VI] Pledge the Reforged Accord to the Frontier Charter (Rangers & Freebooters)",
                    nextNodeId = "saga_act6_frontier",
                    requiresItem = ItemQuantity("reforged_anvil_core", 1),
                    effect = DialogueEffect(
                        questId = "main_accord_saga",
                        setQuestStage = 7,
                        branchChoice = "frontier_charter",
                        giveGold = 340,
                        giveFame = 70,
                        giveItem = ItemQuantity("waystone_charge", 3),
                        pinWaypoint = CustomWaypoint(BiomeId.RUINS, 92.0, 282.0, "Act VII: Scholar Veyra (Ruins)"),
                    ),
                )
                extraNodes["saga_act6_frontier"] = DialogueNode(
                    id = "saga_act6_frontier",
                    speaker = "Captain Lyra",
                    text = "About time the outer watchers and scouts got an equal voice in Valenford's Accord! Under the Frontier Charter, every border tower stands behind you. Take 340 gold and three Waystone Charges—now march to Scholar Veyra in the Haunted Ruins (92, 282)!",
                    choices = listOf(DialogueChoice("For the frontier watchers!")),
                )
            }
        }

        "npc_kaelen_woods" -> {
            val qWolf = qMap["timberwatch_wolf_bane"]
            when (qWolf?.stage ?: 0) {
                0 -> {
                    extraChoices += DialogueChoice("[Side Quest] \"How bad are the wolves around Hollowroot Warren?\"", nextNodeId = "kaelen_q_offer")
                    extraNodes["kaelen_q_offer"] = DialogueNode(
                        id = "kaelen_q_offer",
                        speaker = "Watch-Scout Kaelen",
                        text = "Worse every dusk. A dire alpha—Fenris the Gloom-Fang—drives maddened wolves out of Hollowroot Warren (96, 128) and the NW glade (82, 74). Cull 4 Timber Wolves or slay Fenris himself, and Timberwatch will pay a ranger's bounty!",
                        choices = listOf(
                            DialogueChoice(
                                label = "Accept \"Howls of Hollowroot\"",
                                nextNodeId = "root",
                                effect = DialogueEffect(
                                    questId = "timberwatch_wolf_bane",
                                    setQuestStage = 1,
                                    pinWaypoint = CustomWaypoint(BiomeId.WOODS, 82.0, 74.0, "Fenris / Hollowroot"),
                                ),
                            ),
                            DialogueChoice("Watch the treeline, Kaelen.", nextNodeId = "root"),
                        ),
                    )
                }
                1 -> {
                    val wolfProg = qWolf?.subProgress ?: 0
                    val done = wolfProg >= 4 || "elite_fenris_alpha" in ctx.defeatedElites
                    if (done) {
                        extraChoices += DialogueChoice(
                            label = "[Side Quest] Report the culled wolf pack to Kaelen",
                            nextNodeId = "kaelen_q_done",
                            effect = DialogueEffect(
                                questId = "timberwatch_wolf_bane",
                                setQuestStage = 99,
                                completeQuest = true,
                                giveGold = 195,
                                giveFame = 40,
                                giveReputation = 15,
                                giveItem = ItemQuantity("elderwood_venison_stew", 2),
                                giveSkillXp = SkillId.ARCHERY to 3.0,
                            ),
                        )
                        extraNodes["kaelen_q_done"] = DialogueNode(
                            id = "kaelen_q_done",
                            speaker = "Watch-Scout Kaelen",
                            text = "The eastern ridge went dead quiet tonight—you broke the pack's back! Take 195 gold and two bowls of Elderwood Venison Stew. Timberwatch owes you one.",
                            choices = listOf(DialogueChoice("Safe watching, Kaelen.")),
                        )
                    } else {
                        extraChoices += DialogueChoice("[Side Quest] Wolves culled: $wolfProg/4 (or slay Fenris)", nextNodeId = "kaelen_q_prog")
                        extraNodes["kaelen_q_prog"] = DialogueNode(
                            id = "kaelen_q_prog",
                            speaker = "Watch-Scout Kaelen",
                            text = "Thin out ${4 - wolfProg} more Timber Wolves or hunt Fenris the Gloom-Fang in NW Whispering Woods (82, 74), then report back.",
                            choices = listOf(DialogueChoice("Back.", nextNodeId = "root")),
                        )
                    }
                }
            }
        }

        "npc_yara_woods" -> {
            val qYara = qMap["trapper_snare_line"]
            when (qYara?.stage ?: 0) {
                0 -> {
                    extraChoices += DialogueChoice("[Side Quest] \"Got any trapping or beastcraft work along the brook?\"", nextNodeId = "yara_q_offer")
                    extraNodes["yara_q_offer"] = DialogueNode(
                        id = "yara_q_offer",
                        speaker = "Trapper Yara",
                        text = "Always! Show me you've got real woodland touch: tame at least one wild companion at your side and bring me 2x Fey Dust (or 3x Cured Hide), and I'll share my best lures and coin.",
                        choices = listOf(
                            DialogueChoice("Accept \"Furs & Fey-Dust\"", nextNodeId = "root", effect = DialogueEffect(questId = "trapper_snare_line", setQuestStage = 1)),
                            DialogueChoice("Maybe later, Yara.", nextNodeId = "root"),
                        ),
                    )
                }
                1 -> {
                    if (ctx.companionCount > 0) {
                        extraChoices += DialogueChoice(
                            label = "[Side Quest] Show companion & deliver 3x Cured Hide",
                            nextNodeId = "yara_q_done",
                            requiresItem = ItemQuantity("cured_hide", 3),
                            effect = DialogueEffect(
                                questId = "trapper_snare_line",
                                setQuestStage = 99,
                                completeQuest = true,
                                takeItem = ItemQuantity("cured_hide", 3),
                                giveGold = 170,
                                giveFame = 35,
                                giveItem = ItemQuantity("silken_snare", 3),
                                giveSkillXp = SkillId.TAMING to 3.2,
                            ),
                        )
                        extraChoices += DialogueChoice(
                            label = "[Side Quest] Show companion & deliver 2x Fey Dust",
                            nextNodeId = "yara_q_done",
                            requiresItem = ItemQuantity("fey_dust", 2),
                            effect = DialogueEffect(
                                questId = "trapper_snare_line",
                                setQuestStage = 99,
                                completeQuest = true,
                                takeItem = ItemQuantity("fey_dust", 2),
                                giveGold = 210,
                                giveFame = 40,
                                giveItem = ItemQuantity("rune_tether", 2),
                                giveSkillXp = SkillId.TAMING to 3.8,
                            ),
                        )
                        extraNodes["yara_q_done"] = DialogueNode(
                            id = "yara_q_done",
                            speaker = "Trapper Yara",
                            text = "Hah, look how steady your companion stands beside you! You've earned the mark of the Brookside trappers—take your coin and fresh taming lures!",
                            choices = listOf(DialogueChoice("Pleasure trading with you, Yara.")),
                        )
                    } else {
                        extraChoices += DialogueChoice("[Side Quest] Need 1 tamed companion + 3x Cured Hide or 2x Fey Dust", nextNodeId = "yara_q_prog")
                        extraNodes["yara_q_prog"] = DialogueNode(
                            id = "yara_q_prog",
                            speaker = "Trapper Yara",
                            text = "Approach any wild hare, fox, wolf, or flutterwing and tap Tame to bond your first companion, then bring 3x Cured Hide or 2x Fey Dust back to camp!",
                            choices = listOf(DialogueChoice("Back.", nextNodeId = "root")),
                        )
                    }
                }
            }
        }

        "npc_mirella_coast" -> {
            val qSmug = qMap["smugglers_beacon"]
            when (qSmug?.stage ?: 0) {
                0 -> {
                    extraChoices += DialogueChoice("[Side Quest] \"Tell me about the false red lanterns west of harbor.\"", nextNodeId = "mirella_q_offer")
                    extraNodes["mirella_q_offer"] = DialogueNode(
                        id = "mirella_q_offer",
                        speaker = "Tide-Watch Mirella",
                        text = "Cove Smugglers have been flashing false red beacons from Smuggler's Cove (48, 252) and Sunken Sea-Cavern (64, 212) to wreck trade cutters! Raid their cavern hoard or defeat Cove Smugglers to seize their Signal Cipher, then bring it back up to Tidewatch.",
                        choices = listOf(
                            DialogueChoice(
                                label = "Accept \"Lanterns of Smuggler's Cove\"",
                                nextNodeId = "root",
                                effect = DialogueEffect(
                                    questId = "smugglers_beacon",
                                    setQuestStage = 1,
                                    pinWaypoint = CustomWaypoint(BiomeId.COAST, 64.0, 212.0, "Sunken Sea-Cavern"),
                                ),
                            ),
                            DialogueChoice("Keep the beacon lit, Mirella.", nextNodeId = "root"),
                        ),
                    )
                }
                1, 2 -> {
                    extraChoices += DialogueChoice(
                        label = "[Side Quest] Hand over the Smuggler Signal Cipher to Mirella (Harbor Honor)",
                        nextNodeId = "mirella_q_done",
                        requiresItem = ItemQuantity("smuggler_cipher", 1),
                        effect = DialogueEffect(
                            questId = "smugglers_beacon",
                            setQuestStage = 99,
                            completeQuest = true,
                            branchChoice = "harbor_honor",
                            takeItem = ItemQuantity("smuggler_cipher", 1),
                            giveGold = 230,
                            giveFame = 45,
                            giveReputation = 20,
                            giveItem = ItemQuantity("sunlit_saffron_bisque", 2),
                            giveSkillXp = SkillId.CARTOGRAPHY to 3.0,
                        ),
                    )
                    extraNodes["mirella_q_done"] = DialogueNode(
                        id = "mirella_q_done",
                        speaker = "Tide-Watch Mirella",
                        text = "Every false reef code right here in black ink! Sunlit Harbor's cutters will sail safe again. Take 230 gold and two bowls of Sunlit Saffron Bisque!",
                        choices = listOf(DialogueChoice("Fair seas, Mirella.")),
                    )
                }
            }
            if (sagaStage == 3) {
                extraChoices += DialogueChoice(
                    label = "[Main Saga · Act III] \"Have you seen the Tidecaller Navigation Seal?\"",
                    nextNodeId = "mirella_saga_hint",
                )
                extraNodes["mirella_saga_hint"] = DialogueNode(
                    id = "mirella_saga_hint",
                    speaker = "Tide-Watch Mirella",
                    text = "Cove Smugglers hauled a salt-silver astrolabe deep into Sunken Sea-Cavern (64, 212) west of the harbor! Loot the Sunken Smuggler Hoard inside that cavern—or defeat the smugglers guarding Smuggler's Cove—to claim the Tidecaller Navigation Seal.",
                    choices = listOf(DialogueChoice("I'll storm Sunken Sea-Cavern!")),
                )
            }
            if (qSmug?.stage == 99 && qSmug.branch == "harbor_honor") {
                extraChoices += DialogueChoice(
                    label = "How shines Admiral Isolde's beacon since the false lanterns fell?",
                    nextNodeId = "mirella_epilogue_beacon",
                    effect = DialogueEffect(unlockRumorId = "tidewatch_lighthouse_notes"),
                )
                extraNodes["mirella_epilogue_beacon"] = DialogueNode(
                    id = "mirella_epilogue_beacon",
                    speaker = "Tide-Watch Mirella",
                    text = "Gold and clear from cliff to reef—just as Admiral Isolde Tidecaller penned it! Not one rogue scarlet flash has baited a merchant cutter since you broke the Cove cipher. Honest tides favor Saltreach again.",
                    choices = listOf(DialogueChoice("Back.", nextNodeId = "root"), DialogueChoice("Fair watch, Mirella.")),
                )
            }
        }

        "npc_corin" -> {
            if (qMap["smugglers_beacon"]?.stage in 1..2) {
                extraChoices += DialogueChoice(
                    label = "[Side Quest] Quietly sell the Smuggler Signal Cipher to Corin (290g)",
                    nextNodeId = "corin_cipher_deal",
                    requiresItem = ItemQuantity("smuggler_cipher", 1),
                    effect = DialogueEffect(
                        questId = "smugglers_beacon",
                        setQuestStage = 99,
                        completeQuest = true,
                        branchChoice = "corin_deal",
                        takeItem = ItemQuantity("smuggler_cipher", 1),
                        giveGold = 290,
                        giveFame = 35,
                        giveReputation = -8,
                        giveItem = ItemQuantity("lure_mithril", 2),
                        giveSkillXp = SkillId.MERCANTILE to 3.0,
                    ),
                )
                extraNodes["corin_cipher_deal"] = DialogueNode(
                    id = "corin_cipher_deal",
                    speaker = "Mariner Corin",
                    text = "Hah—smart traveler! Knowing their codes lets my chandlery outbid every smuggler on the bay without stirring a harbor panic. Here's 290 gold and two Mithril Deep-Jigs—not a word to Mirella!",
                    choices = listOf(DialogueChoice("Pleasure doing quiet business.")),
                )
            }
        }

        "npc_durn_ironcrag" -> {
            val qDurn = qMap["durns_mithril_claim"]
            when (qDurn?.stage ?: 0) {
                0 -> {
                    extraChoices += DialogueChoice("[Side Quest] \"What drove you down from the northern basalt veins?\"", nextNodeId = "durn_q_offer")
                    extraNodes["durn_q_offer"] = DialogueNode(
                        id = "durn_q_offer",
                        speaker = "Prospector Durn",
                        text = "Stone golems and Vane's raiders overran my grandfather's claim up along Ironcrag's northern ridge (168, 46)! Smash 3 Golems or Raiders up there (or topple Grimjaw) and bring me 2x Iron Ingots so I can re-stake the claim.",
                        choices = listOf(
                            DialogueChoice(
                                label = "Accept \"The Lost Claim of Ironcrag\"",
                                nextNodeId = "root",
                                effect = DialogueEffect(
                                    questId = "durns_mithril_claim",
                                    setQuestStage = 1,
                                    pinWaypoint = CustomWaypoint(BiomeId.IRONCRAG, 168.0, 46.0, "Northern Basalt Ridge"),
                                ),
                            ),
                            DialogueChoice("Watch the ridge, Durn.", nextNodeId = "root"),
                        ),
                    )
                }
                1, 2 -> {
                    val durnProg = qDurn?.subProgress ?: 0
                    val cleared = durnProg >= 3 || "elite_grimjaw_golem" in ctx.defeatedElites
                    if (cleared) {
                        extraChoices += DialogueChoice(
                            label = "[Side Quest] Deliver 2x Iron Ingots & report the northern ridge cleared",
                            nextNodeId = "durn_q_done",
                            requiresItem = ItemQuantity("iron_ingot", 2),
                            effect = DialogueEffect(
                                questId = "durns_mithril_claim",
                                setQuestStage = 99,
                                completeQuest = true,
                                takeItem = ItemQuantity("iron_ingot", 2),
                                giveGold = 250,
                                giveFame = 50,
                                giveReputation = 15,
                                giveItem = ItemQuantity("mithril_ingot", 2),
                                giveSkillXp = SkillId.MINING to 3.5,
                            ),
                        )
                        extraNodes["durn_q_done"] = DialogueNode(
                            id = "durn_q_done",
                            speaker = "Prospector Durn",
                            text = "By my grandfather's pickaxe—the northern seam is clear! Here's 250 gold and two pure Mithril Ingots I kept stashed beneath the crossroads anvil. Use my fire anytime!",
                            choices = listOf(DialogueChoice("Good mining, Durn!")),
                        )
                    } else {
                        extraChoices += DialogueChoice("[Side Quest] Ridge hostiles cleared: $durnProg/3", nextNodeId = "durn_q_prog")
                        extraNodes["durn_q_prog"] = DialogueNode(
                            id = "durn_q_prog",
                            speaker = "Prospector Durn",
                            text = "Clear ${3 - durnProg} more Golems or Bandits in Ironcrag (or defeat Grimjaw at 168, 46) and bring 2x Iron Ingots back to the crossroads.",
                            choices = listOf(DialogueChoice("Back.", nextNodeId = "root")),
                        )
                    }
                }
            }
        }

        "npc_vane" -> {
            if (sagaStage == 4) {
                extraChoices += DialogueChoice(
                    label = "[Main Saga · Act IV] Trade 3x Steel Ingots for Chief Vane's Highland Stone-Heart",
                    nextNodeId = "vane_stone_heart",
                    requiresItem = ItemQuantity("steel_ingot", 3),
                    effect = DialogueEffect(
                        questId = "main_accord_saga",
                        setQuestStage = 5,
                        giveItem = ItemQuantity("highland_stone_heart", 1),
                        takeItem = ItemQuantity("steel_ingot", 3),
                        giveFame = 50,
                        pinWaypoint = CustomWaypoint(BiomeId.CALDERA, 190.0, 182.0, "Act V: Borin's Caldera Forge"),
                    ),
                )
                extraNodes["vane_stone_heart"] = DialogueNode(
                    id = "vane_stone_heart",
                    speaker = "Chief Vane",
                    text = "Hah—three bars of clean steel for a dusty dwarven relic my scouts pried off the northern escarpment? Deal! Take your Highland Stone-Heart. If you're forging the Accord anew, climb north into Ashen Caldera and see old Borin—and don't forget who backed you when the Council sits!",
                    choices = listOf(DialogueChoice("North to Ashen Caldera.")),
                )
            }
            if (sagaStage == 6 && qMap["fractured_anvil"]?.branch == "bandit_pact") {
                extraChoices += DialogueChoice(
                    label = "[Main Saga · Act VI] Pledge the Reforged Accord to the Frontier Charter (Chief Vane & Freebooters)",
                    nextNodeId = "saga_act6_frontier_vane",
                    requiresItem = ItemQuantity("reforged_anvil_core", 1),
                    effect = DialogueEffect(
                        questId = "main_accord_saga",
                        setQuestStage = 7,
                        branchChoice = "frontier_charter",
                        giveGold = 380,
                        giveFame = 70,
                        giveReputation = -5,
                        giveItem = ItemQuantity("waystone_charge", 3),
                        pinWaypoint = CustomWaypoint(BiomeId.RUINS, 92.0, 282.0, "Act VII: Scholar Veyra (Ruins)"),
                    ),
                )
                extraNodes["saga_act6_frontier_vane"] = DialogueNode(
                    id = "saga_act6_frontier_vane",
                    speaker = "Chief Vane",
                    text = "Now THAT'S a council worth sitting on—freebooters, prospectors, and frontier steel with a real seat at the First Anvil! My scouts clear the highland roads for you from here out. Take 380 gold and three Waystone Charges—march south to Scholar Veyra in the Haunted Ruins (92, 282)!",
                    choices = listOf(DialogueChoice("The frontier stands together!")),
                )
            }
            extraChoices += DialogueChoice(
                label = "Word in town says you once served under Warden Hal on the Watch roster.",
                nextNodeId = "vane_watch_past",
                effect = DialogueEffect(unlockChronicleId = "chronicle_ironcrag"),
            )
            extraNodes["vane_watch_past"] = DialogueNode(
                id = "vane_watch_past",
                speaker = "Chief Vane",
                text = "Aye—good steel remembers good officers. Hal kept fair rations on the east road while Bramwell ran tavern carts. It was Aldric's treasury clerks who bled the wagon escorts dry and left the southern garrison to starve. I hold blue Ember-Coal because coin alone never wakes up Valenford Town Hall.",
                choices = listOf(DialogueChoice("Back.", nextNodeId = "root"), DialogueChoice("Fair enough, Vane.")),
            )
        }

        "npc_borin" -> {
            val qBorin = qMap["borins_obsidian_temper"]
            val hasIgnis = "elite_ignis_wyvern" in ctx.defeatedElites
            when (qBorin?.stage ?: 0) {
                0 -> {
                    extraChoices += DialogueChoice("[Side Quest] \"Master Torin says you still temper volcanic blades here.\"", nextNodeId = "borin_q_offer")
                    extraNodes["borin_q_offer"] = DialogueNode(
                        id = "borin_q_offer",
                        speaker = "Hermit Smith Borin",
                        text = "Torin still remembers his old master, eh? Prove you can stand Caldera heat: bring me 1x Cinderheart Scale from the ash wyverns—or fell Ignis on the NE Magma Ridge (274, 88) and bring 2x Obsidian Shards—and I'll share my volcanic tempering secrets!",
                        choices = listOf(
                            DialogueChoice(
                                label = "Accept \"Trial of the Volcanic Anvil\"",
                                nextNodeId = "root",
                                effect = DialogueEffect(
                                    questId = "borins_obsidian_temper",
                                    setQuestStage = 1,
                                    pinWaypoint = CustomWaypoint(BiomeId.CALDERA, 274.0, 88.0, "NE Magma Ridge"),
                                ),
                            ),
                            DialogueChoice("Respect the heat, Borin.", nextNodeId = "root"),
                        ),
                    )
                }
                1 -> {
                    if (hasIgnis) {
                        extraChoices += DialogueChoice(
                            label = "[Side Quest] Present 2x Obsidian Shards (Ignis Slain!)",
                            nextNodeId = "borin_q_done",
                            requiresItem = ItemQuantity("obsidian_shard", 2),
                            effect = DialogueEffect(
                                questId = "borins_obsidian_temper",
                                setQuestStage = 99,
                                completeQuest = true,
                                takeItem = ItemQuantity("obsidian_shard", 2),
                                giveGold = 320,
                                giveFame = 75,
                                giveItem = ItemQuantity("caldera_cinder_chili", 2),
                                giveSkillXp = SkillId.BLACKSMITHING to 4.5,
                            ),
                        )
                    }
                    extraChoices += DialogueChoice(
                        label = "[Side Quest] Present 1x Cinderheart Scale to Borin",
                        nextNodeId = "borin_q_done",
                        requiresItem = ItemQuantity("wyvern_scale", 1),
                        effect = DialogueEffect(
                            questId = "borins_obsidian_temper",
                            setQuestStage = 99,
                            completeQuest = true,
                            takeItem = ItemQuantity("wyvern_scale", 1),
                            giveGold = 320,
                            giveFame = 65,
                            giveItem = ItemQuantity("caldera_cinder_chili", 2),
                            giveSkillXp = SkillId.BLACKSMITHING to 4.5,
                        ),
                    )
                    extraNodes["borin_q_done"] = DialogueNode(
                        id = "borin_q_done",
                        speaker = "Hermit Smith Borin",
                        text = "True volcanic temper without a hairline crack! You've got forge-sense to match Torin in his prime. Take 320 gold and two bowls of Caldera Cinder Chili—and swing my outpost anvil anytime!",
                        choices = listOf(DialogueChoice("An honor, Master Borin.")),
                    )
                }
            }

            if (sagaStage == 5) {
                val hasIgnis = "elite_ignis_wyvern" in ctx.defeatedElites
                extraChoices += DialogueChoice(
                    label = if (hasIgnis) "[Main Saga · Act V] Temper the Reforged Anvil Core (Ignis Slain + Seals)"
                    else "[Main Saga · Act V] Temper the Reforged Anvil Core (Need 2x Mithril Ingot)",
                    nextNodeId = "borin_reforge_core",
                    requiresItem = if (hasIgnis) null else ItemQuantity("mithril_ingot", 2),
                    effect = DialogueEffect(
                        questId = "main_accord_saga",
                        setQuestStage = 6,
                        takeItem = if (hasIgnis) null else ItemQuantity("mithril_ingot", 2),
                        giveItem = ItemQuantity("reforged_anvil_core", 1),
                        giveFame = 90,
                        giveSkillXp = SkillId.BLACKSMITHING to 4.0,
                        pinWaypoint = CustomWaypoint(BiomeId.VALENFORD, 190.0, 190.0, "Act VI: Valenford Accord Council"),
                    ),
                )
                extraNodes["borin_reforge_core"] = DialogueNode(
                    id = "borin_reforge_core",
                    speaker = "Hermit Smith Borin",
                    text = "Watch closely—sylvan heartwood, coastal silver, and ironcrag ironstone folding together under magma fire! *CLANG! CLANG!* There she glows—the Reforged Anvil Core! Carry it straight back to Valenford Square and decide who leads the new Accord: Guild Compact (Torin or Aldric), Arcane Covenant (Mira), or Frontier Charter (Captain Lyra—or Chief Vane if you earned his backing)!",
                    choices = listOf(DialogueChoice("Back to Valenford for the Council!")),
                )
            }
        }

        "npc_veyra_ruins" -> {
            val qVeyra = qMap["veyras_sealed_tomes"]
            when (qVeyra?.stage ?: 0) {
                0 -> {
                    extraChoices += DialogueChoice("[Side Quest] \"Are there still pre-fall journals inside the Catacombs?\"", nextNodeId = "veyra_q_offer")
                    extraNodes["veyra_q_offer"] = DialogueNode(
                        id = "veyra_q_offer",
                        speaker = "Scholar Veyra",
                        text = "Yes! Malakor's earliest research ledger still rests inside the Pale Crown Catacombs (264, 112), guarded by his bone lords. Recover Malakor's Pre-Fall Journal for me—history deserves the whole truth.",
                        choices = listOf(
                            DialogueChoice(
                                label = "Accept \"Pages of the Fallen Arcanist\"",
                                nextNodeId = "root",
                                effect = DialogueEffect(
                                    questId = "veyras_sealed_tomes",
                                    setQuestStage = 1,
                                    pinWaypoint = CustomWaypoint(BiomeId.RUINS, 264.0, 112.0, "Pale Crown Catacombs"),
                                ),
                            ),
                            DialogueChoice("Stay safe, Veyra.", nextNodeId = "root"),
                        ),
                    )
                }
                1, 2 -> {
                    extraChoices += DialogueChoice(
                        label = "[Side Quest] Deliver Malakor's Pre-Fall Journal to Scholar Veyra",
                        nextNodeId = "veyra_q_done",
                        requiresItem = ItemQuantity("malakor_journal", 1),
                        effect = DialogueEffect(
                            questId = "veyras_sealed_tomes",
                            setQuestStage = 99,
                            completeQuest = true,
                            takeItem = ItemQuantity("malakor_journal", 1),
                            giveGold = 380,
                            giveFame = 80,
                            giveItem = ItemQuantity("ruins_astral_nectar", 2),
                            giveSkillXp = SkillId.MAGERY to 5.0,
                            unlockChronicleId = "chronicle_malakor",
                        ),
                    )
                    extraNodes["veyra_q_done"] = DialogueNode(
                        id = "veyra_q_done",
                        speaker = "Scholar Veyra",
                        text = "His own handwriting—before the Crown hollowed him! Read these margins... he truly believed he was saving Valenford. Take 380 gold and two vials of Ruins Astral Nectar. Thank you for honoring the truth.",
                        choices = listOf(DialogueChoice("History remembers, Scholar.")),
                    )
                }
            }

            if (sagaStage == 7) {
                val vaelorSlain = "elite_vaelor_knight" in ctx.defeatedElites
                if (vaelorSlain) {
                    extraChoices += DialogueChoice(
                        label = "[Main Saga · Act VII] \"Lord Marshal Vaelor has fallen—how do we breach the Citadel?\"",
                        nextNodeId = "veyra_act8_open",
                        effect = DialogueEffect(
                            questId = "main_accord_saga",
                            setQuestStage = 8,
                            giveFame = 85,
                            pinWaypoint = CustomWaypoint(BiomeId.RUINS, 190.0, 190.0, "Act VIII: Malakor's Citadel"),
                        ),
                    )
                    extraNodes["veyra_act8_open"] = DialogueNode(
                        id = "veyra_act8_open",
                        speaker = "Scholar Veyra",
                        text = "Vaelor's undying oath is broken and the outer bone-wards have collapsed! With the Reforged Anvil Core in your pack, march straight into the Haunted Citadel (190, 190) and vanquish Malakor the Lich Lord to wrench free the Shattered Pale Crown!",
                        choices = listOf(DialogueChoice("Into the Haunted Citadel!")),
                    )
                } else {
                    extraChoices += DialogueChoice(
                        label = "[Main Saga · Act VII] \"How do I shatter the Citadel's bone-wards?\"",
                        nextNodeId = "veyra_act7_brief",
                    )
                    extraNodes["veyra_act7_brief"] = DialogueNode(
                        id = "veyra_act7_brief",
                        speaker = "Scholar Veyra",
                        text = "Malakor's undefeated captain, Lord Marshal Vaelor, anchors the outer bone-wards from the Southern Barrow Courtyard (188, 258). Slay Vaelor—or storm the Pale Crown Catacombs (264, 112)—then return here so I can attune your Reforged Anvil Core for the Citadel assault!",
                        choices = listOf(
                            DialogueChoice(
                                label = "Pin Lord Marshal Vaelor on my Atlas.",
                                nextNodeId = "root",
                                effect = DialogueEffect(pinWaypoint = CustomWaypoint(BiomeId.RUINS, 188.0, 258.0, "Lord Marshal Vaelor")),
                            ),
                            DialogueChoice("I'll break Vaelor's wards."),
                        ),
                    )
                }
            }
        }
    }

    if ((npcId == "npc_aldric" || npcId == "npc_lyra") && ctx.reputation < 0) {
        val fine = computeCivicRestitutionFine(ctx.reputation)
        extraChoices += DialogueChoice(
            label = "[Restitution] Pay ${fine}g civic fine to clear my Valenford standing (${ctx.reputation} -> 0)",
            nextNodeId = "civic_restitution_paid",
            effect = DialogueEffect(clearWantedFine = true, unlockRumorId = "night_watch_restitution"),
        )
        extraNodes["civic_restitution_paid"] = DialogueNode(
            id = "civic_restitution_paid",
            speaker = root.speaker,
            text = "If you brought the ${fine}g restitution, I will stamp your pardon into Valenford's civic ledger immediately—wiping your record clean back to Neutral (0).",
            choices = listOf(DialogueChoice("Back.", nextNodeId = "root"), DialogueChoice("Appreciated.")),
        )
    }

    val civicTitlePrefix = if (npcId in valenfordIds) {
        getCivicReputationPerks(ctx.reputation).civicTitle?.let { "Hail, $it! " } ?: ""
    } else ""
    val atmospherePrefix = if (npcId in valenfordIds) valenfordAtmosphereLead(npcId, ctx, sagaStage, saga?.branch) + civicTitlePrefix else ""
    val mergedRoot = root.copy(
        text = "$atmospherePrefix${root.text}",
        choices = extraChoices + root.choices,
    )
    base["root"] = mergedRoot
    base.putAll(extraNodes)
    return base
}
