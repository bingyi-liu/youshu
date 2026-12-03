package com.feiyu.youshu.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.feiyu.youshu.data.EntryQuery
import com.feiyu.youshu.data.EntryStore
import com.feiyu.youshu.domain.Entry
import com.feiyu.youshu.domain.GiftStats
import com.feiyu.youshu.domain.LoanStats
import com.feiyu.youshu.domain.PersonLoanStat
import com.feiyu.youshu.domain.isMoneyOut
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    store: EntryStore,
) : ViewModel() {

    data class HomeUiState(
        /** 本年人情收/送 + 净额 */
        val giftYearInCents: Long = 0,
        val giftYearOutCents: Long = 0,
        val giftYearNetCents: Long = 0,
        /** 借贷累计流出/流入 */
        val loanOutCents: Long = 0,
        val loanInCents: Long = 0,
        val overduePersons: List<PersonLoanStat> = emptyList(),
        val recent: List<Entry> = emptyList(),
        val loading: Boolean = true,
    )

    val uiState: StateFlow<HomeUiState> = store.observe(EntryQuery())
        .map { entries ->
            val now = LocalDate.now()
            val gifts = entries.filter { it.kind.isGift }
            val loans = entries.filter { it.kind.isLoan }
            val yearGifts = gifts.filter { it.occurredAt.year == now.year }
            val yearGiftReport = GiftStats.report(yearGifts)

            HomeUiState(
                giftYearInCents = yearGiftReport.totalInCents,
                giftYearOutCents = yearGiftReport.totalOutCents,
                giftYearNetCents = yearGiftReport.netCents,
                loanOutCents = loans.filter { it.kind.isMoneyOut() }.sumOf { it.amountCents },
                loanInCents = loans.filter { !it.kind.isMoneyOut() }.sumOf { it.amountCents },
                overduePersons = LoanStats.report(loans, now).byPerson.filter { it.overdue },
                recent = entries.take(10),
                loading = false,
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())
}
