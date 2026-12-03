package com.feiyu.youshu.ui.occasion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.feiyu.youshu.data.OccasionStore
import com.feiyu.youshu.domain.Occasion
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OccasionViewModel @Inject constructor(
    private val store: OccasionStore,
) : ViewModel() {

    data class UiState(
        val items: List<Occasion> = emptyList(),
        val editing: Occasion? = null,
        val message: String? = null,
    )

    private val editing = MutableStateFlow<Occasion?>(null)
    private val message = MutableStateFlow<String?>(null)

    val uiState: StateFlow<UiState> = combine(
        store.observe(), editing, message,
    ) { items, ed, msg ->
        UiState(items = items, editing = ed, message = msg)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UiState())

    private val _message = message
    val messageFlow: StateFlow<String?> = _message.asStateFlow()

    init {
        viewModelScope.launch { store.ensureSeeded() }
    }

    fun add(name: String) {
        viewModelScope.launch {
            val ok = store.add(name)
            message.value = if (ok) null else "已存在或名称为空"
        }
    }

    fun startRename(item: Occasion) {
        editing.value = item
    }

    fun rename(newName: String) {
        val target = editing.value ?: return
        viewModelScope.launch {
            val ok = store.rename(target, newName)
            if (!ok) message.value = "重命名失败：名称为空或已存在"
            editing.value = null
        }
    }

    fun cancelRename() {
        editing.value = null
    }

    fun delete(item: Occasion) {
        viewModelScope.launch { store.delete(item) }
    }

    fun clearMessage() {
        message.value = null
    }
}
