package com.feiyu.youshu.ui.loan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.feiyu.youshu.data.EntryQuery
import com.feiyu.youshu.data.EntryStore
import com.feiyu.youshu.data.ImageStore
import com.feiyu.youshu.domain.DateRange
import com.feiyu.youshu.domain.Entry
import com.feiyu.youshu.domain.Kind
import com.feiyu.youshu.domain.LoanReport
import com.feiyu.youshu.domain.LoanStats
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class LoanViewModel @Inject constructor(
    private val store: EntryStore,
    private val imageStore: ImageStore,
) : ViewModel() {

    enum class View { LEDGER, STATS }

    data class LoanUiState(
        val view: View = View.LEDGER,
        val range: DateRange = DateRange.ALL,
        val personFilter: Set<String> = emptySet(),
        /** 借出/借入 筛选；空 = 不限 */
        val kindFilter: Set<Kind> = emptySet(),
        val entries: List<Entry> = emptyList(),
        val report: LoanReport = LoanReport.EMPTY,
        val persons: List<String> = emptyList(),
        val loading: Boolean = true,
    )

    private data class Filters(
        val view: View = View.LEDGER,
        val range: DateRange = DateRange.ALL,
        val persons: Set<String> = emptySet(),
        val kinds: Set<Kind> = emptySet(),
    )

    private val filters = MutableStateFlow(Filters())

    private val personsFlow = store.observe(EntryQuery(kinds = Kind.LOAN_KINDS.toList()))
        .map { list -> list.map { it.person }.distinct().sortedWith(String.CASE_INSENSITIVE_ORDER) }
        .distinctUntilChanged()

    private data class Bundle(val entries: List<Entry>, val persons: List<String>)

    val uiState: StateFlow<LoanUiState> = combine(
        combine(
            store.observe(EntryQuery(kinds = Kind.LOAN_KINDS.toList())),
            personsFlow,
        ) { entries, persons -> Bundle(entries, persons) },
        filters,
    ) { bundle, f ->
        val filtered = bundle.entries.filter {
            f.range.contains(it.occurredAt.toLocalDate()) &&
                (f.persons.isEmpty() || it.person in f.persons) &&
                (f.kinds.isEmpty() || it.kind in f.kinds)
        }
        LoanUiState(
            view = f.view,
            range = f.range,
            personFilter = f.persons,
            kindFilter = f.kinds,
            entries = filtered,
            report = LoanStats.report(filtered, LocalDate.now(), f.range),
            persons = bundle.persons,
            loading = false,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LoanUiState())

    fun setView(v: View) { filters.update { it.copy(view = v) } }
    fun setRange(r: DateRange) { filters.update { it.copy(range = r) } }
    fun togglePerson(p: String) {
        filters.update { it.copy(persons = if (p in it.persons) it.persons - p else it.persons + p) }
    }
    fun setKind(k: Kind) {
        filters.update { it.copy(kinds = setOf(k)) }
    }
    fun clearPersons() { filters.update { it.copy(persons = emptySet()) } }
    fun clearKinds() { filters.update { it.copy(kinds = emptySet()) } }

    fun delete(entry: Entry) {
        viewModelScope.launch {
            imageStore.deleteFor(entry.id)
            store.delete(entry.id)
        }
    }
}
