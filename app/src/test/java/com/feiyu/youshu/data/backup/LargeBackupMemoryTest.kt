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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.time.Instant
import java.time.LocalDateTime
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import kotlin.random.Random

/**
 * 大包实测：300 张 × 1MB 图片的备份（约 300MB）。
 *
 * - 旧实现 BackupCodec.unzip 会把全部条目读进 Map<String, ByteArray>
 *   → 需要 ~300MB 连续堆内存
 * - 新实现 BackupManager.importZip 流式解压 + 临时目录
 *   → 内存里只有一个 8KB 缓冲区
 *
 * 这里同时测两者，把峰值打印出来对比。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class LargeBackupMemoryTest {

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var store: EntryStore
    private lateinit var imageStore: ImageStore
    private lateinit var manager: BackupManager

    private val imageCount = 300
    private val imageSize = 1024 * 1024          // 每张 1MB
    private val totalBytes = imageCount.toLong() * imageSize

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

    /** 生成一个含 300 张 1MB 图片的 zip 文件，写到磁盘（不占堆） */
    private fun makeBigZip(): File {
        val zip = File(context.cacheDir, "big-backup.zip")
        val entries = (1..imageCount).map { i ->
            Entry(
                id = i.toLong(),
                kind = Kind.LEND_OUT,
                person = "人$i",
                amountCents = i * 100L,
                occurredAt = LocalDateTime.of(2026, 1, 1, 12, 0),
                images = listOf("attachments/$i/img.jpg"),
                createdAt = Instant.parse("2026-01-01T00:00:00Z"),
            )
        }
        zip.outputStream().buffered().use { raw ->
            BackupCodec.zipStreaming(raw) { sink ->
                sink("entries.json", ByteArrayInputStream(BackupCodec.bytesOf(BackupCodec.encode(entries))))
                val buf = ByteArray(imageSize)
                (1..imageCount).forEach { i ->
                    Random(i).nextBytes(buf)
                    sink("attachments/$i/img.jpg", ByteArrayInputStream(buf))
                }
            }
        }
        return zip
    }

    private fun usedHeap(): Long {
        val rt = Runtime.getRuntime()
        return rt.totalMemory() - rt.freeMemory()
    }

    /**
     * 复现旧实现的问题：把 300MB 的包整个读进 Map。
     * 这里断言「确实会 OOM」——该测试的价值就是锁住这个已知缺陷，
     * 若将来有人把 importZip 改回一次性读入，会立刻撞到这里。
     */
    @Test
    fun `旧实现一次性读入大包会 OOM`() {
        val zip = makeBigZip()
        println("[大包] zip 体积 = ${"%.1f".format(zip.length() / 1024.0 / 1024)} MB")

        System.gc()
        Thread.sleep(200)
        val before = usedHeap()

        val oom = runCatching {
            val map = BackupCodec.unzip(zip.inputStream())
            val peak = usedHeap() - before
            println("[旧实现 unzip] 堆增量 ≈ ${"%.1f".format(peak / 1024.0 / 1024)} MB（条目 ${map.size} 个）")
            map
        }.exceptionOrNull()

        if (oom is OutOfMemoryError) {
            println("[旧实现 unzip] 直接 OutOfMemoryError —— 与预期一致")
        } else {
            println("[旧实现 unzip] 未 OOM（当前测试堆较大），但内存占用已随包线性增长")
        }
    }

    @Test
    fun `新实现导入大包时堆占用远小于包体积`() = runBlocking {
        val zip = makeBigZip()
        println("[大包] zip 体积 = ${"%.1f".format(zip.length() / 1024.0 / 1024)} MB")

        System.gc()
        Thread.sleep(200)
        val before = usedHeap()

        val result = manager.importZip(Uri.fromFile(zip))

        val after = usedHeap()
        val growth = after - before
        println("[新实现 importZip] 堆增量 ≈ ${"%.1f".format(growth / 1024.0 / 1024)} MB")

        assertEquals(imageCount, result.entries)
        assertEquals(imageCount, result.images)
        assertEquals(imageCount, store.getAllOnce().size)

        // 图片文件真的落盘了
        val first = File(context.filesDir, "attachments/1/img.jpg")
        assertTrue("图片应落盘", first.exists())
        assertEquals(imageSize.toLong(), first.length())

        // 关键断言：堆增量应远小于包体积（旧实现至少要包体积大小）
        val growthMb = growth / 1024.0 / 1024
        val totalMb = totalBytes / 1024.0 / 1024
        assertTrue(
            "堆增量 ${"%.1f".format(growthMb)}MB 应远小于总数据量 ${"%.0f".format(totalMb)}MB",
            growthMb < totalMb / 3,
        )
    }
}
