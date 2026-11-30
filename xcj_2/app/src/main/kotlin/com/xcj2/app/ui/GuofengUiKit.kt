package com.xcj2.app.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.concurrent.ConcurrentHashMap

/**
 * Authentic Part 1 (XCJ1) Guofeng visual primitives faithfully replicating
 * CWADraw.drawDialogBG, CWADraw.drawThickString, MenuUI, and assets/xcj1_hd/ textures.
 */
object GuofengColors {
    val ParchmentFill = Color(0xFFC5BE95)
    val ParchmentLight = Color(0xFFE7DFC3)
    val ParchmentWarm = Color(0xFFD6CEAB)
    val ParchmentDeep = Color(0xFFA89E75)
    val InkDark = Color(0xFF20150E)
    val InkMid = Color(0xFF473322)
    val InkMuted = Color(0xFF6B5642)

    // 5-pixel layered antique bronze/wood bevel from CWADraw.drawDialogBG
    val BevelOuter = Color(0xFF27170C)
    val BevelHighlight = Color(0xFF998171)
    val BevelMid = Color(0xFF543F27)
    val BevelShadow = Color(0xFF2D1C12)
    val BevelInner = Color(0xFF27170C)

    val ImperialGold = Color(0xFFF6D36B)
    val DeepGold = Color(0xFFB8872B)
    val CrimsonSeal = Color(0xFFA6281F)
    val CrimsonGlow = Color(0xFFE04838)
    val JadeTeal = Color(0xFF2FA89B)
    val JadeBright = Color(0xFF5EE8D8)
    val AstralIndigo = Color(0xFF272252)
    val ScrollDark = Color(0xFF2B2017)
}

object GuofengBitmapCache {
    private val rawCache = ConcurrentHashMap<String, Bitmap?>()
    private val imageBitmapCache = ConcurrentHashMap<String, ImageBitmap?>()

    fun loadRaw(context: android.content.Context, assetPath: String): Bitmap? {
        rawCache[assetPath]?.let { return it }
        val bmp = runCatching {
            context.assets.open(assetPath).use { BitmapFactory.decodeStream(it) }
        }.getOrNull()
        if (bmp != null) rawCache[assetPath] = bmp
        return bmp
    }

    fun loadImageBitmap(context: android.content.Context, assetPath: String): ImageBitmap? {
        imageBitmapCache[assetPath]?.let { return it }
        val raw = loadRaw(context, assetPath) ?: return null
        val ib = raw.asImageBitmap()
        imageBitmapCache[assetPath] = ib
        return ib
    }

    fun loadCroppedImageBitmap(
        context: android.content.Context,
        assetPath: String,
        srcX: Int,
        srcY: Int,
        srcW: Int,
        srcH: Int
    ): ImageBitmap? {
        val key = "$assetPath@$srcX,$srcY,$srcW,$srcH"
        imageBitmapCache[key]?.let { return it }
        val raw = loadRaw(context, assetPath) ?: return null
        val x = srcX.coerceIn(0, (raw.width - 1).coerceAtLeast(0))
        val y = srcY.coerceIn(0, (raw.height - 1).coerceAtLeast(0))
        val w = srcW.coerceAtMost(raw.width - x)
        val h = srcH.coerceAtMost(raw.height - y)
        if (w <= 0 || h <= 0) return null
        val cropped = Bitmap.createBitmap(raw, x, y, w, h).asImageBitmap()
        imageBitmapCache[key] = cropped
        return cropped
    }
}

@Composable
fun rememberAssetBitmap(assetPath: String): ImageBitmap? {
    val ctx = LocalContext.current
    return remember(assetPath) { GuofengBitmapCache.loadImageBitmap(ctx, assetPath) }
}

@Composable
fun rememberCroppedAssetBitmap(
    assetPath: String,
    srcX: Int,
    srcY: Int,
    srcW: Int,
    srcH: Int
): ImageBitmap? {
    val ctx = LocalContext.current
    return remember(assetPath, srcX, srcY, srcW, srcH) {
        GuofengBitmapCache.loadCroppedImageBitmap(ctx, assetPath, srcX, srcY, srcW, srcH)
    }
}

