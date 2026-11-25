package com.xcj2.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xcj2.app.GameUiState
import com.xcj2.app.GameViewModel
import com.xcj2.script.ConditionEvaluator
import com.xcj2.script.PhoneChatEngine

@Composable
fun PhoneChatScreen(vm: GameViewModel, state: GameUiState) {
    val ws = state.worldState
    val chats = vm.db.chats.values.filter {
        it.chatId in ws.unlockedChats ||
            (!it.unlockCondition.isNullOrBlank() && ConditionEvaluator.evaluate(it.unlockCondition, ws))
    }
    val selectedChat = state.selectedChatId?.let { vm.db.chats[it] } ?: chats.firstOrNull()
    val scrollBg = rememberAssetBitmap("xcj1_hd/img_41.png")

    Box(modifier = Modifier.fillMaxSize()) {
        if (scrollBg != null) {
            Image(
                bitmap = scrollBg,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(Modifier.fillMaxSize().background(Color(0xFF1D150F)))
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left Channel Scroll List
            GuofengParchmentBox(
                modifier = Modifier.width(256.dp).fillMaxHeight(),
                contentPadding = PaddingValues(12.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GuofengThickText(
                            text = "星宿飞书群 (${chats.size})",
                            fontSize = 15.sp,
                            color = GuofengColors.ImperialGold
                        )
                        GuofengReturnButton(onClick = { vm.closeOverlayToWorld() }, size = 38.dp)
                    }
                    Spacer(Modifier.height(8.dp))
                    if (chats.isEmpty()) {
                        Text("推进序章遇见房日兔后解锁群聊传书！", color = GuofengColors.InkMid, fontSize = 12.sp)
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(chats) { ch ->
                                val isSel = ch.chatId == selectedChat?.chatId
                                val unread = ch.chatId !in ws.readChats
                                GuofengMenuStrip(
                                    label = (if (unread) "● " else "") + ch.title,
                                    selected = isSel,
                                    onClick = { vm.selectPhoneChat(ch.chatId) },
                                    modifier = Modifier.fillMaxWidth(),
                                    height = 38.dp,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            // Right Chat Transcript Parchment
            GuofengParchmentBox(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                contentPadding = PaddingValues(14.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    if (selectedChat == null) {
                        Text("请选择左侧传书话题", color = GuofengColors.InkMid, fontSize = 13.sp)
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0x283A2616), RoundedCornerShape(3.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedChat.title,
                                color = GuofengColors.CrimsonSeal,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                        }
                        Spacer(Modifier.height(8.dp))

                        val visible = PhoneChatEngine.visibleMessages(selectedChat, ws.chatReplySelections[selectedChat.chatId])
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(visible) { msg ->
                                when (msg.type) {
                                    "SYSTEM" -> {
                                        Text(
                                            text = "— ${msg.text.orEmpty()} —",
                                            color = GuofengColors.InkMuted,
                                            fontSize = 11.sp,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    "PLAYER_REPLY" -> {
                                        GuofengParchmentBox(
                                            compact = true,
                                            darkInk = true,
                                            contentPadding = PaddingValues(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                GuofengThickText(
                                                    text = "择一言回复：",
                                                    fontSize = 12.sp,
                                                    color = GuofengColors.ImperialGold
                                                )
                                                msg.options.forEach { opt ->
                                                    GuofengMenuStrip(
                                                        label = opt.text,
                                                        selected = false,
                                                        height = 38.dp,
                                                        fontSize = 12.sp,
                                                        modifier = Modifier.fillMaxWidth(),
                                                        onClick = { vm.replyInPhoneChat(selectedChat.chatId, opt) }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    else -> {
                                        val isFang = msg.sender == "fang"
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(
                                                    if (isFang) Color(0x28217A6E) else Color(0x40FFFFFF),
                                                    RoundedCornerShape(4.dp)
                                                )
                                                .border(
                                                    1.dp,
                                                    if (isFang) GuofengColors.JadeTeal else GuofengColors.BevelHighlight,
                                                    RoundedCornerShape(4.dp)
                                                )
                                                .padding(9.dp),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            PortraitAvatar(
                                                portraitKey = msg.sender,
                                                fallbackLabel = msg.senderName ?: msg.sender.orEmpty(),
                                                modifier = Modifier.size(44.dp),
                                                circle = true
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = msg.senderName ?: msg.sender.orEmpty(),
                                                    color = if (isFang) Color(0xFF135C54) else GuofengColors.CrimsonSeal,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp
                                                )
                                                Spacer(Modifier.height(2.dp))
                                                val body = if (msg.type == "VOICE_TO_TEXT") {
                                                    "[传音 ${msg.durationSec}秒] ${msg.text.orEmpty()}"
                                                } else {
                                                    msg.text.orEmpty()
                                                }
                                                Text(
                                                    text = body,
                                                    color = GuofengColors.InkDark,
                                                    fontSize = 13.sp,
                                                    lineHeight = 19.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
