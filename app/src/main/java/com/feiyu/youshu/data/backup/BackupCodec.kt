package com.feiyu.youshu.data.backup

import com.feiyu.youshu.domain.Entry
import com.feiyu.youshu.domain.Kind
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * 备份编解码：纯函数 + 纯 IO，无 Android 依赖，JVM 可直接测试。
 * ZIP 结构：entries.json + attachments/<entryId>/<file>…
 */
object BackupCodec {

    @Serializable
    data class BackupEntry(
        val id: Long,
        val kind: String,
        val person: String,
        val amountCents: Long,
        val occasion: String? = null,
        val occurredAt: String,
        val dueDate: String? = null,
        val note: String? = null,
        val images: List<String> = emptyList(),
        val createdAt: String,
    )

    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }

    fun encode(entries: List<Entry>): String {
        val list = entries.map {
            BackupEntry(
                id = it.id,
                kind = it.kind.name,
                person = it.person,
                amountCents = it.amountCents,
                occasion = it.occasion,
                occurredAt = it.occurredAt.toString(),
                dueDate = it.dueDate?.toString(),
                note = it.note,
                images = it.images,
                createdAt = it.createdAt.toString(),
            )
        }
        return json.encodeToString(list)
    }

    fun decode(text: String): List<Entry> {
        val list = json.decodeFromString<List<BackupEntry>>(text)
        return list.map {
            Entry(
                id = it.id,
                kind = Kind.valueOf(it.kind),
                person = it.person,
                amountCents = it.amountCents,
                occasion = it.occasion,
                occurredAt = LocalDateTime.parse(it.occurredAt),
                dueDate = it.dueDate?.let(LocalDate::parse),
                note = it.note,
                images = it.images,
                createdAt = Instant.parse(it.createdAt),
            )
        }
    }

    /** 把内存文件表打成 zip */
    fun zip(files: Map<String, ByteArray>, out: OutputStream) {
        zipStreaming(out) { sink ->
            files.forEach { (name, bytes) ->
                sink(name, java.io.ByteArrayInputStream(bytes))
            }
        }
    }

    /**
     * 流式打包：调用方通过 [sink] 逐个投喂条目（名字 + 流）。
     * 内容用 copyTo 直接写进 ZipOutputStream，不会整份读进内存。
     */
    fun zipStreaming(
        out: OutputStream,
        block: (sink: (String, InputStream) -> Unit) -> Unit,
    ) {
        ZipOutputStream(out.buffered()).use { zos ->
            block { name, input ->
                zos.putNextEntry(ZipEntry(name))
                input.use { it.copyTo(zos) }
                zos.closeEntry()
            }
        }
    }

    /**
     * 流式解压：逐个条目回调，**不把整个包读进内存**。
     *
     * 调用方在 [sink] 里必须把 [InputStream] 消费完（例如 copyTo 到文件）；
     * 返回后该流即关闭。适合图片这类大条目——内存占用只有一个 8KB 缓冲区。
     *
     * 需要全部内容进内存的小包（如测试、单文件）继续用 [unzip]。
     */
    fun unzipStreaming(input: InputStream, sink: (String, InputStream) -> Unit) {
        java.io.BufferedInputStream(input).use { buffered ->
            ZipInputStream(buffered).use { zis ->
                var e = zis.nextEntry
                while (e != null) {
                    if (!e.isDirectory) sink(e.name, zis)
                    zis.closeEntry()
                    e = zis.nextEntry
                }
            }
        }
    }

    /** 解出 zip 全部条目（跳过目录项），文件名 → 内容。小包用；大包用 [unzipStreaming]。 */
    fun unzip(input: InputStream): Map<String, ByteArray> {
        val result = LinkedHashMap<String, ByteArray>()
        ZipInputStream(input).use { zis ->
            var e = zis.nextEntry
            while (e != null) {
                if (!e.isDirectory) {
                    result[e.name] = zis.readBytes()
                }
                e = zis.nextEntry
            }
        }
        return result
    }

    fun bytesOf(text: String): ByteArray = text.toByteArray(Charsets.UTF_8)
    fun stringOf(bytes: ByteArray): String = String(bytes, Charsets.UTF_8)

    /** 测试辅助：内存 zip 往返 */
    fun zipToBytes(files: Map<String, ByteArray>): ByteArray =
        ByteArrayOutputStream().use { bos ->
            zip(files, bos)
            bos.toByteArray()
        }
}
