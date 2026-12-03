package com.feiyu.youshu.ui.entry

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SingleChoiceSegmentedButtonRowScope
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.feiyu.youshu.domain.Entry
import com.feiyu.youshu.domain.Kind
import com.feiyu.youshu.ui.components.LocalImage
import com.feiyu.youshu.ui.components.LocalUriImage
import com.feiyu.youshu.ui.entry.EntrySheetViewModel.Companion.CUSTOM_OCCASION
import com.feiyu.youshu.ui.entry.EntrySheetViewModel.Companion.OCCASION_PRESETS
import com.feiyu.youshu.ui.entry.EntrySheetViewModel.Domain
import com.feiyu.youshu.ui.theme.AmountInputStyle
import com.feiyu.youshu.ui.theme.GradEnd
import com.feiyu.youshu.ui.theme.GradStart
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneOffset

/**
 * 记一笔弹层。结构：模块 → 类型 → 金额 → 姓名 → 事由/还款日 → 时间 → 备注 → 保存。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntrySheet(
    onDismiss: () -> Unit,
    initial: Entry? = null,
    vm: EntrySheetViewModel = hiltViewModel(),
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState()
    val context = LocalContext.current

    // 每次打开时预填（null = 新建，重置表单）
    LaunchedEffect(initial) {
        vm.prefill(initial)
    }

    LaunchedEffect(Unit) {
        vm.saved.collect { notice ->
            if (notice != null) {
                android.widget.Toast.makeText(context, notice, android.widget.Toast.LENGTH_SHORT).show()
            }
            onDismiss()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.background,
        dragHandle = {
            // .page-grip：38x4 圆角条
            Box(
                Modifier
                    .padding(top = 10.dp, bottom = 6.dp)
                    .size(width = 38.dp, height = 4.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 1. 模块
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                DomainSegments(state.domain) { vm.setDomain(it) }
            }

            // 2. 类型
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val kinds = if (state.domain == Domain.GIFT) {
                    listOf(Kind.GIFT_IN to "收礼", Kind.GIFT_OUT to "送礼")
                } else {
                    listOf(
                        Kind.LEND_OUT to "借出",
                        Kind.LEND_IN to "借入",
                        Kind.REPAY_RECEIVED to "还我",
                        Kind.REPAY_PAID to "我还",
                    )
                }
                kinds.forEachIndexed { i, (kind, label) ->
                    SegmentedButton(
                        selected = state.kind == kind,
                        onClick = { vm.setKind(kind) },
                        shape = SegmentedButtonDefaults.itemShape(index = i, count = kinds.size),
                        label = { Text(label) },
                    )
                }
            }

            // 3. 金额
            OutlinedTextField(
                value = state.amountText,
                onValueChange = vm::setAmount,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("金额") },
                placeholder = { Text("0.00") },
                textStyle = AmountInputStyle.copy(textAlign = TextAlign.End),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                prefix = { Text("¥", fontSize = 16.sp) },
                isError = state.amountInvalid,
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors(),
            )

            // 4. 姓名（自动补全）
            PersonField(
                value = state.person,
                candidates = state.allPersons,
                onValueChange = vm::setPerson,
            )

            // 5. 事由（人情） / 约定还款日（借贷）
            if (state.domain == Domain.GIFT) {
                OccasionField(
                    selected = state.occasion,
                    custom = state.customOccasion,
                    onSelect = vm::setOccasion,
                    onCustomChange = vm::setCustomOccasion,
                )
            } else {
                DateField(
                    label = "约定还款日（选填）",
                    value = state.dueDate,
                    onPick = vm::setDueDate,
                )
            }

            // 凭证图片：两个域都支持（借据、转账截图、请柬等）
            ImageAttachmentsSection(
                existingImages = state.images,
                pendingUris = state.pendingUris,
                imageFile = vm::imageFile,
                onAdd = vm::addImageUris,
                onRemoveAt = vm::removeImageAt,
            )

            // 6. 时间
            DateTimeField(value = state.occurredAt, onPick = vm::setOccurredAt)

            // 7. 备注
            OutlinedTextField(
                value = state.note,
                onValueChange = vm::setNote,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("备注（选填）") },
                singleLine = true,
                colors = fieldColors(),
                shape = RoundedCornerShape(14.dp),
            )

            // 错误提示
            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
            }

            // 8. 保存
            Button(
                onClick = vm::save,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(25.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = Color.White,
                ),
                contentPadding = PaddingValues(0.dp),
            ) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(25.dp))
                        .background(Brush.linearGradient(listOf(GradStart, GradEnd))),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("保存", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
private fun SingleChoiceSegmentedButtonRowScope.DomainSegments(
    domain: Domain,
    onSelect: (Domain) -> Unit,
) {
    listOf(Domain.GIFT to "人情", Domain.LOAN to "借贷").forEachIndexed { i, (d, label) ->
        SegmentedButton(
            selected = domain == d,
            onClick = { onSelect(d) },
            shape = SegmentedButtonDefaults.itemShape(index = i, count = 2),
            label = { Text(label) },
        )
    }
}

/** 姓名输入 + 历史姓名自动补全下拉（M3 可编辑锚点，菜单自动过滤） */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PersonField(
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
        OutlinedTextField(
            value = value,
            onValueChange = {
                onValueChange(it)
                expanded = it.isNotBlank()
            },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryEditable)
                .fillMaxWidth(),
            label = { Text("姓名") },
            singleLine = true,
            colors = fieldColors(),
            shape = RoundedCornerShape(14.dp),
        )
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

