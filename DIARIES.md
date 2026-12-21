# Achievement diaries

All 12 diaries and their 492 tasks are in `content/other/achievement-diaries`. The journal list,
journal pages, task tracking, taskmasters, rewards and lamps are in place. 313 tasks have a
trigger and content behind them, 22 have a trigger but wait on missing content, and 157
are only listed.

Falador Elite is the only tier whose tasks should all be doable today, and its reward still needs the
three tiers before it. Tasks that cannot be done are not skipped when working out completion, so every
other tier needs the admin command to finish.

## Status

"Working" means the trigger is written and the server has the content it needs. The tracking code is
tested. The journal, `::diary`, reward upgrades, lamps and three easy tasks (Hans, the combat training
camp, five bananas) were also checked in a client; the other tasks have not been played through.

| Area | Tasks | Working | Waiting on content | Not wired |
|---|---|---|---|---|
| Karamja | 44 | 32 | 4 | 8 |
| Ardougne | 42 | 25 | 0 | 17 |
| Falador | 42 | 34 | 1 | 7 |
| Fremennik | 34 | 21 | 1 | 12 |
| Kandarin | 43 | 24 | 4 | 15 |
| Desert | 39 | 19 | 1 | 19 |
| Lumbridge & Draynor | 41 | 30 | 2 | 9 |
| Morytania | 38 | 22 | 2 | 14 |
| Varrock | 42 | 32 | 1 | 9 |
| Wilderness | 40 | 30 | 4 | 6 |
| Western Provinces | 44 | 22 | 1 | 21 |
| Kourend & Kebos | 43 | 22 | 1 | 20 |
| **Total** | **492** | **313** | **22** | **157** |

## How it works

- `src/main/resources/diaries/<area>.toml` holds each area's tiers and tasks. A `[[tier.task.step]]`
  names a trigger (`kill`, `product`, `enter`, `spell`, ...) and its limits: items, npcs, map boxes,
  counts, worn items, levels. A task without steps is listed but never completes. `StepToml` in
  `DiaryToml.kt` documents every field.
- Progress uses Jagex's own variables: a bit per task (`<area>_achievement_diary`, positions taken
  from the Quest Helper plugin), `<area>_<tier>_count`, `<area>_diary_<tier>_complete` and
  `<area>_<tier>_reward`. Content that already reads the completion flags works without changes.
- Tasks with several steps or a running count keep them in our own variables, in the module's `pack`.
- Taskmasters give a tier's item and lamp once, in tier order. A higher tier replaces the lower one,
  wherever it is kept, and the current item is given again for free if lost.
- `::diary <area 0-11> <easy|medium|hard|elite>` completes a tier, for admins. Area numbers are the
  `id` in each file (Karamja 0, Varrock 8, ...).

## Known gaps

- Reward perks are not added. Only content that already read the completion flags reacts to them.
- Quest requirements are not checked by the diaries themselves.
- "Collect" tasks count any gain of the item in the right place, including picking up your own drop
  or a trade. Withdrawing from a bank does not count.
- "From scratch" tasks check the steps were done in order and in the area, not that the same item
  went through each step.
- Slayer tasks count on talking to the master while holding one of their assignments, even an older
  one.
- Taskmaster dialogue is a short stand-in, except Sir Rebral, who kept his own.
- Mikasi (Lumbridge) was added to the map at the spot the wiki gives.

## Waiting on content

These start working once the spell, recipe or npc exists.

| Area | Tier | Task |
|---|---|---|
| Karamja | Medium | Cook a spider on a stick |
| Karamja | Hard | Kill a Ket-Zek in the Fight Caves |
| Karamja | Hard | Collect 5 palm leaves |
| Karamja | Elite | Create an antivenom potion whilst standing in the horse shoe mine |
| Falador | Easy | Smith some Blurite Limbs on Doric's anvil |
| Fremennik | Hard | Teleport to Waterbirth Island |
| Kandarin | Hard | Charge a Water Orb |
| Kandarin | Hard | Smith an Adamant spear at Otto's Grotto |
| Kandarin | Elite | Smith a Rune Hasta at Otto's Grotto |
| Kandarin | Elite | Teleport to Catherby |
| Desert | Hard | Refill your waterskins in the Desert using Lunar magic |
| Lumbridge & Draynor | Hard | Cast Bones to Peaches in Al Kharid palace |
| Lumbridge & Draynor | Hard | Craft, string and enchant an Amulet of Power in Lumbridge |
| Morytania | Easy | Cook a thin Snail on the Port Phasmatys range |
| Morytania | Medium | Mix a Guthix Balance potion while in Morytania |
| Varrock | Elite | Use Lunar magic to make 20 mahogany planks at the Lumberyard |
| Wilderness | Medium | Charge an Earth Orb |
| Wilderness | Medium | Smith a Golden helmet in the Resource Area |
| Wilderness | Hard | Charge an Air Orb |
| Wilderness | Elite | Kill Callisto, Venenatis & Vet'ion |
| Western Provinces | Hard | Kill Zulrah |
| Kourend & Kebos | Easy | Kill a Sandcrab |

