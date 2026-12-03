package com.feiyu.youshu.ui.entry

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.feiyu.youshu.ui.components.CompactSingleCalendar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.feiyu.youshu.ui.theme.AppFontFamily
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

/**
 * 日期选择面板：
 * 顶部「今天 / 昨天 / 前天」快捷，下方紧凑月历。
 */
@Composable
fun QuickDateDialog(
    initial: LocalDate?,
    onConfirm: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
    title: String = "选择日期",
) {
    val today = LocalDate.now()
    var picked by remember { mutableStateOf(initial ?: today) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            Modifier
                .fillMaxWidth(0.94f)
                .clip(RoundedCornerShape(22.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(vertical = 14.dp),
        ) {
            Text(
                title,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = AppFontFamily,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            Spacer(Modifier.height(8.dp))

            // 快捷
            Row(
                modifier = Modifier.padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf("今天" to 0L, "昨天" to 1L, "前天" to 2L).forEach { (label, back) ->
                    val d = today.minusDays(back)
                    QuickChip(label) {
                        picked = d
                        onConfirm(d)
                    }
                }
            }
            Spacer(Modifier.height(4.dp))

            CompactSingleCalendar(
                selected = picked,
                onPick = { picked = it },
                modifier = Modifier.padding(horizontal = 10.dp),
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(onClick = onDismiss) { Text("取消") }
                TextButton(onClick = { onConfirm(picked) }) { Text("确定") }
            }
        }
    }
}

/**
 * 时间选择面板：
 * 顶部常用时刻快捷，下方自定义「时 : 分」输入（比表盘更快）。
 */
@Composable
fun QuickTimeDialog(
    initial: LocalTime,
    onConfirm: (LocalTime) -> Unit,
    onDismiss: () -> Unit,
) {
    var hourText by remember { mutableStateOf("%02d".format(initial.hour)) }
    var minuteText by remember { mutableStateOf("%02d".format(initial.minute)) }

    fun commit(h: Int, m: Int) {
        onConfirm(LocalTime.of(h.coerceIn(0, 23), m.coerceIn(0, 59)))
    }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(vertical = 18.dp),
        ) {
            Text(
                "选择时间",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            Spacer(Modifier.height(14.dp))

            // 常用时刻
            Row(
                modifier = Modifier.padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    "现在" to LocalTime.now(),
                    "09:00" to LocalTime.of(9, 0),
                    "12:00" to LocalTime.of(12, 0),
                    "20:00" to LocalTime.of(20, 0),
                ).forEach { (label, t) ->
                    QuickChip(label) {
                        hourText = "%02d".format(t.hour)
                        minuteText = "%02d".format(t.minute)
                    }
                }
            }
            Spacer(Modifier.height(18.dp))

            // 时 : 分
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TimeBox(hourText) { v ->
                    hourText = v.filter { it.isDigit() }.take(2)
                }
                Text(
                    ":",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp),
                )
                TimeBox(minuteText) { v ->
                    minuteText = v.filter { it.isDigit() }.take(2)
                }
            }
            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(onClick = onDismiss) { Text("取消") }
                TextButton(onClick = {
                    commit(hourText.toIntOrNull() ?: 0, minuteText.toIntOrNull() ?: 0)
                }) { Text("确定") }
            }
        }
    }
}

@Composable
private fun QuickChip(label: String, onClick: () -> Unit) {
    Text(
        label,
        fontSize = 13.sp,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .background(MaterialTheme.colorScheme.primaryContainer)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
    )
}

@Composable
private fun TimeBox(value: String, onValueChange: (String) -> Unit) {
    Box(
        Modifier
            .width(76.dp)
            .height(64.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            textStyle = TextStyle(
                fontFamily = AppFontFamily,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface,
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        )
    }
}
