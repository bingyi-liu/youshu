package com.feiyu.youshu.domain

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * 解析用户输入的金额文本为「分」。
 * 规则：非负小数，四舍五入到分；非法输入返回 null。
 */
fun parseAmountToCents(text: String): Long? {
    val t = text.trim()
    if (t.isEmpty()) return null
    val bd = t.toBigDecimalOrNull() ?: return null
    if (bd.signum() < 0) return null
    val cents = bd.multiply(BigDecimal(100)).setScale(0, RoundingMode.HALF_UP)
    return try {
        cents.longValueExact()
    } catch (e: ArithmeticException) {
        null
    }
}

/** 分为单位的金额 → 千分位字符串，如 1234567 → "12,345.67"，-3000 → "-30.00" */
fun formatCents(cents: Long): String {
    val sign = if (cents < 0) "-" else ""
    // abs(Long.MIN_VALUE) 溢出返回自身，先截断到安全域
    val abs = if (cents == Long.MIN_VALUE) Long.MAX_VALUE else kotlin.math.abs(cents)
    val yuan = abs / 100
    val fen = (abs % 100).toString().padStart(2, '0')
    val grouped = yuan.toString().reversed().chunked(3).joinToString(",").reversed()
    return "$sign$grouped.$fen"
}

/** 分为单位的金额 → 无千分位平文本（回填输入框用），如 123456 → "1234.56" */
fun centsToPlain(cents: Long): String {
    val abs = if (cents == Long.MIN_VALUE) Long.MAX_VALUE else kotlin.math.abs(cents)
    return "%d.%02d".format(abs / 100, abs % 100)
}
