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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feiyu.youshu.domain.GiftReport
import com.feiyu.youshu.domain.formatCents
import com.feiyu.youshu.ui.components.AmountText
import com.feiyu.youshu.ui.components.DonutChart
import com.feiyu.youshu.ui.components.DonutSlice
import com.feiyu.youshu.ui.components.PlainAmountText
import com.feiyu.youshu.ui.components.TrendBarChart
import com.feiyu.youshu.ui.theme.AnalysisTotalStyle
import com.feiyu.youshu.ui.theme.CardShape
import com.feiyu.youshu.ui.theme.ChartPalette
import com.feiyu.youshu.ui.theme.EntryAmountStyle

/**
 * 人情统计：净额 + 收/送（笔数·金额）+ 时间柱状图 + 事由（笔数·金额）+ 按人排行。
 */
@Composable
fun GiftStatsContent(
    report: GiftReport,
    onOpenPerson: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // 1. 总览：净额 + 收/送 各自笔数与金额
        item(key = "total") {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(CardShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp),
            ) {
                Text("人情净额", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                        label = "收礼",
                        count = report.inCount,
                        cents = report.totalInCents,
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
                        label = "送礼",
                        count = report.outCount,
                        cents = report.totalOutCents,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // 2. 时间柱状图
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
                TrendBarChart(buckets = report.trend, inLabel = "收礼", outLabel = "送礼")
            }
        }

        // 3. 事由：笔数 + 金额
        if (report.byOccasion.isNotEmpty()) {
            item(key = "donut") {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(CardShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(16.dp),
                ) {
                    Text("按事由分布", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val slices = remember(report.byOccasion) {
                            report.byOccasion.mapIndexed { i, o ->
                                DonutSlice(
                                    o.occasion,
                                    kotlin.math.abs(o.netCents).coerceAtLeast(1),
                                    ChartPalette[i % ChartPalette.size],
                                )
                            }
                        }
                        DonutChart(
                            slices = slices,
                            centerTitle = "笔",
                            centerValue = "${report.totalCount}",
                            size = 132,
                        )
                        Spacer(Modifier.width(16.dp))
                        Column(
                            verticalArrangement = Arrangement.spacedBy(9.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            report.byOccasion.take(6).forEachIndexed { i, o ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(ChartPalette[i % ChartPalette.size])
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        o.occasion,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        modifier = Modifier.weight(1f, fill = false),
                                    )
                                    Spacer(Modifier.weight(1f))
                                    Text(
                                        "${o.count}笔 · ${formatCents(kotlin.math.abs(o.netCents))}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (o.netCents >= 0) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. 按人排行
        item(key = "rank-title") {
            Text(
                "按人排行",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp),
            )
        }

        val maxAbs = report.byPerson.maxOfOrNull { kotlin.math.abs(it.netCents) }?.coerceAtLeast(1) ?: 1
        items(report.byPerson, key = { "p-" + it.person }) { p ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CardShape)
                    .clickable { onOpenPerson(p.person) }
                    .padding(horizontal = 6.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(11.dp),
            ) {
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
                Column(Modifier.weight(1f)) {
                    Text(p.person, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(3.dp))
                    Text(
                        "收 ${formatCents(p.totalInCents)}（${p.count}笔） · 送 ${formatCents(p.totalOutCents)}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                    Spacer(Modifier.height(6.dp))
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
                                    (kotlin.math.abs(p.netCents).toFloat() / maxAbs).coerceIn(0.03f, 1f)
                                )
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(
                                    if (p.netCents >= 0) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.error
                                )
                        )
                    }
                }
                AmountText(p.netCents, EntryAmountStyle, showPlus = true)
            }
        }
    }
}

/** 收/送 一栏：标签 + 笔数 + 金额 */
@Composable
private fun StatPair(
    label: String,
    count: Int,
    cents: Long,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(label, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        PlainAmountText(formatCents(cents), EntryAmountStyle, color = color)
        Spacer(Modifier.height(2.dp))
        Text("$count 笔", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
