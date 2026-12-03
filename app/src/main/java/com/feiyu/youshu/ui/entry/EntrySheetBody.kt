package com.feiyu.youshu.ui.entry

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePickerState
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.feiyu.youshu.domain.Kind
import com.feiyu.youshu.ui.components.LocalImage
import com.feiyu.youshu.ui.components.LocalUriImage
import com.feiyu.youshu.ui.entry.EntrySheetViewModel.Companion.CUSTOM_OCCASION
import com.feiyu.youshu.ui.entry.EntrySheetViewModel.Companion.OCCASION_PRESETS
import com.feiyu.youshu.ui.entry.EntrySheetViewModel.Domain
import com.feiyu.youshu.ui.theme.AppFontFamily
import com.feiyu.youshu.ui.theme.GradEnd
import com.feiyu.youshu.ui.theme.GradStart
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneOffset

/** 记一笔的所有交互回调，便于把展示层与 ViewModel 解耦 */
data class EntrySheetActions(
    val onDomainChange: (Domain) -> Unit = {},
    val onKindChange: (Kind) -> Unit = {},
    val onAmountChange: (String) -> Unit = {},
    val onPersonChange: (String) -> Unit = {},
    val onOccasionChange: (String?) -> Unit = {},
    val onCustomOccasionChange: (String) -> Unit = {},
    val onDueDateChange: (LocalDate?) -> Unit = {},
    val onOccurredAtChange: (LocalDateTime) -> Unit = {},
    val onNoteChange: (String) -> Unit = {},
    val onAddImages: (List<android.net.Uri>) -> Unit = {},
    val onRemoveImageAt: (Int) -> Unit = {},
    val imageFile: (String) -> java.io.File = { java.io.File("") },
    val onSave: () -> Unit = {},
)

/**
 * 记一笔表单主体：
 * 域切换 → 金额卡（视觉焦点）→ 类型胶囊 → 字段卡（图标行）→ 全宽主按钮。
 */
