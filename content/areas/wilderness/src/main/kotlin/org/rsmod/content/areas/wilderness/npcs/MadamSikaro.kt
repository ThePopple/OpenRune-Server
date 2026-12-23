package org.rsmod.content.areas.wilderness.npcs

import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import org.rsmod.api.invtx.add
import org.rsmod.api.invtx.delete
import org.rsmod.api.invtx.invTransaction
import org.rsmod.api.invtx.select
import org.rsmod.api.player.dialogue.Dialogue
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.script.onOpHeldU
import org.rsmod.api.script.onOpNpc1
import org.rsmod.api.script.onOpNpcU
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

private const val SIKARO = "npc.wbr_voidwakermaker"
private const val BLADE = "obj.wbr_voidwaker_blade"
private const val HILT = "obj.wbr_voidwaker_hilt"
private const val GEM = "obj.wbr_voidwaker_gem"
private const val VOIDWAKER = "obj.voidwaker"
private const val COINS = "obj.coins"
private const val ASSEMBLY_FEE = 500_000

private val PARTS = listOf(BLADE, HILT, GEM)

class MadamSikaro : PluginScript() {
    override fun ScriptContext.startup() {
        onOpNpc1(SIKARO) { startDialogue(it.npc) { greet() } }
        onOpNpcU(SIKARO) {
            startDialogue(it.npc) {
                when (it.objType.internalName) {
                    in PARTS -> weaponParts()
                    VOIDWAKER -> whatIsThisSword()
                    else -> chatNpc(neutral, "No thank you, I'm currently on a diet.")
                }
            }
        }
        onOpHeldU(BLADE, HILT) { rejectAssembly() }
        onOpHeldU(BLADE, GEM) { rejectAssembly() }
        onOpHeldU(HILT, GEM) { rejectAssembly() }
    }

    private fun ProtectedAccess.rejectAssembly() {
        mes("You don't think you have the skills to reassemble this weapon yourself.")
    }

    private suspend fun Dialogue.greet() {
        chatNpc(neutral, "Ah, greetings. What can I do for you?")
        val topic =
            if (PARTS.any { it in player.inv }) {
                choice4(
                    "Who are you?",
                    Topic.Who,
                    "What are you doing here?",
                    Topic.Hideout,
                    "I have this part that looks like it's from a weapon...",
                    Topic.Parts,
                    "Goodbye.",
                    Topic.Goodbye,
                )
            } else {
                choice3(
                    "Who are you?",
                    Topic.Who,
                    "What are you doing here?",
                    Topic.Hideout,
                    "Goodbye.",
                    Topic.Goodbye,
                )
            }
        when (topic) {
            Topic.Who -> whoAreYou()
            Topic.Hideout -> hideout()
            Topic.Parts -> weaponParts()
            Topic.Goodbye -> {
                chatPlayer(neutral, "Goodbye.")
                chatNpc(confused, "You walked up to me just to say goodbye? Ok, sure, goodbye.")
            }
        }
    }

    private suspend fun Dialogue.whoAreYou() {
        chatPlayer(quiz, "Who are you?")
        chatNpc(neutral, "I'm Madam Sikaro.")
        chatPlayer(neutral, "...")
        chatNpc(neutral, "...")
        chatPlayer(confused, "...Is that it?")
        chatNpc(neutral, "Why shouldn't it be? You asked who I was, and I answered.")
        chatPlayer(
            neutral,
            "I was hoping to learn something about you, like what you were doing here...!",
        )
        chatNpc(neutral, "Well, perhaps next time you'll ask a more direct question.")
    }

    private suspend fun Dialogue.hideout() {
        chatPlayer(quiz, "What are you doing here?")
        chatNpc(neutral, "Making a wizard hideout.")
        chatPlayer(confused, "A wizard... hideout?")
        chatNpc(
            happy,
            "A wizard hideout! You know how some wizards have their own towers? Think that but " +
                "underground.",
        )
        chatPlayer(quiz, "So why not just get a tower?")
        chatNpc(
            neutral,
            "Land price. Kingdoms want you to pay an extortionate amount of money to build on " +
                "'their' land, it turns out.",
        )
        chatPlayer(neutral, "So instead you ended up in the basement of a tavern.")
        chatNpc(
            neutral,
            "Yep. Camarst said I could have it as long as I don't hurt any of his customers too " +
                "badly.",
        )
        chatNpc(neutral, "Not that I actually plan to hurt any of his customers.")
    }

