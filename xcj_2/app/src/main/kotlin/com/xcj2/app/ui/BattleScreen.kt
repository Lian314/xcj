package com.xcj2.app.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xcj2.app.GameUiState
import com.xcj2.app.GameViewModel
import com.xcj2.battle.*
import com.xcj2.data.InventoryManager
import com.xcj2.model.CombatantId
import com.xcj2.model.Element
import com.xcj2.model.TargetScope
import kotlinx.coroutines.delay

private enum class BattleSubPanel { MAIN, SKILLS, COMBOS, ITEMS, SWAP }

private data class FloatingDelta(
    val key: Long,
    val combatantId: CombatantId,
    val text: String,
    val isHeal: Boolean
)

@Composable
fun BattleScreen(vm: GameViewModel, state: GameUiState) {
    val battle = state.activeBattle ?: return
    val currentActorId = battle.currentActorId()
    val currentActor = currentActorId?.let { battle.findCombatant(it) }
    val isPlayerTurn = currentActor?.isAlly == true && battle.outcome == BattleOutcome.ONGOING

    val context = LocalContext.current
    val currentRoom = vm.db.rooms[state.worldState.currentRoomId]
    val backdropPath = remember(currentRoom?.sceneId, state.worldState.riftModeActive, battle.isBossBattle) {
        AssetBitmapCache.resolveBattleBackdrop(currentRoom?.sceneId, state.worldState.riftModeActive, battle.isBossBattle)
    }
    val backdropBmp = remember(backdropPath) { AssetBitmapCache.load(context, backdropPath) }
    val wheelBmp = rememberAssetBitmap("legacy_ported/sprites/spr_59_f4.png")
    val barPanelBmp = rememberAssetBitmap("legacy_ported/sprites/spr_59_f10.png")

    var selectedEnemyId by remember(battle.battleId) {
        mutableStateOf(battle.enemies.firstOrNull { it.isAlive }?.id)
    }
    if (selectedEnemyId == null || battle.enemies.none { it.id == selectedEnemyId && it.isAlive }) {
        selectedEnemyId = battle.enemies.firstOrNull { it.isAlive }?.id
    }
    var selectedAllyId by remember(battle.battleId) {
        mutableStateOf(battle.activeAllies.firstOrNull()?.id)
    }
    val allKnownAllies = battle.activeAllies + battle.reserveAllies
    if (selectedAllyId == null || allKnownAllies.none { it.id == selectedAllyId }) {
        selectedAllyId = battle.activeAllies.firstOrNull()?.id
    }
    var subPanel by remember(currentActorId, battle.turnNumber) { mutableStateOf(BattleSubPanel.MAIN) }
    var showFullLog by remember { mutableStateOf(false) }
    val timeline = remember(battle) { CombatCalculator.previewUpcomingTimeline(battle, 8) }

    // Floating damage/heal popup tracking
    val prevHpMap = remember(battle.battleId) { mutableStateMapOf<CombatantId, Int>() }
    val popups = remember(battle.battleId) { mutableStateListOf<FloatingDelta>() }
    LaunchedEffect(battle) {
        val allCombatants = battle.enemies + battle.activeAllies
        allCombatants.forEach { c ->
            val old = prevHpMap[c.id]
            if (old != null && old != c.currentHp) {
                val delta = c.currentHp - old
                val entry = FloatingDelta(
                    key = System.nanoTime(),
                    combatantId = c.id,
                    text = if (delta < 0) "${delta}" else "+$delta",
                    isHeal = delta > 0
                )
                popups += entry
            }
            prevHpMap[c.id] = c.currentHp
        }
        if (popups.isNotEmpty()) {
            delay(950L)
            if (popups.size > 6) {
                popups.removeRange(0, popups.size - 6)
            }
        }
    }

    val stageAnim = rememberInfiniteTransition(label = "battleAnim")
    val bobOffset by stageAnim.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "spriteBob"
    )
    val arrowBounce by stageAnim.animateFloat(
        initialValue = 0f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(tween(450, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "arrowBounce"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Full-screen Part 1 Battle Stage (`spr_57` / `spr_52`)
        if (backdropBmp != null) {
            Image(
                bitmap = backdropBmp,
                contentDescription = "战斗舞台背景",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0x88100A06),
                            Color(0x18100A06),
                            Color(0x9E120B07)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 2. Top Timeline + Turn/Aura/Log Strip
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                GuofengParchmentBox(
                    compact = true,
                    darkInk = true,
                    fillAlpha = 0.86f,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(timeline) { cid ->
                                val c = battle.findCombatant(cid)
                                if (c != null) {
                                    val isCur = cid == currentActorId
                                    val bg = when {
                                        isCur -> GuofengColors.ImperialGold
                                        c.isAlly -> Color(0xFF284846)
                                        else -> Color(0xFF6B221C)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .background(bg, RoundedCornerShape(3.dp))
                                            .border(1.dp, GuofengColors.BevelHighlight, RoundedCornerShape(3.dp))
                                            .padding(horizontal = 7.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = c.name.take(4),
                                            color = if (isCur) GuofengColors.InkDark else Color(0xFFF6EDD4),
                                            fontSize = 10.sp,
                                            fontWeight = if (isCur) FontWeight.ExtraBold else FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GuofengThickText(
                                text = "第${battle.turnNumber}合 ｜ 连携 ${battle.comboGauge}% ｜ ${battle.aura.displayName}",
                                fontSize = 11.sp,
                                color = GuofengColors.JadeBright
                            )
                            GuofengParchmentButton(
                                label = if (showFullLog) "收起战报" else "战报",
                                height = 24.dp,
                                fontSize = 10.sp,
                                onClick = { showFullLog = !showFullLog }
                            )
                        }
                    }
                }

                // Latest combat callout ticker
                state.battleLog.lastOrNull()?.let { latest ->
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .background(Color(0xAA1F150E), RoundedCornerShape(3.dp))
                            .border(1.dp, GuofengColors.BevelHighlight.copy(alpha = 0.6f), RoundedCornerShape(3.dp))
                            .padding(horizontal = 12.dp, vertical = 3.dp)
                    ) {
                        GuofengThickText(text = latest, fontSize = 11.sp, color = Color(0xFFFCEFC8), maxLines = 1)
                    }
                }
            }

            // 3. Center Isometric Arena Stage: Enemies (Left) vs Allies (Right)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // LEFT: Enemies Standing Directly on Arena Stage
                Row(
                    modifier = Modifier.weight(1.15f).fillMaxHeight(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    battle.enemies.forEachIndexed { idx, enemy ->
                        val selected = enemy.id == selectedEnemyId
                        val yStagger = if (idx % 2 == 1) (-6).dp else 6.dp
                        val latestPopup = popups.lastOrNull { it.combatantId == enemy.id }

                        Column(
                            modifier = Modifier
                                .offset(y = yStagger)
                                .widthIn(min = 116.dp, max = 165.dp)
                                .alpha(if (enemy.isAlive) 1f else 0.42f)
                                .clickable(enabled = enemy.isAlive) { selectedEnemyId = enemy.id },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            if (selected && enemy.isAlive) {
                                CroppedAssetImage(
                                    assetPath = "xcj1_hd/img_17.png",
                                    srcX = 0,
                                    srcY = 0,
                                    srcW = 66,
                                    srcH = 72,
                                    contentDescription = "目标指示",
                                    modifier = Modifier
                                        .size(16.dp)
                                        .offset(y = arrowBounce.dp)
                                        .graphicsLayer(rotationZ = 90f)
                                )
                            } else {
                                Spacer(Modifier.height(16.dp))
                            }

                            Box(contentAlignment = Alignment.Center) {
                                // Ground shadow oval
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .width(72.dp)
                                        .height(12.dp)
                                        .background(Color(0x88000000), CircleShape)
                                )
                                EnemySpriteBox(
                                    bossId = enemy.bossId,
                                    enemyId = enemy.enemyId,
                                    spriteId = enemy.spriteId,
                                    contentDescription = enemy.name,
                                    modifier = Modifier
                                        .size(if (battle.enemies.size == 1) 88.dp else 66.dp)
                                        .offset(y = (if (idx % 2 == 0) bobOffset else -bobOffset).dp)
                                )
                                if (latestPopup != null) {
                                    GuofengThickText(
                                        text = latestPopup.text,
                                        fontSize = 18.sp,
                                        color = if (latestPopup.isHeal) GuofengColors.JadeBright else GuofengColors.CrimsonGlow,
                                        modifier = Modifier.align(Alignment.TopEnd).offset(y = (-8).dp)
                                    )
                                }
                            }

                            // Crisp Enemy Name & Stat Crest
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xBF22160F), RoundedCornerShape(3.dp))
                                    .border(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (enemy.isStaggered) GuofengColors.ImperialGold else if (selected) GuofengColors.CrimsonGlow else GuofengColors.BevelHighlight,
                                        shape = RoundedCornerShape(3.dp)
                                    )
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                GuofengThickText(
                                    text = "${enemy.name} · ${enemy.level}级",
                                    fontSize = 11.sp,
                                    color = if (enemy.isStaggered) GuofengColors.ImperialGold else Color(0xFFFFF2D4),
                                    maxLines = 1
                                )
                                GuofengStatBar(
                                    current = enemy.currentHp,
                                    max = enemy.maxHp,
                                    kind = GuofengBarKind.HP,
                                    modifier = Modifier.fillMaxWidth(),
                                    height = 13.dp,
                                    showOrnateFrame = false,
                                    showNumbers = true
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    if (enemy.maxToughness > 0) {
                                        Text(
                                            text = if (enemy.isStaggered) "破势×1.5" else "盾${enemy.currentToughness}/${enemy.maxToughness}",
                                            color = if (enemy.isStaggered) GuofengColors.ImperialGold else GuofengColors.JadeBright,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    if (enemy.allWeaknesses.isNotEmpty()) {
                                        Text(
                                            text = "弱:${enemy.allWeaknesses.joinToString("/") { elementShortLabel(it) }}",
                                            color = Color(0xFFE9DBB4),
                                            fontSize = 9.sp,
                                            maxLines = 1
                                        )
                                    }
                                }
                                enemy.telegraphedIntent?.let { tg ->
                                    Text(
                                        text = "蓄力:${tg.skillName}",
                                        color = GuofengColors.CrimsonGlow,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                // RIGHT: Active 3 Heroes Standing on Arena Floor
                Row(
                    modifier = Modifier.weight(0.95f).fillMaxHeight(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    battle.activeAllies.forEachIndexed { idx, ally ->
                        val isCur = ally.id == currentActorId
                        val isSel = ally.id == selectedAllyId
                        val yStagger = when (idx) {
                            0 -> (-14).dp
                            1 -> 8.dp
                            else -> 24.dp
                        }
                        val spritePath = remember(ally.heroId) { resolveHeroBattleSprite(ally.heroId) }
                        val bmp = rememberAssetBitmap(spritePath)
                        val latestPopup = popups.lastOrNull { it.combatantId == ally.id }

                        Column(
                            modifier = Modifier
                                .offset(y = yStagger)
                                .alpha(if (ally.isAlive) 1f else 0.4f)
                                .clickable { selectedAllyId = ally.id },
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .width(66.dp)
                                        .height(14.dp)
                                        .background(
                                            if (isCur) GuofengColors.ImperialGold.copy(alpha = 0.55f) else Color(0x88000000),
                                            CircleShape
                                        )
                                        .then(
                                            if (isCur) Modifier.border(1.5.dp, GuofengColors.ImperialGold, CircleShape) else Modifier
                                        )
                                )
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp,
                                        contentDescription = ally.name,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .size(86.dp)
                                            .offset(y = (if (isCur) -bobOffset else bobOffset * 0.5f).dp)
                                    )
                                } else {
                                    PortraitAvatar(
                                        portraitKey = ally.heroId?.let { "hero_$it" },
                                        fallbackLabel = ally.name,
                                        modifier = Modifier.size(66.dp),
                                        circle = true
                                    )
                                }
                                if (latestPopup != null) {
                                    GuofengThickText(
                                        text = latestPopup.text,
                                        fontSize = 17.sp,
                                        color = if (latestPopup.isHeal) GuofengColors.JadeBright else GuofengColors.CrimsonGlow,
                                        modifier = Modifier.align(Alignment.TopStart)
                                    )
                                }
                            }
                            if (isSel || isCur) {
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xC020140D), RoundedCornerShape(2.dp))
                                        .border(1.dp, if (isCur) GuofengColors.ImperialGold else GuofengColors.JadeBright, RoundedCornerShape(2.dp))
                                        .padding(horizontal = 6.dp, vertical = 1.dp)
                                ) {
                                    GuofengThickText(
                                        text = if (isCur) "▶ ${ally.name}" else ally.name,
                                        fontSize = 10.sp,
                                        color = if (isCur) GuofengColors.ImperialGold else Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Bottom Part 1 Console: Hero Status Bar (`spr_59_f10` proBG[0]) + Sculpted Command Wheel (`spr_59_f5`)
            if (battle.outcome != BattleOutcome.ONGOING) {
                GuofengParchmentBox(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when (battle.outcome) {
                                BattleOutcome.VICTORY -> "凯旋大捷！获得修为 +${battle.expRewardTotal} ／ 银两 +${battle.goldRewardTotal}"
                                BattleOutcome.RETREATED_STORY -> "达成剧情突围条件，从容退走！"
                                BattleOutcome.ESCAPED -> "施展遁法，成功脱离战局"
                                else -> "全员力竭，暂且撤回休整"
                            },
                            color = GuofengColors.CrimsonSeal,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                        GuofengParchmentButton(
                            label = "继续前行",
                            crimson = true,
                            onClick = { vm.exitFinishedBattle() }
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    // Left: Part 1 `proBG[0]` Hero Status Strip
                    Box(
                        modifier = Modifier
                            .weight(1.28f)
                            .height(112.dp)
                            .background(Color(0xD622160E), RoundedCornerShape(4.dp))
                            .border(2.dp, GuofengColors.BevelOuter, RoundedCornerShape(4.dp))
                            .border(1.dp, GuofengColors.BevelHighlight, RoundedCornerShape(4.dp))
                    ) {
                        if (barPanelBmp != null) {
                            Image(
                                bitmap = barPanelBmp,
                                contentDescription = null,
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier.matchParentSize(),
                                alpha = 0.72f
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            battle.activeAllies.forEach { ally ->
                                val isAct = ally.id == currentActorId
                                val isSelAlly = ally.id == selectedAllyId
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .background(
                                            if (isAct) Color(0x885C3A16) else Color(0x6617100B),
                                            RoundedCornerShape(3.dp)
                                        )
                                        .border(
                                            width = if (isAct || isSelAlly) 1.5.dp else 1.dp,
                                            color = when {
                                                isAct -> GuofengColors.ImperialGold
                                                isSelAlly -> GuofengColors.JadeBright
                                                else -> GuofengColors.BevelHighlight.copy(alpha = 0.45f)
                                            },
                                            shape = RoundedCornerShape(3.dp)
                                        )
                                        .clickable { selectedAllyId = ally.id }
                                        .padding(5.dp),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    PortraitAvatar(
                                        portraitKey = ally.heroId?.let { "hero_$it" },
                                        fallbackLabel = ally.name,
                                        modifier = Modifier.size(44.dp),
                                        borderColor = if (isAct) GuofengColors.ImperialGold else GuofengColors.BevelHighlight,
                                        circle = true
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            GuofengThickText(
                                                text = ally.name.take(3),
                                                fontSize = 11.sp,
                                                color = if (isAct) GuofengColors.ImperialGold else Color(0xFFF7EEDB),
                                                maxLines = 1
                                            )
                                            Text(
                                                text = if (ally.defending) "[防]" else "怒${ally.sp}%",
                                                color = GuofengColors.JadeBright,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        GuofengStatBar(ally.currentHp, ally.maxHp, GuofengBarKind.HP, height = 13.dp, showNumbers = true, modifier = Modifier.fillMaxWidth())
                                        GuofengStatBar(ally.currentMp, ally.maxMp, GuofengBarKind.MP, height = 11.dp, showNumbers = true, modifier = Modifier.fillMaxWidth())
                                        val xxName = ally.equippedXingXiuId?.let { vm.db.xingXiu[it]?.name } ?: "未装星宿"
                                        Text(
                                            text = xxName,
                                            color = GuofengColors.ImperialGold,
                                            fontSize = 9.sp,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Right: Part 1 Sculpted Radial Command Wheel (`spr_59_f5`) & Wood-Grid Subpanels
                    Box(
                        modifier = Modifier
                            .weight(0.98f)
                            .heightIn(min = 112.dp, max = 148.dp)
                            .background(Color(0xDC22160F), RoundedCornerShape(4.dp))
                            .border(2.dp, GuofengColors.BevelOuter, RoundedCornerShape(4.dp))
                            .border(1.dp, GuofengColors.BevelHighlight, RoundedCornerShape(4.dp))
                            .padding(6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val playerActor = if (isPlayerTurn) currentActor else null
                        if (playerActor == null) {
                            GuofengThickText(
                                text = "敌方演武中……",
                                fontSize = 14.sp,
                                color = GuofengColors.ImperialGold
                            )
                        } else if (subPanel == BattleSubPanel.MAIN) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Left side of command deck: Sculpted Part 1 Radial Command Wheel (`spr_59_f5.png`: Top=破/合, Left=技, Center=攻, Right=物, Bottom=星)
                                Box(
                                    modifier = Modifier.size(128.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (wheelBmp != null) {
                                        Image(
                                            bitmap = wheelBmp,
                                            contentDescription = "战斗指令盘",
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    // Top: 破 (Combo Ultimate)
                                    WheelGlyphButton(
                                        label = "破",
                                        hasWheelImage = wheelBmp != null,
                                        enabled = battle.comboGauge >= 100,
                                        modifier = Modifier.align(Alignment.TopCenter),
                                        onClick = { subPanel = BattleSubPanel.COMBOS }
                                    )
                                    // Left: 技 (Skills)
                                    WheelGlyphButton(
                                        label = "技",
                                        hasWheelImage = wheelBmp != null,
                                        modifier = Modifier.align(Alignment.CenterStart),
                                        onClick = { subPanel = BattleSubPanel.SKILLS }
                                    )
                                    // Center: 攻 (Basic Attack)
                                    WheelGlyphButton(
                                        label = "攻",
                                        hasWheelImage = wheelBmp != null,
                                        crimson = true,
                                        modifier = Modifier.align(Alignment.Center),
                                        onClick = {
                                            selectedEnemyId?.let { vm.dispatchPlayerBattleAction(BattleAction.BasicAttack(it)) }
                                        }
                                    )
                                    // Right: 物 (Items)
                                    WheelGlyphButton(
                                        label = "物",
                                        hasWheelImage = wheelBmp != null,
                                        modifier = Modifier.align(Alignment.CenterEnd),
                                        onClick = { subPanel = BattleSubPanel.ITEMS }
                                    )
                                    // Bottom: 星 (XingXiu Summon)
                                    val canSummon = playerActor.canManualSummonXingXiu()
                                    WheelGlyphButton(
                                        label = "星",
                                        hasWheelImage = wheelBmp != null,
                                        enabled = canSummon,
                                        modifier = Modifier.align(Alignment.BottomCenter),
                                        onClick = {
                                            val xxSkill = playerActor.equippedXingXiuId?.let { vm.db.xingXiu[it]?.activeSkillId }?.let { vm.db.skills[it] }
                                            val isAllyTarget = xxSkill?.targetScope in setOf(TargetScope.SINGLE_ALLY, TargetScope.DEAD_ALLY)
                                            val target = if (isAllyTarget) selectedAllyId else selectedEnemyId
                                            vm.dispatchPlayerBattleAction(BattleAction.SummonXingXiu(target))
                                        }
                                    )
                                }

                                // Right side of command deck: 换人 / 防御 / 撤离
                                Column(
                                    modifier = Modifier.weight(1f).fillMaxHeight(),
                                    verticalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    GuofengMenuStrip(
                                        label = "换人",
                                        selected = false,
                                        height = 32.dp,
                                        fontSize = 12.sp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .alpha(if (battle.reserveAllies.any { it.isAlive } && playerActor.swapCooldown == 0 && !playerActor.hasSwappedThisTurn) 1f else 0.42f),
                                        onClick = {
                                            if (battle.reserveAllies.any { it.isAlive } && playerActor.swapCooldown == 0 && !playerActor.hasSwappedThisTurn) {
                                                subPanel = BattleSubPanel.SWAP
                                            }
                                        }
                                    )
                                    GuofengMenuStrip(
                                        label = "防御",
                                        selected = false,
                                        height = 32.dp,
                                        fontSize = 12.sp,
                                        modifier = Modifier.fillMaxWidth(),
                                        onClick = { vm.dispatchPlayerBattleAction(BattleAction.Defend) }
                                    )
                                    val canFlee = battle.allowFlee && !battle.isBossBattle
                                    GuofengMenuStrip(
                                        label = "撤离",
                                        selected = false,
                                        height = 32.dp,
                                        fontSize = 12.sp,
                                        modifier = Modifier.fillMaxWidth().alpha(if (canFlee) 1f else 0.42f),
                                        onClick = { if (canFlee) vm.dispatchPlayerBattleAction(BattleAction.Flee) }
                                    )
                                }
                            }
                        } else {
                            // Carved Wood Grid Subpanels (SKILLS / COMBOS / ITEMS / SWAP) + Ruby Return Button
                            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    GuofengThickText(
                                        text = when (subPanel) {
                                            BattleSubPanel.SKILLS -> "${playerActor.name} · 法术技艺"
                                            BattleSubPanel.COMBOS -> "星轨合击绝学"
                                            BattleSubPanel.ITEMS -> "囊中丹药道具"
                                            BattleSubPanel.SWAP -> "替补奇兵换阵"
                                            else -> ""
                                        },
                                        fontSize = 12.sp,
                                        color = GuofengColors.ImperialGold
                                    )
                                    GuofengReturnButton(onClick = { subPanel = BattleSubPanel.MAIN }, size = 28.dp)
                                }

                                LazyRow(
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    when (subPanel) {
                                        BattleSubPanel.SKILLS -> {
                                            items(playerActor.skillIds) { skId ->
                                                val sk = vm.db.skills[skId]
                                                if (sk != null) {
                                                    val mpNeed = CombatCalculator.effectiveMpCost(playerActor, sk.mpCost)
                                                    val enoughMp = playerActor.currentMp >= mpNeed
                                                    val allyTargeted = sk.targetScope in setOf(TargetScope.SINGLE_ALLY, TargetScope.DEAD_ALLY)
                                                    val deadFallback = allKnownAllies.firstOrNull { !it.isAlive }?.id
                                                    val target = when (sk.targetScope) {
                                                        TargetScope.DEAD_ALLY -> deadFallback ?: selectedAllyId
                                                        TargetScope.SINGLE_ALLY -> selectedAllyId ?: playerActor.id
                                                        else -> selectedEnemyId
                                                    }
                                                    GuofengParchmentButton(
                                                        label = "${sk.name}(${mpNeed})" + if (allyTargeted) "[友]" else "",
                                                        enabled = enoughMp,
                                                        fontSize = 11.sp,
                                                        height = 46.dp,
                                                        onClick = {
                                                            vm.dispatchPlayerBattleAction(BattleAction.UseSkill(skId, target))
                                                            subPanel = BattleSubPanel.MAIN
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                        BattleSubPanel.COMBOS -> {
                                            val combos = vm.db.skills.values
                                                .filter { it.id.startsWith("CB") }
                                                .sortedByDescending { vm.isComboAvailable(it.id) }
                                            items(combos) { cb ->
                                                val avail = vm.isComboAvailable(cb.id)
                                                GuofengParchmentButton(
                                                    label = cb.name,
                                                    crimson = true,
                                                    enabled = avail,
                                                    fontSize = 11.sp,
                                                    height = 46.dp,
                                                    onClick = {
                                                        vm.dispatchPlayerBattleAction(BattleAction.ComboUltimate(cb.id, emptyList(), selectedEnemyId))
                                                        subPanel = BattleSubPanel.MAIN
                                                    }
                                                )
                                            }
                                        }
                                        BattleSubPanel.ITEMS -> {
                                            val usable = battle.inventory.entries.filter { (id, qty) ->
                                                val def = vm.db.consumables[id]
                                                qty > 0 && def != null && InventoryManager.isBattleUsable(def)
                                            }
                                            val deadAlly = allKnownAllies.firstOrNull { !it.isAlive }
                                            items(usable.toList()) { (itemId, qty) ->
                                                val item = vm.db.consumables[itemId]!!
                                                val target = when {
                                                    item.revive -> deadAlly?.id ?: selectedAllyId ?: playerActor.id
                                                    else -> selectedAllyId ?: playerActor.id
                                                }
                                                val canUse = !item.revive || item.allAllies || deadAlly != null
                                                GuofengParchmentButton(
                                                    label = "${item.name}×$qty",
                                                    enabled = canUse,
                                                    fontSize = 11.sp,
                                                    height = 46.dp,
                                                    onClick = {
                                                        vm.dispatchPlayerBattleAction(BattleAction.UseItem(itemId, target))
                                                        subPanel = BattleSubPanel.MAIN
                                                    }
                                                )
                                            }
                                        }
                                        BattleSubPanel.SWAP -> {
                                            items(battle.reserveAllies.filter { it.isAlive }) { resAlly ->
                                                GuofengParchmentButton(
                                                    label = "换上 ${resAlly.name}",
                                                    crimson = true,
                                                    fontSize = 12.sp,
                                                    height = 46.dp,
                                                    onClick = {
                                                        vm.dispatchPlayerBattleAction(BattleAction.SwapReserve(resAlly.id))
                                                        subPanel = BattleSubPanel.MAIN
                                                    }
                                                )
                                            }
                                        }
                                        else -> Unit
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Optional Full Battle Log Scroll Modal
        if (showFullLog) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x880D0805))
                    .clickable(enabled = true) {},
                contentAlignment = Alignment.Center
            ) {
                GuofengParchmentBox(
                    modifier = Modifier.widthIn(max = 520.dp).heightIn(max = 360.dp).padding(20.dp),
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GuofengThickText("战局实录", fontSize = 16.sp, color = GuofengColors.ImperialGold)
                            GuofengReturnButton(onClick = { showFullLog = false }, size = 36.dp)
                        }
                        LazyColumn(
                            modifier = Modifier.heightIn(max = 260.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(state.battleLog.reversed()) { line ->
                                Text(line, color = GuofengColors.InkDark, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WheelGlyphButton(
    label: String,
    modifier: Modifier = Modifier,
    hasWheelImage: Boolean = false,
    crimson: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .then(
                if (hasWheelImage) {
                    Modifier.background(
                        if (!enabled) Color(0x9916100C) else Color.Transparent,
                        CircleShape
                    )
                } else {
                    Modifier
                        .alpha(if (enabled) 1f else 0.42f)
                        .background(if (crimson) GuofengColors.CrimsonSeal else Color(0xD82F2117), CircleShape)
                        .border(1.5.dp, if (crimson) GuofengColors.ImperialGold else GuofengColors.BevelHighlight, CircleShape)
                }
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (!hasWheelImage) {
            GuofengThickText(
                text = label,
                fontSize = 13.sp,
                color = if (crimson) GuofengColors.ImperialGold else Color(0xFFFDF0CE)
            )
        }
    }
}

private fun elementShortLabel(el: Element): String = when (el) {
    Element.PHYSICAL -> "物"
    Element.GOLD -> "金"
    Element.WOOD -> "木"
    Element.WATER -> "水"
    Element.FIRE -> "火"
    Element.EARTH -> "土"
    Element.YIN -> "阴"
    Element.YANG -> "阳"
    Element.COMPOSITE -> "合"
    Element.NONE -> "无"
}

private fun resolveHeroBattleSprite(heroId: String?): String = when (heroId?.lowercase()) {
    "fang" -> "legacy_ported/sprites/spr_0_f0.png"
    "xiyu" -> "legacy_ported/sprites/spr_1_f0.png"
    "wanqing" -> "legacy_ported/sprites/spr_2_f0.png"
    "lu" -> "legacy_ported/sprites/spr_12_f0.png"
    "muyunfeng" -> "legacy_ported/sprites/spr_64_f0.png"
    "su" -> "legacy_ported/sprites/spr_65_f0.png"
    else -> "legacy_ported/sprites/spr_0_f0.png"
}
