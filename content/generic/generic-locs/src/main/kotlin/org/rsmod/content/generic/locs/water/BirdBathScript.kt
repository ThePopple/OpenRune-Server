package org.rsmod.content.generic.locs.water

import org.rsmod.api.combat.commons.CombatEffects
import org.rsmod.api.player.events.PlayerActivity
import org.rsmod.api.player.events.PlayerActivityEvent
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.script.onOpLoc1
import org.rsmod.game.hit.HitType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class BirdBathScript : PluginScript() {
    override fun ScriptContext.startup() {
        onOpLoc1("loc.civitas_bird_bath") { drink() }
    }

    private suspend fun ProtectedAccess.drink() {
        arriveDelay()
        if (!choice2("Yes.", true, "No.", false, title = "Drink from the bird bath?")) {
            return
        }
        publish(PlayerActivityEvent(player, PlayerActivity.DrinkBirdBath))
        // UNVERIFIED: the odds of each outcome (the wiki lists four, without rates).
        when (random.of(4)) {
            0 -> startDialogue { chatPlayer(confused, "I don't know why I did that...") }
            1 -> {
                queueHit(delay = 1, type = HitType.Typeless, damage = 1)
                startDialogue {
                    chatPlayer(
                        sad,
                        "Well I'm not really sure what I expected. I hope I didn't contract any " +
                            "horrible diseases...",
                    )
                }
            }
            2 -> {
                statBoost("stat.defence", constant = 2, percent = 0)
                startDialogue {
                    chatPlayer(
                        sad,
                        "Well that was disgusting! It had dirt, sticks and leaves in it! I do feel " +
                            "oddly invigorated though...",
                    )
                }
            }
            else -> {
                CombatEffects.poison(player, damage = 2)
                startDialogue { chatPlayer(sad, "Eugh! I don't feel too good...") }
            }
        }
    }
}