@Composable
fun CroppedAssetImage(
    assetPath: String,
    srcX: Int,
    srcY: Int,
    srcW: Int,
    srcH: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit
) {
    val bmp = rememberCroppedAssetBitmap(assetPath, srcX, srcY, srcW, srcH)
    if (bmp != null) {
        Image(
            bitmap = bmp,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    } else {
        Box(modifier = modifier)
    }
}

/**
 * Exact Compose replica of Part 1's `CWADraw.drawDialogBG()`:
 * - Warm antique parchment fill (#C5BE95 or dark ink mode)
 * - 5-layer antique wood/bronze bevel border
 * - Real `xcj1_hd/img_700.png` bronze corner filigree mirrored cleanly on all 4 corners
 */
@Composable
fun GuofengParchmentBox(
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    darkInk: Boolean = false,
    fillAlpha: Float = 0.96f,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val cornerLarge = rememberCroppedAssetBitmap("xcj1_hd/img_700.png", 0, 0, 82, 82)
    val cornerSmall = rememberCroppedAssetBitmap("xcj1_hd/img_700.png", 82, 50, 32, 30)
    val cornerBmp = if (compact) cornerSmall else cornerLarge
    val cornerSize = if (compact) 13.dp else 28.dp

    val baseBg = if (darkInk) Color(0xFF231912).copy(alpha = fillAlpha) else GuofengColors.ParchmentFill.copy(alpha = fillAlpha)
    val topGrad = if (darkInk) Color(0xFF2F2117).copy(alpha = fillAlpha) else GuofengColors.ParchmentLight.copy(alpha = (fillAlpha * 0.92f))

    Box(
        modifier = modifier
            .background(Brush.verticalGradient(listOf(topGrad, baseBg)))
            .drawBehind {
                val p = 1.5.dp.toPx()
                val colors = listOf(
                    GuofengColors.BevelOuter,
                    GuofengColors.BevelHighlight,
                    GuofengColors.BevelMid,
                    GuofengColors.BevelShadow,
                    GuofengColors.BevelInner
                )
                colors.forEachIndexed { idx, col ->
                    val inset = idx * p
                    drawRect(
                        color = col,
                        topLeft = Offset(inset, inset),
                        size = Size((size.width - inset * 2f).coerceAtLeast(1f), (size.height - inset * 2f).coerceAtLeast(1f)),
                        style = Stroke(width = p)
                    )
                }
            }
    ) {
        if (cornerBmp != null) {
            Image(
                bitmap = cornerBmp,
                contentDescription = null,
                modifier = Modifier.size(cornerSize).align(Alignment.TopStart),
                contentScale = ContentScale.FillBounds
            )
            Image(
                bitmap = cornerBmp,
                contentDescription = null,
                modifier = Modifier.size(cornerSize).align(Alignment.TopEnd).graphicsLayer(scaleX = -1f),
                contentScale = ContentScale.FillBounds
            )
            Image(
                bitmap = cornerBmp,
                contentDescription = null,
                modifier = Modifier.size(cornerSize).align(Alignment.BottomStart).graphicsLayer(scaleY = -1f),
                contentScale = ContentScale.FillBounds
            )
            Image(
                bitmap = cornerBmp,
                contentDescription = null,
                modifier = Modifier.size(cornerSize).align(Alignment.BottomEnd).graphicsLayer(scaleX = -1f, scaleY = -1f),
                contentScale = ContentScale.FillBounds
            )
        }
        Box(modifier = Modifier.padding(contentPadding), content = content)
    }
}

/**
 * Real ruby-red lacquer circular Return button cropped from `xcj1_hd/img_12.png` (0, 0, 98, 98).
 */
@Composable
fun GuofengReturnButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp
) {
    val src = rememberCroppedAssetBitmap("xcj1_hd/img_12.png", 0, 0, 98, 98)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.9f else 1f, label = "retScale")

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .clip(CircleShape)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (src != null) {
            Image(bitmap = src, contentDescription = "返回", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
        } else {
            Box(
                Modifier.fillMaxSize().background(GuofengColors.CrimsonSeal, CircleShape).border(2.dp, GuofengColors.ImperialGold, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                GuofengThickText("返", fontSize = 18.sp, color = Color.White)
            }
        }
    }
}

/**
 * Real ruby-red lacquer circular Confirm button cropped from `xcj1_hd/img_12.png` (100, 0, 98, 98).
 */
