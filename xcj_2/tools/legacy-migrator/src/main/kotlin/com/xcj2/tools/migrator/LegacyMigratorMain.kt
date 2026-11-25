package com.xcj2.tools.migrator

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.awt.Graphics2D
import java.awt.geom.AffineTransform
import java.awt.image.BufferedImage
import java.io.DataInputStream
import java.io.File
import javax.imageio.ImageIO
import kotlin.math.max
import kotlin.math.min

/**
 * Pure JVM CLI tool migrating Part 1 assets_hd binary assets (.mid / spr_* / mp3 / img_*.png)
 * into modern XCJ2 assets with 2x HD scaling, clamp() OOB protection, and safe EOF viewRect handling.
 */
object LegacyMigrator {
    private const val ASSET_SCALE = 2
    private val TRANS_TO_DG = intArrayOf(0, 5, 3, 6, 2, 4, 1, 7)

    // Tiled GID flip flags (H=0x80000000, V=0x40000000, D=0x20000000)
    private val TILED_FLIP_FLAGS = longArrayOf(
        0L,                       // 0: TRANS_NONE
        0x80000000L or 0x20000000L, // 1: ROT90 (H|D)
        0x80000000L or 0x40000000L, // 2: ROT180 (H|V)
        0x40000000L or 0x20000000L, // 3: ROT270 (V|D)
        0x80000000L,              // 4: MIRROR (H)
        0x20000000L,              // 5: MIRROR_ROT270 (D)
        0x40000000L,              // 6: MIRROR_ROT180 (V)
        0x80000000L or 0x40000000L or 0x20000000L // 7: MIRROR_ROT90 (H|V|D)
    )

    private val json = Json { prettyPrint = true }

    @Serializable
    data class SpriteAtlasFrame(
        val frameIndex: Int,
        val width: Int,
        val height: Int,
        val anchorX: Int,
        val anchorY: Int,
        val fileName: String
    )

    @Serializable
    data class SpriteAtlasMetadata(
        val legacySprId: Int,
        val actionCount: Int,
        val frameCount: Int,
        val frames: List<SpriteAtlasFrame>,
        val actions: List<List<Int>>,
        val viewRect: List<Int>
    )

    @Serializable
    data class LegacyMapExport(
        val legacyMapId: Int,
        val modId: Int,
        val width: Int,
        val height: Int,
        val tilewidth: Int = 80,
        val tileheight: Int = 80,
        val orientation: String = "orthogonal",
        val renderorder: String = "right-down",
        val type: String = "map",
        val version: String = "1.10",
        val tiledversion: String = "1.10.2",
        val collisionGrid: List<Int>,
        val tilePlacements: List<TilePlacement>
    )

    @Serializable
    data class TilePlacement(
        val layer: Int,
        val tx: Int,
        val ty: Int,
        val modIndex: Int,
        val imgId: Int,
        val srcX: Int,
        val srcY: Int,
        val srcW: Int,
        val srcH: Int,
        val tiledFlipFlags: Long
    )

    @Serializable
    data class MigrationManifest(
        val sourceDir: String,
        val migratedSprites: List<Int>,
        val migratedMaps: List<Int>,
        val migratedBgmCount: Int,
        val migratedSfxCount: Int,
        val clampedModuleCount: Int,
        val eofZeroFilledViewRectCount: Int
    )

    data class ParsedSprite(
        val modules: ShortArray,
        val frames: Array<ShortArray>,
        val actions: Array<ShortArray>,
        val viewRect: IntArray,
        val eofZeroFilled: Boolean
    )

