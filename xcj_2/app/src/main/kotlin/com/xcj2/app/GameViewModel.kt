package com.xcj2.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.xcj2.app.audio.GameAudioManager
import com.xcj2.app.data.SaveRepository
import com.xcj2.app.data.Xcj2Database
import com.xcj2.battle.*
import com.xcj2.data.*
import com.xcj2.model.*
import com.xcj2.script.*
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class GameScreenMode {
    TITLE,
    WORLD_EXPLORE,
    TURN_BATTLE,
    PHONE_CHAT,
    SYSTEM_MENU,
    SHOP,
    ENDING_CREDITS
}

data class DialogueState(
    val speaker: String,
    val portraitKey: String?,
    val emotion: String,
    val side: String,
    val rawText: String,
    val isNarrator: Boolean = false,
    val glossaryTags: List<String> = emptyList(),
    val prompt: String? = null,
    val choices: List<ChoiceOption> = emptyList()
)

data class BannerPopup(val title: String, val subtitle: String?)

data class DialogueLogEntry(
    val speaker: String,
    val text: String,
    val isNarrator: Boolean = false
)

data class BattlePopupEvent(
    val id: Long,
    val combatantId: CombatantId,
    val text: String,
    val isHeal: Boolean = false,
    val isCrit: Boolean = false,
    val isWeakness: Boolean = false,
    val isBreak: Boolean = false,
    val isMissOrImmune: Boolean = false
)

