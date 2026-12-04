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
}
