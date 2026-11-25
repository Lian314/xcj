package com.xcj2.model

import kotlinx.serialization.Serializable

@Serializable
data class StatGrowth(
    val baseHp: Int,
    val hpGrowth: Int,
    val baseMp: Int,
    val mpGrowth: Int,
    val basePAtk: Int,
    val pAtkGrowth: Int,
    val basePDef: Int,
    val pDefGrowth: Int,
    val baseMAtk: Int,
    val mAtkGrowth: Int,
    val baseMDef: Int,
    val mDefGrowth: Int,
    val baseSpd: Int,
    val spdGrowth: Int,
    val baseCritPct: Int
)

@Serializable
data class SkillUnlockEntry(
    val learnLevel: Int,
    val skillId: String
)

@Serializable
data class HeroDefinition(
    val id: String,
    val index: Int,
    val name: String,
    val chatNickname: String,
    val weaponType: WeaponType,
    val roleSummary: String,
    val portraitKey: String,
    val defaultWeaponId: String,
    val reserveEntryEffect: String,
    val growth: StatGrowth,
    val skills: List<SkillUnlockEntry>
)

@Serializable
data class PermanentBonusStats(
    val hp: Int = 0,
    val mp: Int = 0,
    val pAtk: Int = 0,
    val pDef: Int = 0,
    val mAtk: Int = 0,
    val mDef: Int = 0,
    val spd: Int = 0
)

@Serializable
data class EquippedWeapon(
    val weaponId: String,
    val enhanceLevel: Int = 0
)

@Serializable
data class EquipmentLoadout(
    val weapon: EquippedWeapon? = null,
    val armor: String? = null,
    val belt: String? = null,
    val boots: String? = null,
    val necklace: String? = null,
    val ring: String? = null
) {
    fun allArmorIds(): List<String> = listOfNotNull(armor, belt, boots, necklace, ring)
}

@Serializable
data class HeroRuntimeState(
    val heroId: String,
    val level: Int = 1,
    val exp: Long = 0L,
    val currentHp: Int = 120,
    val currentMp: Int = 60,
    val currentSp: Int = 0,
    val unlocked: Boolean = false,
    val equipment: EquipmentLoadout = EquipmentLoadout(),
    val equippedXingXiuId: String? = null,
    val equippedMantras: List<String> = emptyList(),
    val permanentBonus: PermanentBonusStats = PermanentBonusStats()
)

@Serializable
data class ComputedStats(
    val maxHp: Int,
    val maxMp: Int,
    val pAtk: Int,
    val pDef: Int,
    val mAtk: Int,
    val mDef: Int,
    val spd: Int,
    val critPct: Int,
    val critDamageBonusPct: Int = 0,
    val dodgePct: Int = 0,
    val physDamageBonusPct: Int = 0,
    val magicDamageBonusPct: Int = 0,
    val elementBonusPct: Map<Element, Int> = emptyMap(),
    val physDamageReduceRatio: Double = 0.0,
    val magicDamageReduceRatio: Double = 0.0,
    val allDamageReduceRatio: Double = 0.0,
    val defIgnoreRatio: Double = 0.0,
    val mDefIgnoreRatio: Double = 0.0,
    val mpCostReduceRatio: Double = 0.0,
    val healBonusPct: Int = 0,
    val breakBonusPct: Int = 0,
    val comboChargeBonusPct: Int = 0,
    val activeSetBonuses: List<String> = emptyList(),
    val activePassiveStatusIds: Set<String> = emptySet()
)

@Serializable
data class XingXiuAcquireSource(
    val type: String, // MAIN_QUEST | SIDE_QUEST
    val questId: String
)

@Serializable
data class XingXiuDefinition(
    val id: String,
    val index: Int,
    val name: String,
    val palace: Palace,
    val legacySpriteId: String? = null,
    val modernPortrait: String,
    val modernTitle: String,
    val apCostPerBattle: Int,
    val activeSkillId: String,
    val mantraIds: List<String>,
    val favoriteSnacks: List<String>,
    val snackQuips: Map<String, String> = emptyMap(),
    val acquireSource: XingXiuAcquireSource,
    val fallbackHint: String,
    val isMissable: Boolean = false
)

@Serializable
data class XingXiuRuntimeState(
    val xingXiuId: String,
    val level: Int = 1,
    val ap: Int = 100,
    val autoTriggerCountdown: Int = 2,
    val affection: Int = 0
)

@Serializable
enum class FourSymbolAuraType(val displayName: String, val summary: String) {
    NONE("无共鸣", "出战星宿尚未形成四象阵眼"),
    EAST_QINGLONG("东方苍龙阵", "全队速度+15%，木/风/雷系破盾+1"),
    WEST_BAIHU("西方监兵阵", "全队物攻+20%，暴击伤害+25%"),
    SOUTH_ZHUQUE("南方陵光阵", "全队法攻+20%，灼烧/异常引爆+35%"),
    NORTH_XUANWU("北方执明阵", "全队双防+20%，回合初获得8%护盾"),
    ZHOUTIAN_MIXED("周天星斗阵", "全队全属性+10%，星轨连携充能+30%")
}
