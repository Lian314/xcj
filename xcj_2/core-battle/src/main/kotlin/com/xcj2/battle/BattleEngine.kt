package com.xcj2.battle

import com.xcj2.data.GameDatabase
import com.xcj2.data.InventoryManager
import com.xcj2.data.StatsRecomputer
import com.xcj2.data.XingXiuService
import com.xcj2.model.*
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

/**
 * Pure Kotlin deterministic turn-based battle engine.
 * (BattleState, CombatantId, BattleAction) -> BattleStepResult(newState, events)
 */
class BattleEngine(
    private val db: GameDatabase,
    private val aiController: EnemyAiController = EnemyAiController(db),
    private val rng: SeededRandom = SeededRandom()
) {

    fun createBattleFromWorld(
        battleId: String,
        worldState: WorldState,
        enemyIds: List<String> = emptyList(),
        bossId: String? = null,
        allowFlee: Boolean = bossId == null
    ): BattleState {
        val aura = XingXiuService.evaluateFourSymbolAura(worldState, db)

        fun buildAlly(heroId: String): BattleCombatant? {
            val def = db.heroes[heroId] ?: return null
            val rt = worldState.heroes[heroId] ?: return null
            val stats = StatsRecomputer.recompute(def, rt, db, aura)
            val xxRt = rt.equippedXingXiuId?.let { worldState.ownedXingXiu[it] }
            val startShield = buildList {
                if (aura == FourSymbolAuraType.NORTH_XUANWU) add(0.08)
                if ("BF96" in stats.activePassiveStatusIds) add(0.10)
            }.sum().let { ratio -> floor(stats.maxHp * ratio).toInt() }

            return BattleCombatant(
                id = CombatantId("ally_$heroId"),
                name = def.name,
                isAlly = true,
                heroId = heroId,
                spriteId = def.portraitKey,
                level = rt.level,
                maxHp = stats.maxHp,
                currentHp = rt.currentHp.coerceIn(1, stats.maxHp),
                maxMp = stats.maxMp,
                currentMp = rt.currentMp.coerceIn(0, stats.maxMp),
                shieldHp = startShield,
                sp = rt.currentSp.coerceIn(0, 100),
                pAtk = stats.pAtk,
                pDef = stats.pDef,
                mAtk = stats.mAtk,
                mDef = stats.mDef,
                spd = stats.spd,
                critPct = stats.critPct,
                critDamageBonusPct = stats.critDamageBonusPct,
                dodgePct = stats.dodgePct,
                physDamageBonusPct = stats.physDamageBonusPct,
                magicDamageBonusPct = stats.magicDamageBonusPct,
                elementBonusPct = stats.elementBonusPct,
                physDamageReduceRatio = stats.physDamageReduceRatio,
                magicDamageReduceRatio = stats.magicDamageReduceRatio,
                allDamageReduceRatio = stats.allDamageReduceRatio,
                defIgnoreRatio = stats.defIgnoreRatio,
                mDefIgnoreRatio = stats.mDefIgnoreRatio,
                mpCostReduceRatio = stats.mpCostReduceRatio,
                healBonusPct = stats.healBonusPct,
                breakBonusPct = stats.breakBonusPct,
                comboChargeBonusPct = stats.comboChargeBonusPct,
                passiveStatusIds = stats.activePassiveStatusIds,
                equippedXingXiuId = rt.equippedXingXiuId,
                xingXiuAp = xxRt?.ap ?: 100,
                xingXiuAutoCountdown = xxRt?.autoTriggerCountdown ?: 2,
                skillIds = def.skills.filter { it.learnLevel <= rt.level }.map { it.skillId }
            )
        }

        val activeAllies = worldState.activePartyIds.mapNotNull { buildAlly(it) }
        val reserveAllies = worldState.reservePartyIds.mapNotNull { buildAlly(it) }

        val enemies = mutableListOf<BattleCombatant>()
        var expTotal = 0
        var goldTotal = 0
        var starStoneTotal = 0
        val drops = mutableListOf<ItemStack>()

        if (bossId != null) {
            val b = db.bosses[bossId] ?: error("Unknown bossId: $bossId")
            val firstPhase = b.phases.firstOrNull()
            enemies += BattleCombatant(
                id = CombatantId("boss_${b.id}"),
                name = b.name,
                isAlly = false,
                bossId = b.id,
                spriteId = b.spriteId,
                level = b.level,
                maxHp = b.maxHp,
                currentHp = b.maxHp,
                maxMp = 9999,
                currentMp = 9999,
                pAtk = b.pAtk,
                pDef = b.pDef,
                mAtk = b.mAtk,
                mDef = b.mDef,
                spd = b.spd,
                maxToughness = b.maxShield,
                currentToughness = b.maxShield,
                weaknesses = b.weaknesses.toSet(),
                immunities = b.immunities.toSet(),
                bossPhaseIndex = firstPhase?.phaseIndex ?: 1,
                bossStance = firstPhase?.stanceCycle?.firstOrNull(),
                retreatAtHpPct = b.retreatAtHpPct
            )
            expTotal += b.expReward
            goldTotal += b.goldReward
            starStoneTotal += b.starStoneReward
            b.drops.forEach { d ->
                if (rng.rollChance(d.dropChancePct)) drops += ItemStack(d.itemId, d.qty)
            }
        } else {
            enemyIds.forEachIndexed { idx, eId ->
                val e = db.enemies[eId] ?: return@forEachIndexed
                val scaled = scaleEnemyStats(e, e.baseLevel)
                enemies += BattleCombatant(
                    id = CombatantId("enemy_${eId}_$idx"),
                    name = e.name,
                    isAlly = false,
                    enemyId = e.id,
                    spriteId = e.spriteId,
                    level = e.baseLevel,
                    maxHp = scaled.hp,
                    currentHp = scaled.hp,
                    maxMp = 999,
                    currentMp = 999,
                    pAtk = scaled.pAtk,
                    pDef = scaled.pDef,
                    mAtk = scaled.mAtk,
                    mDef = scaled.mDef,
                    spd = scaled.spd,
                    maxToughness = e.maxShield,
                    currentToughness = e.maxShield,
                    weaknesses = e.weaknesses.toSet(),
                    immunities = e.immunities.toSet(),
                    skillIds = e.skillIds
                )
                expTotal += e.expReward
                goldTotal += e.goldReward
                e.drops.forEach { d ->
                    if (rng.rollChance(d.dropChancePct)) drops += ItemStack(d.itemId, d.qty)
                }
            }
        }

        val order = CombatCalculator.computeTurnOrder(activeAllies, enemies)
        return BattleState(
            battleId = battleId,
            isBossBattle = bossId != null,
            allowFlee = allowFlee,
            turnNumber = 1,
            activeAllies = activeAllies,
            reserveAllies = reserveAllies,
            enemies = enemies,
            comboGauge = 0,
            aura = aura,
            inventory = worldState.inventory,
            turnOrderQueue = order,
            currentActorIndex = 0,
            ownedXingXiuCount = worldState.xingXiuCount,
            expRewardTotal = expTotal,
            goldRewardTotal = goldTotal,
            starStoneRewardTotal = starStoneTotal,
            pendingDrops = drops
        )
    }

    data class ScaledEnemyStats(val hp: Int, val pAtk: Int, val pDef: Int, val mAtk: Int, val mDef: Int, val spd: Int)

    fun scaleEnemyStats(e: EnemyDefinition, lv: Int): ScaledEnemyStats {
        val l = lv.coerceIn(1, 120)
        val band = when {
            l <= 30 -> 1.00
            l <= 60 -> 1.05
            l <= 90 -> 1.12
            else -> 1.20
        }
        var hp = (60 + 28 * l + 2.8 * l * l) * band
        var pAtk = (22 + 9 * l + (l * l) / 14.0) * band
        var pDef = (18 + 8 * l + (l * l) / 16.0) * band
        var mAtk = (20 + 8.5 * l + (l * l) / 15.0) * band
        var mDef = (18 + 8 * l + (l * l) / 16.0) * band
        var spd = (18 + 4.5 * l) * band

        when (e.templateType) {
            1 -> { hp *= 1.35; pDef *= 1.20 }
            2 -> { mAtk *= 1.30; mDef *= 1.20 }
            3 -> { spd *= 1.35 }
            4 -> { mAtk *= 1.15; spd *= 1.10 }
            5 -> { hp *= 1.60; pDef *= 1.10; mDef *= 1.10 }
        }
        return ScaledEnemyStats(
            hp = max(30, hp.toInt()),
            pAtk = max(10, pAtk.toInt()),
            pDef = max(10, pDef.toInt()),
            mAtk = max(10, mAtk.toInt()),
            mDef = max(10, mDef.toInt()),
            spd = max(8, spd.toInt())
        )
    }

    /**
     * Triggers start-of-battle automatic XingXiu assists for active allies whose countdown reached 0.
     * Mao Ri Ji (XX07) does not auto-trigger in non-boss battles per docs/tech/02 II.2.(5).
     */
    fun runOpeningAutoAssists(state: BattleState): BattleStepResult {
        if (state.outcome != BattleOutcome.ONGOING) return BattleStepResult(state, emptyList())
        var working = state
        val events = mutableListOf<BattleVisualEvent>()
        val triggered = mutableSetOf<String>()

        for (ally in state.activeAllies) {
            if (working.outcome != BattleOutcome.ONGOING) break
            val freshAlly = working.findCombatant(ally.id) ?: continue
            if (!freshAlly.isAlive || freshAlly.hasNegative("DB11")) continue
            val xxId = freshAlly.equippedXingXiuId ?: continue
            if (freshAlly.xingXiuAutoCountdown > 0) continue
            if (!working.isBossBattle && xxId == "XX07") continue
            val xxDef = db.xingXiu[xxId] ?: continue

            val powerMult = XingXiuService.apPowerMultiplier(freshAlly.xingXiuAp)
            events += BattleVisualEvent.Banner("开场星宿援护 · ${xxDef.name}！")
            val (afterSkill, _) = executeSkill(
                state = working,
                actor = freshAlly,
                skillId = xxDef.activeSkillId,
                targetId = null,
                powerMult = powerMult,
                isFreeCost = true,
                useMaxAtkForXingXiu = true,
                events = events
            )
            working = checkBossPhasesAndOutcome(afterSkill, events)
            triggered += xxId
        }
        if (triggered.isNotEmpty()) {
            working = working.copy(triggeredAutoAssistXingXiuIds = working.triggeredAutoAssistXingXiuIds + triggered)
        }
        return BattleStepResult(working, events)
    }

    fun executeAction(
        state: BattleState,
        actorId: CombatantId,
        action: BattleAction
    ): BattleStepResult {
        if (state.outcome != BattleOutcome.ONGOING) {
            return BattleStepResult(state, emptyList())
        }
        val initialActor = state.findCombatant(actorId)
            ?: return BattleStepResult(state, emptyList())

        val events = mutableListOf<BattleVisualEvent>()

        // 1. Free SwapReserve (does NOT consume turn!)
        if (action is BattleAction.SwapReserve) {
            return handleSwapReserve(state, initialActor, action.reserveId, events)
        }

        // Clear defending posture from previous turn at the START of this actor's turn!
        var working = if (initialActor.defending) {
            replaceCombatant(state, initialActor.copy(defending = false))
        } else state
        val actor = working.findCombatant(actorId) ?: return BattleStepResult(working, events)

        // 2. Check Stagger / Sleep skip
        if (actor.isStaggered) {
            events += BattleVisualEvent.Banner("${actor.name} 处于【破势】状态，本回合无法行动！")
            val recovered = actor.copy(
                isStaggered = false,
                currentToughness = actor.maxToughness,
                telegraphedIntent = null
            )
            val nextState = replaceCombatant(working, recovered)
            return finishTurnForActor(nextState, actorId, events)
        }
        if (actor.hasNegative("DB07")) {
            events += BattleVisualEvent.Banner("${actor.name} 陷入昏睡，跳过行动！")
            return finishTurnForActor(working, actorId, events)
        }

        // 3. Dispatch action (invalid player selections return early without wasting turn!)
        when (action) {
            is BattleAction.BasicAttack -> {
                if (actor.hasNegative("DB08")) {
                    events += BattleVisualEvent.Banner("${actor.name} 被定身，无法发动物理攻击！")
                    if (actor.isAlly) return BattleStepResult(state, events)
                } else {
                    val aliveOrder = working.turnOrderQueue.filter { working.findCombatant(it)?.isAlive == true }
                    val isFastest = aliveOrder.firstOrNull() == actor.id
                    val swings = if (actor.hasPositive("BF67") && isFastest) 2 else 1
                    val targets = if (actor.hasPositive("BF58")) {
                        opponentsOf(working, actor).filter { it.isAlive }
                    } else {
                        listOfNotNull(resolveTarget(working, actor, action.targetId))
                    }
                    events += BattleVisualEvent.ActionStarted(actor.id, actor.name, "普通攻击")
                    repeat(swings) {
                        for (t in targets) {
                            val freshActor = working.findCombatant(actor.id) ?: break
                            val freshTarget = working.findCombatant(t.id) ?: continue
                            if (!freshActor.isAlive || !freshTarget.isAlive) continue
                            working = resolveSingleHit(
                                state = working,
                                attacker = freshActor,
                                defender = freshTarget,
                                element = Element.PHYSICAL,
                                isPhysical = true,
                                coefPct = 100,
                                breakVal = 1,
                                ignoreBreakWeakness = false,
                                extraDefIgnore = 0.0,
                                guaranteedCrit = false,
                                bonusDmgPct = 0,
                                powerMult = 1.0,
                                allowCounter = true,
                                useMaxAtkForXingXiu = false,
                                events = events
                            )
                        }
                    }
                    if (actor.isAlly) {
                        working = addSp(working, actor.id, 8)
                    }
                }
            }

            is BattleAction.UseSkill -> {
                val (after, consumed) = executeSkill(
                    working, actor, action.skillId, action.targetId,
                    powerMult = 1.0, isFreeCost = false, useMaxAtkForXingXiu = false, events = events
                )
                if (!consumed && actor.isAlly) return BattleStepResult(state, events)
                working = after
            }

            is BattleAction.SummonXingXiu -> {
                val (after, consumed) = executeXingXiuSummon(working, actor, action.targetId, events)
                if (!consumed && actor.isAlly) return BattleStepResult(state, events)
                working = after
            }

            is BattleAction.ComboUltimate -> {
                val (after, consumed) = executeComboUltimate(working, actor, action.comboSkillId, action.targetId, events)
                if (!consumed && actor.isAlly) return BattleStepResult(state, events)
                working = after
            }

            is BattleAction.UseItem -> {
                val (after, consumed) = executeItem(working, actor, action.itemId, action.targetId, events)
                if (!consumed && actor.isAlly) return BattleStepResult(state, events)
                working = after
            }

            is BattleAction.Defend -> {
                events += BattleVisualEvent.ActionStarted(actor.id, actor.name, "防御戒备")
                working = replaceCombatant(working, actor.copy(defending = true))
            }

            is BattleAction.Flee -> {
                if (working.allowFlee && !working.isBossBattle) {
                    events += BattleVisualEvent.BattleEnded(BattleOutcome.ESCAPED, "成功撤离战斗！")
                    return BattleStepResult(working.copy(outcome = BattleOutcome.ESCAPED), events)
                } else {
                    events += BattleVisualEvent.Banner("BOSS 战无法直接逃跑！")
                    if (actor.isAlly) return BattleStepResult(state, events)
                }
            }

            is BattleAction.SwapReserve -> Unit
        }

        // Check Boss retreat threshold or victory/defeat immediately
        working = checkBossPhasesAndOutcome(working, events)
        if (working.outcome != BattleOutcome.ONGOING) {
            return BattleStepResult(working, events)
        }

        return finishTurnForActor(working, actorId, events)
    }

    /**
     * Runs AI automatically if current actor is an enemy.
     */
    fun stepEnemyTurnIfApplicable(state: BattleState): BattleStepResult {
        if (state.outcome != BattleOutcome.ONGOING) return BattleStepResult(state, emptyList())
        val actorId = state.currentActorId() ?: return BattleStepResult(state, emptyList())
        val actor = state.findCombatant(actorId) ?: return BattleStepResult(state, emptyList())
        if (actor.isAlly) return BattleStepResult(state, emptyList())

        val (action, nextTelegraph) = aiController.selectAction(state, actor, rng)
        val events = mutableListOf<BattleVisualEvent>()
        var working = state
        if (nextTelegraph != null) {
            working = replaceCombatant(working, actor.copy(telegraphedIntent = nextTelegraph))
            events += BattleVisualEvent.TelegraphAnnounced(actor.id, nextTelegraph.skillName)
        } else if (actor.telegraphedIntent != null) {
            working = replaceCombatant(working, actor.copy(telegraphedIntent = null))
        }
        val res = executeAction(working, actorId, action)
        return BattleStepResult(res.state, events + res.events)
    }

    private fun handleSwapReserve(
        state: BattleState,
        actor: BattleCombatant,
        reserveId: CombatantId,
        events: MutableList<BattleVisualEvent>
    ): BattleStepResult {
        if (!actor.isAlly || actor.hasSwappedThisTurn || actor.swapCooldown > 0) {
            events += BattleVisualEvent.Banner("${actor.name} 当前无法换人（冷却中或本回合已换人）")
            return BattleStepResult(state, events)
        }
        val reserve = state.reserveAllies.firstOrNull { it.id == reserveId && it.isAlive }
            ?: return BattleStepResult(state, events)

        // Retain 50% SP when moving to reserve!
        val outgoing = actor.copy(sp = actor.sp / 2, swapCooldown = 2)
        // Reserve entry passive
        var incoming = reserve.copy(hasSwappedThisTurn = true, swapCooldown = 2)
        val entryNote = when (incoming.heroId) {
            "muyunfeng" -> {
                val (shielded, _) = CombatCalculator.applyShield(incoming, incoming.maxHp, 0.20)
                incoming = shielded
                "慕云峰援护登场：获得 20% 护盾！"
            }
            "su" -> {
                val spdDef = db.statusEffects["BF40"]
                if (spdDef != null) incoming = CombatCalculator.applyStatus(incoming, spdDef, 1, 2).first
                "苏见微闪身入场：速度 +20%！"
            }
            "xiyu" -> "胡惜雨抚琴登场：全队回复 10% 真元！"
            else -> "${incoming.name} 替补登场！"
        }

        val nextActive = state.activeAllies.map { if (it.id == actor.id) incoming else it }
            .let { allies ->
                if (incoming.heroId == "xiyu") {
                    allies.map { a ->
                        if (a.isAlive) a.copy(currentMp = (a.currentMp + (a.maxMp * 0.10).toInt()).coerceAtMost(a.maxMp))
                        else a
                    }
                } else allies
            }
        val nextReserve = state.reserveAllies.map { if (it.id == reserve.id) outgoing else it }
        val nextQueue = state.turnOrderQueue.map { if (it == actor.id) incoming.id else it }

        events += BattleVisualEvent.SwapPerformed(actor.id, incoming.id, entryNote)
        return BattleStepResult(
            state = state.copy(activeAllies = nextActive, reserveAllies = nextReserve, turnOrderQueue = nextQueue),
            events = events
        )
    }

    private fun executeSkill(
        state: BattleState,
        actor: BattleCombatant,
        skillId: String,
        targetId: CombatantId?,
        powerMult: Double,
        isFreeCost: Boolean,
        useMaxAtkForXingXiu: Boolean = false,
        events: MutableList<BattleVisualEvent>
    ): Pair<BattleState, Boolean> {
        val skill = db.skills[skillId] ?: return state to false
        if (skill.category == SkillCategory.PHYSICAL && actor.hasNegative("DB08")) {
            events += BattleVisualEvent.Banner("${actor.name} 被定身，无法使用物理技！")
            return state to false
        }
        if (skill.category == SkillCategory.MAGIC && actor.hasNegative("DB09")) {
            events += BattleVisualEvent.Banner("${actor.name} 被封印，无法施放法术！")
            return state to false
        }

        var working = state
        if (!isFreeCost && skill.mpCost > 0) {
            val mpNeed = CombatCalculator.effectiveMpCost(actor, skill.mpCost)
            if (actor.currentMp < mpNeed) {
                events += BattleVisualEvent.Banner("${actor.name} 真元不足（需 $mpNeed MP）！")
                return state to false
            }
            working = replaceCombatant(working, actor.copy(currentMp = actor.currentMp - mpNeed))
        }

        events += BattleVisualEvent.ActionStarted(actor.id, actor.name, skill.name)

        // BF68 沉着: slowest ALIVE combatant double-casts offensive magic!
        val aliveOrder = working.turnOrderQueue.filter { working.findCombatant(it)?.isAlive == true }
        val isSlowest = aliveOrder.lastOrNull() == actor.id
        val doubleCast = skill.category == SkillCategory.MAGIC && skill.coefPct > 0 &&
            (actor.hasPositive("BF68") || actor.hasPositive("BF107")) && isSlowest
        val casts = if (doubleCast) 2 else 1

        repeat(casts) {
            val freshActor = working.findCombatant(actor.id) ?: return@repeat
            if (!freshActor.isAlive) return@repeat

            // Stance toggle (Su Jianwei 阴阳逆镜)
            if (skill.stanceToggle) {
                val nextStance = if (freshActor.yinYangStance == "YANG") "YIN" else "YANG"
                working = replaceCombatant(working, freshActor.copy(yinYangStance = nextStance))
                events += BattleVisualEvent.Banner("${freshActor.name} 切换至【${if (nextStance == "YANG") "阳镜" else "阴镜"}】形态！")
                return@repeat
            }

            // Cleanse / Heal / Buff ally targets (Fixes Part 1 Bug #14: strictly targets allies, never wrongly heals caster!)
            if (skill.targetScope in setOf(
                    TargetScope.SINGLE_ALLY, TargetScope.ALL_ALLIES, TargetScope.SELF,
                    TargetScope.DEAD_ALLY, TargetScope.ALL_ALLIES_INCLUDING_DEAD
                )
            ) {
                val allyTargets = resolveAllyTargets(working, freshActor, skill.targetScope, targetId)
                for (ally in allyTargets) {
                    var t = working.findCombatant(ally.id) ?: continue
                    var revived = false
                    if (skill.reviveTarget && !t.isAlive) {
                        t = t.copy(currentHp = max(1, (t.maxHp * 0.5).toInt()))
                        revived = true
                    }
                    if (skill.cleanseNegative && t.isAlive) {
                        t = t.copy(negativeDebuffs = emptyList())
                    }
                    var actualHeal = 0
                    if (skill.healFormulaType != HealFormulaType.NONE && t.isAlive) {
                        val healAmt = CombatCalculator.computeSkillHeal(freshActor, t, skill, rng)
                        val nextHp = (t.currentHp + healAmt).coerceAtMost(t.maxHp)
                        actualHeal = nextHp - t.currentHp
                        t = t.copy(currentHp = nextHp)
                    }
                    var actualMp = 0
                    if (skill.mpRestoreRatio > 0.0 && t.isAlive) {
                        val mpGain = floor(t.maxMp * skill.mpRestoreRatio).toInt()
                        val nextMp = (t.currentMp + mpGain).coerceAtMost(t.maxMp)
                        actualMp = nextMp - t.currentMp
                        t = t.copy(currentMp = nextMp)
                    }
                    if (actualHeal > 0 || actualMp > 0 || revived) {
                        events += BattleVisualEvent.Heal(t.id, actualHeal, actualMp, revived)
                    }
                    if (skill.shieldMaxHpRatio > 0.0 && t.isAlive) {
                        val (shielded, gain) = CombatCalculator.applyShield(t, freshActor.maxHp, skill.shieldMaxHpRatio)
                        t = shielded
                        if (gain > 0) events += BattleVisualEvent.ShieldGain(t.id, t.shieldHp)
                    }
                    skill.applyStatusId?.let { stId ->
                        val stDef = db.statusEffects[stId]
                        if (stDef != null && t.isAlive) {
                            val (afterSt, applied) = CombatCalculator.applyStatus(t, stDef, skill.applyStatusStacks, skill.applyStatusTurns)
                            t = afterSt
                            events += BattleVisualEvent.StatusApplied(t.id, stId, stDef.name, blocked = !applied)
                        }
                    }
                    working = replaceCombatant(working, t)
                }
                return@repeat
            }

            // Offensive / Dispel / Debuff against opponents
            val isPhysical = skill.category == SkillCategory.PHYSICAL
            val targets = resolveEnemyTargets(working, freshActor, skill.targetScope, targetId)
            val hits = skill.hitCount.coerceAtLeast(1)

            repeat(hits) {
                val roundTargets = if (skill.targetScope == TargetScope.RANDOM_ENEMIES) {
                    val alive = opponentsOf(working, freshActor).filter { it.isAlive }
                    if (alive.isEmpty()) emptyList() else listOf(alive[rng.nextInt(alive.size)])
                } else targets

                for (t in roundTargets) {
                    val curAtk = working.findCombatant(freshActor.id) ?: break
                    var curDef = working.findCombatant(t.id) ?: continue
                    if (!curAtk.isAlive || !curDef.isAlive) continue

                    if (skill.dispelPositive) {
                        curDef = curDef.copy(positiveBuffs = emptyList())
                        working = replaceCombatant(working, curDef)
                    }
                    if (skill.implantWeakness) {
                        val candidates = listOf(Element.GOLD, Element.WOOD, Element.WATER, Element.FIRE, Element.EARTH, Element.YIN, Element.YANG)
                            .filter { it !in curDef.allWeaknesses }
                        if (candidates.isNotEmpty()) {
                            val implanted = candidates[rng.nextInt(candidates.size)]
                            curDef = curDef.copy(tempWeaknesses = curDef.tempWeaknesses + implanted)
                            working = replaceCombatant(working, curDef)
                            events += BattleVisualEvent.Banner("植入后门成功！${curDef.name} 新增弱点【$implanted】！")
                        }
                    }

                    if (skill.coefPct > 0) {
                        val debuffBonus = skill.bonusPerDebuffPct * curDef.totalNegativeStacks()
                        working = resolveSingleHit(
                            state = working,
                            attacker = curAtk,
                            defender = curDef,
                            element = skill.element,
                            isPhysical = isPhysical,
                            coefPct = skill.coefPct,
                            breakVal = skill.breakValue,
                            ignoreBreakWeakness = skill.ignoreBreakWeakness,
                            extraDefIgnore = skill.defIgnoreRatio,
                            guaranteedCrit = skill.guaranteedCrit,
                            bonusDmgPct = debuffBonus,
                            powerMult = powerMult,
                            allowCounter = isPhysical,
                            useMaxAtkForXingXiu = useMaxAtkForXingXiu,
                            events = events
                        )
                    }

                    // Detonate Burn/Bleed without consuming stacks (Su Jianwei 毒火催账)
                    if (skill.detonateDots) {
                        val afterHitDef = working.findCombatant(t.id)
                        if (afterHitDef != null && afterHitDef.isAlive) {
                            var detonateTotal = 0
                            for (dbuff in afterHitDef.negativeDebuffs) {
                                if (dbuff.statusId == "DB05") {
                                    val rate = if (afterHitDef.bossId != null) 0.03 else 0.06
                                    detonateTotal += floor(afterHitDef.maxHp * rate * dbuff.stacks * dbuff.remainingTurns).toInt()
                                } else if (dbuff.statusId == "DB13") {
                                    detonateTotal += floor(max(20, dbuff.sourceAtk) * 0.35 * dbuff.stacks * dbuff.remainingTurns).toInt()
                                }
                            }
                            if (detonateTotal > 0) {
                                val (afterDet, _, abs) = CombatCalculator.applyDamageToCombatant(afterHitDef, detonateTotal)
                                working = replaceCombatant(working, afterDet)
                                events += BattleVisualEvent.Damage(curAtk.id, afterDet.id, detonateTotal, abs, Element.FIRE, isCrit = false, isImmune = false, isMiss = false, isWeakness = false)
                            }
                        }
                    }

                    // Apply status effect
                    val stId = skill.applyStatusId
                    if (stId != null && rng.rollChance(skill.applyStatusChancePct)) {
                        val stDef = db.statusEffects[stId]
                        val afterHitDef = working.findCombatant(t.id)
                        if (stDef != null && afterHitDef != null && afterHitDef.isAlive) {
                            val (afterSt, applied) = CombatCalculator.applyStatus(
                                afterHitDef, stDef, skill.applyStatusStacks, skill.applyStatusTurns, sourceAtk = curAtk.pAtk
                            )
                            working = replaceCombatant(working, afterSt)
                            events += BattleVisualEvent.StatusApplied(afterSt.id, stId, stDef.name, blocked = !applied)
                        }
                    }
                }
            }
        }

        // Hybrid ultimate ally heal (e.g. Xiyu / Wanqing ultimates — uses caster's side, never enemy's!)
        if (skill.healFormulaType != HealFormulaType.NONE && skill.targetScope == TargetScope.ALL_ENEMIES) {
            val freshActor = working.findCombatant(actor.id)
            if (freshActor != null) {
                val casterAllies = if (freshActor.isAlly) working.activeAllies else working.enemies
                for (ally in casterAllies.filter { it.isAlive }) {
                    val healAmt = CombatCalculator.computeSkillHeal(freshActor, ally, skill, rng)
                    val nextHp = (ally.currentHp + healAmt).coerceAtMost(ally.maxHp)
                    working = replaceCombatant(working, ally.copy(currentHp = nextHp))
                    events += BattleVisualEvent.Heal(ally.id, nextHp - ally.currentHp)
                }
            }
        }

        if (actor.isAlly && !isFreeCost) {
            working = addSp(working, actor.id, 8)
        }
        return working to true
    }

    private fun executeXingXiuSummon(
        state: BattleState,
        actor: BattleCombatant,
        targetId: CombatantId?,
        events: MutableList<BattleVisualEvent>
    ): Pair<BattleState, Boolean> {
        val xxId = actor.equippedXingXiuId ?: return state to false
        if (!actor.canManualSummonXingXiu()) {
            events += BattleVisualEvent.Banner("${actor.name} 尚未满足星宿召唤条件！")
            return state to false
        }
        val xxDef = db.xingXiu[xxId] ?: return state to false
        val powerMult = XingXiuService.apPowerMultiplier(actor.xingXiuAp)
        events += BattleVisualEvent.Banner("星宿降临 · ${xxDef.name}！")
        val clearedSp = replaceCombatant(state, actor.copy(sp = 0))
        return executeSkill(
            clearedSp, clearedSp.findCombatant(actor.id)!!, xxDef.activeSkillId, targetId,
            powerMult = powerMult, isFreeCost = true, useMaxAtkForXingXiu = true, events = events
        )
    }

    fun isComboAvailable(state: BattleState, comboSkillId: String): Boolean {
        val skill = db.skills[comboSkillId] ?: return false
        if (comboSkillId == "CB12" && state.ownedXingXiuCount < 28) return false
        if (skill.comboMembers.isNotEmpty()) {
            val aliveHeroIds = state.activeAllies.filter { it.isAlive }.mapNotNull { it.heroId }.toSet()
            if (!skill.comboMembers.all { it in aliveHeroIds }) return false
        }
        return true
    }

    private fun executeComboUltimate(
        state: BattleState,
        actor: BattleCombatant,
        comboSkillId: String,
        targetId: CombatantId?,
        events: MutableList<BattleVisualEvent>
    ): Pair<BattleState, Boolean> {
        if (state.comboGauge < 100) {
            events += BattleVisualEvent.Banner("星轨连携槽未满（当前 ${state.comboGauge}/100）！")
            return state to false
        }
        val skill = db.skills[comboSkillId] ?: return state to false
        if (comboSkillId == "CB12" && state.ownedXingXiuCount < 28) {
            events += BattleVisualEvent.Banner("需要集齐全部 28 星宿方可发动《二十八宿·人道星火》！")
            return state to false
        }
        if (!isComboAvailable(state, comboSkillId)) {
            val names = skill.comboMembers.map { db.heroes[it]?.name ?: it }.joinToString("+")
            events += BattleVisualEvent.Banner("需要 $names 同在场上且存活方可发动【${skill.name}】！")
            return state to false
        }
        events += BattleVisualEvent.Banner("★ 星轨连携合击 · ${skill.name} ★")
        val spent = state.copy(comboGauge = 0)
        return executeSkill(
            spent, actor, comboSkillId, targetId,
            powerMult = 1.25, isFreeCost = true, useMaxAtkForXingXiu = false, events = events
        )
    }

    private fun executeItem(
        state: BattleState,
        actor: BattleCombatant,
        itemId: String,
        targetId: CombatantId?,
        events: MutableList<BattleVisualEvent>
    ): Pair<BattleState, Boolean> {
        val item = db.consumables[itemId] ?: return state to false
        if (!InventoryManager.isBattleUsable(item)) {
            events += BattleVisualEvent.Banner("${item.name} 仅可在探索/菜单中使用，无法在战斗中消耗！")
            return state to false
        }

        val targets = if (item.allAllies) {
            state.activeAllies
        } else {
            val explicit = targetId?.let { id ->
                state.activeAllies.firstOrNull { it.id == id }
                    ?: if (item.revive) state.reserveAllies.firstOrNull { it.id == id } else null
            }
            listOf(explicit ?: actor)
        }

        // DB10 丹禁 blocks non-revive HP/MP recovery on affected targets (NOT revives or non-DB10 allies!)
        val isPureRecovery = (item.hpFlat > 0 || item.hpPct > 0 || item.mpFlat > 0 || item.mpPct > 0) &&
            !item.revive && !item.cleanse && !item.dispelEnemy && item.breakAllAmount == 0 && item.comboGain == 0
        if (isPureRecovery && targets.all { it.hasNegative("DB10") }) {
            events += BattleVisualEvent.Banner("目标处于【丹禁】状态，无法使用恢复道具！")
            return state to false
        }

        // Single transactional consumeOnce (Fixes Part 1 Bug #10 还阳丹 double consumption!)
        val (ok, nextInv) = InventoryManager.consumeOnce(state.inventory, itemId, 1)
        if (!ok) {
            events += BattleVisualEvent.Banner("${item.name} 数量不足！")
            return state to false
        }
        var working = state.copy(inventory = nextInv)
        events += BattleVisualEvent.ActionStarted(actor.id, actor.name, "使用 ${item.name}")

        if (item.breakAllAmount > 0) {
            for (e in working.enemies.filter { it.isAlive }) {
                working = applyBreakReduction(working, e, item.breakAllAmount, events)
            }
        }
        if (item.dispelEnemy) {
            for (e in working.enemies.filter { it.isAlive }) {
                working = replaceCombatant(working, e.copy(positiveBuffs = emptyList()))
            }
        }
        if (item.comboGain > 0) {
            working = working.copy(comboGauge = (working.comboGauge + item.comboGain).coerceAtMost(100))
        }

        for (rawT in targets) {
            var t = working.findCombatant(rawT.id) ?: continue
            if (item.revive && !t.isAlive) {
                val revHp = max(1, floor(t.maxHp * (item.hpPct.coerceAtLeast(60) / 100.0)).toInt())
                t = t.copy(currentHp = revHp)
                // Exact floating heal matches actual HP gained (Fixes Part 1 Bug #30!)
                events += BattleVisualEvent.Heal(t.id, actualAmount = revHp, revived = true)
            } else if (t.isAlive) {
                val blockedByDanJin = t.hasNegative("DB10")
                var hpHeal = if (blockedByDanJin) 0 else (item.hpFlat + floor(t.maxHp * item.hpPct / 100.0).toInt())
                if (t.hasNegative("DB17")) hpHeal = floor(hpHeal * 0.5).toInt()
                val mpHeal = if (blockedByDanJin) 0 else (item.mpFlat + floor(t.maxMp * item.mpPct / 100.0).toInt())
                val nextHp = (t.currentHp + hpHeal).coerceAtMost(t.maxHp)
                val nextMp = (t.currentMp + mpHeal).coerceAtMost(t.maxMp)
                val actualHp = nextHp - t.currentHp
                val actualMp = nextMp - t.currentMp
                t = t.copy(currentHp = nextHp, currentMp = nextMp)
                if (item.cleanse) t = t.copy(negativeDebuffs = emptyList())
                if (actualHp > 0 || actualMp > 0) {
                    events += BattleVisualEvent.Heal(t.id, actualHp, actualMp)
                }
            }
            working = replaceCombatant(working, t)
        }
        return working to true
    }

    private fun resolveSingleHit(
        state: BattleState,
        attacker: BattleCombatant,
        defender: BattleCombatant,
        element: Element,
        isPhysical: Boolean,
        coefPct: Int,
        breakVal: Int,
        ignoreBreakWeakness: Boolean,
        extraDefIgnore: Double,
        guaranteedCrit: Boolean,
        bonusDmgPct: Int,
        powerMult: Double,
        allowCounter: Boolean,
        useMaxAtkForXingXiu: Boolean = false,
        events: MutableList<BattleVisualEvent>
    ): BattleState {
        val calc = CombatCalculator.computeDamage(
            attacker = attacker,
            defender = defender,
            element = element,
            isPhysical = isPhysical,
            skillCoefPct = coefPct,
            extraDefIgnore = extraDefIgnore,
            guaranteedCrit = guaranteedCrit,
            bonusDmgPct = bonusDmgPct,
            powerMult = powerMult,
            useMaxAtkForXingXiu = useMaxAtkForXingXiu,
            rng = rng
        )

        var working = state
        val (afterDmgDef, hpLoss, shieldAbs) = if (!calc.isImmune && !calc.isMiss) {
            CombatCalculator.applyDamageToCombatant(defender, calc.finalDamage)
        } else Triple(defender, 0, 0)

        working = replaceCombatant(working, afterDmgDef)
        events += BattleVisualEvent.Damage(
            attackerId = attacker.id,
            targetId = defender.id,
            amount = calc.finalDamage,
            shieldAbsorbed = shieldAbs,
            element = element,
            isCrit = calc.isCrit,
            isImmune = calc.isImmune,
            isMiss = calc.isMiss,
            isWeakness = calc.isWeakness
        )

        if (!calc.isImmune && !calc.isMiss && calc.finalDamage > 0) {
            // Wake from sleep (50% chance)
            if (afterDmgDef.isAlive && afterDmgDef.hasNegative("DB07") && rng.rollChance(50)) {
                working = replaceCombatant(
                    working,
                    afterDmgDef.copy(negativeDebuffs = afterDmgDef.negativeDebuffs.filterNot { it.statusId == "DB07" })
                )
            }

            // Lifesteal (BF59) & Mana-steal (BF60) — unified for both allies & enemies (Fixes Part 1 Bug #8!)
            val freshAtk = working.findCombatant(attacker.id)
            if (freshAtk != null && freshAtk.isAlive) {
                var nextAtk = freshAtk
                if (isPhysical && freshAtk.hasPositive("BF59")) {
                    val leech = max(1, floor(calc.finalDamage * 0.10).toInt())
                    val nextHp = (nextAtk.currentHp + leech).coerceAtMost(nextAtk.maxHp)
                    if (nextHp > nextAtk.currentHp) {
                        events += BattleVisualEvent.Heal(nextAtk.id, nextHp - nextAtk.currentHp)
                        nextAtk = nextAtk.copy(currentHp = nextHp)
                    }
                }
                if (freshAtk.hasPositive("BF60")) {
                    val mpLeech = max(1, floor(calc.finalDamage * 0.05).toInt())
                    val nextMp = (nextAtk.currentMp + mpLeech).coerceAtMost(nextAtk.maxMp)
                    nextAtk = nextAtk.copy(currentMp = nextMp)
                }
                // Thorn (DB02) / Mind-backlash (DB03) self-recoil
                val recoilStacks = if (isPhysical) nextAtk.negativeStacks("DB02") else nextAtk.negativeStacks("DB03")
                if (recoilStacks > 0) {
                    val recoil = max(1, floor(calc.finalDamage * 0.05 * recoilStacks).toInt())
                    val (afterRecoil, _, _) = CombatCalculator.applyDamageToCombatant(nextAtk, recoil)
                    nextAtk = afterRecoil
                    events += BattleVisualEvent.StatusTick(nextAtk.id, if (isPhysical) "DB02" else "DB03", hpDelta = -recoil)
                }
                working = replaceCombatant(working, nextAtk)
            }

            // Toughness Break reduction
            val curDefAfter = working.findCombatant(defender.id)
            if (curDefAfter != null && curDefAfter.isAlive && breakVal > 0) {
                val shouldBreak = ignoreBreakWeakness || calc.isWeakness
                if (shouldBreak) {
                    val bonusBreak = curDefAfter.negativeStacks("DB14")
                    working = applyBreakReduction(working, curDefAfter, breakVal + bonusBreak, events)
                    if (attacker.isAlly) {
                        val comboMult = 1.0 + attacker.comboChargeBonusPct / 100.0
                        val gain = floor(12 * comboMult).toInt()
                        working = working.copy(comboGauge = (working.comboGauge + gain).coerceAtMost(100))
                    }
                }
            }

            // Counterattack (BF65 反击) — no premature break in loop (Fixes Part 1 Bug #17!)
            val defForCounter = working.findCombatant(defender.id)
            val atkForCounter = working.findCombatant(attacker.id)
            if (allowCounter && isPhysical && defForCounter != null && defForCounter.isAlive &&
                atkForCounter != null && atkForCounter.isAlive && defForCounter.hasPositive("BF65")
            ) {
                events += BattleVisualEvent.CounterAttack(defForCounter.id, atkForCounter.id)
                working = resolveSingleHit(
                    state = working,
                    attacker = defForCounter,
                    defender = atkForCounter,
                    element = Element.PHYSICAL,
                    isPhysical = true,
                    coefPct = 85,
                    breakVal = 1,
                    ignoreBreakWeakness = false,
                    extraDefIgnore = 0.0,
                    guaranteedCrit = false,
                    bonusDmgPct = 0,
                    powerMult = 1.0,
                    allowCounter = false,
                    events = events
                )
            }
        }
        return working
    }

    private fun applyBreakReduction(
        state: BattleState,
        target: BattleCombatant,
        amount: Int,
        events: MutableList<BattleVisualEvent>
    ): BattleState {
        if (target.maxToughness <= 0 || target.isStaggered || amount <= 0) return state
        val nextTough = (target.currentToughness - amount).coerceAtLeast(0)
        return if (nextTough == 0) {
            val staggered = target.copy(
                currentToughness = 0,
                isStaggered = true,
                telegraphedIntent = if (target.telegraphedIntent?.breakToCancel == true) null else target.telegraphedIntent
            )
            events += BattleVisualEvent.ToughnessBreak(target.id, target.name, hitstopMs = 80)
            replaceCombatant(state, staggered).copy(comboGauge = (state.comboGauge + 18).coerceAtMost(100))
        } else {
            replaceCombatant(state, target.copy(currentToughness = nextTough))
        }
    }

    private fun checkBossPhasesAndOutcome(
        state: BattleState,
        events: MutableList<BattleVisualEvent>
    ): BattleState {
        var working = state

        // Check boss retreat threshold (e.g. B03 Ling Shuanghua retreats at <= 50% HP, even on overkill burst!)
        for (e in working.enemies) {
            val retreatPct = e.retreatAtHpPct
            if (retreatPct != null) {
                val curPct = (e.currentHp * 100) / e.maxHp.coerceAtLeast(1)
                if (curPct <= retreatPct) {
                    events += BattleVisualEvent.BattleEnded(BattleOutcome.RETREATED_STORY, "${e.name} 触及剧情撤退阈值，突围成功！")
                    return working.copy(outcome = BattleOutcome.RETREATED_STORY)
                }
            }
            // Boss phase transition check (preserve earned Stagger if broken on the same hit!)
            val bDef = e.bossId?.let { db.bosses[it] }
            if (bDef != null && e.isAlive) {
                val targetPhase = aiController.resolveActivePhase(bDef, e)
                if (targetPhase != null && targetPhase.phaseIndex > e.bossPhaseIndex) {
                    val resetShield = targetPhase.shieldReset ?: e.maxToughness
                    val upgraded = e.copy(
                        bossPhaseIndex = targetPhase.phaseIndex,
                        maxToughness = max(e.maxToughness, resetShield),
                        currentToughness = if (e.isStaggered) 0 else resetShield,
                        isStaggered = e.isStaggered,
                        bossStance = targetPhase.stanceCycle.firstOrNull() ?: e.bossStance
                    )
                    working = replaceCombatant(working, upgraded)
                    events += BattleVisualEvent.PhaseChanged(e.id, targetPhase.phaseIndex, targetPhase.onEnterEvent)
                }
            }
        }

        // Victory check
        if (working.enemies.none { it.isAlive }) {
            events += BattleVisualEvent.BattleEnded(BattleOutcome.VICTORY, "战斗胜利！获得经验 ${working.expRewardTotal}，金钱 ${working.goldRewardTotal}！")
            return working.copy(outcome = BattleOutcome.VICTORY)
        }

        // Auto-replace fallen active allies from alive reserve bench & update turnOrderQueue!
        val nextActive = working.activeAllies.toMutableList()
        val nextReserve = working.reserveAllies.toMutableList()
        var nextQueue = working.turnOrderQueue
        for (i in nextActive.indices) {
            if (!nextActive[i].isAlive) {
                val subIdx = nextReserve.indexOfFirst { it.isAlive }
                if (subIdx >= 0) {
                    val fallen = nextActive[i]
                    val sub = nextReserve[subIdx]
                    nextActive[i] = sub
                    nextReserve[subIdx] = fallen
                    nextQueue = nextQueue.map { if (it == fallen.id) sub.id else it }
                    events += BattleVisualEvent.SwapPerformed(fallen.id, sub.id, "${sub.name} 紧急补位入场！")
                }
            }
        }
        working = working.copy(
            activeAllies = nextActive,
            reserveAllies = nextReserve,
            turnOrderQueue = nextQueue
        )

        // Defeat check (only when ALL active & reserve allies are KO!)
        if (working.activeAllies.none { it.isAlive } && working.reserveAllies.none { it.isAlive }) {
            events += BattleVisualEvent.BattleEnded(BattleOutcome.DEFEAT, "全队力竭，可选择重战或使用还阳丹复活。")
            return working.copy(outcome = BattleOutcome.DEFEAT)
        }
        return working
    }

    private fun finishTurnForActor(
        state: BattleState,
        actorId: CombatantId,
        events: MutableList<BattleVisualEvent>
    ): BattleStepResult {
        var working = state
        val actor = working.findCombatant(actorId)
        if (actor != null && actor.isAlive) {
            val (afterEot, tickEvents) = CombatCalculator.processEndOfTurnStatuses(actor, db)
            working = replaceCombatant(working, afterEot)
            events += tickEvents
        }

        working = checkBossPhasesAndOutcome(working, events)
        if (working.outcome != BattleOutcome.ONGOING) {
            return BattleStepResult(working, events)
        }

        // Advance turn pointer to next alive combatant
        var nextIdx = working.currentActorIndex + 1
        while (nextIdx < working.turnOrderQueue.size) {
            val cand = working.findCombatant(working.turnOrderQueue[nextIdx])
            if (cand != null && cand.isAlive) break
            nextIdx++
        }

        if (nextIdx >= working.turnOrderQueue.size) {
            // New Round!
            val nextTurn = working.turnNumber + 1
            // Cycle boss stances if configured
            val cycledEnemies = working.enemies.map { e ->
                val bDef = e.bossId?.let { db.bosses[it] } ?: return@map e
                val phase = aiController.resolveActivePhase(bDef, e) ?: return@map e
                if (phase.stanceCycle.size >= 2 && nextTurn % phase.cycleTurns == 1) {
                    val curIdx = phase.stanceCycle.indexOf(e.bossStance)
                    val nextStance = phase.stanceCycle[(curIdx + 1) % phase.stanceCycle.size]
                    events += BattleVisualEvent.Banner("${e.name} 切换法则姿态：【$nextStance】！")
                    e.copy(bossStance = nextStance)
                } else e
            }
            // Xuanwu aura start-of-turn 8% shield
            val refreshedAllies = if (working.aura == FourSymbolAuraType.NORTH_XUANWU) {
                working.activeAllies.map { a ->
                    if (a.isAlive) CombatCalculator.applyShield(a, a.maxHp, 0.08).first else a
                }
            } else working.activeAllies

            val newOrder = CombatCalculator.computeTurnOrder(refreshedAllies, cycledEnemies)
            working = working.copy(
                turnNumber = nextTurn,
                activeAllies = refreshedAllies,
                enemies = cycledEnemies,
                turnOrderQueue = newOrder,
                currentActorIndex = 0
            )
        } else {
            working = working.copy(currentActorIndex = nextIdx)
        }

        return BattleStepResult(working, events)
    }

    private fun opponentsOf(state: BattleState, actor: BattleCombatant): List<BattleCombatant> =
        if (actor.isAlly) state.enemies else state.activeAllies

    private fun resolveTarget(state: BattleState, actor: BattleCombatant, targetId: CombatantId?): BattleCombatant? {
        val opps = opponentsOf(state, actor).filter { it.isAlive }
        return targetId?.let { id -> opps.firstOrNull { it.id == id } } ?: opps.firstOrNull()
    }

    private fun resolveEnemyTargets(
        state: BattleState,
        actor: BattleCombatant,
        scope: TargetScope,
        targetId: CombatantId?
    ): List<BattleCombatant> {
        val opps = opponentsOf(state, actor).filter { it.isAlive }
        return when (scope) {
            TargetScope.ALL_ENEMIES -> opps
            TargetScope.RANDOM_ENEMIES -> if (opps.isEmpty()) emptyList() else listOf(opps[rng.nextInt(opps.size)])
            else -> listOfNotNull(resolveTarget(state, actor, targetId))
        }
    }

    private fun resolveAllyTargets(
        state: BattleState,
        actor: BattleCombatant,
        scope: TargetScope,
        targetId: CombatantId?
    ): List<BattleCombatant> {
        val allies = if (actor.isAlly) state.activeAllies else state.enemies
        return when (scope) {
            TargetScope.SELF -> listOf(actor)
            TargetScope.ALL_ALLIES -> allies.filter { it.isAlive }
            TargetScope.ALL_ALLIES_INCLUDING_DEAD -> allies
            TargetScope.DEAD_ALLY -> {
                val pool = if (actor.isAlly) state.activeAllies + state.reserveAllies else state.enemies
                listOfNotNull(
                    targetId?.let { id -> pool.firstOrNull { it.id == id && !it.isAlive } }
                        ?: pool.firstOrNull { !it.isAlive }
                )
            }
            else -> listOfNotNull(
                targetId?.let { id -> allies.firstOrNull { it.id == id && it.isAlive } }
                    ?: allies.filter { it.isAlive }.minByOrNull { it.currentHp.toDouble() / it.maxHp.coerceAtLeast(1) }
            )
        }
    }

    private fun addSp(state: BattleState, id: CombatantId, delta: Int): BattleState {
        val c = state.findCombatant(id) ?: return state
        return replaceCombatant(state, c.copy(sp = (c.sp + delta).coerceIn(0, 100)))
    }

    private fun replaceCombatant(state: BattleState, updated: BattleCombatant): BattleState =
        if (updated.isAlly) {
            state.copy(
                activeAllies = state.activeAllies.map { if (it.id == updated.id) updated else it },
                reserveAllies = state.reserveAllies.map { if (it.id == updated.id) updated else it }
            )
        } else {
            state.copy(enemies = state.enemies.map { if (it.id == updated.id) updated else it })
        }
}
