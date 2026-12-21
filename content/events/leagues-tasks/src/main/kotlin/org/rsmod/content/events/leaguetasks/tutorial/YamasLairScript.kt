package org.rsmod.content.events.leaguetasks.tutorial

import jakarta.inject.Inject
import org.rsmod.api.player.dialogue.Dialogue
import org.rsmod.api.script.onApNpc1
import org.rsmod.api.script.onOpNpc1
import org.rsmod.content.events.leaguetasks.relics.LeagueRelics
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class YamasLairScript @Inject constructor(private val relics: LeagueRelics) : PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    override fun ScriptContext.startup() {
        onApNpc1("npc.league6_yama_throne") {
            if (!isWithinDistance(it.npc, THRONE_RANGE)) {
                apRange(THRONE_RANGE)
                return@onApNpc1
            }
            startDialogue(it.npc) {
                chatNpc(
                    neutral,
                    "Make it quick, ${player.displayName}, I have no appetite for distraction.",
                )
                yama()
            }
        }
        onOpNpc1("npc.league_sage") {
            startDialogue(it.npc) {
                chatPlayer(quiz, "Hello? Can you hear me up there?")
                chatNpc(
                    neutral,
                    "I hear you, young one. Care to talk? I have a lot of time on my hands.",
                )
                sage()
            }
        }
        onOpNpc1("npc.league_butler_scenery") { startDialogue(it.npc) { butler() } }
        onOpNpc1("npc.league6_greater_demon_guard_01") { startDialogue(it.npc) { vandred() } }
        onOpNpc1("npc.league6_greater_demon_guard_02") { startDialogue(it.npc) { melacar() } }
        onOpNpc1("npc.league6_judge_of_yama") { startDialogue(it.npc) { judge() } }
        onOpNpc1("npc.league6_greater_demon_study_01") { startDialogue(it.npc) { westScholar() } }
        onOpNpc1("npc.league6_greater_demon_study_02") { startDialogue(it.npc) { eastScholar() } }
        onOpNpc1("npc.league6_imp_relic_carry_1") {
            startDialogue(it.npc) { chatNpc(angry, "Outta my way!") }
        }
        onOpNpc1("npc.league6_imp_relic_carry_2") { startDialogue(it.npc) { carryingImp() } }
        onOpNpc1("npc.league6_imp_relic_tinker_1") { startDialogue(it.npc) { tinkeringImps() } }
        onOpNpc1("npc.league6_imp_reading_1") {
            startDialogue(it.npc) {
                chatPlayer(quiz, "Hi there little fella, what's on that scroll?")
                chatNpc(angry, "None of your business!")
            }
        }
        onOpNpc1("npc.league6_imp_jumping_1") {
            startDialogue(it.npc) {
                chatNpc(happy, "Hop! Hop! Take that you stupid rock!")
                chatPlayer(quiz, "Why are you doing that?")
                chatNpc(neutral, "I don't know.")
            }
        }
    }

    private tailrec suspend fun Dialogue.yama() {
        val topic =
            choice4(
                "Why am I here?",
                1,
                "What have you done to the Sage?",
                2,
                "Why are you so interested in this League?",
                3,
                "Goodbye.",
                4,
            )
        when (topic) {
            1 -> yamaWhy()
            2 -> yamaSage()
            3 -> yamaInterest()
            else -> {
                chatPlayer(neutral, "Goodbye.")
                chatNpc(neutral, "Away with you.")
                return
            }
        }
        yama()
    }

    private tailrec suspend fun Dialogue.sage() {
        val topic =
            choice4(
                "What happened to you?",
                1,
                "Are you okay in there?",
                2,
                "Can I help you at all?",
                3,
                "Goodbye.",
                4,
            )
        when (topic) {
            1 -> sageHappened()
            2 -> sageOkay()
            3 -> sageHelp()
            else -> {
                chatPlayer(neutral, "Goodbye.")
                chatNpc(neutral, "Farewell.")
                return
            }
        }
        sage()
    }

    private suspend fun Dialogue.butler() {
        if (!relics.has(player, "Butler's Bell")) {
            chatNpc(
                neutral,
                "Pardon me, there are important duties which require my attention. Good " +
                    "day to you.",
            )
            return
        }
        chatNpc(
            neutral,
            "Ah ${player.displayName}, a pleasure to see you here. Do you need " +
                "anything?",
        )
        chatNpc(
            neutral,
            "If so, please do ring the bell as agreed. I cannot serve you otherwise.",
        )
        chatNpc(neutral, "It is a contractual matter, I'm sure that you understand.")
        chatPlayer(neutral, "Oh, alright then.")
        chatNpc(neutral, "Very good.")
        chatPlayer(quiz, "Actually, I do have one question if you don't mind?")
        chatNpc(neutral, "Go on.")
        chatPlayer(quiz, "If I ring my bell in here, won't there be two of you?")
        chatNpc(
            neutral,
            "Ah! This is always a sore point for mortals. The answer is both yes and " +
                "no.",
        )
        chatNpc(
            neutral,
            "Presence is more complicated than you might think! There are ways to " +
                "inhabit many places, and indeed many times, within what you would call " +
                "the same moment.",
        )
        chatPlayer(confused, "That doesn't really make sense.")
        chatNpc(neutral, "Oh but it does! Though I fear that to you, it may never.")
        chatNpc(neutral, "I must see to my other tasks now. Goodbye.")
    }

    private suspend fun Dialogue.yamaWhy() {
        chatPlayer(quiz, "Why am I here?")
        chatNpc(
            neutral,
            "You are here for a number of reasons, ${player.displayName}. Chiefly " +
                "because I deign to allow these petty games to play out.",
        )
        chatPlayer(quiz, "Petty games? You mean the League?")
        chatNpc(neutral, "Yes, <col=000080>my</col> League.")
        chatNpc(
            neutral,
            "I confess my curiosity has finally won through. Long have I heard tales " +
                "of these Leagues, and the lengths mortals like you will go to for a " +
                "shred of favour from a superior being.",
        )
        chatNpc(
            neutral,
            "So now I offer you the same bargain that the 'mighty' Sage has struck " +
                "time and time again. However, I present you with the chance of " +
                "<col=000080>true</col> power.",
        )
        chatPlayer(quiz, "True power, eh?")
        chatNpc(neutral, "Does that intrigue you?")
        chatPlayer(happy, "Of course! Who wouldn't be interested in that?")
        chatNpc(
            neutral,
            "Very good. In that case, complete the tasks you have been presented with" +
                " and we can arrange some appropriate enhancements.",
        )
        chatPlayer(happy, "Alright!")
        chatNpc(neutral, "The League awaits you. Impress me.")
    }

    private suspend fun Dialogue.yamaSage() {
        chatPlayer(quiz, "Why have you imprisoned the Sage? They're usually quite pleasant.")
        chatNpc(neutral, "I have seized the Sage just as I have claimed this League.")
        chatNpc(
            neutral,
            "The Sage has well and truly earned their place in my domain. Such " +
                "squandered potential...",
        )
        chatNpc(
            neutral,
            "More than that, do you understand what this League actually is? Where we" +
                " are?",
        )
        chatPlayer(confused, "Erm... Yes?")
        chatNpc(neutral, "Hah! You do not. Nor did I before lengthy discussions with my guest.")
        chatNpc(neutral, "It is enough to say that I require guarantees for the near future.")
        chatPlayer(worried, "What does that mean? Should I be concerned?")
        chatNpc(
            neutral,
            "You are small. When the time comes you will slip through the net and " +
                "leave this chapter without incident.",
        )
        chatNpc(neutral, "I, however, must ensure I have passage at the end.")
        chatPlayer(
            neutral,
            "Hmm... I'm not sure I like being called small, but I do like not having " +
                "to worry!",
        )
        chatPlayer(quiz, "So what exactly are you going to do with the Sage?")
        chatNpc(
            neutral,
            "What am I going to do with them? Nothing. Unless they refuse my demands.",
        )
        chatNpc(
            neutral,
            "You cannot possibly fathom the potential futures I am conjuring for the " +
                "contents of that cage should they fail me.",
        )
        chatNpc(
            neutral,
            "If I told you but one element of my intent, your mind would collapse, " +
                "and your soul would scream with agony for a thousand years.",
        )
        chatNpc(neutral, "You simply would not comprehend.")
        chatPlayer(neutral, "Try me.")
        chatNpc(neutral, "Perhaps once you have proven yourself to me.")
        chatNpc(neutral, "Do you wish to ask anything else of me?")
    }

    private suspend fun Dialogue.yamaInterest() {
        chatPlayer(quiz, "You seem to be very interested in this league, why is that?")
        chatNpc(neutral, "I <col=000080>seem</col> interested to you, do I?")
        chatNpc(
            neutral,
            "This Sage <col=000080>seems</col> to be my hostage. You " +
                "<col=000080>seem</col> to be at my beck and call.",
        )
        chatNpc(
            neutral,
            "Yes, you deal with me now, and no other. <col=000080>Perhaps</col> I am " +
                "interested in how you will fare, <col=000080>perhaps</col> not.",
        )
        chatPlayer(happy, "I think I will do just fine.")
        chatNpc(
            neutral,
            "Really? Well, this could be advantageous for you, ${player.displayName}.",
        )
        chatNpc(
            neutral,
            "What I offer is far greater than what this Sage would dare present to " +
                "you.",
        )
        chatNpc(
            neutral,
            "Naturally, such boons come at a high price. Your confidence suggests " +
                "deep pockets, it will be a shame if that is not the case.",
        )
        chatNpc(neutral, "Any further questions, mortal?")
    }

    private suspend fun Dialogue.sageHappened() {
        chatPlayer(quiz, "What happened to you? Why are you trapped in a cage?")
        chatNpc(
            neutral,
            "Hmm. I find myself ruminating on this very question. What happened to " +
                "me?",
        )
        chatNpc(
            neutral,
            "Perhaps it is best to ask Yama this question. He will have a stronger " +
                "opinion than I do.",
        )
        chatPlayer(quiz, "Do you not know?")
        chatNpc(
            neutral,
            "I see the events from my perspective, but this does not guarantee truth " +
                "or an accurate answer.",
        )
        chatNpc(neutral, "There is little value in tall tales.")
    }

    private suspend fun Dialogue.sageOkay() {
        chatPlayer(quiz, "Are you okay in there?")
        chatNpc(neutral, "Indeed. These bars keep me well away from those fiendish little imps.")
        chatPlayer(quiz, "That's your biggest concern?")
        chatNpc(
            neutral,
            "Not quite. The recent course of events has surprised me. This is not " +
                "what I had planned for but I will make the best of it.",
        )
    }

    private suspend fun Dialogue.sageHelp() {
        chatPlayer(quiz, "Can I help you at all?")
        chatNpc(
            neutral,
            "Help me? You believe me in need of help? Do you think freedom is some " +
                "precious thing to me? Vengeance perhaps?",
        )
        chatPlayer(quiz, "Well, do you want vengeance?")
        chatNpc(neutral, "What I would like is for this league to proceed as outlined.")
        chatNpc(neutral, "Go forth! Play your part.")
        chatPlayer(worried, "Aren't you worried about what will happen to you?")
        chatNpc(
            neutral,
            "Of course, yet the games go on. Unpleasant circumstances and the " +
                "volatile beasts that surround me are simply facts I must accept - for " +
                "now.",
        )
    }

    private suspend fun Dialogue.vandred() {
        chatPlayer(neutral, "Hello. I would like to talk to the Sage if you don't mind?")
        chatNpc(
            neutral,
            "You... Let me think. Yes, you have been granted permission to speak with" +
                " the Sage.",
        )
        chatNpc(
            neutral,
            "But do not touch, nor think about attempting to release them. It will " +
                "not go well for you.",
        )
        chatPlayer(neutral, "I wasn't planning on it. I can't reach up there anyway.")
        chatNpc(neutral, "An answer for everything. Typical human.")
        chatPlayer(angry, "I am far from typical!")
        chatNpc(neutral, "You are far from many things in this place. Watch your tongue.")
        chatPlayer(
            neutral,
            "I'm going to speak to the Sage now since you're intent on being rude.",
        )
        chatNpc(neutral, "I don't care what you do as long as you do not interfere. Proceed.")
    }

    private suspend fun Dialogue.melacar() {
        chatNpc(
            neutral,
            "I yearn for the Sage to defy master Yama, I shall feast on their broken " +
                "body!",
        )
        chatNpc(neutral, "HAHAHAHAHA! What sweet meats there are to be torn from them!")
        chatNpc(neutral, "Oh the energies I will devour...")
        chatPlayer(worried, "Woah there, clearly you didn't have anything for breakfast today.")
        chatNpc(neutral, "I am much more ferocious when I am hungry.")
        chatPlayer(happy, "Hey, me too!")
        chatNpc(neutral, "Don't make me laugh. You are puny, barely a morsel.")
        chatPlayer(neutral, "I disagree.")
    }

    private suspend fun Dialogue.judge() {
        chatNpc(neutral, "...")
        chatPlayer(neutral, "...")
        chatNpc(neutral, "...")
        chatPlayer(neutral, "...")
        chatPlayer(neutral, "Clearly you're not up for a chat. I'll leave you alone.")
        chatNpc(neutral, "...")
    }

    private suspend fun Dialogue.westScholar() {
        chatNpc(neutral, "...Fedokar Sitenshek, evalankar... Mushtenta... Yantianto...")
        chatPlayer(quiz, "What are you doing?")
        chatNpc(
            neutral,
            "<col=000080>Fool!</col> Losing my focus due to your interruption! Leave " +
                "now or I will break you.",
        )
        chatPlayer(neutral, "Fine. No need to be rude about it.")
    }

    private suspend fun Dialogue.eastScholar() {
        chatPlayer(happy, "Hello.")
        chatNpc(
            neutral,
            "Ah mortal, tell me, would you prefer to have your arms attached to the " +
                "bottom of your feet, or your legs attached to the palms of your hands?",
        )
        chatPlayer(confused, "Excuse me?")
        chatNpc(
            neutral,
            "I wish to gain insight into your wants, so that I may provide enticing " +
                "relics to your kind.",
        )
        chatPlayer(
            neutral,
            "Well honestly, neither option is appealing. I like my limbs where they " +
                "are.",
        )
        chatNpc(neutral, "Prudish as expected. I must return to my work.")
    }

    private suspend fun Dialogue.carryingImp() {
        chatNpc(
            neutral,
            "Master says move this rock, move that rock. I said no, much more fun to smash 'em. " +
                "Master didn't like that. Kicked me into lava. I obey for now.",
        )
        chatPlayer(quiz, "For now?")
        chatNpc(happy, "One day I get big revenge. Masters lair will be mine!")
        chatNpc(neutral, "Methinks redecorate. More cages, more skulls.")
        chatPlayer(quiz, "More skulls?")
        chatNpc(happy, "Of course! You not like yours? Make donation?")
        chatPlayer(worried, "Erm... Not right now.")
    }

    private suspend fun Dialogue.tinkeringImps() {
        chatNpc(angry, "Hey, you're hitting my half of the relic!")
        chatNpc(neutral, "So what?")
        chatNpc(angry, "So that's <col=000080>my</col> half! That's what!")
        chatNpc(neutral, "If it's your half, why am I hitting it?")
        chatNpc(angry, "Grrrrr! I hate working with you.")
        chatNpc(neutral, "Maybe you go take a break, then I can smash the whole thing!")
        chatNpc(angry, "Maybe I hit you instead!")
        chatNpc(neutral, "You don't have the guts!")
        chatNpc(angry, "I'll show you!")
        chatPlayer(neutral, "What you two need is some conflict resolution!")
        chatNpc(angry, "Mind your own business!")
        chatNpc(angry, "Yeah! Keep your eyes off our relic!")
        chatNpc(neutral, "I have an idea...")
        chatNpc(happy, "Let's hit them instead!")
        chatNpc(happy, "Good plan!")
        chatPlayer(worried, "Nevermind...")
    }

    private companion object {
        const val THRONE_RANGE = 4
    }
}
