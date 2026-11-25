package com.xcj2.app.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xcj2.app.DialogueState
import com.xcj2.model.ChoiceOption
import com.xcj2.model.GlossaryTerm
import com.xcj2.script.RichTextParser
import com.xcj2.script.RichTextSpan
import kotlinx.coroutines.delay

@Composable
fun DialogueOverlay(
    dialogue: DialogueState,
    glossary: Map<String, GlossaryTerm>,
    onAdvance: () -> Unit,
    onSelectChoice: (ChoiceOption) -> Unit
) {
    var activeTerm by remember(dialogue) { mutableStateOf<GlossaryTerm?>(null) }
    val spans = remember(dialogue.rawText) { RichTextParser.parse(dialogue.rawText) }
    val referencedTermIds = remember(dialogue) {
        (dialogue.glossaryTags + spans.filterIsInstance<RichTextSpan.GlossaryTermRef>().map { it.termId }).distinct()
    }

    val fullAnnotated = remember(spans) {
        buildAnnotatedString {
            for (s in spans) {
                when (s) {
                    is RichTextSpan.Plain -> append(s.text)
                    is RichTextSpan.Emphasized -> withStyle(
                        SpanStyle(color = GuofengColors.CrimsonSeal, fontWeight = FontWeight.ExtraBold)
                    ) { append(s.text) }
                    is RichTextSpan.Thought -> withStyle(
                        SpanStyle(color = Color(0xFF1B5D66), fontStyle = FontStyle.Italic, fontWeight = FontWeight.Medium)
                    ) { append(s.text) }
                    is RichTextSpan.GlossaryTermRef -> withStyle(
                        SpanStyle(color = Color(0xFF145E56), fontWeight = FontWeight.Bold)
                    ) { append("【${s.text}】") }
                    is RichTextSpan.Shake -> withStyle(
                        SpanStyle(color = Color(0xFF9E1814), fontWeight = FontWeight.ExtraBold)
                    ) { append(s.text) }
                }
            }
        }
    }

    val totalChars = fullAnnotated.text.length
    var visibleChars by remember(dialogue) { mutableIntStateOf(0) }
    LaunchedEffect(dialogue) {
        visibleChars = 0
        while (visibleChars < totalChars) {
            delay(18L)
            visibleChars = (visibleChars + 2).coerceAtMost(totalChars)
        }
    }

    val displayedText: AnnotatedString = remember(fullAnnotated, visibleChars) {
        if (visibleChars >= fullAnnotated.length) fullAnnotated
        else fullAnnotated.subSequence(0, visibleChars.coerceIn(0, fullAnnotated.length))
    }

    val blinkAnim = rememberInfiniteTransition(label = "diagBlink")
    val blinkAlpha by blinkAnim.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
        label = "triAlpha"
    )

    val latestOnAdvance by rememberUpdatedState(onAdvance)
    val latestTotalChars by rememberUpdatedState(totalChars)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x5A0A0604))
            .pointerInput(dialogue, activeTerm) {
                if (dialogue.choices.isEmpty() && activeTerm == null) {
                    detectTapGestures {
                        if (visibleChars < latestTotalChars) {
                            visibleChars = latestTotalChars
                        } else {
                            latestOnAdvance()
                        }
                    }
                }
            }
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 24.dp, vertical = 10.dp)
    ) {
        // Antique Jade-Seal Glossary Chips (Top-Right)
        if (referencedTermIds.isNotEmpty()) {
            Row(
                modifier = Modifier.align(Alignment.TopEnd).padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                referencedTermIds.mapNotNull { glossary[it] }.forEach { term ->
                    Box(
                        modifier = Modifier
                            .background(Color(0xE8261B12), RoundedCornerShape(3.dp))
                            .border(1.5.dp, GuofengColors.ImperialGold, RoundedCornerShape(3.dp))
                            .clickable { activeTerm = term }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        GuofengThickText(
                            text = "手账 · ${term.title}",
                            fontSize = 11.sp,
                            color = GuofengColors.JadeBright
                        )
                    }
                }
            }
        }

        if (dialogue.choices.isNotEmpty()) {
            // Centered Part 1 Parchment Choice Stack (`Dialog.drawOption`)
            GuofengParchmentBox(
                modifier = Modifier.align(Alignment.Center).widthIn(min = 360.dp, max = 600.dp),
                contentPadding = PaddingValues(18.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = dialogue.prompt ?: "抉择之时",
                        color = GuofengColors.CrimsonSeal,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                    dialogue.choices.forEach { opt ->
                        GuofengMenuStrip(
                            label = opt.text,
                            selected = false,
                            onClick = { onSelectChoice(opt) },
                            modifier = Modifier.fillMaxWidth(),
                            height = 44.dp,
                            fontSize = if (opt.text.length > 26) 11.5.sp else 13.sp
                        )
                    }
                }
            }
        } else {
            // Part 1 Authentic Bottom Dialogue Layout: Standing Bust Portrait + Flush Nameplate + Full-Width Parchment Box
            val isRightSide = dialogue.side.equals("RIGHT", ignoreCase = true)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                // Large Standing Transparent Cutout Portrait rising ABOVE the dialogue parchment box (`Dialog.drawDialogName`)
                if (!dialogue.isNarrator) {
                    StandingPortraitImage(
                        portraitKey = dialogue.portraitKey,
                        fallbackLabel = dialogue.speaker,
                        modifier = Modifier
                            .align(if (isRightSide) Alignment.BottomEnd else Alignment.BottomStart)
                            .padding(
                                start = if (isRightSide) 0.dp else 12.dp,
                                end = if (isRightSide) 12.dp else 0.dp,
                                bottom = 110.dp
                            )
                            .width(172.dp)
                            .height(212.dp)
                    )
                }

                // Bottom Antique Parchment Text Panel (`CWADraw.drawDialogBG`)
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                ) {
                    // Flush Nameplate Box overlapping top edge
                    Box(
                        modifier = Modifier
                            .align(if (isRightSide) Alignment.End else Alignment.Start)
                            .padding(
                                start = if (isRightSide) 0.dp else 18.dp,
                                end = if (isRightSide) 18.dp else 0.dp
                            )
                    ) {
                        GuofengParchmentBox(
                            compact = true,
                            fillAlpha = 1f,
                            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (dialogue.isNarrator) "旁白" else dialogue.speaker,
                                color = if (dialogue.isNarrator) Color(0xFF145E56) else GuofengColors.CrimsonSeal,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                        }
                    }

                    // Main Dialogue Parchment Scroll Box
                    GuofengParchmentBox(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 112.dp),
                        fillAlpha = 0.96f,
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = displayedText,
                                color = GuofengColors.InkDark,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                lineHeight = 22.sp,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 66.dp)
                            )
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (visibleChars >= totalChars) {
                                    // Blinking green/jade continuation triangle from Part 1 `Dialog.java`
                                    Canvas(modifier = Modifier.size(14.dp)) {
                                        val p = Path().apply {
                                            moveTo(0f, 0f)
                                            lineTo(size.width, 0f)
                                            lineTo(size.width * 0.5f, size.height)
                                            close()
                                        }
                                        drawPath(p, color = Color(0xFF1B8A4E).copy(alpha = blinkAlpha))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Glossary Term Explanation Scroll (`GuofengParchmentBox` + `GuofengReturnButton`)
        activeTerm?.let { term ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x880D0805))
                    .clickable(enabled = true) {},
                contentAlignment = Alignment.Center
            ) {
                GuofengParchmentBox(
                    modifier = Modifier.widthIn(max = 500.dp).padding(20.dp),
                    contentPadding = PaddingValues(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GuofengThickText(
                                text = "星辰手账 · ${term.title}",
                                fontSize = 16.sp,
                                color = GuofengColors.ImperialGold
                            )
                            GuofengReturnButton(onClick = { activeTerm = null }, size = 36.dp)
                        }
                        Text(
                            text = term.shortSummary,
                            color = GuofengColors.InkDark,
                            fontSize = 14.sp,
                            lineHeight = 21.sp
                        )
                    }
                }
            }
        }
    }
}
