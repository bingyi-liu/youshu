package com.feiyu.youshu.domain

import java.time.LocalDate

/**
 * 借贷统计：纯函数模块。
 * 余额 = Σ(amountCents × kind.sign)，正 = 对方欠我，负 = 我欠对方。
 * 逾期判定：余额 > 0 且存在已过期（dueDate < today）的借出记录。
 * 利息已从模型移除；多次部分还款由多条「还我」记录天然支持。
 */
object LoanStats {

    fun report(
        entries: List<Entry>,
        today: LocalDate = LocalDate.now(),
        range: DateRange = DateRange.ALL,
    ): LoanReport {
        val loans = entries.filter { it.kind.isLoan }
        if (loans.isEmpty()) return LoanReport.EMPTY

        var outCount = 0   // 钱流出：借出、我还
        var inCount = 0    // 钱流入：借入、还我

        data class Acc(
            var balance: Long = 0,
            var pastDueDates: MutableList<LocalDate> = mutableListOf(),
            var upcomingDueDates: MutableList<LocalDate> = mutableListOf(),
        )
        val acc = LinkedHashMap<String, Acc>()

        for (e in loans) {
            if (e.kind.sign > 0) outCount++ else inCount++
            val a = acc.getOrPut(e.person) { Acc() }
            a.balance += e.amountCents * e.kind.sign
            // 只有「借出」携带还款日语义
            if (e.kind == Kind.LEND_OUT && e.dueDate != null) {
                if (e.dueDate < today) a.pastDueDates.add(e.dueDate) else a.upcomingDueDates.add(e.dueDate)
            }
        }

        var receivable = 0L
        var payable = 0L
        val byPerson = acc.map { (person, a) ->
            val stat = PersonLoanStat(
                person = person,
                balanceCents = a.balance,
                // 有欠款余额，且存在已过期的借出 → 逾期
                overdue = a.balance > 0 && a.pastDueDates.isNotEmpty(),
                nextDueDate = a.upcomingDueDates.minOrNull(),
                overdueSince = if (a.balance > 0) a.pastDueDates.minOrNull() else null,
            )
            if (a.balance > 0) receivable += a.balance else payable += -a.balance
            stat
        }.sortedWith(compareByDescending<PersonLoanStat> { kotlin.math.abs(it.balanceCents) }.thenBy { it.person })

        val spanDays = loans.minOf { it.occurredAt.toLocalDate() }
            .let { s0 -> java.time.temporal.ChronoUnit.DAYS.between(s0, loans.maxOf { it.occurredAt.toLocalDate() }) }

        return LoanReport(
            totalReceivableCents = receivable,
            totalPayableCents = payable,
            netCents = receivable - payable,
            outCount = outCount,
            inCount = inCount,
            byPerson = byPerson,
            trend = buildTrend(loans, granularityFor(range, spanDays)),
        )
    }
}
