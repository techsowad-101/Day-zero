package com.example

import androidx.compose.ui.graphics.toArgb
import com.example.model.RingAppearance
import com.example.model.RingPresetColor
import com.example.model.calculateCycleDuration
import com.example.ui.theme.RingBlue
import com.example.ui.theme.RingPurple
import org.junit.Assert.assertEquals
import org.junit.Test

class StreakDurationTest {

    @Test
    fun `cycle duration calculates 24h cycle and days accurately`() {
        val start = 1_700_000_000_000L
        val sevenDaysPlus = start +
            (7L * 86_400_000L) +
            (8L * 3_600_000L) +
            (32L * 60_000L) +
            (45L * 1_000L)

        val cycle = calculateCycleDuration(start, sevenDaysPlus)
        assertEquals(7L, cycle.totalDays)
        assertEquals(8L, cycle.hours)
        assertEquals(32L, cycle.minutes)
        assertEquals(45L, cycle.seconds)
        assertEquals((8 * 3600 + 32 * 60 + 45) / 86_400f, cycle.cycleProgress, 0.0001f)
    }

    @Test
    fun `cycle duration wraps smoothly at 24h boundary without losing days`() {
        val start = 1_700_000_000_000L
        val justBeforeRollover = start + 86_399_000L
        val atRollover = start + 86_400_000L

        val before = calculateCycleDuration(start, justBeforeRollover)
        val after = calculateCycleDuration(start, atRollover)

        assertEquals(0L, before.totalDays)
        assertEquals(23L, before.hours)
        assertEquals(59L, before.minutes)
        assertEquals(59L, before.seconds)

        assertEquals(1L, after.totalDays)
        assertEquals(0L, after.hours)
        assertEquals(0L, after.minutes)
        assertEquals(0L, after.seconds)
        assertEquals(0f, after.cycleProgress, 0.0001f)
    }

    @Test
    fun `ring appearance resolves preset and custom colors`() {
        assertEquals(RingBlue, RingAppearance(preset = RingPresetColor.BLUE).resolvedColor)
        assertEquals(RingPurple, RingAppearance(preset = RingPresetColor.PURPLE).resolvedColor)
        val custom = RingAppearance(preset = RingPresetColor.CUSTOM, customColorArgb = 0xFFFF6B00L)
        assertEquals(0xFFFF6B00.toInt(), custom.resolvedColor.toArgb())
    }
}
