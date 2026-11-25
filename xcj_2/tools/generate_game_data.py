# -*- coding: utf-8 -*-
import json
import os

ROOT = r"D:\ccode\xcj\xcj_2\app\src\main\assets\game_data"

def write_json(rel_path, data):
    full = os.path.join(ROOT, rel_path)
    os.makedirs(os.path.dirname(full), exist_ok=True)
    with open(full, "w", encoding="utf-8") as f:
        json.dump(data, f, ensure_ascii=False, indent=2)

# ---------------------------------------------------------------------------
# 1. Status Effects: 18 Debuffs (DB00..DB17) + 112 Buffs (BF00..BF111) + Aux
# ---------------------------------------------------------------------------
def build_status_effects():
    debuffs = [
        ("DB00", "裂伤", 4, 3, "PHYS_VULN", 25, "NONE", "受到物理伤害增加 {value}%（每层）"),
        ("DB01", "混乱", 4, 3, "MAGIC_VULN", 25, "NONE", "受到法术伤害增加 {value}%（每层）"),
        ("DB02", "荆棘", 4, 3, "PHYS_RECOIL", 5, "WOOD", "发动物理攻击时受到 {value}% 反噬（每层）"),
        ("DB03", "失神", 4, 3, "MAGIC_RECOIL", 5, "YIN", "发动法术攻击时受到 {value}% 反噬（每层）"),
        ("DB04", "冰冻", 4, 3, "ACC_DOWN", 8, "WATER", "普通攻击命中率降低 {value}%（每层）"),
        ("DB05", "灼烧", 4, 3, "BURN_DOT", 6, "FIRE", "行动结束扣除最大生命 {value}%（BOSS封顶3%/层）"),
        ("DB06", "泥泞", 4, 3, "SPD_DOWN", 10, "EARTH", "有效速度降低 {value}%（每层）"),
        ("DB07", "昏睡", 1, 2, "SLEEP", 0, "NONE", "无法行动，受击有50%概率惊醒"),
        ("DB08", "定身", 1, 2, "ROOT", 0, "NONE", "无法发动普通攻击与物理技"),
        ("DB09", "封印", 1, 2, "SILENCE", 0, "NONE", "无法施放主动法术技能"),
        ("DB10", "丹禁", 1, 2, "NO_ITEM_HEAL", 0, "NONE", "无法使用恢复道具/丹药（不拦截治疗技能）"),
        ("DB11", "遮星", 1, 2, "NO_XINGXIU", 0, "NONE", "暂时禁止召唤星宿与星宿自动援护"),
        ("DB12", "寒髓", 4, 3, "MP_DOT", 5, "WATER", "行动结束扣除最大真元 {value}%（每层）"),
        ("DB13", "流血", 4, 3, "BLEED_DOT", 35, "PHYSICAL", "行动结束受施法者物攻 {value}% 流血伤害"),
        ("DB14", "过载", 3, 3, "OVERLOAD", 4, "GOLD", "受到破盾+1，回合末损失1盾或受 {value}% 雷伤"),
        ("DB15", "破绽", 2, 3, "CRIT_VULN", 40, "YIN", "受到暴击伤害增加 {value}% 且受暴率+10%/层"),
        ("DB16", "违约罚单", 3, 3, "MP_TAX_VULN", 10, "NONE", "技能蓝耗+15%且受到伤害增加 {value}%/层"),
        ("DB17", "归寂禁疗", 1, 2, "HEAL_CUT", 50, "YIN", "受到的治疗与护盾效果降低 {value}%"),
    ]
    out = []
    for sid, name, stacks, dur, kind, val, elem, desc in debuffs:
        out.append({
            "id": sid, "name": name, "polarity": "NEGATIVE",
            "maxStacks": stacks, "defaultDuration": dur,
            "effectKind": kind, "valuePct": val, "element": elem,
            "descriptionTemplate": desc
        })

    # BF00..BF84 (85 classic corrected) + BF85..BF111 (27 new) = 112 Positive Buffs
    buff_specs = [
        ("BF00", "物伤1", "PHYS_DMG_UP", 10, "PHYSICAL", "物理伤害增加 {value}%"),
        ("BF01", "物伤2", "PHYS_DMG_UP", 20, "PHYSICAL", "物理伤害增加 {value}%"),
        ("BF02", "物伤3", "PHYS_DMG_UP", 30, "PHYSICAL", "物理伤害增加 {value}%"),
        ("BF03", "物伤4", "PHYS_DMG_UP", 45, "PHYSICAL", "物理伤害增加 {value}%"),
        ("BF04", "物伤5", "PHYS_DMG_UP", 60, "PHYSICAL", "物理伤害增加 {value}%"),
        ("BF05", "热血", "PATK_BUFF", 50, "PHYSICAL", "物理攻击提升 {value}%"),
        ("BF06", "金伤1", "ELEM_DMG_UP", 25, "GOLD", "金属性伤害增加 {value}%"),
        ("BF07", "金伤2", "ELEM_DMG_UP", 50, "GOLD", "金属性伤害增加 {value}%"),
        ("BF08", "金伤3", "ELEM_DMG_UP", 75, "GOLD", "金属性伤害增加 {value}%"),
        ("BF09", "木伤1", "ELEM_DMG_UP", 25, "WOOD", "木属性伤害增加 {value}%"),
        ("BF10", "木伤2", "ELEM_DMG_UP", 50, "WOOD", "木属性伤害增加 {value}%"),
        ("BF11", "木伤3", "ELEM_DMG_UP", 75, "WOOD", "木属性伤害增加 {value}%"),
        ("BF12", "水伤1", "ELEM_DMG_UP", 25, "WATER", "水属性伤害增加 {value}%"),
        ("BF13", "水伤2", "ELEM_DMG_UP", 50, "WATER", "水属性伤害增加 {value}%"),
        ("BF14", "水伤3", "ELEM_DMG_UP", 75, "WATER", "水属性伤害增加 {value}%"),
        ("BF15", "火伤1", "ELEM_DMG_UP", 25, "FIRE", "火属性伤害增加 {value}%"),
        ("BF16", "火伤2", "ELEM_DMG_UP", 50, "FIRE", "火属性伤害增加 {value}%"),
        ("BF17", "火伤3", "ELEM_DMG_UP", 75, "FIRE", "火属性伤害增加 {value}%"),
        ("BF18", "土伤1", "ELEM_DMG_UP", 25, "EARTH", "土属性伤害增加 {value}%"),
        ("BF19", "土伤2", "ELEM_DMG_UP", 50, "EARTH", "土属性伤害增加 {value}%"),
        ("BF20", "土伤3", "ELEM_DMG_UP", 75, "EARTH", "土属性伤害增加 {value}%"),
        ("BF21", "暴击1", "CRIT_RATE_UP", 3, "NONE", "暴击率提升 {value}%"),
        ("BF22", "暴击2", "CRIT_RATE_UP", 5, "NONE", "暴击率提升 {value}%"),
        ("BF23", "暴击3", "CRIT_RATE_UP", 10, "NONE", "暴击率提升 {value}%"),
        ("BF24", "医术1", "HP_REGEN", 1, "NONE", "每回合自动回复 {value}% 最大气血"),
        ("BF25", "医术2", "HP_REGEN", 3, "NONE", "每回合自动回复 {value}% 最大气血"),
        ("BF26", "医术3", "HP_REGEN", 5, "NONE", "每回合自动回复 {value}% 最大气血"),
        ("BF27", "调息1", "MP_REGEN", 1, "NONE", "每回合自动回复 {value}% 最大真元"),
        ("BF28", "调息2", "MP_REGEN", 3, "NONE", "每回合自动回复 {value}% 最大真元"),
        ("BF29", "调息3", "MP_REGEN", 5, "NONE", "每回合自动回复 {value}% 最大真元"),
        ("BF30", "斗志1", "DOUBLE_ATK_CHANCE", 10, "PHYSICAL", "普攻有 {value}% 概率追加连击"),
        ("BF31", "斗志2", "DOUBLE_ATK_CHANCE", 20, "PHYSICAL", "普攻有 {value}% 概率追加连击"),
        ("BF32", "斗志3", "DOUBLE_ATK_CHANCE", 35, "PHYSICAL", "普攻有 {value}% 概率追加连击"),
        ("BF33", "悟性1", "EXP_UP", 25, "NONE", "战斗获得经验增加 {value}%"),
        ("BF34", "悟性2", "EXP_UP", 50, "NONE", "战斗获得经验增加 {value}%"),
        ("BF35", "悟性3", "EXP_UP", 75, "NONE", "战斗获得经验增加 {value}%"),
        ("BF36", "财运1", "GOLD_UP", 25, "NONE", "战斗获得金钱增加 {value}%"),
        ("BF37", "财运2", "GOLD_UP", 50, "NONE", "战斗获得金钱增加 {value}%"),
        ("BF38", "财运3", "GOLD_UP", 75, "NONE", "战斗获得金钱增加 {value}%"),
        ("BF39", "敏捷1", "SPD_UP", 10, "NONE", "速度提升 {value}%"),
        ("BF40", "敏捷2", "SPD_UP", 20, "NONE", "速度提升 {value}%"),
        ("BF41", "敏捷3", "SPD_UP", 35, "NONE", "速度提升 {value}%"),
        ("BF42", "气血1", "MAX_HP_UP", 20, "NONE", "气血上限提升 {value}%"),
        ("BF43", "气血2", "MAX_HP_UP", 50, "NONE", "气血上限提升 {value}%"),
        ("BF44", "真元1", "MAX_MP_UP", 20, "NONE", "真元上限提升 {value}%"),
        ("BF45", "真元2", "MAX_MP_UP", 50, "NONE", "真元上限提升 {value}%"),
        ("BF46", "回气", "POST_BATTLE_HP", 20, "NONE", "战后自动回复 {value}% 气血"),
        ("BF47", "还真", "POST_BATTLE_MP", 20, "NONE", "战后自动回复 {value}% 真元"),
        ("BF48", "金克木", "ELEM_IMMUNE", 100, "WOOD", "免疫木属性法术伤害"),
        ("BF49", "木克土", "ELEM_IMMUNE", 100, "EARTH", "免疫土属性法术伤害"),
        ("BF50", "土克水", "ELEM_IMMUNE", 100, "WATER", "免疫水属性法术伤害"),
        ("BF51", "水克火", "ELEM_IMMUNE", 100, "FIRE", "免疫火属性法术伤害"),
        ("BF52", "火克金", "ELEM_IMMUNE", 100, "GOLD", "免疫金属性法术伤害"),
        ("BF53", "金生水", "ELEM_AOE", 100, "WATER", "水属性单体法术化为全体"),
        ("BF54", "水生木", "ELEM_AOE", 100, "WOOD", "木属性单体法术化为全体"),
        ("BF55", "木生火", "ELEM_AOE", 100, "FIRE", "火属性单体法术化为全体"),
        ("BF56", "火生土", "ELEM_AOE", 100, "EARTH", "土属性单体法术化为全体"),
        ("BF57", "土生金", "ELEM_AOE", 100, "GOLD", "金属性单体法术化为全体"),
        ("BF58", "群攻", "BASIC_AOE", 100, "PHYSICAL", "普通攻击变为敌方全体"),
        ("BF59", "吸血", "LIFESTEAL", 10, "PHYSICAL", "物理伤害的 {value}% 转化为自身气血"),
        ("BF60", "摄灵", "MANASTEAL", 5, "NONE", "造成伤害的 {value}% 转化为自身真元"),
        ("BF61", "神速", "WORLD_SPEED_UP", 30, "NONE", "大地图探索移动速度提升 {value}%（已修复实装）"),
        ("BF62", "凝炼", "MP_COST_REDUCE", 40, "NONE", "技能真元消耗降低 {value}%（叠加硬封顶80%）"),
        ("BF63", "炼丹", "ALCHEMY_BONUS", 1, "NONE", "炼丹额外产出 +{value} 颗"),
        ("BF64", "根性", "GUTS", 15, "NONE", "气血高于 {value}% 时免疫一次致命一击"),
        ("BF65", "反击", "COUNTER", 85, "PHYSICAL", "受到物理攻击时以 {value}% 威力反击"),
        ("BF66", "定力", "IMMUNE_NEGATIVE", 100, "NONE", "免疫一切负面状态（绝不拦截友方增益）"),
        ("BF67", "压制", "FASTEST_DOUBLE_ATK", 100, "PHYSICAL", "若本回合速度最高，普通攻击执行2次"),
        ("BF68", "沉着", "SLOWEST_DOUBLE_MAGIC", 100, "NONE", "若本回合速度最低，攻击法术执行2次"),
        ("BF69", "掌星", "XINGXIU_SP_UP", 30, "NONE", "星宿召唤怒气积攒速度提升 {value}%"),
        ("BF70", "物防1", "PHYS_REDUCE", 5, "PHYSICAL", "受到物理伤害降低 {value}%"),
        ("BF71", "物防2", "PHYS_REDUCE", 10, "PHYSICAL", "受到物理伤害降低 {value}%"),
        ("BF72", "物防3", "PHYS_REDUCE", 18, "PHYSICAL", "受到物理伤害降低 {value}%"),
        ("BF73", "物防4", "PHYS_REDUCE", 25, "PHYSICAL", "受到物理伤害降低 {value}%"),
        ("BF74", "物防5", "PHYS_REDUCE", 35, "PHYSICAL", "受到物理伤害降低 {value}%"),
        ("BF75", "甲胄", "PHYS_REDUCE", 50, "PHYSICAL", "受到物理伤害减半（受乘算75%上限约束）"),
        ("BF76", "物免", "PHYS_IMMUNE", 100, "PHYSICAL", "完全免疫常规物理伤害"),
        ("BF77", "阳伤1", "ELEM_DMG_UP", 25, "YANG", "阳属性伤害增加 {value}%"),
        ("BF78", "阳伤2", "ELEM_DMG_UP", 50, "YANG", "阳属性伤害增加 {value}%"),
        ("BF79", "阳伤3", "ELEM_DMG_UP", 75, "YANG", "阳属性伤害增加 {value}%"),
        ("BF80", "阴伤1", "ELEM_DMG_UP", 25, "YIN", "阴属性伤害增加 {value}%"),
        ("BF81", "阴伤2", "ELEM_DMG_UP", 50, "YIN", "阴属性伤害增加 {value}%"),
        ("BF82", "阴伤3", "ELEM_DMG_UP", 75, "YIN", "阴属性伤害增加 {value}%"),
        ("BF83", "聚神", "MAGIC_BUFF", 50, "NONE", "法术伤害提升 {value}%"),
        ("BF84", "专注", "SURE_HIT", 100, "NONE", "攻击必定命中目标"),
        # 27 New Buffs BF85..BF111
        ("BF85", "破盾1", "BREAK_UP", 15, "NONE", "削减敌方星隙护盾效率提升 {value}%"),
        ("BF86", "迅捷", "SPD_UP", 15, "NONE", "速度提升 {value}%"),
        ("BF87", "闪避1", "DODGE_UP", 12, "NONE", "闪避率提升 {value}%"),
        ("BF88", "异常增伤", "DEBUFF_DMG_UP", 25, "NONE", "对带有负面状态目标伤害提升 {value}%"),
        ("BF89", "疗愈1", "HEAL_UP", 20, "NONE", "治疗效果提升 {value}%"),
        ("BF90", "贪吃", "SNACK_UP", 40, "NONE", "丹药与现世零食效果提升 {value}%"),
        ("BF91", "韧性", "RESIST_UP", 30, "NONE", "负面状态抗性提升 {value}%"),
        ("BF92", "暴伤", "CRIT_DMG_UP", 30, "NONE", "暴击伤害额外增加 {value}%"),
        ("BF93", "洞悉", "MDEF_IGNORE", 20, "NONE", "法术攻击无视目标 {value}% 法防"),
        ("BF94", "破甲", "DEF_IGNORE", 15, "PHYSICAL", "物理攻击无视目标 {value}% 物防"),
        ("BF95", "连携充能", "COMBO_CHARGE_UP", 25, "NONE", "星轨连携槽充能速度提升 {value}%"),
        ("BF96", "援护护盾", "START_SHIELD", 10, "NONE", "战斗开始全队获得 {value}% 护盾"),
        ("BF97", "疾风", "FIRST_DMG_UP", 25, "NONE", "先手行动时伤害提升 {value}%"),
        ("BF98", "幸运", "DROP_UP", 50, "NONE", "战斗掉落概率提升 {value}%"),
        ("BF99", "穿透", "DUAL_DEF_IGNORE", 20, "NONE", "无视目标 {value}% 物防与法防"),
        ("BF100", "超频", "OVERCLOCK", 3, "NONE", "每 {value} 回合获得1次额外行动"),
        ("BF101", "不动明王", "SHIELD_IMMUNE_CC", 100, "NONE", "持有护盾时免疫一切控制负面状态"),
        ("BF102", "反震", "THORNS_REFLECT", 15, "NONE", "反弹 {value}% 受到的伤害"),
        ("BF103", "玄武真身", "ALL_REDUCE", 25, "NONE", "全属性伤害减免 {value}%（受乘算75%上限约束）"),
        ("BF104", "蛮力", "CRIT_DMG_UP", 45, "PHYSICAL", "暴击伤害额外增加 {value}%"),
        ("BF105", "朱雀真炎", "CRIT_RATE_UP", 20, "FIRE", "火/阳法术全体化且暴击率提升 {value}%"),
        ("BF106", "星火破界", "DEF_IGNORE", 25, "YANG", "方天涯终兵特技：无视 {value}% 防御且破盾+1"),
        ("BF107", "太上有情", "SLOWEST_DOUBLE_MAGIC", 5, "YANG", "胡惜雨终兵特技：末速法术2连发且全队回蓝 {value}%"),
        ("BF108", "破局之风", "ELEM_DMG_UP", 25, "WOOD", "叶婉青终兵特技：五行法术增伤 {value}% 且破盾+1"),
        ("BF109", "开源根权限", "COMBO_CHARGE_UP", 35, "GOLD", "陆知远终兵特技：破盾+1且连携充能 +{value}%"),
        ("BF110", "护道铁壁", "PHYS_REDUCE", 20, "PHYSICAL", "慕云峰终兵特技：物理减伤 {value}% 且反击150%威力"),
        ("BF111", "坏账归零", "CRIT_DMG_UP", 36, "YIN", "苏见微终兵特技：暴伤提升 {value}% 并按异常层数引爆"),
        # Tactical auxiliary buffs used in active skills
        ("BF_TAUNT", "不动剑阵·嘲讽", "TAUNT", 100, "NONE", "吸引敌方单体攻击并触发反击"),
        ("BF_DRONE_HASTE", "星轨加速网", "SPD_UP", 25, "NONE", "全队速度提升 {value}%"),
        ("BF_WALL_SHIELD", "玄水绝壁", "ALL_REDUCE", 40, "WATER", "全属性伤害减免 {value}%"),
        ("BF_FIRST_STRIKE", "神速·极", "FIRST_STRIKE", 100, "YANG", "首回合必定先手行动"),
        ("BF_SURE_HIT", "刚猛必中", "SURE_HIT", 100, "PHYSICAL", "物理攻击必定命中"),
    ]
    for sid, name, kind, val, elem, desc in buff_specs:
        out.append({
            "id": sid, "name": name, "polarity": "POSITIVE",
            "maxStacks": 1, "defaultDuration": 4,
            "effectKind": kind, "valuePct": val, "element": elem,
            "descriptionTemplate": desc
        })
    write_json("tables/status_effects.json", out)
    return out

# ---------------------------------------------------------------------------
# 2. Skills: 60 Hero + 12 Combo + 28 XingXiu + 44 Enemy/Boss = 144 Skills
# ---------------------------------------------------------------------------
def mk_skill(sid, name, cat, elem="NONE", scope="SINGLE_ENEMY", coef=100, hits=1, mp=0, brk=0,
             ign_brk=False, def_ign=0.0, gcrit=False, htype="NONE", hratio=0.0, shield=0.0,
             mp_rec=0.0, revive=False, st_id=None, st_ch=0, st_stk=1, st_dur=3,
             cleanse=False, dispel=False, detonate=False, per_db=0, implant=False,
             stance=False, members=None, desc=""):
    return {
        "id": sid, "name": name, "category": cat, "element": elem, "targetScope": scope,
        "coefPct": coef, "hitCount": hits, "mpCost": mp, "breakValue": brk,
        "ignoreBreakWeakness": ign_brk, "defIgnoreRatio": def_ign, "guaranteedCrit": gcrit,
        "healFormulaType": htype, "healRatio": hratio, "shieldMaxHpRatio": shield,
        "mpRestoreRatio": mp_rec, "reviveTarget": revive,
        "applyStatusId": st_id, "applyStatusChancePct": st_ch, "applyStatusStacks": st_stk,
        "applyStatusTurns": st_dur, "cleanseNegative": cleanse, "dispelPositive": dispel,
        "detonateDots": detonate, "bonusPerDebuffPct": per_db, "implantWeakness": implant,
        "stanceToggle": stance, "comboMembers": members or [],
        "descriptionTemplate": desc or f"{name}：系数{coef}%"
    }

