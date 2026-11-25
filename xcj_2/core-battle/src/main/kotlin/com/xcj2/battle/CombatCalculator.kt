package com.xcj2.battle

import com.xcj2.data.GameDatabase
import com.xcj2.data.StatsRecomputer
import com.xcj2.model.*
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

/**
 * Pure deterministic combat math matching docs/tech/02 formulas & guardrails.
 */
object CombatCalculator {
    const val MAX_DEF_IGNORE = 0.70
    const val MAX_DAMAGE_REDUCE = 0.75
    const val MAX_CRIT_MULT = 2.8
    const val MAX_SHIELD_RATIO = 0.60
    const val MAX_BUFF_SLOTS = 8
    const val MAX_DEBUFF_SLOTS = 8

    fun effectiveSpeed(c: BattleCombatant): Int {
        var spdBuffPct = 0
        for (b in c.positiveBuffs) {
            if (b.statusId == "BF39") spdBuffPct += 10
            if (b.statusId == "BF40") spdBuffPct += 20
            if (b.statusId == "BF41") spdBuffPct += 35
            if (b.statusId == "BF86") spdBuffPct += 15
            if (b.statusId == "BF_DRONE_HASTE") spdBuffPct += 25
        }
        val muddyStacks = c.negativeStacks("DB06")
        val spdDebuffPct = muddyStacks * 10
        val factor = (100 + spdBuffPct - spdDebuffPct).coerceAtLeast(10)
        return max(1, floor(c.spd * factor / 100.0).toInt())
    }

    /**
     * Computes turn order without mutating or overwriting speed buffs (fixes Part 1 Bug #12).
     */
    fun computeTurnOrder(allies: List<BattleCombatant>, enemies: List<BattleCombatant>): List<CombatantId> {
        return (allies + enemies)
            .filter { it.isAlive }
            .sortedWith(
                compareByDescending<BattleCombatant> { it.hasPositive("BF_FIRST_STRIKE") }
                    .thenByDescending { effectiveSpeed(it) }
                    .thenBy { if (it.isAlly) 0 else 1 }
                    .thenBy { it.id.value }
            )
            .map { it.id }
    }

    fun previewUpcomingTimeline(state: BattleState, count: Int = 8): List<CombatantId> {
        val currentRem = state.turnOrderQueue.drop(state.currentActorIndex)
            .filter { state.findCombatant(it)?.isAlive == true }
        val nextRound = computeTurnOrder(state.activeAllies, state.enemies)
        if (nextRound.isEmpty()) return currentRem.take(count)
        val out = mutableListOf<CombatantId>()
        out.addAll(currentRem)
        while (out.size < count) {
            out.addAll(nextRound)
        }
        return out.take(count)
    }

    data class DamageComputation(
        val finalDamage: Int,
        val isCrit: Boolean,
        val isImmune: Boolean,
        val isMiss: Boolean,
        val isWeakness: Boolean
    )

