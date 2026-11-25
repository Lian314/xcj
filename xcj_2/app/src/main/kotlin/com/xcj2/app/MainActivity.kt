package com.xcj2.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xcj2.app.ui.*
import com.xcj2.app.ui.theme.Xcj2Theme

class MainActivity : ComponentActivity() {
    private val vm: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Xcj2Theme {
                Xcj2AppRoot(vm)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        vm.audio.onPause()
    }

    override fun onResume() {
        super.onResume()
        vm.audio.onResume()
    }
}

@Composable
private fun Xcj2AppRoot(vm: GameViewModel) {
    val state by vm.uiState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF140D08))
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
            key(dlg) {
                DialogueOverlay(
                    dialogue = dlg,
                    glossary = vm.db.glossary,
                    onAdvance = { vm.advanceDialogue() },
                    onSelectChoice = { vm.pickDialogueChoice(it) }
                )
            }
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
