package com.feiyu.youshu.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.feiyu.youshu.data.EntryStore
import com.feiyu.youshu.data.ImageStore
import com.feiyu.youshu.domain.Entry
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class EntryDetailViewModel @Inject constructor(
    private val store: EntryStore,
    private val imageStore: ImageStore,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val entryId: Long = savedStateHandle.get<Long>("id") ?: -1L

    private val _entry = MutableStateFlow<Entry?>(null)
    val entry: StateFlow<Entry?> = _entry.asStateFlow()

    init {
        viewModelScope.launch {
            _entry.value = store.observe().first().firstOrNull { it.id == entryId }
        }
    }

    fun imageFile(relativePath: String): File = imageStore.fileFor(relativePath)

    fun delete(onDone: () -> Unit) {
        viewModelScope.launch {
            imageStore.deleteFor(entryId)
            store.delete(entryId)
            onDone()
        }
    }

    /** 详情页点姓名 → 跳按人详情（由界面层处理导航） */
    fun openPerson() {
        // 目前详情页内不直接导航，保留扩展点
    }
}
