package org.rsmod.content.areas.city.rellekka.npcs

import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import jakarta.inject.Inject
import org.rsmod.api.invtx.add
import org.rsmod.api.invtx.delete
import org.rsmod.api.invtx.invTransaction
import org.rsmod.api.invtx.select
import org.rsmod.api.player.dialogue.Dialogue
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.random.GameRandom
import org.rsmod.api.script.onOpNpc1
import org.rsmod.api.script.onOpNpc3
import org.rsmod.api.script.onOpNpcU
import org.rsmod.api.shops.Shops
import org.rsmod.api.table.FremennikArmourRow
import org.rsmod.content.quest.manager.QuestRequirements
import org.rsmod.game.entity.Npc
import org.rsmod.game.entity.Player
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

private const val SKULGRIMEN = "npc.viking_weapons_salesman"
private const val PEER = "npc.viking_peer"
private const val SIGLI = "npc.viking_sigli"
private const val DAGANNOTH_HIDE = "obj.dagganoth_hide"
private const val COINS = "obj.coins"

class FremennikArmourMakers
@Inject
constructor(private val shops: Shops, private val random: GameRandom) : PluginScript() {
    private val recipesByMaker = FremennikArmourRow.all().groupBy { it.makerGameval }

    override fun ScriptContext.startup() {
        onOpNpc1(SKULGRIMEN) { startDialogue(it.npc) { skulgrimen(it.npc) } }
        onOpNpc3(SKULGRIMEN) { trade(it.npc) }
        onOpNpc1(PEER) { startDialogue(it.npc) { peer() } }
        onOpNpc1(SIGLI) { startDialogue(it.npc) { sigli() } }
        for ((maker, recipes) in recipesByMaker) {
            onOpNpcU(maker) {
                if (recipes.none { recipe -> recipe.partGameval == it.objType.internalName }) {
                    mes("Nothing interesting happens.")
                    return@onOpNpcU
                }
                startDialogue(it.npc) {
                    when {
                        isFremennik() -> armourMenu(maker)
                        maker == PEER -> peerRefusesOuterlander()
                        maker == SIGLI -> sigliRefusesOuterlander()
                        else -> skulgrimenRefusesOuterlander()
                    }
                }
            }
        }
    }

    private fun ProtectedAccess.trade(npc: Npc) {
        if (!player.isFremennik()) {
            mes("Only Fremenniks may purchase weapons and armour here.")
            return
        }
        player.openBattleGear(npc)
    }

    private suspend fun Dialogue.skulgrimen(npc: Npc) {
        if (!isFremennik()) {
            chatPlayer(happy, "Hello!")
            skulgrimenRefusesOuterlander()
            return
        }
        chatNpc(happy, "Hello again ${player.displayName}. Come to see what's for sale?")
        if (hasPartFor(SKULGRIMEN) && asksForArmour("Rock-shell Armour", "Skulgrimen's Battle Gear")) {
            armourRequest(SKULGRIMEN)
            return
        }
        player.openBattleGear(npc)
    }

    private suspend fun Dialogue.skulgrimenRefusesOuterlander() {
        chatNpc(
            neutral,
            "Sorry. I can't sell weapons to outerlanders. Wouldn't be right. Against our beliefs.",
        )
    }

    private suspend fun Dialogue.peer() {
        val armour =
            hasPartFor(PEER) && asksForArmour("Wallasalki Bone Armour", "The Fremennik Trials")
        when {
            armour && isFremennik() -> armourRequest(PEER)
            armour -> {
                chatPlayer(quiz, PEER_REQUEST)
                peerRefusesOuterlander()
            }
            isFremennik() -> {
                chatPlayer(happy, "Hello Peer.")
                chatNpc(
                    happy,
                    "Greetings to you ${player.displayName}! What brings you to see me again?",
                )
                when (
                    choice3(
                        "Can you tell my future?",
                        1,
                        "Can you bank my stuff?",
                        2,
                        "Nothing really.",
                        3,
                    )
                ) {
                    1 -> peerPrediction()
                    2 -> {
                        chatPlayer(quiz, "Can you bank my stuff?")
                        openPeerDepositBox()
                    }
                    else -> {
                        chatPlayer(neutral, "Nothing really, I just stopped by to say hello.")
                        chatNpc(happy, "Well, hello to you too!")
                    }
                }
            }
            else ->
                chatNpc(neutral, "I have no interest in talking to you just now outerlander.")
        }
    }

    private suspend fun Dialogue.peerPrediction() {
        chatPlayer(quiz, "I was wondering if you could give me a reading on my future...?")
        chatNpc(
            neutral,
            "Ah, you would like a prediction? I do not see that that would be so difficult... " +
                "wait a moment...",
        )
        delay(3)
        val prediction =
            when (random.of(6)) {
                0 -> "The enemy called ${random.pick(LUCKY_ENEMIES)} is your lucky totem this day."
                1 ->
                    "The stars tell me that you should use a ${random.pick(LUCKY_WEAPONS)} in " +
                        "combat today."
                2 -> "The place called ${random.pick(LUCKY_PLACES)} will be worth your time to visit."
                3 -> "You would be wise to train the skill ${random.pick(LUCKY_SKILLS)} today."
                4 -> "The colour ${random.pick(LUCKY_COLOURS)} will bring you luck this day."
                else -> "You will find luck today with the number ${random.pick(LUCKY_NUMBERS)}."
            }
        chatNpc(happy, "Here is your prediction: $prediction")
    }

    private suspend fun Dialogue.peerRefusesOuterlander() {
        chatNpc(
            neutral,
            "I see great things in your future outerlander, but I will not go against the wishes " +
                "of the tribe, and will not make armour for an outerlander.",
        )
        chatNpc(
            neutral,
            "You may try and gain a dispensation from Chieftain Brundt, but I suspect you will " +
                "be unsuccessful...",
        )
    }

    private suspend fun Dialogue.sigli() {
        val hasHide = hasPartFor(SIGLI)
        when {
            hasHide && isFremennik() -> armourRequest(SIGLI)
            hasHide -> {
                chatPlayer(quiz, SIGLI_REQUEST)
                sigliRefusesOuterlander()
            }
            isFremennik() -> {
                chatPlayer(happy, "Hello again Sigli.")
                chatNpc(happy, "Hello again to you ${player.displayName}. How goes the hunt?")
                chatPlayer(
                    confused,
                    "The hunt? I've already done your task! That's why I'm a Fremennik now!",
                )
                chatNpc(
                    neutral,
                    "You think so do you? The Draugen is always out there, just as I and my " +
                        "hunters are always on its trail to keep it at bay.",
                )
                chatNpc(neutral, "The hunt will never end until I do.")
            }
            else ->
                chatNpc(
                    neutral,
                    "I do not speak to outerlanders. If you have anything of import to say, go " +
                        "and speak to the Chieftain.",
                )
        }
    }

    private suspend fun Dialogue.sigliRefusesOuterlander() {
        chatNpc(
            neutral,
            "My apologies outerlander, but we are forbidden by decree to communicate with those " +
                "not of our tribe, and this includes making armour for you.",
        )
        chatNpc(
            neutral,
            "I suggest you speak to Brundt, our chieftain. He resides in the longhall and speaks " +
                "for us all.",
        )
    }

    private suspend fun Dialogue.asksForArmour(armour: String, other: String): Boolean =
        choice2(armour, true, other, false, title = "What would you like to ask about?")

    private suspend fun Dialogue.armourRequest(maker: String) {
        val request =
            when (maker) {
                PEER -> PEER_REQUEST
                SIGLI -> SIGLI_REQUEST
                else -> SKULGRIMEN_REQUEST
            }
        chatPlayer(quiz, request)
        armourMenu(maker)
    }

    private suspend fun Dialogue.armourMenu(maker: String) {
        val (helm, legs, body) = recipesByMaker.getValue(maker).sortedBy { it.hides }
        while (true) {
            chatNpc(happy, armourPrompt(maker))
            val recipe =
                choice4(
                    "A fine helm",
                    helm,
                    "Sturdy bodyarmour",
                    body,
                    "Powerful leg armour",
                    legs,
                    "Nothing",
                    null,
                )
            if (recipe == null) {
                chatPlayer(neutral, "Actually, I don't want anything.")
                chatNpc(neutral, "As you wish.")
                return
            }
            chatNpc(neutral, recipe.priceLine)
            while (choice2("YES", true, "NO", false)) {
                if (!access.makeFremennikArmour(recipe)) {
                    chatNpc(sad, recipe.missingLine)
                    return
                }
                chatNpc(happy, recipe.madeLine)
            }
        }
    }

    private fun Dialogue.armourPrompt(maker: String): String =
        when (maker) {
            PEER ->
                "As you wish, ${player.displayName}. What kind of armour were you thinking of " +
                    "exactly?"
            else -> "That is fine, ${player.displayName}. What type of armour were you looking for?"
        }

    private fun Dialogue.hasPartFor(maker: String): Boolean =
        recipesByMaker.getValue(maker).any { it.partGameval in player.inv }

    private fun Dialogue.isFremennik(): Boolean = player.isFremennik()

    private fun Player.isFremennik(): Boolean =
        QuestRequirements.hasCompleted(this, "quest_fremenniktrials")

    private fun Player.openBattleGear(npc: Npc) {
        shops.open(this, npc, "Skulgrimen's Battle Gear", "inv.viking_weapons_shop")
    }

    private companion object {
        val LUCKY_ENEMIES =
            listOf(
                "fire giant",
                "ghost",
                "goblin",
                "green dragon",
                "hobgoblin",
                "lesser demon",
                "moss giant",
                "ogre",
                "skeleton",
                "zombie",
            )
        val LUCKY_WEAPONS =
            listOf(
                "battleaxe",
                "crossbow",
                "dagger",
                "javelin",
                "long sword",
                "mace",
                "scimitar",
                "short sword",
                "spear",
                "warhammer",
            )
        val LUCKY_PLACES =
            listOf(
                "Al Kharid",
                "Ardougne",
                "Burthorpe",
                "Canifis",
                "Falador",
                "Karamja",
                "Varrock",
                "The Wilderness",
                "Yanille",
            )
        val LUCKY_SKILLS =
            listOf(
                "Agility",
                "Cooking",
                "Crafting",
                "Fishing",
                "Fletching",
                "Herblore",
                "Mining",
                "Runecrafting",
                "Smithing",
                "Thieving",
            )
        val LUCKY_COLOURS =
            listOf(
                "black",
                "blue",
                "brown",
                "cyan",
                "green",
                "pink",
                "purple",
                "red",
                "white",
                "yellow",
            )
        val LUCKY_NUMBERS =
            listOf("one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten")

        const val PEER_REQUEST =
            "Hello there. I have some wallasalki bone fragments, and I understand you may be able " +
                "to use them to make some armour for me...?"
        const val SIGLI_REQUEST =
            "Hello there. I have some spined dagannoth hides, and believe you might be able to " +
                "make an armour of them for me...?"
        const val SKULGRIMEN_REQUEST =
            "Hello there. I have some rock-shell pieces, and believe you might be able to make an " +
                "armour of them for me...?"
    }
}

fun ProtectedAccess.makeFremennikArmour(recipe: FremennikArmourRow): Boolean =
    player
        .invTransaction(inv) {
            val target = select(inv)
            delete(target, DAGANNOTH_HIDE.asRSCM(RSCMType.OBJ), recipe.hides)
            delete(target, recipe.partGameval.asRSCM(RSCMType.OBJ), count = 1)
            delete(target, COINS.asRSCM(RSCMType.OBJ), recipe.fee)
            add(target, recipe.productGameval.asRSCM(RSCMType.OBJ), count = 1)
        }
        .success
