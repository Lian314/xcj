package com.xcj2.data

import com.xcj2.model.*
import kotlin.math.floor
import kotlin.math.min

/**
 * Hero growth & level progression (zero short/byte overflow up to Lv.120+, fixing Part 1 Bug #21).
 */
object HeroGrowthCalculator {
    const val MAX_LEVEL = 120

    fun nextExpForLevel(level: Int): Long {
        val l = level.coerceAtLeast(1).toLong()
        return 15L * l * l + 35L * l + 50L
    }

    fun applyExp(state: HeroRuntimeState, gainedExp: Long): Pair<HeroRuntimeState, Int> {
        if (gainedExp <= 0L) return state to 0
        var lv = state.level.coerceIn(1, MAX_LEVEL)
        var exp = state.exp + gainedExp
        var levelsGained = 0
        while (lv < MAX_LEVEL) {
            val need = nextExpForLevel(lv)
            if (exp >= need) {
                exp -= need
                lv++
                levelsGained++
            } else {
                break
            }
        }
        return state.copy(level = lv, exp = exp) to levelsGained
    }

    fun unlockedSkills(heroDef: HeroDefinition, level: Int): List<String> {
        return heroDef.skills
            .filter { it.learnLevel <= level }
            .map { it.skillId }
    }
}

/**
 * Weapon attack formulas calibrated for Lv.1..120 (fixing Part 1 Bug #20 Guqin /5 error).
 */
object WeaponFormulaCalculator {
    data class WeaponAttack(val physAtk: Int, val magAtk: Int)

    fun computeAttack(type: WeaponType, tier: Int, enhanceLevel: Int): WeaponAttack {
        val t = tier.coerceIn(0, 7)
        val e = enhanceLevel.coerceIn(0, 9)
        val n = t * 10 + e + 1
        val phys = floor(type.ap * n).toInt() + 12 + floor((n * n).toDouble() / type.dp).toInt()
        val mag = floor(type.am * n).toInt() + 12 + floor((n * n).toDouble() / type.dm).toInt()
        return WeaponAttack(physAtk = phys, magAtk = mag)
    }

    fun inheritedEnhanceOnAscend(currentEnhance: Int): Int =
        ((currentEnhance.coerceIn(0, 9) + 1) / 2)
}

/**
 * Pure stateless stats recomputation — completely eliminates Part 1 Bug #11 (armor set residual stats).
 */
object StatsRecomputer {
    const val MAX_DAMAGE_REDUCE_RATIO = 0.75
    const val MAX_MP_COST_REDUCE_RATIO = 0.80

