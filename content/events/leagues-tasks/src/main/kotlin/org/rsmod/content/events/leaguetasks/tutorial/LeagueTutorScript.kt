package org.rsmod.content.events.leaguetasks.tutorial

import jakarta.inject.Inject
import java.util.Locale
import org.rsmod.api.player.dialogue.Dialogue
import org.rsmod.api.player.output.mes
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.ui.ifOpenOverlay
import org.rsmod.api.script.onOpNpc1
import org.rsmod.api.script.onOpNpc3
import org.rsmod.api.script.onOpNpc4
import org.rsmod.api.script.onOpNpc5
import org.rsmod.content.events.leaguetasks.openLeagueAreas
import org.rsmod.content.events.leaguetasks.openLeagueRelics
import org.rsmod.content.events.leaguetasks.pacts.LeaguePacts
import org.rsmod.content.events.leaguetasks.relics.effects.LostRelicItems
import org.rsmod.content.other.pets.PetInsurance
import org.rsmod.content.other.pets.openPetInsurance
import org.rsmod.events.EventBus
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class LeagueTutorScript
@Inject
constructor(
    private val lostItems: LostRelicItems,
    private val pacts: LeaguePacts,
    private val tutorial: LeagueTutorial,
    private val insurance: PetInsurance,
    private val eventBus: EventBus,
) : PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    override fun ScriptContext.startup() {
        onOpNpc1(TUTOR) {
            if (tutorial.isActive(player)) {
                mes("Finish the tutorial first.")
                return@onOpNpc1
            }
            startDialogue(it.npc) {
                chatNpc(neutral, "Hello mortal. What do you seek?")
                topics()
            }
        }
        onOpNpc3(TUTOR) { openPetInsurance(insurance) }
        onOpNpc4(TUTOR) { collect() }
        onOpNpc5(TUTOR) { ifOpenMainModal("interface.league_rewards") }
    }

    private fun ProtectedAccess.collect() {
        if (lostItems.missing(player).isEmpty()) {
            mes("You have no League items to collect.")
            return
        }
        if (lostItems.collect(player).isEmpty()) {
            mes("The Leagues Tutor hands you your missing items.")
        } else {
            mes("You don't have room for all of your items. Free up some space and try again.")
        }
    }

    private tailrec suspend fun Dialogue.topics(page: Int = 0) {
        val topic =
            when (page) {
                0 -> choice5(
                    "What changes have been made for this League?",
                    Topic.Changes,
                    "Can you tell me about Demonic Pacts?",
                    Topic.Pacts,
                    "How do tasks work?",
                    Topic.Tasks,
                    "How does the area system work?",
                    Topic.Areas,
                    "I have some more questions.",
                    Topic.NextPage,
                )
                1 -> choice5(
                    "What are Relics?",
                    Topic.Relics,
                    "Can I claim some Combat rewards?",
                    Topic.CombatRewards,
                    "Tell me about League rewards.",
                    Topic.Rewards,
                    "Let's talk about pets.",
                    Topic.Pets,
                    "I have some more questions.",
                    Topic.LastPage,
                )
                else -> lastPage()
            }
        when (topic) {
            Topic.NextPage -> return topics(page = 1)
            Topic.LastPage -> return topics(page = 2)
            Topic.FirstPage -> return topics()
            Topic.Items -> {
                chatPlayer(quiz, "Do I have any League items to collect?")
                access.collect()
                return
            }
            Topic.Leave -> {
                chatPlayer(happy, "I'm good, thanks.")
                chatNpc(neutral, "Very well. I'll be here if you ever need to know anything more.")
                return
            }
            Topic.CombatRewards -> {
                chatPlayer(quiz, "Can I claim some combat achievement rewards?")
                chatNpc(
                    neutral,
                    "You do not appear to have any combat achievement rewards available to claim.",
                )
                return topics()
            }
            Topic.Rewards -> {
                if (aboutRewards()) {
                    access.ifOpenMainModal("interface.league_rewards")
                    return
                }
                return topics()
            }
            Topic.Pets -> {
                aboutPets()
                return topics()
            }
            Topic.Vials -> {
                toggleVialSmashing()
                return topics()
            }
            Topic.MaxCape -> {
                sellMaxCape()
                return
            }
            Topic.Changes -> aboutChanges()
            Topic.Pacts -> aboutPacts()
            Topic.Tasks -> aboutTasks()
            Topic.Areas -> aboutAreas()
            Topic.Relics -> aboutRelics()
        }
        if (choice2("Yes, please.", true, "Not right now.", false)) {
            openMenu(topic)
            return
        }
        chatPlayer(neutral, "Not right now.")
        chatNpc(neutral, "Is there anything else you need from me?")
        topics()
    }

    private suspend fun Dialogue.lastPage(): Topic =
        if (player.isMaxed()) {
            choice5(
                "Do I have any League items to collect?",
                Topic.Items,
                "Can you help me smash vials?",
                Topic.Vials,
                "Can I buy a Max cape?",
                Topic.MaxCape,
                "Let's circle back.",
                Topic.FirstPage,
                "I'm good, thanks.",
                Topic.Leave,
            )
        } else {
            choice4(
                "Do I have any League items to collect?",
                Topic.Items,
                "Can you help me smash vials?",
                Topic.Vials,
                "Let's circle back.",
                Topic.FirstPage,
                "I'm good, thanks.",
                Topic.Leave,
            )
        }

    private fun Dialogue.openMenu(topic: Topic) {
        access.ifClose()
        when (topic) {
            Topic.Pacts -> pacts.openTree(player)
            Topic.Areas -> player.openLeagueAreas(eventBus)
            Topic.Relics -> player.openLeagueRelics(eventBus)
            else -> player.ifOpenOverlay("interface.league_tasks", eventBus)
        }
    }

    private suspend fun Dialogue.aboutChanges() {
        chatPlayer(quiz, "What changes have been made for this League?")
        chatNpc(neutral, "The great and terrible demon Yama has bound this League to his will.")
        chatNpc(
            neutral,
            "Once again, regions contain monstrous Echo Bosses that can be defeated to " +
                "earn unique and powerful rewards.",
        )
        chatNpc(
            neutral,
            "Yama, in his wisdom, has granted you the ability to augment your powers " +
                "through Demonic Pacts. You may earn Demonic Pact points by completing " +
                "Demonic Pact tasks.",
        )
        chatNpc(
            neutral,
            "Unlike before, you'll initially be restricted to the single Region of " +
                "Varlamore. However, as you progress, you'll be able to unlock new areas of " +
                "your choosing.",
        )
        chatNpc(
            neutral,
            "Be warned though - you won't be able to unlock every area, so choose " +
                "wisely.",
        )
        chatNpc(
            neutral,
            "Additionally, Misthalin will not be available at all this League, and once " +
                "you reach the first task threshold Karamja will be unlocked for free.",
        )
        chatNpc(
            neutral,
            "You must participate as an Ironman. This means you stand alone and cannot " +
                "trade with other participants.",
        )
        chatNpc(
            neutral,
            "And that's not all. Training skills during the League will grant you " +
                "substantially more experience than you'd normally expect.",
        )
        chatNpc(
            neutral,
            "These experience increases are known as passive effects, which get more " +
                "generous the higher your Relic tier.",
        )
        chatNpc(
            neutral,
            "I think that covers the basics. Would you like to know more, " +
                "${player.displayName}?",
        )
    }

    private suspend fun Dialogue.aboutPacts() {
        chatPlayer(quiz, "Can you tell me about Demonic Pacts?")
        chatNpc(
            neutral,
            "Demonic Pacts are new powers granted by Yama that modify and improve your " +
                "combat abilities for the entire League.",
        )
        chatPlayer(quiz, "Why would Yama want to give me more power?")
        chatNpc(
            neutral,
            "It wouldn't be very entertaining to see you go up against Echo Bosses with " +
                "your mortal prowess now would it?",
        )
        chatNpc(neutral, "At least, not for very long. Death comes easily to your kind.")
        chatPlayer(happy, "I see.")
        chatNpc(neutral, "You can earn Demonic Pact points by completing specific combat tasks.")
        chatNpc(
            neutral,
            "These points can be spent to unlock abilities and progress through the " +
                "pacts in a manner that suits your preference for combat.",
        )
        chatNpc(
            neutral,
            "There are many choices available, but you will not be able to select them " +
                "all. Plan ahead and choose wisely.",
        )
        chatNpc(
            neutral,
            "Now, would you like to take a look at the Demonic Pacts available to you?",
        )
    }

    private suspend fun Dialogue.aboutTasks() {
        chatPlayer(quiz, "How do tasks work?")
        chatNpc(
            neutral,
            "In every League, there are a number of tasks for you to complete. Each task " +
                "has a level of difficulty: Easy, Medium, Hard, Elite and Master.",
        )
        chatNpc(
            neutral,
            "Completing tasks allows you to access new areas. The more tasks you " +
                "complete, the more areas become available to unlock.",
        )
        chatNpc(
            neutral,
            "Not only that, completing tasks also earns you League Points. The number of " +
                "points earned is dependent on the difficulty of the task.",
        )
        chatPlayer(quiz, "What do these points do?")
        chatNpc(
            neutral,
            "Once you have achieved a certain amount of League Points you can unlock a " +
                "new Relic. These artefacts have been reshaped by Yama and his cohort to " +
                "grant new powers.",
        )
        chatPlayer(quiz, "So how many tasks are there?")
        chatNpc(
            neutral,
            "More than you'll ever be able to complete, most likely. It's up to you " +
                "which ones you attempt.",
        )
        chatPlayer(happy, "Thanks!")
        chatNpc(neutral, "Now, would you like to take a look at the tasks for this League?")
    }

    private suspend fun Dialogue.aboutAreas() {
        chatPlayer(quiz, "How does the area system work?")
        chatNpc(
            neutral,
            "Currently, you are restricted to the Kingdom of Varlamore. However, as you " +
                "progress, you can unlock more areas.",
        )
        chatNpc(
            neutral,
            "Once you have proven yourself dedicated to the League, Yama will also grant " +
                "you free access to Karamja.",
        )
        chatNpc(
            neutral,
            "There are eleven different areas in total. However, you can only unlock a " +
                "maximum of five, including the two you are gifted. Choose wisely.",
        )
        chatNpc(
            neutral,
            "The first two area unlocks are given to everyone. You can unlock the other " +
                "three by completing the tasks you have been set.",
        )
        chatNpc(neutral, "The more tasks you complete, the more areas you can unlock.")
        chatPlayer(happy, "I see. Thanks!")
        chatNpc(neutral, "Would you like to take a look at the available areas now?")
    }

    private suspend fun Dialogue.aboutRelics() {
        chatPlayer(quiz, "What are Relics?")
        chatNpc(
            neutral,
            "Relics are powerful artefacts made by me that grant unique abilities for " +
                "the entire League.",
        )
        chatNpc(neutral, "You may even recognise a few from Leagues past.")
        chatNpc(
            neutral,
            "There are 23 separate Relics, split across 8 different tiers. You can only " +
                "have one Relic from each tier, however.",
        )
        chatNpc(
            neutral,
            "The first Relic tier is available to everyone. The others must be unlocked " +
                "with League Points.",
        )
        chatNpc(neutral, "League Points are earned by completing tasks.")
        chatNpc(
            neutral,
            "Once you have selected a Relic, your choice can't be changed for the rest " +
                "of the League. Make your choices carefully.",
        )
        chatNpc(neutral, "Would you like to take a look at the Relics for this League?")
    }

    private suspend fun Dialogue.aboutRewards(): Boolean {
        chatPlayer(quiz, "Tell me about League rewards.")
        chatNpc(
            neutral,
            "As well as letting you unlock new areas, completing tasks in the League will " +
                "earn you League Points. The more League Points you have, the more Relic " +
                "tiers you have available.",
        )
        chatNpc(
            neutral,
            "However, alongside allowing you to unlock Relics, League Points can also be " +
                "used to buy rewards from the Leagues Reward Shop.",
        )
        chatPlayer(quiz, "What rewards can I buy?")
        chatNpc(
            neutral,
            "Oh, all sorts of things. New cosmetic kits, an alternative Home Teleport " +
                "animation, some rather stylish outfits... and much more.",
        )
        chatNpc(
            neutral,
            "Many of these rewards can be traded with your fellow mortals, so if you wish, " +
                "you can earn some money by selling them on. Of course, you might prefer to " +
                "keep them for yourself instead.",
        )
        chatPlayer(happy, "I see. That all sounds good to me.")
        objbox(
            ICON,
            "Currently, you are playing on your Leagues profile. The Leagues Reward Shop can " +
                "only be used to buy items on your main profile, although you can still " +
                "browse the shop within the League.",
        )
        chatNpc(neutral, "Would you like to look at the rewards shop?")
        if (choice2("Yes.", true, "Not right now.", false, title = "Open rewards shop?")) {
            return true
        }
        objbox(
            ICON,
            "You can access your main profile by switching to any normal Old School RuneScape " +
                "world. The world switcher in the logout menu can be used to switch worlds.",
        )
        chatNpc(neutral, "You can use this shop to buy previous League rewards, too.")
        chatNpc(neutral, "Now, is there anything else you need from me?")
        return false
    }

    private suspend fun Dialogue.aboutPets() {
        chatPlayer(neutral, "Let's talk about pets.")
        chatPlayer(quiz, "Can you tell me how pets work in Leagues?")
        chatNpc(
            neutral,
            "But of course. If you're lucky enough to obtain a pet during a League, it will " +
                "automatically be insured for you.",
        )
        chatNpc(
            neutral,
            "This means that if you lose it somehow you can talk to me and I'll give it back " +
                "to you. Insurance and reclaiming is all free of charge.",
        )
        chatNpc(
            neutral,
            "Additionally, each pet you obtain will be transferred to the next League. I'll " +
                "take good care of it until you're ready to reclaim it.",
        )
        chatPlayer(happy, "Okay! Thank you.")
        chatNpc(
            neutral,
            "Come back to me once you have some pets and you can view your collection. Now, is " +
                "there anything else you need from me?",
        )
    }

    private suspend fun Dialogue.sellMaxCape() {
        chatPlayer(quiz, "Can I buy a Max cape?")
        val price = "%,d".format(Locale.US, MAX_CAPE_PRICE)
        chatNpc(neutral, "You have earned one. It will cost you $price coins.")
        if (!choice2("Yes, please.", true, "Not right now.", false)) {
            chatPlayer(neutral, "Not right now.")
            return
        }
        chatPlayer(happy, "Yes, please.")
        when (access.buyMaxCape()) {
            MaxCapeSale.Sold -> chatNpc(neutral, "Wear it well, mortal.")
            MaxCapeSale.TooFewCoins -> chatNpc(neutral, "You do not have enough coins.")
            MaxCapeSale.TooLittleSpace ->
                chatNpc(neutral, "You need two free inventory spaces for the cape and hood.")
            MaxCapeSale.NotMaxed -> chatNpc(neutral, "You have not mastered every skill.")
        }
    }

    private suspend fun Dialogue.toggleVialSmashing() {
        chatPlayer(quiz, "Can you help me smash vials?")
        val enabled = access.vars[AUTO_SMASH] == 0
        access.vars[AUTO_SMASH] = if (enabled) 1 else 0
        val result =
            if (enabled) "You will now automatically smash vials."
            else "You will no longer smash vials automatically."
        chatNpc(neutral, "With all of my power, this is something I can manage. $result")
    }

    private enum class Topic {
        Changes,
        Pacts,
        Tasks,
        Areas,
        Relics,
        Items,
        CombatRewards,
        Rewards,
        Pets,
        Vials,
        MaxCape,
        NextPage,
        LastPage,
        FirstPage,
        Leave,
    }

    private companion object {
        const val TUTOR = "npc.league_6_tutor"
        const val ICON = "obj.league_tutor_icon_dummy"
        const val AUTO_SMASH = "varbit.auto_smash_vials"
    }
}
