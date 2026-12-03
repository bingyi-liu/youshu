package com.feiyu.youshu.ui.gift

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.feiyu.youshu.data.EntryQuery
import com.feiyu.youshu.data.EntryStore
import com.feiyu.youshu.data.ImageStore
import com.feiyu.youshu.domain.DateRange
import com.feiyu.youshu.domain.Entry
import com.feiyu.youshu.domain.GiftReport
import com.feiyu.youshu.domain.GiftStats
import com.feiyu.youshu.domain.Kind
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
import javax.inject.Inject

@HiltViewModel
class GiftViewModel @Inject constructor(
    private val store: EntryStore,
    private val imageStore: ImageStore,
) : ViewModel() {

    enum class View { LEDGER, STATS }

    data class GiftUiState(
        val view: View = View.LEDGER,
        val range: DateRange = DateRange.ALL,
        val personFilter: Set<String> = emptySet(),
        val occasionFilter: Set<String> = emptySet(),
        /** 收/送 类型筛选；空 = 不限 */
        val kindFilter: Set<Kind> = emptySet(),
        val entries: List<Entry> = emptyList(),
        val report: GiftReport = GiftReport.EMPTY,
        val persons: List<String> = emptyList(),
        val occasions: List<String> = emptyList(),
        val loading: Boolean = true,
    )

    /** 所有筛选维度合成一个流，避免 combine 参数上限 */
    private data class Filters(
        val view: View = View.LEDGER,
        val range: DateRange = DateRange.ALL,
        val persons: Set<String> = emptySet(),
        val occasions: Set<String> = emptySet(),
        val kinds: Set<Kind> = emptySet(),
    )

    private val filters = MutableStateFlow(Filters())

    private val personsFlow = store.observe(EntryQuery(kinds = Kind.GIFT_KINDS.toList()))
        .map { list -> list.map { it.person }.distinct().sortedWith(String.CASE_INSENSITIVE_ORDER) }
        .distinctUntilChanged()

    private data class Bundle(val entries: List<Entry>, val persons: List<String>)

    val uiState: StateFlow<GiftUiState> = combine(
        combine(
            store.observe(EntryQuery(kinds = Kind.GIFT_KINDS.toList())),
            personsFlow,
        ) { entries, persons -> Bundle(entries, persons) },
        filters,
    ) { bundle, f ->
        val all = bundle.entries
        val filtered = all.filter {
            f.range.contains(it.occurredAt.toLocalDate()) &&
                (f.persons.isEmpty() || it.person in f.persons) &&
                (f.occasions.isEmpty() || it.occasion in f.occasions) &&
                (f.kinds.isEmpty() || it.kind in f.kinds)
        }
        GiftUiState(
            view = f.view,
            range = f.range,
            personFilter = f.persons,
            occasionFilter = f.occasions,
            kindFilter = f.kinds,
            entries = filtered,
            report = GiftStats.report(filtered, f.range),
            persons = bundle.persons,
            occasions = all.mapNotNull { it.occasion }.distinct().sorted(),
            loading = false,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GiftUiState())

    fun setView(v: View) { filters.update { it.copy(view = v) } }
    fun setRange(r: DateRange) { filters.update { it.copy(range = r) } }
    fun togglePerson(p: String) {
        filters.update { it.copy(persons = if (p in it.persons) it.persons - p else it.persons + p) }
    }
    fun toggleOccasion(o: String) {
        filters.update { it.copy(occasions = if (o in it.occasions) it.occasions - o else it.occasions + o) }
    }
    /** 类型是单选语义：点哪个选哪个，重复点击不取消（避免误触后跳到「全部」） */
    fun setKind(k: Kind) {
        filters.update { it.copy(kinds = setOf(k)) }
    }
    fun clearPersons() { filters.update { it.copy(persons = emptySet()) } }
    fun clearOccasions() { filters.update { it.copy(occasions = emptySet()) } }
    fun clearKinds() { filters.update { it.copy(kinds = emptySet()) } }

    fun delete(entry: Entry) {
        viewModelScope.launch {
            imageStore.deleteFor(entry.id)
            store.delete(entry.id)
        }
    }
}
