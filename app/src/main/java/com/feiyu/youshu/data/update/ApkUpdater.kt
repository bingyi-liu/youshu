package com.feiyu.youshu.data.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

/** 下载进度 */
sealed interface DownloadState {
    data class Progress(val downloaded: Long, val total: Long) : DownloadState
    data class Done(val file: File) : DownloadState
    data class Failed(val reason: String) : DownloadState
}

/**
 * APK 下载与安装：
 * 1. 下载到 cacheDir/updates/
 * 2. 可选 SHA-256 校验（清单里填了才校验）
 * 3. 通过 FileProvider + ACTION_VIEW 拉起系统安装器
 */
@Singleton
class ApkUpdater @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val dir: File get() = File(context.cacheDir, "updates").apply { mkdirs() }

    /**
     * 极简 HTTP GET（零依赖，用于读 update.json）。
     * 手动跟随重定向：Gitee 的 raw 链接会 302 到 raw.giteeusercontent.com，
     * 跨域时 HttpURLConnection 的自动跟随并不可靠。
     */
    fun httpGet(url: String, timeoutMs: Int = 10000, depth: Int = 0): String? {
        if (depth > 4) return null
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = timeoutMs
            readTimeout = timeoutMs
            instanceFollowRedirects = false
            setRequestProperty("User-Agent", "YouShu-Updater")
        }
        return try {
            when (val code = conn.responseCode) {
                in 200..299 -> conn.inputStream.bufferedReader().use { it.readText() }
                in 300..399 -> {
                    val location = conn.getHeaderField("Location") ?: return null
                    val next = if (location.startsWith("http")) location
                    else URL(URL(url), location).toString()
                    conn.disconnect()
                    return httpGet(next, timeoutMs, depth + 1)
                }
                else -> {
                    android.util.Log.w("ApkUpdater", "HTTP $code for $url")
                    null
                }
            }
        } catch (e: Exception) {
            android.util.Log.w("ApkUpdater", "GET failed: ${e.message}", e)
            null
        } finally {
            runCatching { conn.disconnect() }
        }
    }

    /** 下载 APK，回调进度；返回文件或失败原因 */
    suspend fun download(
        manifest: UpdateManifest,
        onProgress: (downloaded: Long, total: Long) -> Unit,
    ): DownloadState = withContext(Dispatchers.IO) {
        // 依次尝试首选与备用源
        val sources = buildList {
            if (manifest.downloadUrl.isNotBlank()) add(manifest.downloadUrl)
            if (manifest.fallbackDownloadUrl.isNotBlank()) add(manifest.fallbackDownloadUrl)
        }
        var lastError = "没有可用的下载地址"
        for (url in sources) {
            when (val r = downloadOne(url, manifest, onProgress)) {
                is DownloadState.Done -> return@withContext r
                is DownloadState.Failed -> lastError = r.reason
                else -> Unit
            }
        }
        DownloadState.Failed(lastError)
    }

    /** 从单个 URL 下载并校验 */
    private fun downloadOne(
        url: String,
        manifest: UpdateManifest,
        onProgress: (downloaded: Long, total: Long) -> Unit,
    ): DownloadState {
        val target = File(dir, "youshu-${manifest.versionName}.apk")
        if (target.exists()) target.delete()

        var conn: HttpURLConnection? = null
        try {
            conn = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15000
                readTimeout = 60000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "YouShu-Updater")
            }
            val code = conn.responseCode
            if (code !in 200..299) return DownloadState.Failed("下载失败（HTTP $code）")

            val total = if (manifest.size > 0) manifest.size else conn.contentLengthLong
            var downloaded = 0L
            conn.inputStream.use { input ->
                target.outputStream().use { out ->
                    val buf = ByteArray(64 * 1024)
                    while (true) {
                        val n = input.read(buf)
                        if (n <= 0) break
                        out.write(buf, 0, n)
                        downloaded += n
                        onProgress(downloaded, total)
                    }
                }
            }

            // 完整性校验
            if (manifest.sha256.isNotBlank()) {
                val actual = sha256Of(target)
                if (!actual.equals(manifest.sha256, ignoreCase = true)) {
                    target.delete()
                    return DownloadState.Failed("安装包校验失败（可能下载损坏）")
                }
            }
            return DownloadState.Done(target)
        } catch (e: Exception) {
            target.delete()
            return DownloadState.Failed(e.message ?: "下载异常")
        } finally {
            conn?.disconnect()
        }
    }

    /** 拉起系统安装器 */
    fun install(file: File) {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    private fun sha256Of(file: File): String {
        val md = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buf = ByteArray(64 * 1024)
            while (true) {
                val n = input.read(buf)
                if (n <= 0) break
                md.update(buf, 0, n)
            }
        }
        return md.digest().joinToString("") { "%02x".format(it) }
    }
}
