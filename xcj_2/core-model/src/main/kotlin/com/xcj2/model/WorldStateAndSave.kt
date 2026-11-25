package com.xcj2.model

import kotlinx.serialization.Serializable

@Serializable
data class StoryStats(
    val humanitySpark: Int = 10,
    val celestialOrder: Int = 10,
    val dualHarmony: Int = 20
)

@Serializable
data class BondStats(
    val wanqing: Int = 20,
    val xiyu: Int = 20,
    val team: Int = 30,
    val lu: Int = 30,
    val muyunfeng: Int = 30,
    val su: Int = 30
)

@Serializable
data class WorldState(
    val currentRoomId: String = "S00:R01",
    val playerX: Int = 6,
    val playerY: Int = 7,
    val riftModeActive: Boolean = false,
    val swordFlightActive: Boolean = false,
    val currentChapter: String = "M00",
    val gold: Long = 38L, // Prologue gag: Fang Tianya starts with 38 RMB!
    val starStone: Int = 10,
    val workshopLevel: Int = 1,
    val activePartyIds: List<String> = listOf("fang", "lu"),
    val reservePartyIds: List<String> = emptyList(),
    val heroes: Map<String, HeroRuntimeState> = emptyMap(),
    val ownedXingXiu: Map<String, XingXiuRuntimeState> = emptyMap(),
    val inventory: Map<String, Int> = emptyMap(),
    val weaponEnhanceMap: Map<String, Int> = emptyMap(),
    val questStages: Map<String, Int> = mapOf("M00" to 1),
    val completedQuests: Set<String> = emptySet(),
    val openedChests: Set<String> = emptySet(),
    val triggeredScripts: Set<String> = emptySet(),
    val unlockedAnchors: Set<String> = setOf("S00:R01"),
    val unlockedChats: Set<String> = emptySet(),
    val readChats: Set<String> = emptySet(),
    val chatReplySelections: Map<String, String> = emptyMap(),
    val flags: Map<String, Boolean> = emptyMap(),
    val stats: StoryStats = StoryStats(),
    val bond: BondStats = BondStats(),
    val unlockedEndings: Set<EndingId> = emptySet(),
    val battlesWon: Int = 0
) {
    val xingXiuCount: Int get() = ownedXingXiu.size
}

@Serializable
data class SaveSlotSummary(
    val slotId: String,
    val chapterTitle: String,
    val roomName: String,
    val leadHeroLevel: Int,
    val xingXiuCount: Int,
    val activeHeroIds: List<String>,
    val playTimeSeconds: Long,
    val savedAtEpochMs: Long
)

@Serializable
data class SaveGamePayload(
    val worldState: WorldState,
    val playTimeSeconds: Long = 0L
)

@Serializable
data class SaveGameEnvelope(
    val schemaVersion: Int = 1,
    val savedAtEpochMs: Long,
    val playTimeSeconds: Long,
    val checksumSha256: String,
    val summary: SaveSlotSummary,
    val payloadJson: String
)

@Serializable
data class MetaProfile(
    val unlockedEndings: Set<EndingId> = emptySet(),
    val discoveredXingXiu: Set<String> = emptySet(),
    val defeatedBosses: Set<String> = emptySet(),
    val ngPlusUnlocked: Boolean = false,
    val useRetroPortraits: Boolean = false
)
