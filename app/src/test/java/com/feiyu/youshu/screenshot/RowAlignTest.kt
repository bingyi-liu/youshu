package com.feiyu.youshu.screenshot

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.feiyu.youshu.ui.components.LedgerRow
import com.feiyu.youshu.ui.theme.YouShuTheme
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** 多行渲染：检查 2 字名与 3 字名混排时，标签/金额/操作列是否纵向对齐 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h300dp-mdpi")
class RowAlignTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun multiRow() {
        rule.setContent {
            YouShuTheme {
                Box(Modifier.background(Color.White).padding(16.dp), Alignment.TopStart) {
                    Box(Modifier.clip(RoundedCornerShape(12.dp)).background(Color.White)) {
                        Column {
                            LedgerRow("张三", "收礼", false, "结婚", 80000, {}, showDivider = false)
                            LedgerRow("张浩轩", "送礼", true, "满月", 50000, {}, showDivider = false)
                            LedgerRow("老丈人", "借出", true, null, 900000, {}, showDivider = false)
                            LedgerRow("李四", "送礼", true, "乔迁", 30000, {}, showDivider = false)
                        }
                    }
                }
            }
        }
        rule.onRoot().captureRoboImage("build/outputs/roborazzi/17-row-align.png")
    }
}
