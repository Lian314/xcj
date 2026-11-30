package com.xcj2.engine2d

import android.content.Context
import android.graphics.*
import android.os.Build
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import com.xcj2.model.ChestDefinition
import com.xcj2.model.DoorDefinition
import com.xcj2.model.NpcPlacement
import com.xcj2.model.RoomDefinition
import kotlin.math.*

/**
 * Hardware-accelerated 60 FPS 2D World Canvas with:
 * - Frustum-culled 64px tilemap rendering with beveled tiles, wall caps, and Star-Rift circuit details
 * - Real cached Bitmap sprites loaded from `legacy_ported/sprites/` & `art_generated/` with directional flip, walk/idle bob, and drop shadows
 * - Real World <-> Star-Rift dual layer transition (450ms radial ripple + AGSL on API 33+ / Canvas clipPath fallback on API 26..32)
 * - Tap-to-walk A* pathfinding + Floating Left Virtual Joystick
 * - Zero-allocation per-frame Paint/Rect/Bitmap draw loop
 */
class WorldSurfaceView(context: Context) : SurfaceView(context), SurfaceHolder.Callback {

    companion object {
        const val TILE_SIZE = 64f
        const val BASE_VIEWPORT_HEIGHT = 720f
        const val RIFT_TRANSITION_MS = 450f

        private const val AGSL_RIFT_RING_SHADER = """
            uniform float2 uCenter;
            uniform float uRadius;
            uniform float uTime;
            half4 main(float2 fragCoord) {
                float d = distance(fragCoord, uCenter);
                float band = exp(-abs(d - uRadius) * 0.045);
                float shimmer = 0.5 + 0.5 * sin(uTime * 12.0 + fragCoord.x * 0.05);
                half3 col = mix(half3(0.45, 0.20, 0.95), half3(0.15, 0.95, 0.88), shimmer);
                return half4(col * band, band * 0.85);
            }
        """
    }

    interface WorldInteractionListener {
        fun onInteractNpc(npc: NpcPlacement)
        fun onOpenChest(chest: ChestDefinition)
        fun onEnterDoor(door: DoorDefinition)
        fun onPlayerTileMoved(tx: Int, ty: Int)
    }

    var listener: WorldInteractionListener? = null
    var doorLabelResolver: ((String) -> String)? = null

    private var room: RoomDefinition? = null
    private var doorLabels: Map<String, String> = emptyMap()
    private var openedChests: Set<String> = emptySet()
    private var riftActive: Boolean = false
    private var swordFlightActive: Boolean = false
    private var worldSpeedMultiplier: Float = 1.0f
    private var playerName: String = "方天涯"

    // Player continuous position (world pixels) + facing & motion state
    private var playerPxX = 6f * TILE_SIZE + TILE_SIZE * 0.5f
    private var playerPxY = 7f * TILE_SIZE + TILE_SIZE * 0.5f
    private var prevPlayerPxX = playerPxX
    private var prevPlayerPxY = playerPxY
    private var lastTileX = 6
    private var lastTileY = 7
    private var playerFacingLeft = false
    private var playerIsMoving = false

    // Collision grids (real & rift)
    private var collisionReal = IntArray(1)
    private var collisionRift = IntArray(1)

    // A* path queue
    private val currentPath = ArrayDeque<GridPoint>()
    private var pendingNpc: NpcPlacement? = null
    private var pendingChest: ChestDefinition? = null
    private var pendingDoor: DoorDefinition? = null

    // Virtual Joystick state
    private var joystickPointerId = -1
    private var joystickOriginX = 0f
    private var joystickOriginY = 0f
    private var joystickCurX = 0f
    private var joystickCurY = 0f
    private var joyDirX = 0f
    private var joyDirY = 0f

    // Party followers + Quest Tracker target
    private var partyHeroIds: List<String> = emptyList()
    private val trailX = FloatArray(48) { playerPxX }
    private val trailY = FloatArray(48) { playerPxY }
    private val trailLeft = BooleanArray(48) { false }
    private var trailHead = 0
    private var questTargetTileX: Int? = null
    private var questTargetTileY: Int? = null

    // Star-Rift ripple transition & room fade-in state
    private var riftTransitionProgress = 1f
    private var roomFadeAlpha = 0f
    private var animTimeSec = 0f

    // Cached Bitmaps loaded lazily once per asset path (never allocated per frame!)
    private val spriteBitmapCache = HashMap<String, Bitmap?>()
    private var currentBakedMapPath: String? = null
    private var currentBakedMapBitmap: Bitmap? = null
    private val npcAssetPathCache = HashMap<String, String>()
    private val playerSpritePaths = arrayOf(
        "legacy_ported/sprites/spr_0_f0.png",
        "legacy_ported/sprites/spr_0_f1.png",
        "legacy_ported/sprites/spr_0_f2.png",
        "legacy_ported/sprites/spr_0_f3.png"
    )
    private val trackerArrowPaths = arrayOf(
        "legacy_ported/sprites/spr_143_f0.png",
        "legacy_ported/sprites/spr_143_f1.png"
    )

