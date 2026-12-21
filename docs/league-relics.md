# League relics (Demonic Pacts)

Relic effects live in `content/events/leagues-tasks/src/main/kotlin/org/rsmod/content/events/leaguetasks/relics/effects/`.
The relic picker itself is `relics/LeagueRelicsScript.kt`; a pick publishes `LeagueRelicUnlockedEvent`
and `LeagueRelics.has(player, name)` tells an effect whether it is active.

This page records what each relic does here and everything that differs from the
[wiki](https://oldschool.runescape.wiki/w/Demonic_Pacts_League/Relics). Keep it in step with the
code: when a gap is closed, delete its line.

Status: **done** = every effect the repo can support, **partial** = some effects missing,
**stub** = item granted, effects print "Not implemented."

## Shared mechanics

- Relic items (knapsack, searing boots, forager's pouch, teleport items, ...) are given on unlock
  by `grantRelicItem`, once: not if the player already has one in their inventory, worn or bank.
  Nothing re-issues a lost item yet; the Leagues Tutor retrieval is not implemented.
- Processing relics set `batch` on `PlayerSkillAttemptEvent`. Fletching and herblore (unfinished
  and finished potions) read it through `skillBatches` and finish the whole action at once.

## Tier 1

| Relic | Status | Not implemented / differs |
|---|---|---|
| Endless Harvest | done | — |
| Barbarian Gathering | partial | Knapsack contents are kept in permanent varbits because the cache's knapsack inventory is temporary. Hunter-related effects are missing (no Hunter skill). |
| Abundance | done | — |

## Tier 2

| Relic | Status | Not implemented / differs |
|---|---|---|
| Hotfoot | partial | No Agility XP while running (formula unknown) and no Agility course effects (no Agility courses exist). Cooking and Agility rolls always succeed. Ore smelts to the bar it is the main ore of (iron to steel, copper/tin to bronze); coal is left as ore. |
| Friendly Forager | partial | Hunter gathering does not forage (no Hunter skill). The pouch works as a silk-lined herb sack and shares its storage: while open it takes foraged, harvested and picked up herbs. Foraged herbs give that herb's cleaning XP; the wiki only says "a small amount". The 90% secondary save does not stack additively with the herblore goggles; either can save the secondaries. |
| Woodsman | partial | All Hunter effects are missing, including the "harvest traps to bank" toggle (no Hunter skill). |

## Tier 3

| Relic | Status | Not implemented / differs |
|---|---|---|
| Bank Heist | partial | The briefcase teleports to every bank in the cache's list. Coordinates come from `enum.league_relic_teleport_coords` (keyed by the cache's own destination dbrows), mostly taken from the Shortest Path plugin, the rest placed by hand; each landing is the nearest free tile within two tiles. Misthalin destinations are left out, as that region is locked in Demonic Pacts. The menu is a pair of chat menus (region, then destination) instead of the client's teleport map. Destinations in a locked region are greyed and refused; ones outside every region area (most dungeons) are allowed. Wilderness level is ignored but a teleblock still stops it. Hand-placed: about 45 banks, e.g. Trahaearn mine, Hueycoatl, Rionasta and the docks. |
| Evil Eye | partial | As Bank Heist. Hand-placed: Whisperer, Kalphite Queen, Tombs of Amascut, Dagannoth Kings, Duke Sucellus, Fight Caves, TzHaar-Ket-Rak and the three Moons of Peril (outside each chamber). Not every one was visited. Shares `league_default_teleport_last_destination` with the map. |
| Map of Alacrity | partial | As Bank Heist, for agility shortcuts. Landings are the shortcut's start tile. |

## Tier 4

| Relic | Status | Not implemented / differs |
|---|---|---|
| Transmute | done | The client swaps in the Alchemic Divergence/Convergence spells; both run through `AlchemyScript` with no level requirement. Ladders come from `dbtable.transmutation`. A noted cast repeats until the stack is gone or the player does something else. Items on no ladder are refused instead of being alchemised; turn the alchemy toggle off to alchemise them. |
| Conniving Clues | partial | Impling jars do not roll clues at 1/15 (no impling jars exist). A contract goes to the first held clue when several tiers are held, lands within two tiles of the step, and cannot help with steps that have no fixed location. Contracts obey area unlocks and teleport restrictions. Emote outfits and Falo's items are waived, but items for other step types are still needed. |
| Butler's Bell | partial | Ring summons him for a minute; he works by the real-time clock, so logging out or a restart does not stop him. Rates come from `dbtable.butlers_bell_actions`, drop weights from `dbtable.league_butler_resource` (wiki). His bell dialogue is ours, as no transcript of it exists. Collect sends everything to the bank, and changing his duties banks what he has first; where the live game puts it is unknown. XP from offline work is given on login. The butlers that wander Yama's Lair are not placed. |

## Tier 5

| Relic | Status | Not implemented / differs |
|---|---|---|
| Nature's Accord | partial | The fairy mushroom teleports to any fairy ring, spirit tree (planted ones included, house excluded; these obey the Wilderness level 20 limit) or tool leprechaun. Fairy ring quest requirements are not checked. Leprechauns at Champions' Guild, Draynor Manor, Fossil Island, Lumbridge, north of Seth Groats' farm, Varrock and underwater have no coordinates and are not listed. Tree Gnome Village is not auto-completed on pick. The ×10 noted yield covers patch harvests only: roots, coppiced trees, Tithe Farm and other farming minigames are unchanged. Level requirements are waived for planting and potting saplings. |
| Larcenist | partial | Covers pickpocketing and stalls. Clue boxes from thieving are multiplied. House valuables, wall safes and other thieving outside `content/skills/thieving` only get the 100% success rate, and only where they roll Thieving. The Ape Atoll scimitar stall is untouched; its magic stall is repeated and noted but not multiplied. |
| Soul Harvest | partial | Shards come from patch harvests and health checks, not from other harvesting (Tithe Farm, hespori-style bosses, Hunter). Shards cannot be split across a craft: up to 100 are added to whatever essence is held. Offering at the libation bowl needs 30 Prayer, like blessed bone shards. |

Shared: theft repeats (`REPEAT_CYCLES` in `ThievingScript`) also apply to the `auto-pickpocket` and
`auto-stall-theft` settings. They were one tick faster before and could not be interrupted.

## Tier 6

| Relic | Status | Not implemented / differs |
|---|---|---|
| Grimoire | partial | The grimoire does not act as a Book of the Dead (no Kourend teleports from it, and thralls are not implemented). Locked prayers are unlocked on pick by setting the varbit each one reads, including the quest varbits behind Chivalry and Piety, and stay unlocked if the relic is later changed. Only teleport spells check for quests here, so those are the only spells it waives. |
| Eternal Sustenance | done | Food is never used up. Potions are. |
| Culling Spree | partial | Every Slayer master offers three tasks, one of them a boss only for masters whose list has boss tasks. Counts run from 5 to 200 for all three. The built-in slayer helmet covers the combat bonus and creature protection, not the helmet's other uses. The rune pouch, herb sack and looting bag are free. |

The slayer perks are plain varbits on `varp.slayer_perks`, set at login and on pick, so the slayer
and combat modules know nothing about leagues.

## Tier 7

| Relic | Status | Not implemented / differs |
|---|---|---|
| Flow State | partial | Caps the `cycles` of `PlayerSkillAttemptEvent` at 2 for the skills the wiki lists. Minigame actions (Wintertodt, Tempoross, stealing valuables, dense essence) do not read that event. Superheat Item is not implemented as a spell. Soul shard and blessed bone shard offerings are sped up too, because they share the Prayer hook. Guild and minigame processing that schedules its own delays is unchanged. |
| Reloaded | done | Uses the client's own state: `league_relic_repick_<tier>` marks the tiers on offer, and the extra pick is stored in `league_relic_selection_other_<tier>`. |

## Tier 8

| Relic | Status | Not implemented / differs |
|---|---|---|
| Executioner | done | Executes monsters only; players take a normal hit. Npcs that force a max hit, and the `::maxhit` admin toggle, skip the damage roll event and so are not executed. The wiki does not say how a miss behaves, so here an execution never misses. |
| Minion | partial | Shown as the leagues 6 greater imps and changes imp with its style. The 30 minutes are lost on logout and the buff bar timer is not shown. The style is the one with the lowest defence roll. It picks up what a kill drops on the npc's own tiles, so drops placed elsewhere are left, as is ammunition that missed those tiles or lands after the kill. Items without a market price are always picked up. The minimum value applies to the whole stack. Only Yama and the Gemstone Crab are excluded. Heraldic helms and kiteshields, the Zamorak rune scimitar and banner are not accepted yet, and echo items have no refusal of their own. The refusal lines other than the wiki's are our wording. |
| Flask of Fervour | partial | Explosions do not hurt players (30% of Prayer level in PvP on the wiki). It cannot be drunk after reaching 0 hitpoints. Explosions land 1, 2 and 4 ticks after drinking; the wiki only says three over four ticks. The drinking animation and explosion graphic are guesses. Only Yama and the Moons of Peril are excluded: the Fragment of Seren, tier 3+ vampyres and the Nightmare's adds are not. Damage that does not arrive as a queued hit is not blocked. The cooldown is stored on the server's map clock, so it is shortened or cleared by a restart. Entering the Gauntlet does not reset it. |

Shared: `PlayerHitEvents.Land` lets a handler turn a queued hit into a 0 as it lands, which is how the
flask stops hits that were rolled before it was drunk.

## Next steps

Every relic is built; what is left is small.

- Small gaps, each self-contained:
  - Nature's Accord does not complete Tree Gnome Village on pick. The quest is not in the server
    and the cache has no progress var for it; the default quest policy (`assume-completed`)
    already counts it as done, so spirit trees and the mushroom work regardless.
  - Larcenist does not cover house valuables.
  - The fairy mushroom ignores fairy ring quest requirements, and seven Misthalin leprechauns
    have no coordinates.
  - Region locks do not cover most dungeons, so relic teleports can reach them while their region
    is locked.
  - Yama's Lair: only the two scholars stand on wiki tiles, everyone else's tile is a guess. The
    imps have no overhead chat and the lair's Agility stones are missing.
  - The Leagues Tutor's rewards can be browsed but not bought, as on a live Leagues world. His
    combat achievement rewards, megarare voucher and max cape options are missing.
  - Grimoire's Book of the Dead side needs thralls, which are not implemented.
- The teleport items only ever had a short in-game pass: every region list, the right-click region
  menus, a few hand-placed landings and the worn mushroom ops. The remaining hand-placed coordinates in
  `league_relic_teleports.toml` are worth visiting.
