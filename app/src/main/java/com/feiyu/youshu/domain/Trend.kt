package com.feiyu.youshu.domain

import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/** 时间范围：null 表示不限制（全部） */
data class DateRange(
    val start: LocalDate? = null,
    val end: LocalDate? = null,
) {
    val isAll: Boolean get() = start == null && end == null

    fun contains(date: LocalDate): Boolean {
        if (start != null && date.isBefore(start)) return false
        if (end != null && date.isAfter(end)) return false
        return true
    }

    /** 跨度天数；全部时返回 null */
    fun daySpan(): Long? {
        val s = start ?: return null
        val e = end ?: return null
        return ChronoUnit.DAYS.between(s, e) + 1
    }

    companion object {
        val ALL = DateRange()
        fun thisMonth(): DateRange {
            val now = LocalDate.now()
            return DateRange(now.withDayOfMonth(1), now)
        }
        fun thisYear(): DateRange {
            val now = LocalDate.now()
            return DateRange(now.withDayOfYear(1), now)
        }
    }
}

/** 柱状图粒度 */
enum class Granularity { DAY, MONTH, YEAR }

/**
 * 自适应粒度：跨度 ≤31 天按天，≤366 天按月，更长按年。
 * 全部范围时根据数据实际跨度推断（默认按月）。
 */
fun granularityFor(range: DateRange, dataSpanDays: Long?): Granularity {
    val span = range.daySpan() ?: dataSpanDays ?: 366
    return when {
        span <= 31 -> Granularity.DAY
        span <= 366 -> Granularity.MONTH
        else -> Granularity.YEAR
    }
}

/** 一个柱状图时间桶 */
data class TrendBucket(
    val label: String,
    val inCents: Long,
    val outCents: Long,
    val inCount: Int,
    val outCount: Int,
) {
    val totalCents: Long get() = inCents + outCents
}

private val DAY_FMT = DateTimeFormatter.ofPattern("MM-dd")
private val MONTH_FMT = DateTimeFormatter.ofPattern("yy-MM")
private val YEAR_FMT = DateTimeFormatter.ofPattern("yyyy")

/**
 * 把流水按粒度聚合为柱状图数据。
 * 桶按时间升序，空缺区间补 0（保证柱子连续）。
 */
fun buildTrend(
    entries: List<Entry>,
    granularity: Granularity,
    maxBuckets: Int = 12,
): List<TrendBucket> {
    if (entries.isEmpty()) return emptyList()

    fun keyOf(d: LocalDate): String = when (granularity) {
        Granularity.DAY -> d.format(DAY_FMT)
        Granularity.MONTH -> d.format(MONTH_FMT)
        Granularity.YEAR -> d.format(YEAR_FMT)
    }

    // 生成连续的桶标签序列
    val dates = entries.map { it.occurredAt.toLocalDate() }
    val min = dates.min()
    val max = dates.max()
    val labels = mutableListOf<String>()
    when (granularity) {
        Granularity.DAY -> {
            var d = min
            while (!d.isAfter(max)) {
                labels += d.format(DAY_FMT)
                d = d.plusDays(1)
            }
        }
        Granularity.MONTH -> {
            var m = YearMonth.from(min)
            val endM = YearMonth.from(max)
            while (!m.isAfter(endM)) {
                labels += m.atDay(1).format(MONTH_FMT)
                m = m.plusMonths(1)
            }
        }
        Granularity.YEAR -> {
            (min.year..max.year).forEach { labels += it.toString().padStart(4, '0') }
        }
    }

    // 只保留最近 maxBuckets 个桶
    val shown = if (labels.size > maxBuckets) labels.takeLast(maxBuckets) else labels
    val shownSet = shown.toSet()

    val acc = LinkedHashMap<String, TrendBucket>()
    shown.forEach { acc[it] = TrendBucket(it, 0, 0, 0, 0) }

    entries.forEach { e ->
        val key = keyOf(e.occurredAt.toLocalDate())
        if (key !in shownSet) return@forEach
        val cur = acc.getValue(key)
        val incoming = e.kind.sign > 0
        acc[key] = if (incoming) {
            cur.copy(inCents = cur.inCents + e.amountCents, inCount = cur.inCount + 1)
        } else {
            cur.copy(outCents = cur.outCents + e.amountCents, outCount = cur.outCount + 1)
        }
    }
    return acc.values.toList()
}
