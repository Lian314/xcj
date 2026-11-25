package com.xcj2.data

import com.xcj2.model.*
import kotlin.math.max
import kotlin.random.Random

/**
 * Transactional inventory operations (eliminates Part 1 Bug #10 double consumption).
 */
object InventoryManager {
    fun count(inventory: Map<String, Int>, itemId: String): Int =
        (inventory[itemId] ?: 0).coerceAtLeast(0)

    fun add(inventory: Map<String, Int>, itemId: String, qty: Int): Map<String, Int> {
        if (qty <= 0) return inventory
        val next = inventory.toMutableMap()
        next[itemId] = count(inventory, itemId) + qty
        return next
    }

    fun consumeOnce(inventory: Map<String, Int>, itemId: String, qty: Int = 1): Pair<Boolean, Map<String, Int>> {
        if (qty <= 0) return true to inventory
        val have = count(inventory, itemId)
        if (have < qty) return false to inventory
        val next = inventory.toMutableMap()
        val remain = have - qty
        if (remain == 0) next.remove(itemId) else next[itemId] = remain
        return true to next
    }

    fun isBattleUsable(item: ConsumableDefinition): Boolean =
        item.hpFlat > 0 || item.hpPct > 0 || item.mpFlat > 0 || item.mpPct > 0 ||
            item.revive || item.cleanse || item.dispelEnemy || item.breakAllAmount > 0 || item.comboGain > 0

    fun isXingXiuFeedable(item: ConsumableDefinition): Boolean =
        item.xingXiuApRestore > 0 || item.xingXiuUpgradeToLevel > 0

    fun usePermanentStatPill(
        state: WorldState,
        heroId: String,
        itemId: String,
        db: GameDatabase
    ): WorkshopResult {
        val hero = state.heroes[heroId] ?: return WorkshopResult.Failure("角色不存在")
        val def = db.heroes[heroId] ?: return WorkshopResult.Failure("角色定义缺失")
        val item = db.consumables[itemId] ?: return WorkshopResult.Failure("无效道具")
        val statType = item.permStatType
        if (statType.isNullOrBlank() || item.permStatValue <= 0) {
            return WorkshopResult.Failure("${item.name} 不是永久属性丹药")
        }
        val (ok, nextInv) = consumeOnce(state.inventory, itemId, 1)
        if (!ok) return WorkshopResult.Failure("背包中 ${item.name} 数量不足")

        val v = item.permStatValue
        val pb = hero.permanentBonus
        val nextPb = when (statType) {
            "hp" -> pb.copy(hp = pb.hp + v)
            "mp" -> pb.copy(mp = pb.mp + v)
            "pAtk" -> pb.copy(pAtk = pb.pAtk + v)
            "pDef" -> pb.copy(pDef = pb.pDef + v)
            "mAtk" -> pb.copy(mAtk = pb.mAtk + v)
            "mDef" -> pb.copy(mDef = pb.mDef + v)
            "spd" -> pb.copy(spd = pb.spd + v)
            "all" -> pb.copy(
                hp = pb.hp + v * 5,
                mp = pb.mp + v * 2,
                pAtk = pb.pAtk + v,
                pDef = pb.pDef + v,
                mAtk = pb.mAtk + v,
                mDef = pb.mDef + v,
                spd = pb.spd + v
            )
            else -> return WorkshopResult.Failure("不支持的永久属性类型：$statType")
        }
        val upgraded = hero.copy(permanentBonus = nextPb)
        val stats = StatsRecomputer.recompute(def, upgraded, db)
        val clamped = upgraded.copy(
            currentHp = upgraded.currentHp.coerceIn(1, stats.maxHp),
            currentMp = upgraded.currentMp.coerceIn(0, stats.maxMp)
        )
        return WorkshopResult.Success(
            newState = state.copy(
                inventory = nextInv,
                heroes = state.heroes + (heroId to clamped)
            ),
            message = "${def.name} 服用 ${item.name}，属性永久提升！"
        )
    }