def build_skills():
    skills = [
        # --- 方天涯 10 skills ---
        mk_skill("SK_FANG_01", "伞剑快斩", "PHYSICAL", "PHYSICAL", "SINGLE_ENEMY", 130, 1, 10, 1, desc="高速伞剑起手斩击，先手破盾极佳"),
        mk_skill("SK_FANG_02", "移石诀·改", "MAGIC", "EARTH", "SINGLE_ENEMY", 180, 1, 20, 1, st_id="DB06", st_ch=85, desc="土系法术并85%附加泥泞降速"),
        mk_skill("SK_FANG_03", "霸王喝", "CLEANSE", "NONE", "ALL_ALLIES", 0, 1, 18, 0, cleanse=True, desc="解除我方全体所有负面状态"),
        mk_skill("SK_FANG_04", "气疗诀", "HEAL", "NONE", "ALL_ALLIES", 45, 1, 32, 0, htype="MATK_SCALED", desc="全体回复气血并微充连携槽"),
        mk_skill("SK_FANG_05", "聚神诀", "BUFF", "NONE", "SINGLE_ALLY", 0, 1, 28, 0, st_id="BF83", st_ch=100, st_dur=5, desc="单体施加聚神（法伤+50%）"),
        mk_skill("SK_FANG_06", "御剑破霄", "PHYSICAL", "GOLD", "SINGLE_ENEMY", 360, 1, 65, 2, st_id="DB00", st_ch=100, desc="金系剑气重击并100%附加裂伤"),
        mk_skill("SK_FANG_07", "玉清诀", "HEAL", "NONE", "SINGLE_ALLY", 120, 1, 85, 0, htype="MATK_SCALED", cleanse=True, desc="单体巨额回血并净化负面"),
        mk_skill("SK_FANG_08", "醉梦斩", "PHYSICAL", "PHYSICAL", "SINGLE_ENEMY", 220, 1, 70, 1, st_id="DB07", st_ch=85, desc="造成物理伤害并85%令敌昏睡"),
        mk_skill("SK_FANG_09", "星隙瞬剑", "PHYSICAL", "YANG", "SINGLE_ENEMY", 460, 1, 110, 3, ign_brk=True, def_ign=0.30, desc="无视30%防御并强制破盾3层"),
        mk_skill("SK_FANG_10", "人道剑鸣·未定义", "ULTIMATE", "PHYSICAL", "ALL_ENEMIES", 320, 1, 150, 2, ign_brk=True, desc="全体终极剑鸣，集四象真言增伤"),

        # --- 叶婉青 10 skills ---
        mk_skill("SK_WQ_01", "青风拂扇", "MAGIC", "WOOD", "SINGLE_ENEMY", 150, 1, 16, 1, st_id="DB02", st_ch=85, desc="木法术伤害并85%附加荆棘"),
        mk_skill("SK_WQ_02", "煽风点火", "MAGIC", "FIRE", "SINGLE_ENEMY", 165, 1, 20, 1, st_id="DB05", st_ch=85, desc="火法术伤害并85%附加灼烧"),
        mk_skill("SK_WQ_03", "舞衫歌扇", "HEAL", "NONE", "SINGLE_ALLY", 85, 1, 45, 0, htype="MATK_SCALED", shield=0.15, desc="单体回血并赋予15%护盾"),
        mk_skill("SK_WQ_04", "赤日炎炎", "MAGIC", "YANG", "SINGLE_ENEMY", 290, 1, 45, 2, st_id="DB01", st_ch=100, desc="阳法术高伤并附加混乱"),
        mk_skill("SK_WQ_05", "热血沸腾", "BUFF", "NONE", "ALL_ALLIES", 0, 1, 50, 0, st_id="BF05", st_ch=100, st_dur=4, desc="全队施加热血（物攻+50%）"),
        mk_skill("SK_WQ_06", "山神护体", "BUFF", "NONE", "ALL_ALLIES", 0, 1, 55, 0, shield=0.18, st_id="BF75", st_ch=100, st_dur=3, desc="全队施加甲胄减伤与护盾"),
        mk_skill("SK_WQ_07", "滴水穿石", "MAGIC", "WATER", "SINGLE_ENEMY", 420, 1, 85, 2, st_id="DB04", st_ch=100, desc="水法术重击并附加冰冻"),
        mk_skill("SK_WQ_08", "移山填海", "MAGIC", "EARTH", "SINGLE_ENEMY", 420, 1, 85, 2, st_id="DB06", st_ch=100, desc="土法术重击并附加泥泞"),
        mk_skill("SK_WQ_09", "青鸾断尘扇", "MAGIC", "YANG", "ALL_ENEMIES", 260, 1, 115, 2, dispel=True, desc="觉醒技！全体阳伤并驱散敌增益"),
        mk_skill("SK_WQ_10", "无崖旧梦·扇舞乾坤", "ULTIMATE", "COMPOSITE", "ALL_ENEMIES", 340, 1, 145, 3, htype="MAX_HP_PERCENT", hratio=0.35, desc="全体三系波纹伤害并全队回血35%"),

        # --- 陆知远 10 skills ---
        mk_skill("SK_LU_01", "弱点抓包", "DEBUFF", "NONE", "SINGLE_ENEMY", 100, 1, 12, 1, ign_brk=True, st_id="DB14", st_ch=100, desc="解析弱点并附加过载，破盾+1"),
        mk_skill("SK_LU_02", "高压静电弹", "MAGIC", "GOLD", "ALL_ENEMIES", 160, 1, 24, 1, st_id="DB14", st_ch=40, desc="全体金系雷电伤害并概率过载"),
        mk_skill("SK_LU_03", "无人机援护", "BUFF", "NONE", "ALL_ALLIES", 0, 1, 30, 0, st_id="BF_DRONE_HASTE", st_ch=100, st_dur=4, desc="全队速度+25%"),
        mk_skill("SK_LU_04", "植入后门", "DEBUFF", "YIN", "SINGLE_ENEMY", 180, 1, 38, 2, ign_brk=True, implant=True, desc="强行植入随机元素弱点并破盾2层"),
        mk_skill("SK_LU_05", "防火墙隔离", "BUFF", "NONE", "SINGLE_ALLY", 0, 1, 40, 0, shield=0.20, st_id="BF66", st_ch=100, st_dur=3, desc="赋予友方定力数据盾免疫负面"),
        mk_skill("SK_LU_06", "多线程并发", "MAGIC", "GOLD", "RANDOM_ENEMIES", 140, 3, 70, 1, ign_brk=True, desc="随机连续3次并发金系破盾打击"),
        mk_skill("SK_LU_07", "内存泄漏", "DEBUFF", "YIN", "ALL_ENEMIES", 240, 1, 80, 1, st_id="DB06", st_ch=100, desc="全体阴伤并大幅降速"),
        mk_skill("SK_LU_08", "热更新补丁", "HEAL", "NONE", "ALL_ALLIES", 50, 1, 85, 0, htype="MATK_SCALED", mp_rec=0.25, desc="全体回血并立即回复25%真元"),
        mk_skill("SK_LU_09", "物理 Debug", "MAGIC", "YANG", "SINGLE_ENEMY", 430, 1, 110, 3, ign_brk=True, desc="对破势目标造成毁灭性阳系爆发"),
        mk_skill("SK_LU_10", "Chaos.exe·人道注入", "ULTIMATE", "COMPOSITE", "ALL_ENEMIES", 300, 1, 150, 3, ign_brk=True, dispel=True, st_id="DB14", st_ch=100, desc="清敌增益护盾并注入过载"),

        # --- 胡惜雨 10 skills ---
        mk_skill("SK_XIYU_01", "水龙咒", "MAGIC", "WATER", "SINGLE_ENEMY", 175, 1, 22, 1, st_id="DB04", st_ch=85, desc="水法术伤害并85%附加冰冻"),
        mk_skill("SK_XIYU_02", "人剑合一", "BUFF", "NONE", "SINGLE_ALLY", 0, 1, 45, 0, st_id="BF58", st_ch=100, st_dur=4, desc="赋予友方普攻全体化群攻"),
        mk_skill("SK_XIYU_03", "惊神咒", "DISPEL", "NONE", "ALL_ENEMIES", 0, 1, 30, 0, dispel=True, desc="清除敌方全体所有正面增益"),
        mk_skill("SK_XIYU_04", "御剑咒", "MAGIC", "GOLD", "SINGLE_ENEMY", 210, 1, 28, 1, st_id="DB00", st_ch=85, desc="金法术伤害并附加裂伤"),
        mk_skill("SK_XIYU_05", "鬼阴咒", "MAGIC", "YIN", "SINGLE_ENEMY", 320, 1, 48, 2, st_id="DB03", st_ch=100, desc="阴法术重击并附加失神"),
        mk_skill("SK_XIYU_06", "回春曲·改", "HEAL", "NONE", "ALL_ALLIES", 100, 1, 180, 0, htype="MATK_SCALED", desc="全体巨额法攻治疗"),
        mk_skill("SK_XIYU_07", "荆棘咒", "MAGIC", "WOOD", "SINGLE_ENEMY", 450, 1, 90, 2, st_id="DB02", st_ch=100, desc="木法术核爆并附加荆棘"),
        mk_skill("SK_XIYU_08", "焚天狐火", "MAGIC", "FIRE", "SINGLE_ENEMY", 460, 1, 95, 2, st_id="DB05", st_ch=100, st_stk=2, desc="九尾狐火核爆并附2层灼烧"),
        mk_skill("SK_XIYU_09", "星君赦令·九霄琴鸣", "MAGIC", "YIN", "ALL_ENEMIES", 360, 1, 135, 2, def_ign=0.25, desc="无视25%法防全体阴系天罚"),
        mk_skill("SK_XIYU_10", "太上忘情？不，太上有情！", "ULTIMATE", "YANG", "ALL_ENEMIES", 380, 1, 180, 3, htype="MAX_HP_PERCENT", hratio=0.50, desc="全体阳法术天罚并全队回血50%"),

        # --- 慕云峰 10 skills ---
        mk_skill("SK_MU_01", "太素重劈", "PHYSICAL", "PHYSICAL", "SINGLE_ENEMY", 150, 1, 12, 2, def_ign=0.20, desc="重剑劈砍无视20%物防"),
        mk_skill("SK_MU_02", "不动剑阵", "BUFF", "NONE", "SELF", 0, 1, 24, 0, st_id="BF_TAUNT", st_ch=100, st_dur=3, shield=0.25, desc="嘲讽护盾并触发铁壁防御"),
        mk_skill("SK_MU_03", "青藤断禁", "PHYSICAL", "WOOD", "SINGLE_ENEMY", 210, 1, 32, 1, desc="木系剑技重击"),
        mk_skill("SK_MU_04", "金戈护体", "BUFF", "NONE", "ALL_ALLIES", 0, 1, 40, 0, shield=0.25, desc="赋予全队慕云峰25%MaxHP护盾"),
        mk_skill("SK_MU_05", "断江剑势", "PHYSICAL", "GOLD", "ALL_ENEMIES", 260, 1, 60, 2, st_id="DB00", st_ch=70, desc="全体金系横扫并附加裂伤"),
        mk_skill("SK_MU_06", "以身替锋", "BUFF", "NONE", "SELF", 0, 1, 50, 0, st_id="BF65", st_ch=100, st_dur=3, shield=0.20, desc="进入强力反击护卫架势"),
        mk_skill("SK_MU_07", "山岳镇魔", "PHYSICAL", "EARTH", "SINGLE_ENEMY", 390, 1, 80, 3, st_id="DB08", st_ch=80, desc="土系重型破盾并概率定身"),
        mk_skill("SK_MU_08", "道德真解·无咎", "HEAL", "NONE", "SELF", 0, 1, 75, 0, htype="MAX_HP_PERCENT", hratio=0.60, cleanse=True, desc="比例回复自身60%MaxHP并净化"),
        mk_skill("SK_MU_09", "一剑断苍穹", "PHYSICAL", "PHYSICAL", "SINGLE_ENEMY", 520, 1, 120, 3, def_ign=0.25, desc="霸体破防一击"),
        mk_skill("SK_MU_10", "太素无极·护道剑域", "ULTIMATE", "PHYSICAL", "ALL_ENEMIES", 300, 1, 140, 3, desc="全体重剑反震并护道全队"),

        # --- 苏见微 10 skills ---
        mk_skill("SK_SU_01", "司南双闪", "PHYSICAL", "PHYSICAL", "SINGLE_ENEMY", 95, 2, 14, 1, desc="高暴击二连斩"),
        mk_skill("SK_SU_02", "暗影审计", "DEBUFF", "YIN", "SINGLE_ENEMY", 180, 1, 26, 1, st_id="DB15", st_ch=100, desc="阴系刺击并100%附加破绽"),
        mk_skill("SK_SU_03", "阴阳逆镜", "SPECIAL", "NONE", "SELF", 0, 1, 20, 0, stance=True, desc="自由切换阳镜/阴镜双形态"),
        mk_skill("SK_SU_04", "毒火催账", "MAGIC", "FIRE", "SINGLE_ENEMY", 220, 1, 45, 1, detonate=True, desc="立即提前引爆灼烧与流血剩余伤害"),
        mk_skill("SK_SU_05", "封口令", "DEBUFF", "YIN", "SINGLE_ENEMY", 240, 1, 52, 2, st_id="DB09", st_ch=100, desc="100%附加封印克制施法BOSS"),
        mk_skill("SK_SU_06", "霓虹残影", "PHYSICAL", "YANG", "ALL_ENEMIES", 280, 1, 72, 2, desc="全体高速阳系残影斩击"),
        mk_skill("SK_SU_07", "坏账清算", "PHYSICAL", "YIN", "SINGLE_ENEMY", 320, 1, 90, 2, per_db=35, desc="目标每层负面额外+35%伤害"),
        mk_skill("SK_SU_08", "星澜遗光", "MAGIC", "YANG", "SINGLE_ENEMY", 440, 1, 105, 3, gcrit=True, def_ign=0.20, desc="苏星澜血脉必定暴击穿透斩"),
        mk_skill("SK_SU_09", "绝对审计·零容忍", "DISPEL", "YIN", "ALL_ENEMIES", 260, 1, 120, 2, dispel=True, desc="清除敌全体增益并造成阴系重击"),
        mk_skill("SK_SU_10", "司南终判·万象归零", "ULTIMATE", "COMPOSITE", "SINGLE_ENEMY", 560, 1, 155, 4, gcrit=True, per_db=30, detonate=True, desc="终极单体异常殉爆斩杀"),

        # --- 12 Combo Ultimates (CB01..CB12) ---
        mk_skill("CB01", "剑扇惊鸿·破晓", "COMBO", "COMPOSITE", "ALL_ENEMIES", 480, 1, 0, 3, ign_brk=True, htype="MAX_HP_PERCENT", hratio=0.30, members=["fang", "wanqing"], desc="方天涯+叶婉青：全体480%混合重击+回血30%"),
        mk_skill("CB02", "琴剑破霄·九天吟", "COMBO", "GOLD", "ALL_ENEMIES", 520, 1, 0, 3, ign_brk=True, dispel=True, members=["fang", "xiyu"], desc="方天涯+胡惜雨：全体520%核爆+驱散敌增益"),
        mk_skill("CB03", "双姝同心·逆星斩", "COMBO", "YANG", "ALL_ENEMIES", 550, 1, 0, 4, ign_brk=True, members=["wanqing", "xiyu"], desc="叶婉青+胡惜雨：全体550%+破盾4层！"),
        mk_skill("CB04", "物理 Debug·强制重启", "COMBO", "GOLD", "SINGLE_ENEMY", 500, 1, 0, 6, ign_brk=True, gcrit=True, members=["fang", "lu"], desc="方天涯+陆知远：单体强制破盾6层+必暴击"),
        mk_skill("CB05", "双剑破道·太素青锋", "COMBO", "PHYSICAL", "ALL_ENEMIES", 500, 1, 0, 3, ign_brk=True, def_ign=0.50, members=["fang", "muyunfeng"], desc="方天涯+慕云峰：无视50%物防全体500%斩击"),
        mk_skill("CB06", "堂姐妹清算·坏账归零", "COMBO", "YIN", "ALL_ENEMIES", 540, 1, 0, 3, detonate=True, per_db=25, members=["xiyu", "su"], desc="胡惜雨+苏见微：异常引爆核销坏账"),
        mk_skill("CB07", "古今双修·代码成阵", "COMBO", "NONE", "ALL_ALLIES", 0, 1, 0, 0, shield=0.40, st_id="BF05", st_ch=100, members=["lu", "muyunfeng"], desc="陆知远+慕云峰：全队40%护盾+热血"),
        mk_skill("CB08", "奶茶补给站·绝地反击", "COMBO", "NONE", "ALL_ALLIES", 0, 1, 0, 0, htype="MAX_HP_PERCENT", hratio=0.60, mp_rec=0.50, cleanse=True, members=["wanqing", "lu"], desc="叶婉青+陆知远：全队回血60%+回蓝50%+全净化"),
        mk_skill("CB09", "狐火影杀·无间审计", "COMBO", "PHYSICAL", "SINGLE_ENEMY", 580, 1, 0, 4, gcrit=True, def_ign=0.60, members=["muyunfeng", "su"], desc="慕云峰+苏见微：破甲60%必暴击580%连斩"),
        mk_skill("CB10", "初代铁三角·星辰归位", "COMBO", "YANG", "ALL_ENEMIES", 650, 1, 0, 4, ign_brk=True, htype="MAX_HP_PERCENT", hratio=0.50, members=["fang", "wanqing", "xiyu"], desc="三人终极连携：全体650%+全队回血50%"),
        mk_skill("CB11", "现世反叛军·算法粉碎", "COMBO", "COMPOSITE", "ALL_ENEMIES", 520, 1, 0, 5, ign_brk=True, dispel=True, def_ign=0.70, members=["lu", "su", "wanqing"], desc="三人终极连携：破盾清除敌增益+真伤520%"),
        mk_skill("CB12", "二十八宿·人道星火", "COMBO", "COMPOSITE", "ALL_ENEMIES", 800, 1, 0, 6, ign_brk=True, gcrit=True, def_ign=0.70, members=[], desc="全28宿解锁：全体800%终极无视防御合击！"),
    ]

    # --- 28 XingXiu Active Skills ---
    xx_skills = [
        ("SK_XX_00", "霞光破瘴", "XINGXIU", "YANG", "ALL_ENEMIES", 200, 2, "DB01", 90, False, 0.0, 0.0, False, False),
        ("SK_XX_01", "金剑纵横", "XINGXIU", "GOLD", "ALL_ENEMIES", 200, 2, "DB00", 90, False, 0.0, 0.0, False, False),
        ("SK_XX_02", "妙手空空·改", "XINGXIU", "YIN", "SINGLE_ENEMY", 240, 3, "DB14", 100, False, 0.0, 0.0, False, False),
        ("SK_XX_03", "水漫金山", "XINGXIU", "WATER", "ALL_ENEMIES", 200, 2, "DB04", 90, False, 0.0, 0.0, False, False),
        ("SK_XX_04", "天火燎原", "XINGXIU", "FIRE", "ALL_ENEMIES", 200, 2, "DB05", 90, False, 0.0, 0.0, False, False),
        ("SK_XX_05", "山崩地裂", "XINGXIU", "EARTH", "ALL_ENEMIES", 200, 2, "DB06", 90, False, 0.0, 0.0, False, False),
        ("SK_XX_06", "沉水润心", "XINGXIU", "NONE", "ALL_ALLIES", 0, 0, "BF83", 100, False, 0.0, 0.15, False, False),
        ("SK_XX_07", "移形换影·改", "XINGXIU", "NONE", "ALL_ALLIES", 0, 0, "BF87", 100, False, 0.0, 0.0, False, False),
        ("SK_XX_08", "暗月噬灵", "XINGXIU", "YIN", "ALL_ENEMIES", 200, 2, "DB03", 90, False, 0.0, 0.0, False, False),
        ("SK_XX_09", "急火攻心", "XINGXIU", "NONE", "ALL_ALLIES", 0, 0, "BF05", 100, False, 0.0, 0.0, False, False),
        ("SK_XX_10", "御剑于心", "XINGXIU", "NONE", "ALL_ALLIES", 0, 0, "BF58", 100, False, 0.0, 0.0, False, False),
        ("SK_XX_11", "木人石心", "XINGXIU", "NONE", "ALL_ALLIES", 0, 0, "BF84", 100, True, 0.0, 0.0, False, False),
        ("SK_XX_12", "磐石护心", "XINGXIU", "NONE", "ALL_ALLIES", 0, 0, "BF75", 100, False, 0.20, 0.0, False, False),
        ("SK_XX_13", "荆棘密布", "XINGXIU", "WOOD", "ALL_ENEMIES", 220, 2, "DB02", 95, False, 0.0, 0.0, False, False),
        ("SK_XX_14", "燕掠寒空", "XINGXIU", "YIN", "ALL_ENEMIES", 190, 2, None, 0, False, 0.0, 0.0, False, False),
        ("SK_XX_15", "天井镇狱", "XINGXIU", "WOOD", "ALL_ENEMIES", 210, 2, "DB08", 80, False, 0.0, 0.0, False, False),
        ("SK_XX_16", "饕餮盛宴", "XINGXIU", "FIRE", "SINGLE_ENEMY", 380, 2, "DB05", 100, False, 0.0, 0.0, False, False),
        ("SK_XX_17", "赤翼焚城", "XINGXIU", "FIRE", "ALL_ENEMIES", 240, 2, "DB05", 100, False, 0.0, 0.0, False, True),
        ("SK_XX_18", "法理裁决", "XINGXIU", "NONE", "ALL_ENEMIES", 240, 2, "DB16", 100, False, 0.0, 0.0, True, False),
        ("SK_XX_19", "踏星奔雷", "XINGXIU", "YANG", "ALL_ENEMIES", 260, 3, None, 0, False, 0.0, 0.0, False, False),
        ("SK_XX_20", "月华星愈", "XINGXIU", "NONE", "ALL_ALLIES", 0, 0, None, 0, True, 0.15, 0.0, False, False),
        ("SK_XX_21", "零日漏洞", "XINGXIU", "GOLD", "ALL_ENEMIES", 230, 3, "DB14", 100, False, 0.0, 0.0, False, False),
        ("SK_XX_22", "玄水绝壁", "XINGXIU", "NONE", "ALL_ALLIES", 0, 0, "BF_WALL_SHIELD", 100, False, 0.45, 0.0, False, False),
        ("SK_XX_23", "垂柳缚龙", "XINGXIU", "EARTH", "ALL_ENEMIES", 220, 2, "DB06", 100, False, 0.0, 0.0, False, False),
        ("SK_XX_24", "金牛破岳", "XINGXIU", "PHYSICAL", "ALL_ENEMIES", 300, 3, None, 0, False, 0.0, 0.0, False, False),
        ("SK_XX_25", "幽冥唤灵", "XINGXIU", "YIN", "ALL_ENEMIES", 280, 2, None, 0, False, 0.0, 0.0, False, False),
        ("SK_XX_26", "玄冥夜幕", "XINGXIU", "YIN", "ALL_ENEMIES", 270, 2, None, 0, False, 0.0, 0.0, False, False),
        ("SK_XX_27", "水载万川", "XINGXIU", "WATER", "ALL_ENEMIES", 300, 3, "DB01", 100, False, 0.0, 0.0, False, False),
    ]
    for sid, name, cat, elem, scope, coef, brk, st, ch, cleanse, sh, mpr, dispel, det in xx_skills:
        htype = "MAX_HP_PERCENT" if sid == "SK_XX_20" else "NONE"
        hratio = 0.65 if sid == "SK_XX_20" else 0.0
        gcrit = sid == "SK_XX_24"
        implant = sid == "SK_XX_21"
        skills.append(mk_skill(
            sid, name, cat, elem, scope, coef, 1, 0, brk,
            ign_brk=(brk >= 2), gcrit=gcrit, htype=htype, hratio=hratio,
            shield=sh, mp_rec=mpr, st_id=st, st_ch=ch,
            cleanse=cleanse, dispel=dispel, detonate=det, implant=implant,
            desc=f"星宿奥义·{name}"
        ))

    # --- 44 Enemy & BOSS Skills ---
    enemy_skills = [
        ("SK_EN_01", "早八怨念波", "MAGIC", "YIN", "SINGLE_ENEMY", 125, "DB06", 45),
        ("SK_EN_02", "星隙撕裂爪", "PHYSICAL", "PHYSICAL", "SINGLE_ENEMY", 135, "DB13", 60),
        ("SK_EN_03", "冰红茶喷射", "MAGIC", "WATER", "ALL_ENEMIES", 110, "DB04", 40),
        ("SK_EN_04", "合规警棍击", "PHYSICAL", "GOLD", "SINGLE_ENEMY", 145, "DB08", 50),
        ("SK_EN_05", "过载电弧", "MAGIC", "GOLD", "ALL_ENEMIES", 120, "DB14", 55),
        ("SK_EN_06", "炭火烤串弹", "MAGIC", "FIRE", "SINGLE_ENEMY", 150, "DB05", 70),
        ("SK_EN_07", "蓝屏死机咒", "MAGIC", "YIN", "SINGLE_ENEMY", 140, "DB09", 60),
        ("SK_EN_08", "996催命铃", "DEBUFF", "NONE", "ALL_ENEMIES", 105, "DB16", 85),
        ("SK_EN_09", "青鸾风刃", "MAGIC", "WOOD", "ALL_ENEMIES", 165, "DB00", 50),
        ("SK_EN_10", "幽冥拘魂锁", "MAGIC", "YIN", "SINGLE_ENEMY", 170, "DB07", 55),
        ("SK_BOSS_LOU_GOLD", "暴走金剑雨", "PHYSICAL", "GOLD", "ALL_ENEMIES", 145, "DB00", 75),
        ("SK_BOSS_JING_JAIL", "朱雀木狱镇", "MAGIC", "WOOD", "ALL_ENEMIES", 155, "DB08", 65),
        ("SK_BOSS_LING_GALE", "青鸾裁决刃", "MAGIC", "YANG", "ALL_ENEMIES", 180, "DB00", 60),
        ("SK_BOSS_PIG_FEAST", "偷吃烤全羊", "HEAL", "NONE", "SELF", 0, None, 0),
        ("SK_BOSS_SNAKE_BURN", "赤翼焚毁矩阵", "MAGIC", "FIRE", "ALL_ENEMIES", 190, "DB05", 100),
        ("SK_BOSS_LAW_FINE", "天道违约罚单", "DEBUFF", "NONE", "ALL_ENEMIES", 140, "DB16", 100),
        ("SK_BOSS_BLOOD_ILLUSION", "伪血魔心魔斩", "PHYSICAL", "YIN", "ALL_ENEMIES", 200, "DB13", 85),
        ("SK_BOSS_TAIYI_LASER", "太一零号星轨炮", "MAGIC", "GOLD", "ALL_ENEMIES", 240, "DB14", 80),
        ("SK_BOSS_KPI_EXEC", "KPI末位淘汰斩", "PHYSICAL", "YANG", "SINGLE_ENEMY", 290, "DB16", 100),
        ("SK_BOSS_AUDIT_DISPEL", "天道合规稽核", "DISPEL", "NONE", "ALL_ENEMIES", 130, "DB16", 80),
        ("SK_BOSS_SOLAR_FLARE", "大日金阳焚", "MAGIC", "YANG", "ALL_ENEMIES", 230, "DB05", 80),
        ("SK_BOSS_LUNAR_BIND", "太阴玄月缚", "MAGIC", "YIN", "ALL_ENEMIES", 220, "DB12", 80),
        ("SK_BOSS_ECLIPSE", "因果抹除·日月蚀", "ULTIMATE", "COMPOSITE", "ALL_ENEMIES", 340, "DB17", 100),
        ("SK_BOSS_QUEEN_CANOPY", "瑶池华盖·群丹禁", "DEBUFF", "YANG", "ALL_ENEMIES", 210, "DB10", 100),
        ("SK_BOSS_QUEEN_PIN", "天罚金簪·熵死", "MAGIC", "YIN", "ALL_ENEMIES", 280, "DB17", 100),
        ("SK_BOSS_ENTROPY_END", "概念热寂·万物归零", "ULTIMATE", "YIN", "ALL_ENEMIES", 380, "DB17", 100),
        ("SK_BOSS_DEV_HOTFIX", "老陆·线上强制热更", "MAGIC", "COMPOSITE", "ALL_ENEMIES", 320, "DB14", 100),
    ]
    # Add 17 more classic/elemental monster skills so Enemy/Boss skill pool reaches exactly 44 (total 144)
    for i in range(17):
        el = ["PHYSICAL", "GOLD", "WOOD", "WATER", "FIRE", "EARTH", "YIN", "YANG"][i % 8]
        db_st = ["DB00", "DB01", "DB02", "DB03", "DB04", "DB05", "DB06", "DB13"][i % 8]
        enemy_skills.append((
            f"SK_EN_EXTRA_{i+1:02d}", f"星隙异变技·{i+1}", "PHYSICAL" if el == "PHYSICAL" else "MAGIC",
            el, "SINGLE_ENEMY" if i % 2 == 0 else "ALL_ENEMIES", 140 + i * 8, db_st, 55
        ))

    for sid, name, cat, elem, scope, coef, st, ch in enemy_skills:
        htype = "MAX_HP_PERCENT" if sid == "SK_BOSS_PIG_FEAST" else "NONE"
        hratio = 0.25 if sid == "SK_BOSS_PIG_FEAST" else 0.0
        dispel = sid == "SK_BOSS_AUDIT_DISPEL"
        skills.append(mk_skill(
            sid, name, cat, elem, scope, coef, 1, 0, 0,
            htype=htype, hratio=hratio, st_id=st, st_ch=ch, dispel=dispel,
            desc=f"敌方技能·{name}"
        ))

    write_json("tables/skills.json", skills)
    return skills

