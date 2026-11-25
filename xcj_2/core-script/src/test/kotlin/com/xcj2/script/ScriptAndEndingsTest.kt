package com.xcj2.script

import com.xcj2.data.GameDataLoader
import com.xcj2.data.GameDatabase
import com.xcj2.model.*
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import java.io.File

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ScriptAndEndingsTest {

    private lateinit var db: GameDatabase

    @BeforeAll
    fun setup() {
        db = GameDataLoader.loadFromDirectory(File("../app/src/main/assets/game_data"))
    }

    @Test
    fun `Bug 25 bare hash characters are preserved verbatim and rich text tags parse strictly`() {
        val text = "门口写着#疯狂星期四#，V我50！<em c=\"gold\">二十八星宿</em><term id=\"GL_SUOXINGSHI\">索星石</term><thought>真离谱</thought>"
        val spans = RichTextParser.parse(text)
        val plain = RichTextParser.stripToPlainText(text)
        assertTrue(plain.contains("#疯狂星期四#"), "Bare '#' must NEVER swallow following characters!")
        assertEquals(listOf("GL_SUOXINGSHI"), RichTextParser.validate(text).getOrThrow())
        assertTrue(spans.any { it is RichTextSpan.Thought })

        val bad = "未闭合标签 <em c=\"gold\">测试"
        assertTrue(RichTextParser.validate(bad).isFailure)

        val multiLine = "<thought>第一行\n第二行</thought>"
        assertTrue(RichTextParser.validate(multiLine).isSuccess)
    }

    @Test
    fun `losing mandatory canLose=false battle aborts remaining script steps and leaves once script retryable`() = runTest {
        var world = db.createInitialWorldState()
        val host = object : ScriptHost {
            override fun getWorldState() = world
            override fun updateWorldState(transform: (WorldState) -> WorldState) { world = transform(world) }
            override suspend fun showSay(step: ScriptStep) = Unit
            override suspend fun showNarrator(text: String) = Unit
            override suspend fun showChoice(prompt: String, options: List<ChoiceOption>): ChoiceOption = options.first()
            override suspend fun showCg(cgId: String, caption: String?) = Unit
            override suspend fun showBanner(title: String, subtitle: String?) = Unit
            override suspend fun rollCredits(endingId: EndingId) = Unit
            override suspend fun waitMs(durationMs: Long) = Unit
            override suspend fun onCameraOrFx(step: ScriptStep) = Unit
            override suspend fun onAudio(step: ScriptStep) = Unit
            override suspend fun onActorOrMap(step: ScriptStep) = Unit
            override suspend fun runBattle(battleId: String, allowFlee: Boolean, canLose: Boolean) = false // Simulate defeat!
            override suspend fun openShop(shopId: String) = Unit
            override suspend fun openWorkshop() = Unit
            override suspend fun notifyPhoneChat(chatId: String, mode: String) = Unit
        }
        val script = ScriptDocument(
            scriptId = "TEST_MANDATORY_BOSS",
            chapter = "M01",
            trigger = ScriptTrigger(type = "INTERACT_ACTOR", once = true),
            steps = listOf(
                ScriptStep(op = "START_BATTLE", battleId = "B00", allowFlee = false, canLose = false),
                ScriptStep(op = "SET_FLAG", key = "beat_boss_illegally", boolValue = true),
                ScriptStep(op = "GRANT_XINGXIU", xingXiuId = "XX01")
            )
        )
        val completed = ScriptRunner(db).runScript(script, host)
        assertFalse(completed, "Losing a canLose=false battle must abort script!")
        assertNotEquals(true, world.flags["beat_boss_illegally"], "Post-battle flags must NOT execute on defeat")
        assertFalse("XX01" in world.ownedXingXiu, "Post-battle XingXiu reward must NOT grant on defeat")
        assertFalse("TEST_MANDATORY_BOSS" in world.triggeredScripts, "Once script must stay retryable after defeat")
    }

    @Test
    fun `condition evaluator handles complex boolean arithmetic and namespaces`() {
        val st = WorldState(
            ownedXingXiu = (0 until 28).associate { "XX%02d".format(it) to XingXiuRuntimeState("XX%02d".format(it)) },
            flags = mapOf("beat_B20" to true, "balance_covenant" to true),
            stats = StoryStats(humanitySpark = 42, celestialOrder = 10, dualHarmony = 92),
            bond = BondStats(wanqing = 75, xiyu = 70, team = 95),
            questStages = mapOf("M08" to 3)
        )
        assertTrue(ConditionEvaluator.evaluate("xingxiu.count == 28 && flags.beat_B20 && stats.dual_harmony >= 90", st))
        assertTrue(ConditionEvaluator.evaluate("quest.M08.stage >= 3 && bond.wanqing > bond.xiyu", st))
        assertFalse(ConditionEvaluator.evaluate("stats.celestial_order > stats.humanity_spark + 15", st))
    }

    @Test
    fun `headless ScriptRunner playthrough reaches all 8 endings cleanly`() = runTest {
        val mainChain = listOf(
            "S00_M00_PROLOGUE_START",
            "S00_M00_VENDING_MACHINE",
            "S01_M01_CONVENIENCE_STORE",
            "S02_M02_MIDNIGHT_TRAIN",
            "S02_M02_BOSS_JINGMUAN",
            "S06_M03_EXPERIENCE_HALL",
            "M04_MUYUNFENG_ARRIVE",
            "M05_SERVER_TRUTH",
            "M06_DOUMUXIE_EVENT",
            "M07_WANQING_AWAKENING",
            "M08_XIYU_DESCENT",
            "M09_STAR_REALM_ALLIANCE",
            "M10_DATACENTER_CLIMAX",
            "M11_GUIXU_HQ_CLIMAX",
            "M12_MIRROR_DEBATE",
            "M13_FENGDU_FERRY",
            "M14_PEACH_BLOSSOM_VOW",
            "M15_TONGTIAN_CLIMAX",
            "M16_YAOCHI_CLIMAX",
            "M17_FINAL_SHOWDOWN"
        )
        val sideXxChain = listOf(
            "SQ01_JISHUIBAO", "SQ02_WEIHUOHU", "SQ03_BIYUEWU", "SQ04_DITUHE",
            "SQ05_ZUIHUOHOU", "SQ06_KUIMULANG", "SQ07_WEITUZHI", "SQ08_XINYUEHU",
            "SQ09_JIAOMUJIAO", "SQ10_LIUTUZHANG", "SQ11_NIUJINNIU", "SQ12_ZHENSHUIYIN"
        )

        suspend fun runBotRoute(collectAll28: Boolean, choiceByPrefix: Map<String, String>): EndingId {
            var world = db.createInitialWorldState()
            var finalEnding: EndingId? = null
            val host = object : ScriptHost {
                override fun getWorldState() = world
                override fun updateWorldState(transform: (WorldState) -> WorldState) { world = transform(world) }
                override suspend fun showSay(step: ScriptStep) = Unit
                override suspend fun showNarrator(text: String) = Unit
                override suspend fun showChoice(prompt: String, options: List<ChoiceOption>): ChoiceOption {
                    for ((prefix, optId) in choiceByPrefix) {
                        if (options.any { it.id == optId }) return options.first { it.id == optId }
                    }
                    return options.first()
                }
                override suspend fun showCg(cgId: String, caption: String?) = Unit
                override suspend fun showBanner(title: String, subtitle: String?) = Unit
                override suspend fun rollCredits(endingId: EndingId) { finalEnding = endingId }
                override suspend fun waitMs(durationMs: Long) = Unit
                override suspend fun onCameraOrFx(step: ScriptStep) = Unit
                override suspend fun onAudio(step: ScriptStep) = Unit
                override suspend fun onActorOrMap(step: ScriptStep) = Unit
                override suspend fun runBattle(battleId: String, allowFlee: Boolean, canLose: Boolean) = true
                override suspend fun openShop(shopId: String) = Unit
                override suspend fun openWorkshop() = Unit
                override suspend fun notifyPhoneChat(chatId: String, mode: String) = Unit
            }

            val runner = ScriptRunner(db)
            for (scId in mainChain) {
                if (finalEnding != null) break
                runner.runScript(db.scripts.getValue(scId), host)
                if (scId == "M14_PEACH_BLOSSOM_VOW" && collectAll28) {
                    for (sq in sideXxChain) runner.runScript(db.scripts.getValue(sq), host)
                }
            }
            return finalEnding ?: error("Ending was not triggered!")
        }

        // Route 1: Early Bad End E1
        assertEquals(EndingId.E1_OPTIMAL_CAGE, runBotRoute(false, mapOf("c8" to "c8_accept")))

        // Route 2: Celestial Order Lone Star Lord E2 (<28 XingXiu)
        assertEquals(EndingId.E2_LONE_STAR_LORD, runBotRoute(false, mapOf(
            "c1" to "c1_order", "c3" to "c3_cut", "c7" to "c7_seal", "c8" to "c8_reject", "c9" to "c9_order", "c10" to "c10_force"
        )))

        // Route 3: Normal Wanqing E3 (<28 XingXiu)
        assertEquals(EndingId.E3_GINKGO_SUNSHINE, runBotRoute(false, mapOf(
            "c2" to "c2_wq", "c4" to "c4_wq", "c5" to "c5_wq", "c6" to "c6_real", "c11" to "c11_wq"
        )))

        // Route 4: Normal Xiyu E4 (<28 XingXiu)
        assertEquals(EndingId.E4_WUYA_FIREWORKS, runBotRoute(false, mapOf(
            "c2" to "c2_xy", "c5" to "c5_xy", "c6" to "c6_star", "c11" to "c11_xy"
        )))

        // Route 5: Godless Era E5 (28 XingXiu, no Zero Key)
        assertEquals(EndingId.E5_GODLESS_ERA, runBotRoute(true, mapOf(
            "c12" to "c12_no_key"
        )))

        // Route 6: Secret Comedy Startup E6 (28 XingXiu + B20 + startup_pact + team >= 90, wq/xy < 60)
        assertEquals(EndingId.E6_XINGXIU_TECH_INC, runBotRoute(true, mapOf(
            "c2" to "c2_team", "c4" to "c4_team", "c5" to "c5_team", "c7" to "c7_seal", "c9" to "c9_smash", "c11" to "c11_startup", "c12" to "c12_use_key"
        )))

        // Route 7: True Reunion E7 (28 XingXiu + B20 + dual_harmony >= 80, without full E8 covenant)
        assertEquals(EndingId.E7_PEACH_BLOSSOM_REUNION, runBotRoute(true, mapOf(
            "c2" to "c2_both", "c4" to "c4_both", "c5" to "c5_both", "c6" to "c6_both", "c9" to "c9_smash", "c11" to "c11_dual", "c12" to "c12_use_key"
        )))

        // Route 8: Grand True End E8 (28 XingXiu + B20 + covenant + Ling alive + Fengdu reincarnated + dual_harmony >= 90 + spark >= 35)
        assertEquals(EndingId.E8_UNSCRIPTED_ERA, runBotRoute(true, mapOf(
            "c1" to "c1_human", "c2" to "c2_both", "c3" to "c3_bonfire", "c4" to "c4_both",
            "c5" to "c5_both", "c6" to "c6_both", "c7" to "c7_spare", "c8" to "c8_reject",
            "c9" to "c9_covenant", "c10" to "c10_reincarnate", "c11" to "c11_dual", "c12" to "c12_use_key"
        )))
    }

    @Test
    fun `all 52 quests complete cleanly via playable scripts and all 8 dedicated epilogues run with dialogue`() = runTest {
        var world = db.createInitialWorldState()
        val seenDialogueCounts = mutableMapOf<String, Int>()
        var activeScriptTag = ""
        val rolledEndings = mutableListOf<EndingId>()

        val host = object : ScriptHost {
            override fun getWorldState() = world
            override fun updateWorldState(transform: (WorldState) -> WorldState) { world = transform(world) }
            override suspend fun showSay(step: ScriptStep) {
                seenDialogueCounts[activeScriptTag] = (seenDialogueCounts[activeScriptTag] ?: 0) + 1
            }
            override suspend fun showNarrator(text: String) {
                seenDialogueCounts[activeScriptTag] = (seenDialogueCounts[activeScriptTag] ?: 0) + 1
            }
            override suspend fun showChoice(prompt: String, options: List<ChoiceOption>): ChoiceOption =
                options.firstOrNull { it.id == "c8_reject" } ?: options.first()
            override suspend fun showCg(cgId: String, caption: String?) = Unit
            override suspend fun showBanner(title: String, subtitle: String?) = Unit
            override suspend fun rollCredits(endingId: EndingId) { rolledEndings += endingId }
            override suspend fun waitMs(durationMs: Long) = Unit
            override suspend fun onCameraOrFx(step: ScriptStep) = Unit
            override suspend fun onAudio(step: ScriptStep) = Unit
            override suspend fun onActorOrMap(step: ScriptStep) = Unit
            override suspend fun runBattle(battleId: String, allowFlee: Boolean, canLose: Boolean) = true
            override suspend fun openShop(shopId: String) = Unit
            override suspend fun openWorkshop() = Unit
            override suspend fun notifyPhoneChat(chatId: String, mode: String) = Unit
        }

        val runner = ScriptRunner(db)
        val allQuestScripts = listOf(
            "S00_M00_PROLOGUE_START", "S00_M00_VENDING_MACHINE", "S01_M01_CONVENIENCE_STORE",
            "S02_M02_MIDNIGHT_TRAIN", "S02_M02_BOSS_JINGMUAN", "S06_M03_EXPERIENCE_HALL",
            "M04_MUYUNFENG_ARRIVE", "M05_SERVER_TRUTH", "M06_DOUMUXIE_EVENT",
            "M07_WANQING_AWAKENING", "M08_XIYU_DESCENT", "M09_STAR_REALM_ALLIANCE",
            "M10_DATACENTER_CLIMAX", "M11_GUIXU_HQ_CLIMAX", "M12_MIRROR_DEBATE",
            "M13_FENGDU_FERRY", "M14_PEACH_BLOSSOM_VOW", "M15_TONGTIAN_CLIMAX",
            "M16_YAOCHI_CLIMAX", "M17_FINAL_SHOWDOWN",
            "SQ01_JISHUIBAO", "SQ02_WEIHUOHU", "SQ03_BIYUEWU", "SQ04_DITUHE",
            "SQ05_ZUIHUOHOU", "SQ06_KUIMULANG", "SQ07_WEITUZHI", "SQ08_XINYUEHU",
            "SQ09_JIAOMUJIAO", "SQ10_LIUTUZHANG", "SQ11_NIUJINNIU", "SQ12_ZHENSHUIYIN",
            "SQ13_WANQING_TANGHULU", "SQ14_XIYU_MILKTEA", "SQ15_LU_2012_GAME", "SQ16_MU_LOVE_LETTER",
            "SQ17_SU_1998_LETTER", "SQ18_DUAL_ROOFTOP", "SQ19_QINGLONG_RELIC", "SQ20_BAIHU_TRIAL",
            "SQ21_XUANWU_SEA", "SQ22_ZHUQUE_FLAME", "SQ23_PROF_XU_PAPER", "SQ24_LURENJIA_SHOP",
            "SQ25_CAT_COUNCIL", "SQ26_XINGNIAN_DIARY", "SQ27_QINGLUAN_WINGS", "SQ28_ENDLESS_TRIAL",
            "DQ01_MILKTEA_DAILY", "DQ02_SUBWAY_DAILY", "DQ03_SNACK_DAILY",
            "DQ04_MINING_DAILY", "DQ05_FENGDU_DAILY", "DQ06_TREASURE_DAILY"
        )
        for (scId in allQuestScripts) {
            activeScriptTag = scId
            assertTrue(runner.runScript(db.scripts.getValue(scId), host), "Script $scId should succeed")
        }
        assertEquals(52, world.completedQuests.size, "All 52 quests must be completed! Missing: ${db.quests.keys - world.completedQuests}")
        assertEquals(28, world.xingXiuCount, "All 28 XingXiu must be acquired!")

        // Verify all 8 dedicated epilogue scripts execute with substantive dialogue and roll their distinct EndingId
        rolledEndings.clear()
        for (e in EndingId.entries) {
            val epId = "EPILOGUE_E${e.number}"
            activeScriptTag = epId
            assertTrue(runner.runScript(db.scripts.getValue(epId), host))
            assertTrue((seenDialogueCounts[epId] ?: 0) >= 20, "$epId should play rich dialogue + cast farewell")
        }
        assertEquals(EndingId.entries.toSet(), rolledEndings.toSet(), "All 8 endings must roll their unique EndingId")
    }
}