@Composable
fun EntrySheetBody(
    state: EntrySheetViewModel.FormState,
    actions: EntrySheetActions,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        PillSegmented(
            options = listOf(Domain.GIFT to "人情", Domain.LOAN to "借贷"),
            selected = state.domain,
            onSelect = actions.onDomainChange,
        )

        // 金额卡
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 18.dp, vertical = 10.dp),
        ) {
            Text("金额", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    "¥",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 5.dp),
                )
                Spacer(Modifier.width(8.dp))
                BasicTextField(
                    value = state.amountText,
                    onValueChange = actions.onAmountChange,
                    modifier = Modifier.weight(1f),
                    textStyle = TextStyle(
                        fontFamily = AppFontFamily,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.6).sp,
                        color = if (state.amountInvalid) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurface,
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    decorationBox = { inner ->
                        if (state.amountText.isEmpty()) {
                            Text(
                                "0.00",
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                            )
                        }
                        inner()
                    },
                )
            }
        }

        // 类型胶囊
        PillSegmented(
            options = if (state.domain == Domain.GIFT) {
                listOf(Kind.GIFT_IN to "收礼", Kind.GIFT_OUT to "送礼")
            } else {
                listOf(
                    Kind.LEND_OUT to "借出",
                    Kind.LEND_IN to "借入",
                    Kind.REPAY_RECEIVED to "还我",
                    Kind.REPAY_PAID to "我还",
                )
            },
            selected = state.kind,
            onSelect = actions.onKindChange,
        )

        // 字段卡
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.surface),
        ) {
            PersonFieldRow(
                value = state.person,
                candidates = state.allPersons,
                onValueChange = actions.onPersonChange,
            )
            FieldLine()

            if (state.domain == Domain.GIFT) {
                OccasionRow(
                    selected = state.occasion,
                    custom = state.customOccasion,
                    options = state.occasions,
                    onSelect = actions.onOccasionChange,
                    onCustomChange = actions.onCustomOccasionChange,
                )
            } else {
                DueDateRow(value = state.dueDate, onPick = actions.onDueDateChange)
            }

            FieldLine()
            DateTimeRow(value = state.occurredAt, onPick = actions.onOccurredAtChange)

            FieldLine()
            ImageRow(
                existingImages = state.images,
                pendingUris = state.pendingUris,
                imageFile = actions.imageFile,
                onAdd = actions.onAddImages,
                onRemoveAt = actions.onRemoveImageAt,
            )

            FieldLine()
            NoteRow(value = state.note, onValueChange = actions.onNoteChange)
        }

        state.error?.let {
            Text(
                it,
                color = MaterialTheme.colorScheme.error,
                fontSize = 13.sp,
                modifier = Modifier.padding(start = 4.dp),
            )
        }

        Spacer(Modifier.height(2.dp))
        Button(
            onClick = actions.onSave,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = Color.White,
            ),
            contentPadding = PaddingValues(0.dp),
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(GradStart, GradEnd))),
                contentAlignment = Alignment.Center,
            ) {
                Text("保存", fontSize = 16.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

// ============================================================
// 子组件
// ============================================================

/** 胶囊分段：选中实心渐变 */
@Composable
private fun <T> PillSegmented(
    options: List<Pair<T, String>>,
    selected: T?,
    onSelect: (T) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEach { (value, label) ->
            val active = value == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(11.dp))
                    .then(
                        if (active) {
                            Modifier.background(Brush.linearGradient(listOf(GradStart, GradEnd)))
                        } else Modifier
                    )
                    .clickable { onSelect(value) }
                    .padding(vertical = 7.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    fontSize = 14.sp,
                    fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun FieldLine() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 46.dp, end = 16.dp),
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant,
    )
}

@Composable
private fun RowLabel(text: String) {
    Text(
        text,
        fontSize = 13.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.width(58.dp),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PersonFieldRow(
    value: String,
    candidates: List<String>,
    onValueChange: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val suggestions = remember(value, candidates) {
        if (value.isBlank()) emptyList()
        else candidates.filter { it.contains(value, ignoreCase = true) && it != value }.take(6)
    }

    ExposedDropdownMenuBox(
        expanded = expanded && suggestions.isNotEmpty(),
        onExpandedChange = { expanded = it },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryEditable)
                .padding(horizontal = 16.dp)
                .height(46.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Outlined.Person,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(12.dp))
            RowLabel("姓名")
            BasicTextField(
                value = value,
                onValueChange = {
                    onValueChange(it)
                    expanded = it.isNotBlank()
                },
                modifier = Modifier.weight(1f),
                textStyle = TextStyle(
                    fontFamily = AppFontFamily,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                ),
                singleLine = true,
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                decorationBox = { inner ->
                    if (value.isEmpty()) {
                        Text("请输入", fontSize = 16.sp, color = MaterialTheme.colorScheme.outline)
                    }
                    inner()
                },
            )
        }
        ExposedDropdownMenu(
            expanded = expanded && suggestions.isNotEmpty(),
            onDismissRequest = { expanded = false },
        ) {
            suggestions.forEach { name ->
                DropdownMenuItem(
                    text = { Text(name) },
                    onClick = {
                        onValueChange(name)
                        expanded = false
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OccasionRow(
    selected: String?,
    custom: String,
    options: List<String>,
    onSelect: (String?) -> Unit,
    onCustomChange: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val display = when {
        selected == null -> "请选择"
        selected == CUSTOM_OCCASION -> "自定义"
        else -> selected
    }

    Column {
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .height(48.dp)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.Outlined.Sell,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(12.dp))
                RowLabel("事由")
                Text(
                    display,
                    fontSize = 16.sp,
                    color = if (selected == null) MaterialTheme.colorScheme.outline
                    else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    Icons.Outlined.ArrowDropDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }

            // 优化后的下拉：圆角卡片、选中项高亮带勾、限高可滚动
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                shape = RoundedCornerShape(14.dp),
                containerColor = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .widthIn(min = 200.dp, max = 260.dp)
                    .heightIn(max = 320.dp),
            ) {
                options.forEach { name ->
                    val active = name == selected
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(
                                if (active) MaterialTheme.colorScheme.primaryContainer
                                else Color.Transparent
                            )
                            .clickable {
                                onSelect(name)
                                expanded = false
                            }
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            name,
                            fontSize = 15.sp,
                            fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
                            color = if (active) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                        )
                        if (active) {
                            Icon(
                                Icons.Outlined.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .clickable {
                            onSelect(CUSTOM_OCCASION)
                            expanded = false
                        }
                        .padding(horizontal = 12.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Outlined.Add,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "自定义事由",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        if (selected == CUSTOM_OCCASION) {
            BasicTextField(
                value = custom,
                onValueChange = onCustomChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 46.dp, end = 16.dp, bottom = 10.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                textStyle = TextStyle(fontFamily = AppFontFamily, fontSize = 15.sp),
                singleLine = true,
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                decorationBox = { inner ->
                    if (custom.isEmpty()) {
                        Text("输入事由，保存后自动加入列表", fontSize = 13.sp, color = MaterialTheme.colorScheme.outline)
                    }
                    inner()
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DueDateRow(value: LocalDate?, onPick: (LocalDate?) -> Unit) {
    var show by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { show = true }
            .padding(horizontal = 16.dp)
            .height(46.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.Outlined.CalendarMonth,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(12.dp))
        RowLabel("还款日")
        Text(
            value?.let { "${it.year}-${it.monthValue}-${it.dayOfMonth}" } ?: "不填则无期限",
            fontSize = 16.sp,
            color = if (value == null) MaterialTheme.colorScheme.outline
            else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        if (value != null) {
            IconButton(onClick = { onPick(null) }, modifier = Modifier.size(22.dp)) {
                Icon(
                    Icons.Outlined.Close,
                    contentDescription = "清除",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(15.dp),
                )
            }
        }
        Icon(
            Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(18.dp),
        )
    }

    if (show) {
        QuickDateDialog(
            initial = value,
            onConfirm = { onPick(it); show = false },
            onDismiss = { show = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateTimeRow(
    value: LocalDateTime,
    onPick: (LocalDateTime) -> Unit,
) {
    var pickDate by remember { mutableStateOf(false) }
    var pickTime by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { pickDate = true }
            .padding(horizontal = 16.dp)
            .height(46.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.Outlined.Schedule,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(12.dp))
        RowLabel("时间")
        Text(
            "${value.year}年${value.monthValue}月${value.dayOfMonth}日",
            fontSize = 16.sp,
            modifier = Modifier.weight(1f),
        )
        Text(
            "%02d:%02d".format(value.hour, value.minute),
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.primaryContainer)
                .clickable { pickTime = true }
                .padding(horizontal = 9.dp, vertical = 4.dp),
        )
    }

    if (pickDate) {
        QuickDateDialog(
            initial = value.toLocalDate(),
            onConfirm = { onPick(it.atTime(value.toLocalTime())); pickDate = false },
            onDismiss = { pickDate = false },
        )
    }

    if (pickTime) {
        QuickTimeDialog(
            initial = value.toLocalTime(),
            onConfirm = { onPick(value.toLocalDate().atTime(it)); pickTime = false },
            onDismiss = { pickTime = false },
        )
    }
}

@Composable
private fun ImageRow(
    existingImages: List<String>,
    pendingUris: List<android.net.Uri>,
    imageFile: (String) -> java.io.File,
    onAdd: (List<android.net.Uri>) -> Unit,
    onRemoveAt: (Int) -> Unit,
) {
    var fullscreen by remember { mutableStateOf<String?>(null) }
    val picker = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.PickMultipleVisualMedia(maxItems = 9)
    ) { uris -> if (uris.isNotEmpty()) onAdd(uris) }

    val total = existingImages.size + pendingUris.size

    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.height(28.dp),
        ) {
            Icon(
                Icons.Outlined.Image,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(12.dp))
            RowLabel("凭证")
            Text(
                if (total == 0) "选填" else "已添加 $total 张",
                fontSize = 16.sp,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                color = if (total == 0) MaterialTheme.colorScheme.onSurfaceVariant
                else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            if (total < 9) {
                Text(
                    "添加",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .clickable {
                            picker.launch(
                                androidx.activity.result.PickVisualMediaRequest(
                                    androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly
                                )
                            )
                        }
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                )
            }
        }
        if (total > 0) {
            Spacer(Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(start = 30.dp),
            ) {
                existingImages.forEachIndexed { i, rel ->
                    ImageThumb(onClick = { fullscreen = rel }, onRemove = { onRemoveAt(i) }) {
                        LocalImage(file = imageFile(rel), modifier = Modifier.size(60.dp))
                    }
                }
                pendingUris.forEachIndexed { i, uri ->
                    ImageThumb(
                        onClick = { fullscreen = "uri:$i" },
                        onRemove = { onRemoveAt(existingImages.size + i) },
                    ) {
                        LocalUriImage(uri = uri, modifier = Modifier.size(60.dp))
                    }
                }
            }
        }
    }

    fullscreen?.let { key ->
        Dialog(onDismissRequest = { fullscreen = null }) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                if (key.startsWith("uri:")) {
                    pendingUris.getOrNull(key.removePrefix("uri:").toIntOrNull() ?: 0)
                        ?.let { LocalUriImage(uri = it, modifier = Modifier.fillMaxWidth()) }
                } else {
                    LocalImage(file = imageFile(key), modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun ImageThumb(
    onClick: () -> Unit,
    onRemove: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box {
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(RoundedCornerShape(11.dp))
                .clickable { onClick() },
        ) {
            content()
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.5f))
                .clickable { onRemove() }
                .padding(2.dp),
        ) {
            Icon(
                Icons.Outlined.Close,
                contentDescription = "移除",
                tint = Color.White,
                modifier = Modifier.size(13.dp),
            )
        }
    }
}

@Composable
private fun NoteRow(value: String, onValueChange: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(46.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.Outlined.Edit,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(12.dp))
        RowLabel("备注")
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            textStyle = TextStyle(
                fontFamily = AppFontFamily,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface,
            ),
            singleLine = true,
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            decorationBox = { inner ->
                if (value.isEmpty()) {
                    Text("选填", fontSize = 16.sp, color = MaterialTheme.colorScheme.outline)
                }
                inner()
            },
        )
    }
}
