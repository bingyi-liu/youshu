package com.feiyu.youshu.screenshot

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.feiyu.youshu.ui.components.FilterDropdownContent
import com.feiyu.youshu.ui.theme.YouShuTheme
import com.github.takahirom.roborazzi.captureRoboImage
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.getBoundsInRoot
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** 筛选下拉：搜索框 + 过滤结果 + 勾选态 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xhdpi")
class FilterDropdownTest {

    @get:Rule
    val rule = createComposeRule()

    private val persons = listOf("张三", "张浩轩", "李四", "老丈人", "孙志宇", "梁智慧", "陈可欣", "敖东续")

    @Composable
    private fun Panel(content: @Composable () -> Unit) {
        Box(
            Modifier.background(Color(0xFFEDF2F0)).padding(24.dp),
            contentAlignment = Alignment.TopStart,
        ) {
            Box(
                Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface),
            ) { content() }
        }
    }

    @Test
    fun 未输入时列出全部() {
        rule.setContent {
            YouShuTheme {
                Panel {
                    FilterDropdownContent(
                        label = "人",
                        options = persons,
                        selected = emptySet(),
                        query = "",
                        onQueryChange = {}, onToggle = {}, onClear = {}, onDone = {},
                    )
                }
            }
        }
        rule.onRoot().captureRoboImage("build/outputs/roborazzi/14-filter-all.png")
    }

    @Test
    fun 输入后模糊过滤() {
        rule.setContent {
            YouShuTheme {
                Panel {
                    FilterDropdownContent(
                        label = "人",
                        options = persons,
                        selected = setOf("张三"),
                        query = "张",
                        onQueryChange = {}, onToggle = {}, onClear = {}, onDone = {},
                    )
                }
            }
        }
        rule.onRoot().captureRoboImage("build/outputs/roborazzi/15-filter-query.png")
    }

    @Test
    fun 无匹配时给提示() {
        rule.setContent {
            YouShuTheme {
                Panel {
                    FilterDropdownContent(
                        label = "人",
                        options = persons,
                        selected = emptySet(),
                        query = "不存在",
                        onQueryChange = {}, onToggle = {}, onClear = {}, onDone = {},
                    )
                }
            }
        }
        rule.onRoot().captureRoboImage("build/outputs/roborazzi/16-filter-empty.png")
    }

    /**
     * 关键回归：搜索框位置跳动的根因是菜单高度随结果数量变化，
     * 高度一变 DropdownMenu 就会重新定位（下方放不下就翻到上方）。
     * 三种状态（全部 / 有结果 / 无结果）菜单高度必须完全一致。
     */
    @Test
    fun 三种状态高度一致() {
        var q by androidx.compose.runtime.mutableStateOf("")


        rule.setContent {
            YouShuTheme {
                Panel {
                    FilterDropdownContent(
                        label = "人",
                        options = persons,
                        selected = emptySet(),
                        query = q,
                        onQueryChange = {}, onToggle = {}, onClear = {}, onDone = {},
                    )
                }
            }
        }

        fun measure(): Float {
            rule.waitForIdle()
            val b = rule.onRoot().getBoundsInRoot()
            return (b.bottom - b.top).value
        }

        val all = measure()
        q = "张"
        val few = measure()
        q = "不存在"
        val none = measure()
        q = ""
        val back = measure()

        println("菜单高度: 全部=$all  有结果=$few  无结果=$none  再清空=$back")
        assertEquals("有结果时高度应一致", all, few, 0.05f)
        assertEquals("无结果时高度应一致", all, none, 0.05f)
        assertEquals("清空搜索后应回到原高度", all, back, 0.05f)
    }
}
