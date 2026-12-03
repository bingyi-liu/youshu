package com.feiyu.youshu.ui.home

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.ui.text.font.FontWeight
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
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.HorizontalDivider
import com.feiyu.youshu.ui.theme.EntryAmountStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.feiyu.youshu.domain.Entry
import com.feiyu.youshu.domain.formatCents
import com.feiyu.youshu.ui.components.DateGroupHeader
import com.feiyu.youshu.ui.components.LedgerRow
import com.feiyu.youshu.ui.components.isMoneyOut
import com.feiyu.youshu.ui.components.isMoneyOut
import com.feiyu.youshu.ui.components.PlainAmountText
import com.feiyu.youshu.ui.components.ScreenHeader
import com.feiyu.youshu.ui.components.dayHeader
import com.feiyu.youshu.ui.components.toneForPerson
import com.feiyu.youshu.ui.components.iconForKind
import com.feiyu.youshu.ui.nav.Tab
import com.feiyu.youshu.ui.theme.CardShape
import com.feiyu.youshu.ui.theme.GradEnd
import com.feiyu.youshu.ui.theme.GradStart
import androidx.compose.ui.text.TextStyle
import com.feiyu.youshu.ui.theme.SummaryAmountStyle
import com.feiyu.youshu.ui.theme.WarnBg
import com.feiyu.youshu.ui.theme.WarnBgDark
import com.feiyu.youshu.ui.theme.WarnText
import com.feiyu.youshu.ui.theme.WarnTextDark
import com.feiyu.youshu.ui.theme.isDark
import java.time.LocalDate
import java.time.temporal.ChronoUnit

private val AmountSmallStyle = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold)

/**
 * 首页（对齐 .v21-header 31sp + .summary 128px + .spark-bars 58px + .transaction 64px）：
 * 大标题 + 双汇总卡（含迷你柱状图）+ 逾期横幅 + 最近流水。
 */
@Composable
fun HomeScreen(
    onOpenTab: (Tab) -> Unit,
    onOpenPerson: (String) -> Unit = {},
    vm: HomeViewModel = hiltViewModel(),
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    HomeContent(state, onOpenTab, onOpenPerson)
}

/** 纯展示层 */
@Composable
fun HomeContent(
    state: HomeViewModel.HomeUiState,
    onOpenTab: (Tab) -> Unit,
    onOpenPerson: (String) -> Unit = {},
) {
    val today = LocalDate.now()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "header") {
            ScreenHeader(
                title = "往来有数",
                // 不显示副标题：日期在流水分组头，逾期有专属横幅
                subtitle = null,
                primary = false,
                modifier = Modifier.padding(top = 18.dp, bottom = 10.dp),
            )
        }

        // 双汇总卡：128dp 高，右侧迷你柱状图
        item(key = "summary") {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FlowSummaryCard(
                    label = "本年人情",
                    inLabel = "收",
                    inCents = state.giftYearInCents,
                    outLabel = "送",
                    outCents = state.giftYearOutCents,
                    netCents = state.giftYearNetCents,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onOpenTab(Tab.GIFT) },
                )
                FlowSummaryCard(
                    label = "本年借贷",
                    inLabel = "入",
                    inCents = state.loanInCents,
                    outLabel = "出",
                    outCents = state.loanOutCents,
                    netCents = state.loanInCents - state.loanOutCents,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onOpenTab(Tab.LOAN) },
                )
            }
        }

        // 逾期横幅
        if (state.overduePersons.isNotEmpty()) {
            item(key = "overdue") {
                val top = state.overduePersons.first()
                val days = top.overdueSince?.let { ChronoUnit.DAYS.between(it, today) } ?: 0
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isDark()) WarnBgDark else WarnBg)
                        .clickable { onOpenTab(Tab.LOAN) }
                        .padding(horizontal = 16.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "${state.overduePersons.size} 笔借款已逾期",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDark()) WarnTextDark else WarnText,
                        )
                        Text(
                            "${top.person} 欠 ¥${formatCents(top.balanceCents)} · 逾期 $days 天",
                            fontSize = 13.sp,
                            color = if (isDark()) WarnTextDark else WarnText,
                        )
                    }
                    Icon(
                        Icons.Outlined.ChevronRight,
                        contentDescription = null,
                        tint = if (isDark()) WarnTextDark else WarnText,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        item(key = "recent-title") {
            Text(
                "最近流水",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(start = 4.dp, top = 8.dp),
            )
        }

        if (state.recent.isEmpty() && !state.loading) {
            item(key = "empty") {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "还没有记录，点下方 ⊕ 记第一笔",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        val days = state.recent.groupBy { it.occurredAt.toLocalDate() }
        days.forEach { (date, list) ->
            item(key = "h-$date") {
                DateGroupHeader(label = date.dayHeader(), summary = null)
            }
            items(list, key = { "e${it.id}" }) { e ->
                RecentRow(e, onOpenPerson)
            }
        }
    }
}

/** 汇总卡：标签 + 收/送 + 净额分隔线 */
@Composable
private fun FlowSummaryCard(
    label: String,
    inLabel: String,
    inCents: Long,
    outLabel: String,
    outCents: Long,
    netCents: Long,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .clip(CardShape)
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 14.dp, vertical = 13.dp),
    ) {
        Text(
            label,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(9.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(inLabel, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(6.dp))
            PlainAmountText(
                formatCents(inCents),
                EntryAmountStyle,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(outLabel, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(6.dp))
            PlainAmountText(
                formatCents(outCents),
                EntryAmountStyle,
                color = MaterialTheme.colorScheme.error,
            )
        }
        Spacer(Modifier.height(9.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
        Spacer(Modifier.height(7.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("净", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(6.dp))
            PlainAmountText(
                formatCents(netCents),
                EntryAmountStyle,
                color = if (netCents >= 0) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun RecentRow(e: Entry, onOpenPerson: (String) -> Unit) {
    LedgerRow(
        title = e.person,
        kindLabel = e.kind.label,
        outgoing = isMoneyOut(e.kind),
        occasion = e.occasion,
        amountCents = e.amountCents,
        onClick = { onOpenPerson(e.person) },
        onTitleClick = { onOpenPerson(e.person) },
        actions = false,
        showDivider = true,
    )
}
