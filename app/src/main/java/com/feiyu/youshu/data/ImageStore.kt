package com.feiyu.youshu.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

/** 凭证导入结果：成功相对路径列表 + 失败张数 */
data class ImportOutcome(val imported: List<String>, val failed: Int)

/**
 * 凭证图片存储：app 私有目录 filesDir/attachments/<entryId>/img_<ts>.jpg。
 * 入库的是相对路径（attachments/…），备份/恢复按相对路径搬运。
 */
@Singleton
class ImageStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val root: File get() = File(context.filesDir, "attachments")

    /** 导入（复制 + 压缩到最长边 1600px 的 JPEG），失败张数显式返回不静默 */
    suspend fun importImages(entryId: Long, uris: List<Uri>): ImportOutcome =
        withContext(Dispatchers.IO) {
            val dir = File(root, entryId.toString()).apply { mkdirs() }
            var failed = 0
            val imported = uris.mapIndexedNotNull { i, uri ->
                try {
                    val file = File(dir, "img_${System.currentTimeMillis()}_$i.jpg")
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        decodeSampled(input)?.let { bmp ->
                            FileOutputStream(file).use { out ->
                                bmp.compress(Bitmap.CompressFormat.JPEG, 85, out)
                            }
                        }
                    }
                    if (file.exists()) relativeOf(file) else null.also { failed++ }
                } catch (e: Exception) {
                    failed++
                    null
                }
            }
            ImportOutcome(imported = imported, failed = failed)
        }

    fun fileFor(relativePath: String): File = File(context.filesDir, relativePath)

    fun deleteFor(entryId: Long) {
        File(root, entryId.toString()).deleteRecursively()
    }

    /** 删除指定的凭证文件，并回收空目录 */
    fun deleteFiles(relativePaths: List<String>) {
        relativePaths.forEach { fileFor(it).delete() }
        root.listFiles()
            ?.filter { it.isDirectory && it.list().isNullOrEmpty() }
            ?.forEach { it.delete() }
    }

    fun deleteAll() {
        root.deleteRecursively()
    }

    fun relativeOf(file: File): String = file.absolutePath
        .removePrefix(context.filesDir.absolutePath)
        .trimStart('/', '\\')

    /** 按目标上限 1600px 动态降采样解码（先读边界再解码，防大图 OOM） */
    private fun decodeSampled(input: java.io.InputStream, maxDim: Int = 1600): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        // 先读一次边界（流必须重新打开，由调用方保证流一次性消费）
        val bytes = input.readBytes()
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        while (bounds.outWidth / (sample * 2) > maxDim || bounds.outHeight / (sample * 2) > maxDim) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
    }
}
