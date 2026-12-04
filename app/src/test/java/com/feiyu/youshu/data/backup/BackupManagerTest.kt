package com.feiyu.youshu.data.backup

import android.content.Context
import android.net.Uri
import androidx.room.Room
import com.feiyu.youshu.data.EntryStore
import com.feiyu.youshu.data.ImageStore
import com.feiyu.youshu.data.db.AppDatabase
import com.feiyu.youshu.domain.Entry
import com.feiyu.youshu.domain.Kind
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * 导出 → 清空 → 导入 的端到端测试。
 * 覆盖 BackupManager 真实流程（ZIP 打包、图片落盘、REPLACE 写入），
 * 而不只是 BackupCodec 的编解码。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class BackupManagerTest {

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var store: EntryStore
    private lateinit var imageStore: ImageStore
    private lateinit var manager: BackupManager

    private val lending = Entry(
        id = 101,
        kind = Kind.LEND_OUT,
        person = "张三",
        amountCents = 10000_00,
        occasion = "周转",
        occurredAt = LocalDateTime.of(2026, 11, 30, 14, 30),
        dueDate = LocalDate.of(2027, 6, 1),
        note = "借条已签",
        images = listOf("attachments/101/img_1.jpg", "attachments/101/img_2.jpg"),
        createdAt = Instant.parse("2026-11-30T06:30:00Z"),
    )

    private val gift = Entry(
        id = 102,
        kind = Kind.GIFT_IN,
        person = "李四",
        amountCents = 500_00,
        occasion = "结婚",
        occurredAt = LocalDateTime.of(2026, 11, 29, 9, 0),
        dueDate = null,
        note = null,
        images = emptyList(),
        createdAt = Instant.parse("2026-11-29T01:00:00Z"),
    )

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        store = EntryStore(db.entryDao())
        imageStore = ImageStore(context)
        manager = BackupManager(context, store, imageStore)
    }

    @After
    fun tearDown() {
        db.close()
        File(context.filesDir, "attachments").deleteRecursively()
    }

    @Test
    fun `导出清空再导入能完整恢复记录与图片`() = runBlocking {
        // 1) 造数据：两条记录 + 两张图片
        val imgDir = File(context.filesDir, "attachments/101").apply { mkdirs() }
        val img1 = ByteArray(64) { it.toByte() }
        val img2 = ByteArray(128) { (it * 2).toByte() }
        File(imgDir, "img_1.jpg").writeBytes(img1)
        File(imgDir, "img_2.jpg").writeBytes(img2)
        store.insertAll(listOf(lending, gift))

        // 2) 导出
        val zip = manager.exportZip()
        assertTrue("导出文件应存在", zip.exists())
        assertTrue("导出文件不应为空", zip.length() > 0)

        // 3) 彻底清空（模拟换机）
        db.clearAllTables()
        File(context.filesDir, "attachments").deleteRecursively()
        assertEquals(0, store.getAllOnce().size)

        // 4) 导入
        val result = manager.importZip(Uri.fromFile(zip))
        assertEquals("应恢复 2 条记录", 2, result.entries)
        assertEquals("应恢复 2 张图片", 2, result.images)

        // 5) 逐字段比对
        val restored = store.getAllOnce().sortedBy { it.id }
        assertEquals(2, restored.size)

        val a = restored.first { it.id == 101L }
        assertEquals(Kind.LEND_OUT, a.kind)
        assertEquals("张三", a.person)
        assertEquals(10000_00L, a.amountCents)
        assertEquals("周转", a.occasion)
        assertEquals(LocalDateTime.of(2026, 11, 30, 14, 30), a.occurredAt)
        assertEquals(LocalDate.of(2027, 6, 1), a.dueDate)
        assertEquals("借条已签", a.note)
        assertEquals(listOf("attachments/101/img_1.jpg", "attachments/101/img_2.jpg"), a.images)
        assertEquals(Instant.parse("2026-11-30T06:30:00Z"), a.createdAt)

        val b = restored.first { it.id == 102L }
        assertEquals(Kind.GIFT_IN, b.kind)
        assertEquals("结婚", b.occasion)
        assertEquals(null, b.dueDate)

        // 6) 图片字节一致
        val f1 = File(context.filesDir, "attachments/101/img_1.jpg")
        val f2 = File(context.filesDir, "attachments/101/img_2.jpg")
        assertTrue("图片 1 应存在", f1.exists())
        assertTrue("图片 2 应存在", f2.exists())
        assertTrue("图片 1 内容应一致", img1.contentEquals(f1.readBytes()))
        assertTrue("图片 2 内容应一致", img2.contentEquals(f2.readBytes()))
    }

    @Test
    fun `连续导出只保留最新一份备份`() = runBlocking {
        store.insertAll(listOf(gift))
        val dir = File(context.cacheDir, "backup")
        dir.deleteRecursively()

        val first = manager.exportZip()
        Thread.sleep(1100)              // 文件名带秒级时间戳，隔开一秒
        val second = manager.exportZip()

        val remaining = dir.listFiles()?.map { it.name }.orEmpty()
        println("[导出] cache 内备份文件: " + remaining.joinToString())
        assertEquals("不应堆积多份备份", 1, remaining.size)
        assertTrue("应保留最新一份", remaining.contains(second.name))
        assertTrue("旧的应被清掉", !remaining.contains(first.name))
    }

    @Test
    fun `重复导入同一份备份是幂等的`() = runBlocking {
        store.insertAll(listOf(lending, gift))
        val zip = manager.exportZip()

        manager.importZip(Uri.fromFile(zip))
        manager.importZip(Uri.fromFile(zip))

        assertEquals("REPLACE 写入不应产生重复", 2, store.getAllOnce().size)
    }

    @Test
    fun `备份缺少 entries_json 时明确报错`() = runBlocking {
        val bad = File(context.cacheDir, "bad.zip")
        bad.outputStream().use {
            BackupCodec.zip(mapOf("attachments/1/x.jpg" to ByteArray(8)), it)
        }
        val error = runCatching { manager.importZip(Uri.fromFile(bad)) }.exceptionOrNull()
        assertNotNull("应抛异常而不是静默失败", error)
        assertTrue(
            "错误信息应指明缺少 entries.json，实际：${error?.message}",
            error?.message?.contains("entries.json") == true,
        )
    }

    @Test
    fun `损坏的 json 不会清空现有数据`() = runBlocking {
        store.insertAll(listOf(gift))
        val bad = File(context.cacheDir, "corrupt.zip")
        bad.outputStream().use {
            BackupCodec.zip(mapOf("entries.json" to "not a json".toByteArray()), it)
        }

        runCatching { manager.importZip(Uri.fromFile(bad)) }

        // 解码在写入之前，失败时原有数据必须还在
        assertEquals("解码失败不应影响现有数据", 1, store.getAllOnce().size)
    }
}
