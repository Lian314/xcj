package com.xcj2.battle

import com.xcj2.model.*
import kotlin.random.Random

class SeededRandom(seed: Long = 123456789L) {
    private val rng = Random(seed)
    fun nextInt(until: Int): Int = rng.nextInt(until)
    fun nextInt(from: Int, until: Int): Int = rng.nextInt(from, until)
    fun nextDouble(): Double = rng.nextDouble()
    fun nextDouble(from: Double, until: Double): Double = from + rng.nextDouble() * (until - from)
    fun rollChance(pct: Int): Boolean = when {
        pct <= 0 -> false
        pct >= 100 -> true
        else -> rng.nextInt(100) < pct
    }
}

data class EnemyIntentTelegraph(
    val skillId: String,
    val skillName: String,
    val breakToCancel: Boolean
)

data class BattleCombatant(
    val id: CombatantId,
    val name: String,
    val isAlly: Boolean,
    val heroId: String? = null,
    val bossId: String? = null,
    val enemyId: String? = null,
    val spriteId: String = "",
    val level: Int = 1,
    val maxHp: Int,
    val currentHp: Int,
    val maxMp: Int,
    val currentMp: Int,
    val shieldHp: Int = 0,
    val sp: Int = 0, // XingXiu rage 0..100
    val pAtk: Int,
    val pDef: Int,
    val mAtk: Int,
    val mDef: Int,
    val spd: Int,
    val critPct: Int = 20,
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
    val passiveStatusIds: Set<String> = emptySet(),
    val positiveBuffs: List<ActiveStatus> = emptyList(),
    val negativeDebuffs: List<ActiveStatus> = emptyList(),
    val maxToughness: Int = 0,
    val currentToughness: Int = 0,
    val isStaggered: Boolean = false,
    val weaknesses: Set<Element> = emptySet(),
    val tempWeaknesses: Set<Element> = emptySet(),
    val immunities: Set<Element> = emptySet(),
    val defending: Boolean = false,
    val swapCooldown: Int = 0,
    val hasSwappedThisTurn: Boolean = false,
    val equippedXingXiuId: String? = null,
    val xingXiuAp: Int = 100,
    val xingXiuAutoCountdown: Int = 2,
    val yinYangStance: String = "YANG", // Su Jianwei stance
    val bossPhaseIndex: Int = 1,
    val bossStance: String? = null,
    val retreatAtHpPct: Int? = null,
    val telegraphedIntent: EnemyIntentTelegraph? = null,
    val gutsUsed: Boolean = false,
    val skillIds: List<String> = emptyList()
) {
    val isAlive: Boolean get() = currentHp > 0
    val allWeaknesses: Set<Element> get() = weaknesses + tempWeaknesses

    fun hasPositive(statusId: String): Boolean =
        statusId in passiveStatusIds || positiveBuffs.any { it.statusId == statusId }

    fun hasNegative(statusId: String): Boolean =
        negativeDebuffs.any { it.statusId == statusId }

    fun negativeStacks(statusId: String): Int =
        negativeDebuffs.firstOrNull { it.statusId == statusId }?.stacks ?: 0

    fun totalNegativeStacks(): Int = negativeDebuffs.sumOf { it.stacks }

    fun canManualSummonXingXiu(): Boolean {
        if (equippedXingXiuId == null || !isAlive || hasNegative("DB11")) return false
        val hpPct = (currentHp * 100) / maxHp.coerceAtLeast(1)
        return sp >= 100 || hpPct <= sp
    }
}

enum class BattleOutcome {
    ONGOING,
    VICTORY,
    DEFEAT,
    ESCAPED,
    RETREATED_STORY
}

data class BattleState(
    val battleId: String,
    val isBossBattle: Boolean,
    val allowFlee: Boolean = true,
    val turnNumber: Int = 1,
    val activeAllies: List<BattleCombatant>,
    val reserveAllies: List<BattleCombatant> = emptyList(),
    val enemies: List<BattleCombatant>,
    val comboGauge: Int = 0, // 0..100
    val aura: FourSymbolAuraType = FourSymbolAuraType.NONE,
    val inventory: Map<String, Int> = emptyMap(),
    val turnOrderQueue: List<CombatantId> = emptyList(),
    val currentActorIndex: Int = 0,
    val outcome: BattleOutcome = BattleOutcome.ONGOING,
    val ownedXingXiuCount: Int = 0,
    val triggeredAutoAssistXingXiuIds: Set<String> = emptySet(),
    val expRewardTotal: Int = 0,
    val goldRewardTotal: Int = 0,
    val starStoneRewardTotal: Int = 0,
    val pendingDrops: List<ItemStack> = emptyList()
) {
    fun findCombatant(id: CombatantId): BattleCombatant? =
        activeAllies.firstOrNull { it.id == id }
            ?: enemies.firstOrNull { it.id == id }
            ?: reserveAllies.firstOrNull { it.id == id }

    fun currentActorId(): CombatantId? =
        turnOrderQueue.getOrNull(currentActorIndex)
}

sealed interface BattleAction {
    data class BasicAttack(val targetId: CombatantId) : BattleAction
    data class UseSkill(val skillId: String, val targetId: CombatantId? = null) : BattleAction
    data class SummonXingXiu(val targetId: CombatantId? = null) : BattleAction
    data class ComboUltimate(val comboSkillId: String, val partnerIds: List<CombatantId>, val targetId: CombatantId? = null) : BattleAction
    data class UseItem(val itemId: String, val targetId: CombatantId? = null) : BattleAction
    data class SwapReserve(val reserveId: CombatantId) : BattleAction
    data object Defend : BattleAction
    data object Flee : BattleAction
}

sealed interface BattleVisualEvent {
    data class Banner(val text: String) : BattleVisualEvent
    data class ActionStarted(val actorId: CombatantId, val actorName: String, val label: String) : BattleVisualEvent
    data class Damage(
        val attackerId: CombatantId,
        val targetId: CombatantId,
        val amount: Int,
        val shieldAbsorbed: Int,
        val element: Element,
        val isCrit: Boolean,
        val isImmune: Boolean,
        val isMiss: Boolean,
        val isWeakness: Boolean
    ) : BattleVisualEvent
    data class Heal(val targetId: CombatantId, val actualAmount: Int, val mpAmount: Int = 0, val revived: Boolean = false) : BattleVisualEvent
    data class ShieldGain(val targetId: CombatantId, val shieldHp: Int) : BattleVisualEvent
    data class StatusApplied(val targetId: CombatantId, val statusId: String, val statusName: String, val blocked: Boolean = false) : BattleVisualEvent
    data class StatusTick(val targetId: CombatantId, val statusId: String, val hpDelta: Int, val mpDelta: Int = 0) : BattleVisualEvent
    data class ToughnessBreak(val targetId: CombatantId, val targetName: String, val hitstopMs: Int = 80) : BattleVisualEvent
    data class CounterAttack(val counterId: CombatantId, val targetId: CombatantId) : BattleVisualEvent
    data class SwapPerformed(val outId: CombatantId, val inId: CombatantId, val entryNote: String) : BattleVisualEvent
    data class TelegraphAnnounced(val enemyId: CombatantId, val skillName: String) : BattleVisualEvent
    data class PhaseChanged(val bossId: CombatantId, val newPhase: Int, val eventId: String?) : BattleVisualEvent
    data class BattleEnded(val outcome: BattleOutcome, val summary: String) : BattleVisualEvent
}

data class BattleStepResult(
    val state: BattleState,
    val events: List<BattleVisualEvent>
)
