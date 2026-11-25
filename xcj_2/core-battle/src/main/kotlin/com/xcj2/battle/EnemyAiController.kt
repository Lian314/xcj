package com.xcj2.battle

import com.xcj2.data.GameDatabase
import com.xcj2.model.BossDefinition
import com.xcj2.model.BossPhase

/**
 * Data-driven Boss Phase Behavior Tree & standard enemy AI (eliminates Part 1 Bug #16 recursive OOB).
 */
class EnemyAiController(private val db: GameDatabase) {

    fun selectAction(
        state: BattleState,
        actor: BattleCombatant,
        rng: SeededRandom
    ): Pair<BattleAction, EnemyIntentTelegraph?> {
        val aliveAllies = state.activeAllies.filter { it.isAlive }
        if (aliveAllies.isEmpty()) return BattleAction.Defend to null

        // If actor had a telegraphed ultimate ready and wasn't staggered/cancelled, fire it now!
        actor.telegraphedIntent?.let { intent ->
            val target = pickTarget(aliveAllies, rng)
            return BattleAction.UseSkill(intent.skillId, target.id) to null
        }

        // Boss phase rules
        val bossDef = actor.bossId?.let { db.bosses[it] }
        if (bossDef != null) {
            val phase = resolveActivePhase(bossDef, actor)
            if (phase != null) {
                for (rule in phase.rules) {
                    if (evaluateRuleCondition(rule.condition, state, actor)) {
                        when (rule.action) {
                            "TELEGRAPH_ULTIMATE" -> {
                                val skId = rule.skillId ?: continue
                                val skName = db.skills[skId]?.name ?: skId
                                // Spend turn charging telegraph (player can Break to cancel!)
                                return BattleAction.Defend to EnemyIntentTelegraph(
                                    skillId = skId,
                                    skillName = skName,
                                    breakToCancel = rule.breakToCancel
                                )
                            }
                            "CAST" -> {
                                val skId = rule.skillId ?: continue
                                if (rng.rollChance(rule.weight)) {
                                    val target = pickTarget(aliveAllies, rng)
                                    return BattleAction.UseSkill(skId, target.id) to null
                                }
                            }
                            "WEIGHTED_POOL" -> {
                                val chosen = pickWeighted(rule.weightedSkills, rng)
                                if (chosen != null && chosen != "BASIC_ATK") {
                                    val target = pickTarget(aliveAllies, rng)
                                    return BattleAction.UseSkill(chosen, target.id) to null
                                }
                                val target = pickTarget(aliveAllies, rng)
                                return BattleAction.BasicAttack(target.id) to null
                            }
                        }
                    }
                }
            }
        }

        // Standard enemy behavior: 45% skill if available & not silenced, else physical basic attack
        val usableSkills = actor.skillIds.filter { db.skills[it] != null }
        val target = pickTarget(aliveAllies, rng)
        return if (usableSkills.isNotEmpty() && !actor.hasNegative("DB09") && rng.rollChance(45)) {
            val chosen = usableSkills[rng.nextInt(usableSkills.size)]
            BattleAction.UseSkill(chosen, target.id) to null
        } else {
            BattleAction.BasicAttack(target.id) to null
        }
    }

    fun resolveActivePhase(bossDef: BossDefinition, actor: BattleCombatant): BossPhase? {
        val hpPct = (actor.currentHp * 100) / actor.maxHp.coerceAtLeast(1)
        return bossDef.phases.firstOrNull { hpPct in it.hpMinPct..it.hpMaxPct }
            ?: bossDef.phases.lastOrNull()
    }

    private fun evaluateRuleCondition(cond: String, state: BattleState, actor: BattleCombatant): Boolean {
        val c = cond.trim()
        return when {
            c == "ALWAYS" -> true
            c == "TURN_MOD_3_EQ_0" -> state.turnNumber % 3 == 0
            c == "TURN_MOD_4_EQ_0" -> state.turnNumber % 4 == 0
            c.startsWith("PLAYER_HAS_BUFFS >=") -> {
                val threshold = c.substringAfter(">=").trim().toIntOrNull() ?: 3
                state.activeAllies.any { it.isAlive && it.positiveBuffs.size >= threshold }
            }
            c.startsWith("HP_BELOW_") -> {
                val threshold = c.removePrefix("HP_BELOW_").toIntOrNull() ?: 50
                (actor.currentHp * 100) / actor.maxHp.coerceAtLeast(1) <= threshold
            }
            else -> false
        }
    }

    private fun pickTarget(aliveAllies: List<BattleCombatant>, rng: SeededRandom): BattleCombatant {
        // Respect taunt (Mu Yunfeng's 不动剑阵)
        val taunters = aliveAllies.filter { it.hasPositive("BF_TAUNT") }
        val pool = if (taunters.isNotEmpty()) taunters else aliveAllies
        return pool[rng.nextInt(pool.size)]
    }

    private fun pickWeighted(pool: Map<String, Int>, rng: SeededRandom): String? {
        val total = pool.values.sum()
        if (total <= 0) return null
        var roll = rng.nextInt(total)
        for ((k, w) in pool) {
            roll -= w
            if (roll < 0) return k
        }
        return pool.keys.firstOrNull()
    }
}
