package com.feiyu.youshu.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class LoanStatsTest {

    private val today: LocalDate = LocalDate.of(2026, 12, 1)

    private fun entry(
        kind: Kind,
        person: String = "张三",
        amountCents: Long = 1000_00,
        dueDate: LocalDate? = null,
    ) = Entry(
        kind = kind,
        person = person,
        amountCents = amountCents,
        occurredAt = LocalDateTime.of(2026, 11, 1, 10, 0),
        dueDate = dueDate,
    )

    @Test
    fun `空列表返回空报表`() {
        val r = LoanStats.report(emptyList(), today)
        assertEquals(LoanReport.EMPTY, r)
    }

    @Test
    fun `借出计入应收`() {
        val r = LoanStats.report(listOf(entry(Kind.LEND_OUT, amountCents = 10000_00)), today)
        assertEquals(10000_00, r.totalReceivableCents)
        assertEquals(0, r.totalPayableCents)
        assertEquals(10000_00, r.netCents)
        assertEquals(10000_00, r.byPerson.single().balanceCents)
    }

    @Test
    fun `部分还款递减余额`() {
        val r = LoanStats.report(
            listOf(
                entry(Kind.LEND_OUT, amountCents = 10000_00),
                entry(Kind.REPAY_RECEIVED, amountCents = 3000_00),
            ),
            today,
        )
        assertEquals(7000_00, r.byPerson.single().balanceCents)
        assertEquals(7000_00, r.totalReceivableCents)
    }

    @Test
    fun `超额还款转为应付`() {
        val r = LoanStats.report(
            listOf(
                entry(Kind.LEND_OUT, amountCents = 10000_00),
                entry(Kind.REPAY_RECEIVED, amountCents = 13000_00),
            ),
            today,
        )
        assertEquals(-3000_00, r.byPerson.single().balanceCents)
        assertEquals(0, r.totalReceivableCents)
        assertEquals(3000_00, r.totalPayableCents)
    }

    @Test
    fun `借入计入应付`() {
        val r = LoanStats.report(listOf(entry(Kind.LEND_IN, amountCents = 5000_00)), today)
        assertEquals(5000_00, r.totalPayableCents)
        assertEquals(-5000_00, r.byPerson.single().balanceCents)
        assertEquals(-5000_00, r.netCents)
    }

    @Test
    fun `多人物合计`() {
        val r = LoanStats.report(
            listOf(
                entry(Kind.LEND_OUT, person = "张三", amountCents = 10000_00),
                entry(Kind.LEND_OUT, person = "李四", amountCents = 4000_00),
                entry(Kind.LEND_IN, person = "王五", amountCents = 2000_00),
            ),
            today,
        )
        assertEquals(14000_00, r.totalReceivableCents)
        assertEquals(2000_00, r.totalPayableCents)
        assertEquals(12000_00, r.netCents)
        assertEquals(3, r.byPerson.size)
    }

    @Test
    fun `过期借出且仍有余额判逾期`() {
        val r = LoanStats.report(
            listOf(
                entry(Kind.LEND_OUT, amountCents = 10000_00, dueDate = today.minusDays(1)),
                entry(Kind.REPAY_RECEIVED, amountCents = 4000_00),
            ),
            today,
        )
        assertTrue(r.byPerson.single().overdue)
        assertEquals(today.minusDays(1), r.byPerson.single().overdueSince)
    }

    @Test
    fun `多笔过期取最早逾期日`() {
        val r = LoanStats.report(
            listOf(
                entry(Kind.LEND_OUT, amountCents = 5000_00, dueDate = today.minusDays(30)),
                entry(Kind.LEND_OUT, amountCents = 5000_00, dueDate = today.minusDays(3)),
            ),
            today,
        )
        assertEquals(today.minusDays(30), r.byPerson.single().overdueSince)
    }

    @Test
    fun `已结清不再判逾期`() {
        val r = LoanStats.report(
            listOf(
                entry(Kind.LEND_OUT, amountCents = 10000_00, dueDate = today.minusDays(30)),
                entry(Kind.REPAY_RECEIVED, amountCents = 10000_00),
            ),
            today,
        )
        assertFalse(r.byPerson.single().overdue)
        assertNull(r.byPerson.single().overdueSince)
    }

    @Test
    fun `未到还款日不判逾期且给出下次到期日`() {
        val future = today.plusDays(10)
        val r = LoanStats.report(
            listOf(
                entry(Kind.LEND_OUT, amountCents = 10000_00, dueDate = future),
                entry(Kind.LEND_OUT, amountCents = 5000_00, dueDate = today.plusDays(20)),
            ),
            today,
        )
        val s = r.byPerson.single()
        assertFalse(s.overdue)
        assertEquals(future, s.nextDueDate)
    }

    @Test
    fun `无还款日的借出永不判逾期`() {
        val r = LoanStats.report(
            listOf(entry(Kind.LEND_OUT, amountCents = 10000_00, dueDate = null)),
            today,
        )
        val s = r.byPerson.single()
        assertFalse(s.overdue)
        assertNull(s.nextDueDate)
    }

    @Test
    fun `人情流水不进入借贷报表`() {
        val r = LoanStats.report(
            listOf(
                entry(Kind.LEND_OUT, amountCents = 10000_00),
                entry(Kind.GIFT_IN, amountCents = 500_00),
                entry(Kind.GIFT_OUT, amountCents = 300_00),
            ),
            today,
        )
        assertEquals(1, r.byPerson.size)
        assertEquals(10000_00, r.totalReceivableCents)
    }

    @Test
    fun `按人排行按余额绝对值降序`() {
        val r = LoanStats.report(
            listOf(
                entry(Kind.LEND_OUT, person = "张三", amountCents = 500_00),
                entry(Kind.LEND_OUT, person = "李四", amountCents = 9000_00),
                entry(Kind.LEND_IN, person = "王五", amountCents = 3000_00),
            ),
            today,
        )
        assertEquals(listOf("李四", "王五", "张三"), r.byPerson.map { it.person })
    }

    @Test
    fun `我还款抵消我欠他的借入`() {
        // 张三借过我 2000（我欠他），我还了 1000 → 仍欠 1000
        val r = LoanStats.report(
            listOf(
                entry(Kind.LEND_IN, person = "张三", amountCents = 2000_00),
                entry(Kind.REPAY_PAID, person = "张三", amountCents = 1000_00),
            ),
            today,
        )
        assertEquals(-1000_00, r.byPerson.single().balanceCents)
    }
}
