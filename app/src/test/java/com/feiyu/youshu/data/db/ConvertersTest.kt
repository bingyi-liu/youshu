package com.feiyu.youshu.data.db

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime

class ConvertersTest {

    private val c = Converters()

    @Test
    fun `LocalDateTime 往返`() {
        val v = LocalDateTime.of(2026, 11, 30, 14, 30, 45)
        assertEquals(v, c.stringToLocalDateTime(c.localDateTimeToString(v)))
    }

    @Test
    fun `LocalDateTime null 往返`() {
        assertNull(c.stringToLocalDateTime(c.localDateTimeToString(null)))
    }

    @Test
    fun `LocalDate 往返`() {
        val v = LocalDate.of(2027, 6, 1)
        assertEquals(v, c.stringToLocalDate(c.localDateToString(v)))
    }

    @Test
    fun `Instant 往返`() {
        val v = Instant.parse("2026-11-30T06:30:00Z")
        assertEquals(v, c.stringToInstant(c.instantToString(v)))
    }

    @Test
    fun `图片路径列表往返_空列表`() {
        assertEquals(emptyList<String>(), c.jsonToImages(c.imagesToJson(emptyList())))
    }

    @Test
    fun `图片路径列表往返_多元素含中文`() {
        val v = listOf("attachments/1/借条.jpg", "attachments/1/转账截图.png")
        assertEquals(v, c.jsonToImages(c.imagesToJson(v)))
    }
}