# ---------------------------------------------------------------------------
# 3. Heroes (6 playable heroes with exact growth formulas & 60 skills)
# ---------------------------------------------------------------------------
def build_heroes():
    heroes = [
        {
            "id": "fang", "index": 0, "name": "方天涯", "chatNickname": "早八剑仙(在线求捞)",
            "weaponType": "LIGHT_SWORD", "roleSummary": "高速物攻连击手 / 破势先手 / 全能净化辅助",
            "portraitKey": "hero_fang", "defaultWeaponId": "W00",
            "reserveEntryEffect": "星隙剑鸣：登场速度微幅提升",
            "growth": {"baseHp": 120, "hpGrowth": 42, "baseMp": 60, "mpGrowth": 4, "basePAtk": 42, "pAtkGrowth": 15,
                       "basePDef": 40, "pDefGrowth": 16, "baseMAtk": 38, "mAtkGrowth": 12, "baseMDef": 45, "mDefGrowth": 9,
                       "baseSpd": 34, "spdGrowth": 8, "baseCritPct": 20},
            "skills": [
                {"learnLevel": 1, "skillId": "SK_FANG_01"}, {"learnLevel": 5, "skillId": "SK_FANG_02"},
                {"learnLevel": 12, "skillId": "SK_FANG_03"}, {"learnLevel": 20, "skillId": "SK_FANG_04"},
                {"learnLevel": 30, "skillId": "SK_FANG_05"}, {"learnLevel": 42, "skillId": "SK_FANG_06"},
                {"learnLevel": 55, "skillId": "SK_FANG_07"}, {"learnLevel": 68, "skillId": "SK_FANG_08"},
                {"learnLevel": 82, "skillId": "SK_FANG_09"}, {"learnLevel": 98, "skillId": "SK_FANG_10"}
            ]
        },
        {
            "id": "wanqing", "index": 1, "name": "叶婉青", "chatNickname": "青儿(糖葫芦原教旨主义)",
            "weaponType": "SPIRIT_FAN", "roleSummary": "双防均衡战辅 / 五行全覆盖破盾 / 护盾反制",
            "portraitKey": "hero_wanqing", "defaultWeaponId": "W20",
            "reserveEntryEffect": "青风入阵：登场微护全队",
            "growth": {"baseHp": 115, "hpGrowth": 38, "baseMp": 85, "mpGrowth": 6, "basePAtk": 36, "pAtkGrowth": 12,
                       "basePDef": 38, "pDefGrowth": 16, "baseMAtk": 38, "mAtkGrowth": 14, "baseMDef": 38, "mDefGrowth": 16,
                       "baseSpd": 26, "spdGrowth": 6, "baseCritPct": 20},
            "skills": [
                {"learnLevel": 1, "skillId": "SK_WQ_01"}, {"learnLevel": 8, "skillId": "SK_WQ_02"},
                {"learnLevel": 16, "skillId": "SK_WQ_03"}, {"learnLevel": 25, "skillId": "SK_WQ_04"},
                {"learnLevel": 34, "skillId": "SK_WQ_05"}, {"learnLevel": 46, "skillId": "SK_WQ_06"},
                {"learnLevel": 58, "skillId": "SK_WQ_07"}, {"learnLevel": 70, "skillId": "SK_WQ_08"},
                {"learnLevel": 84, "skillId": "SK_WQ_09"}, {"learnLevel": 98, "skillId": "SK_WQ_10"}
            ]
        },
        {
            "id": "lu", "index": 2, "name": "陆知远", "chatNickname": "野生架构师·阿远",
            "weaponType": "RUNE_DECK", "roleSummary": "弱点解析师 / 破盾专家 / 团队回蓝与科技干扰",
            "portraitKey": "hero_lu", "defaultWeaponId": "W30",
            "reserveEntryEffect": "终端热插拔：登场扫描敌弱点",
            "growth": {"baseHp": 105, "hpGrowth": 34, "baseMp": 95, "mpGrowth": 7, "basePAtk": 26, "pAtkGrowth": 8,
                       "basePDef": 32, "pDefGrowth": 12, "baseMAtk": 40, "mAtkGrowth": 14, "baseMDef": 40, "mDefGrowth": 15,
                       "baseSpd": 32, "spdGrowth": 7, "baseCritPct": 18},
            "skills": [
                {"learnLevel": 1, "skillId": "SK_LU_01"}, {"learnLevel": 7, "skillId": "SK_LU_02"},
                {"learnLevel": 15, "skillId": "SK_LU_03"}, {"learnLevel": 24, "skillId": "SK_LU_04"},
                {"learnLevel": 35, "skillId": "SK_LU_05"}, {"learnLevel": 48, "skillId": "SK_LU_06"},
                {"learnLevel": 60, "skillId": "SK_LU_07"}, {"learnLevel": 72, "skillId": "SK_LU_08"},
                {"learnLevel": 86, "skillId": "SK_LU_09"}, {"learnLevel": 98, "skillId": "SK_LU_10"}
            ]
        },
        {
            "id": "xiyu", "index": 3, "name": "胡惜雨", "chatNickname": "星君已离线(勿cue)",
            "weaponType": "GUQIN", "roleSummary": "绝对法核炮台 / 末速沉着双法连发 / 全体大奶与驱散",
            "portraitKey": "hero_xiyu", "defaultWeaponId": "W13",
            "reserveEntryEffect": "抚琴登场：全队回复10%真元",
            "growth": {"baseHp": 110, "hpGrowth": 36, "baseMp": 120, "mpGrowth": 9, "basePAtk": 30, "pAtkGrowth": 10,
                       "basePDef": 32, "pDefGrowth": 11, "baseMAtk": 46, "mAtkGrowth": 17, "baseMDef": 44, "mDefGrowth": 21,
                       "baseSpd": 16, "spdGrowth": 4, "baseCritPct": 22},
            "skills": [
                {"learnLevel": 1, "skillId": "SK_XIYU_01"}, {"learnLevel": 10, "skillId": "SK_XIYU_02"},
                {"learnLevel": 18, "skillId": "SK_XIYU_03"}, {"learnLevel": 28, "skillId": "SK_XIYU_04"},
                {"learnLevel": 38, "skillId": "SK_XIYU_05"}, {"learnLevel": 48, "skillId": "SK_XIYU_06"},
                {"learnLevel": 60, "skillId": "SK_XIYU_07"}, {"learnLevel": 72, "skillId": "SK_XIYU_08"},
                {"learnLevel": 86, "skillId": "SK_XIYU_09"}, {"learnLevel": 98, "skillId": "SK_XIYU_10"}
            ]
        },
        {
            "id": "muyunfeng", "index": 4, "name": "慕云峰", "chatNickname": "剑修慕某(语音转文字)",
            "weaponType": "GREATSWORD", "roleSummary": "前排重装坦克 / 援护嘲讽 / 反击反伤流核心",
            "portraitKey": "hero_muyunfeng", "defaultWeaponId": "W42",
            "reserveEntryEffect": "护道重锋：登场自动获得20%MaxHP护盾",
            "growth": {"baseHp": 150, "hpGrowth": 50, "baseMp": 65, "mpGrowth": 4, "basePAtk": 40, "pAtkGrowth": 14,
                       "basePDef": 48, "pDefGrowth": 20, "baseMAtk": 28, "mAtkGrowth": 9, "baseMDef": 36, "mDefGrowth": 13,
                       "baseSpd": 22, "spdGrowth": 5, "baseCritPct": 18},
            "skills": [
                {"learnLevel": 1, "skillId": "SK_MU_01"}, {"learnLevel": 10, "skillId": "SK_MU_02"},
                {"learnLevel": 20, "skillId": "SK_MU_03"}, {"learnLevel": 30, "skillId": "SK_MU_04"},
                {"learnLevel": 42, "skillId": "SK_MU_05"}, {"learnLevel": 54, "skillId": "SK_MU_06"},
                {"learnLevel": 66, "skillId": "SK_MU_07"}, {"learnLevel": 78, "skillId": "SK_MU_08"},
                {"learnLevel": 88, "skillId": "SK_MU_09"}, {"learnLevel": 98, "skillId": "SK_MU_10"}
            ]
        },
        {
            "id": "su", "index": 5, "name": "苏见微", "chatNickname": "见微(拒绝加班版)",
            "weaponType": "TWIN_BLADES", "roleSummary": "极限高速暴击刺客 / 阴阳双形态 / 异常引爆核爆手",
            "portraitKey": "hero_su", "defaultWeaponId": "W52",
            "reserveEntryEffect": "审计突袭：登场速度+20%",
            "growth": {"baseHp": 100, "hpGrowth": 33, "baseMp": 80, "mpGrowth": 6, "basePAtk": 44, "pAtkGrowth": 16,
                       "basePDef": 30, "pDefGrowth": 11, "baseMAtk": 42, "mAtkGrowth": 15, "baseMDef": 34, "mDefGrowth": 12,
                       "baseSpd": 40, "spdGrowth": 10, "baseCritPct": 32},
            "skills": [
                {"learnLevel": 1, "skillId": "SK_SU_01"}, {"learnLevel": 12, "skillId": "SK_SU_02"},
                {"learnLevel": 22, "skillId": "SK_SU_03"}, {"learnLevel": 34, "skillId": "SK_SU_04"},
                {"learnLevel": 46, "skillId": "SK_SU_05"}, {"learnLevel": 58, "skillId": "SK_SU_06"},
                {"learnLevel": 70, "skillId": "SK_SU_07"}, {"learnLevel": 82, "skillId": "SK_SU_08"},
                {"learnLevel": 90, "skillId": "SK_SU_09"}, {"learnLevel": 98, "skillId": "SK_SU_10"}
            ]
        }
    ]
    write_json("tables/heroes.json", heroes)

# ---------------------------------------------------------------------------
# 4. Complete 28 XingXiu (14 returning + 14 new, 100% non-missable)
# ---------------------------------------------------------------------------
def build_xingxiu():
    specs = [
        # Eastern Azure Dragon (7)
        ("XX00", 0, "房日兔", "EAST_QINGLONG", "spr_157", "售货机闯入者 / 群主兔大姐", 2, "SK_XX_00", ["BF39","BF46","BF41","BF43"], ["ITEM_CARROT_DRINK","ITEM_TARO_MILKTEA"], "MAIN_QUEST", "M00", "算你小子有良心！比星宿宫工作餐强一百倍！"),
        ("XX03", 3, "箕水豹", "EAST_QINGLONG", "spr_160", "暴雨涉水极速外送员", 18, "SK_XX_03", ["BF12","BF61","BF14","BF54"], ["ITEM_ICED_AMERICANO","ITEM_COLA"], "SIDE_QUEST", "SQ01", "现世电动车居然限速25？本座跑着送比它快多了！"),
        ("XX04", 4, "尾火虎", "EAST_QINGLONG", "spr_161", "老城烧烤摊炭火总顾问", 22, "SK_XX_04", ["BF15","BF56","BF17","BF67"], ["ITEM_ROAST_PORK"], "SIDE_QUEST", "SQ02", "滋滋冒油的烤五花加孜然……天庭蟠桃是什么垃圾？"),
        ("XX05", 5, "氐土貉", "EAST_QINGLONG", "spr_162", "夜市盲盒大亨 / V我50始祖", 25, "SK_XX_05", ["BF18","BF69","BF20","BF57"], ["ITEM_ROAST_PORK","ITEM_TARO_MILKTEA"], "SIDE_QUEST", "SQ04", "V我50助我东山再起！下次给你打九九折！"),
        ("XX08", 8, "心月狐", "EAST_QINGLONG", "spr_165", "汉服体验馆神秘女店主", 35, "SK_XX_08", ["BF80","BF47","BF82","BF45"], ["ITEM_TARO_MILKTEA","ITEM_HERB_TEA"], "SIDE_QUEST", "SQ08", "月色与茶香皆如旧年，多谢你还记得。"),
        ("XX10", 10, "亢金龙", "EAST_QINGLONG", "spr_167", "要求缴五险一金的时空大忙龙", 45, "SK_XX_10", ["BF27","BF32","BF48","BF68"], ["ITEM_HERB_TEA","ITEM_ICED_AMERICANO"], "MAIN_QUEST", "M09", "帮你们开时空门可以，记得按劳动法给本龙算三倍加班费！"),
        ("XX13", 13, "角木蛟", "EAST_QINGLONG", "spr_170", "植物园古树守护灵", 50, "SK_XX_13", ["BF09","BF11","BF66","BF55"], ["ITEM_HERB_TEA","ITEM_TANGHULU_BOX"], "SIDE_QUEST", "SQ09", "能再随慕云峰并肩作战，旧怨早已随风散去。"),
        # Western White Tiger (7)
        ("XX01", 1, "娄金狗", "WEST_BAIHU", "spr_158", "银杏路便利店暖气大金毛", 10, "SK_XX_01", ["BF06","BF64","BF08","BF53"], ["ITEM_GRILLED_NOODLE","ITEM_ROAST_PORK"], "MAIN_QUEST", "M01", "汪！烤冷面比劣质不锈钢好吃多了！"),
        ("XX02", 2, "毕月乌", "WEST_BAIHU", "spr_159", "校园外卖大盗 & 抓娃娃克星", 14, "SK_XX_02", ["BF33","BF44","BF29","BF60"], ["ITEM_GRILLED_NOODLE"], "SIDE_QUEST", "SQ03", "加倍香菜烤冷面！下次我不偷拿你们宿舍外卖了！"),
        ("XX06", 6, "参水猿", "WEST_BAIHU", "spr_163", "公园象棋大爷 / C++考古员", 30, "SK_XX_06", ["BF24","BF38","BF51","BF76"], ["ITEM_HERB_TEA","ITEM_ICED_AMERICANO"], "MAIN_QUEST", "M05", "老夫研究明白那段祖传注释了：确实不能动！"),
        ("XX07", 7, "昴日鸡", "WEST_BAIHU", "spr_164", "暴怒纠错读音早八闹钟", 30, "SK_XX_07", ["BF77","BF42","BF79","BF59"], ["ITEM_TANGHULU_BOX","ITEM_CARROT_DRINK"], "MAIN_QUEST", "M07", "念 mǎo（三声）！不错，你小子语文没挂科！"),
        ("XX09", 9, "觜火猴", "WEST_BAIHU", "spr_166", "密室逃脱老板 / 灵魂拷问官", 40, "SK_XX_09", ["BF30","BF23","BF52","BF63"], ["ITEM_COLA","ITEM_TANGHULU_BOX"], "SIDE_QUEST", "SQ05", "行吧，这次六道题你答得比上一部机灵多了！"),
        ("XX11", 11, "奎木狼", "WEST_BAIHU", "spr_168", "健身房八块腹肌深蹲教练", 45, "SK_XX_11", ["BF21","BF26","BF49","BF65"], ["ITEM_ROAST_PORK","ITEM_CARROT_DRINK"], "SIDE_QUEST", "SQ06", "蛋白质到位！吃完再加练三组深蹲！"),
        ("XX12", 12, "胃土雉", "WEST_BAIHU", "spr_169", "华强北液冷装机兼炼器宗师", 48, "SK_XX_12", ["BF36","BF35","BF50","BF62"], ["ITEM_ICED_AMERICANO","ITEM_COLA"], "SIDE_QUEST", "SQ07", "液冷超频法器已就位，放心，绝不除零崩溃！"),
        # Southern Vermilion Bird (7 NEW)
        ("XX15", 15, "井木犴", "SOUTH_ZHUQUE", None, "地铁安检执纪官", 16, "SK_XX_15", ["BF85","BF10","BF96","BF48"], ["ITEM_ICED_AMERICANO"], "MAIN_QUEST", "M02", "摘掉归墟电子项圈后浑身舒坦！插队者依旧严惩！"),
        ("XX17", 17, "翼火蛇", "SOUTH_ZHUQUE", None, "红发机车飙车大姐头", 28, "SK_XX_17", ["BF16","BF86","BF88","BF59"], ["ITEM_ROAST_PORK","ITEM_COLA"], "MAIN_QUEST", "M05", "归墟那群画大饼的老板，早该烧光他们的PPT！"),
        ("XX19", 19, "星日马", "SOUTH_ZHUQUE", None, "江海马拉松幽灵先锋将", 42, "SK_XX_19", ["BF78","BF97","BF85","BF_FIRST_STRIKE"], ["ITEM_CARROT_DRINK"], "MAIN_QUEST", "M08", "星君所指，铁蹄必至！这胡萝卜饮品味道尚可。"),
        ("XX20", 20, "张月鹿", "SOUTH_ZHUQUE", None, "天文台Lo-Fi白鹿医者", 42, "SK_XX_20", ["BF89","BF46","BF84","BF26"], ["ITEM_TARO_MILKTEA","ITEM_HERB_TEA"], "MAIN_QUEST", "M08", "配着白噪音喝三分糖芋泥波波，太治愈了。"),
        ("XX23", 23, "柳土獐", "SOUTH_ZHUQUE", None, "拒绝007加班的园丁神兽", 36, "SK_XX_23", ["BF19","BF91","BF96","BF64"], ["ITEM_HERB_TEA"], "SIDE_QUEST", "SQ10", "终于双休了！这辈子再也不帮归墟催生绿植！"),
        ("XX25", 25, "鬼金羊", "SOUTH_ZHUQUE", None, "镜廊哥特风守灵小绵羊", 48, "SK_XX_25", ["BF81","BF60","BF92","BF82"], ["ITEM_TANGHULU_BOX"], "MAIN_QUEST", "M12", "逝者的声音并不吓人，他们只是想被好好告别。"),
        ("XX27", 27, "轸水蚓", "SOUTH_ZHUQUE", None, "把生死簿写成SQL的书虫", 55, "SK_XX_27", ["BF13","BF93","BF95","BF105"], ["ITEM_ICED_AMERICANO"], "SIDE_QUEST", "SQ12", "索引已建好，查询耗时从三百年降至0.4毫秒！"),
        # Northern Black Tortoise (7 NEW)
        ("XX14", 14, "危月燕", "NORTH_XUANWU", None, "午夜无人机风衣女侠", 15, "SK_XX_14", ["BF87","BF22","BF30","BF91"], ["ITEM_COLA"], "MAIN_QUEST", "M02", "摩天楼顶的风比天庭云海自由一万倍！"),
        ("XX16", 16, "室火猪", "NORTH_XUANWU", None, "老城夜市吃播大胃王", 24, "SK_XX_16", ["BF42","BF90","BF16","BF02"], ["ITEM_ROAST_PORK","ITEM_GRILLED_NOODLE"], "MAIN_QUEST", "M04", "王若离姑娘烤的五花肉乃三界第一至宝！"),
        ("XX18", 18, "斗木獬", "NORTH_XUANWU", None, "前天庭法务总监 / 劳动法普法员", 32, "SK_XX_18", ["BF94","BF91","BF72","BF66"], ["ITEM_ICED_AMERICANO","ITEM_HERB_TEA"], "MAIN_QUEST", "M06", "西王母走账违规，本座已准备好全套仲裁证据！"),
        ("XX21", 21, "虚日鼠", "NORTH_XUANWU", None, "云海机房VR赛博黑客鼠", 36, "SK_XX_21", ["BF34","BF98","BF99","BF100"], ["ITEM_COLA"], "MAIN_QUEST", "M10", "冰阔落配光纤辣条，干翻天庭防火墙！"),
        ("XX22", 22, "壁水貐", "NORTH_XUANWU", None, "数据中心社恐大盾哥", 40, "SK_XX_22", ["BF73","BF74","BF102","BF101"], ["ITEM_TARO_MILKTEA"], "MAIN_QUEST", "M10", "……谢、谢谢投喂，我会拼命替大家挡住伤害的！"),
        ("XX24", 24, "牛金牛", "NORTH_XUANWU", None, "粉碎打卡机的996觉醒黄牛", 44, "SK_XX_24", ["BF02","BF_SURE_HIT","BF64","BF104"], ["ITEM_ROAST_PORK"], "SIDE_QUEST", "SQ11", "打工人站起来！谁再画大饼我一斧劈了他！"),
        ("XX26", 26, "女土蝠", "NORTH_XUANWU", None, "鄷都夜班摸鱼检票员", 50, "SK_XX_26", ["BF59","BF60","BF87","BF103"], ["ITEM_ICED_AMERICANO"], "MAIN_QUEST", "M13", "准点下班才是大道至简，这杯美式我收下了。"),
    ]
    out = []
    for xid, idx, name, pal, spr, title, apc, sk, mantras, snacks, stype, qid, quip in specs:
        out.append({
            "id": xid, "index": idx, "name": name, "palace": pal,
            "legacySpriteId": spr, "modernPortrait": f"art_generated/xx_{xid.lower()}.png",
            "modernTitle": title, "apCostPerBattle": apc, "activeSkillId": sk,
            "mantraIds": mantras, "favoriteSnacks": snacks,
            "snackQuips": {snacks[0]: quip},
            "acquireSource": {"type": stype, "questId": qid},
            "fallbackHint": "主线必得" if stype == "MAIN_QUEST" else f"零永久错过：通过支线 {qid} 或星宿互助群追踪补收",
            "isMissable": False
        })
    write_json("tables/xingxiu.json", out)

# ---------------------------------------------------------------------------
# 5. Weapons (48 weapons: 6 types x 8 tiers) & Armors (20 sets x 5 slots = 100)
# ---------------------------------------------------------------------------
def build_equipment():
    w_groups = [
        ("LIGHT_SWORD", [
            ("W00", 0, 1, "天堂长柄伞（星纹版）", "BF19", "W01", 120, "M00初始"),
            ("W01", 1, 15, "玄铁星锋剑", "BF00", "W02", 800, "炼器/商店"),
            ("W02", 2, 30, "霓虹钢刺剑", "BF22", "W03", 2200, "老城商店"),
            ("W03", 3, 45, "昆吾剑·现世改", "BF31", "W04", 5500, "滨海宝箱"),
            ("W04", 4, 60, "碧灵星轨剑", "BF34", "W05", 11000, "云海宝箱"),
            ("W05", 5, 75, "沧水剑·现世改", "BF37", "W06", 20000, "SQ07奖励"),
            ("W06", 6, 90, "凰翔剑·星火改", "BF58", "W07", 36000, "通天阁"),
            ("W07", 7, 105, "未定义·人道星剑", "BF106", None, 60000, "M14零号密钥锻造"),
        ]),
        ("GUQIN", [
            ("W10", 0, 1, "绿绮初音琴", "BF13", "W11", 120, "商店"),
            ("W11", 1, 15, "春雷古韵琴", "BF25", "W12", 800, "商店"),
            ("W12", 2, 30, "环佩星纹琴", "BF28", "W13", 2200, "老城店"),
            ("W13", 3, 45, "绕梁电声琴", "BF62", "W14", 5500, "M08惜雨自带"),
            ("W14", 4, 60, "独幽狐火琴", "BF81", "W15", 11000, "玄阴箱"),
            ("W15", 5, 75, "蛟尾星河琴", "BF93", "W16", 20000, "鄷都箱"),
            ("W16", 6, 90, "凤鸣琴·星君版", "BF68", "W17", 36000, "通天阁"),
            ("W17", 7, 105, "凤鸣九霄·改", "BF107", None, 60000, "SQ14图纸"),
        ]),
        ("SPIRIT_FAN", [
            ("W20", 0, 1, "9块9包邮竹骨折扇", "BF10", "W21", 120, "M01婉青自带"),
            ("W21", 1, 15, "花语流光扇", "BF28", "W22", 800, "商业街"),
            ("W22", 2, 30, "月兔扇·现世改", "BF40", "W23", 2200, "老城店"),
            ("W23", 3, 45, "神火霓虹扇", "BF16", "W24", 5500, "M07觉醒赠礼"),
            ("W24", 4, 60, "灵宠星羽扇", "BF89", "W25", 11000, "归墟箱"),
            ("W25", 5, 75, "金阳断尘扇", "BF78", "W26", 20000, "鄷都箱"),
            ("W26", 6, 90, "凤羽扇·无崖改", "BF63", "W27", 36000, "瑶池箱"),
            ("W27", 7, 105, "青鸾落霞扇", "BF108", None, 60000, "SQ13图纸"),
        ]),
        ("RUNE_DECK", [
            ("W30", 0, 1, "华强北二手平板", "BF85", "W31", 120, "M00初始"),
            ("W31", 1, 15, "魔改机械青轴盘", "BF07", "W32", 800, "商店"),
            ("W32", 2, 30, "射频抓包星仪", "BF98", "W33", 2200, "旧软件园"),
            ("W33", 3, 45, "1998复古工作站", "BF88", "W34", 5500, "M05奖励"),
            ("W34", 4, 60, "虚日液冷超频端", "BF95", "W35", 11000, "M10赠送"),
            ("W35", 5, 75, "太白逆向解析盘", "BF99", "W36", 20000, "M14战利品"),
            ("W36", 6, 90, "八卦量子终端", "BF100", "W37", 36000, "通天阁"),
            ("W37", 7, 105, "零号天机盘", "BF109", None, 60000, "SQ15图纸"),
        ]),
        ("GREATSWORD", [
            ("W40", 0, 1, "道德制式铁重剑", "BF71", "W41", 120, "基础"),
            ("W41", 1, 15, "玄岩镇山剑", "BF42", "W42", 800, "老城店"),
            ("W42", 2, 30, "太素初锋重剑", "BF65", "W43", 2200, "M04慕云峰自带"),
            ("W43", 3, 45, "青藤解禁巨刃", "BF91", "W44", 5500, "无崖箱"),
            ("W44", 4, 60, "霸总黑曜大剑", "BF64", "W45", 11000, "归墟箱"),
            ("W45", 5, 75, "忘川玄铁重锋", "BF102", "W46", 20000, "鄷都箱"),
            ("W46", 6, 90, "东华龙骨巨剑", "BF43", "W47", 36000, "道德星墟"),
            ("W47", 7, 105, "太素无双", "BF110", None, 60000, "SQ16图纸"),
        ]),
        ("TWIN_BLADES", [
            ("W50", 0, 1, "归墟审计裁纸刃", "BF21", "W51", 120, "基础"),
            ("W51", 1, 15, "司南灵镜短刺", "BF86", "W52", 800, "商业街"),
            ("W52", 2, 30, "吹哨人双匕", "BF23", "W53", 2200, "M05苏见微自带"),
            ("W53", 3, 45, "霓虹断账双刃", "BF88", "W54", 5500, "滨海箱"),
            ("W54", 4, 60, "阴阳逆镜双锋", "BF92", "W55", 11000, "归墟88层"),
            ("W55", 5, 75, "幽冥核销影刃", "BF59", "W56", 20000, "鄷都箱"),
            ("W56", 6, 90, "青鸾风影双剑", "BF104", "W57", 36000, "瑶池箱"),
            ("W57", 7, 105, "星澜司南", "BF111", None, 60000, "SQ17图纸"),
        ])
    ]
    weapons = []
    for wtype, lst in w_groups:
        for wid, tier, reqlv, name, p9, nxt, price, src in lst:
            weapons.append({
                "id": wid, "name": name, "weaponType": wtype, "tier": tier,
                "reqLevel": reqlv, "plus9StatusId": p9, "nextTierWeaponId": nxt,
                "buyPrice": price, "sourceHint": src
            })
    write_json("tables/items_weapons.json", weapons)

    set_specs = [
        ("SET00", "江海校园常服套", 1, "阶梯", "气血+8%", "受物伤-8%", None, "BF70", {"hpPct": 8}, {"physReducePct": 8}),
        ("SET01", "轻灵星纹套", 10, "阶梯", "速度+8%", "战斗经验+35%", None, "BF33", {"spdPct": 8}, {"spdPct": 10}),
        ("SET02", "玄铁都市防具套", 20, "阶梯", "物防+12%", "物伤-12%+抗控", None, "BF91", {"pDefPct": 12}, {"physReducePct": 12}),
        ("SET03", "碧水星隙套", 30, "阶梯", "真元+15%", "每回合回蓝4%", None, "BF28", {"mpPct": 15}, {"mpPct": 15}),
        ("SET04", "秘银风行套", 40, "阶梯", "暴击+5%", "速度+18%+物减15%", None, "BF72", {"critPct": 5}, {"spdPct": 18, "physReducePct": 15}),
        ("SET05", "太极调和套", 50, "阶梯", "气血+15%", "每回合回血4%", None, "BF25", {"hpPct": 15}, {"hpPct": 20}),
        ("SET06", "琉璃超导套", 60, "阶梯", "法防+15%", "法减20%+护盾+20%", None, "BF96", {"mDefPct": 15}, {"magicReducePct": 20}),
        ("SET07", "皓月商道套", 70, "阶梯", "金钱+25%", "金钱+60%+掉宝+30%", "BF36", "BF98", {"hpPct": 10}, {"spdPct": 12}),
        ("SET08", "玄冥镇魂套", 80, "阶梯", "异常抗性+25%", "物减25%+根性防秒", "BF91", "BF64", {"pDefPct": 15}, {"physReducePct": 25}),
        ("SET09", "极光太虚套", 90, "阶梯", "速度+15%", "全属性+12%+速度+25%", None, "BF41", {"spdPct": 15}, {"allStatsPct": 12}),
        ("SET10", "青龙孟章神君·改", 85, "四大神君", "法减20%", "法减45%+青龙星宿+25%", None, "BF48", {"magicReducePct": 20}, {"magicReducePct": 45}),
        ("SET11", "白虎监兵神君·改", 85, "四大神君", "气血+20%", "气血+50%+白虎星宿+25%", None, "BF43", {"hpPct": 20}, {"hpPct": 50}),
        ("SET12", "玄武执明神君·改", 85, "四大神君", "真元+20%", "真元+50%+开局护盾", None, "BF96", {"mpPct": 20}, {"mpPct": 50}),
        ("SET13", "朱雀陵光神君·改", 85, "四大神君", "物伤+25%", "物理与火伤+60%", None, "BF04", {"physDmgPct": 25}, {"physDmgPct": 60}),
        ("SET14", "赛博天机套", 45, "特色主题", "破盾+15%", "破盾连携+15%+行动提前", "BF85", "BF95", {"breakPct": 15}, {"spdPct": 15, "breakPct": 20}),
        ("SET15", "夜市烟火套", 35, "特色主题", "丹药零食+25%", "丹药零食+60%+战后回血蓝", "BF90", "BF46", {"hpPct": 12}, {"healPct": 25}),
        ("SET16", "归墟审计套", 65, "特色主题", "异常增伤+20%", "每层异常增伤+12%", "BF88", "BF92", {"critPct": 8}, {"physDmgPct": 18}),
        ("SET17", "鄷都玄冥套", 78, "特色主题", "吸血8%", "吸血15%+吸蓝10%+根性", "BF59", "BF60", {"hpPct": 15}, {"allStatsPct": 10}),
        ("SET18", "瑶池青鸾霞衣套", 95, "特色主题", "治疗+20%", "治疗+40%+溢出转盾", "BF89", "BF101", {"healPct": 20}, {"healPct": 40}),
        ("SET19", "未定义星火神装", 105, "终局毕业", "全属性+15%", "全伤+35%+28宿共鸣", "BF66", "BF99", {"allStatsPct": 15}, {"allStatsPct": 25, "physDmgPct": 35}),
    ]
    slots = [
        ("ARMOR", "护甲"), ("BELT", "腰带"), ("BOOTS", "战靴"), ("NECKLACE", "项链"), ("RING", "星戒")
    ]
    sets = []
    pieces = []
    for sid, name, reqlv, cat, s2, s5, st2, st5, m2, m5 in set_specs:
        sets.append({
            "id": sid, "name": name, "reqLevel": reqlv, "setCategory": cat,
            "twoPieceSummary": s2, "fivePieceSummary": s5,
            "twoPieceStatusId": st2, "fivePieceStatusId": st5,
            "twoPieceStats": m2, "fivePieceStats": m5,
            "sourceHint": f"推荐Lv.{reqlv}"
        })
        for slot, sname in slots:
            scale = max(1, reqlv)
            pieces.append({
                "id": f"ARM_{sid}_{slot}", "name": f"{name.replace('套','')}{sname}",
                "setId": sid, "slot": slot, "reqLevel": reqlv,
                "bonusHp": scale * 12 if slot in ("ARMOR", "BELT") else scale * 5,
                "bonusMp": scale * 3 if slot in ("NECKLACE", "RING") else 0,
                "bonusPDef": scale * 4 if slot == "ARMOR" else scale * 2,
                "bonusMDef": scale * 4 if slot == "NECKLACE" else scale * 2,
                "bonusSpd": scale * 2 if slot == "BOOTS" else 0,
                "buyPrice": 150 + scale * 45
            })
    write_json("tables/items_armors.json", {"sets": sets, "pieces": pieces})