@Composable
fun GuofengConfirmButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    enabled: Boolean = true
) {
    val src = rememberCroppedAssetBitmap("xcj1_hd/img_12.png", 100, 0, 98, 98)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed && enabled) 0.9f else 1f, label = "okScale")

    Box(
        modifier = modifier
            .size(size)
            .alpha(if (enabled) 1f else 0.45f)
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .clip(CircleShape)
            .clickable(enabled = enabled, interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (src != null) {
            Image(bitmap = src, contentDescription = "确认", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
        } else {
            Box(
                Modifier.fillMaxSize().background(GuofengColors.CrimsonSeal, CircleShape).border(2.dp, GuofengColors.ImperialGold, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                GuofengThickText("定", fontSize = 18.sp, color = Color.White)
            }
        }
    }
}

/**
 * Real `xcj1_hd/img_701.png` (800x160) ink-wash parchment scroll banner for save slots & lists.
 */
@Composable
fun GuofengScrollBanner(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 24.dp, vertical = 10.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val bmp = rememberAssetBitmap("xcj1_hd/img_701.png")
    Box(
        modifier = modifier
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .then(
                if (selected) Modifier.border(2.dp, GuofengColors.CrimsonGlow, RoundedCornerShape(4.dp))
                else Modifier
            )
    ) {
        if (bmp != null) {
            Image(
                bitmap = bmp,
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.FillBounds
            )
        } else {
            Box(
                Modifier
                    .matchParentSize()
                    .background(GuofengColors.ParchmentFill)
                    .border(2.dp, GuofengColors.BevelOuter)
            )
        }
        Box(modifier = Modifier.fillMaxWidth().padding(contentPadding), content = content)
    }
}

/**
 * Boutique Guofeng ink-lacquer & champagne-gold selection strip (replaces flat grey img_428 box).
 */
@Composable
fun GuofengMenuStrip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 44.dp,
    fontSize: TextUnit = 15.sp
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.97f else 1f, label = "stripScale")

    val bgBrush = if (selected) {
        Brush.horizontalGradient(
            listOf(Color(0xE86E1812), Color(0xF594251B), Color(0xE86E1812))
        )
    } else {
        Brush.horizontalGradient(
            listOf(Color(0xD8211812), Color(0xE62E2219), Color(0xD8211812))
        )
    }
    val rimColor = if (selected) GuofengColors.ImperialGold else Color(0xB8B89A6A)
    val ornamentColor = if (selected) Color(0xFFFFEAB0) else Color(0x99C7AC7E)

    Box(
        modifier = modifier
            .height(height)
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .clip(RoundedCornerShape(4.dp))
            .background(bgBrush)
            .border(1.dp, rimColor, RoundedCornerShape(4.dp))
            .drawBehind {
                val inset = 3.dp.toPx()
                // Top subtle silk specular sheen
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0x28FFF6DC), Color.Transparent),
                        startY = 0f,
                        endY = size.height * 0.48f
                    )
                )
                // Inner delicate hairline rule
                drawRect(
                    color = ornamentColor.copy(alpha = 0.45f),
                    topLeft = Offset(inset, inset),
                    size = Size((size.width - inset * 2f).coerceAtLeast(1f), (size.height - inset * 2f).coerceAtLeast(1f)),
                    style = Stroke(width = 0.7.dp.toPx())
                )
                // Left & right miniature diamond jade-gold end ornaments
                val r = 3.2.dp.toPx()
                val cy = size.height * 0.5f
                listOf(inset + 6.dp.toPx(), size.width - inset - 6.dp.toPx()).forEach { cx ->
                    val diamond = Path().apply {
                        moveTo(cx, cy - r)
                        lineTo(cx + r, cy)
                        lineTo(cx, cy + r)
                        lineTo(cx - r, cy)
                        close()
                    }
                    drawPath(diamond, color = ornamentColor)
                }
            }
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        GuofengThickText(
            text = label,
            fontSize = fontSize,
            color = if (selected) Color(0xFFFFF4CC) else Color(0xFFF3E8CE),
            outlineColor = Color(0xCC120A06),
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
    }
}

enum class GuofengBarKind { HP, MP, SP }

/**
 * Sleek boutique HP/MP/SP bar with luminous multi-band lacquer gradient and crisp specular highlight.
 */