    fun computeDamage(
        attacker: BattleCombatant,
        defender: BattleCombatant,
        element: Element,
        isPhysical: Boolean,
        skillCoefPct: Int,
        extraDefIgnore: Double = 0.0,
        guaranteedCrit: Boolean = false,
        bonusDmgPct: Int = 0,
        powerMult: Double = 1.0,
        useMaxAtkForXingXiu: Boolean = false,
        rng: SeededRandom
    ): DamageComputation {
        // 1. Immunity check (including Boss stance solar/lunar immunity)
        val stanceImmune = when (defender.bossStance) {
            "SOLAR_PHYS_IMMUNE" -> isPhysical
            "LUNAR_MAGIC_IMMUNE" -> !isPhysical
            else -> false
        }
        if (stanceImmune || element in defender.immunities || (isPhysical && defender.hasPositive("BF76"))) {
            return DamageComputation(0, isCrit = false, isImmune = true, isMiss = false, isWeakness = false)
        }

        // 2. Accuracy / Dodge check (Staggered target is 100% hit!)
        if (!defender.isStaggered) {
            val freezePenalty = if (isPhysical) attacker.negativeStacks("DB04") * 8 else 0
            val dodge = (defender.dodgePct + freezePenalty).coerceIn(0, 75)
            val sureHit = attacker.hasPositive("BF_SURE_HIT") || attacker.hasPositive("BF84")
            if (!sureHit && dodge > 0 && rng.rollChance(dodge)) {
                return DamageComputation(0, isCrit = false, isImmune = false, isMiss = true, isWeakness = false)
            }
        }

        // 3. Atk & Def selection (Unified for both allies & enemies — fixes Part 1 Bug #5!)
        // Physical XingXiu skills use max(pAtk, mAtk) per docs/tech/02 II.2.(5).
        var atk = when {
            isPhysical && useMaxAtkForXingXiu -> max(attacker.pAtk, attacker.mAtk).toDouble()
            isPhysical -> attacker.pAtk.toDouble()
            else -> attacker.mAtk.toDouble()
        }
        if (isPhysical && attacker.hasPositive("BF05")) atk *= 1.50
        if (isPhysical && attacker.yinYangStance == "YANG" && attacker.heroId == "su") atk *= 1.30
        if (!isPhysical && attacker.yinYangStance == "YIN" && attacker.heroId == "su") atk *= 1.30

        val def = if (isPhysical) defender.pDef.toDouble() else defender.mDef.toDouble()
        val effDefIgnore = min(
            MAX_DEF_IGNORE,
            (if (isPhysical) attacker.defIgnoreRatio else attacker.mDefIgnoreRatio) + extraDefIgnore
        )

        // BaseDmg = Atk^2 / max(10, Def * (1 - EffDefIgnore) + 0.15 * Atk)
        val denom = max(10.0, def * (1.0 - effDefIgnore) + 0.15 * atk)
        val baseDmg = (atk * atk) / denom

        // 4. Elem & Buff damage bonus
        val elemBonus = (attacker.elementBonusPct[element] ?: 0) / 100.0
        var buffDmg = (if (isPhysical) attacker.physDamageBonusPct else attacker.magicDamageBonusPct) / 100.0
        if (!isPhysical && attacker.hasPositive("BF83")) buffDmg += 0.50 // 聚神
        buffDmg += bonusDmgPct / 100.0

        // 5. Multiplicative damage reduction capped at 75%
        // Only check temporary combat positiveBuffs for BF75/BF_WALL_SHIELD/BF103 because passive mantras are already folded into defender.*DamageReduceRatio by StatsRecomputer!
        val reductions = mutableListOf<Double>()
        if (isPhysical && defender.physDamageReduceRatio > 0) reductions += defender.physDamageReduceRatio
        if (!isPhysical && defender.magicDamageReduceRatio > 0) reductions += defender.magicDamageReduceRatio
        if (defender.allDamageReduceRatio > 0) reductions += defender.allDamageReduceRatio
        if (isPhysical && defender.positiveBuffs.any { it.statusId == "BF75" }) reductions += 0.50 // 甲胄
        if (defender.positiveBuffs.any { it.statusId == "BF_WALL_SHIELD" }) reductions += 0.40 // 玄水绝壁
        if (defender.positiveBuffs.any { it.statusId == "BF103" }) reductions += 0.25 // 玄武真身
        if (defender.defending) reductions += 0.35
        val effReduce = StatsRecomputer.combineReductions(reductions)

        // 6. Vulnerability (Unified enemy/ally DB00 裂伤 +25%/stack fixes Part 1 Bug #7!)
        var vuln = 0.0
        if (isPhysical) vuln += defender.negativeStacks("DB00") * 0.25
        if (!isPhysical) vuln += defender.negativeStacks("DB01") * 0.25
        vuln += defender.negativeStacks("DB16") * 0.10

        val dmgMult = (skillCoefPct / 100.0) * (1.0 + elemBonus + buffDmg) * (1.0 - effReduce) * (1.0 + vuln) * powerMult
        val breakMult = if (defender.isStaggered) 1.5 else 1.0

        // 7. Crit calculation (capped at 2.8x)
        val flawStacks = defender.negativeStacks("DB15")
        val critChance = (attacker.critPct + flawStacks * 10).coerceIn(0, 100)
        val isCrit = guaranteedCrit || rng.rollChance(critChance)
        val critMult = if (isCrit) {
            min(MAX_CRIT_MULT, 1.5 + attacker.critDamageBonusPct / 100.0 + flawStacks * 0.40)
        } else 1.0

        val variance = rng.nextDouble(0.94, 1.06)
        val raw = floor(baseDmg * dmgMult * breakMult * critMult * variance).toInt()
        val finalDmg = max(1, raw)
        val isWeakness = element != Element.NONE && element in defender.allWeaknesses

        return DamageComputation(
            finalDamage = finalDmg,
            isCrit = isCrit,
            isImmune = false,
            isMiss = false,
            isWeakness = isWeakness
        )
    }