data class GameUiState(
    val isLoading: Boolean = true,
    val screenMode: GameScreenMode = GameScreenMode.TITLE,
    val worldState: WorldState = WorldState(),
    val metaProfile: MetaProfile = MetaProfile(),
    val saveSlots: Map<String, SaveSlotSummary> = emptyMap(),
    val dialogue: DialogueState? = null,
    val dialogueHistory: List<DialogueLogEntry> = emptyList(),
    val banner: BannerPopup? = null,
    val toastMessage: String? = null,
    val camShakeToken: Long = 0L,
    val shaderPulseToken: Long = 0L,
    val initialMenuTabIndex: Int = 0,
    val activeBattle: BattleState? = null,
    val battleLog: List<String> = emptyList(),
    val battleSpeed2x: Boolean = false,
    val battleAutoMode: Boolean = false,
    val battleFxToken: Long = 0L,
    val latestBattlePopups: List<BattlePopupEvent> = emptyList(),
    val struckCombatantIds: Set<CombatantId> = emptySet(),
    val activeShopId: String? = null,
    val selectedChatId: String? = null,
    val activeEnding: EndingId? = null,
    val showRecapModal: Boolean = false,
    val showEndingGallery: Boolean = false,
    val showFastTravelModal: Boolean = false,
    val bgmEnabled: Boolean = true,
    val sfxEnabled: Boolean = true
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    lateinit var db: GameDatabase
        private set

    val audio = GameAudioManager(application)
    private val saveRepo = SaveRepository(Xcj2Database.getInstance(application).saveDao())

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var playStartEpochMs = System.currentTimeMillis()
    private var accumulatedPlaySec = 0L

    private var dialogueAck: CompletableDeferred<Unit>? = null
    private var choiceAck: CompletableDeferred<ChoiceOption>? = null
    private var battleResultDeferred: CompletableDeferred<Boolean>? = null
    private var battleEngine: BattleEngine? = null

    private var scriptJob: Job? = null
    private var enemyTurnJob: Job? = null
    private var autoBattleJob: Job? = null
    private var scriptRunning = false

    private fun cancelActiveFlows() {
        scriptJob?.cancel()
        scriptJob = null
        enemyTurnJob?.cancel()
        enemyTurnJob = null
        autoBattleJob?.cancel()
        autoBattleJob = null
        dialogueAck?.cancel()
        dialogueAck = null
        choiceAck?.cancel()
        choiceAck = null
        battleResultDeferred?.cancel()
        battleResultDeferred = null
        scriptRunning = false
    }

    init {
        viewModelScope.launch {
            val loaded = withContext(Dispatchers.IO) {
                val assets = application.assets
                GameDataLoader.loadFromReader(
                    readText = { rel ->
                        assets.open("game_data/$rel").bufferedReader(Charsets.UTF_8).use { it.readText() }
                    },
                    listDir = { rel ->
                        assets.list("game_data/$rel")?.toList().orEmpty()
                    }
                )
            }
            db = loaded
            battleEngine = BattleEngine(db)
            val meta = withContext(Dispatchers.IO) { saveRepo.loadMetaProfile() }
            val slots = withContext(Dispatchers.IO) { saveRepo.listSlotSummaries() }
            _uiState.update {
                it.copy(
                    isLoading = false,
                    worldState = db.createInitialWorldState(),
                    metaProfile = meta,
                    saveSlots = slots
                )
            }
            playBgmById("bgm_legacy_03_remembrance")
        }
    }

    fun startNewGame() {
        cancelActiveFlows()
        val initWorld = db.createInitialWorldState()
        accumulatedPlaySec = 0L
        playStartEpochMs = System.currentTimeMillis()
        _uiState.update {
            it.copy(
                screenMode = GameScreenMode.WORLD_EXPLORE,
                worldState = initWorld,
                dialogue = null,
                dialogueHistory = emptyList(),
                activeBattle = null,
                battleAutoMode = false,
                activeEnding = null,
                showRecapModal = false,
                showEndingGallery = false
            )
        }
        checkAutoEnterScripts(initWorld.currentRoomId)
    }

    fun continueOrLoadSlot(slotId: String) {
        viewModelScope.launch {
            val loaded = withContext(Dispatchers.IO) { saveRepo.loadWorldWithSummary(slotId) }
            if (loaded == null) {
                showToast("读档失败：槽位为空或校验损坏")
                return@launch
            }
            cancelActiveFlows()
            accumulatedPlaySec = loaded.playTimeSeconds.coerceAtLeast(0L)
            playStartEpochMs = System.currentTimeMillis()
            _uiState.update {
                it.copy(
                    screenMode = GameScreenMode.WORLD_EXPLORE,
                    worldState = loaded.worldState,
                    dialogue = null,
                    dialogueHistory = emptyList(),
                    activeBattle = null,
                    battleAutoMode = false
                )
            }
            db.rooms[loaded.worldState.currentRoomId]?.let { playBgmById(it.bgmId) }
            showToast(if (loaded.usedBackup) "检测到主档异常，已自动从SHA-256完好备份恢复！" else "读档成功！")
        }
    }

    private fun slotDisplayName(slotId: String): String = when (slotId.uppercase()) {
        "AUTO" -> "自动画卷"
        "SLOT_1" -> "画卷一"
        "SLOT_2" -> "画卷二"
        "SLOT_3" -> "画卷三"
        else -> slotId
    }

    fun saveToSlot(slotId: String) {
        viewModelScope.launch {
            val ws = _uiState.value.worldState
            val room = db.rooms[ws.currentRoomId]
            val qTitle = db.quests[ws.currentChapter]?.title ?: "星落凡尘"
            val elapsed = accumulatedPlaySec + ((System.currentTimeMillis() - playStartEpochMs) / 1000L)
            withContext(Dispatchers.IO) {
                saveRepo.saveWorld(
                    slotId = slotId,
                    worldState = ws,
                    chapterTitle = qTitle,
                    roomName = room?.roomName ?: "现世",
                    playTimeSeconds = elapsed
                )
            }
            val slots = withContext(Dispatchers.IO) { saveRepo.listSlotSummaries() }
            _uiState.update { it.copy(saveSlots = slots) }
            showToast("存档成功（已写入${slotDisplayName(slotId)}）")
        }
    }

    fun toggleRiftMode() {
        val nextRift = !_uiState.value.worldState.riftModeActive
        audio.playSfx("sfx_2")
        _uiState.update { it.copy(worldState = it.worldState.copy(riftModeActive = nextRift)) }
        showToast(if (nextRift) "已开启【星瞳视野】：星隙里界与隐藏宝箱显现！" else "已切回现世表界")
    }

    fun toggleSwordFlight() {
        val next = !_uiState.value.worldState.swordFlightActive
        audio.playSfx("sfx_1")
        _uiState.update { it.copy(worldState = it.worldState.copy(swordFlightActive = next)) }
        showToast(if (next) "【御剑/星轨疾行】开启：移速×2，跨越地面障碍！" else "已落回步行模式")
    }

    fun enterDoor(door: DoorDefinition) {
        if (scriptRunning) return
        val target = db.rooms[door.targetRoomId] ?: return
        val ws = _uiState.value.worldState
        if (!ConditionEvaluator.evaluate(door.unlockCondition, ws)) {
            showToast("前方星隙结界尚未开启")
            return
        }
        val nextAnchors = if (target.hasFastTravelAnchor) ws.unlockedAnchors + target.roomId else ws.unlockedAnchors
        audio.playSfx("sfx_2")
        _uiState.update {
            it.copy(
                worldState = ws.copy(
                    currentRoomId = target.roomId,
                    playerX = door.targetX,
                    playerY = door.targetY,
                    unlockedAnchors = nextAnchors
                )
            )
        }
        playBgmById(target.bgmId)
        autoSaveSilent()
        checkAutoEnterScripts(target.roomId)
    }

    fun updatePlayerTile(tx: Int, ty: Int) {
        _uiState.update {
            if (it.worldState.playerX == tx && it.worldState.playerY == ty) it
            else it.copy(worldState = it.worldState.copy(playerX = tx, playerY = ty))
        }
    }

    fun computeWorldSpeedMultiplier(ws: WorldState): Float {
        val aura = XingXiuService.evaluateFourSymbolAura(ws, db)
        val hasShenSu = ws.activePartyIds.any { hId ->
            val def = db.heroes[hId] ?: return@any false
            val rt = ws.heroes[hId] ?: return@any false
            "BF61" in StatsRecomputer.recompute(def, rt, db, aura).activePassiveStatusIds
        }
        return if (hasShenSu) 1.30f else 1.0f
    }

    fun fastTravelToRoom(roomId: String) {
        if (scriptRunning) return
        val target = db.rooms[roomId] ?: return
        audio.playSfx("sfx_2")
        _uiState.update {
            it.copy(
                showFastTravelModal = false,
                screenMode = GameScreenMode.WORLD_EXPLORE,
                worldState = it.worldState.copy(
                    currentRoomId = target.roomId,
                    playerX = (target.width / 2).coerceAtLeast(2),
                    playerY = (target.height / 2).coerceAtLeast(2)
                )
            )
        }
        playBgmById(target.bgmId)
        autoSaveSilent()
        showToast("星轨传送至：${target.sceneName} · ${target.roomName}")
        checkAutoEnterScripts(target.roomId)
    }

    fun openChest(chest: ChestDefinition) {
        val ws = _uiState.value.worldState
        if (chest.chestId in ws.openedChests) return
        if (chest.tier == "RIFT" && !ws.riftModeActive) {
            showToast("请先开启【星瞳视野】方可拾取星隙宝箱！")
            return
        }
        var inv = ws.inventory
        val names = mutableListOf<String>()
        chest.items.forEach { st ->
            inv = InventoryManager.add(inv, st.itemId, st.qty)
            val label = db.consumables[st.itemId]?.name ?: db.materials[st.itemId]?.name ?: st.itemId
            names += "$label×${st.qty}"
        }
        if (chest.gold > 0) names += "金钱+${chest.gold}"
        if (chest.starStone > 0) names += "星石+${chest.starStone}"
        audio.playSfx("sfx_5")
        _uiState.update {
            it.copy(
                worldState = ws.copy(
                    openedChests = ws.openedChests + chest.chestId,
                    gold = ws.gold + chest.gold,
                    starStone = ws.starStone + chest.starStone,
                    inventory = inv
                )
            )
        }
        showToast("开启宝箱 [${chest.chestId}]：${names.joinToString("、")}")
    }

    fun interactNpc(npc: NpcPlacement) {
        if (scriptRunning) return
        val ws = _uiState.value.worldState
        val script = db.scripts[npc.scriptId]
        if (script == null) {
            showToast("${npc.name}：你好呀，冒险者！")
            return
        }
        if (script.trigger.once && script.scriptId in ws.triggeredScripts) {
            showToast("${npc.name}：刚才的危机已经解决了，继续推进主线吧！")
            return
        }
        if (!ConditionEvaluator.evaluate(script.trigger.condition, ws)) {
            showToast("${npc.name}：时机未到，请先推进当前章节目标！")
            return
        }
        launchScript(script)
    }

    fun triggerWildEncounter() {
        val ws = _uiState.value.worldState
        val room = db.rooms[ws.currentRoomId] ?: return
        if (room.isSafeZone || room.encounterEnemyIds.isEmpty()) {
            showToast("当前为安全区，无敌对遇敌。")
            return
        }
        startStandaloneBattle("WILD_${room.roomId}", enemyIds = room.encounterEnemyIds, bossId = null, allowFlee = true)
    }

    private fun checkAutoEnterScripts(roomId: String) {
        val ws = _uiState.value.worldState
        val candidate = db.scripts.values.firstOrNull { sc ->
            sc.trigger.type == "AUTO_ENTER" &&
                sc.trigger.roomId == roomId &&
                (!sc.trigger.once || sc.scriptId !in ws.triggeredScripts) &&
                ConditionEvaluator.evaluate(sc.trigger.condition, ws)
        } ?: return
        launchScript(candidate)
    }

    private fun launchScript(script: ScriptDocument) {
        if (scriptRunning) return
        scriptRunning = true
        scriptJob = viewModelScope.launch {
            try {
                val runner = ScriptRunner(db)
                runner.runScript(script, uiScriptHost)
            } finally {
                scriptRunning = false
                scriptJob = null
                _uiState.update { it.copy(dialogue = null) }
            }
        }
    }

    fun advanceDialogue(silent: Boolean = false) {
        val ack = dialogueAck
        dialogueAck = null
        if (ack != null) {
            if (!silent) audio.playSfx("sfx_1")
            ack.complete(Unit)
        }
    }

    fun pickDialogueChoice(option: ChoiceOption) {
        val ack = choiceAck
        choiceAck = null
        if (ack != null) {
            audio.playSfx("sfx_2")
            ack.complete(option)
        }
    }

    private fun stripRichTextForLog(raw: String): String =
        RichTextParser.parse(raw).joinToString("") { span ->
            when (span) {
                is RichTextSpan.Plain -> span.text
                is RichTextSpan.Emphasized -> span.text
                is RichTextSpan.Thought -> span.text
                is RichTextSpan.GlossaryTermRef -> "【${span.text}】"
                is RichTextSpan.Shake -> span.text
            }
        }

    private val uiScriptHost = object : ScriptHost {
        override fun getWorldState(): WorldState = _uiState.value.worldState

        override fun updateWorldState(transform: (WorldState) -> WorldState) {
            _uiState.update { it.copy(worldState = transform(it.worldState)) }
        }

        override suspend fun showSay(step: ScriptStep) {
            val ack = CompletableDeferred<Unit>()
            dialogueAck = ack
            val spk = step.speaker.orEmpty()
            val raw = step.text.orEmpty()
            val entry = DialogueLogEntry(spk.ifBlank { "对话" }, stripRichTextForLog(raw), isNarrator = false)
            _uiState.update {
                it.copy(
                    dialogue = DialogueState(
                        speaker = spk,
                        portraitKey = step.portrait,
                        emotion = step.emotion ?: "normal",
                        side = step.side ?: "LEFT",
                        rawText = raw,
                        isNarrator = false,
                        glossaryTags = step.glossaryTags
                    ),
                    dialogueHistory = (it.dialogueHistory + entry).takeLast(120)
                )
            }
            ack.await()
        }

        override suspend fun showNarrator(text: String) {
            val ack = CompletableDeferred<Unit>()
            dialogueAck = ack
            val entry = DialogueLogEntry("旁白", stripRichTextForLog(text), isNarrator = true)
            _uiState.update {
                it.copy(
                    dialogue = DialogueState(
                        speaker = "旁白",
                        portraitKey = null,
                        emotion = "normal",
                        side = "CENTER",
                        rawText = text,
                        isNarrator = true
                    ),
                    dialogueHistory = (it.dialogueHistory + entry).takeLast(120)
                )
            }
            ack.await()
        }

        override suspend fun showChoice(prompt: String, options: List<ChoiceOption>): ChoiceOption {
            val ack = CompletableDeferred<ChoiceOption>()
            choiceAck = ack
            _uiState.update {
                it.copy(
                    dialogue = DialogueState(
                        speaker = "命运抉择",
                        portraitKey = "hero_fang",
                        emotion = "normal",
                        side = "LEFT",
                        rawText = prompt,
                        prompt = prompt,
                        choices = options
                    )
                )
            }
            return ack.await()
        }

        override suspend fun showCg(cgId: String, caption: String?) {
            if (!caption.isNullOrBlank()) showNarrator(caption)
        }

        override suspend fun showBanner(title: String, subtitle: String?) {
            _uiState.update { it.copy(banner = BannerPopup(title, subtitle)) }
            delay(1400)
            _uiState.update { it.copy(banner = null) }
        }

        override suspend fun rollCredits(endingId: EndingId) {
            val updatedMeta = _uiState.value.metaProfile.copy(
                unlockedEndings = _uiState.value.metaProfile.unlockedEndings + endingId,
                ngPlusUnlocked = true
            )
            withContext(Dispatchers.IO) { saveRepo.saveMetaProfile(updatedMeta) }
            _uiState.update {
                it.copy(
                    dialogue = null,
                    metaProfile = updatedMeta,
                    activeEnding = endingId,
                    screenMode = GameScreenMode.ENDING_CREDITS
                )
            }
        }

        override suspend fun waitMs(durationMs: Long) {
            delay(durationMs.coerceIn(0L, 1200L))
        }

        override suspend fun onCameraOrFx(step: ScriptStep) {
            when (step.op) {
                "CAM_SHAKE" -> {
                    audio.playSfx("sfx_4")
                    _uiState.update { it.copy(camShakeToken = System.nanoTime()) }
                    delay(340L)
                }
                "SHADER_PULSE" -> {
                    audio.playSfx("sfx_2")
                    _uiState.update { it.copy(shaderPulseToken = System.nanoTime()) }
                    delay(400L)
                }
            }
        }

        override suspend fun onAudio(step: ScriptStep) {
            when (step.op) {
                "PLAY_BGM" -> step.bgmId?.let { playBgmById(it) }
                "STOP_BGM" -> audio.stopBgm()
                "PLAY_SFX" -> step.sfxId?.let { audio.playSfx(it) }
            }
        }

        override suspend fun onActorOrMap(step: ScriptStep) {
            if (step.op == "CHANGE_MAP") {
                step.mapId?.let { db.rooms[it]?.let { r -> playBgmById(r.bgmId) } }
            }
        }

        override suspend fun runBattle(battleId: String, allowFlee: Boolean, canLose: Boolean): Boolean {
            val def = CompletableDeferred<Boolean>()
            battleResultDeferred = def
            _uiState.update { it.copy(dialogue = null) }
            val bossExists = battleId in db.bosses
            startStandaloneBattle(
                battleId = battleId,
                enemyIds = if (bossExists) emptyList() else listOf("E00", "E01"),
                bossId = if (bossExists) battleId else null,
                allowFlee = allowFlee
            )
            return def.await()
        }

        override suspend fun openShop(shopId: String) {
            _uiState.update { it.copy(activeShopId = shopId, screenMode = GameScreenMode.SHOP) }
        }

        override suspend fun openWorkshop() {
            audio.playSfx("sfx_1")
            _uiState.update { it.copy(initialMenuTabIndex = 5, screenMode = GameScreenMode.SYSTEM_MENU) }
        }

        override suspend fun notifyPhoneChat(chatId: String, mode: String) {
            showToast("【星宿互助群】收到新消息！点击右上角手机图标查看")
        }
    }

    // -----------------------------------------------------------------------
    // Turn-Based Battle Controller
    // -----------------------------------------------------------------------
    fun isComboAvailable(comboSkillId: String): Boolean {
        val engine = battleEngine ?: return false
        val battle = _uiState.value.activeBattle ?: return false
        return engine.isComboAvailable(battle, comboSkillId)
    }

    fun toggleBattleSpeed() {
        val next = !_uiState.value.battleSpeed2x
        audio.playSfx("sfx_1")
        _uiState.update { it.copy(battleSpeed2x = next) }
        showToast(if (next) "战斗速度：2× 疾行" else "战斗速度：1× 标准")
    }

    fun toggleBattleAuto() {
        val next = !_uiState.value.battleAutoMode
        audio.playSfx("sfx_1")
        _uiState.update { it.copy(battleAutoMode = next) }
        showToast(if (next) "已开启【自动战斗】" else "已切回手动指挥")
        if (next) {
            scheduleAutoBattleIfNeeded()
        } else {
            autoBattleJob?.cancel()
            autoBattleJob = null
        }
    }

    private fun startStandaloneBattle(
        battleId: String,
        enemyIds: List<String>,
        bossId: String?,
        allowFlee: Boolean
    ) {
        val engine = battleEngine ?: return
        enemyTurnJob?.cancel()
        autoBattleJob?.cancel()
        val ws = _uiState.value.worldState
        val initState = engine.createBattleFromWorld(
            battleId = battleId,
            worldState = ws,
            enemyIds = enemyIds,
            bossId = bossId,
            allowFlee = allowFlee
        )
        playBgmById(if (bossId != null) "bgm_boss_xingxiu" else "bgm_modern_battle")
        _uiState.update {
            it.copy(
                screenMode = GameScreenMode.TURN_BATTLE,
                activeBattle = initState,
                battleLog = listOf("战斗开始！四象阵眼：${initState.aura.displayName}"),
                latestBattlePopups = emptyList(),
                struckCombatantIds = emptySet()
            )
        }
        val assistRes = engine.runOpeningAutoAssists(initState)
        if (assistRes.events.isNotEmpty() || assistRes.state != initState) {
            applyBattleStepResult(assistRes)
        }
        if (_uiState.value.activeBattle?.outcome == BattleOutcome.ONGOING) {
            advanceEnemyTurnsIfNeeded()
            scheduleAutoBattleIfNeeded()
        }
    }

    fun dispatchPlayerBattleAction(action: BattleAction) {
        val engine = battleEngine ?: return
        val battle = _uiState.value.activeBattle ?: return
        val actorId = battle.currentActorId() ?: return
        val actor = battle.findCombatant(actorId) ?: return
        if (!actor.isAlly) return

        val res = engine.executeAction(battle, actorId, action)
        applyBattleStepResult(res)
        if (res.state.outcome == BattleOutcome.ONGOING) {
            advanceEnemyTurnsIfNeeded()
            scheduleAutoBattleIfNeeded()
        }
    }

    private fun scheduleAutoBattleIfNeeded() {
        val engine = battleEngine ?: return
        if (!_uiState.value.battleAutoMode) return
        if (autoBattleJob?.isActive == true || enemyTurnJob?.isActive == true) return
        autoBattleJob = viewModelScope.launch {
            while (_uiState.value.battleAutoMode) {
                val cur = _uiState.value.activeBattle ?: break
                if (cur.outcome != BattleOutcome.ONGOING) break
                val actorId = cur.currentActorId() ?: break
                val actor = cur.findCombatant(actorId) ?: break
                if (!actor.isAlly) break
                delay(if (_uiState.value.battleSpeed2x) 180L else 380L)
                if (!_uiState.value.battleAutoMode) break
                val latest = _uiState.value.activeBattle ?: break
                if (latest.outcome != BattleOutcome.ONGOING || latest.currentActorId() != actorId) break
                val chosen = chooseAutoAllyAction(latest, actor, engine)
                val res = engine.executeAction(latest, actorId, chosen)
                applyBattleStepResult(res)
                if (res.state.outcome == BattleOutcome.ONGOING) {
                    val nextId = res.state.currentActorId()
                    val nextActor = nextId?.let { res.state.findCombatant(it) }
                    if (nextActor != null && !nextActor.isAlly) {
                        advanceEnemyTurnsIfNeeded()
                        break
                    }
                }
            }
        }
    }

    private fun chooseAutoAllyAction(
        battle: BattleState,
        actor: BattleCombatant,
        engine: BattleEngine
    ): BattleAction {
        val aliveEnemies = battle.enemies.filter { it.isAlive }
        val targetEnemy = aliveEnemies.minByOrNull { it.currentHp } ?: return BattleAction.Defend
        val woundedAlly = battle.activeAllies
            .filter { it.isAlive && it.maxHp > 0 && it.currentHp * 100 / it.maxHp <= 40 }
            .minByOrNull { it.currentHp.toFloat() / it.maxHp.coerceAtLeast(1) }

        val knownSkills = actor.skillIds.mapNotNull { db.skills[it] }
            .filter { it.mpCost <= actor.currentMp }

        // 1. Emergency heal if any ally <= 40% HP
        if (woundedAlly != null) {
            val healSkill = knownSkills.firstOrNull {
                it.category == SkillCategory.HEAL || it.healFormulaType != HealFormulaType.NONE
            }
            if (healSkill != null) {
                return BattleAction.UseSkill(healSkill.id, woundedAlly.id)
            }
        }
        // 2. Fire combo ultimate when combo gauge is full
        if (battle.comboGauge >= 100) {
            val readyCombo = db.skills.values.firstOrNull {
                it.category == SkillCategory.COMBO && engine.isComboAvailable(battle, it.id)
            }
            if (readyCombo != null) {
                val partners = battle.activeAllies.filter { it.isAlive && it.id != actor.id }.map { it.id }
                return BattleAction.ComboUltimate(readyCombo.id, partners, targetEnemy.id)
            }
        }
        // 3. Manual XingXiu summon when rage is ready
        if (actor.canManualSummonXingXiu()) {
            return BattleAction.SummonXingXiu(targetEnemy.id)
        }
        // 4. Exploit enemy weakness with affordable offensive skill if MP >= 25%
        val offensiveSkills = knownSkills.filter {
            it.category in setOf(SkillCategory.PHYSICAL, SkillCategory.MAGIC, SkillCategory.ULTIMATE) &&
                it.coefPct > 0
        }
        if (actor.maxMp > 0 && actor.currentMp * 100 / actor.maxMp >= 25 && offensiveSkills.isNotEmpty()) {
            val weaknessHit = offensiveSkills
                .filter { it.element in targetEnemy.allWeaknesses }
                .maxByOrNull { it.breakValue * 1000 + it.coefPct * it.hitCount }
            if (weaknessHit != null) {
                return BattleAction.UseSkill(weaknessHit.id, targetEnemy.id)
            }
            val strongest = offensiveSkills.maxByOrNull { it.coefPct * it.hitCount }
            if (strongest != null && actor.currentMp * 100 / actor.maxMp >= 45) {
                return BattleAction.UseSkill(strongest.id, targetEnemy.id)
            }
        }
        // 5. Default crisp basic attack
        return BattleAction.BasicAttack(targetEnemy.id)
    }

    private fun advanceEnemyTurnsIfNeeded() {
        val engine = battleEngine ?: return
        if (enemyTurnJob?.isActive == true) return
        enemyTurnJob = viewModelScope.launch {
            var guard = 0
            while (guard++ < 12) {
                val cur = _uiState.value.activeBattle ?: break
                if (cur.outcome != BattleOutcome.ONGOING) break
                val actorId = cur.currentActorId() ?: break
                val actor = cur.findCombatant(actorId) ?: break
                if (actor.isAlly) break
                delay(if (_uiState.value.battleSpeed2x) 180L else 420L)
                val latest = _uiState.value.activeBattle ?: break
                if (latest.outcome != BattleOutcome.ONGOING) break
                val res = engine.stepEnemyTurnIfApplicable(latest)
                applyBattleStepResult(res)
            }
            if (_uiState.value.activeBattle?.outcome == BattleOutcome.ONGOING) {
                scheduleAutoBattleIfNeeded()
            }
        }
    }

    private fun applyBattleStepResult(res: BattleStepResult) {
        val popups = mutableListOf<BattlePopupEvent>()
        val struck = mutableSetOf<CombatantId>()
        var triggerShake = false
        var playedHitSfx = false
        var playedHealSfx = false
        var playedBreakSfx = false
        var seq = System.nanoTime()

        val lines = res.events.mapNotNull { ev ->
            when (ev) {
                is BattleVisualEvent.Banner -> ev.text
                is BattleVisualEvent.ActionStarted -> "${ev.actorName} 发动【${ev.label}】"
                is BattleVisualEvent.Damage -> {
                    val tName = res.state.findCombatant(ev.targetId)?.name ?: ev.targetId.value
                    when {
                        ev.isImmune -> {
                            popups += BattlePopupEvent(++seq, ev.targetId, "免疫", isMissOrImmune = true)
                            "$tName 免疫了本次攻击！"
                        }
                        ev.isMiss -> {
                            popups += BattlePopupEvent(++seq, ev.targetId, "闪避", isMissOrImmune = true)
                            "$tName 闪避了攻击！"
                        }
                        else -> {
                            struck += ev.targetId
                            if (ev.isCrit || ev.isWeakness) triggerShake = true
                            if (!playedHitSfx) {
                                audio.playSfx(if (ev.isCrit || ev.isWeakness) "sfx_4" else "sfx_3")
                                playedHitSfx = true
                            }
                            val prefix = when {
                                ev.isCrit && ev.isWeakness -> "暴击弱点 "
                                ev.isCrit -> "暴击 "
                                ev.isWeakness -> "弱点 "
                                else -> ""
                            }
                            popups += BattlePopupEvent(
                                id = ++seq,
                                combatantId = ev.targetId,
                                text = "$prefix-${ev.amount}",
                                isCrit = ev.isCrit,
                                isWeakness = ev.isWeakness
                            )
                            val tags = buildList {
                                if (ev.isWeakness) add("弱点!")
                                if (ev.isCrit) add("暴击!")
                            }.joinToString(" ")
                            "$tName 受到 ${ev.amount} 伤害 ${if (tags.isNotEmpty()) "[$tags]" else ""}"
                        }
                    }
                }
                is BattleVisualEvent.Heal -> {
                    val tName = res.state.findCombatant(ev.targetId)?.name ?: ev.targetId.value
                    if (!playedHealSfx) {
                        audio.playSfx("sfx_2")
                        playedHealSfx = true
                    }
                    val healText = buildString {
                        if (ev.revived) append("复活 ")
                        if (ev.actualAmount > 0) append("+${ev.actualAmount}")
                        else if (ev.mpAmount > 0) append("+${ev.mpAmount}真元")
                    }.ifBlank { "+${ev.actualAmount}" }
                    popups += BattlePopupEvent(++seq, ev.targetId, healText, isHeal = true)
                    if (ev.revived) "$tName 复活并回复 ${ev.actualAmount} HP！"
                    else "$tName 回复 ${ev.actualAmount} HP" + if (ev.mpAmount > 0) " / ${ev.mpAmount} MP" else ""
                }
                is BattleVisualEvent.ToughnessBreak -> {
                    triggerShake = true
                    if (!playedBreakSfx) {
                        audio.playSfx("sfx_4")
                        playedBreakSfx = true
                    }
                    popups += BattlePopupEvent(++seq, ev.targetId, "★ 破势 BREAK!", isBreak = true)
                    "★ 破势 BREAK！${ev.targetName} 护盾击碎，陷入眩晕且受伤×1.5！"
                }
                is BattleVisualEvent.SwapPerformed -> {
                    audio.playSfx("sfx_1")
                    ev.entryNote
                }
                is BattleVisualEvent.TelegraphAnnounced -> "⚠ 危险预告：准备释放【${ev.skillName}】，击破护盾可打断！"
                is BattleVisualEvent.BattleEnded -> {
                    if (res.state.outcome == BattleOutcome.VICTORY) audio.playSfx("sfx_5")
                    ev.summary
                }
                else -> null
            }
        }
        val fxToken = System.nanoTime()
        _uiState.update {
            it.copy(
                activeBattle = res.state,
                battleLog = (it.battleLog + lines).takeLast(16),
                battleFxToken = if (popups.isNotEmpty() || struck.isNotEmpty()) fxToken else it.battleFxToken,
                latestBattlePopups = popups,
                struckCombatantIds = struck,
                camShakeToken = if (triggerShake) fxToken else it.camShakeToken
            )
        }
        if (res.state.outcome != BattleOutcome.ONGOING) {
            autoBattleJob?.cancel()
            autoBattleJob = null
            concludeBattle(res.state)
        }
    }

    private fun concludeBattle(finished: BattleState) {
        val won = finished.outcome == BattleOutcome.VICTORY || finished.outcome == BattleOutcome.RETREATED_STORY
        if (won) {
            var ws = _uiState.value.worldState
            val updatedHeroes = ws.heroes.toMutableMap()
            for (c in (finished.activeAllies + finished.reserveAllies)) {
                val hId = c.heroId ?: continue
                val cur = updatedHeroes[hId] ?: continue
                val def = db.heroes[hId] ?: continue
                val (leveled, _) = HeroGrowthCalculator.applyExp(cur, finished.expRewardTotal.toLong())
                val stats = StatsRecomputer.recompute(def, leveled, db, finished.aura)
                updatedHeroes[hId] = leveled.copy(
                    currentHp = c.currentHp.coerceIn(1, stats.maxHp),
                    currentMp = c.currentMp.coerceIn(0, stats.maxMp),
                    currentSp = c.sp
                )
            }
            var inv = finished.inventory
            finished.pendingDrops.forEach { d -> inv = InventoryManager.add(inv, d.itemId, d.qty) }
            ws = ws.copy(
                gold = ws.gold + finished.goldRewardTotal,
                starStone = ws.starStone + finished.starStoneRewardTotal,
                heroes = updatedHeroes,
                inventory = inv,
                battlesWon = ws.battlesWon + 1
            )
            ws = XingXiuService.consumePostBattleAp(ws, db, finished.triggeredAutoAssistXingXiuIds)
            _uiState.update { it.copy(worldState = ws) }
            autoSaveSilent()
        } else if (finished.outcome == BattleOutcome.ESCAPED) {
            // Persist consumed items & battle HP/MP/SP on flee to prevent item duplication exploit!
            val ws = _uiState.value.worldState
            val updatedHeroes = ws.heroes.toMutableMap()
            for (c in (finished.activeAllies + finished.reserveAllies)) {
                val hId = c.heroId ?: continue
                val cur = updatedHeroes[hId] ?: continue
                val def = db.heroes[hId] ?: continue
                val stats = StatsRecomputer.recompute(def, cur, db, finished.aura)
                updatedHeroes[hId] = cur.copy(
                    currentHp = c.currentHp.coerceIn(1, stats.maxHp),
                    currentMp = c.currentMp.coerceIn(0, stats.maxMp),
                    currentSp = c.sp
                )
            }
            _uiState.update {
                it.copy(worldState = ws.copy(heroes = updatedHeroes, inventory = finished.inventory))
            }
        }
    }

    fun exitFinishedBattle() {
        val battle = _uiState.value.activeBattle ?: return
        val won = battle.outcome == BattleOutcome.VICTORY || battle.outcome == BattleOutcome.RETREATED_STORY
        if (battle.outcome == BattleOutcome.DEFEAT) {
            // Heal party to 50% on safe retry (zero punishing lock!)
            val ws = _uiState.value.worldState
            val healed = ws.heroes.mapValues { (hId, rt) ->
                val def = db.heroes[hId]
                val maxHp = def?.let { StatsRecomputer.recompute(it, rt, db).maxHp } ?: rt.currentHp
                rt.copy(currentHp = (maxHp / 2).coerceAtLeast(1))
            }
            _uiState.update { it.copy(worldState = ws.copy(heroes = healed)) }
        }
        autoBattleJob?.cancel()
        autoBattleJob = null
        enemyTurnJob?.cancel()
        enemyTurnJob = null
        _uiState.update {
            it.copy(
                activeBattle = null,
                battleAutoMode = false,
                latestBattlePopups = emptyList(),
                struckCombatantIds = emptySet(),
                screenMode = GameScreenMode.WORLD_EXPLORE
            )
        }
        db.rooms[_uiState.value.worldState.currentRoomId]?.let { playBgmById(it.bgmId) }
        val def = battleResultDeferred
        battleResultDeferred = null
        def?.complete(won)
    }

    // -----------------------------------------------------------------------
    // Phone Chat / Workshop / XingXiu / Equipment / Shop Actions
    // -----------------------------------------------------------------------
    fun openPhoneChat() {
        val ws = _uiState.value.worldState
        val available = db.chats.values.filter {
            it.chatId in ws.unlockedChats ||
                (!it.unlockCondition.isNullOrBlank() && ConditionEvaluator.evaluate(it.unlockCondition, ws))
        }
        val firstId = available.firstOrNull { it.chatId !in ws.readChats }?.chatId
            ?: available.firstOrNull()?.chatId
        _uiState.update {
            it.copy(
                screenMode = GameScreenMode.PHONE_CHAT,
                selectedChatId = firstId,
                worldState = if (firstId != null) ws.copy(readChats = ws.readChats + firstId) else ws
            )
        }
    }

    fun selectPhoneChat(chatId: String) {
        _uiState.update {
            it.copy(
                selectedChatId = chatId,
                worldState = it.worldState.copy(readChats = it.worldState.readChats + chatId)
            )
        }
    }

    fun replyInPhoneChat(chatId: String, option: ChatReplyOption) {
        audio.playSfx("sfx_1")
        _uiState.update {
            it.copy(worldState = PhoneChatEngine.applyReply(it.worldState, chatId, option))
        }
    }

    fun openSystemMenu(tabIndex: Int = 0) {
        audio.playSfx("sfx_1")
        _uiState.update { it.copy(initialMenuTabIndex = tabIndex, screenMode = GameScreenMode.SYSTEM_MENU) }
    }

    fun closeOverlayToWorld() {
        audio.playSfx("sfx_1")
        _uiState.update { it.copy(screenMode = GameScreenMode.WORLD_EXPLORE, activeShopId = null) }
    }

    fun equipXingXiu(heroId: String, xingXiuId: String?) {
        val ws = _uiState.value.worldState
        val hero = ws.heroes[heroId] ?: return
        audio.playSfx("sfx_1")
        // Ensure uniqueness across heroes
        val cleared = ws.heroes.mapValues { (id, rt) ->
            if (id != heroId && xingXiuId != null && rt.equippedXingXiuId == xingXiuId) {
                rt.copy(equippedXingXiuId = null)
            } else rt
        }
        val nextHeroes = cleared + (heroId to hero.copy(equippedXingXiuId = xingXiuId))
        _uiState.update { it.copy(worldState = ws.copy(heroes = nextHeroes)) }
        val aura = XingXiuService.evaluateFourSymbolAura(_uiState.value.worldState, db)
        showToast("已调整出战星宿！当前四象共鸣：${aura.displayName}")
    }

    fun toggleHeroMantra(heroId: String, mantraId: String) {
        val ws = _uiState.value.worldState
        val hero = ws.heroes[heroId] ?: return
        val next = if (mantraId in hero.equippedMantras) {
            hero.equippedMantras - mantraId
        } else {
            if (hero.equippedMantras.size >= 4) {
                showToast("每位角色最多装备 4 枚真言")
                return
            }
            hero.equippedMantras + mantraId
        }
        audio.playSfx("sfx_1")
        _uiState.update {
            it.copy(worldState = ws.copy(heroes = ws.heroes + (heroId to hero.copy(equippedMantras = next))))
        }
    }

    fun feedXingXiuSnack(xingXiuId: String, itemId: String) {
        val res = XingXiuService.feedItem(_uiState.value.worldState, XingXiuId(xingXiuId), ItemId(itemId), db)
        if (res.success) {
            audio.playSfx("sfx_5")
            _uiState.update { it.copy(worldState = res.newState) }
            showToast(res.quip ?: res.message)
        } else {
            showToast(res.message)
        }
    }

    fun workshopEnhance(heroId: String) {
        when (val res = WorkshopEngine.enhanceHeroWeapon(_uiState.value.worldState, heroId, db)) {
            is WorkshopResult.Success -> {
                audio.playSfx("sfx_5")
                _uiState.update { it.copy(worldState = res.newState) }
                showToast(res.message)
            }
            is WorkshopResult.Failure -> showToast(res.reason)
        }
    }

    fun workshopAscend(heroId: String) {
        when (val res = WorkshopEngine.ascendHeroWeapon(_uiState.value.worldState, heroId, db)) {
            is WorkshopResult.Success -> {
                audio.playSfx("sfx_5")
                _uiState.update { it.copy(worldState = res.newState) }
                showToast(res.message)
            }
            is WorkshopResult.Failure -> showToast(res.reason)
        }
    }

    fun workshopCraft(recipeId: String) {
        when (val res = WorkshopEngine.craftRecipe(_uiState.value.worldState, recipeId, db)) {
            is WorkshopResult.Success -> {
                audio.playSfx("sfx_5")
                _uiState.update { it.copy(worldState = res.newState) }
                showToast(res.message)
            }
            is WorkshopResult.Failure -> showToast(res.reason)
        }
    }

    fun workshopUpgrade() {
        when (val res = WorkshopEngine.upgradeWorkshop(_uiState.value.worldState)) {
            is WorkshopResult.Success -> {
                audio.playSfx("sfx_5")
                _uiState.update { it.copy(worldState = res.newState) }
                showToast(res.message)
            }
            is WorkshopResult.Failure -> showToast(res.reason)
        }
    }

    fun buyShopItem(itemId: String) {
        val ws = _uiState.value.worldState
        val price = db.consumables[itemId]?.buyPrice
            ?: db.materials[itemId]?.buyPrice
            ?: db.weapons[itemId]?.buyPrice
            ?: db.armorPieces[itemId]?.buyPrice
            ?: return
        if (ws.gold < price) {
            showToast("金钱不足（需要 $price）")
            return
        }
        val name = db.consumables[itemId]?.name
            ?: db.materials[itemId]?.name
            ?: db.weapons[itemId]?.name
            ?: db.armorPieces[itemId]?.name
            ?: itemId
        audio.playSfx("sfx_5")
        _uiState.update {
            it.copy(
                worldState = ws.copy(
                    gold = ws.gold - price,
                    inventory = InventoryManager.add(ws.inventory, itemId, 1)
                )
            )
        }
        showToast("购买成功：$name ×1")
    }

    fun setShowRecap(show: Boolean) = _uiState.update { it.copy(showRecapModal = show) }
    fun setShowEndingGallery(show: Boolean) = _uiState.update { it.copy(showEndingGallery = show) }
    fun setShowFastTravel(show: Boolean) = _uiState.update { it.copy(showFastTravelModal = show) }

    fun toggleBgm() {
        val next = !_uiState.value.bgmEnabled
        audio.bgmEnabled = next
        _uiState.update { it.copy(bgmEnabled = next) }
    }

    fun toggleSfx() {
        val next = !_uiState.value.sfxEnabled
        audio.sfxEnabled = next
        _uiState.update { it.copy(sfxEnabled = next) }
    }

    fun toggleHeroPartySlot(heroId: String) {
        val ws = _uiState.value.worldState
        if (ws.heroes[heroId]?.unlocked != true) return
        if (heroId in ws.activePartyIds) {
            if (ws.activePartyIds.size <= 1) {
                showToast("出战队伍至少需要保留 1 名主角！")
                return
            }
            _uiState.update {
                it.copy(
                    worldState = ws.copy(
                        activePartyIds = ws.activePartyIds - heroId,
                        reservePartyIds = (ws.reservePartyIds + heroId).distinct()
                    )
                )
            }
        } else {
            if (ws.activePartyIds.size >= 3) {
                showToast("出战位已满（最多 3 人出战 + 3 人替补），请先将 1 名出战主角调入替补！")
                return
            }
            _uiState.update {
                it.copy(
                    worldState = ws.copy(
                        activePartyIds = (ws.activePartyIds + heroId).distinct(),
                        reservePartyIds = ws.reservePartyIds - heroId
                    )
                )
            }
        }
        val aura = XingXiuService.evaluateFourSymbolAura(_uiState.value.worldState, db)
        showToast("编队已调整！当前四象共鸣：${aura.displayName}")
    }

    fun equipArmorPiece(heroId: String, pieceId: String) {
        when (val res = InventoryManager.equipArmorFromInventory(_uiState.value.worldState, heroId, pieceId, db)) {
            is WorkshopResult.Success -> {
                audio.playSfx("sfx_1")
                _uiState.update { it.copy(worldState = res.newState) }
                showToast(res.message)
            }
            is WorkshopResult.Failure -> showToast(res.reason)
        }
    }

    fun usePermStatPill(heroId: String, itemId: String) {
        when (val res = InventoryManager.usePermanentStatPill(_uiState.value.worldState, heroId, itemId, db)) {
            is WorkshopResult.Success -> {
                audio.playSfx("sfx_5")
                _uiState.update { it.copy(worldState = res.newState) }
                autoSaveSilent()
                showToast(res.message)
            }
            is WorkshopResult.Failure -> showToast(res.reason)
        }
    }

    fun useFieldRecoveryItem(targetHeroId: String, itemId: String) {
        when (val res = FieldRecoveryService.useRecoveryItem(_uiState.value.worldState, targetHeroId, itemId, db)) {
            is WorkshopResult.Success -> {
                audio.playSfx("sfx_5")
                _uiState.update { it.copy(worldState = res.newState) }
                autoSaveSilent()
                showToast(res.message)
            }
            is WorkshopResult.Failure -> showToast(res.reason)
        }
    }

    fun castFieldHealSkill(casterHeroId: String, targetHeroId: String, skillId: String) {
        when (val res = FieldRecoveryService.castFieldHealSkill(_uiState.value.worldState, casterHeroId, targetHeroId, skillId, db)) {
            is WorkshopResult.Success -> {
                audio.playSfx("sfx_2")
                _uiState.update { it.copy(worldState = res.newState) }
                autoSaveSilent()
                showToast(res.message)
            }
            is WorkshopResult.Failure -> showToast(res.reason)
        }
    }

    fun exportSaveSlotJson(slotId: String, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            val exported = withContext(Dispatchers.IO) { saveRepo.exportSlotJson(slotId) }
            val name = slotDisplayName(slotId)
            if (exported == null) {
                showToast("导出失败：$name 为空")
            } else {
                showToast("已导出$name 的防篡改存档 JSON！")
            }
            onResult(exported)
        }
    }

    fun importSaveSlotJson(slotId: String, rawJson: String, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val trimmed = rawJson.trim()
            if (trimmed.isEmpty()) {
                showToast("导入失败：JSON 内容为空")
                onDone(false)
                return@launch
            }
            val ok = withContext(Dispatchers.IO) { saveRepo.importSlotJson(slotId, trimmed) }
            val name = slotDisplayName(slotId)
            if (ok) {
                val slots = withContext(Dispatchers.IO) { saveRepo.listSlotSummaries() }
                _uiState.update { it.copy(saveSlots = slots) }
                showToast("导入成功！$name 通过完整性校验，可直接读取！")
            } else {
                showToast("导入失败：存档 JSON 格式错误或校验未通过！")
            }
            onDone(ok)
        }
    }

    fun returnToTitle(saveFirst: Boolean = false) {
        if (saveFirst && _uiState.value.screenMode == GameScreenMode.WORLD_EXPLORE) {
            autoSaveSilent()
        }
        cancelActiveFlows()
        _uiState.update {
            it.copy(
                screenMode = GameScreenMode.TITLE,
                activeEnding = null,
                dialogue = null,
                activeBattle = null,
                battleAutoMode = false,
                showFastTravelModal = false
            )
        }
        playBgmById("bgm_legacy_03_remembrance")
    }

    fun showToast(msg: String) {
        _uiState.update { it.copy(toastMessage = msg) }
        viewModelScope.launch {
            delay(2800)
            _uiState.update { cur -> if (cur.toastMessage == msg) cur.copy(toastMessage = null) else cur }
        }
    }

    private fun playBgmById(bgmId: String) {
        db.bgmRegistry[bgmId]?.let { audio.playBgm(it.assetPath) }
    }

    private fun autoSaveSilent() {
        viewModelScope.launch(Dispatchers.IO) {
            val ws = _uiState.value.worldState
            val room = db.rooms[ws.currentRoomId]
            val qTitle = db.quests[ws.currentChapter]?.title ?: ws.currentChapter
            val elapsed = accumulatedPlaySec + ((System.currentTimeMillis() - playStartEpochMs) / 1000L)
            saveRepo.saveWorld("AUTO", ws, "${ws.currentChapter} $qTitle", room?.roomName ?: ws.currentRoomId, elapsed)
            val slots = saveRepo.listSlotSummaries()
            _uiState.update { it.copy(saveSlots = slots) }
        }
    }

    override fun onCleared() {
        audio.release()
        super.onCleared()
    }
}
