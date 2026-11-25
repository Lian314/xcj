package com.xcj2.script

import com.xcj2.data.GameDatabase
import com.xcj2.data.InventoryManager
import com.xcj2.data.StatsRecomputer
import com.xcj2.model.*
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

/**
 * Host bridge decoupling :core-script from Android UI so scripts run seamlessly
 * in both Compose UI and headless JVM playthrough simulations.
 */
interface ScriptHost {
    fun getWorldState(): WorldState
    fun updateWorldState(transform: (WorldState) -> WorldState)
    suspend fun showSay(step: ScriptStep)
    suspend fun showNarrator(text: String)
    suspend fun showChoice(prompt: String, options: List<ChoiceOption>): ChoiceOption
    suspend fun showCg(cgId: String, caption: String?)
    suspend fun showBanner(title: String, subtitle: String?)
    suspend fun rollCredits(endingId: EndingId)
    suspend fun waitMs(durationMs: Long)
    suspend fun onCameraOrFx(step: ScriptStep)
    suspend fun onAudio(step: ScriptStep)
    suspend fun onActorOrMap(step: ScriptStep)
    suspend fun runBattle(battleId: String, allowFlee: Boolean, canLose: Boolean): Boolean
    suspend fun openShop(shopId: String)
    suspend fun openWorkshop()
    suspend fun notifyPhoneChat(chatId: String, mode: String)
}

/**
 * Coroutine-based 42-opcode Script VM.
 */
class ScriptRunner(private val db: GameDatabase) {

    companion object {
        val SUPPORTED_OPS: Set<String> = setOf(
            // Presentation & Dialogue (5)
            "SAY", "NARRATOR", "ROLL_CREDITS", "SHOW_CG", "SHOW_BANNER",
            // Branching & Flow Control (8)
            "LOCK_INPUT", "UNLOCK_INPUT", "CHOICE", "IF", "SWITCH", "CALL_SCRIPT", "PARALLEL", "WAIT",
            // Camera & FX (6)
            "CAM_MOVE", "CAM_FOLLOW", "CAM_SHAKE", "FADE_SCREEN", "SHADER_PULSE", "TOGGLE_RIFT_LAYER",
            // Actors & Map (5)
            "SPAWN_ACTOR", "DESPAWN_ACTOR", "MOVE_ACTOR", "PLAY_ANIM", "CHANGE_MAP",
            // Audio (3)
            "PLAY_BGM", "STOP_BGM", "PLAY_SFX",
            // RPG Operations (9)
            "ADD_HERO", "REMOVE_HERO", "SET_HERO_MIN_LV", "GRANT_XINGXIU", "GRANT_REWARD",
            "CONSUME_ITEM", "START_BATTLE", "OPEN_SHOP", "OPEN_WORKSHOP",
            // Story State & Social (6)
            "SET_FLAG", "ADD_BOND", "ADD_STAT", "ADVANCE_QUEST", "TRIGGER_PHONE_CHAT", "UNLOCK_ENDING"
        )
    }

    /**
     * Executes a script document. Returns `true` if completed, or `false` if aborted early
     * (e.g., player lost a mandatory `canLose == false` battle, leaving `once` unmarked for retry).
     */
    suspend fun runScript(script: ScriptDocument, host: ScriptHost): Boolean {
        val completed = executeSteps(script.steps, host)
        if (completed && script.trigger.once) {
            host.updateWorldState { it.copy(triggeredScripts = it.triggeredScripts + script.scriptId) }
        }
        return completed
    }

    suspend fun executeSteps(steps: List<ScriptStep>, host: ScriptHost): Boolean {
        for (step in steps) {
            if (!executeStep(step, host)) return false
        }
        return true
    }

