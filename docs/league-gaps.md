# Leagues 6 gaps

What Demonic Pacts still lacks here compared with the live league, taken from the cache's task list
and the wiki's [league pages](https://oldschool.runescape.wiki/w/Demonic_Pacts_League). Compared on
2026-12-22 from code and data, not in a client. When a gap is closed, delete its line.

Gaps in a finished feature stay on that feature's page:

- Relics, all 23 built and 17 with gaps: [league-relics.md](league-relics.md)
- Pacts and tree resets: [league-pacts.md](league-pacts.md)
- Region locks: [league-regions.md](league-regions.md)
- Task triggers and their caveats: [league-tasks.md](league-tasks.md)

## League rules

No code was found for any of these.

| Rule on the live league | Notes |
|---|---|
| Farming ticks every minute instead of every five | `varp.farming_growth_rate` already sets a player's growth rate; nothing sets it for leagues |
| Minigame points x4, then x8 from tier 4 | No column in `dbtable.league_relic_passive` |
| Start with 3 Herblore and 5 Runecraft | |
| Unlocking an area completes its quests and diary tasks | TODO in `LeagueAreasScript`. Quest checks already pass under the default `assume-completed` mode; diaries need the diary PRs (#628 to #631) |
| Bosses drop the finished item instead of a component | List below |
| Every Desert Treasure II boss drops all Soulreaper axe pieces | |
| Twisted bow, scythe and shadow drop from all three raids; one unique gives everyone a unique in Tombs of Amascut and Theatre of Blood | Only Tombs of Amascut exists |
| Tombs of Amascut at 500+ is harder, with better drops | |
| Scythe of Vitur charges with blood runes only | |
| Most shop stock does not run out | |
| Extra shop stock: anti-dragon and elemental shields at every Slayer master, and additions to the Fortis, Tal Teklan, Sunset Coast and East Ardougne shops | |
| Slayer tasks limited to unlocked regions | |
| Clue steps limited to unlocked regions | The live league does not manage this for every step |
| Clues always drop as scroll boxes, with progress saved between clues | Not checked in full: scroll boxes exist, but nothing ties them to the league |
| Forestry events 3x as often, more and rarer implings | Neither system exists |
| Some monsters, such as cows and hill giants, respawn faster | |
| The Leagues Tutor sells max capes and pays Combat Achievement rewards | |
| Reward shop, trophies and pets carried over from earlier leagues | The shop can be browsed but not bought from, as on a live league world |
| Houses start in Aldarin | No houses |
| Yama's Lair stepping stones train Agility from level 1 | |

Components that should drop as the finished item:

| Source | Finished item | Instead of |
|---|---|---|
| Grotesque Guardians | Guardian boots | Black tourmaline core |
| Araxxor | Amulet of rancour | Araxyte fang |
| Alchemical Hydra | Dragon hunter lance, ferocious gloves, bonecrusher necklace | Claw, leather, tail |
| Cerberus | Eternal boots | Eternal crystal |
| Phantom Muspah | Ancient sceptre | Ancient icon |
| Zulrah | Uncharged toxic trident | Magic fang |
| Leviathan, Whisperer, Vardorvis, Duke Sucellus | Venator, bellator, ultor, magus ring | Vestige |
| Fortis Colosseum | Echo boots | Echo crystal |
| Theatre of Blood | Avernic defender | Avernic hilt |
| Chambers of Xeric | Kodai wand | Kodai insignia |
| Doom of Mokhaiotl | Confliction gauntlets | Mokhaiotl cloth |
| Brimstone chest | Dragon hasta | Its parts |
| Vorkath | Ava's assembler | Vorkath's head |

## Echo bosses

Nothing is built: no orbs, fights or gear. A region's normal boss drops its orb (guaranteed past 1x
the rate), carrying the orb into the lair starts the echo fight, and the orb is kept. Echo gear is
guaranteed past 2x its rate. A region's echo boss also gives a pact tree reset.

| Region | Echo boss | Normal fight here | Gear |
|---|---|---|---|
| Varlamore | Amoxliatl | Yes | Infernal tecpatl |
| Wilderness | King Black Dragon | Yes | King's barrage |
| Tirannwn | Corrupted Hunllef | Yes | Crystal blessing |
| Asgarnia | Cerberus | No | Fang of the hound |
| Desert | Kalphite Queen | No | Drygore blowpipe |
| Fremennik | Dagannoth Kings | No | V's helm |
| Kandarin | Thermonuclear smoke devil | No | Shadowflame quadrant, Devil's element |
| Kourend | Hespori | No | Nature's recurve |
| Morytania | Grotesque Guardians | No | Lithic sceptre |

