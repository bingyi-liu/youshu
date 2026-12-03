package com.feiyu.youshu.domain

/**
 * 人情统计：纯函数模块。输入流水列表，输出报表。
 * 唯一知道「净额怎么算」的地方——改口径只改这里，测试也只测这里。
 */
object GiftStats {

    fun report(
        entries: List<Entry>,
        range: DateRange = DateRange.ALL,
    ): GiftReport {
        val gifts = entries.filter { it.kind.isGift }
        if (gifts.isEmpty()) return GiftReport.EMPTY

        var totalIn = 0L
        var totalOut = 0L
        var inCount = 0
        var outCount = 0

        // 按人聚合
        data class Acc(var inCents: Long = 0, var outCents: Long = 0, var count: Int = 0)
        val personAcc = LinkedHashMap<String, Acc>()
        // 按事由聚合
        val occasionAcc = LinkedHashMap<String, Acc>()

        for (e in gifts) {
            val amount = e.amountCents
            if (e.kind == Kind.GIFT_IN) {
                totalIn += amount; inCount++
            } else {
                totalOut += amount; outCount++
            }

            val pa = personAcc.getOrPut(e.person) { Acc() }
            if (e.kind == Kind.GIFT_IN) pa.inCents += amount else pa.outCents += amount
            pa.count++

            val occasion = e.occasion ?: "未分类"
            val oa = occasionAcc.getOrPut(occasion) { Acc() }
            if (e.kind == Kind.GIFT_IN) oa.inCents += amount else oa.outCents += amount
            oa.count++
        }

        val byPerson = personAcc.map { (person, a) ->
            PersonGiftStat(
                person = person,
                totalInCents = a.inCents,
                totalOutCents = a.outCents,
                netCents = a.inCents - a.outCents,
                count = a.count,
            )
        }.sortedWith(compareByDescending<PersonGiftStat> { kotlin.math.abs(it.netCents) }.thenBy { it.person })

        val byOccasion = occasionAcc.map { (occasion, a) ->
            OccasionGiftStat(
                occasion = occasion,
                totalInCents = a.inCents,
                totalOutCents = a.outCents,
                netCents = a.inCents - a.outCents,
                count = a.count,
            )
        }.sortedWith(compareByDescending<OccasionGiftStat> { kotlin.math.abs(it.netCents) }.thenBy { it.occasion })

        val spanDays = gifts.minOf { it.occurredAt.toLocalDate() }
            .let { s0 -> java.time.temporal.ChronoUnit.DAYS.between(s0, gifts.maxOf { it.occurredAt.toLocalDate() }) }

        return GiftReport(
            totalInCents = totalIn,
            totalOutCents = totalOut,
            netCents = totalIn - totalOut,
            inCount = inCount,
            outCount = outCount,
            byPerson = byPerson,
            byOccasion = byOccasion,
            trend = buildTrend(gifts, granularityFor(range, spanDays)),
        )
    }
}
