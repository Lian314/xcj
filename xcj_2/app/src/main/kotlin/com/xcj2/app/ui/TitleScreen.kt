package com.xcj2.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xcj2.app.GameUiState
import com.xcj2.app.GameViewModel
import com.xcj2.model.EndingId

@Composable
fun TitleScreen(vm: GameViewModel, state: GameUiState) {
    val bgBitmap = rememberAssetBitmap("xcj1_hd/logo/cover_wide.png")
    val logoBitmap = rememberAssetBitmap("xcj1_hd/img_33.png")
    var showLoadSlotDialog by remember { mutableStateOf(false) }
    var focusedIndex by remember { mutableIntStateOf(0) }

    val infTransition = rememberInfiniteTransition(label = "titlePulse")
    val arrowOffset by infTransition.animateFloat(
        initialValue = 0f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(750, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "arrowBob"
    )

    val hasAnySave = state.saveSlots.isNotEmpty()
    val menuItems = remember(hasAnySave, state.saveSlots.size, state.metaProfile.unlockedEndings.size, state.bgmEnabled) {
        listOf(
            "开始新程" to { vm.startNewGame() },
            (if (hasAnySave) "读取存档（${state.saveSlots.size}）" else "读取存档（空）") to {
                showLoadSlotDialog = true
            },
            "前情速通" to { vm.setShowRecap(true) },
            "结局画廊（${state.metaProfile.unlockedEndings.size}/8）" to { vm.setShowEndingGallery(true) },
            (if (state.bgmEnabled) "仙乐：开启" else "仙乐：静音") to { vm.toggleBgm() }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (bgBitmap != null) {
            Image(
                bitmap = bgBitmap,
                contentDescription = "星落凡尘主背景",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        // Subtle warm ink-wash edge framing preserving Part 1's bright celestial armillary + heroine cover
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color(0x2818100A),
                            Color(0x1018100A),
                            Color(0x1818100A)
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 28.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Left: Authentic Part 1 Black-Ink Calligraphy Logo (`img_33.png`) + Crimson Seal「贰 · 星落凡尘」
            Row(
                modifier = Modifier.weight(1.05f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (logoBitmap != null) {
                    Image(
                        bitmap = logoBitmap,
                        contentDescription = "星辰劫",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.height(235.dp)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(GuofengColors.CrimsonSeal, RoundedCornerShape(3.dp))
                                .border(1.5.dp, GuofengColors.ImperialGold, RoundedCornerShape(3.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            GuofengThickText("贰 · 星落凡尘", fontSize = 18.sp, color = GuofengColors.ImperialGold)
                        }
                        Text(
                            text = "正统续篇",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = GuofengColors.InkDark
                        )
                    }
                    Text(
                        text = "「天道给你写好了最优解，但人类偏要选那个带 Bug 的选项。」",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = GuofengColors.InkDark
                    )
                    Text(
                        text = "十八章主线 · 廿八星宿全归位 · 六人三换御剑行 · 八大宿命结局",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = GuofengColors.CrimsonSeal
                    )
                }
            }

            // Center: Floating Calligraphy Navigation flanked by Part 1 Gold Arrows (`img_17.png`), leaving the heroine on the right unobstructed!
            Column(
                modifier = Modifier.width(270.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                menuItems.forEachIndexed { idx, (label, action) ->
                    val enabled = true
                    val isFocused = idx == focusedIndex
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .alpha(if (enabled) 1f else 0.48f)
                            .clickable(enabled = enabled) {
                                focusedIndex = idx
                                action()
                            },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (isFocused) {
                            CroppedAssetImage(
                                assetPath = "xcj1_hd/img_17.png",
                                srcX = 66,
                                srcY = 0,
                                srcW = 66,
                                srcH = 72,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp).offset(x = (-arrowOffset).dp)
                            )
                            Spacer(Modifier.width(6.dp))
                        } else {
                            Spacer(Modifier.width(28.dp))
                        }

                        GuofengMenuStrip(
                            label = label,
                            selected = isFocused,
                            onClick = {
                                if (enabled) {
                                    focusedIndex = idx
                                    action()
                                }
                            },
                            modifier = Modifier.weight(1f),
                            height = 42.dp,
                            fontSize = 15.sp
                        )

                        if (isFocused) {
                            Spacer(Modifier.width(6.dp))
                            CroppedAssetImage(
                                assetPath = "xcj1_hd/img_17.png",
                                srcX = 0,
                                srcY = 0,
                                srcW = 66,
                                srcH = 72,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp).offset(x = arrowOffset.dp)
                            )
                        } else {
                            Spacer(Modifier.width(28.dp))
                        }
                    }
                }
            }

            // Leave right edge clear for Part 1 cover heroine illustration
            Spacer(Modifier.weight(0.55f))
        }

        // Recap Overlay (`GuofengParchmentBox` + `GuofengReturnButton` + `GuofengConfirmButton`)
        if (state.showRecapModal) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x990D0805))
                    .clickable(enabled = true) {},
                contentAlignment = Alignment.Center
            ) {
                GuofengParchmentBox(
                    modifier = Modifier.widthIn(max = 580.dp).padding(20.dp),
                    contentPadding = PaddingValues(22.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GuofengThickText(
                                text = "陆知远三分钟前情速通（零门槛防剧透）",
                                fontSize = 17.sp,
                                color = GuofengColors.ImperialGold
                            )
                            GuofengReturnButton(onClick = { vm.setShowRecap(false) }, size = 40.dp)
                        }
                        Text("一、方天涯曾误入修仙界「星辰界」，与无崖观青儿（叶婉青）、半狐仙子胡惜雨立下誓约。", color = GuofengColors.InkDark, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Text("二、西王母与仙帝强封胡惜雨为新任星君，将方天涯驱回现世江海大学。", color = GuofengColors.InkDark, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Text("三、不甘受缚的胡惜雨在天庭掀翻星辰大阵，把廿八星宿打包空投至江海市！", color = GuofengColors.CrimsonSeal, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("四、现下只需帮天涯躲过早八点名、拆穿《天书OS》伪诏、将廿八宿全数寻回！", color = GuofengColors.InkMid, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GuofengParchmentButton(
                                label = "听懂了，即刻启程",
                                crimson = true,
                                onClick = { vm.setShowRecap(false); vm.startNewGame() }
                            )
                        }
                    }
                }
            }
        }

        // Ending Gallery Overlay (`GuofengParchmentBox` + `img_701.png` Scroll Banners + `GuofengReturnButton`)
        if (state.showEndingGallery) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x990D0805))
                    .clickable(enabled = true) {},
                contentAlignment = Alignment.Center
            ) {
                GuofengParchmentBox(
                    modifier = Modifier.widthIn(max = 620.dp).heightIn(max = 410.dp).padding(20.dp),
                    contentPadding = PaddingValues(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GuofengThickText(
                                text = "命运结局画廊（已解锁 ${state.metaProfile.unlockedEndings.size}/8）",
                                fontSize = 17.sp,
                                color = GuofengColors.ImperialGold
                            )
                            GuofengReturnButton(onClick = { vm.setShowEndingGallery(false) }, size = 40.dp)
                        }
                        LazyColumn(
                            modifier = Modifier.weight(1f, fill = false).heightIn(max = 280.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(EndingId.entries) { e ->
                                val unlocked = e in state.metaProfile.unlockedEndings
                                GuofengScrollBanner(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (unlocked) "结局 ${e.number} · ${e.title} [${e.tier}]" else "结局 ${e.number} · ？？？ [${e.tier}]",
                                                color = if (unlocked) GuofengColors.CrimsonSeal else GuofengColors.InkMuted,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            )
                                            Text(
                                                text = if (unlocked) e.subtitle else "完成对应星宿收集与理念抉择后解锁",
                                                color = GuofengColors.InkDark,
                                                fontSize = 11.sp
                                            )
                                        }
                                        Text(
                                            text = if (unlocked) "已收录" else "未解",
                                            color = if (unlocked) GuofengColors.JadeTeal else GuofengColors.InkMuted,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Load Save Slot Overlay: faithful Part 1 archive layout (`cover_wide.png` + translucent center veil + centered `img_701.png` banners + top-right `img_12.png` return button)
        if (showLoadSlotDialog) {
            BackHandler { showLoadSlotDialog = false }
            val slotIds = remember(state.saveSlots) {
                val base = listOf("AUTO", "SLOT_1", "SLOT_2", "SLOT_3")
                val extras = state.saveSlots.keys.filter { it !in base }.sorted()
                base + extras
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(enabled = true) {},
                contentAlignment = Alignment.Center
            ) {
                if (bgBitmap != null) {
                    Image(
                        bitmap = bgBitmap,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                // Part 1 translucent grey-ink center veil leaving left armillary & right heroine clear
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.76f)
                        .fillMaxHeight()
                        .background(Color(0x8A4E5054))
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth(0.60f)
                        .fillMaxHeight()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(slotIds) { slotId ->
                            val meta = state.saveSlots[slotId]
                            val titleLabel = when (slotId) {
                                "AUTO" -> "自动存档"
                                "SLOT_1" -> "存档一"
                                "SLOT_2" -> "存档二"
                                "SLOT_3" -> "存档三"
                                else -> "存档 ${slotId.removePrefix("SLOT_")}"
                            }
                            GuofengScrollBanner(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 68.dp)
                                    .border(1.5.dp, Color(0xCC20242A)),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                                onClick = if (meta != null) {
                                    {
                                        vm.audio.playSfx("sfx_2")
                                        showLoadSlotDialog = false
                                        vm.continueOrLoadSlot(slotId)
                                    }
                                } else null
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (meta != null) "$titleLabel · ${meta.roomName}" else "$titleLabel（空）",
                                            color = if (meta != null) GuofengColors.InkDark else GuofengColors.InkMuted,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        )
                                        if (meta != null) {
                                            val mins = (meta.playTimeSeconds / 60L).coerceAtLeast(0L)
                                            val hrs = mins / 60L
                                            val remMin = mins % 60L
                                            val timeText = if (hrs > 0) "${hrs}时${remMin}分" else "${remMin}分钟"
                                            Text(
                                                text = "等级 ${meta.leadHeroLevel} ｜ 星宿 ${meta.xingXiuCount}/28 ｜ 历时 $timeText",
                                                color = GuofengColors.InkMid,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                    if (meta != null) {
                                        Text(
                                            text = "启卷 ▶",
                                            color = GuofengColors.CrimsonSeal,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                GuofengReturnButton(
                    onClick = {
                        vm.audio.playSfx("sfx_1")
                        showLoadSlotDialog = false
                    },
                    size = 48.dp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(14.dp)
                )
            }
        }
    }
}

@Composable
fun EndingCreditsScreen(vm: GameViewModel, state: GameUiState) {
    val context = LocalContext.current
    val ending = state.activeEnding ?: EndingId.E8_UNSCRIPTED_ERA
    val (bgPath, castKeys, endingQuote) = remember(ending) {
        when (ending) {
            EndingId.E1_OPTIMAL_CAGE -> Triple(
                "art_generated/bg_battle_celestial.jpg",
                listOf("hero_fang", "npc_emperor"),
                "「万界再无误差，所有人的喜怒哀乐都成为天道服务器上平滑稳定的日志。」"
            )
            EndingId.E2_LONE_STAR_LORD -> Triple(
                "art_generated/bg_battle_rift.jpg",
                listOf("hero_fang", "hero_wanqing", "hero_xiyu"),
                "「白光掠过时，旧记忆与执念归零；也许在某条未知的支线里，星辰会重新亮起。」"
            )
            EndingId.E3_GINKGO_SUNSHINE -> Triple(
                "art_generated/title_starfall_bg.jpg",
                listOf("hero_fang", "hero_wanqing", "npc_suxinglan"),
                "「银杏叶落满江海长街，糖葫芦还是当年无崖山那个甜味——明年中秋再聚。」"
            )
            EndingId.E4_WUYA_FIREWORKS -> Triple(
                "art_generated/title_starfall_bg.jpg",
                listOf("hero_fang", "hero_xiyu", "npc_xingnian"),
                "「无崖山巅桃花再开，没有天庭禁制与遗憾，人间烟火自此长明。」"
            )
            EndingId.E5_GODLESS_ERA -> Triple(
                "art_generated/title_starfall_bg.jpg",
                listOf("hero_fang", "hero_lu", "hero_muyunfeng", "hero_su"),
                "「天道碎裂，全民御剑考科目二！世界虽乱哄哄的，却比任何完美剧本都鲜活！」"
            )
            EndingId.E6_XINGXIU_TECH_INC -> Triple(
                "art_generated/bg_battle_urban.jpg",
                listOf("hero_fang", "hero_lu", "hero_muyunfeng", "hero_su", "npc_xu"),
                "「从38元穷学生到敲钟上市董事长——恋爱哪有带着28星宿合伙创业香！」"
            )
            EndingId.E7_PEACH_BLOSSOM_REUNION -> Triple(
                "art_generated/bg_ending_reunion.jpg",
                listOf("hero_fang", "hero_wanqing", "hero_xiyu", "npc_xingnian"),
                "「废除强封恶法，双姝携手共赴毕业季——第一部的所有意难平，今朝彻底圆满！」"
            )
            EndingId.E8_UNSCRIPTED_ERA -> Triple(
                "art_generated/bg_ending_reunion.jpg",
                listOf("hero_fang", "hero_wanqing", "hero_xiyu", "hero_lu", "hero_muyunfeng", "hero_su"),
                "「也许每一个不完美的现世，都藏着属于自己的星辰劫。八大结局，大侠这次可曾无憾？」"
            )
        }
    }
    val bgBmp = remember(bgPath) { AssetBitmapCache.load(context, bgPath) }
    val ws = state.worldState

    Box(modifier = Modifier.fillMaxSize()) {
        if (bgBmp != null) {
            Image(
                bitmap = bgBmp,
                contentDescription = ending.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x99120B07))
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            GuofengParchmentBox(
                modifier = Modifier.widthIn(max = 680.dp),
                contentPadding = PaddingValues(24.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "结局 ${ending.number} / 8 · ${ending.tier}",
                        color = GuofengColors.CrimsonSeal,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    GuofengThickText(
                        text = ending.title,
                        fontSize = 28.sp,
                        color = GuofengColors.ImperialGold
                    )
                    Text(
                        text = ending.subtitle,
                        color = GuofengColors.InkDark,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        castKeys.forEach { key ->
                            PortraitAvatar(
                                portraitKey = key,
                                fallbackLabel = key,
                                modifier = Modifier.size(60.dp),
                                borderColor = GuofengColors.BevelHighlight,
                                circle = true
                            )
                        }
                    }
                    Text(
                        text = endingQuote,
                        color = GuofengColors.CrimsonSeal,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "本轮达成：星宿 ${ws.xingXiuCount}/28 ｜ 奇遇任务 ${ws.completedQuests.size}/52 ｜ 胜场 ${ws.battlesWon} ｜ 画廊解锁 ${state.metaProfile.unlockedEndings.size}/8",
                        color = GuofengColors.InkMid,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    GuofengParchmentButton(
                        label = "返回主标题（结局已写入画廊）",
                        crimson = true,
                        onClick = { vm.returnToTitle() }
                    )
                }
            }
        }
    }
}
