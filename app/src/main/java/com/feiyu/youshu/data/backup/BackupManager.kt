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
 */
@Singleton
class BackupManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val store: EntryStore,
    private val imageStore: ImageStore,
) {

    suspend fun exportZip(): File = withContext(Dispatchers.IO) {
        val entries = store.getAllOnce()
        val files = LinkedHashMap<String, ByteArray>()
        files["entries.json"] = BackupCodec.bytesOf(BackupCodec.encode(entries))
        entries.forEach { e ->
            e.images.forEach { rel ->
                val f = imageStore.fileFor(rel)
                if (f.exists()) files[rel] = f.readBytes()
            }
        }
        val dir = File(context.cacheDir, "backup").apply { mkdirs() }
        val stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"))
        val out = File(dir, "youshu-backup-$stamp.zip")
        out.outputStream().use { BackupCodec.zip(files, it) }
        out
    }

    suspend fun importZip(uri: Uri): ImportResult = withContext(Dispatchers.IO) {
        val files = context.contentResolver.openInputStream(uri)?.use { BackupCodec.unzip(it) }
            ?: throw IllegalStateException("无法读取备份文件")

        val text = files["entries.json"] ?: throw IllegalStateException("备份文件缺少 entries.json")
        val entries = BackupCodec.decode(BackupCodec.stringOf(text))

        // 先落图片，再落数据（路径与相对路径一致）；路径穿越防护：规范化后必须仍在 attachments 根内
        val root = File(context.filesDir, "attachments").canonicalFile
        var imageCount = 0
        files.forEach { (name, bytes) ->
            if (name.startsWith("attachments/")) {
                val target = imageStore.fileFor(name).canonicalFile
                if (!target.path.startsWith(root.path + File.separator)) return@forEach
                target.parentFile?.mkdirs()
                target.writeBytes(bytes)
                imageCount++
            }
        }

        store.insertAll(entries)
        ImportResult(entries = entries.size, images = imageCount)
    }
}