    fun runMigration(srcDataDir: File, outDir: File): MigrationManifest {
        require(srcDataDir.exists() && srcDataDir.isDirectory) {
            "Source assets_hd/data dir does not exist: ${srcDataDir.absolutePath}"
        }
        outDir.mkdirs()

        val actImages = parseActImage(File(srcDataDir, "world/actimage.mid"))
        val modImages = parseModInfo(File(srcDataDir, "mod/modInfo.mid"))

        // Target reusable sprites: 14 XingXiu (157..170), effects (52, 54, 57..63, 82..86), classic heroes & NPCs (0..12, 64..66),
        // monsters/bosses (87..122), portraits & UI markers (139, 141, 143, 145, 146, 148..156, 171)
        val fullFrameSprites = (0..12).toSet() +
            setOf(52, 54, 57, 58, 59, 60, 61, 62, 63, 64, 65, 66, 139, 141, 143, 145, 146, 171) +
            (148..156).toSet()
        val spriteTargets = buildList {
            addAll(157..170)
            addAll(82..86)
            addAll(0..12)
            addAll(listOf(52, 54, 57, 58, 59, 60, 61, 62, 63, 64, 65, 66, 139, 141, 143, 145, 146, 171))
            addAll(87..122)
            addAll(148..156)
        }.distinct().sorted()

        val sprOutDir = File(outDir, "sprites").apply { mkdirs() }
        val migratedSprites = mutableListOf<Int>()
        var clampedModules = 0
        var eofZeroFilledCount = 0

        for (sprId in spriteTargets) {
            val sprFile = File(srcDataDir, "spr/spr_$sprId")
            if (!sprFile.exists()) continue
            val parsed = parseSpriteBinary(sprFile.readBytes())
            if (parsed.eofZeroFilled) eofZeroFilledCount++

            val imgIds = actImages.getOrNull(sprId) ?: continue
            val loadedImgs = imgIds.map { imgId ->
                val f = File(srcDataDir, "img/img_$imgId.png")
                if (f.exists()) ImageIO.read(f) else null
            }

            val maxFramesToExport = if (sprId in fullFrameSprites) parsed.frames.size else min(4, parsed.frames.size)
            val exportFrameIndices = (0 until maxFramesToExport).toList()

            val exportedFrames = mutableListOf<SpriteAtlasFrame>()
            for (fi in exportFrameIndices) {
                val frameData = parsed.frames[fi]
                if (frameData.isEmpty()) continue
                val (img, anchorX, anchorY, clamped) = compositeFrame(parsed.modules, frameData, loadedImgs)
                clampedModules += clamped
                if (img != null) {
                    val fileName = "spr_${sprId}_f${fi}.png"
                    ImageIO.write(img, "PNG", File(sprOutDir, fileName))
                    exportedFrames += SpriteAtlasFrame(
                        frameIndex = fi,
                        width = img.width,
                        height = img.height,
                        anchorX = anchorX,
                        anchorY = anchorY,
                        fileName = fileName
                    )
                }
            }

            val meta = SpriteAtlasMetadata(
                legacySprId = sprId,
                actionCount = parsed.actions.size,
                frameCount = parsed.frames.size,
                frames = exportedFrames,
                actions = parsed.actions.map { act -> act.map { it.toInt() } },
                viewRect = parsed.viewRect.toList()
            )
            File(sprOutDir, "spr_${sprId}.atlas.json").writeText(json.encodeToString(meta), Charsets.UTF_8)
            migratedSprites += sprId
        }

        // Parse scene_0..10.mid to extract SpriteBiuld (type == 5) buildings, trees, shrines & props per mapId!
        val buildingsByMap = parseSceneBuildings(srcDataDir)

        // Export ALL 37 Part 1 HD maps (.tmj + crisp baked 2x HD PNGs in assets/maps_baked/)
        val assetsRoot = outDir.parentFile ?: outDir
        val bakedMapsDir = File(assetsRoot, "maps_baked").apply { mkdirs() }
        val mapOutDir = File(outDir, "maps").apply { mkdirs() }
        val migratedMaps = mutableListOf<Int>()
        for (mapId in 0..36) {
            val mapFile = File(srcDataDir, "map/map_$mapId.mid")
            if (!mapFile.exists()) continue
            val exported = parseAndExportMap(mapId, mapFile, srcDataDir, modImages)
            File(mapOutDir, "legacy_map_${mapId}.tmj").writeText(json.encodeToString(exported), Charsets.UTF_8)
            val baked = bakeMapPng(exported, srcDataDir, buildingsByMap[mapId].orEmpty(), actImages)
            ImageIO.write(baked, "PNG", File(bakedMapsDir, "legacy_map_${mapId}.png"))
            migratedMaps += mapId
        }

        // Port Part 1 HD UI textures & logo into assets/xcj1_hd/
        val uiHdDir = File(assetsRoot, "xcj1_hd").apply { mkdirs() }
        val uiImgIds = listOf(
            5, 6, 7, 12, 15, 16, 17, 30, 33, 41, 42,
            141, 142, 143, 145,
            401, 402, 403, 404, 405, 407, 408, 410, 411,
            415, 416, 417, 418, 419, 420, 422, 424, 425, 426, 428, 431, 441,
            500, 700, 701, 702, 703, 826
        )
        for (imgId in uiImgIds) {
            val f = File(srcDataDir, "img/img_$imgId.png")
            if (f.exists()) f.copyTo(File(uiHdDir, "img_$imgId.png"), overwrite = true)
        }
        val logoDir = File(uiHdDir, "logo").apply { mkdirs() }
        for (logoName in listOf("cover_wide.png", "m_.png", "01.png", "02.png")) {
            val f = File(srcDataDir, "logo/$logoName")
            if (f.exists()) f.copyTo(File(logoDir, logoName), overwrite = true)
        }

        // Export genuine Part 1 HD artwork (Battle Arenas & Ending Key Visual) into assets/art_generated/
        // (Zero PIL placeholders — direct ImageIO RGB conversion of real Part 1 HD painted assets)
        val artGenDir = File(assetsRoot, "art_generated").apply { mkdirs() }
        fun writeOpaqueJpg(srcFile: File, dstFile: File, bgColor: java.awt.Color) {
            if (!srcFile.exists()) return
            val src = ImageIO.read(srcFile) ?: return
            val rgb = BufferedImage(src.width, src.height, BufferedImage.TYPE_INT_RGB)
            val g = rgb.createGraphics()
            g.color = bgColor
            g.fillRect(0, 0, src.width, src.height)
            g.drawImage(src, 0, 0, null)
            g.dispose()
            ImageIO.write(rgb, "JPG", dstFile)
        }
        // Urban battles use the real AI-painted urban campus night courtyard (`title_starfall_bg.jpg` if present) or `legacy_map_24`,
        // keeping urban, celestial (`spr_57`), and rift (`spr_52`) arenas visually distinct.
        val urbanSrc = File(artGenDir, "title_starfall_bg.jpg")
        if (urbanSrc.exists()) {
            urbanSrc.copyTo(File(artGenDir, "bg_battle_urban.jpg"), overwrite = true)
        } else {
            writeOpaqueJpg(File(bakedMapsDir, "legacy_map_24.png"), File(artGenDir, "bg_battle_urban.jpg"), java.awt.Color(0x16, 0x1A, 0x24))
        }
        writeOpaqueJpg(File(sprOutDir, "spr_57_f0.png"), File(artGenDir, "bg_battle_celestial.jpg"), java.awt.Color(0x14, 0x18, 0x28))
        writeOpaqueJpg(File(sprOutDir, "spr_52_f0.png"), File(artGenDir, "bg_battle_rift.jpg"), java.awt.Color(0x0D, 0x12, 0x24))
        writeOpaqueJpg(File(logoDir, "cover_wide.png"), File(artGenDir, "bg_ending_reunion.jpg"), java.awt.Color(0x12, 0x10, 0x16))

        // Copy Part 1 BGM (med/0..5.mp3) and SFX (effect/0..42.mp3) directly (Android ExoPlayer/SoundPool native MP3)
        val bgmOutDir = File(outDir, "audio/bgm").apply { mkdirs() }
        var bgmCount = 0
        File(srcDataDir, "med").listFiles()?.filter { it.extension.equals("mp3", ignoreCase = true) }?.sortedBy { it.name }?.forEach { f ->
            f.copyTo(File(bgmOutDir, "legacy_${f.name}"), overwrite = true)
            bgmCount++
        }

        val sfxOutDir = File(outDir, "audio/sfx").apply { mkdirs() }
        var sfxCount = 0
        File(srcDataDir, "effect").listFiles()?.filter { it.extension.equals("mp3", ignoreCase = true) }?.sortedBy { it.name }?.forEach { f ->
            f.copyTo(File(sfxOutDir, "sfx_${f.name}"), overwrite = true)
            sfxCount++
        }

        val manifest = MigrationManifest(
            sourceDir = srcDataDir.absolutePath,
            migratedSprites = migratedSprites,
            migratedMaps = migratedMaps,
            migratedBgmCount = bgmCount,
            migratedSfxCount = sfxCount,
            clampedModuleCount = clampedModules,
            eofZeroFilledViewRectCount = eofZeroFilledCount
        )
        File(outDir, "legacy_manifest.json").writeText(json.encodeToString(manifest), Charsets.UTF_8)
        return manifest
    }

