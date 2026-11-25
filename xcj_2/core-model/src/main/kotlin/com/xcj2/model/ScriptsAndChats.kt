package com.xcj2.model

import kotlinx.serialization.Serializable

/**
 * 42-opcode structured AST for the Kotlin coroutine ScriptRunner.
 */
@Serializable
data class ScriptTrigger(
    val type: String, // AUTO_ENTER | INTERACT_ACTOR | TRIGGER_ZONE | MANUAL
    val actorId: String? = null,
    val roomId: String? = null,
    val condition: String? = null,
    val once: Boolean = true
)

@Serializable
data class ChoiceOption(
    val id: String,
    val text: String,
    val condition: String? = null,
    val effects: List<ScriptStep> = emptyList(),
    val steps: List<ScriptStep> = emptyList()
)

@Serializable
data class ScriptStep(
    val op: String,
    // Dialogue / Presentation
    val speaker: String? = null,
    val portrait: String? = null,
    val emotion: String? = null,
    val side: String? = null,
    val text: String? = null,
    val glossaryTags: List<String> = emptyList(),
    val cgId: String? = null,
    val bannerTitle: String? = null,
    val bannerSubtitle: String? = null,
    // Flow / Branching
    val prompt: String? = null,
    val options: List<ChoiceOption> = emptyList(),
    val condition: String? = null,
    val thenSteps: List<ScriptStep> = emptyList(),
    val elseSteps: List<ScriptStep> = emptyList(),
    val cases: Map<String, List<ScriptStep>> = emptyMap(),
    val switchExpr: String? = null,
    val actions: List<ScriptStep> = emptyList(),
    val targetScriptId: String? = null,
    val durationMs: Long = 0L,
    // Camera / FX / World
    val x: Int? = null,
    val y: Int? = null,
    val intensity: Int = 0,
    val effect: String? = null,
    val riftEnabled: Boolean? = null,
    val actorId: String? = null,
    val anim: String? = null,
    val mapId: String? = null,
    // Audio
    val bgmId: String? = null,
    val sfxId: String? = null,
    // RPG Operations
    val heroId: String? = null,
    val minLevel: Int? = null,
    val xingXiuId: String? = null,
    val itemId: String? = null,
    val qty: Int = 1,
    val gold: Int = 0,
    val exp: Int = 0,
    val starStone: Int = 0,
    val battleId: String? = null,
    val allowFlee: Boolean = true,
    val canLose: Boolean = false,
    val shopId: String? = null,
    // Story state / Social / Endings
    val key: String? = null,
    val boolValue: Boolean? = null,
    val delta: Int = 0,
    val questId: String? = null,
    val toStage: Int? = null,
    val chatId: String? = null,
    val mode: String? = null,
    val endingId: String? = null
)

@Serializable
data class ScriptDocument(
    val scriptId: String,
    val chapter: String = "M00",
    val trigger: ScriptTrigger = ScriptTrigger(type = "MANUAL"),
    val steps: List<ScriptStep>
)

@Serializable
data class ChatReplyOption(
    val id: String,
    val text: String,
    val bondDelta: Map<String, Int> = emptyMap(),
    val statDelta: Map<String, Int> = emptyMap(),
    val replyChain: List<PhoneChatMessage> = emptyList()
)

@Serializable
data class PhoneChatMessage(
    val type: String, // SYSTEM | MSG | STICKER | VOICE_TO_TEXT | PLAYER_REPLY
    val sender: String? = null,
    val senderName: String? = null,
    val delayMs: Long = 600L,
    val text: String? = null,
    val stickerId: String? = null,
    val durationSec: Int = 0,
    val options: List<ChatReplyOption> = emptyList()
)

@Serializable
data class PhoneChatDocument(
    val chatId: String,
    val title: String,
    val channel: String = "XINGXIU_GROUP",
    val unlockCondition: String? = null,
    val messages: List<PhoneChatMessage>
)
