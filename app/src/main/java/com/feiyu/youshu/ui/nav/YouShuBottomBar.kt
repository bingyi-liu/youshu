package com.feiyu.youshu.ui.nav

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feiyu.youshu.ui.theme.GradEnd
import com.feiyu.youshu.ui.theme.GradStart
import com.feiyu.youshu.ui.theme.NavShape

/**
 * 底部导航（来自 .bottom-nav：高度 82px，顶部圆角 30，padding 15/13/12）：
 * 四 Tab 文字+图标竖排，中心 ⊕ 为渐变实心圆（-8dp 上浮）。
 */
@Composable
fun YouShuBottomBar(
    current: Tab,
    onSelect: (Tab) -> Unit,
    onAdd: () -> Unit,
) {
    // 直角满宽，无圆角、无裁剪；高度收紧到 64dp
    Box(
        Modifier
            .fillMaxWidth()
            .shadow(elevation = 10.dp, shape = RectangleShape, clip = false)
            .background(MaterialTheme.colorScheme.surface)
            .navigationBarsPadding(),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            listOf(Tab.HOME, Tab.GIFT).forEach { tab ->
                NavItem(tab, tab == current, onSelect, Modifier.weight(1f))
            }
            // 中心 ⊕：渐变圆 58dp，上浮 8dp
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(GradStart, GradEnd)))
                        .clickable(onClick = onAdd),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.Add,
                        contentDescription = "记一笔",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
            listOf(Tab.LOAN, Tab.MINE).forEach { tab ->
                NavItem(tab, tab == current, onSelect, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun NavItem(
    tab: Tab,
    active: Boolean,
    onSelect: (Tab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val color = if (active) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .clickable { onSelect(tab) }
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Icon(tab.icon, contentDescription = tab.label, tint = color, modifier = Modifier.size(21.dp))
        Text(
            tab.label,
            fontSize = 11.sp,
            color = color,
            fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
        )
    }
}