    fun parseActImage(file: File): List<List<Int>> {
        DataInputStream(file.inputStream().buffered()).use { dis ->
            val count = dis.readShort().toInt()
            return List(count) {
                val imgCnt = dis.readShort().toInt()
                List(imgCnt) { dis.readShort().toInt() }
            }
        }
    }

    fun parseModInfo(file: File): List<List<Int>> {
        DataInputStream(file.inputStream().buffered()).use { dis ->
            val count = dis.readUnsignedByte()
            return List(count) {
                val len = dis.readUnsignedByte()
                List(len) { dis.readShort().toInt() }
            }
        }
    }

    /**
     * Exact replica of CWASpDataManager.getSpriteData with zero-padded buffer for EOF viewRect safety!
     */
    fun parseSpriteBinary(rawBytes: ByteArray): ParsedSprite {
        val buf = ByteArray(max(30000, rawBytes.size + 16))
        System.arraycopy(rawBytes, 0, buf, 0, rawBytes.size)
        val cursor = intArrayOf(0)

        fun readShort(): Short {
            val i = cursor[0]
            cursor[0] = i + 2
            return (((buf[i].toInt() and 0xFF) shl 8) or (buf[i + 1].toInt() and 0xFF)).toShort()
        }

        fun read1D(): ShortArray {
            val rows = readShort().toInt()
            val cols = readShort().toInt()
            if (rows <= 0) return ShortArray(0)
            return ShortArray(rows * cols) { readShort() }
        }

        fun read2D(): Array<ShortArray> {
            val rows = readShort().toInt()
            val cols = readShort().toInt()
            if (rows <= 0) return emptyArray()
            return Array(rows) {
                val sub = readShort().toInt()
                ShortArray(sub * cols) { readShort() }
            }
        }

        val modules = read1D()
        val frames = read2D()
        val actions = read2D()
        read1D() // beattData
        read1D() // attData

        val remainingBeforeViewRect = rawBytes.size - cursor[0]
        val eofZeroFilled = remainingBeforeViewRect < 8
        val viewRect = IntArray(4) { readShort().toInt() }

        return ParsedSprite(modules, frames, actions, viewRect, eofZeroFilled)
    }