## Tasks with no definition

401 of 1,594. Each task is listed once, under the main thing it waits for. The grouping was done by
task name, so check a task before relying on it. 17 of them award a pact point according to the wiki
and are marked **(pact)**.

| Waiting for | Tasks |
|---|---:|
| Combat Achievements | 51 |
| Minigames | 44 |
| Hunter | 38 |
| Agility | 32 |
| Farming patches and contracts | 22 |
| Fight Caves, Inferno and Jad | 14 |
| Houses and Construction | 13 |
| Echo bosses | 11 |
| Random events | 11 |
| Chambers of Xeric and Theatre of Blood | 8 |
| Vale Totems | 8 |
| Forestry | 7 |
| Fortis Colosseum | 4 |
| Tombs of Amascut | 3 |
| Sailing | 1 |
| Other | 134 |

### Combat Achievements (51)

No Combat Achievements system. Many also need their boss first.

- **General:** Combat Achievements Easy Tier; Complete 1 Speed Task; Complete 5 Speed Tasks; Complete all tasks for 1 boss; Complete all tasks for 3 bosses; 100 Combat Achievements; 150 Combat Achievements; 200 Combat Achievements; 250 Combat Achievements; 50 Combat Achievements; Abyssal Sire Combat Achievements; Combat Achievements Hard Tier; Combat Achievements Medium Tier; Complete 10 Speed Tasks; Complete 20 Speed Tasks; Complete 30 Speed Tasks; Complete all tasks for 10 bosses; Complete all tasks for 5 bosses; Combat Achievements Elite Tier.
- **Karamja:** The Fight Caves Combat Achievements; The Inferno Combat Achievements; TzHaar-Ket-Rak's Combat Achievements.
- **Asgarnia:** Mole Combat Achievements; Royal Titans Combat Achievements; The Whisperer Combat Achievements; Godwars Dungeon Combat Achievements.
- **Kandarin:** Kraken Combat Achievements; Thermonuclear Smoke Devil Combat Achievements.
- **Morytania:** Araxxor Combat Achievements; Grotesque Guardians Combat Achievements; Phosani's Nightmare Combat Achievements; The Nightmare Combat Achievements; Theatre of Blood Combat Achievements.
- **Desert:** Kalphite Queen Combat Achievements; The Leviathan Combat Achievements; Tombs of Amascut Combat Achievements.
- **Tirannwn:** Zalcano Combat Achievements; Gauntlet Combat Achievements; Zulrah Combat Achievements.
- **Fremennik:** Dagannoth Kings Combat Achievements; Duke Sucellus Combat Achievements; Phantom Muspah Combat Achievements; Vorkath Combat Achievements.
- **Kourend:** Alchemical Hydra Combat Achievements; Chambers of Xeric Combat Achievements.
- **Varlamore:** Amoxliatl Combat Achievements; Hueycoatl Combat Achievements; Perilous Moons Combat Achievements; Vardorvis Combat Achievements; Colosseum Combat Achievements; Doom of Mokhaiotl Combat achievements.

### Minigames (44)

Only Giants' Foundry and the Gauntlet exist.

- **Karamja:** Find a Gout Tuber.
- **Asgarnia:** Complete a Game of Novice Pest Control; Complete a Game of Intermediate Pest Control; Complete a Game of Veteran Pest Control.
- **Kandarin:** Complete a Fishing Trawler Game; Get 250 Target points; Score a Goal in Gnomeball; Win a Game of Castle Wars; Get 750 Target points; Get 1000 Target points; Reach Level 5 in Any Barbarian Assault Role.
- **Morytania:** Complete an Easy Temple Trek; Achieve 100% Shades of Mort'Ton Sanctity; Complete a Hard Temple Trek; Complete a Medium Temple Trek.
- **Desert:** Pick a Winter Sq'irk; Room 1 of Pyramid Plunder; Room 2 of Pyramid Plunder; Room 3 of Pyramid Plunder; Pick a Autumn Sq'irk; Pick a Spring Sq'irk; Room 4 of Pyramid Plunder; Room 5 of Pyramid Plunder; Room 6 of Pyramid Plunder; Turn in 10 Spring Sq'irkjuices to Osman; Turn in a Winter Sq'irkjuice to Osman; Pick a Summer Sq'irk; Room 7 of Pyramid Plunder; Room 8 of Pyramid Plunder; Room 8 of Pyramid Plunder 25 Times; Turn in 25 Autumn Sq'irkjuices to Osman; Turn in 50 Summer Sq'irkjuices to Osman.
- **Fremennik:** Unlock Free Use of the Blast Furnace; Blast Furnace 100 Adamantite Bars; Blast Furnace 100 Mithril Bars; Collect Miscellania Resources at Full Approval; Blast Furnace 100 Runite Bars.
- **Kourend:** Turn in 1 Library Book; Steal 1 Artefact; Steal 15 Artefacts; Turn in 10 Library Books; Create 10 Dynamite; Obtain Runite Ore at the Blast Mine; Turn in 50 Library Books.

