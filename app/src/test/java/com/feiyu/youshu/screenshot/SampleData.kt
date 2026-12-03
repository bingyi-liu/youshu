package com.feiyu.youshu.screenshot

import com.feiyu.youshu.domain.Entry
import com.feiyu.youshu.domain.Kind
import com.feiyu.youshu.domain.GiftStats
import com.feiyu.youshu.domain.LoanStats
import java.time.LocalDate
import java.time.LocalDateTime

/** 截图用的演示数据（真实感的借贷/人情流水） */
object SampleData {

    private fun e(
        id: Long,
        kind: Kind,
        person: String,
        yuan: Long,
        occasion: String? = null,
        daysAgo: Long = 0,
        dueInDays: Long? = null,
        note: String? = null,
        images: List<String> = emptyList(),
    ) = Entry(
        id = id,
        kind = kind,
        person = person,
        amountCents = yuan * 100,
        occasion = occasion,
        occurredAt = LocalDateTime.now().minusDays(daysAgo).withHour(14).withMinute(30),
        dueDate = dueInDays?.let { LocalDate.now().plusDays(it) },
        note = note,
        images = images,
    )

    val entries = listOf(
        e(1, Kind.GIFT_IN, "张三", 800, "结婚", 0),
        e(2, Kind.GIFT_OUT, "李四", 500, "乔迁", 0),
        e(3, Kind.LEND_OUT, "王五", 5000, daysAgo = 1, dueInDays = 30, note = "装修周转"),
        e(4, Kind.REPAY_RECEIVED, "王五", 2000, daysAgo = 1),
        e(5, Kind.GIFT_OUT, "赵六", 300, "满月", 2),
        e(6, Kind.LEND_OUT, "孙七", 3000, daysAgo = 3, dueInDays = -12, note = "应急"),
        e(7, Kind.LEND_IN, "周八", 1500, daysAgo = 4, dueInDays = 20),
        e(8, Kind.GIFT_IN, "张三", 400, "寿宴", 5),
        e(9, Kind.GIFT_OUT, "钱九", 200, "升学", 6),
        e(10, Kind.LEND_OUT, "王五", 1200, daysAgo = 8, dueInDays = 45, images = listOf("a", "b")),
        e(11, Kind.GIFT_IN, "李四", 600, "结婚", 12),
        e(12, Kind.REPAY_PAID, "周八", 500, daysAgo = 15),
    )

    val gifts = entries.filter { it.kind.isGift }
    val loans = entries.filter { it.kind.isLoan }

    val giftReport = GiftStats.report(gifts)
    val loanReport = LoanStats.report(loans, LocalDate.now())

    /** 近 7 天强度（迷你柱状图） */
    fun bars(list: List<Entry>): List<Float> =
        (6 downTo 0).map { back ->
            val day = LocalDate.now().minusDays(back.toLong())
            list.filter { it.occurredAt.toLocalDate() == day }.sumOf { it.amountCents }.toFloat()
        }
}
