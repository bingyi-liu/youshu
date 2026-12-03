package com.feiyu.youshu.data.backup

import com.feiyu.youshu.domain.Entry
import com.feiyu.youshu.domain.Kind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime

class BackupCodecTest {

    private val sample = listOf(
        Entry(
            id = 7,
            kind = Kind.LEND_OUT,
            person = "张三",
            amountCents = 10000_00,
            occasion = null,
            occurredAt = LocalDateTime.of(2026, 11, 30, 14, 30),
            dueDate = LocalDate.of(2027, 6, 1),
            note = "借条已签",
            images = listOf("attachments/7/img_1.jpg", "attachments/7/img_2.jpg"),
            createdAt = Instant.parse("2026-11-30T06:30:00Z"),
        ),
        Entry(
            id = 8,
            kind = Kind.GIFT_IN,
            person = "李四",
            amountCents = 500_00,
            occasion = "结婚",
            occurredAt = LocalDateTime.of(2026, 11, 29, 9, 0),
            dueDate = null,
            note = null,
            images = emptyList(),
            createdAt = Instant.parse("2026-11-29T01:00:00Z"),
        ),
    )

    @Test
    fun `编码解码全字段往返`() {
        val json = BackupCodec.encode(sample)
        val back = BackupCodec.decode(json)
        assertEquals(sample, back)
    }

    @Test
    fun `空列表往返`() {
        val back = BackupCodec.decode(BackupCodec.encode(emptyList()))
        assertTrue(back.isEmpty())
    }

    @Test
    fun `zip往返保留路径与内容`() {
        val files = linkedMapOf(
            "entries.json" to "{\"a\":1}".toByteArray(),
            "attachments/7/img_1.jpg" to byteArrayOf(1, 2, 3, 4),
            "attachments/7/借条.png" to "中文名".toByteArray(Charsets.UTF_8),
        )
        val zipped = BackupCodec.zipToBytes(files)
        val unzipped = BackupCodec.unzip(ByteArrayInputStream(zipped))
        assertEquals(files.size, unzipped.size)
        files.forEach { (name, bytes) ->
            assertEquals(bytes.toList(), unzipped[name]!!.toList())
        }
    }

    @Test
    fun `损坏json解码抛异常而非静默吞`() {
        val r = runCatching { BackupCodec.decode("not json") }
        assertTrue(r.isFailure)
    }
}
