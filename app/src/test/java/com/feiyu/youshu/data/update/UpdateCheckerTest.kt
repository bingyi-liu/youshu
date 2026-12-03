package com.feiyu.youshu.data.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateCheckerTest {

    private val goodManifest = """
        {
          "versionCode": 10,
          "versionName": "1.5.0",
          "downloadUrl": "https://example.com/youshu.apk",
          "sha256": "",
          "size": 12000000,
          "changelog": "修复若干问题",
          "forceUpdate": false
        }
    """.trimIndent()

    private fun checker(current: Int, responses: Map<String, String?>) = UpdateChecker(
        fetch = { url -> responses[url] },
        currentVersionCode = current,
    )

    @Test
    fun `远端版本更高时提示更新`() {
        val c = checker(5, UpdateConfig.manifestUrls.associateWith { goodManifest })
        val r = c.check()
        assertTrue(r is UpdateResult.Available)
        assertEquals(10, (r as UpdateResult.Available).manifest.versionCode)
    }

    @Test
    fun `版本相同时为最新`() {
        val c = checker(10, UpdateConfig.manifestUrls.associateWith { goodManifest })
        assertTrue(c.check() is UpdateResult.UpToDate)
    }

    @Test
    fun `本地版本更高时不回退`() {
        val c = checker(99, UpdateConfig.manifestUrls.associateWith { goodManifest })
        assertTrue(c.check() is UpdateResult.UpToDate)
    }

    @Test
    fun `Gitee 失败时回退到 GitHub`() {
        val gitee = UpdateConfig.manifestUrls[0]
        val github = UpdateConfig.manifestUrls[1]
        val c = UpdateChecker(
            fetch = { url -> if (url == gitee) null else if (url == github) goodManifest else null },
            currentVersionCode = 1,
        )
        assertTrue(c.check() is UpdateResult.Available)
    }

    @Test
    fun `全部源失败时返回失败并带上原因`() {
        val c = checker(1, UpdateConfig.manifestUrls.associateWith { null })
        val r = c.check()
        assertTrue(r is UpdateResult.Failed)
        assertTrue((r as UpdateResult.Failed).reason.contains("空响应"))
    }

    @Test
    fun `清单格式错误时跳过该源`() {
        val c = checker(1, UpdateConfig.manifestUrls.associateWith { "not json" })
        val r = c.check()
        assertTrue(r is UpdateResult.Failed)
        assertTrue((r as UpdateResult.Failed).reason.contains("清单格式错误"))
    }

    @Test
    fun `清单缺少必需字段时跳过`() {
        val broken = """{"versionCode": 10, "versionName": "1.5.0"}"""
        val c = checker(1, UpdateConfig.manifestUrls.associateWith { broken })
        val r = c.check()
        assertTrue(r is UpdateResult.Failed)
        assertTrue((r as UpdateResult.Failed).reason.contains("缺少必需字段"))
    }

    @Test
    fun `解析 fallback 下载地址`() {
        val withFallback = """
            {"versionCode": 10, "versionName": "1.5.0",
             "downloadUrl": "https://gitee.com/a/y.apk",
             "fallbackDownloadUrl": "https://github.com/b/y.apk"}
        """.trimIndent()
        val c = checker(1, UpdateConfig.manifestUrls.associateWith { withFallback })
        val r = c.check()
        assertTrue(r is UpdateResult.Available)
        assertEquals("https://gitee.com/a/y.apk", (r as UpdateResult.Available).manifest.downloadUrl)
        assertEquals("https://github.com/b/y.apk", r.manifest.fallbackDownloadUrl)
    }

    @Test
    fun `多余字段被忽略`() {
        val extra = """
            {"versionCode": 10, "versionName": "1.5.0",
             "downloadUrl": "https://x/y.apk", "unknownField": "whatever"}
        """.trimIndent()
        val c = checker(1, UpdateConfig.manifestUrls.associateWith { extra })
        assertTrue(c.check() is UpdateResult.Available)
    }
}
