package com.feiyu.youshu.ui.person

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.feiyu.youshu.data.EntryQuery
import com.feiyu.youshu.data.EntryStore
import com.feiyu.youshu.domain.DateRange
import com.feiyu.youshu.domain.Entry
import com.feiyu.youshu.domain.GiftStats
import com.feiyu.youshu.domain.Kind
import com.feiyu.youshu.domain.LoanStats
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class PersonDetailViewModel @Inject constructor(
    private val store: EntryStore,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    val person: String = savedStateHandle.get<String>("name") ?: ""

    enum class View { GIFT, LOAN }

    data class UiState(
        val person: String = "",
        val view: View = View.GIFT,
        // 人情
        val giftNetCents: Long = 0,
        val giftInCents: Long = 0,
        val giftOutCents: Long = 0,
        val giftInCount: Int = 0,
        val giftOutCount: Int = 0,
        // 借贷
        val loanBalanceCents: Long = 0,
        val loanReceivableCents: Long = 0,
        val loanPayableCents: Long = 0,
        val loanOutCount: Int = 0,
        val loanInCount: Int = 0,
        val loanOverdue: Boolean = false,
        // 数据
        val giftEntries: List<Entry> = emptyList(),
        val loanEntries: List<Entry> = emptyList(),
        val occasions: List<String> = emptyList(),
        // 筛选
        val range: DateRange = DateRange.ALL,
        val occasionFilter: Set<String> = emptySet(),
        val kindFilter: Set<Kind> = emptySet(),
        val loading: Boolean = true,
    )

    private data class Filters(
        val view: View = View.GIFT,
        val range: DateRange = DateRange.ALL,
        val occasions: Set<String> = emptySet(),
        val kinds: Set<Kind> = emptySet(),
    )

    private val filters = MutableStateFlow(Filters())

    val uiState: StateFlow<UiState> = combine(
        store.observe(EntryQuery(person = person)),
        filters,
    ) { entries, f ->
        val ranged = entries.filter { f.range.contains(it.occurredAt.toLocalDate()) }

        val giftAll = ranged.filter { it.kind.isGift }
        val loanAll = ranged.filter { it.kind.isLoan }

        val giftFiltered = if (f.kinds.isEmpty()) giftAll
        else giftAll.filter { it.kind in f.kinds }
        val loanFiltered = if (f.kinds.isEmpty()) loanAll
        else loanAll.filter { it.kind in f.kinds }

        val giftReport = GiftStats.report(giftFiltered, f.range)
        val loanReport = LoanStats.report(loanFiltered, LocalDate.now(), f.range)

        UiState(
            person = person,
            view = f.view,
            giftNetCents = giftReport.netCents,
            giftInCents = giftReport.totalInCents,
            giftOutCents = giftReport.totalOutCents,
            giftInCount = giftReport.inCount,
            giftOutCount = giftReport.outCount,
            loanBalanceCents = loanReport.netCents,
            loanReceivableCents = loanReport.totalReceivableCents,
            loanPayableCents = loanReport.totalPayableCents,
            loanOutCount = loanReport.outCount,
            loanInCount = loanReport.inCount,
            loanOverdue = loanReport.byPerson.firstOrNull()?.overdue ?: false,
            giftEntries = giftFiltered,
            loanEntries = loanFiltered,
            occasions = giftAll.mapNotNull { it.occasion }.distinct().sorted(),
            range = f.range,
            occasionFilter = f.occasions,
            kindFilter = f.kinds,
            loading = false,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UiState(person = person))

    fun setView(v: View) {
        // 切换域时清空类型筛选（Kind 语义不同）
        filters.update { it.copy(view = v, kinds = emptySet()) }
    }

    fun setRange(r: DateRange) { filters.update { it.copy(range = r) } }

    fun toggleOccasion(o: String) {
        filters.update { it.copy(occasions = if (o in it.occasions) it.occasions - o else it.occasions + o) }
    }

    fun clearOccasions() { filters.update { it.copy(occasions = emptySet()) } }

    fun setKind(k: Kind) { filters.update { it.copy(kinds = setOf(k)) } }

    fun clearKinds() { filters.update { it.copy(kinds = emptySet()) } }
}
