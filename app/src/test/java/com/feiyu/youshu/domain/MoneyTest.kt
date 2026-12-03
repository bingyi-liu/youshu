package com.feiyu.youshu.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MoneyTest {

    @Test
    fun `整数金额`() {
        assertEquals(100_00L, parseAmountToCents("100"))
    }

    @Test
    fun `带小数金额`() {
        assertEquals(10050L, parseAmountToCents("100.5"))
    }

    @Test
    fun `最小单位一分`() {
        assertEquals(1L, parseAmountToCents("0.01"))
    }

    @Test
    fun `多余小数四舍五入`() {
        assertEquals(200L, parseAmountToCents("1.999"))
        assertEquals(199L, parseAmountToCents("1.994"))
    }

    @Test
    fun `前后空白容忍`() {
        assertEquals(500_00L, parseAmountToCents(" 500 "))
    }

    @Test
    fun `前导零合法`() {
        assertEquals(7_00L, parseAmountToCents("007"))
    }

    @Test
    fun `空串与非法输入返回null`() {
        assertNull(parseAmountToCents(""))
        assertNull(parseAmountToCents("abc"))
        assertNull(parseAmountToCents("12a3"))
        assertNull(parseAmountToCents("1.2.3"))
    }

    @Test
    fun `负数拒绝`() {
        assertNull(parseAmountToCents("-100"))
    }

    @Test
    fun `溢出拒绝`() {
        assertNull(parseAmountToCents("99999999999999999"))
    }

    @Test
    fun `纯小数点拒绝`() {
        assertNull(parseAmountToCents("."))
    }

    @Test
    fun `格式化千分位`() {
        assertEquals("12,345.67", formatCents(1234567))
        assertEquals("0.00", formatCents(0))
        assertEquals("0.01", formatCents(1))
    }

    @Test
    fun `格式化负数带符号`() {
        assertEquals("-30.00", formatCents(-3000))
        assertEquals("-1,000,000.00", formatCents(-100000000))
    }

    @Test
    fun `回填文本无千分位`() {
        assertEquals("1234.56", centsToPlain(123456))
        assertEquals("0.05", centsToPlain(5))
        assertEquals("1000.00", centsToPlain(100000))
    }

    @Test
    fun `Long最小值溢出保护`() {
        // abs(Long.MIN_VALUE) 溢出返回自身，格式化必须产出合法字符串
        assertTrue(formatCents(Long.MIN_VALUE).startsWith("-"))
        assertTrue(centsToPlain(Long.MIN_VALUE).matches(Regex("\\d+\\.\\d{2}")))
    }
}
