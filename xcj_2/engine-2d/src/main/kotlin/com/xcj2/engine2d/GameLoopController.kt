package com.xcj2.engine2d

import android.view.Choreographer

/**
 * 60 Hz fixed-timestep game loop synchronized with Choreographer VSync.
 * Eliminates Part 1's 16.7 FPS Thread.sleep(60) loop and frame-rate-coupled logic.
 */
class GameLoopController(
    private val fixedStepSec: Float = 1f / 60f,
    private val maxFrameDeltaSec: Float = 0.05f,
    private val onFixedUpdate: (dt: Float) -> Unit,
    private val onRender: (alpha: Float) -> Unit
) : Choreographer.FrameCallback {

    private var lastFrameNanos = 0L
    private var accumulator = 0f
    @Volatile
    private var running = false

    fun start() {
        if (running) return
        running = true
        lastFrameNanos = 0L
        accumulator = 0f
        Choreographer.getInstance().postFrameCallback(this)
    }

    fun stop() {
        running = false
        Choreographer.getInstance().removeFrameCallback(this)
    }

    override fun doFrame(frameTimeNanos: Long) {
        if (!running) return
        if (lastFrameNanos == 0L) lastFrameNanos = frameTimeNanos
        val rawDt = ((frameTimeNanos - lastFrameNanos) / 1_000_000_000.0).toFloat()
            .coerceIn(0f, maxFrameDeltaSec)
        lastFrameNanos = frameTimeNanos

        accumulator += rawDt
        while (accumulator >= fixedStepSec) {
            onFixedUpdate(fixedStepSec)
            accumulator -= fixedStepSec
        }
        val interpolationAlpha = (accumulator / fixedStepSec).coerceIn(0f, 1f)
        onRender(interpolationAlpha)
        if (running) {
            Choreographer.getInstance().postFrameCallback(this)
        }
    }
}
