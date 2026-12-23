# Changes on this branch

What `feat/leagues` adds on top of `main`, for Leagues 6 (Demonic Pacts). Per-feature caveats and
remaining gaps are in the docs linked from each section. Everything still missing from the league is
listed in [docs/leagues/demonic-pacts/LEAGUES_PROGRESS.md](docs/leagues/demonic-pacts/LEAGUES_PROGRESS.md).

## Starting point

The branch was started from a-thoren's `feat/leagues-tasks`. That work, not ours, supplies the
base: task completion and most task triggers, the task, relic, area unlock and pact menus, region
locks on teleports, the tutorial, home teleport and the relic tier passives. Everything below was
added after it. `main` has been merged in twice since.

## Relics

Details: [docs/leagues/demonic-pacts/league-relics.md](docs/leagues/demonic-pacts/league-relics.md)

| Tier | Added |
|---|---|
| 1 | Endless Harvest, Barbarian Gathering, Abundance |
| 2 | Hotfoot, Friendly Forager, Woodsman |
| 3 | Bank Heist, Evil Eye, Map of Alacrity, with working teleports |
| 4 | Transmute, Conniving Clues, Butler's Bell |
| 5 | Nature's Accord (with fairy mushroom teleports), Larcenist, Soul Harvest |
| 6 | Grimoire, Eternal Sustenance, Culling Spree |
| 7 | Flow State, Reloaded |
| 8 | Executioner, Flask of Fervour, Minion |

- Added the Leagues Tutor in Yama's Lair, who explains the league, replaces lost relic items, opens
  the pet and reward windows and toggles vial smashing.
- Added Yama, the Sage, the guards, scholars, butler and imps to the lair, with dialogue.
- Fixed tier 8 relics not being pickable, and relics picked through Reloaded not showing as
  unlocked.

## Tasks

Details: [docs/leagues/demonic-pacts/league-tasks.md](docs/leagues/demonic-pacts/league-tasks.md)

- Added tasks for kills, equipment, fletching, farming, potions, food and one-off activities. Of
  1,594 Demonic Pacts tasks, 349 still have no definition.
- Added counters for "do this N times" tasks. Jagex's own varbit is used where one fits, otherwise
  ours.
- Added an `activity` trigger for one-off actions such as a haircut or the shot put, and farming
  triggers for planting, checking and harvesting. Most new tasks are plain TOML as a result.
- Grouped the task files by area, and stopped the Kandarin area overlapping Karamja.

## League rules

Details: [docs/leagues/demonic-pacts/league-rules.md](docs/leagues/demonic-pacts/league-rules.md)

- Crops grow five times faster, and players start with 3 Herblore and 5 Runecraft.
- Boss components drop as the item they make, such as an ultor ring instead of its vestige. The
  component still fills its collection log slot.
- Shops never run out of their own stock, and clue steps and Slayer tasks stay in unlocked regions.
- Slayer masters sell the protective shields, several shops have extra stock, and the Leagues Tutor
  sells max capes.
- Tombs of Amascut uniques are shared with the party, and raids at 500+ are harder.
- The scythe of vitur charges with blood runes alone, cows and hill giants respawn faster, Nex drops
  more nihil shards, and Giants' Foundry points are multiplied.
- Any Desert Treasure II boss can drop any Soulreaper axe piece, without repeats until all four are
  held.

## Demonic Pacts

Details: [docs/leagues/demonic-pacts/league-pacts.md](docs/leagues/demonic-pacts/league-pacts.md)

Unlocking a pact now changes combat:

- **Attack:** accuracy, speed, range, damage, minimum hits, prayer penetration, and saving runes,
  ammo, charges and special energy.
- **Regenerate:** saved runes and charges heal, restore prayer, or boost Magic, Defence or the next
  spell.
- **Extra hits:** ranged echoes, light weapon double hits, Blindbag, thrown second target, fire
  burn and bounce.
- **Defence:** Thorns, reflect, healing off a block, permanent Defence levels.

The tree can be reset, with two free resets per player.

## New content outside leagues

Built because league tasks need it, but it works on every world type.

- **Revenants:** drop tables for all 11, Larran's keys and Slayer's enchantments from Krystilia tasks,
  the ether weapons with charging and their webweaver and ursine upgrades, and the bracelet of
  ethereum. The Revenant Caves now count as Wilderness for deaths and looting bags.