    private data class CompositeResult(
        val image: BufferedImage?,
        val anchorX: Int,
        val anchorY: Int,
        val clampedCount: Int
    )

    private fun compositeFrame(
        modules: ShortArray,
        frameData: ShortArray,
        images: List<BufferedImage?>
    ): CompositeResult {
        var minX = Int.MAX_VALUE
        var minY = Int.MAX_VALUE
        var maxX = Int.MIN_VALUE
        var maxY = Int.MIN_VALUE

        var i = 0
        while (i + 3 < frameData.size) {
            val modIdx = frameData[i].toInt()
            val offX = frameData[i + 1].toInt() * ASSET_SCALE
            val offY = frameData[i + 2].toInt() * ASSET_SCALE
            val transIdx = frameData[i + 3].toInt() and 7
            val base = modIdx * 5
            if (base + 4 < modules.size) {
                val mw = modules[base + 3].toInt() * ASSET_SCALE
                val mh = modules[base + 4].toInt() * ASSET_SCALE
                val drawW = if (transIdx % 2 == 1) mh else mw
                val drawH = if (transIdx % 2 == 1) mw else mh
                minX = min(minX, offX)
                minY = min(minY, offY)
                maxX = max(maxX, offX + drawW)
                maxY = max(maxY, offY + drawH)
            }
            i += 4
        }
        if (minX >= maxX || minY >= maxY) return CompositeResult(null, 0, 0, 0)

        val canvasW = (maxX - minX).coerceIn(1, 2048)
        val canvasH = (maxY - minY).coerceIn(1, 2048)
        val out = BufferedImage(canvasW, canvasH, BufferedImage.TYPE_INT_ARGB)
        val g2 = out.createGraphics()
        var clamped = 0

        i = 0
        while (i + 3 < frameData.size) {
            val modIdx = frameData[i].toInt()
            val offX = frameData[i + 1].toInt() * ASSET_SCALE - minX
            val offY = frameData[i + 2].toInt() * ASSET_SCALE - minY
            val transIdx = frameData[i + 3].toInt() and 7
            val dgTrans = TRANS_TO_DG[transIdx]
            val base = modIdx * 5
            if (base + 4 < modules.size) {
                val imgSlot = modules[base].toInt()
                val srcImg = images.getOrNull(imgSlot)
                if (srcImg != null) {
                    val rawX = modules[base + 1].toInt() * ASSET_SCALE
                    val rawY = modules[base + 2].toInt() * ASSET_SCALE
                    val rawW = modules[base + 3].toInt() * ASSET_SCALE
                    val rawH = modules[base + 4].toInt() * ASSET_SCALE

                    // Strict clamp() protection (fixes spr_49 & spr_51 OOB RasterFormatException!)
                    val cx = rawX.coerceIn(0, max(0, srcImg.width - 1))
                    val cy = rawY.coerceIn(0, max(0, srcImg.height - 1))
                    val cw = min(rawW, srcImg.width - cx)
                    val ch = min(rawH, srcImg.height - cy)
                    if (cw != rawW || ch != rawH || cx != rawX || cy != rawY) clamped++
                    if (cw > 0 && ch > 0) {
                        val sub = srcImg.getSubimage(cx, cy, cw, ch)
                        drawTransformed(g2, sub, offX, offY, dgTrans)
                    }
                }
            }
            i += 4
        }
        g2.dispose()
        return CompositeResult(out, -minX, -minY, clamped)
    }

