package com.feiyu.youshu.ui.mine

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.feiyu.youshu.BuildConfig
import com.feiyu.youshu.data.EntryStore
import com.feiyu.youshu.data.backup.BackupManager
import com.feiyu.youshu.data.backup.ImportResult
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MineViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val store: EntryStore,
    private val backup: BackupManager,
) : ViewModel() {

    data class MineUiState(
        val entryCount: Int = 0,
        val personCount: Int = 0,
        val message: String? = null,
        val versionName: String = BuildConfig.VERSION_NAME,
    )

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    val uiState: StateFlow<MineUiState> = store.observe()
        .let { flow ->
            kotlinx.coroutines.flow.combine(flow, _message) { entries, msg ->
                MineUiState(
                    entryCount = entries.size,
                    personCount = entries.map { it.person }.distinct().size,
                    message = msg,
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MineUiState())

    fun clearMessage() {
        _message.value = null
    }

    /** 导出并返回分享用 Uri；失败时置错误消息并返回 null */
    fun export(onShare: (Uri) -> Unit) {
        viewModelScope.launch {
            runCatching { backup.exportZip() }
                .onSuccess { file ->
                    val uri = FileProvider.getUriForFile(context, "com.feiyu.youshu.fileprovider", file)
                    onShare(uri)
                }
                .onFailure { _message.value = "导出失败：${it.message}" }
        }
    }

    fun import(uri: Uri) {
        viewModelScope.launch {
            runCatching { backup.importZip(uri) }
                .onSuccess { r: ImportResult ->
                    _message.value = "已导入 ${r.entries} 条记录、${r.images} 张图片"
                }
                .onFailure { _message.value = "导入失败：${it.message}" }
        }
    }
}
