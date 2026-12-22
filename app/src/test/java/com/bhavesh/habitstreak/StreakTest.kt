package com.bhavesh.habitstreak

import org.junit.Assert.assertEquals
import org.junit.Test

class StreakTest {
    @Test
    fun countsConsecutiveDays() = assertEquals(3, streak(setOf(8L, 9L, 10L), 10L))

    @Test
    fun missedDayResets() = assertEquals(0, streak(setOf(7L), 10L))
}