    private suspend fun Dialogue.weaponParts() {
        if (PARTS.any { it !in player.inv }) {
            missingParts()
            return
        }
        chatPlayer(
            quiz,
            "I have these parts of a weapon, do you think you could assemble it for me?",
        )
        chatNpc(
            neutral,
            "Hmm... yes, these are the parts of a particularly powerful weapon indeed. I can " +
                "reassemble it... for a fee, of course. 500,000 coins, no less.",
        )
        if (invTotal(player.inv, COINS) < ASSEMBLY_FEE) {
            chatPlayer(sad, "I don't have that much on me...")
            chatNpc(neutral, "Well, if you come across some more, come find me again.")
            return
        }
        val confirmed =
            choice2(
                "Yes",
                true,
                "No",
                false,
                title = "Have Madam Sikaro assemble the Voidwaker for 500,000 coins?",
            )
        if (!confirmed) {
            chatPlayer(neutral, "Actually, I've changed my mind.")
            chatNpc(
                neutral,
                "Curious, you come to me with all of the parts and the coin, yet you change your " +
                    "mind at the last second.",
            )
            chatNpc(neutral, "Now, do talk to me again if you'd like to proceed more sensibly.")
            return
        }
        if (access.assembleVoidwaker()) {
            objbox(
                VOIDWAKER,
                "Madam Sikaro takes the components off you and, in a flash of white light, fuses " +
                    "them together to form the Voidwaker.",
            )
        }
    }

    private suspend fun Dialogue.missingParts() {
        chatPlayer(quiz, "I have this part that looks like it's from a weapon...")
        chatNpc(
            neutral,
            "Ah yes, that does look like a part of a particularly powerful weapon.",
        )
        chatPlayer(quiz, "Can I do anything with it?")
        chatNpc(
            neutral,
            "You? Perhaps not, though if you could bring me all three pieces, I suspect I could " +
                "put it back together for you.",
        )
        chatNpc(
            neutral,
            "There should be a hilt, a blade and a conduit gemstone. Oh, and I'll want 500,000 " +
                "coins as payment as well. Good hunting!",
        )
        chatPlayer(quiz, "Do you know where I could find the other parts?")
        chatNpc(
            neutral,
            "I suspect the Wilderness would be a good place to start. There are monsters out " +
                "there that have grown immense over time.",
        )
        chatNpc(neutral, "Seeking out the strongest of them is where I'd start, anyway.")
    }

    private suspend fun Dialogue.whatIsThisSword() {
        chatPlayer(quiz, "So what exactly is this sword, anyway?")
        chatNpc(
            neutral,
            "Well, that largely depends on who you ask and when you ask it. The sword is not " +
                "unique, but many like it have been referenced in folktales.",
        )
        chatNpc(
            neutral,
            "Some tell of great and prideful warriors roaming the lands, cutting down all who " +
                "oppose them in great crashes of lightning.",
        )
        chatNpc(
            neutral,
            "Others tell of lovers, one bound by oath, the other free as the wind, cruelly torn " +
                "apart by fate.",
        )
        chatNpc(
            neutral,
            "Others still tell of three great beasts that alone were powerful, but combined " +
                "could destroy Gielinor.",
        )
        chatPlayer(confused, "Are we still talking about the sword?")
        chatNpc(
            neutral,
            "Amazingly, yes. In all of these tales, the sword is there, potential shining " +
                "through the metal, thunder rolling in its wake.",
        )
    }

    private enum class Topic {
        Who,
        Hideout,
        Parts,
        Goodbye,
    }
}

fun ProtectedAccess.assembleVoidwaker(): Boolean =
    player
        .invTransaction(inv) {
            val target = select(inv)
            for (part in PARTS) {
                delete(target, part.asRSCM(RSCMType.OBJ), count = 1)
            }
            delete(target, COINS.asRSCM(RSCMType.OBJ), ASSEMBLY_FEE)
            add(target, VOIDWAKER.asRSCM(RSCMType.OBJ), count = 1)
        }
        .success