    // Reusable Paint / Path / Rect pools (Zero-Allocation Render Loop!)
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val tilePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val tileAccentPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.5f
    }
    private val wallPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val wallCapPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val actorPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(115, 4, 6, 16)
    }
    private val spritePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val chestTrimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(252, 244, 224)
        textSize = 14f
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }
    private val labelBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(175, 18, 13, 10)
    }
    private val labelBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(175, 212, 180, 118)
        style = Paint.Style.STROKE
        strokeWidth = 1.2f
    }
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 8f
    }
    private val portalRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }
    private val portalDashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.6f
        pathEffect = DashPathEffect(floatArrayOf(8f, 6f), 0f)
    }
    private val ambientMotePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val joyBasePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(90, 255, 255, 255)
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }
    private val joyKnobPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(170, 56, 224, 210)
    }
    private val rippleClipPath = Path()
    private val portraitClipPath = Path()
    private val tmpRect = RectF()
    private val tmpRect2 = RectF()
    private val tmpSrcRect = Rect()
    private val runtimeShaderPaint: Paint? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        runCatching {
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RuntimeShader(AGSL_RIFT_RING_SHADER)
            }
        }.getOrNull()
    } else null

    private var surfaceReady = false
    private val loop = GameLoopController(
        onFixedUpdate = ::fixedUpdate,
        onRender = ::renderFrame
    )

    init {
        holder.addCallback(this)
        isFocusable = true
        // Pre-warm player & quest tracker sprites once
        playerSpritePaths.forEach { loadCachedBitmap(it) }
        trackerArrowPaths.forEach { loadCachedBitmap(it) }
    }

    private fun loadCachedBitmap(assetPath: String): Bitmap? {
        if (spriteBitmapCache.containsKey(assetPath)) {
            val cached = spriteBitmapCache[assetPath]
            if (cached == null || !cached.isRecycled) return cached
        }
        val bmp = runCatching {
            context.assets.open(assetPath).use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        }.getOrNull()
        spriteBitmapCache[assetPath] = bmp
        return bmp
    }

    private fun decodeBakedMapBitmap(assetPath: String): Bitmap? {
        val opts = BitmapFactory.Options().apply {
            // Baked world maps are opaque; RGB_565 cuts decoded GPU/RAM footprint in half!
            inPreferredConfig = Bitmap.Config.RGB_565
        }
        val candidates = if (assetPath.endsWith(".webp", ignoreCase = true)) {
            listOf(assetPath, assetPath.removeSuffix(".webp") + ".png")
        } else {
            listOf(assetPath)
        }
        for (p in candidates) {
            val bmp = runCatching {
                context.assets.open(p).use { stream -> BitmapFactory.decodeStream(stream, null, opts) }
            }.getOrNull()
            if (bmp != null) return bmp
        }
        return null
    }

    private fun resolveBakedMapAssetPath(r: RoomDefinition): String {
        val ts = r.tilesetSource.lowercase()
        if (ts.startsWith("legacy_map_")) {
            return "maps_baked/${ts}.webp"
        }
        val legacyMapId = when (ts) {
            "campus_modern" -> when {
                r.roomId.endsWith("R01") -> 6   // 男寝404室：开阔透亮木地板三窗室内图（无中隔断遮挡）
                r.roomId.endsWith("R02") -> 8   // 第三教学楼：讲台排座大讲堂
                r.roomId.endsWith("R03") -> 21  // 校园主大道：开阔青瓦石板书院广场
                r.roomId.endsWith("R04") -> 29  // 人文学院花园：溪桥花庭园林
                r.roomId.endsWith("R05") -> 11  // 图书馆古籍层：古雅大藏书殿
                else -> 28                      // 校史馆操场：金秋庭院广场
            }
            "city_modern" -> when {
                r.roomId.endsWith("R02") -> 12  // 24小时便利店：温馨木质商铺
                r.roomId.endsWith("R03") -> 6   // 后巷猫咖：雅致茶座室内
                r.roomId.endsWith("R04") -> 7   // 老街旧书城：静谧书房室内
                r.roomId.endsWith("R05") -> 28  // 商业街十字口：金秋古街
                else -> 24                      // 银杏路商业街：金秋银杏长街
            }
            "subway_rift" -> if (r.roomId.endsWith("R02") || r.roomId.endsWith("R04")) 36 else 34
            "night_market" -> when {
                r.roomId.endsWith("R02") -> 27  // 古玩盲盒巷：秋色集市小道
                r.roomId.endsWith("R03") -> 6   // 编辑部室内
                r.roomId.endsWith("R04") -> 7   // 路人甲剧本杀店
                r.roomId.endsWith("R05") -> 24  // 奶茶院烤炉
                else -> 28                      // 老城夜市主街
            }
            "retro_park" -> when {
                r.roomId.endsWith("R01") -> 12  // 装机改装店
                r.roomId.endsWith("R02") -> 6   // 怀旧网吧大厅
                r.roomId.endsWith("R03") -> 4   // 1998旧机房
                else -> 21                      // 软件园中庭
            }
            "cyber_dc" -> if (r.roomId.endsWith("R03") || r.roomId.endsWith("R05")) 36 else 34
            "guixu_hq" -> when {
                r.roomId.endsWith("R01") -> 11  // 总部一楼大厅
                r.roomId.endsWith("R03") -> 22  // 66层生态花园中庭
                r.roomId.endsWith("R04") -> 10  // 88层总裁办公室
                r.roomId.endsWith("R05") -> 36  // 星能反应堆核心
                else -> 9                       // 42层KPI办公大堂
            }
            "star_rift" -> 34
            "coastal_obs" -> if (r.roomId.endsWith("R04") || r.roomId.endsWith("R02")) 31 else 28
            "fengdu_cyber" -> when {
                r.roomId.endsWith("R03") || r.roomId.endsWith("R04") -> 32
                r.roomId.endsWith("R05") || r.roomId.endsWith("R06") -> 33
                else -> 30
            }
            "heaven_celestial" -> if (r.roomId.endsWith("R03") || r.roomId.endsWith("R06")) 36 else 22
            "tianxingyan_final" -> if (r.roomId.endsWith("R03") || r.roomId.endsWith("R04")) 36 else 34
            else -> 14
        }
        return "maps_baked/legacy_map_${legacyMapId}.webp"
    }

    private fun resolveHeroWalkFrames(heroOrSpriteId: String): Array<String> {
        val sprId = when (heroOrSpriteId.lowercase()) {
            "fang", "hero_fang" -> 0
            "xiyu", "hero_xiyu" -> 1
            "wanqing", "hero_wanqing" -> 2
            "lu", "hero_lu" -> 12
            "muyunfeng", "hero_muyunfeng" -> 3
            "su", "hero_su" -> 4
            else -> 2
        }
        return arrayOf(
            "legacy_ported/sprites/spr_${sprId}_f0.png",
            "legacy_ported/sprites/spr_${sprId}_f1.png",
            "legacy_ported/sprites/spr_${sprId}_f2.png",
            "legacy_ported/sprites/spr_${sprId}_f3.png"
        )
    }

    private fun resolveNpcSpriteAssetPath(spriteId: String): String {
        npcAssetPathCache[spriteId]?.let { return it }
        val key = spriteId.lowercase()
        val resolved = when {
            key == "hero_xiyu" -> "legacy_ported/sprites/spr_1_f0.png"
            key == "hero_wanqing" -> "legacy_ported/sprites/spr_2_f0.png"
            key == "hero_lu" -> "legacy_ported/sprites/spr_12_f0.png"
            key == "hero_muyunfeng" -> "legacy_ported/sprites/spr_3_f0.png"
            key == "hero_su" -> "legacy_ported/sprites/spr_4_f0.png"
            key == "npc_xu" || key == "npc_laolu" -> "legacy_ported/sprites/spr_11_f0.png"
            key == "npc_clerk" -> "legacy_ported/sprites/spr_12_f0.png"
            key == "npc_wangruoli" -> "legacy_ported/sprites/spr_88_f0.png"
            key == "npc_qingning" -> "legacy_ported/sprites/spr_91_f0.png"
            key == "npc_ling" -> "legacy_ported/sprites/spr_90_f0.png"
            key == "npc_queen" -> "legacy_ported/sprites/spr_118_f0.png"
            key == "npc_emperor" -> "legacy_ported/sprites/spr_107_f0.png"
            key == "npc_suxinglan" -> "legacy_ported/sprites/spr_87_f0.png"
            key == "npc_xingnian" -> "legacy_ported/sprites/spr_5_f0.png"
            key == "prop_vending" -> "legacy_ported/sprites/spr_7_f0.png"
            key == "prop_workshop" -> "legacy_ported/sprites/spr_6_f0.png"
            key.startsWith("boss_") -> "legacy_ported/sprites/spr_107_f0.png"
            key.startsWith("xx_") -> {
                val num = key.removePrefix("xx_").removePrefix("xx").toIntOrNull()
                val newPool = intArrayOf(92, 96, 120, 93, 107, 106, 91, 98, 121, 113, 95, 118, 102, 94)
                when {
                    num != null && num in 0..13 -> "legacy_ported/sprites/spr_${157 + num}_f0.png"
                    num != null && num in 14..27 -> "legacy_ported/sprites/spr_${newPool[num - 14]}_f0.png"
                    else -> "legacy_ported/sprites/spr_157_f0.png"
                }
            }
            else -> "legacy_ported/sprites/spr_12_f0.png"
        }
        npcAssetPathCache[spriteId] = resolved
        return resolved
    }

    fun bindRoom(
        newRoom: RoomDefinition,
        spawnX: Int,
        spawnY: Int,
        openedChestIds: Set<String>,
        isRift: Boolean,
        isSwordFlight: Boolean,
        speedMultiplier: Float = 1.0f
    ) {
        val hadRoom = room != null
        val roomChanged = room?.roomId != newRoom.roomId
        val riftChanged = hadRoom && !roomChanged && riftActive != isRift
        room = newRoom
        openedChests = openedChestIds
        riftActive = isRift
        swordFlightActive = isSwordFlight
        worldSpeedMultiplier = speedMultiplier.coerceIn(0.5f, 2.5f)
        if (riftChanged) {
            riftTransitionProgress = 0f
        }
        if (roomChanged) {
            val safeX = spawnX.coerceIn(1, (newRoom.width - 2).coerceAtLeast(1))
            val safeY = spawnY.coerceIn(1, (newRoom.height - 2).coerceAtLeast(1))
            buildCollisionGrids(newRoom, safeX, safeY)
            doorLabels = newRoom.doors.associate { d ->
                val targetName = doorLabelResolver?.invoke(d.targetRoomId) ?: d.targetRoomId
                d.id to "前往：$targetName"
            }
            val bakedPath = resolveBakedMapAssetPath(newRoom)
            if (bakedPath != currentBakedMapPath) {
                val oldBmp = currentBakedMapBitmap
                currentBakedMapPath = bakedPath
                currentBakedMapBitmap = decodeBakedMapBitmap(bakedPath)
                if (oldBmp != null && oldBmp !== currentBakedMapBitmap && !oldBmp.isRecycled) {
                    oldBmp.recycle()
                }
            }
            if (hadRoom) {
                roomFadeAlpha = 1f
            }
            // Pre-warm NPC sprites for this room outside renderFrame
            for (npc in newRoom.npcs) {
                loadCachedBitmap(resolveNpcSpriteAssetPath(npc.spriteId))
            }
            playerPxX = safeX * TILE_SIZE + TILE_SIZE * 0.5f
            playerPxY = safeY * TILE_SIZE + TILE_SIZE * 0.5f
            prevPlayerPxX = playerPxX
            prevPlayerPxY = playerPxY
            lastTileX = safeX
            lastTileY = safeY
            for (i in trailX.indices) {
                trailX[i] = playerPxX
                trailY[i] = playerPxY
                trailLeft[i] = false
            }
            currentPath.clear()
            clearPendingTargets()
        }
    }

    fun setQuestTrackerTarget(tx: Int?, ty: Int?) {
        questTargetTileX = tx
        questTargetTileY = ty
    }

    fun setPartyVisuals(heroIds: List<String>) {
        val cleaned = heroIds.filter { it.isNotBlank() && it.lowercase() != "fang" }.take(2)
        if (cleaned != partyHeroIds) {
            partyHeroIds = cleaned
            cleaned.forEach { hid ->
                resolveHeroWalkFrames(hid).forEach { loadCachedBitmap(it) }
            }
        }
    }

    fun updateDynamicFlags(
        openedChestIds: Set<String>,
        isRift: Boolean,
        isSwordFlight: Boolean,
        speedMultiplier: Float = worldSpeedMultiplier
    ) {
        openedChests = openedChestIds
        if (room != null && riftActive != isRift) {
            riftActive = isRift
            riftTransitionProgress = 0f
        } else {
            riftActive = isRift
        }
        swordFlightActive = isSwordFlight
        worldSpeedMultiplier = speedMultiplier.coerceIn(0.5f, 2.5f)
    }

    fun interactNearest() {
        val r = room ?: return
        val px = (playerPxX / TILE_SIZE).toInt()
        val py = (playerPxY / TILE_SIZE).toInt()
        r.npcs.minByOrNull { hypot((it.x - px).toDouble(), (it.y - py).toDouble()) }?.let { npc ->
            if (hypot((npc.x - px).toDouble(), (npc.y - py).toDouble()) <= 3.0) {
                listener?.onInteractNpc(npc)
                return
            }
        }
        r.chests.filter { it.chestId !in openedChests && (it.tier != "RIFT" || riftActive) }
            .minByOrNull { hypot((it.x - px).toDouble(), (it.y - py).toDouble()) }?.let { ch ->
                if (hypot((ch.x - px).toDouble(), (ch.y - py).toDouble()) <= 2.5) {
                    listener?.onOpenChest(ch)
                    return
                }
            }
        r.doors.filter { !it.requireRift || riftActive }
            .minByOrNull { hypot((it.x - px).toDouble(), (it.y - py).toDouble()) }?.let { door ->
                if (hypot((door.x - px).toDouble(), (door.y - py).toDouble()) <= 2.5) {
                    listener?.onEnterDoor(door)
                }
            }
    }

    private fun buildCollisionGrids(r: RoomDefinition, spawnX: Int, spawnY: Int) {
        val total = r.width * r.height
        val real = IntArray(total) { 0 }
        val rift = IntArray(total) { 0 }
        for (y in 0 until r.height) {
            for (x in 0 until r.width) {
                val isBorder = (x == 0 || y == 0 || x == r.width - 1 || y == r.height - 1)
                if (isBorder) {
                    real[y * r.width + x] = 1
                    rift[y * r.width + x] = 1
                }
            }
        }
        markClear(real, rift, r.width, r.height, spawnX, spawnY)
        for (d in r.doors) markClear(real, rift, r.width, r.height, d.x, d.y)
        for (n in r.npcs) markClear(real, rift, r.width, r.height, n.x, n.y)
        for (c in r.chests) markClear(real, rift, r.width, r.height, c.x, c.y)
        collisionReal = real
        collisionRift = rift
    }

    private fun markClear(real: IntArray, rift: IntArray, w: Int, h: Int, cx: Int, cy: Int) {
        for (dy in -1..1) for (dx in -1..1) {
            val nx = (cx + dx).coerceIn(1, (w - 2).coerceAtLeast(1))
            val ny = (cy + dy).coerceIn(1, (h - 2).coerceAtLeast(1))
            real[ny * w + nx] = 0
            rift[ny * w + nx] = 0
        }
    }

    private fun clearPendingTargets() {
        pendingNpc = null
        pendingChest = null
        pendingDoor = null
    }

    private fun fixedUpdate(dt: Float) {
        animTimeSec += dt
        if (riftTransitionProgress < 1f) {
            riftTransitionProgress = (riftTransitionProgress + (dt * 1000f / RIFT_TRANSITION_MS)).coerceAtMost(1f)
        }
        if (roomFadeAlpha > 0f) {
            roomFadeAlpha = (roomFadeAlpha - (dt / 0.28f)).coerceAtLeast(0f)
        }
        val r = room ?: return
        prevPlayerPxX = playerPxX
        prevPlayerPxY = playerPxY

        val baseSpeed = (if (swordFlightActive) 400f else 200f) * worldSpeedMultiplier
        val activeColl = if (riftActive) collisionRift else collisionReal

        if (joystickPointerId != -1 && (abs(joyDirX) > 0.08f || abs(joyDirY) > 0.08f)) {
            currentPath.clear()
            clearPendingTargets()
            val nextX = (playerPxX + joyDirX * baseSpeed * dt).coerceIn(TILE_SIZE, (r.width - 1) * TILE_SIZE)
            val nextY = (playerPxY + joyDirY * baseSpeed * dt).coerceIn(TILE_SIZE, (r.height - 1) * TILE_SIZE)
            if (isPixelWalkable(r, activeColl, nextX, playerPxY)) playerPxX = nextX
            if (isPixelWalkable(r, activeColl, playerPxX, nextY)) playerPxY = nextY
        } else if (currentPath.isNotEmpty()) {
            val wp = currentPath.first()
            val tx = wp.x * TILE_SIZE + TILE_SIZE * 0.5f
            val ty = wp.y * TILE_SIZE + TILE_SIZE * 0.5f
            val dx = tx - playerPxX
            val dy = ty - playerPxY
            val dist = hypot(dx, dy)
            val step = baseSpeed * dt
            if (dist <= step) {
                playerPxX = tx
                playerPxY = ty
                currentPath.removeFirst()
                if (currentPath.isEmpty()) triggerPendingInteraction()
            } else {
                playerPxX += (dx / dist) * step
                playerPxY += (dy / dist) * step
            }
        }

        val moveDx = playerPxX - prevPlayerPxX
        val moveDy = playerPxY - prevPlayerPxY
        playerIsMoving = abs(moveDx) > 0.2f || abs(moveDy) > 0.2f
        if (abs(moveDx) > 0.3f) {
            playerFacingLeft = moveDx < 0f
        }
        if (playerIsMoving) {
            val prevX = trailX[trailHead]
            val prevY = trailY[trailHead]
            if (hypot(playerPxX - prevX, playerPxY - prevY) >= 8f) {
                trailHead = (trailHead + 1) % trailX.size
                trailX[trailHead] = playerPxX
                trailY[trailHead] = playerPxY
                trailLeft[trailHead] = playerFacingLeft
            }
        }

        val curTileX = (playerPxX / TILE_SIZE).toInt()
        val curTileY = (playerPxY / TILE_SIZE).toInt()
        if (curTileX != lastTileX || curTileY != lastTileY) {
            lastTileX = curTileX
            lastTileY = curTileY
            listener?.onPlayerTileMoved(curTileX, curTileY)
        }
    }

    private fun triggerPendingInteraction() {
        pendingNpc?.let { listener?.onInteractNpc(it); clearPendingTargets(); return }
        pendingChest?.let { listener?.onOpenChest(it); clearPendingTargets(); return }
        pendingDoor?.let { listener?.onEnterDoor(it); clearPendingTargets(); return }
    }

    private fun isPixelWalkable(r: RoomDefinition, grid: IntArray, px: Float, py: Float): Boolean {
        val tx = (px / TILE_SIZE).toInt().coerceIn(0, r.width - 1)
        val ty = (py / TILE_SIZE).toInt().coerceIn(0, r.height - 1)
        val cell = grid[ty * r.width + tx]
        return cell == 0 || (swordFlightActive && cell == 2)
    }

    private fun computeViewportScale(viewW: Float, viewH: Float, r: RoomDefinition): Float {
        val baseScale = viewH / BASE_VIEWPORT_HEIGHT
        val mapPxW = r.width * TILE_SIZE
        val fillWidthScale = viewW / mapPxW.coerceAtLeast(1f)
        // Smoothly zoom up on smaller rooms so ultra-wide screens don't show harsh black pillarbox bars
        return max(baseScale, fillWidthScale).coerceAtMost(baseScale * 1.9f)
    }

    private fun renderFrame(alpha: Float) {
        if (!surfaceReady) return
        val r = room ?: return
        val canvas: Canvas = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) holder.lockHardwareCanvas() else holder.lockCanvas()
        } catch (_: Exception) {
            return
        } ?: return

        try {
            val viewW = canvas.width.toFloat().coerceAtLeast(1f)
            val viewH = canvas.height.toFloat().coerceAtLeast(1f)
            val scale = computeViewportScale(viewW, viewH, r)
            val logicalW = viewW / scale
            val logicalH = viewH / scale

            val interpX = prevPlayerPxX + (playerPxX - prevPlayerPxX) * alpha
            val interpY = prevPlayerPxY + (playerPxY - prevPlayerPxY) * alpha

            val mapPxW = r.width * TILE_SIZE
            val mapPxH = r.height * TILE_SIZE
            val camX = if (mapPxW <= logicalW) -(logicalW - mapPxW) / 2f
            else (interpX - logicalW / 2f).coerceIn(0f, mapPxW - logicalW)
            val camY = if (mapPxH <= logicalH) -(logicalH - mapPxH) / 2f
            else (interpY - logicalH / 2f).coerceIn(0f, mapPxH - logicalH)

            canvas.save()
            canvas.scale(scale, scale)

            drawWorldLayer(canvas, r, camX, camY, logicalW, logicalH, isRiftLayer = riftActive, interpX, interpY)

            if (riftTransitionProgress < 1f) {
                val playerScreenX = interpX - camX
                val playerScreenY = interpY - camY
                val maxR = hypot(logicalW.toDouble(), logicalH.toDouble()).toFloat()
                val curR = maxR * riftTransitionProgress

                canvas.save()
                rippleClipPath.reset()
                rippleClipPath.addCircle(playerScreenX, playerScreenY, curR, Path.Direction.CW)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    canvas.clipOutPath(rippleClipPath)
                    drawWorldLayer(canvas, r, camX, camY, logicalW, logicalH, isRiftLayer = !riftActive, interpX, interpY)
                }
                canvas.restore()

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && runtimeShaderPaint?.shader is RuntimeShader) {
                    val sh = runtimeShaderPaint.shader as RuntimeShader
                    sh.setFloatUniform("uCenter", playerScreenX * scale, playerScreenY * scale)
                    sh.setFloatUniform("uRadius", curR * scale)
                    sh.setFloatUniform("uTime", animTimeSec)
                    canvas.save()
                    canvas.scale(1f / scale, 1f / scale)
                    canvas.drawRect(0f, 0f, viewW, viewH, runtimeShaderPaint)
                    canvas.restore()
                } else {
                    ringPaint.color = Color.argb(((1f - riftTransitionProgress) * 230).toInt(), 90, 235, 240)
                    canvas.drawCircle(playerScreenX, playerScreenY, curR, ringPaint)
                }
            }

            if (joystickPointerId != -1) {
                val ox = joystickOriginX / scale
                val oy = joystickOriginY / scale
                val cx = joystickCurX / scale
                val cy = joystickCurY / scale
                canvas.drawCircle(ox, oy, 64f, joyBasePaint)
                canvas.drawCircle(cx, cy, 26f, joyKnobPaint)
            }

            if (roomFadeAlpha > 0.01f) {
                bgPaint.color = Color.argb((roomFadeAlpha * 235f).toInt().coerceIn(0, 255), 14, 10, 8)
                canvas.drawRect(0f, 0f, logicalW, logicalH, bgPaint)
            }

            canvas.restore()
        } finally {
            try {
                holder.unlockCanvasAndPost(canvas)
            } catch (_: Exception) {
            }
        }
    }

    private fun drawWorldLayer(
        canvas: Canvas,
        r: RoomDefinition,
        camX: Float,
        camY: Float,
        logicalW: Float,
        logicalH: Float,
        isRiftLayer: Boolean,
        playerX: Float,
        playerY: Float
    ) {
        bgPaint.color = if (isRiftLayer) Color.rgb(12, 10, 32) else Color.rgb(20, 18, 16)
        canvas.drawRect(0f, 0f, logicalW, logicalH, bgPaint)

        val mapPxW = r.width * TILE_SIZE
        val mapPxH = r.height * TILE_SIZE
        val bakedBmp = currentBakedMapBitmap
        if (bakedBmp != null && !bakedBmp.isRecycled) {
            // Aspect-preserving center-crop so beds, desks, paving stones & trees NEVER squish or stretch!
            val bmpW = bakedBmp.width.toFloat()
            val bmpH = bakedBmp.height.toFloat()
            val dstAspect = mapPxW / mapPxH.coerceAtLeast(1f)
            val srcAspect = bmpW / bmpH.coerceAtLeast(1f)
            if (srcAspect > dstAspect) {
                val cropW = (bmpH * dstAspect).toInt().coerceIn(1, bakedBmp.width)
                val xOff = (bakedBmp.width - cropW) / 2
                tmpSrcRect.set(xOff, 0, xOff + cropW, bakedBmp.height)
            } else {
                val cropH = (bmpW / dstAspect).toInt().coerceIn(1, bakedBmp.height)
                val yOff = (bakedBmp.height - cropH) / 2
                tmpSrcRect.set(0, yOff, bakedBmp.width, yOff + cropH)
            }
            tmpRect.set(-camX, -camY, mapPxW - camX, mapPxH - camY)
            canvas.drawBitmap(bakedBmp, tmpSrcRect, tmpRect, spritePaint)
            // Keep daytime maps bright & crystal-clean; only apply subtle atmosphere in Rift / Fengdu / Celestial
            val tintAlphaColor = when {
                isRiftLayer -> Color.argb(102, 18, 12, 66)
                r.sceneId == "S11" -> Color.argb(44, 24, 14, 54)
                r.sceneId in setOf("S12", "S13", "S14", "S15") -> Color.argb(16, 250, 212, 125)
                else -> Color.TRANSPARENT
            }
            if (tintAlphaColor != Color.TRANSPARENT) {
                bgPaint.color = tintAlphaColor
                canvas.drawRect(tmpRect, bgPaint)
            }
        }

        if (isRiftLayer) {
            val minTx = max(0, floor(camX / TILE_SIZE).toInt() - 1)
            val maxTx = min(r.width - 1, ceil((camX + logicalW) / TILE_SIZE).toInt() + 1)
            val minTy = max(0, floor(camY / TILE_SIZE).toInt() - 1)
            val maxTy = min(r.height - 1, ceil((camY + logicalH) / TILE_SIZE).toInt() + 1)
            gridPaint.color = Color.argb(55, 68, 238, 230)
            tileAccentPaint.color = Color.argb(115, 165, 248, 255)
            for (ty in minTy..maxTy) {
                for (tx in minTx..maxTx) {
                    if ((tx * 3 + ty * 5) % 9 == 0) {
                        val sx = tx * TILE_SIZE - camX + TILE_SIZE * 0.5f
                        val sy = ty * TILE_SIZE - camY + TILE_SIZE * 0.5f + 5f * sin(animTimeSec * 2.4f + tx)
                        canvas.drawCircle(sx, sy, 3.2f, tileAccentPaint)
                    }
                }
            }
            for (gx in minTx..maxTx step 2) {
                val lx = gx * TILE_SIZE - camX
                canvas.drawLine(lx, max(0f, -camY), lx, min(logicalH, mapPxH - camY), gridPaint)
            }
            for (gy in minTy..maxTy step 2) {
                val ly = gy * TILE_SIZE - camY
                canvas.drawLine(max(0f, -camX), ly, min(logicalW, mapPxW - camX), ly, gridPaint)
            }
        }

        // Doors / Refined Golden-Jade Star-Gate Floor Runes
        for (i in r.doors.indices) {
            val door = r.doors[i]
            if (door.requireRift && !isRiftLayer) continue
            val sx = door.x * TILE_SIZE + TILE_SIZE * 0.5f - camX
            val sy = door.y * TILE_SIZE + TILE_SIZE * 0.5f - camY
            val pulse = 2.2f * sin(animTimeSec * 3.4f)
            // Soft elliptical ground sigil
            actorPaint.color = if (door.requireRift) Color.argb(62, 175, 110, 255) else Color.argb(58, 246, 210, 110)
            tmpRect.set(sx - 24f - pulse, sy - 12f - pulse * 0.5f, sx + 24f + pulse, sy + 16f + pulse * 0.5f)
            canvas.drawOval(tmpRect, actorPaint)
            // Rotating delicate dashed outer rune ring
            canvas.save()
            canvas.translate(sx, sy + 2f)
            canvas.scale(1f, 0.56f)
            canvas.rotate(animTimeSec * 32f)
            portalDashPaint.color = if (door.requireRift) Color.argb(200, 214, 156, 255) else Color.argb(210, 246, 214, 128)
            canvas.drawCircle(0f, 0f, 22f, portalDashPaint)
            canvas.restore()
            // Subtle floating golden starlight diamond
            val floatY = sy - 8f + 3f * sin(animTimeSec * 4.2f + i)
            actorPaint.color = if (door.requireRift) Color.argb(225, 224, 185, 255) else Color.argb(235, 255, 236, 170)
            canvas.save()
            canvas.translate(sx, floatY)
            canvas.rotate(45f)
            canvas.drawRect(-4.5f, -4.5f, 4.5f, 4.5f, actorPaint)
            canvas.restore()
            drawTag(canvas, sx, sy - 24f, doorLabels[door.id] ?: door.targetRoomId)
        }

        // Detailed Layered Treasure Chests
        for (i in r.chests.indices) {
            val ch = r.chests[i]
            if (ch.chestId in openedChests) continue
            if (ch.tier == "RIFT" && !isRiftLayer) continue
            val sx = ch.x * TILE_SIZE + TILE_SIZE * 0.5f - camX
            val sy = ch.y * TILE_SIZE + TILE_SIZE * 0.5f - camY
            val nearPlayer = hypot((ch.x * TILE_SIZE - playerX).toDouble(), (ch.y * TILE_SIZE - playerY).toDouble()) <= TILE_SIZE * 3.2
            drawChest(canvas, ch, sx, sy, showLabel = nearPlayer || ch.tier != "NORMAL")
        }

        // Zero-allocation Y-sorted draw: NPCs above player -> Followers -> Player -> NPCs below player
        val psx = playerX - camX
        val psy = playerY - camY
        for (i in r.npcs.indices) {
            val npc = r.npcs[i]
            val sy = npc.y * TILE_SIZE + TILE_SIZE * 0.5f - camY
            if (sy <= psy) drawNpc(canvas, npc, npc.x * TILE_SIZE + TILE_SIZE * 0.5f - camX, sy, i)
        }
        drawFollowersAndPlayer(canvas, psx, psy, camX, camY)
        for (i in r.npcs.indices) {
            val npc = r.npcs[i]
            val sy = npc.y * TILE_SIZE + TILE_SIZE * 0.5f - camY
            if (sy > psy) drawNpc(canvas, npc, npc.x * TILE_SIZE + TILE_SIZE * 0.5f - camX, sy, i)
        }
        drawQuestTrackerArrow(canvas, psx, psy, playerX, playerY)

        // Subtle zero-allocation ambient drifting light motes / sunlit dust particles
        for (m in 0 until 16) {
            val phase = (animTimeSec * (0.045f + (m % 4) * 0.012f) + m * 0.173f) % 1f
            val mx = ((m * 97.3f + phase * 180f + 24f * sin(animTimeSec * 1.4f + m)) % logicalW + logicalW) % logicalW
            val my = ((1f - phase) * logicalH + 14f * cos(animTimeSec * 1.1f + m * 0.7f)) % logicalH
            val alpha = (sin(phase * PI).toFloat() * (if (isRiftLayer) 145f else 95f)).toInt().coerceIn(0, 180)
            ambientMotePaint.color = if (isRiftLayer) {
                Color.argb(alpha, 130, 245, 255)
            } else {
                Color.argb(alpha, 255, 232, 168)
            }
            canvas.drawCircle(mx, my, if (m % 3 == 0) 2.8f else 1.9f, ambientMotePaint)
        }
    }

    private fun drawFollowersAndPlayer(canvas: Canvas, psx: Float, psy: Float, camX: Float, camY: Float) {
        // Draw active party followers trailing smoothly along the player's recent breadcrumbs
        val offsets = intArrayOf(6, 12)
        for (fIdx in partyHeroIds.indices) {
            if (fIdx >= offsets.size) break
            val slot = (trailHead - offsets[fIdx] + trailX.size) % trailX.size
            val fx = trailX[slot] - camX
            val fy = trailY[slot] - camY
            val fLeft = trailLeft[slot]
            if (fy <= psy) {
                drawFollowerSprite(canvas, partyHeroIds[fIdx], fx, fy, fLeft)
            }
        }
        drawPlayer(canvas, psx, psy)
        for (fIdx in partyHeroIds.indices) {
            if (fIdx >= offsets.size) break
            val slot = (trailHead - offsets[fIdx] + trailX.size) % trailX.size
            val fx = trailX[slot] - camX
            val fy = trailY[slot] - camY
            val fLeft = trailLeft[slot]
            if (fy > psy) {
                drawFollowerSprite(canvas, partyHeroIds[fIdx], fx, fy, fLeft)
            }
        }
    }

    private fun drawFollowerSprite(canvas: Canvas, heroId: String, fsx: Float, fsy: Float, facingLeft: Boolean) {
        tmpRect.set(fsx - 20f, fsy + 14f, fsx + 20f, fsy + 26f)
        canvas.drawOval(tmpRect, shadowPaint)
        val hover = if (playerIsMoving) -abs(sin(animTimeSec * 12f + 1.2f)) * 4f else 1.5f * sin(animTimeSec * 3.5f + 1.2f)
        val frames = resolveHeroWalkFrames(heroId)
        val fIdx = if (playerIsMoving) ((animTimeSec * 8f).toInt() % frames.size) else 0
        val bmp = loadCachedBitmap(frames[fIdx]) ?: loadCachedBitmap(frames[0]) ?: return
        val targetH = 74f
        val aspect = bmp.width.toFloat() / bmp.height.coerceAtLeast(1)
        val targetW = (targetH * aspect).coerceIn(44f, 72f)
        tmpSrcRect.set(0, 0, bmp.width, bmp.height)
        tmpRect.set(fsx - targetW * 0.5f, fsy + 20f - targetH + hover, fsx + targetW * 0.5f, fsy + 20f + hover)
        if (facingLeft) {
            canvas.save()
            canvas.scale(-1f, 1f, fsx, fsy)
            canvas.drawBitmap(bmp, tmpSrcRect, tmpRect, spritePaint)
            canvas.restore()
        } else {
            canvas.drawBitmap(bmp, tmpSrcRect, tmpRect, spritePaint)
        }
    }

    private fun drawQuestTrackerArrow(canvas: Canvas, psx: Float, psy: Float, worldPxX: Float, worldPxY: Float) {
        val tx = questTargetTileX ?: return
        val ty = questTargetTileY ?: return
        val targetWorldX = tx * TILE_SIZE + TILE_SIZE * 0.5f
        val targetWorldY = ty * TILE_SIZE + TILE_SIZE * 0.5f
        val dx = targetWorldX - worldPxX
        val dy = targetWorldY - worldPxY
        val dist = hypot(dx, dy)
        if (dist < TILE_SIZE * 0.7f) return

        val angleRad = atan2(dy, dx)
        val orbitR = 54f + 5f * sin(animTimeSec * 6f)
        val ax = psx + cos(angleRad) * orbitR
        val ay = (psy - 12f) + sin(angleRad) * orbitR
        val deg = (angleRad * 180f / PI.toFloat()) + 90f

        val arrowFrame = if (((animTimeSec * 4f).toInt() % 2) == 0) 0 else 1
        val bmp = loadCachedBitmap(trackerArrowPaths[arrowFrame]) ?: loadCachedBitmap(trackerArrowPaths[0]) ?: return
        canvas.save()
        canvas.translate(ax, ay)
        canvas.rotate(deg)
        tmpSrcRect.set(0, 0, bmp.width, bmp.height)
        tmpRect.set(-22f, -22f, 22f, 22f)
        canvas.drawBitmap(bmp, tmpSrcRect, tmpRect, spritePaint)
        canvas.restore()
    }

    private fun drawChest(canvas: Canvas, ch: ChestDefinition, sx: Float, sy: Float, showLabel: Boolean = true) {
        val bob = if (ch.tier == "RIFT") 2.5f * sin(animTimeSec * 4.5f) else 0f
        // Ground shadow
        tmpRect.set(sx - 20f, sy + 9f, sx + 20f, sy + 20f)
        canvas.drawOval(tmpRect, shadowPaint)

        // Warm glint aura
        val auraAlpha = (42 + 22 * sin(animTimeSec * 3.8f)).toInt().coerceIn(20, 80)
        actorPaint.color = when (ch.tier) {
            "RIFT" -> Color.argb(auraAlpha + 15, 185, 110, 255)
            "RARE" -> Color.argb(auraAlpha + 15, 255, 212, 86)
            else -> Color.argb(auraAlpha, 245, 200, 108)
        }
        canvas.drawCircle(sx, sy + bob, 22f, actorPaint)

        // Chest body
        val bodyColor = when (ch.tier) {
            "RIFT" -> Color.rgb(86, 40, 152)
            "RARE" -> Color.rgb(168, 108, 22)
            else -> Color.rgb(122, 74, 36)
        }
        val lidColor = when (ch.tier) {
            "RIFT" -> Color.rgb(142, 80, 224)
            "RARE" -> Color.rgb(238, 182, 52)
            else -> Color.rgb(168, 108, 52)
        }
        val trimColor = when (ch.tier) {
            "RIFT" -> Color.rgb(120, 242, 238)
            "RARE" -> Color.rgb(255, 238, 156)
            else -> Color.rgb(232, 192, 110)
        }
        tmpRect.set(sx - 18f, sy - 10f + bob, sx + 18f, sy + 12f + bob)
        actorPaint.color = bodyColor
        canvas.drawRoundRect(tmpRect, 5f, 5f, actorPaint)

        // Chest curved top lid
        tmpRect2.set(sx - 19f, sy - 15f + bob, sx + 19f, sy - 1f + bob)
        actorPaint.color = lidColor
        canvas.drawRoundRect(tmpRect2, 6f, 6f, actorPaint)

        // Metallic trim border & clasp
        chestTrimPaint.color = trimColor
        canvas.drawRoundRect(tmpRect, 5f, 5f, chestTrimPaint)
        actorPaint.color = trimColor
        tmpRect2.set(sx - 3.5f, sy - 4f + bob, sx + 3.5f, sy + 4f + bob)
        canvas.drawRoundRect(tmpRect2, 2f, 2f, actorPaint)

        if (showLabel) {
            drawTag(
                canvas,
                sx,
                sy - 21f + bob,
                when (ch.tier) {
                    "RIFT" -> "星隙宝箱"
                    "RARE" -> "秘藏宝箱"
                    else -> "宝箱"
                }
            )
        }
    }

    private fun drawNpc(canvas: Canvas, npc: NpcPlacement, sx: Float, sy: Float, index: Int) {
        val bob = 2.2f * sin(animTimeSec * 3.2f + index * 1.1f)
        // Ground elliptical shadow
        tmpRect.set(sx - 24f, sy + 14f, sx + 24f, sy + 28f)
        canvas.drawOval(tmpRect, shadowPaint)

        val assetPath = resolveNpcSpriteAssetPath(npc.spriteId)
        val bmp = loadCachedBitmap(assetPath)
        if (bmp != null) {
            val isPortraitCard = assetPath.startsWith("art_generated/")
            if (isPortraitCard) {
                // Draw framed glowing circular spirit medal for art_generated portraits
                val r = 26f
                val cy = sy - 8f + bob
                canvas.save()
                portraitClipPath.reset()
                portraitClipPath.addCircle(sx, cy, r, Path.Direction.CW)
                canvas.clipPath(portraitClipPath)
                tmpSrcRect.set(0, 0, bmp.width, bmp.height)
                tmpRect.set(sx - r, cy - r, sx + r, cy + r)
                canvas.drawBitmap(bmp, tmpSrcRect, tmpRect, spritePaint)
                canvas.restore()
                portalRingPaint.color = Color.rgb(255, 212, 92)
                canvas.drawCircle(sx, cy, r, portalRingPaint)
                drawTag(canvas, sx, cy - r - 10f, npc.name)
            } else {
                // Draw real transparent sprite scaled proportionally anchored at feet
                val targetH = 74f
                val aspect = bmp.width.toFloat() / bmp.height.coerceAtLeast(1)
                val targetW = (targetH * aspect).coerceIn(44f, 84f)
                tmpSrcRect.set(0, 0, bmp.width, bmp.height)
                tmpRect.set(
                    sx - targetW * 0.5f,
                    sy + 22f - targetH + bob,
                    sx + targetW * 0.5f,
                    sy + 22f + bob
                )
                canvas.drawBitmap(bmp, tmpSrcRect, tmpRect, spritePaint)
                drawTag(canvas, sx, sy + 22f - targetH - 8f + bob, npc.name)
            }
        } else {
            // Graceful vector fallback if bitmap decoding ever fails
            actorPaint.color = Color.rgb(245, 180, 72)
            canvas.drawCircle(sx, sy + bob, 22f, actorPaint)
            actorPaint.color = Color.WHITE
            canvas.drawCircle(sx - 6f, sy - 4f + bob, 3.5f, actorPaint)
            canvas.drawCircle(sx + 6f, sy - 4f + bob, 3.5f, actorPaint)
            drawTag(canvas, sx, sy - 30f + bob, npc.name)
        }
    }

    private fun drawPlayer(canvas: Canvas, psx: Float, psy: Float) {
        // Soft ground drop shadow
        tmpRect.set(psx - 24f, psy + 15f, psx + 24f, psy + 28f)
        canvas.drawOval(tmpRect, shadowPaint)

        if (swordFlightActive) {
            // Glowing cyan flying-sword energy halo beneath feet
            actorPaint.color = Color.argb(135, 56, 238, 228)
            tmpRect.set(psx - 36f, psy + 10f, psx + 36f, psy + 25f)
            canvas.drawOval(tmpRect, actorPaint)
            portalRingPaint.color = Color.rgb(160, 255, 250)
            canvas.drawOval(tmpRect, portalRingPaint)
        }

        val hover = when {
            swordFlightActive -> -10f + 3.5f * sin(animTimeSec * 8f)
            playerIsMoving -> -abs(sin(animTimeSec * 12f)) * 5f
            else -> 1.5f * sin(animTimeSec * 3.5f)
        }

        val frameIdx = if (playerIsMoving) ((animTimeSec * 8f).toInt() % playerSpritePaths.size) else 0
        val bmp = loadCachedBitmap(playerSpritePaths[frameIdx]) ?: loadCachedBitmap(playerSpritePaths[0])

        if (bmp != null) {
            val targetH = 80f
            val aspect = bmp.width.toFloat() / bmp.height.coerceAtLeast(1)
            val targetW = (targetH * aspect).coerceIn(48f, 76f)
            tmpSrcRect.set(0, 0, bmp.width, bmp.height)
            tmpRect.set(
                psx - targetW * 0.5f,
                psy + 22f - targetH + hover,
                psx + targetW * 0.5f,
                psy + 22f + hover
            )
            if (playerFacingLeft) {
                canvas.save()
                canvas.scale(-1f, 1f, psx, psy)
                canvas.drawBitmap(bmp, tmpSrcRect, tmpRect, spritePaint)
                canvas.restore()
            } else {
                canvas.drawBitmap(bmp, tmpSrcRect, tmpRect, spritePaint)
            }
            drawTag(canvas, psx, psy + 22f - targetH - 8f + hover, playerName)
        } else {
            actorPaint.color = Color.rgb(66, 165, 245)
            canvas.drawCircle(psx, psy + hover, 23f, actorPaint)
            actorPaint.color = Color.rgb(255, 226, 130)
            canvas.drawCircle(psx, psy + hover - 14f, 8f, actorPaint)
            drawTag(canvas, psx, psy + hover - 34f, playerName)
        }
    }

    private fun drawTag(canvas: Canvas, cx: Float, baselineY: Float, text: String) {
        val w = labelPaint.measureText(text) + 16f
        tmpRect.set(cx - w / 2f, baselineY - 16f, cx + w / 2f, baselineY + 5f)
        canvas.drawRoundRect(tmpRect, 10f, 10f, labelBgPaint)
        canvas.drawRoundRect(tmpRect, 10f, 10f, labelBorderPaint)
        canvas.drawText(text, cx, baselineY, labelPaint)
    }

    private fun sceneBaseColor(sceneId: String): Int = when (sceneId) {
        "S00", "S01" -> Color.rgb(34, 42, 56)
        "S02", "S05", "S06" -> Color.rgb(18, 26, 44)
        "S03", "S04" -> Color.rgb(44, 32, 34)
        "S07", "S10" -> Color.rgb(26, 40, 58)
        "S11" -> Color.rgb(24, 22, 38)
        "S12", "S13", "S14", "S15" -> Color.rgb(36, 30, 52)
        else -> Color.rgb(28, 36, 48)
    }

    private fun sceneTileColorA(sceneId: String): Int = when (sceneId) {
        "S00" -> Color.rgb(68, 84, 74)
        "S01" -> Color.rgb(58, 64, 78)
        "S02", "S05", "S06" -> Color.rgb(34, 46, 72)
        "S03" -> Color.rgb(82, 56, 52)
        "S07", "S10" -> Color.rgb(72, 92, 118)
        "S11" -> Color.rgb(42, 38, 66)
        else -> Color.rgb(56, 62, 82)
    }

    private fun sceneTileColorB(sceneId: String): Int = when (sceneId) {
        "S00" -> Color.rgb(62, 78, 68)
        "S01" -> Color.rgb(52, 58, 72)
        "S02", "S05", "S06" -> Color.rgb(28, 40, 64)
        "S03" -> Color.rgb(74, 50, 46)
        "S07", "S10" -> Color.rgb(66, 86, 112)
        "S11" -> Color.rgb(36, 32, 58)
        else -> Color.rgb(50, 56, 76)
    }

    private fun sceneWallColor(sceneId: String): Int = when (sceneId) {
        "S00" -> Color.rgb(42, 48, 58)
        "S03" -> Color.rgb(54, 34, 30)
        "S11" -> Color.rgb(22, 18, 36)
        else -> Color.rgb(30, 36, 52)
    }

    private fun sceneWallCapColor(sceneId: String): Int = when (sceneId) {
        "S00" -> Color.rgb(68, 78, 92)
        "S03" -> Color.rgb(98, 60, 48)
        "S11" -> Color.rgb(52, 42, 84)
        else -> Color.rgb(54, 66, 94)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val r = room ?: return true
        val viewH = height.toFloat().coerceAtLeast(1f)
        val viewW = width.toFloat().coerceAtLeast(1f)
        val scale = computeViewportScale(viewW, viewH, r)
        val logicalW = viewW / scale
        val logicalH = viewH / scale

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                val x = event.x
                val y = event.y
                if (x < viewW * 0.35f && y > viewH * 0.35f) {
                    joystickPointerId = event.getPointerId(0)
                    joystickOriginX = x
                    joystickOriginY = y
                    joystickCurX = x
                    joystickCurY = y
                    joyDirX = 0f
                    joyDirY = 0f
                } else {
                    handleWorldTap(r, x / scale, y / scale, logicalW, logicalH)
                }
            }
            MotionEvent.ACTION_MOVE -> {
                if (joystickPointerId != -1) {
                    val idx = event.findPointerIndex(joystickPointerId)
                    if (idx >= 0) {
                        val dx = event.getX(idx) - joystickOriginX
                        val dy = event.getY(idx) - joystickOriginY
                        val maxDist = 72f * scale
                        val d = hypot(dx, dy).coerceAtLeast(1f)
                        val clamped = min(d, maxDist)
                        joystickCurX = joystickOriginX + (dx / d) * clamped
                        joystickCurY = joystickOriginY + (dy / d) * clamped
                        joyDirX = dx / d * (clamped / maxDist)
                        joyDirY = dy / d * (clamped / maxDist)
                    }
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                if (joystickPointerId != -1) {
                    val moved = hypot(joystickCurX - joystickOriginX, joystickCurY - joystickOriginY)
                    if (moved < 18f * scale) {
                        handleWorldTap(r, joystickOriginX / scale, joystickOriginY / scale, logicalW, logicalH)
                    }
                    joystickPointerId = -1
                    joyDirX = 0f
                    joyDirY = 0f
                }
            }
        }
        return true
    }

    private fun handleWorldTap(r: RoomDefinition, lx: Float, ly: Float, logicalW: Float, logicalH: Float) {
        val mapPxW = r.width * TILE_SIZE
        val mapPxH = r.height * TILE_SIZE
        val camX = if (mapPxW <= logicalW) -(logicalW - mapPxW) / 2f
        else (playerPxX - logicalW / 2f).coerceIn(0f, mapPxW - logicalW)
        val camY = if (mapPxH <= logicalH) -(logicalH - mapPxH) / 2f
        else (playerPxY - logicalH / 2f).coerceIn(0f, mapPxH - logicalH)

        val worldX = lx + camX
        val worldY = ly + camY
        val targetTx = (worldX / TILE_SIZE).toInt().coerceIn(0, r.width - 1)
        val targetTy = (worldY / TILE_SIZE).toInt().coerceIn(0, r.height - 1)

        clearPendingTargets()
        r.npcs.firstOrNull { abs(it.x - targetTx) <= 1 && abs(it.y - targetTy) <= 1 }?.let { pendingNpc = it }
        if (pendingNpc == null) {
            r.chests.firstOrNull {
                it.chestId !in openedChests && (it.tier != "RIFT" || riftActive) &&
                    abs(it.x - targetTx) <= 1 && abs(it.y - targetTy) <= 1
            }?.let { pendingChest = it }
        }
        if (pendingNpc == null && pendingChest == null) {
            r.doors.firstOrNull {
                (!it.requireRift || riftActive) && abs(it.x - targetTx) <= 1 && abs(it.y - targetTy) <= 1
            }?.let { pendingDoor = it }
        }

        val start = GridPoint((playerPxX / TILE_SIZE).toInt(), (playerPxY / TILE_SIZE).toInt())
        val goal = GridPoint(targetTx, targetTy)
        if (start == goal) {
            triggerPendingInteraction()
            return
        }
        val activeColl = if (riftActive) collisionRift else collisionReal
        val path = AStarPathfinder.findPath(r.width, r.height, activeColl, start, goal, swordFlightActive)
        currentPath.clear()
        currentPath.addAll(path)
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        surfaceReady = true
        loop.start()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) = Unit

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        surfaceReady = false
        loop.stop()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        surfaceReady = false
        loop.stop()
        currentBakedMapBitmap?.let { if (!it.isRecycled) it.recycle() }
        currentBakedMapBitmap = null
        currentBakedMapPath = null
        spriteBitmapCache.values.forEach { bmp ->
            if (bmp != null && !bmp.isRecycled) bmp.recycle()
        }
        spriteBitmapCache.clear()
    }
}