    private fun drawTransformed(g2: Graphics2D, sub: BufferedImage, x: Int, y: Int, j2meTrans: Int) {
        val w = sub.width.toDouble()
        val h = sub.height.toDouble()
        val at = AffineTransform()
        at.translate(x.toDouble(), y.toDouble())
        when (j2meTrans) {
            0 -> Unit // TRANS_NONE
            1 -> { at.translate(0.0, h); at.scale(1.0, -1.0) } // MIRROR_ROT180 (V)
            2 -> { at.translate(w, 0.0); at.scale(-1.0, 1.0) } // MIRROR (H)
            3 -> { at.translate(w, h); at.rotate(Math.PI) } // ROT180
            4 -> { at.rotate(-Math.PI / 2); at.scale(1.0, -1.0) } // MIRROR_ROT270
            5 -> { at.translate(h, 0.0); at.rotate(Math.PI / 2) } // ROT90
            6 -> { at.translate(0.0, w); at.rotate(-Math.PI / 2) } // ROT270
            7 -> { at.translate(h, w); at.rotate(Math.PI / 2); at.scale(-1.0, 1.0) } // MIRROR_ROT90
        }
        g2.drawImage(sub, at, null)
    }

    private fun parseAndExportMap(
        mapId: Int,
        mapFile: File,
        srcDataDir: File,
        modImages: List<List<Int>>
    ): LegacyMapExport {
        DataInputStream(mapFile.inputStream().buffered()).use { dis ->
            val ver = dis.readByte().toInt()
            val modId = dis.readByte().toInt()
            val modFile = File(srcDataDir, "mod/mod_$modId.mid")
            val modEntries = parseModEntries(modFile)
            val modImgSlots = modImages.getOrNull(modId).orEmpty()

            val mapW = if (ver == 1) dis.readUnsignedByte() else dis.readShort().toInt()
            val mapH = if (ver == 1) dis.readUnsignedByte() else dis.readShort().toInt()
            val tileSize = dis.readUnsignedByte() * ASSET_SCALE
            val layerCount = dis.readUnsignedByte()

            val collGrid = IntArray(mapW * mapH) { 0 }
            val placements = mutableListOf<TilePlacement>()

            for (layerIdx in 0 until layerCount) {
                val b2 = dis.readUnsignedByte()
                val layerType = dis.readUnsignedByte()
                val entryCount = dis.readUnsignedShort()
                for (k in 0 until entryCount) {
                    val tx = if (ver == 1) dis.readUnsignedByte() else dis.readShort().toInt()
                    val ty = if (ver == 1) dis.readUnsignedByte() else dis.readShort().toInt()
                    val s3 = dis.readShort().toInt()
                    val modIdx = s3 and 0x0FFF
                    val transRaw = (s3 and 0x7000) ushr 12

                    if (layerType == 1) {
                        if (tx in 0 until mapW && ty in 0 until mapH) {
                            collGrid[ty * mapW + tx] = 1
                        }
                    } else {
                        val me = modEntries.getOrNull(modIdx) ?: continue
                        // Slot 0 in modInfo.mid is debug collision slot; visible images start at slot >= 1
                        if (me.imgSlot <= 0) continue
                        val imgId = modImgSlots.getOrNull(me.imgSlot) ?: continue
                        val flag = TILED_FLIP_FLAGS[transRaw and 7]
                        placements += TilePlacement(
                            layer = b2,
                            tx = tx,
                            ty = ty,
                            modIndex = modIdx,
                            imgId = imgId,
                            srcX = me.x * ASSET_SCALE,
                            srcY = me.y * ASSET_SCALE,
                            srcW = me.w * ASSET_SCALE,
                            srcH = me.h * ASSET_SCALE,
                            tiledFlipFlags = flag
                        )
                    }
                }
            }

            return LegacyMapExport(
                legacyMapId = mapId,
                modId = modId,
                width = mapW,
                height = mapH,
                tilewidth = tileSize,
                tileheight = tileSize,
                collisionGrid = collGrid.toList(),
                tilePlacements = placements
            )
        }
    }