# ---------------------------------------------------------------------------
# 6. Consumables (32) + Materials (32) + Workshop Recipes & 6 Shops
# ---------------------------------------------------------------------------
def build_consumables_and_workshop():
    consumables = [
        # 10 recovery pills
        ("ITEM_SMALL_HP_PILL", "小还丹", "CONSUMABLE", "恢复单体25%HP+400", 80, 400, 25, 0, 0, False, False, False, False, 0, 0, 0, 0, None, 0),
        ("ITEM_BIG_HP_PILL", "大还丹", "CONSUMABLE", "恢复单体55%HP+1200", 260, 1200, 55, 0, 0, False, False, False, False, 0, 0, 0, 0, None, 0),
        ("ITEM_FULL_HP_PILL", "九转回生丹", "CONSUMABLE", "全队满血恢复", 900, 0, 100, 0, 0, True, False, False, False, 0, 0, 0, 0, None, 0),
        ("ITEM_SMALL_MP_PILL", "归元散", "CONSUMABLE", "恢复单体25%MP+100", 100, 0, 0, 100, 25, False, False, False, False, 0, 0, 0, 0, None, 0),
        ("ITEM_BIG_MP_PILL", "仙元散", "CONSUMABLE", "恢复单体55%MP+260", 320, 0, 0, 260, 55, False, False, False, False, 0, 0, 0, 0, None, 0),
        ("ITEM_FULL_MP_PILL", "星海甘露", "CONSUMABLE", "全队满真元恢复", 950, 0, 0, 0, 100, True, False, False, False, 0, 0, 0, 0, None, 0),
        ("ITEM_CLEANSE_PILL", "驱风丸", "CONSUMABLE", "全队清除所有负面状态", 180, 0, 0, 0, 0, True, False, True, False, 0, 0, 0, 0, None, 0),
        ("ITEM_DISPEL_PILL", "却灵丸", "CONSUMABLE", "清除敌全体所有正面增益", 220, 0, 0, 0, 0, False, False, False, True, 0, 0, 0, 0, None, 0),
        ("ITEM_REVIVE_ONE", "回魂丹", "CONSUMABLE", "复活阵亡队友并恢复60%HP（飘字与实际完全一致）", 450, 0, 60, 0, 0, False, True, False, False, 0, 0, 0, 0, None, 0),
        ("ITEM_REVIVE_ALL", "还阳丹", "CONSUMABLE", "全队满血复活（事务单扣修复前作双扣Bug）", 1200, 0, 100, 0, 0, True, True, False, False, 0, 0, 0, 0, None, 0),
        # 6 tactical & star upgrade pills
        ("ITEM_EARTH_BREAK", "地覆丹", "CONSUMABLE", "重创敌方并削减全体6层星隙护盾", 1500, 0, 0, 0, 0, False, False, False, False, 6, 0, 0, 0, None, 0),
        ("ITEM_BREAK_TALISMAN", "破势震雷符", "CONSUMABLE", "无视属性削减敌全体2层护盾", 380, 0, 0, 0, 0, False, False, False, False, 2, 15, 0, 0, None, 0),
        ("ITEM_STAR_PILL_1", "星动丹", "CONSUMABLE", "星宿升至Lv.2并恢复20AP", 500, 0, 0, 0, 0, False, False, False, False, 0, 0, 20, 2, None, 0),
        ("ITEM_STAR_PILL_2", "星闪丹", "CONSUMABLE", "星宿升至Lv.3并恢复45AP", 1200, 0, 0, 0, 0, False, False, False, False, 0, 0, 45, 3, None, 0),
        ("ITEM_STAR_PILL_3", "星耀丹", "CONSUMABLE", "星宿升至Lv.4并恢复80AP", 2600, 0, 0, 0, 0, False, False, False, False, 0, 0, 80, 4, None, 0),
        ("ITEM_RESET_WATER", "忘忧洗髓水", "CONSUMABLE", "重置真言搭配与装备预设", 200, 0, 0, 0, 0, False, False, False, False, 0, 0, 0, 0, None, 0),
        # 8 permanent stat pills
        ("ITEM_PERM_PATK_1", "大力丸", "CONSUMABLE", "永久物攻+2", 800, 0, 0, 0, 0, False, False, False, False, 0, 0, 0, 0, "pAtk", 2),
        ("ITEM_PERM_PATK_2", "巨力丸", "CONSUMABLE", "永久物攻+8", 2800, 0, 0, 0, 0, False, False, False, False, 0, 0, 0, 0, "pAtk", 8),
        ("ITEM_PERM_PDEF_1", "金刚丸", "CONSUMABLE", "永久物防+2", 800, 0, 0, 0, 0, False, False, False, False, 0, 0, 0, 0, "pDef", 2),
        ("ITEM_PERM_MATK_1", "凝神丹", "CONSUMABLE", "永久法攻+2", 800, 0, 0, 0, 0, False, False, False, False, 0, 0, 0, 0, "mAtk", 2),
        ("ITEM_PERM_MDEF_1", "固基丹", "CONSUMABLE", "永久法防+2", 800, 0, 0, 0, 0, False, False, False, False, 0, 0, 0, 0, "mDef", 2),
        ("ITEM_PERM_HP_1", "汇经散", "CONSUMABLE", "永久气血上限+15", 800, 0, 0, 0, 0, False, False, False, False, 0, 0, 0, 0, "hp", 15),
        ("ITEM_PERM_SPD_1", "疾风迅捷丸", "CONSUMABLE", "永久速度+3", 1500, 0, 0, 0, 0, False, False, False, False, 0, 0, 0, 0, "spd", 3),
        ("ITEM_PERM_ALL", "玄冥造化丸", "CONSUMABLE", "永久全属性+5", 4500, 0, 0, 0, 0, False, False, False, False, 0, 0, 0, 0, "all", 5),
        # 8 Modern Milk Tea & XingXiu Snacks
        ("ITEM_ICED_AMERICANO", "冰美式续命装", "SNACK", "回蓝30%并清除昏睡，星宿投喂AP+45", 45, 0, 0, 40, 30, False, False, True, False, 0, 0, 45, 0, None, 0),
        ("ITEM_TARO_MILKTEA", "芋泥波波三分糖", "SNACK", "全队回血40%，婉青/惜雨最爱，星宿AP+55", 95, 0, 40, 0, 0, True, False, False, False, 0, 0, 55, 0, None, 0),
        ("ITEM_HERB_TEA", "绝情谷秘制草药茶", "SNACK", "王若离特供！全队回血回蓝25%且净化，AP+55", 130, 0, 25, 0, 25, True, False, True, False, 0, 0, 55, 0, None, 0),
        ("ITEM_CARROT_DRINK", "胡萝卜能量棒", "SNACK", "房日兔最爱！恢复单体20%HP，投喂AP+60", 50, 200, 20, 0, 0, False, False, False, False, 0, 0, 60, 0, None, 0),
        ("ITEM_ROAST_PORK", "老城秘制烤五花", "SNACK", "室火猪/尾火虎最爱！恢复单体35%HP，投喂AP+60", 75, 350, 35, 0, 0, False, False, False, False, 0, 0, 60, 0, None, 0),
        ("ITEM_GRILLED_NOODLE", "加倍香菜烤冷面", "SNACK", "毕月乌/娄金狗最爱！恢复单体30%HP，投喂AP+60", 60, 300, 30, 0, 0, False, False, False, False, 0, 0, 60, 0, None, 0),
        ("ITEM_COLA", "冰镇肥宅快乐水", "SNACK", "虚日鼠/危月燕最爱！回蓝35%，投喂AP+60", 40, 0, 0, 50, 35, False, False, False, False, 0, 0, 60, 0, None, 0),
        ("ITEM_TANGHULU_BOX", "无崖糖葫芦礼盒", "SNACK", "婉青/星念最爱！连携槽+30%，投喂AP+50", 120, 300, 25, 0, 0, True, False, False, False, 0, 30, 50, 0, None, 0),
    ]
    c_out = []
    for (cid, name, cat, desc, price, hpf, hpp, mpf, mpp, alla, rev, cln, dsp, brk, cg, ap, ulv, ptype, pval) in consumables:
        c_out.append({
            "id": cid, "name": name, "category": cat, "description": desc,
            "buyPrice": price, "sellPrice": price // 2,
            "hpFlat": hpf, "hpPct": hpp, "mpFlat": mpf, "mpPct": mpp,
            "allAllies": alla, "revive": rev, "cleanse": cln, "dispelEnemy": dsp,
            "breakAllAmount": brk, "comboGain": cg, "xingXiuApRestore": ap,
            "xingXiuUpgradeToLevel": ulv, "permStatType": ptype, "permStatValue": pval
        })

    # 32 materials
    mat_specs = [
        ("MAT_GOLD_1", "辰之金", 1, "GOLD"), ("MAT_GOLD_2", "星之金", 2, "GOLD"),
        ("MAT_GOLD_3", "月之金", 3, "GOLD"), ("MAT_GOLD_4", "日之金", 4, "GOLD"),
        ("MAT_WOOD_1", "冬之木", 1, "WOOD"), ("MAT_WOOD_2", "秋之木", 2, "WOOD"),
        ("MAT_WOOD_3", "夏之木", 3, "WOOD"), ("MAT_WOOD_4", "春之木", 4, "WOOD"),
        ("MAT_WATER_1", "北之水", 1, "WATER"), ("MAT_WATER_2", "南之水", 2, "WATER"),
        ("MAT_WATER_3", "西之水", 3, "WATER"), ("MAT_WATER_4", "东之水", 4, "WATER"),
        ("MAT_FIRE_1", "鬼之火", 1, "FIRE"), ("MAT_FIRE_2", "人之火", 2, "FIRE"),
        ("MAT_FIRE_3", "地之火", 3, "FIRE"), ("MAT_FIRE_4", "天之火", 4, "FIRE"),
        ("MAT_EARTH_1", "右之石", 1, "EARTH"), ("MAT_EARTH_2", "左之石", 2, "EARTH"),
        ("MAT_EARTH_3", "下之石", 3, "EARTH"), ("MAT_EARTH_4", "上之石", 4, "EARTH"),
        ("MAT_RARE_DRAGON", "龙之鳞", 5, "YANG"), ("MAT_RARE_PHOENIX", "凤之羽", 5, "FIRE"),
        ("MAT_RARE_QILIN", "麟之角", 5, "EARTH"), ("MAT_RARE_TORTOISE", "龟之甲", 5, "WATER"),
        ("MAT_RARE_DEMON", "妖之胴", 5, "YIN"), ("MAT_RARE_FIEND", "魔之躯", 5, "YIN"),
        ("MAT_RARE_GHOST", "怪之骨", 5, "YIN"),
        ("MAT_CHIP_QUARTZ", "星隙石英芯片", 4, "GOLD"),
        ("MAT_GUIXU_CORE", "归墟超导晶核", 5, "GOLD"),
        ("MAT_FENGDU_SAND", "忘川幽冥砂", 6, "YIN"),
        ("MAT_QINGLUAN_FEATHER", "青鸾净羽", 6, "YANG"),
        ("MAT_STARFIRE_SHARD", "未定义星火碎片", 7, "COMPOSITE"),
    ]
    m_out = [
        {"id": mid, "name": name, "tier": tier, "element": elem, "buyPrice": tier * 90, "description": f"天机工坊{tier}阶锻造炼丹素材"}
        for mid, name, tier, elem in mat_specs
    ]
    write_json("tables/items_consumables.json", {"consumables": c_out, "materials": m_out})

    recipes = [
        {"id": "REC_BIG_HP", "outputItemId": "ITEM_BIG_HP_PILL", "outputQty": 2, "reqWorkshopLevel": 1, "goldCost": 120, "starStoneCost": 0,
         "ingredients": [{"itemId": "MAT_WOOD_1", "qty": 2}, {"itemId": "MAT_WATER_1", "qty": 2}]},
        {"id": "REC_BIG_MP", "outputItemId": "ITEM_BIG_MP_PILL", "outputQty": 2, "reqWorkshopLevel": 1, "goldCost": 140, "starStoneCost": 0,
         "ingredients": [{"itemId": "MAT_WATER_1", "qty": 2}, {"itemId": "MAT_GOLD_1", "qty": 1}]},
        {"id": "REC_BREAK_TAL", "outputItemId": "ITEM_BREAK_TALISMAN", "outputQty": 2, "reqWorkshopLevel": 2, "goldCost": 240, "starStoneCost": 0,
         "ingredients": [{"itemId": "MAT_FIRE_1", "qty": 2}, {"itemId": "MAT_EARTH_1", "qty": 2}]},
        {"id": "REC_REVIVE_ALL", "outputItemId": "ITEM_REVIVE_ALL", "outputQty": 1, "reqWorkshopLevel": 3, "goldCost": 500, "starStoneCost": 1,
         "ingredients": [{"itemId": "MAT_WOOD_2", "qty": 2}, {"itemId": "MAT_FIRE_2", "qty": 2}]},
        {"id": "REC_STAR_PILL_2", "outputItemId": "ITEM_STAR_PILL_2", "outputQty": 1, "reqWorkshopLevel": 4, "goldCost": 600, "starStoneCost": 2,
         "ingredients": [{"itemId": "MAT_CHIP_QUARTZ", "qty": 2}, {"itemId": "MAT_GOLD_2", "qty": 2}]},
        {"id": "REC_STAR_PILL_3", "outputItemId": "ITEM_STAR_PILL_3", "outputQty": 1, "reqWorkshopLevel": 6, "goldCost": 1200, "starStoneCost": 4,
         "ingredients": [{"itemId": "MAT_GUIXU_CORE", "qty": 2}, {"itemId": "MAT_RARE_DRAGON", "qty": 1}]},
        {"id": "REC_PERM_ALL", "outputItemId": "ITEM_PERM_ALL", "outputQty": 1, "reqWorkshopLevel": 7, "goldCost": 2000, "starStoneCost": 5,
         "ingredients": [{"itemId": "MAT_FENGDU_SAND", "qty": 2}, {"itemId": "MAT_QINGLUAN_FEATHER", "qty": 2}]},
    ]
    shops = [
        {"id": "SHOP_CAMPUS", "name": "银杏路24小时便利店", "roomId": "S01:R02", "shopkeeper": "便利店店长",
         "stockItemIds": ["ITEM_SMALL_HP_PILL", "ITEM_SMALL_MP_PILL", "ITEM_ICED_AMERICANO", "ITEM_CARROT_DRINK", "ITEM_GRILLED_NOODLE", "ITEM_COLA", "ITEM_CLEANSE_PILL"]},
        {"id": "SHOP_NIGHTMARKET", "name": "王若离·绝情谷草药奶茶铺", "roomId": "S03:R01", "shopkeeper": "王若离",
         "stockItemIds": ["ITEM_TARO_MILKTEA", "ITEM_HERB_TEA", "ITEM_ROAST_PORK", "ITEM_TANGHULU_BOX", "ITEM_BIG_HP_PILL", "ITEM_REVIVE_ONE", "ITEM_STAR_PILL_1"]},
        {"id": "SHOP_OLDTECH", "name": "吴前贵·华强北装机与法器铺", "roomId": "S04:R01", "shopkeeper": "吴前贵",
         "stockItemIds": ["MAT_GOLD_1", "MAT_GOLD_2", "MAT_CHIP_QUARTZ", "ITEM_BREAK_TALISMAN", "ITEM_DISPEL_PILL"]},
        {"id": "SHOP_STARRUIN", "name": "绝情谷旧庭药炉", "roomId": "S09:R05", "shopkeeper": "仇月岚",
         "stockItemIds": ["ITEM_BIG_HP_PILL", "ITEM_BIG_MP_PILL", "ITEM_REVIVE_ALL", "ITEM_STAR_PILL_2", "MAT_RARE_DRAGON", "MAT_RARE_PHOENIX"]},
        {"id": "SHOP_FENGDU", "name": "奈何桥·孟婆生椰奶茶铺", "roomId": "S11:R03", "shopkeeper": "孟婆",
         "stockItemIds": ["ITEM_FULL_HP_PILL", "ITEM_FULL_MP_PILL", "ITEM_REVIVE_ALL", "MAT_FENGDU_SAND", "ITEM_STAR_PILL_3"]},
        {"id": "SHOP_HEAVEN", "name": "南天门星检补给站", "roomId": "S13:R01", "shopkeeper": "补给仙官",
         "stockItemIds": ["ITEM_FULL_HP_PILL", "ITEM_FULL_MP_PILL", "ITEM_EARTH_BREAK", "ITEM_REVIVE_ALL", "MAT_QINGLUAN_FEATHER", "MAT_STARFIRE_SHARD"]}
    ]
    write_json("tables/workshops.json", {"recipes": recipes, "shops": shops})

