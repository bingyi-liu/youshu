package com.feiyu.youshu.ui.person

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.feiyu.youshu.ui.components.givenName
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.feiyu.youshu.domain.DateRange
import com.feiyu.youshu.domain.Entry
import com.feiyu.youshu.domain.Kind
import com.feiyu.youshu.domain.formatCents
import com.feiyu.youshu.ui.components.AmountText
import com.feiyu.youshu.ui.components.MultiSelectFilter
import com.feiyu.youshu.ui.components.PillFilter
import com.feiyu.youshu.ui.components.PlainAmountText
import com.feiyu.youshu.ui.components.AlertTag
import com.feiyu.youshu.ui.components.DateGroupHeader
import com.feiyu.youshu.ui.components.LedgerRow
import com.feiyu.youshu.ui.components.isMoneyOut
import com.feiyu.youshu.ui.components.isMoneyOut
import com.feiyu.youshu.ui.components.SoftTag
import com.feiyu.youshu.ui.components.TimeRangeFilter
import com.feiyu.youshu.ui.components.dayHeader
import com.feiyu.youshu.ui.components.iconForKind
import com.feiyu.youshu.ui.components.rowTime
import com.feiyu.youshu.ui.components.toneForPerson
import com.feiyu.youshu.ui.theme.CardShape
import com.feiyu.youshu.ui.theme.EntryAmountStyle
import com.feiyu.youshu.ui.theme.CardNumberStyle
import com.feiyu.youshu.ui.theme.SummaryAmountStyle

/**
 * 按人详情：上方统计（收/送或应收/应付 的笔数与金额）+ 筛选 + 下方流水明细。
 */
@Composable
fun PersonDetailScreen(
    onEditEntry: (Entry) -> Unit,
    onBack: () -> Unit,
    vm: PersonDetailViewModel = hiltViewModel(),
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    PersonDetailContent(
        state = state,
        onEditEntry = onEditEntry,
        onBack = onBack,
        onViewChange = vm::setView,
        onRangeChange = vm::setRange,
        onToggleOccasion = vm::toggleOccasion,
        onClearOccasions = vm::clearOccasions,
        onSelectKind = vm::setKind,
        onClearKinds = vm::clearKinds,
    )
}