### Hunter (38)

No Hunter skill. Also blocks parts of Friendly Forager, Woodsman and Conniving Clues.

- **General:** Catch a Baby Impling; Snare 15 Tropical Wagtails; Snare 5 Crimson Swifts; Snare a Bird; Catch 50 Implings in Puro-Puro; Catch a Butterfly; Catch a Swamp Lizard or Salamander; Snare a Bird 20 times; Catch 200 Implings in Puro-Puro; Catch a Dragon Impling; Catch 500 Chinchompas.
- **Kandarin:** Catch a Crimson Swift in the Feldip Hills; Catch a wild kebbit; Catch a Red Salamander; Trap a Spined Larupia in the Feldip Hills; Catch 150 Red Chinchompas in Kandarin.
- **Morytania:** Catch a Swamp Lizard in Morytania.
- **Desert:** Catch 30 Orange Salamanders.
- **Tirannwn:** Catch a Crystal Impling; Receive a Dragonstone Amulet from an Impling; Catch 300 Red Chinchompas in Tirannwn.
- **Fremennik:** Catch a Cerulean Twitch; Catch a Polar Kebbit; Catch a Sabre-toothed Kebbit; Catch a Snowy Knight; Trap a Sabre-toothed Kyatt.
- **Wilderness:** Catch a Black Salamander; Catch a Black Chinchompa.
- **Varlamore:** Catch a Jerboa; Catch a Pyre fox; Complete 10 Hunter Rumours; Complete 25 Hunter Rumours; Complete a Hunter Rumour; Create a Quetzal Whistle; Catch 25 Sunlight Antelopes; Catch a Moonlight moth bare-handed; Complete 50 Hunter Rumours; Catch 50 Moonlight Antelopes.

### Agility (32)

No Agility courses. Also blocks parts of Hotfoot.

- **Karamja:** Receive 30 Agility Arena Tickets With No Mistakes.
- **Asgarnia:** Complete the Falador Agility Course.
- **Kandarin:** Complete the Gnome Stronghold Agility Course; Complete the Barbarian Outpost Agility Course; Complete the Seers' Village Agility Course; Complete the Ardougne Agility Course.
- **Morytania:** Complete the Canifis Agility Course; Complete the Werewolf Agility Course; Create the long rope shortcut in Darkmeyer; Floor 1 of the Hallowed Sepulchre; Floor 2 of the Hallowed Sepulchre; Floor 3 of the Hallowed Sepulchre; Purchase a Reward From the Hallowed Sepulchre; Floor 4 of the Hallowed Sepulchre; Obtain Every Hallowed Tool; Complete the Hallowed Sepulchre in 6:30; Floor 5 of the Hallowed Sepulchre.
- **Desert:** Complete the Al Kharid Agility Course; Turn in a Pyramid Top to Simon Templeton.
- **Tirannwn:** Complete 50 laps of the Prifddinas Agility Course; Complete the Prifddinas Agility Course; Complete the Prifddinas Agility Course in 1:10.
- **Fremennik:** Cut the Swaying Tree; Complete the Penguin Agility Course; Complete 25 laps of the Rellekka Agility Course; Complete the Rellekka Agility Course.
- **Kourend:** Complete the Shayzien Basic Agility Course; Complete the Shayzien Advanced Agility Course.
- **Wilderness:** Complete the Wilderness Agility Course; Redeem 50 Wilderness Agility Tickets.
- **Varlamore:** Complete 10 laps of the Varlamore Agility Course; Jump on Yama's stepping stones 666 times.

