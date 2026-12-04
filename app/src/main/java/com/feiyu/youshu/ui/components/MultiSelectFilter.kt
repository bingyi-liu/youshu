package com.feiyu.youshu.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feiyu.youshu.ui.theme.AppFontFamily
import kotlinx.coroutines.delay

/**
 * 多选下拉筛选（替代横向铺开的 chips）。
 * 收起态显示「人 · 全部」/「人 · 3」，展开后顶部可输入模糊搜索，每项带勾选。
 *
 * 搜索只过滤候选列表，不影响已选中的项——清空筛选仍走底部「清空」。
 */
@Composable
fun MultiSelectFilter(
    label: String,
    options: List<String>,
    selected: Set<String>,
    onToggle: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
    /** true 时胶囊撑满可用宽度（用于一行三格等宽布局） */
    fill: Boolean = false,
) {
    var expanded by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current

    // 每次展开都重置搜索词；关闭时收起键盘
    LaunchedEffect(expanded) {
        if (expanded) {
            query = ""
            delay(80)                    // 等 Popup 内容挂上再抢焦点
            runCatching { focusRequester.requestFocus() }
            keyboard?.show()
        } else {
            keyboard?.hide()
        }
    }

    val summary = when {
        selected.isEmpty() -> "全部"
        selected.size == 1 -> selected.first()
        else -> "${selected.size} 项"
    }

    val filtered = remember(options, query) { filterOptions(options, query) }

    Box(modifier) {
        Row(
            modifier = (if (fill) Modifier.fillMaxWidth() else Modifier)
                .clip(RoundedCornerShape(20.dp))
                .background(
                    if (selected.isEmpty()) MaterialTheme.colorScheme.surfaceVariant
                    else MaterialTheme.colorScheme.primaryContainer
                )
                .clickable { expanded = true }
                .padding(start = 11.dp, end = 6.dp, top = 7.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                if (selected.isEmpty()) label else "$label·$summary",
                fontSize = 13.sp,
                fontWeight = if (selected.isEmpty()) FontWeight.Normal else FontWeight.Medium,
                color = if (selected.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant
                else MaterialTheme.colorScheme.onPrimaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            Icon(
                Icons.Outlined.ArrowDropDown,
                contentDescription = null,
                tint = if (selected.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant
                else MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(16.dp),
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp),
        ) {
            FilterDropdownContent(
                label = label,
                options = options,
                selected = selected,
                query = query,
                filtered = filtered,
                onQueryChange = { query = it },
                onToggle = onToggle,
                onClear = onClear,
                onDone = { expanded = false },
                focusRequester = focusRequester,
            )
        }
    }
}

/** 候选过滤：空查询返回全部；否则不区分大小写的包含匹配。抽出来便于单测。 */
internal fun filterOptions(options: List<String>, query: String): List<String> {
    val q = query.trim()
    return if (q.isEmpty()) options else options.filter { it.contains(q, ignoreCase = true) }
}

/** 下拉内容：搜索框 + 候选列表 + 底部操作。抽出来便于截图测试。 */
@Composable
internal fun FilterDropdownContent(
    label: String,
    options: List<String>,
    selected: Set<String>,
    query: String,
    onQueryChange: (String) -> Unit,
    onToggle: (String) -> Unit,
    onClear: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
    filtered: List<String> = filterOptions(options, query),
) {
    Column(modifier.width(220.dp)) {
        // 搜索框：固定在顶部，不随列表滚动
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 6.dp)
                // 固定高度：有文字时右侧出现「×」，否则会把整条撑高几 dp 让菜单重新定位
                .height(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Outlined.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.size(15.dp),
            )
            Spacer(Modifier.width(7.dp))
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .weight(1f)
                    .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier),
                textStyle = TextStyle(
                    fontFamily = AppFontFamily,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                ),
                singleLine = true,
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                decorationBox = { inner ->
                    if (query.isEmpty()) {
                        Text(
                            "搜索$label",
                            fontSize = 13.sp,
                            fontFamily = AppFontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        )
                    }
                    inner()
                },
            )
            if (query.isNotEmpty()) {
                Icon(
                    Icons.Outlined.Close,
                    contentDescription = "清空搜索",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier
                        .size(15.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onQueryChange("") },
                )
            }
        }

        // 结果区固定高度：菜单总高恒定，输入/清空搜索时不会因为高度变化被重新定位。
        // 160dp ≈ 4 行，同时保证键盘弹出后整块仍能落在锚点下方
        Box(
            Modifier
                .fillMaxWidth()
                .height(160.dp),
        ) {
            when {
                options.isEmpty() -> Text(
                    "暂无$label",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                )

                filtered.isEmpty() -> Text(
                    "没有匹配「${query.trim()}」的$label",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                )

                else -> Column(
                    Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                ) {
                    filtered.forEach { option ->
                        val checked = option in selected
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggle(option) }
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                Modifier
                                    .size(18.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(
                                        if (checked) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (checked) {
                                    Icon(
                                        Icons.Outlined.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(13.dp),
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(
                                option,
                                fontSize = 13.sp,
                                fontFamily = AppFontFamily,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        // 底部操作：任何状态都显示，否则无匹配时用户没法清空/关闭
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.End,
        ) {
            TextButton(onClick = onClear, enabled = selected.isNotEmpty()) {
                Text("清空", fontSize = 13.sp)
            }
            TextButton(onClick = onDone) {
                Text("完成", fontSize = 13.sp)
            }
        }
    }
}
