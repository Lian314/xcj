package com.xcj2.data

import com.xcj2.model.*
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Pure out-of-battle recovery service supporting:
 * 1. Consumable HP/MP restoration & revival (single-ally & full-party items)
 * 2. Out-of-battle healing skills cast by unlocked living party members
 */
object FieldRecoveryService {

    fun isFieldRecoveryItem(item: ConsumableDefinition): Boolean =
        item.hpFlat > 0 || item.hpPct > 0 || item.mpFlat > 0 || item.mpPct > 0 || item.revive

    fun isFieldHealSkill(skill: SkillDefinition): Boolean {
        val friendlyScope = skill.targetScope in setOf(
            TargetScope.SINGLE_ALLY,
            TargetScope.ALL_ALLIES,
            TargetScope.SELF,
            TargetScope.DEAD_ALLY,
            TargetScope.ALL_ALLIES_INCLUDING_DEAD
        )
        if (!friendlyScope) return false
        return skill.category == SkillCategory.HEAL ||
            skill.healFormulaType != HealFormulaType.NONE ||
            skill.mpRestoreRatio > 0.0 ||
            skill.reviveTarget
    }

    /**
     * Uses an HP/MP/revive consumable outside battle on [targetHeroId] (or all unlocked party members if `item.allAllies`).
     */
    fun useRecoveryItem(
        state: WorldState,
        targetHeroId: String,
        itemId: String,
        db: GameDatabase
    ): WorkshopResult {
        val item = db.consumables[itemId] ?: return WorkshopResult.Failure("道具不存在")
        if (!isFieldRecoveryItem(item)) return WorkshopResult.Failure("${item.name} 无法在战外恢复使用")
        if (InventoryManager.count(state.inventory, itemId) <= 0) {
            return WorkshopResult.Failure("背包中 ${item.name} 数量不足")
        }

        val aura = XingXiuService.evaluateFourSymbolAura(state, db)
        val targets = if (item.allAllies) {
            state.heroes.values.filter { it.unlocked }
        } else {
            val h = state.heroes[targetHeroId] ?: return WorkshopResult.Failure("目标角色不存在")
            if (!h.unlocked) return WorkshopResult.Failure("该角色尚未入队")
            listOf(h)
        }

        val updatedHeroes = state.heroes.toMutableMap()
        var anyRecovered = false
        val summaries = mutableListOf<String>()

        for (h in targets) {
            val def = db.heroes[h.heroId] ?: continue
            val stats = StatsRecomputer.recompute(def, h, db, aura)
            val isDead = h.currentHp <= 0

            if (isDead && !item.revive) {
                if (!item.allAllies) {
                    return WorkshopResult.Failure("${def.name} 已力竭，请先使用复活丹药（如回魂丹/还阳丹）！")
                }
                continue
            }
            if (!isDead && item.revive && item.hpFlat == 0 && item.mpFlat == 0 && item.mpPct == 0 && !item.allAllies) {
                // Single-target revive item can only revive a fallen hero
                return WorkshopResult.Failure("${def.name} 尚未力竭，无需使用 ${item.name}")
            }

            val hpGain = item.hpFlat + (stats.maxHp * item.hpPct / 100)
            val mpGain = item.mpFlat + (stats.maxMp * item.mpPct / 100)

            val newHp = when {
                isDead && item.revive -> min(stats.maxHp, max(1, hpGain))
                hpGain > 0 -> min(stats.maxHp, h.currentHp + hpGain)
                else -> h.currentHp
            }
            val newMp = if (mpGain > 0) min(stats.maxMp, h.currentMp + mpGain) else h.currentMp

            if (newHp != h.currentHp || newMp != h.currentMp) {
                anyRecovered = true
                updatedHeroes[h.heroId] = h.copy(currentHp = newHp, currentMp = newMp)
                val hpDiff = newHp - h.currentHp
                val mpDiff = newMp - h.currentMp
                val parts = buildList {
                    if (isDead && item.revive) add("复活")
                    if (hpDiff > 0) add("HP+$hpDiff")
                    if (mpDiff > 0) add("MP+$mpDiff")
                }
                summaries += "${def.name}(${parts.joinToString("/")})"
            }
        }

        if (!anyRecovered) {
            return WorkshopResult.Failure("目标气血与真元已满，无需使用 ${item.name}")
        }

        val (ok, nextInv) = InventoryManager.consumeOnce(state.inventory, itemId, 1)
        if (!ok) return WorkshopResult.Failure("背包中 ${item.name} 数量不足")

        return WorkshopResult.Success(
            newState = state.copy(inventory = nextInv, heroes = updatedHeroes),
            message = "使用了 ${item.name}：${summaries.joinToString("、")}"
        )
    }