### Farming patches and contracts (22)

Only allotments, flowers, herbs and regular trees can be grown.

- **General:** Protect Your Crops; Check a grown Fruit Tree; Fill a Bucket With Supercompost.
- **Karamja:** Check a grown Calquat Tree; Grow a spirit tree on Karamja.
- **Kandarin:** Check a grown Papaya Tree in the Gnome Stronghold; Check a grown Dragonfruit Tree in Catherby; Travel Between Your Spirit Trees.
- **Desert:** Check a grown Cactus.
- **Tirannwn:** Check a grown Papaya Tree in Lletya; Check a grown Crystal Tree; Check the health of 5 Crystal Trees.
- **Kourend:** Complete 1 Farming Contract; Complete 10 Farming Contracts; Plant 100 Golovanova Seeds; Plant an Anima Seed; Complete 50 Farming Contracts; Harvest 25 Zamorak's Grapes; Plant 100 Bologano Seeds; Plant 100 Logavano Seeds; Check a grown Redwood Tree.
- **Varlamore:** Check the health of Mahogany Tree in Marcellus's Patch.

### Fight Caves, Inferno and Jad (14)

None of the TzHaar fights are in the server.

- **Karamja:** Complete Tzhaar-Ket-Rak's first challenge; Complete Tzhaar-Ket-Rak's second challenge; Complete Tzhaar-Ket-Rak's third challenge **(pact)**; Complete Tzhaar-Ket-Rak's fifth challenge; Complete Tzhaar-Ket-Rak's fourth challenge; Complete Tzhaar-Ket-Rak's sixth challenge; Complete the Fight Caves 10 Times; Complete the Fight Caves 5 Times; Complete the Inferno 10 Times; Complete the Inferno 5 Times; Sacrifice a Fire Cape to Access the Inferno; Complete Tzhaar-Ket-Rak's Special challenge **(pact)**; Complete the Inferno 15 Times; Defeat 6,6,6 Unbound Jal-tok Jad.

### Houses and Construction (13)

No player-owned houses.

- **General:** Enter your Player Owned House; Purchase a Player Owned House; Build a Mahogany Portal; Build a Room in Your Player Owned House; Build an Oak Larder; Redecorate your player-owned house; Build a Gilded Altar; Add a Jar to a Display Case; Build a Demonic Throne.
- **Kandarin:** Move Your House to Yanille.
- **Tirannwn:** Move Your House to Prifddinas.
- **Fremennik:** Sacrifice a Dagannoth bone on a Gilded altar; Use Your Portal Nexus to Teleport to Weiss.

### Echo bosses (11)