# ---------------------------------------------------------------------------
# 7. Enemies (36: E00..E35) & Bosses (48: B00..B47)
# ---------------------------------------------------------------------------
def build_enemies_and_bosses():
    enemy_names = [
        ("E00", "早八怨念球", 0, 2, "S00", ["YANG", "PHYSICAL"]),
        ("E01", "游离星魅", 2, 3, "S00", ["YANG", "WOOD"]),
        ("E02", "失控自动贩卖机", 1, 5, "S00", ["GOLD", "WATER"]),
        ("E03", "催眠合规傀儡", 4, 6, "S00", ["WOOD", "FIRE"]),
        ("E04", "猫巷星隙鼠妖", 3, 12, "S01", ["FIRE", "GOLD"]),
        ("E05", "过载外卖无人机", 3, 14, "S01", ["WATER", "EARTH"]),
        ("E06", "地铁无票幽影", 2, 10, "S02", ["YANG", "GOLD"]),
        ("E07", "归墟外勤特工", 0, 12, "S02", ["WOOD", "YIN"]),
        ("E08", "古井炭火精", 2, 22, "S03", ["WATER", "EARTH"]),
        ("E09", "剧本杀错位鬼影", 4, 23, "S03", ["YANG", "FIRE"]),
        ("E10", "1998蓝屏数据虫", 4, 27, "S04", ["GOLD", "YIN"]),
        ("E11", "软盘磁化魔像", 5, 29, "S04", ["FIRE", "GOLD"]),
        ("E12", "挖矿电弧蛛", 3, 55, "S05", ["EARTH", "WOOD"]),
        ("E13", "冷却塔水灵", 1, 57, "S05", ["EARTH", "GOLD"]),
        ("E14", "996加班傀儡", 4, 61, "S06", ["YANG", "PHYSICAL"]),
        ("E15", "KPI审计巡检机", 5, 63, "S06", ["YIN", "GOLD"]),
        ("E16", "青鸾风卫", 3, 65, "S06", ["GOLD", "YIN"]),
        ("E17", "天书镜像残影", 2, 68, "S06", ["YANG", "YIN"]),
        ("E18", "残影剑修", 0, 38, "S07", ["FIRE", "YIN"]),
        ("E19", "星雪猴精", 3, 39, "S07", ["FIRE", "GOLD"]),
        ("E20", "妖化冰蜘蛛", 4, 41, "S07", ["FIRE", "EARTH"]),
        ("E21", "堕落花妖", 2, 50, "S09", ["FIRE", "GOLD"]),
        ("E22", "狂躁虎妖", 0, 51, "S09", ["WATER", "WOOD"]),
        ("E23", "道德宗旧阵傀", 1, 52, "S09", ["WOOD", "YIN"]),
        ("E24", "玄阴鬼卒", 4, 53, "S10", ["YANG", "FIRE"]),
        ("E25", "跨界机械狼妖", 5, 54, "S10", ["WATER", "GOLD"]),
        ("E26", "潮汐玄冥蟹", 1, 45, "S08", ["EARTH", "WOOD"]),
        ("E27", "忘川摆渡鬼差", 0, 72, "S11", ["YANG", "FIRE"]),
        ("E28", "排队插队恶灵", 3, 74, "S11", ["YANG", "GOLD"]),
        ("E29", "错表索引毒虫", 4, 77, "S11", ["FIRE", "WOOD"]),
        ("E30", "天庭拘魂专员", 5, 79, "S11", ["YANG", "YIN"]),
        ("E31", "通天星轨机甲兵", 5, 84, "S12", ["GOLD", "WATER"]),
        ("E32", "蟠桃大棚机械蜂", 3, 90, "S13", ["FIRE", "YIN"]),
        ("E33", "巡天审计天兵", 0, 92, "S13", ["YIN", "WOOD"]),
        ("E34", "瑶池金甲天将", 1, 94, "S14", ["FIRE", "YIN"]),
        ("E35", "归寂概念黑影", 5, 98, "S15", ["YANG", "PHYSICAL"]),
    ]
    enemies = []
    for idx, (eid, name, ttype, lv, reg, weaks) in enumerate(enemy_names):
        enemies.append({
            "id": eid, "name": name, "templateType": ttype, "baseLevel": lv,
            "regionTag": reg, "spriteId": f"enemy_{eid.lower()}",
            "maxShield": 3 if ttype == 5 else (2 if lv >= 20 else 1),
            "weaknesses": weaks, "immunities": [],
            "skillIds": [f"SK_EN_{(idx % 10) + 1:02d}"],
            "expReward": 45 + lv * 28, "goldReward": 35 + lv * 18,
            "drops": [{"itemId": "MAT_GOLD_1" if lv < 30 else "MAT_CHIP_QUARTZ", "qty": 1, "dropChancePct": 55}]
        })
    write_json("tables/enemies.json", enemies)

    boss_specs = [
        # 21 Main Bosses B00..B20
        ("B00", "星隙巡察傀儡·试用版", 3, 2, ["PHYSICAL", "YANG"], "M00", "S00:R02", None, "SK_EN_01", "SK_EN_02"),
        ("B01", "失控·娄金狗", 8, 3, ["WOOD", "FIRE"], "M01", "S01:R02", None, "SK_BOSS_LOU_GOLD", "SK_EN_02"),
        ("B02", "执纪·井木犴", 13, 4, ["GOLD", "FIRE"], "M02", "S02:R04", None, "SK_BOSS_JING_JAIL", "SK_EN_04"),
        ("B03", "凌霜华（幻影试探）", 18, 5, ["YIN", "EARTH"], "M03", "S06:R01", 50, "SK_BOSS_LING_GALE", "SK_EN_09"),
        ("B04", "暴走·室火猪", 24, 5, ["WATER", "EARTH"], "M04", "S03:R05", None, "SK_BOSS_PIG_FEAST", "SK_EN_06"),
        ("B05", "翼火蛇 & 焚毁矩阵", 30, 6, ["WATER", "GOLD"], "M05", "S04:R04", None, "SK_BOSS_SNAKE_BURN", "SK_EN_07"),
        ("B06", "天庭法务·斗木獬", 35, 6, ["FIRE", "YIN"], "M06", "S00:R05", None, "SK_BOSS_LAW_FINE", "SK_BOSS_AUDIT_DISPEL"),
        ("B07", "心魔幻影·伪血魔", 41, 7, ["YANG", "WOOD"], "M07", "S07:R04", None, "SK_BOSS_BLOOD_ILLUSION", "SK_EN_09"),
        ("B08", "凌霜华 + 星日马 + 张月鹿", 47, 7, ["YIN", "WATER", "GOLD"], "M08", "S08:R04", None, "SK_BOSS_LING_GALE", "SK_BOSS_SOLAR_FLARE"),
        ("B09", "天机机甲·太一零号", 53, 8, ["GOLD", "FIRE", "YIN"], "M09", "S10:R03", None, "SK_BOSS_TAIYI_LASER", "SK_EN_05"),
        ("B10", "失控冷却核心·壁水貐", 59, 8, ["EARTH", "FIRE"], "M10", "S05:R05", None, "SK_BOSS_AUDIT_DISPEL", "SK_EN_05"),
        ("B11", "青鸾神使·凌霜华（完全体）", 65, 9, ["YIN", "EARTH", "GOLD"], "M11", "S06:R04", None, "SK_BOSS_KPI_EXEC", "SK_BOSS_LING_GALE"),
        ("B12", "仙帝道念投影·日月双曜", 70, 9, ["YANG", "YIN"], "M12", "S06:R06", None, "SK_BOSS_SOLAR_FLARE", "SK_BOSS_LUNAR_BIND"),
        ("B13", "鄷都守渡官·女土蝠", 75, 8, ["YANG", "WOOD"], "M13", "S11:R02", None, "SK_EN_10", "SK_BOSS_LUNAR_BIND"),
        ("B14", "太白稽核官（实体完全体）", 81, 10, ["YANG", "FIRE"], "M14", "S11:R06", None, "SK_BOSS_AUDIT_DISPEL", "SK_BOSS_LAW_FINE"),
        ("B15", "昔日之影（经典三主角镜像）", 86, 9, ["PHYSICAL", "WOOD", "YIN"], "M15", "S12:R04", None, "SK_BOSS_BLOOD_ILLUSION", "SK_BOSS_SOLAR_FLARE"),
        ("B16", "破阵守卫·穹顶星傀", 88, 10, ["GOLD", "YIN", "WATER"], "M15", "S12:R05", None, "SK_BOSS_TAIYI_LASER", "SK_BOSS_KPI_EXEC"),
        ("B17", "昆仑之主·西王母（两阶段）", 95, 12, ["YANG", "WOOD", "PHYSICAL"], "M16", "S14:R03", None, "SK_BOSS_QUEEN_CANOPY", "SK_BOSS_QUEEN_PIN"),
        ("B18", "仙帝·日月双曜（真身一阶）", 100, 12, ["YANG", "YIN", "PHYSICAL"], "M17", "S15:R04", None, "SK_BOSS_ECLIPSE", "SK_BOSS_SOLAR_FLARE"),
        ("B19", "天道化身·无极天书（二阶）", 105, 14, ["PHYSICAL", "GOLD", "WOOD", "WATER", "FIRE"], "M17", "S15:R04", None, "SK_BOSS_ECLIPSE", "SK_BOSS_AUDIT_DISPEL"),
        ("B20", "归寂之源·概念熵死（隐藏三阶）", 112, 16, ["PHYSICAL", "GOLD", "WOOD", "WATER", "FIRE", "EARTH", "YIN", "YANG"], "M17", "S15:R04", None, "SK_BOSS_ENTROPY_END", "SK_BOSS_ECLIPSE"),
        # 12 Side XingXiu Bosses B21..B32
        ("B21", "涉水疾影·箕水豹", 17, 4, ["EARTH", "WOOD"], "SQ01", "S01:R01", None, "SK_EN_03", "SK_EN_02"),
        ("B22", "烧烤烈焰·尾火虎", 23, 5, ["WATER", "EARTH"], "SQ02", "S03:R05", None, "SK_EN_06", "SK_BOSS_SNAKE_BURN"),
        ("B23", "外卖大盗·毕月乌", 18, 4, ["YANG", "GOLD"], "SQ03", "S00:R03", None, "SK_EN_01", "SK_EN_05"),
        ("B24", "盲盒奸商·氐土貉", 28, 5, ["WOOD", "WATER"], "SQ04", "S03:R02", None, "SK_EN_08", "SK_EN_04"),
        ("B25", "密室考官·觜火猴", 36, 6, ["WATER", "YIN"], "SQ05", "S01:R04", None, "SK_EN_06", "SK_EN_07"),
        ("B26", "铁血教练·奎木狼", 42, 6, ["GOLD", "FIRE"], "SQ06", "S01:R05", None, "SK_EN_02", "SK_EN_04"),
        ("B27", "液冷宗师·胃土雉", 38, 6, ["WOOD", "GOLD"], "SQ07", "S04:R02", None, "SK_EN_05", "SK_EN_07"),
        ("B28", "记忆幻影·心月狐", 52, 7, ["YANG", "FIRE"], "SQ08", "S10:R02", None, "SK_BOSS_LUNAR_BIND", "SK_EN_10"),
        ("B29", "狂化旧友·角木蛟", 54, 7, ["GOLD", "FIRE"], "SQ09", "S09:R02", None, "SK_BOSS_JING_JAIL", "SK_EN_09"),
        ("B30", "失控绿植·柳土獐", 64, 8, ["WOOD", "WATER"], "SQ10", "S06:R03", None, "SK_EN_08", "SK_EN_09"),
        ("B31", "暴怒黄牛·牛金牛", 65, 8, ["FIRE", "YIN"], "SQ11", "S06:R02", None, "SK_BOSS_KPI_EXEC", "SK_EN_02"),
        ("B32", "档案暴走·轸水蚓", 80, 9, ["EARTH", "GOLD"], "SQ12", "S11:R04", None, "SK_BOSS_AUDIT_DISPEL", "SK_EN_10"),
        # 4 Four-Symbol God Armor Trial Bosses B33..B36
        ("B33", "东方孟章守印龙影", 58, 8, ["GOLD", "FIRE"], "SQ19", "S09:R03", None, "SK_BOSS_JING_JAIL", "SK_EN_09"),
        ("B34", "西方监兵白虎战魂", 62, 8, ["FIRE", "YIN"], "SQ20", "S09:R04", None, "SK_BOSS_LOU_GOLD", "SK_BOSS_KPI_EXEC"),
        ("B35", "东海玄冥巨鼋", 68, 9, ["EARTH", "WOOD"], "SQ21", "S08:R03", None, "SK_BOSS_LUNAR_BIND", "SK_EN_03"),
        ("B36", "南方陵光真炎凤影", 88, 10, ["WATER", "YIN"], "SQ22", "S12:R02", None, "SK_BOSS_SNAKE_BURN", "SK_BOSS_SOLAR_FLARE"),
        # 11 Side & Endless Trial Bosses B37..B47
        ("B37", "猫巷星隙鼠王", 16, 4, ["FIRE", "YANG"], "SQ25", "S01:R03", None, "SK_EN_02", "SK_EN_05"),
        ("B38", "剧本杀失控剧魂", 24, 5, ["YANG", "GOLD"], "SQ24", "S03:R04", None, "SK_EN_01", "SK_EN_10"),
        ("B39", "顾辞·加班狂暴态", 34, 6, ["WOOD", "YIN"], "M06", "S01:R05", None, "SK_EN_08", "SK_BOSS_LAW_FINE"),
        ("B40", "瑶池青鸾追缉官", 92, 10, ["YIN", "GOLD"], "SQ27", "S13:R02", None, "SK_BOSS_LING_GALE", "SK_BOSS_QUEEN_CANOPY"),
        ("B41", "东方青龙七宿联军", 102, 12, ["GOLD", "FIRE"], "SQ28", "S12:R06", None, "SK_BOSS_JING_JAIL", "SK_BOSS_SOLAR_FLARE"),
        ("B42", "西方白虎七宿联军", 104, 12, ["FIRE", "WATER"], "SQ28", "S12:R06", None, "SK_BOSS_LOU_GOLD", "SK_BOSS_KPI_EXEC"),
        ("B43", "南方朱雀七宿联军", 106, 12, ["WATER", "EARTH"], "SQ28", "S12:R06", None, "SK_BOSS_SNAKE_BURN", "SK_BOSS_SOLAR_FLARE"),
        ("B44", "北方玄武七宿联军", 108, 12, ["EARTH", "YANG"], "SQ28", "S12:R06", None, "SK_BOSS_LUNAR_BIND", "SK_BOSS_AUDIT_DISPEL"),
        ("B45", "昔日大反派复仇组", 112, 14, ["YANG", "WOOD"], "SQ28", "S12:R06", None, "SK_BOSS_BLOOD_ILLUSION", "SK_BOSS_ECLIPSE"),
        ("B46", "仙帝与西王母·双神协奏", 116, 15, ["YANG", "YIN", "PHYSICAL"], "SQ28", "S12:R06", None, "SK_BOSS_QUEEN_PIN", "SK_BOSS_ECLIPSE"),
        ("B47", "神秘独立开发者·老陆", 120, 16, ["PHYSICAL", "GOLD", "WOOD", "WATER", "FIRE", "EARTH", "YIN", "YANG"], "SQ28", "S12:R06", None, "SK_BOSS_DEV_HOTFIX", "SK_BOSS_ENTROPY_END"),
    ]
    bosses = []
    for bid, name, lv, sh, weaks, cq, rid, retreat, ult_sk, norm_sk in boss_specs:
        hp = int((260 + 95 * lv + 11.5 * lv * lv) * (1.4 if lv >= 95 else 1.0))
        patk = int(34 + 13 * lv + (lv * lv) / 10.0)
        pdef = int(28 + 11 * lv + (lv * lv) / 13.0)
        matk = int(34 + 13 * lv + (lv * lv) / 10.0)
        mdef = int(28 + 11 * lv + (lv * lv) / 13.0)
        spd = int(24 + 5 * lv)
        stances = ["SOLAR_PHYS_IMMUNE", "LUNAR_MAGIC_IMMUNE"] if bid in ("B12", "B18") else []
        phases = [
            {
                "phaseIndex": 1, "hpMinPct": 51, "hpMaxPct": 100,
                "stanceCycle": stances, "cycleTurns": 3,
                "rules": [
                    {"condition": "TURN_MOD_3_EQ_0", "action": "TELEGRAPH_ULTIMATE", "skillId": ult_sk, "breakToCancel": True, "weight": 100},
                    {"condition": "ALWAYS", "action": "WEIGHTED_POOL", "weightedSkills": {norm_sk: 65, "BASIC_ATK": 35}, "weight": 100}
                ]
            },
            {
                "phaseIndex": 2, "hpMinPct": 0, "hpMaxPct": 50,
                "stanceCycle": stances, "cycleTurns": 3, "shieldReset": sh,
                "onEnterEvent": f"PHASE2_{bid}",
                "rules": [
                    {"condition": "TURN_MOD_3_EQ_0", "action": "TELEGRAPH_ULTIMATE", "skillId": ult_sk, "breakToCancel": True, "weight": 100},
                    {"condition": "PLAYER_HAS_BUFFS >= 3", "action": "CAST", "skillId": "SK_BOSS_AUDIT_DISPEL", "weight": 70},
                    {"condition": "ALWAYS", "action": "WEIGHTED_POOL", "weightedSkills": {ult_sk: 35, norm_sk: 45, "BASIC_ATK": 20}, "weight": 100}
                ]
            }
        ]
        bosses.append({
            "id": bid, "name": name, "level": lv, "maxHp": hp,
            "pAtk": patk, "pDef": pdef, "mAtk": matk, "mDef": mdef, "spd": spd,
            "maxShield": sh, "weaknesses": weaks, "immunities": [],
            "chapterOrQuest": cq, "roomId": rid, "spriteId": f"boss_{bid.lower()}",
            "retreatAtHpPct": retreat, "phases": phases,
            "expReward": 220 + lv * 90, "goldReward": 180 + lv * 65,
            "starStoneReward": 3 + lv // 15,
            "drops": [{"itemId": "ITEM_STAR_PILL_1" if lv < 40 else "ITEM_STAR_PILL_2", "qty": 1, "dropChancePct": 100}]
        })
    write_json("tables/bosses.json", bosses)

# ---------------------------------------------------------------------------
# 8. All 52 Quests (18 Main M00..M17 + 28 Side SQ01..SQ28 + 6 Daily DQ01..DQ06)
# ---------------------------------------------------------------------------
def build_quests():
    main_q = [
        ("M00", "梦醒十点", "S00:R01", "躲避徐教授早八点名，调查教学楼售货机异变并击败试用傀儡。", "XX00", None),
        ("M01", "扇落星痕", "S01:R02", "调查《天书OS》校园异象，在便利店解救叶婉青并击败失控娄金狗。", "XX01", "wanqing"),
        ("M02", "午夜末班车", "S02:R04", "潜入江海地铁七号线星隙专列，解救危月燕与井木犴。", "XX15", None),
        ("M03", "天书体验馆", "S06:R01", "潜入归墟科技体验日取证，与苏见微联手从凌霜华手下突围。", None, None),
        ("M04", "十字路口的剑客", "S03:R01", "捞回因御剑超速被拦的慕云峰，击败城隍古井暴走室火猪。", "XX16", "muyunfeng"),
        ("M05", "1998的古董代码", "S04:R04", "破译苏星澜1998手稿，击败翼火蛇护住初代《星辰劫》服务器。", "XX17", "su"),
        ("M06", "星轨错位之夜", "S00:R05", "摧毁三座校园增幅塔解除催眠，说服天庭法务斗木獬。", "XX18", None),
        ("M07", "无崖残雪，旧梦重圆", "S07:R04", "助叶婉青直面心魔撕碎二选一剧本，唤醒昴日鸡。", "XX07", None),
        ("M08", "跨界信号满格", "S08:R04", "暴雨夜重启百年赤道仪开启星门，迎回胡惜雨真身！", "XX19", "xiyu"),
        ("M09", "旧界回响·两界之盟", "S10:R03", "短暂重返星辰界会合胡清凝与仇月岚，击败太一零号重聚亢金龙。", "XX10", None),
        ("M10", "机房捉鼠记", "S05:R05", "联手虚日鼠编写Chaos.exe，击破太白防火墙收服壁水貐。", "XX21", None),
        ("M11", "突袭归墟大厦", "S06:R04", "强攻88层归墟总部，击败青鸾神使凌霜华瘫痪《天书OS》。", None, None),
        ("M12", "星隙镜廊与天道之谜", "S06:R06", "直面仙帝投影辩道，做出核心理念抉择并收服鬼金羊。", "XX25", None),
        ("M13", "鄷都叫号机", "S11:R02", "携仇月岚探访信息化幽冥鄷都，突破忘川渡口收服女土蝠。", "XX26", None),
        ("M14", "来生桃花约", "S11:R06", "击溃太白稽核官实体，送轩明子仇月岚入轮回并获零号密钥。", None, None),
        ("M15", "群星归位·逆登通天阁", "S12:R05", "乘星轨电梯直闯五层融合塔，战胜第一部经典三人镜像。", None, None),
        ("M16", "大闹瑶池", "S14:R03", "突入瑶池禁殿解救九尾狐王胡翌晨，彻底击败西王母。", None, None),
        ("M17", "天星岩辩道·星落凡尘", "S15:R04", "二十八星宿同耀星空！决战仙帝、无极天书与隐藏归寂之源。", None, None),
    ]
    side_q = [
        ("SQ01", "暴雨涉水骑士", "M03", "S01:R01", "追查暴雨天飙车帮骑手免超时的神秘水影——箕水豹！", "XX03"),
        ("SQ02", "夜市炭火之王", "M04", "S03:R05", "与藏在烧烤炉底的尾火虎比拼精准控火烤串。", "XX04"),
        ("SQ03", "校内外卖大盗", "M03", "S00:R03", "布下加倍香菜烤冷面陷阱活捉毕月乌。", "XX02"),
        ("SQ04", "V我50，东山再起", "M05", "S03:R02", "三连识破古玩巷盲盒奸商氐土貉的套路。", "XX05"),
        ("SQ05", "密室灵魂六问", "M06", "S01:R04", "通关觜火猴的星辰密室灵魂六问。", "XX09"),
        ("SQ06", "铁血深蹲教练", "M07", "S01:R05", "单挑苦练出八块腹肌的奎木狼教练。", "XX11"),
        ("SQ07", "华强北炼器宗师", "M06", "S04:R02", "帮吴前贵组装液冷星力主机，收服胃土雉。", "XX12"),
        ("SQ08", "旧衫映狐影", "M09", "S10:R02", "护送心月狐重走玄阴山收集月华残片。", "XX08"),
        ("SQ09", "枯木逢春之约", "M09", "S09:R02", "慕云峰以无咎剑意安抚并收服角木蛟。", "XX13"),
        ("SQ10", "反内卷植树节", "M11", "S06:R03", "破坏归墟66层007催生阵解救柳土獐。", "XX23"),
        ("SQ11", "粉碎打卡机！", "M11", "S06:R02", "帮42层暴走黄牛牛金牛粉碎打卡机。", "XX24"),
        ("SQ12", "生死簿SQL优化", "M14", "S11:R04", "帮强迫症书虫轸水蚓修复生死簿索引。", "XX27"),
        ("SQ13", "一串迟来的糖葫芦", "M08", "S00:R04", "叶婉青个人羁绊支线：复刻无崖山老摊糖葫芦。", None),
        ("SQ14", "星君的奶茶初体验", "M09", "S01:R01", "胡惜雨个人羁绊支线：逛商业街喝三分糖奶茶打爆音游。", None),
        ("SQ15", "那款2012年的老游戏", "M10", "S04:R01", "陆知远个人羁绊支线：寻访老陆修复初代卡带。", None),
        ("SQ16", "绝情奶茶的红线", "M08", "S03:R01", "慕云峰个人羁绊支线：教剑修用手机写现代情书。", None),
        ("SQ17", "1998的未寄家书", "M14", "S03:R03", "苏见微个人羁绊支线：将苏星澜家书交予苏父。", None),
        ("SQ18", "双姝夜话·不醉不归", "M12", "S03:R03", "叶婉青与胡惜雨天台饮果酒谈心，大幅提升双姝同心度！", None),
        ("SQ19", "青龙孟章遗匣", "M09", "S09:R03", "重探道德宗密室收集青龙神君·改套装。", None),
        ("SQ20", "白虎监兵之试", "M10", "S09:R04", "响应吕林陆小凤跨界来信收集白虎神君·改套装。", None),
        ("SQ21", "玄武执明镇海", "M12", "S08:R03", "镇压东海灯塔玄冥海妖收集玄武神君·改套装。", None),
        ("SQ22", "朱雀陵光浴火", "M15", "S12:R02", "通天阁朱雀炎廊试炼重铸朱雀神君·改套装。", None),
        ("SQ23", "徐教授的神秘算法", "M06", "S00:R05", "找回夹着1998年苏星澜满分试卷的《图论讲义》。", None),
        ("SQ24", "免贵姓陆名仁嘉", "M04", "S03:R04", "帮路人甲剧本杀店老板陆仁嘉抓回跑丢的NPC幽灵。", None),
        ("SQ25", "猫巷的午夜会议", "M03", "S01:R03", "开星瞳偷听流浪猫用修仙黑话开会并击退鼠妖。", None),
        ("SQ26", "星念的成长日记", "M11", "S03:R03", "为小星狐星念收集5种现世奇物。", None),
        ("SQ27", "青鸾的自由羽翼", "M16", "S13:R02", "瑶池外苑接应青鸾一族逃离西王母监视。", None),
        ("SQ28", "无尽星宿试炼", "M16", "S12:R06", "28星宿全明星车轮战与开发者老陆彩蛋终局BOSS战！", None),
    ]
    daily_q = [
        ("DQ01", "绝情奶茶试喝配料", "M04", "S03:R01", "为王若离收集现世草木材料换取星石与奶茶。"),
        ("DQ02", "地铁夜班清障", "M02", "S02:R01", "帮危月燕清理地铁七号线星隙游荡怪。"),
        ("DQ03", "星宿投喂快递单", "M04", "S03:R01", "给已收服星宿投喂现代零食补满活跃度。"),
        ("DQ04", "机房挖矿反制", "M10", "S05:R01", "协助虚日鼠击退高悬赏归墟数据卫兵。"),
        ("DQ05", "鄷都错单纠偏", "M13", "S11:R01", "清理幽冥乱流怪获取顶级幽冥素材。"),
        ("DQ06", "星隙寻宝雷达", "M01", "S00:R03", "根据兔大姐群聊线索开启星瞳寻找隐藏宝箱。"),
    ]
    quests = []
    for idx, (qid, title, rid, summ, xx, hero) in enumerate(main_q):
        quests.append({
            "id": qid, "category": "MAIN", "title": title, "chapterUnlock": qid,
            "isMissable": False, "fallbackRedirectScene": rid, "summary": summ,
            "stages": [
                {"stageId": 1, "objective": f"前往 {rid} 触发【{title}】", "tracker": {"mapId": rid, "x": 8, "y": 8}},
                {"stageId": 2, "objective": f"完成【{title}】核心挑战", "tracker": {"mapId": rid, "x": 10, "y": 8}}
            ],
            "rewards": {"exp": 300 + idx * 450, "money": 200 + idx * 300, "starStone": 3 + idx,
                        "unlockXingXiu": xx, "unlockHero": hero, "items": [{"itemId": "ITEM_TARO_MILKTEA", "qty": 1}]}
        })
    for idx, (qid, title, ch, rid, summ, xx) in enumerate(side_q):
        quests.append({
            "id": qid, "category": "SIDE", "title": title, "chapterUnlock": ch,
            "isMissable": False, "fallbackRedirectScene": "S03:R01", "summary": summ,
            "stages": [
                {"stageId": 1, "objective": f"前往 {rid} 调查【{title}】", "tracker": {"mapId": rid, "x": 10, "y": 8}},
                {"stageId": 2, "objective": f"完成【{title}】并领取奖励", "tracker": {"mapId": rid, "x": 12, "y": 8}}
            ],
            "rewards": {"exp": 500 + idx * 250, "money": 400 + idx * 200, "starStone": 5,
                        "unlockXingXiu": xx, "items": [{"itemId": "ITEM_STAR_PILL_1", "qty": 1}]}
        })
    for qid, title, ch, rid, summ in daily_q:
        quests.append({
            "id": qid, "category": "DAILY", "title": title, "chapterUnlock": ch,
            "isMissable": False, "fallbackRedirectScene": rid, "summary": summ,
            "stages": [{"stageId": 1, "objective": summ, "tracker": {"mapId": rid, "x": 8, "y": 8}}],
            "rewards": {"exp": 400, "money": 350, "starStone": 4, "items": [{"itemId": "ITEM_HERB_TEA", "qty": 1}]}
        })
    write_json("tables/quests.json", quests)

