package com.feiyu.youshu.ui.gift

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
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
import com.feiyu.youshu.ui.components.DateGroupHeader
import com.feiyu.youshu.ui.components.LedgerRow
import com.feiyu.youshu.ui.components.dayHeader
import com.feiyu.youshu.ui.components.iconForKind
import com.feiyu.youshu.ui.components.rowTime
import com.feiyu.youshu.ui.components.toneForPerson
import com.feiyu.youshu.ui.theme.CardShape
import com.feiyu.youshu.ui.theme.EntryAmountStyle

/**
 * 人情：左右滑动切换 [流水|统计]。
 * 筛选行：类型（收/送）+ 人 + 事由 + 时间范围。
 */
@Composable
fun GiftScreen(
    onEditEntry: (Entry) -> Unit,
    onOpenPerson: (String) -> Unit = {},
    vm: GiftViewModel = hiltViewModel(),
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    GiftContent(
        state = state,
        onViewChange = vm::setView,
        onRangeChange = vm::setRange,
        onTogglePerson = vm::togglePerson,
        onClearPersons = vm::clearPersons,
        onToggleOccasion = vm::toggleOccasion,
        onClearOccasions = vm::clearOccasions,
        onSelectKind = vm::setKind,
        onClearKinds = vm::clearKinds,
        onEditEntry = onEditEntry,
        onDelete = vm::delete,
        onOpenPerson = onOpenPerson,
    )
}

@Composable
fun GiftContent(
    state: GiftViewModel.GiftUiState,
    onViewChange: (GiftViewModel.View) -> Unit,
    onRangeChange: (DateRange) -> Unit,
    onTogglePerson: (String) -> Unit,
    onClearPersons: () -> Unit,
    onToggleOccasion: (String) -> Unit,
    onClearOccasions: () -> Unit,
    onSelectKind: (Kind) -> Unit,
    onClearKinds: () -> Unit,
    onEditEntry: (Entry) -> Unit,
    onDelete: (Entry) -> Unit,
    onOpenPerson: (String) -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(
            title = "人情往来",
            subtitle = "共 ${state.report.totalCount} 笔 · 净额 ${com.feiyu.youshu.domain.formatCents(state.report.netCents)}",
            modifier = Modifier.padding(top = 16.dp, bottom = 12.dp),
            trailing = {
                PillFilter(
                    options = listOf(
                        GiftViewModel.View.LEDGER to "流水",
                        GiftViewModel.View.STATS to "统计",
                    ),
                    selected = state.view,
                    onSelect = onViewChange,
                    compact = true,
                )
            },
        )

        // 筛选栏：一行三格等宽（时间 | 人 | 事由），类型改为标题行下方的分段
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
                    Kind.GIFT_IN to "收礼",
                    Kind.GIFT_OUT to "送礼",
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
            MultiSelectFilter(
                label = "事由",
                options = state.occasions,
                selected = state.occasionFilter,
                onToggle = onToggleOccasion,
                onClear = onClearOccasions,
                modifier = Modifier.weight(1f),
                fill = true,
            )
        }

        // 左右滑动：流水 ↔ 统计
        val pager = rememberPagerState(initialPage = 0) { 2 }
        LaunchedEffect(state.view) {
            val target = if (state.view == GiftViewModel.View.LEDGER) 0 else 1
            if (pager.currentPage != target) pager.animateScrollToPage(target)
        }
        LaunchedEffect(pager.currentPage) {
            onViewChange(if (pager.currentPage == 0) GiftViewModel.View.LEDGER else GiftViewModel.View.STATS)
        }

        HorizontalPager(
            state = pager,
            modifier = Modifier.fillMaxSize(),
            pageSpacing = 0.dp,
        ) { page ->
            if (page == 0) {
                GiftLedger(state, onEditEntry, onDelete, onOpenPerson)
            } else {
                GiftStatsContent(report = state.report, onOpenPerson = onOpenPerson)
            }
        }
    }
}

@Composable
private fun GiftLedger(
    state: GiftViewModel.GiftUiState,
    onEdit: (Entry) -> Unit,
    onDelete: (Entry) -> Unit,
    onOpenPerson: (String) -> Unit,
) {
    if (state.entries.isEmpty() && !state.loading) {
        EmptyState()
        return
    }

    // 按天分组（数据已按时间倒序），每天带小计
    val days = state.entries.groupBy { it.occurredAt.toLocalDate() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 28.dp),
    ) {
        days.forEach { (date, list) ->
            item(key = "h-$date") {
                val inCents = list.filter { it.kind == Kind.GIFT_IN }.sumOf { it.amountCents }
                val outCents = list.filter { it.kind == Kind.GIFT_OUT }.sumOf { it.amountCents }
                val summary = buildString {
                    if (inCents > 0) append("收 ${formatCents(inCents)}")
                    if (inCents > 0 && outCents > 0) append(" · ")
                    if (outCents > 0) append("送 ${formatCents(outCents)}")
                }.ifEmpty { null }
                DateGroupHeader(label = date.dayHeader(), summary = summary)
            }
            items(list, key = { "e${it.id}" }) { entry ->
                var confirm by remember { mutableStateOf(false) }
                LedgerRow(
                    title = entry.person,
                    kindLabel = entry.kind.label,
                    outgoing = isMoneyOut(entry.kind),
                    occasion = entry.occasion,
                    amountCents = entry.amountCents,
                    onClick = { onEdit(entry) },
                    onEdit = { onEdit(entry) },
                    onDelete = { confirm = true },
                    onTitleClick = { onOpenPerson(entry.person) },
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
                        title = { Text("删除这笔往来？") },
                        text = { Text("${entry.person} · ${entry.kind.label}，删除后不计入统计，且无法恢复") },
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

@Composable
internal fun EmptyState() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "还没有记录",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 26.sp,
            )
            Text(
                "点下方 ⊕ 记第一笔",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 26.sp,
            )
        }
    }
}
