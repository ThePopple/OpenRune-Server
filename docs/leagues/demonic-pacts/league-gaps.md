# Demonic Pacts gaps

League rules, drops and echo bosses that Demonic Pacts still lacks here, from comparing the wiki's
[league pages](https://oldschool.runescape.wiki/w/Demonic_Pacts_League) with the code on 2026-12-22.
When a gap is closed, delete its line; for an echo boss, change `No` in the Built column to `Yes`.

[LEAGUES_PROGRESS.md](LEAGUES_PROGRESS.md) shows this next to relics, pacts, regions and every
unfinished task. It is generated from this page, the other league pages and the task files.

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

| Region | Echo boss | Built | Normal fight here | Gear |
|---|---|---|---|---|
| Varlamore | Amoxliatl | No | Yes | Infernal tecpatl |
| Wilderness | King Black Dragon | No | Yes | King's barrage |
| Tirannwn | Corrupted Hunllef | No | Yes | Crystal blessing |
| Asgarnia | Cerberus | No | No | Fang of the hound |
| Desert | Kalphite Queen | No | No | Drygore blowpipe |
| Fremennik | Dagannoth Kings | No | No | V's helm |
| Kandarin | Thermonuclear smoke devil | No | No | Shadowflame quadrant, Devil's element |
| Kourend | Hespori | No | No | Nature's recurve |
| Morytania | Grotesque Guardians | No | No | Lithic sceptre |

## Suggested order

1. Quick wins: faster farming, starting levels, component drops, the Tombs of Amascut tasks and the
   simpler one-off tasks.
2. Echo bosses, starting with Amoxliatl, King Black Dragon and Corrupted Hunllef, whose normal
   fights exist.
3. Hunter and Agility, which unblock the most tasks after Combat Achievements and most of the relic
   gaps.
4. Combat Achievements. Many wait for their boss.
5. Missing bosses, Hueycoatl first: it is in the starting region and gives a pact tree reset.
