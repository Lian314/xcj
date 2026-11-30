package com.xcj2.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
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
import com.xcj2.model.EndingId
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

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
        animationSpec = infiniteRepeatable(tween(780, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "arrowBob"
    )
    val petalPhase by infTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Restart),
        label = "petalDrift"
    )

    val hasAnySave = state.saveSlots.isNotEmpty()
    val menuItems = remember(hasAnySave, state.saveSlots.size, state.metaProfile.unlockedEndings.size, state.bgmEnabled) {
        listOf(
            "开始新程" to { vm.audio.playSfx("sfx_2"); vm.startNewGame() },
            (if (hasAnySave) "读取存档 · ${state.saveSlots.size}" else "读取存档") to {
                vm.audio.playSfx("sfx_1")
                showLoadSlotDialog = true
            },
            "前情速通" to { vm.audio.playSfx("sfx_1"); vm.setShowRecap(true) },
            "结局画廊 · ${state.metaProfile.unlockedEndings.size}/8" to { vm.audio.playSfx("sfx_1"); vm.setShowEndingGallery(true) },
            (if (state.bgmEnabled) "仙乐 · 开" else "仙乐 · 静") to { vm.audio.playSfx("sfx_1"); vm.toggleBgm() }
        )
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFFDFDFB))) {
        // 1. Pure, luminous Part 1 snow-white Xuan-paper ink-wash cover (ZERO muddy scrim!)
        if (bgBitmap != null) {
            Image(
                bitmap = bgBitmap,
                contentDescription = "星落凡尘主背景",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // 2. Serene drifting peach-blossom petals & pale champagne starlight motes
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            for (i in 0 until 14) {
                val seed = i * 0.371f
                val progress = (petalPhase + seed) % 1f
                val x = ((i * 0.083f + progress * 0.24f + sin((progress * 2f * PI + i).toDouble()).toFloat() * 0.03f) % 1.05f) * w
                val y = (progress * 1.15f - 0.08f) * h
                val r = (2.6f + (i % 3) * 1.4f).dp.toPx()
                val alpha = (sin(progress * PI).toFloat() * 0.45f).coerceIn(0f, 0.45f)
                val col = if (i % 3 == 0) Color(0xFFE99BB0).copy(alpha = alpha)
                else Color(0xFFD6B36A).copy(alpha = alpha * 0.85f)
                drawOval(
                    color = col,
                    topLeft = Offset(x, y),
                    size = androidx.compose.ui.geometry.Size(r * 1.6f, r * 0.85f)
                )
            }
        }

        // 3. Boutique Chinese Calligraphy Composition (generous whitespace + floating ink menu + unobstructed right heroine)
        Row(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(start = 34.dp, end = 24.dp, top = 16.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Pure Part 1 Vertical Ink Logo (`img_33.png`) + Carved Vermilion Seal「贰」+ Vertical Ink Subtitle
            Row(
                modifier = Modifier.weight(0.92f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (logoBitmap != null) {
                    Image(
                        bitmap = logoBitmap,
                        contentDescription = "星辰劫",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.height(250.dp)
                    )
                }
                Column(
                    modifier = Modifier.padding(top = 56.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Authentic carved vermilion seal stamp 「贰」
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .background(Color(0xFF9F221A), RoundedCornerShape(3.dp))
                            .border(1.dp, Color(0xFFEAD4B5), RoundedCornerShape(3.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "贰",
                            color = Color(0xFFFAF3E4),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    // Vertical ink calligraphy subtitle 「星落凡尘」
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        listOf("星", "落", "凡", "尘").forEach { ch ->
                            Text(
                                text = ch,
                                color = Color(0xFF2B221D),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Center: Floating Pure Ink-Wash Calligraphy Menu (ZERO grey rectangles!)
            Column(
                modifier = Modifier.width(236.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                menuItems.forEachIndexed { idx, (label, action) ->
                    val isFocused = idx == focusedIndex
                    val interaction = remember { MutableInteractionSource() }
                    val pressed by interaction.collectIsPressedAsState()
                    val itemScale by animateFloatAsState(if (pressed) 0.95f else 1f, label = "titleItemScale_$idx")

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .graphicsLayer(scaleX = itemScale, scaleY = itemScale)
                            .clickable(interactionSource = interaction, indication = null) {
                                focusedIndex = idx
                                action()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isFocused) {
                            // Subtle misty vermilion-gold brush ribbon behind active calligraphy item
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(34.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                Color.Transparent,
                                                Color(0x249E2219),
                                                Color(0x32B83225),
                                                Color(0x249E2219),
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )
                            // Delicate fading gold ink-rule beneath active item
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth(0.76f)
                                    .height(1.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                Color.Transparent,
                                                Color(0xCCAA2D22),
                                                Color(0xE8C89B3C),
                                                Color(0xCCAA2D22),
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )
                        }
                        Row(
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
                                    modifier = Modifier.size(18.dp).offset(x = (-arrowOffset).dp)
                                )
                                Spacer(Modifier.width(10.dp))
                            }
                            Text(
                                text = label,
                                color = if (isFocused) Color(0xFF8F1C14) else Color(0xFF3A312C),
                                fontSize = if (isFocused) 18.sp else 16.sp,
                                fontWeight = if (isFocused) FontWeight.ExtraBold else FontWeight.SemiBold,
                                letterSpacing = 2.sp
                            )
                            if (isFocused) {
                                Spacer(Modifier.width(10.dp))
                                CroppedAssetImage(
                                    assetPath = "xcj1_hd/img_17.png",
                                    srcX = 0,
                                    srcY = 0,
                                    srcW = 66,
                                    srcH = 72,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp).offset(x = arrowOffset.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Right: Leave generous breathing space for Part 1 cover heroine illustration
            Spacer(Modifier.weight(0.78f))
        }

        // Whisper-quiet bottom-left ink colophon
        Text(
            text = "正统续篇 · 十八章主线 · 廿八星宿 · 八大结局",
            color = Color(0x995B4F45),
            fontSize = 10.sp,
            letterSpacing = 1.sp,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(start = 26.dp, bottom = 10.dp)
        )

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
                "art_generated/bg_ending_reunion_v2.jpg",
                listOf("hero_fang", "hero_wanqing", "npc_suxinglan"),
                "「银杏叶落满江海长街，糖葫芦还是当年无崖山那个甜味——明年中秋再聚。」"
            )
            EndingId.E4_WUYA_FIREWORKS -> Triple(
                "art_generated/bg_battle_night_market.jpg",
                listOf("hero_fang", "hero_xiyu", "npc_xingnian"),
                "「无崖山巅桃花再开，没有天庭禁制与遗憾，人间烟火自此长明。」"
            )
            EndingId.E5_GODLESS_ERA -> Triple(
                "art_generated/bg_battle_cyber.jpg",
                listOf("hero_fang", "hero_lu", "hero_muyunfeng", "hero_su"),
                "「天道碎裂，全民御剑考科目二！世界虽乱哄哄的，却比任何完美剧本都鲜活！」"
            )
            EndingId.E6_XINGXIU_TECH_INC -> Triple(
                "art_generated/bg_battle_urban.jpg",
                listOf("hero_fang", "hero_lu", "hero_muyunfeng", "hero_su", "npc_xu"),
                "「从38元穷学生到敲钟上市董事长——恋爱哪有带着28星宿合伙创业香！」"
            )
            EndingId.E7_PEACH_BLOSSOM_REUNION -> Triple(
                "art_generated/bg_ending_reunion_v2.jpg",
                listOf("hero_fang", "hero_wanqing", "hero_xiyu", "npc_xingnian"),
                "「废除强封恶法，双姝携手共赴毕业季——第一部的所有意难平，今朝彻底圆满！」"
            )
            EndingId.E8_UNSCRIPTED_ERA -> Triple(
                "art_generated/bg_ending_reunion_v2.jpg",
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
