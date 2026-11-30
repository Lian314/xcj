package com.xcj2.app.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xcj2.app.ui.theme.*
import com.xcj2.data.AssetPortraitResolver

object AssetBitmapCache {
    // Memory-bounded thread-safe LRU cache (max 48 MB or 1/5 JVM heap) to eliminate OOM risk across long sessions
    private val maxCacheKb: Int = run {
        val heapKb = (Runtime.getRuntime().maxMemory() / 1024L).toInt()
        (heapKb / 5).coerceIn(16 * 1024, 48 * 1024)
    }
    private val cache = object : LruCache<String, ImageBitmap>(maxCacheKb) {
        override fun sizeOf(key: String, value: ImageBitmap): Int {
            val bytesPerPixel = if (key.endsWith(".jpg", ignoreCase = true) || key.endsWith(".webp", ignoreCase = true)) 2 else 4
            return ((value.width.toLong() * value.height.toLong() * bytesPerPixel) / 1024L).toInt().coerceAtLeast(1)
        }
    }
    private val missingPaths = java.util.Collections.synchronizedSet(mutableSetOf<String>())

    fun load(context: Context, assetPath: String): ImageBitmap? {
        cache.get(assetPath)?.let { return it }
        if (assetPath in missingPaths) return null
        val isOpaqueBackdrop = assetPath.endsWith(".jpg", ignoreCase = true) ||
            assetPath.endsWith(".jpeg", ignoreCase = true) ||
            assetPath.endsWith(".webp", ignoreCase = true)
        val bmp = runCatching {
            val opts = BitmapFactory.Options().apply {
                // Opaque backdrops decode to RGB_565 (half RAM footprint); transparent PNG portraits stay ARGB_8888
                inPreferredConfig = if (isOpaqueBackdrop) Bitmap.Config.RGB_565 else Bitmap.Config.ARGB_8888
            }
            context.assets.open(assetPath).use { stream ->
                BitmapFactory.decodeStream(stream, null, opts)?.asImageBitmap()
            }
        }.getOrNull()
        if (bmp != null) {
            cache.put(assetPath, bmp)
        } else {
            missingPaths.add(assetPath)
        }
        return bmp
    }

    fun clear() {
        cache.evictAll()
        missingPaths.clear()
    }

    fun resolvePortraitPath(portraitKey: String?): String? =
        AssetPortraitResolver.resolvePortraitPath(portraitKey)

    fun resolveEnemyOrBossSpritePath(bossId: String?, enemyId: String?, spriteId: String?): String =
        AssetPortraitResolver.resolveEnemyOrBossSpritePath(bossId, enemyId, spriteId)

    fun resolveBattleBackdrop(sceneId: String?, isRift: Boolean, isBoss: Boolean): String =
        AssetPortraitResolver.resolveBattleBackdrop(sceneId, isRift, isBoss)
}

@Composable
fun PortraitAvatar(
    portraitKey: String?,
    fallbackLabel: String,
    modifier: Modifier = Modifier,
    borderColor: Color = GuofengColors.BevelHighlight,
    circle: Boolean = false
) {
    val context = LocalContext.current
    val path = remember(portraitKey) { AssetBitmapCache.resolvePortraitPath(portraitKey) }
    val bmp = remember(path) { path?.let { AssetBitmapCache.load(context, it) } }
    val shape = if (circle) CircleShape else RoundedCornerShape(4.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Color(0xFF3A291C), Color(0xFF1D130C))))
            .border(1.5.dp, GuofengColors.BevelOuter, shape)
            .border(1.dp, borderColor.copy(alpha = 0.85f), shape),
        contentAlignment = Alignment.Center
    ) {
        if (bmp != null) {
            Image(
                bitmap = bmp,
                contentDescription = fallbackLabel,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            GuofengThickText(
                text = fallbackLabel.take(2),
                fontSize = 18.sp,
                color = GuofengColors.ImperialGold
            )
        }
    }
}

@Composable
fun StandingPortraitImage(
    portraitKey: String?,
    fallbackLabel: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val path = remember(portraitKey) { AssetBitmapCache.resolvePortraitPath(portraitKey) }
    val bmp = remember(path) { path?.let { AssetBitmapCache.load(context, it) } }
    if (bmp != null) {
        // Every standing portrait renders borderless with transparent background directly over scroll/scene (matching Part 1 heroHead)
        Image(
            bitmap = bmp,
            contentDescription = fallbackLabel,
            contentScale = ContentScale.Fit,
            alignment = Alignment.BottomCenter,
            modifier = modifier
        )
    } else {
        PortraitAvatar(portraitKey, fallbackLabel, modifier = modifier)
    }
}

@Composable
fun EnemySpriteBox(
    bossId: String?,
    enemyId: String?,
    spriteId: String?,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val path = remember(bossId, enemyId, spriteId) {
        AssetBitmapCache.resolveEnemyOrBossSpritePath(bossId, enemyId, spriteId)
    }
    val bmp = remember(path) { AssetBitmapCache.load(context, path) }
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        if (bmp != null) {
            Image(
                bitmap = bmp,
                contentDescription = contentDescription,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            GuofengThickText(
                text = contentDescription.take(2),
                color = GuofengColors.ImperialGold,
                fontSize = 18.sp
            )
        }
    }
}