    fun equipArmorFromInventory(
        state: WorldState,
        heroId: String,
        pieceId: String,
        db: GameDatabase
    ): WorkshopResult {
        val hero = state.heroes[heroId] ?: return WorkshopResult.Failure("角色不存在")
        val def = db.heroes[heroId] ?: return WorkshopResult.Failure("角色定义缺失")
        val piece = db.armorPieces[pieceId] ?: return WorkshopResult.Failure("防具数据缺失")
        if (hero.level < piece.reqLevel) {
            return WorkshopResult.Failure("等级不足：需要 Lv.${piece.reqLevel}（当前 Lv.${hero.level}）")
        }
        val (ok, consumedInv) = consumeOnce(state.inventory, pieceId, 1)
        if (!ok) return WorkshopResult.Failure("背包中没有 ${piece.name}")

        val eq = hero.equipment
        val prevId = when (piece.slot) {
            ArmorSlot.ARMOR -> eq.armor
            ArmorSlot.BELT -> eq.belt
            ArmorSlot.BOOTS -> eq.boots
            ArmorSlot.NECKLACE -> eq.necklace
            ArmorSlot.RING -> eq.ring
        }
        val nextInv = if (prevId != null) add(consumedInv, prevId, 1) else consumedInv
        val nextEq = when (piece.slot) {
            ArmorSlot.ARMOR -> eq.copy(armor = pieceId)
            ArmorSlot.BELT -> eq.copy(belt = pieceId)
            ArmorSlot.BOOTS -> eq.copy(boots = pieceId)
            ArmorSlot.NECKLACE -> eq.copy(necklace = pieceId)
            ArmorSlot.RING -> eq.copy(ring = pieceId)
        }
        val updated = hero.copy(equipment = nextEq)
        val stats = StatsRecomputer.recompute(def, updated, db)
        val clamped = updated.copy(
            currentHp = updated.currentHp.coerceIn(1, stats.maxHp),
            currentMp = updated.currentMp.coerceIn(0, stats.maxMp)
        )
        return WorkshopResult.Success(
            newState = state.copy(inventory = nextInv, heroes = state.heroes + (heroId to clamped)),
            message = "${def.name} 装备了 ${piece.name}！"
        )
    }
}

sealed interface WorkshopResult {
    data class Success(val newState: WorldState, val message: String, val bonusTriggered: Boolean = false) : WorkshopResult
    data class Failure(val reason: String) : WorkshopResult
}

/**
 * Modern zero-wait Tianji Workshop (completely removes Part 1 1~4 hour paid waiting timers).
 */
object WorkshopEngine {
    const val MAX_WORKSHOP_LEVEL = 8

    fun enhanceCostGold(tier: Int, nextEnhance: Int): Long =
        ((tier + 1) * 120L + nextEnhance * 80L)

    fun enhanceMaterialId(tier: Int): String = when (tier.coerceIn(0, 7)) {
        0, 1 -> "MAT_GOLD_1"
        2, 3 -> "MAT_GOLD_2"
        4, 5 -> "MAT_CHIP_QUARTZ"
        else -> "MAT_STARFIRE_SHARD"
    }

    fun enhanceHeroWeapon(
        state: WorldState,
        heroId: String,
        db: GameDatabase,
        rng: Random = Random.Default
    ): WorkshopResult {
        val hero = state.heroes[heroId] ?: return WorkshopResult.Failure("角色不存在")
        val equipped = hero.equipment.weapon ?: return WorkshopResult.Failure("未装备武器")
        val def = db.weapons[equipped.weaponId] ?: return WorkshopResult.Failure("武器数据缺失")
        if (equipped.enhanceLevel >= 9) return WorkshopResult.Failure("${def.name} 已强化至满级 +9")

        val nextLevel = equipped.enhanceLevel + 1
        val goldCost = enhanceCostGold(def.tier, nextLevel)
        val matId = enhanceMaterialId(def.tier)
        val baseMatQty = (1 + nextLevel / 3)
        // Workshop Lv.3+ gives 10% mat saving, Lv.6+ gives 20% mat saving (guardrailed)
        val saveChance = when {
            state.workshopLevel >= 6 -> 20
            state.workshopLevel >= 3 -> 10
            else -> 0
        }
        val savedMat = saveChance > 0 && rng.nextInt(100) < saveChance
        val actualMatQty = if (savedMat) max(1, baseMatQty - 1) else baseMatQty

        if (state.gold < goldCost) return WorkshopResult.Failure("金钱不足（需要 $goldCost）")
        val (okMat, nextInv) = InventoryManager.consumeOnce(state.inventory, matId, actualMatQty)
        if (!okMat) {
            val matName = db.materials[matId]?.name ?: matId
            return WorkshopResult.Failure("材料不足：需要 $matName ×$actualMatQty")
        }

        val updatedHero = hero.copy(
            equipment = hero.equipment.copy(weapon = equipped.copy(enhanceLevel = nextLevel))
        )
        val newState = state.copy(
            gold = state.gold - goldCost,
            inventory = nextInv,
            heroes = state.heroes + (heroId to updatedHero)
        )
        val plus9Note = if (nextLevel == 9) "，成功激活+9专属特技！" else ""
        val saveNote = if (savedMat) "（工坊省材生效！）" else ""
        return WorkshopResult.Success(
            newState = newState,
            message = "即时强化成功！${def.name} +$nextLevel$plus9Note$saveNote",
            bonusTriggered = savedMat
        )
    }

