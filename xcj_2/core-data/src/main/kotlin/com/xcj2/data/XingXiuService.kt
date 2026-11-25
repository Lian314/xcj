package com.xcj2.data

import com.xcj2.model.*
import kotlin.random.Random

/**
 * 28-XingXiu management & Four-Symbol Aura resonance (completely fixes Part 1 Bug #3 ID>=3 crash).
 */
object XingXiuService {
    data class FeedResult(
        val success: Boolean,
        val newState: WorldState,
        val message: String,
        val quip: String? = null
    )

    fun evaluateFourSymbolAura(state: WorldState, db: GameDatabase): FourSymbolAuraType {
        val equippedPalaces = state.activePartyIds.mapNotNull { heroId ->
            val xxId = state.heroes[heroId]?.equippedXingXiuId ?: return@mapNotNull null
            db.xingXiu[xxId]?.palace
        }
        if (equippedPalaces.size < 3) return FourSymbolAuraType.NONE
        val distinct = equippedPalaces.toSet()
        return when {
            distinct.size == 1 -> when (distinct.first()) {
                Palace.EAST_QINGLONG -> FourSymbolAuraType.EAST_QINGLONG
                Palace.WEST_BAIHU -> FourSymbolAuraType.WEST_BAIHU
                Palace.SOUTH_ZHUQUE -> FourSymbolAuraType.SOUTH_ZHUQUE
                Palace.NORTH_XUANWU -> FourSymbolAuraType.NORTH_XUANWU
            }
            distinct.size >= 3 -> FourSymbolAuraType.ZHOUTIAN_MIXED
            else -> FourSymbolAuraType.NONE
        }
    }

    fun apPowerMultiplier(ap: Int): Double = when {
        ap >= 70 -> 1.15
        ap >= 30 -> 1.00
        else -> 0.90
    }

    fun nextAutoAssistCountdown(ap: Int, rng: Random = Random.Default): Int = when {
        ap >= 90 -> rng.nextInt(1, 3)
        ap >= 70 -> rng.nextInt(3, 6)
        ap >= 40 -> rng.nextInt(6, 9)
        else -> rng.nextInt(8, 12)
    }

    fun consumePostBattleAp(
        state: WorldState,
        db: GameDatabase,
        triggeredXingXiuIds: Set<String> = emptySet(),
        rng: Random = Random.Default
    ): WorldState {
        val updated = state.ownedXingXiu.toMutableMap()
        for (heroId in state.activePartyIds) {
            val xxId = state.heroes[heroId]?.equippedXingXiuId ?: continue
            val def = db.xingXiu[xxId] ?: continue
            val rt = updated[xxId] ?: continue
            val nextAp = (rt.ap - def.apCostPerBattle).coerceAtLeast(0)
            val nextCountdown = if (xxId in triggeredXingXiuIds) {
                nextAutoAssistCountdown(nextAp, rng)
            } else {
                (rt.autoTriggerCountdown - 1).coerceAtLeast(0)
            }
            updated[xxId] = rt.copy(ap = nextAp, autoTriggerCountdown = nextCountdown)
        }
        return state.copy(ownedXingXiu = updated)
    }

    /**
     * Feed snack or star-upgrade pill to ANY of the 28 XingXiu by strong-typed XingXiuId.
     * Fixes Part 1 Bug #3 where feeding XingXiu ID >= 3 indexed hero array out of bounds.
     */
    fun feedItem(
        state: WorldState,
        xingXiuId: XingXiuId,
        itemId: ItemId,
        db: GameDatabase
    ): FeedResult {
        val def = db.xingXiu[xingXiuId.value]
            ?: return FeedResult(false, state, "未知星宿：${xingXiuId.value}")
        val runtime = state.ownedXingXiu[xingXiuId.value]
            ?: return FeedResult(false, state, "尚未收服 ${def.name}")
        val item = db.consumables[itemId.value]
            ?: return FeedResult(false, state, "无效道具：${itemId.value}")

        val (ok, nextInv) = InventoryManager.consumeOnce(state.inventory, itemId.value, 1)
        if (!ok) return FeedResult(false, state, "背包中没有 ${item.name}")

        val isFav = itemId.value in def.favoriteSnacks
        val apGain = if (item.xingXiuApRestore > 0) {
            if (isFav) (item.xingXiuApRestore * 1.5).toInt() else item.xingXiuApRestore
        } else 0
        val nextAp = (runtime.ap + apGain).coerceIn(0, 100)
        val nextLv = if (item.xingXiuUpgradeToLevel > runtime.level) {
            item.xingXiuUpgradeToLevel.coerceIn(1, 4)
        } else runtime.level
        val affectionGain = if (isFav) 15 else 5

        val updatedRt = runtime.copy(
            level = nextLv,
            ap = nextAp,
            affection = (runtime.affection + affectionGain).coerceAtMost(100)
        )
        val quip = def.snackQuips[itemId.value]
            ?: if (isFav) "${def.name}开心极了：“这玩意儿比星宿宫的干粮好吃多了！”" else null

        val msg = buildString {
            append("向 ${def.name} 投喂了 ${item.name}")
            if (apGain > 0) append("，活跃度 AP→$nextAp")
            if (nextLv > runtime.level) append("，星宿升至 Lv.$nextLv（解锁新真言！）")
        }

        return FeedResult(
            success = true,
            newState = state.copy(
                inventory = nextInv,
                ownedXingXiu = state.ownedXingXiu + (xingXiuId.value to updatedRt)
            ),
            message = msg,
            quip = quip
        )
    }

    fun unlockedMantras(state: WorldState, db: GameDatabase): List<String> {
        val result = linkedSetOf<String>()
        for ((xxId, rt) in state.ownedXingXiu) {
            val def = db.xingXiu[xxId] ?: continue
            def.mantraIds.take(rt.level.coerceIn(1, 4)).forEach { result += it }
        }
        return result.toList()
    }
}