@Composable
fun GuofengStatBar(
    current: Int,
    max: Int,
    kind: GuofengBarKind,
    modifier: Modifier = Modifier,
    height: Dp = 14.dp,
    showOrnateFrame: Boolean = true,
    showNumbers: Boolean = false
) {
    val ratio = if (max <= 0) 0f else (current.toFloat() / max.toFloat()).coerceIn(0f, 1f)
    val gradColors = when (kind) {
        GuofengBarKind.HP -> listOf(Color(0xFFEA5348), Color(0xFFB81C18), Color(0xFF720E0B))
        GuofengBarKind.MP -> listOf(Color(0xFF54B6FB), Color(0xFF1A62B8), Color(0xFF0E326C))
        GuofengBarKind.SP -> listOf(Color(0xFFFFE074), Color(0xFFD69A1D), Color(0xFF835809))
    }

    Box(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(height / 2))
            .background(Color(0xCC16100C))
            .border(
                width = if (showOrnateFrame) 1.dp else 0.75.dp,
                color = if (showOrnateFrame) Color(0xCCC4A56B) else Color(0x889F865E),
                shape = RoundedCornerShape(height / 2)
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(1.2.dp)) {
            val fillW = size.width * ratio
            if (fillW > 1f) {
                drawRoundRect(
                    brush = Brush.verticalGradient(gradColors),
                    topLeft = Offset.Zero,
                    size = Size(fillW, size.height),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2f, size.height / 2f)
                )
                // Glossy top micro-highlight
                drawRoundRect(
                    color = Color(0x38FFFFFF),
                    topLeft = Offset(1f, 0.5f),
                    size = Size((fillW - 2f).coerceAtLeast(0f), size.height * 0.38f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2f, size.height / 2f)
                )
            }
        }
        if (showNumbers) {
            val numFont = when {
                height <= 11.dp -> 8.sp
                height <= 14.dp -> 9.sp
                else -> 10.sp
            }
            GuofengThickText(
                text = "$current/$max",
                fontSize = numFont,
                color = Color(0xFFFFFBF0),
                maxLines = 1
            )
        }
    }
}

/**
 * Crisp boutique Chinese typography using hardware-accelerated soft drop shadow (never chunky 4-copy blur).
 */
