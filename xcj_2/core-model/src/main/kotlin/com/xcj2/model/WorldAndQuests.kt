package com.xcj2.model

import kotlinx.serialization.Serializable

@Serializable
data class DropEntry(
    val itemId: String,
    val qty: Int = 1,
    val dropChancePct: Int = 100
)

@Serializable
data class EnemyDefinition(
    val id: String,
    val name: String,
    val templateType: Int, // 0..5 corresponding to T0..T5
    val baseLevel: Int,
    val regionTag: String,
    val spriteId: String,
    val maxShield: Int = 0,
    val weaknesses: List<Element> = emptyList(),
    val immunities: List<Element> = emptyList(),
    val skillIds: List<String> = emptyList(),
    val expReward: Int = 50,
    val goldReward: Int = 30,
    val drops: List<DropEntry> = emptyList()
)

@Serializable
data class BossAiRule(
    val condition: String,
    val action: String, // TELEGRAPH_ULTIMATE | CAST | WEIGHTED_POOL
    val skillId: String? = null,
    val weightedSkills: Map<String, Int> = emptyMap(),
    val breakToCancel: Boolean = false,
    val weight: Int = 100
)

@Serializable
data class BossPhase(
    val phaseIndex: Int,
    val hpMinPct: Int,
    val hpMaxPct: Int,
    val stanceCycle: List<String> = emptyList(),
    val cycleTurns: Int = 3,
    val shieldReset: Int? = null,
    val onEnterEvent: String? = null,
    val rules: List<BossAiRule> = emptyList()
)

@Serializable
data class BossDefinition(
    val id: String,
    val name: String,
    val level: Int,
    val maxHp: Int,
    val pAtk: Int,
    val pDef: Int,
    val mAtk: Int,
    val mDef: Int,
    val spd: Int,
    val maxShield: Int,
    val weaknesses: List<Element>,
    val immunities: List<Element> = emptyList(),
    val chapterOrQuest: String,
    val roomId: String,
    val spriteId: String,
    val retreatAtHpPct: Int? = null,
    val phases: List<BossPhase>,
    val expReward: Int,
    val goldReward: Int,
    val starStoneReward: Int = 0,
    val drops: List<DropEntry> = emptyList()
)

@Serializable
data class QuestTracker(
    val mapId: String,
    val x: Int,
    val y: Int
)

@Serializable
data class QuestStage(
    val stageId: Int,
    val objective: String,
    val tracker: QuestTracker? = null
)

@Serializable
data class QuestReward(
    val exp: Int = 0,
    val money: Int = 0,
    val starStone: Int = 0,
    val unlockXingXiu: String? = null,
    val unlockHero: String? = null,
    val items: List<ItemStack> = emptyList()
)

@Serializable
data class QuestDefinition(
    val id: String,
    val category: String, // MAIN | SIDE | DAILY
    val title: String,
    val chapterUnlock: String,
    val isMissable: Boolean = false,
    val fallbackRedirectScene: String? = null,
    val summary: String,
    val stages: List<QuestStage>,
    val rewards: QuestReward = QuestReward()
)

@Serializable
data class GlossaryTerm(
    val id: String,
    val title: String,
    val shortSummary: String,
    val category: String
)

@Serializable
data class DoorDefinition(
    val id: String,
    val x: Int,
    val y: Int,
    val targetRoomId: String,
    val targetX: Int = 4,
    val targetY: Int = 4,
    val requireRift: Boolean = false,
    val unlockCondition: String? = null
)

@Serializable
data class ChestDefinition(
    val chestId: String,
    val roomId: String,
    val x: Int,
    val y: Int,
    val tier: String, // NORMAL | RARE | RIFT
    val gold: Int = 0,
    val starStone: Int = 0,
    val items: List<ItemStack> = emptyList()
)

@Serializable
data class NpcPlacement(
    val npcId: String,
    val name: String,
    val x: Int,
    val y: Int,
    val spriteId: String,
    val scriptId: String,
    val showCondition: String? = null
)

@Serializable
data class RoomDefinition(
    val roomId: String,
    val sceneId: String,
    val sceneName: String,
    val roomName: String,
    val width: Int,
    val height: Int,
    val tilesetSource: String,
    val bgmId: String,
    val isSafeZone: Boolean = false,
    val encounterMinLv: Int = 1,
    val encounterMaxLv: Int = 1,
    val encounterEnemyIds: List<String> = emptyList(),
    val hasFastTravelAnchor: Boolean = false,
    val doors: List<DoorDefinition> = emptyList(),
    val chests: List<ChestDefinition> = emptyList(),
    val npcs: List<NpcPlacement> = emptyList()
)
