package com.feiyu.youshu.screenshot

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feiyu.youshu.ui.theme.YouShuTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * 桌面图标真实预览。
 *
 * 关键：adaptive icon 画布是 108dp，但系统只显示中心 72dp（放大 1.5 倍填充启动器遮罩）。
 * 所以这里必须「裁中心 + 放大 1.5x」，才是安装后桌面上的真实样子。
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = RobolectricDeviceQualifiers.Pixel7)
class IconPreviewTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val bgGradient = Brush.linearGradient(listOf(Color(0xFFFFFFFF), Color(0xFFFFFFFF)))

    /**
     * 真实图标：容器 clip 成启动器形状，前景放大 1.5 倍（系统取中心 72/108 区域）。
     */
    @Composable
    private fun RealIcon(
        size: Int,
        shape: androidx.compose.ui.graphics.Shape,
        modifier: Modifier = Modifier,
    ) {
        Box(modifier.size(size.dp).clip(shape)) {
            Box(Modifier.fillMaxSize().background(bgGradient))
            Image(
                painter = painterResource(com.feiyu.youshu.R.drawable.ic_launcher_foreground),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .scale(1.5f), // 中心 72/108 → 填满容器
            )
        }
    }

    /** 桌面上的一项：图标 + 名称；placeholder 用纯色方块（非本 App） */
    @Composable
    private fun DesktopIcon(
        label: String,
        size: Int = 56,
        placeholder: Color? = null,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            val shape = RoundedCornerShape(size.dp * 0.23f)
            if (placeholder != null) {
                Box(
                    Modifier
                        .size(size.dp)
                        .clip(shape)
                        .background(placeholder),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(label.take(1), fontSize = (size * 0.34f).sp, color = Color.White.copy(alpha = 0.9f))
                }
            } else {
                RealIcon(size, shape)
            }
            Text(label, fontSize = 10.sp, color = Color.White, textAlign = TextAlign.Center, maxLines = 1)
        }
    }

    @Test
    fun desktopPreview() {
        composeRule.setContent {
            YouShuTheme(darkTheme = false) {
                Column(Modifier.fillMaxSize()) {
                    // ---- 上：模拟手机桌面 ----
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF2B4E63), Color(0xFF1A2C3A))
                                )
                            )
                    ) {
                        Column(
                            Modifier
                                .fillMaxSize()
                                .padding(horizontal = 24.dp, vertical = 28.dp),
                            verticalArrangement = Arrangement.spacedBy(26.dp),
                        ) {
                            Text(
                                "手机桌面（安装后的样子）",
                                fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.65f),
                            )
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                            ) {
                                // 参考用的占位 App
                                DesktopIcon("天气", 56, Color(0xFF5B8DEF))
                                DesktopIcon("日历", 56, Color(0xFFE07A5F))
                                DesktopIcon("相机", 56, Color(0xFF8E7CC3))
                            }
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                            ) {
                                DesktopIcon("设置", 56, Color(0xFF6B7C8F))
                                // 目标图标，稍大突出
                                DesktopIcon("往来有数", 62)
                                DesktopIcon("相册", 56, Color(0xFF87A878))
                            }
                        }
                    }

                    // ---- 下：三种遮罩 + 各尺寸 ----
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF4F6FA))
                            .padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        Text("不同启动器遮罩（真实裁切 72/108）", fontSize = 14.sp, color = Color(0xFF101421))

                        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                RealIcon(76, RoundedCornerShape(18.dp))
                                Text("圆角方\nPixel/多数", fontSize = 10.sp, color = Color(0xFF818BA0), textAlign = TextAlign.Center)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                RealIcon(76, CircleShape)
                                Text("圆形\n部分 ROM", fontSize = 10.sp, color = Color(0xFF818BA0), textAlign = TextAlign.Center)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                RealIcon(76, RoundedCornerShape(38.dp))
                                Text("超圆\nMIUI/ColorOS", fontSize = 10.sp, color = Color(0xFF818BA0), textAlign = TextAlign.Center)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("尺寸", fontSize = 11.sp, color = Color(0xFF818BA0))
                            RealIcon(56, RoundedCornerShape(13.dp))
                            RealIcon(48, RoundedCornerShape(11.dp))
                            RealIcon(40, RoundedCornerShape(9.dp))
                            RealIcon(32, RoundedCornerShape(7.dp))
                        }
                    }
                }
            }
        }
        composeRule.onRoot().captureRoboImage("build/outputs/roborazzi/00-icon-desktop.png")
    }
}
