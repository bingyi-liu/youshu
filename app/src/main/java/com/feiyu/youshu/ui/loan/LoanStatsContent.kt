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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feiyu.youshu.domain.LoanReport
import com.feiyu.youshu.domain.formatCents
import com.feiyu.youshu.ui.components.AmountText
import com.feiyu.youshu.ui.components.PlainAmountText
import com.feiyu.youshu.ui.components.SoftTag
import com.feiyu.youshu.ui.components.TrendBarChart
import com.feiyu.youshu.ui.theme.AnalysisTotalStyle
import com.feiyu.youshu.ui.theme.CardShape
import com.feiyu.youshu.ui.theme.EntryAmountStyle
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * 借贷统计：应收/应付（笔数·金额）+ 时间柱状图 + 按人余额。
 */
@Composable
fun LoanStatsContent(
    report: LoanReport,
    onOpenPerson: (String) -> Unit,
) {
    val today = LocalDate.now()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "summary") {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(CardShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp),
            ) {
                Text("借贷净额", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(4.dp))
                PlainAmountText(
                    formatCents(report.netCents),
                    AnalysisTotalStyle,
                    color = if (report.netCents >= 0) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.error,
                )
                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth()) {
                    StatPair(
                        label = "应收",
                        count = report.outCount,
                        cents = report.totalReceivableCents,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                    )
                    Box(
                        Modifier
                            .width(1.dp)
                            .height(38.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant)
                    )
                    StatPair(
                        label = "应付",
                        count = report.inCount,
                        cents = report.totalPayableCents,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        item(key = "trend") {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(CardShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp),
            ) {
                Text("按时间统计", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(12.dp))
                TrendBarChart(buckets = report.trend, inLabel = "借入/还我", outLabel = "借出/我还")
            }
        }

        item(key = "rank-title") {
            Text(
                "余额明细",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp),
            )
        }

        if (report.byPerson.isEmpty()) {
            item(key = "empty") {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("暂无借贷数据", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        val maxAbs = report.byPerson.maxOfOrNull { kotlin.math.abs(it.balanceCents) }?.coerceAtLeast(1) ?: 1
        items(report.byPerson, key = { "p-" + it.person }) { p ->
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(CardShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .clickable { onOpenPerson(p.person) }
                    .padding(horizontal = 15.dp, vertical = 13.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            p.person.take(1),
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(p.person, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                            if (p.overdue) {
                                Spacer(Modifier.width(6.dp))
                                val days = p.overdueSince?.let { ChronoUnit.DAYS.between(it, today) } ?: 0
                                SoftTag(
                                    "逾期 $days 天",
                                    bg = MaterialTheme.colorScheme.errorContainer,
                                    fg = MaterialTheme.colorScheme.onErrorContainer,
                                    fontSize = 10,
                                )
                            }
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            buildString {
                                append(if (p.balanceCents > 0) "欠我 " else "我欠 ")
                                append("¥${formatCents(kotlin.math.abs(p.balanceCents))}")
                                p.nextDueDate?.let { append(" · ${it.monthValue}/${it.dayOfMonth} 到期") }
                            },
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    AmountText(p.balanceCents, EntryAmountStyle, showPlus = true)
                }
                Spacer(Modifier.height(9.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(
                                (kotlin.math.abs(p.balanceCents).toFloat() / maxAbs).coerceIn(0.03f, 1f)
                            )
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(
                                when {
                                    p.overdue -> MaterialTheme.colorScheme.error
                                    p.balanceCents > 0 -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun StatPair(
    label: String,
    count: Int,
    cents: Long,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        PlainAmountText(formatCents(cents), EntryAmountStyle, color = color)
        Spacer(Modifier.height(2.dp))
        Text("$count 笔", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
