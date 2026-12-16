package com.nuvio.app.features.player

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MidStreamRecoveryTest {
    @Test
    fun `recovers once per playing stretch`() {
        val recovery = MidStreamRecovery()
        assertTrue(recovery.tryRecoverAt(60_000L))
        assertFalse(recovery.tryRecoverAt(90_000L))
        recovery.onReady()
        assertTrue(recovery.tryRecoverAt(90_000L))
    }

    @Test
    fun `gives up when the same offset keeps failing`() {
        val recovery = MidStreamRecovery()
        assertTrue(recovery.tryRecoverAt(60_000L))
        recovery.onReady()
        assertFalse(recovery.tryRecoverAt(60_500L))
    }

    @Test
    fun `does not recover before playback progressed`() {
        assertFalse(MidStreamRecovery().tryRecoverAt(0L))
    }
}
