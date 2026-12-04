package com.feiyu.youshu.screenshot

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feiyu.youshu.ui.components.givenName
import com.feiyu.youshu.ui.theme.IconGradGreen
import com.feiyu.youshu.ui.theme.YouShuTheme
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** 人详情页头部：头像显姓 + 标签显名 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h300dp-xhdpi")
class PersonHeaderTest {

    @get:Rule
    val rule = createComposeRule()

    @Composable
    private fun Header(name: String) {
        Row(
            Modifier.fillWidth().padding(start = 6.dp, end = 14.dp, top = 8.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = {}) {
                Icon(Icons.Outlined.ArrowBack, contentDescription = "返回")
            }
            Box(
                Modifier.size(38.dp).clip(CircleShape)
                    .background(Brush.linearGradient(IconGradGreen)),
                contentAlignment = Alignment.Center,
            ) {
                Text(name.take(1), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.width(10.dp))
            Box(
                Modifier.clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(horizontal = 12.dp, vertical = 5.dp),
            ) {
                Text(
                    givenName(name),
                    fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }

    @Test
    fun headers() {
        rule.setContent {
            YouShuTheme {
                androidx.compose.foundation.layout.Column(
                    Modifier.background(Color(0xFFF4F6FA)).padding(8.dp),
                ) {
                    Header("张浩轩")
                    Header("张三")
                    Header("老丈人")
                    Header("欧阳娜娜")
                }
            }
        }
        rule.onRoot().captureRoboImage("build/outputs/roborazzi/18-person-header.png")
    }
}

private fun Modifier.fillWidth() = this.then(Modifier.fillMaxWidth())
