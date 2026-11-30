package com.xcj2.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xcj2.app.GameUiState
import com.xcj2.app.GameViewModel
import com.xcj2.data.FieldRecoveryService
import com.xcj2.data.HeroGrowthCalculator
import com.xcj2.data.InventoryManager
import com.xcj2.data.StatsRecomputer
import com.xcj2.data.XingXiuService
import com.xcj2.model.Palace
import com.xcj2.model.TargetScope
import kotlin.math.max
import kotlin.math.roundToInt

private enum class Part1MenuTab(val wordIdx: Int, val label: String) {
    STATUS(0, "状态"),
    MAGIC(1, "法术"),
    XINGXIU(2, "星宿"),
    ITEMS(3, "道具"),
    QUESTS(4, "任务"),
    WORKSHOP(5, "炼化"),
    SYSTEM(6, "系统")
}

private fun saveSlotLabel(slotId: String): String = when (slotId) {
    "AUTO" -> "自动画卷"
    "SLOT_1" -> "画卷一"
    "SLOT_2" -> "画卷二"
    "SLOT_3" -> "画卷三"
    "SLOT_4" -> "画卷四"
    "SLOT_5" -> "画卷五"
    "SLOT_6" -> "画卷六"
    "SLOT_7" -> "画卷七"
    "SLOT_8" -> "画卷八"
    "SLOT_9" -> "画卷九"
    "SLOT_10" -> "画卷十"
    else -> slotId
}

