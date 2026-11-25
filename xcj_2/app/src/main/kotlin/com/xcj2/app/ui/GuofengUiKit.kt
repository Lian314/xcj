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
 * Real `xcj1_hd/img_428.png` carved ink-gray strip + crimson selection glow.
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
    val unsel = rememberCroppedAssetBitmap("xcj1_hd/img_428.png", 0, 16, 280, 80)
    val sel = rememberCroppedAssetBitmap("xcj1_hd/img_428.png", 280, 0, 312, 112)
    Box(
        modifier = modifier
            .height(height)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        // Rich dark ink/crimson lacquer interior fill behind the carved img_428 border (img_428 center is transparent!)
        Box(
            Modifier
                .matchParentSize()
                .padding(horizontal = 4.dp, vertical = 3.dp)
                .background(
                    if (selected) Color(0xD85A1712) else Color(0xC8241D18),
                    RoundedCornerShape(3.dp)
                )
        )
        if (unsel != null) {
            Image(
                bitmap = unsel,
                contentDescription = label,
                modifier = Modifier.matchParentSize().padding(horizontal = 2.dp, vertical = 2.dp),
                contentScale = ContentScale.FillBounds
            )
        }
        if (selected && sel != null) {
            Image(
                bitmap = sel,
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.FillBounds
            )
        } else if (unsel == null) {
            Box(
                Modifier
                    .matchParentSize()
                    .border(1.5.dp, if (selected) GuofengColors.ImperialGold else GuofengColors.BevelHighlight)
            )
        }
        GuofengThickText(
            text = label,
            fontSize = fontSize,
            color = if (selected) GuofengColors.ImperialGold else Color(0xFFF3EAD3),
            outlineColor = GuofengColors.InkDark,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
    }
}

enum class GuofengBarKind { HP, MP, SP }

/**
 * Ornate Part 1 HP/MP/SP bar using `xcj1_hd/img_16.png` & Part 1's 5-band gradient bevel (`heroProColor`).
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
    val frameBmp = if (showOrnateFrame) rememberAssetBitmap("xcj1_hd/img_16.png") else null
    val bands = when (kind) {
        GuofengBarKind.HP -> listOf(Color(0xFF610000), Color(0xFFAA1614), Color(0xFFEB5248), Color(0xFFB81B18), Color(0xFF4F0000))
        GuofengBarKind.MP -> listOf(Color(0xFF0A2454), Color(0xFF1758A8), Color(0xFF56B0FA), Color(0xFF1A5FB4), Color(0xFF071D44))
        GuofengBarKind.SP -> listOf(Color(0xFF4E3405), Color(0xFFB38012), Color(0xFFF6D55C), Color(0xFFC28E1A), Color(0xFF442C04))
    }

    Box(
        modifier = modifier
            .height(height)
            .background(Color(0xFF1B120C), RoundedCornerShape(3.dp))
            .border(1.dp, GuofengColors.BevelHighlight, RoundedCornerShape(3.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(1.5.dp)) {
            val fillW = size.width * ratio
            if (fillW > 1f) {
                val bandH = size.height / bands.size
                bands.forEachIndexed { i, col ->
                    drawRect(
                        color = col,
                        topLeft = Offset(0f, i * bandH),
                        size = Size(fillW, bandH + 0.5f)
                    )
                }
            }
        }
        if (frameBmp != null) {
            Image(
                bitmap = frameBmp,
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.FillBounds,
                alpha = 0.55f
            )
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
                color = Color.White,
                maxLines = 1
            )
        }
    }
}

/**
 * Crisp outlined Chinese typography replicating `CWADraw.drawThickString()`.
 */
