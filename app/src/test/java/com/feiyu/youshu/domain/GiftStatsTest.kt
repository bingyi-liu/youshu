package com.feiyu.youshu.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class GiftStatsTest {

    private fun entry(
        kind: Kind,
        person: String = "张三",
        amountCents: Long = 500_00,
        occasion: String? = "结婚",
    ) = Entry(
        kind = kind,
        person = person,
        amountCents = amountCents,
        occasion = occasion,
        occurredAt = LocalDateTime.of(2026, 11, 30, 12, 0),
    )

    @Test
    fun `空列表返回空报表`() {
        val r = GiftStats.report(emptyList())
        assertEquals(GiftReport.EMPTY, r)
    }

    @Test
    fun `单笔收礼`() {
        val r = GiftStats.report(listOf(entry(Kind.GIFT_IN, amountCents = 500_00)))
        assertEquals(500_00, r.totalInCents)
        assertEquals(0, r.totalOutCents)
        assertEquals(500_00, r.netCents)
        assertEquals(1, r.byPerson.size)
        assertEquals(PersonGiftStat("张三", 500_00, 0, 500_00, 1), r.byPerson[0])
    }

    @Test
    fun `收送混合同一人净额正确`() {
        val r = GiftStats.report(
            listOf(
                entry(Kind.GIFT_IN, amountCents = 800_00),
                entry(Kind.GIFT_OUT, amountCents = 500_00),
                entry(Kind.GIFT_OUT, amountCents = 100_00),
            )
        )
        assertEquals(800_00, r.totalInCents)
        assertEquals(600_00, r.totalOutCents)
        assertEquals(200_00, r.netCents)
        val p = r.byPerson.single()
        assertEquals(200_00, p.netCents)
        assertEquals(3, p.count)
    }

    @Test
    fun `借贷流水不进入人情报表`() {
        val r = GiftStats.report(
            listOf(
                entry(Kind.GIFT_IN, amountCents = 500_00),
                entry(Kind.LEND_OUT, amountCents = 10000_00),
                entry(Kind.REPAY_RECEIVED, amountCents = 2000_00),
                entry(Kind.LEND_IN, amountCents = 3000_00),
            )
        )
        assertEquals(500_00, r.netCents)
        assertEquals(1, r.byPerson.size)
        assertEquals(1, r.byOccasion.size)
    }

    @Test
    fun `按事由分组且空事由归入未分类`() {
        val r = GiftStats.report(
            listOf(
                entry(Kind.GIFT_IN, amountCents = 500_00, occasion = "结婚"),
                entry(Kind.GIFT_OUT, amountCents = 300_00, occasion = "结婚"),
                entry(Kind.GIFT_OUT, amountCents = 200_00, occasion = null),
            )
        )
        assertEquals(2, r.byOccasion.size)
        val jiehun = r.byOccasion.first { it.occasion == "结婚" }
        assertEquals(500_00, jiehun.totalInCents)
        assertEquals(300_00, jiehun.totalOutCents)
        assertEquals(200_00, jiehun.netCents)
        assertEquals(2, jiehun.count)
        val weifenlei = r.byOccasion.first { it.occasion == "未分类" }
        assertEquals(200_00, weifenlei.totalOutCents)
    }

    @Test
    fun `按人排行按净额绝对值降序`() {
        val r = GiftStats.report(
            listOf(
                entry(Kind.GIFT_IN, person = "张三", amountCents = 100_00),
                entry(Kind.GIFT_IN, person = "李四", amountCents = 900_00),
                entry(Kind.GIFT_OUT, person = "王五", amountCents = 500_00),
            )
        )
        assertEquals(listOf("李四", "王五", "张三"), r.byPerson.map { it.person })
    }

    @Test
    fun `净送为负数`() {
        val r = GiftStats.report(
            listOf(entry(Kind.GIFT_OUT, amountCents = 600_00))
        )
        assertEquals(-600_00, r.netCents)
        assertEquals(-600_00, r.byPerson.single().netCents)
        assertTrue(r.totalInCents == 0L)
    }
}
