package com.feiyu.youshu.ui.loan

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.feiyu.youshu.domain.DateRange
import com.feiyu.youshu.domain.Entry
import com.feiyu.youshu.domain.formatCents
import com.feiyu.youshu.domain.Kind
import com.feiyu.youshu.ui.components.AmountText
import com.feiyu.youshu.ui.components.MoneyFlowIcon
import com.feiyu.youshu.ui.components.isMoneyOut
import com.feiyu.youshu.ui.components.MultiSelectFilter
import com.feiyu.youshu.ui.components.PillFilter
import com.feiyu.youshu.ui.components.ScreenHeader
import com.feiyu.youshu.ui.components.TimeRangeFilter
import com.feiyu.youshu.ui.components.AlertTag
import com.feiyu.youshu.ui.components.DateGroupHeader
import com.feiyu.youshu.ui.components.LedgerRow
import com.feiyu.youshu.ui.components.dayHeader
import com.feiyu.youshu.ui.components.iconForKind
import com.feiyu.youshu.ui.components.rowTime
import com.feiyu.youshu.ui.components.toneForPerson
import com.feiyu.youshu.ui.theme.CardShape
import com.feiyu.youshu.ui.theme.EntryAmountStyle

/** 借贷：左右滑动切换 [流水|统计]；筛选：借出/借入 + 人 + 时间 */
@Composable
fun LoanScreen(
    onEditEntry: (Entry) -> Unit,
    onOpenPerson: (String) -> Unit = {},
    vm: LoanViewModel = hiltViewModel(),
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    LoanContent(
        state = state,
        onViewChange = vm::setView,
        onRangeChange = vm::setRange,
        onTogglePerson = vm::togglePerson,
        onClearPersons = vm::clearPersons,
        onSelectKind = vm::setKind,
        onClearKinds = vm::clearKinds,
        onEditEntry = onEditEntry,
        onDelete = vm::delete,
        onOpenPerson = onOpenPerson,
    )
}

@Composable
fun LoanContent(
    state: LoanViewModel.LoanUiState,
    onViewChange: (LoanViewModel.View) -> Unit,
    onRangeChange: (DateRange) -> Unit,
    onTogglePerson: (String) -> Unit,
    onClearPersons: () -> Unit,
    onSelectKind: (Kind) -> Unit,
    onClearKinds: () -> Unit,
    onEditEntry: (Entry) -> Unit,
    onDelete: (Entry) -> Unit,
    onOpenPerson: (String) -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(
            title = "借贷往来",
            subtitle = "共 ${state.report.totalCount} 笔 · 净额 ${com.feiyu.youshu.domain.formatCents(state.report.netCents)}",
            modifier = Modifier.padding(top = 16.dp, bottom = 12.dp),
            trailing = {
                PillFilter(
                    options = listOf(
                        LoanViewModel.View.LEDGER to "流水",
                        LoanViewModel.View.STATS to "统计",
                    ),
                    selected = state.view,
                    onSelect = onViewChange,
                    compact = true,
                )
            },
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PillFilter(
                options = listOf(
                    null to "全部",
                    Kind.LEND_OUT to "借出",
                    Kind.LEND_IN to "借入",
                ),
                selected = state.kindFilter.singleOrNull(),
                onSelect = { k -> if (k == null) onClearKinds() else onSelectKind(k) },
                compact = true,
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TimeRangeFilter(range = state.range, onChange = onRangeChange, modifier = Modifier.weight(1f))
            MultiSelectFilter(
                label = "人",
                options = state.persons,
                selected = state.personFilter,
                onToggle = onTogglePerson,
                onClear = onClearPersons,
                modifier = Modifier.weight(1f),
                fill = true,
            )
        }

        val pager = rememberPagerState(initialPage = 0) { 2 }
        LaunchedEffect(state.view) {
            val target = if (state.view == LoanViewModel.View.LEDGER) 0 else 1
            if (pager.currentPage != target) pager.animateScrollToPage(target)
        }
        LaunchedEffect(pager.currentPage) {
            onViewChange(if (pager.currentPage == 0) LoanViewModel.View.LEDGER else LoanViewModel.View.STATS)
        }

        HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { page ->
            if (page == 0) {
                LoanLedger(state, onEditEntry, onDelete, onOpenPerson)
            } else {
                LoanStatsContent(report = state.report, onOpenPerson = onOpenPerson)
            }
        }
    }
}

@Composable
private fun LoanLedger(
    state: LoanViewModel.LoanUiState,
    onEdit: (Entry) -> Unit,
    onDelete: (Entry) -> Unit,
    onOpenPerson: (String) -> Unit,
) {
    if (state.entries.isEmpty() && !state.loading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("还没有借贷记录", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }

    val days = state.entries.groupBy { it.occurredAt.toLocalDate() }
    val today = java.time.LocalDate.now()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 28.dp),
    ) {
        days.forEach { (date, list) ->
            item(key = "h-$date") {
                val inCents = list.filter { it.kind == Kind.LEND_IN || it.kind == Kind.REPAY_RECEIVED }.sumOf { it.amountCents }
                val outCents = list.filter { it.kind == Kind.LEND_OUT || it.kind == Kind.REPAY_PAID }.sumOf { it.amountCents }
                val summary = buildString {
                    if (outCents > 0) append("出 ${formatCents(outCents)}")
                    if (outCents > 0 && inCents > 0) append(" · ")
                    if (inCents > 0) append("入 ${formatCents(inCents)}")
                }.ifEmpty { null }
                DateGroupHeader(label = date.dayHeader(), summary = summary)
            }
            items(list, key = { "e${it.id}" }) { entry ->
                var confirm by remember { mutableStateOf(false) }
                val incoming = entry.kind == Kind.LEND_IN || entry.kind == Kind.REPAY_RECEIVED
                val overdue = entry.dueDate?.let { !incoming && it.isBefore(today) } ?: false
                val dueText = entry.dueDate?.let { d -> "应还 ${d.year}-${d.monthValue}-${d.dayOfMonth}" }
                LedgerRow(
                    title = entry.person,
                    kindLabel = entry.kind.label,
                    outgoing = isMoneyOut(entry.kind),
                    occasion = dueText,
                    amountCents = entry.amountCents,
                    onClick = { onEdit(entry) },
                    onEdit = { onEdit(entry) },
                    onDelete = { confirm = true },
                    onTitleClick = { onOpenPerson(entry.person) },
                    extraTag = if (overdue) {
                        { AlertTag("逾期") }
                    } else null,
                    trailingBadge = if (entry.images.isNotEmpty()) {
                        {
                            Icon(
                                Icons.Outlined.Image,
                                contentDescription = "有凭证",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                    } else null,
                )
                if (confirm) {
                    AlertDialog(
                        onDismissRequest = { confirm = false },
                        title = { Text("删除这笔借贷？") },
                        text = { Text("${entry.person} · ${entry.kind.label}，删除后不计入余额，且无法恢复") },
                        confirmButton = {
                            TextButton(onClick = {
                                confirm = false
                                onDelete(entry)
                            }) { Text("删除", color = MaterialTheme.colorScheme.error) }
                        },
                        dismissButton = { TextButton(onClick = { confirm = false }) { Text("取消") } },
                    )
                }
            }
        }
    }
}
