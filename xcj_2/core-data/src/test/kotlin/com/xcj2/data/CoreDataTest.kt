package com.xcj2.data

import com.xcj2.model.*
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import java.io.File

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CoreDataTest {

    private lateinit var db: GameDatabase

    @BeforeAll
    fun setup() {
        val gameDataDir = File("../app/src/main/assets/game_data")
        assertTrue(gameDataDir.exists(), "game_data dir must exist at ${gameDataDir.absolutePath}")
        db = GameDataLoader.loadFromDirectory(gameDataDir)
    }

    @Test
    fun `weapon formulas match docs tech 06 exact numbers for all 6 weapon types including Guqin Bug 20 fix`() {
        assertEquals(WeaponFormulaCalculator.WeaponAttack(14, 13), WeaponFormulaCalculator.computeAttack(WeaponType.LIGHT_SWORD, 0, 0))
        assertEquals(WeaponFormulaCalculator.WeaponAttack(61, 50), WeaponFormulaCalculator.computeAttack(WeaponType.LIGHT_SWORD, 0, 9))
        assertEquals(WeaponFormulaCalculator.WeaponAttack(1568, 1189), WeaponFormulaCalculator.computeAttack(WeaponType.LIGHT_SWORD, 7, 0))
        assertEquals(WeaponFormulaCalculator.WeaponAttack(1965, 1489), WeaponFormulaCalculator.computeAttack(WeaponType.LIGHT_SWORD, 7, 9))

        // Guqin (fixes Part 1 Bug #20 /5 error -> highest magic attack!)
        assertEquals(WeaponFormulaCalculator.WeaponAttack(13, 14), WeaponFormulaCalculator.computeAttack(WeaponType.GUQIN, 0, 0))
        assertEquals(WeaponFormulaCalculator.WeaponAttack(44, 66), WeaponFormulaCalculator.computeAttack(WeaponType.GUQIN, 0, 9))
        assertEquals(WeaponFormulaCalculator.WeaponAttack(1287, 2143), WeaponFormulaCalculator.computeAttack(WeaponType.GUQIN, 7, 9))

        assertEquals(WeaponFormulaCalculator.WeaponAttack(1473, 1864), WeaponFormulaCalculator.computeAttack(WeaponType.SPIRIT_FAN, 7, 9))
        assertEquals(WeaponFormulaCalculator.WeaponAttack(1211, 1965), WeaponFormulaCalculator.computeAttack(WeaponType.RUNE_DECK, 7, 9))
        assertEquals(WeaponFormulaCalculator.WeaponAttack(2086, 1174), WeaponFormulaCalculator.computeAttack(WeaponType.GREATSWORD, 7, 9))
        assertEquals(WeaponFormulaCalculator.WeaponAttack(1864, 1772), WeaponFormulaCalculator.computeAttack(WeaponType.TWIN_BLADES, 7, 9))
    }

    @Test
    fun `hero growth reaches Lv 120 without short or byte overflow Bug 21`() {
        val fangDef = db.heroes.getValue("fang")
        val init = HeroRuntimeState("fang", level = 1, exp = 0L, unlocked = true)
        val (maxed, gained) = HeroGrowthCalculator.applyExp(init, 50_000_000L)
        assertEquals(120, maxed.level)
        assertEquals(119, gained)
        assertEquals(10, HeroGrowthCalculator.unlockedSkills(fangDef, maxed.level).size)
    }

    @Test
    fun `armor set equip and unequip leaves zero residual stats Bug 11 and caps damage and mp reductions`() {
        val fangDef = db.heroes.getValue("fang")
        val naked = HeroRuntimeState("fang", level = 90, unlocked = true, equipment = EquipmentLoadout())
        val baseStats = StatsRecomputer.recompute(fangDef, naked, db)

        val fullSet = naked.copy(
            equipment = EquipmentLoadout(
                armor = "ARM_SET11_ARMOR",
                belt = "ARM_SET11_BELT",
                boots = "ARM_SET11_BOOTS",
                necklace = "ARM_SET11_NECKLACE",
                ring = "ARM_SET11_RING"
            )
        )
        val gearedStats = StatsRecomputer.recompute(fangDef, fullSet, db)
        assertTrue(gearedStats.maxHp > baseStats.maxHp)
        assertTrue(gearedStats.activeSetBonuses.any { it.contains("5件") })

        // Unequip completely -> must exactly equal naked stats (zero residual!)
        val unequippedStats = StatsRecomputer.recompute(fangDef, fullSet.copy(equipment = EquipmentLoadout()), db)
        assertEquals(baseStats, unequippedStats)

        // Triple BF62 凝炼 stacking must cap at 80% (never 100%+ divide-by-zero!)
        val stackedMp = naked.copy(equippedMantras = listOf("BF62", "BF62", "BF62"))
        val stackedStats = StatsRecomputer.recompute(fangDef, stackedMp, db)
        assertEquals(0.80, stackedStats.mpCostReduceRatio, 1e-6)

        // Multiplicative damage reduction must cap at 75%
        assertEquals(0.75, StatsRecomputer.combineReductions(listOf(0.50, 0.40, 0.35, 0.25)), 1e-6)
    }

    @Test
    fun `feeding all 28 XingXiu including index ge 3 never crashes Bug 3`() {
        var ws = db.createInitialWorldState().copy(
            ownedXingXiu = db.xingXiu.keys.associateWith { XingXiuRuntimeState(it, level = 1, ap = 20) },
            inventory = mapOf("ITEM_CARROT_DRINK" to 30, "ITEM_STAR_PILL_1" to 30)
        )
        for (xxId in db.xingXiu.keys) {
            val res = XingXiuService.feedItem(ws, XingXiuId(xxId), ItemId("ITEM_CARROT_DRINK"), db)
            assertTrue(res.success, "Feeding $xxId should succeed")
            ws = res.newState
            assertTrue(ws.ownedXingXiu.getValue(xxId).ap > 20)
        }
        assertEquals(28, ws.xingXiuCount)
    }

    @Test
    fun `workshop enhances and ascends instantly with floor(enh+1 div 2) inheritance`() {
        var ws = db.createInitialWorldState().copy(
            gold = 100_000L,
            starStone = 50,
            workshopLevel = 4,
            inventory = mapOf("MAT_GOLD_1" to 50)
        )
        repeat(5) {
            val r = WorkshopEngine.enhanceHeroWeapon(ws, "fang", db)
            assertTrue(r is WorkshopResult.Success)
            ws = (r as WorkshopResult.Success).newState
        }
        assertEquals(5, ws.heroes.getValue("fang").equipment.weapon?.enhanceLevel)
        val asc = WorkshopEngine.ascendHeroWeapon(ws, "fang", db)
        assertTrue(asc is WorkshopResult.Success)
        val ascended = (asc as WorkshopResult.Success).newState.heroes.getValue("fang").equipment.weapon!!
        assertEquals("W01", ascended.weaponId)
        assertEquals(3, ascended.enhanceLevel) // floor((5+1)/2) == 3
    }

    @Test
    fun `save codec detects 1-byte tampering via SHA-256 and automatically rolls back to backup`() {
        val ws = db.createInitialWorldState().copy(gold = 9999L, currentRoomId = "S03:R01")
        val env = SaveCodec.encodeEnvelope("SLOT_1", ws, "M04", "老城夜市", 1234L)
        val goodJson = SaveCodec.serializeEnvelope(env)

        // Tamper 1 character in payloadJson
        val tamperedJson = goodJson.replace("9999", "8888")
        assertTrue(SaveCodec.decodePayloadVerified(tamperedJson).isFailure)

        // Rollback to intact backup succeeds transparently!
        val recovered = SaveCodec.decodeWithBackupFallback(tamperedJson, goodJson)
        assertTrue(recovered is SaveCodec.DecodeOutcome.Success)
        val ok = recovered as SaveCodec.DecodeOutcome.Success
        assertTrue(ok.usedBackup)
        assertEquals(9999L, ok.payload.worldState.gold)
        assertEquals("S03:R01", ok.payload.worldState.currentRoomId)
    }

    @Test
    fun `permanent stat pills and armor equip update stats cleanly and battle usability filters snacks`() {
        val fangDef = db.heroes.getValue("fang")
        var ws = db.createInitialWorldState().copy(
            inventory = mapOf(
                "ITEM_PERM_PATK_2" to 1,
                "ARM_SET01_ARMOR" to 1,
                "ITEM_CARROT_DRINK" to 2,
                "ITEM_REVIVE_ONE" to 1
            )
        )
        // Battle usability filter: Star upgrade pills & permanent stat pills must be excluded from battle; snacks with HP/MP & revives allowed
        assertFalse(InventoryManager.isBattleUsable(db.consumables.getValue("ITEM_STAR_PILL_1")))
        assertFalse(InventoryManager.isBattleUsable(db.consumables.getValue("ITEM_PERM_PATK_2")))
        assertTrue(InventoryManager.isBattleUsable(db.consumables.getValue("ITEM_CARROT_DRINK")))
        assertTrue(InventoryManager.isBattleUsable(db.consumables.getValue("ITEM_REVIVE_ONE")))
        assertTrue(InventoryManager.isXingXiuFeedable(db.consumables.getValue("ITEM_STAR_PILL_1")))
        assertTrue(InventoryManager.isXingXiuFeedable(db.consumables.getValue("ITEM_CARROT_DRINK")))

        // Permanent stat pill
        val beforePAtk = StatsRecomputer.recompute(fangDef, ws.heroes.getValue("fang"), db).pAtk
        val pillRes = InventoryManager.usePermanentStatPill(ws, "fang", "ITEM_PERM_PATK_2", db)
        assertTrue(pillRes is WorkshopResult.Success)
        ws = (pillRes as WorkshopResult.Success).newState
        val afterPAtk = StatsRecomputer.recompute(fangDef, ws.heroes.getValue("fang"), db).pAtk
        assertEquals(beforePAtk + 8, afterPAtk)
        assertEquals(0, InventoryManager.count(ws.inventory, "ITEM_PERM_PATK_2"))

        // Level up to meet reqLevel and equip armor piece (old piece returns to bag)
        val highLvFang = ws.heroes.getValue("fang").copy(level = 20)
        ws = ws.copy(heroes = ws.heroes + ("fang" to highLvFang))
        val eqRes = InventoryManager.equipArmorFromInventory(ws, "fang", "ARM_SET01_ARMOR", db)
        assertTrue(eqRes is WorkshopResult.Success)
        val afterEq = (eqRes as WorkshopResult.Success).newState
        assertEquals("ARM_SET01_ARMOR", afterEq.heroes.getValue("fang").equipment.armor)
        assertEquals(1, InventoryManager.count(afterEq.inventory, "ARM_SET00_ARMOR"))

        // Post-battle AP countdown decrement & reset
        val withXx = afterEq.copy(
            ownedXingXiu = mapOf("XX00" to XingXiuRuntimeState("XX00", ap = 95, autoTriggerCountdown = 0)),
            heroes = afterEq.heroes + ("fang" to afterEq.heroes.getValue("fang").copy(equippedXingXiuId = "XX00"))
        )
        val afterBattle = XingXiuService.consumePostBattleAp(withXx, db, triggeredXingXiuIds = setOf("XX00"))
        assertEquals(93, afterBattle.ownedXingXiu.getValue("XX00").ap)
        assertTrue(afterBattle.ownedXingXiu.getValue("XX00").autoTriggerCountdown in 1..2)
    }

    @Test
    fun `out-of-battle healing works for HP, MP, full-party, revive consumables and healing skills with edge cases`() {
        val init = db.createInitialWorldState()
        val fangDef = db.heroes.getValue("fang")
        val luDef = db.heroes.getValue("lu")
        val fangLv25 = init.heroes.getValue("fang").copy(level = 25, unlocked = true)
        val fangStats = StatsRecomputer.recompute(fangDef, fangLv25, db)
        val luLv60 = init.heroes.getValue("lu").copy(level = 60, unlocked = true)
        val luStats = StatsRecomputer.recompute(luDef, luLv60, db)

        // Start with damaged Fang (HP 100, MP 20) and fallen Lu (HP 0, MP 10)
        var ws = init.copy(
            heroes = init.heroes +
                ("fang" to fangLv25.copy(currentHp = 100, currentMp = 20)) +
                ("lu" to luLv60.copy(currentHp = 0, currentMp = 10)),
            inventory = mapOf(
                "ITEM_SMALL_HP_PILL" to 2,
                "ITEM_SMALL_MP_PILL" to 2,
                "ITEM_REVIVE_ONE" to 1,
                "ITEM_FULL_HP_PILL" to 1
            )
        )

        // Edge case: normal HP pill cannot heal a fallen hero
        val failDead = FieldRecoveryService.useRecoveryItem(ws, "lu", "ITEM_SMALL_HP_PILL", db)
        assertTrue(failDead is WorkshopResult.Failure)

        // Revive Lu with ITEM_REVIVE_ONE -> HP becomes 60% maxHp and item consumed once
        val reviveOk = FieldRecoveryService.useRecoveryItem(ws, "lu", "ITEM_REVIVE_ONE", db)
        assertTrue(reviveOk is WorkshopResult.Success)
        ws = (reviveOk as WorkshopResult.Success).newState
        assertEquals((luStats.maxHp * 60) / 100, ws.heroes.getValue("lu").currentHp)
        assertEquals(0, InventoryManager.count(ws.inventory, "ITEM_REVIVE_ONE"))

        // Heal Fang HP with ITEM_SMALL_HP_PILL
        val hpOk = FieldRecoveryService.useRecoveryItem(ws, "fang", "ITEM_SMALL_HP_PILL", db)
        assertTrue(hpOk is WorkshopResult.Success)
        ws = (hpOk as WorkshopResult.Success).newState
        assertTrue(ws.heroes.getValue("fang").currentHp > 100)
        assertEquals(1, InventoryManager.count(ws.inventory, "ITEM_SMALL_HP_PILL"))

        // Restore Fang MP with ITEM_SMALL_MP_PILL
        val mpOk = FieldRecoveryService.useRecoveryItem(ws, "fang", "ITEM_SMALL_MP_PILL", db)
        assertTrue(mpOk is WorkshopResult.Success)
        ws = (mpOk as WorkshopResult.Success).newState
        assertTrue(ws.heroes.getValue("fang").currentMp > 20)

        // Cast Fang's learned ALL_ALLIES heal skill SK_FANG_04 (Lv.20, 32 MP) -> heals both Fang & Lu and deducts 32 MP
        val preCastMp = ws.heroes.getValue("fang").currentMp
        val preLuHp = ws.heroes.getValue("lu").currentHp
        val skillOk = FieldRecoveryService.castFieldHealSkill(ws, "fang", "lu", "SK_FANG_04", db)
        assertTrue(skillOk is WorkshopResult.Success, "SK_FANG_04 should cast out-of-battle: $skillOk")
        ws = (skillOk as WorkshopResult.Success).newState
        assertEquals(preCastMp - 32, ws.heroes.getValue("fang").currentMp)
        assertTrue(ws.heroes.getValue("lu").currentHp > preLuHp)

        // Edge case: unlearned skill (SK_FANG_07 requires Lv.55) must fail
        val unlearned = FieldRecoveryService.castFieldHealSkill(ws, "fang", "fang", "SK_FANG_07", db)
        assertTrue(unlearned is WorkshopResult.Failure)

        // Full-party HP item heals everyone to maxHp; casting again when full must fail (never wastes item/MP)
        val fullOk = FieldRecoveryService.useRecoveryItem(ws, "fang", "ITEM_FULL_HP_PILL", db)
        assertTrue(fullOk is WorkshopResult.Success)
        ws = (fullOk as WorkshopResult.Success).newState
        assertEquals(fangStats.maxHp, ws.heroes.getValue("fang").currentHp)
        assertEquals(luStats.maxHp, ws.heroes.getValue("lu").currentHp)

        val wasteHp = FieldRecoveryService.useRecoveryItem(ws, "fang", "ITEM_SMALL_HP_PILL", db)
        assertTrue(wasteHp is WorkshopResult.Failure, "Should refuse to waste HP pill on full-HP hero")
    }

    @Test
    fun `portrait and backdrop resolver covers 100 percent of heroes, 28 XingXiu, NPCs, and battle assets`() {
        val assetsDir = File("../app/src/main/assets")
        val heroPaths = mutableSetOf<String>()
        db.heroes.values.forEach { h ->
            val p = AssetPortraitResolver.resolvePortraitPath(h.portraitKey)
            assertNotNull(p, "Hero ${h.id} portraitKey must resolve")
            assertTrue(p!!.endsWith(".png"), "Hero ${h.id} portrait must be transparent PNG: $p")
            assertTrue(File(assetsDir, p).exists(), "Missing hero portrait file: $p")
            heroPaths += p
        }
        assertEquals(6, heroPaths.size, "All 6 playable heroes must have distinct portrait files")
        assertEquals("art_generated/hero_su.png", AssetPortraitResolver.resolvePortraitPath("hero_su"))
        listOf(
            "npc_xu", "npc_ling", "npc_suxinglan", "npc_guci", "npc_xingnian",
            "npc_wangruoli", "npc_laolu", "npc_yanluo", "npc_foxking"
        ).forEach { npcKey ->
            val expected = "art_generated/$npcKey.png"
            assertEquals(expected, AssetPortraitResolver.resolvePortraitPath(npcKey))
            assertTrue(File(assetsDir, expected).exists(), "Missing $expected")
        }
        (14..27).forEach { idx ->
            val key = "xx_xx$idx"
            val expected = "art_generated/$key.png"
            assertEquals(expected, AssetPortraitResolver.resolvePortraitPath(key))
            assertTrue(File(assetsDir, expected).exists(), "Missing bespoke XingXiu portrait $expected")
        }

        db.xingXiu.values.forEach { xx ->
            val p1 = AssetPortraitResolver.resolvePortraitPath("xx_${xx.id.lowercase()}")
            val p2 = AssetPortraitResolver.resolvePortraitPath(xx.modernPortrait)
            assertNotNull(p1)
            assertNotNull(p2)
            assertTrue(p1!!.endsWith(".png"), "XingXiu ${xx.id} portrait must be PNG: $p1")
            assertTrue(File(assetsDir, p1).exists(), "Missing XingXiu portrait $p1")
            assertTrue(File(assetsDir, p2!!).exists(), "Missing XingXiu modernPortrait $p2")
        }
        val seenBackdrops = mutableSetOf<String>()
        listOf("S00", "S01", "S02", "S03", "S05", "S06", "S11", "S15").forEach { sc ->
            val bg = AssetPortraitResolver.resolveBattleBackdrop(sc, isRift = sc == "S02", isBoss = sc == "S15")
            assertTrue(File(assetsDir, bg).exists(), "Missing backdrop $bg")
            seenBackdrops += bg
        }
        assertEquals(5, seenBackdrops.size, "Campaign scenes must resolve across all 5 themed battle backdrops: $seenBackdrops")
        assertTrue(File(assetsDir, "art_generated/bg_ending_reunion_v2.jpg").exists(), "Missing bg_ending_reunion_v2.jpg")
        listOf(
            "map_campus_dorm.webp",
            "map_campus_modern.webp",
            "map_city_modern.webp",
            "map_subway_rift.webp",
            "map_night_market.webp",
            "map_retro_park.webp",
            "map_cyber_dc.webp",
            "map_guixu_hq.webp",
            "map_coastal_obs.webp",
            "map_fengdu_cyber.webp"
        ).forEach { m ->
            assertTrue(File(assetsDir, "maps_generated/$m").exists(), "Missing generated map maps_generated/$m")
        }
    }
}