- **Scythe of vitur:** charging, checking and uncharging, including at the Vyre well.
- **Recipes:** malediction and odium wards, Voidwaker, brimstone ring, blessed spirit shield,
  dragonfire shield and ward, Neitiznot faceguard, cursed phalanx, Fremennik armour, amulet of blood
  fury, divine rune pouch, saturated heart, and dyeing capes in every colour.
- **Magic:** Claws of Guthix, Flames of Zamorak and Saradomin Strike.
- **Skilling:** sacred eels at Zul-Andra, breaking down calcified deposits, calcified moth teleports,
  the Piscatoris metal press, milking buffalo and shearing alpacas.
- **People:** Arnold Lydspor, Brimstail, Longramble, Franklin Caranos, Grandpa Jack and the silk
  merchants. Wyson trades nests for mole parts, and Peer the Seer tells fortunes and takes deposits.
- **Shops:** Skulgrimen's shop, the Fortis Silk Stall, the two Fortis pubs and The Cloak and Stagger,
  which also sell Moon-lite and Lizardkicker.

## Fixes outside leagues

- Amoxliatl and the Thermonuclear smoke devil add to the kill counts the collection log reads.
  Earlier kills are carried over at login.
- Added the Astral altar's spellbook swap, the Fortis bird baths and the two Hosidius altars.
- An npc finished off by burn damage raised an error and never published its kill event.
- Corporeal Beast kills were not counted.
- Cellar stairs outside Falador, including the Deep Wilderness Dungeon, did nothing.
- Stepping stones and pillars over water or gaps said "I can't reach that!". The Shilo Village
  river, Chaos Temple, Revenant Caves, Lava Maze and Lava Dragon Isle ones now work.
- The Taverley Dungeon gate opened without a dusty key. Velrak now hands one out, and his cell door,
  which did nothing before, opens with the jailer's key.
- The Tai Bwo Wannai hardwood grove did not charge its 100 trading sticks.
- The end pieces of the Isafdar tripwires did nothing when clicked.
- Closing the charter ship map stopped the chat box taking typed text until relogging.
- Port Piscarilius, Land's End, Civitas illa Fortis, Aldarin and Sunset Coast had no charter crew,
  so nobody could sail from them.
- With quests assumed done, the charter map still hid Port Tyras, Prifddinas, Port Phasmatys, Mos
  Le'Harmless and the Ship Yard, because the client checks quest progress itself.
- The herb sack did nothing. It now fills, checks, empties, collects herbs while open and takes the
  silk upgrade.
- Empty vials are smashed when that setting is on.
- Four `FletchingTransactionTest` tests failed because of mistakes in the tests.
- The amulet of chemistry did not turn a 3-dose strength potion into a 4-dose one.

## Shared code changed

These run on every world type, so they matter most in review.

- New player events for skilling products, attempts and activities, plus `PlayerHitEvents.Land`,
  which can turn a hit into a 0 as it lands.
- The combat formulas read worn and prayer pacts through `CombatPacts`, which does nothing while
  the pact varbits are 0.
- Map transports use a new `TeleportType.Shortcut`, so Wilderness level limits, teleport blocks and
  the special attack delay no longer stop ladders and shortcuts. Locked league regions still do.
- `PlayerObjTakePrepareEvent` lets a container such as the herb sack take a ground pickup before it
  reaches the inventory.
- `PlayerTravelEvent` fires when a shortcut, vehicle or teleport item gets a player somewhere.
- Auto pickpocketing and stall theft repeat one tick slower than before and can be interrupted.

## Region locks

Details: [docs/leagues/demonic-pacts/league-regions.md](docs/leagues/demonic-pacts/league-regions.md)

- Region bounds redrawn from the wiki: every dungeon with npcs or transports is covered, and
  wrongly placed surface areas (Entrana, Trollheim, Piscatoris, Musa Point and others) are fixed.
- Walking or running into a locked region now stops at the border.
- Dying, and leaving Death's Office, goes to the league's home when Lumbridge is locked.
- `gameplay.leagues.all-regions-unlocked` opens every region to everyone. Off by default.
- The Al Kharid toll gate no longer charges a player it will not let through.
- For other content: `PlayerStepValidateEvent` can refuse a step, and a `PlayerRespawnHook` can be
  marked as a fallback.

## Known problems

- Other doors and shortcuts that need an item in the live game still open for free.