# ---------------------------------------------------------------------------
# 9. World Map: 16 Scenes, Exact 76 Rooms, Exact 225 Unique Chests (112/56/57)
# ---------------------------------------------------------------------------
def build_world_rooms():
    # Each entry: (roomId, sceneId, sceneName, roomName, w, h, tileset, bgm, safe, minLv, maxLv, anchor, (n, r, rift), doors_list, npcs)
    room_specs = [
        # S00 (6 rooms, chests 10/2/5=17)
        ("S00:R01", "S00", "江海大学", "男寝404室", 16, 14, "campus_modern", "bgm_campus_morning", True, 1, 1, True, (2,0,0), ["S00:R02"],
         [("NPC_LU_DORM", "陆知远(电脑桌)", 9, 6, "hero_lu", "S00_M00_PROLOGUE_START")]),
        ("S00:R02", "S00", "江海大学", "第三教学楼与售货机廊", 24, 18, "campus_modern", "bgm_campus_morning", False, 1, 3, False, (2,0,1), ["S00:R01","S00:R03"],
         [("NPC_PROF_XU", "徐教授(讲台)", 8, 6, "npc_xu", "S00_M00_CLASSROOM"),
          ("PROP_VENDING_MACHINE", "自动售货机(异变!)", 16, 8, "prop_vending", "S00_M00_VENDING_MACHINE")]),
        ("S00:R03", "S00", "江海大学", "校内银杏林荫道", 28, 20, "campus_modern", "bgm_campus_morning", False, 3, 6, False, (2,0,1), ["S00:R02","S00:R04","S00:R05","S00:R06","S01:R01"],
         [("NPC_BIYUEWU", "校园外卖架(毕月乌)", 14, 10, "xx_02", "SQ03_BIYUEWU")]),
        ("S00:R04", "S00", "江海大学", "人文学院花园", 22, 18, "campus_modern", "bgm_campus_morning", False, 4, 6, False, (2,1,1), ["S00:R03","S00:R06"],
         [("NPC_WANQING_GARDEN", "叶婉青(糖葫芦摊)", 11, 9, "hero_wanqing", "S00_M01_GARDEN_CLUE")]),
        ("S00:R05", "S00", "江海大学", "图书馆古籍室与顶楼", 24, 20, "campus_modern", "bgm_campus_morning", False, 33, 35, False, (1,1,1), ["S00:R03"],
         [("NPC_DOUMUXIE", "天庭法务·斗木獬", 12, 8, "xx_18", "M06_DOUMUXIE_EVENT")]),
        ("S00:R06", "S00", "江海大学", "校史馆后巷与操场夜市", 26, 20, "campus_modern", "bgm_campus_morning", False, 5, 7, True, (1,0,1), ["S00:R03","S00:R04","S07:R01"], []),

        # S01 (5 rooms, chests 9/3/4=16)
        ("S01:R01", "S01", "银杏路商业街与猫巷", "银杏路主商业街", 30, 20, "city_modern", "bgm_night_market", True, 5, 8, True, (2,0,1), ["S00:R03","S01:R02","S01:R03","S01:R04","S01:R05","S02:R01","S03:R01","S06:R01"],
         [("NPC_JISHUIBAO", "暴雨外卖员(箕水豹)", 14, 9, "xx_03", "SQ01_JISHUIBAO")]),
        ("S01:R02", "S01", "银杏路商业街与猫巷", "24小时便利店", 18, 14, "city_modern", "bgm_night_market", False, 7, 8, False, (2,0,0), ["S01:R01"],
         [("NPC_STORE_WANQING", "叶婉青(便利店异变!)", 10, 7, "hero_wanqing", "S01_M01_CONVENIENCE_STORE"),
          ("NPC_STORE_CLERK", "便利店长(商店)", 6, 5, "npc_clerk", "SHOP_OPEN_CAMPUS")]),
        ("S01:R03", "S01", "银杏路商业街与猫巷", "天桥下流浪猫巷", 22, 18, "city_modern", "bgm_night_market", False, 12, 16, False, (2,1,1), ["S01:R01"], []),
        ("S01:R04", "S01", "银杏路商业街与猫巷", "旧街机厅与星辰密室", 22, 18, "city_modern", "bgm_night_market", False, 32, 36, False, (2,1,1), ["S01:R01"],
         [("NPC_ZUIHUOHOU", "密室老板·觜火猴", 11, 8, "xx_09", "SQ05_ZUIHUOHOU")]),
        ("S01:R05", "S01", "银杏路商业街与猫巷", "商业街健身房与信号塔", 22, 18, "city_modern", "bgm_night_market", False, 34, 40, False, (1,1,1), ["S01:R01"],
         [("NPC_KUIMULANG", "深蹲教练·奎木狼", 11, 8, "xx_11", "SQ06_KUIMULANG")]),

        # S02 (4 rooms, chests 6/2/4=12)
        ("S02:R01", "S02", "江海地铁七号线", "未完工延长线站台", 26, 16, "subway_rift", "bgm_subway_rift", False, 9, 11, True, (2,0,1), ["S01:R01","S02:R02"], []),
        ("S02:R02", "S02", "江海地铁七号线", "午夜星轨专列车厢", 30, 12, "subway_rift", "bgm_subway_rift", False, 10, 13, False, (1,0,1), ["S02:R01","S02:R03"],
         [("NPC_WEIYUEYAN", "危月燕(星轨车厢)", 15, 6, "xx_14", "S02_M02_MIDNIGHT_TRAIN")]),
        ("S02:R03", "S02", "江海地铁七号线", "星隙隧道裂隙", 26, 18, "subway_rift", "bgm_subway_rift", False, 11, 13, False, (2,1,1), ["S02:R02","S02:R04"], []),
        ("S02:R04", "S02", "江海地铁七号线", "地下调度中心", 22, 18, "subway_rift", "bgm_subway_rift", False, 12, 14, False, (1,1,1), ["S02:R03","S05:R01"],
         [("NPC_JINGMUAN", "执纪·井木犴", 11, 9, "xx_15", "S02_M02_BOSS_JINGMUAN")]),

        # S03 (5 rooms, chests 8/4/3=15)
        ("S03:R01", "S03", "老城夜市与民俗古玩巷", "老城夜市排档与奶茶店", 30, 20, "night_market", "bgm_night_market", True, 20, 22, True, (2,1,0), ["S01:R01","S03:R02","S03:R03","S03:R04","S03:R05","S04:R01","S08:R01"],
         [("NPC_MUYUNFENG", "慕云峰(红绿灯路口)", 14, 9, "hero_muyunfeng", "M04_MUYUNFENG_ARRIVE"),
          ("NPC_WANGRUOLI", "王若离(绝情奶茶铺)", 8, 7, "npc_wangruoli", "SHOP_OPEN_NIGHTMARKET")]),
        ("S03:R02", "S03", "老城夜市与民俗古玩巷", "古玩盲盒巷", 24, 18, "night_market", "bgm_night_market", False, 20, 24, False, (2,1,1), ["S03:R01"],
         [("NPC_DITUHE", "墨镜盲盒摊·氐土貉", 12, 8, "xx_05", "SQ04_DITUHE")]),
        ("S03:R03", "S03", "老城夜市与民俗古玩巷", "民俗奇谭编辑部与天台", 20, 16, "night_market", "bgm_night_market", True, 20, 20, True, (1,1,0), ["S03:R01"],
         [("NPC_WORKSHOP_CORE", "天机工坊实体核心", 9, 7, "prop_workshop", "OPEN_WORKSHOP_SCRIPT")]),
        ("S03:R04", "S03", "老城夜市与民俗古玩巷", "路人甲剧本杀店", 20, 16, "night_market", "bgm_night_market", False, 21, 24, False, (1,0,1), ["S03:R01"], []),
        ("S03:R05", "S03", "老城夜市与民俗古玩巷", "城隍古井与后院烧烤炉", 22, 18, "night_market", "bgm_night_market", False, 22, 25, False, (2,1,1), ["S03:R01"],
         [("NPC_WEIHUOHU", "烧烤炉·尾火虎", 14, 10, "xx_04", "SQ02_WEIHUOHU")]),

        # S04 (4 rooms, chests 6/3/3=12)
        ("S04:R01", "S04", "灵动软件园旧址", "旧园大门与老陆装机铺", 24, 18, "retro_park", "bgm_subway_rift", False, 25, 27, True, (2,0,1), ["S03:R01","S04:R02"], []),
        ("S04:R02", "S04", "灵动软件园旧址", "废弃网吧大厅", 24, 18, "retro_park", "bgm_subway_rift", False, 26, 28, False, (2,1,1), ["S04:R01","S04:R03"],
         [("NPC_WEITUZHI", "液冷装机·胃土雉", 12, 9, "xx_12", "SQ07_WEITUZHI")]),
        ("S04:R03", "S04", "灵动软件园旧址", "1998纸质档案室", 22, 18, "retro_park", "bgm_subway_rift", False, 28, 30, False, (1,1,0), ["S04:R02","S04:R04"], []),
        ("S04:R04", "S04", "灵动软件园旧址", "复古初代服务器机房", 22, 18, "retro_park", "bgm_subway_rift", False, 29, 31, False, (1,1,1), ["S04:R03"],
         [("NPC_M05_SERVER", "初代《星辰劫》服务器", 11, 8, "hero_su", "M05_SERVER_TRUTH")]),

        # S05 (5 rooms, chests 7/4/4=15)
        ("S05:R01", "S05", "江海云海超算数据中心", "高架外廊入口", 24, 16, "cyber_dc", "bgm_guixu_corp", False, 54, 56, True, (2,0,1), ["S02:R04","S05:R02","S06:R01"], []),
        ("S05:R02", "S05", "江海云海超算数据中心", "冷却水塔区", 26, 20, "cyber_dc", "bgm_guixu_corp", False, 55, 57, False, (2,1,1), ["S05:R01","S05:R03"], []),
        ("S05:R03", "S05", "江海云海超算数据中心", "虚日鼠光纤迷宫", 26, 20, "cyber_dc", "bgm_guixu_corp", False, 56, 58, False, (1,1,1), ["S05:R02","S05:R04"], []),
        ("S05:R04", "S05", "江海云海超算数据中心", "边缘算力大厅", 24, 18, "cyber_dc", "bgm_guixu_corp", False, 57, 59, False, (1,1,1), ["S05:R03","S05:R05"], []),
        ("S05:R05", "S05", "江海云海超算数据中心", "太白防火墙核心室", 22, 18, "cyber_dc", "bgm_guixu_corp", False, 58, 60, False, (1,1,0), ["S05:R04"],
         [("NPC_M10_CORE", "虚日鼠 & 壁水貐核心", 11, 9, "xx_21", "M10_DATACENTER_CLIMAX")]),

        # S06 (6 rooms, chests 8/5/5=18)
        ("S06:R01", "S06", "归墟科技总部大厦", "一楼大堂与天书体验馆", 28, 20, "guixu_hq", "bgm_guixu_corp", False, 15, 18, True, (2,0,1), ["S01:R01","S05:R01","S06:R02"],
         [("NPC_M03_HALL", "凌霜华发布会主舞台", 14, 8, "npc_ling", "S06_M03_EXPERIENCE_HALL")]),
        ("S06:R02", "S06", "归墟科技总部大厦", "42层KPI渡劫室", 26, 18, "guixu_hq", "bgm_guixu_corp", False, 60, 63, False, (2,1,1), ["S06:R01","S06:R03"],
         [("NPC_NIUJINNIU", "暴走老黄牛·牛金牛", 12, 8, "xx_24", "SQ11_NIUJINNIU")]),
        ("S06:R03", "S06", "归墟科技总部大厦", "66层生态花园中庭", 26, 18, "guixu_hq", "bgm_guixu_corp", False, 62, 64, False, (2,1,1), ["S06:R02","S06:R04"],
         [("NPC_LIUTUZHANG", "园丁·柳土獐", 12, 8, "xx_23", "SQ10_LIUTUZHANG")]),
        ("S06:R04", "S06", "归墟科技总部大厦", "88层凌霜华总裁办公室", 22, 18, "guixu_hq", "bgm_guixu_corp", False, 64, 66, False, (1,1,0), ["S06:R03","S06:R05"],
         [("NPC_M11_LING", "凌霜华(青鸾神使)", 11, 8, "npc_ling", "M11_GUIXU_HQ_CLIMAX")]),
        ("S06:R05", "S06", "归墟科技总部大厦", "地下灵能反应堆", 24, 18, "guixu_hq", "bgm_guixu_corp", False, 66, 68, False, (1,1,1), ["S06:R04","S06:R06"], []),
        ("S06:R06", "S06", "归墟科技总部大厦", "天书镜像空间·星隙镜廊", 26, 20, "star_rift", "bgm_legacy_04_mystery", False, 68, 70, False, (0,1,1), ["S06:R05","S11:R01"],
         [("NPC_M12_EMPEROR", "仙帝道念投影", 13, 9, "npc_emperor", "M12_MIRROR_DEBATE")]),

        # S07 (4 rooms, chests 6/2/4=12, reused Part 1 maps 14/8/15/17)
        ("S07:R01", "S07", "无崖山·现世星隙投影", "残影无崖山门", 20, 20, "legacy_map_14", "bgm_legacy_04_mystery", False, 37, 39, True, (2,0,1), ["S00:R06","S07:R02"], []),
        ("S07:R02", "S07", "无崖山·现世星隙投影", "残影无崖大殿", 16, 20, "legacy_map_8", "bgm_legacy_04_mystery", False, 38, 40, False, (2,0,1), ["S07:R01","S07:R03"], []),
        ("S07:R03", "S07", "无崖山·现世星隙投影", "糖葫芦回廊与后山密径", 24, 24, "legacy_map_15", "bgm_legacy_04_mystery", False, 39, 41, False, (1,1,1), ["S07:R02","S07:R04"], []),
        ("S07:R04", "S07", "无崖山·现世星隙投影", "无崖断崖旧誓台", 24, 24, "legacy_map_17", "bgm_awakening_wanqing", False, 40, 42, True, (1,1,1), ["S07:R03","S12:R01"],
         [("NPC_M07_AWAKEN", "伪血魔心魔结界", 12, 10, "hero_wanqing", "M07_WANQING_AWAKENING")]),

        # S08 (4 rooms, chests 6/4/3=13)
        ("S08:R01", "S08", "滨海古天文台与东海灯塔", "观星海风坡道", 24, 18, "coastal_obs", "bgm_xiyu_descent", False, 43, 45, True, (2,0,1), ["S03:R01","S08:R02","S08:R03"], []),
        ("S08:R02", "S08", "滨海古天文台与东海灯塔", "百年赤道仪穹顶", 22, 18, "coastal_obs", "bgm_xiyu_descent", False, 44, 46, False, (2,1,1), ["S08:R01","S08:R04"], []),
        ("S08:R03", "S08", "滨海古天文台与东海灯塔", "东海灯塔与玄冥礁洞", 24, 18, "coastal_obs", "bgm_xiyu_descent", False, 45, 68, False, (1,2,1), ["S08:R01","S08:R04"], []),
        ("S08:R04", "S08", "滨海古天文台与东海灯塔", "跨界星门祭坛滩", 24, 20, "coastal_obs", "bgm_xiyu_descent", False, 46, 48, True, (1,1,0), ["S08:R02","S08:R03","S09:R01"],
         [("NPC_M08_PORTAL", "暴雨跨界星门(胡惜雨降临)", 12, 9, "hero_xiyu", "M08_XIYU_DESCENT")]),

        # S09 (5 rooms, chests 8/5/4=17, reused maps 21/11/12/18/29)
        ("S09:R01", "S09", "星辰界残墟·道德宗与绝情谷", "东华前山星墟", 28, 24, "legacy_map_21", "bgm_legacy_04_mystery", False, 49, 51, True, (2,0,1), ["S08:R04","S09:R02","S09:R04"], []),
        ("S09:R02", "S09", "星辰界残墟·道德宗与绝情谷", "道德宗演武场", 28, 14, "legacy_map_11", "bgm_legacy_04_mystery", False, 50, 52, False, (2,1,1), ["S09:R01","S09:R03"],
         [("NPC_JIAOMUJIAO", "角木蛟(演武场)", 14, 7, "xx_13", "SQ09_JIAOMUJIAO")]),
        ("S09:R03", "S09", "星辰界残墟·道德宗与绝情谷", "道德宗密室遗迹", 16, 12, "legacy_map_12", "bgm_legacy_04_mystery", True, 50, 52, False, (0,3,1), ["S09:R02"], []),
        ("S09:R04", "S09", "星辰界残墟·道德宗与绝情谷", "绝情谷外长道", 24, 20, "legacy_map_18", "bgm_legacy_04_mystery", False, 50, 52, False, (2,0,1), ["S09:R01","S09:R05","S10:R01"], []),
        ("S09:R05", "S09", "星辰界残墟·道德宗与绝情谷", "绝情谷旧庭", 26, 20, "legacy_map_29", "bgm_legacy_05_peace", True, 50, 50, True, (2,1,0), ["S09:R04"], []),

        # S10 (4 rooms, chests 6/3/3=12, reused maps 1/3/2/36)
        ("S10:R01", "S10", "星辰界残墟·玄阴雪峰与狐祠", "玄阴古雪道", 30, 20, "legacy_map_1", "bgm_legacy_04_mystery", False, 51, 53, False, (2,0,1), ["S09:R04","S10:R02"], []),
        ("S10:R02", "S10", "星辰界残墟·玄阴雪峰与狐祠", "红衣旧亭与记忆廊", 28, 20, "legacy_map_3", "bgm_legacy_03_remembrance", False, 51, 53, False, (2,1,1), ["S10:R01","S10:R03"],
         [("NPC_XINYUEHU", "心月狐(红衣旧亭)", 14, 9, "xx_08", "SQ08_XINYUEHU")]),
        ("S10:R03", "S10", "星辰界残墟·玄阴雪峰与狐祠", "玄阴山顶望月台", 24, 16, "legacy_map_2", "bgm_legacy_04_mystery", False, 52, 54, True, (1,1,0), ["S10:R02","S10:R04","S11:R02"],
         [("NPC_M09_HUQINGNING", "胡清凝 & 亢金龙", 12, 8, "npc_qingning", "M09_STAR_REALM_ALLIANCE")]),
        ("S10:R04", "S10", "星辰界残墟·玄阴雪峰与狐祠", "九尾狐祠雪洞", 22, 20, "legacy_map_36", "bgm_legacy_03_remembrance", False, 53, 55, False, (1,1,1), ["S10:R03"], []),

        # S11 (6 rooms, chests 9/5/4=18)
        ("S11:R01", "S11", "幽冥界·信息化鄷都", "阴司自助检票大厅", 24, 18, "fengdu_cyber", "bgm_underworld_fengdu", True, 71, 72, True, (2,0,1), ["S06:R06","S11:R02"], []),
        ("S11:R02", "S11", "幽冥界·信息化鄷都", "忘川渡船码头", 26, 20, "fengdu_cyber", "bgm_underworld_fengdu", False, 72, 75, False, (2,1,1), ["S11:R01","S11:R03","S10:R03"],
         [("NPC_M13_FERRY", "女土蝠(忘川渡口)", 13, 9, "xx_26", "M13_FENGDU_FERRY")]),
        ("S11:R03", "S11", "幽冥界·信息化鄷都", "奈何桥与孟婆奶茶铺", 26, 16, "fengdu_cyber", "bgm_underworld_fengdu", False, 74, 76, False, (2,1,0), ["S11:R02","S11:R04","S11:R05"], []),
        ("S11:R04", "S11", "幽冥界·信息化鄷都", "轮回SQL档案库", 26, 20, "fengdu_cyber", "bgm_underworld_fengdu", False, 76, 79, False, (1,1,1), ["S11:R03","S11:R06"],
         [("NPC_ZHENSHUIYIN", "书虫·轸水蚓", 13, 9, "xx_27", "SQ12_ZHENSHUIYIN")]),
        ("S11:R05", "S11", "幽冥界·信息化鄷都", "阎罗议事殿", 22, 18, "fengdu_cyber", "bgm_underworld_fengdu", True, 77, 77, False, (1,1,0), ["S11:R03","S11:R06"], []),
        ("S11:R06", "S11", "幽冥界·信息化鄷都", "幽冥死档封印室", 24, 20, "fengdu_cyber", "bgm_legacy_03_remembrance", False, 79, 82, False, (1,1,1), ["S11:R04","S11:R05"],
         [("NPC_M14_SEAL", "轩明子 & 苏星澜残魂", 12, 9, "npc_suxinglan", "M14_PEACH_BLOSSOM_VOW")]),

        # S12 (6 rooms, chests 8/5/5=18, reused maps 9/10)
        ("S12:R01", "S12", "逆行通天阁与试炼塔", "一层·天机电梯大厅", 22, 22, "legacy_map_9", "bgm_legacy_04_mystery", False, 82, 84, True, (2,0,1), ["S07:R04","S12:R02"], []),
        ("S12:R02", "S12", "逆行通天阁与试炼塔", "二层·朱雀炎廊", 22, 22, "legacy_map_10", "bgm_boss_xingxiu", False, 83, 85, False, (1,2,1), ["S12:R01","S12:R03"], []),
        ("S12:R03", "S12", "逆行通天阁与试炼塔", "三层·玄武冰阶", 22, 22, "legacy_map_9", "bgm_boss_xingxiu", False, 84, 86, False, (2,1,1), ["S12:R02","S12:R04"], []),
        ("S12:R04", "S12", "逆行通天阁与试炼塔", "四层·初代镜廊", 22, 22, "legacy_map_10", "bgm_legacy_01_battle", False, 85, 87, False, (1,1,1), ["S12:R03","S12:R05"], []),
        ("S12:R05", "S12", "逆行通天阁与试炼塔", "五层·穹顶星梯", 22, 22, "legacy_map_9", "bgm_boss_xingxiu", False, 87, 88, True, (1,1,1), ["S12:R04","S12:R06","S13:R01"],
         [("NPC_M15_TOWER", "通天阁穹顶守卫", 11, 10, "boss_b16", "M15_TONGTIAN_CLIMAX")]),
        ("S12:R06", "S12", "逆行通天阁与试炼塔", "顶层隐秘·无尽星宿试炼塔", 24, 24, "heaven_celestial", "bgm_boss_xingxiu", False, 95, 120, False, (1,0,0), ["S12:R05"], []),

        # S13 (4 rooms, chests 6/3/3=12)
        ("S13:R01", "S13", "南天门与瑶池外苑", "南天星检门", 26, 20, "heaven_celestial", "bgm_yaochi_war", False, 89, 91, True, (2,0,1), ["S12:R05","S13:R02","S13:R03"], []),
        ("S13:R02", "S13", "南天门与瑶池外苑", "蟠桃冷链大棚园", 26, 20, "heaven_celestial", "bgm_yaochi_war", False, 90, 92, False, (2,1,1), ["S13:R01","S13:R04"], []),
        ("S13:R03", "S13", "南天门与瑶池外苑", "巡天审计署办公廊", 24, 20, "heaven_celestial", "bgm_yaochi_war", False, 91, 93, False, (1,1,1), ["S13:R01","S13:R04"], []),
        ("S13:R04", "S13", "南天门与瑶池外苑", "西玄山百年残宴台", 24, 20, "heaven_celestial", "bgm_yaochi_war", False, 92, 94, False, (1,1,0), ["S13:R02","S13:R03","S14:R01","S14:R02"], []),

        # S14 (3 rooms, chests 4/3/2=9)
        ("S14:R01", "S14", "瑶池禁殿与青鸾秘道", "青鸾秘道侧廊", 22, 16, "heaven_celestial", "bgm_yaochi_war", True, 93, 93, False, (1,1,1), ["S13:R04","S14:R03"], []),
        ("S14:R02", "S14", "瑶池禁殿与青鸾秘道", "瑶池玉座前殿", 26, 20, "heaven_celestial", "bgm_yaochi_war", False, 93, 95, False, (2,1,1), ["S13:R04","S14:R03"], []),
        ("S14:R03", "S14", "瑶池禁殿与青鸾秘道", "星辰牢笼禁殿", 24, 22, "heaven_celestial", "bgm_yaochi_war", False, 95, 96, True, (1,1,0), ["S14:R01","S14:R02","S15:R01"],
         [("NPC_M16_QUEEN", "昆仑之主·西王母", 12, 9, "npc_queen", "M16_YAOCHI_CLIMAX")]),

        # S15 (5 rooms, chests 5/3/1=9, S15:R02 reuses map_22)
        ("S15:R01", "S15", "天星岩·《天道之书》中枢", "星河古渡口", 24, 18, "tianxingyan_final", "bgm_tianxingyan_final", True, 97, 99, True, (2,1,0), ["S14:R03","S15:R02"], []),
        ("S15:R02", "S15", "天星岩·《天道之书》中枢", "星宿宫废殿", 28, 24, "legacy_map_22", "bgm_tianxingyan_final", False, 98, 100, False, (2,1,1), ["S15:R01","S15:R03"], []),
        ("S15:R03", "S15", "天星岩·《天道之书》中枢", "天星岩星海栈道", 30, 16, "tianxingyan_final", "bgm_tianxingyan_final", True, 100, 100, False, (1,1,0), ["S15:R02","S15:R04"], []),
        ("S15:R04", "S15", "天星岩·《天道之书》中枢", "无极天书核心台", 26, 24, "tianxingyan_final", "bgm_tianxingyan_final", False, 100, 115, False, (0,0,0), ["S15:R03","S15:R05"],
         [("NPC_M17_FINAL", "仙帝·《天道之书》中枢", 13, 10, "npc_emperor", "M17_FINAL_SHOWDOWN")]),
        ("S15:R05", "S15", "天星岩·《天道之书》中枢", "现世归途光廊（后日谈）", 28, 18, "tianxingyan_final", "bgm_ending_peachblossom", True, 100, 100, False, (0,0,0), ["S15:R04"], []),
    ]

    assert len(room_specs) == 76, f"Expected 76 rooms, got {len(room_specs)}"
    rooms = []
    total_chests = 0
    for (rid, sid, sname, rname, w, h, ts, bgm, safe, minlv, maxlv, anchor, (cn, cr, crift), door_targets, npcs) in room_specs:
        doors = []
        for idx, tgt in enumerate(door_targets):
            dx = 2 + (idx * 3) % max(2, w - 4)
            dy = 2 if idx % 2 == 0 else h - 3
            doors.append({
                "id": f"DOOR_{rid.replace(':','_')}_TO_{tgt.replace(':','_')}",
                "x": dx, "y": dy, "targetRoomId": tgt, "targetX": 4, "targetY": 4,
                "requireRift": False, "unlockCondition": None
            })
        chests = []
        seq = 1
        for tier, cnt in [("NORMAL", cn), ("RARE", cr), ("RIFT", crift)]:
            for _ in range(cnt):
                cid = f"CH_{rid.replace(':','_')}_{seq:02d}"
                cx = 3 + ((seq * 4) % max(2, w - 6))
                cy = 3 + ((seq * 3) % max(2, h - 6))
                loot_item = "ITEM_SMALL_HP_PILL" if tier == "NORMAL" else ("ITEM_STAR_PILL_1" if tier == "RARE" else "ITEM_TANGHULU_BOX")
                chests.append({
                    "chestId": cid, "roomId": rid, "x": cx, "y": cy, "tier": tier,
                    "gold": 120 if tier == "NORMAL" else (450 if tier == "RARE" else 650),
                    "starStone": 0 if tier == "NORMAL" else (2 if tier == "RARE" else 3),
                    "items": [{"itemId": loot_item, "qty": 1}]
                })
                seq += 1
                total_chests += 1
        npc_list = [
            {"npcId": nid, "name": nname, "x": nx, "y": ny, "spriteId": nspr, "scriptId": nsc}
            for (nid, nname, nx, ny, nspr, nsc) in npcs
        ]
        rooms.append({
            "roomId": rid, "sceneId": sid, "sceneName": sname, "roomName": rname,
            "width": w, "height": h, "tilesetSource": ts, "bgmId": bgm,
            "isSafeZone": safe, "encounterMinLv": minlv, "encounterMaxLv": maxlv,
            "encounterEnemyIds": [] if safe else ["E00", "E01"],
            "hasFastTravelAnchor": anchor,
            "doors": doors, "chests": chests, "npcs": npc_list
        })
    assert total_chests == 225, f"Expected 225 chests, got {total_chests}"
    write_json("tables/world_rooms.json", rooms)