@Composable
fun GuofengThickText(
    text: String,
    fontSize: TextUnit,
    color: Color = Color(0xFFFBF3DC),
    outlineColor: Color = Color(0xE0140C07),
    modifier: Modifier = Modifier,
    fontWeight: FontWeight = FontWeight.Bold,
    textAlign: TextAlign = TextAlign.Start,
    maxLines: Int = Int.MAX_VALUE
) {
    Text(
        text = text,
        color = color,
        style = TextStyle(
            fontSize = fontSize,
            fontWeight = fontWeight,
            textAlign = textAlign,
            shadow = Shadow(
                color = outlineColor,
                offset = Offset(0f, 1.2f),
                blurRadius = if (fontSize.value >= 16f) 4.0f else 2.6f
            )
        ),
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

enum class GuofengHudIcon {
    EYE, CHAT, COMPASS, MENU, SAVE, SWORD, BATTLE, INTERACT
}

/**
 * Unified boutique obsidian-jade & champagne-gold circular HUD medallion with crisp custom vector line art.
 */
@Composable
fun GuofengMedallionButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: GuofengHudIcon? = null,
    spriteAssetPath: String? = null,
    active: Boolean = false,
    badgeCount: Int = 0,
    accentCrimson: Boolean = false,
    size: Dp = 48.dp
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.90f else 1f, label = "medScale")

    val rimColor = when {
        active -> GuofengColors.JadeBright
        accentCrimson -> GuofengColors.ImperialGold
        else -> Color(0xD8D7BA82)
    }
    val iconColor = when {
        active -> Color(0xFF9DFDF1)
        accentCrimson -> Color(0xFFFFF0C4)
        else -> Color(0xFFF6E7C1)
    }
    val discBrush = when {
        active -> Brush.radialGradient(listOf(Color(0xEB226B68), Color(0xF00E2E33)))
        accentCrimson -> Brush.radialGradient(listOf(Color(0xF0A92A20), Color(0xF55C120D)))
        else -> Brush.radialGradient(listOf(Color(0xE02D231B), Color(0xEB15100C)))
    }

    Column(
        modifier = modifier
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box(
            modifier = Modifier.size(size),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(discBrush, CircleShape)
                    .border(1.3.dp, rimColor, CircleShape)
                    .padding(3.dp)
                    .border(0.6.dp, rimColor.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (icon != null) {
                    Canvas(modifier = Modifier.fillMaxSize(0.56f)) {
                        val sw = 1.9.dp.toPx()
                        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        val w = this.size.width
                        val h = this.size.height
                        val cx = w * 0.5f
                        val cy = h * 0.5f
                        when (icon) {
                            GuofengHudIcon.EYE -> {
                                val p = Path().apply {
                                    moveTo(w * 0.06f, cy)
                                    quadraticTo(cx, h * 0.10f, w * 0.94f, cy)
                                    quadraticTo(cx, h * 0.90f, w * 0.06f, cy)
                                    close()
                                }
                                drawPath(p, color = iconColor, style = stroke)
                                drawCircle(iconColor, radius = w * 0.16f, center = Offset(cx, cy), style = stroke)
                                drawCircle(iconColor, radius = w * 0.06f, center = Offset(cx, cy))
                            }
                            GuofengHudIcon.CHAT -> {
                                val p = Path().apply {
                                    moveTo(w * 0.12f, h * 0.18f)
                                    lineTo(w * 0.88f, h * 0.18f)
                                    lineTo(w * 0.88f, h * 0.68f)
                                    lineTo(w * 0.46f, h * 0.68f)
                                    lineTo(w * 0.24f, h * 0.88f)
                                    lineTo(w * 0.28f, h * 0.68f)
                                    lineTo(w * 0.12f, h * 0.68f)
                                    close()
                                }
                                drawPath(p, color = iconColor, style = stroke)
                                drawLine(iconColor, Offset(w * 0.28f, h * 0.38f), Offset(w * 0.72f, h * 0.38f), sw * 0.85f, StrokeCap.Round)
                                drawLine(iconColor, Offset(w * 0.28f, h * 0.52f), Offset(w * 0.58f, h * 0.52f), sw * 0.85f, StrokeCap.Round)
                            }
                            GuofengHudIcon.COMPASS -> {
                                drawCircle(iconColor, radius = w * 0.42f, center = Offset(cx, cy), style = stroke)
                                val needle = Path().apply {
                                    moveTo(cx, h * 0.16f)
                                    lineTo(cx + w * 0.12f, cy)
                                    lineTo(cx, h * 0.84f)
                                    lineTo(cx - w * 0.12f, cy)
                                    close()
                                }
                                drawPath(needle, color = iconColor, style = stroke)
                                drawCircle(iconColor, radius = w * 0.06f, center = Offset(cx, cy))
                            }
                            GuofengHudIcon.MENU -> {
                                // Stylized Chinese lattice / scroll emblem
                                drawRoundRect(
                                    color = iconColor,
                                    topLeft = Offset(w * 0.14f, h * 0.14f),
                                    size = Size(w * 0.72f, h * 0.72f),
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx()),
                                    style = stroke
                                )
                                drawLine(iconColor, Offset(w * 0.30f, h * 0.35f), Offset(w * 0.70f, h * 0.35f), sw, StrokeCap.Round)
                                drawLine(iconColor, Offset(w * 0.30f, h * 0.50f), Offset(w * 0.70f, h * 0.50f), sw, StrokeCap.Round)
                                drawLine(iconColor, Offset(w * 0.30f, h * 0.65f), Offset(w * 0.58f, h * 0.65f), sw, StrokeCap.Round)
                            }
                            GuofengHudIcon.SAVE -> {
                                // Antique scroll seal / bookmark save glyph
                                val p = Path().apply {
                                    moveTo(w * 0.22f, h * 0.14f)
                                    lineTo(w * 0.78f, h * 0.14f)
                                    lineTo(w * 0.78f, h * 0.88f)
                                    lineTo(cx, h * 0.68f)
                                    lineTo(w * 0.22f, h * 0.88f)
                                    close()
                                }
                                drawPath(p, color = iconColor, style = stroke)
                                drawCircle(iconColor, radius = w * 0.09f, center = Offset(cx, h * 0.40f))
                            }
                            GuofengHudIcon.SWORD -> {
                                // Diagonal flying sword blade + hilt + wind trail
                                drawLine(iconColor, Offset(w * 0.86f, h * 0.14f), Offset(w * 0.24f, h * 0.76f), sw * 1.15f, StrokeCap.Round)
                                drawLine(iconColor, Offset(w * 0.22f, h * 0.54f), Offset(w * 0.46f, h * 0.78f), sw, StrokeCap.Round)
                                drawLine(iconColor, Offset(w * 0.14f, h * 0.86f), Offset(w * 0.28f, h * 0.72f), sw * 1.1f, StrokeCap.Round)
                                drawLine(iconColor.copy(alpha = 0.6f), Offset(w * 0.16f, h * 0.36f), Offset(w * 0.44f, h * 0.18f), sw * 0.75f, StrokeCap.Round)
                            }
                            GuofengHudIcon.BATTLE -> {
                                // Crossed twin blades
                                drawLine(iconColor, Offset(w * 0.18f, h * 0.18f), Offset(w * 0.82f, h * 0.82f), sw * 1.05f, StrokeCap.Round)
                                drawLine(iconColor, Offset(w * 0.82f, h * 0.18f), Offset(w * 0.18f, h * 0.82f), sw * 1.05f, StrokeCap.Round)
                                drawLine(iconColor, Offset(w * 0.16f, h * 0.68f), Offset(w * 0.32f, h * 0.84f), sw * 0.9f, StrokeCap.Round)
                                drawLine(iconColor, Offset(w * 0.84f, h * 0.68f), Offset(w * 0.68f, h * 0.84f), sw * 0.9f, StrokeCap.Round)
                            }
                            GuofengHudIcon.INTERACT -> {
                                // Sparkling four-point star interact emblem
                                val star = Path().apply {
                                    moveTo(cx, h * 0.08f)
                                    quadraticTo(cx, cy, w * 0.92f, cy)
                                    quadraticTo(cx, cy, cx, h * 0.92f)
                                    quadraticTo(cx, cy, w * 0.08f, cy)
                                    quadraticTo(cx, cy, cx, h * 0.08f)
                                    close()
                                }
                                drawPath(star, color = iconColor)
                            }
                        }
                    }
                } else {
                    GuofengThickText(
                        text = label.take(2),
                        fontSize = 12.sp,
                        color = iconColor,
                        maxLines = 1
                    )
                }
            }
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(17.dp)
                        .background(GuofengColors.CrimsonGlow, CircleShape)
                        .border(1.dp, Color(0xFFFFF5DC), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (badgeCount > 9) "9+" else "$badgeCount",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        GuofengThickText(
            text = label,
            fontSize = 10.sp,
            color = if (active) GuofengColors.JadeBright else Color(0xFFFBF2DC),
            outlineColor = Color(0xEE100906),
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

/**
 * Boutique Guofeng cinnabar-lacquer / ivory-parchment action button with hairline metallic trim & press animation.
 */
@Composable
fun GuofengParchmentButton(
    label: String,
    modifier: Modifier = Modifier,
    crimson: Boolean = false,
    enabled: Boolean = true,
    fontSize: TextUnit = 13.sp,
    height: Dp = 36.dp,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed && enabled) 0.95f else 1f, label = "btnScale")

    val bgBrush = if (crimson) {
        Brush.verticalGradient(listOf(Color(0xFFA82C23), Color(0xFF7B1A13), Color(0xFF5D110C)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFF3ECDA), Color(0xFFE3D7BA), Color(0xFFD2C39F)))
    }
    val outerBorder = if (crimson) Color(0xE8E8C374) else Color(0xCC6E5438)
    val textColor = when {
        crimson -> Color(0xFFFFF5D8)
        enabled -> Color(0xFF23160E)
        else -> Color(0xFF6A5C4B)
    }

    Box(
        modifier = modifier
            .height(height)
            .alpha(if (enabled) 1f else 0.58f)
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .clip(RoundedCornerShape(4.dp))
            .background(bgBrush)
            .border(1.dp, outerBorder, RoundedCornerShape(4.dp))
            .drawBehind {
                // Delicate top specular highlight
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(if (crimson) 0x30FFECC0 else 0x55FFFFFF), Color.Transparent),
                        startY = 0f,
                        endY = size.height * 0.45f
                    )
                )
            }
            .clickable(enabled = enabled, interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        if (crimson) {
            GuofengThickText(label, fontSize = fontSize, color = textColor, maxLines = 1)
        } else {
            Text(
                text = label,
                color = textColor,
                fontSize = fontSize,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
