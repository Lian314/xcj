package com.xcj2.app.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.SoundPool
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

/**
 * Dual audio engine:
 * - Media3 ExoPlayer for seamless looping BGM with AudioFocus management
 * - SoundPool (16 concurrent streams) with 60ms per-SFX throttle to prevent clipping distortion
 */
class GameAudioManager(context: Context) {
    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private var player: ExoPlayer? = null
    private var currentAssetPath: String? = null
    private var preparedAssetPath: String? = null
    private var isForeground: Boolean = false
    var bgmEnabled: Boolean = true
        set(value) {
            field = value
            if (!value) {
                player?.pause()
            } else if (isForeground && currentAssetPath != null) {
                prepareAndPlayCurrent()
            }
        }
    var sfxEnabled: Boolean = true

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(16)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val loadedSfx = mutableMapOf<String, Int>()
    private val readySoundIds = mutableSetOf<Int>()
    private val pendingPlaySoundIds = mutableSetOf<Int>()
    private val lastPlayedMs = mutableMapOf<String, Long>()

    init {
        soundPool.setOnLoadCompleteListener { pool, sampleId, status ->
            if (status == 0) {
                readySoundIds += sampleId
                if (pendingPlaySoundIds.remove(sampleId) && sfxEnabled && isForeground) {
                    pool.play(sampleId, 0.85f, 0.85f, 1, 0, 1.0f)
                }
            }
        }
    }

    private val focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
        )
        .setOnAudioFocusChangeListener { change ->
            when (change) {
                AudioManager.AUDIOFOCUS_LOSS, AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> player?.pause()
                AudioManager.AUDIOFOCUS_GAIN -> if (bgmEnabled && isForeground) player?.play()
            }
        }
        .build()

    fun playBgm(assetPath: String) {
        if (assetPath == currentAssetPath && preparedAssetPath == assetPath && player?.isPlaying == true) return
        currentAssetPath = assetPath
        if (!bgmEnabled || !isForeground) return
        prepareAndPlayCurrent()
    }

    private fun prepareAndPlayCurrent() {
        val assetPath = currentAssetPath ?: return
        runCatching {
            audioManager.requestAudioFocus(focusRequest)
            val exo = player ?: ExoPlayer.Builder(appContext).build().also {
                it.repeatMode = Player.REPEAT_MODE_ONE
                it.volume = 0.55f
                player = it
            }
            if (preparedAssetPath != assetPath) {
                exo.setMediaItem(MediaItem.fromUri("asset:///$assetPath"))
                exo.prepare()
                preparedAssetPath = assetPath
            }
            exo.play()
        }
    }

    fun stopBgm() {
        currentAssetPath = null
        preparedAssetPath = null
        player?.pause()
    }

    fun playSfx(sfxId: String) {
        if (!sfxEnabled || !isForeground) return
        val now = System.currentTimeMillis()
        val last = lastPlayedMs[sfxId] ?: 0L
        if (now - last < 60L) return // 60ms throttle anti-distortion guardrail
        lastPlayedMs[sfxId] = now

        val existing = loadedSfx[sfxId]
        if (existing != null && existing in readySoundIds) {
            soundPool.play(existing, 0.85f, 0.85f, 1, 0, 1.0f)
        } else {
            val id = existing ?: loadSfx(sfxId) ?: return
            pendingPlaySoundIds += id
        }
    }

    private fun loadSfx(sfxId: String): Int? {
        val num = sfxId.removePrefix("sfx_").toIntOrNull() ?: 0
        val path = "legacy_ported/audio/sfx/sfx_$num.mp3"
        return runCatching {
            appContext.assets.openFd(path).use { afd ->
                soundPool.load(afd, 1).also { loadedSfx[sfxId] = it }
            }
        }.getOrNull()
    }

    fun onPause() {
        isForeground = false
        player?.pause()
    }

    fun onResume() {
        isForeground = true
        if (bgmEnabled && currentAssetPath != null) {
            prepareAndPlayCurrent()
        }
    }

    fun release() {
        audioManager.abandonAudioFocusRequest(focusRequest)
        player?.release()
        player = null
        soundPool.release()
    }
}
