# Demonic Pacts

What each pact node does on this server, and where it differs from the live league.

Unlocking a node adds its value to a permanent `varbit.talent_*`
(`enum.talent_effect_varbits`). Everything below reads those varbits, so an effect does nothing
until a node for it is unlocked.

| Where | Effects |
|---|---|
| `PactAttackScript` | Accuracy, attack speed, melee range, saving runes/ammo/charges/special energy, prayer penetration, damage percentages, minimum hits, elemental damage |
| `PactRegenerateScript` | What Regenerating a rune or charge gives, timed Magic and Defence boosts, passive prayer restore |
| `PactHitScript` | Special energy and healing from hits, bow stacks, burning health for fire spells, spending overheal, style swapping, earth spells lowering Defence |
| `PactExtraHitScript` | Ranged echoes, light weapon double hit, Blindbag, thrown second target, fire bounce and burn |
| `PactDefenceScript` | Thorns, reflect, healing off a block |
| `PactDefenceBoost` | Permanent Defence levels |
| `CombatPacts` (`api/player`) | Worn bonuses (off-hand, thrown, prayer to strength and so on) and stronger ranged prayers |

The first six only run on league worlds. The formulas call `CombatPacts` everywhere, but it is
inert at 0.

## Differs

- "Max accuracy" (5% per attack plus 5% per tile) is treated as a guaranteed hit.
- A Regenerated rune is a rune that was not spent. Staff pacts that "also Regenerate" a rune give
  its effect and no rune.
- Combination runes count for both of their elements. This is an assumption.
- The one-handed powered staff penalty takes 8 off the final max hit, not the base.
- Fire bounces repeat the damage of the first hit, on up to 2 targets within 3 tiles. A second
  thrown target uses the same radius.
- The light weapon extra hit rolls accuracy, then 1 to 40% of the max hit.
- Extra hits (echoes, Blindbag, double hits, bounces) give no combat xp and have no animation.
- "Shield" means the shield and crystal shield categories plus Dinh's bulwark, not defenders or
  books. Thorns and reflect only answer npcs.
- Bow stacks halve on any hit that deals damage, prayed against or not.
- The extra 1% of defence bonuses applies to Thorns, not to other recoil such as the ring.
- Extra attacks do not work against players. Accuracy, damage and speed do.
- Burn ticks have no recorded attacker, so burn damage does not count towards who gets the drop.

- Not checked in game: earth spells lowering the target's Defence, which nothing on screen shows.
- Resetting asks for confirmation once. The live wording is not recorded.

## Not implemented

- Four of the six tree resets. The two free ones are given at login; the live league also gives one
  for the first Hueycoatl kill (`talent_huey_pact_reset`) and one for each region's echo boss, and
  neither kind of boss is in the server yet.
- Enum entries with no node in the current tree: 21, 22, 27, 28, 54, 63 and 74.
