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
import com.feiyu.youshu.ui.components.CompactSingleCalendar
import com.feiyu.youshu.ui.theme.YouShuTheme
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDate

/** 单日选择月历：确认中文表头、7 列不挤压 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xhdpi")
class QuickDateTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun singleCalendar() {
        rule.setContent {
            YouShuTheme {
                Box(
                    Modifier.fillMaxSize().background(Color(0xFFEDF2F0)),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(Modifier.size(386.dp, 420.dp)) {
                        CompactSingleCalendar(
                            selected = LocalDate.of(2026, 12, 8),
                            onPick = {},
                        )
                    }
                }
            }
        }
        rule.onRoot().captureRoboImage("build/outputs/roborazzi/13-single-calendar.png")
    }
}