    fun recompute(
        heroDef: HeroDefinition,
        heroState: HeroRuntimeState,
        db: GameDatabase,
        aura: FourSymbolAuraType = FourSymbolAuraType.NONE
    ): ComputedStats {
        val l = (heroState.level - 1).coerceAtLeast(0)
        val g = heroDef.growth
        val perm = heroState.permanentBonus

        var baseHp = g.baseHp + g.hpGrowth * l + perm.hp
        var baseMp = g.baseMp + g.mpGrowth * l + perm.mp
        var basePAtk = g.basePAtk + g.pAtkGrowth * l + perm.pAtk
        var basePDef = g.basePDef + g.pDefGrowth * l + perm.pDef
        var baseMAtk = g.baseMAtk + g.mAtkGrowth * l + perm.mAtk
        var baseMDef = g.baseMDef + g.mDefGrowth * l + perm.mDef
        var baseSpd = g.baseSpd + g.spdGrowth * l + perm.spd
        var critPct = g.baseCritPct

        val passiveList = mutableListOf<String>()
        val activeSets = mutableListOf<String>()

        // 1. Equipped Weapon
        heroState.equipment.weapon?.let { eqW ->
            db.weapons[eqW.weaponId]?.let { wDef ->
                val atk = WeaponFormulaCalculator.computeAttack(wDef.weaponType, wDef.tier, eqW.enhanceLevel)
                basePAtk += atk.physAtk
                baseMAtk += atk.magAtk
                if (eqW.enhanceLevel >= 9) {
                    passiveList += wDef.plus9StatusId
                }
            }
        }

        // 2. Equipped Armor pieces & 2pc/5pc Set counting
        val setCounts = mutableMapOf<String, Int>()
        for (pieceId in heroState.equipment.allArmorIds()) {
            val piece = db.armorPieces[pieceId] ?: continue
            baseHp += piece.bonusHp
            baseMp += piece.bonusMp
            basePDef += piece.bonusPDef
            baseMDef += piece.bonusMDef
            baseSpd += piece.bonusSpd
            setCounts[piece.setId] = (setCounts[piece.setId] ?: 0) + 1
        }

        var hpPct = 0
        var mpPct = 0
        var pAtkPct = 0
        var pDefPct = 0
        var mAtkPct = 0
        var mDefPct = 0
        var spdPct = 0
        var dodgePct = 0
        var critDmgPct = 0
        var physDmgBonusPct = 0
        var magicDmgBonusPct = 0
        var healBonusPct = 0
        var breakBonusPct = 0
        var comboChargePct = 0
        var defIgnore = 0.0
        var mDefIgnore = 0.0
        var mpCostReduce = 0.0
        val elemBonus = mutableMapOf<Element, Int>()

        val physReduceFactors = mutableListOf<Double>()
        val magicReduceFactors = mutableListOf<Double>()
        val allReduceFactors = mutableListOf<Double>()

        // Apply armor set bonuses (2pc + 5pc)
        for ((setId, count) in setCounts) {
            val setDef = db.armorSets[setId] ?: continue
            if (count >= 2) {
                activeSets += "${setDef.name}(2件)"
                setDef.twoPieceStatusId?.let { passiveList += it }
                applyStatMap(setDef.twoPieceStats,
                    onHpPct = { hpPct += it },
                    onMpPct = { mpPct += it },
                    onPAtkPct = { pAtkPct += it },
                    onPDefPct = { pDefPct += it },
                    onMAtkPct = { mAtkPct += it },
                    onMDefPct = { mDefPct += it },
                    onSpdPct = { spdPct += it },
                    onCritPct = { critPct += it },
                    onPhysDmgPct = { physDmgBonusPct += it },
                    onPhysReduce = { physReduceFactors += it / 100.0 },
                    onMagicReduce = { magicReduceFactors += it / 100.0 },
                    onHealPct = { healBonusPct += it },
                    onBreakPct = { breakBonusPct += it }
                )
            }
            if (count >= 5) {
                activeSets += "${setDef.name}(5件)"
                setDef.fivePieceStatusId?.let { passiveList += it }
                applyStatMap(setDef.fivePieceStats,
                    onHpPct = { hpPct += it },
                    onMpPct = { mpPct += it },
                    onPAtkPct = { pAtkPct += it },
                    onPDefPct = { pDefPct += it },
                    onMAtkPct = { mAtkPct += it },
                    onMDefPct = { mDefPct += it },
                    onSpdPct = { spdPct += it },
                    onCritPct = { critPct += it },
                    onPhysDmgPct = { physDmgBonusPct += it },
                    onPhysReduce = { physReduceFactors += it / 100.0 },
                    onMagicReduce = { magicReduceFactors += it / 100.0 },
                    onHealPct = { healBonusPct += it },
                    onBreakPct = { breakBonusPct += it }
                )
            }
        }

        // 3. Mantras (max 4 equipped)
        heroState.equippedMantras.take(4).forEach { passiveList += it }

        // 4. Evaluate passive status effects (stacking across weapon +9, sets & mantras, bounded by hard caps)
        for (statusId in passiveList) {
            val eff = db.statusEffects[statusId] ?: continue
            when (eff.effectKind) {
                "PHYS_DMG_UP" -> physDmgBonusPct += eff.valuePct
                "ELEM_DMG_UP" -> elemBonus[eff.element] = (elemBonus[eff.element] ?: 0) + eff.valuePct
                "CRIT_RATE_UP" -> critPct += eff.valuePct
                "CRIT_DMG_UP" -> critDmgPct += eff.valuePct
                "SPD_UP" -> spdPct += eff.valuePct
                "MAX_HP_UP" -> hpPct += eff.valuePct
                "MAX_MP_UP" -> mpPct += eff.valuePct
                "DODGE_UP" -> dodgePct += eff.valuePct
                "PHYS_REDUCE" -> physReduceFactors += (eff.valuePct / 100.0)
                "MAGIC_REDUCE" -> magicReduceFactors += (eff.valuePct / 100.0)
                "ALL_REDUCE" -> allReduceFactors += (eff.valuePct / 100.0)
                "DEF_IGNORE" -> defIgnore += (eff.valuePct / 100.0)
                "MDEF_IGNORE" -> mDefIgnore += (eff.valuePct / 100.0)
                "DUAL_DEF_IGNORE" -> {
                    defIgnore += (eff.valuePct / 100.0)
                    mDefIgnore += (eff.valuePct / 100.0)
                }
                "MP_COST_REDUCE" -> mpCostReduce += (eff.valuePct / 100.0)
                "HEAL_UP" -> healBonusPct += eff.valuePct
                "BREAK_UP" -> breakBonusPct += eff.valuePct
                "COMBO_CHARGE_UP" -> comboChargePct += eff.valuePct
                "PDEF_UP" -> pDefPct += eff.valuePct
                "MDEF_UP" -> mDefPct += eff.valuePct
            }
        }

        // 5. Four-Symbol Aura Resonance
        when (aura) {
            FourSymbolAuraType.EAST_QINGLONG -> {
                spdPct += 15
                breakBonusPct += 20
            }
            FourSymbolAuraType.WEST_BAIHU -> {
                pAtkPct += 20
                critDmgPct += 25
            }
            FourSymbolAuraType.SOUTH_ZHUQUE -> {
                mAtkPct += 20
                magicDmgBonusPct += 20
            }
            FourSymbolAuraType.NORTH_XUANWU -> {
                pDefPct += 20
                mDefPct += 20
            }
            FourSymbolAuraType.ZHOUTIAN_MIXED -> {
                hpPct += 10
                pAtkPct += 10
                pDefPct += 10
                mAtkPct += 10
                mDefPct += 10
                spdPct += 10
                comboChargePct += 30
            }
            FourSymbolAuraType.NONE -> Unit
        }

        val finalHp = (baseHp * (100 + hpPct) / 100).coerceAtLeast(1)
        val finalMp = (baseMp * (100 + mpPct) / 100).coerceAtLeast(1)
        val finalPAtk = (basePAtk * (100 + pAtkPct) / 100).coerceAtLeast(1)
        val finalPDef = (basePDef * (100 + pDefPct) / 100).coerceAtLeast(1)
        val finalMAtk = (baseMAtk * (100 + mAtkPct) / 100).coerceAtLeast(1)
        val finalMDef = (baseMDef * (100 + mDefPct) / 100).coerceAtLeast(1)
        val finalSpd = (baseSpd * (100 + spdPct) / 100).coerceAtLeast(1)

        return ComputedStats(
            maxHp = finalHp,
            maxMp = finalMp,
            pAtk = finalPAtk,
            pDef = finalPDef,
            mAtk = finalMAtk,
            mDef = finalMDef,
            spd = finalSpd,
            critPct = critPct.coerceIn(0, 100),
            critDamageBonusPct = critDmgPct.coerceIn(0, 130),
            dodgePct = dodgePct.coerceIn(0, 75),
            physDamageBonusPct = physDmgBonusPct,
            magicDamageBonusPct = magicDmgBonusPct,
            elementBonusPct = elemBonus,
            physDamageReduceRatio = combineReductions(physReduceFactors),
            magicDamageReduceRatio = combineReductions(magicReduceFactors),
            allDamageReduceRatio = combineReductions(allReduceFactors),
            defIgnoreRatio = defIgnore.coerceIn(0.0, 0.70),
            mDefIgnoreRatio = mDefIgnore.coerceIn(0.0, 0.70),
            mpCostReduceRatio = mpCostReduce.coerceIn(0.0, MAX_MP_COST_REDUCE_RATIO),
            healBonusPct = healBonusPct,
            breakBonusPct = breakBonusPct,
            comboChargeBonusPct = comboChargePct,
            activeSetBonuses = activeSets,
            activePassiveStatusIds = passiveList.toSet()
        )
    }

