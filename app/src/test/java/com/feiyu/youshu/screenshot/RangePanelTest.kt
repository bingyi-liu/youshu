package com.feiyu.youshu.screenshot

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.feiyu.youshu.domain.DateRange
import com.feiyu.youshu.ui.components.CustomRangePanel
import com.feiyu.youshu.ui.theme.YouShuTheme
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDate

/** 渲染自定义时间范围面板，确认 7 列月历不被压扁、表头是中文 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xhdpi")
class RangePanelTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun rangePanel() {
        rule.setContent {
            YouShuTheme {
                Box(
                    Modifier.fillMaxSize().background(Color(0xFFEDF2F0)),
                    contentAlignment = Alignment.Center,
                ) {
                    // 模拟 Dialog 实际可用宽度：屏宽 411dp * 0.94 ≈ 386dp
                    Box(Modifier.size(386.dp, 520.dp)) {
                        CustomRangePanel(
                            initial = DateRange(
                                LocalDate.of(2026, 12, 1),
                                LocalDate.of(2026, 12, 15),
                            ),
                            onDismiss = {},
                            onConfirm = {},
                        )
                    }
                }
            }
        }
        rule.onRoot().captureRoboImage("build/outputs/roborazzi/11-range-panel.png")
    }
}
