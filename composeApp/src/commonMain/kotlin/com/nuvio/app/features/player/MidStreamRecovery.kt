package com.nuvio.app.features.player

import kotlin.math.abs

internal class MidStreamRecovery(
    private val progressThresholdMs: Long = 1_000L,
) {
    private var attemptedSinceReady = false
    private var lastRecoveryPositionMs: Long? = null

    fun tryRecoverAt(positionMs: Long): Boolean {
        val failingAtSameOffset = lastRecoveryPositionMs?.let { abs(positionMs - it) < progressThresholdMs } == true
        if (positionMs <= 0L || attemptedSinceReady || failingAtSameOffset) return false
        attemptedSinceReady = true
        lastRecoveryPositionMs = positionMs
        return true
    }

    fun onReady() {
        attemptedSinceReady = false
    }
}
