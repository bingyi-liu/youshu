package com.feiyu.youshu.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.feiyu.youshu.domain.Entry
import com.feiyu.youshu.domain.formatCents
import com.feiyu.youshu.ui.components.FlowTag
import com.feiyu.youshu.ui.components.LocalImage
import com.feiyu.youshu.ui.components.MoneyFlowIcon
import com.feiyu.youshu.ui.components.OccasionTag
import com.feiyu.youshu.ui.components.isMoneyOut
import com.feiyu.youshu.ui.theme.CardShape
import com.feiyu.youshu.ui.theme.SummaryAmountStyle

/**
 * 流水详情：完整字段 + 凭证图片（可点开大图）+ 编辑 / 删除。
 */
@Composable
fun EntryDetailScreen(
    onBack: () -> Unit,
    onEdit: (Entry) -> Unit,
    vm: EntryDetailViewModel = hiltViewModel(),
) {
    val entry by vm.entry.collectAsStateWithLifecycle()
    var confirmDelete by remember { mutableStateOf(false) }
    var previewImage by remember { mutableStateOf<String?>(null) }

    val e = entry
    if (e == null) {
        // 已删除或加载中
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("记录不存在", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }

    val outgoing = isMoneyOut(e.kind)

    Column(Modifier.fillMaxSize()) {
        // 顶栏
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, end = 4.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Outlined.ArrowBack, contentDescription = "返回")
            }
            Text("详情", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            IconButton(onClick = { onEdit(e) }) {
                Icon(Icons.Outlined.Edit, contentDescription = "编辑", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = { confirmDelete = true }) {
                Icon(
                    Icons.Outlined.DeleteOutline,
                    contentDescription = "删除",
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 金额头
            item(key = "hero") {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(CardShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    MoneyFlowIcon(outgoing = outgoing, size = 52.dp)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        formatCents(e.amountCents),
                        style = SummaryAmountStyle,
                        color = if (outgoing) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FlowTag(e.kind.label, outgoing)
                        e.occasion?.let { OccasionTag(it) }
                    }
                }
            }

            // 字段
            item(key = "fields") {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(CardShape)
                        .background(MaterialTheme.colorScheme.surface),
                ) {
                    DetailRow("姓名", e.person, onClick = vm::openPerson)
                    FieldDivider()
                    DetailRow("类型", e.kind.label)
                    if (e.occasion != null) {
                        FieldDivider()
                        DetailRow("事由", e.occasion)
                    }
                    FieldDivider()
                    DetailRow("时间", "${e.occurredAt.year}年${e.occurredAt.monthValue}月${e.occurredAt.dayOfMonth}日 " +
                        "%02d:%02d".format(e.occurredAt.hour, e.occurredAt.minute))
                    if (e.dueDate != null) {
                        FieldDivider()
                        DetailRow("应还日期", "${e.dueDate.year}-${e.dueDate.monthValue}-${e.dueDate.dayOfMonth}")
                    }
                    if (!e.note.isNullOrBlank()) {
                        FieldDivider()
                        DetailRow("备注", e.note)
                    }
                }
            }

            // 凭证
            if (e.images.isNotEmpty()) {
                item(key = "images") {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(CardShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(14.dp),
                    ) {
                        Text(
                            "凭证 · ${e.images.size} 张",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(10.dp))
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(((e.images.size + 2) / 3 * 108).dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            userScrollEnabled = false,
                        ) {
                            items(e.images, key = { it }) { path ->
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { previewImage = path },
                                ) {
                                    LocalImage(
                                        file = vm.imageFile(path),
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // 大图预览
    previewImage?.let { path ->
        Dialog(onDismissRequest = { previewImage = null }) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.92f))
                    .padding(8.dp),
                contentAlignment = Alignment.Center,
            ) {
                LocalImage(
                    file = vm.imageFile(path),
                    modifier = Modifier.fillMaxWidth(),
                    contentScale = ContentScale.Fit,
                )
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("删除这条记录？") },
            text = { Text("${e.person} · ${e.kind.label}，删除后无法恢复") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    vm.delete { onBack() }
                }) { Text("删除", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("取消") } },
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String, onClick: (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(76.dp),
        )
        Text(
            value,
            fontSize = 15.sp,
            modifier = Modifier.weight(1f),
            fontWeight = if (onClick != null) FontWeight.Medium else FontWeight.Normal,
        )
    }
}

@Composable
private fun FieldDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 16.dp, end = 16.dp),
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant,
    )
}

/** 截图预览用的无 ViewModel 版本 */
@Composable
fun EntryDetailContentForPreview(entry: Entry) {
    val outgoing = isMoneyOut(entry.kind)
    androidx.compose.foundation.lazy.LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(
                Modifier.fillMaxWidth().clip(CardShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                MoneyFlowIcon(outgoing = outgoing, size = 52.dp)
                Spacer(Modifier.height(12.dp))
                Text(
                    formatCents(entry.amountCents),
                    style = SummaryAmountStyle,
                    color = if (outgoing) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FlowTag(entry.kind.label, outgoing)
                    entry.occasion?.let { OccasionTag(it) }
                }
            }
        }
        item {
            Column(
                Modifier.fillMaxWidth().clip(CardShape)
                    .background(MaterialTheme.colorScheme.surface),
            ) {
                DetailRow("姓名", entry.person)
                FieldDivider()
                DetailRow("类型", entry.kind.label)
                entry.occasion?.let { FieldDivider(); DetailRow("事由", it) }
                FieldDivider()
                DetailRow(
                    "时间",
                    "${entry.occurredAt.year}年${entry.occurredAt.monthValue}月${entry.occurredAt.dayOfMonth}日 " +
                        "%02d:%02d".format(entry.occurredAt.hour, entry.occurredAt.minute),
                )
                entry.dueDate?.let {
                    FieldDivider()
                    DetailRow("应还日期", "${it.year}-${it.monthValue}-${it.dayOfMonth}")
                }
                entry.note?.let { FieldDivider(); DetailRow("备注", it) }
            }
        }
    }
}