    /**
     * Multiplicative damage reduction capped at 75% (eliminating linear >=100% invulnerability bug).
     */
    fun combineReductions(ratios: List<Double>): Double {
        if (ratios.isEmpty()) return 0.0
        var remaining = 1.0
        for (r in ratios) {
            val clamped = r.coerceIn(0.0, 0.75)
            remaining *= (1.0 - clamped)
        }
        return min(MAX_DAMAGE_REDUCE_RATIO, 1.0 - remaining)
    }

    private fun applyStatMap(
        map: Map<String, Int>,
        onHpPct: (Int) -> Unit,
        onMpPct: (Int) -> Unit,
        onPAtkPct: (Int) -> Unit,
        onPDefPct: (Int) -> Unit,
        onMAtkPct: (Int) -> Unit,
        onMDefPct: (Int) -> Unit,
        onSpdPct: (Int) -> Unit,
        onCritPct: (Int) -> Unit,
        onPhysDmgPct: (Int) -> Unit,
        onPhysReduce: (Int) -> Unit,
        onMagicReduce: (Int) -> Unit,
        onHealPct: (Int) -> Unit,
        onBreakPct: (Int) -> Unit
    ) {
        map["hpPct"]?.let(onHpPct)
        map["mpPct"]?.let(onMpPct)
        map["pAtkPct"]?.let(onPAtkPct)
        map["pDefPct"]?.let(onPDefPct)
        map["mAtkPct"]?.let(onMAtkPct)
        map["mDefPct"]?.let(onMDefPct)
        map["spdPct"]?.let(onSpdPct)
        map["critPct"]?.let(onCritPct)
        map["physDmgPct"]?.let(onPhysDmgPct)
        map["physReducePct"]?.let(onPhysReduce)
        map["magicReducePct"]?.let(onMagicReduce)
        map["healPct"]?.let(onHealPct)
        map["breakPct"]?.let(onBreakPct)
        map["allStatsPct"]?.let {
            onHpPct(it); onMpPct(it); onPAtkPct(it); onPDefPct(it); onMAtkPct(it); onMDefPct(it); onSpdPct(it)
        }
    }
}