    private data class SceneBuilding(
        val sprIdx: Int,
        val action: Int,
        val x: Int,
        val y: Int,
        val visible: Boolean
    )

    private fun parseSceneBuildings(srcDataDir: File): Map<Int, List<SceneBuilding>> {
        val result = HashMap<Int, MutableList<SceneBuilding>>()
        for (sceneIdx in 0..10) {
            val sceneFile = File(srcDataDir, "world/Scenes/scene_$sceneIdx.mid")
            if (!sceneFile.exists()) continue
            DataInputStream(sceneFile.inputStream().buffered()).use { dis ->
                val roomCount = dis.readShort().toInt()
                val roomSizes = IntArray(roomCount) { dis.readUnsignedShort() }
                for (r in 0 until roomCount) {
                    val block = ByteArray(roomSizes[r])
                    dis.readFully(block)
                    val rDis = DataInputStream(block.inputStream())
                    val strCount = rDis.readShort().toInt()
                    for (s in 0 until strCount) {
                        val len = rDis.readShort().toInt()
                        rDis.skipBytes(len * 2)
                    }
                    val rnLen = rDis.readUnsignedByte()
                    rDis.skipBytes(rnLen * 2)
                    val mapId = rDis.readShort().toInt()
                    rDis.readShort() // unused
                    val actorCount = rDis.readShort().toInt()
                    val roomList = mutableListOf<SceneBuilding>()
                    for (a in 0 until actorCount) {
                        rDis.readShort() // arrLen
                        val type = rDis.readUnsignedByte()
                        val xmlId = rDis.readShort().toInt()
                        val action = rDis.readShort().toInt()
                        val ax = rDis.readShort().toInt()
                        val ay = rDis.readShort().toInt()
                        val vis = rDis.readUnsignedByte() == 1
                        rDis.readUnsignedByte() // branch
                        when (type) {
                            0 -> { rDis.skipBytes(4); rDis.readShort(); rDis.readShort() }
                            1 -> { rDis.skipBytes(1); rDis.readShort(); rDis.readShort(); rDis.readShort() }
                            2 -> { if (rDis.readUnsignedByte() == 1) rDis.skipBytes(5) }
                            3 -> { rDis.skipBytes(3); rDis.readShort(); rDis.readShort() }
                            4 -> rDis.skipBytes(2)
                            5 -> {
                                rDis.readUnsignedByte() // layerID
                                rDis.readUnsignedByte() // isCollision
                                if (vis) {
                                    roomList += SceneBuilding(xmlId, action, ax, ay, true)
                                }
                            }
                            6 -> { rDis.readShort(); rDis.readShort(); rDis.readShort() }
                        }
                    }
                    if (roomList.isNotEmpty()) {
                        result.putIfAbsent(mapId, roomList)
                    }
                }
            }
        }
        return result
    }

