package com.nuvio.app.core.format

import kotlin.test.Test
import kotlin.test.assertEquals

class LocalizedDatePatternTest {
    private val date = "2026-12-16"

    @Test
    fun `english dates keep the locale order`() {
        assertEquals("Dec 16", formatDateSkeleton(date, "en-US", "MMMd"))
        assertEquals("Wed, Dec 16", formatDateSkeleton(date, "en-US", "EEEMMMd"))
        assertEquals("December 2026", formatDateSkeleton(date, "en-US", "MMMMy"))
        assertEquals("December 16, 2026", formatDateSkeleton(date, "en-US", "dMMMMy"))
    }

    @Test
    fun `german dates keep the day suffix`() {
        assertEquals("16. Dezember", formatDateSkeleton(date, "de-DE", "dMMMM"))
        assertEquals("Mittwoch, 16. Dezember", formatDateSkeleton(date, "de-DE", "EEEEMMMMd"))
        assertEquals("Dezember 2026", formatDateSkeleton(date, "de-DE", "MMMMy"))
    }

    @Test
    fun `japanese dates keep unit characters`() {
        assertEquals("12月", formatDateSkeleton(date, "ja-JP", "MMM"))
        assertEquals("2026年12月", formatDateSkeleton(date, "ja-JP", "MMMMy"))
        assertEquals("12月16日", formatDateSkeleton(date, "ja-JP", "dMMM"))
    }

    @Test
    fun `spanish dates keep connecting words`() {
        assertEquals("16 de diciembre", formatDateSkeleton(date, "es-ES", "dMMMM"))
        assertEquals("16 de diciembre de 2026", formatDateSkeleton(date, "es-ES", "dMMMMy"))
    }
}
