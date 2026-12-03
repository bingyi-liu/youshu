package com.feiyu.youshu.ui.components

import androidx.compose.foundation.layout.height
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feiyu.youshu.domain.DateRange
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * 时间范围选择：胶囊下拉，含「全部 / 本月 / 本年 / 自定义」。
 * 收起态显示当前范围的简短文案。
 */
@Composable
fun TimeRangeFilter(
    range: DateRange,
    onChange: (DateRange) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    var showCustom by remember { mutableStateOf(false) }

    val label = when {
        range.isAll -> "全部时间"
        range == DateRange.thisMonth() -> "本月"
        range == DateRange.thisYear() -> "本年"
        else -> {
            val s = range.start?.let { "${it.monthValue}/${it.dayOfMonth}" } ?: "…"
            val e = range.end?.let { "${it.monthValue}/${it.dayOfMonth}" } ?: "…"
            "$s-$e"
        }
    }
    val active = !range.isAll

    Row(modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    if (active) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceVariant
                )
                .clickable { expanded = true }
                .padding(start = 9.dp, end = 5.dp, top = 7.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Outlined.CalendarMonth,
                contentDescription = null,
                tint = if (active) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
                label,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
                fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
                color = if (active) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Icon(
                Icons.Outlined.ArrowDropDown,
                contentDescription = null,
                tint = if (active) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp),
        ) {
            Column(Modifier.width(170.dp)) {
                listOf(
                    "全部时间" to DateRange.ALL,
                    "本月" to DateRange.thisMonth(),
                    "本年" to DateRange.thisYear(),
                ).forEach { (text, r) ->
                    Row(
                        Modifier
                            .clickable {
                                onChange(r)
                                expanded = false
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                    ) {
                        Text(
                            text,
                            fontSize = 13.sp,
                            color = if (range == r) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
                Row(
                    Modifier
                        .clickable {
                            expanded = false
                            showCustom = true
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    Text("自定义范围…", fontSize = 13.sp)
                }
            }
        }
    }

    if (showCustom) {
        CustomRangeDialog(
            initial = range,
            onDismiss = { showCustom = false },
            onConfirm = {
                onChange(it)
                showCustom = false
            },
        )
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun CustomRangeDialog(
    initial: DateRange,
    onDismiss: () -> Unit,
    onConfirm: (DateRange) -> Unit,
) {
    val today = LocalDate.now()
    val state = rememberDateRangePickerState(
        initialSelectedStartDateMillis = initial.start
            ?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli(),
        initialSelectedEndDateMillis = initial.end
            ?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli(),
    )

    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(vertical = 16.dp),
        ) {
            Text(
                "自定义时间范围",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            Spacer(Modifier.height(12.dp))

            // 快捷：本月 / 近三月 / 本年
            Row(
                modifier = Modifier.padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    "本月" to DateRange(today.withDayOfMonth(1), today),
                    "近三月" to DateRange(today.minusMonths(3), today),
                    "本年" to DateRange(today.withDayOfYear(1), today),
                ).forEach { (label, r) ->
                    Text(
                        label,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .clickable { onConfirm(r) }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
            Spacer(Modifier.height(6.dp))

            // 区间选择
            DateRangePicker(
                state = state,
                modifier = Modifier.padding(horizontal = 8.dp),
                title = null,
                headline = null,
                showModeToggle = false,
                colors = androidx.compose.material3.DatePickerDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    selectedDayContainerColor = MaterialTheme.colorScheme.primary,
                    selectedDayContentColor = Color.White,
                    todayDateBorderColor = MaterialTheme.colorScheme.primary,
                    todayContentColor = MaterialTheme.colorScheme.primary,
                ),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(onClick = onDismiss) { Text("取消") }
                TextButton(onClick = {
                    val s = state.selectedStartDateMillis?.let {
                        Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
                    }
                    val e = state.selectedEndDateMillis?.let {
                        Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
                    }
                    if (s != null) onConfirm(DateRange(s, e ?: s)) else onDismiss()
                }) { Text("确定") }
            }
        }
    }
}
