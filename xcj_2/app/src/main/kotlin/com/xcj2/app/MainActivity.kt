package com.xcj2.app

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.xcj2.app.ui.*
import com.xcj2.app.ui.theme.Xcj2Theme

class MainActivity : ComponentActivity() {
    private val vm: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        applyImmersiveMode()
        setContent {
            Xcj2Theme {
                Xcj2AppRoot(vm)
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) applyImmersiveMode()
    }

    private fun applyImmersiveMode() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }

    override fun onPause() {
        super.onPause()
        vm.audio.onPause()
    }

    override fun onResume() {
        super.onResume()
        applyImmersiveMode()
        vm.audio.onResume()
    }
}

@Composable
private fun Xcj2AppRoot(vm: GameViewModel) {
    val state by vm.uiState.collectAsState()
    val activity = LocalContext.current as? Activity
    var lastBackPressMs by remember { mutableLongStateOf(0L) }

    // Camera Shake (CAM_SHAKE / Battle Crit & Break)
    val shakeOffsetX = remember { Animatable(0f) }
    val shakeOffsetY = remember { Animatable(0f) }
    LaunchedEffect(state.camShakeToken) {
        if (state.camShakeToken == 0L) return@LaunchedEffect
        val pattern = listOf(14f to -6f, -12f to 7f, 9f to -5f, -6f to 4f, 3f to -2f, 0f to 0f)
        for ((dx, dy) in pattern) {
            shakeOffsetX.animateTo(dx, tween(45))
            shakeOffsetY.snapTo(dy)
        }
        shakeOffsetX.snapTo(0f)
        shakeOffsetY.snapTo(0f)
    }

    // Starlight Shader Pulse (SHADER_PULSE script op)
    val pulseAlpha = remember { Animatable(0f) }
    LaunchedEffect(state.shaderPulseToken) {
        if (state.shaderPulseToken == 0L) return@LaunchedEffect
        pulseAlpha.snapTo(0.65f)
        pulseAlpha.animateTo(0f, tween(460))
    }

    // Comprehensive Android System Back-Button Handler (never accidentally exits app from menus!)
    BackHandler(enabled = !state.isLoading) {
        when {
            state.showRecapModal -> vm.setShowRecap(false)
            state.showEndingGallery -> vm.setShowEndingGallery(false)
            state.showFastTravelModal -> vm.setShowFastTravel(false)
            state.dialogue != null -> {
                if (state.dialogue?.choices?.isEmpty() == true) {
                    vm.advanceDialogue()
                }
            }
            state.screenMode in setOf(
                GameScreenMode.SYSTEM_MENU,
                GameScreenMode.SHOP,
                GameScreenMode.PHONE_CHAT
            ) -> vm.closeOverlayToWorld()
            state.screenMode == GameScreenMode.ENDING_CREDITS -> vm.returnToTitle()
            state.screenMode == GameScreenMode.TURN_BATTLE -> {
                val outcome = state.activeBattle?.outcome
                if (outcome != null && outcome != com.xcj2.battle.BattleOutcome.ONGOING) {
                    vm.exitFinishedBattle()
                } else {
                    vm.showToast("战斗中请使用指令盘操作或撤退")
                }
            }
            state.screenMode == GameScreenMode.WORLD_EXPLORE -> {
                val now = System.currentTimeMillis()
                if (now - lastBackPressMs < 2000L) {
                    lastBackPressMs = 0L
                    vm.returnToTitle(saveFirst = true)
                    vm.showToast("已自动保存并返回主界面")
                } else {
                    lastBackPressMs = now
                    vm.showToast("再按一次返回键自动存档并返回主界面")
                }
            }
            state.screenMode == GameScreenMode.TITLE -> {
                val now = System.currentTimeMillis()
                if (now - lastBackPressMs < 2000L) {
                    activity?.finish()
                } else {
                    lastBackPressMs = now
                    vm.showToast("再按一次返回键退出《星辰劫Ⅱ》")
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF140D08))
            .graphicsLayer {
                translationX = shakeOffsetX.value
                translationY = shakeOffsetY.value
            }
    ) {
        if (state.isLoading) {
            val scrollBg = rememberAssetBitmap("xcj1_hd/img_41.png")
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (scrollBg != null) {
                    Image(
                        bitmap = scrollBg,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                GuofengParchmentBox(contentPadding = PaddingValues(28.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = GuofengColors.CrimsonSeal)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "正在校准二十八星宿星轨古卷……",
                            color = GuofengColors.InkDark,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            return@Box
        }

        when (state.screenMode) {
            GameScreenMode.TITLE -> TitleScreen(vm, state)
            GameScreenMode.WORLD_EXPLORE -> WorldExploreScreen(vm, state)
            GameScreenMode.TURN_BATTLE -> BattleScreen(vm, state)
            GameScreenMode.PHONE_CHAT -> PhoneChatScreen(vm, state)
            GameScreenMode.SYSTEM_MENU -> SystemMenuScreen(vm, state)
            GameScreenMode.SHOP -> ShopScreen(vm, state)
            GameScreenMode.ENDING_CREDITS -> EndingCreditsScreen(vm, state)
        }

        // Dialogue Overlay (rendered cleanly atop WorldExplore or Cutscenes)
        state.dialogue?.let { dlg ->
            DialogueOverlay(
                dialogue = dlg,
                history = state.dialogueHistory,
                glossary = vm.db.glossary,
                onAdvance = { silent -> vm.advanceDialogue(silent) },
                onSelectChoice = { vm.pickDialogueChoice(it) }
            )
        }

        // Starlight Radial Shader Pulse Overlay (`SHADER_PULSE` script op)
        if (pulseAlpha.value > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                GuofengColors.ImperialGold.copy(alpha = pulseAlpha.value * 0.75f),
                                GuofengColors.JadeBright.copy(alpha = pulseAlpha.value * 0.45f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        // Chapter / Story Banner Popup (`GuofengParchmentBox`)
        state.banner?.let { b ->
            GuofengParchmentBox(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(top = 18.dp),
                contentPadding = PaddingValues(horizontal = 32.dp, vertical = 14.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    GuofengThickText(b.title, fontSize = 20.sp, color = GuofengColors.ImperialGold)
                    if (!b.subtitle.isNullOrBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(b.subtitle, color = GuofengColors.CrimsonSeal, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Non-intrusive Antique Scroll Toast Notification
        state.toastMessage?.let { msg ->
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(top = 12.dp)
                    .background(Color(0xEB271B12), RoundedCornerShape(4.dp))
                    .border(1.5.dp, GuofengColors.BevelHighlight, RoundedCornerShape(4.dp))
                    .padding(horizontal = 18.dp, vertical = 7.dp)
            ) {
                GuofengThickText(
                    text = msg,
                    color = GuofengColors.ImperialGold,
                    fontSize = 13.sp
                )
            }
        }
    }
}
