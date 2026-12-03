package com.feiyu.youshu.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feiyu.youshu.ui.theme.AppFontFamily
import java.time.LocalDate
import java.time.YearMonth

/**
 * 紧凑月份选择器：自绘 7 列网格。
 *
 * 不用 Material 的 DateRangePicker，因为：
 * - 即使 title/headline 传 null 仍保留占位空白
 * - 星期表头跟随系统 Locale（中文机型上也不一定是中文）
 * - 默认 Dialog 宽度下 7 列会被压扁
 */
/** 月历内核：年月切换 + 中文星期表头 + 7 列网格，单日/范围共用 */
@Composable
private fun MonthGrid(
    month: YearMonth,
    onMonthChange: (YearMonth) -> Unit,
    modifier: Modifier = Modifier,
    cell: @Composable (LocalDate) -> Unit,
) {
    Column(modifier.fillMaxWidth()) {
        // 年月切换
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Outlined.ChevronLeft,
                contentDescription = "上个月",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onMonthChange(month.minusMonths(1)) }
                    .padding(8.dp)
                    .size(20.dp),
            )
            Text(
                "${month.year}年${month.monthValue}月",
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = AppFontFamily,
            )
            Icon(
                Icons.Outlined.ChevronRight,
                contentDescription = "下个月",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onMonthChange(month.plusMonths(1)) }
                    .padding(8.dp)
                    .size(20.dp),
            )
        }

        // 中文星期表头（周一开头）
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp)) {
            listOf("一", "二", "三", "四", "五", "六", "日").forEach { w ->
                Text(
                    w,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontSize = 12.sp,
                    fontFamily = AppFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                )
            }
        }

        val firstOfMonth = month.atDay(1)
        val lead = firstOfMonth.dayOfWeek.value - 1        // 周一 = 0
        val daysInMonth = month.lengthOfMonth()
        val rows = if (lead + daysInMonth <= 35) 5 else 6

        for (row in 0 until rows) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.Center,
            ) {
                for (col in 0 until 7) {
                    val index = row * 7 + col - lead
                    if (index < 0 || index >= daysInMonth) {
                        Box(Modifier.weight(1f).aspectRatio(1f))
                    } else {
                        Box(Modifier.weight(1f).aspectRatio(1f).padding(2.dp)) {
                            cell(month.atDay(index + 1))
                        }
                    }
                }
            }
        }
    }
}

/** 范围选择月历 */
@Composable
internal fun CompactRangeCalendar(
    start: LocalDate?,
    end: LocalDate?,
    onPick: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val today = LocalDate.now()
    var month by remember { mutableStateOf(YearMonth.from(start ?: today)) }

    MonthGrid(month, { month = it }, modifier) { date ->
        DayCell(
            date = date,
            selected = date == start || date == end,
            inRange = start != null && end != null && date > start && date < end,
            isToday = date == today,
            onClick = { onPick(date) },
        )
    }
}

/** 单日选择月历 */
@Composable
internal fun CompactSingleCalendar(
    selected: LocalDate?,
    onPick: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val today = LocalDate.now()
    var month by remember { mutableStateOf(YearMonth.from(selected ?: today)) }

    MonthGrid(month, { month = it }, modifier) { date ->
        DayCell(
            date = date,
            selected = date == selected,
            inRange = false,
            isToday = date == today,
            onClick = { onPick(date) },
        )
    }
}

@Composable
private fun DayCell(
    date: LocalDate,
    selected: Boolean,
    inRange: Boolean,
    isToday: Boolean,
    onClick: () -> Unit,
) {
    val primary = MaterialTheme.colorScheme.primary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer

    // 选中态用圆形（与 App 其他圆形元素一致），区间内用小圆角连成条
    val shape = if (selected) CircleShape else RoundedCornerShape(6.dp)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(shape)
            .background(
                when {
                    selected -> primary
                    inRange -> primaryContainer
                    else -> Color.Transparent
                },
            )
            .then(
                if (isToday && !selected) {
                    Modifier.border(1.dp, primary, CircleShape)
                } else {
                    Modifier
                },
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            date.dayOfMonth.toString(),
            fontSize = 14.sp,
            fontFamily = AppFontFamily,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = when {
                selected -> Color.White
                inRange -> primary
                isToday -> primary
                else -> MaterialTheme.colorScheme.onSurface
            },
        )
    }
}
