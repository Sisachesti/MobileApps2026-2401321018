package com.example.smartstudytracker.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DateFormatterTest {

    @Test
    fun formatDuration_lessThanHour_returnsMinutesOnly() {
        val result = DateFormatter.formatDuration(45)
        assertEquals("45m", result)
    }

    @Test
    fun formatDuration_exactHour_returnsHoursAndZeroMins() {
        val result = DateFormatter.formatDuration(60)
        assertEquals("1h 0m", result)
    }

    @Test
    fun formatDuration_multipleHoursAndMinutes_returnsHoursAndMinutes() {
        val result = DateFormatter.formatDuration(150)
        assertEquals("2h 30m", result)
    }

    @Test
    fun formatDuration_zeroMinutes_returnsZeroMins() {
        val result = DateFormatter.formatDuration(0)
        assertEquals("0m", result)
    }

    @Test
    fun formatDate_validTimestamp_returnsNonEmptyString() {
        val timestamp = System.currentTimeMillis()
        val result = DateFormatter.formatDate(timestamp)
        assertTrue(result.isNotEmpty())
    }
}
