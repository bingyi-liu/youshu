package com.feiyu.youshu.data.update

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** 远端版本清单 */
@Serializable
data class UpdateManifest(
    val versionCode: Int = 0,
    val versionName: String = "",
    val downloadUrl: String = "",
    /** 备用下载地址（首选失败时使用），如 GitHub 备 Gitee */
    val fallbackDownloadUrl: String = "",
    val sha256: String = "",
    val size: Long = 0L,
    val changelog: String = "",
    val forceUpdate: Boolean = false,
)

/** 检查结果 */
sealed interface UpdateResult {
    data class Available(val manifest: UpdateManifest) : UpdateResult
    data object UpToDate : UpdateResult
    data class Failed(val reason: String) : UpdateResult
}

/**
 * 版本检查：依次尝试 Gitee → GitHub 的 update.json。
 * 纯网络 + 解析，无 Android 依赖，便于测试。
 */
class UpdateChecker(
    private val fetch: (String) -> String?,
    private val currentVersionCode: Int,
) {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    fun check(): UpdateResult {
        val errors = mutableListOf<String>()
        for (url in UpdateConfig.manifestUrls) {
            val body = try {
                fetch(url)
            } catch (e: Exception) {
                errors += "${hostOf(url)}: ${e.message ?: "网络错误"}"
                continue
            }
            if (body.isNullOrBlank()) {
                errors += "${hostOf(url)}: 空响应"
                continue
            }
            val manifest = try {
                json.decodeFromString<UpdateManifest>(body)
            } catch (e: Exception) {
                errors += "${hostOf(url)}: 清单格式错误"
                continue
            }
            if (manifest.versionCode <= 0 || manifest.downloadUrl.isBlank()) {
                errors += "${hostOf(url)}: 清单缺少必需字段"
                continue
            }
            return if (manifest.versionCode > currentVersionCode) {
                UpdateResult.Available(manifest)
            } else {
                UpdateResult.UpToDate
            }
        }
        return UpdateResult.Failed(errors.joinToString("；"))
    }

    private fun hostOf(url: String): String = when {
        url.contains("gitee") -> "Gitee"
        url.contains("github") -> "GitHub"
        else -> "服务器"
    }
}
