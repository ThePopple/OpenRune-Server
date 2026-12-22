# League rules

Rules that apply to every league player here, whatever relics or pacts they pick. Rules still missing
are in [league-gaps.md](league-gaps.md).

| Rule | How it works | Where |
|---|---|---|
| Crops grow 5x faster | Growth ticks every minute instead of every five, from the start of the league. A higher `farming-growth-rate` in `game.yml` wins | `farming_rate` in `dbtable.league_relic_passive`, set by `LeagueRelicPassivesScript` |
| Start with 3 Herblore and 5 Runecraft | Checked at every login. Raises lower levels, never lowers higher ones | `LeagueWorldScript` |
| Bosses drop finished items | A component is swapped for the item it makes as the loot is handed out. Drop rates do not change | `enum.league_finished_drops`, `LeagueDropsScript` |
| Any Desert Treasure II boss drops any Soulreaper axe piece | Picks a piece missing from the inventory and bank. With all four held, any piece can drop | `LeagueDropsScript` |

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

- None of this has been checked in a client yet.
- Swaps for bosses without a fight here, such as Vorkath, Cerberus and the Alchemical Hydra, do
  nothing until the fight exists.
- The component still fills its collection log slot. For Doom of Mokhaiotl that happens when the loot
  is claimed.
- A Soulreaper piece on the ground does not count as held, so it can drop again.
