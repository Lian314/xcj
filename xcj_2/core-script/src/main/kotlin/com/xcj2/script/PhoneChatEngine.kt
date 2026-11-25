package com.xcj2.script

import com.xcj2.model.ChatReplyOption
import com.xcj2.model.PhoneChatDocument
import com.xcj2.model.PhoneChatMessage
import com.xcj2.model.WorldState

/**
 * Interactive PhoneChat ("星宿互助群") state reducer.
 */
object PhoneChatEngine {

    fun visibleMessages(chat: PhoneChatDocument, selectedReplyId: String?): List<PhoneChatMessage> {
        val out = mutableListOf<PhoneChatMessage>()
        for (msg in chat.messages) {
            if (msg.type == "PLAYER_REPLY") {
                if (selectedReplyId != null) {
                    val chosen = msg.options.firstOrNull { it.id == selectedReplyId }
                    if (chosen != null) {
                        out += PhoneChatMessage(
                            type = "MSG",
                            sender = "fang",
                            senderName = "早八剑仙(在线求捞)",
                            text = chosen.text
                        )
                        out += chosen.replyChain
                    }
                } else {
                    out += msg
                    break
                }
            } else {
                out += msg
            }
        }
        return out
    }

    fun applyReply(
        state: WorldState,
        chatId: String,
        option: ChatReplyOption
    ): WorldState {
        var b = state.bond
        option.bondDelta.forEach { (who, d) ->
            b = when (who) {
                "wanqing" -> b.copy(wanqing = (b.wanqing + d).coerceIn(0, 100))
                "xiyu" -> b.copy(xiyu = (b.xiyu + d).coerceIn(0, 100))
                "team" -> b.copy(team = (b.team + d).coerceIn(0, 100))
                "lu" -> b.copy(lu = (b.lu + d).coerceIn(0, 100))
                "muyunfeng" -> b.copy(muyunfeng = (b.muyunfeng + d).coerceIn(0, 100))
                "su" -> b.copy(su = (b.su + d).coerceIn(0, 100))
                else -> b
            }
        }
        var st = state.stats
        option.statDelta.forEach { (k, d) ->
            st = when (k) {
                "humanity_spark" -> st.copy(humanitySpark = (st.humanitySpark + d).coerceIn(0, 100))
                "celestial_order" -> st.copy(celestialOrder = (st.celestialOrder + d).coerceIn(0, 100))
                "dual_harmony" -> st.copy(dualHarmony = (st.dualHarmony + d).coerceIn(0, 100))
                else -> st
            }
        }
        return state.copy(
            bond = b,
            stats = st,
            readChats = state.readChats + chatId,
            chatReplySelections = state.chatReplySelections + (chatId to option.id)
        )
    }

    fun unreadCount(state: WorldState, allChats: Map<String, PhoneChatDocument>): Int {
        val eligible = allChats.values.filter { chat ->
            chat.chatId in state.unlockedChats ||
                (!chat.unlockCondition.isNullOrBlank() && ConditionEvaluator.evaluate(chat.unlockCondition, state))
        }
        return eligible.count { it.chatId !in state.readChats }
    }
}
