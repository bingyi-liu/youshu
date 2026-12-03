package com.feiyu.youshu.ui.about

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.feiyu.youshu.BuildConfig
import com.feiyu.youshu.data.update.ApkUpdater
import com.feiyu.youshu.data.update.DownloadState
import com.feiyu.youshu.data.update.UpdateChecker
import com.feiyu.youshu.data.update.UpdateManifest
import com.feiyu.youshu.data.update.UpdateResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AboutViewModel @Inject constructor(
    private val updater: ApkUpdater,
) : ViewModel() {

    data class UiState(
        val versionName: String = BuildConfig.VERSION_NAME,
        val versionCode: Int = BuildConfig.VERSION_CODE,
        val checking: Boolean = false,
        val result: UpdateResult? = null,
        val downloading: Boolean = false,
        val progress: Float = 0f,
        val message: String? = null,
        val pendingFile: java.io.File? = null,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun checkForUpdate() {
        if (_state.value.checking) return
        _state.update { it.copy(checking = true, result = null, message = null) }
        viewModelScope.launch {
            // 网络请求必须离开主线程，否则会 ANR（表现为「点了没反应」）
            val result = withContext(Dispatchers.IO) {
                val checker = UpdateChecker(
                    fetch = { url ->
                        // 加时间戳绕过 Gitee raw 的 CDN 缓存，保证发版后立即可查到
                        val sep = if (url.contains('?')) '&' else '?'
                        runCatching {
                            updater.httpGet("$url${sep}t=${System.currentTimeMillis()}")
                        }.getOrNull()
                    },
                    currentVersionCode = BuildConfig.VERSION_CODE,
                )
                runCatching { checker.check() }
                    .getOrElse { UpdateResult.Failed(it.message ?: "检查失败") }
            }
            _state.update { it.copy(checking = false, result = result) }
        }
    }

    fun download(manifest: UpdateManifest) {
        if (_state.value.downloading) return
        _state.update { it.copy(downloading = true, progress = 0f, message = null) }
        viewModelScope.launch {
            val result = updater.download(manifest) { done, total ->
                val p = if (total > 0) done.toFloat() / total else 0f
                _state.update { it.copy(progress = p.coerceIn(0f, 1f)) }
            }
            when (result) {
                is DownloadState.Done ->
                    _state.update { it.copy(downloading = false, pendingFile = result.file) }
                is DownloadState.Failed ->
                    _state.update { it.copy(downloading = false, message = result.reason) }
                else -> Unit
            }
        }
    }

    /** 拉起安装器 */
    fun installPending() {
        _state.value.pendingFile?.let { file ->
            runCatching { updater.install(file) }
                .onFailure { e ->
                    _state.update { it.copy(message = "无法启动安装：${e.message}") }
                }
        }
    }

    fun dismissDialog() {
        _state.update { it.copy(result = null) }
    }

    fun clearMessage() {
        _state.update { it.copy(message = null) }
    }
}
