package com.xcj2.model

import kotlinx.serialization.Serializable

@Serializable
data class SkillDefinition(
    val id: String,
    val name: String,
    val category: SkillCategory,
    val element: Element = Element.NONE,
    val targetScope: TargetScope = TargetScope.SINGLE_ENEMY,
    val coefPct: Int = 100,
    val hitCount: Int = 1,
    val mpCost: Int = 0,
    val breakValue: Int = 0,
    val ignoreBreakWeakness: Boolean = false,
    val defIgnoreRatio: Double = 0.0,
    val guaranteedCrit: Boolean = false,
    val healFormulaType: HealFormulaType = HealFormulaType.NONE,
    val healRatio: Double = 0.0,
    val shieldMaxHpRatio: Double = 0.0,
    val mpRestoreRatio: Double = 0.0,
    val reviveTarget: Boolean = false,
    val applyStatusId: String? = null,
    val applyStatusChancePct: Int = 0,
    val applyStatusStacks: Int = 1,
    val applyStatusTurns: Int = 3,
    val cleanseNegative: Boolean = false,
    val dispelPositive: Boolean = false,
    val detonateDots: Boolean = false,
    val bonusPerDebuffPct: Int = 0,
    val implantWeakness: Boolean = false,
    val stanceToggle: Boolean = false,
    val comboMembers: List<String> = emptyList(),
    val descriptionTemplate: String,
    val templateParams: Map<String, Int> = emptyMap()
)

@Serializable
data class StatusEffectDefinition(
    val id: String,
    val name: String,
    val polarity: StatusPolarity,
    val maxStacks: Int = 1,
    val defaultDuration: Int = 3,
    val effectKind: String,
    val valuePct: Int = 0,
    val element: Element = Element.NONE,
    val descriptionTemplate: String
)

@Serializable
data class ActiveStatus(
    val statusId: String,
    val polarity: StatusPolarity,
    val stacks: Int = 1,
    val remainingTurns: Int = 3,
    val sourceAtk: Int = 0
)

@Serializable
data class WeaponDefinition(
    val id: String,
    val name: String,
    val weaponType: WeaponType,
    val tier: Int,
    val reqLevel: Int,
    val plus9StatusId: String,
    val nextTierWeaponId: String? = null,
    val buyPrice: Int = 0,
    val sourceHint: String = ""
)

@Serializable
data class ArmorPieceDefinition(
    val id: String,
    val name: String,
    val setId: String,
    val slot: ArmorSlot,
    val reqLevel: Int,
    val bonusHp: Int = 0,
    val bonusMp: Int = 0,
    val bonusPDef: Int = 0,
    val bonusMDef: Int = 0,
    val bonusSpd: Int = 0,
    val buyPrice: Int = 0
)

@Serializable
data class ArmorSetDefinition(
    val id: String,
    val name: String,
    val reqLevel: Int,
    val setCategory: String,
    val twoPieceSummary: String,
    val fivePieceSummary: String,
    val twoPieceStatusId: String? = null,
    val fivePieceStatusId: String? = null,
    val twoPieceStats: Map<String, Int> = emptyMap(),
    val fivePieceStats: Map<String, Int> = emptyMap(),
    val sourceHint: String = ""
)

@Serializable
data class ConsumableDefinition(
    val id: String,
    val name: String,
    val category: ItemCategory,
    val description: String,
    val buyPrice: Int = 0,
    val sellPrice: Int = 0,
    val hpFlat: Int = 0,
    val hpPct: Int = 0,
    val mpFlat: Int = 0,
    val mpPct: Int = 0,
    val allAllies: Boolean = false,
    val revive: Boolean = false,
    val cleanse: Boolean = false,
    val dispelEnemy: Boolean = false,
    val breakAllAmount: Int = 0,
    val comboGain: Int = 0,
    val xingXiuApRestore: Int = 0,
    val xingXiuUpgradeToLevel: Int = 0,
    val permStatType: String? = null,
    val permStatValue: Int = 0
)

@Serializable
data class MaterialDefinition(
    val id: String,
    val name: String,
    val tier: Int,
    val element: Element = Element.NONE,
    val buyPrice: Int = 0,
    val description: String = ""
)

@Serializable
data class ItemStack(
    val itemId: String,
    val qty: Int
)

@Serializable
data class WorkshopRecipe(
    val id: String,
    val outputItemId: String,
    val outputQty: Int = 1,
    val reqWorkshopLevel: Int = 1,
    val goldCost: Int = 0,
    val starStoneCost: Int = 0,
    val ingredients: List<ItemStack>
)

@Serializable
data class ShopDefinition(
    val id: String,
    val name: String,
    val roomId: String,
    val shopkeeper: String,
    val stockItemIds: List<String>
)