    private suspend fun executeStep(step: ScriptStep, host: ScriptHost): Boolean {
        when (step.op) {
            "SAY" -> host.showSay(step)
            "NARRATOR" -> host.showNarrator(step.text.orEmpty())
            "SHOW_CG" -> host.showCg(step.cgId.orEmpty(), step.text)
            "SHOW_BANNER" -> host.showBanner(step.bannerTitle.orEmpty(), step.bannerSubtitle)
            "ROLL_CREDITS" -> {
                val resolved = step.endingId?.let { runCatching { EndingId.valueOf(it) }.getOrNull() }
                    ?: EndingRouter.resolveEnding(host.getWorldState()).endingId
                host.updateWorldState { it.copy(unlockedEndings = it.unlockedEndings + resolved) }
                host.rollCredits(resolved)
            }
            "LOCK_INPUT", "UNLOCK_INPUT" -> host.onCameraOrFx(step)
            "WAIT" -> host.waitMs(step.durationMs)
            "CHOICE" -> {
                val state = host.getWorldState()
                val visibleOpts = step.options.filter { ConditionEvaluator.evaluate(it.condition, state) }
                if (visibleOpts.isNotEmpty()) {
                    val chosen = host.showChoice(step.prompt.orEmpty(), visibleOpts)
                    if (!executeSteps(chosen.effects, host)) return false
                    if (!executeSteps(chosen.steps, host)) return false
                }
            }
            "IF" -> {
                val ok = ConditionEvaluator.evaluate(step.condition, host.getWorldState())
                val branch = if (ok) step.thenSteps else step.elseSteps
                if (!executeSteps(branch, host)) return false
            }
            "SWITCH" -> {
                val state = host.getWorldState()
                val key = step.switchExpr?.let { expr ->
                    when {
                        expr == "ending" -> EndingRouter.resolveEnding(state).endingId.name
                        expr.startsWith("flags.") -> state.flags[expr.removePrefix("flags.")].toString()
                        else -> expr
                    }
                }
                val branch = step.cases[key] ?: step.cases["DEFAULT"]
                if (branch != null && !executeSteps(branch, host)) return false
            }
            "CALL_SCRIPT" -> {
                val target = step.targetScriptId?.let { db.scripts[it] }
                if (target != null && !executeSteps(target.steps, host)) return false
            }
            "PARALLEL" -> {
                val allOk = coroutineScope {
                    step.actions.map { act -> async { executeStep(act, host) } }.awaitAll().all { it }
                }
                if (!allOk) return false
            }
            "CAM_MOVE", "CAM_FOLLOW", "CAM_SHAKE", "FADE_SCREEN", "SHADER_PULSE" -> host.onCameraOrFx(step)
            "TOGGLE_RIFT_LAYER" -> {
                host.updateWorldState { s -> s.copy(riftModeActive = step.riftEnabled ?: !s.riftModeActive) }
                host.onCameraOrFx(step)
            }
            "SPAWN_ACTOR", "DESPAWN_ACTOR", "MOVE_ACTOR", "PLAY_ANIM" -> host.onActorOrMap(step)
            "CHANGE_MAP" -> {
                val mapId = step.mapId
                if (mapId != null) {
                    host.updateWorldState { s ->
                        val anchors = if (db.rooms[mapId]?.hasFastTravelAnchor == true) {
                            s.unlockedAnchors + mapId
                        } else s.unlockedAnchors
                        s.copy(
                            currentRoomId = mapId,
                            playerX = step.x ?: s.playerX,
                            playerY = step.y ?: s.playerY,
                            unlockedAnchors = anchors
                        )
                    }
                }
                host.onActorOrMap(step)
            }
            "PLAY_BGM", "STOP_BGM", "PLAY_SFX" -> host.onAudio(step)
            "ADD_HERO" -> {
                val hId = step.heroId ?: return true
                host.updateWorldState { s ->
                    val existing = s.heroes[hId]
                    val def = db.heroes[hId]
                    val updatedHero = if (existing != null) {
                        existing.copy(unlocked = true)
                    } else if (def != null) {
                        val rt = HeroRuntimeState(
                            heroId = hId,
                            level = step.minLevel ?: 1,
                            unlocked = true,
                            equipment = EquipmentLoadout(weapon = EquippedWeapon(def.defaultWeaponId))
                        )
                        val stats = StatsRecomputer.recompute(def, rt, db)
                        rt.copy(currentHp = stats.maxHp, currentMp = stats.maxMp)
                    } else return@updateWorldState s

                    val alreadyIn = hId in s.activePartyIds || hId in s.reservePartyIds
                    val (nextActive, nextReserve) = when {
                        alreadyIn -> s.activePartyIds to s.reservePartyIds
                        s.activePartyIds.size < 3 -> (s.activePartyIds + hId) to s.reservePartyIds
                        else -> s.activePartyIds to (s.reservePartyIds + hId)
                    }
                    s.copy(
                        heroes = s.heroes + (hId to updatedHero),
                        activePartyIds = nextActive,
                        reservePartyIds = nextReserve
                    )
                }
            }
            "REMOVE_HERO" -> {
                val hId = step.heroId ?: return true
                host.updateWorldState { s ->
                    s.copy(
                        activePartyIds = s.activePartyIds.filterNot { it == hId },
                        reservePartyIds = s.reservePartyIds.filterNot { it == hId }
                    )
                }
            }
            "SET_HERO_MIN_LV" -> {
                val hId = step.heroId ?: return true
                val minLv = step.minLevel ?: return true
                host.updateWorldState { s ->
                    val cur = s.heroes[hId] ?: return@updateWorldState s
                    val def = db.heroes[hId] ?: return@updateWorldState s
                    if (cur.level >= minLv) return@updateWorldState s
                    val upgraded = cur.copy(level = minLv)
                    val stats = StatsRecomputer.recompute(def, upgraded, db)
                    s.copy(heroes = s.heroes + (hId to upgraded.copy(currentHp = stats.maxHp, currentMp = stats.maxMp)))
                }
            }
            "GRANT_XINGXIU" -> {
                val xxId = step.xingXiuId ?: return true
                host.updateWorldState { s ->
                    if (xxId in s.ownedXingXiu) return@updateWorldState s
                    val nextOwned = s.ownedXingXiu + (xxId to XingXiuRuntimeState(xxId))
                    // Auto-equip to first active hero without XingXiu
                    var nextHeroes = s.heroes
                    val emptyHeroId = s.activePartyIds.firstOrNull { s.heroes[it]?.equippedXingXiuId == null }
                    if (emptyHeroId != null) {
                        val hero = s.heroes[emptyHeroId]
                        if (hero != null) {
                            nextHeroes = s.heroes + (emptyHeroId to hero.copy(equippedXingXiuId = xxId))
                        }
                    }
                    s.copy(ownedXingXiu = nextOwned, heroes = nextHeroes)
                }
            }
            "GRANT_REWARD" -> {
                host.updateWorldState { s ->
                    var inv = s.inventory
                    if (step.itemId != null && step.qty > 0) {
                        inv = InventoryManager.add(inv, step.itemId!!, step.qty)
                    }
                    s.copy(
                        gold = s.gold + step.gold,
                        starStone = s.starStone + step.starStone,
                        inventory = inv
                    )
                }
            }
            "CONSUME_ITEM" -> {
                val itemId = step.itemId ?: return true
                host.updateWorldState { s ->
                    val (_, nextInv) = InventoryManager.consumeOnce(s.inventory, itemId, step.qty)
                    s.copy(inventory = nextInv)
                }
            }
            "START_BATTLE" -> {
                val bId = step.battleId ?: return true
                val won = host.runBattle(bId, step.allowFlee, step.canLose)
                if (!won && !step.canLose) return false
            }
            "OPEN_SHOP" -> step.shopId?.let { host.openShop(it) }
            "OPEN_WORKSHOP" -> host.openWorkshop()
            "SET_FLAG" -> {
                val k = step.key ?: return true
                host.updateWorldState { s -> s.copy(flags = s.flags + (k to (step.boolValue ?: true))) }
            }
            "ADD_BOND" -> {
                val who = step.heroId ?: step.key ?: return true
                val d = step.delta
                host.updateWorldState { s ->
                    val b = s.bond
                    val nextB = when (who) {
                        "wanqing" -> b.copy(wanqing = (b.wanqing + d).coerceIn(0, 100))
                        "xiyu" -> b.copy(xiyu = (b.xiyu + d).coerceIn(0, 100))
                        "team" -> b.copy(team = (b.team + d).coerceIn(0, 100))
                        "lu" -> b.copy(lu = (b.lu + d).coerceIn(0, 100), team = (b.team + d / 2).coerceIn(0, 100))
                        "muyunfeng" -> b.copy(muyunfeng = (b.muyunfeng + d).coerceIn(0, 100), team = (b.team + d / 2).coerceIn(0, 100))
                        "su" -> b.copy(su = (b.su + d).coerceIn(0, 100), team = (b.team + d / 2).coerceIn(0, 100))
                        else -> b
                    }
                    s.copy(bond = nextB)
                }
            }
            "ADD_STAT" -> {
                val k = step.key ?: return true
                val d = step.delta
                host.updateWorldState { s ->
                    val st = s.stats
                    val nextSt = when (k) {
                        "humanity_spark" -> st.copy(humanitySpark = (st.humanitySpark + d).coerceIn(0, 100))
                        "celestial_order" -> st.copy(celestialOrder = (st.celestialOrder + d).coerceIn(0, 100))
                        "dual_harmony" -> st.copy(dualHarmony = (st.dualHarmony + d).coerceIn(0, 100))
                        else -> st
                    }
                    s.copy(stats = nextSt)
                }
            }
            "ADVANCE_QUEST" -> {
                val qId = step.questId ?: return true
                val toStage = step.toStage ?: return true
                host.updateWorldState { s ->
                    val qDef = db.quests[qId]
                    val maxStage = qDef?.stages?.maxOfOrNull { it.stageId } ?: toStage
                    val isComplete = toStage > maxStage
                    val nextStages = s.questStages + (qId to toStage)
                    val nextCompleted = if (isComplete) s.completedQuests + qId else s.completedQuests
                    val nextChapter = if (qDef?.category == "MAIN" && isComplete) {
                        val nextNum = qId.removePrefix("M").toIntOrNull()?.plus(1)
                        if (nextNum != null && nextNum <= 17) "M%02d".format(nextNum) else s.currentChapter
                    } else s.currentChapter
                    s.copy(
                        questStages = nextStages,
                        completedQuests = nextCompleted,
                        currentChapter = nextChapter
                    )
                }
            }
            "TRIGGER_PHONE_CHAT" -> {
                val cId = step.chatId ?: return true
                host.updateWorldState { s -> s.copy(unlockedChats = s.unlockedChats + cId) }
                host.notifyPhoneChat(cId, step.mode ?: "NOTIFY_BADGE")
            }
            "UNLOCK_ENDING" -> {
                val eId = step.endingId?.let { runCatching { EndingId.valueOf(it) }.getOrNull() }
                    ?: EndingRouter.resolveEnding(host.getWorldState()).endingId
                host.updateWorldState { s -> s.copy(unlockedEndings = s.unlockedEndings + eId) }
            }
            else -> error("Unsupported script opcode: ${step.op}")
        }
        return true
    }
}