/** 纯展示层 */
@Composable
fun PersonDetailContent(
    state: PersonDetailViewModel.UiState,
    onEditEntry: (Entry) -> Unit,
    onBack: () -> Unit,
    onViewChange: (PersonDetailViewModel.View) -> Unit,
    onRangeChange: (DateRange) -> Unit,
    onToggleOccasion: (String) -> Unit,
    onClearOccasions: () -> Unit,
    onSelectKind: (Kind) -> Unit,
    onClearKinds: () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        // 顶栏
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 6.dp, end = 14.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Outlined.ArrowBack, contentDescription = "返回")
            }
            // 头像显示姓氏首字，旁边的标签显示名 —— 去掉姓氏后信息仍完整
            Box(
                Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(toneForPerson(state.person).palette)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    state.person.take(1),
                    color = androidx.compose.ui.graphics.Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(Modifier.width(10.dp))
            Box(
                Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(horizontal = 12.dp, vertical = 5.dp),
            ) {
                Text(
                    givenName(state.person),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                )
            }
        }

        // 上方：左右两张卡，分别统计人情与借贷
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            DomainStatCard(
                title = "人情",
                netCents = state.giftNetCents,
                line1 = "收 ${formatCents(state.giftInCents)} · ${state.giftInCount}笔",
                line2 = "送 ${formatCents(state.giftOutCents)} · ${state.giftOutCount}笔",
                modifier = Modifier.weight(1f),
            )
            DomainStatCard(
                title = "借贷",
                netCents = state.loanBalanceCents,
                line1 = "应收 ${formatCents(state.loanReceivableCents)} · ${state.loanOutCount}笔",
                line2 = "应付 ${formatCents(state.loanPayableCents)} · ${state.loanInCount}笔",
                modifier = Modifier.weight(1f),
                overdue = state.loanOverdue,
            )
        }

        // 域切换
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PillFilter(
                options = listOf(
                    PersonDetailViewModel.View.GIFT to "人情",
                    PersonDetailViewModel.View.LOAN to "借贷",
                ),
                selected = state.view,
                onSelect = onViewChange,
                filled = true,
                compact = true,
            )
        }

        // 筛选第一行：类型
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val kindOptions = if (state.view == PersonDetailViewModel.View.GIFT) {
                listOf(null to "全部", Kind.GIFT_IN to "收礼", Kind.GIFT_OUT to "送礼")
            } else {
                listOf(
                    null to "全部",
                    Kind.LEND_OUT to "借出",
                    Kind.LEND_IN to "借入",
                    Kind.REPAY_RECEIVED to "还我",
                    Kind.REPAY_PAID to "我还",
                )
            }
            PillFilter(
                options = kindOptions,
                selected = state.kindFilter.singleOrNull(),
                onSelect = { k -> if (k == null) onClearKinds() else onSelectKind(k) },
                compact = true,
            )
        }

        // 筛选第二行：事由（仅人情）+ 时间，等宽两格
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (state.view == PersonDetailViewModel.View.GIFT && state.occasions.isNotEmpty()) {
                MultiSelectFilter(
                    label = "事由",
                    options = state.occasions,
                    selected = state.occasionFilter,
                    onToggle = onToggleOccasion,
                    onClear = onClearOccasions,
                    modifier = Modifier.weight(1f),
                    fill = true,
                )
                TimeRangeFilter(
                    range = state.range,
                    onChange = onRangeChange,
                    modifier = Modifier.weight(1f),
                )
            } else {
                TimeRangeFilter(
                    range = state.range,
                    onChange = onRangeChange,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        val entries = if (state.view == PersonDetailViewModel.View.GIFT) state.giftEntries else state.loanEntries

        if (entries.isEmpty() && !state.loading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    if (state.view == PersonDetailViewModel.View.GIFT) "没有人情往来" else "没有借贷往来",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            return@Column
        }

        val today = java.time.LocalDate.now()
        val days = entries.groupBy { it.occurredAt.toLocalDate() }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 28.dp),
        ) {
            days.forEach { (date, list) ->
                item(key = "h-$date") {
                    DateGroupHeader(label = date.dayHeader(), summary = null)
                }
                items(list, key = { "e${it.id}" }) { e ->
                    val isGift = e.kind.isGift
                    val incoming = e.kind == Kind.LEND_IN || e.kind == Kind.REPAY_RECEIVED
                    val overdue = !isGift && !incoming && e.dueDate?.isBefore(today) == true
                    // 人情：事由已作标题，不再重复；借贷：显示应还日
                    val secondText = if (isGift) null
                    else e.dueDate?.let { d -> "应还 ${d.year}-${d.monthValue}-${d.dayOfMonth}" }
                    LedgerRow(
                        // 人情：标题=事由，标签=收礼/送礼；借贷：标题=类型，不重复收支标签
                        title = if (isGift) (e.occasion ?: Kind.GIFT_IN.label)
                        else e.kind.label,
                        kindLabel = if (e.kind == Kind.GIFT_IN) "收礼" else "送礼",
                        showKindTag = isGift,
                        outgoing = isMoneyOut(e.kind),
                        occasion = secondText,
                        amountCents = e.amountCents,
                        onClick = { onEditEntry(e) },
                        extraTag = if (overdue) {
                            { AlertTag("逾期") }
                        } else null,
                        showDivider = true,
                        actions = false,
                    )
                }
            }
        }
    }
}

/** 单域统计卡：标题 + 净额/余额 + 两行收支 */
@Composable
private fun DomainStatCard(
    title: String,
    netCents: Long,
    line1: String,
    line2: String,
    modifier: Modifier = Modifier,
    overdue: Boolean = false,
) {
    Column(
        modifier
            .clip(CardShape)
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 14.dp, vertical = 13.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (overdue) {
                Spacer(Modifier.width(5.dp))
                SoftTag(
                    "逾期",
                    bg = MaterialTheme.colorScheme.errorContainer,
                    fg = MaterialTheme.colorScheme.onErrorContainer,
                    fontSize = 9,
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        PlainAmountText(
            formatCents(netCents),
            CardNumberStyle,
            color = if (netCents >= 0) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.error,
        )
        Spacer(Modifier.height(7.dp))
        Text(
            line1,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
        Text(
            line2,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}
