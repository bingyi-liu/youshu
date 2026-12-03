package com.feiyu.youshu.domain

import java.time.LocalDate

/** 按人的人情统计：收、送、净、笔数 */
data class PersonGiftStat(
    val person: String,
    val totalInCents: Long,
    val totalOutCents: Long,
    val netCents: Long,
    val count: Int,
)

/** 按事由的人情统计 */
data class OccasionGiftStat(
    val occasion: String,
    val totalInCents: Long,
    val totalOutCents: Long,
    val netCents: Long,
    val count: Int,
)

/** 人情报表。净额 = 收 − 送，正=净收，负=净送。 */
data class GiftReport(
    val totalInCents: Long,
    val totalOutCents: Long,
    val netCents: Long,
    val inCount: Int,
    val outCount: Int,
    val byPerson: List<PersonGiftStat>,
    val byOccasion: List<OccasionGiftStat>,
    val trend: List<TrendBucket>,
) {
    val totalCount: Int get() = inCount + outCount

    companion object {
        val EMPTY = GiftReport(0, 0, 0, 0, 0, emptyList(), emptyList(), emptyList())
    }
}

/** 按人的借贷统计。余额正 = 对方欠我，负 = 我欠对方。 */
data class PersonLoanStat(
    val person: String,
    val balanceCents: Long,
    val overdue: Boolean,
    /** 未结清借出中最近的下一个到期日（无则为 null） */
    val nextDueDate: LocalDate?,
    /** 最早的逾期日（有欠款且已过期的借出中最早一天），未逾期为 null */
    val overdueSince: LocalDate?,
)

/**
 * 借贷报表。
 * 应收 = 各人正余额之和；应付 = 各人负余额绝对值之和。
 */
data class LoanReport(
    val totalReceivableCents: Long,
    val totalPayableCents: Long,
    val netCents: Long,
    val outCount: Int,
    val inCount: Int,
    val byPerson: List<PersonLoanStat>,
    val trend: List<TrendBucket>,
) {
    val totalCount: Int get() = outCount + inCount

    companion object {
        val EMPTY = LoanReport(0, 0, 0, 0, 0, emptyList(), emptyList())
    }
}
