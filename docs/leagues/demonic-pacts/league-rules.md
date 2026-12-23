# League rules

Rules that apply to every league player here, whatever relics or pacts they pick. Rules still missing
are in [league-gaps.md](league-gaps.md).

| Rule | How it works | Where |
|---|---|---|
| Crops grow 5x faster | Growth ticks every minute instead of every five, from the start of the league. A higher `farming-growth-rate` in `game.yml` wins | `farming_rate` in `dbtable.league_relic_passive`, set by `LeagueRelicPassivesScript` |
| Start with 3 Herblore and 5 Runecraft | Checked at every login. Raises lower levels, never lowers higher ones | `LeagueWorldScript` |
| Bosses drop finished items | A component is swapped for the item it makes as the loot is handed out. Drop rates do not change | `enum.league_finished_drops`, `LeagueDropsScript` |
| Any Desert Treasure II boss drops any Soulreaper axe piece | Picks a piece missing from the inventory and bank. With all four held, any piece can drop | `LeagueDropsScript` |
| Shop stock does not run out | Covers what a shop normally stocks. Items players sold to it still run out, so nothing can be copied | `LeagueShopsScript` |
| Clue steps stay in unlocked regions | A step in a locked region is swapped for a reachable one of the same tier. For key steps, both the key and the lock must be reachable | `LeagueClueStepsScript` |
| Slayer tasks stay in unlocked regions | A task or boss is only assigned if its monsters are spawned in an unlocked region, Zanaris or the Abyssal Area. Konar only picks areas that pass, and Krystilia needs the Wilderness | `LeagueSlayerTasksScript`, `enum.league_slayer_boss_regions` |
| Tombs of Amascut uniques are shared | When the raid rolls a unique, every player gets one, each with their own roll of which. The twisted bow and scythe of vitur can drop too | `ToaLootRoller`, `ToaChestTables` |
| Extra shop stock | Anti-dragon, mirror and elemental shields at every Slayer master, and additions to the Fortis, Tal Teklan, Sunset Coast and East Ardougne shops | Shop pack configs, league-only |
| The Leagues Tutor sells max capes | The Combat Achievement rewards he also pays on the live league are not built | `MaxCapeSale` |
| Scythe of Vitur charges with 2 blood runes per charge | Works anywhere. The main game needs 200 runes and a vial of blood per 100 charges at the Vyre well | `ScytheOfViturCharging` |
| Cows and hill giants respawn faster | Half the usual time | `league_fast_respawns.toml`, `LeagueFastRespawnHook` |
| Nex drops more nihil shards | Twice as many | `LeagueDropsScript` |
| Minigame points x4, then x8 from tier 4 | Only Giants' Foundry has points here | `minigame_point_multiplier` in `dbtable.league_relic_passive` |
| Tombs of Amascut at 500+ is harder | 25% more damage taken, and enemies have 25% more Defence and 50% more Hitpoints | `ToaRaid`, `ToaCombatant` |

## Finished drops

| Component | Drops as |
|---|---|
| Black tourmaline core | Guardian boots |
| Araxyte fang | Amulet of rancour |
| Hydra's claw, leather, tail | Dragon hunter lance, ferocious gloves, bonecrusher necklace |
| Eternal crystal | Eternal boots |
| Ancient icon | Ancient sceptre |
| Magic fang | Uncharged toxic trident |
| Venator, bellator, ultor, magus vestige | The matching ring |
| Mokhaiotl cloth | Confliction gauntlets |
| Vorkath's head | Ava's assembler |
| Broken dragon hasta (brimstone chest) | Dragon hasta |

## Caveats

- Checked in a client: Slayer shields and tasks, the max cape, shop stock, scythe charging, respawns
  and Foundry points. The Tombs of Amascut rules, finished drops and Nex shards are not.
- The respawn time, which monsters it covers, and the nihil shard multiplier are guesses. The wiki
  gives no numbers.
- Swaps for bosses without a fight here, such as Vorkath, Cerberus and the Alchemical Hydra, do
  nothing until the fight exists.
- The component still fills its collection log slot. For Doom of Mokhaiotl that happens when the loot
  is claimed.
- The live league only says "most" shops have endless stock. Here it is every shop using the standard
  shop code. Buying several at once still raises the price as it would in the main game.
- A clue step with no set location is always allowed. If a tier has no reachable step, the locked one
  is kept.
- Tombs of Amascut: the twisted bow and scythe are as common as Tumeken's shadow, which is a guess. The
  wiki's pages disagree on whether shared uniques need raid level 500; here they do not. A party with
  anyone not in a league uses the main-game rules.
- A Slayer master with nothing reachable to assign says so, instead of giving a task. Sailing monsters
  are never assigned.
- A Soulreaper piece on the ground does not count as held, so it can drop again.