    /**
     * Unified healing calculator shared inside and outside battle (fixes Part 1 Bug #13/#14/#18).
     */
    fun computeSkillHeal(
        caster: BattleCombatant,
        target: BattleCombatant,
        skill: SkillDefinition,
        rng: SeededRandom
    ): Int {
        val healBonus = 1.0 + caster.healBonusPct / 100.0
        var amount = when (skill.healFormulaType) {
            HealFormulaType.MATK_SCALED -> {
                val base = (caster.mAtk * kotlin.math.abs(skill.coefPct) / 100.0) + 100.0
                val critMult = if (rng.rollChance(caster.critPct)) 1.4 else 1.0
                floor(base * healBonus * critMult).toInt()
            }
            HealFormulaType.MAX_HP_PERCENT -> {
                floor(target.maxHp * skill.healRatio * healBonus).toInt()
            }
            HealFormulaType.NONE -> 0
        }
        // DB17 禁疗 reduces healing by 50%; DB10 丹禁 only blocks items, NOT skills!
        if (target.hasNegative("DB17")) {
            amount = floor(amount * 0.5).toInt()
        }
        return amount.coerceAtLeast(1)
    }

    /**
     * Shield application: capped at 60% of target MaxHP, reduced by DB17 禁疗.
     */
    fun applyShield(target: BattleCombatant, basisMaxHp: Int, ratio: Double): Pair<BattleCombatant, Int> {
        var gain = floor(basisMaxHp * ratio).toInt()
        if (target.hasNegative("DB17")) gain = floor(gain * 0.5).toInt()
        val cap = floor(target.maxHp * MAX_SHIELD_RATIO).toInt()
        val nextShield = min(cap, max(target.shieldHp, target.shieldHp + gain))
        val actualGain = (nextShield - target.shieldHp).coerceAtLeast(0)
        return target.copy(shieldHp = nextShield) to actualGain
    }

    fun applyDamageToCombatant(target: BattleCombatant, damage: Int): Triple<BattleCombatant, Int, Int> {
        if (damage <= 0 || !target.isAlive) return Triple(target, 0, 0)
        val shieldAbsorbed = min(target.shieldHp, damage)
        val overflow = damage - shieldAbsorbed
        var nextHp = target.currentHp - overflow
        var gutsTriggered = false

        // BF64 根性: prevent lethal blow if HP >= 15% before hit (unified threshold!)
        if (nextHp <= 0 && target.hasPositive("BF64") && !target.gutsUsed) {
            val prePct = (target.currentHp * 100) / target.maxHp.coerceAtLeast(1)
            if (prePct >= 15) {
                nextHp = 1
                gutsTriggered = true
            }
        }
        nextHp = nextHp.coerceAtLeast(0)

        // Rage (SP) gain on taking damage: clamp(floor(damage * 50 / currentHp), 1, 50)
        val spGain = if (target.isAlly && nextHp > 0 && overflow > 0) {
            floor(overflow * 50.0 / target.currentHp.coerceAtLeast(1)).toInt().coerceIn(1, 50)
        } else 0

        val updated = target.copy(
            shieldHp = target.shieldHp - shieldAbsorbed,
            currentHp = nextHp,
            sp = (target.sp + spGain).coerceAtMost(100),
            gutsUsed = target.gutsUsed || gutsTriggered
        )
        return Triple(updated, overflow, shieldAbsorbed)
    }

