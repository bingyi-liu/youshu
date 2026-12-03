package com.feiyu.youshu.screenshot

import com.feiyu.youshu.domain.DateRange
import com.feiyu.youshu.ui.person.PersonDetailViewModel

/** 按人详情截图用的状态 */
object PersonDetailStub {
    fun state(): PersonDetailViewModel.UiState {
        val gifts = SampleData.gifts.filter { it.person == "张三" }
        val loans = SampleData.loans.filter { it.person == "张三" }
        val g = com.feiyu.youshu.domain.GiftStats.report(gifts, DateRange.ALL)
        val l = com.feiyu.youshu.domain.LoanStats.report(loans, java.time.LocalDate.now(), DateRange.ALL)
        return PersonDetailViewModel.UiState(
            person = "张三",
            view = PersonDetailViewModel.View.GIFT,
            giftNetCents = g.netCents,
            giftInCents = g.totalInCents,
            giftOutCents = g.totalOutCents,
            giftInCount = g.inCount,
            giftOutCount = g.outCount,
            loanBalanceCents = l.netCents,
            loanReceivableCents = l.totalReceivableCents,
            loanPayableCents = l.totalPayableCents,
            loanOutCount = l.outCount,
            loanInCount = l.inCount,
            giftEntries = gifts,
            loanEntries = loans,
            occasions = gifts.mapNotNull { it.occasion }.distinct(),
            loading = false,
        )
    }
}
