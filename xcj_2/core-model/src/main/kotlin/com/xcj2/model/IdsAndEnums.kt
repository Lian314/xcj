package com.xcj2.model

import kotlinx.serialization.Serializable

/**
 * Strong-typed IDs prevent Part 1 index-confusion crashes (Bug #1, #3, #14, #29, #30).
 */
@Serializable
@JvmInline
value class HeroId(val value: String)

@Serializable
@JvmInline
value class XingXiuId(val value: String)

@Serializable
@JvmInline
value class CombatantId(val value: String)

@Serializable
@JvmInline
value class SkillId(val value: String)

@Serializable
@JvmInline
value class ItemId(val value: String)

@Serializable
@JvmInline
value class QuestId(val value: String)

@Serializable
@JvmInline
value class MapId(val value: String)

@Serializable
@JvmInline
value class ChestId(val value: String)

@Serializable
@JvmInline
value class BgmId(val value: String)

@Serializable
@JvmInline
value class StatusId(val value: String)

@Serializable
@JvmInline
value class EnemyId(val value: String)

@Serializable
@JvmInline
value class BossId(val value: String)

@Serializable
enum class Element {
    PHYSICAL,
    GOLD,
    WOOD,
    WATER,
    FIRE,
    EARTH,
    YIN,
    YANG,
    NONE,
    COMPOSITE
}

@Serializable
enum class WeaponType(
    val displayName: String,
    val ownerHeroId: String,
    val ap: Double,
    val dp: Double,
    val am: Double,
    val dm: Double
) {
    LIGHT_SWORD("轻剑", "fang", 2.2, 3.6, 1.8, 4.8),
    GUQIN("古琴", "xiyu", 1.4, 5.5, 2.4, 3.3),
    SPIRIT_FAN("灵扇", "wanqing", 1.6, 4.8, 2.1, 3.8),
    RUNE_DECK("符端", "lu", 1.2, 5.8, 2.2, 3.6),
    GREATSWORD("重剑", "muyunfeng", 2.4, 3.4, 1.2, 6.0),
    TWIN_BLADES("双刃", "su", 2.1, 3.8, 2.0, 4.0)
}

@Serializable
enum class ArmorSlot(val displayName: String) {
    ARMOR("护甲"),
    BELT("腰带"),
    BOOTS("鞋子"),
    NECKLACE("项链"),
    RING("戒指")
}

@Serializable
enum class ItemCategory {
    WEAPON,
    ARMOR,
    CONSUMABLE,
    SNACK,
    MATERIAL,
    KEY_ITEM
}

@Serializable
enum class Palace(val displayName: String) {
    EAST_QINGLONG("东方苍龙"),
    WEST_BAIHU("西方白虎"),
    SOUTH_ZHUQUE("南方朱雀"),
    NORTH_XUANWU("北方玄武")
}

@Serializable
enum class Emotion(val key: String) {
    NORMAL("normal"),
    HAPPY("happy"),
    SMUG("smug"),
    SHOCK("shock"),
    ANGRY("angry"),
    DEADPAN("deadpan"),
    BLUSH("blush"),
    SAD("sad")
}

@Serializable
enum class StatusPolarity {
    POSITIVE,
    NEGATIVE
}

@Serializable
enum class SkillCategory {
    PHYSICAL,
    MAGIC,
    HEAL,
    BUFF,
    DEBUFF,
    CLEANSE,
    DISPEL,
    SPECIAL,
    ULTIMATE,
    XINGXIU,
    COMBO
}

@Serializable
enum class TargetScope {
    SINGLE_ENEMY,
    ALL_ENEMIES,
    RANDOM_ENEMIES,
    SINGLE_ALLY,
    ALL_ALLIES,
    SELF,
    DEAD_ALLY,
    ALL_ALLIES_INCLUDING_DEAD
}

@Serializable
enum class HealFormulaType {
    NONE,
    MATK_SCALED,
    MAX_HP_PERCENT
}

@Serializable
enum class EndingId(val number: Int, val title: String, val subtitle: String, val tier: String) {
    E1_OPTIMAL_CAGE(1, "最优解囚笼", "全城完美无痛，却再无人记得糖葫芦的味道", "Early Bad"),
    E2_LONE_STAR_LORD(2, "新任孤星君", "独自镇守星宫，手机群聊停在未发出的晚安", "Bittersweet"),
    E3_GINKGO_SUNSHINE(3, "银杏路晴日", "与觉醒的叶婉青携手毕业，银杏叶落满长街", "Normal·婉青"),
    E4_WUYA_FIREWORKS(4, "无崖新烟火", "重返星辰界与胡惜雨相守，星念降生", "Normal·惜雨"),
    E5_GODLESS_ERA(5, "无神之世", "天道碎裂灵气复苏，全民开启新修仙互联网时代", "True-Chaos"),
    E6_XINGXIU_TECH_INC(6, "星宿科技有限公司", "全员搞事业上市敲钟！徐教授任特聘顾问", "Secret Comedy"),
    E7_PEACH_BLOSSOM_REUNION(7, "人间桃花长相守", "废除飞升恶法，双姝牵着小星念共赴毕业季", "True Reunion"),
    E8_UNSCRIPTED_ERA(8, "未定义的新纪元", "重铸三界开源协议，二十年后桃花树下再重逢", "Grand True End")
}