See [Echo bosses](#echo-bosses).

- **General:** Defeat 1 unique Echo Boss **(pact)**; Defeat 2 unique Echo Bosses **(pact)**; Defeat 25 Echo Bosses; Defeat 3 unique Echo Bosses **(pact)**; Equip 2 unique Echo Items; Equip 3 unique Echo Items; Equip one unique Echo Item **(pact)**; Defeat 150 Echo Bosses; Defeat 4 unique Echo Bosses **(pact)**; Defeat 75 Echo Bosses; Equip four unique Echo Items.

### Random events (11)

Only the Genie exists.

- **General:** Complete the Evil Bob random event; Complete the Maze random event; Complete the Pillory random event; Complete the Pinball random event; Complete the Postie Pete random event; Complete the Prison Pete random event; Complete the Surprise Exam random event; Obtain a Kebab from a random event; Open the Mystery Box; Trade a herb with Jekyll; Upset the Sandwich lady.

### Chambers of Xeric and Theatre of Blood (8)

Neither raid is in the server.

- **Morytania:** Attach a Theatre of Blood ornament kit; Complete the Theatre of Blood 25 Times **(pact)**; Complete the Theatre of Blood 50 Times.
- **Kourend:** 1 Chambers of Xeric; 25 Chambers of Xeric **(pact)**; 50 Chambers of Xeric; Activate an Arcane or Dexterous Prayer Scroll; Recolour a piece of the Ancestral Robes.

### Vale Totems (8)

Not in the server.

- **Varlamore:** Step onto an Ent trail; Exchange an Ent seed with an Ent; Fully decorate a Maple totem in the Auburn Valley; Fully decorate a Willow totem in the Auburn Valley; Fully decorate an Oak totem in the Auburn Valley; Fully Decorate a Magic Totem in the Auburn Valley; Fully decorate a Yew totem in the Auburn Valley; Fully decorate a Redwood totem in the Auburn Valley.

### Forestry (7)

No Forestry events.

- **General:** Chop some Rising Roots; Complete the Flowering Bush event; Complete the Pheasant Forestry Event; Complete the Ritual Forestry Event; Complete the Struggling Sapling event; Give an Entling a haircut; Have a Leprechaun send something to the bank.

### Fortis Colosseum (4)

Not in the server.

- **Varlamore:** Complete Wave 1 of Fortis Colosseum; Complete Wave 12 of Fortis Colosseum **(pact)**; Obtain 40,000 Glory; Obtain 58,000 Glory.

### Tombs of Amascut (3)

The raid is built (`content/raids/toa`). The tasks need a requirement that adds the normal and expert varps, plus entry mode if it should count.

- **Desert:** Complete Tombs of Amascut; Complete Tombs of Amascut 25 times; Complete Tombs of Amascut 50 times.

### Sailing (1)

Sailing was disabled in this league, so this needs nothing.

- **General:** Reach Level 99 Sailing.

### Other (134)

Mostly small one-off actions, each needing its own hook, plus some that need a boss, spell or quest. The ones already looked at are under "Next candidates" in [league-tasks.md](league-tasks.md).

- **General:** Activate a prayer near an altar; Dye a cape Purple; Light a Torch; Obtain a Casket from Fishing; Sell some silk to a silk trader; Churn some butter; Get a Gem from a Gorak; Land a hoop on a stick; Scrape some Blue Dragonhide; Beat Jacky Jester; Equip an Ornament Kit Item; Offer an Unsired to the Font of Consumption.
- **Karamja:** Fill a Crate With Bananas; Fully clear a dense jungle; Sleep in Paramaya Inn; Pay Saniboch for Permanent Access.
- **Asgarnia:** Become a mushroom; Use the Falador Party room; Charge an Amulet of Glory in the Heroes' Guild; Consume a Saradomin's Light; Hang a Painting of a Watermill; Teleport with a Giantsoul amulet; Turn in 100 Mole Claws to Wyson the Gardener; Unlock a Gate in Taverley Dungeon; Defeat the Royal Titans solo **(pact)**; Defeat Awakened Whisperer; Defeat Nex Solo **(pact)**.
- **Kandarin:** Brimstail Rune Essence Mine teleport; Buy Jack's legendary rod; Drink a Poison Chalice; Get Stung By Bees; Receive a gift from Arnold; Light a Pyre Ship; Sell 20 Iron Sheets; Use a Herring on a mighty tree; Feed Longramble; Pickpocket an Elite clue from a hero; Barehand catch a Shark; Defeat Galvek again; Enhance a Trident of the Seas.
- **Morytania:** Burn 20 Pyre Logs; Feed a ghast some sweets; Have the Taxidermist stuff something for you; Smuggle some Rum; Telegrab a Bloody bracer; Create an Amulet of Blood Fury **(pact)**; Learn how to make Bloodbark; Learn how to make Swampbark; Unlock permanent boat travel with Andras.
- **Desert:** Cut a Cactus in the Kharidian Desert; Drink some of Ali's tea; Commune a Pharoah's Sceptre to the Necropolis; Create the Divine Rune pouch; Offend some bandits; Defeat Awakened Leviathan **(pact)**.
- **Tirannwn:** Ring all of the Prifddinas bells; Use an Elven Teleport Crystal; Dissect 50 Sacred Eels; Find Every Memoriam Crystal; Load a blowpipe with Rune Darts; Receive a Crystal Acorn from Pennant; Complete the Corrupted Gauntlet in 4:30; Dismantle a Zulrah scale unique; Dissect 250 Sacred Eels; Load a blowpipe with Dragon Darts; Use a prayer altar to restore 90 prayer in Prifddinas **(pact)**.
- **Fremennik:** Deposit an Item Using Peer the Seer; Switch to the Lunar Spellbook; Loot a Lyre; Steal a Cow bell in Rellekka; Use Some Icy Basalt to Teleport to Weiss; Cast Fertile Soil; Cast Moonclan Teleport; Cast Spellbook Swap; Create a Catherby Teleport Tablet; Defeat the Dagannoth Kings Without Leaving; Trade with Bardur; Defeat Vorkath 5 Times Without Special Damage **(pact)**; Create the Saturated Heart; Defeat Vorkath 15 Times Without Leaving.
- **Kourend:** Drink a LizardKicker; Enter Level 3 of the Chasm of Fire; Repair a Fishing Crane; Create 100 Juniper Charcoal; Dig 25 Saltpetre; Inferior Demonslaying; Offer an egg to a shrine; Restore 14 Prayer points in Hosidius; Smelt a mithril bar in a volcanic fissure; Blow the Soulflame Horn; Create the Silklined herb sack.
- **Wilderness:** Enter the Wilderness God Wars Dungeon; Open a Looting Bag; Order a Drink at The Old Nite; Cast Claws of Guthix; Cast Flames of Zamorak; Cast Saradomin Strike; Destroy the one ring to rule them all; Enter the Deep Wilderness Dungeon; Use the Abyss; Fully charge a Bracelet of Ethereum; Use a teleport anchoring scroll; Complete the Elite Wilderness Diary; Defeat the Corporeal Beast 150 Times; Defeat the Corporeal Beast 250 Times; Imbue a God Cape **(pact)**; Loot a dragonstone from the Rogues Castle; Obtain Every Revenant Weapon.
- **Varlamore:** Admire some beautiful scenery; Drink a cup of tea in Auburn Valley; Drink from a bird bath; Drink some moon-lite; Exit Civitas via the secret passage; Give Oli some Stew; Inspect a green flame; Milk a Buffalo; Scatter some Ashes in Yama's lair; Shear an Alpaca; Travel in Achilka's boat; Trim your beard in Cam Torum; Activate all Statues of Ates; Activate the Statue of Ates; Break down 10 calcified deposits; Build a Quetzal Landing Site; Bury some Wyrm Bones near a Wyrm skeleton; Enter a dark cave in Varlamore; Fill a Grape Barrel for the Foreman; Fish a House Key; Pay an Urchin for Information; Steal 100 Valuables; Steal 25 Valuables; Teleport to Cam Torum using a Calcified Moth; Build all Quetzal landing sites; Steal a Blessed Bone Statuette.

## Tasks with a definition that may not be completable

129 tasks have a definition but depend on content that is missing or thin. Matched by task name and not
tested one by one. Many of these bosses do spawn, so some kill tasks may work against a boss that
only uses basic attacks.

### Diaries (35)

- **Karamja:** Complete the Easy Karamja Diary; Complete the Medium Karamja Diary; Complete the Hard Karamja Diary; Complete the Elite Karamja Diary.
- **Asgarnia:** Complete the Easy Falador Diary; Complete the Medium Falador Diary; Complete the Hard Falador Diary; Complete the Elite Falador Diary.
- **Kandarin:** Complete the Easy Ardougne Diary; Complete the Easy Kandarin Diary; Complete the Medium Ardougne Diary; Complete the Medium Kandarin Diary; Complete the Hard Ardougne Diary; Complete the Hard Kandarin Diary; Complete the Elite Ardougne Diary; Complete the Elite Kandarin Diary.
- **Morytania:** Complete the Easy Morytania Diary; Complete the Medium Morytania Diary; Complete the Hard Morytania Diary; Complete the Elite Morytania Diary.
- **Desert:** Complete the Easy Desert Diary; Complete the Medium Desert Diary; Complete the Hard Desert Diary; Complete the Elite Desert Diary.
- **Fremennik:** Complete the Easy Fremennik Diary; Complete the Medium Fremennik Diary; Complete the Hard Fremennik Diary; Complete the Elite Fremennik Diary.
- **Kourend:** Kourend and Kebos Easy Diary Tasks; Kourend and Kebos Medium Diary Tasks; Kourend and Kebos Hard Diary Tasks; Kourend and Kebos Elite Diary Tasks.
- **Wilderness:** Complete the Easy Wilderness Diary; Complete the Medium Wilderness Diary; Complete the Hard Wilderness Diary.

### Bosses with no scripted fight (61)

- **General:** Defeat the Abyssal Sire; Defeat the Abyssal Sire 150 Times; Defeat the Abyssal Sire 300 Times; Defeat the Abyssal Sire 50 Times.
- **Asgarnia:** Defeat the Giant Mole; Defeat the Giant Mole 150 Times; Defeat the Giant Mole 50 Times; Defeat the Royal Titans; Defeat the Royal Titans 50 times; Defeat Cerberus; Defeat Cerberus 150 times; Defeat Cerberus 50 times; Defeat Cerberus 300 times; Equip all of the Cerberus Boots.
- **Kandarin:** Defeat the Thermonuclear Smoke Devil.
- **Morytania:** Defeat The Nightmare; Defeat The Nightmare 25 times; Defeat the Grotesque Guardians; Defeat the Grotesque Guardians 150 Times; Defeat the Grotesque Guardians 50 Times; Equip a Nightmare Staff; Defeat Phosani's Nightmare; Defeat The Nightmare 150 times; Defeat The Nightmare 50 times; Equip a Nightmare Staff With an Orb.
- **Desert:** Defeat the Kalphite Queen; Defeat the Kalphite Queen 150 Times; Defeat the Kalphite Queen 50 Times.
- **Tirannwn:** Defeat Zalcano; Defeat Zalcano 50 Times; Defeat Zulrah; Defeat Zulrah 50 Times; Defeat Zalcano 100 Times; Defeat Zulrah 150 Times; Defeat Zulrah 300 Times; Obtain a Zalcano Shard.
- **Fremennik:** Defeat Each Dagannoth King 150 Times; Defeat Each Dagannoth King 50 Times; Defeat Vorkath; Defeat Vorkath 150 Times; Defeat Vorkath 50 Times; Defeat Each Dagannoth King 300 Times; Defeat Vorkath 300 Times; Equip Every Dagannoth King Ring.
- **Kourend:** Defeat Sarachnis 1 Time; Defeat Sarachnis 50 Times; Defeat Sarachnis 150 Times; Defeat Sarachnis 300 Times; Defeat Skotizo 1 Time; Defeat the Alchemical Hydra 1 Time; Defeat the Alchemical Hydra 150 Times; Defeat the Alchemical Hydra 50 Times; Defeat the Mimic 1 Time; Defeat the Mimic 5 Times; Defeat the Alchemical Hydra 300 Times.
- **Wilderness:** Defeat the Corporeal Beast; Defeat the Corporeal Beast 50 Times.
- **Varlamore:** Defeat Hueycoatl 1 Time; Equip a piece of Hueycoatl armour; Defeat Hueycoatl 50 Times; Equip full Hueycoatl armour.

### Items from raids or fights that are not in the server (13)

- **General:** Equip a Scythe of Vitur; Equip a Twisted Bow.
- **Karamja:** Equip a Fire Cape; Equip an Infernal Cape.
- **Asgarnia:** Equip some Holy Moleys.
- **Kourend:** Equip a Dragon Hunter Crossbow; Equip a Dragon Hunter Lance; Equip a full set of Ancestral; Equip any Ancestral piece.
- **Varlamore:** Equip Echo Boots; Equip a piece of Sunfire Fanatic; Equip full Sunfire Fanatic; Equip Blessed Dizana's Quiver.

### Minigames (11)

- **Karamja:** Receive an Agility Arena Ticket.
- **Desert:** Defeat Tempoross 1 time; Defeat Tempoross 10 times; Guardians of the Rift 1 Rift closed; Guardians of the Rift 10 Rifts closed; Defeat Tempoross 25 times; Guardians of the Rift 25 Rifts closed.
- **Kourend:** Defeat the Wintertodt 1 time; Defeat the Wintertodt 10 times; Defeat the Wintertodt 25 times; Defeat the Wintertodt 50 times.

### Agility and Hunter levels, XP and outfits (9)

- **General:** Obtain 25 Million Agility XP; Obtain 25 Million Hunter XP; Obtain 35 Million Agility XP; Obtain 35 Million Hunter XP; Obtain 50 Million Agility XP; Obtain 50 Million Hunter XP; Reach Level 99 Agility; Reach Level 99 Hunter.
- **Varlamore:** Equip full Guild Hunter Outfit.

## Suggested order

1. Quick wins: faster farming, starting levels, component drops, the Tombs of Amascut tasks and the
   simpler one-off tasks.
2. Echo bosses, starting with Amoxliatl, King Black Dragon and Corrupted Hunllef, whose normal
   fights exist.
3. Hunter and Agility, which unblock the most tasks after Combat Achievements and most of the relic
   gaps.
4. Combat Achievements. Many wait for their boss.
5. Missing bosses, Hueycoatl first: it is in the starting region and gives a pact tree reset.