# ---------------------------------------------------------------------------
# 10. Authoritative 18 BGM Registry & Newcomer Glossary
# ---------------------------------------------------------------------------
def build_bgm_and_glossary():
    bgm = [
        {"id": "bgm_legacy_00_crisis", "source": "Part 1 med/0.mp3", "assetPath": "legacy_ported/audio/bgm/legacy_0.mp3", "mood": "突发危机/怀旧战"},
        {"id": "bgm_legacy_01_battle", "source": "Part 1 med/1.mp3", "assetPath": "legacy_ported/audio/bgm/legacy_1.mp3", "mood": "星辰界残墟战斗"},
        {"id": "bgm_legacy_02_warm", "source": "Part 1 med/2.mp3", "assetPath": "legacy_ported/audio/bgm/legacy_2.mp3", "mood": "喜剧日常/怀旧插曲"},
        {"id": "bgm_legacy_03_remembrance", "source": "Part 1 med/3.mp3", "assetPath": "legacy_ported/audio/bgm/legacy_3.mp3", "mood": "星海梦境/抒情重逢"},
        {"id": "bgm_legacy_04_mystery", "source": "Part 1 med/4.mp3", "assetPath": "legacy_ported/audio/bgm/legacy_4.mp3", "mood": "星辰界探索/通天阁"},
        {"id": "bgm_legacy_05_peace", "source": "Part 1 med/5.mp3", "assetPath": "legacy_ported/audio/bgm/legacy_5.mp3", "mood": "和平村镇/绝情旧庭"},
        {"id": "bgm_campus_morning", "source": "Part 2 (fallback legacy_2)", "assetPath": "legacy_ported/audio/bgm/legacy_2.mp3", "mood": "江海大学早八日常"},
        {"id": "bgm_night_market", "source": "Part 2 (fallback legacy_5)", "assetPath": "legacy_ported/audio/bgm/legacy_5.mp3", "mood": "银杏路商业街与夜市"},
        {"id": "bgm_subway_rift", "source": "Part 2 (fallback legacy_4)", "assetPath": "legacy_ported/audio/bgm/legacy_4.mp3", "mood": "地铁七号线星隙里界"},
        {"id": "bgm_guixu_corp", "source": "Part 2 (fallback legacy_4)", "assetPath": "legacy_ported/audio/bgm/legacy_4.mp3", "mood": "归墟体验馆与总部"},
        {"id": "bgm_modern_battle", "source": "Part 2 (fallback legacy_1)", "assetPath": "legacy_ported/audio/bgm/legacy_1.mp3", "mood": "现世都市常规战斗"},
        {"id": "bgm_boss_xingxiu", "source": "Part 2 (fallback legacy_0)", "assetPath": "legacy_ported/audio/bgm/legacy_0.mp3", "mood": "星宿/归墟精英BOSS战"},
        {"id": "bgm_awakening_wanqing", "source": "Part 2 (fallback legacy_0)", "assetPath": "legacy_ported/audio/bgm/legacy_0.mp3", "mood": "叶婉青觉醒撕剧本"},
        {"id": "bgm_xiyu_descent", "source": "Part 2 (fallback legacy_3)", "assetPath": "legacy_ported/audio/bgm/legacy_3.mp3", "mood": "滨海暴雨胡惜雨降临"},
        {"id": "bgm_underworld_fengdu", "source": "Part 2 (fallback legacy_4)", "assetPath": "legacy_ported/audio/bgm/legacy_4.mp3", "mood": "信息化幽冥鄷都"},
        {"id": "bgm_yaochi_war", "source": "Part 2 (fallback legacy_1)", "assetPath": "legacy_ported/audio/bgm/legacy_1.mp3", "mood": "大闹瑶池决战西王母"},
        {"id": "bgm_tianxingyan_final", "source": "Part 2 (fallback legacy_0)", "assetPath": "legacy_ported/audio/bgm/legacy_0.mp3", "mood": "二十八宿同耀终章"},
        {"id": "bgm_ending_peachblossom", "source": "Part 2 (fallback legacy_3)", "assetPath": "legacy_ported/audio/bgm/legacy_3.mp3", "mood": "真结局后日谈与片尾"},
    ]
    write_json("tables/bgm_registry.json", bgm)

    glossary = [
        {"id": "GL_FANGRITU", "title": "房日兔（兔大姐）", "shortSummary": "东方苍龙七宿之一，主角在星辰界最早结契的毒舌星宿搭档，自封群主。", "category": "星宿"},
        {"id": "GL_SUOXINGSHI", "title": "索星石", "shortSummary": "感应、收服并召唤二十八星宿的古老星辰玉石，也是连通两界的信标。", "category": "世界观"},
        {"id": "GL_TIANSHU_OS", "title": "《天书OS》", "shortSummary": "归墟科技推广的玄学AI应用，暗中接入天道算法企图格式化人类自由意志。", "category": "势力"},
        {"id": "GL_STAR_RIFT", "title": "星隙里界（星瞳视野）", "shortSummary": "一键切换可见叠加在现代都市上的仙界古篆裂隙，藏有隐藏星桥与57个星隙宝箱。", "category": "玩法"},
        {"id": "GL_WUYAGUAN", "title": "无崖观与青儿", "shortSummary": "星辰界中抚养婉青长大的道观，师父与两位师兄最宠爱吃糖葫芦的小青儿。", "category": "前情"},
        {"id": "GL_XINGJUN", "title": "星君胡惜雨", "shortSummary": "前任星君与九尾狐之女，因反抗天庭把28星宿全空投到了现代世界！", "category": "角色"},
    ]
    write_json("tables/glossary.json", glossary)

# ---------------------------------------------------------------------------
# 11. Verbatim Playable Scripts (M00~M03 Full + M04~M17 & Side XingXiu & 8 Endings)
# ---------------------------------------------------------------------------
def build_scripts():
    m00_to_m03 = [
        {
            "scriptId": "S00_M00_PROLOGUE_START",
            "chapter": "M00",
            "trigger": {"type": "AUTO_ENTER", "roomId": "S00:R01", "condition": "quest.M00.stage == 1 && !flags.prologue_woke", "once": True},
            "steps": [
                {"op": "LOCK_INPUT"},
                {"op": "PLAY_BGM", "bgmId": "bgm_legacy_03_remembrance"},
                {"op": "SHOW_BANNER", "bannerTitle": "序章 · 梦醒十点", "bannerSubtitle": "满级大号返厂，但早八不放过我"},
                {"op": "SAY", "speaker": "？？？", "portrait": "hero_xiyu", "emotion": "sad", "side": "RIGHT",
                 "text": "天哥……别忘了星辰宫的约定……还有，把<em c=\"gold\">二十八星宿</em>全部找回来……"},
                {"op": "SAY", "speaker": "方天涯", "portrait": "hero_fang", "emotion": "shock", "side": "LEFT",
                 "text": "惜雨！等等——别被这破天道带走！"},
                {"op": "PLAY_SFX", "sfxId": "sfx_0"},
                {"op": "CAM_SHAKE", "intensity": 10, "durationMs": 350},
                {"op": "PLAY_BGM", "bgmId": "bgm_campus_morning"},
                {"op": "NARRATOR", "text": "咚——！一声巨响，方天涯从一米八高的上铺精准空翻落地，左手掐剑诀，右脚踩进了陆知远的酸菜面箱里。"},
                {"op": "SAY", "speaker": "方天涯", "portrait": "hero_fang", "emotion": "shock", "side": "LEFT",
                 "text": "卧槽！我的老腰！怎么又从床上摔下来了？"},
                {"op": "SAY", "speaker": "陆知远", "portrait": "hero_lu", "emotion": "deadpan", "side": "RIGHT",
                 "text": "方大侠早安。七点四十八了——温馨提示，第一节课是计算机学院四大名捕之首<em c=\"gold\">徐教授</em>的《数据结构》。"},
                {"op": "SAY", "speaker": "方天涯", "portrait": "hero_fang", "emotion": "shock", "side": "LEFT",
                 "text": "七点四十八？！徐教授点名那是必中因果律技能，连定力真言都免疫不了！穿鞋开溜！"},
                {
                    "op": "CHOICE",
                    "prompt": "【梦境同步 · 新人零门槛】那段真实得离谱的穿越梦境还在眼前晃动……",
                    "options": [
                        {"id": "opt_newcomer", "text": "管它什么前尘旧梦，先保住大三早八学分再说！（推荐新人）",
                         "effects": [{"op": "SET_FLAG", "key": "sync_newcomer", "boolValue": True}, {"op": "ADD_STAT", "key": "humanity_spark", "delta": 2}],
                         "steps": [{"op": "SAY", "speaker": "陆知远", "portrait": "hero_lu", "emotion": "happy", "side": "RIGHT", "text": "这就对了！已为你开启「星辰手账」大白话词条提示！"}]},
                        {"id": "opt_end6", "text": "梦里最后飞升的是惜雨，醒来后教室里重逢了叶婉青……（老玩家正史）",
                         "effects": [{"op": "SET_FLAG", "key": "sync_legacy_end6", "boolValue": True}, {"op": "ADD_BOND", "heroId": "xiyu", "delta": 2}, {"op": "ADD_BOND", "heroId": "wanqing", "delta": 2}],
                         "steps": [{"op": "SAY", "speaker": "方天涯", "portrait": "hero_fang", "emotion": "sad", "side": "LEFT", "text": "<thought>这一次，我绝不会再被二选一的剧本摆布。</thought>"}]}
                    ]
                },
                {"op": "SET_FLAG", "key": "prologue_woke", "boolValue": True},
                {"op": "ADVANCE_QUEST", "questId": "M00", "toStage": 2},
                {"op": "NARRATOR", "text": "【目标更新】走出男寝404，前往第三教学楼（S00:R02）赶早八并调查拐角自动售货机！"},
                {"op": "UNLOCK_INPUT"}
            ]
        },
        {
            "scriptId": "S00_M00_CLASSROOM",
            "chapter": "M00",
            "trigger": {"type": "INTERACT_ACTOR", "actorId": "NPC_PROF_XU", "once": False},
            "steps": [
                {"op": "SAY", "speaker": "徐教授", "portrait": "npc_xu", "emotion": "angry", "side": "RIGHT",
                 "text": "方天涯！别以为贴着地皮滑进来我就看不见！期中报告再写得像修仙小说就准备重修！"},
                {"op": "SAY", "speaker": "叶婉青", "portrait": "hero_wanqing", "emotion": "smug", "side": "RIGHT",
                 "text": "方同学，极限入队很帅，就是脸颊粘了一粒脱水青菜叶。对了，桌肚里那串<term id=\"GL_WUYAGUAN\">糖葫芦</term>五块钱我微信转你了。"},
                {"op": "SAY", "speaker": "方天涯", "portrait": "hero_fang", "emotion": "blush", "side": "LEFT",
                 "text": "<thought>眉眼声线跟青儿一模一样……快去走廊尽头的自动售货机买杯冰美式醒醒神吧！</thought>"}
            ]
        },
        {
            "scriptId": "S00_M00_VENDING_MACHINE",
            "chapter": "M00",
            "trigger": {"type": "INTERACT_ACTOR", "actorId": "PROP_VENDING_MACHINE", "condition": "!flags.metFangRiTu", "once": True},
            "steps": [
                {"op": "LOCK_INPUT"},
                {"op": "PLAY_SFX", "sfxId": "sfx_3"},
                {"op": "SHADER_PULSE", "effect": "STAR_RIFT_GLITCH", "durationMs": 500},
                {"op": "CAM_SHAKE", "intensity": 9, "durationMs": 350},
                {"op": "NARRATOR", "text": "售货机屏幕突然闪过甲骨文与乱码 [ERROR 28: XINGXIU_PACKET_ARRIVED]！取货口挡板被人从里面一脚踹飞！"},
                {"op": "SAY", "speaker": "房日兔", "portrait": "xx_xx00", "emotion": "angry", "side": "RIGHT",
                 "text": "呸呸呸！什么破时空通道！差点把本大姐卡在冰红茶货道里闷死！", "glossaryTags": ["GL_FANGRITU"]},
                {"op": "SAY", "speaker": "陆知远", "portrait": "hero_lu", "emotion": "shock", "side": "LEFT",
                 "text": "卧槽？！自动售货机吐出来一只自带2倍高清滤镜、还戴着复古墨镜的白毛兔子？！"},
                {"op": "SAY", "speaker": "房日兔", "portrait": "xx_xx00", "emotion": "smug", "side": "RIGHT",
                 "text": "少废话！<term id=\"GL_XINGJUN\">惜雨</term>在天上把星辰大阵掀了，二十八个兄弟姐妹全打包空投到你们江海市啦！"},
                {"op": "SAY", "speaker": "陆知远", "portrait": "hero_lu", "emotion": "happy", "side": "LEFT",
                 "text": "懂了！异世界高管女友为了反抗甲方压榨，执行了「删库跑路+异地多活容灾备份」热迁移到本地服务器！"},
                {
                    "op": "CHOICE",
                    "prompt": "面对从售货机蹦出来的兔大姐，你的第一反应是：",
                    "options": [
                        {"id": "opt_calm", "text": "兔大姐！先别管冰红茶了，惜雨在天上安全吗？！",
                         "effects": [{"op": "ADD_BOND", "heroId": "xiyu", "delta": 4}],
                         "steps": [{"op": "SAY", "speaker": "房日兔", "portrait": "xx_xx00", "emotion": "normal", "side": "RIGHT", "text": "放心，你家小狐狸精明着呢！接好<term id=\"GL_SUOXINGSHI\">索星石残片</term>，先把追过来的巡察傀儡干翻！"}]},
                        {"id": "opt_joke", "text": "兔大姐，你这趟时空快递居然还顺了两罐胡萝卜汁？",
                         "effects": [{"op": "ADD_STAT", "key": "humanity_spark", "delta": 3}],
                         "steps": [{"op": "SAY", "speaker": "房日兔", "portrait": "xx_xx00", "emotion": "angry", "side": "RIGHT", "text": "闭嘴！这是战备口粮！快举起你的天堂伞迎战！"}]}
                    ]
                },
                {"op": "GRANT_XINGXIU", "xingXiuId": "XX00"},
                {"op": "START_BATTLE", "battleId": "B00", "allowFlee": False, "canLose": False},
                {"op": "SET_FLAG", "key": "metFangRiTu", "boolValue": True},
                {"op": "TOGGLE_RIFT_LAYER", "riftEnabled": True},
                {"op": "SAY", "speaker": "房日兔", "portrait": "xx_xx00", "emotion": "happy", "side": "RIGHT",
                 "text": "漂亮！已为你解锁<term id=\"GL_STAR_RIFT\">星瞳视野</term>！快去银杏路24小时便利店（S01:R02），我感应到<em c=\"gold\">娄金狗</em>正在拆店！"},
                {"op": "ADVANCE_QUEST", "questId": "M00", "toStage": 3},
                {"op": "ADVANCE_QUEST", "questId": "M01", "toStage": 1},
                {"op": "TRIGGER_PHONE_CHAT", "chatId": "CHAT_001_GROUP_INIT", "mode": "NOTIFY_BADGE"},
                {"op": "UNLOCK_INPUT"}
            ]
        },
        {
            "scriptId": "S00_M01_GARDEN_CLUE",
            "chapter": "M01",
            "trigger": {"type": "INTERACT_ACTOR", "actorId": "NPC_WANQING_GARDEN", "once": False},
            "steps": [
                {"op": "SAY", "speaker": "叶婉青", "portrait": "hero_wanqing", "emotion": "normal", "side": "RIGHT",
                 "text": "最近装了<term id=\"GL_TIANSHU_OS\">《天书OS》</term>的同学都怪怪的……我今晚在银杏路24小时便利店值班，你们要查线索记得顺路来买关东煮。"}
            ]
        },
        {
            "scriptId": "S01_M01_CONVENIENCE_STORE",
            "chapter": "M01",
            "trigger": {"type": "INTERACT_ACTOR", "actorId": "NPC_STORE_WANQING", "condition": "!flags.m01_done", "once": True},
            "steps": [
                {"op": "LOCK_INPUT"},
                {"op": "PLAY_BGM", "bgmId": "bgm_legacy_00_crisis"},
                {"op": "CAM_SHAKE", "intensity": 10, "durationMs": 400},
                {"op": "NARRATOR", "text": "便利店玻璃门被金色剑气震碎！浑身缠绕雷金星纹的失控巨犬【娄金狗】冲着关东煮机疯狂吐剑！"},
                {"op": "SAY", "speaker": "叶婉青", "portrait": "hero_wanqing", "emotion": "angry", "side": "RIGHT",
                 "text": "……那是店长刚进的新鲜甜不辣！哪家大金毛没拴绳还自带金属吐痰技能啊？！"},
                {"op": "SAY", "speaker": "陆知远", "portrait": "hero_lu", "emotion": "shock", "side": "LEFT",
                 "text": "扫描出来了！它有3层护盾，弱点是【木】和【火】！天涯你没木火技能啊！"},
                {"op": "NARRATOR", "text": "千钧一发之际，叶婉青抄起收银台9块9包邮的竹骨折扇，身体本能踏出无崖观七星步，一扇青风震裂金剑！"},
                {"op": "SAY", "speaker": "陆知远", "portrait": "hero_lu", "emotion": "shock", "side": "LEFT",
                 "text": "卧槽！！叶同学你把义乌折扇打出了木属性暴击真伤？！求拼多多链接！"},
                {"op": "SAY", "speaker": "叶婉青", "portrait": "hero_wanqing", "emotion": "angry", "side": "RIGHT",
                 "text": "别问链接！打完这架解释不清谁赔便利店玻璃——我拿扇子拍你俩！"},
                {"op": "ADD_HERO", "heroId": "wanqing", "minLevel": 5},
                {"op": "START_BATTLE", "battleId": "B01", "allowFlee": False, "canLose": False},
                {"op": "GRANT_XINGXIU", "xingXiuId": "XX01"},
                {"op": "SET_FLAG", "key": "m01_done", "boolValue": True},
                {"op": "ADVANCE_QUEST", "questId": "M01", "toStage": 3},
                {"op": "ADVANCE_QUEST", "questId": "M02", "toStage": 1},
                {"op": "TRIGGER_PHONE_CHAT", "chatId": "CHAT_002_WANQING_JOIN", "mode": "NOTIFY_BADGE"},
                {"op": "SAY", "speaker": "叶婉青", "portrait": "hero_wanqing", "emotion": "smug", "side": "RIGHT",
                 "text": "好吧，既然这只大金毛归顺了，我就暂且入队监督你们。下一站——午夜江海地铁七号线（S02）！"},
                {"op": "UNLOCK_INPUT"}
            ]
        },
        {
            "scriptId": "S02_M02_MIDNIGHT_TRAIN",
            "chapter": "M02",
            "trigger": {"type": "INTERACT_ACTOR", "actorId": "NPC_WEIYUEYAN", "condition": "!flags.m02_xiyu_signal", "once": True},
            "steps": [
                {"op": "LOCK_INPUT"},
                {"op": "PLAY_BGM", "bgmId": "bgm_subway_rift"},
                {"op": "SAY", "speaker": "危月燕", "portrait": "xx_xx14", "emotion": "angry", "side": "RIGHT",
                 "text": "小心！归墟给井木犴套了电子项圈，现在没戴天道健康码手环的都要被他当场拘留！"},
                {"op": "SHADER_PULSE", "effect": "HOLOGRAM_1G", "durationMs": 500},
                {"op": "SAY", "speaker": "胡惜雨（1格信号投影）", "portrait": "hero_xiyu", "emotion": "happy", "side": "RIGHT",
                 "text": "何方宵小敢动我的人——惊神咒！天哥……青儿……别信《天书OS》……地铁隧道信号怎么这么差……[ERROR_504]"},
                {"op": "SAY", "speaker": "叶婉青", "portrait": "hero_wanqing", "emotion": "smug", "side": "LEFT",
                 "text": "方天涯，给你十秒钟交代清楚那位一开口就叫我‘青儿’的绝世仙女是谁！先去调度中心（S02:R04）救下井木犴！"},
                {"op": "GRANT_XINGXIU", "xingXiuId": "XX14"},
                {"op": "SET_FLAG", "key": "m02_xiyu_signal", "boolValue": True},
                {"op": "TRIGGER_PHONE_CHAT", "chatId": "CHAT_003_XIYU_1G", "mode": "NOTIFY_BADGE"},
                {"op": "UNLOCK_INPUT"}
            ]
        },
        {
            "scriptId": "S02_M02_BOSS_JINGMUAN",
            "chapter": "M02",
            "trigger": {"type": "INTERACT_ACTOR", "actorId": "NPC_JINGMUAN", "condition": "!flags.m02_done", "once": True},
            "steps": [
                {"op": "LOCK_INPUT"},
                {"op": "START_BATTLE", "battleId": "B02", "allowFlee": False, "canLose": False},
                {"op": "GRANT_XINGXIU", "xingXiuId": "XX15"},
                {
                    "op": "CHOICE",
                    "prompt": "【抉择点 1】面对为赚学费替归墟打工的同校实习生，如何处置？",
                    "options": [
                        {"id": "c1_human", "text": "砸毁《天书OS》终端，放学弟回去好好读书",
                         "effects": [{"op": "ADD_STAT", "key": "humanity_spark", "delta": 6}],
                         "steps": [{"op": "SAY", "speaker": "方天涯", "portrait": "hero_fang", "emotion": "happy", "side": "LEFT", "text": "走吧，以后别接西王母的外包单了。"}]},
                        {"id": "c1_order", "text": "强行提取归墟凭证并消除他的这段记忆",
                         "effects": [{"op": "ADD_STAT", "key": "celestial_order", "delta": 6}],
                         "steps": [{"op": "SAY", "speaker": "陆知远", "portrait": "hero_lu", "emotion": "deadpan", "side": "RIGHT", "text": "高效，但怎么感觉咱们也越来越像归墟了……"}]}
                    ]
                },
                {"op": "SET_FLAG", "key": "m02_done", "boolValue": True},
                {"op": "ADVANCE_QUEST", "questId": "M02", "toStage": 3},
                {"op": "ADVANCE_QUEST", "questId": "M03", "toStage": 1},
                {"op": "UNLOCK_INPUT"}
            ]
        },
        {
            "scriptId": "S06_M03_EXPERIENCE_HALL",
            "chapter": "M03",
            "trigger": {"type": "INTERACT_ACTOR", "actorId": "NPC_M03_HALL", "condition": "!flags.m03_done", "once": True},
            "steps": [
                {"op": "LOCK_INPUT"},
                {"op": "PLAY_BGM", "bgmId": "bgm_guixu_corp"},
                {"op": "SAY", "speaker": "凌霜华", "portrait": "npc_ling", "emotion": "smug", "side": "RIGHT",
                 "text": "《天书OS 2.0》接入上古星轨大模型——把选择交给天道，把平静留给自己。"},
                {"op": "SAY", "speaker": "苏见微", "portrait": "hero_su", "emotion": "smug", "side": "LEFT",
                 "text": "抱歉凌总，按劳动法我今天休年假。归墟的防火墙是我写的，后门也是我留的——小朋友们，准备突围！"},
                {"op": "START_BATTLE", "battleId": "B03", "allowFlee": False, "canLose": False},
                {"op": "SET_FLAG", "key": "m03_done", "boolValue": True},
                {"op": "ADVANCE_QUEST", "questId": "M03", "toStage": 3},
                {"op": "ADVANCE_QUEST", "questId": "M04", "toStage": 1},
                {"op": "SAY", "speaker": "苏见微", "portrait": "hero_su", "emotion": "normal", "side": "LEFT",
                 "text": "突围成功！去老城夜市（S03:R01）我的编辑部集合——听说路口刚掉下来个踩重剑闯红灯的古装男？"},
                {"op": "UNLOCK_INPUT"}
            ]
        },
        # Shops & Workshop interactive triggers
        {"scriptId": "SHOP_OPEN_CAMPUS", "chapter": "M01", "trigger": {"type": "INTERACT_ACTOR", "once": False},
         "steps": [{"op": "OPEN_SHOP", "shopId": "SHOP_CAMPUS"}]},
        {"scriptId": "SHOP_OPEN_NIGHTMARKET", "chapter": "M04", "trigger": {"type": "INTERACT_ACTOR", "once": False},
         "steps": [{"op": "OPEN_SHOP", "shopId": "SHOP_NIGHTMARKET"}]},
        {"scriptId": "OPEN_WORKSHOP_SCRIPT", "chapter": "M04", "trigger": {"type": "INTERACT_ACTOR", "once": False},
         "steps": [{"op": "OPEN_WORKSHOP"}]},
    ]
    write_json("scripts/act1_m00_m03.json", m00_to_m03)

    # Acts 2-6 Milestone Scripts (M04..M17) + All 12 Side XingXiu Scripts + All 8 Endings
    act2_to_act6 = [
        {"scriptId": "M04_MUYUNFENG_ARRIVE", "chapter": "M04", "trigger": {"type": "INTERACT_ACTOR", "once": True},
         "steps": [
             {"op": "SAY", "speaker": "慕云峰", "portrait": "hero_muyunfeng", "emotion": "normal", "side": "RIGHT",
              "text": "敢问此地红色火阵主事何在？在下道德宗前首徒慕云峰，特来助方兄一臂之力！"},
             {"op": "ADD_HERO", "heroId": "muyunfeng", "minLevel": 20},
             {"op": "START_BATTLE", "battleId": "B04", "allowFlee": False},
             {"op": "GRANT_XINGXIU", "xingXiuId": "XX16"},
             {"op": "CHOICE", "prompt": "【抉择点 2】胡清凝密信询问你对婉青与惜雨的承诺：",
              "options": [
                  {"id": "c2_both", "text": "两人都拼尽全力护过我，我绝不让剧本拆散她们",
                   "effects": [{"op": "ADD_BOND", "heroId": "wanqing", "delta": 6}, {"op": "ADD_BOND", "heroId": "xiyu", "delta": 6}, {"op": "ADD_STAT", "key": "dual_harmony", "delta": 5}]},
                  {"id": "c2_wq", "text": "眼前人最珍贵，我会守好婉青",
                   "effects": [{"op": "ADD_BOND", "heroId": "wanqing", "delta": 10}]},
                  {"id": "c2_xy", "text": "惜雨孤身抗天，我必接她归来",
                   "effects": [{"op": "ADD_BOND", "heroId": "xiyu", "delta": 10}]},
                  {"id": "c2_team", "text": "先和兄弟们一起解决现世危机！",
                   "effects": [{"op": "ADD_BOND", "heroId": "team", "delta": 10}]}
              ]},
             {"op": "ADVANCE_QUEST", "questId": "M04", "toStage": 3},
             {"op": "ADVANCE_QUEST", "questId": "M05", "toStage": 1}
         ]},
        {"scriptId": "M05_SERVER_TRUTH", "chapter": "M05", "trigger": {"type": "INTERACT_ACTOR", "once": True},
         "steps": [
             {"op": "SAY", "speaker": "苏见微", "portrait": "hero_su", "emotion": "sad", "side": "LEFT",
              "text": "1998年失踪的亲大伯苏星澜……竟就是前任星君。归墟这笔账，我亲自来清！"},
             {"op": "ADD_HERO", "heroId": "su", "minLevel": 26},
             {"op": "START_BATTLE", "battleId": "B05", "allowFlee": False},
             {"op": "GRANT_XINGXIU", "xingXiuId": "XX06"},
             {"op": "GRANT_XINGXIU", "xingXiuId": "XX17"},
             {"op": "ADVANCE_QUEST", "questId": "M05", "toStage": 3},
             {"op": "ADVANCE_QUEST", "questId": "M06", "toStage": 1}
         ]},
        {"scriptId": "M06_DOUMUXIE_EVENT", "chapter": "M06", "trigger": {"type": "INTERACT_ACTOR", "once": True},
         "steps": [
             {"op": "START_BATTLE", "battleId": "B06", "allowFlee": False},
             {"op": "GRANT_XINGXIU", "xingXiuId": "XX18"},
             {"op": "CHOICE", "prompt": "【抉择点 3】全城断网三小时，是否组织校园无算法篝火晚会？",
              "options": [
                  {"id": "c3_bonfire", "text": "点燃篝火，让人类找回真实的心跳与喧嚣",
                   "effects": [{"op": "ADD_STAT", "key": "humanity_spark", "delta": 8}, {"op": "ADD_BOND", "heroId": "wanqing", "delta": 6}, {"op": "ADD_BOND", "heroId": "team", "delta": 5}]},
                  {"id": "c3_cut", "text": "直切归墟主机省时推进",
                   "effects": [{"op": "ADD_STAT", "key": "celestial_order", "delta": 6}]}
              ]},
             {"op": "ADVANCE_QUEST", "questId": "M06", "toStage": 3},
             {"op": "ADVANCE_QUEST", "questId": "M07", "toStage": 1}
         ]},
        {"scriptId": "M07_WANQING_AWAKENING", "chapter": "M07", "trigger": {"type": "INTERACT_ACTOR", "once": True},
         "steps": [
             {"op": "PLAY_BGM", "bgmId": "bgm_awakening_wanqing"},
             {"op": "SAY", "speaker": "叶婉青", "portrait": "hero_wanqing", "emotion": "smug", "side": "LEFT",
              "text": "听好了狗屁天道！糖葫芦我要吃，惜雨我要一起救回来——至于你这二选一破剧本，老娘今天亲手撕了！"},
             {"op": "START_BATTLE", "battleId": "B07", "allowFlee": False},
             {"op": "GRANT_XINGXIU", "xingXiuId": "XX07"},
             {"op": "CHOICE", "prompt": "【抉择点 4】无崖残雪前，方天涯最深的执念是什么？",
              "options": [
                  {"id": "c4_both", "text": "绝不再让剧本把你和惜雨拆散",
                   "effects": [{"op": "ADD_STAT", "key": "dual_harmony", "delta": 15}, {"op": "ADD_BOND", "heroId": "wanqing", "delta": 6}, {"op": "ADD_BOND", "heroId": "xiyu", "delta": 6}]},
                  {"id": "c4_wq", "text": "再也不要让你孤身面对无崖旧梦",
                   "effects": [{"op": "ADD_BOND", "heroId": "wanqing", "delta": 14}]},
                  {"id": "c4_team", "text": "拉着兄弟们一起掀翻天庭算力！",
                   "effects": [{"op": "ADD_BOND", "heroId": "team", "delta": 15}]}
              ]},
             {"op": "ADVANCE_QUEST", "questId": "M07", "toStage": 3},
             {"op": "ADVANCE_QUEST", "questId": "M08", "toStage": 1}
         ]},
        {"scriptId": "M08_XIYU_DESCENT", "chapter": "M08", "trigger": {"type": "INTERACT_ACTOR", "once": True},
         "steps": [
             {"op": "PLAY_BGM", "bgmId": "bgm_xiyu_descent"},
             {"op": "SAY", "speaker": "胡惜雨", "portrait": "hero_xiyu", "emotion": "smug", "side": "RIGHT",
              "text": "辞职信我已留在星宿宫案头。这星君，我不干了！青儿、天哥——并肩破阵吧！"},
             {"op": "ADD_HERO", "heroId": "xiyu", "minLevel": 45},
             {"op": "START_BATTLE", "battleId": "B08", "allowFlee": False},
             {"op": "GRANT_XINGXIU", "xingXiuId": "XX19"},
             {"op": "GRANT_XINGXIU", "xingXiuId": "XX20"},
             {"op": "CHOICE", "prompt": "【抉择点 5】双姝重逢，叶婉青笑问你以后归谁管？",
              "options": [
                  {"id": "c5_both", "text": "归你们俩共管，谁也别想再拆散我们！",
                   "effects": [{"op": "ADD_STAT", "key": "dual_harmony", "delta": 25}, {"op": "ADD_BOND", "heroId": "wanqing", "delta": 6}, {"op": "ADD_BOND", "heroId": "xiyu", "delta": 6}]},
                  {"id": "c5_wq", "text": "先听青儿的！",
                   "effects": [{"op": "ADD_BOND", "heroId": "wanqing", "delta": 14}]},
                  {"id": "c5_xy", "text": "绝不负惜雨！",
                   "effects": [{"op": "ADD_BOND", "heroId": "xiyu", "delta": 14}]},
                  {"id": "c5_team", "text": "先归陆知远排班干活搞事业！",
                   "effects": [{"op": "ADD_BOND", "heroId": "team", "delta": 15}]}
              ]},
             {"op": "TRIGGER_PHONE_CHAT", "chatId": "CHAT_024_CRAZY_THURSDAY", "mode": "NOTIFY_BADGE"},
             {"op": "ADVANCE_QUEST", "questId": "M08", "toStage": 3},
             {"op": "ADVANCE_QUEST", "questId": "M09", "toStage": 1}
         ]},
        {"scriptId": "M09_STAR_REALM_ALLIANCE", "chapter": "M09", "trigger": {"type": "INTERACT_ACTOR", "once": True},
         "steps": [
             {"op": "START_BATTLE", "battleId": "B09", "allowFlee": False},
             {"op": "GRANT_XINGXIU", "xingXiuId": "XX10"},
             {"op": "CHOICE", "prompt": "【抉择点 6】胡清凝试探：现世与星辰界如何抉择？",
              "options": [
                  {"id": "c6_both", "text": "全都要，两界本就互为因果！",
                   "effects": [{"op": "ADD_STAT", "key": "humanity_spark", "delta": 10}, {"op": "ADD_STAT", "key": "dual_harmony", "delta": 15}]},
                  {"id": "c6_real", "text": "优先守护现世普通人",
                   "effects": [{"op": "ADD_BOND", "heroId": "wanqing", "delta": 8}]},
                  {"id": "c6_star", "text": "绝不负惜雨与星辰界",
                   "effects": [{"op": "ADD_BOND", "heroId": "xiyu", "delta": 10}]}
              ]},
             {"op": "ADVANCE_QUEST", "questId": "M09", "toStage": 3},
             {"op": "ADVANCE_QUEST", "questId": "M10", "toStage": 1}
         ]},
        {"scriptId": "M10_DATACENTER_CLIMAX", "chapter": "M10", "trigger": {"type": "INTERACT_ACTOR", "once": True},
         "steps": [
             {"op": "START_BATTLE", "battleId": "B10", "allowFlee": False},
             {"op": "GRANT_XINGXIU", "xingXiuId": "XX21"},
             {"op": "GRANT_XINGXIU", "xingXiuId": "XX22"},
             {"op": "ADD_BOND", "heroId": "team", "delta": 15},
             {"op": "ADVANCE_QUEST", "questId": "M10", "toStage": 3},
             {"op": "ADVANCE_QUEST", "questId": "M11", "toStage": 1}
         ]},
        {"scriptId": "M11_GUIXU_HQ_CLIMAX", "chapter": "M11", "trigger": {"type": "INTERACT_ACTOR", "once": True},
         "steps": [
             {"op": "START_BATTLE", "battleId": "B11", "allowFlee": False},
             {"op": "CHOICE", "prompt": "【抉择点 7】击败青鸾神使凌霜华，是否留她一命共同反抗西王母？",
              "options": [
                  {"id": "c7_spare", "text": "相信她的苦衷，约定推翻西王母还青鸾自由",
                   "effects": [{"op": "SET_FLAG", "key": "lingshuanghua_alive", "boolValue": True}, {"op": "ADD_STAT", "key": "humanity_spark", "delta": 10}]},
                  {"id": "c7_seal", "text": "绝不轻信敌方高管，当场封印她的仙力",
                   "effects": [{"op": "SET_FLAG", "key": "lingshuanghua_alive", "boolValue": False}, {"op": "ADD_STAT", "key": "celestial_order", "delta": 8}]}
              ]},
             {"op": "ADVANCE_QUEST", "questId": "M11", "toStage": 3},
             {"op": "ADVANCE_QUEST", "questId": "M12", "toStage": 1}
         ]},
        {"scriptId": "M12_MIRROR_DEBATE", "chapter": "M12", "trigger": {"type": "INTERACT_ACTOR", "once": True},
         "steps": [
             {"op": "START_BATTLE", "battleId": "B12", "allowFlee": False},
             {"op": "GRANT_XINGXIU", "xingXiuId": "XX25"},
             {"op": "CHOICE", "prompt": "【抉择点 8】仙帝抛出《天书OS》现世安稳豁免协议：",
              "options": [
                  {"id": "c8_reject", "text": "撕毁协议！人类宁要带Bug的自由也不要完美囚笼！",
                   "effects": [{"op": "SET_FLAG", "key": "accepted_tianshu_m12", "boolValue": False}]},
                  {"id": "c8_accept", "text": "签下安稳协议（触发早退坏结局 1）",
                   "effects": [{"op": "SET_FLAG", "key": "accepted_tianshu_m12", "boolValue": True}, {"op": "ROLL_CREDITS", "endingId": "E1_OPTIMAL_CAGE"}]}
              ]},
             {"op": "IF", "condition": "!flags.accepted_tianshu_m12",
              "thenSteps": [
                  {"op": "CHOICE", "prompt": "【抉择点 9】面对三界灵枯危机，你的最终道统誓言是：",
                   "options": [
                       {"id": "c9_covenant", "text": "重写《天道之书》，建立现世与仙界平等共生的开源新约",
                        "effects": [{"op": "SET_FLAG", "key": "balance_covenant", "boolValue": True}, {"op": "ADD_STAT", "key": "humanity_spark", "delta": 10}]},
                       {"id": "c9_smash", "text": "彻底粉碎《天道之书》，还三界完全自由",
                        "effects": [{"op": "SET_FLAG", "key": "balance_covenant", "boolValue": False}, {"op": "ADD_STAT", "key": "humanity_spark", "delta": 15}]},
                       {"id": "c9_order", "text": "接过星君至高权柄，由我坐镇星宫维系秩序",
                        "effects": [{"op": "SET_FLAG", "key": "balance_covenant", "boolValue": False}, {"op": "ADD_STAT", "key": "celestial_order", "delta": 15}]}
                   ]},
                  {"op": "ADVANCE_QUEST", "questId": "M12", "toStage": 3},
                  {"op": "ADVANCE_QUEST", "questId": "M13", "toStage": 1}
              ]}
         ]},
        {"scriptId": "M13_FENGDU_FERRY", "chapter": "M13", "trigger": {"type": "INTERACT_ACTOR", "once": True},
         "steps": [
             {"op": "PLAY_BGM", "bgmId": "bgm_underworld_fengdu"},
             {"op": "START_BATTLE", "battleId": "B13", "allowFlee": False},
             {"op": "GRANT_XINGXIU", "xingXiuId": "XX26"},
             {"op": "ADVANCE_QUEST", "questId": "M13", "toStage": 3},
             {"op": "ADVANCE_QUEST", "questId": "M14", "toStage": 1}
         ]},
        {"scriptId": "M14_PEACH_BLOSSOM_VOW", "chapter": "M14", "trigger": {"type": "INTERACT_ACTOR", "once": True},
         "steps": [
             {"op": "START_BATTLE", "battleId": "B14", "allowFlee": False},
             {"op": "SAY", "speaker": "苏星澜", "portrait": "npc_suxinglan", "emotion": "happy", "side": "RIGHT",
              "text": "人人都说长生好，谁知神仙多寂寥。这套《天道零号协议》就交给你们了！"},
             {"op": "CHOICE", "prompt": "【抉择点 10】阎罗王递来轮回红章，你是否尊重自然轮回送轩明子仇月岚善终转世？",
              "options": [
                  {"id": "c10_reincarnate", "text": "尊重生死轮回，只斩不公枷锁！",
                   "effects": [{"op": "SET_FLAG", "key": "fengdu_reincarnated", "boolValue": True}, {"op": "ADD_STAT", "key": "humanity_spark", "delta": 8}]},
                  {"id": "c10_force", "text": "试图逆天强留故人魂魄",
                   "effects": [{"op": "SET_FLAG", "key": "fengdu_reincarnated", "boolValue": False}, {"op": "ADD_STAT", "key": "celestial_order", "delta": 8}]}
              ]},
             {"op": "ADVANCE_QUEST", "questId": "M14", "toStage": 3},
             {"op": "ADVANCE_QUEST", "questId": "M15", "toStage": 1}
         ]},
        {"scriptId": "M15_TONGTIAN_CLIMAX", "chapter": "M15", "trigger": {"type": "INTERACT_ACTOR", "once": True},
         "steps": [
             {"op": "START_BATTLE", "battleId": "B15", "allowFlee": False},
             {"op": "START_BATTLE", "battleId": "B16", "allowFlee": False},
             {"op": "ADVANCE_QUEST", "questId": "M15", "toStage": 3},
             {"op": "ADVANCE_QUEST", "questId": "M16", "toStage": 1}
         ]},
        {"scriptId": "M16_YAOCHI_CLIMAX", "chapter": "M16", "trigger": {"type": "INTERACT_ACTOR", "once": True},
         "steps": [
             {"op": "PLAY_BGM", "bgmId": "bgm_yaochi_war"},
             {"op": "START_BATTLE", "battleId": "B17", "allowFlee": False},
             {"op": "CHOICE", "prompt": "【抉择点 11】踏入天星岩前的终极誓约：",
              "options": [
                  {"id": "c11_dual", "text": "与叶婉青、胡惜雨立下双姝共约，永不分离！",
                   "effects": [{"op": "ADD_STAT", "key": "dual_harmony", "delta": 25}, {"op": "ADD_BOND", "heroId": "wanqing", "delta": 8}, {"op": "ADD_BOND", "heroId": "xiyu", "delta": 8}]},
                  {"id": "c11_wq", "text": "专一誓约：叶婉青",
                   "effects": [{"op": "ADD_BOND", "heroId": "wanqing", "delta": 18}]},
                  {"id": "c11_xy", "text": "专一誓约：胡惜雨",
                   "effects": [{"op": "ADD_BOND", "heroId": "xiyu", "delta": 18}]},
                  {"id": "c11_startup", "text": "恋爱哪有搞事业香！战后全员合伙创业上市！",
                   "effects": [{"op": "SET_FLAG", "key": "startup_pact", "boolValue": True}, {"op": "ADD_BOND", "heroId": "team", "delta": 20}]}
              ]},
             {"op": "CHOICE", "prompt": "【抉择点 12】是否启用苏星澜留下的「人道零号密钥」直面最终热寂真凶？",
              "options": [
                  {"id": "c12_use_key", "text": "激活人道零号密钥！（需28宿全齐迎战隐藏真BOSS B20）",
                   "effects": [{"op": "SET_FLAG", "key": "activated_zero_key", "boolValue": True}]},
                  {"id": "c12_no_key", "text": "不激活密钥，直接正面粉碎《天道之书》",
                   "effects": [{"op": "SET_FLAG", "key": "activated_zero_key", "boolValue": False}]}
              ]},
             {"op": "ADVANCE_QUEST", "questId": "M16", "toStage": 3},
             {"op": "ADVANCE_QUEST", "questId": "M17", "toStage": 1}
         ]},
        {"scriptId": "M17_FINAL_SHOWDOWN", "chapter": "M17", "trigger": {"type": "INTERACT_ACTOR", "once": True},
         "steps": [
             {"op": "PLAY_BGM", "bgmId": "bgm_tianxingyan_final"},
             {"op": "SHOW_BANNER", "bannerTitle": "终章 · 星落凡尘", "bannerSubtitle": "二十八星宿同耀星空！"},
             {"op": "START_BATTLE", "battleId": "B18", "allowFlee": False},
             {"op": "START_BATTLE", "battleId": "B19", "allowFlee": False},
             {"op": "IF", "condition": "xingxiu.count == 28 && flags.activated_zero_key",
              "thenSteps": [
                  {"op": "SAY", "speaker": "仙帝", "portrait": "npc_emperor", "emotion": "shock", "side": "RIGHT",
                   "text": "原来朕守了十万年，竟一直在替死寂守门……方天涯，接住日月，去写你们的新天书吧！"},
                  {"op": "START_BATTLE", "battleId": "B20", "allowFlee": False},
                  {"op": "SET_FLAG", "key": "beat_B20", "boolValue": True}
              ]},
             {"op": "ADVANCE_QUEST", "questId": "M17", "toStage": 3},
             {"op": "PLAY_BGM", "bgmId": "bgm_ending_peachblossom"},
             {"op": "ROLL_CREDITS"}
         ]},
    ]
    # Add all 12 Side XingXiu acquisition scripts so every XingXiu has explicit GRANT_XINGXIU script
    side_xx_scripts = [
        ("SQ01_JISHUIBAO", "SQ01", "B21", "XX03", "箕水豹"),
        ("SQ02_WEIHUOHU", "SQ02", "B22", "XX04", "尾火虎"),
        ("SQ03_BIYUEWU", "SQ03", "B23", "XX02", "毕月乌"),
        ("SQ04_DITUHE", "SQ04", "B24", "XX05", "氐土貉"),
        ("SQ05_ZUIHUOHOU", "SQ05", "B25", "XX09", "觜火猴"),
        ("SQ06_KUIMULANG", "SQ06", "B26", "XX11", "奎木狼"),
        ("SQ07_WEITUZHI", "SQ07", "B27", "XX12", "胃土雉"),
        ("SQ08_XINYUEHU", "SQ08", "B28", "XX08", "心月狐"),
        ("SQ09_JIAOMUJIAO", "SQ09", "B29", "XX13", "角木蛟"),
        ("SQ10_LIUTUZHANG", "SQ10", "B30", "XX23", "柳土獐"),
        ("SQ11_NIUJINNIU", "SQ11", "B31", "XX24", "牛金牛"),
        ("SQ12_ZHENSHUIYIN", "SQ12", "B32", "XX27", "轸水蚓"),
    ]
    for sc_id, qid, bid, xid, xname in side_xx_scripts:
        act2_to_act6.append({
            "scriptId": sc_id, "chapter": qid, "trigger": {"type": "INTERACT_ACTOR", "once": True},
            "steps": [
                {"op": "SAY", "speaker": xname, "portrait": f"xx_{xid.lower()}", "emotion": "smug", "side": "RIGHT",
                 "text": f"哼，想收服本座{xname}？先接我一招试试身手！"},
                {"op": "START_BATTLE", "battleId": bid, "allowFlee": False},
                {"op": "GRANT_XINGXIU", "xingXiuId": xid},
                {"op": "ADVANCE_QUEST", "questId": qid, "toStage": 3},
                {"op": "SAY", "speaker": xname, "portrait": f"xx_{xid.lower()}", "emotion": "happy", "side": "RIGHT",
                 "text": f"服了服了！{xname}正式入伙，记得在星宿互助群拉我！"}
            ]
        })
    write_json("scripts/act2_to_act6_and_side.json", act2_to_act6)