/** 事由：预设清单 + 自定义 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OccasionField(
    selected: String?,
    custom: String,
    onSelect: (String?) -> Unit,
    onCustomChange: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val display = when {
        selected == null -> ""
        selected == CUSTOM_OCCASION -> "自定义"
        else -> selected
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
            OutlinedTextField(
                value = display,
                onValueChange = {},
                readOnly = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                label = { Text("事由") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                singleLine = true,
                colors = fieldColors(),
                shape = RoundedCornerShape(14.dp),
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                (OCCASION_PRESETS + "自定义").forEach { item ->
                    DropdownMenuItem(
                        text = { Text(item) },
                        onClick = {
                            onSelect(if (item == "自定义") CUSTOM_OCCASION else item)
                            expanded = false
                        },
                    )
                }
            }
        }
        if (selected == CUSTOM_OCCASION) {
            OutlinedTextField(
                value = custom,
                onValueChange = onCustomChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("自定义事由") },
                singleLine = true,
                colors = fieldColors(),
                shape = RoundedCornerShape(14.dp),
            )
        }
    }
}

/** 日期选择：readOnly 字段 + M3 DatePickerDialog；尾部日历开启、叉号清除 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateField(
    label: String,
    value: LocalDate?,
    onPick: (LocalDate?) -> Unit,
) {
    var show by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = value?.toString() ?: "",
        onValueChange = {},
        readOnly = true,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        placeholder = { Text("不填则无期限") },
        trailingIcon = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (value != null) {
                    IconButton(onClick = { onPick(null) }) {
                        Icon(Icons.Outlined.Close, contentDescription = "清除", modifier = Modifier.size(18.dp))
                    }
                }
                IconButton(onClick = { show = true }) {
                    Icon(Icons.Outlined.CalendarMonth, contentDescription = "选择日期")
                }
            }
        },
        singleLine = true,
    )

    if (show) {
        // 每次打开弹窗时新建状态，避免跨记录编辑时日期陈旧
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = value?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { show = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let {
                        onPick(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate())
                    }
                    show = false
                }) { Text("确定") }
            },
            dismissButton = {
                TextButton(onClick = { show = false }) { Text("取消") }
            },
        ) {
            MonthlyDatePicker(pickerState)
        }
    }
}

/** 账目时间：日期 + 时分两个 readOnly 字段，依次弹出选择器 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateTimeField(
    value: LocalDateTime,
    onPick: (LocalDateTime) -> Unit,
) {
    var pickDate by remember { mutableStateOf(false) }
    var pickTime by remember { mutableStateOf(false) }

    // 单行展示「日期 + 时刻」，点击分别打开日期 / 时间面板
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .clickable { pickDate = true }
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.Outlined.CalendarMonth,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(17.dp),
        )
        Spacer(Modifier.width(9.dp))
        Text(
            "${value.year}年${value.monthValue}月${value.dayOfMonth}日",
            fontSize = 15.sp,
            modifier = Modifier.weight(1f),
            maxLines = 1,
        )
        Text(
            "%02d:%02d".format(value.hour, value.minute),
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable { pickTime = true }
                .padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }

    if (pickDate) {
        val dateState = rememberDatePickerState(
            initialSelectedDateMillis = value.toLocalDate().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { pickDate = false },
            confirmButton = {
                TextButton(onClick = {
                    dateState.selectedDateMillis?.let {
                        val d = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
                        onPick(d.atTime(value.toLocalTime()))
                    }
                    pickDate = false
                }) { Text("确定") }
            },
            dismissButton = {
                TextButton(onClick = { pickDate = false }) { Text("取消") }
            },
        ) {
            MonthlyDatePicker(dateState)
        }
    }

    if (pickTime) {
        val timeState = rememberTimePickerState(
            initialHour = value.hour,
            initialMinute = value.minute,
            is24Hour = true,
        )
        AlertDialog(
            onDismissRequest = { pickTime = false },
            confirmButton = {
                TextButton(onClick = {
                    onPick(value.toLocalDate().atTime(LocalTime.of(timeState.hour, timeState.minute)))
                    pickTime = false
                }) { Text("确定") }
            },
            dismissButton = {
                TextButton(onClick = { pickTime = false }) { Text("取消") }
            },
            text = {
                Box(contentAlignment = Alignment.Center) {
                    TimePicker(state = timeState)
                }
            },
        )
    }
}

/** 凭证图片：已存缩略图 + 待导入图 + 添加瓦；点击看全屏，右上角移除 */
@Composable
private fun ImageAttachmentsSection(
    existingImages: List<String>,
    pendingUris: List<android.net.Uri>,
    imageFile: (String) -> java.io.File,
    onAdd: (List<android.net.Uri>) -> Unit,
    onRemoveAt: (Int) -> Unit,
) {
    var fullscreen by remember { mutableStateOf<String?>(null) }

    val picker = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.PickMultipleVisualMedia(maxItems = 9)
    ) { uris ->
        if (uris.isNotEmpty()) onAdd(uris)
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("凭证（选填，最多 9 张）", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState()),
        ) {
            existingImages.forEachIndexed { i, rel ->
                ImageThumb(
                    onClick = { fullscreen = rel },
                    onRemove = { onRemoveAt(i) },
                ) {
                    LocalImage(file = imageFile(rel), modifier = Modifier.size(64.dp))
                }
            }
            pendingUris.forEachIndexed { i, uri ->
                ImageThumb(
                    onClick = { fullscreen = "uri:$i" },
                    onRemove = { onRemoveAt(existingImages.size + i) },
                ) {
                    LocalUriImage(uri = uri, modifier = Modifier.size(64.dp))
                }
            }
            if (existingImages.size + pendingUris.size < 9) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable {
                            picker.launch(
                                androidx.activity.result.PickVisualMediaRequest(
                                    androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly
                                )
                            )
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Outlined.AddPhotoAlternate,
                        contentDescription = "添加凭证",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }

    // 全屏预览
    fullscreen?.let { key ->
        Dialog(onDismissRequest = { fullscreen = null }) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                if (key.startsWith("uri:")) {
                    val idx = key.removePrefix("uri:").toIntOrNull() ?: 0
                    pendingUris.getOrNull(idx)?.let { LocalUriImage(uri = it, modifier = Modifier.fillMaxWidth()) }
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
                .size(64.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable { onClick() },
        ) {
            content()
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.55f))
                .clickable { onRemove() }
                .padding(2.dp),
        ) {
            Icon(
                Icons.Outlined.Close,
                contentDescription = "移除",
                tint = Color.White,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}

/** 轻量填充式输入框：无重边框，聚焦时描边加粗 */
@Composable
private fun fieldColors() = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
    focusedContainerColor = MaterialTheme.colorScheme.surface,
    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
    focusedLabelColor = MaterialTheme.colorScheme.primary,
    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
)

/** 统一风格的日期选择面板：贴合主题、留白舒适 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MonthlyDatePicker(state: androidx.compose.material3.DatePickerState) {
    androidx.compose.material3.DatePicker(
        state = state,
        modifier = Modifier.padding(horizontal = 4.dp),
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
}