@Composable
fun SystemMenuScreen(vm: GameViewModel, state: GameUiState) {
    var tab by remember(state.initialMenuTabIndex) {
        mutableStateOf(Part1MenuTab.entries.getOrElse(state.initialMenuTabIndex) { Part1MenuTab.STATUS })
    }
    val ws = state.worldState
    val aura = remember(ws.ownedXingXiu) { XingXiuService.evaluateFourSymbolAura(ws, vm.db) }
    val menuBg = rememberAssetBitmap("xcj1_hd/img_41.png")
    val tabSelPlate = rememberAssetBitmap("xcj1_hd/img_702.png")
    val tabUnselPlate = rememberAssetBitmap("xcj1_hd/img_703.png")

    Box(modifier = Modifier.fillMaxSize()) {
        // Part 1 `MenuUI.render`: img_41.png IS the open menu canvas itself (no opaque tan box covering it!)
        if (menuBg != null) {
            Image(
                bitmap = menuBg,
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(Modifier.fillMaxSize().background(Color(0xFFDCD8CD)))
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(start = 10.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left Dark-Indigo Margin: All 7 Part 1 Vertical Calligraphy Tabs (`img_702/703` + `img_404/405`) at natural aspect
            Column(
                modifier = Modifier
                    .width(114.dp)
                    .fillMaxHeight()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Part1MenuTab.entries.forEach { t ->
                    val isSel = tab == t
                    val plateBmp = if (isSel) tabSelPlate else tabUnselPlate
                    val wordAsset = if (isSel) "xcj1_hd/img_405.png" else "xcj1_hd/img_404.png"
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .clickable {
                                vm.audio.playSfx("sfx_1")
                                tab = t
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (plateBmp != null) {
                            Image(
                                bitmap = plateBmp,
                                contentDescription = t.label,
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .background(if (isSel) GuofengColors.CrimsonSeal else GuofengColors.InkDark)
                                    .border(1.dp, GuofengColors.BevelHighlight)
                            )
                        }
                        CroppedAssetImage(
                            assetPath = wordAsset,
                            srcX = 0,
                            srcY = t.wordIdx * 76,
                            srcW = 160,
                            srcH = 76,
                            contentDescription = t.label,
                            modifier = Modifier.fillMaxWidth(0.76f).fillMaxHeight(0.78f)
                        )
                    }
                }
            }

            // Right Bright Dragon-Constellation Scroll Canvas (`img_41.png` directly!)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(top = 6.dp, bottom = 4.dp, end = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when (tab) {
                        Part1MenuTab.STATUS -> StatusTab(vm, state)
                        Part1MenuTab.MAGIC -> MagicTab(vm, state)
                        Part1MenuTab.XINGXIU -> XingXiuTab(vm, state)
                        Part1MenuTab.ITEMS -> ItemsTab(vm, state)
                        Part1MenuTab.QUESTS -> QuestsTab(vm, state)
                        Part1MenuTab.WORKSHOP -> WorkshopTab(vm, state)
                        Part1MenuTab.SYSTEM -> SystemTab(vm, state)
                    }
                }

                // Part 1 Bottom Money & StarStone Display (`MenuUI.drawMoney`)
                Row(
                    modifier = Modifier
                        .background(Color(0xE8F2ECD9), RoundedCornerShape(4.dp))
                        .border(0.9.dp, Color(0xBB8B6F47), RoundedCornerShape(4.dp))
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("银两：${ws.gold}", color = GuofengColors.InkDark, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                    Text("星石：${ws.starStone}", color = Color(0xFF145096), fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                    Text("星宿：${ws.xingXiuCount}/28", color = GuofengColors.CrimsonSeal, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                    Text("阵眼：${aura.displayName}", color = Color(0xFF18685C), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }

        // Top-Right ONLY: Floating Glossy Ruby-Red Return Button (`img_12.png`, matching MenuUI.drawReturn)
        GuofengReturnButton(
            onClick = { vm.closeOverlayToWorld() },
            size = 46.dp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(top = 8.dp, end = 12.dp)
        )
    }
}

@Composable
private fun StatusTab(vm: GameViewModel, state: GameUiState) {
    val ws = state.worldState
    val aura = XingXiuService.evaluateFourSymbolAura(ws, vm.db)
    val unlockedHeroes = ws.heroes.values.filter { it.unlocked }
    var selectedIdx by remember(unlockedHeroes.size) { mutableIntStateOf(0) }
    val heroRt = unlockedHeroes.getOrNull(selectedIdx.coerceIn(0, (unlockedHeroes.size - 1).coerceAtLeast(0))) ?: return
    val def = vm.db.heroes[heroRt.heroId] ?: return
    val stats = StatsRecomputer.recompute(def, heroRt, vm.db, aura)
    val isActive = heroRt.heroId in ws.activePartyIds
    val weaponName = heroRt.equipment.weapon?.let { eq ->
        "${vm.db.weapons[eq.weaponId]?.name ?: eq.weaponId} +${eq.enhanceLevel}"
    } ?: "空"
    val xxName = heroRt.equippedXingXiuId?.let { vm.db.xingXiu[it]?.name } ?: "未装星宿"

    val mantras = XingXiuService.unlockedMantras(ws, vm.db)
    val armorInBag = ws.inventory.entries.filter { (id, qty) -> qty > 0 && id in vm.db.armorPieces }
    val permPills = ws.inventory.entries.filter { (id, qty) ->
        qty > 0 && !vm.db.consumables[id]?.permStatType.isNullOrBlank()
    }

    Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        // Left: Hero Switcher + Attributes + Equipment + Mantras directly over img_41.png
        Column(modifier = Modifier.weight(1.35f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Hero Switch Bar with `img_17.png` Gold Arrows (Left = ◀ srcX=0, Right = ▶ srcX=66)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CroppedAssetImage(
                        assetPath = "xcj1_hd/img_17.png",
                        srcX = 66,
                        srcY = 0,
                        srcW = 66,
                        srcH = 72,
                        contentDescription = "上一位",
                        modifier = Modifier.size(28.dp).clickable {
                            selectedIdx = (selectedIdx - 1 + unlockedHeroes.size) % unlockedHeroes.size
                        }
                    )
                    Text(
                        text = "${if (isActive) "【出战】" else "【替补】"} ${def.name} · Lv.${heroRt.level}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isActive) Color(0xFF8F1E16) else Color(0xFF2B211A)
                    )
                    CroppedAssetImage(
                        assetPath = "xcj1_hd/img_17.png",
                        srcX = 0,
                        srcY = 0,
                        srcW = 66,
                        srcH = 72,
                        contentDescription = "下一位",
                        modifier = Modifier.size(28.dp).clickable {
                            selectedIdx = (selectedIdx + 1) % unlockedHeroes.size
                        }
                    )
                }
                GuofengParchmentButton(
                    label = if (isActive) "调入替补" else "调为出战",
                    crimson = !isActive,
                    height = 32.dp,
                    fontSize = 11.sp,
                    onClick = { vm.toggleHeroPartySlot(heroRt.heroId) }
                )
            }

            // Hero Pill Selector Row
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(unlockedHeroes.indices.toList()) { i ->
                    val h = unlockedHeroes[i]
                    val hName = vm.db.heroes[h.heroId]?.name ?: h.heroId
                    GuofengMenuStrip(
                        label = hName,
                        selected = i == selectedIdx,
                        height = 30.dp,
                        fontSize = 11.sp,
                        modifier = Modifier.width(74.dp),
                        onClick = { selectedIdx = i }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item {
                    GuofengScrollBanner(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("气血", color = GuofengColors.InkDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                GuofengStatBar(heroRt.currentHp, stats.maxHp, GuofengBarKind.HP, height = 14.dp, showNumbers = true, modifier = Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("灵力", color = GuofengColors.InkDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                GuofengStatBar(heroRt.currentMp, stats.maxMp, GuofengBarKind.MP, height = 14.dp, showNumbers = true, modifier = Modifier.weight(1f))
                            }
                            Text(
                                text = "物攻 ${stats.pAtk} ｜ 法攻 ${stats.mAtk} ｜ 物防 ${stats.pDef} ｜ 法防 ${stats.mDef} ｜ 速 ${stats.spd}",
                                color = GuofengColors.InkDark,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                                Text(
                                    text = "兵刃（${def.weaponType.displayName}）：$weaponName ｜ 护佑星宿：$xxName",
                                    color = GuofengColors.CrimsonSeal,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                // Part 1 `img_141.png` / `img_145.png` carved equipment & XingXiu slot showcase
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Part1SlotBadge(label = "兵刃", value = "+${heroRt.equipment.weapon?.enhanceLevel ?: 0}", highlight = true)
                                    Part1SlotBadge(label = "护甲", value = heroRt.equipment.armor?.let { "已穿" } ?: "空", highlight = heroRt.equipment.armor != null)
                                    Part1SlotBadge(label = "星宿", value = if (heroRt.equippedXingXiuId != null) xxName.take(3) else "未装", highlight = heroRt.equippedXingXiuId != null)
                                    Part1SlotBadge(label = "心法", value = "${heroRt.equippedMantras.size}/4", highlight = heroRt.equippedMantras.isNotEmpty())
                                }
                            if (stats.activeSetBonuses.isNotEmpty()) {
                                Text(
                                    text = "激活套装：${stats.activeSetBonuses.joinToString("、")}",
                                    color = Color(0xFF492B74),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                if (armorInBag.isNotEmpty()) {
                    item {
                        Text("行囊防具更替", color = GuofengColors.CrimsonSeal, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(armorInBag) { (pieceId, qty) ->
                                val piece = vm.db.armorPieces[pieceId] ?: return@items
                                GuofengParchmentButton(
                                    label = "换:${piece.name}(${piece.reqLevel}级)×$qty",
                                    enabled = heroRt.level >= piece.reqLevel,
                                    height = 32.dp,
                                    fontSize = 11.sp,
                                    onClick = { vm.equipArmorPiece(heroRt.heroId, pieceId) }
                                )
                            }
                        }
                    }
                }

                if (permPills.isNotEmpty()) {
                    item {
                        Text("灵丹洗髓秘药", color = GuofengColors.CrimsonSeal, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(permPills) { (itemId, qty) ->
                                val pill = vm.db.consumables[itemId] ?: return@items
                                GuofengParchmentButton(
                                    label = "服:${pill.name}×$qty",
                                    crimson = true,
                                    height = 32.dp,
                                    fontSize = 11.sp,
                                    onClick = { vm.usePermStatPill(heroRt.heroId, itemId) }
                                )
                            }
                        }
                    }
                }

                if (mantras.isNotEmpty()) {
                    item {
                        Text("心法印诀装配", color = GuofengColors.CrimsonSeal, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(mantras) { mId ->
                                val equipped = mId in heroRt.equippedMantras
                                val mName = vm.db.statusEffects[mId]?.name ?: mId
                                GuofengMenuStrip(
                                    label = (if (equipped) "✓ " else "") + mName,
                                    selected = equipped,
                                    height = 32.dp,
                                    fontSize = 11.sp,
                                    modifier = Modifier.widthIn(min = 96.dp),
                                    onClick = { vm.toggleHeroMantra(heroRt.heroId, mId) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Right: Borderless Transparent-Background Standing Portrait directly on `img_41.png` (`MenuUI.heroHead`)
        Box(
            modifier = Modifier
                .weight(0.68f)
                .fillMaxHeight(),
            contentAlignment = Alignment.BottomEnd
        ) {
            StandingPortraitImage(
                portraitKey = def.portraitKey,
                fallbackLabel = def.name,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun MagicTab(vm: GameViewModel, state: GameUiState) {
    val ws = state.worldState
    val aura = XingXiuService.evaluateFourSymbolAura(ws, vm.db)
    val unlockedHeroes = ws.heroes.values.filter { it.unlocked }
    var casterIdx by remember(unlockedHeroes.size) { mutableIntStateOf(0) }
    var healTargetId by remember(unlockedHeroes.size) {
        mutableStateOf(ws.activePartyIds.firstOrNull() ?: unlockedHeroes.firstOrNull()?.heroId ?: "fang")
    }
    val casterRt = unlockedHeroes.getOrNull(casterIdx.coerceIn(0, (unlockedHeroes.size - 1).coerceAtLeast(0))) ?: return
    val casterDef = vm.db.heroes[casterRt.heroId] ?: return
    val stats = StatsRecomputer.recompute(casterDef, casterRt, vm.db, aura)
    val skills = HeroGrowthCalculator.unlockedSkills(casterDef, casterRt.level).mapNotNull { vm.db.skills[it] }

    Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(modifier = Modifier.weight(1.35f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(end = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                    items(unlockedHeroes.indices.toList()) { i ->
                        val h = unlockedHeroes[i]
                        val name = vm.db.heroes[h.heroId]?.name ?: h.heroId
                        GuofengMenuStrip(
                            label = name,
                            selected = i == casterIdx,
                            height = 34.dp,
                            fontSize = 12.sp,
                            modifier = Modifier.width(80.dp),
                            onClick = { casterIdx = i }
                        )
                    }
                }
                Text(
                    text = "灵力 ${casterRt.currentMp}/${stats.maxMp}",
                    color = Color(0xFF145096),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp
                )
            }

            // Heal Target Selector for Out-of-Battle Healing Spells
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                item { Text("施疗对象：", color = GuofengColors.CrimsonSeal, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                items(unlockedHeroes) { h ->
                    val d = vm.db.heroes[h.heroId] ?: return@items
                    val st = StatsRecomputer.recompute(d, h, vm.db, aura)
                    GuofengMenuStrip(
                        label = "${d.name} ${h.currentHp}/${st.maxHp}",
                        selected = healTargetId == h.heroId,
                        height = 30.dp,
                        fontSize = 11.sp,
                        modifier = Modifier.widthIn(min = 110.dp),
                        onClick = { healTargetId = h.heroId }
                    )
                }
            }

            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(skills) { sk ->
                    val cost = max(1, (sk.mpCost * (1.0 - stats.mpCostReduceRatio)).roundToInt())
                    val isFieldHeal = FieldRecoveryService.isFieldHealSkill(sk)
                    val scopeTag = when (sk.targetScope) {
                        TargetScope.ALL_ALLIES -> "[全友]"
                        TargetScope.SELF -> "[自身]"
                        TargetScope.SINGLE_ALLY -> "[单友]"
                        else -> "[攻伐]"
                    }
                    GuofengScrollBanner(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${sk.name} $scopeTag · 耗灵 ${sk.mpCost}",
                                    color = GuofengColors.InkDark,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "威力 ${sk.coefPct}% ×${sk.hitCount}击" +
                                        (if (sk.breakValue > 0) " ｜ 破盾 ${sk.breakValue}" else "") +
                                        (if (sk.healRatio > 0.0) " ｜ 疗愈加成 ${(sk.healRatio * 100).toInt()}%" else ""),
                                    color = GuofengColors.InkMid,
                                    fontSize = 11.sp
                                )
                            }
                            if (isFieldHeal) {
                                GuofengParchmentButton(
                                    label = "战外施法(${cost}MP)",
                                    crimson = true,
                                    enabled = casterRt.currentHp > 0 && casterRt.currentMp >= cost,
                                    height = 34.dp,
                                    fontSize = 11.sp,
                                    onClick = { vm.castFieldHealSkill(casterRt.heroId, healTargetId, sk.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
        Box(modifier = Modifier.weight(0.65f).fillMaxHeight(), contentAlignment = Alignment.BottomEnd) {
            StandingPortraitImage(
                portraitKey = casterDef.portraitKey,
                fallbackLabel = casterDef.name,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun XingXiuTab(vm: GameViewModel, state: GameUiState) {
    val ws = state.worldState
    var selectedPalace by remember { mutableStateOf(Palace.EAST_QINGLONG) }
    val unlockedHeroes = ws.heroes.values.filter { it.unlocked }
    var targetHeroId by remember(ws.activePartyIds) {
        mutableStateOf(ws.activePartyIds.firstOrNull() ?: "fang")
    }
    if (unlockedHeroes.none { it.heroId == targetHeroId }) {
        targetHeroId = unlockedHeroes.firstOrNull()?.heroId ?: "fang"
    }
    val feedables = ws.inventory.entries.filter { (id, qty) ->
        val def = vm.db.consumables[id]
        qty > 0 && def != null && InventoryManager.isXingXiuFeedable(def)
    }
    var selectedFeedItemId by remember(feedables.size) { mutableStateOf(feedables.firstOrNull()?.key) }
    if (selectedFeedItemId == null || feedables.none { it.key == selectedFeedItemId }) {
        selectedFeedItemId = feedables.firstOrNull()?.key
    }
    val palaceList = vm.db.xingXiu.values.filter { it.palace == selectedPalace }.sortedBy { it.index }

    Column(modifier = Modifier.fillMaxSize().padding(end = 54.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Palace.entries.forEach { pal ->
                GuofengMenuStrip(
                    label = pal.displayName,
                    selected = selectedPalace == pal,
                    height = 34.dp,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f),
                    onClick = { selectedPalace = pal }
                )
            }
            Text("收服 ${ws.xingXiuCount}/28", color = GuofengColors.CrimsonSeal, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            item { Text("护佑主角：", color = GuofengColors.CrimsonSeal, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            items(unlockedHeroes) { h ->
                val hName = vm.db.heroes[h.heroId]?.name ?: h.heroId
                val curXx = h.equippedXingXiuId?.let { vm.db.xingXiu[it]?.name } ?: "空"
                GuofengMenuStrip(
                    label = "$hName($curXx)",
                    selected = targetHeroId == h.heroId,
                    height = 30.dp,
                    fontSize = 11.sp,
                    modifier = Modifier.widthIn(min = 104.dp),
                    onClick = { targetHeroId = h.heroId }
                )
            }
        }

        if (feedables.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                item { Text("灵食投喂：", color = GuofengColors.InkDark, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                items(feedables) { (itemId, qty) ->
                    val def = vm.db.consumables[itemId] ?: return@items
                    GuofengMenuStrip(
                        label = "${def.name}×$qty",
                        selected = selectedFeedItemId == itemId,
                        height = 28.dp,
                        fontSize = 11.sp,
                        modifier = Modifier.widthIn(min = 90.dp),
                        onClick = { selectedFeedItemId = itemId }
                    )
                }
            }
        }

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(palaceList) { xx ->
                val owned = ws.ownedXingXiu[xx.id]
                val equippedBy = unlockedHeroes.firstOrNull { it.equippedXingXiuId == xx.id }
                    ?.let { vm.db.heroes[it.heroId]?.name }
                GuofengScrollBanner(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PortraitAvatar(
                            portraitKey = "xx_${xx.id.lowercase()}",
                            fallbackLabel = xx.name,
                            modifier = Modifier.size(48.dp),
                            circle = true
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${xx.name} · ${xx.modernTitle}" + if (equippedBy != null) " [正伴:$equippedBy]" else "",
                                color = if (owned != null) GuofengColors.CrimsonSeal else GuofengColors.InkMuted,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = if (owned != null) "等级 ${owned.level} ｜ 灵契 ${owned.ap}/100 ｜ 情谊 ${owned.affection}" else "未收服（${xx.fallbackHint}）",
                                color = if (owned != null) GuofengColors.InkDark else GuofengColors.InkMuted,
                                fontSize = 11.sp
                            )
                        }
                        if (owned != null) {
                            val targetName = vm.db.heroes[targetHeroId]?.name ?: targetHeroId
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                GuofengParchmentButton(
                                    label = "配给$targetName",
                                    crimson = true,
                                    height = 32.dp,
                                    fontSize = 11.sp,
                                    onClick = { vm.equipXingXiu(targetHeroId, xx.id) }
                                )
                                val feedId = selectedFeedItemId
                                if (feedId != null) {
                                    GuofengParchmentButton(
                                        label = "投喂",
                                        height = 32.dp,
                                        fontSize = 11.sp,
                                        onClick = { vm.feedXingXiuSnack(xx.id, feedId) }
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

private enum class ItemSubTab(val label: String) { RECOVERY("恢复丹药"), PILLS("洗髓秘药"), MATERIALS("天工素材") }

@Composable
private fun ItemsTab(vm: GameViewModel, state: GameUiState) {
    val ws = state.worldState
    val aura = XingXiuService.evaluateFourSymbolAura(ws, vm.db)
    val unlockedHeroes = ws.heroes.values.filter { it.unlocked }
    var subTab by remember { mutableStateOf(ItemSubTab.RECOVERY) }
    var targetHeroId by remember(unlockedHeroes.size) {
        mutableStateOf(ws.activePartyIds.firstOrNull() ?: "fang")
    }
    if (unlockedHeroes.none { it.heroId == targetHeroId }) {
        targetHeroId = unlockedHeroes.firstOrNull()?.heroId ?: "fang"
    }

    val recoveryItems = ws.inventory.entries.filter { (id, qty) ->
        val c = vm.db.consumables[id]
        qty > 0 && c != null && FieldRecoveryService.isFieldRecoveryItem(c)
    }
    val permPills = ws.inventory.entries.filter { (id, qty) ->
        qty > 0 && !vm.db.consumables[id]?.permStatType.isNullOrBlank()
    }
    val materials = ws.inventory.entries.filter { (id, qty) -> qty > 0 && id in vm.db.materials }

    Column(modifier = Modifier.fillMaxSize().padding(end = 54.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ItemSubTab.entries.forEach { st ->
                GuofengMenuStrip(
                    label = st.label,
                    selected = subTab == st,
                    height = 34.dp,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f),
                    onClick = { subTab = st }
                )
            }
        }

        if (subTab != ItemSubTab.MATERIALS) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                item { Text("服用对象：", color = GuofengColors.CrimsonSeal, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                items(unlockedHeroes) { h ->
                    val d = vm.db.heroes[h.heroId] ?: return@items
                    val st = StatsRecomputer.recompute(d, h, vm.db, aura)
                    GuofengMenuStrip(
                        label = "${d.name} (${h.currentHp}/${st.maxHp})",
                        selected = targetHeroId == h.heroId,
                        height = 30.dp,
                        fontSize = 11.sp,
                        modifier = Modifier.widthIn(min = 104.dp),
                        onClick = { targetHeroId = h.heroId }
                    )
                }
            }
        }

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            when (subTab) {
                ItemSubTab.RECOVERY -> {
                    if (recoveryItems.isEmpty()) {
                        item { Text("行囊暂无恢复丹药，可前往商肆添置或炼丹炉合成。", color = GuofengColors.InkMid, fontSize = 12.sp) }
                    } else {
                        items(recoveryItems) { (id, qty) ->
                            val item = vm.db.consumables[id]!!
                            GuofengScrollBanner(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${item.name} ×$qty", color = GuofengColors.InkDark, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(item.description, color = GuofengColors.InkMid, fontSize = 11.sp)
                                    }
                                    GuofengParchmentButton(
                                        label = "使用",
                                        crimson = true,
                                        height = 32.dp,
                                        fontSize = 11.sp,
                                        onClick = { vm.useFieldRecoveryItem(targetHeroId, id) }
                                    )
                                }
                            }
                        }
                    }
                }
                ItemSubTab.PILLS -> {
                    if (permPills.isEmpty()) {
                        item { Text("行囊暂无永久洗髓秘药。", color = GuofengColors.InkMid, fontSize = 12.sp) }
                    } else {
                        items(permPills) { (id, qty) ->
                            val pill = vm.db.consumables[id]!!
                            GuofengScrollBanner(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${pill.name} ×$qty", color = GuofengColors.CrimsonSeal, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(pill.description, color = GuofengColors.InkMid, fontSize = 11.sp)
                                    }
                                    GuofengParchmentButton(
                                        label = "服用",
                                        crimson = true,
                                        height = 32.dp,
                                        fontSize = 11.sp,
                                        onClick = { vm.usePermStatPill(targetHeroId, id) }
                                    )
                                }
                            }
                        }
                    }
                }
                ItemSubTab.MATERIALS -> {
                    if (materials.isEmpty()) {
                        item { Text("暂无炼化素材，探索宝箱或击破魔物可得。", color = GuofengColors.InkMid, fontSize = 12.sp) }
                    } else {
                        items(materials) { (id, qty) ->
                            val mat = vm.db.materials[id]!!
                            GuofengScrollBanner(modifier = Modifier.fillMaxWidth()) {
                                Column {
                                    Text("${mat.name} ×$qty", color = GuofengColors.InkDark, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(mat.description, color = GuofengColors.InkMid, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuestsTab(vm: GameViewModel, state: GameUiState) {
    val ws = state.worldState
    var showSideOnly by remember { mutableStateOf(false) }
    val sorted = remember(showSideOnly) {
        vm.db.quests.values
            .filter { if (showSideOnly) it.category != "MAIN" else it.category == "MAIN" }
            .sortedBy { it.id }
    }

    Column(modifier = Modifier.fillMaxSize().padding(end = 54.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GuofengMenuStrip(
                    label = "主线传奇",
                    selected = !showSideOnly,
                    height = 32.dp,
                    fontSize = 12.sp,
                    modifier = Modifier.width(106.dp),
                    onClick = { showSideOnly = false }
                )
                GuofengMenuStrip(
                    label = "尘缘奇遇",
                    selected = showSideOnly,
                    height = 32.dp,
                    fontSize = 12.sp,
                    modifier = Modifier.width(106.dp),
                    onClick = { showSideOnly = true }
                )
            }
            Text(
                text = "星火 ${ws.stats.humanitySpark} ｜ 秩序 ${ws.stats.celestialOrder} ｜ 婉青 ${ws.bond.wanqing} · 惜雨 ${ws.bond.xiyu}",
                color = GuofengColors.InkDark,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(sorted) { q ->
                val done = q.id in ws.completedQuests
                val stage = ws.questStages[q.id]
                val statusStr = when {
                    done -> "已圆满"
                    stage != null -> "进行中 · 第${stage}步"
                    else -> "未开启"
                }
                GuofengScrollBanner(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = (if (q.category == "MAIN") "【主线】" else "【支线】") + q.title,
                                color = if (done) Color(0xFF155E54) else GuofengColors.CrimsonSeal,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = statusStr,
                                color = if (done) Color(0xFF155E54) else GuofengColors.InkMid,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                        Text(q.summary, color = GuofengColors.InkDark, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkshopTab(vm: GameViewModel, state: GameUiState) {
    val ws = state.worldState
    Column(modifier = Modifier.fillMaxSize().padding(end = 54.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Part 1 Twin Taiji Alchemy Furnaces (`xcj1_hd/img_426.png`) directly on the ink-wash dragon scroll
        GuofengScrollBanner(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    CroppedAssetImage(
                        assetPath = "xcj1_hd/img_426.png",
                        srcX = 0,
                        srcY = 0,
                        srcW = 188,
                        srcH = 202,
                        contentDescription = "玄阴炉",
                        modifier = Modifier.size(46.dp)
                    )
                    CroppedAssetImage(
                        assetPath = "xcj1_hd/img_426.png",
                        srcX = 188,
                        srcY = 0,
                        srcW = 188,
                        srcH = 202,
                        contentDescription = "乾坤炼丹炉",
                        modifier = Modifier.size(50.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f).padding(horizontal = 10.dp)) {
                    Text(
                        text = "天机炼化炉 · ${ws.workshopLevel}级 / 8级（即时出货）",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = GuofengColors.CrimsonSeal
                    )
                    Text(
                        text = "炉火恒炽，零时辰铸剑炼丹 · 银两 ${ws.gold} ｜ 星石 ${ws.starStone}",
                        color = GuofengColors.InkDark,
                        fontSize = 11.sp
                    )
                }
                GuofengParchmentButton(
                    label = "升级丹炉",
                    crimson = true,
                    height = 34.dp,
                    fontSize = 12.sp,
                    onClick = { vm.workshopUpgrade() }
                )
            }
        }

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            item { Text("神兵强化与升阶", color = GuofengColors.CrimsonSeal, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
            items(ws.heroes.values.filter { it.unlocked }.toList()) { h ->
                val def = vm.db.heroes[h.heroId] ?: return@items
                val eq = h.equipment.weapon
                val wDef = eq?.let { vm.db.weapons[it.weaponId] }
                GuofengScrollBanner(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${def.name} · ${wDef?.name ?: "无"} +${eq?.enhanceLevel ?: 0}",
                            color = GuofengColors.InkDark,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            GuofengParchmentButton("强化 +1", crimson = true, height = 30.dp, fontSize = 11.sp) {
                                vm.workshopEnhance(h.heroId)
                            }
                            GuofengParchmentButton("进阶", height = 30.dp, fontSize = 11.sp) {
                                vm.workshopAscend(h.heroId)
                            }
                        }
                    }
                }
            }
            item { Text("丹药与秘宝合成", color = GuofengColors.CrimsonSeal, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
            items(vm.db.recipes.values.toList()) { rec ->
                val outName = vm.db.consumables[rec.outputItemId]?.name ?: rec.outputItemId
                GuofengScrollBanner(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$outName ×${rec.outputQty}（需炉${rec.reqWorkshopLevel}级 / 银${rec.goldCost}）",
                                color = GuofengColors.InkDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Text(
                                text = "素材：" + rec.ingredients.joinToString(" + ") { "${vm.db.materials[it.itemId]?.name ?: it.itemId}×${it.qty}" },
                                color = GuofengColors.InkMid,
                                fontSize = 11.sp
                            )
                        }
                        GuofengParchmentButton("即时炼制", crimson = true, height = 30.dp, fontSize = 11.sp) {
                            vm.workshopCraft(rec.id)
                        }
                    }
                }
            }
        }
    }
}

@Suppress("DEPRECATION")
@Composable
private fun SystemTab(vm: GameViewModel, state: GameUiState) {
    val slotIds = listOf("AUTO", "SLOT_1", "SLOT_2", "SLOT_3", "SLOT_4", "SLOT_5", "SLOT_6", "SLOT_7", "SLOT_8", "SLOT_9", "SLOT_10")
    val clipboard = LocalClipboardManager.current

    var exportedPreview by remember { mutableStateOf<Pair<String, String>?>(null) }
    var importTargetSlot by remember { mutableStateOf<String?>(null) }
    var importInputText by remember { mutableStateOf("") }

    val leadId = state.worldState.activePartyIds.firstOrNull() ?: "fang"
    val leadDef = vm.db.heroes[leadId]

    Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(modifier = Modifier.weight(1.38f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Audio + Title Return Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GuofengMenuStrip(
                    label = if (state.bgmEnabled) "仙乐：开启" else "仙乐：静音",
                    selected = state.bgmEnabled,
                    height = 34.dp,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f),
                    onClick = { vm.toggleBgm() }
                )
                GuofengMenuStrip(
                    label = if (state.sfxEnabled) "音效：开启" else "音效：静音",
                    selected = state.sfxEnabled,
                    height = 34.dp,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f),
                    onClick = { vm.toggleSfx() }
                )
                GuofengParchmentButton(
                    label = "返回主标题",
                    crimson = true,
                    height = 34.dp,
                    fontSize = 12.sp,
                    onClick = { vm.returnToTitle() }
                )
            }

            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(slotIds) { slotId ->
                    val summary = state.saveSlots[slotId]
                    GuofengScrollBanner(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = saveSlotLabel(slotId),
                                    color = GuofengColors.CrimsonSeal,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = if (summary != null) "${summary.chapterTitle} · ${summary.roomName} · ${summary.leadHeroLevel}级 · ${summary.xingXiuCount}/28宿" else "空画卷",
                                    color = GuofengColors.InkMid,
                                    fontSize = 11.sp
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                if (slotId != "AUTO") {
                                    GuofengParchmentButton("写入", crimson = true, height = 30.dp, fontSize = 11.sp) {
                                        vm.saveToSlot(slotId)
                                    }
                                }
                                GuofengParchmentButton("读取", enabled = summary != null, height = 30.dp, fontSize = 11.sp) {
                                    vm.continueOrLoadSlot(slotId)
                                }
                                GuofengParchmentButton("导出", enabled = summary != null, height = 30.dp, fontSize = 11.sp) {
                                    vm.exportSaveSlotJson(slotId) { raw ->
                                        if (raw != null) {
                                            clipboard.setText(AnnotatedString(raw))
                                            exportedPreview = slotId to raw
                                        }
                                    }
                                }
                                if (slotId != "AUTO") {
                                    GuofengParchmentButton("导入", height = 30.dp, fontSize = 11.sp) {
                                        importInputText = clipboard.getText()?.text.orEmpty()
                                        importTargetSlot = slotId
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Right: Borderless Transparent Hero Portrait matching Part 1's Save Screen (`GameManager.drawRms`)
        Box(modifier = Modifier.weight(0.62f).fillMaxHeight(), contentAlignment = Alignment.BottomEnd) {
            StandingPortraitImage(
                portraitKey = leadDef?.portraitKey ?: "hero_fang",
                fallbackLabel = leadDef?.name ?: "方天涯",
                modifier = Modifier.fillMaxSize()
            )
        }
    }

    exportedPreview?.let { (slotId, rawJson) ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x990D0805))
                .clickable(enabled = true) {},
            contentAlignment = Alignment.Center
        ) {
            GuofengParchmentBox(
                modifier = Modifier.widthIn(max = 520.dp).padding(16.dp),
                contentPadding = PaddingValues(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GuofengThickText("已导出${saveSlotLabel(slotId)}（已复制）", fontSize = 15.sp, color = GuofengColors.ImperialGold)
                        GuofengReturnButton(onClick = { exportedPreview = null }, size = 36.dp)
                    }
                    OutlinedTextField(
                        value = rawJson.take(1000) + if (rawJson.length > 1000) "\n…（完整内容已复制至剪贴板）" else "",
                        onValueChange = {},
                        readOnly = true,
                        maxLines = 5,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = GuofengColors.InkDark,
                            unfocusedTextColor = GuofengColors.InkDark,
                            focusedBorderColor = GuofengColors.BevelOuter,
                            unfocusedBorderColor = GuofengColors.BevelHighlight
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        GuofengParchmentButton("再次复制", crimson = true) {
                            clipboard.setText(AnnotatedString(rawJson))
                            vm.showToast("已重新复制完整存档至剪贴板！")
                        }
                    }
                }
            }
        }
    }

    importTargetSlot?.let { slotId ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x990D0805))
                .clickable(enabled = true) {},
            contentAlignment = Alignment.Center
        ) {
            GuofengParchmentBox(
                modifier = Modifier.widthIn(max = 520.dp).padding(16.dp),
                contentPadding = PaddingValues(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GuofengThickText("导入存档至${saveSlotLabel(slotId)}", fontSize = 15.sp, color = GuofengColors.ImperialGold)
                        GuofengReturnButton(onClick = { importTargetSlot = null }, size = 36.dp)
                    }
                    OutlinedTextField(
                        value = importInputText,
                        onValueChange = { importInputText = it },
                        placeholder = { Text("粘贴 SaveGameEnvelope JSON…", fontSize = 12.sp, color = GuofengColors.InkMuted) },
                        maxLines = 5,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = GuofengColors.InkDark,
                            unfocusedTextColor = GuofengColors.InkDark,
                            focusedBorderColor = GuofengColors.BevelOuter,
                            unfocusedBorderColor = GuofengColors.BevelHighlight
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GuofengParchmentButton("从剪贴板粘贴") {
                            importInputText = clipboard.getText()?.text.orEmpty()
                        }
                        GuofengConfirmButton(
                            size = 44.dp,
                            onClick = {
                                vm.importSaveSlotJson(slotId, importInputText) { ok ->
                                    if (ok) importTargetSlot = null
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ShopScreen(vm: GameViewModel, state: GameUiState) {
    val shop = state.activeShopId?.let { vm.db.shops[it] } ?: vm.db.shops.values.first()
    val menuBg = rememberAssetBitmap("xcj1_hd/img_41.png")

    Box(modifier = Modifier.fillMaxSize()) {
        if (menuBg != null) {
            Image(
                bitmap = menuBg,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(Modifier.fillMaxSize().background(Color(0xFF1E150F)))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GuofengParchmentBox(compact = true, contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        GuofengThickText(
                            text = "${shop.name}（掌柜：${shop.shopkeeper}）",
                            fontSize = 17.sp,
                            color = GuofengColors.ImperialGold
                        )
                        Text(
                            text = "持有银两：${state.worldState.gold}",
                            color = GuofengColors.CrimsonSeal,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    GuofengReturnButton(onClick = { vm.closeOverlayToWorld() }, size = 42.dp)
                }
            }

            // Shop wares directly over `img_41.png` using `img_701.png` scroll banners
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(shop.stockItemIds) { itemId ->
                    val cons = vm.db.consumables[itemId]
                    val mat = vm.db.materials[itemId]
                    val wpn = vm.db.weapons[itemId]
                    val arm = vm.db.armorPieces[itemId]
                    val name = cons?.name ?: mat?.name ?: wpn?.name ?: arm?.name ?: itemId
                    val desc = when {
                        cons != null -> cons.description
                        mat != null -> mat.description
                        wpn != null -> "【${wpn.weaponType.displayName} · T${wpn.tier}】需 Lv.${wpn.reqLevel}｜+9 附带神通 ${vm.db.statusEffects[wpn.plus9StatusId]?.name ?: wpn.plus9StatusId}"
                        arm != null -> {
                            val stats = buildList {
                                if (arm.bonusHp > 0) add("气血+${arm.bonusHp}")
                                if (arm.bonusMp > 0) add("真元+${arm.bonusMp}")
                                if (arm.bonusPDef > 0) add("物防+${arm.bonusPDef}")
                                if (arm.bonusMDef > 0) add("法防+${arm.bonusMDef}")
                                if (arm.bonusSpd > 0) add("身法+${arm.bonusSpd}")
                            }.joinToString(" ")
                            "【${arm.slot.displayName}】需 Lv.${arm.reqLevel}｜$stats"
                        }
                        else -> ""
                    }
                    val price = cons?.buyPrice ?: mat?.buyPrice ?: wpn?.buyPrice ?: arm?.buyPrice ?: 100
                    val ownedQty = state.worldState.inventory[itemId] ?: 0
                    GuofengScrollBanner(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "$name（$price 银两）" + if (ownedQty > 0) "  ·  已持有×$ownedQty" else "",
                                    color = GuofengColors.InkDark,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                if (desc.isNotBlank()) {
                                    Text(desc, color = GuofengColors.InkMid, fontSize = 11.sp)
                                }
                            }
                            GuofengParchmentButton(
                                label = "购入",
                                crimson = true,
                                enabled = state.worldState.gold >= price,
                                height = 34.dp,
                                fontSize = 12.sp,
                                onClick = { vm.buyShopItem(itemId) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Part1SlotBadge(label: String, value: String, highlight: Boolean) {
    val slotBg = rememberAssetBitmap("xcj1_hd/img_141.png")
    val slotPlain = rememberAssetBitmap("xcj1_hd/img_145.png")
    val glowBmp = rememberAssetBitmap("xcj1_hd/img_142.png")
    val bg = slotBg ?: slotPlain
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.Center) {
            if (bg != null) {
                Image(bitmap = bg, contentDescription = label, contentScale = ContentScale.FillBounds, modifier = Modifier.fillMaxSize())
            }
            if (highlight && glowBmp != null) {
                Image(bitmap = glowBmp, contentDescription = null, contentScale = ContentScale.FillBounds, modifier = Modifier.fillMaxSize())
            }
            GuofengThickText(text = value, fontSize = 10.sp, color = if (highlight) GuofengColors.ImperialGold else Color(0xFFE0D6BE), maxLines = 1)
        }
        Text(label, color = GuofengColors.InkMid, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}
