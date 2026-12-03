package com.feiyu.youshu.ui.entry

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.feiyu.youshu.domain.Entry

/**
 * 记一笔弹层外壳。表单主体见 [EntrySheetBody]。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntrySheet(
    onDismiss: () -> Unit,
    initial: Entry? = null,
    vm: EntrySheetViewModel = hiltViewModel(),
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current

    LaunchedEffect(initial) { vm.prefill(initial) }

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
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        containerColor = MaterialTheme.colorScheme.background,
        dragHandle = {
            Box(
                Modifier
                    .padding(top = 10.dp, bottom = 4.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            )
        },
    ) {
        EntrySheetBody(
            state = state,
            modifier = Modifier.padding(bottom = 0.dp),
            actions = EntrySheetActions(
                onDomainChange = vm::setDomain,
                onKindChange = vm::setKind,
                onAmountChange = vm::setAmount,
                onPersonChange = vm::setPerson,
                onOccasionChange = vm::setOccasion,
                onCustomOccasionChange = vm::setCustomOccasion,
                onDueDateChange = vm::setDueDate,
                onOccurredAtChange = vm::setOccurredAt,
                onNoteChange = vm::setNote,
                onAddImages = vm::addImageUris,
                onRemoveImageAt = vm::removeImageAt,
                imageFile = vm::imageFile,
                onSave = vm::save,
            ),
        )
    }
}
