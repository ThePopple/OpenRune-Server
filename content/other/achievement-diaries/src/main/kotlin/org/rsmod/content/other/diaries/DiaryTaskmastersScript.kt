package org.rsmod.content.other.diaries

import jakarta.inject.Inject
import org.rsmod.api.player.dialogue.Dialogue
import org.rsmod.api.script.onOpNpc1
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class DiaryTaskmastersScript
@Inject
constructor(private val diaries: Diaries, private val rewards: DiaryRewards) : PluginScript() {
    override fun ScriptContext.startup() {
        for (diary in diaries.all) {
            if (diary.taskmaster != HAS_OWN_DIALOGUE) {
                onOpNpc1(diary.taskmaster) { startDialogue(it.npc) { taskmaster(diary) } }
            }
        }
    }

    private suspend fun Dialogue.taskmaster(diary: Diary) {
        chatNpc(happy, "Hello! I'm the taskmaster for the ${diary.name} Achievement Diary.")
        when (
            choice3(
                "What is the Achievement Diary?",
                1,
                "I'd like to claim my diary rewards.",
                2,
                "Goodbye.",
                3,
            )
        ) {
            1 -> {
                chatPlayer(quiz, "What is the Achievement Diary?")
                chatNpc(
                    happy,
                    "It's a list of things to achieve around ${diary.name}. Finish every task in " +
                        "a tier and come and see me for your reward.",
                )
            }
            2 -> {
                chatPlayer(happy, "I'd like to claim my diary rewards.")
                with(rewards) { claimDiaryRewards(diary.taskmaster) }
            }
            else -> chatPlayer(happy, "Goodbye.")
        }
    }

    private companion object {
        const val HAS_OWN_DIALOGUE = "npc.white_knight_diary"
    }
}
