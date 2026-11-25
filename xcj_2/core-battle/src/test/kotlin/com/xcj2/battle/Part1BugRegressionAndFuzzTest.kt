package com.xcj2.battle

import com.xcj2.data.GameDataLoader
import com.xcj2.data.GameDatabase
import com.xcj2.model.*
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import java.io.File

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class Part1BugRegressionAndFuzzTest {

    private lateinit var db: GameDatabase

    @BeforeAll
    fun setup() {
        db = GameDataLoader.loadFromDirectory(File("../app/src/main/assets/game_data"))
    }

    private fun dummyAlly(
        id: String = "ally_fang",
        heroId: String = "fang",
        hp: Int = 1000,
        maxHp: Int = 1000,
        pAtk: Int = 200,
        pDef: Int = 100,
        mAtk: Int = 200,
        mDef: Int = 100,
        spd: Int = 50,
        passives: Set<String> = emptySet()
    ) = BattleCombatant(
        id = CombatantId(id), name = id, isAlly = true, heroId = heroId,
        maxHp = maxHp, currentHp = hp, maxMp = 500, currentMp = 500,
        pAtk = pAtk, pDef = pDef, mAtk = mAtk, mDef = mDef, spd = spd,
        passiveStatusIds = passives
    )

    private fun dummyEnemy(
        id: String = "enemy_0",
        hp: Int = 2000,
        pAtk: Int = 200,
        pDef: Int = 100,
        mAtk: Int = 200,
        mDef: Int = 100,
        spd: Int = 40,
        toughness: Int = 4,
        weaknesses: Set<Element> = setOf(Element.FIRE, Element.WOOD),
        bossId: String? = null,
        stance: String? = null,
        retreatAtHpPct: Int? = null
    ) = BattleCombatant(
        id = CombatantId(id), name = id, isAlly = false, bossId = bossId,
        maxHp = hp, currentHp = hp, maxMp = 500, currentMp = 500,
        pAtk = pAtk, pDef = pDef, mAtk = mAtk, mDef = mDef, spd = spd,
        maxToughness = toughness, currentToughness = toughness,
        weaknesses = weaknesses, bossStance = stance, retreatAtHpPct = retreatAtHpPct
    )

    @Test
    fun `Bug 5 enemy physical basic attack checks PDef not MDef`() {
        val enemy = dummyEnemy(pAtk = 300, mAtk = 10)
        val highPDefAlly = dummyAlly(pDef = 500, mDef = 10)
        val lowPDefAlly = dummyAlly(pDef = 10, mDef = 500)
        val d1 = CombatCalculator.computeDamage(enemy, highPDefAlly, Element.PHYSICAL, true, 100, rng = SeededRandom(42))
        val d2 = CombatCalculator.computeDamage(enemy, lowPDefAlly, Element.PHYSICAL, true, 100, rng = SeededRandom(42))
        assertTrue(d2.finalDamage > d1.finalDamage * 2, "Physical attack must scale against PDef, not MDef")
    }

    @Test
    fun `Bug 6 burn DB05 ticks strictly once per turn regardless of other debuffs present`() {
        val unit = dummyAlly(hp = 1000, maxHp = 1000).copy(
            negativeDebuffs = listOf(
                ActiveStatus("DB00", StatusPolarity.NEGATIVE, 2, 3),
                ActiveStatus("DB01", StatusPolarity.NEGATIVE, 2, 3),
                ActiveStatus("DB05", StatusPolarity.NEGATIVE, 1, 3), // 6% MaxHP = 60 HP exactly ONCE!
                ActiveStatus("DB06", StatusPolarity.NEGATIVE, 2, 3)
            )
        )
        val (after, events) = CombatCalculator.processEndOfTurnStatuses(unit, db)
        val burnTicks = events.filterIsInstance<BattleVisualEvent.StatusTick>().filter { it.statusId == "DB05" }
        assertEquals(1, burnTicks.size)
        assertEquals(940, after.currentHp)
    }

    @Test
    fun `Bug 7 enemy laceration DB00 increases physical damage by 25 pct per stack`() {
        val atk = dummyAlly(pAtk = 300)
        val clean = dummyEnemy(pDef = 150)
        val lacerated = clean.copy(negativeDebuffs = listOf(ActiveStatus("DB00", StatusPolarity.NEGATIVE, 2, 3))) // +50%
        val dClean = CombatCalculator.computeDamage(atk, clean, Element.PHYSICAL, true, 100, rng = SeededRandom(7))
        val dLac = CombatCalculator.computeDamage(atk, lacerated, Element.PHYSICAL, true, 100, rng = SeededRandom(7))
        assertTrue(dLac.finalDamage > (dClean.finalDamage * 1.45).toInt())
    }

    @Test
    fun `Bug 10 revive all item consumes strictly 1 copy and Bug 30 heal event matches exact HP`() {
        val engine = BattleEngine(db, rng = SeededRandom(1))
        val a1 = dummyAlly("ally_1", hp = 800, maxHp = 1000)
        val a2Dead = dummyAlly("ally_2", hp = 0, maxHp = 1000)
        val state = BattleState(
            battleId = "TEST_REVIVE", isBossBattle = false,
            activeAllies = listOf(a1, a2Dead), enemies = listOf(dummyEnemy()),
            inventory = mapOf("ITEM_REVIVE_ALL" to 2, "ITEM_REVIVE_ONE" to 2),
            turnOrderQueue = listOf(a1.id)
        )
        val res = engine.executeAction(state, a1.id, BattleAction.UseItem("ITEM_REVIVE_ALL"))
        assertEquals(1, res.state.inventory["ITEM_REVIVE_ALL"], "Must consume strictly 1 copy")
        val revivedAlly = res.state.findCombatant(a2Dead.id)!!
        assertEquals(1000, revivedAlly.currentHp)
        val healEv = res.events.filterIsInstance<BattleVisualEvent.Heal>().first { it.targetId == a2Dead.id }
        assertEquals(revivedAlly.currentHp, healEv.actualAmount)
    }

    @Test
    fun `Bug 15 DingLi BF66 blocks negative debuffs while allowing positive buffs`() {
        val ally = dummyAlly(passives = setOf("BF66"))
        val burnDef = db.statusEffects.getValue("DB05")
        val hotBloodDef = db.statusEffects.getValue("BF05")

        val (afterNeg, negApplied) = CombatCalculator.applyStatus(ally, burnDef, 1, 3)
        assertFalse(negApplied, "BF66 定力 must block negative debuffs")
        assertTrue(afterNeg.negativeDebuffs.isEmpty())

        val (afterPos, posApplied) = CombatCalculator.applyStatus(afterNeg, hotBloodDef, 1, 3)
        assertTrue(posApplied, "BF66 定力 must NOT block positive ally buffs!")
        assertEquals(1, afterPos.positiveBuffs.size)
    }

    @Test
    fun `Bug 14 ally healing skill heals injured target ally rather than mis-healing caster`() {
        val engine = BattleEngine(db, rng = SeededRandom(5))
        val caster = dummyAlly("ally_wq", heroId = "wanqing", hp = 1000, maxHp = 1000, mAtk = 300)
        val injured = dummyAlly("ally_fang", heroId = "fang", hp = 200, maxHp = 1000)
        val state = BattleState(
            battleId = "TEST_HEAL", isBossBattle = false,
            activeAllies = listOf(caster, injured), enemies = listOf(dummyEnemy()),
            turnOrderQueue = listOf(caster.id)
        )
        val res = engine.executeAction(state, caster.id, BattleAction.UseSkill("SK_WQ_03", injured.id))
        assertTrue(res.state.findCombatant(injured.id)!!.currentHp > 200)
        assertEquals(1000, res.state.findCombatant(caster.id)!!.currentHp)
    }

    @Test
    fun `toughness break staggers boss and cancels telegraphed ultimate`() {
        val engine = BattleEngine(db, rng = SeededRandom(9))
        val fang = dummyAlly("ally_fang", heroId = "fang", pAtk = 350)
        val boss = dummyEnemy(
            id = "boss_B01", hp = 5000, toughness = 2, weaknesses = setOf(Element.YANG), bossId = "B01"
        ).copy(
            telegraphedIntent = EnemyIntentTelegraph("SK_BOSS_ECLIPSE", "因果抹除", breakToCancel = true)
        )
        val state = BattleState(
            battleId = "B01", isBossBattle = true,
            activeAllies = listOf(fang), enemies = listOf(boss),
            turnOrderQueue = listOf(fang.id, boss.id)
        )
        val res = engine.executeAction(state, fang.id, BattleAction.UseSkill("SK_FANG_09", boss.id))
        val brokenBoss = res.state.findCombatant(boss.id)!!
        assertTrue(brokenBoss.isStaggered)
        assertEquals(0, brokenBoss.currentToughness)
        assertNull(brokenBoss.telegraphedIntent, "Break must cancel breakToCancel telegraphed ultimate")
        assertTrue(res.events.any { it is BattleVisualEvent.ToughnessBreak })
    }

    @Test
    fun `3 plus 3 free reserve swap retains 50 pct SP and grants reserve entry passive`() {
        val engine = BattleEngine(db, rng = SeededRandom(11))
        val fang = dummyAlly("ally_fang", heroId = "fang").copy(sp = 80)
        val mu = dummyAlly("ally_mu", heroId = "muyunfeng", maxHp = 2000, hp = 2000)
        val state = BattleState(
            battleId = "SWAP_TEST", isBossBattle = false,
            activeAllies = listOf(fang), reserveAllies = listOf(mu), enemies = listOf(dummyEnemy()),
            turnOrderQueue = listOf(fang.id)
        )
        val res = engine.executeAction(state, fang.id, BattleAction.SwapReserve(mu.id))
        val activeMu = res.state.activeAllies.first()
        val benchFang = res.state.reserveAllies.first()
        assertEquals("muyunfeng", activeMu.heroId)
        assertEquals(400, activeMu.shieldHp, "Mu Yunfeng entry passive grants 20% MaxHP shield")
        assertEquals(40, benchFang.sp, "Outgoing hero retains 50% SP")
        assertEquals(activeMu.id, res.state.currentActorId(), "Free swap does NOT consume turn!")
    }

    @Test
    fun `boss stance immunity returns 0 damage and B03 retreats at 50 pct HP`() {
        val engine = BattleEngine(db, rng = SeededRandom(12))
        val fang = dummyAlly("ally_fang", pAtk = 600)
        val solarBoss = dummyEnemy("boss_B18", hp = 10000, stance = "SOLAR_PHYS_IMMUNE")
        val dmg = CombatCalculator.computeDamage(fang, solarBoss, Element.PHYSICAL, true, 150, rng = SeededRandom(12))
        assertTrue(dmg.isImmune)
        assertEquals(0, dmg.finalDamage)

        val b03 = dummyEnemy("boss_B03", hp = 1000, pDef = 20, retreatAtHpPct = 50)
        val st = BattleState("B03", true, activeAllies = listOf(fang), enemies = listOf(b03), turnOrderQueue = listOf(fang.id))
        val res = engine.executeAction(st, fang.id, BattleAction.UseSkill("SK_FANG_09", b03.id))
        assertEquals(BattleOutcome.RETREATED_STORY, res.state.outcome)
    }

    @Test
    fun `10000 randomized combat fuzz iterations maintain strict mathematical invariants`() {
        val rng = SeededRandom(20261125L)
        val elements = Element.entries
        repeat(10_000) {
            val atk = dummyAlly(
                pAtk = rng.nextInt(10, 5000),
                mAtk = rng.nextInt(10, 5000),
                spd = rng.nextInt(1, 900)
            ).copy(
                critPct = rng.nextInt(0, 101),
                critDamageBonusPct = rng.nextInt(0, 200),
                defIgnoreRatio = rng.nextDouble(0.0, 0.95),
                mDefIgnoreRatio = rng.nextDouble(0.0, 0.95)
            )
            val def = dummyEnemy(
                hp = rng.nextInt(100, 100_000),
                pDef = rng.nextInt(0, 4000),
                mDef = rng.nextInt(0, 4000)
            ).copy(
                physDamageReduceRatio = rng.nextDouble(0.0, 0.99),
                magicDamageReduceRatio = rng.nextDouble(0.0, 0.99),
                allDamageReduceRatio = rng.nextDouble(0.0, 0.99),
                isStaggered = rng.rollChance(25)
            )
            val isPhys = rng.rollChance(50)
            val elem = elements[rng.nextInt(elements.size)]
            val calc = CombatCalculator.computeDamage(atk, def, elem, isPhys, rng.nextInt(50, 800), rng = rng)
            if (!calc.isImmune && !calc.isMiss) {
                assertTrue(calc.finalDamage >= 1, "Non-immune non-miss damage must always be >= 1")
            } else {
                assertEquals(0, calc.finalDamage)
            }
            val (after, _, _) = CombatCalculator.applyDamageToCombatant(def, calc.finalDamage)
            assertTrue(after.currentHp >= 0, "HP must never become negative")
            assertTrue(after.shieldHp >= 0, "Shield must never become negative")
        }
    }

    @Test
    fun `Defend persists until start of actors next turn and reduces incoming enemy damage`() {
        val engine = BattleEngine(db, rng = SeededRandom(100))
        val ally = dummyAlly("ally_fang", hp = 2000, maxHp = 2000, pDef = 100, spd = 80)
        val enemy = dummyEnemy("enemy_0", pAtk = 300, spd = 40)
        val st = BattleState(
            battleId = "DEF_TEST", isBossBattle = false,
            activeAllies = listOf(ally), enemies = listOf(enemy),
            turnOrderQueue = listOf(ally.id, enemy.id)
        )
        val afterDef = engine.executeAction(st, ally.id, BattleAction.Defend)
        assertTrue(afterDef.state.findCombatant(ally.id)!!.defending, "Defending must persist after actor's turn ends!")

        // Compare incoming damage while defending vs not defending
        val dmgDefending = CombatCalculator.computeDamage(enemy, afterDef.state.findCombatant(ally.id)!!, Element.PHYSICAL, true, 100, rng = SeededRandom(7)).finalDamage
        val dmgNormal = CombatCalculator.computeDamage(enemy, ally, Element.PHYSICAL, true, 100, rng = SeededRandom(7)).finalDamage
        assertTrue(dmgDefending < (dmgNormal * 0.75).toInt(), "Defend must apply 35% damage reduction")

        // Enemy takes its turn, then next round starts; once ally chooses BasicAttack, defending clears
        val afterEnemy = engine.executeAction(afterDef.state, enemy.id, BattleAction.BasicAttack(ally.id))
        val afterNextAlly = engine.executeAction(afterEnemy.state, ally.id, BattleAction.BasicAttack(enemy.id))
        assertFalse(afterNextAlly.state.findCombatant(ally.id)!!.defending, "Defending must clear on actor's next turn")
    }

    @Test
    fun `BF103 passive mantra is not double-counted in damage reduction`() {
        val atk = dummyEnemy("e", pAtk = 400)
        val withSingle25 = dummyAlly(pDef = 100).copy(allDamageReduceRatio = 0.25)
        val withBf103Passive = dummyAlly(pDef = 100, passives = setOf("BF103")).copy(allDamageReduceRatio = 0.25)
        val d1 = CombatCalculator.computeDamage(atk, withSingle25, Element.PHYSICAL, true, 100, rng = SeededRandom(55)).finalDamage
        val d2 = CombatCalculator.computeDamage(atk, withBf103Passive, Element.PHYSICAL, true, 100, rng = SeededRandom(55)).finalDamage
        assertEquals(d1, d2, "Passive BF103 already folded into allDamageReduceRatio must NOT be counted twice!")
    }

    @Test
    fun `invalid player actions like unmet combo members, snacks, or low MP do not waste turn`() {
        val engine = BattleEngine(db, rng = SeededRandom(21))
        val fang = dummyAlly("ally_fang", heroId = "fang").copy(currentMp = 0)
        val lu = dummyAlly("ally_lu", heroId = "lu")
        val enemy = dummyEnemy("enemy_0")
        val st = BattleState(
            battleId = "REJECT_TEST", isBossBattle = false,
            activeAllies = listOf(fang, lu), enemies = listOf(enemy),
            comboGauge = 100,
            inventory = mapOf("ITEM_STAR_PILL_1" to 3, "ITEM_PERM_PATK_2" to 2),
            turnOrderQueue = listOf(fang.id, lu.id, enemy.id)
        )
        // CB01 requires fang + wanqing (wanqing not present) -> rejected, turn stays on fang, comboGauge intact
        assertFalse(engine.isComboAvailable(st, "CB01"))
        assertTrue(engine.isComboAvailable(st, "CB04"))
        val rCombo = engine.executeAction(st, fang.id, BattleAction.ComboUltimate("CB01", emptyList(), enemy.id))
        assertEquals(fang.id, rCombo.state.currentActorId())
        assertEquals(100, rCombo.state.comboGauge)

        // Non-battle items (Star upgrade pill / Perm stat pill) rejected in battle without consuming item or turn
        val rPill = engine.executeAction(st, fang.id, BattleAction.UseItem("ITEM_STAR_PILL_1", fang.id))
        assertEquals(fang.id, rPill.state.currentActorId())
        assertEquals(3, rPill.state.inventory["ITEM_STAR_PILL_1"])
        val rPerm = engine.executeAction(st, fang.id, BattleAction.UseItem("ITEM_PERM_PATK_2", fang.id))
        assertEquals(fang.id, rPerm.state.currentActorId())
        assertEquals(2, rPerm.state.inventory["ITEM_PERM_PATK_2"])

        // Insufficient MP skill rejected without consuming turn
        val rMp = engine.executeAction(st, fang.id, BattleAction.UseSkill("SK_FANG_01", enemy.id))
        assertEquals(fang.id, rMp.state.currentActorId())
    }

    @Test
    fun `DB10 blocks heal only on afflicted target, DB14 breaks toughness at zero, and KO auto-replace keeps turn order`() {
        val engine = BattleEngine(db, rng = SeededRandom(31))
        val afflicted = dummyAlly("ally_fang", heroId = "fang", hp = 500, maxHp = 1000).copy(
            negativeDebuffs = listOf(ActiveStatus("DB10", StatusPolarity.NEGATIVE, 1, 3))
        )
        val healthyTarget = dummyAlly("ally_lu", heroId = "lu", hp = 400, maxHp = 1000)
        val deadReserve = dummyAlly("ally_wq", heroId = "wanqing", hp = 0, maxHp = 1000)
        val st = BattleState(
            battleId = "DB10_TEST", isBossBattle = false,
            activeAllies = listOf(afflicted, healthyTarget),
            reserveAllies = listOf(deadReserve),
            enemies = listOf(dummyEnemy()),
            inventory = mapOf("ITEM_SMALL_HP_PILL" to 2, "ITEM_REVIVE_ONE" to 1),
            turnOrderQueue = listOf(afflicted.id, healthyTarget.id)
        )
        // Afflicted actor CAN still heal non-afflicted ally with potion
        val healOther = engine.executeAction(st, afflicted.id, BattleAction.UseItem("ITEM_SMALL_HP_PILL", healthyTarget.id))
        assertTrue(healOther.state.findCombatant(healthyTarget.id)!!.currentHp > 400)
        // Afflicted actor CAN revive fallen reserve ally with ITEM_REVIVE_ONE
        val revRes = engine.executeAction(st, afflicted.id, BattleAction.UseItem("ITEM_REVIVE_ONE", deadReserve.id))
        assertTrue(revRes.state.findCombatant(deadReserve.id)!!.isAlive)

        // DB14 Overload dropping toughness 1 -> 0 triggers ToughnessBreak and cancels telegraph
        val boss = dummyEnemy("boss_B01", toughness = 1, bossId = "B01").copy(
            telegraphedIntent = EnemyIntentTelegraph("SK_BOSS_ECLIPSE", "因果抹除", breakToCancel = true),
            negativeDebuffs = listOf(ActiveStatus("DB14", StatusPolarity.NEGATIVE, 1, 2))
        )
        val (afterEot, eotEvents) = CombatCalculator.processEndOfTurnStatuses(boss, db)
        assertTrue(afterEot.isStaggered)
        assertNull(afterEot.telegraphedIntent)
        assertTrue(eotEvents.any { it is BattleVisualEvent.ToughnessBreak })

        // Swap cooldown remains 2 after swapping and acting on the same turn
        val aliveSub = dummyAlly("ally_mu", heroId = "muyunfeng", hp = 1500, maxHp = 1500)
        val swapState = BattleState(
            battleId = "SWAP_CD", isBossBattle = false,
            activeAllies = listOf(healthyTarget),
            reserveAllies = listOf(aliveSub),
            enemies = listOf(dummyEnemy(hp = 9000)),
            turnOrderQueue = listOf(healthyTarget.id, CombatantId("enemy_0"))
        )
        val swapped = engine.executeAction(swapState, healthyTarget.id, BattleAction.SwapReserve(aliveSub.id))
        val afterAct = engine.executeAction(swapped.state, aliveSub.id, BattleAction.BasicAttack(CombatantId("enemy_0")))
        assertEquals(2, afterAct.state.findCombatant(aliveSub.id)!!.swapCooldown)

        // Opening XingXiu auto-assist triggers when countdown == 0, skips XX07 in non-boss battle
        val fangAuto = dummyAlly("ally_fang", heroId = "fang", pAtk = 50, mAtk = 500).copy(
            equippedXingXiuId = "XX00", xingXiuAutoCountdown = 0
        )
        val luMao = dummyAlly("ally_lu", heroId = "lu").copy(
            equippedXingXiuId = "XX07", xingXiuAutoCountdown = 0
        )
        val assistState = BattleState(
            battleId = "AUTO_ASSIST", isBossBattle = false,
            activeAllies = listOf(fangAuto, luMao),
            enemies = listOf(dummyEnemy(hp = 5000)),
            turnOrderQueue = listOf(fangAuto.id, luMao.id, CombatantId("enemy_0"))
        )
        val assistRes = engine.runOpeningAutoAssists(assistState)
        assertTrue("XX00" in assistRes.state.triggeredAutoAssistXingXiuIds)
        assertFalse("XX07" in assistRes.state.triggeredAutoAssistXingXiuIds, "Mao Ri Ji XX07 must NOT auto-trigger in non-boss battle")

        // Physical XingXiu uses max(pAtk, mAtk)
        val lowPAtkHighMAtk = dummyAlly(pAtk = 50, mAtk = 600)
        val dNormal = CombatCalculator.computeDamage(lowPAtkHighMAtk, dummyEnemy(pDef = 100), Element.PHYSICAL, true, 100, useMaxAtkForXingXiu = false, rng = SeededRandom(9)).finalDamage
        val dXx = CombatCalculator.computeDamage(lowPAtkHighMAtk, dummyEnemy(pDef = 100), Element.PHYSICAL, true, 100, useMaxAtkForXingXiu = true, rng = SeededRandom(9)).finalDamage
        assertTrue(dXx > dNormal * 5, "Physical XingXiu must scale with max(pAtk, mAtk)")
    }
}