    private fun bakeMapPng(
        map: LegacyMapExport,
        srcDataDir: File,
        buildings: List<SceneBuilding>,
        actImages: List<List<Int>>
    ): BufferedImage {
        val tw = map.tilewidth.coerceAtLeast(16)
        val th = map.tileheight.coerceAtLeast(16)
        val wPx = (map.width * tw).coerceIn(1, 8192)
        val hPx = (map.height * th).coerceIn(1, 8192)

        val imgCache = HashMap<Int, BufferedImage?>()
        fun getImg(imgId: Int): BufferedImage? = imgCache.getOrPut(imgId) {
            val f = File(srcDataDir, "img/img_${imgId}.png")
            if (f.exists()) ImageIO.read(f) else null
        }
        val reverseFlip = TILED_FLIP_FLAGS.withIndex().associate { (idx, f) -> f to idx }

        // 1. Render all tile layers to a transparent buffer first so we can sample dominant ground RGB
        val tileLayerImg = BufferedImage(wPx, hPx, BufferedImage.TYPE_INT_ARGB)
        val tg = tileLayerImg.createGraphics()
        val sortedPlacements = map.tilePlacements.sortedBy { it.layer }
        for (p in sortedPlacements) {
            val srcImg = getImg(p.imgId) ?: continue
            val cx = p.srcX.coerceIn(0, max(0, srcImg.width - 1))
            val cy = p.srcY.coerceIn(0, max(0, srcImg.height - 1))
            val cw = min(p.srcW, srcImg.width - cx)
            val ch = min(p.srcH, srcImg.height - cy)
            if (cw <= 0 || ch <= 0) continue
            val sub = srcImg.getSubimage(cx, cy, cw, ch)
            val transRaw = reverseFlip[p.tiledFlipFlags] ?: 0
            val dgTrans = TRANS_TO_DG[transRaw and 7]
            drawTransformed(tg, sub, p.tx * tw, p.ty * th, dgTrans)
        }
        tg.dispose()

        // Compute dominant opaque pixel color on rendered tile canvas (or dark indoor ink for indoor modIds)
        val bgFillColor = if (map.modId in setOf(1, 2, 8)) {
            java.awt.Color(0x12, 0x10, 0x14)
        } else {
            val colorFreq = HashMap<Int, Int>()
            val stepY = max(1, hPx / 48)
            val stepX = max(1, wPx / 48)
            var y = 0
            while (y < hPx) {
                var x = 0
                while (x < wPx) {
                    val argb = tileLayerImg.getRGB(x, y)
                    if ((argb ushr 24) >= 240) {
                        val bucket = (argb and 0x00F8F8F8)
                        colorFreq[bucket] = (colorFreq[bucket] ?: 0) + 1
                    }
                    x += stepX
                }
                y += stepY
            }
            val modeRgb = colorFreq.maxByOrNull { it.value }?.key
            if (modeRgb != null) java.awt.Color(modeRgb, false) else java.awt.Color(0xC8, 0xC2, 0xAA)
        }

        val out = BufferedImage(wPx, hPx, BufferedImage.TYPE_INT_ARGB)
        val g2 = out.createGraphics()
        g2.color = bgFillColor
        g2.fillRect(0, 0, wPx, hPx)
        g2.drawImage(tileLayerImg, 0, 0, null)

        // 2. Render all Part 1 SpriteBiuld (type == 5) buildings, trees, shrines & landmarks Y-sorted!
        val sprCache = HashMap<Int, ParsedSprite?>()
        for (b in buildings.sortedBy { it.y }) {
            val imgIds = actImages.getOrNull(b.sprIdx) ?: continue
            val spr = sprCache.getOrPut(b.sprIdx) {
                val sf = File(srcDataDir, "spr/spr_${b.sprIdx}")
                if (sf.exists()) parseSpriteBinary(sf.readBytes()) else null
            } ?: continue
            val loadedImgs = imgIds.map { getImg(it) }
            val actIdx = b.action.coerceIn(0, max(0, spr.actions.lastIndex))
            val actArr = spr.actions.getOrNull(actIdx) ?: continue
            val frameIdx = if (actArr.size >= 2) actArr[1].toInt() else 0
            val frameData = spr.frames.getOrNull(frameIdx) ?: continue
            val anchorBaseX = b.x * ASSET_SCALE
            val anchorBaseY = b.y * ASSET_SCALE
            var idx = 0
            while (idx + 3 < frameData.size) {
                val modIdx = frameData[idx].toInt()
                val offX = frameData[idx + 1].toInt() * ASSET_SCALE
                val offY = frameData[idx + 2].toInt() * ASSET_SCALE
                val transIdx = frameData[idx + 3].toInt() and 7
                val dgTrans = TRANS_TO_DG[transIdx]
                val base = modIdx * 5
                if (base + 4 < spr.modules.size) {
                    val imgSlot = spr.modules[base].toInt()
                    val srcImg = loadedImgs.getOrNull(imgSlot)
                    if (srcImg != null) {
                        val rawX = spr.modules[base + 1].toInt() * ASSET_SCALE
                        val rawY = spr.modules[base + 2].toInt() * ASSET_SCALE
                        val rawW = spr.modules[base + 3].toInt() * ASSET_SCALE
                        val rawH = spr.modules[base + 4].toInt() * ASSET_SCALE
                        val cx = rawX.coerceIn(0, max(0, srcImg.width - 1))
                        val cy = rawY.coerceIn(0, max(0, srcImg.height - 1))
                        val cw = min(rawW, srcImg.width - cx)
                        val ch = min(rawH, srcImg.height - cy)
                        if (cw > 0 && ch > 0) {
                            val sub = srcImg.getSubimage(cx, cy, cw, ch)
                            drawTransformed(g2, sub, anchorBaseX + offX, anchorBaseY + offY, dgTrans)
                        }
                    }
                }
                idx += 4
            }
        }

        g2.dispose()
        return out
    }

