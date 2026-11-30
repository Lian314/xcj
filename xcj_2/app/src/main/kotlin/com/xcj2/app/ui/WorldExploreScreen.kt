package com.xcj2.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.xcj2.app.GameScreenMode
import com.xcj2.app.GameUiState
import com.xcj2.app.GameViewModel
import com.xcj2.data.StatsRecomputer
import com.xcj2.data.XingXiuService
import com.xcj2.engine2d.WorldSurfaceView
import com.xcj2.model.ChestDefinition
import com.xcj2.model.DoorDefinition
import com.xcj2.model.NpcPlacement
import com.xcj2.model.RoomDefinition
import com.xcj2.script.PhoneChatEngine
import kotlin.math.hypot

@Composable
fun WorldExploreScreen(vm: GameViewModel, state: GameUiState) {
    val ws = state.worldState
    val room = vm.db.rooms[ws.currentRoomId] ?: vm.db.rooms.values.first()
    val unreadChats = remember(ws.unlockedChats, ws.readChats, ws.flags, ws.questStages) {
        PhoneChatEngine.unreadCount(ws, vm.db.chats)
    }
    val activeQuest = vm.db.quests[ws.currentChapter]
    val stageNum = ws.questStages[ws.currentChapter] ?: 1
    val activeStage = activeQuest?.stages?.firstOrNull { it.stageId == stageNum }
    val rawObjective = activeStage?.objective ?: activeQuest?.summary ?: "自由探索现世与星隙！"
    val cleanObjective = remember(rawObjective) {
        rawObjective
            .replace(Regex("""\[[MS]\d+\]\s*"""), "")
            .replace(Regex("""S\d{2}:R\d{2}"""), "")
            .trim()
    }

    val questTargetInRoom = remember(room.roomId, activeStage, ws.riftModeActive) {
        resolveQuestTrackerTileInRoom(room, activeStage?.tracker?.mapId, activeStage?.tracker?.x, activeStage?.tracker?.y, vm.db.rooms, ws.riftModeActive)
    }

    val leadHeroId = ws.activePartyIds.firstOrNull() ?: "fang"
    val leadDef = vm.db.heroes[leadHeroId]
    val leadRt = ws.heroes[leadHeroId]
    val aura = remember(ws.ownedXingXiu) { XingXiuService.evaluateFourSymbolAura(ws, vm.db) }
    val leadStats = remember(leadDef, leadRt, aura) {
        if (leadDef != null && leadRt != null) StatsRecomputer.recompute(leadDef, leadRt, vm.db, aura) else null
    }
    val maxHp = leadStats?.maxHp ?: 320
    val curHp = leadRt?.currentHp ?: maxHp
    val maxMp = leadStats?.maxMp ?: 140
    val curMp = leadRt?.currentMp ?: maxMp

    val nearInteractionLabel = remember(room.roomId, ws.playerX, ws.playerY, ws.openedChests, ws.riftModeActive) {
        val px = ws.playerX
        val py = ws.playerY
        when {
            room.npcs.any { hypot((it.x - px).toDouble(), (it.y - py).toDouble()) <= 3.0 } -> "对话"
            room.chests.any { it.chestId !in ws.openedChests && (it.tier != "RIFT" || ws.riftModeActive) && hypot((it.x - px).toDouble(), (it.y - py).toDouble()) <= 2.5 } -> "开箱"
            room.doors.any { (!it.requireRift || ws.riftModeActive) && hypot((it.x - px).toDouble(), (it.y - py).toDouble()) <= 2.5 } -> "前往"
            else -> null
        }
    }

    val speedMult = remember(ws.activePartyIds, ws.heroes, ws.ownedXingXiu) {
        vm.computeWorldSpeedMultiplier(ws)
    }
    var worldViewRef by remember { mutableStateOf<WorldSurfaceView?>(null) }

    val hideWorldHud = state.dialogue != null || state.showFastTravelModal || state.screenMode != GameScreenMode.WORLD_EXPLORE

    Box(modifier = Modifier.fillMaxSize()) {
        // 60 FPS Hardware-Accelerated 2D World SurfaceView (real baked Part 1 HD & painted maps)
        AndroidView(
            factory = { ctx ->
                WorldSurfaceView(ctx).apply {
                    doorLabelResolver = { id -> vm.db.rooms[id]?.roomName ?: "未知去处" }
                    listener = object : WorldSurfaceView.WorldInteractionListener {
                        override fun onInteractNpc(npc: NpcPlacement) = vm.interactNpc(npc)
                        override fun onOpenChest(chest: ChestDefinition) = vm.openChest(chest)
                        override fun onEnterDoor(door: DoorDefinition) = vm.enterDoor(door)
                        override fun onPlayerTileMoved(tx: Int, ty: Int) = vm.updatePlayerTile(tx, ty)
                    }
                    bindRoom(room, ws.playerX, ws.playerY, ws.openedChests, ws.riftModeActive, ws.swordFlightActive, speedMult)
                    setPartyVisuals(ws.activePartyIds)
                    setQuestTrackerTarget(questTargetInRoom?.first, questTargetInRoom?.second)
                    worldViewRef = this
                }
            },
            update = { view ->
                view.bindRoom(room, ws.playerX, ws.playerY, ws.openedChests, ws.riftModeActive, ws.swordFlightActive, speedMult)
                view.updateDynamicFlags(ws.openedChests, ws.riftModeActive, ws.swordFlightActive, speedMult)
                view.setPartyVisuals(ws.activePartyIds)
                view.setQuestTrackerTarget(questTargetInRoom?.first, questTargetInRoom?.second)
            },
            modifier = Modifier.fillMaxSize()
        )

        // Part 1 Rule (`HeroControl.java:1067`): Hide ALL World HUD when Dialogue / Modals / Overlays are open!
        if (!hideWorldHud) {
            // Top-Left: Featherweight Boutique Obsidian-Silk Crest (leaves maximum viewport open to the 2D world!)
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(start = 12.dp, top = 10.dp)
                    .widthIn(max = 316.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xD4140E0A), Color(0xB818120D), Color(0x4018120D))
                        ),
                        RoundedCornerShape(topStart = 26.dp, bottomStart = 26.dp, topEnd = 6.dp, bottomEnd = 6.dp)
                    )
                    .border(
                        width = 0.8.dp,
                        brush = Brush.horizontalGradient(
                            listOf(Color(0xD8DFC285), Color(0x66C7A86B), Color.Transparent)
                        ),
                        shape = RoundedCornerShape(topStart = 26.dp, bottomStart = 26.dp, topEnd = 6.dp, bottomEnd = 6.dp)
                    )
                    .clickable { vm.openSystemMenu(0) }
                    .padding(start = 4.dp, end = 16.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                PortraitAvatar(
                    portraitKey = leadDef?.portraitKey ?: "hero_fang",
                    fallbackLabel = leadDef?.name ?: "方天涯",
                    modifier = Modifier.size(44.dp),
                    borderColor = Color(0xFFE5C885),
                    circle = true
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GuofengThickText(
                            text = "${room.sceneName} · ${room.roomName}",
                            fontSize = 13.sp,
                            color = Color(0xFFFFEDC0),
                            maxLines = 1
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        GuofengStatBar(curHp, maxHp, GuofengBarKind.HP, modifier = Modifier.width(68.dp), height = 6.dp, showOrnateFrame = false)
                        GuofengStatBar(curMp, maxMp, GuofengBarKind.MP, modifier = Modifier.width(54.dp), height = 6.dp, showOrnateFrame = false)
                        Text(
                            text = "宿${ws.xingXiuCount}/28 · ${ws.gold}两",
                            color = Color(0xFF8BEAD8),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                    Text(
                        text = cleanObjective,
                        color = Color(0xDDECE1C8),
                        fontSize = 10.5.sp,
                        maxLines = 1
                    )
                }
            }

            // Top-Right: Unified Boutique Obsidian-Jade & Gold Medallions
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(end = 12.dp, top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GuofengMedallionButton(
                    label = if (ws.riftModeActive) "里界" else "星瞳",
                    icon = GuofengHudIcon.EYE,
                    active = ws.riftModeActive,
                    size = 44.dp,
                    onClick = { vm.toggleRiftMode() }
                )
                GuofengMedallionButton(
                    label = "星宿群",
                    icon = GuofengHudIcon.CHAT,
                    badgeCount = unreadChats,
                    size = 44.dp,
                    onClick = { vm.openPhoneChat() }
                )
                GuofengMedallionButton(
                    label = "传送",
                    icon = GuofengHudIcon.COMPASS,
                    size = 44.dp,
                    onClick = { vm.setShowFastTravel(true) }
                )
                GuofengMedallionButton(
                    label = "菜单",
                    icon = GuofengHudIcon.MENU,
                    accentCrimson = true,
                    size = 44.dp,
                    onClick = { vm.openSystemMenu() }
                )
            }

            // Bottom-Left: Quick-Save Boutique Seal Medallion
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(start = 14.dp, bottom = 12.dp)
            ) {
                GuofengMedallionButton(
                    label = "快存",
                    icon = GuofengHudIcon.SAVE,
                    size = 44.dp,
                    onClick = { vm.saveToSlot("SLOT_1") }
                )
            }

            // Bottom-Right: Context-aware Interaction + Encounter + Sword-Flight Medallions
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(end = 14.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                if (nearInteractionLabel != null) {
                    GuofengMedallionButton(
                        label = nearInteractionLabel,
                        icon = GuofengHudIcon.INTERACT,
                        accentCrimson = true,
                        size = 52.dp,
                        onClick = { worldViewRef?.interactNearest() }
                    )
                }
                if (!room.isSafeZone) {
                    GuofengMedallionButton(
                        label = "巡敌",
                        icon = GuofengHudIcon.BATTLE,
                        size = 44.dp,
                        onClick = { vm.triggerWildEncounter() }
                    )
                }
                GuofengMedallionButton(
                    label = if (ws.swordFlightActive) "御剑中" else "御剑",
                    icon = GuofengHudIcon.SWORD,
                    active = ws.swordFlightActive,
                    size = 44.dp,
                    onClick = { vm.toggleSwordFlight() }
                )
            }
        }

        // Fast Travel Modal (`GuofengParchmentBox` + `GuofengScrollBanner` + `GuofengReturnButton`, Zero Raw IDs!)
        if (state.showFastTravelModal) {
            val anchorRooms = remember(vm.db.rooms) { vm.db.rooms.values.filter { it.hasFastTravelAnchor } }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x990D0805))
                    .clickable(enabled = true) {},
                contentAlignment = Alignment.Center
            ) {
                GuofengParchmentBox(
                    modifier = Modifier.widthIn(max = 580.dp).heightIn(max = 420.dp).padding(20.dp),
                    contentPadding = PaddingValues(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GuofengThickText(
                                text = "星轨缩地传送（十六界域锚点）",
                                fontSize = 17.sp,
                                color = GuofengColors.ImperialGold
                            )
                            GuofengReturnButton(onClick = { vm.setShowFastTravel(false) }, size = 40.dp)
                        }
                        LazyColumn(
                            modifier = Modifier.weight(1f, fill = false).heightIn(max = 300.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(anchorRooms) { r ->
                                GuofengScrollBanner(
                                    modifier = Modifier.fillMaxWidth(),
                                    selected = r.roomId == room.roomId,
                                    onClick = { vm.fastTravelToRoom(r.roomId) }
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${r.sceneName} · ${r.roomName}",
                                            color = GuofengColors.InkDark,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                        Text(
                                            text = if (r.roomId == room.roomId) "当前所在" else "传送 ▶",
                                            color = if (r.roomId == room.roomId) GuofengColors.JadeTeal else GuofengColors.CrimsonSeal,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun resolveQuestTrackerTileInRoom(
    currentRoom: RoomDefinition,
    targetMapId: String?,
    targetX: Int?,
    targetY: Int?,
    allRooms: Map<String, RoomDefinition>,
    riftActive: Boolean
): Pair<Int, Int>? {
    if (targetMapId.isNullOrBlank()) return null
    if (targetMapId == currentRoom.roomId && targetX != null && targetY != null) {
        return targetX to targetY
    }
    // Find shortest door path toward targetMapId via BFS to aim the Part 1 red tracker arrow at the right exit door
    val queue = ArrayDeque<Pair<String, DoorDefinition>>()
    val visited = HashSet<String>().apply { add(currentRoom.roomId) }
    for (door in currentRoom.doors) {
        if (door.requireRift && !riftActive) continue
        if (door.targetRoomId == targetMapId) return door.x to door.y
        if (visited.add(door.targetRoomId)) {
            queue.add(door.targetRoomId to door)
        }
    }
    while (queue.isNotEmpty()) {
        val (rid, firstDoor) = queue.removeFirst()
        val r = allRooms[rid] ?: continue
        for (d in r.doors) {
            if (d.targetRoomId == targetMapId) return firstDoor.x to firstDoor.y
            if (visited.add(d.targetRoomId)) {
                queue.add(d.targetRoomId to firstDoor)
            }
        }
    }
    return null
}
