package com.feiyu.youshu.data.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipInputStream

/**
 * 验证导出的 zip 是标准 zip：
 * 文件头合法、条目路径正确、中文内容用 UTF-8 存。
 * 用独立于 BackupCodec 的方式读取，避免"自己测自己"。
 */
class ZipStructureTest {

    @Test
    fun `导出的是标准 zip 且条目路径在根`() {
        val files = linkedMapOf(
            "entries.json" to """[{"person":"张三"}]""".toByteArray(Charsets.UTF_8),
            "attachments/1/img_1.jpg" to ByteArray(32) { it.toByte() },
            "attachments/1/img_2.jpg" to ByteArray(64) { (it * 2).toByte() },
        )
        val bytes = BackupCodec.zipToBytes(files)

        // 1) ZIP 魔数 PK\x03\x04
        assertTrue(
            "应是标准 zip（PK 0x0304 开头），实际 ${bytes.take(4).map { String.format("%02X", it) }}",
            bytes.size > 4 && bytes[0] == 0x50.toByte() && bytes[1] == 0x4B.toByte() &&
                bytes[2] == 0x03.toByte() && bytes[3] == 0x04.toByte(),
        )

        // 2) 用标准 ZipInputStream 逐个读出
        val names = mutableListOf<String>()
        val contents = mutableMapOf<String, ByteArray>()
        ZipInputStream(ByteArrayInputStream(bytes)).use { zis ->
            var e = zis.nextEntry
            while (e != null) {
                names += e.name
                contents[e.name] = zis.readBytes()
                e = zis.nextEntry
            }
        }

        assertEquals(
            listOf("entries.json", "attachments/1/img_1.jpg", "attachments/1/img_2.jpg"),
            names,
        )

        // 3) 中文内容按 UTF-8 存取
        assertEquals(
            """[{"person":"张三"}]""",
            String(contents.getValue("entries.json"), Charsets.UTF_8),
        )
        assertTrue(contents.getValue("attachments/1/img_1.jpg").contentEquals(ByteArray(32) { it.toByte() }))
    }

    @Test
    fun `空备份也能生成合法 zip`() {
        val bytes = BackupCodec.zipToBytes(mapOf("entries.json" to "[]".toByteArray()))
        val read = BackupCodec.unzip(ByteArrayInputStream(bytes))
        assertEquals(1, read.size)
        assertEquals("[]", String(read.getValue("entries.json")))
    }

    @Test
    fun `解压时跳过目录项不进结果集`() {
        val bos = ByteArrayOutputStream()
        java.util.zip.ZipOutputStream(bos).use { zos ->
            zos.putNextEntry(java.util.zip.ZipEntry("attachments/"))
            zos.closeEntry()
            zos.putNextEntry(java.util.zip.ZipEntry("attachments/a.jpg"))
            zos.write(byteArrayOf(1, 2, 3))
            zos.closeEntry()
        }
        val read = BackupCodec.unzip(ByteArrayInputStream(bos.toByteArray()))
        assertEquals(setOf("attachments/a.jpg"), read.keys)
    }
}