    /**
     * Status application separating positive Buffs and negative Debuffs.
     * BF66 定力 blocks ONLY NEGATIVE statuses (fixes Part 1 Bug #15!).
     */
    fun applyStatus(
        target: BattleCombatant,
        statusDef: StatusEffectDefinition,
        stacksToAdd: Int = 1,
        durationTurns: Int = statusDef.defaultDuration,
        sourceAtk: Int = 0
    ): Pair<BattleCombatant, Boolean> {
        if (!target.isAlive) return target to false
        if (statusDef.polarity == StatusPolarity.NEGATIVE) {
            // BF66 定力 or BF101 不动明王 (with shield) blocks negative statuses
            if (target.hasPositive("BF66") || (target.hasPositive("BF101") && target.shieldHp > 0)) {
                return target to false
            }
            val existing = target.negativeDebuffs.firstOrNull { it.statusId == statusDef.id }
            val nextList = if (existing != null) {
                target.negativeDebuffs.map {
                    if (it.statusId == statusDef.id) {
                        it.copy(
                            stacks = (it.stacks + stacksToAdd).coerceAtMost(statusDef.maxStacks),
                            remainingTurns = max(it.remainingTurns, durationTurns),
                            sourceAtk = max(it.sourceAtk, sourceAtk)
                        )
                    } else it
                }
            } else {
                val base = if (target.negativeDebuffs.size >= MAX_DEBUFF_SLOTS) {
                    target.negativeDebuffs.drop(1)
                } else target.negativeDebuffs
                base + ActiveStatus(
                    statusId = statusDef.id,
                    polarity = StatusPolarity.NEGATIVE,
                    stacks = stacksToAdd.coerceIn(1, statusDef.maxStacks),
                    remainingTurns = durationTurns,
                    sourceAtk = sourceAtk
                )
            }
            return target.copy(negativeDebuffs = nextList) to true
        } else {
            val existing = target.positiveBuffs.firstOrNull { it.statusId == statusDef.id }
            val nextList = if (existing != null) {
                target.positiveBuffs.map {
                    if (it.statusId == statusDef.id) {
                        it.copy(
                            stacks = (it.stacks + stacksToAdd).coerceAtMost(statusDef.maxStacks),
                            remainingTurns = max(it.remainingTurns, durationTurns)
                        )
                    } else it
                }
            } else {
                val base = if (target.positiveBuffs.size >= MAX_BUFF_SLOTS) {
                    target.positiveBuffs.drop(1)
                } else target.positiveBuffs
                base + ActiveStatus(
                    statusId = statusDef.id,
                    polarity = StatusPolarity.POSITIVE,
                    stacks = stacksToAdd.coerceIn(1, statusDef.maxStacks),
                    remainingTurns = durationTurns
                )
            }
            return target.copy(positiveBuffs = nextList) to true
        }
    }