    /**
     * Casts a learned out-of-battle healing skill from [casterHeroId] onto [targetHeroId] (or whole unlocked party).
     */
    fun castFieldHealSkill(
        state: WorldState,
        casterHeroId: String,
        targetHeroId: String,
        skillId: String,
        db: GameDatabase
    ): WorkshopResult {
        val caster = state.heroes[casterHeroId] ?: return WorkshopResult.Failure("施法角色不存在")
        val casterDef = db.heroes[casterHeroId] ?: return WorkshopResult.Failure("施法角色定义缺失")
        if (!caster.unlocked) return WorkshopResult.Failure("该角色尚未入队")
        if (caster.currentHp <= 0) return WorkshopResult.Failure("${casterDef.name} 已力竭，无法施法")

        val skill = db.skills[skillId] ?: return WorkshopResult.Failure("技能不存在")
        if (!isFieldHealSkill(skill)) return WorkshopResult.Failure("${skill.name} 不是战外治疗技能")

        val learned = HeroGrowthCalculator.unlockedSkills(casterDef, caster.level)
        if (skillId !in learned) {
            return WorkshopResult.Failure("${casterDef.name} 尚未习得 ${skill.name}")
        }

        val aura = XingXiuService.evaluateFourSymbolAura(state, db)
        val casterStats = StatsRecomputer.recompute(casterDef, caster, db, aura)
        val effectiveMpCost = max(1, (skill.mpCost * (1.0 - casterStats.mpCostReduceRatio)).roundToInt())
        if (caster.currentMp < effectiveMpCost) {
            return WorkshopResult.Failure("${casterDef.name} 真元不足（需要 $effectiveMpCost MP，当前 ${caster.currentMp}）")
        }

        val targets = when (skill.targetScope) {
            TargetScope.ALL_ALLIES, TargetScope.ALL_ALLIES_INCLUDING_DEAD ->
                state.heroes.values.filter { it.unlocked }
            TargetScope.SELF -> listOf(caster)
            else -> {
                val t = state.heroes[targetHeroId] ?: return WorkshopResult.Failure("目标角色不存在")
                if (!t.unlocked) return WorkshopResult.Failure("目标角色尚未入队")
                listOf(t)
            }
        }

        val updatedHeroes = state.heroes.toMutableMap()
        // Deduct caster MP first into working map (so self-target or party MP restore handles caster cleanly)
        val casterAfterCost = caster.copy(currentMp = caster.currentMp - effectiveMpCost)
        updatedHeroes[casterHeroId] = casterAfterCost

        var anyRecovered = false
        val summaries = mutableListOf<String>()

        for (rawTarget in targets) {
            val t = updatedHeroes[rawTarget.heroId] ?: continue
            val tDef = db.heroes[t.heroId] ?: continue
            val tStats = StatsRecomputer.recompute(tDef, t, db, aura)
            val isDead = t.currentHp <= 0

            if (isDead && !skill.reviveTarget) {
                if (skill.targetScope == TargetScope.SINGLE_ALLY) {
                    return WorkshopResult.Failure("${tDef.name} 已力竭，常规治疗术无法复活")
                }
                continue
            }

            val rawHpHeal = when (skill.healFormulaType) {
                HealFormulaType.MATK_SCALED -> {
                    val base = (casterStats.mAtk * skill.coefPct / 100.0) * (1.0 + casterStats.healBonusPct / 100.0)
                    max(30, base.roundToInt())
                }
                HealFormulaType.MAX_HP_PERCENT -> {
                    val base = tStats.maxHp * skill.healRatio * (1.0 + casterStats.healBonusPct / 100.0)
                    max(1, base.roundToInt())
                }
                HealFormulaType.NONE -> 0
            }
            val rawMpRestore = if (skill.mpRestoreRatio > 0.0) {
                max(1, (tStats.maxMp * skill.mpRestoreRatio).roundToInt())
            } else 0

            val newHp = when {
                isDead && skill.reviveTarget -> min(tStats.maxHp, max(1, rawHpHeal))
                rawHpHeal > 0 -> min(tStats.maxHp, t.currentHp + rawHpHeal)
                else -> t.currentHp
            }
            val newMp = if (rawMpRestore > 0) min(tStats.maxMp, t.currentMp + rawMpRestore) else t.currentMp

            // Check against pre-cast state for caster MP restore or HP heal
            val hpDiff = newHp - t.currentHp
            val mpDiff = newMp - t.currentMp
            if (hpDiff > 0 || (mpDiff > 0 && t.heroId != casterHeroId) || (mpDiff > 0 && caster.currentMp < casterStats.maxMp)) {
                anyRecovered = true
                updatedHeroes[t.heroId] = t.copy(currentHp = newHp, currentMp = newMp)
                val parts = buildList {
                    if (hpDiff > 0) add("HP+$hpDiff")
                    if (mpDiff > 0) add("MP+$mpDiff")
                }
                if (parts.isNotEmpty()) summaries += "${tDef.name}(${parts.joinToString("/")})"
            }
        }

        if (!anyRecovered) {
            return WorkshopResult.Failure("目标状态已满，无需施放 ${skill.name}")
        }

        return WorkshopResult.Success(
            newState = state.copy(heroes = updatedHeroes),
            message = "${casterDef.name} 施放【${skill.name}】(耗${effectiveMpCost}MP)：${summaries.joinToString("、")}"
        )
    }
}