    private data class ModEntry(val imgSlot: Int, val x: Int, val y: Int, val w: Int, val h: Int)

    private fun parseModEntries(modFile: File): List<ModEntry> {
        DataInputStream(modFile.inputStream().buffered()).use { dis ->
            val count = dis.readShort().toInt()
            return List(count) {
                val slot = dis.readUnsignedByte()
                val x = dis.readShort().toInt()
                val y = dis.readShort().toInt()
                val w = dis.readShort().toInt()
                val h = dis.readShort().toInt()
                ModEntry(slot, x, y, w, h)
            }
        }
    }
}

fun main(args: Array<String>) {
    var src = File("""D:\ccode\xcj\xcj_clean\assets_hd\data""")
    var out = File("""D:\ccode\xcj\xcj_2\app\src\main\assets\legacy_ported""")
    var i = 0
    while (i < args.size) {
        when (args[i]) {
            "--src" -> if (i + 1 < args.size) src = File(args[++i])
            "--out" -> if (i + 1 < args.size) out = File(args[++i])
        }
        i++
    }
    val manifest = LegacyMigrator.runMigration(src, out)
    println("Legacy Migration Complete:")
    println("  Sprites exported : ${manifest.migratedSprites.size} (clamped modules=${manifest.clampedModuleCount}, eofZeroFilled=${manifest.eofZeroFilledViewRectCount})")
    println("  Maps exported    : ${manifest.migratedMaps.size}")
    println("  BGM copied       : ${manifest.migratedBgmCount}")
    println("  SFX copied       : ${manifest.migratedSfxCount}")
}