    /**
     * End-of-turn DOT and regeneration processing: each status ticks STRICTLY ONCE per turn
     * (fixes Part 1 Bug #6 multi-tick burn/mp-drain inside status loop!).
     */
    fun processEndOfTurnStatuses(
        combatant: BattleCombatant,
        db: GameDatabase
    ): Pair<BattleCombatant, List<BattleVisualEvent>> {
        if (!combatant.isAlive) return combatant to emptyList()
        var current = combatant
        val events = mutableListOf<BattleVisualEvent>()

        // 1. Passive / Buff regeneration (HP / MP per turn)
        var regenHpPct = 0
        var regenMpPct = 0
        if (current.hasPositive("BF24")) regenHpPct += 1
        if (current.hasPositive("BF25")) regenHpPct += 3
        if (current.hasPositive("BF26")) regenHpPct += 5
        if (current.hasPositive("BF27")) regenMpPct += 1
        if (current.hasPositive("BF28")) regenMpPct += 3
        if (current.hasPositive("BF29")) regenMpPct += 5
        if (regenHpPct > 0 || regenMpPct > 0) {
            val hpGain = floor(current.maxHp * regenHpPct / 100.0).toInt()
            val mpGain = floor(current.maxMp * regenMpPct / 100.0).toInt()
            val nextHp = (current.currentHp + hpGain).coerceAtMost(current.maxHp)
            val nextMp = (current.currentMp + mpGain).coerceAtMost(current.maxMp)
            val actualHp = nextHp - current.currentHp
            val actualMp = nextMp - current.currentMp
            if (actualHp > 0 || actualMp > 0) {
                current = current.copy(currentHp = nextHp, currentMp = nextMp)
                events += BattleVisualEvent.Heal(current.id, actualHp, actualMp)
            }
        }

        // 2. Negative DOT ticks — strictly 1 tick per distinct debuff entry!
        val isBoss = current.bossId != null
        for (debuff in current.negativeDebuffs) {
            if (!current.isAlive) break
            when (debuff.statusId) {
                "DB05" -> { // 灼烧: 6%/stack (Boss cap 3%/stack)
                    val rate = if (isBoss) 0.03 else 0.06
                    val dmg = max(1, floor(current.maxHp * rate * debuff.stacks).toInt())
                    val (after, _, _) = applyDamageToCombatant(current, dmg)
                    current = after
                    events += BattleVisualEvent.StatusTick(current.id, "DB05", hpDelta = -dmg)
                }
                "DB12" -> { // 寒髓: 5% MaxMP/stack
                    val mpLoss = max(1, floor(current.maxMp * 0.05 * debuff.stacks).toInt())
                    current = current.copy(currentMp = (current.currentMp - mpLoss).coerceAtLeast(0))
                    events += BattleVisualEvent.StatusTick(current.id, "DB12", hpDelta = 0, mpDelta = -mpLoss)
                }
                "DB13" -> { // 流血: 35% sourceAtk * stacks
                    val dmg = max(1, floor(max(20, debuff.sourceAtk) * 0.35 * debuff.stacks).toInt())
                    val (after, _, _) = applyDamageToCombatant(current, dmg)
                    current = after
                    events += BattleVisualEvent.StatusTick(current.id, "DB13", hpDelta = -dmg)
                }
                "DB14" -> { // 过载: lose 1 shield (triggering Break at 0!) or 4% MaxHP lightning
                    if (current.currentToughness > 0 && !current.isStaggered) {
                        val nextTough = (current.currentToughness - 1).coerceAtLeast(0)
                        current = if (nextTough == 0 && current.maxToughness > 0) {
                            events += BattleVisualEvent.ToughnessBreak(current.id, current.name, hitstopMs = 80)
                            current.copy(
                                currentToughness = 0,
                                isStaggered = true,
                                telegraphedIntent = if (current.telegraphedIntent?.breakToCancel == true) null else current.telegraphedIntent
                            )
                        } else {
                            current.copy(currentToughness = nextTough)
                        }
                    } else {
                        val dmg = max(1, floor(current.maxHp * 0.04 * debuff.stacks).toInt())
                        val (after, _, _) = applyDamageToCombatant(current, dmg)
                        current = after
                        events += BattleVisualEvent.StatusTick(current.id, "DB14", hpDelta = -dmg)
                    }
                }
            }
        }

        // 3. Decrement remaining turns & prune expired statuses
        // Note: `defending` is intentionally preserved until the start of the actor's NEXT turn!
        // `swapCooldown` only ticks down on turns where the unit did NOT just swap in.
        val nextPos = current.positiveBuffs
            .map { it.copy(remainingTurns = it.remainingTurns - 1) }
            .filter { it.remainingTurns > 0 }
        val nextNeg = current.negativeDebuffs
            .map { it.copy(remainingTurns = it.remainingTurns - 1) }
            .filter { it.remainingTurns > 0 }

        val nextSwapCd = if (current.hasSwappedThisTurn) {
            current.swapCooldown
        } else {
            (current.swapCooldown - 1).coerceAtLeast(0)
        }
        current = current.copy(
            positiveBuffs = nextPos,
            negativeDebuffs = nextNeg,
            hasSwappedThisTurn = false,
            swapCooldown = nextSwapCd
        )
        return current to events
    }

    fun effectiveMpCost(caster: BattleCombatant, baseMpCost: Int): Int {
        if (baseMpCost <= 0) return 0
        val penaltyMult = 1.0 + caster.negativeStacks("DB16") * 0.15
        val reduceRatio = caster.mpCostReduceRatio.coerceIn(0.0, StatsRecomputer.MAX_MP_COST_REDUCE_RATIO)
        return max(1, floor(baseMpCost * (1.0 - reduceRatio) * penaltyMult).toInt())
    }
}