@Composable
fun GuofengThickText(
    text: String,
    fontSize: TextUnit,
    color: Color = Color(0xFFFBF3DC),
    outlineColor: Color = Color(0xFF1D120B),
    modifier: Modifier = Modifier,
    fontWeight: FontWeight = FontWeight.Bold,
    textAlign: TextAlign = TextAlign.Start,
    maxLines: Int = Int.MAX_VALUE
) {
    val style = TextStyle(
        fontSize = fontSize,
        fontWeight = fontWeight,
        textAlign = textAlign
    )
    Box(modifier = modifier) {
        val offsets = arrayOf(-1.1f to 0f, 1.1f to 0f, 0f to -1.1f, 0f to 1.1f)
        offsets.forEach { (ox, oy) ->
            Text(
                text = text,
                color = outlineColor,
                style = style,
                maxLines = maxLines,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.offset(x = ox.dp, y = oy.dp)
            )
        }
        Text(
            text = text,
            color = color,
            style = style,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Sculpted circular corner medallion button matching Part 1's `HeroControl.java` corner HUD buttons.
 */
@Composable
fun GuofengMedallionButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    spriteAssetPath: String? = null,
    active: Boolean = false,
    badgeCount: Int = 0,
    accentCrimson: Boolean = false,
    size: Dp = 54.dp
) {
    val spriteBmp = spriteAssetPath?.let { rememberAssetBitmap(it) }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.91f else 1f, label = "medScale")

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        val rimOuter = when {
            active -> GuofengColors.JadeBright
            accentCrimson -> GuofengColors.ImperialGold
            else -> GuofengColors.BevelHighlight
        }
        val discBrush = when {
            active -> Brush.radialGradient(listOf(Color(0xFF286968), Color(0xFF122E34)))
            accentCrimson -> Brush.radialGradient(listOf(Color(0xFFB33224), Color(0xFF621710)))
            else -> Brush.radialGradient(listOf(Color(0xFF443121), Color(0xFF21160E)))
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(discBrush, CircleShape)
                .border(2.dp, GuofengColors.BevelOuter, CircleShape)
                .padding(2.dp)
                .border(1.5.dp, rimOuter, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (spriteBmp != null) {
                Image(
                    bitmap = spriteBmp,
                    contentDescription = label,
                    modifier = Modifier.fillMaxSize(0.86f),
                    contentScale = ContentScale.Fit
                )
            } else {
                GuofengThickText(
                    text = label,
                    fontSize = if (label.length >= 3) 10.sp else 12.sp,
                    color = if (active) GuofengColors.JadeBright else Color(0xFFFAF0D4),
                    maxLines = 1
                )
            }
        }
        if (spriteBmp != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 5.dp)
                    .background(Color(0xE020140D), RoundedCornerShape(3.dp))
                    .border(1.dp, rimOuter, RoundedCornerShape(3.dp))
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            ) {
                GuofengThickText(
                    text = label,
                    fontSize = 9.sp,
                    color = if (active) GuofengColors.JadeBright else Color(0xFFFAF0D4),
                    maxLines = 1
                )
            }
        }
        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(18.dp)
                    .background(GuofengColors.CrimsonGlow, CircleShape)
                    .border(1.dp, Color.White, CircleShape),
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
}

/**
 * Carved antique wood/parchment action button (never Material3 pill!).
 */
@Composable
fun GuofengParchmentButton(
    label: String,
    modifier: Modifier = Modifier,
    crimson: Boolean = false,
    enabled: Boolean = true,
    fontSize: TextUnit = 13.sp,
    height: Dp = 38.dp,
    onClick: () -> Unit
) {
    val bgTop = if (crimson) Color(0xFFA93026) else Color(0xFFD9D1AD)
    val bgBot = if (crimson) Color(0xFF6B1A14) else Color(0xFFB4A97E)
    val borderColor = if (crimson) GuofengColors.ImperialGold else GuofengColors.BevelOuter
    val textColor = when {
        crimson -> Color(0xFFFFF1CE)
        enabled -> GuofengColors.InkDark
        else -> Color(0xFF5A4E3F)
    }

    Box(
        modifier = modifier
            .height(height)
            .alpha(if (enabled) 1f else 0.66f)
            .background(Brush.verticalGradient(listOf(bgTop, bgBot)), RoundedCornerShape(3.dp))
            .border(1.5.dp, borderColor, RoundedCornerShape(3.dp))
            .padding(2.dp)
            .border(1.dp, if (crimson) Color(0xFF47100B) else GuofengColors.BevelHighlight, RoundedCornerShape(2.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp),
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