## Not wired

Mostly Agility courses, Hunter, houses, minigames, and npc services or dialogue the server lacks.

### Karamja

- **Easy:** Attempt the TzHaar Fight Pits or Fight Cave.
- **Medium:** Claim a ticket from the Agility Arena in Brimhaven; Earn 100% favour in the village of Tai Bwo Wannai; Exchange gems for a machete; Trap a horned graahk; Charter a ship from the shipyard in the far east of Karamja.
- **Hard:** Become the Champion of the Fight Pits; Be assigned a Slayer task by the Slayer Master in Shilo Village.

### Ardougne

- **Easy:** Have Wizard Cromperty teleport you to the Rune Essence mine; Sell Silk to Silk trader in Ardougne for 60 coins each; Go out fishing on the Fishing Trawler; Have Tindel Marchant identify a Rusted Sword for you; View Aleck's Hunter Emporium in Yanille.
- **Medium:** Travel to Castlewars by Hot Air Balloon; Claim buckets of sand from Bert in Yanille; Kill a swordchick in the Tower of Life.
- **Hard:** Recharge some Jewellery at the Totem in the Legends Guild; Have a zookeeper put you in Ardougne Zoo's monkey cage; Catch a Red Salamander; Enter your POH from Yanille.
- **Elite:** Catch a Manta ray in the Fishing Trawler and cook it in Port Khazard; Make a rune crossbow yourself from scratch within Witchaven or Yanille; Imbue a Salve amulet at Nightmare Zone, or equip a Salve amulet that was imbued there; Complete a lap of Ardougne's rooftop agility course; Cast Ice Barrage on another player within Castle Wars.

### Falador

- **Easy:** Find out what your family crest is from Sir Renitee; Claim a security book from the Security guard at Port Sarim jail.
- **Medium:** Place a Scarecrow in the Falador farm flower patch; Pray at the Altar of Guthix in Taverley whilst wearing full Initiate.
- **Hard:** Change your family crest to the Saradomin symbol; Complete a lap of the Falador rooftop agility course; Crack a wall safe within Rogues' Den.

### Fremennik

- **Easy:** Catch a Cerulean twitch; Change your boots at Yrsa's Shoe Store; Browse the Stonemasons shop.
- **Medium:** Travel to the Snowy Hunter Area via Eagle; Catch a Snowy knight; Pick up your Pet Rock from your POH Menagerie; Visit the Lighthouse from Waterbirth island.
- **Hard:** Catch a Sabre-toothed Kyatt; Craft a Neitiznot shield on Neitiznot; Obtain 100% support from your kingdom subjects; Obtain the Blast Furnace Foreman's permission to use the Blast Furnace for free.
- **Elite:** Complete a lap of the Rellekka agility course.

### Kandarin

- **Easy:** Buy a candle from the Chandler in Catherby; Play the Organ in Seers' church; Have Galahad make you a cup of tea; Get a pet fish from Harry in Catherby; Buy a Stew from the Seers' pub; Speak to Sherlock.
- **Medium:** Complete a lap of the Barbarian agility course; Use the grapple shortcut to get from the water obelisk to Catherby shore; Create a Mind helmet; Complete a wave of Barbarian Assault.
- **Hard:** Complete a lap of the Seers' Village agility course; Purchase and equip a granite body from Barbarian Assault; Have the Seers' estate agent decorate your house with Fancy Stone.
- **Elite:** Read the Blackboard at Barbarian Assault after reaching level 5 in every role; Construct a Pyre ship from Magic Logs.

### Desert

- **Easy:** Catch a Golden Warbler; Have the Nardah Herbalist clean a Herb for you; Sell some artefacts to Simon Templeton; Open the Sarcophagus in the first room of Pyramid Plunder; Cut a desert cactus open to fill a waterskin; Travel from the Shantay Pass to Pollnivneach by Magic Carpet.
- **Medium:** Climb to the summit of the Agility Pyramid; Catch an Orange Salamander; Steal a feather from the Desert Phoenix; Travel to Uzer via Magic Carpet; Travel to the Desert via Eagle; Pray at the Elidinis statuette in Nardah; Teleport to Enakhra's Temple with the Camulet; Teleport to Pollnivneach with a redirected teleport to house tablet.
- **Hard:** Knock out and pickpocket a Menaphite Thug; Complete a lap of the Pollnivneach agility course.
- **Elite:** Speak to the KQ head in your POH; Steal from the Grand Gold Chest in the final room of Pyramid Plunder; Restore at least 85 Prayer points when praying at the Altar in Sophanem.