# ---------------------------------------------------------------------------
# 12. Interactive Phone Chats ("星宿互助群")
# ---------------------------------------------------------------------------
def build_phone_chats():
    chats = [
        {
            "chatId": "CHAT_001_GROUP_INIT",
            "title": "星宿互助群（严禁泄密版）",
            "channel": "XINGXIU_GROUP",
            "unlockCondition": "flags.metFangRiTu",
            "messages": [
                {"type": "SYSTEM", "text": "野生架构师·阿远 创建了群聊「星宿互助群（严禁泄密版）」"},
                {"type": "MSG", "sender": "fangritu", "senderName": "兔大姐(全群唯一VIP)", "text": "哇塞，现代传音玉简居然还能发动态贴图！"},
                {"type": "STICKER", "sender": "fangritu", "senderName": "兔大姐(全群唯一VIP)", "stickerId": "stk_rabbit_sunglasses", "text": "[表情包：兔子得意墨镜.gif]"},
                {"type": "MSG", "sender": "lu", "senderName": "野生架构师·阿远", "text": "刚把售货机波形做了傅里叶变换——这串星轨校验码，跟你硬盘里2012年老单机《星辰劫》的文件头一模一样！"},
                {"type": "MSG", "sender": "fangritu", "senderName": "兔大姐(全群唯一VIP)", "text": "二十八宿全掉进江海市了，估计氐土貉落地三小时就已经支起盲盒摊喊V我50了！"},
                {
                    "type": "PLAYER_REPLY",
                    "options": [
                        {"id": "r1_eat", "text": "先找个地方吃饭，我兜里只剩38块钱，拯救世界不能饿肚子。",
                         "bondDelta": {"lu": 3, "team": 2}, "statDelta": {"humanity_spark": 2},
                         "replyChain": [
                             {"type": "MSG", "sender": "lu", "senderName": "野生架构师·阿远", "text": "行，我请你吃食堂鸡腿饭，回头用星宿报销！"}
                         ]},
                        {"id": "r1_xiyu", "text": "兔大姐，能联系上惜雨吗？她现在在天上安全吗？",
                         "bondDelta": {"xiyu": 3}, "statDelta": {"dual_harmony": 2},
                         "replyChain": [
                             {"type": "MSG", "sender": "fangritu", "senderName": "兔大姐(全群唯一VIP)", "text": "放心！她正在想办法蹭跨界信号，估计很快就会冒泡！"}
                         ]}
                    ]
                }
            ]
        },
        {
            "chatId": "CHAT_002_WANQING_JOIN",
            "title": "关于9块9包邮折扇的物理研究",
            "channel": "XINGXIU_GROUP",
            "unlockCondition": "flags.m01_done",
            "messages": [
                {"type": "SYSTEM", "text": "青儿(糖葫芦原教旨主义) 加入了群聊"},
                {"type": "MSG", "sender": "lu", "senderName": "野生架构师·阿远", "text": "@青儿 姐，义乌折扇打出暴击真伤的拼多多链接发一下呗？"},
                {"type": "MSG", "sender": "wanqing", "senderName": "青儿(糖葫芦原教旨主义)", "text": "不发。先解释清楚便利店玻璃门赔款谁出？"},
                {"type": "MSG", "sender": "loujingou", "senderName": "大金毛·娄金狗", "text": "汪！玻璃自己碎的，与本座无关！"},
                {
                    "type": "PLAYER_REPLY",
                    "options": [
                        {"id": "r2_pay", "text": "算我头上！回头请你吃十串糖葫芦加三分糖芋泥波波！",
                         "bondDelta": {"wanqing": 4}, "statDelta": {"dual_harmony": 2},
                         "replyChain": [
                             {"type": "MSG", "sender": "wanqing", "senderName": "青儿(糖葫芦原教旨主义)", "text": "哼，算你识相。记得少冰！"}
                         ]},
                        {"id": "r2_dog", "text": "让娄金狗去便利店门口当招财犬打工抵债！",
                         "bondDelta": {"wanqing": 2, "team": 2},
                         "replyChain": [
                             {"type": "MSG", "sender": "loujingou", "senderName": "大金毛·娄金狗", "text": "本座可是西方白虎星宿！……除非管饱烤肠。"}
                         ]}
                    ]
                }
            ]
        },
        {
            "chatId": "CHAT_003_XIYU_1G",
            "title": "星君跨界漫游（信号1G）",
            "channel": "XINGXIU_GROUP",
            "unlockCondition": "flags.m02_xiyu_signal",
            "messages": [
                {"type": "SYSTEM", "text": "星君已离线(信号1G) 通过跨界残阵加入了群聊"},
                {"type": "MSG", "sender": "xiyu", "senderName": "星君已离线(信号1G)", "text": "天哥，青儿，我已借星宫残阵连上这方现世传音网。"},
                {"type": "MSG", "sender": "xiyu", "senderName": "星君已离线(信号1G)", "text": "归墟科技乃西王母棋子，切记收齐二十八星宿……滋滋……"},
                {"type": "MSG", "sender": "wanqing", "senderName": "青儿(糖葫芦原教旨主义)", "text": "收到，星君姐姐。等你下来我请你喝现世奶茶，先专心拆归墟！"},
                {
                    "type": "PLAYER_REPLY",
                    "options": [
                        {"id": "r3_promise", "text": "惜雨保重！我们一定把星门重新打开接你下来！",
                         "bondDelta": {"xiyu": 4, "wanqing": 2}, "statDelta": {"dual_harmony": 4},
                         "replyChain": [
                             {"type": "MSG", "sender": "xiyu", "senderName": "星君已离线(信号1G)", "text": "嗯。静候佳音。（信号已断开）"}
                         ]}
                    ]
                }
            ]
        },
        {
            "chatId": "CHAT_024_CRAZY_THURSDAY",
            "title": "#疯狂星期四# 献祭仪式之谜",
            "channel": "XINGXIU_GROUP",
            "unlockCondition": "quest.M08.stage >= 3",
            "messages": [
                {"type": "SYSTEM", "text": "星君已离线(信号1G) 已改名为 胡惜雨(现世5G满格)"},
                {"type": "MSG", "sender": "xiyu", "senderName": "胡惜雨(现世5G满格)", "text": "另有一事请教。方才路过红白招牌酒肆见写着「#疯狂星期四#，V我50」，此乃何种定期献祭仪式？"},
                {"type": "MSG", "sender": "lu", "senderName": "野生架构师·阿远", "text": "惜雨姐千万别转钱！那是咱群里某个奸商星宿最爱拿来骗饭吃的远古咒语！"},
                {"type": "VOICE_TO_TEXT", "sender": "muyunfeng", "senderName": "剑修慕某(语音转文字)", "durationSec": 6,
                 "text": "各喂盗友，王古娘叫我买酱油，请问老抽和生抽哪个更适合滋养剑灵？廷急的。"},
                {"type": "MSG", "sender": "su", "senderName": "见微(拒绝加班版)", "text": "……慕大侠别用语音转文字了！把‘各位道友’写成‘各喂盗友’很容易触发反诈预警！还有别往重剑上泼酱油！"},
                {
                    "type": "PLAYER_REPLY",
                    "options": [
                        {"id": "r24_kfc", "text": "别听氐土貉忽悠！今晚我请全员吃原味鸡！",
                         "bondDelta": {"xiyu": 3, "wanqing": 3}, "statDelta": {"dual_harmony": 4},
                         "replyChain": [
                             {"type": "MSG", "sender": "wanqing", "senderName": "青儿(糖葫芦原教旨主义)", "text": "好耶！快下楼拎奶茶，不然惜雨真要把扫地机器人劈成两半了！"}
                         ]},
                        {"id": "r24_soy", "text": "慕兄先把老抽放下，那玩意儿倒剑上要生锈的！",
                         "bondDelta": {"muyunfeng": 4, "team": 3},
                         "replyChain": [
                             {"type": "MSG", "sender": "muyunfeng", "senderName": "剑修慕某(语音转文字)", "text": "多些方兄提醒，险些误伤太素剑灵！"}
                         ]}
                    ]
                }
            ]
        }
    ]
    write_json("chats/phone_chats.json", chats)

def main():
    build_status_effects()
    build_skills()
    build_heroes()
    build_xingxiu()
    build_equipment()
    build_consumables_and_workshop()
    build_enemies_and_bosses()
    build_quests()
    build_world_rooms()
    build_bgm_and_glossary()
    build_scripts()
    build_phone_chats()
    print("Generated all XCJ2 game_data JSON files successfully!")

if __name__ == "__main__":
    main()
