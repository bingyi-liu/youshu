package com.feiyu.youshu.data.backup

import android.content.Context
import android.net.Uri
import com.feiyu.youshu.data.EntryStore
import com.feiyu.youshu.data.ImageStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

/** 备份结果：导入条数 / 图片数 */
data class ImportResult(val entries: Int, val images: Int)

/**
 * ZIP 备份/恢复：entries.json + attachments/ 一并打包。
 * 导出到 cacheDir/backup/，配合 FileProvider 分享；导入保留原 id（REPLACE）。
 *
 * 导入采用「流式解压 + 临时目录暂存 + 校验后提交」：
 * 图片逐条 copyTo 到磁盘，内存里只有一个 8KB 缓冲区，
 * 不会因为包里有几百张凭证而 OOM。
 */
@Singleton
class BackupManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val store: EntryStore,
    private val imageStore: ImageStore,
) {

    suspend fun exportZip(): File = withContext(Dispatchers.IO) {
        val entries = store.getAllOnce()
        val dir = File(context.cacheDir, "backup").apply { mkdirs() }

        // 清掉旧备份，避免每次导出都在 cache 里堆一个包
        dir.listFiles()?.forEach { it.delete() }

        val stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"))
        val out = File(dir, "youshu-backup-$stamp.zip")

        // 边写边打包：图片直接从磁盘流进 zip，不整份读进内存
        out.outputStream().buffered().use { raw ->
            BackupCodec.zipStreaming(raw) { sink ->
                sink("entries.json", java.io.ByteArrayInputStream(BackupCodec.bytesOf(BackupCodec.encode(entries))))
                entries.forEach { e ->
                    e.images.forEach { rel ->
                        val f = imageStore.fileFor(rel)
                        if (f.exists()) {
                            f.inputStream().use { sink(rel, it) }
                        }
                    }
                }
            }
        }
        out
    }

    suspend fun importZip(uri: Uri): ImportResult = withContext(Dispatchers.IO) {
        // 1) 解压到临时目录：内存只占当前条目的缓冲区
        val staging = File(context.cacheDir, "import-staging").apply {
            deleteRecursively()
            mkdirs()
        }
        var entriesJson: String? = null

        try {
            context.contentResolver.openInputStream(uri)?.use { raw ->
                BackupCodec.unzipStreaming(raw) { name, input ->
                    when {
                        name == "entries.json" ->
                            entriesJson = input.readBytes().toString(Charsets.UTF_8)

                        name.startsWith("attachments/") -> {
                            // 路径穿越防护：规范化后必须仍在 staging 内
                            val target = File(staging, name).canonicalFile
                            if (target.path.startsWith(staging.canonicalPath + File.separator)) {
                                target.parentFile?.mkdirs()
                                target.outputStream().use { input.copyTo(it) }
                            }
                        }
                    }
                }
            } ?: throw IllegalStateException("无法读取备份文件")

            // 2) 先校验 json —— 到这一步正式目录还完全没动过
            val text = entriesJson ?: throw IllegalStateException("备份文件缺少 entries.json")
            val entries = BackupCodec.decode(text)

            // 3) 提交图片：staging/attachments/… → filesDir/attachments/…
            val root = File(context.filesDir, "attachments").canonicalFile
            var imageCount = 0
            File(staging, "attachments").walkTopDown().forEach { src ->
                if (!src.isFile) return@forEach
                val rel = src.relativeTo(staging).invariantSeparatorsPath
                val dst = imageStore.fileFor(rel).canonicalFile
                if (dst.path.startsWith(root.path + File.separator)) {
                    dst.parentFile?.mkdirs()
                    src.copyTo(dst, overwrite = true)
                    imageCount++
                }
            }

            // 4) 落数据
            store.insertAll(entries)
            ImportResult(entries = entries.size, images = imageCount)
        } finally {
            staging.deleteRecursively()
        }
    }
}