### Lumbridge & Draynor

- **Easy:** Complete a lap of the Draynor Village agility course.
- **Medium:** Complete a lap of the Al Kharid agility course; Purchase an upgraded device from Ava; Catch an Essence or Eclectic impling in Puro-Puro.
- **Hard:** Travel from Lumbridge to Edgeville on a Waka Canoe; Collect at least 100 Tears of Guthix in one visit; Take the train from Dorgesh-Kaan to Keldagrim; Purchase some Barrows gloves from the Lumbridge bank chest.
- **Elite:** Grapple across a pylon on the Dorgesh-Kaan Agility Course.

### Morytania

- **Easy:** Craft any Snelm from scratch in Morytania; Place a Scarecrow in the Morytania flower patch; Kill a werewolf in its human form using the Wolfbane Dagger; Restore your prayer points at the nature altar.
- **Medium:** Catch a swamp lizard; Complete a lap of the Canifis agility course; Complete a game of trouble brewing.
- **Hard:** Enter the Kharyrll Portal in your POH; Complete a temple trek with a hard companion; Pray at the Altar of Nature with Piety activated.
- **Elite:** Catch a shark in Burgh de Rott with your bare hands; Cremate any Shade remains on a Magic or Redwood pyre; Fertilize the Morytania herb patch using Lunar Magic; Loot the Barrows chest while wearing any complete barrows set.

### Varrock

- **Easy:** Buy a newspaper; Give a dog a bone!.
- **Medium:** Select a colour for your kitten; Pick a White tree fruit; Use the balloon to travel from Varrock; Complete a lap of the Varrock Agility course.
- **Hard:** Trade furs with the Fancy Dress Seller for a spottier cape and equip it; Make a Waka canoe near Edgeville; Have the Varrock estate agent decorate your house with Fancy Stone.

### Wilderness

- **Easy:** Restore some prayer points at the demonic ruins; Have the Mage of Zamorak teleport you to the Abyss.
- **Medium:** Chop some yew logs from a fallen Ent; Complete a lap of the Wilderness Agility course.
- **Hard:** Cast any of the 3 God spells against another player in the Wilderness; Catch a Black Salamander in the Wilderness.

### Western Provinces

- **Easy:** Catch a Copper Longtail; Complete a novice game of Pest Control; Complete a lap of the Gnome agility course; Score a goal in a Gnomeball match; Claim any Chompy bird hat from Rantz; Teleport to Pest Control using the Minigame Teleport; Have Brimstail teleport you to the Essence Mine.
- **Medium:** Trap a Spined Larupia; Complete an intermediate game of Pest Control; Claim a Chompy bird hat from Rantz after registering at least 125 kills; Travel from Eagles' Peak to the Feldip Hills by Eagle; Make a Chocolate Bomb at the Grand Tree; Complete a delivery for the Gnome Restaurant; Turn your small crystal seed into a Crystal saw.
- **Hard:** Complete a Veteran game of Pest Control; Catch a Dashing Kebbit; Complete a lap of the Ape Atoll agility course; Claim a Chompy bird hat from Rantz after registering at least 300 kills; Build an Isafdar painting in your POH Quest hall.
- **Elite:** Have Prissy Scilla protect your Magic tree; Claim a Chompy bird hat from Rantz after registering at least 1,000 kills.

### Kourend & Kebos

- **Easy:** Hand in a book at the Arceuus Library; Browse the Warrens General Store; Pray at the Altar in Kourend Castle; Dig up some Saltpetre; Enter your Player Owned House from Hosidius; Do a lap of either tier of the Shayzien Agility Course.
- **Medium:** Use Kharedst's memoirs to teleport to all five cities in Great Kourend; Switch to the Necromancy Spellbook at Tyss; Repair a Piscarilius crane; Deliver some intelligence to Captain Ginea; Catch a Bluegill on Molch Island; Subdue the Wintertodt; Catch a Chinchompa in the Kourend Woodland.
- **Hard:** Plant some Logavano seeds at the Tithe Farm; Teleport to Xeric's Heart using Xeric's Talisman; Deliver an artefact to Captain Khaled; Cast Monster Examine on a Troll south of Mount Quidamortem.
- **Elite:** Create an Ape Atoll teleport tablet; Complete a Raid in the Chambers of Xeric; Create your own Battlestaff from scratch within the Farming Guild.