    fun ascendHeroWeapon(
        state: WorldState,
        heroId: String,
        db: GameDatabase
    ): WorkshopResult {
        val hero = state.heroes[heroId] ?: return WorkshopResult.Failure("角色不存在")
        val equipped = hero.equipment.weapon ?: return WorkshopResult.Failure("未装备武器")
        val def = db.weapons[equipped.weaponId] ?: return WorkshopResult.Failure("武器数据缺失")
        val nextId = def.nextTierWeaponId ?: return WorkshopResult.Failure("${def.name} 已是终阶神兵")
        val nextDef = db.weapons[nextId] ?: return WorkshopResult.Failure("进阶目标数据缺失")
        if (equipped.enhanceLevel < 5) {
            return WorkshopResult.Failure("需先强化至 +5 以上方可进阶（当前 +${equipped.enhanceLevel}）")
        }
        if (nextDef.tier >= 3 && state.workshopLevel < 4) {
            return WorkshopResult.Failure("需要天机工坊达到 Lv.4 解锁现代改装图纸")
        }
        if (nextDef.tier >= 5 && state.workshopLevel < 6) {
            return WorkshopResult.Failure("需要天机工坊达到 Lv.6 解锁秘稀高阶锻造")
        }
        if (nextDef.tier >= 7 && state.workshopLevel < 8) {
            return WorkshopResult.Failure("需要天机工坊达到 Lv.8 解锁终阶神兵锻造")
        }

        val goldCost = (nextDef.tier + 1) * 500L
        val starStoneCost = if (nextDef.tier >= 5) 5 else 1
        if (state.gold < goldCost) return WorkshopResult.Failure("金钱不足（需要 $goldCost）")
        if (state.starStone < starStoneCost) return WorkshopResult.Failure("星石不足（需要 $starStoneCost）")

        val inheritedEnh = WeaponFormulaCalculator.inheritedEnhanceOnAscend(equipped.enhanceLevel)
        val updatedHero = hero.copy(
            equipment = hero.equipment.copy(weapon = EquippedWeapon(nextId, inheritedEnh))
        )
        val newState = state.copy(
            gold = state.gold - goldCost,
            starStone = state.starStone - starStoneCost,
            heroes = state.heroes + (heroId to updatedHero)
        )
        return WorkshopResult.Success(
            newState = newState,
            message = "即时进阶成功！获得 ${nextDef.name} +$inheritedEnh（零等待直出！）"
        )
    }

    fun craftRecipe(
        state: WorldState,
        recipeId: String,
        db: GameDatabase,
        rng: Random = Random.Default
    ): WorkshopResult {
        val recipe = db.recipes[recipeId] ?: return WorkshopResult.Failure("配方不存在")
        if (state.workshopLevel < recipe.reqWorkshopLevel) {
            return WorkshopResult.Failure("工坊等级不足（需要 Lv.${recipe.reqWorkshopLevel}）")
        }
        if (state.gold < recipe.goldCost) return WorkshopResult.Failure("金钱不足")
        if (state.starStone < recipe.starStoneCost) return WorkshopResult.Failure("星石不足")

        var inv = state.inventory
        for (req in recipe.ingredients) {
            val (ok, nextInv) = InventoryManager.consumeOnce(inv, req.itemId, req.qty)
            if (!ok) {
                val name = db.materials[req.itemId]?.name ?: db.consumables[req.itemId]?.name ?: req.itemId
                return WorkshopResult.Failure("材料不足：$name ×${req.qty}")
            }
            inv = nextInv
        }

        val doubleChance = when {
            state.workshopLevel >= 8 -> 30
            state.workshopLevel >= 5 -> 20
            state.workshopLevel >= 2 -> 10
            else -> 0
        }
        val crit = doubleChance > 0 && rng.nextInt(100) < doubleChance
        val outQty = if (crit) recipe.outputQty * 2 else recipe.outputQty
        inv = InventoryManager.add(inv, recipe.outputItemId, outQty)

        val outName = db.consumables[recipe.outputItemId]?.name
            ?: db.materials[recipe.outputItemId]?.name
            ?: db.weapons[recipe.outputItemId]?.name
            ?: recipe.outputItemId

        val newState = state.copy(
            gold = state.gold - recipe.goldCost,
            starStone = state.starStone - recipe.starStoneCost,
            inventory = inv
        )
        return WorkshopResult.Success(
            newState = newState,
            message = "炼制成功！获得 $outName ×$outQty" + if (crit) "（工坊双倍暴击！）" else "",
            bonusTriggered = crit
        )
    }

    fun upgradeWorkshop(state: WorldState): WorkshopResult {
        if (state.workshopLevel >= MAX_WORKSHOP_LEVEL) return WorkshopResult.Failure("天机工坊已满级")
        val nextLv = state.workshopLevel + 1
        val goldCost = nextLv * 400L
        val starStoneCost = nextLv * 2
        if (state.gold < goldCost) return WorkshopResult.Failure("金钱不足（需要 $goldCost）")
        if (state.starStone < starStoneCost) return WorkshopResult.Failure("星石不足（需要 $starStoneCost）")
        return WorkshopResult.Success(
            newState = state.copy(
                workshopLevel = nextLv,
                gold = state.gold - goldCost,
                starStone = state.starStone - starStoneCost
            ),
            message = "天机工坊升级至 Lv.$nextLv！"
        )
    }
}
